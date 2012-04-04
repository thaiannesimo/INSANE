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
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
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

/** A test of the class BemAssembler.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since October 2011
 */

public class BEM2DElasticLinearTest1 extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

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
		BemNode n10 = new BemNode(new IPoint3d(5.0, 2.5)); n10.setLabel("N10");		
		BemNode n11 = new BemNode(new IPoint3d(10.0, 2.5)); n11.setLabel("N11");		
		BemNode n12 = new BemNode(new IPoint3d(15.0, 2.5)); n12.setLabel("N12");
		BemNode n13 = new BemNode(new IPoint3d(5.0, 7.5)); n13.setLabel("N13");
		BemNode n14 = new BemNode(new IPoint3d(10.0, 7.5)); n14.setLabel("N14");
		BemNode n15 = new BemNode(new IPoint3d(15.0, 7.5)); n15.setLabel("N15");

		n10.setInternal(true);
		n11.setInternal(true);
		n12.setInternal(true);
		n13.setInternal(true);
		n14.setInternal(true);
		n15.setInternal(true);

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

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		AnalysisModel am = new BemPlaneStrain();

		Shape shapeL2 = new L2();
		Shape shapeQ4 = new Q4();

		ConstitutiveModel cm = new LinearElasticConstModel();

		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);				

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shapeL2);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shapeL2);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shapeL2);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shapeL2);
		el4.addNode(n4);
		el4.addNode(n5);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shapeL2);
		el5.addNode(n5);
		el5.addNode(n6);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shapeL2);
		el6.addNode(n6);
		el6.addNode(n7);

		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shapeL2);
		el7.addNode(n7);
		el7.addNode(n8);

		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shapeL2);
		el8.addNode(n8);
		el8.addNode(n9);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shapeL2);
		el9.addNode(n9);
		el9.addNode(n1);

		// DOMAIN CELLS		
		Element cell1 = new BemCell2D4Nodes();
		cell1.setLabel("C1");
		cell1.setShape(shapeQ4);
		cell1.addNode(n10);
		cell1.addNode(n11);
		cell1.addNode(n14);
		cell1.addNode(n13);

		Element cell2 = new BemCell2D4Nodes();
		cell2.setLabel("C2");
		cell2.setShape(shapeQ4);
		cell2.addNode(n11);
		cell2.addNode(n12);
		cell2.addNode(n15);
		cell2.addNode(n14);

		// ------------------------------------

		model.add(n1);
		model.add(n2);
		model.add(n3);
		model.add(n4);
		model.add(n5);
		model.add(n6);
		model.add(n7);
		model.add(n8);
		model.add(n9);	

		model.add(el1);
		model.add(el2);
		model.add(el3);
		model.add(el4);
		model.add(el5);
		model.add(el6);
		model.add(el7);
		model.add(el8);
		model.add(el9);

		model.add(n10);
		model.add(n11);
		model.add(n12);
		model.add(n13);
		model.add(n14);
		model.add(n15);

		model.add(cell1);
		model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			Representation rep = new Representation(cm, am);		
			rep.init();
			dgn.setRepresentation(rep);				

			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
		}
		
		for (int i = 0; i < model.getNodesList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			Representation rep = new Representation(cm, am);		
			rep.init();
			dgn.setRepresentation(rep);
			
			((BemNode) model.getNodesList().get(i)).setDgn(dgn);
		}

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

		model.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		model.add(loadComb);

		// ------------------------------------

		for (int i = 0; i < 9; i++) {
			for (int j = 0; j < 2; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4 || i == 5 || i == 6) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);				
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 7 || i == 8) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);			
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}

		// ------------------------------------

		assembler.setModel(model);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);					

	}

	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 1:");
		System.out.println("------------------");

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);		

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

		assertEquals("error", 0.0131516 , v.getElement(0), 1e-4);
		assertEquals("error", 0.00159302, v.getElement(1), 1e-4);
		assertEquals("error", 0.0269429 , v.getElement(2), 1e-4);
		assertEquals("error", 0.0017839 , v.getElement(3), 1e-4);
		assertEquals("error", 0.0406855 , v.getElement(4), 1e-4);
		assertEquals("error", 0.00171278, v.getElement(5), 1e-4);

		assertEquals("error", 0.0131516  , v.getElement(6), 1e-4);
		assertEquals("error", -0.00159302, v.getElement(7), 1e-4);
		assertEquals("error", 0.0269429  , v.getElement(8), 1e-4);
		assertEquals("error", -0.0017839 , v.getElement(9), 1e-4);
		assertEquals("error", 0.0406855  , v.getElement(10), 1e-4);
		assertEquals("error", -0.00171278, v.getElement(11), 1e-4);

		v = (IVector) ((BemNode) model.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES");
		assertEquals("error", 19.780, v.getElement(0), 1e-2);
		assertEquals("error", 4.4294, v.getElement(1), 1e-3);
		assertEquals("error", 2.3139, v.getElement(2), 1e-3);
		
	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case1.
	 * @throws Exception   */
	public void testAssembleLinearSolPreStress1() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 2:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 2.0);
		vResidualDualInternalVariables.setElement(1, 0.0);
		vResidualDualInternalVariables.setElement(2, 0.0);

		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N11")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N14")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N15")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------
				
		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);	

		IVector v = assembler.getXu();

		assertEquals("error", -22.6611, v.getElement(14), 1e-2);
		assertEquals("error", 5.44512 , v.getElement(15), 1e-3);
		assertEquals("error", -17.3023, v.getElement(16), 1e-2);
		assertEquals("error", 0.0, v.getElement(17), 1e-4);
		assertEquals("error", -22.6611, v.getElement(0), 1e-2);
		assertEquals("error", -5.44512, v.getElement(1), 1e-3);

		assertEquals("error", 0.0139904 , v.getElement(2), 1e-5);
		assertEquals("error", 0.00345017, v.getElement(3), 1e-6);
		assertEquals("error", 0.0276703 , v.getElement(4), 1e-5);
		assertEquals("error", 0.00378744, v.getElement(5), 1e-6);
		assertEquals("error", 0.0556493 , v.getElement(6), 1e-5);
		assertEquals("error", 0.00332636, v.getElement(7), 1e-5);

		assertEquals("error", 0.0556493  , v.getElement(8), 1e-5);
		assertEquals("error", -0.00332636, v.getElement(9), 1e-5);
		assertEquals("error", 0.0276703  , v.getElement(10), 1e-5);
		assertEquals("error", -0.00378744, v.getElement(11), 1e-6);
		assertEquals("error", 0.0139904  , v.getElement(12), 1e-5);
		assertEquals("error", -0.00345017, v.getElement(13), 1e-6);

		v = assembler.getNu();

		assertEquals("error", 0.0131445 , v.getElement(0), 1e-4);
		assertEquals("error", 0.00163869, v.getElement(1), 1e-4);
		assertEquals("error", 0.0276233 , v.getElement(2), 1e-4);
		assertEquals("error", 0.00194071, v.getElement(3), 1e-4);
		assertEquals("error", 0.0420575 , v.getElement(4), 1e-4);
		assertEquals("error", 0.00175917, v.getElement(5), 1e-4);

		assertEquals("error", 0.0131445  , v.getElement(6), 1e-4);
		assertEquals("error", -0.00163869, v.getElement(7), 1e-4);
		assertEquals("error", 0.0276233  , v.getElement(8), 1e-4);
		assertEquals("error", -0.00194071, v.getElement(9), 1e-4);
		assertEquals("error", 0.0420575  , v.getElement(10), 1e-4);
		assertEquals("error", -0.00175917, v.getElement(11), 1e-4);

	}



	/** Assembler Test - Linear Elements - Solution with PreStress Case2.
	 * @throws Exception   */
	public void testAssembleLinearSolPreStress2() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 3:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 0.0);
		vResidualDualInternalVariables.setElement(1, -75.0);
		vResidualDualInternalVariables.setElement(2, 0.0);

		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N11")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N14")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N15")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		IVector v = assembler.getXu();

		assertEquals("error", -37.2263, v.getElement(14), 1e-2);
		assertEquals("error", 3.59131 , v.getElement(15), 1e-3);
		assertEquals("error", -3.35234, v.getElement(16), 1e-2);
		assertEquals("error", 0.0, v.getElement(17), 1e-4);
		assertEquals("error", -37.2263, v.getElement(0), 1e-2);
		assertEquals("error", -3.59131, v.getElement(1), 1e-3);

		assertEquals("error", 0.0220033 , v.getElement(2), 1e-6);
		assertEquals("error", 0.016451  , v.getElement(3), 1e-6);
		assertEquals("error", 0.0329858 , v.getElement(4), 1e-5);
		assertEquals("error", 0.0301101 , v.getElement(5), 1e-5);
		assertEquals("error", 0.0637504 , v.getElement(6), 1e-5);
		assertEquals("error", 0.00289423, v.getElement(7), 1e-5);

		assertEquals("error", 0.0637504  , v.getElement(8), 1e-5);
		assertEquals("error", -0.00289423, v.getElement(9), 1e-5);
		assertEquals("error", 0.0329858  , v.getElement(10), 1e-5);
		assertEquals("error", -0.0301101 , v.getElement(11), 1e-5);
		assertEquals("error", 0.0220033  , v.getElement(12), 1e-6);
		assertEquals("error", -0.016451  , v.getElement(13), 1e-6);

		v = assembler.getNu();

		assertEquals("error", 0.0130589, v.getElement(0), 1e-4);
		assertEquals("error", 0.014188 , v.getElement(1), 1e-4);
		assertEquals("error", 0.0333124, v.getElement(2), 1e-4);
		assertEquals("error", 0.0272646, v.getElement(3), 1e-4);
		assertEquals("error", 0.0533365, v.getElement(4), 1e-4);
		assertEquals("error", 0.0144421, v.getElement(5), 1e-4);

		assertEquals("error", 0.0130589 , v.getElement(6), 1e-4);
		assertEquals("error", -0.014188 , v.getElement(7), 1e-4);
		assertEquals("error", 0.0333124 , v.getElement(8), 1e-4);
		assertEquals("error", -0.0272646, v.getElement(9), 1e-4);
		assertEquals("error", 0.0533365 , v.getElement(10), 1e-4);
		assertEquals("error", -0.0144421, v.getElement(11), 1e-4);

	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case3.
	 * @throws Exception   */
	public void testAssembleLinearSolPreStress3() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 4:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, -17.0);
		vResidualDualInternalVariables.setElement(1, 42.0);
		vResidualDualInternalVariables.setElement(2, -9.0);

		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N11")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N14")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N15")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		IVector v = assembler.getXu();

		assertEquals("error", -11.7524, v.getElement(14), 1e-2);
		assertEquals("error", 7.68614 , v.getElement(15), 1e-3);
		assertEquals("error", -27.3076, v.getElement(16), 1e-2);
		assertEquals("error", 0.413138, v.getElement(17), 1e-3);
		assertEquals("error", -12.1899, v.getElement(0), 1e-2);
		assertEquals("error", -8.16242, v.getElement(1), 1e-3);

		assertEquals("error", 0.00656376 , v.getElement(2), 1e-6);
		assertEquals("error", -0.00515212, v.getElement(3), 1e-6);
		assertEquals("error", 0.0169369  , v.getElement(4), 1e-5);
		assertEquals("error", -0.0180342 , v.getElement(5), 1e-5);
		assertEquals("error", 0.0365268  , v.getElement(6), 1e-5);
		assertEquals("error", -0.00581353, v.getElement(7), 1e-6);

		assertEquals("error", 0.0389869 , v.getElement(8), 1e-5);
		assertEquals("error", -0.0148561, v.getElement(9), 1e-5);
		assertEquals("error", 0.0185009 , v.getElement(10), 1e-5);
		assertEquals("error", 0.00912136, v.getElement(11), 1e-6);
		assertEquals("error", 0.00730117, v.getElement(12), 1e-6);
		assertEquals("error", 0.00427107, v.getElement(13), 1e-6);

		v = assembler.getNu();

		assertEquals("error", 0.0140252  , v.getElement(0), 1e-4);
		assertEquals("error", -0.00602783, v.getElement(1), 1e-4);
		assertEquals("error", 0.0189138  , v.getElement(2), 1e-4);
		assertEquals("error", -0.0181498 , v.getElement(3), 1e-4);
		assertEquals("error", 0.0224004  , v.getElement(4), 1e-4);
		assertEquals("error", -0.0143841 , v.getElement(5), 1e-4);

		assertEquals("error", 0.0125012  , v.getElement(6), 1e-4);
		assertEquals("error", 0.0056689  , v.getElement(7), 1e-4);
		assertEquals("error", 0.0162723  , v.getElement(8), 1e-4);
		assertEquals("error", 0.00948657 , v.getElement(9), 1e-5);
		assertEquals("error", 0.0214779  , v.getElement(10), 1e-4);
		assertEquals("error", -0.00276417, v.getElement(11), 1e-4);

	}

	/** Assembler Test - Linear Elements - Solution with PreStress Case4.
	 * @throws Exception   */
	public void testAssembleLinearSolPreStress4() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 5:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();	

		IVector vResidualDualInternalVariables1 = new IVector(iDIV);		
		vResidualDualInternalVariables1.setElement(0, -20.0);
		vResidualDualInternalVariables1.setElement(1, -100.0);
		vResidualDualInternalVariables1.setElement(2, 0.0);

		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N11")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);		
		vResidualDualInternalVariables2.setElement(0, 20.0);
		vResidualDualInternalVariables2.setElement(1, 100.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N14")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N15")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);

		//-------------------------------

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		IVector v = assembler.getXu();

		assertEquals("error", -22.5951, v.getElement(14), 1e-2);
		assertEquals("error", 7.28346 , v.getElement(15), 1e-3);
		assertEquals("error", -17.5203, v.getElement(16), 1e-2);
		assertEquals("error", -1.65304, v.getElement(17), 1e-3);
		assertEquals("error", -22.2234, v.getElement(0), 1e-2);
		assertEquals("error", -3.89326, v.getElement(1), 1e-3);

		assertEquals("error", 0.0148512 , v.getElement(2), 1e-6);
		assertEquals("error", 0.0063245 , v.getElement(3), 1e-6);
		assertEquals("error", 0.0275162 , v.getElement(4), 1e-5);
		assertEquals("error", 0.0101313 , v.getElement(5), 1e-5);
		assertEquals("error", 0.0551778 , v.getElement(6), 1e-5);
		assertEquals("error", 0.00546809, v.getElement(7), 1e-5);

		assertEquals("error", 0.0534655   , v.getElement(8), 1e-5);
		assertEquals("error", -0.00137408 , v.getElement(9), 1e-5);
		assertEquals("error", 0.0264377   , v.getElement(10), 1e-5);
		assertEquals("error", 0.00307824  , v.getElement(11), 1e-5);
		assertEquals("error", 0.0126186   , v.getElement(12), 1e-6);
		assertEquals("error", -0.000400633, v.getElement(13), 1e-6);

		v = assembler.getNu();

		assertEquals("error", 0.0115776 , v.getElement(0), 1e-4);
		assertEquals("error", 0.00453406, v.getElement(1), 1e-4);
		assertEquals("error", 0.0272488 , v.getElement(2), 1e-4);
		assertEquals("error", 0.00782765, v.getElement(3), 1e-4);
		assertEquals("error", 0.0428664 , v.getElement(4), 1e-4);
		assertEquals("error", 0.00589466, v.getElement(5), 1e-4);

		assertEquals("error", 0.0147255 , v.getElement(6), 1e-4);
		assertEquals("error", 0.00134803, v.getElement(7), 1e-4);
		assertEquals("error", 0.026637  , v.getElement(8), 1e-4);
		assertEquals("error", 0.00425986, v.getElement(9), 1e-5);
		assertEquals("error", 0.0385046 , v.getElement(10), 1e-4);
		assertEquals("error", 0.0024691 , v.getElement(11), 1e-4);

	}
	
	/** Solve current assembler.
	 * @param assembler Current BemAssembler */
	private void solveAssembler(BemAssembler assembler) {

		assembler.assembleMatrices();

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);

		assembler.setXu(sel.getXVector());

		IMatrix cpu = assembler.getCpu();
		IVector p1 = new IVector(cpu.getNumRow());
		p1.mul(cpu, assembler.getXu());

		IMatrix cpp = assembler.getCpp();		
		IVector p2 = new IVector(cpp.getNumRow());
		p2.mul(cpp, assembler.getXp());

		p1.add(p2);

		assembler.setNu(p1);

	}
}
