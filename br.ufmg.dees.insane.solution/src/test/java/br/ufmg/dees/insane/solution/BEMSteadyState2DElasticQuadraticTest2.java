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
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.assembler.BemAssembler;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegularBem;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
import br.ufmg.dees.insane.model.femModel.shape.BQ8;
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
 * @since October 2011
 */

public class BEMSteadyState2DElasticQuadraticTest2 extends TestCase {

	private BemModel model = new BemModel();
	private BemAssembler assembler = new BemAssembler();
	private BemProblemDriver problemDriver = new SelfRegularBem();
	private Solution solution = new SteadyState();
	private LoadCase loadCase = new LoadCase();
	private LoadCombination loadComb = new LoadCombination();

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

		// INTERNAL NODES
		BemNode n13 = new BemNode(new IPoint3d(10.6066, 10.6066)); n13.setLabel("N13");		

		n13.setInternal(true);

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

		AnalysisModel am = new BemPlaneStrain();		
		
		Shape shapeL3 = new BL3();
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
		
		Shape shapeQ8 = new BQ8();
		BemSingularIntegrator w2D = new Weakly2D3DLachatWatson();
		BemSingularIntegrator s2D = new Strongly2D3DGaoDavies();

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

		BemElement el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shapeL3);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		BemElement el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shapeL3);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		BemElement el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shapeL3);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		BemElement el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shapeL3);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		BemElement el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shapeL3);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		BemElement el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shapeL3);
		el6.addNode(n11);
		el6.addNode(n1);
		el6.addNode(n12);

		// DOMAIN CELLS		
		BemElement cell1 = new BemElement();
		cell1.setLabel("C1");
		cell1.setShape(shapeQ8);
		cell1.addNode(n9);
		cell1.addNode(n11);
		cell1.addNode(n5);
		cell1.addNode(n7);
		cell1.addNode(n10);
		cell1.addNode(n13);
		cell1.addNode(n6);
		cell1.addNode(n8);
		cell1.setInternal(true);

		BemElement cell2 = new BemElement();
		cell2.setLabel("C2");
		cell2.setShape(shapeQ8);
		cell2.addNode(n3);
		cell2.addNode(n5);
		cell2.addNode(n11);
		cell2.addNode(n1);
		cell2.addNode(n4);
		cell2.addNode(n13);
		cell2.addNode(n12);
		cell2.addNode(n2);
		cell2.setInternal(true);

		// ------------------------------------

		model.add(n1);
		model.add(n2);
		model.add(n3);
		model.add(n4);
		model.add(n5);
		model.add(n6);
		model.add(n7);
		model.add(n8);
		model.add(n9);
		model.add(n10);
		model.add(n11);
		model.add(n12);	

		model.add(el1);
		model.add(el2);
		model.add(el3);
		model.add(el4);
		model.add(el5);
		model.add(el6);

		model.add(n13);

		model.add(cell1);
		model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			
			if (!((BemElement) model.getElementsList().get(i)).isInternal()) {
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w1D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s1D);				
				}			
			if (((BemElement) model.getElementsList().get(i)).isInternal()) {
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w2D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s2D);
			}
			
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

		model.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		loadCase.setLabel("L1");
		loadCase.setIsIncremental(false);
		loadCase.setScalarFunction(scalarFunction);

		
		loadComb.setLabel("LComb1");
		loadComb.add(loadCase);
		model.add(loadComb);

		// ------------------------------------

		// hashtruefalse: traction prescribed only in the x direction.
		// hashtruetrue: traction prescribed in both directions.
		// hashfalsetrue: traction prescribed only in the y direction.

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0) {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>();
					hashtruefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvtruefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);					
				}

				if (i == 1 || i == 2 || i == 4 || i == 5) {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>();
					hashtruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}

				if (i == 3) {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>();
					hashfalsetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
				}						
			}
		}

		// ------------------------------------

		FundamentalSolution fs = new Kelvin2DPlaneStrain();
		problemDriver.setFundamentalSolution(fs);
		assembler.setModel(model);		

	}

	/**  */
	public void testSolution1() {
		
		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");
		
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		problemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);
		model.setProblemDriver(problemDriver);		
		solution.setAssembler(assembler);
		solution.setLoadCombination(loadComb);
		assembler.setLoading(loadCase);		

		try {						
			solution.execute();
		} catch (Exception e) { }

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

	}

	/**  */
	public void testSolution2() {		
		
		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");
		
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		problemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);
		model.setProblemDriver(problemDriver);		
		solution.setAssembler(assembler);
		solution.setLoadCombination(loadComb);
		assembler.setLoading(loadCase);	

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		
		IVector vResidualDualInternalVariables = new IVector(iDIV);

		vResidualDualInternalVariables.setElement(0, 0.0);
		vResidualDualInternalVariables.setElement(1, 0.0);
		vResidualDualInternalVariables.setElement(2, 10000.0 / 2);

		((BemNode) model.getNode("N13")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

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

	}

	/**  */
	public void testSolution3() {
		
		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");
		
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		problemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);
		model.setProblemDriver(problemDriver);		
		solution.setAssembler(assembler);
		solution.setLoadCombination(loadComb);
		assembler.setLoading(loadCase);			

		//-------------------------------
		//setting initial stresses

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();		

		IVector vResidualDualInternalVariables1 = new IVector(iDIV);		
		vResidualDualInternalVariables1.setElement(0, 5000.0);
		vResidualDualInternalVariables1.setElement(1, 0.0);
		vResidualDualInternalVariables1.setElement(2, 0.0);

		((BemNode) model.getNode("N1")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N2")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N3")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N4")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables1);
		((BemNode) model.getNode("N12")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables1);

		IVector vResidualDualInternalVariables2 = new IVector(iDIV);		
		vResidualDualInternalVariables2.setElement(0, 0.0);
		vResidualDualInternalVariables2.setElement(1, 5000.0);
		vResidualDualInternalVariables2.setElement(2, 0.0);		

		((BemNode) model.getNode("N6")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N7")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N8")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N9")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables2);
		((BemNode) model.getNode("N10")).getDgn().getRepresentation().setPreviousVariables("INITIALFIELD", vResidualDualInternalVariables2);

		//-------------------------------

		try {						
			solution.execute();
		} catch (Exception e) { }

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

	}

}
