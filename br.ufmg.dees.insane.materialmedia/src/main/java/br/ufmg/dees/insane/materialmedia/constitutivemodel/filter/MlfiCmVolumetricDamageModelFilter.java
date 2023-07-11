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

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MlfiCmNonLocalVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a constitutive model with multiples loading functions.
 * 
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MlfiCmVolumetricDamageModelFilter extends MlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String TRACE_STRAIN_TENSOR = "TRACE_STRAIN_TENSOR";

  public static final String POSITIVE_TRACE_STRAIN_TENSOR = "POSITIVE_TRACE_STRAIN_TENSOR";

  public static final String NEGATIVE_TRACE_STRAIN_TENSOR = "NEGATIVE_TRACE_STRAIN_TENSOR";

  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String W_P = "WP";

  public static final String W_N = "WN";

  public static final String DW_P = "DWP";

  public static final String DW_N = "DWN";

  public static final String KAPPA_P = "KAPPA_P";

  public static final String KAPPA_N = "KAPPA_N";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_P = "LOADING_FUNCTION_P";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_N = "LOADING_FUNCTION_N";

  public static final String DAMAGE = "DAMAGE"; 
  public static final String IMMEDIATE_DAMAGE = "IMMEDIATE_DAMAGE";

  /** Constructs this Constitutive Model. */
  public MlfiCmVolumetricDamageModelFilter() {

  }

  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double wt = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_P);
    double wc = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_N);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

    double m = (1.0 - wt) * (1.0 - wc) * m0;
    double kp = (1.0 - wt) * k0;
    double kn = (1.0 - wc) * k0;

    double tre = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR);
    double hp = this.getHeavyside(tre);
    double hn = this.getHeavyside(-tre);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor secantTensor = new Tensor(4);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double value = 2.0 * m * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k)))
                + (kp * hp + kn * hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
            secantTensor.setValue(i, j, k, l, value);
          }
        }
      }
    }

    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double wt = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_P);
    double wc = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_N);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

    Tensor strain = (Tensor) cv.get(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR);
    double tre = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR);
    double trp = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
    double trn = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    Tensor m = new Tensor(3);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double a = 2.0 * m0 * (1.0 - wc) * e.getValue(i, j) + k0 * trp * delta.getValue(i, j);
        m.setValue(1, i, j, -a);
        double b = 2.0 * m0 * (1.0 - wt) * e.getValue(i, j) + k0 * trn * delta.getValue(i, j);
        m.setValue(2, i, j, -b);
      }
    }

    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double tre = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR);
    double hp = this.getHeavyside(tre);
    double hn = this.getHeavyside(-tre);

    Tensor n = new Tensor(3);
    n.setElement(0, 0, hp);
    n.setElement(1, 1, hp);
    n.setElement(2, 2, hp);
    n.setElement(0, 3, hn);
    n.setElement(1, 4, hn);
    n.setElement(2, 5, hn);
    n.setElement(0, 6, 0.0);
    n.setElement(1, 7, 0.0);
    n.setElement(2, 8, 0.0);

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dwpdkp = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.DW_P);
    double dwndkn = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.DW_N);
    h.setElement(0, 0, dwpdkp);
    h.setElement(1, 1, dwndkn);
    h.setElement(2, 2, 0.0);
    return h;
  }

  /**
   * Computing the stress tensor.
   * 
   * @param am am
   * @param mat mat
   * @param cv cv
   * @param previous prev.
   * @return stress tensor.
   */
  protected Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double wt = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_P);
    double wc = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_N);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

    double m = (1.0 - wt) * (1.0 - wc) * m0;
    double kp = (1.0 - wt) * k0;
    double kn = (1.0 - wc) * k0;

    Tensor strain = (Tensor) cv.get(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR);
    double tre = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR);
    double trp = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
    double trn = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = strain.getValue(i, j) - delta.getValue(i, j) * (tre / 3.0);
        e.setValue(i, j, value);
      }
    }

    Tensor stress = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = 2.0 * m * e.getValue(i, j) + kp * trp * delta.getValue(i, j) + kn * trn * delta.getValue(i, j);
        stress.setValue(i, j, value);
      }
    }

    return stress;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR, strain);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    cv.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, tre);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);
    cv.put(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, trp);
    cv.put(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, trn);

    double kpPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_P);
    double knPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_N);

    if (Math.abs(trp) > Math.abs(kpPrev))  {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, trp);
    } else {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, kpPrev);
    }
    if (Math.abs(trn) > Math.abs(knPrev)) {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, trn);
    } else {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, knPrev);
    }

    this.unLoadLaw(e, am, mat, cv, previous);

    /*
     * if(trp>0) { cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(MlfiCmVolumetricDamageModelFilter.W_P)); } else if(Math.abs(trn)>0) {
     * cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(MlfiCmVolumetricDamageModelFilter.W_N)); } else {
     * cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0); }
     */

    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(MlfiCmVolumetricDamageModelFilter.W_P));

    Tensor stress = this.computeStressTensor(am, mat, cv, previous);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stress);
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
  protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double trp = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
    double trn = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

    // double wp = ((VolumetricMaterial) mat).getVolumetricTensionDamage(trp);
    // double wn = ((VolumetricMaterial)
    // mat).getVolumetricCompressionDamage(-trn);
    // double dwpdkp = ((VolumetricMaterial)
    // mat).getInelasticVolumetricTensionModulus(trp);
    // double dwndkn = ((VolumetricMaterial)
    // mat).getInelasticVolumetricCompressionModulus(-trn);

    double wp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_P);
    double wn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_N);
    double dwpdkp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_P);
    double dwndkn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_N);

    double kpCur = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.KAPPA_P);
    double knCur = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.KAPPA_N);
    double kpPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_P);
    double knPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_N);

    double k0P = ((VolumetricMaterial) mat).getVolumetricTensionLaw().getKappa0();
    double k0N = ((VolumetricMaterial) mat).getVolumetricCompressionLaw().getKappa0();
    //
    // if (Math.abs(trp - kpCur) > 0.00000001) {
    // kpCur = trp;
    // }
    // if (Math.abs(trn) > Math.abs(knCur)) {
    // knCur = trn;
    // }
    // if (kpCur < k0P) {
    // kpCur = k0P;
    // }
    // if (Math.abs(knCur) < k0N) {
    // knCur = -k0N;
    // }
    //
    // cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, kpCur);
    // cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, knCur);

    double ft = trp - kpCur;
    if (Math.abs(ft) < 0.00000001) {
      ft = 0.0;
    }
    double ftp = ft - (Double) previous.get(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_P);
    double ktp = kpCur - kpPrev;
    if (ft <= 0.000000001 && ktp == 0.0 && ftp >= 0.0 && kpCur == k0P) {
      // Elastic behavior
      wp = ((VolumetricMaterial) mat).getVolumetricTensionDamage(trp);
      dwpdkp = ((VolumetricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    } else if (ft == 0.0 && ktp >= 0.0 && ftp == 0.0 || ft == 0.0 && ktp >= 0.0 && ftp > 0.0) {
      // Loading with damage
      wp = ((VolumetricMaterial) mat).getVolumetricTensionDamage(trp);
      dwpdkp = ((VolumetricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    } else if (ft <= 0.0 && ktp == 0.0 && ftp < 0.0) {
      // Unloading
      wp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_P);
      dwpdkp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_P);
    } else if (ft <= 0.000000001 && ktp == 0.0 && ftp > 0.0 && kpCur != k0P) {
      // Reloading
      wp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_P);
      dwpdkp = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_P);
    } else {
      wp = ((VolumetricMaterial) mat).getVolumetricTensionDamage(trp);
      dwpdkp = ((VolumetricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    }

    double fc = Math.abs(trn) - Math.abs(knCur);
    double fcp = fc - (Double) previous.get(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_N);
    double kcp = Math.abs(knCur) - Math.abs(knPrev);
    if (fc <= 0.0 && kcp == 0.0 && fcp >= 0.0 && Math.abs(knCur) == k0N) {
      // Elastic behavior
      wn = ((VolumetricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwndkn = ((VolumetricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    } else if (fc == 0.0 && kcp >= 0.0 && fcp == 0.0 || fc == 0.0 && kcp >= 0.0 && fcp > 0.0) {
      // Loading with damage
      wn = ((VolumetricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwndkn = ((VolumetricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    } else if (fc <= 0.0 && kcp == 0.0 && fcp < 0.0) {
      // Unloading
      wn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_N);
      dwndkn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_N);
    } else if (fc <= 0.0 && kcp == 0.0 && fcp > 0.0 && Math.abs(knCur) != k0N) {
      // Reloading
      wn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.W_N);
      dwndkn = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.DW_N);
    } else {
      wn = ((VolumetricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwndkn = ((VolumetricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    }

    cv.put(MlfiCmVolumetricDamageModelFilter.W_P, wp);
    cv.put(MlfiCmVolumetricDamageModelFilter.W_N, wn);
    cv.put(MlfiCmVolumetricDamageModelFilter.DW_P, dwpdkp);
    cv.put(MlfiCmVolumetricDamageModelFilter.DW_N, dwndkn);

    double[] dv = new double[2];
    dv[0] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.DAMAGE);
    dv[1] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.IMMEDIATE_DAMAGE);
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);

    double[] consVar = new double[3];
    consVar[0] = wp;
    consVar[1] = wn;
    consVar[2] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.IMMEDIATE_DAMAGE);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = MlfiCmVolumetricDamageModelFilter.W_P;
    labels[1] = MlfiCmVolumetricDamageModelFilter.W_N;
    labels[2] = MlfiCmVolumetricDamageModelFilter.IMMEDIATE_DAMAGE;
    return labels;
  }

  /**
   * Heavyside function.
   * 
   * @param x value
   * @return 0 or 1.
   */
  protected double getHeavyside(double x) {
    double r = 0;
    if (x >= 0.0) {
      r = 1.0;
    } else {
      r = 0.0;
    }
    return r;
  }

  /**
   * Positive trace.
   * 
   * @param x tensor.
   * @return trace.
   */
  protected double getPositiveTrace(Tensor x) {
    double r = 0.0;
    double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
    r = 0.5 * (tr + Math.abs(tr));
    return r;
  }

  /**
   * Negative trace.
   * 
   * @param x tensor.
   * @return negative trace.
   */
  protected double getNegativeTrace(Tensor x) {
    double r = 0.0;
    double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
    r = 0.5 * (tr - Math.abs(tr));
    return r;
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 8;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    Tensor t = new Tensor(2);

    double k0P = ((VolumetricMaterial) mat).getVolumetricTensionLaw().getKappa0();
    double k0N = ((VolumetricMaterial) mat).getVolumetricCompressionLaw().getKappa0();

    cv.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR, t);
    cv.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, 0.0);

    cv.put(MlfiCmVolumetricDamageModelFilter.W_P, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.W_N, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.DW_P, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.DW_N, 0.0);
    cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, k0P);
    cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, k0N);
    cv.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_P, -k0P);
    cv.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_N, -k0N);

    previous.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR, t);
    previous.put(MlfiCmVolumetricDamageModelFilter.W_P, 0.0);
    previous.put(MlfiCmVolumetricDamageModelFilter.W_N, 0.0);
    previous.put(MlfiCmVolumetricDamageModelFilter.DW_P, 0.0);
    previous.put(MlfiCmVolumetricDamageModelFilter.DW_N, 0.0);
    previous.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, k0P);
    previous.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, k0N);
    previous.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_P, -k0P);
    previous.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_N, -k0N);

    cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, 0.0);
    previous.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, 0.0);
    
    cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE, 0.0);
    previous.put(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE, 0.0);
    
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(2));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, cv.get(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR));
    previous.put(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, cv.get(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR));
    previous.put(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, cv.get(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR));
    previous.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, cv.get(MlfiCmVolumetricDamageModelFilter.KAPPA_P));
    previous.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, cv.get(MlfiCmVolumetricDamageModelFilter.KAPPA_N));
    previous.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_P, cv.get(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_P));
    previous.put(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_N, cv.get(MlfiCmVolumetricDamageModelFilter.LOADING_FUNCTION_N));
    previous.put(MlfiCmVolumetricDamageModelFilter.W_P, cv.get(MlfiCmVolumetricDamageModelFilter.W_P));
    previous.put(MlfiCmVolumetricDamageModelFilter.W_N, cv.get(MlfiCmVolumetricDamageModelFilter.W_N));
    previous.put(MlfiCmVolumetricDamageModelFilter.DW_P, cv.get(MlfiCmVolumetricDamageModelFilter.DW_P));
    previous.put(MlfiCmVolumetricDamageModelFilter.DW_N, cv.get(MlfiCmVolumetricDamageModelFilter.DW_N));

    previous.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, cv.get(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE));
    previous.put(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE, cv.get(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE));
    previous.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(UnifiedConstitutiveModelFilter.DAMAGE_CRACK));
  }

}
