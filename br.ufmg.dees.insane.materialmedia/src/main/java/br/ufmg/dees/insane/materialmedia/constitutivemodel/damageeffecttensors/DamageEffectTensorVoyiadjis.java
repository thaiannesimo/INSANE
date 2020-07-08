package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilter;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** A class representing a Damage Effect Tensor in the principal directions of damage using Voyiajis, 2009 formulation.
 * SecantTensor = damageEffectTensor.getElasticTensor.damageEffectTensor
 * @author Lívia Ramos Santos Pereira.
 * @since 06/05/2019
 */
public class DamageEffectTensorVoyiadjis  extends DamageEffectTensor {
  
  public static final String type = DamageEffectTensorVoyiadjis.class.getSimpleName();
  
  /**
   * The default constructor.
   */
  public DamageEffectTensorVoyiadjis() {
    
  }

  /** Calculates the variable fi = (1 -d)^0.5 in the direction 1.
   * @param cv constitutive variables.
   * @return fi1 damage variable.
   */
  protected double getFi1(HashMap<Object, Object> cv) {
    double w1 =  (Double) cv.get(MlfoCmTensorialDamageFilter.W_1);
    double fi1 = (1.0 - w1);
    return fi1;
  }
  
  /** Calculates the variable fi = (1 -d)^0.5 in the direction 2.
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
    damageEffectTensor.setValue(1, 1, 1, 1, this.getFi1(cv));
    damageEffectTensor.setValue(2, 2, 2, 2, this.getFi2(cv));
    double aux = (8.0 * (this.getFi1(cv) * this.getFi2(cv)) / (this.getFi1(cv) + this.getFi2(cv)));
    damageEffectTensor.setValue(1, 2, 2, 1, aux);
    damageEffectTensor.setValue(2, 1, 1, 2, aux);
    return damageEffectTensor;
  }
    
  @Override
  public Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor derivedDamageEffectTensor = new Tensor(5);
    
    double aux1 = (4.0 * this.getFi1(cv) * this.getFi2(cv) - 4.0 * this.getFi2(cv) * (this.getFi1(cv) + this.getFi2(cv)));
    aux1 = aux1 / (Math.pow(this.getFi1(cv) + this.getFi2(cv), 2));
    double aux2 = (4.0 * this.getFi1(cv) * this.getFi2(cv) - 4.0 * this.getFi1(cv) * (this.getFi1(cv) + this.getFi2(cv)));
    aux1 = aux2 / (Math.pow(this.getFi1(cv) + this.getFi2(cv), 2));
    
    derivedDamageEffectTensor.setValue(1, 1, 1, 1, 1, -1.0);   
    
    derivedDamageEffectTensor.setValue(1, 1, 2, 2, 1, aux1);
    derivedDamageEffectTensor.setValue(1, 1, 2, 1, 2, aux1);
    derivedDamageEffectTensor.setValue(1, 2, 1, 1, 2, aux1);
    derivedDamageEffectTensor.setValue(1, 2, 1, 2, 1, aux1);
    
    derivedDamageEffectTensor.setValue(2, 2, 2, 2, 2, -1.0);   
    
    derivedDamageEffectTensor.setValue(2, 1, 2, 1, 2, aux2);
    derivedDamageEffectTensor.setValue(2, 1, 2, 2, 1, aux2);
    derivedDamageEffectTensor.setValue(2, 2, 1, 1, 2, aux2); 
    derivedDamageEffectTensor.setValue(2, 2, 1, 2, 1, aux2);
    
    return derivedDamageEffectTensor;
  }
  
  
}

