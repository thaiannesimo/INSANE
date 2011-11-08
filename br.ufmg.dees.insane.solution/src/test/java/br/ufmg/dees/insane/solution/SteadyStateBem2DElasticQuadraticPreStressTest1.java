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

package br.ufmg.dees.insane.solution;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemCell2D8Nodes;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/** A test of the solution class SteadyState with: BemAssembler + SelfRegBemProblemDriver + Kelvin2D.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since October 2011
 */

public class SteadyStateBem2DElasticQuadraticPreStressTest1 extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	private Solution solution = new SteadyState();
	
	private Material m = new LinearElasticIsotropic();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(10.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(15.0, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(20.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(18.477590650, 7.653668647)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(14.142135624, 14.142135624)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(7.653668647, 18.47759065));	n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(0.0, 20.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(0.0, 15.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(0.0, 10.0)); n9.setLabel("N9");
		BemNode n10 = new BemNode(new IPoint3d(3.826834324, 9.238795325)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(7.071067812, 7.071067812)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(9.238795325, 3.826834324)); n12.setLabel("N12");

		// INTERNAL NODES
		BemNode n13 = new BemNode(new IPoint3d(3.36465, 12.557)); n13.setLabel("N13");		
		BemNode n14 = new BemNode(new IPoint3d(6.5, 11.2583)); n14.setLabel("N14");		
		BemNode n15 = new BemNode(new IPoint3d(9.19239, 9.19239)); n15.setLabel("N15");
		BemNode n16 = new BemNode(new IPoint3d(11.2583, 6.5)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(12.557, 3.36465)); n17.setLabel("N17");

		BemNode n18 = new BemNode(new IPoint3d(14.4889, 3.88229)); n18.setLabel("N18");
		BemNode n19 = new BemNode(new IPoint3d(10.6066, 10.6066)); n19.setLabel("N19");		
		BemNode n20 = new BemNode(new IPoint3d(3.88229, 14.4889)); n20.setLabel("N20");

		BemNode n21 = new BemNode(new IPoint3d(16.4207, 4.39992)); n21.setLabel("N21");
		BemNode n22 = new BemNode(new IPoint3d(14.7224, 8.5)); n22.setLabel("N22");
		BemNode n23 = new BemNode(new IPoint3d(12.0208, 12.0208)); n23.setLabel("N23");
		BemNode n24 = new BemNode(new IPoint3d(8.5, 14.7224)); n24.setLabel("N24");		
		BemNode n25 = new BemNode(new IPoint3d(4.39992, 16.4207)); n25.setLabel("N25");

		n13.setInternal(true);
		n14.setInternal(true);
		n15.setInternal(true);
		n16.setInternal(true);
		n17.setInternal(true);

		n18.setInternal(true);
		n19.setInternal(true);
		n20.setInternal(true);

		n21.setInternal(true);
		n22.setInternal(true);
		n23.setInternal(true);
		n24.setInternal(true);
		n25.setInternal(true);

		// ------------------------------------

		BooleanPointValues bpvfalsetrue = new BooleanPointValues();
		bpvfalsetrue.addPointValue(false); // x direction
		bpvfalsetrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);

		BooleanPointValues bpvfalsefalse = new BooleanPointValues();
		bpvfalsefalse.addPointValue(false);
		bpvfalsefalse.addPointValue(false);

		n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		BooleanPointValues bpvtruefalse = new BooleanPointValues();
		bpvtruefalse.addPointValue(true); // x direction
		bpvtruefalse.addPointValue(false); // y direction

		n7.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n8.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n9.setNodeValues(Node.RESTRAINTS, bpvtruefalse);

		BooleanPointValues bpvtruetrue = new BooleanPointValues();
		bpvtruetrue.addPointValue(true); // x direction
		bpvtruetrue.addPointValue(true); // y direction

		// ------------------------------------	

		AnalysisModel analysisModel = new BemPlaneStrain();
		Shape shapeL3 = new L3type2();
		Shape shapeQ8 = new Q8type2();

		double dE = 200000;
		double dNu = 0.3;
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);
		quadraticModel.add(m);
		quadraticModel.add(new LinearElasticConstModel());

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shapeL3);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shapeL3);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shapeL3);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shapeL3);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shapeL3);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shapeL3);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n11);
		el6.addNode(n1);
		el6.addNode(n12);

		// DOMAIN CELLS		
		Element cell1 = new BemCell2D8Nodes();
		cell1.setLabel("C1");
		cell1.setShape(shapeQ8);
		cell1.setAnalysisModel(analysisModel);
		cell1.addDegeneration(dgn);
		cell1.addNode(n13);
		cell1.addNode(n15);
		cell1.addNode(n23);
		cell1.addNode(n25);
		cell1.addNode(n14);
		cell1.addNode(n19);
		cell1.addNode(n24);
		cell1.addNode(n20);

		Element cell2 = new BemCell2D8Nodes();
		cell2.setLabel("C2");
		cell2.setShape(shapeQ8);
		cell2.setAnalysisModel(analysisModel);
		cell2.addDegeneration(dgn);
		cell2.addNode(n15);
		cell2.addNode(n17);
		cell2.addNode(n21);
		cell2.addNode(n23);
		cell2.addNode(n16);
		cell2.addNode(n18);
		cell2.addNode(n22);
		cell2.addNode(n19);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		// ------------------------------------

		quadraticModel.add(n1);
		quadraticModel.add(n2);
		quadraticModel.add(n3);
		quadraticModel.add(n4);
		quadraticModel.add(n5);
		quadraticModel.add(n6);
		quadraticModel.add(n7);
		quadraticModel.add(n8);
		quadraticModel.add(n9);
		quadraticModel.add(n10);
		quadraticModel.add(n11);
		quadraticModel.add(n12);	

		quadraticModel.add(el1);
		quadraticModel.add(el2);
		quadraticModel.add(el3);
		quadraticModel.add(el4);
		quadraticModel.add(el5);
		quadraticModel.add(el6);

		quadraticModel.add(n13);
		quadraticModel.add(n14);
		quadraticModel.add(n15);
		quadraticModel.add(n16);
		quadraticModel.add(n17);
		quadraticModel.add(n18);
		quadraticModel.add(n19);
		quadraticModel.add(n20);
		quadraticModel.add(n21);
		quadraticModel.add(n22);
		quadraticModel.add(n23);
		quadraticModel.add(n24);
		quadraticModel.add(n25);

		quadraticModel.add(cell1);
		quadraticModel.add(cell2);

		quadraticModel.setGlobalAnalysisModel(analysisModel);
		quadraticModel.setProblemDriver(problemDriver);

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvn9 = new DoublePointValues();
		dpvn9.addPointValue(0.0);
		dpvn9.addPointValue(1000.0);

		DoublePointValues dpvn10 = new DoublePointValues();
		dpvn10.addPointValue(382.683432);
		dpvn10.addPointValue(923.879533);

		DoublePointValues dpvn11 = new DoublePointValues();
		dpvn11.addPointValue(707.106781);
		dpvn11.addPointValue(707.106781);

		DoublePointValues dpvn12 = new DoublePointValues();
		dpvn12.addPointValue(923.879533);
		dpvn12.addPointValue(382.683432);

		DoublePointValues dpvn1 = new DoublePointValues();
		dpvn1.addPointValue(1000.0);
		dpvn1.addPointValue(0.0);

		// ------------------------------------	

		ElementLoad elmLoad5 = new ElementLineLoad();

		PointLoad ptLoade5n9 = new PointLoad();
		ptLoade5n9.setLoad(dpvn9);
		elmLoad5.add(ptLoade5n9);

		PointLoad ptLoad5n11 = new PointLoad();
		ptLoad5n11.setLoad(dpvn11);
		elmLoad5.add(ptLoad5n11);

		PointLoad ptLoad5n10 = new PointLoad();		
		ptLoad5n10.setLoad(dpvn10);
		elmLoad5.add(ptLoad5n10);	

		elmLoad5.initShape();
		load.addLineLoad(el5, elmLoad5);

		// ------------------------------------	

		ElementLoad elmLoad6 = new ElementLineLoad();

		PointLoad ptLoade6n11 = new PointLoad();
		ptLoade6n11.setLoad(dpvn11);
		elmLoad6.add(ptLoade6n11);

		PointLoad ptLoad6n1 = new PointLoad();
		ptLoad6n1.setLoad(dpvn1);
		elmLoad6.add(ptLoad6n1);

		PointLoad ptLoad6n12 = new PointLoad();
		ptLoad6n12.setLoad(dpvn12);
		elmLoad6.add(ptLoad6n12);	

		elmLoad6.initShape();
		load.addLineLoad(el6, elmLoad6);

		// ------------------------------------

		quadraticModel.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		quadraticModel.add(loadComb);

		// ------------------------------------

		// hashtruefalse: traction prescribed only in the x direction.
		// hashtruetrue: traction prescribed in both directions.
		// hashfalsetrue: traction prescribed only in the y direction.

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0) {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>();
					hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);					
				}

				if (i == 1 || i == 2 || i == 4 || i == 5) {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>();
					hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}

				if (i == 3) {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>();
					hashfalsetrue.put(ElementNode.LIBERATIONS, bpvfalsetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
				}						
			}
		}

		// ------------------------------------

		assembler.setModel(quadraticModel);

		solution.setAssembler(assembler);

		solution.setLoadCombination(loadComb);	

	}

	/** Assembler Test - Quadratic Elements - Solution.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleQuadraticSol() throws Exception {

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();	

		assertEquals("error", 1, v.getElement(1) / -1587.17, 1e-3);		
		assertEquals("error", 1, v.getElement(3) / -937.236, 1e-3);
		assertEquals("error", 1, v.getElement(5) / -659.669, 1e-3);

		assertEquals("error", 1, v.getElement(12) / -659.669, 1e-3);		
		assertEquals("error", 1, v.getElement(14) / -937.236, 1e-3);
		assertEquals("error", 1, v.getElement(16) / -1587.17, 1e-3);

		assertEquals("error", 1, v.getElement(0) / 0.0951755, 1e-4);
		assertEquals("error", 1, v.getElement(2) / 0.0706651, 1e-4);
		assertEquals("error", 1, v.getElement(4) / 0.0605898, 1e-4);
		assertEquals("error", 1, v.getElement(6) / 0.0559365, 1e-4);
		assertEquals("error", 1, v.getElement(7) / 0.0232322, 1e-4);
		assertEquals("error", 1, v.getElement(8) / 0.0427812, 1e-4);

		assertEquals("error", 1, v.getElement(9) / 0.0427812, 1e-4);
		assertEquals("error", 1, v.getElement(10) / 0.0232322, 1e-4);
		assertEquals("error", 1, v.getElement(11) / 0.0559365, 1e-4);
		assertEquals("error", 1, v.getElement(13) / 0.0605898, 1e-4);
		assertEquals("error", 1, v.getElement(15) / 0.0706651, 1e-4);
		assertEquals("error", 1, v.getElement(17) / 0.0951755, 1e-4);

		assertEquals("error", 1, v.getElement(18) / 0.0362758, 1e-4);
		assertEquals("error", 1, v.getElement(19) / 0.0880172, 1e-4);
		assertEquals("error", 1, v.getElement(20) / 0.0672186, 1e-4);
		assertEquals("error", 1, v.getElement(21) / 0.0672186, 1e-4);
		assertEquals("error", 1, v.getElement(22) / 0.0880172, 1e-4);
		assertEquals("error", 1, v.getElement(23) / 0.0362758, 1e-4);
		
		v = assembler.getNu();

		assertEquals("error", 1, v.getElement(0) / 0.0200535, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 0.0752496, 5e-3);
		assertEquals("error", 1, v.getElement(2) / 0.0389262, 5e-3);
		assertEquals("error", 1, v.getElement(3) / 0.0673623, 5e-3);
		assertEquals("error", 1, v.getElement(4) / 0.054916, 5e-3);
		assertEquals("error", 1, v.getElement(5) / 0.054916, 5e-3);
		assertEquals("error", 1, v.getElement(6) / 0.0673623, 5e-3);
		assertEquals("error", 1, v.getElement(7) / 0.0389262, 5e-3);
		assertEquals("error", 1, v.getElement(8) / 0.0752496, 5e-3);
		assertEquals("error", 1, v.getElement(9) / 0.0200535, 5e-3);

		assertEquals("error", 1, v.getElement(10) / 0.0682283, 5e-3);
		assertEquals("error", 1, v.getElement(11) / 0.0183557, 5e-3);
		assertEquals("error", 1, v.getElement(12) / 0.0498835, 5e-3);
		assertEquals("error", 1, v.getElement(13) / 0.0498835, 5e-3);
		assertEquals("error", 1, v.getElement(14) / 0.0183557, 5e-3);
		assertEquals("error", 1, v.getElement(15) / 0.0682283, 5e-3);

		assertEquals("error", 1, v.getElement(16) / 0.0633681, 5e-3);
		assertEquals("error", 1, v.getElement(17) / 0.0170642, 5e-3);
		assertEquals("error", 1, v.getElement(18) / 0.0567873, 5e-3);
		assertEquals("error", 1, v.getElement(19) / 0.032803, 5e-3);
		assertEquals("error", 1, v.getElement(20) / 0.0463154, 5e-3);
		assertEquals("error", 1, v.getElement(21) / 0.0463154, 5e-3);
		assertEquals("error", 1, v.getElement(22) / 0.032803, 5e-3);
		assertEquals("error", 1, v.getElement(23) / 0.0567873, 5e-3);
		assertEquals("error", 1, v.getElement(24) / 0.0170642, 5e-3);
		assertEquals("error", 1, v.getElement(25) / 0.0633681, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / -358.453, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 937.236, 1e-3);
		assertEquals("error", 0.0, v.getElement(2), 1e-8);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N5")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 331.25, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 331.25, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -331.119, 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N9")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 1618.33, 1e-3);
		assertEquals("error", 1, v.getElement(1) / -857.097, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -11.6044, 1e-3);	
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N15")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 334.556, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 334.556, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -786.732, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N19")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 333.37, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 333.37, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -589.244, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N23")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 332.406, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 332.406, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -459.212, 5e-3);
		
		testCheckStressStrainElasticRelation(quadraticModel);

	}

	/** Assembler Test - Quadratic Elements - Solution with PreStress Case1.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleQuadraticSolPreStress1() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = quadraticModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, -800.0);
		vResidualDualInternalVariables.setElement(1, -800.0);
		vResidualDualInternalVariables.setElement(2, 0.0);

		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N13")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N15")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N17")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N22")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N24")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();	

		assertEquals("error", 1, v.getElement(1) / -1590.02, 1e-3);		
		assertEquals("error", 1, v.getElement(3) / -933.625, 1e-3);
		assertEquals("error", 1, v.getElement(5) / -671.959, 1e-3);

		assertEquals("error", 1, v.getElement(12) / -671.959, 1e-3);		
		assertEquals("error", 1, v.getElement(14) / -933.625, 1e-3);
		assertEquals("error", 1, v.getElement(16) / -1590.02, 1e-3);

		assertEquals("error", 1, v.getElement(0) / 0.0939451, 1e-4);
		assertEquals("error", 1, v.getElement(2) / 0.0692504, 1e-4);
		assertEquals("error", 1, v.getElement(4) / 0.0591424, 1e-4);
		assertEquals("error", 1, v.getElement(6) / 0.0538814, 1e-4);
		assertEquals("error", 1, v.getElement(7) / 0.0228722, 1e-4);
		assertEquals("error", 1, v.getElement(8) / 0.0412399, 1e-4);

		assertEquals("error", 1, v.getElement(9) / 0.0412399, 1e-4);
		assertEquals("error", 1, v.getElement(10) / 0.0228722, 1e-4);
		assertEquals("error", 1, v.getElement(11) / 0.0538814, 1e-4);
		assertEquals("error", 1, v.getElement(13) / 0.0591424, 1e-4);
		assertEquals("error", 1, v.getElement(15) / 0.0692504, 1e-4);
		assertEquals("error", 1, v.getElement(17) / 0.0939451, 1e-4);

		assertEquals("error", 1, v.getElement(18) / 0.0361259, 1e-4);
		assertEquals("error", 1, v.getElement(19) / 0.0870333, 1e-4);
		assertEquals("error", 1, v.getElement(20) / 0.0667113, 1e-4);
		assertEquals("error", 1, v.getElement(21) / 0.0667113, 1e-4);
		assertEquals("error", 1, v.getElement(22) / 0.0870333, 1e-4);
		assertEquals("error", 1, v.getElement(23) / 0.0361259, 1e-4);

		v = assembler.getNu();

		assertEquals("error", 1, v.getElement(0) / 0.0204324, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 0.0743058, 5e-3);
		assertEquals("error", 1, v.getElement(2) / 0.0385917, 5e-3);
		assertEquals("error", 1, v.getElement(3) / 0.0664369, 5e-3);
		assertEquals("error", 1, v.getElement(4) / 0.0547657, 5e-3);
		assertEquals("error", 1, v.getElement(5) / 0.0547657, 5e-3);
		assertEquals("error", 1, v.getElement(6) / 0.0664369, 5e-3);
		assertEquals("error", 1, v.getElement(7) / 0.0385917, 5e-3);
		assertEquals("error", 1, v.getElement(8) / 0.0743058, 5e-3);
		assertEquals("error", 1, v.getElement(9) / 0.0204324, 5e-3);

		assertEquals("error", 1, v.getElement(10) / 0.0666603, 5e-3);
		assertEquals("error", 1, v.getElement(11) / 0.0184146, 5e-3);
		assertEquals("error", 1, v.getElement(12) / 0.0487595, 5e-3);
		assertEquals("error", 1, v.getElement(13) / 0.0487595, 5e-3);
		assertEquals("error", 1, v.getElement(14) / 0.0184146, 5e-3);
		assertEquals("error", 1, v.getElement(15) / 0.0666603, 5e-3);

		assertEquals("error", 1, v.getElement(16) / 0.0615761, 5e-3);
		assertEquals("error", 1, v.getElement(17) / 0.0171359, 5e-3);
		assertEquals("error", 1, v.getElement(18) / 0.0543646, 5e-3);
		assertEquals("error", 1, v.getElement(19) / 0.0316285, 5e-3);
		assertEquals("error", 1, v.getElement(20) / 0.0449018, 5e-3);
		assertEquals("error", 1, v.getElement(21) / 0.0449018, 5e-3);
		assertEquals("error", 1, v.getElement(22) / 0.0316285, 5e-3);
		assertEquals("error", 1, v.getElement(23) / 0.0543646, 5e-3);
		assertEquals("error", 1, v.getElement(24) / 0.0171359, 5e-3);
		assertEquals("error", 1, v.getElement(25) / 0.0615761, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / -364.768, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 933.625, 1e-3);
		assertEquals("error", 0.0, v.getElement(2), 1e-8);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N5")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 306.03, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 306.03, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -305.908, 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N9")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 1618.48, 1e-3);
		assertEquals("error", 1, v.getElement(1) / -862.202, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -11.5864, 1e-3);	
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N15")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 547.901, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 547.901, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -833.431, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N19")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 318.114, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 318.114, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -581.923, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N23")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 315.804, 5e-3);
		assertEquals("error", 1, v.getElement(1) / 315.804, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -523.405, 5e-3);
		
		testCheckStressStrainElasticRelation("N14");
		testCheckStressStrainElasticRelation("N16");
		testCheckStressStrainElasticRelation("N18");
		testCheckStressStrainElasticRelation("N19");
		testCheckStressStrainElasticRelation("N20");
		testCheckStressStrainElasticRelation("N21");
		testCheckStressStrainElasticRelation("N23");
		testCheckStressStrainElasticRelation("N25");

	}

	/** Assembler Test - Quadratic Elements - Solution with PreStress Case2.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleQuadraticSolPreStress2() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = quadraticModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		

		IVector vResidualDualInternalVariables1 = new IVector(iDIV);		
		vResidualDualInternalVariables1.setElement(0, -4000.0);
		vResidualDualInternalVariables1.setElement(1, 0.0);
		vResidualDualInternalVariables1.setElement(2, 0.0);

		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N13")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables1);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N20")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables1);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N24")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);		
		vResidualDualInternalVariables2.setElement(0, 0.0);
		vResidualDualInternalVariables2.setElement(1, 5000.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N15")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables2);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N19")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables2);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N23")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables2);

		IVector vResidualDualInternalVariables3 = new IVector(iDIV);		
		vResidualDualInternalVariables3.setElement(0, 0.0);
		vResidualDualInternalVariables3.setElement(1, 0.0);
		vResidualDualInternalVariables3.setElement(2, -2000.0);		

		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N16")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables3);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N18")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables3);
		((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N21")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables3);

		//-------------------------------		

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", 1, v.getElement(1) / -1851.56, 5e-3);
		assertEquals("error", 1, v.getElement(3) / -797.834, 5e-3);
		assertEquals("error", 1, v.getElement(5) / -889.492, 5e-3);

		assertEquals("error", 1, v.getElement(12) / 146.782 , 5e-3);
		assertEquals("error", 1, v.getElement(14) / -1400.8 , 5e-3);
		assertEquals("error", 1, v.getElement(16) / -535.457, 5e-3);

		assertEquals("error", 1, v.getElement(0) / 0.049177 , 5e-3);
		assertEquals("error", 1, v.getElement(2) / 0.0223964, 5e-3);
		assertEquals("error", 1, v.getElement(4) / 0.0164963, 5e-3);
		assertEquals("error", 1, v.getElement(6) / -0.005724, 5e-3);
		assertEquals("error", 1, v.getElement(7) / 0.0235359, 5e-3);
		assertEquals("error", 1, v.getElement(8) / -0.002397, 5e-3);

		assertEquals("error", 1, v.getElement(9) / 0.0546859, 5e-3);
		assertEquals("error", 1, v.getElement(10) / 0.0149257, 5e-3);
		assertEquals("error", 1, v.getElement(11) / 0.118639 , 5e-3);
		assertEquals("error", 1, v.getElement(13) / 0.121297 , 5e-3);
		assertEquals("error", 1, v.getElement(15) / 0.133197 , 5e-3);
		assertEquals("error", 1, v.getElement(17) / 0.163383 , 5e-3);

		assertEquals("error", 1, v.getElement(18) / 0.0113683, 5e-3);
		assertEquals("error", 1, v.getElement(19) / 0.141953 , 5e-3);
		assertEquals("error", 1, v.getElement(20) / 0.0138187, 5e-3);
		assertEquals("error", 1, v.getElement(21) / 0.0889027, 5e-3);
		assertEquals("error", 1, v.getElement(22) / 0.0367209, 5e-3);
		assertEquals("error", 1, v.getElement(23) / 0.0377288, 5e-3);

		v = assembler.getNu();

		assertEquals("error", 1, v.getElement(0) / 0.027291 , 8e-3);
		assertEquals("error", 1, v.getElement(1) / 0.135562 , 8e-3);
		assertEquals("error", 1, v.getElement(2) / 0.0220941, 8e-3);
		assertEquals("error", 1, v.getElement(3) / 0.107378 , 8e-3);
		assertEquals("error", 1, v.getElement(4) / 0.0132361, 8e-3);
		assertEquals("error", 1, v.getElement(5) / 0.0588193, 8e-3);
		assertEquals("error", 1, v.getElement(6) / 0.013949 , 8e-3);
		assertEquals("error", 1, v.getElement(7) / 0.0380673, 8e-3);
		assertEquals("error", 1, v.getElement(8) / 0.0285653, 8e-3);
		assertEquals("error", 1, v.getElement(9) / 0.0233997, 8e-3);

		assertEquals("error", 1, v.getElement(10) / 0.0249939, 8e-3);
		assertEquals("error", 1, v.getElement(11) / 0.0170392, 8e-3);
		assertEquals("error", 1, v.getElement(12) / -0.001682, 8e-3);
		assertEquals("error", 1, v.getElement(13) / 0.0725437, 8e-3);
		assertEquals("error", 1, v.getElement(14) / 0.0313467, 8e-3);
		assertEquals("error", 1, v.getElement(15) / 0.13006  , 8e-3);

		assertEquals("error", 1, v.getElement(16) / 0.0157409 , 8e-3);
		assertEquals("error", 1, v.getElement(17) / 0.0122842 , 8e-3);
		assertEquals("error", 1, v.getElement(18) / -0.007882 , 8e-3);
		assertEquals("error", 1, v.getElement(19) / 0.0312065 , 8e-3);
		assertEquals("error", 1, v.getElement(20) / -0.0169896, 8e-3);
		assertEquals("error", 1, v.getElement(21) / 0.0856135 , 8e-3);
		assertEquals("error", 1, v.getElement(22) / -0.0079755, 8e-3);
		assertEquals("error", 1, v.getElement(23) / 0.116885  , 8e-3);
		assertEquals("error", 1, v.getElement(24) / 0.0143385 , 8e-3);
		assertEquals("error", 1, v.getElement(25) / 0.127652  , 8e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / -376.327, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 797.834, 1e-3);
		assertEquals("error", 0.0, v.getElement(2), 1e-8);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N5")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 377.521, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 366.964, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -372.095, 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N9")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 477.889, 1e-3);
		assertEquals("error", 1, v.getElement(1) / -1249.64, 1e-3);
		assertEquals("error", 1, v.getElement(2) / -2.95702, 1e-3);	
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N15")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / -621.904, 5e-3);
		assertEquals("error", 1, v.getElement(1) / -806.35, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -757.863, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N19")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / -164.653, 5e-3);
		assertEquals("error", 1, v.getElement(1) / -1169.13, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -946.918, 5e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode("N23")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 1, v.getElement(0) / 1215.49, 5e-3);
		assertEquals("error", 1, v.getElement(1) / -1074.94, 5e-3);
		assertEquals("error", 1, v.getElement(2) / -1327.26, 5e-3);
		
		testCheckStressStrainElasticRelation("N14");
		testCheckStressStrainElasticRelation("N17");
		testCheckStressStrainElasticRelation("N22");
		testCheckStressStrainElasticRelation("N25");

	}
	
	/** Check Stress - Strain elastic relation.
	 * @param model A BemModel.
	 */
	private void testCheckStressStrainElasticRelation(BemModel model) {

		ListIterator<Node> nodeslist = model.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			testCheckStressStrainElasticRelation(nodeslist.next().getLabel());

		}
	}
	
	/** Check Stress - Strain elastic relation.
	 * @param node Node label.
	 */
	@SuppressWarnings("unchecked")
	private void testCheckStressStrainElasticRelation(String node) {

		IVector v = new IVector(3);

		double dE = m.getMaterialValues(Material.ELASTICITY);
		double dNu = m.getMaterialValues(Material.POISSON);		
		double c1 = (1 - dNu * dNu) / dE;
		double c2 = dNu / (1 - dNu);
		double c3 = (1 + dNu) / dE;	
		double d11 = 0.0; double d22 = 0.0; double d12 = 0.0;

		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);		
		d11 = c1 * (v.getElement(0) - c2 * v.getElement(1)); d22 = c1 * (v.getElement(1) - c2 * v.getElement(0)); d12 = c3 * v.getElement(2);

		v = ((ArrayList<IVector>) ((BemNode) quadraticModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRAINS")).get(0);	

		if (Math.abs(d11) > 1e-10) { assertEquals("error", 1, v.getElement(0) / d11, 1e-3); } else { assertEquals("error", 0.0, v.getElement(0), 1e-10); }
		if (Math.abs(d22) > 1e-10) { assertEquals("error", 1, v.getElement(1) / d22, 1e-3); } else { assertEquals("error", 0.0, v.getElement(1), 1e-10); }
		if (Math.abs(d12) > 1e-10) { assertEquals("error", 1, v.getElement(2) / d12, 1e-3); } else { assertEquals("error", 0.0, v.getElement(2), 1e-10); }

	}

}
