package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * This class represents constitutive model using Damage Effect Tensor.
 * With multiples loading functions.
 * SecantTensor = damageEffectTensor.getElasticTensor.damageEffectTensor
 * 
 * @author Lívia Ramos Santos Pereira
 * @since 01/04/2019
 */
public abstract class MlfoCmTensorialDamageFilter extends MlfConstitutiveModelFilter {

  private static final long serialVersionUID = 1L; 
    
  private DamageEffectTensor damageEffect;

  /** W_1 damage variable in the direction 1. */
  public static final String W_1 = "W1";

  /** W_2 damage variabble in tnhe direction 2. */
  public static final String W_2 = "W2";
  
  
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
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    
    Tensor secantTensor = new Tensor(4);
    Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensor(cv);  
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix); 
    secantTensor = secantTensor.ijmndotklmn(damageEffectTensor); 
    if (mat instanceof FractureMechanicsBasedMaterials) {
      double g0 = mat.getShearModulus();
      double betha = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.BTH);
      double aux = betha * g0;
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
    Tensor damageEffectTensor = this.getDamageEffect().getDamageEffectTensor(cv); 
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    
    directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix); 
    directionRateChangeStiffness = directionRateChangeStiffness.ijkpqdotlmpq(damageEffectTensor);
    directionRateChangeStiffness.add((damageEffectTensor.ijmndotmnkl(constitutiveMatrix)).jkpqdotilmpq(derivedDamageEffectTensor));
        
    return directionRateChangeStiffness;
  }
  
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) { 
    Tensor directionRateChangeStiffness = new Tensor(5);
    directionRateChangeStiffness = this.directionRateChangeStiffness(am, mat, cv);
    
    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    Tensor strainDirection = new Tensor(directionRateChangeStiffness.mijkldotkl(strains));

    return strainDirection;
    //strain direction = m = M*strains
  }
  
//  /** Método para criar instancia de um modelo constitutivo baseado em tensores de efeito de dano.
//   * @param tipo1 string tipo de modelo constitutivo
//   * @return cm modelo constitutivo
//   */
//  public static MlfoCmTensorialDamageFilter createInstance(String tipo1) {
//    MlfoCmTensorialDamageFilter cm = null;
//    if (tipo1.equals("SCM")) {
//      cm = new MlfoCmTensorialDamageFilterSmearedCracking();
//    }
//    return cm;
//  }
}
