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
import br.ufmg.dees.insane.model.femModel.shape.L2;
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

public class BemAssembler2DPotentialLinearTest3 extends TestCase {

	private BemModel linearModel = new BemModel();

	private BemAssembler assembler = new BemAssembler();
	
	/**  */
	@Override	
	public void setUp() {		

		// ------------------------------------

		BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0));	n1.setLabel("N1");
		BemNode n2 = new BemNode(new IPoint3d(2.5, 0.0));	n2.setLabel("N2");
		BemNode n3 = new BemNode(new IPoint3d(5.0, 0.0));	n3.setLabel("N3");
		BemNode n4 = new BemNode(new IPoint3d(5.0, 2.5));	n4.setLabel("N4");
		BemNode n5 = new BemNode(new IPoint3d(5.0, 5.0));	n5.setLabel("N5");
		BemNode n6 = new BemNode(new IPoint3d(2.5, 5.0));	n6.setLabel("N6");
		BemNode n7 = new BemNode(new IPoint3d(0.0, 5.0));	n7.setLabel("N7");
		BemNode n8 = new BemNode(new IPoint3d(0.0, 2.5));	n8.setLabel("N8");		

		// ------------------------------------
 
		BooleanPointValues bpvtrue = new BooleanPointValues();
		bpvtrue.addPointValue(true);
		
		n1.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n7.setNodeValues(Node.RESTRAINTS, bpvtrue);
		n8.setNodeValues(Node.RESTRAINTS, bpvtrue);
		
		BooleanPointValues bpvfalse = new BooleanPointValues();
		bpvfalse.addPointValue(false);
		
		n2.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n3.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n4.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n5.setNodeValues(Node.RESTRAINTS, bpvfalse);
		n6.setNodeValues(Node.RESTRAINTS, bpvfalse);

		// ------------------------------------	
		
		AnalysisModel analysisModel = new BemPlaneHeatTransfer();
		Shape shape = new L2();

		Material m = new LinearElasticIsotropic();		
		double dC = 1;
		m.setMaterialValues(Material.CONDUCTIVITY, dC);
		Degeneration dgn = new PrescribedDegeneration();
		((PrescribedDegeneration) dgn).setThickness(1.0);
		((PrescribedDegeneration) dgn).setMaterial(m);
		linearModel.add(m);
		linearModel.add(new LinearElasticConstModel());

		// ------------------------------------

		Element el1 = new BemElement();
		el1.setLabel("E1");
		el1.setShape(shape);
		el1.setAnalysisModel(analysisModel);
		el1.addDegeneration(dgn);
		el1.addNode(n1);
		el1.addNode(n2);

		Element el2 = new BemElement();
		el2.setLabel("E2");
		el2.setShape(shape);
		el2.setAnalysisModel(analysisModel);
		el2.addDegeneration(dgn);
		el2.addNode(n2);
		el2.addNode(n3);

		Element el3 = new BemElement();
		el3.setLabel("E3");
		el3.setShape(shape);
		el3.setAnalysisModel(analysisModel);
		el3.addDegeneration(dgn);
		el3.addNode(n3);
		el3.addNode(n4);

		Element el4 = new BemElement();	
		el4.setLabel("E4");
		el4.setShape(shape);
		el4.setAnalysisModel(analysisModel);
		el4.addDegeneration(dgn);
		el4.addNode(n4);
		el4.addNode(n5);
		
		Element el5 = new BemElement();	
		el5.setLabel("E5");
		el5.setShape(shape);
		el5.setAnalysisModel(analysisModel);
		el5.addDegeneration(dgn);
		el5.addNode(n5);
		el5.addNode(n6);
		
		Element el6 = new BemElement();	
		el6.setLabel("E6");
		el6.setShape(shape);
		el6.setAnalysisModel(analysisModel);
		el6.addDegeneration(dgn);
		el6.addNode(n6);
		el6.addNode(n7);
		
		Element el7 = new BemElement();	
		el7.setLabel("E7");
		el7.setShape(shape);
		el7.setAnalysisModel(analysisModel);
		el7.addDegeneration(dgn);
		el7.addNode(n7);
		el7.addNode(n8);
		
		Element el8 = new BemElement();	
		el8.setLabel("E8");
		el8.setShape(shape);
		el8.setAnalysisModel(analysisModel);
		el8.addDegeneration(dgn);
		el8.addNode(n8);
		el8.addNode(n1);

		// ------------------------------------
		
		BemProblemDriver problemDriver = new SelfRegBemProblemDriver();
		((BemProblemDriver) problemDriver).setFundamentalSolution(new Potential2D());
		
		// ------------------------------------

		linearModel.add(n1);
		linearModel.add(n2);
		linearModel.add(n3);
		linearModel.add(n4);
		linearModel.add(n5);
		linearModel.add(n6);
		linearModel.add(n7);
		linearModel.add(n8);

		linearModel.add(el1);
		linearModel.add(el2);
		linearModel.add(el3);
		linearModel.add(el4);
		linearModel.add(el5);
		linearModel.add(el6);
		linearModel.add(el7);
		linearModel.add(el8);
		
		linearModel.setGlobalAnalysisModel(analysisModel);
		linearModel.setProblemDriver(problemDriver);

		// ------------------------------------

		FEMLoading load = new FEMLoading();
		load.setLabel("L1");
		
		// ------------------------------------		

		DoublePointValues dpv = new DoublePointValues();
		dpv.addPointValue(1);

		ElementLoad elmLoad3e4 = new ElementLineLoad();

		PointLoad ptLoad3e41 = new PointLoad();
		ptLoad3e41.setLoad(dpv);
		elmLoad3e4.add(ptLoad3e41);

		PointLoad ptLoad3e42 = new PointLoad();
		ptLoad3e42.setLoad(dpv);
		elmLoad3e4.add(ptLoad3e42);		

		elmLoad3e4.initShape();
		load.addLineLoad(el3, elmLoad3e4);
		load.addLineLoad(el4, elmLoad3e4);

		// ------------------------------------

		linearModel.add(load);

		ScalarFunction scalarFunction = new ConstantFunction();
		scalarFunction.setAmplitude(1.0);

		LoadCase loadCas = new LoadCase();
		loadCas.setLabel("L1");
		loadCas.setIsIncremental(false);
		loadCas.setScalarFunction(scalarFunction);

		LoadCombination loadComb = new LoadCombination();
		loadComb.setLabel("LComb1");
		loadComb.add(loadCas);
		linearModel.add(loadComb);

		// ------------------------------------
		
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 2; j++) {

				if (i == 0 || i == 1 || i == 2 || i == 3 || i == 4 || i == 5) {				
					HashMap<String, Object> hashtrue = new HashMap<String, Object>();
					hashtrue.put(ElementNode.LIBERATIONS, bpvtrue);			
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashtrue);
				}

				if (i == 6 || i == 7) {					
					HashMap<String, Object> hashfalse = new HashMap<String, Object>();
					hashfalse.put(ElementNode.LIBERATIONS, bpvfalse);		
					linearModel.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hashfalse);					
				}
			}
		}
		
		// ------------------------------------

		assembler.setModel(linearModel);
		
		assembler.init();
		
		assembler.setLoading(loadCas, 0.0);
		
		assembler.assembleMatrices();	
		
	}
	
	/** Assembler Test - Linear Elements - Solution.
	 * @throws Exception   */
	public void testAssembleLinearSol() throws Exception {

		IMatrix cup = assembler.getCup();
		IVector fed = new IVector(cup.getNumRow());
		fed.mul(cup, assembler.getXp());
		fed.negate();

		LinearEquationSystems sel = new LinearEquationSystems();
		sel.croutSolver(assembler.getCuu(), fed);
		IVector v = sel.getXVector();

		assertEquals("error", -1, v.getElement(0), 1e-6);
		assertEquals("error", 2.5, v.getElement(1), 1e-6);		
		assertEquals("error", 5, v.getElement(2), 1e-6);
		assertEquals("error", 5, v.getElement(3), 1e-6);
		assertEquals("error", 5, v.getElement(4), 1e-6);
		assertEquals("error", 2.5, v.getElement(5), 1e-6);
		assertEquals("error", -1, v.getElement(6), 1e-6);
		assertEquals("error", -1, v.getElement(7), 1e-6);
		
	}	

}
