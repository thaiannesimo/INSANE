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

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCase;

/** A auxiliary test class for BemAssembler test classes.
 * @author Filipe Emanuel.
 * @since January 2012 */
public class BEMTestsAuxiliaryClass {

	public static final String BOUNDARYSOLUTION = "BOUNDARYSOLUTION";
	public static final String INTERNALSOLUTION = "INTERNALSOLUTION";
	public static final String SECONDBIE_STRESS = "SECONDBIE_STRESS";
	public static final String SECONDBIE_STRAIN = "SECONDBIE_STRAIN";

	/** Write and print the solution.
	 * @param model A BemModel. */
	public static void writeTestSolution(BemModel model) {

		String name = model.getLabel();

		if (new File("D:\\", name + ".txt").exists()) {
			new File("D:\\", name + ".txt").delete();
		}

		File file = new File("D:\\", name + ".txt");		
		FileWriter fstream;
		try {
			fstream = new FileWriter(file);

			BufferedWriter out = new BufferedWriter(fstream);		

			out.write(name + "\n");
			out.newLine();
			out.write("STATE_VARIABLE:");
			out.newLine();

			ListIterator<Node> list1 = model.getNodesList().listIterator();
			while (list1.hasNext()) {
				BemNode node = (BemNode) list1.next();
				ArrayList<Double> array = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();			

				out.write(node.getLabel() + ": \t");
				for (int i = 0; i < array.size(); i++) {				
					out.write(array.get(i).toString());
					out.write("\t");
				}
				out.newLine();

			}

			out.write("\n" + Degeneration.DIVAR + ":\n");
			ListIterator<Node> list4 = model.getNodesList().listIterator();
			while (list4.hasNext()) {
				BemNode node = (BemNode) list4.next();			
				IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);

				out.write(node.getLabel() + ": \t");
				for (int i = 0; i < nodalDualInternalVariables.getSize(); i++) {
					Double d = nodalDualInternalVariables.getElement(i);
					out.write(d.toString());
					out.write("\t");
				}
				out.newLine();

			}

			out.write("\n" + Degeneration.IVAR + ":\n");
			ListIterator<Node> list5 = model.getNodesList().listIterator();
			while (list5.hasNext()) {
				BemNode node = (BemNode) list5.next();			
				IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);

				out.write(node.getLabel() + ": \t");
				for (int i = 0; i < nodalDualInternalVariables.getSize(); i++) {
					Double d = nodalDualInternalVariables.getElement(i);
					out.write(d.toString());
					out.write("\t");
				}
				out.newLine();

			}


			out.close();

		} catch (IOException e) {
			throw new UnsupportedOperationException("Exception.");
		}

	}

	/** Print Displacements, Tractions, Strains, Stresses and Equivalent Nodal Forces.
	 * @param model A BemModel. */
	public static void plotDTSSENF(BemModel model) {

		System.out.println("\n-------------------");
		System.out.println("Printing results...");
		System.out.println("-------------------");

		System.out.print("\nCOORDINATES: ");
		ListIterator<Node> list0 = model.getNodesList().listIterator();
		while (list0.hasNext()) {
			BemNode node = (BemNode) list0.next();
			System.out.print("\n" + node.getLabel() + ": ");
			for (int i = 0; i < 2; i++) {
				System.out.print(node.getCoords()[i] + " ");
			}
		}
		System.out.println("\n");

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
			System.out.print(nodalStateVariables + "\n");
		}

		System.out.println("\nTRACTIONS: ");
		ListIterator<Element> list2 = model.getElementsList().listIterator();
		while (list2.hasNext()) {
			Element element = list2.next();			
			if (element instanceof BemElement) {
				System.out.println(element.getLabel() + ": ");
				for (int i = 0; i < element.getIncidence().size(); i++) {				
					ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
					IVector nodalTractions = new IVector(array.size());
					for (int j = 0; j < array.size(); j++) {				
						nodalTractions.setElement(j, array.get(j));				
					}
					System.out.print(element.getIncidence().get(i).getLabel() + ": ");
					System.out.println(nodalTractions);							
				}			
			}
		}

		System.out.println("\nSTRAINS: ");
		ListIterator<Node> list3 = model.getNodesList().listIterator();
		while (list3.hasNext()) {
			BemNode node = (BemNode) list3.next();			
			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalDualInternalVariables);
		}

		System.out.println("\nSTRESSES: ");
		ListIterator<Node> list4 = model.getNodesList().listIterator();
		while (list4.hasNext()) {
			BemNode node = (BemNode) list4.next();			
			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
			System.out.print(node.getLabel() + ": ");
			System.out.print(nodalDualInternalVariables + "\n");
		}

	}	

	/** Check Stress-Strain elastic relation on all nodes a given model.
	 * @param model A BemModel.
	 * @param tol Tolerance. */
	public static void checkElasticStressStrainRelation(BemModel model, double tol) {

		//System.out.println("STRESS-STRAIN ELASTIC RELATION");
		
		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			checkElasticStressStrainRelation(nodeslist.next().getLabel(), model, tol);
		}
		
	}

	/** Check Stress-Strain elastic relation on a given node.
	 * @param node Node label.
	 * @param model A BemModel.
	 * @param tol Tolerance. */
	public static void checkElasticStressStrainRelation(String node, BemModel model, double tol) {

		BemNode n = (BemNode) model.getNode(node);
		Material m = n.getDgn().getMaterial();

		IVector realStress = (IVector) n.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
		IVector realStrain = (IVector) n.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR); 

		IMatrix mE = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());
		
		IVector elasticStress = mE.mul(realStrain);

		compareTwoVectors(realStress, elasticStress, tol);
		
		//System.out.println();

	}

	/** Compares multiple solutions for multiple sets.
	 * @param solutionKeys temp.
	 * @param sets temp.
	 * @param loadCase temp.
	 * @param e precision [unit]. */
	public static void compareSolutions(ArrayList<String> solutionKeys, ArrayList<Object[]> sets, LoadCase loadCase, double e) {		
		IVector[][] solutions = new IVector[solutionKeys.size()][sets.size()];		
		for (int i = 0; i < sets.size(); i++) {								
			solveSet(solutions, solutionKeys, sets.get(i), i, loadCase);			
		}
		compareSolutions(solutions, solutionKeys, e);		
	}

	/** Compares multiple solutions.
	 * @param solutions temp.
	 * @param solutionKeys temp.
	 * @param set temp.
	 * @param setKey temp.
	 * @param loadCase temp. */
	@SuppressWarnings("unchecked")
	public static void solveSet(IVector[][] solutions, ArrayList<String> solutionKeys, Object[] set, int setKey, LoadCase loadCase) {		

		if (set[0] instanceof BemAssembler) {

			BemAssembler eAssembler = (BemAssembler) set[0];
			BemProblemDriver problemDriver = (BemProblemDriver) set[1];
			int firstBieKey = (Integer) set[2];
			problemDriver.setFirstBIE(firstBieKey);

			HashMap<String, IVector> initialField = new HashMap<String, IVector>();
			if (set.length > 5 && set[5] != null) {
				initialField = (HashMap<String, IVector>) set[5];
			}

			solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialField);
			((BemModel) eAssembler.getModel()).setBoundarySolutionOnNodes(solutions[0][setKey]);

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.INTERNALSOLUTION)) {
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = eAssembler.evaluateInternalDisplacements();
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)) {
				int secondBieKey =  (Integer) set[3];
				problemDriver.setSecondBIE(secondBieKey);
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = eAssembler.evaluateSecondBIE();
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
				int secondBieKey =  (Integer) set[4];
				problemDriver.setSecondBIE(secondBieKey);
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = eAssembler.evaluateSecondBIE();
			}

		}

		if (set[0] instanceof BemImplicitAssembler) {

			BemImplicitAssembler iAssembler = (BemImplicitAssembler) set[0];
			BemProblemDriver problemDriver = (BemProblemDriver) set[1];
			int firstBieKey = (Integer) set[2];
			int secondBieKey = (Integer) set[3];
			problemDriver.setFirstBIE(firstBieKey);
			problemDriver.setSecondBIE(secondBieKey);

			HashMap<String, IVector> initialField = new HashMap<String, IVector>();
			if (set.length > 5 && set[5] != null) {
				initialField = (HashMap<String, IVector>) set[5];
			}

			iAssembler.getModel().setProblemDriver(problemDriver);
			iAssembler.init();
			iAssembler.setLoading(loadCase);
			addInitialField(iAssembler.getModel(), initialField);

			solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(iAssembler.getmNx(), iAssembler.getvY(), iAssembler.getmMx(), iAssembler.getvSo());			

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.INTERNALSOLUTION)) {
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = evaluateSolutionVector(iAssembler.getmNui(), iAssembler.getvY(), iAssembler.getmMui(), iAssembler.getvSo());
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)) {				
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = evaluateSolutionVector(iAssembler.getmNs(), iAssembler.getvY(), iAssembler.getmMs(), iAssembler.getvSo());
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
				secondBieKey =  (Integer) set[4];
				problemDriver.setSecondBIE(secondBieKey);

				iAssembler.init();
				iAssembler.setLoading(loadCase);
				addInitialField(iAssembler.getModel(), initialField);

				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = evaluateSolutionVector(iAssembler.getmNs(), iAssembler.getvY(), iAssembler.getmMs(), iAssembler.getvSo());
			}

		}

	}

	/** Evaluate the result vector for the given set.
	 * @param eAssembler temp.
	 * @param problemDriver temp.
	 * @param loadCase temp.
	 * @param initialField temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemAssembler eAssembler, BemProblemDriver problemDriver, LoadCase loadCase, HashMap<String, IVector> initialField) {
		eAssembler.getModel().setProblemDriver(problemDriver);
		eAssembler.init();
		eAssembler.setLoading(loadCase);
		addInitialField(eAssembler.getModel(), initialField);
		return evaluateSolutionVector(eAssembler);
	}

	/** Evaluate the result vector for the given matrix system (Used for Explicit Assemblers).
	 * @param eAssembler temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemAssembler eAssembler) {
		IVector fed = new IVector(eAssembler.getCup().getNumRow());
		fed.mul(eAssembler.getCup(), eAssembler.getXp());
		fed.negate();
		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(eAssembler.getCuu(), fed);
		return sel.getXVector();
	}

	/** Evaluate the result vector for the given matrix system (Used for Implicit Assemblers).
	 * @param mN Matrix N.
	 * @param vY Prescribed boundary values.
	 * @param mM Matrix N.
	 * @param vSo Prescribed initial field.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(IMatrix mN, IVector vY, IMatrix mM, IVector vSo) {
		IVector vSol = new IVector(mN.getNumRow());
		IVector p1 = new IVector(mN.getNumRow());
		IVector p2 = new IVector(mN.getNumRow());
		p1.mul(mN, vY);
		p2.mul(mM, vSo);
		vSol.add(p1);
		vSol.add(p2);
		return vSol;
	}

	/** Sets the initial field.
	 * @param model temp.
	 * @param initialField temp. */	
	public static void addInitialField(Model model, HashMap<String, IVector> initialField) {
		Iterator<String> iField = initialField.keySet().iterator();
		while (iField.hasNext()) {
			String key = iField.next();
			IVector vInitialField = initialField.get(key);
			BemNode n = ((BemNode) model.getNode(key));
			n.getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vInitialField);
		}
	}


	/** Compares multiple solutions.
	 * @param solutionsToCompare temp.
	 * @param solutionKeys temp.
	 * @param e precision [unit]. */
	public static void compareSolutions(IVector[][] solutionsToCompare, ArrayList<String> solutionKeys, double e) {		
		for (int i = 0; i < solutionsToCompare.length; i++) {
			//System.out.println(solutionKeys.get(i));
			for (int j = 1; j < solutionsToCompare[i].length; j++) {
				//System.out.print("C0-" + j + "\t");
				compareTwoVectors(solutionsToCompare[i][0], solutionsToCompare[i][j], e);
				//System.out.println();
			}
		}
	}

	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param e precision [unit]. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		for (int i = 0; i < v1.getSize(); i++) {
			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);
			//DecimalFormat exp = new DecimalFormat("0E00");			
			//if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
		}
	}
	
	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param iv initial position. 
	 * @param fv final position.
	 * @param e precision [unit]. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e, int iv, int fv) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		for (int i = iv; i <= fv; i++) {
			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);
			//DecimalFormat exp = new DecimalFormat("0E00");			
			//if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
		}
	}
	
	/** @param m1 reference matrix. 
	 * @param m2 test matrix.
	 * @param e tolerance. */
	public static void compareTwoMatrices(IMatrix m1, IMatrix m2, double e) {
		TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
		TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
		for (int i = 0; i < m1.getNumRow(); i++) {
			for (int j = 0; j < m1.getNumCol(); j++) {
			double d1 = m1.getElement(i, j);
			double d2 = m2.getElement(i, j);
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, (d2 - d1) / d1, e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
			}
		}
	}

}
