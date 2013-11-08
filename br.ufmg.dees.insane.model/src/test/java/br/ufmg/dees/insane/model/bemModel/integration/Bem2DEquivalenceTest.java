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
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of the equivalence of integrations.
 * @author Filipe Emanuel
 * @since September 2012 */
public class Bem2DEquivalenceTest extends TestCase {

	private BemModel model = new BemModel();
	private BemProblemDriver problemDriver = new BemProblemDriver();
	private FundamentalSolution fs = new Kelvin2DPlaneStrain();
	private AnalysisModel am = new BemPlaneStrain();

	private boolean print = false;

	/**  */
	@Override
	public void setUp() {

		problemDriver.setFundamentalSolution(fs);
		problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);

		Shape shapeL2 = new BL2();
		Shape shapeL3 = new BL3();
		Shape shapeQ4 = new BQ4();
		Shape shapeQ8 = new BQ8();

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.add(shapeL3);
		model.add(shapeQ4);
		model.add(shapeQ8);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

	}

	/**  */
	public void testEquivalence1() {

		// This test creates two continuous one dimensional elements,
		// one with linear (2 nodes) and the other with quadratic (3 nodes) approximation,
		// and compare their regular integration with two analogous, but arbitrarily
		// discontinuous, elements.

		if (print) {
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// ---------------------------------------------------------------------------------------

		BemNode nc1 = new BemNode(new IPoint3d(-2.0, +1.0)); nc1.setLabel("Nc1"); nc1.setInternal(true); model.add(nc1);
		BemNode nc2 = new BemNode(new IPoint3d(+2.5, +3.0)); nc2.setLabel("Nc2"); nc2.setInternal(true); model.add(nc2);
		BemNode nc3 = new BemNode(new IPoint3d(+0.5, +2.0)); nc3.setLabel("Nc3"); nc3.setInternal(true); model.add(nc3);

		BemNode cp1 = new BemNode(new IPoint3d(-9.0, +1.0)); cp1.setLabel("CP1"); cp1.setInternal(true); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(+4.0, -3.0)); cp2.setLabel("CP2"); cp2.setInternal(true); model.add(cp2);

		// ---------------------------------------------------------------------------------------

		BemElement eLC = new BemElement(); eLC.setLabel("eLC"); model.add(eLC); eLC.setShape(model.getShape("BL2"));
		BemElement eLD = new BemElement(); eLD.setLabel("eLD"); model.add(eLD); eLD.setShape(model.getShape("BL2"));
		eLC.addNode(nc1); eLD.addNode(nc1);
		eLC.addNode(nc2); eLD.addNode(nc2);

		BemElement eQC = new BemElement(); eQC.setLabel("eQC"); model.add(eQC); eQC.setShape(model.getShape("BL3"));
		BemElement eQD = new BemElement(); eQD.setLabel("eQD"); model.add(eQD); eQD.setShape(model.getShape("BL3"));
		eQC.addNode(nc1); eQD.addNode(nc1);
		eQC.addNode(nc2); eQD.addNode(nc2);
		eQC.addNode(nc3); eQD.addNode(nc3);

		eLD.setElementValues(BemElement.LAMBDA, new double[] {0.62, 0.13});
		eQD.setElementValues(BemElement.LAMBDA, new double[] {0.98, 0.83});

		// ---------------------------------------------------------------------------------------

		initModel();

		// ---------------------------------------------------------------------------------------

		HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

		BemIntegrator regular = new BemRegularIntegrator();

		int[] kernel = new int[]{FundamentalSolution.T, BemRegularIntegrator.KERNEL};

		regular.integrate(coefficientsMap, "ieLC1", kernel, eLC, cp1, fs);
		regular.integrate(coefficientsMap, "ieLC2", kernel, eLC, cp2, fs);
		regular.integrate(coefficientsMap, "ieLD1", kernel, eLD, cp1, fs);
		regular.integrate(coefficientsMap, "ieLD2", kernel, eLD, cp2, fs);

		IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
		IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

		compareTwoMatrices(ieLCmat, ieLDmat, 1e-8, print);

		regular.integrate(coefficientsMap, "ieQC1", kernel, eQC, cp1, fs);
		regular.integrate(coefficientsMap, "ieQC2", kernel, eQC, cp2, fs);
		regular.integrate(coefficientsMap, "ieQD1", kernel, eQD, cp1, fs);
		regular.integrate(coefficientsMap, "ieQD2", kernel, eQD, cp2, fs);

		IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
		IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

		compareTwoMatrices(ieQCmat, ieQDmat, 1e-8, print);

	}

	/**  */
	public void testEquivalence2() {

		// This test creates two continuous quadrilateral internal elements,
		// one with linear (4 nodes) and the other with quadratic (8 nodes) approximation,
		// and compare their regular integration with two analogous, but arbitrarily
		// discontinuous, elements.

		if (print) {
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// ---------------------------------------------------------------------------------------

		BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0)); nc1.setLabel("Nc1"); nc1.setInternal(true); model.add(nc1);
		BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0)); nc2.setLabel("Nc2"); nc2.setInternal(true); model.add(nc2);
		BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0)); nc3.setLabel("Nc3"); nc3.setInternal(true); model.add(nc3);
		BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0)); nc4.setLabel("Nc4"); nc4.setInternal(true); model.add(nc4);

		BemNode nc5 = new BemNode(new IPoint3d(+0.5, -4.0)); nc5.setLabel("Nc5"); nc5.setInternal(true); model.add(nc5);
		BemNode nc6 = new BemNode(new IPoint3d(+4.0, +0.5)); nc6.setLabel("Nc6"); nc6.setInternal(true); model.add(nc6);
		BemNode nc7 = new BemNode(new IPoint3d(+0.5, +5.0)); nc7.setLabel("Nc7"); nc7.setInternal(true); model.add(nc7);
		BemNode nc8 = new BemNode(new IPoint3d(-3.0, +0.5)); nc8.setLabel("Nc8"); nc8.setInternal(true); model.add(nc8);

		BemNode cp1 = new BemNode(new IPoint3d(-15.0, +1.0)); cp1.setLabel("CP1"); cp1.setInternal(true); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0)); cp2.setLabel("CP2"); cp2.setInternal(true); model.add(cp2);

		// ---------------------------------------------------------------------------------------

		BemElement eLC = new BemElement(); eLC.setLabel("eLC"); model.add(eLC); eLC.setShape(model.getShape("BQ4"));
		BemElement eLD = new BemElement(); eLD.setLabel("eLD"); model.add(eLD); eLD.setShape(model.getShape("BQ4"));
		eLC.addNode(nc1); eLD.addNode(nc1);
		eLC.addNode(nc2); eLD.addNode(nc2);
		eLC.addNode(nc3); eLD.addNode(nc3);
		eLC.addNode(nc4); eLD.addNode(nc4);

		BemElement eQC = new BemElement(); eQC.setLabel("eQC"); model.add(eQC); eQC.setShape(model.getShape("BQ8"));
		BemElement eQD = new BemElement(); eQD.setLabel("eQD"); model.add(eQD); eQD.setShape(model.getShape("BQ8"));
		eQC.addNode(nc1); eQD.addNode(nc1);
		eQC.addNode(nc2); eQD.addNode(nc2);
		eQC.addNode(nc3); eQD.addNode(nc3);
		eQC.addNode(nc4); eQD.addNode(nc4);
		eQC.addNode(nc5); eQD.addNode(nc5);
		eQC.addNode(nc6); eQD.addNode(nc6);
		eQC.addNode(nc7); eQD.addNode(nc7);
		eQC.addNode(nc8); eQD.addNode(nc8);

		eLD.setElementValues(BemElement.LAMBDA, new double[] {0.41, 0.62, 0.25, 0.13});
		eQD.setElementValues(BemElement.LAMBDA, new double[] {0.37, 0.15, 1.0, 0.73});

		// ---------------------------------------------------------------------------------------

		initModel();

		// ---------------------------------------------------------------------------------------

		HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

		BemIntegrator regular = new BemRegularIntegrator();

		int[] kernel = new int[]{FundamentalSolution.E, BemRegularIntegrator.KERNEL};

		regular.integrate(coefficientsMap, "ieLC1", kernel, eLC, cp1, fs);
		regular.integrate(coefficientsMap, "ieLC2", kernel, eLC, cp2, fs);
		regular.integrate(coefficientsMap, "ieLD1", kernel, eLD, cp1, fs);
		regular.integrate(coefficientsMap, "ieLD2", kernel, eLD, cp2, fs);

		IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
		IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

		compareTwoMatrices(ieLCmat, ieLDmat, 1e-8, print);

		regular.integrate(coefficientsMap, "ieQC1", kernel, eQC, cp1, fs);
		regular.integrate(coefficientsMap, "ieQC2", kernel, eQC, cp2, fs);
		regular.integrate(coefficientsMap, "ieQD1", kernel, eQD, cp1, fs);
		regular.integrate(coefficientsMap, "ieQD2", kernel, eQD, cp2, fs);

		IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
		IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

		compareTwoMatrices(ieQCmat, ieQDmat, 1e-8, print);

	}

	/**  */
	public void testEquivalence3() {

		// This test creates one continuous quadrilateral linear internal element,
		// and compare its regular integration with two analogous, but degenerated as triangles,
		// quadrilateral linear internal element.

		if (print) {
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		// ---------------------------------------------------------------------------------------

		BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0)); nc1.setLabel("Nc1"); nc1.setInternal(true); model.add(nc1);
		BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0)); nc2.setLabel("Nc2"); nc2.setInternal(true); model.add(nc2);
		BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0)); nc3.setLabel("Nc3"); nc3.setInternal(true); model.add(nc3);
		BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0)); nc4.setLabel("Nc4"); nc4.setInternal(true); model.add(nc4);

		BemNode cp1 = new BemNode(new IPoint3d(-15.0, +1.0)); cp1.setLabel("CP1"); cp1.setInternal(true); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0)); cp2.setLabel("CP2"); cp2.setInternal(true); model.add(cp2);

		// ---------------------------------------------------------------------------------------

		BemElement eLa = new BemElement(); eLa.setLabel("eLa"); model.add(eLa); eLa.setShape(model.getShape("BQ4"));
		BemElement eLb = new BemElement(); eLb.setLabel("eLb"); model.add(eLb); eLb.setShape(model.getShape("BQ4"));
		BemElement eLc = new BemElement(); eLc.setLabel("eLc"); model.add(eLc); eLc.setShape(model.getShape("BQ4"));
		eLa.addNode(nc1); eLb.addNode(nc1); eLc.addNode(nc1);
		eLa.addNode(nc2); eLb.addNode(nc1); eLc.addNode(nc2);
		eLa.addNode(nc3); eLb.addNode(nc3); eLc.addNode(nc3);
		eLa.addNode(nc3); eLb.addNode(nc4); eLc.addNode(nc4);

		// ---------------------------------------------------------------------------------------

		initModel();

		// ---------------------------------------------------------------------------------------

		HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

		BemIntegrator regular = new BemRegularIntegrator();

		int[] kernel = new int[]{FundamentalSolution.E, BemRegularIntegrator.KERNEL};

		regular.integrate(coefficientsMap, "ieLa1", kernel, eLa, cp1, fs);
		regular.integrate(coefficientsMap, "ieLa2", kernel, eLa, cp2, fs);
		regular.integrate(coefficientsMap, "ieLb1", kernel, eLb, cp1, fs);
		regular.integrate(coefficientsMap, "ieLb2", kernel, eLb, cp2, fs);

		IMatrix ieLabmat = coefficientsMap.get("ieLa1").add2(coefficientsMap.get("ieLa2")).add2(coefficientsMap.get("ieLb1")).add2(coefficientsMap.get("ieLb2"));

		regular.integrate(coefficientsMap, "ieLc1", kernel, eLc, cp1, fs);
		regular.integrate(coefficientsMap, "ieLc2", kernel, eLc, cp2, fs);

		IMatrix ieLcmat = coefficientsMap.get("ieLc1").add2(coefficientsMap.get("ieLc2"));

		compareTwoMatrices(ieLabmat, ieLcmat, 1e-8, print);

	}


	/**  */
	private void initModel() {
		for (int i = 0; i < model.getElementsList().size(); i++) {
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setProblemDriver(problemDriver);
		}
		model.init();
	}

	/** Verify two matrices with an error margin.
	 * @param m1 reference matrix.
	 * @param m2 test matrix.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	private void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {
		TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
		TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
		for (int i = 0; i < m1.getNumRow(); i++) {
			for (int j = 0; j < m1.getNumCol(); j++) {
				double d1 = m1.getElement(i, j);
				double d2 = m2.getElement(i, j);
				if (print) {
					DecimalFormat exp = new DecimalFormat("0E00");
					if (Math.abs(d1) > 1e-10) { System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
				}
				if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
			}
		}
	}

}