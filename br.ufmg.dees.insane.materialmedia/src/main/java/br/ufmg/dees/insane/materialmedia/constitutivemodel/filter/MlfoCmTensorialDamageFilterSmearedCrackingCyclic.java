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
 * This class represents a smeared cracking fixed direction constitutive model using Damage Effect Tensor with cyclic loading.
 * with multiples loading functions.
 * 
 * @author Lívia Ramos Santos Pereira.
 * @since 23/08/2019
 */
public class MlfoCmTensorialDamageFilterSmearedCrackingCyclic extends MlfoCmTensorialDamageFilterSmearedCracking implements Serializable {
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  public static final String type = MlfoCmTensorialDamageFilterSmearedCrackingCyclic.class.getSimpleName();
  
  private double tol = 0.000000001; //originalmente era 10-9
  
  /** Constructs this Constitutive Model. */
  public MlfoCmTensorialDamageFilterSmearedCrackingCyclic() {
    this.setSymmetrized(false);
    //asymmetric model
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
    Tensor previousStrainEigenvalues = (Tensor) previous.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);

    // Getting the KAPPA values;
    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    // double ec = ((FractureMechanicsBasedMaterials)
    // mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    boolean isFirst1 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1);
    if (isFirst1) {
      cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
      previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
      cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, false);
    }
    boolean isFirst2 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2);
    if (isFirst2) {
      cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
      previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
      cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, false);
    }

    // Computing the history variable in direction 1.
    double preMaxStrain1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
    double curEqvS = currentStrainEigenvalues.getElement(0, 0);
    if (curEqvS >= 0.0) {
      if (preMaxStrain1 < curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      }

    } else {
      if (Math.abs(preMaxStrain1) < Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      }
    }

    // Computing the history variable in direction 2.
    double preMaxStrain2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
    curEqvS = currentStrainEigenvalues.getElement(1, 1);
    if (curEqvS >= 0.0) {
      if (preMaxStrain2 < curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      }

    } else {
      if (Math.abs(preMaxStrain2) < Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      }
    }

    double cW1 = 0.0;
    double cW2 = 0.0;
    double cDW1 = 0.0;
    double cDW2 = 0.0;
    double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0, 0));
    double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1, 1));
    
    double aux = currentStrainEigenvalues.getElement(0, 0);
    double auxPrevious = previousStrainEigenvalues.getElement(0, 0);
    //double tol = Math.abs(aux / 100);
    //Tensor previousStrainEigenValues = (Tensor) previous.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    int direction = 1;
    ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.DIRECTION, direction);
    //double previousAux = previousStrainEigenValues.getElement(0,0);
    if (aux > 0.0) {
      // Computing conditions in direction 1 - tension;
      double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k1cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, f1p);

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01) < tol) { // && ev1Cur <= k0
        System.out.println("Elastic");
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        System.out.println("Damage");
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0
        // && f1p >
        // 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) { //TESTAR PARA f1p < 0.0
        if (k1cur > k01) {
          System.out.println("Unload - damage");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);
        } else {
          System.out.println("Unload - elastic");
          // Unloading
         // cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
         // cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01) > tol && Math.abs(auxPrevious) < Math.abs(aux)) {
        System.out.println("Reload");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1) <= 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxPrevious);
        }
        else {
          System.out.println("Entrar aqui!");
        }
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
      } else {
        System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        // cW1 = 1;
        // cDW1 = 1;
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    } else if (aux <= 0.0) {
      // Computing conditions in direction 1 - compression;
      double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k01Tension = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k1cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double k1prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, f1p);

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01Tension) < tol) {
        // Elastic behavior
        System.out.println("Elastic");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        // Loading with damage
        System.out.println("Damage");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        if (k1cur > k01) {
          System.out.println("Unload - damage");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k1cur);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0");
          // Unloading
          cW1 = 0.0;
          cDW1 = 0.0;
        } else {
          System.out.println("Unload - elastic");
          //cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          //cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01Tension) > tol) {
        if (k1cur < k01) {
          System.out.println("Elastic - et to ec");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));  
        } else if (Math.abs(auxPrevious) <= Math.abs(aux)) {
          // Reloading
          System.out.println("Reload");
          if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1) < 0.0) {
            ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxPrevious);
          }
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k1cur);
        }
      } else {
        System.out.println("Tilt");
        if (aux == 0.0) {
          cW1 = 0.0;
          cDW1 = 0.0;     
        } else {
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
        
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    } /*else if (aux == 0.0) {
      double k1cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      cW1 = 0.0;
      cDW1 = 0.0;
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    }*/
    
    
    
    
    

    aux = currentStrainEigenvalues.getElement(1, 1);
    auxPrevious = previousStrainEigenvalues.getElement(1, 1); 
    //tol = Math.abs(aux / 100);
    direction = 2;
    ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.DIRECTION, direction);
    //previousAux = previousStrainEigenValues.getElement(1, 1);
    if (aux > 0.0) {
      // Computing conditions in direction 2 - tension;
      double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k2cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double k2prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, f2p);

      if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p > 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - k02) < tol) {
        // Elastic behavior
        System.out.println("Elastic");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        System.out.println("Damage");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        if (k2cur > k02) {
          System.out.println("Unload - damage");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, aux);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
        } else {
          System.out.println("Unload - elastic");
          //cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
          //cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02) > tol && Math.abs(auxPrevious) <= Math.abs(aux) ) {
        // Reloading
        System.out.println("Reload");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2) < 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxPrevious);
        }
        cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
      } else {
        System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } else if (aux <= 0.0) {
      // Computing conditions in direction 2 - compression;
      double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k02Tension = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k2cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double k2prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, f2p);

      if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p > 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - k02Tension) < tol) {
        System.out.println("Elastic");
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        System.out.println("Damage");
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        if (k2cur > k02) {
          System.out.println("Unload - damage");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, aux);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k2cur);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0");
          // Unloading
          cW2 = 0.0;
          cDW2 = 0.0;
        } else {
          System.out.println("Unload - elastic");
          //cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
          //cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02Tension) > tol) {
        if (k2cur < k02) {
          System.out.println("Elastic - et to ec");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));  
        } else if (Math.abs(auxPrevious) <= Math.abs(aux)) {
          //System.out.println("Reload");
          // Reloading
          System.out.println("Reload");
          if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2) <= 0.0) {
            ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxPrevious);
          }
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k2cur);
        }
      } else {
        System.out.println("Tilt");
        if (aux == 0.0) {
          cW2 = 0.0;
          cDW2 = 0.0;     
        } else {
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } /*else if (aux == 0.0) {
      double k2cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      cW2 = 0.0;
      cDW2 = 0.0;
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    }*/

    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, cW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, cDW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, cW2);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, cDW2);

    IVector previousDam = (IVector)previous.get(Degeneration.DAMAGE_VALUES);
    double[] dv = previousDam.getVector();
    if (cW1 > dv[0]) {
      dv[0] = cW1;
    }
    if (cW2 > dv[1]) {
      dv[1] = cW2;
    }
    
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(dv)); 
    
    System.out.println("cW1 " + cW1);
    System.out.println("cW2 " + cW2);
    System.out.println("cDW1 " + cDW1);
    System.out.println("cDW2 " + cDW2);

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
    cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, 0.0);
    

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
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, 0.0);

    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, true);
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, true);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.EIGENVALUES_IVAR, new Tensor(2));
    cv.put(Degeneration.EIGENVALUES_DIVAR, new Tensor(2));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));
    
    previous.put(Degeneration.DAMAGE_VALUES, new IVector(2));//new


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
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, cv.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1));
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, cv.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2));
       
    previous.put(Degeneration.DAMAGE_VALUES, cv.get(Degeneration.DAMAGE_VALUES)); //new
  }
  
  
  
}
