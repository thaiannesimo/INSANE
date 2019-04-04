package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/** This class represents a orthotropic constitutive model in Plane Stress.
 * @author Livia Ramos Santos Pereira.
 * @since 01/04/2019.
 *
 */
public class MlfoCmTensorialDamageFilterSmearedCracking extends MlfoCmTensorialDamageFilter implements Serializable {
  
  public static final String type = MlfoCmTensorialDamageFilterSmearedCracking.class.getSimpleName();
  
  private static final long serialVersionUID = 1L;

  /** The transformation matrix. */
  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";
  
  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** W_1 variável de dano na direção 1. */
  public static final String W_1 = "W1";

  /** W_2 variável de dano na direção 2. */
  public static final String W_2 = "W2";

  /** DW_1 derivada da variável de dano na direção 1. */
  //onde usar?? devo calcular de novo como fiz?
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
  
  private boolean isFirst1 = true;
  private boolean isFirst2 = true;

  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilterSmearedCracking() {
    this.setSymmetrized(true);
  }
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    secantTensor = damageEffectTensor.ijmndotmnkl(constitutiveMatrix);
    secantTensor = secantTensor.ijmndotklmn(damageEffectTensor);
    return secantTensor;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor M1.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness1.
   */
  public Tensor directionRateChangeStiffness1(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor directionRateChangeStiffness1 = new Tensor(4);
    Tensor derivedDamageEffectTensor1 = this.damageEffect.getDerivedDamageEffectTensor1(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    directionRateChangeStiffness1 = (derivedDamageEffectTensor1.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(damageEffectTensor);
    directionRateChangeStiffness1.ijkladdijkl((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(derivedDamageEffectTensor1));
    
    return directionRateChangeStiffness1;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor M2.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness2.
   */
  public Tensor directionRateChangeStiffness2(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //directionRateChageStiffness = M
    Tensor directionRateChangeStiffness2 = new Tensor(4);
    Tensor derivedDamageEffectTensor2 = this.damageEffect.getDerivedDamageEffectTensor2(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    directionRateChangeStiffness2 = (derivedDamageEffectTensor2.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(damageEffectTensor);
    directionRateChangeStiffness2.ijkladdijkl((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).ijmndotklmn(derivedDamageEffectTensor2));
    
    return directionRateChangeStiffness2;
  }
  
  /** Method that returns the tensor with the directions of the rate of change of the stiffness tensor.
  * @param am the analysis model.
  * @param mat the material.
  * @param cv the constitutive variables.
   * @return directionRateChangeStiffness1.
   */
  public Tensor directionRateChangeStiffness(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    
    Tensor directionRateChangeStiffness = new Tensor(5);
    Tensor derivedDamageEffectTensor = this.damageEffect.getDerivedDamageEffectTensor(cv);
    Tensor damageEffectTensor = this.damageEffect.getDamageEffectTensor(cv);
    Tensor constitutiveMatrix = this.getElasticTensor(am, mat, cv);
    
    directionRateChangeStiffness = derivedDamageEffectTensor.ijkpqdotpqlm(constitutiveMatrix);
    directionRateChangeStiffness = directionRateChangeStiffness.ijkpqdotpqlm(damageEffectTensor);
    directionRateChangeStiffness.add((damageEffectTensor.ijmndotklmn(constitutiveMatrix)).jkpqdotipqlm(derivedDamageEffectTensor));
    
    //conferir  
    
    return directionRateChangeStiffness;
  }
  
  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor directionRateChangeStiffness = new Tensor(5);
    directionRateChangeStiffness = this.directionRateChangeStiffness(am, mat, cv);
    
    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    //strain direction = m
    Tensor strainDirection = new Tensor(directionRateChangeStiffness.mijkldotkl(strains));

    return strainDirection;
  }
  
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(3);
    n.setElement(0, 0, 1.0);
    n.setElement(1, 4, 1.0);
    return n;
  }
  
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dw1dk1 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.DW_1);
    double dw2dk2 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.DW_2);
    h.setElement(0, 0, dw1dk1);
    h.setElement(1, 1, dw2dk2);
    h.setElement(2, 2, 0.0);
    return h;
  }
  
  @Override
  public void updateConstitutivesVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector e = new IVector(el);

    Tensor strainEigenvalues = new Tensor(2);
    if (!((Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE))) {
      IMatrix aux = am.getActiveInternalVariablesTensor(e);
      aux.trim(2, 2);
      IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
      IMatrix values = ievd.getD();

      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);
      cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);

      IMatrix eigenvectors = new IMatrix(3, 3);
      eigenvectors = new IMatrix(ievd.getV());
      eigenvectors.transpose();
      IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
      cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);

      // Computing the crack limit
      double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

      double e1 = strainEigenvalues.getElement(0, 0);
      double e2 = strainEigenvalues.getElement(1, 1);
      // Checking if starts cracking
      if (e1 >= 0) {
        if (Math.abs(et) - Math.abs(e1) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, new Boolean(true));
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e1) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, new Boolean(true));
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

      if (e2 >= 0) {
        if (Math.abs(et) - Math.abs(e2) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, new Boolean(true));
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e2) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, new Boolean(true));
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

    } else {
      cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, previous.get(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX));
      IVector localStrain = ((IMatrix) cv.get(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX)).mul(e);

      IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
      values.trim(2, 2);
      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);

      cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);
    }
    this.unLoadLaw(e, am, mat, cv, previous);

    Tensor stressEigenvalues = new Tensor(2);
    stressEigenvalues = this.getSecantTensor(am, mat, cv).ijkldotkl(strainEigenvalues);
    cv.put(Degeneration.EIGENVALUES_IVAR, strainEigenvalues);
    cv.put(Degeneration.EIGENVALUES_DIVAR, stressEigenvalues);

  }

  /**
   * The method computes the unload law.
   * 
   * @param ev strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception
   */
  protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);

    // Getting the KAPPA values;
    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    if (isFirst1) {
      if (currentStrainEigenvalues.getElement(0, 0) >= 0.0) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
      }
      isFirst1 = false;
    }
    if (isFirst2) {
      if (currentStrainEigenvalues.getElement(1, 1) >= 0.0) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
      }
      isFirst2 = false;
    }

    // Computing the history variable in direction 1.
    double preMaxStrain = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
    double curEqvS = currentStrainEigenvalues.getElement(0, 0);
    if (curEqvS >= 0.0) {
      if (preMaxStrain <= curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain);
      }

    } else {
      if (Math.abs(preMaxStrain) <= Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain);
      }
    }

    // Computing the history variable in direction 2.
    preMaxStrain = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
    curEqvS = currentStrainEigenvalues.getElement(1, 1);
    if (curEqvS >= 0.0) {
      if (preMaxStrain <= curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain);
      }

    } else {
      if (Math.abs(preMaxStrain) <= Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain);
      }
    }

    double cW1 = 0.0;
    double cW2 = 0.0;
    double cDW1 = 0.0;
    double cDW2 = 0.0;
    double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0, 0));
    double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1, 1));

    double aux = currentStrainEigenvalues.getElement(0, 0);
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k1cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));

      if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        // Unloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    } else {
      // Computing conditions in direction 2;
      double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k1cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double k1prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));

      if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        // Unloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    }

    aux = currentStrainEigenvalues.getElement(1, 1);
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k2cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double k2prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));

      if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } else {
      // Computing conditions in direction 2;
      double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k2cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double k2prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));

      if (f2 <= 0.0 && k2p == 0.0 && f2p >= 0.0 && k2cur == k02) {
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    }

    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, cW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, cDW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, cW2);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, cDW2);

    double[] dv = new double[2];
    dv[0] = cW1;
    dv[1] = cW2;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 11;
  }

  @Override
  public int getNumberOfVariables() {
    return 11;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, 0.0);

    cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, new Tensor(2));
    cv.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));

    cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, false);

    cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, 0.0);

    previous.put(MlfoCmFixedScPlaneStressFilter.W_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.W_2, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_2, 0.0);

    previous.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, new Tensor(2));
    previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, new IMatrix(3, 3));

    previous.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, false);

    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.EIGENVALUES_IVAR, new Tensor(2));
    cv.put(Degeneration.EIGENVALUES_DIVAR, new Tensor(2));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));

  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MlfoCmFixedScPlaneStressFilter.W_1, cv.get(MlfoCmFixedScPlaneStressFilter.W_1));
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_1, cv.get(MlfoCmFixedScPlaneStressFilter.DW_1));
    previous.put(MlfoCmFixedScPlaneStressFilter.W_2, cv.get(MlfoCmFixedScPlaneStressFilter.W_2));
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_2, cv.get(MlfoCmFixedScPlaneStressFilter.DW_2));
    previous.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES));
    previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, cv.get(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX));
    previous.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, cv.get(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE));
    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, cv.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, cv.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
  }
  
}
