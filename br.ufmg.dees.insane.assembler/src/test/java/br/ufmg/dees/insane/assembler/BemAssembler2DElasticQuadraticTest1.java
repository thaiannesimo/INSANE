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
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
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

public class BemAssembler2DElasticQuadraticTest1 extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(10.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(15.0, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(20.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(18.477590650, 7.653668647)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(14.142135624, 14.142135624)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(7.653668647, 18.47759065));	n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(0.0, 20.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(0.0, 15.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(0.0, 10.0)); n9.setLabel("N9");
		BemNode n10 = new BemNode(new IPoint3d(3.826834324, 9.238795325)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(7.071067812, 7.071067812)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(9.238795325, 3.826834324)); n12.setLabel("N12");

		// ------------------------------------

		BooleanPointValues bpvfalsetrue = new BooleanPointValues();
		bpvfalsetrue.addPointValue(false); // x direction
		bpvfalsetrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);

		BooleanPointValues bpvfalsefalse = new BooleanPointValues();
		bpvfalsefalse.addPointValue(false);
		bpvfalsefalse.addPointValue(false);

		n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		BooleanPointValues bpvtruefalse = new BooleanPointValues();
		bpvtruefalse.addPointValue(true); // x direction
		bpvtruefalse.addPointValue(false); // y direction

		n7.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n8.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n9.setNodeValues(Node.RESTRAINTS, bpvtruefalse);

		BooleanPointValues bpvtruetrue = new BooleanPointValues();
		bpvtruetrue.addPointValue(true); // x direction
		bpvtruetrue.addPointValue(true); // y direction

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		AnalysisModel am = new BemPlaneStrain();

		Shape shape = new L3type2();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();		
		m.setMaterialValues(Material.ELASTICITY, 200000.0);
		m.setMaterialValues(Material.POISSON, 0.3);				

		quadraticModel.add(m);
		quadraticModel.add(cm);
		quadraticModel.add(shape);
		quadraticModel.setGlobalAnalysisModel(am);
		quadraticModel.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.addNode(n11);
		el6.addNode(n1);
		el6.addNode(n12);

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

		quadraticModel.add(el1);
		quadraticModel.add(el2);
		quadraticModel.add(el3);
		quadraticModel.add(el4);
		quadraticModel.add(el5);
		quadraticModel.add(el6);

		// ------------------------------------

		for (int i = 0; i < 6; i++) {			

			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);

			Representation rep = new Representation(cm, am);		
			rep.init();

			dgn.setRepresentation(rep);				

			quadraticModel.getElementsList().get(i).addDegeneration(dgn);
			quadraticModel.getElementsList().get(i).setAnalysisModel(am);

		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvn9 = new DoublePointValues();
		dpvn9.addPointValue(0.0);
		dpvn9.addPointValue(1000.0);

		DoublePointValues dpvn10 = new DoublePointValues();
		dpvn10.addPointValue(382.683432);
		dpvn10.addPointValue(923.879533);

		DoublePointValues dpvn11 = new DoublePointValues();
		dpvn11.addPointValue(707.106781);
		dpvn11.addPointValue(707.106781);

		DoublePointValues dpvn12 = new DoublePointValues();
		dpvn12.addPointValue(923.879533);
		dpvn12.addPointValue(382.683432);

		DoublePointValues dpvn1 = new DoublePointValues();
		dpvn1.addPointValue(1000.0);
		dpvn1.addPointValue(0.0);

		// ------------------------------------	

		ElementLoad elmLoad5 = new ElementLineLoad();

		PointLoad ptLoade5n9 = new PointLoad();
		ptLoade5n9.setLoad(dpvn9);
		elmLoad5.add(ptLoade5n9);

		PointLoad ptLoad5n11 = new PointLoad();
		ptLoad5n11.setLoad(dpvn11);
		elmLoad5.add(ptLoad5n11);

		PointLoad ptLoad5n10 = new PointLoad();		
		ptLoad5n10.setLoad(dpvn10);
		elmLoad5.add(ptLoad5n10);	

		elmLoad5.initShape();
		load.addLineLoad(el5, elmLoad5);

		// ------------------------------------	

		ElementLoad elmLoad6 = new ElementLineLoad();

		PointLoad ptLoade6n11 = new PointLoad();
		ptLoade6n11.setLoad(dpvn11);
		elmLoad6.add(ptLoade6n11);

		PointLoad ptLoad6n1 = new PointLoad();
		ptLoad6n1.setLoad(dpvn1);
		elmLoad6.add(ptLoad6n1);

		PointLoad ptLoad6n12 = new PointLoad();
		ptLoad6n12.setLoad(dpvn12);
		elmLoad6.add(ptLoad6n12);	

		elmLoad6.initShape();
		load.addLineLoad(el6, elmLoad6);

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

		// hashtruefalse: traction prescribed only in the x direction.
		// hashtruetrue: traction prescribed in both directions.
		// hashfalsetrue: traction prescribed only in the y direction.

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0) {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>();
					hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);					
				}

				if (i == 1 || i == 2 || i == 4 || i == 5) {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>();
					hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}

				if (i == 3) {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>();
					hashfalsetrue.put(ElementNode.LIBERATIONS, bpvfalsetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
				}						
			}
		}

		// ------------------------------------

		assembler.setModel(quadraticModel);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);

		assembler.assembleMatrices();

	}

	/** Assembler Test - Quadratic Elements Matrix R.
	 * @throws Exception   */
	public void testAssembleQuadraticR() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector xp = assembler.getXp();

		IVector v = new IVector(cup.getNumRow());		
		v.mul(cup, xp);
		v.negate();

		assertEquals("error", -0.0202303, v.getElement(0), 1e-5);
		assertEquals("error", -0.0248851, v.getElement(1), 1e-6);
		assertEquals("error", -0.0264539, v.getElement(2), 1e-6);
		assertEquals("error", -0.0334656, v.getElement(3), 1e-6);
		assertEquals("error", -0.0306959, v.getElement(4), 1e-6);
		assertEquals("error", -0.0380918, v.getElement(5), 1e-6);

		assertEquals("error", -0.0257671, v.getElement(6), 1e-6);
		assertEquals("error", -0.0326134, v.getElement(7), 1e-6);
		assertEquals("error", -0.0269164, v.getElement(8), 1e-6);
		assertEquals("error", -0.0269164, v.getElement(9), 1e-6);
		assertEquals("error", -0.0326134, v.getElement(10), 1e-6);
		assertEquals("error", -0.0257671, v.getElement(11), 1e-6);	

		assertEquals("error", -0.0380918, v.getElement(12), 1e-6);
		assertEquals("error", -0.0306959, v.getElement(13), 1e-6);
		assertEquals("error", -0.0334656, v.getElement(14), 1e-6);
		assertEquals("error", -0.0264539, v.getElement(15), 1e-6);
		assertEquals("error", -0.0248851, v.getElement(16), 1e-6);
		assertEquals("error", -0.0202303, v.getElement(17), 1e-6);

		assertEquals("error", -0.0188311, v.getElement(18), 1e-6);
		assertEquals("error", -0.0120505, v.getElement(19), 1e-6);
		assertEquals("error", -0.013429, v.getElement(20), 1e-6);
		assertEquals("error", -0.013429, v.getElement(21), 1e-6);
		assertEquals("error", -0.0120505, v.getElement(22), 1e-6);
		assertEquals("error", -0.0188311, v.getElement(23), 1e-6);

	}

	/** Assembler Test - Quadratic Elements Matrix Cuu.
	 * @throws Exception   */
	public void testAssembleQuadraticCuu() throws Exception {

		IMatrix m = assembler.getCuu();

		assertEquals("error", -0.152755, m.getElement(0, 6), 1e-5);
		assertEquals("error", -0.0674665, m.getElement(1, 6), 1e-5);
		assertEquals("error", -0.132291, m.getElement(2, 6), 1e-4);
		assertEquals("error", -0.0480548, m.getElement(3, 6), 1e-4);
		assertEquals("error", -0.0141957, m.getElement(4, 6), 1e-5);
		assertEquals("error", 0.0997793, m.getElement(5, 6), 1e-5);

		assertEquals("error", 0.478945, m.getElement(6, 6), 1e-5);
		assertEquals("error", 0.0208273, m.getElement(7, 6), 1e-6);
		assertEquals("error", -0.0292524, m.getElement(8, 6), 1e-6);
		assertEquals("error", -0.0625378, m.getElement(9, 6), 1e-6);
		assertEquals("error", -0.0411295, m.getElement(10, 6), 1e-5);
		assertEquals("error", -0.00115675, m.getElement(11, 6), 1e-6);

		assertEquals("error", -0.0522909, m.getElement(12, 6), 1e-5);
		assertEquals("error", 0.00869826, m.getElement(13, 6), 1e-6);
		assertEquals("error", -0.0916824, m.getElement(14, 6), 1e-5);
		assertEquals("error", 0.0109379, m.getElement(15, 6), 1e-5);
		assertEquals("error", -0.129404, m.getElement(16, 6), 1e-5);
		assertEquals("error", -0.00155295, m.getElement(17, 6), 1e-5);	

		assertEquals("error", -0.16449, m.getElement(18, 6), 1e-4);
		assertEquals("error", -0.00622783, m.getElement(19, 6), 1e-4);
		assertEquals("error", -0.21563, m.getElement(20, 6), 1e-5);
		assertEquals("error", -0.0296027, m.getElement(21, 6), 1e-5);
		assertEquals("error", -0.222139, m.getElement(22, 6), 1e-5);
		assertEquals("error", -0.063739, m.getElement(23, 6), 1e-5);

		//--------

		assertEquals("error", -0.0924782, m.getElement(0, 7), 1e-5);
		assertEquals("error", -0.118561, m.getElement(1, 7), 1e-5);
		assertEquals("error",  -0.117458, m.getElement(2, 7), 1e-4);
		assertEquals("error", -0.191174, m.getElement(3, 7), 1e-4);
		assertEquals("error", -0.0775945, m.getElement(4, 7), 1e-5);
		assertEquals("error", -0.0664939, m.getElement(5, 7), 1e-5);

		assertEquals("error", 0.0208273, m.getElement(6, 7), 1e-5);
		assertEquals("error", 0.437291, m.getElement(7, 7), 1e-6);
		assertEquals("error", 0.114836, m.getElement(8, 7), 1e-6);
		assertEquals("error", -0.0514372, m.getElement(9, 7), 1e-6);
		assertEquals("error", 0.0590815, m.getElement(10, 7), 1e-5);
		assertEquals("error", -0.04121, m.getElement(11, 7), 1e-6);

		assertEquals("error", 0.044892, m.getElement(12, 7), 1e-5);
		assertEquals("error", -0.0301411, m.getElement(13, 7), 1e-6);
		assertEquals("error", 0.0446037, m.getElement(14, 7), 1e-5);
		assertEquals("error", -0.0292681, m.getElement(15, 7), 1e-5);
		assertEquals("error", 0.0235267, m.getElement(16, 7), 1e-5);
		assertEquals("error", -0.0264265, m.getElement(17, 7), 1e-5);

		assertEquals("error", 0.0237204, m.getElement(18, 7), 1e-4);
		assertEquals("error", -0.0354548, m.getElement(19, 7), 1e-4);
		assertEquals("error", -0.00459098, m.getElement(20, 7), 1e-5);
		assertEquals("error", -0.0556858, m.getElement(21, 7), 1e-5);
		assertEquals("error", -0.063739, m.getElement(22, 7), 1e-5);
		assertEquals("error", -0.0946614, m.getElement(23, 7), 1e-5);

		//--------

		assertEquals("error", 0.0, m.getElement(0, 3), 1e-5);
		assertEquals("error", 1.30282e-005, m.getElement(1, 3), 1e-8);
		assertEquals("error", 0.0, m.getElement(2, 3), 1e-4);
		assertEquals("error", 2.44828e-006, m.getElement(3, 3), 1e-9);
		assertEquals("error", 0.0, m.getElement(4, 3), 1e-5);
		assertEquals("error", 1.30282e-005, m.getElement(5, 3), 1e-8);

		assertEquals("error", -1.58911e-006, m.getElement(6, 3), 1e-9);
		assertEquals("error", 1.51101e-005, m.getElement(7, 3), 1e-8);
		assertEquals("error", 2.78064e-007, m.getElement(8, 3), 1e-9);
		assertEquals("error", 1.88169e-005, m.getElement(9, 3), 1e-6);
		assertEquals("error", 1.6408e-006, m.getElement(10, 3), 1e-6);
		assertEquals("error", 2.23243e-005, m.getElement(11, 3), 1e-6);

		assertEquals("error", 2.33504e-006, m.getElement(12, 3), 1e-9);
		assertEquals("error", 2.53896e-005, m.getElement(13, 3), 1e-8);
		assertEquals("error", 2.43486e-006, m.getElement(14, 3), 1e-9);
		assertEquals("error", 2.45973e-005, m.getElement(15, 3), 1e-8);
		assertEquals("error", 2.26362e-006, m.getElement(16, 3), 1e-9);
		assertEquals("error", 2.40608e-005, m.getElement(17, 3), 1e-8);

		assertEquals("error", 2.37978e-006, m.getElement(18, 3), 1e-9);
		assertEquals("error", 2.16294e-005, m.getElement(19, 3), 1e-8);
		assertEquals("error", 2.35231e-006, m.getElement(20, 3), 1e-9);
		assertEquals("error", 1.86484e-005, m.getElement(21, 3), 1e-8);
		assertEquals("error", 2.1495e-006, m.getElement(22, 3), 1e-9);
		assertEquals("error", 1.52312e-005, m.getElement(23, 3), 1e-8);

		//--------

		assertEquals("error", 0.0, m.getElement(0, 5), 1e-5);
		assertEquals("error", 5.47384e-006, m.getElement(1, 5), 1e-9);
		assertEquals("error", 0.0, m.getElement(2, 5), 1e-4);
		assertEquals("error", 2.82887e-006, m.getElement(3, 5), 1e-9);
		assertEquals("error", 0.0, m.getElement(4, 5), 1e-5);
		assertEquals("error", -1.17656e-006, m.getElement(5, 5), 1e-9);

		assertEquals("error", 1.53067e-007, m.getElement(6, 5), 1e-9);
		assertEquals("error", 3.09207e-006, m.getElement(7, 5), 1e-9);
		assertEquals("error", 4.60971e-007, m.getElement(8, 5), 1e-9);
		assertEquals("error", 4.9028e-006, m.getElement(9, 5), 1e-8);
		assertEquals("error", 5.93315e-007, m.getElement(10, 5), 1e-9);
		assertEquals("error", 6.00064e-006, m.getElement(11, 5), 1e-9);

		assertEquals("error", 6.28059e-007, m.getElement(12, 5), 1e-9);
		assertEquals("error", 6.79661e-006, m.getElement(13, 5), 1e-9);
		assertEquals("error", 6.01426e-007, m.getElement(14, 5), 1e-9);
		assertEquals("error", 6.70682e-006, m.getElement(15, 5), 1e-9);
		assertEquals("error", 4.94552e-007, m.getElement(16, 5), 1e-9);
		assertEquals("error", 6.67229e-006, m.getElement(17, 5), 1e-9);

		assertEquals("error", 5.41309e-007, m.getElement(18, 5), 1e-9);
		assertEquals("error", 6.21985e-006, m.getElement(19, 5), 1e-9);
		assertEquals("error", 5.42756e-007, m.getElement(20, 5), 1e-9);
		assertEquals("error", 5.74471e-006, m.getElement(21, 5), 1e-9);
		assertEquals("error", 4.04216e-007, m.getElement(22, 5), 1e-9);
		assertEquals("error", 5.42693e-006, m.getElement(23, 5), 1e-9);

	}

	/** Assembler Test - Quadratic Elements - Solution.
	 * @throws Exception   */
	public void testAssembleQuadraticSol() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);
		IVector v = sel.getXVector();	

		assertEquals("error", -1587.17, v.getElement(1), 1e-0);
		assertEquals("error", -659.669, v.getElement(5), 1e-0);
		assertEquals("error", -937.236, v.getElement(3), 1e-0);

		assertEquals("error", -659.669, v.getElement(12), 1e-0);
		assertEquals("error", -1587.17, v.getElement(16), 1e-0);
		assertEquals("error", -937.236, v.getElement(14), 1e-0);

		assertEquals("error", 0.0951755, v.getElement(0), 1e-5);
		assertEquals("error", 0.0706651, v.getElement(2), 1e-5);
		assertEquals("error", 0.0605898, v.getElement(4), 1e-5);
		assertEquals("error", 0.0559365, v.getElement(6), 1e-5);
		assertEquals("error", 0.0232322, v.getElement(7), 1e-5);
		assertEquals("error", 0.0427812, v.getElement(8), 1e-5);

		assertEquals("error", 0.0427812, v.getElement(9), 1e-5);
		assertEquals("error", 0.0232322, v.getElement(10), 1e-5);
		assertEquals("error", 0.0559365, v.getElement(11), 1e-5);
		assertEquals("error", 0.0605898, v.getElement(13), 1e-5);
		assertEquals("error", 0.0706651, v.getElement(15), 1e-5);
		assertEquals("error", 0.0951755, v.getElement(17), 1e-5);

		assertEquals("error", 0.0362758, v.getElement(18), 1e-5);
		assertEquals("error", 0.0880172, v.getElement(19), 1e-5);
		assertEquals("error", 0.0672186, v.getElement(20), 1e-5);
		assertEquals("error", 0.0672186, v.getElement(21), 1e-5);
		assertEquals("error", 0.0880172, v.getElement(22), 1e-5);
		assertEquals("error", 0.0362758, v.getElement(23), 1e-5);

		assembler.setXu(v);		

		testPlotStressesAndENF(quadraticModel);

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
