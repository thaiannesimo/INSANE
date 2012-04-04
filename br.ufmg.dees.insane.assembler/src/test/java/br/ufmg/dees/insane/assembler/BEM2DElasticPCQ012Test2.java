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

/** A test of the solution class SteadyState with: BemAssembler + SelfRegBemProblemDriver + Kelvin2D.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since October 2011
 */

public class BEM2DElasticPCQ012Test2 extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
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

		BemNode n1 = new BemNode(new IPoint3d(10, 0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(15, 0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(20, 0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(14.142135623731, 14.1421356237309)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(7.6536686473018, 18.4775906502257)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(0, 20)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(0, 15)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0, 10)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n9);
		BemNode n10 = new BemNode(new IPoint3d(3.8268343236509, 9.23879532511287)); n10.setLabel("N10"); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n10);
		BemNode n11 = new BemNode(new IPoint3d(7.07106781186547, 7.07106781186548)); n11.setLabel("N11"); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n11);
		BemNode n12 = new BemNode(new IPoint3d(9.23879532511287, 3.8268343236509)); n12.setLabel("N12"); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n12);

		// INTERNAL NODES
		
		BemNode ni1 = new BemNode(new IPoint3d(10.6066, 10.6066)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		
		BemNode nisr1 = new BemNode(new IPoint3d(16.6298315852032, 6.88830178257162)); nisr1.setLabel("Nisr1"); nisr1.setInternal(true); model.add(nisr1);
		BemNode nisr2 = new BemNode(new IPoint3d(17.5537111177144, 7.27098521493671)); nisr2.setLabel("Nisr2"); nisr2.setInternal(true); model.add(nisr2);
		BemNode nisr3 = new BemNode(new IPoint3d(18.3852026969746, 7.61540030406529)); nisr3.setLabel("Nisr3"); nisr3.setInternal(true); model.add(nisr3);
		BemNode nisr4 = new BemNode(new IPoint3d(18.4766667706932, 7.65328596386943)); nisr4.setLabel("Nisr4"); nisr4.setInternal(true); model.add(nisr4);
		BemNode nisr5 = new BemNode(new IPoint3d(18.4775897263462, 7.65366826461836)); nisr5.setLabel("Nisr5"); nisr5.setInternal(true); model.add(nisr5);
		BemNode nisr6 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); nisr6.setLabel("Nisr6"); nisr6.setInternal(true); model.add(nisr6);

		// ------------------------------------

				BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
				((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

				AnalysisModel am = new BemPlaneStrain();

				Shape shapeL3 = new L3type2();
				Shape shapeQ8 = new Q8type2();

				ConstitutiveModel cm = new LinearElasticConstModel();

				Material m = new LinearElasticIsotropic();

				m.setMaterialValues(Material.ELASTICITY, 200000.0);
				m.setMaterialValues(Material.POISSON, 0.3);					

				model.add(m);
				model.add(cm);
				model.add(shapeL3);
				model.add(shapeQ8);
				model.setGlobalAnalysisModel(am);
				model.setProblemDriver(problemDriver);

				// ------------------------------------

				Element el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
				Element el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
				Element el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
				Element el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
				Element el5 = new BemElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
				Element el6 = new BemElement(); el6.setLabel("E6"); el6.addNode(n11); el6.addNode(n1); el6.addNode(n12); model.add(el6);

				// ------------------------------------

				Element cell1 = new BemCell2D8Nodes(); cell1.setLabel("C1"); cell1.addNode(n9); cell1.addNode(n11); cell1.addNode(n5); cell1.addNode(n7); cell1.addNode(n10); cell1.addNode(ni1); cell1.addNode(n6); cell1.addNode(n8); model.add(cell1);
				Element cell2 = new BemCell2D8Nodes(); cell2.setLabel("C2"); cell2.addNode(n11); cell2.addNode(n1); cell2.addNode(n3); cell2.addNode(n5); cell2.addNode(n12); cell2.addNode(n2); cell2.addNode(n4); cell2.addNode(ni1); model.add(cell2);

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

					if (model.getElementsList().get(i) instanceof BemElement) { model.getElementsList().get(i).setShape(shapeL3); }
					if (model.getElementsList().get(i) instanceof BemCell2D8Nodes) { model.getElementsList().get(i).setShape(shapeQ8); }

					for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
						if (e == "E1") {
							HashMap<String, Object> hashtruefalse = new HashMap<String, Object>(); hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
							model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);
						} else if (e == "E4") {
							HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>(); hashfalsetrue.put(ElementNode.LIBERATIONS, bpvfalsetrue);	
							model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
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

				DoublePointValues dpvn9 = new DoublePointValues(); dpvn9.addPointValue(0); dpvn9.addPointValue(1000);
				DoublePointValues dpvn10 = new DoublePointValues(); dpvn10.addPointValue(382.68343236509); dpvn10.addPointValue(923.879532511287);
				DoublePointValues dpvn11 = new DoublePointValues(); dpvn11.addPointValue(707.106781186547); dpvn11.addPointValue(707.106781186548);
				DoublePointValues dpvn12 = new DoublePointValues(); dpvn12.addPointValue(923.879532511287); dpvn12.addPointValue(382.68343236509);
				DoublePointValues dpvn1 = new DoublePointValues(); dpvn1.addPointValue(1000); dpvn1.addPointValue(6.1257422745431E-14);

				// ------------------------------------	

				ElementLoad elmLoad5 = new ElementLineLoad();
				PointLoad ptLoade5n9 = new PointLoad(); ptLoade5n9.setLoad(dpvn9); elmLoad5.add(ptLoade5n9);
				PointLoad ptLoade5n11 = new PointLoad(); ptLoade5n11.setLoad(dpvn11); elmLoad5.add(ptLoade5n11);
				PointLoad ptLoade5n10 = new PointLoad(); ptLoade5n10.setLoad(dpvn10); elmLoad5.add(ptLoade5n10);
				elmLoad5.initShape();
				load.addLineLoad(el5, elmLoad5);

				ElementLoad elmLoad6 = new ElementLineLoad();
				PointLoad ptLoade6n11 = new PointLoad(); ptLoade6n11.setLoad(dpvn11); elmLoad6.add(ptLoade6n11);
				PointLoad ptLoade6n1 = new PointLoad(); ptLoade6n1.setLoad(dpvn1); elmLoad6.add(ptLoade6n1);
				PointLoad ptLoade6n12 = new PointLoad(); ptLoade6n12.setLoad(dpvn12); elmLoad6.add(ptLoade6n12);
				elmLoad6.initShape();
				load.addLineLoad(el6, elmLoad6);
				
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

	/** Assembler Test - Quadratic Elements - Solution.
	 * @throws Exception */
	public void testAssembleQuadraticSol() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 1:");
		System.out.println("------------------");

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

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

		assertEquals("error", 1, v.getElement(0) / 0.0498835, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 0.0498835, 1e-3);

	}

	/** Assembler Test - Quadratic Elements - Solution with PreStress Case1.
	 * @throws Exception */
	public void testAssembleQuadraticSolPreStress1() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 2:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 0.0);
		vResidualDualInternalVariables.setElement(1, 0.0);
		vResidualDualInternalVariables.setElement(2, 10000.0);

		((BemNode) model.getNode("Ni1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables);

		//-------------------------------

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		IVector v = assembler.getXu();

		assertEquals("error", 1, v.getElement(1) / 1307.63 , 1e-3);
		assertEquals("error", 1, v.getElement(3) / -1646.02, 1e-3);
		assertEquals("error", 1, v.getElement(5) / -757.717, 1e-3);

		assertEquals("error", 1, v.getElement(12) / -757.717, 1e-3);
		assertEquals("error", 1, v.getElement(14) / -1646.02, 1e-3);
		assertEquals("error", 1, v.getElement(16) / 1307.63 , 1e-3);

		assertEquals("error", 1, v.getElement(0) / -0.0754769, 5e-4);
		assertEquals("error", 1, v.getElement(2) / -0.0999796, 5e-4);
		assertEquals("error", 1, v.getElement(4) / -0.125782 , 5e-4);
		assertEquals("error", 1, v.getElement(6) / -0.0443677, 5e-4);
		assertEquals("error", 1, v.getElement(7) / 0.0380521 , 5e-4);
		assertEquals("error", 1, v.getElement(8) / 0.0741123 , 5e-4);

		assertEquals("error", 1, v.getElement(9) / 0.0741123,  5e-4);
		assertEquals("error", 1, v.getElement(10) / 0.0380521 , 5e-4);
		assertEquals("error", 1, v.getElement(11) / -0.0443677, 5e-4);
		assertEquals("error", 1, v.getElement(13) / -0.125782 , 5e-4);
		assertEquals("error", 1, v.getElement(15) / -0.0999796, 5e-4);
		assertEquals("error", 1, v.getElement(17) / -0.0754769, 5e-4);

		assertEquals("error", 1, v.getElement(18) / -0.0116164, 5e-4);
		assertEquals("error", 1, v.getElement(19) / -0.064641 , 5e-4);
		assertEquals("error", 1, v.getElement(20) / -0.0425241, 5e-4);
		assertEquals("error", 1, v.getElement(21) / -0.0425241, 5e-4);
		assertEquals("error", 1, v.getElement(22) / -0.064641 , 5e-4);
		assertEquals("error", 1, v.getElement(23) / -0.0116164, 5e-4);

		v = assembler.getNu();

		assertEquals("error", 1, v.getElement(0) / 0.0103378, 1e-3);
		assertEquals("error", 1, v.getElement(1) / 0.0103378, 1e-3);

	}

	/** Assembler Test - Quadratic Elements - Solution with PreStress Case2.
	 * @throws Exception */
	public void testAssembleQuadraticSolPreStress2() throws Exception {
		
		System.out.println("------------------");
		System.out.println("TESTE 3:");
		System.out.println("------------------");

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		

		IVector vResidualDualInternalVariables1 = new IVector(iDIV);		
		vResidualDualInternalVariables1.setElement(0, 5000.0);
		vResidualDualInternalVariables1.setElement(1, 0.0);
		vResidualDualInternalVariables1.setElement(2, 0.0);

		((BemNode) model.getNode("N1")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N2")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N3")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N4")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);		
		vResidualDualInternalVariables2.setElement(0, 0.0);
		vResidualDualInternalVariables2.setElement(1, 5000.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((BemNode) model.getNode("N6")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N7")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N8")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N9")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("RESIDUALSTRESSES", vResidualDualInternalVariables2);

		//-------------------------------

		solveAssembler(assembler);
		
		BEMTestsAuxiliaryClass.plotDTSSENF(model);
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		IVector v = assembler.getXu();

		assertEquals("error", 1, v.getElement(1) / -417.588, 5e-3);
		assertEquals("error", 1, v.getElement(3) / -904.49 , 5e-3);
		assertEquals("error", 1, v.getElement(5) / -1908.61, 5e-3);

		assertEquals("error", 1, v.getElement(12) / -1908.61, 5e-3);
		assertEquals("error", 1, v.getElement(14) / -904.49 , 5e-3);
		assertEquals("error", 1, v.getElement(16) / -417.588, 5e-3);

		assertEquals("error", 1, v.getElement(0) / -0.0150606, 1e-3);
		assertEquals("error", 1, v.getElement(2) / 0.083354  , 1e-3);
		assertEquals("error", 1, v.getElement(4) / 0.18939   , 1e-3);
		assertEquals("error", 1, v.getElement(6) / 0.105227  , 1e-3);
		assertEquals("error", 1, v.getElement(7) / -0.0284694, 1e-3);
		assertEquals("error", 1, v.getElement(8) / -0.0514427, 1e-3);

		assertEquals("error", 1, v.getElement(9) / -0.0514427, 1e-3);
		assertEquals("error", 1, v.getElement(10) / -0.0284694, 1e-3);
		assertEquals("error", 1, v.getElement(11) / 0.105227  , 1e-3);
		assertEquals("error", 1, v.getElement(13) / 0.18939   , 1e-3);
		assertEquals("error", 1, v.getElement(15) / 0.083354  , 1e-3);
		assertEquals("error", 1, v.getElement(17) / -0.0150606, 1e-3);

		assertEquals("error", 1, v.getElement(18) / -0.0183603, 1e-3);
		assertEquals("error", 1, v.getElement(19) / -0.0376361, 1e-3);
		assertEquals("error", 1, v.getElement(20) / -0.0354903, 1e-3);
		assertEquals("error", 1, v.getElement(21) / -0.0354903, 1e-3);
		assertEquals("error", 1, v.getElement(22) / -0.0376361, 1e-3);
		assertEquals("error", 1, v.getElement(23) / -0.0183603, 1e-3);

		v = assembler.getNu();

		assertEquals("error", 1, v.getElement(0) / -0.039614, 1e-3);
		assertEquals("error", 1, v.getElement(1) / -0.039614, 1e-3);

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