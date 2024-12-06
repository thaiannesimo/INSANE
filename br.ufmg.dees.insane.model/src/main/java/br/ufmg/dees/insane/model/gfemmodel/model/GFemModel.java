/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.gfemmodel.model;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Class representing a GFEM model.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since March 2011
 */
public class GFemModel extends FemModel {

  private static final long serialVersionUID = 1L;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

  /** This FemModel's current restraintCombination. */
  private String currentRestraintCombination;

  /** This FemModel's restraintCombination list. */
  private final ArrayList<ValueCombination> restraintCombinations = new ArrayList<ValueCombination>();

  /** This FemModel's restraints list. */
  private final ArrayList<FemValues> restraints = new ArrayList<FemValues>();

  /** This FemModel's discontinuity by GFEM list. */
  private final ArrayList<DiscontinuityByGfem> discontinuities = new ArrayList<DiscontinuityByGfem>();
  private ArrayList<NewLefmCrackGrowthByGfem> discontinuitiesNewLefmCrack = new ArrayList<NewLefmCrackGrowthByGfem>();

  /**
   * Used in the enriched global problem with the ZZ-BD error estimator / GMF
   */
  private ArrayList<CrackErrorEstimation> crackErrorEstimation = new ArrayList<CrackErrorEstimation>();
  
  private double kI;
  private double kII;
  
  private double dualkI;
  private double dualkII;

  /** DiscontinuityType. */
  private String discontinuityType;
  GFemElement element;

  /**
   * Variable that sets if nucleation phenomena, introduction and propagation of
   * cracks must be evaluated during the analysis.
   */
  private boolean withCrackPropagation = false;

  /**
   * Variable that sets, in the case of nucleation and crack propagation, if
   * only one crack will be nucleated.
   */
  private boolean onlyOneCrack = false;
  
  //Túlio - 04/09/2024
  
  private int crackPropagationSteps;
  
  //Túlio - 04/09/2024

  private boolean enrichingNodes;

  /**
   * Kappa calculation for global-local analysis
   */
  private boolean kappaCalculation = false;

  /**
   * Necessary for Kappa calculation (global-local analysis)
   */
  private int sizeOfGlobalXu;

  /**
   * True to estimate the error in energy norm /GMF.
   */
  private boolean energyNormErrorEstimation;
  
  private boolean goalOrientedErrorEstimation;

  /**
   * True for the asymptotic problem GMF
   */
  private boolean asymptoticProblem;

  /**
   * The kappa parameter in global-local analysis
   */
  private double kappaParameter;

  private boolean dualProblem = false;
  
  private double radiusSifs = 0.0;

  //Túlio - 31/08/24 (todos referentes ao modelo local gerado automaticamente
 
  
  
//  private boolean hasExtraLayers;
//  
//  private String localDomainStrategy;
//  
//  private boolean minimalDomain;
//  
//  private String meshType;
//  
//  private int meshElementDivisionNumber;
//  
//  private boolean isWithEnrichiment;
  
  //Fim - Túlio 
  
  
  /**
   * getEnrichList.
   * 
   * @return Enrichment's list.
   */
  public ArrayList<EnrichmentType> getEnrichList() {
    return enrich;
  }

  /**
   * add.
   * 
   * @param enrich A kind of enrichment
   */
  public void add(EnrichmentType enrich) {
    this.enrich.add(enrich);
  }

  /**
   * Adds the specified ValueCombination to the ValueCombinations list.
   * 
   * @param a The ValueCombination to be added to the ValueCombinations list.
   */
  public void add(ValueCombination a) {
    restraintCombinations.add(a);
  }

  /**
   * Adds the specified ValueCase to the Values list.
   * 
   * @param a The Values to be added to the Values list.
   */
  public void add(FemValues a) {
    if (restraints.isEmpty()) {
      restraints.add(a);
      return;
    } else {
      FemValues lc;
      ListIterator<FemValues> lcs = restraints.listIterator();
      while (lcs.hasNext()) {
        lc = lcs.next();
        if (!lc.getLabel().equals(a.getLabel())) {
          restraints.add(a);
          return;
        }
      }
    }
  }

  /**
   * getEnrichmentType.
   * 
   * @param label A label
   * @return A enrichment type with label name
   */
  public EnrichmentType getEnrichmentType(String label) {
    ListIterator<EnrichmentType> enrich = this.enrich.listIterator();
    while (enrich.hasNext()) {
      EnrichmentType enrichType = (EnrichmentType) enrich.next();
      if (enrichType.getLabel().equals(label)) {
        return (enrichType);
      }
    }
    return null;
  }

  @Override
  public void init() {
    this.initKeys();

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      Element elem = j.next();
      elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
      elem.init();
    }
    // initializing data manager for numerical integration
    if (this.getNumericalIntegrationDataManager() != null) {
      this.getNumericalIntegrationDataManager().init();
    }
  }

  /**
   * Initializes the model for the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorZZBD() {

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      GFemElement elem = (GFemElement) j.next();
      elem.initErrorZZBD();
    }

    // Verificar se � necess�rio na integra��o da Bruna para o erro:

    // // initializing data manager for numerical integration
    // if(this.getNumericalIntegrationDataManager() != null){
    // this.getNumericalIntegrationDataManager().init();
    // }
  }

  /**
   * Initializes the model for the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initErrorSPR() {

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      GFemElement elem = (GFemElement) j.next();
      elem.initErrorSPR();
    }

  }

  /**
   * Erases the degrees of freedom associated to the error calculation.
   * 
   * @author Gabriela Fonseca
   */
  public void clearErrorDofsZZBD() {

    ListIterator<Element> j = this.getElementsList().listIterator();
    while (j.hasNext()) {
      GFemElement elem = (GFemElement) j.next();
      
      if(this.isDualProblem()) {
        elem.clearErrorDofsZZBDDualProblem();
      }else {
        elem.clearErrorDofsZZBD();
      }
      
    }

  }

  @Override
  public void update() throws Exception {
    super.update();
    if (withCrackPropagation) {
      if (this.getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
        this.evaluateCracksPropagation();
        if (this.getNumericalIntegrationDataManager() != null) {
          this.getNumericalIntegrationDataManager().compute();
        }
        if (!onlyOneCrack) {
          this.evaluateCracksNucleation();
          if (this.getNumericalIntegrationDataManager() != null) {
            this.getNumericalIntegrationDataManager().compute();
          }
        } else if (this.discontinuities.size() == 0) {
          this.evaluateCracksNucleation();
          if (this.getNumericalIntegrationDataManager() != null) {
            this.getNumericalIntegrationDataManager().compute();
          }
        }

      }

      else if (this.getDiscontinuityType().equals(NewLefmCrackGrowthByGfem.class.getSimpleName())) {
        this.evaluateCracksPropagationNewLefm();
        if (this.getNumericalIntegrationDataManager() != null) {
          this.getNumericalIntegrationDataManager().compute();
        }
      }
    }
  }

  /**
   * Returns the number of RestraintCombinations of this Model.
   * 
   * @return The number of RestraintCombinations of this Model.
   */
  public int getNumberOfRestraintCombinations() {
    return (restraintCombinations.size());
  }

  /**
   * Returns this Model's RestraintCombinations list.
   * 
   * @return This Model's RestraintCombinations list.
   */
  public ArrayList<ValueCombination> getRestraintCombinationsList() {
    return (restraintCombinations);
  }

  /**
   * Returns the ValueCombination with the specified label.
   * 
   * @param a The label of the desired ValueCombination.
   * @return The ValueCombination with the specified label.
   */
  public ValueCombination getRestraintCombination(String a) {
    ValueCombination lc;
    ListIterator<ValueCombination> lcs = restraintCombinations.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a)) {
        return (lc);
      }
    }
    return (null);
  }

  /**
   * Removes the specified ValueCombination.
   * 
   * @param a The ValueCombination to be removed.
   */
  public void remove(ValueCombination a) {
    ValueCombination lc;
    ListIterator<ValueCombination> lcs = restraintCombinations.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a.getLabel())) {
        restraintCombinations.remove(lc);
      }
    }
  }

  /**
   * Removes the specified Values.
   * 
   * @param a The Values to be removed.
   */
  public void remove(FemValues a) {
    FemValues lc;
    ListIterator<FemValues> lcs = restraints.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(a.getLabel())) {
        restraints.remove(lc);
      }
    }
  }

  /**
   * Returns the number of Values of this Model.
   * 
   * @return The number of Values of this Model.
   */
  public int getNumberOfRestraints() {
    return (restraints.size());
  }

  /**
   * Returns this Model's Values list.
   * 
   * @return This Model's Values list.
   */
  public ArrayList<FemValues> getRestraintsList() {
    return (restraints);
  }

  /**
   * Returns the Values with the specified label.
   * 
   * @param a The label of the desired Values.
   * @return The Values with the specified label.
   */
  public FemValues getRestraints(String a) {
    FemValues restraint;
    ListIterator<FemValues> lcs = restraints.listIterator();
    while (lcs.hasNext()) {
      restraint = lcs.next();
      if (restraint.getLabel().equals(a)) {
        return (restraint);
      }
    }
    return (null);
  }

  /**
   * Returns the current Value Combination.
   * 
   * @return The current Value Combination label.
   */
  public String getCurrentRestraintCombination() {
    return currentRestraintCombination;
  }

  /**
   * Sets the current Value Combination.
   * 
   * @param lc The current Value Combination to be set.
   */
  public void setCurrentRestraintCombination(String lc) {
    this.currentRestraintCombination = lc;
  }

  // public AnalysisModel getAnalysisModel(String a) {
  // AnalysisModel am;
  // ListIterator<AnalysisModel> ams =
  // super.getAnalysisModelsList().listIterator();
  // while (ams.hasNext()) {
  // am = ams.next();
  // if (am.getLabel().equals(a)) {
  // return (am);
  // }
  // }
  // return (null);
  // }

  /**
   * Returns the discontinuities.
   * 
   * @return the discontinuities
   */
  public ArrayList<DiscontinuityByGfem> getDiscontinuities() {
    return discontinuities;
  }

  /**
   * setWithCrackPropagation.
   * 
   * @param withCrackPropagation the withCrackPropagation to set
   */
  public void setWithCrackPropagation(boolean withCrackPropagation) {
    this.withCrackPropagation = withCrackPropagation;
  }

  /**
   * isWithCrackPropagation.
   * 
   * @return the withCrackPropagation
   */
  public boolean isWithCrackPropagation() {
    return withCrackPropagation;
  }

  /**
   * setOnlyOneCrack.
   * 
   * @param onlyOneCrack the onlyOneCrack to set
   */
  public void setOnlyOneCrack(boolean onlyOneCrack) {
    this.onlyOneCrack = onlyOneCrack;
  }

  /**
   * isOnlyOneCrack.
   * 
   * @return the onlyOneCrack
   */
  public boolean isOnlyOneCrack() {
    return onlyOneCrack;
  }

  /**
   * Method responsible for evaluating the cracks propagation.
   */
  private void evaluateCracksPropagation() {
    for (int i = 0; i < discontinuities.size(); i++) {
      discontinuities.get(i).update();
    }
  }

  /**
   * Method responsible for evaluating the cracks propagation for
   * NewLefmCrackGrowthByGfem.
   * 
   * @author Gabriela Fonseca
   */
  private void evaluateCracksPropagationNewLefm() throws Exception {
    for (int i = 0; i < discontinuitiesNewLefmCrack.size(); i++) {

      NewLefmCrackGrowthByGfem crack = discontinuitiesNewLefmCrack.get(i);

      if (!crack.isDoubleCrackTipAnalysis()) {
        if (i == discontinuitiesNewLefmCrack.size() - 1) {
          crack.update();
        }
      } else if (crack.isDoubleCrackTipAnalysis()) {
        if (i == discontinuitiesNewLefmCrack.size() - 1 || i == discontinuitiesNewLefmCrack.size() - 2) {
          crack.update();
        }
      }
    }
  }

  /**
   * Method responsible for evaluating the cracks nucleation phenomenon.
   */
  private void evaluateCracksNucleation() {
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      if (!elm.isSplit()) {
        if (elm.checksStrainLocalization()) {
          this.discontinuities.add(new DiscontinuityByGfem("D" + (discontinuities.size() + 1), this, elm));
          if (onlyOneCrack) {
            break;
          }
        }
      }
    }
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
    for (int i = 0; i < this.getNumberOfElements(); i++) {
      ((GFemElement) this.getElementsList().get(i)).setDiscontinuityType(discontinuityType);
    }
  }

  public ArrayList<NewLefmCrackGrowthByGfem> getDiscontinuitiesNewLefmCrack() {
    return discontinuitiesNewLefmCrack;
  }

  public boolean isEnrichingNodes() {
    return enrichingNodes;
  }

  public void setEnrichingNodes(boolean enrichingNodes) {
    this.enrichingNodes = enrichingNodes;
  }

  public void setDiscontinuitiesNewLefmCrack(ArrayList<NewLefmCrackGrowthByGfem> discontinuitiesNewLefmCrack) {
    this.discontinuitiesNewLefmCrack = discontinuitiesNewLefmCrack;
  }

  public boolean isKappaCalculation() {
    return kappaCalculation;
  }

  public void setKappaCalculation(boolean kappaCalculation) {
    this.kappaCalculation = kappaCalculation;
  }

  public int getSizeOFGlobalXu() {
    return sizeOfGlobalXu;
  }

  public void setSizeOFGlobalXu(int sizeOFGlobalXu) {
    this.sizeOfGlobalXu = sizeOFGlobalXu;
  }

  public boolean isEnergyNormErrorEstimation() {
    return energyNormErrorEstimation;
  }

  public void setEnergyNormErrorEstimation(boolean energyNormErrorEstimation) {
    this.energyNormErrorEstimation = energyNormErrorEstimation;
  }

  public ArrayList<CrackErrorEstimation> getCrackErrorEstimation() {
    return crackErrorEstimation;
  }

  public void setCrackErrorEstimation(ArrayList<CrackErrorEstimation> crackErrorEstimation) {
    this.crackErrorEstimation = crackErrorEstimation;
  }

  public boolean isAsymptoticProblem() {
    return asymptoticProblem;
  }

  public void setAsymptoticProblem(boolean asymptoticProblem) {
    this.asymptoticProblem = asymptoticProblem;
  }

  public double getKappaParameter() {
    return kappaParameter;
  }

  public void setKappaParameter(double kappaParameter) {
    this.kappaParameter = kappaParameter;
  }

  public boolean isDualProblem() {
    return dualProblem;
  }

  public void setDualProblem(boolean dualProblem) {
    this.dualProblem = dualProblem;
  }

  public double getkI() {
    return kI;
  }

  public void setkI(double kI) {
    this.kI = kI;
  }

  public double getkII() {
    return kII;
  }

  public void setkII(double kII) {
    this.kII = kII;
  }

  public double getRadiusSifs() {
    return radiusSifs;
  }

  public void setRadiusSifs(double radiusSifs) {
    this.radiusSifs = radiusSifs;
  }

  public double getDualkI() {
    return dualkI;
  }

  public void setDualkI(double dualkI) {
    this.dualkI = dualkI;
  }

  public double getDualkII() {
    return dualkII;
  }

  public void setDualkII(double dualkII) {
    this.dualkII = dualkII;
  }
  
  //Túlio - 31/08/24
  
//  public boolean getHasExtraLayers() {
//    return hasExtraLayers;
//  }
//
//  public void setHasExtraLayers(boolean hasExtraLayers) {
//    this.hasExtraLayers = hasExtraLayers;
//  }
//
//  public String getLocalDomainStrategy() {
//    return localDomainStrategy;
//  }
//
//  public void setLocalDomainStrategy(String localDomainStrategy) {
//    this.localDomainStrategy = localDomainStrategy;
//  }
//
//  public boolean getMinimalDomain() {
//    return minimalDomain;
//  }
//
//  public void setMinimalDomain(boolean minimalDomain) {
//    this.minimalDomain = minimalDomain;
//  }
//
//  public String getMeshType() {
//    return meshType;
//  }
//
//  public void setMeshType(String meshType) {
//    this.meshType = meshType;
//  }
//
//  public int getMeshElementDivisionNumber() {
//    return meshElementDivisionNumber;
//  }
//
//  public void setMeshElementDivisionNumber(int meshElementDivisionNumber) {
//    this.meshElementDivisionNumber = meshElementDivisionNumber;
//  }
//
//  public boolean getWithEnrichiment() {
//    return isWithEnrichiment;
//  }
//
//  public void setWithEnrichiment(boolean isWithEnrichiment) {
//    this.isWithEnrichiment = isWithEnrichiment;
//  }
  
  //Túlio - 31/08/24
  
  public int getCrackPropagationSteps() {
    return crackPropagationSteps;
  }

  public void setCrackPropagationSteps(int crackPropagationSteps) {
    this.crackPropagationSteps = crackPropagationSteps;
  } 
  
  //Fim - Túlio

  public boolean isGoalOrientedErrorEstimation() {
    return goalOrientedErrorEstimation;
  }
  
  public void setGoalOrientedErrorEstimation(boolean goalOrientedErrorEstimation) {
    this.goalOrientedErrorEstimation = goalOrientedErrorEstimation;
  }

}