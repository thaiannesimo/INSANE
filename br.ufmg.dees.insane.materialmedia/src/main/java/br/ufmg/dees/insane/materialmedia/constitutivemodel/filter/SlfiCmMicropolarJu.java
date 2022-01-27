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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMicropolarMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention of the scalar Ju's constitutive model to the micro-polar continuum theory.
 * @author Lapo Gori
 * @since september 2015
 */
public class SlfiCmMicropolarJu extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmMicropolarJu() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR)));
    // Tensor generalizeStressTensor = new Tensor(generalizedElasticTensor.cont(generalizedStrainTensor));
    // Tensor n = new Tensor(generalizeStressTensor);
    // return n;
    Tensor elasticA = generalizedElasticTensor.getMicropolarSubTensor(1);
    Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    Tensor sigmaZero = gamma.ijdotijkl(elasticA);
    Tensor n = new Tensor(2, 6);
    n.setMicropolarSubTensor(sigmaZero, 1);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicropolarJu.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param generalizedStrainTensor generalized strain tensor
   * @param am am
   * @param mat mat
   * @return geq strain
   */
  protected double getEquivalentStrain(Tensor generalizedStrainTensor, AnalysisModel am, Material mat) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    // Tensor aux = generalizedStrainTensor.cont(generalizedElasticTensor.cont(generalizedStrainTensor));
    // double geq = 0.5 * aux.getTensor().getElement(0, 0);
    //
    // return geq;

    Tensor elasticA = generalizedElasticTensor.getMicropolarSubTensor(1);
    Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    Tensor aux = gamma.ijdotij(elasticA.ijkldotkl(gamma));
    double geq = 0.5 * aux.getTensor().getElement(0, 0);
    return geq;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor, am, mat);
    cv.put(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);
    cv.put(SlfiCmMicropolarJu.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicropolarJu.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmMicropolarJu.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmMicropolarJu.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMicropolarJu.EQUIVALENT_STRAIN);
    double curSDamagew = (Double) cv.get(SlfiCmMicropolarJu.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicropolarJu.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicropolarJu.SDAMAGE);

    double k0 = ((JuMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMicropolarJu.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicropolarJu.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicropolarJu.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamagew = ((JuMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((JuMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamagew = ((JuMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((JuMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamagew = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamagew = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      curSDamagew = ((JuMicropolarMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((JuMicropolarMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMicropolarJu.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicropolarJu.SDAMAGE, curSDamagew);
    cv.put(SlfiCmMicropolarJu.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamagew;
    consVar[2] = (Double) cv.get(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL);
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
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMicropolarJu.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMicropolarJu.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMicropolarJu.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR, strp);
    previous.put(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfiCmMicropolarJu.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((JuMicropolarMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMicropolarJu.KAPPA, k0);

    cv.put(SlfiCmMicropolarJu.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMicropolarJu.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMicropolarJu.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMicropolarJu.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMicropolarJu.KAPPA, k0);

    cv.put(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicropolarJu.EQUIVALENT_STRAIN, cv.get(SlfiCmMicropolarJu.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicropolarJu.SDAMAGE, cv.get(SlfiCmMicropolarJu.SDAMAGE));
    previous.put(SlfiCmMicropolarJu.TDAMAGE, cv.get(SlfiCmMicropolarJu.TDAMAGE));
    previous.put(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicropolarJu.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicropolarJu.LOADING_FUNCTION, cv.get(SlfiCmMicropolarJu.LOADING_FUNCTION));
    previous.put(SlfiCmMicropolarJu.KAPPA, cv.get(SlfiCmMicropolarJu.KAPPA));
    previous.put(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMicropolarJu.HARDENING_SOFTENING_POTENTIAL));
  }

}