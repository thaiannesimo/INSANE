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

public class BEM3DElasticT0138Test extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {

		setUpNodes1();

		setUpElements1();

		setUpLoading();

	}

	/**  */
	public void setUpNodes1() {	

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
		BemNode n4 = new BemNode(new IPoint3d(-5, 0, -5)); n4.setLabel("N4"); model.add(n4); n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n5 = new BemNode(new IPoint3d(0, 0, -5)); n5.setLabel("N5"); model.add(n5); n5.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n6 = new BemNode(new IPoint3d(5, 0, -5)); n6.setLabel("N6"); model.add(n6); n6.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n7 = new BemNode(new IPoint3d(-5, 0, 0)); n7.setLabel("N7"); model.add(n7); n7.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n8 = new BemNode(new IPoint3d(0, 0, 0)); n8.setLabel("N8"); model.add(n8); n8.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n9 = new BemNode(new IPoint3d(5, 0, 0)); n9.setLabel("N9"); model.add(n9); n9.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n10 = new BemNode(new IPoint3d(-5, 0, 5)); n10.setLabel("N10"); model.add(n10); n10.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n11 = new BemNode(new IPoint3d(0, 0, 5)); n11.setLabel("N11"); model.add(n11); n11.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n12 = new BemNode(new IPoint3d(5, 0, 5)); n12.setLabel("N12"); model.add(n12); n12.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n13 = new BemNode(new IPoint3d(-5, 0, 10)); n13.setLabel("N13"); model.add(n13); n13.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n14 = new BemNode(new IPoint3d(0, 0, 10)); n14.setLabel("N14"); model.add(n14); n14.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
		BemNode n15 = new BemNode(new IPoint3d(5, 0, 10)); n15.setLabel("N15"); model.add(n15); n15.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);

		BemNode n16 = new BemNode(new IPoint3d(-5, 5, -10)); n16.setLabel("N16"); model.add(n16); n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n17 = new BemNode(new IPoint3d(0, 5, -10)); n17.setLabel("N17"); model.add(n17); n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n18 = new BemNode(new IPoint3d(5, 5, -10)); n18.setLabel("N18"); model.add(n18); n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n19 = new BemNode(new IPoint3d(5, 5, -5)); n19.setLabel("N19"); model.add(n19); n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n20 = new BemNode(new IPoint3d(5, 5, 0)); n20.setLabel("N20"); model.add(n20); n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n21 = new BemNode(new IPoint3d(5, 5, 5)); n21.setLabel("N21"); model.add(n21); n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n22 = new BemNode(new IPoint3d(5, 5, 10)); n22.setLabel("N22"); model.add(n22); n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n23 = new BemNode(new IPoint3d(0, 5, 10)); n23.setLabel("N23"); model.add(n23); n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n24 = new BemNode(new IPoint3d(-5, 5, 10)); n24.setLabel("N24"); model.add(n24); n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n25 = new BemNode(new IPoint3d(-5, 5, 5)); n25.setLabel("N25"); model.add(n25); n25.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n26 = new BemNode(new IPoint3d(-5, 5, 0)); n26.setLabel("N26"); model.add(n26); n26.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n27 = new BemNode(new IPoint3d(-5, 5, -5)); n27.setLabel("N27"); model.add(n27); n27.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n28 = new BemNode(new IPoint3d(-5, 10, -10)); n28.setLabel("N28"); model.add(n28); n28.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n29 = new BemNode(new IPoint3d(0, 10, -10)); n29.setLabel("N29"); model.add(n29); n29.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n30 = new BemNode(new IPoint3d(5, 10, -10)); n30.setLabel("N30"); model.add(n30); n30.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n31 = new BemNode(new IPoint3d(5, 10, -5)); n31.setLabel("N31"); model.add(n31); n31.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n32 = new BemNode(new IPoint3d(5, 10, 0)); n32.setLabel("N32"); model.add(n32); n32.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n33 = new BemNode(new IPoint3d(5, 10, 5)); n33.setLabel("N33"); model.add(n33); n33.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n34 = new BemNode(new IPoint3d(5, 10, 10)); n34.setLabel("N34"); model.add(n34); n34.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n35 = new BemNode(new IPoint3d(0, 10, 10)); n35.setLabel("N35"); model.add(n35); n35.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n36 = new BemNode(new IPoint3d(-5, 10, 10)); n36.setLabel("N36"); model.add(n36); n36.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n37 = new BemNode(new IPoint3d(-5, 10, 5)); n37.setLabel("N37"); model.add(n37); n37.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n38 = new BemNode(new IPoint3d(-5, 10, 0)); n38.setLabel("N38"); model.add(n38); n38.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n39 = new BemNode(new IPoint3d(-5, 10, -5)); n39.setLabel("N39"); model.add(n39); n39.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n40 = new BemNode(new IPoint3d(-5, 15, -10)); n40.setLabel("N40"); model.add(n40); n40.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n41 = new BemNode(new IPoint3d(0, 15, -10)); n41.setLabel("N41"); model.add(n41); n41.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n42 = new BemNode(new IPoint3d(5, 15, -10)); n42.setLabel("N42"); model.add(n42); n42.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n43 = new BemNode(new IPoint3d(5, 15, -5)); n43.setLabel("N43"); model.add(n43); n43.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n44 = new BemNode(new IPoint3d(5, 15, 0)); n44.setLabel("N44"); model.add(n44); n44.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n45 = new BemNode(new IPoint3d(5, 15, 5)); n45.setLabel("N45"); model.add(n45); n45.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n46 = new BemNode(new IPoint3d(5, 15, 10)); n46.setLabel("N46"); model.add(n46); n46.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n47 = new BemNode(new IPoint3d(0, 15, 10)); n47.setLabel("N47"); model.add(n47); n47.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n48 = new BemNode(new IPoint3d(-5, 15, 10)); n48.setLabel("N48"); model.add(n48); n48.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n49 = new BemNode(new IPoint3d(-5, 15, 5)); n49.setLabel("N49"); model.add(n49); n49.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n50 = new BemNode(new IPoint3d(-5, 15, 0)); n50.setLabel("N50"); model.add(n50); n50.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n51 = new BemNode(new IPoint3d(-5, 15, -5)); n51.setLabel("N51"); model.add(n51); n51.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n52 = new BemNode(new IPoint3d(-5, 20, -10)); n52.setLabel("N52"); model.add(n52); n52.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n53 = new BemNode(new IPoint3d(0, 20, -10)); n53.setLabel("N53"); model.add(n53); n53.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n54 = new BemNode(new IPoint3d(5, 20, -10)); n54.setLabel("N54"); model.add(n54); n54.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n55 = new BemNode(new IPoint3d(5, 20, -5)); n55.setLabel("N55"); model.add(n55); n55.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n56 = new BemNode(new IPoint3d(5, 20, 0)); n56.setLabel("N56"); model.add(n56); n56.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n57 = new BemNode(new IPoint3d(5, 20, 5)); n57.setLabel("N57"); model.add(n57); n57.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n58 = new BemNode(new IPoint3d(5, 20, 10)); n58.setLabel("N58"); model.add(n58); n58.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n59 = new BemNode(new IPoint3d(0, 20, 10)); n59.setLabel("N59"); model.add(n59); n59.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n60 = new BemNode(new IPoint3d(-5, 20, 10)); n60.setLabel("N60"); model.add(n60); n60.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n61 = new BemNode(new IPoint3d(-5, 20, 5)); n61.setLabel("N61"); model.add(n61); n61.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n62 = new BemNode(new IPoint3d(-5, 20, 0)); n62.setLabel("N62"); model.add(n62); n62.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n63 = new BemNode(new IPoint3d(-5, 20, -5)); n63.setLabel("N63"); model.add(n63); n63.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n64 = new BemNode(new IPoint3d(-5, 25, -10)); n64.setLabel("N64"); model.add(n64); n64.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n65 = new BemNode(new IPoint3d(0, 25, -10)); n65.setLabel("N65"); model.add(n65); n65.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n66 = new BemNode(new IPoint3d(5, 25, -10)); n66.setLabel("N66"); model.add(n66); n66.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n67 = new BemNode(new IPoint3d(5, 25, -5)); n67.setLabel("N67"); model.add(n67); n67.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n68 = new BemNode(new IPoint3d(5, 25, 0)); n68.setLabel("N68"); model.add(n68); n68.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n69 = new BemNode(new IPoint3d(5, 25, 5)); n69.setLabel("N69"); model.add(n69); n69.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n70 = new BemNode(new IPoint3d(5, 25, 10)); n70.setLabel("N70"); model.add(n70); n70.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n71 = new BemNode(new IPoint3d(0, 25, 10)); n71.setLabel("N71"); model.add(n71); n71.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n72 = new BemNode(new IPoint3d(-5, 25, 10)); n72.setLabel("N72"); model.add(n72); n72.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n73 = new BemNode(new IPoint3d(-5, 25, 5)); n73.setLabel("N73"); model.add(n73); n73.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n74 = new BemNode(new IPoint3d(-5, 25, 0)); n74.setLabel("N74"); model.add(n74); n74.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n75 = new BemNode(new IPoint3d(-5, 25, -5)); n75.setLabel("N75"); model.add(n75); n75.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n76 = new BemNode(new IPoint3d(-5, 30, -10)); n76.setLabel("N76"); model.add(n76); n76.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n77 = new BemNode(new IPoint3d(0, 30, -10)); n77.setLabel("N77"); model.add(n77); n77.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n78 = new BemNode(new IPoint3d(5, 30, -10)); n78.setLabel("N78"); model.add(n78); n78.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n79 = new BemNode(new IPoint3d(5, 30, -5)); n79.setLabel("N79"); model.add(n79); n79.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n80 = new BemNode(new IPoint3d(5, 30, 0)); n80.setLabel("N80"); model.add(n80); n80.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n81 = new BemNode(new IPoint3d(5, 30, 5)); n81.setLabel("N81"); model.add(n81); n81.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n82 = new BemNode(new IPoint3d(5, 30, 10)); n82.setLabel("N82"); model.add(n82); n82.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n83 = new BemNode(new IPoint3d(0, 30, 10)); n83.setLabel("N83"); model.add(n83); n83.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n84 = new BemNode(new IPoint3d(-5, 30, 10)); n84.setLabel("N84"); model.add(n84); n84.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n85 = new BemNode(new IPoint3d(-5, 30, 5)); n85.setLabel("N85"); model.add(n85); n85.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n86 = new BemNode(new IPoint3d(-5, 30, 0)); n86.setLabel("N86"); model.add(n86); n86.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n87 = new BemNode(new IPoint3d(-5, 30, -5)); n87.setLabel("N87"); model.add(n87); n87.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n88 = new BemNode(new IPoint3d(-5, 35, -10)); n88.setLabel("N88"); model.add(n88); n88.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n89 = new BemNode(new IPoint3d(0, 35, -10)); n89.setLabel("N89"); model.add(n89); n89.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n90 = new BemNode(new IPoint3d(5, 35, -10)); n90.setLabel("N90"); model.add(n90); n90.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n91 = new BemNode(new IPoint3d(5, 35, -5)); n91.setLabel("N91"); model.add(n91); n91.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n92 = new BemNode(new IPoint3d(5, 35, 0)); n92.setLabel("N92"); model.add(n92); n92.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n93 = new BemNode(new IPoint3d(5, 35, 5)); n93.setLabel("N93"); model.add(n93); n93.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n94 = new BemNode(new IPoint3d(5, 35, 10)); n94.setLabel("N94"); model.add(n94); n94.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n95 = new BemNode(new IPoint3d(0, 35, 10)); n95.setLabel("N95"); model.add(n95); n95.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n96 = new BemNode(new IPoint3d(-5, 35, 10)); n96.setLabel("N96"); model.add(n96); n96.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n97 = new BemNode(new IPoint3d(-5, 35, 5)); n97.setLabel("N97"); model.add(n97); n97.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n98 = new BemNode(new IPoint3d(-5, 35, 0)); n98.setLabel("N98"); model.add(n98); n98.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n99 = new BemNode(new IPoint3d(-5, 35, -5)); n99.setLabel("N99"); model.add(n99); n99.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n100 = new BemNode(new IPoint3d(-5, 40, -10)); n100.setLabel("N100"); model.add(n100); n100.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n101 = new BemNode(new IPoint3d(0, 40, -10)); n101.setLabel("N101"); model.add(n101); n101.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n102 = new BemNode(new IPoint3d(5, 40, -10)); n102.setLabel("N102"); model.add(n102); n102.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n103 = new BemNode(new IPoint3d(5, 40, -5)); n103.setLabel("N103"); model.add(n103); n103.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n104 = new BemNode(new IPoint3d(5, 40, 0)); n104.setLabel("N104"); model.add(n104); n104.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n105 = new BemNode(new IPoint3d(5, 40, 5)); n105.setLabel("N105"); model.add(n105); n105.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n106 = new BemNode(new IPoint3d(5, 40, 10)); n106.setLabel("N106"); model.add(n106); n106.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n107 = new BemNode(new IPoint3d(0, 40, 10)); n107.setLabel("N107"); model.add(n107); n107.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n108 = new BemNode(new IPoint3d(-5, 40, 10)); n108.setLabel("N108"); model.add(n108); n108.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n109 = new BemNode(new IPoint3d(-5, 40, 5)); n109.setLabel("N109"); model.add(n109); n109.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n110 = new BemNode(new IPoint3d(-5, 40, 0)); n110.setLabel("N110"); model.add(n110); n110.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n111 = new BemNode(new IPoint3d(-5, 40, -5)); n111.setLabel("N111"); model.add(n111); n111.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n112 = new BemNode(new IPoint3d(-5, 45, -10)); n112.setLabel("N112"); model.add(n112); n112.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n113 = new BemNode(new IPoint3d(0, 45, -10)); n113.setLabel("N113"); model.add(n113); n113.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n114 = new BemNode(new IPoint3d(5, 45, -10)); n114.setLabel("N114"); model.add(n114); n114.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n115 = new BemNode(new IPoint3d(5, 45, -5)); n115.setLabel("N115"); model.add(n115); n115.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n116 = new BemNode(new IPoint3d(5, 45, 0)); n116.setLabel("N116"); model.add(n116); n116.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n117 = new BemNode(new IPoint3d(5, 45, 5)); n117.setLabel("N117"); model.add(n117); n117.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n118 = new BemNode(new IPoint3d(5, 45, 10)); n118.setLabel("N118"); model.add(n118); n118.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n119 = new BemNode(new IPoint3d(0, 45, 10)); n119.setLabel("N119"); model.add(n119); n119.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n120 = new BemNode(new IPoint3d(-5, 45, 10)); n120.setLabel("N120"); model.add(n120); n120.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n121 = new BemNode(new IPoint3d(-5, 45, 5)); n121.setLabel("N121"); model.add(n121); n121.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n122 = new BemNode(new IPoint3d(-5, 45, 0)); n122.setLabel("N122"); model.add(n122); n122.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n123 = new BemNode(new IPoint3d(-5, 45, -5)); n123.setLabel("N123"); model.add(n123); n123.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

		BemNode n124 = new BemNode(new IPoint3d(-5, 50, -10)); n124.setLabel("N124"); model.add(n124); n124.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n125 = new BemNode(new IPoint3d(0, 50, -10)); n125.setLabel("N125"); model.add(n125); n125.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n126 = new BemNode(new IPoint3d(5, 50, -10)); n126.setLabel("N126"); model.add(n126); n126.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n127 = new BemNode(new IPoint3d(-5, 50, -5)); n127.setLabel("N127"); model.add(n127); n127.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n128 = new BemNode(new IPoint3d(0, 50, -5)); n128.setLabel("N128"); model.add(n128); n128.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n129 = new BemNode(new IPoint3d(5, 50, -5)); n129.setLabel("N129"); model.add(n129); n129.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n130 = new BemNode(new IPoint3d(-5, 50, 0)); n130.setLabel("N130"); model.add(n130); n130.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n131 = new BemNode(new IPoint3d(0, 50, 0)); n131.setLabel("N131"); model.add(n131); n131.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n132 = new BemNode(new IPoint3d(5, 50, 0)); n132.setLabel("N132"); model.add(n132); n132.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n133 = new BemNode(new IPoint3d(-5, 50, 5)); n133.setLabel("N133"); model.add(n133); n133.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n134 = new BemNode(new IPoint3d(0, 50, 5)); n134.setLabel("N134"); model.add(n134); n134.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n135 = new BemNode(new IPoint3d(5, 50, 5)); n135.setLabel("N135"); model.add(n135); n135.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n136 = new BemNode(new IPoint3d(-5, 50, 10)); n136.setLabel("N136"); model.add(n136); n136.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n137 = new BemNode(new IPoint3d(0, 50, 10)); n137.setLabel("N137"); model.add(n137); n137.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
		BemNode n138 = new BemNode(new IPoint3d(5, 50, 10)); n138.setLabel("N138"); model.add(n138); n138.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

	}

	/**  */
	public void setUpElements1() {

		Element el129 = new BemBoundaryElement(); el129.setLabel("E129"); el129.addNode(model.getNode("N126")); el129.addNode(model.getNode("N125")); el129.addNode(model.getNode("N128")); el129.addNode(model.getNode("N129")); model.add(el129);	Element el130 = new BemBoundaryElement(); el130.setLabel("E130"); el130.addNode(model.getNode("N125")); el130.addNode(model.getNode("N124")); el130.addNode(model.getNode("N127")); el130.addNode(model.getNode("N128")); model.add(el130);
		Element el131 = new BemBoundaryElement(); el131.setLabel("E131"); el131.addNode(model.getNode("N129")); el131.addNode(model.getNode("N128")); el131.addNode(model.getNode("N131")); el131.addNode(model.getNode("N132")); model.add(el131);	Element el132 = new BemBoundaryElement(); el132.setLabel("E132"); el132.addNode(model.getNode("N128")); el132.addNode(model.getNode("N127")); el132.addNode(model.getNode("N130")); el132.addNode(model.getNode("N131")); model.add(el132);
		Element el133 = new BemBoundaryElement(); el133.setLabel("E133"); el133.addNode(model.getNode("N132")); el133.addNode(model.getNode("N131")); el133.addNode(model.getNode("N134")); el133.addNode(model.getNode("N135")); model.add(el133);	Element el134 = new BemBoundaryElement(); el134.setLabel("E134"); el134.addNode(model.getNode("N131")); el134.addNode(model.getNode("N130")); el134.addNode(model.getNode("N133")); el134.addNode(model.getNode("N134")); model.add(el134);
		Element el135 = new BemBoundaryElement(); el135.setLabel("E135"); el135.addNode(model.getNode("N135")); el135.addNode(model.getNode("N134")); el135.addNode(model.getNode("N137")); el135.addNode(model.getNode("N138")); model.add(el135);	Element el136 = new BemBoundaryElement(); el136.setLabel("E136"); el136.addNode(model.getNode("N134")); el136.addNode(model.getNode("N133")); el136.addNode(model.getNode("N136")); el136.addNode(model.getNode("N137")); model.add(el136);
			
		Element el109 = new BemBoundaryElement(); el109.setLabel("E109"); el109.addNode(model.getNode("N13")); el109.addNode(model.getNode("N14")); el109.addNode(model.getNode("N23")); el109.addNode(model.getNode("N24")); model.add(el109);	Element el110 = new BemBoundaryElement(); el110.setLabel("E110"); el110.addNode(model.getNode("N14")); el110.addNode(model.getNode("N15")); el110.addNode(model.getNode("N22")); el110.addNode(model.getNode("N23")); model.add(el110);
		Element el111 = new BemBoundaryElement(); el111.setLabel("E111"); el111.addNode(model.getNode("N24")); el111.addNode(model.getNode("N23")); el111.addNode(model.getNode("N35")); el111.addNode(model.getNode("N36")); model.add(el111);	Element el112 = new BemBoundaryElement(); el112.setLabel("E112"); el112.addNode(model.getNode("N23")); el112.addNode(model.getNode("N22")); el112.addNode(model.getNode("N34")); el112.addNode(model.getNode("N35")); model.add(el112);
		Element el113 = new BemBoundaryElement(); el113.setLabel("E113"); el113.addNode(model.getNode("N36")); el113.addNode(model.getNode("N35")); el113.addNode(model.getNode("N47")); el113.addNode(model.getNode("N48")); model.add(el113);	Element el114 = new BemBoundaryElement(); el114.setLabel("E114"); el114.addNode(model.getNode("N35")); el114.addNode(model.getNode("N34")); el114.addNode(model.getNode("N46")); el114.addNode(model.getNode("N47")); model.add(el114);
		Element el115 = new BemBoundaryElement(); el115.setLabel("E115"); el115.addNode(model.getNode("N48")); el115.addNode(model.getNode("N47")); el115.addNode(model.getNode("N59")); el115.addNode(model.getNode("N60")); model.add(el115);	Element el116 = new BemBoundaryElement(); el116.setLabel("E116"); el116.addNode(model.getNode("N47")); el116.addNode(model.getNode("N46")); el116.addNode(model.getNode("N58")); el116.addNode(model.getNode("N59")); model.add(el116);
		Element el117 = new BemBoundaryElement(); el117.setLabel("E117"); el117.addNode(model.getNode("N60")); el117.addNode(model.getNode("N59")); el117.addNode(model.getNode("N71")); el117.addNode(model.getNode("N72")); model.add(el117);	Element el118 = new BemBoundaryElement(); el118.setLabel("E118"); el118.addNode(model.getNode("N59")); el118.addNode(model.getNode("N58")); el118.addNode(model.getNode("N70")); el118.addNode(model.getNode("N71")); model.add(el118);
		Element el119 = new BemBoundaryElement(); el119.setLabel("E119"); el119.addNode(model.getNode("N72")); el119.addNode(model.getNode("N71")); el119.addNode(model.getNode("N83")); el119.addNode(model.getNode("N84")); model.add(el119);	Element el120 = new BemBoundaryElement(); el120.setLabel("E120"); el120.addNode(model.getNode("N71")); el120.addNode(model.getNode("N70")); el120.addNode(model.getNode("N82")); el120.addNode(model.getNode("N83")); model.add(el120);
		Element el121 = new BemBoundaryElement(); el121.setLabel("E121"); el121.addNode(model.getNode("N84")); el121.addNode(model.getNode("N83")); el121.addNode(model.getNode("N95")); el121.addNode(model.getNode("N96")); model.add(el121);	Element el122 = new BemBoundaryElement(); el122.setLabel("E122"); el122.addNode(model.getNode("N83")); el122.addNode(model.getNode("N82")); el122.addNode(model.getNode("N94")); el122.addNode(model.getNode("N95")); model.add(el122);
		Element el123 = new BemBoundaryElement(); el123.setLabel("E123"); el123.addNode(model.getNode("N96")); el123.addNode(model.getNode("N95")); el123.addNode(model.getNode("N107")); el123.addNode(model.getNode("N108")); model.add(el123);	Element el124 = new BemBoundaryElement(); el124.setLabel("E124"); el124.addNode(model.getNode("N95")); el124.addNode(model.getNode("N94")); el124.addNode(model.getNode("N106")); el124.addNode(model.getNode("N107")); model.add(el124);
		Element el125 = new BemBoundaryElement(); el125.setLabel("E125"); el125.addNode(model.getNode("N108")); el125.addNode(model.getNode("N107")); el125.addNode(model.getNode("N119")); el125.addNode(model.getNode("N120")); model.add(el125);	Element el126 = new BemBoundaryElement(); el126.setLabel("E126"); el126.addNode(model.getNode("N107")); el126.addNode(model.getNode("N106")); el126.addNode(model.getNode("N118")); el126.addNode(model.getNode("N119")); model.add(el126);
		Element el127 = new BemBoundaryElement(); el127.setLabel("E127"); el127.addNode(model.getNode("N120")); el127.addNode(model.getNode("N119")); el127.addNode(model.getNode("N137")); el127.addNode(model.getNode("N136")); model.add(el127);	Element el128 = new BemBoundaryElement(); el128.setLabel("E128"); el128.addNode(model.getNode("N119")); el128.addNode(model.getNode("N118")); el128.addNode(model.getNode("N138")); el128.addNode(model.getNode("N137")); model.add(el128);
			
		Element el1 = new BemBoundaryElement(); el1.setLabel("E1"); el1.addNode(model.getNode("N1")); el1.addNode(model.getNode("N2")); el1.addNode(model.getNode("N5")); el1.addNode(model.getNode("N4")); model.add(el1);	Element el2 = new BemBoundaryElement(); el2.setLabel("E2"); el2.addNode(model.getNode("N2")); el2.addNode(model.getNode("N3")); el2.addNode(model.getNode("N6")); el2.addNode(model.getNode("N5")); model.add(el2);
		Element el3 = new BemBoundaryElement(); el3.setLabel("E3"); el3.addNode(model.getNode("N4")); el3.addNode(model.getNode("N5")); el3.addNode(model.getNode("N8")); el3.addNode(model.getNode("N7")); model.add(el3);	Element el4 = new BemBoundaryElement(); el4.setLabel("E4"); el4.addNode(model.getNode("N5")); el4.addNode(model.getNode("N6")); el4.addNode(model.getNode("N9")); el4.addNode(model.getNode("N8")); model.add(el4);
		Element el5 = new BemBoundaryElement(); el5.setLabel("E5"); el5.addNode(model.getNode("N7")); el5.addNode(model.getNode("N8")); el5.addNode(model.getNode("N11")); el5.addNode(model.getNode("N10")); model.add(el5);	Element el6 = new BemBoundaryElement(); el6.setLabel("E6"); el6.addNode(model.getNode("N8")); el6.addNode(model.getNode("N9")); el6.addNode(model.getNode("N12")); el6.addNode(model.getNode("N11")); model.add(el6);
		Element el7 = new BemBoundaryElement(); el7.setLabel("E7"); el7.addNode(model.getNode("N10")); el7.addNode(model.getNode("N11")); el7.addNode(model.getNode("N14")); el7.addNode(model.getNode("N13")); model.add(el7);	Element el8 = new BemBoundaryElement(); el8.setLabel("E8"); el8.addNode(model.getNode("N11")); el8.addNode(model.getNode("N12")); el8.addNode(model.getNode("N15")); el8.addNode(model.getNode("N14")); model.add(el8);
			
		Element el49 = new BemBoundaryElement(); el49.setLabel("E49"); el49.addNode(model.getNode("N16")); el49.addNode(model.getNode("N17")); el49.addNode(model.getNode("N2")); el49.addNode(model.getNode("N1")); model.add(el49);	Element el50 = new BemBoundaryElement(); el50.setLabel("E50"); el50.addNode(model.getNode("N17")); el50.addNode(model.getNode("N18")); el50.addNode(model.getNode("N3")); el50.addNode(model.getNode("N2")); model.add(el50);
		Element el51 = new BemBoundaryElement(); el51.setLabel("E51"); el51.addNode(model.getNode("N28")); el51.addNode(model.getNode("N29")); el51.addNode(model.getNode("N17")); el51.addNode(model.getNode("N16")); model.add(el51);	Element el52 = new BemBoundaryElement(); el52.setLabel("E52"); el52.addNode(model.getNode("N29")); el52.addNode(model.getNode("N30")); el52.addNode(model.getNode("N18")); el52.addNode(model.getNode("N17")); model.add(el52);
		Element el53 = new BemBoundaryElement(); el53.setLabel("E53"); el53.addNode(model.getNode("N40")); el53.addNode(model.getNode("N41")); el53.addNode(model.getNode("N29")); el53.addNode(model.getNode("N28")); model.add(el53);	Element el54 = new BemBoundaryElement(); el54.setLabel("E54"); el54.addNode(model.getNode("N41")); el54.addNode(model.getNode("N42")); el54.addNode(model.getNode("N30")); el54.addNode(model.getNode("N29")); model.add(el54);
		Element el55 = new BemBoundaryElement(); el55.setLabel("E55"); el55.addNode(model.getNode("N52")); el55.addNode(model.getNode("N53")); el55.addNode(model.getNode("N41")); el55.addNode(model.getNode("N40")); model.add(el55);	Element el56 = new BemBoundaryElement(); el56.setLabel("E56"); el56.addNode(model.getNode("N53")); el56.addNode(model.getNode("N54")); el56.addNode(model.getNode("N42")); el56.addNode(model.getNode("N41")); model.add(el56);
		Element el57 = new BemBoundaryElement(); el57.setLabel("E57"); el57.addNode(model.getNode("N64")); el57.addNode(model.getNode("N65")); el57.addNode(model.getNode("N53")); el57.addNode(model.getNode("N52")); model.add(el57);	Element el58 = new BemBoundaryElement(); el58.setLabel("E58"); el58.addNode(model.getNode("N65")); el58.addNode(model.getNode("N66")); el58.addNode(model.getNode("N54")); el58.addNode(model.getNode("N53")); model.add(el58);
		Element el59 = new BemBoundaryElement(); el59.setLabel("E59"); el59.addNode(model.getNode("N76")); el59.addNode(model.getNode("N77")); el59.addNode(model.getNode("N65")); el59.addNode(model.getNode("N64")); model.add(el59);	Element el60 = new BemBoundaryElement(); el60.setLabel("E60"); el60.addNode(model.getNode("N77")); el60.addNode(model.getNode("N78")); el60.addNode(model.getNode("N66")); el60.addNode(model.getNode("N65")); model.add(el60);
		Element el61 = new BemBoundaryElement(); el61.setLabel("E61"); el61.addNode(model.getNode("N88")); el61.addNode(model.getNode("N89")); el61.addNode(model.getNode("N77")); el61.addNode(model.getNode("N76")); model.add(el61);	Element el62 = new BemBoundaryElement(); el62.setLabel("E62"); el62.addNode(model.getNode("N89")); el62.addNode(model.getNode("N90")); el62.addNode(model.getNode("N78")); el62.addNode(model.getNode("N77")); model.add(el62);
		Element el63 = new BemBoundaryElement(); el63.setLabel("E63"); el63.addNode(model.getNode("N100")); el63.addNode(model.getNode("N101")); el63.addNode(model.getNode("N89")); el63.addNode(model.getNode("N88")); model.add(el63);	Element el64 = new BemBoundaryElement(); el64.setLabel("E64"); el64.addNode(model.getNode("N101")); el64.addNode(model.getNode("N102")); el64.addNode(model.getNode("N90")); el64.addNode(model.getNode("N89")); model.add(el64);
		Element el65 = new BemBoundaryElement(); el65.setLabel("E65"); el65.addNode(model.getNode("N112")); el65.addNode(model.getNode("N113")); el65.addNode(model.getNode("N101")); el65.addNode(model.getNode("N100")); model.add(el65);	Element el66 = new BemBoundaryElement(); el66.setLabel("E66"); el66.addNode(model.getNode("N113")); el66.addNode(model.getNode("N114")); el66.addNode(model.getNode("N102")); el66.addNode(model.getNode("N101")); model.add(el66);
		Element el67 = new BemBoundaryElement(); el67.setLabel("E67"); el67.addNode(model.getNode("N124")); el67.addNode(model.getNode("N125")); el67.addNode(model.getNode("N113")); el67.addNode(model.getNode("N112")); model.add(el67);	Element el68 = new BemBoundaryElement(); el68.setLabel("E68"); el68.addNode(model.getNode("N125")); el68.addNode(model.getNode("N126")); el68.addNode(model.getNode("N114")); el68.addNode(model.getNode("N113")); model.add(el68);

		Element el13 = new BemBoundaryElement(); el13.setLabel("E13"); el13.addNode(model.getNode("N37")); el13.addNode(model.getNode("N25")); el13.addNode(model.getNode("N24")); el13.addNode(model.getNode("N36")); model.add(el13);	Element el14 = new BemBoundaryElement(); el14.setLabel("E14"); el14.addNode(model.getNode("N38")); el14.addNode(model.getNode("N26")); el14.addNode(model.getNode("N25")); el14.addNode(model.getNode("N37")); model.add(el14);	Element el15 = new BemBoundaryElement(); el15.setLabel("E15"); el15.addNode(model.getNode("N39")); el15.addNode(model.getNode("N27")); el15.addNode(model.getNode("N26")); el15.addNode(model.getNode("N38")); model.add(el15);	Element el16 = new BemBoundaryElement(); el16.setLabel("E16"); el16.addNode(model.getNode("N28")); el16.addNode(model.getNode("N16")); el16.addNode(model.getNode("N27")); el16.addNode(model.getNode("N39")); model.add(el16);
		Element el17 = new BemBoundaryElement(); el17.setLabel("E17"); el17.addNode(model.getNode("N49")); el17.addNode(model.getNode("N37")); el17.addNode(model.getNode("N36")); el17.addNode(model.getNode("N48")); model.add(el17);	Element el18 = new BemBoundaryElement(); el18.setLabel("E18"); el18.addNode(model.getNode("N50")); el18.addNode(model.getNode("N38")); el18.addNode(model.getNode("N37")); el18.addNode(model.getNode("N49")); model.add(el18);	Element el19 = new BemBoundaryElement(); el19.setLabel("E19"); el19.addNode(model.getNode("N51")); el19.addNode(model.getNode("N39")); el19.addNode(model.getNode("N38")); el19.addNode(model.getNode("N50")); model.add(el19);	Element el20 = new BemBoundaryElement(); el20.setLabel("E20"); el20.addNode(model.getNode("N40")); el20.addNode(model.getNode("N28")); el20.addNode(model.getNode("N39")); el20.addNode(model.getNode("N51")); model.add(el20);
		Element el21 = new BemBoundaryElement(); el21.setLabel("E21"); el21.addNode(model.getNode("N61")); el21.addNode(model.getNode("N49")); el21.addNode(model.getNode("N48")); el21.addNode(model.getNode("N60")); model.add(el21);	Element el22 = new BemBoundaryElement(); el22.setLabel("E22"); el22.addNode(model.getNode("N62")); el22.addNode(model.getNode("N50")); el22.addNode(model.getNode("N49")); el22.addNode(model.getNode("N61")); model.add(el22);	Element el23 = new BemBoundaryElement(); el23.setLabel("E23"); el23.addNode(model.getNode("N63")); el23.addNode(model.getNode("N51")); el23.addNode(model.getNode("N50")); el23.addNode(model.getNode("N62")); model.add(el23);	Element el24 = new BemBoundaryElement(); el24.setLabel("E24"); el24.addNode(model.getNode("N52")); el24.addNode(model.getNode("N40")); el24.addNode(model.getNode("N51")); el24.addNode(model.getNode("N63")); model.add(el24);
		Element el25 = new BemBoundaryElement(); el25.setLabel("E25"); el25.addNode(model.getNode("N73")); el25.addNode(model.getNode("N61")); el25.addNode(model.getNode("N60")); el25.addNode(model.getNode("N72")); model.add(el25);	Element el26 = new BemBoundaryElement(); el26.setLabel("E26"); el26.addNode(model.getNode("N74")); el26.addNode(model.getNode("N62")); el26.addNode(model.getNode("N61")); el26.addNode(model.getNode("N73")); model.add(el26);	Element el27 = new BemBoundaryElement(); el27.setLabel("E27"); el27.addNode(model.getNode("N75")); el27.addNode(model.getNode("N63")); el27.addNode(model.getNode("N62")); el27.addNode(model.getNode("N74")); model.add(el27);	Element el28 = new BemBoundaryElement(); el28.setLabel("E28"); el28.addNode(model.getNode("N64")); el28.addNode(model.getNode("N52")); el28.addNode(model.getNode("N63")); el28.addNode(model.getNode("N75")); model.add(el28);
		Element el29 = new BemBoundaryElement(); el29.setLabel("E29"); el29.addNode(model.getNode("N85")); el29.addNode(model.getNode("N73")); el29.addNode(model.getNode("N72")); el29.addNode(model.getNode("N84")); model.add(el29);	Element el30 = new BemBoundaryElement(); el30.setLabel("E30"); el30.addNode(model.getNode("N86")); el30.addNode(model.getNode("N74")); el30.addNode(model.getNode("N73")); el30.addNode(model.getNode("N85")); model.add(el30);	Element el31 = new BemBoundaryElement(); el31.setLabel("E31"); el31.addNode(model.getNode("N87")); el31.addNode(model.getNode("N75")); el31.addNode(model.getNode("N74")); el31.addNode(model.getNode("N86")); model.add(el31);	Element el32 = new BemBoundaryElement(); el32.setLabel("E32"); el32.addNode(model.getNode("N76")); el32.addNode(model.getNode("N64")); el32.addNode(model.getNode("N75")); el32.addNode(model.getNode("N87")); model.add(el32);
		Element el33 = new BemBoundaryElement(); el33.setLabel("E33"); el33.addNode(model.getNode("N97")); el33.addNode(model.getNode("N85")); el33.addNode(model.getNode("N84")); el33.addNode(model.getNode("N96")); model.add(el33);	Element el34 = new BemBoundaryElement(); el34.setLabel("E34"); el34.addNode(model.getNode("N98")); el34.addNode(model.getNode("N86")); el34.addNode(model.getNode("N85")); el34.addNode(model.getNode("N97")); model.add(el34);	Element el35 = new BemBoundaryElement(); el35.setLabel("E35"); el35.addNode(model.getNode("N99")); el35.addNode(model.getNode("N87")); el35.addNode(model.getNode("N86")); el35.addNode(model.getNode("N98")); model.add(el35);	Element el36 = new BemBoundaryElement(); el36.setLabel("E36"); el36.addNode(model.getNode("N88")); el36.addNode(model.getNode("N76")); el36.addNode(model.getNode("N87")); el36.addNode(model.getNode("N99")); model.add(el36);
		Element el37 = new BemBoundaryElement(); el37.setLabel("E37"); el37.addNode(model.getNode("N109")); el37.addNode(model.getNode("N97")); el37.addNode(model.getNode("N96")); el37.addNode(model.getNode("N108")); model.add(el37);	Element el38 = new BemBoundaryElement(); el38.setLabel("E38"); el38.addNode(model.getNode("N110")); el38.addNode(model.getNode("N98")); el38.addNode(model.getNode("N97")); el38.addNode(model.getNode("N109")); model.add(el38);	Element el39 = new BemBoundaryElement(); el39.setLabel("E39"); el39.addNode(model.getNode("N111")); el39.addNode(model.getNode("N99")); el39.addNode(model.getNode("N98")); el39.addNode(model.getNode("N110")); model.add(el39);	Element el40 = new BemBoundaryElement(); el40.setLabel("E40"); el40.addNode(model.getNode("N100")); el40.addNode(model.getNode("N88")); el40.addNode(model.getNode("N99")); el40.addNode(model.getNode("N111")); model.add(el40);
		Element el41 = new BemBoundaryElement(); el41.setLabel("E41"); el41.addNode(model.getNode("N121")); el41.addNode(model.getNode("N109")); el41.addNode(model.getNode("N108")); el41.addNode(model.getNode("N120")); model.add(el41);	Element el42 = new BemBoundaryElement(); el42.setLabel("E42"); el42.addNode(model.getNode("N122")); el42.addNode(model.getNode("N110")); el42.addNode(model.getNode("N109")); el42.addNode(model.getNode("N121")); model.add(el42);	Element el43 = new BemBoundaryElement(); el43.setLabel("E43"); el43.addNode(model.getNode("N123")); el43.addNode(model.getNode("N111")); el43.addNode(model.getNode("N110")); el43.addNode(model.getNode("N122")); model.add(el43);	Element el44 = new BemBoundaryElement(); el44.setLabel("E44"); el44.addNode(model.getNode("N112")); el44.addNode(model.getNode("N100")); el44.addNode(model.getNode("N111")); el44.addNode(model.getNode("N123")); model.add(el44);
		Element el45 = new BemBoundaryElement(); el45.setLabel("E45"); el45.addNode(model.getNode("N133")); el45.addNode(model.getNode("N121")); el45.addNode(model.getNode("N120")); el45.addNode(model.getNode("N136")); model.add(el45);	Element el46 = new BemBoundaryElement(); el46.setLabel("E46"); el46.addNode(model.getNode("N130")); el46.addNode(model.getNode("N122")); el46.addNode(model.getNode("N121")); el46.addNode(model.getNode("N133")); model.add(el46);	Element el47 = new BemBoundaryElement(); el47.setLabel("E47"); el47.addNode(model.getNode("N127")); el47.addNode(model.getNode("N123")); el47.addNode(model.getNode("N122")); el47.addNode(model.getNode("N130")); model.add(el47);	Element el48 = new BemBoundaryElement(); el48.setLabel("E48"); el48.addNode(model.getNode("N124")); el48.addNode(model.getNode("N112")); el48.addNode(model.getNode("N123")); el48.addNode(model.getNode("N127")); model.add(el48);
		Element el9 = new BemBoundaryElement(); el9.setLabel("E9"); el9.addNode(model.getNode("N25")); el9.addNode(model.getNode("N10")); el9.addNode(model.getNode("N13")); el9.addNode(model.getNode("N24")); model.add(el9);	Element el10 = new BemBoundaryElement(); el10.setLabel("E10"); el10.addNode(model.getNode("N26")); el10.addNode(model.getNode("N7")); el10.addNode(model.getNode("N10")); el10.addNode(model.getNode("N25")); model.add(el10);	Element el11 = new BemBoundaryElement(); el11.setLabel("E11"); el11.addNode(model.getNode("N27")); el11.addNode(model.getNode("N4")); el11.addNode(model.getNode("N7")); el11.addNode(model.getNode("N26")); model.add(el11);	Element el12 = new BemBoundaryElement(); el12.setLabel("E12"); el12.addNode(model.getNode("N16")); el12.addNode(model.getNode("N1")); el12.addNode(model.getNode("N4")); el12.addNode(model.getNode("N27")); model.add(el12);
					
		Element el101 = new BemBoundaryElement(); el101.setLabel("E101"); el101.addNode(model.getNode("N105")); el101.addNode(model.getNode("N117")); el101.addNode(model.getNode("N118")); el101.addNode(model.getNode("N106")); model.add(el101);	Element el102 = new BemBoundaryElement(); el102.setLabel("E102"); el102.addNode(model.getNode("N104")); el102.addNode(model.getNode("N116")); el102.addNode(model.getNode("N117")); el102.addNode(model.getNode("N105")); model.add(el102);	Element el103 = new BemBoundaryElement(); el103.setLabel("E103"); el103.addNode(model.getNode("N103")); el103.addNode(model.getNode("N115")); el103.addNode(model.getNode("N116")); el103.addNode(model.getNode("N104")); model.add(el103);	Element el104 = new BemBoundaryElement(); el104.setLabel("E104"); el104.addNode(model.getNode("N102")); el104.addNode(model.getNode("N114")); el104.addNode(model.getNode("N115")); el104.addNode(model.getNode("N103")); model.add(el104);
		Element el105 = new BemBoundaryElement(); el105.setLabel("E105"); el105.addNode(model.getNode("N117")); el105.addNode(model.getNode("N135")); el105.addNode(model.getNode("N138")); el105.addNode(model.getNode("N118")); model.add(el105);	Element el106 = new BemBoundaryElement(); el106.setLabel("E106"); el106.addNode(model.getNode("N116")); el106.addNode(model.getNode("N132")); el106.addNode(model.getNode("N135")); el106.addNode(model.getNode("N117")); model.add(el106);	Element el107 = new BemBoundaryElement(); el107.setLabel("E107"); el107.addNode(model.getNode("N115")); el107.addNode(model.getNode("N129")); el107.addNode(model.getNode("N132")); el107.addNode(model.getNode("N116")); model.add(el107);	Element el108 = new BemBoundaryElement(); el108.setLabel("E108"); el108.addNode(model.getNode("N114")); el108.addNode(model.getNode("N126")); el108.addNode(model.getNode("N129")); el108.addNode(model.getNode("N115")); model.add(el108);
		Element el69 = new BemBoundaryElement(); el69.setLabel("E69"); el69.addNode(model.getNode("N12")); el69.addNode(model.getNode("N21")); el69.addNode(model.getNode("N22")); el69.addNode(model.getNode("N15")); model.add(el69);	Element el70 = new BemBoundaryElement(); el70.setLabel("E70"); el70.addNode(model.getNode("N9")); el70.addNode(model.getNode("N20")); el70.addNode(model.getNode("N21")); el70.addNode(model.getNode("N12")); model.add(el70);	Element el71 = new BemBoundaryElement(); el71.setLabel("E71"); el71.addNode(model.getNode("N6")); el71.addNode(model.getNode("N19")); el71.addNode(model.getNode("N20")); el71.addNode(model.getNode("N9")); model.add(el71);	Element el72 = new BemBoundaryElement(); el72.setLabel("E72"); el72.addNode(model.getNode("N3")); el72.addNode(model.getNode("N18")); el72.addNode(model.getNode("N19")); el72.addNode(model.getNode("N6")); model.add(el72);
		Element el73 = new BemBoundaryElement(); el73.setLabel("E73"); el73.addNode(model.getNode("N21")); el73.addNode(model.getNode("N33")); el73.addNode(model.getNode("N34")); el73.addNode(model.getNode("N22")); model.add(el73);	Element el74 = new BemBoundaryElement(); el74.setLabel("E74"); el74.addNode(model.getNode("N20")); el74.addNode(model.getNode("N32")); el74.addNode(model.getNode("N33")); el74.addNode(model.getNode("N21")); model.add(el74);	Element el75 = new BemBoundaryElement(); el75.setLabel("E75"); el75.addNode(model.getNode("N19")); el75.addNode(model.getNode("N31")); el75.addNode(model.getNode("N32")); el75.addNode(model.getNode("N20")); model.add(el75);	Element el76 = new BemBoundaryElement(); el76.setLabel("E76"); el76.addNode(model.getNode("N18")); el76.addNode(model.getNode("N30")); el76.addNode(model.getNode("N31")); el76.addNode(model.getNode("N19")); model.add(el76);
		Element el77 = new BemBoundaryElement(); el77.setLabel("E77"); el77.addNode(model.getNode("N33")); el77.addNode(model.getNode("N45")); el77.addNode(model.getNode("N46")); el77.addNode(model.getNode("N34")); model.add(el77);	Element el78 = new BemBoundaryElement(); el78.setLabel("E78"); el78.addNode(model.getNode("N32")); el78.addNode(model.getNode("N44")); el78.addNode(model.getNode("N45")); el78.addNode(model.getNode("N33")); model.add(el78);	Element el79 = new BemBoundaryElement(); el79.setLabel("E79"); el79.addNode(model.getNode("N31")); el79.addNode(model.getNode("N43")); el79.addNode(model.getNode("N44")); el79.addNode(model.getNode("N32")); model.add(el79);	Element el80 = new BemBoundaryElement(); el80.setLabel("E80"); el80.addNode(model.getNode("N30")); el80.addNode(model.getNode("N42")); el80.addNode(model.getNode("N43")); el80.addNode(model.getNode("N31")); model.add(el80);
		Element el81 = new BemBoundaryElement(); el81.setLabel("E81"); el81.addNode(model.getNode("N45")); el81.addNode(model.getNode("N57")); el81.addNode(model.getNode("N58")); el81.addNode(model.getNode("N46")); model.add(el81);	Element el82 = new BemBoundaryElement(); el82.setLabel("E82"); el82.addNode(model.getNode("N44")); el82.addNode(model.getNode("N56")); el82.addNode(model.getNode("N57")); el82.addNode(model.getNode("N45")); model.add(el82);	Element el83 = new BemBoundaryElement(); el83.setLabel("E83"); el83.addNode(model.getNode("N43")); el83.addNode(model.getNode("N55")); el83.addNode(model.getNode("N56")); el83.addNode(model.getNode("N44")); model.add(el83);	Element el84 = new BemBoundaryElement(); el84.setLabel("E84"); el84.addNode(model.getNode("N42")); el84.addNode(model.getNode("N54")); el84.addNode(model.getNode("N55")); el84.addNode(model.getNode("N43")); model.add(el84);
		Element el85 = new BemBoundaryElement(); el85.setLabel("E85"); el85.addNode(model.getNode("N57")); el85.addNode(model.getNode("N69")); el85.addNode(model.getNode("N70")); el85.addNode(model.getNode("N58")); model.add(el85);	Element el86 = new BemBoundaryElement(); el86.setLabel("E86"); el86.addNode(model.getNode("N56")); el86.addNode(model.getNode("N68")); el86.addNode(model.getNode("N69")); el86.addNode(model.getNode("N57")); model.add(el86);	Element el87 = new BemBoundaryElement(); el87.setLabel("E87"); el87.addNode(model.getNode("N55")); el87.addNode(model.getNode("N67")); el87.addNode(model.getNode("N68")); el87.addNode(model.getNode("N56")); model.add(el87);	Element el88 = new BemBoundaryElement(); el88.setLabel("E88"); el88.addNode(model.getNode("N54")); el88.addNode(model.getNode("N66")); el88.addNode(model.getNode("N67")); el88.addNode(model.getNode("N55")); model.add(el88);
		Element el89 = new BemBoundaryElement(); el89.setLabel("E89"); el89.addNode(model.getNode("N69")); el89.addNode(model.getNode("N81")); el89.addNode(model.getNode("N82")); el89.addNode(model.getNode("N70")); model.add(el89);	Element el90 = new BemBoundaryElement(); el90.setLabel("E90"); el90.addNode(model.getNode("N68")); el90.addNode(model.getNode("N80")); el90.addNode(model.getNode("N81")); el90.addNode(model.getNode("N69")); model.add(el90);	Element el91 = new BemBoundaryElement(); el91.setLabel("E91"); el91.addNode(model.getNode("N67")); el91.addNode(model.getNode("N79")); el91.addNode(model.getNode("N80")); el91.addNode(model.getNode("N68")); model.add(el91);	Element el92 = new BemBoundaryElement(); el92.setLabel("E92"); el92.addNode(model.getNode("N66")); el92.addNode(model.getNode("N78")); el92.addNode(model.getNode("N79")); el92.addNode(model.getNode("N67")); model.add(el92);
		Element el93 = new BemBoundaryElement(); el93.setLabel("E93"); el93.addNode(model.getNode("N81")); el93.addNode(model.getNode("N93")); el93.addNode(model.getNode("N94")); el93.addNode(model.getNode("N82")); model.add(el93);	Element el94 = new BemBoundaryElement(); el94.setLabel("E94"); el94.addNode(model.getNode("N80")); el94.addNode(model.getNode("N92")); el94.addNode(model.getNode("N93")); el94.addNode(model.getNode("N81")); model.add(el94);	Element el95 = new BemBoundaryElement(); el95.setLabel("E95"); el95.addNode(model.getNode("N79")); el95.addNode(model.getNode("N91")); el95.addNode(model.getNode("N92")); el95.addNode(model.getNode("N80")); model.add(el95);	Element el96 = new BemBoundaryElement(); el96.setLabel("E96"); el96.addNode(model.getNode("N78")); el96.addNode(model.getNode("N90")); el96.addNode(model.getNode("N91")); el96.addNode(model.getNode("N79")); model.add(el96);
		Element el97 = new BemBoundaryElement(); el97.setLabel("E97"); el97.addNode(model.getNode("N93")); el97.addNode(model.getNode("N105")); el97.addNode(model.getNode("N106")); el97.addNode(model.getNode("N94")); model.add(el97);	Element el98 = new BemBoundaryElement(); el98.setLabel("E98"); el98.addNode(model.getNode("N92")); el98.addNode(model.getNode("N104")); el98.addNode(model.getNode("N105")); el98.addNode(model.getNode("N93")); model.add(el98);	Element el99 = new BemBoundaryElement(); el99.setLabel("E99"); el99.addNode(model.getNode("N91")); el99.addNode(model.getNode("N103")); el99.addNode(model.getNode("N104")); el99.addNode(model.getNode("N92")); model.add(el99);	Element el100 = new BemBoundaryElement(); el100.setLabel("E100"); el100.addNode(model.getNode("N90")); el100.addNode(model.getNode("N102")); el100.addNode(model.getNode("N103")); el100.addNode(model.getNode("N91")); model.add(el100);
		
		// ------------------------------------
		
		BooleanPointValues bpvtruetruetrue = new BooleanPointValues();
		bpvtruetruetrue.addPointValue(true); // x direction
		bpvtruetruetrue.addPointValue(true); // y direction
		bpvtruetruetrue.addPointValue(true); // z direction

		BooleanPointValues bpvfalsefalsefalse = new BooleanPointValues();
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);
		bpvfalsefalsefalse.addPointValue(false);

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

		for (int i = 0; i < model.getElementsList().size(); i++) {
			String e = model.getElementsList().get(i).getLabel();
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setMaterial(m);
			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setConstitutiveModel(cm);
			model.getElementsList().get(i).setShape(shapeQ4);		

			for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
				if (e == "E1" || e == "E2" || e == "E3" || e == "E4" || e == "E5" || e == "E6" || e == "E7" || e == "E8") {
					HashMap<String, Object> hashfalsefalsefalse = new HashMap<String, Object>(); hashfalsefalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsefalsefalse);
				} else {
					HashMap<String, Object> hashtruetruetrue = new HashMap<String, Object>(); hashtruetruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);	
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetruetrue);				
				}
			}			
		}
		
	}

	/**  */
	public void setUpLoading() {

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

		load.addAreaLoad(model.getElement("E129"), elmLoadL1);
		load.addAreaLoad(model.getElement("E130"), elmLoadL1);
		load.addAreaLoad(model.getElement("E131"), elmLoadL1);
		load.addAreaLoad(model.getElement("E132"), elmLoadL1);
		load.addAreaLoad(model.getElement("E133"), elmLoadL1);
		load.addAreaLoad(model.getElement("E134"), elmLoadL1);
		load.addAreaLoad(model.getElement("E135"), elmLoadL1);
		load.addAreaLoad(model.getElement("E136"), elmLoadL1);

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

		assertEquals("error",  -8.126770393560674 / v.getElement(0), 1, 1e-3);
		assertEquals("error", -28.987155964627583 / v.getElement(1), 1, 1e-3);
		assertEquals("error",  -8.74411702797675  / v.getElement(2), 1, 1e-3);

		assertEquals("error", -0.001497111310226825 / v.getElement(411), 1, 1e-3);
		assertEquals("error",  0.04925407819088464  / v.getElement(412), 1, 1e-3);
		assertEquals("error", -0.002994038041920155 / v.getElement(413), 1, 1e-3);
		
	}

}
