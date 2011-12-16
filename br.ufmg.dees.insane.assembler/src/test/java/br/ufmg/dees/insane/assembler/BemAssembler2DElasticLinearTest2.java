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
import java.util.ListIterator;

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

/** A test of the class BemAssembler. Check the matrices CuuXu + CupXp = Np + Ep.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since July 2011
 */

public class BemAssembler2DElasticLinearTest2 extends TestCase {

	private BemModel linearModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(2.5, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(5.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(7.5, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(10.0, 0.0)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(15.0, 0.0)); n6.setLabel("N6");
		
		BemNode n7 = new BemNode(new IPoint3d(20.0, 0.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(20.0, 5.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(20.0, 10.0)); n9.setLabel("N9");
		
		BemNode n10 = new BemNode(new IPoint3d(15.0, 10.0)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(10.0, 10.0)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(7.5, 10.0)); n12.setLabel("N12");
		BemNode n13 = new BemNode(new IPoint3d(5.0, 10.0)); n13.setLabel("N13");
		BemNode n14 = new BemNode(new IPoint3d(2.5, 10.0)); n14.setLabel("N14");
		BemNode n15 = new BemNode(new IPoint3d(0.0, 10.0)); n15.setLabel("N15");
		
		BemNode n16 = new BemNode(new IPoint3d(0.0, 7.5)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(0.0, 5.0)); n17.setLabel("N17");
		BemNode n18 = new BemNode(new IPoint3d(0.0, 2.5)); n18.setLabel("N18");
		

		// ------------------------------------

		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true); // x direction
		bpvtrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n15.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n16.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n17.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n18.setNodeValues(Node.RESTRAINTS, bpvtrue);

		BooleanPointValues bpvfalse = new BooleanPointValues();
		bpvfalse.addPointValue(false);
		bpvfalse.addPointValue(false);

		n2.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n7.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n8.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n9.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n10.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n11.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n12.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n13.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n14.setNodeValues(Node.RESTRAINTS, bpvfalse);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		AnalysisModel am = new BemPlaneStrain();

		Shape shape = new L2();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();		
		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);				

		linearModel.add(m);
		linearModel.add(cm);
		linearModel.add(shape);
		linearModel.setGlobalAnalysisModel(am);
		linearModel.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.addNode(n4);
		el4.addNode(n5);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.addNode(n5);
		el5.addNode(n6);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.addNode(n6);
		el6.addNode(n7);

		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.addNode(n7);
		el7.addNode(n8);

		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.addNode(n8);
		el8.addNode(n9);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shape);
		el9.addNode(n9);
		el9.addNode(n10);
		
		Element el10 = new BemElement();
		el10.setLabel("E10");
		el10.setShape(shape);
		el10.addNode(n10);
		el10.addNode(n11);

		Element el11 = new BemElement();
		el11.setLabel("E11");
		el11.setShape(shape);
		el11.addNode(n11);
		el11.addNode(n12);

		Element el12 = new BemElement();	
		el12.setLabel("E12");
		el12.setShape(shape);
		el12.addNode(n12);
		el12.addNode(n13);

		Element el13 = new BemElement();	
		el13.setLabel("E13");
		el13.setShape(shape);
		el13.addNode(n13);
		el13.addNode(n14);

		Element el14 = new BemElement();
		el14.setLabel("E14");
		el14.setShape(shape);
		el14.addNode(n14);
		el14.addNode(n15);

		Element el15 = new BemElement();	
		el15.setLabel("E15");
		el15.setShape(shape);
		el15.addNode(n15);
		el15.addNode(n16);

		Element el16 = new BemElement();	
		el16.setLabel("E16");
		el16.setShape(shape);
		el16.addNode(n16);
		el16.addNode(n17);

		Element el17 = new BemElement();
		el17.setLabel("E17");
		el17.setShape(shape);
		el17.addNode(n17);
		el17.addNode(n18);
		
		Element el18 = new BemElement();
		el18.setLabel("E18");
		el18.setShape(shape);
		el18.addNode(n18);
		el18.addNode(n1);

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
		linearModel.add(n10);
		linearModel.add(n11);
		linearModel.add(n12);
		linearModel.add(n13);
		linearModel.add(n14);
		linearModel.add(n15);
		linearModel.add(n16);
		linearModel.add(n17);
		linearModel.add(n18);

		linearModel.add(el1);
		linearModel.add(el2);
		linearModel.add(el3);
		linearModel.add(el4);
		linearModel.add(el5);
		linearModel.add(el6);
		linearModel.add(el7);
		linearModel.add(el8);
		linearModel.add(el9);
		linearModel.add(el10);		
		linearModel.add(el11);
		linearModel.add(el12);
		linearModel.add(el13);
		linearModel.add(el14);
		linearModel.add(el15);
		linearModel.add(el16);
		linearModel.add(el17);
		linearModel.add(el18);		

		// ------------------------------------

		for (int i = 0; i < 18; i++) {			

			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			
			Representation rep = new Representation(cm, am);		
			rep.init();
			
			dgn.setRepresentation(rep);				

			linearModel.getElementsList().get(i).addDegeneration(dgn);
			linearModel.getElementsList().get(i).setAnalysisModel(am);

		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------		

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(20.0);
		dpv.addPointValue(0.0);

		ElementLoad elmLoad7 = new ElementLineLoad();

		PointLoad ptLoad71 = new PointLoad();
		ptLoad71.setLoad(dpv);
		elmLoad7.add(ptLoad71);

		PointLoad ptLoad72 = new PointLoad();
		ptLoad72.setLoad(dpv);
		elmLoad7.add(ptLoad72);		

		elmLoad7.initShape();
		load.addLineLoad(el7, elmLoad7);
		
		ElementLoad elmLoad8 = new ElementLineLoad();

		PointLoad ptLoad81 = new PointLoad();
		ptLoad81.setLoad(dpv);
		elmLoad8.add(ptLoad81);

		PointLoad ptLoad82 = new PointLoad();
		ptLoad82.setLoad(dpv);
		elmLoad8.add(ptLoad82);		

		elmLoad8.initShape();
		load.addLineLoad(el8, elmLoad8);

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

		for (int i = 0; i < 18; i++) {
			for (int j = 0; j < 2; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4 || i == 5 || i == 6 || i == 7 || i == 8 || i == 9 || i == 10 || i == 11 || i == 12 || i == 13) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);				
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 14 || i == 15 || i == 16 || i == 17) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);			
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}

		// ------------------------------------

		assembler.setModel(linearModel);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);

		assembler.assembleMatrices();	

	}

	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);
		IVector v = sel.getXVector();

		assembler.setXu(v);
		
		assertEquals("error", 0.054, v.getElement(12), 1e-3);
		assertEquals("error", 0.00342, v.getElement(13), 1e-5);				
		
		testPlotStressesAndENF(linearModel);	

	}
	
	/** Test - Print stresses and equivalent nodal forces.
	 * @param model Current BemModel
	 * @throws Exception */
	private void testPlotStressesAndENF(BemModel model) throws Exception {

		System.out.println("STRESSES: ");
		ListIterator<Node> nodeslist1 = model.getNodesList().listIterator();
		while (nodeslist1.hasNext()) {
			BemNode node = (BemNode) nodeslist1.next();			
			IVector nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");

			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalDualInternalVariables);			

		}

		System.out.println("EQUIVALENTNODALFORCES: ");
		IVector rF = new IVector(2);		
		ListIterator<Node> nodeslist2 = model.getNodesList().listIterator();
		while (nodeslist2.hasNext()) {
			BemNode node = (BemNode) nodeslist2.next();			
			IVector nodalEquivalentForces = (IVector) node.getDgn().getRepresentation().getPreviousVariables("EQUIVALENTNODALFORCES");

			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalEquivalentForces);

			rF.add(nodalEquivalentForces);
		}

		System.out.print("ResultantForce: ");
		System.out.println(rF);

	}


}
