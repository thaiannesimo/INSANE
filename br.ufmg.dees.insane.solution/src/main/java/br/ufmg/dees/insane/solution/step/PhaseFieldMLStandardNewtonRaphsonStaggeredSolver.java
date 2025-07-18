package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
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

/**
 * This class
 * 
 * @author Adalberto Horácio, Hugo Mouro, Saulo Castro
 * @since May, 2025
 */

public class PhaseFieldMLStandardNewtonRaphsonStaggeredSolver extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {

  private static final long serialVersionUID = 1L;

  @SuppressWarnings("rawtypes")
  protected void convergePhaseField() throws Exception {
    for (int i = 0; i < numMaxIterations; i++) {
      // chamar o ml
      IVector xFiPrevius = ((PhaseFieldAssembler) assembler).getXufi();
      xFiPrevius.scale(-1);
      Table toml = getExtrapolatedValues();
      toml = toml.sortOn("node_id");

      // Initialize Python session manager with a pool size of 1
      try (PythonSessionManager sessionManager = PythonSessionManager.getInstance(1)) {

        SharedInterpreter interpreter = sessionManager.getInterpreter();

        try (TablesawTableToDataFrameBinder strainsBinder = new TablesawTableToDataFrameBinder(interpreter, "strains")) {

          NumpyToJavaArrayBinder<double[]> phaseField = new NumpyToJavaArrayBinder<double[]>(interpreter, "phase_field", double[].class);

          String path = "C:\\Users\\Saulo\\UFMG\\doc\\collaboration\\Adalberto\\MLP_PF\\exp_03\\pf_prediction_pipeline.ins";

          try (@SuppressWarnings("unchecked")
          MLPredictorEngine ml = new MLPredictorEngine(path, interpreter, strainsBinder, phaseField)) {
            // Convert the Java HashMap to a Python DataFrame
            strainsBinder.update(toml);
            ml.predict();

            double[] pf = phaseField.getPythonValue();
            xFi = new IVector(pf);
            dxFi = xFi.add2(xFiPrevius);

            String dfName = strainsBinder.getPythonVariableName();
            // Execute Python commands to display and process the DataFrame
            interpreter.exec(String.format("print('DataFrame %s contents:')", dfName));
            interpreter.exec(String.format("print(%s)", dfName));
            // Capture Python stdout
            String output = getPythonOutput(interpreter);
            System.out.println("Python Output:\n" + output);
            System.out.println("Campos de Fase previsto via ML:\n");
            System.out.println(Arrays.toString(pf));

          } finally {
            sessionManager.releaseInterpreter(interpreter);
          }

        } catch (Exception e) {
          e.printStackTrace();
        }
        ((PhaseFieldAssembler) assembler).setXufi(xFi);
        this.setFiConvergence();
        this.hasChanged();
        this.setChanged();
        this.notifyObservers();
        if (!convResultFi) {
          currentIterationFi++;
        } else {
          ((PhaseFieldAssembler) assembler).getPfFp();
          this.initialXFi = this.xFi;
          currentIterationFi = 1;
          break;
        }
      }
    }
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

    IMatrix interpolatedValues = ve.recoverExtrapolatedValue(ip, points, pointValues);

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

      nodeIds.add(((IntPointValues) node.getNodeValues(node.ADDITIONAL_EQUATIONS)).getIntPointValue(0));
      strain_xx.add(values.getElement(0, 0));
      strain_yy.add(values.getElement(1, 0));
      strain_xy.add(values.getElement(2, 0));
      cdf.add(values.getElement(0, 1));
      cdfMax.add(values.getElement(0, 2));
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
