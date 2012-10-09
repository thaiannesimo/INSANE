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

import org.junit.Ignore;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemSolid;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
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

/** A test of the class BemAssembler.
 * @author Filipe Emanuel
 * @since April 2012 */
@Ignore
public class BEM3DElasticLinearElementsTest extends TestCase {

	private BemModel model = new BemModel();
	private BemExplicit assembler = new BemExplicit();
	private FundamentalSolution fs = new Kelvin3D();
	private AnalysisModel am = new BemSolid();

	private LoadCase loadCase = new LoadCase();

	private boolean print = false;

	/**  */
	public void setUp() {

		model.setLabel((Thread.currentThread().getStackTrace())[1].getClassName());

		BooleanPointValues bpvtruetruetrue = new BooleanPointValues();
		bpvtruetruetrue.addPointValue(true);
		bpvtruetruetrue.addPointValue(true);
		bpvtruetruetrue.addPointValue(true);

		BooleanPointValues bpvfalsefalsefalse = new BooleanPointValues();
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(-5, 0, -10)); n1.setLabel("N1"); model.add(n1); n1.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n2 = new BemNode(new IPoint3d(5, 0, -10)); n2.setLabel("N2"); model.add(n2); n2.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n3 = new BemNode(new IPoint3d(5, 0, 10)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n4 = new BemNode(new IPoint3d(-5, 0, 10)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n5 = new BemNode(new IPoint3d(-5, 100, -10)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n6 = new BemNode(new IPoint3d(5, 100, -10)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n7 = new BemNode(new IPoint3d(5, 100, 10)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n8 = new BemNode(new IPoint3d(-5, 100, 10)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		BemNode ni1 = new BemNode(new IPoint3d(4.0, 99.0, 0)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(4.95, 99.95, 0)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(4.9995, 99.9995, 0)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);

		// ------------------------------------

		BemElement el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); el1.addNode(n3); el1.addNode(n4); model.add(el1);
		BemElement el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n2); el2.addNode(n6); el2.addNode(n7); el2.addNode(n3); model.add(el2);
		BemElement el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n6); el3.addNode(n2); el3.addNode(n1); model.add(el3);
		BemElement el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n5); el4.addNode(n1); el4.addNode(n4); el4.addNode(n8); model.add(el4);
		BemElement el5 = new BemElement(); el5.setLabel("E5"); el5.addNode(n4); el5.addNode(n3); el5.addNode(n7); el5.addNode(n8); model.add(el5);
		BemElement el6 = new BemElement(); el6.setLabel("E6"); el6.addNode(n6); el6.addNode(n5); el6.addNode(n8); el6.addNode(n7); model.add(el6);

		// ------------------------------------

		BemProblemDriver problemDriver = new BemProblemDriver();

		Shape shapeQ4 = new BQ4();

		ConstitutiveModel cm = new LinearElasticConstModel();
		
		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 20000.0);
		m.setMaterialValues(Material.POISSON, 0.32);				

		model.add(m);
		model.add(cm);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------		
		
		for (int i = 0; i < model.getElementsList().size(); i++) {

			String e = model.getElementsList().get(i).getLabel();
			BemElement be = (BemElement) model.getElementsList().get(i);

			be.setProblemDriver(problemDriver);
			be.setAnalysisModel(am);
			be.setShape(shapeQ4);

			for (int j = 0; j < be.getIncidence().size(); j++) {
				if (e == "E1") {
					HashMap<String, Object> hashfalsefalsefalse = new HashMap<String, Object>(); hashfalsefalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);	
					be.getIncidence().get(j).setElementNodeValues(hashfalsefalsefalse);
				} else {
					HashMap<String, Object> hashtruetruetrue = new HashMap<String, Object>(); hashtruetruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);	
					be.getIncidence().get(j).setElementNodeValues(hashtruetruetrue);				
				}
			}
			
			if (!be.isInternal()) { be.setActive(true); }
			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvL1 = new DoublePointValues(); dpvL1.addPointValue(0.0); dpvL1.addPointValue(0.0); dpvL1.addPointValue(5.0);

		// ------------------------------------	

		ElementLoad elmLoadL1 = new ElementAreaLoad();
		PointLoad ptLoadL11 = new PointLoad(); ptLoadL11.setLoad(dpvL1); elmLoadL1.add(ptLoadL11);
		PointLoad ptLoadL12 = new PointLoad(); ptLoadL12.setLoad(dpvL1); elmLoadL1.add(ptLoadL12);
		PointLoad ptLoadL13 = new PointLoad(); ptLoadL13.setLoad(dpvL1); elmLoadL1.add(ptLoadL13);
		PointLoad ptLoadL14 = new PointLoad(); ptLoadL14.setLoad(dpvL1); elmLoadL1.add(ptLoadL14);
		elmLoadL1.initShape();		

		load.addLineLoad(el6, elmLoadL1);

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

		assembler.setModel(model);
		assembler.setPrint(print);

	}

	/**  */
	public void testWriteResults() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();		
		problemDriver.setFormulation(BemProblemDriver.SELFREGULAR);
		problemDriver.setFirstBIE(BemProblemDriver.DISP_BIE);
		problemDriver.setSecondBIE(BemProblemDriver.STRESS_BIE);
		
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(assembler, problemDriver, loadCase);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);
		BEMTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eSRBoundarySolution, 1e-8, print);
		
		IVector eSRInternalDisplacementSolution = assembler.evaluateInternalDisplacements();
		model.setInternalDisplacementSolutionOnNodes(eSRInternalDisplacementSolution);
		BEMTestsAuxiliaryClass.compareTwoVectors(getInternalSolutionReference(), eSRInternalDisplacementSolution, 1e-8, print);
		
		IVector eSRStressSolution = assembler.evaluateSecondBIE();
		model.setSecondVariableSolutionOnNodes(eSRStressSolution, problemDriver.getSecondBIEVariableLabel());
		BEMTestsAuxiliaryClass.compareTwoVectors(getStressSolutionReference(), eSRStressSolution, 1e-8, print);

	}
	
	/**@return A vector.  */
	private IVector getBoundarySolutionReference() {
		
		IVector v = new IVector(24);
		
		v.setElement(0, -66.703993448771);
		v.setElement(1, -156.368005813038);
		v.setElement(2, -34.2097652220439);
		v.setElement(3, 66.7039934487696);
		v.setElement(4, -156.368005813025);
		v.setElement(5, -34.2097652220399);
		v.setElement(6, -66.7039934487717);
		v.setElement(7, 156.368005813039);
		v.setElement(8, -34.2097652220437);
		v.setElement(9, 66.7039934487693);
		v.setElement(10, 156.368005813025);
		v.setElement(11, -34.2097652220401);
		v.setElement(12, 0.00153455337634723);
		v.setElement(13, 0.0704231585079869);
		v.setElement(14, 0.664641563954464);
		v.setElement(15, -0.00153455337631141);
		v.setElement(16, 0.0704231585079855);
		v.setElement(17, 0.664641563954461);
		v.setElement(18, 0.0015345533763558);
		v.setElement(19, -0.070423158507988);
		v.setElement(20, 0.664641563954461);
		v.setElement(21, -0.00153455337630271);
		v.setElement(22, -0.0704231585079846);
		v.setElement(23, 0.664641563954465);
		
		return v;
		
	}
	
	/**@return A vector.  */
	private IVector getInternalSolutionReference() {
		
		IVector v = new IVector(9);
		
		v.setElement(0, -0.00568972161654591);
		v.setElement(1, 0.0224625393111283);
		v.setElement(2, 0.657166749228465);
		v.setElement(3, -0.00845094662459046);
		v.setElement(4, 0.0514251751890981);
		v.setElement(5, 0.664814249129979);
		v.setElement(6, -0.00859005172548035);
		v.setElement(7, 0.0530038759497535);
		v.setElement(8, 0.664905338266758);
		
		return v;
		
	}
	
	/**@return A vector.  */
	private IVector getStressSolutionReference() {
		
		IVector v = new IVector(66);
		
		v.setElement(0, 44.5682331352788);
		v.setElement(1, 48.4601629052634);
		v.setElement(2, 29.6425433906765);
		v.setElement(3, 18.4940657205805);
		v.setElement(4, 7.07809315585833);
		v.setElement(5, 26.2763957255692);
		v.setElement(6, 44.5682331352768);
		v.setElement(7, 48.4601629052599);
		v.setElement(8, 29.6425433906735);
		v.setElement(9, -18.4940657205791);
		v.setElement(10, -7.07809315585806);
		v.setElement(11, 26.2763957255678);
		v.setElement(12, -44.568233135279);
		v.setElement(13, -48.4601629052636);
		v.setElement(14, -29.6425433906765);
		v.setElement(15, 18.4940657205809);
		v.setElement(16, -7.07809315585843);
		v.setElement(17, 26.2763957255688);
		v.setElement(18, -44.5682331352767);
		v.setElement(19, -48.4601629052598);
		v.setElement(20, -29.6425433906735);
		v.setElement(21, -18.4940657205787);
		v.setElement(22, 7.07809315585799);
		v.setElement(23, 26.2763957255681);
		v.setElement(24, -2.41989980110556);
		v.setElement(25, 8.88730723671064);
		v.setElement(26, 0.717958700397693);
		v.setElement(27, 0.48120216421464);
		v.setElement(28, -0.644863761353856);
		v.setElement(29, 0.804643297640893);
		v.setElement(30, -2.41989980110619);
		v.setElement(31, 8.88730723670847);
		v.setElement(32, 0.717958700394161);
		v.setElement(33, -0.48120216421535);
		v.setElement(34, 0.644863761354215);
		v.setElement(35, 0.804643297633262);
		v.setElement(36, 2.41989980110606);
		v.setElement(37, -8.88730723670887);
		v.setElement(38, -0.717958700394129);
		v.setElement(39, 0.481202164214344);
		v.setElement(40, 0.644863761354713);
		v.setElement(41, 0.804643297631443);
		v.setElement(42, 2.41989980110571);
		v.setElement(43, -8.88730723671061);
		v.setElement(44, -0.717958700397148);
		v.setElement(45, -0.481202164214734);
		v.setElement(46, -0.644863761353358);
		v.setElement(47, 0.804643297635429);
		v.setElement(48, 0.903637950994665);
		v.setElement(49, 3.38715434058652);
		v.setElement(50, 1.58293343370108);
		v.setElement(51, -2.97185032751679);
		v.setElement(52, 0.547412911609923);
		v.setElement(53, 1.30085781623738);
		v.setElement(54, -1.71323774186287);
		v.setElement(55, 7.39583432574554);
		v.setElement(56, 0.591620225481486);
		v.setElement(57, -2.60574285152134);
		v.setElement(58, 0.911141175977106);
		v.setElement(59, 0.785154302836232);
		v.setElement(60, -1.96361724284497);
		v.setElement(61, 7.64591607915977);
		v.setElement(62, 0.841772580915497);
		v.setElement(63, -2.57785887102646);
		v.setElement(64, 0.920770336200191);
		v.setElement(65, 0.742946904988272);
		
		return v;
		
	}

}
