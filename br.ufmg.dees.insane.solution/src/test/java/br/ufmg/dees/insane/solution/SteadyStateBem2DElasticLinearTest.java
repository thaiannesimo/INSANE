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
import br.ufmg.dees.insane.analysisModel.Line_2D;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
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
 * @since August 2011
 */

public class SteadyStateBem2DElasticLinearTest extends TestCase {

	private BemModel linearModel = new BemModel();
	
	private BemAssembler assembler = new BemAssembler();
	
	private Solution solution = new SteadyState(); 
	
	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		Node n1 = new Node(new IPoint3d(0.0, 0.0));	n1.setLabel("N1");
		Node n2 = new Node(new IPoint3d(5.0, 0.0));	n2.setLabel("N2");
		Node n3 = new Node(new IPoint3d(10.0, 0.0)); n3.setLabel("N3");
		Node n4 = new Node(new IPoint3d(20.0, 0.0)); n4.setLabel("N4");
		Node n5 = new Node(new IPoint3d(20.0, 10.0)); n5.setLabel("N5");
		Node n6 = new Node(new IPoint3d(10.0, 10.0)); n6.setLabel("N6");
		Node n7 = new Node(new IPoint3d(5.0, 10.0)); n7.setLabel("N7");
		Node n8 = new Node(new IPoint3d(0.0, 10.0)); n8.setLabel("N8");
		Node n9 = new Node(new IPoint3d(0.0, 5.0)); n9.setLabel("N9");
		
		// INTERNAL NODES
		Node n10 = new Node(new IPoint3d(5.0, 5.0)); n10.setLabel("N10");		
		Node n11 = new Node(new IPoint3d(10.0, 5.0)); n11.setLabel("N11");		
		Node n12 = new Node(new IPoint3d(15.0, 5.0)); n12.setLabel("N12");
		Node n13 = new Node(new IPoint3d(15.0, 2.5)); n13.setLabel("N13");
		Node n14 = new Node(new IPoint3d(15.0, 7.5)); n14.setLabel("N14");
		
		BooleanPointValues bpvINTERNALtrue = new BooleanPointValues();
		bpvINTERNALtrue.addPointValue(true);
		
		n10.setNodeValues(Node.INTERNAL, bpvINTERNALtrue);
		n11.setNodeValues(Node.INTERNAL, bpvINTERNALtrue);
		n12.setNodeValues(Node.INTERNAL, bpvINTERNALtrue);
		n13.setNodeValues(Node.INTERNAL, bpvINTERNALtrue);
		n14.setNodeValues(Node.INTERNAL, bpvINTERNALtrue);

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
		
		AnalysisModel analysisModel = new Line_2D();
		Shape shape = new L2();

		Material m = new LinearElasticIsotropic();		
		double dE = 7000;
		double dNu = 0.2;
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n4);
		el4.addNode(n5);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n5);
		el5.addNode(n6);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n6);
		el6.addNode(n7);

		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.setAnalysisModel(analysisModel);
		el7.addDegeneration(dgn);
		el7.addNode(n7);
		el7.addNode(n8);

		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.setAnalysisModel(analysisModel);
		el8.addDegeneration(dgn);
		el8.addNode(n8);
		el8.addNode(n9);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shape);
		el9.setAnalysisModel(analysisModel);
		el9.addDegeneration(dgn);
		el9.addNode(n9);
		el9.addNode(n1);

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
		linearModel.add(n10);
		linearModel.add(n11);
		linearModel.add(n12);
		linearModel.add(n13);
		linearModel.add(n14);

		linearModel.add(el1);
		linearModel.add(el2);
		linearModel.add(el3);
		linearModel.add(el4);
		linearModel.add(el5);
		linearModel.add(el6);
		linearModel.add(el7);
		linearModel.add(el8);
		linearModel.add(el9);
		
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
		
		assembler.setLoading(loadCas, 0.0);		
		
		assembler.assembleMatrices();
		
		try {						
			solution.execute();
		} catch (Exception e) {	}		
	}
	
	/** Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {

		IVector v = assembler.getXu();

		assertEquals("error", -22.4093, v.getElement(14), 1e-2);
		assertEquals("error", 5.58836, v.getElement(15), 1e-3);
		assertEquals("error", -17.5203, v.getElement(16), 1e-2);
		assertEquals("error", 0, v.getElement(17), 1e-10);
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
		
	}
	
	/** Test - Linear Elements - Solution for internal points.
	 * @throws Exception   */
	public void testAssembleLinearIntSol() throws Exception {

		IVector v = assembler.getNu();

		assertEquals("error", 0.0129835, v.getElement(0), 1e-5);
		assertEquals("error", 0.0, v.getElement(1), 1e-10);		
		assertEquals("error", 0.026897, v.getElement(2), 1e-5);
		assertEquals("error", 0.0, v.getElement(3), 1e-10);
		assertEquals("error", 0.040652, v.getElement(4), 1e-5);
		assertEquals("error", 0.0, v.getElement(5), 1e-10);
		
		assertEquals("error", 0.0406855, v.getElement(6), 1e-4);
		assertEquals("error", 0.00171278, v.getElement(7), 1e-4);
		assertEquals("error", 0.0406855, v.getElement(8), 1e-4);
		assertEquals("error", -0.00171278, v.getElement(9), 1e-4);
		
	}


}
