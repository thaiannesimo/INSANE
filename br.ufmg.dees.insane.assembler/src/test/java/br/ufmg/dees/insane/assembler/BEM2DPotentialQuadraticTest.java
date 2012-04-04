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
import br.ufmg.dees.insane.analysisModel.BemPlaneHeatTransfer;
import br.ufmg.dees.insane.fundamentalSolution.Potential2D;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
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
 * @since August 2011
 */

public class BEM2DPotentialQuadraticTest extends TestCase {

	private BemModel model = new BemModel();

	private BemAssembler assembler = new BemAssembler();

	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0)); n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(5.0, 0.0)); n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(10.0, 0.0)); n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(15.0, 0.0)); n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(20.0, 0.0)); n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(20.0, 5.0)); n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0)); n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(15.0, 10.0)); n8.setLabel("N8");
		BemNode n9 = new BemNode(new IPoint3d(10.0, 10.0)); n9.setLabel("N9");
		BemNode n10 = new BemNode(new IPoint3d(5.0, 10.0)); n10.setLabel("N10");
		BemNode n11 = new BemNode(new IPoint3d(0.0, 10.0)); n11.setLabel("N11");
		BemNode n12 = new BemNode(new IPoint3d(0.0, 5.0)); n12.setLabel("N12");

		// ------------------------------------

		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true);

		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n11.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n12.setNodeValues(Node.RESTRAINTS, bpvtrue);

		BooleanPointValues bpvfalse = new BooleanPointValues();
		bpvfalse.addPointValue(false);

		n2.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n7.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n8.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n9.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n10.setNodeValues(Node.RESTRAINTS, bpvfalse);

		// ------------------------------------	

		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Potential2D());

		AnalysisModel am = new BemPlaneHeatTransfer();

		Shape shape = new L3type2();

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();		
		m.setMaterialValues(Material.CONDUCTIVITY, 1.0);		

		model.add(m);
		model.add(cm);
		model.add(shape);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.addNode(n1);
		el1.addNode(n3);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.addNode(n3);
		el2.addNode(n5);
		el2.addNode(n4);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.addNode(n5);
		el3.addNode(n7);
		el3.addNode(n6);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.addNode(n7);
		el4.addNode(n9);
		el4.addNode(n8);

		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.addNode(n9);
		el5.addNode(n11);
		el5.addNode(n10);

		Element el6 = new BemElement();
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.addNode(n11);
		el6.addNode(n1);
		el6.addNode(n12);

		// ------------------------------------

		model.add(n1);
		model.add(n2);
		model.add(n3);
		model.add(n4);
		model.add(n5);
		model.add(n6);
		model.add(n7);
		model.add(n8);
		model.add(n9);
		model.add(n10);
		model.add(n11);
		model.add(n12);	

		model.add(el1);
		model.add(el2);
		model.add(el3);
		model.add(el4);
		model.add(el5);
		model.add(el6);

		// ------------------------------------

		for (int i = 0; i < model.getElementsList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			Representation rep = new Representation(cm, am);		
			rep.init();
			dgn.setRepresentation(rep);				

			model.getElementsList().get(i).addDegeneration(dgn);
			model.getElementsList().get(i).setAnalysisModel(am);
		}
		
		for (int i = 0; i < model.getNodesList().size(); i++) {
			PrescribedDegeneration dgn = new PrescribedDegeneration();
			dgn.setThickness(1.0);
			dgn.setMaterial(m);
			Representation rep = new Representation(cm, am);		
			rep.init();
			dgn.setRepresentation(rep);
			
			((BemNode) model.getNodesList().get(i)).setDgn(dgn);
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

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		model.add(loadComb);

		// ------------------------------------

		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < 3; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);			
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 5) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);		
					model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}

		// ------------------------------------

		assembler.setModel(model);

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

		assertEquals("error", -5, v.getElement(0), 1e-6);
		assertEquals("error", 25, v.getElement(1), 1e-6);		
		assertEquals("error", 50, v.getElement(2), 1e-6);
		assertEquals("error", 75, v.getElement(3), 1e-5);
		assertEquals("error", 100, v.getElement(4), 1e-5);
		assertEquals("error", 100, v.getElement(5), 1e-5);
		assertEquals("error", 100, v.getElement(6), 1e-5);
		assertEquals("error", 75, v.getElement(7), 1e-5);
		assertEquals("error", 50, v.getElement(8), 1e-6);
		assertEquals("error", 25, v.getElement(9), 1e-6);
		assertEquals("error", -5, v.getElement(10), 1e-6);
		assertEquals("error", -5, v.getElement(11), 1e-6);

	}

}
