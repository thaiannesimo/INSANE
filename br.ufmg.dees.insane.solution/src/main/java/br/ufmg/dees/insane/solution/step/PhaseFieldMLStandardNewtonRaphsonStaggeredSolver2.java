package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.MLPredictorEngine;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.NumpyToJavaArrayBinder;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.PythonSessionManager;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.TablesawTableToDataFrameBinder;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.leastsquareanalysis.ValuesExtrapolator;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;

import jep.SharedInterpreter;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.Row;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * This class
 * 
 * @author Adalberto Horácio, Hugo Mouro, Saulo Castro
 * @since May, 2025
 */

public class PhaseFieldMLStandardNewtonRaphsonStaggeredSolver2 extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {

  private static final long serialVersionUID = 1L;
  
  /** Manages the shared interpreter lifetime; must be closed on shutdown. */
  private final PythonSessionManager sessionManager;

  /** Tablesaw -> Pandas binder reused across all predictions. */
  private final TablesawTableToDataFrameBinder strainsBinder;

  /** Numpy -> Java binder that retrieves the predicted phase-field array. */
  private final NumpyToJavaArrayBinder<double[]> phaseFieldBinder;

  /** ML inference engine that wraps the pipeline and orchestrates prediction calls. */
  @SuppressWarnings("rawtypes")
  private final MLPredictorEngine ml;
  
  private boolean convResultDisp;
  protected boolean convResultFi;
  private double globalTolerance;

  
  //=== helpers de CSV ===
  private static final Object CSV_LOCK = new Object();
  private static final Path LOG_DIR = Paths.get(System.getProperty("user.home"), "phasefield-logs");
  private static final Path SUMMARY_CSV = LOG_DIR.resolve("convergence_summary.csv");
  private static final Path ITER_CSV    = LOG_DIR.resolve("convergence_iterations.csv");
  
  @SuppressWarnings("unchecked")
  public PhaseFieldMLStandardNewtonRaphsonStaggeredSolver2(String predictorPath) {
    super();

    this.sessionManager = PythonSessionManager.getInstance(1);

    // -- Use locals to satisfy definite-assignment rules for finals.
    final SharedInterpreter localInterpreter;
    final TablesawTableToDataFrameBinder localStrainsBinder;
    final NumpyToJavaArrayBinder<double[]> localPhaseFieldBinder;
    final MLPredictorEngine localEngine;

    try {
      // Obtain the interpreter bound to the current thread.
      localInterpreter = sessionManager.getInterpreter();

      // Create binders once; keep them alive for the instance lifetime.
      localStrainsBinder = new TablesawTableToDataFrameBinder(localInterpreter, "strains");
      localPhaseFieldBinder =
          new NumpyToJavaArrayBinder<>(localInterpreter, "phase_field", double[].class);

      // Create the predictor engine reusing the same interpreter and binders.
      localEngine =
          new MLPredictorEngine(predictorPath, localInterpreter, localStrainsBinder, localPhaseFieldBinder);

    } catch (InterruptedException ie) {
      // Restore interrupt status and fail fast: constructor must not complete normally.
      Thread.currentThread().interrupt();
      // Best-effort cleanup in case sessionManager allocated native resources.
      try { sessionManager.close(); } catch (Exception ignored) { }
      throw new IllegalStateException("Failed to initialize Python inference stack.", ie);

    } catch (RuntimeException | Error e) {
      // Fail fast on unrecoverable conditions.
      try { sessionManager.close(); } catch (Exception ignored) { }
      throw e;

    } catch (Exception e) {
      // Wrap checked exceptions to avoid partial initialization.
      try { sessionManager.close(); } catch (Exception ignored) { }
      throw new IllegalStateException("Failed to initialize Python inference stack.", e);
    }

    // -- Publish to final fields exactly once, after successful initialization.
    this.strainsBinder = localStrainsBinder;
    this.phaseFieldBinder = localPhaseFieldBinder;
    this.ml = localEngine;
  } 
  
  private static void ensureCsvWithHeader(Path path, String header) throws IOException {
     if (!Files.exists(path)) {
         Files.createDirectories(path.getParent());
         try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
             w.write(header);
             w.newLine();
         }
     }
  }
  
  private static void appendCsvRow(Path path, String row) throws IOException {
     synchronized (CSV_LOCK) {
         try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                 StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE)) {
             w.write(row);
             w.newLine();
         }
     }
  }

  @SuppressWarnings("rawtypes")
  protected void convergePhaseField() throws Exception {
    
    // cria arquivos com cabeçalho na 1ª vez
    ensureCsvWithHeader(SUMMARY_CSV, "step, inter_proc,timestamp,invocation_id,converged,iterations,total_ms");
    ensureCsvWithHeader(ITER_CSV,    "step, inter_proc,timestamp,invocation_id,iteration,iter_ms");

    final String invocationId = UUID.randomUUID().toString();
    final long tStart = System.nanoTime();
    int itersUsed = 0;
    boolean convergedThisCall = false;

    for (int i = 0; i < numMaxIterations; i++) {
        long iterStart = System.nanoTime();  // <<< INICIALIZA AQUI, ANTES DE QUALQUER TRY
        try {
            // ===== sua lógica da iteração =====
            IVector xFiPrevius = ((PhaseFieldAssembler) assembler).getXufi();
            xFiPrevius.scale(-1);
            Table toml = getExtrapolatedValues().sortOn("node_id");
            strainsBinder.update(toml);
            ml.predict();
            
            double[] pf = phaseFieldBinder.getPythonValue();
            Objects.requireNonNull(pf, "Predição phase_field veio nula");

            xFi = new IVector(pf);
            dxFi = xFi.add2(xFiPrevius);

            ((PhaseFieldAssembler) assembler).setXufi(xFi);
            this.setFiConvergence();
            this.hasChanged();
            this.setChanged();
            this.notifyObservers();

        } catch (Exception e) {
            // registra stacktrace, mas ainda assim mede e loga o tempo da iteração
            e.printStackTrace();
        } finally {
            // mede e grava o tempo da iteração SEMPRE
            long iterMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - iterStart);
            itersUsed = i + 1;
            try {
                String rowIter = String.join(",",
                        Integer.toString(this.stepCount),
                        Integer.toString(this.getCurrentIteration()),
                        Instant.now().toString(),
                        invocationId,
                        Integer.toString(itersUsed),
                        Long.toString(iterMs)
                );
                appendCsvRow(ITER_CSV, rowIter);
            } catch (IOException ioe) {
                ioe.printStackTrace();
            }
        }

        // condição de parada após a iteração
        if (!convResultFi) {
            currentIterationFi++;
        } else {
            ((PhaseFieldAssembler) assembler).getPfFp();
            this.initialXFi = this.xFi;
            currentIterationFi = 1;
            convergedThisCall = true;
            break;
        }
    }

    // resumo da invocação (total)
    long totalMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - tStart);
    try {
        String rowSum = String.join(",",
              Integer.toString(this.stepCount),
                Integer.toString(this.getCurrentIteration()),
                Instant.now().toString(),
                invocationId,
                Boolean.toString(convergedThisCall),
                Integer.toString(itersUsed),
                Long.toString(totalMs)
        );
        appendCsvRow(SUMMARY_CSV, rowSum);
    } catch (IOException ioe) {
        ioe.printStackTrace();
    }
  }

  @Override
  public void execute() throws Exception {
    this.init();
    this.setPredictorState();
    currentGlobalIteration = 1;
    
    for (int i = 0; i < numMaxIterations; i++) {
      //Covnerge displacement
      this.convergeDisplacements();
      if (!convResultDisp) {
        convResult = false;
        break;
      }
      
      //Converge phase-field
      this.convergePhaseField();
      if (!convResultFi) {
        convResult = false;
        break;
      }
      
      //Verify the global convergence
      this.residue();
      this.getXpAndXq();
      this.assignStepState(is.getCorrector());
      this.setBothConvergence();
      currentGlobalIteration++;
      if (bothConvergence) {
        convResult = true;
        ml.update();
        currentGlobalIteration = 1;
        return;
      }
    }
    if (!bothConvergence) {
      convResult = false;
    }
  }
  
  
  /**
   * Sets the convergence of phase-field
   */
  public void setFiConvergence() {
    Convergence conv = new Convergence(tolerance);
    convResultFi = conv.checkConvergence(dxFi, xFi);
    
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + 
        ", PF Ite.    = " + currentIterationFi + ", PF. Error = " + fmt.format(conv.getError()));
  }
  
  /**
   * This method initializes the variables that will be used in execute method.
   */
  private void init() {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;
    
    
    if (globalTolerance == -1) {
      globalTolerance = tolerance;      
    }
  }
  
  
  /**
   * This method converges the displacements variables.
   * @throws Exception
   */
  private void convergeDisplacements() throws Exception {
    for (int j = 0; j < numMaxIterations; j++) {

      setDispConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (convResultDisp) {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        currentIteration = 1;
        return;
      } else {
        currentIteration++;

        if (toleranceControl.isControled()) {
          tolerance = toleranceControl.getTolerance(tolerance, j);
        }

        if (equilibriumType == (byte) 1) {
          this.cuu = assembler.getIncrementalCuu();
        } else if (equilibriumType == (byte) 2) {
          this.cuu = assembler.getTotalCuu();
        } else if (equilibriumType == (byte) 3) {
          this.cuu = assembler.getCuu();
        } else {
          this.cuu = assembler.getIncrementalCuu();
        }

        this.getXpAndXq();

        is.setIterationCounter(currentIteration);
        double lf = is.getCorrector();

        this.assignStepState(lf);

        // compute Q
        this.residue();

      }
    }

  }
  
  /**
   * This method set the variables to the state before applying the predictor, i.e. desbalances the system. 
   * @throws Exception
   */
  private void setPredictorState() throws Exception {

    if (equilibriumType == (byte) 1) {
      this.cuu = assembler.getIncrementalCuu();
    } else if (equilibriumType == (byte) 2) {
      this.cuu = assembler.getTotalCuu();
    } else if (equilibriumType == (byte) 3) {
      this.cuu = assembler.getCuu();
    } else {
      this.cuu = assembler.getIncrementalCuu();
    }

    this.getXpAndXq();
    
    is.setIterationCounter(currentIteration);
    double lf;

      if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
        lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
      } else {
        lf = is.getPredictor();
      }
    
    this.assignStepState(lf);
    
    //compute Q
    this.residue();
  }
  
  public void setDispConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResultDisp = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResultDisp = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResultDisp = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
    
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + 
        ", Disp. Ite. = " + currentIteration + ", Disp. Error = " + fmt.format(conv.getError()));
  }
  
  /**
   * Calculates the extrapolated results.
   * 
   * @param node Interest node.
   * @param elmNodes Relation between nodes and elements.
   * @param integrationPoints Integration points list.
   * @param ve Values extrapolator.
   * @return IMatrix with extrapolated results.
   */
  @SuppressWarnings("unchecked")
  private IMatrix calculateExtrapolatedResults(Node node, Table elmNodes, Table integrationPoints, ValuesExtrapolator ve) {
    AnalysisModel am = this.assembler.getModel().getGlobalAnalysisModel();
    String[] intVarLabels = am.getInternalVariablesLabels();

    // Getting a stream of elements with current node
    List<String> elementIds = (List<String>) elmNodes.where(t -> t.stringColumn("node_id").isEqualTo(node.getLabel())).column("element_id").asList();

    // Getting gauss points results
    Table values = integrationPoints.where(t -> t.stringColumn("element_id").isIn(elementIds));

    // Defining interest point
    IPoint3d ip = new IPoint3d(node.getX(), node.getY(), node.getZ());

    // Defining interpolation points and values
    IPoint3d[] points = new IPoint3d[values.rowCount()];
    IMatrix[] pointValues = new IMatrix[values.rowCount()];
    for (int i = 0; i < values.rowCount(); i++) {
      Row row = values.row(i);
      IPoint3d point3d = new IPoint3d(row.getDouble("x"), row.getDouble("y"), row.getDouble("z"));
      points[i] = point3d;

      IMatrix strainMatrix = new IMatrix(intVarLabels.length, 3);
      // Saving variable values
      for (int j = 0; j < intVarLabels.length; j++) {
        strainMatrix.setElement(j, 0, row.getDouble(intVarLabels[j]));
      }
      strainMatrix.setElement(0, 1, row.getDouble("ecdf"));
      strainMatrix.setElement(0, 2, row.getDouble("ecdf_max"));
      pointValues[i] = strainMatrix;

    }
      IMatrix interpolatedValues;
      if (points.length<2) {
        if (points.length==1) {
          interpolatedValues = pointValues[0];
        } else {
          interpolatedValues = pointValues[0];
        }
      }else {
        interpolatedValues = ve.recoverExtrapolatedValue(ip, points, pointValues);
      }
      
      return interpolatedValues;
  }

  private Table getElementNodesTable() {
    ArrayList<String> elementIds = new ArrayList<String>();
    ArrayList<String> nodeIds = new ArrayList<String>();

    ListIterator<Element> elementList = this.assembler.getModel().getElementsList().listIterator();
    while (elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<ElementNode> nodes = element.getIncidence().listIterator();
      while (nodes.hasNext()) {
        Node node = nodes.next();
        elementIds.add(element.getLabel());
        nodeIds.add(node.getLabel());
      }
    }

    Table table = Table.create("ElementNodes").addColumns(StringColumn.create("element_id", elementIds), StringColumn.create("node_id", nodeIds));
    return table;
  }

  private Table getIntegrationPointsTable() {
    AnalysisModel am = this.assembler.getModel().getGlobalAnalysisModel();

    // Initializing variables
    ArrayList<String> gpIds = new ArrayList<String>();
    ArrayList<Double> x = new ArrayList<Double>();
    ArrayList<Double> y = new ArrayList<Double>();
    ArrayList<Double> z = new ArrayList<Double>();
    ArrayList<String> elementIds = new ArrayList<String>();
    ArrayList<Double> ecdf = new ArrayList<Double>();
    ArrayList<Double> ecdfMax = new ArrayList<Double>();

    // Initializing variables for internal variables values
    String[] intVarLabels = am.getInternalVariablesLabels();
    ArrayList<ArrayList<Double>> intVar = new ArrayList<ArrayList<Double>>();
    for (int i = 0; i < intVarLabels.length; i++) {
      intVar.add(new ArrayList<Double>());
    }

    ListIterator<Element> elementList = this.assembler.getModel().getElementsList().listIterator();
    while (elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
      while (degenerations.hasNext()) {
        Degeneration dg = degenerations.next();
        elementIds.add(element.getLabel());
        gpIds.add(dg.getLabel());
        x.add(dg.getRepresentation().getCartesianCoords().getX());
        y.add(dg.getRepresentation().getCartesianCoords().getY());
        z.add(dg.getRepresentation().getCartesianCoords().getZ());
        ecdf.add((Double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y));
        ecdfMax.add((Double) dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y_MAX));

        // Saving internal variables values in arraylist
        IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for (int i = 0; i < strainVector.getSize(); i++) {
          intVar.get(i).add(strainVector.getElement(i));
        }

      }
    }

    Table table = Table.create("IntegrationPoints");
    table.addColumns(StringColumn.create("integrationpoint_id", gpIds));
    table.addColumns(StringColumn.create("element_id", elementIds));
    table.addColumns(DoubleColumn.create("x", x));
    table.addColumns(DoubleColumn.create("y", y));
    table.addColumns(DoubleColumn.create("z", z));
    table.addColumns(DoubleColumn.create("ecdf", ecdf));
    table.addColumns(DoubleColumn.create("ecdf_max", ecdfMax));

    // Saving internal variables values in table
    for (int i = 0; i < intVarLabels.length; i++) {
      String label = intVarLabels[i];
      table.addColumns(DoubleColumn.create(label, intVar.get(i)));
    }

    return table;
  }

  /**
   * Fills extrapolated results in database
   */
  private Table getExtrapolatedValues() {
    ValuesExtrapolator ve = new ValuesExtrapolator(3);
    Table elmNodes = getElementNodesTable();
    Table integrationPoints = getIntegrationPointsTable();
    ArrayList<Integer> nodeIds = new ArrayList<Integer>();
    ArrayList<Double> strain_xx = new ArrayList<Double>();
    ArrayList<Double> strain_yy = new ArrayList<Double>();
    ArrayList<Double> strain_xy = new ArrayList<Double>();
    ArrayList<Double> cdf = new ArrayList<Double>();
    ArrayList<Double> cdfMax = new ArrayList<Double>();

    for (Node node : this.assembler.getModel().getNodesList()) {
      IMatrix values = calculateExtrapolatedResults(node, elmNodes, integrationPoints, ve);
      int nodeId = ((IntPointValues) node.getNodeValues(node.ADDITIONAL_EQUATIONS)).getIntPointValue(0);
      
      if (nodeId>0) {
        nodeIds.add(nodeId);
        strain_xx.add(values.getElement(0, 0));
        strain_yy.add(values.getElement(1, 0));
        strain_xy.add(values.getElement(2, 0));
        cdf.add(values.getElement(0, 1));
        cdfMax.add(values.getElement(0, 2));
      }
    }

    Table table = Table.create("NodesStrains").addColumns(DoubleColumn.create("node_id", nodeIds), DoubleColumn.create("strain_xx", strain_xx), DoubleColumn.create("strain_yy", strain_yy),
        DoubleColumn.create("strain_xy", strain_xy), DoubleColumn.create("cdf", cdf), DoubleColumn.create("cdf_max", cdfMax));

    return table;
  }

  /**
   * Retrieves Python stdout and stderr contents.
   */
  private static String getPythonOutput(SharedInterpreter interpreter) {
    String stdout = interpreter.getValue("sys.stdout.getvalue()", String.class);
    String stderr = interpreter.getValue("sys.stderr.getvalue()", String.class);
    return (stdout != null ? stdout : "") + (stderr != null ? stderr : "");
  }
}
