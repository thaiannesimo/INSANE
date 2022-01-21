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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmMazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmMazarsLemaitre() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmMazarsLemaitre.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor strainTensor = new Tensor((Tensor) cv.get(SlfiCmMazarsLemaitre.STRAIN_TENSOR));
    double eqvs = (Double) cv.get(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs != 0) {
      n = new Tensor(strainTensor.scale(1.0 / eqvs));
    } else {
      n = new Tensor(2);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMazarsLemaitre.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * @param strainTensor strain
   * @return eqv strain
   */
  protected double getEquivalentStrain(Tensor strainTensor) {
    Tensor eqvs = new Tensor(strainTensor.ijdotij(strainTensor));
    double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
    return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);

    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    double eqvs = this.getEquivalentStrain(strainTensor);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    cv.put(SlfiCmMazarsLemaitre.STRAIN_TENSOR, strainTensor);
    cv.put(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMazarsLemaitre.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMazarsLemaitre.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMazarsLemaitre.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMazarsLemaitre.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazarsLemaitre.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazarsLemaitre.SDAMAGE);

    double k0 = ((MazarsLemaitreMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMazarsLemaitre.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazarsLemaitre.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazarsLemaitre.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      System.out.println("Loading/Unloading default case: SLFICMMazarsLemaitre");
      curSDamage = ((MazarsLemaitreMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((MazarsLemaitreMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMazarsLemaitre.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazarsLemaitre.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazarsLemaitre.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 5;
  }

  @Override
  public int getNumberOfVariables() {
    return 9;
  }

  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN; //"EquivalentStrain";
    labels[1] = SlfiCmMazarsLemaitre.SDAMAGE; //"Damage";
    labels[2] = SlfiCmMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL; //"HardeningSofteningPotential";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMazarsLemaitre.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMazarsLemaitre.TDAMAGE, new Double(0.0));

    previous.put(SlfiCmMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    previous.put(SlfiCmMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
    double k0 = ((MazarsLemaitreMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmMazarsLemaitre.KAPPA, k0);

    cv.put(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMazarsLemaitre.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMazarsLemaitre.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmMazarsLemaitre.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMazarsLemaitre.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMazarsLemaitre.KAPPA, k0);

    cv.put(SlfiCmMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN, cv.get(SlfiCmMazarsLemaitre.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMazarsLemaitre.SDAMAGE, cv.get(SlfiCmMazarsLemaitre.SDAMAGE));
    previous.put(SlfiCmMazarsLemaitre.TDAMAGE, cv.get(SlfiCmMazarsLemaitre.TDAMAGE));
    previous.put(SlfiCmMazarsLemaitre.LOADING_FUNCTION, cv.get(SlfiCmMazarsLemaitre.LOADING_FUNCTION));
    previous.put(SlfiCmMazarsLemaitre.KAPPA, cv.get(SlfiCmMazarsLemaitre.KAPPA));
  }

}