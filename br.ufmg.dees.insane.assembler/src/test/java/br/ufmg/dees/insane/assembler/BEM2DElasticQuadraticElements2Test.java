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

/** A test for some BemAssembler classes.
 * @author Filipe Emanuel
 * @since October 2011 */
public class BEM2DElasticQuadraticElements2Test extends TestCase {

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

		BemNode ni1 = new BemNode(new IPoint3d(3.36465, 12.557)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(6.5, 11.2583)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(9.19239, 9.19239)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(11.2583, 6.5)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(12.557, 3.36465)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);
		BemNode ni6 = new BemNode(new IPoint3d(14.4889, 3.88229)); ni6.setLabel("Ni6"); ni6.setInternal(true); model.add(ni6);
		BemNode ni7 = new BemNode(new IPoint3d(10.6066, 10.6066)); ni7.setLabel("Ni7"); ni7.setInternal(true); model.add(ni7);
		BemNode ni8 = new BemNode(new IPoint3d(3.88229, 14.4889)); ni8.setLabel("Ni8"); ni8.setInternal(true); model.add(ni8);
		BemNode ni9 = new BemNode(new IPoint3d(16.4207, 4.39992)); ni9.setLabel("Ni9"); ni9.setInternal(true); model.add(ni9);
		BemNode ni10 = new BemNode(new IPoint3d(14.7224, 8.5)); ni10.setLabel("Ni10"); ni10.setInternal(true); model.add(ni10);
		BemNode ni11 = new BemNode(new IPoint3d(12.0208, 12.0208)); ni11.setLabel("Ni11"); ni11.setInternal(true); model.add(ni11);
		BemNode ni12 = new BemNode(new IPoint3d(8.5, 14.7224)); ni12.setLabel("Ni12"); ni12.setInternal(true); model.add(ni12);
		BemNode ni13 = new BemNode(new IPoint3d(4.39992, 16.4207)); ni13.setLabel("Ni13"); ni13.setInternal(true); model.add(ni13);

		BemNode nisr1 = new BemNode(new IPoint3d(16.6298315852032, 6.88830178257162)); nisr1.setLabel("Nisr1"); nisr1.setInternal(true); model.add(nisr1);
		BemNode nisr2 = new BemNode(new IPoint3d(17.5537111177144, 7.27098521493671)); nisr2.setLabel("Nisr2"); nisr2.setInternal(true); model.add(nisr2);
		BemNode nisr3 = new BemNode(new IPoint3d(18.3852026969746, 7.61540030406529)); nisr3.setLabel("Nisr3"); nisr3.setInternal(true); model.add(nisr3);
		BemNode nisr4 = new BemNode(new IPoint3d(18.4766667706932, 7.65328596386943)); nisr4.setLabel("Nisr4"); nisr4.setInternal(true); model.add(nisr4);
		BemNode nisr5 = new BemNode(new IPoint3d(18.4775897263462, 7.65366826461836)); nisr5.setLabel("Nisr5"); nisr5.setInternal(true); model.add(nisr5);
		BemNode nisr6 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); nisr6.setLabel("Nisr6"); nisr6.setInternal(true); model.add(nisr6);

		// ------------------------------------

		AnalysisModel am = new BemPlaneStrain();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 200000.0);
		m.setMaterialValues(Material.POISSON, 0.3);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Shape shapeL3 = new BL3();
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();
		
		Shape shapeQ8 = new BQ8();
		BemSingularIntegrator w2D = new Weakly2D3DLachatWatson();
		BemSingularIntegrator s2D = new Strongly2D3DGaoDavies();		

		model.add(m);
		model.add(cm);
		model.add(shapeL3);
		model.add(shapeQ8);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------

		BemElement el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
		BemElement el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
		BemElement el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
		BemElement el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
		BemElement el5 = new BemElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
		BemElement el6 = new BemElement(); el6.setLabel("E6"); el6.addNode(n11); el6.addNode(n1); el6.addNode(n12); model.add(el6);

		// ------------------------------------

		BemElement cell1 = new BemElement(); cell1.setLabel("C1"); cell1.addNode(ni1); cell1.addNode(ni3); cell1.addNode(ni11); cell1.addNode(ni13); cell1.addNode(ni2); cell1.addNode(ni7); cell1.addNode(ni12); cell1.addNode(ni8); cell1.setInternal(true); model.add(cell1);
		BemElement cell2 = new BemElement(); cell2.setLabel("C2"); cell2.addNode(ni3); cell2.addNode(ni5); cell2.addNode(ni9); cell2.addNode(ni11); cell2.addNode(ni4); cell2.addNode(ni6); cell2.addNode(ni10); cell2.addNode(ni7); cell2.setInternal(true); model.add(cell2);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);

			if (!((BemElement) model.getElementsList().get(i)).isInternal()) {				
				model.getElementsList().get(i).setShape(shapeL3);
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w1D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s1D);				
				}			
			if (((BemElement) model.getElementsList().get(i)).isInternal()) {				
				model.getElementsList().get(i).setShape(shapeQ8);
				((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w2D);
				((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s2D);
			}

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
		
		// ----------------------------------------------------------------------------------------------------------------
		// Defining the initial fields
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();

		// ----------------------------------------------------------------------------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();

		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  / -1587.17 , 1e-3);		
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -937.236 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -659.669 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) / -659.669 , 1e-3);		
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -937.236 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) / -1587.17 , 1e-3);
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

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0)  / 0.0200535, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1)  / 0.0752496, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(2)  / 0.0389262, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(3)  / 0.0673623, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(4)  / 0.054916 , 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(5)  / 0.054916 , 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(6)  / 0.0673623, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(7)  / 0.0389262, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(8)  / 0.0752496, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(9)  / 0.0200535, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(10) / 0.0682283, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(11) / 0.0183557, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(12) / 0.0498835, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(13) / 0.0498835, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(14) / 0.0183557, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(15) / 0.0682283, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(16) / 0.0633681, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(17) / 0.0170642, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(18) / 0.0567873, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(19) / 0.032803 , 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(20) / 0.0463154, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(21) / 0.0463154, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(22) / 0.032803 , 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(23) / 0.0567873, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(24) / 0.0170642, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(25) / 0.0633681, 5e-3);

		assertEquals("error", 1.0, eSRStressSolution.getElement(0) / -879.622313, 1e-5);
		assertEquals("error", 1.0, eSRStressSolution.getElement(1) /  1630.42987, 1e-5);
		assertEquals("error", 1.0, eSRStressSolution.getElement(2) / -87.5082565, 1e-5);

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
		
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-7, print);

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
		vInitialField.setElement(0, -800.0);
		vInitialField.setElement(1, -800.0);
		vInitialField.setElement(2, 0.0);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialField);
		initialFieldStress.put("Ni3", vInitialField);
		initialFieldStress.put("Ni5", vInitialField);
		initialFieldStress.put("Ni10", vInitialField);
		initialFieldStress.put("Ni12", vInitialField);

		// --------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();
		
		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  / -1590.02 , 1e-3);		
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -933.625 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -671.959 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) / -671.959 , 1e-3);		
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -933.625 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) / -1590.02 , 1e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(0)  / 0.0939451, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(2)  / 0.0692504, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(4)  / 0.0591424, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(6)  / 0.0538814, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(7)  / 0.0228722, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(8)  / 0.0412399, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(9)  / 0.0412399, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(10) / 0.0228722, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(11) / 0.0538814, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(13) / 0.0591424, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(15) / 0.0692504, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(17) / 0.0939451, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(18) / 0.0361259, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(19) / 0.0870333, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(20) / 0.0667113, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(21) / 0.0667113, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(22) / 0.0870333, 1e-4);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(23) / 0.0361259, 1e-4);

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0)  / 0.0204324, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1)  / 0.0743058, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(2)  / 0.0385917, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(3)  / 0.0664369, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(4)  / 0.0547657, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(5)  / 0.0547657, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(6)  / 0.0664369, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(7)  / 0.0385917, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(8)  / 0.0743058, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(9)  / 0.0204324, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(10) / 0.0666603, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(11) / 0.0184146, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(12) / 0.0487595, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(13) / 0.0487595, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(14) / 0.0184146, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(15) / 0.0666603, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(16) / 0.0615761, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(17) / 0.0171359, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(18) / 0.0543646, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(19) / 0.0316285, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(20) / 0.0449018, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(21) / 0.0449018, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(22) / 0.0316285, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(23) / 0.0543646, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(24) / 0.0171359, 5e-3);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(25) / 0.0615761, 5e-3);

		assertEquals("error", 1.0, eSRStressSolution.getElement(19) / 54.9340 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(66) / 318.5927, 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(88) / 542.5610, 1e-3);
		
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
		
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-7, print);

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
		vInitialField1.setElement(0, -4000.0);
		vInitialField1.setElement(1, 0.0);
		vInitialField1.setElement(2, 0.0);
		
		IVector vInitialField2 = new IVector(iDIV);		
		vInitialField2.setElement(0, 0.0);
		vInitialField2.setElement(1, 5000.0);
		vInitialField2.setElement(2, 0.0);
		
		IVector vInitialField3 = new IVector(iDIV);		
		vInitialField3.setElement(0, 0.0);
		vInitialField3.setElement(1, 0.0);
		vInitialField3.setElement(2, -2000.0 / 2);
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();
		initialFieldStress.put("Ni1", vInitialField1);
		initialFieldStress.put("Ni8", vInitialField1);
		initialFieldStress.put("Ni12", vInitialField1);
		initialFieldStress.put("Ni3", vInitialField2);
		initialFieldStress.put("Ni7", vInitialField2);
		initialFieldStress.put("Ni11", vInitialField2);
		initialFieldStress.put("Ni4", vInitialField3);
		initialFieldStress.put("Ni6", vInitialField3);
		initialFieldStress.put("Ni9", vInitialField3);

		// --------------------------------------------

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalDisplacementSolution = eAssembler.evaluateInternalDisplacements();
		
		srProblemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE_INITIAL_STRESS);		
		IVector eSRStressSolution = eAssembler.evaluateSecondBIE();

		assertEquals("error", 1.0, eSRBoundarySolution.getElement(1)  / -1851.56  , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(3)  / -797.834  , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(5)  / -889.492  , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(12) /  146.782  , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(14) / -1400.8   , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(16) / -535.457  , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(0)  /  0.049177 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(2)  /  0.0223964, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(4)  /  0.0164963, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(6)  / -0.005724 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(7)  /  0.0235359, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(8)  / -0.002397 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(9)  /  0.0546859, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(10) /  0.0149257, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(11) /  0.118639 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(13) /  0.121297 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(15) /  0.133197 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(17) /  0.163383 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(18) /  0.0113683, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(19) /  0.141953 , 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(20) /  0.0138187, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(21) /  0.0889027, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(22) /  0.0367209, 5e-3);
		assertEquals("error", 1.0, eSRBoundarySolution.getElement(23) /  0.0377288, 5e-3);

		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(0)  / 0.027291 , 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(1)  / 0.135562 , 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(2)  / 0.0220941, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(3)  / 0.107378 , 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(4)  / 0.0132361, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(5)  / 0.0588193, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(6)  / 0.013949 , 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(7)  / 0.0380673, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(8)  / 0.0285653, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(9)  / 0.0233997, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(10) / 0.0249939, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(11) / 0.0170392, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(12) / -0.001682, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(13) / 0.0725437, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(14) / 0.0313467, 1e-2);
		assertEquals("error", 1.0, eSRInternalDisplacementSolution.getElement(15) / 0.13006  , 1e-2);

		assertEquals("error", 1.0, eSRStressSolution.getElement(4)  /  792.732 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(5)  / -30.690  , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(6)  /  147.128 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(37) / -372.684 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(38) / -446.333 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(39) /  34.9536 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(84) /  185.8147, 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(85) /  557.063 , 1e-3);
		assertEquals("error", 1.0, eSRStressSolution.getElement(86) / -355.459 , 1e-3);
		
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

		if (print) { System.out.println("\n\nC0 = SR & eAssembler & iStress | C1 = DCPV & eAssembler & iStress | C2 = IDCPV & eAssembler & iStress"); }

		sets.clear();		
		setA = new Object[6]; setA[0] = eAssembler; setA[1] =    srProblemDriver; setA[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setA[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setA[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setA[5] = initialFieldStress; sets.add(setA);
		setB = new Object[6]; setB[0] = eAssembler; setB[1] =  cProblemDriver; setB[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setB[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setB[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setB[5] = initialFieldStress; sets.add(setB);
		setC = new Object[6]; setC[0] = eAssembler; setC[1] = rbmProblemDriver; setC[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS; setC[3] = BemProblemDriver.STRESS_BIE_INITIAL_STRESS; setC[4] = BemProblemDriver.STRAIN_BIE_INITIAL_STRESS; setC[5] = initialFieldStress; sets.add(setC);
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-5, print);

	}

}