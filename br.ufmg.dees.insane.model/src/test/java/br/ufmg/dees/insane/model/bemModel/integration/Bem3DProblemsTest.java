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

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.BH8;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the regular integrations done for 3D problems.
 * (** All reference values based on a C++ BEM code. Error +/- 1e-5 **)
 * @author Filipe Emanuel
 * @since July 2012 */
public class Bem3DProblemsTest extends TestCase {

	private BemModel model = new BemModel();

	private Material mat = new LinearElasticIsotropic();

	private FundamentalSolution fs = new Kelvin3D();

	/**  */
	@Override
	public void setUp() {

		BemNode n1 = new BemNode(new IPoint3d(-10.5, 0.11, 1.41)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(-5.31, -0.53, 2.01)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(1.07, -0.98, 1.09)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(-9.47, 4.71, 2.51)); n4.setLabel("N4"); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(-0.53, 4.02, 2.34)); n5.setLabel("N5"); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(-8.72, 8.99, 2.98)); n6.setLabel("N6"); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(-4.31, 9.2, 3.01)); n7.setLabel("N7"); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(0.98, 8.71, 2.85)); n8.setLabel("N8"); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(-1.01, 14.31, -3.01)); n9.setLabel("N9"); model.add(n9);
		BemNode n10 = new BemNode(new IPoint3d(3.04, 13.07, -3.51)); n10.setLabel("N10"); model.add(n10);

		BemNode nc1 = new BemNode(new IPoint3d(0, 2, 1)); nc1.setLabel("NC1"); nc1.setInternal(true); model.add(nc1);
		BemNode nc2 = new BemNode(new IPoint3d(8, 1, 0)); nc2.setLabel("NC2"); nc2.setInternal(true); model.add(nc2);
		BemNode nc3 = new BemNode(new IPoint3d(6, 8, -1)); nc3.setLabel("NC3"); nc3.setInternal(true); model.add(nc3);
		BemNode nc4 = new BemNode(new IPoint3d(-1, 7, -1)); nc4.setLabel("NC4"); nc4.setInternal(true); model.add(nc4);
		BemNode nc5 = new BemNode(new IPoint3d(1, 1, 9)); nc5.setLabel("NC5"); nc5.setInternal(true); model.add(nc5);
		BemNode nc6 = new BemNode(new IPoint3d(8, 2, 8)); nc6.setLabel("NC6"); nc6.setInternal(true); model.add(nc6);
		BemNode nc7 = new BemNode(new IPoint3d(7, 7, 8)); nc7.setLabel("NC7"); nc7.setInternal(true); model.add(nc7);
		BemNode nc8 = new BemNode(new IPoint3d(0, 8, 9)); nc8.setLabel("NC8"); nc8.setInternal(true); model.add(nc8);

		AnalysisModel am = new BemSolidElasticity();

		ConstitutiveModel cm = new LinearElasticConstModel();

		mat.setMaterialValues(Material.ELASTICITY, 26710.3);
		mat.setMaterialValues(Material.POISSON, 0.245);

		BemElement e1 = new BemElement(); e1.setLabel("E1"); e1.addNode(n10); e1.addNode(n9); e1.addNode(n7); e1.addNode(n8); model.add(e1);
		BemElement e2 = new BemElement(); e2.setLabel("E2"); e2.addNode(n1); e2.addNode(n3); e2.addNode(n8); e2.addNode(n6); e2.addNode(n2); e2.addNode(n5); e2.addNode(n7); e2.addNode(n4); model.add(e2);
		BemElement c1 = new BemElement(); c1.setLabel("C1"); c1.addNode(nc1); c1.addNode(nc2); c1.addNode(nc3); c1.addNode(nc4); c1.addNode(nc5); c1.addNode(nc6); c1.addNode(nc7); c1.addNode(nc8); c1.setInternal(true); model.add(c1);

		e1.setShape(new BQ4());
		e2.setShape(new BQ8());
		c1.setShape(new BH8()); c1.setActive(false);

		BemProblemDriver problemDriver = new BemProblemDriver();
		problemDriver.setFundamentalSolution(fs);
		problemDriver.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		for (int i = 0; i < model.getElementsList().size(); i++) {
			BemElement e =  ((BemElement) model.getElementsList().get(i));
			e.setAnalysisModel(am);
			e.setProblemDriver(problemDriver);
		}

		model.setProblemDriver(problemDriver);
		model.setGlobalAnalysisModel(am);
		model.add(cm);
		model.add(mat);
		model.init();

	}

	/**  */
	public void testRegularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		IMatrix m;
		BemNode cp;
		BemElement e;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("T", new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("U", new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, 3.3691e-006  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 6.53142e-007 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -1.29064e-007 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 3.4687e-006  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 6.80684e-007 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -1.22677e-007 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 6.53142e-007 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 3.42171e-006 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -1.37663e-007 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 6.80684e-007 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 3.75909e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -1.53767e-007 / m.getElement(1, 5), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0, -0.00198542  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00117832  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.00069116  / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00195093  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00136811  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.000712913 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.000149666 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.00020953  / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.000604818 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000185375 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.00028098  / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000677495 / m.getElement(2, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N6");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, 5.58257e-007 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 6.83188e-006 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -1.85788e-007 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 3.34416e-007 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 5.48802e-006 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -1.05458e-007 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -6.58447e-007 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -1.85788e-007 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 6.89612e-006 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -5.00479e-007 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -1.05458e-007 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 5.56234e-006 / m.getElement(2, 11), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0, -0.00385288  / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00286407  / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.00409555  / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00236701  / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.00211699  / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.00258533  / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.00410088  / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.000787884 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.00156604  / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00271557  / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.000442783 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.000860319 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, 1.41495e-006 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 1.62597e-005 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -2.05244e-006 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, 1.0086e-006  / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, 1.84989e-005 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -2.71798e-006 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -1.17295e-006 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -2.67693e-006 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, 1.5612e-005  / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -1.01521e-006 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, -1.8595e-006  / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 1.20406e-005 / m.getElement(2, 23), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.00154827  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000996077 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.000387809 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00175462  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.00153954  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.000412385 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00165835  / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00133571  / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.000711251 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.000992408 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.0047789   / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00111826  / m.getElement(1, 11), 1e-5);

	}

	/**  */
	public void testRegularIntegrationIn3D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		IMatrix m;
		BemNode cp;
		BemElement c;

		double e = 1e-5;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("E", new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("W", new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1, -7.10991634995E-08 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.00000045601976621 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.000000245017361171 / m.getElement(2, 0), e);
		assertEquals("error", 1, -0.00000019710282744 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00000130742608806 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.000000332196703684 / m.getElement(2, 1), e);
		assertEquals("error", 1, 0.000000076853111684 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000000236031028336 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.000000238737802918 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, 0.000000454976991834 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.000000480374207515 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.000000194417021919 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, 0.000000194417021919 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.000000814681889565 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.000000674965729708 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, -0.00000023746782471 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.000000194417021919 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.000000206418268391 / m.getElement(2, 4), e);
		assertEquals("error", 1, -0.000000194899823776 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.000000218197969789 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.000000115292865199 / m.getElement(2, 6), e);
		assertEquals("error", 1, -0.000000236824224149 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00000100765418264 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000000217596002899 / m.getElement(2, 7), e);
		assertEquals("error", 1, 0.000000144706934273 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.000000259566922895 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.000000164454557169 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, 0.000000566245979071 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.000000661722108084 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.000000249876141619 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, 0.000000249876141619 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.000000612502002167 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.000000524877025965 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, -0.000000279613134069 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.000000249876141619 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.000000280190949662 / m.getElement(2, 10), e);
		assertEquals("error", 1, -0.000000336260075245 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.000000237100669072 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.000000145458769254 / m.getElement(2, 12), e);
		assertEquals("error", 1, -0.000000277927910214 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.0000012390617227 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000000257067457991 / m.getElement(2, 13), e);
		assertEquals("error", 1, 0.00000018526202684 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.000000293561380916 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.000000291634934283 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, 0.000000811608650342 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.000000912906535229 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.000000377000214933 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, 0.000000377000214933 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.000000854026154814 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.000000755147938498 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, -0.00000045149992757 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.000000377000214933 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.000000449716598174 / m.getElement(2, 16), e);
		assertEquals("error", 1, -0.000000120695448712 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.000000622669992029 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000000371001554509 / m.getElement(2, 18), e);
		assertEquals("error", 1, -0.000000251249607615 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00000174325588699 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.000000440768136118 / m.getElement(2, 19), e);
		assertEquals("error", 1, 8.89144672765E-08 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.000000257944104769 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.000000436212658637 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, 0.000000654378148356 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.000000670245871797 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.000000293205599268 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, 0.000000293205599268 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00000118981583491 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.00000101910403562 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, -0.000000378046144286 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.000000293205599268 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.000000330081796906 / m.getElement(2, 22), e);
		assertEquals("error", 1, -4.62024899113E-08 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.000000335393385251 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000000269298691463 / m.getElement(2, 24), e);
		assertEquals("error", 1, -9.40573981007E-08 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.000000750166677983 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.000000214016132125 / m.getElement(2, 25), e);
		assertEquals("error", 1, -4.80937527335E-09 / m.getElement(0, 26), e);	assertEquals("error", 1, 2.24770390443E-08 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.000000402405692302 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, 0.000000311908576496 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.00000030881679767 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.000000178563503601 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, 0.000000178563503601 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.00000072789449563 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.000000669779000792 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, -0.000000244579672042 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000000178563503601 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.000000219568774843 / m.getElement(2, 28), e);
		assertEquals("error", 1, -0.000000120790357083 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000000178415237779 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.000000141114311818 / m.getElement(2, 30), e);
		assertEquals("error", 1, -0.000000106867645214 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.000000581364122658 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.000000138841885842 / m.getElement(2, 31), e);
		assertEquals("error", 1, 2.24730227416E-08 / m.getElement(0, 32), e);	assertEquals("error", 1, -3.43831982262E-08 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.000000283491840166 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, 0.000000367206514031 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.000000410621879654 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.000000224349390815 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, 0.000000224349390815 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.000000555156900966 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.000000511238553584 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, -0.000000275200703305 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.000000224349390815 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.000000281281211698 / m.getElement(2, 34), e);
		assertEquals("error", 1, -0.000000182938683317 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.000000194232561218 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.000000184642381485 / m.getElement(2, 36), e);
		assertEquals("error", 1, -8.72726648662E-08 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.000000614774274254 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.000000110316149344 / m.getElement(2, 37), e);
		assertEquals("error", 1, -9.77693792473E-09 / m.getElement(0, 38), e);	assertEquals("error", 1, 2.57712529383E-08 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.000000474245635208 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, 0.000000466485653118 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.000000501765127634 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.000000304420843466 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, 0.000000304420843466 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.000000702353697022 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.000000686489467274 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, -0.000000407395166193 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.000000304420843466 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.000000424269400692 / m.getElement(2, 40), e);
		assertEquals("error", 1, -6.89901059781E-08 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.000000415543350353 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.000000393559448836 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.000000086188955684 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.000000836667595892 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.000000199835836161 / m.getElement(2, 43), e);
		assertEquals("error", 1, -4.21812148277E-08 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.000000128359978464 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.000000705882059476 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, 0.000000397908785182 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.000000378359561076 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.000000243299968293 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, 0.000000243299968293 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.000000958031183877 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.000000941812113999 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, -0.00000036463589888 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.000000243299968293 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.00000033435182022 / m.getElement(2, 46), e);

		m = coefficients.get("W");

		assertEquals("error", 1, 0.00118522879517 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.00117345313994 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.0000165605116429 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.000734969697029 / m.getElement(3, 0), e);	assertEquals("error", 1, -0.000862745784064 / m.getElement(5, 0), e);	assertEquals("error", 1, 0.00038535426596 / m.getElement(4, 0), e);
		assertEquals("error", 1, 0.00000182863279314 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.00251369308817 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00106665845053 / m.getElement(2, 1), e);	assertEquals("error", 1, 0.00161428824571 / m.getElement(3, 1), e);	assertEquals("error", 1, 0.00274635023652 / m.getElement(5, 1), e);	assertEquals("error", 1, -0.000959155236419 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.00021406654616 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000125661001184 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00154300800649 / m.getElement(2, 2), e);	assertEquals("error", 1, -0.0000578641267338 / m.getElement(3, 2), e);	assertEquals("error", 1, -0.00048499253464 / m.getElement(5, 2), e);	assertEquals("error", 1, 0.000154326772522 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, -0.000340349435507 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00200890850723 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.000336756134788 / m.getElement(2, 3), e);	assertEquals("error", 0.5, 0.000341185852567 / m.getElement(3, 3), e);	assertEquals("error", 0.5, -0.00126964839274 / m.getElement(5, 3), e);	assertEquals("error", 0.5, 0.000172501272752 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.00019086358825 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.00341823243233 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.000186889661174 / m.getElement(2, 5), e);	assertEquals("error", 0.5, -0.00126964839274 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.00108265516676 / m.getElement(5, 5), e);	assertEquals("error", 0.5, 0.000550173214999 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, 0.000183842151265 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.00116066735111 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.000047185342173 / m.getElement(2, 4), e);	assertEquals("error", 0.5, 0.000172501272752 / m.getElement(3, 4), e);	assertEquals("error", 0.5, 0.000550173214999 / m.getElement(5, 4), e);	assertEquals("error", 0.5, 0.000634197457444 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00135691624986 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.0000899329898863 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.000157054377124 / m.getElement(2, 6), e);	assertEquals("error", 1, -0.000422152735435 / m.getElement(3, 6), e);	assertEquals("error", 1, -0.0000973897054602 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.000223492848997 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.000787462987144 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.00105683421104 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000590365129525 / m.getElement(2, 7), e);	assertEquals("error", 1, 0.00177393656166 / m.getElement(3, 7), e);	assertEquals("error", 1, 0.00164726804916 / m.getElement(5, 7), e);	assertEquals("error", 1, -0.00105402329588 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.000114783599861 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.000149435644995 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.00129008139972 / m.getElement(2, 8), e);	assertEquals("error", 1, -0.000248244267988 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.000528013824329 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.000291416107488 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, 0.000107979013129 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00230406831022 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.000281887480576 / m.getElement(2, 9), e);	assertEquals("error", 0.5, -0.000710028935052 / m.getElement(3, 9), e);	assertEquals("error", 0.5, -0.00145307361573 / m.getElement(5, 9), e);	assertEquals("error", 0.5, 0.000658990404467 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, 0.000393505995022 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00213816374964 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.0000371181238461 / m.getElement(2, 11), e);	assertEquals("error", 0.5, -0.00145307361573 / m.getElement(3, 11), e);	assertEquals("error", 0.5, -0.000447799573692 / m.getElement(5, 11), e);	assertEquals("error", 0.5, 0.000568591385412 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, -0.0000354934513027 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.00131300959618 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.0000324298071883 / m.getElement(2, 10), e);	assertEquals("error", 0.5, 0.000658990404467 / m.getElement(3, 10), e);	assertEquals("error", 0.5, 0.000568591385412 / m.getElement(5, 10), e);	assertEquals("error", 0.5, 0.000362746789472 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.00219091623592 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.000448146381408 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.000271823454805 / m.getElement(2, 12), e);	assertEquals("error", 1, -0.000404312557932 / m.getElement(3, 12), e);	assertEquals("error", 1, 0.0000211178768957 / m.getElement(5, 12), e);	assertEquals("error", 1, 0.00026405436894 / m.getElement(4, 12), e);
		assertEquals("error", 1, -0.00139292724481 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.000858398950949 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.00107875668998 / m.getElement(2, 13), e);	assertEquals("error", 1, 0.00248944365137 / m.getElement(3, 13), e);	assertEquals("error", 1, 0.00233991630032 / m.getElement(5, 13), e);	assertEquals("error", 1, -0.00167880755065 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.000195432634606 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.0000575850063779 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.00211215412701 / m.getElement(2, 14), e);	assertEquals("error", 1, -0.000240165245757 / m.getElement(3, 14), e);	assertEquals("error", 1, -0.000643810437428 / m.getElement(5, 14), e);	assertEquals("error", 1, 0.000409261998105 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, 0.000481994564971 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00337575077427 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.000646141877146 / m.getElement(2, 15), e);	assertEquals("error", 0.5, -0.00130132380422 / m.getElement(3, 15), e);	assertEquals("error", 0.5, -0.00242306818165 / m.getElement(5, 15), e);	assertEquals("error", 0.5, 0.00129220015487 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, 0.000846058693066 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00316485711649 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.000181130378742 / m.getElement(2, 17), e);	assertEquals("error", 0.5, -0.00242306818165 / m.getElement(3, 17), e);	assertEquals("error", 0.5, -0.000869449026432 / m.getElement(5, 17), e);	assertEquals("error", 0.5, 0.00112547123953 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, -0.000218975709459 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.00216183762905 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.0000737680802939 / m.getElement(2, 16), e);	assertEquals("error", 0.5, 0.00129220015487 / m.getElement(3, 16), e);	assertEquals("error", 0.5, 0.00112547123953 / m.getElement(5, 16), e);	assertEquals("error", 0.5, 0.000448437124662 / m.getElement(4, 16), e);
		assertEquals("error", 1, 0.0020397276267 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.00178238156556 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000137101989414 / m.getElement(2, 18), e);	assertEquals("error", 1, -0.00112522762036 / m.getElement(3, 18), e);	assertEquals("error", 1, -0.00145310382671 / m.getElement(5, 18), e);	assertEquals("error", 1, 0.00065290603109 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.0000895067675139 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.00347359941742 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00198993150962 / m.getElement(2, 19), e);	assertEquals("error", 1, 0.0024602433365 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.00436572738527 / m.getElement(5, 19), e);	assertEquals("error", 1, -0.00158705998917 / m.getElement(4, 19), e);
		assertEquals("error", 1, -0.000328375314887 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.000583520480846 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00250572230861 / m.getElement(2, 20), e);	assertEquals("error", 1, 0.0000517824746179 / m.getElement(3, 20), e);	assertEquals("error", 1, -0.000453707547969 / m.getElement(5, 20), e);	assertEquals("error", 1, 0.000157599329788 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, -0.000459020646369 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.0031264503105 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.00071798944861 / m.getElement(2, 21), e);	assertEquals("error", 0.5, 0.000519991004819 / m.getElement(3, 21), e);	assertEquals("error", 0.5, -0.00216186267971 / m.getElement(5, 21), e);	assertEquals("error", 0.5, 0.000366976161512 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.000271859860846 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.00554697135113 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0007275364179 / m.getElement(2, 23), e);	assertEquals("error", 0.5, -0.00216186267971 / m.getElement(3, 23), e);	assertEquals("error", 0.5, -0.00209764876738 / m.getElement(5, 23), e);	assertEquals("error", 0.5, 0.00107828505699 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, 0.000279855278286 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.00196011074197 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.000215451423017 / m.getElement(2, 22), e);	assertEquals("error", 0.5, 0.000366976161512 / m.getElement(3, 22), e);	assertEquals("error", 0.5, 0.00107828505699 / m.getElement(5, 22), e);	assertEquals("error", 0.5, 0.00104173250362 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.000811957588106 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.00062831130491 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000287499133939 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.000481848187225 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.000760319517269 / m.getElement(5, 24), e);	assertEquals("error", 1, 0.000377858350942 / m.getElement(4, 24), e);
		assertEquals("error", 1, -0.0000200614237207 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.000300335814381 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.00124662676411 / m.getElement(2, 25), e);	assertEquals("error", 1, 0.000668781162529 / m.getElement(3, 25), e);	assertEquals("error", 1, 0.00151733175276 / m.getElement(5, 25), e);	assertEquals("error", 1, -0.000633341451391 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.0000841357678011 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.000969888937217 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.000893280680273 / m.getElement(2, 26), e);	assertEquals("error", 1, 0.000309618547507 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.00041627020408 / m.getElement(5, 26), e);	assertEquals("error", 1, -0.000125586272456 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, -0.000243308730188 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.000907320619565 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.000548158004544 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.000337048415542 / m.getElement(3, 27), e);	assertEquals("error", 0.5, -0.000915407506825 / m.getElement(5, 27), e);	assertEquals("error", 0.5, 0.000108139543394 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, -0.000196683835514 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00208096743452 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.000979905885835 / m.getElement(2, 29), e);	assertEquals("error", 0.5, -0.000915407506825 / m.getElement(3, 29), e);	assertEquals("error", 0.5, -0.00146213804895 / m.getElement(5, 29), e);	assertEquals("error", 0.5, 0.000677164037431 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, 0.000194795612978 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.000816404189355 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00030864901042 / m.getElement(2, 28), e);	assertEquals("error", 0.5, 0.000108139543394 / m.getElement(3, 28), e);	assertEquals("error", 0.5, 0.000677164037431 / m.getElement(5, 28), e);	assertEquals("error", 0.5, 0.000422638406413 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.000925089472783 / m.getElement(0, 30), e);	assertEquals("error", 1, 0.000013722733524 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.0000307449644298 / m.getElement(2, 30), e);	assertEquals("error", 1, -0.000335465692809 / m.getElement(3, 30), e);	assertEquals("error", 1, -0.000171759755793 / m.getElement(5, 30), e);	assertEquals("error", 1, 0.000263578086791 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.000372528907153 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.0000971690679293 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.000779361868464 / m.getElement(2, 31), e);	assertEquals("error", 1, 0.000722048504929 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.000937431887243 / m.getElement(5, 31), e);	assertEquals("error", 1, -0.000696568519946 / m.getElement(4, 31), e);
		assertEquals("error", 1, -0.000180581213535 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.000542946476892 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.000870182156238 / m.getElement(2, 32), e);	assertEquals("error", 1, 0.000260880435722 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.00010873839386 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.0000459708158468 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, -0.0000244294266886 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00103308477105 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.000571916701843 / m.getElement(2, 33), e);	assertEquals("error", 0.5, -0.000209440748487 / m.getElement(3, 33), e);	assertEquals("error", 0.5, -0.00105109375818 / m.getElement(5, 33), e);	assertEquals("error", 0.5, 0.00047547548598 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, 0.000248300202443 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00135749184548 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.000528798352097 / m.getElement(2, 35), e);	assertEquals("error", 0.5, -0.00105109375818 / m.getElement(3, 35), e);	assertEquals("error", 0.5, -0.000847143848725 / m.getElement(5, 35), e);	assertEquals("error", 0.5, 0.000740130192704 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, 0.0000334888593295 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.000926657747407 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.000276060043308 / m.getElement(2, 34), e);	assertEquals("error", 0.5, 0.00047547548598 / m.getElement(3, 34), e);	assertEquals("error", 0.5, 0.000740130192704 / m.getElement(5, 34), e);	assertEquals("error", 0.5, 0.000110364248737 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.00137296376775 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.000113927015387 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.0000451018080764 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.000379457400114 / m.getElement(3, 36), e);	assertEquals("error", 1, -0.000167358028935 / m.getElement(5, 36), e);	assertEquals("error", 1, 0.000363619254235 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.000551352541838 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.000642066985202 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.00109961533757 / m.getElement(2, 37), e);	assertEquals("error", 1, 0.000752820528184 / m.getElement(3, 37), e);	assertEquals("error", 1, 0.000975340938546 / m.getElement(5, 37), e);	assertEquals("error", 1, -0.000892716968025 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.000324336670422 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.000941424673466 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.00106072729381 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.00056161729387 / m.getElement(3, 38), e);	assertEquals("error", 1, 0.00049320462928 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.000268007094324 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, 0.0000696998614064 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.0012019777897 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.00101077455539 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.000290644852693 / m.getElement(3, 39), e);	assertEquals("error", 0.5, -0.00148273082109 / m.getElement(5, 39), e);	assertEquals("error", 0.5, 0.000795775884657 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, 0.000457722259356 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00160042122684 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00111828491757 / m.getElement(2, 41), e);	assertEquals("error", 0.5, -0.00148273082109 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.00126915728326 / m.getElement(5, 41), e);	assertEquals("error", 0.5, 0.0012536861356 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, -0.0000193036437809 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.00127563986604 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00065092999234 / m.getElement(2, 40), e);	assertEquals("error", 0.5, 0.000795775884657 / m.getElement(3, 40), e);	assertEquals("error", 0.5, 0.0012536861356 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.0000219231125765 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.00125989965387 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.000769286013192 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.000614947844135 / m.getElement(2, 42), e);	assertEquals("error", 1, -0.000663325934201 / m.getElement(3, 42), e);	assertEquals("error", 1, -0.00116412093946 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.000606625006534 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.0000950333271095 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.000206669022729 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.00185965556677 / m.getElement(2, 43), e);	assertEquals("error", 1, 0.000761569799239 / m.getElement(3, 43), e);	assertEquals("error", 1, 0.0017898915061 / m.getElement(5, 43), e);	assertEquals("error", 1, -0.000844214115264 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.000081727298078 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.00169201136868 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.00087762502671 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.000625633033713 / m.getElement(3, 44), e);	assertEquals("error", 1, 0.00120631706822 / m.getElement(5, 44), e);	assertEquals("error", 1, -0.000402045876309 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, -0.000315581149507 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.00110931458393 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.000973377818408 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.000520667691003 / m.getElement(3, 45), e);	assertEquals("error", 0.5, -0.00131766942282 / m.getElement(5, 45), e);	assertEquals("error", 0.5, 0.000191983143198 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.000284000408995 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.00267001203657 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00208643759869 / m.getElement(2, 47), e);	assertEquals("error", 0.5, -0.00131766942282 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.00231740298207 / m.getElement(5, 47), e);	assertEquals("error", 0.5, 0.00116144387544 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, 0.000299349376466 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00115148974533 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.000709321506376 / m.getElement(2, 46), e);	assertEquals("error", 0.5, 0.000191983143198 / m.getElement(3, 46), e);	assertEquals("error", 0.5, 0.00116144387544 / m.getElement(5, 46), e);	assertEquals("error", 0.5, 0.000624638439409 / m.getElement(4, 46), e);

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemElement e;

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N10");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.000025559778468 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000100167995236 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0000036050106658 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.0000158148844356 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.000000270115055753 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000207019953381 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000953910364762 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.000000729860486131 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.00000154843493753 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.0000107552270359 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.000000888860388243 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000163337251843 / m.getElement(0, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00000204286618685 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.0000161813421291 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000171294403545 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000194374519983 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.0000283040913398 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000388124022507 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, 3.44043200041E-08 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.0000126598129291 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.00000229727455882 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.000000738756905822 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.0000111450757941 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000188148294915 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N7");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00000127804130756 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000000676235573907 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000778590953446 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000149709804747 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.0000012289718222 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.0000101292903321 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.00000313686813189 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000183110126277 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 0.0000227218974836 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000157936646458 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.000000528613012045 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.0000119422508564 / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.0000076337439593 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000135339236068 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.000000523901733675 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000799023883919 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000871693463419 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.000000781007625811 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00000774639337281 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00000135765886793 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.000000532849453808 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000749096864549 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.00000108928878602 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000414822608549 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, 0.0000342407371227 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.00000412317540987 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, -0.00000202829383109 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, 0.0000321355001505 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.00000513922997905 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000182281782847 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, 0.0000199526739048 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00000331481542052 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000098706570705 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, 0.0000200013601371 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.00000300865697631 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.00000101366812589 / m.getElement(0, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N6");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.00000190277984033 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000105148628506 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.000000013808278982 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000110871033759 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.00000969616081423 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -6.26175244742E-08 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000167922327516 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.0000110379354022 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.000000129708973866 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 7.41583787145E-08 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.00000338790877542 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -7.42580086328E-08 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.00000396378958857 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.000031756086373 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, 0.000000564517045785 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000465174014905 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, 0.0000298858717647 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000331556007875 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.00000501510124789 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, 0.0000395420407987 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, 0.000000192652832881 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000391726297181 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, 0.0000415421421081 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 0.000000575863608832 / m.getElement(1, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.000000414416684575 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, 9.00670982872E-08 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000836821778978 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000449578891048 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000140368940938 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.0000111032665502 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000341583759085 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.000000175179538692 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.0000112538075356 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.000000237659065416 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, 3.69084553682E-08 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.0000100810057959 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 0.000000484709093606 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.000000534640113996 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, 0.0000368677548914 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, 0.000000577864577784 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, 0.000000258108162498 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, 0.000030156070936 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, 0.00000113946929367 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, 0.00000060118846158 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, 0.0000332283986419 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, 0.00000196154408902 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, 0.00000152131465974 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 0.0000570861612425 / m.getElement(2, 23), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn3D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		IMatrix m;
		BemNode cp;
		BemElement c;

		double e = 1e-3;
		// Values bellow were evaluated using 8 Gauss points for integration.
		// If 8 are used, tolerance 'e' can be made equal to 1E-6.

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.0000148135402451 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.00000206205082824 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.00000112713602848 / m.getElement(2, 0), e);
		assertEquals("error", 1, 0.00000307602018829 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.0000132727969226 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.0000029416574895 / m.getElement(2, 1), e);
		assertEquals("error", 1, 0.00000305692863274 / m.getElement(0, 2), e);	assertEquals("error", 1, 0.00000347525298896 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.00000984185739088 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, -0.00000938951249448 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00000977465927285 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.00000172894770738 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, -0.00000172894770738 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00000560474098902 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.00000797631033376 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, -0.00000741926245004 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.00000172894770738 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.0000097937508284 / m.getElement(2, 4), e);
		assertEquals("error", 1, -0.00000841811254478 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.000000703819338224 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.000000564408639499 / m.getElement(2, 6), e);
		assertEquals("error", 1, 0.00000220029733493 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.0000018697505163 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.00000081599861595 / m.getElement(2, 7), e);
		assertEquals("error", 1, 0.0000023414323615 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.000000972094800417 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.00000145342992279 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, -0.00000307463044773 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.00000353826943077 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.00000045461176786 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, -0.00000045461176786 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00000096319581442 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00000139871630909 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, -0.00000234360306987 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.00000045461176786 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.0000033971344042 / m.getElement(2, 10), e);
		assertEquals("error", 1, -0.00000410905386382 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.000000356966649623 / m.getElement(1, 12), e);	assertEquals("error", 1, -9.96421907288E-08 / m.getElement(2, 12), e);
		assertEquals("error", 1, 3.52004089889E-08 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.00000334095377013 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.000000156003777957 / m.getElement(2, 13), e);
		assertEquals("error", 1, 0.00000165867599628 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.0000015040575609 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.000000668328558543 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, -0.0000036047440191 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.00000354020935809 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.000000432666992587 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, -0.000000432666992587 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.000000749947326637 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.00000174371980857 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, -0.00000100559329532 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.000000432666992587 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.0000019167337708 / m.getElement(2, 16), e);
		assertEquals("error", 1, -0.00000339428400079 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.00000240579960158 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000000716618731707 / m.getElement(2, 18), e);
		assertEquals("error", 1, -0.000000610846209756 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.0000103402092148 / m.getElement(1, 19), e);	assertEquals("error", 1, 3.95203271384E-08 / m.getElement(2, 19), e);
		assertEquals("error", 1, 0.00000135184995806 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.00000285463045246 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.000002391663329 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, -0.00000511426562661 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.00000453874148549 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.000000770800799691 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, -0.000000770800799691 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00000238169697476 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.00000466543477572 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, -0.00000170459857019 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.000000770800799691 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.00000257604531767 / m.getElement(2, 22), e);
		assertEquals("error", 1, -0.00000264493250037 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.000000608702409462 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.00000122742192059 / m.getElement(2, 24), e);
		assertEquals("error", 1, 0.0000011952584537 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.0000019184669529 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.0000019264753626 / m.getElement(2, 25), e);
		assertEquals("error", 1, -0.000000674285974942 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.000000256615401331 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.00000642509351985 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, -0.00000171015417544 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.00000194903530378 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.000000826355376692 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, -0.000000826355376692 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.00000291617788971 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.00000257547198623 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, -0.00000361523133171 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.000000826355376692 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00000381857973242 / m.getElement(2, 28), e);
		assertEquals("error", 1, -0.00000312901809463 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000000174115649355 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00000036529401239 / m.getElement(2, 30), e);
		assertEquals("error", 1, 0.00000124080741584 / m.getElement(0, 31), e);	assertEquals("error", 1, -0.000000521297799689 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.00000103452309055 / m.getElement(2, 31), e);
		assertEquals("error", 1, 9.96300827988E-08 / m.getElement(0, 32), e);	assertEquals("error", 1, 4.48622208361E-08 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00000212199952272 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, -0.00000113718658523 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.00000140699327039 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.000000517419702704 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, -0.000000517419702704 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.00000111614688131 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.000000918208715039 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, -0.00000251596398425 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.000000517419702704 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.00000254817060343 / m.getElement(2, 34), e);
		assertEquals("error", 1, -0.00000193062549266 / m.getElement(0, 36), e);	assertEquals("error", 1, -3.68611171196E-08 / m.getElement(1, 36), e);	assertEquals("error", 1, -3.29426720888E-09 / m.getElement(2, 36), e);
		assertEquals("error", 1, 0.000000314206741819 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00000132718991603 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.000000315740330934 / m.getElement(2, 37), e);
		assertEquals("error", 1, 0.000000251610181025 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.000000215688614166 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.0000014560976812 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, -0.00000173688783541 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.00000170624516055 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.000000759494976891 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, -0.000000759494976891 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00000137731255376 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00000148433810413 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, -0.0000016963471519 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.000000759494976891 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00000176884172135 / m.getElement(2, 40), e);
		assertEquals("error", 1, -0.00000111818405563 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.00000115807439047 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.00000115962909523 / m.getElement(2, 42), e);
		assertEquals("error", 1, 5.48965839841E-08 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.00000318150415081 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.000000171833557112 / m.getElement(2, 43), e);
		assertEquals("error", 1, -0.000000123939050962 / m.getElement(0, 44), e);	assertEquals("error", 1, -4.32306997339E-08 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.0000034003484178 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, -0.00000190139354553 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.0000017026642485 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.000000844770250174 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, -0.000000844770250174 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.00000289092870351 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00000310269863573 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, -0.00000190313316539 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.000000844770250174 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.00000188149988345 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.0000046541570959 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000758624893101 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.000000625848282312 / m.getElement(2, 0), e);
		assertEquals("error", 1, -0.00000115940955776 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.00000106772124703 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.000000719589517927 / m.getElement(2, 1), e);
		assertEquals("error", 1, -0.00000105263504055 / m.getElement(0, 2), e);	assertEquals("error", 1, 0.000000552416653325 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.00000141490975485 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, -0.00000264454011377 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00000245587462984 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.000000862705394979 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, 0.000000862705394979 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00000123625799584 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.00000133349856735 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, -0.00000258169579608 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.000000862705394979 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00000256264914705 / m.getElement(2, 4), e);
		assertEquals("error", 1, 0.00000809668414173 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.000000282349502942 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.000000781490530857 / m.getElement(2, 6), e);
		assertEquals("error", 1, -0.000000653379714936 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.00000727714127631 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.00000140644458624 / m.getElement(2, 7), e);
		assertEquals("error", 1, -0.00000165837263732 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.00000151052291032 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.00000714935508721 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, -0.00000783651910803 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00000791058793419 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.00000294867032497 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, 0.00000294867032497 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00000593840262441 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00000660834570065 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, -0.0000065633566798 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.00000294867032497 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.00000690559501181 / m.getElement(2, 10), e);
		assertEquals("error", 1, 0.00000216371208243 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.00000056213494421 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.000000360816683217 / m.getElement(2, 12), e);
		assertEquals("error", 1, 0.000000848986580286 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.00000474003486512 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000000278990970201 / m.getElement(2, 13), e);
		assertEquals("error", 1, -0.00000105170642524 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.00000145349229877 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.00000137756051721 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, -0.0000034710567317 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00000375202410832 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00000100658062027 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, 0.00000100658062027 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.0000021971866117 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.00000257969937714 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, -0.00000155737895828 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.00000100658062027 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.0000018513311028 / m.getElement(2, 16), e);
		assertEquals("error", 1, 0.00000243457753295 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.000000481306754327 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.000000196856890885 / m.getElement(2, 18), e);
		assertEquals("error", 1, -5.12321584466E-08 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.00000145915414984 / m.getElement(1, 19), e);	assertEquals("error", 1, 8.62445547023E-08 / m.getElement(2, 19), e);
		assertEquals("error", 1, -0.00000090231111383 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.000000735039395871 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.000000529155257923 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, -0.00000226580330092 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.0000021412793451 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.00000059143177534 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, 0.00000059143177534 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.000000860862373827 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.00000104945715072 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, -0.00000114396381941 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.00000059143177534 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.00000129020038972 / m.getElement(2, 22), e);
		assertEquals("error", 1, 0.00000167580601934 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.000000111287490642 / m.getElement(1, 24), e);	assertEquals("error", 1, -8.75695317428E-08 / m.getElement(2, 24), e);
		assertEquals("error", 1, -0.000000738256250537 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.000000366280753871 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.000000833130023476 / m.getElement(2, 25), e);
		assertEquals("error", 1, 0.000000253803457843 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.000000129891415435 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.00000200918643271 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, -0.00000101056600684 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.00000102541372224 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.000000599158768725 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, 0.000000599158768725 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.00000103753190875 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.00000102916993163 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, -0.00000195823146397 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000000599158768725 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00000201747343062 / m.getElement(2, 28), e);
		assertEquals("error", 1, 0.00000135255608998 / m.getElement(0, 30), e);	assertEquals("error", 1, 0.000000478670220031 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.00000108240354015 / m.getElement(2, 30), e);
		assertEquals("error", 1, -0.000000517650185764 / m.getElement(0, 31), e);	assertEquals("error", 1, -0.00000125571275551 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.00000117075741566 / m.getElement(2, 31), e);
		assertEquals("error", 1, 0.000000552548997957 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.000000577244721444 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00000466511293238 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, -0.00000152620601326 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00000153632716941 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.000000962047250352 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, 0.000000962047250352 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.00000239987737319 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.00000258212095473 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, -0.0000024882312487 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.000000962047250352 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.00000260652635313 / m.getElement(2, 34), e);
		assertEquals("error", 1, 0.000000713302728804 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.000000541729329011 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.000000655396108893 / m.getElement(2, 36), e);
		assertEquals("error", 1, 9.39829151425E-08 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00000168921436707 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.000000050318793463 / m.getElement(2, 37), e);
		assertEquals("error", 1, 0.000000071828019812 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.0000001311916015 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.00000203515011833 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, -0.00000135121353935 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.00000139541588796 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.000000768312509292 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, 0.000000768312509292 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00000191776667332 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00000202413446986 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, -0.00000131268935789 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.000000768312509292 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00000137326099263 / m.getElement(2, 40), e);
		assertEquals("error", 1, 0.00000114976209424 / m.getElement(0, 42), e);	assertEquals("error", 1, -5.99966228003E-08 / m.getElement(1, 42), e);	assertEquals("error", 1, 6.95413428003E-09 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.000000204787169351 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.000000722000229241 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.000000247091096306 / m.getElement(2, 43), e);
		assertEquals("error", 1, -3.39510318641E-08 / m.getElement(0, 44), e);	assertEquals("error", 1, 2.26682411226E-08 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.00000112410594208 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, -0.00000118410074289 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.00000114388545661 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.000000640558749722 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, 0.000000640558749722 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.00000104093995698 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00000110143587896 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, -0.000001281076919 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.000000640558749722 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00000131472159409 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC3");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.00000156637218941 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000414873136558 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.000000321541894775 / m.getElement(2, 0), e);
		assertEquals("error", 1, 9.75690857288E-08 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00000255886623969 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.000000243346394004 / m.getElement(2, 1), e);
		assertEquals("error", 1, -0.000000389572619506 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000000447053594767 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.00000136621755504 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, 0.0000020972628023 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00000198413444848 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.00000090891027354 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, -0.00000090891027354 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.000002150124141 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.00000206508234409 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, -0.00000158523585222 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.00000090891027354 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00000149699274324 / m.getElement(2, 4), e);
		assertEquals("error", 1, 0.000000883974474676 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.00000216108993106 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.0000014910862118 / m.getElement(2, 6), e);
		assertEquals("error", 1, 0.000000122183087809 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.0000060138299064 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.00000104986868913 / m.getElement(2, 7), e);
		assertEquals("error", 1, -0.000000205735213727 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00000068507501176 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.0000026300068804 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, 0.0000025282964366 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00000130712205509 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.0000006015853378 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, -0.0000006015853378 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00000429013528734 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.0000040043113559 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, -0.00000174918038641 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.0000006015853378 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.000000979203753551 / m.getElement(2, 10), e);
		assertEquals("error", 1, 0.00000618810791097 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00000306879706188 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.00000338744152975 / m.getElement(2, 12), e);
		assertEquals("error", 1, -0.00000112967946253 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.0000103083023062 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.000000538351862688 / m.getElement(2, 13), e);
		assertEquals("error", 1, -0.000000811539384935 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.000000287004667627 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.0000110112170301 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, 0.00000722363026247 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00000515738179815 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.00000241348671414 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, -0.00000241348671414 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.00000995085371863 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.0000100054226567 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, -0.00000710176405157 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.00000241348671414 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.00000547552187574 / m.getElement(2, 16), e);
		assertEquals("error", 1, 0.0000046500234887 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.000000230543585799 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.000000134117015529 / m.getElement(2, 18), e);
		assertEquals("error", 1, -0.00000114502793303 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00000211112483832 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.000000736103008712 / m.getElement(2, 19), e);
		assertEquals("error", 1, -0.000000762889834308 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.000000369547499251 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.00000281588051352 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, 0.00000315005593535 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00000291436387017 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.00000131208334018 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, -0.00000131208334018 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00000254132907532 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0000025499648503 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, -0.00000341154909956 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.00000131208334018 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.00000329650196889 / m.getElement(2, 22), e);
		assertEquals("error", 1, 0.000000514674293912 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.000000405265290796 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000000569166924853 / m.getElement(2, 24), e);
		assertEquals("error", 1, -0.000000134040697111 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.000000892974940252 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.000000219641182239 / m.getElement(2, 25), e);
		assertEquals("error", 1, 0.000000236056284781 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.000000357266737411 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.00000194517803956 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, 0.000000845631125057 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.000000778902166798 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.000000551783577976 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, -0.000000551783577976 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.00000149223979622 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00000160816315326 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, -0.00000114271405361 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.000000551783577976 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00000114899914869 / m.getElement(2, 28), e);
		assertEquals("error", 1, 0.00000018698021589 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000000950917831893 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.00000121002854913 / m.getElement(2, 30), e);
		assertEquals("error", 1, -5.11035818341E-08 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.00000155699246474 / m.getElement(1, 31), e);	assertEquals("error", 1, 2.95356309077E-08 / m.getElement(2, 31), e);
		assertEquals("error", 1, 0.000000112852006186 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.000000587406724357 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00000274748290202 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, 0.000000815902608679 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.000000317112346368 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.000000226887820675 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, -0.000000226887820675 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.0000022027754183 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.00000235422716493 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, -0.00000102228250008 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.000000226887820675 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.000000481067934388 / m.getElement(2, 34), e);
		assertEquals("error", 1, 0.000000715692134539 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.000000882984144429 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.00000183871356132 / m.getElement(2, 36), e);
		assertEquals("error", 1, -0.000000396621569832 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.0000012406503699 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.00000124028470277 / m.getElement(2, 37), e);
		assertEquals("error", 1, 0.000000411896823919 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.000000978457972892 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.0000057485917022 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, 0.00000109500363941 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.000000685496819213 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.000000476749602715 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, -0.000000476749602715 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00000271176048501 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00000295644575673 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, -0.00000211333162646 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.000000476749602715 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00000149401521296 / m.getElement(2, 40), e);
		assertEquals("error", 1, 0.00000121117373944 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.000000176718426676 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.000000478558683601 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.000000657011169426 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.000000495321976259 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.00000100524895821 / m.getElement(2, 43), e);
		assertEquals("error", 1, 0.000000499097780773 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.000000411145430243 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.00000313742301026 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, 0.000000903596239537 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.000000902227193012 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.000000602060183936 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, -0.000000602060183936 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.00000144275026371 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00000149146009646 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, -0.00000196944053832 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.000000602060183936 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00000205833614321 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC4");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.00000250602204677 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000386948634324 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.000000492622174672 / m.getElement(2, 0), e);
		assertEquals("error", 1, 0.000000248255944622 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00000259894095364 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.000000210829874213 / m.getElement(2, 1), e);
		assertEquals("error", 1, 0.000000215197686323 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000000112356326266 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.00000291523811632 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, 0.00000272133602206 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00000277554631802 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.00000145442051601 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, 0.00000145442051601 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00000306348087267 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.00000299592833011 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, -0.00000278168857222 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.00000145442051601 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.00000280860457632 / m.getElement(2, 4), e);
		assertEquals("error", 1, -0.00000295519408796 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.000000474318378277 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.000000405206167376 / m.getElement(2, 6), e);
		assertEquals("error", 1, 0.000000639166577115 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00000084887659087 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.000000346417754013 / m.getElement(2, 7), e);
		assertEquals("error", 1, 0.000000674674317541 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.000000349910230416 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.000000916313585502 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, 0.00000191516147189 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.00000179067981689 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.000000766592588937 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, 0.000000766592588937 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00000109711559725 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.00000109093286319 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, -0.00000184873951864 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.000000766592588937 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.00000175517207647 / m.getElement(2, 10), e);
		assertEquals("error", 1, -0.00000620650819009 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.000000465407711916 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.00000101068854877 / m.getElement(2, 12), e);
		assertEquals("error", 1, 0.00000222701981862 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.000000474868212197 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.0000012281987136 / m.getElement(2, 13), e);
		assertEquals("error", 1, 0.00000103934391942 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.00000019393433629 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.00000189851132561 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, 0.00000157028594487 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.00000212554696823 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00000065528889436 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, 0.00000065528889436 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.0000012603422205 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.000000910943896664 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, -0.00000349922948287 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.00000065528889436 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.00000331322286743 / m.getElement(2, 16), e);
		assertEquals("error", 1, -0.00000980325050691 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.00000019954128581 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000000339923158117 / m.getElement(2, 18), e);
		assertEquals("error", 1, 0.00000364660369175 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00000305025047819 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.00000354013691673 / m.getElement(2, 19), e);
		assertEquals("error", 1, -0.000000024241544553 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.000000247036604358 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.0000102314451329 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, 0.00000438633729563 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.00000550353495843 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.00000243250794746 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, 0.00000243250794746 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00000586240370837 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0000048329151858 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, -0.00000906261746699 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.00000243250794746 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.00000917438019472 / m.getElement(2, 22), e);
		assertEquals("error", 1, -0.000000705481868059 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.00000029587238528 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000000609608309441 / m.getElement(2, 24), e);
		assertEquals("error", 1, 0.000000326427913645 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.000000637951181037 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.000000616892279532 / m.getElement(2, 25), e);
		assertEquals("error", 1, -0.000000432450162502 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.000000441253924797 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.00000264601874616 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, 0.000000863767230442 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.0000008749164163 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.000000641149166237 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, 0.000000641149166237 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.0000014845512669 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00000160089354052 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, -0.00000149183523699 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000000641149166237 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00000163379449245 / m.getElement(2, 28), e);
		assertEquals("error", 1, -0.00000117460267817 / m.getElement(0, 30), e);	assertEquals("error", 1, 9.22182932564E-08 / m.getElement(1, 30), e);	assertEquals("error", 1, -9.62374330484E-08 / m.getElement(2, 30), e);
		assertEquals("error", 1, 0.000000463439086019 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.000000295582912434 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.000000480993749356 / m.getElement(2, 31), e);
		assertEquals("error", 1, -0.000000132077078408 / m.getElement(0, 32), e);	assertEquals("error", 1, 9.45901809463E-08 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00000124102931008 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, 0.000000806346718571 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.000000784887789028 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.000000498525067782 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, 0.000000498525067782 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.000000786626074753 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.000000808718606261 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, -0.00000136385725716 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.000000498525067782 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.00000138040395346 / m.getElement(2, 34), e);
		assertEquals("error", 1, -0.00000185333463028 / m.getElement(0, 36), e);	assertEquals("error", 1, 8.38297482774E-08 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.000000238667615449 / m.getElement(2, 36), e);
		assertEquals("error", 1, 0.00000098455266842 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.000000114849453418 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.00000101600764794 / m.getElement(2, 37), e);
		assertEquals("error", 1, -0.000000315952814071 / m.getElement(0, 38), e);	assertEquals("error", 1, 9.06524047078E-08 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.00000199154299313 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, 0.000000512153989129 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.000000769319401838 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.000000324076352279 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, 0.000000324076352279 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.000000781488891841 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.000000518976645559 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, -0.00000203616415523 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.000000324076352279 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00000206982488433 / m.getElement(2, 40), e);
		assertEquals("error", 1, -0.00000140131164147 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.000000168476755318 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.000000860387186731 / m.getElement(2, 42), e);
		assertEquals("error", 1, 0.000000999906476953 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.000000336239915659 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.00000181417801997 / m.getElement(2, 43), e);
		assertEquals("error", 1, -0.00000092543200066 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.00000040501398722 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.00000502241794494 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, 0.00000067945804156 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.000000964332855817 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.00000051460059596 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, 0.00000051460059596 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.0000016615647592 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.0000012529487841 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, -0.00000261535559244 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.00000051460059596 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.00000288967133343 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC5");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.000000748932735211 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.000000963654237157 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.00000186532192947 / m.getElement(2, 0), e);
		assertEquals("error", 1, 0.000000392591955218 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.00000143225308827 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00000122341420667 / m.getElement(2, 1), e);
		assertEquals("error", 1, -0.000000462223869794 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.00000098261722759 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00000585352329574 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, -0.00000118471466366 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.000000819204732211 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.000000563584024835 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, 0.000000563584024835 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.00000286955501977 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.00000313098612841 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, 0.00000222764729698 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.000000563584024835 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.00000167402055722 / m.getElement(2, 4), e);
		assertEquals("error", 1, -0.00000122916332729 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.000000162040919779 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.000000372165805154 / m.getElement(2, 6), e);
		assertEquals("error", 1, 0.000000645934089034 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.000000516229859518 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000000942512865336 / m.getElement(2, 7), e);
		assertEquals("error", 1, -0.000000481138273721 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.000000375249007039 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.000002901838129 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, -0.000000917813295549 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.000000929747227721 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.000000616701625636 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, 0.000000616701625636 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00000140710554873 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00000145510322237 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, 0.00000197745260891 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.000000616701625636 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.00000205681959048 / m.getElement(2, 10), e);
		assertEquals("error", 1, -0.000000580055966058 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.000000396420595402 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.000000530102180249 / m.getElement(2, 12), e);
		assertEquals("error", 1, 0.000000116722911452 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.000000981475073606 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000000200984346622 / m.getElement(2, 13), e);
		assertEquals("error", 1, -0.000000211654961415 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.000000310548632124 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.00000189767950068 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, -0.000000929423224789 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.000000882524053443 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.000000596428670094 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, 0.000000596428670094 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00000152603074205 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.00000163639245231 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, 0.00000119691290842 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.000000596428670094 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.00000121090192631 / m.getElement(2, 16), e);
		assertEquals("error", 1, -0.000000229514714783 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.00000104625435295 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.00000126368688102 / m.getElement(2, 18), e);
		assertEquals("error", 1, 1.32412912151E-08 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.00000182163674937 / m.getElement(1, 19), e);	assertEquals("error", 1, 6.67111237408E-10 / m.getElement(2, 19), e);
		assertEquals("error", 1, -0.00000011716646464 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.000000553199836919 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00000286016069777 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, -0.000000920568365033 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.000000480380504074 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.000000313249239134 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, 0.000000313249239134 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.00000236506201444 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.0000025200225549 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, 0.00000110070802217 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.000000313249239134 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.000000610788259929 / m.getElement(2, 22), e);
		assertEquals("error", 1, -0.00000564680315748 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.00000317080259141 / m.getElement(1, 24), e);	assertEquals("error", 1, -0.00000299681595341 / m.getElement(2, 24), e);
		assertEquals("error", 1, 0.000000696278348591 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.0000107431791154 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.000000563478645343 / m.getElement(2, 25), e);
		assertEquals("error", 1, 0.000000682737261955 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.000000686895247143 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.0000102365162117 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, -0.00000702240988701 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.00000562172086305 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.00000260823419919 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, 0.00000260823419919 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.0000093199474679 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.00000950631723128 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, 0.00000688661015983 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.00000260823419919 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00000563526194968 / m.getElement(2, 28), e);
		assertEquals("error", 1, -0.00000407408935045 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000000204993343079 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.000000241744652871 / m.getElement(2, 30), e);
		assertEquals("error", 1, 0.00000094845968526 / m.getElement(0, 31), e);	assertEquals("error", 1, -0.00000200716185707 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.000000699172875539 / m.getElement(2, 31), e);
		assertEquals("error", 1, 0.000000635323864754 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.000000399878680348 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.00000246367427816 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, -0.00000288787328906 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.0000027381694899 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.00000123738088538 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, 0.00000123738088538 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00000227085804975 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.00000228300126563 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, 0.00000321177557816 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00000123738088538 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.0000030513053104 / m.getElement(2, 34), e);
		assertEquals("error", 1, -0.00000159378380004 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.000000354510410747 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.000000229908730835 / m.getElement(2, 36), e);
		assertEquals("error", 1, -0.00000020637731474 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00000268226906239 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.00000021164378271 / m.getElement(2, 37), e);
		assertEquals("error", 1, 0.000000484557961957 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.000000613917233032 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.00000119231828933 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, -0.00000218264698347 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.00000215398590372 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.000000886326960581 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, 0.000000886326960581 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00000194970314076 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00000192324016119 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, 0.00000150815062722 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.000000886326960581 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00000146305062703 / m.getElement(2, 40), e);
		assertEquals("error", 1, -0.000000967689676061 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.00000228887856301 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.00000134971464528 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.000000393198082297 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.00000677562483311 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.000000991087601464 / m.getElement(2, 43), e);
		assertEquals("error", 1, 0.000000341967067901 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.0000011025511279 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.0000024126687408 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, -0.00000272105738281 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.00000190160028091 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.00000075144781085 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, 0.00000075144781085 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.00000403187481954 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00000390738481791 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, 0.00000169107257279 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.00000075144781085 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.00000116643513072 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC6");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.0000028259539811 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000181636088536 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.000000390264074723 / m.getElement(2, 0), e);
		assertEquals("error", 1, -0.00000127126470096 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.000000219072670303 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00000111762944665 / m.getElement(2, 1), e);
		assertEquals("error", 1, 0.000000058849378709 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000000028474088526 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00000212053502354 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, -0.000000816995009635 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00000111740527439 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.000000426335271811 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, -0.000000426335271811 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.000000944807978786 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.000000663833009625 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, 0.00000245270150016 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.000000426335271811 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00000244751935406 / m.getElement(2, 4), e);
		assertEquals("error", 1, 0.00000229440217771 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.000000199352829526 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00000104092501276 / m.getElement(2, 6), e);
		assertEquals("error", 1, -0.00000123354398916 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.000000757422558167 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.0000021405435723 / m.getElement(2, 7), e);
		assertEquals("error", 1, 0.000000817162444819 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.000000379895001867 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.00000617636328728 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, -0.00000118920280093 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00000154666302691 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.000000744822856545 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, -0.000000744822856545 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.0000022930750555 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00000176845063232 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, 0.00000339269361503 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.000000744822856545 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.00000359736946088 / m.getElement(2, 10), e);
		assertEquals("error", 1, 0.00000111756124227 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.00000038117590029 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.000000681919099589 / m.getElement(2, 12), e);
		assertEquals("error", 1, -0.000000258956716401 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.00000127541189974 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000000541761676293 / m.getElement(2, 13), e);
		assertEquals("error", 1, 0.000000285796162952 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.000000311834986404 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.00000293455483804 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, -0.00000140428212778 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00000143520508763 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.000000870945719197 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, -0.000000870945719197 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.0000019910028667 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.00000209729301448 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, 0.0000018508454434 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.000000870945719197 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.00000197995796699 / m.getElement(2, 16), e);
		assertEquals("error", 1, 0.00000174513818615 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.000000199447659544 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000000173915382483 / m.getElement(2, 18), e);
		assertEquals("error", 1, -0.000000520547990329 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.00000052768981846 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00000047491126693 / m.getElement(2, 19), e);
		assertEquals("error", 1, -7.67195396102E-08 / m.getElement(0, 20), e);	assertEquals("error", 1, 2.95726860535E-08 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00000127545836394 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, -0.00000123211710645 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00000117875072621 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.000000631170476372 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, -0.000000631170476372 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.000000967675344866 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.00000100309676085 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, 0.00000161650199428 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.000000631170476372 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.00000162257917693 / m.getElement(2, 22), e);
		assertEquals("error", 1, 0.00000791210484064 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.000000744938427218 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000000776721087926 / m.getElement(2, 24), e);
		assertEquals("error", 1, -0.00000243496641129 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.000000821530816684 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.000000971794855791 / m.getElement(2, 25), e);
		assertEquals("error", 1, -0.00000194064939599 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.000000543177014629 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.00000159306712315 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, -0.00000225981221761 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.00000280042421654 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.000000572163111547 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, -0.000000572163111547 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00000109778354272 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.000000971696775766 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, 0.00000284629948644 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.000000572163111547 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00000329474123184 / m.getElement(2, 28), e);
		assertEquals("error", 1, 0.0000135710843771 / m.getElement(0, 30), e);	assertEquals("error", 1, -7.43930065489E-08 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.000000674389583705 / m.getElement(2, 30), e);
		assertEquals("error", 1, -0.00000349590665141 / m.getElement(0, 31), e);	assertEquals("error", 1, -0.00000591564115233 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.00000319511707451 / m.getElement(2, 31), e);
		assertEquals("error", 1, -0.00000215624292274 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.00000139134682583 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.0000101409117339 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, -0.00000688225366627 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00000822722232164 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.00000240344599988 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, -0.00000240344599988 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00000608902181209 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.0000054165138339 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, 0.0000086097493029 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.00000240344599988 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.00000956688605031 / m.getElement(2, 34), e);
		assertEquals("error", 1, 0.00000352264436403 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.000000396416810601 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.000000464174233536 / m.getElement(2, 36), e);
		assertEquals("error", 1, 0.000000318351964891 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00000473756523568 / m.getElement(1, 37), e);	assertEquals("error", 1, 2.22245109654E-08 / m.getElement(2, 37), e);
		assertEquals("error", 1, -0.00000115629015698 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.00000131059829316 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.0000024109664876 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, -0.00000408998583567 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.00000429276992531 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.00000135514803964 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, -0.00000135514803964 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00000293714148664 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00000317580435311 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, 0.00000245074274214 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.00000135514803964 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00000281812780344 / m.getElement(2, 40), e);
		assertEquals("error", 1, 0.00000389936651795 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.000000734315347168 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.0000003067378284 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.000000520193648481 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.00000143715813705 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.000000218560914137 / m.getElement(2, 43), e);
		assertEquals("error", 1, -0.00000130571405513 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.000000829192499476 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.000000692722089703 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, -0.00000272141758929 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.00000254933851785 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.00000064349747181 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, -0.00000064349747181 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.000000937475846637 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00000115790974265 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, 0.00000146277458917 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00000064349747181 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00000176381811121 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC7");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.00000156014822293 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000054531155158 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.000000114554659286 / m.getElement(2, 0), e);
		assertEquals("error", 1, -0.000000351244454238 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.0000010550510465 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.000000371920643507 / m.getElement(2, 1), e);
		assertEquals("error", 1, -2.37185855941E-08 / m.getElement(0, 2), e);	assertEquals("error", 1, 4.79559192268E-09 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00000171335023142 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, 0.00000143373000144 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00000140329439525 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.000000742688573275 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, 0.000000742688573275 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.00000144433537828 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.00000149305674852 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, 0.0000017017013625 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.000000742688573275 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00000173082026389 / m.getElement(2, 4), e);
		assertEquals("error", 1, 0.000000765029699187 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.000000982270205037 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00000126258222499 / m.getElement(2, 6), e);
		assertEquals("error", 1, -0.000000153466236583 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00000211532411285 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000000272793729575 / m.getElement(2, 7), e);
		assertEquals("error", 1, 0.000000244987344779 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.000000457027107614 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.00000354512114853 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, 0.00000137167325897 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00000111456486062 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.000000655453832934 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, 0.000000655453832934 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00000270241729285 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.00000281097057162 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, 0.00000171262879743 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.000000655453832934 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.00000151301844198 / m.getElement(2, 10), e);
		assertEquals("error", 1, 0.00000189192436838 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00000053451781629 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.00000139811568279 / m.getElement(2, 12), e);
		assertEquals("error", 1, -0.00000106174826463 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.00000116627114517 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.00000192741314828 / m.getElement(2, 13), e);
		assertEquals("error", 1, 0.000000802039269111 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.000000522444998994 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.0000064025334728 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, 0.00000117414833576 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00000135457057167 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00000064327055971 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, 0.00000064327055971 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00000262776038998 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.00000223111115104 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, 0.00000315705785547 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.00000064327055971 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.00000321835810541 / m.getElement(2, 16), e);
		assertEquals("error", 1, 0.00000261322998372 / m.getElement(0, 18), e);	assertEquals("error", 1, 8.83818452407E-08 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.000000201822322102 / m.getElement(2, 18), e);
		assertEquals("error", 1, -0.00000118202302987 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.000000402550866804 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00000114908187941 / m.getElement(2, 19), e);
		assertEquals("error", 1, 0.000000186344225062 / m.getElement(0, 20), e);	assertEquals("error", 1, 8.00739044801E-08 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00000251875033285 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, 0.000000933695561861 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00000121258704873 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.000000502092788726 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, 0.000000502092788726 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.00000117734073928 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.000000925387621101 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, 0.00000252824494079 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.000000502092788726 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.00000258095430366 / m.getElement(2, 22), e);
		assertEquals("error", 1, 0.00000379399961224 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.000000279302334395 / m.getElement(1, 24), e);	assertEquals("error", 1, 7.77492207721E-08 / m.getElement(2, 24), e);
		assertEquals("error", 1, -0.00000015025131061 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00000294417869193 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.000000043322242329 / m.getElement(2, 25), e);
		assertEquals("error", 1, -0.00000137628888484 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.00000120003516631 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.00000100053096452 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, 0.0000032747957154 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.00000320647782601 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.000000771042976041 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, 0.000000771042976041 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00000148882137911 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00000179545821469 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, 0.00000160989284222 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000000771042976041 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00000198044025178 / m.getElement(2, 28), e);
		assertEquals("error", 1, 0.00000277006439127 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.00000203805032252 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00000123513661088 / m.getElement(2, 30), e);
		assertEquals("error", 1, 0.000000282050524096 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.00000791620166784 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.000000579058019707 / m.getElement(2, 31), e);
		assertEquals("error", 1, -0.000000886448703953 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.00000172835712606 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.00000308360521951 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, 0.00000410527249228 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00000348808579785 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.00000104094103453 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, 0.00000104094103453 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00000417274940088 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.00000441496568874 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, 0.00000235855477029 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00000104094103453 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.0000023195865698 / m.getElement(2, 34), e);
		assertEquals("error", 1, 0.0000129737474138 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.0000018278140716 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00000174681230712 / m.getElement(2, 36), e);
		assertEquals("error", 1, -0.0000033498582551 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.00000997575007545 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.00000252989685112 / m.getElement(2, 37), e);
		assertEquals("error", 1, -0.00000198396236736 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.0000018313240581 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.0000113492894888 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, 0.00000752324871083 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.00000796022944585 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.00000224521747025 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, 0.00000224521747025 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00000794029559899 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00000751973872433 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, 0.000008723380143 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.00000224521747025 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00000932612533359 / m.getElement(2, 40), e);
		assertEquals("error", 1, 0.00000843452450107 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.000000612603716465 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.000000687670823345 / m.getElement(2, 42), e);
		assertEquals("error", 1, -0.00000240732010184 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.00000168554604543 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.00000100472869687 / m.getElement(2, 43), e);
		assertEquals("error", 1, -0.00000206471211591 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.000000763385320026 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.00000205378913421 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, 0.00000288465695884 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.00000345872239602 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.000000738385323282 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, 0.000000738385323282 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.00000156631464002 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00000150866792235 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, 0.00000325871416024 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.000000738385323282 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00000380133038196 / m.getElement(2, 46), e);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC8");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.000000400209373714 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.000000748099656053 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.000000942495208988 / m.getElement(2, 0), e);
		assertEquals("error", 1, -4.66922580553E-08 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00000156097731123 / m.getElement(1, 1), e);	assertEquals("error", 1, -6.59388547589E-08 / m.getElement(2, 1), e);
		assertEquals("error", 1, -0.000000164281196348 / m.getElement(0, 2), e);	assertEquals("error", 1, 0.000000383404850321 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00000242938828342 / m.getElement(2, 2), e);
		assertEquals("error", 0.5, 0.00000102286758247 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00000095148252321 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.000000595556235051 / m.getElement(2, 3), e);
		assertEquals("error", 0.5, -0.000000595556235051 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.0000020376306273 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.00000215437208885 / m.getElement(2, 5), e);
		assertEquals("error", 0.5, 0.00000116107427307 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.000000595556235051 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.0000010690714615 / m.getElement(2, 4), e);
		assertEquals("error", 1, -0.000000801282084028 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.000000111035842546 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.000000203505018025 / m.getElement(2, 6), e);
		assertEquals("error", 1, 0.000000175787414756 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.000000701629379166 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000000266851908683 / m.getElement(2, 7), e);
		assertEquals("error", 1, -0.000000138502170754 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.000000141345736284 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.00000143053679561 / m.getElement(2, 8), e);
		assertEquals("error", 0.5, 0.000000972521316361 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.000000955227515087 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.000000616171032411 / m.getElement(2, 9), e);
		assertEquals("error", 0.5, -0.000000616171032411 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00000115459083841 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.00000122490289519 / m.getElement(2, 11), e);
		assertEquals("error", 0.5, 0.00000121793772907 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.000000616171032411 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.0000012695171006 / m.getElement(2, 10), e);
		assertEquals("error", 1, -0.00000121795731999 / m.getElement(0, 12), e);	assertEquals("error", 1, -3.91977529182E-08 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.000000250119260049 / m.getElement(2, 12), e);
		assertEquals("error", 1, 0.000000643717825946 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.000000363973654375 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000000947842317804 / m.getElement(2, 13), e);
		assertEquals("error", 1, -0.000000457744120525 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.000000280658590157 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.00000262898551039 / m.getElement(2, 14), e);
		assertEquals("error", 0.5, 0.000000857082719961 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.000000884022623071 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.000000577690200381 / m.getElement(2, 15), e);
		assertEquals("error", 0.5, -0.000000577690200381 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.0000011706342882 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.00000117693906304 / m.getElement(2, 17), e);
		assertEquals("error", 0.5, 0.00000186835734596 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.000000577690200381 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.00000198548456954 / m.getElement(2, 16), e);
		assertEquals("error", 1, -0.000000800019381957 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.000000685095216541 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.00000155752946332 / m.getElement(2, 18), e);
		assertEquals("error", 1, 0.000000379089499917 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00000111060874869 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00000124848886969 / m.getElement(2, 19), e);
		assertEquals("error", 1, -0.000000532255733809 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.000000801891687926 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00000528941964445 / m.getElement(2, 20), e);
		assertEquals("error", 0.5, 0.00000113194584455 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.00000103199900982 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.000000704031990144 / m.getElement(2, 21), e);
		assertEquals("error", 0.5, -0.000000704031990144 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.00000242791895412 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.00000261893274902 / m.getElement(2, 23), e);
		assertEquals("error", 0.5, 0.00000211887836049 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.000000704031990144 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.00000194334424355 / m.getElement(2, 22), e);
		assertEquals("error", 1, -0.00000143630508409 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.00000125678638549 / m.getElement(1, 24), e);	assertEquals("error", 1, -0.000000836207992246 / m.getElement(2, 24), e);
		assertEquals("error", 1, -0.000000693055996302 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00000503864241985 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.00000055603900881 / m.getElement(2, 25), e);
		assertEquals("error", 1, 0.000000580735004365 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.000000992219261451 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.00000202986792355 / m.getElement(2, 26), e);
		assertEquals("error", 0.5, 0.00000287297001363 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.00000298562989317 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.00000110653752734 / m.getElement(2, 27), e);
		assertEquals("error", 0.5, -0.00000110653752734 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00000314627959662 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00000313753713767 / m.getElement(2, 29), e);
		assertEquals("error", 0.5, 0.00000175403259557 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.00000110653752734 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.0000017118388925 / m.getElement(2, 28), e);
		assertEquals("error", 1, -0.00000190108221629 / m.getElement(0, 30), e);	assertEquals("error", 1, 0.000000170964707731 / m.getElement(1, 30), e);	assertEquals("error", 1, 8.40540363443E-08 / m.getElement(2, 30), e);
		assertEquals("error", 1, -8.92395019141E-09 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.00000162436307261 / m.getElement(1, 31), e);	assertEquals("error", 1, -3.76348248416E-08 / m.getElement(2, 31), e);
		assertEquals("error", 1, 0.000000572341426086 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.000000535895600023 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.000000855309076428 / m.getElement(2, 32), e);
		assertEquals("error", 0.5, 0.00000203541822957 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.00000198919234039 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.000000785368236614 / m.getElement(2, 33), e);
		assertEquals("error", 0.5, -0.000000785368236614 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00000129727666023 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.00000132855792182 / m.getElement(2, 35), e);
		assertEquals("error", 0.5, 0.00000141896552142 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.000000785368236614 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.00000140792696411 / m.getElement(2, 34), e);
		assertEquals("error", 1, -0.00000417633677916 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.000000499446368445 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.000000429529121325 / m.getElement(2, 36), e);
		assertEquals("error", 1, 0.00000110994028843 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.00000128918148346 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.000000888459766958 / m.getElement(2, 37), e);
		assertEquals("error", 1, 0.000000622489866209 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.000000338238146821 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.00000226621512788 / m.getElement(2, 38), e);
		assertEquals("error", 0.5, 0.00000264659191224 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.00000250799991063 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.00000111842873587 / m.getElement(2, 39), e);
		assertEquals("error", 0.5, -0.00000111842873587 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00000178703000579 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00000180890739698 / m.getElement(2, 41), e);
		assertEquals("error", 0.5, 0.00000310501889407 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.00000111842873587 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00000299545033285 / m.getElement(2, 40), e);
		assertEquals("error", 1, -0.00000633875650181 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00000162839356797 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.00000215986154903 / m.getElement(2, 42), e);
		assertEquals("error", 1, 0.000000592978269168 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.00000795986493477 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.00000136156771824 / m.getElement(2, 43), e);
		assertEquals("error", 1, 0.000000767440811327 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.000000534680081013 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.00000968425549299 / m.getElement(2, 44), e);
		assertEquals("error", 0.5, 0.00000695313078647 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.00000677691340356 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.00000305833484304 / m.getElement(2, 45), e);
		assertEquals("error", 0.5, -0.00000305833484304 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.00000776183189042 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00000804684427343 / m.getElement(2, 47), e);
		assertEquals("error", 0.5, 0.00000696353805963 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00000305833484304 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.0000066024508614 / m.getElement(2, 46), e);

	}

	/**  */
	public void testStronglySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemElement e;

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N10");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.00389533824548 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0118013293462 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0125228861356 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00272266388059 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0143073238133 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0142779044516 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00146863207704 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00400933641646 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.00350964009806 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00105355096666 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.00531457466357 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00644365293568 / m.getElement(0, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0201884642778 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.00329923335545 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.022131545288 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.010850046985 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00540630853897 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0242904308068 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.00400058214466 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00182987518191 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.0174940716479 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00474215402955 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.00240573483046 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.0109310154919 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N8");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, 0.000898065261062 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.0175210385957 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 0.00183241698917 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, 0.00243368858401 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.00973672088577 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.00210897036197 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, 0.0123391875318 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.0177401786197 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 0.00206364362103 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.00749430840542 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.0248374800634 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.0038474746185 / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0036232480686 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.000881894566337 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00159476942535 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00346993482872 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.00296630269886 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00791633883715 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00420921491803 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00225498514638 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.00454603716971 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.00469213238755 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.00239643816346 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00778815448724 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.023442475797 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.0111134879153 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.0367905618202 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.0120601459033 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.006424827474 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, 0.0115981968107 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.00820417924951 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00550096525076 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, 0.0091215279905 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.0117336282499 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.00547222460681 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, 0.0251109502201 / m.getElement(0, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N5");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, 0.00184783620265 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.0017407559039 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.00103165807488 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00166812869406 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00277489786666 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0188331065398 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, 0.00458741795286 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.00132171323351 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.0165245256547 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00199275369456 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.00247983288003 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00142320678826 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.00945885828683 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.00568526019179 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -0.0124309337602 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00623720277695 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, -0.011398325175 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -0.00017018065869 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.000293506505718 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.00887073136456 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, 0.0124481468731 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00301335826513 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, -0.00429134966671 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 0.000959382892784 / m.getElement(1, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N7");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.00239008519517 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.0179031861066 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 0.000804905465795 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000767772529464 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.01837153822 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.000897746967852 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.0176949022157 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.0120148043615 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 0.000601522202467 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.0118967762875 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.0195679994023 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.000845447487023 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 0.00319994254404 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.0307643876985 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.00219230996682 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -0.0073446372125 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, 0.0483993677263 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, -0.00300454440572 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, 0.0051826613456 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, 0.0598279886861 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, -0.00411749644688 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, 0.0125370573509 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, 0.0389687793677 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, -0.00251797883209 / m.getElement(2, 23), 1e-5);

	}

	/**  */
	public void testStronglySingularIntegrationIn3D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		IMatrix m;
		BemNode cp;
		BemElement c;

		double e = 1e-2;
		// Values bellow were evaluated using 8 Gauss points for integration.
		// If 8 are used, tolerance 'e' can be made equal to 1E-5.

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.0267723083182 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.0112612727967 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.00881177865853 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.0208693383588 / m.getElement(3, 0), e);	assertEquals("error", 1, -0.00418412407199 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.0108435502426 / m.getElement(4, 0), e);
		assertEquals("error", 1, 0.0118825046349 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.0226287174877 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.00720382798391 / m.getElement(2, 1), e);	assertEquals("error", 1, -0.00744101105727 / m.getElement(3, 1), e);	assertEquals("error", 1, -0.00444334864601 / m.getElement(5, 1), e);	assertEquals("error", 1, 0.00198013002938 / m.getElement(4, 1), e);
		assertEquals("error", 1, 0.0121455297877 / m.getElement(0, 2), e);	assertEquals("error", 1, 0.00991634727484 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.0118202353306 / m.getElement(2, 2), e);	assertEquals("error", 1, 0.0011868159231 / m.getElement(3, 2), e);	assertEquals("error", 1, -0.0174177110449 / m.getElement(5, 2), e);	assertEquals("error", 1, -0.0185956686851 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, -0.0338992711153 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.0204709438137 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.0118431168333 / m.getElement(2, 3), e);	assertEquals("error", 0.5, 0.00947420305983 / m.getElement(3, 3), e);	assertEquals("error", 0.5, -0.0183449798904 / m.getElement(5, 3), e);	assertEquals("error", 0.5, -0.0234626669553 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.0166960260757 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.0169552506497 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.0299296130486 / m.getElement(2, 5), e);	assertEquals("error", 0.5, -0.0183449798904 / m.getElement(3, 5), e);	assertEquals("error", 0.5, 0.00993222457722 / m.getElement(5, 5), e);	assertEquals("error", 0.5, -0.0188899172016 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, -0.0240346811839 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.0112110009119 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.0317867996264 / m.getElement(2, 4), e);	assertEquals("error", 0.5, -0.0234626669553 / m.getElement(3, 4), e);	assertEquals("error", 0.5, -0.0188899172016 / m.getElement(5, 4), e);	assertEquals("error", 0.5, 0.0112042029312 / m.getElement(4, 4), e);
		assertEquals("error", 1, -0.0649505276789 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.00418705426083 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00337946924745 / m.getElement(2, 6), e);	assertEquals("error", 1, -0.0297508091507 / m.getElement(3, 6), e);	assertEquals("error", 1, -0.00415265217767 / m.getElement(5, 6), e);	assertEquals("error", 1, -0.0205204385635 / m.getElement(4, 6), e);
		assertEquals("error", 1, 0.0154301181971 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.0129211739564 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.00118107921777 / m.getElement(2, 7), e);	assertEquals("error", 1, -0.00644919741057 / m.getElement(3, 7), e);	assertEquals("error", 1, 0.00123871257905 / m.getElement(5, 7), e);	assertEquals("error", 1, 0.00908605120623 / m.getElement(4, 7), e);
		assertEquals("error", 1, 0.0198146294774 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.00239584704916 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.0231363617248 / m.getElement(2, 8), e);	assertEquals("error", 1, 0.0114300563751 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.00331302808957 / m.getElement(5, 8), e);	assertEquals("error", 1, -0.00535991731133 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, -0.041650098946 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.0183484872059 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.000469233420252 / m.getElement(2, 9), e);	assertEquals("error", 0.5, -0.00366637466168 / m.getElement(3, 9), e);	assertEquals("error", 0.5, -0.00334502724944 / m.getElement(5, 9), e);	assertEquals("error", 0.5, -0.00876182924099 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, -0.00714403861612 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00175267385939 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00630441452802 / m.getElement(2, 11), e);	assertEquals("error", 0.5, -0.00334502724944 / m.getElement(3, 11), e);	assertEquals("error", 0.5, 0.0154602739179 / m.getElement(5, 11), e);	assertEquals("error", 0.5, -0.00690456361568 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, -0.0285882908062 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.00101819896348 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.0134277695541 / m.getElement(2, 10), e);	assertEquals("error", 0.5, -0.00876182924099 / m.getElement(3, 10), e);	assertEquals("error", 0.5, -0.00690456361568 / m.getElement(5, 10), e);	assertEquals("error", 0.5, 0.00265259674259 / m.getElement(4, 10), e);
		assertEquals("error", 1, -0.00625066859492 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00814855290415 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.000900891875031 / m.getElement(2, 12), e);	assertEquals("error", 1, -0.0145159131223 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.00193160757968 / m.getElement(5, 12), e);	assertEquals("error", 1, -0.00375111826833 / m.getElement(4, 12), e);
		assertEquals("error", 1, -0.00745528207147 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.00334039217451 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000981491427364 / m.getElement(2, 13), e);	assertEquals("error", 1, -0.0122015692101 / m.getElement(3, 13), e);	assertEquals("error", 1, -0.000477152749494 / m.getElement(5, 13), e);	assertEquals("error", 1, -0.000105725309735 / m.getElement(4, 13), e);
		assertEquals("error", 1, 0.00743843434447 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.00666456395946 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.0129742807435 / m.getElement(2, 14), e);	assertEquals("error", 1, 0.00957725787542 / m.getElement(3, 14), e);	assertEquals("error", 1, -0.00120192815502 / m.getElement(5, 14), e);	assertEquals("error", 1, -0.000753843248896 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, -0.0227499425183 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.0204355986062 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00134322847939 / m.getElement(2, 15), e);	assertEquals("error", 0.5, -0.0133478662084 / m.getElement(3, 15), e);	assertEquals("error", 0.5, -0.00351853761793 / m.getElement(5, 15), e);	assertEquals("error", 0.5, -0.00460422503611 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, -0.00366615400835 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.00221169917817 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.0029364745837 / m.getElement(2, 17), e);	assertEquals("error", 0.5, -0.00351853761793 / m.getElement(3, 17), e);	assertEquals("error", 0.5, 0.00597529442701 / m.getElement(5, 17), e);	assertEquals("error", 0.5, -0.00310986905111 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, -0.00596605605776 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.00232066309916 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.00296878103832 / m.getElement(2, 16), e);	assertEquals("error", 0.5, -0.00460422503611 / m.getElement(3, 16), e);	assertEquals("error", 0.5, -0.00310986905111 / m.getElement(5, 16), e);	assertEquals("error", 0.5, 0.00568096179432 / m.getElement(4, 16), e);
		assertEquals("error", 1, 0.0223123933687 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.0223503665029 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.00362886872091 / m.getElement(2, 18), e);	assertEquals("error", 1, -0.0116272300379 / m.getElement(3, 18), e);	assertEquals("error", 1, 0.005429460435 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.00233613985866 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.00705757704388 / m.getElement(0, 19), e);	assertEquals("error", 1, -0.0973104346694 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00403846332281 / m.getElement(2, 19), e);	assertEquals("error", 1, -0.0441048733363 / m.getElement(3, 19), e);	assertEquals("error", 1, -0.0115918759589 / m.getElement(5, 19), e);	assertEquals("error", 1, -0.0029623467301 / m.getElement(4, 19), e);
		assertEquals("error", 1, 0.00155424752003 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.0305525964649 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.0352657399004 / m.getElement(2, 20), e);	assertEquals("error", 1, 0.0148735266914 / m.getElement(3, 20), e);	assertEquals("error", 1, -0.0145213415685 / m.getElement(5, 20), e);	assertEquals("error", 1, -0.00969407962633 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, -0.0312553698168 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.0637330131152 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.0047546130875 / m.getElement(2, 21), e);	assertEquals("error", 0.5, -0.00615280919881 / m.getElement(3, 21), e);	assertEquals("error", 0.5, -0.0140597854481 / m.getElement(5, 21), e);	assertEquals("error", 0.5, -0.00988057545202 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.00450685424664 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.0215281906406 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.0244576562501 / m.getElement(2, 23), e);	assertEquals("error", 0.5, -0.0140597854481 / m.getElement(3, 23), e);	assertEquals("error", 0.5, 0.00485253464862 / m.getElement(5, 23), e);	assertEquals("error", 0.5, -0.0153698315394 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, -0.00953845107963 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.0101646579511 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.0168963908473 / m.getElement(2, 22), e);	assertEquals("error", 0.5, -0.00988057545202 / m.getElement(3, 22), e);	assertEquals("error", 0.5, -0.0153698315394 / m.getElement(5, 22), e);	assertEquals("error", 0.5, 0.0211664252503 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.0117000233934 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.00177047705276 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.0013041147438 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.00472009431663 / m.getElement(3, 24), e);	assertEquals("error", 1, 0.00383646723081 / m.getElement(5, 24), e);	assertEquals("error", 1, -0.00618383342204 / m.getElement(4, 24), e);
		assertEquals("error", 1, 0.0031423123756 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00708165532615 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.0115218106594 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.00541981367054 / m.getElement(3, 25), e);	assertEquals("error", 1, -0.00502995987513 / m.getElement(5, 25), e);	assertEquals("error", 1, 0.0102797629642 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.00879008376347 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.0000557768292476 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.0277860866168 / m.getElement(2, 26), e);	assertEquals("error", 1, -0.0055416303134 / m.getElement(3, 26), e);	assertEquals("error", 1, -0.0191583605738 / m.getElement(5, 26), e);	assertEquals("error", 1, -0.0313419652534 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, -0.0122533823238 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.0129531016777 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.0130749183205 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.00993647532102 / m.getElement(3, 27), e);	assertEquals("error", 0.5, -0.00988764582206 / m.getElement(5, 27), e);	assertEquals("error", 0.5, -0.0112278947101 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, -0.0059404034328 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.0148068305387 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.0289352312374 / m.getElement(2, 29), e);	assertEquals("error", 0.5, -0.00988764582206 / m.getElement(3, 29), e);	assertEquals("error", 0.5, 0.00276266774154 / m.getElement(5, 29), e);	assertEquals("error", 0.5, -0.0171490434673 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, -0.0192726152833 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.00280901889708 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.0444307471147 / m.getElement(2, 28), e);	assertEquals("error", 0.5, -0.0112278947101 / m.getElement(3, 28), e);	assertEquals("error", 0.5, -0.0171490434673 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.00819693911392 / m.getElement(4, 28), e);
		assertEquals("error", 1, -0.00661707590862 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000643588941342 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00598027762485 / m.getElement(2, 30), e);	assertEquals("error", 1, -0.00524279258248 / m.getElement(3, 30), e);	assertEquals("error", 1, -0.00267205453054 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.00974139540971 / m.getElement(4, 30), e);
		assertEquals("error", 1, 0.00487888151902 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.0071212910687 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.0028220511544 / m.getElement(2, 31), e);	assertEquals("error", 1, 0.000882398686649 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.00107336626989 / m.getElement(5, 31), e);	assertEquals("error", 1, 0.00563414712091 / m.getElement(4, 31), e);
		assertEquals("error", 1, -0.00368580614225 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.000405947823357 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.0025104726983 / m.getElement(2, 32), e);	assertEquals("error", 1, -0.000958734284291 / m.getElement(3, 32), e);	assertEquals("error", 1, -0.00237656771889 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.00616686966354 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, -0.00779806004156 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.00167286877243 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.00351400174337 / m.getElement(2, 33), e);	assertEquals("error", 0.5, 0.00244152317491 / m.getElement(3, 33), e);	assertEquals("error", 0.5, -0.00197071469676 / m.getElement(5, 33), e);	assertEquals("error", 0.5, -0.00561452341736 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, -0.00458173632463 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.000836315524207 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.00428624951298 / m.getElement(2, 35), e);	assertEquals("error", 0.5, -0.00197071469676 / m.getElement(3, 35), e);	assertEquals("error", 0.5, 0.00392005193145 / m.getElement(5, 35), e);	assertEquals("error", 0.5, -0.00489593210389 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, -0.0146770010927 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.000698541437917 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.0111024753465 / m.getElement(2, 34), e);	assertEquals("error", 0.5, -0.00561452341736 / m.getElement(3, 34), e);	assertEquals("error", 0.5, -0.00489593210389 / m.getElement(5, 34), e);	assertEquals("error", 0.5, -0.00786891903555 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.00214619896545 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.00279840066185 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00251525712885 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.00397712214294 / m.getElement(3, 36), e);	assertEquals("error", 1, -0.00214000384899 / m.getElement(5, 36), e);	assertEquals("error", 1, -0.00323694642981 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.00201940511844 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.00401196013538 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.0012014446522 / m.getElement(2, 37), e);	assertEquals("error", 1, -0.00209963182652 / m.getElement(3, 37), e);	assertEquals("error", 1, -0.00099073433039 / m.getElement(5, 37), e);	assertEquals("error", 1, -0.000537975648235 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00142430710073 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.000889490167493 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.00469014572872 / m.getElement(2, 38), e);	assertEquals("error", 1, -0.000483593473929 / m.getElement(3, 38), e);	assertEquals("error", 1, -0.00196656717295 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.00217894859835 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, -0.00712866160104 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.00525117128462 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.00363513293203 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.00289562486398 / m.getElement(3, 39), e);	assertEquals("error", 0.5, -0.00494500737438 / m.getElement(5, 39), e);	assertEquals("error", 0.5, -0.00591300928135 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, -0.00458870936138 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00343943984278 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00441527268535 / m.getElement(2, 41), e);	assertEquals("error", 0.5, -0.00494500737438 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.000396710782989 / m.getElement(5, 41), e);	assertEquals("error", 0.5, -0.00533953692468 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, -0.00609713920572 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.00339816842415 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00503914137426 / m.getElement(2, 40), e);	assertEquals("error", 0.5, -0.00591300928135 / m.getElement(3, 40), e);	assertEquals("error", 0.5, -0.00533953692468 / m.getElement(5, 40), e);	assertEquals("error", 0.5, -0.00213181676781 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.0112651637427 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.00444665881328 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.00259572421331 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.000512507731275 / m.getElement(3, 42), e);	assertEquals("error", 1, 0.0052076207636 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.00125081146284 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.00164171284814 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.00631060370295 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.00467900491825 / m.getElement(2, 43), e);	assertEquals("error", 1, -0.0064903063868 / m.getElement(3, 43), e);	assertEquals("error", 1, -0.00861829947626 / m.getElement(5, 43), e);	assertEquals("error", 1, -0.00230584183584 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.00212397390473 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.00331033137488 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.000241920020353 / m.getElement(2, 44), e);	assertEquals("error", 1, -0.00287096016142 / m.getElement(3, 44), e);	assertEquals("error", 1, -0.0102832873947 / m.getElement(5, 44), e);	assertEquals("error", 1, -0.00732416776029 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, -0.00373836660235 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.0107411807204 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.00712183449505 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.00256507334521 / m.getElement(3, 45), e);	assertEquals("error", 0.5, -0.0085080914345 / m.getElement(5, 45), e);	assertEquals("error", 0.5, -0.00492859924723 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.00137085315071 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.0151967733906 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.016861761309 / m.getElement(2, 47), e);	assertEquals("error", 0.5, -0.0085080914345 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.00774440664148 / m.getElement(5, 47), e);	assertEquals("error", 0.5, -0.00942077673671 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, -0.00277448960119 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00633114289987 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.0113494688243 / m.getElement(2, 46), e);	assertEquals("error", 0.5, -0.00492859924723 / m.getElement(3, 46), e);	assertEquals("error", 0.5, -0.00942077673671 / m.getElement(5, 46), e);	assertEquals("error", 0.5, 0.00282301328656 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.0162471788484 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.00850878619596 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.00588823139186 / m.getElement(2, 0), e);	assertEquals("error", 1, 0.0208273053361 / m.getElement(3, 0), e);	assertEquals("error", 1, -0.00942379093581 / m.getElement(5, 0), e);	assertEquals("error", 1, 0.0177251962427 / m.getElement(4, 0), e);
		assertEquals("error", 1, 0.000733255501638 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.0156658171735 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.000078608239897 / m.getElement(2, 1), e);	assertEquals("error", 1, -0.00170418171685 / m.getElement(3, 1), e);	assertEquals("error", 1, 0.00221733013795 / m.getElement(5, 1), e);	assertEquals("error", 1, -0.00338936311126 / m.getElement(4, 1), e);
		assertEquals("error", 1, 0.00296087902348 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.000471539522163 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.0118343924996 / m.getElement(2, 2), e);	assertEquals("error", 1, -0.00318590437139 / m.getElement(3, 2), e);	assertEquals("error", 1, -0.0011362872978 / m.getElement(5, 2), e);	assertEquals("error", 1, 0.000558969584085 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, 0.028483420465 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00595193341203 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.00447021075749 / m.getElement(2, 3), e);	assertEquals("error", 0.5, -0.00682154178108 / m.getElement(3, 3), e);	assertEquals("error", 0.5, 0.0076357114478 / m.getElement(5, 3), e);	assertEquals("error", 0.5, -0.0155990603596 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.0134315816877 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00179046061389 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.00514407804964 / m.getElement(2, 5), e);	assertEquals("error", 0.5, 0.0076357114478 / m.getElement(3, 5), e);	assertEquals("error", 0.5, 0.0060014482806 / m.getElement(5, 5), e);	assertEquals("error", 0.5, 0.00861076281699 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, 0.0248805426453 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.00376598329131 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00771431598665 / m.getElement(2, 4), e);	assertEquals("error", 0.5, -0.0155990603596 / m.getElement(3, 4), e);	assertEquals("error", 0.5, 0.00861076281699 / m.getElement(5, 4), e);	assertEquals("error", 0.5, -0.0048064219119 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00759762334434 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.0233414388259 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00700478334355 / m.getElement(2, 6), e);	assertEquals("error", 1, 0.0355310750694 / m.getElement(3, 6), e);	assertEquals("error", 1, -0.00785797634632 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.025190631397 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.0151219540193 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.0249416087637 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.0092001488148 / m.getElement(2, 7), e);	assertEquals("error", 1, 0.0267263325172 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.00471736527469 / m.getElement(5, 7), e);	assertEquals("error", 1, -0.00727858068034 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00179437245818 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.00619107489365 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.00066790716954 / m.getElement(2, 8), e);	assertEquals("error", 1, -0.00718430835164 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.0261865915454 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.0315002884406 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, 0.061987759996 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.0531830174439 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.019272376575 / m.getElement(2, 9), e);	assertEquals("error", 0.5, -0.0199954255734 / m.getElement(3, 9), e);	assertEquals("error", 0.5, 0.0292962389899 / m.getElement(5, 9), e);	assertEquals("error", 0.5, -0.0365494072685 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, -0.0264789050243 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.0233382939527 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.0448075202233 / m.getElement(2, 11), e);	assertEquals("error", 0.5, 0.0292962389899 / m.getElement(3, 11), e);	assertEquals("error", 0.5, 0.0123549634208 / m.getElement(5, 11), e);	assertEquals("error", 0.5, 0.0335805837292 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, 0.0489279315803 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.016458719503 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.0552375886239 / m.getElement(2, 10), e);	assertEquals("error", 0.5, -0.0365494072685 / m.getElement(3, 10), e);	assertEquals("error", 0.5, 0.0335805837292 / m.getElement(5, 10), e);	assertEquals("error", 0.5, -0.00829520031659 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.0172003026798 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00806562823406 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.00153198177645 / m.getElement(2, 12), e);	assertEquals("error", 1, 0.00326169164314 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.00135233260853 / m.getElement(5, 12), e);	assertEquals("error", 1, 0.00120320297028 / m.getElement(4, 12), e);
		assertEquals("error", 1, -0.0157440779951 / m.getElement(0, 13), e);	assertEquals("error", 1, -0.0123003044355 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.00337198593066 / m.getElement(2, 13), e);	assertEquals("error", 1, 0.0274508244204 / m.getElement(3, 13), e);	assertEquals("error", 1, -0.011854437676 / m.getElement(5, 13), e);	assertEquals("error", 1, 0.00911492300937 / m.getElement(4, 13), e);
		assertEquals("error", 1, 0.00165813134849 / m.getElement(0, 14), e);	assertEquals("error", 1, 0.00749657695533 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.0146589673882 / m.getElement(2, 14), e);	assertEquals("error", 1, -0.00795011440238 / m.getElement(3, 14), e);	assertEquals("error", 1, -0.000937794381613 / m.getElement(5, 14), e);	assertEquals("error", 1, 0.0000819540051254 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, 0.0141965708725 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.0383857036497 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00298476482698 / m.getElement(2, 15), e);	assertEquals("error", 0.5, -0.0167823529551 / m.getElement(3, 15), e);	assertEquals("error", 0.5, 0.0168130214295 / m.getElement(5, 15), e);	assertEquals("error", 0.5, -0.0118220839055 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, -0.00814727053637 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.0186493756038 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.00773273230945 / m.getElement(2, 17), e);	assertEquals("error", 0.5, 0.0168130214295 / m.getElement(3, 17), e);	assertEquals("error", 0.5, 0.000505117495728 / m.getElement(5, 17), e);	assertEquals("error", 0.5, 0.00889852604286 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, 0.00619931982571 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.0141110398648 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.00507807086056 / m.getElement(2, 16), e);	assertEquals("error", 0.5, -0.0118220839055 / m.getElement(3, 16), e);	assertEquals("error", 0.5, 0.00889852604286 / m.getElement(5, 16), e);	assertEquals("error", 0.5, 0.00649775264315 / m.getElement(4, 16), e);
		assertEquals("error", 1, -0.00083777527592 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.00650783834531 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.000983576629476 / m.getElement(2, 18), e);	assertEquals("error", 1, 0.00803370270083 / m.getElement(3, 18), e);	assertEquals("error", 1, -0.00317360851873 / m.getElement(5, 18), e);	assertEquals("error", 1, 0.00370682327394 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.00514873893588 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00450724284852 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.000781250225633 / m.getElement(2, 19), e);	assertEquals("error", 1, 0.00357364953375 / m.getElement(3, 19), e);	assertEquals("error", 1, -0.000909958600072 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.00145528802916 / m.getElement(4, 19), e);
		assertEquals("error", 1, 0.0025745567597 / m.getElement(0, 20), e);	assertEquals("error", 1, 0.00141778375412 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00575959604987 / m.getElement(2, 20), e);	assertEquals("error", 1, -0.00357822202362 / m.getElement(3, 20), e);	assertEquals("error", 1, 0.000757287162844 / m.getElement(5, 20), e);	assertEquals("error", 1, -0.00109892470823 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, 0.0118908338806 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00743078071353 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.000278909156157 / m.getElement(2, 21), e);	assertEquals("error", 0.5, -0.00782567323798 / m.getElement(3, 21), e);	assertEquals("error", 0.5, 0.00446284281261 / m.getElement(5, 21), e);	assertEquals("error", 0.5, -0.00563570789789 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.0047715273211 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00250787740244 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.000840631639527 / m.getElement(2, 23), e);	assertEquals("error", 0.5, 0.00446284281261 / m.getElement(3, 23), e);	assertEquals("error", 0.5, 0.00202424549029 / m.getElement(5, 23), e);	assertEquals("error", 0.5, 0.00236490867175 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, 0.00565874624598 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.0034072110012 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.000852998263811 / m.getElement(2, 22), e);	assertEquals("error", 0.5, -0.00563570789789 / m.getElement(3, 22), e);	assertEquals("error", 0.5, 0.00236490867175 / m.getElement(5, 22), e);	assertEquals("error", 0.5, 0.00108689593645 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.00200653554266 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.00153707786601 / m.getElement(1, 24), e);	assertEquals("error", 1, -0.00400309033326 / m.getElement(2, 24), e);	assertEquals("error", 1, 0.00294054368375 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.00249550496617 / m.getElement(5, 24), e);	assertEquals("error", 1, 0.00408185475975 / m.getElement(4, 24), e);
		assertEquals("error", 1, 0.000920242468636 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00592462766396 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.00210869646237 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.00168846173218 / m.getElement(3, 25), e);	assertEquals("error", 1, 0.00204543831397 / m.getElement(5, 25), e);	assertEquals("error", 1, -0.0028940207992 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.00437429018388 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.000719823722902 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.000325820031571 / m.getElement(2, 26), e);	assertEquals("error", 1, 0.00253055626463 / m.getElement(3, 26), e);	assertEquals("error", 1, -0.00325176776359 / m.getElement(5, 26), e);	assertEquals("error", 1, 0.00569105669704 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, 0.00475769341507 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.000128687999138 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.00434770599595 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.000801689252541 / m.getElement(3, 27), e);	assertEquals("error", 0.5, 0.0021977070895 / m.getElement(5, 27), e);	assertEquals("error", 0.5, -0.00523558828374 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, -0.00427383718552 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.000267106094621 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.00503009998294 / m.getElement(2, 29), e);	assertEquals("error", 0.5, 0.0021977070895 / m.getElement(3, 29), e);	assertEquals("error", 0.5, 0.00141819245603 / m.getElement(5, 29), e);	assertEquals("error", 0.5, 0.00533045023839 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, 0.00738641987957 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000410544320619 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00899562181687 / m.getElement(2, 28), e);	assertEquals("error", 0.5, -0.00523558828374 / m.getElement(3, 28), e);	assertEquals("error", 0.5, 0.00533045023839 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.00602255329609 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.015099134434 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.0036503457135 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.0032648478376 / m.getElement(2, 30), e);	assertEquals("error", 1, 0.000617561713744 / m.getElement(3, 30), e);	assertEquals("error", 1, 0.00132519634374 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.000942040266788 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.0038533043105 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.0145566632726 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.0029789165622 / m.getElement(2, 31), e);	assertEquals("error", 1, 0.00183342772534 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.00176520595355 / m.getElement(5, 31), e);	assertEquals("error", 1, -0.000779755200035 / m.getElement(4, 31), e);
		assertEquals("error", 1, -0.00521855731657 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.00530152999496 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.0178758247709 / m.getElement(2, 32), e);	assertEquals("error", 1, 0.00864815148965 / m.getElement(3, 32), e);	assertEquals("error", 1, -0.0191324486456 / m.getElement(5, 32), e);	assertEquals("error", 1, 0.0173660580954 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, 0.00594950196382 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00716536797542 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.0139800917397 / m.getElement(2, 33), e);	assertEquals("error", 0.5, 0.00206420517357 / m.getElement(3, 33), e);	assertEquals("error", 0.5, 0.0108000666476 / m.getElement(5, 33), e);	assertEquals("error", 0.5, -0.0105490634533 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, -0.00638127690203 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.00594126729222 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.0268389218914 / m.getElement(2, 35), e);	assertEquals("error", 0.5, 0.0108000666476 / m.getElement(3, 35), e);	assertEquals("error", 0.5, -0.00417494311985 / m.getElement(5, 35), e);	assertEquals("error", 0.5, 0.0168636920791 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, 0.00657334079988 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00673562586664 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.0248814391621 / m.getElement(2, 34), e);	assertEquals("error", 0.5, -0.0105490634533 / m.getElement(3, 34), e);	assertEquals("error", 0.5, 0.0168636920791 / m.getElement(5, 34), e);	assertEquals("error", 0.5, -0.00377924852158 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.00731485221034 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.000758408947105 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.000937623006257 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.00115358756996 / m.getElement(3, 36), e);	assertEquals("error", 1, 0.00142338156735 / m.getElement(5, 36), e);	assertEquals("error", 1, -0.00151358457295 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.00291504423619 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.0029165889258 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.00346670672586 / m.getElement(2, 37), e);	assertEquals("error", 1, 0.00411485452927 / m.getElement(3, 37), e);	assertEquals("error", 1, -0.00340222688062 / m.getElement(5, 37), e);	assertEquals("error", 1, 0.00304411425511 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00132994950231 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.00357764394535 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.000878689214412 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.00253504836362 / m.getElement(3, 38), e);	assertEquals("error", 1, -0.00541777192348 / m.getElement(5, 38), e);	assertEquals("error", 1, 0.0034518510447 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, 0.00148679920283 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.00675524130206 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.00517543513641 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.00101152933905 / m.getElement(3, 39), e);	assertEquals("error", 0.5, 0.00673205293039 / m.getElement(5, 39), e);	assertEquals("error", 0.5, -0.00405156550496 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, -0.00212989534051 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00695550378848 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.00897104883134 / m.getElement(2, 41), e);	assertEquals("error", 0.5, 0.00673205293039 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.00505710457152 / m.getElement(5, 41), e);	assertEquals("error", 0.5, 0.00660339941148 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, 0.00087991205074 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.0054376108788 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00584534766839 / m.getElement(2, 40), e);	assertEquals("error", 0.5, -0.00405156550496 / m.getElement(3, 40), e);	assertEquals("error", 0.5, 0.00660339941148 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.000513568735298 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.00269500608785 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00208685681919 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.0017570514955 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.00186250364728 / m.getElement(3, 42), e);	assertEquals("error", 1, -0.00173219164772 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.00144373159256 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.00153857270628 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.00397680872573 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.000800959794939 / m.getElement(2, 43), e);	assertEquals("error", 1, 0.000337910488745 / m.getElement(3, 43), e);	assertEquals("error", 1, 0.0000676723945986 / m.getElement(5, 43), e);	assertEquals("error", 1, 0.00059427290616 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.00162706802871 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.00121926044107 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.00235795447211 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.00129024261826 / m.getElement(3, 44), e);	assertEquals("error", 1, -0.00147196828127 / m.getElement(5, 44), e);	assertEquals("error", 1, 0.00164141878066 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, 0.00353938777434 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.0020147946158 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.00296712674532 / m.getElement(2, 45), e);	assertEquals("error", 0.5, -0.00171268635357 / m.getElement(3, 45), e);	assertEquals("error", 0.5, 0.00331776758844 / m.getElement(5, 45), e);	assertEquals("error", 0.5, -0.00405380742073 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.00323893565934 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.00143907161702 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00297871229289 / m.getElement(2, 47), e);	assertEquals("error", 0.5, 0.00331776758844 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.000774792794436 / m.getElement(5, 47), e);	assertEquals("error", 0.5, 0.00387401305893 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, 0.00321129767775 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.00236183899135 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00340898486585 / m.getElement(2, 46), e);	assertEquals("error", 0.5, -0.00405380742073 / m.getElement(3, 46), e);	assertEquals("error", 0.5, 0.00387401305893 / m.getElement(5, 46), e);	assertEquals("error", 0.5, -0.00202740549484 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC3");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.00567935078988 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.00137032586013 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.0012045457883 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.00315668808564 / m.getElement(3, 0), e);	assertEquals("error", 1, 0.000596500695311 / m.getElement(5, 0), e);	assertEquals("error", 1, 0.00203737425733 / m.getElement(4, 0), e);
		assertEquals("error", 1, -0.0037905388948 / m.getElement(0, 1), e);	assertEquals("error", 1, -0.000619179160882 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00478443638718 / m.getElement(2, 1), e);	assertEquals("error", 1, -0.00553374595294 / m.getElement(3, 1), e);	assertEquals("error", 1, 0.00804583669554 / m.getElement(5, 1), e);	assertEquals("error", 1, 0.00435779258869 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.000617097547984 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.0017767751122 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00848354796159 / m.getElement(2, 2), e);	assertEquals("error", 1, 0.000146737589151 / m.getElement(3, 2), e);	assertEquals("error", 1, 0.000267372942811 / m.getElement(5, 2), e);	assertEquals("error", 1, -0.000163605271203 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, -0.00726101285056 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00963807071786 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.00395758717577 / m.getElement(2, 3), e);	assertEquals("error", 0.5, -0.00382771527052 / m.getElement(3, 3), e);	assertEquals("error", 0.5, 0.00897037002888 / m.getElement(5, 3), e);	assertEquals("error", 0.5, 0.00719143334424 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, 0.00487665565952 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.0123259916597 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.00454752790702 / m.getElement(2, 5), e);	assertEquals("error", 0.5, 0.00897037002888 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.00391646292324 / m.getElement(5, 5), e);	assertEquals("error", 0.5, -0.00617727301802 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, 0.00503096756288 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.00735138589424 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00282998803435 / m.getElement(2, 4), e);	assertEquals("error", 0.5, 0.00719143334424 / m.getElement(3, 4), e);	assertEquals("error", 0.5, -0.00617727301802 / m.getElement(5, 4), e);	assertEquals("error", 0.5, 0.000972318398469 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.0189974252269 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.0165604133879 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.00426453588358 / m.getElement(2, 6), e);	assertEquals("error", 1, -0.00261683390406 / m.getElement(3, 6), e);	assertEquals("error", 1, -0.0142106901346 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.00107152769932 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.000986215694913 / m.getElement(0, 7), e);	assertEquals("error", 1, -0.0313788286659 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.016978104439 / m.getElement(2, 7), e);	assertEquals("error", 1, -0.00794797434653 / m.getElement(3, 7), e);	assertEquals("error", 1, 0.0368202170803 / m.getElement(5, 7), e);	assertEquals("error", 1, 0.00568633853609 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00169842961701 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00539444085683 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.0166136447753 / m.getElement(2, 8), e);	assertEquals("error", 1, 0.00010578992144 / m.getElement(3, 8), e);	assertEquals("error", 1, 0.0050446313694 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.000603186115115 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, -0.00764126427787 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.0129724047203 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.00491864045237 / m.getElement(2, 9), e);	assertEquals("error", 0.5, 0.00583706073654 / m.getElement(3, 9), e);	assertEquals("error", 0.5, 0.0111349606191 / m.getElement(5, 9), e);	assertEquals("error", 0.5, 0.0062588094026 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, -0.000925849375348 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.0501050578396 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.0183294721286 / m.getElement(2, 11), e);	assertEquals("error", 0.5, 0.0111349606191 / m.getElement(3, 11), e);	assertEquals("error", 0.5, -0.0193426626054 / m.getElement(5, 11), e);	assertEquals("error", 0.5, -0.00763593443004 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, 0.00460771951477 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.00922253035155 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.00413937793057 / m.getElement(2, 10), e);	assertEquals("error", 0.5, 0.0062588094026 / m.getElement(3, 10), e);	assertEquals("error", 0.5, -0.00763593443004 / m.getElement(5, 10), e);	assertEquals("error", 0.5, 0.0113894812007 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.0181589248043 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.0157138923932 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.00880299447988 / m.getElement(2, 12), e);	assertEquals("error", 1, -0.0143386178292 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.0149833055026 / m.getElement(5, 12), e);	assertEquals("error", 1, 0.019700088173 / m.getElement(4, 12), e);
		assertEquals("error", 1, 0.0123908255087 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.015912830281 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.00251444930098 / m.getElement(2, 13), e);	assertEquals("error", 1, 0.00908097187457 / m.getElement(3, 13), e);	assertEquals("error", 1, 0.0235681804256 / m.getElement(5, 13), e);	assertEquals("error", 1, -0.0135866409936 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.0130680925175 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.0210624694138 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.0343344562349 / m.getElement(2, 14), e);	assertEquals("error", 1, -0.0162691864474 / m.getElement(3, 14), e);	assertEquals("error", 1, 0.0439660296188 / m.getElement(5, 14), e);	assertEquals("error", 1, 0.035273296368 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, -0.0246799392772 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.00126034957347 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.0266105078955 / m.getElement(2, 15), e);	assertEquals("error", 0.5, 0.028075314479 / m.getElement(3, 15), e);	assertEquals("error", 0.5, 0.0170476642792 / m.getElement(5, 15), e);	assertEquals("error", 0.5, 0.0239146679573 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, 0.0102617368753 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.0488132228035 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.0692110719967 / m.getElement(2, 17), e);	assertEquals("error", 0.5, 0.0170476642792 / m.getElement(3, 17), e);	assertEquals("error", 0.5, -0.0205292882552 / m.getElement(5, 17), e);	assertEquals("error", 0.5, -0.0322032633725 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, 0.0395819551712 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.0062952260046 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.0551551633662 / m.getElement(2, 16), e);	assertEquals("error", 0.5, 0.0239146679573 / m.getElement(3, 16), e);	assertEquals("error", 0.5, -0.0322032633725 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.00741467564901 / m.getElement(4, 16), e);
		assertEquals("error", 1, -0.00961010601132 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.00597785936793 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.00523115946051 / m.getElement(2, 18), e);	assertEquals("error", 1, -0.0210247601398 / m.getElement(3, 18), e);	assertEquals("error", 1, 0.00781649261713 / m.getElement(5, 18), e);	assertEquals("error", 1, 0.0179536139361 / m.getElement(4, 18), e);
		assertEquals("error", 1, 0.000264234820236 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.0155253926927 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00488872270261 / m.getElement(2, 19), e);	assertEquals("error", 1, -0.000922834614958 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.00564123752975 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.0001504357814 / m.getElement(4, 19), e);
		assertEquals("error", 1, 0.000817554991667 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.0050821024386 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.0141827674764 / m.getElement(2, 20), e);	assertEquals("error", 1, -0.000292800059797 / m.getElement(3, 20), e);	assertEquals("error", 1, 0.00591356452179 / m.getElement(5, 20), e);	assertEquals("error", 1, 0.00381696620953 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, -0.0317088713743 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.0116069458494 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.0109769112943 / m.getElement(2, 21), e);	assertEquals("error", 0.5, -0.00488825493048 / m.getElement(3, 21), e);	assertEquals("error", 0.5, 0.0163762858058 / m.getElement(5, 21), e);	assertEquals("error", 0.5, 0.022155048965 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, 0.0171223106442 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.0149470555569 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0152193825489 / m.getElement(2, 23), e);	assertEquals("error", 0.5, 0.0163762858058 / m.getElement(3, 23), e);	assertEquals("error", 0.5, -0.000721254470893 / m.getElement(5, 23), e);	assertEquals("error", 0.5, -0.0167550530843 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, 0.028484298058 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.0106811199032 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.0143476503314 / m.getElement(2, 22), e);	assertEquals("error", 0.5, 0.022155048965 / m.getElement(3, 22), e);	assertEquals("error", 0.5, -0.0167550530843 / m.getElement(5, 22), e);	assertEquals("error", 0.5, -0.00443951767749 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.00415857325694 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.0000887069286121 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000576930281891 / m.getElement(2, 24), e);	assertEquals("error", 1, 0.000288221866287 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.00103912086262 / m.getElement(5, 24), e);	assertEquals("error", 1, -0.000596567873127 / m.getElement(4, 24), e);
		assertEquals("error", 1, -0.000845214098373 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00377557673241 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.00212785755995 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.000354431587717 / m.getElement(3, 25), e);	assertEquals("error", 1, 0.00100413222774 / m.getElement(5, 25), e);	assertEquals("error", 1, 0.000761646692915 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.00140985211342 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.00335813278549 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.000681316785397 / m.getElement(2, 26), e);	assertEquals("error", 1, -0.00251591512663 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.00478329434026 / m.getElement(5, 26), e);	assertEquals("error", 1, 0.00319325573977 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, -0.000952210658762 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.00159486411277 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.00375634765168 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.000649161518233 / m.getElement(3, 27), e);	assertEquals("error", 0.5, 0.00324747276396 / m.getElement(5, 27), e);	assertEquals("error", 0.5, 0.0024755563997 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, 0.00124192795664 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.003285181047 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00706434315952 / m.getElement(2, 29), e);	assertEquals("error", 0.5, 0.00324747276396 / m.getElement(3, 29), e);	assertEquals("error", 0.5, -0.00369474869529 / m.getElement(5, 29), e);	assertEquals("error", 0.5, -0.00442719381319 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, 0.0010167497094 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.00237496427545 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.0048065733223 / m.getElement(2, 28), e);	assertEquals("error", 0.5, 0.0024755563997 / m.getElement(3, 28), e);	assertEquals("error", 0.5, -0.00442719381319 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.000580829424914 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.00542061822015 / m.getElement(0, 30), e);	assertEquals("error", 1, 0.00294705605192 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.00516918720139 / m.getElement(2, 30), e);	assertEquals("error", 1, 0.00021206403215 / m.getElement(3, 30), e);	assertEquals("error", 1, -0.00582832472468 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.000526135969504 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.000324157714951 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.00266401787584 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.00542610538031 / m.getElement(2, 31), e);	assertEquals("error", 1, -0.000257754969934 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.00472510495094 / m.getElement(5, 31), e);	assertEquals("error", 1, 0.000452747085545 / m.getElement(4, 31), e);
		assertEquals("error", 1, 0.000448759857423 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.0068753189574 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00402405715406 / m.getElement(2, 32), e);	assertEquals("error", 1, -0.00140134456772 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.00965733312484 / m.getElement(5, 32), e);	assertEquals("error", 1, 0.00192701947296 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, -0.000483080475393 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.000952899477478 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.00209648907526 / m.getElement(2, 33), e);	assertEquals("error", 0.5, 0.00345193683497 / m.getElement(3, 33), e);	assertEquals("error", 0.5, 0.00182479717838 / m.getElement(5, 33), e);	assertEquals("error", 0.5, 0.000503396432264 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, -0.00171899576189 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.00883443391372 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.0137666620876 / m.getElement(2, 35), e);	assertEquals("error", 0.5, 0.00182479717838 / m.getElement(3, 35), e);	assertEquals("error", 0.5, -0.00892332235017 / m.getElement(5, 35), e);	assertEquals("error", 0.5, -0.00247243457424 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, 0.000364333627174 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00134321668222 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.00281748906964 / m.getElement(2, 34), e);	assertEquals("error", 0.5, 0.000503396432264 / m.getElement(3, 34), e);	assertEquals("error", 0.5, -0.00247243457424 / m.getElement(5, 34), e);	assertEquals("error", 0.5, 0.00344109604422 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.0134764325428 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.00102651072472 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.0134726997106 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.00124566504574 / m.getElement(3, 36), e);	assertEquals("error", 1, -0.00897221491209 / m.getElement(5, 36), e);	assertEquals("error", 1, 0.000244807916934 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.00183720134391 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.014266080436 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.000994431129182 / m.getElement(2, 37), e);	assertEquals("error", 1, 0.00126621966113 / m.getElement(3, 37), e);	assertEquals("error", 1, 0.000313380265856 / m.getElement(5, 37), e);	assertEquals("error", 1, -0.00210806573001 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00017932925604 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.00979388576887 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.0314257381745 / m.getElement(2, 38), e);	assertEquals("error", 1, -0.00577120062359 / m.getElement(3, 38), e);	assertEquals("error", 1, 0.0275157555952 / m.getElement(5, 38), e);	assertEquals("error", 1, 0.0116244405663 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, -0.00400823028498 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.0014963455781 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.00853376586282 / m.getElement(2, 39), e);	assertEquals("error", 0.5, 0.00807395835776 / m.getElement(3, 39), e);	assertEquals("error", 0.5, 0.0051171234648 / m.getElement(5, 39), e);	assertEquals("error", 0.5, 0.00498560402563 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, 0.0000865020143756 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.00937209719232 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.0365744725217 / m.getElement(2, 41), e);	assertEquals("error", 0.5, 0.0051171234648 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.0101296782913 / m.getElement(5, 41), e);	assertEquals("error", 0.5, -0.0100278062473 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, 0.0049340035533 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.00258112990636 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.0163136362027 / m.getElement(2, 40), e);	assertEquals("error", 0.5, 0.00498560402563 / m.getElement(3, 40), e);	assertEquals("error", 0.5, -0.0100278062473 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.00389733253138 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.00445009217246 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.0009650701293 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.00115000673809 / m.getElement(2, 42), e);	assertEquals("error", 1, -0.00152401698286 / m.getElement(3, 42), e);	assertEquals("error", 1, 0.000502050085262 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.00183876599321 / m.getElement(4, 42), e);
		assertEquals("error", 1, 0.000522432463383 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.00697216732922 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.00239935725896 / m.getElement(2, 43), e);	assertEquals("error", 1, 0.00160129181663 / m.getElement(3, 43), e);	assertEquals("error", 1, -0.00198493965824 / m.getElement(5, 43), e);	assertEquals("error", 1, -0.00278022873671 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.0040160123422 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.00195415093784 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.0062588090766 / m.getElement(2, 44), e);	assertEquals("error", 1, -0.00378550150397 / m.getElement(3, 44), e);	assertEquals("error", 1, 0.00710016809059 / m.getElement(5, 44), e);	assertEquals("error", 1, 0.0082864390238 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, -0.00330541999109 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.000180111191596 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.0055669045122 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.00228341044491 / m.getElement(3, 45), e);	assertEquals("error", 0.5, 0.00265649390213 / m.getElement(5, 45), e);	assertEquals("error", 0.5, 0.00465993761546 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, 0.00320054662804 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.000713556884541 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00979866463337 / m.getElement(2, 47), e);	assertEquals("error", 0.5, 0.00265649390213 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.000255652986261 / m.getElement(5, 47), e);	assertEquals("error", 0.5, -0.00653031634318 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, 0.0053672349906 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.000748240260685 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.0118149080212 / m.getElement(2, 46), e);	assertEquals("error", 0.5, 0.00465993761546 / m.getElement(3, 46), e);	assertEquals("error", 0.5, -0.00653031634318 / m.getElement(5, 46), e);	assertEquals("error", 0.5, -0.00460948267119 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC4");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.0112518411539 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.00489058673885 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.00422646705185 / m.getElement(2, 0), e);	assertEquals("error", 1, 0.00501576530893 / m.getElement(3, 0), e);	assertEquals("error", 1, 0.00316259828486 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.00574244440041 / m.getElement(4, 0), e);
		assertEquals("error", 1, -0.00495885347941 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.0153955452264 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00864881088173 / m.getElement(2, 1), e);	assertEquals("error", 1, 0.00725126881289 / m.getElement(3, 1), e);	assertEquals("error", 1, 0.00972919331266 / m.getElement(5, 1), e);	assertEquals("error", 1, -0.00637396513573 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.00541849646548 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.0097725735548 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.0112684017918 / m.getElement(2, 2), e);	assertEquals("error", 1, 0.00681629817051 / m.getElement(3, 2), e);	assertEquals("error", 1, 0.00827232117472 / m.getElement(5, 2), e);	assertEquals("error", 1, -0.00823603541425 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, 0.014183248469 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.0164187519729 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.0159837813305 / m.getElement(2, 3), e);	assertEquals("error", 0.5, -0.00412128203824 / m.getElement(3, 3), e);	assertEquals("error", 0.5, -0.0214387650745 / m.getElement(5, 3), e);	assertEquals("error", 0.5, 0.0188281915623 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, 0.0133296720676 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.0198962670954 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.0184393949575 / m.getElement(2, 5), e);	assertEquals("error", 0.5, -0.0214387650745 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.00964793782278 / m.getElement(5, 5), e);	assertEquals("error", 0.5, 0.0209417058967 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, -0.0155195993276 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.0161511200629 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.0180131903414 / m.getElement(2, 4), e);	assertEquals("error", 0.5, 0.0188281915623 / m.getElement(3, 4), e);	assertEquals("error", 0.5, 0.0209417058967 / m.getElement(5, 4), e);	assertEquals("error", 0.5, -0.00518867422505 / m.getElement(4, 4), e);
		assertEquals("error", 1, -0.00584308382972 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.00381516321387 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00309786312292 / m.getElement(2, 6), e);	assertEquals("error", 1, 0.00826740551295 / m.getElement(3, 6), e);	assertEquals("error", 1, 0.00478873122867 / m.getElement(5, 6), e);	assertEquals("error", 1, -0.00790168436191 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.0000239299319927 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00790729815578 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.00137382354975 / m.getElement(2, 7), e);	assertEquals("error", 1, -0.00075108493737 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.000028646602274 / m.getElement(5, 7), e);	assertEquals("error", 1, 0.000109422686698 / m.getElement(4, 7), e);
		assertEquals("error", 1, 0.000641619235674 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00142557447303 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.00703052072983 / m.getElement(2, 8), e);	assertEquals("error", 1, -0.000449802460798 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.000264428493301 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.000747758226501 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, 0.0116621053916 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.0026436149413 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.00294489741787 / m.getElement(2, 9), e);	assertEquals("error", 0.5, -0.00319896360151 / m.getElement(3, 9), e);	assertEquals("error", 0.5, -0.00510489114053 / m.getElement(5, 9), e);	assertEquals("error", 0.5, 0.00811639826837 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, 0.00694840917497 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00213103134402 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.00189524945299 / m.getElement(2, 11), e);	assertEquals("error", 0.5, -0.00510489114053 / m.getElement(3, 11), e);	assertEquals("error", 0.5, 0.00121299825163 / m.getElement(5, 11), e);	assertEquals("error", 0.5, 0.00478080653593 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, -0.0112858085677 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.00327470151906 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.00263636597925 / m.getElement(2, 10), e);	assertEquals("error", 0.5, 0.00811639826837 / m.getElement(3, 10), e);	assertEquals("error", 0.5, 0.00478080653593 / m.getElement(5, 10), e);	assertEquals("error", 0.5, -0.00256140217807 / m.getElement(4, 10), e);
		assertEquals("error", 1, -0.0405983632996 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.00184997006194 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.0111553110875 / m.getElement(2, 12), e);	assertEquals("error", 1, 0.0126444556437 / m.getElement(3, 12), e);	assertEquals("error", 1, 0.00752920631876 / m.getElement(5, 12), e);	assertEquals("error", 1, -0.0311579168139 / m.getElement(4, 12), e);
		assertEquals("error", 1, 0.0193678749582 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.0176811810824 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.00206679716839 / m.getElement(2, 13), e);	assertEquals("error", 1, -0.00402422930143 / m.getElement(3, 13), e);	assertEquals("error", 1, -0.00215954703733 / m.getElement(5, 13), e);	assertEquals("error", 1, 0.0124029683515 / m.getElement(4, 13), e);
		assertEquals("error", 1, 0.000788007051524 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.00350778958885 / m.getElement(1, 14), e);	assertEquals("error", 1, 0.0135076336534 / m.getElement(2, 14), e);	assertEquals("error", 1, 0.00092728496588 / m.getElement(3, 14), e);	assertEquals("error", 1, 0.00112089750444 / m.getElement(5, 14), e);	assertEquals("error", 1, -0.00290448849962 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, 0.0172310051937 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.000562320248556 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00551383451586 / m.getElement(2, 15), e);	assertEquals("error", 0.5, 0.00839936264292 / m.getElement(3, 15), e);	assertEquals("error", 0.5, -0.00362926194876 / m.getElement(5, 15), e);	assertEquals("error", 0.5, 0.0123334909985 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, 0.0106472188924 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00095846553627 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.00423891007804 / m.getElement(2, 17), e);	assertEquals("error", 0.5, -0.00362926194876 / m.getElement(3, 17), e);	assertEquals("error", 0.5, 0.00950074443468 / m.getElement(5, 17), e);	assertEquals("error", 0.5, 0.00799431539493 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, -0.0415629404525 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.00199794471293 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.0133095121382 / m.getElement(2, 16), e);	assertEquals("error", 0.5, 0.0123334909985 / m.getElement(3, 16), e);	assertEquals("error", 0.5, 0.00799431539493 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.0131953327957 / m.getElement(4, 16), e);
		assertEquals("error", 1, -0.0257553909927 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.0113609536999 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.0000649496348436 / m.getElement(2, 18), e);	assertEquals("error", 1, 0.027929976948 / m.getElement(3, 18), e);	assertEquals("error", 1, 0.0119005163319 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.0243370682039 / m.getElement(4, 18), e);
		assertEquals("error", 1, 0.00534821530929 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.0394457580126 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.00293459119329 / m.getElement(2, 19), e);	assertEquals("error", 1, -0.000274149663996 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.000933385147788 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.00538222639957 / m.getElement(4, 19), e);
		assertEquals("error", 1, 0.0051762840312 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.00853334414985 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.00719021006909 / m.getElement(2, 20), e);	assertEquals("error", 1, 0.00707695635183 / m.getElement(3, 20), e);	assertEquals("error", 1, 0.0183463079087 / m.getElement(5, 20), e);	assertEquals("error", 1, -0.0226017663399 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, 0.0446153337926 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.0164112071807 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.0237623131965 / m.getElement(2, 21), e);	assertEquals("error", 0.5, -0.000846084939988 / m.getElement(3, 21), e);	assertEquals("error", 0.5, -0.0253778119817 / m.getElement(5, 21), e);	assertEquals("error", 0.5, 0.0349799850459 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, 0.0268792443715 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.0159121131873 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0333250359482 / m.getElement(2, 23), e);	assertEquals("error", 0.5, -0.0253778119817 / m.getElement(3, 23), e);	assertEquals("error", 0.5, 0.00481606934782 / m.getElement(5, 23), e);	assertEquals("error", 0.5, 0.032786026592 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, -0.0443005368223 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.0145812422188 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.0425652349582 / m.getElement(2, 22), e);	assertEquals("error", 0.5, 0.0349799850459 / m.getElement(3, 22), e);	assertEquals("error", 0.5, 0.032786026592 / m.getElement(5, 22), e);	assertEquals("error", 0.5, -0.00722006288324 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.00561198655101 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.000974117318165 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000373100933994 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.000341332029619 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.00042693395556 / m.getElement(5, 24), e);	assertEquals("error", 1, 0.000939718373591 / m.getElement(4, 24), e);
		assertEquals("error", 1, -0.000869340332793 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.00624728466113 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.000165463988653 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.00037479174545 / m.getElement(3, 25), e);	assertEquals("error", 1, -0.000851150564913 / m.getElement(5, 25), e);	assertEquals("error", 1, 0.000405153718932 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.00268995964385 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.00300237357456 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.00486204526542 / m.getElement(2, 26), e);	assertEquals("error", 1, 0.00406225900698 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.00674118102239 / m.getElement(5, 26), e);	assertEquals("error", 1, -0.00696105182436 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, 0.00126612509159 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.00123266537576 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.0056697161282 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.00124001134591 / m.getElement(3, 27), e);	assertEquals("error", 0.5, -0.00375192049434 / m.getElement(5, 27), e);	assertEquals("error", 0.5, 0.00361682865125 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, 0.00219749475615 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00177327814679 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.0093656097341 / m.getElement(2, 29), e);	assertEquals("error", 0.5, -0.00375192049434 / m.getElement(3, 29), e);	assertEquals("error", 0.5, -0.00244479808014 / m.getElement(5, 29), e);	assertEquals("error", 0.5, 0.00653905518355 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, -0.00175825032111 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.00229281497577 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00965902051906 / m.getElement(2, 28), e);	assertEquals("error", 0.5, 0.00361682865125 / m.getElement(3, 28), e);	assertEquals("error", 0.5, 0.00653905518355 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.00229382623913 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.00124364618258 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.000986188279064 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00251391919059 / m.getElement(2, 30), e);	assertEquals("error", 1, 0.00169591935274 / m.getElement(3, 30), e);	assertEquals("error", 1, 0.00171460235505 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.00242732073009 / m.getElement(4, 30), e);
		assertEquals("error", 1, 0.000349789815866 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.00372684754839 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.00045585125964 / m.getElement(2, 31), e);	assertEquals("error", 1, -0.00107317002729 / m.getElement(3, 31), e);	assertEquals("error", 1, -0.00108063958418 / m.getElement(5, 31), e);	assertEquals("error", 1, 0.00115097453334 / m.getElement(4, 31), e);
		assertEquals("error", 1, -0.00251776953773 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.000883977182429 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.00112571938334 / m.getElement(2, 32), e);	assertEquals("error", 1, 0.00167915335353 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.00163811711498 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.00259677330679 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, 0.00280173534558 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.0000326459655583 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.00278496934638 / m.getElement(2, 33), e);	assertEquals("error", 0.5, 0.000147975042207 / m.getElement(3, 33), e);	assertEquals("error", 0.5, -0.00171589333448 / m.getElement(5, 33), e);	assertEquals("error", 0.5, 0.00339638697645 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, 0.00280609171198 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.0000108497727466 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.00272960647191 / m.getElement(2, 35), e);	assertEquals("error", 0.5, -0.00171589333448 / m.getElement(3, 35), e);	assertEquals("error", 0.5, 0.000248103808247 / m.getElement(5, 35), e);	assertEquals("error", 0.5, 0.00338301268945 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, -0.00428793696219 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.000709641698758 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.00445738953888 / m.getElement(2, 34), e);	assertEquals("error", 0.5, 0.00339638697645 / m.getElement(3, 34), e);	assertEquals("error", 0.5, 0.00338301268945 / m.getElement(5, 34), e);	assertEquals("error", 0.5, -0.00344418540761 / m.getElement(4, 34), e);
		assertEquals("error", 1, -0.00111528309877 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.000210852482792 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00518160577941 / m.getElement(2, 36), e);	assertEquals("error", 1, 0.00163381959563 / m.getElement(3, 36), e);	assertEquals("error", 1, 0.00153561733519 / m.getElement(5, 36), e);	assertEquals("error", 1, -0.0060375062973 / m.getElement(4, 36), e);
		assertEquals("error", 1, 0.00375107519362 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.00443320694833 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.00371979278912 / m.getElement(2, 37), e);	assertEquals("error", 1, -0.00139935270591 / m.getElement(3, 37), e);	assertEquals("error", 1, -0.0014015325016 / m.getElement(5, 37), e);	assertEquals("error", 1, 0.00520950378266 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00512886724478 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.000232308612931 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.00092147990385 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.00153174607119 / m.getElement(3, 38), e);	assertEquals("error", 1, 0.00162024411683 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.00622757300248 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, 0.0024822944494 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.000550877852144 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.00238022092496 / m.getElement(2, 39), e);	assertEquals("error", 0.5, 0.00317261028528 / m.getElement(3, 39), e);	assertEquals("error", 0.5, -0.0000130055461834 / m.getElement(5, 39), e);	assertEquals("error", 0.5, 0.00283416474458 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, 0.00237838320354 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.000558766633258 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00246300998518 / m.getElement(2, 41), e);	assertEquals("error", 0.5, -0.0000130055461834 / m.getElement(3, 41), e);	assertEquals("error", 0.5, 0.00322258827599 / m.getElement(5, 41), e);	assertEquals("error", 0.5, 0.00283908997853 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, -0.00942694943787 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.00182006064209 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.00961701614305 / m.getElement(2, 40), e);	assertEquals("error", 0.5, 0.00283416474458 / m.getElement(3, 40), e);	assertEquals("error", 0.5, 0.00283908997853 / m.getElement(5, 40), e);	assertEquals("error", 0.5, -0.00759342053412 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.00907557601297 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00184913568085 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.00093307517069 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.000462626294217 / m.getElement(3, 42), e);	assertEquals("error", 1, 0.000257604417126 / m.getElement(5, 42), e);	assertEquals("error", 1, -0.00198317545641 / m.getElement(4, 42), e);
		assertEquals("error", 1, 0.00243991277276 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.0125232273466 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.0131255937145 / m.getElement(2, 43), e);	assertEquals("error", 1, -0.00192819105748 / m.getElement(3, 43), e);	assertEquals("error", 1, -0.00324530717032 / m.getElement(5, 43), e);	assertEquals("error", 1, 0.00964464777573 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.00893748377984 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.00083213665178 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.0262767518672 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.00588140197287 / m.getElement(3, 44), e);	assertEquals("error", 1, 0.00998519157567 / m.getElement(5, 44), e);	assertEquals("error", 1, -0.0236280088366 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, 0.00258395985569 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.000193142503991 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.00800273553435 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.00733750520763 / m.getElement(3, 45), e);	assertEquals("error", 0.5, -0.00217371994051 / m.getElement(5, 45), e);	assertEquals("error", 0.5, 0.00543711820239 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, 0.00361914316518 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.000116231577727 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.0133467303237 / m.getElement(2, 47), e);	assertEquals("error", 0.5, -0.00217371994051 / m.getElement(3, 47), e);	assertEquals("error", 0.5, 0.00568986268022 / m.getElement(5, 47), e);	assertEquals("error", 0.5, 0.00914998735841 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, -0.00965337437159 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.00197444886056 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.0312982077518 / m.getElement(2, 46), e);	assertEquals("error", 0.5, 0.00543711820239 / m.getElement(3, 46), e);	assertEquals("error", 0.5, 0.00914998735841 / m.getElement(5, 46), e);	assertEquals("error", 0.5, -0.010688393634 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC5");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.0155325217421 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.00197153541639 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.0136219699897 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.0000294160895801 / m.getElement(3, 0), e);	assertEquals("error", 1, -0.00992823107651 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.000765732099071 / m.getElement(4, 0), e);
		assertEquals("error", 1, -0.00188561188592 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.0128138805843 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.000597152770608 / m.getElement(2, 1), e);	assertEquals("error", 1, 0.000152998233722 / m.getElement(3, 1), e);	assertEquals("error", 1, 0.00142434348723 / m.getElement(5, 1), e);	assertEquals("error", 1, -0.00143954125318 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.000896489096675 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.0100641590134 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.0316908005071 / m.getElement(2, 2), e);	assertEquals("error", 1, -0.0067145409068 / m.getElement(3, 2), e);	assertEquals("error", 1, 0.0287901948368 / m.getElement(5, 2), e);	assertEquals("error", 1, 0.0129625122677 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, -0.00319566098537 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00301324666206 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.00988078580259 / m.getElement(2, 3), e);	assertEquals("error", 0.5, 0.00877880063863 / m.getElement(3, 3), e);	assertEquals("error", 0.5, 0.00652292480679 / m.getElement(5, 3), e);	assertEquals("error", 0.5, 0.00508761399392 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.000182848183118 / m.getElement(0, 5), e);	assertEquals("error", 0.5, 0.0111697263806 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.0385355777302 / m.getElement(2, 5), e);	assertEquals("error", 0.5, 0.00652292480679 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.0111087135011 / m.getElement(5, 5), e);	assertEquals("error", 0.5, -0.011593142736 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, 0.00440196110541 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.0037281519513 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.0181302054722 / m.getElement(2, 4), e);	assertEquals("error", 0.5, 0.00508761399392 / m.getElement(3, 4), e);	assertEquals("error", 0.5, -0.011593142736 / m.getElement(5, 4), e);	assertEquals("error", 0.5, 0.00400211195284 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00497636917742 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.000950364832833 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00185104159916 / m.getElement(2, 6), e);	assertEquals("error", 1, -0.00127683557157 / m.getElement(3, 6), e);	assertEquals("error", 1, 0.000659682778849 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.00196946417719 / m.getElement(4, 6), e);
		assertEquals("error", 1, 0.000433459861134 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00661535857539 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.00215823305988 / m.getElement(2, 7), e);	assertEquals("error", 1, 0.00135001522025 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.00183897886579 / m.getElement(5, 7), e);	assertEquals("error", 1, -0.00263861793375 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00451888044404 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00189343047897 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.00496970331882 / m.getElement(2, 8), e);	assertEquals("error", 1, -0.00381300205532 / m.getElement(3, 8), e);	assertEquals("error", 1, 0.006695876302 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.00800482632053 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, -0.00307341692377 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.000446566131951 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.00560958340752 / m.getElement(2, 9), e);	assertEquals("error", 0.5, 0.0020728034432 / m.getElement(3, 9), e);	assertEquals("error", 0.5, 0.00279121813076 / m.getElement(5, 9), e);	assertEquals("error", 0.5, 0.00474303382038 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, 0.00330980464686 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00081114300222 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.00934599817001 / m.getElement(2, 11), e);	assertEquals("error", 0.5, 0.00279121813076 / m.getElement(3, 11), e);	assertEquals("error", 0.5, -0.000313073006803 / m.getElement(5, 11), e);	assertEquals("error", 0.5, -0.00658120393473 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, 0.00549346374224 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.000885381631295 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.0115288258856 / m.getElement(2, 10), e);	assertEquals("error", 0.5, 0.00474303382038 / m.getElement(3, 10), e);	assertEquals("error", 0.5, -0.00658120393473 / m.getElement(5, 10), e);	assertEquals("error", 0.5, -0.00507074265339 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.00444812128128 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.000240122287093 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.00023410912474 / m.getElement(2, 12), e);	assertEquals("error", 1, 0.000296010203319 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.000804457395228 / m.getElement(5, 12), e);	assertEquals("error", 1, -0.000494845363227 / m.getElement(4, 12), e);
		assertEquals("error", 1, -0.00104179754499 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.00355565018398 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.00214556368775 / m.getElement(2, 13), e);	assertEquals("error", 1, -0.000728808641866 / m.getElement(3, 13), e);	assertEquals("error", 1, 0.00117054346727 / m.getElement(5, 13), e);	assertEquals("error", 1, 0.000980733976317 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.00158666498878 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.00316466254337 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.0000590695380269 / m.getElement(2, 14), e);	assertEquals("error", 1, -0.00247294626788 / m.getElement(3, 14), e);	assertEquals("error", 1, 0.00447498036646 / m.getElement(5, 14), e);	assertEquals("error", 1, 0.00307328199679 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, -0.00109988676349 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.00212470560868 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.00386884323469 / m.getElement(2, 15), e);	assertEquals("error", 0.5, 0.000344302134476 / m.getElement(3, 15), e);	assertEquals("error", 0.5, 0.00361521810422 / m.getElement(5, 15), e);	assertEquals("error", 0.5, 0.00277888099798 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, 0.00152115295268 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00349615381518 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.00680059071437 / m.getElement(2, 17), e);	assertEquals("error", 0.5, 0.00361521810422 / m.getElement(3, 17), e);	assertEquals("error", 0.5, -0.00356494248932 / m.getElement(5, 17), e);	assertEquals("error", 0.5, -0.0046237671045 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, 0.0012149522827 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.00269053162224 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.00478307964272 / m.getElement(2, 16), e);	assertEquals("error", 0.5, 0.00277888099798 / m.getElement(3, 16), e);	assertEquals("error", 0.5, -0.0046237671045 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.00075171060878 / m.getElement(4, 16), e);
		assertEquals("error", 1, 0.00605765293407 / m.getElement(0, 18), e);	assertEquals("error", 1, 0.0035917871649 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.00514226408174 / m.getElement(2, 18), e);	assertEquals("error", 1, 0.000734887132194 / m.getElement(3, 18), e);	assertEquals("error", 1, -0.0061938598632 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.000908966377898 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.00024831782249 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00119578114905 / m.getElement(1, 19), e);	assertEquals("error", 1, -0.00566976204097 / m.getElement(2, 19), e);	assertEquals("error", 1, -0.00115231209244 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.00564258182454 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.00106309842341 / m.getElement(4, 19), e);
		assertEquals("error", 1, 0.00024991720341 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.00672200393191 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.0035973187378 / m.getElement(2, 20), e);	assertEquals("error", 1, -0.00169412710543 / m.getElement(3, 20), e);	assertEquals("error", 1, 0.00978499923897 / m.getElement(5, 20), e);	assertEquals("error", 1, 0.00222390339904 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, -0.00027948591896 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.00216668514359 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.00270850015658 / m.getElement(2, 21), e);	assertEquals("error", 0.5, 0.00373414301972 / m.getElement(3, 21), e);	assertEquals("error", 0.5, 0.00282331093383 / m.getElement(5, 21), e);	assertEquals("error", 0.5, 0.000640904358587 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.00175805261992 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.0100783890678 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.0142208064823 / m.getElement(2, 23), e);	assertEquals("error", 0.5, 0.00282331093383 / m.getElement(3, 23), e);	assertEquals("error", 0.5, -0.00922550914393 / m.getElement(5, 23), e);	assertEquals("error", 0.5, -0.00325708966384 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, 0.000233423198404 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.00220548799971 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.00336629297534 / m.getElement(2, 22), e);	assertEquals("error", 0.5, 0.000640904358587 / m.getElement(3, 22), e);	assertEquals("error", 0.5, -0.00325708966384 / m.getElement(5, 22), e);	assertEquals("error", 0.5, 0.00366330845155 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.0276834773171 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.0137709229821 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.00361466360075 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.0155610841834 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.0121874725628 / m.getElement(5, 24), e);	assertEquals("error", 1, 0.02158767822 / m.getElement(4, 24), e);
		assertEquals("error", 1, 0.00445587249514 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.00812245993789 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.0013999866234 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.00981280168212 / m.getElement(3, 25), e);	assertEquals("error", 1, 0.0281537756424 / m.getElement(5, 25), e);	assertEquals("error", 1, -0.00767655410893 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.0136773236364 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.0065769501268 / m.getElement(1, 26), e);	assertEquals("error", 1, -0.0225481893174 / m.getElement(2, 26), e);	assertEquals("error", 1, -0.00748699301296 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.0386492211319 / m.getElement(5, 26), e);	assertEquals("error", 1, 0.0301101307455 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, -0.0313471926642 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.0255989101629 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.0232731014938 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.0178801672852 / m.getElement(3, 27), e);	assertEquals("error", 0.5, 0.0249078061035 / m.getElement(5, 27), e);	assertEquals("error", 0.5, 0.0282387242801 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, 0.0140493969114 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.0543906451166 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.064886090606 / m.getElement(2, 29), e);	assertEquals("error", 0.5, 0.0249078061035 / m.getElement(3, 29), e);	assertEquals("error", 0.5, -0.0118194948396 / m.getElement(5, 29), e);	assertEquals("error", 0.5, -0.0318104866926 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, 0.0427351437883 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.0134709114594 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.0512575963138 / m.getElement(2, 28), e);	assertEquals("error", 0.5, 0.0282387242801 / m.getElement(3, 28), e);	assertEquals("error", 0.5, -0.0318104866926 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.00456708647649 / m.getElement(4, 28), e);
		assertEquals("error", 1, -0.00331365991882 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.00598776434269 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00716656227264 / m.getElement(2, 30), e);	assertEquals("error", 1, -0.0167190707516 / m.getElement(3, 30), e);	assertEquals("error", 1, 0.00826155185097 / m.getElement(5, 30), e);	assertEquals("error", 1, 0.0172954177312 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.0010978675779 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.012456914695 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.00297837458114 / m.getElement(2, 31), e);	assertEquals("error", 1, -0.00266525990735 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.00395215984179 / m.getElement(5, 31), e);	assertEquals("error", 1, -0.0000676179594267 / m.getElement(4, 31), e);
		assertEquals("error", 1, -0.00233439469799 / m.getElement(0, 32), e);	assertEquals("error", 1, -0.00303610377128 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.0134578124675 / m.getElement(2, 32), e);	assertEquals("error", 1, -0.000790437168026 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.00487241079821 / m.getElement(5, 32), e);	assertEquals("error", 1, 0.00334943579953 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, -0.0264108709822 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.0123570601379 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.0104822373986 / m.getElement(2, 33), e);	assertEquals("error", 0.5, -0.00519925376716 / m.getElement(3, 33), e);	assertEquals("error", 0.5, 0.0151635711154 / m.getElement(5, 33), e);	assertEquals("error", 0.5, 0.0209086327144 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, 0.0164695910868 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.0121601990776 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.0130804500341 / m.getElement(2, 35), e);	assertEquals("error", 0.5, 0.0151635711154 / m.getElement(3, 35), e);	assertEquals("error", 0.5, 0.000365721921146 / m.getElement(5, 35), e);	assertEquals("error", 0.5, -0.0157237211968 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, 0.0271805603096 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00981752461895 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.0132345783779 / m.getElement(2, 34), e);	assertEquals("error", 0.5, 0.0209086327144 / m.getElement(3, 34), e);	assertEquals("error", 0.5, -0.0157237211968 / m.getElement(5, 34), e);	assertEquals("error", 0.5, -0.00646700177581 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.00618688959271 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.00213011415196 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00159457815007 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.00291454119511 / m.getElement(3, 36), e);	assertEquals("error", 1, 0.00124529524258 / m.getElement(5, 36), e);	assertEquals("error", 1, 0.0021547224395 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.00464159972825 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00224454076016 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.00341410933308 / m.getElement(2, 37), e);	assertEquals("error", 1, -0.00722934546794 / m.getElement(3, 37), e);	assertEquals("error", 1, 0.00701670988294 / m.getElement(5, 37), e);	assertEquals("error", 1, 0.00435926437517 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00053667892611 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.000155275467173 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.00821945598975 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.00114896098036 / m.getElement(3, 38), e);	assertEquals("error", 1, -0.000286100944435 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.00052823110287 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, -0.00723563294464 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.0115504372175 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.00317213076917 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.0049912411934 / m.getElement(3, 39), e);	assertEquals("error", 0.5, 0.00878989727949 / m.getElement(5, 39), e);	assertEquals("error", 0.5, 0.00714902823936 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, 0.00507685705506 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.0108482716954 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.00354546086805 / m.getElement(2, 41), e);	assertEquals("error", 0.5, 0.00878989727949 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.00213372240213 / m.getElement(5, 41), e);	assertEquals("error", 0.5, -0.00550904773575 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, 0.00503023253634 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.00723477447201 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.00234727899397 / m.getElement(2, 40), e);	assertEquals("error", 0.5, 0.00714902823936 / m.getElement(3, 40), e);	assertEquals("error", 0.5, -0.00550904773575 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.00104406118438 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.0202605897681 / m.getElement(0, 42), e);	assertEquals("error", 1, 0.0186629936387 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.00215847378101 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.00055170536291 / m.getElement(3, 42), e);	assertEquals("error", 1, -0.0124521932572 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.0000730261418784 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.000674006716109 / m.getElement(0, 43), e);	assertEquals("error", 1, -0.0439832887697 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.0125241797416 / m.getElement(2, 43), e);	assertEquals("error", 1, -0.0155179491025 / m.getElement(3, 43), e);	assertEquals("error", 1, 0.0347040464634 / m.getElement(5, 43), e);	assertEquals("error", 1, 0.00815061684988 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.00275778854133 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.00189655829086 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.0169606482901 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.00140646577696 / m.getElement(3, 44), e);	assertEquals("error", 1, 0.0035453403754 / m.getElement(5, 44), e);	assertEquals("error", 1, 0.000247402336458 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, -0.00596230561916 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.0220319600846 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.0051075452051 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.00569702229655 / m.getElement(3, 45), e);	assertEquals("error", 0.5, 0.014420851382 / m.getElement(5, 45), e);	assertEquals("error", 0.5, 0.00664278826634 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.0000594237916066 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.047096815929 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.015938109841 / m.getElement(2, 47), e);	assertEquals("error", 0.5, 0.014420851382 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.0137282079807 / m.getElement(5, 47), e);	assertEquals("error", 0.5, -0.0086304286954 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, 0.00414244987798 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.012220040586 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.00431682607256 / m.getElement(2, 46), e);	assertEquals("error", 0.5, 0.00664278826634 / m.getElement(3, 46), e);	assertEquals("error", 0.5, -0.0086304286954 / m.getElement(5, 46), e);	assertEquals("error", 0.5, 0.0114122110399 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC6");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, -0.00616556090164 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.0000970412889621 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.00607231956403 / m.getElement(2, 0), e);	assertEquals("error", 1, 0.00374288920922 / m.getElement(3, 0), e);	assertEquals("error", 1, 0.00248711687085 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.00946888729008 / m.getElement(4, 0), e);
		assertEquals("error", 1, 0.00574203522947 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00677349630033 / m.getElement(1, 1), e);	assertEquals("error", 1, 0.00402941482791 / m.getElement(2, 1), e);	assertEquals("error", 1, -0.00187019999352 / m.getElement(3, 1), e);	assertEquals("error", 1, -0.00163967211871 / m.getElement(5, 1), e);	assertEquals("error", 1, 0.00649123689212 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.00454983013516 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.0000930896837227 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.000238812637881 / m.getElement(2, 2), e);	assertEquals("error", 1, 0.00136503240068 / m.getElement(3, 2), e);	assertEquals("error", 1, 0.00174819395807 / m.getElement(5, 2), e);	assertEquals("error", 1, -0.00656998029192 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, 0.00529826527983 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.000314823922911 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.00292040847129 / m.getElement(2, 3), e);	assertEquals("error", 0.5, 0.00382158430834 / m.getElement(3, 3), e);	assertEquals("error", 0.5, -0.00057588190284 / m.getElement(5, 3), e);	assertEquals("error", 0.5, 0.00440839846517 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, 0.00373404134928 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00039274764028 / m.getElement(1, 5), e);	assertEquals("error", 0.5, 0.0029951184365 / m.getElement(2, 5), e);	assertEquals("error", 0.5, -0.00057588190284 / m.getElement(3, 5), e);	assertEquals("error", 0.5, 0.00445484047576 / m.getElement(5, 5), e);	assertEquals("error", 0.5, 0.00376158124417 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, -0.0140554941901 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.00190462999208 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.011156587192 / m.getElement(2, 4), e);	assertEquals("error", 0.5, 0.00440839846517 / m.getElement(3, 4), e);	assertEquals("error", 0.5, 0.00376158124417 / m.getElement(5, 4), e);	assertEquals("error", 0.5, -0.00869979880238 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00846088736674 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.00372027718521 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.000799511601314 / m.getElement(2, 6), e);	assertEquals("error", 1, 0.00312840451508 / m.getElement(3, 6), e);	assertEquals("error", 1, 0.00091269030675 / m.getElement(5, 6), e);	assertEquals("error", 1, -0.00589613902501 / m.getElement(4, 6), e);
		assertEquals("error", 1, 0.00292631929212 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.0191828192513 / m.getElement(1, 7), e);	assertEquals("error", 1, 0.0172065449304 / m.getElement(2, 7), e);	assertEquals("error", 1, -0.00021804184018 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.00207695087294 / m.getElement(5, 7), e);	assertEquals("error", 1, 0.0116121173218 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00911775918155 / m.getElement(0, 8), e);	assertEquals("error", 1, 0.000642677670158 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.0363807237452 / m.getElement(2, 8), e);	assertEquals("error", 1, 0.00686021876503 / m.getElement(3, 8), e);	assertEquals("error", 1, 0.0135421550133 / m.getElement(5, 8), e);	assertEquals("error", 1, -0.0300776890046 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, 0.00782211520681 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.00447566885155 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.0115539294568 / m.getElement(2, 9), e);	assertEquals("error", 0.5, 0.00879035466023 / m.getElement(3, 9), e);	assertEquals("error", 0.5, -0.00642032540791 / m.getElement(5, 9), e);	assertEquals("error", 0.5, 0.0100747592357 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, 0.00685893371761 / m.getElement(0, 11), e);	assertEquals("error", 0.5, 0.00386929253792 / m.getElement(1, 11), e);	assertEquals("error", 0.5, 0.0194883984242 / m.getElement(2, 11), e);	assertEquals("error", 0.5, -0.00642032540791 / m.getElement(3, 11), e);	assertEquals("error", 0.5, 0.0077898875616 / m.getElement(5, 11), e);	assertEquals("error", 0.5, 0.0140923648309 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, -0.0175993137768 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.0000910574299172 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.0417808637563 / m.getElement(2, 10), e);	assertEquals("error", 0.5, 0.0100747592357 / m.getElement(3, 10), e);	assertEquals("error", 0.5, 0.0140923648309 / m.getElement(5, 10), e);	assertEquals("error", 0.5, -0.0122117336582 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.00769882054746 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00190860956344 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.000423685995987 / m.getElement(2, 12), e);	assertEquals("error", 1, 0.000259586138694 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.000318191552334 / m.getElement(5, 12), e);	assertEquals("error", 1, 0.00058213301683 / m.getElement(4, 12), e);
		assertEquals("error", 1, -0.00240333533371 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.00700660732506 / m.getElement(1, 13), e);	assertEquals("error", 1, -0.000903389639847 / m.getElement(2, 13), e);	assertEquals("error", 1, 0.0020318907984 / m.getElement(3, 13), e);	assertEquals("error", 1, 0.00113524338097 / m.getElement(5, 13), e);	assertEquals("error", 1, -0.00105908699348 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.00275003343881 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.00358238330438 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.00358136258833 / m.getElement(2, 14), e);	assertEquals("error", 1, 0.00415333553706 / m.getElement(3, 14), e);	assertEquals("error", 1, 0.00762010925202 / m.getElement(5, 14), e);	assertEquals("error", 1, -0.00749166631324 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, 0.00335562350373 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.00512792816343 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.0072493729021 / m.getElement(2, 15), e);	assertEquals("error", 0.5, -0.000125439332483 / m.getElement(3, 15), e);	assertEquals("error", 0.5, -0.00695742848255 / m.getElement(5, 15), e);	assertEquals("error", 0.5, 0.00592696199266 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, 0.003734954457 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.00518838939031 / m.getElement(1, 17), e);	assertEquals("error", 0.5, 0.0116732552614 / m.getElement(2, 17), e);	assertEquals("error", 0.5, -0.00695742848255 / m.getElement(3, 17), e);	assertEquals("error", 0.5, -0.00351561235958 / m.getElement(5, 17), e);	assertEquals("error", 0.5, 0.00892376045666 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, -0.00324592967145 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.00488714968175 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.0113197290015 / m.getElement(2, 16), e);	assertEquals("error", 0.5, 0.00592696199266 / m.getElement(3, 16), e);	assertEquals("error", 0.5, 0.00892376045666 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.00192098095003 / m.getElement(4, 16), e);
		assertEquals("error", 1, 0.000191466599401 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.00205821069136 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.002872227706 / m.getElement(2, 18), e);	assertEquals("error", 1, 0.00352820899486 / m.getElement(3, 18), e);	assertEquals("error", 1, 0.00256831993605 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.0037014022265 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.000120984052703 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00514249102759 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.0000837953705216 / m.getElement(2, 19), e);	assertEquals("error", 1, -0.000842610618561 / m.getElement(3, 19), e);	assertEquals("error", 1, -0.000908334093386 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.000898227014767 / m.getElement(4, 19), e);
		assertEquals("error", 1, -0.00201174810249 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.00099295166462 / m.getElement(1, 20), e);	assertEquals("error", 1, 0.00263836921965 / m.getElement(2, 20), e);	assertEquals("error", 1, 0.00123137678445 / m.getElement(3, 20), e);	assertEquals("error", 1, 0.00146168546883 / m.getElement(5, 20), e);	assertEquals("error", 1, -0.00220706644564 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, 0.00540989314071 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00103907352729 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.0031130609303 / m.getElement(2, 21), e);	assertEquals("error", 0.5, -0.00101456581412 / m.getElement(3, 21), e);	assertEquals("error", 0.5, -0.00281033421201 / m.getElement(5, 21), e);	assertEquals("error", 0.5, 0.00487896879896 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, 0.00406794635039 / m.getElement(0, 23), e);	assertEquals("error", 0.5, 0.000591292320958 / m.getElement(1, 23), e);	assertEquals("error", 0.5, 0.00296131188318 / m.getElement(2, 23), e);	assertEquals("error", 0.5, -0.00281033421201 / m.getElement(3, 23), e);	assertEquals("error", 0.5, 0.000516054630845 / m.getElement(5, 23), e);	assertEquals("error", 0.5, 0.00413070643775 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, -0.00610828302268 / m.getElement(0, 22), e);	assertEquals("error", 0.5, -0.00150865378142 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.00461394724183 / m.getElement(2, 22), e);	assertEquals("error", 0.5, 0.00487896879896 / m.getElement(3, 22), e);	assertEquals("error", 0.5, 0.00413070643775 / m.getElement(5, 22), e);	assertEquals("error", 0.5, -0.00348765224005 / m.getElement(4, 22), e);
		assertEquals("error", 1, -0.0669296657917 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.00131557161343 / m.getElement(1, 24), e);	assertEquals("error", 1, -0.0045423761558 / m.getElement(2, 24), e);	assertEquals("error", 1, 0.0233940859583 / m.getElement(3, 24), e);	assertEquals("error", 1, 0.00706510403179 / m.getElement(5, 24), e);	assertEquals("error", 1, -0.0272649119943 / m.getElement(4, 24), e);
		assertEquals("error", 1, 0.0216872662151 / m.getElement(0, 25), e);	assertEquals("error", 1, 0.0216508250522 / m.getElement(1, 25), e);	assertEquals("error", 1, 0.00076626699425 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.00208456648299 / m.getElement(3, 25), e);	assertEquals("error", 1, -0.00102549012541 / m.getElement(5, 25), e);	assertEquals("error", 1, 0.0104730359469 / m.getElement(4, 25), e);
		assertEquals("error", 1, 0.0154257867926 / m.getElement(0, 26), e);	assertEquals("error", 1, -0.00226840788585 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.0155258763926 / m.getElement(2, 26), e);	assertEquals("error", 1, -0.00566660443137 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.000462497467099 / m.getElement(5, 26), e);	assertEquals("error", 1, -0.00349780590574 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, 0.0309088196559 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.0054301672146 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.00184812926622 / m.getElement(2, 27), e);	assertEquals("error", 0.5, 0.00431096368529 / m.getElement(3, 27), e);	assertEquals("error", 0.5, -0.0045453070674 / m.getElement(5, 27), e);	assertEquals("error", 0.5, 0.011877941372 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, 0.0101886673387 / m.getElement(0, 29), e);	assertEquals("error", 0.5, 0.00209807318146 / m.getElement(1, 29), e);	assertEquals("error", 0.5, 0.00358606077397 / m.getElement(2, 29), e);	assertEquals("error", 0.5, -0.0045453070674 / m.getElement(3, 29), e);	assertEquals("error", 0.5, 0.0141572359462 / m.getElement(5, 29), e);	assertEquals("error", 0.5, 0.00591221993941 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, -0.0370119160698 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.000726031871395 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.0132448099812 / m.getElement(2, 28), e);	assertEquals("error", 0.5, 0.011877941372 / m.getElement(3, 28), e);	assertEquals("error", 0.5, 0.00591221993941 / m.getElement(5, 28), e);	assertEquals("error", 0.5, -0.00359171745805 / m.getElement(4, 28), e);
		assertEquals("error", 1, -0.0313044931583 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.0131592689411 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.00668301442815 / m.getElement(2, 30), e);	assertEquals("error", 1, 0.0302420742613 / m.getElement(3, 30), e);	assertEquals("error", 1, 0.0104796431072 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.0106547625757 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.000605839517925 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.0200387045305 / m.getElement(1, 31), e);	assertEquals("error", 1, 0.00657830418102 / m.getElement(2, 31), e);	assertEquals("error", 1, 0.00930566083326 / m.getElement(3, 31), e);	assertEquals("error", 1, 0.00119882978132 / m.getElement(5, 31), e);	assertEquals("error", 1, 0.000382504064313 / m.getElement(4, 31), e);
		assertEquals("error", 1, 0.0164338818229 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.00377574215258 / m.getElement(1, 32), e);	assertEquals("error", 1, -0.00844004549783 / m.getElement(2, 32), e);	assertEquals("error", 1, -0.00327109901728 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.0118849389806 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.0177552980866 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, 0.0476690857102 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.0267326722822 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.0141559124316 / m.getElement(2, 33), e);	assertEquals("error", 0.5, -0.0092931907852 / m.getElement(3, 33), e);	assertEquals("error", 0.5, -0.0203633834176 / m.getElement(5, 33), e);	assertEquals("error", 0.5, 0.0279211881671 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, 0.021799321358 / m.getElement(0, 35), e);	assertEquals("error", 0.5, 0.0125185080322 / m.getElement(1, 35), e);	assertEquals("error", 0.5, 0.0232046172314 / m.getElement(2, 35), e);	assertEquals("error", 0.5, -0.0203633834176 / m.getElement(3, 35), e);	assertEquals("error", 0.5, 0.0129152485934 / m.getElement(5, 35), e);	assertEquals("error", 0.5, 0.0235807247458 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, -0.0241189809415 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.0130817143014 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.0312195164523 / m.getElement(2, 34), e);	assertEquals("error", 0.5, 0.0279211881671 / m.getElement(3, 34), e);	assertEquals("error", 0.5, 0.0235807247458 / m.getElement(5, 34), e);	assertEquals("error", 0.5, 0.00623085925456 / m.getElement(4, 34), e);
		assertEquals("error", 1, 0.0103378639108 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.0113679359664 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00203831136477 / m.getElement(2, 36), e);	assertEquals("error", 1, 0.0124474095833 / m.getElement(3, 36), e);	assertEquals("error", 1, 0.00286433959047 / m.getElement(5, 36), e);	assertEquals("error", 1, -0.00542811892066 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.0154114428988 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00433317385025 / m.getElement(1, 37), e);	assertEquals("error", 1, -0.00387138353195 / m.getElement(2, 37), e);	assertEquals("error", 1, 0.0290184740051 / m.getElement(3, 37), e);	assertEquals("error", 1, 0.0160331087979 / m.getElement(5, 37), e);	assertEquals("error", 1, -0.00969757740643 / m.getElement(4, 37), e);
		assertEquals("error", 1, 0.00381665083992 / m.getElement(0, 38), e);	assertEquals("error", 1, 0.00602708560516 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.0168406472563 / m.getElement(2, 38), e);	assertEquals("error", 1, -0.00816992391168 / m.getElement(3, 38), e);	assertEquals("error", 1, 0.00388673214237 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.00538550591226 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, 0.0284425274673 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.045013591889 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.00782519397226 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.0188551656124 / m.getElement(3, 39), e);	assertEquals("error", 0.5, -0.0248798888679 / m.getElement(5, 39), e);	assertEquals("error", 0.5, 0.0197291006696 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, 0.013809681218 / m.getElement(0, 41), e);	assertEquals("error", 0.5, 0.0269784504255 / m.getElement(1, 41), e);	assertEquals("error", 0.5, 0.0148320737699 / m.getElement(2, 41), e);	assertEquals("error", 0.5, -0.0248798888679 / m.getElement(3, 41), e);	assertEquals("error", 0.5, 0.00170631511066 / m.getElement(5, 41), e);	assertEquals("error", 0.5, 0.0164756148687 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, -0.0152815396043 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.01955099809 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.0152389265959 / m.getElement(2, 40), e);	assertEquals("error", 0.5, 0.0197291006696 / m.getElement(3, 40), e);	assertEquals("error", 0.5, 0.0164756148687 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.00572618184333 / m.getElement(4, 40), e);
		assertEquals("error", 1, -0.0109432652205 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00767598731669 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.000824005184159 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.0139747780536 / m.getElement(3, 42), e);	assertEquals("error", 1, 0.00420597581484 / m.getElement(5, 42), e);	assertEquals("error", 1, -0.00649249935994 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.00305670932101 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.00817504440964 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.00108811891364 / m.getElement(2, 43), e);	assertEquals("error", 1, 0.00235565384633 / m.getElement(3, 43), e);	assertEquals("error", 1, 0.000720489835904 / m.getElement(5, 43), e);	assertEquals("error", 1, -0.000592470872381 / m.getElement(4, 43), e);
		assertEquals("error", 1, 0.0060352665593 / m.getElement(0, 44), e);	assertEquals("error", 1, 0.00115187483415 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.00822590015295 / m.getElement(2, 44), e);	assertEquals("error", 1, -0.00524048172213 / m.getElement(3, 44), e);	assertEquals("error", 1, -0.000761654083886 / m.getElement(5, 44), e);	assertEquals("error", 1, 0.000987573938257 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, 0.0193023031391 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.00768317893176 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.0000870433632976 / m.getElement(2, 45), e);	assertEquals("error", 0.5, -0.00852323634643 / m.getElement(3, 45), e);	assertEquals("error", 0.5, -0.00510573969789 / m.getElement(5, 45), e);	assertEquals("error", 0.5, 0.00728875300404 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, 0.00620671862637 / m.getElement(0, 47), e);	assertEquals("error", 0.5, 0.00272123264743 / m.getElement(1, 47), e);	assertEquals("error", 0.5, 0.00123908872765 / m.getElement(2, 47), e);	assertEquals("error", 0.5, -0.00510573969789 / m.getElement(3, 47), e);	assertEquals("error", 0.5, 0.00401423195139 / m.getElement(5, 47), e);	assertEquals("error", 0.5, 0.0029682559095 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, -0.0094216407169 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00352161222933 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.0019415674187 / m.getElement(2, 46), e);	assertEquals("error", 0.5, 0.00728875300404 / m.getElement(3, 46), e);	assertEquals("error", 0.5, 0.0029682559095 / m.getElement(5, 46), e);	assertEquals("error", 0.5, 0.00178016472402 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC7");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.00294748232854 / m.getElement(0, 0), e);	assertEquals("error", 1, -0.00198180337454 / m.getElement(1, 0), e);	assertEquals("error", 1, -0.0021357130191 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.00266174996377 / m.getElement(3, 0), e);	assertEquals("error", 1, -0.00154290727901 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.00251143629775 / m.getElement(4, 0), e);
		assertEquals("error", 1, -0.0012657266633 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.00498754611988 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00125301472374 / m.getElement(2, 1), e);	assertEquals("error", 1, -0.000837184791565 / m.getElement(3, 1), e);	assertEquals("error", 1, -0.000823478813089 / m.getElement(5, 1), e);	assertEquals("error", 1, -0.000315574564148 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.00216104672806 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.00199442514393 / m.getElement(1, 2), e);	assertEquals("error", 1, 0.00285670120424 / m.getElement(2, 2), e);	assertEquals("error", 1, -0.00168555306651 / m.getElement(3, 2), e);	assertEquals("error", 1, -0.00283612183514 / m.getElement(5, 2), e);	assertEquals("error", 1, -0.00297923608709 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, -0.00515233725074 / m.getElement(0, 3), e);	assertEquals("error", 0.5, -0.00332777207853 / m.getElement(1, 3), e);	assertEquals("error", 0.5, -0.00417614035348 / m.getElement(2, 3), e);	assertEquals("error", 0.5, -0.00135775174962 / m.getElement(3, 3), e);	assertEquals("error", 0.5, -0.00461333578619 / m.getElement(5, 3), e);	assertEquals("error", 0.5, -0.00539378324476 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.00404215128327 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00332272281735 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.0053353658394 / m.getElement(2, 5), e);	assertEquals("error", 0.5, -0.00461333578619 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.00138407440243 / m.getElement(5, 5), e);	assertEquals("error", 0.5, -0.00552309062092 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, -0.00530071179284 / m.getElement(0, 4), e);	assertEquals("error", 0.5, -0.00310485005925 / m.getElement(1, 4), e);	assertEquals("error", 0.5, -0.00576851158219 / m.getElement(2, 4), e);	assertEquals("error", 0.5, -0.00539378324476 / m.getElement(3, 4), e);	assertEquals("error", 0.5, -0.00552309062092 / m.getElement(5, 4), e);	assertEquals("error", 0.5, -0.00265403867428 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00874237857118 / m.getElement(0, 6), e);	assertEquals("error", 1, 0.0026984469475 / m.getElement(1, 6), e);	assertEquals("error", 1, 0.00441971506007 / m.getElement(2, 6), e);	assertEquals("error", 1, 0.000436837905696 / m.getElement(3, 6), e);	assertEquals("error", 1, 0.00558832157665 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.00115028456632 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.00107124963626 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00249493890326 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.00471936194042 / m.getElement(2, 7), e);	assertEquals("error", 1, -0.0024692776373 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.00640064013003 / m.getElement(5, 7), e);	assertEquals("error", 1, -0.00113749386003 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00117404002314 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00654342043988 / m.getElement(1, 8), e);	assertEquals("error", 1, -0.00484740744231 / m.getElement(2, 8), e);	assertEquals("error", 1, -0.00339080589235 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.0112677988838 / m.getElement(5, 8), e);	assertEquals("error", 1, -0.00654392599332 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, -0.00216844675679 / m.getElement(0, 9), e);	assertEquals("error", 0.5, -0.00507456229979 / m.getElement(1, 9), e);	assertEquals("error", 0.5, -0.00599609055483 / m.getElement(2, 9), e);	assertEquals("error", 0.5, 0.00338712581695 / m.getElement(3, 9), e);	assertEquals("error", 0.5, -0.00597181458718 / m.getElement(5, 9), e);	assertEquals("error", 0.5, -0.00335333397732 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, -0.000214872094138 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.0122038338008 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.0170709925546 / m.getElement(2, 11), e);	assertEquals("error", 0.5, -0.00597181458718 / m.getElement(3, 11), e);	assertEquals("error", 0.5, -0.00887993564604 / m.getElement(5, 11), e);	assertEquals("error", 0.5, -0.00740507103557 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, -0.00198722160097 / m.getElement(0, 10), e);	assertEquals("error", 0.5, -0.00427500002732 / m.getElement(1, 10), e);	assertEquals("error", 0.5, -0.00968143216061 / m.getElement(2, 10), e);	assertEquals("error", 0.5, -0.00335333397732 / m.getElement(3, 10), e);	assertEquals("error", 0.5, -0.00740507103557 / m.getElement(5, 10), e);	assertEquals("error", 0.5, 0.00229785481302 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.0101814034819 / m.getElement(0, 12), e);	assertEquals("error", 1, 0.000208599843387 / m.getElement(1, 12), e);	assertEquals("error", 1, 0.00458625338426 / m.getElement(2, 12), e);	assertEquals("error", 1, -0.00227330601776 / m.getElement(3, 12), e);	assertEquals("error", 1, 0.00429756736475 / m.getElement(5, 12), e);	assertEquals("error", 1, -0.00402125813535 / m.getElement(4, 12), e);
		assertEquals("error", 1, 0.00292830671228 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.0145289059608 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.0113395952681 / m.getElement(2, 13), e);	assertEquals("error", 1, -0.00050730206969 / m.getElement(3, 13), e);	assertEquals("error", 1, -0.00207159337883 / m.getElement(5, 13), e);	assertEquals("error", 1, 0.00974439684488 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.00697485804808 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.00294122303313 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.0338569835695 / m.getElement(2, 14), e);	assertEquals("error", 1, -0.00635090941228 / m.getElement(3, 14), e);	assertEquals("error", 1, -0.0184759463192 / m.getElement(5, 14), e);	assertEquals("error", 1, -0.027283537575 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, -0.00666001540489 / m.getElement(0, 15), e);	assertEquals("error", 0.5, -0.00489401145682 / m.getElement(1, 15), e);	assertEquals("error", 0.5, -0.0107376187994 / m.getElement(2, 15), e);	assertEquals("error", 0.5, 0.0105340207364 / m.getElement(3, 15), e);	assertEquals("error", 0.5, -0.00621452584477 / m.getElement(5, 15), e);	assertEquals("error", 0.5, -0.00773059843096 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, -0.00350879189339 / m.getElement(0, 17), e);	assertEquals("error", 0.5, -0.00987795263697 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.0262823055773 / m.getElement(2, 17), e);	assertEquals("error", 0.5, -0.00621452584477 / m.getElement(3, 17), e);	assertEquals("error", 0.5, 0.00113176004445 / m.getElement(5, 17), e);	assertEquals("error", 0.5, -0.0131100228557 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, -0.0143787046492 / m.getElement(0, 16), e);	assertEquals("error", 0.5, -0.000613049668933 / m.getElement(1, 16), e);	assertEquals("error", 0.5, -0.0376409840888 / m.getElement(2, 16), e);	assertEquals("error", 0.5, -0.00773059843096 / m.getElement(3, 16), e);	assertEquals("error", 0.5, -0.0131100228557 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.00709244371746 / m.getElement(4, 16), e);
		assertEquals("error", 1, -0.00353647457027 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.000343749204131 / m.getElement(1, 18), e);	assertEquals("error", 1, -0.00560138402255 / m.getElement(2, 18), e);	assertEquals("error", 1, -0.00359939370351 / m.getElement(3, 18), e);	assertEquals("error", 1, -0.00212779991952 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.00818993391559 / m.getElement(4, 18), e);
		assertEquals("error", 1, 0.00451831069729 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.00717951024355 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.00352777361842 / m.getElement(2, 19), e);	assertEquals("error", 1, 0.0013308733547 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.00124563665709 / m.getElement(5, 19), e);	assertEquals("error", 1, 0.00575217634214 / m.getElement(4, 19), e);
		assertEquals("error", 1, -0.00486586823662 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.000598770497072 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.000279348028628 / m.getElement(2, 20), e);	assertEquals("error", 1, -0.00186842297919 / m.getElement(3, 20), e);	assertEquals("error", 1, -0.00303788956428 / m.getElement(5, 20), e);	assertEquals("error", 1, -0.0075731963848 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, -0.00558674883167 / m.getElement(0, 21), e);	assertEquals("error", 0.5, -0.000656481773456 / m.getElement(1, 21), e);	assertEquals("error", 0.5, -0.00385577810735 / m.getElement(2, 21), e);	assertEquals("error", 0.5, 0.00326375996296 / m.getElement(3, 21), e);	assertEquals("error", 0.5, -0.00165789251912 / m.getElement(5, 21), e);	assertEquals("error", 0.5, -0.00502940764909 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.00401096255196 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.000637525975351 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.00492105219672 / m.getElement(2, 23), e);	assertEquals("error", 0.5, -0.00165789251912 / m.getElement(3, 23), e);	assertEquals("error", 0.5, 0.00340651761547 / m.getElement(5, 23), e);	assertEquals("error", 0.5, -0.00493057220727 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, -0.0129991176798 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.000942992577881 / m.getElement(1, 22), e);	assertEquals("error", 0.5, -0.0123823801491 / m.getElement(2, 22), e);	assertEquals("error", 0.5, -0.00502940764909 / m.getElement(3, 22), e);	assertEquals("error", 0.5, -0.00493057220727 / m.getElement(5, 22), e);	assertEquals("error", 0.5, -0.00835212140076 / m.getElement(4, 22), e);
		assertEquals("error", 1, -0.00568749432427 / m.getElement(0, 24), e);	assertEquals("error", 1, -0.00710941261549 / m.getElement(1, 24), e);	assertEquals("error", 1, -0.00117582677887 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.0131513594222 / m.getElement(3, 24), e);	assertEquals("error", 1, -0.00289174160372 / m.getElement(5, 24), e);	assertEquals("error", 1, -0.00567585477998 / m.getElement(4, 24), e);
		assertEquals("error", 1, -0.0058900431641 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.000183756664079 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.00170254627013 / m.getElement(2, 25), e);	assertEquals("error", 1, -0.0095914253865 / m.getElement(3, 25), e);	assertEquals("error", 1, -0.00521563914305 / m.getElement(5, 25), e);	assertEquals("error", 1, -0.00245954021077 / m.getElement(4, 25), e);
		assertEquals("error", 1, 0.00585376704942 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.00410767810677 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.0117876346608 / m.getElement(2, 26), e);	assertEquals("error", 1, 0.00722188021031 / m.getElement(3, 26), e);	assertEquals("error", 1, 0.00077508728968 / m.getElement(5, 26), e);	assertEquals("error", 1, 0.000633184215391 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, -0.0206074802587 / m.getElement(0, 27), e);	assertEquals("error", 0.5, -0.017047546223 / m.getElement(1, 27), e);	assertEquals("error", 0.5, -0.000234240626189 / m.getElement(2, 27), e);	assertEquals("error", 0.5, -0.0109543586957 / m.getElement(3, 27), e);	assertEquals("error", 0.5, -0.00801264720625 / m.getElement(5, 27), e);	assertEquals("error", 0.5, -0.00831907646657 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, -0.00641411787233 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.00873801541165 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.00274728897892 / m.getElement(2, 29), e);	assertEquals("error", 0.5, -0.00801264720625 / m.getElement(3, 29), e);	assertEquals("error", 0.5, 0.00406445113779 / m.getElement(5, 29), e);	assertEquals("error", 0.5, -0.00426663250715 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, -0.00927985799559 / m.getElement(0, 28), e);	assertEquals("error", 0.5, -0.00606354342638 / m.getElement(1, 28), e);	assertEquals("error", 0.5, -0.00297081900022 / m.getElement(2, 28), e);	assertEquals("error", 0.5, -0.00831907646657 / m.getElement(3, 28), e);	assertEquals("error", 0.5, -0.00426663250715 / m.getElement(5, 28), e);	assertEquals("error", 0.5, 0.00393171572168 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.0176452623392 / m.getElement(0, 30), e);	assertEquals("error", 1, 0.0161274584904 / m.getElement(1, 30), e);	assertEquals("error", 1, 0.000992438559599 / m.getElement(2, 30), e);	assertEquals("error", 1, -0.010049168406 / m.getElement(3, 30), e);	assertEquals("error", 1, 0.0115125068871 / m.getElement(5, 30), e);	assertEquals("error", 1, -0.00400503728817 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.0047838558408 / m.getElement(0, 31), e);	assertEquals("error", 1, -0.0576478612964 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.00906674119735 / m.getElement(2, 31), e);	assertEquals("error", 1, -0.0286832985028 / m.getElement(3, 31), e);	assertEquals("error", 1, -0.0388254262042 / m.getElement(5, 31), e);	assertEquals("error", 1, -0.00802282235843 / m.getElement(4, 31), e);
		assertEquals("error", 1, 0.0013797431309 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.0122318777051 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.0231216781093 / m.getElement(2, 32), e);	assertEquals("error", 1, 0.00776851757844 / m.getElement(3, 32), e);	assertEquals("error", 1, -0.00676755699934 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.00648315514029 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, -0.0249240068098 / m.getElement(0, 33), e);	assertEquals("error", 0.5, -0.0435581369066 / m.getElement(1, 33), e);	assertEquals("error", 0.5, -0.00710632082537 / m.getElement(2, 33), e);	assertEquals("error", 0.5, -0.00185188641101 / m.getElement(3, 33), e);	assertEquals("error", 0.5, -0.0217246029115 / m.getElement(5, 33), e);	assertEquals("error", 0.5, -0.0137137280334 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, -0.00485948663749 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.0551974197288 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.0231395505239 / m.getElement(2, 35), e);	assertEquals("error", 0.5, -0.0217246029115 / m.getElement(3, 35), e);	assertEquals("error", 0.5, -0.00553800656076 / m.getElement(5, 35), e);	assertEquals("error", 0.5, -0.0151508762887 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, -0.0128975836074 / m.getElement(0, 34), e);	assertEquals("error", 0.5, -0.0169153686776 / m.getElement(1, 34), e);	assertEquals("error", 0.5, -0.0153757014595 / m.getElement(2, 34), e);	assertEquals("error", 0.5, -0.0137137280334 / m.getElement(3, 34), e);	assertEquals("error", 0.5, -0.0151508762887 / m.getElement(5, 34), e);	assertEquals("error", 0.5, 0.0158303533957 / m.getElement(4, 34), e);
		assertEquals("error", 1, -0.0241416639464 / m.getElement(0, 36), e);	assertEquals("error", 1, 0.00900164813467 / m.getElement(1, 36), e);	assertEquals("error", 1, 0.016660708064 / m.getElement(2, 36), e);	assertEquals("error", 1, -0.0240765129112 / m.getElement(3, 36), e);	assertEquals("error", 1, 0.00755026511124 / m.getElement(5, 36), e);	assertEquals("error", 1, -0.0105219999269 / m.getElement(4, 36), e);
		assertEquals("error", 1, 0.00933049837529 / m.getElement(0, 37), e);	assertEquals("error", 1, -0.00619661587403 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.0000579058716843 / m.getElement(2, 37), e);	assertEquals("error", 1, -0.00662531780752 / m.getElement(3, 37), e);	assertEquals("error", 1, -0.0174584216213 / m.getElement(5, 37), e);	assertEquals("error", 1, 0.00409068161768 / m.getElement(4, 37), e);
		assertEquals("error", 1, 0.0154340997467 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.00149755268618 / m.getElement(1, 38), e);	assertEquals("error", 1, -0.0186490276857 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.000150586223647 / m.getElement(3, 38), e);	assertEquals("error", 1, -0.0272925584232 / m.getElement(5, 38), e);	assertEquals("error", 1, -0.0213244015479 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, -0.0387530911491 / m.getElement(0, 39), e);	assertEquals("error", 0.5, -0.0213018960454 / m.getElement(1, 39), e);	assertEquals("error", 0.5, -0.0145259920142 / m.getElement(2, 39), e);	assertEquals("error", 0.5, 0.01013128013 / m.getElement(3, 39), e);	assertEquals("error", 0.5, -0.0164539933746 / m.getElement(5, 39), e);	assertEquals("error", 0.5, -0.0199855581972 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, -0.0103206665724 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.0353293533049 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.0451634901068 / m.getElement(2, 41), e);	assertEquals("error", 0.5, -0.0164539933746 / m.getElement(3, 41), e);	assertEquals("error", 0.5, -0.00103129049505 / m.getElement(5, 41), e);	assertEquals("error", 0.5, -0.0224633251428 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, -0.0238556300543 / m.getElement(0, 40), e);	assertEquals("error", 0.5, -0.00924294850975 / m.getElement(1, 40), e);	assertEquals("error", 0.5, -0.0346580316754 / m.getElement(2, 40), e);	assertEquals("error", 0.5, -0.0199855581972 / m.getElement(3, 40), e);	assertEquals("error", 0.5, -0.0224633251428 / m.getElement(5, 40), e);	assertEquals("error", 0.5, 0.0153936641181 / m.getElement(4, 40), e);
		assertEquals("error", 1, -0.0662856054517 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00239535595878 / m.getElement(1, 42), e);	assertEquals("error", 1, -0.00508286858739 / m.getElement(2, 42), e);	assertEquals("error", 1, -0.0272342157502 / m.getElement(3, 42), e);	assertEquals("error", 1, -0.00668313242042 / m.getElement(5, 42), e);	assertEquals("error", 1, -0.0281082622563 / m.getElement(4, 42), e);
		assertEquals("error", 1, 0.0191855665587 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.0173173569723 / m.getElement(1, 43), e);	assertEquals("error", 1, -0.000600432980757 / m.getElement(2, 43), e);	assertEquals("error", 1, -0.00390640730802 / m.getElement(3, 43), e);	assertEquals("error", 1, -0.00296656000599 / m.getElement(5, 43), e);	assertEquals("error", 1, 0.00883807365087 / m.getElement(4, 43), e);
		assertEquals("error", 1, 0.0168835302191 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.000214956691739 / m.getElement(1, 44), e);	assertEquals("error", 1, 0.0211927659202 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.00817037094554 / m.getElement(3, 44), e);	assertEquals("error", 1, -0.00159905801023 / m.getElement(5, 44), e);	assertEquals("error", 1, -0.00435342709956 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, -0.0382689447063 / m.getElement(0, 45), e);	assertEquals("error", 0.5, -0.0149411362641 / m.getElement(1, 45), e);	assertEquals("error", 0.5, -0.00286435801055 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.000640373123972 / m.getElement(3, 45), e);	assertEquals("error", 0.5, -0.00864803405234 / m.getElement(5, 45), e);	assertEquals("error", 0.5, -0.0150094133809 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.0120869439047 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.00837037149026 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.00700286949451 / m.getElement(2, 47), e);	assertEquals("error", 0.5, -0.00864803405234 / m.getElement(3, 47), e);	assertEquals("error", 0.5, 0.0147005595007 / m.getElement(5, 47), e);	assertEquals("error", 0.5, -0.00883211958884 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, -0.0394568619577 / m.getElement(0, 46), e);	assertEquals("error", 0.5, -0.00251052605055 / m.getElement(1, 46), e);	assertEquals("error", 0.5, -0.015702026801 / m.getElement(2, 46), e);	assertEquals("error", 0.5, -0.0150094133809 / m.getElement(3, 46), e);	assertEquals("error", 0.5, -0.00883211958884 / m.getElement(5, 46), e);	assertEquals("error", 0.5, -0.00145319134503 / m.getElement(4, 46), e);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC8");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1, 0.00621926309506 / m.getElement(0, 0), e);	assertEquals("error", 1, 0.00126731709423 / m.getElement(1, 0), e);	assertEquals("error", 1, 0.00307608055112 / m.getElement(2, 0), e);	assertEquals("error", 1, -0.00165802557709 / m.getElement(3, 0), e);	assertEquals("error", 1, 0.00357209715064 / m.getElement(5, 0), e);	assertEquals("error", 1, -0.00184251657617 / m.getElement(4, 0), e);
		assertEquals("error", 1, -0.00137577693528 / m.getElement(0, 1), e);	assertEquals("error", 1, 0.0026057116575 / m.getElement(1, 1), e);	assertEquals("error", 1, -0.00409850690728 / m.getElement(2, 1), e);	assertEquals("error", 1, 0.00262842760941 / m.getElement(3, 1), e);	assertEquals("error", 1, -0.00384080403998 / m.getElement(5, 1), e);	assertEquals("error", 1, 0.00235095671239 / m.getElement(4, 1), e);
		assertEquals("error", 1, -0.000516613085397 / m.getElement(0, 2), e);	assertEquals("error", 1, -0.00504810651429 / m.getElement(1, 2), e);	assertEquals("error", 1, -0.00212936895566 / m.getElement(2, 2), e);	assertEquals("error", 1, 0.00270459215745 / m.getElement(3, 2), e);	assertEquals("error", 1, -0.00740295881996 / m.getElement(5, 2), e);	assertEquals("error", 1, 0.00326740865234 / m.getElement(4, 2), e);
		assertEquals("error", 0.5, 0.000107412808195 / m.getElement(0, 3), e);	assertEquals("error", 0.5, 0.00439386599469 / m.getElement(1, 3), e);	assertEquals("error", 0.5, 0.00447003054273 / m.getElement(2, 3), e);	assertEquals("error", 0.5, 0.00152166773539 / m.getElement(3, 3), e);	assertEquals("error", 0.5, 0.00514582517844 / m.getElement(5, 3), e);	assertEquals("error", 0.5, -0.00210643972242 / m.getElement(4, 3), e);
		assertEquals("error", 0.5, -0.00011331088618 / m.getElement(0, 5), e);	assertEquals("error", 0.5, -0.00752621207681 / m.getElement(1, 5), e);	assertEquals("error", 0.5, -0.0110883668568 / m.getElement(2, 5), e);	assertEquals("error", 0.5, 0.00514582517844 / m.getElement(3, 5), e);	assertEquals("error", 0.5, -0.00673674324798 / m.getElement(5, 5), e);	assertEquals("error", 0.5, 0.00542480844498 / m.getElement(4, 5), e);
		assertEquals("error", 0.5, -0.0000286284326402 / m.getElement(0, 4), e);	assertEquals("error", 0.5, 0.00416484485592 / m.getElement(1, 4), e);	assertEquals("error", 0.5, 0.00508129679587 / m.getElement(2, 4), e);	assertEquals("error", 0.5, -0.00210643972242 / m.getElement(3, 4), e);	assertEquals("error", 0.5, 0.00542480844498 / m.getElement(5, 4), e);	assertEquals("error", 0.5, 0.00186727261414 / m.getElement(4, 4), e);
		assertEquals("error", 1, 0.00358407437616 / m.getElement(0, 6), e);	assertEquals("error", 1, -0.00127679819944 / m.getElement(1, 6), e);	assertEquals("error", 1, -0.00107760274249 / m.getElement(2, 6), e);	assertEquals("error", 1, 0.000601901578242 / m.getElement(3, 6), e);	assertEquals("error", 1, -0.000827163145744 / m.getElement(5, 6), e);	assertEquals("error", 1, 0.000397462779885 / m.getElement(4, 6), e);
		assertEquals("error", 1, -0.00120955429831 / m.getElement(0, 7), e);	assertEquals("error", 1, 0.00374202153538 / m.getElement(1, 7), e);	assertEquals("error", 1, -0.000961084999143 / m.getElement(2, 7), e);	assertEquals("error", 1, 0.000293047234291 / m.getElement(3, 7), e);	assertEquals("error", 1, -0.0000894144608578 / m.getElement(5, 7), e);	assertEquals("error", 1, 0.000644718712307 / m.getElement(4, 7), e);
		assertEquals("error", 1, -0.00187079843009 / m.getElement(0, 8), e);	assertEquals("error", 1, -0.00182152458788 / m.getElement(1, 8), e);	assertEquals("error", 1, 0.000891267345806 / m.getElement(2, 8), e);	assertEquals("error", 1, 0.00203424303773 / m.getElement(3, 8), e);	assertEquals("error", 1, -0.00258825451697 / m.getElement(5, 8), e);	assertEquals("error", 1, 0.00250011962054 / m.getElement(4, 8), e);
		assertEquals("error", 0.5, 0.00200906236905 / m.getElement(0, 9), e);	assertEquals("error", 0.5, 0.0017002080251 / m.getElement(1, 9), e);	assertEquals("error", 0.5, 0.00344140382854 / m.getElement(2, 9), e);	assertEquals("error", 0.5, -0.000669466050964 / m.getElement(3, 9), e);	assertEquals("error", 0.5, 0.00326671610457 / m.getElement(5, 9), e);	assertEquals("error", 0.5, -0.00342142613918 / m.getElement(4, 9), e);
		assertEquals("error", 0.5, -0.00251085700903 / m.getElement(0, 11), e);	assertEquals("error", 0.5, -0.00177310832414 / m.getElement(1, 11), e);	assertEquals("error", 0.5, -0.00427194838026 / m.getElement(2, 11), e);	assertEquals("error", 0.5, 0.00326671610457 / m.getElement(3, 11), e);	assertEquals("error", 0.5, -0.00164316561739 / m.getElement(5, 11), e);	assertEquals("error", 0.5, 0.00420241935826 / m.getElement(4, 11), e);
		assertEquals("error", 0.5, 0.00209915645169 / m.getElement(0, 10), e);	assertEquals("error", 0.5, 0.00234641238411 / m.getElement(1, 10), e);	assertEquals("error", 0.5, 0.00420181329234 / m.getElement(2, 10), e);	assertEquals("error", 0.5, -0.00342142613918 / m.getElement(3, 10), e);	assertEquals("error", 0.5, 0.00420241935826 / m.getElement(5, 10), e);	assertEquals("error", 0.5, -0.00179604996032 / m.getElement(4, 10), e);
		assertEquals("error", 1, 0.00405686438078 / m.getElement(0, 12), e);	assertEquals("error", 1, -0.00133278061789 / m.getElement(1, 12), e);	assertEquals("error", 1, -0.00229750774852 / m.getElement(2, 12), e);	assertEquals("error", 1, 0.00156437964608 / m.getElement(3, 12), e);	assertEquals("error", 1, -0.00142696461108 / m.getElement(5, 12), e);	assertEquals("error", 1, 0.00201705527567 / m.getElement(4, 12), e);
		assertEquals("error", 1, 0.000373412891213 / m.getElement(0, 13), e);	assertEquals("error", 1, 0.00588363443961 / m.getElement(1, 13), e);	assertEquals("error", 1, 0.00283977733185 / m.getElement(2, 13), e);	assertEquals("error", 1, -0.00148520431432 / m.getElement(3, 13), e);	assertEquals("error", 1, 0.0021629921527 / m.getElement(5, 13), e);	assertEquals("error", 1, -0.00271650886607 / m.getElement(4, 13), e);
		assertEquals("error", 1, -0.0042555352902 / m.getElement(0, 14), e);	assertEquals("error", 1, -0.000824443718941 / m.getElement(1, 14), e);	assertEquals("error", 1, -0.0044434216679 / m.getElement(2, 14), e);	assertEquals("error", 1, 0.00321438100169 / m.getElement(3, 14), e);	assertEquals("error", 1, -0.00488150387513 / m.getElement(5, 14), e);	assertEquals("error", 1, 0.00732794049675 / m.getElement(4, 14), e);
		assertEquals("error", 0.5, 0.00314657827685 / m.getElement(0, 15), e);	assertEquals("error", 0.5, 0.0000969943164567 / m.getElement(1, 15), e);	assertEquals("error", 0.5, 0.00479657963247 / m.getElement(2, 15), e);	assertEquals("error", 0.5, 0.00147089217895 / m.getElement(3, 15), e);	assertEquals("error", 0.5, 0.00218987114795 / m.getElement(5, 15), e);	assertEquals("error", 0.5, -0.00449542993637 / m.getElement(4, 15), e);
		assertEquals("error", 0.5, -0.00341841892816 / m.getElement(0, 17), e);	assertEquals("error", 0.5, 0.000171537835624 / m.getElement(1, 17), e);	assertEquals("error", 0.5, -0.0068729581922 / m.getElement(2, 17), e);	assertEquals("error", 0.5, 0.00218987114795 / m.getElement(3, 17), e);	assertEquals("error", 0.5, 0.000920295815558 / m.getElement(5, 17), e);	assertEquals("error", 0.5, 0.0056522584838 / m.getElement(4, 17), e);
		assertEquals("error", 0.5, 0.00520132839735 / m.getElement(0, 16), e);	assertEquals("error", 0.5, 0.000467764255609 / m.getElement(1, 16), e);	assertEquals("error", 0.5, 0.0105122136184 / m.getElement(2, 16), e);	assertEquals("error", 0.5, -0.00449542993637 / m.getElement(3, 16), e);	assertEquals("error", 0.5, 0.0056522584838 / m.getElement(5, 16), e);	assertEquals("error", 0.5, -0.00513972657075 / m.getElement(4, 16), e);
		assertEquals("error", 1, 0.0133848042343 / m.getElement(0, 18), e);	assertEquals("error", 1, -0.00101483262519 / m.getElement(1, 18), e);	assertEquals("error", 1, 0.00941192600964 / m.getElement(2, 18), e);	assertEquals("error", 1, -0.000879341343085 / m.getElement(3, 18), e);	assertEquals("error", 1, 0.00534313103546 / m.getElement(5, 18), e);	assertEquals("error", 1, -0.00212863196065 / m.getElement(4, 18), e);
		assertEquals("error", 1, -0.00271965092654 / m.getElement(0, 19), e);	assertEquals("error", 1, 0.0126574698038 / m.getElement(1, 19), e);	assertEquals("error", 1, 0.00318081839385 / m.getElement(2, 19), e);	assertEquals("error", 1, 0.000867806162926 / m.getElement(3, 19), e);	assertEquals("error", 1, 0.00113104755262 / m.getElement(5, 19), e);	assertEquals("error", 1, -0.00057078662705 / m.getElement(4, 19), e);
		assertEquals("error", 1, -0.00174244825912 / m.getElement(0, 20), e);	assertEquals("error", 1, -0.00626873757356 / m.getElement(1, 20), e);	assertEquals("error", 1, -0.0268893490572 / m.getElement(2, 20), e);	assertEquals("error", 1, 0.00734397983676 / m.getElement(3, 20), e);	assertEquals("error", 1, -0.0218239469856 / m.getElement(5, 20), e);	assertEquals("error", 1, 0.0140119992881 / m.getElement(4, 20), e);
		assertEquals("error", 0.5, 0.00264310756058 / m.getElement(0, 21), e);	assertEquals("error", 0.5, 0.00439025506659 / m.getElement(1, 21), e);	assertEquals("error", 0.5, 0.0108664287404 / m.getElement(2, 21), e);	assertEquals("error", 0.5, 0.00528106055097 / m.getElement(3, 21), e);	assertEquals("error", 0.5, 0.00780274124434 / m.getElement(5, 21), e);	assertEquals("error", 0.5, -0.00601870733723 / m.getElement(4, 21), e);
		assertEquals("error", 0.5, -0.00203077731238 / m.getElement(0, 23), e);	assertEquals("error", 0.5, -0.00624286079521 / m.getElement(1, 23), e);	assertEquals("error", 0.5, -0.0291978553335 / m.getElement(2, 23), e);	assertEquals("error", 0.5, 0.00780274124434 / m.getElement(3, 23), e);	assertEquals("error", 0.5, -0.00600531211418 / m.getElement(5, 23), e);	assertEquals("error", 0.5, 0.0127714266169 / m.getElement(4, 23), e);
		assertEquals("error", 0.5, 0.00330584308171 / m.getElement(0, 22), e);	assertEquals("error", 0.5, 0.00486368841531 / m.getElement(1, 22), e);	assertEquals("error", 0.5, 0.0194464743305 / m.getElement(2, 22), e);	assertEquals("error", 0.5, -0.00601870733723 / m.getElement(3, 22), e);	assertEquals("error", 0.5, 0.0127714266169 / m.getElement(5, 22), e);	assertEquals("error", 0.5, 0.00114778907275 / m.getElement(4, 22), e);
		assertEquals("error", 1, 0.0188810253386 / m.getElement(0, 24), e);	assertEquals("error", 1, 0.00289571600238 / m.getElement(1, 24), e);	assertEquals("error", 1, 0.000538235739648 / m.getElement(2, 24), e);	assertEquals("error", 1, -0.00204908646197 / m.getElement(3, 24), e);	assertEquals("error", 1, 0.00429872153022 / m.getElement(5, 24), e);	assertEquals("error", 1, -0.000820681417614 / m.getElement(4, 24), e);
		assertEquals("error", 1, -0.00859262135615 / m.getElement(0, 25), e);	assertEquals("error", 1, -0.0191390546668 / m.getElement(1, 25), e);	assertEquals("error", 1, -0.00833285714692 / m.getElement(2, 25), e);	assertEquals("error", 1, 0.0234650578199 / m.getElement(3, 25), e);	assertEquals("error", 1, -0.0213337760969 / m.getElement(5, 25), e);	assertEquals("error", 1, 0.01132436463 / m.getElement(4, 25), e);
		assertEquals("error", 1, -0.00114732903375 / m.getElement(0, 26), e);	assertEquals("error", 1, 0.00146991543821 / m.getElement(1, 26), e);	assertEquals("error", 1, 0.0134269696848 / m.getElement(2, 26), e);	assertEquals("error", 1, -0.00260542741509 / m.getElement(3, 26), e);	assertEquals("error", 1, -0.00297888125409 / m.getElement(5, 26), e);	assertEquals("error", 1, 0.000569718058325 / m.getElement(4, 26), e);
		assertEquals("error", 0.5, 0.00698735131447 / m.getElement(0, 27), e);	assertEquals("error", 0.5, 0.0325014955963 / m.getElement(1, 27), e);	assertEquals("error", 0.5, 0.00643101036136 / m.getElement(2, 27), e);	assertEquals("error", 0.5, -0.00566462681565 / m.getElement(3, 27), e);	assertEquals("error", 0.5, 0.0195208528255 / m.getElement(5, 27), e);	assertEquals("error", 0.5, -0.0105155152783 / m.getElement(4, 27), e);
		assertEquals("error", 0.5, -0.00531581626605 / m.getElement(0, 29), e);	assertEquals("error", 0.5, -0.0309483138932 / m.getElement(1, 29), e);	assertEquals("error", 0.5, -0.0125934190504 / m.getElement(2, 29), e);	assertEquals("error", 0.5, 0.0195208528255 / m.getElement(3, 29), e);	assertEquals("error", 0.5, -0.0080020083287 / m.getElement(5, 29), e);	assertEquals("error", 0.5, 0.0113180634445 / m.getElement(4, 29), e);
		assertEquals("error", 0.5, 0.00449889370265 / m.getElement(0, 28), e);	assertEquals("error", 0.5, 0.0166439397503 / m.getElement(1, 28), e);	assertEquals("error", 0.5, 0.00588929317858 / m.getElement(2, 28), e);	assertEquals("error", 0.5, -0.0105155152783 / m.getElement(3, 28), e);	assertEquals("error", 0.5, 0.0113180634445 / m.getElement(5, 28), e);	assertEquals("error", 0.5, 0.00708216496605 / m.getElement(4, 28), e);
		assertEquals("error", 1, 0.00273142028968 / m.getElement(0, 30), e);	assertEquals("error", 1, -0.00487264863944 / m.getElement(1, 30), e);	assertEquals("error", 1, -0.00182216417393 / m.getElement(2, 30), e);	assertEquals("error", 1, 0.00517303602955 / m.getElement(3, 30), e);	assertEquals("error", 1, -0.00320394116353 / m.getElement(5, 30), e);	assertEquals("error", 1, 0.0033917412774 / m.getElement(4, 30), e);
		assertEquals("error", 1, -0.00464456854109 / m.getElement(0, 31), e);	assertEquals("error", 1, 0.0034850480882 / m.getElement(1, 31), e);	assertEquals("error", 1, -0.00164485279552 / m.getElement(2, 31), e);	assertEquals("error", 1, 0.0041780980558 / m.getElement(3, 31), e);	assertEquals("error", 1, -0.00247177617828 / m.getElement(5, 31), e);	assertEquals("error", 1, 0.00267288775918 / m.getElement(4, 31), e);
		assertEquals("error", 1, 0.000289589868212 / m.getElement(0, 32), e);	assertEquals("error", 1, 0.000238821148273 / m.getElement(1, 32), e);	assertEquals("error", 1, 0.00623935475561 / m.getElement(2, 32), e);	assertEquals("error", 1, -0.00150349580617 / m.getElement(3, 32), e);	assertEquals("error", 1, 0.000497927058624 / m.getElement(5, 32), e);	assertEquals("error", 1, -0.000726143379387 / m.getElement(4, 32), e);
		assertEquals("error", 0.5, 0.00894297990876 / m.getElement(0, 33), e);	assertEquals("error", 0.5, 0.00794804193501 / m.getElement(1, 33), e);	assertEquals("error", 0.5, 0.00226644807304 / m.getElement(2, 33), e);	assertEquals("error", 0.5, -0.00614477748334 / m.getElement(3, 33), e);	assertEquals("error", 0.5, 0.00662441390739 / m.getElement(5, 33), e);	assertEquals("error", 0.5, -0.00703652122609 / m.getElement(4, 33), e);
		assertEquals("error", 0.5, -0.00569131100545 / m.getElement(0, 35), e);	assertEquals("error", 0.5, -0.00495914602021 / m.getElement(1, 35), e);	assertEquals("error", 0.5, -0.0019894427833 / m.getElement(2, 35), e);	assertEquals("error", 0.5, 0.00662441390739 / m.getElement(3, 35), e);	assertEquals("error", 0.5, 0.000108763367976 / m.getElement(5, 35), e);	assertEquals("error", 0.5, 0.00430529527302 / m.getElement(4, 35), e);
		assertEquals("error", 0.5, 0.00595630791664 / m.getElement(0, 34), e);	assertEquals("error", 0.5, 0.00523745439842 / m.getElement(1, 34), e);	assertEquals("error", 0.5, 0.00183842325985 / m.getElement(2, 34), e);	assertEquals("error", 0.5, -0.00703652122609 / m.getElement(3, 34), e);	assertEquals("error", 0.5, 0.00430529527302 / m.getElement(5, 34), e);	assertEquals("error", 0.5, -0.000191897451379 / m.getElement(4, 34), e);
		assertEquals("error", 1, -0.00765508716166 / m.getElement(0, 36), e);	assertEquals("error", 1, -0.00796518810115 / m.getElement(1, 36), e);	assertEquals("error", 1, -0.00766780415355 / m.getElement(2, 36), e);	assertEquals("error", 1, 0.0179477421633 / m.getElement(3, 36), e);	assertEquals("error", 1, -0.0100397437802 / m.getElement(5, 36), e);	assertEquals("error", 1, 0.0179198850276 / m.getElement(4, 36), e);
		assertEquals("error", 1, -0.0000237367527942 / m.getElement(0, 37), e);	assertEquals("error", 1, 0.0170864550275 / m.getElement(1, 37), e);	assertEquals("error", 1, 0.00000474079346353 / m.getElement(2, 37), e);	assertEquals("error", 1, -0.000998451481457 / m.getElement(3, 37), e);	assertEquals("error", 1, 0.00132941211459 / m.getElement(5, 37), e);	assertEquals("error", 1, -0.00267618525718 / m.getElement(4, 37), e);
		assertEquals("error", 1, -0.00186087126815 / m.getElement(0, 38), e);	assertEquals("error", 1, -0.00212977766949 / m.getElement(1, 38), e);	assertEquals("error", 1, 0.0102112692859 / m.getElement(2, 38), e);	assertEquals("error", 1, 0.000546402688792 / m.getElement(3, 38), e);	assertEquals("error", 1, -0.00391367076899 / m.getElement(5, 38), e);	assertEquals("error", 1, 0.0038138178911 / m.getElement(4, 38), e);
		assertEquals("error", 0.5, 0.0263525360374 / m.getElement(0, 39), e);	assertEquals("error", 0.5, 0.00740634239266 / m.getElement(1, 39), e);	assertEquals("error", 0.5, 0.0089511965629 / m.getElement(2, 39), e);	assertEquals("error", 0.5, -0.00526856538986 / m.getElement(3, 39), e);	assertEquals("error", 0.5, 0.0114301145805 / m.getElement(5, 39), e);	assertEquals("error", 0.5, -0.0193839808764 / m.getElement(4, 39), e);
		assertEquals("error", 0.5, -0.016104215538 / m.getElement(0, 41), e);	assertEquals("error", 0.5, -0.00473505964321 / m.getElement(1, 41), e);	assertEquals("error", 0.5, -0.0099781425268 / m.getElement(2, 41), e);	assertEquals("error", 0.5, 0.0114301145805 / m.getElement(3, 41), e);	assertEquals("error", 0.5, 0.00370732915329 / m.getElement(5, 41), e);	assertEquals("error", 0.5, 0.0134966463111 / m.getElement(4, 41), e);
		assertEquals("error", 0.5, 0.0270749670414 / m.getElement(0, 40), e);	assertEquals("error", 0.5, 0.00647889675667 / m.getElement(1, 40), e);	assertEquals("error", 0.5, 0.012968899905 / m.getElement(2, 40), e);	assertEquals("error", 0.5, -0.0193839808764 / m.getElement(3, 40), e);	assertEquals("error", 0.5, 0.0134966463111 / m.getElement(5, 40), e);	assertEquals("error", 0.5, -0.00826008233926 / m.getElement(4, 40), e);
		assertEquals("error", 1, 0.0266710872504 / m.getElement(0, 42), e);	assertEquals("error", 1, -0.00594767368233 / m.getElement(1, 42), e);	assertEquals("error", 1, 0.00135561835385 / m.getElement(2, 42), e);	assertEquals("error", 1, 0.0148182719969 / m.getElement(3, 42), e);	assertEquals("error", 1, 0.000176077751859 / m.getElement(5, 42), e);	assertEquals("error", 1, 0.0173940509382 / m.getElement(4, 42), e);
		assertEquals("error", 1, -0.00603721580179 / m.getElement(0, 43), e);	assertEquals("error", 1, 0.017449315391 / m.getElement(1, 43), e);	assertEquals("error", 1, 0.0102119121746 / m.getElement(2, 43), e);	assertEquals("error", 1, 0.0184849361111 / m.getElement(3, 43), e);	assertEquals("error", 1, -0.0124769341398 / m.getElement(5, 43), e);	assertEquals("error", 1, -0.00374549206221 / m.getElement(4, 43), e);
		assertEquals("error", 1, -0.0115894487336 / m.getElement(0, 44), e);	assertEquals("error", 1, -0.00264361279336 / m.getElement(1, 44), e);	assertEquals("error", 1, -0.0294699821588 / m.getElement(2, 44), e);	assertEquals("error", 1, 0.00754328276352 / m.getElement(3, 44), e);	assertEquals("error", 1, -0.0343349563705 / m.getElement(5, 44), e);	assertEquals("error", 1, 0.0353707102988 / m.getElement(4, 44), e);
		assertEquals("error", 0.5, 0.0344406058469 / m.getElement(0, 45), e);	assertEquals("error", 0.5, 0.0381072699611 / m.getElement(1, 45), e);	assertEquals("error", 0.5, 0.0271656166135 / m.getElement(2, 45), e);	assertEquals("error", 0.5, 0.00295878107308 / m.getElement(3, 45), e);	assertEquals("error", 0.5, 0.0325383787485 / m.getElement(5, 45), e);	assertEquals("error", 0.5, -0.0343435679664 / m.getElement(4, 45), e);
		assertEquals("error", 0.5, -0.0222274009262 / m.getElement(0, 47), e);	assertEquals("error", 0.5, -0.0348804128178 / m.getElement(1, 47), e);	assertEquals("error", 0.5, -0.0567384350486 / m.getElement(2, 47), e);	assertEquals("error", 0.5, 0.0325383787485 / m.getElement(3, 47), e);	assertEquals("error", 0.5, -0.00073806166687 / m.getElement(5, 47), e);	assertEquals("error", 0.5, 0.0377776951243 / m.getElement(4, 47), e);
		assertEquals("error", 0.5, 0.0409425233848 / m.getElement(0, 46), e);	assertEquals("error", 0.5, 0.0198029803845 / m.getElement(1, 46), e);	assertEquals("error", 0.5, 0.0589191827454 / m.getElement(2, 46), e);	assertEquals("error", 0.5, -0.0343435679664 / m.getElement(3, 46), e);	assertEquals("error", 0.5, 0.0377776951243 / m.getElement(5, 46), e);	assertEquals("error", 0.5, -0.00954592964752 / m.getElement(4, 46), e);

	}

	/**  */
	public void testIntegrationsRelations() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		int iDIV = 6;

		BemElement c = (BemElement) model.getElement("C1");
		BemProblemDriver pd = (BemProblemDriver) c.getProblemDriver();
		BemNode cp = (BemNode) model.getNode("NC4");

		IMatrix mE = c.getAnalysisModel().getDualInternalVariablesOperator(mat.getPs());

		IVector residualStrain1 = new IVector(6);
		residualStrain1.setElement(0, 0.22899);
		residualStrain1.setElement(1, -0.08187);
		residualStrain1.setElement(2, -0.07467);
		residualStrain1.setElement(3, -0.13969);
		residualStrain1.setElement(4, -0.05038);
		residualStrain1.setElement(5, 0.01591);

		IVector residualStress1 = mE.mul(residualStrain1);

		IVector residualStrain2 = new IVector(6);
		residualStrain2.setElement(0, -0.0456);
		residualStrain2.setElement(1, -0.0516);
		residualStrain2.setElement(2, 0.0722);
		residualStrain2.setElement(3, 0.0453);
		residualStrain2.setElement(4, -0.0459);
		residualStrain2.setElement(5, 0.0071);

		IVector residualStress2 = mE.mul(residualStrain2);

		IVector residualStrain3 = new IVector(6);
		residualStrain3.setElement(0, 0.0702);
		residualStrain3.setElement(1, -0.0702);
		residualStrain3.setElement(2, -0.0152);
		residualStrain3.setElement(3, -0.0513);
		residualStrain3.setElement(4, 0.0787);
		residualStrain3.setElement(5, 0.0453);

		IVector residualStress3 = mE.mul(residualStrain3);

		IVector residualStrain = new IVector(c.getIncidence().size() * iDIV);
		residualStrain.add2(residualStrain1, 0);
		residualStrain.add2(residualStrain2, 1 * iDIV);
		residualStrain.add2(residualStrain3, 2 * iDIV);
		residualStrain.add2(residualStrain3, 3 * iDIV);

		IVector residualStress = new IVector(c.getIncidence().size() * iDIV);
		residualStress.add2(residualStress1, 0);
		residualStress.add2(residualStress2, 1 * iDIV);
		residualStress.add2(residualStress3, 2 * iDIV);
		residualStress.add2(residualStress3, 3 * iDIV);

		//-------------------------------------------------------------------------

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		IMatrix mEijk = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		IMatrix mRijk = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		IVector sol1 = mEijk.mul(residualStress);
		IVector sol2 = mRijk.mul(residualStrain);
		compareTwoVectors(sol1, sol2, 1e-8);

		//-------------------------------------------------------------------------

		pd.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		IMatrix mWijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		IMatrix mVijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		IVector sol3 = mWijkl.mul(residualStress);
		IVector sol4 = mVijkl.mul(residualStrain);
		compareTwoVectors(sol3, sol4, 1e-8);

		//-------------------------------------------------------------------------

		pd.setSecondBIE(BemProblemDriver.INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		IMatrix mWeijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		IMatrix mVeijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		IVector sol5 = mWeijkl.mul(residualStress);
		IVector sol6 = mVeijkl.mul(residualStrain);
		compareTwoVectors(sol5, sol6, 1e-8);

	}

	/** @param v1 reference vector.
	 * @param v2 test vector.
	 * @param e tolerance. */
	public static void compareTwoVectors(IVector v1, IVector v2, double e) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		for (int i = 0; i < v1.getSize(); i++) {
			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);
			if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, (d2 - d1) / d1, e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
		}
	}

}