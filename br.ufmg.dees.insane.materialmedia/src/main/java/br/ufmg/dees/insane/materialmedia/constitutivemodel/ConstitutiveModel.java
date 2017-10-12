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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMBiDissipativeDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMVolumetricDamageKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMVolumetricDeviatoricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMFixedSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMFixedSCSolidFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMKirchhoffPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMReissnerMindlinPlateFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMRotationalSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMRotationalSCSolidFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFOCMThemodynamicalForceDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMDruckerPrager;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMDruckerPragerMixH;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMaterialPointVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMicropolarVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMMohrCoulomb;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMOttosen;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMTresca;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMVMisesMixHardening;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFEPCM_UnidimensionalPlasticity;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFGICMDeviatoricVolumetricMicroPolarMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMIFIDamage;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMKPlateSIDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMaterialPointLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarLemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarMazarsA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarMazarsB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarMazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMMicropolarSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMModifiedMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMRMPlateSIDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSIDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSIDamageMicropolarMazarsA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSIDamageMicropolarMazarsB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFMMLeukartRamm;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMMicropolarOrthotropicDamageFilterA;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMMicropolarOrthotropicDamageFilterB;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMPseudoRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMSpaceFrameFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MLFICM_NonLocal_VolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.MLFOCM_NonLocal_RotationalSCPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_DeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_Ju;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_LemaitreChaboche;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_Mazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_MazarsLemaitre;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_Oliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_SIDamageMazars;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFICM_NonLocal_SimoJu;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal.SLFOCM_NonLocal_SODamageDeBorst_Filter;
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
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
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
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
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
  public IVector mountDualInternalVariableVector(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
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
   * 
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
   * 
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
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
    if (LinearHeatTransferConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new LinearHeatTransferConstitutiveModel();
    }
    if (ContactConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModel();
    }
    if (ContactConstitutiveModelDE.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModelDE();
    }
    if (ContactConstitutiveModelDI.class.getSimpleName().equals(constModel)) {
      cm = new ContactConstitutiveModelDI();
    }
    if (VonMisesConstModel.class.getSimpleName().equals(constModel)) {
      cm = new VonMisesConstModel();
    }
    if (PolarVonMisesConstModel.class.getSimpleName().equals(constModel)) {
      cm = new PolarVonMisesConstModel();
    }
    if (SCFDTangentEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new SCFDTangentEquilibrium();
    }
    if (SCFDSecantEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new SCFDSecantEquilibrium();
    }
    if (SCRDTangentEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new SCRDTangentEquilibrium();
    }
    if (SCRDSecantEquilibrium.class.getSimpleName().equals(constModel)) {
      cm = new SCRDSecantEquilibrium();
    }
    if (SORotationalDamage.class.getSimpleName().equals(constModel)) {
      cm = new SORotationalDamage();
    }
    if (SOFixedDamage.class.getSimpleName().equals(constModel)) {
      cm = new SOFixedDamage();
    }
    if (SIDamage.class.getSimpleName().equals(constModel)) {
      cm = new SIDamage();
    }
    if (MomentCurvatureConstitutiveModel.class.getSimpleName().equals(constModel)) {
      cm = new MomentCurvatureConstitutiveModel();
    }

    // SLFICM: Single Loading Function Isotropic Constitutive Model
    // SLFGICM: Single Loading Function Generali Isotropic Constitutive Model
    // MLFOCM: Multiple Loading Function Orthotropic Constitutive Model
    // SLFMM: Single Loading Function Microplane Model
    if (constModel.equals("SLFICM_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Mazars");
      SLFICMMazars filter = new SLFICMMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Modified_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Modified_Mazars");
      SLFICMModifiedMazars filter = new SLFICMModifiedMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Mazars_A")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Mazars_A");
      SLFICMMicropolarMazarsA filter = new SLFICMMicropolarMazarsA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Mazars_B")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Mazars_B");
      SLFICMMicropolarMazarsB filter = new SLFICMMicropolarMazarsB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Mazars");
      SLFICM_NonLocal_Mazars filter = new SLFICM_NonLocal_Mazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_DeVree")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_DeVree");
      SLFICMDeVree filter = new SLFICMDeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_DeVree")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_DeVree");
      SLFICM_NonLocal_DeVree filter = new SLFICM_NonLocal_DeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_DeVree")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_DeVree");
      SLFICMMicropolarDeVree filter = new SLFICMMicropolarDeVree();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_LemaitreChaboche")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_LemaitreChaboche");
      SLFICMLemaitreChaboche filter = new SLFICMLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_LemaitreChaboche")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_LemaitreChaboche");
      SLFICMMicropolarLemaitreChaboche filter = new SLFICMMicropolarLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_LemaitreChaboche")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_LemaitreChaboche");
      SLFICM_NonLocal_LemaitreChaboche filter = new SLFICM_NonLocal_LemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_MazarsLemaitre")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MazarsLemaitre");
      SLFICMMazarsLemaitre filter = new SLFICMMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_MazarsLemaitre")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_MazarsLemaitre");
      SLFICM_NonLocal_MazarsLemaitre filter = new SLFICM_NonLocal_MazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_MazarsLemaitre")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_MazarsLemaitre");
      SLFICMMicropolarMazarsLemaitre filter = new SLFICMMicropolarMazarsLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SimoJu")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SimoJu");
      SLFICMSimoJu filter = new SLFICMSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_SimoJu")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_SimoJu");
      SLFICMMicropolarSimoJu filter = new SLFICMMicropolarSimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Oliver")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Oliver");
      SLFICMOliver filter = new SLFICMOliver();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SimoJu")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SimoJu");
      SLFICM_NonLocal_SimoJu filter = new SLFICM_NonLocal_SimoJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Oliver")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Oliver");
      SLFICMOliver filter = new SLFICM_NonLocal_Oliver();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFGICM_MixedDeviatoricVolumetricMicroPolarMazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFGICM_MixedDeviatoricVolumetricMicroPolarMazars");
      SLFGICMDeviatoricVolumetricMicroPolarMazars filter = new SLFGICMDeviatoricVolumetricMicroPolarMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Lemaitre")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Lemaitre");
      SLFEPCMLemaitre filter = new SLFEPCMLemaitre();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_IFIDamage")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_IFIDamage");
      SLFICMIFIDamage filter = new SLFICMIFIDamage();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Ju")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Ju");
      SLFICMJu filter = new SLFICMJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_Micropolar_Ju")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Micropolar_Ju");
      SLFICMMicropolarJu filter = new SLFICMMicropolarJu();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_Ju")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_Ju");
      SLFICM_NonLocal_Ju filter = new SLFICM_NonLocal_Ju();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Mazars");
      SLFICMSIDamageMazars filter = new SLFICMSIDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_Mazars_A")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_Mazars_A");
      SLFICMSIDamageMicropolarMazarsA filter = new SLFICMSIDamageMicropolarMazarsA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_SIDamage_Micropolar_Mazars_B")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_SIDamage_Micropolar_Mazars_B");
      SLFICMSIDamageMicropolarMazarsB filter = new SLFICMSIDamageMicropolarMazarsB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFICM_NonLocal_SIDamage_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_NonLocal_SIDamage_Mazars");
      SLFICM_NonLocal_SIDamageMazars filter = new SLFICM_NonLocal_SIDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_SODamage_DeBorst")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SODamage_DeBorst");
      SLFOCMSODamageDeBorstFilter filter = new SLFOCMSODamageDeBorstFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_NonLocal_SODamage_DeBorst")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_NonLocal_SODamage_DeBorst");
      SLFOCM_NonLocal_SODamageDeBorst_Filter filter = new SLFOCM_NonLocal_SODamageDeBorst_Filter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_OrthotropicDamage_Micropolar_A")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_OrthotropicDamage_Micropolar_A");
      SLFOCMMicropolarOrthotropicDamageFilterA filter = new SLFOCMMicropolarOrthotropicDamageFilterA();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_OrthotropicDamage_Micropolar_B")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_OrthotropicDamage_Micropolar_B");
      SLFOCMMicropolarOrthotropicDamageFilterB filter = new SLFOCMMicropolarOrthotropicDamageFilterB();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_Plasticity_VonMises")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_Plasticity_VonMises");
      SLFEPCMVonMises filter = new SLFEPCMVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Tresca")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Tresca");
      SLFEPCMTresca filter = new SLFEPCMTresca();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Mix_Hardening_VonMises")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Mix_Hardening_VonMises");
      SLFEPCMVMisesMixHardening filter = new SLFEPCMVMisesMixHardening();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_DruckerPrager")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_DruckerPrager");
      SLFEPCMDruckerPrager filter = new SLFEPCMDruckerPrager();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_DruckerPrager_MixH")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_DruckerPrager_MixH");
      SLFEPCMDruckerPragerMixH filter = new SLFEPCMDruckerPragerMixH();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_MohrCoulomb")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_MohrCoulomb");
      SLFEPCMMohrCoulomb filter = new SLFEPCMMohrCoulomb();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Rankine")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Rankine");
      SLFEPCMRankine filter = new SLFEPCMRankine();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Ottosen")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Ottosen");
      SLFEPCMOttosen filter = new SLFEPCMOttosen();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFEPCM_Micromorphic_Plasticity_VonMises")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_Micromorphic_Plasticity_VonMises");
      SLFEPCMMicropolarVonMises filter = new SLFEPCMMicropolarVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFOCM_Themodynamical_Force_Damage")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_Themodynamical_Force_Damage");
      MLFOCMThemodynamicalForceDamageModelFilter filter = new MLFOCMThemodynamicalForceDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("SLFOCM_PseudoRankine")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_PseudoRankine");
      SLFOCMPseudoRankine filter = new SLFOCMPseudoRankine();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_BD_DamageModel")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_BD_DamageModel");
      MLFICMBiDissipativeDamageModelFilter filter = new MLFICMBiDissipativeDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_Volumetric_DamageModel")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_DamageModel");
      MLFICMVolumetricDamageModelFilter filter = new MLFICMVolumetricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_NonLocal_Volumetric_DamageModel")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_NonLocal_Volumetric_DamageModel");
      MLFICM_NonLocal_VolumetricDamageModelFilter filter = new MLFICM_NonLocal_VolumetricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if (constModel.equals("MLFICM_Volumetric_Deviatoric_DamageModel")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Deviatoric_DamageModel");
      MLFICMVolumetricDeviatoricDamageModelFilter filter = new MLFICMVolumetricDeviatoricDamageModelFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStress")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStressMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_CompositeReinforcedConcrete")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_GFemPlaneStress")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_HpCloudPlaneStress")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MLFOCMFixedSCPlaneStressFilter filter = new MLFOCMFixedSCPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStrain")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_PlaneStrainMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_GFemPlaneStrain")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_HpCloudPlaneStrain")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MLFOCMFixedSCPlaneStrainFilter filter = new MLFOCMFixedSCPlaneStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_Axisymmetric")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_AxisymmetricMfree")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MLFOCMFixedSCAxisymmetricFilter filter = new MLFOCMFixedSCAxisymmetricFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_FD_Solid")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD");
      MLFOCMFixedSCSolidFilter filter = new MLFOCMFixedSCSolidFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStress")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStressMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_GFemPlaneStress")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MLFOCMRotationalSCPlaneStressFilter filter = new MLFOCMRotationalSCPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_NonLocal_PlaneStress")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD_NonLocal");
      MLFOCM_NonLocal_RotationalSCPlaneStressFilter filter = new MLFOCM_NonLocal_RotationalSCPlaneStressFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStrain")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_PlaneStrainMfree")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_GFemPlaneStrain")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MLFOCMRotationalSCPlaneStrainFilter filter = new MLFOCMRotationalSCPlaneStrainFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_Axisymmetric")
        || (constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_AxisymmetricMfree")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MLFOCMRotationalSCAxisymmetricFilter filter = new MLFOCMRotationalSCAxisymmetricFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel + "_" + anlModel).equals("MLFOCM_SCM_RD_Solid")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_RD");
      MLFOCMRotationalSCSolidFilter filter = new MLFOCMRotationalSCSolidFilter();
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
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFOCM_SpaceFrame");
      SLFOCMSpaceFrameFilter filter = new SLFOCMSpaceFrameFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFEPCM_UnidimensionalPlasticity")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_UnidimensionalPlasticity");
      SLFEPCM_UnidimensionalPlasticity filter = new SLFEPCM_UnidimensionalPlasticity();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_Kirchhoff_Plate_SIDamage_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_Kirchhoff_Plate_SIDamage_Mazars");
      SLFICMKPlateSIDamageMazars filter = new SLFICMKPlateSIDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_ReissnerMindlin_Plate_SIDamage_Mazars");
      SLFICMRMPlateSIDamageMazars filter = new SLFICMRMPlateSIDamageMazars();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFOCM_SCM_FD_KirchhoffPlate")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_KirchhoffPlate");
      MLFOCMKirchhoffPlateFilter filter = new MLFOCMKirchhoffPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFOCM_SCM_FD_ReissnerMindlinPlate")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFOCM_SCM_FD_ReissnerMindlinPlate");
      MLFOCMReissnerMindlinPlateFilter filter = new MLFOCMReissnerMindlinPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("MLFICM_Volumetric_Damage_KirchhoffPlate")) {
      cm = new UCMMultipleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("MLFICM_Volumetric_Damage_KirchhoffPlate");
      MLFICMVolumetricDamageKirchhoffPlateFilter filter = new MLFICMVolumetricDamageKirchhoffPlateFilter();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFEPCM_MP_VonMises")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFEPCM_MP_VonMises");
      SLFEPCMMaterialPointVonMises filter = new SLFEPCMMaterialPointVonMises();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    if ((constModel).equals("SLFICM_MP_LemaitreChaboche")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFICM_MP_LemaitreChaboche");
      SLFICMMaterialPointLemaitreChaboche filter = new SLFICMMaterialPointLemaitreChaboche();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
    }
    // Constitutive Models with Equivalent Strain
    if ((constModel).equals("SLFMMLeukartRamm_JuVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_JuVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(JuVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_LemaitreVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_LemaitreVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(LemaitreVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_MazarsVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_MazarsVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(MazarsVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_SimoJuVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_SimoJuVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(SimoJuVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_ThermodynamicVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_ThermodynamicVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(ThermodynamicVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    if ((constModel).equals("SLFMMLeukartRamm_VreeVDEquivStrain")) {
      cm = new UCMSingleLoadingFunction();
      ((UnifiedConstitutiveModel) cm).setLabel("SLFMMLeukartRamm_VreeVDEquivStrain");
      SLFMMLeukartRamm filter = new SLFMMLeukartRamm();
      ((UnifiedConstitutiveModel) cm).setFilter(filter);
      EquivalentStrain eqvs = EquivalentStrain.createInstance(VreeVdEquivStrain.class.getSimpleName());
      filter.setEquivalentStrain(eqvs);
    }
    return cm;
  }
}