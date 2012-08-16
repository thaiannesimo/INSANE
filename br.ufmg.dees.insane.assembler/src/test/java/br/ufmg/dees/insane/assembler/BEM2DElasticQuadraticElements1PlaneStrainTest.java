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
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.DirectCPVBem2D;
import br.ufmg.dees.insane.model.bemModel.problemDriver.IndirectCPVBem2D;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegularBem2D;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.L3type2;
import br.ufmg.dees.insane.model.femModel.shape.Q8type2;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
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
public class BEM2DElasticQuadraticElements1PlaneStrainTest extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler eAssembler = new BemAssembler();
	private BemImplicitAssembler iAssembler = new BemImplicitAssembler();

	private BemProblemDriver srProblemDriver = new SelfRegularBem2D();
	private BemProblemDriver cProblemDriver = new DirectCPVBem2D();
	private BemProblemDriver rbmProblemDriver = new IndirectCPVBem2D();	
	
	private AnalysisModel am = new BemPlaneStrain();
	//private AnalysisModel am = new BemPlaneStress();

	private FundamentalSolution fs = new Kelvin2DPlaneStrain();
	//private FundamentalSolution fs = new Kelvin2DPlaneStress();
	
	private Material m = new LinearElasticIsotropic();

	private LoadCase loadCase = new LoadCase();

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

		BemNode n1 = new BemNode(new IPoint3d(10, 0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(15, 0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(20, 0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(14.142135623731, 14.1421356237309)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(7.6536686473018, 18.4775906502257)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(0, 20)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(0, 15)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(0, 10)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS, bpvtruefalse); model.add(n9);
		BemNode n10 = new BemNode(new IPoint3d(3.8268343236509, 9.23879532511287)); n10.setLabel("N10"); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n10);
		BemNode n11 = new BemNode(new IPoint3d(7.07106781186547, 7.07106781186548)); n11.setLabel("N11"); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n11);
		BemNode n12 = new BemNode(new IPoint3d(9.23879532511287, 3.8268343236509)); n12.setLabel("N12"); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse); model.add(n12);

		BemNode ni1 = new BemNode(new IPoint3d(10.6066, 10.6066)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);

		// ------------------------------------

		m.setMaterialValues(Material.ELASTICITY, 200000.0);
		m.setMaterialValues(Material.POISSON, 0.3);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Shape shapeL3 = new L3type2();
		Shape shapeQ8 = new Q8type2();				

		model.add(m);
		model.add(cm);
		model.add(shapeL3);
		model.add(shapeQ8);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n11); el6.addNode(n1); el6.addNode(n12); model.add(el6);

		// ------------------------------------

		Element cell1 = new BemDomainCell(); cell1.setLabel("C1"); cell1.addNode(n9); cell1.addNode(n11); cell1.addNode(n5); cell1.addNode(n7); cell1.addNode(n10); cell1.addNode(ni1); cell1.addNode(n6); cell1.addNode(n8); model.add(cell1);
		Element cell2 = new BemDomainCell(); cell2.setLabel("C2"); cell2.addNode(n11); cell2.addNode(n1); cell2.addNode(n3); cell2.addNode(n5); cell2.addNode(n12); cell2.addNode(n2); cell2.addNode(n4); cell2.addNode(ni1); model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);

			if (model.getElementsList().get(i) instanceof BemBoundaryElement) { model.getElementsList().get(i).setShape(shapeL3); }
			if (model.getElementsList().get(i) instanceof BemDomainCell) { model.getElementsList().get(i).setShape(shapeQ8); }

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E1") {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>(); hashtruefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvtruefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);
				} else if (e == "E4") {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>(); hashfalsetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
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

		DoublePointValues dpvn9 = new DoublePointValues(); dpvn9.addPointValue(0); dpvn9.addPointValue(1000);
		DoublePointValues dpvn10 = new DoublePointValues(); dpvn10.addPointValue(382.68343236509); dpvn10.addPointValue(923.879532511287);
		DoublePointValues dpvn11 = new DoublePointValues(); dpvn11.addPointValue(707.106781186547); dpvn11.addPointValue(707.106781186548);
		DoublePointValues dpvn12 = new DoublePointValues(); dpvn12.addPointValue(923.879532511287); dpvn12.addPointValue(382.68343236509);
		DoublePointValues dpvn1 = new DoublePointValues(); dpvn1.addPointValue(1000); dpvn1.addPointValue(6.1257422745431E-14);

		// ------------------------------------	

		ElementLoad elmLoad5 = new ElementLineLoad();
		PointLoad ptLoade5n9 = new PointLoad(); ptLoade5n9.setLoad(dpvn9); elmLoad5.add(ptLoade5n9);
		PointLoad ptLoade5n11 = new PointLoad(); ptLoade5n11.setLoad(dpvn11); elmLoad5.add(ptLoade5n11);
		PointLoad ptLoade5n10 = new PointLoad(); ptLoade5n10.setLoad(dpvn10); elmLoad5.add(ptLoade5n10);
		elmLoad5.initShape();
		load.addLineLoad(model.getElement("E5"), elmLoad5);

		ElementLoad elmLoad6 = new ElementLineLoad();
		PointLoad ptLoade6n11 = new PointLoad(); ptLoade6n11.setLoad(dpvn11); elmLoad6.add(ptLoade6n11);
		PointLoad ptLoade6n1 = new PointLoad(); ptLoade6n1.setLoad(dpvn1); elmLoad6.add(ptLoade6n1);
		PointLoad ptLoade6n12 = new PointLoad(); ptLoade6n12.setLoad(dpvn12); elmLoad6.add(ptLoade6n12);
		elmLoad6.initShape();
		load.addLineLoad(model.getElement("E6"), elmLoad6);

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
	public void testAssemble4() {

		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");

		// ----------------------------------------------------------------------------------------------------------------
		// Defining the initial fields
		
		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();			
		
		IVector vInitialStress1 = new IVector(iDIV);		
		vInitialStress1.setElement(0, 587.3);
		vInitialStress1.setElement(1, -587.3);
		vInitialStress1.setElement(2, 1283.8 / 2);
		//vInitialStress1.setElement(2, -70.5);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialStress1);
		
		// ----------------------------------------------------------------------------------------------------------------
		
		IMatrix mE = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());
		mE = mE.inverse();
		
		IVector vInitialStrain1 = mE.mul(vInitialStress1);		
		
		HashMap<String, IVector> initialFieldStrain = new HashMap<String, IVector>();
		initialFieldStrain.put("Ni1", vInitialStrain1);

		// ----------------------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		// With initial stress field.		
		Object[] setA = new Object[6]; setA[0] = eAssembler; setA[1] =  srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		//Object[] setD = new Object[6]; setD[0] = iAssembler; setD[1] =  srProblemDriver; setD[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setD[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setD[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setD[5] = initialFieldStress; sets.add(setD);
		Object[] setG = new Object[6]; setG[0] = eAssembler; setG[1] =  srProblemDriver; setG[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setG[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setG[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setG[5] = initialFieldStrain; sets.add(setG);
		//Object[] setJ = new Object[6]; setJ[0] = iAssembler; setJ[1] =  srProblemDriver; setJ[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setJ[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setJ[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setJ[5] = initialFieldStrain; sets.add(setJ);
		
		
		//Object[] setB = new Object[6]; setB[0] = eAssembler; setB[1] =   cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		//Object[] setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);		
				
		//Object[] setE = new Object[6]; setE[0] = iAssembler; setE[1] =   cProblemDriver; setE[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setE[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setE[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setE[5] = initialFieldStress; sets.add(setE);
		//Object[] setF = new Object[6]; setF[0] = iAssembler; setF[1] = rbmProblemDriver; setF[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setF[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setF[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setF[5] = initialFieldStress; sets.add(setF);
		
		//Object[] setH = new Object[6]; setH[0] = eAssembler; setH[1] =   cProblemDriver; setH[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setH[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setH[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setH[5] = initialFieldStrain; sets.add(setH);
		//Object[] setI = new Object[6]; setI[0] = eAssembler; setI[1] = rbmProblemDriver; setI[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setI[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setI[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setI[5] = initialFieldStrain; sets.add(setI);
		
		//Object[] setK = new Object[6]; setK[0] = iAssembler; setK[1] =   cProblemDriver; setK[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setK[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setK[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setK[5] = initialFieldStrain; sets.add(setK);
		//Object[] setL = new Object[6]; setL[0] = iAssembler; setL[1] = rbmProblemDriver; setL[2] = BemProblemDriver.DISP_BIE_INITIAL_STRAIN; setL[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRAIN; setL[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN; setL[5] = initialFieldStrain; sets.add(setL);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-5);
		
		// ----------------------------------------------------------------------------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();
		model.setInternalDisplacementSolutionOnNodes(eSRInternalDisplacementSolution);
		
		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStressSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		srProblemDriver.setSecondBIE(BemProblemDriver.STRAIN_BIE_INITIAL_STRESS);
		IVector eSRStrainSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStrainSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model, 1e6);
		
		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);
		IVector eLocalRecoveryStressSolution = eAssembler.evaluateSecondBIEviaLocalRecovery();
		model.setSecondVariableSolutionOnNodes(eLocalRecoveryStressSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());		

		srProblemDriver.setSecondBIE(BemProblemDriver.STRAIN_BIE_INITIAL_STRESS);
		IVector eLocalRecoveryStrainSolution = eAssembler.evaluateSecondBIEviaLocalRecovery();
		model.setSecondVariableSolutionOnNodes(eLocalRecoveryStrainSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());
		
		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model, 1e6);

//		assertEquals("error", 1.0, 0.106945 / eSRBoundarySolution.getElement(0), 1e-3);
//		assertEquals("error", 1.0, 0.0835886 / eSRBoundarySolution.getElement(2), 1e-3);
//		assertEquals("error", 1.0, 0.0724168 / eSRBoundarySolution.getElement(4), 1e-3);
//		assertEquals("error", 1.0, 0.0800286 / eSRBoundarySolution.getElement(6), 1e-3);
//		assertEquals("error", 1.0, 0.0215629 / eSRBoundarySolution.getElement(7), 1e-3);
//		assertEquals("error", 1.0, 0.065559 / eSRBoundarySolution.getElement(8), 1e-3);
//		assertEquals("error", 1.0, 0.0280479 / eSRBoundarySolution.getElement(9), 1e-3);
//		assertEquals("error", 1.0, 0.0287067 / eSRBoundarySolution.getElement(10), 1e-3);
//		assertEquals("error", 1.0, 0.00609021 / eSRBoundarySolution.getElement(11), 1e-2);
//		assertEquals("error", 1.0, 0.000909977 / eSRBoundarySolution.getElement(13), 1e-2);
//		assertEquals("error", 1.0, 0.0139268 / eSRBoundarySolution.getElement(15), 1e-3);
//		assertEquals("error", 1.0, 0.0395891 / eSRBoundarySolution.getElement(17), 1e-3);
//		assertEquals("error", 1.0, 0.0367058 / eSRBoundarySolution.getElement(18), 1e-3);
//		assertEquals("error", 1.0, 0.0395915 / eSRBoundarySolution.getElement(19), 1e-3);
//		assertEquals("error", 1.0, 0.070906 / eSRBoundarySolution.getElement(20), 1e-3);
//		assertEquals("error", 1.0, 0.0353536 / eSRBoundarySolution.getElement(21), 1e-3);
//		assertEquals("error", 1.0, 0.0972464 / eSRBoundarySolution.getElement(22), 1e-3);
//		assertEquals("error", 1.0, 0.0235489 / eSRBoundarySolution.getElement(23), 1e-3);
//		
//		assertEquals("error", 1.0, 0.0634774 / eSRInternalDisplacementSolution.getElement(0), 1e-3);
//		assertEquals("error", 1.0, 0.0261358 / eSRInternalDisplacementSolution.getElement(1), 1e-3);
		
		IVector referenceStress = new IVector(39);
		
		referenceStress.setElement(0, -944.108);	referenceStress.setElement(1, 1044.97);		referenceStress.setElement(2, -8.03645);
		referenceStress.setElement(3, -264.315);	referenceStress.setElement(4, 1153.95);		referenceStress.setElement(5, 0);
		referenceStress.setElement(6, -15.8056);	referenceStress.setElement(7, 608.057);		referenceStress.setElement(8, -5.41182);
		referenceStress.setElement(9, 60.0041);		referenceStress.setElement(10, 349.729);	referenceStress.setElement(11, -144.863);
		referenceStress.setElement(12, 166.543);	referenceStress.setElement(13, 169.861);	referenceStress.setElement(14, -168.135);
		referenceStress.setElement(15, 615.006);	referenceStress.setElement(16, 105.518);	referenceStress.setElement(17, -254.744);
		referenceStress.setElement(18, 777.97);		referenceStress.setElement(19, 45.2984);	referenceStress.setElement(20, -4.63112);
		referenceStress.setElement(21, 902.504);	referenceStress.setElement(22, -463.302);	referenceStress.setElement(23, 0);
		referenceStress.setElement(24, 1539.32);	referenceStress.setElement(25, -884.974);	referenceStress.setElement(26, -11.2222);
		referenceStress.setElement(27, 1133.11);	referenceStress.setElement(28, -634.016);	referenceStress.setElement(29, -883.563);
		referenceStress.setElement(30, 39.0144);	referenceStress.setElement(31, 39.2851);	referenceStress.setElement(32, -1039.04);
		referenceStress.setElement(33, -720.962);	referenceStress.setElement(34, 626.352);	referenceStress.setElement(35, -673.657);
		referenceStress.setElement(36, 327.417);	referenceStress.setElement(37, 413.636);	referenceStress.setElement(38, -724.084);
		
		BEMTestsAuxiliaryClass.compareTwoVectors(referenceStress, eLocalRecoveryStressSolution, 5e-3, 0, 35);
		//BEMTestsAuxiliaryClass.compareTwoVectors(referenceStress, eLocalRecoveryStressSolution, 5e-3, 36, 38);

	}

}