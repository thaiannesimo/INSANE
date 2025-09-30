package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;


import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * This class calculates a step using the standard newton raphson method, for a phase field staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldStandardNewtonRaphsonStaggeredSolver extends StandardNewtonRaphson {

  protected IVector xFi;
  protected IVector initialXFi;
  protected IVector dxFi;
  protected IVector fFi;
  protected int currentIterationFi;
  protected int currentGlobalIteration;
  protected IMatrix cuuFi;
  private boolean convResultDisp;
  protected boolean convResultFi;
  protected boolean bothConvergence;
  private double globalTolerance;
  
  
  //=== helpers de CSV ===
  private static final Object CSV_LOCK = new Object();
  private static final Path LOG_DIR = Paths.get(System.getProperty("user.home"), "phasefield-logs");
  private static final Path SUMMARY_CSV = LOG_DIR.resolve("convergence_summary.csv");
  private static final Path ITER_CSV    = LOG_DIR.resolve("convergence_iterations.csv");
  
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
  

  public PhaseFieldStandardNewtonRaphsonStaggeredSolver() {
	  this.globalTolerance = -1;
	  PhaseFieldStaggeredConstitutiveModel.historicSolver = true;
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
   * This method converges the phase-field variables.
   * @throws Exception
   */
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
      // iterations phase field
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
      dxFi = new IVector(xFi.getSize());
      fFi = new IVector(xFi.getSize());
      fFi = ((PhaseFieldAssembler) assembler).getPfFp();
      cuuFi = ((PhaseFieldAssembler) assembler).getPfIncrementalCuu();

      // calculating dxFi
      this.getDxFi();

      xFi.add(dxFi);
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

      
      if (!convResultFi) {
        currentIterationFi++;
      } else {
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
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
        currentGlobalIteration = 1;
        return;
      }
    }
    if (!bothConvergence) {
      convResult = false;
    }
  }
  
 

  /**
   * Calculates the increment of phase-field.
   */
  protected void getDxFi() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(cuuFi, fFi);
    sel.solveEquations();
    dxFi = sel.getXVector();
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
   * Sets the global convergence.
   */
  public void setBothConvergence() {
    Convergence conv = new Convergence(globalTolerance);
    if (convType == FORCE) {
      bothConvergence = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
        bothConvergence = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      bothConvergence = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    } else {
      bothConvergence = false;
    }
    
    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.0000E00");
    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + ", G. Error = " + fmt.format(conv.getError()));
  }

  /**
   * Sets the initial vector with values of PF.
   * @param initialXFi PF initial vector.
   */
  public void setInitialXFi(IVector initialXFi) {
    this.initialXFi = initialXFi;
  }

  /**
   * Get the current iteration in PF iterations.
   * @return Current PF iteration.
   */
  public int getCurrentIterationFi() {
    return currentIterationFi;
  }

  /**
   * Set the current iteration in PF iterations.
   * @param currentIterationFi Current PF iteration.
   */
  public void setCurrentIterationFi(int currentIterationFi) {
    this.currentIterationFi = currentIterationFi;
  }

  /**
   * Get the current global iteration.
   * @return current global iteration.
   */
  public int getCurrentGlobalIteration() {
    return currentGlobalIteration;
  }

  /**
   * Sets the current global iteration.
   * @param currentGlobalIteration Current global iteration.
   */
  public void setCurrentGlobalIteration(int currentGlobalIteration) {
    this.currentGlobalIteration = currentGlobalIteration;
  }
  
  /**
   * The initial vector with values of PF.
   * @return PF initial vector.
   */
  public IVector getInitialXFi() {
    return initialXFi;
  }
  
  /**
   * The global tolerance.
   * @return A double with the global tolerance value.
   */
  public double getGlobalTolerance() {
	return globalTolerance;
  }
  
  /**
   * Sets the global tolerance.
   * @param globalTolerance Global tolerance value.
   */
  public void setGlobalTolerance(double globalTolerance) {
	this.globalTolerance = globalTolerance;
  }
  
  /**
   * Verify if the displacement converged.
   * @return boolean
   */
  public boolean isConvResultDisp() {
    return convResultDisp;
  }

  public IVector getfFi() {
    return fFi;
  }
  
  
}
