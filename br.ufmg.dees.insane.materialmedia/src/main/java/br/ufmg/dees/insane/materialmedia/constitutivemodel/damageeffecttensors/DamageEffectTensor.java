package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmOrthotropicPlaneStressFilter;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** Classe provisória que ilustra um tensor de efeito de dano.
 * escrito no sistema principal de dano e
 * o tensor referente às derivadas desse tensor
 * em relação às variáveis de dano* 
 * Específico para o modelo constitutivo
 * de fissuração distribuída para o caso de EPT
 * @author livia
 *
 */
public class DamageEffectTensor {
  
  /** W_1 variável de dano na direção 1. */
  public static final String W_1 = "W1";

  /** W_2 variável de dano na direção 2. */
  public static final String W_2 = "W2";

  /** DW_1 derivada da variável de dano na direção 1. */
  public static final String DW_1 = "DW1";

  /** DW_1 derivada da variável de dano na direção 2. */
  public static final String DW_2 = "DW2";

  /** Método para cálculo da variável fi = (1 -d)^0.5 na direção 1
   * @param cv variáveis constitutivas
   * @return fi1
   */
  public double getFi1(HashMap<Object, Object> cv) {
    double w1 =  (Double) cv.get(MlfoCmOrthotropicPlaneStressFilter.W_1);
    double fi1 = Math.pow((1.0 - w1),(0.5));
    return fi1;
  }
  
  /** Método para cálculo da variável fi = (1 -d)^0.5 na direção 2
   * @param cv variáveis constitutivas
   * @return fi2
   */
  public double getFi2(HashMap<Object, Object> cv) {
    double w2 =  (Double) cv.get(MlfoCmOrthotropicPlaneStressFilter.W_2);
    double fi2 = Math.pow((1.0 - w2),(0.5));
    return fi2;
  }

  /** Método para cálculo do tensor de efeito de dano.
   * @param cv variáveis constitutivas
   * @return damageEffect Tensor tensor de efeito de dano
   */
  public Tensor getDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor damageEffectTensor = new Tensor(4);
    damageEffectTensor.setValue(1, 1, 1, 1, this.getFi1(cv));
    damageEffectTensor.setValue(2, 2, 2, 2, this.getFi2(cv));
    double aux = Math.pow(this.getFi1(cv) * this.getFi2(cv), 0.5);
    damageEffectTensor.setValue(1, 2, 1, 2, aux);
    damageEffectTensor.setValue(1, 2, 2, 1, aux);
    damageEffectTensor.setValue(2, 1, 1, 2, aux);
    damageEffectTensor.setValue(2, 1, 2, 1, aux);
    return damageEffectTensor;
  }
  
  /** Método para cálculo da derivada do tensor de efeito de dano em relação às variáveis de dano.
   * @param cv variáveis constitutivas
   * @return damageEffect Tensor tensor de efeito de dano
   */
  public Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor derivedDamageEffectTensor = new Tensor(5);
    
    double aux1 = (-1.0 / (2.0 * this.getFi1(cv)));
    double aux2 = (-this.getFi2(cv) / (8.0 * this.getFi1(cv) * Math.pow(this.getFi1(cv) * this.getFi2(cv), 0.5)));
    
    derivedDamageEffectTensor.setValue(1, 1, 1, 1, 1, aux1);   
    
    derivedDamageEffectTensor.setValue(1, 1, 2, 1, 2, aux2);
    derivedDamageEffectTensor.setValue(1, 1, 2, 2, 1, aux2);
    derivedDamageEffectTensor.setValue(1, 2, 1, 1, 2, aux2);
    derivedDamageEffectTensor.setValue(1, 2, 1, 2, 1, aux2);
    
    double aux3 = (-1.0 / (2.0 * this.getFi2(cv)));
    double aux4 = (-this.getFi1(cv) / (8.0 * this.getFi2(cv) * Math.pow(this.getFi1(cv) * this.getFi2(cv), 0.5)));
    
    derivedDamageEffectTensor.setValue(2, 2, 2, 2, 2, aux3);   
    
    derivedDamageEffectTensor.setValue(2, 1, 2, 1, 2, aux4);
    derivedDamageEffectTensor.setValue(2, 1, 2, 2, 1, aux4);
    derivedDamageEffectTensor.setValue(2, 2, 1, 1, 2, aux4);
    derivedDamageEffectTensor.setValue(2, 2, 1, 2, 1, aux4); 
    
    return derivedDamageEffectTensor;
  }
}
