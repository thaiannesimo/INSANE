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

public class BemAssembler2DElasticLinearTest1 extends TestCase {

	private BemModel linearModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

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
		el9.addNode(n1);	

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

		// ------------------------------------

		for (int i = 0; i < 9; i++) {			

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

		assembler.init();

		assembler.setLoading(loadCas, 0.0);

		assembler.assembleMatrices();	

	}

	/** Assembler Test - Linear Elements Matrix R.
	 * @throws Exception   */
	public void testAssembleLinearR() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector xp = assembler.getXp();

		IVector v = new IVector(cup.getNumRow());		
		v.mul(cup, xp);
		v.negate();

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

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);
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
		
		assembler.setXu(v);
		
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
