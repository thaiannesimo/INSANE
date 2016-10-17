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
import br.ufmg.dees.insane.materialmedia.material.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a constitutive model with multiples loading functions.
 * 
 * @author Samuel Silva Penna
 * @since 01/02/2011
 */
public class MLFICMVolumetricDeviatoricDamageModelFilter extends MLFConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String W_VP = "WVP";

  public static final String W_VN = "WVN";

  public static final String W_D = "WD";

  public static final String DW_VP = "DWVP";

  public static final String DW_VN = "DWVN";

  public static final String DW_D = "DWD";

  public static final String KAPPA_VP = "KAPPA_VP";

  public static final String KAPPA_VN = "KAPPA_VN";

  public static final String KAPPA_D = "KAPPA_D";

  /** The loading function 1. */
  public static final String LOADING_FUNCTION_VP = "LOADING_FUNCTION_VP";

  /** The loading function 2. */
  public static final String LOADING_FUNCTION_VN = "LOADING_FUNCTION_VN";

  /** The loading function 3. */
  public static final String LOADING_FUNCTION_D = "LOADING_FUNCTION_D";

  /** Constructs this Constitutive Model. */
  public MLFICMVolumetricDeviatoricDamageModelFilter() {

  }

  /** {@inheritDoc} */
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double wvp = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP);
    double wvn = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN);
    double wd = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_D);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

    double m = (1.0 - wd) * m0;
    double kp = (1.0 - wvp) * k0;
    double kn = (1.0 - wvn) * k0;

    Tensor strain = (Tensor) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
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
            double value = 2.0 * m
                * (0.5 * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k)))
                + (kp * hp + kn * hn - (2.0 / 3.0) * m) * delta.getValue(i, j) * delta.getValue(k, l);
            secantTensor.setValue(i, j, k, l, value);
          }
        }
      }
    }

    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1.0 - 2.0 * v));

    Tensor strain = (Tensor) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);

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
        double a = k0 * trp * delta.getValue(i, j);
        m.setValue(1, i, j, -a);
        double b = k0 * trn * delta.getValue(i, j);
        m.setValue(2, i, j, -b);
        double c = 2.0 * m0 * e.getValue(i, j);
        m.setValue(3, i, j, -c);
      }
    }

    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strain = (Tensor) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    double hp = this.getHeavyside(tre);
    double hn = this.getHeavyside(-tre);

    Tensor n = new Tensor(3);
    n.setValue(1, 1, 1, hp);
    n.setValue(1, 2, 2, hp);
    n.setValue(1, 3, 3, hp);
    n.setValue(2, 1, 1, hn);
    n.setValue(2, 2, 2, hn);
    n.setValue(2, 3, 3, hn);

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

    double ee = e.ijDOTij(e).getElement(0, 0);
    double jt;
    if (ee > 0.0) {
      jt = 0.5 * 1.0 / (Math.sqrt(ee));
    } else {
      jt = 0.0;
    }

    n.setValue(3, 1, 1, jt * e.getValue(1, 1));
    n.setValue(3, 1, 2, jt * e.getValue(1, 2));
    n.setValue(3, 1, 3, jt * e.getValue(1, 3));
    n.setValue(3, 2, 1, jt * e.getValue(2, 1));
    n.setValue(3, 2, 2, jt * e.getValue(2, 2));
    n.setValue(3, 2, 3, jt * e.getValue(2, 3));
    n.setValue(3, 3, 1, jt * e.getValue(3, 1));
    n.setValue(3, 3, 2, jt * e.getValue(3, 2));
    n.setValue(3, 3, 3, jt * e.getValue(3, 3));

    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(2);
    double dwpdkp = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP);
    double dwndkn = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN);
    double dwndkd = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D);
    h.setElement(0, 0, dwpdkp);
    h.setElement(1, 1, dwndkn);
    h.setElement(2, 2, dwndkd);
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
  protected Tensor computeStressTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double wvp = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP);
    double wvn = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN);
    double wd = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN);

    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double m0 = e0 / (2.0 * (1.0 + v));
    double k0 = e0 / (3.0 * (1 - 2.0 * v));

    double m = (1.0 - wd) * m0;
    double kp = (1.0 - wvp) * k0;
    double kn = (1.0 - wvn) * k0;

    Tensor strain = (Tensor) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);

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

  /** {@inheritDoc} */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR, strain);

    this.unLoadLaw(e, am, mat, cv, previous);

    Tensor stress = this.computeStressTensor(am, mat, cv, previous);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.STRESS_TENSOR, stress);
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
  protected void unLoadLaw(IVector ev, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strain = (Tensor) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);
    double je = this.getJE(strain);

    double wvp = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionDamage(trp);
    double wvn = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionDamage(-trn);
    double wd = ((VolumetricDeviatoricMaterial) mat).getDeviatoricDamage(je);
    double dwvpdkp = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    double dwvndkn = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    double dwdkd = ((VolumetricDeviatoricMaterial) mat).getInelasticDeviatoricModulus(je);

    double k0P = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionLaw().getKappa0();
    double k0N = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionLaw().getKappa0();
    double k0D = ((VolumetricDeviatoricMaterial) mat).getDeviatoricLaw().getKappa0();

    double kpCur = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP);
    double knCur = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN);
    double kdCur = (Double) cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D);
    double kpPrev = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP);
    double knPrev = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN);
    double kdPrev = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D);

    if (Math.abs(trp - kpCur) > 0.00000001) {
      kpCur = trp;
    }
    if (Math.abs(trn) > Math.abs(knCur)) {
      knCur = trn;
    }
    if (Math.abs(je - kdCur) > 0.00000001) {
      kdCur = je;
    }
    if (kpCur < k0P) {
      kpCur = k0P;
    }
    if (Math.abs(knCur) < k0N) {
      knCur = -k0N;
    }
    if (kdCur < k0D) {
      kdCur = k0D;
    }

    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP, kpCur);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN, knCur);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D, kdCur);

    double ft = trp - kpCur;
    if (Math.abs(ft) < 0.00000001) {
      ft = 0.0;
    }
    double ftp = ft - (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VP);
    double ktp = kpCur - kpPrev;
    if (ft <= 0.000000001 && ktp == 0.0 && ftp >= 0.0 && kpCur == k0P) {
      // Elastic behavior
      wvp = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionDamage(trp);
      dwvpdkp = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    } else if (ft == 0.0 && ktp >= 0.0 && ftp == 0.0 || ft == 0.0 && ktp >= 0.0 && ftp > 0.0) {
      // Loading with damage
      wvp = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionDamage(trp);
      dwvpdkp = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    } else if (ft <= 0.0 && ktp == 0.0 && ftp < 0.0) {
      // Unloading
      wvp = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP);
      dwvpdkp = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP);
    } else if (ft <= 0.000000001 && ktp == 0.0 && ftp > 0.0 && kpCur != k0P) {
      // Reloading
      wvp = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP);
      dwvpdkp = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP);
    } else {
      wvp = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionDamage(trp);
      dwvpdkp = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricTensionModulus(trp);
    }

    double fc = Math.abs(trn) - Math.abs(knCur);
    double fcp = fc - (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VN);
    double kcp = Math.abs(knCur) - Math.abs(knPrev);
    if (fc <= 0.0 && kcp == 0.0 && fcp >= 0.0 && Math.abs(knCur) == k0N) {
      // Elastic behavior
      wvn = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwvndkn = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    } else if (fc == 0.0 && kcp >= 0.0 && fcp == 0.0 || fc == 0.0 && kcp >= 0.0 && fcp > 0.0) {
      // Loading with damage
      wvn = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwvndkn = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    } else if (fc <= 0.0 && kcp == 0.0 && fcp < 0.0) {
      // Unloading
      wvn = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN);
      dwvndkn = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN);
    } else if (fc <= 0.0 && kcp == 0.0 && fcp > 0.0 && Math.abs(knCur) != k0N) {
      // Reloading
      wvn = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN);
      dwvndkn = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN);
    } else {
      wvn = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionDamage(-trn);
      dwvndkn = ((VolumetricDeviatoricMaterial) mat).getInelasticVolumetricCompressionModulus(-trn);
    }

    double fd = je - kdCur;
    if (Math.abs(fd) < 0.00000001) {
      fd = 0.0;
    }
    double fdp = fd - (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_D);
    double kdp = kdCur - kdPrev;
    if (fd <= 0.000000001 && kdp == 0.0 && fdp >= 0.0 && kdCur == k0D) {
      // Elastic behavior
      wd = ((VolumetricDeviatoricMaterial) mat).getDeviatoricDamage(je);
      dwdkd = ((VolumetricDeviatoricMaterial) mat).getInelasticDeviatoricModulus(je);
    } else if (fd == 0.0 && kdp >= 0.0 && fdp == 0.0 || fd == 0.0 && kdp >= 0.0 && fdp > 0.0) {
      // Loading with damage
      wd = ((VolumetricDeviatoricMaterial) mat).getDeviatoricDamage(je);
      dwvpdkp = ((VolumetricDeviatoricMaterial) mat).getInelasticDeviatoricModulus(je);
    } else if (fd <= 0.0 && kdp == 0.0 && fdp < 0.0) {
      // Unloading
      wd = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_D);
      dwdkd = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D);
    } else if (fd <= 0.000000001 && kdp == 0.0 && fdp > 0.0 && kdCur != k0D) {
      // Reloading
      wd = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_D);
      dwdkd = (Double) previous.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D);
    } else {
      wd = ((VolumetricDeviatoricMaterial) mat).getDeviatoricDamage(je);
      dwdkd = ((VolumetricDeviatoricMaterial) mat).getInelasticDeviatoricModulus(je);
    }

    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP, wvp);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN, wvn);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_D, wd);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP, dwvpdkp);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN, dwvndkn);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D, dwdkd);

    double[] dv = new double[3];
    dv[0] = wvp;
    dv[1] = wvn;
    dv[2] = wd;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
  }

  /**
   * Heavyside function.
   * 
   * @param x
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

  /**
   * Deviatoric equivalent strain.
   * 
   * @param x strain tensor
   * @return the equivalent strain
   */
  protected double getJE(Tensor x) {
    double r = 0.0;
    double tr = x.getElement(0, 0) + x.getElement(1, 1) + x.getElement(2, 2);
    Tensor delta = new Tensor(2);
    delta.setElement(0, 0, 1.0);
    delta.setElement(1, 1, 1.0);
    delta.setElement(2, 2, 1.0);

    Tensor e = new Tensor(2);
    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        double value = x.getValue(i, j) - delta.getValue(i, j) * (tr / 3.0);
        e.setValue(i, j, value);
      }
    }

    r = Math.sqrt(e.ijDOTij(e).getElement(0, 0));

    return r;
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 9;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 8;
  }

  /** {@inheritDoc} */
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    Tensor t = new Tensor(2);

    double k0P = ((VolumetricDeviatoricMaterial) mat).getVolumetricTensionLaw().getKappa0();
    double k0N = ((VolumetricDeviatoricMaterial) mat).getVolumetricCompressionLaw().getKappa0();
    double k0D = ((VolumetricDeviatoricMaterial) mat).getDeviatoricLaw().getKappa0();

    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR, t);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_D, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D, 0.0);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP, k0P);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN, k0N);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D, k0D);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VP, -k0P);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VN, -k0N);
    cv.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_D, -k0D);

    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.STRAIN_TENSOR, t);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_D, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D, 0.0);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP, k0P);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN, k0N);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D, k0D);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VP, -k0P);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VN, -k0N);
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_D, -k0D);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(3));
  }

  /** {@inheritDoc} */
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VP));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_VN));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.KAPPA_D));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VP,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VP));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VN,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_VN));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_D,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.LOADING_FUNCTION_D));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VP));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_VN));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.W_D,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.W_D));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VP));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_VN));
    previous.put(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D,
        cv.get(MLFICMVolumetricDeviatoricDamageModelFilter.DW_D));
  }

}
