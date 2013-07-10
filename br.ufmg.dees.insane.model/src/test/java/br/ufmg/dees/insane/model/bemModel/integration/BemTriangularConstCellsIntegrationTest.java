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

package br.ufmg.dees.insane.model.bemModel.integration;

import java.text.DecimalFormat;
import java.util.HashMap;

import junit.framework.TestCase;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalSolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.BemModel;
import br.ufmg.dees.insane.model.bemModel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.BQ4;
import br.ufmg.dees.insane.model.femModel.shape.BT1;
import br.ufmg.dees.insane.model.femModel.shape.BT3;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/** A test of the equivalence of integrations.
 * @author Rodrigo Peixoto
 * @since July 2013 */
public class BemTriangularConstCellsIntegrationTest extends TestCase {

	private BemModel model = new BemModel();
	private BemProblemDriver problemDriver = new BemProblemDriver();
	private AnalysisModel am = new BemPlaneStress();

	private boolean print1 = true;
	private boolean print2 = false;
	
	/**  */
	@Override
	public void setUp() {

		FundamentalSolution fs = new Kelvin2DPlaneStress();

		problemDriver.setFundamentalSolution(fs);

		ConstitutiveModel cm = new LinearElasticConstModel();

		Material m = new LinearElasticIsotropic();
		m.setMaterialValues(Material.ELASTICITY, 100.0);
		m.setMaterialValues(Material.POISSON, 0.2);

		Shape shapeBT1 = new BT1();
		Shape shapeBT3 = new BT3();
		Shape shapeBQ4 = new BQ4();
		

		model.add(m);
		model.add(cm);
		model.add(shapeBT1);
		model.add(shapeBT3);
		model.add(shapeBQ4);
		model.setGlobalAnalysisModel(am);
		model.setProblemDriver(problemDriver);
		
	}

	/**  */
	public void initModel() {
		for (int i = 0; i < model.getElementsList().size(); i++) {
			model.getElementsList().get(i).setAnalysisModel(am);
			model.getElementsList().get(i).setProblemDriver(problemDriver);
		}
		model.init();
	}

	/** */
	public void testConstantAndLinearTriangles() {

		BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(50.0, 15.0)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(30.0, 71.0)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(30.0, 32.0)); n4.setLabel("N4"); model.add(n4);

		BemConstantElement eTConst = new BemConstantElement(); eTConst.setLabel("eTConst"); eTConst.addNode(n1); eTConst.addNode(n2); eTConst.addNode(n3); model.add(eTConst);
		BemElement eT1 = new BemElement(); eT1.setLabel("eT1"); eT1.addNode(n1); eT1.addNode(n2); eT1.addNode(n4); model.add(eT1);
		BemElement eT2 = new BemElement(); eT2.setLabel("eT2"); eT2.addNode(n2); eT2.addNode(n3); eT2.addNode(n4); model.add(eT2);
		BemElement eT3 = new BemElement(); eT3.setLabel("eT3"); eT3.addNode(n3); eT3.addNode(n1); eT3.addNode(n4); model.add(eT3);

		eT1.setShape(model.getShape("BT3"));
		eT2.setShape(model.getShape("BT3"));
		eT3.setShape(model.getShape("BT3"));
		eTConst.setShape(model.getShape("BT1"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------
								
		BemIntegrator wTConst = new Weakly2DSemiAnalyticalConstElem();
		BemIntegrator wTLinear = new Weakly2DSemiAnalyticalTelles();
		BemIntegrator sTConst = new Strongly2DSemiAnalyticalConstElem();
		BemIntegrator sTLinear = new Strongly2DSemiAnalyticalTelles();
		
		IMatrix mWConst = wTConst.integrate(FundamentalSolution.R, eTConst, n4, problemDriver.getFundamentalSolution());
		IMatrix mWLinear1 = wTLinear.integrate(FundamentalSolution.R, eT1, n4, problemDriver.getFundamentalSolution());
		IMatrix mWLinear2 = wTLinear.integrate(FundamentalSolution.R, eT2, n4, problemDriver.getFundamentalSolution());
		IMatrix mWLinear3 = wTLinear.integrate(FundamentalSolution.R, eT3, n4, problemDriver.getFundamentalSolution());
		
		IMatrix mSConst = sTConst.integrate(FundamentalSolution.VE, eTConst, n4, problemDriver.getFundamentalSolution());
		IMatrix mSLinear1 = sTLinear.integrate(FundamentalSolution.VE, eT1, n4, problemDriver.getFundamentalSolution());
		IMatrix mSLinear2 = sTLinear.integrate(FundamentalSolution.VE, eT2, n4, problemDriver.getFundamentalSolution());
		IMatrix mSLinear3 = sTLinear.integrate(FundamentalSolution.VE, eT3, n4, problemDriver.getFundamentalSolution());


		// -------------------------------------------
		
		IVector uTL = new IVector(mWLinear1.getNumRow());
		IVector uTC = new IVector(mWConst.getNumRow());
		IVector eTL = new IVector(mSLinear1.getNumRow());
		IVector eTC = new IVector(mSConst.getNumRow());

		for (int i = 0; i < uTC.getSize(); i++) {
			for (int j = 0; j < mWConst.getNumCol(); j++) {
				uTC.addElement(i, mWConst.getElement(i, j));
			}
		}
		
		for (int i = 0; i < uTL.getSize(); i++) {
			for (int j = 0; j < mWLinear1.getNumCol(); j++) {
				uTL.addElement(i, mWLinear1.getElement(i, j));
				uTL.addElement(i, mWLinear2.getElement(i, j));
				uTL.addElement(i, mWLinear3.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < eTC.getSize(); i++) {
			for (int j = 0; j < mSConst.getNumCol(); j++) {
				eTC.addElement(i, mSConst.getElement(i, j));
			}
		}
		
		for (int i = 0; i < eTL.getSize(); i++) {
			for (int j = 0; j < mSLinear1.getNumCol(); j++) {
				eTL.addElement(i, mSLinear1.getElement(i, j));
				eTL.addElement(i, mSLinear2.getElement(i, j));
				eTL.addElement(i, mSLinear3.getElement(i, j));
			}
		}	

		// -------------------------------------------	
		
		if (print1) {
			System.out.print("\n\n" + "uTL =" + "\t");
			printVector(uTL, print1);
			System.out.print("\n\n" + "uTC =" + "\t");
			printVector(uTC, print1);
			System.out.print("\n\n" + "eTL =" + "\t");
			printVector(eTL, print1);
			System.out.print("\n\n" + "eTC =" + "\t");
			printVector(eTC, print1);
		}
				
		// -------------------------------------------
		
		if (print1) {
			DecimalFormat exp = new DecimalFormat("0.00000");
			double e =  getMaxErrorTwoVectors(uTL, uTC);
			double pe = 100.0 * e;
			System.out.print("\n\n" + "*** REG INTEG Sijk MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %");
			double e1 =  getMaxErrorTwoVectors(eTL, eTC);
			double pe1 = 100.0 * e1;
			System.out.print("\n\n" + "*** REG INTEG Sijkl MAX DIFFERENCE =" + "\t" + exp.format(pe1) + " %" + "\n\n");
		}
		
		// -------------------------------------------

		compareTwoVectors(uTL, uTC, 1e-2, print2);
		compareTwoVectors(eTL, eTC, 1e-2, print2);
	}
	
	/** */
	public void testConstantTrianglesAndLinearQuadrilaterals() {

		BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(50.0, 50.0)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(10.0, 50.0)); n4.setLabel("N4"); model.add(n4);
		
		BemNode n5 = new BemNode(new IPoint3d(30.0, 10.0)); n5.setLabel("N5"); model.add(n5);
		BemNode n6 = new BemNode(new IPoint3d(50.0, 30.0)); n6.setLabel("N6"); model.add(n6);
		BemNode n7 = new BemNode(new IPoint3d(30.0, 50.0)); n7.setLabel("N7"); model.add(n7);
		BemNode n8 = new BemNode(new IPoint3d(10.0, 30.0)); n8.setLabel("N8"); model.add(n8);
		
		BemNode n9 = new BemNode(new IPoint3d(30.0, 35.0)); n9.setLabel("N9"); model.add(n9);

		BemConstantElement eTConst1 = new BemConstantElement(); eTConst1.setLabel("eTConst1"); eTConst1.addNode(n1); eTConst1.addNode(n2); eTConst1.addNode(n9); model.add(eTConst1);
		BemConstantElement eTConst2 = new BemConstantElement(); eTConst2.setLabel("eTConst2"); eTConst2.addNode(n2); eTConst2.addNode(n3); eTConst2.addNode(n9); model.add(eTConst2);
		BemConstantElement eTConst3 = new BemConstantElement(); eTConst3.setLabel("eTConst3"); eTConst3.addNode(n3); eTConst3.addNode(n4); eTConst3.addNode(n9); model.add(eTConst3);
		BemConstantElement eTConst4 = new BemConstantElement(); eTConst4.setLabel("eTConst4"); eTConst4.addNode(n4); eTConst4.addNode(n1); eTConst4.addNode(n9); model.add(eTConst4);
		
		BemElement eTL1 = new BemElement(); eTL1.setLabel("eTL1"); eTL1.addNode(n1); eTL1.addNode(n2); eTL1.addNode(n9); model.add(eTL1);
		BemElement eTL2 = new BemElement(); eTL2.setLabel("eTL2"); eTL2.addNode(n2); eTL2.addNode(n3); eTL2.addNode(n9); model.add(eTL2);
		BemElement eTL3 = new BemElement(); eTL3.setLabel("eTL3"); eTL3.addNode(n3); eTL3.addNode(n4); eTL3.addNode(n9); model.add(eTL3);
		BemElement eTL4 = new BemElement(); eTL4.setLabel("eTL4"); eTL4.addNode(n4); eTL4.addNode(n1); eTL4.addNode(n9); model.add(eTL4);		
		
		BemElement eQ1 = new BemElement(); eQ1.setLabel("eQ1"); eQ1.addNode(n1); eQ1.addNode(n5); eQ1.addNode(n9); eQ1.addNode(n8); model.add(eQ1);
		BemElement eQ2 = new BemElement(); eQ2.setLabel("eQ2"); eQ2.addNode(n5); eQ2.addNode(n2); eQ2.addNode(n6); eQ2.addNode(n9); model.add(eQ2);
		BemElement eQ3 = new BemElement(); eQ3.setLabel("eQ3"); eQ3.addNode(n9); eQ3.addNode(n6); eQ3.addNode(n3); eQ3.addNode(n7); model.add(eQ3);
		BemElement eQ4 = new BemElement(); eQ4.setLabel("eQ4"); eQ4.addNode(n8); eQ4.addNode(n9); eQ4.addNode(n7); eQ4.addNode(n4); model.add(eQ4);

		eTConst1.setShape(model.getShape("BT1"));
		eTConst2.setShape(model.getShape("BT1"));
		eTConst3.setShape(model.getShape("BT1"));
		eTConst4.setShape(model.getShape("BT1"));
		
		eTL1.setShape(model.getShape("BT3"));
		eTL2.setShape(model.getShape("BT3"));
		eTL3.setShape(model.getShape("BT3"));
		eTL4.setShape(model.getShape("BT3"));

		eQ1.setShape(model.getShape("BQ4"));
		eQ2.setShape(model.getShape("BQ4"));
		eQ3.setShape(model.getShape("BQ4"));
		eQ4.setShape(model.getShape("BQ4"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------
								
		BemIntegrator wTConst = new Weakly2DSemiAnalyticalConstElem();
		BemIntegrator wTLinear = new Weakly2DSemiAnalyticalTelles();
		BemIntegrator wQLinear = new Weakly2D3DLachatWatson();
		
		BemIntegrator sTConst = new Strongly2DSemiAnalyticalConstElem();
		BemIntegrator sTLinear = new Strongly2DSemiAnalyticalTelles();
		BemIntegrator sQLinear = new Strongly2D3DGaoDavies();
		
		IMatrix mwTConst1 = wTConst.integrate(FundamentalSolution.R, eTConst1, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTConst2 = wTConst.integrate(FundamentalSolution.R, eTConst2, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTConst3 = wTConst.integrate(FundamentalSolution.R, eTConst3, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTConst4 = wTConst.integrate(FundamentalSolution.R, eTConst4, n9, problemDriver.getFundamentalSolution());
		
		IMatrix mwTLinear1 = wTLinear.integrate(FundamentalSolution.R, eTL1, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTLinear2 = wTLinear.integrate(FundamentalSolution.R, eTL2, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTLinear3 = wTLinear.integrate(FundamentalSolution.R, eTL3, n9, problemDriver.getFundamentalSolution());
		IMatrix mwTLinear4 = wTLinear.integrate(FundamentalSolution.R, eTL4, n9, problemDriver.getFundamentalSolution());
		
		IMatrix mwQLinear1 = wQLinear.integrate(FundamentalSolution.R, eQ1, n9, problemDriver.getFundamentalSolution());
		IMatrix mwQLinear2 = wQLinear.integrate(FundamentalSolution.R, eQ2, n9, problemDriver.getFundamentalSolution());
		IMatrix mwQLinear3 = wQLinear.integrate(FundamentalSolution.R, eQ3, n9, problemDriver.getFundamentalSolution());
		IMatrix mwQLinear4 = wQLinear.integrate(FundamentalSolution.R, eQ4, n9, problemDriver.getFundamentalSolution());
		
		IMatrix msTConst1 = sTConst.integrate(FundamentalSolution.VE, eTConst1, n9, problemDriver.getFundamentalSolution());
		IMatrix msTConst2 = sTConst.integrate(FundamentalSolution.VE, eTConst2, n9, problemDriver.getFundamentalSolution());
		IMatrix msTConst3 = sTConst.integrate(FundamentalSolution.VE, eTConst3, n9, problemDriver.getFundamentalSolution());
		IMatrix msTConst4 = sTConst.integrate(FundamentalSolution.VE, eTConst4, n9, problemDriver.getFundamentalSolution());
		
		IMatrix msTLinear1 = sTLinear.integrate(FundamentalSolution.VE, eTL1, n9, problemDriver.getFundamentalSolution());
		IMatrix msTLinear2 = sTLinear.integrate(FundamentalSolution.VE, eTL2, n9, problemDriver.getFundamentalSolution());
		IMatrix msTLinear3 = sTLinear.integrate(FundamentalSolution.VE, eTL3, n9, problemDriver.getFundamentalSolution());
		IMatrix msTLinear4 = sTLinear.integrate(FundamentalSolution.VE, eTL4, n9, problemDriver.getFundamentalSolution());
		
		IMatrix msQLinear1 = sQLinear.integrate(FundamentalSolution.VE, eQ1, n9, problemDriver.getFundamentalSolution());
		IMatrix msQLinear2 = sQLinear.integrate(FundamentalSolution.VE, eQ2, n9, problemDriver.getFundamentalSolution());
		IMatrix msQLinear3 = sQLinear.integrate(FundamentalSolution.VE, eQ3, n9, problemDriver.getFundamentalSolution());
		IMatrix msQLinear4 = sQLinear.integrate(FundamentalSolution.VE, eQ4, n9, problemDriver.getFundamentalSolution());


		// -------------------------------------------
		
		IVector uTC = new IVector(mwTConst1.getNumRow());
		IVector uTL = new IVector(mwTLinear1.getNumRow());
		IVector uQL = new IVector(mwQLinear1.getNumRow());
		
		IVector eTC = new IVector(msTConst1.getNumRow());
		IVector eTL = new IVector(msTLinear1.getNumRow());
		IVector eQL = new IVector(msQLinear1.getNumRow());

		for (int i = 0; i < uTC.getSize(); i++) {
			for (int j = 0; j < mwTConst1.getNumCol(); j++) {
				uTC.addElement(i, mwTConst1.getElement(i, j));
				uTC.addElement(i, mwTConst2.getElement(i, j));
				uTC.addElement(i, mwTConst3.getElement(i, j));
				uTC.addElement(i, mwTConst4.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < uTL.getSize(); i++) {
			for (int j = 0; j < mwTLinear1.getNumCol(); j++) {
				uTL.addElement(i, mwTLinear1.getElement(i, j));
				uTL.addElement(i, mwTLinear2.getElement(i, j));
				uTL.addElement(i, mwTLinear3.getElement(i, j));
				uTL.addElement(i, mwTLinear4.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < uQL.getSize(); i++) {
			for (int j = 0; j < mwQLinear1.getNumCol(); j++) {
				uQL.addElement(i, mwQLinear1.getElement(i, j));
				uQL.addElement(i, mwQLinear2.getElement(i, j));
				uQL.addElement(i, mwQLinear3.getElement(i, j));
				uQL.addElement(i, mwQLinear4.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < eTC.getSize(); i++) {
			for (int j = 0; j < msTConst1.getNumCol(); j++) {
				eTC.addElement(i, msTConst1.getElement(i, j));
				eTC.addElement(i, msTConst2.getElement(i, j));
				eTC.addElement(i, msTConst3.getElement(i, j));
				eTC.addElement(i, msTConst4.getElement(i, j));
			}
		}
		
		for (int i = 0; i < eTL.getSize(); i++) {
			for (int j = 0; j < msTLinear1.getNumCol(); j++) {
				eTL.addElement(i, msTLinear1.getElement(i, j));
				eTL.addElement(i, msTLinear2.getElement(i, j));
				eTL.addElement(i, msTLinear3.getElement(i, j));
				eTL.addElement(i, msTLinear4.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < eQL.getSize(); i++) {
			for (int j = 0; j < msQLinear1.getNumCol(); j++) {
				eQL.addElement(i, msQLinear1.getElement(i, j));
				eQL.addElement(i, msQLinear2.getElement(i, j));
				eQL.addElement(i, msQLinear3.getElement(i, j));
				eQL.addElement(i, msQLinear4.getElement(i, j));
			}
		}	

		// -------------------------------------------	
		
		if (print1) {
			System.out.print("\n\n" + "uTC =" + "\t");
			printVector(uTC, print1);
			System.out.print("\n\n" + "uTL =" + "\t");
			printVector(uTL, print1);
			System.out.print("\n\n" + "uQL =" + "\t");
			printVector(uQL, print1);
			System.out.print("\n\n" + "eTC =" + "\t");
			printVector(eTC, print1);
			System.out.print("\n\n" + "eTL =" + "\t");
			printVector(eTL, print1);
			System.out.print("\n\n" + "eQL =" + "\t");
			printVector(eQL, print1);
		}
				
		// -------------------------------------------
		
		if (print1) {
			DecimalFormat exp = new DecimalFormat("0.00000");
			double e =  getMaxErrorTwoVectors(uTC, uQL);
			double pe = 100.0 * e;
			System.out.print("\n\n" + "*** CONSTANT - REG INTEG Sijk MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %");
			double e1 =  getMaxErrorTwoVectors(eTC, eQL);
			double pe1 = 100.0 * e1;
			System.out.print("\n\n" + "*** CONSTANT - REG INTEG Sijkl MAX DIFFERENCE =" + "\t" + exp.format(pe1) + " %" + "\n\n");
		}
		
		if (print1) {
			DecimalFormat exp = new DecimalFormat("0.00000");
			double e =  getMaxErrorTwoVectors(uTL, uQL);
			double pe = 100.0 * e;
			System.out.print("\n\n" + "*** LINEAR - REG INTEG Sijk MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %");
			double e1 =  getMaxErrorTwoVectors(eTL, eQL);
			double pe1 = 100.0 * e1;
			System.out.print("\n\n" + "*** LINEAR - REG INTEG Sijkl MAX DIFFERENCE =" + "\t" + exp.format(pe1) + " %" + "\n\n");
		}
		
		// -------------------------------------------

		compareTwoVectors(uTC, uQL, 1e-2, print2);
		compareTwoVectors(uTL, uQL, 1e-2, print2);
		compareTwoVectors(eTC, eQL, 1e-2, print2);
		compareTwoVectors(eTL, eQL, 1e-2, print2);
		
	}

	
	/** */
	public void testRegular() {

		BemNode n0 = new BemNode(new IPoint3d(-100.0, 0.0)); n0.setLabel("CP"); n0.setInternal(true); model.add(n0); 
		BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0)); n1.setLabel("N1"); model.add(n1);
		BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0)); n2.setLabel("N2"); model.add(n2);
		BemNode n3 = new BemNode(new IPoint3d(50.0, 80.0)); n3.setLabel("N3"); model.add(n3);
		BemNode n4 = new BemNode(new IPoint3d(10.0, 80.0)); n4.setLabel("N4"); model.add(n4);
		BemNode n5 = new BemNode(new IPoint3d(20.0, 30.0)); n5.setLabel("N5"); model.add(n5);

		BemElement eT1 = new BemConstantElement(); eT1.setLabel("eT1"); eT1.addNode(n1); eT1.addNode(n2); eT1.addNode(n5); model.add(eT1);
		BemElement eT2 = new BemConstantElement(); eT2.setLabel("eT2"); eT2.addNode(n2); eT2.addNode(n3); eT2.addNode(n5); model.add(eT2);
		BemElement eT3 = new BemConstantElement(); eT3.setLabel("eT3"); eT3.addNode(n3); eT3.addNode(n4); eT3.addNode(n5); model.add(eT3);
		BemElement eT4 = new BemConstantElement(); eT4.setLabel("eT4"); eT4.addNode(n4); eT4.addNode(n1); eT4.addNode(n5); model.add(eT4);

		BemElement eQ1 = new BemElement(); eQ1.setLabel("eQ1"); eQ1.addNode(n1); eQ1.addNode(n2); eQ1.addNode(n3); eQ1.addNode(n4); model.add(eQ1);

		eT1.setShape(model.getShape("BT1"));
		eT2.setShape(model.getShape("BT1"));
		eT3.setShape(model.getShape("BT1"));
		eT4.setShape(model.getShape("BT1"));
		eQ1.setShape(model.getShape("BQ4"));

		// -------------------------------------------

		initModel();

		// -------------------------------------------
					
		HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
		
		int[] kernelToIntegrateSijk = new int[2];
		int[] kernelToIntegrateSijkl = new int[2];
		kernelToIntegrateSijk[0] = FundamentalSolution.R;
		kernelToIntegrateSijk[1] = BemRegularIntegrator.SHAPE_KERNEL;
		kernelToIntegrateSijkl[0] = FundamentalSolution.VE;
		kernelToIntegrateSijkl[1] = BemRegularIntegrator.SHAPE_KERNEL;
				
		BemIntegrator rTQ = new BemRegularIntegrator();
		
		rTQ.integrate(coefficientsMap, "sijkCoeffElemT1", kernelToIntegrateSijk, eT1, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijkCoeffElemT3", kernelToIntegrateSijk, eT3, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijkCoeffElemT4", kernelToIntegrateSijk, eT4, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijkCoeffElemQ", kernelToIntegrateSijk, eQ1, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijklCoeffElemT1", kernelToIntegrateSijkl, eT1, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijklCoeffElemT3", kernelToIntegrateSijkl, eT3, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijklCoeffElemT4", kernelToIntegrateSijkl, eT4, n0, problemDriver.getFundamentalSolution());
		rTQ.integrate(coefficientsMap, "sijklCoeffElemQ", kernelToIntegrateSijkl, eQ1, n0, problemDriver.getFundamentalSolution());
				
		IMatrix rSijkCoeffElemT1 = coefficientsMap.get("sijkCoeffElemT1");
		IMatrix rSijkCoeffElemT2 = coefficientsMap.get("sijkCoeffElemT2");
		IMatrix rSijkCoeffElemT3 = coefficientsMap.get("sijkCoeffElemT3");
		IMatrix rSijkCoeffElemT4 = coefficientsMap.get("sijkCoeffElemT4");
		IMatrix rSijkCoeffElemQ = coefficientsMap.get("sijkCoeffElemQ");
		
		IMatrix rSijklCoeffElemT1 = coefficientsMap.get("sijklCoeffElemT1");
		IMatrix rSijklCoeffElemT2 = coefficientsMap.get("sijklCoeffElemT2");
		IMatrix rSijklCoeffElemT3 = coefficientsMap.get("sijklCoeffElemT3");
		IMatrix rSijklCoeffElemT4 = coefficientsMap.get("sijklCoeffElemT4");
		IMatrix rSijklCoeffElemQ = coefficientsMap.get("sijklCoeffElemQ");

		// -------------------------------------------
		
		IVector uQ = new IVector(rSijkCoeffElemQ.getNumRow());
		IVector uT = new IVector(rSijkCoeffElemT1.getNumRow());
		IVector eQ = new IVector(rSijklCoeffElemQ.getNumRow());
		IVector eT = new IVector(rSijklCoeffElemT1.getNumRow());

		for (int i = 0; i < uQ.getSize(); i++) {
			for (int j = 0; j < rSijkCoeffElemQ.getNumCol(); j++) {
				uQ.addElement(i, rSijkCoeffElemQ.getElement(i, j));
			}
		}
		
		for (int i = 0; i < uT.getSize(); i++) {
			for (int j = 0; j < rSijkCoeffElemT1.getNumCol(); j++) {
				uT.addElement(i, rSijkCoeffElemT1.getElement(i, j));
				uT.addElement(i, rSijkCoeffElemT2.getElement(i, j));
				uT.addElement(i, rSijkCoeffElemT3.getElement(i, j));
				uT.addElement(i, rSijkCoeffElemT4.getElement(i, j));
			}
		}	
		
		for (int i = 0; i < eQ.getSize(); i++) {
			for (int j = 0; j < rSijklCoeffElemQ.getNumCol(); j++) {
				eQ.addElement(i, rSijklCoeffElemQ.getElement(i, j));
			}
		}
		
		for (int i = 0; i < eT.getSize(); i++) {
			for (int j = 0; j < rSijklCoeffElemT1.getNumCol(); j++) {
				eT.addElement(i, rSijklCoeffElemT1.getElement(i, j));
				eT.addElement(i, rSijklCoeffElemT2.getElement(i, j));
				eT.addElement(i, rSijklCoeffElemT3.getElement(i, j));
				eT.addElement(i, rSijklCoeffElemT4.getElement(i, j));
			}
		}	

		// -------------------------------------------	

		if (print2) {
			System.out.print("\n\n" + "rSijkCoeffElemT1 =" + "\n");
			printMatrix(rSijkCoeffElemT1, print2);
			System.out.print("\n\n" + "rSijkCoeffElemT2 =" + "\n");
			printMatrix(rSijkCoeffElemT2, print2);
			System.out.print("\n\n" + "rSijkCoeffElemT3 =" + "\n");
			printMatrix(rSijkCoeffElemT3, print2);
			System.out.print("\n\n" + "rSijkCoeffElemT4 =" + "\n");
			printMatrix(rSijkCoeffElemT4, print2);
			System.out.print("\n\n" + "rSijkCoeffElemQ =" + "\n");
			printMatrix(rSijkCoeffElemQ, print2);
			System.out.print("\n\n" + "rSijklCoeffElemT1 =" + "\n");
			printMatrix(rSijklCoeffElemT1, print2);
			System.out.print("\n\n" + "rSijklCoeffElemT2 =" + "\n");
			printMatrix(rSijklCoeffElemT2, print2);
			System.out.print("\n\n" + "rSijklCoeffElemT3 =" + "\n");
			printMatrix(rSijklCoeffElemT3, print2);
			System.out.print("\n\n" + "rSijklCoeffElemT4 =" + "\n");
			printMatrix(rSijklCoeffElemT4, print2);
			System.out.print("\n\n" + "rSijklCoeffElemQ =" + "\n");
			printMatrix(rSijklCoeffElemQ, print2);
		}
		
		if (print1) {
			System.out.print("\n\n" + "(Regular) uQ =" + "\t");
			printVector(uQ, print1);
			System.out.print("\n\n" + "(Regular) uT =" + "\t");
			printVector(uT, print1);
			System.out.print("\n\n" + "(Regular) eQ =" + "\t");
			printVector(eQ, print1);
			System.out.print("\n\n" + "(Regular) eT =" + "\t");
			printVector(eT, print1);
		}
				
		// -------------------------------------------
		
		if (print1) {
			DecimalFormat exp = new DecimalFormat("0.00000");
			double e =  getMaxErrorTwoVectors(uQ, uT);
			double pe = 100.0 * e;
			System.out.print("\n\n" + "*** REG INTEG Sijk MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %");
			double e1 =  getMaxErrorTwoVectors(eQ, eT);
			double pe1 = 100.0 * e1;
			System.out.print("\n\n" + "*** REG INTEG Sijkl MAX DIFFERENCE =" + "\t" + exp.format(pe1) + " %" + "\n\n");
		}
		
		// -------------------------------------------

		compareTwoVectors(uQ, uT, 1e-2, print2);
		compareTwoVectors(eQ, eT, 1e-2, print2);
	}
	
	/** Verify two matrices with an error margin.
	 * @param m1 Matrix 1 (reference).
	 * @param m2 Matrix 2.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	public void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {
		TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
		TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
		for (int i = 0; i < m1.getNumRow(); i++) {
			for (int j = 0; j < m1.getNumCol(); j++) {
				double d1 = m1.getElement(i, j);
				double d2 = m2.getElement(i, j);
				if (print) {
					DecimalFormat exp = new DecimalFormat("0.00000E00");
					if (Math.abs(d1) > 1e-10) { System.out.print("\n" + exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
				}
				if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
			}
		}
	}
	
	/** Verify two vectors with an error margin.
	 * @param v1 Vector 1 (reference).
	 * @param v2 Vector 2.
	 * @param e precision [unit].
	 * @param print display on console, true or false. */
	public void compareTwoVectors(IVector v1, IVector v2, double e, boolean print) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		for (int i = 0; i < v1.getSize(); i++) {
				double d1 = v1.getElement(i);
				double d2 = v2.getElement(i);
				if (print) {
					DecimalFormat exp = new DecimalFormat("0.00000E00");
					if (Math.abs(d1) > 1e-10) { System.out.print("\n" + exp.format(Math.abs((d2 - d1) / d1)) + "\t"); } else { System.out.print(exp.format(0) + "\t"); }
				}
				if (Math.abs(d1) > 1e-10) { TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e); } else { TestCase.assertEquals("error", 0.0, d2, 1e-10); }
		}
	}
	
	/** Check the maximum error between the correspondent entries of two matrices.
	 * @param m1 Matrix 1 (reference).
	 * @param m2 Matrix 2.
	 * @return maximum error. */
	public double getMaxErrorTwoMatrices(IMatrix m1, IMatrix m2) {
		TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
		TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
		double e = 0.0;
		for (int i = 0; i < m1.getNumRow(); i++) {
			for (int j = 0; j < m1.getNumCol(); j++) {
				double d1 = m1.getElement(i, j);
				double d2 = m2.getElement(i, j);
				double aux = Math.abs((d2 - d1) / d1);
				if (aux > e) { e = aux; }
			}
		}
		return e;
	}
	
	/** Check the maximum error between the correspondent entries of two vectors.
	 * @param v1 Vector 1 (reference).
	 * @param v2 Vector 2.
	 * @return maximum error. */
	public double getMaxErrorTwoVectors(IVector v1, IVector v2) {
		TestCase.assertEquals("error", v1.getSize(), v2.getSize());
		double e = 0.0;
		for (int i = 0; i < v1.getSize(); i++) {
			double d1 = v1.getElement(i);
			double d2 = v2.getElement(i);
			double aux = Math.abs((d2 - d1) / d1);
			if (aux > e) { e = aux; }
		}
		return e;
	}
	
	/** Print a matrix in console.
	 * @param m Matrix.
	 * @param print display on console, true or false. */	
	public void printMatrix(IMatrix m, boolean print) {
		if (print) {
			DecimalFormat exp = new DecimalFormat("0.00000E00");
			for (int i = 0; i < m.getNumRow(); i++) {
				System.out.print("\n");
				for (int j = 0; j < m.getNumCol(); j++) {
					System.out.print(exp.format(m.getElement(i, j)) + "\t");					
				}
			}
			System.out.print("\n");
		}
	}
	
	/** Print a vector in console.
	 * @param v Vector.
	 * @param print display on console, true or false. */	
	public void printVector(IVector v, boolean print) {
		if (print) {
			DecimalFormat exp = new DecimalFormat("0.00000E00");
			for (int i = 0; i < v.getSize(); i++) {
				System.out.print(exp.format(v.getElement(i)));	
				System.out.print("\t");
			}
			System.out.print("\n");
		}
	}

}
