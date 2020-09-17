/*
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
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * This class represents a smeared cracking fixed direction constitutive model with multiples loading functions.
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MlfoCmFixedScPlaneStressFilter extends MlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The transformation matrix. */
  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String W_1 = "W1";

  public static final String W_2 = "W2";

  public static final String DW_1 = "DW1";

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
  
  private double tol = 0.000000001; 

  /** Constructs this Constitutive Model. */
  public MlfoCmFixedScPlaneStressFilter() {
    this.setSymmetrized(true);
  }

  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double w1 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.W_1);
    double w2 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.W_2);

    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double e1 = (1.0 - w1) * e0;
    double e2 = (1.0 - w2) * e0;
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
    double bth = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH).doubleValue();
    double g0 = e0 / (2.0 * (1.0 + v));
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    if (g12 < bth * g0) {
      g12 = bth * g0;
    }
    double coef = 1.0 / (1.0 - ((e1 * e2 * v * v) / (e0 * e0)));

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, e1);
    secantTensor.setElement(1, 1, (v * e1 * e2) / e0);
    secantTensor.setElement(3, 3, (v * e1 * e2) / e0);
    secantTensor.setElement(4, 4, e2);
    secantTensor.setElement(0, 4, (1 - ((e1 * e2 * v * v) / (e0 * e0))) * g12);
    secantTensor.scale(coef);

    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double w1 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.W_1);
    double w2 = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.W_2);

    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

    final double dE1111Dw1 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
    final double dE1111Dw2 = -(e0 * (v * v) * (w1 - 1.0) * (w1 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
    final double dE1122Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)))
        - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    final double dE1122Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)))
        - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    final double dE2211Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)))
        - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    final double dE2211Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)))
        - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    final double dE2222Dw1 = -(e0 * (v * v) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
    final double dE2222Dw2 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
    final double dE1212Dw1 = (-(e0 * (w2 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0))
        - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w2 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    final double dE1212Dw2 = (-(e0 * (w1 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0))
        - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w1 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));

    Tensor mnc = new Tensor(3);
    mnc.setElement(0, 0, 1.0);
    mnc.setElement(1, 4, 1.0);

    Tensor mm = new Tensor(5);
    mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
    mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
    mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
    mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
    mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
    mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
    mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
    mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
    mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
    mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));

    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES);

    Tensor m = new Tensor(mm.mijkldotkl(strains));

    return m;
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

    // Tensor strain = new Tensor(2);
    // strain.setTensor(am.getActiveInternalVariablesTensor(e));
    // cv.put(UnifiedConstitutiveModelFilter.STRAIN_TENSOR, strain);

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
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE,true);
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e1) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, true);
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

      if (e2 >= 0) {
        if (Math.abs(et) - Math.abs(e2) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, true);
          previous.put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e2) < MlfoCmFixedScPlaneStressFilter.ZERO) {
          cv.put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, true);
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

    // Tensor stress = this.computeStress(am, mat, cv);
    // cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stress);

    Tensor stressEigenvalues = new Tensor(2);
    stressEigenvalues = this.getSecantTensor(am, mat, cv).ijkldotkl(strainEigenvalues);
    cv.put(Degeneration.EIGENVALUES_IVAR, strainEigenvalues);
    cv.put(Degeneration.EIGENVALUES_DIVAR, stressEigenvalues);

  }

  /**
   * The method computes the unload law.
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
    double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    boolean isFirst1 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1);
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
    boolean isFirst2 = (Boolean) cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2);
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

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) > tol) && Math.abs(k1cur - k01) < tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        System.out.println("Elastic");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol || Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1) > tol) {
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        System.out.println("Damage");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && Math.abs(f1p) < tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        System.out.println("Unload");
        // Unloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if ((f1 < 0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && Math.abs(f1p) > tol && Math.abs(k1cur - k01) > tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        System.out.println("Reload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        System.out.println("Tilt");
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
        System.out.println("Elastic");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        System.out.println("Damage");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        // Unloading
        System.out.println("Unload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        System.out.println("Reload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        System.out.println("Tilt");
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
        System.out.println("Elastic");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        System.out.println("Damage");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        System.out.println("Unload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        System.out.println("Reload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        System.out.println("Tilt");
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
        System.out.println("Elastic");
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
        // Loading with damage
        System.out.println("Damage");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
        // Unloading
        System.out.println("Unload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        System.out.println("Reload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        System.out.println("Tilt");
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
  }*/
  
  /**
   * The method computes the unload law.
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
   // double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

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
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k01 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k1cur = (Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01) < tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p >= 0.0 && k1cur == k01) {
        // Elastic behavior
        System.out.println("Elastic");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0))  {
        // if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
        // Loading with damage
        System.out.println("Damage");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
        System.out.println("Unload");
        // Unloading
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01) > tol) {
        // if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        System.out.println("Reload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        System.out.println("Tilt");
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
      double k01Tension = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k1prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1));

      if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && (f1p > 0.0 || Math.abs(f1p) < tol) && Math.abs(k1cur - k01Tension) < tol)  {
        // Elastic behavior
        System.out.println("Elastic");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && Math.abs(f1p) < tol) || (Math.abs(f1) < tol && (k1p > 0.0 || Math.abs(k1p) < tol) && f1p > 0.0)) {
        // Loading with damage
        System.out.println("Damage");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p < 0.0) {
        // Unloading
        System.out.println("Unload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else if ((f1 < 0.0 || Math.abs(f1) < tol) && Math.abs(k1p) < tol && f1p > 0.0 && Math.abs(k1cur - k01Tension) > tol) {
        // Reloading
        System.out.println("Reload");
        cW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_1);
      } else {
        System.out.println("Tilt");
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

      if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p > 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - k02) < tol) {
        // Elastic behavior
        System.out.println("Elastic");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        // Loading with damage
        System.out.println("Damage");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        System.out.println("Unload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2); //pq nao DW_2
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02) > tol) {
        // Reloading
        System.out.println("Reload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, f2);
    } else {
      // Computing conditions in direction 2;
      double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k02Tension = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T));
      double k2cur = Math.abs((Double) cv.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double k2prev = Math.abs((Double) previous.get(MlfoCmFixedScPlaneStressFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2));

      if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && (f2p > 0.0 || Math.abs(f2p) < tol) && Math.abs(k2cur - k02Tension) < tol) {
        System.out.println("Elastic");
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && Math.abs(f2p) < tol) || (Math.abs(f2) < tol && (k2p > 0.0 || Math.abs(k2p) < tol) && f2p > 0.0)) {
        // Loading with damage
        System.out.println("Damage");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p < 0.0) { //TESTAR PARA f1p < 0.0
        // Unloading
        System.out.println("Unload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else if ((f2 < 0.0 || Math.abs(f2) < tol) && Math.abs(k2p) < tol && f2p > 0.0 && Math.abs(k2cur - k02Tension) > tol) {
        // Reloading
        System.out.println("Reload");
        cW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmFixedScPlaneStressFilter.W_2);
      } else {
        System.out.println("Tilt");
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
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, dam);
  }
  
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[2];
    labels[0] = MlfoCmFixedScPlaneStressFilter.W_1;
    labels[1] = MlfoCmFixedScPlaneStressFilter.W_2;
    return labels;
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
    
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, true);
    cv.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, true);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.EIGENVALUES_IVAR, new Tensor(2));
    cv.put(Degeneration.EIGENVALUES_DIVAR, new Tensor(2));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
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
    previous.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1, cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_1));
    previous.put(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2, cv.get(MlfoCmFixedScPlaneStressFilter.IS_FIRST_2));
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter#getDegenerationAverageValues(br.ufmg.dees.insane.materialmedia.degeneration.Degeneration, java.util.ArrayList)
   */
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    
    for (int i = 0; i<previousDegenerations.size(); i++) {
      Degeneration dg = previousDegenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());
      double w1 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.W_1);
      double dw1 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.DW_1);
      double w2 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.W_2);
      double dw2 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.DW_2);
      double kappa1 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.KAPPA_1);
      double kappa2 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.KAPPA_2);
      double loadingFunction1 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1);
      double loadingFunction2 = (Double) dg.getRepresentation().getPreviousVariables(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2);
      
      double[] vec = new double[8];
      vec[0] = w1;
      vec[1] = dw1;
      vec[2] = w2;
      vec[3] = dw2;
      vec[4] = kappa1;
      vec[5] = kappa2;
      vec[6] = loadingFunction1;
      vec[7] = loadingFunction2;

      IVector localValues = new IVector(vec);
      values.add(i, localValues);

      double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
      double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
      weights.add(i, w * j);
    }
    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) dgn.getRepresentation().getCartesianCoords());
    nlocal.setDistributionFunction((DistributionFunction) dgn.getRepresentation().getConstitutiveVariables().get(Degeneration.ALPHA));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.W_1, nonLocalValues.getElement(0));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.DW_1, nonLocalValues.getElement(1));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.W_2, nonLocalValues.getElement(2));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.DW_2, nonLocalValues.getElement(3));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, nonLocalValues.getElement(4));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, nonLocalValues.getElement(5));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, nonLocalValues.getElement(6));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, nonLocalValues.getElement(7));
    
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.W_1, nonLocalValues.getElement(0));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.DW_1, nonLocalValues.getElement(1));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.W_2, nonLocalValues.getElement(2));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.DW_2, nonLocalValues.getElement(3));    
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.KAPPA_1, nonLocalValues.getElement(4));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.KAPPA_2, nonLocalValues.getElement(5));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_1, nonLocalValues.getElement(6));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.LOADING_FUNCTION_2, nonLocalValues.getElement(7));
 
    Degeneration closestDgn = null;
    
    IPoint3d currentDgnCoords = dgn.getRepresentation().getCartesianCoords();
    double smallestDistance = 0.0;
    for(int i = 0; i<previousDegenerations.size(); i++) {
      IPoint3d previousDgnCoords = previousDegenerations.get(i).getRepresentation().getCartesianCoords();
      
      double distance = currentDgnCoords.distance(previousDgnCoords);
      if(smallestDistance == 0) {
        smallestDistance = distance;
      }
      if(distance <= smallestDistance) {
        smallestDistance = distance;
        closestDgn = previousDegenerations.get(i);
      }
    }
    
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE));
    dgn.getRepresentation().getPreviousVariables().put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES));
    
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.TRANSFORMATION_MATRIX));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.IS_DAMAGE));
    dgn.getRepresentation().getConstitutiveVariables().put(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES, closestDgn.getRepresentation().getConstitutiveVariables(MlfoCmFixedScPlaneStressFilter.STRAIN_EIGENVALUES));
    
    
  }

}