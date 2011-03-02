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

import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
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
	@Override
	public IMatrix getCuu() throws Exception {
		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		kr.setZero();
		ListIterator<Element> elements = getModel().getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getC();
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

		System.out.println("Assembler *** FINAL stiffness matrix ***");
		for (int i = 0; i < this.getSizeOfXu(); i++) {
			System.out.format("%2d:", (i + 1));
			for (int j = 0; j < this.getSizeOfXu(); j++) {
				System.out.format("%10.0f  ", kr.getElement(i, j));
			}
			System.out.println();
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
		return (kr);
	}

	/** {@inheritDoc} */
	@Override
	public void numberEquations() {
		initEquations();
		MfreeNode node;
//		ListIterator<Node> nodes = femModel.getNodesList().listIterator();
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();		
		while (nodes.hasNext()) {
			node = nodes.next();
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
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		getModel().init();
		this.numberEquations();
		this.initLoading();
	}

	/** 
	 * Numbers the equations of an Element.<p>
	 * <b><i>Method numberNodeEquations() must have been previously called.</i></b><p>
	 * Positive numbers are related to possible displacements.<br>
	 * Negative numbers are related to restraints to that displacement.<br>
	 * Zero is related to invalid displacement to that type of AnalysisModel.
	 * @see #numberNodeEquations
	 * @param e The element
	 * @return The element's equations
	 */
	private int[] getElementEquations(Element e) {
		int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
//		ElementNode node;
//		ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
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
		
		return equations;
	}

	/** {@inheritDoc} */
	@Override
	public void assignInitialState() {
		Iterator<MfreeNode> iteratorNode = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (iteratorNode.hasNext()) {
			Node node = iteratorNode.next();
			node.assignInitialState();
		}
		Iterator<Element> iteratorElm = ((MfreeModel) getModel()).getElementsList().iterator();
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
		return efv;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getNp() {
		IVector pr = new IVector(this.getSizeOfXu());
		pr.zero();
		return pr;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getCup() throws Exception {
		IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
		k.setZero();
		return k;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCpu() throws Exception {
		IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
		k.setZero();
		return k;
	}

	/** {@inheritDoc} */
	@Override	
	public void setXp() {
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

	/** {@inheritDoc} */
	@Override	
	public IVector getXp() {
		IVector pdv = new IVector(this.getSizeOfXp());
		return pdv;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getXu() {
		IVector aux = new IVector(this.getSizeOfXu());
		aux.zero();
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		int j = 0;
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
						aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
						j++;
					}
				}
			}
		}
		return (aux);
	}

	/** {@inheritDoc} */
	@Override
	public IVector getEu() {
		IVector refv = new IVector(this.getSizeOfXp());
		refv.zero();
		return (refv);
	}

	/** {@inheritDoc} */
	@Override	
	public void setNu(IVector ru) {
		MfreeNode node;
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
				if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
				} else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
					double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, -force);
				} else {
					node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, 0.0);
				}
			}
		}
	}

	/** {@inheritDoc} */
	@Override	
	public IVector getNu() {
		IVector pr = new IVector(this.getSizeOfXp());
		Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
		while (nodes.hasNext()) {
			MfreeNode node = nodes.next();
			if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
						pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1, pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
					}
				}
			}
		}
		return (pr);
	}

}
