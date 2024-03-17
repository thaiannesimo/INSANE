package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.modeldatamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ListIterator;
import java.util.Observable;

public class MultiscaleSimulationManager extends SimulationManager {

  private MultiscaleDataManager dataManager;
  private Solution macroscaleSolution;
  
  public void init() {
    macroscaleSolution.addObserver(this);
  }
  
  public void execute() {
    
    try {
      
      macroscaleSolution.execute();
      
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    
  }
  
  public void update(Observable arg0, Object arg1) {
    var conv = ((StaticEquilibriumPath)arg0).getStep().getConvergence();
    if(conv) {
      downscale();
      System.out.println("Passar informações para microescala");
      System.out.println("Convergir modelo da microescala");
      System.out.println("Passando informações para a macroescala");
      System.out.println("Calculando residuo");
      System.out.println("Testando convergência global");
    }
  }
  
  private void downscale() {
    for(Element e : dataManager.getModel().getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        IVector stress = (IVector) dg.getRepresentation().getConstitutiveVariables("DIVAR");
        Model microscaleModel = dataManager.getMicroscaleModel(dg.getLabel());
        setStressToMicroscale(stress, microscaleModel);
      }
    }
  }
  
  private void setStressToMicroscale(IVector stress, Model microscaleModel){
    for(Element e : microscaleModel.getElementsList()) {
      IVector internalForce = getElementInternalForce(e, stress);
      int readPosition = 0;
      for(ElementNode elmNode : e.getIncidence()) {
        Node node = elmNode.getNode();
        DoublePointValues dvar = (DoublePointValues)node.getNodeValues(Node.DUAL_VARIABLE);
        for(int i = 0; i < dvar.getSize(); i++) {
          dvar.setPointValueAsDouble(i, dvar.getDoublePointValue(i) + internalForce.getElement(readPosition));
          readPosition++;
        }  
      }
    }
  }
  
  private IVector getElementInternalForce(Element e, IVector stress) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      matrixB.transpose();
      IVector f = new IVector(numberOfDegreesOfFreedom);
      f.mul(matrixB, stress);
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      internalForce.add(f);
    }
    return internalForce;
  }

  public Solution getMacroscaleSolution() {
    return macroscaleSolution;
  }

  public void setMacroscaleSolution(Solution macroscaleSolution) {
    this.macroscaleSolution = macroscaleSolution;
  }

  public MultiscaleDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(MultiscaleDataManager dataManager) {
    this.dataManager = dataManager;
  }

}
