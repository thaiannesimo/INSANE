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

/** A test of the regular integrations done for 2D problems.
 * @author Filipe Emanuel
 * @since July 2012
 */

public class BemIntegratons2DProblemsTest extends TestCase {

	private BemModel model = new BemModel();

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
		
		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);
		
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
			dgn.setMaterial(m);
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
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.T, new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.U, new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate1D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0, -9.06238e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -7.64236e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -9.0317e-005  / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -7.79941e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -7.64236e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -9.38942e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -7.79941e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -9.11111e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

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

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0, -3.71207e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  3.77324e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -1.88806e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  3.13071e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  3.77324e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -5.08984e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  3.13071e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -3.32267e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

		assertEquals("error", 1.0, 0.010504      / m.getElement(0, 0), 1e-4);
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

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0, -2.61758e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -4.77839e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -2.57732e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -1.58781e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -4.77839e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -3.15557e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -1.58781e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -1.86306e-005 / m.getElement(1, 3), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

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

		m = coefficients.get(BemBoundaryElement.U);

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

		m = coefficients.get(BemBoundaryElement.T);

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

		m = coefficients.get(BemBoundaryElement.U);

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

		m = coefficients.get(BemBoundaryElement.T);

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
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemDomainCell.E, new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemDomainCell.W, new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("CP1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get(BemDomainCell.E);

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

		m = coefficients.get(BemDomainCell.W);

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

		m = coefficients.get(BemDomainCell.E);

		assertEquals("error", 1.0, -3.67071e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  1.11556e-006 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -2.92306e-006 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -5.53395e-007 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -1.04731e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -2.66706e-006 / m.getElement(1, 5), 1e-5);

		m = coefficients.get(BemDomainCell.W);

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

		m = coefficients.get(BemDomainCell.E);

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

		m = coefficients.get(BemDomainCell.W);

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

		m = coefficients.get(BemDomainCell.E);

		assertEquals("error", 1.0,  2.98695e-007 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  2.28264e-007 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  9.83219e-007 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -1.0398e-007  / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  8.38379e-007 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0,  1.00837e-006 / m.getElement(1, 5), 1e-5);		

		m = coefficients.get(BemDomainCell.W);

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
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0,  2.99969e-006 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -2.87648e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -9.92561e-006 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -4.16901e-005 / m.getElement(1, 3), 1e-5);	

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -2.87648e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  2.99969e-006 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -4.16901e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  4.47807e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -9.92561e-006 / m.getElement(1, 3), 1e-5);	

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0,  1.24932e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -3.6432e-006  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -1.84005e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  1.6018e-006  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -4.21498e-005 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -3.91283e-006 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -3.6432e-006  / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  4.88902e-006 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  1.6018e-006  / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -2.37289e-005 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -3.91283e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -6.42665e-005 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -2.84798e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  4.36558e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  1.06877e-005 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -4.56537e-007 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -4.57364e-005 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  8.80104e-006 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  4.36558e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -3.55693e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -4.56537e-007 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  1.83855e-005 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  8.80104e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -3.77856e-005 / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.U, e, cp, fs);	

		assertEquals("error", 1.0, -1.38177e-005 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -1.43613e-006 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -6.90354e-006 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  3.41541e-006 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  2.03371e-005 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  5.33721e-006 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -1.43613e-006 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -2.48045e-005 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  3.41541e-006 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -3.64577e-006 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  5.33721e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0,  3.19745e-006 / m.getElement(1, 5), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -1.63559e-005 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  5.35797e-006 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -9.03602e-006 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  1.55414e-006 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0, -8.70775e-006 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0, -1.09233e-005 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0, -1.13685e-005 / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0,  4.9179e-006  / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0, -2.92611e-006 / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0, -4.50375e-007 / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0, -1.22198e-006 / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0, -4.63152e-006 / m.getElement(1,  5), 1e-5); 
		assertEquals("error", 1.0, -6.23225e-006 / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0,  1.89631e-006 / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0, -4.48038e-006 / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0, -3.49599e-007 / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0, -2.44073e-006 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0, -4.52257e-006 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0, -4.64821e-006 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0,  2.73101e-007 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -6.03765e-006 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  2.06077e-006 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0, -7.53124e-006 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -6.20378e-006 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0,  5.213e-006   / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0, -1.11121e-006 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0,  5.08443e-006 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0, -3.50529e-007 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  4.02183e-006 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  4.96106e-006 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0,  3.04205e-006 / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0,  1.74581e-007 / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0,  5.92374e-006 / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0, -4.10545e-006 / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0,  1.08801e-005 / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0,  4.93646e-006 / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0,  1.27915e-005 / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0, -3.62617e-006 / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0,  1.02761e-005 / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0, -3.81322e-006 / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0,  1.33305e-005 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0,  9.94208e-006 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0,  1.00932e-005 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -3.95004e-006 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0,  4.49127e-006 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  3.67345e-007 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  2.41835e-006 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0,  5.14422e-006 / m.getElement(1, 11), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -2.05836e-006 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  6.31185e-007 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -2.12307e-006 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  1.45081e-006 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0, -3.86496e-006 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0, -1.48159e-006 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0,  3.48787e-006 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -1.02109e-006 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0,  2.73041e-006 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  3.05497e-007 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  1.33252e-006 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0,  2.6307e-006  / m.getElement(1, 11), 1e-5);	

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0,  5.61223e-006 / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0, -2.95471e-006 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0,  2.66095e-006 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0, -1.45839e-006 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  4.24098e-006 / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  9.79468e-007 / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0, -2.66771e-005 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0,  8.87159e-006 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0,  1.06724e-006 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -1.45382e-006 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0,  3.15678e-006 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -1.74876e-005 / m.getElement(1, 23), 1e-5);	

	}

	/**  */
	public void testStronglySingularIntegrationIn1D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,              m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0, -0.638562  / m.getElement(0, 1),  1e-5);
		assertEquals("error", 0.0,              m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0, -0.0537543 / m.getElement(0, 3),  1e-5);
		assertEquals("error", 1.0,  0.638562  / m.getElement(1, 0),  1e-5);
		assertEquals("error", 0.0,              m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0,  0.0537543 / m.getElement(1, 2),  1e-5);
		assertEquals("error", 0.0,              m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 0.0,              m.getElement(0, 0), 1e-12);
		assertEquals("error", 1.0,  0.0537543 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 0.0,              m.getElement(0, 2), 1e-12);
		assertEquals("error", 1.0,  0.638562  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0537543 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 0.0,              m.getElement(1, 1), 1e-12);
		assertEquals("error", 1.0, -0.638562  / m.getElement(1, 2), 1e-5);
		assertEquals("error", 0.0,              m.getElement(1, 3), 1e-12);

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.00839407  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.591843    / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0546454   / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.000954822 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.11328     / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0713235   / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  0.60238     / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.00360168  / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.0149529   / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0126903   / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  0.0877384   / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0265449   / m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);

		assertEquals("error", 1.0, -0.0635021   / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.0207657   / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.000959375 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  0.619271    / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.112045    / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  0.0207551   / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.031833    / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0249087   / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -0.613445	/ m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0392101   / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.165441    / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.181515	/ m.getElement(1, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol1D(FundamentalSolution.T, e, cp, fs);	

		assertEquals("error", 1.0, -0.0316357   / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  0.0706259   / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -0.0383552   / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.0896796   / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.191762    / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0371928   / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.0548331   / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  0.000135398 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  0.0251537   / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.0553411   / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0741463   / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0851351   / m.getElement(1, 5), 1e-5);

	}

	/**  */
	public void testStronglySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;
		FundamentalSolution fs = new Kelvin2DPlaneStrain();

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0394732  / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  0.0205651  / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -0.0202518  / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  0.00239852 / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  0.0165096  / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0, -0.0137776  / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0, -0.0119146  / m.getElement(2,  0), 1e-5);
		assertEquals("error", 1.0, -0.00544037 / m.getElement(2,  1), 1e-5);
		assertEquals("error", 1.0,  0.0114818  / m.getElement(2,  2), 1e-5);
		assertEquals("error", 1.0,  0.0439701  / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -0.0264395  / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.0453855  / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.00959647 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0, -0.00793406 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.0911659  / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.0119304  / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0, -0.0577108  / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.018018   / m.getElement(2, 11), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N4");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0118054  / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0,  0.0117847  / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, -0.0158166  / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0,  0.0117648  / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.0117442  / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.0115556  / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00911044 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.0048494  / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0,  0.0117748  / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0,  0.0568307  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0122662  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.0304419  / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  0.0305506  / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0751152  / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.0772471  / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.00405812 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.0508633  / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0,  0.00914221 / m.getElement(2, 5), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.119994   / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  0.0400806  / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0,  0.0969104  / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0, -0.0366992  / m.getElement(1,  0), 1e-5);
		assertEquals("error", 1.0,  0.116613   / m.getElement(1,  1), 1e-5);
		assertEquals("error", 1.0,  0.0972945  / m.getElement(1,  2), 1e-5);
		assertEquals("error", 1.0,  0.0493302  / m.getElement(2,  0), 1e-5);
		assertEquals("error", 1.0,  0.0497143  / m.getElement(2,  1), 1e-5);
		assertEquals("error", 1.0,  0.0016907  / m.getElement(2,  2), 1e-5);		
		assertEquals("error", 1.0, -0.0868914  / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0,  0.0264842  / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, -0.164428   / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.031554   / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0,  0.0919612  / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -0.0656308  / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.108064   / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.00926632 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.0025349  / m.getElement(2, 14), 1e-5);	

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0,  0.0528082   / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0, -0.0200274   / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0, -0.0034999   / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0,  0.0114679   / m.getElement(1,  3), 1e-5);
		assertEquals("error", 1.0, -0.0442488   / m.getElement(1,  4), 1e-5);
		assertEquals("error", 1.0, -0.0130161   / m.getElement(1,  5), 1e-5);
		assertEquals("error", 1.0,  0.000546518 / m.getElement(2,  3), 1e-5);
		assertEquals("error", 1.0, -0.00896967  / m.getElement(2,  4), 1e-5);
		assertEquals("error", 1.0, -0.00427971  / m.getElement(2,  5), 1e-5);		
		assertEquals("error", 1.0, -0.103521    / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0,  0.0413144   / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.00321892  / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.0184524   / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0,  0.0806587   / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0,  0.00335519  / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0, -0.00325231  / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0,  0.0033218   / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0,  0.011431    / m.getElement(2, 23), 1e-5);

	}

}