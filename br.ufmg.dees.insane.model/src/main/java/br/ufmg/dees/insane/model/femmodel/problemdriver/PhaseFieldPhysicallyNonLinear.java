package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.HashMap;
import java.util.ListIterator;

/**
 * This class represents a ProblemDriver used in phase-field for staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldPhysicallyNonLinear extends PhysicallyNonLinear {
  
  /**
   * A method to obtain a descritive text for the additional state variable.
   * @return a String with the Additional State Variable
   */
  public String getAdditionalStateVariableLabel() {
    return "Phase-Field";
  }
  
//  /**
//   * Get the residual values of phase-field.
//   * @param e Element.
//   * @return A Vector with the residual phase-field.
//   * @throws Exception 
//   */
//  public IVector getPfF(Element e) throws Exception {
//    int sizeOfResidualVector = e.getIncidence().size();
//    IVector res = new IVector (sizeOfResidualVector);
//    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
//    AnalysisModel analysisModel = e.getAnalysisModel();
//    Shape shape = e.getShape();
//    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//    while (gns.hasNext()) {
//      Degeneration degeneration = gns.next();
//      
//      //Update Values
//      IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
//      Representation repr = degeneration.getRepresentation();
//      Material mat = degeneration.getMaterial();
//      HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
//      HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
//      ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
//      
//      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix matrixBred = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getReduccedAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//      EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
//      GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
//      double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
//      double l0 = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
//      double gc = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
//      double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
//      IVector nablaPhi = getReducedPhaseFieldGradient(analysisModel, def);
//      IVector aux = new IVector(res.getSize());
//      aux.set(shapeFunction);
//      aux.scale(g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
//      IVector aux2 = new IVector(matrixBred.getNumCol());
//      aux2.mul(matrixBred.transpose3(), nablaPhi);
//      aux2.scale(2 * l0 * gc / alpha.getC0());
//      aux.add(aux2);
//      aux.scale(-1.0);
//      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
//      double weight = degeneration.getRepresentation().getWeight();
//      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
//      double coeff = e.getElmCoefficient();
//      aux.scale(intFactor * weight * jac * coeff);
//      res.add(aux);
//    }
//    return res;
//  }
//  
  /**
   * Get the residual values of phase-field.
   * @param e Element.
   * @return A Vector with the residual phase-field.
   * @throws Exception 
   */
  public IVector getPfF(Element e) throws Exception {
    int sizeOfResidualVector = e.getIncidence().size();
    IVector res = new IVector (sizeOfResidualVector);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      
      //Update Values
      IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
      Representation repr = degeneration.getRepresentation();
      Material mat = degeneration.getMaterial();
      HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
      HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
      ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
      
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixBred = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getReduccedAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      
      double dwdphi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.DW_DPHI);
      IVector dwdnablaphi = (IVector) cv.get(PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI);
      
      IVector aux = new IVector(res.getSize());
      aux.set(shapeFunction);
      aux.scale(dwdphi);
      
      IVector aux2 = new IVector(matrixBred.getNumCol());
      aux2.mul(matrixBred.transpose3(), dwdnablaphi);
      
      aux.add(aux2);
      aux.scale(-1.0);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      aux.scale(intFactor * weight * jac * coeff);
      res.add(aux);
    }
    return res;
  }
  
  /**
   * Update the phase-field variables of the element
   * @param e The element
   */
  public void updatePfConstitutiveVariables(Element e) {
    try {
      ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
      AnalysisModel analysisModel = e.getAnalysisModel();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        //Update Values
        IVector def = this.calculatesPfGradients(e, degeneration, analysisModel);
        Representation repr = degeneration.getRepresentation();
        Material mat = degeneration.getMaterial();
        HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
        HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
        ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
      }
    } catch (Exception e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }
  }
  
  /**
   * This method mounts the element incremental phase-field stifness matrix for a staggered solver. 
   * @param e Element.
   * @return Stifness matrix c
   * @throws Exception
   */
  public IMatrix getPfIncrementalC(Element e) throws Exception {
    int matrixSize = e.getIncidence().size();
    IMatrix stiffnessMatrix = new IMatrix(matrixSize, matrixSize);
    IMatrix finalStiffnessMatrix = new IMatrix(matrixSize, matrixSize);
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
      IMatrix matrixT = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getAdditionalTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      IMatrix matrixC = ((PhaseFieldPrescribedDegeneration) degeneration).mountPfCt();
      IMatrix k1 = new IMatrix(matrixSize, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    return (finalStiffnessMatrix);
  }
  
  /**
   * Calculates the Phase Field deformation vector.
   * @param e Element.
   * @param dgn Phase field degeneration.
   * @param am Analysis Model
   * @return
   * @throws Exception
   */
  public IVector calculatesPfGradients(Element e, Degeneration dgn, AnalysisModel am) throws Exception {
    Representation repr = dgn.getRepresentation();
    Shape shp = e.getShape();
    IMatrix c = e.getCartesianNodalCoordsMatrix();
    double[] natCoords = repr.getNaturalcoords().toDouble();
    IMatrix d = shp.getDerivedShapeFunction(natCoords, c);
    IMatrix d2 = shp.getSecondDerivedShapeFunction(natCoords, c);
    IVector n = shp.getShapeFunction(natCoords, c);
    IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModel) am).getAdditionalInternalVariablesOperator(d, d2, n, c);
    IVector disp = new IVector(this.getAdditionalStateVariables(e));
    IVector def = matrixB.mul(disp);
    return def;
  }
  
  /**
   * Return the nodal additional state variable of this Element.
   * 
   * @return state variables array
   */
  public double[] getAdditionalStateVariables(Element e) {
    double[] elmNodeStateVariables = new double[e.getIncidence().size()];
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int k = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      elmNodeStateVariables[k] = node.getNode().getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
      k++;
    }
    return (elmNodeStateVariables);
  }
  
  /**
   * Returns the reduced phase-field gradient (nabla phi) to be used in 
   * the method getPfF.
   * @param am The analysis model.
   * @param e The vector obtained with calculatesPfGradients method. This vector
   * is composed by [phi phi_x phi_y] for a 2D analysis and [phi phi_x phi_y phi_z]
   * for a 3D analysis.
   * @return The reduced phase field gradient [phi_x phi_y] or [phi_x phi_y phi_z]
   */
  public IVector getReducedPhaseFieldGradient(AnalysisModel am, IVector e) {
    int dim = am.getDominion();
    IVector nablaPhi = new IVector(dim);
    for (int i=0; i<dim; i++) {
      nablaPhi.setElement(i, e.getElement(i+1));
    }
    return nablaPhi;
  }
  
  
 public IVector getElementSelfWeigth(Element e) throws Exception {
    
    AnalysisModel analysisModel = e.getAnalysisModel();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    Shape shape = e.getShape();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    IVector eSW = new IVector(e.getNumberOfDegreesOfFreedom());
    
    while (gns.hasNext()) {

      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      
      IVector dirX = shapeFunction.scale2(0);
      IVector dirY = shapeFunction.scale2(-1);
      IVector dirXY = new IVector(dirX.getSize() + dirY.getSize());
      
      for (int i = 0; i < shapeFunction.getSize(); i++) {
         dirXY.setElement(2*i, dirX.getElement(i));
         dirXY.setElement(2*i+1, dirY.getElement(i));
      }
      
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        dirXY.scale(intFactor * weight * jac * coeff); //taking into account the thickness (volume integral)
        eSW.add(dirXY);
    }
      eSW.scale(23520);
      return eSW;
  }
  
}
