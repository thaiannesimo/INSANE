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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmMaterialPointLemaitreChaboche extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  /** Constructs this Constitutive Model. */
  public SlfiCmMaterialPointLemaitreChaboche() {

  }

  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = cpm.getDualInternalVariablesOperatorTensor(mat.getPs());
    Tensor strainTensor = ((Tensor) cv.get(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR));
    Tensor stressTensor = elasticTensor.ijkldotkl(strainTensor);
    double eqvs = (Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN);
    double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(stressTensor);
      n.scale(1.0 / (eqvs * e0));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @param cpm cpm
   * @param mat mat
   * @return eqv strain
   */
  private double getEquivalentStrain(Tensor strainTensor, ContinuousPointModel cpm, Material mat) {
    Tensor elasticTensor = new Tensor(cpm.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor delta = elasticTensor.ijkldotkl(strainTensor);
    Tensor deltaL = strainTensor.ijdotij(delta);
    double value = Math.sqrt((1.0 / e0) * deltaL.getTensor().getElement(0, 0));
    return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(cpm.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, cpm, mat);
    cv.put(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMaterialPointLemaitreChaboche.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmMaterialPointLemaitreChaboche.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmMaterialPointLemaitreChaboche.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, cpm, mat, cv, previous);
  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param cpm analysis model of material point.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE);

    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMaterialPointLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMaterialPointLemaitreChaboche.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamage = ((LemaitreChabocheMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE, curTDamage);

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
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    previous.put(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR, strp);

    previous.put(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMaterialPointLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMaterialPointLemaitreChaboche.KAPPA, k0);

    cv.put(Degeneration.IVAR, new IVector(cpm.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(cpm.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN,
        cv.get(SlfiCmMaterialPointLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE, cv.get(SlfiCmMaterialPointLemaitreChaboche.SDAMAGE));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE, cv.get(SlfiCmMaterialPointLemaitreChaboche.TDAMAGE));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR,
        cv.get(SlfiCmMaterialPointLemaitreChaboche.STRAIN_TENSOR));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION,
        cv.get(SlfiCmMaterialPointLemaitreChaboche.LOADING_FUNCTION));
    previous.put(SlfiCmMaterialPointLemaitreChaboche.KAPPA, cv.get(SlfiCmMaterialPointLemaitreChaboche.KAPPA));
  }

}