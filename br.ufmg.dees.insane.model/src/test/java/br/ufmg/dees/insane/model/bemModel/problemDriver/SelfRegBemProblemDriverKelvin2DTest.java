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

import java.util.ArrayList;
import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Solid;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.element.Bar;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;

/** A test of the integrations made by class SelfRegBemProblemDriver.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since June 2011
 */

public class SelfRegBemProblemDriverKelvin2DTest extends TestCase {

	private Element linearElement = new Bar();
	private Element quadraticElement = new Bar();
	
	private Node n1 = new Node(new IPoint3d(5.23, 0.98));
	private Node n2 = new Node(new IPoint3d(0.53, 1.79));
	private Node n3 = new Node(new IPoint3d(-0.88, -0.93));	
	private Node cp1 = new Node(new IPoint3d(-15.0, 15.0));
	private Node cp2 = new Node(new IPoint3d(-2.01, -1.02));
	
	private BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
	private IMatrix coefficients = new IMatrix(0, 0);

	/**  */
	@Override	
	public void setUp() {

		PointValues pv = new IntPointValues();
		pv.addPointValue(1);
		pv.addPointValue(2);

		n1.init(pv);
		n2.init(pv);
		n3.init(pv);
		cp1.init(pv);
		cp2.init(pv);
		
		linearElement.setShape(new L2());
		quadraticElement.setShape(new L3type2());

		ElementNode en1 = new ElementNode(n1);
		ElementNode en2 = new ElementNode(n2);
		ElementNode en3 = new ElementNode(n3);

		ArrayList<ElementNode> linearElementNodes = new ArrayList<ElementNode>();		
		linearElementNodes.add(en1);
		linearElementNodes.add(en3);		
		
		ArrayList<ElementNode> quadraticElementNodes = new ArrayList<ElementNode>();
		quadraticElementNodes.add(en1);
		quadraticElementNodes.add(en3);
		quadraticElementNodes.add(en2);
		
		linearElement.setIncidence(linearElementNodes);		
		quadraticElement.setIncidence(quadraticElementNodes);		

		Material m = new LinearElasticIsotropic();		
		double dE = 26710.3;
		double dNu = 0.245;
		double dG = dE / (2.0 * (1.0 + dNu));
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		m.setMaterialValues(Material.SHEAR_MODULUS, dG);
		MaterialPoint mp = new MaterialPoint();
		mp.setMaterial(m);
		Degeneration dgn = new Solid();
		dgn.add(mp);
		
		linearElement.addDegeneration(dgn);
		quadraticElement.addDegeneration(dgn);

		AnalysisModel am = new Line_2D();
		
		linearElement.setAnalysisModel(am);
		quadraticElement.setAnalysisModel(am);		
	
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

	}

	/** Linear Element(n1,n3) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCLinear1() throws Exception {

		coefficients = problemDriver.getCoefficients(linearElement, cp1);

		assertEquals("error", 0.0205428    , coefficients.getElement(0, 0), 1e-6);
		assertEquals("error", -0.00762699  , coefficients.getElement(0, 1), 1e-7);
		assertEquals("error", 0.0205526    , coefficients.getElement(0, 2), 1e-6);
		assertEquals("error", -0.00939661  , coefficients.getElement(0, 3), 1e-7);

		assertEquals("error", -0.015756    , coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.0157318    , coefficients.getElement(1, 1), 1e-6);
		assertEquals("error", -0.0168764   , coefficients.getElement(1, 2), 1e-6);
		assertEquals("error", 0.0194162    , coefficients.getElement(1, 3), 1e-6);
		
		assertEquals("error", -9.06238e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", -7.64236e-006, coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -9.0317e-005 , coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", -7.79941e-006, coefficients.getElement(2, 3), 1e-10);

		assertEquals("error", -7.64236e-006, coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -9.38942e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", -7.79941e-006, coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -9.11111e-005, coefficients.getElement(3, 3), 1e-9);		

	}

	/** Linear Element(n1,n3) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCLinear2() throws Exception {

		coefficients = problemDriver.getCoefficients(linearElement, cp2);

		assertEquals("error", 0.010504     , coefficients.getElement(0, 0), 1e-6);
		assertEquals("error", 0.0377002    , coefficients.getElement(0, 1), 1e-6);
		assertEquals("error", 0.038451     , coefficients.getElement(0, 2), 1e-5);
		assertEquals("error", 0.070759     , coefficients.getElement(0, 3), 1e-6);

		assertEquals("error", -0.033902    , coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.00267542   , coefficients.getElement(1, 1), 1e-7);
		assertEquals("error", -0.0609388   , coefficients.getElement(1, 2), 1e-6);
		assertEquals("error", 0.00886045   , coefficients.getElement(1, 3), 1e-6);
		
		assertEquals("error", -3.71207e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", 3.77324e-006 , coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -1.88806e-005, coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", 3.13071e-006 , coefficients.getElement(2, 3), 1e-10);

		assertEquals("error", 3.77324e-006 , coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -5.08984e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", 3.13071e-006 , coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -3.32267e-005, coefficients.getElement(3, 3), 1e-9);			

	}

	/** Linear Element(n1,n3) Regular Integral (n2).
	 * @throws Exception   */
	public void testGetCLinear3() throws Exception {

		coefficients = problemDriver.getCoefficients(linearElement, n2);

		assertEquals("error", 0.128376     , coefficients.getElement(0, 0), 1e-5);
		assertEquals("error", -0.0251956   , coefficients.getElement(0, 1), 1e-4);
		assertEquals("error", 0.109926     , coefficients.getElement(0, 2), 1e-4);
		assertEquals("error", -0.0311177   , coefficients.getElement(0, 3), 1e-4);

		assertEquals("error", -0.0801162   , coefficients.getElement(1, 0), 1e-4);
		assertEquals("error", 0.121        , coefficients.getElement(1, 1), 1e-4);
		assertEquals("error", -0.0237854   , coefficients.getElement(1, 2), 1e-4);
		assertEquals("error", 0.238608     , coefficients.getElement(1, 3), 1e-4);
		
		assertEquals("error", -2.61758e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", -4.77839e-006, coefficients.getElement(2, 1), 1e-9);
		assertEquals("error", -2.57732e-005, coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", -1.58781e-006, coefficients.getElement(2, 3), 1e-9);

		assertEquals("error", -4.77839e-006, coefficients.getElement(3, 0), 1e-9);
		assertEquals("error", -3.15557e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", -1.58781e-006, coefficients.getElement(3, 2), 1e-9);
		assertEquals("error", -1.86306e-005, coefficients.getElement(3, 3), 1e-9);

	}
	
	/** Linear Element(n1,n3) Singular Integral (n1).
	 * @throws Exception   */
	public void testGetCLinear4() throws Exception {

		coefficients = problemDriver.getCoefficients(linearElement, n1);

		assertEquals("error", 2.99969e-006 , coefficients.getElement(2, 0), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -2.87648e-005, coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(2, 3), 1e-10);

		assertEquals("error", 4.47807e-006 , coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -9.92561e-006, coefficients.getElement(3, 1), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -4.16901e-005, coefficients.getElement(3, 3), 1e-9);		

	}
	
	/** Linear Element(n1,n3) Singular Integral (n3).
	 * @throws Exception   */
	public void testGetCLinear5() throws Exception {

		coefficients = problemDriver.getCoefficients(linearElement, n3);
	
		assertEquals("error", -2.87648e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", 2.99969e-006 , coefficients.getElement(2, 2), 1e-10);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(2, 3), 1e-10);

		assertEquals("error", 4.47807e-006 , coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -4.16901e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", 4.47807e-006 , coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -9.92561e-006, coefficients.getElement(3, 3), 1e-10);
		
	}
	
	/** Quadratic Element(n1,n3,n2) Regular Integral (cp1).
	 * @throws Exception   */
	public void testGetCQuadratic1() throws Exception {

		coefficients = problemDriver.getCoefficients(quadraticElement, cp1);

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
		
		assertEquals("error", -5.78363e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", -4.78393e-006, coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -3.08719e-005, coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", -2.76339e-006, coefficients.getElement(2, 3), 1e-10);
		assertEquals("error", -0.000137054 , coefficients.getElement(2, 4), 1e-8);
		assertEquals("error", -1.20256e-005, coefficients.getElement(2, 5), 1e-9);

		assertEquals("error", -4.78393e-006, coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -6.1399e-005 , coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", -2.76339e-006, coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -2.99866e-005, coefficients.getElement(3, 3), 1e-9);
		assertEquals("error", -1.20256e-005, coefficients.getElement(3, 4), 1e-9);
		assertEquals("error", -0.000141227 , coefficients.getElement(3, 5), 1e-8);

	}
	
	/** Quadratic Element(n1,n3,n2) Regular Integral (cp2).
	 * @throws Exception   */
	public void testGetCQuadratic2() throws Exception {

		coefficients = problemDriver.getCoefficients(quadraticElement, cp2);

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
		
		assertEquals("error", -3.14929e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", 3.53549e-006 , coefficients.getElement(2, 1), 1e-9);
		assertEquals("error", 2.5689e-006  , coefficients.getElement(2, 2), 1e-8);
		assertEquals("error", 2.24231e-006 , coefficients.getElement(2, 3), 1e-8);
		assertEquals("error", -5.24183e-005, coefficients.getElement(2, 4), 1e-9);
		assertEquals("error", 1.13791e-005 , coefficients.getElement(2, 5), 1e-8);

		assertEquals("error", 3.53549e-006 , coefficients.getElement(3, 0), 1e-9);
		assertEquals("error", -3.89962e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", 2.24231e-006 , coefficients.getElement(3, 2), 1e-8);
		assertEquals("error", 1.65508e-006 , coefficients.getElement(3, 3), 1e-9);
		assertEquals("error", 1.13791e-005 , coefficients.getElement(3, 4), 1e-8);
		assertEquals("error", -5.566e-005  , coefficients.getElement(3, 5), 1e-8);

	}
	
	/** Quadratic Element(n1,n3,n2) Singular Integral (n1).
	 * @throws Exception   */
	public void testGetCQuadratic3() throws Exception {

		coefficients = problemDriver.getCoefficients(quadraticElement, n1);
		
		assertEquals("error", 1.24932e-005 , coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", -3.6432e-006 , coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -1.84005e-005, coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", 1.6018e-006  , coefficients.getElement(2, 3), 1e-10);
		assertEquals("error", -4.21498e-005, coefficients.getElement(2, 4), 1e-9);
		assertEquals("error", -3.91283e-006, coefficients.getElement(2, 5), 1e-10);

		assertEquals("error", -3.6432e-006 , coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", 4.88902e-006 , coefficients.getElement(3, 1), 1e-10);
		assertEquals("error", 1.6018e-006  , coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -2.37289e-005, coefficients.getElement(3, 3), 1e-9);
		assertEquals("error", -3.91283e-006, coefficients.getElement(3, 4), 1e-10);
		assertEquals("error", -6.42665e-005, coefficients.getElement(3, 5), 1e-9);

	}
	
	/** Quadratic Element(n1,n3,n2) Singular Integral (n3).
	 * @throws Exception   */
	public void testGetCQuadratic4() throws Exception {

		coefficients = problemDriver.getCoefficients(quadraticElement, n3);		

		assertEquals("error", -2.84798e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", 4.36558e-006 , coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", 1.06877e-005 , coefficients.getElement(2, 2), 1e-9);
		assertEquals("error", -4.56537e-007, coefficients.getElement(2, 3), 1e-11);
		assertEquals("error", -4.57364e-005, coefficients.getElement(2, 4), 1e-9);
		assertEquals("error", 8.80104e-006 , coefficients.getElement(2, 5), 1e-10);

		assertEquals("error", 4.36558e-006 , coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -3.55693e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", -4.56537e-007, coefficients.getElement(3, 2), 1e-11);
		assertEquals("error", 1.83855e-005 , coefficients.getElement(3, 3), 1e-9);
		assertEquals("error", 8.80104e-006 , coefficients.getElement(3, 4), 1e-10);
		assertEquals("error", -3.77856e-005, coefficients.getElement(3, 5), 1e-9);

	}
	
	/** Quadratic Element(n1,n3,n2) Singular Integral (n2).
	 * @throws Exception   */
	public void testGetCQuadratic5() throws Exception {

		coefficients = problemDriver.getCoefficients(quadraticElement, n2);		

		assertEquals("error", -1.38177e-005, coefficients.getElement(2, 0), 1e-9);
		assertEquals("error", -1.43613e-006, coefficients.getElement(2, 1), 1e-10);
		assertEquals("error", -6.90354e-006, coefficients.getElement(2, 2), 1e-10);
		assertEquals("error", 3.41541e-006 , coefficients.getElement(2, 3), 1e-10);
		assertEquals("error", 2.03371e-005 , coefficients.getElement(2, 4), 1e-9);
		assertEquals("error", 5.33721e-006 , coefficients.getElement(2, 5), 1e-10);

		assertEquals("error", -1.43613e-006, coefficients.getElement(3, 0), 1e-10);
		assertEquals("error", -2.48045e-005, coefficients.getElement(3, 1), 1e-9);
		assertEquals("error", 3.41541e-006 , coefficients.getElement(3, 2), 1e-10);
		assertEquals("error", -3.64577e-006, coefficients.getElement(3, 3), 1e-10);
		assertEquals("error", 5.33721e-006 , coefficients.getElement(3, 4), 1e-10);
		assertEquals("error", 3.19745e-006 , coefficients.getElement(3, 5), 1e-9);

		assertEquals("error", -0.0316357   , coefficients.getElement(0, 0), 1e-6);
		assertEquals("error", 0.0706259    , coefficients.getElement(0, 1), 1e-6);
		assertEquals("error", -0.0383552   , coefficients.getElement(0, 2), 1e-6);
		assertEquals("error", -0.0896796   , coefficients.getElement(0, 3), 1e-6);
		assertEquals("error", -0.191762    , coefficients.getElement(0, 4), 1e-5);
		assertEquals("error", -0.0371928   , coefficients.getElement(0, 5), 1e-6);

		assertEquals("error", -0.0548331   , coefficients.getElement(1, 0), 1e-6);
		assertEquals("error", 0.000135398  , coefficients.getElement(1, 1), 1e-8);
		assertEquals("error", 0.0251537    , coefficients.getElement(1, 2), 1e-6);
		assertEquals("error", -0.0553411   , coefficients.getElement(1, 3), 1e-6);
		assertEquals("error", -0.0741463   , coefficients.getElement(1, 4), 1e-6);
		assertEquals("error", -0.0851351   , coefficients.getElement(1, 5), 1e-6);

	}
}
