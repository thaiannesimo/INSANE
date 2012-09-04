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
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.DirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.IndirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegularBem;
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
public class BEM2DElasticLinearElements1Test extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler eAssembler = new BemAssembler();
	private BemImplicitAssembler iAssembler = new BemImplicitAssembler();

	private BemProblemDriver srProblemDriver = new SelfRegularBem();
	private BemProblemDriver cProblemDriver = new DirectCPVBem();
	private BemProblemDriver rbmProblemDriver = new IndirectCPVBem();	

	private FundamentalSolution fs = new Kelvin2DPlaneStrain();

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

		BemNode ni1 = new BemNode(new IPoint3d(5.0, 5.0)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);

		// ------------------------------------

		AnalysisModel am = new BemPlaneStrain();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 7000.0);
		m.setMaterialValues(Material.POISSON, 0.2);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Shape shapeL2 = new L2();
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
		
		Shape shapeQ4 = new BQ4();
		BemSingularIntegrator w2D = new Weakly2D3DLachatWatson();
		BemSingularIntegrator s2D = new Strongly2D3DGaoDavies();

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

		BemElement cell1 = new BemElement(); cell1.setLabel("C1"); cell1.addNode(n9); cell1.addNode(ni1); cell1.addNode(n7); cell1.addNode(n8); cell1.setInternal(true); model.add(cell1);
		BemElement cell2 = new BemElement(); cell2.setLabel("C2"); cell2.addNode(n1); cell2.addNode(n2); cell2.addNode(ni1); cell2.addNode(n9); cell2.setInternal(true); model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);

			if (!((BemElement) model.getElementsList().get(i)).isInternal()) {				
				model.getElementsList().get(i).setShape(shapeL2);
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w1D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s1D);
				}			
			if (((BemElement) model.getElementsList().get(i)).isInternal()) {				
				model.getElementsList().get(i).setShape(shapeQ4);
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w2D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s2D);
			}

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E8" || e == "E9") {
					HashMap<String, Object> hashfalsefalse = new HashMap<String, Object>(); hashfalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsefalse);
				} else {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>(); hashtruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);		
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

		srProblemDriver.setFundamentalSolution(fs);
		cProblemDriver.setFundamentalSolution(fs);
		rbmProblemDriver.setFundamentalSolution(fs);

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

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, -22.4093    / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0,  5.58836    / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, -17.5203    / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 0.0,               eSRBoundarySolution.getElement(17), 1e-10);
		assertEquals("error", 1.0, -22.4093    / eSRBoundarySolution.getElement(0) , 1e-3);
		assertEquals("error", 1.0, -5.58836    / eSRBoundarySolution.getElement(1) , 1e-3);
		assertEquals("error", 1.0,  0.0137349  / eSRBoundarySolution.getElement(2) , 1e-3);
		assertEquals("error", 1.0,  0.00336256 / eSRBoundarySolution.getElement(3) , 1e-3);
		assertEquals("error", 1.0,  0.026977   / eSRBoundarySolution.getElement(4) , 1e-3);
		assertEquals("error", 1.0,  0.00352655 / eSRBoundarySolution.getElement(5) , 1e-3);
		assertEquals("error", 1.0,  0.0543217  / eSRBoundarySolution.getElement(6) , 1e-3);
		assertEquals("error", 1.0,  0.00342109 / eSRBoundarySolution.getElement(7) , 1e-3);
		assertEquals("error", 1.0,  0.0543217  / eSRBoundarySolution.getElement(8) , 1e-3);
		assertEquals("error", 1.0, -0.00342109 / eSRBoundarySolution.getElement(9) , 1e-3);
		assertEquals("error", 1.0,  0.026977   / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, -0.00352655 / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0,  0.0137349  / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0, -0.00336256 / eSRBoundarySolution.getElement(13), 1e-3);

		assertEquals("error", 1.0, 0.0129835 / eSRInternalDisplacementSolution.getElement(0), 1e-3);
		assertEquals("error", 0.0,             eSRInternalDisplacementSolution.getElement(1), 1e-10);		

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] =  srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] =  srProblemDriver; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);

		Object[] setB = new Object[6]; setB[0] = eAssembler; setB[1] =   cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		Object[] setE = new Object[6]; setE[0] = iAssembler; setE[1] =   cProblemDriver; setE[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setE[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setE[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setE[5] = initialFieldStress; sets.add(setE);
		
		Object[] setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);		
		Object[] setF = new Object[6]; setF[0] = iAssembler; setF[1] = rbmProblemDriver; setF[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setF[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setF[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setF[5] = initialFieldStress; sets.add(setF);

		ArrayList<String> solutionsToCompare = new ArrayList<String>();

		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);

		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-8, print);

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
		vInitialField.setElement(0, -400.0);
		vInitialField.setElement(1, 190.0);
		vInitialField.setElement(2, 230.0 / 2);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialField);

		// ----------------------------------------------------------------------------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0,  80.6368    / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0, -42.0639    / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, -122.986    / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 1.0, -1.9852     / eSRBoundarySolution.getElement(17), 1e-3);
		assertEquals("error", 1.0,  85.6065    / eSRBoundarySolution.getElement(0) , 1e-3);
		assertEquals("error", 1.0,  46.9323    / eSRBoundarySolution.getElement(1) , 1e-3);
		assertEquals("error", 1.0, -0.0342352  / eSRBoundarySolution.getElement(2) , 1e-3);
		assertEquals("error", 1.0,  0.00573078 / eSRBoundarySolution.getElement(3) , 1e-3);
		assertEquals("error", 1.0, -0.0462662  / eSRBoundarySolution.getElement(4) , 1e-3);
		assertEquals("error", 1.0,  0.0456827  / eSRBoundarySolution.getElement(5) , 1e-3);
		assertEquals("error", 1.0, -0.0274541  / eSRBoundarySolution.getElement(6) , 1e-3);
		assertEquals("error", 1.0,  0.0250694  / eSRBoundarySolution.getElement(7) , 1e-3);
		assertEquals("error", 1.0, -0.00811858 / eSRBoundarySolution.getElement(8) , 1e-3);
		assertEquals("error", 1.0,  0.0167581  / eSRBoundarySolution.getElement(9) , 1e-3);
		assertEquals("error", 1.0, -0.0292199  / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0,  0.0348889  / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0, -0.0289029  / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0,  0.0756454  / eSRBoundarySolution.getElement(13), 1e-3);

		assertEquals("error", 1.0, -0.0800019 / eSRInternalDisplacementSolution.getElement(0), 1e-3);
		assertEquals("error", 1.0,  0.0529234 / eSRInternalDisplacementSolution.getElement(1), 1e-3);

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] =  srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] =  srProblemDriver; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);

		Object[] setB = new Object[6]; setB[0] = eAssembler; setB[1] =   cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		Object[] setE = new Object[6]; setE[0] = iAssembler; setE[1] =   cProblemDriver; setE[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setE[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setE[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setE[5] = initialFieldStress; sets.add(setE);
		
		Object[] setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);		
		Object[] setF = new Object[6]; setF[0] = iAssembler; setF[1] = rbmProblemDriver; setF[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setF[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setF[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setF[5] = initialFieldStress; sets.add(setF);

		ArrayList<String> solutionsToCompare = new ArrayList<String>();

		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);

		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-8, print);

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

		IVector vInitialField1 = new IVector(iDIV);		
		vInitialField1.setElement(0, 0.0);
		vInitialField1.setElement(1, 200.0);
		vInitialField1.setElement(2, 0.0);

		IVector vInitialField2 = new IVector(iDIV);
		vInitialField2.setElement(0, 0.0);
		vInitialField2.setElement(1, -200.0);
		vInitialField2.setElement(2, 0.0);	

		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("N2", vInitialField1);
		initialFieldStress.put("N7", vInitialField1);
		initialFieldStress.put("Ni1", vInitialField2);

		// ----------------------------------------------------------------------------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, -56.1537    / eSRBoundarySolution.getElement(14), 1e-3);
		assertEquals("error", 1.0,  18.9532    / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0,  15.6363    / eSRBoundarySolution.getElement(16), 1e-3);
		assertEquals("error", 0.0,               eSRBoundarySolution.getElement(17), 1e-10);
		assertEquals("error", 1.0, -56.1537    / eSRBoundarySolution.getElement(0) , 1e-3);
		assertEquals("error", 1.0, -18.9532    / eSRBoundarySolution.getElement(1) , 1e-3);
		assertEquals("error", 1.0,  0.00683558 / eSRBoundarySolution.getElement(2), 1e-3);
		assertEquals("error", 1.0, -0.00052722 / eSRBoundarySolution.getElement(3) , 1e-3);
		assertEquals("error", 1.0,  0.0259443  / eSRBoundarySolution.getElement(4) , 1e-3);
		assertEquals("error", 1.0,  0.00370332 / eSRBoundarySolution.getElement(5) , 1e-3);
		assertEquals("error", 1.0,  0.0547986  / eSRBoundarySolution.getElement(6) , 1e-3);
		assertEquals("error", 1.0,  0.00345937 / eSRBoundarySolution.getElement(7) , 1e-3);
		assertEquals("error", 1.0,  0.0547986  / eSRBoundarySolution.getElement(8) , 1e-3);
		assertEquals("error", 1.0, -0.00345937 / eSRBoundarySolution.getElement(9) , 1e-3);
		assertEquals("error", 1.0,  0.0259443  / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, -0.00370332 / eSRBoundarySolution.getElement(11), 1e-3);
		assertEquals("error", 1.0,  0.00683558 / eSRBoundarySolution.getElement(12), 1e-3);
		assertEquals("error", 1.0,  0.00052722 / eSRBoundarySolution.getElement(13), 1e-3);

		assertEquals("error", 1.0, 0.019253 / eSRInternalDisplacementSolution.getElement(0), 1e-3);
		assertEquals("error", 0.0,            eSRInternalDisplacementSolution.getElement(1), 1e-10);
		
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		ArrayList<Object[]> sets = new ArrayList<Object[]>();

		// ----------------------------------------------------------------------------------------------------------------

		solutionsToCompare.clear();
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);

		if (print) { System.out.println("\nC0 = eAssembler & iStress | C1 = eAssembler & iStrain | C2 = iAssembler & iStress | C3 = iAssembler & iStrain"); }		

		if (print) { System.out.println("\n\nSelfRegular Comparisons"); }
		sets.clear();		
		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] =  srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] =  srProblemDriver; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-9, print);

		if (print) { System.out.println("\n\nDirect CPV Comparisons"); }
		sets.clear();		
		Object[] setB = new Object[6]; setB[0] = eAssembler; setB[1] =   cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		Object[] setE = new Object[6]; setE[0] = iAssembler; setE[1] =   cProblemDriver; setE[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setE[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setE[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setE[5] = initialFieldStress; sets.add(setE);		
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-9, print);

		if (print) { System.out.println("\n\nIndirect CPV Comparisons"); }
		sets.clear();
		Object[] setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);		
		Object[] setF = new Object[6]; setF[0] = iAssembler; setF[1] = rbmProblemDriver; setF[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setF[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setF[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setF[5] = initialFieldStress; sets.add(setF);
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-9, print);

		// ----------------------------------------------------------------------------------------------------------------

		solutionsToCompare.clear();
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);

		if (print) { System.out.println("\n\nC0 = SR & eAssembler & iStress | C1 = DCPV & eAssembler & iStress | C2 = IDCPV & eAssembler & iStress"); }

		sets.clear();		
		setA = new Object[6]; setA[0] = eAssembler; setA[1] =    srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		setB = new Object[6]; setB[0] = eAssembler; setB[1] =  cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-5, print);

	}

}