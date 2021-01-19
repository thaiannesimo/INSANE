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
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * Class representing a GFEM model.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since March 2011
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

	/** This FemModel's discontinuity by GFEM list. */
	private final ArrayList<DiscontinuityByGfem> discontinuities = new ArrayList<DiscontinuityByGfem>();
	private final ArrayList<LefmCrackGrowthByGfem> discontinuitiesLefmCrack = new ArrayList<LefmCrackGrowthByGfem>();

	/** DiscontinuityType */
	private String discontinuityType;

	/**
	 * Variable that sets if nucleation phenomena, introduction and propagation of
	 * cracks must be evaluated during the analysis.
	 */
	private boolean withCrackPropagation = false;

	/**
	 * Variable that sets, in the case of nucleation and crack propagation, if only
	 * one crack will be nucleated.
	 */
	private boolean onlyOneCrack = false;

	/**
	 * Determines if the simulation of a cohesive crack is made under GFEM approach
	 * or SGFEMs
	 */

	private String cohesiveCrackMethodApproach;

	/**
	 * Determines if the Standard or Linear Heaviside function is used for
	 * simulating a cohesive crack
	 */

	private String cohesiveCrackHeavisideApproach;

	/**
	 * @return Enrichment's list.
	 */
	public ArrayList<EnrichmentType> getEnrichList() {
		return enrich;
	}

	/**
	 * @param enrich A kind of enrichment
	 */
	public void add(EnrichmentType enrich) {
		this.enrich.add(enrich);
	}

	/**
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

	@Override
	public void update() throws Exception {
		super.update();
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
	 * Adds the specified ValueCombination to the ValueCombinations list.
	 * 
	 * @param a The ValueCombination to be added to the ValueCombinations list.
	 */
	public void add(ValueCombination a) {
		restraintCombinations.add(a);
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

	/**
	 * Gets the penalty parameter.
	 * 
	 * @return penalty parameter
	 */
	public double getPenaltyParameter() {
		return penaltyParameter;
	}

	/**
	 * Gets the kappa.
	 * 
	 * @return kappa
	 */
	public double getKappaParameter() {
		return this.kappaParameter;
	}

	/**
	 * Sets the kappa.
	 * 
	 * @param kappa kappa
	 */
	public void setKappaParameter(double kappa) {
		this.kappaParameter = kappa;
	}

	/**
	 * Sets the penalty parameter.
	 * 
	 * @param penaltyParameter penalty parameter
	 */
	public void setPenaltyParameter(double penaltyParameter) {
		this.penaltyParameter = penaltyParameter;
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
	 * @return the discontinuities
	 */
	public ArrayList<DiscontinuityByGfem> getDiscontinuities() {
		return discontinuities;
	}

	/**
	 * @return the discontinuities
	 */
	public ArrayList<LefmCrackGrowthByGfem> getDiscontinuitiesLefmCrack() {
		return discontinuitiesLefmCrack;
	}

	/**
	 * @param withCrackPropagation the withCrackPropagation to set
	 */
	public void setWithCrackPropagation(boolean withCrackPropagation) {
		this.withCrackPropagation = withCrackPropagation;
	}

	/**
	 * @return the withCrackPropagation
	 */
	public boolean isWithCrackPropagation() {
		return withCrackPropagation;
	}

	/**
	 * @param onlyOneCrack the onlyOneCrack to set
	 */
	public void setOnlyOneCrack(boolean onlyOneCrack) {
		this.onlyOneCrack = onlyOneCrack;
	}

	/**
	 * @return the onlyOneCrack
	 */
	public boolean isOnlyOneCrack() {
		return onlyOneCrack;
	}

	/**
	 * This method evaluate a crack propagation. Since in a generic case a crack can
	 * propagate through both tips, there are some cases to consider after the call
	 * of the method update. If the discontinuity that is propagating is the first
	 * crack segment, both tips are checked and two new crack segments are
	 * initialized with a constructor from DiscontinuityByGfem. Otherwise, the
	 * method checks if the propagation occurs in the last or in the first point,
	 * and creates as well a new object DiscontinuityByGfem. Those objects are added
	 * to the model's discontinuities list.
	 */

	private void evaluateCracksPropagation() {
		boolean isFirstCrackSeg;
		boolean isLastCrackSeg;
		for (int i = 0; i < discontinuities.size(); i++) {
//			discontinuities.get(i).update();
			if (discontinuities.get(i).isThisTheFirstCrackSegment()
					|| discontinuities.get(i).isThisTheLastCrackSegment()) {
				isFirstCrackSeg = discontinuities.get(i).isThisTheFirstCrackSegment();
				isLastCrackSeg = discontinuities.get(i).isThisTheLastCrackSegment();
				discontinuities.get(i).update();
				if (discontinuities.get(i).isThisTheFirstCrackSegment() != isFirstCrackSeg
						&& discontinuities.get(i).isThisTheLastCrackSegment() != isLastCrackSeg) {
					IPoint3d firstPoint1 = discontinuities.get(i).getNextFirstPoint();
					IPoint3d lastPoint1 = discontinuities.get(i).getFirstPoint();
					IPoint3d firstPoint2 = discontinuities.get(i).getLastPoint();
					IPoint3d lastPoint2 = discontinuities.get(i).getNextLastPoint();
					discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(),
							discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
							firstPoint1, lastPoint1, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach,
							discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), true, false,
							discontinuities.get(i).getNextFirstTheta0(), 0.0,
							discontinuities.get(i).getNextFirstReferenceElement()));
					discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(),
							discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
							firstPoint2, lastPoint2, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach,
							discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), false, true, 0.0,
							discontinuities.get(i).getNextLastTheta0(),
							discontinuities.get(i).getNextLastReferenceElement()));

				} else if (discontinuities.get(i).isThisTheFirstCrackSegment() != isFirstCrackSeg) {
					IPoint3d firstPoint = discontinuities.get(i).getNextFirstPoint();
					IPoint3d lastPoint = discontinuities.get(i).getFirstPoint();
					discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(),
							discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
							firstPoint, lastPoint, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach,
							discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), true, false,
							discontinuities.get(i).getNextFirstTheta0(), 0.0,
							discontinuities.get(i).getNextFirstReferenceElement()));
				} else if (discontinuities.get(i).isThisTheLastCrackSegment() != isLastCrackSeg) {
					IPoint3d firstPoint = discontinuities.get(i).getLastPoint();
					IPoint3d lastPoint = discontinuities.get(i).getNextLastPoint();
					discontinuities.add(new DiscontinuityByGfem(discontinuities.get(i).getReferenceCrackLabel(),
							discontinuities.get(i).getReferenceCrackLabel() + "-" + (discontinuities.size() + 1),
							firstPoint, lastPoint, this, cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach,
							discontinuities.get(i).getAllNodesEnrichedWithHeaviside(), false, true, 0.0,
							discontinuities.get(i).getNextLastTheta0(),
							discontinuities.get(i).getNextLastReferenceElement()));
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
					this.discontinuities.add(new DiscontinuityByGfem("D" + (discontinuities.size() + 1), this, elm,
							cohesiveCrackMethodApproach, cohesiveCrackHeavisideApproach));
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

	/**
	 * Method responsible for evaluating the cracks propagation for
	 * LEFMcrackGrowthByGfem
	 */
	private void evaluateCracksPropagationLEFM() throws Exception {
		for (int i = 0; i < discontinuitiesLefmCrack.size(); i++) {
			discontinuitiesLefmCrack.get(i).update();
		}
	}

	/**
	 * @return string that identifies the method used to simulate cohesive crack
	 *         model (GFEM or SGFEM)
	 */

	public String getCohesiveCrackMethodApproach() {
		return cohesiveCrackMethodApproach;
	}

	/**
	 * Sets the method used to simulate cohesive crack model (GFEM or SGFEM)
	 * 
	 * @param cohesiveCrackMethodApproach string that identifies one of the methods
	 */

	public void setCohesiveCrackMethodApproach(String cohesiveCrackMethodApproach) {
		this.cohesiveCrackMethodApproach = cohesiveCrackMethodApproach;
	}

	/**
	 * @return string that identifies the Heaviside function used to simulate
	 *         cohesive crack model (Standard or linear)
	 */

	public String getCohesiveCrackHeavisideApproach() {
		return cohesiveCrackHeavisideApproach;
	}

	/**
	 * Sets the Heaviside function used to simulate cohesive crack model (Standard
	 * or Linear)
	 * 
	 * @param cohesiveCrackHeavisideApproach string that identifies Heaviside
	 *                                       function approach
	 */

	public void setCohesiveCrackHeavisideApproach(String cohesiveCrackHeavisideApproach) {
		this.cohesiveCrackHeavisideApproach = cohesiveCrackHeavisideApproach;
	}

}