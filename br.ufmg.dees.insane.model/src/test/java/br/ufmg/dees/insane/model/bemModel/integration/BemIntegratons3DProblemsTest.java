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
import br.ufmg.dees.insane.analysisModel.BemSolid;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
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
import br.ufmg.dees.insane.model.femModel.shape.H20type2;
import br.ufmg.dees.insane.model.femModel.shape.H8;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of the regular integrations done for 3D problems.
 * @author Filipe Emanuel
 * @since July 2012
 */

public class BemIntegratons3DProblemsTest extends TestCase {

	private BemModel model = new BemModel();

	/**  */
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
		BemNode nc1 = new BemNode(new IPoint3d(0, 2, 1)); nc1.setLabel("NC1"); model.add(nc1);
		BemNode nc2 = new BemNode(new IPoint3d(8, 1, 0)); nc2.setLabel("NC2"); model.add(nc2);
		BemNode nc3 = new BemNode(new IPoint3d(6, 8, -1)); nc3.setLabel("NC3"); model.add(nc3);
		BemNode nc4 = new BemNode(new IPoint3d(-1, 7, -1)); nc4.setLabel("NC4"); model.add(nc4);
		BemNode nc5 = new BemNode(new IPoint3d(1, 1, 9)); nc5.setLabel("NC5"); model.add(nc5);
		BemNode nc6 = new BemNode(new IPoint3d(8, 2, 8)); nc6.setLabel("NC6"); model.add(nc6);
		BemNode nc7 = new BemNode(new IPoint3d(7, 7, 8)); nc7.setLabel("NC7"); model.add(nc7);
		BemNode nc8 = new BemNode(new IPoint3d(0, 8, 9)); nc8.setLabel("NC8"); model.add(nc8);		
		BemNode nc9 = new BemNode(new IPoint3d(4, 1, 1)); nc9.setLabel("NC9"); model.add(nc9);
		BemNode nc10 = new BemNode(new IPoint3d(6, 4, -1)); nc10.setLabel("NC10"); model.add(nc10);
		BemNode nc11 = new BemNode(new IPoint3d(3, 7, -1)); nc11.setLabel("NC11"); model.add(nc11);
		BemNode nc12 = new BemNode(new IPoint3d(-1, 4, 0)); nc12.setLabel("NC12"); model.add(nc12);
		BemNode nc13 = new BemNode(new IPoint3d(5, 1, 8)); nc13.setLabel("NC13"); model.add(nc13);
		BemNode nc14 = new BemNode(new IPoint3d(8, 4, 8)); nc14.setLabel("NC14"); model.add(nc14);
		BemNode nc15 = new BemNode(new IPoint3d(4, 8, 8)); nc15.setLabel("NC15"); model.add(nc15);		
		BemNode nc16 = new BemNode(new IPoint3d(0, 4, 9)); nc16.setLabel("NC16"); model.add(nc16);		
		BemNode nc17 = new BemNode(new IPoint3d(0, 1, 5)); nc17.setLabel("NC17"); model.add(nc17);
		BemNode nc18 = new BemNode(new IPoint3d(7, 2, 4)); nc18.setLabel("NC18"); model.add(nc18);
		BemNode nc19 = new BemNode(new IPoint3d(6, 7, 4)); nc19.setLabel("NC19"); model.add(nc19);		
		BemNode nc20 = new BemNode(new IPoint3d(0, 7, 4)); nc20.setLabel("NC20"); model.add(nc20);

		AnalysisModel am = new BemSolid();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);

		Element e1 = new BemBoundaryElement(); e1.setLabel("E1"); e1.addNode(n10); e1.addNode(n9); e1.addNode(n7); e1.addNode(n8); model.add(e1);
		Element e2 = new BemBoundaryElement(); e2.setLabel("E2"); e2.addNode(n1); e2.addNode(n3); e2.addNode(n8); e2.addNode(n6); e2.addNode(n2); e2.addNode(n5); e2.addNode(n7); e2.addNode(n4); model.add(e2);
		Element c1 = new BemDomainCell(); c1.setLabel("C1"); c1.addNode(nc1); c1.addNode(nc2); c1.addNode(nc3); c1.addNode(nc4); c1.addNode(nc5); c1.addNode(nc6); c1.addNode(nc7); c1.addNode(nc8); model.add(c1);
		Element c2 = new BemDomainCell(); c2.setLabel("C2"); c2.addNode(nc1); c2.addNode(nc2); c2.addNode(nc3); c2.addNode(nc4); c2.addNode(nc5); c2.addNode(nc6); c2.addNode(nc7); c2.addNode(nc8); c2.addNode(nc9); c2.addNode(nc10); c2.addNode(nc11); c2.addNode(nc12); c2.addNode(nc13); c2.addNode(nc14); c2.addNode(nc15); c2.addNode(nc16); c2.addNode(nc17); c2.addNode(nc18); c2.addNode(nc19); c2.addNode(nc20); model.add(c2);

		e1.setShape(new Q4());
		e2.setShape(new Q8type2());		
		c1.setShape(new H8());
		c2.setShape(new H20type2());

		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
		}

	}

	/**  */
	public void testRegularIntegrationIn2D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;
		FundamentalSolution fs = new Kelvin3D();

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemBoundaryElement.T, new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemBoundaryElement.U, new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0,  3.3691e-006  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  6.53142e-007 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, -1.29064e-007 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0,  3.4687e-006  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  6.80684e-007 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -1.22677e-007 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  6.53142e-007 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0,  3.42171e-006 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -1.37663e-007 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0,  6.80684e-007 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  3.75909e-006 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -1.53767e-007 / m.getElement(1, 5), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

		assertEquals("error", 1.0, -0.00198542  / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, -0.00117832  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  0.00069116  / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.00195093  / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.00136811  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  0.000712913 / m.getElement(0, 5), 1e-5);		
		assertEquals("error", 1.0, -0.000149666 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.00020953  / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.000604818 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000185375 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.00028098  / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000677495 / m.getElement(2, 5), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N6");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0,  5.58257e-007 / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0,  6.83188e-006 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0, -1.85788e-007 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0,  3.34416e-007 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  5.48802e-006 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -1.05458e-007 / m.getElement(1, 11), 1e-5);		
		assertEquals("error", 1.0, -6.58447e-007 / m.getElement(2,  6), 1e-5);
		assertEquals("error", 1.0, -1.85788e-007 / m.getElement(2,  7), 1e-5);
		assertEquals("error", 1.0,  6.89612e-006 / m.getElement(2,  8), 1e-5);
		assertEquals("error", 1.0, -5.00479e-007 / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0, -1.05458e-007 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0,  5.56234e-006 / m.getElement(2, 11), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

		assertEquals("error", 1.0, -0.00385288  / m.getElement(0,  6), 1e-5);
		assertEquals("error", 1.0,  0.00286407  / m.getElement(0,  7), 1e-5);
		assertEquals("error", 1.0,  0.00409555  / m.getElement(0,  8), 1e-5);
		assertEquals("error", 1.0, -0.00236701  / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0,  0.00211699  / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0,  0.00258533  / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.00410088  / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0, -0.000787884 / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0,  0.00156604  / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0, -0.00271557  / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0, -0.000442783 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0,  0.000860319 / m.getElement(1, 11), 1e-5);	

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

		m = coefficients.get(BemBoundaryElement.U);

		assertEquals("error", 1.0,  1.41495e-006 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0,  1.62597e-005 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -2.05244e-006 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0,  1.0086e-006  / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0,  1.84989e-005 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, -2.71798e-006 / m.getElement(1, 17), 1e-5);		
		assertEquals("error", 1.0, -1.17295e-006 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -2.67693e-006 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0,  1.5612e-005  / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -1.01521e-006 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, -1.8595e-006  / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0,  1.20406e-005 / m.getElement(2, 23), 1e-5);

		m = coefficients.get(BemBoundaryElement.T);

		assertEquals("error", 1.0,  0.00154827  / m.getElement(0,  0), 1e-5);
		assertEquals("error", 1.0,  0.000996077 / m.getElement(0,  1), 1e-5);
		assertEquals("error", 1.0, -0.000387809 / m.getElement(0,  2), 1e-5);
		assertEquals("error", 1.0,  0.00175462  / m.getElement(0,  3), 1e-5);
		assertEquals("error", 1.0,  0.00153954  / m.getElement(0,  4), 1e-5);
		assertEquals("error", 1.0, -0.000412385 / m.getElement(0,  5), 1e-5);
		assertEquals("error", 1.0,  0.00165835  / m.getElement(1,  6), 1e-5);
		assertEquals("error", 1.0,  0.00133571  / m.getElement(1,  7), 1e-5);
		assertEquals("error", 1.0,  0.000711251 / m.getElement(1,  8), 1e-5);
		assertEquals("error", 1.0,  0.000992408 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  0.0047789   / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00111826  / m.getElement(1, 11), 1e-5);

	}

	/**  */
	public void testRegularIntegrationIn3D() {

		HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();		
		IMatrix m;
		BemNode cp;
		BemDomainCell c;
		FundamentalSolution fs = new Kelvin3D();

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put(BemDomainCell.E, new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put(BemDomainCell.W, new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate3D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get(BemDomainCell.E);

		assertEquals("error", 1.0, -1.60958e-006 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0,  4.6012e-007  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0,  5.40258e-007 / m.getElement(0, 2), 1e-5);		
		assertEquals("error", 1.0, -2.63463e-007 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -5.4053e-008  / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0,  1.49585e-007 / m.getElement(1, 2), 1e-5);		
		assertEquals("error", 1.0, -1.0685e-007  / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0,  5.61455e-008 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -1.9634e-008  / m.getElement(2, 2), 1e-5);

		m = coefficients.get(BemDomainCell.W);

		assertEquals("error", 1.0, -0.00252524   / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0,  0.000371365  / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0,  0.000276446  / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0,  0.000215727  / m.getElement(3, 3), 1e-5);
		assertEquals("error", 1.0, -1.73943e-005 / m.getElement(5, 3), 1e-5);
		assertEquals("error", 1.0, -0.000296903  / m.getElement(4, 3), 1e-5);		
		assertEquals("error", 1.0, -0.000992374  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0,  6.3012e-005  / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0,  0.000173846  / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000296903  / m.getElement(3, 4), 1e-5);
		assertEquals("error", 1.0,  0.000809178  / m.getElement(4, 4), 1e-5);
		assertEquals("error", 1.0,  7.66388e-005 / m.getElement(5, 4), 1e-5);		
		assertEquals("error", 1.0, -0.000276764  / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0,  4.4835e-005  / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0,  4.26983e-005 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -1.73943e-005 / m.getElement(3, 5), 1e-5);		
		assertEquals("error", 1.0,  7.66388e-005 / m.getElement(4, 5), 1e-5);
		assertEquals("error", 1.0,  0.000576101  / m.getElement(5, 5), 1e-5);	

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate3D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get(BemDomainCell.E);

		assertEquals("error", 1.0, -4.01783e-007 / m.getElement(0,  9), 1e-5);
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0,  2.26762e-007 / m.getElement(0, 10), 1e-5);		
		assertEquals("error", 1.0,  4.56348e-007 / m.getElement(1,  9), 1e-5);
		assertEquals("error", 1.0,  6.18926e-007 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(1, 10), 1e-5);		
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(2,  9), 1e-5);
		assertEquals("error", 1.0, -5.24431e-007 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0,  2.19045e-007 / m.getElement(2, 10), 1e-5);

		m = coefficients.get(BemDomainCell.W);

		assertEquals("error", 1.0, -0.00132293   / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.000755226  / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0,  2.06893e-005 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0,  0.000797782  / m.getElement(3, 12), 1e-5);
		assertEquals("error", 1.0,  0.000635159  / m.getElement(5, 12), 1e-5);
		assertEquals("error", 1.0, -0.00046665   / m.getElement(4, 12), 1e-5);		
		assertEquals("error", 1.0,  0.00019857   / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0,  0.0014859    / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0,  0.00110491   / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.00150045   / m.getElement(3, 13), 1e-5);
		assertEquals("error", 1.0, -0.00219518   / m.getElement(5, 13), 1e-5);
		assertEquals("error", 1.0,  0.00104978   / m.getElement(4, 13), 1e-5);		
		assertEquals("error", 1.0,  0.00028154   / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0,  0.000411962  / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00142542   / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -0.000182444  / m.getElement(3, 14), 1e-5);
		assertEquals("error", 1.0,  0.00018934   / m.getElement(5, 14), 1e-5);
		assertEquals("error", 1.0, -2.68699e-005 / m.getElement(4, 14), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;
		FundamentalSolution fs = new Kelvin3D();

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N10");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0,  2.55598e-005 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0,  1.00168e-006 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0, -3.60501e-006 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0,  1.58149e-005 / m.getElement(0, 3), 1e-3);
		assertEquals("error", 1.0,  2.70115e-007 / m.getElement(0, 4), 1e-3);
		assertEquals("error", 1.0,  -2.0702e-006 / m.getElement(0, 5), 1e-3);
		assertEquals("error", 1.0,  7.2986e-007  / m.getElement(1, 6), 1e-3);
		assertEquals("error", 1.0,  8.11607e-006 / m.getElement(1, 7), 1e-3);
		assertEquals("error", 1.0, -7.82663e-007 / m.getElement(1, 8), 1e-3);
		assertEquals("error", 1.0,  8.8886e-007  / m.getElement(1, 9), 1e-3);
		assertEquals("error", 1.0,  1.02214e-005 / m.getElement(1, 10), 1e-3);
		assertEquals("error", 1.0, -1.40675e-006 / m.getElement(1, 11), 1e-3);
		assertEquals("error", 1.0, -2.0702e-006  / m.getElement(2, 3), 1e-3);
		assertEquals("error", 1.0, -4.6825e-007  / m.getElement(2, 4), 1e-3);
		assertEquals("error", 1.0,  1.3157e-005  / m.getElement(2, 5), 1e-3);
		assertEquals("error", 1.0, -1.54843e-006 / m.getElement(2, 6), 1e-3);
		assertEquals("error", 1.0, -7.82663e-007 / m.getElement(2, 7), 1e-3);
		assertEquals("error", 1.0,  9.15851e-006 / m.getElement(2, 8), 1e-3);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0,  2.67387e-005 / m.getElement(0, 3), 1e-3);
		assertEquals("error", 1.0, -1.94375e-006 / m.getElement(0, 4), 1e-3);
		assertEquals("error", 1.0,  2.69864e-005 / m.getElement(2, 5), 1e-3);
		assertEquals("error", 1.0, -1.98992e-007 / m.getElement(2, 6), 1e-3);
		assertEquals("error", 1.0,  1.26598e-005 / m.getElement(1, 7), 1e-3);
		assertEquals("error", 1.0, -2.29727e-006 / m.getElement(1, 8), 1e-3);

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0,  5.93742e-006 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0,  3.22524e-007 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0,  8.44813e-007 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0, -8.27047e-006 / m.getElement(0, 3), 1e-3);
		assertEquals("error", 1.0, -1.59855e-006 / m.getElement(0, 4), 1e-3);
		assertEquals("error", 1.0, -6.76631e-007 / m.getElement(0, 5), 1e-3);
		assertEquals("error", 1.0, -1.48862e-006 / m.getElement(1, 9), 1e-3);
		assertEquals("error", 1.0, -8.79997e-006 / m.getElement(1, 10), 1e-3);
		assertEquals("error", 1.0, -4.61404e-007 / m.getElement(1, 11), 1e-3);
		assertEquals("error", 1.0,  3.94507e-006 / m.getElement(1, 12), 1e-3);
		assertEquals("error", 1.0,  3.44193e-005 / m.getElement(1, 13), 1e-3);
		assertEquals("error", 1.0,  1.3151e-006  / m.getElement(1, 14), 1e-3);
		assertEquals("error", 1.0,  1.16732e-006 / m.getElement(2, 18), 1e-3);
		assertEquals("error", 1.0,  1.176e-006   / m.getElement(2, 19), 1e-3);
		assertEquals("error", 1.0,  1.92239e-005 / m.getElement(2, 20), 1e-3);
		assertEquals("error", 1.0,  1.89256e-006 / m.getElement(2, 21), 1e-3);
		assertEquals("error", 1.0,  2.13825e-006 / m.getElement(2, 22), 1e-3);
		assertEquals("error", 1.0,  2.74593e-005 / m.getElement(2, 23), 1e-3);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N7");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

		assertEquals("error", 1.0, -1.17504e-005 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0, -1.67104e-007 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0,  5.83073e-008 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0, -1.15569e-005 / m.getElement(0, 3), 1e-3);
		assertEquals("error", 1.0, -6.79831e-007 / m.getElement(0, 4), 1e-3);
		assertEquals("error", 1.0, -4.29164e-008 / m.getElement(0, 5), 1e-3);
		assertEquals("error", 1.0,  3.70643e-007 / m.getElement(1, 9), 1e-3);
		assertEquals("error", 1.0, -1.37192e-005 / m.getElement(1, 10), 1e-3);
		assertEquals("error", 1.0, -1.88948e-007 / m.getElement(1, 11), 1e-3);
		assertEquals("error", 1.0,  1.20618e-006 / m.getElement(1, 12), 1e-3);
		assertEquals("error", 1.0,  3.84315e-005 / m.getElement(1, 13), 1e-3);
		assertEquals("error", 1.0,  7.161e-007   / m.getElement(1, 14), 1e-3);
		assertEquals("error", 1.0, -1.73869e-007 / m.getElement(2, 18), 1e-3);
		assertEquals("error", 1.0,  2.21284e-007 / m.getElement(2, 19), 1e-3);
		assertEquals("error", 1.0,  5.80747e-005 / m.getElement(2, 20), 1e-3);
		assertEquals("error", 1.0,  1.33632e-007 / m.getElement(2, 21), 1e-3);
		assertEquals("error", 1.0,  4.26286e-007 / m.getElement(2, 22), 1e-3);
		assertEquals("error", 1.0,  2.89676e-005 / m.getElement(2, 23), 1e-3);

	}

	/**  */
	public void testWeaklySingularIntegrationIn3D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;
		FundamentalSolution fs = new Kelvin3D();

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -7.46474e-007 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0,  1.19153e-007 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0,  1.28323e-007 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0,  3.04943e-008 / m.getElement(1, 0), 1e-3);
		assertEquals("error", 1.0, -6.10988e-007 / m.getElement(1, 1), 1e-3);
		assertEquals("error", 1.0,  1.45935e-007 / m.getElement(1, 2), 1e-3);
		assertEquals("error", 1.0,  3.13779e-009 / m.getElement(2, 0), 1e-3);
		assertEquals("error", 1.0,  1.16482e-007 / m.getElement(2, 1), 1e-3);
		assertEquals("error", 1.0, -5.12539e-007 / m.getElement(2, 2), 1e-3);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);


		assertEquals("error", 1.0, -1.36277e-006 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0,  3.99595e-007 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0,  1.45922e-007 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0,  1.27993e-007 / m.getElement(1, 24), 1e-3);
		assertEquals("error", 1.0,  2.93341e-007 / m.getElement(1, 25), 1e-3);
		assertEquals("error", 1.0,  5.57835e-008 / m.getElement(1, 26), 1e-3);
		assertEquals("error", 1.0, -1.87994e-007 / m.getElement(2, 48), 1e-3);
		assertEquals("error", 1.0,  2.66738e-007 / m.getElement(2, 49), 1e-3);
		assertEquals("error", 1.0, -5.58906e-007 / m.getElement(2, 50), 1e-3);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC15");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -4.60118e-007 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0, -1.10733e-007 / m.getElement(0, 1), 1e-3);
		assertEquals("error", 1.0,  6.26075e-008 / m.getElement(0, 2), 1e-3);
		assertEquals("error", 1.0,  7.1737e-007  / m.getElement(1, 24), 1e-3);
		assertEquals("error", 1.0, -2.38043e-006 / m.getElement(1, 25), 1e-3);
		assertEquals("error", 1.0,  2.25801e-007 / m.getElement(1, 26), 1e-3);
		assertEquals("error", 1.0, -1.07409e-006 / m.getElement(2, 48), 1e-3);
		assertEquals("error", 1.0,  3.9807e-007  / m.getElement(2, 49), 1e-3);
		assertEquals("error", 1.0,  2.00841e-006 / m.getElement(2, 50), 1e-3);

	}

//	/**  */
//	public void testStronglySingularIntegrationIn2D() {
//
//		IMatrix m;
//		BemNode cp;
//		BemBoundaryElement e;
//		FundamentalSolution fs = new Kelvin3D();
//
//		// --------------------------------------------------------
//
//		e = (BemBoundaryElement) model.getElement("E1");
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N10");
//
//		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);
//
//		assertEquals("error", 1.0,  2.55598e-005 / m.getElement(0, 0), 1e-3);
//		assertEquals("error", 1.0,  1.00168e-006 / m.getElement(0, 1), 1e-3);
//		assertEquals("error", 1.0, -3.60501e-006 / m.getElement(0, 2), 1e-3);
//		assertEquals("error", 1.0,  1.58149e-005 / m.getElement(0, 3), 1e-3);
//		assertEquals("error", 1.0,  2.70115e-007 / m.getElement(0, 4), 1e-3);
//		assertEquals("error", 1.0,  -2.0702e-006 / m.getElement(0, 5), 1e-3);
//		assertEquals("error", 1.0,  7.2986e-007  / m.getElement(1, 6), 1e-3);
//		assertEquals("error", 1.0,  8.11607e-006 / m.getElement(1, 7), 1e-3);
//		assertEquals("error", 1.0, -7.82663e-007 / m.getElement(1, 8), 1e-3);
//		assertEquals("error", 1.0,  8.8886e-007  / m.getElement(1, 9), 1e-3);
//		assertEquals("error", 1.0,  1.02214e-005 / m.getElement(1, 10), 1e-3);
//		assertEquals("error", 1.0, -1.40675e-006 / m.getElement(1, 11), 1e-3);
//		assertEquals("error", 1.0, -2.0702e-006  / m.getElement(2, 3), 1e-3);
//		assertEquals("error", 1.0, -4.6825e-007  / m.getElement(2, 4), 1e-3);
//		assertEquals("error", 1.0,  1.3157e-005  / m.getElement(2, 5), 1e-3);
//		assertEquals("error", 1.0, -1.54843e-006 / m.getElement(2, 6), 1e-3);
//		assertEquals("error", 1.0, -7.82663e-007 / m.getElement(2, 7), 1e-3);
//		assertEquals("error", 1.0,  9.15851e-006 / m.getElement(2, 8), 1e-3);
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N9");
//
//		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);
//
//		assertEquals("error", 1.0,  2.67387e-005 / m.getElement(0, 3), 1e-3);
//		assertEquals("error", 1.0, -1.94375e-006 / m.getElement(0, 4), 1e-3);
//		assertEquals("error", 1.0,  2.69864e-005 / m.getElement(2, 5), 1e-3);
//		assertEquals("error", 1.0, -1.98992e-007 / m.getElement(2, 6), 1e-3);
//		assertEquals("error", 1.0,  1.26598e-005 / m.getElement(1, 7), 1e-3);
//		assertEquals("error", 1.0, -2.29727e-006 / m.getElement(1, 8), 1e-3);
//
//		// --------------------------------------------------------
//
//		e = (BemBoundaryElement) model.getElement("E2");
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N1");
//
//		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);
//
//		assertEquals("error", 1.0,  5.93742e-006 / m.getElement(0, 0), 1e-3);
//		assertEquals("error", 1.0,  3.22524e-007 / m.getElement(0, 1), 1e-3);
//		assertEquals("error", 1.0,  8.44813e-007 / m.getElement(0, 2), 1e-3);
//		assertEquals("error", 1.0, -8.27047e-006 / m.getElement(0, 3), 1e-3);
//		assertEquals("error", 1.0, -1.59855e-006 / m.getElement(0, 4), 1e-3);
//		assertEquals("error", 1.0, -6.76631e-007 / m.getElement(0, 5), 1e-3);
//		assertEquals("error", 1.0, -1.48862e-006 / m.getElement(1, 9), 1e-3);
//		assertEquals("error", 1.0, -8.79997e-006 / m.getElement(1, 10), 1e-3);
//		assertEquals("error", 1.0, -4.61404e-007 / m.getElement(1, 11), 1e-3);
//		assertEquals("error", 1.0,  3.94507e-006 / m.getElement(1, 12), 1e-3);
//		assertEquals("error", 1.0,  3.44193e-005 / m.getElement(1, 13), 1e-3);
//		assertEquals("error", 1.0,  1.3151e-006  / m.getElement(1, 14), 1e-3);
//		assertEquals("error", 1.0,  1.16732e-006 / m.getElement(2, 18), 1e-3);
//		assertEquals("error", 1.0,  1.176e-006   / m.getElement(2, 19), 1e-3);
//		assertEquals("error", 1.0,  1.92239e-005 / m.getElement(2, 20), 1e-3);
//		assertEquals("error", 1.0,  1.89256e-006 / m.getElement(2, 21), 1e-3);
//		assertEquals("error", 1.0,  2.13825e-006 / m.getElement(2, 22), 1e-3);
//		assertEquals("error", 1.0,  2.74593e-005 / m.getElement(2, 23), 1e-3);
//
//		// --------------------------------------------------------
//
//		cp = (BemNode) model.getNode("N7");
//
//		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);
//
//		assertEquals("error", 1.0, -1.17504e-005 / m.getElement(0, 0), 1e-3);
//		assertEquals("error", 1.0, -1.67104e-007 / m.getElement(0, 1), 1e-3);
//		assertEquals("error", 1.0,  5.83073e-008 / m.getElement(0, 2), 1e-3);
//		assertEquals("error", 1.0, -1.15569e-005 / m.getElement(0, 3), 1e-3);
//		assertEquals("error", 1.0, -6.79831e-007 / m.getElement(0, 4), 1e-3);
//		assertEquals("error", 1.0, -4.29164e-008 / m.getElement(0, 5), 1e-3);
//		assertEquals("error", 1.0,  3.70643e-007 / m.getElement(1, 9), 1e-3);
//		assertEquals("error", 1.0, -1.37192e-005 / m.getElement(1, 10), 1e-3);
//		assertEquals("error", 1.0, -1.88948e-007 / m.getElement(1, 11), 1e-3);
//		assertEquals("error", 1.0,  1.20618e-006 / m.getElement(1, 12), 1e-3);
//		assertEquals("error", 1.0,  3.84315e-005 / m.getElement(1, 13), 1e-3);
//		assertEquals("error", 1.0,  7.161e-007   / m.getElement(1, 14), 1e-3);
//		assertEquals("error", 1.0, -1.73869e-007 / m.getElement(2, 18), 1e-3);
//		assertEquals("error", 1.0,  2.21284e-007 / m.getElement(2, 19), 1e-3);
//		assertEquals("error", 1.0,  5.80747e-005 / m.getElement(2, 20), 1e-3);
//		assertEquals("error", 1.0,  1.33632e-007 / m.getElement(2, 21), 1e-3);
//		assertEquals("error", 1.0,  4.26286e-007 / m.getElement(2, 22), 1e-3);
//		assertEquals("error", 1.0,  2.89676e-005 / m.getElement(2, 23), 1e-3);
//
//	}

	/**  */
	public void testStronglySingularIntegrationIn3D() {

		IMatrix m;
		BemNode cp;
		BemDomainCell c;
		FundamentalSolution fs = new Kelvin3D();

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0616185 / m.getElement(0, 0), 1e-3);
		assertEquals("error", 1.0,  0.0298933 / m.getElement(1, 0), 1e-3);
		assertEquals("error", 1.0,  0.0048731 / m.getElement(2, 0), 1e-3);
		assertEquals("error", 1.0, -0.0732519 / m.getElement(3, 0), 1e-3);		
		assertEquals("error", 1.0, -0.0412652 / m.getElement(4, 0), 1e-3);
		assertEquals("error", 1.0, 0.00657988 / m.getElement(5, 0), 1e-3);
		
		assertEquals("error", 1.0,  -0.128164 / m.getElement(0, 3), 1e-3);
		assertEquals("error", 1.0,  -0.121618 / m.getElement(1, 3), 1e-3);
		assertEquals("error", 1.0, -0.0292618 / m.getElement(2, 3), 1e-3);
		assertEquals("error", 1.0, 0.00794175 / m.getElement(3, 3), 1e-3);		
		assertEquals("error", 1.0, -0.0496312 / m.getElement(4, 3), 1e-3);
		assertEquals("error", 1.0, -0.0427612 / m.getElement(5, 3), 1e-3);

		assertEquals("error", 1.0, -0.0299015 / m.getElement(0, 5), 1e-3);
		assertEquals("error", 1.0, -0.0574353 / m.getElement(1, 5), 1e-3);
		assertEquals("error", 1.0, -0.0980481 / m.getElement(2, 5), 1e-3);
		assertEquals("error", 1.0, -0.0427612 / m.getElement(3, 5), 1e-3);		
		assertEquals("error", 1.0, -0.0589593 / m.getElement(4, 5), 1e-3);
		assertEquals("error", 1.0,  0.0320325 / m.getElement(5, 5), 1e-3);


		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0288225 / m.getElement(0, 7), 1e-3);
		assertEquals("error", 1.0,  0.0596347 / m.getElement(1, 7), 1e-3);
		assertEquals("error", 1.0,  0.0183843 / m.getElement(2, 7), 1e-3);
		assertEquals("error", 1.0,  0.0454486 / m.getElement(3, 7), 1e-3);		
		assertEquals("error", 1.0, -0.0114412 / m.getElement(4, 7), 1e-3);
		assertEquals("error", 1.0, -0.0016319 / m.getElement(5, 7), 1e-3);

		assertEquals("error", 1.0, -0.000401944 / m.getElement(0, 18), 1e-3);
		assertEquals("error", 1.0,  0.00210132  / m.getElement(1, 18), 1e-3);
		assertEquals("error", 1.0,  0.00237996  / m.getElement(2, 18), 1e-3);
		assertEquals("error", 1.0, -0.00298119  / m.getElement(3, 18), 1e-3);		
		assertEquals("error", 1.0, -0.00343535  / m.getElement(4, 18), 1e-3);
		assertEquals("error", 1.0,  0.00250983  / m.getElement(5, 18), 1e-3);

		assertEquals("error", 1.0,  0.000162481 / m.getElement(0, 31), 1e-3);
		assertEquals("error", 1.0, -0.00327494  / m.getElement(1, 31), 1e-3);
		assertEquals("error", 1.0, -0.000297617 / m.getElement(2, 31), 1e-3);
		assertEquals("error", 1.0,  0.000566903 / m.getElement(3, 31), 1e-3);		
		assertEquals("error", 1.0,  0.00073487  / m.getElement(4, 31), 1e-3);
		assertEquals("error", 1.0, -0.000854536 / m.getElement(5, 31), 1e-3);	

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC15");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0,  0.00154613   / m.getElement(0, 37), 1e-3);
		assertEquals("error", 1.0,  0.00066723   / m.getElement(1, 37), 1e-3);
		assertEquals("error", 1.0,  0.0056989    / m.getElement(2, 37), 1e-3);
		assertEquals("error", 1.0, -3.62832e-006 / m.getElement(3, 37), 1e-3);		
		assertEquals("error", 1.0,  0.000163526  / m.getElement(4, 37), 1e-3);
		assertEquals("error", 1.0,  0.00705312   / m.getElement(5, 37), 1e-3);

		assertEquals("error", 1.0, -0.0109363   / m.getElement(0, 42), 1e-3);
		assertEquals("error", 1.0, -0.000829793 / m.getElement(1, 42), 1e-3);
		assertEquals("error", 1.0, -0.000256833 / m.getElement(2, 42), 1e-3);
		assertEquals("error", 1.0, -0.00224616  / m.getElement(3, 42), 1e-3);		
		assertEquals("error", 1.0, -0.000624547 / m.getElement(4, 42), 1e-3);
		assertEquals("error", 1.0, -0.00240304  / m.getElement(5, 42), 1e-3);

		assertEquals("error", 1.0, -0.0015654   / m.getElement(0, 61), 1e-3);
		assertEquals("error", 1.0,  0.00474697  / m.getElement(1, 61), 1e-3);
		assertEquals("error", 1.0, -0.00404061  / m.getElement(2, 61), 1e-3);
		assertEquals("error", 1.0, -0.000446585 / m.getElement(3, 61), 1e-3);		
		assertEquals("error", 1.0, -0.000573453 / m.getElement(4, 61), 1e-3);
		assertEquals("error", 1.0, -0.00295392  / m.getElement(5, 61), 1e-3);

	}

}