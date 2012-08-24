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

/** A test of the class BemAssembler. Check the matrices CuuXu + CupXp = Np + Ep.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2011 */
public class BEM2DPotentialLinearElementsTest extends TestCase {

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
		BemNode n3 = new BemNode(new IPoint3d(5.0, 5.0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS, bpvfalse); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(0.0, 5.0)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS, bpvtrue); model.add(n4);

		BemNode ni1 = new BemNode(new IPoint3d(4.0, 4.0)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(4.5, 4.5)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(4.9, 4.9)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(4.999, 4.999)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(5.0, 5.0)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);

		// ------------------------------------

		AnalysisModel am = new BemHeatTransfer2D();

		Shape shapeL2 = new L2();
		BemSingularIntegrator w1D = new Weakly1DHuang();
		BemSingularIntegrator s1D = new Strongly1DGuiggianiCasalini();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();		
		m.setMaterialValues(Material.CONDUCTIVITY, 1.0);		

		model.add(m);
		model.add(cm);
		model.add(shapeL2);
		model.setGlobalAnalysisModel(am);
		// ------------------------------------

		Element el1 = new BemElement();	el1.setLabel("E1");	el1.addNode(n1); el1.addNode(n2); model.add(el1);
		Element el2 = new BemElement();	el2.setLabel("E2");	el2.addNode(n2); el2.addNode(n3); model.add(el2);
		Element el3 = new BemElement();	el3.setLabel("E3");	el3.addNode(n3); el3.addNode(n4); model.add(el3);
		Element el4 = new BemElement();	el4.setLabel("E4");	el4.addNode(n4); el4.addNode(n1); model.add(el4);

		// ------------------------------------
		
		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			model.getElementsList().get(i).setShape(shapeL2);
			((BemElement) model.getElementsList().get(i)).setIntWeaklySingular(w1D);
			((BemElement) model.getElementsList().get(i)).setIntStronglySingular(s1D);

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E4") {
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
		dpv.addPointValue(1);

		ElementLoad elmLoad2 = new ElementLineLoad();

		PointLoad ptLoad21 = new PointLoad();
		ptLoad21.setLoad(dpv);
		elmLoad2.add(ptLoad21);

		PointLoad ptLoad22 = new PointLoad();
		ptLoad22.setLoad(dpv);
		elmLoad2.add(ptLoad22);		

		elmLoad2.initShape();
		load.addLineLoad(el2, elmLoad2);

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

		assertEquals("error", 1.0, -1.0 / eSRBoundarySolution.getElement(0), 1e-5);
		assertEquals("error", 1.0,  5.0 / eSRBoundarySolution.getElement(1), 1e-5);		
		assertEquals("error", 1.0,  5.0 / eSRBoundarySolution.getElement(2), 1e-5);
		assertEquals("error", 1.0, -1.0 / eSRBoundarySolution.getElement(3), 1e-5);
		
		assertEquals("error", 1.0, 4.0     / eSRInternalNodesSolution.getElement(0), 1e-5);
		assertEquals("error", 1.0, 4.49985 / eSRInternalNodesSolution.getElement(1), 1e-5);		
		assertEquals("error", 1.0, 4.90283 / eSRInternalNodesSolution.getElement(2), 1e-5);
		assertEquals("error", 1.0, 4.99635 / eSRInternalNodesSolution.getElement(3), 1e-5);
		assertEquals("error", 1.0, 5.0     / eSRInternalNodesSolution.getElement(4), 1e-5);
		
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
