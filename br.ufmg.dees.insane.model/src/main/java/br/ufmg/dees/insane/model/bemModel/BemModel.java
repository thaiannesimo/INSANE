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
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.SLFEPCMVonMises;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2DGuiggianiGigante;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BH20;
import br.ufmg.dees.insane.model.femModel.shape.BH8;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BL3Discontinuous;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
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

		ListIterator<Node> nodes = this.getNodesList().listIterator();
		while (nodes.hasNext()) {

			BemNode node = (BemNode) nodes.next();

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
			rep.getCm().init(rep.getPreviousVariables(), rep.getConstitutiveVariables(), am, mat);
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
			int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();

			IVector nodalEquivalentForces = new IVector(iDoF);
			IVector internal = new IVector(iDIV);
			IVector dualInternal = new IVector(iDIV);

			node.getDgn().getRepresentation().setPreviousVariables("COEFFICIENTS", nodalMapOfCofficients);
			node.getDgn().getRepresentation().setPreviousVariables("EQUIVALENTNODALFORCES", nodalEquivalentForces);
			node.getDgn().getRepresentation().setPreviousVariables(Degeneration.IVAR, internal);
			node.getDgn().getRepresentation().setPreviousVariables(Degeneration.DIVAR, dualInternal);

		}

		ListIterator<Element> elemList = this.getElementsList().listIterator();
		while (elemList.hasNext()) {

			BemElement element = (BemElement) elemList.next();
			Shape shape = element.getShape();
			int sizes = 0;

			int dominion = element.getAnalysisModel().getDominion();

			// Yet to see a nice place to put this initialization!!		
			BemSingularIntegrator w1D = new Weakly1DHuang();
			BemSingularIntegrator w2D3D = new Weakly2D3DLachatWatson();
			BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
			BemSingularIntegrator s2D = new Strongly2DGuiggianiGigante();
			BemSingularIntegrator s2D3D = new Strongly2D3DGaoDavies();
			if (!element.isInternal()) {
				sizes = element.getAnalysisModel().getNumberOfDOF(1);				
				if (shape instanceof L2 || shape instanceof BL3 || shape instanceof BL3Discontinuous) {
					element.setIntWeaklySingular(w1D);
					element.setIntStronglySingular(s1D);
				} else if (shape instanceof BQ4 || shape instanceof BQ8) {
					element.setIntWeaklySingular(w2D3D);
					element.setIntStronglySingular(s2D);
				} else {
					throw new UnsupportedOperationException("Could not instantiate integration technique!");
				}
			} else {
				sizes = element.getAnalysisModel().getNumberOfDualInternalVariables();
				if (shape instanceof BQ4 || shape instanceof BQ8) {
					element.setIntWeaklySingular(w2D3D);
					element.setIntStronglySingular(s2D3D);
				} else if (shape instanceof BH8 || shape instanceof BH20) {
					element.setIntWeaklySingular(w2D3D);
					element.setIntStronglySingular(s2D3D);
				} else {
					throw new UnsupportedOperationException("Could not instantiate integration technique!");
				}
			}

			//---------------------------------------------------------------------

			// initiating the two ELEMENTNODE needed keys for BEM analysis technique.
			for (int n = 0; n < element.getIncidence().size(); n++) {
				ElementNode elmnode = element.getIncidence().get(n);
				DoublePointValues dualVar = new DoublePointValues();
				IntPointValues  equations = new IntPointValues();

				for (int k = 0; k < sizes; k++) {
					dualVar.addPointValue(0.0);
					equations.addPointValue(0);					
				}
				elmnode.getElementNodeValues().put(ElementNode.EQUATIONS, equations);
				elmnode.getElementNodeValues().put(ElementNode.DUAL_VARIABLE, dualVar);			

			}

			for (int n = 0; n < element.getIncidence().size(); n++) {
				Node node = element.getIncidence().get(n).getNode();
				DoublePointValues dpv = new DoublePointValues();
				double[] coords = node.getCoords();
				for (int i = 0; i < dominion; i++) {
					dpv.addPointValue(coords[i]);
				}
				node.setNodeValues(BemNode.GEOMETRIC_COORDS, dpv);
			}			

			if (element.getElementValues().containsKey(Element.LAMBDA)) {

				IMatrix cartesianNodalCoordsMatrix = element.getCartesianNodalCoordsMatrix();

				// Still specific for L3Discontinuous.

				double[] lb = element.getShiftLambda();

				double[] firstNaturalCoords = new double[1];
				firstNaturalCoords[0] = -lb[0];

				IVector firstShapeFunction = shape.getShapeFunction(firstNaturalCoords, cartesianNodalCoordsMatrix);

				IVector firstNewCoord = new IVector(dominion);

				for (int j = 0; j < cartesianNodalCoordsMatrix.getNumCol(); j++) {
					for (int i = 0; i < firstShapeFunction.getSize(); i++) {
						firstNewCoord.addElement(j, firstShapeFunction.getElement(i) * cartesianNodalCoordsMatrix.getElement(i, j));
					}
				}

				element.getIncidence().get(0).getNode().getPoint().setX(firstNewCoord.getElement(0));
				element.getIncidence().get(0).getNode().getPoint().setY(firstNewCoord.getElement(1));				

				double[] secondNaturalCoords = new double[1];
				secondNaturalCoords[0] = lb[1];

				IVector secondShapeFunction = shape.getShapeFunction(secondNaturalCoords, cartesianNodalCoordsMatrix);

				IVector secondNewCoord = new IVector(dominion);

				for (int i = 0; i < secondShapeFunction.getSize(); i++) {
					for (int j = 0; j < cartesianNodalCoordsMatrix.getNumCol(); j++) {
						secondNewCoord.addElement(j, secondShapeFunction.getElement(j) * cartesianNodalCoordsMatrix.getElement(i, j));
					}
				}

				element.getIncidence().get(1).getNode().getPoint().setX(secondNewCoord.getElement(0));
				element.getIncidence().get(1).getNode().getPoint().setY(secondNewCoord.getElement(1));				

			}
		}

		// Yet to see a nice place to put this initialization!!
		((BemProblemDriver) this.getProblemDriver()).setIntegrationCriteria(new BemIntegrationCriterionBeer());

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

	/** Returns the number of boundary elements.
	 *  @return The number of boundary elements. */
	public int getNumberOfBoundaryElements() {
		int size = 0;
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();
			if (!element.isInternal()) {
				size++;
			}
		}
		return size;		
	}

	/** Returns the number of internal elements (cells).
	 *  @return The number of internal elements (cells). */
	public int getNumberOfInternalElements() {
		int size = 0;
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();
			if (element.isInternal()) {
				size++;
			}
		}
		return size;	
	}

	/** Returns the number of boundary nodes.
	 *  @return The number of boundary nodes. */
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

	/** Returns the number of internal nodes.
	 *  @return The number of internal nodes. */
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
			BemElement element = (BemElement) elements.next();
			if (!element.isInternal()) {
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

	/** @param The vector containing the solution.
	 *  @param variable The key where to store. */
	public void addIncrementalStrainSolutionToCM(IVector vINcrementalSolution) {

		ListIterator<Node> nodes = this.getNodesList().listIterator();		
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			int iDIV = this.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			IVector vNodalVariables = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(SLFEPCMVonMises.TOTAL_STRAIN_VECTOR);
			for (int j = 0; j < iDIV; j++) {
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double s = vINcrementalSolution.getElement(tempRow);
				vNodalVariables.addElement(j, s);
			}
		}		
	}


	/** @return A vector with the boundary unknowns solution. */
	public IVector getBoundaryUnknownsSolutionFromNodesAsVector() {
		int nBoundaryNodes = this.getNumberOfBoundaryNodes();
		int iDoF = this.getGlobalAnalysisModel().getDOFLabels().getSize();
		IVector vXu = new IVector(nBoundaryNodes * iDoF);
		ListIterator<Element> elements = this.getElementsList().listIterator();
		while (elements.hasNext()) {
			BemElement element = (BemElement) elements.next();
			if (!element.isInternal()) {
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