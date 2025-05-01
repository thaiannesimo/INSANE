package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.leastsquareanalysis.ValuesExtrapolator;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.Row;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;

/**
 * This class calculates a step using the standard newton raphson method, for a
 * phase field staggered solver.
 * 
 * @author Hugo Mouro Leão
 * @since July, 2020
 */
public class PhaseFieldMLStandardNewtonRaphsonStaggeredSolver extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {

  public PhaseFieldMLStandardNewtonRaphsonStaggeredSolver() {
    super();
  }
  
  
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
    String[] dualIntVarLabels = am.getDualInternalVariablesLabels();
    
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
      
      IMatrix matrix = new IMatrix(intVarLabels.length, 2);
      // Saving variable values
      for(int j = 0; j < intVarLabels.length; j++) {
        matrix.setElement(j, 0, row.getDouble(intVarLabels[j]));
        matrix.setElement(j, 1, row.getDouble(dualIntVarLabels[j]));
      }
      pointValues[i] = matrix;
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
    
    // Initializing variables for internal variables values
    String[] intVarLabels = am.getInternalVariablesLabels();
    ArrayList<ArrayList<Double>> intVar = new ArrayList<ArrayList<Double>>();
    for(int i = 0; i < intVarLabels.length; i++) {
      intVar.add(new ArrayList<Double>());
    }
    
    // Initializing variables for dual internal variables values
    String[] dualIntVarLabels = am.getDualInternalVariablesLabels();
    ArrayList<ArrayList<Double>> dualIntVar = new ArrayList<ArrayList<Double>>();
    for(int i = 0; i < dualIntVarLabels.length; i++) {
      dualIntVar.add(new ArrayList<Double>());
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
        
        // Saving internal variables values in arraylist
        IVector strainVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
        for(int i = 0; i < strainVector.getSize(); i++) {
          intVar.get(i).add(strainVector.getElement(i));
        }
        
        // Saving dual internal variables values in arraylist
        IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
        for(int i = 0; i < stressVector.getSize(); i++) {
          dualIntVar.get(i).add(stressVector.getElement(i));
        }
      }
    }
    
    Table table = Table.create("IntegrationPoints");
    table.addColumns(StringColumn.create("integrationpoint_id", gpIds));
    table.addColumns(StringColumn.create("element_id", elementIds));
    table.addColumns(DoubleColumn.create("x", x));
    table.addColumns(DoubleColumn.create("y", y));
    table.addColumns(DoubleColumn.create("z", z));
    
    // Saving internal variables values in table
    for(int i = 0; i < intVarLabels.length; i++) {
      String label = intVarLabels[i];
      table.addColumns(DoubleColumn.create(label, intVar.get(i)));
    }
    
    // Saving dual internal variables values in table
    for(int i = 0; i < dualIntVarLabels.length; i++) {
      String label = dualIntVarLabels[i];
      table.addColumns(DoubleColumn.create(label, dualIntVar.get(i)));
    }  
    return table;
  }  
  
  /**
   * Fills extrapolated results in database
   */
  private Table getExtrapolatedStrains() {
    ValuesExtrapolator ve = new ValuesExtrapolator(3);
    Table elmNodes = getElementNodesTable();
    Table integrationPoints = getIntegrationPointsTable();
    ArrayList<String> nodeIds = new ArrayList<String>();
    ArrayList<Double> strain_xx = new ArrayList<Double>();
    ArrayList<Double> strain_yy = new ArrayList<Double>();
    ArrayList<Double> strain_xy = new ArrayList<Double>();

    for(Node node : this.assembler.getModel().getNodesList()) {
        IMatrix values = calculateExtrapolatedResults(node, elmNodes, integrationPoints, ve);
        nodeIds.add(node.getLabel());
        strain_xx.add(values.getElement(0, 0));
        strain_yy.add(values.getElement(1, 1));
        strain_xy.add(values.getElement(2, 0));
    }

    Table table = Table.create("NodesStrains")
        .addColumns(
            StringColumn.create("node_id", nodeIds),
            DoubleColumn.create("strain_xx", strain_xx),
            DoubleColumn.create("strain_yy", strain_yy),
            DoubleColumn.create("strain_xy", strain_xy)
        );

    return table;
}
   
  

  
  
  protected void convergePhaseField() throws Exception {
    for (int i = 0; i < numMaxIterations; i++) {
 //chamar o ml

      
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
