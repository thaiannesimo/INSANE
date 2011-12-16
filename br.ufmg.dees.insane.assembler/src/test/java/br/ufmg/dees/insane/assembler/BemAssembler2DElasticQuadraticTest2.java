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

public class BemAssembler2DElasticQuadraticTest2 extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(10.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(12.5, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(15.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(17.5, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(20.0, 0.0)); n5.setLabel("N5");

		BemNode n6 = new BemNode(new IPoint3d(19.615705608, 3.901806440)); n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(18.477590650, 7.653668647)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(16.629392246, 11.111404660)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(14.142135624, 14.142135624)); n9.setLabel("N9");
		BemNode n10 = new BemNode(new IPoint3d(11.111404660, 16.629392246)); n10.setLabel("N10");		
		BemNode n11 = new BemNode(new IPoint3d(7.653668647, 18.477590650)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(3.901806440, 19.615705608)); n12.setLabel("N12");

		BemNode n13 = new BemNode(new IPoint3d(0.0, 20.0)); n13.setLabel("N13");
		BemNode n14 = new BemNode(new IPoint3d(0.0, 17.5)); n14.setLabel("N14");
		BemNode n15 = new BemNode(new IPoint3d(0.0, 15.0)); n15.setLabel("N15");
		BemNode n16 = new BemNode(new IPoint3d(0.0, 12.5)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(0.0, 10.0)); n17.setLabel("N17");

		BemNode n18 = new BemNode(new IPoint3d(1.950903220, 9.807852804)); n18.setLabel("N18");
		BemNode n19 = new BemNode(new IPoint3d(3.826834324, 9.238795325)); n19.setLabel("N19");
		BemNode n20 = new BemNode(new IPoint3d(5.555702330, 8.314696123)); n20.setLabel("N20");
		BemNode n21 = new BemNode(new IPoint3d(7.071067812, 7.071067812)); n21.setLabel("N21");
		BemNode n22 = new BemNode(new IPoint3d(8.314696123, 5.555702330)); n22.setLabel("N22");
		BemNode n23 = new BemNode(new IPoint3d(9.238795325, 3.826834324)); n23.setLabel("N23");
		BemNode n24 = new BemNode(new IPoint3d(9.807852804, 1.950903220)); n24.setLabel("N24");

		// ------------------------------------

		BooleanPointValues bpvfalsetrue = new BooleanPointValues();
		bpvfalsetrue.addPointValue(false); // x direction
		bpvfalsetrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);

		BooleanPointValues bpvfalsefalse = new BooleanPointValues();
		bpvfalsefalse.addPointValue(false);
		bpvfalsefalse.addPointValue(false);

		n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n9.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		BooleanPointValues bpvtruefalse = new BooleanPointValues();
		bpvtruefalse.addPointValue(true); // x direction
		bpvtruefalse.addPointValue(false); // y direction

		n13.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n14.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n15.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n16.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n17.setNodeValues(Node.RESTRAINTS, bpvtruefalse);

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
		el6.addNode(n13);
		el6.addNode(n12);

		Element el7 = new BemElement();
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.addNode(n13);
		el7.addNode(n15);
		el7.addNode(n14);

		Element el8 = new BemElement();
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.addNode(n15);
		el8.addNode(n17);
		el8.addNode(n16);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shape);
		el9.addNode(n17);
		el9.addNode(n19);
		el9.addNode(n18);

		Element el10 = new BemElement();
		el10.setLabel("E10");
		el10.setShape(shape);
		el10.addNode(n19);
		el10.addNode(n21);
		el10.addNode(n20);

		Element el11 = new BemElement();
		el11.setLabel("E11");
		el11.setShape(shape);
		el11.addNode(n21);
		el11.addNode(n23);
		el11.addNode(n22);

		Element el12 = new BemElement();
		el12.setLabel("E12");
		el12.setShape(shape);
		el12.addNode(n23);
		el12.addNode(n1);
		el12.addNode(n24);		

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
		quadraticModel.add(n24);

		quadraticModel.add(el1);
		quadraticModel.add(el2);
		quadraticModel.add(el3);
		quadraticModel.add(el4);
		quadraticModel.add(el5);
		quadraticModel.add(el6);
		quadraticModel.add(el7);
		quadraticModel.add(el8);
		quadraticModel.add(el9);
		quadraticModel.add(el10);
		quadraticModel.add(el11);
		quadraticModel.add(el12);

		// ------------------------------------

		for (int i = 0; i < 12; i++) {			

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

		DoublePointValues dpvn17 = new DoublePointValues();
		dpvn17.addPointValue(0.0);
		dpvn17.addPointValue(1000.0);

		DoublePointValues dpvn18 = new DoublePointValues();
		dpvn18.addPointValue(195.090322);
		dpvn18.addPointValue(980.785280);

		DoublePointValues dpvn19 = new DoublePointValues();
		dpvn19.addPointValue(382.683432);
		dpvn19.addPointValue(923.879533);

		DoublePointValues dpvn20 = new DoublePointValues();
		dpvn20.addPointValue(555.570233);
		dpvn20.addPointValue(831.469612);

		DoublePointValues dpvn21 = new DoublePointValues();
		dpvn21.addPointValue(707.106781);
		dpvn21.addPointValue(707.106781);

		DoublePointValues dpvn22 = new DoublePointValues();
		dpvn22.addPointValue(831.469612);
		dpvn22.addPointValue(555.570233);

		DoublePointValues dpvn23 = new DoublePointValues();
		dpvn23.addPointValue(923.879533);
		dpvn23.addPointValue(382.683432);

		DoublePointValues dpvn24 = new DoublePointValues();
		dpvn24.addPointValue(980.785280);
		dpvn24.addPointValue(195.090322);

		DoublePointValues dpvn1 = new DoublePointValues();
		dpvn1.addPointValue(1000.0);
		dpvn1.addPointValue(0.0);

		// ------------------------------------	

		ElementLoad elmLoad9 = new ElementLineLoad();

		PointLoad ptLoade9n17 = new PointLoad();
		ptLoade9n17.setLoad(dpvn17); elmLoad9.add(ptLoade9n17);

		PointLoad ptLoad9n19 = new PointLoad();
		ptLoad9n19.setLoad(dpvn19);	elmLoad9.add(ptLoad9n19);

		PointLoad ptLoad9n18 = new PointLoad();		
		ptLoad9n18.setLoad(dpvn18);	elmLoad9.add(ptLoad9n18);	

		elmLoad9.initShape();
		load.addLineLoad(el9, elmLoad9);

		// ------------------------------------	

		ElementLoad elmLoad10 = new ElementLineLoad();

		PointLoad ptLoade10n19 = new PointLoad();
		ptLoade10n19.setLoad(dpvn19); elmLoad10.add(ptLoade10n19);

		PointLoad ptLoad10n21 = new PointLoad();
		ptLoad10n21.setLoad(dpvn21); elmLoad10.add(ptLoad10n21);

		PointLoad ptLoad10n20 = new PointLoad();		
		ptLoad10n20.setLoad(dpvn20); elmLoad10.add(ptLoad10n20);	

		elmLoad10.initShape();
		load.addLineLoad(el10, elmLoad10);

		// ------------------------------------

		ElementLoad elmLoad11 = new ElementLineLoad();

		PointLoad ptLoade11n21 = new PointLoad();
		ptLoade11n21.setLoad(dpvn21); elmLoad11.add(ptLoade11n21);

		PointLoad ptLoad11n23 = new PointLoad();
		ptLoad11n23.setLoad(dpvn23); elmLoad11.add(ptLoad11n23);

		PointLoad ptLoad11n22 = new PointLoad();		
		ptLoad11n22.setLoad(dpvn22); elmLoad11.add(ptLoad11n22);	

		elmLoad11.initShape();
		load.addLineLoad(el11, elmLoad11);

		// ------------------------------------

		ElementLoad elmLoad12 = new ElementLineLoad();

		PointLoad ptLoade12n23 = new PointLoad();
		ptLoade12n23.setLoad(dpvn23); elmLoad12.add(ptLoade12n23);

		PointLoad ptLoad12n1 = new PointLoad();
		ptLoad12n1.setLoad(dpvn1); elmLoad12.add(ptLoad12n1);

		PointLoad ptLoad12n24 = new PointLoad();		
		ptLoad12n24.setLoad(dpvn24); elmLoad12.add(ptLoad12n24);	

		elmLoad12.initShape();
		load.addLineLoad(el12, elmLoad12);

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

		for (int i = 0; i < 12; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0
						|| i == 1) {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>();
					hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);					
				}

				if (i == 2 || i == 3 || i == 4 || i == 5
						|| i == 8 || i == 9 || i == 10 || i == 11) {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>();
					hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}

				if (i == 6
						|| i == 7) {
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

		assertEquals("error", -1639.86, v.getElement(1), 1e-0);
		assertEquals("error", -919.504, v.getElement(5), 1e-0);
		assertEquals("error", -1193.2, v.getElement(3), 1e-0);
		assertEquals("error", -663.906, v.getElement(9), 1e-0);
		assertEquals("error", -770.948, v.getElement(7), 1e-0);

		assertEquals("error", -663.906, v.getElement(24), 1e-0);
		assertEquals("error", -919.504, v.getElement(28), 1e-0);
		assertEquals("error", -770.948, v.getElement(26), 1e-0);
		assertEquals("error", -1639.86, v.getElement(32), 1e-0);
		assertEquals("error", -1193.2, v.getElement(30), 1e-0);

		assertEquals("error", 0.0953342, v.getElement(0), 1e-5);
		assertEquals("error", 0.0801733, v.getElement(2), 1e-5);
		assertEquals("error", 0.0707817, v.getElement(4), 1e-5);
		assertEquals("error", 0.0646927, v.getElement(6), 1e-5);
		assertEquals("error", 0.0606696, v.getElement(8), 1e-5);

		assertEquals("error",  0.0594983, v.getElement(10), 1e-5);
		assertEquals("error", 0.0118426, v.getElement(11), 1e-5);
		assertEquals("error", 0.0560413, v.getElement(12), 1e-5);
		assertEquals("error", 0.0232182, v.getElement(13), 1e-5);
		assertEquals("error", 0.0504343, v.getElement(14), 1e-5);
		assertEquals("error", 0.0337022, v.getElement(15), 1e-5);
		assertEquals("error", 0.04289, v.getElement(16), 1e-5);		
		assertEquals("error", 0.04289, v.getElement(17), 1e-5);
		assertEquals("error", 0.0337022, v.getElement(18), 1e-5);
		assertEquals("error", 0.0504343, v.getElement(19), 1e-5);
		assertEquals("error", 0.0232182, v.getElement(20), 1e-5);
		assertEquals("error", 0.0560413, v.getElement(21), 1e-5);
		assertEquals("error", 0.0118426, v.getElement(22), 1e-5);
		assertEquals("error", 0.0594983, v.getElement(23), 1e-5);

		assertEquals("error",  0.0606696, v.getElement(25), 1e-5);
		assertEquals("error", 0.0646927, v.getElement(27), 1e-5);
		assertEquals("error", 0.0707817, v.getElement(29), 1e-5);
		assertEquals("error", 0.0801733, v.getElement(31), 1e-5);
		assertEquals("error", 0.0953342, v.getElement(33), 1e-5);		  

		assertEquals("error", 0.018567, v.getElement(34), 1e-5);
		assertEquals("error", 0.0935207, v.getElement(35), 1e-5);
		assertEquals("error", 0.0364637, v.getElement(36), 1e-5);
		assertEquals("error", 0.0880722, v.getElement(37), 1e-5);
		assertEquals("error", 0.0529493, v.getElement(38), 1e-5);
		assertEquals("error", 0.0792566, v.getElement(39), 1e-5);
		assertEquals("error", 0.067398, v.getElement(40), 1e-5);		
		assertEquals("error", 0.067398, v.getElement(41), 1e-5);
		assertEquals("error", 0.0792566, v.getElement(42), 1e-5);
		assertEquals("error", 0.0529493, v.getElement(43), 1e-5);
		assertEquals("error", 0.0880722, v.getElement(44), 1e-5);
		assertEquals("error", 0.0364637, v.getElement(45), 1e-5);
		assertEquals("error", 0.0935207, v.getElement(46), 1e-5);
		assertEquals("error", 0.018567, v.getElement(47), 1e-5);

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
