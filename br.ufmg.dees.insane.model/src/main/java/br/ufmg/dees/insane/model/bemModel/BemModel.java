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
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011 */
public class BemModel extends Model implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	private boolean infiniteDomain = false;

	/** @return the infiniteDomain. */
	public boolean hasInfiniteDomain() {
		return infiniteDomain;
	}

	/** @param infiniteDomain the infiniteDomain to set. */
	public void setInfiniteDomain(boolean infiniteDomain) {
		this.infiniteDomain = infiniteDomain;
	}

	/** {@inheritDoc} */
	public void init() {

		this.initKeys();

		elementsInit();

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

			// Temporary, yet to see a better way to initialize it.
			if (this.getDegenerationsList().size() == 0) {
				this.add(dgn);
				this.getDegenerationsList().get(0).setLabel("D1");
			}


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
	public void elementsInit() {

		ListIterator<Element> elementsList = this.getElementsList().listIterator();
		while (elementsList.hasNext()) {

			BemElement be = (BemElement) elementsList.next();

			be.initDefaultLambdaValues();

			// (* ATTENTION! Still only for 2D boundary elements. *)
			if (be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {

				double[] lb = be.getShiftLambda();

				double[] naturalCoords = new double[1];				

				naturalCoords[0] = -lb[0];
				BemNode newNode0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(naturalCoords).toDoubleArray()));

				naturalCoords[0] = lb[1];		
				BemNode newNode1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(naturalCoords).toDoubleArray()));

				if (lb[0] != 1.0) {
					newNode0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(0).setNode(newNode0);					
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(0));				
					this.add(newNode0);
				}

				if (lb[1] != 1.0) {
					newNode1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(1).setNode(newNode1);
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(1));
					this.add(newNode1);
				}

			}

			be.init();

		}

		removeNodesWithoutBoundaryElementsAndUpdateAllBoundaryConditions();

	}

	/** Checks and removes nodes which don't belong to any element. */
	public void removeNodesWithoutBoundaryElementsAndUpdateAllBoundaryConditions() {
		
		ListIterator<Node> nodesList = this.getNodesList().listIterator();
		while (nodesList.hasNext()) {
			BemNode node = (BemNode) nodesList.next();
			if (!node.isInternal()) {
				ArrayList<BemElement> nodeElements = getNodeBoundaryElements(node);
				if (nodeElements.size() == 0) { nodesList.remove(); }
				if (nodeElements.size() == 1) {
					BemElement be = nodeElements.get(0);
					int loc = be.whichNode(node);
					if (be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {
						if (loc != 2) {
							setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(be.whichNode(node)));		
						}
					}					
				}						
			}			
		}
	}

	/** Sets the right essential boundary condition based on the discontinuous element natural condition.
	 * @param elmNode A ElementNode. */
	public void setBoundaryConditionForNewDiscontinuousNode(ElementNode elmNode) {

		if (elmNode.getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {

			int size = elmNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getSize();		
			BooleanPointValues bpv = new BooleanPointValues();
			for (int j = 0; j < size; j++) {
				if (elmNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
					bpv.addPointValue(false);
				} else {
					bpv.addPointValue(true);
				}
			}
			elmNode.getNode().setNodeValues(Node.RESTRAINTS, bpv);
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

	/**Activate all internal elements (cells) and sets the given field as the integration field for each one.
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

	/**Evaluates the third BIE using the linear elastic relationship.
	 * @param variable The known second variable. */
	public void evaluateThirdBIEUsingElasticRelationship(String variable) {
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (node.isActive()) {
				evaluateThirdBIEUsingElasticRelationship(node, variable);
			}
		}
	}

	/** Evaluates the third BIE using the linear elastic relationship.
	 *  @param node A BemNode.
	 *  @param variable The known second variable. */
	public void evaluateThirdBIEUsingElasticRelationship(BemNode node, String variable) {

		Material m = node.getDgn().getMaterial();

		IMatrix mE = this.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());

		String thirdBIE = "";
		IVector vThirdVariableVector = null;

		if (variable.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE)) {

			thirdBIE = Degeneration.IVAR;
			IVector stress = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
			IMatrix mEi = mE.inverse();
			vThirdVariableVector = mEi.mul(stress);

		}

		if (variable.equals(BemProblemDriver.INTERNAL_VARIABLE_BIE)) {

			thirdBIE = Degeneration.DIVAR;
			IVector strain = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
			vThirdVariableVector = mE.mul(strain);

		}

		node.getDgn().getRepresentation().setPreviousVariables(thirdBIE, vThirdVariableVector);


		// ATTENTION! RELATION STILL NOT WORKING WITH INITIAL FIELDS.
		//
		//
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

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** Sets the boundary solution results on the respective nodes. It's stored on:
		 - the calculated displacements values, in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the calculated tractions values, in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
	 * @param vXu The vector containing the solution. */
	public void setBoundarySolutionOnNodes(IVector vXu) {

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();

			if (!node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
					if (!node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
						int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
						double du = vXu.getElement(tempRow);
						node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);
					}
				}
			}
		}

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
						}
					}
				}
			}
		}
	}

	/**@param node A BemNode.
	 * @param nodalSolution The vector containing the nodal solution.
	 * @param key A string defining where to store the nodal solution.*/
	public void setSolutionOnNode(BemNode node, IVector nodalSolution, String key) {

		for (int j = 0; j < nodalSolution.getSize(); j++) {
			double du = nodalSolution.getElement(j);
			node.getNodeValues(key).setPointValueAsDouble(j, du);
		}

	}

	/**@param node A BemNode.
	 * @param nodalSolution The vector containing the nodal solution.
	 * @param key A string defining where to store the nodal solution.*/
	public void setSolutionOnNodeDegenerationPreviousVariables(BemNode node, IVector nodalSolution, String key) {

		node.getDgn().getRepresentation().setPreviousVariables(key, nodalSolution);

	}

	/**@param vIDisp The vector containing the solution for internal displacements. */
	public void setInternalDisplacementSolutionOnNodes(IVector vIDisp) {

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive() && node.isInternal()) {

				int size = node.getNodeValues(Node.EQUATIONS).getSize();
				int iRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(0) - 1;
				IVector vNodalDisp = vIDisp.getVector(iRow, size);

				setSolutionOnNode(node, vNodalDisp, Node.STATE_VARIABLE);

			}
		}
	}

	/**@param vSecondVariableVector The vector containing the solution for the second BIE.
	 * @param key The key defining where to store the solution. (Degeneration.IVAR or Degeneration.DIVAR.) */
	public void setSecondVariableSolutionOnNodes(IVector vSecondVariableVector, String key) {

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				int size = node.getNodeValues(Node.DIVEQUATIONS).getSize();
				int iRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
				IVector vNodalSecondVariables = vSecondVariableVector.getVector(iRow, size);

				setSolutionOnNodeDegenerationPreviousVariables(node, vNodalSecondVariables, key);

			}
		}
	}

	/**@return A vector with the boundary unknowns solution. */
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


	/**@return A vector with the displacements of all internal nodes.
	 * Attention: The order of the values follows the NodesList order! Not any numbered equation. */
	public IVector getInternalDisplacementSolutionFromNodesAsVector() {		

		IVector vIDisp = new IVector(0);

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive() && node.isInternal()) {

				int size = node.getNodeValues(ElementNode.STATE_VARIABLE).getSize();
				IVector vNodalDisp = new IVector(size);

				for (int j = 0; j < size; j++) {
					vNodalDisp.setElement(j, (Double) node.getNodeValues(ElementNode.STATE_VARIABLE).getPointValue(j));
				}

				vIDisp.expands(vNodalDisp);

			}
		}		

		return vIDisp;
	}

	/**@param key A string defining which solution (Degeneration.IVAR or Degeneration.DIVAR).
	 * @return A vector with the solution of all nodes.
	 * Attention: The order of the values follows the NodesList order! Not any numbered equation. */
	public IVector getSecondVariableSolutionFromNodesAsVector(String key) {		

		IVector vSecondVariables = new IVector(0);

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				IVector vNodalSecondVariable = (IVector) node.getDgn().getRepresentation().getPreviousVariables(key);

				vSecondVariables.expands(vNodalSecondVariable);

			}
		}		

		return vSecondVariables;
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

	@Override
	public String toString() {
		String s = "";
		BemProblemDriver pd = (BemProblemDriver) this.getProblemDriver();
		s +=  this.getLabel() + "\n\n";
		s += "1st: " + pd.getFirstBieChoice() + "\t2nd: " + pd.getSecondBieKey();
		if (pd.getInitialFieldLabel() != null) { s += "\tInitialField: " + pd.getInitialFieldLabel(); }
		s += "\n" + this.getGlobalAnalysisModel().getClass().getSimpleName();
		s += "\n\n";
		s += "Nodes: " + this.getNodesList().size() + "\n";
		s += " - Boundary: " + this.getNumberOfActiveAndInactiveBoundaryNodes() + " (" + this.getNumberOfActiveBoundaryNodes() + " active)\n";
		s += " - Internal: " + this.getNumberOfActiveAndInactiveInternalNodes() + " (" + this.getNumberOfActiveInternalNodes() + " active)\n\n";
		s += "Elements: " + this.getElementsList().size() + "\n";
		s += " - Boundary: " + this.getNumberOfActiveAndInactiveBoundaryElements()
				+ " (" + this.getNumberOfActiveBoundaryElements() + " active" + printNumberOfBoundaryElementsPerShape(this) + ")\n";
		s += " - Internal: " + this.getNumberOfActiveAndInactiveInternalElements()
				+ " (" + this.getNumberOfActiveInternalElements() + " active" + printNumberOfInternalElementsPerShape(this) + "))";
		return s;
	}

	/** Print how many boundary elements per shape.
	 * @param model A BemModel.
	 * @return A string to be printed. */
	public static String printNumberOfBoundaryElementsPerShape(BemModel model) {		
		String st = "";
		for (Iterator<Shape> sl = model.getShapesList().iterator(); sl.hasNext();) {
			Shape s = sl.next(); int i = 0;
			for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
				BemElement e = (BemElement) el.next();
				if (!e.isInternal() && e.getShape().equals(s)) { i++; }
			}
			if (i != 0) { st += ", " + i + " " + s.getClass().getSimpleName(); }
		}
		return st;		
	}

	/** Print how many internal elements per shape.
	 * @param model A BemModel.
	 * @return A string to be printed. */
	public static String printNumberOfInternalElementsPerShape(BemModel model) {		
		String st = "";
		for (Iterator<Shape> sl = model.getShapesList().iterator(); sl.hasNext();) {
			Shape s = sl.next(); int i = 0;
			for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
				BemElement e = (BemElement) el.next();
				if (e.isInternal() && e.getShape().equals(s)) { i++; }
			}
			if (i != 0) { st += ", " + i + " " + s.getClass().getSimpleName(); }
		}
		return st;		
	}

}