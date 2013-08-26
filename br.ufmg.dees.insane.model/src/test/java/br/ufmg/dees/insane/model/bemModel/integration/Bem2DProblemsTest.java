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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the regular integrations done for 2D problems.
 * (** All reference values based on a C++ BEM code. Error +/- 1e-5 **)
 * @author Filipe Emanuel
 * @since July 2012 */
public class Bem2DProblemsTest extends TestCase {

	private BemModel model = new BemModel();

	private FundamentalSolution fs = new Kelvin2DPlaneStrain();

	private Material mat = new LinearElasticIsotropic();

	/**  */
	@Override
	public void setUp() {

		BemNode n1 = new BemNode(new IPoint3d(5.23, 0.98)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(0.53, 1.79)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(-0.88, -0.93)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(4.79, 4.82)); n4.setLabel("N4"); n4.setInternal(true); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(0.99, 5.07)); n5.setLabel("N5"); n5.setInternal(true); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(3.13, 1.69)); n6.setLabel("N6"); n6.setInternal(true); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(5.19, 3.53)); n7.setLabel("N7"); n7.setInternal(true); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(3.07, 4.85)); n8.setLabel("N8"); n8.setInternal(true); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0.41, 3.51)); n9.setLabel("N9"); n9.setInternal(true); model.add(n9);

		BemNode cp1 = new BemNode(new IPoint3d(-15.0, 15.0)); cp1.setLabel("CP1"); cp1.setInternal(true); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(-2.01, -1.02)); cp2.setLabel("CP2"); cp2.setInternal(true); model.add(cp2);

		AnalysisModel am = new BemPlaneStrain();

		ConstitutiveModel cm = new LinearElasticConstModel();

		mat.setMaterialValues(Material.ELASTICITY, 26710.3);
		mat.setMaterialValues(Material.POISSON, 0.245);

		BemElement e1 = new BemElement(); e1.setLabel("E1"); e1.addNode(n1); e1.addNode(n3); model.add(e1);
		BemElement e2 = new BemElement(); e2.setLabel("E2"); e2.addNode(n1); e2.addNode(n3); e2.addNode(n2); model.add(e2);
		BemElement c1 = new BemElement(); c1.setLabel("C1"); c1.addNode(n2); c1.addNode(n1); c1.addNode(n4); c1.addNode(n5); c1.setInternal(true); model.add(c1);
		BemElement c2 = new BemElement(); c2.setLabel("C2"); c2.addNode(n2); c2.addNode(n1); c2.addNode(n4); c2.addNode(n5); c2.addNode(n6); c2.addNode(n7); c2.addNode(n8); c2.addNode(n9); c2.setInternal(true); model.add(c2);

		e1.setShape(new BL2());
		e2.setShape(new BL3());
		c1.setShape(new BQ4()); c1.setActive(false);
		c2.setShape(new BQ8()); c2.setActive(false);

		BemElement e1d = new BemElement(); e1d.setLabel("E1D"); e1d.addNode(n1); e1d.addNode(n3); model.add(e1d);
		double[] lblN1 = new double[2]; lblN1[0] = 0.8; lblN1[1] = 0.8;
		e1d.setElementValues(BemElement.LAMBDA, lblN1);
		e1d.setShape(new BL2());

		BemElement e2d = new BemElement(); e2d.setLabel("E2D"); e2d.addNode(n1); e2d.addNode(n3); e2d.addNode(n2); model.add(e2d);
		double[] lbqN1 = new double[2]; lbqN1[0] = 0.7; lbqN1[1] = 0.3;
		e2d.setElementValues(BemElement.LAMBDA, lbqN1);
		e2d.setShape(new BL3());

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
	public void testRegularIntegrationIn1D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		IMatrix m;
		BemNode cp;
		BemElement e;

		double diff = 1e-7;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("T", new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("U", new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00009062381532 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000007642361628 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00009031695146 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.000007799405675 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.000007642361628 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00009389421218 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.000007799405675 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00009111106845 / m.getElement(1, 3), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.02054275849 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.007626986254 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.02055263376 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.009396608486 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.01575599578 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0157317715 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.0168763624 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.01941618447 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 16, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00003712066957 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000003773236677 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00001888056346 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000003130706767 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000003773236677 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00005089839694 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000003130706767 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00003322664974 / m.getElement(1, 3), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.01050374145 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.03770032438 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.03845262478 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0707581919 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.03390186434 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00267535836 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.06093965874 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.008860934414 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1D");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.0000906621733 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000007622731122 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00009027859348 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.000007819036181 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.000007622731122 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00009424210515 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.000007819036181 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00009076317548 / m.getElement(1, 3), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.02054152408 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.007405783475 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.02055386817 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.009617811265 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.01561594996 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.01527121988 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.01701640822 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.01987673609 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 16, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00003940068284 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000003853552916 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0000166005502 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000003050390528 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000003853552916 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00005310736534 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000003050390528 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00003101768134 / m.getElement(1, 3), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.007010131031 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.03356809094 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.0419462352 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.07489042534 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.03052214004 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.001902161353 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.06431938304 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.009634131421 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 12, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00005783618978 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000004783928729 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0000308716359 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.000002763372946 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.0001370541266 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00001202570027 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.000004783928729 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00006139892608 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.000002763372946 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00002998639842 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.00001202570027 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0001412273986 / m.getElement(1, 5), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.00475289203 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.00298089327 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.007523494582 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.008242010365 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.02881900564 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.01176247764 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.007515217579 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.002603566563 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.002346697536 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.008418422452 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.02277044307 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.02412596696 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 24, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00003149309979 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000003535918701 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.000002574488948 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000002245828104 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.00005241807974 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0000113773499 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.000003535918701 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00003899576581 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000002245828104 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0000016542705 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.0000113773499 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00005566176948 / m.getElement(1, 5), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, -0.06283999068 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0136699979 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.1543179806 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.08090346137 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.04252162365 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.04122505281 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.03317112615 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0288873839 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.0263285085 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0724186821 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.08799890544 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.03199500542 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2D");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 12, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.0001382817026 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00001164781201 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0002327754599 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.00002044304209 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.0001452952102 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00001251785216 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.00001164781201 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0001440129754 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.00002044304209 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0002313218505 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.00001251785216 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0001427221028 / m.getElement(1, 5), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.01635029407 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.002706065721 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.047386028 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.04372383213 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.02264092981 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.02940630311 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.01630353018 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0132536175 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.02081317028 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.05030796046 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.004484342281 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.02841362198 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, e, cp, 24, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -0.00005591269638 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000008812534263 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00001690432908 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00001626227796 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.000008519665121 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000007915715514 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.000008812534263 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00007076643743 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.00001626227796 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00002962156631 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.000007915715514 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.000007384738946 / m.getElement(1, 5), diff);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.03761514072 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0555163224 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.8116285658 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.4447829499 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.8002873402 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.391840756 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.03527501149 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.01877068343 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.1160237554 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.381485148 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.175590267 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.3887195386 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

	}

	/**  */
	public void testRegularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
		IMatrix m;
		BemNode cp;
		BemElement c;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("E", new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("W", new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -0.000000966805438112 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000229212899764 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, 0.000000949338386197 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000101000280019 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000271315535547 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, 0.000000918546887855 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.0000010600005796 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000327839997184 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, 0.000000859863669998 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000101925783799 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.000000289605918719 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, 0.000000889226402826 / m.getElement(0, 14), 1e-5);

		assertEquals("error", 1.0, 0.000000162010569835 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000369826763071 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, -0.000000862713308966 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000180374397596 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000318258675294 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, -0.000000822231297406 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.000000197681407883 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00000024962051752 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, -0.000000756044786584 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000185605433618 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.000000289688201211 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, -0.000000790565059816 / m.getElement(1, 14), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, 0.000287407618429 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00057842600778 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, 0.0013950022592 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.000125786001313 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.000443864442451 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, 0.00134785563678 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.0000917211191287 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.000294117681718 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, 0.0014051084554 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.0000511076283625 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.00041851187859 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, 0.00146865896488 / m.getElement(0, 14), 1e-5);

		assertEquals("error", 1.0, -0.000858031911274 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.00114905030062 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, 0.000322486377309 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00074946921923 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.00106754766037 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, 0.000200930825595 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.000664825549198 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00105066435004 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, 0.0000703857254435 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.000771508119006 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.00113891236923 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, 0.00016309959472 / m.getElement(1, 14), 1e-5);

		assertEquals("error", 1.0, 0.000974217543257 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000982983386363 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 0.5, -0.000718228959527 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, 0.000968402953498 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000178521857687 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 0.5, -0.00059666683084 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, 0.00104361238109 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.000291110348863 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 0.5, -0.000479471615458 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.00106887811778 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.000236681252383 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 0.5, -0.000595009998798 / m.getElement(2, 14), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -0.00000293154031989 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000361074508656 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, -0.0000035190232878 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000367071137762 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000111556286506 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, -0.0000029230597547 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000233451910221 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000381654567514 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, -0.00000261921036196 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000167755850474 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.000000154284396895 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, -0.00000275995182188 / m.getElement(0, 14), 1e-5);

		assertEquals("error", 1.0, -9.66579969084E-08 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000221513842476 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, -0.00000344422291778 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000553395403633 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000104730501894 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, -0.00000266705895257 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.000000194334537586 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000144366105239 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, -0.00000250935077306 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000346184364468 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.00000244436907313 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, -0.00000286613026107 / m.getElement(1, 14), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, 0.00936566159882 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0105653362514 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, -0.0149700595102 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.000833747498289 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00326714096134 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, -0.0150090988226 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.004199608986 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00544395835294 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, -0.00927639259202 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.00963517184957 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.00833178830841 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, -0.00668593932953 / m.getElement(0, 14), 1e-5);

		assertEquals("error", 1.0, -0.0117179648392 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.0129176394918 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, -0.0111674885747 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00720721026569 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.0113080987253 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, -0.00226925838781 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.0066395097055 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00788385907244 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, -0.00505495625826 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.0070795178473 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.00577613430615 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, -0.0113788338299 / m.getElement(1, 14), 1e-5);

		assertEquals("error", 1.0, -0.00856636022938 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.00476378929392 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 0.5, -0.0111416505453 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.010775901306 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.00196393912873 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 0.5, -0.00523717561352 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.0057652121237 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.00154377578995 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 0.5, -0.00604173402922 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.00226006990547 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.00695296440583 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 0.5, -0.00770565307786 / m.getElement(2, 14), 1e-5);

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, 0.000000333681932463 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000011289734464 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, -0.000000249984836775 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000300678860489 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -8.60237086676E-08 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, -0.00000026031164192 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.000000430385358173 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000011780580203 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, -0.000000387108970901 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000342521226766 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -9.42926122298E-08 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, -0.000000305565656254 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000151853687515 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000403176781294 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 0.5, 0.00000139204800979 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00000136381927378 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, 0.000000409118000454 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 0.5, 0.00000113786762947 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.00000120421738652 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, 0.000000361475105303 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 0.5, 0.00000100405867738 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, -0.00000145051062356 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, 0.000000384587186716 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 0.5, 0.00000133054875725 / m.getElement(0, 30), 1e-5);

		assertEquals("error", 1.0, -6.76656688025E-08 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -5.54903254573E-08 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, 0.000000213950427528 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -5.41392375766E-08 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -8.51295388677E-08 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, 0.000000231750094519 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -7.84400557597E-08 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.000000130064774336 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, 0.000000344934521279 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -6.10769505234E-08 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.000000104074360632 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, 0.000000273183081838 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, 0.000000269684564614 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.00000048846822617 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 0.5, -0.00000124799355373 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, 0.000000252905889714 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, 0.000000344882835151 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 0.5, -0.00000100421427672 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 0.000000223242351878 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.000000304196490512 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 0.5, -0.000000886113958071 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, 0.000000256925625108 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, 0.000000468303245608 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 0.5, -0.000001193397509 / m.getElement(1, 30), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, 0.0000795276046604 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0000534140744286 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, -0.000439302538451 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0000138832957036 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.000124793071875 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, -0.000441743288318 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.0000457669664028 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.000191623485353 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, -0.00060744277764 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.0000336351159722 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.000143325117563 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, -0.000455521676851 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, 0.000221689193667 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.00071081331016 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 0.5, 0.00209918913979 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.0000461078526686 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.000431905032672 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 0.5, 0.00180479770477 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.0000445719815125 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, -0.000397080124322 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 0.5, 0.00166568982659 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, 0.000227480962524 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.000717845996058 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 0.5, 0.0021095147829 / m.getElement(0, 30), 1e-5);

		assertEquals("error", 1.0, 0.000181142354338 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.000314084033427 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, 0.0000223974412848 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.000231353445059 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.000342263221231 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, -0.0000506369062574 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.000331760140815 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.000477616659765 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, -0.0000795937340865 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.000248713550464 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.000358403552055 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, -0.0000644486421798 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00118075608875 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.00166988020524 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 0.5, 0.000331024134352 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.000891172314666 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, 0.00136918520001 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 0.5, 0.000131550779594 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -0.000821412539732 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.00126306464557 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 0.5, 0.000120399421303 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, -0.00118898102828 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, 0.00167934606181 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 0.5, 0.000337496272636 / m.getElement(1, 30), 1e-5);

		assertEquals("error", 1.0, -0.000337160789646 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, 0.000124539190091 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 0.5, 0.000117278214383 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000321110140647 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.0000699962414135 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 0.5, 0.000178073258467 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.000439118832267 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.0000887302112866 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 0.5, 0.000261691813084 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.000328128948689 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.0000629440859828 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 0.5, 0.000196019334014 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, 0.00150378688762 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, -0.000264378117813 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 0.5, -0.000945784699456 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, 0.0013303923261 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -0.000342854599076 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 0.5, -0.000661538673669 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 0.00122809796086 / m.getElement(2, 24), 1e-5);
		assertEquals("error", 1.0, -0.000317192444431 / m.getElement(2, 25), 1e-5);
		assertEquals("error", 0.5, -0.000609246332027 / m.getElement(2, 26), 1e-5);
		assertEquals("error", 1.0, 0.00150999707429 / m.getElement(2, 28), 1e-5);
		assertEquals("error", 1.0, -0.00026202143597 / m.getElement(2, 29), 1e-5);
		assertEquals("error", 0.5, -0.000953413512168 / m.getElement(2, 30), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.integrate(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, 0.000000631956520186 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.000000171143825144 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, 0.000000555517797686 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000298694935909 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000228263811986 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, 0.0000009832191325 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00000104410227815 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.000000130458038126 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, 0.00000124671738844 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000102658575714 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.000000190600117095 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, 0.00000111751228738 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000458745615752 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000933528033253 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 0.5, -0.00000473135142819 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00000342777997932 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, 0.000000708080961733 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 0.5, -0.00000352393270218 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.00000219459870561 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, 6.00014162633E-08 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 0.5, -0.0000030887265703 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, -0.00000275106571698 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.000000177929638154 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 0.5, -0.00000437419744748 / m.getElement(0, 30), 1e-5);

		assertEquals("error", 1.0, 7.27990424661E-08 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000253275878278 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, 0.000000511039674379 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000103979875482 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000838379205377 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, 0.00000100836940936 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 2.36278874878E-08 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000802565020438 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, 0.00000122209372897 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000180783022486 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.0000004519744942 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, 0.00000104698646767 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000047508864308 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000240000277468 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 0.5, -0.00000447571850366 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.000000381613918259 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000174101201525 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 0.5, -0.00000331814013293 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 9.93539298721E-08 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, -0.00000225289175118 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 0.5, -0.00000310003966895 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, 0.000000495431274058 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, -0.00000378484935086 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 0.5, -0.00000451399138938 / m.getElement(1, 30), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, 0.000979645731122 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.000374165973823 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.5, 0.0014889859383 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00519822595345 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00440601649282 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 0.5, 0.00246627084501 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00275498077917 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.00307535593153 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 0.5, 0.00440195410516 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00225685127587 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.00307781826655 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 0.5, 0.00493299922855 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, 0.00707582547974 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.0105058141615 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 0.5, -0.0208633343967 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, 0.00446672164096 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.00676482406607 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 0.5, -0.0136685826166 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, 0.00844949909967 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, -0.00825216679418 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 0.5, -0.00881565589333 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, 0.0160425465393 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.0139090190051 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 0.5, -0.0114455624197 / m.getElement(0, 30), 1e-5);

		assertEquals("error", 1.0, 0.000207569479269 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.000813049236568 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 0.5, -0.000559655316594 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.00364487406986 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00285266460923 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 0.5, 0.00444236942144 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00338316735242 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00370354250477 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 0.5, 0.00340757813761 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.00386659047328 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.00468755746395 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 0.5, 0.00217365284829 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.0138012934831 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.0172312821649 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 0.5, -0.00942349592952 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.00897280482746 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, 0.0112709072526 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 0.5, -0.00589953555254 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -0.00806257301048 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.007865240705 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 0.5, -0.00958957448034 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, -0.0118591592174 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, 0.00972563168331 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 0.5, -0.019036793873 / m.getElement(1, 30), 1e-5);

		assertEquals("error", 1.0, 0.00126129993598 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000787341318912 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 0.5, -0.000083298247277 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, 0.000773653979732 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.00274975255616 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 0.5, 0.00402544528134 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, 0.00248861870568 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.00149424273813 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 0.5, 0.00322926164197 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.00319186946972 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.000432523089462 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 0.5, 0.00347220436991 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -0.0134430609667 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, -0.0020032224996 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 0.5, -0.0121535538223 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -0.00887439366516 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -0.0011053466011 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 0.5, -0.00786881444676 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, -0.00430637445178 / m.getElement(2, 24), 1e-5);
		assertEquals("error", 1.0, -0.00508029303879 / m.getElement(2, 25), 1e-5);
		assertEquals("error", 0.5, -0.00815736990233 / m.getElement(2, 26), 1e-5);
		assertEquals("error", 1.0, -0.00397738512801 / m.getElement(2, 28), 1e-5);
		assertEquals("error", 1.0, -0.0115686165813 / m.getElement(2, 29), 1e-5);
		assertEquals("error", 0.5, -0.0128840891113 / m.getElement(2, 30), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn1D() {

		IMatrix m;
		BemNode cp;
		BemElement e;

		double diff = 1e-6;

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(0).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.0000029996871 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00002876482405 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.000009925605881 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00004169011703 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(1).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00002876482405 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.0000029996871 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00004169011703 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000009925605881 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(0).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.00001249332792 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000003643190252 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00001840045608 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000001601794954 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.00004215020913 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000003912861841 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.000003643190252 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.000004889113494 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000001601794954 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00002372873119 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.000003912861841 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00006426702082 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(1).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00002847986595 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.00000436556287 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.00001068790365 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0000004565331169 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.00004573661135 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.000008801097762 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.00000436556287 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00003556936851 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.0000004565331169 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.00001838565405 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.000008801097762 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00003778574671 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(2).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00001381768179 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000001436124895 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0000069035123 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000003415356084 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.00002033707384 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.000005337260045 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.000001436124895 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00002480445848 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000003415356084 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000003645720858 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.000005337260045 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.000003197152071 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1D");

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(0).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.00002117758754 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00002629052139 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.000008252294556 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00003921581412 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(1).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00002629052094 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.00002117758754 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00003921581412 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.000004478074504 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.000008252294556 / m.getElement(1, 3), diff);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2D");

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(0).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.00001908949224 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000003431278559 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00008738171395 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00001178000006 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.00006345253635 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00001048782102 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.000003431278559 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0000005502249533 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.00001178000006 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0001177418333 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.00001048782102 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0000785037487 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(1).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.00003847920368 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000002608242775 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00001001301182 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0000142648506 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.00003893593261 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000006524369939 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.000002608242775 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00005380167368 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.0000142648506 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.00001283263758 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.000006524369939 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00001487429984 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) e.getIncidence().get(2).getNode();

		m = BemIntegrator.createInstance(FundamentalSolution.U, e).integrate(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.0000325649216 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0000007482669926 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.00005293758428 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00001791755958 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, 0.00008511838591 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00001134933534 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.0000007482669926 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00004971114461 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.00001791755958 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00004546354312 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.00001134933534 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00006992166042 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		IMatrix m;
		BemNode cp;
		BemElement c;

		double diff = 1e-2;
		// Values bellow were evaluated using 8 Gauss points for integration.
		// If 8 are used, tolerance 'e' can be made equal to 1E-6.

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0000163559332307 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.00000535796872939 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.00000903601821797 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0000113684981882 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00000491789942242 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00000292610996405 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0000062322487257 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00000189631271763 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.00000448037858022 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0000046482090987 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.000000273100601393 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.00000603765305344 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, 0.00000155413597431 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000870775006447 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0000109233316598 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000000450375234543 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00000122197537744 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.00000463151639748 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.000000349599009648 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00000244072891219 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000452257294137 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.00000206077480133 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00000753123600125 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00000620377570344 / m.getElement(1, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00000794311809181 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00000271262221564 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.00000523511364939 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0000110378639697 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00000212868253486 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0000111993164258 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.00000258711470109 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.000000663041638964 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.00000540036020397 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0000035913426743 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.000000413908126377 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.0000043277692524 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, -0.000000766436101491 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000225214078517 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.00000503056285594 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.00000206894419758 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.000011031610314 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0000110603997854 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.00000280760434051 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00000835205721161 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.00000547454759336 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.000000241244205013 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00000332759766631 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00000428994105731 / m.getElement(1, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00000521300241495 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0000011112069396 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.00000508442992191 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00000304204924327 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.000000174581231 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.00000592373520432 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.0000127914727032 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.00000362616538856 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0000102761254356 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0000100931897601 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.00000395004447837 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.000004491269391 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, -0.000000350529005767 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00000402182576486 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.00000496105891116 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00000410544576411 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0000108801242991 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.00000493645575663 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.0000038132162501 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.0000133305199054 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.00000994208367527 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.000000367345107558 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.00000241835209053 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00000514421961516 / m.getElement(1, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N5");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0000024795366083 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000000437857830982 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.00000577493926596 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.00000417239856614 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.000000432480852977 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.00000518161379578 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00000900626709669 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00000316402145087 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.00000546914004325 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0000109115322625 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.00000263096075476 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.0000106133343595 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, -0.00000423067849393 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0000109894401595 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.00000475674567738 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000000654269145943 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00000459638874896 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0000051040639969 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.000000513596694043 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.00000283385642926 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000548479318167 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00000363519381474 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0000132600274159 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00000962753235969 / m.getElement(1, 14), diff);

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.00000205835573909 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000000631185411276 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.00000212306932018 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00000206376338008 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000000165588991735 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.00000311467492749 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.00000309136621305 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.00000084224823938 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0000024257247161 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.00000348787321909 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.0000010210946844 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.00000273040777165 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.0000166752762068 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.00000616488285625 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.00000856171350321 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.00000940255779359 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.00000321556862641 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.00000593537082321 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.00000577508216135 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.000000945611690588 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00000621481648405 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.00000801666292447 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, 0.000000935880769774 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.0000105318419665 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.00000145081100403 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000386495532898 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.00000148158634853 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000000071310412794 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00000222343296053 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.00000264445348513 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.000000206081178161 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.00000198385734514 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.0000024873283687 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.000000305497176188 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.00000133252190154 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00000263070491108 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.000000453362455769 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.00000502380182793 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.00000939462102543 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.000000589011841463 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.00000302243594753 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.00000594360161127 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, 0.000000719489009477 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.00000540358940908 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.00000620389851613 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.00000455200528745 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.000014741094161 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.00000954645359649 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.000000606574509004 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.000000649154236088 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.00000248191252717 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.000000420829272844 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00000043837857589 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0000020224730194 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00000185470106715 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 1.05777112496E-08 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.00000271781301218 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00000157990821234 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.000000115225891896 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.00000206175442408 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.0000102869791074 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.00000192128316169 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.0000108005792685 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.00000361826295642 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.000000848292125255 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.00000787937270461 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.00000319239871188 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.000000302257064699 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00000536392345729 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.00000632645884101 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0000011819262258 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.00000666847118835 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.000000812479804719 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00000303783091632 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.00000250812522147 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.00000184495500577 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00000445738983071 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.00000171034313627 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.000000511143032963 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.00000269229214955 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000271944804111 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.000000496015593266 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.00000222378077054 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00000205307832759 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, 0.000000604638237747 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.00000830882489762 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.0000104632275031 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.00000468877512155 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.0000131785173617 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.00000746054523636 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, 0.00000149343023486 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.00000612554994744 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.00000547571806728 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 8.88249506681E-08 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.00000465335611743 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.00000643399950847 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.00000270576851249 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000000696448071576 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.0000023852742608 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.00000388863079226 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00000100482189285 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00000303838857957 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.000000727173014028 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.000000151956413149 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.000000283885737944 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00000266425212573 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.000000354059801949 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.00000355786004977 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.00000752371147418 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.000000895192684926 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.00000944754956806 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.000007794275285 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.00000158074672474 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.0000114497884877 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.0000136659747116 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.00000482310111441 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.00000806652031723 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.0000112890427725 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0000037543243258 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.00000761395552879 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.000000921181406393 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000315468126106 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.00000227813414978 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.000000623729363716 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00000100736494104 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.00000326434618374 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.000000487209017885 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.000000624553220229 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000145341272201 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.000000532500328109 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00000329552521913 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00000306593079502 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.00000287100125818 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.0000111921415514 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.00000891761454231 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00000659590503586 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0000187857112571 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.00000761771222231 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.00000059865512752 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.00000645195244781 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.00000826781960298 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.000000152822231204 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.00000488714860558 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.00000740001376691 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N5");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00000316738532291 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00000068643686024 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.00000292726531987 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00000215581949756 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000000455524023158 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0000022571650356 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.00000276537096589 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.000000388145374179 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.00000347916773925 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00000063359360016 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.000000572700937639 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.00000116253387473 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.00000635252472867 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.000000380286171239 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.0000089111921743 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.0000087667074934 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.00000249639866188 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.00000723669754134 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.0000114250805716 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.00000353860787356 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.00000863918027113 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.00000646916872152 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, 0.00000101158644488 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.0000113530785038 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.000000432710230771 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0000012523534718 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.00000298633978548 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.000000801586394029 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00000286776285642 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0000020615800615 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.000000574840803466 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.0000033133101502 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.00000313108074688 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00000118238180856 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.000002766364588 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.000000482555917632 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.00000249333190827 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.0000101970501627 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.0000084609689481 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 5.72211226099E-08 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.00000479249142514 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.00000678611735341 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.00000062878665112 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.00000688926761847 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.00000813646445392 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.00000671699485775 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0000189232695788 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.00000706777555289 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N6");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00000483672080557 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00000210431108031 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.00000267190132155 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.00000571817800296 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00000233017915802 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.00000339143041115 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.000000664582153962 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.000000517769165107 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.00000378396934257 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00000030759431612 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.000000270688394615 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.00000341115313149 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.00000279352661244 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.00000173822119414 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.0000192751647225 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.00000502575088759 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.00000108605704687 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.0000106476919482 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.000000138968025973 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.000000239305035175 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00000733715566762 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.000004756698445 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.000000574979189162 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.0000110169430819 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.00000256173262096 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00000609703501922 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.00000194072684631 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00000218698745187 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00000595519024677 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.00000268538775949 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.0000019073448393 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.00000575180872374 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.000000300428367879 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00000181948413391 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0000053527622867 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.000000216053157877 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, 0.00000651047670429 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.0000239285921052 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.000000175955329795 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.00000464872523003 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.0000149814043835 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.00000474623481537 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, 0.00000538155185716 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.0000139729966752 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.000000799297508052 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.0000041126299159 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.000014332606378 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.00000561560519938 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N7");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.00000537467236774 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.00000201742588851 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.000000200265124124 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0000064662320019 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.00000308125434923 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.00000188866971807 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00000646858553153 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00000287463735402 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.00000223133529486 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00000589421178832 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.00000232363127399 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.000000698029199135 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.0000183619553345 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.00000663940275373 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.00000656407585226 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.0000242276837956 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.00000764180454893 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.00000198125493494 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.0000156394331936 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.00000619718682917 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00000253086272048 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.0000168151327943 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.00000738484401166 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.000000861139474843 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.000000553231657659 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000106221623873 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.00000295261546801 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00000185650295082 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00000438635468742 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.00000192984001894 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.000000971935022384 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00000313573351483 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000244581534015 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -8.64249516857E-08 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.000000326711692287 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00000296222811486 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.000000349337103205 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.00000501932466253 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.0000107145721453 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00000221417671125 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.00000504817689609 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.0000169118010025 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.000000715131118796 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.000000511389565783 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.00000778104063183 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -7.09896245732E-08 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.000000700639744709 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.00000657568153905 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N8");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.000000471899566453 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.000000681962944453 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.00000366705801095 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.000000407675626212 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.000000364412584156 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00000376598767677 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00000329046315765 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00000149098976846 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.00000420428914232 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.00000327077543748 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.00000159849255591 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.00000431471778325 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.000000839122626081 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.000000289966948948 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.0000111384312177 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.00000429932849073 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.000000531930455457 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.0000124536703384 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.00000299769700457 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.00000134963316728 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.0000159987821544 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.00000741536466812 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.00000194192890746 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.0000126710500514 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.00000186706380969 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00000560534477463 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.000000992939121687 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0000016269284828 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.00000526982549126 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.00000150740591519 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.00000234998284165 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00000677737186394 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00000117293652337 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.0000023216230879 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00000680444937173 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.000000877141906025 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.00000753466386457 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.0000201482777612 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.000000522998808375 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00000448428751005 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0000159258219507 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.00000504529604775 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0000045805375787 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.000018481799915 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.00000109014761144 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.00000384607041856 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0000150033306036 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.00000616090246372 / m.getElement(1, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		m = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00000561223319589 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00000295470943239 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.00000266094774268 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00000523769330234 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00000212604809758 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -3.06737115875E-08 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.00000617380970138 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.00000255425840409 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.000000230120308258 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.00000570608712376 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.00000285178829946 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.00000283357801358 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.0000183182692585 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.00000716019340426 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.00000569458205709 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.0000149017126814 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.00000667502100049 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.000000765040436085 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.0000148717177598 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.00000607459186224 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00000263739707446 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.0000266771161258 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, 0.00000887159291185 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.00000106724120896 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.00000145838527626 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00000424098109037 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.000000979467903763 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.000000289797930703 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.000000506275463905 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0000024804070585 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -8.65086045132E-08 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -1.05006258308E-08 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.00000280409694777 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.000000777273343776 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00000321639147921 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00000137369329338 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, 0.000000623449193923 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.00000280208426331 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.00000935813457607 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.000000128581696214 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.000000301344075089 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.00000550370884091 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.000000568484260738 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.000000829059494229 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.00000694860431942 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.00000145381548015 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.00000315678092578 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.0000174875640029 / m.getElement(1, 30), diff);

	}

	/**  */
	public void testStronglySingularIntegrationIn1D() {

		IMatrix m;
		BemNode cp;
		BemElement e;

		double diff = 1e-6;

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,                    m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0, -0.638562081735  / m.getElement(0, 1),  diff);
		assertEquals("error", 0.0,                    m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0, -0.0537543185224 / m.getElement(0, 3),  diff);
		assertEquals("error", 1.0,  0.638562081735  / m.getElement(1, 0),  diff);
		assertEquals("error", 0.0,                    m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0,  0.0537543185224 / m.getElement(1, 2),  diff);
		assertEquals("error", 0.0,                    m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,                    m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0,  0.0537543185224 / m.getElement(0, 1), diff);
		assertEquals("error", 0.0,                    m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0,  0.638562081735  / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.0537543185224 / m.getElement(1, 0), diff);
		assertEquals("error", 0.0,                    m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0, -0.638562081735  / m.getElement(1, 2), diff);
		assertEquals("error", 0.0,                    m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		e = (BemElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.00839406645632 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.591843352647 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0546453787766 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.000954821965291 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.113280435867 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0713234988031 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, 0.602379569604 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00360167974494 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.014952868232 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0126903011392 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, 0.0877384487311 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0265449213218 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0635021395469 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0207657308423 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, 0.000959375460882 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.619270816424 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.112045469845 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0207551326992 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.0318329859042 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0249086987116 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, -0.613444965472 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0392100727213 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.165440607742 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.181515289808 / m.getElement(1, 5), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemIntegrator.createInstance(FundamentalSolution.T, e).integrate(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0316356607637 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0706258654173 / m.getElement(0, 1), diff);
		assertEquals("error", 1.0, -0.0383551710577 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0896796235501 / m.getElement(0, 3), diff);
		assertEquals("error", 1.0, -0.191762248026 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0371928023194 / m.getElement(0, 5), diff);
		assertEquals("error", 1.0, -0.0548330571681 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.000135397567096 / m.getElement(1, 1), diff);
		assertEquals("error", 1.0, 0.0251537412588 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0553411204925 / m.getElement(1, 3), diff);
		assertEquals("error", 1.0, -0.0741463323722 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0851350765477 / m.getElement(1, 5), diff);

	}

	/**  */
	public void testStronglySingularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		IMatrix m;
		BemNode cp;
		BemElement c;

		double diff = 1e-0;
		// Values bellow were evaluated using 8 Gauss points for integration.
		// If 8 are used, tolerance 'e' can be made equal to 1E-6.

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0394732439307 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0205651331556 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.0202518470311 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0927249671701 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0437133713353 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0513785031051 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00665721286999 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.0050919301508 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.0392692205144 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0439700688976 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.0264395343018 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.045385502205 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, 0.00239851692075 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0165095938543 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0137775740615 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00337620113346 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0523877969683 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0117339511033 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.0163803224649 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.0281294654857 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.0167305086513 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00959647165084 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00793406294504 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.0911659477871 / m.getElement(1, 14), diff);

		assertEquals("error", 1.0, -0.0119146388635 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.0054403658938 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.0114818250382 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, -0.035915951824 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.00372860017772 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.0201685851009 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.0255492868688 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.00301057500568 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.0107361263078 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.011930396957 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, -0.057710842539 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, -0.0180180029763 / m.getElement(2, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0219368961716 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.00212018337998 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0744572356474 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.00506078887567 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.00828427092697 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.0444129439132 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.0568406408403 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.026808911082 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.019457485807 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0157392951623 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.0158894841085 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.0246701545008 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, -0.0252338480472 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0492909275989 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.0170500672578 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0113813419174 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0146048239687 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.034259243923 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.0020451037837 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.0320768335419 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.083776149111 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.0160337832922 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0161839722384 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.0236475006836 / m.getElement(1, 14), diff);

		assertEquals("error", 1.0, 0.0520379464356 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.00536922195394 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, -0.0136770157136 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.0251382578933 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.0149845579031 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, -0.0098328064222 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.00583475474792 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, 0.0584839085561 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.0123819036492 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, 0.0128323289806 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.0118096751634 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, -0.0159616337003 / m.getElement(2, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.00969506779677 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0124671317278 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.0372678537632 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0568307411609 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0122662344331 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0304419222115 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0118053751489 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0117847043388 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.0158166432218 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0695352912852 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.0287799821205 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.0773749646671 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, -0.0151304872694 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0179025512004 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0282298326965 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.03055064458 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0751151513079 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0772470612976 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.0117648441486 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.0117441733385 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.0115555981134 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.010377079626 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0511323887907 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.0242791984946 / m.getElement(1, 14), diff);

		assertEquals("error", 1.0, -0.0212209205805 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.0121828995139 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, -0.0137988094986 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, -0.00405812125178 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.0508632603379 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.00914220507346 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.00911044409472 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.00484939898624 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.0117747742437 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.0524696946924 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.000626071479968 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.00920145124723 / m.getElement(2, 14), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N5");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.0659354991136 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0137177812328 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0242317709599 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0210991147182 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0182943488435 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.0303551559654 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0383148868386 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00816573329174 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0866757820915 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.00759215248922 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.00469018353855 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.0229975906516 / m.getElement(0, 14), diff);

		assertEquals("error", 1.0, 0.0364521830056 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0886699008863 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.0783712292247 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0155995737875 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0127948079128 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0334524356768 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.0208011005082 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.0509502540551 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.0262087824761 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.00190201729183 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.000999951658831 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00970149323831 / m.getElement(1, 14), diff);

		assertEquals("error", 1.0, -0.000905964085309 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, 0.0532334941795 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.0113672008864 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.0147222960131 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.0178195757245 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, -0.0169469613155 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.0590190637724 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.00144793584297 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.00631768360823 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, 0.0149863150986 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.00169021768528 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.00329610041519 / m.getElement(2, 14), diff);

		// --------------------------------------------------------

		c = (BemElement) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.119994232794 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0400805866826 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0969103884345 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.00889063614806 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0126233575079 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.0459346563558 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.00312960348767 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.00541507289382 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0239457176497 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0159501539734 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.0115505989297 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.0397962818717 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.086891400015 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.0264842292024 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.164428401002 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.013953479645 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.00302014972013 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.0602753644705 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.0247276748146 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.0225020001957 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.0452276813204 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.123149017228 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0347061946141 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.0958520524849 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.0366991909543 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.116612837066 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.0972945317826 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0162096976379 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0199424189978 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0279792585682 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.00761091604875 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00989638545491 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.0198604394502 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.00732357545624 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00292402041248 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.0306467804905 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.0315540329509 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.0919612037634 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.0656308332403 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.0193281465611 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0363017759262 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.0236133243273 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0203636069343 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.0181379323154 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.0490441790683 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.050268282015 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.138711104629 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.168371241184 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, 0.0493301829813 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, 0.0497143263294 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.00169069786413 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.0278257471994 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.00987034941181 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.0144165275729 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.0132132091602 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, 0.0091279309607 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.00651299447129 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, 0.022537731593 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.0133882302118 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.00943708719295 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, -0.108063888613 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, -0.00926632085083 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.00253490187424 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, -0.0397226357151 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, -0.00306059557185 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, -0.0111741481406 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, -0.0221310755251 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, -0.0259475732731 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, -0.021432803565 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, -0.0311173455361 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, -0.103636534235 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, 0.00778104370048 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0363234168718 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0258226011269 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.0199926079381 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.102686569328 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0476548808247 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00524930851739 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0273270271699 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0153595570054 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.0145161683526 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0133214774028 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.00931023998555 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.0118888876086 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.0739814790711 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.0727834994575 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.136445382878 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.10088154958 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.0312992068019 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.0204372421923 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.0353721820442 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.0236092548322 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.019891154328 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.0222211424493 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0229824687252 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.0426864474752 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.0157335820779 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.00523276633308 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0415453815739 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.0052187022476 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0602503907514 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0828056664535 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.00386139939635 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.00810607076815 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.0361036054875 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.00545630599643 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00144506857919 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.0203048604874 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.0716324994367 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.0704345198231 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.120621003697 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.0355544166511 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.105136759429 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.133096400388 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0123076188835 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.000544691671491 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.0480051880813 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.0237139390687 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0244752653447 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.0359868791566 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, -0.00491580050764 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.0264685741434 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.0207780916024 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.0163241603505 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.0612321975856 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.0212180892885 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.00211432376173 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.0237017608967 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.00961047820087 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.00400141932509 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, -0.0124173922039 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.00738327299099 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, 0.073464118167 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, 0.057639738986 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.0722079994471 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, -0.01717850024 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, 0.0954806579561 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, 0.00212760492458 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, 0.00325655043775 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, 0.031370584191 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, -0.0179584368578 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, 0.0234114824504 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, 0.0167119141318 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, -0.023348203897 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.00953910325756 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.00393926451196 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0310869602361 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0326968140353 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0207745543815 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, 0.0580002749768 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.157822188354 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0369827801377 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.197098076922 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0180135124602 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.0137800027794 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.0606131395736 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.0556518808043 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.0315573649334 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.0713108017824 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.213472628777 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.0462749048068 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.153935648823 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.0676321327283 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.028177849122 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.19543139502 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.0124585052257 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.00370361898122 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.091576145498 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.0014409727142 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00704081145979 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.0315985791281 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.00931983432199 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00260242533181 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0355807520933 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.079117827756 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.199957235972 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.0976730111224 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.00971251308612 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.00547900340535 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.0422141178259 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.00840773203787 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.015686783833 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.0929958113481 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.114366045674 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.281563769644 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.10827803229 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0097292076763 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.0491834912826 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.0933966636746 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.0192319343958 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0353940586027 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.0429853267838 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, 0.0157290030919 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, 0.0162406219839 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.00124914589888 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.0350729233446 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.0126534004611 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.0150471943518 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.124879160351 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, 0.0254540945516 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.0210675238091 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, 0.0354204615107 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.0170214397631 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.0117462579328 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, -0.0310556815654 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, -0.0527406911312 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.0199825484856 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, -0.0896932969503 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, -0.0440356804175 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, 0.0340455704336 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, -0.12466852064 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, -0.0226337892943 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, 0.00922432072283 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, -0.058608584789 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, -0.0100177660748 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, -0.0114677766885 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N5");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0322588437423 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0202491814739 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, -0.0422300031733 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.0138366400989 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0069181188181 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0234237758405 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0222683833229 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0162001964007 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.0486336293795 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.146997198043 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.0427795419651 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.124428092066 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.0570909177517 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.0341387582071 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.0542410904307 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.00850225228772 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.015066628915 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.0717539647452 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.00683931060321 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.00892408731977 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.173080791984 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.187145871244 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.043244904942 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.108722376867 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.00871048635329 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.00329917591513 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0301739064706 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.000270912097325 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.00664760918348 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0259546814181 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.0103699775931 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.00430179067084 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.0381538997694 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.0573511472075 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.161568803285 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.0624141634782 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.0120866833506 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.010865476194 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.0791820428079 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.0213735790079 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0279379556352 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.03804019357 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0240693127752 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.0398327106982 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.0878338727995 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.0950128862105 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.238913852512 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.0894225219155 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, -0.0244910453105 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.0124349486079 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.0144798339136 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, -0.0113260538121 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.0138569593897 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.00359451545771 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.027370684738 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.0168909551279 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.0132850869969 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.0786517394578 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, -0.0166378108699 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, -0.0072858026212 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, 0.0215524227872 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, 0.0464933751644 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.0231127207788 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, 0.044854395958 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, 0.0111406247828 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, -0.0182201039615 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, 0.109156699112 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, 0.0239097799276 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, -0.0164967000475 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, 0.0601768766655 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, 0.0408770217137 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, 0.0258839906343 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N6");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0633480156874 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0212221996187 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0673714403089 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.117926939253 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0543089134987 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0479009821184 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0443871362557 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0166794981926 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0126621997686 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.0449811013535 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.016216104586 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.00376876730573 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.018553914817 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.0116677619227 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.0407301245107 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.0995139115877 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.0435639417509 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, -0.0598037542158 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, 0.0906288160663 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, -0.0268502448263 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.00353534184212 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.110927246114 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0532374777471 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, 0.0457292618272 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.019251623663 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0613774397318 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.011073212242 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00681428771576 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0704323134696 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0191998008269 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.00994156582879 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.0376492038919 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.00466802313481 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.0114208530926 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0401858498601 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00472342000201 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, 0.00505165423998 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.00183449865429 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.00593663583722 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, 0.0101919116217 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.0661418814585 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.0506029656613 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, 0.0344272059729 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, -0.098205777213 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.00729097289987 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, 0.00218994676223 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.0598797151291 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.0488656461754 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, 0.048152500434 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.00814572763296 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.000985287977841 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, -0.0314612902968 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.00276010900529 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.0237473128915 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.0107036264933 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.00662659641009 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.00336896618192 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.00400265721632 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.00448953009142 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.00239762574672 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, 0.0292967682254 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, -0.00549672044802 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, 0.00835970808135 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, -0.0327541078459 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, -0.0235533192914 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, -0.0166860150646 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, -0.00445547145127 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, 0.00637084329072 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, 0.00378848057331 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, 0.0225535093666 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, 0.0256898937148 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, -0.0255237654924 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N7");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.0520543840139 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0183391690944 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.000952451414348 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0911339585387 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0235295432651 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.0155762695846 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.0810982220651 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.0385552985129 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0275567865114 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0572148300914 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.0198372848624 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, 0.00520095933443 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.113535614932 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.0328458047784 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.0794076465939 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.0671487397137 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.0320767110886 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.00203739565471 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.127234383804 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.0410071863951 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, 0.0508375596715 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.137861029329 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, 0.0617534063466 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.00885697241928 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.0140538805341 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0477690954536 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.0206048634846 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0414237184684 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.109028133742 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0630735884109 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.00231927509603 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.0448621986482 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.0769987779632 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, 0.0160744742792 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.0534520195081 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, 0.00328492934438 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.0446796990949 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.125369509249 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.0651223619576 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00161994386502 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0366919724902 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, -0.0245474147115 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0418385522917 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.1280657497 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, 0.0011778298519 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.0113696039702 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0874772269529 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.0118800937274 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, -0.00432909073589 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, 0.0153233213343 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, -0.00214264428014 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.00369294562427 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.043804373202 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.00894708760165 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.00194067321512 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, 0.0513826646669 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.0181180117084 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, 0.00312191660812 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.00120588661807 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, -0.00188140529164 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, -0.0439977944988 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, -0.0297125098625 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.00591694715824 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, 0.00755235032363 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, -0.0190324600426 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, 0.0152283836118 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, 0.0380937892383 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, -0.0115659405813 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, -0.000415682948288 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, -0.00377639121334 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, -0.00679951252149 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, 0.0251919011882 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N8");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, -0.0589322150219 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, 0.0225296824148 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0124433116307 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, -0.062278720045 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, 0.0260758265855 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00103410372148 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, -0.0896873732473 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, 0.0388338001295 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, 0.0587053319113 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, -0.123666115538 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, 0.0594477480412 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.0398746246274 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, 0.154121648258 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, -0.0527479349342 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, -0.0119595744293 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, 0.155256094496 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, -0.0777407770594 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.0598803112909 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.0370597138512 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.0147811091304 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.0112636629361 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, 0.128242830383 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, -0.0648417578626 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.0920697621694 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, -0.0124452998941 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, 0.0488478325013 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, -0.0140495608124 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, -0.00870734556193 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, 0.0449102390215 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, 0.0167301294938 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, -0.010025515219 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, 0.0608790883368 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, 0.00341742650924 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00225225210307 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, 0.0664706196001 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.00226213737777 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, 0.0446503386516 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, -0.146024051976 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, -0.00199937629244 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00326527599258 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, -0.0742500414443 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.0562059377106 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.00662382481695 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.0289024295377 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.00127771023232 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.0039270019118 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, -0.0594740706085 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, -0.0493111648495 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, 0.0128368426802 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, -0.0136560297628 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, 0.00504219126033 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, -0.0048796300357 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, 0.0128846031796 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, 0.00868424051177 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, 0.0434852560983 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.0118026493038 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, 0.0144041424552 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.0295511179361 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, 0.0080613693135 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, 0.028597747969 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, -0.00853963150243 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, 0.00142056663437 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, -0.00404879814132 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, 0.0314391802855 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, 0.0277648067053 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, -0.040503026526 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, -0.00819102650988 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, 0.00179492619396 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, 0.00407864215674 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, -0.0574314350498 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, -0.0146728377298 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, -0.0343843798872 / m.getElement(2, 30), diff);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		m = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		assertEquals("error", 1.0, 0.0944086227732 / m.getElement(0, 0), diff);
		assertEquals("error", 1.0, -0.0314414567424 / m.getElement(0, 1), diff);
		assertEquals("error", 0.5, 0.0315943764625 / m.getElement(0, 2), diff);
		assertEquals("error", 1.0, 0.0528081987596 / m.getElement(0, 4), diff);
		assertEquals("error", 1.0, -0.0200273671619 / m.getElement(0, 5), diff);
		assertEquals("error", 0.5, -0.00349989752985 / m.getElement(0, 6), diff);
		assertEquals("error", 1.0, 0.0573712688533 / m.getElement(0, 8), diff);
		assertEquals("error", 1.0, -0.0217333317596 / m.getElement(0, 9), diff);
		assertEquals("error", 0.5, -0.000186538995945 / m.getElement(0, 10), diff);
		assertEquals("error", 1.0, 0.0849564727357 / m.getElement(0, 12), diff);
		assertEquals("error", 1.0, -0.0456352553026 / m.getElement(0, 13), diff);
		assertEquals("error", 0.5, -0.040376097041 / m.getElement(0, 14), diff);
		assertEquals("error", 1.0, -0.12321168512 / m.getElement(0, 16), diff);
		assertEquals("error", 1.0, 0.0400221023604 / m.getElement(0, 17), diff);
		assertEquals("error", 0.5, 0.0793406181014 / m.getElement(0, 18), diff);
		assertEquals("error", 1.0, -0.120707993843 / m.getElement(0, 20), diff);
		assertEquals("error", 1.0, 0.0558970342196 / m.getElement(0, 21), diff);
		assertEquals("error", 0.5, 0.00850091378581 / m.getElement(0, 22), diff);
		assertEquals("error", 1.0, -0.121154907998 / m.getElement(0, 24), diff);
		assertEquals("error", 1.0, 0.0426845242981 / m.getElement(0, 25), diff);
		assertEquals("error", 0.5, -0.0479424987717 / m.getElement(0, 26), diff);
		assertEquals("error", 1.0, -0.103520613274 / m.getElement(0, 28), diff);
		assertEquals("error", 1.0, 0.0413143640511 / m.getElement(0, 29), diff);
		assertEquals("error", 0.5, -0.00321892092027 / m.getElement(0, 30), diff);

		assertEquals("error", 1.0, 0.0290564086598 / m.getElement(1, 0), diff);
		assertEquals("error", 1.0, -0.0920235746907 / m.getElement(1, 1), diff);
		assertEquals("error", 0.5, 0.084191191537 / m.getElement(1, 2), diff);
		assertEquals("error", 1.0, 0.0114679416282 / m.getElement(1, 4), diff);
		assertEquals("error", 1.0, -0.0442487732259 / m.getElement(1, 5), diff);
		assertEquals("error", 0.5, -0.0130160854729 / m.getElement(1, 6), diff);
		assertEquals("error", 1.0, 0.0125070391736 / m.getElement(1, 8), diff);
		assertEquals("error", 1.0, -0.0481449762674 / m.getElement(1, 9), diff);
		assertEquals("error", 0.5, -0.000115145620922 / m.getElement(1, 10), diff);
		assertEquals("error", 1.0, -0.00785604639624 / m.getElement(1, 12), diff);
		assertEquals("error", 1.0, -0.0314651710369 / m.getElement(1, 13), diff);
		assertEquals("error", 0.5, -0.0847254066831 / m.getElement(1, 14), diff);
		assertEquals("error", 1.0, -0.0399051438208 / m.getElement(1, 16), diff);
		assertEquals("error", 1.0, 0.123094726581 / m.getElement(1, 17), diff);
		assertEquals("error", 0.5, 0.0368838748376 / m.getElement(1, 18), diff);
		assertEquals("error", 1.0, -0.00637231914395 / m.getElement(1, 20), diff);
		assertEquals("error", 1.0, 0.0711832787672 / m.getElement(1, 21), diff);
		assertEquals("error", 0.5, 0.00497351516422 / m.getElement(1, 22), diff);
		assertEquals("error", 1.0, -0.0327085894525 / m.getElement(1, 24), diff);
		assertEquals("error", 1.0, 0.111178973152 / m.getElement(1, 25), diff);
		assertEquals("error", 0.5, -0.00455983384908 / m.getElement(1, 26), diff);
		assertEquals("error", 1.0, -0.0184524244182 / m.getElement(1, 28), diff);
		assertEquals("error", 1.0, 0.0806586736413 / m.getElement(1, 29), diff);
		assertEquals("error", 0.5, 0.0033551890648 / m.getElement(1, 30), diff);

		assertEquals("error", 1.0, 0.0032269123026 / m.getElement(2, 0), diff);
		assertEquals("error", 1.0, 0.0558237273771 / m.getElement(2, 1), diff);
		assertEquals("error", 0.5, -0.00119252404127 / m.getElement(2, 2), diff);
		assertEquals("error", 1.0, 0.000546518305815 / m.getElement(2, 4), diff);
		assertEquals("error", 1.0, -0.00896966963719 / m.getElement(2, 5), diff);
		assertEquals("error", 0.5, -0.00427971276686 / m.getElement(2, 6), diff);
		assertEquals("error", 1.0, -0.000112626264813 / m.getElement(2, 8), diff);
		assertEquals("error", 1.0, -0.0000412328897894 / m.getElement(2, 9), diff);
		assertEquals("error", 0.5, -0.00461314629298 / m.getElement(2, 10), diff);
		assertEquals("error", 1.0, -0.00972622862862 / m.getElement(2, 12), diff);
		assertEquals("error", 1.0, -0.0540755382707 / m.getElement(2, 13), diff);
		assertEquals("error", 0.5, -0.0267456508494 / m.getElement(2, 14), diff);
		assertEquals("error", 1.0, 0.0508656173313 / m.getElement(2, 16), diff);
		assertEquals("error", 1.0, 0.00840887406756 / m.getElement(2, 17), diff);
		assertEquals("error", 0.5, 0.0000584792698019 / m.getElement(2, 18), diff);
		assertEquals("error", 1.0, 0.00519967869305 / m.getElement(2, 20), diff);
		assertEquals("error", 1.0, 0.00167228007146 / m.getElement(2, 21), diff);
		assertEquals("error", 0.5, 0.0247623575378 / m.getElement(2, 22), diff);
		assertEquals("error", 1.0, -0.0350794272796 / m.getElement(2, 24), diff);
		assertEquals("error", 1.0, 0.00830323764302 / m.getElement(2, 25), diff);
		assertEquals("error", 0.5, 0.00498796742281 / m.getElement(2, 26), diff);
		assertEquals("error", 1.0, -0.00325230661568 / m.getElement(2, 28), diff);
		assertEquals("error", 1.0, 0.00332180336939 / m.getElement(2, 29), diff);
		assertEquals("error", 0.5, 0.0114309698164 / m.getElement(2, 30), diff);

	}

	/**  */
	public void testIntegrationsRelations() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();

		BemElement c = (BemElement) model.getElement("C1");
		BemProblemDriver pd = (BemProblemDriver) c.getProblemDriver();
		BemNode cp = (BemNode) model.getNode("CP1");

		int iDIV = c.getAnalysisModel().getNumberOfInternalVariables();

		IMatrix mE = c.getAnalysisModel().getDualInternalVariablesOperator(mat.getPs());

		IVector residualStrain1 = new IVector(4);
		residualStrain1.setElement(0, 0.0084);
		residualStrain1.setElement(1, -0.0084);
		residualStrain1.setElement(2, 0.38);
		residualStrain1.setElement(3, 0.0);

		IVector residualStress1 = mE.mul(residualStrain1);

		IVector residualStrain2 = new IVector(4);
		residualStrain2.setElement(0, 0.045);
		residualStrain2.setElement(1, -0.045);
		residualStrain2.setElement(2, 0.007);
		residualStrain2.setElement(3, 0.0);

		IVector residualStress2 = mE.mul(residualStrain2);

		IVector residualStrain3 = new IVector(4);
		residualStrain3.setElement(0, 0.0702);
		residualStrain3.setElement(1, -0.0702);
		residualStrain3.setElement(2, -0.015);
		residualStrain3.setElement(3, 0.0);

		IVector residualStress3 = mE.mul(residualStrain3);

		IVector residualStrain = new IVector(c.getIncidence().size() * iDIV);
		residualStrain.add2(residualStrain1, 0);
		residualStrain.add2(residualStrain2, 1 * iDIV);
		residualStrain.add2(residualStrain3, 2 * iDIV);

		IVector residualStress = new IVector(c.getIncidence().size() * iDIV);
		residualStress.add2(residualStress1, 0);
		residualStress.add2(residualStress2, 1 * iDIV);
		residualStress.add2(residualStress3, 2 * iDIV);

		//---------------------------------------------------------------------------------------------------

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

		//---------------------------------------------------------------------------------------------------

		c = (BemElement) model.getElement("C2");
		cp = (BemNode) model.getNode("CP1");

		residualStrain.setSize(c.getIncidence().size() * iDIV);
		residualStrain.add2(residualStrain3.scale2(-1), 2 * iDIV);
		residualStrain.add2(residualStrain1, 4 * iDIV);
		residualStrain.add2(residualStrain1, 5 * iDIV);
		residualStrain.add2(residualStrain3, 6 * iDIV);
		residualStrain.add2(residualStrain2, 7 * iDIV);

		residualStress.setSize(c.getIncidence().size() * iDIV);
		residualStress.add2(residualStress3.scale2(-1), 2 * iDIV);
		residualStress.add2(residualStress1, 4 * iDIV);
		residualStress.add2(residualStress1, 5 * iDIV);
		residualStress.add2(residualStress3, 6 * iDIV);
		residualStress.add2(residualStress2, 7 * iDIV);

		//---------------------------------------------------------------------------------------------------

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		mEijk = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.FIRST_BIE);
		mRijk = coefficients.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL);

		sol1 = mEijk.mul(residualStress);
		sol2 = mRijk.mul(residualStrain);
		compareTwoVectors(sol1, sol2, 1e-8);

		//-------------------------------------------------------------------------

		pd.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		mWijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		mVijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		sol3 = mWijkl.mul(residualStress);
		sol4 = mVijkl.mul(residualStrain);
		compareTwoVectors(sol3, sol4, 1e-8);

		//-------------------------------------------------------------------------

		pd.setSecondBIE(BemProblemDriver.INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

		c.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		mWeijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		c.setFieldLabel(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
		c.getC(cp, coefficients, BemElement.SECOND_BIE);
		mVeijkl = coefficients.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL);

		sol5 = mWeijkl.mul(residualStress);
		sol6 = mVeijkl.mul(residualStrain);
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