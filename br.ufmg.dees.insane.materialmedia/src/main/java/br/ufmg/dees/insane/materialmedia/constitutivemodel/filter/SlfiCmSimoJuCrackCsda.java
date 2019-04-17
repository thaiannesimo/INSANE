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
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmSimoJuCrackCSDA extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  
  public static final String LOCAL_STRAINS = "LOCAL_STRAINS";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmSimoJuCrackCSDA() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR)));
    Tensor stressTensor = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    double eqvs = (Double) cv.get(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(stressTensor);
      n.scale(1.0 / eqvs);
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmSimoJuCrackCSDA.TDAMAGE));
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
  protected double getEquivalentStrain(Tensor strainTensor, AnalysisModel am, Material mat) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor1 = new Tensor(strainTensor);
    Tensor strainTensor2 = new Tensor(strainTensor);
    Tensor delta = new Tensor(elasticTensor.ijkldotkl(strainTensor1));
    Tensor deltaL = new Tensor(delta.ijdotij(strainTensor2));
    double value = Math.sqrt(deltaL.getTensor().getElement(0, 0));
    return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    e = (IVector) cv.get("LOCAL_STRAINS");
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSimoJuCrackCSDA.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmSimoJuCrackCSDA.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmSimoJuCrackCSDA.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSimoJuCrackCSDA.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSimoJuCrackCSDA.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSimoJuCrackCSDA.SDAMAGE);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSimoJuCrackCSDA.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSimoJuCrackCSDA.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((SimoJuMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((SimoJuMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      curSDamage = ((SimoJuMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((SimoJuMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION, f);
    cv.put(SlfiCmSimoJuCrackCSDA.SDAMAGE, curSDamage);
    cv.put(SlfiCmSimoJuCrackCSDA.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL);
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
    previous.put(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmSimoJuCrackCSDA.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmSimoJuCrackCSDA.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR, strp);

    previous.put(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmSimoJuCrackCSDA.KAPPA, k0);

    cv.put(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmSimoJuCrackCSDA.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmSimoJuCrackCSDA.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmSimoJuCrackCSDA.KAPPA, k0);

    cv.put(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL, new Double(0.0)); ///////////

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN, cv.get(SlfiCmSimoJuCrackCSDA.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSimoJuCrackCSDA.SDAMAGE, cv.get(SlfiCmSimoJuCrackCSDA.SDAMAGE));
    previous.put(SlfiCmSimoJuCrackCSDA.TDAMAGE, cv.get(SlfiCmSimoJuCrackCSDA.TDAMAGE));
    previous.put(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR, cv.get(SlfiCmSimoJuCrackCSDA.STRAIN_TENSOR));
    previous.put(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION, cv.get(SlfiCmSimoJuCrackCSDA.LOADING_FUNCTION));
    previous.put(SlfiCmSimoJuCrackCSDA.KAPPA, cv.get(SlfiCmSimoJuCrackCSDA.KAPPA));

    previous.put(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmSimoJuCrackCSDA.HARDENING_SOFTENING_POTENTIAL)); ///////
  }

}