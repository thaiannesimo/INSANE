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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMicropolarMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention of the scalar Lemaitre-Chaboche's constitutive model to the micro-polar continuum
 * theory.
 * @author Lapo Gori
 * @since september 2015
 */
public class SlfiCmMicropolarLemaitreChaboche extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmMicropolarLemaitreChaboche() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = am.getDualInternalVariablesOperatorTensor(mat.getPs());
    Tensor generalizedStrainTensor = ((Tensor) cv.get(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR));
    Tensor generalizedStressTensor = generalizedElasticTensor.ijkldotkl(generalizedStrainTensor);
    double eqvs = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN);
    double e0 = ((LemaitreChabocheMicropolarMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(generalizedStressTensor);
      n.scale(1.0 / (eqvs * e0));

      // n = new Tensor(2, 6);
      // Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
      // Tensor elasticA = generalizedElasticTensor.getMicropolarSubTensor(1);
      // Tensor sigmaZero = gamma.ijDOTijkl(elasticA);
      // n.setMicropolarSubTensor(sigmaZero.scale(1.0 / (eqvs * e0)), 1);

    } else {
      n = new Tensor(2, 6);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicropolarLemaitreChaboche.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param generalizedStrainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor generalizedStrainTensor, AnalysisModel am, Material mat) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    double e0 = ((LemaitreChabocheMicropolarMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor aux = generalizedStrainTensor.ijdotij(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    double value = Math.sqrt(aux.getTensor().getElement(0, 0) / e0);
    return value;

    // Tensor elasticA = generalizedElasticTensor.getMicropolarSubTensor(1);
    // Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    // Tensor aux = gamma.ijDOTij(elasticA.ijklDOTkl(gamma));
    // double value = Math.sqrt(aux.getTensor().getElement(0, 0) / e0);
    // return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    // generalizedStrainTensor.setTensor(am.getInternalVariablesTensor(e, mat.getPs()));
    cv.put(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor, am, mat);
    cv.put(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicropolarLemaitreChaboche.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmMicropolarLemaitreChaboche.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmMicropolarLemaitreChaboche.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicropolarLemaitreChaboche.SDAMAGE);

    double k0 = ((LemaitreChabocheMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicropolarLemaitreChaboche.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((LemaitreChabocheMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((LemaitreChabocheMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamage = ((LemaitreChabocheMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((LemaitreChabocheMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicropolarLemaitreChaboche.SDAMAGE, curSDamage);
    cv.put(SlfiCmMicropolarLemaitreChaboche.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmMicropolarLemaitreChaboche.SDAMAGE;
    labels[2] = SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMicropolarLemaitreChaboche.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMicropolarLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR, strp);
    previous.put(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((LemaitreChabocheMicropolarMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMicropolarLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMicropolarLemaitreChaboche.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMicropolarLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMicropolarLemaitreChaboche.KAPPA, k0);

    cv.put(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SlfiCmMicropolarLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicropolarLemaitreChaboche.SDAMAGE, cv.get(SlfiCmMicropolarLemaitreChaboche.SDAMAGE));
    previous.put(SlfiCmMicropolarLemaitreChaboche.TDAMAGE, cv.get(SlfiCmMicropolarLemaitreChaboche.TDAMAGE));
    previous.put(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicropolarLemaitreChaboche.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION, cv.get(SlfiCmMicropolarLemaitreChaboche.LOADING_FUNCTION));
    previous.put(SlfiCmMicropolarLemaitreChaboche.KAPPA, cv.get(SlfiCmMicropolarLemaitreChaboche.KAPPA));
    previous.put(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMicropolarLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL));
  }

}