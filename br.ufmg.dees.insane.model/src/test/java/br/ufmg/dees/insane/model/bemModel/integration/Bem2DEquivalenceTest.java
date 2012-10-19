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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.BL2;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the equivalence of integrations.
 * @author Filipe Emanuel
 * @since September 2012 */
public class Bem2DEquivalenceTest extends TestCase {

	private BemModel model = new BemModel();
	private BemProblemDriver problemDriver = new BemProblemDriver();
	private AnalysisModel am = new BemPlaneStrain();

	private boolean print = false;

	private IVector au1;
	private IVector au2;

	private IVector at1;
	private IVector at2;

	/**  */
	public void setUp() {

		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		problemDriver.setFundamentalSolution(fs);
		problemDriver.setFormulation(BemProblemDriver.SELFREGULAR);
		problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE);
		problemDriver.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE_BIE);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);

		Shape shapeL2 = new BL2();
		Shape shapeL3 = new BL3();

		Shape shapeT3 = new T3();
		Shape shapeQ4 = new BQ4();		

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.add(shapeL3);
		model.add(shapeT3);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// --------------------------------------------------

		int iDoF = am.getDOFLabels().getSize();

		au1 = new IVector(iDoF);
		au1.setElement(0, -0.4531);
		au1.setElement(1, 0.08991);

		au2 = new IVector(iDoF);
		au2.setElement(0, 0.9737);
		au2.setElement(1, -0.3895);

		at1 = new IVector(iDoF);
		at1.setElement(0, 31.91);
		at1.setElement(1, -1.33);

		at2 = new IVector(iDoF);
		at2.setElement(0, -7.37);
		at2.setElement(1, 15.42);



	}

	/**  */
	public void initModel() {
		for (int i = 0; i < model.getElementsList().size(); i++) {		
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setProblemDriver(problemDriver);
		}		
		model.init();
	}

	/**  */
	public void testEquivalence1() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// -------------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(4.0, -3.0)); n1.setLabel("N1"); n1.setInternal(true); model.add(n1);

		BemNode nA = new BemNode(new IPoint3d(-2.0, 1.0)); nA.setLabel("NA"); model.add(nA);
		BemNode nB = new BemNode(new IPoint3d(0.0, 2.0)); nB.setLabel("NB"); model.add(nB);
		BemNode nC = new BemNode(new IPoint3d(2.0, 3.0)); nC.setLabel("NC"); model.add(nC);

		BemElement eLC1 = new BemElement(); eLC1.setLabel("eLC1"); eLC1.addNode(nA); eLC1.addNode(nC); model.add(eLC1);
		
		BemElement eLC1a = new BemElement(); eLC1a.setLabel("eLC1a"); eLC1a.addNode(nA); eLC1a.addNode(nB); model.add(eLC1a);
		BemElement eLC1b = new BemElement(); eLC1b.setLabel("eLC1b"); eLC1b.addNode(nB); eLC1b.addNode(nC); model.add(eLC1b);
		
		BemElement eLD1 = new BemElement(); eLD1.setLabel("eLD1"); eLD1.addNode(nA); eLD1.addNode(nC); model.add(eLD1);
		
		BemElement eQC1 = new BemElement(); eQC1.setLabel("eQC1"); eQC1.addNode(nA); eQC1.addNode(nC); eQC1.addNode(nB); model.add(eQC1);
		
		BemElement eQD1 = new BemElement(); eQD1.setLabel("eQD1"); eQD1.addNode(nA); eQD1.addNode(nC); eQD1.addNode(nB); model.add(eQD1);

		eLC1.setShape(model.getShape("BL2"));
		eLC1a.setShape(model.getShape("BL2"));
		eLC1b.setShape(model.getShape("BL2"));
		eQC1.setShape(model.getShape("BL3"));
		
		double[] lblN1 = new double[2]; lblN1[0] = 0.6; lblN1[1] = 0.6;
		eLD1.setElementValues(BemElement.LAMBDA, lblN1);
		eLD1.setShape(model.getShape("BL2"));

		double[] lbqN1 = new double[2]; lbqN1[0] = 1.0; lbqN1[1] = 0.1;
		eQD1.setElementValues(BemElement.LAMBDA, lbqN1);
		eQD1.setShape(model.getShape("BL3"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		Object[] set1 = new Object[3];
		set1[0] = node("N1");
		set1[1] = new BemElement[] {element("eLC1")};
		set1[2] = new Object[] {new IVector[] {au1, at1, au1, at1}};
		sets.add(set1);

		Object[] set2 = new Object[3];
		set2[0] = node("N1");
		set2[1] = new BemElement[] {element("eLC1a"), element("eLC1b")};
		set2[2] = new Object[] {new IVector[] {au1, at1, au1, at1}, new IVector[] {au1, at1, au1, at1}};
		sets.add(set2);
		
		Object[] set3 = new Object[3];
		set3[0] = node("N1");
		set3[1] = new BemElement[] {element("eLD1")};
		set3[2] = new Object[] {new IVector[] {au1, at1, au1, at1}};
		sets.add(set3);

		Object[] set4 = new Object[3];
		set4[0] = node("N1");
		set4[1] = new BemElement[] {element("eQC1")};
		set4[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1}};
		sets.add(set4);

		Object[] set5 = new Object[3];
		set5[0] = node("N1");
		set5[1] = new BemElement[] {element("eQD1")};
		set5[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1}};
		sets.add(set5);

		compareSolutions(sets, 1e-8, print);

	}

	/**  */
	public void testEquivalence2() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// -------------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(1.0, -4.0)); n1.setLabel("N1"); n1.setInternal(true); model.add(n1);

		BemNode nA = new BemNode(new IPoint3d(-2.0, 0.0)); nA.setLabel("NA"); model.add(nA);
		BemNode nB = new BemNode(new IPoint3d(0.0, 2.0)); nB.setLabel("NB"); model.add(nB);
		BemNode nC = new BemNode(new IPoint3d(3.0, 0.0)); nC.setLabel("NC"); model.add(nC);

		BemNode nAdisc = new BemNode(new IPoint3d(-2.0, 0.0)); nA.setLabel("NA"); model.add(nA);
		BemNode nCdisc = new BemNode(new IPoint3d(3.0, 0.0)); nC.setLabel("NC"); model.add(nC);

		BemElement eQC1 = new BemElement(); eQC1.setLabel("eQC1"); eQC1.addNode(nA); eQC1.addNode(nC); eQC1.addNode(nB); model.add(eQC1);
		BemElement eLD1 = new BemElement(); eLD1.setLabel("eLD1"); eLD1.addNode(nAdisc); eLD1.addNode(nCdisc); eLD1.addNode(nB); model.add(eLD1);

		eQC1.setShape(model.getShape("BL3"));

		double[] lbN1 = new double[2]; lbN1[0] = 0.5; lbN1[1] = 0.5;
		eLD1.setElementValues(BemElement.LAMBDA, lbN1);
		eLD1.setShape(model.getShape("BL3"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		Object[] set1 = new Object[3];
		set1[0] = node("N1");
		set1[1] = new BemElement[] {element("eQC1")};
		set1[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1}};
		sets.add(set1);

		Object[] set2 = new Object[3];
		set2[0] = node("N1");
		set2[1] = new BemElement[] {element("eLD1")};
		set2[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1}};
		sets.add(set2);

		compareSolutions(sets, 1e-8, print);

	}

	/**  */
	public void testEquivalence3() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// -------------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(10.0, -1.0)); n1.setLabel("N1"); n1.setInternal(true); model.add(n1);

		BemNode nA = new BemNode(new IPoint3d(-2.0, -2.0)); nA.setLabel("NA"); model.add(nA);
		BemNode nB = new BemNode(new IPoint3d(2.0, -2.0)); nB.setLabel("NB"); model.add(nB);
		BemNode nC = new BemNode(new IPoint3d(2.0, 2.0)); nC.setLabel("NC"); model.add(nC);
		BemNode nD = new BemNode(new IPoint3d(-2.0, 2.0)); nD.setLabel("ND"); model.add(nD);

		BemElement cLQC1 = new BemElement(); cLQC1.setLabel("cLQC1"); cLQC1.addNode(nA); cLQC1.addNode(nB); cLQC1.addNode(nC); cLQC1.addNode(nD); model.add(cLQC1);
		BemElement cLTC1a = new BemElement(); cLTC1a.setLabel("cLTC1a"); cLTC1a.addNode(nA); cLTC1a.addNode(nB); cLTC1a.addNode(nC); cLTC1a.addNode(nC); model.add(cLTC1a);
		BemElement cLTC1b = new BemElement(); cLTC1b.setLabel("cLTC1b"); cLTC1b.addNode(nA); cLTC1b.addNode(nA); cLTC1b.addNode(nC); cLTC1b.addNode(nD); model.add(cLTC1b);

		cLQC1.setShape(model.getShape("BQ4"));
		cLTC1a.setShape(model.getShape("BQ4"));
		cLTC1b.setShape(model.getShape("BQ4"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		Object[] set1 = new Object[3];
		set1[0] = node("N1");
		set1[1] = new BemElement[] {element("cLQC1")};
		set1[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1, au1, at1}};
		sets.add(set1);

		Object[] set2 = new Object[3];
		set2[0] = node("N1");
		set2[1] = new BemElement[] {element("cLTC1a"), element("cLTC1b")};
		set2[2] = new Object[] {new IVector[] {au1, at1, au1, at1, au1, at1, au1, at1}, new IVector[] {au1, at1, au1, at1, au1, at1, au1, at1}};
		sets.add(set2);

		compareSolutions(sets, 1e-8, print);

	}

	/** Compares multiple solutions.
	 * @param sets temp.
	 * @param e temp.
	 * @param print display on console, true or false. */
	private void compareSolutions(ArrayList<Object[]> sets, double e, boolean print) {

		IVector[] solutions = new IVector[sets.size()];
		for (int i = 0; i < sets.size(); i++) {
			solutions[i] = new IVector(model.getGlobalAnalysisModel().getDOFLabels().getSize());
			solveSet(solutions, sets.get(i), i);
		}

		for (int j = 1; j < solutions.length; j++) {			
			if (print) { System.out.print("C0-C" + j + "\t"); }				
			compareTwoVectors(solutions[0], solutions[j], e, print);				
			if (print) { System.out.println(); }
		}

	}

	/** Solve for a given set.
	 * @param solutions temp.
	 * @param set temp.
	 * @param setKey temp. */
	private void solveSet(IVector[] solutions, Object[] set, int setKey) {

		BemNode cp = (BemNode) set[0];
		BemElement[] elements = (BemElement[]) set[1];

		for (int i = 0; i < elements.length; i++) {

			IVector[] bc = (IVector[]) ((Object[]) set[2])[i];

			BemElement be = elements[i];
			HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
			be.getFirstBIEBoundaryCoefficients(cp, coefficients);

			IMatrix mUij = coefficients.get(BemElement.FIRST_BIE_FIRST_KERNEL);
			IMatrix mTij = coefficients.get(BemElement.FIRST_BIE_SECOND_KERNEL);

			int iDoF = be.getAnalysisModel().getDOFLabels().getSize();
			int nNodes = be.getShape().getNumberOfNodes();
			IVector u = new IVector(iDoF * nNodes);
			IVector t = new IVector(iDoF * nNodes);
			populateVectorsWithElementBoundaryConditions(iDoF, nNodes, bc, u, t);			

			solutions[setKey].add(mUij.mul(t).add2(mTij.mul(u)));

		}

	}

	/** Populate element boundary conditions (BC) vector..
	 * @param iDoF temp.
	 * @param nNodes temp.
	 * @param nodalFieldValues temp.
	 * @param u temp.
	 * @param t temp. */
	public void populateVectorsWithElementBoundaryConditions(int iDoF, int nNodes, IVector[] nodalFieldValues, IVector u, IVector t) {
		for (int i = 0; i < nNodes; i++) {
			u.add2(nodalFieldValues[2 * i], iDoF * i);
			t.add2(nodalFieldValues[2 * i + 1], iDoF * i);
		}
	}

	/** Verify two vector with an error margin.
	 * @param v1 reference vector. 
	 * @param v2 test vector.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	public void compareTwoVectors(IVector v1, IVector v2, double e, boolean print) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		for (int i = 0; i < v1.getSize(); i++) {
			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);
			if (print) {
				DecimalFormat exp = new DecimalFormat("0E00");
				if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
			}
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
		}
	}

	/** Get BemElement from model.
	 * @param s The element's label. 
	 * @return The BemElement asked. */
	public BemElement element(String s) { return (BemElement) model.getElement(s); }

	/** Get BemNode from model.
	 * @param s The node's label. 
	 * @return The BemNode asked. */
	public BemNode node(String s) {	return (BemNode) model.getNode(s); }

}