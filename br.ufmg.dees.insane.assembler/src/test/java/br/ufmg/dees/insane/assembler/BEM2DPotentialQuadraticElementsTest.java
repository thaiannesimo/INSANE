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
import br.ufmg.dees.insane.analysisModel.BemHeatTransfer2D;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Potential2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.integration.BemSingularIntegrator;
import br.ufmg.dees.insane.model.bemModel.integration.Strongly1DGuiggianiCasalini;
import br.ufmg.dees.insane.model.bemModel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.DirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.IndirectCPVBem;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegularBem;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BL3;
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

/** A test of the class BemAssembler. Check the matrices CuuXu + CupXp = Np + Ep.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2011 */
public class BEM2DPotentialQuadraticElementsTest extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler eAssembler = new BemAssembler();

	private BemProblemDriver srProblemDriver = new SelfRegularBem();
	private BemProblemDriver dCPVProblemDriver = new DirectCPVBem();
	private BemProblemDriver idCPVProblemDriver = new IndirectCPVBem();

	private FundamentalSolution fs = new Potential2D();

	private LoadCase loadCase = new LoadCase();
	
	private boolean print = false;

	/**  */
	public void setUp() {
		
		model.setLabel((Thread.currentThread().getStackTrace())[1].getClassName());

		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true);

		BooleanPointValues bpvfalse = new BooleanPointValues();
		bpvfalse.addPointValue(false);

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS, bpvtrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(5.0, 0.0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(10.0, 0.0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(15.0, 0.0)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(20.0, 0.0)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(20.0, 5.0)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(15.0, 10.0)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(10.0, 10.0)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n9);
		BemNode n10 = new BemNode(new IPoint3d(5.0, 10.0)); n10.setLabel("N10"); n10.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n10);
		BemNode n11 = new BemNode(new IPoint3d(0.0, 10.0)); n11.setLabel("N11"); n11.setNodeValues(Node.RESTRAINTS, bpvtrue); model.add(n11);
		BemNode n12 = new BemNode(new IPoint3d(0.0, 5.0)); n12.setLabel("N12"); n12.setNodeValues(Node.RESTRAINTS, bpvtrue); model.add(n12);
		
		BemNode ni1 = new BemNode(new IPoint3d(4.0, 4.0)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(4.5, 4.5)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(4.9, 4.9)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(4.999, 4.999)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(5.0, 5.0)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);

		// ------------------------------------

		AnalysisModel am = new BemHeatTransfer2D();

		Shape shapeL3 = new BL3();
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();		
		m.setMaterialValues(Material.CONDUCTIVITY, 1.0);		

		model.add(m);
		model.add(cm);
		model.add(shapeL3);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------
		
		Element el1 = new BemElement();	el1.setLabel("E1");	el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
		Element el2 = new BemElement();	el2.setLabel("E2");	el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
		Element el3 = new BemElement();	el3.setLabel("E3");	el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
		Element el4 = new BemElement();	el4.setLabel("E4");	el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
		Element el5 = new BemElement();	el5.setLabel("E5");	el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
		Element el6 = new BemElement();	el6.setLabel("E6");	el6.addNode(n11); el6.addNode(n1); el6.addNode(n12); model.add(el6);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			model.getElementsList().get(i).setShape(shapeL3);
			((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w1D);
			((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s1D);

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E6") {
					HashMap<String, Object> hashfalse = new HashMap<String, Object>(); hashfalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);
				} else {
					HashMap<String, Object> hashtrue = new HashMap<String, Object>(); hashtrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);		
				}				
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(5.0);

		ElementLoad elmLoad3 = new ElementLineLoad();

		PointLoad ptLoade3n5 = new PointLoad();
		ptLoade3n5.setLoad(dpv);
		elmLoad3.add(ptLoade3n5);

		PointLoad ptLoad5n7 = new PointLoad();
		ptLoad5n7.setLoad(dpv);
		elmLoad3.add(ptLoad5n7);

		PointLoad ptLoad5n6 = new PointLoad();		
		ptLoad5n6.setLoad(dpv);
		elmLoad3.add(ptLoad5n6);	

		elmLoad3.initShape();
		load.addLineLoad(el3, elmLoad3);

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
		dCPVProblemDriver.setFundamentalSolution(fs);
		idCPVProblemDriver.setFundamentalSolution(fs);

		eAssembler.setModel(model);

	}

	/**  */
	public void testAssemble1() {
		
		//System.out.println("\n------------------");
		//System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
		//System.out.println("------------------\n");
		
		HashMap<String, IVector> initialFieldStress = new HashMap<String, IVector>();

		srProblemDriver.setFirstBIE(BemProblemDriver.DISP_BIE_INITIAL_STRESS);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, srProblemDriver, loadCase, initialFieldStress);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		IVector eSRInternalNodesSolution = eAssembler.evaluateInternalDisplacements();

		assertEquals("error", 1.0,  -5 / eSRBoundarySolution.getElement(0), 1e-5);
		assertEquals("error", 1.0,  25 / eSRBoundarySolution.getElement(1), 1e-5);		
		assertEquals("error", 1.0,  50 / eSRBoundarySolution.getElement(2), 1e-5);
		assertEquals("error", 1.0,  75 / eSRBoundarySolution.getElement(3), 1e-5);
		assertEquals("error", 1.0, 100 / eSRBoundarySolution.getElement(4), 1e-5);
		assertEquals("error", 1.0, 100 / eSRBoundarySolution.getElement(5), 1e-5);
		assertEquals("error", 1.0, 100 / eSRBoundarySolution.getElement(6), 1e-5);
		assertEquals("error", 1.0,  75 / eSRBoundarySolution.getElement(7), 1e-5);
		assertEquals("error", 1.0,  50 / eSRBoundarySolution.getElement(8), 1e-5);
		assertEquals("error", 1.0,  25 / eSRBoundarySolution.getElement(9), 1e-5);
		assertEquals("error", 1.0,  -5 / eSRBoundarySolution.getElement(10), 1e-5);
		assertEquals("error", 1.0,  -5 / eSRBoundarySolution.getElement(11), 1e-5);
		
		assertEquals("error", 1.0, 20.0 / eSRInternalNodesSolution.getElement(0), 1e-5);
		assertEquals("error", 1.0, 22.5 / eSRInternalNodesSolution.getElement(1), 1e-5);		
		assertEquals("error", 1.0, 24.5 / eSRInternalNodesSolution.getElement(2), 1e-5);
		assertEquals("error", 1.0, 24.995 / eSRInternalNodesSolution.getElement(3), 1e-5);
		assertEquals("error", 1.0, 25.0 / eSRInternalNodesSolution.getElement(4), 1e-5);
		
		//--------------------------------------------------------------------------------------------------
		
		ArrayList<Object[]> sets = new ArrayList<Object[]>();
		
		Object[] set1 = new Object[3];
		set1[0] = eAssembler;
		set1[1] = srProblemDriver;
		set1[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		sets.add(set1);
		
		Object[] set2 = new Object[3];
		set2[0] = eAssembler;
		set2[1] = dCPVProblemDriver;
		set2[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		sets.add(set2);
		
		Object[] set3 = new Object[3];
		set3[0] = eAssembler;
		set3[1] = idCPVProblemDriver;
		set3[2] = BemProblemDriver.DISP_BIE_INITIAL_STRESS;
		sets.add(set3);
		
		ArrayList<String> solutionsToCompare = new ArrayList<String>();
		
		solutionsToCompare.add(BEMTestsAuxiliaryClass.BOUNDARYSOLUTION);
		
		BEMTestsAuxiliaryClass.compareSolutions(model, solutionsToCompare, sets, loadCase, 1e-8, print);

	}

}
