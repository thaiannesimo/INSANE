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
import br.ufmg.dees.insane.materialmedia.material.ThermoForceMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a constitutive model with multiples loading functions.
 * 
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MLFOCMThemodynamicalForceDamageModelFilter extends MLFConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The strain eigenvalues matrix. */
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** The stress eigenvalues matrix. */
  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String THERMODYNAMIC_FORCES = "THERMODYNAMIC_FORCES";

  public static final String W_1 = "W1";

  public static final String W_2 = "W2";

  public static final String W_3 = "W3";

  public static final String DW_1 = "DW1";

  public static final String DW_2 = "DW2";

  public static final String DW_3 = "DW3";

  public static final String INTEGRITY = "INTEGRITY";

  public static final String KAPPA_1 = "KAPPA_1";

  public static final String KAPPA_2 = "KAPPA_2";

  public static final String KAPPA_3 = "KAPPA_3";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_1 = "LOADING_FUNCTION_1";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_2 = "LOADING_FUNCTION_2";

  /** The loading function 3. */
  public static final String LOADING_FUNCTION_3 = "LOADING_FUNCTION_3";

  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

  /** Constructs this Constitutive Model. */
  public MLFOCMThemodynamicalForceDamageModelFilter() {

  }

  /** {@inheritDoc} */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));

    double w1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
    double w2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
    double w3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);

    Tensor fi = new Tensor(2);
    fi.setValue(1, 1, Math.sqrt(1.0 - w1));
    fi.setValue(2, 2, Math.sqrt(1.0 - w2));
    fi.setValue(3, 3, Math.sqrt(1.0 - w3));

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = lambda * fi.getValue(i, j) * fi.getValue(k, l)
                + g0 * (fi.getValue(i, k) * fi.getValue(j, l) + fi.getValue(i, l) * fi.getValue(j, k));
            secantTensor.setValue(i, j, k, l, value);
          }
        }
      }
    }

    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strain = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_EIGENVALUES);
    Tensor m = new Tensor(3);
    Tensor der = new Tensor(6);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    double lambda = e0 / ((1.0 + v) * (1.0 - 2.0 * v));

    double w1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
    double w2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
    double w3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);

    Tensor fi = new Tensor(2);
    fi.setValue(1, 1, Math.sqrt(1.0 - w1));
    fi.setValue(2, 2, Math.sqrt(1.0 - w2));
    fi.setValue(3, 3, Math.sqrt(1.0 - w3));

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            for (int p = 1; p <= 3; p++) {
              for (int q = 1; q <= 3; q++) {
                double value = lambda
                    * ((delta.getValue(i, p) * delta.getValue(j, q) + delta.getValue(i, q) * delta.getValue(j, p))
                        * fi.getValue(k, l)
                        + fi.getValue(i, j) * (delta.getValue(k, p) * delta.getValue(l, q)
                            + delta.getValue(k, q) * delta.getValue(l, p)))
                    + g0 * ((delta.getValue(i, p) * delta.getValue(k, q) + delta.getValue(i, q) * delta.getValue(k, p))
                        * fi.getValue(j, l)
                        + fi.getValue(i, k) * (delta.getValue(j, p) * delta.getValue(l, q)
                            + delta.getValue(j, q) * delta.getValue(l, p))
                        + (delta.getValue(i, p) * delta.getValue(l, q) + delta.getValue(i, q) * delta.getValue(l, p))
                            * fi.getValue(j, k)
                        + fi.getValue(i, l) * (delta.getValue(j, p) * delta.getValue(k, q)
                            + delta.getValue(j, q) * delta.getValue(k, p)));
                der.setValue(i, j, k, l, p, q, value);
              }
            }
          }
        }
      }
    }

    Tensor mOperator = new Tensor(3);
    mOperator.setValue(1, 1, 1, 1.0);
    mOperator.setValue(2, 2, 2, 1.0);
    mOperator.setValue(3, 3, 3, 1.0);

    Tensor aux = der.ijklpqDOTmpq(mOperator);
    m = aux.mijklDOTkl(strain);

    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor stress = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRESS_EIGENVALUES);
    Tensor n = new Tensor(3);
    n.setValue(1, 1, 1, 0.5 * stress.getValue(1, 1));
    n.setValue(2, 2, 2, 0.5 * stress.getValue(2, 2));
    n.setValue(3, 3, 3, 0.5 * stress.getValue(3, 3));
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dw1dk1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_1);
    double dw2dk2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_2);
    double dw3dk3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_3);
    double w1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
    double w2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
    double w3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);
    Tensor fi = new Tensor(2);
    fi.setValue(1, 1, Math.sqrt(1.0 - w1));
    fi.setValue(2, 2, Math.sqrt(1.0 - w2));
    fi.setValue(3, 3, Math.sqrt(1.0 - w3));
    h.setElement(0, 0, dw1dk1 * 0.5 * (1.0 / fi.getValue(1, 1)));
    h.setElement(1, 1, dw2dk2 * 0.5 * (1.0 / fi.getValue(2, 2)));
    h.setElement(2, 2, dw3dk3 * 0.5 * (1.0 / fi.getValue(3, 3)));
    return h;
  }

  /** {@inheritDoc} */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(e));

    IMatrix aux = am.getActiveInternalVariablesTensor(e);
    // aux.trim(2, 2); //valido para ept.
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix values = ievd.getD();

    Tensor strainEigenvalues = new Tensor(2);
    strainEigenvalues.setTensor(values);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(ievd.getV());
    eigenvectors.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.TRANSFORMATION_MATRIX, transMatrix);

    this.unLoadLaw(e, am, mat, cv, previous);

    Tensor stressEigenvalues = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.STRESS_EIGENVALUES, stressEigenvalues);

  }

  /**
   * The method computes the unload law.
   * 
   * @param ev strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exc.
   */
  protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strainEigenvalues = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.STRAIN_EIGENVALUES);
    double e1 = strainEigenvalues.getValue(1, 1);
    double e2 = strainEigenvalues.getValue(2, 2);
    double e3 = strainEigenvalues.getValue(3, 3);

    double d1 = ((ThermoForceMaterial) mat).getDamage(e1);
    double d2 = ((ThermoForceMaterial) mat).getDamage(e2);
    double d3 = ((ThermoForceMaterial) mat).getDamage(e3);
    double dT1 = ((ThermoForceMaterial) mat).getInelasticModulus(e1);
    double dT2 = ((ThermoForceMaterial) mat).getInelasticModulus(e2);
    double dT3 = ((ThermoForceMaterial) mat).getInelasticModulus(e3);

    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_1, d1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_2, d2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_3, d3);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_1, dT1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_2, dT2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_3, dT3);

    Tensor y = this.getModifiedThermoForces(am, mat, cv);
    double kCur1 = y.getValue(1, 1);
    double kCur2 = y.getValue(2, 2);
    double kCur3 = y.getValue(3, 3);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES, y);

    Tensor yPrev = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES);
    double kPrev1 = yPrev.getValue(1, 1);
    double kPrev2 = yPrev.getValue(2, 2);
    double kPrev3 = yPrev.getValue(3, 3);

    double k = ((ThermoForceMaterial) mat).getDamageLaw().getKappa0();
    double k0 = 0.5 * mat.getMaterialValues(Material.ELASTICITY) * k * k;

    if (kCur1 < k0) {
      kCur1 = k0;
    }
    if (kCur2 < k0) {
      kCur2 = k0;
    }
    if (kCur3 < k0) {
      kCur3 = k0;
    }

    double kappa1 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1);
    double kappa2 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2);
    double kappa3 = (Double) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3);

    if (kCur1 < kappa1) {
      kCur1 = kappa1;
    }
    if (kCur2 < kappa2) {
      kCur2 = kappa2;
    }
    if (kCur3 < kappa3) {
      kCur3 = kappa3;
    }

    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1, kappa1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2, kappa2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3, kappa3);

    // Direction 1
    double f1 = y.getValue(1, 1) - kCur1;
    if (Math.abs(f1) < 0.00000001) {
      f1 = 0.0;
    }
    double f1p = f1 - (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1);
    double k1p = kCur1 - kPrev1;
    if (Math.abs(k1p) < 0.00000001) {
      k1p = 0.0;
    }
    if (f1 <= 0.000000001 && k1p == 0.0 && f1p >= 0.0 && kCur1 == k0) {
      // Elastic behavior
      d1 = ((ThermoForceMaterial) mat).getDamage(e1);
      dT1 = ((ThermoForceMaterial) mat).getInelasticModulus(e1);
    } else if (f1 == 0.0 && k1p >= 0.0 && f1p == 0.0 || f1 == 0.0 && k1p >= 0.0 && f1p > 0.0) {
      // Loading with damage
      d1 = ((ThermoForceMaterial) mat).getDamage(e1);
      dT1 = ((ThermoForceMaterial) mat).getInelasticModulus(e1);
    } else if (f1 <= 0.0 && k1p == 0.0 && f1p < 0.0) {
      // Unloading
      d1 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
      dT1 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
    } else if (f1 <= 0.000000001 && k1p == 0.0 && f1p > 0.0 && kCur1 != k0) {
      // Reloading
      d1 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
      dT1 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1);
    } else {
      d1 = ((ThermoForceMaterial) mat).getDamage(e1);
      dT1 = ((ThermoForceMaterial) mat).getInelasticModulus(e1);
    }

    // Direction2
    double f2 = y.getValue(2, 2) - kCur2;
    if (Math.abs(f2) < 0.00000001) {
      f2 = 0.0;
    }
    double f2p = f2 - (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2);
    double k2p = kCur2 - kPrev2;
    if (Math.abs(k2p) < 0.00000001) {
      k2p = 0.0;
    }
    if (f2 <= 0.000000001 && k2p == 0.0 && f2p >= 0.0 && kCur2 == k0) {
      // Elastic behavior
      d2 = ((ThermoForceMaterial) mat).getDamage(e2);
      dT2 = ((ThermoForceMaterial) mat).getInelasticModulus(e2);
    } else if (f2 == 0.0 && k2p >= 0.0 && f2p == 0.0 || f2 == 0.0 && k2p >= 0.0 && f2p > 0.0) {
      // Loading with damage
      d2 = ((ThermoForceMaterial) mat).getDamage(e2);
      dT2 = ((ThermoForceMaterial) mat).getInelasticModulus(e2);
    } else if (f2 <= 0.0 && k2p == 0.0 && f2p < 0.0) {
      // Unloading
      d2 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
      dT2 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
    } else if (f2 <= 0.000000001 && k2p == 0.0 && f2p > 0.0 && kCur2 != k0) {
      // Reloading
      d2 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
      dT2 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2);
    } else {
      d2 = ((ThermoForceMaterial) mat).getDamage(e2);
      dT2 = ((ThermoForceMaterial) mat).getInelasticModulus(e2);
    }

    // Direction3
    double f3 = y.getValue(3, 3) - kCur3;
    if (Math.abs(f3) < 0.00000001) {
      f3 = 0.0;
    }
    double f3p = f3 - (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3);
    double k3p = kCur3 - kPrev3;
    if (Math.abs(k3p) < 0.00000001) {
      k3p = 0.0;
    }
    if (f3 <= 0.000000001 && k3p == 0.0 && f3p >= 0.0 && kCur3 == k0) {
      // Elastic behavior
      d3 = ((ThermoForceMaterial) mat).getDamage(e3);
      dT3 = ((ThermoForceMaterial) mat).getInelasticModulus(e3);
    } else if (f3 == 0.0 && k3p >= 0.0 && f3p == 0.0 || f3 == 0.0 && k3p >= 0.0 && f3p > 0.0) {
      // Loading with damage
      d3 = ((ThermoForceMaterial) mat).getDamage(e3);
      dT3 = ((ThermoForceMaterial) mat).getInelasticModulus(e3);
    } else if (f3 <= 0.0 && k3p == 0.0 && f3p < 0.0) {
      // Unloading
      d3 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);
      dT3 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);
    } else if (f3 <= 0.000000001 && k3p == 0.0 && f3p > 0.0 && kCur3 != k0) {
      // Reloading
      d3 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);
      dT3 = (Double) previous.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3);
    } else {
      d3 = ((ThermoForceMaterial) mat).getDamage(e3);
      dT3 = ((ThermoForceMaterial) mat).getInelasticModulus(e3);
    }

    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1, f1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2, f2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3, f3);

    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_1, d1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_2, d2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_3, d3);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_1, dT1);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_2, dT2);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_3, dT3);
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  public Tensor getModifiedThermoForces(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor mY = new Tensor(2);
    Tensor strainEigenvalues = (Tensor) cv.get(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES);
    Tensor stressEigenvalues = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double def = strainEigenvalues.getValue(i, j);
        double sig = stressEigenvalues.getValue(i, j);
        if (def > 0) {
          double value = 0.5 * def * sig;
          mY.setValue(i, j, value);
        }
      }
    }
    return mY;
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 14;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 14;
  }

  /** {@inheritDoc} */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    Tensor t = new Tensor(2);
    double k0 = ((ThermoForceMaterial) mat).getDamageLaw().getKappa0();

    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES, t);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_1, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_2, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.W_3, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_1, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_2, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_3, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1, k0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2, k0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3, k0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3, 0.0);
    cv.put(MLFOCMThemodynamicalForceDamageModelFilter.TRANSFORMATION_MATRIX,
        am.getStrainTransformationMatrix(new IMatrix(3, 3)));

    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES, t);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_1, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_2, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_3, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_1, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_2, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_3, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1, k0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2, k0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3, k0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3, 0.0);
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.TRANSFORMATION_MATRIX,
        am.getStrainTransformationMatrix(new IMatrix(3, 3)));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_1));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_2));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.KAPPA_3));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_1,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_1));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_2,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_2));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.W_3,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.W_3));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_1,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_1));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_2,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_2));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.DW_3,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.DW_3));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_1));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_2));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.LOADING_FUNCTION_3));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.THERMODYNAMIC_FORCES));
    previous.put(MLFOCMThemodynamicalForceDamageModelFilter.TRANSFORMATION_MATRIX,
        cv.get(MLFOCMThemodynamicalForceDamageModelFilter.TRANSFORMATION_MATRIX));
  }

}
