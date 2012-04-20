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
import br.ufmg.dees.insane.analysisModel.BemSolid;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin3D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.bemModel.problemDriver.SelfRegBemProblemDriver;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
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

/** A test of the class BemAssembler.
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BEM3DElasticLinearTest3 extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		BooleanPointValues bpvtruetruetrue = new BooleanPointValues();
		bpvtruetruetrue.addPointValue(true); // x direction
		bpvtruetruetrue.addPointValue(true); // y direction
		bpvtruetruetrue.addPointValue(true); // z direction

		BooleanPointValues bpvfalsefalsefalse = new BooleanPointValues();
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(-5, 0, -10)); n1.setLabel("N1"); model.add(n1); n1.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n2 = new BemNode(new IPoint3d(0, 0, -10)); n2.setLabel("N2"); model.add(n2); n2.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n3 = new BemNode(new IPoint3d(5, 0, -10)); n3.setLabel("N3"); model.add(n3); n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n4 = new BemNode(new IPoint3d(5, 0, 0)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n5 = new BemNode(new IPoint3d(5, 0, 10)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n6 = new BemNode(new IPoint3d(0, 0, 10)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n7 = new BemNode(new IPoint3d(-5, 0, 10)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n8 = new BemNode(new IPoint3d(-5, 0, 0)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n9 = new BemNode(new IPoint3d(0, 0, 0)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n10 = new BemNode(new IPoint3d(-5, 5, -10)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n11 = new BemNode(new IPoint3d(0, 5, -10)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n12 = new BemNode(new IPoint3d(5, 5, -10)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n13 = new BemNode(new IPoint3d(5, 5, 0)); n13.setLabel("N13"); model.add(n13); n13.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n14 = new BemNode(new IPoint3d(5, 5, 10)); n14.setLabel("N14"); model.add(n14); n14.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n15 = new BemNode(new IPoint3d(0, 5, 10)); n15.setLabel("N15"); model.add(n15); n15.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n16 = new BemNode(new IPoint3d(-5, 5, 10)); n16.setLabel("N16"); model.add(n16); n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n17 = new BemNode(new IPoint3d(-5, 5, 0)); n17.setLabel("N17"); model.add(n17); n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n18 = new BemNode(new IPoint3d(-5, 10, -10)); n18.setLabel("N18"); model.add(n18); n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n19 = new BemNode(new IPoint3d(0, 10, -10)); n19.setLabel("N19"); model.add(n19); n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n20 = new BemNode(new IPoint3d(5, 10, -10)); n20.setLabel("N20"); model.add(n20); n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n21 = new BemNode(new IPoint3d(5, 10, 0)); n21.setLabel("N21"); model.add(n21); n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n22 = new BemNode(new IPoint3d(5, 10, 10)); n22.setLabel("N22"); model.add(n22); n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n23 = new BemNode(new IPoint3d(0, 10, 10)); n23.setLabel("N23"); model.add(n23); n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n24 = new BemNode(new IPoint3d(-5, 10, 10)); n24.setLabel("N24"); model.add(n24); n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n25 = new BemNode(new IPoint3d(-5, 10, 0)); n25.setLabel("N25"); model.add(n25); n25.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n26 = new BemNode(new IPoint3d(-5, 15, -10)); n26.setLabel("N26"); model.add(n26); n26.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n27 = new BemNode(new IPoint3d(0, 15, -10)); n27.setLabel("N27"); model.add(n27); n27.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n28 = new BemNode(new IPoint3d(5, 15, -10)); n28.setLabel("N28"); model.add(n28); n28.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n29 = new BemNode(new IPoint3d(5, 15, 0)); n29.setLabel("N29"); model.add(n29); n29.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n30 = new BemNode(new IPoint3d(5, 15, 10)); n30.setLabel("N30"); model.add(n30); n30.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n31 = new BemNode(new IPoint3d(0, 15, 10)); n31.setLabel("N31"); model.add(n31); n31.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n32 = new BemNode(new IPoint3d(-5, 15, 10)); n32.setLabel("N32"); model.add(n32); n32.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n33 = new BemNode(new IPoint3d(-5, 15, 0)); n33.setLabel("N33"); model.add(n33); n33.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n34 = new BemNode(new IPoint3d(-5, 20, -10)); n34.setLabel("N34"); model.add(n34); n34.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n35 = new BemNode(new IPoint3d(0, 20, -10)); n35.setLabel("N35"); model.add(n35); n35.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n36 = new BemNode(new IPoint3d(5, 20, -10)); n36.setLabel("N36"); model.add(n36); n36.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n37 = new BemNode(new IPoint3d(5, 20, 0)); n37.setLabel("N37"); model.add(n37); n37.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n38 = new BemNode(new IPoint3d(5, 20, 10)); n38.setLabel("N38"); model.add(n38); n38.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n39 = new BemNode(new IPoint3d(0, 20, 10)); n39.setLabel("N39"); model.add(n39); n39.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n40 = new BemNode(new IPoint3d(-5, 20, 10)); n40.setLabel("N40"); model.add(n40); n40.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n41 = new BemNode(new IPoint3d(-5, 20, 0)); n41.setLabel("N41"); model.add(n41); n41.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n42 = new BemNode(new IPoint3d(-5, 25, -10)); n42.setLabel("N42"); model.add(n42); n42.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n43 = new BemNode(new IPoint3d(0, 25, -10)); n43.setLabel("N43"); model.add(n43); n43.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n44 = new BemNode(new IPoint3d(5, 25, -10)); n44.setLabel("N44"); model.add(n44); n44.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n45 = new BemNode(new IPoint3d(5, 25, 0)); n45.setLabel("N45"); model.add(n45); n45.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n46 = new BemNode(new IPoint3d(5, 25, 10)); n46.setLabel("N46"); model.add(n46); n46.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n47 = new BemNode(new IPoint3d(0, 25, 10)); n47.setLabel("N47"); model.add(n47); n47.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n48 = new BemNode(new IPoint3d(-5, 25, 10)); n48.setLabel("N48"); model.add(n48); n48.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n49 = new BemNode(new IPoint3d(-5, 25, 0)); n49.setLabel("N49"); model.add(n49); n49.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n50 = new BemNode(new IPoint3d(-5, 30, -10)); n50.setLabel("N50"); model.add(n50); n50.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n51 = new BemNode(new IPoint3d(0, 30, -10)); n51.setLabel("N51"); model.add(n51); n51.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n52 = new BemNode(new IPoint3d(5, 30, -10)); n52.setLabel("N52"); model.add(n52); n52.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n53 = new BemNode(new IPoint3d(5, 30, 0)); n53.setLabel("N53"); model.add(n53); n53.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n54 = new BemNode(new IPoint3d(5, 30, 10)); n54.setLabel("N54"); model.add(n54); n54.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n55 = new BemNode(new IPoint3d(0, 30, 10)); n55.setLabel("N55"); model.add(n55); n55.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n56 = new BemNode(new IPoint3d(-5, 30, 10)); n56.setLabel("N56"); model.add(n56); n56.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n57 = new BemNode(new IPoint3d(-5, 30, 0)); n57.setLabel("N57"); model.add(n57); n57.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n58 = new BemNode(new IPoint3d(-5, 35, -10)); n58.setLabel("N58"); model.add(n58); n58.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n59 = new BemNode(new IPoint3d(0, 35, -10)); n59.setLabel("N59"); model.add(n59); n59.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n60 = new BemNode(new IPoint3d(5, 35, -10)); n60.setLabel("N60"); model.add(n60); n60.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n61 = new BemNode(new IPoint3d(5, 35, 0)); n61.setLabel("N61"); model.add(n61); n61.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n62 = new BemNode(new IPoint3d(5, 35, 10)); n62.setLabel("N62"); model.add(n62); n62.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n63 = new BemNode(new IPoint3d(0, 35, 10)); n63.setLabel("N63"); model.add(n63); n63.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n64 = new BemNode(new IPoint3d(-5, 35, 10)); n64.setLabel("N64"); model.add(n64); n64.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n65 = new BemNode(new IPoint3d(-5, 35, 0)); n65.setLabel("N65"); model.add(n65); n65.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n66 = new BemNode(new IPoint3d(-5, 40, -10)); n66.setLabel("N66"); model.add(n66); n66.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n67 = new BemNode(new IPoint3d(0, 40, -10)); n67.setLabel("N67"); model.add(n67); n67.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n68 = new BemNode(new IPoint3d(5, 40, -10)); n68.setLabel("N68"); model.add(n68); n68.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n69 = new BemNode(new IPoint3d(5, 40, 0)); n69.setLabel("N69"); model.add(n69); n69.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n70 = new BemNode(new IPoint3d(5, 40, 10)); n70.setLabel("N70"); model.add(n70); n70.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n71 = new BemNode(new IPoint3d(0, 40, 10)); n71.setLabel("N71"); model.add(n71); n71.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n72 = new BemNode(new IPoint3d(-5, 40, 10)); n72.setLabel("N72"); model.add(n72); n72.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n73 = new BemNode(new IPoint3d(-5, 40, 0)); n73.setLabel("N73"); model.add(n73); n73.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n74 = new BemNode(new IPoint3d(-5, 45, -10)); n74.setLabel("N74"); model.add(n74); n74.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n75 = new BemNode(new IPoint3d(0, 45, -10)); n75.setLabel("N75"); model.add(n75); n75.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n76 = new BemNode(new IPoint3d(5, 45, -10)); n76.setLabel("N76"); model.add(n76); n76.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n77 = new BemNode(new IPoint3d(5, 45, 0)); n77.setLabel("N77"); model.add(n77); n77.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n78 = new BemNode(new IPoint3d(5, 45, 10)); n78.setLabel("N78"); model.add(n78); n78.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n79 = new BemNode(new IPoint3d(0, 45, 10)); n79.setLabel("N79"); model.add(n79); n79.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n80 = new BemNode(new IPoint3d(-5, 45, 10)); n80.setLabel("N80"); model.add(n80); n80.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n81 = new BemNode(new IPoint3d(-5, 45, 0)); n81.setLabel("N81"); model.add(n81); n81.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n82 = new BemNode(new IPoint3d(-5, 50, -10)); n82.setLabel("N82"); model.add(n82); n82.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n83 = new BemNode(new IPoint3d(0, 50, -10)); n83.setLabel("N83"); model.add(n83); n83.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n84 = new BemNode(new IPoint3d(5, 50, -10)); n84.setLabel("N84"); model.add(n84); n84.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n85 = new BemNode(new IPoint3d(5, 50, 0)); n85.setLabel("N85"); model.add(n85); n85.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n86 = new BemNode(new IPoint3d(5, 50, 10)); n86.setLabel("N86"); model.add(n86); n86.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n87 = new BemNode(new IPoint3d(0, 50, 10)); n87.setLabel("N87"); model.add(n87); n87.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n88 = new BemNode(new IPoint3d(-5, 50, 10)); n88.setLabel("N88"); model.add(n88); n88.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n89 = new BemNode(new IPoint3d(-5, 50, 0)); n89.setLabel("N89"); model.add(n89); n89.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n90 = new BemNode(new IPoint3d(0, 50, 0)); n90.setLabel("N90"); model.add(n90); n90.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin3D());

		AnalysisModel am = new BemSolid();

		Shape shapeQ4 = new Q4();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();

		m.setMaterialValues(Material.ELASTICITY, 20000.0);
		m.setMaterialValues(Material.POISSON, 0.3);				

		model.add(m);
		model.add(cm);
		model.add(shapeQ4);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(n1); el1.addNode(n2); el1.addNode(n9); el1.addNode(n8); model.add(el1);
		Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(n2); el2.addNode(n3); el2.addNode(n4); el2.addNode(n9); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(n9); el3.addNode(n4); el3.addNode(n5); el3.addNode(n6); model.add(el3);
		Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(n8); el4.addNode(n9); el4.addNode(n6); el4.addNode(n7); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(n17); el5.addNode(n8); el5.addNode(n7); el5.addNode(n16); model.add(el5);
		Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(n25); el6.addNode(n17); el6.addNode(n16); el6.addNode(n24); model.add(el6);
		Element el7 = new BemBoundaryElement(); el7.setLabel("E7"); el7.addNode(n33); el7.addNode(n25); el7.addNode(n24); el7.addNode(n32); model.add(el7);
		Element el8 = new BemBoundaryElement(); el8.setLabel("E8"); el8.addNode(n41); el8.addNode(n33); el8.addNode(n32); el8.addNode(n40); model.add(el8);
		Element el9 = new BemBoundaryElement(); el9.setLabel("E9"); el9.addNode(n49); el9.addNode(n41); el9.addNode(n40); el9.addNode(n48); model.add(el9);
		Element el10 = new BemBoundaryElement(); el10.setLabel("E10"); el10.addNode(n57); el10.addNode(n49); el10.addNode(n48); el10.addNode(n56); model.add(el10);
		Element el11 = new BemBoundaryElement(); el11.setLabel("E11"); el11.addNode(n65); el11.addNode(n57); el11.addNode(n56); el11.addNode(n64); model.add(el11);
		Element el12 = new BemBoundaryElement(); el12.setLabel("E12"); el12.addNode(n73); el12.addNode(n65); el12.addNode(n64); el12.addNode(n72); model.add(el12);
		Element el13 = new BemBoundaryElement(); el13.setLabel("E13"); el13.addNode(n81); el13.addNode(n73); el13.addNode(n72); el13.addNode(n80); model.add(el13);
		Element el14 = new BemBoundaryElement(); el14.setLabel("E14"); el14.addNode(n89); el14.addNode(n81); el14.addNode(n80); el14.addNode(n88); model.add(el14);
		Element el15 = new BemBoundaryElement(); el15.setLabel("E15"); el15.addNode(n82); el15.addNode(n74); el15.addNode(n81); el15.addNode(n89); model.add(el15);
		Element el16 = new BemBoundaryElement(); el16.setLabel("E16"); el16.addNode(n74); el16.addNode(n66); el16.addNode(n73); el16.addNode(n81); model.add(el16);
		Element el17 = new BemBoundaryElement(); el17.setLabel("E17"); el17.addNode(n66); el17.addNode(n58); el17.addNode(n65); el17.addNode(n73); model.add(el17);
		Element el18 = new BemBoundaryElement(); el18.setLabel("E18"); el18.addNode(n58); el18.addNode(n50); el18.addNode(n57); el18.addNode(n65); model.add(el18);
		Element el19 = new BemBoundaryElement(); el19.setLabel("E19"); el19.addNode(n50); el19.addNode(n42); el19.addNode(n49); el19.addNode(n57); model.add(el19);
		Element el20 = new BemBoundaryElement(); el20.setLabel("E20"); el20.addNode(n42); el20.addNode(n34); el20.addNode(n41); el20.addNode(n49); model.add(el20);
		Element el21 = new BemBoundaryElement(); el21.setLabel("E21"); el21.addNode(n34); el21.addNode(n26); el21.addNode(n33); el21.addNode(n41); model.add(el21);
		Element el22 = new BemBoundaryElement(); el22.setLabel("E22"); el22.addNode(n26); el22.addNode(n18); el22.addNode(n25); el22.addNode(n33); model.add(el22);
		Element el23 = new BemBoundaryElement(); el23.setLabel("E23"); el23.addNode(n18); el23.addNode(n10); el23.addNode(n17); el23.addNode(n25); model.add(el23);
		Element el24 = new BemBoundaryElement(); el24.setLabel("E24"); el24.addNode(n10); el24.addNode(n1); el24.addNode(n8); el24.addNode(n17); model.add(el24);
		Element el25 = new BemBoundaryElement(); el25.setLabel("E25"); el25.addNode(n4); el25.addNode(n13); el25.addNode(n14); el25.addNode(n5); model.add(el25);
		Element el26 = new BemBoundaryElement(); el26.setLabel("E26"); el26.addNode(n13); el26.addNode(n21); el26.addNode(n22); el26.addNode(n14); model.add(el26);
		Element el27 = new BemBoundaryElement(); el27.setLabel("E27"); el27.addNode(n21); el27.addNode(n29); el27.addNode(n30); el27.addNode(n22); model.add(el27);
		Element el28 = new BemBoundaryElement(); el28.setLabel("E28"); el28.addNode(n29); el28.addNode(n37); el28.addNode(n38); el28.addNode(n30); model.add(el28);
		Element el29 = new BemBoundaryElement(); el29.setLabel("E29"); el29.addNode(n37); el29.addNode(n45); el29.addNode(n46); el29.addNode(n38); model.add(el29);
		Element el30 = new BemBoundaryElement(); el30.setLabel("E30"); el30.addNode(n45); el30.addNode(n53); el30.addNode(n54); el30.addNode(n46); model.add(el30);
		Element el31 = new BemBoundaryElement(); el31.setLabel("E31"); el31.addNode(n53); el31.addNode(n61); el31.addNode(n62); el31.addNode(n54); model.add(el31);
		Element el32 = new BemBoundaryElement(); el32.setLabel("E32"); el32.addNode(n61); el32.addNode(n69); el32.addNode(n70); el32.addNode(n62); model.add(el32);
		Element el33 = new BemBoundaryElement(); el33.setLabel("E33"); el33.addNode(n69); el33.addNode(n77); el33.addNode(n78); el33.addNode(n70); model.add(el33);
		Element el34 = new BemBoundaryElement(); el34.setLabel("E34"); el34.addNode(n77); el34.addNode(n85); el34.addNode(n86); el34.addNode(n78); model.add(el34);
		Element el35 = new BemBoundaryElement(); el35.setLabel("E35"); el35.addNode(n76); el35.addNode(n84); el35.addNode(n85); el35.addNode(n77); model.add(el35);
		Element el36 = new BemBoundaryElement(); el36.setLabel("E36"); el36.addNode(n68); el36.addNode(n76); el36.addNode(n77); el36.addNode(n69); model.add(el36);
		Element el37 = new BemBoundaryElement(); el37.setLabel("E37"); el37.addNode(n60); el37.addNode(n68); el37.addNode(n69); el37.addNode(n61); model.add(el37);
		Element el38 = new BemBoundaryElement(); el38.setLabel("E38"); el38.addNode(n52); el38.addNode(n60); el38.addNode(n61); el38.addNode(n53); model.add(el38);
		Element el39 = new BemBoundaryElement(); el39.setLabel("E39"); el39.addNode(n44); el39.addNode(n52); el39.addNode(n53); el39.addNode(n45); model.add(el39);
		Element el40 = new BemBoundaryElement(); el40.setLabel("E40"); el40.addNode(n36); el40.addNode(n44); el40.addNode(n45); el40.addNode(n37); model.add(el40);
		Element el41 = new BemBoundaryElement(); el41.setLabel("E41"); el41.addNode(n28); el41.addNode(n36); el41.addNode(n37); el41.addNode(n29); model.add(el41);
		Element el42 = new BemBoundaryElement(); el42.setLabel("E42"); el42.addNode(n20); el42.addNode(n28); el42.addNode(n29); el42.addNode(n21); model.add(el42);
		Element el43 = new BemBoundaryElement(); el43.setLabel("E43"); el43.addNode(n12); el43.addNode(n20); el43.addNode(n21); el43.addNode(n13); model.add(el43);
		Element el44 = new BemBoundaryElement(); el44.setLabel("E44"); el44.addNode(n3); el44.addNode(n12); el44.addNode(n13); el44.addNode(n4); model.add(el44);
		Element el45 = new BemBoundaryElement(); el45.setLabel("E45"); el45.addNode(n6); el45.addNode(n5); el45.addNode(n14); el45.addNode(n15); model.add(el45);
		Element el46 = new BemBoundaryElement(); el46.setLabel("E46"); el46.addNode(n15); el46.addNode(n14); el46.addNode(n22); el46.addNode(n23); model.add(el46);
		Element el47 = new BemBoundaryElement(); el47.setLabel("E47"); el47.addNode(n23); el47.addNode(n22); el47.addNode(n30); el47.addNode(n31); model.add(el47);
		Element el48 = new BemBoundaryElement(); el48.setLabel("E48"); el48.addNode(n31); el48.addNode(n30); el48.addNode(n38); el48.addNode(n39); model.add(el48);
		Element el49 = new BemBoundaryElement(); el49.setLabel("E49"); el49.addNode(n39); el49.addNode(n38); el49.addNode(n46); el49.addNode(n47); model.add(el49);
		Element el50 = new BemBoundaryElement(); el50.setLabel("E50"); el50.addNode(n47); el50.addNode(n46); el50.addNode(n54); el50.addNode(n55); model.add(el50);
		Element el51 = new BemBoundaryElement(); el51.setLabel("E51"); el51.addNode(n55); el51.addNode(n54); el51.addNode(n62); el51.addNode(n63); model.add(el51);
		Element el52 = new BemBoundaryElement(); el52.setLabel("E52"); el52.addNode(n63); el52.addNode(n62); el52.addNode(n70); el52.addNode(n71); model.add(el52);
		Element el53 = new BemBoundaryElement(); el53.setLabel("E53"); el53.addNode(n71); el53.addNode(n70); el53.addNode(n78); el53.addNode(n79); model.add(el53);
		Element el54 = new BemBoundaryElement(); el54.setLabel("E54"); el54.addNode(n79); el54.addNode(n78); el54.addNode(n86); el54.addNode(n87); model.add(el54);
		Element el55 = new BemBoundaryElement(); el55.setLabel("E55"); el55.addNode(n80); el55.addNode(n79); el55.addNode(n87); el55.addNode(n88); model.add(el55);
		Element el56 = new BemBoundaryElement(); el56.setLabel("E56"); el56.addNode(n72); el56.addNode(n71); el56.addNode(n79); el56.addNode(n80); model.add(el56);
		Element el57 = new BemBoundaryElement(); el57.setLabel("E57"); el57.addNode(n64); el57.addNode(n63); el57.addNode(n71); el57.addNode(n72); model.add(el57);
		Element el58 = new BemBoundaryElement(); el58.setLabel("E58"); el58.addNode(n56); el58.addNode(n55); el58.addNode(n63); el58.addNode(n64); model.add(el58);
		Element el59 = new BemBoundaryElement(); el59.setLabel("E59"); el59.addNode(n48); el59.addNode(n47); el59.addNode(n55); el59.addNode(n56); model.add(el59);
		Element el60 = new BemBoundaryElement(); el60.setLabel("E60"); el60.addNode(n40); el60.addNode(n39); el60.addNode(n47); el60.addNode(n48); model.add(el60);
		Element el61 = new BemBoundaryElement(); el61.setLabel("E61"); el61.addNode(n32); el61.addNode(n31); el61.addNode(n39); el61.addNode(n40); model.add(el61);
		Element el62 = new BemBoundaryElement(); el62.setLabel("E62"); el62.addNode(n24); el62.addNode(n23); el62.addNode(n31); el62.addNode(n32); model.add(el62);
		Element el63 = new BemBoundaryElement(); el63.setLabel("E63"); el63.addNode(n16); el63.addNode(n15); el63.addNode(n23); el63.addNode(n24); model.add(el63);
		Element el64 = new BemBoundaryElement(); el64.setLabel("E64"); el64.addNode(n7); el64.addNode(n6); el64.addNode(n15); el64.addNode(n16); model.add(el64);
		Element el65 = new BemBoundaryElement(); el65.setLabel("E65"); el65.addNode(n10); el65.addNode(n11); el65.addNode(n2); el65.addNode(n1); model.add(el65);
		Element el66 = new BemBoundaryElement(); el66.setLabel("E66"); el66.addNode(n18); el66.addNode(n19); el66.addNode(n11); el66.addNode(n10); model.add(el66);
		Element el67 = new BemBoundaryElement(); el67.setLabel("E67"); el67.addNode(n26); el67.addNode(n27); el67.addNode(n19); el67.addNode(n18); model.add(el67);
		Element el68 = new BemBoundaryElement(); el68.setLabel("E68"); el68.addNode(n34); el68.addNode(n35); el68.addNode(n27); el68.addNode(n26); model.add(el68);
		Element el69 = new BemBoundaryElement(); el69.setLabel("E69"); el69.addNode(n42); el69.addNode(n43); el69.addNode(n35); el69.addNode(n34); model.add(el69);
		Element el70 = new BemBoundaryElement(); el70.setLabel("E70"); el70.addNode(n50); el70.addNode(n51); el70.addNode(n43); el70.addNode(n42); model.add(el70);
		Element el71 = new BemBoundaryElement(); el71.setLabel("E71"); el71.addNode(n58); el71.addNode(n59); el71.addNode(n51); el71.addNode(n50); model.add(el71);
		Element el72 = new BemBoundaryElement(); el72.setLabel("E72"); el72.addNode(n66); el72.addNode(n67); el72.addNode(n59); el72.addNode(n58); model.add(el72);
		Element el73 = new BemBoundaryElement(); el73.setLabel("E73"); el73.addNode(n74); el73.addNode(n75); el73.addNode(n67); el73.addNode(n66); model.add(el73);
		Element el74 = new BemBoundaryElement(); el74.setLabel("E74"); el74.addNode(n82); el74.addNode(n83); el74.addNode(n75); el74.addNode(n74); model.add(el74);
		Element el75 = new BemBoundaryElement(); el75.setLabel("E75"); el75.addNode(n83); el75.addNode(n84); el75.addNode(n76); el75.addNode(n75); model.add(el75);
		Element el76 = new BemBoundaryElement(); el76.setLabel("E76"); el76.addNode(n75); el76.addNode(n76); el76.addNode(n68); el76.addNode(n67); model.add(el76);
		Element el77 = new BemBoundaryElement(); el77.setLabel("E77"); el77.addNode(n67); el77.addNode(n68); el77.addNode(n60); el77.addNode(n59); model.add(el77);
		Element el78 = new BemBoundaryElement(); el78.setLabel("E78"); el78.addNode(n59); el78.addNode(n60); el78.addNode(n52); el78.addNode(n51); model.add(el78);
		Element el79 = new BemBoundaryElement(); el79.setLabel("E79"); el79.addNode(n51); el79.addNode(n52); el79.addNode(n44); el79.addNode(n43); model.add(el79);
		Element el80 = new BemBoundaryElement(); el80.setLabel("E80"); el80.addNode(n43); el80.addNode(n44); el80.addNode(n36); el80.addNode(n35); model.add(el80);
		Element el81 = new BemBoundaryElement(); el81.setLabel("E81"); el81.addNode(n35); el81.addNode(n36); el81.addNode(n28); el81.addNode(n27); model.add(el81);
		Element el82 = new BemBoundaryElement(); el82.setLabel("E82"); el82.addNode(n27); el82.addNode(n28); el82.addNode(n20); el82.addNode(n19); model.add(el82);
		Element el83 = new BemBoundaryElement(); el83.setLabel("E83"); el83.addNode(n19); el83.addNode(n20); el83.addNode(n12); el83.addNode(n11); model.add(el83);
		Element el84 = new BemBoundaryElement(); el84.setLabel("E84"); el84.addNode(n11); el84.addNode(n12); el84.addNode(n3); el84.addNode(n2); model.add(el84);
		Element el85 = new BemBoundaryElement(); el85.setLabel("E85"); el85.addNode(n84); el85.addNode(n83); el85.addNode(n90); el85.addNode(n85); model.add(el85);
		Element el86 = new BemBoundaryElement(); el86.setLabel("E86"); el86.addNode(n83); el86.addNode(n82); el86.addNode(n89); el86.addNode(n90); model.add(el86);
		Element el87 = new BemBoundaryElement(); el87.setLabel("E87"); el87.addNode(n90); el87.addNode(n89); el87.addNode(n88); el87.addNode(n87); model.add(el87);
		Element el88 = new BemBoundaryElement(); el88.setLabel("E88"); el88.addNode(n85); el88.addNode(n90); el88.addNode(n87); el88.addNode(n86); model.add(el88);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			model.getElementsList().get(i).setShape(shapeQ4);		

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
				if (e == "E1" || e == "E2" || e == "E3" || e == "E4") {
					HashMap<String, Object> hashfalsefalsefalse = new HashMap<String, Object>(); hashfalsefalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsefalsefalse);
				} else {
					HashMap<String, Object> hashtruetruetrue = new HashMap<String, Object>(); hashtruetruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetruetrue);				
				}
			}			
		}

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvL1 = new DoublePointValues(); dpvL1.addPointValue(0); dpvL1.addPointValue(20); dpvL1.addPointValue(0);

		// ------------------------------------	

		ElementLoad elmLoadL1 = new ElementLineLoad();
		PointLoad ptLoadL11 = new PointLoad(); ptLoadL11.setLoad(dpvL1); elmLoadL1.add(ptLoadL11);
		PointLoad ptLoadL12 = new PointLoad(); ptLoadL12.setLoad(dpvL1); elmLoadL1.add(ptLoadL12);
		PointLoad ptLoadL13 = new PointLoad(); ptLoadL13.setLoad(dpvL1); elmLoadL1.add(ptLoadL13);
		PointLoad ptLoadL14 = new PointLoad(); ptLoadL14.setLoad(dpvL1); elmLoadL1.add(ptLoadL14);
		elmLoadL1.initShape();		
			
		load.addLineLoad(el85, elmLoadL1);
		load.addLineLoad(el86, elmLoadL1);
		load.addLineLoad(el87, elmLoadL1);
		load.addLineLoad(el88, elmLoadL1);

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

	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {
		
		IVector v = assembler.getXu();	 

		//c++ (S3D0)
		//    -10.3886
		//    -20.988
		//    -8.39684
		assertEquals("error", -7.792303 / v.getElement(0), 1, 1e-3);
		assertEquals("error", -26.11386 / v.getElement(1), 1, 1e-3);
		assertEquals("error", -6.214297 / v.getElement(2), 1, 1e-3);

		//c++ (S3D0 node 8)
		//node 35
		//    0.00165777
		//    0.0498
		//    -0.00311006
		assertEquals("error", 0.00150453 / v.getElement(261), 1, 1e-3);
		assertEquals("error", 0.04902363 / v.getElement(262), 1, 1e-3);
		assertEquals("error", -0.00298767 / v.getElement(263), 1, 1e-3);
		
	}

}
