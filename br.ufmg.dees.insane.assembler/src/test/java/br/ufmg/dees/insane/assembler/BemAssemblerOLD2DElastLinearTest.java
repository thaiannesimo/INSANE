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

package br.ufmg.dees.insane.assembler;

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/** A test of the class BemAssembler. Check the matrices A and B (Ax = B).
 * @author Filipe Emanuel, Roque Pitangueira
 * @since July/2011
 */

public class BemAssemblerOLD2DElastLinearTest extends TestCase {

	private BemModel linearModel = new BemModel();

	private BemAssemblerOLD assembler = new BemAssemblerOLD();
	
	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		Node n1 = new Node(new IPoint3d(0.0, 0.0));
		n1.setLabel("N1");
		Node n2 = new Node(new IPoint3d(5.0, 0.0));
		n2.setLabel("N2");
		Node n3 = new Node(new IPoint3d(10.0, 0.0));
		n3.setLabel("N3");
		Node n4 = new Node(new IPoint3d(20.0, 0.0));	
		n4.setLabel("N4");
		Node n5 = new Node(new IPoint3d(20.0, 10.0));	
		n5.setLabel("N5");
		Node n6 = new Node(new IPoint3d(10.0, 10.0));	
		n6.setLabel("N6");
		Node n7 = new Node(new IPoint3d(5.0, 10.0));
		n7.setLabel("N7");
		Node n8 = new Node(new IPoint3d(0.0, 10.0));
		n8.setLabel("N8");
		Node n9 = new Node(new IPoint3d(0.0, 5.0));
		n9.setLabel("N9");

		// ------------------------------------
 
		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true); // x direction
		bpvtrue.addPointValue(true); // y direction
		
		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n8.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n9.setNodeValues(Node.RESTRAINTS, bpvtrue);
		
		BooleanPointValues bpvfalse = new BooleanPointValues();
		bpvfalse.addPointValue(false);
		bpvfalse.addPointValue(false);
		
		n2.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n7.setNodeValues(Node.RESTRAINTS, bpvfalse);

		// ------------------------------------	
		
		AnalysisModel analysisModel = new Line_2D();		

		Shape shape = new L2();

		Material m = new LinearElasticIsotropic();		
		double dE = 7000;
		double dNu = 0.2;
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n4);
		el4.addNode(n5);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n5);
		el5.addNode(n6);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n6);
		el6.addNode(n7);

		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.setAnalysisModel(analysisModel);
		el7.addDegeneration(dgn);
		el7.addNode(n7);
		el7.addNode(n8);

		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.setAnalysisModel(analysisModel);
		el8.addDegeneration(dgn);
		el8.addNode(n8);
		el8.addNode(n9);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shape);
		el9.setAnalysisModel(analysisModel);
		el9.addDegeneration(dgn);
		el9.addNode(n9);
		el9.addNode(n1);

		// ------------------------------------
		
		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());
		
		// ------------------------------------

		linearModel.add(n1);
		linearModel.add(n2);
		linearModel.add(n3);
		linearModel.add(n4);
		linearModel.add(n5);
		linearModel.add(n6);
		linearModel.add(n7);
		linearModel.add(n8);
		linearModel.add(n9);		

		linearModel.add(el1);
		linearModel.add(el2);
		linearModel.add(el3);
		linearModel.add(el4);
		linearModel.add(el5);
		linearModel.add(el6);
		linearModel.add(el7);
		linearModel.add(el8);
		linearModel.add(el9);
		
		linearModel.setGlobalAnalysisModel(analysisModel);
		linearModel.setProblemDriver(problemDriver);

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");
		
		// ------------------------------------		

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(20.0);
		dpv.addPointValue(0.0);

		ElementLoad elmLoad4 = new ElementLineLoad();

		PointLoad ptLoad41 = new PointLoad();
		ptLoad41.setLoad(dpv);
		elmLoad4.add(ptLoad41);

		PointLoad ptLoad42 = new PointLoad();
		ptLoad42.setLoad(dpv);
		elmLoad4.add(ptLoad42);		

		elmLoad4.initShape();
		load.addLineLoad(el4, elmLoad4);

		// ------------------------------------

		linearModel.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		linearModel.add(loadComb);

		// ------------------------------------
		
		HashMap<String, Object> hashtrue = new HashMap<String, Object>();
		hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);
		
		linearModel.getElement("E1").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E2").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E3").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E4").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E5").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E6").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E7").getIncidence().get(0).setElementNodeValues(hashtrue);
		linearModel.getElement("E1").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E2").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E3").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E4").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E5").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E6").getIncidence().get(1).setElementNodeValues(hashtrue);
		linearModel.getElement("E7").getIncidence().get(1).setElementNodeValues(hashtrue);
		
		HashMap<String, Object> hashfalse = new HashMap<String, Object>();
		hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);
		
		linearModel.getElement("E8").getIncidence().get(0).setElementNodeValues(hashfalse);
		linearModel.getElement("E9").getIncidence().get(0).setElementNodeValues(hashfalse);
		linearModel.getElement("E8").getIncidence().get(1).setElementNodeValues(hashfalse);
		linearModel.getElement("E9").getIncidence().get(1).setElementNodeValues(hashfalse);
		
		// ------------------------------------

		assembler.setModel(linearModel);
		
		assembler.init();
		
		assembler.setLoading(loadCas, 0.0);
		
		assembler.assembleMatrices();	
		
	}

	/** Assembler Test - Linear Elements Matrix R.
	 * @throws Exception   */
	public void testAssembleLinearR() throws Exception {

		IVector v = assembler.getR();

		assertEquals("error", -0.0196061, v.getElement(0), 1e-6);
		assertEquals("error", 0.000761037, v.getElement(1), 1e-7);
		assertEquals("error", -0.0178047, v.getElement(2), 1e-6);
		assertEquals("error", 0.000940638, v.getElement(3), 1e-7);
		assertEquals("error", -0.0155879, v.getElement(4), 1e-6);
		assertEquals("error", 0.00118199, v.getElement(5), 1e-7);
		
		assertEquals("error", -0.00977332, v.getElement(6), 1e-7);
		assertEquals("error", 0.0, v.getElement(7), 1e-15);
		assertEquals("error", -0.00977332, v.getElement(8), 1e-7);
		assertEquals("error",  0.0, v.getElement(9), 1e-15);
		assertEquals("error", -0.0155879, v.getElement(10), 1e-6);
		assertEquals("error", -0.00118199, v.getElement(11), 1e-7);
		
		assertEquals("error", -0.0178047, v.getElement(12), 1e-6);
		assertEquals("error", -0.000940638, v.getElement(13), 1e-7);
		assertEquals("error", -0.0196061 , v.getElement(14), 1e-6);
		assertEquals("error", -0.000761037, v.getElement(15), 1e-7);
		assertEquals("error", -0.0192118, v.getElement(16), 1e-6);
		assertEquals("error", 0.0, v.getElement(17), 1e-15);
		
	}
	
	/** Assembler Test - Linear Elements Matrix Cuu.
	 * @throws Exception   */
	public void testAssembleLinearCuu() throws Exception {

		IMatrix m = assembler.getCuu();

		assertEquals("error", 0.000488766, m.getElement(6, 16), 1e-8);
		assertEquals("error", 1.95351e-005, m.getElement(6, 17), 1e-9);
		assertEquals("error", 1.95351e-005, m.getElement(7, 16), 1e-9);
		assertEquals("error", 0.000562807, m.getElement(7, 17), 1e-8);
		
		assertEquals("error", 0.00012017, m.getElement(12, 14), 1e-8);
		assertEquals("error", -1.12529e-005, m.getElement(12, 15), 1e-9);
		assertEquals("error", 0.000322296, m.getElement(12, 16), 1e-8);
		assertEquals("error", -3.85936e-005, m.getElement(12, 17), 1e-9);
		assertEquals("error", 0.000201331, m.getElement(12, 0), 1e-8);
		assertEquals("error", -1.87657e-005, m.getElement(12, 1), 1e-9);
		
		//--------
		
		assertEquals("error", 0.5, m.getElement(2, 2), 1e-4);
		assertEquals("error", 0.0, m.getElement(2, 3), 1e-9);
		assertEquals("error", 0.0, m.getElement(3, 2), 1e-9);
		assertEquals("error", 0.5, m.getElement(3, 3), 1e-4);
		
		assertEquals("error", 0.5, m.getElement(4, 4), 1e-4);
		assertEquals("error", -0.0413692, m.getElement(4, 5), 1e-5);
		assertEquals("error", 0.0413692, m.getElement(5, 4), 1e-5);
		assertEquals("error", 0.5, m.getElement(5, 5), 1e-4);
		
		assertEquals("error", 0.25, m.getElement(6, 6), 1e-4);
		assertEquals("error", -0.0994718, m.getElement(6, 7), 1e-5);
		assertEquals("error", -0.0994718, m.getElement(7, 6), 1e-5);
		assertEquals("error", 0.25, m.getElement(7, 7), 1e-4);
		
		assertEquals("error", -0.0542781, m.getElement(14, 4), 1e-5);
		assertEquals("error", 0.0105506, m.getElement(14, 5), 1e-5);
		assertEquals("error", 0.0534687, m.getElement(15, 4), 1e-5);
		assertEquals("error", -0.0519151, m.getElement(15, 5), 1e-5);
		
		//--------
		
		assertEquals("error",  -0.0987174, m.getElement(2, 8), 1e-5);
		assertEquals("error", -0.0325128, m.getElement(2, 9), 1e-5);
		assertEquals("error", -0.0580856, m.getElement(2, 10), 1e-5);
		assertEquals("error", -0.0221879, m.getElement(2, 11), 1e-5);
		assertEquals("error", -0.0321657, m.getElement(2, 12), 1e-5);
		assertEquals("error", 0.0, m.getElement(2, 13), 1e-12);
		
		assertEquals("error", 0.25, m.getElement(8, 8), 1e-4);
		assertEquals("error", 0.0994718, m.getElement(8, 9), 1e-5);
		assertEquals("error", 0.0994718, m.getElement(9, 8), 1e-5);
		assertEquals("error", 0.25, m.getElement(9, 9), 1e-4);

	}
	
	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), assembler.getR());
		IVector v = sel.getXVector();

		assertEquals("error", -22.4093, v.getElement(14), 1e-2);
		assertEquals("error", 5.58836, v.getElement(15), 1e-3);
		assertEquals("error", -17.5203, v.getElement(16), 1e-2);
		assertEquals("error", -1.3209e-013, v.getElement(17), 1e-3);
		assertEquals("error", -22.4093, v.getElement(0), 1e-2);
		assertEquals("error", -5.58836, v.getElement(1), 1e-3);
		
		assertEquals("error", 0.0137349, v.getElement(2), 1e-5);
		assertEquals("error", 0.00336256, v.getElement(3), 1e-6);
		assertEquals("error",  0.026977, v.getElement(4), 1e-5);
		assertEquals("error",  0.00352655, v.getElement(5), 1e-6);
		assertEquals("error", 0.0543217, v.getElement(6), 1e-5);
		assertEquals("error", 0.00342109, v.getElement(7), 1e-6);
		
		assertEquals("error", 0.0543217, v.getElement(8), 1e-5);
		assertEquals("error", -0.00342109, v.getElement(9), 1e-6);
		assertEquals("error", 0.026977 , v.getElement(10), 1e-5);
		assertEquals("error", -0.00352655, v.getElement(11), 1e-6);
		assertEquals("error", 0.0137349, v.getElement(12), 1e-5);
		assertEquals("error", -0.00336256, v.getElement(13), 1e-6);
		
	}


}
