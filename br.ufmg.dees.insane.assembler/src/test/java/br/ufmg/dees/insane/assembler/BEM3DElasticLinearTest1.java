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
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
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

public class BEM3DElasticLinearTest1 extends TestCase {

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
		BemNode n3 = new BemNode(new IPoint3d(5, 0, 10)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n4 = new BemNode(new IPoint3d(-5, 0, 10)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n5 = new BemNode(new IPoint3d(-5, 50, -10)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n6 = new BemNode(new IPoint3d(5, 50, -10)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n7 = new BemNode(new IPoint3d(5, 50, 10)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n8 = new BemNode(new IPoint3d(-5, 50, 10)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin3D());

		AnalysisModel am = new BemSolid();

		Shape shapeQ4 = new Q4();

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

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); el1.addNode(n3); el1.addNode(n4); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n2); el2.addNode(n6); el2.addNode(n7); el2.addNode(n3); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n6); el3.addNode(n2); el3.addNode(n1); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n5); el4.addNode(n1); el4.addNode(n4); el4.addNode(n8); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n4); el5.addNode(n3); el5.addNode(n7); el5.addNode(n8); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n6); el6.addNode(n5); el6.addNode(n8); el6.addNode(n7); model.add(el6);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			model.getElementsList().get(i).setShape(shapeQ4);		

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
			
		load.addLineLoad(el6, elmLoadL1);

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

		assembler.assembleMatrices();

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);

		assembler.setXu(sel.getXVector());

		BEMTestsAuxiliaryClass.plotDTSSENF(model);		

	}

	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {
		
		IVector v = assembler.getXu();	 
		

		//c++ -10.3886
		//    -20.988
		//    -8.39684
		assertEquals("error", -10.3341 / v.getElement(0), 1, 1e-3);
		assertEquals("error", -20.9502 / v.getElement(1), 1, 1e-3);
		assertEquals("error", -8.37778 / v.getElement(2), 1, 1e-3);
		

		//node 8
		//c++ 0.00165777
		//    0.0498
		//    -0.00311006
		assertEquals("error", 0.0015307 / v.getElement(21), 1, 1e-3);
		assertEquals("error", 0.0498086 / v.getElement(22), 1, 1e-3);
		assertEquals("error", -0.0031796 / v.getElement(23), 1, 1e-3);
		
	}

}
