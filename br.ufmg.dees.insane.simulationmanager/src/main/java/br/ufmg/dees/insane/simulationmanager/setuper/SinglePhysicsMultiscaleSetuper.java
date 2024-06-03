package br.ufmg.dees.insane.simulationmanager.setuper;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.boundarygetter.BoundaryGetter;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

public class SinglePhysicsMultiscaleSetuper extends SinglePhysicsSetuper {

  @Override
  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc, double time) {
    // TODO Auto-generated method stub

  }

  @Override
  public void resetToDefaultValues(Model model) {
    // TODO Auto-generated method stub

  }

  @Override
  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    if(model instanceof FemModel) {
      SinglePhysicsFemSetuper setuper = new SinglePhysicsFemSetuper();
      setuper.applyBoundaryConditions(model, solution, conditions, stateVarBcId, dualVarBcId);
    }

  }

  @Override
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
    // TODO Auto-generated method stub

  }

  public void downscale() {
    // TODO Auto-generated method stub

  }
  
  /**
   * Homogenize RVE information, saved in constitutive variables.
   * @param model The model to be homogenized
   * @param key The key of the value, in constitutive variables
   * @return The homogenized vector.
   */
  public static IVector HomogenizeRVEVector(Model model, String key) {
    int vectorSize = ((IVector) model.getElementsList().get(0).getDegenerations()
        .get(0).getRepresentation().getConstitutiveVariables(key)).getSize();
    IVector integrating = new IVector(vectorSize);
    integrating.zero();
    
    double totalVolume = 0.0;
    
    for(Element e : model.getElementsList()) {
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();
      
      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while(iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        IVector cv = (IVector) dg.getRepresentation().getConstitutiveVariables(key);
        
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        cv = cv.scale2(weight * jac * intFactor * coeff);
        
        integrating.add(cv);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }
  
  /**
   * Homogenize RVE information, saved in constitutive variables.
   * @param model The model to be homogenized
   * @param key The key of the value, in constitutive variables
   * @return The homogenized scalar.
   */
  public static double HomogenizeRVEScalar(Model model, String key) {
    double integrating = 0.0;
    double totalVolume = 0.0;
    for(Element e : model.getElementsList()) {
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();
      
      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while(iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        double cv = (double) dg.getRepresentation().getConstitutiveVariables(key);
        
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        cv = cv * weight * jac * intFactor * coeff;
        
        integrating += cv;
      }
    }
    return integrating / totalVolume;
  }
  
  /**
   * Get the displacement to be applied in boundary.
   * @param am The analysis model.
   * @param e The homogenized strains vector.
   * @param boundaryPoint The boundary point.
   * @param referencePoint The reference point.
   * @return The displacement of a point.
   */
  public IVector getBoundaryDisplacement(AnalysisModel am, IVector e, IPoint3d boundaryPoint, IPoint3d referencePoint) {
    IMatrix eMatrix = am.getActiveInternalVariablesTensor(e);
    IVector x = new IVector(am.getDominion());
    for(int i = 0; i < x.getSize(); i++) {
      x.setElement(i, boundaryPoint.getCoords()[i] - referencePoint.getCoords()[i]);
    }
    IVector disp = eMatrix.mul(x);
    return disp;
  }
  
  /**
   * Get the boundary phase-field.
   * @param am The analysis model.
   * @param homogenizedPhi The homogenized phase-field variable.
   * @param homogenizedNablaPhi The homogenized phase-field gradient.
   * @param boundaryPoint The boundary point.
   * @param referencePoint The reference point.
   * @return The homogenized phase-field.
   */
  public double getBoundaryPhaseField(AnalysisModel am, double homogenizedPhi, IVector homogenizedNablaPhi, IPoint3d boundaryPoint, IPoint3d referencePoint) {
    IVector x = new IVector(am.getDominion());
    for(int i = 0; i < x.getSize(); i++) {
      x.setElement(i, boundaryPoint.getCoords()[i] - referencePoint.getCoords()[i]);
    }
    double phi = homogenizedPhi + homogenizedNablaPhi.dot(x);
    return phi;
  }
  
  /**
   * Returns the boundary nodes of the model.
   * @param model The model.
   * @return Array list with the boundary nodes.
   */
  public ArrayList<Node> getBoundaryNodes(Model model) {
    BoundaryGetter bg = new BoundaryGetter();
    for(Element e : model.getElementsList()) {
      ArrayList<ElementLine> lines = e.getShape().getLines(e.getIncidence());
      for(ElementLine line : lines) {
        var startNode = line.getNodes().get(0).getNode();
        var endNode = line.getNodes().get(1).getNode();
        bg.insertEdge(startNode, endNode);
      }
    }
    return bg.getBoundaryNodes();
  }
  
  /**
   * Returns the homogenized microscale constitutive matrix.
   * 
   * See Schröder, J. (2014). A numerical two-scale homogenization scheme: the FE2-method.
   * In: Schröder, J., Hackl, K. (eds) Plasticity and Beyond.
   * CISM International Centre for Mechanical Sciences, vol 550.
   * Springer, Vienna. https://doi.org/10.1007/978-3-7091-1625-8_1
   * 
   * @param microModel The microscale model.
   * @return Constitutive matrix fluctuation.
   * @throws Exception
   */
  public IMatrix getHomogenizedConstitutiveMatrix(Model microModel) throws Exception  {
    IMatrix integrating = new IMatrix(3,3);
    integrating.setZero();    
    double totalVolume = 0.0;
    
    for(Element e : microModel.getElementsList()) {
      totalVolume += e.getVolume();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
      AnalysisModel analysisModel = e.getAnalysisModel();
      
      ListIterator<Degeneration> iterator = e.getDegenerations().listIterator();
      while(iterator.hasNext()) {
        Degeneration dg = iterator.next();
        double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        Material mat = dg.getMaterial();
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
        IMatrix c = dg.getRepresentation().getCm().mountCt(analysisModel, mat, cv);
        
        // K matrix
        IMatrix k = new IMatrix(derivedShapeFunction.transpose3());
        k.mul(c);
        k.mul(derivedShapeFunction);
        k = k.inverseJama();
        
        // L matrix
        IMatrix l = new IMatrix(c);
        l.mul(derivedShapeFunction);
        
        IMatrix aux = new IMatrix(l);
        aux.mul(k);
        aux.mul(l.transpose3());
        aux.scale(-1.0);
        
        // Taylor counterpart
        aux.add(c);
        
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, dg.getGeometricProperties());
        double weight = dg.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        aux.scale(weight * jac * intFactor * coeff);

        integrating.add(aux);
      }
    }
    return integrating.scale2(1.0 / totalVolume);
  }
  
  /**
   * Set the models in the microscale.
   * @param dataManager The data manager.
   * @param microModel The micromodel to be set.
   * @throws Exception
   */
  public static void setMicroscaleModels(MultiscaleDataManager dataManager, Model microModel) throws Exception {

    Model macroModel = dataManager.getModel();

    for (Element element : macroModel.getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        
        Model clone = ((FemModel) microModel).cloneModel();

        String key = dg.getLabel();
        dataManager.setMicroscaleModel(key, clone);
      }
    }

  }
  

  public void setInitialConstitutiveMatrix() {
    // TODO Auto-generated method stub
    //a ideia aqui é setar os tensores constitutivos iniciais de cada RVE nos pontos de Gauss
    //correspondentes através da 'key'
    // pensei que as degenerações da macro poderiam ser do tipo 'microscale' or 'RVE', que extenderiam
    //a prescribed degeneration
  }

}
