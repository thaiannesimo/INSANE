package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;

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
  
  
  /** Método para criar instancia de um modelo constitutivo baseado em tensores de efeito de dano.
   * @param tipo1 string tipo de modelo constitutivo
   * @return cm modelo constitutivo
   */
  public static MlfoCmTensorialDamageFilter createInstance(String tipo1) {
    MlfoCmTensorialDamageFilter cm = null;
    if (tipo1.equals(MlfoCmTensorialDamageFilterSmearedCracking.type)) {
      cm = new MlfoCmTensorialDamageFilterSmearedCracking();
    }
    return cm;
  }
}
