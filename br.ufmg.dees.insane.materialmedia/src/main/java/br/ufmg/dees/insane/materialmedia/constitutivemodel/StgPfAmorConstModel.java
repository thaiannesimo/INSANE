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
 * This class represents an anisotropic constitutive model of Lancioni and Royer-Carfagni (2009)
 * Article: The variational approach to fracture mechanics. A practical application to the
 * French Panthéon in Paris. Journal of Elasticity, 95(1):1–30, 2009. 
 * @author Hugo Mouro Leão
 * @since September, 2020
 */
public class StgPfAmorConstModel extends PhaseFieldStaggeredConstitutiveModel {
  
  public static final String PSI0_POSITIVE = "PSI0_POSITIVE";
  
  public static final String STRAIN_TRACE = "STRAIN_TRACE";
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    this.check(am, mat);
    Tensor c = this.mountTensorCt(am, mat, cv);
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
    Tensor compDefTensor = new Tensor(2);
    compDefTensor.setTensor(compDefMatrix);
    double tr = compDefTensor.trace();
    cv.put(StgPfAmorConstModel.STRAIN_TRACE, tr);
    IMatrix activeDefMatrix = am.getActiveInternalVariablesTensor(e);
    Tensor activeDefTensor = new Tensor(2);
    activeDefTensor.setTensor(activeDefMatrix);
    double actTr = activeDefTensor.trace();
    
    //Calculating the strain energies
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double k = lambda + 2 * mi / 3;
    IMatrix identity = new IMatrix(3,3);
    identity.setIdentity();
    Tensor idTensor = new Tensor(2);
    idTensor.setTensor(identity);
    
    Tensor deviatoricTensor = new Tensor(2);
    deviatoricTensor.setTensor(compDefMatrix);
    deviatoricTensor.add(idTensor.scale2(-1 * tr / 3));
    deviatoricTensor.setValue(3, 3, 0.0);
    double psi0Pos = mi * deviatoricTensor.ijdotij(deviatoricTensor).getValue();
    double aux = 0.5 * lambda * tr * actTr + mi * (2 * tr * actTr / 3 - 2 * tr * tr / 9);
    psi0Pos = psi0Pos + this.heaviside(tr) * aux;
    cv.put(StgPfAmorConstModel.PSI0_POSITIVE, psi0Pos);
    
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
    Tensor sigma = new Tensor(2);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    
    
    sigma = idTensor.scale2(-1 * tr / 3);
    sigma.add(compDefTensor);
    sigma.scale(2 * mi);
    sigma.add(idTensor.scale2(k * this.heaviside(tr) * tr));
    sigma.scale(g.getFunctionValue(phi));
    sigma.add(idTensor.scale2(k * this.heaviside(-1 * tr) * tr));    
    
    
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
    previous.put(StgPfAmorConstModel.PSI0_POSITIVE, 0.0);
    previous.put(StgPfAmorConstModel.STRAIN_TRACE, 0.0);
    
    cv.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, new IVector(3));
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y, 0.0);
    cv.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, 0.0);
    cv.put(StgPfAmorConstModel.PSI0_POSITIVE, 0.0);
    cv.put(StgPfAmorConstModel.STRAIN_TRACE, 0.0);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(PhaseFieldStaggeredConstitutiveModel.STRAINS, cv.get(PhaseFieldStaggeredConstitutiveModel.STRAINS));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y_MAX, cv.get(PhaseFieldStaggeredConstitutiveModel.Y_MAX));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X));
    previous.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y));
    previous.put(PhaseFieldStaggeredConstitutiveModel.Y, cv.get(PhaseFieldStaggeredConstitutiveModel.Y));
    previous.put(StgPfAmorConstModel.PSI0_POSITIVE, cv.get(StgPfAmorConstModel.PSI0_POSITIVE));
    previous.put(StgPfAmorConstModel.STRAIN_TRACE, cv.get(StgPfAmorConstModel.STRAIN_TRACE));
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
    double k = lambda + 2 * mi / 3;
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    Tensor symmetric = new Tensor(4);
    symmetric = symmetric.symmetricIdentity();
    double tr = (Double) cv.get(StgPfAmorConstModel.STRAIN_TRACE);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    c.scale(-1/3);
    c.add(symmetric);
    c.scale(2 * mi);
    c.add(this.identityProductKronecker().scale2(k * this.heaviside(tr)));
    c.scale(g.getFunctionValue(phi));
    c.add(this.identityProductKronecker().scale2(k * this.heaviside(-1 * tr)));
        
    return c;
  }

  @Override
  public int getNumberOfVariables() {
    return 8;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 8;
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
