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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A test of the regular integrations done for 3D problems.
 * (** All reference values based on a C++ BEM code. Error +/- 1e-5 **) 
 * @author Filipe Emanuel
 * @since July 2012
 */

public class BemIntegratons3DProblemsTest extends TestCase {

	private BemModel model = new BemModel();
	
	private Material m = new LinearElasticIsotropic();

	private FundamentalSolution fs = new Kelvin3D();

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

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("T", new int[] {FundamentalSolution.T, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("U", new int[] {FundamentalSolution.U, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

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
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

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

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, e, fs);		
		BemRegularIntegrator.integrate2D(coefficients, integrations, e, cp, 8, fs);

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
		BemDomainCell c;

		HashMap<String, int[]> integrations = new HashMap<String, int[]>();
		integrations.put("E", new int[] {FundamentalSolution.E, BemRegularIntegrator.SHAPE_KERNEL});
		integrations.put("W", new int[] {FundamentalSolution.W, BemRegularIntegrator.SHAPE_KERNEL});

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate3D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -1.60958e-006 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 4.6012e-007  / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 5.40258e-007 / m.getElement(0, 2), 1e-5);		
		assertEquals("error", 1.0, -2.63463e-007 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -5.4053e-008  / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 1.49585e-007 / m.getElement(1, 2), 1e-5);		
		assertEquals("error", 1.0, -1.0685e-007  / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, 5.61455e-008 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -1.9634e-008  / m.getElement(2, 2), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, -0.00252524   / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, 0.000371365  / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.000276446  / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, 0.000215727  / m.getElement(3, 3), 1e-5);
		assertEquals("error", 1.0, -1.73943e-005 / m.getElement(5, 3), 1e-5);
		assertEquals("error", 1.0, -0.000296903  / m.getElement(4, 3), 1e-5);		
		assertEquals("error", 1.0, -0.000992374  / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, 6.3012e-005  / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.000173846  / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000296903  / m.getElement(3, 4), 1e-5);
		assertEquals("error", 1.0, 0.000809178  / m.getElement(4, 4), 1e-5);
		assertEquals("error", 1.0, 7.66388e-005 / m.getElement(5, 4), 1e-5);		
		assertEquals("error", 1.0, -0.000276764  / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 4.4835e-005  / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, 4.26983e-005 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -1.73943e-005 / m.getElement(3, 5), 1e-5);		
		assertEquals("error", 1.0, 7.66388e-005 / m.getElement(4, 5), 1e-5);
		assertEquals("error", 1.0, 0.000576101  / m.getElement(5, 5), 1e-5);	

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N9");

		coefficients.clear();
		BemRegularIntegrator.initMatrices(coefficients, integrations, c, fs);		
		BemRegularIntegrator.integrate3D(coefficients, integrations, c, cp, 8, fs);

		m = coefficients.get("E");

		assertEquals("error", 1.0, -4.01783e-007 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, 2.26762e-007 / m.getElement(0, 10), 1e-5);		
		assertEquals("error", 1.0, 4.56348e-007 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 6.18926e-007 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(1, 10), 1e-5);		
		assertEquals("error", 1.0, -1.97353e-007 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -5.24431e-007 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 2.19045e-007 / m.getElement(2, 10), 1e-5);

		m = coefficients.get("W");

		assertEquals("error", 1.0, -0.00132293   / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.000755226  / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 2.06893e-005 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.000797782  / m.getElement(3, 12), 1e-5);
		assertEquals("error", 1.0, 0.000635159  / m.getElement(5, 12), 1e-5);
		assertEquals("error", 1.0, -0.00046665   / m.getElement(4, 12), 1e-5);		
		assertEquals("error", 1.0, 0.00019857   / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.0014859    / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, 0.00110491   / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.00150045   / m.getElement(3, 13), 1e-5);
		assertEquals("error", 1.0, -0.00219518   / m.getElement(5, 13), 1e-5);
		assertEquals("error", 1.0, 0.00104978   / m.getElement(4, 13), 1e-5);		
		assertEquals("error", 1.0, 0.00028154   / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, 0.000411962  / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00142542   / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -0.000182444  / m.getElement(3, 14), 1e-5);
		assertEquals("error", 1.0, 0.00018934   / m.getElement(5, 14), 1e-5);
		assertEquals("error", 1.0, -2.68699e-005 / m.getElement(4, 14), 1e-5);

	}

	/**  */
	public void testWeaklySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N10");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N3");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		m = BemWeaklySingularIntegrator.integrateShapeFundSol2D(FundamentalSolution.U, e, cp, fs);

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

		IMatrix m;
		BemNode cp;
		BemDomainCell c;

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -0.000000746473952588 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000119152773852 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.000000128323203241 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000612823444492 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000245940694113 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.00000057853622386 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00000245342163452 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.000000641550887085 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.000000670487519475 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000103963249832 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.000000285631056413 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000920004901091 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000227746245024 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -1.25111682125E-08 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.000000899551951626 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000210766125441 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.000000449486683878 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.000000896460526426 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.000000842988783101 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.000000334170181134 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, 0.000000377196366955 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000152717666214 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.000000418788328622 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.000000695324062992 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.000000667756838329 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, 0.000000327045474881 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 1.0, -0.000000279552874888 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, -0.000000552660082153 / m.getElement(0, 27), 1e-5);
		assertEquals("error", 1.0, -0.000000348078233996 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 1.0, -0.00000109437530781 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.00000176195905522 / m.getElement(0, 30), 1e-5);
		assertEquals("error", 1.0, 0.000000686043091857 / m.getElement(0, 31), 1e-5);
		assertEquals("error", 1.0, 3.10441946341E-08 / m.getElement(0, 32), 1e-5);
		assertEquals("error", 1.0, -0.000000807125035373 / m.getElement(0, 33), 1e-5);
		assertEquals("error", 1.0, -0.000000407781741056 / m.getElement(0, 35), 1e-5);
		assertEquals("error", 1.0, -0.00000151445341647 / m.getElement(0, 34), 1e-5);
		assertEquals("error", 1.0, -0.00000162368902406 / m.getElement(0, 36), 1e-5);
		assertEquals("error", 1.0, 0.000000262571631155 / m.getElement(0, 37), 1e-5);
		assertEquals("error", 1.0, 0.000000188298094494 / m.getElement(0, 38), 1e-5);
		assertEquals("error", 1.0, -0.00000150658206639 / m.getElement(0, 39), 1e-5);
		assertEquals("error", 1.0, -0.000000703268917488 / m.getElement(0, 41), 1e-5);
		assertEquals("error", 1.0, -0.00000150978284864 / m.getElement(0, 40), 1e-5);
		assertEquals("error", 1.0, -0.000000669362657053 / m.getElement(0, 42), 1e-5);
		assertEquals("error", 1.0, 5.91558147132E-09 / m.getElement(0, 43), 1e-5);
		assertEquals("error", 1.0, -9.92892771728E-08 / m.getElement(0, 44), 1e-5);
		assertEquals("error", 1.0, -0.00000114962620262 / m.getElement(0, 45), 1e-5);
		assertEquals("error", 1.0, -0.000000603889553647 / m.getElement(0, 47), 1e-5);
		assertEquals("error", 1.0, -0.00000118583569189 / m.getElement(0, 46), 1e-5);
		assertEquals("error", 1.0, 3.04942689454E-08 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.000000610988349075 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.000000145935094894 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.00000061955991536 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000465192162117 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000245940694113 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.000000305027847391 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, -0.000000453865852428 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, 0.000000262670690579 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00000104814389157 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.000000424975032504 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000285631056413 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.000000225598966109 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.00000187747539677 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, 0.000000831747519125 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00000207088049852 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, -0.000000732773506391 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.000000449486683878 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000663658241271 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.00000298696742831 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, 0.000000843407464202 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000151842853593 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, -0.00000102155517328 / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0, -0.000000418788328622 / m.getElement(1, 22), 1e-5);

		//--------------------------------------------------------

		cp = (BemNode) model.getNode("NC7");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, 0.000000150366059762 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.00000156183737818 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 1.0, -0.000000575122512626 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, 0.00000178885540546 / m.getElement(1, 27), 1e-5);
		assertEquals("error", 1.0, 0.00000104068007706 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 1.0, 0.000000582719183297 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, -0.000000600548676359 / m.getElement(1, 30), 1e-5);
		assertEquals("error", 1.0, 0.00000221450247982 / m.getElement(1, 31), 1e-5);
		assertEquals("error", 1.0, -0.000000420399651315 / m.getElement(1, 32), 1e-5);
		assertEquals("error", 1.0, 0.0000010965660365 / m.getElement(1, 33), 1e-5);
		assertEquals("error", 1.0, 0.00000139068657902 / m.getElement(1, 35), 1e-5);
		assertEquals("error", 1.0, 0.000000446618207773 / m.getElement(1, 34), 1e-5);
		assertEquals("error", 1.0, -0.000000059340453567 / m.getElement(1, 36), 1e-5);
		assertEquals("error", 1.0, 0.000000447356754962 / m.getElement(1, 37), 1e-5);
		assertEquals("error", 1.0, -2.62343980853E-08 / m.getElement(1, 38), 1e-5);
		assertEquals("error", 1.0, 0.000000476338983599 / m.getElement(1, 39), 1e-5);
		assertEquals("error", 1.0, 0.000000518573554881 / m.getElement(1, 41), 1e-5);
		assertEquals("error", 1.0, 0.000000240928677489 / m.getElement(1, 40), 1e-5);
		assertEquals("error", 1.0, 0.000000256818356546 / m.getElement(1, 42), 1e-5);
		assertEquals("error", 1.0, 0.000000383330593507 / m.getElement(1, 43), 1e-5);
		assertEquals("error", 1.0, -0.000000169872157828 / m.getElement(1, 44), 1e-5);
		assertEquals("error", 1.0, 0.000000989326628176 / m.getElement(1, 45), 1e-5);
		assertEquals("error", 1.0, 0.00000053720650431 / m.getElement(1, 47), 1e-5);
		assertEquals("error", 1.0, 0.000000340083102026 / m.getElement(1, 46), 1e-5);
		assertEquals("error", 1.0, -8.35228611087E-08 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000000315082426912 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, 0.00000146734849608 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000679887458998 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000131229047062 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000152109619969 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.000000669779512734 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.000000140235674959 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, 0.00000198374187757 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000491451850327 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, 0.00000166298725176 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 0.00000103867088263 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, -0.000000402718207093 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.000000571794150349 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, 0.00000189234506693 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, 0.000000285119696334 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, 0.000000763338386144 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, 0.00000103802550922 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000118830476635 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -0.000000652939421287 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, 0.0000014754064423 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, 0.000000391745155454 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, 0.000000676956925991 / m.getElement(2, 23), 1e-5);
		assertEquals("error", 1.0, 0.00000153874956095 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 9.12773551358E-08 / m.getElement(2, 24), 1e-5);
		assertEquals("error", 1.0, -1.52813003098E-08 / m.getElement(2, 25), 1e-5);
		assertEquals("error", 1.0, 0.000000637302359024 / m.getElement(2, 26), 1e-5);
		assertEquals("error", 1.0, 0.000000582719183297 / m.getElement(2, 27), 1e-5);
		assertEquals("error", 1.0, 0.00000110820317093 / m.getElement(2, 29), 1e-5);
		assertEquals("error", 1.0, 0.00000121473539607 / m.getElement(2, 28), 1e-5);
		assertEquals("error", 1.0, -0.000000336963366009 / m.getElement(2, 30), 1e-5);
		assertEquals("error", 1.0, 0.000000269762314806 / m.getElement(2, 31), 1e-5);
		assertEquals("error", 1.0, 0.00000082438168001 / m.getElement(2, 32), 1e-5);
		assertEquals("error", 1.0, 0.000000446618207773 / m.getElement(2, 33), 1e-5);
		assertEquals("error", 1.0, 0.00000134652855431 / m.getElement(2, 35), 1e-5);
		assertEquals("error", 1.0, 0.000000752338358626 / m.getElement(2, 34), 1e-5);
		assertEquals("error", 1.0, -5.58771429566E-08 / m.getElement(2, 36), 1e-5);
		assertEquals("error", 1.0, -0.000000127792348329 / m.getElement(2, 37), 1e-5);
		assertEquals("error", 1.0, 0.00000062028751862 / m.getElement(2, 38), 1e-5);
		assertEquals("error", 1.0, 0.000000240928677489 / m.getElement(2, 39), 1e-5);
		assertEquals("error", 1.0, 0.000000509344694069 / m.getElement(2, 41), 1e-5);
		assertEquals("error", 1.0, 0.000000598047753738 / m.getElement(2, 40), 1e-5);
		assertEquals("error", 1.0, 0.000000301198108603 / m.getElement(2, 42), 1e-5);
		assertEquals("error", 1.0, -0.000000311224490878 / m.getElement(2, 43), 1e-5);
		assertEquals("error", 1.0, 0.00000058313871015 / m.getElement(2, 44), 1e-5);
		assertEquals("error", 1.0, 0.000000340083102026 / m.getElement(2, 45), 1e-5);
		assertEquals("error", 1.0, 0.000000526321916937 / m.getElement(2, 47), 1e-5);
		assertEquals("error", 1.0, 0.00000116060122811 / m.getElement(2, 46), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -0.00000136277035875 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000399594592355 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.000000145921793617 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, 0.000000867154341179 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.000000390622266731 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, 0.00000110866352645 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.000000969035434587 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.000000246175444262 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 8.14479339217E-08 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, 0.000000725816007447 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.000000347332486223 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, 0.000000875582130204 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00000114576284771 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, 0.00000019461948806 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.000000166189888639 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, 0.00000102567992634 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.000000491193872051 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, 0.00000100745977463 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, -0.00000147754166026 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, 0.000000305818548701 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, 0.000000215206227352 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, 0.00000114466789692 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.00000054821220757 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, 0.0000012682844724 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, -0.00000128662272966 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, 0.000000461236463169 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 1.0, -1.90894554629E-08 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, 0.000000834314050494 / m.getElement(0, 27), 1e-5);
		assertEquals("error", 1.0, -0.000000467983361393 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 1.0, 0.00000128107019398 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.000000863124163508 / m.getElement(0, 30), 1e-5);
		assertEquals("error", 1.0, 0.000000318406139068 / m.getElement(0, 31), 1e-5);
		assertEquals("error", 1.0, -0.000000124003642495 / m.getElement(0, 32), 1e-5);
		assertEquals("error", 1.0, 0.000000677620655049 / m.getElement(0, 33), 1e-5);
		assertEquals("error", 1.0, -0.000000415532218889 / m.getElement(0, 35), 1e-5);
		assertEquals("error", 1.0, 0.00000107326557525 / m.getElement(0, 34), 1e-5);
		assertEquals("error", 1.0, -0.0000010665557064 / m.getElement(0, 36), 1e-5);
		assertEquals("error", 1.0, 0.000000212672942117 / m.getElement(0, 37), 1e-5);
		assertEquals("error", 1.0, -1.06309384228E-09 / m.getElement(0, 38), 1e-5);
		assertEquals("error", 1.0, 0.00000106217627839 / m.getElement(0, 39), 1e-5);
		assertEquals("error", 1.0, -0.00000056830430635 / m.getElement(0, 41), 1e-5);
		assertEquals("error", 1.0, 0.00000122116980966 / m.getElement(0, 40), 1e-5);
		assertEquals("error", 1.0, -0.00000148578212619 / m.getElement(0, 42), 1e-5);
		assertEquals("error", 1.0, 0.000000381493747206 / m.getElement(0, 43), 1e-5);
		assertEquals("error", 1.0, 8.95498106892E-08 / m.getElement(0, 44), 1e-5);
		assertEquals("error", 1.0, 0.00000116278522235 / m.getElement(0, 45), 1e-5);
		assertEquals("error", 1.0, -0.000000576354610461 / m.getElement(0, 47), 1e-5);
		assertEquals("error", 1.0, 0.00000141110527342 / m.getElement(0, 46), 1e-5);
		assertEquals("error", 1.0, 0.00000116144442596 / m.getElement(0, 48), 1e-5);
		assertEquals("error", 1.0, -0.000000337828950946 / m.getElement(0, 49), 1e-5);
		assertEquals("error", 1.0, -0.000000145120850756 / m.getElement(0, 50), 1e-5);
		assertEquals("error", 1.0, -0.000000699237833708 / m.getElement(0, 51), 1e-5);
		assertEquals("error", 1.0, 0.000000310940425128 / m.getElement(0, 53), 1e-5);
		assertEquals("error", 1.0, -0.000000898821535007 / m.getElement(0, 52), 1e-5);
		assertEquals("error", 1.0, 0.00000100250758318 / m.getElement(0, 54), 1e-5);
		assertEquals("error", 1.0, -0.000000133659130758 / m.getElement(0, 55), 1e-5);
		assertEquals("error", 1.0, -0.000000180499969256 / m.getElement(0, 56), 1e-5);
		assertEquals("error", 1.0, -0.000000908124843063 / m.getElement(0, 57), 1e-5);
		assertEquals("error", 1.0, 0.000000392076892153 / m.getElement(0, 59), 1e-5);
		assertEquals("error", 1.0, -0.000000840928724519 / m.getElement(0, 58), 1e-5);
		assertEquals("error", 1.0, 0.00000189135828414 / m.getElement(0, 60), 1e-5);
		assertEquals("error", 1.0, -7.72227607973E-09 / m.getElement(0, 61), 1e-5);
		assertEquals("error", 1.0, -0.000000602893922993 / m.getElement(0, 62), 1e-5);
		assertEquals("error", 1.0, -0.00000192898840207 / m.getElement(0, 63), 1e-5);
		assertEquals("error", 1.0, 0.000000658918579465 / m.getElement(0, 65), 1e-5);
		assertEquals("error", 1.0, -0.00000124843149121 / m.getElement(0, 64), 1e-5);
		assertEquals("error", 1.0, 0.00000236434330489 / m.getElement(0, 66), 1e-5);
		assertEquals("error", 1.0, -0.000000612587725883 / m.getElement(0, 67), 1e-5);
		assertEquals("error", 1.0, -0.000000512351833858 / m.getElement(0, 68), 1e-5);
		assertEquals("error", 1.0, -0.00000135411066302 / m.getElement(0, 69), 1e-5);
		assertEquals("error", 1.0, 0.000000495483556125 / m.getElement(0, 71), 1e-5);
		assertEquals("error", 1.0, -0.00000140738670157 / m.getElement(0, 70), 1e-5);
		assertEquals("error", 1.0, 0.00000102990531332 / m.getElement(0, 72), 1e-5);
		assertEquals("error", 1.0, -0.000000532463125662 / m.getElement(0, 73), 1e-5);
		assertEquals("error", 1.0, 0.000000345242080865 / m.getElement(0, 74), 1e-5);
		assertEquals("error", 1.0, -0.00000069120373323 / m.getElement(0, 75), 1e-5);
		assertEquals("error", 1.0, 0.000000466684477813 / m.getElement(0, 77), 1e-5);
		assertEquals("error", 1.0, -0.00000148876648412 / m.getElement(0, 76), 1e-5);
		assertEquals("error", 1.0, 0.000000822581679608 / m.getElement(0, 78), 1e-5);
		assertEquals("error", 1.0, -0.000000323207389236 / m.getElement(0, 79), 1e-5);
		assertEquals("error", 1.0, 0.000000272095637136 / m.getElement(0, 80), 1e-5);
		assertEquals("error", 1.0, -0.000000832089881945 / m.getElement(0, 81), 1e-5);
		assertEquals("error", 1.0, 0.000000553184866642 / m.getElement(0, 83), 1e-5);
		assertEquals("error", 1.0, -0.00000132707213806 / m.getElement(0, 82), 1e-5);
		assertEquals("error", 1.0, 0.0000013702545747 / m.getElement(0, 84), 1e-5);
		assertEquals("error", 1.0, -0.000000283570062183 / m.getElement(0, 85), 1e-5);
		assertEquals("error", 1.0, 0.000000109889487364 / m.getElement(0, 86), 1e-5);
		assertEquals("error", 1.0, -0.00000150674043857 / m.getElement(0, 87), 1e-5);
		assertEquals("error", 1.0, 0.000000895475719597 / m.getElement(0, 89), 1e-5);
		assertEquals("error", 1.0, -0.00000179802933933 / m.getElement(0, 88), 1e-5);
		assertEquals("error", 1.0, 0.00000188468999127 / m.getElement(0, 90), 1e-5);
		assertEquals("error", 1.0, -0.000000763960262638 / m.getElement(0, 91), 1e-5);
		assertEquals("error", 1.0, 0.000000183643659587 / m.getElement(0, 92), 1e-5);
		assertEquals("error", 1.0, -0.00000120427283069 / m.getElement(0, 93), 1e-5);
		assertEquals("error", 1.0, 0.000000721486193224 / m.getElement(0, 95), 1e-5);
		assertEquals("error", 1.0, -0.00000209883495584 / m.getElement(0, 94), 1e-5);
		assertEquals("error", 1.0, 0.00000190919158587 / m.getElement(0, 96), 1e-5);
		assertEquals("error", 1.0, -0.000000717210313838 / m.getElement(0, 97), 1e-5);
		assertEquals("error", 1.0, -0.000000116409609261 / m.getElement(0, 98), 1e-5);
		assertEquals("error", 1.0, -0.000000882976664986 / m.getElement(0, 99), 1e-5);
		assertEquals("error", 1.0, 0.000000436207635359 / m.getElement(0, 101), 1e-5);
		assertEquals("error", 1.0, -0.00000157547511163 / m.getElement(0, 100), 1e-5);
		assertEquals("error", 1.0, 0.00000076518958701 / m.getElement(0, 102), 1e-5);
		assertEquals("error", 1.0, -0.000000264725620063 / m.getElement(0, 103), 1e-5);
		assertEquals("error", 1.0, 6.46969267597E-08 / m.getElement(0, 104), 1e-5);
		assertEquals("error", 1.0, -0.00000057885658094 / m.getElement(0, 105), 1e-5);
		assertEquals("error", 1.0, 0.000000333281594657 / m.getElement(0, 107), 1e-5);
		assertEquals("error", 1.0, -0.000000884150939294 / m.getElement(0, 106), 1e-5);
		assertEquals("error", 1.0, 0.00000120096611603 / m.getElement(0, 108), 1e-5);
		assertEquals("error", 1.0, 2.02951253417E-08 / m.getElement(0, 109), 1e-5);
		assertEquals("error", 1.0, -0.000000202552823962 / m.getElement(0, 110), 1e-5);
		assertEquals("error", 1.0, -0.00000149838808855 / m.getElement(0, 111), 1e-5);
		assertEquals("error", 1.0, 0.000000724907659909 / m.getElement(0, 113), 1e-5);
		assertEquals("error", 1.0, -0.00000127406858591 / m.getElement(0, 112), 1e-5);
		assertEquals("error", 1.0, 0.00000249072720186 / m.getElement(0, 114), 1e-5);
		assertEquals("error", 1.0, -0.00000044863099283 / m.getElement(0, 115), 1e-5);
		assertEquals("error", 1.0, -0.000000474384977285 / m.getElement(0, 116), 1e-5);
		assertEquals("error", 1.0, -0.0000020083662584 / m.getElement(0, 117), 1e-5);
		assertEquals("error", 1.0, 0.000000874361789089 / m.getElement(0, 119), 1e-5);
		assertEquals("error", 1.0, -0.00000192161498057 / m.getElement(0, 118), 1e-5);
		assertEquals("error", 1.0, 0.000000217124842141 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, 0.000000316484552377 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, -9.45166203341E-08 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000810261779107 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, 0.00000054743589661 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000390622266731 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000108862804906 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00000036714209049 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -5.92550499709E-08 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.000000703365933354 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, 0.000000537278129095 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000347332486223 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, 0.00000015422662578 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, 0.000000524737278984 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, -9.03000858457E-08 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.000000967419473928 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, 0.000000763498126012 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.000000491193872051 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.00000017883321681 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, 0.000000631373302011 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, -0.000000157788390537 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.00000111020154458 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, 0.000000799468513255 / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0, -0.00000054821220757 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, 0.000000127992936312 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.000000293341101732 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 1.0, 5.57835357736E-08 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, -0.000000788918772268 / m.getElement(1, 27), 1e-5);
		assertEquals("error", 1.0, 0.000000721916946033 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 1.0, -0.000000467983361393 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, 2.45330857985E-08 / m.getElement(1, 30), 1e-5);
		assertEquals("error", 1.0, 0.000000327273673976 / m.getElement(1, 31), 1e-5);
		assertEquals("error", 1.0, 8.93517307125E-08 / m.getElement(1, 32), 1e-5);
		assertEquals("error", 1.0, -0.000000671564171786 / m.getElement(1, 33), 1e-5);
		assertEquals("error", 1.0, 0.000000704607401708 / m.getElement(1, 35), 1e-5);
		assertEquals("error", 1.0, -0.000000415532218889 / m.getElement(1, 34), 1e-5);
		assertEquals("error", 1.0, 5.90871538958E-08 / m.getElement(1, 36), 1e-5);
		assertEquals("error", 1.0, 0.000000655856233096 / m.getElement(1, 37), 1e-5);
		assertEquals("error", 1.0, -3.73600048859E-08 / m.getElement(1, 38), 1e-5);
		assertEquals("error", 1.0, -0.0000010529822008 / m.getElement(1, 39), 1e-5);
		assertEquals("error", 1.0, 0.000000918847848577 / m.getElement(1, 41), 1e-5);
		assertEquals("error", 1.0, -0.00000056830430635 / m.getElement(1, 40), 1e-5);
		assertEquals("error", 1.0, 0.000000148499076488 / m.getElement(1, 42), 1e-5);
		assertEquals("error", 1.0, 0.000000592100072006 / m.getElement(1, 43), 1e-5);
		assertEquals("error", 1.0, -5.54522155271E-08 / m.getElement(1, 44), 1e-5);
		assertEquals("error", 1.0, -0.00000112071727057 / m.getElement(1, 45), 1e-5);
		assertEquals("error", 1.0, 0.000000923144047224 / m.getElement(1, 47), 1e-5);
		assertEquals("error", 1.0, -0.000000576354610461 / m.getElement(1, 46), 1e-5);
		assertEquals("error", 1.0, -0.000000168912846731 / m.getElement(1, 48), 1e-5);
		assertEquals("error", 1.0, -0.000000270501231085 / m.getElement(1, 49), 1e-5);
		assertEquals("error", 1.0, 8.11813051564E-08 / m.getElement(1, 50), 1e-5);
		assertEquals("error", 1.0, 0.000000666609169283 / m.getElement(1, 51), 1e-5);
		assertEquals("error", 1.0, -0.000000444090181095 / m.getElement(1, 53), 1e-5);
		assertEquals("error", 1.0, 0.000000310940425128 / m.getElement(1, 52), 1e-5);
		assertEquals("error", 1.0, -0.000000117435219727 / m.getElement(1, 54), 1e-5);
		assertEquals("error", 1.0, -0.000000572431194693 / m.getElement(1, 55), 1e-5);
		assertEquals("error", 1.0, 0.000000155758192034 / m.getElement(1, 56), 1e-5);
		assertEquals("error", 1.0, 0.000000885366564907 / m.getElement(1, 57), 1e-5);
		assertEquals("error", 1.0, -0.000000599880033705 / m.getElement(1, 59), 1e-5);
		assertEquals("error", 1.0, 0.000000392076892153 / m.getElement(1, 58), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC15");

		m = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);

		assertEquals("error", 1.0, -0.000000816056222792 / m.getElement(1, 60), 1e-5);
		assertEquals("error", 1.0, 0.0000014260795023 / m.getElement(1, 61), 1e-5);
		assertEquals("error", 1.0, 0.000000588450443704 / m.getElement(1, 62), 1e-5);
		assertEquals("error", 1.0, 0.000000455291392598 / m.getElement(1, 63), 1e-5);
		assertEquals("error", 1.0, 0.00000217874174505 / m.getElement(1, 65), 1e-5);
		assertEquals("error", 1.0, 0.000000306445506362 / m.getElement(1, 64), 1e-5);
		assertEquals("error", 1.0, -0.000000791172291421 / m.getElement(1, 66), 1e-5);
		assertEquals("error", 1.0, 0.00000212259271211 / m.getElement(1, 67), 1e-5);
		assertEquals("error", 1.0, 0.000000272877786347 / m.getElement(1, 68), 1e-5);
		assertEquals("error", 1.0, 0.00000134441706995 / m.getElement(1, 69), 1e-5);
		assertEquals("error", 1.0, 0.000002536677505 / m.getElement(1, 71), 1e-5);
		assertEquals("error", 1.0, 0.000000768902175889 / m.getElement(1, 70), 1e-5);
		assertEquals("error", 1.0, -0.00000122052331026 / m.getElement(1, 72), 1e-5);
		assertEquals("error", 1.0, 0.00000358140567244 / m.getElement(1, 73), 1e-5);
		assertEquals("error", 1.0, -0.000000614638986456 / m.getElement(1, 74), 1e-5);
		assertEquals("error", 1.0, 0.0000004467407147 / m.getElement(1, 75), 1e-5);
		assertEquals("error", 1.0, 0.00000212092420071 / m.getElement(1, 77), 1e-5);
		assertEquals("error", 1.0, 0.000000159808556977 / m.getElement(1, 76), 1e-5);
		assertEquals("error", 1.0, -0.000000971192362134 / m.getElement(1, 78), 1e-5);
		assertEquals("error", 1.0, 0.00000300339040645 / m.getElement(1, 79), 1e-5);
		assertEquals("error", 1.0, -0.000000246903565031 / m.getElement(1, 80), 1e-5);
		assertEquals("error", 1.0, -0.000000702430890671 / m.getElement(1, 81), 1e-5);
		assertEquals("error", 1.0, 0.00000248475769429 / m.getElement(1, 83), 1e-5);
		assertEquals("error", 1.0, -0.000000315669933327 / m.getElement(1, 82), 1e-5);
		assertEquals("error", 1.0, -0.000000624243392787 / m.getElement(1, 84), 1e-5);
		assertEquals("error", 1.0, 0.00000215515341026 / m.getElement(1, 85), 1e-5);
		assertEquals("error", 1.0, -0.000000130612776092 / m.getElement(1, 86), 1e-5);
		assertEquals("error", 1.0, 0.000000568826195936 / m.getElement(1, 87), 1e-5);
		assertEquals("error", 1.0, 0.00000196760245456 / m.getElement(1, 89), 1e-5);
		assertEquals("error", 1.0, 0.000000226106775344 / m.getElement(1, 88), 1e-5);
		assertEquals("error", 1.0, -0.000000524825173929 / m.getElement(1, 90), 1e-5);
		assertEquals("error", 1.0, 0.00000362289053068 / m.getElement(1, 91), 1e-5);
		assertEquals("error", 1.0, -0.000000865428183156 / m.getElement(1, 92), 1e-5);
		assertEquals("error", 1.0, 0.00000241005024288 / m.getElement(1, 93), 1e-5);
		assertEquals("error", 1.0, 0.00000239958448301 / m.getElement(1, 95), 1e-5);
		assertEquals("error", 1.0, 0.000000775749216248 / m.getElement(1, 94), 1e-5);
		assertEquals("error", 1.0, -0.00000103566504696 / m.getElement(1, 96), 1e-5);
		assertEquals("error", 1.0, 0.00000349871768391 / m.getElement(1, 97), 1e-5);
		assertEquals("error", 1.0, -0.000000498393205649 / m.getElement(1, 98), 1e-5);
		assertEquals("error", 1.0, 0.00000159368325065 / m.getElement(1, 99), 1e-5);
		assertEquals("error", 1.0, 0.00000253225627978 / m.getElement(1, 101), 1e-5);
		assertEquals("error", 1.0, 0.000000665583306007 / m.getElement(1, 100), 1e-5);
		assertEquals("error", 1.0, -0.00000128269878033 / m.getElement(1, 102), 1e-5);
		assertEquals("error", 1.0, 0.00000308781744775 / m.getElement(1, 103), 1e-5);
		assertEquals("error", 1.0, -6.59488751643E-08 / m.getElement(1, 104), 1e-5);
		assertEquals("error", 1.0, -0.000000406671824901 / m.getElement(1, 105), 1e-5);
		assertEquals("error", 1.0, 0.00000264114571104 / m.getElement(1, 107), 1e-5);
		assertEquals("error", 1.0, -0.000000210951150884 / m.getElement(1, 106), 1e-5);
		assertEquals("error", 1.0, -0.000000919157784056 / m.getElement(1, 108), 1e-5);
		assertEquals("error", 1.0, 0.00000209778884485 / m.getElement(1, 109), 1e-5);
		assertEquals("error", 1.0, 0.000000382993547734 / m.getElement(1, 110), 1e-5);
		assertEquals("error", 1.0, -0.000000471223966382 / m.getElement(1, 111), 1e-5);
		assertEquals("error", 1.0, 0.00000259990127975 / m.getElement(1, 113), 1e-5);
		assertEquals("error", 1.0, -0.000000296757028648 / m.getElement(1, 112), 1e-5);
		assertEquals("error", 1.0, -0.000000414471716769 / m.getElement(1, 114), 1e-5);
		assertEquals("error", 1.0, 0.00000235357003512 / m.getElement(1, 115), 1e-5);
		assertEquals("error", 1.0, -9.10232979297E-08 / m.getElement(1, 116), 1e-5);
		assertEquals("error", 1.0, 0.00000195768428867 / m.getElement(1, 117), 1e-5);
		assertEquals("error", 1.0, 0.00000257695376669 / m.getElement(1, 119), 1e-5);
		assertEquals("error", 1.0, 0.000000964390397738 / m.getElement(1, 118), 1e-5);
		assertEquals("error", 1.0, 0.000000770037451236 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000000286726215644 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.00000168881898469 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.000000411219392329 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, -0.00000206587811518 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.000000689791685897 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, 0.000000908309593406 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, -0.000000300977273578 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.00000178846009389 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, -5.20594893948E-08 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.00000203993095347 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, -0.000000099271702093 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.000000857926132325 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, -0.000000205791544433 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.00000188340983765 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -4.68019371257E-08 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, -0.00000208948742604 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, -0.000000167439200803 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, 0.000000728084634651 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, -0.000000172434558968 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, -0.00000178711635066 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -0.000000449875014559 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, -0.00000205232470323 / m.getElement(2, 23), 1e-5);
		assertEquals("error", 1.0, -0.000000702064417842 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 0.000000588038519409 / m.getElement(2, 24), 1e-5);
		assertEquals("error", 1.0, -0.000000444694117748 / m.getElement(2, 25), 1e-5);
		assertEquals("error", 1.0, -0.00000120592931623 / m.getElement(2, 26), 1e-5);
		assertEquals("error", 1.0, -0.000000407424022671 / m.getElement(2, 27), 1e-5);
		assertEquals("error", 1.0, -0.00000190189900487 / m.getElement(2, 29), 1e-5);
		assertEquals("error", 1.0, -0.00000064629271982 / m.getElement(2, 28), 1e-5);
		assertEquals("error", 1.0, 0.000000756785807927 / m.getElement(2, 30), 1e-5);
		assertEquals("error", 1.0, -0.000000466988568772 / m.getElement(2, 31), 1e-5);
		assertEquals("error", 1.0, -0.00000135057902163 / m.getElement(2, 32), 1e-5);
		assertEquals("error", 1.0, 3.36014830845E-09 / m.getElement(2, 33), 1e-5);
		assertEquals("error", 1.0, -0.0000019543117071 / m.getElement(2, 35), 1e-5);
		assertEquals("error", 1.0, 4.93742034161E-09 / m.getElement(2, 34), 1e-5);
		assertEquals("error", 1.0, 0.000000771128815324 / m.getElement(2, 36), 1e-5);
		assertEquals("error", 1.0, -0.000000288248766657 / m.getElement(2, 37), 1e-5);
		assertEquals("error", 1.0, -0.00000156975621202 / m.getElement(2, 38), 1e-5);
		assertEquals("error", 1.0, -0.000000094037760194 / m.getElement(2, 39), 1e-5);
		assertEquals("error", 1.0, -0.00000188305602703 / m.getElement(2, 41), 1e-5);
		assertEquals("error", 1.0, -0.000000181977740922 / m.getElement(2, 40), 1e-5);
		assertEquals("error", 1.0, 0.000000638919176333 / m.getElement(2, 42), 1e-5);
		assertEquals("error", 1.0, -0.000000283360297896 / m.getElement(2, 43), 1e-5);
		assertEquals("error", 1.0, -0.00000144759336187 / m.getElement(2, 44), 1e-5);
		assertEquals("error", 1.0, -0.00000036604615179 / m.getElement(2, 45), 1e-5);
		assertEquals("error", 1.0, -0.00000185774111483 / m.getElement(2, 47), 1e-5);
		assertEquals("error", 1.0, -0.00000052972213625 / m.getElement(2, 46), 1e-5);
		assertEquals("error", 1.0, -0.00000107409107727 / m.getElement(2, 48), 1e-5);
		assertEquals("error", 1.0, 0.000000398069764508 / m.getElement(2, 49), 1e-5);
		assertEquals("error", 1.0, 0.00000200841448747 / m.getElement(2, 50), 1e-5);
		assertEquals("error", 1.0, 0.000000232329562846 / m.getElement(2, 51), 1e-5);
		assertEquals("error", 1.0, 0.00000236041331967 / m.getElement(2, 53), 1e-5);
		assertEquals("error", 1.0, 0.000000376589517938 / m.getElement(2, 52), 1e-5);
		assertEquals("error", 1.0, -0.00000141326743272 / m.getElement(2, 54), 1e-5);
		assertEquals("error", 1.0, 4.83959786655E-08 / m.getElement(2, 55), 1e-5);
		assertEquals("error", 1.0, 0.00000311734337213 / m.getElement(2, 56), 1e-5);
		assertEquals("error", 1.0, -0.000000125588002187 / m.getElement(2, 57), 1e-5);
		assertEquals("error", 1.0, 0.00000281313102179 / m.getElement(2, 59), 1e-5);
		assertEquals("error", 1.0, -0.000000195787820641 / m.getElement(2, 58), 1e-5);
		assertEquals("error", 1.0, -0.0000012062983059 / m.getElement(2, 60), 1e-5);
		assertEquals("error", 1.0, -0.000000236674057083 / m.getElement(2, 61), 1e-5);
		assertEquals("error", 1.0, 0.00000307457773926 / m.getElement(2, 62), 1e-5);
		assertEquals("error", 1.0, 0.000000306445506362 / m.getElement(2, 63), 1e-5);
		assertEquals("error", 1.0, 0.00000236266154375 / m.getElement(2, 65), 1e-5);
		assertEquals("error", 1.0, 0.000000639686928545 / m.getElement(2, 64), 1e-5);
		assertEquals("error", 1.0, -0.000000944758449595 / m.getElement(2, 66), 1e-5);
		assertEquals("error", 1.0, 2.59746370765E-08 / m.getElement(2, 67), 1e-5);
		assertEquals("error", 1.0, 0.00000261475528622 / m.getElement(2, 68), 1e-5);
		assertEquals("error", 1.0, 0.000000768902175889 / m.getElement(2, 69), 1e-5);
		assertEquals("error", 1.0, 0.00000264786826931 / m.getElement(2, 71), 1e-5);
		assertEquals("error", 1.0, 0.00000137967659377 / m.getElement(2, 70), 1e-5);
		assertEquals("error", 1.0, -0.000000695917712647 / m.getElement(2, 72), 1e-5);
		assertEquals("error", 1.0, 0.000000690097160031 / m.getElement(2, 73), 1e-5);
		assertEquals("error", 1.0, 0.000000972339480755 / m.getElement(2, 74), 1e-5);
		assertEquals("error", 1.0, 0.000000159808556977 / m.getElement(2, 75), 1e-5);
		assertEquals("error", 1.0, 0.00000197048601094 / m.getElement(2, 77), 1e-5);
		assertEquals("error", 1.0, 0.00000023893769914 / m.getElement(2, 76), 1e-5);
		assertEquals("error", 1.0, -0.000000832929089363 / m.getElement(2, 78), 1e-5);
		assertEquals("error", 1.0, 0.000000543765070698 / m.getElement(2, 79), 1e-5);
		assertEquals("error", 1.0, 0.00000160029810877 / m.getElement(2, 80), 1e-5);
		assertEquals("error", 1.0, -0.000000315669933327 / m.getElement(2, 81), 1e-5);
		assertEquals("error", 1.0, 0.0000023960323798 / m.getElement(2, 83), 1e-5);
		assertEquals("error", 1.0, -0.000000427388765252 / m.getElement(2, 82), 1e-5);
		assertEquals("error", 1.0, -0.000000607132733559 / m.getElement(2, 84), 1e-5);
		assertEquals("error", 1.0, 0.000000301435563947 / m.getElement(2, 85), 1e-5);
		assertEquals("error", 1.0, 0.00000143118738711 / m.getElement(2, 86), 1e-5);
		assertEquals("error", 1.0, 0.000000226106775344 / m.getElement(2, 87), 1e-5);
		assertEquals("error", 1.0, 0.00000194237627732 / m.getElement(2, 89), 1e-5);
		assertEquals("error", 1.0, 0.000000407370827799 / m.getElement(2, 88), 1e-5);
		assertEquals("error", 1.0, -0.000000481888661284 / m.getElement(2, 90), 1e-5);
		assertEquals("error", 1.0, 0.000000465302463711 / m.getElement(2, 91), 1e-5);
		assertEquals("error", 1.0, 0.0000013231872967 / m.getElement(2, 92), 1e-5);
		assertEquals("error", 1.0, 0.000000775749216248 / m.getElement(2, 93), 1e-5);
		assertEquals("error", 1.0, 0.00000243975037775 / m.getElement(2, 95), 1e-5);
		assertEquals("error", 1.0, 0.00000133672697276 / m.getElement(2, 94), 1e-5);
		assertEquals("error", 1.0, -0.000000718237468149 / m.getElement(2, 96), 1e-5);
		assertEquals("error", 1.0, 0.000000608188529256 / m.getElement(2, 97), 1e-5);
		assertEquals("error", 1.0, 0.00000140975033329 / m.getElement(2, 98), 1e-5);
		assertEquals("error", 1.0, 0.000000665583306007 / m.getElement(2, 99), 1e-5);
		assertEquals("error", 1.0, 0.00000241007320736 / m.getElement(2, 101), 1e-5);
		assertEquals("error", 1.0, 0.000000980193360725 / m.getElement(2, 100), 1e-5);
		assertEquals("error", 1.0, -0.00000103363236387 / m.getElement(2, 102), 1e-5);
		assertEquals("error", 1.0, 0.000000650796634289 / m.getElement(2, 103), 1e-5);
		assertEquals("error", 1.0, 0.00000172730994037 / m.getElement(2, 104), 1e-5);
		assertEquals("error", 1.0, -0.000000210951150884 / m.getElement(2, 105), 1e-5);
		assertEquals("error", 1.0, 0.00000250870444475 / m.getElement(2, 107), 1e-5);
		assertEquals("error", 1.0, -0.000000277548761905 / m.getElement(2, 106), 1e-5);
		assertEquals("error", 1.0, -0.00000112227002102 / m.getElement(2, 108), 1e-5);
		assertEquals("error", 1.0, 8.67558731015E-08 / m.getElement(2, 109), 1e-5);
		assertEquals("error", 1.0, 0.00000273313554844 / m.getElement(2, 110), 1e-5);
		assertEquals("error", 1.0, -0.000000296757028648 / m.getElement(2, 111), 1e-5);
		assertEquals("error", 1.0, 0.00000269481037016 / m.getElement(2, 113), 1e-5);
		assertEquals("error", 1.0, -0.000000505263912954 / m.getElement(2, 112), 1e-5);
		assertEquals("error", 1.0, -0.00000053078746502 / m.getElement(2, 114), 1e-5);
		assertEquals("error", 1.0, -0.000000026032506928 / m.getElement(2, 115), 1e-5);
		assertEquals("error", 1.0, 0.00000231512858062 / m.getElement(2, 116), 1e-5);
		assertEquals("error", 1.0, 0.000000964390397738 / m.getElement(2, 117), 1e-5);
		assertEquals("error", 1.0, 0.0000026448524676 / m.getElement(2, 119), 1e-5);
		assertEquals("error", 1.0, 0.00000182744787162 / m.getElement(2, 118), 1e-5);

	}

	/**  */
	public void testStronglySingularIntegrationIn2D() {

		IMatrix m;
		BemNode cp;
		BemBoundaryElement e;

		// --------------------------------------------------------

		e = (BemBoundaryElement) model.getElement("E1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N10");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		e = (BemBoundaryElement) model.getElement("E2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("N1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		m = BemStronglySingularIntegrator.integrateShapeFundSol2DBoundaryElements(FundamentalSolution.T, e, cp, fs);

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

		IMatrix m;
		BemNode cp;
		BemDomainCell c;

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C1");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC1");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0616184642289 / m.getElement(0, 0), 1e-5);
		assertEquals("error", 1.0, 0.0227854348151 / m.getElement(0, 1), 1e-5);
		assertEquals("error", 1.0, 0.0278333801371 / m.getElement(0, 2), 1e-5);
		assertEquals("error", 1.0, -0.128164207354 / m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.0, -0.0299014813064 / m.getElement(0, 5), 1e-5);
		assertEquals("error", 1.0, -0.08383459347 / m.getElement(0, 4), 1e-5);
		assertEquals("error", 1.0, -0.00945150037596 / m.getElement(0, 6), 1e-5);
		assertEquals("error", 1.0, 0.00215914923561 / m.getElement(0, 7), 1e-5);
		assertEquals("error", 1.0, 0.00271803244651 / m.getElement(0, 8), 1e-5);
		assertEquals("error", 1.0, -0.00725062268582 / m.getElement(0, 9), 1e-5);
		assertEquals("error", 1.0, -0.00277004592143 / m.getElement(0, 11), 1e-5);
		assertEquals("error", 1.0, -0.00608345466176 / m.getElement(0, 10), 1e-5);
		assertEquals("error", 1.0, -0.00112256727182 / m.getElement(0, 12), 1e-5);
		assertEquals("error", 1.0, -0.00396172236982 / m.getElement(0, 13), 1e-5);
		assertEquals("error", 1.0, 0.00254236517898 / m.getElement(0, 14), 1e-5);
		assertEquals("error", 1.0, -0.0098020597185 / m.getElement(0, 15), 1e-5);
		assertEquals("error", 1.0, -0.00342566645541 / m.getElement(0, 17), 1e-5);
		assertEquals("error", 1.0, -0.00437769072108 / m.getElement(0, 16), 1e-5);
		assertEquals("error", 1.0, 0.00574988118181 / m.getElement(0, 18), 1e-5);
		assertEquals("error", 1.0, -0.00210358295364 / m.getElement(0, 19), 1e-5);
		assertEquals("error", 1.0, -0.000868018628685 / m.getElement(0, 20), 1e-5);
		assertEquals("error", 1.0, -0.0026630817317 / m.getElement(0, 21), 1e-5);
		assertEquals("error", 1.0, -0.00197145477497 / m.getElement(0, 23), 1e-5);
		assertEquals("error", 1.0, -0.00176081279993 / m.getElement(0, 22), 1e-5);
		assertEquals("error", 1.0, 0.00309681081018 / m.getElement(0, 24), 1e-5);
		assertEquals("error", 1.0, -0.000251330145844 / m.getElement(0, 25), 1e-5);
		assertEquals("error", 1.0, -0.00204537497706 / m.getElement(0, 26), 1e-5);
		assertEquals("error", 1.0, -0.00156874596429 / m.getElement(0, 27), 1e-5);
		assertEquals("error", 1.0, -0.0017234688178 / m.getElement(0, 29), 1e-5);
		assertEquals("error", 1.0, -0.00208393528113 / m.getElement(0, 28), 1e-5);
		assertEquals("error", 1.0, -0.00188954469693 / m.getElement(0, 30), 1e-5);
		assertEquals("error", 1.0, 0.00170360600473 / m.getElement(0, 31), 1e-5);
		assertEquals("error", 1.0, -0.00210097415964 / m.getElement(0, 32), 1e-5);
		assertEquals("error", 1.0, -0.00420653392095 / m.getElement(0, 33), 1e-5);
		assertEquals("error", 1.0, -0.00302423594073 / m.getElement(0, 35), 1e-5);
		assertEquals("error", 1.0, -0.00665447549415 / m.getElement(0, 34), 1e-5);
		assertEquals("error", 1.0, 0.00229815112077 / m.getElement(0, 36), 1e-5);
		assertEquals("error", 1.0, -0.00177506228448 / m.getElement(0, 37), 1e-5);
		assertEquals("error", 1.0, -0.00151092012627 / m.getElement(0, 38), 1e-5);
		assertEquals("error", 1.0, -0.00546468043513 / m.getElement(0, 39), 1e-5);
		assertEquals("error", 1.0, -0.00409091308342 / m.getElement(0, 41), 1e-5);
		assertEquals("error", 1.0, -0.00493205782087 / m.getElement(0, 40), 1e-5);
		assertEquals("error", 1.0, 0.00577043243057 / m.getElement(0, 42), 1e-5);
		assertEquals("error", 1.0, -0.001396652657 / m.getElement(0, 43), 1e-5);
		assertEquals("error", 1.0, -0.0016398196526 / m.getElement(0, 44), 1e-5);
		assertEquals("error", 1.0, -0.0013532211545 / m.getElement(0, 45), 1e-5);
		assertEquals("error", 1.0, -0.00158750891617 / m.getElement(0, 47), 1e-5);
		assertEquals("error", 1.0, -0.00122170406151 / m.getElement(0, 46), 1e-5);
		assertEquals("error", 1.0, 0.0298932765153 / m.getElement(1, 0), 1e-5);
		assertEquals("error", 1.0, -0.0972556189576 / m.getElement(1, 1), 1e-5);
		assertEquals("error", 1.0, 0.0415667777895 / m.getElement(1, 2), 1e-5);
		assertEquals("error", 1.0, -0.121618308646 / m.getElement(1, 3), 1e-5);
		assertEquals("error", 1.0, -0.0574352985436 / m.getElement(1, 5), 1e-5);
		assertEquals("error", 1.0, -0.0197389392848 / m.getElement(1, 4), 1e-5);
		assertEquals("error", 1.0, -0.00101367688676 / m.getElement(1, 6), 1e-5);
		assertEquals("error", 1.0, 0.00337855850581 / m.getElement(1, 7), 1e-5);
		assertEquals("error", 1.0, -0.000334541854072 / m.getElement(1, 8), 1e-5);
		assertEquals("error", 1.0, -0.00130823159873 / m.getElement(1, 9), 1e-5);
		assertEquals("error", 1.0, -0.00060506941352 / m.getElement(1, 11), 1e-5);
		assertEquals("error", 1.0, -0.000727416941642 / m.getElement(1, 10), 1e-5);
		assertEquals("error", 1.0, -0.00419833631281 / m.getElement(1, 12), 1e-5);
		assertEquals("error", 1.0, -0.000472008009387 / m.getElement(1, 13), 1e-5);
		assertEquals("error", 1.0, 0.00262096316942 / m.getElement(1, 14), 1e-5);
		assertEquals("error", 1.0, -0.00906631328784 / m.getElement(1, 15), 1e-5);
		assertEquals("error", 1.0, -0.002788193421 / m.getElement(1, 17), 1e-5);
		assertEquals("error", 1.0, -0.00278689912946 / m.getElement(1, 16), 1e-5);
		assertEquals("error", 1.0, 0.0025159371649 / m.getElement(1, 18), 1e-5);
		assertEquals("error", 1.0, -0.014060408363 / m.getElement(1, 19), 1e-5);
		assertEquals("error", 1.0, 0.00470660687736 / m.getElement(1, 20), 1e-5);
		assertEquals("error", 1.0, -0.0114448912829 / m.getElement(1, 21), 1e-5);
		assertEquals("error", 1.0, -0.00631693255818 / m.getElement(1, 23), 1e-5);
		assertEquals("error", 1.0, -0.00378757561867 / m.getElement(1, 22), 1e-5);
		assertEquals("error", 1.0, -0.000756751577287 / m.getElement(1, 24), 1e-5);
		assertEquals("error", 1.0, 0.00291785410718 / m.getElement(1, 25), 1e-5);
		assertEquals("error", 1.0, -0.00030889508736 / m.getElement(1, 26), 1e-5);
		assertEquals("error", 1.0, -0.000970151771308 / m.getElement(1, 27), 1e-5);
		assertEquals("error", 1.0, -0.000754893449528 / m.getElement(1, 29), 1e-5);
		assertEquals("error", 1.0, -0.000683257945264 / m.getElement(1, 28), 1e-5);
		assertEquals("error", 1.0, -0.000705225672184 / m.getElement(1, 30), 1e-5);
		assertEquals("error", 1.0, 0.00392125922577 / m.getElement(1, 31), 1e-5);
		assertEquals("error", 1.0, -0.00048864373103 / m.getElement(1, 32), 1e-5);
		assertEquals("error", 1.0, -0.000204663526523 / m.getElement(1, 33), 1e-5);
		assertEquals("error", 1.0, -0.0000452301776283 / m.getElement(1, 35), 1e-5);
		assertEquals("error", 1.0, -0.00010178246246 / m.getElement(1, 34), 1e-5);
		assertEquals("error", 1.0, -0.00243142918425 / m.getElement(1, 36), 1e-5);
		assertEquals("error", 1.0, 0.00377132178944 / m.getElement(1, 37), 1e-5);
		assertEquals("error", 1.0, -0.000961409124207 / m.getElement(1, 38), 1e-5);
		assertEquals("error", 1.0, -0.00383575362213 / m.getElement(1, 39), 1e-5);
		assertEquals("error", 1.0, -0.00265834100158 / m.getElement(1, 41), 1e-5);
		assertEquals("error", 1.0, -0.00301960782315 / m.getElement(1, 40), 1e-5);
		assertEquals("error", 1.0, 0.000747384350502 / m.getElement(1, 42), 1e-5);
		assertEquals("error", 1.0, -0.000655025845989 / m.getElement(1, 43), 1e-5);
		assertEquals("error", 1.0, -0.00182149582772 / m.getElement(1, 44), 1e-5);
		assertEquals("error", 1.0, -0.00515805146085 / m.getElement(1, 45), 1e-5);
		assertEquals("error", 1.0, -0.00612321505917 / m.getElement(1, 47), 1e-5);
		assertEquals("error", 1.0, -0.00367243257643 / m.getElement(1, 46), 1e-5);

		// --------------------------------------------------------

		c = (BemDomainCell) model.getElement("C2");

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC2");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, 0.00225918723527 / m.getElement(2, 0), 1e-5);
		assertEquals("error", 1.0, -0.000228144669588 / m.getElement(2, 1), 1e-5);
		assertEquals("error", 1.0, -0.0023356977791 / m.getElement(2, 2), 1e-5);
		assertEquals("error", 1.0, -0.0016209935354 / m.getElement(2, 3), 1e-5);
		assertEquals("error", 1.0, 0.00122883245828 / m.getElement(2, 5), 1e-5);
		assertEquals("error", 1.0, -0.00235097186541 / m.getElement(2, 4), 1e-5);
		assertEquals("error", 1.0, -0.00416415951622 / m.getElement(2, 6), 1e-5);
		assertEquals("error", 1.0, 0.0183842573569 / m.getElement(2, 7), 1e-5);
		assertEquals("error", 1.0, -0.0166933034408 / m.getElement(2, 8), 1e-5);
		assertEquals("error", 1.0, 0.0370180267549 / m.getElement(2, 9), 1e-5);
		assertEquals("error", 1.0, -0.0891114611888 / m.getElement(2, 11), 1e-5);
		assertEquals("error", 1.0, 0.0991924119941 / m.getElement(2, 10), 1e-5);
		assertEquals("error", 1.0, 0.00153915817114 / m.getElement(2, 12), 1e-5);
		assertEquals("error", 1.0, 0.000745683022423 / m.getElement(2, 13), 1e-5);
		assertEquals("error", 1.0, -0.00261289508422 / m.getElement(2, 14), 1e-5);
		assertEquals("error", 1.0, -0.0021346611348 / m.getElement(2, 15), 1e-5);
		assertEquals("error", 1.0, 0.00182562090899 / m.getElement(2, 17), 1e-5);
		assertEquals("error", 1.0, -0.0021456035148 / m.getElement(2, 16), 1e-5);
		assertEquals("error", 1.0, 0.00237995555767 / m.getElement(2, 18), 1e-5);
		assertEquals("error", 1.0, 0.000464803154272 / m.getElement(2, 19), 1e-5);
		assertEquals("error", 1.0, -0.00360276475144 / m.getElement(2, 20), 1e-5);
		assertEquals("error", 1.0, -0.00209891064531 / m.getElement(2, 21), 1e-5);
		assertEquals("error", 1.0, 0.00140409822618 / m.getElement(2, 23), 1e-5);
		assertEquals("error", 1.0, -0.00205024056468 / m.getElement(2, 22), 1e-5);
		assertEquals("error", 1.0, 0.00217392853354 / m.getElement(2, 24), 1e-5);
		assertEquals("error", 1.0, -0.000476434572554 / m.getElement(2, 25), 1e-5);
		assertEquals("error", 1.0, -0.00100792227003 / m.getElement(2, 26), 1e-5);
		assertEquals("error", 1.0, -0.00257634455848 / m.getElement(2, 27), 1e-5);
		assertEquals("error", 1.0, 0.00267893880573 / m.getElement(2, 29), 1e-5);
		assertEquals("error", 1.0, -0.00393951805665 / m.getElement(2, 28), 1e-5);
		assertEquals("error", 1.0, 0.00192645787821 / m.getElement(2, 30), 1e-5);
		assertEquals("error", 1.0, -0.000297616619797 / m.getElement(2, 31), 1e-5);
		assertEquals("error", 1.0, -0.000687298577822 / m.getElement(2, 32), 1e-5);
		assertEquals("error", 1.0, -0.00260109313595 / m.getElement(2, 33), 1e-5);
		assertEquals("error", 1.0, 0.00289735304384 / m.getElement(2, 35), 1e-5);
		assertEquals("error", 1.0, -0.00419469263647 / m.getElement(2, 34), 1e-5);
		assertEquals("error", 1.0, 0.00188084688685 / m.getElement(2, 36), 1e-5);
		assertEquals("error", 1.0, 0.00000438063621269 / m.getElement(2, 37), 1e-5);
		assertEquals("error", 1.0, -0.00146643828142 / m.getElement(2, 38), 1e-5);
		assertEquals("error", 1.0, -0.00285860300126 / m.getElement(2, 39), 1e-5);
		assertEquals("error", 1.0, 0.00286615061389 / m.getElement(2, 41), 1e-5);
		assertEquals("error", 1.0, -0.00395065857101 / m.getElement(2, 40), 1e-5);
		assertEquals("error", 1.0, 0.00224986011517 / m.getElement(2, 42), 1e-5);
		assertEquals("error", 1.0, 0.000060801279552 / m.getElement(2, 43), 1e-5);
		assertEquals("error", 1.0, -0.00215032082965 / m.getElement(2, 44), 1e-5);
		assertEquals("error", 1.0, -0.00269350919373 / m.getElement(2, 45), 1e-5);
		assertEquals("error", 1.0, 0.00270978569024 / m.getElement(2, 47), 1e-5);
		assertEquals("error", 1.0, -0.00379235270397 / m.getElement(2, 46), 1e-5);
		assertEquals("error", 1.0, -0.00181298142052 / m.getElement(2, 48), 1e-5);
		assertEquals("error", 1.0, 0.000187014180655 / m.getElement(2, 49), 1e-5);
		assertEquals("error", 1.0, 0.00196158593695 / m.getElement(2, 50), 1e-5);
		assertEquals("error", 1.0, 0.00134553575795 / m.getElement(2, 51), 1e-5);
		assertEquals("error", 1.0, -0.00105372379187 / m.getElement(2, 53), 1e-5);
		assertEquals("error", 1.0, 0.00192481656122 / m.getElement(2, 52), 1e-5);
		assertEquals("error", 1.0, -0.00145815461884 / m.getElement(2, 54), 1e-5);
		assertEquals("error", 1.0, -0.000256885639385 / m.getElement(2, 55), 1e-5);
		assertEquals("error", 1.0, 0.00233532049355 / m.getElement(2, 56), 1e-5);
		assertEquals("error", 1.0, 0.00154823660864 / m.getElement(2, 57), 1e-5);
		assertEquals("error", 1.0, -0.00135258288439 / m.getElement(2, 59), 1e-5);
		assertEquals("error", 1.0, 0.00179839347607 / m.getElement(2, 58), 1e-5);
		assertEquals("error", 1.0, -0.00176434242048 / m.getElement(2, 60), 1e-5);
		assertEquals("error", 1.0, -0.000739217686853 / m.getElement(2, 61), 1e-5);
		assertEquals("error", 1.0, 0.00496182303672 / m.getElement(2, 62), 1e-5);
		assertEquals("error", 1.0, 0.0012806053343 / m.getElement(2, 63), 1e-5);
		assertEquals("error", 1.0, -0.000989313283437 / m.getElement(2, 65), 1e-5);
		assertEquals("error", 1.0, 0.00126628231728 / m.getElement(2, 64), 1e-5);
		assertEquals("error", 1.0, -0.00221173264313 / m.getElement(2, 66), 1e-5);
		assertEquals("error", 1.0, -0.000245379048828 / m.getElement(2, 67), 1e-5);
		assertEquals("error", 1.0, 0.00400051157644 / m.getElement(2, 68), 1e-5);
		assertEquals("error", 1.0, 0.00132376377765 / m.getElement(2, 69), 1e-5);
		assertEquals("error", 1.0, -0.000806223849746 / m.getElement(2, 71), 1e-5);
		assertEquals("error", 1.0, 0.0014012781692 / m.getElement(2, 70), 1e-5);
		assertEquals("error", 1.0, -0.002126612997 / m.getElement(2, 72), 1e-5);
		assertEquals("error", 1.0, 0.00200546431 / m.getElement(2, 73), 1e-5);
		assertEquals("error", 1.0, -0.00231441471795 / m.getElement(2, 74), 1e-5);
		assertEquals("error", 1.0, 0.00324802572014 / m.getElement(2, 75), 1e-5);
		assertEquals("error", 1.0, -0.00419067424859 / m.getElement(2, 77), 1e-5);
		assertEquals("error", 1.0, 0.00727254029625 / m.getElement(2, 76), 1e-5);
		assertEquals("error", 1.0, -0.000807020435963 / m.getElement(2, 78), 1e-5);
		assertEquals("error", 1.0, 0.000625670291669 / m.getElement(2, 79), 1e-5);
		assertEquals("error", 1.0, -0.00224142950951 / m.getElement(2, 80), 1e-5);
		assertEquals("error", 1.0, 0.00383120460402 / m.getElement(2, 81), 1e-5);
		assertEquals("error", 1.0, -0.00574720195945 / m.getElement(2, 83), 1e-5);
		assertEquals("error", 1.0, 0.00639155796536 / m.getElement(2, 82), 1e-5);
		assertEquals("error", 1.0, -0.00219181126868 / m.getElement(2, 84), 1e-5);
		assertEquals("error", 1.0, -0.00102955130025 / m.getElement(2, 85), 1e-5);
		assertEquals("error", 1.0, 0.00207399016223 / m.getElement(2, 86), 1e-5);
		assertEquals("error", 1.0, 0.00475178632162 / m.getElement(2, 87), 1e-5);
		assertEquals("error", 1.0, -0.00534160712791 / m.getElement(2, 89), 1e-5);
		assertEquals("error", 1.0, 0.00592453404866 / m.getElement(2, 88), 1e-5);
		assertEquals("error", 1.0, -0.00392532450862 / m.getElement(2, 90), 1e-5);
		assertEquals("error", 1.0, 0.000996490590518 / m.getElement(2, 91), 1e-5);
		assertEquals("error", 1.0, 0.00159184600595 / m.getElement(2, 92), 1e-5);
		assertEquals("error", 1.0, 0.00392770598317 / m.getElement(2, 93), 1e-5);
		assertEquals("error", 1.0, -0.00391763437408 / m.getElement(2, 95), 1e-5);
		assertEquals("error", 1.0, 0.00662539191961 / m.getElement(2, 94), 1e-5);
		assertEquals("error", 1.0, -0.0034076605791 / m.getElement(2, 96), 1e-5);
		assertEquals("error", 1.0, 0.00068033991368 / m.getElement(2, 97), 1e-5);
		assertEquals("error", 1.0, 0.0027694350411 / m.getElement(2, 98), 1e-5);
		assertEquals("error", 1.0, 0.00203253290332 / m.getElement(2, 99), 1e-5);
		assertEquals("error", 1.0, -0.00154515305141 / m.getElement(2, 101), 1e-5);
		assertEquals("error", 1.0, 0.00342142349698 / m.getElement(2, 100), 1e-5);
		assertEquals("error", 1.0, -0.00152648363329 / m.getElement(2, 102), 1e-5);
		assertEquals("error", 1.0, 0.000504218815288 / m.getElement(2, 103), 1e-5);
		assertEquals("error", 1.0, 0.00024349194722 / m.getElement(2, 104), 1e-5);
		assertEquals("error", 1.0, 0.0020935697942 / m.getElement(2, 105), 1e-5);
		assertEquals("error", 1.0, -0.00231953747876 / m.getElement(2, 107), 1e-5);
		assertEquals("error", 1.0, 0.00348293453223 / m.getElement(2, 106), 1e-5);
		assertEquals("error", 1.0, -0.00172203917532 / m.getElement(2, 108), 1e-5);
		assertEquals("error", 1.0, -0.00151701963725 / m.getElement(2, 109), 1e-5);
		assertEquals("error", 1.0, 0.00393351063985 / m.getElement(2, 110), 1e-5);
		assertEquals("error", 1.0, 0.00304352491086 / m.getElement(2, 111), 1e-5);
		assertEquals("error", 1.0, -0.00286881746789 / m.getElement(2, 113), 1e-5);
		assertEquals("error", 1.0, 0.00291604096253 / m.getElement(2, 112), 1e-5);
		assertEquals("error", 1.0, -0.00314274475879 / m.getElement(2, 114), 1e-5);
		assertEquals("error", 1.0, -0.000921264539156 / m.getElement(2, 115), 1e-5);
		assertEquals("error", 1.0, 0.00552442888207 / m.getElement(2, 116), 1e-5);
		assertEquals("error", 1.0, 0.00281680541487 / m.getElement(2, 117), 1e-5);
		assertEquals("error", 1.0, -0.00180654267955 / m.getElement(2, 119), 1e-5);
		assertEquals("error", 1.0, 0.00254589815378 / m.getElement(2, 118), 1e-5);
		assertEquals("error", 1.0, -0.00301000164078 / m.getElement(3, 0), 1e-5);
		assertEquals("error", 1.0, 0.000777824592221 / m.getElement(3, 1), 1e-5);
		assertEquals("error", 1.0, -0.000370626922064 / m.getElement(3, 2), 1e-5);
		assertEquals("error", 1.0, 0.000853388901875 / m.getElement(3, 3), 1e-5);
		assertEquals("error", 1.0, -0.00153755294871 / m.getElement(3, 5), 1e-5);
		assertEquals("error", 1.0, 0.0033809631236 / m.getElement(3, 4), 1e-5);
		assertEquals("error", 1.0, 0.0651016668109 / m.getElement(3, 6), 1e-5);
		assertEquals("error", 1.0, 0.0454486138729 / m.getElement(3, 7), 1e-5);
		assertEquals("error", 1.0, -0.0108683776457 / m.getElement(3, 8), 1e-5);
		assertEquals("error", 1.0, -0.0366730784536 / m.getElement(3, 9), 1e-5);
		assertEquals("error", 1.0, 0.0556724825013 / m.getElement(3, 11), 1e-5);
		assertEquals("error", 1.0, -0.068577369953 / m.getElement(3, 10), 1e-5);
		assertEquals("error", 1.0, -0.0027017901292 / m.getElement(3, 12), 1e-5);
		assertEquals("error", 1.0, 0.0000179200799605 / m.getElement(3, 13), 1e-5);
		assertEquals("error", 1.0, -0.000571031810175 / m.getElement(3, 14), 1e-5);
		assertEquals("error", 1.0, 0.00202631804022 / m.getElement(3, 15), 1e-5);
		assertEquals("error", 1.0, -0.00289572230323 / m.getElement(3, 17), 1e-5);
		assertEquals("error", 1.0, 0.0038352000194 / m.getElement(3, 16), 1e-5);
		assertEquals("error", 1.0, -0.002981192064 / m.getElement(3, 18), 1e-5);
		assertEquals("error", 1.0, -0.000236934220171 / m.getElement(3, 19), 1e-5);
		assertEquals("error", 1.0, -0.000373514555611 / m.getElement(3, 20), 1e-5);
		assertEquals("error", 1.0, 0.00185963090855 / m.getElement(3, 21), 1e-5);
		assertEquals("error", 1.0, -0.00284184078949 / m.getElement(3, 23), 1e-5);
		assertEquals("error", 1.0, 0.00438020736982 / m.getElement(3, 22), 1e-5);
		assertEquals("error", 1.0, -0.00221946762566 / m.getElement(3, 24), 1e-5);
		assertEquals("error", 1.0, 0.00116468399766 / m.getElement(3, 25), 1e-5);
		assertEquals("error", 1.0, -0.00139803143837 / m.getElement(3, 26), 1e-5);
		assertEquals("error", 1.0, 0.0000202249263588 / m.getElement(3, 27), 1e-5);
		assertEquals("error", 1.0, -0.00163829729278 / m.getElement(3, 29), 1e-5);
		assertEquals("error", 1.0, 0.00347677582148 / m.getElement(3, 28), 1e-5);
		assertEquals("error", 1.0, -0.00123089923327 / m.getElement(3, 30), 1e-5);
		assertEquals("error", 1.0, 0.000566903233059 / m.getElement(3, 31), 1e-5);
		assertEquals("error", 1.0, -0.00154156089972 / m.getElement(3, 32), 1e-5);
		assertEquals("error", 1.0, 0.000136613089743 / m.getElement(3, 33), 1e-5);
		assertEquals("error", 1.0, -0.00176923010066 / m.getElement(3, 35), 1e-5);
		assertEquals("error", 1.0, 0.00296450839403 / m.getElement(3, 34), 1e-5);
		assertEquals("error", 1.0, -0.00177124551416 / m.getElement(3, 36), 1e-5);
		assertEquals("error", 1.0, -0.000454479543064 / m.getElement(3, 37), 1e-5);
		assertEquals("error", 1.0, -0.00120872171076 / m.getElement(3, 38), 1e-5);
		assertEquals("error", 1.0, 0.00164815168228 / m.getElement(3, 39), 1e-5);
		assertEquals("error", 1.0, -0.00304625105952 / m.getElement(3, 41), 1e-5);
		assertEquals("error", 1.0, 0.00403184353677 / m.getElement(3, 40), 1e-5);
		assertEquals("error", 1.0, -0.0027856553408 / m.getElement(3, 42), 1e-5);
		assertEquals("error", 1.0, 0.000264190201828 / m.getElement(3, 43), 1e-5);
		assertEquals("error", 1.0, -0.00100123275464 / m.getElement(3, 44), 1e-5);
		assertEquals("error", 1.0, 0.0013262080104 / m.getElement(3, 45), 1e-5);
		assertEquals("error", 1.0, -0.00271846310841 / m.getElement(3, 47), 1e-5);
		assertEquals("error", 1.0, 0.00425486448641 / m.getElement(3, 46), 1e-5);
		assertEquals("error", 1.0, 0.00256334390566 / m.getElement(3, 48), 1e-5);
		assertEquals("error", 1.0, -0.000585590476664 / m.getElement(3, 49), 1e-5);
		assertEquals("error", 1.0, 0.000267117412518 / m.getElement(3, 50), 1e-5);
		assertEquals("error", 1.0, -0.0006402966575 / m.getElement(3, 51), 1e-5);
		assertEquals("error", 1.0, 0.00130682559667 / m.getElement(3, 53), 1e-5);
		assertEquals("error", 1.0, -0.00286808154503 / m.getElement(3, 52), 1e-5);
		assertEquals("error", 1.0, 0.00233960609145 / m.getElement(3, 54), 1e-5);
		assertEquals("error", 1.0, 0.000789843556064 / m.getElement(3, 55), 1e-5);
		assertEquals("error", 1.0, 0.0000303119294909 / m.getElement(3, 56), 1e-5);
		assertEquals("error", 1.0, -0.00211642392918 / m.getElement(3, 57), 1e-5);
		assertEquals("error", 1.0, 0.00246040611632 / m.getElement(3, 59), 1e-5);
		assertEquals("error", 1.0, -0.00337660500199 / m.getElement(3, 58), 1e-5);
		assertEquals("error", 1.0, 0.00485104241284 / m.getElement(3, 60), 1e-5);
		assertEquals("error", 1.0, 0.00301079524756 / m.getElement(3, 61), 1e-5);
		assertEquals("error", 1.0, -0.00168614769047 / m.getElement(3, 62), 1e-5);
		assertEquals("error", 1.0, -0.00580013697065 / m.getElement(3, 63), 1e-5);
		assertEquals("error", 1.0, 0.00437462964345 / m.getElement(3, 65), 1e-5);
		assertEquals("error", 1.0, -0.00536274802816 / m.getElement(3, 64), 1e-5);
		assertEquals("error", 1.0, 0.00557874068883 / m.getElement(3, 66), 1e-5);
		assertEquals("error", 1.0, -0.00124414011596 / m.getElement(3, 67), 1e-5);
		assertEquals("error", 1.0, -0.0005123941904 / m.getElement(3, 68), 1e-5);
		assertEquals("error", 1.0, -0.00156407605896 / m.getElement(3, 69), 1e-5);
		assertEquals("error", 1.0, 0.00196402180638 / m.getElement(3, 71), 1e-5);
		assertEquals("error", 1.0, -0.00448590043986 / m.getElement(3, 70), 1e-5);
		assertEquals("error", 1.0, 0.00114556013758 / m.getElement(3, 72), 1e-5);
		assertEquals("error", 1.0, -0.0012080859613 / m.getElement(3, 73), 1e-5);
		assertEquals("error", 1.0, 0.00221432045574 / m.getElement(3, 74), 1e-5);
		assertEquals("error", 1.0, 0.000900989636077 / m.getElement(3, 75), 1e-5);
		assertEquals("error", 1.0, 0.0012980671976 / m.getElement(3, 77), 1e-5);
		assertEquals("error", 1.0, -0.00311510010345 / m.getElement(3, 76), 1e-5);
		assertEquals("error", 1.0, 0.000716319754836 / m.getElement(3, 78), 1e-5);
		assertEquals("error", 1.0, -0.000532416409928 / m.getElement(3, 79), 1e-5);
		assertEquals("error", 1.0, 0.00252828877954 / m.getElement(3, 80), 1e-5);
		assertEquals("error", 1.0, 0.000125057218522 / m.getElement(3, 81), 1e-5);
		assertEquals("error", 1.0, 0.00250499118083 / m.getElement(3, 83), 1e-5);
		assertEquals("error", 1.0, -0.00332703040074 / m.getElement(3, 82), 1e-5);
		assertEquals("error", 1.0, 0.00167701895365 / m.getElement(3, 84), 1e-5);
		assertEquals("error", 1.0, 0.000327976930172 / m.getElement(3, 85), 1e-5);
		assertEquals("error", 1.0, 0.0025591881225 / m.getElement(3, 86), 1e-5);
		assertEquals("error", 1.0, -0.00168606514396 / m.getElement(3, 87), 1e-5);
		assertEquals("error", 1.0, 0.00463101567976 / m.getElement(3, 89), 1e-5);
		assertEquals("error", 1.0, -0.00538864917204 / m.getElement(3, 88), 1e-5);
		assertEquals("error", 1.0, 0.00278397135129 / m.getElement(3, 90), 1e-5);
		assertEquals("error", 1.0, -0.00178514361021 / m.getElement(3, 91), 1e-5);
		assertEquals("error", 1.0, 0.00232902947662 / m.getElement(3, 92), 1e-5);
		assertEquals("error", 1.0, 0.000318430164133 / m.getElement(3, 93), 1e-5);
		assertEquals("error", 1.0, 0.00214685430741 / m.getElement(3, 95), 1e-5);
		assertEquals("error", 1.0, -0.00493888195003 / m.getElement(3, 94), 1e-5);
		assertEquals("error", 1.0, 0.00322546679428 / m.getElement(3, 96), 1e-5);
		assertEquals("error", 1.0, -0.00154737669715 / m.getElement(3, 97), 1e-5);
		assertEquals("error", 1.0, 0.000828423452846 / m.getElement(3, 98), 1e-5);
		assertEquals("error", 1.0, 0.000507239683913 / m.getElement(3, 99), 1e-5);
		assertEquals("error", 1.0, 0.00109272469021 / m.getElement(3, 101), 1e-5);
		assertEquals("error", 1.0, -0.00370961469661 / m.getElement(3, 100), 1e-5);
		assertEquals("error", 1.0, 0.00126976600906 / m.getElement(3, 102), 1e-5);
		assertEquals("error", 1.0, -0.000432253894754 / m.getElement(3, 103), 1e-5);
		assertEquals("error", 1.0, 0.00114242400932 / m.getElement(3, 104), 1e-5);
		assertEquals("error", 1.0, -0.000223285706653 / m.getElement(3, 105), 1e-5);
		assertEquals("error", 1.0, 0.00150425434633 / m.getElement(3, 107), 1e-5);
		assertEquals("error", 1.0, -0.00262938918415 / m.getElement(3, 106), 1e-5);
		assertEquals("error", 1.0, 0.0017435520032 / m.getElement(3, 108), 1e-5);
		assertEquals("error", 1.0, 0.00273468130058 / m.getElement(3, 109), 1e-5);
		assertEquals("error", 1.0, 0.000602689463722 / m.getElement(3, 110), 1e-5);
		assertEquals("error", 1.0, -0.00341447212283 / m.getElement(3, 111), 1e-5);
		assertEquals("error", 1.0, 0.00509597995728 / m.getElement(3, 113), 1e-5);
		assertEquals("error", 1.0, -0.0049809228081 / m.getElement(3, 112), 1e-5);
		assertEquals("error", 1.0, 0.00555648784406 / m.getElement(3, 114), 1e-5);
		assertEquals("error", 1.0, -0.0000455217298389 / m.getElement(3, 115), 1e-5);
		assertEquals("error", 1.0, 0.000114415978277 / m.getElement(3, 116), 1e-5);
		assertEquals("error", 1.0, -0.00361049334841 / m.getElement(3, 117), 1e-5);
		assertEquals("error", 1.0, 0.00432015823662 / m.getElement(3, 119), 1e-5);
		assertEquals("error", 1.0, -0.00660982840663 / m.getElement(3, 118), 1e-5);

		// --------------------------------------------------------

		cp = (BemNode) model.getNode("NC15");

		m = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);

		assertEquals("error", 1.0, -0.0029214465775 / m.getElement(5, 0), 1e-5);
		assertEquals("error", 1.0, 0.00667763417759 / m.getElement(5, 1), 1e-5);
		assertEquals("error", 1.0, 0.00362909384534 / m.getElement(5, 2), 1e-5);
		assertEquals("error", 1.0, 0.00373693533292 / m.getElement(5, 3), 1e-5);
		assertEquals("error", 1.0, 0.00620785501606 / m.getElement(5, 5), 1e-5);
		assertEquals("error", 1.0, 0.00297783875249 / m.getElement(5, 4), 1e-5);
		assertEquals("error", 1.0, -0.00436394238802 / m.getElement(5, 6), 1e-5);
		assertEquals("error", 1.0, 0.00697122967697 / m.getElement(5, 7), 1e-5);
		assertEquals("error", 1.0, 0.00488454394537 / m.getElement(5, 8), 1e-5);
		assertEquals("error", 1.0, -0.0000933798141803 / m.getElement(5, 9), 1e-5);
		assertEquals("error", 1.0, 0.00750125817976 / m.getElement(5, 11), 1e-5);
		assertEquals("error", 1.0, 0.0000872610293893 / m.getElement(5, 10), 1e-5);
		assertEquals("error", 1.0, -0.00366334541543 / m.getElement(5, 12), 1e-5);
		assertEquals("error", 1.0, 0.00561160985653 / m.getElement(5, 13), 1e-5);
		assertEquals("error", 1.0, 0.00608484888554 / m.getElement(5, 14), 1e-5);
		assertEquals("error", 1.0, -0.000413952788645 / m.getElement(5, 15), 1e-5);
		assertEquals("error", 1.0, 0.00824764564038 / m.getElement(5, 17), 1e-5);
		assertEquals("error", 1.0, 0.000053389008928 / m.getElement(5, 16), 1e-5);
		assertEquals("error", 1.0, -0.00207165316749 / m.getElement(5, 18), 1e-5);
		assertEquals("error", 1.0, 0.00516289381875 / m.getElement(5, 19), 1e-5);
		assertEquals("error", 1.0, 0.004673817119 / m.getElement(5, 20), 1e-5);
		assertEquals("error", 1.0, 0.00422536353987 / m.getElement(5, 21), 1e-5);
		assertEquals("error", 1.0, 0.00650373927687 / m.getElement(5, 23), 1e-5);
		assertEquals("error", 1.0, 0.0032233139 / m.getElement(5, 22), 1e-5);
		assertEquals("error", 1.0, -0.00210688021157 / m.getElement(5, 24), 1e-5);
		assertEquals("error", 1.0, 0.00841004740044 / m.getElement(5, 25), 1e-5);
		assertEquals("error", 1.0, 0.00132297534351 / m.getElement(5, 26), 1e-5);
		assertEquals("error", 1.0, 0.00392834664056 / m.getElement(5, 27), 1e-5);
		assertEquals("error", 1.0, 0.0058939986663 / m.getElement(5, 29), 1e-5);
		assertEquals("error", 1.0, 0.00277339966669 / m.getElement(5, 28), 1e-5);
		assertEquals("error", 1.0, -0.0037863809289 / m.getElement(5, 30), 1e-5);
		assertEquals("error", 1.0, 0.00876892829816 / m.getElement(5, 31), 1e-5);
		assertEquals("error", 1.0, 0.00285865495638 / m.getElement(5, 32), 1e-5);
		assertEquals("error", 1.0, -0.000380695096488 / m.getElement(5, 33), 1e-5);
		assertEquals("error", 1.0, 0.00734862440839 / m.getElement(5, 35), 1e-5);
		assertEquals("error", 1.0, -0.00072070569252 / m.getElement(5, 34), 1e-5);
		assertEquals("error", 1.0, -0.00379162848247 / m.getElement(5, 36), 1e-5);
		assertEquals("error", 1.0, 0.00705311665342 / m.getElement(5, 37), 1e-5);
		assertEquals("error", 1.0, 0.00432532726909 / m.getElement(5, 38), 1e-5);
		assertEquals("error", 1.0, 0.000800864927789 / m.getElement(5, 39), 1e-5);
		assertEquals("error", 1.0, 0.00728423750552 / m.getElement(5, 41), 1e-5);
		assertEquals("error", 1.0, 0.000316643677305 / m.getElement(5, 40), 1e-5);
		assertEquals("error", 1.0, -0.00240303525344 / m.getElement(5, 42), 1e-5);
		assertEquals("error", 1.0, 0.00691425941313 / m.getElement(5, 43), 1e-5);
		assertEquals("error", 1.0, 0.00307391049091 / m.getElement(5, 44), 1e-5);
		assertEquals("error", 1.0, 0.0032596755402 / m.getElement(5, 45), 1e-5);
		assertEquals("error", 1.0, 0.0066674884238 / m.getElement(5, 47), 1e-5);
		assertEquals("error", 1.0, 0.00268980562426 / m.getElement(5, 46), 1e-5);
		assertEquals("error", 1.0, 0.00515997488088 / m.getElement(5, 48), 1e-5);
		assertEquals("error", 1.0, -0.00747190861929 / m.getElement(5, 49), 1e-5);
		assertEquals("error", 1.0, -0.00537153035408 / m.getElement(5, 50), 1e-5);
		assertEquals("error", 1.0, -0.00187932585204 / m.getElement(5, 51), 1e-5);
		assertEquals("error", 1.0, -0.00843780822239 / m.getElement(5, 53), 1e-5);
		assertEquals("error", 1.0, -0.00176491998237 / m.getElement(5, 52), 1e-5);
		assertEquals("error", 1.0, 0.00597146463421 / m.getElement(5, 54), 1e-5);
		assertEquals("error", 1.0, -0.00540610776909 / m.getElement(5, 55), 1e-5);
		assertEquals("error", 1.0, -0.0101302443648 / m.getElement(5, 56), 1e-5);
		assertEquals("error", 1.0, 0.00165728254472 / m.getElement(5, 57), 1e-5);
		assertEquals("error", 1.0, -0.0101546272119 / m.getElement(5, 59), 1e-5);
		assertEquals("error", 1.0, 0.00158388127382 / m.getElement(5, 58), 1e-5);
		assertEquals("error", 1.0, 0.00416452242767 / m.getElement(5, 60), 1e-5);
		assertEquals("error", 1.0, -0.00295392382499 / m.getElement(5, 61), 1e-5);
		assertEquals("error", 1.0, -0.00935380813248 / m.getElement(5, 62), 1e-5);
		assertEquals("error", 1.0, -0.00205174642706 / m.getElement(5, 63), 1e-5);
		assertEquals("error", 1.0, -0.00735880145773 / m.getElement(5, 65), 1e-5);
		assertEquals("error", 1.0, -0.0026404046611 / m.getElement(5, 64), 1e-5);
		assertEquals("error", 1.0, 0.00230180129163 / m.getElement(5, 66), 1e-5);
		assertEquals("error", 1.0, -0.00485912354214 / m.getElement(5, 67), 1e-5);
		assertEquals("error", 1.0, -0.00642104094386 / m.getElement(5, 68), 1e-5);
		assertEquals("error", 1.0, -0.00608546761686 / m.getElement(5, 69), 1e-5);
		assertEquals("error", 1.0, -0.00729955486416 / m.getElement(5, 71), 1e-5);
		assertEquals("error", 1.0, -0.0060273883559 / m.getElement(5, 70), 1e-5);
		assertEquals("error", 1.0, 0.00401426780314 / m.getElement(5, 72), 1e-5);
		assertEquals("error", 1.0, -0.0117157865403 / m.getElement(5, 73), 1e-5);
		assertEquals("error", 1.0, 0.0000705559828641 / m.getElement(5, 74), 1e-5);
		assertEquals("error", 1.0, -0.00158071615676 / m.getElement(5, 75), 1e-5);
		assertEquals("error", 1.0, -0.00527699031245 / m.getElement(5, 77), 1e-5);
		assertEquals("error", 1.0, -0.000834101202386 / m.getElement(5, 76), 1e-5);
		assertEquals("error", 1.0, 0.00347184296911 / m.getElement(5, 78), 1e-5);
		assertEquals("error", 1.0, -0.0110873480546 / m.getElement(5, 79), 1e-5);
		assertEquals("error", 1.0, -0.00284273545531 / m.getElement(5, 80), 1e-5);
		assertEquals("error", 1.0, 0.00467733025601 / m.getElement(5, 81), 1e-5);
		assertEquals("error", 1.0, -0.00857519095415 / m.getElement(5, 83), 1e-5);
		assertEquals("error", 1.0, 0.0030464549445 / m.getElement(5, 82), 1e-5);
		assertEquals("error", 1.0, 0.0341430882687 / m.getElement(5, 84), 1e-5);
		assertEquals("error", 1.0, -0.0955987061105 / m.getElement(5, 85), 1e-5);
		assertEquals("error", 1.0, -0.0960671633191 / m.getElement(5, 86), 1e-5);
		assertEquals("error", 1.0, -0.00312636668179 / m.getElement(5, 87), 1e-5);
		assertEquals("error", 1.0, -0.01960462559 / m.getElement(5, 89), 1e-5);
		assertEquals("error", 1.0, -0.0144575501884 / m.getElement(5, 88), 1e-5);
		assertEquals("error", 1.0, -0.000198601104702 / m.getElement(5, 90), 1e-5);
		assertEquals("error", 1.0, -0.00968766316437 / m.getElement(5, 91), 1e-5);
		assertEquals("error", 1.0, 0.000166531793158 / m.getElement(5, 92), 1e-5);
		assertEquals("error", 1.0, -0.00824690172685 / m.getElement(5, 93), 1e-5);
		assertEquals("error", 1.0, -0.00352294598686 / m.getElement(5, 95), 1e-5);
		assertEquals("error", 1.0, -0.00425239278732 / m.getElement(5, 94), 1e-5);
		assertEquals("error", 1.0, 0.002512207201 / m.getElement(5, 96), 1e-5);
		assertEquals("error", 1.0, -0.0103408726382 / m.getElement(5, 97), 1e-5);
		assertEquals("error", 1.0, -0.000929041123533 / m.getElement(5, 98), 1e-5);
		assertEquals("error", 1.0, -0.00650790093141 / m.getElement(5, 99), 1e-5);
		assertEquals("error", 1.0, -0.00605884061095 / m.getElement(5, 101), 1e-5);
		assertEquals("error", 1.0, -0.00408425685517 / m.getElement(5, 100), 1e-5);
		assertEquals("error", 1.0, 0.00551461850702 / m.getElement(5, 102), 1e-5);
		assertEquals("error", 1.0, -0.011145009338 / m.getElement(5, 103), 1e-5);
		assertEquals("error", 1.0, -0.00374523335293 / m.getElement(5, 104), 1e-5);
		assertEquals("error", 1.0, 0.00267533551807 / m.getElement(5, 105), 1e-5);
		assertEquals("error", 1.0, -0.00947547458604 / m.getElement(5, 107), 1e-5);
		assertEquals("error", 1.0, 0.00195337757131 / m.getElement(5, 106), 1e-5);
		assertEquals("error", 1.0, 0.00400748518783 / m.getElement(5, 108), 1e-5);
		assertEquals("error", 1.0, -0.00630763378835 / m.getElement(5, 109), 1e-5);
		assertEquals("error", 1.0, -0.00907515602788 / m.getElement(5, 110), 1e-5);
		assertEquals("error", 1.0, 0.00396585113674 / m.getElement(5, 111), 1e-5);
		assertEquals("error", 1.0, -0.0103775626738 / m.getElement(5, 113), 1e-5);
		assertEquals("error", 1.0, 0.00414651741262 / m.getElement(5, 112), 1e-5);
		assertEquals("error", 1.0, -0.0013681107605 / m.getElement(5, 114), 1e-5);
		assertEquals("error", 1.0, -0.00507223729935 / m.getElement(5, 115), 1e-5);
		assertEquals("error", 1.0, -0.00430349990989 / m.getElement(5, 116), 1e-5);
		assertEquals("error", 1.0, -0.00828831090007 / m.getElement(5, 117), 1e-5);
		assertEquals("error", 1.0, -0.00575645261139 / m.getElement(5, 119), 1e-5);
		assertEquals("error", 1.0, -0.00751401421955 / m.getElement(5, 118), 1e-5);
		assertEquals("error", 1.0, -0.000196364947118 / m.getElement(4, 0), 1e-5);
		assertEquals("error", 1.0, 0.00188817967534 / m.getElement(4, 1), 1e-5);
		assertEquals("error", 1.0, 0.000805841921748 / m.getElement(4, 2), 1e-5);
		assertEquals("error", 1.0, 0.00254510978652 / m.getElement(4, 3), 1e-5);
		assertEquals("error", 1.0, 0.00297783875249 / m.getElement(4, 5), 1e-5);
		assertEquals("error", 1.0, -0.00212543699422 / m.getElement(4, 4), 1e-5);
		assertEquals("error", 1.0, 0.0000665857313089 / m.getElement(4, 6), 1e-5);
		assertEquals("error", 1.0, -0.000138817315676 / m.getElement(4, 7), 1e-5);
		assertEquals("error", 1.0, 0.000133617347976 / m.getElement(4, 8), 1e-5);
		assertEquals("error", 1.0, 0.00118148171189 / m.getElement(4, 9), 1e-5);
		assertEquals("error", 1.0, 0.0000872610293893 / m.getElement(4, 11), 1e-5);
		assertEquals("error", 1.0, -0.002862865987 / m.getElement(4, 10), 1e-5);
		assertEquals("error", 1.0, 0.000121146705449 / m.getElement(4, 12), 1e-5);
		assertEquals("error", 1.0, -0.000554093087472 / m.getElement(4, 13), 1e-5);
		assertEquals("error", 1.0, 0.000622274997657 / m.getElement(4, 14), 1e-5);
		assertEquals("error", 1.0, 0.00228273356654 / m.getElement(4, 15), 1e-5);
		assertEquals("error", 1.0, 0.000053389008928 / m.getElement(4, 17), 1e-5);
		assertEquals("error", 1.0, -0.00212683787165 / m.getElement(4, 16), 1e-5);
		assertEquals("error", 1.0, 0.000588891472848 / m.getElement(4, 18), 1e-5);
		assertEquals("error", 1.0, 0.00214549882903 / m.getElement(4, 19), 1e-5);
		assertEquals("error", 1.0, 0.0000754931485395 / m.getElement(4, 20), 1e-5);
		assertEquals("error", 1.0, 0.00367601214284 / m.getElement(4, 21), 1e-5);
		assertEquals("error", 1.0, 0.0032233139 / m.getElement(4, 23), 1e-5);
		assertEquals("error", 1.0, -0.00199187410953 / m.getElement(4, 22), 1e-5);
		assertEquals("error", 1.0, 0.000422306226047 / m.getElement(4, 24), 1e-5);
		assertEquals("error", 1.0, 0.00205517496457 / m.getElement(4, 25), 1e-5);
		assertEquals("error", 1.0, 0.0000531613385402 / m.getElement(4, 26), 1e-5);
		assertEquals("error", 1.0, 0.00353796058445 / m.getElement(4, 27), 1e-5);
		assertEquals("error", 1.0, 0.00277339966669 / m.getElement(4, 29), 1e-5);
		assertEquals("error", 1.0, -0.00214719592628 / m.getElement(4, 28), 1e-5);
		assertEquals("error", 1.0, 0.000404179026101 / m.getElement(4, 30), 1e-5);
		assertEquals("error", 1.0, -0.000178633701643 / m.getElement(4, 31), 1e-5);
		assertEquals("error", 1.0, -0.000498528930738 / m.getElement(4, 32), 1e-5);
		assertEquals("error", 1.0, 0.00201764628273 / m.getElement(4, 33), 1e-5);
		assertEquals("error", 1.0, -0.00072070569252 / m.getElement(4, 35), 1e-5);
		assertEquals("error", 1.0, -0.00282263523648 / m.getElement(4, 34), 1e-5);
		assertEquals("error", 1.0, 0.0014226999131 / m.getElement(4, 36), 1e-5);
		assertEquals("error", 1.0, 0.000163525515058 / m.getElement(4, 37), 1e-5);
		assertEquals("error", 1.0, -0.000725184102349 / m.getElement(4, 38), 1e-5);
		assertEquals("error", 1.0, 0.00182410255402 / m.getElement(4, 39), 1e-5);
		assertEquals("error", 1.0, 0.000316643677305 / m.getElement(4, 41), 1e-5);
		assertEquals("error", 1.0, -0.00255379185714 / m.getElement(4, 40), 1e-5);
		assertEquals("error", 1.0, -0.000624547060436 / m.getElement(4, 42), 1e-5);
		assertEquals("error", 1.0, 0.00177503216104 / m.getElement(4, 43), 1e-5);
		assertEquals("error", 1.0, 0.000855258272578 / m.getElement(4, 44), 1e-5);
		assertEquals("error", 1.0, 0.00321145166931 / m.getElement(4, 45), 1e-5);
		assertEquals("error", 1.0, 0.00268980562426 / m.getElement(4, 47), 1e-5);
		assertEquals("error", 1.0, -0.000867340466416 / m.getElement(4, 46), 1e-5);
		assertEquals("error", 1.0, 0.00067022062727 / m.getElement(4, 48), 1e-5);
		assertEquals("error", 1.0, -0.0010086026286 / m.getElement(4, 49), 1e-5);
		assertEquals("error", 1.0, -0.00083795930715 / m.getElement(4, 50), 1e-5);
		assertEquals("error", 1.0, -0.000527295109142 / m.getElement(4, 51), 1e-5);
		assertEquals("error", 1.0, -0.00176491998237 / m.getElement(4, 53), 1e-5);
		assertEquals("error", 1.0, 0.00317717643155 / m.getElement(4, 52), 1e-5);
		assertEquals("error", 1.0, -0.000943563041465 / m.getElement(4, 54), 1e-5);
		assertEquals("error", 1.0, 0.000963202797662 / m.getElement(4, 55), 1e-5);
		assertEquals("error", 1.0, 0.000918057385522 / m.getElement(4, 56), 1e-5);
		assertEquals("error", 1.0, -0.00110842758372 / m.getElement(4, 57), 1e-5);
		assertEquals("error", 1.0, 0.00158388127382 / m.getElement(4, 59), 1e-5);
		assertEquals("error", 1.0, 0.0038967471736 / m.getElement(4, 58), 1e-5);
		assertEquals("error", 1.0, 0.000581793360538 / m.getElement(4, 60), 1e-5);
		assertEquals("error", 1.0, -0.000573453078707 / m.getElement(4, 61), 1e-5);
		assertEquals("error", 1.0, -0.00200550480544 / m.getElement(4, 62), 1e-5);
		assertEquals("error", 1.0, -0.00186304933214 / m.getElement(4, 63), 1e-5);
		assertEquals("error", 1.0, -0.0026404046611 / m.getElement(4, 65), 1e-5);
		assertEquals("error", 1.0, 0.00256741869978 / m.getElement(4, 64), 1e-5);
		assertEquals("error", 1.0, 0.000779924835006 / m.getElement(4, 66), 1e-5);
		assertEquals("error", 1.0, -0.00265493876217 / m.getElement(4, 67), 1e-5);
		assertEquals("error", 1.0, -0.0027596078368 / m.getElement(4, 68), 1e-5);
		assertEquals("error", 1.0, -0.00434394793557 / m.getElement(4, 69), 1e-5);
		assertEquals("error", 1.0, -0.0060273883559 / m.getElement(4, 71), 1e-5);
		assertEquals("error", 1.0, 0.0010389181193 / m.getElement(4, 70), 1e-5);
		assertEquals("error", 1.0, 0.00000439443350886 / m.getElement(4, 72), 1e-5);
		assertEquals("error", 1.0, -0.000958980584637 / m.getElement(4, 73), 1e-5);
		assertEquals("error", 1.0, 0.000114625510639 / m.getElement(4, 74), 1e-5);
		assertEquals("error", 1.0, -0.00163414090223 / m.getElement(4, 75), 1e-5);
		assertEquals("error", 1.0, -0.000834101202386 / m.getElement(4, 77), 1e-5);
		assertEquals("error", 1.0, 0.00352315293459 / m.getElement(4, 76), 1e-5);
		assertEquals("error", 1.0, -0.000952069829458 / m.getElement(4, 78), 1e-5);
		assertEquals("error", 1.0, 0.00296269875033 / m.getElement(4, 79), 1e-5);
		assertEquals("error", 1.0, 0.000305826888119 / m.getElement(4, 80), 1e-5);
		assertEquals("error", 1.0, -0.0042693056665 / m.getElement(4, 81), 1e-5);
		assertEquals("error", 1.0, 0.0030464549445 / m.getElement(4, 83), 1e-5);
		assertEquals("error", 1.0, 0.00352921274913 / m.getElement(4, 82), 1e-5);
		assertEquals("error", 1.0, -0.01203139287 / m.getElement(4, 84), 1e-5);
		assertEquals("error", 1.0, 0.0114458372523 / m.getElement(4, 85), 1e-5);
		assertEquals("error", 1.0, -0.0191013953927 / m.getElement(4, 86), 1e-5);
		assertEquals("error", 1.0, -0.0824546566102 / m.getElement(4, 87), 1e-5);
		assertEquals("error", 1.0, -0.0144575501884 / m.getElement(4, 89), 1e-5);
		assertEquals("error", 1.0, 0.0627837896425 / m.getElement(4, 88), 1e-5);
		assertEquals("error", 1.0, -0.00163170287159 / m.getElement(4, 90), 1e-5);
		assertEquals("error", 1.0, -0.00450133456804 / m.getElement(4, 91), 1e-5);
		assertEquals("error", 1.0, 0.00107280101316 / m.getElement(4, 92), 1e-5);
		assertEquals("error", 1.0, -0.00739310896677 / m.getElement(4, 93), 1e-5);
		assertEquals("error", 1.0, -0.00425239278732 / m.getElement(4, 95), 1e-5);
		assertEquals("error", 1.0, 0.00367748480846 / m.getElement(4, 94), 1e-5);
		assertEquals("error", 1.0, 0.000353800361901 / m.getElement(4, 96), 1e-5);
		assertEquals("error", 1.0, -0.00386163204777 / m.getElement(4, 97), 1e-5);
		assertEquals("error", 1.0, -0.0000672600509587 / m.getElement(4, 98), 1e-5);
		assertEquals("error", 1.0, -0.00397021285127 / m.getElement(4, 99), 1e-5);
		assertEquals("error", 1.0, -0.00408425685517 / m.getElement(4, 101), 1e-5);
		assertEquals("error", 1.0, 0.00253511067262 / m.getElement(4, 100), 1e-5);
		assertEquals("error", 1.0, -0.00106590979001 / m.getElement(4, 102), 1e-5);
		assertEquals("error", 1.0, 0.00176509805249 / m.getElement(4, 103), 1e-5);
		assertEquals("error", 1.0, 0.000530536525461 / m.getElement(4, 104), 1e-5);
		assertEquals("error", 1.0, -0.00142518174674 / m.getElement(4, 105), 1e-5);
		assertEquals("error", 1.0, 0.00195337757131 / m.getElement(4, 107), 1e-5);
		assertEquals("error", 1.0, 0.003674903185 / m.getElement(4, 106), 1e-5);
		assertEquals("error", 1.0, -0.00142768374875 / m.getElement(4, 108), 1e-5);
		assertEquals("error", 1.0, 0.00189976630305 / m.getElement(4, 109), 1e-5);
		assertEquals("error", 1.0, 0.00231918437334 / m.getElement(4, 110), 1e-5);
		assertEquals("error", 1.0, -0.00441247068907 / m.getElement(4, 111), 1e-5);
		assertEquals("error", 1.0, 0.00414651741262 / m.getElement(4, 113), 1e-5);
		assertEquals("error", 1.0, 0.00234033127928 / m.getElement(4, 112), 1e-5);
		assertEquals("error", 1.0, -0.00332834155957 / m.getElement(4, 114), 1e-5);
		assertEquals("error", 1.0, -0.00276981335126 / m.getElement(4, 115), 1e-5);
		assertEquals("error", 1.0, -0.00135729873127 / m.getElement(4, 116), 1e-5);
		assertEquals("error", 1.0, -0.00932066489495 / m.getElement(4, 117), 1e-5);
		assertEquals("error", 1.0, -0.00751401421955 / m.getElement(4, 119), 1e-5);
		assertEquals("error", 1.0, -0.000633578878064 / m.getElement(4, 118), 1e-5);

	}
	
	/**  */
	public void testIntegrationsRelations() {
		
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode cp = (BemNode) model.getNode("NC4");
		
		IMatrix mE = c.getAnalysisModel().getDualInternalVariablesOperator(m.getPs());
		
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
		
		IVector residualStrain = new IVector(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStrain.add(residualStrain1, 0);
		residualStrain.add(residualStrain2, 1 * c.getIncidence().size());
		residualStrain.add(residualStrain3, 2 * c.getIncidence().size());
		
		IVector residualStress = new IVector(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStress.add(residualStress1, 0);
		residualStress.add(residualStress2, 1 * c.getIncidence().size());
		residualStress.add(residualStress3, 2 * c.getIncidence().size());
		
		//---------------------------------------------------------------------------------------------------
		
		IMatrix mEijk = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);
		IMatrix mRijk = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.R, c, cp, fs);
		
		IVector sol1 = mEijk.mul(residualStress);
		IVector sol2 = mRijk.mul(residualStrain);		
		compareTwoVectors(sol1, sol2, 1e-8);
		
		IMatrix mWijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);
		IMatrix mVijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.V, c, cp, fs);
		
		IVector sol3 = mWijkl.mul(residualStress);
		IVector sol4 = mVijkl.mul(residualStrain);		
		compareTwoVectors(sol3, sol4, 1e-8);
		
		IMatrix mWeijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.WE, c, cp, fs);
		IMatrix mVeijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.VE, c, cp, fs);
		
		IVector sol5 = mWeijkl.mul(residualStress);
		IVector sol6 = mVeijkl.mul(residualStrain);		
		compareTwoVectors(sol5, sol6, 1e-8);
		
		//---------------------------------------------------------------------------------------------------
		
		c = (BemDomainCell) model.getElement("C2");
		cp = (BemNode) model.getNode("NC19");
		
		residualStrain.setSize(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStrain.add(residualStrain3.scale2(-1), 2 * c.getIncidence().size());
		residualStrain.add(residualStrain1, 5 * c.getIncidence().size());
		residualStrain.add(residualStrain2, 7 * c.getIncidence().size());
		
		residualStress.setSize(c.getAnalysisModel().getNumberOfDualInternalVariables() * c.getIncidence().size());
		residualStress.add(residualStress3.scale2(-1), 2 * c.getIncidence().size());
		residualStress.add(residualStress1, 5 * c.getIncidence().size());
		residualStress.add(residualStress2, 7 * c.getIncidence().size());
		
		//---------------------------------------------------------------------------------------------------
		
		mEijk = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.E, c, cp, fs);
		mRijk = BemWeaklySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.R, c, cp, fs);
		
		sol1 = mEijk.mul(residualStress);
		sol2 = mRijk.mul(residualStrain);		
		compareTwoVectors(sol1, sol2, 1e-8);
		
		mWijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.W, c, cp, fs);
		mVijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.V, c, cp, fs);
		
		sol3 = mWijkl.mul(residualStress);
		sol4 = mVijkl.mul(residualStrain);		
		compareTwoVectors(sol3, sol4, 1e-8);
		
		mWeijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.WE, c, cp, fs);
		mVeijkl = BemStronglySingularIntegrator.integrateShapeFundSol3D(FundamentalSolution.VE, c, cp, fs);
		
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