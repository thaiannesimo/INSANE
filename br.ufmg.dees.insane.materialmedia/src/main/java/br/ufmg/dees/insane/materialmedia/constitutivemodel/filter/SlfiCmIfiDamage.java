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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic IFIDamage constitutive model.
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmIfiDamage extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String SCALAR_VALUE = "SCALAR_VALUE";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /** Constructs this Constitutive Model. */
  public SlfiCmIfiDamage() {

  }

  /**
   * getElasticTensor.
   * @param am The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double e0 = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);

    double lambda = (v * e0) / ((1.0 + v) * (1.0 - 2.0 * v));
    double g = e0 / (2.0 * (1.0 + v));

    Tensor elasticOperator = new Tensor(4);
    Tensor delta = new Tensor(2);
    delta.setValue(1, 1, 1.0);
    delta.setValue(2, 2, 1.0);
    delta.setValue(3, 3, 1.0);

    for (int i = 1; i <= 3; i++) {
      for (int j = 1; j <= 3; j++) {
        for (int k = 1; k <= 3; k++) {
          for (int l = 1; l <= 3; l++) {
            double aux = lambda * delta.getValue(i, j) * delta.getValue(k, l) + g * (delta.getValue(i, k) * delta.getValue(j, l) + delta.getValue(i, l) * delta.getValue(j, k));
            elasticOperator.setValue(i, j, k, l, aux);
          }
        }
      }
    }

    return elasticOperator;
  }

  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    double damage = (Double) cv.get(IsotropicConstitutiveModelFilter.SDAMAGE);
    Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor m = new Tensor(2);
    Tensor elasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor strain = (Tensor) cv.get(SlfiCmIfiDamage.STRAIN_TENSOR);
    m = elasticTensor.ijkldotkl(strain);
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmIfiDamage.STRAIN_TENSOR)));

    double eqvs = (Double) cv.get(SlfiCmIfiDamage.SCALAR_VALUE);
    Tensor n = new Tensor(2);

    if (eqvs != 0.0) {
      n.getTensor().setIdentity();
      double ekk = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2) + strainTensor.getValue(3, 3);
      double aux = (1.0 / 3.0) * (1.0 / eqvs) * ekk;

      n.scale(aux);
    } else {
      n.getTensor().setZero();
    }

    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmIfiDamage.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  private double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    double ekk = strainTensor.getValue(1, 1) + strainTensor.getValue(2, 2) + strainTensor.getValue(3, 3);
    double eqv = (1.0 / 3.0) * Math.sqrt(ekk * ekk);
    return eqv;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmIfiDamage.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmIfiDamage.SCALAR_VALUE, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmIfiDamage.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmIfiDamage.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmIfiDamage.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmIfiDamage.SCALAR_VALUE);
    double curSDamage = (Double) cv.get(SlfiCmMazarsLemaitre.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazarsLemaitre.TDAMAGE);
    // double prevSDAMAGE = (Double) previous.get(SLFICMIFIDamage.SDAMAGE);

    // double k0 = ((IFIMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmIfiDamage.KAPPA);
    // double kprev = (Double) previous.get(SLFICMIFIDamage.KAPPA);

    double f = curEqvStrain - kcur;
    // double kp = kcur - kprev;
    // double fp = f - ((Double)
    // previous.get(SLFICMIFIDamage.LOADING_FUNCTION));

    // if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
    // // Elastic behavior
    // curSDAMAGE = 0.0;
    // curTDAMAGE = 0.0;
    // } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >=
    // 0.0 && fp > 0.0) {
    // Loading with damage
    curSDamage = ((IfiMaterial) mat).getDamage(curEqvStrain);
    curTDamage = ((IfiMaterial) mat).getInelasticModulus(curEqvStrain);
    // } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
    // // Unloading
    // curSDAMAGE = prevSDAMAGE;
    // curTDAMAGE = 0.0;
    // } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
    // // Reloading
    // curSDAMAGE = prevSDAMAGE;
    // curTDAMAGE = 0.0;
    // } else {
    // curSDAMAGE = ((IFIMaterial) mat).getDamage(curEQVStrain);
    // curTDAMAGE = ((IFIMaterial) mat).getInelasticModulus(curEQVStrain);
    // }

    cv.put(SlfiCmIfiDamage.LOADING_FUNCTION, f);
    cv.put(SlfiCmIfiDamage.SDAMAGE, curSDamage);
    cv.put(SlfiCmIfiDamage.TDAMAGE, curTDamage);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmIfiDamage.SCALAR_VALUE, new Double(0.0));
    previous.put(SlfiCmIfiDamage.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmIfiDamage.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmIfiDamage.STRAIN_TENSOR, strp);

    previous.put(SlfiCmIfiDamage.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((IfiMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmIfiDamage.KAPPA, k0);

    cv.put(SlfiCmIfiDamage.SCALAR_VALUE, new Double(0.0));
    cv.put(SlfiCmIfiDamage.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmIfiDamage.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmIfiDamage.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmIfiDamage.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmIfiDamage.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmIfiDamage.SCALAR_VALUE, cv.get(SlfiCmIfiDamage.SCALAR_VALUE));
    previous.put(SlfiCmIfiDamage.SDAMAGE, cv.get(SlfiCmIfiDamage.SDAMAGE));
    previous.put(SlfiCmIfiDamage.TDAMAGE, cv.get(SlfiCmIfiDamage.TDAMAGE));
    previous.put(SlfiCmIfiDamage.STRAIN_TENSOR, cv.get(SlfiCmIfiDamage.STRAIN_TENSOR));
    previous.put(SlfiCmIfiDamage.LOADING_FUNCTION, cv.get(SlfiCmIfiDamage.LOADING_FUNCTION));
    previous.put(SlfiCmIfiDamage.KAPPA, cv.get(SlfiCmIfiDamage.KAPPA));
  }

}