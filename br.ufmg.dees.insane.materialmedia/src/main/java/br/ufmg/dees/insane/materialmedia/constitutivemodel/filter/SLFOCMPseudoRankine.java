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
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a Pseudo-Rankine constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 21/07/2010
 */
public class SLFOCMPseudoRankine extends MLFConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String INTEGRITY_TENSOR = "INTEGRITY_TENSOR";

  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  public static final String STRESS_EIGENVALUES = "STRESS_EIGENVALUES";

  public static final String EFF_STRAIN_EIGENVALUES = "EFF_STRAIN_EIGENVALUES";

  public static final String EFF_STRESS_EIGENVALUES = "EFF_STRESS_EIGENVALUES";

  public static final String TRANSFORMATION_MATRIX = "TRANSFORMATION_MATRIX";

  public static final String THERMODYNAMIC_FORCES = "THERMODYNAMIC_FORCES";

  public static final String HARDENING_SOFTENING_VAR = "HARDENING_SOFTENING_VAR";

  public static final String HARDENING_SOFTENING_MOD = "HARDENING_SOFTENING_MOD";

  public static final String HISTORICAL_VAR = "HISTORICAL_VAR";

  public static final String SURFACE_FUNCTION = "SURFACE_FUNCTION";

  /** Constructs this Constitutive Model. */
  public SLFOCMPseudoRankine() {

  }

  /** {@inheritDoc} */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor i = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    double fi1 = i.getElement(0, 0);
    double fi2 = i.getElement(1, 1);
    double fi3 = i.getElement(2, 2);
    double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
    double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
    double lambda = (v * e0) / ((1.0 + v) * (1.0 - 2.0 * v));
    double g0 = (e0) / (2.0 * (1.0 + v));

    Tensor secantTensor = new Tensor(4);
    double e1111 = fi1 * fi1 * (lambda + 2.0 * g0);
    double e1122 = fi1 * fi2 * lambda;
    double e1133 = fi1 * fi3 * lambda;
    double e2211 = e1122;
    double e2222 = fi2 * fi2 * (lambda + 2.0 * g0);
    double e2233 = fi2 * fi3 * lambda;
    double e3311 = e1133;
    double e3322 = e2233;
    double e3333 = fi3 * fi3 * (lambda + 2.0 * g0);
    double e1212 = fi1 * fi2 * g0;
    double e2323 = fi1 * fi2 * g0;
    double e1313 = fi1 * fi2 * g0;

    double betha = mat.getMaterialValues(FractureMechanicsBasedMaterials.BTH);
    if (e1212 < g0 * betha) {
      e1212 = g0 * betha;
    }
    if (e2323 < g0 * betha) {
      e2323 = g0 * betha;
    }
    if (e1313 < g0 * betha) {
      e1313 = g0 * betha;
    }

    secantTensor.setValue(1, 1, 1, 1, e1111);
    secantTensor.setValue(1, 1, 2, 2, e1122);
    secantTensor.setValue(1, 1, 3, 3, e1133);
    secantTensor.setValue(2, 2, 1, 1, e2211);
    secantTensor.setValue(2, 2, 2, 2, e2222);
    secantTensor.setValue(2, 2, 3, 3, e2233);
    secantTensor.setValue(3, 3, 1, 1, e3311);
    secantTensor.setValue(3, 3, 2, 2, e3322);
    secantTensor.setValue(3, 3, 3, 3, e3333);
    secantTensor.setValue(1, 2, 1, 2, e1212);
    secantTensor.setValue(2, 3, 2, 3, e2323);
    secantTensor.setValue(1, 3, 1, 3, e1313);

    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = this.getStiffnessInelasticGrad(am, mat, cv);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getStiffnessInelasticGrad(am, mat, cv);
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getStiffnessInelasticGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    // gradiente inelastico n, m em tensao.
    double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
    double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
    double lambda = (v * e0) / ((1.0 + v) * (1.0 - 2.0 * v));
    double g0 = (e0) / (2.0 * (1.0 + v));

    Tensor fi = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);

    Tensor w = new Tensor(2);
    w.setValue(1, 1, Math.sqrt(fi.getValue(1, 1)));
    w.setValue(2, 2, Math.sqrt(fi.getValue(2, 2)));
    w.setValue(3, 3, Math.sqrt(fi.getValue(3, 3)));

    Tensor dEdL = new Tensor(6);

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            for (int r = 1; r <= 3; r++) {
              for (int s = 1; s <= 3; s++) {
                double value = (0.25 * lambda)
                    * ((w.getValue(i, r) * w.getValue(j, s) + w.getValue(i, s) * w.getValue(j, r)) * fi.getValue(k, l)
                        + fi.getValue(i, j)
                            * (w.getValue(k, r) * w.getValue(l, s) + w.getValue(k, s) * w.getValue(l, r)))
                    + (0.25 * g0) * ((w.getValue(i, r) * w.getValue(k, s) + w.getValue(i, s) * w.getValue(k, r))
                        * fi.getValue(j, l)
                        + fi.getValue(i, k)
                            * (w.getValue(j, r) * w.getValue(l, s) + w.getValue(j, s) * w.getValue(l, r))
                        + (w.getValue(i, r) * w.getValue(l, s) + w.getValue(i, s) * w.getValue(l, r))
                            * fi.getValue(j, r)
                        + fi.getValue(i, l)
                            * (w.getValue(j, r) * w.getValue(k, s) + w.getValue(j, s) * w.getValue(k, r)));
                dEdL.setValue(r, s, i, j, k, l, value);
              }
            }
          }
        }
      }
    }

    Tensor fGrad = this.getFGrad(am, mat, cv);
    Tensor aux = fGrad.nmDOTnmijkl(dEdL);

    Tensor str = (Tensor) cv.get(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES);
    Tensor m = aux.ijklDOTkl(str);

    return m;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getFGrad(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor y = (Tensor) cv.get(SLFOCMPseudoRankine.THERMODYNAMIC_FORCES);
    double y1 = y.getElement(0, 0);
    double y2 = y.getElement(1, 1);
    double y3 = y.getElement(2, 2);
    double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
    double denom = Math.pow(Math.pow(y1, b + 1.0) + Math.pow(y2, b + 1.0) + Math.pow(y3, b + 1.0), b / (b + 1.0));

    Tensor fGrad = new Tensor(2);
    if (denom != 0) {
      fGrad.setElement(0, 0, Math.pow(y1, b) / denom);
      fGrad.setElement(1, 1, Math.pow(y2, b) / denom);
      fGrad.setElement(2, 2, Math.pow(y3, b) / denom);
    }

    return fGrad;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    return (Tensor) cv.get(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD);
  }

  /** {@inheritDoc} */
  public Tensor computeHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = this.getFGrad(am, mat, cv);
    Tensor m = this.getFGrad(am, mat, cv);
    Tensor dYdL = this.getDYDL(am, mat, cv);
    Tensor aux = dYdL.ijklDOTkl(m);
    double f = (n.ijDOTij(aux)).getElement(0, 0);

    double dr = getDerivedHistoryFactor(am, mat, cv);

    Tensor h = new Tensor(0);
    double dwdk = dr - f;

    // System.out.print("f1: "+f);
    // System.out.print(" dr: "+dr);
    // System.out.println(" dwdk: "+ 1.0/dwdk);

    if (dwdk == 0.0) {
      h.setElement(0, 0, 0.0);
    } else {
      h.setElement(0, 0, 1.0 / dwdk);
      // System.out.println("" + h.getElement(0, 0));
    }

    return h;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDYDL(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor dydw = this.getDYDW(am, mat, cv);
    Tensor dwdl = this.getDWDL(am, mat, cv);
    Tensor dYdL = new Tensor(4);
    dYdL = dydw.ijnmDOTnmkl(dwdl);
    return dYdL;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDYDW(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor dYdW = new Tensor(4);

    Tensor fi = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    Tensor w = new Tensor(2);
    w.setValue(1, 1, Math.sqrt(fi.getValue(1, 1)));
    w.setValue(2, 2, Math.sqrt(fi.getValue(2, 2)));
    w.setValue(3, 3, Math.sqrt(fi.getValue(3, 3)));

    Tensor e = (Tensor) cv.get(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES);
    double ekk = e.getValue(1, 1) + e.getValue(2, 2) + e.getValue(3, 3);

    Tensor delta = new Tensor(2);
    delta.setValue(1, 1, 1.0);
    delta.setValue(2, 2, 1.0);
    delta.setValue(3, 3, 1.0);

    double e0 = mat.getMaterialValues(PseudoRankineDamage.ELASTICITY);
    double v = mat.getMaterialValues(PseudoRankineDamage.POISSON);
    double lambda = (v * e0) / ((1.0 + v) * (1.0 - 2.0 * v));
    double g0 = (e0) / (2.0 * (1.0 + v));

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int a = 1; a <= 3; a++) {
          for (int b = 1; b <= 3; b++) {
            double value = 0.0;
            for (int k = 1; k <= 3; k++) {
              value += (0.25 * lambda)
                  * (2.0 * (e.getValue(a, k) * w.getValue(k, b) + w.getValue(a, k) * e.getValue(k, b))
                      * e.getValue(i, j)
                      + ekk * ((delta.getValue(a, i) * w.getValue(b, k) + delta.getValue(b, i) * w.getValue(a, k))
                          * e.getValue(k, j)
                          + (delta.getValue(a, j) * w.getValue(b, k) + delta.getValue(b, j) * w.getValue(a, k))
                              * e.getValue(k, i)))
                  + (0.5 * g0) * ((delta.getValue(a, i) * w.getValue(b, k) + delta.getValue(b, i) * w.getValue(a, k))
                      * (e.getValue(k, j) * e.getValue(k, j))
                      + e.getValue(i, k) * (w.getValue(k, a) * e.getValue(b, j) + w.getValue(k, b) * e.getValue(a, j))
                      + (delta.getValue(a, j) * w.getValue(b, k) + delta.getValue(b, j) * w.getValue(a, k))
                          * (e.getValue(k, i) * e.getValue(k, i))
                      + e.getValue(j, k) * (w.getValue(k, a) * e.getValue(b, i) + w.getValue(k, b) * e.getValue(a, i)));
            }
            dYdW.setValue(i, j, a, b, value);
          }
        }
      }
    }

    return dYdW;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getDWDL(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor dWdL = new Tensor(4);

    Tensor fi = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    Tensor w = new Tensor(2);
    w.setValue(1, 1, Math.sqrt(fi.getValue(1, 1)));
    w.setValue(2, 2, Math.sqrt(fi.getValue(2, 2)));
    w.setValue(3, 3, Math.sqrt(fi.getValue(3, 3)));

    Tensor ev = new Tensor(2);
    ev.setValue(1, 1, 1.0);
    ev.setValue(2, 2, 1.0);
    ev.setValue(3, 3, 1.0);

    for (int a = 1; a <= 3; a++) {
      for (int b = 1; b <= 3; b++) {
        for (int r = 1; r <= 3; r++) {
          for (int s = 1; s <= 3; s++) {
            double value = 0.0;
            for (int i = 1; i <= 3; i++) {
              for (int j = 1; j <= 3; j++) {
                value += (-1.0 / 8.0) * ((1.0 / (w.getValue(i, i) + w.getValue(j, j)))
                    * (ev.getValue(i, a) * ev.getValue(j, b) + ev.getValue(j, a) * ev.getValue(i, b))
                    * (ev.getValue(i, r) * ev.getValue(j, s) + ev.getValue(j, r) * ev.getValue(i, s)));
              }
            }
            dWdL.setValue(a, b, r, s, value);
          }
        }
      }
    }

    return dWdL;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getIntegrityTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor i = new Tensor(2);
    Tensor strains = (Tensor) cv.get(SLFOCMPseudoRankine.STRAIN_EIGENVALUES);
    double fi1 = 1.0 - ((Damageable) mat).getDamage(strains.getElement(0, 0));
    double fi2 = 1.0 - ((Damageable) mat).getDamage(strains.getElement(1, 1));
    double fi3 = 1.0 - ((Damageable) mat).getDamage(strains.getElement(2, 2));
    i.setElement(0, 0, fi1);
    i.setElement(1, 1, fi2);
    i.setElement(2, 2, fi3);
    return i;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getEffectiveStrains(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor integrity = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    double fi1 = integrity.getElement(0, 0);
    double fi2 = integrity.getElement(1, 1);
    double fi3 = integrity.getElement(2, 2);

    Tensor alpha = new Tensor(4);
    alpha.setValue(1, 1, 1, 1, fi1);
    alpha.setValue(2, 2, 2, 2, fi2);
    alpha.setValue(3, 3, 3, 3, fi3);
    alpha.setValue(1, 2, 1, 2, Math.sqrt(fi1 * fi2));
    alpha.setValue(2, 3, 2, 3, Math.sqrt(fi2 * fi3));
    alpha.setValue(1, 3, 1, 3, Math.sqrt(fi1 * fi3));

    Tensor strain = (Tensor) cv.get(SLFOCMPseudoRankine.STRAIN_EIGENVALUES);
    Tensor effStrain = alpha.ijklDOTkl(strain);

    return effStrain;
  }

  /** {@inheritDoc} */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    Tensor strainEigenvalues = new Tensor(2);
    IMatrix aux = strainTensor.getTensor();
    IEigenvalueDecomposition ev = new IEigenvalueDecomposition(aux);
    strainEigenvalues.setTensor(ev.getD());
    cv.put(SLFOCMPseudoRankine.STRAIN_EIGENVALUES, strainEigenvalues);

    Tensor integrity = this.getIntegrityTensor(am, mat, cv);

    Tensor effStrain = this.getEffectiveStrains(am, mat, cv);
    cv.put(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES, effStrain);

    IMatrix eigenvectors = new IMatrix(ev.getV());
    eigenvectors.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
    cv.put(SLFOCMPseudoRankine.TRANSFORMATION_MATRIX, transMatrix);

    Tensor stress = this.getSecantTensor(am, mat, cv).ijklDOTkl(strainEigenvalues);
    cv.put(SLFOCMPseudoRankine.STRESS_EIGENVALUES, stress);

    Tensor effStress = this.getElasticTensor(am, mat, cv).ijklDOTkl(effStrain);
    cv.put(SLFOCMPseudoRankine.EFF_STRESS_EIGENVALUES, effStress);

    Tensor ymod = this.getYMod(am, mat, cv);
    cv.put(SLFOCMPseudoRankine.THERMODYNAMIC_FORCES, ymod);

    double sf = this.getSurfaceFunction(am, mat, cv);
    cv.put(SLFOCMPseudoRankine.SURFACE_FUNCTION, sf);

    double fi1 = integrity.getElement(0, 0);
    double fi2 = integrity.getElement(1, 1);
    double fi3 = integrity.getElement(2, 2);
    double l = (1.0 / 3.0) * (Math.log((fi1) * (fi1)) + Math.log((fi2) * (fi2)) + Math.log((fi3) * (fi3)));
    cv.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_VAR, l);
    double r = this.getHistoryFactor(am, mat, cv);
    cv.put(SLFOCMPseudoRankine.HISTORICAL_VAR, r);

    this.unLoadLaw(e, am, mat, cv, previous);
  }

  /**
   * @param tensor tesnor
   * @return tensor
   */
  protected Tensor getPositiveTensor(Tensor tensor) {
    Tensor aux = new Tensor(2);
    for (int i = 0; i < aux.getTensor().getNumRow(); i++) {
      for (int j = 0; j < aux.getTensor().getNumCol(); j++) {
        double v = tensor.getElement(i, j);
        if (v > 0) {
          aux.setElement(i, j, v);
        }
      }
    }
    return aux;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return tensor
   */
  protected Tensor getYMod(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor r = new Tensor(2);
    Tensor stress = this.getPositiveTensor((Tensor) cv.get(SLFOCMPseudoRankine.EFF_STRESS_EIGENVALUES));
    Tensor strains = this.getPositiveTensor((Tensor) cv.get(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES));
    r.setValue(1, 1, 0.5 * stress.getElement(0, 0) * strains.getElement(0, 0));
    r.setValue(2, 2, 0.5 * stress.getElement(1, 1) * strains.getElement(1, 1));
    r.setValue(3, 3, 0.5 * stress.getElement(2, 2) * strains.getElement(2, 2));
    return r;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return surface.
   */
  protected double getSurfaceFunction(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor ymod = (Tensor) cv.get(SLFOCMPseudoRankine.THERMODYNAMIC_FORCES);
    double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
    double a = Math.pow(ymod.getValue(1, 1), b + 1.0) + Math.pow(ymod.getValue(2, 2), b + 1.0)
        + Math.pow(ymod.getValue(3, 3), b + 1.0);
    double f = Math.pow(a, 1.0 / (b + 1.0));
    return f;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return history factor
   */
  protected double getHistoryFactor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
    double lhs = (Double) cv.get(SLFOCMPseudoRankine.HARDENING_SOFTENING_VAR);
    double r0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
    double gf = mat.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double gft = r0 + gf;
    double k = 0;
    if (b == 0) {
      k = r0 / (3.0 * gft);
    } else if (b > 0) {
      k = r0 / gft;
    }
    double r = r0 * Math.exp(-3.0 * k * lhs);
    return r;
  }

  /**
   * @param am am
   * @param mat mat
   * @param cv cv
   * @return derived history factor
   */
  protected double getDerivedHistoryFactor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double b = mat.getMaterialValues(PseudoRankineDamage.SURFACE_SHAPE);
    double lhs = (Double) cv.get(SLFOCMPseudoRankine.HARDENING_SOFTENING_VAR);
    double r0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
    double gf = mat.getMaterialValues(FractureMechanicsBasedMaterials.GF).doubleValue();
    double gft = r0 + gf;
    double k = 0;
    if (b == 0) {
      k = r0 / (3.0 * gft);
    } else if (b > 0) {
      k = r0 / gft;
    }

    Tensor i = (Tensor) cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    double f1 = i.getElement(0, 0);
    double f2 = i.getElement(1, 1);
    double f3 = i.getElement(2, 2);
    Tensor strains = (Tensor) cv.get(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES);
    double df1 = ((Damageable) mat).getInelasticModulus(strains.getElement(0, 0));
    double df2 = ((Damageable) mat).getInelasticModulus(strains.getElement(1, 1));
    double df3 = ((Damageable) mat).getInelasticModulus(strains.getElement(2, 2));

    Tensor vol = new Tensor(2);
    vol.setElement(0, 0, -3.0 * k * r0 * (Math.exp(-3.0 * k * lhs)));
    vol.setElement(1, 1, -3.0 * k * r0 * (Math.exp(-3.0 * k * lhs)));
    vol.setElement(2, 2, -3.0 * k * r0 * (Math.exp(-3.0 * k * lhs)));
    Tensor dL = new Tensor(4);
    dL.setElement(0, 0, (2.0 / 3.0) * f1);
    dL.setElement(4, 4, (2.0 / 3.0) * f2);
    dL.setElement(8, 8, (2.0 / 3.0) * f3);
    Tensor damT = new Tensor(4);
    damT.setElement(0, 0, df1);
    damT.setElement(4, 4, df2);
    damT.setElement(8, 8, df3);
    Tensor m = this.getFGrad(am, mat, cv);
    // double dr = (vol.ijDOTij(m)).getElement(0, 0);
    double dr = (vol.ijDOTij((dL.ijklDOTkl((damT.ijklDOTkl(m)))))).getElement(0, 0);

    return dr;
  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double curSF = (Double) cv.get(SLFOCMPseudoRankine.SURFACE_FUNCTION);

    double k0 = mat.getMaterialValues(PseudoRankineDamage.R_0).doubleValue();
    double kcur = (Double) cv.get(SLFOCMPseudoRankine.HISTORICAL_VAR);
    double kprev = (Double) previous.get(SLFOCMPseudoRankine.KAPPA);

    if (kcur < k0) {
      kcur = k0;
    }
    cv.put(SLFOCMPseudoRankine.KAPPA, kcur);

    double f = curSF - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFOCMPseudoRankine.LOADING_FUNCTION));
    Tensor i = new Tensor(2);
    Tensor h = new Tensor(0);
    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      i.setElement(0, 0, 1.0);
      i.setElement(1, 1, 1.0);
      i.setElement(2, 2, 1.0);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      i = this.getIntegrityTensor(am, mat, cv);
      h = this.computeHardeningSofteningPotential(am, mat, cv);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      i = (Tensor) previous.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      i = (Tensor) previous.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR);
    } else {
      // System.out.println("Tilt");
      i = this.getIntegrityTensor(am, mat, cv);
      h = this.computeHardeningSofteningPotential(am, mat, cv);
    }
    cv.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD, h);
    cv.put(SLFOCMPseudoRankine.LOADING_FUNCTION, f);
    cv.put(SLFOCMPseudoRankine.INTEGRITY_TENSOR, i);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 9;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double ft = mat.getMaterialValues(FractureMechanicsBasedMaterials.F_T);
    double r0 = 0.5 * ft * ft / e0;
    mat.setMaterialValues(PseudoRankineDamage.R_0, r0);
    Tensor strp = new Tensor(2);
    Tensor integrity = new Tensor(2);
    integrity.setElement(0, 0, 1.0);
    integrity.setElement(1, 1, 1.0);
    integrity.setElement(2, 2, 1.0);
    previous.put(SLFOCMPseudoRankine.STRAIN_EIGENVALUES, strp);
    previous.put(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES, strp);
    previous.put(SLFOCMPseudoRankine.EFF_STRESS_EIGENVALUES, strp);
    previous.put(SLFOCMPseudoRankine.STRESS_EIGENVALUES, strp);
    previous.put(SLFOCMPseudoRankine.INTEGRITY_TENSOR, integrity);
    previous.put(SLFOCMPseudoRankine.THERMODYNAMIC_FORCES, strp);
    previous.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD, strp);
    previous.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_VAR, new Double(0.0));
    previous.put(SLFOCMPseudoRankine.HISTORICAL_VAR, new Double(0.0));
    previous.put(SLFOCMPseudoRankine.SURFACE_FUNCTION, new Double(0.0));

    previous.put(SLFOCMPseudoRankine.LOADING_FUNCTION, new Double(0.0));
    double k0 = r0;
    previous.put(SLFOCMPseudoRankine.KAPPA, k0);

    cv.put(SLFOCMPseudoRankine.STRAIN_EIGENVALUES, strp);
    cv.put(SLFOCMPseudoRankine.EFF_STRAIN_EIGENVALUES, strp);
    cv.put(SLFOCMPseudoRankine.EFF_STRESS_EIGENVALUES, strp);
    cv.put(SLFOCMPseudoRankine.STRESS_EIGENVALUES, strp);
    cv.put(SLFOCMPseudoRankine.INTEGRITY_TENSOR, integrity);
    cv.put(SLFOCMPseudoRankine.THERMODYNAMIC_FORCES, strp);
    cv.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD, strp);
    cv.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_VAR, new Double(0.0));
    cv.put(SLFOCMPseudoRankine.HISTORICAL_VAR, new Double(0.0));
    cv.put(SLFOCMPseudoRankine.SURFACE_FUNCTION, new Double(0.0));

    cv.put(SLFOCMPseudoRankine.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFOCMPseudoRankine.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFOCMPseudoRankine.LOADING_FUNCTION, cv.get(SLFOCMPseudoRankine.LOADING_FUNCTION));
    previous.put(SLFOCMPseudoRankine.KAPPA, cv.get(SLFOCMPseudoRankine.KAPPA));
    previous.put(SLFOCMPseudoRankine.INTEGRITY_TENSOR, cv.get(SLFOCMPseudoRankine.INTEGRITY_TENSOR));
    previous.put(SLFOCMPseudoRankine.HISTORICAL_VAR, cv.get(SLFOCMPseudoRankine.HISTORICAL_VAR));
    previous.put(SLFOCMPseudoRankine.SURFACE_FUNCTION, cv.get(SLFOCMPseudoRankine.SURFACE_FUNCTION));
    previous.put(SLFOCMPseudoRankine.TRANSFORMATION_MATRIX, cv.get(SLFOCMPseudoRankine.TRANSFORMATION_MATRIX));
    previous.put(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD, cv.get(SLFOCMPseudoRankine.HARDENING_SOFTENING_MOD));
  }

}
