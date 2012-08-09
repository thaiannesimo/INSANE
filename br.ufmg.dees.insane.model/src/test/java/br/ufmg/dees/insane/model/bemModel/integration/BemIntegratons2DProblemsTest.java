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
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the regular integrations done for 2D problems.
 * (** All reference values based on a C++ BEM code. Error +/- 1e-5 **)
 * @author Filipe Emanuel
 * @since July 2012
 */

public class BemIntegratons2DProblemsTest extends TestCase {

	private BemModel model = new BemModel();
	
	private FundamentalSolution fs = new Kelvin2DPlaneStrain();
	
	private Material mat = new LinearElasticIsotropic();

	/**  */
	public void setUp() {

		BemNode n1 = new BemNode(new IPoint3d(5.23, 0.98)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(0.53, 1.79)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(-0.88, -0.93)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(4.79, 4.82)); n4.setLabel("N4"); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(0.99, 5.07)); n5.setLabel("N5"); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(3.13, 1.69)); n6.setLabel("N6"); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(5.19, 3.53)); n7.setLabel("N7"); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(3.07, 4.85)); n8.setLabel("N8"); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0.41, 3.51)); n9.setLabel("N9"); model.add(n9);

		BemNode cp1 = new BemNode(new IPoint3d(-15.0, 15.0)); cp1.setLabel("CP1"); model.add(cp1);
		BemNode cp2 = new BemNode(new IPoint3d(-2.01, -1.02)); cp2.setLabel("CP2"); model.add(cp2);		

		AnalysisModel am = new BemPlaneStrain();

		ConstitutiveModel cm = new LinearElasticConstModel();
		
		mat.setMaterialValues(Material.ELASTICITY, 26710.3);
		mat.setMaterialValues(Material.POISSON, 0.245);

		Element e1 = new BemBoundaryElement(); e1.setLabel("E1"); e1.addNode(n1); e1.addNode(n3); model.add(e1);
		Element e2 = new BemBoundaryElement(); e2.setLabel("E2"); e2.addNode(n1); e2.addNode(n3); e2.addNode(n2); model.add(e2);
		Element c1 = new BemDomainCell(); c1.setLabel("C1"); c1.addNode(n2); c1.addNode(n1); c1.addNode(n4); c1.addNode(n5); model.add(c1);
		Element c2 = new BemDomainCell(); c2.setLabel("C2"); c2.addNode(n2); c2.addNode(n1); c2.addNode(n4); c2.addNode(n5); c2.addNode(n6); c2.addNode(n7); c2.addNode(n8); c2.addNode(n9); model.add(c2);			

		e1.setShape(new L2());
		e2.setShape(new L3type2());
		c1.setShape(new Q4());
		c2.setShape(new Q8type2());

		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(mat);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
		}

	}

	/**  */
	public void testRegularIntegrationIn1D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("T", new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("U", new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -9.06238e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -7.64236e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -9.0317e-005  / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -7.79941e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -7.64236e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -9.38942e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -7.79941e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -9.11111e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0,  0.0205428    / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00762699   / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.0205526    / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00939661   / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.015756     / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  0.0157318    / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0168764    / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.0194162    / m.getElement(1, 3), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -3.71207e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  3.77324e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -1.88806e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  3.13071e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  3.77324e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -5.08984e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  3.13071e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -3.32267e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0, 0.010504      / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0377002     / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.038451      / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.070759      / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.033902     / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  0.00267542   / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0609388    / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.00886045   / m.getElement(1, 3), 1e-5);		

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -2.61758e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -4.77839e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -2.57732e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -1.58781e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -4.77839e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -3.15557e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -1.58781e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -1.86306e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0,  0.128376     / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0251956    / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.109926     / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0311177    / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0801162    / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  0.121        / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0237854    / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.238608     / m.getElement(1, 3), 1e-5);

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -5.78363e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -4.78393e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -3.08719e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -2.76339e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000137054  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -1.20256e-005 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -4.78393e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -6.1399e-005  / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -2.76339e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -2.99866e-005 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -1.20256e-005 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.000141227  / m.getElement(1, 5), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0,  0.00475289   / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  0.00298089   / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.00752349   / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00824201   / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  0.028819     / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0117625    / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00751522   / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  0.00260357   / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0023467    / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.00841842   / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0227704    / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0,  0.024126     / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get("U");

		assertEquals("error", 1.0, -3.14929e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  3.53549e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  2.5689e-006  / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  2.24231e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -5.24183e-005 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  1.13791e-005 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  3.53549e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -3.89962e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  2.24231e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  1.65508e-006 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  1.13791e-005 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -5.566e-005   / m.getElement(1, 5), 1e-5);

		m = coefficients.get("T");

		assertEquals("error", 1.0, -0.0627813    / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0136886    / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.154096     / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  0.080354     / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0427402    / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  0.0413193    / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.0331781    / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0289293    / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  0.0258503    / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.0723753    / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0879521    / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0318269    / m.getElement(1, 5), 1e-5);

	}

	/**  */
	public void testRegularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
		IMatrix m;
		BemNode cp;
		BemDomainCell c;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("E", new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("W", new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -9.66805e-007 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  2.29213e-007 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0,  9.49338e-007 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  1.62011e-007 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  3.69827e-007 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0, -8.62713e-007 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0, -1.01e-006    / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0,  2.71316e-007 / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0,  9.18547e-007 / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0,  1.80374e-007 / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0,  3.18259e-007 / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0, -8.22231e-007 / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0, -1.06e-006    / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0,  3.2784e-007  / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0,  8.59864e-007 / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0,  1.97681e-007 / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0,  2.49621e-007 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0, -7.56045e-007 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0, -1.01926e-006 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0,  2.89606e-007 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0,  8.89226e-007 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  1.85605e-007 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  2.89688e-007 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -7.90565e-007 / m.getElement(1, 11), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0,  0.000287408  / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0, -0.000578426  / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0,  0.001395     / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0, -0.000858032  / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  0.00114905   / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  0.000322486  / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0,  0.000974218  / m.getElement(2,  0), 1e-5);
		assertEquals("error", 1.0, -9.82983e-05  / m.getElement(2,  1), 1e-5);
		assertEquals("error", 1.0, -0.000718229  / m.getElement(2,  2), 1e-5);
		assertEquals("error", 1.0,  0.000125786  / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0, -0.000443864  / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0,  0.00134786   / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0, -0.000749469  / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0,  0.00106755   / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0,  0.000200931  / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0,  0.000968403  / m.getElement(2,  3), 1e-5);
		assertEquals("error", 1.0, -0.000178522  / m.getElement(2,  4), 1e-5);
		assertEquals("error", 1.0, -0.000596667  / m.getElement(2,  5), 1e-5);
		assertEquals("error", 1.0, -9.17211e-005 / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0, -0.000294118  / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0,  0.00140511   / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0, -0.000664826  / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0,  0.00105066   / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0,  7.03857e-005 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0,  0.00104361   / m.getElement(2,  6), 1e-5);
		assertEquals("error", 1.0, -0.00029111   / m.getElement(2,  7), 1e-5);
		assertEquals("error", 1.0, -0.000479472  / m.getElement(2,  8), 1e-5);
		assertEquals("error", 1.0,  5.11076e-005 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -0.000418512  / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0,  0.00146866   / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.000771508  / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  0.00113891   / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0,  0.0001631    / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0,  0.00106888   / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0, -0.000236681  / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.00059501   / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -3.67071e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  1.11556e-006 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -2.92306e-006 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -5.53395e-007 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -1.04731e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -2.66706e-006 / m.getElement(1, 5), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0,  0.00963517 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -0.00833179 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00668594 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.00707952 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  0.00577613 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.0113788  / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.00226007 / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0, -0.00695296 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.00770565 / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0,  3.33682e-007 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0, -1.12897e-007 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -2.49985e-007 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0, -6.76657e-008 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0, -5.54903e-008 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  2.1395e-007  / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0,  3.00679e-007 / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0, -8.60237e-008 / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0, -2.60312e-007 / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0, -5.41392e-008 / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0, -8.51295e-008 / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0,  2.3175e-007  / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0,  4.30385e-007 / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0, -1.17806e-007 / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0, -3.87109e-007 / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0, -7.84401e-008 / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0, -1.30065e-007 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0,  3.44935e-007 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0,  3.42521e-007 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -9.42926e-008 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -3.05566e-007 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -6.1077e-008  / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0, -1.04074e-007 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0,  2.73183e-007 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -1.51854e-006 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0,  4.03177e-007 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0,  1.39205e-006 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0,  2.69685e-007 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0,  4.88468e-007 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -1.24799e-006 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -1.36382e-006 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0,  4.09118e-007 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0,  1.13787e-006 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0,  2.52906e-007 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0,  3.44883e-007 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -1.00421e-006 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -1.20422e-006 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0,  3.61475e-007 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0,  1.00406e-006 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0,  2.23242e-007 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0,  3.04196e-007 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, -8.86114e-007 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -1.45051e-006 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0,  3.84587e-007 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0,  1.33055e-006 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0,  2.56926e-007 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0,  4.68303e-007 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -1.1934e-006  / m.getElement(1, 23), 1e-5);	

		m = coefficients.get("W");

		assertEquals("error", 1.0,  7.95276e-005 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  5.34141e-005 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -0.000439303  / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  0.000181142  / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0, -0.000314084  / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  2.23974e-005 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0, -0.000337161  / m.getElement(2,  0), 1e-5);
		assertEquals("error", 1.0,  0.000124539  / m.getElement(2,  1), 1e-5);
		assertEquals("error", 1.0,  0.000117278  / m.getElement(2,  2), 1e-5);
		assertEquals("error", 1.0, -1.38833e-005 / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0,  0.000124793  / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0, -0.000441743  / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0,  0.000231353  / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0, -0.000342263  / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0, -5.06369e-005 / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0, -0.00032111   / m.getElement(2,  3), 1e-5);
		assertEquals("error", 1.0,  6.99962e-005 / m.getElement(2,  4), 1e-5);
		assertEquals("error", 1.0,  0.000178073  / m.getElement(2,  5), 1e-5);
		assertEquals("error", 1.0, -4.5767e-005  / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0,  0.000191623  / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0, -0.000607443  / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0,  0.00033176   / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0, -0.000477617  / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0, -7.95937e-005 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0, -0.000439119  / m.getElement(2,  6), 1e-5);
		assertEquals("error", 1.0,  8.87302e-005 / m.getElement(2,  7), 1e-5);
		assertEquals("error", 1.0,  0.000261692  / m.getElement(2,  8), 1e-5);
		assertEquals("error", 1.0, -3.36351e-005 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0,  0.000143325  / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.000455522  / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  0.000248714  / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0, -0.000358404  / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -6.44486e-005 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.000328129  / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0,  6.29441e-005 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0,  0.000196019  / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0,  0.000221689  / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.000710813  / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0,  0.00209919   / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.00118076   / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0,  0.00166988   / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0,  0.000331024  / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0,  0.00150379   / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.000264378  / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.000945785  / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -4.61079e-005 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.000431905  / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0,  0.0018048    / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.000891172  / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0,  0.00136919   / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0,  0.000131551  / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0,  0.00133039   / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, -0.000342855  / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, -0.000661539  / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, -4.4572e-005  / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00039708   / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0,  0.00166569   / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.000821413  / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0,  0.00126306   / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0,  0.000120399  / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0,  0.0012281    / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -0.000317192  / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, -0.000609246  / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0,  0.000227481  / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.000717846  / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0,  0.00210951   / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.00118898   / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0,  0.00167935   / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0,  0.000337496  / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0,  0.00151      / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, -0.000262021  / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, -0.000953414  / m.getElement(2, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP2");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0,  2.98695e-007 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  2.28264e-007 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  9.83219e-007 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -1.0398e-007  / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  8.38379e-007 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0,  1.00837e-006 / m.getElement(1, 5), 1e-5);		

		m = coefficients.get("W");

		assertEquals("error", 1.0,  0.000979646  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.000374166  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.00148899   / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  0.000207569  / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.000813049  / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.000559655  / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  0.0012613    / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000787341  / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -8.32982e-005 / m.getElement(2, 2), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn1D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.00000299968718896 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0000287648242883 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000992560576536 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0000416901172426 / m.getElement(1, 3), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.0000287648242883 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000299968718896 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000416901172426 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000447807449549 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000992560576536 / m.getElement(1, 3), 1e-5);

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, 0.0000124932435172 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000364320090335 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0000184005356615 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000160179581855 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000042149770304 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0000039128252315 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00000364320090335 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000488902063462 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000160179581855 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0000237288604827 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0000039128252315 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0000642664698666 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -0.0000284798411491 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0000043655771778 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.0000106877096391 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000045653670181 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0000457363749205 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000880104323647 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.0000043655771778 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000355693438376 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000045653670181 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.0000183855171218 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000880104323647 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.000037785621233 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);	

		assertEquals("error", 1.0, -0.0000138176795735 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000143613450844 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000690354166392 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.0000034154060198 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.0000203371240497 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000533721422923 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00000143613450844 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000248045180303 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.0000034154060198 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000364577241792 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000533721422923 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.0000031974467505 / m.getElement(1, 5), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -0.0000163559332307 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000535796872939 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000903601821797 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0000113684981882 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000491789942242 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000292610996405 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.0000062322487257 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00000189631271763 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.00000448037858022 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.0000046482090987 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.000000273100601393 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000603765305344 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, 0.00000155413597431 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000870775006447 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0000109233316598 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000450375234543 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.00000122197537744 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000463151639748 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000349599009648 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000244072891219 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.00000452257294137 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00000206077480133 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.00000753123600125 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000620377570344 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, 0.00000521300241495 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0000011112069396 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000508442992191 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000304204924327 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.000000174581231 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000592373520432 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.0000127914727032 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000362616538856 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.0000102761254356 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.0000100931897601 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.00000395004447837 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.000004491269391 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000350529005767 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000402182576486 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000496105891116 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000410544576411 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.0000108801242991 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000493645575663 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.0000038132162501 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.0000133305199054 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.00000994208367527 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000367345107558 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.00000241835209053 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000514421961516 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -0.00000205835573909 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000631185411276 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000212306932018 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000206376338008 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000165588991735 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000311467492749 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000309136621305 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000084224823938 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.0000024257247161 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.00000348787321909 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.0000010210946844 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000273040777165 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.0000166752762068 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.00000616488285625 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, -0.00000856171350321 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000940255779359 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, 0.00000321556862641 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000593537082321 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.00000577508216135 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, 0.000000945611690588 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000621481648405 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000801666292447 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, 0.000000935880769774 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.0000105318419665 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, 0.00000145081100403 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000386495532898 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000148158634853 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000071310412794 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000222343296053 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.00000264445348513 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000206081178161 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00000198385734514 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.0000024873283687 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000305497176188 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.00000133252190154 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000263070491108 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000453362455769 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.00000502380182793 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -0.00000939462102543 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.000000589011841463 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, -0.00000302243594753 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000594360161127 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, 0.000000719489009477 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.00000540358940908 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000620389851613 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, 0.00000455200528745 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, -0.000014741094161 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -0.00000954645359649 / m.getElement(1, 23), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, 0.00000561223319589 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00000295470943239 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000266094774268 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.00000523769330234 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00000212604809758 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -3.06737115875E-08 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000617380970138 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.00000255425840409 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.000000230120308258 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.00000570608712376 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.00000285178829946 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000283357801358 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.0000183182692585 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.00000716019340426 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.00000569458205709 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.0000149017126814 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, 0.00000667502100049 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000765040436085 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.0000148717177598 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, 0.00000607459186224 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000263739707446 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.0000266771161258 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, 0.00000887159291185 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, 0.00000106724120896 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.00000145838527626 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.00000424098109037 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.000000979467903763 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000289797930703 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000506275463905 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.0000024804070585 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -8.65086045132E-08 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -1.05006258308E-08 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.00000280409694777 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000777273343776 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.00000321639147921 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000137369329338 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, 0.000000623449193923 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.00000280208426331 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -0.00000935813457607 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, 0.000000128581696214 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, 0.000000301344075089 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000550370884091 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.000000568484260738 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.000000829059494229 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000694860431942 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000145381548015 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, 0.00000315678092578 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -0.0000174875640029 / m.getElement(1, 23), 1e-5);

	}

	/**  */
	public void testStronglySingularIntegrationIn1D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,                    m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0, -0.638562081735  / m.getElement(0, 1),  1e-5);
		assertEquals("error", 0.0,                    m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0, -0.0537543185224 / m.getElement(0, 3),  1e-5);
		assertEquals("error", 1.0,  0.638562081735  / m.getElement(1, 0),  1e-5);
		assertEquals("error", 0.0,                    m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0,  0.0537543185224 / m.getElement(1, 2),  1e-5);
		assertEquals("error", 0.0,                    m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,                    m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0,  0.0537543185224 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.0,                    m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0,  0.638562081735  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0537543185224 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 0.0,                    m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0, -0.638562081735  / m.getElement(1, 2), 1e-5);
		assertEquals("error", 0.0,                    m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.00839406645632 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.591843352647 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0546453787766 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.000954821965291 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.113280435867 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0713234988031 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.602379569604 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00360167974494 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.014952868232 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0126903011392 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.0877384487311 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0265449213218 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0635021395469 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0207657308423 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.000959375460882 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.619270816424 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.112045469845 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.0207551326992 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.0318329859042 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0249086987116 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.613444965472 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0392100727213 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.165440607742 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.181515289808 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);	

		assertEquals("error", 1.0, -0.0316356607637 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0706258654173 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0383551710577 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0896796235501 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.191762248026 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0371928023194 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.0548330571681 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.000135397567096 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.0251537412588 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0553411204925 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0741463323722 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0851350765477 / m.getElement(1, 5), 1e-5);

	}

	/**  */
	public void testStronglySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;		

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0394732439307 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0205651331556 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0202518470311 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0927249671701 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.0437133713353 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0513785031051 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00665721286999 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, -0.0050919301508 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.0392692205144 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.0439700688976 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.0264395343018 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.045385502205 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, 0.00239851692075 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.0165095938543 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0137775740615 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00337620113346 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.0523877969683 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0117339511033 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, 0.0117648441486 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.0117441733385 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.0115555981134 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.010377079626 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.0511323887907 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.0242791984946 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.0212209205805 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.0121828995139 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.0137988094986 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.00405812125178 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.0508632603379 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.00914220507346 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.00911044409472 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.00484939898624 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 0.0117747742437 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.0524696946924 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, 0.000626071479968 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.00920145124723 / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.119994232794 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0400805866826 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.0969103884345 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00889063614806 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.0126233575079 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 0.0459346563558 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00312960348767 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00541507289382 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.0239457176497 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.0159501539734 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, 0.0115505989297 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, 0.0397962818717 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.086891400015 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.0264842292024 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, -0.164428401002 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.013953479645 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.00302014972013 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.0602753644705 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, 0.0247276748146 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.0225020001957 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, -0.0452276813204 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, 0.123149017228 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.0347061946141 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.0958520524849 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.0366991909543 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.116612837066 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.0972945317826 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, 0.0162096976379 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0199424189978 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.0279792585682 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, 0.00761091604875 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.00989638545491 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.0198604394502 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, 0.00732357545624 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.00292402041248 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.0306467804905 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0399051438208 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.123094726581 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, 0.0368838748376 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00637231914395 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, 0.0711832787672 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.00497351516422 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.0327085894525 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, 0.111178973152 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, -0.00455983384908 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.0184524244182 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, 0.0806586736413 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 0.0033551890648 / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0, 0.0032269123026 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, 0.0558237273771 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.00119252404127 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, 0.000546518305815 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.00896966963719 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.00427971276686 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.000112626264813 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.0000412328897894 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.00461314629298 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -0.00972622862862 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.0540755382707 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.0267456508494 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 0.0508656173313 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.00840887406756 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, 0.0000584792698019 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, 0.00519967869305 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, 0.00167228007146 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, 0.0247623575378 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, -0.0350794272796 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, 0.00830323764302 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, 0.00498796742281 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -0.00325230661568 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, 0.00332180336939 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 0.0114309698164 / m.getElement(2, 23), 1e-5);

	}
	
	/**  */
	public void testIntegrationsRelations() {
		
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode cp = (BemNode) model.getNode("N5");
		
		IMatrix mE = c.getAnalysisModel().getDualInternalVariablesOperator(mat.getPs());
		
		IVector residualStrain1 = new IVector(3);
		residualStrain1.setElement(0, 0.0084);
		residualStrain1.setElement(1, -0.0084);
		residualStrain1.setElement(2, 0.0031);
		
		IVector residualStress1 = mE.mul(residualStrain1);
		
		IVector residualStrain2 = new IVector(3);
		residualStrain2.setElement(0, 0.045);
		residualStrain2.setElement(1, -0.045);
		residualStrain2.setElement(2, 0.007);
		
		IVector residualStress2 = mE.mul(residualStrain2);
		
		IVector residualStrain3 = new IVector(3);
		residualStrain3.setElement(0, 0.0702);
		residualStrain3.setElement(1, -0.0702);
		residualStrain3.setElement(2, -0.015);
		
		IVector residualStress3 = mE.mul(residualStrain3);	
		
		IVector residualStrain = new IVector(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStrain.add(residualStrain1, 0);
		residualStrain.add(residualStrain2, 1 * c.getIncidence().size());
		residualStrain.add(residualStrain3, 2 * c.getIncidence().size());
		
		IVector residualStress = new IVector(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStress.add(residualStress1, 0);
		residualStress.add(residualStress2, 1 * c.getIncidence().size());
		residualStress.add(residualStress3, 2 * c.getIncidence().size());
		
		//---------------------------------------------------------------------------------------------------
		
		IMatrix mEijk = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);
		IMatrix mRijk = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.R, c, cp, fs);
		
		IVector sol1 = mEijk.mul(residualStress);
		IVector sol2 = mRijk.mul(residualStrain);		
		compareTwoVectors(sol1, sol2, 1e-8);
		
		IMatrix mWijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);
		IMatrix mVijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.V, c, cp, fs);
		
		IVector sol3 = mWijkl.mul(residualStress);
		IVector sol4 = mVijkl.mul(residualStrain);		
		compareTwoVectors(sol3, sol4, 1e-8);
		
		IMatrix mWeijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.WE, c, cp, fs);
		IMatrix mVeijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.VE, c, cp, fs);
		
		IVector sol5 = mWeijkl.mul(residualStress);
		IVector sol6 = mVeijkl.mul(residualStrain);		
		compareTwoVectors(sol5, sol6, 1e-8);
		
		//---------------------------------------------------------------------------------------------------
		
		c = (BemDomainCell) model.getElement("C2");
		cp = (BemNode) model.getNode("N7");
		
		residualStrain.setSize(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStrain.add(residualStrain3.scale2(-1), 2 * c.getIncidence().size());
		residualStrain.add(residualStrain1, 5 * c.getIncidence().size());
		residualStrain.add(residualStrain2, 7 * c.getIncidence().size());
		
		residualStress.setSize(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStress.add(residualStress3.scale2(-1), 2 * c.getIncidence().size());
		residualStress.add(residualStress1, 5 * c.getIncidence().size());
		residualStress.add(residualStress2, 7 * c.getIncidence().size());
		
		//---------------------------------------------------------------------------------------------------
		
		mEijk = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);
		mRijk = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.R, c, cp, fs);
		
		sol1 = mEijk.mul(residualStress);
		sol2 = mRijk.mul(residualStrain);		
		compareTwoVectors(sol1, sol2, 1e-8);
		
		mWijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);
		mVijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.V, c, cp, fs);
		
		sol3 = mWijkl.mul(residualStress);
		sol4 = mVijkl.mul(residualStrain);		
		compareTwoVectors(sol3, sol4, 1e-8);
		
		mWeijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.WE, c, cp, fs);
		mVeijkl = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.VE, c, cp, fs);
		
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