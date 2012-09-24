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

import java.util.ArrayList;
import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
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

/** A test for some BemAssembler classes.
 * @author Filipe Emanuel
 * @since October 2011 */
public class BEM2DElasticLinearElements2Test extends TestCase {

	private BemModel model = new BemModel();
	private BemExplicitAssembler eAssembler = new BemExplicitAssembler();
	private BemImplicitAssembler iAssembler = new BemImplicitAssembler();
	private FundamentalSolution fs = new Kelvin2DPlaneStrain();
	private AnalysisModel am = new BemPlaneStrain();

	private LoadCase loadCase = new LoadCase();

	private boolean print = false;

	/**  */
	public void setUp() {

		model.setLabel((Thread.currentThread().getStackTrace())[1].getClassName());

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

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(5.0, 0.0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(10.0, 0.0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(20.0, 0.0)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(20.0, 10.0)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(10.0, 10.0)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(5.0, 10.0)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(0.0, 10.0)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0.0, 5.0)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS, bpvtruetrue); model.add(n9);

		BemNode ni1 = new BemNode(new IPoint3d(5.0, 2.5)); ni1.setLabel("Ni1");	ni1.setInternal(true); model.add(ni1);	
		BemNode ni2 = new BemNode(new IPoint3d(10.0, 2.5)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);		
		BemNode ni3 = new BemNode(new IPoint3d(15.0, 2.5)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(5.0, 7.5)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(10.0, 7.5)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);
		BemNode ni6 = new BemNode(new IPoint3d(15.0, 7.5)); ni6.setLabel("Ni6"); ni6.setInternal(true); model.add(ni6);

		// ------------------------------------

		BemProblemDriver problemDriver = new BemProblemDriver();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Shape shapeL2 = new L2();		
		Shape shapeQ4 = new BQ4();

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------

		BemElement el1 = new BemElement();	el1.setLabel("E1");	el1.addNode(n1); el1.addNode(n2); model.add(el1);
		BemElement el2 = new BemElement();	el2.setLabel("E2");	el2.addNode(n2); el2.addNode(n3); model.add(el2);
		BemElement el3 = new BemElement();	el3.setLabel("E3");	el3.addNode(n3); el3.addNode(n4); model.add(el3);
		BemElement el4 = new BemElement();	el4.setLabel("E4");	el4.addNode(n4); el4.addNode(n5); model.add(el4);
		BemElement el5 = new BemElement();	el5.setLabel("E5");	el5.addNode(n5); el5.addNode(n6); model.add(el5);
		BemElement el6 = new BemElement(); el6.setLabel("E6");	el6.addNode(n6); el6.addNode(n7); model.add(el6);
		BemElement el7 = new BemElement(); el7.setLabel("E7");	el7.addNode(n7); el7.addNode(n8); model.add(el7);
		BemElement el8 = new BemElement();	el8.setLabel("E8");	el8.addNode(n8); el8.addNode(n9); model.add(el8);
		BemElement el9 = new BemElement(); el9.setLabel("E9");	el9.addNode(n9); el9.addNode(n1); model.add(el9);

		// ------------------------------------		

		BemElement cell1 = new BemElement(); cell1.setLabel("C1"); cell1.addNode(ni1); cell1.addNode(ni2); cell1.addNode(ni5); cell1.addNode(ni4); cell1.setInternal(true); model.add(cell1);
		BemElement cell2 = new BemElement(); cell2.setLabel("C2"); cell2.addNode(ni2); cell2.addNode(ni3); cell2.addNode(ni6); cell2.addNode(ni5); cell2.setInternal(true); model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			
			String e = model.getElementsList().get(i).getLabel();
			BemElement be = (BemElement) model.getElementsList().get(i);
			
			be.setProblemDriver(problemDriver);
			model.getElementsList().get(i).setAnalysisModel(am);

			if (!be.isInternal()) { be.setShape(shapeL2); }			
			if (be.isInternal()) { be.setShape(shapeQ4); }

			for (int j = 0; j < be.getIncidence().size(); j++) {				
				if (e == "E8" || e == "E9") {
					HashMap<String, Object> hashfalsefalse = new HashMap<String, Object>(); hashfalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalse);	
					be.getIncidence().get(j).setElementNodeValues(hashfalsefalse);
				} else {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>(); hashtruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetrue);	
					be.getIncidence().get(j).setElementNodeValues(hashtruetrue);		
				}				
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------		

		DoublePointValues dpv = new DoublePointValues(); dpv.addPointValue(20.0); dpv.addPointValue(0.0);

		ElementLoad elmLoad = new ElementLineLoad();
		PointLoad ptLoad1 = new PointLoad(); ptLoad1.setLoad(dpv); elmLoad.add(ptLoad1);
		PointLoad ptLoad2 = new PointLoad(); ptLoad2.setLoad(dpv); elmLoad.add(ptLoad2);		
		elmLoad.initShape();
		load.addLineLoad(model.getElement("E4"), elmLoad);

		// ------------------------------------

		model.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		loadCase.setLabel("L1");
		loadCase.setIsIncremental(false);
		loadCase.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCase);
		model.add(loadComb);

		// ------------------------------------

		problemDriver.setFundamentalSolution(fs);
		model.setProblemDriver(problemDriver);

		eAssembler.setModel(model);		
		iAssembler.setModel(model);	

	}

	/**  */
	public void testAssemble1() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}
		
		// ----------------------------------------------------------------------------------------------------------------
		// Defining the initial fields
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();

		// ----------------------------------------------------------------------------------------------------------------

		BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();		
		problemDriver.setFormulation(BemProblemDriver.SELFREGULAR);
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		problemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();

		assertEquals("error", 1.0, -22.4093 / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0, 5.58836  / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, -17.5203 / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 0.0,           eSRBoundarySolution.getElement(17), 1e-10);
		assertEquals("error", 1.0, -22.4093 / eSRBoundarySolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, -5.58836 / eSRBoundarySolution.getElement(1), 1e-3);
		assertEquals("error", 1.0, 0.0137349   / eSRBoundarySolution.getElement(2), 1e-3);
		assertEquals("error", 1.0, 0.00336256  / eSRBoundarySolution.getElement(3), 1e-3);
		assertEquals("error", 1.0,  0.026977   / eSRBoundarySolution.getElement(4), 1e-3);
		assertEquals("error", 1.0,  0.00352655 / eSRBoundarySolution.getElement(5), 1e-3);
		assertEquals("error", 1.0, 0.0543217   / eSRBoundarySolution.getElement(6), 1e-3);
		assertEquals("error", 1.0, 0.00342109  / eSRBoundarySolution.getElement(7), 1e-3);
		assertEquals("error", 1.0, 0.0543217   / eSRBoundarySolution.getElement(8), 1e-3);
		assertEquals("error", 1.0, -0.00342109 / eSRBoundarySolution.getElement(9), 1e-3);
		assertEquals("error", 1.0, 0.026977    / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, -0.00352655 / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0, 0.0137349   / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0, -0.00336256 / eSRBoundarySolution.getElement(13), 1e-3);		

		assertEquals("error", 1.0, 0.0131516  / eSRInternalDisplacementSolution.getElement(0), 1e-2);
		assertEquals("error", 1.0, 0.00159302 / eSRInternalDisplacementSolution.getElement(1), 1e-2);
		assertEquals("error", 1.0, 0.0269429  / eSRInternalDisplacementSolution.getElement(2), 1e-2);
		assertEquals("error", 1.0, 0.0017839  / eSRInternalDisplacementSolution.getElement(3), 1e-2);
		assertEquals("error", 1.0, 0.0406855  / eSRInternalDisplacementSolution.getElement(4), 1e-2);
		assertEquals("error", 1.0, 0.00171278 / eSRInternalDisplacementSolution.getElement(5), 1e-1);
		assertEquals("error", 1.0, 0.0131516   / eSRInternalDisplacementSolution.getElement(6), 1e-2);
		assertEquals("error", 1.0, -0.00159302 / eSRInternalDisplacementSolution.getElement(7), 1e-2);
		assertEquals("error", 1.0, 0.0269429   / eSRInternalDisplacementSolution.getElement(8), 1e-2);
		assertEquals("error", 1.0, -0.0017839  / eSRInternalDisplacementSolution.getElement(9), 1e-2);
		assertEquals("error", 1.0, 0.0406855   / eSRInternalDisplacementSolution.getElement(10), 1e-2);
		assertEquals("error", 1.0, -0.00171278 / eSRInternalDisplacementSolution.getElement(11), 1e-1);

		assertEquals("error", 1.0, 19.780 / eSRStressSolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, 4.4294 / eSRStressSolution.getElement(1), 1e-3);
		assertEquals("error", 1.0, 2.3139 / eSRStressSolution.getElement(2), 1e-3);
		
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		// ----------------------------------------------------------------------------------------------------------------
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);

		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] = BemProblemDriver.SELFREGULAR; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setB = new Object[6]; setB[0] = eAssembler; setB[1] = BemProblemDriver.DIRECTCPV; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		Object[] setC = new Object[6]; setC[0] = eAssembler; setC[1] = BemProblemDriver.INDIRECTCPV; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-9, print);
		
		solutionsToCompare.clear();
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);

		sets.clear();
		setA = new Object[6]; setA[0] = eAssembler; setA[1] = BemProblemDriver.SELFREGULAR; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] = BemProblemDriver.SELFREGULAR; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);				
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-9, print);

	}

	/**  */
	public void testAssemble2() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}
		
		// ----------------------------------------------------------------------------------------------------------------
		// Defining the initial fields

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		
		IVector vInitialField = new IVector(iDIV);
		vInitialField.setElement(0, 2.0);
		vInitialField.setElement(1, 0.0);
		vInitialField.setElement(2, 0.0);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialField);
		initialFieldStress.put("Ni2", vInitialField);
		initialFieldStress.put("Ni3", vInitialField);
		initialFieldStress.put("Ni4", vInitialField);
		initialFieldStress.put("Ni5", vInitialField);
		initialFieldStress.put("Ni6", vInitialField);

		// ----------------------------------------------------------------------------------------------------------------

		BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();		
		problemDriver.setFormulation(BemProblemDriver.SELFREGULAR);
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, -22.6611 / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0, 5.44512  / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, -17.3023 / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 0.0,           eSRBoundarySolution.getElement(17), 1e-10);
		assertEquals("error", 1.0, -22.6611 / eSRBoundarySolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, -5.44512 / eSRBoundarySolution.getElement(1), 1e-3);	
		assertEquals("error", 1.0, 0.0139904  / eSRBoundarySolution.getElement(2), 1e-3);
		assertEquals("error", 1.0, 0.00345017 / eSRBoundarySolution.getElement(3), 1e-3);
		assertEquals("error", 1.0, 0.0276703  / eSRBoundarySolution.getElement(4), 1e-3);
		assertEquals("error", 1.0, 0.00378744 / eSRBoundarySolution.getElement(5), 1e-3);
		assertEquals("error", 1.0, 0.0556493  / eSRBoundarySolution.getElement(6), 1e-3);
		assertEquals("error", 1.0, 0.00332636 / eSRBoundarySolution.getElement(7), 1e-3);	
		assertEquals("error", 1.0, 0.0556493   / eSRBoundarySolution.getElement(8), 1e-3);
		assertEquals("error", 1.0, -0.00332636 / eSRBoundarySolution.getElement(9), 1e-3);
		assertEquals("error", 1.0, 0.0276703   / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, -0.00378744 / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0, 0.0139904   / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0, -0.00345017 / eSRBoundarySolution.getElement(13), 1e-3);

		assertEquals("error", 1.0, 0.0131445  / eSRInternalDisplacementSolution.getElement(0), 1e-2);
		assertEquals("error", 1.0, 0.00163869 / eSRInternalDisplacementSolution.getElement(1), 1e-2);
		assertEquals("error", 1.0, 0.0276233  / eSRInternalDisplacementSolution.getElement(2), 1e-2);
		assertEquals("error", 1.0, 0.00194071 / eSRInternalDisplacementSolution.getElement(3), 1e-2);
		assertEquals("error", 1.0, 0.0420575  / eSRInternalDisplacementSolution.getElement(4), 1e-1);
		assertEquals("error", 1.0, 0.00175917 / eSRInternalDisplacementSolution.getElement(5), 1e-1);	
		assertEquals("error", 1.0, 0.0131445   / eSRInternalDisplacementSolution.getElement(6), 1e-2);
		assertEquals("error", 1.0, -0.00163869 / eSRInternalDisplacementSolution.getElement(7), 1e-2);
		assertEquals("error", 1.0, 0.0276233   / eSRInternalDisplacementSolution.getElement(8), 1e-2);
		assertEquals("error", 1.0, -0.00194071 / eSRInternalDisplacementSolution.getElement(9), 1e-2);
		assertEquals("error", 1.0, 0.0420575   / eSRInternalDisplacementSolution.getElement(10), 1e-2);
		assertEquals("error", 1.0, -0.00175917 / eSRInternalDisplacementSolution.getElement(11), 1e-1);

		//--------------------------------------------------------------------------------------------------
		
		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] = BemProblemDriver.SELFREGULAR; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] = BemProblemDriver.SELFREGULAR; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-9, print);

	}	

	/**  */
	public void testAssemble3() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}
		
		// ----------------------------------------------------------------------------------------------------------------
		// Defining the initial fields

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		
		IVector vInitialField = new IVector(iDIV);
		vInitialField.setElement(0, -17.0);
		vInitialField.setElement(1, 42.0);
		vInitialField.setElement(2, -9.0 / 2);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialField);
		initialFieldStress.put("Ni2", vInitialField);
		initialFieldStress.put("Ni3", vInitialField);
		initialFieldStress.put("Ni4", vInitialField);
		initialFieldStress.put("Ni5", vInitialField);
		initialFieldStress.put("Ni6", vInitialField);

		// ----------------------------------------------------------------------------------------------------------------

		BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();		
		problemDriver.setFormulation(BemProblemDriver.SELFREGULAR);
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, -11.7524 / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0, 7.68614  / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, -27.3076 / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 1.0, 0.413138 / eSRBoundarySolution.getElement(17), 1e-3);
		assertEquals("error", 1.0, -12.1899 / eSRBoundarySolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, -8.16242 / eSRBoundarySolution.getElement(1), 1e-3);	
		assertEquals("error", 1.0, 0.00656376  / eSRBoundarySolution.getElement(2), 1e-3);
		assertEquals("error", 1.0, -0.00515212 / eSRBoundarySolution.getElement(3), 1e-3);
		assertEquals("error", 1.0, 0.0169369   / eSRBoundarySolution.getElement(4), 1e-3);
		assertEquals("error", 1.0, -0.0180342  / eSRBoundarySolution.getElement(5), 1e-3);
		assertEquals("error", 1.0, 0.0365268   / eSRBoundarySolution.getElement(6), 1e-3);
		assertEquals("error", 1.0, -0.00581353 / eSRBoundarySolution.getElement(7), 1e-3);	
		assertEquals("error", 1.0, 0.0389869  / eSRBoundarySolution.getElement(8), 1e-3);
		assertEquals("error", 1.0, -0.0148561 / eSRBoundarySolution.getElement(9), 1e-3);
		assertEquals("error", 1.0, 0.0185009  / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, 0.00912136 / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0, 0.00730117 / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0, 0.00427107 / eSRBoundarySolution.getElement(13), 1e-3);

		assertEquals("error", 1.0, 0.0140252   / eSRInternalDisplacementSolution.getElement(0), 1e-2);
		assertEquals("error", 1.0, -0.00602783 / eSRInternalDisplacementSolution.getElement(1), 1e-2);
		assertEquals("error", 1.0, 0.0189138   / eSRInternalDisplacementSolution.getElement(2), 1e-2);
		assertEquals("error", 1.0, -0.0181498  / eSRInternalDisplacementSolution.getElement(3), 1e-2);
		assertEquals("error", 1.0, 0.0224004   / eSRInternalDisplacementSolution.getElement(4), 1e-2);
		assertEquals("error", 1.0, -0.0143841  / eSRInternalDisplacementSolution.getElement(5), 1e-2);	
		assertEquals("error", 1.0, 0.0125012   / eSRInternalDisplacementSolution.getElement(6), 1e-2);
		assertEquals("error", 1.0, 0.0056689   / eSRInternalDisplacementSolution.getElement(7), 1e-2);
		assertEquals("error", 1.0, 0.0162723   / eSRInternalDisplacementSolution.getElement(8), 1e-2);
		assertEquals("error", 1.0, 0.00948657  / eSRInternalDisplacementSolution.getElement(9), 1e-2);
		assertEquals("error", 1.0, 0.0214779   / eSRInternalDisplacementSolution.getElement(10), 1e-2);
		assertEquals("error", 1.0, -0.00276417 / eSRInternalDisplacementSolution.getElement(11), 1e-2);

		//--------------------------------------------------------------------------------------------------
		
		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] = BemProblemDriver.SELFREGULAR; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] = BemProblemDriver.SELFREGULAR; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-9, print);

	}

}
