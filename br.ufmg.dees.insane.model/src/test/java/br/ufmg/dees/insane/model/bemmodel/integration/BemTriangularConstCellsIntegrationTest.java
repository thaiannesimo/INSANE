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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import junit.framework.TestCase;

import org.junit.Ignore;

import java.text.DecimalFormat;
import java.util.HashMap;

/**
 * A test of the equivalence of integrations.
 * 
 * @author Rodrigo Peixoto
 * @since July 2013
 */
@Ignore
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
  public void testRegularIntegrations() {

    BemNode n0 = new BemNode(new IPoint3d(9.0, 9.0));
    n0.setLabel("CP");
    n0.setInternal(true);
    model.add(n0);
    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(50.0, 80.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 80.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(20.0, 30.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(50.0, 30.0));
    n5.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0));
    n5.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(20.0, 80.0));
    n5.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(10.0, 30.0));
    n5.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemConstantElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n5);
    model.add(eT1);
    BemElement eT2 = new BemConstantElement();
    eT2.setLabel("eT2");
    eT2.addNode(n2);
    eT2.addNode(n3);
    eT2.addNode(n5);
    model.add(eT2);
    BemElement eT3 = new BemConstantElement();
    eT3.setLabel("eT3");
    eT3.addNode(n3);
    eT3.addNode(n4);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemConstantElement();
    eT4.setLabel("eT4");
    eT4.addNode(n4);
    eT4.addNode(n1);
    eT4.addNode(n5);
    model.add(eT4);

    BemElement eTL1 = new BemElement();
    eTL1.setLabel("eTL1");
    eTL1.addNode(n1);
    eTL1.addNode(n2);
    eTL1.addNode(n5);
    model.add(eTL1);
    BemElement eTL2 = new BemElement();
    eTL2.setLabel("eTL2");
    eTL2.addNode(n2);
    eTL2.addNode(n3);
    eTL2.addNode(n5);
    model.add(eTL2);
    BemElement eTL3 = new BemElement();
    eTL3.setLabel("eTL3");
    eTL3.addNode(n3);
    eTL3.addNode(n4);
    eTL3.addNode(n5);
    model.add(eTL3);
    BemElement eTL4 = new BemElement();
    eTL4.setLabel("eTL4");
    eTL4.addNode(n4);
    eTL4.addNode(n1);
    eTL4.addNode(n5);
    model.add(eTL4);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n7);
    eQ1.addNode(n5);
    eQ1.addNode(n9);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n7);
    eQ2.addNode(n2);
    eQ2.addNode(n6);
    eQ2.addNode(n5);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n6);
    eQ3.addNode(n3);
    eQ3.addNode(n8);
    eQ3.addNode(n5);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n5);
    eQ4.addNode(n8);
    eQ4.addNode(n4);
    eQ4.addNode(n9);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT1"));
    eT2.setShape(model.getShape("BT1"));
    eT3.setShape(model.getShape("BT1"));
    eT4.setShape(model.getShape("BT1"));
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

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    int[] kernelToIntegrateSijk = new int[2];
    int[] kernelToIntegrateSijkl = new int[2];
    kernelToIntegrateSijk[0] = FundamentalSolution.R;
    kernelToIntegrateSijk[1] = BemRegularIntegrator.SHAPE_KERNEL;
    kernelToIntegrateSijkl[0] = FundamentalSolution.VE;
    kernelToIntegrateSijkl[1] = BemRegularIntegrator.SHAPE_KERNEL;

    BemIntegrator rTQ = new BemRegularIntegrator();

    rTQ.integrate(coefficientsMap, "sijkCoeffElemT1", kernelToIntegrateSijk, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT3", kernelToIntegrateSijk, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT4", kernelToIntegrateSijk, eT4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL1", kernelToIntegrateSijk, eTL1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL2", kernelToIntegrateSijk, eTL2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL3", kernelToIntegrateSijk, eTL3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL4", kernelToIntegrateSijk, eTL4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ1", kernelToIntegrateSijk, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ2", kernelToIntegrateSijk, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ3", kernelToIntegrateSijk, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ4", kernelToIntegrateSijk, eQ4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemT1", kernelToIntegrateSijkl, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT3", kernelToIntegrateSijkl, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT4", kernelToIntegrateSijkl, eT4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL1", kernelToIntegrateSijkl, eTL1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL2", kernelToIntegrateSijkl, eTL2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL3", kernelToIntegrateSijkl, eTL3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL4", kernelToIntegrateSijkl, eTL4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ1", kernelToIntegrateSijkl, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ2", kernelToIntegrateSijkl, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ3", kernelToIntegrateSijkl, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ4", kernelToIntegrateSijkl, eQ4, n0,
        problemDriver.getFundamentalSolution());

    IMatrix rSijkCoeffElemT1 = coefficientsMap.get("sijkCoeffElemT1");
    IMatrix rSijkCoeffElemT2 = coefficientsMap.get("sijkCoeffElemT2");
    IMatrix rSijkCoeffElemT3 = coefficientsMap.get("sijkCoeffElemT3");
    IMatrix rSijkCoeffElemT4 = coefficientsMap.get("sijkCoeffElemT4");

    IMatrix rSijkCoeffElemTL1 = coefficientsMap.get("sijkCoeffElemTL1");
    IMatrix rSijkCoeffElemTL2 = coefficientsMap.get("sijkCoeffElemTL2");
    IMatrix rSijkCoeffElemTL3 = coefficientsMap.get("sijkCoeffElemTL3");
    IMatrix rSijkCoeffElemTL4 = coefficientsMap.get("sijkCoeffElemTL4");

    IMatrix rSijkCoeffElemQ1 = coefficientsMap.get("sijkCoeffElemQ1");
    IMatrix rSijkCoeffElemQ2 = coefficientsMap.get("sijkCoeffElemQ2");
    IMatrix rSijkCoeffElemQ3 = coefficientsMap.get("sijkCoeffElemQ3");
    IMatrix rSijkCoeffElemQ4 = coefficientsMap.get("sijkCoeffElemQ4");

    IMatrix rSijklCoeffElemT1 = coefficientsMap.get("sijklCoeffElemT1");
    IMatrix rSijklCoeffElemT2 = coefficientsMap.get("sijklCoeffElemT2");
    IMatrix rSijklCoeffElemT3 = coefficientsMap.get("sijklCoeffElemT3");
    IMatrix rSijklCoeffElemT4 = coefficientsMap.get("sijklCoeffElemT4");

    IMatrix rSijklCoeffElemTL1 = coefficientsMap.get("sijklCoeffElemTL1");
    IMatrix rSijklCoeffElemTL2 = coefficientsMap.get("sijklCoeffElemTL2");
    IMatrix rSijklCoeffElemTL3 = coefficientsMap.get("sijklCoeffElemTL3");
    IMatrix rSijklCoeffElemTL4 = coefficientsMap.get("sijklCoeffElemTL4");

    IMatrix rSijklCoeffElemQ1 = coefficientsMap.get("sijklCoeffElemQ1");
    IMatrix rSijklCoeffElemQ2 = coefficientsMap.get("sijklCoeffElemQ2");
    IMatrix rSijklCoeffElemQ3 = coefficientsMap.get("sijklCoeffElemQ3");
    IMatrix rSijklCoeffElemQ4 = coefficientsMap.get("sijklCoeffElemQ4");

    // -------------------------------------------

    IVector uQ = new IVector(rSijkCoeffElemQ1.getNumRow());
    IVector uT = new IVector(rSijkCoeffElemT1.getNumRow());
    IVector uTL = new IVector(rSijkCoeffElemTL1.getNumRow());
    IVector eQ = new IVector(rSijklCoeffElemQ1.getNumRow());
    IVector eT = new IVector(rSijklCoeffElemT1.getNumRow());
    IVector eTL = new IVector(rSijklCoeffElemTL1.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemQ1.getNumCol(); j++) {
        uQ.addElement(i, rSijkCoeffElemQ1.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ2.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ3.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ4.getElement(i, j));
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

    for (int i = 0; i < uTL.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemTL1.getNumCol(); j++) {
        uTL.addElement(i, rSijkCoeffElemTL1.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL2.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL3.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL4.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemQ1.getNumCol(); j++) {
        eQ.addElement(i, rSijklCoeffElemQ1.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ2.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ3.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ4.getElement(i, j));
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

    for (int i = 0; i < eTL.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemTL1.getNumCol(); j++) {
        eTL.addElement(i, rSijklCoeffElemTL1.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL2.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL3.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL4.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== REGULAR INTEGRATIONS TEST ===" + "\n");
      System.out.print("\n\n" + "(Regular) uQ (Linear) =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Regular) uT (Const)  =" + "\t");
      printVector(uT, print1);
      System.out.print("\n\n" + "(Regular) uT (Linear) =" + "\t");
      printVector(uTL, print1);
      System.out.print("\n\n" + "(Regular) eQ (Linear) =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "(Regular) eT (Const)  =" + "\t");
      printVector(eT, print1);
      System.out.print("\n\n" + "(Regular) eT (Linear) =" + "\t");
      printVector(eTL, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TC MAX DIFF =" + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(uQ, uTL);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TL MAX DIFF =" + "\t" + exp.format(pe1) + " %");
      double e2 = getMaxErrorTwoVectors(uTL, uT);
      double pe2 = 100.0 * e2;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' TL x TC MAX DIFF =" + "\t" + exp.format(pe2) + " %");
      double e3 = getMaxErrorTwoVectors(eQ, eT);
      double pe3 = 100.0 * e3;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TC MAX DIFF =" + "\t" + exp.format(pe3) + " %");
      double e4 = getMaxErrorTwoVectors(eQ, eTL);
      double pe4 = 100.0 * e4;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TL MAX DIFF =" + "\t" + exp.format(pe4) + " %");
      double e5 = getMaxErrorTwoVectors(eT, eTL);
      double pe5 = 100.0 * e5;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' TL x TC MAX DIFF =" + "\t" + exp.format(pe5) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-8, print2);
    compareTwoVectors(eQ, eT, 1e-8, print2);
    compareTwoVectors(uQ, uTL, 1e-8, print2);
    compareTwoVectors(eQ, eTL, 1e-8, print2);
    compareTwoVectors(uTL, uT, 1e-8, print2);
    compareTwoVectors(eTL, eT, 1e-8, print2);
  }

  /** */
  public void testRegularIntegrations2() {

    BemNode n0 = new BemNode(new IPoint3d(9.0, 9.0));
    n0.setLabel("CP");
    n0.setInternal(true);
    model.add(n0);
    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(50.0, 80.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 80.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(20.0, 30.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(50.0, 30.0));
    n5.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0));
    n5.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(20.0, 80.0));
    n5.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(10.0, 30.0));
    n5.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemConstantElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n7);
    eT1.addNode(n5);
    model.add(eT1);
    BemElement eT2 = new BemConstantElement();
    eT2.setLabel("eT2");
    eT2.addNode(n7);
    eT2.addNode(n2);
    eT2.addNode(n5);
    model.add(eT2);
    BemElement eT3 = new BemConstantElement();
    eT3.setLabel("eT3");
    eT3.addNode(n2);
    eT3.addNode(n6);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemConstantElement();
    eT4.setLabel("eT4");
    eT4.addNode(n6);
    eT4.addNode(n3);
    eT4.addNode(n5);
    model.add(eT4);
    BemElement eT5 = new BemConstantElement();
    eT5.setLabel("eT5");
    eT5.addNode(n3);
    eT5.addNode(n8);
    eT5.addNode(n5);
    model.add(eT5);
    BemElement eT6 = new BemConstantElement();
    eT6.setLabel("eT6");
    eT6.addNode(n8);
    eT6.addNode(n4);
    eT6.addNode(n5);
    model.add(eT6);
    BemElement eT7 = new BemConstantElement();
    eT7.setLabel("eT7");
    eT7.addNode(n4);
    eT7.addNode(n9);
    eT7.addNode(n5);
    model.add(eT7);
    BemElement eT8 = new BemConstantElement();
    eT8.setLabel("eT8");
    eT8.addNode(n9);
    eT8.addNode(n1);
    eT8.addNode(n5);
    model.add(eT8);

    BemElement eTL1 = new BemElement();
    eTL1.setLabel("eTL1");
    eTL1.addNode(n1);
    eTL1.addNode(n7);
    eTL1.addNode(n5);
    model.add(eTL1);
    BemElement eTL2 = new BemElement();
    eTL2.setLabel("eTL2");
    eTL2.addNode(n7);
    eTL2.addNode(n2);
    eTL2.addNode(n5);
    model.add(eTL2);
    BemElement eTL3 = new BemElement();
    eTL3.setLabel("eTL3");
    eTL3.addNode(n2);
    eTL3.addNode(n6);
    eTL3.addNode(n5);
    model.add(eTL3);
    BemElement eTL4 = new BemElement();
    eTL4.setLabel("eTL4");
    eTL4.addNode(n6);
    eTL4.addNode(n3);
    eTL4.addNode(n5);
    model.add(eTL4);
    BemElement eTL5 = new BemElement();
    eTL5.setLabel("eTL5");
    eTL5.addNode(n3);
    eTL5.addNode(n8);
    eTL5.addNode(n5);
    model.add(eTL5);
    BemElement eTL6 = new BemElement();
    eTL6.setLabel("eTL6");
    eTL6.addNode(n8);
    eTL6.addNode(n4);
    eTL6.addNode(n5);
    model.add(eTL6);
    BemElement eTL7 = new BemElement();
    eTL7.setLabel("eTL7");
    eTL7.addNode(n4);
    eTL7.addNode(n9);
    eTL7.addNode(n5);
    model.add(eTL7);
    BemElement eTL8 = new BemElement();
    eTL8.setLabel("eTL8");
    eTL8.addNode(n9);
    eTL8.addNode(n1);
    eTL8.addNode(n5);
    model.add(eTL8);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n7);
    eQ1.addNode(n5);
    eQ1.addNode(n9);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n7);
    eQ2.addNode(n2);
    eQ2.addNode(n6);
    eQ2.addNode(n5);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n6);
    eQ3.addNode(n3);
    eQ3.addNode(n8);
    eQ3.addNode(n5);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n5);
    eQ4.addNode(n8);
    eQ4.addNode(n4);
    eQ4.addNode(n9);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT1"));
    eT2.setShape(model.getShape("BT1"));
    eT3.setShape(model.getShape("BT1"));
    eT4.setShape(model.getShape("BT1"));
    eT5.setShape(model.getShape("BT1"));
    eT6.setShape(model.getShape("BT1"));
    eT7.setShape(model.getShape("BT1"));
    eT8.setShape(model.getShape("BT1"));
    eTL1.setShape(model.getShape("BT3"));
    eTL2.setShape(model.getShape("BT3"));
    eTL3.setShape(model.getShape("BT3"));
    eTL4.setShape(model.getShape("BT3"));
    eTL5.setShape(model.getShape("BT3"));
    eTL6.setShape(model.getShape("BT3"));
    eTL7.setShape(model.getShape("BT3"));
    eTL8.setShape(model.getShape("BT3"));
    eQ1.setShape(model.getShape("BQ4"));
    eQ2.setShape(model.getShape("BQ4"));
    eQ3.setShape(model.getShape("BQ4"));
    eQ4.setShape(model.getShape("BQ4"));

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

    rTQ.integrate(coefficientsMap, "sijkCoeffElemT1", kernelToIntegrateSijk, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT3", kernelToIntegrateSijk, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT4", kernelToIntegrateSijk, eT4, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT5", kernelToIntegrateSijk, eT5, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT6", kernelToIntegrateSijk, eT6, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT7", kernelToIntegrateSijk, eT7, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT8", kernelToIntegrateSijk, eT8, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL1", kernelToIntegrateSijk, eTL1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL2", kernelToIntegrateSijk, eTL2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL3", kernelToIntegrateSijk, eTL3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL4", kernelToIntegrateSijk, eTL4, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL5", kernelToIntegrateSijk, eTL5, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL6", kernelToIntegrateSijk, eTL6, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL7", kernelToIntegrateSijk, eTL7, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemTL8", kernelToIntegrateSijk, eTL8, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ1", kernelToIntegrateSijk, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ2", kernelToIntegrateSijk, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ3", kernelToIntegrateSijk, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ4", kernelToIntegrateSijk, eQ4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemT1", kernelToIntegrateSijkl, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT3", kernelToIntegrateSijkl, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT4", kernelToIntegrateSijkl, eT4, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT5", kernelToIntegrateSijkl, eT5, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT6", kernelToIntegrateSijkl, eT6, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT7", kernelToIntegrateSijkl, eT7, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT8", kernelToIntegrateSijkl, eT8, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL1", kernelToIntegrateSijkl, eTL1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL2", kernelToIntegrateSijkl, eTL2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL3", kernelToIntegrateSijkl, eTL3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL4", kernelToIntegrateSijkl, eTL4, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL5", kernelToIntegrateSijkl, eTL5, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL6", kernelToIntegrateSijkl, eTL6, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL7", kernelToIntegrateSijkl, eTL7, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemTL8", kernelToIntegrateSijkl, eTL8, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ1", kernelToIntegrateSijkl, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ2", kernelToIntegrateSijkl, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ3", kernelToIntegrateSijkl, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ4", kernelToIntegrateSijkl, eQ4, n0,
        problemDriver.getFundamentalSolution());

    IMatrix rSijkCoeffElemT1 = coefficientsMap.get("sijkCoeffElemT1");
    IMatrix rSijkCoeffElemT2 = coefficientsMap.get("sijkCoeffElemT2");
    IMatrix rSijkCoeffElemT3 = coefficientsMap.get("sijkCoeffElemT3");
    IMatrix rSijkCoeffElemT4 = coefficientsMap.get("sijkCoeffElemT4");
    IMatrix rSijkCoeffElemT5 = coefficientsMap.get("sijkCoeffElemT5");
    IMatrix rSijkCoeffElemT6 = coefficientsMap.get("sijkCoeffElemT6");
    IMatrix rSijkCoeffElemT7 = coefficientsMap.get("sijkCoeffElemT7");
    IMatrix rSijkCoeffElemT8 = coefficientsMap.get("sijkCoeffElemT8");

    IMatrix rSijkCoeffElemTL1 = coefficientsMap.get("sijkCoeffElemTL1");
    IMatrix rSijkCoeffElemTL2 = coefficientsMap.get("sijkCoeffElemTL2");
    IMatrix rSijkCoeffElemTL3 = coefficientsMap.get("sijkCoeffElemTL3");
    IMatrix rSijkCoeffElemTL4 = coefficientsMap.get("sijkCoeffElemTL4");
    IMatrix rSijkCoeffElemTL5 = coefficientsMap.get("sijkCoeffElemTL5");
    IMatrix rSijkCoeffElemTL6 = coefficientsMap.get("sijkCoeffElemTL6");
    IMatrix rSijkCoeffElemTL7 = coefficientsMap.get("sijkCoeffElemTL7");
    IMatrix rSijkCoeffElemTL8 = coefficientsMap.get("sijkCoeffElemTL8");

    IMatrix rSijkCoeffElemQ1 = coefficientsMap.get("sijkCoeffElemQ1");
    IMatrix rSijkCoeffElemQ2 = coefficientsMap.get("sijkCoeffElemQ2");
    IMatrix rSijkCoeffElemQ3 = coefficientsMap.get("sijkCoeffElemQ3");
    IMatrix rSijkCoeffElemQ4 = coefficientsMap.get("sijkCoeffElemQ4");

    IMatrix rSijklCoeffElemT1 = coefficientsMap.get("sijklCoeffElemT1");
    IMatrix rSijklCoeffElemT2 = coefficientsMap.get("sijklCoeffElemT2");
    IMatrix rSijklCoeffElemT3 = coefficientsMap.get("sijklCoeffElemT3");
    IMatrix rSijklCoeffElemT4 = coefficientsMap.get("sijklCoeffElemT4");
    IMatrix rSijklCoeffElemT5 = coefficientsMap.get("sijklCoeffElemT5");
    IMatrix rSijklCoeffElemT6 = coefficientsMap.get("sijklCoeffElemT6");
    IMatrix rSijklCoeffElemT7 = coefficientsMap.get("sijklCoeffElemT7");
    IMatrix rSijklCoeffElemT8 = coefficientsMap.get("sijklCoeffElemT8");

    IMatrix rSijklCoeffElemTL1 = coefficientsMap.get("sijklCoeffElemTL1");
    IMatrix rSijklCoeffElemTL2 = coefficientsMap.get("sijklCoeffElemTL2");
    IMatrix rSijklCoeffElemTL3 = coefficientsMap.get("sijklCoeffElemTL3");
    IMatrix rSijklCoeffElemTL4 = coefficientsMap.get("sijklCoeffElemTL4");
    IMatrix rSijklCoeffElemTL5 = coefficientsMap.get("sijklCoeffElemTL5");
    IMatrix rSijklCoeffElemTL6 = coefficientsMap.get("sijklCoeffElemTL6");
    IMatrix rSijklCoeffElemTL7 = coefficientsMap.get("sijklCoeffElemTL7");
    IMatrix rSijklCoeffElemTL8 = coefficientsMap.get("sijklCoeffElemTL8");

    IMatrix rSijklCoeffElemQ1 = coefficientsMap.get("sijklCoeffElemQ1");
    IMatrix rSijklCoeffElemQ2 = coefficientsMap.get("sijklCoeffElemQ2");
    IMatrix rSijklCoeffElemQ3 = coefficientsMap.get("sijklCoeffElemQ3");
    IMatrix rSijklCoeffElemQ4 = coefficientsMap.get("sijklCoeffElemQ4");

    // -------------------------------------------

    IVector uQ = new IVector(rSijkCoeffElemQ1.getNumRow());
    IVector uT = new IVector(rSijkCoeffElemT1.getNumRow());
    IVector uTL = new IVector(rSijkCoeffElemTL1.getNumRow());
    IVector eQ = new IVector(rSijklCoeffElemQ1.getNumRow());
    IVector eT = new IVector(rSijklCoeffElemT1.getNumRow());
    IVector eTL = new IVector(rSijklCoeffElemTL1.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemQ1.getNumCol(); j++) {
        uQ.addElement(i, rSijkCoeffElemQ1.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ2.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ3.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < uT.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemT1.getNumCol(); j++) {
        uT.addElement(i, rSijkCoeffElemT1.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT2.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT3.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT4.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT5.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT6.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT7.getElement(i, j));
        uT.addElement(i, rSijkCoeffElemT8.getElement(i, j));
      }
    }

    for (int i = 0; i < uTL.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemTL1.getNumCol(); j++) {
        uTL.addElement(i, rSijkCoeffElemTL1.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL2.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL3.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL4.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL5.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL6.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL7.getElement(i, j));
        uTL.addElement(i, rSijkCoeffElemTL8.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemQ1.getNumCol(); j++) {
        eQ.addElement(i, rSijklCoeffElemQ1.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ2.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ3.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < eT.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemT1.getNumCol(); j++) {
        eT.addElement(i, rSijklCoeffElemT1.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT2.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT3.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT4.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT5.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT6.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT7.getElement(i, j));
        eT.addElement(i, rSijklCoeffElemT8.getElement(i, j));
      }
    }

    for (int i = 0; i < eTL.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemTL1.getNumCol(); j++) {
        eTL.addElement(i, rSijklCoeffElemTL1.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL2.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL3.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL4.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL5.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL6.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL7.getElement(i, j));
        eTL.addElement(i, rSijklCoeffElemTL8.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== REGULAR INTEGRATIONS (TRIANGULAR MESH REFINED) TEST ===" + "\n");
      System.out.print("\n\n" + "(Regular) uQ (Linear) =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Regular) uT (Const)  =" + "\t");
      printVector(uT, print1);
      System.out.print("\n\n" + "(Regular) uT (Linear) =" + "\t");
      printVector(uTL, print1);
      System.out.print("\n\n" + "(Regular) eQ (Linear) =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "(Regular) eT (Const)  =" + "\t");
      printVector(eT, print1);
      System.out.print("\n\n" + "(Regular) eT (Linear) =" + "\t");
      printVector(eTL, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TC MAX DIFF =" + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(uQ, uTL);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TL MAX DIFF =" + "\t" + exp.format(pe1) + " %");
      double e2 = getMaxErrorTwoVectors(uTL, uT);
      double pe2 = 100.0 * e2;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' TL x TC MAX DIFF =" + "\t" + exp.format(pe2) + " %");
      double e3 = getMaxErrorTwoVectors(eQ, eT);
      double pe3 = 100.0 * e3;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TC MAX DIFF =" + "\t" + exp.format(pe3) + " %");
      double e4 = getMaxErrorTwoVectors(eQ, eTL);
      double pe4 = 100.0 * e4;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TL MAX DIFF =" + "\t" + exp.format(pe4) + " %");
      double e5 = getMaxErrorTwoVectors(eT, eTL);
      double pe5 = 100.0 * e5;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' TL x TC MAX DIFF =" + "\t" + exp.format(pe5) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-8, print2);
    compareTwoVectors(eQ, eT, 1e-8, print2);
    compareTwoVectors(uQ, uTL, 1e-8, print2);
    compareTwoVectors(eQ, eTL, 1e-8, print2);
    compareTwoVectors(uTL, uT, 1e-8, print2);
    compareTwoVectors(eTL, eT, 1e-8, print2);
  }

  /** */
  public void testRegularIntegrations3() {

    BemNode n0 = new BemNode(new IPoint3d(9.0, 300.0));
    n0.setLabel("CP");
    n0.setInternal(true);
    model.add(n0);
    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(50.0, 20.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(35.0, 80.0));
    n3.setLabel("N3");
    model.add(n3);

    BemElement eT = new BemConstantElement();
    eT.setLabel("eT1");
    eT.addNode(n1);
    eT.addNode(n2);
    eT.addNode(n3);
    model.add(eT);

    eT.setShape(model.getShape("BT1"));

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

    BemIntegrator reg = new BemRegularIntegrator();
    BemIntegrator nearW = new NearWeakly2DSemiAnalyticalTellesCe();

    reg.integrate(coefficientsMap, "sijkCoeffElemT", kernelToIntegrateSijk, eT, n0,
        problemDriver.getFundamentalSolution());
    IMatrix rSijkCoeffElemT = coefficientsMap.get("sijkCoeffElemT");

    IMatrix nearWT = nearW.integrate(FundamentalSolution.R, eT, n0, problemDriver.getFundamentalSolution());

    // -------------------------------------------

    IVector uTReg = new IVector(rSijkCoeffElemT.getNumRow());

    for (int i = 0; i < uTReg.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemT.getNumCol(); j++) {
        uTReg.addElement(i, rSijkCoeffElemT.getElement(i, j));
      }
    }

    IVector uTNear = new IVector(nearWT.getNumRow());

    for (int i = 0; i < uTNear.getSize(); i++) {
      for (int j = 0; j < nearWT.getNumCol(); j++) {
        uTNear.addElement(i, nearWT.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== REGULAR vs NEAR WEAKLY TEST ===" + "\n");
      System.out.print("\n\n" + "(Regular) uT =" + "\t");
      printVector(uTReg, print1);
      System.out.print("\n\n" + "(Near W.) uT =" + "\t");
      printVector(uTNear, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uTReg, uTNear);
      double pe = 100.0 * e;
      System.out
          .print("\n\n" + "*** REG vs NEAR WEAKLY INTEG 'DISPL' MAX DIFF =" + "\t" + exp.format(pe) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uTReg, uTNear, 1e-8, print2);
  }

  /** */
  public void testRegularIntegrations4() {

    BemNode n0 = new BemNode(new IPoint3d(60.0, 40.0));
    n0.setLabel("CP");
    n0.setInternal(true);
    model.add(n0);
    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(50.0, 80.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 80.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(20.0, 30.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(50.0, 30.0));
    n5.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0));
    n5.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(20.0, 80.0));
    n5.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(10.0, 30.0));
    n5.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemConstantElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n5);
    model.add(eT1);
    BemElement eT2 = new BemConstantElement();
    eT2.setLabel("eT2");
    eT2.addNode(n2);
    eT2.addNode(n3);
    eT2.addNode(n5);
    model.add(eT2);
    BemElement eT3 = new BemConstantElement();
    eT3.setLabel("eT3");
    eT3.addNode(n3);
    eT3.addNode(n4);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemConstantElement();
    eT4.setLabel("eT4");
    eT4.addNode(n4);
    eT4.addNode(n1);
    eT4.addNode(n5);
    model.add(eT4);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n7);
    eQ1.addNode(n5);
    eQ1.addNode(n9);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n7);
    eQ2.addNode(n2);
    eQ2.addNode(n6);
    eQ2.addNode(n5);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n6);
    eQ3.addNode(n3);
    eQ3.addNode(n8);
    eQ3.addNode(n5);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n5);
    eQ4.addNode(n8);
    eQ4.addNode(n4);
    eQ4.addNode(n9);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT1"));
    eT2.setShape(model.getShape("BT1"));
    eT3.setShape(model.getShape("BT1"));
    eT4.setShape(model.getShape("BT1"));
    eQ1.setShape(model.getShape("BQ4"));
    eQ2.setShape(model.getShape("BQ4"));
    eQ3.setShape(model.getShape("BQ4"));
    eQ4.setShape(model.getShape("BQ4"));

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
    BemIntegrator nearW = new NearWeakly2DSemiAnalyticalTellesCe();
    BemIntegrator nearS = new NearStrongly2DSemiAnalyticalTellesCe();

    rTQ.integrate(coefficientsMap, "sijkCoeffElemT1", kernelToIntegrateSijk, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT3", kernelToIntegrateSijk, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemT4", kernelToIntegrateSijk, eT4, n0,
        problemDriver.getFundamentalSolution());

    IMatrix nearWT1 = nearW.integrate(FundamentalSolution.R, eT1, n0, problemDriver.getFundamentalSolution());
    IMatrix nearWT2 = nearW.integrate(FundamentalSolution.R, eT2, n0, problemDriver.getFundamentalSolution());
    IMatrix nearWT3 = nearW.integrate(FundamentalSolution.R, eT3, n0, problemDriver.getFundamentalSolution());
    IMatrix nearWT4 = nearW.integrate(FundamentalSolution.R, eT4, n0, problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ1", kernelToIntegrateSijk, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ2", kernelToIntegrateSijk, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ3", kernelToIntegrateSijk, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ4", kernelToIntegrateSijk, eQ4, n0,
        problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemT1", kernelToIntegrateSijkl, eT1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT3", kernelToIntegrateSijkl, eT3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemT4", kernelToIntegrateSijkl, eT4, n0,
        problemDriver.getFundamentalSolution());

    IMatrix nearST1 = nearS.integrate(FundamentalSolution.VE, eT1, n0, problemDriver.getFundamentalSolution());
    IMatrix nearST2 = nearS.integrate(FundamentalSolution.VE, eT2, n0, problemDriver.getFundamentalSolution());
    IMatrix nearST3 = nearS.integrate(FundamentalSolution.VE, eT3, n0, problemDriver.getFundamentalSolution());
    IMatrix nearST4 = nearS.integrate(FundamentalSolution.VE, eT4, n0, problemDriver.getFundamentalSolution());

    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ1", kernelToIntegrateSijkl, eQ1, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ2", kernelToIntegrateSijkl, eQ2, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ3", kernelToIntegrateSijkl, eQ3, n0,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ4", kernelToIntegrateSijkl, eQ4, n0,
        problemDriver.getFundamentalSolution());

    IMatrix rSijkCoeffElemT1 = coefficientsMap.get("sijkCoeffElemT1");
    IMatrix rSijkCoeffElemT2 = coefficientsMap.get("sijkCoeffElemT2");
    IMatrix rSijkCoeffElemT3 = coefficientsMap.get("sijkCoeffElemT3");
    IMatrix rSijkCoeffElemT4 = coefficientsMap.get("sijkCoeffElemT4");

    IMatrix rSijkCoeffElemQ1 = coefficientsMap.get("sijkCoeffElemQ1");
    IMatrix rSijkCoeffElemQ2 = coefficientsMap.get("sijkCoeffElemQ2");
    IMatrix rSijkCoeffElemQ3 = coefficientsMap.get("sijkCoeffElemQ3");
    IMatrix rSijkCoeffElemQ4 = coefficientsMap.get("sijkCoeffElemQ4");

    IMatrix rSijklCoeffElemT1 = coefficientsMap.get("sijklCoeffElemT1");
    IMatrix rSijklCoeffElemT2 = coefficientsMap.get("sijklCoeffElemT2");
    IMatrix rSijklCoeffElemT3 = coefficientsMap.get("sijklCoeffElemT3");
    IMatrix rSijklCoeffElemT4 = coefficientsMap.get("sijklCoeffElemT4");

    IMatrix rSijklCoeffElemQ1 = coefficientsMap.get("sijklCoeffElemQ1");
    IMatrix rSijklCoeffElemQ2 = coefficientsMap.get("sijklCoeffElemQ2");
    IMatrix rSijklCoeffElemQ3 = coefficientsMap.get("sijklCoeffElemQ3");
    IMatrix rSijklCoeffElemQ4 = coefficientsMap.get("sijklCoeffElemQ4");

    // -------------------------------------------

    IVector uQ = new IVector(rSijkCoeffElemQ1.getNumRow());
    IVector uTReg = new IVector(rSijkCoeffElemT1.getNumRow());
    IVector uTNear = new IVector(nearWT1.getNumRow());
    IVector eQ = new IVector(rSijklCoeffElemQ1.getNumRow());
    IVector eTReg = new IVector(rSijklCoeffElemT1.getNumRow());
    IVector eTNear = new IVector(nearST1.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemQ1.getNumCol(); j++) {
        uQ.addElement(i, rSijkCoeffElemQ1.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ2.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ3.getElement(i, j));
        uQ.addElement(i, rSijkCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < uTReg.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemT1.getNumCol(); j++) {
        uTReg.addElement(i, rSijkCoeffElemT1.getElement(i, j));
        uTReg.addElement(i, rSijkCoeffElemT2.getElement(i, j));
        uTReg.addElement(i, rSijkCoeffElemT3.getElement(i, j));
        uTReg.addElement(i, rSijkCoeffElemT4.getElement(i, j));
      }
    }

    for (int i = 0; i < uTNear.getSize(); i++) {
      for (int j = 0; j < nearWT1.getNumCol(); j++) {
        uTNear.addElement(i, nearWT1.getElement(i, j));
        uTNear.addElement(i, nearWT2.getElement(i, j));
        uTNear.addElement(i, nearWT3.getElement(i, j));
        uTNear.addElement(i, nearWT4.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemQ1.getNumCol(); j++) {
        eQ.addElement(i, rSijklCoeffElemQ1.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ2.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ3.getElement(i, j));
        eQ.addElement(i, rSijklCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < eTReg.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemT1.getNumCol(); j++) {
        eTReg.addElement(i, rSijklCoeffElemT1.getElement(i, j));
        eTReg.addElement(i, rSijklCoeffElemT2.getElement(i, j));
        eTReg.addElement(i, rSijklCoeffElemT3.getElement(i, j));
        eTReg.addElement(i, rSijklCoeffElemT4.getElement(i, j));
      }
    }

    for (int i = 0; i < eTNear.getSize(); i++) {
      for (int j = 0; j < nearST1.getNumCol(); j++) {
        eTNear.addElement(i, nearST1.getElement(i, j));
        eTNear.addElement(i, nearST2.getElement(i, j));
        eTNear.addElement(i, nearST3.getElement(i, j));
        eTNear.addElement(i, nearST4.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== REGULAR vs NEAR SEMI-ANALYTICAL COMPLETE INTEGRATIONS TEST ===" + "\n");
      System.out.print("\n\n" + "(Regular) uQ =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Regular) uT =" + "\t");
      printVector(uTReg, print1);
      System.out.print("\n\n" + "(Near W.) uT =" + "\t");
      printVector(uTNear, print1);
      System.out.print("\n\n" + "(Regular) eQ =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "(Regular) eT =" + "\t");
      printVector(eTReg, print1);
      System.out.print("\n\n" + "(Near S.) eT =" + "\t");
      printVector(eTNear, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uTReg);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TReg MAX DIFF =" + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(uQ, uTNear);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' QL x TNear MAX DIFF =" + "\t" + exp.format(pe1) + " %");
      double e2 = getMaxErrorTwoVectors(uTNear, uTReg);
      double pe2 = 100.0 * e2;
      System.out.print("\n\n" + "*** REG INTEG 'DISPL' TNear x TReg MAX DIFF =" + "\t" + exp.format(pe2) + " %");
      double e3 = getMaxErrorTwoVectors(eQ, eTReg);
      double pe3 = 100.0 * e3;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TReg MAX DIFF =" + "\t" + exp.format(pe3) + " %");
      double e4 = getMaxErrorTwoVectors(eQ, eTNear);
      double pe4 = 100.0 * e4;
      System.out.print("\n\n" + "*** REG INTEG 'STRAIN' QL x TNear MAX DIFF =" + "\t" + exp.format(pe4) + " %");
      double e5 = getMaxErrorTwoVectors(eTReg, eTNear);
      double pe5 = 100.0 * e5;
      System.out
          .print("\n\n" + "*** REG INTEG 'STRAIN' TNear x TReg MAX DIFF =" + "\t" + exp.format(pe5) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uTReg, 1e-8, print2);
    compareTwoVectors(eQ, eTReg, 1e-8, print2);
    compareTwoVectors(uQ, uTNear, 1e-8, print2);
    compareTwoVectors(eQ, eTNear, 1e-8, print2);
    compareTwoVectors(uTNear, uTReg, 1e-8, print2);
    compareTwoVectors(eTNear, eTReg, 1e-8, print2);
  }

  /** */
  public void testSingularIntegrations() {

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(50.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(50.0, 80.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 80.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(20.0, 30.0));
    n5.setLabel("N5");
    model.add(n5); // Singular Point
    BemNode n6 = new BemNode(new IPoint3d(50.0, 30.0));
    n5.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(20.0, 10.0));
    n5.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(20.0, 80.0));
    n5.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(10.0, 30.0));
    n5.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemConstantElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n5);
    model.add(eT1);
    BemElement eT2 = new BemConstantElement();
    eT2.setLabel("eT2");
    eT2.addNode(n2);
    eT2.addNode(n3);
    eT2.addNode(n5);
    model.add(eT2);
    BemElement eT3 = new BemConstantElement();
    eT3.setLabel("eT3");
    eT3.addNode(n3);
    eT3.addNode(n4);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemConstantElement();
    eT4.setLabel("eT4");
    eT4.addNode(n4);
    eT4.addNode(n1);
    eT4.addNode(n5);
    model.add(eT4);

    BemElement eTL1 = new BemElement();
    eTL1.setLabel("eTL1");
    eTL1.addNode(n1);
    eTL1.addNode(n2);
    eTL1.addNode(n5);
    model.add(eTL1);
    BemElement eTL2 = new BemElement();
    eTL2.setLabel("eTL2");
    eTL2.addNode(n2);
    eTL2.addNode(n3);
    eTL2.addNode(n5);
    model.add(eTL2);
    BemElement eTL3 = new BemElement();
    eTL3.setLabel("eTL3");
    eTL3.addNode(n3);
    eTL3.addNode(n4);
    eTL3.addNode(n5);
    model.add(eTL3);
    BemElement eTL4 = new BemElement();
    eTL4.setLabel("eTL4");
    eTL4.addNode(n4);
    eTL4.addNode(n1);
    eTL4.addNode(n5);
    model.add(eTL4);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n7);
    eQ1.addNode(n5);
    eQ1.addNode(n9);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n7);
    eQ2.addNode(n2);
    eQ2.addNode(n6);
    eQ2.addNode(n5);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n6);
    eQ3.addNode(n3);
    eQ3.addNode(n8);
    eQ3.addNode(n5);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n5);
    eQ4.addNode(n8);
    eQ4.addNode(n4);
    eQ4.addNode(n9);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT1"));
    eT2.setShape(model.getShape("BT1"));
    eT3.setShape(model.getShape("BT1"));
    eT4.setShape(model.getShape("BT1"));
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

    IMatrix mwT1 = wTConst.integrate(FundamentalSolution.R, eT1, n5, problemDriver.getFundamentalSolution());
    IMatrix mwT2 = wTConst.integrate(FundamentalSolution.R, eT2, n5, problemDriver.getFundamentalSolution());
    IMatrix mwT3 = wTConst.integrate(FundamentalSolution.R, eT3, n5, problemDriver.getFundamentalSolution());
    IMatrix mwT4 = wTConst.integrate(FundamentalSolution.R, eT4, n5, problemDriver.getFundamentalSolution());

    IMatrix mwTL1 = wTLinear.integrate(FundamentalSolution.R, eTL1, n5, problemDriver.getFundamentalSolution());
    IMatrix mwTL2 = wTLinear.integrate(FundamentalSolution.R, eTL2, n5, problemDriver.getFundamentalSolution());
    IMatrix mwTL3 = wTLinear.integrate(FundamentalSolution.R, eTL3, n5, problemDriver.getFundamentalSolution());
    IMatrix mwTL4 = wTLinear.integrate(FundamentalSolution.R, eTL4, n5, problemDriver.getFundamentalSolution());

    IMatrix mwQL1 = wQLinear.integrate(FundamentalSolution.R, eQ1, n5, problemDriver.getFundamentalSolution());
    IMatrix mwQL2 = wQLinear.integrate(FundamentalSolution.R, eQ2, n5, problemDriver.getFundamentalSolution());
    IMatrix mwQL3 = wQLinear.integrate(FundamentalSolution.R, eQ3, n5, problemDriver.getFundamentalSolution());
    IMatrix mwQL4 = wQLinear.integrate(FundamentalSolution.R, eQ4, n5, problemDriver.getFundamentalSolution());

    IMatrix msT1 = sTConst.integrate(FundamentalSolution.VE, eT1, n5, problemDriver.getFundamentalSolution());
    IMatrix msT2 = sTConst.integrate(FundamentalSolution.VE, eT2, n5, problemDriver.getFundamentalSolution());
    IMatrix msT3 = sTConst.integrate(FundamentalSolution.VE, eT3, n5, problemDriver.getFundamentalSolution());
    IMatrix msT4 = sTConst.integrate(FundamentalSolution.VE, eT4, n5, problemDriver.getFundamentalSolution());

    IMatrix msTL1 = sTLinear.integrate(FundamentalSolution.VE, eTL1, n5, problemDriver.getFundamentalSolution());
    IMatrix msTL2 = sTLinear.integrate(FundamentalSolution.VE, eTL2, n5, problemDriver.getFundamentalSolution());
    IMatrix msTL3 = sTLinear.integrate(FundamentalSolution.VE, eTL3, n5, problemDriver.getFundamentalSolution());
    IMatrix msTL4 = sTLinear.integrate(FundamentalSolution.VE, eTL4, n5, problemDriver.getFundamentalSolution());

    IMatrix msQL1 = sQLinear.integrate(FundamentalSolution.VE, eQ1, n5, problemDriver.getFundamentalSolution());
    IMatrix msQL2 = sQLinear.integrate(FundamentalSolution.VE, eQ2, n5, problemDriver.getFundamentalSolution());
    IMatrix msQL3 = sQLinear.integrate(FundamentalSolution.VE, eQ3, n5, problemDriver.getFundamentalSolution());
    IMatrix msQL4 = sQLinear.integrate(FundamentalSolution.VE, eQ4, n5, problemDriver.getFundamentalSolution());

    // -------------------------------------------

    IVector uT = new IVector(mwT1.getNumRow());
    IVector uTL = new IVector(mwTL1.getNumRow());
    IVector uQ = new IVector(mwQL1.getNumRow());
    IVector eT = new IVector(msT1.getNumRow());
    IVector eTL = new IVector(msTL1.getNumRow());
    IVector eQ = new IVector(msQL1.getNumRow());

    for (int i = 0; i < uT.getSize(); i++) {
      for (int j = 0; j < mwT1.getNumCol(); j++) {
        uT.addElement(i, mwT1.getElement(i, j));
        uT.addElement(i, mwT2.getElement(i, j));
        uT.addElement(i, mwT3.getElement(i, j));
        uT.addElement(i, mwT4.getElement(i, j));
      }
    }

    for (int i = 0; i < uTL.getSize(); i++) {
      for (int j = 0; j < mwTL1.getNumCol(); j++) {
        uTL.addElement(i, mwTL1.getElement(i, j));
        uTL.addElement(i, mwTL2.getElement(i, j));
        uTL.addElement(i, mwTL3.getElement(i, j));
        uTL.addElement(i, mwTL4.getElement(i, j));
      }
    }

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < mwQL1.getNumCol(); j++) {
        uQ.addElement(i, mwQL1.getElement(i, j));
        uQ.addElement(i, mwQL2.getElement(i, j));
        uQ.addElement(i, mwQL3.getElement(i, j));
        uQ.addElement(i, mwQL4.getElement(i, j));
      }
    }

    for (int i = 0; i < eT.getSize(); i++) {
      for (int j = 0; j < msT1.getNumCol(); j++) {
        eT.addElement(i, msT1.getElement(i, j));
        eT.addElement(i, msT2.getElement(i, j));
        eT.addElement(i, msT3.getElement(i, j));
        eT.addElement(i, msT4.getElement(i, j));
      }
    }

    for (int i = 0; i < eTL.getSize(); i++) {
      for (int j = 0; j < msTL1.getNumCol(); j++) {
        eTL.addElement(i, msTL1.getElement(i, j));
        eTL.addElement(i, msTL2.getElement(i, j));
        eTL.addElement(i, msTL3.getElement(i, j));
        eTL.addElement(i, msTL4.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < msQL1.getNumCol(); j++) {
        eQ.addElement(i, msQL1.getElement(i, j));
        eQ.addElement(i, msQL2.getElement(i, j));
        eQ.addElement(i, msQL3.getElement(i, j));
        eQ.addElement(i, msQL4.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== SINGULAR (CORNER) INTEGRATIONS TEST ===" + "\n");
      System.out.print("\n\n" + "(Sing corner) uQ (Linear) =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Sing corner) uT (Const)  =" + "\t");
      printVector(uT, print1);
      System.out.print("\n\n" + "(Sing corner) uT (Linear) =" + "\t");
      printVector(uTL, print1);
      System.out.print("\n\n" + "(Sing corner) eQ (Linear) =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "(Sing corner) eT (Const)  =" + "\t");
      printVector(eT, print1);
      System.out.print("\n\n" + "(Sing corner) eT (Linear) =" + "\t");
      printVector(eTL, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** SING CORNER 'DISPL' QL x TC MAX DIFF =" + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(uQ, uTL);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** SING CORNER 'DISPL' QL x TL MAX DIFF =" + "\t" + exp.format(pe1) + " %");
      double e2 = getMaxErrorTwoVectors(uTL, uT);
      double pe2 = 100.0 * e2;
      System.out.print("\n\n" + "*** SING CORNER 'DISPL' TL x TC MAX DIFF =" + "\t" + exp.format(pe2) + " %");
      double e3 = getMaxErrorTwoVectors(eQ, eT);
      double pe3 = 100.0 * e3;
      System.out.print("\n\n" + "*** SING CORNER 'STRAIN' QL x TC MAX DIFF =" + "\t" + exp.format(pe3) + " %");
      double e4 = getMaxErrorTwoVectors(eQ, eTL);
      double pe4 = 100.0 * e4;
      System.out.print("\n\n" + "*** SING CORNER 'STRAIN' QL x TL MAX DIFF =" + "\t" + exp.format(pe4) + " %");
      double e5 = getMaxErrorTwoVectors(eTL, eT);
      double pe5 = 100.0 * e5;
      System.out.print("\n\n" + "*** SING CORNER 'STRAIN' TL x TC MAX DIFF =" + "\t" + exp.format(pe5) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-8, print2);
    compareTwoVectors(eQ, eT, 1e-8, print2);
    compareTwoVectors(uQ, uTL, 1e-8, print2);
    compareTwoVectors(eQ, eTL, 1e-8, print2);
    compareTwoVectors(uTL, uT, 1e-8, print2);
    compareTwoVectors(eTL, eT, 1e-8, print2);
  }

  /** */
  public void testSingularIntegrations2() {

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(102.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(102.0, 90.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 90.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(50.0, 60.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(54.0, 80.0));
    n6.setLabel("N6");
    model.add(n6); // Singular point
    BemNode n7 = new BemNode(new IPoint3d(54.0, 10.0));
    n7.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(102.0, 80.0));
    n8.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(54.0, 90.0));
    n9.setLabel("N9");
    model.add(n9);
    BemNode n10 = new BemNode(new IPoint3d(10.0, 80.0));
    n10.setLabel("N10");
    model.add(n10);

    BemElement eT1 = new BemConstantElement();
    eT1.setLabel("eT1");
    eT1.addNode(n4);
    eT1.addNode(n5);
    eT1.addNode(n3);
    model.add(eT1); // Triangular Element with singular point
    BemElement eT2 = new BemConstantElement();
    eT2.setLabel("eT2");
    eT2.addNode(n4);
    eT2.addNode(n1);
    eT2.addNode(n5);
    model.add(eT2);
    BemElement eT3 = new BemConstantElement();
    eT3.setLabel("eT3");
    eT3.addNode(n1);
    eT3.addNode(n2);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemConstantElement();
    eT4.setLabel("eT4");
    eT4.addNode(n2);
    eT4.addNode(n3);
    eT4.addNode(n5);
    model.add(eT4);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n6);
    eQ1.addNode(n8);
    eQ1.addNode(n3);
    eQ1.addNode(n9);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n10);
    eQ2.addNode(n6);
    eQ2.addNode(n9);
    eQ2.addNode(n4);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n10);
    eQ3.addNode(n1);
    eQ3.addNode(n7);
    eQ3.addNode(n6);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n6);
    eQ4.addNode(n7);
    eQ4.addNode(n2);
    eQ4.addNode(n8);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT1"));
    eT2.setShape(model.getShape("BT1"));
    eT3.setShape(model.getShape("BT1"));
    eT4.setShape(model.getShape("BT1"));
    eQ1.setShape(model.getShape("BQ4"));
    eQ2.setShape(model.getShape("BQ4"));
    eQ3.setShape(model.getShape("BQ4"));
    eQ4.setShape(model.getShape("BQ4"));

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

    BemIntegrator wTConst = new Weakly2DSemiAnalyticalConstElem();
    BemIntegrator wQLinear = new Weakly2D3DLachatWatson();

    BemIntegrator sTConst = new Strongly2DSemiAnalyticalConstElem();
    BemIntegrator sQLinear = new Strongly2D3DGaoDavies();

    BemIntegrator nearW = new NearWeakly2DSemiAnalyticalTellesCe();
    BemIntegrator nearS = new NearStrongly2DSemiAnalyticalTellesCe();

    BemIntegrator reg = new BemRegularIntegrator();

    IMatrix mwT1 = wTConst.integrate(FundamentalSolution.R, eT1, n6, problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, n6,
        problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijkCoeffElemT3", kernelToIntegrateSijk, eT3, n6,
        problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijkCoeffElemT4", kernelToIntegrateSijk, eT4, n6,
        problemDriver.getFundamentalSolution());
    IMatrix mwT2 = coefficientsMap.get("sijkCoeffElemT2");
    IMatrix mwT3 = coefficientsMap.get("sijkCoeffElemT3");
    IMatrix mwT4 = coefficientsMap.get("sijkCoeffElemT4");

    IMatrix mwQL1 = wQLinear.integrate(FundamentalSolution.R, eQ1, n6, problemDriver.getFundamentalSolution());
    IMatrix mwQL2 = wQLinear.integrate(FundamentalSolution.R, eQ2, n6, problemDriver.getFundamentalSolution());
    IMatrix mwQL3 = wQLinear.integrate(FundamentalSolution.R, eQ3, n6, problemDriver.getFundamentalSolution());
    IMatrix mwQL4 = wQLinear.integrate(FundamentalSolution.R, eQ4, n6, problemDriver.getFundamentalSolution());

    IMatrix mNearWT2 = nearW.integrate(FundamentalSolution.R, eT2, n6, problemDriver.getFundamentalSolution());
    IMatrix mNearWT3 = nearW.integrate(FundamentalSolution.R, eT3, n6, problemDriver.getFundamentalSolution());
    IMatrix mNearWT4 = nearW.integrate(FundamentalSolution.R, eT4, n6, problemDriver.getFundamentalSolution());

    IMatrix msT1 = sTConst.integrate(FundamentalSolution.VE, eT1, n6, problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, n6,
        problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijklCoeffElemT3", kernelToIntegrateSijkl, eT3, n6,
        problemDriver.getFundamentalSolution());
    reg.integrate(coefficientsMap, "sijklCoeffElemT4", kernelToIntegrateSijkl, eT4, n6,
        problemDriver.getFundamentalSolution());
    IMatrix msT2 = coefficientsMap.get("sijklCoeffElemT2");
    IMatrix msT3 = coefficientsMap.get("sijklCoeffElemT3");
    IMatrix msT4 = coefficientsMap.get("sijklCoeffElemT4");

    IMatrix msQL1 = sQLinear.integrate(FundamentalSolution.VE, eQ1, n6, problemDriver.getFundamentalSolution());
    IMatrix msQL2 = sQLinear.integrate(FundamentalSolution.VE, eQ2, n6, problemDriver.getFundamentalSolution());
    IMatrix msQL3 = sQLinear.integrate(FundamentalSolution.VE, eQ3, n6, problemDriver.getFundamentalSolution());
    IMatrix msQL4 = sQLinear.integrate(FundamentalSolution.VE, eQ4, n6, problemDriver.getFundamentalSolution());

    IMatrix mNearST2 = nearS.integrate(FundamentalSolution.VE, eT2, n6, problemDriver.getFundamentalSolution());
    IMatrix mNearST3 = nearS.integrate(FundamentalSolution.VE, eT3, n6, problemDriver.getFundamentalSolution());
    IMatrix mNearST4 = nearS.integrate(FundamentalSolution.VE, eT4, n6, problemDriver.getFundamentalSolution());

    // -------------------------------------------

    IVector uTReg = new IVector(mwT1.getNumRow());
    IVector uTNear = new IVector(mwT1.getNumRow());
    IVector uQ = new IVector(mwQL1.getNumRow());
    IVector eTReg = new IVector(msT1.getNumRow());
    IVector eTNear = new IVector(msT1.getNumRow());
    IVector eQ = new IVector(msQL1.getNumRow());

    for (int i = 0; i < uTReg.getSize(); i++) {
      for (int j = 0; j < mwT1.getNumCol(); j++) {
        uTReg.addElement(i, mwT1.getElement(i, j));
        uTReg.addElement(i, mwT2.getElement(i, j));
        uTReg.addElement(i, mwT3.getElement(i, j));
        uTReg.addElement(i, mwT4.getElement(i, j));
      }
    }

    for (int i = 0; i < uTNear.getSize(); i++) {
      for (int j = 0; j < mwT1.getNumCol(); j++) {
        uTNear.addElement(i, mwT1.getElement(i, j));
        uTNear.addElement(i, mNearWT2.getElement(i, j));
        uTNear.addElement(i, mNearWT3.getElement(i, j));
        uTNear.addElement(i, mNearWT4.getElement(i, j));
      }
    }

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < mwQL1.getNumCol(); j++) {
        uQ.addElement(i, mwQL1.getElement(i, j));
        uQ.addElement(i, mwQL2.getElement(i, j));
        uQ.addElement(i, mwQL3.getElement(i, j));
        uQ.addElement(i, mwQL4.getElement(i, j));
      }
    }

    for (int i = 0; i < eTReg.getSize(); i++) {
      for (int j = 0; j < msT1.getNumCol(); j++) {
        eTReg.addElement(i, msT1.getElement(i, j));
        eTReg.addElement(i, msT2.getElement(i, j));
        eTReg.addElement(i, msT3.getElement(i, j));
        eTReg.addElement(i, msT4.getElement(i, j));
      }
    }

    for (int i = 0; i < eTNear.getSize(); i++) {
      for (int j = 0; j < msT1.getNumCol(); j++) {
        eTNear.addElement(i, msT1.getElement(i, j));
        eTNear.addElement(i, mNearST2.getElement(i, j));
        eTNear.addElement(i, mNearST3.getElement(i, j));
        eTNear.addElement(i, mNearST4.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < msQL1.getNumCol(); j++) {
        eQ.addElement(i, msQL1.getElement(i, j));
        eQ.addElement(i, msQL2.getElement(i, j));
        eQ.addElement(i, msQL3.getElement(i, j));
        eQ.addElement(i, msQL4.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "=== SINGULAR (INTERNAL CP) INTEGRATIONS TEST ===" + "\n");
      System.out.print("\n\n" + "uQ (Linear - CP on corners) =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "uT (Const - Reg. integrat.)  =" + "\t");
      printVector(uTReg, print1);
      System.out.print("\n\n" + "uT (Const - Near W. integ.)  =" + "\t");
      printVector(uTNear, print1);
      System.out.print("\n\n" + "eQ (Linear - CP on corners) =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "eT (Const - Reg. integrat.)  =" + "\t");
      printVector(eTReg, print1);
      System.out.print("\n\n" + "eT (Const - Near S. integ.)  =" + "\t");
      printVector(eTNear, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uTReg);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** SING INTERNAL 'DISPL' QL x TCReg MAX DIFF =    " + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(uQ, uTNear);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** SING INTERNAL 'DISPL' QL x TCNear MAX DIFF =   " + "\t" + exp.format(pe1) + " %");
      double e2 = getMaxErrorTwoVectors(uTReg, uTNear);
      double pe2 = 100.0 * e2;
      System.out.print("\n\n" + "*** SING INTERNAL 'DISPL' TCReg x TCNear MAX DIFF =" + "\t" + exp.format(pe2) + " %");
      double e3 = getMaxErrorTwoVectors(eQ, eTReg);
      double pe3 = 100.0 * e3;
      System.out.print("\n\n" + "*** SING INTERNAL 'STRAIN' QL x TCReg MAX DIFF =   " + "\t" + exp.format(pe3) + " %");
      double e4 = getMaxErrorTwoVectors(eQ, eTNear);
      double pe4 = 100.0 * e4;
      System.out.print("\n\n" + "*** SING INTERNAL 'STRAIN' QL x TCNear MAX DIFF =  " + "\t" + exp.format(pe4) + " %");
      double e5 = getMaxErrorTwoVectors(eTReg, eTNear);
      double pe5 = 100.0 * e5;
      System.out.print(
          "\n\n" + "*** SING INTERNAL 'STRAIN' TCReg x TCNear MAX DIFF =" + "\t" + exp.format(pe5) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uTReg, 1e-8, print2);
    compareTwoVectors(uQ, uTNear, 1e-8, print2);
    compareTwoVectors(eQ, eTReg, 1e-8, print2);
    compareTwoVectors(eQ, eTNear, 1e-8, print2);

  }

  /**
   * Verify two matrices with an error margin.
   * 
   * @param m1 Matrix 1 (reference).
   * @param m2 Matrix 2.
   * @param e precision [unit].
   * @param print display on console, true or false.
   */
  public void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {
    TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
    TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        double d1 = m1.getElement(i, j);
        double d2 = m2.getElement(i, j);
        if (print) {
          DecimalFormat exp = new DecimalFormat("0.00000E00");
          if (Math.abs(d1) > 1e-10) {
            System.out.print("\n" + exp.format(Math.abs((d2 - d1) / d1)) + "\t");
          } else {
            System.out.print(exp.format(0) + "\t");
          }
        }
        if (Math.abs(d1) > 1e-10) {
          TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e);
        } else {
          TestCase.assertEquals("error", 0.0, d2, 1e-10);
        }
      }
    }
  }

  /**
   * Verify two vectors with an error margin.
   * 
   * @param v1 Vector 1 (reference).
   * @param v2 Vector 2.
   * @param e precision [unit].
   * @param print display on console, true or false.
   */
  public void compareTwoVectors(IVector v1, IVector v2, double e, boolean print) {
    TestCase.assertEquals("error", v1.getSize(), v2.getSize());
    for (int i = 0; i < v1.getSize(); i++) {
      double d1 = v1.getElement(i);
      double d2 = v2.getElement(i);
      if (print) {
        DecimalFormat exp = new DecimalFormat("0.00000E00");
        if (Math.abs(d1) > 1e-10) {
          System.out.print("\n" + exp.format(Math.abs((d2 - d1) / d1)) + "\t");
        } else {
          System.out.print(exp.format(0) + "\t");
        }
      }
      if (Math.abs(d1) > 1e-10) {
        TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e);
      } else {
        TestCase.assertEquals("error", 0.0, d2, 1e-10);
      }
    }
  }

  /**
   * Check the maximum error between the correspondent entries of two matrices.
   * 
   * @param m1 Matrix 1 (reference).
   * @param m2 Matrix 2.
   * @return maximum error.
   */
  public double getMaxErrorTwoMatrices(IMatrix m1, IMatrix m2) {
    TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
    TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
    double e = 0.0;
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        double d1 = m1.getElement(i, j);
        double d2 = m2.getElement(i, j);
        double aux = Math.abs((d2 - d1) / d1);
        if (aux > e) {
          e = aux;
        }
      }
    }
    return e;
  }

  /**
   * Check the maximum error between the correspondent entries of two vectors.
   * 
   * @param v1 Vector 1 (reference).
   * @param v2 Vector 2.
   * @return maximum error.
   */
  public double getMaxErrorTwoVectors(IVector v1, IVector v2) {
    TestCase.assertEquals("error", v1.getSize(), v2.getSize());
    double e = 0.0;
    for (int i = 0; i < v1.getSize(); i++) {
      double d1 = v1.getElement(i);
      double d2 = v2.getElement(i);
      double aux = Math.abs((d2 - d1) / d1);
      if (aux > e) {
        e = aux;
      }
    }
    return e;
  }

  /**
   * Print a matrix in console.
   * 
   * @param m Matrix.
   * @param print display on console, true or false.
   */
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

  /**
   * Print a vector in console.
   * 
   * @param v Vector.
   * @param print display on console, true or false.
   */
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
