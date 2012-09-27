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
import java.text.DecimalFormat;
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
	 * @param model A BemModel.
	 * @param write write on file, true or false. */
	public static void writeTestSolution(BemModel model, boolean write) {

		if (write) {

			String name = model.getLabel();

			if (new File("D:\\Filipe\\Documents\\RESULTS\\XMLs\\", name + ".txt").exists()) {
				new File("D:\\Filipe\\Documents\\RESULTS\\XMLs\\", name + ".txt").delete();
			}

			File file = new File("D:\\Filipe\\Documents\\RESULTS\\XMLs\\", name + ".txt");		
			FileWriter fstream;
			try {
				fstream = new FileWriter(file);

				BufferedWriter out = new BufferedWriter(fstream);	

				out.write(name);

				out.write(printCoordinates(model, write));

				out.write(printElementsNodesNumbers(model, write));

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

	}

	/** Print Displacements, Tractions, Strains, Stresses and Equivalent Nodal Forces.
	 * @param model A BemModel.
	 * @param print display on console, true or false. */
	public static void plotDTSSENF(BemModel model, boolean print) {

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();

		if (print) {

			DecimalFormat exp = new DecimalFormat("0.0000000E00");

			System.out.println("\n-------------------");
			System.out.println("Printing results...");
			System.out.println("-------------------");

			printCoordinates(model, print);

			System.out.print("\n\nDISPLACEMENTS: ");
			ListIterator<Node> list1 = model.getNodesList().listIterator();
			while (list1.hasNext()) {
				BemNode node = (BemNode) list1.next();
				ArrayList<Double> array = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();			
				System.out.print("\n" + node.getLabel() + ": ");
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) { System.out.print(exp.format(array.get(i)) + " "); }
			}

			System.out.print("\n\nSTRAINS: ");
			ListIterator<Node> list3 = model.getNodesList().listIterator();
			while (list3.hasNext()) {
				BemNode node = (BemNode) list3.next();			
				IVector vector = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR);
				System.out.print("\n" + node.getLabel() + ": ");
				for (int i = 0; i < iDIV; i++) { System.out.print(exp.format(vector.getElement(i)) + " "); }
			}

			System.out.print("\n\nSTRESSES: ");
			ListIterator<Node> list4 = model.getNodesList().listIterator();
			while (list4.hasNext()) {
				BemNode node = (BemNode) list4.next();			
				IVector vector = (IVector) node.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
				System.out.print("\n" + node.getLabel() + ": ");
				for (int i = 0; i < iDIV; i++) { System.out.print(exp.format(vector.getElement(i)) + " "); }
			}

			System.out.print("\n\nTRACTIONS: ");
			ListIterator<Element> list2 = model.getElementsList().listIterator();
			while (list2.hasNext()) {
				BemElement element = (BemElement) list2.next();				
				if (!element.isInternal()) {
					System.out.println();
					for (int i = 0; i < element.getIncidence().size(); i++) {			
						ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
						System.out.print("\n" + element.getLabel() + " - " + element.getIncidence().get(i).getNode().getLabel() + ": ");
						for (int j = 0; j < element.getIncidence().get(i).getNode().getNumberOfDegreesOfFreedom(); j++) { System.out.print(exp.format(array.get(j)) + " "); }						
					}			
				}
			}

		}
	}

	/** Print Coordinates.
	 * @param model A BemModel.
	 * @param print display on console, true or false.
	 * @return A string to be printed. */
	public static String printCoordinates(BemModel model, boolean print) {
		String s = "";
		if (print) {
			s += "\n\nCOORDINATES AND RESTRAINS: ";
			ListIterator<Node> list0 = model.getNodesList().listIterator();
			while (list0.hasNext()) {
				BemNode node = (BemNode) list0.next();
				s += "\n" + node.getLabel() + ":\t";
				for (int i = 0; i < node.getCoords().length; i++) {
					s += node.getCoords()[i] + "\t";
				}
				if (!node.isInternal()) {
					for (int i = 0; i < node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().size(); i++) {
						s += node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i) + "\t";
					}
				} else {
					s += "(internal)";
				}
			}
		}
		return s;
	}

	/** Print Elements Nodes Numbers.
	 * @param model A BemModel.
	 * @param print display on console, true or false..
	 * @return A string to be printed. */
	public static String printElementsNodesNumbers(BemModel model, boolean print) {
		String s = "";
		if (print) {
			s += "\n\nELEMENT NODES AND TRACTIONS:";
			ListIterator<Element> list = model.getElementsList().listIterator();
			while (list.hasNext()) {
				BemElement element = (BemElement) list.next();
				s += "\n" + element.getLabel() + ": ";
				for (int i = 0; i < element.getIncidence().size(); i++) {	
					s += element.getIncidence().get(i).getNode().getLabel() + " ";
				}
				if (!element.isInternal()) {
					for (int i = 0; i < element.getIncidence().size(); i++) {			
						ArrayList<Double> array = element.getIncidence().get(i).getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue();
						s += "\n" + element.getLabel() + " - " + element.getIncidence().get(i).getNode().getLabel() + ":\t";
						for (int j = 0; j < element.getIncidence().get(i).getNode().getNumberOfDegreesOfFreedom(); j++) { s += array.get(j) + "\t"; }						
					}			
				} else {
					s += "(internal)";
				}
			}			
		}
		return s;
	}

	/** Print Displacements.
	 * @param model A BemModel.
	 * @param print display on console, true or false.
	 * @return A string to be printed. */
	public static String printDisplacements(BemModel model, boolean print) {
		String s = "";
		if (print) {			
			s += "\n\nDISPLACEMENTS: ";
			ListIterator<Node> list1 = model.getNodesList().listIterator();
			while (list1.hasNext()) { s += printDisplacements(list1.next(), print); }
			System.out.println();
			System.out.println();
		}
		return s;
	}

	/** Print Displacements.
	 * @param node A BemNode.
	 * @param print display on console, true or false.
	 * @return A string to be printed. */
	public static String printDisplacements(Node node, boolean print) {
		String s = "";
		if (print) {
			DecimalFormat exp = new DecimalFormat("0.0000000E00");
			ArrayList<Double> array = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();			
			s += "\n" + node.getLabel() + ": ";
			for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) { s += exp.format(array.get(i)) + " "; }
		}
		return s;
	}

	/** Compares multiple solutions for multiple sets.
	 * @param solutionKeys temp.
	 * @param sets temp.
	 * @param loadCase temp.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	public static void compareSolutions(ArrayList<String> solutionKeys, ArrayList<Object[]> sets, LoadCase loadCase, double e, boolean print) {		

		IVector[][] solutions = new IVector[solutionKeys.size()][sets.size()];		
		for (int i = 0; i < sets.size(); i++) {								
			solveSet(solutions, solutionKeys, sets.get(i), i, loadCase, print);			
		}

		for (int i = 0; i < solutionKeys.size(); i++) {
			if (print) { System.out.println(solutionKeys.get(i)); }
			for (int j = 1; j < solutions[i].length; j++) {			
				if (print) { System.out.print("C0-C" + j + "\t"); }				
				compareTwoVectors(solutions[i][0], solutions[i][j], e, print);				
				if (print) { System.out.println(); }
			}
		}

	}

	/** Compares multiple solutions.
	 * @param solutions temp.
	 * @param solutionKeys temp.
	 * @param set temp.
	 * @param setKey temp.
	 * @param loadCase temp.
	 * @param print display on console, true or false. */
	@SuppressWarnings("unchecked")
	public static void solveSet(IVector[][] solutions, ArrayList<String> solutionKeys, Object[] set, int setKey, LoadCase loadCase, boolean print) {
		
		BemProblemDriver problemDriver = (BemProblemDriver) ((Assembler) set[0]).getModel().getProblemDriver();		
		problemDriver.setFormulation((String) set[1]);
		
		if (set[0] instanceof BemExplicitAssembler) {

			BemExplicitAssembler eAssembler = (BemExplicitAssembler) set[0];		
			int firstBieKey = (Integer) set[2];
			problemDriver.setFirstBIE(firstBieKey);

			HashMap<String, IVector> initialField = new HashMap<String, IVector>();
			if (set.length > 5 && set[5] != null) {
				initialField = (HashMap<String, IVector>) set[5];
			}

			solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialField);
			((BemModel) eAssembler.getModel()).setBoundarySolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey]);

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


		if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS) && solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {

			if (print) { System.out.print("C" + setKey + "-C"); }

			((BemModel) ((Assembler) set[0]).getModel()).setSecondVariableSolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey], Degeneration.DIVAR);
			((BemModel) ((Assembler) set[0]).getModel()).setSecondVariableSolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey], Degeneration.IVAR);

			BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(((BemModel) ((Assembler) set[0]).getModel()), 1e-9, print);

		}

	}


	/** Evaluate the result vector for the given set.
	 * @param eAssembler temp.
	 * @param problemDriver temp.
	 * @param loadCase temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicitAssembler eAssembler, BemProblemDriver problemDriver, LoadCase loadCase) {
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		return evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialFieldStress);
	}
	
	/** Evaluate the result vector for the given set.
	 * @param eAssembler temp.
	 * @param problemDriver temp.
	 * @param loadCase temp.
	 * @param initialField temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicitAssembler eAssembler, BemProblemDriver problemDriver, LoadCase loadCase, HashMap<String, IVector> initialField) {
		eAssembler.init();
		eAssembler.setLoading(loadCase);
		addInitialField(eAssembler.getModel(), initialField);
		return evaluateSolutionVector(eAssembler);
	}

	/** Evaluate the result vector for the given matrix system (Used for Explicit Assemblers).
	 * @param eAssembler temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicitAssembler eAssembler) {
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

		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			((BemNode) nodeslist.next()).getDgn().getRepresentation().getPreviousVariables().remove("INITIALFIELD");
		}

		Iterator<String> iField = initialField.keySet().iterator();
		while (iField.hasNext()) {
			String key = iField.next();
			IVector vInitialField = initialField.get(key);
			BemNode n = ((BemNode) model.getNode(key));			
			n.getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vInitialField);
		}

	}

	/** Check Stress-Strain elastic relation on all nodes a given model.
	 * @param model A BemModel.
	 * @param tol Tolerance.
	 * @param print display on console, true or false.*/
	public static void checkElasticStressStrainRelation(BemModel model, double tol, boolean print) {

		if (print) { System.out.print("STRESS-STRAIN ELASTIC RELATION "); }

		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {
			checkElasticStressStrainRelation(nodeslist.next().getLabel(), model, tol, print);
		}

		if (print) { System.out.println(); }

	}

	/** Check Stress-Strain elastic relation on a given node.
	 * @param node Node label.
	 * @param model A BemModel.
	 * @param tol Tolerance.
	 * @param print display on console, true or false. */
	public static void checkElasticStressStrainRelation(String node, BemModel model, double tol, boolean print) {

		BemNode n = (BemNode) model.getNode(node);
		Material m = n.getDgn().getMaterial();

		IVector realStress = (IVector) n.getDgn().getRepresentation().getPreviousVariables(Degeneration.DIVAR);
		IVector realStrain = (IVector) n.getDgn().getRepresentation().getPreviousVariables(Degeneration.IVAR); 

		IMatrix mE = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());

		IVector elasticStress = mE.mul(realStrain);

		// (* If there is an initial field prescribed in the node, S = C:(E - Eo). *)		
		if (n.getDgn().getRepresentation().getPreviousVariables().containsKey("INITIALFIELD")) {

			double aux = 0.0;
			if (n.isInternal()) {
				aux = 1.0;
			} else {
				aux = 0.5;
			}

			IVector initialField = (IVector) n.getDgn().getRepresentation().getPreviousVariables("INITIALFIELD");
			IVector inelasticStress = new IVector(initialField.getSize());

			// (* If the initial field is a strain field. *)
			if (((BemProblemDriver) model.getProblemDriver()).getSecondBIEInitialFieldLabel().equals(Degeneration.IVAR)) {
				inelasticStress = mE.mul(initialField);
				inelasticStress.scale(aux);
				elasticStress.sub(inelasticStress);
			}

			// (* If the initial field is a stress field. *)
			if (((BemProblemDriver) model.getProblemDriver()).getSecondBIEInitialFieldLabel().equals(Degeneration.DIVAR)) {
				inelasticStress = initialField.scale2(aux);
				elasticStress.sub(inelasticStress);
			}

		}

		compareTwoVectors(realStress, elasticStress, tol, print);

	}

	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e, boolean print) {

		TestCase.assertEquals("error", v1.getSize(), v2.getSize());

		for (int i = 0; i < v1.getSize(); i++) {

			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);

			if (print) {
				DecimalFormat exp = new DecimalFormat("0E00"); if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
			}

			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }

		}		

	}

	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param e precision [unit].
	 * @param iv initial position. 
	 * @param fv final position.
	 * @param print display on console, true or false. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e, int iv, int fv, boolean print) {

		TestCase.assertEquals("error", v1.getSize(), v2.getSize());

		for (int i = iv; i <= fv; i++) {

			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);

			if (print) {
				DecimalFormat exp = new DecimalFormat("0E00"); if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
			}

			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }

		}		

	}

	/** @param m1 reference matrix. 
	 * @param m2 test matrix.
	 * @param e tolerance.
	 * @param print display on console, true or false. */
	public static void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {

		TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
		TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());

		for (int i = 0; i < m1.getNumRow(); i++) {
			for (int j = 0; j < m1.getNumCol(); j++) {

				double d1 = m1.getElement(i, j);
				double d2 = m2.getElement(i, j);

				if (print) {
					DecimalFormat exp = new DecimalFormat("0E00"); if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
				}

				if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, (d2 - d1) / d1, e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
			}
		}

	}

}
