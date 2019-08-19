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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a constitutive model for crack.
 * 
 * @author Samuel Silva Penna
 * @since 06/12/2018
 */
public class SlfiCmCrackModelTensionLimitFilter extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String STRESS_TENSOR = "STRESS_TENSOR";

  public static final String LOCAL_STRAIN_TENSOR = "LOCAL_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";

  /** Constructs this Constitutive Model. */
  public SlfiCmCrackModelTensionLimitFilter() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR)));
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(mat.getPs()));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR)));
    Tensor stressTensor = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    double eqvs = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN);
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
    double dwdk = ((Double) cv.get(SlfiCmCrackModelTensionLimitFilter.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * getEquivalentStrain.
   * 
   * @param strainTensor strain
   * @param am am
   * @param mat mat
   * @return eqv strain
   */
  protected double getEquivalentStrain(IVector epsilonLocal, AnalysisModel am, Material mat) {
    // componente ehn calculada no elemento de interface e representa a
    // deformacao na direcao de h do elemento de interface
    double value = epsilonLocal.getElement(1);
    if (value < 0) {
      value = 0.0;
    }
    return value;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    // este vetor de deformaacoes calculado no elemento de interface e guardado
    // no mapa das variáveis constitutivas.
    cv.put("CRACK_LOCAL_STRAINS", (IVector) cv.get("LOCAL_STRAINS"));

    IVector epsilonLocal = (IVector) cv.get("CRACK_LOCAL_STRAINS");

    double eqvs = this.getEquivalentStrain(epsilonLocal, am, mat);
    cv.put(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmCrackModelTensionLimitFilter.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmCrackModelTensionLimitFilter.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmCrackModelTensionLimitFilter.KAPPA, preMaxStrain);
    }

    this.unLoadLaw(e, am, mat, cv, previous);

    //double d = (double) cv.get(SlfiCmCrackModelTensionLimitFilter.SDAMAGE);

    IMatrix transformation = (IMatrix) cv.get("ELEMENT_TRANSFORMATION_MATRIX");
    IVector epsilonGlobal = transformation.mul(epsilonLocal);
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(epsilonGlobal));
    Tensor stress = new Tensor(2);
    stress = this.getSecantTensor(am, mat, cv).ijkldotkl(strain);
    cv.put(SlfiCmCrackModelTensionLimitFilter.STRESS_TENSOR, stress);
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
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmCrackModelTensionLimitFilter.SDAMAGE);

    double k0 = ((DamageableMaterial) mat).getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.KAPPA);
    double kprev = (Double) previous.get(SlfiCmCrackModelTensionLimitFilter.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = ((DamageableMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      curSDamage = ((DamageableMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curEqvStrain);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = 0.0;
    } else {
      curSDamage = ((DamageableMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION, f);
    cv.put(SlfiCmCrackModelTensionLimitFilter.SDAMAGE, curSDamage);
    cv.put(SlfiCmCrackModelTensionLimitFilter.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL);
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

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmCrackModelTensionLimitFilter.SDAMAGE, 0.0);
    previous.put(SlfiCmCrackModelTensionLimitFilter.TDAMAGE, 0.0);
    Tensor strp = new Tensor(2);
    previous.put(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR, strp);

    previous.put(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION, 0.0);
    double k0 = ((DamageableMaterial) mat).getDamageLaw().getKappa0();
    previous.put(SlfiCmCrackModelTensionLimitFilter.KAPPA, k0);

    cv.put(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmCrackModelTensionLimitFilter.SDAMAGE, 0.0);
    cv.put(SlfiCmCrackModelTensionLimitFilter.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2);
    cv.put(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR, strcv);

    cv.put(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmCrackModelTensionLimitFilter.KAPPA, k0);

    cv.put(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN, cv.get(SlfiCmCrackModelTensionLimitFilter.EQUIVALENT_STRAIN));
    previous.put(SlfiCmCrackModelTensionLimitFilter.SDAMAGE, cv.get(SlfiCmCrackModelTensionLimitFilter.SDAMAGE));
    previous.put(SlfiCmCrackModelTensionLimitFilter.TDAMAGE, cv.get(SlfiCmCrackModelTensionLimitFilter.TDAMAGE));
    previous.put(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR, cv.get(SlfiCmCrackModelTensionLimitFilter.STRAIN_TENSOR));
    previous.put(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION, cv.get(SlfiCmCrackModelTensionLimitFilter.LOADING_FUNCTION));
    previous.put(SlfiCmCrackModelTensionLimitFilter.KAPPA, cv.get(SlfiCmCrackModelTensionLimitFilter.KAPPA));

    previous.put(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmCrackModelTensionLimitFilter.HARDENING_SOFTENING_POTENTIAL));
  }

}