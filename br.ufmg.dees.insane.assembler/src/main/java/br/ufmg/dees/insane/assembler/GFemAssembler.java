/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2004
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email : insane@dees.ufmg.br
* Author's Website : http://www.dees.ufmg.br/insane
*
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
*
*/
package br.ufmg.dees.insane.assembler;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * @author Felício Bruzzi, Phillipe Alves, Roque Pitangueira
 *
 */
public class GFemAssembler extends FemAssembler {
	
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	public GFemAssembler() {
		// TODO Auto-generated constructor stub
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.assembler.FemAssembler#update()
	 */
	@Override
	public void update() throws Exception {
		// TODO Auto-generated method stub
		super.update();
		this.numberEquations();
	}

	public IVector getXp() {
		IVector pdv = new IVector(this.getSizeOfXp());
		ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			//Storing nodes' equivalent DualVariable vector to model's prescribed X vector
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom()-node.getNumberOfEnrichedDOF(); i++) {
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
		return (pdv);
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
		ElementNode node;
		ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
		int i = 0;
		while (nodes.hasNext()) {
			node = nodes.next();
			int nDOF = node.getNodeValues(Node.DOF_LABELS).getSize();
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
	
	public IMatrix getCuu() throws Exception {
		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
		kr.setZero();
		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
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

		//Adding nodal stiffness to model's stiffness matrix
		ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom()-node.getNumberOfEnrichedDOF(); i++) {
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
	public IVector getEp() {
		IVector efv = new IVector(this.getSizeOfXu());
		efv.zero();
		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
		while (elements.hasNext()) {
			Element element = elements.next();
			int[] redEquations = this.getElementEquations(element);
			IVector e = element.getE();
			//Adding elements' equivalent DualVariable vector to model's equivalent DualVariable vector
			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
				int a = redEquations[i];
				if (a > 0) {
					efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
				}
			}
		}
		return (efv);
	}
	
//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.assembler.FemAssembler#numberEquations()
//	 */
//	@Override
//	public void numberEquations() {
//		// TODO Auto-generated method stub
//		this.setSizeOfXu(0);
//		this.setSizeOfXp(0);
////		int nbOfStandardDOFs = 0;
////		int nbOfEnrichedDOFs = 0;
//		Node node;
//		ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
//		while (nodes.hasNext()) {
//			node = (Node)nodes.next();
//			
////			if(node.nodeValuesContainsKey("ENRICHMENT_TYPE")){
////				nbOfEnrichedDOFs = node.getNumberOfEnrichedDOF();
////			}	
////			else{
////				nbOfEnrichedDOFs = 0;
////			}	
////			nbOfStandardDOFs = node.getNumberOfDegreesOfFreedom();
////			int totalDOFs = nbOfStandardDOFs+nbOfEnrichedDOFs;
//			int totalDOFs = node.getNumberOfDegreesOfFreedom();
//			ArrayList<Integer> totEquations = new ArrayList<Integer>(totalDOFs);
//			for(int i=0; i<totalDOFs; i++){
//				totEquations.add(i, 0);
//			}	
//			IntPointValues totalEquations = new IntPointValues();
//			totalEquations.setPointValueAsInt(totEquations);
//			node.setNodeValues(Node.EQUATIONS, totalEquations);
//		
//			for (int i=0; i<totalDOFs; i++){
//				if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)){
//					this.setSizeOfXu(this.getSizeOfXu()+1);
//					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i,this.getSizeOfXu());
//				}
//				else {
//					this.setSizeOfXp(this.getSizeOfXp()+1);
//					node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i,-this.getSizeOfXp());
//				}
//				this.setSizeOfX(this.getSizeOfX() + 1);
//			}
//		}
//	}
	
//	public IMatrix getCuu() throws Exception {
//		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
//		kr.setZero();
//		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
//		while (elements.hasNext()) {
//			Element element = elements.next();
//			int[] redEquations = this.getElementEquations(element);
//			IMatrix c = element.getC();
//			//Adding elements' stiffness matrix to model's stiffness matrix
//			for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
//				for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
//					int a = redEquations[i];
//					int b = redEquations[j];
//					if (a > 0 && b > 0) {
//						kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
//					}
//				}
//			}
//		}

//		//Adding nodal stiffness to model's stiffness matrix
//		ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
//		while (nodes.hasNext()) {
//			Node node = nodes.next();
//			if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
//				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
//					int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
//					if (pos > 0) {
//						kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
//					}
//				}
//			}
//		}
//		return (kr);
//	}
//	
//	/** 
//	 * Numbers the equations of an Element.<p>
//	 * <b><i>Method numberNodeEquations() must have been previously called.</i></b><p>
//	 * Positive numbers are related to possible displacements.<br>
//	 * Negative numbers are related to restraints to that displacement.<br>
//	 * Zero is related to invalid displacement to that type of AnalysisModel.
//	 * @see #numberNodeEquations
//	 * @param e The element
//	 * @return The element's equations
//	 */
//	public int[] getElementEquations(Element e) {
//		int[] equations = new int[e.getNumberOfDegreesOfFreedom()+e.getNumberOfEnrichedDOF()];
//		ElementNode node;
//		ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
//		int i = 0;
//		while (nodes.hasNext()) {
//			node = nodes.next();
//			int nDOF = node.getNode().getNumberOfDegreesOfFreedom()+node.getNode().getNumberOfEnrichedDOF();
//			for (int j = 0; j < nDOF; j++) {
//				if (nDOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
//					equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDOFIndexes().getIntPointValue(j));
//				} else {
//					equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
//				}
//
//			}
//			i += nDOF;
//		}
//		return equations;
//	}
//		
//	/*	
//	/* (non-Javadoc)
//	 * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCuu()
//	 */
//	public IMatrix getIncrementalCuu() throws Exception{
//		IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
//		kr.setZero();
//		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
//		while (elements.hasNext()) {
//			XFEMElement element = (XFEMElement) elements.next();
//			int[] redStdEquations = this.getStandardElementEquations(element);
//			int[] redEnrEquations = this.getEnrichedElementEquations(element);
//            IMatrix c = element.getIncrementalC();
//			//Adding elements' stiffness matrix to model's stiffness matrix
//			for (int i=0; i<element.getNumberOfStandardDOFs(); i++){
//				for (int j=0; j<element.getNumberOfStandardDOFs(); j++){
//					int a = redStdEquations[i];
//					int b = redStdEquations[j];
//					if (a>0 && b>0){
//						kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i, j));
//					};
//				};
//			};
//			
//			for (int i=0; i<element.getNumberOfStandardDOFs(); i++){
//				for (int j=0; j<element.getNumberOfEnrichedDOFs(); j++){
//					int a = redStdEquations[i];
//					int b = redEnrEquations[j];
//					if (a>0 && b>0){
//						kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i, j+element.getNumberOfStandardDOFs()));
//					};
//				};
//			};
//			
//			for (int i=0; i<element.getNumberOfEnrichedDOFs(); i++){
//				for (int j=0; j<element.getNumberOfStandardDOFs(); j++){
//					int a = redEnrEquations[i];
//					int b = redStdEquations[j];
//					if (a>0 && b>0){
//						kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i+element.getNumberOfStandardDOFs(), j));
//					};
//				};
//			};
//			
//			//Adding element's stiffness matrix relative to enriched nodes to model's stiffness matrix
//			for (int i=0; i<element.getNumberOfEnrichedDOFs(); i++){
//				for (int j=0; j<element.getNumberOfEnrichedDOFs(); j++){
//					int a = redEnrEquations[i];
//					int b = redEnrEquations[j];
//					if (a>0 && b>0){
//						kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i+element.getNumberOfStandardDOFs(), j+element.getNumberOfStandardDOFs()));
//					};
//				};
//			};
//		};
//
//		return(kr);
//	};
	
}
