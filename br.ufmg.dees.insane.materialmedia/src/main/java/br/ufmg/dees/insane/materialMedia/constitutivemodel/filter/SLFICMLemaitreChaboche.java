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
import br.ufmg.dees.insane.materialMedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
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
public class SLFICMLemaitreChaboche extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SLFICMLemaitreChaboche() {

  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMLemaitreChaboche.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = am.getDualInternalVariablesOperatorTensor(mat.getPs());
    Tensor strainTensor = ((Tensor) cv.get(SLFICMLemaitreChaboche.STRAIN_TENSOR));
    Tensor stressTensor = elasticTensor.ijklDOTkl(strainTensor);
    double eqvs = (Double) cv.get(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN);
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

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMLemaitreChaboche.TDAMAGE));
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
    double e0 = ((LemaitreChabocheMaterial) mat).getMaterialValues(Material.ELASTICITY);
    Tensor delta = elasticTensor.ijklDOTkl(strainTensor);
    Tensor deltaL = strainTensor.ijDOTij(delta);
    double value = Math.sqrt((1.0 / e0) * deltaL.getTensor().getElement(0, 0));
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
    cv.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SLFICMLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SLFICMLemaitreChaboche.KAPPA);
    double curEQVS = eqvs;
    if (preMaxStrain <= curEQVS) {
      cv.put(SLFICMLemaitreChaboche.KAPPA, curEQVS);
    } else {
      cv.put(SLFICMLemaitreChaboche.KAPPA, preMaxStrain);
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
    double curEQVStrain = (Double) cv.get(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMLemaitreChaboche.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMLemaitreChaboche.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMLemaitreChaboche.SDAMAGE);

    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SLFICMLemaitreChaboche.KAPPA);
    double kprev = (Double) previous.get(SLFICMLemaitreChaboche.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMLemaitreChaboche.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = ((LemaitreChabocheMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDAMAGE = ((LemaitreChabocheMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEQVStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      curSDAMAGE = ((LemaitreChabocheMaterial) mat).getDamage(curEQVStrain);
      curTDAMAGE = ((LemaitreChabocheMaterial) mat).getInelasticModulus(curEQVStrain);
    }

    cv.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, f);
    cv.put(SLFICMLemaitreChaboche.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMLemaitreChaboche.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[3];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    consVar[2] = (Double) cv.get(SLFICMLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 9;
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
    previous.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFICMLemaitreChaboche.SDAMAGE, new Double(0.0));
    previous.put(SLFICMLemaitreChaboche.TDAMAGE, new Double(0.0));

    previous.put(SLFICMLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((LemaitreChabocheMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SLFICMLemaitreChaboche.KAPPA, k0);

    cv.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFICMLemaitreChaboche.SDAMAGE, new Double(0.0));
    cv.put(SLFICMLemaitreChaboche.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFICMLemaitreChaboche.STRAIN_TENSOR, strcv);

    cv.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFICMLemaitreChaboche.KAPPA, k0);

    cv.put(SLFICMLemaitreChaboche.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN, cv.get(SLFICMLemaitreChaboche.EQUIVALENT_STRAIN));
    previous.put(SLFICMLemaitreChaboche.SDAMAGE, cv.get(SLFICMLemaitreChaboche.SDAMAGE));
    previous.put(SLFICMLemaitreChaboche.TDAMAGE, cv.get(SLFICMLemaitreChaboche.TDAMAGE));
    previous.put(SLFICMLemaitreChaboche.LOADING_FUNCTION, cv.get(SLFICMLemaitreChaboche.LOADING_FUNCTION));
    previous.put(SLFICMLemaitreChaboche.KAPPA, cv.get(SLFICMLemaitreChaboche.KAPPA));
  }

}
