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
import br.ufmg.dees.insane.analysisModel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.ReissnerMindlinPlate;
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

/** A test for some BemAssembler classes.
 * @author Filipe Emanuel
 * @since October 2011 */
public class BEMReissnerMindlinTest24N extends TestCase {

	private BemModel model = new BemModel();

	private BemExplicit eAssembler = new BemExplicit();
	private BemProblemDriver problemDriver = new BemProblemDriver();

	private AnalysisModel am = new BemPlateReissnerMindlin();
	private FundamentalSolution fs = new ReissnerMindlinPlate();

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

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1"); n1.setNodeValues(Node.RESTRAINTS,  bpvtruetruetrue); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(0.5, 0.0)); n2.setLabel("N2"); n2.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(1.0, 0.0)); n3.setLabel("N3"); n3.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(1.5, 0.0)); n4.setLabel("N4"); n4.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(2.0, 0.0)); n5.setLabel("N5"); n5.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(2.5, 0.0)); n6.setLabel("N6"); n6.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(3.0, 0.0)); n7.setLabel("N7"); n7.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(3.5, 0.0)); n8.setLabel("N8"); n8.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n8);
		BemNode n9 = new BemNode(new IPoint3d(4.0, 0.0)); n9.setLabel("N9"); n9.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n9);
		BemNode n10 = new BemNode(new IPoint3d(4.0, 0.5)); n10.setLabel("N10"); n10.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n10);
		BemNode n11 = new BemNode(new IPoint3d(4.0, 1.0)); n11.setLabel("N11"); n11.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n11);
		BemNode n12 = new BemNode(new IPoint3d(4.0, 1.5)); n12.setLabel("N12"); n12.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n12);
		BemNode n13 = new BemNode(new IPoint3d(4.0, 2.0)); n13.setLabel("N13"); n13.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n13);
		BemNode n14 = new BemNode(new IPoint3d(3.5, 2.0)); n14.setLabel("N14"); n14.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n14);
		BemNode n15 = new BemNode(new IPoint3d(3.0, 2.0)); n15.setLabel("N15"); n15.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n15);
		BemNode n16 = new BemNode(new IPoint3d(2.5, 2.0)); n16.setLabel("N16"); n16.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n16);
		BemNode n17 = new BemNode(new IPoint3d(2.0, 2.0)); n17.setLabel("N17"); n17.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n17);
		BemNode n18 = new BemNode(new IPoint3d(1.5, 2.0)); n18.setLabel("N18"); n18.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n18);
		BemNode n19 = new BemNode(new IPoint3d(1.0, 2.0)); n19.setLabel("N19"); n19.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n19);
		BemNode n20 = new BemNode(new IPoint3d(0.5, 2.0)); n20.setLabel("N20"); n20.setNodeValues(Node.RESTRAINTS,  bpvfalsefalsefalse); model.add(n20);
		BemNode n21 = new BemNode(new IPoint3d(0.0, 2.0)); n21.setLabel("N21"); n21.setNodeValues(Node.RESTRAINTS,  bpvtruetruetrue); model.add(n21);
		BemNode n22 = new BemNode(new IPoint3d(0.0, 1.5)); n22.setLabel("N22"); n22.setNodeValues(Node.RESTRAINTS,  bpvtruetruetrue); model.add(n22);
		BemNode n23 = new BemNode(new IPoint3d(0.0, 1.0)); n23.setLabel("N23"); n23.setNodeValues(Node.RESTRAINTS,  bpvtruetruetrue); model.add(n23);
		BemNode n24 = new BemNode(new IPoint3d(0.0, 0.5)); n24.setLabel("N24"); n24.setNodeValues(Node.RESTRAINTS,  bpvtruetruetrue); model.add(n24);

		// ------------------------------------

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 25000000.0);
		m.setMaterialValues(Material.POISSON, 0.25);
		m.setMaterialValues("THICKNESS", 0.10);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Shape shapeL3 = new BL3();

		model.add(m);
		model.add(cm);
		model.add(shapeL3);
		model.setGlobalAnalysisModel(am);

		// ------------------------------------

		BemElement el1 = new BemElement();	el1.setLabel("E1");	el1.addNode(n1);  el1.addNode(n3);  el1.addNode(n2);  model.add(el1);
		BemElement el2 = new BemElement();	el2.setLabel("E2");	el2.addNode(n3);  el2.addNode(n5);  el2.addNode(n4);  model.add(el2);
		BemElement el3 = new BemElement();	el3.setLabel("E3");	el3.addNode(n5);  el3.addNode(n7);  el3.addNode(n6);  model.add(el3);
		BemElement el4 = new BemElement();	el4.setLabel("E4");	el4.addNode(n7);  el4.addNode(n9);  el4.addNode(n8);  model.add(el4);
		BemElement el5 = new BemElement();	el5.setLabel("E5");	el5.addNode(n9);  el5.addNode(n11); el5.addNode(n10); model.add(el5);
		BemElement el6 = new BemElement(); el6.setLabel("E6");	el6.addNode(n11); el6.addNode(n13); el6.addNode(n12); model.add(el6);
		BemElement el7 = new BemElement(); el7.setLabel("E7");	el7.addNode(n13); el7.addNode(n15); el7.addNode(n14); model.add(el7);
		BemElement el8 = new BemElement();	el8.setLabel("E8");	el8.addNode(n15); el8.addNode(n17); el8.addNode(n16);  model.add(el8);
		BemElement el9 = new BemElement();	el9.setLabel("E9");	el9.addNode(n17);  el9.addNode(n19); el9.addNode(n18); model.add(el9);
		BemElement el10 = new BemElement(); el10.setLabel("E10"); el10.addNode(n19); el10.addNode(n21); el10.addNode(n20); model.add(el10);
		BemElement el11 = new BemElement(); el11.setLabel("E11"); el11.addNode(n21); el11.addNode(n23); el11.addNode(n22); model.add(el11);
		BemElement el12 = new BemElement(); el12.setLabel("E12"); el12.addNode(n23); el12.addNode(n1); el12.addNode(n24); model.add(el12);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			
			String e = model.getElementsList().get(i).getLabel();
			BemElement be = (BemElement) model.getElementsList().get(i);

			be.setProblemDriver(problemDriver);
			be.setAnalysisModel(am);

			if (!be.isInternal()) { be.setShape(shapeL3); }

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E11" || e == "E12") {
					HashMap<String, Object> hash = new HashMap<String, Object>(); hash.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hash);
				} else {
					HashMap<String, Object> hash = new HashMap<String, Object>(); hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hash);		
				}				
			}

			if (!be.isInternal()) { be.setActive(true); }
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------		

		DoublePointValues dpv = new DoublePointValues(); dpv.addPointValue(0.0); dpv.addPointValue(0.0); dpv.addPointValue(-10.0);

		ElementLoad elmLoad = new ElementLineLoad();
		PointLoad ptLoad1 = new PointLoad(); ptLoad1.setLoad(dpv); elmLoad.add(ptLoad1); 
		PointLoad ptLoad2 = new PointLoad(); ptLoad2.setLoad(dpv); elmLoad.add(ptLoad2);
		PointLoad ptLoad3 = new PointLoad(); ptLoad3.setLoad(dpv); elmLoad.add(ptLoad3);
		elmLoad.initShape();
		load.addLineLoad(model.getElement("E5"), elmLoad);
		load.addLineLoad(model.getElement("E6"), elmLoad);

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
		eAssembler.setPrint(print);

	}

	/**  */
	public void testAssemble1() {

		if (print) {		
			System.out.println("\n------------------");
			System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
			System.out.println("------------------");
		}

		BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();	
		problemDriver.setFormulation(BemProblemDriver.INDIRECTCPV);
		problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE);
		IVector eSRBoundarySolution = BEMTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase);
		model.setBoundarySolutionOnNodes(eSRBoundarySolution);

		if (print) { System.out.print(BEMTestsAuxiliaryClass.printVector(eSRBoundarySolution, print)); }

		BEMTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eSRBoundarySolution, 1e-7, print);

	}
	
	/**@return A vector.  */
	private IVector getBoundarySolutionReference() {
		
		IVector v = new IVector(72);
		
		v.setElement(0, 12.2064334241881);
		v.setElement(1, 17.871769811383);
		v.setElement(2, 75.8107031825577);
		v.setElement(3, -0.00216559209322256);
		v.setElement(4, 0.00735987941802935);
		v.setElement(5, -0.00136957156777304);
		v.setElement(6, -0.00253481861361357);
		v.setElement(7, 0.0153696873002521);
		v.setElement(8, -0.00709599660137889);
		v.setElement(9, -0.00271981150465618);
		v.setElement(10, 0.0219686179318856);
		v.setElement(11, -0.016475639731349);
		v.setElement(12, -0.00259217797994587);
		v.setElement(13, 0.0273350519938007);
		v.setElement(14, -0.0288719073392014);
		v.setElement(15, -0.00254648695857012);
		v.setElement(16, 0.0311724746099589);
		v.setElement(17, -0.0435718147627451);
		v.setElement(18, -0.00352062720820167);
		v.setElement(19, 0.0337163924785399);
		v.setElement(20, -0.0597819095073574);
		v.setElement(21, -0.00223715032994412);
		v.setElement(22, 0.0350905487456261);
		v.setElement(23, -0.0772081540353794);
		v.setElement(24, 0.0100986556654342);
		v.setElement(25, 0.0288099907916679);
		v.setElement(26, -0.0931323941693092);
		v.setElement(27, 0.0321159237687606);
		v.setElement(28, 0.00608180887034489);
		v.setElement(29, -0.0951003006853394);
		v.setElement(30, 0.0387959095006782);
		v.setElement(31, 0.00407756031468437);
		v.setElement(32, -0.0980726186672023);
		v.setElement(33, 0.0354071938393161);
		v.setElement(34, 0.00947281921074834);
		v.setElement(35, -0.100819231464799);
		v.setElement(36, 0.0652361649699069);
		v.setElement(37, 0.0465898991485004);
		v.setElement(38, -0.112688173686197);
		v.setElement(39, -0.010616486871995);
		v.setElement(40, -0.0505581950644842);
		v.setElement(41, -0.0818800482559632);
		v.setElement(42, 0.000698685713498129);
		v.setElement(43, -0.0347256830844978);
		v.setElement(44, -0.0618415702622218);
		v.setElement(45, -0.00108193265812571);
		v.setElement(46, -0.0326016165990749);
		v.setElement(47, -0.0449539967481354);
		v.setElement(48, -0.00212950650151354);
		v.setElement(49, -0.0281621626364967);
		v.setElement(50, -0.0296358126171092);
		v.setElement(51, -0.00251686749945631);
		v.setElement(52, -0.0224766571305345);
		v.setElement(53, -0.0169006147938184);
		v.setElement(54, -0.0025734426141841);
		v.setElement(55, -0.0156676096742049);
		v.setElement(56, -0.00730604753860202);
		v.setElement(57, -0.00220135277616502);
		v.setElement(58, -0.00747789175629178);
		v.setElement(59, -0.00147849563773131);
		v.setElement(60, 0.681794690885629);
		v.setElement(61, -2.43810588613371);
		v.setElement(62, -217.690395749081);
		v.setElement(63, 66.7260027707252);
		v.setElement(64, 23.2862619001459);
		v.setElement(65, 49.0628570515345);
		v.setElement(66, -26.9473431714629);
		v.setElement(67, 0.00109465173015047);
		v.setElement(68, 60.9941061534096);
		v.setElement(69, 61.6852554043829);
		v.setElement(70, 10.0194514848075);
		v.setElement(71, -14.9452617192531);
		
		return v;
		
	}

}