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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.modeldatamanager.DataManagerElementNeighborhood;
import br.ufmg.dees.insane.model.modeldatamanager.NumericalIntegrationDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Class representing a GFEM for discrete crack modelling.
 * 
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class GFemModelDiscreteCrack extends GFemModel {

  private static final long serialVersionUID = 1L;

  private DataManagerElementNeighborhood manager;

  /** This FemModel's discontinuity by GFEM list. */
  private final ArrayList<DiscontinuityByGfem> discontinuities = new ArrayList<DiscontinuityByGfem>();
  private final ArrayList<CrackGrowthByGfem> discontinuities1 = new ArrayList<CrackGrowthByGfem>();

  /** DiscontinuityType. */
  private String discontinuityType;

  /** This Model's NumericalIntegrationDataManager. */
  private NumericalIntegrationDataManager NumericalIntegrationDataManager;

  /**
   * Variable that sets if nucleation phenomena, introduction and propagation of
   * cracks must be evaluated during the analysis.
   */
  private boolean withCrackPropagation = false;

  /**
   * Determines if the simulation of a cohesive crack is made under GFEM
   * approach or SGFEMs
   */

  private String cohesiveCrackMethodApproach;

  /**
   * Determines if the Standard or Linear Heaviside function is used for
   * simulating a cohesive crack
   */

  private String cohesiveCrackHeavisideApproach;

  /**
   * Variable that sets, in the case of nucleation and crack propagation, if
   * only one crack will be nucleated.
   */
  private boolean onlyOneCrack = false;

  /**
   * Defines the crack increment size
   */

  private double crackIncrement = 0.0;

  /**
   * Promotes coupling with cohesive law through the considerations: actual ft =
   * ft * (1 - D); actual Gf = Gf * (1 - D); where D is the current damage at an
   * element where the nucleation or the propagation is accused.
   */

  private double currentDamageForCohesiveLaw = 0.0;

  /**
   * For transition of C-D models
   */

  private double criticalEquivalentStrain = 0.0;

  /**
   * Boolean that identifies if the cohesive model propagates with Heaviside
   * functions only
   */

  private boolean propagationWithOnlyHeavisideFunctions = false;

  /**
   * Integer that establishes how many terms are used to form the basis of
   * enrichment functions in CohesiveCrackTipEnrichment class
   */

  private int numberOfTrigonometricCohesiveFunctions = 1;

  public GFemModelDiscreteCrack() {

  }

  /**
   * This method evaluate a crack propagation. Since in a generic case a crack
   * can propagate through both tips, there are some cases to consider after the
   * call of the method update. If the discontinuity that is propagating is the
   * first crack segment, both tips are checked and two new crack segments are
   * initialized with a constructor from DiscontinuityByGfem. Otherwise, the
   * method checks if the propagation occurs in the last or in the first point,
   * and creates as well a new object DiscontinuityByGfem. Those objects are
   * added to the model's discontinuities list.
   * @throws Exception
   */

  private void evaluateCracksPropagation() throws Exception {
    if (this.propagationWithOnlyHeavisideFunctions) {
      for (int i = 0; i < discontinuities.size(); i++) {
        discontinuities.get(i).updateForPropagationWithHeavisideOnly();
      }
    } else {
      boolean isFirstCrackSeg;
      boolean isLastCrackSeg;
      for (int i = 0; i < discontinuities.size(); i++) {
        // discontinuities.get(i).update();
        if (discontinuities.get(i).isThisTheFirstCrackSegment() || discontinuities.get(i).isThisTheLastCrackSegment()) {
          isFirstCrackSeg = discontinuities.get(i).isThisTheFirstCrackSegment();
          isLastCrackSeg = discontinuities.get(i).isThisTheLastCrackSegment();
          discontinuities.get(i).update();
          if (discontinuities.get(i).isThisTheFirstCrackSegment() != isFirstCrackSeg && discontinuities.get(i).isThisTheLastCrackSegment() != isLastCrackSeg) {
            IPoint3d firstPoint1 = discontinuities.get(i).getNextFirstPoint();
            IPoint3d lastPoint1 = discontinuities.get(i).getFirstPoint();
            IPoint3d firstPoint2 = discontinuities.get(i).getLastPoint();
            IPoint3d lastPoint2 = discontinuities.get(i).getNextLastPoint();
            discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(), discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
                firstPoint1, lastPoint1, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach, discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), true, false,
                discontinuities.get(i).getNextFirstTheta0(), 0.0, discontinuities.get(i).getNextFirstReferenceElement()));
            discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(), discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
                firstPoint2, lastPoint2, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach, discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), false, true, 0.0,
                discontinuities.get(i).getNextLastTheta0(), discontinuities.get(i).getNextLastReferenceElement()));

          } else if (discontinuities.get(i).isThisTheFirstCrackSegment() != isFirstCrackSeg) {
            IPoint3d firstPoint = discontinuities.get(i).getNextFirstPoint();
            IPoint3d lastPoint = discontinuities.get(i).getFirstPoint();
            discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(), discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
                firstPoint, lastPoint, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach, discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), true, false,
                discontinuities.get(i).getNextFirstTheta0(), 0.0, discontinuities.get(i).getNextFirstReferenceElement()));
          } else if (discontinuities.get(i).isThisTheLastCrackSegment() != isLastCrackSeg) {
            IPoint3d firstPoint = discontinuities.get(i).getLastPoint();
            IPoint3d lastPoint = discontinuities.get(i).getNextLastPoint();
            discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(), discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
                firstPoint, lastPoint, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach, discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), false, true, 0.0,
                discontinuities.get(i).getNextLastTheta0(), discontinuities.get(i).getNextLastReferenceElement()));
          }
        }
      }
    }
  }

  /**
   * Method responsible for evaluating the cracks nucleation phenomenon.
   * @throws Exception
   */
  private void evaluateCracksNucleation() throws Exception {
    ListIterator<Element> elements = this.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element elm = elements.next();
      if (!((GFemElementDiscreteCrack) elm).isSplit()) {
        if (((GFemElementDiscreteCrack) elm).checksStrainLocalization()) {
          this.currentDamageForCohesiveLaw = ((GFemElementDiscreteCrack) elm).getCurrentDamageForCohesiveLaw();
          this.criticalEquivalentStrain = ((GFemElementDiscreteCrack) elm).getCriticalEquivalentStrain();
          this.discontinuities.add(new DiscontinuityByGfem("D" + (discontinuities.size() + 1), this, elm, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach));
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
    // this.element.setDiscontinuityType(discontinuityType);
  }

  /**
   * Returns the discontinuities.
   * 
   * @return the discontinuities
   */
  public ArrayList<DiscontinuityByGfem> getDiscontinuities() {
    return discontinuities;
  }

  /**
   * Returns the discontinuities1.
   * 
   * @return the discontinuities1
   */
  public ArrayList<CrackGrowthByGfem> getDiscontinuities1() {
    return discontinuities1;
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
   * @return string that identifies the method used to simulate cohesive crack
   * model (GFEM or SGFEM)
   */

  public String getCohesiveCrackMethodApproach() {
    return cohesiveCrackMethodApproach;
  }

  /**
   * Sets the method used to simulate cohesive crack model (GFEM or SGFEM)
   * 
   * @param cohesiveCrackMethodApproach string that identifies one of the
   * methods
   */

  public void setCohesiveCrackMethodApproach(String cohesiveCrackMethodApproach) {
    this.cohesiveCrackMethodApproach = cohesiveCrackMethodApproach;
  }

  /**
   * @return string that identifies the Heaviside function used to simulate
   * cohesive crack model (Standard or linear)
   */

  public String getCohesiveCrackHeavisideApproach() {
    return cohesiveCrackHeavisideApproach;
  }

  /**
   * Sets the Heaviside function used to simulate cohesive crack model (Standard
   * or Linear)
   * 
   * @param cohesiveCrackHeavisideApproach string that identifies Heaviside
   * function approach
   */

  public void setCohesiveCrackHeavisideApproach(String cohesiveCrackHeavisideApproach) {
    this.cohesiveCrackHeavisideApproach = cohesiveCrackHeavisideApproach;
  }

  public void init() {
    super.init();

    manager = new DataManagerElementNeighborhood(this);
    manager.init();

    // initializing data manager for numerical integration
    if (this.getNumericalIntegrationDataManager() != null) {
      this.getNumericalIntegrationDataManager().init();
    }

  }

  public void update() throws Exception {
    super.update();
//    ((GFemElementDiscreteCrack) this.getElement("1778")).setConverged(true);
//    ((GFemElementDiscreteCrack) this.getElement("1811")).setConverged(true);
//     ((GFemElementDiscreteCrack) this.getElement("885")).setConverged(true);
//    ((GFemElementDiscreteCrack) this.getElement("703")).setConverged(true);
//     ((GFemElementDiscreteCrack) this.getElement("228")).setConverged(true);
//     ((GFemElementDiscreteCrack) this.getElement("491")).setConverged(true);
    if (withCrackPropagation) {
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
  }

  /**
   * @return crackIncrement provided by user
   */

  public double getCrackIncrement() {
    return crackIncrement;
  }

  /**
   * @param crackIncrement provided by user
   */

  public void setCrackIncrement(double crackIncrement) {
    this.crackIncrement = crackIncrement;
  }

  /**
   * Gets the numerical integration data manager.
   * 
   * @return The numerical integration data manager
   */
  public NumericalIntegrationDataManager getNumericalIntegrationDataManager() {
    return NumericalIntegrationDataManager;
  }

  /**
   * @param numericalIntegrationDataManager The numerical integration data
   * manager to set
   */
  public void setNumericalIntegrationDataManager(NumericalIntegrationDataManager numericalIntegrationDataManager) {
    NumericalIntegrationDataManager = numericalIntegrationDataManager;
  }

  public double getCurrentDamageForCohesiveLaw() {
    return currentDamageForCohesiveLaw;
  }

  public void setCurrentDamageForCohesiveLaw(double currentDamageForCohesiveLaw) {
    this.currentDamageForCohesiveLaw = currentDamageForCohesiveLaw;
  }

  public double getCriticalEquivalentStrain() {
    return criticalEquivalentStrain;
  }

  public void setCriticalEquivalentStrain(double criticalEquivalentStrain) {
    this.criticalEquivalentStrain = criticalEquivalentStrain;
  }

  public boolean isPropagationWithOnlyHeavisideFunctions() {
    return propagationWithOnlyHeavisideFunctions;
  }

  public void setPropagationWithOnlyHeavisideFunctions(boolean propagationWithOnlyHeavisideFunctions) {
    this.propagationWithOnlyHeavisideFunctions = propagationWithOnlyHeavisideFunctions;
  }

  public int getNumberOfTrigonometricCohesiveFunctions() {
    return numberOfTrigonometricCohesiveFunctions;
  }

  public void setNumberOfTrigonometricCohesiveFunctions(int numberOfTrigonometricCohesiveFunctions) {
    this.numberOfTrigonometricCohesiveFunctions = numberOfTrigonometricCohesiveFunctions;
  }

}