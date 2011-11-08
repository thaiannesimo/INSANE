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
import br.ufmg.dees.insane.model.bemModel.element.BemCell2D4Nodes;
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
import br.ufmg.dees.insane.model.femModel.shape.L2;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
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

public class SteadyStateBem2DElasticLinearPreStressTest2 extends TestCase {

	private BemModel linearModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();
	
	private Solution solution = new SteadyState();
	
	private Material m = new LinearElasticIsotropic();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(5.0, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(10.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(20.0, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(20.0, 10.0)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(10.0, 10.0)); n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(5.0, 10.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(0.0, 10.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(0.0, 5.0)); n9.setLabel("N9");

		// INTERNAL NODES
		BemNode n10 = new BemNode(new IPoint3d(5.0, 5.0)); n10.setLabel("N10");		
		BemNode n11 = new BemNode(new IPoint3d(10.0, 5.0)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(10.0, 4.0)); n12.setLabel("N12");
		BemNode n13 = new BemNode(new IPoint3d(10.0, 6.0)); n13.setLabel("N13");

		n10.setInternal(true);
		n11.setInternal(true);
		n12.setInternal(true);
		n13.setInternal(true);
		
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

		AnalysisModel analysisModel = new BemPlaneStrain();
		Shape shapeL2 = new L2();
		Shape shapeQ4 = new Q4();

		double dE = 7000;
		double dNu = 0.2;
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);
		linearModel.add(m);
		linearModel.add(new LinearElasticConstModel());

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shapeL2);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shapeL2);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shapeL2);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shapeL2);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n4);
		el4.addNode(n5);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shapeL2);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n5);
		el5.addNode(n6);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shapeL2);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n6);
		el6.addNode(n7);

		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shapeL2);
		el7.setAnalysisModel(analysisModel);
		el7.addDegeneration(dgn);
		el7.addNode(n7);
		el7.addNode(n8);

		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shapeL2);
		el8.setAnalysisModel(analysisModel);
		el8.addDegeneration(dgn);
		el8.addNode(n8);
		el8.addNode(n9);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shapeL2);
		el9.setAnalysisModel(analysisModel);
		el9.addDegeneration(dgn);
		el9.addNode(n9);
		el9.addNode(n1);

		// DOMAIN CELLS		
		Element cell1 = new BemCell2D4Nodes();
		cell1.setLabel("C1");
		cell1.setShape(shapeQ4);
		cell1.setAnalysisModel(analysisModel);
		cell1.addDegeneration(dgn);
		cell1.addNode(n9);
		cell1.addNode(n10);
		cell1.addNode(n7);
		cell1.addNode(n8);

		Element cell2 = new BemCell2D4Nodes();
		cell2.setLabel("C2");
		cell2.setShape(shapeQ4);
		cell2.setAnalysisModel(analysisModel);
		cell2.addDegeneration(dgn);
		cell2.addNode(n1);
		cell2.addNode(n2);
		cell2.addNode(n10);
		cell2.addNode(n9);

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

		linearModel.add(n10);

		linearModel.add(cell1);
		linearModel.add(cell2);
		
		linearModel.add(n11);
		linearModel.add(n12);
		linearModel.add(n13);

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

		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 2; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4 || i == 5 || i == 6) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);				
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 7 || i == 8) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);			
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}

		// ------------------------------------

		assembler.setModel(linearModel);

		solution.setAssembler(assembler);

		solution.setLoadCombination(loadComb);

	}
	
	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleLinearSol() throws Exception {

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", -22.4093, v.getElement(14), 1e-2);
		assertEquals("error", 5.58836 , v.getElement(15), 1e-3);
		assertEquals("error", -17.5203, v.getElement(16), 1e-2);
		assertEquals("error", 0, v.getElement(17), 1e-10);
		assertEquals("error", -22.4093, v.getElement(0), 1e-2);
		assertEquals("error", -5.58836, v.getElement(1), 1e-3);
		
		assertEquals("error", 0.0137349  , v.getElement(2), 1e-5);
		assertEquals("error", 0.00336256 , v.getElement(3), 1e-6);
		assertEquals("error",  0.026977  , v.getElement(4), 1e-5);
		assertEquals("error",  0.00352655, v.getElement(5), 1e-6);
		assertEquals("error", 0.0543217  , v.getElement(6), 1e-5);
		assertEquals("error", 0.00342109 , v.getElement(7), 1e-6);
		
		assertEquals("error", 0.0543217  , v.getElement(8), 1e-5);
		assertEquals("error", -0.00342109, v.getElement(9), 1e-6);
		assertEquals("error", 0.026977   , v.getElement(10), 1e-5);
		assertEquals("error", -0.00352655, v.getElement(11), 1e-6);
		assertEquals("error", 0.0137349  , v.getElement(12), 1e-5);
		assertEquals("error", -0.00336256, v.getElement(13), 1e-6);
		
		v = assembler.getNu();

		assertEquals("error", 0.0129835, v.getElement(0), 1e-5);
		assertEquals("error", 0.0, v.getElement(1), 1e-4);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 21.2197, v.getElement(0), 1e-2);
		assertEquals("error", 2.80116, v.getElement(1), 1e-3);
		assertEquals("error", 2.79418, v.getElement(2), 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 19.6707, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N3")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 19.6251, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 20.3798, v.getElement(0), 1e-2);
		assertEquals("error", 0.53959, v.getElement(1), 1e-2);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		testCheckStressStrainElasticRelation(linearModel);

	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case1.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleLinearSolPreStress1() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = linearModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, -400.0);
		vResidualDualInternalVariables.setElement(1, 190.0);
		vResidualDualInternalVariables.setElement(2, 230.0);

		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", 80.6368 , v.getElement(14), 1e-2);
		assertEquals("error", -42.0639, v.getElement(15), 1e-3);
		assertEquals("error", -122.986, v.getElement(16), 1e-2);
		assertEquals("error", -1.9852 , v.getElement(17), 1e-3);
		assertEquals("error", 85.6065 , v.getElement(0), 1e-2);
		assertEquals("error", 46.9323 , v.getElement(1), 1e-3);

		assertEquals("error", -0.0342352, v.getElement(2), 1e-5);
		assertEquals("error", 0.00573078, v.getElement(3), 1e-6);
		assertEquals("error", -0.0462662, v.getElement(4), 1e-5);
		assertEquals("error", 0.0456827 , v.getElement(5), 1e-5);
		assertEquals("error", -0.0274541, v.getElement(6), 1e-5);
		assertEquals("error", 0.0250694 , v.getElement(7), 1e-5);

		assertEquals("error", -0.00811858, v.getElement(8), 1e-5);
		assertEquals("error", 0.0167581  , v.getElement(9), 1e-5);
		assertEquals("error", -0.0292199 , v.getElement(10), 1e-5);
		assertEquals("error", 0.0348889  , v.getElement(11), 1e-5);
		assertEquals("error", -0.0289029 , v.getElement(12), 1e-5);
		assertEquals("error", 0.0756454  , v.getElement(13), 1e-5);
		
		v = assembler.getNu();

		assertEquals("error", -0.0800019, v.getElement(0), 1e-5);
		assertEquals("error", 0.0529234 , v.getElement(1), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -67.7664, v.getElement(0), 1e-2);
		assertEquals("error", -10.7008, v.getElement(1), 1e-3);
		assertEquals("error", -23.4662, v.getElement(2), 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -33.7358, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N3")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -1.91406, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 142.989, v.getElement(0), 1e-2);
		assertEquals("error", -55.8161, v.getElement(1), 1e-2);
		assertEquals("error", -28.2275, v.getElement(2), 1e-2);		
		
		testCheckStressStrainElasticRelation("N11");
		testCheckStressStrainElasticRelation("N12");
		testCheckStressStrainElasticRelation("N13");		

	}	

	/** Assembler Test - Linear Elements - Solution with PreStress Case2.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleLinearSolPreStress2() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = linearModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 0.0);
		vResidualDualInternalVariables.setElement(1, -150.0);
		vResidualDualInternalVariables.setElement(2, 0.0);

		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N7")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", -47.6614, v.getElement(14), 1e-2);
		assertEquals("error", 51.2195 , v.getElement(15), 1e-3);
		assertEquals("error", 8.30698 , v.getElement(16), 1e-2);
		assertEquals("error", 0.0, v.getElement(17), 1e-4);
		assertEquals("error", -47.6614, v.getElement(0), 1e-2);
		assertEquals("error", -51.2195, v.getElement(1), 1e-3);

		assertEquals("error", 0.0179397 , v.getElement(2), 1e-6);
		assertEquals("error", 0.0410672 , v.getElement(3), 1e-5);
		assertEquals("error", 0.0301372 , v.getElement(4), 1e-5);
		assertEquals("error", 0.00440951, v.getElement(5), 1e-5);
		assertEquals("error", 0.061602  , v.getElement(6), 1e-5);
		assertEquals("error", 0.00246191, v.getElement(7), 1e-5);

		assertEquals("error", 0.061602   , v.getElement(8), 1e-5);
		assertEquals("error", -0.00246191, v.getElement(9), 1e-5);
		assertEquals("error", 0.0301372  , v.getElement(10), 1e-5);
		assertEquals("error", -0.00440951, v.getElement(11), 1e-5);
		assertEquals("error", 0.0179397  , v.getElement(12), 1e-6);
		assertEquals("error", -0.0410672 , v.getElement(13), 1e-5);
		
		v = assembler.getNu();

		assertEquals("error", 0.0184261, v.getElement(0), 1e-5);
		assertEquals("error", 0.0, v.getElement(1), 1e-4);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 36.9117, v.getElement(0), 1e-2);
		assertEquals("error", 5.95768, v.getElement(1), 1e-3);
		assertEquals("error", 25.6098, v.getElement(2), 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -15.525, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N3")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 20.3655, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 31.3721, v.getElement(0), 1e-2);
		assertEquals("error", 58.7563, v.getElement(1), 1e-2);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		testCheckStressStrainElasticRelation("N11");
		testCheckStressStrainElasticRelation("N12");
		testCheckStressStrainElasticRelation("N13");

	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case3.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleLinearSolPreStress3() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = linearModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 300.0);
		vResidualDualInternalVariables.setElement(1, 0.0);
		vResidualDualInternalVariables.setElement(2, 0.0);

		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N7")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N8")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N9")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables);		

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", -40.4457, v.getElement(14), 1e-2);
		assertEquals("error", 91.786  , v.getElement(15), 1e-2);
		assertEquals("error", 1.03    , v.getElement(16), 1e-2);
		assertEquals("error", 0.0, v.getElement(17), 1e-4);
		assertEquals("error", -40.4457, v.getElement(0), 1e-2);
		assertEquals("error", -91.786 , v.getElement(1), 1e-2);

		assertEquals("error", 0.210721  , v.getElement(2), 1e-4);
		assertEquals("error", 0.0285922 , v.getElement(3), 1e-5);
		assertEquals("error", 0.223196  , v.getElement(4), 1e-4);
		assertEquals("error", 0.00451015, v.getElement(5), 1e-5);
		assertEquals("error", 0.253258  , v.getElement(6), 1e-4);
		assertEquals("error", 0.0028338 , v.getElement(7), 1e-5);

		assertEquals("error", 0.253258   , v.getElement(8), 1e-4);
		assertEquals("error", -0.0028338 , v.getElement(9), 1e-5);
		assertEquals("error", 0.223196   , v.getElement(10), 1e-4);
		assertEquals("error", -0.00451015, v.getElement(11), 1e-5);
		assertEquals("error", 0.210721   , v.getElement(12), 1e-4);
		assertEquals("error", -0.0285922 , v.getElement(13), 1e-5);
		
		v = assembler.getNu();

		assertEquals("error", 0.210335, v.getElement(0), 1e-4);
		assertEquals("error", 0.0, v.getElement(1), 1e-4);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 23.8736, v.getElement(0), 1e-2);
		assertEquals("error", 42.5557, v.getElement(1), 1e-2);
		assertEquals("error", 45.893, v.getElement(2), 1e-2);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -137.253, v.getElement(0), 1e-1);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N3")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 20.0565, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", -24.1396, v.getElement(0), 1e-2);
		assertEquals("error", 2.83136, v.getElement(1), 1e-2);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		testCheckStressStrainElasticRelation("N11");
		testCheckStressStrainElasticRelation("N12");
		testCheckStressStrainElasticRelation("N13");

	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case4.
	 * @throws Exception   */
	@SuppressWarnings("unchecked")
	public void testAssembleLinearSolPreStress4() throws Exception {

		//-------------------------------
		//setting initial stresses

		int iDIV = linearModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables();	

		IVector vResidualDualInternalVariables1 = new IVector(iDIV);		
		vResidualDualInternalVariables1.setElement(0, 0.0);
		vResidualDualInternalVariables1.setElement(1, 200.0);
		vResidualDualInternalVariables1.setElement(2, 0.0);

		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables1);
		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N7")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);
		vResidualDualInternalVariables2.setElement(0, 0.0);
		vResidualDualInternalVariables2.setElement(1, -200.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("RESIDUALSTRESSES")).add(vResidualDualInternalVariables2);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

		IVector v = assembler.getXu();

		assertEquals("error", -56.1537, v.getElement(14), 1e-2);
		assertEquals("error", 18.9532 , v.getElement(15), 1e-3);
		assertEquals("error", 15.6363 , v.getElement(16), 1e-3);
		assertEquals("error", 0.0, v.getElement(17), 1e-4);
		assertEquals("error", -56.1537, v.getElement(0), 1e-2);
		assertEquals("error", -18.9532, v.getElement(1), 1e-3);

		assertEquals("error", 0.00683558 , v.getElement(2), 1e-6);
		assertEquals("error", -0.00052722, v.getElement(3), 1e-6);
		assertEquals("error", 0.0259443  , v.getElement(4), 1e-5);
		assertEquals("error", 0.00370332 , v.getElement(5), 1e-6);
		assertEquals("error", 0.0547986  , v.getElement(6), 1e-5);
		assertEquals("error", 0.00345937 , v.getElement(7), 1e-6);

		assertEquals("error", 0.0547986  , v.getElement(8), 1e-5);
		assertEquals("error", -0.00345937, v.getElement(9), 1e-6);
		assertEquals("error", 0.0259443  , v.getElement(10), 1e-5);
		assertEquals("error", -0.00370332, v.getElement(11), 1e-6);
		assertEquals("error", 0.00683558 , v.getElement(12), 1e-6);
		assertEquals("error", 0.00052722 , v.getElement(13), 1e-6);
		
		v = assembler.getNu();

		assertEquals("error", 0.019253, v.getElement(0), 1e-5);
		assertEquals("error", 0.0, v.getElement(1), 1e-4);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 33.0611, v.getElement(0), 1e-2);
		assertEquals("error", 7.01921, v.getElement(1), 1e-3);
		assertEquals("error", 9.47659, v.getElement(2), 1e-3);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N2")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 68.9177, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N3")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 24.4532, v.getElement(0), 1e-2);
		assertEquals("error", 0.0, v.getElement(1), 1e-5);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode("N10")).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);
		assertEquals("error", 17.1794, v.getElement(0), 1e-2);
		assertEquals("error", 52.2001, v.getElement(1), 1e-2);
		assertEquals("error", 0.0, v.getElement(2), 1e-5);
		
		testCheckStressStrainElasticRelation("N11");
		testCheckStressStrainElasticRelation("N12");
		testCheckStressStrainElasticRelation("N13");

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

		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRESSES")).get(0);		
		d11 = c1 * (v.getElement(0) - c2 * v.getElement(1)); d22 = c1 * (v.getElement(1) - c2 * v.getElement(0)); d12 = c3 * v.getElement(2);

		v = ((ArrayList<IVector>) ((BemNode) linearModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRAINS")).get(0);	

		if (Math.abs(d11) > 1e-10) { assertEquals("error", 1, v.getElement(0) / d11, 1e-3); } else { assertEquals("error", 0.0, v.getElement(0), 1e-10); }
		if (Math.abs(d22) > 1e-10) { assertEquals("error", 1, v.getElement(1) / d22, 1e-3); } else { assertEquals("error", 0.0, v.getElement(1), 1e-10); }
		if (Math.abs(d12) > 1e-10) { assertEquals("error", 1, v.getElement(2) / d12, 1e-3); } else { assertEquals("error", 0.0, v.getElement(2), 1e-10); }

	}


}
