package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedMovingFocalPoint;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.PopovicsLaw;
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
  
  /** The loading function 1. */
  public static final String LOADING_FUNCTION_POINT_1 = "LOADING_FUNCTION_POINT_1";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_POINT_2 = "LOADING_FUNCTION_POINT_2";
  
  public static final String STRAIN_RELOAD_1 = "STRAIN_RELOAD_1";
  
  public static final String STRAIN_RELOAD_2 = "STRAIN_RELOAD_2";
  
  public static final String RELOAD_STARTS_1 = "RELOAD_STARTS_1";
  
  public static final String RELOAD_STARTS_2 = "RELOAD_STARTS_2";  
  
  /** The kappa value in the unload regime - Direction 1. */
  public static final String KAPPA_UNLOAD_1 = "KAPPA_UNLOAD_1";
  
  /** The kappa value in the reload regime - Direction 1. */
  public static final String KAPPA_RELOAD_1 = "KAPPA_RELOAD_1";
  
  /** The kappa value in the unload regime - Direction 2. */
  public static final String KAPPA_UNLOAD_2 = "KAPPA_UNLOAD_2";
  
  /** The kappa value in the reload regime - Direction 1. */
  public static final String KAPPA_RELOAD_2 = "KAPPA_RELOAD_2";
  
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
    IVector previousDam = (IVector)previous.get(Degeneration.DAMAGE_VALUES);
    double[] dv = previousDam.getVector();
    
    double kappaIncrement = 1.00;
    if (((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.KAPPA_INCREMENT) != null) {
      kappaIncrement = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.KAPPA_INCREMENT);
    } 
    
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
        System.out.println("Elastic - D1+");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        if (cW1 > dv[0]) {
          dv[0] = cW1;
        }
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        System.out.println("Damage- D1+");
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        if (cW1 > dv[0]) {
          dv[0] = cW1;
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) {
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
        if (k1cur > k01) {
          System.out.println("Unload - damage - D1+");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);
          
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, aux);
        } else {
          System.out.println("Unload - elastic - D1+");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }           
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01) > tol && Math.abs(auxPrevious) < Math.abs(aux)) {
        double auxReloadPrev = (Double) previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1);
        if (auxReloadPrev == 0.0) {
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);

          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, aux);
        } else {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxReloadPrev);
          if (mat instanceof PopovicsLaw && ((Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1) == false)) {
            System.out.println("Reload - changing kappa D1+"); 
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_1, k1cur);
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, true);
            cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, k1cur * kappaIncrement);
            cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, Math.abs(aux) - k1cur * kappaIncrement);
            previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, k1cur * kappaIncrement);
            previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, - k1cur * kappaIncrement);
            k1cur = kappaIncrement * k1cur;
            k1prev = kappaIncrement * k1prev;
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_1, k1cur);
          }
          if (mat instanceof PopovicsLaw) {
              System.out.println("Reload D1+");
              cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
              cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
              if (ev1Cur > (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_1)) {
                if (cW1 > dv[0]) {
                  dv[0] = cW1;
                }
              } 
          } else {
              System.out.println("Reload D1+");
              cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
              cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
          }
        }
      } else {
        System.out.println("Tilt - D1+");
//        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
//        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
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
        System.out.println("Elastic - D1-");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        if (cW1 > dv[0]) {
          dv[0] = cW1;
        }
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        System.out.println("Damage D1-");
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        if (cW1 > dv[0]) {
          dv[0] = cW1;
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) { //TESTAR PARA f1p < 0.0
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
        if (k1cur > k01) {
          System.out.println("Unload - damage D1-");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k1cur);
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, aux);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0");
          cW1 = 0.0;
          cDW1 = 0.0;
        } else {
          System.out.println("Unload - elastic D1-");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01Tension) > tol) {
        if (k1cur < k01) {
          System.out.println("Elastic - et to ec  D1-");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0)); 
          if (cW1 > dv[0]) {
            dv[0] = cW1;
          }
        } else if (Math.abs(auxPrevious) <= Math.abs(aux)) {      
          double auxReloadPrev = (Double)previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1);          
          if (auxReloadPrev == 0.0) {
            cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k1cur);
            cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k1cur);            
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, aux);
          } else {
            ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxReloadPrev);
            if (mat instanceof PopovicsLaw && ((Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1) == false)) {
              System.out.println("Reload - changing kappa  D1-"); 
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_1, k1cur);
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, true);
              cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, k1cur * kappaIncrement);
              cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, Math.abs(aux) - k1cur * kappaIncrement);
              previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, k1cur * kappaIncrement);
              previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, - k1cur * kappaIncrement);
              k1cur = kappaIncrement * k1cur;
              k1prev = kappaIncrement * k1prev;
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_1, k1cur);
            }
            if (mat instanceof PopovicsLaw) {
                System.out.println("Reload D1-");
                cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k1cur);//se der erro tirar o sinal do kappa
                cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k1cur);//se der erro tirar o sinal do kappa
                if (ev1Cur > (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_1)) {
                  if (cW1 > dv[0]) {
                    dv[0] = cW1;
                  }
                } 
            } else {
                System.out.println("Reload D1-");
                cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k1cur);
                cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k1cur);
            }
          }
        }
      } else {
        System.out.println("Tilt D1-");
//        if (aux == 0.0) {
//          cW1 = 0.0;
//          cDW1 = 0.0;     
//        } else {
//          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
//          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
//        }
        
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    }    
    
    
    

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
        System.out.println("Elastic D2+");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        if (cW2 > dv[1]) {
          dv[1] = cW2;
        }
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        System.out.println("Damage D2+ ");
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        if (cW2 > dv[1]) {
          dv[1] = cW2;
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);
        if (k2cur > k02) {
          System.out.println("Unload - damage D2+");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, aux);
        } else {
          System.out.println("Unload - elastic D2+");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02) > tol && Math.abs(auxPrevious) <= Math.abs(aux) ) {
        // Reloading
        double auxReloadPrev = (Double)previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2);
        if (auxReloadPrev == 0.0) {
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
          
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, aux);
        } else {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxReloadPrev);
          if (mat instanceof PopovicsLaw && ((Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2) == false)) {
            System.out.println("Reload - changing kappa D2+");
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_2, k2cur);
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, true);
            cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, k2cur * kappaIncrement);
            cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, Math.abs(aux) - k2cur * kappaIncrement);
            previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, k2cur * kappaIncrement);
            previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, - k2cur * kappaIncrement);
            k2cur = kappaIncrement * k2cur;
            k2prev = kappaIncrement * k2prev;
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_2, k2cur);
          }
          if (mat instanceof PopovicsLaw) {
              System.out.println("Reload D2+");
              cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
              cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
              if (ev2Cur > (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_2)) {
                if (cW2 > dv[1]) {
                  dv[1] = cW2;
                }
              } 
          } else {
              System.out.println("Reload D2+");
              cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
              cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
          }
        }
      } else {
        System.out.println("Tilt D2+");
//        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
//        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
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
        System.out.println("Elastic D2-");
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        if (cW2 > dv[1]) {
          dv[1] = cW2;
        }
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        System.out.println("Damage D2-");
        // Loading with damage
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        if (cW2 > dv[1]) {
          dv[1] = cW2;
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);
        if (k2cur > k02) {
          System.out.println("Unload - damage D2-");
          cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, aux);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k2cur);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0 D2-");
          cW2 = 0.0;
          cDW2 = 0.0;
        } else {
          System.out.println("Unload - elastic D2-");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02Tension) > tol) {
        if (k2cur < k02) {
          System.out.println("Elastic - et to ec D2-");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
          if (cW2 > dv[1]) {
            dv[1] = cW2;
          }
        } else if (Math.abs(auxPrevious) <= Math.abs(aux)) {
          double auxReloadPrev = (Double)previous.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2);
          if (auxReloadPrev == 0.0) {
            cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, -k2cur);
            cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, -k2cur);            
            cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, aux);
          } else {
            ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxReloadPrev);
            if (mat instanceof PopovicsLaw && ((Boolean) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2) == false)) {
              System.out.println("Reload - changing kappa"); 
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_2, k2cur);
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, true);
              cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, k2cur * kappaIncrement);
              cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, Math.abs(aux) - k2cur * kappaIncrement);
              previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, k2cur * kappaIncrement);
              previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, - k2cur * kappaIncrement);
              k2cur = kappaIncrement * k2cur;
              k2prev = kappaIncrement * k2prev;
              cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_2, k2cur);
            }
            if (mat instanceof PopovicsLaw) {
                System.out.println("Reload D2-");
                cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k2cur);//se der erro tirar o sinal do kappa
                cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k2cur);//se der erro tirar o sinal do kappa
                if (ev2Cur > (Double) cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_2)) {
                  if (cW2 > dv[1]) {
                    dv[1] = cW2;
                  }
                } 
            } else {
                System.out.println("Reload D2-");
                cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, -k2cur);
                cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, -k2cur);
            }
          }
        }
      } else {
        System.out.println("Tilt D-");
//        if (aux == 0.0) {
//          cW2 = 0.0;
//          cDW2 = 0.0;     
//        } else {
//          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
//          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
//        }
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } 
    
    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, cW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, cDW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, cW2);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, cDW2);

   // IVector previousDam = (IVector)previous.get(Degeneration.DAMAGE_VALUES);
    //double[] dv = previousDam.getVector();
    //if (cW1 > dv[0]) {
    //  dv[0] = cW1;
    //}
    //if (cW2 > dv[1]) {
    //  dv[1] = cW2;
    //}
    
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(dv)); 
    
    //System.out.println("cW1 " + cW1);
    //System.out.println("cW2 " + cW2);
    //System.out.println("cDW1 " + cDW1);
    //System.out.println("cDW2 " + cDW2);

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
  /*protected void unLoadLaw1(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    
    // Getting the KAPPA values;
    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    double ec = -((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    // mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    boolean isFirst1 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1);
    if (isFirst1 && currentStrainEigenvalues.getElement(0,0) != 0.0) {
      if (currentStrainEigenvalues.getElement(0,0) > 0.0) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, -et);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, -ec);
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, false);
    }
    
    boolean isFirst2 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2);
    if (isFirst2 && currentStrainEigenvalues.getElement(1,1) != 0.0) {
      if (currentStrainEigenvalues.getElement(1,1) > 0.0) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
        previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, -et);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
        previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, -ec);
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, false);
    }

    // Computing the history variable in direction 1.
    double preMaxStrain1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
    double curEqvS = currentStrainEigenvalues.getElement(0, 0);
    if (curEqvS >= 0.0 && preMaxStrain1 > 0.0) { //monotonic, unload or reload tension
      if (preMaxStrain1 < curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      }

    } else if (curEqvS >= 0.0 && preMaxStrain1 < 0.0) { //unload, reload compression
      if (curEqvS <= et) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      }
    } else if (curEqvS <= 0.0 && preMaxStrain1 < 0.0) { // monotonic, unload or reload compression
      if (Math.abs(preMaxStrain1) < Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      }
    } else if (curEqvS <= 0.0 && preMaxStrain1 > 0.0) { //unload, reload tension
      if (Math.abs(curEqvS) <= Math.abs(ec)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, preMaxStrain1);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, curEqvS);
      }
    }

    // Computing the history variable in direction 2.
    double preMaxStrain2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
    curEqvS = currentStrainEigenvalues.getElement(1, 1);
    if (curEqvS >= 0.0 && preMaxStrain2 > 0.0) { //monotonic, unload or reload tension
      if (preMaxStrain2 < curEqvS) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      }

    } else if (curEqvS >= 0.0 && preMaxStrain2 < 0.0) { //unload, reload compression
      if (curEqvS <= et) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      }
    } else if (curEqvS <= 0.0 && preMaxStrain2 < 0.0) { // monotonic, unload or reload compression
      if (Math.abs(preMaxStrain2) < Math.abs(curEqvS)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      }
    } else if (curEqvS <= 0.0 && preMaxStrain2 > 0.0) { //unload, reload tension
      if (Math.abs(curEqvS) < Math.abs(ec)) {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, preMaxStrain2);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, curEqvS);
      }
    }

    double cW1 = 0.0;
    double cW2 = 0.0;
    double cDW1 = 0.0;
    double cDW2 = 0.0;
    //double ev1Cur = Math.abs(currentStrainEigenvalues.getElement(0, 0));
    //double ev2Cur = Math.abs(currentStrainEigenvalues.getElement(1, 1));
    
    Tensor previousStrainEigenvalues = (Tensor) previous.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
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
      double f1 = aux - k1cur;
      double k1p = k1cur - k1prev;
      double f1prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, f1p);

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01) < tol) { // && ev1Cur <= k0
        System.out.println("Elastic tension");
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        System.out.println("Damage tension");
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0
        // && f1p >
        // 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) { //TESTAR PARA f1p < 0.0
        //tension unload - right
        if (k1cur > k01) {
          System.out.println("Unload - damage - tension");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);
        } else if (Math.abs(k1cur - k01) < tol) {
          System.out.println("Unload - elastic - tension");
          // Unloading
         // cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
         // cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
      } else if ((f1 > 0.0 || Math.abs(f1) < tol) && (aux * k1cur < 0.0) && (f1prev > 0.0) && Math.abs(k1cur - ec) < tol) {
        //unload - it was compression and now is tension
        System.out.println("Monotonic tension - it was compression unload elastic and now is tension");
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
        //previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, et);
        f1 = aux - et;
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));   
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01) > tol) {
        //Tension reload - right
        System.out.println("Reload tension");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1) <= 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxPrevious);
        }
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
      } else if ((f1 > 0.0) && Math.abs(k1p) < tol && f1prev > 0.0 && Math.abs(k1cur - ec) > tol) {
        //compression - unload right and unload between right and left
        if (aux < ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_T)) {
          System.out.println("Unload damage compression right - right/left");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);   
        } else {
          System.out.println("Monotonic tension");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }             
      } else if ((f1 > 0.0) && Math.abs(k1p) < tol && f1p < 0.0 && Math.abs(k1cur - ec) > tol) {
        // compression - reload right
        System.out.println("Reload damage compression right - right/left");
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
      //double k01 = (((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      //double k01Tension = (((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k1cur = ((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double k1prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double f1 = aux - k1cur;
      double f1prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, f1p);

      if ((f1 > 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p < 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - ec) < tol) {
        // Elastic behavior
        System.out.println("Elastic compression");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p < 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p < 0.0 || Math.abs(k1p) < tol) && f1p < 0.0)) {
        // Loading with damage
        if (aux == 0.0) {
          System.out.println("Damage - eps 0.0");
          cW1 = 0.0;
          cDW1 = 0.0;
        } else {
          System.out.println("Damage compression");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }        
      } else if ((f1 > 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        if (Math.abs(k1cur) > Math.abs(ec)) {
          //comp unload legt
          System.out.println("Unload - damage - compression");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0"); //não se se será mais necessário
          // Unloading
          cW1 = 0.0;
          cDW1 = 0.0;
        } else {
          System.out.println("Unload - elastic - compression");
          //cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          //cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        }
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && (aux * k1cur < 0.0) && (f1prev < 0.0) && Math.abs(k1cur - et) < tol) {
        //unload - it was tension and now is compression
        System.out.println("compression elastic - it was tension unload elastic and now is compression");
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
        //previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, ec);
        f1 = aux - ec;
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));  
      } else if ((f1 > 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0 && Math.abs(k1cur - ec) > tol) {
        //reload left and left to right - compression
        /*
         * if (k1cur < k01) { System.out.println("Elastic - et to ec"); cW1 =
         * ((FractureMechanicsBasedMaterials)
         * mat).getDamage(currentStrainEigenvalues.getElement(0, 0)); cDW1 =
         * ((FractureMechanicsBasedMaterials)
         * mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
         * } else { // Reloading
         */
       /* System.out.println("Reload compression");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1) <= 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, auxPrevious);
        }
        cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - et) > tol) {
        //tension reload left
        cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k1cur);
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k1cur);
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1prev < 0.0 && Math.abs(k1cur - et) > tol) {
        //tension unload left and left-right
        if (Math.abs(aux) < Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_C))) {
          System.out.println("Unload damage tension - left");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k1cur);
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k1cur);
        } else {
          System.out.println("Monotonic compression");
          cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
          cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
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
    
    
    
    
    

    /*aux = currentStrainEigenvalues.getElement(1, 1);
    auxPrevious = previousStrainEigenvalues.getElement(1, 1);
    //double tol = Math.abs(aux / 100);
    //Tensor previousStrainEigenValues = (Tensor) previous.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);
    direction = 2;
    ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.DIRECTION, direction);
    //double previousAux = previousStrainEigenValues.getElement(0,0);
    if (aux > 0.0) {
      // Computing conditions in direction 1 - tension;
      double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k2cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double k2prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double f2 = aux - k2cur;
      double f2prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, f2p);

      if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p > 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - k02) < tol) { // && ev1Cur <= k0
        System.out.println("Elastic tension");
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        System.out.println("Damage tension");
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0
        // && f1p >
        // 0.0) {
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        //tension unload - right
        if (k2cur > k02) {
          System.out.println("Unload tension - damage");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
        } else {
          System.out.println("Unload tension - elastic");
          // Unloading
          // cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          // cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 > 0.0 || Math.abs(f2) < tol) && (aux * k2cur < 0.0) && (f2prev > 0.0) && Math.abs(k2cur - ec) < tol) {
        //unload - it was compression and now is tension
        System.out.println("tension elastic - it was compression unload elastic and now is tension");
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
        //previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, et);
        f2 = aux - et;
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));        
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02) > tol) {
        //Tension reload - right
        System.out.println("Reload damage tension");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2) <= 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxPrevious);
        }
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
      } else if ((f2 > 0.0) && Math.abs(k2p) < tol && f2prev > 0.0 && Math.abs(k2cur - ec) > tol) {
        //compression - unload right and unload between right and left
        if (aux < ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_T)) {
          System.out.println("Unload damage compression right - right/left");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);   
        } else {
          System.out.println("Monotonic tension");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }          
      } else if ((f2 > 0.0) && Math.abs(k2p) < tol && f2p < 0.0 && Math.abs(k2cur - ec) > tol) {
        // compression - reload right
        cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
      } else {
        System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        // cW1 = 1;
        // cDW1 = 1;
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } else if (aux <= 0.0) {
      // Computing conditions in direction 1 - compression;
      //double k02 = (((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      //double k02Tension = (((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k2cur = ((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double k2prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = aux - k2cur;
      double f2prev = ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));
      cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, f2p);

      if ((f2 > 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p < 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - ec) < tol) {
        // Elastic behavior
        System.out.println("Elastic compression");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p < 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p < 0.0 || Math.abs(k2p) < tol) && f2p < 0.0)) {
        // Loading with damage
        if (aux == 0.0) {
          System.out.println("Damage - eps 0.0"); 
          cW2 = 0.0;
          cDW2 = 0.0;
        } else {
          System.out.println("Damage compression");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 > 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        if (Math.abs(k2cur) > Math.abs(ec)) {
          //comp unload left
          System.out.println("Unload - damage - compression");
          // Unloading
          //((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_1, aux);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
        } else if (aux == 0.0) {
          System.out.println("Unload - elastic - eps 0.0"); //não se se será mais necessário
          // Unloading
          cW2 = 0.0;
          cDW2 = 0.0;
        } else {
          System.out.println("Unload - elastic - compression");
          //cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          //cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
        }
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && (aux * k2cur < 0.0) && (f2prev < 0.0) && Math.abs(k2cur - et) < tol) {
        //unload - it was tension and now is compression
        System.out.println("Elastic compression - it was unload elastic tension and now is compression");
        cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
        // previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, ec);
        f2 = aux - ec;
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 > 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0 && Math.abs(k2cur - ec) > tol) {
        //reload left and left to right - compression
        /*
         * if (k1cur < k01) { System.out.println("Elastic - et to ec"); cW1 =
         * ((FractureMechanicsBasedMaterials)
         * mat).getDamage(currentStrainEigenvalues.getElement(0, 0)); cDW1 =
         * ((FractureMechanicsBasedMaterials)
         * mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
         * } else { // Reloading
         */
        /*System.out.println("Reload damage compression");
        if ((Double) previous.get(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2) <= 0.0) {
          ((FractureMechanicsBasedMaterials) mat).setMaterialValues(FractureMechanicsBasedMaterials.EPS_RELOAD_2, auxPrevious);
        }
        cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - et) > tol) {
        //tension reload left
        cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageReload(aux, k2cur);
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusReload(aux, k2cur);
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2prev < 0.0 && Math.abs(k2cur - et) > tol) {
        //tension unload left and left-right
        if (Math.abs(aux) < Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.EPS_FOCAL_C))) {
          System.out.println("Unload damage tension - left");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getAuxDamageUnload(aux, k2cur);
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getAuxInelasticModulusUnload(aux, k2cur);
        } else {
          System.out.println("Monotonic compression");
          cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
          cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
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
    }  /*else if (aux == 0.0) {
      double k2cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      cW2 = 0.0;
      cDW2 = 0.0;
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    }*/

    /*cv.put(MlfoCmFixedScPlaneStressFilter.W_1, cW1);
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

  }*/



  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    cv.put("Material", mat); // to put this key inside the HashMap
    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, 0.0);

    cv.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, new Tensor(2));
    IMatrix identity = new IMatrix(3, 3);
    identity.setIdentity();
    cv.put(MlfoCmRotationalScPlaneStressFilter.TRANSFORMATION_MATRIX, identity);

    cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, false);

    cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_UNLOAD_2, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.KAPPA_RELOAD_2, 0.0);
    
    cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, 0.0);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, 0.0);
    
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, 0.0);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
    cv.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);
    

    previous.put(MlfoCmFixedScPlaneStressFilter.W_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.W_2, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.DW_2, 0.0);

    previous.put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, new Tensor(2));
    previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, identity);

    previous.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, false);

    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, 0.0);
    previous.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_POINT_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_POINT_2, 0.0);
    
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2, 0.0);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_1, false);
    previous.put(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.RELOAD_STARTS_2, false);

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
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_POINT_1));
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.LOADING_FUNCTION_POINT_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.LOADING_FUNCTION_POINT_2));
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.STRAIN_RELOAD_1, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_1));
    previous.put(MlfoCmFixedScPlaneStressFilterCyclic.STRAIN_RELOAD_2, cv.get(MlfoCmTensorialDamageFilterSmearedCrackingCyclic.STRAIN_RELOAD_2));
       
    previous.put(Degeneration.DAMAGE_VALUES, cv.get(Degeneration.DAMAGE_VALUES)); //new
  }
  
  
  
}
