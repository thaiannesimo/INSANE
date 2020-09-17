package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** A class representing a Damage Effect Tensor using Pitangueira, 1998 formulation.
 * SecantTensor = damageEffectTensor.getElasticTensor
 * @author Lívia Ramos Santos Pereira.
 * @since 21/04/2019
 */
public class DamageEffectTensorPitangueiraAlternative extends DamageEffectTensor {

  public static final String type = DamageEffectTensorPitangueiraAlternative.class.getSimpleName();
  
  /**
   * The default constructor.
   */
  public DamageEffectTensorPitangueiraAlternative() {
    
  }

  /** Calculates the variable fi = (1 -d) in the direction 1.
   * @param cv constitutive variables.
   * @return fi1 damage variable.
   */
  protected double getFi1(HashMap<Object, Object> cv) {
    double w1 =  (Double) cv.get(MlfoCmTensorialDamageFilter.W_1);
    double fi1 = (1.0 - w1);
    return fi1;
  }
  
  /** Calculates the variable fi = (1 -d) in the direction 2.
   * @param cv constitutive variables.
   * @return fi2 damage variable.
   */
  protected double getFi2(HashMap<Object, Object> cv) {
    double w2 =  (Double) cv.get(MlfoCmTensorialDamageFilter.W_2);
    double fi2 = (1.0 - w2);
    return fi2;
  }

  @Override
  public Tensor getDamageEffectTensor(HashMap<Object, Object> cv) {
    
    Tensor damageEffectTensor = new Tensor(4);
    
    double fi1 = this.getFi1(cv);
    double fi2 = this.getFi2(cv);    
    double v = ((Material) cv.get("Material")).getMaterialValues(Material.POISSON);
    double aux1 = 1 - (fi1 * fi2 * v * v);
    double aux2 = fi1 + fi2 + (2 * v * fi1 * fi2);
    
    double aux1111 = (fi1 * (1 - v * v * fi2)) / aux1;
    double aux2222 = (fi2 * (1 - v * v * fi1)) / aux1;
    
    double aux1122 = ((v * fi1) * (fi2 - 1)) / aux1;
    double aux2211 = ((v * fi2) * (fi1 - 1)) / aux1;
    
    double aux1212 = ((fi1 * fi2) * (1 + v)) / aux2;
    
    damageEffectTensor.setValue(1, 1, 1, 1, aux1111);
    damageEffectTensor.setValue(2, 2, 2, 2, aux2222);
    
    damageEffectTensor.setValue(1, 1, 2, 2, aux1122);
    damageEffectTensor.setValue(2, 2, 1, 1, aux2211);
    
    damageEffectTensor.setValue(1, 2, 1, 2, aux1212);
    damageEffectTensor.setValue(1, 2, 2, 1, aux1212);
    damageEffectTensor.setValue(2, 1, 1, 2, aux1212);
    damageEffectTensor.setValue(2, 1, 2, 1, aux1212);
    
    return damageEffectTensor;
  }
    
  @Override
  public Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor derivedDamageEffectTensor = new Tensor(5);
    double fi1 = this.getFi1(cv);
    double fi2 = this.getFi2(cv);
    double v = ((Material) cv.get("Material")).getMaterialValues(Material.POISSON);
    
    double aux1 = Math.pow((1 - fi1 * fi2 * v * v), 2);
    double aux2 = Math.pow((fi1 + fi2 + (2 * v * fi1 * fi2)), 2);
    
    double aux11111 = (v * v * fi2 - 1) / aux1;
    double aux11122 = (v * (1 - fi2)) / aux1;
    double aux12211 = (v * fi2 * (fi2 * v * v - 1)) / aux1;
    double aux12222 = ((fi2 * v * v) * (1 - fi2)) / aux1;
    double aux11212 = (-fi2 * fi2 * (1 + v)) / aux2;
    
    derivedDamageEffectTensor.setValue(1, 1, 1, 1, 1, aux11111);  
    derivedDamageEffectTensor.setValue(1, 1, 1, 2, 2, aux11122);
    derivedDamageEffectTensor.setValue(1, 2, 2, 1, 1, aux12211);  
    derivedDamageEffectTensor.setValue(1, 2, 2, 2, 2, aux12222);
    derivedDamageEffectTensor.setValue(1, 1, 2, 1, 2, aux11212);
    derivedDamageEffectTensor.setValue(1, 1, 2, 2, 1, aux11212);
    derivedDamageEffectTensor.setValue(1, 2, 1, 1, 2, aux11212);
    derivedDamageEffectTensor.setValue(1, 2, 1, 2, 1, aux11212);
    
    double aux21111 = ((fi1 * v * v) * (1 - fi1)) / aux1;
    double aux21122 = (v * fi1 * (fi1 * v * v - 1)) / aux1;
    double aux22211 = (v * (1 - fi1)) / aux1;
    double aux22222 = (v * v * fi1 - 1) / aux1;
    double aux21212 = (-fi1 * fi1 * (1 + v)) / aux2;
    
    derivedDamageEffectTensor.setValue(2, 1, 1, 1, 1, aux21111);  
    derivedDamageEffectTensor.setValue(2, 1, 1, 2, 2, aux21122);
    derivedDamageEffectTensor.setValue(2, 2, 2, 1, 1, aux22211);  
    derivedDamageEffectTensor.setValue(2, 2, 2, 2, 2, aux22222);
    derivedDamageEffectTensor.setValue(2, 1, 2, 1, 2, aux21212);
    derivedDamageEffectTensor.setValue(2, 1, 2, 2, 1, aux21212);
    derivedDamageEffectTensor.setValue(2, 2, 1, 1, 2, aux21212);
    derivedDamageEffectTensor.setValue(2, 2, 1, 2, 1, aux21212); 
    
    return derivedDamageEffectTensor;

  }
  
}
