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

import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneHeatTransfer;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.fundamentalSolution.Potential2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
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
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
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

/** A test of the solution class SteadyState with: BemAssembler + SelfRegBemProblemDriver + Potential2D.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2011
 */

public class SteadyStateBem2DPotentialQuadraticTest extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	private Solution solution = new SteadyState();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(5.0, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(10.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(15.0, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(20.0, 0.0)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(20.0, 5.0)); n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(15.0, 10.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(10.0, 10.0)); n9.setLabel("N9");
		BemNode n10 = new BemNode(new IPoint3d(5.0, 10.0)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(0.0, 10.0)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(0.0, 5.0)); n12.setLabel("N12");

		// INTERNAL NODES
		BemNode n13 = new BemNode(new IPoint3d(5.0, 5.0)); n13.setLabel("N13");		
		BemNode n14 = new BemNode(new IPoint3d(10.0, 5.0)); n14.setLabel("N14");		
		BemNode n15 = new BemNode(new IPoint3d(15.0, 5.0)); n15.setLabel("N15");
		BemNode n16 = new BemNode(new IPoint3d(15.0, 2.5)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(15.0, 7.5)); n17.setLabel("N17");
		BemNode n18 = new BemNode(new IPoint3d(15.0, 8.75)); n18.setLabel("N18");
		BemNode n19 = new BemNode(new IPoint3d(15.0, 9.375)); n19.setLabel("N19");
		BemNode n20 = new BemNode(new IPoint3d(15.0, 9.6875)); n20.setLabel("N20");
		BemNode n21 = new BemNode(new IPoint3d(15.0, 9.84375)); n21.setLabel("N21");
		BemNode n22 = new BemNode(new IPoint3d(15.0, 9.921875)); n22.setLabel("N22");
		BemNode n23 = new BemNode(new IPoint3d(15.0, 9.9609375)); n23.setLabel("N23");

		BooleanPointValues bpvINTERNALtrue = new BooleanPointValues();
		bpvINTERNALtrue.addPointValue(true);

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

		// ------------------------------------

		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true);

		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n11.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n12.setNodeValues(Node.RESTRAINTS, bpvtrue);

		BooleanPointValues bpvfalse = new BooleanPointValues();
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

		// ------------------------------------	

		AnalysisModel analysisModel = new BemPlaneHeatTransfer();
		Shape shape = new L3type2();

		Material m = new LinearElasticIsotropic();		
		double dC = 1;
		m.setMaterialValues(Material.CONDUCTIVITY, dC);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);
		quadraticModel.add(m);
		quadraticModel.add(new LinearElasticConstModel());

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n11);
		el6.addNode(n1);
		el6.addNode(n12);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Potential2D());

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

		quadraticModel.add(el1);
		quadraticModel.add(el2);
		quadraticModel.add(el3);
		quadraticModel.add(el4);
		quadraticModel.add(el5);
		quadraticModel.add(el6);

		quadraticModel.setGlobalAnalysisModel(analysisModel);
		quadraticModel.setProblemDriver(problemDriver);

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(5.0);

		ElementLoad elmLoad3 = new ElementLineLoad();

		PointLoad ptLoade3n5 = new PointLoad();
		ptLoade3n5.setLoad(dpv);
		elmLoad3.add(ptLoade3n5);

		PointLoad ptLoad5n7 = new PointLoad();
		ptLoad5n7.setLoad(dpv);
		elmLoad3.add(ptLoad5n7);

		PointLoad ptLoad5n6 = new PointLoad();		
		ptLoad5n6.setLoad(dpv);
		elmLoad3.add(ptLoad5n6);	

		elmLoad3.initShape();
		load.addLineLoad(el3, elmLoad3);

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

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);			
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 5) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);		
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}

		// ------------------------------------

		assembler.setModel(quadraticModel);
		
		solution.setAssembler(assembler);
		
		solution.setLoadCombination(loadComb);		
		
		try {						
			solution.execute();
		} catch (Exception e) {	}	

	}

	/** Test - Quadratic Elements - Solution.
	 * @throws Exception   */
	public void testAssembleQuadraticSol() throws Exception {

		IVector v = assembler.getXu();

		assertEquals("error", -5, v.getElement(0), 1e-7);
		assertEquals("error", 25, v.getElement(1), 1e-7);		
		assertEquals("error", 50, v.getElement(2), 1e-7);
		assertEquals("error", 75, v.getElement(3), 1e-7);
		assertEquals("error", 100, v.getElement(4), 1e-7);
		assertEquals("error", 100, v.getElement(5), 1e-7);
		assertEquals("error", 100, v.getElement(6), 1e-7);
		assertEquals("error", 75, v.getElement(7), 1e-7);
		assertEquals("error", 50, v.getElement(8), 1e-7);
		assertEquals("error", 25, v.getElement(9), 1e-7);
		assertEquals("error", -5, v.getElement(10), 1e-7);
		assertEquals("error", -5, v.getElement(11), 1e-7);

	}
	
	/** Test - Quadratic Elements - Solution for internal points.
	 * @throws Exception   */
	public void testAssembleLinearIntSol() throws Exception {

		IVector v = assembler.getNu();

		assertEquals("error", 25, v.getElement(0), 1e-5);
		assertEquals("error", 50, v.getElement(1), 1e-5);		
		assertEquals("error", 75, v.getElement(2), 1e-5);
		assertEquals("error", 75, v.getElement(3), 1e-5);
		assertEquals("error", 75, v.getElement(4), 1e-5);
		assertEquals("error", 75, v.getElement(5), 1e-5);
		assertEquals("error", 75, v.getElement(6), 1e-5);
		assertEquals("error", 75, v.getElement(7), 1e-5);
		assertEquals("error", 75, v.getElement(8), 1e-5);
		assertEquals("error", 75, v.getElement(9), 1e-5);
		assertEquals("error", 75, v.getElement(10), 1e-5);
		
	}

}
