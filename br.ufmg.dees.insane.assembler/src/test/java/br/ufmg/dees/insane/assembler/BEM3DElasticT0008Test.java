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
import br.ufmg.dees.insane.analysisModel.BemSolid;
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
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.H8;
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
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BEM3DElasticT0008Test extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		BooleanPointValues bpvtruetruetrue = new BooleanPointValues();
		bpvtruetruetrue.addPointValue(true); // x direction
		bpvtruetruetrue.addPointValue(true); // y direction
		bpvtruetruetrue.addPointValue(true); // z direction

		BooleanPointValues bpvfalsefalsefalse = new BooleanPointValues();
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(-5, 0, -10)); n1.setLabel("N1"); model.add(n1); n1.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n2 = new BemNode(new IPoint3d(5, 0, -10)); n2.setLabel("N2"); model.add(n2); n2.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n3 = new BemNode(new IPoint3d(-5, 0, 10)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n4 = new BemNode(new IPoint3d(5, 0, 10)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);

		BemNode n5 = new BemNode(new IPoint3d(-5, 25, -10)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n6 = new BemNode(new IPoint3d(5, 25, -10)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n7 = new BemNode(new IPoint3d(5, 25, 10)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n8 = new BemNode(new IPoint3d(-5, 25, 10)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		BemNode n9 = new BemNode(new IPoint3d(-5, 50, -10)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n10 = new BemNode(new IPoint3d(5, 50, -10)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n11 = new BemNode(new IPoint3d(-5, 50, 10)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n12 = new BemNode(new IPoint3d(5, 50, 10)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		BemNode n13 = new BemNode(new IPoint3d(1, 35 , -2)); n13.setLabel("N13"); n13.setInternal(true); model.add(n13);
		BemNode n14 = new BemNode(new IPoint3d(1, 40 , -2)); n14.setLabel("N14"); n14.setInternal(true); model.add(n14);
		BemNode n15 = new BemNode(new IPoint3d(-1, 40 , -2)); n15.setLabel("N15"); n15.setInternal(true); model.add(n15);
		BemNode n16 = new BemNode(new IPoint3d(-1, 35 , -2)); n16.setLabel("N16"); n16.setInternal(true); model.add(n16);
		BemNode n17 = new BemNode(new IPoint3d(1, 35 , 2)); n17.setLabel("N17"); n17.setInternal(true); model.add(n17);
		BemNode n18 = new BemNode(new IPoint3d(1, 40 , 2)); n18.setLabel("N18"); n18.setInternal(true); model.add(n18);
		BemNode n19 = new BemNode(new IPoint3d(-1, 40 , 2)); n19.setLabel("N19"); n19.setInternal(true); model.add(n19);
		BemNode n20 = new BemNode(new IPoint3d(-1, 35 , 2)); n20.setLabel("N20"); n20.setInternal(true); model.add(n20);

		BemNode ni1 = new BemNode(new IPoint3d(2, 12.5 , 4)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(0, 12.5 , 0)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(-2, 12.5 , -4)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin3D());

		AnalysisModel am = new BemSolid();

		Shape shapeQ4 = new Q4();
		Shape shapeH8 = new H8();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 20000.0);
		m.setMaterialValues(Material.POISSON, 0.3);				

		model.add(m);
		model.add(cm);
		model.add(shapeQ4);

		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); el1.addNode(n4); el1.addNode(n3); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n5); el2.addNode(n1); el2.addNode(n3); el2.addNode(n8); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n9); el3.addNode(n5); el3.addNode(n8); el3.addNode(n11); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n5); el4.addNode(n6); el4.addNode(n2); el4.addNode(n1); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n10); el5.addNode(n6); el5.addNode(n5); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n2); el6.addNode(n6); el6.addNode(n7); el6.addNode(n4); model.add(el6);
		Element el7 = new BemBoundaryElement(); el7.setLabel("E7"); el7.addNode(n6); el7.addNode(n10); el7.addNode(n12); el7.addNode(n7); model.add(el7);
		Element el8 = new BemBoundaryElement(); el8.setLabel("E8"); el8.addNode(n3); el8.addNode(n4); el8.addNode(n7); el8.addNode(n8); model.add(el8);
		Element el9 = new BemBoundaryElement(); el9.setLabel("E9"); el9.addNode(n8); el9.addNode(n7); el9.addNode(n12); el9.addNode(n11); model.add(el9);
		Element el10 = new BemBoundaryElement(); el10.setLabel("E10"); el10.addNode(n10); el10.addNode(n9); el10.addNode(n11); el10.addNode(n12); model.add(el10);

		// ------------------------------------

		Element c1 = new BemDomainCell(); c1.setLabel("C1"); c1.addNode(n13); c1.addNode(n14); c1.addNode(n15); c1.addNode(n16); c1.addNode(n17); c1.addNode(n18); c1.addNode(n19); c1.addNode(n20); model.add(c1);

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);

			if (model.getElementsList().get(i) instanceof BemBoundaryElement) { model.getElementsList().get(i).setShape(shapeQ4); }
			if (model.getElementsList().get(i) instanceof BemDomainCell) { model.getElementsList().get(i).setShape(shapeH8); }

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
				if (e == "E1") {
					HashMap<String, Object> hashfalsefalsefalse = new HashMap<String, Object>(); hashfalsefalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsefalsefalse);
				} else {
					HashMap<String, Object> hashtruetruetrue = new HashMap<String, Object>(); hashtruetruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetruetrue);				
				}
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvL1 = new DoublePointValues(); dpvL1.addPointValue(0); dpvL1.addPointValue(20); dpvL1.addPointValue(0);

		// ------------------------------------	

		ElementLoad elmLoadL1 = new ElementLineLoad();
		PointLoad ptLoadL11 = new PointLoad(); ptLoadL11.setLoad(dpvL1); elmLoadL1.add(ptLoadL11);
		PointLoad ptLoadL12 = new PointLoad(); ptLoadL12.setLoad(dpvL1); elmLoadL1.add(ptLoadL12);
		PointLoad ptLoadL13 = new PointLoad(); ptLoadL13.setLoad(dpvL1); elmLoadL1.add(ptLoadL13);
		PointLoad ptLoadL14 = new PointLoad(); ptLoadL14.setLoad(dpvL1); elmLoadL1.add(ptLoadL14);
		elmLoadL1.initShape();		

		load.addAreaLoad(el10, elmLoadL1);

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

		assertEquals("error", 1, -0.00149213 / v.getElement(33), 1e-2);
		assertEquals("error", 1,  0.0489712  / v.getElement(34), 1e-2);
		assertEquals("error", 1, -0.00298454 / v.getElement(35), 1e-2);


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

		vResidualDualInternalVariables.setElement(0, 1000.0);
		vResidualDualInternalVariables.setElement(1, 0.0);
		vResidualDualInternalVariables.setElement(2, 0.0);
		vResidualDualInternalVariables.setElement(3, 0.0);
		vResidualDualInternalVariables.setElement(4, 0.0);
		vResidualDualInternalVariables.setElement(5, 0.0);

		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N14")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N15")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N16")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N17")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N18")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N19")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);
		((BemNode) model.getNode("N20")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		solveAssembler(assembler);

		BEMTestsAuxiliaryClass.plotDTSSENF(model);		

		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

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

	}

}
