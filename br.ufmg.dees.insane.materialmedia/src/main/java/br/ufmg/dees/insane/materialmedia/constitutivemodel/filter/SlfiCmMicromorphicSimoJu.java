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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicromorphicMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing the extension of the scalar Simo-Ju's constitutive model to the micromorphic continuum theory.
 * @author Pamela Nogueira
 * @since may 2020
 */
public class SlfiCmMicromorphicSimoJu extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The equivalent measure of deformation.
   */
  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  /**
   * The generalized strain tensor of the micromorphic continuum.
   */
  public static final String GENERALIZED_STRAIN_TENSOR = "GENERALIZED_STRAIN_TENSOR";

  public static final String HARDENING_SOFTENING_POTENTIAL = "HARDENING_SOFTENING_POTENTIAL";
  
  /**
   * The generalized elastic tensor of the micromorphic continuum.
   */
  public static final String GENERALIZED_ELASTIC_TENSOR = "GENERALIZED_ELASTIC_TENSOR";

  /** Constructs this Constitutive Model. */
  public SlfiCmMicromorphicSimoJu() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR)));
    Tensor generalizedStressTensor = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    double eqvs = (Double) cv.get(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(generalizedStressTensor);
      n.scale(1.0 / eqvs);

    } else {
      n = new Tensor(2, 9);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicromorphicSimoJu.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * Evaluates and returns the equivalent strain.
   * @param generalizedStrainTensor the generalized strain tensor
   * @param am the analysis model
   * @param mat the material
   * @param cv the constitutive variables
   * @return
   */
  protected double getEquivalentStrain(Tensor generalizedStrainTensor, AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = this.getElasticTensor(am, mat, cv);    
    Tensor aux = generalizedStrainTensor.ijdotij(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    double value = Math.sqrt(aux.getTensor().getElement(0, 0));
    return value;
  }
  
  @Override
  public Tensor getElasticTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticOperator = new Tensor((Tensor) cv.get(GENERALIZED_ELASTIC_TENSOR));
    return elasticOperator;
  }
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor((Tensor) cv.get(GENERALIZED_ELASTIC_TENSOR));
    double damage = (Double) cv.get(IsotropicConstitutiveModelFilter.SDAMAGE);
    Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
    return secantTensor;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor generalizedStrainTensor = new Tensor(2, 9);
    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor, am, mat, cv);
    cv.put(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicromorphicSimoJu.KAPPA);
    double curEqvS = eqvs;
    if (preMaxStrain <= curEqvS) {
      cv.put(SlfiCmMicromorphicSimoJu.KAPPA, curEqvS);
    } else {
      cv.put(SlfiCmMicromorphicSimoJu.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMicromorphicSimoJu.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicromorphicSimoJu.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicromorphicSimoJu.SDAMAGE);

    double k0 = mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMicromorphicSimoJu.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicromorphicSimoJu.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION));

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

    cv.put(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicromorphicSimoJu.SDAMAGE, curSDamage);
    cv.put(SlfiCmMicromorphicSimoJu.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL);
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
    String[] labels = new String[4];
    labels[0] = "EquivalentStrain";
    labels[1] = "Damage";
    labels[2] = "HardeningSofteningPotential";
    labels[3] = "GeneralizedElasticTensor";
    return labels;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfiCmMicromorphicSimoJu.SDAMAGE, new Double(0.0));
    previous.put(SlfiCmMicromorphicSimoJu.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2, 9);
    previous.put(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR, strp);

    previous.put(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0)); 

    previous.put(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION, new Double(0.0));
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmMicromorphicSimoJu.KAPPA, k0);

    cv.put(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfiCmMicromorphicSimoJu.SDAMAGE, new Double(0.0));
    cv.put(SlfiCmMicromorphicSimoJu.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2, 9);
    cv.put(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfiCmMicromorphicSimoJu.KAPPA, k0);

    cv.put(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL, new Double(0.0));

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
      
    if (mat instanceof SimoJuMicromorphicMaterial) {
      Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(am.getDualInternalVariablesOperator(mat.getPs())));     
      cv.put(SlfiCmMicromorphicSimoJu.GENERALIZED_ELASTIC_TENSOR, elasticTensor);      
    }

  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN, cv.get(SlfiCmMicromorphicSimoJu.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicromorphicSimoJu.SDAMAGE, cv.get(SlfiCmMicromorphicSimoJu.SDAMAGE));
    previous.put(SlfiCmMicromorphicSimoJu.TDAMAGE, cv.get(SlfiCmMicromorphicSimoJu.TDAMAGE));
    previous.put(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicromorphicSimoJu.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION, cv.get(SlfiCmMicromorphicSimoJu.LOADING_FUNCTION));
    previous.put(SlfiCmMicromorphicSimoJu.KAPPA, cv.get(SlfiCmMicromorphicSimoJu.KAPPA));

    previous.put(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMicromorphicSimoJu.HARDENING_SOFTENING_POTENTIAL));
  }

}