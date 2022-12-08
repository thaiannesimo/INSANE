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
public class SlfiCmRmPlateSiDamageMazars extends SlfiCmReissnerMindlinPlate implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfiCmRmPlateSiDamageMazars() {

  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainEigenvalues = new Tensor((Tensor) cv.get(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES));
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
   * @param strainTensor strain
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
    cv.put(SlfiCmRmPlateSiDamageMazars.STRAIN_TENSOR, strainTensor);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(strainTensor.getTensor());
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES, strainEigenvalues);

    double eqvs = this.getEquivalentStrain(strainEigenvalues);
    cv.put(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmRmPlateSiDamageMazars.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmRmPlateSiDamageMazars.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmRmPlateSiDamageMazars.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmRmPlateSiDamageMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmRmPlateSiDamageMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmRmPlateSiDamageMazars.SDAMAGE);

    double k0 = ((MazarsMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmRmPlateSiDamageMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmRmPlateSiDamageMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((MazarsMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((MazarsMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      // System.out.println("Tilt");
    }

    cv.put(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmRmPlateSiDamageMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmRmPlateSiDamageMazars.TDAMAGE, curTDamage);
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
    previous.put(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmRmPlateSiDamageMazars.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmRmPlateSiDamageMazars.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmRmPlateSiDamageMazars.STRAIN_TENSOR, strp);
    previous.put(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES, strp);

    previous.put(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmRmPlateSiDamageMazars.KAPPA, k0);

    cv.put(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmRmPlateSiDamageMazars.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmRmPlateSiDamageMazars.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmRmPlateSiDamageMazars.STRAIN_TENSOR, strcv);
    cv.put(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES, strp);

    cv.put(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmRmPlateSiDamageMazars.KAPPA, k0);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN, cv.get(SlfiCmRmPlateSiDamageMazars.EQUIVALENT_STRAIN));
    previous.put(SlfiCmRmPlateSiDamageMazars.SDAMAGE, cv.get(SlfiCmRmPlateSiDamageMazars.SDAMAGE));
    previous.put(SlfiCmRmPlateSiDamageMazars.TDAMAGE, cv.get(SlfiCmRmPlateSiDamageMazars.TDAMAGE));
    previous.put(SlfiCmRmPlateSiDamageMazars.STRAIN_TENSOR, cv.get(SlfiCmRmPlateSiDamageMazars.STRAIN_TENSOR));
    previous.put(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES, cv.get(SlfiCmRmPlateSiDamageMazars.STRAIN_EIGENVALUES));
    previous.put(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION, cv.get(SlfiCmRmPlateSiDamageMazars.LOADING_FUNCTION));
    previous.put(SlfiCmRmPlateSiDamageMazars.KAPPA, cv.get(SlfiCmRmPlateSiDamageMazars.KAPPA));
  }

}