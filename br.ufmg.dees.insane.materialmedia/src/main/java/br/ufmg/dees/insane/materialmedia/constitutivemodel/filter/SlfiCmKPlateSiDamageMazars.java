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
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmKPlateSiDamageMazars extends SlfiCmKirchhoffPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfiCmKPlateSiDamageMazars() {

  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES));
    for (int i = 0; i < strainEigenvalues.getTensor().getNumCol(); i++) {
      if (strainEigenvalues.getTensor().getElement(i, i) < 0) {
        strainEigenvalues.getTensor().setElement(i, i, 0);
      }
    }

    double eqvs = (Double) cv.get(SlfiCmSiDamageMazars.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(strainEigenvalues.scale(1.0 / eqvs));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain.
   * @return eqv strain.
   */
  private double getEquivalentStrain(Tensor strainTensor) {
    double es = 0.0;
    for (int i = 0; i < strainTensor.getTensor().getNumCol(); i++) {
      double aux = strainTensor.getTensor().getElement(i, i);
      if (aux > 0) {
        aux = Math.pow(strainTensor.getTensor().getElement(i, i), 2);
      } else {
        aux = 0.0;
      }
      es += aux;
    }
    es = Math.sqrt(es);
    return es;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmKPlateSiDamageMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(strainTensor.getTensor());
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmKPlateSiDamageMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmKPlateSiDamageMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmKPlateSiDamageMazars.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, null, mat, cv, previous);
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
    double curEqvtrain = (Double) cv.get(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmKPlateSiDamageMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmKPlateSiDamageMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmKPlateSiDamageMazars.SDAMAGE);

    double k0 = ((MazarsMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmKPlateSiDamageMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmKPlateSiDamageMazars.KAPPA);

    double f = curEqvtrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((MazarsMaterial) mat).getDamage(curEqvtrain);
      curTDamage = ((MazarsMaterial) mat).getInelasticModulus(curEqvtrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((MazarsMaterial) mat).getDamage(curEqvtrain);
      curTDamage = ((MazarsMaterial) mat).getInelasticModulus(curEqvtrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      // System.out.println("Tilt");
    }

    cv.put(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmKPlateSiDamageMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmKPlateSiDamageMazars.TDAMAGE, curTDamage);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 7;
  }

  @Override
  public int getNumberOfVariables() {
    return 7;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    previous.put(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmKPlateSiDamageMazars.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmKPlateSiDamageMazars.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmKPlateSiDamageMazars.STRAIN_TENSOR, strp);
    previous.put(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES, strp);

    previous.put(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmKPlateSiDamageMazars.KAPPA, k0);

    cv.put(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmKPlateSiDamageMazars.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmKPlateSiDamageMazars.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmKPlateSiDamageMazars.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES, strp);

    cv.put(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmKPlateSiDamageMazars.KAPPA, k0);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmKPlateSiDamageMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmKPlateSiDamageMazars.SDAMAGE, cv.get(SlfiCmKPlateSiDamageMazars.SDAMAGE));
    previous.put(SlfiCmKPlateSiDamageMazars.TDAMAGE, cv.get(SlfiCmKPlateSiDamageMazars.TDAMAGE));
    previous.put(SlfiCmKPlateSiDamageMazars.STRAIN_TENSOR, cv.get(SlfiCmKPlateSiDamageMazars.STRAIN_TENSOR));
    previous.put(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES, cv.get(SlfiCmKPlateSiDamageMazars.STRAIN_EIGENVALUES));
    previous.put(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION, cv.get(SlfiCmKPlateSiDamageMazars.LOADING_FUNCTION));
    previous.put(SlfiCmKPlateSiDamageMazars.KAPPA, cv.get(SlfiCmKPlateSiDamageMazars.KAPPA));
  }

}