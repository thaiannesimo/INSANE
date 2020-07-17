package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.ListIterator;

/**
 * This class represents a ProblemDriver used in phase-field for staggered solver.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldNonLinear extends PhysicallyNonLinear {
  
  /** A boolean used to verify in which part of phase-field solver the process is   */
  private boolean isDisplacement;

  /**
   * A method to obtain a descritive text for the additional state variable.
   * @return a String with the Additional State Variable
   */
  public String getAdditionalStateVariableLabel() {
    return "Phase-Field";
  }
  
  /**
   * Get the residual values of phase-field.
   * @param e Element.
   * @return A Vector with the residual phase-field.
   */
  public IVector residualPhaseField(Element e) {
    int sizeOfResidualVector = e.getIncidence().size();
    IVector res = new IVector (sizeOfResidualVector);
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
      IMatrix matrixB = ((PlaneStressPhaseFieldStaggeredSolver) analysisModel).getReduccedAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      Material mat = degeneration.getMaterial();
      EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
      GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
      HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
      double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
      double l0 = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
      double gc = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
      double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
      double phix = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X);
      double phiy = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y);
      IVector nablaPhi = new IVector(2);
      nablaPhi.setElement(0, phix);
      nablaPhi.setElement(1, phiy);
      IVector aux = new IVector(res.getSize());
      aux.set(shapeFunction);
      aux.scale(g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
      IVector aux2 = new IVector(matrixB.getNumCol());
      aux2.mul(matrixB.transpose3(), nablaPhi);
      aux2.scale(2 * l0 * gc / alpha.getC0());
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
  
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    if (this.isDisplacement) {
      return super.getIncrementalC(e);
    } else {
      return this.getPFIncrementalC(e);
    }
  }
  
  /**
   * This method mounts the element incremental phase-field stifness matrix for a staggered solver. 
   * @param e Element.
   * @return Stifness matrix c
   * @throws Exception
   */
  public IMatrix getPFIncrementalC(Element e) throws Exception {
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
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModel) analysisModel).getAdditionalInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      ConstitutiveModel cm = degeneration.getRepresentation().getCm();
      HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
      Material mat = degeneration.getMaterial();
      IMatrix matrixC = ((PhaseFieldStaggeredConstitutiveModel) cm).mountPFCt(analysisModel, mat, cv);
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
  
  public boolean isDisplacement() {
    return isDisplacement;
  }

  public void setDisplacement(boolean isDisplacement) {
    this.isDisplacement = isDisplacement;
  }

}
