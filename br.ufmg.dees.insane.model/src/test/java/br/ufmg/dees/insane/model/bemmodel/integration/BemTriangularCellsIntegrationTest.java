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
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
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
 * @since May 2013
 */
@Ignore
public class BemTriangularCellsIntegrationTest extends TestCase {

  private BemModel model = new BemModel();
  private BemProblemDriver problemDriver = new BemProblemDriver();
  private FundamentalSolution fs = new Kelvin2DPlaneStress();

  private AnalysisModel am = new BemPlaneStress();
  private Material mat = new LinearElasticIsotropic();
  private ConstitutiveModel cm = new LinearElasticConstModel();

  private boolean print1 = false;
  private boolean print2 = false;

  /**  */
  @Override
  public void setUp() {

    problemDriver.setFundamentalSolution(fs);

    mat.setMaterialValues(Material.ELASTICITY, 100.0);
    mat.setMaterialValues(Material.POISSON, 0.2);

    Shape shapeBT3 = new BT3();
    Shape shapeBQ4 = new BQ4();

    model.add(mat);
    model.add(cm);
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

  /**  */
  public void testWeakly1() {

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(30.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(30.0, 30.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(0.0, 30.0));
    n4.setLabel("N4");
    model.add(n4);

    BemElement eT1 = new BemElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n3);
    model.add(eT1);
    BemElement eT2 = new BemElement();
    eT2.setLabel("eT2");
    eT2.addNode(n3);
    eT2.addNode(n4);
    eT2.addNode(n1);
    model.add(eT2);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n2);
    eQ1.addNode(n3);
    eQ1.addNode(n4);
    model.add(eQ1);

    eT1.setShape(model.getShape("BT3"));
    eT2.setShape(model.getShape("BT3"));
    eQ1.setShape(model.getShape("BQ4"));

    // -------------------------------------------

    initModel();

    // -------------------------------------------

    BemIntegrator wT1 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT2 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wQ = new Weakly2D3DLachatWatson();

    IMatrix wCoeffElemT1 = wT1.integrate(FundamentalSolution.R, eT1, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT2 = wT2.integrate(FundamentalSolution.R, eT2, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemQ = wQ.integrate(FundamentalSolution.R, eQ1, n1, problemDriver.getFundamentalSolution());

    IMatrix wCoeffElemT = new IMatrix(wCoeffElemQ.getNumRow(), wCoeffElemQ.getNumCol());

    wCoeffElemT.add(wCoeffElemT1.getMatrix(0, 0, 2, 3), 0, 0);
    wCoeffElemT.add(wCoeffElemT2.getMatrix(0, 6, 2, 9), 0, 0);
    wCoeffElemT.add(wCoeffElemT1.getMatrix(0, 3, 2, 6), 0, 3);
    wCoeffElemT.add(wCoeffElemT1.getMatrix(0, 6, 2, 9), 0, 6);
    wCoeffElemT.add(wCoeffElemT2.getMatrix(0, 0, 2, 3), 0, 6);
    wCoeffElemT.add(wCoeffElemT2.getMatrix(0, 3, 2, 6), 0, 9);

    // -------------------------------------------

    IVector uQ = new IVector(wCoeffElemQ.getNumRow());
    IVector uT = new IVector(wCoeffElemT.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < wCoeffElemQ.getNumCol(); j++) {
        uQ.addElement(i, wCoeffElemQ.getElement(i, j));
      }
    }

    for (int i = 0; i < uT.getSize(); i++) {
      for (int j = 0; j < wCoeffElemT.getNumCol(); j++) {
        uT.addElement(i, wCoeffElemT.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print2) {
      System.out.print("\n\n" + "wCoeffElemT1 =" + "\n");
      printMatrix(wCoeffElemT1, print2);
      System.out.print("\n\n" + "wCoeffElemT2 =" + "\n");
      printMatrix(wCoeffElemT2, print2);
      System.out.print("\n\n" + "wCoeffElemT =" + "\n");
      printMatrix(wCoeffElemT, print2);
      System.out.print("\n\n" + "wCoeffElemQ =" + "\n");
      printMatrix(wCoeffElemQ, print2);
    }

    if (print1) {
      System.out.print("\n\n" + "(Weakly 1) uQ =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Weakly 1) uT =" + "\t");
      printVector(uT, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** WEAKLY 1 INTEG MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-5, print2);

  }

  /** */
  public void testWeakly2() {

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(30.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(30.0, 30.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 30.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(0.0, 30.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(0.0, 10.0));
    n6.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(0.0, 0.0));
    n7.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(10.0, 0.0));
    n8.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(30.0, 0.0));
    n9.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n3);
    model.add(eT1);
    BemElement eT2 = new BemElement();
    eT2.setLabel("eT2");
    eT2.addNode(n3);
    eT2.addNode(n4);
    eT2.addNode(n1);
    model.add(eT2);
    BemElement eT3 = new BemElement();
    eT3.setLabel("eT3");
    eT3.addNode(n1);
    eT3.addNode(n4);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemElement();
    eT4.setLabel("eT4");
    eT4.addNode(n1);
    eT4.addNode(n5);
    eT4.addNode(n6);
    model.add(eT4);
    BemElement eT5 = new BemElement();
    eT5.setLabel("eT5");
    eT5.addNode(n6);
    eT5.addNode(n7);
    eT5.addNode(n1);
    model.add(eT5);
    BemElement eT6 = new BemElement();
    eT6.setLabel("eT6");
    eT6.addNode(n7);
    eT6.addNode(n8);
    eT6.addNode(n1);
    model.add(eT6);
    BemElement eT7 = new BemElement();
    eT7.setLabel("eT7");
    eT7.addNode(n1);
    eT7.addNode(n9);
    eT7.addNode(n8);
    model.add(eT7);
    BemElement eT8 = new BemElement();
    eT8.setLabel("eT8");
    eT8.addNode(n9);
    eT8.addNode(n2);
    eT8.addNode(n1);
    model.add(eT8);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n2);
    eQ1.addNode(n3);
    eQ1.addNode(n4);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n1);
    eQ2.addNode(n4);
    eQ2.addNode(n5);
    eQ2.addNode(n6);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n1);
    eQ3.addNode(n6);
    eQ3.addNode(n7);
    eQ3.addNode(n8);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n1);
    eQ4.addNode(n8);
    eQ4.addNode(n9);
    eQ4.addNode(n2);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT3"));
    eT2.setShape(model.getShape("BT3"));
    eT3.setShape(model.getShape("BT3"));
    eT4.setShape(model.getShape("BT3"));
    eT5.setShape(model.getShape("BT3"));
    eT6.setShape(model.getShape("BT3"));
    eT7.setShape(model.getShape("BT3"));
    eT8.setShape(model.getShape("BT3"));
    eQ1.setShape(model.getShape("BQ4"));
    eQ2.setShape(model.getShape("BQ4"));
    eQ3.setShape(model.getShape("BQ4"));
    eQ4.setShape(model.getShape("BQ4"));

    // -------------------------------------------

    initModel();

    // -------------------------------------------

    BemIntegrator wT1 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT2 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT3 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT4 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT5 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT6 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT7 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wT8 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator wQ1 = new Weakly2D3DLachatWatson();
    BemIntegrator wQ2 = new Weakly2D3DLachatWatson();
    BemIntegrator wQ3 = new Weakly2D3DLachatWatson();
    BemIntegrator wQ4 = new Weakly2D3DLachatWatson();

    IMatrix wCoeffElemT1 = wT1.integrate(FundamentalSolution.R, eT1, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT2 = wT2.integrate(FundamentalSolution.R, eT2, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT3 = wT3.integrate(FundamentalSolution.R, eT3, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT4 = wT4.integrate(FundamentalSolution.R, eT4, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT5 = wT5.integrate(FundamentalSolution.R, eT5, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT6 = wT6.integrate(FundamentalSolution.R, eT6, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT7 = wT7.integrate(FundamentalSolution.R, eT7, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemT8 = wT8.integrate(FundamentalSolution.R, eT8, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemQ1 = wQ1.integrate(FundamentalSolution.R, eQ1, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemQ2 = wQ2.integrate(FundamentalSolution.R, eQ2, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemQ3 = wQ3.integrate(FundamentalSolution.R, eQ3, n1, problemDriver.getFundamentalSolution());
    IMatrix wCoeffElemQ4 = wQ4.integrate(FundamentalSolution.R, eQ4, n1, problemDriver.getFundamentalSolution());

    // -------------------------------------------

    IVector uQ1 = new IVector(wCoeffElemQ1.getNumRow());
    IVector uQ2 = new IVector(wCoeffElemQ2.getNumRow());
    IVector uQ3 = new IVector(wCoeffElemQ3.getNumRow());
    IVector uQ4 = new IVector(wCoeffElemQ4.getNumRow());

    IVector uT12 = new IVector(wCoeffElemT1.getNumRow());
    IVector uT34 = new IVector(wCoeffElemT3.getNumRow());
    IVector uT56 = new IVector(wCoeffElemT5.getNumRow());
    IVector uT78 = new IVector(wCoeffElemT7.getNumRow());

    for (int i = 0; i < uQ1.getSize(); i++) {
      for (int j = 0; j < wCoeffElemQ1.getNumCol(); j++) {
        uQ1.addElement(i, wCoeffElemQ1.getElement(i, j));
        uQ2.addElement(i, wCoeffElemQ2.getElement(i, j));
        uQ3.addElement(i, wCoeffElemQ3.getElement(i, j));
        uQ4.addElement(i, wCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < uT12.getSize(); i++) {
      for (int j = 0; j < wCoeffElemT1.getNumCol(); j++) {
        uT12.addElement(i, wCoeffElemT1.getElement(i, j));
        uT12.addElement(i, wCoeffElemT2.getElement(i, j));
        uT34.addElement(i, wCoeffElemT3.getElement(i, j));
        uT34.addElement(i, wCoeffElemT4.getElement(i, j));
        uT56.addElement(i, wCoeffElemT5.getElement(i, j));
        uT56.addElement(i, wCoeffElemT6.getElement(i, j));
        uT78.addElement(i, wCoeffElemT7.getElement(i, j));
        uT78.addElement(i, wCoeffElemT8.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print2) {
      System.out.print("\n\n" + "(Weakly 2) uQ1 =" + "\t");
      printVector(uQ1, print1);
      System.out.print("\n\n" + "(Weakly 2) uT12 =" + "\t");
      printVector(uT12, print1);
      System.out.print("\n\n" + "(Weakly 2) uQ2 =" + "\t");
      printVector(uQ2, print1);
      System.out.print("\n\n" + "(Weakly 2) uT34 =" + "\t");
      printVector(uT34, print1);
      System.out.print("\n\n" + "(Weakly 2) uQ3 =" + "\t");
      printVector(uQ3, print1);
      System.out.print("\n\n" + "(Weakly 2) uT56 =" + "\t");
      printVector(uT56, print1);
      System.out.print("\n\n" + "(Weakly 2) uQ4 =" + "\t");
      printVector(uQ4, print1);
      System.out.print("\n\n" + "(Weakly 2) uT78 =" + "\t");
      printVector(uT78, print1);
    }

    // -------------------------------------------

    if (print2) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e1 = getMaxErrorTwoVectors(uQ1, uT12);
      double pe1 = 100.0 * e1;
      System.out
          .print("\n\n" + "*** WEAKLY 2 INTEG MAX DIFFERENCE OF QUAD 1 =" + "\t" + exp.format(pe1) + " %" + "\n\n");
      double e2 = getMaxErrorTwoVectors(uQ2, uT34);
      double pe2 = 100.0 * e2;
      System.out
          .print("\n\n" + "*** WEAKLY 2 INTEG MAX DIFFERENCE OF QUAD 2 =" + "\t" + exp.format(pe2) + " %" + "\n\n");
      double e3 = getMaxErrorTwoVectors(uQ3, uT56);
      double pe3 = 100.0 * e3;
      System.out
          .print("\n\n" + "*** WEAKLY 2 INTEG MAX DIFFERENCE OF QUAD 3 =" + "\t" + exp.format(pe3) + " %" + "\n\n");
      double e4 = getMaxErrorTwoVectors(uQ4, uT78);
      double pe4 = 100.0 * e4;
      System.out
          .print("\n\n" + "*** WEAKLY 2 INTEG MAX DIFFERENCE OF QUAD 4 =" + "\t" + exp.format(pe4) + " %" + "\n\n");
    }

    // -------------------------------------------

    IVector uQ = new IVector(wCoeffElemQ1.getNumRow());
    IVector uT = new IVector(wCoeffElemT1.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < wCoeffElemQ1.getNumCol(); j++) {
        uQ.addElement(i, wCoeffElemQ1.getElement(i, j));
        uQ.addElement(i, wCoeffElemQ2.getElement(i, j));
        uQ.addElement(i, wCoeffElemQ3.getElement(i, j));
        uQ.addElement(i, wCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < uT.getSize(); i++) {
      for (int j = 0; j < wCoeffElemT1.getNumCol(); j++) {
        uT.addElement(i, wCoeffElemT1.getElement(i, j));
        uT.addElement(i, wCoeffElemT2.getElement(i, j));
        uT.addElement(i, wCoeffElemT3.getElement(i, j));
        uT.addElement(i, wCoeffElemT4.getElement(i, j));
        uT.addElement(i, wCoeffElemT5.getElement(i, j));
        uT.addElement(i, wCoeffElemT6.getElement(i, j));
        uT.addElement(i, wCoeffElemT7.getElement(i, j));
        uT.addElement(i, wCoeffElemT8.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "(Weakly 2) uQ =" + "\t");
      printVector(uQ, print1);
      System.out.print("\n\n" + "(Weakly 2) uT =" + "\t");
      printVector(uT, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** WEAKLY 2 INTEG MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-5, print2);
  }

  /** */
  public void testStrongly() {

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(30.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(30.0, 30.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 30.0));
    n4.setLabel("N4");
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(0.0, 30.0));
    n5.setLabel("N5");
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(0.0, 10.0));
    n6.setLabel("N6");
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(0.0, 0.0));
    n7.setLabel("N7");
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(10.0, 0.0));
    n8.setLabel("N8");
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(30.0, 0.0));
    n9.setLabel("N9");
    model.add(n9);

    BemElement eT1 = new BemElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n3);
    model.add(eT1);
    BemElement eT2 = new BemElement();
    eT2.setLabel("eT2");
    eT2.addNode(n3);
    eT2.addNode(n4);
    eT2.addNode(n1);
    model.add(eT2);
    BemElement eT3 = new BemElement();
    eT3.setLabel("eT3");
    eT3.addNode(n1);
    eT3.addNode(n4);
    eT3.addNode(n5);
    model.add(eT3);
    BemElement eT4 = new BemElement();
    eT4.setLabel("eT4");
    eT4.addNode(n1);
    eT4.addNode(n5);
    eT4.addNode(n6);
    model.add(eT4);
    BemElement eT5 = new BemElement();
    eT5.setLabel("eT5");
    eT5.addNode(n6);
    eT5.addNode(n7);
    eT5.addNode(n1);
    model.add(eT5);
    BemElement eT6 = new BemElement();
    eT6.setLabel("eT6");
    eT6.addNode(n7);
    eT6.addNode(n8);
    eT6.addNode(n1);
    model.add(eT6);
    BemElement eT7 = new BemElement();
    eT7.setLabel("eT7");
    eT7.addNode(n8);
    eT7.addNode(n9);
    eT7.addNode(n1);
    model.add(eT7);
    BemElement eT8 = new BemElement();
    eT8.setLabel("eT8");
    eT8.addNode(n9);
    eT8.addNode(n2);
    eT8.addNode(n1);
    model.add(eT8);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n2);
    eQ1.addNode(n3);
    eQ1.addNode(n4);
    model.add(eQ1);
    BemElement eQ2 = new BemElement();
    eQ2.setLabel("eQ2");
    eQ2.addNode(n1);
    eQ2.addNode(n4);
    eQ2.addNode(n5);
    eQ2.addNode(n6);
    model.add(eQ2);
    BemElement eQ3 = new BemElement();
    eQ3.setLabel("eQ3");
    eQ3.addNode(n1);
    eQ3.addNode(n6);
    eQ3.addNode(n7);
    eQ3.addNode(n8);
    model.add(eQ3);
    BemElement eQ4 = new BemElement();
    eQ4.setLabel("eQ4");
    eQ4.addNode(n1);
    eQ4.addNode(n8);
    eQ4.addNode(n9);
    eQ4.addNode(n2);
    model.add(eQ4);

    eT1.setShape(model.getShape("BT3"));
    eT2.setShape(model.getShape("BT3"));
    eT3.setShape(model.getShape("BT3"));
    eT4.setShape(model.getShape("BT3"));
    eT5.setShape(model.getShape("BT3"));
    eT6.setShape(model.getShape("BT3"));
    eT7.setShape(model.getShape("BT3"));
    eT8.setShape(model.getShape("BT3"));
    eQ1.setShape(model.getShape("BQ4"));
    eQ2.setShape(model.getShape("BQ4"));
    eQ3.setShape(model.getShape("BQ4"));
    eQ4.setShape(model.getShape("BQ4"));

    // -------------------------------------------

    initModel();

    // -------------------------------------------

    BemIntegrator sT1 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT2 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT3 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT4 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT5 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT6 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT7 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sT8 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator sQ1 = new Strongly2D3DGaoDavies();
    BemIntegrator sQ2 = new Strongly2D3DGaoDavies();
    BemIntegrator sQ3 = new Strongly2D3DGaoDavies();
    BemIntegrator sQ4 = new Strongly2D3DGaoDavies();

    IMatrix sCoeffElemT1 = sT1.integrate(FundamentalSolution.VE, eT1, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT2 = sT2.integrate(FundamentalSolution.VE, eT2, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT3 = sT3.integrate(FundamentalSolution.VE, eT3, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT4 = sT4.integrate(FundamentalSolution.VE, eT4, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT5 = sT5.integrate(FundamentalSolution.VE, eT5, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT6 = sT6.integrate(FundamentalSolution.VE, eT6, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT7 = sT7.integrate(FundamentalSolution.VE, eT7, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemT8 = sT8.integrate(FundamentalSolution.VE, eT8, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemQ1 = sQ1.integrate(FundamentalSolution.VE, eQ1, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemQ2 = sQ2.integrate(FundamentalSolution.VE, eQ2, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemQ3 = sQ3.integrate(FundamentalSolution.VE, eQ3, n1, problemDriver.getFundamentalSolution());
    IMatrix sCoeffElemQ4 = sQ4.integrate(FundamentalSolution.VE, eQ4, n1, problemDriver.getFundamentalSolution());

    // -------------------------------------------

    IVector eQ = new IVector(sCoeffElemQ1.getNumRow());
    IVector eT = new IVector(sCoeffElemT1.getNumRow());

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < sCoeffElemQ1.getNumCol(); j++) {
        eQ.addElement(i, sCoeffElemQ1.getElement(i, j));
        eQ.addElement(i, sCoeffElemQ2.getElement(i, j));
        eQ.addElement(i, sCoeffElemQ3.getElement(i, j));
        eQ.addElement(i, sCoeffElemQ4.getElement(i, j));
      }
    }

    for (int i = 0; i < eT.getSize(); i++) {
      for (int j = 0; j < sCoeffElemT1.getNumCol(); j++) {
        eT.addElement(i, sCoeffElemT1.getElement(i, j));
        eT.addElement(i, sCoeffElemT2.getElement(i, j));
        eT.addElement(i, sCoeffElemT3.getElement(i, j));
        eT.addElement(i, sCoeffElemT4.getElement(i, j));
        eT.addElement(i, sCoeffElemT5.getElement(i, j));
        eT.addElement(i, sCoeffElemT6.getElement(i, j));
        eT.addElement(i, sCoeffElemT7.getElement(i, j));
        eT.addElement(i, sCoeffElemT8.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print1) {
      System.out.print("\n\n" + "(Strongly) eQ =" + "\t");
      printVector(eQ, print1);
      System.out.print("\n\n" + "(Strongly) eT =" + "\t");
      printVector(eT, print1);
    }

    // -------------------------------------------

    if (print1) {
      DecimalFormat exp = new DecimalFormat("0.00000");
      double e = getMaxErrorTwoVectors(eQ, eT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** STRONGLY INTEG MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(eQ, eT, 1e-5, print2);
  }

  /** */
  public void testRegular() {

    BemNode cp1 = new BemNode(new IPoint3d(0.0, 0.0));
    cp1.init(am, mat, cm);

    BemNode n1 = new BemNode(new IPoint3d(10.0, 10.0));
    n1.setLabel("N1");
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(30.0, 10.0));
    n2.setLabel("N2");
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(30.0, 30.0));
    n3.setLabel("N3");
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(10.0, 30.0));
    n4.setLabel("N4");
    model.add(n4);

    BemElement eT1 = new BemElement();
    eT1.setLabel("eT1");
    eT1.addNode(n1);
    eT1.addNode(n2);
    eT1.addNode(n3);
    model.add(eT1);
    BemElement eT2 = new BemElement();
    eT2.setLabel("eT2");
    eT2.addNode(n3);
    eT2.addNode(n4);
    eT2.addNode(n1);
    model.add(eT2);

    BemElement eQ1 = new BemElement();
    eQ1.setLabel("eQ1");
    eQ1.addNode(n1);
    eQ1.addNode(n2);
    eQ1.addNode(n3);
    eQ1.addNode(n4);
    model.add(eQ1);

    eT1.setShape(model.getShape("BT3"));
    eT2.setShape(model.getShape("BT3"));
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
    BemIntegrator rTT = new BemRegularTriangularElementsIntegrator();

    rTT.integrate(coefficientsMap, "sijkCoeffElemT1", kernelToIntegrateSijk, eT1, cp1,
        problemDriver.getFundamentalSolution());
    rTT.integrate(coefficientsMap, "sijkCoeffElemT2", kernelToIntegrateSijk, eT2, cp1,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijkCoeffElemQ", kernelToIntegrateSijk, eQ1, cp1,
        problemDriver.getFundamentalSolution());
    rTT.integrate(coefficientsMap, "sijklCoeffElemT1", kernelToIntegrateSijkl, eT1, cp1,
        problemDriver.getFundamentalSolution());
    rTT.integrate(coefficientsMap, "sijklCoeffElemT2", kernelToIntegrateSijkl, eT2, cp1,
        problemDriver.getFundamentalSolution());
    rTQ.integrate(coefficientsMap, "sijklCoeffElemQ", kernelToIntegrateSijkl, eQ1, cp1,
        problemDriver.getFundamentalSolution());

    IMatrix rSijkCoeffElemT1 = coefficientsMap.get("sijkCoeffElemT1");
    IMatrix rSijkCoeffElemT2 = coefficientsMap.get("sijkCoeffElemT2");
    IMatrix rSijkCoeffElemQ = coefficientsMap.get("sijkCoeffElemQ");

    IMatrix rSijklCoeffElemT1 = coefficientsMap.get("sijklCoeffElemT1");
    IMatrix rSijklCoeffElemT2 = coefficientsMap.get("sijklCoeffElemT2");
    IMatrix rSijklCoeffElemQ = coefficientsMap.get("sijklCoeffElemQ");

    IMatrix rSijkCoeffElemT = new IMatrix(rSijkCoeffElemQ.getNumRow(), rSijkCoeffElemQ.getNumCol());

    rSijkCoeffElemT.add(rSijkCoeffElemT1.getMatrix(0, 0, 2, 3), 0, 0);
    rSijkCoeffElemT.add(rSijkCoeffElemT2.getMatrix(0, 6, 2, 9), 0, 0);
    rSijkCoeffElemT.add(rSijkCoeffElemT1.getMatrix(0, 3, 2, 6), 0, 3);
    rSijkCoeffElemT.add(rSijkCoeffElemT1.getMatrix(0, 6, 2, 9), 0, 6);
    rSijkCoeffElemT.add(rSijkCoeffElemT2.getMatrix(0, 0, 2, 3), 0, 6);
    rSijkCoeffElemT.add(rSijkCoeffElemT2.getMatrix(0, 3, 2, 6), 0, 9);

    IMatrix rSijklCoeffElemT = new IMatrix(rSijklCoeffElemQ.getNumRow(), rSijklCoeffElemQ.getNumCol());

    rSijklCoeffElemT.add(rSijklCoeffElemT1.getMatrix(0, 0, 3, 3), 0, 0);
    rSijklCoeffElemT.add(rSijklCoeffElemT2.getMatrix(0, 6, 3, 9), 0, 0);
    rSijklCoeffElemT.add(rSijklCoeffElemT1.getMatrix(0, 3, 3, 6), 0, 3);
    rSijklCoeffElemT.add(rSijklCoeffElemT1.getMatrix(0, 6, 3, 9), 0, 6);
    rSijklCoeffElemT.add(rSijklCoeffElemT2.getMatrix(0, 0, 3, 3), 0, 6);
    rSijklCoeffElemT.add(rSijklCoeffElemT2.getMatrix(0, 3, 3, 6), 0, 9);

    // -------------------------------------------

    IVector uQ = new IVector(rSijkCoeffElemQ.getNumRow());
    IVector uT = new IVector(rSijkCoeffElemT.getNumRow());
    IVector eQ = new IVector(rSijklCoeffElemQ.getNumRow());
    IVector eT = new IVector(rSijklCoeffElemT.getNumRow());

    for (int i = 0; i < uQ.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemQ.getNumCol(); j++) {
        uQ.addElement(i, rSijkCoeffElemQ.getElement(i, j));
      }
    }

    for (int i = 0; i < uT.getSize(); i++) {
      for (int j = 0; j < rSijkCoeffElemT.getNumCol(); j++) {
        uT.addElement(i, rSijkCoeffElemT.getElement(i, j));
      }
    }

    for (int i = 0; i < eQ.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemQ.getNumCol(); j++) {
        eQ.addElement(i, rSijklCoeffElemQ.getElement(i, j));
      }
    }

    for (int i = 0; i < eT.getSize(); i++) {
      for (int j = 0; j < rSijklCoeffElemT.getNumCol(); j++) {
        eT.addElement(i, rSijklCoeffElemT.getElement(i, j));
      }
    }

    // -------------------------------------------

    if (print2) {
      System.out.print("\n\n" + "rSijkCoeffElemT1 =" + "\n");
      printMatrix(rSijkCoeffElemT1, print2);
      System.out.print("\n\n" + "rSijkCoeffElemT2 =" + "\n");
      printMatrix(rSijkCoeffElemT2, print2);
      System.out.print("\n\n" + "rSijkCoeffElemT =" + "\n");
      printMatrix(rSijkCoeffElemT, print2);
      System.out.print("\n\n" + "rSijkCoeffElemQ =" + "\n");
      printMatrix(rSijkCoeffElemQ, print2);
      System.out.print("\n\n" + "rSijklCoeffElemT1 =" + "\n");
      printMatrix(rSijklCoeffElemT1, print2);
      System.out.print("\n\n" + "rSijklCoeffElemT2 =" + "\n");
      printMatrix(rSijklCoeffElemT2, print2);
      System.out.print("\n\n" + "rSijklCoeffElemT =" + "\n");
      printMatrix(rSijklCoeffElemT, print2);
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
      double e = getMaxErrorTwoVectors(uQ, uT);
      double pe = 100.0 * e;
      System.out.print("\n\n" + "*** REG INTEG Sijk MAX DIFFERENCE =" + "\t" + exp.format(pe) + " %");
      double e1 = getMaxErrorTwoVectors(eQ, eT);
      double pe1 = 100.0 * e1;
      System.out.print("\n\n" + "*** REG INTEG Sijkl MAX DIFFERENCE =" + "\t" + exp.format(pe1) + " %" + "\n\n");
    }

    // -------------------------------------------

    compareTwoVectors(uQ, uT, 1e-4, print2);
    compareTwoVectors(eQ, eT, 1e-3, print2);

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
