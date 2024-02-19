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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.compoundfilter.UnifiedConstitutiveModelCompoundFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensor;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensorDarwinPecknoldAlternative;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensorPitangueiraAlternative;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensorPrincipalDirections;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensorPrincipalDirectionsAlternative;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.damageeffecttensors.DamageEffectTensorVoyiadjis;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.equivalentstrain.DeVreeEquivalentStrain;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.equivalentstrain.MazarsEquivalentStrain;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.PrincipalStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.RankineCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.TrescaCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.failurecriterion.strength.VonMisesCriterion;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfiCmBiDissipativeDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfiCmVolumetricDamageKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfiCmVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfiCmVolumetricDeviatoricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressCrackCsdaFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilterCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScSolidFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmReissnerMindlinPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScSolidFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterRotationalSmearedCracking;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterRotationalSmearedCrackingAlternative;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterSmearedCracking;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterSmearedCrackingAlternative;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmTensorialDamageFilterSmearedCrackingCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmThemodynamicalForceDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfCmBrittleCrackFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfepCmUnidimensionalPlasticity;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfgiCmDeviatoricVolumetricMicroPolarMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmBimodularPrincipalStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmDeVreeCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmIfiDamage;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmKPlateSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmLemaitreChabocheCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMaterialPointLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazarsCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazarsDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMazarsMisesDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicromorphicMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicromorphicSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarDeVreeB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarMazarsA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarMazarsB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmMicropolarSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmModifiedMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmModifiedMazarsDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmRmPlateSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazarsCrackCsda;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMazarsCyclic;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMicropolarMazarsA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSiDamageMicropolarMazarsB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmSimoJuCrackCsda;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfmmLeukartRamm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmMicropolarOrthotropicDamageFilterA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmMicropolarOrthotropicDamageFilterB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmPseudoRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSoDamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSpaceFrameFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmDruckerPragerMixH;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmFsVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmMaterialPointVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmMicropolarVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmMohrCoulomb;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmOttosen;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmTresca;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVMisesMixHardening;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesPhaseField;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesStaggeredMiehePhaseField;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesStaggeredPhaseField;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesStggAmorPhaseFieldYin2020;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesStggPhaseFieldYin2020;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MlfiCmNonLocalVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MlfoCmNonLocalRotationalScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalBimodularPrincipalStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalDamageJ2;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalSiDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfiCmNonLocalSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SlfoCmNonLocalSoDamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield.IsotropicConstitutiveModelPhaseFieldFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield.MieheConstitutiveModelPhaseFieldFilter;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.EquivalentStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.JuVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.LemaitreVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.MazarsVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.SimoJuVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.ThermodynamicVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.equivalentstrain.VreeVdEquivStrain;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a Constitutive Model.
 * 
 * @author Marcos Fonseca, Roque Pitangueira, Samuel Penna, Anderson Wolenski
 * @since 04/05/2005
 * @version 14/12/2012, last modified December 2012
 */
public abstract class ConstitutiveModel {

  /**
   * Mounts the constitutive matrix for the non-informed internal variable.
   * 
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The constitutive matrix for the non-informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountC(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the constitutive matrix for the non-informed internal variable.
   * 
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The constitutive matrix for the non-informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountC(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the tangent constitutive matrix for the informed internal variable.
   * 
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive matrix for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the tangent constitutive matrix for the informed internal variable.
   * 
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with the previous constitutive variables
   * @return The tangent constitutive matrix for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the tangent constitutive tensor for the informed internal variable.
   * 
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The tangent constitutive tensor for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the secant constitutive matrix for the informed internal variable.
   * 
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The secant constitutive matrix for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the secant constitutive matrix for the informed internal variable.
   * 
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The secant constitutive matrix for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IMatrix mountCs(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the secant constitutive tensor for the informed internal variable.
   * 
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @return The secant constitutive tensor for the informed internal variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public Tensor mountCsTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the matrix of the dual internal variable for the informed internal
   * variable.
   * 
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @return The matrix of the dual internal variable for the informed internal
   *         variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Mounts the matrix of the dual internal variable for the informed internal
   * variable.
   * 
   * @param e A vector representing the material point internal variable.
   * @param cpm The continuous point model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous a HashMap with the previous constitutive variables
   * @return The matrix of the dual internal variable for the informed internal
   *         variable.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the
   *           execution when runned by web Service - substitution of
   *           system.exit)
   */
  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Checks the AnalysisModel of the constitutiveModel owner.
   * 
   * @param am The AnalysisModel to check.
   * @throws AnalysisModelNotValid To prevent an invalid AnalysisModel for the
   *           ConstitutiveModel
   */
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Checks the the ContinuousPointModel of the constitutiveModel owner.
   * 
   * @param cpm The ContinuousPointModel to check.
   * @throws ContinuousPointModelNotValid To prevent an invalid
   *           ContinuousPointModel for the ConstitutiveModel
   */
  public void check(ContinuousPointModel cpm) throws ContinuousPointModelNotValid {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Checks the the material of the constitutiveModel owner.
   * 
   * @param mat The material to check
   * @throws MaterialNotValid To prevent a invalid Material for the
   *           ConstitutiveModel
   */
  public abstract void check(Material mat) throws MaterialNotValid;

  /**
   * Returns the label of this ConstitutiveModel.
   * 
   * @return Returns the label.
   */
  public abstract String getLabel();

  /**
   * The constitutive model updates the state of its owner's variables.
   * 
   * @param previous A map with the previous constitutive variables
   * @param cv A map with the real constitutive variables
   */
  public abstract void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv);

  /**
   * Inits the state of the constitutiveModel owner's variables map.
   * 
   * @param previous A map with the previous constitutive variables
   * @param cv A map with the real constitutive variables
   * @param am A AnalysisModel
   * @param mat A Material
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Inits the state of the constitutiveModel owner's variables map.
   * 
   * @param previous A map with the previous constitutive variables
   * @param cv A map with the real constitutive variables
   * @param cpm A Continuous Point Model
   * @param mat A Material
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    throw new UnsupportedOperationException("Constitutive model not valid!");
  }

  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    throw new UnsupportedOperationException("There are none Constitutive Variable to Persiste!");
  }
  
  /**
   * Returns the constitutive variables labels.
   * 
   * @return Returns the constitutive variables labels.
   */
  public String[] getDamageVariablesLabels() {
    throw new UnsupportedOperationException("There are none Constitutive Variable to Persiste!");
  }

  /**
   * Returns the number of real variables of this ConstitutiveModel.
   * 
   * @return Returns the number of real variables.
   */
  public abstract int getNumberOfVariables();

  /**
   * Returns the number of previous variables of this ConstitutiveModel.
   * 
   * @return Returns the number of previous variables.
   */
  public abstract int getNumberOfPreviousVariables();

  /**
   * Checks if an given analysisModel is combinable with this constitutive
   * model.
   * 
   * @param a The analysis model to be checked.
   * @return Returns true if the analysis model is combinable with this
   *         constitutive model.
   */
  public abstract boolean isCombinable(AnalysisModel a);

  /**
   * Generates a list of the constitutive models that combine with a given
   * analysis model.
   * 
   * @param am The given analysis model
   * @return An array with the constitutive models that combine with the given
   *         analysis model
   */
  public static ArrayList<ConstitutiveModel> getCombinables(AnalysisModel am) {
    ArrayList<ConstitutiveModel> constitutiveModelList = new ArrayList<ConstitutiveModel>();
    ArrayList<ConstitutiveModel> all = ConstitutiveModel.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      ConstitutiveModel cm = all.get(i);
      if (cm.isCombinable(am)) {
        constitutiveModelList.add(cm);
      }
    }
    return constitutiveModelList;
  }

  /**
   * Returns a list with all instanciable constitutive models.
   * 
   * @return A list with all instanciable constitutive models.
   */
  public static ArrayList<ConstitutiveModel> getInstanciables() {
    ArrayList<ConstitutiveModel> icms = new ArrayList<ConstitutiveModel>();
    icms.add(new LinearElasticConstModel());
    icms.add(new MicroplaneConstModelLeukartVree());
    icms.add(new MicroplaneConstModelLeukartSimo());
    icms.add(new MicroplaneConstModelOzbolt());
    icms.add(new NeoHookeanConstModel());
    icms.add(new OnePointConstModel());
    icms.add(new PolarVonMisesConstModel());
    icms.add(new VonMisesConstModel());
    return icms;
  }

  /**
   * This method is a factory of the Constitutive Model.
   * 
   * @param constModel The label of the constitutive model.
   * @param anlModel The label of the analysis model. Some constitutive models
   *          needs informations of the analysis model to be created.
   * @return the filter.
   */
  public static ConstitutiveModel createInstance(String constModel, String anlModel) {
    // Creating a instance of a constitutive model.
    ConstitutiveModel cm = null;
    if (LinearElasticConstModel.class.getSimpleName().equals(constModel)) {
      cm = new LinearElasticConstModel();
    }
    if (constModel.equals("CohesiveCrackUnidimensionalConstitutiveModel")) {
      cm = new CohesiveCrackUnidimensionalConstitutiveModel();
      ((CohesiveCrackUnidimensionalConstitutiveModel) cm).setLabel("CohesiveCrackUnidimensionalConstitutiveModel");
    }
    if (constModel.equals("BrittleCrackConstModel_PrincipalStress")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_PrincipalStress");
      ((BrittleCrackConstModel) cm).setCriterion(new PrincipalStress());
    }
    if (constModel.equals("BrittleCrackConstModel_VonMises")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_VonMises");
      ((BrittleCrackConstModel) cm).setCriterion(new VonMisesCriterion());
    }
    if (constModel.equals("BrittleCrackConstModel_Tresca")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_Tresca");
      ((BrittleCrackConstModel) cm).setCriterion(new TrescaCriterion());
    }
    if (constModel.equals("BrittleCrackConstModel_Rankine")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_Rankine");
      ((BrittleCrackConstModel) cm).setCriterion(new RankineCriterion());
    }
    if (constModel.equals("BrittleCrackConstModel_DeVree")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_DeVree");
      ((BrittleCrackConstModel) cm).setCriterion(new DeVreeEquivalentStrain());
    }
    if (constModel.equals("BrittleCrackConstModel_Mazars")) {
      cm = new BrittleCrackConstModel();
      ((BrittleCrackConstModel) cm).setLabel("BrittleCrackConstModel_Mazars");
      ((BrittleCrackConstModel) cm).setCriterion(new MazarsEquivalentStrain());
    }
    if (LinearHeatTransferConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new LinearHeatTransferConstitutiveModel();
    }
    if (ContactConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModel();
    }
    if (ContactConstitutiveModelDe.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModelDe();
    }
    if (ContactConstitutiveModelDi.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModelDi();
    }
    if (VonMisesConstModel.class.getSimpleName().equals(constModel)) {
      cm = new VonMisesConstModel();
    }
    if (PolarVonMisesConstModel.class.getSimpleName().equals(constModel)) {
      cm = new PolarVonMisesConstModel();
    }
    if (ScfdTangentEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new ScfdTangentEquilibrium();
    }
    if (ScfdSecantEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new ScfdSecantEquilibrium();
    }
    if (ScrdTangentEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new ScrdTangentEquilibrium();
    }
    if (ScrdSecantEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new ScrdSecantEquilibrium();
    }
    if (SoRotationalDamage.class.getSimpleName().equals(constModel)) {
      cm = new SoRotationalDamage();
    }
    if (SoFixedDamage.class.getSimpleName().equals(constModel)) {
      cm = new SoFixedDamage();
    }
    if (SiDamage.class.getSimpleName().equals(constModel)) {
      cm = new SiDamage();
    }

    if (SiDamage2.class.getSimpleName().equals(constModel)) {
      cm = new SiDamage2();
    }

    if (StgPfIsotropicConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfIsotropicConstModel();
    }
    if (StgPfIsotropicConstModelKappa0.class.getSimpleName().equals(constModel)) {
      cm = new StgPfIsotropicConstModelKappa0();
    }
    if (StgPfMieheConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfMieheConstModel();
    }
    if (StgPfLancioniConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfLancioniConstModel();
    }
    if (StgPfAmorConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfAmorConstModel();
    }
    if (MonPfIsotropicConstModel.class.getSimpleName().equals(constModel)) {
      cm = new MonPfIsotropicConstModel();
    }
    if (StgPfIsotropicConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfIsotropicConstModel();
    }
    if (StgPfIsotropicConstModelKappa0.class.getSimpleName().equals(constModel)) {
      cm = new StgPfIsotropicConstModelKappa0();
    }
    if (StgPfMieheConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfMieheConstModel();
    }
    if (StgPfLancioniConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfLancioniConstModel();
    }
    if (StgPfAmorConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfAmorConstModel();
    }
    if (StgPfWu2018ConstModel.class.getSimpleName().equals(constModel)) {
      cm = new StgPfWu2018ConstModel();
    }

    if (MomentCurvatureConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new MomentCurvatureConstitutiveModel();
    }
    
    
    if (constModel.equals("SlfCmBrittleCrack_NL_SODamage_DeBorst")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfCmBrittleCrack_NL_SODamage_DeBorst");
      
      SlfCmBrittleCrackFilter filter = new SlfCmBrittleCrackFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      SlfoCmNonLocalSoDamageDeBorstFilter filter2 = new SlfoCmNonLocalSoDamageDeBorstFilter();
      filter.setDamageFilter(filter2);
     
    }
    if (constModel.equals("SlfCmBrittleCrack_NL_SIDamage_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfCmBrittleCrack_NL_SIDamage_Mazars");
      
      SlfCmBrittleCrackFilter filter = new SlfCmBrittleCrackFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      SlfiCmNonLocalSiDamageMazars filter2 = new SlfiCmNonLocalSiDamageMazars();
      filter.setDamageFilter(filter2);
    }
    if (NeoHookeanConstModel.class.getSimpleName().equals(constModel)) {
      cm = new NeoHookeanConstModel();
    }
    
    //Damage with Phase-Field Constitutive Model --> this must be more general (for any damage model)
    //Livia Ramos 2020-2021 
    if (constModel.equals("UcmSlfDamageStggPhaseFieldSiMazarsPfIsotropic")) {
    	//creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("UcmSlfDamageStggPhaseFieldSiMazarsPfIsotropic");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmSiDamageMazars filter = new SlfiCmSiDamageMazars();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      IsotropicConstitutiveModelPhaseFieldFilter filterPhaseField = new IsotropicConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    
    if (constModel.equals("UcmSlfDamageStggPhaseFieldSiMazarsPfMiehe")) {
    	//creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("UcmSlfDamageStggPhaseFieldSiMazarsPfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmSiDamageMazars filter = new SlfiCmSiDamageMazars();//how this can be more general?
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    
    
    if (constModel.equals("UcmSlfDamageStggPhaseFieldDeBorstPfIsotropic")) {
    	//creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("UcmSlfDamageStggPhaseFieldDeBorstPfIsotropic");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmSoDamageDeBorstFilter();//how this can be more general?
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      IsotropicConstitutiveModelPhaseFieldFilter filterPhaseField = new IsotropicConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("UcmSlfDamageStggPhaseFieldDeBorstPfMiehe")) {
    	//creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("UcmSlfDamageStggPhaseFieldDeBorstPfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmSoDamageDeBorstFilter();//how this can be more general?
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    
    if (constModel.equals("SLFICM_SIDamage_DeVree_PfMiehe")) {
    	//creating the constitutive model
        cm = new UcmSlfDamageStggPhaseField();
        ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_DeVree_PfMiehe");
        //creating the composite filter
        UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
        //setting the composite filter inside the constitutive model
        ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
        //creating the traditional filter
        SlfiCmDeVree filter = new SlfiCmDeVree();
        //setting the traditional filter inside the constitutive model
        ((UnifiedConstitutiveModel) cm).setFilter(filter);
        //creating the phase field filter
        MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new MieheConstitutiveModelPhaseFieldFilter();
        //setting the phase field filter inside the constitutive model
        ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
        //setting the traditional filter inside the composite filter
        compositeFilter.setFilter(filter);      
        //setting the phase field filter inside the composite filter
        compositeFilter.setFilterPf(filterPhaseField);
      }
    if ((constModel).equals("MLFOCM_SCM_FD_PS_PF_Miehe")) {
    		//creating the constitutive model
          cm = new UcmMlfDamageStggPhaseField();
          ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_PS_PF_Miehe");
          UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
          //setting the composite filter inside the constitutive model
          ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
          //creating the traditional filter
          MlfoCmFixedScPlaneStressFilter filter = new MlfoCmFixedScPlaneStressFilter();
        //setting the traditional filter inside the constitutive model
          ((UnifiedConstitutiveModel) cm).setFilter(filter);
          //creating the phase field filter
          MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new MieheConstitutiveModelPhaseFieldFilter();
          //setting the phase field filter inside the constitutive model
          ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
          //setting the traditional filter inside the composite filter
          compositeFilter.setFilter(filter);      
          //setting the phase field filter inside the composite filter
          compositeFilter.setFilterPf(filterPhaseField);
        }
    //Associated constitutive models (Nonlocal damage + Phase-field)
    if (constModel.equals("MLFICM_Volumetric_DamageModel_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_DamageModel_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      MlfiCmVolumetricDamageModelFilter filter = new MlfiCmVolumetricDamageModelFilter();//how this can be more general?
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }   
    if (constModel.equals("MLFICM_NonLocal_Volumetric_DamageModel_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_NonLocal_Volumetric_DamageModel_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      MlfiCmNonLocalVolumetricDamageModelFilter filter = new MlfiCmNonLocalVolumetricDamageModelFilter();//how this can be more general?
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("MLFOCM_SCM_RD_NonLocal_PlaneStress_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD_NonLocal_PlaneStress_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      MlfoCmNonLocalRotationalScPlaneStressFilter filter = new MlfoCmNonLocalRotationalScPlaneStressFilter();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("MLFOCM_SCM_RD_NonLocal_PlaneStress_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD_NonLocal_PlaneStress_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      MlfoCmNonLocalRotationalScPlaneStressFilter filter = new MlfoCmNonLocalRotationalScPlaneStressFilter();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_DeVree_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_DeVree_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalDeVree filter = new SlfiCmNonLocalDeVree();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_Ju_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Ju_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalJu filter = new SlfiCmNonLocalJu();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_LemaitreChaboche_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_LemaitreChaboche_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalLemaitreChaboche filter = new SlfiCmNonLocalLemaitreChaboche();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_Mazars_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Mazars_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalMazars filter = new SlfiCmNonLocalMazars();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_MazarsLemaitre_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_MazarsLemaitre_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalMazarsLemaitre filter = new SlfiCmNonLocalMazarsLemaitre();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_Oliver_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Oliver_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalOliver filter = new SlfiCmNonLocalOliver();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_Mazars_PfIsotropic")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_Mazars_PfIsotropic");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalSiDamageMazars filter = new SlfiCmNonLocalSiDamageMazars();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      IsotropicConstitutiveModelPhaseFieldFilter filterPhaseField = new IsotropicConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_Mazars_PfIsotropic_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_Mazars_PfIsotropic_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalSiDamageMazars filter = new SlfiCmNonLocalSiDamageMazars();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFICM_NonLocal_SimoJu_PfMiehe")) {
      //creating the constitutive model
      cm = new UcmSlfDamageStggPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SimoJu_PfMiehe");
      //creating the composite filter
      UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
      //setting the composite filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
      //creating the traditional filter
      SlfiCmNonLocalSimoJu filter = new SlfiCmNonLocalSimoJu();
      //setting the traditional filter inside the constitutive model
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      //creating the phase field filter
      MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new  MieheConstitutiveModelPhaseFieldFilter();
      //setting the phase field filter inside the constitutive model
      ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
      //setting the traditional filter inside the composite filter
      compositeFilter.setFilter(filter);      
      //setting the phase field filter inside the composite filter
      compositeFilter.setFilterPf(filterPhaseField);
    }
    if (constModel.equals("SLFOCM_NonLocal_SODamage_DeBorst_PfIsotropic")) {
    //creating the constitutive model
    cm = new UcmSlfDamageStggPhaseField();
    ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_NonLocal_SODamage_DeBorst_PfIsotropic");
    //creating the composite filter
    UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
    //setting the composite filter inside the constitutive model
    ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
    //creating the traditional filter
    SlfoCmNonLocalSoDamageDeBorstFilter filter = new SlfoCmNonLocalSoDamageDeBorstFilter();//how this can be more general?
    //setting the traditional filter inside the constitutive model
    ((UnifiedConstitutiveModel) cm).setFilter(filter);
    //creating the phase field filter
    IsotropicConstitutiveModelPhaseFieldFilter filterPhaseField = new IsotropicConstitutiveModelPhaseFieldFilter();
    //setting the phase field filter inside the constitutive model
    ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
    //setting the traditional filter inside the composite filter
    compositeFilter.setFilter(filter);      
    //setting the phase field filter inside the composite filter
    compositeFilter.setFilterPf(filterPhaseField);
  }
  if (constModel.equals("SLFOCM_NonLocal_SODamage_DeBorst_PfMiehe")) {
    //creating the constitutive model
    cm = new UcmSlfDamageStggPhaseField();
    ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_NonLocal_SODamage_DeBorst_PfMiehe");
    //creating the composite filter
    UnifiedConstitutiveModelCompoundFilter compositeFilter = new UnifiedConstitutiveModelCompoundFilter();
    //setting the composite filter inside the constitutive model
    ((UnifiedCompoundConstitutiveModel) cm).setCompositeFilter(compositeFilter);
    //creating the traditional filter
    SlfoCmNonLocalSoDamageDeBorstFilter filter = new SlfoCmNonLocalSoDamageDeBorstFilter();//how this can be more general?
    //setting the traditional filter inside the constitutive model
    ((UnifiedConstitutiveModel) cm).setFilter(filter);
    //creating the phase field filter
    MieheConstitutiveModelPhaseFieldFilter filterPhaseField = new MieheConstitutiveModelPhaseFieldFilter();
    //setting the phase field filter inside the constitutive model
    ((UnifiedCompoundConstitutiveModel) cm).setFilterPf(filterPhaseField);
    //setting the traditional filter inside the composite filter
    compositeFilter.setFilter(filter);      
    //setting the phase field filter inside the composite filter
    compositeFilter.setFilterPf(filterPhaseField);
  }
    
    if (constModel.equals("SlfCmBrittleCrack_NL_deVree")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfCmBrittleCrack_NL_deVree");
      
      SlfCmBrittleCrackFilter filter = new SlfCmBrittleCrackFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      SlfiCmDeVree filter2 = new SlfiCmNonLocalDeVree();
      filter.setDamageFilter(filter2);
    }
    
    if (constModel.equals("SlfCmBrittleCrack_NL_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfCmBrittleCrack_NL_Mazars");
      
      SlfCmBrittleCrackFilter filter = new SlfCmBrittleCrackFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      SlfiCmMazars filter2 = new SlfiCmNonLocalMazars();
      filter.setDamageFilter(filter2);
    }
    
    
    // SLFICM: Single Loading Function Isotropic Constitutive Model
    // SLFGICM: Single Loading Function Generali Isotropic Constitutive Model
    // MLFOCM: Multiple Loading Function Orthotropic Constitutive Model
    // SLFMM: Single Loading Function Microplane Model
    if (constModel.equals("SLFICM_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Mazars");
      SlfiCmMazars filter = new SlfiCmMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Mazars_Cyclic")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Mazars_Cyclic");
      SlfiCmMazarsCyclic filter = new SlfiCmMazarsCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Modified_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Modified_Mazars");
      SlfiCmModifiedMazars filter = new SlfiCmModifiedMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Mazars_A")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Mazars_A");
      SlfiCmMicropolarMazarsA filter = new SlfiCmMicropolarMazarsA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Mazars_B")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Mazars_B");
      SlfiCmMicropolarMazarsB filter = new SlfiCmMicropolarMazarsB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Mazars");
      SlfiCmNonLocalMazars filter = new SlfiCmNonLocalMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_DeVree")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_DeVree");
      SlfiCmDeVree filter = new SlfiCmDeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_DeVree_Cyclic")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_DeVree_Cyclic");
      SlfiCmDeVreeCyclic filter = new SlfiCmDeVreeCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_DeVree")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_DeVree");
      SlfiCmNonLocalDeVree filter = new SlfiCmNonLocalDeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_DeVree")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_DeVree");
      SlfiCmMicropolarDeVree filter = new SlfiCmMicropolarDeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_DeVree_B")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_DeVree_B");
      SlfiCmMicropolarDeVreeB filter = new SlfiCmMicropolarDeVreeB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_LemaitreChaboche")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_LemaitreChaboche");
      SlfiCmLemaitreChaboche filter = new SlfiCmLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    // BRUNA BEGIN
    if (constModel.equals("SLFICM_SIDamage_LemaitreChaboche_Cyclic")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_LemaitreChaboche_Cyclic");
      SlfiCmLemaitreChabocheCyclic filter = new SlfiCmLemaitreChabocheCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    // BRUNA END
    if (constModel.equals("SLFICM_SIDamage_Micropolar_LemaitreChaboche")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_LemaitreChaboche");
      SlfiCmMicropolarLemaitreChaboche filter = new SlfiCmMicropolarLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_LemaitreChaboche")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_LemaitreChaboche");
      SlfiCmNonLocalLemaitreChaboche filter = new SlfiCmNonLocalLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_J2")) {
        cm = new UcmSingleLoadingFunction();
        ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_J2");
        SlfiCmNonLocalDamageJ2 filter = new SlfiCmNonLocalDamageJ2();
        ((UnifiedConstitutiveModel) cm).setFilter(filter);
      }
    if (constModel.equals("SLFICM_MazarsLemaitre")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsLemaitre");
      SlfiCmMazarsLemaitre filter = new SlfiCmMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_MazarsDruckerPrager")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsDruckerPrager");
      SlfiCmMazarsDruckerPrager filter = new SlfiCmMazarsDruckerPrager();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_ModifiedMazarsDruckerPrager")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_ModifiedMazarsDruckerPrager");
      SlfiCmModifiedMazarsDruckerPrager filter = new SlfiCmModifiedMazarsDruckerPrager();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_MazarsMisesDruckerPrager")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsMisesDruckerPrager");
      SlfiCmMazarsMisesDruckerPrager filter = new SlfiCmMazarsMisesDruckerPrager();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }

    if (constModel.equals("SLFICM_BimodularPrincipalStrains")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_BimodularPrincipalStrains");
      SlfiCmBimodularPrincipalStrainFilter filter = new SlfiCmBimodularPrincipalStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    
    if (constModel.equals("SLFICM_NonLocal_BimodularPrincipalStrains")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_BimodularPrincipalStrains");
      SlfiCmNonLocalBimodularPrincipalStrainFilter filter = new SlfiCmNonLocalBimodularPrincipalStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    
    if (constModel.equals("SLFICM_NonLocal_MazarsLemaitre")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_MazarsLemaitre");
      SlfiCmNonLocalMazarsLemaitre filter = new SlfiCmNonLocalMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_MazarsLemaitre")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_MazarsLemaitre");
      SlfiCmMicropolarMazarsLemaitre filter = new SlfiCmMicropolarMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micromorphic_MazarsLemaitre")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micromorphic_MazarsLemaitre");
      SlfiCmMicromorphicMazarsLemaitre filter = new SlfiCmMicromorphicMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SimoJu")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SimoJu");
      SlfiCmSimoJu filter = new SlfiCmSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SimoJu_CrackCSDA")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SimoJu_CrackCSDA");
      SlfiCmSimoJuCrackCsda filter = new SlfiCmSimoJuCrackCsda();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_SimoJu")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_SimoJu");
      SlfiCmMicropolarSimoJu filter = new SlfiCmMicropolarSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micromorphic_SimoJu")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micromorphic_SimoJu");
      SlfiCmMicromorphicSimoJu filter = new SlfiCmMicromorphicSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Oliver")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Oliver");
      SlfiCmOliver filter = new SlfiCmOliver();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SimoJu")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SimoJu");
      SlfiCmNonLocalSimoJu filter = new SlfiCmNonLocalSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Oliver")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Oliver");
      SlfiCmOliver filter = new SlfiCmNonLocalOliver();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFGICM_MixedDeviatoricVolumetricMicroPolarMazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFGICM_MixedDeviatoricVolumetricMicroPolarMazars");
      SlfgiCmDeviatoricVolumetricMicroPolarMazars filter = new SlfgiCmDeviatoricVolumetricMicroPolarMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Lemaitre")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Lemaitre");
      SlfepCmLemaitre filter = new SlfepCmLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_IFIDamage")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_IFIDamage");
      SlfiCmIfiDamage filter = new SlfiCmIfiDamage();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Ju")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Ju");
      SlfiCmJu filter = new SlfiCmJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Ju")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Ju");
      SlfiCmMicropolarJu filter = new SlfiCmMicropolarJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Ju")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Ju");
      SlfiCmNonLocalJu filter = new SlfiCmNonLocalJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars");
      SlfiCmSiDamageMazars filter = new SlfiCmSiDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Mazars_Cyclic")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars_Cyclic");
      SlfiCmSiDamageMazarsCyclic filter = new SlfiCmSiDamageMazarsCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Mazars_CrackCSDA")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars_CrackCSDA");
      SlfiCmSiDamageMazarsCrackCsda filter = new SlfiCmSiDamageMazarsCrackCsda();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_Mazars_A")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_Mazars_A");
      SlfiCmSiDamageMicropolarMazarsA filter = new SlfiCmSiDamageMicropolarMazarsA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_Mazars_B")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_Mazars_B");
      SlfiCmSiDamageMicropolarMazarsB filter = new SlfiCmSiDamageMicropolarMazarsB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_Mazars");
      SlfiCmNonLocalSiDamageMazars filter = new SlfiCmNonLocalSiDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_SODamage_DeBorst")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SODamage_DeBorst");
      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmSoDamageDeBorstFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_NonLocal_SODamage_DeBorst")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_NonLocal_SODamage_DeBorst");
      SlfoCmNonLocalSoDamageDeBorstFilter filter = new SlfoCmNonLocalSoDamageDeBorstFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
//    if (SlfoCmSoDamageDeBorstBrittleCrackFilter.class.getSimpleName().equals(constModel)) {
//      cm = new UcmSingleLoadingFunction();
//      ((UnifiedConstitutiveModel) cm).setLabel(SlfoCmSoDamageDeBorstBrittleCrackFilter.class.getSimpleName());
//      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmSoDamageDeBorstBrittleCrackFilter();
//      ((UnifiedConstitutiveModel) cm).setFilter(filter);
//    }
//    if (constModel.equals("SlfoCmSoDamageDeBorstBrittleCrackFilter_PrincipalStress")) {
//      cm = new UcmSingleLoadingFunction();
//      ((UnifiedConstitutiveModel) cm).setLabel("SlfoCmSoDamageDeBorstBrittleCrackFilter_PrincipalStress");
//      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmSoDamageDeBorstBrittleCrackFilter();
//      ((UnifiedConstitutiveModel) cm).setFilter(filter);
//      ((SlfoCmSoDamageDeBorstBrittleCrackFilter) filter).setCriterion(new PrincipalStress());
//
//    }
//    if (SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.class.getSimpleName().equals(constModel)) {
//      cm = new UcmSingleLoadingFunction();
//      ((UnifiedConstitutiveModel) cm).setLabel(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.class.getSimpleName());
//      SlfoCmSoDamageDeBorstFilter filter = new SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter();
//      ((UnifiedConstitutiveModel) cm).setFilter(filter);
//    }
    if (constModel.equals("SLFOCM_OrthotropicDamage_Micropolar_A")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_OrthotropicDamage_Micropolar_A");
      SlfoCmMicropolarOrthotropicDamageFilterA filter = new SlfoCmMicropolarOrthotropicDamageFilterA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_OrthotropicDamage_Micropolar_B")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_OrthotropicDamage_Micropolar_B");
      SlfoCmMicropolarOrthotropicDamageFilterB filter = new SlfoCmMicropolarOrthotropicDamageFilterB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_Plasticity_VonMises")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Plasticity_VonMises");
      SlfepCmVonMises filter = new SlfepCmVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    //test Livia start
    if (constModel.equals("SLFOCM_Plasticity_VonMisesPhaseField")) {
      cm = new UcmSingleLoadingFunctionPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Plasticity_VonMisesPhaseField");
      SlfepCmVonMisesPhaseField filter = new SlfepCmVonMisesPhaseField();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (SlfepCmVonMisesStaggeredPhaseField.class.getSimpleName().equals(constModel)) {
      cm = new UcmSingleLoadingFunctionStaggeredPhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfepCmVonMisesStaggeredPhaseField");
      SlfepCmVonMisesStaggeredPhaseField filter = new SlfepCmVonMisesStaggeredPhaseField();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }    
    if (SlfepCmVonMisesStaggeredMiehePhaseField.class.getSimpleName().equals(constModel)) {
      cm = new UcmSingleLoadingFunctionStaggeredMiehePhaseField();
      ((UnifiedConstitutiveModel) cm).setLabel("SlfepCmVonMisesStaggeredMiehePhaseField");
      SlfepCmVonMisesStaggeredMiehePhaseField filter = new SlfepCmVonMisesStaggeredMiehePhaseField();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (SlfepCmVonMisesStggPhaseFieldYin2020.class.getSimpleName().equals(constModel)) {
        cm = new UcmSingleLoadingFunctionStaggeredPhaseFieldYin2020();
        ((UnifiedConstitutiveModel) cm).setLabel("SlfepCmVonMisesStggPhaseFieldYin2020");
        SlfepCmVonMisesStggPhaseFieldYin2020 filter = new SlfepCmVonMisesStggPhaseFieldYin2020();
        ((UnifiedConstitutiveModel) cm).setFilter(filter);
      }
    if (SlfepCmVonMisesStggAmorPhaseFieldYin2020.class.getSimpleName().equals(constModel)) {
        cm = new UcmSingleLoadingFunctionStaggeredAmorPhaseFieldYin2020();
        ((UnifiedConstitutiveModel) cm).setLabel("SlfepCmVonMisesStggAmorPhaseFieldYin2020");
        SlfepCmVonMisesStggAmorPhaseFieldYin2020 filter = new SlfepCmVonMisesStggAmorPhaseFieldYin2020();
        ((UnifiedConstitutiveModel) cm).setFilter(filter);
      }
    //test Livia end
    if (constModel.equals("SLFEPCM_Tresca")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Tresca");
      SlfepCmTresca filter = new SlfepCmTresca();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Mix_Hardening_VonMises")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Mix_Hardening_VonMises");
      SlfepCmVMisesMixHardening filter = new SlfepCmVMisesMixHardening();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_DruckerPrager")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_DruckerPrager");
      SlfepCmDruckerPrager filter = new SlfepCmDruckerPrager();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_DruckerPrager_MixH")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_DruckerPrager_MixH");
      SlfepCmDruckerPragerMixH filter = new SlfepCmDruckerPragerMixH();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_MohrCoulomb")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_MohrCoulomb");
      SlfepCmMohrCoulomb filter = new SlfepCmMohrCoulomb();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Rankine")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Rankine");
      SlfepCmRankine filter = new SlfepCmRankine();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Ottosen")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Ottosen");
      SlfepCmOttosen filter = new SlfepCmOttosen();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_FS_VonMises")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_FS_VonMises");
      SlfepCmFsVonMises filter = new SlfepCmFsVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Micromorphic_Plasticity_VonMises")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Micromorphic_Plasticity_VonMises");
      SlfepCmMicropolarVonMises filter = new SlfepCmMicropolarVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFOCM_Themodynamical_Force_Damage")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
      MlfoCmThemodynamicalForceDamageModelFilter filter = new MlfoCmThemodynamicalForceDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_PseudoRankine")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_PseudoRankine");
      SlfoCmPseudoRankine filter = new SlfoCmPseudoRankine();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_BD_DamageModel")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_BD_DamageModel");
      MlfiCmBiDissipativeDamageModelFilter filter = new MlfiCmBiDissipativeDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_Volumetric_DamageModel")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_DamageModel");
      MlfiCmVolumetricDamageModelFilter filter = new MlfiCmVolumetricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_NonLocal_Volumetric_DamageModel")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_NonLocal_Volumetric_DamageModel");
      MlfiCmNonLocalVolumetricDamageModelFilter filter = new MlfiCmNonLocalVolumetricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_Volumetric_Deviatoric_DamageModel")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Deviatoric_DamageModel");
      MlfiCmVolumetricDeviatoricDamageModelFilter filter = new MlfiCmVolumetricDeviatoricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStress") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStressMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStressMeshfree") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_CompositeReinforcedConcrete")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_GFemPlaneStress") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_MicromorphicMediaPlaneStress")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MlfoCmFixedScPlaneStressFilter filter = new MlfoCmFixedScPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_CrackCSDA_PlaneStress")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_CrackCSDA");
      MlfoCmFixedScPlaneStressCrackCsdaFilter filter = new MlfoCmFixedScPlaneStressCrackCsdaFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStrain") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStrainMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_GFemPlaneStrain") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_MicromorphicMediaPlaneStrain")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MlfoCmFixedScPlaneStrainFilter filter = new MlfoCmFixedScPlaneStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_Axisymmetric") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_AxisymmetricMfree")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MlfoCmFixedScAxisymmetricFilter filter = new MlfoCmFixedScAxisymmetricFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_Solid")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MlfoCmFixedScSolidFilter filter = new MlfoCmFixedScSolidFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStress") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStressMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_GFemPlaneStress") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_MicromorphicMediaPlaneStress")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MlfoCmRotationalScPlaneStressFilter filter = new MlfoCmRotationalScPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_NonLocal_PlaneStress")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD_NonLocal");
      MlfoCmNonLocalRotationalScPlaneStressFilter filter = new MlfoCmNonLocalRotationalScPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStrain") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStrainMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_GFemPlaneStrain") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_MicromorphicMediaPlaneStrain")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MlfoCmRotationalScPlaneStrainFilter filter = new MlfoCmRotationalScPlaneStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_Axisymmetric") || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_AxisymmetricMfree")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MlfoCmRotationalScAxisymmetricFilter filter = new MlfoCmRotationalScAxisymmetricFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_Solid")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MlfoCmRotationalScSolidFilter filter = new MlfoCmRotationalScSolidFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }

    // *************************************************************
    // Initializing Constitutive models using damage effect tensors.
    // *************************************************************
    if ((constModel).equals("MLFOCMTDE_SCM_PD")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_PD");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCracking();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirections();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_PD_Cyclic")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_PD_Cyclic");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirections();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_ROT_PD")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_ROT_PD");
      MlfoCmTensorialDamageFilterRotationalSmearedCracking filter = new MlfoCmTensorialDamageFilterRotationalSmearedCracking();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirections();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_PD_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_PD_Alternative");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirectionsAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_PD_Alternative_Cyclic")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_PD_Alternative_Cyclic");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirectionsAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_ROT_PD_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_ROT_PD_Alternative");
      MlfoCmTensorialDamageFilterRotationalSmearedCracking filter = new MlfoCmTensorialDamageFilterRotationalSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPrincipalDirectionsAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pitangueira_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pitangueira_Alternative");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPitangueiraAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pitangueira_Alternative_Cyclic")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pitangueira_Alternative_Cyclic");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPitangueiraAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pitangueira_ROT_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pitangueira_ROT_Alternative");
      MlfoCmTensorialDamageFilterRotationalSmearedCracking filter = new MlfoCmTensorialDamageFilterRotationalSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorPitangueiraAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pecknold_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pecknold_Alternative");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorDarwinPecknoldAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pecknold_Alternative_Cyclic")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pecknold_Alternative_Cyclic");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCrackingAlternativeCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorDarwinPecknoldAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Pecknold_ROT_Alternative")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Pecknold_ROT_Alternative");
      MlfoCmTensorialDamageFilterRotationalSmearedCracking filter = new MlfoCmTensorialDamageFilterRotationalSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorDarwinPecknoldAlternative();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_Voyiadjis")) { // nao funciona
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_Voyiadjis");
      MlfoCmTensorialDamageFilterSmearedCracking filter = new MlfoCmTensorialDamageFilterSmearedCracking();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorVoyiadjis();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCMTDE_SCM_ROT_Voyiadjis")) { // nao funciona
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCMTDE_SCM_ROT_Voyiadjis");
      MlfoCmTensorialDamageFilterRotationalSmearedCracking filter = new MlfoCmTensorialDamageFilterRotationalSmearedCrackingAlternative();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      DamageEffectTensor det = null;
      det = new DamageEffectTensorVoyiadjis();
      filter.setDamageEffect(det);
    }

    if ((constModel).equals("MLFOCM_SCM_FD_Cyclic")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_Cyclic");
      MlfoCmFixedScPlaneStressFilterCyclic filter = new MlfoCmFixedScPlaneStressFilterCyclic();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }

    // *********************************************************
    // Initializing Constitutive models of degeneration models.
    // *********************************************************
    // Constitutive Models for multiples layers plates
    if (OnePointConstModel.class.getSimpleName().equals(constModel)) {
      cm = new OnePointConstModel();
    }
    if ((constModel).equals("SLFOCM_SpaceFrame")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SpaceFrame");
      SlfoCmSpaceFrameFilter filter = new SlfoCmSpaceFrameFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFEPCM_UnidimensionalPlasticity")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_UnidimensionalPlasticity");
      SlfepCmUnidimensionalPlasticity filter = new SlfepCmUnidimensionalPlasticity();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_Kirchhoff_Plate_SIDamage_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Kirchhoff_Plate_SIDamage_Mazars");
      SlfiCmKPlateSiDamageMazars filter = new SlfiCmKPlateSiDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars");
      SlfiCmRmPlateSiDamageMazars filter = new SlfiCmRmPlateSiDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFOCM_SCM_FD_KirchhoffPlate")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_KirchhoffPlate");
      MlfoCmKirchhoffPlateFilter filter = new MlfoCmKirchhoffPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFOCM_SCM_FD_ReissnerMindlinPlate")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_ReissnerMindlinPlate");
      MlfoCmReissnerMindlinPlateFilter filter = new MlfoCmReissnerMindlinPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFICM_Volumetric_Damage_KirchhoffPlate")) {
      cm = new UcmMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Damage_KirchhoffPlate");
      MlfiCmVolumetricDamageKirchhoffPlateFilter filter = new MlfiCmVolumetricDamageKirchhoffPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFEPCM_MP_VonMises")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_MP_VonMises");
      SlfepCmMaterialPointVonMises filter = new SlfepCmMaterialPointVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_MP_LemaitreChaboche")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MP_LemaitreChaboche");
      SlfiCmMaterialPointLemaitreChaboche filter = new SlfiCmMaterialPointLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    // Constitutive Models with Equivalent Strain
    if ((constModel).equals("SLFMMLeukartRamm_JuVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_JuVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(JuVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_LemaitreVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_LemaitreVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(LemaitreVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_MazarsVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_MazarsVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(MazarsVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_SimoJuVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_SimoJuVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(SimoJuVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_ThermodynamicVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_ThermodynamicVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(ThermodynamicVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_VreeVDEquivStrain")) {
      cm = new UcmSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_VreeVDEquivStrain");
      SlfmmLeukartRamm filter = new SlfmmLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(VreeVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    return cm;
  }

}