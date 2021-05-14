package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.analysismodel.PlaneStressPhaseFieldStaggeredSolver;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents an anisotropic constitutive model of Miehe et al.(2010b)
 * Article: Thermodynamically consistent phase-field models of fracture:
 * Variational principles and multi-field FE implementations. International
 * Journal for Numerical Methods in Engineering, 83(10):1273–1311, 2010b.
 * 
 * @author Hugo Mouro Leão
 * @since August, 2020
 */
public class StgPfMieheConstModel extends PhaseFieldStaggeredConstitutiveModel {
  
  public static final String P_POSITIVE = "P_POSITIVE";
  
  public static final String P_NEGATIVE = "P_NEGATIVE";
  
  public static final String PSI0_POSITIVE = "PSI0_POSITIVE";
  
  public static final String PSI0_NEGATIVE = "PSI0_NEGATIVE";
  
  public static final String TR_STRAINS = "TR_STRAINS";
  
  public static final String ACTIVE_TR_STRAINS = "ACTIVE_TR_STRAINS";
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    Tensor pPos = (Tensor) cv.get(StgPfMieheConstModel.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(StgPfMieheConstModel.P_NEGATIVE);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double tr = (Double) cv.get(StgPfMieheConstModel.TR_STRAINS);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    c.scale(lambda * this.heaviside(tr));
    c.add(pPos.scale2(2 * mi));
    c.scale(g.getFunctionValue(phi));
    c.add(pNeg.scale2(2 * mi));
    c.add(this.identityProductKronecker().scale2(lambda * this.heaviside(-1 * tr)));
    
    IMatrix resp = ((PhaseFieldStaggeredAnalysisModel) am).reduceToVoigtMatrix(c);
    return resp;
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    //Setting the deformation in map
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, e);
    
    //Calculating the strain tensor
    Tensor c = this.mountTensorCt(am, mat, cv);
    IMatrix compDefMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(e, c);
    Tensor compDef = new Tensor(2);
    compDef.setTensor(compDefMatrix);
    double tr = compDef.trace();
    cv.put(StgPfMieheConstModel.TR_STRAINS, tr);
    double actTr = e.getElement(0) + e.getElement(1);
    cv.put(StgPfMieheConstModel.ACTIVE_TR_STRAINS, actTr);
    
    //Getting P positive and negative tensors
    Tensor pPos = (Tensor) cv.get(StgPfMieheConstModel.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(StgPfMieheConstModel.P_NEGATIVE);
    
    //Calculating positive and negative deformations
    Tensor defPos = pPos.ijkldotkl(compDef);
    defPos.setValue(3, 3, 0);
    Tensor defNeg = pNeg.ijkldotkl(compDef);
    defNeg.setValue(3, 3, 0);
    
    //Calculating the strain energies
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double psi0Pos = defPos.ijdotij(defPos).getValue() * mi;
    psi0Pos += 0.5 * lambda * this.positiveRampFunction(tr) * actTr;
    cv.put(StgPfMieheConstModel.PSI0_POSITIVE, psi0Pos);
    
    double psi0Neg = defNeg.ijdotij(defNeg).getValue() * mi;
    psi0Neg += 0.5 * lambda * -1 * this.negativeRampFunction(tr) * actTr;
    cv.put(StgPfMieheConstModel.PSI0_NEGATIVE, psi0Neg);
    
    //Updating P positive and negative
    if ((psi0Pos + psi0Neg) > 0) {
    pPos = this.getPPos(compDefMatrix);
    pNeg = this.getPNeg(compDefMatrix);
    cv.put(StgPfMieheConstModel.P_POSITIVE, pPos);
    cv.put(StgPfMieheConstModel.P_NEGATIVE, pNeg);
    }
    
    //Updating effective crack driving force
    double ycur = psi0Pos;
    double ymax = (Double) previous.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    if (ycur > ymax) {
      ymax = ycur;
      cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, ymax);
    
    //Calculating stress
    IMatrix identity = new IMatrix(3,3);
    identity.setIdentity();
    Tensor sigma = new Tensor(2);
    Tensor idTensor = new Tensor(2);
    idTensor.setTensor(identity);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    
    sigma.add(pPos.ijkldotkl(compDef));
    sigma.scale(2 * mi);
    sigma.add(idTensor.scale2(lambda * this.heaviside(tr) * tr));
    sigma.scale(g.getFunctionValue(phi));
    sigma.add(idTensor.scale2(lambda * this.heaviside(-1 * tr) * tr));
    Tensor aux = new Tensor(2);
    aux = pNeg.ijkldotkl(compDef);
    aux.scale(2 * mi);
    sigma.add(aux);
    
    IVector s = new IVector(3);
    s.setElement(0, sigma.getValue(1, 1));
    s.setElement(1, sigma.getValue(2, 2));
    s.setElement(2, sigma.getValue(1, 2));
    return s;
  }

  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double ymax = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }

  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double ymax = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX); 
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    c.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc / c0);
    c.setElement(2, 2, 2 * l0 * gc / c0);
    return c;
  }
  
  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, phi);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, phix);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, phiy);

  }
  
  /**
   * Mounts the positive fourth order tensor P+ from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P+ tensor.
   */
  public Tensor getPPos(IMatrix def) {
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(def);
    IMatrix values = r3.getD();
    IMatrix vectors = r3.getV();
    Tensor p = new Tensor(4);
    for (int n = 0; n < 3; n++) {
      IVector autovector = vectors.getColumn(n);
      double autovalue = values.getElement(n, n);
      for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
          for (int k = 0; k < 3; k++) {
            for (int l = 0; l < 3; l++) {
              double value = p.getValue(i + 1, j + 1, k + 1, l + 1) + this.heaviside(autovalue) * autovector.getElement(i) * autovector.getElement(j) * autovector.getElement(k) * autovector.getElement(l);
              p.setValue(i + 1, j + 1, k + 1, l + 1, value);
            }
          }
        }
      }
    }
    return p;
  }

  
  /**
   * Mounts the negative fourth order tensor P- from the deformation matrix.
   * @param def Deformation matrix.
   * @return Fourth-order P- tensor.
   */
  public Tensor getPNeg(IMatrix def) {
    Tensor pPos = this.getPPos(def);
    Tensor pNeg = new Tensor(4);
    pNeg = pNeg.symmetricIdentity();
    pNeg.sub2(pPos);
    return pNeg;
  }
  
  /**
   * Negative ramp function.
   * @param x Double.
   * @return  f(x) = (|x| - x)/2
   */
  private double negativeRampFunction (double x) {
    double value = Math.abs(x) - x;
    return value / 2;
  }
  
  /**
   * Positive ramp function.
   * @param x Double.
   * @return  f(x) = (|x| + x)/2
   */
  private double positiveRampFunction (double x) {
    double value = Math.abs(x) + x;
    return value / 2;
  }

  /**
   * The Heaviside function.
   * @param x Double.
   * @return 0, if x < 0; 0.5, if x = 0; 1.0, if x >0.
   */
  private double heaviside(double x) {
    if (x < 0) {
      return 0;
    } else if (x == 0) {
      return 0.5;
    } else {
      return 1.0;
    }
  }
  
  /**
   * Mounts the fourth-order tensor resulting from the Kronecker product between two identity matrices.
   * @return The fourth-order tensor.
   */
  private Tensor identityProductKronecker() {
    IMatrix k = new IMatrix(3,3);
    k.setIdentity();
    Tensor i = new Tensor(2);
    i.setTensor(k);
    Tensor tensor = new Tensor(4);
    tensor = i.ijveckl(i);
    return tensor;
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    previous.put(StgPfMieheConstModel.PSI0_POSITIVE, 0.0);
    previous.put(StgPfMieheConstModel.PSI0_NEGATIVE, 0.0);
    previous.put(StgPfMieheConstModel.P_NEGATIVE, new Tensor(4));
    Tensor symmetric = new Tensor(4);
    symmetric = symmetric.symmetricIdentity();
    previous.put(StgPfMieheConstModel.P_POSITIVE, symmetric);
    previous.put(StgPfMieheConstModel.TR_STRAINS, 0.0);
    previous.put(StgPfMieheConstModel.ACTIVE_TR_STRAINS, 0.0);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    cv.put(StgPfMieheConstModel.PSI0_POSITIVE, 0.0);
    cv.put(StgPfMieheConstModel.PSI0_NEGATIVE, 0.0);
    cv.put(StgPfMieheConstModel.P_NEGATIVE, new Tensor(4));
    cv.put(StgPfMieheConstModel.P_POSITIVE, symmetric);
    cv.put(StgPfMieheConstModel.TR_STRAINS, 0.0);
    cv.put(StgPfMieheConstModel.ACTIVE_TR_STRAINS, 0.0);

  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.STRAINS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
    
    previous.put(StgPfMieheConstModel.P_NEGATIVE, cv.get(StgPfMieheConstModel.P_NEGATIVE));
    previous.put(StgPfMieheConstModel.P_POSITIVE, cv.get(StgPfMieheConstModel.P_POSITIVE));
    previous.put(StgPfMieheConstModel.PSI0_NEGATIVE, cv.get(StgPfMieheConstModel.PSI0_NEGATIVE));
    previous.put(StgPfMieheConstModel.PSI0_POSITIVE, cv.get(StgPfMieheConstModel.PSI0_POSITIVE));
    previous.put(StgPfMieheConstModel.TR_STRAINS, cv.get(StgPfMieheConstModel.TR_STRAINS));
    previous.put(StgPfMieheConstModel.ACTIVE_TR_STRAINS, cv.get(StgPfMieheConstModel.ACTIVE_TR_STRAINS));
  }
  
  /**
   * This method mounts fourth-order constitutive tangent tensor.
   * @param am Analysis Model.
   * @param mat Material.
   * @param cv A hashmap with constitutive model values.
   * @return The fourth-order constitutive tensor.
   * @throws Exception
   */
  private Tensor mountTensorCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    Tensor pPos = (Tensor) cv.get(StgPfMieheConstModel.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(StgPfMieheConstModel.P_NEGATIVE);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double tr = (Double) cv.get(StgPfMieheConstModel.TR_STRAINS);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    c.scale(lambda * this.heaviside(tr));
    c.add(pPos.scale2(2 * mi));
    c.scale(g.getFunctionValue(phi));
    c.add(pNeg.scale2(2 * mi));
    c.add(this.identityProductKronecker().scale2(lambda * this.heaviside(-1 * tr)));
    
    return c;
  }

  @Override
  public int getNumberOfVariables() {
    return 12;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 12;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStressPhaseFieldStaggeredSolver) {
      return true;
    }
    return true;
  }

  @Override
  public void check(Material mat) throws MaterialNotValid {
    if (!(mat instanceof PhaseFieldGeneralMaterial)) {
      throw new MaterialNotValid(this.getLabel() + " and " + mat.getClass());
    }
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception An Exception can be thrown
   */
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      // System.exit(0);
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    }
  }

}
