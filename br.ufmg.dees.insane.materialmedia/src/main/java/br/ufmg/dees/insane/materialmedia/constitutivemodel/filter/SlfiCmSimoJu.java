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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Simo/Ju constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmSimoJu extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmSimoJu() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmSimoJu.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmSimoJu.STRAIN_TENSOR)));
    Tensor stressTensor = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    double eqvs = (Double) cv.get(SlfiCmSimoJu.EQUIVALENT_STRAIN);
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
    double dwdk = ((Double) cv.get(SlfiCmSimoJu.TDAMAGE));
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
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmSimoJu.STRAIN_TENSOR, strainTensor);

    double eqvs = this.getEquivalentStrain(strainTensor, am, mat);
    cv.put(SlfiCmSimoJu.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmSimoJu.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmSimoJu.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmSimoJu.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);
    Tensor stressTensor = computeStress(am, mat, cv);
    cv.put(UnifiedConstitutiveModelFilter.STRESS_TENSOR, stressTensor);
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
    double curEqvStrain = (Double) cv.get(SlfiCmSimoJu.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmSimoJu.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmSimoJu.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmSimoJu.SDAMAGE);

    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmSimoJu.KAPPA);
    double kprev = (Double) previous.get(SlfiCmSimoJu.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmSimoJu.LOADING_FUNCTION));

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

    cv.put(SlfiCmSimoJu.LOADING_FUNCTION, f);
    cv.put(SlfiCmSimoJu.SDAMAGE, curSDamage);
    cv.put(SlfiCmSimoJu.TDAMAGE, curTDamage);

    double[] dv = new double[1];
    dv[0] = curSDamage;
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);
    
    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = (Double) cv.get(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL);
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
    String[] labels = new String[2];
    labels[0] = SlfiCmSimoJu.EQUIVALENT_STRAIN;
    labels[1] = SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL;
    return labels;
  }
 
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getDamageVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = SlfiCmSimoJu.SDAMAGE;
    return labels;
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmSimoJu.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmSimoJu.SDAMAGE, 0.0);
    previous.put(SlfiCmSimoJu.TDAMAGE, 0.0);
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmSimoJu.STRAIN_TENSOR, strp);

    previous.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmSimoJu.LOADING_FUNCTION, 0.0);
    double k0 = ((SimoJuMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmSimoJu.KAPPA, k0);

    cv.put(SlfiCmSimoJu.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmSimoJu.SDAMAGE, 0.0);
    cv.put(SlfiCmSimoJu.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmSimoJu.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmSimoJu.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmSimoJu.KAPPA, k0);

    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, 0.0); ///////////

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmSimoJu.EQUIVALENT_STRAIN, cv.get(SlfiCmSimoJu.EQUIVALENT_STRAIN));
    previous.put(SlfiCmSimoJu.SDAMAGE, cv.get(SlfiCmSimoJu.SDAMAGE));
    previous.put(SlfiCmSimoJu.TDAMAGE, cv.get(SlfiCmSimoJu.TDAMAGE));
    previous.put(SlfiCmSimoJu.STRAIN_TENSOR, cv.get(SlfiCmSimoJu.STRAIN_TENSOR));
    previous.put(SlfiCmSimoJu.LOADING_FUNCTION, cv.get(SlfiCmSimoJu.LOADING_FUNCTION));
    previous.put(SlfiCmSimoJu.KAPPA, cv.get(SlfiCmSimoJu.KAPPA));

    previous.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL)); ///////
  }

}