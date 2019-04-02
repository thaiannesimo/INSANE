package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/** This class represents a orthotropic constitutive model in Plane Stress.
 * @author Livia Ramos Santos Pereira.
 * @since 01/04/2019.
 *
 */
public class MlfoCmTensorialDamageFilterSmearedCracking extends MlfoCmTensorialDamageFilter implements Serializable {
  
  private static final long serialVersionUID = 1L;

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** W_1 variável de dano na direção 1. */
  public static final String W_1 = "W1";

  /** W_2 variável de dano na direção 2. */
  public static final String W_2 = "W2";

  /** DW_1 derivada da variável de dano na direção 1. */
  //onde usar?? devo calcular de novo como fiz?
  public static final String DW_1 = "DW1";

  /** DW_1 derivada da variável de dano na direção 2. */
  public static final String DW_2 = "DW2";

  public static final String KAPPA_1 = "KAPPA_1";

  public static final String KAPPA_2 = "KAPPA_2";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

  public static final String IS_DAMAGE = "IS_DAMAGE";
  
  private DamageEffectTensor damageEffect;
  
  //private boolean isFirst1 = true;
  //private boolean isFirst2 = true;

  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilterSmearedCracking() {
    this.setSymmetrized(true);
  }
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix);
    secantTensor = secantTensor.ijmndotklmn(damageEffectTensor);
    return secantTensor;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor M1.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness1.
   */
  public Tensor directionRateChangeStiffness1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor directionRateChangeStiffness1 = new Tensor(4);
    Tensor derivedDamageEffectTensor1 = this.damageEffect.getDerivedDamageEffectTensor1(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    directionRateChangeStiffness1 = (derivedDamageEffectTensor1.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(damageEffectTensor);
    directionRateChangeStiffness1.ijkladdijkl((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(derivedDamageEffectTensor1));
    
    return directionRateChangeStiffness1;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor M2.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness2.
   */
  public Tensor directionRateChangeStiffness2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //directionRateChageStiffness = M
    Tensor directionRateChangeStiffness2 = new Tensor(4);
    Tensor derivedDamageEffectTensor2 = this.damageEffect.getDerivedDamageEffectTensor2(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    directionRateChangeStiffness2 = (derivedDamageEffectTensor2.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(damageEffectTensor);
    directionRateChangeStiffness2.ijkladdijkl((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(derivedDamageEffectTensor2));
    
    return directionRateChangeStiffness2;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness1.
   */
  public Tensor directionRateChangeStiffness(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    
    Tensor directionRateChangeStiffness = new Tensor(5);
    Tensor derivedDamageEffectTensor = this.damageEffect.getDerivedDamageEffectTensor(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    
    directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix);
    directionRateChangeStiffness = directionRateChangeStiffness.ijkpqdotpqlm(damageEffectTensor);
    directionRateChangeStiffness.add((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).jkpqdotipqlm(derivedDamageEffectTensor));
    
    //conferir  
    
    return directionRateChangeStiffness;
  }
  
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor directionRateChangeStiffness = new Tensor(5);
    directionRateChangeStiffness = this.directionRateChangeStiffness(am, mat, cv);
    
    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    //strain direction = m
    Tensor strainDirection = new Tensor(directionRateChangeStiffness.mijkldotkl(strains));

    return strainDirection;
  }
  
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(3);
    n.setElement(0, 0, 1.0);
    n.setElement(1, 4, 1.0);
    return n;
  }
  
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dw1dk1 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.DW_1);
    double dw2dk2 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.DW_2);
    h.setElement(0, 0, dw1dk1);
    h.setElement(1, 1, dw2dk2);
    h.setElement(2, 2, 0.0);
    return h;
  }
  
}
