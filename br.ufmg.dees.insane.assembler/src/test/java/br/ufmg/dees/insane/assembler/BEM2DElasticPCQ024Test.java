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
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.element.BemDomainCell;
import br.ufmg.dees.insane.model.bemModel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemSelfRegElasticity2D;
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
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/** A test of the class BemAssembler. Check the matrices CuuXu + CupXp = Np + Ep.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since July 2011
 */
public class BEM2DElasticPCQ024Test extends TestCase {

	private BemModel model = new BemModel();
	private BemAssembler assembler = new BemAssembler();

	/**  */	
	public void setUp() {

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

		BemNode n1 = new BemNode(new IPoint3d(10, 0)); n1.setLabel("N1"); model.add(n1); n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n2 = new BemNode(new IPoint3d(12.5, 0)); n2.setLabel("N2"); model.add(n2); n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n3 = new BemNode(new IPoint3d(15, 0)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n4 = new BemNode(new IPoint3d(17.5, 0)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n5 = new BemNode(new IPoint3d(20, 0)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n6 = new BemNode(new IPoint3d(19.6157056080646, 3.90180644032256)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n7 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n8 = new BemNode(new IPoint3d(16.6293922460509, 11.111404660392)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n9 = new BemNode(new IPoint3d(14.142135623731, 14.1421356237309)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n10 = new BemNode(new IPoint3d(11.111404660392, 16.6293922460509)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n11 = new BemNode(new IPoint3d(7.6536686473018, 18.4775906502257)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n12 = new BemNode(new IPoint3d(3.90180644032257, 19.6157056080646)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n13 = new BemNode(new IPoint3d(0, 20)); n13.setLabel("N13"); model.add(n13); n13.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n14 = new BemNode(new IPoint3d(0, 17.5)); n14.setLabel("N14"); model.add(n14); n14.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n15 = new BemNode(new IPoint3d(0, 15)); n15.setLabel("N15"); model.add(n15); n15.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n16 = new BemNode(new IPoint3d(0, 12.5)); n16.setLabel("N16"); model.add(n16); n16.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n17 = new BemNode(new IPoint3d(0, 10)); n17.setLabel("N17"); model.add(n17); n17.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n18 = new BemNode(new IPoint3d(1.95090322016128, 9.8078528040323)); n18.setLabel("N18"); model.add(n18); n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n19 = new BemNode(new IPoint3d(3.8268343236509, 9.23879532511287)); n19.setLabel("N19"); model.add(n19); n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n20 = new BemNode(new IPoint3d(5.55570233019602, 8.31469612302545)); n20.setLabel("N20"); model.add(n20); n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n21 = new BemNode(new IPoint3d(7.07106781186547, 7.07106781186548)); n21.setLabel("N21"); model.add(n21); n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n22 = new BemNode(new IPoint3d(8.31469612302545, 5.55570233019602)); n22.setLabel("N22"); model.add(n22); n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n23 = new BemNode(new IPoint3d(9.23879532511287, 3.8268343236509)); n23.setLabel("N23"); model.add(n23); n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n24 = new BemNode(new IPoint3d(9.8078528040323, 1.95090322016128)); n24.setLabel("N24"); model.add(n24); n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		// INTERNAL NODES		

		BemNode ni1 = new BemNode(new IPoint3d(14.7117792060485, 2.92635483024192)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(11.5484941563911, 4.78354290456362)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(13.8581929876693, 5.74025148547635)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(16.1678918189475, 6.69696006638907)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(12.4720441845382, 8.33355349529403)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);
		BemNode ni6 = new BemNode(new IPoint3d(8.83883476483184, 8.83883476483184)); ni6.setLabel("Ni6"); ni6.setInternal(true); model.add(ni6);
		BemNode ni7 = new BemNode(new IPoint3d(10.6066017177982, 10.6066017177982)); ni7.setLabel("Ni7"); ni7.setInternal(true); model.add(ni7);
		BemNode ni8 = new BemNode(new IPoint3d(12.3743686707646, 12.3743686707646)); ni8.setLabel("Ni8"); ni8.setInternal(true); model.add(ni8);
		BemNode ni9 = new BemNode(new IPoint3d(8.33355349529403, 12.4720441845382)); ni9.setLabel("Ni9"); ni9.setInternal(true); model.add(ni9);
		BemNode ni10 = new BemNode(new IPoint3d(4.78354290456362, 11.5484941563911)); ni10.setLabel("Ni10"); ni10.setInternal(true); model.add(ni10);
		BemNode ni11 = new BemNode(new IPoint3d(5.74025148547635, 13.8581929876693)); ni11.setLabel("Ni11"); ni11.setInternal(true); model.add(ni11);
		BemNode ni12 = new BemNode(new IPoint3d(6.69696006638907, 16.1678918189475)); ni12.setLabel("Ni12"); ni12.setInternal(true); model.add(ni12);
		BemNode ni13 = new BemNode(new IPoint3d(2.92635483024192, 14.7117792060485)); ni13.setLabel("Ni13"); ni13.setInternal(true); model.add(ni13);
		
		BemNode nisr1 = new BemNode(new IPoint3d(16.6298315852032, 6.88830178257162)); nisr1.setLabel("Nisr1"); nisr1.setInternal(true); model.add(nisr1);
		BemNode nisr2 = new BemNode(new IPoint3d(17.5537111177144, 7.27098521493671)); nisr2.setLabel("Nisr2"); nisr2.setInternal(true); model.add(nisr2);
		BemNode nisr3 = new BemNode(new IPoint3d(18.3852026969746, 7.61540030406529)); nisr3.setLabel("Nisr3"); nisr3.setInternal(true); model.add(nisr3);
		BemNode nisr4 = new BemNode(new IPoint3d(18.4766667706932, 7.65328596386943)); nisr4.setLabel("Nisr4"); nisr4.setInternal(true); model.add(nisr4);
		BemNode nisr5 = new BemNode(new IPoint3d(18.4775897263462, 7.65366826461836)); nisr5.setLabel("Nisr5"); nisr5.setInternal(true); model.add(nisr5);
		BemNode nisr6 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); nisr6.setLabel("Nisr6"); nisr6.setInternal(true); model.add(nisr6);

		// ------------------------------------

		BemProblemDriver problemDriver = new BemSelfRegElasticity2D();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2DPlaneStrain());
		((BemProblemDriver) problemDriver).setIntegrationCriteria(new BemIntegrationCriterionBeer());

		AnalysisModel am = new BemPlaneStrain();

		Shape shapeL3 = new L3type2();
		Shape shapeQ8 = new Q8type2();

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

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n11); el6.addNode(n13); el6.addNode(n12); model.add(el6);
		Element el7 = new BemBoundaryElement(); el7.setLabel("E7"); el7.addNode(n13); el7.addNode(n15); el7.addNode(n14); model.add(el7);
		Element el8 = new BemBoundaryElement(); el8.setLabel("E8"); el8.addNode(n15); el8.addNode(n17); el8.addNode(n16); model.add(el8);
		Element el9 = new BemBoundaryElement(); el9.setLabel("E9"); el9.addNode(n17); el9.addNode(n19); el9.addNode(n18); model.add(el9);
		Element el10 = new BemBoundaryElement(); el10.setLabel("E10"); el10.addNode(n19); el10.addNode(n21); el10.addNode(n20); model.add(el10);
		Element el11 = new BemBoundaryElement(); el11.setLabel("E11"); el11.addNode(n21); el11.addNode(n23); el11.addNode(n22); model.add(el11);
		Element el12 = new BemBoundaryElement(); el12.setLabel("E12"); el12.addNode(n23); el12.addNode(n1); el12.addNode(n24); model.add(el12);

		// ------------------------------------

		Element cell1 = new BemDomainCell(); cell1.setLabel("C1"); cell1.addNode(n1); cell1.addNode(n3); cell1.addNode(ni3); cell1.addNode(n23); cell1.addNode(n2); cell1.addNode(ni1); cell1.addNode(ni2); cell1.addNode(n24); model.add(cell1);
		Element cell2 = new BemDomainCell(); cell2.setLabel("C2"); cell2.addNode(n3); cell2.addNode(n5); cell2.addNode(n7); cell2.addNode(ni3); cell2.addNode(n4); cell2.addNode(n6); cell2.addNode(ni4); cell2.addNode(ni1); model.add(cell2);
		Element cell3 = new BemDomainCell(); cell3.setLabel("C3"); cell3.addNode(n23); cell3.addNode(ni3); cell3.addNode(ni7); cell3.addNode(n21); cell3.addNode(ni2); cell3.addNode(ni5); cell3.addNode(ni6); cell3.addNode(n22); model.add(cell3);
		Element cell4 = new BemDomainCell(); cell4.setLabel("C4"); cell4.addNode(ni3); cell4.addNode(n7); cell4.addNode(n9); cell4.addNode(ni7); cell4.addNode(ni4); cell4.addNode(n8); cell4.addNode(ni8); cell4.addNode(ni5); model.add(cell4);
		Element cell5 = new BemDomainCell(); cell5.setLabel("C5"); cell5.addNode(n21); cell5.addNode(ni7); cell5.addNode(ni11); cell5.addNode(n19); cell5.addNode(ni6); cell5.addNode(ni9); cell5.addNode(ni10); cell5.addNode(n20); model.add(cell5);
		Element cell6 = new BemDomainCell(); cell6.setLabel("C6"); cell6.addNode(ni7); cell6.addNode(n9); cell6.addNode(n11); cell6.addNode(ni11); cell6.addNode(ni8); cell6.addNode(n10); cell6.addNode(ni12); cell6.addNode(ni9); model.add(cell6);
		Element cell7 = new BemDomainCell(); cell7.setLabel("C7"); cell7.addNode(n19); cell7.addNode(ni11); cell7.addNode(n15); cell7.addNode(n17); cell7.addNode(ni10); cell7.addNode(ni13); cell7.addNode(n16); cell7.addNode(n18); model.add(cell7);
		Element cell8 = new BemDomainCell(); cell8.setLabel("C8"); cell8.addNode(ni11); cell8.addNode(n11); cell8.addNode(n13); cell8.addNode(n15); cell8.addNode(ni12); cell8.addNode(n12); cell8.addNode(n14); cell8.addNode(ni13); model.add(cell8);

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
				if (e == "E1" || e == "E2") {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>(); hashtruefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvtruefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);
				} else if (e == "E7" || e == "E8") {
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

		DoublePointValues dpvn17 = new DoublePointValues(); dpvn17.addPointValue(0); dpvn17.addPointValue(1000);
		DoublePointValues dpvn18 = new DoublePointValues(); dpvn18.addPointValue(195.090322016128); dpvn18.addPointValue(980.78528040323);
		DoublePointValues dpvn19 = new DoublePointValues(); dpvn19.addPointValue(382.68343236509); dpvn19.addPointValue(923.879532511287);
		DoublePointValues dpvn20 = new DoublePointValues(); dpvn20.addPointValue(555.570233019602); dpvn20.addPointValue(831.469612302545);
		DoublePointValues dpvn21 = new DoublePointValues(); dpvn21.addPointValue(707.106781186547); dpvn21.addPointValue(707.106781186548);
		DoublePointValues dpvn22 = new DoublePointValues(); dpvn22.addPointValue(831.469612302545); dpvn22.addPointValue(555.570233019602);
		DoublePointValues dpvn23 = new DoublePointValues(); dpvn23.addPointValue(923.879532511287); dpvn23.addPointValue(382.68343236509);
		DoublePointValues dpvn24 = new DoublePointValues(); dpvn24.addPointValue(980.78528040323); dpvn24.addPointValue(195.090322016128);
		DoublePointValues dpvn1 = new DoublePointValues(); dpvn1.addPointValue(1000); dpvn1.addPointValue(6.1257422745431E-14);

		// ------------------------------------	

		ElementLoad elmLoad9 = new ElementLineLoad();
		PointLoad ptLoade9n17 = new PointLoad(); ptLoade9n17.setLoad(dpvn17); elmLoad9.add(ptLoade9n17);
		PointLoad ptLoade9n19 = new PointLoad(); ptLoade9n19.setLoad(dpvn19); elmLoad9.add(ptLoade9n19);
		PointLoad ptLoade9n18 = new PointLoad(); ptLoade9n18.setLoad(dpvn18); elmLoad9.add(ptLoade9n18);
		elmLoad9.initShape();
		load.addLineLoad(el9, elmLoad9);

		ElementLoad elmLoad10 = new ElementLineLoad();
		PointLoad ptLoade10n19 = new PointLoad(); ptLoade10n19.setLoad(dpvn19); elmLoad10.add(ptLoade10n19);
		PointLoad ptLoade10n21 = new PointLoad(); ptLoade10n21.setLoad(dpvn21); elmLoad10.add(ptLoade10n21);
		PointLoad ptLoade10n20 = new PointLoad(); ptLoade10n20.setLoad(dpvn20); elmLoad10.add(ptLoade10n20);
		elmLoad10.initShape();
		load.addLineLoad(el10, elmLoad10);

		ElementLoad elmLoad11 = new ElementLineLoad();
		PointLoad ptLoade11n21 = new PointLoad(); ptLoade11n21.setLoad(dpvn21); elmLoad11.add(ptLoade11n21);
		PointLoad ptLoade11n23 = new PointLoad(); ptLoade11n23.setLoad(dpvn23); elmLoad11.add(ptLoade11n23);
		PointLoad ptLoade11n22 = new PointLoad(); ptLoade11n22.setLoad(dpvn22); elmLoad11.add(ptLoade11n22);
		elmLoad11.initShape();
		load.addLineLoad(el11, elmLoad11);

		ElementLoad elmLoad12 = new ElementLineLoad();
		PointLoad ptLoade12n23 = new PointLoad(); ptLoade12n23.setLoad(dpvn23); elmLoad12.add(ptLoade12n23);
		PointLoad ptLoade12n1 = new PointLoad(); ptLoade12n1.setLoad(dpvn1); elmLoad12.add(ptLoade12n1);
		PointLoad ptLoade12n24 = new PointLoad(); ptLoade12n24.setLoad(dpvn24); elmLoad12.add(ptLoade12n24);
		elmLoad12.initShape();
		load.addLineLoad(el12, elmLoad12);		

		// ------------------------------------

		model.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		model.add(loadComb);

		// ------------------------------------

		assembler.setModel(model);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);

		assembler.assembleMatrices();

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);

		assembler.setXu(sel.getXVector());

		BEMTestsAuxiliaryClass.plotDTSSENF(model);

	}

	/** Assembler Test - Quadratic Elements - Solution.
	 * @throws Exception   */
	public void testAssembleQuadraticSol() throws Exception {

		IVector v = assembler.getXu();	 

		assertEquals("error", -1639.86, v.getElement(1), 1e-0);
		assertEquals("error", -919.504, v.getElement(5), 1e-0);
		assertEquals("error", -1193.2, v.getElement(3), 1e-0);
		assertEquals("error", -663.906, v.getElement(9), 1e-0);
		assertEquals("error", -770.948, v.getElement(7), 1e-0);

		assertEquals("error", -663.906, v.getElement(24), 1e-0);
		assertEquals("error", -919.504, v.getElement(28), 1e-0);
		assertEquals("error", -770.948, v.getElement(26), 1e-0);
		assertEquals("error", -1639.86, v.getElement(32), 1e-0);
		assertEquals("error", -1193.2, v.getElement(30), 1e-0);

		assertEquals("error", 0.0953342, v.getElement(0), 1e-5);
		assertEquals("error", 0.0801733, v.getElement(2), 1e-5);
		assertEquals("error", 0.0707817, v.getElement(4), 1e-5);
		assertEquals("error", 0.0646927, v.getElement(6), 1e-5);
		assertEquals("error", 0.0606696, v.getElement(8), 1e-5);

		assertEquals("error",  0.0594983, v.getElement(10), 1e-5);
		assertEquals("error", 0.0118426, v.getElement(11), 1e-5);
		assertEquals("error", 0.0560413, v.getElement(12), 1e-5);
		assertEquals("error", 0.0232182, v.getElement(13), 1e-5);
		assertEquals("error", 0.0504343, v.getElement(14), 1e-5);
		assertEquals("error", 0.0337022, v.getElement(15), 1e-5);
		assertEquals("error", 0.04289, v.getElement(16), 1e-5);		
		assertEquals("error", 0.04289, v.getElement(17), 1e-5);
		assertEquals("error", 0.0337022, v.getElement(18), 1e-5);
		assertEquals("error", 0.0504343, v.getElement(19), 1e-5);
		assertEquals("error", 0.0232182, v.getElement(20), 1e-5);
		assertEquals("error", 0.0560413, v.getElement(21), 1e-5);
		assertEquals("error", 0.0118426, v.getElement(22), 1e-5);
		assertEquals("error", 0.0594983, v.getElement(23), 1e-5);

		assertEquals("error",  0.0606696, v.getElement(25), 1e-5);
		assertEquals("error", 0.0646927, v.getElement(27), 1e-5);
		assertEquals("error", 0.0707817, v.getElement(29), 1e-5);
		assertEquals("error", 0.0801733, v.getElement(31), 1e-5);
		assertEquals("error", 0.0953342, v.getElement(33), 1e-5);		  

		assertEquals("error", 0.018567, v.getElement(34), 1e-5);
		assertEquals("error", 0.0935207, v.getElement(35), 1e-5);
		assertEquals("error", 0.0364637, v.getElement(36), 1e-5);
		assertEquals("error", 0.0880722, v.getElement(37), 1e-5);
		assertEquals("error", 0.0529493, v.getElement(38), 1e-5);
		assertEquals("error", 0.0792566, v.getElement(39), 1e-5);
		assertEquals("error", 0.067398, v.getElement(40), 1e-5);		
		assertEquals("error", 0.067398, v.getElement(41), 1e-5);
		assertEquals("error", 0.0792566, v.getElement(42), 1e-5);
		assertEquals("error", 0.0529493, v.getElement(43), 1e-5);
		assertEquals("error", 0.0880722, v.getElement(44), 1e-5);
		assertEquals("error", 0.0364637, v.getElement(45), 1e-5);
		assertEquals("error", 0.0935207, v.getElement(46), 1e-5);
		assertEquals("error", 0.018567, v.getElement(47), 1e-5);
		
		v = (IVector) ((BemNode) model.getNode("N1")).getDgn().getRepresentation().getPreviousVariables("STRESSES");
		assertEquals("error", 1, -955.211899 / v.getElement(0), 1e-5);
		assertEquals("error", 1,  1655.03619 / v.getElement(1), 1e-5);
		assertEquals("error", 1, -30.3799252 / v.getElement(2), 1e-5);

	}

}
