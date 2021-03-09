package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** A class representing a Damage Effect Tensor.
 * @author Lívia Ramos Santos Pereira.
 * @since 01/04/2019
 */
public abstract class DamageEffectTensor {
  
  /** The default constructor.
  */
  public DamageEffectTensor() {
    
  }
  
  /** Mounts the Damage Effect Tensor.
   * @param cv constitutive variables.
   * @return damageEffectTensor.
   */
  public abstract Tensor getDamageEffectTensor(HashMap<Object, Object> cv);
  
  /** Mounts the derived of Damage Effect Tensor.
   * @param cv constitutive variables.
   * @return derivedDamageEffectTensor
   */
  public abstract Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv);
  

//  /** This method is a factory of the Damage Effect Tensor.
//   * @param type label of the damage effect tensor.
//   * @return det damage effect tensor.
//   */
//  public static DamageEffectTensor createInstance(String type) {
//    DamageEffectTensor det = null;
//    if (type.equals("PD")) {
//      det = new DamageEffectTensorPrincipalDirections();
//    }
//    if (type.equals("PD_Alternative")) {
//      det = new DamageEffectTensorPrincipalDirections();
//    }
//    return det;
//  }

}
