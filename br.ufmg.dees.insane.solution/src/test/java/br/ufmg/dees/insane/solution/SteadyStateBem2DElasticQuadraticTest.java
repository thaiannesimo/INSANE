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
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.assembler.BemAssembler;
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

public class SteadyStateBem2DElasticQuadraticTest extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	private Solution solution = new SteadyState();

	private Material m = new LinearElasticIsotropic();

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
		BemNode n16 = new BemNode(new IPoint3d(10.0, 2.5)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(10.0, 7.5)); n17.setLabel("N17");
		BemNode n18 = new BemNode(new IPoint3d(10.0, 8.75)); n18.setLabel("N18");
		BemNode n19 = new BemNode(new IPoint3d(10.0, 9.375)); n19.setLabel("N19");
		BemNode n20 = new BemNode(new IPoint3d(10.0, 9.6875)); n20.setLabel("N20");
		BemNode n21 = new BemNode(new IPoint3d(10.0, 9.84375)); n21.setLabel("N21");
		BemNode n22 = new BemNode(new IPoint3d(10.0, 9.921875)); n22.setLabel("N22");
		BemNode n23 = new BemNode(new IPoint3d(10.0, 9.9609375)); n23.setLabel("N23");

		BemNode n24 = new BemNode(new IPoint3d(5.0, 0.01)); n24.setLabel("N24");
		BemNode n25 = new BemNode(new IPoint3d(19.99, 0.01)); n25.setLabel("N25");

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
		n24.setInternal(true);
		n25.setInternal(true);

		// ------------------------------------

		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true); // x direction
		bpvtrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n11.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n12.setNodeValues(Node.RESTRAINTS, bpvtrue);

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

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		AnalysisModel am = new BemPlaneStrain();

		Shape shape = new L3type2();

		ConstitutiveModel cm = new LinearElasticConstModel();

		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);				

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
		quadraticModel.add(n25);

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

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(20.0);
		dpv.addPointValue(0.0);

		ElementLoad elmLoad3 = new ElementLineLoad();

		PointLoad ptLoad31 = new PointLoad();
		ptLoad31.setLoad(dpv);
		elmLoad3.add(ptLoad31);

		PointLoad ptLoad32 = new PointLoad();
		ptLoad32.setLoad(dpv);
		elmLoad3.add(ptLoad32);

		PointLoad ptLoad33 = new PointLoad();
		ptLoad33.setLoad(dpv);
		elmLoad3.add(ptLoad33);	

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
		} catch (Exception e) { }		
	}

	/** Test - Quadratic Elements - Solution for internal displacements
	 * (SELF-REG formulation needed, nodes very close to the boundary).
	 * @throws Exception   */
	public void testDisplacementSelfRegForm() throws Exception {

		IVector v = assembler.getNu();		

		assertEquals("error", 0.0129835, v.getElement(0), 1e-3);
		assertEquals("error", 0.026897, v.getElement(2), 1e-3);
		assertEquals("error", 0.040652, v.getElement(4), 1e-3);
		assertEquals("error", 0.0, v.getElement(1), 1e-7);
		assertEquals("error", 0.0, v.getElement(3), 1e-7);
		assertEquals("error", 0.0, v.getElement(5), 1e-7);		

		assertEquals("error", 0.0269429, v.getElement(6), 1e-3);
		assertEquals("error", 0.0017839, v.getElement(7), 1e-3);
		assertEquals("error", 0.0269429, v.getElement(8), 1e-3);
		assertEquals("error", -0.0017839, v.getElement(9), 1e-3);		

		assertEquals("error", 0.0269773, v.getElement(10), 1e-3);
		assertEquals("error", 0.026987, v.getElement(12), 1e-3);
		assertEquals("error", 0.0269866, v.getElement(14), 1e-3);
		assertEquals("error", 0.0269838, v.getElement(16), 1e-3);
		assertEquals("error", 0.0269838, v.getElement(16), 1e-3);
		assertEquals("error", 0.0269812, v.getElement(18), 1e-3);
		assertEquals("error", 0.0269792, v.getElement(20), 1e-3);

		assertEquals("error", -0.00265953, v.getElement(11), 1e-3);
		assertEquals("error", -0.00309363, v.getElement(13), 1e-3);
		assertEquals("error", -0.00330999, v.getElement(15), 1e-3);
		assertEquals("error", -0.00341816, v.getElement(17), 1e-4);
		assertEquals("error", -0.00347231, v.getElement(19), 1e-3);
		assertEquals("error", -0.00349945, v.getElement(21), 1e-3);

		assertEquals("error", 0.0137301, v.getElement(22), 1e-3);
		assertEquals("error", 0.00335344, v.getElement(23), 1e-3);
		assertEquals("error", 0.0543, v.getElement(24), 1e-3);
		assertEquals("error", 0.0034, v.getElement(25), 1e-3);

		testCheckStressStrainElasticRelation();
		
		testPlotStressesAndENF(quadraticModel);

	}

	/** Check Stress - Strain elastic relation.
	 * @throws Exception */
	public void testCheckStressStrainElasticRelation() throws Exception {

		ListIterator<Node> nodeslist = quadraticModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			testCheckStressStrainElasticRelation(nodeslist.next().getLabel());

		}
	}

	/** Check Stress - Strain elastic relation.
	 * @param node Node label. */
	private void testCheckStressStrainElasticRelation(String node) {

		IVector v = new IVector(3);

		double dE = m.getMaterialValues(Material.ELASTICITY);
		double dNu = m.getMaterialValues(Material.POISSON);		
		double c1 = (1 - dNu * dNu) / dE;
		double c2 = dNu / (1 - dNu);
		double c3 = (1 + dNu) / dE;	
		double d11 = 0.0; double d22 = 0.0; double d12 = 0.0;

		v = (IVector) ((BemNode) quadraticModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRESSES");		
		d11 = c1 * (v.getElement(0) - c2 * v.getElement(1)); d22 = c1 * (v.getElement(1) - c2 * v.getElement(0)); d12 = c3 * v.getElement(2);

		v = (IVector) ((BemNode) quadraticModel.getNode(node)).getDgn().getRepresentation().getPreviousVariables("STRAINS");	

		if (Math.abs(d11) > 1e-10) { assertEquals("error", 1, v.getElement(0) / d11, 1e-3); } else { assertEquals("error", 0.0, v.getElement(0), 1e-10); }
		if (Math.abs(d22) > 1e-10) { assertEquals("error", 1, v.getElement(1) / d22, 1e-3); } else { assertEquals("error", 0.0, v.getElement(1), 1e-10); }
		if (Math.abs(d12) > 1e-10) { assertEquals("error", 1, v.getElement(2) / d12, 1e-3); } else { assertEquals("error", 0.0, v.getElement(2), 1e-10); }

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
