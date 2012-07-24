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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BEM model.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since May 2011
 */

public class BemModel extends FemModel {	

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public void update() throws Exception {
		this.setChanged();
		this.hasChanged();
		this.notifyObservers(this);
	}

	/** {@inheritDoc} */
	public void init() {

		this.initKeys();

		ListIterator<Node> i = this.getNodesList().listIterator();
		while (i.hasNext()) {

			BemNode node = (BemNode) i.next();

			AnalysisModel am = this.getGlobalAnalysisModel();

			// node first initialization setting the same material,
			// constitutive and analysis model on all model nodes.
			// yet to check alternative ways.

			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(this.getMaterialsList().get(0));
			Representation rep = new Representation(this.getConstitutiveModelsList().get(0), am);		
			rep.init();
			dgn.setRepresentation(rep);

			node.setDgn(dgn);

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
			int iIV = am.getNumberOfInternalVariables();
			int iDIV = am.getNumberOfDualInternalVariables();

			IVector nodalInternalVariables = new IVector(iIV);
			IVector nodalDualInternalVariables = new IVector(iDIV);
			IVector nodalResidualDualInternalVariables = new IVector(iDIV);
			IVector nodalEquivalentForces = new IVector(iDoF);

			node.getDgn().getRepresentation().setPreviousVariables("COEFFICIENTS", nodalMapOfCofficients);
			node.getDgn().getRepresentation().setPreviousVariables("STRAINS", nodalInternalVariables);
			node.getDgn().getRepresentation().setPreviousVariables("STRESSES", nodalDualInternalVariables);			
			node.getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", nodalResidualDualInternalVariables);
			node.getDgn().getRepresentation().setPreviousVariables("EQUIVALENTNODALFORCES", nodalEquivalentForces);

			((BemProblemDriver) this.getProblemDriver()).setIntegrationCriteria(new BemIntegrationCriterionBeer());

		}

		ListIterator<Element> elemList = this.getElementsList().listIterator();
		while (elemList.hasNext()) {

			Element elem = elemList.next();			
			AnalysisModel am = this.getGlobalAnalysisModel();

			// Yet to see a nice place to put this initialization.
			int sizes = 0;
			if (elem instanceof BemBoundaryElement) {
				sizes = elem.getAnalysisModel().getNumberOfDOF(1);
			} else if (elem instanceof BemDomainCell) {
				sizes = elem.getAnalysisModel().getNumberOfDualInternalVariables();
			}

			// representation needed only for output data. Change there, no need here.
			Representation rep = new Representation(elem.getConstitutiveModel(), am);
			rep.init();
			elem.getDegenerations().get(0).setRepresentation(rep);			

			elem.setGlobalAnalysisModel(am);
			elem.setMyProblemDriver(this.getProblemDriver());

			// initiating the two ELEMENTNODE needed keys for BEM analysis.
			for (int n = 0; n < elem.getIncidence().size(); n++) {				
				ElementNode elmnode = elem.getIncidence().get(n);				
				DoublePointValues dualVar = new DoublePointValues();
				IntPointValues  equations = new IntPointValues();

				for (int k = 0; k < sizes; k++) {
					dualVar.addPointValue(0.0);
					equations.addPointValue(0);					
				}				
				elmnode.getElementNodeValues().put(ElementNode.EQUATIONS, equations);
				elmnode.getElementNodeValues().put(ElementNode.DUAL_VARIABLE, dualVar);			


			}
		}

	}

	/** {@inheritDoc} */
	public int getElementsListSize() {
		int size = 0;
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			if (element instanceof BemBoundaryElement) {
				size++;
			}
		}
		return size;		
	}

	/** {@inheritDoc} */
	public int getCellssListSize() {
		int size = 0;
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			if (element instanceof BemDomainCell) {
				size++;
			}
		}
		return size;		
	}

	/** @return The number of boundary nodes. */
	public int getNumberOfBoundaryNodes() {
		int size = 0;
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (!node.isInternal()) {
				size++;
			}
		}
		return size;		
	}

	/** @return The number of internal nodes. */
	public int getNumberOfInternalNodes() {
		int size = 0;
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (node.isInternal()) {
				size++;
			}
		}
		return size;		
	}

	/** Sets the boundary solution results on the respective nodes. It's stored on:
		 - the calculated displacements values, in the correspondent NODE'S map with the key "STATE VARIABLE".
		 - the calculated tractions values, in the correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
		 OBS. The reverse store procedure is done for the model prescribed values in the methods setvY() and setvSo when assembling system's matrices.
	 * @param vXu The vector containing the solution. */
	public void setBoundarySolutionOnNodes(IVector vXu) {
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			if (element instanceof BemBoundaryElement) {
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
			if (node.isInternal()) {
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
			for (int j = 0; j < iDIV; j++) {
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double s = vSecondVariableVector.getElement(tempRow);
				vDualInternalVariables.setElement(j, s);
			}
			node.getDgn().getRepresentation().setPreviousVariables(variable, vDualInternalVariables);
		}	
	}


	/** @return A vector with the boundary unknowns solution. */
	public IVector getBoundaryUnknownsSolutionFromNodesAsVector() {
		int nBoundaryNodes = this.getNumberOfBoundaryNodes();
		int iDoF = this.getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vXu = new IVector(nBoundaryNodes * iDoF);
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			if (element instanceof BemBoundaryElement) {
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
		int nInternalNodes = this.getNumberOfInternalNodes();
		int iDoF = this.getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vIDisp = new IVector(nInternalNodes * iDoF);
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			if (node.isInternal()) {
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
		int nNodes = this.getNodesList().size();
		int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector globalVector = new IVector(nNodes * iDIV);
		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();			
			IVector localVector = (IVector) node.getDgn().getRepresentation().getPreviousVariables(variable);
			for (int j = 0; j < iDIV; j++) {
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double ds = localVector.getElement(j);
				globalVector.setElement(tempRow, ds);				
			}
		}
		return globalVector;
	}

}