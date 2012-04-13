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

package br.ufmg.dees.insane.model.bemModel.problemDriver;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemSolidAnalysisModel;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of the integrations made by class SelfRegBemProblemDriver.
 * @author Filipe Emanuel
 * @since June 2011
 */

public class SelfRegBemProblemDriverKelvin3DTest extends TestCase {
	
	private BemModel model = new BemModel();	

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
		
		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		problemDriver.setFundamentalSolution(new Kelvin3D());

		AnalysisModel am = new BemSolidAnalysisModel();

		Shape shapeQ4 = new Q4();
		Shape shapeQ8 = new Q8type2();
		
		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);				

		model.add(m);
		model.add(cm);
		model.add(shapeQ4);
		model.add(shapeQ8);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);		
		
		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n10); el1.addNode(n9); el1.addNode(n7); el1.addNode(n8); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n1); el2.addNode(n3); el2.addNode(n8); el2.addNode(n6); el2.addNode(n2); el2.addNode(n5); el2.addNode(n7); el2.addNode(n4); model.add(el2);		
		
		//Element c1 = new BemCell2D4Nodes(); c1.setLabel("C1"); c1.addNode(n2); c1.addNode(n1); c1.addNode(n4); c1.addNode(n5); model.add(c1);
		//Element c2 = new BemCell2D8Nodes(); c2.setLabel("C2"); c2.addNode(n2); c2.addNode(n1); c2.addNode(n4); c2.addNode(n5); c2.addNode(n6); c2.addNode(n7); c2.addNode(n8); c2.addNode(n9); model.add(c2);

		el1.setShape(shapeQ4);
		el2.setShape(shapeQ8);		
		//c1.setShape(shapeQ4);
		//c2.setShape(shapeQ8);
		
		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
	
		}
		
		model.init();
		
	}

	/** LinearElement(n10, n9, n7, n8) Regular Integral (n1).
	 * @throws Exception   */
	public void testGetCLinearElement1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N1");

		coefficients = pd.getCoefficients(e, n).get("mTij");

		assertEquals("error", -0.00198542  / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error", -0.00117832  / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error",  0.00069116  / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error", -0.00195093  / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error", -0.00136811  / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error",  0.000712913 / coefficients.getElement(0, 5), 1, 1e-3);
		
		assertEquals("error", -0.000149666 / coefficients.getElement(2, 0), 1, 1e-3);
		assertEquals("error", -0.00020953  / coefficients.getElement(2, 1), 1, 1e-3);
		assertEquals("error", -0.000604818 / coefficients.getElement(2, 2), 1, 1e-3);
		assertEquals("error", -0.000185375 / coefficients.getElement(2, 3), 1, 1e-3);
		assertEquals("error", -0.00028098  / coefficients.getElement(2, 4), 1, 1e-3);
		assertEquals("error", -0.000677495 / coefficients.getElement(2, 5), 1, 1e-3);

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  3.3691e-006  / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error",  6.53142e-007 / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error", -1.29064e-007 / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error",  3.4687e-006  / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error",  6.80684e-007 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error", -1.22677e-007 / coefficients.getElement(0, 5), 1, 1e-3);

		assertEquals("error",  6.53142e-007 / coefficients.getElement(1, 0), 1, 1e-3);
		assertEquals("error",  3.42171e-006 / coefficients.getElement(1, 1), 1, 1e-3);
		assertEquals("error", -1.37663e-007 / coefficients.getElement(1, 2), 1, 1e-3);
		assertEquals("error",  6.80684e-007 / coefficients.getElement(1, 3), 1, 1e-3);
		assertEquals("error",  3.75909e-006 / coefficients.getElement(1, 4), 1, 1e-3);
		assertEquals("error", -1.53767e-007 / coefficients.getElement(1, 5), 1, 1e-3);

	}
	
	/** LinearElement(n10, n9, n7, n8) Regular Integral (n6).
	 * @throws Exception   */
	public void testGetCLinearElement2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N6");

		coefficients = pd.getCoefficients(e, n).get("mTij");

		assertEquals("error", -0.00385288  / coefficients.getElement(0, 6), 1, 1e-3);
		assertEquals("error",  0.00286407  / coefficients.getElement(0, 7), 1, 1e-3);
		assertEquals("error",  0.00409555  / coefficients.getElement(0, 8), 1, 1e-3);
		assertEquals("error", -0.00236701  / coefficients.getElement(0, 9), 1, 1e-3);
		assertEquals("error",  0.00211699  / coefficients.getElement(0, 10), 1, 1e-3);
		assertEquals("error",  0.00258533  / coefficients.getElement(0, 11), 1, 1e-3);

		assertEquals("error", -0.00410088  / coefficients.getElement(1, 6), 1, 1e-3);
		assertEquals("error", -0.000787884 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error",  0.00156604  / coefficients.getElement(1, 8), 1, 1e-3);
		assertEquals("error", -0.00271557  / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error", -0.000442783 / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error",  0.000860319 / coefficients.getElement(1, 11), 1, 1e-3);

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  5.58257e-007 / coefficients.getElement(1, 6), 1, 1e-3);
		assertEquals("error",  6.83188e-006 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error", -1.85788e-007 / coefficients.getElement(1, 8), 1, 1e-3);
		assertEquals("error",  3.34416e-007 / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error",  5.48802e-006 / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error", -1.05458e-007 / coefficients.getElement(1, 11), 1, 1e-3);
		
		assertEquals("error", -6.58447e-007 / coefficients.getElement(2, 6), 1, 1e-3);
		assertEquals("error", -1.85788e-007 / coefficients.getElement(2, 7), 1, 1e-3);
		assertEquals("error",  6.89612e-006 / coefficients.getElement(2, 8), 1, 1e-3);
		assertEquals("error", -5.00479e-007 / coefficients.getElement(2, 9), 1, 1e-3);
		assertEquals("error", -1.05458e-007 / coefficients.getElement(2, 10), 1, 1e-3);
		assertEquals("error",  5.56234e-006 / coefficients.getElement(2, 11), 1, 1e-3);

	}
	
	/** LinearElement(n10, n9, n7, n8) Singular Integral (n10).
	 * @throws Exception   */
	public void testGetCLinearElement3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N10");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  2.55598e-005 / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error",  1.00168e-006 / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error", -3.60501e-006 / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error",  1.58149e-005 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error",  2.70115e-007 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error",  -2.0702e-006 / coefficients.getElement(0, 5), 1, 1e-3);

		assertEquals("error",  7.2986e-007  / coefficients.getElement(1, 6), 1, 1e-3);
		assertEquals("error",  8.11607e-006 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error", -7.82663e-007 / coefficients.getElement(1, 8), 1, 1e-3);
		assertEquals("error",  8.8886e-007  / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error",  1.02214e-005 / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error", -1.40675e-006 / coefficients.getElement(1, 11), 1, 1e-3);
		
		assertEquals("error", -2.0702e-006  / coefficients.getElement(2, 3), 1, 1e-3);
		assertEquals("error", -4.6825e-007  / coefficients.getElement(2, 4), 1, 1e-3);
		assertEquals("error",  1.3157e-005  / coefficients.getElement(2, 5), 1, 1e-3);
		assertEquals("error", -1.54843e-006 / coefficients.getElement(2, 6), 1, 1e-3);
		assertEquals("error", -7.82663e-007 / coefficients.getElement(2, 7), 1, 1e-3);
		assertEquals("error",  9.15851e-006 / coefficients.getElement(2, 8), 1, 1e-3);

	}
	
	/** LinearElement(n10, n9, n7, n8) Singular Integral (n9).
	 * @throws Exception   */
	public void testGetCLinearElement4() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N9");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  2.67387e-005 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error", -1.94375e-006 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error",  2.69864e-005 / coefficients.getElement(2, 5), 1, 1e-3);
		assertEquals("error", -1.98992e-007 / coefficients.getElement(2, 6), 1, 1e-3);
		assertEquals("error",  1.26598e-005 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error", -2.29727e-006 / coefficients.getElement(1, 8), 1, 1e-3);

	}
	
	/** LinearElement(n10, n9, n7, n8) Singular Integral (n7).
	 * @throws Exception   */
	public void testGetCLinearElement5() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N7");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  1.01416e-005 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error",  1.08312e-006 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error",  1.01293e-005 / coefficients.getElement(2, 5), 1, 1e-3);
		assertEquals("error", -3.13687e-006 / coefficients.getElement(2, 6), 1, 1e-3);
		assertEquals("error",  2.15988e-005 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error", -1.8311e-006  / coefficients.getElement(1, 8), 1, 1e-3);

	}
	
	/** LinearElement(n10, n9, n7, n8) Singular Integral (n8).
	 * @throws Exception   */
	public void testGetCLinearElement6() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N8");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  9.62945e-006 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error", -8.25187e-007 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error",  1.05308e-005 / coefficients.getElement(2, 5), 1, 1e-3);
		assertEquals("error",  1.44437e-006 / coefficients.getElement(2, 6), 1, 1e-3);
		assertEquals("error",  1.50727e-005 / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error", -1.46659e-006 / coefficients.getElement(1, 8), 1, 1e-3);

	}
	
	/** QuadraticElement(n1, n3, n8, n6, n2, n5, n7, n4) Regular Integral (n9).
	 * @throws Exception   */
	public void testGetCQuadraticElement1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N9");

		coefficients = pd.getCoefficients(e, n).get("mTij");

		assertEquals("error",  0.00154827  / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error",  0.000996077 / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error", -0.000387809 / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error",  0.00175462  / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error",  0.00153954  / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error", -0.000412385 / coefficients.getElement(0, 5), 1, 1e-3);

		assertEquals("error",  0.00165835  / coefficients.getElement(1, 6), 1, 1e-3);
		assertEquals("error",  0.00133571  / coefficients.getElement(1, 7), 1, 1e-3);
		assertEquals("error",  0.000711251 / coefficients.getElement(1, 8), 1, 1e-3);
		assertEquals("error",  0.000992408 / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error",  0.0047789   / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error", -0.00111826  / coefficients.getElement(1, 11), 1, 1e-3);

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  1.41495e-006 / coefficients.getElement(1, 12), 1, 1e-3);
		assertEquals("error",  1.62597e-005 / coefficients.getElement(1, 13), 1, 1e-3);
		assertEquals("error", -2.05244e-006 / coefficients.getElement(1, 14), 1, 1e-3);
		assertEquals("error",  1.0086e-006  / coefficients.getElement(1, 15), 1, 1e-3);
		assertEquals("error",  1.84989e-005 / coefficients.getElement(1, 16), 1, 1e-3);
		assertEquals("error", -2.71798e-006 / coefficients.getElement(1, 17), 1, 1e-3);
		
		assertEquals("error", -1.17295e-006 / coefficients.getElement(2, 18), 1, 1e-3);
		assertEquals("error", -2.67693e-006 / coefficients.getElement(2, 19), 1, 1e-3);
		assertEquals("error",  1.5612e-005  / coefficients.getElement(2, 20), 1, 1e-3);
		assertEquals("error", -1.01521e-006 / coefficients.getElement(2, 21), 1, 1e-3);
		assertEquals("error", -1.8595e-006  / coefficients.getElement(2, 22), 1, 1e-3);
		assertEquals("error",  1.20406e-005 / coefficients.getElement(2, 23), 1, 1e-3);

	}
	
	/** QuadraticElement(n1, n3, n8, n6, n2, n5, n7, n4) Singular Integral (n1).
	 * @throws Exception   */
	public void testGetCQuadraticElement2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N1");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error",  5.93742e-006 / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error",  3.22524e-007 / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error",  8.44813e-007 / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error", -8.27047e-006 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error", -1.59855e-006 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error", -6.76631e-007 / coefficients.getElement(0, 5), 1, 1e-3);

		assertEquals("error", -1.48862e-006 / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error", -8.79997e-006 / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error", -4.61404e-007 / coefficients.getElement(1, 11), 1, 1e-3);
		assertEquals("error",  3.94507e-006 / coefficients.getElement(1, 12), 1, 1e-3);
		assertEquals("error",  3.44193e-005 / coefficients.getElement(1, 13), 1, 1e-3);
		assertEquals("error",  1.3151e-006  / coefficients.getElement(1, 14), 1, 1e-3);
		
		assertEquals("error",  1.16732e-006 / coefficients.getElement(2, 18), 1, 1e-3);
		assertEquals("error",  1.176e-006   / coefficients.getElement(2, 19), 1, 1e-3);
		assertEquals("error",  1.92239e-005 / coefficients.getElement(2, 20), 1, 1e-3);
		assertEquals("error",  1.89256e-006 / coefficients.getElement(2, 21), 1, 1e-3);
		assertEquals("error",  2.13825e-006 / coefficients.getElement(2, 22), 1, 1e-3);
		assertEquals("error",  2.74593e-005 / coefficients.getElement(2, 23), 1, 1e-3);

	}
	
	/** QuadraticElement(n1, n3, n8, n6, n2, n5, n7, n4) Singular Integral (n7).
	 * @throws Exception   */
	public void testGetCQuadraticElement3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N7");

		coefficients = pd.getCoefficients(e, n).get("mUij");

		assertEquals("error", -1.17504e-005 / coefficients.getElement(0, 0), 1, 1e-3);
		assertEquals("error", -1.67104e-007 / coefficients.getElement(0, 1), 1, 1e-3);
		assertEquals("error",  5.83073e-008 / coefficients.getElement(0, 2), 1, 1e-3);
		assertEquals("error", -1.15569e-005 / coefficients.getElement(0, 3), 1, 1e-3);
		assertEquals("error", -6.79831e-007 / coefficients.getElement(0, 4), 1, 1e-3);
		assertEquals("error", -4.29164e-008 / coefficients.getElement(0, 5), 1, 1e-3);

		assertEquals("error",  3.70643e-007 / coefficients.getElement(1, 9), 1, 1e-3);
		assertEquals("error", -1.37192e-005 / coefficients.getElement(1, 10), 1, 1e-3);
		assertEquals("error", -1.88948e-007 / coefficients.getElement(1, 11), 1, 1e-3);
		assertEquals("error",  1.20618e-006 / coefficients.getElement(1, 12), 1, 1e-3);
		assertEquals("error",  3.84315e-005 / coefficients.getElement(1, 13), 1, 1e-3);
		assertEquals("error",  7.161e-007   / coefficients.getElement(1, 14), 1, 1e-3);
		
		assertEquals("error", -1.73869e-007 / coefficients.getElement(2, 18), 1, 1e-3);
		assertEquals("error",  2.21284e-007 / coefficients.getElement(2, 19), 1, 1e-3);
		assertEquals("error",  5.80747e-005 / coefficients.getElement(2, 20), 1, 1e-3);
		assertEquals("error",  1.33632e-007 / coefficients.getElement(2, 21), 1, 1e-3);
		assertEquals("error",  4.26286e-007 / coefficients.getElement(2, 22), 1, 1e-3);
		assertEquals("error",  2.89676e-005 / coefficients.getElement(2, 23), 1, 1e-3);

	}


}
