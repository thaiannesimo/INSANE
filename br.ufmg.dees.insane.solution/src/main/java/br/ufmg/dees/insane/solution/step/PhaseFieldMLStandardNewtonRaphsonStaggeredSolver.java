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
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.PythonVariableBinder;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.TablesawTableToDataFrameBinder;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.leastsquareanalysis.ValuesExtrapolator;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;

import tech.tablesaw.api.BooleanColumn;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.IntColumn;
import tech.tablesaw.api.LongColumn;
import tech.tablesaw.api.Row;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;
import tech.tablesaw.columns.Column;

import java.util.stream.Collectors;
import java.util.Arrays;

import jep.Interpreter;
import jep.JepException;
import jep.SharedInterpreter;


/**
 * This class 
 * @author Adalberto Horácio 
 * @since May, 2025
 */

public class PhaseFieldMLStandardNewtonRaphsonStaggeredSolver extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {


  private static final long serialVersionUID = 1L;
  
  /**
   * Calculates the extrapolated results.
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
    List<String> elementIds = (List<String>) elmNodes.
        where(t -> t.stringColumn("node_id").isEqualTo(node.getLabel()))
        .column("element_id").asList();
    
    // Getting gauss points results
    Table values = integrationPoints.where(t -> t.stringColumn("element_id").isIn(elementIds));
    
    // Defining interest point
    IPoint3d ip = new IPoint3d(node.getX(), node.getY(), node.getZ());
    
    // Defining interpolation points and values
    IPoint3d[] points = new IPoint3d[values.rowCount()];
    IMatrix[] pointValues = new IMatrix[values.rowCount()];
    for(int i = 0; i < values.rowCount(); i++) {
      Row row = values.row(i);
      IPoint3d point3d = new IPoint3d(row.getDouble("x"), row.getDouble("y"), row.getDouble("z"));
      points[i] = point3d;
      
      IMatrix strainMatrix = new IMatrix(intVarLabels.length, 3);
      // Saving variable values
      for(int j = 0; j < intVarLabels.length; j++) {
        strainMatrix.setElement(j, 0, row.getDouble(intVarLabels[j]));
      }
      strainMatrix.setElement(0, 1, row.getDouble("cdf"));
      strainMatrix.setElement(0, 2, row.getDouble("cdf_max"));
      pointValues[i] = strainMatrix;
      
    }
    
    IMatrix interpolatedValues = ve.recoverExtrapolatedValue(ip, points, pointValues);
    
    return interpolatedValues;
  }
  
  
  
  private Table getElementNodesTable() {
    ArrayList<String> elementIds = new ArrayList<String>();
    ArrayList<String> nodeIds = new ArrayList<String>();
    
    ListIterator<Element> elementList = this.assembler.getModel().getElementsList().listIterator();
    while(elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<ElementNode> nodes = element.getIncidence().listIterator();
      while(nodes.hasNext()) {
        Node node = nodes.next();
        elementIds.add(element.getLabel());
        nodeIds.add(node.getLabel());
      }
    }
    
    Table table = Table.create("ElementNodes")
        .addColumns(
            StringColumn.create("element_id", elementIds),
            StringColumn.create("node_id", nodeIds)
            );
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
    ArrayList<Double> cdf = new ArrayList<Double>();
    ArrayList<Double> cdfMax = new ArrayList<Double>();
    
    // Initializing variables for internal variables values
    String[] intVarLabels = am.getInternalVariablesLabels();
    ArrayList<ArrayList<Double>> intVar = new ArrayList<ArrayList<Double>>();
    for(int i = 0; i < intVarLabels.length; i++) {
      intVar.add(new ArrayList<Double>());
    }
       
    ListIterator<Element> elementList = this.assembler.getModel().getElementsList().listIterator();
    while(elementList.hasNext()) {
      Element element = elementList.next();
      ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
      while(degenerations.hasNext()) {
        Degeneration dg = degenerations.next();
        elementIds.add(element.getLabel());
        gpIds.add(dg.getLabel());
        x.add(dg.getRepresentation().getCartesianCoords().getX());
        y.add(dg.getRepresentation().getCartesianCoords().getY());
        z.add(dg.getRepresentation().getCartesianCoords().getZ());
        cdf.add((Double)dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y));
        cdfMax.add((Double)dg.getRepresentation().getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
        
        // Saving internal variables values in arraylist
        IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for(int i = 0; i < strainVector.getSize(); i++) {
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
    table.addColumns(DoubleColumn.create("cdf", cdf));
    table.addColumns(DoubleColumn.create("cdf_max", cdfMax));
    
    // Saving internal variables values in table
    for(int i = 0; i < intVarLabels.length; i++) {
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
    
    for(Node node : this.assembler.getModel().getNodesList()) {
        IMatrix values = calculateExtrapolatedResults(node, elmNodes, integrationPoints, ve);
        
        nodeIds.add(((IntPointValues) node.getNodeValues(node.ADDITIONAL_EQUATIONS)).getIntPointValue(0));
        strain_xx.add(values.getElement(0, 0));
        strain_yy.add(values.getElement(1, 0));
        strain_xy.add(values.getElement(2, 0));
        cdf.add(values.getElement(0, 1));
        cdfMax.add(values.getElement(0, 2));
    }

    Table table = Table.create("NodesStrains")
        .addColumns(
            DoubleColumn.create("node_id", nodeIds),
            DoubleColumn.create("strain_xx", strain_xx),
            DoubleColumn.create("strain_yy", strain_yy),
            DoubleColumn.create("strain_xy", strain_xy),
            DoubleColumn.create("cdf", cdf),
            DoubleColumn.create("cdf_max", cdfMax)
        );

    return table;
}
   
  
  @SuppressWarnings("rawtypes")
protected void convergePhaseField() throws Exception {
    for (int i = 0; i < numMaxIterations; i++) {
 //chamar o ml
      IVector xFiPrevius = new IVector(xFi);
      xFiPrevius.scale(-1);
      Table toml = getExtrapolatedValues();
      toml = toml.sortOn("node_id");
      
      //  Initialize Python session manager with a pool size of 1
      try (PythonSessionManager sessionManager = PythonSessionManager.getInstance(1)) {

          SharedInterpreter interpreter = sessionManager.getInterpreter();

          try (TablesawTableToDataFrameBinder strainsBinder = new TablesawTableToDataFrameBinder(interpreter, "strains")) {
        	  
        	  NumpyToJavaArrayBinder<double[]> phaseField = new NumpyToJavaArrayBinder<double[]>(interpreter, "phase_field", double[].class);
        	  
        	  String path = "C:\\Users\\Saulo\\UFMG\\doc\\collaboration\\Adalberto\\MLP_PF\\exp_03\\pf_prediction_pipeline.ins";
        	  
			  try (@SuppressWarnings("unchecked")
			MLPredictorEngine ml = new MLPredictorEngine ( path, interpreter, strainsBinder, phaseField)) {
				// Convert the Java HashMap to a Python DataFrame
				  strainsBinder.update(toml);
				  ml.predict();
				

              double[] pf = phaseField.getPythonValue();
              xFi = new IVector(pf);
              dxFi = xFi.add2(xFiPrevius);
              
              String dfName = strainsBinder.getPythonVariableName();
              // ✅ Execute Python commands to display and process the DataFrame
              interpreter.exec(String.format("print('DataFrame %s contents:')", dfName));
              interpreter.exec(String.format("print(%s)", dfName));
              // ✅ Capture Python stdout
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
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        break;
      }
      }
      }
    }

  
  public static void setTablesawTableAsPandasDF(SharedInterpreter interp, Table table, String dfName) throws JepException {
	    Map<String, List<Double>> data = new HashMap<>();

	    for (Column<?> col : table.columns()) {
	        List<Double> values = new ArrayList<>();
	        for (int i = 0; i < col.size(); i++) {
	            Double val = (Double) col.get(i);
	                values.add(val);
	    
	        }
	        data.put(col.name(), values);
	    }
	    ArrayList<Double> test = new ArrayList<Double>();
	    test.add(1.0);
	    test.add(2.0);
	    test.add(3.0);
	    interp.exec("import joblib as jb");
	    interp.exec("import pandas as pd");
	    interp.set("data_dict", data);
	    // interp.exec("jb.dump(data_dict, 'C://temp//test2.ins')");
	    // interp.exec(dfName + " = pd.data_dict");
	    interp.exec("df = pd.DataFrame.from_dict(data_dict,orient = 'index')");
	    // Somente depois de convertido em DataFrame, fazer dump
	    interp.exec("jb.dump(df, 'C://temp//test2.ins')");
	}
 
  /**
   * Recupera um DataFrame do Python (via JEP) e converte em Table (Tablesaw)
   */
  public static Table getPandasDataFrameAsTable(SharedInterpreter interp, String dfName) throws JepException {
      interp.exec("df_as_dict = " + dfName + ".to_dict(orient='list')");

      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) interp.getValue("df_as_dict");

      List<Column<?>> columns = new ArrayList<>();

      for (Map.Entry<String, Object> entry : map.entrySet()) {
          String colName = entry.getKey();
          Object value = entry.getValue();

          if (!(value instanceof List<?>)) continue;

          List<?> list = (List<?>) value;
          Object first = list.stream().filter(Objects::nonNull).findFirst().orElse(null);

          Column<?> column;

          if (first instanceof Integer || first instanceof Long || first instanceof Short) {
              IntColumn intCol = IntColumn.create(colName);
              for (Object obj : list) {
                  if (obj == null) intCol.appendMissing();
                  else intCol.append(((Number) obj).intValue());
              }
              column = intCol;
          } else if (first instanceof Float || first instanceof Double || first instanceof Number) {
              DoubleColumn dblCol = DoubleColumn.create(colName);
              for (Object obj : list) {
                  if (obj == null) dblCol.appendMissing();
                  else dblCol.append(((Number) obj).doubleValue());
              }
              column = dblCol;
          } else if (first instanceof Boolean) {
              BooleanColumn boolCol = BooleanColumn.create(colName);
              for (Object obj : list) {
                  if (obj == null) boolCol.appendMissing();
                  else boolCol.append((Boolean) obj);
              }
              column = boolCol;
          } else {
              StringColumn strCol = StringColumn.create(colName);
              for (Object obj : list) {
                  if (obj == null) strCol.appendMissing();
                  else strCol.append(obj.toString());
              }
              column = strCol;
          }

          columns.add(column);
      }

      return Table.create("ImportedFromPython", columns);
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

 
    

