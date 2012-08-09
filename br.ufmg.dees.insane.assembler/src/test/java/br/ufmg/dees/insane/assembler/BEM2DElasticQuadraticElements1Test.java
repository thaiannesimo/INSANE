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
public class BEM2DElasticQuadraticElements1Test extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler eAssembler = new BemAssembler();
	private BemImplicitAssembler iAssembler = new BemImplicitAssembler();

	private BemProblemDriver srProblemDriver = new SelfRegularBem2D();
	private BemProblemDriver cProblemDriver = new DirectCPVBem2D();
	private BemProblemDriver rbmProblemDriver = new IndirectCPVBem2D();	

	private FundamentalSolution fs = new Kelvin2DPlaneStrain();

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

		AnalysisModel am = new BemPlaneStrain();

		Material m = new LinearElasticIsotropic();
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
	public void testAssemble1() {

		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		model.setProblemDriver(srProblemDriver);
		eAssembler.init();
		eAssembler.setLoading(loadCase);

		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStressSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		srProblemDriver.setSecondBIE(BemProblemDriver.STRAIN_BIE_INITIAL_STRESS);
		IVector eSRStrainSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStrainSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  / -1587.17, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -937.236, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -659.669, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) / -659.669, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -937.236, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) / -1587.17, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(0)  / 0.0951755, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(2)  / 0.0706651, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(4)  / 0.0605898, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(6)  / 0.0559365, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(7)  / 0.0232322, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(8)  / 0.0427812, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(9)  / 0.0427812, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(10) / 0.0232322, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(11) / 0.0559365, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(13) / 0.0605898, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(15) / 0.0706651, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(17) / 0.0951755, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(18) / 0.0362758, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(19) / 0.0880172, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(20) / 0.0672186, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(21) / 0.0672186, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(22) / 0.0880172, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(23) / 0.0362758, 1e-4);

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0) / 0.0498835, 1e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1) / 0.0498835, 1e-3);

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] set1 = new Object[5];
		set1[0] = eAssembler;
		set1[1] = srProblemDriver;
		set1[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set1[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set1[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set1);
		
		Object[] set2 = new Object[5];
		set2[0] = eAssembler;
		set2[1] = cProblemDriver;
		set2[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set2[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set2[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set2);
		
		Object[] set3 = new Object[5];
		set3[0] = eAssembler;
		set3[1] = rbmProblemDriver;
		set3[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set3[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set3[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set3);
		
		Object[] set4 = new Object[5];
		set4[0] = iAssembler;
		set4[1] = srProblemDriver;
		set4[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set4[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set4[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set4);
		
		Object[] set5 = new Object[5];
		set5[0] = iAssembler;
		set5[1] = cProblemDriver;
		set5[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set5[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set5[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set5);
		
		Object[] set6 = new Object[5];
		set6[0] = iAssembler;
		set6[1] = rbmProblemDriver;
		set6[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set6[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set6[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set6);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-6);

	}

	/**  */
	public void testAssemble2() {

		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");

		// --------------------------------------------
		// Defining the initial field

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		
		IVector vInitialField = new IVector(iDIV);
		vInitialField.setElement(0, 0.0);
		vInitialField.setElement(1, 0.0);
		vInitialField.setElement(2, 10000.0);
		
		HashMap<String, IVector> initialField = new HashMap<String, IVector>();
		initialField.put("Ni1", vInitialField);

		// --------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		model.setProblemDriver(srProblemDriver);
		eAssembler.init();
		eAssembler.setLoading(loadCase);

		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialField);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  /  1307.63, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -1646.02, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -757.717, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) / -757.717, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -1646.02, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) /  1307.63, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(0)  / -0.0754769, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(2)  / -0.0999796, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(4)  / -0.125782 , 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(6)  / -0.0443677, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(7)  /  0.0380521, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(8)  /  0.0741123, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(9)  /  0.0741123, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(10) /  0.0380521, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(11) / -0.0443677, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(13) / -0.125782 , 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(15) / -0.0999796, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(17) / -0.0754769, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(18) / -0.0116164, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(19) / -0.064641 , 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(20) / -0.0425241, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(21) / -0.0425241, 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(22) / -0.064641 , 5e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(23) / -0.0116164, 5e-4);

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0) / 0.0103378, 1e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1) / 0.0103378, 1e-3);

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] set1 = new Object[5];
		set1[0] = eAssembler;
		set1[1] = srProblemDriver;
		set1[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set1[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set1[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set1);
		
		Object[] set2 = new Object[5];
		set2[0] = eAssembler;
		set2[1] = cProblemDriver;
		set2[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set2[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set2[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set2);
		
		Object[] set3 = new Object[5];
		set3[0] = eAssembler;
		set3[1] = rbmProblemDriver;
		set3[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set3[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set3[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set3);
		
		Object[] set4 = new Object[5];
		set4[0] = iAssembler;
		set4[1] = srProblemDriver;
		set4[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set4[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set4[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set4);
		
		Object[] set5 = new Object[5];
		set5[0] = iAssembler;
		set5[1] = cProblemDriver;
		set5[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set5[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set5[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set5);
		
		Object[] set6 = new Object[5];
		set6[0] = iAssembler;
		set6[1] = rbmProblemDriver;
		set6[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set6[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set6[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set6);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-6);

	}

	/**  */
	public void testAssemble3() {

		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");

		// --------------------------------------------
		// Defining the initial field

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		
		IVector vInitialField1 = new IVector(iDIV);		
		vInitialField1.setElement(0, 5000.0);
		vInitialField1.setElement(1, 0.0);
		vInitialField1.setElement(2, 0.0);

		IVector vInitialField2 = new IVector(iDIV);		
		vInitialField2.setElement(0, 0.0);
		vInitialField2.setElement(1, 5000.0);
		vInitialField2.setElement(2, 0.0);
		
		HashMap<String, IVector> initialField = new HashMap<String, IVector>();
		initialField.put("N1", vInitialField1);
		initialField.put("N2", vInitialField1);
		initialField.put("N3", vInitialField1);
		initialField.put("N4", vInitialField1);
		initialField.put("N12", vInitialField1);
		initialField.put("N6", vInitialField2);
		initialField.put("N7", vInitialField2);
		initialField.put("N8", vInitialField2);
		initialField.put("N9", vInitialField2);
		initialField.put("N10", vInitialField2);

		// --------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		model.setProblemDriver(srProblemDriver);
		eAssembler.init();
		eAssembler.setLoading(loadCase);

		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialField);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  / -417.588, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -904.49 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -1908.61, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) / -1908.61, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -904.49 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) / -417.588, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(0)  / -0.0150606, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(2)  /  0.083354 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(4)  /  0.18939  , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(6)  /  0.105227 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(7)  / -0.0284694, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(8)  / -0.0514427, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(9)  / -0.0514427, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(10) / -0.0284694, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(11) /  0.105227 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(13) /  0.18939  , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(15) /  0.083354 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(17) / -0.0150606, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(18) / -0.0183603, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(19) / -0.0376361, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(20) / -0.0354903, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(21) / -0.0354903, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(22) / -0.0376361, 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(23) / -0.0183603, 1e-3);

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0) / -0.039614, 1e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1) / -0.039614, 1e-3);

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] set1 = new Object[5];
		set1[0] = eAssembler;
		set1[1] = srProblemDriver;
		set1[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set1[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set1[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set1);
		
		Object[] set2 = new Object[5];
		set2[0] = eAssembler;
		set2[1] = cProblemDriver;
		set2[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set2[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set2[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set2);
		
		Object[] set3 = new Object[5];
		set3[0] = eAssembler;
		set3[1] = rbmProblemDriver;
		set3[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set3[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set3[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set3);
		
		Object[] set4 = new Object[5];
		set4[0] = iAssembler;
		set4[1] = srProblemDriver;
		set4[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set4[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set4[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set4);
		
		Object[] set5 = new Object[5];
		set5[0] = iAssembler;
		set5[1] = cProblemDriver;
		set5[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set5[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set5[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set5);
		
		Object[] set6 = new Object[5];
		set6[0] = iAssembler;
		set6[1] = rbmProblemDriver;
		set6[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set6[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set6[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set6);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-6);

	}
	
	/**  */
	public void testAssemble4() {

		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");

		// --------------------------------------------
		// Defining the initial fields

		int iDIV = model.getGlobalAnalysisModel().getNumberOfDualInternalVariables();
		
		IVector vInitialFieldStress = new IVector(iDIV);		
		vInitialFieldStress.setElement(0, 587.3);
		vInitialFieldStress.setElement(1, -587.3);
		vInitialFieldStress.setElement(2, 1283.8);

		IVector vInitialFieldStrain = new IVector(iDIV);		
		vInitialFieldStrain.setElement(0, 0.02737477677150762);
		vInitialFieldStrain.setElement(1, -0.02737477677150762);
		vInitialFieldStrain.setElement(2, 0.059839500117932036);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialFieldStress);
		
		HashMap<String, IVector> initialFieldStrain = new HashMap<String, IVector>();
		initialFieldStrain.put("Ni1", vInitialFieldStrain);

		// --------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();
		
//		model.init();
//		eAssembler.numberEquations();
//		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		
		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStressSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		srProblemDriver.setSecondBIE(BemProblemDriver.STRAIN_BIE_INITIAL_STRESS);
		IVector eSRStrainSolution = eAssembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStrainSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		//BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

		assertEquals("error", 1.0, 0.106945 / eSRBoundarySolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, 0.0835886 / eSRBoundarySolution.getElement(2), 1e-3);
		assertEquals("error", 1.0, 0.0724168 / eSRBoundarySolution.getElement(4), 1e-3);
		assertEquals("error", 1.0, 0.0800286 / eSRBoundarySolution.getElement(6), 1e-3);
		assertEquals("error", 1.0, 0.0215629 / eSRBoundarySolution.getElement(7), 1e-3);
		assertEquals("error", 1.0, 0.065559 / eSRBoundarySolution.getElement(8), 1e-3);
		assertEquals("error", 1.0, 0.0280479 / eSRBoundarySolution.getElement(9), 1e-3);
		assertEquals("error", 1.0, 0.0287067 / eSRBoundarySolution.getElement(10), 1e-3);
		assertEquals("error", 1.0, 0.00609021 / eSRBoundarySolution.getElement(11), 1e-2);
		assertEquals("error", 1.0, 0.000909977 / eSRBoundarySolution.getElement(13), 1e-2);
		assertEquals("error", 1.0, 0.0139268 / eSRBoundarySolution.getElement(15), 1e-3);
		assertEquals("error", 1.0, 0.0395891 / eSRBoundarySolution.getElement(17), 1e-3);
		assertEquals("error", 1.0, 0.0367058 / eSRBoundarySolution.getElement(18), 1e-3);
		assertEquals("error", 1.0, 0.0395915 / eSRBoundarySolution.getElement(19), 1e-3);
		assertEquals("error", 1.0, 0.070906 / eSRBoundarySolution.getElement(20), 1e-3);
		assertEquals("error", 1.0, 0.0353536 / eSRBoundarySolution.getElement(21), 1e-3);
		assertEquals("error", 1.0, 0.0972464 / eSRBoundarySolution.getElement(22), 1e-3);
		assertEquals("error", 1.0, 0.0235489 / eSRBoundarySolution.getElement(23), 1e-3);
		
		assertEquals("error", 1.0, 0.0634774 / eSRInternalDisplacementSolution.getElement(0), 1e-3);
		assertEquals("error", 1.0, 0.0261358 / eSRInternalDisplacementSolution.getElement(1), 1e-3);
		
//		assertEquals("error", 1.0, -944.108 / eSRStressSolution.getElement(0), 1e-2);	assertEquals("error", 1.0, 1044.97 / eSRStressSolution.getElement(1), 1e-2);	assertEquals("error", 1.0, -8.03645 / eSRStressSolution.getElement(2), 1e-2);
//		assertEquals("error", 1.0, -264.315 / eSRStressSolution.getElement(3), 1e-2);	assertEquals("error", 1.0, 1153.95 / eSRStressSolution.getElement(4), 1e-2);	assertEquals("error", 1.0, 0 / eSRStressSolution.getElement(5), 1e-2);
//		assertEquals("error", 1.0, -15.8056 / eSRStressSolution.getElement(6), 1e-2);	assertEquals("error", 1.0, 608.057 / eSRStressSolution.getElement(7), 1e-2);	assertEquals("error", 1.0, -5.41182 / eSRStressSolution.getElement(8), 1e-2);
//		assertEquals("error", 1.0, 60.0041 / eSRStressSolution.getElement(9), 1e-2);	assertEquals("error", 1.0, 349.729 / eSRStressSolution.getElement(10), 1e-2);	assertEquals("error", 1.0, -144.863 / eSRStressSolution.getElement(11), 1e-2);
//		assertEquals("error", 1.0, 166.543 / eSRStressSolution.getElement(12), 1e-2);	assertEquals("error", 1.0, 169.861 / eSRStressSolution.getElement(13), 1e-2);	assertEquals("error", 1.0, -168.135 / eSRStressSolution.getElement(14), 1e-2);
//		assertEquals("error", 1.0, 615.006 / eSRStressSolution.getElement(15), 1e-2);	assertEquals("error", 1.0, 105.518 / eSRStressSolution.getElement(16), 1e-2);	assertEquals("error", 1.0, -254.744 / eSRStressSolution.getElement(17), 1e-2);
//		assertEquals("error", 1.0, 777.97 / eSRStressSolution.getElement(18), 1e-2);	assertEquals("error", 1.0, 45.2984 / eSRStressSolution.getElement(19), 1e-2);	assertEquals("error", 1.0, -4.63112 / eSRStressSolution.getElement(20), 1e-2);
//		assertEquals("error", 1.0, 902.504 / eSRStressSolution.getElement(21), 1e-2);	assertEquals("error", 1.0, -463.302 / eSRStressSolution.getElement(22), 1e-2);	assertEquals("error", 1.0, 0 / eSRStressSolution.getElement(23), 1e-2);
//		assertEquals("error", 1.0, 1539.32 / eSRStressSolution.getElement(24), 1e-2);	assertEquals("error", 1.0, -884.974 / eSRStressSolution.getElement(25), 1e-2);	assertEquals("error", 1.0, -11.2222 / eSRStressSolution.getElement(26), 1e-2);
//		assertEquals("error", 1.0, 1133.11 / eSRStressSolution.getElement(27), 1e-2);	assertEquals("error", 1.0, -634.016 / eSRStressSolution.getElement(28), 1e-2);	assertEquals("error", 1.0, -883.563 / eSRStressSolution.getElement(29), 1e-2);
//		assertEquals("error", 1.0, 39.0144 / eSRStressSolution.getElement(30), 1e-2);	assertEquals("error", 1.0, 39.2851 / eSRStressSolution.getElement(31), 1e-2);	assertEquals("error", 1.0, -1039.04 / eSRStressSolution.getElement(32), 1e-2);
//		assertEquals("error", 1.0, -720.962 / eSRStressSolution.getElement(33), 1e-2);	assertEquals("error", 1.0, 626.352 / eSRStressSolution.getElement(34), 1e-2);	assertEquals("error", 1.0, -673.657 / eSRStressSolution.getElement(35), 1e-2);
//		assertEquals("error", 1.0, 327.417 / eSRStressSolution.getElement(36), 1e-2);	assertEquals("error", 1.0, 413.636 / eSRStressSolution.getElement(37), 1e-2);	assertEquals("error", 1.0, -724.084 / eSRStressSolution.getElement(38), 1e-2);

		//--------------------------------------------------------------------------------------------------

		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] set1 = new Object[5];
		set1[0] = eAssembler;
		set1[1] = srProblemDriver;
		set1[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set1[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set1[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set1);
		
		Object[] set2 = new Object[5];
		set2[0] = eAssembler;
		set2[1] = cProblemDriver;
		set2[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set2[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set2[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set2);
		
		Object[] set3 = new Object[5];
		set3[0] = eAssembler;
		set3[1] = rbmProblemDriver;
		set3[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set3[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set3[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set3);
		
		Object[] set4 = new Object[5];
		set4[0] = iAssembler;
		set4[1] = srProblemDriver;
		set4[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set4[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set4[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set4);
		
		Object[] set5 = new Object[5];
		set5[0] = iAssembler;
		set5[1] = cProblemDriver;
		set5[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set5[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set5[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set5);
		
		Object[] set6 = new Object[5];
		set6[0] = iAssembler;
		set6[1] = rbmProblemDriver;
		set6[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		set6[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS;
		set6[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS;
		sets.add(set6);
				
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		solutionsToCompare.add(BEMTestsAuxiliaryClass.INTERNALSOLUTION);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRESS);
		//solutionsToCompare.add(BEMTestsAuxiliaryClass.SECONDBIE_STRAIN);		
		
		BEMTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-6);
		
		//--------------------------------------------------------------------------------------------------
		
//		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRAIN);
//		IVector strainAsInitialFieldSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStrain);
//		model.setBoundarySolutionOnNodes(strainAsInitialFieldSRBoundarySolution);
//		IVector strainAsInitialFieldSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();
//		
//		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRAIN);		
//		IVector strainAsInitialFieldSRStressSolution = eAssembler.evaluateSecondBIE();
//		model.setSecondVariableSolutionOnNodes(strainAsInitialFieldSRStressSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());
//
//		srProblemDriver.setSecondBIE(BemProblemDriver.STRAIN_BIE_INITIAL_STRAIN);
//		IVector vstrainAsInitialFieldSRStrainSolution = eAssembler.evaluateSecondBIE();
//		model.setSecondVariableSolutionOnNodes(vstrainAsInitialFieldSRStrainSolution, ((BemProblemDriver) model.getProblemDriver()).getSecondBIEVariableLabel());

		//BEMTestsAuxiliaryClass.checkElasticStressStrainRelation(model);

//		assertEquals("error", 1.0, 0.106945 / strainAsInitialFieldSRBoundarySolution.getElement(0), 1e-3);
//		assertEquals("error", 1.0, 0.0835886 / strainAsInitialFieldSRBoundarySolution.getElement(2), 1e-3);
//		assertEquals("error", 1.0, 0.0724168 / strainAsInitialFieldSRBoundarySolution.getElement(4), 1e-3);
//		assertEquals("error", 1.0, 0.0800286 / strainAsInitialFieldSRBoundarySolution.getElement(6), 1e-3);
//		assertEquals("error", 1.0, 0.0215629 / strainAsInitialFieldSRBoundarySolution.getElement(7), 1e-3);
//		assertEquals("error", 1.0, 0.065559 / strainAsInitialFieldSRBoundarySolution.getElement(8), 1e-3);
//		assertEquals("error", 1.0, 0.0280479 / strainAsInitialFieldSRBoundarySolution.getElement(9), 1e-3);
//		assertEquals("error", 1.0, 0.0287067 / strainAsInitialFieldSRBoundarySolution.getElement(10), 1e-3);
//		assertEquals("error", 1.0, 0.00609021 / strainAsInitialFieldSRBoundarySolution.getElement(11), 1e-2);
//		assertEquals("error", 1.0, 0.000909977 / strainAsInitialFieldSRBoundarySolution.getElement(13), 1e-2);
//		assertEquals("error", 1.0, 0.0139268 / strainAsInitialFieldSRBoundarySolution.getElement(15), 1e-3);
//		assertEquals("error", 1.0, 0.0395891 / strainAsInitialFieldSRBoundarySolution.getElement(17), 1e-3);
//		assertEquals("error", 1.0, 0.0367058 / strainAsInitialFieldSRBoundarySolution.getElement(18), 1e-3);
//		assertEquals("error", 1.0, 0.0395915 / strainAsInitialFieldSRBoundarySolution.getElement(19), 1e-3);
//		assertEquals("error", 1.0, 0.070906 / strainAsInitialFieldSRBoundarySolution.getElement(20), 1e-3);
//		assertEquals("error", 1.0, 0.0353536 / strainAsInitialFieldSRBoundarySolution.getElement(21), 1e-3);
//		assertEquals("error", 1.0, 0.0972464 / strainAsInitialFieldSRBoundarySolution.getElement(22), 1e-3);
//		assertEquals("error", 1.0, 0.0235489 / strainAsInitialFieldSRBoundarySolution.getElement(23), 1e-3);
//		
//		assertEquals("error", 1.0, 0.0634774 / strainAsInitialFieldSRInternalDisplacementSolution.getElement(0), 1e-3);
//		assertEquals("error", 1.0, 0.0261358 / strainAsInitialFieldSRInternalDisplacementSolution.getElement(1), 1e-3);

	}

}