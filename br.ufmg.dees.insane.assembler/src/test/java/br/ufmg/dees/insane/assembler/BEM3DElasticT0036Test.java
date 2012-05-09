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

public class BEM3DElasticT0036Test extends TestCase {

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
		BemNode n3 = new BemNode(new IPoint3d(5, 0, 0)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n4 = new BemNode(new IPoint3d(5, 0, 10)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n5 = new BemNode(new IPoint3d(-5, 0, 10)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n6 = new BemNode(new IPoint3d(-5, 0, 0)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n7 = new BemNode(new IPoint3d(-5, 10, -10)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n8 = new BemNode(new IPoint3d(5, 10, -10)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n9 = new BemNode(new IPoint3d(5, 10, 0)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n10 = new BemNode(new IPoint3d(5, 10, 10)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n11 = new BemNode(new IPoint3d(-5, 10, 10)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n12 = new BemNode(new IPoint3d(-5, 10, 0)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n13 = new BemNode(new IPoint3d(-5, 20, -10)); n13.setLabel("N13"); model.add(n13); n13.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n14 = new BemNode(new IPoint3d(5, 20, -10)); n14.setLabel("N14"); model.add(n14); n14.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n15 = new BemNode(new IPoint3d(5, 20, 0)); n15.setLabel("N15"); model.add(n15); n15.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n16 = new BemNode(new IPoint3d(5, 20, 10)); n16.setLabel("N16"); model.add(n16); n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n17 = new BemNode(new IPoint3d(-5, 20, 10)); n17.setLabel("N17"); model.add(n17); n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n18 = new BemNode(new IPoint3d(-5, 20, 0)); n18.setLabel("N18"); model.add(n18); n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n19 = new BemNode(new IPoint3d(-5, 30, -10)); n19.setLabel("N19"); model.add(n19); n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n20 = new BemNode(new IPoint3d(5, 30, -10)); n20.setLabel("N20"); model.add(n20); n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n21 = new BemNode(new IPoint3d(5, 30, 0)); n21.setLabel("N21"); model.add(n21); n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n22 = new BemNode(new IPoint3d(5, 30, 10)); n22.setLabel("N22"); model.add(n22); n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n23 = new BemNode(new IPoint3d(-5, 30, 10)); n23.setLabel("N23"); model.add(n23); n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n24 = new BemNode(new IPoint3d(-5, 30, 0)); n24.setLabel("N24"); model.add(n24); n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n25 = new BemNode(new IPoint3d(-5, 40, -10)); n25.setLabel("N25"); model.add(n25); n25.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n26 = new BemNode(new IPoint3d(5, 40, -10)); n26.setLabel("N26"); model.add(n26); n26.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n27 = new BemNode(new IPoint3d(5, 40, 0)); n27.setLabel("N27"); model.add(n27); n27.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n28 = new BemNode(new IPoint3d(5, 40, 10)); n28.setLabel("N28"); model.add(n28); n28.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n29 = new BemNode(new IPoint3d(-5, 40, 10)); n29.setLabel("N29"); model.add(n29); n29.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n30 = new BemNode(new IPoint3d(-5, 40, 0)); n30.setLabel("N30"); model.add(n30); n30.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n31 = new BemNode(new IPoint3d(-5, 50, -10)); n31.setLabel("N31"); model.add(n31); n31.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n32 = new BemNode(new IPoint3d(5, 50, -10)); n32.setLabel("N32"); model.add(n32); n32.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n33 = new BemNode(new IPoint3d(5, 50, 0)); n33.setLabel("N33"); model.add(n33); n33.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n34 = new BemNode(new IPoint3d(5, 50, 10)); n34.setLabel("N34"); model.add(n34); n34.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n35 = new BemNode(new IPoint3d(-5, 50, 10)); n35.setLabel("N35"); model.add(n35); n35.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n36 = new BemNode(new IPoint3d(-5, 50, 0)); n36.setLabel("N36"); model.add(n36); n36.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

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

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); el1.addNode(n3); el1.addNode(n6); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n6); el2.addNode(n3); el2.addNode(n4); el2.addNode(n5); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n12); el3.addNode(n6); el3.addNode(n5); el3.addNode(n11); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n18); el4.addNode(n12); el4.addNode(n11); el4.addNode(n17); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n24); el5.addNode(n18); el5.addNode(n17); el5.addNode(n23); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n30); el6.addNode(n24); el6.addNode(n23); el6.addNode(n29); model.add(el6);
		Element el7 = new BemBoundaryElement(); el7.setLabel("E7"); el7.addNode(n36); el7.addNode(n30); el7.addNode(n29); el7.addNode(n35); model.add(el7);
		Element el8 = new BemBoundaryElement(); el8.setLabel("E8"); el8.addNode(n31); el8.addNode(n25); el8.addNode(n30); el8.addNode(n36); model.add(el8);
		Element el9 = new BemBoundaryElement(); el9.setLabel("E9"); el9.addNode(n25); el9.addNode(n19); el9.addNode(n24); el9.addNode(n30); model.add(el9);
		Element el10 = new BemBoundaryElement(); el10.setLabel("E10"); el10.addNode(n19); el10.addNode(n13); el10.addNode(n18); el10.addNode(n24); model.add(el10);
		Element el11 = new BemBoundaryElement(); el11.setLabel("E11"); el11.addNode(n13); el11.addNode(n7); el11.addNode(n12); el11.addNode(n18); model.add(el11);
		Element el12 = new BemBoundaryElement(); el12.setLabel("E12"); el12.addNode(n7); el12.addNode(n1); el12.addNode(n6); el12.addNode(n12); model.add(el12);
		Element el13 = new BemBoundaryElement(); el13.setLabel("E13"); el13.addNode(n3); el13.addNode(n9); el13.addNode(n10); el13.addNode(n4); model.add(el13);
		Element el14 = new BemBoundaryElement(); el14.setLabel("E14"); el14.addNode(n9); el14.addNode(n15); el14.addNode(n16); el14.addNode(n10); model.add(el14);
		Element el15 = new BemBoundaryElement(); el15.setLabel("E15"); el15.addNode(n15); el15.addNode(n21); el15.addNode(n22); el15.addNode(n16); model.add(el15);
		Element el16 = new BemBoundaryElement(); el16.setLabel("E16"); el16.addNode(n21); el16.addNode(n27); el16.addNode(n28); el16.addNode(n22); model.add(el16);
		Element el17 = new BemBoundaryElement(); el17.setLabel("E17"); el17.addNode(n27); el17.addNode(n33); el17.addNode(n34); el17.addNode(n28); model.add(el17);
		Element el18 = new BemBoundaryElement(); el18.setLabel("E18"); el18.addNode(n26); el18.addNode(n32); el18.addNode(n33); el18.addNode(n27); model.add(el18);
		Element el19 = new BemBoundaryElement(); el19.setLabel("E19"); el19.addNode(n20); el19.addNode(n26); el19.addNode(n27); el19.addNode(n21); model.add(el19);
		Element el20 = new BemBoundaryElement(); el20.setLabel("E20"); el20.addNode(n14); el20.addNode(n20); el20.addNode(n21); el20.addNode(n15); model.add(el20);
		Element el21 = new BemBoundaryElement(); el21.setLabel("E21"); el21.addNode(n8); el21.addNode(n14); el21.addNode(n15); el21.addNode(n9); model.add(el21);
		Element el22 = new BemBoundaryElement(); el22.setLabel("E22"); el22.addNode(n2); el22.addNode(n8); el22.addNode(n9); el22.addNode(n3); model.add(el22);
		Element el23 = new BemBoundaryElement(); el23.setLabel("E23"); el23.addNode(n5); el23.addNode(n4); el23.addNode(n10); el23.addNode(n11); model.add(el23);
		Element el24 = new BemBoundaryElement(); el24.setLabel("E24"); el24.addNode(n11); el24.addNode(n10); el24.addNode(n16); el24.addNode(n17); model.add(el24);
		Element el25 = new BemBoundaryElement(); el25.setLabel("E25"); el25.addNode(n17); el25.addNode(n16); el25.addNode(n22); el25.addNode(n23); model.add(el25);
		Element el26 = new BemBoundaryElement(); el26.setLabel("E26"); el26.addNode(n23); el26.addNode(n22); el26.addNode(n28); el26.addNode(n29); model.add(el26);
		Element el27 = new BemBoundaryElement(); el27.setLabel("E27"); el27.addNode(n29); el27.addNode(n28); el27.addNode(n34); el27.addNode(n35); model.add(el27);
		Element el28 = new BemBoundaryElement(); el28.setLabel("E28"); el28.addNode(n7); el28.addNode(n8); el28.addNode(n2); el28.addNode(n1); model.add(el28);
		Element el29 = new BemBoundaryElement(); el29.setLabel("E29"); el29.addNode(n13); el29.addNode(n14); el29.addNode(n8); el29.addNode(n7); model.add(el29);
		Element el30 = new BemBoundaryElement(); el30.setLabel("E30"); el30.addNode(n19); el30.addNode(n20); el30.addNode(n14); el30.addNode(n13); model.add(el30);
		Element el31 = new BemBoundaryElement(); el31.setLabel("E31"); el31.addNode(n25); el31.addNode(n26); el31.addNode(n20); el31.addNode(n19); model.add(el31);
		Element el32 = new BemBoundaryElement(); el32.setLabel("E32"); el32.addNode(n31); el32.addNode(n32); el32.addNode(n26); el32.addNode(n25); model.add(el32);
		Element el33 = new BemBoundaryElement(); el33.setLabel("E33"); el33.addNode(n32); el33.addNode(n31); el33.addNode(n36); el33.addNode(n33); model.add(el33);
		Element el34 = new BemBoundaryElement(); el34.setLabel("E34"); el34.addNode(n33); el34.addNode(n36); el34.addNode(n35); el34.addNode(n34); model.add(el34);

		// ------------------------------------
		
		Element c1 = new BemDomainCell(); c1.setLabel("C1"); c1.addNode(n6); c1.addNode(n3); c1.addNode(n9); c1.addNode(n12); c1.addNode(n5); c1.addNode(n4); c1.addNode(n10); c1.addNode(n11); model.add(c1);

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
				if (e == "E1" || e == "E2") {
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
			
		load.addAreaLoad(el33, elmLoadL1);
		load.addAreaLoad(el34, elmLoadL1);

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
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

	}

	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {
		
		IVector v = assembler.getXu();	 

		assertEquals("error", -8.420552 / v.getElement(0), 1, 1e-3);
		assertEquals("error", -23.12201 / v.getElement(1), 1, 1e-3);
		assertEquals("error", -7.026078 / v.getElement(2), 1, 1e-3);

		assertEquals("error", 0.00149659 / v.getElement(102), 1, 1e-3);
		assertEquals("error", 0.04895423 / v.getElement(103), 1, 1e-3);
		assertEquals("error", -0.0029898 / v.getElement(104), 1, 1e-3);
		
	}

}
