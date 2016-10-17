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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extention of the scalar Simo-Ju's constitutive model
 * to the micro-polar continuum theory.
 * 
 * @author Lapo Gori
 * @since september 2015
 */
public class SLFICMMicropolarSimoJu extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SLFICMMicropolarSimoJu() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijklDOTkl(generalizedStrainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR)));
    Tensor generalizedStressTensor = new Tensor(generalizedElasticTensor.ijklDOTkl(generalizedStrainTensor));
    double eqvs = (Double) cv.get(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      // n = new Tensor(generalizedStressTensor);
      // n.scale(1.0 / eqvs);

      // Modification to test the use of only the microdeformation tensor
      // for the loading function
      n = new Tensor(2, 6);
      Tensor aux1 = generalizedStressTensor.getMicropolarSubTensor(1);
      n.setMicropolarSubTensor(aux1.scale(1.0 / eqvs), 1);
    } else {
      n = new Tensor(2, 6);
    }
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMMicropolarSimoJu.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param generalizedStrainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor generalizedStrainTensor, AnalysisModel am, Material mat) {
    Tensor generalizedElasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    // Tensor aux =
    // generalizedStrainTensor.cont(generalizedElasticTensor.cont(generalizedStrainTensor));
    // double value = Math.sqrt(aux.getTensor().getElement(0, 0));
    // return value;
    Tensor elasticTensorA = generalizedElasticTensor.getMicropolarSubTensor(1);
    Tensor gamma = generalizedStrainTensor.getMicropolarSubTensor(1);
    Tensor aux = gamma.ijDOTij(elasticTensorA.ijklDOTkl(gamma));
    double value = Math.sqrt(aux.getTensor().getElement(0, 0));
    return value;
  }

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor generalizedStrainTensor = new Tensor(2, 6);
    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor, am, mat);
    cv.put(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMMicropolarSimoJu.KAPPA);
    double curEQVS = eqvs;
    if (preMaxStrain <= curEQVS) {
      cv.put(SLFICMMicropolarSimoJu.KAPPA, curEQVS);
    } else {
      cv.put(SLFICMMicropolarSimoJu.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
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
    double curEQVStrain = (Double) cv.get(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMMicropolarSimoJu.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMMicropolarSimoJu.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMMicropolarSimoJu.SDAMAGE);

    double k0 = ((SimoJuMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMMicropolarSimoJu.KAPPA);
    double kprev = (Double) previous.get(SLFICMMicropolarSimoJu.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMMicropolarSimoJu.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((SimoJuMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((SimoJuMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else {
      curSDAMAGE = ((SimoJuMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMMicropolarSimoJu.LOADING_FUNCTION, f);
    cv.put(SLFICMMicropolarSimoJu.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMMicropolarSimoJu.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[3];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 6;
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    return labels;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMMicropolarSimoJu.SDAMAGE, new Double(0.0));
    previous.put(SLFICMMicropolarSimoJu.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR, strp);

    previous.put(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0)); //////////

    previous.put(SLFICMMicropolarSimoJu.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMicropolarMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMMicropolarSimoJu.KAPPA, k0);

    cv.put(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMMicropolarSimoJu.SDAMAGE, new Double(0.0));
    cv.put(SLFICMMicropolarSimoJu.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SLFICMMicropolarSimoJu.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMMicropolarSimoJu.KAPPA, k0);

    cv.put(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN, cv.get(SLFICMMicropolarSimoJu.EQUIVALENT_STRAIN));
    previous.put(SLFICMMicropolarSimoJu.SDAMAGE, cv.get(SLFICMMicropolarSimoJu.SDAMAGE));
    previous.put(SLFICMMicropolarSimoJu.TDAMAGE, cv.get(SLFICMMicropolarSimoJu.TDAMAGE));
    previous.put(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR,
        cv.get(SLFICMMicropolarSimoJu.GENERALIZED_STRAIN_TENSOR));
    previous.put(SLFICMMicropolarSimoJu.LOADING_FUNCTION, cv.get(SLFICMMicropolarSimoJu.LOADING_FUNCTION));
    previous.put(SLFICMMicropolarSimoJu.KAPPA, cv.get(SLFICMMicropolarSimoJu.KAPPA));

    previous.put(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL,
        cv.get(SLFICMMicropolarSimoJu.HARDENING_SOFTENING_POTENTIAL)); ///////
  }

}
