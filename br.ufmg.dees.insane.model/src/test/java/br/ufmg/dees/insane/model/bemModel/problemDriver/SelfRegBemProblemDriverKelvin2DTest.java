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

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A test of the integrations made by class SelfRegBemProblemDriver.
 * @author Filipe Emanuel
 * @since June 2011
 */

public class SelfRegBemProblemDriverKelvin2DTest extends TestCase {
	
	private BemModel model = new BemModel();	

	/**  */
	@Override	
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
		
		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		problemDriver.setFundamentalSolution(new Kelvin2DPlaneStrain());
		problemDriver.setIntegrationCriteria(new BemIntegrationCriterionBeer());

		AnalysisModel am = new BemPlaneStrain();
		
		Shape shapeL2 = new L2();
		Shape shapeL3 = new L3type2();
		Shape shapeQ4 = new Q4();
		Shape shapeQ8 = new Q8type2();
		
		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 26710.3);
		m.setMaterialValues(Material.POISSON, 0.245);				

		model.add(m);
		model.add(cm);
		model.add(shapeL3);
		model.add(shapeQ8);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);		
		
		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n1); el2.addNode(n3); el2.addNode(n2); model.add(el2);		
		
		Element c1 = new BemDomainCell(); c1.setLabel("C1"); c1.addNode(n2); c1.addNode(n1); c1.addNode(n4); c1.addNode(n5); model.add(c1);
		Element c2 = new BemDomainCell(); c2.setLabel("C2"); c2.addNode(n2); c2.addNode(n1); c2.addNode(n4); c2.addNode(n5); c2.addNode(n6); c2.addNode(n7); c2.addNode(n8); c2.addNode(n9); model.add(c2);

		el1.setShape(shapeL2);
		el2.setShape(shapeL3);		
		c1.setShape(shapeQ4);
		c2.setShape(shapeQ8);
		
		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
	
		}
		
		model.init();
		
	}

	/** Linear Element(n1,n3) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCLinearElement1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("CP1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.T);

		assertEquals("error", 0.0205428    , coefficients.getElement(0, 0), 1e-6);
		assertEquals("error", -0.00762699  , coefficients.getElement(0, 1), 1e-7);
		assertEquals("error", 0.0205526    , coefficients.getElement(0, 2), 1e-6);
		assertEquals("error", -0.00939661  , coefficients.getElement(0, 3), 1e-7);

		assertEquals("error", -0.015756    , coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.0157318    , coefficients.getElement(1, 1), 1e-6);
		assertEquals("error", -0.0168764   , coefficients.getElement(1, 2), 1e-6);
		assertEquals("error", 0.0194162    , coefficients.getElement(1, 3), 1e-6);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -9.06238e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -7.64236e-006, coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -9.0317e-005 , coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", -7.79941e-006, coefficients.getElement(0, 3), 1e-10);

		assertEquals("error", -7.64236e-006, coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -9.38942e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -7.79941e-006, coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -9.11111e-005, coefficients.getElement(1, 3), 1e-9);		

	}

	/** Linear Element(n1,n3) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCLinearElement2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("CP2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.T);

		assertEquals("error", 0.010504     , coefficients.getElement(0, 0), 1e-6);
		assertEquals("error", 0.0377002    , coefficients.getElement(0, 1), 1e-6);
		assertEquals("error", 0.038451     , coefficients.getElement(0, 2), 1e-5);
		assertEquals("error", 0.070759     , coefficients.getElement(0, 3), 1e-6);

		assertEquals("error", -0.033902    , coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.00267542   , coefficients.getElement(1, 1), 1e-7);
		assertEquals("error", -0.0609388   , coefficients.getElement(1, 2), 1e-6);
		assertEquals("error", 0.00886045   , coefficients.getElement(1, 3), 1e-6);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -3.71207e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", 3.77324e-006 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -1.88806e-005, coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", 3.13071e-006 , coefficients.getElement(0, 3), 1e-10);

		assertEquals("error", 3.77324e-006 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -5.08984e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 3.13071e-006 , coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -3.32267e-005, coefficients.getElement(1, 3), 1e-9);			

	}

	/** Linear Element(n1,n3) Regular Integral (n2).
	 * @throws Exception   */
	public void testGetCLinearElement3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.T);

		assertEquals("error", 0.128376     , coefficients.getElement(0, 0), 1e-5);
		assertEquals("error", -0.0251956   , coefficients.getElement(0, 1), 1e-4);
		assertEquals("error", 0.109926     , coefficients.getElement(0, 2), 1e-4);
		assertEquals("error", -0.0311177   , coefficients.getElement(0, 3), 1e-4);

		assertEquals("error", -0.0801162   , coefficients.getElement(1, 0), 1e-4);
		assertEquals("error", 0.121        , coefficients.getElement(1, 1), 1e-4);
		assertEquals("error", -0.0237854   , coefficients.getElement(1, 2), 1e-4);
		assertEquals("error", 0.238608     , coefficients.getElement(1, 3), 1e-4);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -2.61758e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -4.77839e-006, coefficients.getElement(0, 1), 1e-9);
		assertEquals("error", -2.57732e-005, coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", -1.58781e-006, coefficients.getElement(0, 3), 1e-9);

		assertEquals("error", -4.77839e-006, coefficients.getElement(1, 0), 1e-9);
		assertEquals("error", -3.15557e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -1.58781e-006, coefficients.getElement(1, 2), 1e-9);
		assertEquals("error", -1.86306e-005, coefficients.getElement(1, 3), 1e-9);

	}

	/** Linear Element(n1,n3) Singular Integral (n1).
	 * @throws Exception   */
	public void testGetCLinearElement4() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", 2.99969e-006 , coefficients.getElement(0, 0), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -2.87648e-005, coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(0, 3), 1e-10);

		assertEquals("error", 4.47807e-006 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -9.92561e-006, coefficients.getElement(1, 1), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -4.16901e-005, coefficients.getElement(1, 3), 1e-9);		

	}

	/** Linear Element(n1,n3) Singular Integral (n3).
	 * @throws Exception   */
	public void testGetCLinearElement5() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E1");
		BemNode n = (BemNode) model.getNode("N3");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -2.87648e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", 2.99969e-006 , coefficients.getElement(0, 2), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(0, 3), 1e-10);

		assertEquals("error", 4.47807e-006 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -4.16901e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -9.92561e-006, coefficients.getElement(1, 3), 1e-10);

	}

	/** Quadratic Element(n1,n3,n2) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCQuadraticElement1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("CP1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.T);

		assertEquals("error", 0.00475289   , coefficients.getElement(0, 0), 1e-7);
		assertEquals("error", 0.00298089   , coefficients.getElement(0, 1), 1e-7);
		assertEquals("error", 0.00752349   , coefficients.getElement(0, 2), 1e-7);
		assertEquals("error", -0.00824201  , coefficients.getElement(0, 3), 1e-7);
		assertEquals("error", 0.028819     , coefficients.getElement(0, 4), 1e-6);
		assertEquals("error", -0.0117625   , coefficients.getElement(0, 5), 1e-6);

		assertEquals("error", -0.00751522  , coefficients.getElement(1, 0), 1e-7);
		assertEquals("error", 0.00260357   , coefficients.getElement(1, 1), 1e-7);
		assertEquals("error", -0.0023467   , coefficients.getElement(1, 2), 1e-7);
		assertEquals("error", 0.00841842   , coefficients.getElement(1, 3), 1e-7);
		assertEquals("error", -0.0227704   , coefficients.getElement(1, 4), 1e-6);
		assertEquals("error", 0.024126     , coefficients.getElement(1, 5), 1e-6);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -5.78363e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -4.78393e-006, coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -3.08719e-005, coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", -2.76339e-006, coefficients.getElement(0, 3), 1e-10);
		assertEquals("error", -0.000137054 , coefficients.getElement(0, 4), 1e-8);
		assertEquals("error", -1.20256e-005, coefficients.getElement(0, 5), 1e-9);

		assertEquals("error", -4.78393e-006, coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -6.1399e-005 , coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -2.76339e-006, coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -2.99866e-005, coefficients.getElement(1, 3), 1e-9);
		assertEquals("error", -1.20256e-005, coefficients.getElement(1, 4), 1e-9);
		assertEquals("error", -0.000141227 , coefficients.getElement(1, 5), 1e-8);

	}

	/** Quadratic Element(n1,n3,n2) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCQuadraticElement2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("CP2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.T);

		assertEquals("error", -0.0627813   , coefficients.getElement(0, 0), 1e-4);
		assertEquals("error", -0.0136886   , coefficients.getElement(0, 1), 1e-4);
		assertEquals("error", 0.154096     , coefficients.getElement(0, 2), 1e-3);
		assertEquals("error", 0.080354     , coefficients.getElement(0, 3), 1e-3);
		assertEquals("error", -0.0427402   , coefficients.getElement(0, 4), 1e-3);
		assertEquals("error", 0.0413193    , coefficients.getElement(0, 5), 1e-4);

		assertEquals("error", -0.0331781   , coefficients.getElement(1, 0), 1e-4);
		assertEquals("error", -0.0289293   , coefficients.getElement(1, 1), 1e-4);
		assertEquals("error", 0.0258503    , coefficients.getElement(1, 2), 1e-3);
		assertEquals("error", 0.0723753    , coefficients.getElement(1, 3), 1e-3);
		assertEquals("error", -0.0879521   , coefficients.getElement(1, 4), 1e-4);
		assertEquals("error", -0.0318269   , coefficients.getElement(1, 5), 1e-3);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", -3.14929e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", 3.53549e-006 , coefficients.getElement(0, 1), 1e-9);
		assertEquals("error", 2.5689e-006  , coefficients.getElement(0, 2), 1e-8);
		assertEquals("error", 2.24231e-006 , coefficients.getElement(0, 3), 1e-8);
		assertEquals("error", -5.24183e-005, coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", 1.13791e-005 , coefficients.getElement(0, 5), 1e-8);

		assertEquals("error", 3.53549e-006 , coefficients.getElement(1, 0), 1e-9);
		assertEquals("error", -3.89962e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 2.24231e-006 , coefficients.getElement(1, 2), 1e-8);
		assertEquals("error", 1.65508e-006 , coefficients.getElement(1, 3), 1e-9);
		assertEquals("error", 1.13791e-005 , coefficients.getElement(1, 4), 1e-8);
		assertEquals("error", -5.566e-005  , coefficients.getElement(1, 5), 1e-8);

	}

	/** Quadratic Element(n1,n3,n2) Singular Integral (n1).
	 * @throws Exception   */
	public void testGetCQuadraticElement3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);

		assertEquals("error", 1.24932e-005 , coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -3.6432e-006 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -1.84005e-005, coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", 1.6018e-006  , coefficients.getElement(0, 3), 1e-10);
		assertEquals("error", -4.21498e-005, coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", -3.91283e-006, coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", -3.6432e-006 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", 4.88902e-006 , coefficients.getElement(1, 1), 1e-10);
		assertEquals("error", 1.6018e-006  , coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -2.37289e-005, coefficients.getElement(1, 3), 1e-9);
		assertEquals("error", -3.91283e-006, coefficients.getElement(1, 4), 1e-10);
		assertEquals("error", -6.42665e-005, coefficients.getElement(1, 5), 1e-9);

	}

	/** Quadratic Element(n1,n3,n2) Singular Integral (n3).
	 * @throws Exception   */
	public void testGetCQuadraticElement4() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N3");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);	

		assertEquals("error", -2.84798e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", 4.36558e-006 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", 1.06877e-005 , coefficients.getElement(0, 2), 1e-9);
		assertEquals("error", -4.56537e-007, coefficients.getElement(0, 3), 1e-11);
		assertEquals("error", -4.57364e-005, coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", 8.80104e-006 , coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", 4.36558e-006 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -3.55693e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -4.56537e-007, coefficients.getElement(1, 2), 1e-11);
		assertEquals("error", 1.83855e-005 , coefficients.getElement(1, 3), 1e-9);
		assertEquals("error", 8.80104e-006 , coefficients.getElement(1, 4), 1e-10);
		assertEquals("error", -3.77856e-005, coefficients.getElement(1, 5), 1e-9);

	}

	/** Quadratic Element(n1,n3,n2) Singular Integral (n2).
	 * @throws Exception   */
	public void testGetCQuadraticElement5() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemBoundaryElement e = (BemBoundaryElement) model.getElement("E2");
		BemNode n = (BemNode) model.getNode("N2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(e, n);

		coefficients = coefficientsArray.get(BemBoundaryElement.U);		

		assertEquals("error", -1.38177e-005, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -1.43613e-006, coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -6.90354e-006, coefficients.getElement(0, 2), 1e-10);
		assertEquals("error", 3.41541e-006 , coefficients.getElement(0, 3), 1e-10);
		assertEquals("error", 2.03371e-005 , coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", 5.33721e-006 , coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", -1.43613e-006, coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", -2.48045e-005, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 3.41541e-006 , coefficients.getElement(1, 2), 1e-10);
		assertEquals("error", -3.64577e-006, coefficients.getElement(1, 3), 1e-10);
		assertEquals("error", 5.33721e-006 , coefficients.getElement(1, 4), 1e-10);
		assertEquals("error", 3.19745e-006 , coefficients.getElement(1, 5), 1e-9);

	}

	/** Linear Cell(n2,n1,n4,n5) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCLinearCell1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode n = (BemNode) model.getNode("CP1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", -9.66805e-007, coefficients.getElement(0, 0), 1e-10);
		assertEquals("error", 2.29213e-007 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", 9.49338e-007 , coefficients.getElement(0, 2), 1e-10);

		assertEquals("error", 1.62011e-007 , coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", 3.69827e-007 , coefficients.getElement(1, 1), 1e-10);
		assertEquals("error", -8.62713e-007, coefficients.getElement(1, 2), 1e-10);


		assertEquals("error", -1.01e-006   , coefficients.getElement(0, 3), 1e-9);
		assertEquals("error", 2.71316e-007 , coefficients.getElement(0, 4), 1e-10);
		assertEquals("error", 9.18547e-007 , coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", 1.80374e-007 , coefficients.getElement(1, 3), 1e-10);
		assertEquals("error", 3.18259e-007 , coefficients.getElement(1, 4), 1e-10);
		assertEquals("error", -8.22231e-007, coefficients.getElement(1, 5), 1e-10);


		assertEquals("error", -1.06e-006   , coefficients.getElement(0, 6), 1e-9);
		assertEquals("error", 3.2784e-007  , coefficients.getElement(0, 7), 1e-10);
		assertEquals("error", 8.59864e-007 , coefficients.getElement(0, 8), 1e-10);

		assertEquals("error", 1.97681e-007 , coefficients.getElement(1, 6), 1e-10);
		assertEquals("error", 2.49621e-007 , coefficients.getElement(1, 7), 1e-10);
		assertEquals("error", -7.56045e-007, coefficients.getElement(1, 8), 1e-10);


		assertEquals("error", -1.01926e-006, coefficients.getElement(0, 9), 1e-9);
		assertEquals("error", 2.89606e-007 , coefficients.getElement(0, 10), 1e-10);
		assertEquals("error", 8.89226e-007 , coefficients.getElement(0, 11), 1e-10);

		assertEquals("error", 1.85605e-007 , coefficients.getElement(1, 9), 1e-10);
		assertEquals("error", 2.89688e-007 , coefficients.getElement(1, 10), 1e-10);
		assertEquals("error", -7.90565e-007, coefficients.getElement(1, 11), 1e-10);
		
		
		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", 0.000287408 , coefficients.getElement(0, 0), 1e-7);
		assertEquals("error", -0.000578426, coefficients.getElement(0, 1), 1e-7);
		assertEquals("error", 0.001395    , coefficients.getElement(0, 2), 1e-6);

		assertEquals("error", -0.000858032, coefficients.getElement(1, 0), 1e-7);
		assertEquals("error", 0.00114905  , coefficients.getElement(1, 1), 1e-6);
		assertEquals("error", 0.000322486 , coefficients.getElement(1, 2), 1e-7);

		assertEquals("error", 0.000974218 , coefficients.getElement(2, 0), 1e-7);
		assertEquals("error", -9.82983e-05, coefficients.getElement(2, 1), 1e-8);
		assertEquals("error", -0.000718229, coefficients.getElement(2, 2), 1e-7);		


		assertEquals("error", 0.000125786 , coefficients.getElement(0, 3), 1e-7);
		assertEquals("error", -0.000443864, coefficients.getElement(0, 4), 1e-7);
		assertEquals("error", 0.00134786  , coefficients.getElement(0, 5), 1e-6);

		assertEquals("error", -0.000749469, coefficients.getElement(1, 3), 1e-7);
		assertEquals("error", 0.00106755  , coefficients.getElement(1, 4), 1e-6);
		assertEquals("error", 0.000200931 , coefficients.getElement(1, 5), 1e-7);

		assertEquals("error", 0.000968403 , coefficients.getElement(2, 3), 1e-7);
		assertEquals("error", -0.000178522, coefficients.getElement(2, 4), 1e-7);
		assertEquals("error", -0.000596667, coefficients.getElement(2, 5), 1e-7);


		assertEquals("error", -9.17211e-05, coefficients.getElement(0, 6), 1e-8);
		assertEquals("error", -0.000294118, coefficients.getElement(0, 7), 1e-7);
		assertEquals("error", 0.00140511  , coefficients.getElement(0, 8), 1e-6);

		assertEquals("error", -0.000664826, coefficients.getElement(1, 6), 1e-7);
		assertEquals("error", 0.00105066  , coefficients.getElement(1, 7), 1e-6);
		assertEquals("error", 7.03857e-005, coefficients.getElement(1, 8), 1e-8);

		assertEquals("error", 0.00104361  , coefficients.getElement(2, 6), 1e-6);
		assertEquals("error", -0.00029111 , coefficients.getElement(2, 7), 1e-7);
		assertEquals("error", -0.000479472, coefficients.getElement(2, 8), 1e-7);


		assertEquals("error", 5.11076e-005, coefficients.getElement(0, 9), 1e-8);
		assertEquals("error", -0.000418512, coefficients.getElement(0, 10), 1e-7);
		assertEquals("error", 0.00146866  , coefficients.getElement(0, 11), 1e-6);

		assertEquals("error", -0.000771508, coefficients.getElement(1, 9), 1e-7);
		assertEquals("error", 0.00113891  , coefficients.getElement(1, 10), 1e-6);
		assertEquals("error", 0.0001631   , coefficients.getElement(1, 11), 1e-7);

		assertEquals("error", 0.00106888  , coefficients.getElement(2, 9), 1e-6);
		assertEquals("error", -0.000236681, coefficients.getElement(2, 10), 1e-7);
		assertEquals("error", -0.00059501 , coefficients.getElement(2, 11), 1e-7);

	}

	/** Linear Cell(n2,n1,n4,n5) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCLinearCell2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode n = (BemNode) model.getNode("CP2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", -3.67071e-006, coefficients.getElement(0, 3), 1e-9);
		assertEquals("error", 1.11556e-006 , coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", -2.92306e-006, coefficients.getElement(0, 5), 1e-9);

		assertEquals("error", -5.53395e-007, coefficients.getElement(1, 3), 1e-10);
		assertEquals("error", -1.04731e-006, coefficients.getElement(1, 4), 1e-9);
		assertEquals("error", -2.66706e-006, coefficients.getElement(1, 5), 1e-9);

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", 0.00963517 , coefficients.getElement(0, 9), 1e-6);
		assertEquals("error", -0.00833179, coefficients.getElement(0, 10), 1e-6);
		assertEquals("error", -0.00668594, coefficients.getElement(0, 11), 1e-6);

		assertEquals("error", -0.00707952, coefficients.getElement(1, 9), 1e-6);
		assertEquals("error", 0.00577613 , coefficients.getElement(1, 10), 1e-6);
		assertEquals("error", -0.0113788 , coefficients.getElement(1, 11), 1e-5);

		assertEquals("error", -0.00226007, coefficients.getElement(2, 9), 1e-6);
		assertEquals("error", -0.00695296, coefficients.getElement(2, 10), 1e-6);
		assertEquals("error", -0.00770565, coefficients.getElement(2, 11), 1e-6);

	}

	/** Linear Cell(n2,n1,n4,n5) Singular Integral (n2).
	 * @throws Exception   */
	public void testGetCLinearCell3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode n = (BemNode) model.getNode("N2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", -1.63559e-005, coefficients.getElement(0, 0), 1e-8);
		assertEquals("error", 5.35797e-006 , coefficients.getElement(0, 1), 1e-9);
		assertEquals("error", -9.03602e-006, coefficients.getElement(0, 2), 1e-9);

		assertEquals("error", 1.55414e-006 , coefficients.getElement(1, 0), 1e-9);
		assertEquals("error", -8.70775e-006, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -1.09233e-005, coefficients.getElement(1, 2), 1e-8);


		assertEquals("error", -1.13685e-005, coefficients.getElement(0, 3), 1e-8);
		assertEquals("error", 4.9179e-006  , coefficients.getElement(0, 4), 1e-9);
		assertEquals("error", -2.92611e-006, coefficients.getElement(0, 5), 1e-9);

		assertEquals("error", -4.50375e-007, coefficients.getElement(1, 3), 1e-10);
		assertEquals("error", -1.22198e-006, coefficients.getElement(1, 4), 1e-9);
		assertEquals("error", -4.63152e-006, coefficients.getElement(1, 5), 1e-9);


		assertEquals("error", -6.23225e-006, coefficients.getElement(0, 6), 1e-9);
		assertEquals("error", 1.89631e-006 , coefficients.getElement(0, 7), 1e-9);
		assertEquals("error", -4.48038e-006, coefficients.getElement(0, 8), 1e-9);

		assertEquals("error", -3.49599e-007, coefficients.getElement(1, 6), 1e-10);
		assertEquals("error", -2.44073e-006, coefficients.getElement(1, 7), 1e-9);
		assertEquals("error", -4.52257e-006, coefficients.getElement(1, 8), 1e-9);


		assertEquals("error", -4.64821e-006, coefficients.getElement(0, 9), 1e-9);
		assertEquals("error", 2.73101e-007 , coefficients.getElement(0, 10), 1e-10);
		assertEquals("error", -6.03765e-006, coefficients.getElement(0, 11), 1e-9);

		assertEquals("error", 2.06077e-006 , coefficients.getElement(1, 9), 1e-9);
		assertEquals("error", -7.53124e-006, coefficients.getElement(1, 10), 1e-9);
		assertEquals("error", -6.20378e-006, coefficients.getElement(1, 11), 1e-9);

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", -0.0394732, coefficients.getElement(0, 0), 1e-5);
		assertEquals("error", 0.0205651 , coefficients.getElement(0, 1), 1e-5);
		assertEquals("error", -0.0202518, coefficients.getElement(0, 2), 1e-5);

		assertEquals("error", 0.00239852, coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.0165096 , coefficients.getElement(1, 1), 1e-5);
		assertEquals("error", -0.0137776, coefficients.getElement(1, 2), 1e-5);

		assertEquals("error", -0.0119146 , coefficients.getElement(2, 0), 1e-5);
		assertEquals("error", -0.00544037, coefficients.getElement(2, 1), 1e-6);
		assertEquals("error", 0.0114818  , coefficients.getElement(2, 2), 1e-5);


		assertEquals("error", 0.0439701 , coefficients.getElement(0, 9), 1e-5);
		assertEquals("error", -0.0264395, coefficients.getElement(0, 10), 1e-5);
		assertEquals("error", -0.0453855, coefficients.getElement(0, 11), 1e-5);

		assertEquals("error", -0.00959647, coefficients.getElement(1, 9), 1e-6);
		assertEquals("error", -0.00793406, coefficients.getElement(1, 10), 1e-6);
		assertEquals("error", -0.0911659 , coefficients.getElement(1, 11), 1e-5);

		assertEquals("error", -0.0119304, coefficients.getElement(2, 9), 1e-5);
		assertEquals("error", -0.0577108, coefficients.getElement(2, 10), 1e-5);
		assertEquals("error", -0.018018 , coefficients.getElement(2, 11), 1e-5);

	}

	/** Linear Cell(n2,n1,n4,n5) Singular Integral (n4).
	 * @throws Exception   */
	public void testGetCLinearCell4() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C1");
		BemNode n = (BemNode) model.getNode("N4");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", 5.213e-006   , coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -1.11121e-006, coefficients.getElement(0, 1), 1e-9);
		assertEquals("error", 5.08443e-006 , coefficients.getElement(0, 2), 1e-9);

		assertEquals("error", -3.50529e-007, coefficients.getElement(1, 0), 1e-10);
		assertEquals("error", 4.02183e-006 , coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 4.96106e-006 , coefficients.getElement(1, 2), 1e-9);


		assertEquals("error", 3.04205e-006 , coefficients.getElement(0, 3), 1e-9);
		assertEquals("error", 1.74581e-007 , coefficients.getElement(0, 4), 1e-10);
		assertEquals("error", 5.92374e-006 , coefficients.getElement(0, 5), 1e-9);

		assertEquals("error", -4.10545e-006, coefficients.getElement(1, 3), 1e-9);
		assertEquals("error", 1.08801e-005 , coefficients.getElement(1, 4), 1e-8);
		assertEquals("error", 4.93646e-006 , coefficients.getElement(1, 5), 1e-9);	


		assertEquals("error", 1.27915e-005 , coefficients.getElement(0, 6), 1e-8);
		assertEquals("error", -3.62617e-006, coefficients.getElement(0, 7), 1e-9);
		assertEquals("error", 1.02761e-005 , coefficients.getElement(0, 8), 1e-8);

		assertEquals("error", -3.81322e-006, coefficients.getElement(1, 6), 1e-8);
		assertEquals("error", 1.33305e-005 , coefficients.getElement(1, 7), 1e-9);
		assertEquals("error", 9.94208e-006 , coefficients.getElement(1, 8), 1e-9);


		assertEquals("error", 1.00932e-005 , coefficients.getElement(0, 9), 1e-9);
		assertEquals("error", -3.95004e-006, coefficients.getElement(0, 10), 1e-8);
		assertEquals("error", 4.49127e-006 , coefficients.getElement(0, 11), 1e-9);

		assertEquals("error", 3.67345e-007 , coefficients.getElement(1, 9), 1e-10);
		assertEquals("error", 2.41835e-006 , coefficients.getElement(1, 10), 1e-9);
		assertEquals("error", 5.14422e-006 , coefficients.getElement(1, 11), 1e-9);

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", -0.0118054, coefficients.getElement(0, 6), 1e-5);
		assertEquals("error", 0.0117847 , coefficients.getElement(0, 7), 1e-5);
		assertEquals("error", -0.0158166, coefficients.getElement(0, 8), 1e-5);

		assertEquals("error", 0.0117648 , coefficients.getElement(1, 6), 1e-5);
		assertEquals("error", -0.0117442, coefficients.getElement(1, 7), 1e-5);
		assertEquals("error", -0.0115556, coefficients.getElement(1, 8), 1e-5);

		assertEquals("error", -0.00911044, coefficients.getElement(2, 6), 1e-6);
		assertEquals("error", -0.0048494 , coefficients.getElement(2, 7), 1e-6);
		assertEquals("error", 0.0117748  , coefficients.getElement(2, 8), 1e-5);


		assertEquals("error", 0.0568307 , coefficients.getElement(0, 3), 1e-5);
		assertEquals("error", -0.0122662, coefficients.getElement(0, 4), 1e-5);
		assertEquals("error", -0.0304419, coefficients.getElement(0, 5), 1e-5);

		assertEquals("error", 0.0305506 , coefficients.getElement(1, 3), 1e-5);
		assertEquals("error", -0.0751152, coefficients.getElement(1, 4), 1e-5);
		assertEquals("error", -0.0772471, coefficients.getElement(1, 5), 1e-5);

		assertEquals("error", -0.00405812, coefficients.getElement(2, 3), 1e-6);
		assertEquals("error", -0.0508633 , coefficients.getElement(2, 4), 1e-5);
		assertEquals("error", 0.00914221 , coefficients.getElement(2, 5), 1e-6);

	}	

	/** Quadratic Cell(n2,n1,n4,n5,n6,n7,n8,n9) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCQuadraticCell1() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C2");
		BemNode n = (BemNode) model.getNode("CP1");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", 3.33682e-007 , coefficients.getElement(0, 0), 1e-10);
		assertEquals("error", -1.12897e-007, coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -2.49985e-007, coefficients.getElement(0, 2), 1e-10);

		assertEquals("error", -6.76657e-008, coefficients.getElement(1, 0), 1e-11);
		assertEquals("error", -5.54903e-008, coefficients.getElement(1, 1), 1e-11);
		assertEquals("error", 2.1395e-007  , coefficients.getElement(1, 2), 1e-10);


		assertEquals("error", 3.00679e-007 , coefficients.getElement(0, 3), 1e-10);
		assertEquals("error", -8.60237e-008, coefficients.getElement(0, 4), 1e-11);
		assertEquals("error", -2.60312e-007, coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", -5.41392e-008, coefficients.getElement(1, 3), 1e-11);
		assertEquals("error", -8.51295e-008, coefficients.getElement(1, 4), 1e-11);
		assertEquals("error", 2.3175e-007  , coefficients.getElement(1, 5), 1e-10);


		assertEquals("error", 4.30385e-007 , coefficients.getElement(0, 6), 1e-10);
		assertEquals("error", -1.17806e-007, coefficients.getElement(0, 7), 1e-10);
		assertEquals("error", -3.87109e-007, coefficients.getElement(0, 8), 1e-10);

		assertEquals("error", -7.84401e-008, coefficients.getElement(1, 6), 1e-11);
		assertEquals("error", -1.30065e-007, coefficients.getElement(1, 7), 1e-10);
		assertEquals("error", 3.44935e-007 , coefficients.getElement(1, 8), 1e-10);


		assertEquals("error", 3.42521e-007 , coefficients.getElement(0, 9), 1e-10);
		assertEquals("error", -9.42926e-008, coefficients.getElement(0, 10), 1e-11);
		assertEquals("error", -3.05566e-007, coefficients.getElement(0, 11), 1e-10);

		assertEquals("error", -6.1077e-008 , coefficients.getElement(1, 9), 1e-11);
		assertEquals("error", -1.04074e-007, coefficients.getElement(1, 10), 1e-10);
		assertEquals("error", 2.73183e-007 , coefficients.getElement(1, 11), 1e-10);		


		assertEquals("error", -1.51854e-006, coefficients.getElement(0, 12), 1e-9);
		assertEquals("error", 4.03177e-007 , coefficients.getElement(0, 13), 1e-10);
		assertEquals("error", 1.39205e-006 , coefficients.getElement(0, 14), 1e-9);

		assertEquals("error", 2.69685e-007 , coefficients.getElement(1, 12), 1e-10);
		assertEquals("error", 4.88468e-007 , coefficients.getElement(1, 13), 1e-10);
		assertEquals("error", -1.24799e-006, coefficients.getElement(1, 14), 1e-9);


		assertEquals("error", -1.36382e-006, coefficients.getElement(0, 15), 1e-9);
		assertEquals("error", 4.09118e-007 , coefficients.getElement(0, 16), 1e-10);
		assertEquals("error", 1.13787e-006 , coefficients.getElement(0, 17), 1e-9);

		assertEquals("error", 2.52906e-007 , coefficients.getElement(1, 15), 1e-10);
		assertEquals("error", 3.44883e-007 , coefficients.getElement(1, 16), 1e-10);
		assertEquals("error", -1.00421e-006, coefficients.getElement(1, 17), 1e-9);


		assertEquals("error", -1.20422e-006, coefficients.getElement(0, 18), 1e-9);
		assertEquals("error", 3.61475e-007 , coefficients.getElement(0, 19), 1e-10);
		assertEquals("error", 1.00406e-006 , coefficients.getElement(0, 20), 1e-9);

		assertEquals("error", 2.23242e-007 , coefficients.getElement(1, 18), 1e-10);
		assertEquals("error", 3.04196e-007 , coefficients.getElement(1, 19), 1e-10);
		assertEquals("error", -8.86114e-007, coefficients.getElement(1, 20), 1e-10);


		assertEquals("error", -1.45051e-006, coefficients.getElement(0, 21), 1e-9);
		assertEquals("error", 3.84587e-007 , coefficients.getElement(0, 22), 1e-10);
		assertEquals("error", 1.33055e-006 , coefficients.getElement(0, 23), 1e-9);

		assertEquals("error", 2.56926e-007 , coefficients.getElement(1, 21), 1e-10);
		assertEquals("error", 4.68303e-007 , coefficients.getElement(1, 22), 1e-10);
		assertEquals("error", -1.1934e-006 , coefficients.getElement(1, 23), 1e-9);	

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", 7.95276e-005, coefficients.getElement(0, 0), 1e-8);
		assertEquals("error", 5.34141e-005, coefficients.getElement(0, 1), 1e-8);
		assertEquals("error", -0.000439303, coefficients.getElement(0, 2), 1e-7);

		assertEquals("error", 0.000181142 , coefficients.getElement(1, 0), 1e-7);
		assertEquals("error", -0.000314084, coefficients.getElement(1, 1), 1e-7);
		assertEquals("error", 2.23974e-005, coefficients.getElement(1, 2), 1e-8);

		assertEquals("error", -0.000337161, coefficients.getElement(2, 0), 1e-7);
		assertEquals("error", 0.000124539 , coefficients.getElement(2, 1), 1e-7);
		assertEquals("error", 0.000117278 , coefficients.getElement(2, 2), 1e-7);		


		assertEquals("error", -1.38833e-005, coefficients.getElement(0, 3), 1e-8);
		assertEquals("error", 0.000124793  , coefficients.getElement(0, 4), 1e-7);
		assertEquals("error", -0.000441743 , coefficients.getElement(0, 5), 1e-7);

		assertEquals("error", 0.000231353  , coefficients.getElement(1, 3), 1e-7);
		assertEquals("error", -0.000342263 , coefficients.getElement(1, 4), 1e-7);
		assertEquals("error", -5.06369e-005, coefficients.getElement(1, 5), 1e-8);

		assertEquals("error", -0.00032111 , coefficients.getElement(2, 3), 1e-7);
		assertEquals("error", 6.99962e-005, coefficients.getElement(2, 4), 1e-8);
		assertEquals("error", 0.000178073 , coefficients.getElement(2, 5), 1e-7);


		assertEquals("error", -4.5767e-005, coefficients.getElement(0, 6), 1e-8);
		assertEquals("error", 0.000191623 , coefficients.getElement(0, 7), 1e-7);
		assertEquals("error", -0.000607443, coefficients.getElement(0, 8), 1e-7);

		assertEquals("error", 0.00033176   , coefficients.getElement(1, 6), 1e-7);
		assertEquals("error", -0.000477617 , coefficients.getElement(1, 7), 1e-7);
		assertEquals("error", -7.95937e-005, coefficients.getElement(1, 8), 1e-8);

		assertEquals("error", -0.000439119, coefficients.getElement(2, 6), 1e-7);
		assertEquals("error", 8.87302e-005, coefficients.getElement(2, 7), 1e-8);
		assertEquals("error", 0.000261692 , coefficients.getElement(2, 8), 1e-7);


		assertEquals("error", -3.36351e-005, coefficients.getElement(0, 9), 1e-8);
		assertEquals("error", 0.000143325  , coefficients.getElement(0, 10), 1e-7);
		assertEquals("error", -0.000455522 , coefficients.getElement(0, 11), 1e-6);

		assertEquals("error", 0.000248714  , coefficients.getElement(1, 9), 1e-7);
		assertEquals("error", -0.000358404 , coefficients.getElement(1, 10), 1e-7);
		assertEquals("error", -6.44486e-005, coefficients.getElement(1, 11), 1e-8);

		assertEquals("error", -0.000328129, coefficients.getElement(2, 9), 1e-7);
		assertEquals("error", 6.29441e-005, coefficients.getElement(2, 10), 1e-8);
		assertEquals("error", 0.000196019 , coefficients.getElement(2, 11), 1e-7);



		assertEquals("error", 0.000221689 , coefficients.getElement(0, 12), 1e-7);
		assertEquals("error", -0.000710813, coefficients.getElement(0, 13), 1e-7);
		assertEquals("error", 0.00209919  , coefficients.getElement(0, 14), 1e-6);

		assertEquals("error", -0.00118076, coefficients.getElement(1, 12), 1e-6);
		assertEquals("error", 0.00166988 , coefficients.getElement(1, 13), 1e-6);
		assertEquals("error", 0.000331024, coefficients.getElement(1, 14), 1e-7);

		assertEquals("error", 0.00150379  , coefficients.getElement(2, 12), 1e-6);
		assertEquals("error", -0.000264378, coefficients.getElement(2, 13), 1e-7);
		assertEquals("error", -0.000945785, coefficients.getElement(2, 14), 1e-7);		


		assertEquals("error", -4.61079e-005, coefficients.getElement(0, 15), 1e-8);
		assertEquals("error", -0.000431905 , coefficients.getElement(0, 16), 1e-7);
		assertEquals("error", 0.0018048    , coefficients.getElement(0, 17), 1e-6);

		assertEquals("error", -0.000891172, coefficients.getElement(1, 15), 1e-7);
		assertEquals("error", 0.00136919  , coefficients.getElement(1, 16), 1e-6);
		assertEquals("error", 0.000131551 , coefficients.getElement(1, 17), 1e-7);

		assertEquals("error", 0.00133039  , coefficients.getElement(2, 15), 1e-6);
		assertEquals("error", -0.000342855, coefficients.getElement(2, 16), 1e-7);
		assertEquals("error", -0.000661539, coefficients.getElement(2, 17), 1e-7);


		assertEquals("error", -4.4572e-005, coefficients.getElement(0, 18), 1e-8);
		assertEquals("error", -0.00039708 , coefficients.getElement(0, 19), 1e-7);
		assertEquals("error", 0.00166569  , coefficients.getElement(0, 20), 1e-6);

		assertEquals("error", -0.000821413, coefficients.getElement(1, 18), 1e-7);
		assertEquals("error", 0.00126306  , coefficients.getElement(1, 19), 1e-6);
		assertEquals("error", 0.000120399 , coefficients.getElement(1, 20), 1e-7);

		assertEquals("error", 0.0012281   , coefficients.getElement(2, 18), 1e-6);
		assertEquals("error", -0.000317192, coefficients.getElement(2, 19), 1e-7);
		assertEquals("error", -0.000609246, coefficients.getElement(2, 20), 1e-7);


		assertEquals("error", 0.000227481 , coefficients.getElement(0, 21), 1e-7);
		assertEquals("error", -0.000717846, coefficients.getElement(0, 22), 1e-7);
		assertEquals("error", 0.00210951  , coefficients.getElement(0, 23), 1e-6);

		assertEquals("error", -0.00118898, coefficients.getElement(1, 21), 1e-6);
		assertEquals("error", 0.00167935 , coefficients.getElement(1, 22), 1e-6);
		assertEquals("error", 0.000337496, coefficients.getElement(1, 23), 1e-7);

		assertEquals("error", 0.00151     , coefficients.getElement(2, 21), 1e-6);
		assertEquals("error", -0.000262021, coefficients.getElement(2, 22), 1e-7);
		assertEquals("error", -0.000953414, coefficients.getElement(2, 23), 1e-7);

	}

	/** Quadratic Cell(n2,n1,n4,n5,n6,n7,n8,n9) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCQuadraticCell2() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C2");
		BemNode n = (BemNode) model.getNode("CP2");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", 2.98695e-007, coefficients.getElement(0, 3), 1e-10);
		assertEquals("error", 2.28264e-007, coefficients.getElement(0, 4), 1e-10);
		assertEquals("error", 9.83219e-007, coefficients.getElement(0, 5), 1e-10);

		assertEquals("error", -1.0398e-007, coefficients.getElement(1, 3), 1e-10);
		assertEquals("error", 8.38379e-007, coefficients.getElement(1, 4), 1e-10);
		assertEquals("error", 1.00837e-006, coefficients.getElement(1, 5), 1e-9);		

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", 0.000979646 , coefficients.getElement(0, 0), 1e-7);
		assertEquals("error", -0.000374166, coefficients.getElement(0, 1), 1e-7);
		assertEquals("error", 0.00148899  , coefficients.getElement(0, 2), 1e-6);

		assertEquals("error", 0.000207569 , coefficients.getElement(1, 0), 1e-7);
		assertEquals("error", -0.000813049, coefficients.getElement(1, 1), 1e-7);
		assertEquals("error", -0.000559655, coefficients.getElement(1, 2), 1e-7);

		assertEquals("error", 0.0012613    , coefficients.getElement(2, 0), 1e-6);
		assertEquals("error", -0.000787341 , coefficients.getElement(2, 1), 1e-7);
		assertEquals("error", -8.32982e-005, coefficients.getElement(2, 2), 1e-8);		

	}
	
	/** Quadratic Cell(n2,n1,n4,n5,n6,n7,n8,n9) Singular Integral (n2).
	 * @throws Exception   */
	public void testGetCQuadraticCell3() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C2");
		BemNode n = (BemNode) model.getNode("N2");

		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", -2.05836e-006, coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", 6.31185e-007 , coefficients.getElement(0, 1), 1e-10);
		assertEquals("error", -2.12307e-006, coefficients.getElement(0, 2), 1e-9);

		assertEquals("error", 1.45081e-006 , coefficients.getElement(1, 0), 1e-9);
		assertEquals("error", -3.86496e-006, coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", -1.48159e-006, coefficients.getElement(1, 2), 1e-9);
		
		assertEquals("error", 3.48787e-006 , coefficients.getElement(0, 9), 1e-9);
		assertEquals("error", -1.02109e-006, coefficients.getElement(0, 10), 1e-9);
		assertEquals("error", 2.73041e-006 , coefficients.getElement(0, 11), 1e-9);

		assertEquals("error", 3.05497e-007, coefficients.getElement(1, 9), 1e-10);
		assertEquals("error", 1.33252e-006, coefficients.getElement(1, 10), 1e-9);
		assertEquals("error", 2.6307e-006 , coefficients.getElement(1, 11), 1e-9);	

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", -0.119994, coefficients.getElement(0, 0), 1e-4);
		assertEquals("error", 0.0400806, coefficients.getElement(0, 1), 1e-5);
		assertEquals("error", 0.0969104, coefficients.getElement(0, 2), 1e-5);

		assertEquals("error", -0.0366992, coefficients.getElement(1, 0), 1e-5);
		assertEquals("error", 0.116613  , coefficients.getElement(1, 1), 1e-4);
		assertEquals("error", 0.0972945 , coefficients.getElement(1, 2), 1e-5);

		assertEquals("error", 0.0493302, coefficients.getElement(2, 0), 1e-5);
		assertEquals("error", 0.0497143, coefficients.getElement(2, 1), 1e-5);
		assertEquals("error", 0.0016907, coefficients.getElement(2, 2), 1e-6);
		
		assertEquals("error", -0.0868914, coefficients.getElement(0, 12), 1e-5);
		assertEquals("error", 0.0264842 , coefficients.getElement(0, 13), 1e-5);
		assertEquals("error", -0.164428 , coefficients.getElement(0, 14), 1e-4);

		assertEquals("error", -0.031554 , coefficients.getElement(1, 12), 1e-5);
		assertEquals("error", 0.0919612 , coefficients.getElement(1, 13), 1e-5);
		assertEquals("error", -0.0656308, coefficients.getElement(1, 14), 1e-5);

		assertEquals("error", -0.108064  , coefficients.getElement(2, 12), 1e-4);
		assertEquals("error", -0.00926632, coefficients.getElement(2, 13), 1e-6);
		assertEquals("error", -0.0025349 , coefficients.getElement(2, 14), 1e-6);

	}
	
	/** Quadratic Cell(n2,n1,n4,n5,n6,n7,n8,n9) Singular Integral (n9).
	 * @throws Exception   */
	public void testGetCQuadraticCell4() throws Exception {
		
		IMatrix coefficients = new IMatrix(0, 0);
		BemProblemDriver pd = (BemProblemDriver) model.getProblemDriver();
		BemDomainCell c = (BemDomainCell) model.getElement("C2");
		BemNode n = (BemNode) model.getNode("N9");
		
		HashMap<String, IMatrix> coefficientsArray = pd.getC(c, n);

		coefficients = coefficientsArray.get(BemDomainCell.E);

		assertEquals("error", 5.61223e-006 , coefficients.getElement(0, 0), 1e-9);
		assertEquals("error", -2.95471e-006, coefficients.getElement(0, 1), 1e-9);
		assertEquals("error", 2.66095e-006 , coefficients.getElement(0, 2), 1e-9);

		assertEquals("error", -1.45839e-006, coefficients.getElement(1, 0), 1e-9);
		assertEquals("error", 4.24098e-006 , coefficients.getElement(1, 1), 1e-9);
		assertEquals("error", 9.79468e-007 , coefficients.getElement(1, 2), 1e-10);
		
		assertEquals("error", -2.66771e-005, coefficients.getElement(0, 21), 1e-8);
		assertEquals("error", 8.87159e-006 , coefficients.getElement(0, 22), 1e-9);
		assertEquals("error", 1.06724e-006 , coefficients.getElement(0, 23), 1e-9);

		assertEquals("error", -1.45382e-006, coefficients.getElement(1, 21), 1e-9);
		assertEquals("error", 3.15678e-006 , coefficients.getElement(1, 22), 1e-9);
		assertEquals("error", -1.74876e-005, coefficients.getElement(1, 23), 1e-8);	

		coefficientsArray = pd.getDualInternalVariableBIECoefficients(c, n);
		
		coefficients = coefficientsArray.get(BemDomainCell.W);

		assertEquals("error", 0.0528082 , coefficients.getElement(0, 3), 1e-5);
		assertEquals("error", -0.0200274, coefficients.getElement(0, 4), 1e-5);
		assertEquals("error", -0.0034999, coefficients.getElement(0, 5), 1e-6);

		assertEquals("error", 0.0114679 , coefficients.getElement(1, 3), 1e-5);
		assertEquals("error", -0.0442488, coefficients.getElement(1, 4), 1e-5);
		assertEquals("error", -0.0130161, coefficients.getElement(1, 5), 1e-5);

		assertEquals("error", 0.000546518, coefficients.getElement(2, 3), 1e-7);
		assertEquals("error", -0.00896967, coefficients.getElement(2, 4), 1e-6);
		assertEquals("error", -0.00427971, coefficients.getElement(2, 5), 1e-6);
		
		assertEquals("error", -0.103521  , coefficients.getElement(0, 21), 1e-4);
		assertEquals("error", 0.0413144  , coefficients.getElement(0, 22), 1e-5);
		assertEquals("error", -0.00321892, coefficients.getElement(0, 23), 1e-6);

		assertEquals("error", -0.0184524, coefficients.getElement(1, 21), 1e-5);
		assertEquals("error", 0.0806587 , coefficients.getElement(1, 22), 1e-5);
		assertEquals("error", 0.00335519, coefficients.getElement(1, 23), 1e-6);

		assertEquals("error", -0.00325231, coefficients.getElement(2, 21), 1e-6);
		assertEquals("error", 0.0033218  , coefficients.getElement(2, 22), 1e-6);
		assertEquals("error", 0.011431   , coefficients.getElement(2, 23), 1e-5);

	}

}
