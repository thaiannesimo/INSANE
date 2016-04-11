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

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.MfreeModel;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearAlgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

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

public class MfreeAssemblerFlameMatrix extends MfreeAssembler {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public IMatrix getCuu() throws Exception {
		IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

		while (elements.hasNext()) {
			Element element = elements.next();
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
		}
		if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
			System.out.println("kr (1) condition number = " + kr.cond2norm());
			kr.add(this.getCpm());	
			System.out.println("kr (2) condition number = " + kr.cond2norm());
		} else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
			this.lookupNodeWithRestraints();
			this.setMfreeEquations();
			//System.out.println("kr (1) condition number = " + kr.cond2norm());
			kr.add(this.getCpn()); //kr.add(this.getCpm()); //kr.add(this.getCpenalty());
			//System.out.println("kr (2) condition number = " + kr.cond2norm());
			kr.add(this.getCnm());  
			//System.out.println("kr (3) condition number = " + kr.cond2norm());
			this.resetNodeRestraints();
		}

		return kr;
	}
	
	/** {@inheritDoc} */
	public IMatrix getIncrementalCuu() throws Exception {
		IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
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
	public IMatrix getTotalCuu() throws Exception {
		IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			int[] redEquations = this.getElementEquations(element);
			IMatrix c = element.getTotalC();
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

}