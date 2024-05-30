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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicromorphicMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing an isotropic Mazars-Lemaitre constitutive model for a micromorphic continuum.
 * @author Pamela Nogueira
 * @since July 2015
 */
public class SlfiCmMicromorphicMazarsLemaitre extends IsotropicConstitutiveModelFilter implements Serializable {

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
  public SlfiCmMicromorphicMazarsLemaitre() {

  }

  @Override
  public Tensor getInelasticPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedElasticTensor = this.getElasticTensor(am, mat, cv);
    Tensor generalizedStrainTensor = new Tensor(((Tensor) cv.get(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR)));
    Tensor m = new Tensor(generalizedElasticTensor.ijkldotkl(generalizedStrainTensor));
    m.scale(-1.0);
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor generalizedStrainTensor = new Tensor((Tensor) cv.get(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR));
    double eqvs = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN);
    Tensor n;
    if (eqvs > 0) {
      n = new Tensor(generalizedStrainTensor.scale(1.0 / eqvs));

    } else {
      n = new Tensor(2, 9);
    }
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * Evaluates and returns the equivalent strain.
   * @param generalizedStrainTensor the generalized strain tensor
   * @return eqv the equivalent strain
   */
  private double getEquivalentStrain(Tensor generalizedStrainTensor) {

    /*
     * For the Mazars-Lemaitre model extended to the micromorphic continuum we refer to the following equivalent strain
     * eq = sqrt(epsilon_ij epsilon_ij + e_ij e_ij + gamma_ijk gamma_ijk)
     */

//    Tensor eqvs = new Tensor(generalizedStrainTensor.ijdotij(generalizedStrainTensor));
//    double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
//    return value;
    
    
    /* 
     * TEST
     * eq = sqrt(epsilon_ij epsilon_ij + e_ij e_ij)
     */
    int [] initial = {1,1};
    int [] end = {6,6};
    Tensor generalizedStrainTensorCropped = generalizedStrainTensor.getSubTensor(initial,end);
    
    Tensor eqvs = new Tensor(generalizedStrainTensorCropped.ijdotij(generalizedStrainTensorCropped));
    double value = Math.sqrt(eqvs.getTensor().getElement(0, 0));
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
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {

    // The generalized strain tensor of the micromorphic continuum
    Tensor generalizedStrainTensor = new Tensor(2, 9);

    generalizedStrainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    double eqvs = this.getEquivalentStrain(generalizedStrainTensor);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, generalizedStrainTensor);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN, eqvs);

    // Persist the hardening softening potential
    Tensor aux = this.getHardeningSofteningPotential(am, mat, cv);
    double hspot = aux.getValue();
    cv.put(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, hspot);

    // Computing the historical variable.
    double preMaxStrain = (Double) previous.get(SlfiCmMicromorphicMazarsLemaitre.KAPPA);
    if (preMaxStrain <= eqvs) {
      cv.put(SlfiCmMicromorphicMazarsLemaitre.KAPPA, eqvs);
    } else {
      cv.put(SlfiCmMicromorphicMazarsLemaitre.KAPPA, preMaxStrain);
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
    double curEqvStrain = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE);

    double k0 =  mat.getDamageLaw().getKappa0();
    double kcur = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMicromorphicMazarsLemaitre.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION));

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
      System.out.println("Loading/Unloading default case: SLFICM_Micromorphic_MazarsLemaitre");
      curSDamage = ((DamageableMaterial) mat).getDamage(curEqvStrain);
      curTDamage = ((DamageableMaterial) mat).getInelasticModulus(curEqvStrain);
    }

    cv.put(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION, f);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE, curSDamage);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE, curTDamage);

    double[] consVar = new double[3];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    consVar[2] = (Double) cv.get(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL);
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
    previous.put(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN, 0.0);
    previous.put(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE, 0.0);
    previous.put(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE, 0.0);
    Tensor strp = new Tensor(2, 9);
    previous.put(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, strp);
    
    previous.put(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, 0.0);

    previous.put(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION, 0.0);
    double k0 = mat.getDamageLaw().getKappa0();
    previous.put(SlfiCmMicromorphicMazarsLemaitre.KAPPA, k0);

    cv.put(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN, 0.0);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE, 0.0);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE, 0.0);
    Tensor strcv = new Tensor(2, 9);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, strcv);

    cv.put(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION, 0.0);
    cv.put(SlfiCmMicromorphicMazarsLemaitre.KAPPA, k0);

    cv.put(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, 0.0);

    cv.put(Degeneration.IVAR, new IVector(am.getNumberOfInternalVariables()));
    cv.put(Degeneration.DIVAR, new IVector(am.getNumberOfDualInternalVariables()));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(this.getConstitutiveVariablesLabels().length));
    
    if (mat instanceof MazarsLemaitreMicromorphicMaterial) {
      Tensor elasticTensor = new Tensor(am.getDualInternalVariablesOperatorTensor(am.getDualInternalVariablesOperator(mat.getPs())));     
      cv.put(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_ELASTIC_TENSOR, elasticTensor);      
    }
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN, cv.get(SlfiCmMicromorphicMazarsLemaitre.EQUIVALENT_STRAIN));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE, cv.get(SlfiCmMicromorphicMazarsLemaitre.SDAMAGE));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE, cv.get(SlfiCmMicromorphicMazarsLemaitre.TDAMAGE));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR, cv.get(SlfiCmMicromorphicMazarsLemaitre.GENERALIZED_STRAIN_TENSOR));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION, cv.get(SlfiCmMicromorphicMazarsLemaitre.LOADING_FUNCTION));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.KAPPA, cv.get(SlfiCmMicromorphicMazarsLemaitre.KAPPA));
    previous.put(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL, cv.get(SlfiCmMicromorphicMazarsLemaitre.HARDENING_SOFTENING_POTENTIAL));
  }

}