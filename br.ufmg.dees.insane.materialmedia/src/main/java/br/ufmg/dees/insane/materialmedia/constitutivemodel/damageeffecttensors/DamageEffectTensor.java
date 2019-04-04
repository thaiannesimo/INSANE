package br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors;

import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/** Classe abstrata que ilustra um tensor de efeito de dano.
 * @author livia
 * @since 01/04/2019
 */
public abstract class DamageEffectTensor {
  
  /**
   * The default constructor.
   */
  public DamageEffectTensor() {
    
  }
  
  public abstract Tensor getDamageEffectTensor(HashMap<Object, Object> cv);
  
  public abstract Tensor getDerivedDamageEffectTensor(HashMap<Object, Object> cv);

  public abstract Tensor getDerivedDamageEffectTensor1(HashMap<Object, Object> cv);
  
  public abstract Tensor getDerivedDamageEffectTensor2(HashMap<Object, Object> cv);
  
  /** Método para criar instancia de um tensor de efeito de dano.
   * @param tipo2 string tipo de tensor efeito de dano
   * @return ted tensor de efeito de dano
   */
  public static DamageEffectTensor createInstance(String tipo2) {
    DamageEffectTensor det = null;
    if (tipo2.equals(DamageEffectTensorPrincipalDirections.type)) {
      det = new DamageEffectTensorPrincipalDirections();
    }
    return det;
  }
}
