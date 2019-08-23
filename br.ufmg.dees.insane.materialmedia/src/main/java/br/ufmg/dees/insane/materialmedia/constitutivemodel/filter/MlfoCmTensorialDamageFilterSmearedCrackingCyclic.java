package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a smeared cracking fixed direction constitutive model using Damage Effect Tensor.
 * with multiples loading functions.
 * 
 * @author Lívia Ramos Santos Pereira.
 * @since 17/04/2019
 */
public class MlfoCmTensorialDamageFilterSmearedCrackingCyclic extends MlfoCmTensorialDamageFilter implements Serializable {
  
  public static final String type = MlfoCmTensorialDamageFilterSmearedCrackingCyclic.class.getSimpleName();
  
  private static final long serialVersionUID = 1L;

  /** The transformation matrix. */
  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";
  
  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** DW_1 damage derived in direction 1. */
  
  public static final String DW_1 = "DW1";

  /**  DW_1 damage derived in direction 2. */
  public static final String DW_2 = "DW2";

  public static final String KAPPA_1 = "KAPPA_1";

  public static final String KAPPA_2 = "KAPPA_2";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

  public static final String IS_DAMAGE = "IS_DAMAGE";

  /** The loading function 1. */
  public static final String IS_FIRST_1 = "IS_FIRST_1";
  /** The loading function 1. */
  public static final String IS_FIRST_2 = "IS_FIRST_2";
  
  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilterSmearedCrackingCyclic() {
    this.setSymmetrized(false);
    //asymmetric model
  }
    
  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //this method stay in the child class because it is specific for principal directions
    Tensor n = new Tensor(3);
    n.setValue(1, 1, 1, 1.0);
    n.setValue(2, 2, 2, 1.0);
    //the load functions are uncouple
    return n;
  }
  
  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    //to send this method to the parent class we have to discover if the component 3,3 of this tensor exits
    //ask if the key DW_3 exits
    Tensor h = new Tensor(2);
    double dw1dk1 = (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1);
    double dw2dk2 = (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2);
    h.setElement(0, 0, dw1dk1);
    h.setElement(1, 1, dw2dk2);
    h.setElement(2, 2, 0.0);
    return h;
  }
  
  @Override
  public void updateConstitutivesVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector e = new IVector(el);

    cv.put("Material", mat); // to put this key inside the HashMap
    Tensor strainEigenvalues = new Tensor(2);
    if (!((Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE))) {
      IMatrix aux = am.getActiveInternalVariablesTensor(e);
      aux.trim(2, 2);
      IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
      IMatrix values = ievd.getD();

      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES, strainEigenvalues);

      IMatrix eigenvectors = new IMatrix(3, 3);
      eigenvectors = new IMatrix(ievd.getV());
      eigenvectors.transpose();
      IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, transMatrix);

      // Computing the crack limit
      double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

      double e1 = strainEigenvalues.getElement(0, 0);
      double e2 = strainEigenvalues.getElement(1, 1);
      // Checking if starts cracking
      if (e1 >= 0) {
        if (Math.abs(et) - Math.abs(e1) < MlfoCmTensorialDamageFilterSmearedCrackingCyclic.ZERO) {
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, true);
          previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e1) < MlfoCmTensorialDamageFilterSmearedCrackingCyclic.ZERO) {
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, true);
          previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

      if (e2 >= 0) {
        if (Math.abs(et) - Math.abs(e2) < MlfoCmTensorialDamageFilterSmearedCrackingCyclic.ZERO) {
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, true);
          previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e2) < MlfoCmTensorialDamageFilterSmearedCrackingCyclic.ZERO) {
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, true);
          previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

    } else {
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX));
      IVector localStrain = ((IMatrix) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX)).mul(e);

      IMatrix values = am.getActiveInternalVariablesTensor(localStrain);
      values.trim(2, 2);
      strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);

      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES, strainEigenvalues);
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
  //for now, this method will stay in the child class
  protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES);

    // Getting the KAPPA values;
    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    //double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    boolean isFirst1 = (Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_FIRST_1);
    if (isFirst1) {
      // if (currentStrainEigenvalues.getElement(0, 0) > 0.0) {
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, et);
      previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, et);
      /*
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.LOADING_FUNCTION_1, -et);
       * cv.put(MlfoCmTensorialDamageFilterSmearedCracking.IS_FIRST_1, false); } else
       * if(currentStrainEigenvalues.getElement(0, 0) < 0.0){
       * cv.put(MlfoCmTensorialDamageFilterSmearedCracking.KAPPA_1, ec);
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.KAPPA_1, ec);
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.LOADING_FUNCTION_1, -ec);
       */
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_FIRST_1, false);
    }
    // }
    boolean isFirst2 = (Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_FIRST_2);
    if (isFirst2) {
      // if (currentStrainEigenvalues.getElement(1, 1) > 0.0) {
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, et);
      previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, et);
      /*
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.LOADING_FUNCTION_2, -et);
       * cv.put(MlfoCmTensorialDamageFilterSmearedCracking.IS_FIRST_2, false); } else
       * if(currentStrainEigenvalues.getElement(1, 1) < 0.0) {
       * cv.put(MlfoCmTensorialDamageFilterSmearedCracking.KAPPA_2, ec);
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.KAPPA_2, ec);
       * previous.put(MlfoCmTensorialDamageFilterSmearedCracking.LOADING_FUNCTION_2, -ec);
       */
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_FIRST_2, false);
    }
    // }

    // Computing the history variable in direction 1.
    double preMaxStrain1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1);
    double curEqvS = currentStrainEigenvalues.getElement(0, 0);
    if (curEqvS >= 0.0) {
      if (preMaxStrain1 < curEqvS) {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, preMaxStrain1);
      }

    } else {
      if (Math.abs(preMaxStrain1) < Math.abs(curEqvS)) {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, preMaxStrain1);
      }
    }

    // Computing the history variable in direction 2.
    double preMaxStrain2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2);
    curEqvS = currentStrainEigenvalues.getElement(1, 1);
    if (curEqvS >= 0.0) {
      if (preMaxStrain2 < curEqvS) {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, preMaxStrain2);
      }

    } else {
      if (Math.abs(preMaxStrain2) < Math.abs(curEqvS)) {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, curEqvS);
        System.out.println("Não Ok 4");
      } else {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, preMaxStrain2);
        System.out.println("Não Ok 4-1");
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
      double k1cur = (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1));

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
        cW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
        cDW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
        cDW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1, f1);
    } else {
      // Computing conditions in direction 2;
      double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k1cur = Math.abs((Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1));
      double k1prev = Math.abs((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1));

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
        cW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
        cDW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
        cDW1 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1, f1);
    }

    aux = currentStrainEigenvalues.getElement(1, 1);
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k2cur = (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2);
      double k2prev = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2);
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2));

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
        cW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
        cDW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
        cDW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2, f2);
    } else {
      // Computing conditions in direction 2;
      double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k2cur = Math.abs((Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2));
      double k2prev = Math.abs((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2));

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
        cW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
        cDW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
        cDW2 = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2, f2);
    }

    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1, cW1);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1, cDW1);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2, cW2);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2, cDW2);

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
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2, 0.0);

    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES, new Tensor(2));
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, new IMatrix(3, 3));

    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, false);

    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2, 0.0);

    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2, 0.0);

    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES, new Tensor(2));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, new IMatrix(3, 3));

    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, false);

    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2, 0.0);
    
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, true);
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, true);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.EIGENVALUES_IVAR, new Tensor(2));
    cv.put(Degeneration.EIGENVALUES_DIVAR, new Tensor(2));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));

  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_1));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_1));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.W_2));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.DW_2));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_EIGENVALUES));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.TRANSFORMATION_MATRIX));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.IS_DAMAGE));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_1));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_2));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_1));
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_2));
  }
  
  
  
}
