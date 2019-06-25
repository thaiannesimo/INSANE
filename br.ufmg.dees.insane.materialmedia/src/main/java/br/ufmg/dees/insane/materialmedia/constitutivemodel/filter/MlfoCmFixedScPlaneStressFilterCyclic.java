/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.PopovicsSaenzIngraffea;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a smeared cracking fixed direction constitutive model
 * with multiples loading functions
 * and a cyclic loading based on Popovics and Saenz law.
 * 
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz extends MlfoCmFixedScPlaneStressFilter implements Serializable {// MUDAR PARA
  //MlfoCmFixedScPlaneStressFilterCyclic

  private static final long serialVersionUID = 1L;

  /** The loading regime on the direction 1. */
  public static final String IS_ELASTIC_DAMAGE1 = "IS_ELASTIC_DAMAGE1";
  /** The loading regime on the direction 1.*/
  public static final String IS_UNLOAD_RELOAD1 = "IS_UNLOAD_RELOAD1";
  
  /** The loading regime on the direction 2. */
  public static final String IS_ELASTIC_DAMAGE2 = "IS_ELASTIC_DAMAGE2";
  /** The loading regime on the direction 1.*/
  public static final String IS_UNLOAD_RELOAD2 = "IS_UNLOAD_RELOAD2";
  
  /** The fictitious damage on the direction 1. */
  public static final String FICTITIUS_W1 = "FICTITIUS_W1";
  /** The fictitious damage on the direction 2.*/
  public static final String FICTITIUS_W2 = "FICTITIUS_W2";
  
  
  private double tol = 0.000000001; 
  
  /** Constructs this Constitutive Model. */
  public MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz() {
    this.setSymmetrized(true);
  }

  /**
   * Method to compute the stress tensor.
   * 
   * @param am analysis model
   * @param mat material
   * @param cv constitutive variables
   * @return stressTensor
   */
  public Tensor computeStress(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = null;
    /*if() {*/
      secantTensor = this.getSecantTensor(am, mat, cv);
    /*} else {
      secantTensor = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k1cur, auxPrevious);//como lidar, tenho um double preciso de um tensor
    }*/
    Tensor strainTensor = ((Tensor) cv.get(UnifiedConstitutiveModelFilter.STRAIN_TENSOR));
    Tensor stressTensor = secantTensor.ijkldotkl(strainTensor);
    return stressTensor;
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
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.STRAIN_EIGENVALUES);
    Tensor previousStrainEigenvalues = (Tensor) previous.get(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.STRAIN_EIGENVALUES);
    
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
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k1cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) > tol) && Math.abs(k1cur - k01) < tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol || Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1) > tol) {
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0
        // && f1p >
        // 0.0) {
        // Loading with damage
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && Math.abs(f1p) < tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        // Unloading
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, false);
        //cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, true);
        cW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k1cur, auxPrevious);
        cDW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k1cur, auxPrevious);
      } else if ((f1 < 0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && Math.abs(f1p) > tol && Math.abs(k1cur - k01) > tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, true);
        cW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k1cur, auxPrevious);
        cDW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k1cur, auxPrevious);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
        // cW1 = 1;
        // cDW1 = 1;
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
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        // Unloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, true);
        cW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k1cur, auxPrevious);
        cDW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k1cur, auxPrevious);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, true);
        cW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k1cur, auxPrevious);
        cDW1 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k1cur, auxPrevious);
      } else {
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, f1);
    }

    aux = currentStrainEigenvalues.getElement(1, 1);
    auxPrevious = previousStrainEigenvalues.getElement(1, 1);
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
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, true);
        cW2 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k2cur, auxPrevious);
        cDW2 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k2cur, auxPrevious);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, true);
        cW2 = ((PopovicsSaenzIngraffea) mat).getFictitiousDamage(aux, k2cur, auxPrevious);
        cDW2 = ((PopovicsSaenzIngraffea) mat).getFictitiousInelasticModulus(aux, k2cur, auxPrevious);
      } else {
        // System.out.println("Tilt");
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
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
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));       
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, true);
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);//mudar para damage*
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, false);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, true);
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);//mudar para damage*
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        System.out.println("Tilt");
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
        cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.LOADING_FUNCTION_2, f2);
    }

    cv.put(MlfoCmFixedScPlaneStressFilter.W_1, cW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_1, cDW1);
    cv.put(MlfoCmFixedScPlaneStressFilter.W_2, cW2);
    cv.put(MlfoCmFixedScPlaneStressFilter.DW_2, cDW2);

    double[] dv = new double[2];
    dv[0] = cW1;
    dv[1] = cW2;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam); //armazenar sempre o maior cW1 e cW2
    //COMPARAR COM O PREVIOUS E PEGAR O MAIOR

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

    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, true);
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, true);
    
    cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE1, true);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD1, false);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_ELASTIC_DAMAGE2, true);
    cv.put(MlfoCmFixedScPlaneStressFilterCyclicPopovicsSaenz.IS_UNLOAD_RELOAD2, false);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.EIGENVALUES_IVAR, new Tensor(2));
    cv.put(Degeneration.EIGENVALUES_DIVAR, new Tensor(2));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));


  }


}