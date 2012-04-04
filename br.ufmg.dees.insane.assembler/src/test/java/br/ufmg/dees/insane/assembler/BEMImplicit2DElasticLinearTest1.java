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
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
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
public class BEMImplicit2DElasticLinearTest1 extends TestCase {

	private BemModel model = new BemModel();

	private BemImplicitAssembler assembler = new BemImplicitAssembler();

	/**  */
	public void setUp() {		

		BooleanPointValues bpvtruetrue = new BooleanPointValues();
		bpvtruetrue.addPointValue(true); // x direction
		bpvtruetrue.addPointValue(true); // y direction

		BooleanPointValues bpvfalsetrue = new BooleanPointValues();
		bpvfalsetrue.addPointValue(false);
		bpvfalsetrue.addPointValue(true);

		BooleanPointValues bpvtruefalse = new BooleanPointValues();
		bpvtruefalse.addPointValue(true);
		bpvtruefalse.addPointValue(false);

		BooleanPointValues bpvfalsefalse = new BooleanPointValues();
		bpvfalsefalse.addPointValue(false);
		bpvfalsefalse.addPointValue(false);

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0, 0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(5, 0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(10, 0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(20, 0)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(20, 10)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(10, 10)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(5, 10)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(0, 10)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0, 5)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n9);

		// INTERNAL NODES
		
		BemNode ni1 = new BemNode(new IPoint3d(5, 2.5)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(10, 2.5)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(15, 2.5)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(5, 7.5)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(10, 7.5)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);
		BemNode ni6 = new BemNode(new IPoint3d(15, 7.5)); ni6.setLabel("Ni6"); ni6.setInternal(true); model.add(ni6);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		AnalysisModel am = new BemPlaneStrain();

		Shape shapeL2 = new L2();
		Shape shapeQ4 = new Q4();

		ConstitutiveModel cm = new LinearElasticConstModel();
		
		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);				

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); model.add(el1);
		Element el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n2); el2.addNode(n3); model.add(el2);
		Element el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n3); el3.addNode(n4); model.add(el3);
		Element el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n4); el4.addNode(n5); model.add(el4);
		Element el5 = new BemElement(); el5.setLabel("E5"); el5.addNode(n5); el5.addNode(n6); model.add(el5);
		Element el6 = new BemElement(); el6.setLabel("E6"); el6.addNode(n6); el6.addNode(n7); model.add(el6);
		Element el7 = new BemElement(); el7.setLabel("E7"); el7.addNode(n7); el7.addNode(n8); model.add(el7);
		Element el8 = new BemElement(); el8.setLabel("E8"); el8.addNode(n8); el8.addNode(n9); model.add(el8);
		Element el9 = new BemElement(); el9.setLabel("E9"); el9.addNode(n9); el9.addNode(n1); model.add(el9);
		
		// ------------------------------------

		Element cell1 = new BemCell2D4Nodes(); cell1.setLabel("C1"); cell1.addNode(ni1); cell1.addNode(ni2); cell1.addNode(ni5); cell1.addNode(ni4); model.add(cell1);
		Element cell2 = new BemCell2D4Nodes(); cell2.setLabel("C2"); cell2.addNode(ni2); cell2.addNode(ni3); cell2.addNode(ni6); cell2.addNode(ni5); model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getNodesList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			Representation rep = new Representation(cm, am);
			rep.init();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);					
			dgn.setRepresentation(rep);
			((BemNode) model.getNodesList().get(i)).setDgn(dgn);			

		}

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			Representation rep = new Representation(cm, am);
			rep.init();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);					
			dgn.setRepresentation(rep);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);

			if (model.getElementsList().get(i) instanceof BemElement) { model.getElementsList().get(i).setShape(shapeL2); }
			if (model.getElementsList().get(i) instanceof BemCell2D4Nodes) { model.getElementsList().get(i).setShape(shapeQ4); }

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E8" || e == "E9") {
					HashMap<String, Object> hashfalsefalse = new HashMap<String, Object>(); hashfalsefalse.put(ElementNode.LIBERATIONS, bpvfalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsefalse);
				} else {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>(); hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}				
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------		

		DoublePointValues dpvn4 = new DoublePointValues(); dpvn4.addPointValue(20); dpvn4.addPointValue(0);
		DoublePointValues dpvn5 = new DoublePointValues(); dpvn5.addPointValue(20); dpvn5.addPointValue(0);
		
		// ------------------------------------
		
		ElementLoad elmLoad4 = new ElementLineLoad();
		PointLoad ptLoade4n4 = new PointLoad(); ptLoade4n4.setLoad(dpvn4); elmLoad4.add(ptLoade4n4);
		PointLoad ptLoade4n5 = new PointLoad(); ptLoade4n5.setLoad(dpvn5); elmLoad4.add(ptLoade4n5);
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

		assembler.setModel(model);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);					

	}

	/** Assembler Test - Linear Elements - Solution. */
	public void testAssembleLinearSol() {

		System.out.println("------------------");
		System.out.println("TESTE 1:");
		System.out.println("------------------");

		assembler.assembleMatrices();
		assembler.evaluateBoundaryUnknowns(assembler.getvY(), assembler.getvSo());
		assembler.evaluateDisplacementsAtInternalPoints(assembler.getvY(), assembler.getvSo());
		assembler.evaluateStressStates(assembler.getvY(), assembler.getvSo());		
		assembler.evaluateEquivalentNodalForces();

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

		IVector v = BEMTestsAuxiliaryClass.getBoundaryUnknownsSolutionVector(assembler);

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

		v = BEMTestsAuxiliaryClass.getDisplacementsAtInternalPointsVector(assembler);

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

	}

	/** Assembler Test - Linear Elements - Solution with PreStress. */
	public void testAssembleLinearSolPreStress1() {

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

		((BemNode) model.getNode("Ni1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni2")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni3")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni4")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni5")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni6")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------


		assembler.assembleMatrices();
		assembler.evaluateBoundaryUnknowns(assembler.getvY(), assembler.getvSo());
		assembler.evaluateDisplacementsAtInternalPoints(assembler.getvY(), assembler.getvSo());
		assembler.evaluateStressStates(assembler.getvY(), assembler.getvSo());		
		assembler.evaluateEquivalentNodalForces();

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

		IVector v = BEMTestsAuxiliaryClass.getBoundaryUnknownsSolutionVector(assembler);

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

		v = BEMTestsAuxiliaryClass.getDisplacementsAtInternalPointsVector(assembler);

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



	/** Assembler Test - Linear Elements - Solution with PreStress. */
	public void testAssembleLinearSolPreStress2() {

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

		((BemNode) model.getNode("Ni1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni2")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni3")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni4")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni5")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni6")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		assembler.assembleMatrices();
		assembler.evaluateBoundaryUnknowns(assembler.getvY(), assembler.getvSo());
		assembler.evaluateDisplacementsAtInternalPoints(assembler.getvY(), assembler.getvSo());
		assembler.evaluateStressStates(assembler.getvY(), assembler.getvSo());		
		assembler.evaluateEquivalentNodalForces();

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

		IVector v = BEMTestsAuxiliaryClass.getBoundaryUnknownsSolutionVector(assembler);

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

		v = BEMTestsAuxiliaryClass.getDisplacementsAtInternalPointsVector(assembler);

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

	/** Assembler Test - Linear Elements - Solution with PreStress. */
	public void testAssembleLinearSolPreStress3() {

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

		((BemNode) model.getNode("Ni1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni2")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni3")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni4")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni5")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("Ni6")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		assembler.assembleMatrices();
		assembler.evaluateBoundaryUnknowns(assembler.getvY(), assembler.getvSo());
		assembler.evaluateDisplacementsAtInternalPoints(assembler.getvY(), assembler.getvSo());
		assembler.evaluateStressStates(assembler.getvY(), assembler.getvSo());		
		assembler.evaluateEquivalentNodalForces();

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

		IVector v = BEMTestsAuxiliaryClass.getBoundaryUnknownsSolutionVector(assembler);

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

		v = BEMTestsAuxiliaryClass.getDisplacementsAtInternalPointsVector(assembler);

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

	/** Assembler Test - Linear Elements - Solution with PreStress. */
	public void testAssembleLinearSolPreStress4() {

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

		((BemNode) model.getNode("Ni1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("Ni2")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("Ni3")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);		
		vResidualDualInternalVariables2.setElement(0, 20.0);
		vResidualDualInternalVariables2.setElement(1, 100.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((BemNode) model.getNode("Ni4")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("Ni5")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("Ni6")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);

		//-------------------------------

		assembler.assembleMatrices();
		assembler.evaluateBoundaryUnknowns(assembler.getvY(), assembler.getvSo());
		assembler.evaluateDisplacementsAtInternalPoints(assembler.getvY(), assembler.getvSo());
		assembler.evaluateStressStates(assembler.getvY(), assembler.getvSo());		
		assembler.evaluateEquivalentNodalForces();

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

		IVector v = BEMTestsAuxiliaryClass.getBoundaryUnknownsSolutionVector(assembler);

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

		v = BEMTestsAuxiliaryClass.getDisplacementsAtInternalPointsVector(assembler);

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

}