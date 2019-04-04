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
  
  
  public MlfoCmTensorialDamageFilter(String tipo) {
    
  }
  
  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilter() {
    
  }

  public DamageEffectTensor getDamageEffect() {
    return damageEffect;
  }

  public void setDamageEffect(DamageEffectTensor damageEffect) {
    this.damageEffect = damageEffect;
  }
  
  
}
