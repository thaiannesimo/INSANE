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

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** A auxiliary test class for BemAssembler test classes.
 * @author Filipe Emanuel.
 * @since January 2012 */
public class BEMTestsAuxiliaryClass {

	public static final String BOUNDARYSOLUTION = "BOUNDARYSOLUTION";
	public static final String INTERNALSOLUTION = "INTERNALSOLUTION";
	public static final String SECONDBIE_STRESS = "SECONDBIE_STRESS";
	public static final String SECONDBIE_STRAIN = "SECONDBIE_STRAIN";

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

	/**@param sets temp.
	 * @param initialField temp. 
	 * @param field temp. */
	public static void  setInitialField(ArrayList<Object[]> sets, HashMap<String, IVector> initialField, String field) {
		for (int i = 0; i < sets.size(); i++) {
			sets.get(i)[5] = initialField;
			sets.get(i)[6] = field;
		}
	}

	/**@param sets temp.  */
	public static void setThreeBIEs(ArrayList<Object[]> sets) {
		for (int i = 0; i < sets.size(); i++) {
			sets.get(i)[2] = BemProblemDriver.DISP_BIE;
			sets.get(i)[3] = BemProblemDriver.STRESS_BIE;
			sets.get(i)[4] = BemProblemDriver.STRAIN_BIE;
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

		if (set[0] instanceof BemExplicit) {

			BemExplicit eAssembler = (BemExplicit) set[0];		
			String firstBieKey = (String) set[2];
			problemDriver.setFirstBIE(firstBieKey);

			if (set.length > 5 && set[5] != null) {
				HashMap<String, IVector> initialField = (HashMap<String, IVector>) set[5];
				String field = (String) set[6];				
				addInitialField((BemModel) eAssembler.getModel(), initialField, field);
			}

			solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(eAssembler, problemDriver, loadCase);
			((BemModel) eAssembler.getModel()).setBoundarySolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey]);

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.INTERNALSOLUTION)) {
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = eAssembler.evaluateInternalDisplacements();
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)) {
				String secondBieKey =  (String) set[3];
				problemDriver.setSecondBIE(secondBieKey);
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = eAssembler.evaluateSecondBIE();
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
				String secondBieKey =  (String) set[4];
				problemDriver.setSecondBIE(secondBieKey);
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = eAssembler.evaluateSecondBIE();
			}

		}

		if (set[0] instanceof BemImplicit) {

			BemImplicit iAssembler = (BemImplicit) set[0];		
			String firstBieKey = (String) set[2];
			String secondBieKey = (String) set[3];
			problemDriver.setFirstBIE(firstBieKey);
			problemDriver.setSecondBIE(secondBieKey);

			if (set.length > 5 && set[5] != null) {
				HashMap<String, IVector> initialField = (HashMap<String, IVector>) set[5];
				String field = (String) set[6];				
				addInitialField((BemModel) iAssembler.getModel(), initialField, field);
			}			

			iAssembler.getModel().setProblemDriver(problemDriver);
			iAssembler.init();
			iAssembler.setLoading(loadCase);			

			solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(iAssembler.getmNx(), iAssembler.getvY(), iAssembler.getmMx(), iAssembler.getvSo());			

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.INTERNALSOLUTION)) {
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = evaluateSolutionVector(iAssembler.getmNui(), iAssembler.getvY(), iAssembler.getmMui(), iAssembler.getvSo());
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)) {				
				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = evaluateSolutionVector(iAssembler.getmNs(), iAssembler.getvY(), iAssembler.getmMs(), iAssembler.getvSo());
			}

			if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
				secondBieKey = (String) set[4];
				problemDriver.setSecondBIE(secondBieKey);

				iAssembler.init();
				iAssembler.setLoading(loadCase);

				solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = evaluateSolutionVector(iAssembler.getmNs(), iAssembler.getvY(), iAssembler.getmMs(), iAssembler.getvSo());
			}

		}


		if (solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRESS) && solutionKeys.contains(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)) {

			if (print) { System.out.print("C" + setKey + "- "); }

			((BemModel) ((Assembler) set[0]).getModel()).setSecondVariableSolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey], Degeneration.DIVAR);
			((BemModel) ((Assembler) set[0]).getModel()).setSecondVariableSolutionOnNodes(solutions[solutionKeys.indexOf(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey], Degeneration.IVAR);

			BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(((BemModel) ((Assembler) set[0]).getModel()), 1e-9, print);

		}

	}


	/** Evaluate the result vector for the given set.
	 * @param eAssembler temp.
	 * @param problemDriver temp.
	 * @param loadCase temp.
	 * @param initialField temp.
	 * @param field temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicit eAssembler, BemProblemDriver problemDriver, LoadCase loadCase, HashMap<String, IVector> initialField, String field) {
		addInitialField((BemModel) eAssembler.getModel(), initialField, field);
		return evaluateSolutionVector(eAssembler, problemDriver, loadCase);
	}

	/** Evaluate the result vector for the given set.
	 * @param eAssembler temp.
	 * @param problemDriver temp.
	 * @param loadCase temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicit eAssembler, BemProblemDriver problemDriver, LoadCase loadCase) {
		eAssembler.init();
		eAssembler.setLoading(loadCase);		
		return evaluateSolutionVector(eAssembler);
	}

	/** Evaluate the result vector for the given matrix system (Used for Explicit Assemblers).
	 * @param eAssembler temp.
	 * @return A vector with the solution. */
	public static IVector evaluateSolutionVector(BemExplicit eAssembler) {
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
	 * @param initialField temp.
	 * @param field temp. */	
	public static void addInitialField(BemModel model, HashMap<String, IVector> initialField, String field) {	

		Iterator<String> iField = initialField.keySet().iterator();
		while (iField.hasNext()) {
			String key = iField.next();
			IVector vInitialField = initialField.get(key);
			BemNode n = ((BemNode) model.getNode(key));

			DoublePointValues dpv = new DoublePointValues();
			for (int i = 0; i < vInitialField.getSize(); i++) {
				dpv.addPointValue(vInitialField.getElement(i));
			}

			n.setNodeValues(field, dpv);
		}

		for (int i = 0; i < model.getElementsList().size(); i++) {
			BemElement be = (BemElement) model.getElementsList().get(i);
			if (be.isInternal()) { be.setFieldLabel(field); }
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
			BemNode node = (BemNode) nodeslist.next();
			if (node.isActive()) {
				checkElasticStressStrainRelation(node.getLabel(), model, tol, print);
			}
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

		ArrayList<BemElement> cppInternalElements = model.getNodeInternalElements(n);

		// (* If there is an initial field prescribed in the node, S = C:(E - Eo). *)
		for (int j = 0; j < cppInternalElements.size(); j++) {
			BemElement e = cppInternalElements.get(j);
			ElementNode elmNode = e.getIncidence().get(cppInternalElements.get(j).whichNode(n));
			ArrayList<Double> dpv = e.getElementNodeInternalElementField(elmNode);

			if (dpv != null) {

				double aux = 0.0;
				if (n.isInternal()) {
					aux = 1.0 / cppInternalElements.size();
				} else {
					aux = 0.5 / cppInternalElements.size();
				}

				IVector initialField = new IVector(dpv.size());
				for (int i = 0; i < dpv.size(); i++) { initialField.setElement(i, dpv.get(i)); }

				IVector inelasticStress = new IVector(initialField.getSize());				

				// (* If the initial field is a strain field. *)
				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
					inelasticStress = mE.mul(initialField);
					inelasticStress.scale(aux);
					elasticStress.sub(inelasticStress);
				}

				// (* If the initial field is a stress field. *)
				if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
					inelasticStress = initialField.scale2(aux);
					elasticStress.sub(inelasticStress);
				}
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
	
	/** Prints a vector.
	 * @param v A IVector.
	 * @param print display on console, true or false.
	 * @return A string to be printed. */
	public static String printVector(IVector v, boolean print) {
		String s = "\n\n";
		for (int i = 1; i < v.getSize(); i++) { s += v.getElement(i) + "\n"; }
		return s;
	}

}
