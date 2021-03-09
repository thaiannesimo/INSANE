package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents constitutive model using an Alternative Damage Effect Tensor.
 * With multiples loading functions.
 * SecantTensor = damageEffectTensor.getElasticTensor
 * 
 * @author Lívia Ramos Santos Pereira
 * @since 01/04/2019
 */
public class MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic extends MlfoCmTensorialDamageFilterSmearedCrackingCyclic {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic() {
    this.setSymmetrized(false); //this is the correct
    //asymmetric model
  }
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
    Tensor secantTensor = new Tensor(4);

    Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensor(cv); 
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix); 
    if (mat instanceof FractureMechanicsBasedMaterials) {
      double g0 = mat.getShearModulus();
      double betha = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.BTH);
      double aux = betha * g0;
      // ist's not correct!
      // should be E1212 = G/4
      //           E1221 = G/4
      //           E2121 = G/4
      //           E2112 = G/4
      // Tau_12 = E1212*e12 + E1221*e21 + E2121*e21 + E2112*e12
      // The analysis model should be changed too.
      if (secantTensor.getValue(1, 2, 1, 2) < aux) {
        secantTensor.setValue(1, 2, 1, 2, aux);
        secantTensor.setValue(1, 2, 2, 1, aux);
        secantTensor.setValue(2, 1, 1, 2, aux);
        secantTensor.setValue(2, 1, 2, 1, aux);
      }
    }
    return secantTensor;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness.
   */
  public Tensor directionRateChangeStiffness(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor directionRateChangeStiffness = new Tensor(5);
    Tensor derivedDamageEffectTensor = this.getDamageEffect().getDerivedDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
         
    directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix);
    
    return directionRateChangeStiffness;
  }
}
