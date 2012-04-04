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
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemCell2D8Nodes;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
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
public class BEM2DElasticPCQ048Test extends TestCase {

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
		BemNode n2 = new BemNode(new IPoint3d(11.25, 0)); n2.setLabel("N2"); model.add(n2); n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n3 = new BemNode(new IPoint3d(12.5, 0)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n4 = new BemNode(new IPoint3d(13.75, 0)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n5 = new BemNode(new IPoint3d(15, 0)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n6 = new BemNode(new IPoint3d(16.25, 0)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n7 = new BemNode(new IPoint3d(17.5, 0)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n8 = new BemNode(new IPoint3d(18.75, 0)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n9 = new BemNode(new IPoint3d(20, 0)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		BemNode n10 = new BemNode(new IPoint3d(19.9036945334439, 1.96034280659121)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n11 = new BemNode(new IPoint3d(19.6157056080646, 3.90180644032256)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n12 = new BemNode(new IPoint3d(19.1388067146442, 5.80569354508925)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n13 = new BemNode(new IPoint3d(18.4775906502257, 7.6536686473018)); n13.setLabel("N13"); model.add(n13); n13.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n14 = new BemNode(new IPoint3d(17.6384252869671, 9.42793473651995)); n14.setLabel("N14"); model.add(n14); n14.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n15 = new BemNode(new IPoint3d(16.6293922460509, 11.111404660392)); n15.setLabel("N15"); model.add(n15); n15.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n16 = new BemNode(new IPoint3d(15.4602090672547, 12.6878656832729)); n16.setLabel("N16"); model.add(n16); n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n17 = new BemNode(new IPoint3d(14.142135623731, 14.1421356237309)); n17.setLabel("N17"); model.add(n17); n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n18 = new BemNode(new IPoint3d(12.6878656832729, 15.4602090672547)); n18.setLabel("N18"); model.add(n18); n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n19 = new BemNode(new IPoint3d(11.111404660392, 16.6293922460509)); n19.setLabel("N19"); model.add(n19); n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n20 = new BemNode(new IPoint3d(9.42793473651996, 17.6384252869671)); n20.setLabel("N20"); model.add(n20); n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n21 = new BemNode(new IPoint3d(7.6536686473018, 18.4775906502257)); n21.setLabel("N21"); model.add(n21); n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n22 = new BemNode(new IPoint3d(5.80569354508925, 19.1388067146442)); n22.setLabel("N22"); model.add(n22); n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n23 = new BemNode(new IPoint3d(3.90180644032257, 19.6157056080646)); n23.setLabel("N23"); model.add(n23); n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n24 = new BemNode(new IPoint3d(1.96034280659122, 19.9036945334439)); n24.setLabel("N24"); model.add(n24); n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n25 = new BemNode(new IPoint3d(0, 20)); n25.setLabel("N25"); model.add(n25); n25.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n26 = new BemNode(new IPoint3d(0, 18.75)); n26.setLabel("N26"); model.add(n26); n26.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n27 = new BemNode(new IPoint3d(0, 17.5)); n27.setLabel("N27"); model.add(n27); n27.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n28 = new BemNode(new IPoint3d(0, 16.25)); n28.setLabel("N28"); model.add(n28); n28.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n29 = new BemNode(new IPoint3d(0, 15)); n29.setLabel("N29"); model.add(n29); n29.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n30 = new BemNode(new IPoint3d(0, 13.75)); n30.setLabel("N30"); model.add(n30); n30.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n31 = new BemNode(new IPoint3d(0, 12.5)); n31.setLabel("N31"); model.add(n31); n31.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n32 = new BemNode(new IPoint3d(0, 11.25)); n32.setLabel("N32"); model.add(n32); n32.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n33 = new BemNode(new IPoint3d(0, 10)); n33.setLabel("N33"); model.add(n33); n33.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		BemNode n34 = new BemNode(new IPoint3d(0.980171403295606, 9.95184726672197)); n34.setLabel("N34"); model.add(n34); n34.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n35 = new BemNode(new IPoint3d(1.95090322016128, 9.8078528040323)); n35.setLabel("N35"); model.add(n35); n35.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n36 = new BemNode(new IPoint3d(2.90284677254462, 9.56940335732209)); n36.setLabel("N36"); model.add(n36); n36.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n37 = new BemNode(new IPoint3d(3.8268343236509, 9.23879532511287)); n37.setLabel("N37"); model.add(n37); n37.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n38 = new BemNode(new IPoint3d(4.71396736825998, 8.81921264348355)); n38.setLabel("N38"); model.add(n38); n38.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n39 = new BemNode(new IPoint3d(5.55570233019602, 8.31469612302545)); n39.setLabel("N39"); model.add(n39); n39.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n40 = new BemNode(new IPoint3d(6.34393284163646, 7.73010453362737)); n40.setLabel("N40"); model.add(n40); n40.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n41 = new BemNode(new IPoint3d(7.07106781186547, 7.07106781186548)); n41.setLabel("N41"); model.add(n41); n41.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n42 = new BemNode(new IPoint3d(7.73010453362737, 6.34393284163646)); n42.setLabel("N42"); model.add(n42); n42.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n43 = new BemNode(new IPoint3d(8.31469612302545, 5.55570233019602)); n43.setLabel("N43"); model.add(n43); n43.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n44 = new BemNode(new IPoint3d(8.81921264348355, 4.71396736825998)); n44.setLabel("N44"); model.add(n44); n44.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n45 = new BemNode(new IPoint3d(9.23879532511287, 3.8268343236509)); n45.setLabel("N45"); model.add(n45); n45.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n46 = new BemNode(new IPoint3d(9.56940335732209, 2.90284677254462)); n46.setLabel("N46"); model.add(n46); n46.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n47 = new BemNode(new IPoint3d(9.8078528040323, 1.95090322016128)); n47.setLabel("N47"); model.add(n47); n47.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		BemNode n48 = new BemNode(new IPoint3d(9.95184726672197, 0.980171403295608)); n48.setLabel("N48"); model.add(n48); n48.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		// INTERNAL NODES

		BemNode ni1 = new BemNode(new IPoint3d(12.4398090834025, 1.22521425411951)); ni1.setLabel("Ni1"); ni1.setInternal(true); model.add(ni1);
		BemNode ni2 = new BemNode(new IPoint3d(14.927770900083, 1.47025710494341)); ni2.setLabel("Ni2"); ni2.setInternal(true); model.add(ni2);
		BemNode ni3 = new BemNode(new IPoint3d(17.4157327167634, 1.71529995576731)); ni3.setLabel("Ni3"); ni3.setInternal(true); model.add(ni3);
		BemNode ni4 = new BemNode(new IPoint3d(11.0338344045363, 2.19476612268144)); ni4.setLabel("Ni4"); ni4.setInternal(true); model.add(ni4);
		BemNode ni5 = new BemNode(new IPoint3d(12.2598160050404, 2.4386290252016)); ni5.setLabel("Ni5"); ni5.setInternal(true); model.add(ni5);
		BemNode ni6 = new BemNode(new IPoint3d(13.4857976055444, 2.68249192772176)); ni6.setLabel("Ni6"); ni6.setInternal(true); model.add(ni6);
		BemNode ni7 = new BemNode(new IPoint3d(14.7117792060485, 2.92635483024192)); ni7.setLabel("Ni7"); ni7.setInternal(true); model.add(ni7);
		BemNode ni8 = new BemNode(new IPoint3d(15.9377608065525, 3.17021773276208)); ni8.setLabel("Ni8"); ni8.setInternal(true); model.add(ni8);
		BemNode ni9 = new BemNode(new IPoint3d(17.1637424070565, 3.41408063528224)); ni9.setLabel("Ni9"); ni9.setInternal(true); model.add(ni9);
		BemNode ni10 = new BemNode(new IPoint3d(18.3897240075606, 3.6579435378024)); ni10.setLabel("Ni10"); ni10.setInternal(true); model.add(ni10);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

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

		Element el1 = new BemElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n3); el1.addNode(n2); model.add(el1);
		Element el2 = new BemElement(); el2.setLabel("E2"); el2.addNode(n3); el2.addNode(n5); el2.addNode(n4); model.add(el2);
		Element el3 = new BemElement(); el3.setLabel("E3"); el3.addNode(n5); el3.addNode(n7); el3.addNode(n6); model.add(el3);
		Element el4 = new BemElement(); el4.setLabel("E4"); el4.addNode(n7); el4.addNode(n9); el4.addNode(n8); model.add(el4);
		Element el5 = new BemElement(); el5.setLabel("E5"); el5.addNode(n9); el5.addNode(n11); el5.addNode(n10); model.add(el5);
		Element el6 = new BemElement(); el6.setLabel("E6"); el6.addNode(n11); el6.addNode(n13); el6.addNode(n12); model.add(el6);
		Element el7 = new BemElement(); el7.setLabel("E7"); el7.addNode(n13); el7.addNode(n15); el7.addNode(n14); model.add(el7);
		Element el8 = new BemElement(); el8.setLabel("E8"); el8.addNode(n15); el8.addNode(n17); el8.addNode(n16); model.add(el8);
		Element el9 = new BemElement(); el9.setLabel("E9"); el9.addNode(n17); el9.addNode(n19); el9.addNode(n18); model.add(el9);
		Element el10 = new BemElement(); el10.setLabel("E10"); el10.addNode(n19); el10.addNode(n21); el10.addNode(n20); model.add(el10);
		Element el11 = new BemElement(); el11.setLabel("E11"); el11.addNode(n21); el11.addNode(n23); el11.addNode(n22); model.add(el11);
		Element el12 = new BemElement(); el12.setLabel("E12"); el12.addNode(n23); el12.addNode(n25); el12.addNode(n24); model.add(el12);
		Element el13 = new BemElement(); el13.setLabel("E13"); el13.addNode(n25); el13.addNode(n27); el13.addNode(n26); model.add(el13);
		Element el14 = new BemElement(); el14.setLabel("E14"); el14.addNode(n27); el14.addNode(n29); el14.addNode(n28); model.add(el14);
		Element el15 = new BemElement(); el15.setLabel("E15"); el15.addNode(n29); el15.addNode(n31); el15.addNode(n30); model.add(el15);
		Element el16 = new BemElement(); el16.setLabel("E16"); el16.addNode(n31); el16.addNode(n33); el16.addNode(n32); model.add(el16);
		Element el17 = new BemElement(); el17.setLabel("E17"); el17.addNode(n33); el17.addNode(n35); el17.addNode(n34); model.add(el17);
		Element el18 = new BemElement(); el18.setLabel("E18"); el18.addNode(n35); el18.addNode(n37); el18.addNode(n36); model.add(el18);
		Element el19 = new BemElement(); el19.setLabel("E19"); el19.addNode(n37); el19.addNode(n39); el19.addNode(n38); model.add(el19);
		Element el20 = new BemElement(); el20.setLabel("E20"); el20.addNode(n39); el20.addNode(n41); el20.addNode(n40); model.add(el20);
		Element el21 = new BemElement(); el21.setLabel("E21"); el21.addNode(n41); el21.addNode(n43); el21.addNode(n42); model.add(el21);
		Element el22 = new BemElement(); el22.setLabel("E22"); el22.addNode(n43); el22.addNode(n45); el22.addNode(n44); model.add(el22);
		Element el23 = new BemElement(); el23.setLabel("E23"); el23.addNode(n45); el23.addNode(n47); el23.addNode(n46); model.add(el23);
		Element el24 = new BemElement(); el24.setLabel("E24"); el24.addNode(n47); el24.addNode(n1); el24.addNode(n48); model.add(el24);

		// ------------------------------------

		Element cell1 = new BemCell2D8Nodes(); cell1.setLabel("C1"); cell1.addNode(n1); cell1.addNode(n3); cell1.addNode(ni5); cell1.addNode(n47); cell1.addNode(n2); cell1.addNode(ni1); cell1.addNode(ni4); cell1.addNode(n48); model.add(cell1);
		Element cell2 = new BemCell2D8Nodes(); cell2.setLabel("C2"); cell2.addNode(n3); cell2.addNode(n5); cell2.addNode(ni7); cell2.addNode(ni5); cell2.addNode(n4); cell2.addNode(ni2); cell2.addNode(ni6); cell2.addNode(ni1); model.add(cell2);
		Element cell3 = new BemCell2D8Nodes(); cell3.setLabel("C3"); cell3.addNode(n5); cell3.addNode(n7); cell3.addNode(ni9); cell3.addNode(ni7); cell3.addNode(n6); cell3.addNode(ni3); cell3.addNode(ni8); cell3.addNode(ni2); model.add(cell3);
		Element cell4 = new BemCell2D8Nodes(); cell4.setLabel("C4"); cell4.addNode(n7); cell4.addNode(n9); cell4.addNode(n11); cell4.addNode(ni9); cell4.addNode(n8); cell4.addNode(n10); cell4.addNode(ni10); cell4.addNode(ni3); model.add(cell4);

		// ------------------------------------

		for (int i = 0; i < model.getNodesList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			Representation rep = new Representation(cm, am);
			rep.init();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);					
			dgn.setRepresentation(rep);
			((BemNode) model.getNodesList().get(i)).setDgn(dgn);			

		}

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			Representation rep = new Representation(cm, am);
			rep.init();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);					
			dgn.setRepresentation(rep);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);

			if (model.getElementsList().get(i) instanceof BemElement) { model.getElementsList().get(i).setShape(shapeL3); }
			if (model.getElementsList().get(i) instanceof BemCell2D8Nodes) { model.getElementsList().get(i).setShape(shapeQ8); }	

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {				
				if (e == "E1" || e == "E2" || e == "E3" || e == "E4") {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>(); hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);
				} else if (e == "E13" || e == "E14" || e == "E15" || e == "E16") {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>(); hashfalsetrue.put(ElementNode.LIBERATIONS, bpvfalsetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
				} else {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>(); hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}				
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvn33 = new DoublePointValues(); dpvn33.addPointValue(0); dpvn33.addPointValue(1000);
		DoublePointValues dpvn34 = new DoublePointValues(); dpvn34.addPointValue(98.0171403295606); dpvn34.addPointValue(995.184726672197);
		DoublePointValues dpvn35 = new DoublePointValues(); dpvn35.addPointValue(195.090322016128); dpvn35.addPointValue(980.78528040323);
		DoublePointValues dpvn36 = new DoublePointValues(); dpvn36.addPointValue(290.284677254462); dpvn36.addPointValue(956.940335732209);
		DoublePointValues dpvn37 = new DoublePointValues(); dpvn37.addPointValue(382.68343236509); dpvn37.addPointValue(923.879532511287);
		DoublePointValues dpvn38 = new DoublePointValues(); dpvn38.addPointValue(471.396736825998); dpvn38.addPointValue(881.921264348355);
		DoublePointValues dpvn39 = new DoublePointValues(); dpvn39.addPointValue(555.570233019602); dpvn39.addPointValue(831.469612302545);
		DoublePointValues dpvn40 = new DoublePointValues(); dpvn40.addPointValue(634.393284163645); dpvn40.addPointValue(773.010453362737);
		DoublePointValues dpvn41 = new DoublePointValues(); dpvn41.addPointValue(707.106781186547); dpvn41.addPointValue(707.106781186548);
		DoublePointValues dpvn42 = new DoublePointValues(); dpvn42.addPointValue(773.010453362737); dpvn42.addPointValue(634.393284163645);
		DoublePointValues dpvn43 = new DoublePointValues(); dpvn43.addPointValue(831.469612302545); dpvn43.addPointValue(555.570233019602);
		DoublePointValues dpvn44 = new DoublePointValues(); dpvn44.addPointValue(881.921264348355); dpvn44.addPointValue(471.396736825998);
		DoublePointValues dpvn45 = new DoublePointValues(); dpvn45.addPointValue(923.879532511287); dpvn45.addPointValue(382.68343236509);
		DoublePointValues dpvn46 = new DoublePointValues(); dpvn46.addPointValue(956.940335732209); dpvn46.addPointValue(290.284677254462);
		DoublePointValues dpvn47 = new DoublePointValues(); dpvn47.addPointValue(980.78528040323); dpvn47.addPointValue(195.090322016128);
		DoublePointValues dpvn48 = new DoublePointValues(); dpvn48.addPointValue(995.184726672197); dpvn48.addPointValue(98.0171403295608);
		DoublePointValues dpvn1 = new DoublePointValues(); dpvn1.addPointValue(1000); dpvn1.addPointValue(6.1257422745431E-14);

		// ------------------------------------	

		ElementLoad elmLoad17 = new ElementLineLoad();
		PointLoad ptLoade17n33 = new PointLoad(); ptLoade17n33.setLoad(dpvn33); elmLoad17.add(ptLoade17n33);
		PointLoad ptLoade17n35 = new PointLoad(); ptLoade17n35.setLoad(dpvn35); elmLoad17.add(ptLoade17n35);
		PointLoad ptLoade17n34 = new PointLoad(); ptLoade17n34.setLoad(dpvn34); elmLoad17.add(ptLoade17n34);
		elmLoad17.initShape();
		load.addLineLoad(el17, elmLoad17);

		ElementLoad elmLoad18 = new ElementLineLoad();
		PointLoad ptLoade18n35 = new PointLoad(); ptLoade18n35.setLoad(dpvn35); elmLoad18.add(ptLoade18n35);
		PointLoad ptLoade18n37 = new PointLoad(); ptLoade18n37.setLoad(dpvn37); elmLoad18.add(ptLoade18n37);
		PointLoad ptLoade18n36 = new PointLoad(); ptLoade18n36.setLoad(dpvn36); elmLoad18.add(ptLoade18n36);
		elmLoad18.initShape();
		load.addLineLoad(el18, elmLoad18);

		ElementLoad elmLoad19 = new ElementLineLoad();
		PointLoad ptLoade19n37 = new PointLoad(); ptLoade19n37.setLoad(dpvn37); elmLoad19.add(ptLoade19n37);
		PointLoad ptLoade19n39 = new PointLoad(); ptLoade19n39.setLoad(dpvn39); elmLoad19.add(ptLoade19n39);
		PointLoad ptLoade19n38 = new PointLoad(); ptLoade19n38.setLoad(dpvn38); elmLoad19.add(ptLoade19n38);
		elmLoad19.initShape();
		load.addLineLoad(el19, elmLoad19);

		ElementLoad elmLoad20 = new ElementLineLoad();
		PointLoad ptLoade20n39 = new PointLoad(); ptLoade20n39.setLoad(dpvn39); elmLoad20.add(ptLoade20n39);
		PointLoad ptLoade20n41 = new PointLoad(); ptLoade20n41.setLoad(dpvn41); elmLoad20.add(ptLoade20n41);
		PointLoad ptLoade20n40 = new PointLoad(); ptLoade20n40.setLoad(dpvn40); elmLoad20.add(ptLoade20n40);
		elmLoad20.initShape();
		load.addLineLoad(el20, elmLoad20);

		ElementLoad elmLoad21 = new ElementLineLoad();
		PointLoad ptLoade21n41 = new PointLoad(); ptLoade21n41.setLoad(dpvn41); elmLoad21.add(ptLoade21n41);
		PointLoad ptLoade21n43 = new PointLoad(); ptLoade21n43.setLoad(dpvn43); elmLoad21.add(ptLoade21n43);
		PointLoad ptLoade21n42 = new PointLoad(); ptLoade21n42.setLoad(dpvn42); elmLoad21.add(ptLoade21n42);
		elmLoad21.initShape();
		load.addLineLoad(el21, elmLoad21);

		ElementLoad elmLoad22 = new ElementLineLoad();
		PointLoad ptLoade22n43 = new PointLoad(); ptLoade22n43.setLoad(dpvn43); elmLoad22.add(ptLoade22n43);
		PointLoad ptLoade22n45 = new PointLoad(); ptLoade22n45.setLoad(dpvn45); elmLoad22.add(ptLoade22n45);
		PointLoad ptLoade22n44 = new PointLoad(); ptLoade22n44.setLoad(dpvn44); elmLoad22.add(ptLoade22n44);
		elmLoad22.initShape();
		load.addLineLoad(el22, elmLoad22);

		ElementLoad elmLoad23 = new ElementLineLoad();
		PointLoad ptLoade23n45 = new PointLoad(); ptLoade23n45.setLoad(dpvn45); elmLoad23.add(ptLoade23n45);
		PointLoad ptLoade23n47 = new PointLoad(); ptLoade23n47.setLoad(dpvn47); elmLoad23.add(ptLoade23n47);
		PointLoad ptLoade23n46 = new PointLoad(); ptLoade23n46.setLoad(dpvn46); elmLoad23.add(ptLoade23n46);
		elmLoad23.initShape();
		load.addLineLoad(el23, elmLoad23);

		ElementLoad elmLoad24 = new ElementLineLoad();
		PointLoad ptLoade24n47 = new PointLoad(); ptLoade24n47.setLoad(dpvn47); elmLoad24.add(ptLoade24n47);
		PointLoad ptLoade24n1 = new PointLoad(); ptLoade24n1.setLoad(dpvn1); elmLoad24.add(ptLoade24n1);
		PointLoad ptLoade24n48 = new PointLoad(); ptLoade24n48.setLoad(dpvn48); elmLoad24.add(ptLoade24n48);
		elmLoad24.initShape();
		load.addLineLoad(el24, elmLoad24);	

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

	/** Assembler Test - Quadratic Elements - Solution. */
	public void testAssembleQuadraticSol() {

		IVector v = assembler.getXu();

		assertEquals("error", -1659.18, v.getElement(1), 1e-0);
		assertEquals("error", -1183.26, v.getElement(5), 1e-0);
		assertEquals("error", -1389.18, v.getElement(3), 1e-0);
		assertEquals("error", -924.077, v.getElement(9), 1e-0);
		assertEquals("error", -1039.88, v.getElement(7), 1e-0);
		assertEquals("error", -767.614, v.getElement(13), 1e-0);
		assertEquals("error", -838.979, v.getElement(11), 1e-0);
		assertEquals("error", -665.904, v.getElement(17), 1e-0);
		assertEquals("error", -713.169, v.getElement(15), 1e-0);

		assertEquals("error", -665.904, v.getElement(48), 1e-0);
		assertEquals("error", -767.614, v.getElement(52), 1e-0);
		assertEquals("error", -713.169, v.getElement(50), 1e-0);
		assertEquals("error", -924.077, v.getElement(56), 1e-0);
		assertEquals("error", -838.979, v.getElement(54), 1e-0);
		assertEquals("error", -1183.26, v.getElement(60), 1e-0);
		assertEquals("error", -1039.88, v.getElement(58), 1e-0);
		assertEquals("error", -1659.18, v.getElement(64), 1e-0);
		assertEquals("error", -1389.18, v.getElement(62), 1e-0);	

		assertEquals("error", 0.0953342, v.getElement(0), 1e-5);
		assertEquals("error", 0.0867922, v.getElement(2), 1e-5);
		assertEquals("error", 0.0801696, v.getElement(4), 1e-5);
		assertEquals("error", 0.074948, v.getElement(6), 1e-5);
		assertEquals("error", 0.0707795, v.getElement(8), 1e-5);
		assertEquals("error", 0.0674185, v.getElement(10), 1e-5);
		assertEquals("error", 0.0646929, v.getElement(12), 1e-5);
		assertEquals("error", 0.0624765, v.getElement(14), 1e-5);
		assertEquals("error", 0.0606686, v.getElement(16), 1e-5);		

		assertEquals("error", 0.0603756, v.getElement(18), 1e-5);
		assertEquals("error", 0.00595045, v.getElement(19), 1e-5);
		assertEquals("error", 0.0595008, v.getElement(20), 1e-5);
		assertEquals("error", 0.0118367, v.getElement(21), 1e-5);
		assertEquals("error", 0.0580544, v.getElement(22), 1e-5);
		assertEquals("error", 0.0176107, v.getElement(23), 1e-5);
		assertEquals("error", 0.0560487, v.getElement(24), 1e-5);		
		assertEquals("error", 0.0232162, v.getElement(25), 1e-5);
		assertEquals("error", 0.0535031, v.getElement(26), 1e-5);
		assertEquals("error", 0.0285981, v.getElement(27), 1e-5);
		assertEquals("error", 0.0504422, v.getElement(28), 1e-5);
		assertEquals("error", 0.0337045, v.getElement(29), 1e-5);
		assertEquals("error", 0.0468957, v.getElement(30), 1e-5);
		assertEquals("error", 0.0384864, v.getElement(31), 1e-5);		
		assertEquals("error", 0.0428975, v.getElement(32), 1e-5);

		assertEquals("error", 0.0428975, v.getElement(33), 1e-5);
		assertEquals("error", 0.0384864, v.getElement(34), 1e-5);		
		assertEquals("error", 0.0468957, v.getElement(35), 1e-5);
		assertEquals("error", 0.0337045, v.getElement(36), 1e-5);
		assertEquals("error", 0.0504422, v.getElement(37), 1e-5);
		assertEquals("error", 0.0285981, v.getElement(38), 1e-5);
		assertEquals("error", 0.0535031, v.getElement(39), 1e-5);
		assertEquals("error", 0.0232162, v.getElement(40), 1e-5);
		assertEquals("error", 0.0560487, v.getElement(41), 1e-5);		
		assertEquals("error", 0.0176107, v.getElement(42), 1e-5);
		assertEquals("error", 0.0580544, v.getElement(43), 1e-5);
		assertEquals("error", 0.0118367, v.getElement(44), 1e-5);
		assertEquals("error", 0.0595008, v.getElement(45), 1e-5);
		assertEquals("error", 0.00595045, v.getElement(46), 1e-5);
		assertEquals("error", 0.0603756, v.getElement(47), 1e-5);

		assertEquals("error", 0.0606686, v.getElement(49), 1e-5);
		assertEquals("error", 0.0624765, v.getElement(51), 1e-5);
		assertEquals("error", 0.0646929, v.getElement(53), 1e-5);
		assertEquals("error", 0.0674185, v.getElement(55), 1e-5);
		assertEquals("error", 0.0707795, v.getElement(57), 1e-5);
		assertEquals("error", 0.074948, v.getElement(59), 1e-5);
		assertEquals("error", 0.0801696, v.getElement(61), 1e-5);
		assertEquals("error", 0.0867922, v.getElement(63), 1e-5);
		assertEquals("error", 0.0953362, v.getElement(65), 1e-5);

		assertEquals("error", 0.00933623, v.getElement(66), 1e-5);
		assertEquals("error", 0.0948793, v.getElement(67), 1e-5);
		assertEquals("error", 0.0185952, v.getElement(68), 1e-5);
		assertEquals("error", 0.0935048, v.getElement(69), 1e-5);
		assertEquals("error", 0.0276722, v.getElement(70), 1e-5);
		assertEquals("error", 0.0912284, v.getElement(71), 1e-5);		
		assertEquals("error", 0.0364827, v.getElement(72), 1e-5);		
		assertEquals("error", 0.0880767, v.getElement(73), 1e-5);
		assertEquals("error", 0.0449395, v.getElement(74), 1e-5);		
		assertEquals("error", 0.0840765, v.getElement(75), 1e-5);
		assertEquals("error", 0.0529639, v.getElement(76), 1e-5);
		assertEquals("error", 0.0792665, v.getElement(77), 1e-5);
		assertEquals("error", 0.0604784, v.getElement(78), 1e-5);
		assertEquals("error", 0.0736933, v.getElement(79), 1e-5);
		assertEquals("error", 0.0674105, v.getElement(80), 1e-5);

		assertEquals("error", 0.0674105, v.getElement(81), 1e-5);		
		assertEquals("error", 0.0736933, v.getElement(82), 1e-5);
		assertEquals("error", 0.0604784, v.getElement(83), 1e-5);
		assertEquals("error", 0.0792665, v.getElement(84), 1e-5);
		assertEquals("error", 0.0529639, v.getElement(85), 1e-5);
		assertEquals("error", 0.0840765, v.getElement(86), 1e-5);
		assertEquals("error", 0.0449395, v.getElement(87), 1e-5);
		assertEquals("error", 0.0880767, v.getElement(88), 1e-5);
		assertEquals("error", 0.0364827, v.getElement(89), 1e-5);
		assertEquals("error", 0.0912284, v.getElement(90), 1e-5);
		assertEquals("error", 0.0276722, v.getElement(91), 1e-5);		
		assertEquals("error", 0.0935048, v.getElement(92), 1e-5);		
		assertEquals("error", 0.0185952, v.getElement(93), 1e-5);
		assertEquals("error", 0.0948793, v.getElement(94), 1e-5);		
		assertEquals("error", 0.00933623, v.getElement(95), 1e-5);

	}

}
