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
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL1;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.model.femModel.shape.BT3;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011 */
public class BemModel extends Model implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	private boolean infiniteDomain = false;

	private boolean constantDomainLoad = false;
	private IVector constantDomainLoadValue;

	/** @return the infiniteDomain. */
	public boolean hasInfiniteDomain() { return infiniteDomain; }

	/** @return the constantDomainLoad. */
	public boolean hasConstantDomainLoad() { return constantDomainLoad; }

	/** @return the constantDomainLoadValue. */
	public IVector getConstantDomainLoadValue() { return constantDomainLoadValue; }

	/** @param infiniteDomain the infiniteDomain to set. */
	public void setInfiniteDomain(boolean infiniteDomain) { this.infiniteDomain = infiniteDomain; }

	/** @param constantDomainLoad the constantDomainLoad to set. */
	public void setConstantDomainLoad(boolean constantDomainLoad) { this.constantDomainLoad = constantDomainLoad; }

	/** @param constantDomainLoadValue the constantDomainLoadValue to set. */
	public void setConstantDomainLoadValue(IVector constantDomainLoadValue) { this.constantDomainLoadValue = constantDomainLoadValue; }

	@Override
	public void init() {

		setLabel(this.getClass().getSimpleName());

		initKeys();

		elementsInit();

		ListIterator<Node> nodesList = getNodesList().listIterator();
		while (nodesList.hasNext()) {

			BemNode node = (BemNode) nodesList.next();
			node.init(getGlobalAnalysisModel(), getMaterialsList().get(0), getConstitutiveModelsList().get(0));

			// Temporary, yet to see a better way to initialize it.
			if (getDegenerationsList().size() == 0) {
				this.add(node.getDgn());
			}

		}

		ListIterator<Element> elementsList = getElementsList().listIterator();
		while (elementsList.hasNext()) {
			BemElement be = (BemElement) elementsList.next();
			for (int n = 0; n < be.getIncidence().size(); n++) {
				be.addDegeneration(((BemNode) be.getIncidence().get(n).getNode()).getDgn());
			}
		}

		// Yet to see a nice place to put this initialization!!
		((BemProblemDriver) getProblemDriver()).setIntegrationCriteria(new BemIntegrationCriterionBeer());

	}

	/** Run all initialization procedures for discontinuous elements treatment. */
	public void elementsInit() {

		ListIterator<Element> elementsList = getElementsList().listIterator();
		while (elementsList.hasNext()) {

			BemElement be = (BemElement) elementsList.next();

			be.getDegenerations().clear();

			be.initDefaultLambdaValues();

			if (be.getShape() instanceof BL2) {

				double d1 = be.getShiftLambda()[0];
				double d2 = be.getShiftLambda()[1];

				BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1}).toDoubleArray()));
				BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2}).toDoubleArray()));

				if (d1 != 1.0) {
					newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(0).setNode(newIncidence0);
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(0));
					this.add(newIncidence0);
				}

				if (d2 != 1.0) {
					newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(1).setNode(newIncidence1);
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(1));
					this.add(newIncidence1);
				}

			}

			if (be.getShape() instanceof BL3) {

				double d1 = be.getShiftLambda()[0];
				double d2 = be.getShiftLambda()[1];

				BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1}).toDoubleArray()));
				BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2}).toDoubleArray()));

				if (d1 != 1.0) {
					newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(0).setNode(newIncidence0);
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(0));
					this.add(newIncidence0);
				}
				if (d2 != 1.0) {
					newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
					be.getIncidence().get(1).setNode(newIncidence1);
					//setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(1));
					this.add(newIncidence1);
				}

			}
			
			if (be.getShape() instanceof BT3) {
				
				double d1 = be.getShiftLambda()[0];
				double d2 = be.getShiftLambda()[1];
				double d3 = be.getShiftLambda()[2];
				
				if ( d1 != 0.0 || d2 != 0.0 || d3 != 0.0) {
					
					BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{(1.0 - d2 - d3), d2}).toDoubleArray())); newIncidence0.setInternal(true);
					BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{d1, (1.0 - d1 - d3)}).toDoubleArray())); newIncidence1.setInternal(true);
					BemNode newIncidence2 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{d1, d2}).toDoubleArray())); newIncidence2.setInternal(true);
					
					if (d2 != 0.0 || d3 != 0.0) {
						newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(0).setNode(newIncidence0);
						this.add(newIncidence0);
					}
					if (d1 != 1.0 || d3 != 1.0) {
						newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(1).setNode(newIncidence1);
						this.add(newIncidence1);
					}
					if (d1 != 1.0 || d2 != 1.0) {
						newIncidence2.setLabel(be.getIncidence().get(2).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(2).setNode(newIncidence2);
						this.add(newIncidence2);
					}					
				}				
			}

			if (be.getShape() instanceof BQ4) {

				double d1 = be.getShiftLambda()[0];
				double d2 = be.getShiftLambda()[1];
				double d3 = be.getShiftLambda()[2];
				double d4 = be.getShiftLambda()[3];

				if (d1 != 1.0 || d2 != 1.0 || d3 != 1.0 || d4 != 1.0) {

					BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1, -d3}).toDoubleArray())); newIncidence0.setInternal(true);
					BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2, -d3}).toDoubleArray())); newIncidence1.setInternal(true);
					BemNode newIncidence2 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2, +d4}).toDoubleArray())); newIncidence2.setInternal(true);
					BemNode newIncidence3 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1, +d4}).toDoubleArray())); newIncidence3.setInternal(true);

					if (d1 != 1.0 || d3 != 1.0) {
						newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(0).setNode(newIncidence0);
						this.add(newIncidence0);
					}
					if (d2 != 1.0 || d3 != 1.0) {
						newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(1).setNode(newIncidence1);
						this.add(newIncidence1);
					}
					if (d2 != 1.0 || d4 != 1.0) {
						newIncidence2.setLabel(be.getIncidence().get(2).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(2).setNode(newIncidence2);
						this.add(newIncidence2);
					}
					if (d1 != 1.0 || d4 != 1.0) {
						newIncidence3.setLabel(be.getIncidence().get(3).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(3).setNode(newIncidence3);
						this.add(newIncidence3);
					}
				}
			}

			if (be.getShape() instanceof BQ8) {

				double d1 = be.getShiftLambda()[0];
				double d2 = be.getShiftLambda()[1];
				double d3 = be.getShiftLambda()[2];
				double d4 = be.getShiftLambda()[3];

				if (d1 != 1.0 || d2 != 1.0 || d3 != 1.0 || d4 != 1.0) {

					BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1, -d3}).toDoubleArray())); newIncidence0.setInternal(true);
					BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2, -d3}).toDoubleArray())); newIncidence1.setInternal(true);
					BemNode newIncidence2 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2, +d4}).toDoubleArray())); newIncidence2.setInternal(true);
					BemNode newIncidence3 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1, +d4}).toDoubleArray())); newIncidence3.setInternal(true);

					BemNode newIncidence4 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{0, -d3}).toDoubleArray())); newIncidence4.setInternal(true);
					BemNode newIncidence5 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{+d2, 0}).toDoubleArray())); newIncidence5.setInternal(true);
					BemNode newIncidence6 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{0, +d4}).toDoubleArray())); newIncidence6.setInternal(true);
					BemNode newIncidence7 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[]{-d1, 0}).toDoubleArray())); newIncidence7.setInternal(true);

					if (d1 != 1.0 || d3 != 1.0) {
						newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(0).setNode(newIncidence0);
						this.add(newIncidence0);
					}
					if (d2 != 1.0 || d3 != 1.0) {
						newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(1).setNode(newIncidence1);
						this.add(newIncidence1);
					}
					if (d2 != 1.0 || d4 != 1.0) {
						newIncidence2.setLabel(be.getIncidence().get(2).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(2).setNode(newIncidence2);
						this.add(newIncidence2);
					}
					if (d1 != 1.0 || d4 != 1.0) {
						newIncidence3.setLabel(be.getIncidence().get(3).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(3).setNode(newIncidence3);
						this.add(newIncidence3);
					}
					if (d3 != 1.0) {
						newIncidence4.setLabel(be.getIncidence().get(4).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(4).setNode(newIncidence4);
						this.add(newIncidence4);
					}
					if (d2 != 1.0) {
						newIncidence5.setLabel(be.getIncidence().get(5).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(5).setNode(newIncidence5);
						this.add(newIncidence5);
					}
					if (d4 != 1.0) {
						newIncidence6.setLabel(be.getIncidence().get(6).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(6).setNode(newIncidence6);
						this.add(newIncidence6);
					}
					if (d1 != 1.0) {
						newIncidence7.setLabel(be.getIncidence().get(7).getNode().getLabel() + be.getLabel());
						be.getIncidence().get(7).setNode(newIncidence7);
						this.add(newIncidence7);
					}
				}
			}

			be.init();

			if (be instanceof BemConstantElement) {
				((BemConstantElement) be).removeInternalNodesWithNoMoreElement(this);
			}

		}

		addBoundaryElementsIncidencesAsModelNodes();

		removeNodesWithoutElementsAndUpdateAllBoundaryConditions();

	}

	/** Checks and removes nodes which don't belong to any element. */
	public void removeNodesWithoutElementsAndUpdateAllBoundaryConditions() {

		ListIterator<Node> nodesList = getNodesList().listIterator();
		while (nodesList.hasNext()) {
			BemNode node = (BemNode) nodesList.next();
			if (!node.isDetached()) {
				ArrayList<BemElement> nodeElements = getNodeElements(node);
				if (nodeElements.size() == 0) { nodesList.remove(); }
				if (nodeElements.size() == 1) {
					BemElement be = nodeElements.get(0);
					int loc = be.coincidesWithWhichIncidence(node);
					if (be.getShape() instanceof BL1 || be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {
						if (loc != 2) {
							setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(be.coincidesWithWhichIncidence(node)));
						}
					}
				}
			}

		}
	}

	/** Checks and adds element incidences in model as nodes. */
	public void addBoundaryElementsIncidencesAsModelNodes() {

		ListIterator<Element> elementsList = getElementsList().listIterator();
		while (elementsList.hasNext()) {
			BemElement e = (BemElement) elementsList.next();
			for (int i = 0; i < e.getIncidence().size(); i++) {
				ArrayList<Node> nodesList = getNodesList();
				if (!nodesList.contains(e.getIncidence().get(i).getNode())) {
					nodesList.add(e.getIncidence().get(i).getNode());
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
		Node.setNodeLabels(Node.STATE_VARIABLE, getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, getProblemDriver().getSecondDerivedStateVariableLabel());
		Node.setNodeLabels(Node.DUAL_VARIABLE, getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + getProblemDriver().getStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + getProblemDriver().getDerivedStateVariableLabel());
		Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + getProblemDriver().getDualVariableLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_A, getProblemDriver().getCoefficientALabel());
		Node.setNodeLabels(Node.COEFFICIENTS_B, getProblemDriver().getCoefficientBLabel());
		Node.setNodeLabels(Node.COEFFICIENTS_C, getProblemDriver().getCoefficientCLabel());
	}

	/**Deactivate all internal elements (cells). */
	public void deactivateAllInternalElements() {
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next();
			if (e.isInternal()) { e.setActive(false); }
		}
	}

	/**Activate all internal elements (cells) and sets the given field as the integration field for each one.
	 * @param fieldLabel A string.*/
	public void activateAllInternalElements(String fieldLabel) {
		ListIterator<Element> elements = getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement be = (BemElement) elements.next();
			if (be.isInternal()) {
				be.setActive(true);
				be.setFieldLabel(fieldLabel);
			}
		}
	}

	@Override
	public void clean() {
		// TODO Auto-generated method stub
	}

	@Override
	public void cleanResults() {
		// TODO Auto-generated method stub
	}

	@Override
	public void update() throws Exception {
		setChanged();
		hasChanged();
		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			node.update();
		}
		this.notifyObservers(this);
	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** @param n A Node
	 * @return The nearest active boundary node (self-regular BIEs)  */
	public BemNode getNearestBoundaryNode(BemNode n) {
		if (!n.isInternal() && n.isActive()) {
			return n;
		} else {
			BemNode nearestBoundaryNode = null;
			boolean firstcheck = false;
			double distance = 0.0;
			ListIterator<Node> nodeslist = getNodesList().listIterator();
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

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** @param node A BemNode
	 * @return The elements which share the given node. */
	public ArrayList<BemElement> getNodeElements(BemNode node) {

		ArrayList<BemElement> ne = new ArrayList<BemElement>();

		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next();

			if (e.containNodeAsIncidence(node)) {
				ne.add(e);
			}


		}

		return ne;

	}

	/** @param node A BemNode
	 * @return The boundary elements which share the given node. */
	public ArrayList<BemElement> getNodeBoundaryElements(BemNode node) {

		ArrayList<BemElement> nbe = new ArrayList<BemElement>();

		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next();
			if (!e.isInternal() && e.containNodeAsIncidence(node)) {
				nbe.add(e);
			}
		}

		return nbe;

	}

	/** @param node A BemNode
	 * @return The internal elements which share the given node. */
	public ArrayList<BemElement> getNodeInternalElements(BemNode node) {

		ArrayList<BemElement> nie = new ArrayList<BemElement>();

		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next();

			if (e.isInternal() && e.containNodeAsIncidence(node)) {
				nie.add(e);
			} else
				if (e instanceof BemConstantElement && e.isInternal() && ((BemConstantElement) e).checkIfSingular(node)) {
					nie.add(e);
				}

		}

		return nie;

	}

	/** @param node A BemNode
	 * @return The inactive internal elements which share the given node. */
	public ArrayList<BemElement> getNodeInactiveInternalElements(BemNode node) {

		ArrayList<BemElement> niie = new ArrayList<BemElement>();

		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next();
			if (e.isInternal() && !e.isActive() && e.containNodeAsIncidence(node)) {
				niie.add(e);
			}
		}

		return niie;

	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/**Evaluates the third BIE using the linear elastic relationship.
	 * @param variable The known second variable. */
	public void evaluateThirdBIEUsingElasticRelationship(String variable) {
		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (node.isActive()) {
				this.evaluateThirdBIEUsingElasticRelationship(node, variable);
			}
		}
	}

	/** Evaluates the third BIE using the linear elastic relationship.
	 *  @param node A BemNode.
	 *  @param variable The known second variable. */
	public void evaluateThirdBIEUsingElasticRelationship(BemNode node, String variable) {

		Material m = node.getDgn().getMaterial();

		IMatrix mE = getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());

		String thirdBIE = "";
		IVector vThirdVariableVector = null;

		if (variable.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

			thirdBIE = Degeneration.IVAR;
			IVector stress = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
			IMatrix mEi = mE.inverse();
			vThirdVariableVector = mEi.mul(stress);

		}

		if (variable.equals(BemProblemDriver.INTERNAL_VARIABLE)) {

			thirdBIE = Degeneration.DIVAR;
			IVector strain = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
			vThirdVariableVector = mE.mul(strain);

		}

		node.getDgn().getRepresentation().setConstitutiveVariables(thirdBIE, vThirdVariableVector);

	}

	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------
	//-----------------------------------------------------------------------------------------------------------------------------------------------------

	/** Sets the boundary solution results on the respective nodes. It's stored on:
		 - the calculated displacements values, in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the calculated tractions values, in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
	 * @param vXu The vector containing the solution. */
	public void setBoundarySolutionOnNodes(IVector vXu) {

		ListIterator<Node> nodes = getNodesList().listIterator();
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

		ListIterator<Element> elements = getElementsList().listIterator();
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

	/**@param vIDisp The vector containing the solution for internal displacements. */
	public void setInternalDisplacementSolutionOnNodes(IVector vIDisp) {

		ListIterator<Node> nodes = getNodesList().listIterator();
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


	/**@param node A BemNode.
	 * @param nodalSolution The vector containing the nodal solution.
	 * @param key A string defining where to store the nodal solution.*/
	public void setSolutionOnNode(BemNode node, IVector nodalSolution, String key) {

		for (int j = 0; j < nodalSolution.getSize(); j++) {
			double du = nodalSolution.getElement(j);
			node.getNodeValues(key).setPointValueAsDouble(j, du);
		}

	}

	/**@param vSecondVariableVector The vector containing the solution for the second BIE.
	 * @param key The key defining where to store the solution. (Degeneration.IVAR or Degeneration.DIVAR.) */
	public void setSecondVariableSolutionOnNodes(IVector vSecondVariableVector, String key) {

		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				int size = node.getNodeValues(Node.DIVEQUATIONS).getSize();
				int iRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
				IVector vNodalSecondVariables = vSecondVariableVector.getVector(iRow, size);

				setSolutionOnNodeDegenerationConstitutiveVariables(node, vNodalSecondVariables, key);

			}
		}
	}


	/**@param node A BemNode.
	 * @param nodalSolution The vector containing the nodal solution.
	 * @param key A string defining where to store the nodal solution.*/
	public void setSolutionOnNodeDegenerationConstitutiveVariables(BemNode node, IVector nodalSolution, String key) {

		node.getDgn().getRepresentation().setConstitutiveVariables(key, nodalSolution);

	}

	/**@return A vector with the boundary unknowns solution. */
	public IVector getBoundarySolutionFromNodesAsVector() {
		int nBoundaryNodes = getNumberOfActiveBoundaryNodes();
		int iDoF = getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vXu = new IVector(nBoundaryNodes * iDoF);
		ListIterator<Element> elements = getElementsList().listIterator();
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

	/**@param boundarySolution A IVector.
	 * @return A vector with the boundary unknowns solution. */
	public IVector collectBoundaryDisplacementSolutionFromNodesAsVector(IVector boundarySolution) {

		IVector vDisp = new IVector(getNumberOfActiveBoundaryNodes() * getGlobalAnalysisModel().getDOFLabels().getSize());

		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (!node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNodeValues(Node.RESTRAINTS).getSize(); j++) {

					double du = 0.0;
					int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;

					if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
						du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
					} else {
						du = boundarySolution.getElement(row);
					}

					vDisp.setElement(row, du);

				}
			}
		}

		return vDisp;

	}

	/**@return A vector with the boundary unknowns solution. */
	public IVector getBoundaryDisplacementSolutionFromNodesAsVector() {

		IVector vDisp = new IVector(getNumberOfActiveBoundaryNodes() * getGlobalAnalysisModel().getDOFLabels().getSize());

		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (!node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

					double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
					int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					vDisp.setElement(row, du);

				}
			}
		}

		return vDisp;

	}


	/**@return A vector with the displacements of all internal nodes.
	 * Attention: The order of the values follows the NodesList order! Not any numbered equation. */
	public IVector getInternalDisplacementSolutionFromNodesAsVector() {

		IVector vIDisp = new IVector(getNumberOfActiveInternalNodes() * getGlobalAnalysisModel().getDOFLabels().getSize());

		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isInternal() && node.isActive()) {

				for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

					double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
					int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
					vIDisp.setElement(row, du);

				}
			}
		}

		return vIDisp;

	}

	/**@param key A string defining which solution (Degeneration.IVAR or Degeneration.DIVAR).
	 * @return A vector with the solution of all nodes.
	 * Attention: The order of the values follows the NodesList order! Not any numbered equation. */
	public IVector getSecondVariableSolutionFromNodesAsVector(String key) {

		// OBS. Considering the number of InternalVariables are the same as DualInternalVariables. Must change and make more general if needed.
		IVector vSecondVariables = new IVector(getNumberOfActiveNodes() * getGlobalAnalysisModel().getNumberOfInternalVariables());

		ListIterator<Node> nodes = getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

			if (node.isActive()) {

				IVector vNodalSecondVariable = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(key);
				for (int j = 0; j < vNodalSecondVariable.getSize(); j++) {

					double ds = vNodalSecondVariable.getElement(j);
					int row = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
					vSecondVariables.setElement(row, ds);

				}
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
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive()) { i++; }
		}
		return i;
	}

	/** @return the number of active boundary elements. */
	public int getNumberOfActiveBoundaryElements() {
		int i = 0;
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive() && !e.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active internal elements. */
	public int getNumberOfActiveInternalElements() {
		int i = 0;
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isActive() && e.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active and inactive boundary elements. */
	public int getNumberOfActiveAndInactiveBoundaryElements() {
		int i = 0;
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (!e.isInternal()) { i++; }
		}
		return i;
	}

	/** @return The number of active and inactive internal elements. */
	public int getNumberOfActiveAndInactiveInternalElements() {
		int i = 0;
		for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
			BemElement e = (BemElement) el.next(); if (e.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active nodes. */
	public int getNumberOfActiveNodes() {
		int i = 0;
		for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive()) { i++; }
		}
		return i;
	}

	/** @return the number of active boundary nodes. */
	public int getNumberOfActiveBoundaryNodes() {
		int i = 0;
		for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive() && !n.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active internal nodes. */
	public int getNumberOfActiveInternalNodes() {
		int i = 0;
		for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (n.isActive() && n.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active and inactive boundary nodes. */
	public int getNumberOfActiveAndInactiveBoundaryNodes() {
		int i = 0;
		for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
			BemNode n = (BemNode) nl.next(); if (!n.isInternal()) { i++; }
		}
		return i;
	}

	/** @return the number of active and inactive internal nodes. */
	public int getNumberOfActiveAndInactiveInternalNodes() {
		int i = 0;
		for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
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
		BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
		s +=  getLabel() + "\n\n";
		s += "1st: " + pd.getFirstBieChoice() + "\t2nd: " + pd.getSecondBieKey();
		if (pd.getInitialFieldLabel() != null) { s += "\tInitialField: " + pd.getInitialFieldLabel(); }
		s += "\n" + getGlobalAnalysisModel().getClass().getSimpleName();
		s += "\n\n";
		s += "Nodes: " + getNodesList().size() + "\n";
		s += " - Boundary: " + getNumberOfActiveAndInactiveBoundaryNodes() + " (" + getNumberOfActiveBoundaryNodes() + " active)\n";
		s += " - Internal: " + getNumberOfActiveAndInactiveInternalNodes() + " (" + getNumberOfActiveInternalNodes() + " active)\n\n";
		s += "Elements: " + getElementsList().size() + "\n";
		s += " - Boundary: " + getNumberOfActiveAndInactiveBoundaryElements()
				+ " (" + getNumberOfActiveBoundaryElements() + " active" + printNumberOfBoundaryElementsPerShape(this) + ")\n";
		s += " - Internal: " + getNumberOfActiveAndInactiveInternalElements()
				+ " (" + getNumberOfActiveInternalElements() + " active" + printNumberOfInternalElementsPerShape(this) + "))";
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