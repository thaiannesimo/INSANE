package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** Classe provisória que ilustra um tensor de efeito de dano.
 * escrito no sistema principal de dano e
 * o tensor referente às derivadas desse tensor
 * em relação às variáveis de dano* 
 * forma Esecante = alfa.E0
 * @author livia
 * @since 01/04/2019
 */
public class DamageEffectTensorPrincipalDirectionsAlternative extends DamageEffectTensorPrincipalDirections {
  
  /** Método alternativo para cálculo do tensor de efeito de dano.
   * @param cv variáveis constitutivas
   * @return damageEffect Tensor tensor de efeito de dano
   */
  public Tensor getDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor damageEffectTensor = new Tensor(4);
    
    double fi1 = this.getFi1(cv);
    double fi2 = this.getFi2(cv);
    double v = ((Material) cv.get("Material")).getMaterialValues(Material.POISSON);
    
    double aux1111 = ((fi1 * fi1) - (v * v * fi1 * fi2)) / (1 - v * v);
    double aux2222 = ((fi2 * fi2) - (v * v * fi1 * fi2)) / (1 - v * v);
    
    double aux1122 = ((v * fi1 * fi2) - (v * fi1 * fi1)) / (1 - v * v);
    double aux2211 = ((v * fi1 * fi2) - (v * fi2 * fi2)) / (1 - v * v);
    
    double aux = (fi1 * fi2) / 2;

    damageEffectTensor.setValue(1, 1, 1, 1, aux1111);
    damageEffectTensor.setValue(2, 2, 2, 2, aux2222);
    
    damageEffectTensor.setValue(1, 1, 2, 2, aux1122);
    damageEffectTensor.setValue(2, 2, 1, 1, aux2211);
    
    damageEffectTensor.setValue(1, 2, 1, 2, aux);
    damageEffectTensor.setValue(1, 2, 2, 1, aux);
    damageEffectTensor.setValue(2, 1, 1, 2, aux);
    damageEffectTensor.setValue(2, 1, 2, 1, aux);
    return damageEffectTensor;
  }

  /** Método alternativo para cálculo da derivada do tensor de efeito de dano em relação às variáveis de dano.
   * @param cv variáveis constitutivas
   * @return derivedDamageEffectTensor Derivada do tensor de efeito de dano em relação às variáveis de dano
   */
  public Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor derivedDamageEffectTensor = new Tensor(5);
    double fi1 = this.getFi1(cv);
    double fi2 = this.getFi2(cv);
    
    double aux1 = (-1.0 / (2.0 * this.getFi1(cv)));
    double v = ((Material) cv.get("Material")).getMaterialValues(Material.POISSON);
    double aux11111 = (2 * fi1 - v * v * fi2) / (1 - v * v);
    double aux11122 = (v * fi2 - 2 * v * fi1) / (1 - v * v);
    double aux12211 = (v * fi2) / (1 - v * v);
    double aux12222 = -(v * v * fi2) / (1 - v * v);
    double aux11212 = fi2 / 2;
    
    derivedDamageEffectTensor.setValue(1, 1, 1, 1, 1, aux1 * aux11111);  
    derivedDamageEffectTensor.setValue(1, 1, 1, 2, 2, aux1 * aux11122);
    derivedDamageEffectTensor.setValue(1, 2, 2, 1, 1, aux1 * aux12211);  
    derivedDamageEffectTensor.setValue(1, 2, 2, 2, 2, aux1 * aux12222);
    derivedDamageEffectTensor.setValue(1, 1, 2, 1, 2, aux1 * aux11212);
    derivedDamageEffectTensor.setValue(1, 1, 2, 2, 1, aux1 * aux11212);
    derivedDamageEffectTensor.setValue(1, 2, 1, 1, 2, aux1 * aux11212);
    derivedDamageEffectTensor.setValue(1, 2, 1, 2, 1, aux1 * aux11212);
    
    double aux2 = (-1.0 / (2.0 * this.getFi2(cv)));
    double aux21111 = -(v * v * fi1) / (1 - v * v);
    double aux21122 = (v * fi1) / (1 - v * v);
    double aux22211 = (v * fi1 - 2 * v * fi2) / (1 - v * v);
    double aux22222 = (2 * fi2 - v * v * fi1) / (1 - v * v);
    double aux21212 = fi1 / 2;
    
    derivedDamageEffectTensor.setValue(2, 1, 1, 1, 1, aux2 * aux21111);  
    derivedDamageEffectTensor.setValue(2, 1, 1, 2, 2, aux2 * aux21122);
    derivedDamageEffectTensor.setValue(2, 2, 2, 1, 1, aux2 * aux22211);  
    derivedDamageEffectTensor.setValue(2, 2, 2, 2, 2, aux2 * aux22222);
    derivedDamageEffectTensor.setValue(2, 1, 2, 1, 2, aux2 * aux21212);
    derivedDamageEffectTensor.setValue(2, 1, 2, 2, 1, aux2 * aux21212);
    derivedDamageEffectTensor.setValue(2, 2, 1, 1, 2, aux2 * aux21212);
    derivedDamageEffectTensor.setValue(2, 2, 1, 2, 1, aux2 * aux21212); 
    
    return derivedDamageEffectTensor;
  }
}
