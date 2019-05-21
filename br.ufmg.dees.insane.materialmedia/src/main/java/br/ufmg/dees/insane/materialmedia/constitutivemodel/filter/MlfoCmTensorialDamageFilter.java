package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** Classe responsável pelos modelos de dano baseados em tensores de efeito de dano.
 * @author Lívia Ramos Santos PereirA
 * @since 02/04/2019
 *
 */
public abstract class MlfoCmTensorialDamageFilter extends MlfConstitutiveModelFilter {

  private static final long serialVersionUID = 1L; // o que é isso?
  
  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** W_1 variável de dano na direção 1. */
  public static final String W_1 = "W1";

  /** W_2 variável de dano na direção 2. */
  public static final String W_2 = "W2";

  /** DW_1 derivada da variável de dano na direção 1. */
  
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
  
  private boolean isFirst1 = true;
  private boolean isFirst2 = true;
  
  /** Construtor com o string tipo1 e tipo2.
   * tipo1 define o tipo do modelo constitutivo 
   * tipo2 definr o tipo do tensor de efeito de dano
   * @param tipo1 tipo do modelo constitutivo
   * @param tipo2 tipo do tensor de efeito de dano
   */
  //verificar se será necessário
  public MlfoCmTensorialDamageFilter(String tipo1, String tipo2) {
    this.setSymmetrized(true);
  }
  
  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilter() {
    this.setSymmetrized(true);
  }

  public DamageEffectTensor getDamageEffect() {
    return damageEffect;
  }

  public void setDamageEffect(DamageEffectTensor damageEffect) {
    this.damageEffect = damageEffect;
  }

  //precisa disso? nao estou entendendo
  public boolean isFirst1() {
    return isFirst1;
  }

  public void setFirst1(boolean isFirst1) {
    this.isFirst1 = isFirst1;
  }

  public boolean isFirst2() {
    return isFirst2;
  }

  public void setFirst2(boolean isFirst2) {
    this.isFirst2 = isFirst2;
  }
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //mandar pra mae
    //poderia ter o tangente (nao necessariamente precisa ter)  --- no Unified
    Tensor secantTensor = new Tensor(4);
    // Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensor(cv);  //método original
    Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensorAlternative(cv); //método alternativo
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix); //método alternativo
    //secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix); //método original
    //secantTensor = secantTensor.ijmndotklmn(damageEffectTensor); //método original
    return secantTensor;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness1.
   */
  public Tensor directionRateChangeStiffness(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //mandar pra mãe
    
    Tensor directionRateChangeStiffness = new Tensor(5);
    // Tensor derivedDamageEffectTensor = this.getDamageEffect().getDerivedDamageEffectTensor(cv); //método original
    Tensor derivedDamageEffectTensor = this.getDamageEffect().getDerivedDamageEffectTensorAlternative(cv); //método alternativo
    // Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensor(cv); //método alternativo
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    
    //directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix); //método original
    //directionRateChangeStiffness = directionRateChangeStiffness.ijkpqdotpqlm(damageEffectTensor); //método original
    //directionRateChangeStiffness.add((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).jkpqdotipqlm(derivedDamageEffectTensor));
    
    directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix);
    //conferir  
    
    return directionRateChangeStiffness;
  }
  
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { //mandar pra mae
    Tensor directionRateChangeStiffness = new Tensor(5);
    directionRateChangeStiffness = this.directionRateChangeStiffness(am, mat, cv);
    
    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    //strain direction = m
    Tensor strainDirection = new Tensor(directionRateChangeStiffness.mijkldotkl(strains));

    return strainDirection;
  }
  
  /** Método para criar instancia de um modelo constitutivo baseado em tensores de efeito de dano.
   * @param tipo1 string tipo de modelo constitutivo
   * @return cm modelo constitutivo
   */
  public static MlfoCmTensorialDamageFilter createInstance(String tipo1) {
    MlfoCmTensorialDamageFilter cm = null;
    if (tipo1.equals("SCM")) {
      cm = new MlfoCmTensorialDamageFilterSmearedCracking();
    }
    return cm;
  }
}
