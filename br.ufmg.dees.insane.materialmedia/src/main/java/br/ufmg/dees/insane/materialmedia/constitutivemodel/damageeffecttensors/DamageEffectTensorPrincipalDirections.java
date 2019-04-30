package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilter;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** A class representing a Damage Effect Tensor in the principal directions of damage.
 * SecantTensor = damageEffectTensor.getElasticTensor.damageEffectTensor
 * @author Lívia Ramos Santos Pereira.
 * @since 01/04/2019
 */
public class DamageEffectTensorPrincipalDirections  extends DamageEffectTensor {
  
  public static final String type = DamageEffectTensorPrincipalDirections.class.getSimpleName();
  
  /**
   * The default constructor.
   */
  public DamageEffectTensorPrincipalDirections() {
    
  }

  /** Calculates the variable fi = (1 -d)^0.5 in the direction 1.
   * @param cv constitutive variables.
   * @return fi1 damage variable.
   */
  protected double getFi1(HashMap<Object, Object> cv) {
    double w1 =  (Double) cv.get(MlfoCmTensorialDamageFilter.W_1);
    double fi1 = Math.pow((1.0 - w1),(0.5));
    //System.out.println("W1");//Lívia test
    //System.out.println(w1);//Lívia test
    return fi1;
  }
  
  /** Calculates the variable fi = (1 -d)^0.5 in the direction 2.
   * @param cv constitutive variables.
   * @return fi2 damage variable.
   */
  protected double getFi2(HashMap<Object, Object> cv) {
    double w2 =  (Double) cv.get(MlfoCmTensorialDamageFilter.W_2);
    //System.out.println("W2");//Lívia test
    //System.out.println(w2);//Lívia test
    double fi2 = Math.pow((1.0 - w2),(0.5));
    return fi2;
  }

  @Override
  public Tensor getDamageEffectTensor(HashMap<Object, Object> cv) {
    Tensor damageEffectTensor = new Tensor(4);
    damageEffectTensor.setValue(1, 1, 1, 1, this.getFi1(cv));
    damageEffectTensor.setValue(2, 2, 2, 2, this.getFi2(cv));
    double aux = 0.5 * (Math.pow(this.getFi1(cv) * this.getFi2(cv), 0.5));
    damageEffectTensor.setValue(1, 2, 1, 2, aux);
    damageEffectTensor.setValue(1, 2, 2, 1, aux);
    damageEffectTensor.setValue(2, 1, 1, 2, aux);
    damageEffectTensor.setValue(2, 1, 2, 1, aux);
    return damageEffectTensor;
  }
    
  @Override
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

