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
import br.ufmg.dees.insane.materialMedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMSimoJu extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SLFICMSimoJu() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMSimoJu.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMSimoJu.STRAIN_TENSOR)));
    Tensor stressTensor = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    double eqvs = (Double) cv.get(SLFICMSimoJu.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(stressTensor);
      n.scale(1.0 / eqvs);
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMSimoJu.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor1 = new Tensor(strainTensor);
    Tensor strainTensor2 = new Tensor(strainTensor);
    Tensor delta = new Tensor(elasticTensor.ijklDOTkl(strainTensor1));
    Tensor deltaL = new Tensor(delta.ijDOTij(strainTensor2));
    double value = Math.sqrt(deltaL.getTensor().getElement(0, 0));
    return value;
  }

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SLFICMSimoJu.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SLFICMSimoJu.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMSimoJu.KAPPA);
    double curEQVS = eqvs;
    if (preMaxStrain <= curEQVS) {
      cv.put(SLFICMSimoJu.KAPPA, curEQVS);
    } else {
      cv.put(SLFICMSimoJu.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMSimoJu.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMSimoJu.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMSimoJu.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMSimoJu.SDAMAGE);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMSimoJu.KAPPA);
    double kprev = (Double) previous.get(SLFICMSimoJu.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMSimoJu.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((SimoJuMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((SimoJuMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = 0.0;
    } else {
      curSDAMAGE = ((SimoJuMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((SimoJuMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMSimoJu.LOADING_FUNCTION, f);
    cv.put(SLFICMSimoJu.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMSimoJu.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[3];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL);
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
    previous.put(SLFICMSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMSimoJu.SDAMAGE, new Double(0.0));
    previous.put(SLFICMSimoJu.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SLFICMSimoJu.STRAIN_TENSOR, strp);

    previous.put(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SLFICMSimoJu.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMSimoJu.KAPPA, k0);

    cv.put(SLFICMSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMSimoJu.SDAMAGE, new Double(0.0));
    cv.put(SLFICMSimoJu.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMSimoJu.STRAIN_TENSOR, strcv);

    cv.put(SLFICMSimoJu.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMSimoJu.KAPPA, k0);

    cv.put(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0)); ///////////

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMSimoJu.EQUIVALENT_STRAIN, cv.get(SLFICMSimoJu.EQUIVALENT_STRAIN));
    previous.put(SLFICMSimoJu.SDAMAGE, cv.get(SLFICMSimoJu.SDAMAGE));
    previous.put(SLFICMSimoJu.TDAMAGE, cv.get(SLFICMSimoJu.TDAMAGE));
    previous.put(SLFICMSimoJu.STRAIN_TENSOR, cv.get(SLFICMSimoJu.STRAIN_TENSOR));
    previous.put(SLFICMSimoJu.LOADING_FUNCTION, cv.get(SLFICMSimoJu.LOADING_FUNCTION));
    previous.put(SLFICMSimoJu.KAPPA, cv.get(SLFICMSimoJu.KAPPA));

    previous.put(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SLFICMSimoJu.HARDENING_SOFTENING_POTENTIAL)); ///////
  }

}
