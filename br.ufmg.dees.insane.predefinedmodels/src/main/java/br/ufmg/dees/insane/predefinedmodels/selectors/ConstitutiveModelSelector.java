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

package br.ufmg.dees.insane.predefinedmodels.selectors;

import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.returnmapping.ClosestPointProjection;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.NonLocalBemModel;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.ConstModelType;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.DistributionFunction;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.BellDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.ConstantDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.GaussianDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.LinearDistribution;
import br.ufmg.dees.insane.util.statistics.distributionfunction.StepDistribution;

/**
 * A class to select the constitutive models.
 */
public class ConstitutiveModelSelector {

  public static final String AUTO = "AUTO";
  public static final String CM_LINEAR_ELASTIC = "CM_LINEAR_ELASTIC";
  public static final String CM_UNIFIED_SLF_ELASTOPLASTIC_VON_MISES = "CM_UNIFIED_SLF_ELASTOPLASTIC_VON_MISES";
  public static final String CM_UNIFIED_SLF_MAZARS = "CM_UNIFIED_SLF_MAZARS";
  public static final String CM_UNIFIED_SLF_MAZARS_LEMAITRE = "CM_UNIFIED_SLF_MAZARS_LEMAITRE";
  public static final String CM_UNIFIED_MLF_OSCM_FD = "CM_UNIFIED_MLF_OSCM_FD";
  public static final String CM_UNIFIED_SLF_JU = "CM_UNIFIED_SLF_JU";
  public static final String CM_UNIFIED_SLF_SIMO_JU = "CM_UNIFIED_SLF_SIMO_JU";
  public static final String CM_UNIFIED_SLF_OLIVER = "CM_UNIFIED_SLF_OLIVER";
  public static final String CM_UNIFIED_SLF_LEMAITRE_CHABOCHE = "CM_UNIFIED_SLF_LEMAITRE_CHABOCHE";
  public static final String CM_UNIFIED_SLF_DEBORST = "CM_UNIFIED_SLF_DEBORST";

  /**
   * @param model A BemModel.
   * @param solution A Solution.
   */
  public static void set(Model model, Solution solution) {

    if (Solver.getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {

      if (Solver.getConstitutiveModel().equals(CM_LINEAR_ELASTIC)) {
        model.add(ConstitutiveModel.createInstance("LinearElasticConstModel", ""));
        return;
      }

    }

    if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_ELASTOPLASTIC_VON_MISES)) {
        ConstitutiveModel cm = ConstitutiveModel.createInstance("SLFOCM_Plasticity_VonMises", "");
        ((ElastoPlasticConstitutiveModelFilter) ((UnifiedConstitutiveModel) cm).getFilter()).setReturnMappingAlgorithm(new ClosestPointProjection());
        model.add(cm);
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_MAZARS)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_Mazars", ""));
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_MAZARS_LEMAITRE)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_MazarsLemaitre", ""));
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_MLF_OSCM_FD)) {
        if (model.getGlobalAnalysisModel() instanceof BemPlaneStress) {
          model.add(ConstitutiveModel.createInstance("MLFOCM_SCM_FD", "PlaneStress"));
          return;
        }
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_JU)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_Ju", ""));
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_SIMO_JU) 
          && Solver.getConstitutiveModelType().equals(ConstModelType.LOCAL)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_SimoJu", ""));
        return;
      }
      
      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_SIMO_JU) 
          && Solver.getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_NonLocal_SimoJu", ""));
        setDistributionFunction(model);
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_OLIVER) 
          && Solver.getConstitutiveModelType().equals(ConstModelType.LOCAL)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_Oliver", ""));
        return;
      }
      
      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_OLIVER) 
          && Solver.getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_NonLocal_Oliver", ""));
        setDistributionFunction(model);
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_LEMAITRE_CHABOCHE)) {
        model.add(ConstitutiveModel.createInstance("SLFICM_SIDamage_LemaitreChaboche", ""));
        return;
      }

      if (Solver.getConstitutiveModel().equals(CM_UNIFIED_SLF_DEBORST)) {
        if (model.getGlobalAnalysisModel() instanceof BemPlaneStress) {
          model.add(ConstitutiveModel.createInstance("SLFOCM_SODamage_DeBorst", ""));
          return;
        }
      }

    }

    System.out.print("\nUnable to set constitutive model. \n" + "Undefined constitutive model, or chosen " + "constitutive model and solution are incompatible. \n\n");
    throw new UnsupportedOperationException();

  }
  
  /**
   * A method to select a distribution function for non-local constitutive models.
   */
  public static void setDistributionFunction(Model model) {
    
    if (Solver.getConstitutiveModelType().equals(ConstModelType.NON_LOCAL)) {
      
      if (Solver.getDistributionFunction().equals(DistributionFunction.BELL)) {
        double dimL = Solver.getNonLocalDimL();
        double constant = Solver.getNonLocalConstant();
        BellDistribution bellDistribution = new BellDistribution(dimL, constant);
        ((NonLocalBemModel) model).setDistributionFunction(bellDistribution);
      }
      
      if (Solver.getDistributionFunction().equals(DistributionFunction.CONSTANT)) {
        double dimL = Solver.getNonLocalDimL();
        double constant = Solver.getNonLocalConstant();
        ConstantDistribution constantDistribution = new ConstantDistribution(dimL, constant);
        ((NonLocalBemModel) model).setDistributionFunction(constantDistribution);
      }
      
      if (Solver.getDistributionFunction().equals(DistributionFunction.GAUSSIAN)) {
        double dimL = Solver.getNonLocalDimL();
        double constant = Solver.getNonLocalConstant();
        GaussianDistribution gaussianDistribution = new GaussianDistribution(dimL, constant);
        ((NonLocalBemModel) model).setDistributionFunction(gaussianDistribution);
      }
      
      if (Solver.getDistributionFunction().equals(DistributionFunction.LINEAR)) {
        double dimL = Solver.getNonLocalDimL();
        LinearDistribution linearDistribution = new LinearDistribution(dimL);
        ((NonLocalBemModel) model).setDistributionFunction(linearDistribution);
      }
      
      if (Solver.getDistributionFunction().equals(DistributionFunction.STEP)) {
        double dimL = Solver.getNonLocalDimL();
        double constant = Solver.getNonLocalConstant();
        StepDistribution stepDistribution = new StepDistribution(dimL, constant);
        ((NonLocalBemModel) model).setDistributionFunction(stepDistribution);
      }
      
    }
    
  }

  /**
   * A method to check the constitutive model type.
   */
  public static void checkConstitutiveModelType() {

    if (Solver.getConstitutiveModel().equals(ConstitutiveModelSelector.AUTO)) {
      if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC)) {
        Solver.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ISOTROPIC, CM_LINEAR_ELASTIC);
        return;
      }if (Solver.getMaterial().equals(MaterialSelector.M_LINEAR_ELASTIC_ORTHOTROPIC)) {
        Solver.setMaterialType(MaterialSelector.M_LINEAR_ELASTIC_ORTHOTROPIC, CM_LINEAR_ELASTIC);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_ELASTOPLASTIC_VON_MISES)) {
        Solver.setMaterialType(MaterialSelector.M_ELASTOPLASTIC_VON_MISES, CM_UNIFIED_SLF_ELASTOPLASTIC_VON_MISES);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS)) {
        Solver.setMaterialType(MaterialSelector.M_MAZARS, CM_UNIFIED_SLF_MAZARS);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_MAZARS_LEMAITRE)) {
        Solver.setMaterialType(MaterialSelector.M_MAZARS_LEMAITRE, CM_UNIFIED_SLF_MAZARS_LEMAITRE);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_JU)) {
        Solver.setMaterialType(MaterialSelector.M_JU, CM_UNIFIED_SLF_JU);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU)) {
        Solver.setMaterialType(MaterialSelector.M_SIMO_JU, CM_UNIFIED_SLF_SIMO_JU);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_OLIVER)) {
        Solver.setMaterialType(MaterialSelector.M_OLIVER, CM_UNIFIED_SLF_OLIVER);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_LEMAITRE_CHABOCHE)) {
        Solver.setMaterialType(MaterialSelector.M_LEMAITRE_CHABOCHE, CM_UNIFIED_SLF_LEMAITRE_CHABOCHE);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT)) {
        Solver.setMaterialType(MaterialSelector.M_SIMO_JU_WITH_STRONG_DISCONT, CM_UNIFIED_SLF_SIMO_JU);
        return;
      }
      if (Solver.getMaterial().equals(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT)) {
        Solver.setMaterialType(MaterialSelector.M_OLIVER_WITH_STRONG_DISCONT, CM_UNIFIED_SLF_OLIVER);
        return;
      }
      System.out.print("\n\nCould not defined constitutive " + "model by using the problem materials. \n\n");
      throw new UnsupportedOperationException();
    }

  }
  
}

