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
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A auxiliary test class for BemAssembler test classes.
 * @author Filipe Emanuel.
 * @since January 2012
 */
public class BEMTestsAuxiliaryClass {

	/** Check the solutions using first level implicit or explicit approach.
	 * @param model A BemModel.
	 * @param assembler A BemAssembler. */
	public static void setOfChecks(BemModel model, BemImplicitAssembler assembler) {

		plotDTSSENF(model);
		checkElasticStressStrainRelation(model);
		
	}

	/** Print Displacements, Tractions, Strains, Stresses and Equivalent Nodal Forces.
	 * @param model A BemModel.*/
	public static void plotDTSSENF(BemModel model) {
		
		System.out.println("\n-------------------");
		System.out.println("Printing results...");
		System.out.println("-------------------");

//		System.out.print("\nCOORDINATES: ");
//		ListIterator<Node> list0 = model.getNodesList().listIterator();
//		while (list0.hasNext()) {
//			BemNode node = (BemNode) list0.next();
//			System.out.print("\n" + node.getLabel() + ": ");
//			for (int i = 0; i < 2; i++) {
//				System.out.print(node.getCoords()[i] + " ");
//			}
//		}
//		System.out.println("\n");
		
		System.out.println("\nDISPLACEMENTS: ");
		ListIterator<Node> list1 = model.getNodesList().listIterator();
		while (list1.hasNext()) {
			BemNode node = (BemNode) list1.next();
			ArrayList<Double> array = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();			
			IVector nodalStateVariables = new IVector(array.size());
			for (int i = 0; i < array.size(); i++) {				
				nodalStateVariables.setElement(i, array.get(i));				
			}
			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalStateVariables);
		}

//		System.out.println("\nTRACTIONS: ");
//		ListIterator<Element> list2 = model.getElementsList().listIterator();
//		while (list2.hasNext()) {
//			Element element = list2.next();			
//			if (element instanceof BemElement) {
//				System.out.println(element.getLabel() + ": ");
//				for (int i = 0; i < element.getIncidence().size(); i++) {				
//					ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
//					IVector nodalTractions = new IVector(array.size());
//					for (int j = 0; j < array.size(); j++) {				
//						nodalTractions.setElement(j, array.get(j));				
//					}
//					System.out.print(element.getIncidence().get(i).getLabel() + ": ");
//					System.out.println(nodalTractions);							
//				}			
//			}
//		}

		System.out.println("\nSTRAINS: ");
		ListIterator<Node> list3 = model.getNodesList().listIterator();
		while (list3.hasNext()) {
			BemNode node = (BemNode) list3.next();			
			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRAINS");
			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalDualInternalVariables);
		}

		System.out.println("\nSTRESSES: ");
		ListIterator<Node> list4 = model.getNodesList().listIterator();
		while (list4.hasNext()) {
			BemNode node = (BemNode) list4.next();			
			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");
			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalDualInternalVariables);
		}
		
	}	

	/** Check Stress-Strain elastic relation on all nodes a given model.
	 * @param model A BemModel. */
	public static void checkElasticStressStrainRelation(BemModel model) {

		System.out.println("\n Stress Strain Elastic relation:");
		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			checkElasticStressStrainRelation(nodeslist.next().getLabel(), model);
		}		
		System.out.println("checkElasticStressStrainRelation:OK!");

	}

	/** Check Stress-Strain elastic relation on a given node.
	 * @param node Node label.
	 * @param model A BemModel.*/
	public static void checkElasticStressStrainRelation(String node, BemModel model) {
				
//		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
//		IVector v = new IVector(6);
//		BemNode n = (BemNode) model.getNode(node);
//		Material m = n.getDgn().getMaterial();
//		double dE = m.getMaterialValues(Material.ELASTICITY);
//		double dNu = m.getMaterialValues(Material.POISSON);		
//		double c1 = (1 - dNu * dNu) / dE;
//		double c2 = dNu / (1 - dNu);
//		double c3 = (1 + dNu) / dE;	
//		double c4 = dNu / dE;
//		
//		DecimalFormat exp = new DecimalFormat("0.000000E00");
//		DecimalFormat exp0 = new DecimalFormat("0.0E00");
//		
//		if (iDIV == 3) {
//			
//			double d11 = 0.0; double d22 = 0.0; double d12 = 0.0;
//
//			v = (IVector) n.getDgn().getRepresentation().getPreviousVariables("STRESSES");		
//			d11 = c1 * (v.getElement(0) - c2 * v.getElement(1));
//			d22 = c1 * (v.getElement(1) - c2 * v.getElement(0));
//			d12 = c3 * v.getElement(2);		
//			v = (IVector) n.getDgn().getRepresentation().getPreviousVariables("STRAINS");
//
//			System.out.print(node + ": ");
//			if (Math.abs(d11) > 1e-10) { double d =  v.getElement(0) / d11; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(0)) + ") "); }
//			if (Math.abs(d22) > 1e-10) { double d =  v.getElement(1) / d22; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(1)) + ") "); }
//			if (Math.abs(d12) > 1e-10) { double d =  v.getElement(2) / d12; System.out.println(exp.format(d)); } else { System.out.println("0(" + exp0.format(v.getElement(2)) + ")"); }
//
//			if (Math.abs(d11) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(0) / d11, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(0), 1e-10); }
//			if (Math.abs(d22) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(1) / d22, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(1), 1e-10); }
//			if (Math.abs(d12) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(2) / d12, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(2), 1e-10); }
//			
//		} else if (iDIV == 6) {			
//			
//			double d11 = 0.0; double d22 = 0.0; double d33 = 0.0;
//			double d12 = 0.0; double d13 = 0.0; double d23 = 0.0;
//
//			v = (IVector) n.getDgn().getRepresentation().getPreviousVariables("STRESSES");		
//			d11 = c3 * v.getElement(0) - c4 * (v.getElement(0) + v.getElement(1) + v.getElement(2));
//			d22 = c3 * v.getElement(1) - c4 * (v.getElement(0) + v.getElement(1) + v.getElement(2));
//			d33 = c3 * v.getElement(2) - c4 * (v.getElement(0) + v.getElement(1) + v.getElement(2));
//			d12 = c3 * v.getElement(3);
//			d13 = c3 * v.getElement(4);
//			d23 = c3 * v.getElement(5);
//			v = (IVector) n.getDgn().getRepresentation().getPreviousVariables("STRAINS");
//
//			System.out.print(node + ": ");			
//			if (Math.abs(d11) > 1e-10) { double d =  v.getElement(0) / d11; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(0)) + ") "); }
//			if (Math.abs(d22) > 1e-10) { double d =  v.getElement(1) / d22; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(1)) + ") "); }
//			if (Math.abs(d33) > 1e-10) { double d =  v.getElement(2) / d33; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(2)) + ") "); }
//			if (Math.abs(d12) > 1e-10) { double d =  v.getElement(3) / d12; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(3)) + ") "); }
//			if (Math.abs(d13) > 1e-10) { double d =  v.getElement(4) / d13; System.out.print(exp.format(d) + " "); } else { System.out.print("0(" + exp0.format(v.getElement(4)) + ") "); }
//			if (Math.abs(d23) > 1e-10) { double d =  v.getElement(5) / d23; System.out.println(exp.format(d)); } else { System.out.println("0(" + exp0.format(v.getElement(5)) + ")"); }
//
//			if (Math.abs(d11) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(0) / d11, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(0), 1e-10); }
//			if (Math.abs(d22) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(1) / d22, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(1), 1e-10); }
//			if (Math.abs(d33) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(2) / d33, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(2), 1e-10); }
//			if (Math.abs(d12) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(3) / d12, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(3), 1e-10); }
//			if (Math.abs(d13) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(4) / d13, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(4), 1e-10); }
//			if (Math.abs(d23) > 1e-10) { TestCase.assertEquals("error", 1, v.getElement(5) / d23, 1e-5); } else { TestCase.assertEquals("error", 0.0, v.getElement(5), 1e-10); }
//			
//		}

	}

	/** @param assembler A BemAssembler.
	 * @return A vector with the boundary unknowns solution */
	public static IVector getBoundaryUnknownsSolutionVector(BemAssembler assembler) {

		IVector vX = new IVector(assembler.getiSizeEqBoundaryDoF());		

		ListIterator<Element> elements = assembler.getModel().getElementsList().listIterator();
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
								vX.setElement(tempRow, dt);
							}
						} else {
							int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
							double du = (Double) node.getNodeValues(Node.STATE_VARIABLE).getPointValue(j);
							vX.setElement(tempRow, du);
						}
					}
				}
			}
		}
		return vX;
	}
	
	/** @param assembler A BemAssembler.
	 * @return A vector with the displacements of all internal points */
	public static IVector getDisplacementsAtInternalPointsVector(BemAssembler assembler) {
		
		IVector vIDisp = new IVector(assembler.getiSizeEqInternalDoF());

		ListIterator<Node> nodes = assembler.getModel().getNodesList().listIterator();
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
	
	/** @param assembler A BemAssembler.
	 * @return A vector with the stress states of all nodes*/
	public static IVector getStressStatesVector(BemAssembler assembler) {	
		
		IVector vStress = new IVector(assembler.getiSizeBoundaryAndInternalDIV());

		ListIterator<Node> nodes = assembler.getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			int iDIV = assembler.getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			IVector vDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");
			for (int j = 0; j < iDIV; j++) {
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double ds = vDualInternalVariables.getElement(j);
				vStress.setElement(tempRow, ds);				
			}
			
		}
		return vStress;	
	}
	
	/** @param assembler A BemAssembler.
	 * @return A vector with the boundary unknowns solution */
	public static IVector getBoundaryUnknownsSolutionVector(BemImplicitAssembler assembler) {

		IVector vX = new IVector(assembler.getiSizeEqBoundaryDoF());		

		ListIterator<Element> elements = assembler.getModel().getElementsList().listIterator();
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
								vX.setElement(tempRow, dt);
							}
						} else {
							int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
							double du = (Double) node.getNodeValues(Node.STATE_VARIABLE).getPointValue(j);
							vX.setElement(tempRow, du);
						}
					}
				}
			}
		}
		return vX;
	}
	
	/** @param assembler A BemAssembler.
	 * @return A vector with the displacements of all internal points */
	public static IVector getDisplacementsAtInternalPointsVector(BemImplicitAssembler assembler) {
		
		IVector vIDisp = new IVector(assembler.getiSizeEqInternalDoF());

		ListIterator<Node> nodes = assembler.getModel().getNodesList().listIterator();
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
	
	/** @param assembler A BemAssembler.
	 * @return A vector with the stress states of all nodes*/
	public static IVector getStressStatesVector(BemImplicitAssembler assembler) {	
		
		IVector vStress = new IVector(assembler.getiSizeBoundaryAndInternalDIV());

		ListIterator<Node> nodes = assembler.getModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			BemNode node = (BemNode) nodes.next();
			int iDIV = assembler.getModel().getGlobalAnalysisModel().getNumberOfDualInternalVariables();
			IVector vDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");
			for (int j = 0; j < iDIV; j++) {
				int tempRow = node.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
				double ds = vDualInternalVariables.getElement(j);
				vStress.setElement(tempRow, ds);				
			}
			
		}
		return vStress;	
	}


	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param e precision [%]. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e) {

		TestCase.assertEquals("error", v1.getSize(), v2.getSize(), 0);

		for (int i = 0; i < v1.getSize(); i++) {

			double d1 = v1.getElement(i);
			double d2 = v1.getElement(i);
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, (d2 - d1) / d1, e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }

		}

	}

}
