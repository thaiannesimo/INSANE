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
import java.util.ListIterator;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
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

public class BemAssembler2DElasticQuadraticTest3 extends TestCase {

	private BemModel quadraticModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(10.00, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(11.25, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(12.50, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(13.75, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(15.00, 0.0)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(16.25, 0.0)); n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(17.50, 0.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(18.75, 0.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(20.00, 0.0)); n9.setLabel("N9");

		BemNode n10 = new BemNode(new IPoint3d(19.903694533, 1.960342807)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(19.615705608, 3.901806440)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(19.138806715, 5.805693545)); n12.setLabel("N12");
		BemNode n13 = new BemNode(new IPoint3d(18.477590650, 7.653668647)); n13.setLabel("N13");
		BemNode n14 = new BemNode(new IPoint3d(17.638425287, 9.427934737)); n14.setLabel("N14");		
		BemNode n15 = new BemNode(new IPoint3d(16.629392246, 11.111404660)); n15.setLabel("N15");
		BemNode n16 = new BemNode(new IPoint3d(15.460209067, 12.687865683)); n16.setLabel("N16");
		BemNode n17 = new BemNode(new IPoint3d(14.142135624, 14.142135624)); n17.setLabel("N17");
		BemNode n18 = new BemNode(new IPoint3d(12.687865683, 15.460209067)); n18.setLabel("N18");
		BemNode n19 = new BemNode(new IPoint3d(11.111404660, 16.629392246)); n19.setLabel("N19");
		BemNode n20 = new BemNode(new IPoint3d(9.427934737, 17.638425287)); n20.setLabel("N20");		
		BemNode n21 = new BemNode(new IPoint3d(7.653668647, 18.477590650)); n21.setLabel("N21");
		BemNode n22 = new BemNode(new IPoint3d(5.805693545, 19.138806715)); n22.setLabel("N22");
		BemNode n23 = new BemNode(new IPoint3d(3.901806440, 19.615705608)); n23.setLabel("N23");
		BemNode n24 = new BemNode(new IPoint3d(1.960342807, 19.903694533)); n24.setLabel("N24");

		BemNode n25 = new BemNode(new IPoint3d(0.0, 20.00)); n25.setLabel("N25");
		BemNode n26 = new BemNode(new IPoint3d(0.0, 18.75)); n26.setLabel("N26");
		BemNode n27 = new BemNode(new IPoint3d(0.0, 17.50)); n27.setLabel("N27");
		BemNode n28 = new BemNode(new IPoint3d(0.0, 16.25)); n28.setLabel("N28");
		BemNode n29 = new BemNode(new IPoint3d(0.0, 15.00)); n29.setLabel("N29");
		BemNode n30 = new BemNode(new IPoint3d(0.0, 13.75)); n30.setLabel("N30");
		BemNode n31 = new BemNode(new IPoint3d(0.0, 12.50)); n31.setLabel("N31");
		BemNode n32 = new BemNode(new IPoint3d(0.0, 11.25)); n32.setLabel("N32");
		BemNode n33 = new BemNode(new IPoint3d(0.0, 10.00)); n33.setLabel("N33");

		BemNode n34 = new BemNode(new IPoint3d(0.980171403, 9.951847267)); n34.setLabel("N34");
		BemNode n35 = new BemNode(new IPoint3d(1.950903220, 9.807852804)); n35.setLabel("N35");
		BemNode n36 = new BemNode(new IPoint3d(2.902846773, 9.569403357)); n36.setLabel("N36");
		BemNode n37 = new BemNode(new IPoint3d(3.826834324, 9.238795325)); n37.setLabel("N37");
		BemNode n38 = new BemNode(new IPoint3d(4.713967368, 8.819212643)); n38.setLabel("N38");
		BemNode n39 = new BemNode(new IPoint3d(5.555702330, 8.314696123)); n39.setLabel("N39");
		BemNode n40 = new BemNode(new IPoint3d(6.343932842, 7.730104534)); n40.setLabel("N40");
		BemNode n41 = new BemNode(new IPoint3d(7.071067812, 7.071067812)); n41.setLabel("N41");
		BemNode n42 = new BemNode(new IPoint3d(7.730104534, 6.343932842)); n42.setLabel("N42");
		BemNode n43 = new BemNode(new IPoint3d(8.314696123, 5.555702330)); n43.setLabel("N43");
		BemNode n44 = new BemNode(new IPoint3d(8.819212643, 4.713967368)); n44.setLabel("N44");
		BemNode n45 = new BemNode(new IPoint3d(9.238795325, 3.826834324)); n45.setLabel("N45");
		BemNode n46 = new BemNode(new IPoint3d(9.569403357, 2.902846773)); n46.setLabel("N46");
		BemNode n47 = new BemNode(new IPoint3d(9.807852804, 1.950903220)); n47.setLabel("N47");
		BemNode n48 = new BemNode(new IPoint3d(9.951847267, 0.980171403)); n48.setLabel("N48");


		// ------------------------------------

		BooleanPointValues bpvfalsetrue = new BooleanPointValues();
		bpvfalsetrue.addPointValue(false); // x direction
		bpvfalsetrue.addPointValue(true); // y direction

		n1.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n2.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n7.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n8.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);
		n9.setNodeValues(Node.RESTRAINTS, bpvfalsetrue);

		BooleanPointValues bpvfalsefalse = new BooleanPointValues();
		bpvfalsefalse.addPointValue(false);
		bpvfalsefalse.addPointValue(false);

		n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n13.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n14.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n15.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n21.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n22.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n23.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n24.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		n34.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n35.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n36.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n37.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n38.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n39.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n40.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n41.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n42.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n43.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n44.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n45.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n46.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n47.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);
		n48.setNodeValues(Node.RESTRAINTS, bpvfalsefalse);

		BooleanPointValues bpvtruefalse = new BooleanPointValues();
		bpvtruefalse.addPointValue(true); // x direction
		bpvtruefalse.addPointValue(false); // y direction

		n25.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n26.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n27.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n28.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n29.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n30.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n31.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n32.setNodeValues(Node.RESTRAINTS, bpvtruefalse);
		n33.setNodeValues(Node.RESTRAINTS, bpvtruefalse);

		BooleanPointValues bpvtruetrue = new BooleanPointValues();
		bpvtruetrue.addPointValue(true); // x direction
		bpvtruetrue.addPointValue(true); // y direction

		// ------------------------------------	

		AnalysisModel analysisModel = new BemPlaneStrain();	
		Shape shape = new L3type2();

		Material m = new LinearElasticIsotropic();		
		double dE = 200000;
		double dNu = 0.3;
		m.setMaterialValues(Material.ELASTICITY, dE);
		m.setMaterialValues(Material.POISSON, dNu);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);
		quadraticModel.add(m);
		quadraticModel.add(new LinearElasticConstModel());

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n11);
		el6.addNode(n13);
		el6.addNode(n12);

		Element el7 = new BemElement();
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.setAnalysisModel(analysisModel);
		el7.addDegeneration(dgn);
		el7.addNode(n13);
		el7.addNode(n15);
		el7.addNode(n14);

		Element el8 = new BemElement();
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.setAnalysisModel(analysisModel);
		el8.addDegeneration(dgn);
		el8.addNode(n15);
		el8.addNode(n17);
		el8.addNode(n16);

		Element el9 = new BemElement();
		el9.setLabel("E9");
		el9.setShape(shape);
		el9.setAnalysisModel(analysisModel);
		el9.addDegeneration(dgn);
		el9.addNode(n17);
		el9.addNode(n19);
		el9.addNode(n18);

		Element el10 = new BemElement();
		el10.setLabel("E10");
		el10.setShape(shape);
		el10.setAnalysisModel(analysisModel);
		el10.addDegeneration(dgn);
		el10.addNode(n19);
		el10.addNode(n21);
		el10.addNode(n20);

		Element el11 = new BemElement();
		el11.setLabel("E11");
		el11.setShape(shape);
		el11.setAnalysisModel(analysisModel);
		el11.addDegeneration(dgn);
		el11.addNode(n21);
		el11.addNode(n23);
		el11.addNode(n22);

		Element el12 = new BemElement();
		el12.setLabel("E12");
		el12.setShape(shape);
		el12.setAnalysisModel(analysisModel);
		el12.addDegeneration(dgn);
		el12.addNode(n23);
		el12.addNode(n25);
		el12.addNode(n24);

		Element el13 = new BemElement();
		el13.setLabel("E13");
		el13.setShape(shape);
		el13.setAnalysisModel(analysisModel);
		el13.addDegeneration(dgn);
		el13.addNode(n25);
		el13.addNode(n27);
		el13.addNode(n26);

		Element el14 = new BemElement();
		el14.setLabel("E14");
		el14.setShape(shape);
		el14.setAnalysisModel(analysisModel);
		el14.addDegeneration(dgn);
		el14.addNode(n27);
		el14.addNode(n29);
		el14.addNode(n28);

		Element el15 = new BemElement();
		el15.setLabel("E15");
		el15.setShape(shape);
		el15.setAnalysisModel(analysisModel);
		el15.addDegeneration(dgn);
		el15.addNode(n29);
		el15.addNode(n31);
		el15.addNode(n30);

		Element el16 = new BemElement();	
		el16.setLabel("E16");
		el16.setShape(shape);
		el16.setAnalysisModel(analysisModel);
		el16.addDegeneration(dgn);
		el16.addNode(n31);
		el16.addNode(n33);
		el16.addNode(n32);

		Element el17 = new BemElement();	
		el17.setLabel("E17");
		el17.setShape(shape);
		el17.setAnalysisModel(analysisModel);
		el17.addDegeneration(dgn);
		el17.addNode(n33);
		el17.addNode(n35);
		el17.addNode(n34);

		Element el18 = new BemElement();
		el18.setLabel("E18");
		el18.setShape(shape);
		el18.setAnalysisModel(analysisModel);
		el18.addDegeneration(dgn);
		el18.addNode(n35);
		el18.addNode(n37);
		el18.addNode(n36);

		Element el19 = new BemElement();
		el19.setLabel("E19");
		el19.setShape(shape);
		el19.setAnalysisModel(analysisModel);
		el19.addDegeneration(dgn);
		el19.addNode(n37);
		el19.addNode(n39);
		el19.addNode(n38);

		Element el20 = new BemElement();
		el20.setLabel("E20");
		el20.setShape(shape);
		el20.setAnalysisModel(analysisModel);
		el20.addDegeneration(dgn);
		el20.addNode(n39);
		el20.addNode(n41);
		el20.addNode(n40);

		Element el21 = new BemElement();
		el21.setLabel("E21");
		el21.setShape(shape);
		el21.setAnalysisModel(analysisModel);
		el21.addDegeneration(dgn);
		el21.addNode(n41);
		el21.addNode(n43);
		el21.addNode(n42);

		Element el22 = new BemElement();
		el22.setLabel("E22");
		el22.setShape(shape);
		el22.setAnalysisModel(analysisModel);
		el22.addDegeneration(dgn);
		el22.addNode(n43);
		el22.addNode(n45);
		el22.addNode(n44);

		Element el23 = new BemElement();
		el23.setLabel("E23");
		el23.setShape(shape);
		el23.setAnalysisModel(analysisModel);
		el23.addDegeneration(dgn);
		el23.addNode(n45);
		el23.addNode(n47);
		el23.addNode(n46);

		Element el24 = new BemElement();
		el24.setLabel("E24");
		el24.setShape(shape);
		el24.setAnalysisModel(analysisModel);
		el24.addDegeneration(dgn);
		el24.addNode(n47);
		el24.addNode(n1);
		el24.addNode(n48);

		// ------------------------------------

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Kelvin2D());

		// ------------------------------------

		quadraticModel.add(n1);
		quadraticModel.add(n2);
		quadraticModel.add(n3);
		quadraticModel.add(n4);
		quadraticModel.add(n5);
		quadraticModel.add(n6);
		quadraticModel.add(n7);
		quadraticModel.add(n8);
		quadraticModel.add(n9);
		quadraticModel.add(n10);
		quadraticModel.add(n11);
		quadraticModel.add(n12);
		quadraticModel.add(n13);
		quadraticModel.add(n14);
		quadraticModel.add(n15);
		quadraticModel.add(n16);
		quadraticModel.add(n17);
		quadraticModel.add(n18);
		quadraticModel.add(n19);
		quadraticModel.add(n20);
		quadraticModel.add(n21);
		quadraticModel.add(n22);
		quadraticModel.add(n23);
		quadraticModel.add(n24);
		quadraticModel.add(n25);
		quadraticModel.add(n26);
		quadraticModel.add(n27);
		quadraticModel.add(n28);
		quadraticModel.add(n29);
		quadraticModel.add(n30);
		quadraticModel.add(n31);
		quadraticModel.add(n32);
		quadraticModel.add(n33);
		quadraticModel.add(n34);
		quadraticModel.add(n35);
		quadraticModel.add(n36);
		quadraticModel.add(n37);
		quadraticModel.add(n38);
		quadraticModel.add(n39);
		quadraticModel.add(n40);
		quadraticModel.add(n41);
		quadraticModel.add(n42);
		quadraticModel.add(n43);
		quadraticModel.add(n44);
		quadraticModel.add(n45);
		quadraticModel.add(n46);
		quadraticModel.add(n47);
		quadraticModel.add(n48);


		quadraticModel.add(el1);
		quadraticModel.add(el2);
		quadraticModel.add(el3);
		quadraticModel.add(el4);
		quadraticModel.add(el5);
		quadraticModel.add(el6);
		quadraticModel.add(el7);
		quadraticModel.add(el8);
		quadraticModel.add(el9);
		quadraticModel.add(el10);
		quadraticModel.add(el11);
		quadraticModel.add(el12);
		quadraticModel.add(el13);
		quadraticModel.add(el14);
		quadraticModel.add(el15);
		quadraticModel.add(el16);
		quadraticModel.add(el17);
		quadraticModel.add(el18);
		quadraticModel.add(el19);
		quadraticModel.add(el20);
		quadraticModel.add(el21);
		quadraticModel.add(el22);
		quadraticModel.add(el23);
		quadraticModel.add(el24);

		quadraticModel.setGlobalAnalysisModel(analysisModel);
		quadraticModel.setProblemDriver(problemDriver);

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");

		// ------------------------------------	

		DoublePointValues dpvn33 = new DoublePointValues();
		dpvn33.addPointValue(0.0);
		dpvn33.addPointValue(1000.0);

		DoublePointValues dpvn34 = new DoublePointValues();
		dpvn34.addPointValue(98.017140);
		dpvn34.addPointValue(995.184727);

		DoublePointValues dpvn35 = new DoublePointValues();
		dpvn35.addPointValue(195.090322);
		dpvn35.addPointValue(980.785280);

		DoublePointValues dpvn36 = new DoublePointValues();
		dpvn36.addPointValue(290.284677);
		dpvn36.addPointValue(956.940336);

		DoublePointValues dpvn37 = new DoublePointValues();
		dpvn37.addPointValue(382.683432);
		dpvn37.addPointValue(923.879533);

		DoublePointValues dpvn38 = new DoublePointValues();
		dpvn38.addPointValue(471.396737);
		dpvn38.addPointValue(881.921264);

		DoublePointValues dpvn39 = new DoublePointValues();
		dpvn39.addPointValue(555.570233);
		dpvn39.addPointValue(831.469612);

		DoublePointValues dpvn40 = new DoublePointValues();
		dpvn40.addPointValue(634.393284);
		dpvn40.addPointValue(773.010453);

		DoublePointValues dpvn41 = new DoublePointValues();
		dpvn41.addPointValue(707.106781);
		dpvn41.addPointValue(707.106781);

		DoublePointValues dpvn42 = new DoublePointValues();
		dpvn42.addPointValue(773.010453);
		dpvn42.addPointValue(634.393284);

		DoublePointValues dpvn43 = new DoublePointValues();
		dpvn43.addPointValue(831.469612);
		dpvn43.addPointValue(555.570233);

		DoublePointValues dpvn44 = new DoublePointValues();
		dpvn44.addPointValue(881.921264);
		dpvn44.addPointValue(471.396737);

		DoublePointValues dpvn45 = new DoublePointValues();
		dpvn45.addPointValue(923.879533);
		dpvn45.addPointValue(382.683432);

		DoublePointValues dpvn46 = new DoublePointValues();
		dpvn46.addPointValue(956.940336);
		dpvn46.addPointValue(290.284677);

		DoublePointValues dpvn47 = new DoublePointValues();
		dpvn47.addPointValue(980.785280);
		dpvn47.addPointValue(195.090322);

		DoublePointValues dpvn48 = new DoublePointValues();
		dpvn48.addPointValue(995.184727);
		dpvn48.addPointValue(98.017140);

		DoublePointValues dpvn1 = new DoublePointValues();
		dpvn1.addPointValue(1000.0);
		dpvn1.addPointValue(0.0);

		// ------------------------------------	

		ElementLoad elmLoad17 = new ElementLineLoad();

		PointLoad ptLoade17n33 = new PointLoad();
		ptLoade17n33.setLoad(dpvn33); elmLoad17.add(ptLoade17n33);

		PointLoad ptLoade17n35 = new PointLoad();
		ptLoade17n35.setLoad(dpvn35); elmLoad17.add(ptLoade17n35);

		PointLoad ptLoade17n34 = new PointLoad();		
		ptLoade17n34.setLoad(dpvn34); elmLoad17.add(ptLoade17n34);	

		elmLoad17.initShape();
		load.addLineLoad(el17, elmLoad17);

		// ------------------------------------	

		ElementLoad elmLoad18 = new ElementLineLoad();

		PointLoad ptLoade18n35 = new PointLoad();
		ptLoade18n35.setLoad(dpvn35); elmLoad18.add(ptLoade18n35);

		PointLoad ptLoade18n37 = new PointLoad();
		ptLoade18n37.setLoad(dpvn37); elmLoad18.add(ptLoade18n37);

		PointLoad ptLoade18n36 = new PointLoad();		
		ptLoade18n36.setLoad(dpvn36); elmLoad18.add(ptLoade18n36);	

		elmLoad18.initShape();
		load.addLineLoad(el18, elmLoad18);

		// ------------------------------------

		ElementLoad elmLoad19 = new ElementLineLoad();

		PointLoad ptLoade19n37 = new PointLoad();
		ptLoade19n37.setLoad(dpvn37); elmLoad19.add(ptLoade19n37);

		PointLoad ptLoade19n39 = new PointLoad();
		ptLoade19n39.setLoad(dpvn39); elmLoad19.add(ptLoade19n39);

		PointLoad ptLoade19n38 = new PointLoad();		
		ptLoade19n38.setLoad(dpvn38); elmLoad19.add(ptLoade19n38);	

		elmLoad19.initShape();
		load.addLineLoad(el19, elmLoad19);

		// ------------------------------------

		ElementLoad elmLoad20 = new ElementLineLoad();

		PointLoad ptLoade20n39 = new PointLoad();
		ptLoade20n39.setLoad(dpvn39); elmLoad20.add(ptLoade20n39);

		PointLoad ptLoade20n41 = new PointLoad();
		ptLoade20n41.setLoad(dpvn41); elmLoad20.add(ptLoade20n41);

		PointLoad ptLoade20n40 = new PointLoad();		
		ptLoade20n40.setLoad(dpvn40); elmLoad20.add(ptLoade20n40);	

		elmLoad20.initShape();
		load.addLineLoad(el20, elmLoad20);

		// ------------------------------------

		ElementLoad elmLoad21 = new ElementLineLoad();

		PointLoad ptLoade21n41 = new PointLoad();
		ptLoade21n41.setLoad(dpvn41); elmLoad21.add(ptLoade21n41);

		PointLoad ptLoade21n43 = new PointLoad();
		ptLoade21n43.setLoad(dpvn43); elmLoad21.add(ptLoade21n43);

		PointLoad ptLoade21n42 = new PointLoad();		
		ptLoade21n42.setLoad(dpvn42); elmLoad21.add(ptLoade21n42);	

		elmLoad21.initShape();
		load.addLineLoad(el21, elmLoad21);

		// ------------------------------------	

		ElementLoad elmLoad22 = new ElementLineLoad();

		PointLoad ptLoade22n43 = new PointLoad();
		ptLoade22n43.setLoad(dpvn43); elmLoad22.add(ptLoade22n43);

		PointLoad ptLoade22n45 = new PointLoad();
		ptLoade22n45.setLoad(dpvn45); elmLoad22.add(ptLoade22n45);

		PointLoad ptLoade22n44 = new PointLoad();		
		ptLoade22n44.setLoad(dpvn44); elmLoad22.add(ptLoade22n44);	

		elmLoad22.initShape();
		load.addLineLoad(el22, elmLoad22);

		// ------------------------------------

		ElementLoad elmLoad23 = new ElementLineLoad();

		PointLoad ptLoade23n45 = new PointLoad();
		ptLoade23n45.setLoad(dpvn45); elmLoad23.add(ptLoade23n45);

		PointLoad ptLoade23n47 = new PointLoad();
		ptLoade23n47.setLoad(dpvn47); elmLoad23.add(ptLoade23n47);

		PointLoad ptLoade23n46 = new PointLoad();		
		ptLoade23n46.setLoad(dpvn46); elmLoad23.add(ptLoade23n46);	

		elmLoad23.initShape();
		load.addLineLoad(el23, elmLoad23);

		// ------------------------------------

		ElementLoad elmLoad24 = new ElementLineLoad();

		PointLoad ptLoade24n47 = new PointLoad();
		ptLoade24n47.setLoad(dpvn47); elmLoad24.add(ptLoade24n47);

		PointLoad ptLoade24n1 = new PointLoad();
		ptLoade24n1.setLoad(dpvn1); elmLoad24.add(ptLoade24n1);

		PointLoad ptLoade24n48 = new PointLoad();		
		ptLoade24n48.setLoad(dpvn48); elmLoad24.add(ptLoade24n48);	

		elmLoad24.initShape();
		load.addLineLoad(el24, elmLoad24);

		// ------------------------------------

		quadraticModel.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		quadraticModel.add(loadComb);

		// ------------------------------------

		// hashtruefalse: traction prescribed only in the x direction.
		// hashtruetrue: traction prescribed in both directions.
		// hashfalsetrue: traction prescribed only in the y direction.

		for (int i = 0; i < 24; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0 || i == 1
						|| i == 2 || i == 3) {
					HashMap<String, Object> hashtruefalse = new HashMap<String, Object>();
					hashtruefalse.put(ElementNode.LIBERATIONS, bpvtruefalse);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruefalse);					
				}

				if (i == 4 || i == 5 || i == 6 || i == 7 || i == 8 || i == 9 || i == 10 || i == 11
						|| i == 16 || i == 17 || i == 18 || i == 19 || i == 20 || i == 21 || i == 22 || i == 23) {
					HashMap<String, Object> hashtruetrue = new HashMap<String, Object>();
					hashtruetrue.put(ElementNode.LIBERATIONS, bpvtruetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtruetrue);					
				}

				if (i == 12 || i == 13
						|| i == 14 || i == 15) {
					HashMap<String, Object> hashfalsetrue = new HashMap<String, Object>();
					hashfalsetrue.put(ElementNode.LIBERATIONS, bpvfalsetrue);	
					quadraticModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalsetrue);					
				}						
			}
		}

		// ------------------------------------

		assembler.setModel(quadraticModel);

		assembler.init();

		assembler.setLoading(loadCas, 0.0);

		assembler.assembleMatrices();

	}	

	/** Assembler Test - Quadratic Elements - Solution.
	 * @throws Exception   */
	public void testAssembleQuadraticSol() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);
		IVector v = sel.getXVector();	 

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

		assembler.setXu(v);		

		ListIterator<Node> nodeslist = quadraticModel.getNodesList().listIterator();
		while (nodeslist.hasNext()) {

			BemNode node = (BemNode) nodeslist.next();			
			@SuppressWarnings("unchecked")
			ArrayList<IVector> nodalMapofDualInternalVariables = (ArrayList<IVector>) node.getDgn().getRepresentation().getPreviousVariables("STRESSES");

			System.out.print(node.getLabel() + ": ");
			System.out.println(nodalMapofDualInternalVariables.get(0));			

		}

	}


}
