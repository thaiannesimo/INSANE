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
package br.ufmg.dees.insane.assembler;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.BarCell;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femModel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femModel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femModel.element.TriangularCell;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F 
 * partitioned in the form. <br>
 * 
 * |  Auu  |  Aup  | |X"u|   |  Buu  |  Bup  | |X'u|   |  Cuu  |  Cup  | |Xu|   |Rp|   |Fp| <br>
 * |-------|-------| |---| + |-------|-------| |---| + |-------|-------| |--| = |--| - |--| <br>
 * |  Apu  |  App  | |X"p|   |  Bpu  |  Bpp  | |X'p|   |  Cpu  |  Cpp  | |Xp|   |Ru|   |Fu| <br>	
 * 
 * or, when using the Lagrange Multipliers Constraint Imposition Method:
 * 
 * |  Cuu  |   G   | |  Xu   |   |Rp |   |Fp| <br>
 * |-------|-------| |-------| = |---| - |--| <br>
 * |  G^T  |   0   | |Lambda |   |Qlm|   |0 | <br>
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified October 2009
 */

public class MfreeAssembler extends FemAssembler {

	private static final long serialVersionUID = 1L;

	//	/**
	//	 * 
	//	 */
	//	public MfreeAssembler() {
	//		// TODO Auto-generated constructor stub
	//	}
	//
	//	/**The FemModel of this Assembler.*/
	//	private Model mfreeModel;
	//
	//	/**
	//	 * @return the mfreeModel
	//	 */
	//	public Model getMfreeModel() {
	//		return mfreeModel;
	//	}
	//
	//	/**
	//	 * @param mfreeModel the mfreeModel to set
	//	 */
	//	public void setMfreeModel(Model mfreeModel) {
	//		this.mfreeModel = mfreeModel;
	//	}

	/** {@inheritDoc} */
	//	@Override
	public IMatrix getCuu() throws Exception {
		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		//		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

		while (elements.hasNext()) {
			Element element = elements.next();
			// TODO Later, change the create a list of "boundary conditions element"
			//			if (element instanceof QuadrilateralCell) {
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getC();
			//Adding cells' stiffness matrix to model's stiffness matrix
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
					int b = redEquations[j];
					if (a > 0 && b > 0) {
						kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
					}
				}
			}
		}	

		while (elements.hasNext()) {
			Element element = elements.next();
			// TODO Later, change the create a list of "boundary conditions element"
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getC();
			// Sets row and column of C to zero for non active nodes
			IVector zero = new IVector(c.getNumCol());
			for (int i = 0; i < element.getIncidence().size(); i++) {
				ElementNode node = element.getIncidence().get(i);
				if (!node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
					int nDof = node.getNumberOfDegreesOfFreedom();
					for (int j = 0; j < nDof; j++) {
						c.setColumn(i * nDof + j, zero);
						c.setRow(i * nDof + j, zero);
					}
				}
			}
			//Adding elements' stiffness matrix to model's stiffness matrix
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
					int b = redEquations[j];
					if (a > 0 && b > 0) {
						kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
					}
				}
			}
		}

		//Adding nodal stiffness to model's stiffness matrix
		//		ListIterator<MfreeNode> nodes = getModel().getMfreeNodesList().listIterator();
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
					if (pos > 0) {
						kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
			IMatrix glm = this.getGlm();
			kr.add(glm, 0, kSize);
			kr.add(glm.transpose3(), kSize, 0);
		} else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
			kr.add(this.getCpm());	
		}

		return kr;
	}

	/**
	 * Returns the nodal incidence to be used by a reordering algorithm.
	 * @param elementsList The list of elements.
	 * @return adjacency A list containing the nodal adjacency.
	 */
	private int[][] findAdjacency(ArrayList<Element> elementsList) {
		Iterator<Element> elements = elementsList.iterator();
		int n = ((MfreeModel) getModel()).getNumberOfNodes(); // number of nodes
		
		// For each row in the array, stores the columns of the reduced stiffness matrix as a TreeSet.
		ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

		// Init each row with a new Tree Set. A tree is a dynamic data structure which avoids inserting repeated elements.
		for (int i = 0; i < n; i++) {
			graph.add(i, new TreeSet<Integer>());
		}

		// Loop over elements' incidence
		while (elements.hasNext()) {
			Element e = elements.next();
			ArrayList<ElementNode> incidence = e.getIncidence();
			for (int i = 0; i < incidence.size(); i++) {
				int a = Integer.parseInt(incidence.get(i).getLabel());
				for (int j = 0; j < incidence.size(); j++) {
					int b = Integer.parseInt(incidence.get(j).getLabel());
					if (a > 0 && b > 0) {
						if (a != b) {
							graph.get(a - 1).add(b - 1);
						} // end if
					} // end if
				} // end for j
			} // end for i
		}
		
		// Loop over each row to create the data structure suitable to the renumbering algorithm 
		int[][] adjacency = new int[n][];
		for (int i = 0; i < n; i++) {
			Object[] col = graph.get(i).toArray();
			adjacency[i] = new int[col.length];
			for (int j = 0; j < col.length; j++) {
				adjacency[i][j] = (Integer) col[j];
			} // end for j
		} // end for i
		
		return adjacency;
	}

	/** {@inheritDoc} */
	@Override
	public void numberEquations() {
		initEquations();
		
		// Addtional steps to renumber the nodes prior to numbering the nodal equations
		//int[][] adjacency = findAdjacency(((MfreeModel) getModel()).getMfreeElementsList());
		//SymmRCM rcm = new SymmRCM();
		//int[] permutation = rcm.reverseCuthillMcKee(adjacency, true);
		
		// Instead of using a list, an array is implied since a sequential access is the key to numbering the equations
		MfreeNode node;
		ArrayList<MfreeNode> listNodes = ((MfreeModel) getModel()).getMfreeNodesList();
		for (int k = 0; k < listNodes.size(); k++) {
			//node = listNodes.get(permutation[k]);
			node = listNodes.get(k);
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
					this.setSizeOfXu(this.getSizeOfXu() + 1);
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
				} else {
					this.setSizeOfXp(this.getSizeOfXp() + 1);
					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
				}
				this.setSizeOfX(this.getSizeOfX() + 1);
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			Node boundaryNode;
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			while (boundaryNodes.hasNext()) {
				boundaryNode = boundaryNodes.next();
				for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
					this.setSizeOfXu(this.getSizeOfXu() + 1);
					boundaryNode.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
					this.setSizeOfX(this.getSizeOfX() + 1);
				}
			}
		}

	}
	

	/** {@inheritDoc} */
	@Override
	public void initEquations() {
		this.setSizeOfX(0);
		this.setSizeOfXu(0);
		this.setSizeOfXp(0);
		MfreeNode node;
		//		ListIterator<Node> nodes = femModel.getNodesList().listIterator();
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();		
		while (nodes.hasNext()) {
			IntPointValues ipv = new IntPointValues();
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				ipv.addPointValue(0);
			}
			node.setNodeValues(Node.EQUATIONS, ipv);
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			Node boundaryNode;
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();		
			while (boundaryNodes.hasNext()) {
				IntPointValues ipv = new IntPointValues();
				boundaryNode = boundaryNodes.next();
				for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
					ipv.addPointValue(0);
				}
				boundaryNode.setNodeValues(Node.EQUATIONS, ipv);
			}
		}
	}

	//	/** {@inheritDoc} */
	//	@Override
	//	public void init() {
	//		getModel().init();
	//		this.numberEquations();
	//		this.initLoading();
	//	}

	/** 
	 * Numbers the equations of an Element.<p>
	 * <b><i>Method numberEquations() must have been previously called.</i></b><p>
	 * Positive numbers are related to possible displacements.<br>
	 * Negative numbers are related to restraints to that displacement.<br>
	 * Zero is related to invalid displacement to that type of AnalysisModel.
	 * @see #numberEquations
	 * @param e The element
	 * @return The element's equations
	 */
	//	@Override
	protected int[] getElementEquations(Element e) {
		//		private int[] getElementEquations(Element e) {
		int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
		// If Element is a cell, loop over element's support domain.
		// Otherwise, loop over element's incidence.
		if (e instanceof QuadrilateralCell || e instanceof HexahedralCell || e instanceof BarCell || e instanceof TriangularCell || e instanceof NodalIntegrationCell) {
			MfreeNode node;
			Iterator<MfreeNode> nodes = e.getSupportDomain().iterator();
			int i = 0;
			while (nodes.hasNext()) {
				node = nodes.next();
				//			int nDOF = node.getDofLables().getSize();
				int nDOF = node.getNumberOfDegreesOfFreedom();
				for (int j = 0; j < nDOF; j++) {
					if (nDOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
						equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDOFIndexes().getIntPointValue(j));
					} else {
						equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
					}
				}
				i += nDOF;
			}
		} else {
			equations = super.getElementEquations(e);	
		}
		return equations;
	}

	/** 
	 * Numbers the FEM equations of a Boundary Element, only needed for Lagrange Multipliers.<p>
	 * <b><i>Method numberEquations() must have been previously called.</i></b><p>
	 * Positive numbers are related to possible displacements.<br>
	 * There is no negative numbers in Mesh Free Methods with Lagrange Multipliers.<br>
	 * Zero is related to invalid displacement to that type of AnalysisModel.
	 * @param e The Boundary Element
	 * @return The Boundary Element equations
	 */
	protected int[] getFEMElementEquations(Element e) {
		int[] equations = new int[e.getGlobalAnalysisModel().getNumberOfDOF(e.getShape().getNumberOfNodes())];
		int i = 0;

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			MfreeNode boundaryMfreeNode;
			Iterator<ElementNode> boundaryNodes = e.getIncidence().iterator();
			while (boundaryNodes.hasNext()) {
				boundaryMfreeNode = boundaryNodes.next().getMfreeNode();
				int dOF = boundaryMfreeNode.getNumberOfDegreesOfFreedom();
				for (int j = 0; j < dOF; j++) {
					if (dOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
						equations[j + i] = boundaryMfreeNode.getNodeValues(Node.EQUATIONS).getIntPointValue(boundaryMfreeNode.getGlobalDOFIndexes().getIntPointValue(j));
					} else {
						equations[j + i] = boundaryMfreeNode.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
					}
				}
				i += dOF;
			}
		}
		return equations;
	}

	/** {@inheritDoc} */
	@Override
	public void initLoading() {
		Iterator<MfreeNode> iterator = ((MfreeModel) this.getModel()).getMfreeNodesList().iterator();
		//		Iterator<Node> iterator = this.getModel().getNodesList().iterator();
		while (iterator.hasNext()) {
			Node node = iterator.next();
			DoublePointValues dualVar = new DoublePointValues();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				dualVar.addPointValue(0.0);
			}
			node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
		}

		Iterator<MfreeNode> boundaryNodes = ((MfreeModel) this.getModel()).getMfreeBoundaryNodesList(MfreeModel.NATURAL_BOUNDARIES).iterator();
		while (boundaryNodes.hasNext()) {
			Node boundaryNode = boundaryNodes.next();
			DoublePointValues dualVar = new DoublePointValues();
			for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
				dualVar.addPointValue(0.0);
			}
			boundaryNode.setNodeValues(Node.DUAL_VARIABLE, dualVar);
		}
		boundaryNodes = ((MfreeModel) this.getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
		while (boundaryNodes.hasNext()) {
			Node boundaryNode = boundaryNodes.next();
			DoublePointValues dualVar = new DoublePointValues();
			for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
				dualVar.addPointValue(0.0);
			}
			boundaryNode.setNodeValues(Node.DUAL_VARIABLE, dualVar);
		}

		//		Iterator<Element> iteratorElm = ((MfreeModel) this.getModel()).getMfreeElementsList().iterator();
		Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
		while (iteratorElm.hasNext()) {
			Element elm = iteratorElm.next();
			elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE);
			elm.getElementValues().remove(Element.TEMPERATURE_VARIATION);
			Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
			while (iteratorElmNode.hasNext()) {
				ElementNode elmNode = iteratorElmNode.next();
				elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE);
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void assignInitialState() {

		Iterator<MfreeNode> iteratorNode = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		//		Iterator<Node> iteratorNode = this.getModel().getNodesList().iterator();
		while (iteratorNode.hasNext()) {
			Node node = iteratorNode.next();
			node.assignInitialState();
		}

		Iterator<MfreeNode> iteratorBoundaryNode = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.NATURAL_BOUNDARIES).iterator();
		while (iteratorBoundaryNode.hasNext()) {
			Node boundaryNode = iteratorBoundaryNode.next();
			boundaryNode.assignInitialState();
		}
		iteratorBoundaryNode = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
		while (iteratorBoundaryNode.hasNext()) {
			Node boundaryNode = iteratorBoundaryNode.next();
			boundaryNode.assignInitialState();
		}

		Iterator<Element> iteratorCell = ((MfreeModel) getModel()).getMfreeElementsList().iterator();
		while (iteratorCell.hasNext()) {
			Element cell = iteratorCell.next();
			cell.assignInitialState();
		}

		Iterator<Element> iteratorBoundaryCell = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.NATURAL_BOUNDARIES).iterator();
		while (iteratorBoundaryCell.hasNext()) {
			Element boundaryCell = iteratorBoundaryCell.next();
			boundaryCell.assignInitialState();
		}
		iteratorBoundaryCell = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
		while (iteratorBoundaryCell.hasNext()) {
			Element boundaryCell = iteratorBoundaryCell.next();
			boundaryCell.assignInitialState();
		}

		Iterator<Element> iteratorElm = getModel().getElementsList().iterator();
		//		Iterator<Element> iteratorElm = ((MfreeModel) getModel()).getElementsList().iterator();
		while (iteratorElm.hasNext()) {
			Element elm = iteratorElm.next();
			elm.assignInitialState();
		}
	}

	/** {@inheritDoc} */
	@Override
	public IVector getEp() {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			//			if (!(element instanceof QuadrilateralCell)) {
			int[] redEquations = getElementEquations(element);
			IVector e = element.getE();
			//Adding elements' equivalent DualVariable vector to model's equivalent DualVariable vector
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				if (a > 0) {
					efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
				}
			}
			//			}
		}

		if (!(this.getModel().getConstraintImpositionMethod().equals(""))) {
			ListIterator<Element> boundaryElements = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.NATURAL_BOUNDARIES).listIterator();
			while (boundaryElements.hasNext()) {
				Element boundaryElement = boundaryElements.next();
				int nDOF = boundaryElement.getNumberOfDegreesOfFreedom();
				int[] redEquations = getElementEquations(boundaryElement);
				IVector e = boundaryElement.getE();

				for (int i = 0; i < nDOF; i++) {
					int a = redEquations[i];
					if (a > 0) {
						efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
					}
				}
			}
		}
		//efv.zero();
		//efv.setElement(124, 2.92);
		//efv.setElement(122, 4.16);
		//efv.setElement(120, 2.92);
		return (efv);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCpu() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, this.getSizeOfXu()); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				//			if (element instanceof QuadrilateralCell) {
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a < 0 && b > 0) {
							k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
						}
					}
				}
				//			}
			}
			return (k);
		}
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCup() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(this.getSizeOfXu(), 1); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				//			if (element instanceof QuadrilateralCell) {
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a > 0 && b < 0) {
							k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
						}
					}
				}
				//			}
			}
			return (k);
		}
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCpp() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, 1);
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				//			if (element instanceof QuadrilateralCell) {
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a < 0 && b < 0) {
							k.setElement((-a) - 1, (-b) - 1, k.getElement((-a) - 1, (-b) - 1) + c.getElement(i, j));
						}
					}
				}
				//			}
			}
			return (k);
		}
	}


	/** {@inheritDoc} */
	@Override	
	public void setXp() {
		if (this.getSizeOfXp() != 0) {
			Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
			while (nodes.hasNext()) {
				MfreeNode node = nodes.next();
				if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						double value = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
						((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).setPointValueAsDouble(i, value);
					}
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public IVector getXp() {
		IVector pdv;
		if (this.getSizeOfXp() == 0) {
			pdv = new IVector(1);
			pdv.setElement(0, 0);
		} else {
			pdv = new IVector(this.getSizeOfXp());
			MfreeNode node;
			ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
			while (nodes.hasNext()) {
				node = nodes.next();
				//Storing nodes' equivalent DualVariable vector to model's prescribed X vector
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
					if (a < 0) {
						if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
							pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
						} else {
							pdv.setElement(-a - 1, 0.0);
						}
					}
				}
			}
		}
		return (pdv);
	}

	/**
	 * @param xu IVector
	 */
	public void setXu1(IVector xu) {
		//		IVector u = this.getXuFromMLS(xu);
		MfreeNode node;
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
					//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					//					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				} else {
					//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
					//					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, 0.0);
					node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			MfreeNode restNode;
			Iterator<MfreeNode> restNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			while (restNodes.hasNext()) {
				restNode = restNodes.next();
				for (int i = 0; i < restNode.getNumberOfDegreesOfFreedom(); i++) {
					restNode.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(restNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				}
			}
		}
	}

	/**
	 * @param xu IVector
	 */
	public void setXu2(IVector xu) {

		//		IVector u = this.getXuFromMLS(xu);
		MfreeNode node;
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
					//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					//					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				} else {
					//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
					//					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, 0.0);
					node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			MfreeNode restNode;
			Iterator<MfreeNode> restNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			while (restNodes.hasNext()) {
				restNode = restNodes.next();
				for (int i = 0; i < restNode.getNumberOfDegreesOfFreedom(); i++) {
					restNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(restNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override
	public void setXu(IVector xu) {
		IVector u = this.getXuFromMLS(xu);
		MfreeNode node;
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					//					node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				} else {
					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, 0.0);
					//					node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
				}
			}
		}

		Iterator<MfreeNode> nodes2 = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes2.hasNext()) {
			node = nodes2.next();
			if (this.getModel().getIntegrationScheme().equals(Model.SCNI)) {
				IMatrix strains = ((NodalIntegrationCell) node.getNodalIntegrationCell()).getNodalPointInternalVariables();
				IMatrix stresses = null;
				try {
					stresses = node.getNodalIntegrationCell().getNodalPointDualInternalVariables();
				} catch (Exception e) {
					e.printStackTrace();
				}
				for (int i = 0; i < ((NodalIntegrationCell) node.getNodalIntegrationCell()).getAnalysisModel().getNumberOfInternalVariables(); ++i) {
					node.getNodeValues(MfreeNode.MFREE_NODAL_STRAINS).setPointValueAsDouble(i, strains.getElement(i, 0));
				}
				for (int i = 0; i < node.getNodalIntegrationCell().getAnalysisModel().getNumberOfDualInternalVariables(); ++i) {
					node.getNodeValues(MfreeNode.MFREE_NODAL_STRESSES).setPointValueAsDouble(i, stresses.getElement(i, 0));
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			MfreeNode boundaryNode;
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			while (boundaryNodes.hasNext()) {
				boundaryNode = boundaryNodes.next();
				for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
					boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					boundaryNode.getNodeValues(MfreeNode.STATE_VARIABLE).setPointValueAsDouble(i, u.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
				}
			}
		}

		////		MfreeNode node;
		////		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		//		MfreeShape mfShape = ((MfreeModel) this.getModel()).getMfreeShape();
		//		
		////		ArrayList<MfreeNode> mfNodes = ((MfreeModel) getModel()).getMfreeNodesList();
		////		ArrayList<Element> cells = ((MfreeModel) getModel()).getElementsList();
		////		Iterator<Element> cellIter = cells.iterator();
		////		Element cell;
		//		
		//		// List cell incidence
		////		int c = 0;
		////		while (cellIter.hasNext()) {
		////			cell = cellIter.next();
		////			if (cell instanceof QuadrilateralCell) {
		////				c++;
		////				System.out.format("%3d ", c);
		////				for (int j = 0; j < cell.getIncidence().size(); j++) {
		////					System.out.format(" %4d", Integer.parseInt(cell.getIncidence().get(j).getLabel()));
		////				}
		////				System.out.println();
		////			}
		////		}
		////		
		//		// List solution parameters
		////		int num;
		////		for (int i = 0; i < mfNodes.size(); i++) {
		////			node = mfNodes.get(i);
		////			System.out.format("%2d", (i + 1));
		////			for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
		////				num = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
		////				if (num > 0) {
		////					System.out.format(" %e", xu.getElement(num - 1));
		////				} else {
		////					System.out.format(" %e", 0.0);
		////				} // end if
		////			} // end for
		////			System.out.println();
		////		}
		//		
		//		// Loop over all mesh free nodes of this model 
		//		while (nodes.hasNext()) {
		//			node = nodes.next();
		////			System.out.print(" *** Node: " + node.getLabel() + " " + node.getDofLables().getStringPointValue(0) + ", " + node.getDofLables().getStringPointValue(1) + " [nDOF = " + node.getNumberOfDegreesOfFreedom() + "]");
		//			// Check whether mesh free node should be initialized
		//			if (node.getNumberOfDegreesOfFreedom() == 0) {
		////				node.init(node.getDofLables());
		//				System.out.println(" *** Node: " + node.getLabel() + " " + node.getDofLables().getStringPointValue(0) + ", " + node.getDofLables().getStringPointValue(1) + " [nDOF = " + node.getNumberOfDegreesOfFreedom() + "]");				
		//			}
		////			System.out.println(" " + node.getNumberOfDegreesOfFreedom() + " dofLabels.size = " + node.getDofLables().getSize());
		//			
		//			// Check whether an element in the coupled region has any contribution to the displacement of this element
		//			boolean foundElement = false;
		//			Element couplingElement = null;
		//			Iterator<Element> elements = ((MfreeModel) getModel()).getElementsList().iterator();
		////			Iterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().iterator();
		////			while (elements.hasNext() && !foundElement && node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
		//			while (elements.hasNext() && !foundElement) {
		//				couplingElement = elements.next();
		//				double[] naturalCoords = couplingElement.getNaturalCoords(node.getPoint()).getCoords();
		//				// Check whether node is inside this element
		//				boolean insideElement = true;			
		//				for (int i = 0; i < naturalCoords.length; i++) {
		//					insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
		////					insideElement = insideElement && (Math.abs(naturalCoords[i]) <= 1.0);
		////					insideElement = insideElement && (Math.abs(Math.abs(naturalCoords[i]) - 1.0) <= 1.0e-16);
		//				}
		//				if (insideElement) {
		//					foundElement = true;
		//				} else {
		//					couplingElement = null;
		//				}
		//			}
		//			
		//			// Get the shape function (phi) of this node
		////			IVector phi = mfShape.getShapeFunctionOnly(node.getPoint(), node.getSupportDomain(), couplingElement);
		//			IMatrix aux = null;
		//			if (node.getShapeFunctions() != null) {
		//				aux = node.getShapeFunctions();
		//			} else {
		//				aux = mfShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), couplingElement);
		//				node.setShapeFunctions(aux);
		//			}
		//			IVector phi = new IVector(aux.getNumCol());							// shape function in global coordinates
		//			aux.getRow(0, phi);
		//			
		//			phi.write(" *** Node " + node.getLabel() + " shape function (" + phi.getSize() + " entries) ");
		//			IMatrix xuDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), node.getSupportDomain().size());
		//			IVector dFEM = new IVector(node.getNumberOfDegreesOfFreedom());
		//			IVector x = new IVector(node.getNumberOfDegreesOfFreedom());
		////			IMatrix xuDOF = new IMatrix(node.getDofLables().getSize(), node.getSupportDomain().size());
		////			IVector dFEM = new IVector(node.getDofLables().getSize());
		////			IVector x = new IVector(node.getDofLables().getSize());
		//
		//			// First, gather the solution parameters in xu that belong to the support domain of this node.
		//			Iterator<MfreeNode> sdNodes = node.getSupportDomain().iterator();
		//			int countNodes = 0;
		//			int numEq = 0;
		//			if (debug) System.out.println(" *** Node " + node.getLabel() + "'s support domain:");
		//			while (sdNodes.hasNext()) {
		//				MfreeNode suppNode = sdNodes.next();
		//				if (debug) System.out.print(suppNode.getLabel() + " ");
		//				for (int i = 0; i < suppNode.getNumberOfDegreesOfFreedom(); i++) {
		//					numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
		//					if (numEq > 0) {
		//						xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
		//					} else {
		//						xuDOF.setElement(i, countNodes, 0.0);
		//					} // end if
		//				} // end for
		//				countNodes++;
		//			} // end while
		//			if (debug) System.out.println();
		//
		//			// Evaluates the displacement of this node by d_k = sum over j phi(x_k)_j . xu_j
		//			// Thus, each node (k) has a set of mls parameters (xu_j) which should be used
		//			// to approximate such displacement
		////			IVector d = new IVector(node.getDofLables().getSize());
		//			IVector d = new IVector(node.getNumberOfDegreesOfFreedom());
		//			d.mul(xuDOF, phi);
		//
		////			// Check whether an element in the coupled region has any contribution to the displacement of this element
		////			boolean foundElement = false;
		////			Element elem;
		////			Iterator<Element> elements = ((MfreeModel) getModel()).getElementsList().iterator();
		//////			Iterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().iterator();
		////			while (elements.hasNext() && !foundElement) {
		////				elem = elements.next();
		//			if (couplingElement != null) {
		//				double[] naturalCoords = couplingElement.getNaturalCoords(node.getPoint()).getCoords();
		//				// Check whether node is inside this element
		//				boolean insideElement = true;			
		//				for (int i = 0; i < naturalCoords.length; i++) {
		//					insideElement = insideElement && (Math.abs(naturalCoords[i]) <= (1.0 + 1.0e-8));
		////					insideElement = insideElement && (Math.abs(naturalCoords[i]) <= 1.0);
		////					insideElement = insideElement && (Math.abs(Math.abs(naturalCoords[i]) - 1.0) <= 1.0e-16);
		//				}
		//				if (insideElement) {
		//					if (debug) System.out.println(" Node " + node.getLabel() + " belongs to element " + couplingElement.getLabel());
		////					foundElement = true;
		//					IMatrix cartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
		//					IVector femShapeFunction = couplingElement.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);			
		////					IMatrix femDOF = new IMatrix(node.getDofLables().getSize(), femShapeFunction.getSize());
		//					IMatrix femDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), femShapeFunction.getSize());
		//					if (debug) {
		//						System.out.println(" *** Element: " + couplingElement.getLabel() + " target node: " + node.getLabel() + " (" + node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0) + ")");
		//						for (int i = 0; i < femShapeFunction.getSize(); i++) {
		//							System.out.format("  %e", femShapeFunction.getElement(i));
		//						}
		//						System.out.println();
		//						System.out.print(" *** ElementNode: ");
		//					}
		//
		//					// Gather the solution parameters 
		//					for (int j = 0; j < couplingElement.getIncidence().size(); j++) {
		//						Node incNode = couplingElement.getIncidence().get(j);
		//						if (debug) System.out.print(incNode.getLabel() + " ");
		//						if (!incNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
		//							femShapeFunction.setElement(j, 0);
		//						}
		//						for (int i = 0; i < incNode.getNumberOfDegreesOfFreedom(); i++) {
		//							numEq = incNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
		//							if (numEq > 0) {
		//								femDOF.setElement(i, j, xu.getElement(numEq - 1));
		//							} else {
		//								femDOF.setElement(i, j, 0.0);
		//							} // end if
		//						} // end for i
		//					} // end for j
		//					dFEM.mul(femDOF, femShapeFunction);
		//				} // end inside
		//			} // end while
		//
		//			dFEM.write(" *** Node " + node.getLabel() + " displacements (from FEM): ");
		//			x.add(d, dFEM);
		//			
		////			System.out.format(" %s  %e  %e%n", node.getLabel(), d.getElement(0), d.getElement(1));
		////			System.out.format(" %s  %e  %e%n", node.getLabel(), dFEM.getElement(0), dFEM.getElement(1));
		////			System.out.format(" %s  %e  %e%n", node.getLabel(), x.getElement(0), x.getElement(1));
		//			
		//			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
		//				if (debug) System.out.println(" *** Node " + node.getLabel() + ": DOF(" + i + ") ==> Eqn # " + node.getNodeValues(Node.EQUATIONS).getIntPointValue(i));
		//				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
		//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, x.getElement(i));
		////					System.out.println("node " + node.getLabel() + "(" + i + ") = " + mlsDisplacement.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + " / " + x.getElement(i));
		//					//					node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
		//					node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
		//				}
		//			}
		//		}

	}

	/** 
	 * Evaluates the specified State Variables according to the mesh free approach.<p>
	 * The data in input vector must be stored in the same order of equations.<br>
	 * Ex.: Xu[0] is related to equation 1.
	 * @param xu A IVector containing the nodal MLS parameters.
	 * @return u A IVector containing the state variables evaluated according to the mesh free approach.
	 */
	public IVector getXuFromMLS(IVector xu) {
		IVector mlsDisplacement = new IVector(xu.getSize());
		MfreeNode node;
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		MfreeShape mfShape = ((MfreeModel) this.getModel()).getMfreeShape();

		while (nodes.hasNext()) {
			node = nodes.next();
			if (node.getNumberOfDegreesOfFreedom() == 0) {
				System.out.println(" *** Node: " + node.getLabel() + " " + node.getDofLables().getStringPointValue(0) + ", " + node.getDofLables().getStringPointValue(1) + " [nDOF = " + node.getNumberOfDegreesOfFreedom() + "]");				
			}
			Element couplingElement = node.getConnectedElement();
			IMatrix aux = null;
			if (node.getShapeFunctions() != null) {
				aux = node.getShapeFunctions();
			} else {
				aux = mfShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), couplingElement);
				node.setShapeFunctions(aux);
			}
			IVector phi = new IVector(aux.getNumCol());
			aux.getRow(0, phi);
			IMatrix xuDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), node.getSupportDomain().size());
			IVector dFEM = new IVector(node.getNumberOfDegreesOfFreedom());
			IVector x = new IVector(node.getNumberOfDegreesOfFreedom());
			Iterator<MfreeNode> sdNodes = node.getSupportDomain().iterator();
			int countNodes = 0;
			int numEq = 0;
			while (sdNodes.hasNext()) {
				MfreeNode suppNode = sdNodes.next();
				for (int i = 0; i < suppNode.getNumberOfDegreesOfFreedom(); i++) {
					numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
					if (numEq > 0) {
						xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
					} else {
						xuDOF.setElement(i, countNodes, 0.0);
					} 
				} 
				countNodes++;
			} 

			IVector d = new IVector(node.getNumberOfDegreesOfFreedom());
			d.mul(xuDOF, phi);

			if (couplingElement != null) {
				double[] naturalCoords = couplingElement.getNaturalCoords(node.getPoint()).getCoords();
				IMatrix cartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
				IVector femShapeFunction = couplingElement.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);			
				IMatrix femDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), femShapeFunction.getSize());

				for (int j = 0; j < couplingElement.getIncidence().size(); j++) {
					Node incNode = couplingElement.getIncidence().get(j);
					if (!incNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
						femShapeFunction.setElement(j, 0);
					}
					for (int i = 0; i < incNode.getNumberOfDegreesOfFreedom(); i++) {
						numEq = incNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
						if (numEq > 0) {
							femDOF.setElement(i, j, xu.getElement(numEq - 1));
						} else {
							femDOF.setElement(i, j, 0.0);
						}
					}
				}
				dFEM.mul(femDOF, femShapeFunction);

			}

			x.add(d, dFEM);

			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
					mlsDisplacement.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1, x.getElement(i));
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			int boundaryEquations = Math.abs(this.getSizeOfXu() - ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size() * this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1));
			for (int i = boundaryEquations; i < getSizeOfXu(); i++) {
				mlsDisplacement.setElement(i, xu.getElement(i));
			}
		}

		return mlsDisplacement;
	}

	/** {@inheritDoc} */

	public IVector getXu() {
		IVector aux = new IVector(this.getSizeOfXu());
		aux.zero();
		ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
		int j = 0;
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
						aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
						j++;
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			MfreeNode boundaryNode;
			while (boundaryNodes.hasNext()) {
				boundaryNode = boundaryNodes.next();
				if (boundaryNode.nodeValuesContainsKey(MfreeNode.STATE_VARIABLE)) {
					for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
						aux.setElement(j, boundaryNode.getNodeValues(MfreeNode.STATE_VARIABLE).getDoublePointValue(i));
						j++;
					}
				}
			}		
		}

		return (aux);
	}

	/**
	 * Gets the mesh free nodal parameters.
	 * @return the nodal mesh free parameters. 
	 */
	public IVector getMfreeXu() {
		IVector aux = new IVector(this.getSizeOfXu());
		aux.zero();
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		MfreeNode node;
		int j = 0;
		while (nodes.hasNext()) {
			node = nodes.next();
			if (node.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
						aux.setElement(j, node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
						j++;
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			MfreeNode boundaryNode;
			while (boundaryNodes.hasNext()) {
				boundaryNode = boundaryNodes.next();
				if (boundaryNode.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
					for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
						aux.setElement(j, boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
						j++;
					}
				}
			}		
		}
		return (aux);
	}

	/**
	 * Sets the mesh free nodal parameters.
	 * @param xu IVector
	 */
	public void setMfreeXu(IVector xu) {
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		MfreeNode node;
		while (nodes.hasNext()) {
			node = nodes.next();
			if (node.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
						node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
			MfreeNode boundaryNode;
			while (boundaryNodes.hasNext()) {
				boundaryNode = boundaryNodes.next();
				if (boundaryNode.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
					for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
						boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, xu.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
					}
				}
			}	
		}
	}

	//	/** {@inheritDoc} */
	//	@Override
	//	public IVector getXu() {
	//		MfreeNode node;
	//		IVector aux = new IVector(this.getSizeOfXu());
	//		aux.zero();
	//		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
	//		int j = 0;
	//		while (nodes.hasNext()) {
	//			node = nodes.next();
	//			if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
	//				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
	//					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
	//						aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
	//						j++;
	//					}
	//				}
	//			}
	//		}
	//		return (aux);
	//	}

	//	/** {@inheritDoc} */
	//	@Override
	//	public IVector getEu() {
	//		IVector refv = new IVector(this.getSizeOfXp());
	//		refv.zero();
	////		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
	//		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
	//		while (elements.hasNext()) {
	//			Element element = elements.next();
	//			if (element instanceof QuadrilateralCell) {
	////				int[] redEquations = this.getElementEquations(element);
	//				int[] redEquations = getElementEquations(element);
	//				IVector e = element.getE();
	//				//Adding elements' stiffness matrix to model's stiffness matrix
	//				for (int i = 0; i < element.getE().getSize(); i++) {
	//					int a = redEquations[i];
	//					if (a < 0) {
	//						refv.setElement((-a) - 1, refv.getElement((-a) - 1) + e.getElement(i));
	//					}
	//				}
	//			}
	//		}
	//		return (refv);
	//	}

	/** {@inheritDoc} */
	public IVector getFp() throws Exception {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		//		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			//			System.out.println("getFp() at cell " + element.getLabel());
			//			if (element instanceof QuadrilateralCell) {
			int[] redEquations = getElementEquations(element);
			//Adding elements' equivalent DualVariable vector to model's equivalent DualVariable vector
			IVector efvLocal = element.getF();
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				if (a > 0) {
					//						System.out.println(" (antes) efv[" + (a-1) + "] = " + efv.getElement(a - 1));
					efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
					//						System.out.println("(depois) efv[" + (a-1) + "] = " + efv.getElement(a - 1));
				}
			}
			//			}
		}
		//		for (int i = 0; i < efv.getSize(); i++) {
		//			System.out.println("(final) efv[" + i + "] = " + efv.getElement(i));
		//		}
		return (efv);
	}

	/** {@inheritDoc} */
	@Override
	public IVector getNp() {
		IVector pr = new IVector(this.getSizeOfXu());
		MfreeNode node;

		ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
						pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1, pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
					}
				}
			}
		}

		return pr;
	}

	//	/** {@inheritDoc} */
	//	@Override	
	//	public void setNu(IVector ru) {
	//		MfreeNode node;
	//		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
	//		while (nodes.hasNext()) {
	//			node = nodes.next();
	//			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
	//				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
	//					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
	//				} else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
	//					double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
	//					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, -force);
	//				} else {
	//					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, 0.0);
	//				}
	//			}
	//		}
	//	}

	//	/** {@inheritDoc} */
	//	@Override	
	//	public IVector getNu() {
	//		IVector pr = new IVector(this.getSizeOfXp());
	//		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
	//		while (nodes.hasNext()) {
	//			MfreeNode node = nodes.next();
	//			if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
	//				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
	//					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
	//						pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1, pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
	//					}
	//				}
	//			}
	//		}
	//		return (pr);
	//	}

	/** {@inheritDoc} */

	public IMatrix getIncrementalCpu() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, this.getSizeOfXu()); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getIncrementalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a < 0 && b > 0) {
							k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
						}
					}
				}
			}

			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getIncrementalCup() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, this.getSizeOfXu()); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getIncrementalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a > 0 && b < 0) {
							k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
						}
					}
				}
			}

			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getIncrementalCpp() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, 1); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getIncrementalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					int a = redEquations[i];
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int b = redEquations[j];
						if (a < 0 && b < 0) {
							k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
						}
					}
				}
			}

			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getIncrementalCuu() throws Exception {
		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getIncrementalC();
			//Adding elements' stiffness matrix to model's stiffness matrix
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
					int b = redEquations[j];
					if (a > 0 && b > 0) {
						kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
					}
				}
			}
		}

		//Adding nodal stiffness to model's stiffness matrix
		//		ListIterator<Node> nodes = femModel.getNodesList().listIterator();
		ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
					if (pos > 0) {
						kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
			IMatrix glm = this.getGlm();
			kr.add(glm, 0, kSize);
			kr.add(glm.transpose3(), kSize, 0);
		} else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
			kr.add(this.getCpm());	
		}

		return (kr);
	}

	/** {@inheritDoc} */

	public IMatrix getTotalCpu() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, this.getSizeOfXu()); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getTotalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int a = redEquations[i];
						int b = redEquations[j];
						if (a < 0 && b > 0) {
							k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
						}
					}
				}
			}

			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getTotalCup() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, this.getSizeOfXu()); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getTotalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int a = redEquations[i];
						int b = redEquations[j];
						if (a > 0 && b < 0) {
							k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
						}
					}
				}
			}
			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getTotalCpp() throws Exception {
		if (this.getSizeOfXp() == 0) {
			IMatrix k0 = new IMatrix(1, 1); 
			k0.setZero();
			return k0;
		} else {
			IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
			ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
			//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
			while (elements.hasNext()) {
				Element element = elements.next();
				int[] redEquations = this.getElementEquations(element);
				IMatrix c = element.getTotalC();
				//Adding elements' stiffness matrix to model's stiffness matrix
				for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
					for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
						int a = redEquations[i];
						int b = redEquations[j];
						if (a < 0 && b < 0) {
							k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
						}
					}
				}
			}
			return (k);
		}
	}

	/** {@inheritDoc} */

	public IMatrix getTotalCuu() throws Exception {
		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		//		ListIterator<Element> elements = femModel.getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getTotalC();
			//Adding elements' stiffness matrix to model's stiffness matrix
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
					int a = redEquations[i];
					int b = redEquations[j];
					if (a > 0 && b > 0) {
						kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
					}
				}
			}
		}

		//Adding nodal stiffness to model's stiffness matrix
		//		ListIterator<Node> nodes = femModel.getNodesList().listIterator();
		ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
					if (pos > 0) {
						kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
					}
				}
			}
		}

		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
			int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
			IMatrix glm = this.getGlm();
			kr.add(glm, 0, kSize);
			kr.add(glm.transpose3(), kSize, 0);
		} else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
			kr.add(this.getCpm());	
		}

		return (kr);
	}

	/** {@inheritDoc} */

	public void setIterationEnd() {
		ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
		((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			element.setIterationEnd();
		}

		elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			element.setIterationEnd();
		}
	}

	/** 
	 * Returns the matrix C from Penalty method.
	 * This matrix is not reduced because the length of Xu is
	 * the same length of X for Mesh Free Models with Penalty Factor.
	 * This method loop over the list of Essential Boundary Elements.
	 * @return The matrix C from Penalty method.
	 * @throws Exception  An exception can be thrown
	 */
	protected IMatrix getCpm() throws Exception {
		double penaltyFactor = ((MfreeModel) this.getModel()).getPenaltyParameter();
		IMatrix kpm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> boundaryElements = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

		while (boundaryElements.hasNext()) {
			Element element = boundaryElements.next();
			int nDOF = element.getNumberOfDegreesOfFreedom();
			int[] redEquations = this.getElementEquations(element);
			IMatrix cpm = element.getCpm();
			for (int i = 0; i < nDOF; i++) {
				int a = redEquations[i];
				for (int j = 0; j < nDOF; j++) {
					int b = redEquations[j];
					if (a > 0 && b > 0) {
						kpm.setElement(a - 1, b - 1, kpm.getElement(a - 1, b - 1) + cpm.getElement(i, j));
					}
				}
			}
		}

		kpm.scale(penaltyFactor);
		return kpm;
	}

	/** 
	 * Returns the matrix G from Lagrange Multipliers method.
	 * This matrix is not reduced because the length of Xu is
	 * the same length of X for Mesh Free Models with Lagrange Multipliers.
	 * This method loop over the list of Essential Boundary Elements.
	 * @return The matrix G from Lagrange Multipliers method.
	 * @throws Exception  An exception can be thrown
	 */
	protected IMatrix getGlm() throws Exception {
		int femDOF = ((MfreeModel) this.getModel()).getGlobalAnalysisModel().getNumberOfDOF(((MfreeModel) this.getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size());
		int mfDOF = ((MfreeModel) this.getModel()).getGlobalAnalysisModel().getNumberOfDOF(((MfreeModel) this.getModel()).getMfreeNodesList().size());
		IMatrix glm = new IMatrix(mfDOF, femDOF);
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

		while (elements.hasNext()) {
			Element boundaryElement = elements.next();
			int[] redEquations = this.getElementEquations(boundaryElement);
			int[] boundaryElementEquations = this.getFEMElementEquations(boundaryElement);
			int femElementDOF = boundaryElement.getAnalysisModel().getNumberOfDOF(boundaryElement.getShape().getNumberOfNodes());
			int mFreeElementdOF = boundaryElement.getNumberOfDegreesOfFreedom();
			IMatrix g = boundaryElement.getGlm();

			for (int i = 0; i < mFreeElementdOF; i++) {
				int a = redEquations[i];
				for (int j = 0; j < femElementDOF; j++) {
					int b = boundaryElementEquations[j] - mfDOF;
					if (a > 0 && b > 0) {
						glm.setElement(a - 1, b - 1, glm.getElement(a - 1, b - 1) - g.getElement(i, j));
					}
				}
			}
		}

		return glm;
	}

	/**
	 * Mounts the problem equation's vector Qlm (force vector Qlm from Lagrange Multipliers Method).
	 * In Mesh Free Methods this method must loop over Essential Boundary Elements List.
	 * This vector must be added to vector R.
	 * @return The force vector Qlm from Lagrange Multipliers Method, to be added to R.
	 * @throws Exception An exception can be trown.
	 */
	public IVector getQlm() throws Exception {
		IVector qlm = new IVector(this.getSizeOfXu());
		qlm.zero();
		ListIterator<Element> restElements = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

		while (restElements.hasNext()) {
			Element restElement = restElements.next();
			int nDOF = restElement.getGlobalAnalysisModel().getNumberOfDOF(restElement.getShape().getNumberOfNodes());
			int[] restElementEquations = getFEMElementEquations(restElement);
			IVector q = restElement.getQlm();

			for (int i = 0; i < nDOF; i++) {
				int a = restElementEquations[i];
				if (a > 0) {
					qlm.setElement(a - 1, qlm.getElement(a - 1) + q.getElement(i));
				}
			}
		}
		return (qlm);
	}

	/**
	 * Mounts the problem equation's vector Rpm (force vector Rpm from Penalty Method).
	 * In Mesh Free Methods this method must loop over Essential Boundary Elements List.
	 * This vector must be added to vector R.
	 * @return The force vector Rpm from Penalty Method, to be added to R.
	 * @throws Exception An exception can be trown.
	 */
	public IVector getRpm() throws Exception {
		IVector rpm = new IVector(this.getSizeOfXu());
		rpm.zero();
		ListIterator<Element> restElements = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

		while (restElements.hasNext()) {
			Element restElement = restElements.next();
			int nDOF = restElement.getNumberOfDegreesOfFreedom();
			int[] redEquations = getElementEquations(restElement);
			IVector r = restElement.getRpm();

			for (int i = 0; i < nDOF; i++) {
				int a = redEquations[i];
				if (a > 0) {
					rpm.setElement(a - 1, rpm.getElement(a - 1) + r.getElement(i));
				}
			}
		}
		return (rpm);
	}

	/**
	 * @return The size of the Lagrange Multipliers Vector (Lambda).
	 */
	public int getSizeOfLambdaVector() {
		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
			MfreeModel m = (MfreeModel) this.getModel();
			int i = m.getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size();
			int j = m.getGlobalAnalysisModel().getNumberOfDOF(i);
			return j;
		} else {
			return 0;
		}
	}

	/**
	 * @return The size of Xu minus Lambda.  
	 */
	public int getSizeOfXuMinusLambda() {
		return this.getSizeOfXu() - this.getSizeOfLambdaVector();
	}

	/**
	 * When using the Lagrange Multiplier Constraint Imposition Method there are
	 * two parts of each system's vectors: one part that refers only to physical nodes
	 * and other part that refers to non-physical nodes. 
	 * This method reduces the incoming complete vector (physical + non-physical terms) to 
	 * a vetor that refers only to physical nodes.  Originally writed for the 
	 * error estimative in physically non-linear problens.
	 * @param v The incoming complete vector (physical + non-physical terms) to be reduced;
	 * @return The part of the vector that refers only to physical nodes. 
	 */
	public IVector getPhysicalVector(IVector v) {
		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
			int s = this.getSizeOfXuMinusLambda();
			IVector vP = new IVector(s);
			for (int i = 0; i < s; ++i) {
				vP.setElement(i, v.getElement(i));
			}
			return vP;
		} else {
			return v;
		}
	}

	/**
	 * When using the Lagrange Multiplier Constraint Imposition Method there are
	 * two parts of each system's vectors: one part that refers only to physical nodes
	 * and other part that refers to non-physical nodes. 
	 * This method reduces the incoming complete vector (physical + non-physical terms) to 
	 * a vetor that refers only to nom-physical nodes.  Originally writed for the 
	 * error estimative in physically non-linear problens.
	 * @param v The incoming complete vector (physical + non-physical terms) to be reduced;
	 * @return The part of the vector that refers only to nom-physical nodes.
	 */
	public IVector getNonPhysicalVector(IVector v) {
		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
			int j = 0;
			int s = this.getSizeOfLambdaVector();
			int p = this.getSizeOfXuMinusLambda();
			IVector vNP = new IVector(s);
			for (int i = p; i < p + s; ++i) {
				vNP.setElement(j, v.getElement(i));
				++j;
			}
			return vNP;
		} else {
			return v;
		}
	}

	/**
	 * When using the Lagrange Multiplier Constraint Imposition Method there are
	 * two parts of each system's vectors: one part that refers only to physical nodes
	 * and other part that refers to non-physical nodes. 
	 * This method sets to zero the non-physical terms (lambdas) of the complete incoming vector.  Originally writed for the 
	 * error estimative in physically non-linear problens.
	 * @param v The incoming complete vector (physical + non-physical terms) to be modified;
	 */
	public void clearNonPhysicalFromPhysicalVector(IVector v) {
		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
			int s = this.getSizeOfLambdaVector();
			int p = this.getSizeOfXuMinusLambda();
			for (int i = p; i < p + s; ++i) {
				v.setElement(i, 0.0);
			}
		}
	}
}
