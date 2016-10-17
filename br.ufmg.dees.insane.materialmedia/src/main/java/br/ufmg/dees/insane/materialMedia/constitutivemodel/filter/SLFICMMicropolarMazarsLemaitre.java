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
import br.ufmg.dees.insane.materialMedia.material.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing an isotropic Mazars-Lemaitre constitutive model for a
 * micro-polar continuum.
 * 
 * @author Lapo Gori
 * @since march 2015
 *
 */
public class SLFICMMicropolarMazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The equivalent measure of deformation.
   */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /**
   * The generalized strain tensor of the micro-polar continuum.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SLFICMMicropolarMazarsLemaitre() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor generalizedStrainTensor = new Tensor(
        ((Tensor) cv.get(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(generalizedStrainTensor)); // ijklDOTkl
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedStrainTensor = new Tensor(
        (Tensor) cv.get(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR));
    double eqvs = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(generalizedStrainTensor.scale(1.0 / eqvs));

      // Modification to test the use of only the microdeformation tensor
      // for the loading function
      // n = new Tensor(2, 6);
      // Tensor aux1 = generalizedStrainTensor.getMicropolarSubTensor(1);
      // n.setMicropolarSubTensor(aux1.scale(1.0 / eqvs), 1);
    } else {
      n = new Tensor(2, 6);
    }
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMMicropolarMazarsLemaitre.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * Evaluates and returns the equivalent strain.
   * 
   * @param generalizedStrainTensor the generalized strain tensor
   * @return eqv the equivalent strain
   */
  private double getEquivalentStrain(Tensor generalizedStrainTensor) {

    /*
     * For the Mazars-Lemaitre model extended to the micro-polar continuum we
     * refer to the following equivalent strain
     * 
     * eq = sqrt(gamma_ij gamma_ij + kappa_ij kappa_ij)
     * 
     */

    Tensor eqvs = new Tensor(generalizedStrainTensor.ijDOTij(generalizedStrainTensor));
    double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
    return value;

    // Modification to test the use of only the microdeformation tensor
    // for the loading function
    // Tensor aux1 = generalizedStrainTensor.getMicropolarSubTensor(1);
    // Tensor eqvs = new Tensor(aux1.ijDOTij(aux1));
    // double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
    // return value;
  }

  /** {@inheritDoc} */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {

    // The generalized strain tensor of the micro-polar continuum
    Tensor generalizedStrainTensor = new Tensor(2, 6);

    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    // generalizedStrainTensor.setTensor(am.getInternalVariablesTensor(e,
    // mat.getPs()));

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor);
    cv.put(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);
    cv.put(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMMicropolarMazarsLemaitre.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SLFICMMicropolarMazarsLemaitre.KAPPA, eqvs);
    } else {
      cv.put(SLFICMMicropolarMazarsLemaitre.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMMicropolarMazarsLemaitre.SDAMAGE);

    double k0 = ((MazarsLemaitreMicropolarMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.KAPPA);
    double kprev = (Double) previous.get(SLFICMMicropolarMazarsLemaitre.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SLFICM_Micropolar_MazarsLemaitre");
      curSDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((MazarsLemaitreMicropolarMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION, f);
    cv.put(SLFICMMicropolarMazarsLemaitre.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMMicropolarMazarsLemaitre.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[3];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL);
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
    previous.put(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMMicropolarMazarsLemaitre.SDAMAGE, new Double(0.0));
    previous.put(SLFICMMicropolarMazarsLemaitre.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 6);
    previous.put(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, strp);
    previous.put(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsLemaitreMicropolarMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMMicropolarMazarsLemaitre.KAPPA, k0);

    cv.put(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsLemaitre.SDAMAGE, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsLemaitre.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 6);
    cv.put(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMMicropolarMazarsLemaitre.KAPPA, k0);

    cv.put(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN,
        cv.get(SLFICMMicropolarMazarsLemaitre.EQUIVALENT_STRAIN));
    previous.put(SLFICMMicropolarMazarsLemaitre.SDAMAGE, cv.get(SLFICMMicropolarMazarsLemaitre.SDAMAGE));
    previous.put(SLFICMMicropolarMazarsLemaitre.TDAMAGE, cv.get(SLFICMMicropolarMazarsLemaitre.TDAMAGE));
    previous.put(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR,
        cv.get(SLFICMMicropolarMazarsLemaitre.GENERALIZED_STRAIN_TENSOR));
    previous.put(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION,
        cv.get(SLFICMMicropolarMazarsLemaitre.LOADING_FUNCTION));
    previous.put(SLFICMMicropolarMazarsLemaitre.KAPPA, cv.get(SLFICMMicropolarMazarsLemaitre.KAPPA));
    previous.put(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL,
        cv.get(SLFICMMicropolarMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL));
  }

}
