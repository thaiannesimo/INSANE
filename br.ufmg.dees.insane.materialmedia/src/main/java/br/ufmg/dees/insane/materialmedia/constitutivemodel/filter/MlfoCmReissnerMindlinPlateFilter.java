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

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.OnePointConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a orthotropic smeared craking constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class MlfoCmReissnerMindlinPlateFilter extends MlfConstitutiveModelFilter implements Serializable {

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
  
  /** The strain of this owner used in physically nonlinear analysis. */
  public static final String STRAINS = "STRAINS";

  /** The coords of this owner used in geometrically nonlinear analysis. */
  public static final String COORDS = "COORDS";

  private boolean isFirst1 = true;
  private boolean isFirst2 = true;

  /** Constructs this Constitutive Model. */
  public MlfoCmReissnerMindlinPlateFilter() {
    this.setSymmetrized(true);
  }

  /**
   * getElasticTensor.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    IMatrix e = mat.getPs();
    double e1 = e.getElement(0, 0);
    double e2 = e.getElement(1, 1);
    double v = e.getElement(0, 1);
    double g12 = e.getElement(3, 3);
    double g13 = e.getElement(4, 4);
    double g23 = e.getElement(5, 5);
    double k = (1.0 / (1.0 - (v * v)));

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, (k * e1));
    secantTensor.setElement(1, 1, (k * v * e1));
    secantTensor.setElement(3, 3, (k * v * e1));
    secantTensor.setElement(4, 4, (k * e2));
    secantTensor.setElement(0, 4, (k * (1.0 - (v * v)) * g12));
    secantTensor.setElement(0, 8, (5 * g13 / 6));
    secantTensor.setElement(4, 8, (5 * g23 / 6));
    return secantTensor;
  }

  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    double w1 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.W_1);
    double w2 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.W_2);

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
    double g13 = g12;
    double g23 = g12;
    double coef = 1.0 / (1.0 - ((e1 * e2 * v * v) / (e0 * e0)));

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, e1);
    secantTensor.setElement(1, 1, (v * e1 * e2) / e0);
    secantTensor.setElement(3, 3, (v * e1 * e2) / e0);
    secantTensor.setElement(4, 4, e2);
    secantTensor.setElement(0, 4, (1.0 - ((e1 * e2 * v * v) / (e0 * e0))) * g12);
    secantTensor.setElement(0, 8, (5.0 / 6.0) * (1.0 - ((e1 * e2 * v * v) / (e0 * e0))) * g13);
    secantTensor.setElement(4, 8, (5.0 / 6.0) * (1.0 - ((e1 * e2 * v * v) / (e0 * e0))) * g23);
    secantTensor.scale(coef);

    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    double w1 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.W_1);
    double w2 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.W_2);

    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);

    Tensor mnc = new Tensor(3);
    mnc.setElement(0, 0, 1.0);
    mnc.setElement(1, 4, 1.0);

    double dE1111Dw1 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
    double dE1111Dw2 = -(e0 * (v * v) * (w1 - 1.0) * (w1 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
    double dE1122Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    double dE1122Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    double dE2211Dw1 = ((e0 * (v * v * v) * (w1 - 1.0) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w2 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    double dE2211Dw2 = ((e0 * (v * v * v) * (w1 - 1.0) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2))) - ((e0 * v * (w1 - 1.0)) / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0));
    double dE2222Dw1 = -(e0 * (v * v) * (w2 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2));
    double dE2222Dw2 = (e0 / ((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0)) - ((e0 * (v * v) * (w1 - 1.0) * (w2 - 1.0)) / (Math.pow(((v * v) * (w1 - 1.0) * (w2 - 1.0) - 1.0), 2)));
    double dE1212Dw1 = (-(e0 * (w2 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w2 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    double dE1212Dw2 = (-(e0 * (w1 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w1 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    double dE1313Dw1 = (5 / 6) * (-(e0 * (w2 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w2 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    double dE1313Dw2 = (5 / 6) * (-(e0 * (w1 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w1 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    double dE2323Dw1 = (5 / 6) * (-(e0 * (w2 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w2 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));
    double dE2323Dw2 = (5 / 6) * (-(e0 * (w1 - 1.0)) / (w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0)) - ((e0 * (w1 - 1.0) * (w2 - 1.0) * (2.0 * v * (w1 - 1.0) - 1.0)) / (Math.pow(w1 + w2 - 2 * v * (w1 - 1.0) * (w2 - 1.0) - 2.0, 2)));

    Tensor mm = new Tensor(5);
    mm.setElement(0, 0, dE1111Dw1 * mnc.getElement(0, 0));
    mm.setElement(1, 1, dE1122Dw1 * mnc.getElement(0, 0));
    mm.setElement(3, 3, dE2211Dw1 * mnc.getElement(0, 0));
    mm.setElement(4, 4, dE2222Dw1 * mnc.getElement(0, 0));
    mm.setElement(0, 4, dE1212Dw1 * mnc.getElement(0, 0));
    mm.setElement(0, 8, dE1313Dw1 * mnc.getElement(0, 0));
    mm.setElement(4, 8, dE2323Dw1 * mnc.getElement(0, 0));

    mm.setElement(0, 9, dE1111Dw2 * mnc.getElement(1, 4));
    mm.setElement(1, 10, dE1122Dw2 * mnc.getElement(1, 4));
    mm.setElement(3, 12, dE2211Dw2 * mnc.getElement(1, 4));
    mm.setElement(4, 13, dE2222Dw2 * mnc.getElement(1, 4));
    mm.setElement(0, 13, dE1212Dw2 * mnc.getElement(1, 4));
    mm.setElement(0, 17, dE1313Dw2 * mnc.getElement(1, 4));
    mm.setElement(4, 17, dE2323Dw2 * mnc.getElement(1, 4));

    Tensor strains = new Tensor(2);
    strains = (Tensor) cv.get(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES);

    Tensor m = new Tensor(mm.mijkldotkl(strains));

    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(3);
    // IVector strains = (IVector)cv.get(OnePointConstModel.STRAINS);
    // if(strains.getElement(0)<0){
    // n.setElement(0, 0, -1.0);
    // } else{
    // n.setElement(0, 0, 1.0);
    // }
    // if(strains.getElement(1)<0){
    // n.setElement(1, 4, -1.0);
    // } else{
    // n.setElement(1, 4, 1.0);
    // }
    n.setElement(0, 0, 1.0);
    n.setElement(1, 4, 1.0);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dw1dk1 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.DW_1);
    double dw2dk2 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.DW_2);
    h.setElement(0, 0, dw1dk1);
    h.setElement(1, 1, dw2dk2);
    h.setElement(2, 2, 0.0);
    return h;
  }

  /**
   * updateConstitutivesVariables.
   */
  public void updateConstitutivesVariables(IVector ge, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector strains = (IVector) cv.get(OnePointConstModel.STRAINS);
    if (!((Boolean) cv.get(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE))) {
      IMatrix aux = cpm.getActiveInternalVariablesTensor(strains);
      aux.trim(2, 2);
      IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
      IMatrix values = ievd.getD();

      Tensor strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);
      cv.put(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES, strainEigenvalues);

      IMatrix eigenvectors = new IMatrix(ievd.getV());
      eigenvectors.transpose();
      IMatrix transMatrix = cpm.getStrainTransformationMatrix(eigenvectors);
      cv.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, transMatrix);

      // Computing the crack limit
      double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.F_T)
          / ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
      double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

      double e1 = strainEigenvalues.getElement(0, 0);
      double e2 = strainEigenvalues.getElement(1, 1);
      // Checking if starts cracking
      if (e1 >= 0) {
        if (Math.abs(et) - Math.abs(e1) < MlfoCmReissnerMindlinPlateFilter.ZERO) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, true);
          previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e1) < MlfoCmReissnerMindlinPlateFilter.ZERO) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, true);
          previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

      if (e2 >= 0) {
        if (Math.abs(et) - Math.abs(e2) < MlfoCmReissnerMindlinPlateFilter.ZERO) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, true);
          previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      } else {
        if (Math.abs(ec) - Math.abs(e2) < MlfoCmReissnerMindlinPlateFilter.ZERO) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, true);
          previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, transMatrix);
        }
      }

    } else {
      cv.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, previous.get(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX));
      IVector localStrain = ((IMatrix) cv.get(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX)).mul(strains);

      IMatrix values = cpm.getActiveInternalVariablesTensor(localStrain);
      values.trim(2, 2);
      Tensor strainEigenvalues = new Tensor(2);
      strainEigenvalues.setTensor(values);

      cv.put(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES, strainEigenvalues);
    }

    // this.unLoadLaw(e, null, mat, cv, previous); //n���o funciona ainda
    this.unLoadLaw1(strains, null, mat, cv, previous); // funciona
    // this.unLoadLaw2(e, null, mat, cv, previous); // funciona
  }

  /**
   * The method computes the unload law.
   * @param eigenvalues strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception.
   */
  protected void unLoadLaw(IVector eigenvalues, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES);
    double cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
    double cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
    double cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
    double cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));

    double k0t = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    double k0c = -((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    double e11 = currentStrainEigenvalues.getElement(0, 0);
    double k01 = 0.0;
    if (e11 >= 0) {
      k01 = k0t;
      double pK01 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);

      // first iteration
      if (pK01 == 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0t);
        // cv.put(MLFOCMFixedSCEPTFilter.KAPPA_1, k0t);
      }

      // in case signal changes
      if (pK01 < 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0t);
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0t);
      }

      if (e11 > k0t) {
        if (e11 > ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, e11);
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)));
        }
      } else {
        if (e11 < ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)));
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0t);
        }
      }

    } else {
      k01 = k0c;
      double pK01 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);

      // first iteration
      if (pK01 == 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0c);
        // cv.put(MLFOCMFixedSCEPTFilter.KAPPA_1, k0c);
      }

      // in case signal changes
      if (pK01 > 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0c);
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0c);
      }

      if (Math.abs(e11) > Math.abs(k0c)) {
        if (Math.abs(e11) > Math.abs(((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, e11);
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)));
        }
      } else {
        if (Math.abs(e11) < Math.abs(((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1)));
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, k0c);
        }
      }

    }

    double e22 = currentStrainEigenvalues.getElement(1, 1);
    double k02 = 0.0;
    if (e22 >= 0) {
      k02 = k0t;
      double pK02 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);

      // first iteration
      if (pK02 == 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0t);
        // cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0t);
      }

      // in case signal changes
      if (pK02 < 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0t);
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0t);
      }

      if (e22 > k0t) {
        if (e22 > ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, e22);
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)));
        }
      } else {
        if (e22 < ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)));
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k02);
        }
      }

    } else {
      k02 = k0c;
      double pK02 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);

      // first iteration
      if (pK02 == 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0c);
        // cv.put(MLFOCMFixedSCEPTFilter.KAPPA_2, k0c);
      }

      // in case signal changes
      if (pK02 > 0.0) {
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0c);
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k0c);
      }

      if (Math.abs(e22) > Math.abs(k0c)) {
        if (Math.abs(e22) >= Math.abs(((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, e22);
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)));
        }
      } else {
        if (Math.abs(e22) < Math.abs(((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)))) {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2)));
        } else {
          cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, k02);
        }
      }

    }

    // **************************************
    //
    // Kunh-Tucker conditions
    //
    // **************************************

    // *********************Direction 1**********************
    if (e11 > 0) {
      double kappa0 = k01;
      double kcur1 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);
      double kprev1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);
      double kp1 = kcur1 - kprev1;
      double fcur1 = e11 - kcur1;
      double fprev1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1);
      double fp1 = fcur1 - fprev1;
      if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 >= 0.0 && kcur1 == kappa0) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (fcur1 == 0.0 && kp1 >= 0.0 && fp1 == 0.0 || fcur1 == 0.0 && kp1 >= 0.0 && fp1 > 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 < 0.0) {
        // Unloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 > 0.0 && kcur1 != kappa0) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else {
        // System.out.println("Tilt: fpkp1: " + fpkp1 + " fkp1: " + fkp1);
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, fcur1);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, cW1);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cDW1);

    } else if (e11 < 0) {
      double kappa0 = Math.abs(k01);
      double kcur1 = Math.abs((Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1));
      double kprev1 = Math.abs((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1));
      double kp1 = kcur1 - kprev1;
      double fcur1 = Math.abs(e11) - kcur1;
      double fprev1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1);
      double fp1 = fcur1 - fprev1;
      if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 >= 0.0 && kcur1 == kappa0) {
        // Elastic behavior
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (fcur1 == 0.0 && kp1 >= 0.0 && fp1 == 0.0 || fcur1 == 0.0 && kp1 >= 0.0 && fp1 > 0.0) {
        // Loading with damage
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      } else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 < 0.0) {
        // Unloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else if (fcur1 <= 0.0 && kp1 == 0.0 && fp1 > 0.0 && kcur1 != kappa0) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else {
        // System.out.println("Tilt: fpkp1: " + fpkp1 + " fkp1: " + fkp1);
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, fcur1);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, cW1);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cDW1);

    } else {
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, -k0t);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, cW1);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cDW1);
    }

    // *********************Direction 2**********************
    if (e22 >= 0) {
      double kappa0 = k02;
      double kcur2 = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);
      double kprev2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);
      double kp2 = kcur2 - kprev2;
      double fcur2 = e22 - kcur2;
      double fprev2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2);
      double fp2 = fcur2 - fprev2;
      if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 >= 0.0 && kcur2 == kappa0) {
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (fcur2 == 0.0 && kp2 >= 0.0 && fp2 == 0.0 || fcur2 == 0.0 && kp2 >= 0.0 && fp2 > 0.0) {
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 < 0.0) {
        // Unloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 > 0.0 && kcur2 != kappa0) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else {
        // System.out.println("Tilt: fpkp2: "+fpkp2+" fkp2: "+fkp2);
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, fcur2);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, cW2);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cDW2);

    } else if (e22 < 0) {
      double kappa0 = Math.abs(k02);
      double kcur2 = Math.abs((Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2));
      double kprev2 = Math.abs((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2));
      double kp2 = kcur2 - kprev2;
      double fcur2 = Math.abs(e22) - kcur2;
      double fprev2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2);
      double fp2 = fcur2 - fprev2;
      if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 >= 0.0 && kcur2 == kappa0) {
        // Elastic behavior
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (fcur2 == 0.0 && kp2 >= 0.0 && fp2 == 0.0 || fcur2 == 0.0 && kp2 >= 0.0 && fp2 > 0.0) {
        // Loading with damage
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      } else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 < 0.0) {
        // Unloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else if (fcur2 <= 0.0 && kp2 == 0.0 && fp2 > 0.0 && kcur2 != kappa0) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else {
        // System.out.println("Tilt: fpkp2: "+fpkp2+" fkp2: "+fkp2);
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, fcur2);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, cW2);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cDW2);

    } else {
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, -k0t);
      cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, cW2);
      cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cDW2);
    }

    // cv.put(MLFOCMFixedSCEPTFilter.W_1, cW1);
    // cv.put(MLFOCMFixedSCEPTFilter.DW_1, cDW1);
    // cv.put(MLFOCMFixedSCEPTFilter.W_2, cW2);
    // cv.put(MLFOCMFixedSCEPTFilter.DW_2, cDW2);

  }

  /**
   * The method computes the unload law.
   * @param ev strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception.
   */
  protected void unLoadLaw1(IVector ev, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor currentStrainEigenvalues = (Tensor) cv.get(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES);

    // Getting the KAPPA values;
    double et = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.F_T)
        / ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double ec = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C);

    if (isFirst1) {
      if (currentStrainEigenvalues.getElement(0, 0) >= 0.0) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, et);
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, et);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ec);
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, ec);
      }
      isFirst1 = false;
    }
    if (isFirst2) {
      if (currentStrainEigenvalues.getElement(1, 1) >= 0.0) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, et);
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, et);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ec);
        previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, ec);
      }
      isFirst2 = false;
    }

    // Computing the history variable in direction 1.
    double preMaxStrain = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);
    double curEqvS = currentStrainEigenvalues.getElement(0, 0);
    if (curEqvS >= 0.0) {
      if (preMaxStrain <= curEqvS) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, preMaxStrain);
      }

    } else {
      if (Math.abs(preMaxStrain) <= Math.abs(curEqvS)) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, curEqvS);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, preMaxStrain);
      }
    }

    // Computing the history variable in direction 2.
    preMaxStrain = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);
    curEqvS = currentStrainEigenvalues.getElement(1, 1);
    if (curEqvS >= 0.0) {
      if (preMaxStrain <= curEqvS) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, preMaxStrain);
      }

    } else {
      if (Math.abs(preMaxStrain) <= Math.abs(curEqvS)) {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, curEqvS);
      } else {
        cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, preMaxStrain);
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
      double k1cur = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);
      double k1prev = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1);
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1));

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
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, f1);
    } else {
      // Computing conditions in direction 2;
      double k01 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k1cur = Math.abs((Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1));
      double k1prev = Math.abs((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1));
      double f1 = ev1Cur - k1cur;
      double k1p = k1cur - k1prev;
      double f1p = f1 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1));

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
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else if (f1 <= 0.0 && k1p == 0.0 && f1p > 0.0 && k1cur != k01) {
        // Reloading
        cW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
        cDW1 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1);
      } else {
        // System.out.println("Tilt");
        cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
        cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, f1);
    }

    aux = currentStrainEigenvalues.getElement(1, 1);
    if (aux > 0.0) {
      // Computing conditions in direction 1;
      double k02 = ((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_T);
      double k2cur = (Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);
      double k2prev = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2);
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2));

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
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, f2);
    } else {
      // Computing conditions in direction 2;
      double k02 = Math.abs(((FractureMechanicsBasedMaterials) mat).getMaterialValues(FractureMechanicsBasedMaterials.E_C));
      double k2cur = Math.abs((Double) cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2));
      double k2prev = Math.abs((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2));
      double f2 = ev2Cur - k2cur;
      double k2p = k2cur - k2prev;
      double f2p = f2 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2));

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
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else if (f2 <= 0.0 && k2p == 0.0 && f2p > 0.0 && k2cur != k02) {
        // Reloading
        cW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
        cDW2 = (Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2);
      } else {
        // System.out.println("Tilt");
        cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
        cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
      }
      cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, f2);
    }

    cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, cW1);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cDW1);
    cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, cW2);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cDW2);

  }

  /**
   * The method computes the unload law.
   * @param eigenvalues strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception.
   */
  protected void unLoadLaw2(IVector eigenvalues, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor previouStrainEigenvalues = (Tensor) previous.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);
    Tensor currentStrainEigenvalues = (Tensor) cv.get(SmearedCrackingConstitutiveModel.STRAIN_EIGENVALUES);
    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);

    double cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
    double cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
    double cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
    double cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));

    // Test the first eigenvalue.
    if (Math.abs(currentStrainEigenvalues.getElement(0, 0)) - Math.abs(previouStrainEigenvalues.getElement(0, 0)) < SmearedCrackingConstitutiveModel.ZERO) {
      cW1 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(0, 0));
      cDW1 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(0, 0));
    } else {
      double dam = cW1;
      double eCur = e0 * (1.0 - cW1);
      double ePre = e0 * (1.0 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1)));
      if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
        cW1 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1));
      }
      if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
        cW1 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1));
        cDW1 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_1));
      }
    }

    // Test the second eigenvalue.
    if (Math.abs(currentStrainEigenvalues.getElement(1, 1)) - Math.abs(previouStrainEigenvalues.getElement(1, 1)) < SmearedCrackingConstitutiveModel.ZERO) {
      cW2 = ((FractureMechanicsBasedMaterials) mat).getDamage(currentStrainEigenvalues.getElement(1, 1));
      cDW2 = ((FractureMechanicsBasedMaterials) mat).getInelasticModulus(currentStrainEigenvalues.getElement(1, 1));
    } else {
      double dam = cW2;
      double eCur = e0 * (1.0 - cW2);
      double ePre = e0 * (1.0 - ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2)));
      if (Math.abs(eCur - ePre) <= SmearedCrackingConstitutiveModel.ZERO) {
        cW2 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2));
      }
      if ((eCur - ePre) > SmearedCrackingConstitutiveModel.ZERO && dam > SmearedCrackingConstitutiveModel.ZERO) {
        cW2 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2));
        cDW2 = ((Double) previous.get(MlfoCmReissnerMindlinPlateFilter.W_2));
      }
    }

    cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, cW1);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cDW1);
    cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, cW2);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cDW2);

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
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    cv.put(MlfoCmReissnerMindlinPlateFilter.W_1, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_1, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.W_2, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.DW_2, 0.0);

    cv.put(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES, new Tensor(2));
    IMatrix identity = new IMatrix(5, 5);
    identity.setIdentity();
    cv.put(MlfoCmRotationalScPlaneStressFilter.TRANSFORMATION_MATRIX, identity);
    cv.put(OnePointConstModel.STRAINS, new IVector(cpm.getNumberOfInternalVariables()));

    cv.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, false);

    cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, 0.0);
    cv.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, 0.0);
    
    cv.put(MlfoCmReissnerMindlinPlateFilter.STRAINS, new IVector(cpm.getNumberOfInternalVariables()));
    cv.put(MlfoCmReissnerMindlinPlateFilter.COORDS, new IPoint3d());
         
    previous.put(MlfoCmReissnerMindlinPlateFilter.W_1, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.DW_1, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.W_2, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.DW_2, 0.0);

    previous.put(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES, new Tensor(2));
    previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, identity);
    previous.put(OnePointConstModel.STRAINS, new IVector(cpm.getNumberOfInternalVariables()));

    previous.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, false);

    previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, 0.0);
    previous.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, 0.0);
    
    previous.put(MlfoCmReissnerMindlinPlateFilter.STRAINS, new IVector(cpm.getNumberOfInternalVariables()));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MlfoCmReissnerMindlinPlateFilter.W_1, cv.get(MlfoCmReissnerMindlinPlateFilter.W_1));
    previous.put(MlfoCmReissnerMindlinPlateFilter.DW_1, cv.get(MlfoCmReissnerMindlinPlateFilter.DW_1));
    previous.put(MlfoCmReissnerMindlinPlateFilter.W_2, cv.get(MlfoCmReissnerMindlinPlateFilter.W_2));
    previous.put(MlfoCmReissnerMindlinPlateFilter.DW_2, cv.get(MlfoCmReissnerMindlinPlateFilter.DW_2));
    previous.put(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES, cv.get(MlfoCmReissnerMindlinPlateFilter.STRAIN_EIGENVALUES));
    previous.put(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX, cv.get(MlfoCmReissnerMindlinPlateFilter.TRANSFORMATION_MATRIX));
    previous.put(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE, cv.get(MlfoCmReissnerMindlinPlateFilter.IS_DAMAGE));
    previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_1, cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_1));
    previous.put(MlfoCmReissnerMindlinPlateFilter.KAPPA_2, cv.get(MlfoCmReissnerMindlinPlateFilter.KAPPA_2));
    previous.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1, cv.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_1));
    previous.put(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2, cv.get(MlfoCmReissnerMindlinPlateFilter.LOADING_FUNCTION_2));
    previous.put(MlfoCmReissnerMindlinPlateFilter.STRAINS, cv.get(MlfoCmReissnerMindlinPlateFilter.STRAINS));
  }

}