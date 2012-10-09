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

package br.ufmg.dees.insane.model.bemModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011 */
public class BemModel extends Model implements java.io.Serializable {	

	private static final long serialVersionUID = 1L;

	/** Simple constructor. */
	public BemModel() {
		this.setLabel("BemModel");
	}

	/** {@inheritDoc} */
	public void init() {

		this.initKeys();

		discontinuousElementsInitialization();		

		ListIterator<Node> nodesList = this.getNodesList().listIterator();
		while (nodesList.hasNext()) {

			BemNode node = (BemNode) nodesList.next();

			AnalysisModel am = this.getGlobalAnalysisModel();
			Material mat = this.getMaterialsList().get(0);

			// node first initialization setting the same material,
			// constitutive and analysis model on all model nodes.
			// yet to check alternative ways!!
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(this.getMaterialsList().get(0));
			Representation rep = new Representation(this.getConstitutiveModelsList().get(0), am);
			rep.init();
			rep.setCartesianCoords(node.getPoint());
			rep.getCm().init(rep.getPreviousVariables(), rep.getConstitutiveVariables(), am, mat);
			dgn.setRepresentation(rep);

			node.setDgn(dgn);

			this.add(dgn);

			// ----------------------------------------

			node.clearDOFLables();
			ArrayList<StringPointValues> nodalDOFlabels = this.getGlobalAnalysisModel().getDOFLabels(1);
			StringPointValues newDOFs = new StringPointValues();
			newDOFs = nodalDOFlabels.get(0);
			node.init(newDOFs);	

			// Preparing the maps to save elements coefficients on the degeneration of
			// the collocation point for future use.
			// MAP1, KEY: "COEFFICIENTS" // MAP2, KEY: "ELEMENT LABEL" // MAP3, KEY: "MATRIX LABEL"
			// OBS. WITH IMPLICIT BEM FORMULATION, IT IS NOT USEFUL TO SAVE THIS COEFFICIENTS. 
			HashMap<String, HashMap<String, IMatrix>> nodalMapOfCofficients = new HashMap<String, HashMap<String, IMatrix>>();

			int iDoF = node.getNumberOfDegreesOfFreedom();
			int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();

			IVector nodalEquivalentForces = new IVector(iDoF);
			IVector internal = new IVector(iDIV);
			IVector dualInternal = new IVector(iDIV);

			node.getDgn().getRepresentation().setPreviousVariables("COEFFICIENTS", nodalMapOfCofficients);
			node.getDgn().getRepresentation().setPreviousVariables("EQUIVALENTNODALFORCES", nodalEquivalentForces);
			node.getDgn().getRepresentation().setPreviousVariables(Degeneration.IVAR, internal);
			node.getDgn().getRepresentation().setPreviousVariables(Degeneration.DIVAR, dualInternal);

		}

		ListIterator<Element> elementsList = this.getElementsList().listIterator();
		while (elementsList.hasNext()) {
			BemElement be = (BemElement) elementsList.next();
			for (int n = 0; n < be.getIncidence().size(); n++) {
				be.addDegeneration(((BemNode) be.getIncidence().get(n).getNode()).getDgn());
			}
		}

		// Yet to see a nice place to put this initialization!!
		((BemProblemDriver) this.getProblemDriver()).setIntegrationCriteria(new BemIntegrationCriterionBeer());

	}

	/** Run all initialization procedures for discontinuous elements treatment. */
	public void discontinuousElementsInitialization() {

		ListIterator<Element> elementsList = this.getElementsList().listIterator();
		while (elementsList.hasNext()) {

			BemElement be = (BemElement) elementsList.next();

			be.initLambdaValues();

			double[] lb = be.getShiftLambda();

			// (* ATTENTION! Still only for 2D boundary elements. *)

			if (be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {

				double[] naturalCoords = new double[1];

				naturalCoords[0] = -lb[0];
				ElementNode newElementNode0 = new ElementNode(new BemNode(new IPoint3d(be.getCartesianPointCoords(naturalCoords).toDoubleArray())));

				naturalCoords[0] = lb[1];		
				ElementNode newElementNode1 = new ElementNode(new BemNode(new IPoint3d(be.getCartesianPointCoords(naturalCoords).toDoubleArray())));

				if (lb[0] != 1.0) {

					newElementNode0.getNode().setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
					newElementNode0.getNode().setNodeValues(be.getIncidence().get(0).getNode().getNodeValues());
					this.add(newElementNode0.getNode());

					newElementNode0.setElementNodeValues(be.getIncidence().get(0).getNodeValues());
					be.getIncidence().set(0, newElementNode0);

				}

				if (lb[1] != 1.0) {

					newElementNode1.getNode().setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
					newElementNode1.getNode().setNodeValues(be.getIncidence().get(1).getNode().getNodeValues());
					this.add(newElementNode1.getNode());

					newElementNode1.setElementNodeValues(be.getIncidence().get(1).getNodeValues());
					be.getIncidence().set(1, newElementNode1);

				}
			}

			be.init();

		}		

		//removeNodesWithoutElements();

	}

	/** Checks and removes nodes which don't belong to any element. */
	public void removeNodesWithoutElements() {
		for (int i = 0; i < this.getNodesList().size(); i++) {		
			if (getNodeElements((BemNode) this.getNodesList().get(i)).size() == 0) { this.getNodesList().remove(i); }			
		}		
	}

	/** Initiates the static variables of the node, according the Model Problem Driver. */
	public void initKeys() {
		Node.setNodeLabels(Node.STATE_VARIABLE, this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, this.getProblemDriver().getSecondDerivedStateVariableLabel());
		Node.setNodeLabels(Node.DUAL_VARIABLE, this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + this.getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + this.getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_A, this.getProblemDriver().getCoefficientALabel());
		Node.setNodeLabels(Node.COEFFICIENTS_B, this.getProblemDriver().getCoefficientBLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_C, this.getProblemDriver().getCoefficientCLabel());
	}

	/**Deactivate all internal elements (cells). */
	public void deactivateAllInternalElements() {
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement be = (BemElement) elements.next();
			if (be.isInternal()) { be.setActive(false); }			
		}
	}

	/**Activate all internal elements (cells) and sets the given field and the integration field for each one.
	 * @param fieldLabel A string.*/
	public void activateAllInternalElements(String fieldLabel) {
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement be = (BemElement) elements.next();
			if (be.isInternal()) {
				be.setActive(true);
				be.setFieldLabel(fieldLabel);
			}			
		}
	}

	/** {@inheritDoc} */
	public void clean() {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc} */
	public void cleanResults() {
		// TODO Auto-generated method stub		
	}

	/** {@inheritDoc} */
	public void update() throws Exception {
		this.setChanged();
		this.hasChanged();
		this.notifyObservers(this);
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			node.update();
		}
	}

	/** @param n A Node
	 * @return The nearest active boundary node (self-regular BIEs)  */
	public BemNode getNearestBoundaryNode(BemNode n) {
		if (!n.isInternal() && n.isActive()) {
			return n;
		} else {
			BemNode nearestBoundaryNode = null;
			boolean firstcheck = false; 
			double distance = 0.0;
			ListIterator<Node> nodeslist = this.getNodesList().listIterator();
			while (nodeslist.hasNext()) {
				BemNode tempNode = (BemNode) nodeslist.next();
				if (!tempNode.isInternal() && tempNode.isActive()) {
					double tempDistance = n.getPoint().distance(tempNode.getPoint());			
					if (distance > tempDistance || !firstcheck) {
						nearestBoundaryNode = tempNode;
						distance = tempDistance;
						firstcheck = true;
					}
				}
			}		
			return nearestBoundaryNode;
		}
	}

	/** @param node A BemNode
	 * @return The boundary elements which share the given node. */
	public ArrayList<BemElement> getNodeBoundaryElements(BemNode node) {
		ArrayList<BemElement> bes = new ArrayList<BemElement>();
		ListIterator<Element> elementslist = this.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();
			if (!element.isInternal()) {
				if (element.containNode(node)) {
					bes.add(element);
				}
			}
		}
		return bes;
	}

	/** @param node A BemNode
	 * @return The internal elements which share the given node. */
	public ArrayList<BemElement> getNodeInternalElements(BemNode node) {

		ArrayList<BemElement> bes = new ArrayList<BemElement>();
		ListIterator<Element> elementslist = this.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();
			if (element.isInternal()) {
				if (element.containNode(node)) {
					bes.add(element);
				}
			}
		}
		return bes;

	}

	/** @param node A BemNode
	 * @return The boundary or internal elements which share the given node. */
	public ArrayList<BemElement> getNodeElements(BemNode node) {
		ArrayList<BemElement> bes = new ArrayList<BemElement>();
		ListIterator<Element> elementslist = this.getElementsList().listIterator();
		while (elementslist.hasNext()) {
			BemElement element = (BemElement) elementslist.next();
			if (element.containNode(node)) { bes.add(element); }
		}
		return bes;
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** @param vINcrementalSolution The vector containing the solution. */
	public void addIncrementalStrainSolutionToCM(IVector vINcrementalSolution) {

		ListIterator<Node> nodes = this.getNodesList().listIterator();		
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			IVector vNodalVariables = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);

			if (node.isActive()) {

				for (int j = 0; j < iDIV; j++) {
					int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					double s = vINcrementalSolution.getElement(tempRow);
					vNodalVariables.addElement(j, s);
				}
			}
		}		
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** Evaluates the third BIE using the linear elastic relationship. */
	public void evaluateThirdBIEUsingElasticRelationship() {
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (node.isActive()) {
				evaluateThirdBIEUsingElasticRelationship(node);
			}
		}
	}

	/** Evaluates the third BIE using the linear elastic relationship.
	 *  @param node A BemNode.*/
	public void evaluateThirdBIEUsingElasticRelationship(BemNode node) {

		Material m = node.getDgn().getMaterial();
		BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();		
		String secondBIE = pd.getSecondBieChoice();
		
		IMatrix mE = this.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());

		String thirdBIE = "";
		IVector vThirdVariableVector = null;
		
		if (secondBIE.equals(BemProblemDriver.STRESS_BIE)) {
			
			thirdBIE = Degeneration.IVAR;
			IVector stress = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
			IMatrix mEi = mE.inverse();
			vThirdVariableVector = mEi.mul(stress);
			
		}
		
		if (secondBIE.equals(BemProblemDriver.STRAIN_BIE)) {
			
			thirdBIE = Degeneration.DIVAR;
			IVector strain = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
			vThirdVariableVector = mE.mul(strain);
			
		}	

		node.getDgn().getRepresentation().setPreviousVariables(thirdBIE, vThirdVariableVector);

//		ArrayList<BemElement> cppInternalElements = this.getNodeInternalElements(node);
//
//		// (* If there is an initial field prescribed in the node, S = C:(E - Eo). where E = Ee  + Eo *)		
//		
//		for (int j = 0; j < cppInternalElements.size(); j++) {
//			BemElement e = cppInternalElements.get(j);
//			ElementNode elmNode = e.getIncidence().get(cppInternalElements.get(j).whichNode(n));
//			ArrayList<Double> dpv = e.getElementNodeInternalElementField(elmNode);
//
//			if (dpv != null) {
//
//				double aux = 0.0;
//				if (node.isInternal()) {
//					aux = 1.0 / cppInternalElements.size();
//				} else {
//					aux = 0.5 / cppInternalElements.size();
//				}
//
//				IVector initialField = new IVector(dpv.size());
//				for (int i = 0; i < dpv.size(); i++) { initialField.setElement(i, dpv.get(i)); }
//
//				IVector inelasticStress = new IVector(initialField.getSize());				
//
//				// (* If the initial field is a strain field. *)
//				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
//					inelasticStress = mE.mul(initialField);
//					inelasticStress.scale(aux);
//					elasticStress.sub(inelasticStress);
//				}
//
//				// (* If the initial field is a stress field. *)
//				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
//					inelasticStress = initialField.scale2(aux);
//					elasticStress.sub(inelasticStress);
//				}
//			}
//		}
		
	}

	/** Sets the boundary solution results on the respective nodes. It's stored on:
		 - the calculated displacements values, in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the calculated tractions values, in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
		 OBS. The reverse store procedure is done for the model prescribed values in the methods setvY() and setvSo when assembling system's matrices.
	 * @param vXu The vector containing the solution. */
	public void setBoundarySolutionOnNodes(IVector vXu) {
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();

			if (!element.isInternal() && element.isActive()) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					ElementNode elmnode = element.getIncidence().get(i);
					Node node = elmnode.getNode();
					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
						if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
							if (!elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
								int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
								double dt = vXu.getElement(tempRow);
								elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);
							}
						} else {
							int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
							double du = vXu.getElement(tempRow);
							node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);
						}
					}
				}
			}
		}		
	}


	/** @param vIDisp The vector containing the solution. */
	public void setInternalDisplacementSolutionOnNodes(IVector vIDisp) {
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();

			if (node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
					int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					double du = vIDisp.getElement(tempRow);
					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);
				}
			}
		}
	}

	/** @param vSecondVariableVector The vector containing the solution.
	 *  @param variable The key Degeneration.IVAR or Degeneration.DIVAR. */
	public void setSecondVariableSolutionOnNodes(IVector vSecondVariableVector, String variable) {
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			IVector vDualInternalVariables = new IVector(iDIV);

			if (node.isActive()) {

				for (int j = 0; j < iDIV; j++) {
					int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					double s = vSecondVariableVector.getElement(tempRow);
					vDualInternalVariables.setElement(j, s);
				}
			}
			node.getDgn().getRepresentation().setPreviousVariables(variable, vDualInternalVariables);
		}	
	}

	/** @return A vector with the boundary unknowns solution. */
	public IVector getBoundaryUnknownsSolutionFromNodesAsVector() {
		int nBoundaryNodes = this.getNumberOfActiveBoundaryNodes();
		int iDoF = this.getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vXu = new IVector(nBoundaryNodes * iDoF);
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();

			if (!element.isInternal() && element.isActive()) {

				for (int i = 0; i < element.getIncidence().size(); i++) {
					ElementNode elmnode = element.getIncidence().get(i);
					Node node = elmnode.getNode();
					for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
						if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
							if (!elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
								int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
								double dt = (Double) elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getPointValue(j);
								vXu.setElement(tempRow, dt);
							}
						} else {
							int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
							double du = (Double) node.getNodeValues(Node.STATE_VARIABLE).getPointValue(j);
							vXu.setElement(tempRow, du);
						}
					}
				}
			}
		}
		return vXu;
	}

	/** @return A vector with the displacements of all internal nodes. */
	public IVector getInternalDisplacementSolutionFromNodesAsVector() {
		int nInternalNodes = this.getNumberOfActiveInternalNodes();
		int iDoF = this.getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vIDisp = new IVector(nInternalNodes * iDoF);
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();

			if (node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
					int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					double du = (Double) node.getNodeValues(ElementNode.STATE_VARIABLE).getPointValue(j);
					vIDisp.setElement(tempRow, du);
				}
			}
		}
		return vIDisp;
	}

	/** @param variable The key Degeneration.IVAR or Degeneration.DIVAR.
	 *  @return A vector with the second variables of all nodes. */
	public IVector getSecondVariableSolutionFromNodesAsVector(String variable) {
		int nNodes = this.getNumberOfActiveNodes();
		int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector globalVector = new IVector(nNodes * iDIV);
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				IVector localVector = (IVector) node.getDgn().getRepresentation().getPreviousVariables(variable);
				for (int j = 0; j < iDIV; j++) {
					int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					double ds = localVector.getElement(j);
					globalVector.setElement(tempRow, ds);				
				}
			}
		}
		return globalVector;
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** @return the number of active elements. */
	public int getNumberOfActiveElements() {
		int i = 0;
		for (Iterator<Element> el = this.getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive()) { i++; }
		}
		return i;		
	}

	/** @return the number of active boundary elements. */
	public int getNumberOfActiveBoundaryElements() {
		int i = 0;
		for (Iterator<Element> el = this.getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive() && !e.isInternal()) { i++; }
		}
		return i;		
	}

	/** @return the number of active internal elements. */
	public int getNumberOfActiveInternalElements() {
		int i = 0;
		for (Iterator<Element> el = this.getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive() && e.isInternal()) { i++; }
		}
		return i;	
	}

	/** @return the number of active and inactive boundary elements. */
	public int getNumberOfActiveAndInactiveBoundaryElements() {
		int i = 0;
		for (Iterator<Element> el = this.getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (!e.isInternal()) { i++; }
		}
		return i;		
	}	

	/** @return The number of active and inactive internal elements. */
	public int getNumberOfActiveAndInactiveInternalElements() {
		int i = 0;
		for (Iterator<Element> el = this.getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isInternal()) { i++; }
		}
		return i;	
	}	

	/** @return the number of active nodes. */
	public int getNumberOfActiveNodes() {
		int i = 0;
		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive()) { i++; }
		}
		return i;		
	}

	/** @return the number of active boundary nodes. */
	public int getNumberOfActiveBoundaryNodes() {
		int i = 0;
		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive() && !n.isInternal()) { i++; }
		}
		return i;		
	}

	/** @return the number of active internal nodes. */
	public int getNumberOfActiveInternalNodes() {
		int i = 0;
		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive() && n.isInternal()) { i++; }
		}
		return i;		
	}

	/** @return the number of active and inactive boundary nodes. */
	public int getNumberOfActiveAndInactiveBoundaryNodes() {
		int i = 0;
		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (!n.isInternal()) { i++; }
		}
		return i;		
	}

	/** @return the number of active and inactive internal nodes. */
	public int getNumberOfActiveAndInactiveInternalNodes() {
		int i = 0;
		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isInternal()) { i++; }
		}
		return i;		
	}
	
//	/** @return the number of active and boundary or internal nodes which belongs to a internal element. */
//	public int getNumberOfActiveNodesWhichBelongToAInternalElement() {
//		int i = 0;
//		for (Iterator<Node> nl = this.getNodesList().iterator(); nl.hasNext();) {
//			BemNode n = (BemNode) nl.next();
//			if (n.isActive() && n.getNodeValues().containsKey(BemNode.NonLinearFieldEquations)) { i++; }
//		}
//		return i;		
//	}

}