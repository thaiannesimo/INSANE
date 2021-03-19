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

package br.ufmg.dees.insane.model.gfemmodel.model;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerElementNeighborhood;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * Class representing a GFEM model.
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira, Samuel Silva Penna
 * @since March 2011
 * @version March 2021
 */
public class GFemModel extends FemModel {

  private static final long serialVersionUID = 1L;

  private double penaltyParameter;

  private double kappaParameter;

  private final ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();

  /** This FemModel's current restraintCombination. */
  private String currentRestraintCombination;

  /** This FemModel's restraintCombination list. */
  private final ArrayList<ValueCombination> restraintCombinations = new ArrayList<ValueCombination>();

  /** This FemModel's restraints list. */
  private final ArrayList<FemValues> restraints = new ArrayList<FemValues>();

  private DataManagerElementNeighborhood manager;
  
  /**
   * getEnrichList.
   * @return Enrichment's list.
   */
  public ArrayList<EnrichmentType> getEnrichList() {
    return enrich;
  }

  /**
   * add.
   * @param enrich A kind of enrichment
   */
  public void add(EnrichmentType enrich) {
    this.enrich.add(enrich);
  }

  /**
   * Adds the specified ValueCombination to the ValueCombinations list.
   * @param a The ValueCombination to be added to the ValueCombinations list.
   */
  public void add(ValueCombination a) {
    restraintCombinations.add(a);
  }

  /**
   * Adds the specified ValueCase to the Values list.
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
    
    
    manager = new DataManagerElementNeighborhood(this);
    manager.init();
    
  }

  @Override
  public void update() throws Exception {
    super.update();
  }

  /**
   * Returns the number of RestraintCombinations of this Model.
   * @return The number of RestraintCombinations of this Model.
   */
  public int getNumberOfRestraintCombinations() {
    return (restraintCombinations.size());
  }

  /**
   * Returns this Model's RestraintCombinations list.
   * @return This Model's RestraintCombinations list.
   */
  public ArrayList<ValueCombination> getRestraintCombinationsList() {
    return (restraintCombinations);
  }

  /**
   * Returns the ValueCombination with the specified label.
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
   * @return The number of Values of this Model.
   */
  public int getNumberOfRestraints() {
    return (restraints.size());
  }

  /**
   * Returns this Model's Values list.
   * @return This Model's Values list.
   */
  public ArrayList<FemValues> getRestraintsList() {
    return (restraints);
  }

  /**
   * Returns the Values with the specified label.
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
   * @return The current Value Combination label.
   */
  public String getCurrentRestraintCombination() {
    return currentRestraintCombination;
  }

  /**
   * Sets the current Value Combination.
   * @param lc The current Value Combination to be set.
   */
  public void setCurrentRestraintCombination(String lc) {
    this.currentRestraintCombination = lc;
  }

  /**
   * Gets the penalty parameter.
   * @return penalty parameter
   */
  public double getPenaltyParameter() {
    return penaltyParameter;
  }

  /**
   * Gets the kappa.
   * @return kappa
   */
  public double getKappaParameter() {
    return this.kappaParameter;
  }

  /**
   * Sets the kappa.
   * @param kappa kappa
   */
  public void setKappaParameter(double kappa) {
    this.kappaParameter = kappa;
  }

  /**
   * Sets the penalty parameter.
   * @param penaltyParameter penalty parameter
   */
  public void setPenaltyParameter(double penaltyParameter) {
    this.penaltyParameter = penaltyParameter;
  }

 
}