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
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStrain;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import junit.framework.TestCase;

/**
 * A test of the equivalence of integrations.
 * @since September 2012
 */
public class Bem2DEquivalenceTest extends TestCase {

  private BemModel model = new BemModel();
  private BemProblemDriver problemDriver = new BemProblemDriver();
  private FundamentalSolution fs = new Kelvin2DPlaneStrain();

  private AnalysisModel am = new BemPlaneStrain();
  private Material mat = new LinearElasticIsotropic();
  private ConstitutiveModel cm = new LinearElasticConstModel();

  private boolean print = false;

  @Override
  public void setUp() {

    problemDriver.setFundamentalSolution(fs);
    problemDriver.setFirstBie(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);
    problemDriver.setSecondBie(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL, BemProblemDriver.CLASSICAL);

    mat.setMaterialValues(Material.ELASTICITY, 26710.3);
    mat.setMaterialValues(Material.POISSON, 0.245);

    Shape shapeL2 = new BL2();
    Shape shapeL3 = new BL3();
    Shape shapeQ1 = new BQ1();
    Shape shapeQ4 = new BQ4();
    Shape shapeQ8 = new BQ8();
    Shape shapeT3 = new BT3();
    Shape shapeT1 = new BT1();

    model.add(mat);
    model.add(cm);
    model.add(shapeL2);
    model.add(shapeL3);
    model.add(shapeQ1);
    model.add(shapeQ4);
    model.add(shapeQ8);
    model.add(shapeT3);
    model.add(shapeT1);
    model.setGlobalAnalysisModel(am);
    model.setProblemDriver(problemDriver);

  }

  /**
   * This test creates two continuous one dimensional elements, one with linear (2 nodes) and the other with quadratic
   * (3 nodes) approximation, and compare their regular integration with two analogous, but arbitrarily discontinuous,
   * elements.
   */
  public void testEquivalence1() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, +1.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+2.5, +3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+0.5, +2.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);

    BemNode cp1 = new BemNode(new IPoint3d(-9.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, -3.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    cp2.init(am, mat, cm);

    BemElement eLc = new BemElement();
    eLc.setLabel("eLC");
    model.add(eLc);
    eLc.setShape(model.getShape("BL2"));
    BemElement eLd = new BemElement();
    eLd.setLabel("eLD");
    model.add(eLd);
    eLd.setShape(model.getShape("BL2"));
    eLc.addNode(nc1);
    eLd.addNode(nc1);
    eLc.addNode(nc2);
    eLd.addNode(nc2);

    BemElement eQc = new BemElement();
    eQc.setLabel("eQC");
    model.add(eQc);
    eQc.setShape(model.getShape("BL3"));
    BemElement eQd = new BemElement();
    eQd.setLabel("eQD");
    model.add(eQd);
    eQd.setShape(model.getShape("BL3"));
    eQc.addNode(nc1);
    eQd.addNode(nc1);
    eQc.addNode(nc2);
    eQd.addNode(nc2);
    eQc.addNode(nc3);
    eQd.addNode(nc3);

    eLd.setElementValues(BemElement.LAMBDA, new double[] { 0.62, 0.13 });
    eQd.setElementValues(BemElement.LAMBDA, new double[] { 0.98, 0.83 });

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.T, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLC1", kernel, eLc, cp1, fs);
    regular.integrate(coefficientsMap, "ieLC2", kernel, eLc, cp2, fs);
    regular.integrate(coefficientsMap, "ieLD1", kernel, eLd, cp1, fs);
    regular.integrate(coefficientsMap, "ieLD2", kernel, eLd, cp2, fs);

    IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
    IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

    compareTwoMatrices(ieLCmat, ieLDmat, 1e-8, print);

    regular.integrate(coefficientsMap, "ieQC1", kernel, eQc, cp1, fs);
    regular.integrate(coefficientsMap, "ieQC2", kernel, eQc, cp2, fs);
    regular.integrate(coefficientsMap, "ieQD1", kernel, eQd, cp1, fs);
    regular.integrate(coefficientsMap, "ieQD2", kernel, eQd, cp2, fs);

    IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
    IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

    compareTwoMatrices(ieQCmat, ieQDmat, 1e-8, print);

  }

  /**
   * This test creates two continuous quadrilateral internal elements, one with linear (4 nodes) and the other with
   * quadratic (8 nodes) approximation, and compare their regular integration with two analogous, but arbitrarily
   * discontinuous, elements.
   */
  public void testEquivalence2() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode nc5 = new BemNode(new IPoint3d(+0.5, -4.0));
    nc5.setLabel("Nc5");
    nc5.setInternal(true);
    model.add(nc5);
    BemNode nc6 = new BemNode(new IPoint3d(+4.0, +0.5));
    nc6.setLabel("Nc6");
    nc6.setInternal(true);
    model.add(nc6);
    BemNode nc7 = new BemNode(new IPoint3d(+0.5, +5.0));
    nc7.setLabel("Nc7");
    nc7.setInternal(true);
    model.add(nc7);
    BemNode nc8 = new BemNode(new IPoint3d(-3.0, +0.5));
    nc8.setLabel("Nc8");
    nc8.setInternal(true);
    model.add(nc8);

    BemNode cp1 = new BemNode(new IPoint3d(-15.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    cp2.init(am, mat, cm);

    BemElement eLc = new BemElement();
    eLc.setLabel("eLC");
    model.add(eLc);
    eLc.setShape(model.getShape("BQ4"));
    BemElement eLd = new BemElement();
    eLd.setLabel("eLD");
    model.add(eLd);
    eLd.setShape(model.getShape("BQ4"));
    eLc.addNode(nc1);
    eLd.addNode(nc1);
    eLc.addNode(nc2);
    eLd.addNode(nc2);
    eLc.addNode(nc3);
    eLd.addNode(nc3);
    eLc.addNode(nc4);
    eLd.addNode(nc4);

    BemElement eQc = new BemElement();
    eQc.setLabel("eQC");
    model.add(eQc);
    eQc.setShape(model.getShape("BQ8"));
    BemElement eQd = new BemElement();
    eQd.setLabel("eQD");
    model.add(eQd);
    eQd.setShape(model.getShape("BQ8"));
    eQc.addNode(nc1);
    eQd.addNode(nc1);
    eQc.addNode(nc2);
    eQd.addNode(nc2);
    eQc.addNode(nc3);
    eQd.addNode(nc3);
    eQc.addNode(nc4);
    eQd.addNode(nc4);
    eQc.addNode(nc5);
    eQd.addNode(nc5);
    eQc.addNode(nc6);
    eQd.addNode(nc6);
    eQc.addNode(nc7);
    eQd.addNode(nc7);
    eQc.addNode(nc8);
    eQd.addNode(nc8);

    eLd.setElementValues(BemElement.LAMBDA, new double[] { 0.41, 0.62, 0.25, 0.13 });
    eQd.setElementValues(BemElement.LAMBDA, new double[] { 0.37, 0.15, 1.0, 0.73 });

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLC1", kernel, eLc, cp1, fs);
    regular.integrate(coefficientsMap, "ieLC2", kernel, eLc, cp2, fs);
    regular.integrate(coefficientsMap, "ieLD1", kernel, eLd, cp1, fs);
    regular.integrate(coefficientsMap, "ieLD2", kernel, eLd, cp2, fs);

    IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
    IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

    compareTwoMatrices(ieLCmat, ieLDmat, 1e-12, print);

    regular.integrate(coefficientsMap, "ieQC1", kernel, eQc, cp1, fs);
    regular.integrate(coefficientsMap, "ieQC2", kernel, eQc, cp2, fs);
    regular.integrate(coefficientsMap, "ieQD1", kernel, eQd, cp1, fs);
    regular.integrate(coefficientsMap, "ieQD2", kernel, eQd, cp2, fs);

    IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
    IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

    compareTwoMatrices(ieQCmat, ieQDmat, 1e-12, print);

  }

  /**
   * This test creates one discontinuous quadrilateral linear internal element, and compare its singular integrations
   * (weak and strong) with two equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence3() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode cp1 = new BemNode(new IPoint3d(-15.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    cp2.init(am, mat, cm);

    BemElement eLa = new BemElement();
    eLa.setLabel("eLa");
    model.add(eLa);
    eLa.setShape(model.getShape("BQ4"));
    BemElement eLb = new BemElement();
    eLb.setLabel("eLb");
    model.add(eLb);
    eLb.setShape(model.getShape("BQ4"));
    BemElement eLc = new BemElement();
    eLc.setLabel("eLc");
    model.add(eLc);
    eLc.setShape(model.getShape("BQ4"));
    eLa.addNode(nc1);
    eLb.addNode(nc1);
    eLc.addNode(nc1);
    eLa.addNode(nc2);
    eLb.addNode(nc1);
    eLc.addNode(nc2);
    eLa.addNode(nc3);
    eLb.addNode(nc3);
    eLc.addNode(nc3);
    eLa.addNode(nc3);
    eLb.addNode(nc4);
    eLc.addNode(nc4);

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLa1", kernel, eLa, cp1, fs);
    regular.integrate(coefficientsMap, "ieLa2", kernel, eLa, cp2, fs);
    regular.integrate(coefficientsMap, "ieLb1", kernel, eLb, cp1, fs);
    regular.integrate(coefficientsMap, "ieLb2", kernel, eLb, cp2, fs);

    IMatrix ieLabmat = coefficientsMap.get("ieLa1").add2(coefficientsMap.get("ieLa2")).add2(coefficientsMap.get("ieLb1")).add2(coefficientsMap.get("ieLb2"));

    regular.integrate(coefficientsMap, "ieLc1", kernel, eLc, cp1, fs);
    regular.integrate(coefficientsMap, "ieLc2", kernel, eLc, cp2, fs);

    IMatrix ieLcmat = coefficientsMap.get("ieLc1").add2(coefficientsMap.get("ieLc2"));

    compareTwoMatrices(ieLabmat, ieLcmat, 1e-10, print);

  }

  /**
   * This test creates one discontinuous quadrilateral linear internal element, and compare its singular integrations
   * (weak and strong) with two equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence4() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-10.0, -10.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+10.0, -10.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+10.0, +10.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-10.0, +10.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode nd6 = new BemNode(new IPoint3d(-4.52, -10.0));
    nd6.setLabel("Nd6");
    nd6.setInternal(true);
    model.add(nd6);
    BemNode nd7 = new BemNode(new IPoint3d(-4.52, +10.0));
    nd7.setLabel("Nd7");
    nd7.setInternal(true);
    model.add(nd7);

    BemNode cp1 = new BemNode(new IPoint3d(-4.52, -10.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    BemNode cp2 = new BemNode(new IPoint3d(-4.52, +10.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    BemNode cpb1 = new BemNode(new IPoint3d(-10.0, -10.0));
    cpb1.setLabel("CPb1");
    cpb1.setInternal(true);
    model.add(cpb1);
    BemNode cpb2 = new BemNode(new IPoint3d(+10.0, -10.0));
    cpb2.setLabel("CPb2");
    cpb2.setInternal(true);
    model.add(cpb2);
    BemNode cpb3 = new BemNode(new IPoint3d(+10.0, +10.0));
    cpb3.setLabel("CPb3");
    cpb3.setInternal(true);
    model.add(cpb3);
    BemNode cpb4 = new BemNode(new IPoint3d(-10.0, +10.0));
    cpb4.setLabel("CPb4");
    cpb4.setInternal(true);
    model.add(cpb4);

    BemElement eLd = new BemElement();
    eLd.setInternal(true);
    eLd.setLabel("eLD");
    model.add(eLd);
    eLd.setShape(model.getShape("BQ4"));
    BemElement eLl = new BemElement();
    eLl.setInternal(true);
    eLl.setLabel("eLL");
    model.add(eLl);
    eLl.setShape(model.getShape("BQ4"));
    BemElement eLr = new BemElement();
    eLr.setInternal(true);
    eLr.setLabel("eLR");
    model.add(eLr);
    eLr.setShape(model.getShape("BQ4"));
    eLd.addNode(nc1);
    eLd.addNode(nc2);
    eLd.addNode(nc3);
    eLd.addNode(nc4);
    eLd.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLl.addNode(nc1);
    eLl.addNode(nd6);
    eLl.addNode(nd7);
    eLl.addNode(nc4);
    eLl.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLr.addNode(nd6);
    eLr.addNode(nc2);
    eLr.addNode(nc3);
    eLr.addNode(nd7);
    eLr.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    eLd.setElementValues(BemElement.LAMBDA, new double[] { 0.452, 1.0, 1.0, 1.0 });

    // Arbitrary PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD.

    double[][] eLDvalues = new double[][] { { 20.0, +50.0, 10.0, 10.0 }, { 10.0, -30.0, 15.0, 10.0 }, { 40.0, -20.0, 18.0, 10.0 }, { 60.0, +10.0, 12.0, 10.0 } };
    setNodalValuesForInternalElementField(eLd, eLDvalues);

    setInternalElementFieldNodalValues(eLl, eLd, new double[][] { { -1.000, -1.0 }, { -0.452, -1.0 }, { -0.452, +1.0 }, { -1.000, +1.0 } });
    setInternalElementFieldNodalValues(eLr, eLd, new double[][] { { -0.452, -1.0 }, { +1.000, -1.0 }, { +1.000, +1.0 }, { -0.452, +1.0 } });

    initModel();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);

    BemElement[] es = new BemElement[] { eLl, eLr };
    
    // These verifications consider the property that if a uniform field is
    // considered, the simple summation of the nodal contributions in both cases
    // must be equal.

    auxTestEquivalenceUniformField(cp1, eLd, es, 1e+9);
    auxTestEquivalenceUniformField(cp2, eLd, es, 1e+9);
    auxTestEquivalenceUniformField(cpb1, eLd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb2, eLd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb3, eLd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb4, eLd, es, 1e-9);

    // These verifications consider the above defined arbitrary field.

    auxTestEquivalenceDeterminedField(cp1, eLd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cp2, eLd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb1, eLd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb2, eLd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb3, eLd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb4, eLd, es, 1e-9);

  }

  /**
   * This test creates one discontinuous quadrilateral linear internal element, and compare its singular integrations
   * (weak and strong) with four equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence5() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-10.0, -10.0));
    nc1.setLabel("nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+10.0, -10.0));
    nc2.setLabel("nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+10.0, +10.0));
    nc3.setLabel("nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-10.0, +10.0));
    nc4.setLabel("nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode nc5 = new BemNode(new IPoint3d(+2.253, -10.));
    nc5.setLabel("nc5");
    nc5.setInternal(true);
    model.add(nc5);
    BemNode nc6 = new BemNode(new IPoint3d(+10., -5.779));
    nc6.setLabel("nc6");
    nc6.setInternal(true);
    model.add(nc6);
    BemNode nc7 = new BemNode(new IPoint3d(+2.253, +10.));
    nc7.setLabel("nc7");
    nc7.setInternal(true);
    model.add(nc7);
    BemNode nc8 = new BemNode(new IPoint3d(-10., -5.779));
    nc8.setLabel("nc8");
    nc8.setInternal(true);
    model.add(nc8);

    BemNode nc9 = new BemNode(new IPoint3d(+2.253, -5.779));
    nc9.setLabel("nc9");
    nc9.setInternal(true);
    model.add(nc9);

    BemNode cp1 = new BemNode(new IPoint3d(+2.253, -5.779));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    BemNode cpb1 = new BemNode(new IPoint3d(-10.0, -10.0));
    cpb1.setLabel("CPb1");
    cpb1.setInternal(true);
    model.add(cpb1);
    BemNode cpb2 = new BemNode(new IPoint3d(+10.0, -10.0));
    cpb2.setLabel("CPb2");
    cpb2.setInternal(true);
    model.add(cpb2);
    BemNode cpb3 = new BemNode(new IPoint3d(+10.0, +10.0));
    cpb3.setLabel("CPb3");
    cpb3.setInternal(true);
    model.add(cpb3);
    BemNode cpb4 = new BemNode(new IPoint3d(-10.0, +10.0));
    cpb4.setLabel("CPb4");
    cpb4.setInternal(true);
    model.add(cpb4);

    BemElement elmd = new BemElement();
    elmd.setInternal(true);
    elmd.setLabel("elmd");
    model.add(elmd);
    elmd.setShape(model.getShape("BQ4"));
    BemElement eLdl = new BemElement();
    eLdl.setInternal(true);
    eLdl.setLabel("eLDL");
    model.add(eLdl);
    eLdl.setShape(model.getShape("BQ4"));
    BemElement eLdr = new BemElement();
    eLdr.setInternal(true);
    eLdr.setLabel("eLDR");
    model.add(eLdr);
    eLdr.setShape(model.getShape("BQ4"));
    BemElement eLur = new BemElement();
    eLur.setInternal(true);
    eLur.setLabel("eLUR");
    model.add(eLur);
    eLur.setShape(model.getShape("BQ4"));
    BemElement eLul = new BemElement();
    eLul.setInternal(true);
    eLul.setLabel("eLUL");
    model.add(eLul);
    eLul.setShape(model.getShape("BQ4"));
    elmd.addNode(nc1);
    elmd.addNode(nc2);
    elmd.addNode(nc3);
    elmd.addNode(nc4);
    elmd.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLdl.addNode(nc1);
    eLdl.addNode(nc5);
    eLdl.addNode(nc9);
    eLdl.addNode(nc8);
    eLdl.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLdr.addNode(nc5);
    eLdr.addNode(nc2);
    eLdr.addNode(nc6);
    eLdr.addNode(nc9);
    eLdr.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLur.addNode(nc9);
    eLur.addNode(nc6);
    eLur.addNode(nc3);
    eLur.addNode(nc7);
    eLur.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLul.addNode(nc8);
    eLul.addNode(nc9);
    eLul.addNode(nc7);
    eLul.addNode(nc4);
    eLul.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    elmd.setElementValues(BemElement.LAMBDA, new double[] { 1.0, 0.2253, 0.5779, 1.0 });

    // Arbitrary PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD.

    double[][] eLDvalues = new double[][] { { 20.0, +50.0, 10.0, 10.0 }, { 10.0, -30.0, 15.0, 10.0 }, { 40.0, -20.0, 18.0, 10.0 }, { 60.0, +10.0, 12.0, 10.0 } };
    setNodalValuesForInternalElementField(elmd, eLDvalues);

    setInternalElementFieldNodalValues(eLdl, elmd, new double[][] { { -1.0000, -1.0000 }, { +0.2253, -1.0000 }, { +0.2253, -0.5779 }, { -1.0000, -0.5779 } });
    setInternalElementFieldNodalValues(eLdr, elmd, new double[][] { { +0.2253, -1.0000 }, { +1.0000, -1.0000 }, { +1.0000, -0.5779 }, { +0.2253, -0.5779 } });
    setInternalElementFieldNodalValues(eLur, elmd, new double[][] { { +0.2253, -0.5779 }, { +1.0000, -0.5779 }, { +1.0000, +1.0000 }, { +0.2253, +1.0000 } });
    setInternalElementFieldNodalValues(eLul, elmd, new double[][] { { -1.0000, -0.5779 }, { +0.2253, -0.5779 }, { +0.2253, +1.0000 }, { -1.0000, +1.0000 } });

    initModel();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(64);

    BemElement[] es = new BemElement[] { eLdl, eLdr, eLur, eLul };
    
    // These verifications consider the property that if a uniform field is
    // considered, the simple summation of the nodal contributions in both cases
    // must be equal.

    auxTestEquivalenceUniformField(cp1, elmd, es, 1e+9);
    auxTestEquivalenceUniformField(cpb1, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb2, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb3, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb4, elmd, es, 1e-9);

    // These verifications consider the above defined arbitrary field.

    auxTestEquivalenceDeterminedField(cp1, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb1, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb2, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb3, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb4, elmd, es, 1e-9);

  }

  /**
   * auxTestEquivalenceUniformField.
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param es A BemElement[].
   * @param tol A double.
   */
  private void auxTestEquivalenceUniformField(BemNode cp, BemElement e, BemElement[] es, double tol) {

    IMatrix eWLdm = new IMatrix(2, 4);
    IMatrix eSLdm = new IMatrix(4, 4);
    IMatrix eWLldm = new IMatrix(2, 4);
    IMatrix eSLldm = new IMatrix(4, 4);

    auxTestDomainWeaklyStronglyIntegration(cp, e, eWLdm, eSLdm);
    for (int i = 0; i < es.length; i++) {
      auxTestDomainWeaklyStronglyIntegration(cp, es[i], eWLldm, eSLldm);
    }

    compareTwoMatrices(eWLdm, eWLldm, tol, print);
    compareTwoMatrices(eSLdm, eSLldm, tol, print);

  }

  /**
   * auxTestEquivalenceDeterminedField.
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param es A BemElement[].
   * @param tol A double.
   */
  private void auxTestEquivalenceDeterminedField(BemNode cp, BemElement e, BemElement[] es, double tol) {

    IVector eWLdv = new IVector(2);
    IVector eSLdv = new IVector(4);
    IVector eWLldv = new IVector(2);
    IVector eSLldv = new IVector(4);

    auxTestDomainWeaklyStronglyIntegration(cp, e, eWLdv, eSLdv);
    for (int i = 0; i < es.length; i++) {
      auxTestDomainWeaklyStronglyIntegration(cp, es[i], eWLldv, eSLldv);
    }

    compareTwoVectors(eWLdv, eWLldv, tol, print);
    compareTwoVectors(eSLdv, eSLldv, tol, print);

  }

  /**
   * auxTestDomainWeaklyStronglyIntegration.
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param m1 A IMatrix.
   * @param m2 A IMatrix.
   */
  private void auxTestDomainWeaklyStronglyIntegration(BemNode cp, BemElement e, IMatrix m1, IMatrix m2) {

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    e.getC(cp, coefficientsMap, BemElement.FIRST_BIE + BemElement.SECOND_BIE);
    addMatrixColumns(m1, coefficientsMap.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL));
    addMatrixColumns(m2, coefficientsMap.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL));

  }

  /**
   * auxTestDomainWeaklyStronglyIntegration.
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param v1 A IVector.
   * @param v2 A IVector.
   */
  private void auxTestDomainWeaklyStronglyIntegration(BemNode cp, BemElement e, IVector v1, IVector v2) {

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    e.getC(cp, coefficientsMap, BemElement.FIRST_BIE + BemElement.SECOND_BIE);
    multipleCoefficientAndFieldValueMatrices(v1, coefficientsMap.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL), getInternalElementFieldNodalValues(e));
    multipleCoefficientAndFieldValueMatrices(v2, coefficientsMap.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL), getInternalElementFieldNodalValues(e));

  }

  /**
   * Sums the sub-matrices of m in the repository matrix res.
   * @param res repository matrix.
   * @param m a matrix.
   */
  private void addMatrixColumns(IMatrix res, IMatrix m) {
    int r = res.getNumRow();
    int c = res.getNumCol();
    for (int i = 0; i < m.getNumCol() / c; i++) {
      res.add(m.getMatrix(0, i * c, r, (i + 1) * c), 0, 0);
    }
  }

  /**
   * multipleCoefficientAndFieldValueMatrices.
   * @param res A IVector.
   * @param m A IMatrix.
   * @param f A IMatrix.
   */
  private void multipleCoefficientAndFieldValueMatrices(IVector res, IMatrix m, IMatrix f) {
    int r = m.getNumRow();
    int c = f.getNumRow();
    int v = f.getNumCol();

    for (int i = 0; i < r; i++) {
      for (int j = 0; j < c; j++) {
        for (int k = 0; k < v; k++) {
          res.addElement(i, m.getElement(i, j * c + k) * f.getElement(j, k));
        }
      }
    }
  }

  /**
   * Evaluates and sets the element internal field nodal values based on an reference internal element. It is used when
   * initializing discontinuous internal elements in order to defined the internal field correct nodal values for the
   * newly created incidences.
   * @param be The element to be changed.
   * @param ref The reference element.
   * @param naturalNodalCoords The natural coordinates of 'be' element incidences using the reference element axes
   *          system of natural coordinates.
   */
  private void setInternalElementFieldNodalValues(BemElement be, BemElement ref, double[][] naturalNodalCoords) {

    double[][] eLRvalues = getInternalElementFieldNodalValues(ref, naturalNodalCoords);
    setNodalValuesForInternalElementField(be, eLRvalues);

  }

  /**
   * Sets the given values as the given element internal field nodal values.
   * @param be The element to be changed.
   * @param nodalValuesToSet The values to be set.
   */
  public void setNodalValuesForInternalElementField(BemElement be, double[][] nodalValuesToSet) {

    assert (be.isInternal());
    assert (nodalValuesToSet.length == be.getIncidence().size());

    for (int i = 0; i < nodalValuesToSet.length; i++) {

      be.getIncidence().get(i).getElementNodeValues().put(be.getFieldLabel(), new DoublePointValues());

      for (int j = 0; j < nodalValuesToSet[0].length; j++) {

        be.getIncidence().get(i).getElementNodeValues(be.getFieldLabel()).addPointValue(nodalValuesToSet[i][j]);

      }

    }

  }

  /**
   * Evaluates and returns an set of element internal field nodal values based on an reference internal element. It is
   * used when initializing discontinuous internal elements in order to defined the internal field correct nodal values
   * for the newly created incidences.
   * @param ref The reference element.
   * @param naturalNodalCoords The natural coordinates in which the internal field is to be evaluated. Using the
   *          reference element axes system of natural coordinates.
   * @return An IMatrix.
   */
  private static double[][] getInternalElementFieldNodalValues(BemElement ref, double[][] naturalNodalCoords) {

    double[][] refNodalValues = getInternalElementFieldNodalValues(ref).getMatrix();

    return new double[][] { ref.getElementFieldApproximatedPointValue(naturalNodalCoords[0], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[1], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[2], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[3], refNodalValues, ref.getShiftLambda()) };

  }

  /**
   * getInternalElementFieldNodalValues.
   * @param be A BemElement.
   * @return A IMatrix.
   */
  private static IMatrix getInternalElementFieldNodalValues(BemElement be) {

    assert (be.isInternal());

    ArrayList<ArrayList<Double>> nodalfield = new ArrayList<ArrayList<Double>>();

    for (int i = 0; i < be.getIncidence().size(); i++) {

      ElementNode elmnode = be.getIncidence().get(i);

      nodalfield.add(elmnode.getElementNodeValues(be.getFieldLabel()).getDoublePointValue());

    }

    IMatrix m = new IMatrix(be.getIncidence().size(), nodalfield.get(0).size());

    for (int i = 0; i < m.getNumRow(); i++) {
      for (int j = 0; j < m.getNumCol(); j++) {
        m.setElement(i, j, nodalfield.get(i).get(j));
      }
    }

    return m;

  }

  /**
   * testEquivalence6.
   **/
  public void testEquivalence6() {

    // In this test, a quadrilateral domain is discretized by:
    // a. one quadrilateral linear continuous internal element;
    // b. one quadrilateral linear discontinuous internal element;
    // c. two triangular linear continuous internal element;
    // and their regular integrations are compared.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode nc5 = new BemNode(new IPoint3d(+0.5, +0.5));
    nc5.setLabel("Nc5");
    nc5.setInternal(true);
    model.add(nc5);

    BemNode cp1 = new BemNode(new IPoint3d(-6.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    cp2.init(am, mat, cm);

    BemElement eQlc = new BemElement();
    eQlc.setLabel("eQLC");
    model.add(eQlc);
    eQlc.setShape(model.getShape("BQ4"));
    BemElement eQld = new BemElement();
    eQld.setLabel("eQLD");
    model.add(eQld);
    eQld.setShape(model.getShape("BQ4"));
    eQlc.addNode(nc1);
    eQld.addNode(nc1);
    eQlc.addNode(nc2);
    eQld.addNode(nc2);
    eQlc.addNode(nc3);
    eQld.addNode(nc3);
    eQlc.addNode(nc4);
    eQld.addNode(nc4);

    BemElement eTlc1 = new BemElement();
    eTlc1.setLabel("eTLC1");
    model.add(eTlc1);
    eTlc1.setShape(model.getShape("BT3"));
    BemElement eTlc2 = new BemElement();
    eTlc2.setLabel("eTLC2");
    model.add(eTlc2);
    eTlc2.setShape(model.getShape("BT3"));
    eTlc1.addNode(nc1);
    eTlc1.addNode(nc2);
    eTlc1.addNode(nc3);
    eTlc2.addNode(nc3);
    eTlc2.addNode(nc4);
    eTlc2.addNode(nc1);

    eQld.setElementValues(BemElement.LAMBDA, new double[] { 0.41, 0.62, 0.25, 0.13 });

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator qRegular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    qRegular.integrate(coefficientsMap, "ieQLC1", kernel, eQlc, cp1, fs);
    qRegular.integrate(coefficientsMap, "ieQLC2", kernel, eQlc, cp2, fs);
    qRegular.integrate(coefficientsMap, "ieQLD1", kernel, eQld, cp1, fs);
    qRegular.integrate(coefficientsMap, "ieQLD2", kernel, eQld, cp2, fs);

    IMatrix ieQlCmat = coefficientsMap.get("ieQLC1").add2(coefficientsMap.get("ieQLC2"));
    IMatrix ieQlDmat = coefficientsMap.get("ieQLD1").add2(coefficientsMap.get("ieQLD2"));

    if (print) {
      System.out.println("Testing Linear Quadrilateral Continuous and Discontinuous elements:" + "\n");
    }

    compareTwoMatrices(ieQlCmat, ieQlDmat, 1e-12, print);

    BemIntegrator tRegular = new BemRegularTriangularElementsIntegrator();
    tRegular.integrate(coefficientsMap, "ieTLC1cp1", kernel, eTlc1, cp1, fs);
    tRegular.integrate(coefficientsMap, "ieTLC2cp1", kernel, eTlc2, cp1, fs);
    tRegular.integrate(coefficientsMap, "ieTLC1cp2", kernel, eTlc1, cp2, fs);
    tRegular.integrate(coefficientsMap, "ieTLC2cp2", kernel, eTlc2, cp2, fs);

    IMatrix ie2TlCcp1 = coefficientsMap.get("ieTLC1cp1").add2(coefficientsMap.get("ieTLC2cp1"));
    IMatrix ie2TlCcp2 = coefficientsMap.get("ieTLC1cp2").add2(coefficientsMap.get("ieTLC2cp2"));

    IMatrix ie2TlCmat = ie2TlCcp1.add2(ie2TlCcp2);

    if (print) {
      System.out.println("\n\n" + "Testing Linear Quadrilateral Continuous and Two Linear Triangular Continuous elements:" + "\n");
    }

    compareTwoMatrices(ieQlCmat, ie2TlCmat, 1e-8, print);

    if (print) {
      System.out.println("\n\n" + "Testing Linear Quadrilateral Discontinuous and Two Linear Triangular Continuous elements:" + "\n");
    }

    compareTwoMatrices(ieQlDmat, ie2TlCmat, 1e-8, print);

  }

  /**
   * testEquivalence7.
   **/
  public void testEquivalence7() {

    // This test creates two triangular linear elements,
    // one continuous and another discontinuous,
    // and compares their regular integrations.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);

    BemNode cp1 = new BemNode(new IPoint3d(-3.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    cp2.init(am, mat, cm);

    BemElement eTlc = new BemElement();
    eTlc.setLabel("eTLC");
    model.add(eTlc);
    eTlc.setShape(model.getShape("BT3"));
    BemElement eTld = new BemElement();
    eTld.setLabel("eTLD");
    model.add(eTld);
    eTld.setShape(model.getShape("BT3"));
    eTlc.addNode(nc1);
    eTlc.addNode(nc2);
    eTlc.addNode(nc3);
    eTld.addNode(nc1);
    eTld.addNode(nc2);
    eTld.addNode(nc3);

    eTld.setElementValues(BemElement.LAMBDA, new double[] { 0.2, 0.16, 0.34 });

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularTriangularElementsIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieTLC1", kernel, eTlc, cp1, fs);
    regular.integrate(coefficientsMap, "ieTLC2", kernel, eTlc, cp2, fs);
    regular.integrate(coefficientsMap, "ieTLD1", kernel, eTld, cp1, fs);
    regular.integrate(coefficientsMap, "ieTLD2", kernel, eTld, cp2, fs);

    IMatrix ieTlcMat = coefficientsMap.get("ieTLC1").add2(coefficientsMap.get("ieTLC2"));
    IMatrix ieTldMat = coefficientsMap.get("ieTLD1").add2(coefficientsMap.get("ieTLD2"));

    compareTwoMatrices(ieTlcMat, ieTldMat, 1e-12, print);

  }

  /**
   * testEquivalence8.
   **/
  public void testEquivalence8() {

    // This test creates two continuous triangular linear elements
    // and one continuous quadrilateral linear element
    // and compares their weakly singular integration using:
    // a. The Weakly2DSemiAnalyticalTelles class;
    // b. The Weakly2DTriangularElements class.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    nc1.init(am, mat, cm);
    nc3.init(am, mat, cm);

    BemElement eTlc1 = new BemElement();
    eTlc1.setLabel("eTLC1");
    model.add(eTlc1);
    eTlc1.setShape(model.getShape("BT3"));
    eTlc1.addNode(nc1);
    eTlc1.addNode(nc2);
    eTlc1.addNode(nc3);
    BemElement eTlc2 = new BemElement();
    eTlc2.setLabel("eTLC2");
    model.add(eTlc2);
    eTlc2.setShape(model.getShape("BT3"));
    eTlc2.addNode(nc3);
    eTlc2.addNode(nc4);
    eTlc2.addNode(nc1);
    BemElement eQlc = new BemElement();
    eQlc.setLabel("eQLC");
    model.add(eQlc);
    eQlc.setShape(model.getShape("BQ4"));
    eQlc.addNode(nc1);
    eQlc.addNode(nc2);
    eQlc.addNode(nc3);
    eQlc.addNode(nc4);

    initModel();

    BemIntegrator weaklyT1 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator weaklyT2 = new Weakly2DTriangularElements();

    IMatrix eT1wT1nc1 = weaklyT1.integrate(FundamentalSolution.E, eTlc1, nc1, fs);
    IMatrix eT1wT1nc3 = weaklyT1.integrate(FundamentalSolution.E, eTlc1, nc3, fs);
    IMatrix eT1wT1 = eT1wT1nc1.add2(eT1wT1nc3);
    IMatrix eT2wT1nc1 = weaklyT1.integrate(FundamentalSolution.E, eTlc2, nc1, fs);
    IMatrix eT2wT1nc3 = weaklyT1.integrate(FundamentalSolution.E, eTlc2, nc3, fs);
    IMatrix eT2wT1 = eT2wT1nc1.add2(eT2wT1nc3);
    IMatrix eTwT1 = new IMatrix(2, 16);
    eTwT1.add(eT1wT1.getMatrix(0, 0, 2, 4), 0, 0);
    eTwT1.add(eT1wT1.getMatrix(0, 4, 2, 8), 0, 4);
    eTwT1.add(eT1wT1.getMatrix(0, 8, 2, 12), 0, 8);
    eTwT1.add(eT2wT1.getMatrix(0, 0, 2, 4), 0, 8);
    eTwT1.add(eT2wT1.getMatrix(0, 4, 2, 8), 0, 12);
    eTwT1.add(eT2wT1.getMatrix(0, 8, 2, 12), 0, 0);

    IMatrix eT1wT2nc1 = weaklyT2.integrate(FundamentalSolution.E, eTlc1, nc1, fs);
    IMatrix eT1wT2nc3 = weaklyT2.integrate(FundamentalSolution.E, eTlc1, nc3, fs);
    IMatrix eT1wT2 = eT1wT2nc1.add2(eT1wT2nc3);
    IMatrix eT2wT2nc1 = weaklyT2.integrate(FundamentalSolution.E, eTlc2, nc1, fs);
    IMatrix eT2wT2nc3 = weaklyT2.integrate(FundamentalSolution.E, eTlc2, nc3, fs);
    IMatrix eT2wT2 = eT2wT2nc1.add2(eT2wT2nc3);
    IMatrix eTwT2 = new IMatrix(2, 16);
    eTwT2.add(eT1wT2.getMatrix(0, 0, 2, 4), 0, 0);
    eTwT2.add(eT1wT2.getMatrix(0, 4, 2, 8), 0, 4);
    eTwT2.add(eT1wT2.getMatrix(0, 8, 2, 12), 0, 8);
    eTwT2.add(eT2wT2.getMatrix(0, 0, 2, 4), 0, 8);
    eTwT2.add(eT2wT2.getMatrix(0, 4, 2, 8), 0, 12);
    eTwT2.add(eT2wT2.getMatrix(0, 8, 2, 12), 0, 0);

    BemIntegrator weaklyQ = new Weakly2D3DLachatWatson();
    IMatrix eQwQnc1 = weaklyQ.integrate(FundamentalSolution.E, eQlc, nc1, fs);
    IMatrix eQwQnc3 = weaklyQ.integrate(FundamentalSolution.E, eQlc, nc3, fs);
    IMatrix eQwQ = eQwQnc1.add2(eQwQnc3);

    if (print) {
      System.out.println("Testing Weakly2DSemiAnalyticalTelles class:" + "\n");
    }
    compareTwoMatrices(eQwQ, eTwT1, 1e-8, print);

    if (print) {
      System.out.println("\n\n" + "Testing Weakly2DTriangularElements class:" + "\n");
    }
    compareTwoMatrices(eQwQ, eTwT2, 1e-8, print);

    if (print) {
      System.out.println("\n\n" + "Testing Weakly2DSemiAnalyticalTelles x Weakly2DTriangularElements integration classes :" + "\n");
    }
    compareTwoMatrices(eTwT1, eTwT2, 1e-8, print);

    printMatrix(eQwQ, false);
    printMatrix(eTwT1, false);
    printMatrix(eTwT2, false);

  }

  /**
   * testEquivalence9.
   **/
  public void testEquivalence9() {

    // This test creates eight continuous triangular linear elements
    // and four continuous quadrilateral linear elements
    // and compares their strongly singular integration using:
    // a. The Strongly2DSemiAnalyticalTelles class;
    // b. The Strongly2DTriangularElements class.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);
    BemNode nc5 = new BemNode(new IPoint3d(-4.0, +4.0));
    nc5.setLabel("Nc5");
    nc5.setInternal(true);
    model.add(nc5);
    BemNode nc6 = new BemNode(new IPoint3d(-4.0, -3.0));
    nc6.setLabel("Nc6");
    nc6.setInternal(true);
    model.add(nc6);
    BemNode nc7 = new BemNode(new IPoint3d(-4.0, -4.0));
    nc7.setLabel("Nc7");
    nc7.setInternal(true);
    model.add(nc7);
    BemNode nc8 = new BemNode(new IPoint3d(-2.0, -4.0));
    nc8.setLabel("Nc8");
    nc8.setInternal(true);
    model.add(nc8);
    BemNode nc9 = new BemNode(new IPoint3d(+3.0, -4.0));
    nc9.setLabel("Nc9");
    nc9.setInternal(true);
    model.add(nc9);

    nc1.init(am, mat, cm);

    BemElement eTlc1 = new BemElement();
    eTlc1.setLabel("eTLC1");
    model.add(eTlc1);
    eTlc1.setShape(model.getShape("BT3"));
    eTlc1.addNode(nc1);
    eTlc1.addNode(nc2);
    eTlc1.addNode(nc3);
    BemElement eTlc2 = new BemElement();
    eTlc2.setLabel("eTLC2");
    model.add(eTlc2);
    eTlc2.setShape(model.getShape("BT3"));
    eTlc2.addNode(nc3);
    eTlc2.addNode(nc4);
    eTlc2.addNode(nc1);
    BemElement eTlc3 = new BemElement();
    eTlc3.setLabel("eTLC3");
    model.add(eTlc3);
    eTlc3.setShape(model.getShape("BT3"));
    eTlc3.addNode(nc1);
    eTlc3.addNode(nc4);
    eTlc3.addNode(nc5);
    BemElement eTlc4 = new BemElement();
    eTlc4.setLabel("eTLC4");
    model.add(eTlc4);
    eTlc4.setShape(model.getShape("BT3"));
    eTlc4.addNode(nc5);
    eTlc4.addNode(nc6);
    eTlc4.addNode(nc1);
    BemElement eTlc5 = new BemElement();
    eTlc5.setLabel("eTLC5");
    model.add(eTlc5);
    eTlc5.setShape(model.getShape("BT3"));
    eTlc5.addNode(nc1);
    eTlc5.addNode(nc6);
    eTlc5.addNode(nc7);
    BemElement eTlc6 = new BemElement();
    eTlc6.setLabel("eTLC6");
    model.add(eTlc6);
    eTlc6.setShape(model.getShape("BT3"));
    eTlc6.addNode(nc7);
    eTlc6.addNode(nc8);
    eTlc6.addNode(nc1);
    BemElement eTlc7 = new BemElement();
    eTlc7.setLabel("eTLC7");
    model.add(eTlc7);
    eTlc7.setShape(model.getShape("BT3"));
    eTlc7.addNode(nc1);
    eTlc7.addNode(nc8);
    eTlc7.addNode(nc9);
    BemElement eTlc8 = new BemElement();
    eTlc8.setLabel("eTLC8");
    model.add(eTlc8);
    eTlc8.setShape(model.getShape("BT3"));
    eTlc8.addNode(nc9);
    eTlc8.addNode(nc2);
    eTlc8.addNode(nc1);

    BemElement eQlc1 = new BemElement();
    eQlc1.setLabel("eQLC1");
    model.add(eQlc1);
    eQlc1.setShape(model.getShape("BQ4"));
    eQlc1.addNode(nc1);
    eQlc1.addNode(nc2);
    eQlc1.addNode(nc3);
    eQlc1.addNode(nc4);
    BemElement eQlc2 = new BemElement();
    eQlc2.setLabel("eQLC2");
    model.add(eQlc2);
    eQlc2.setShape(model.getShape("BQ4"));
    eQlc2.addNode(nc1);
    eQlc2.addNode(nc4);
    eQlc2.addNode(nc5);
    eQlc2.addNode(nc6);
    BemElement eQlc3 = new BemElement();
    eQlc3.setLabel("eQLC3");
    model.add(eQlc3);
    eQlc3.setShape(model.getShape("BQ4"));
    eQlc3.addNode(nc1);
    eQlc3.addNode(nc6);
    eQlc3.addNode(nc7);
    eQlc3.addNode(nc8);
    BemElement eQlc4 = new BemElement();
    eQlc4.setLabel("eQLC4");
    model.add(eQlc4);
    eQlc4.setShape(model.getShape("BQ4"));
    eQlc4.addNode(nc1);
    eQlc4.addNode(nc8);
    eQlc4.addNode(nc9);
    eQlc4.addNode(nc2);

    initModel();

    BemIntegrator stronglyT1 = new Strongly2DSemiAnalyticalTelles();

    final IMatrix eT1sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc1, nc1, fs);
    final IMatrix eT2sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc2, nc1, fs);
    final IMatrix eT3sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc3, nc1, fs);
    final IMatrix eT4sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc4, nc1, fs);
    final IMatrix eT5sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc5, nc1, fs);
    final IMatrix eT6sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc6, nc1, fs);
    final IMatrix eT7sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc7, nc1, fs);
    final IMatrix eT8sT1 = stronglyT1.integrate(FundamentalSolution.W, eTlc8, nc1, fs);

    IMatrix eT1 = new IMatrix(4, 4);
    addMatrixColumns(eT1, eT1sT1);
    addMatrixColumns(eT1, eT2sT1);
    addMatrixColumns(eT1, eT3sT1);
    addMatrixColumns(eT1, eT4sT1);
    addMatrixColumns(eT1, eT5sT1);
    addMatrixColumns(eT1, eT6sT1);
    addMatrixColumns(eT1, eT7sT1);
    addMatrixColumns(eT1, eT8sT1);

    BemIntegrator stronglyT2 = new Strongly2DTriangularElements();
    
    final IMatrix eT1sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc1, nc1, fs);
    final IMatrix eT2sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc2, nc1, fs);
    final IMatrix eT3sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc3, nc1, fs);
    final IMatrix eT4sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc4, nc1, fs);
    final IMatrix eT5sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc5, nc1, fs);
    final IMatrix eT6sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc6, nc1, fs);
    final IMatrix eT7sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc7, nc1, fs);
    final IMatrix eT8sT2 = stronglyT2.integrate(FundamentalSolution.W, eTlc8, nc1, fs);
    
    IMatrix eT2 = new IMatrix(4, 4);
    addMatrixColumns(eT2, eT1sT2);
    addMatrixColumns(eT2, eT2sT2);
    addMatrixColumns(eT2, eT3sT2);
    addMatrixColumns(eT2, eT4sT2);
    addMatrixColumns(eT2, eT5sT2);
    addMatrixColumns(eT2, eT6sT2);
    addMatrixColumns(eT2, eT7sT2);
    addMatrixColumns(eT2, eT8sT2);

    BemIntegrator stronglyQ = new Strongly2D3DGaoDavies();
    
    final IMatrix eQ1sQ = stronglyQ.integrate(FundamentalSolution.W, eQlc1, nc1, fs);
    final IMatrix eQ2sQ = stronglyQ.integrate(FundamentalSolution.W, eQlc2, nc1, fs);
    final IMatrix eQ3sQ = stronglyQ.integrate(FundamentalSolution.W, eQlc3, nc1, fs);
    final IMatrix eQ4sQ = stronglyQ.integrate(FundamentalSolution.W, eQlc4, nc1, fs);
    
    IMatrix eQ = new IMatrix(4, 4);
    addMatrixColumns(eQ, eQ1sQ);
    addMatrixColumns(eQ, eQ2sQ);
    addMatrixColumns(eQ, eQ3sQ);
    addMatrixColumns(eQ, eQ4sQ);

    if (print) {
      System.out.println("Testing Strongly2DSemiAnalyticalTelles class:" + "\n");
    }
    compareTwoMatrices(eQ, eT1, 1e-8, print);

    if (print) {
      System.out.println("\n\n" + "Testing Strongly2DTriangularElements class:" + "\n");
    }
    compareTwoMatrices(eQ, eT2, 1e-8, print);

    if (print) {
      System.out.println("\n\n" + "Testing Strongly2DSemiAnalyticalTelles x Strongly2DTriangularElements integration classes :" + "\n");
    }
    compareTwoMatrices(eT1, eT2, 1e-8, print);

    printMatrix(eT1, false);
    printMatrix(eT2, false);
    printMatrix(eQ, false);

  }

  /**
   * testEquivalence10.
   **/
  public void testEquivalence10() {

    // This test creates two triangular linear elements,
    // one continuous and another discontinuous,
    // and one discontinuous quadrilateral linear element.
    // Their weakly singular integrations are compared.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode cp = new BemNode(new IPoint3d(-1.0, -2.3));
    cp.setLabel("CP");
    cp.setInternal(true);
    model.add(cp);
    cp.init(am, mat, cm);

    BemElement eTld = new BemElement();
    eTld.setLabel("eTLD");
    model.add(eTld);
    eTld.setShape(model.getShape("BT3"));
    eTld.addNode(nc1);
    eTld.addNode(nc2);
    eTld.addNode(nc4);
    BemElement eTlc = new BemElement();
    eTlc.setLabel("eTLC");
    model.add(eTlc);
    eTlc.setShape(model.getShape("BT3"));
    eTlc.addNode(nc3);
    eTlc.addNode(nc4);
    eTlc.addNode(nc2);
    BemElement eQld = new BemElement();
    eQld.setLabel("eQLD");
    model.add(eQld);
    eQld.setShape(model.getShape("BQ4"));
    eQld.addNode(nc1);
    eQld.addNode(nc2);
    eQld.addNode(nc3);
    eQld.addNode(nc4);

    eTld.setElementValues(BemElement.LAMBDA, new double[] { 0.15, 0.2, 0.1 });
    eQld.setElementValues(BemElement.LAMBDA, new double[] { 0.6, 1.0, 0.8, 1.0 });

    initModel();

    BemIntegrator weaklyT = new Weakly2DTriangularElements();
    BemIntegrator regularT = new BemRegularTriangularElementsIntegrator();
    BemIntegrator weaklyQ = new Weakly2D3DLachatWatson();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(64);

    IMatrix eTd = weaklyT.integrate(FundamentalSolution.E, eTld, cp, fs);

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };
    regularT.integrate(coefficientsMap, "ieTC", kernel, eTlc, cp, fs);
    IMatrix eTc = coefficientsMap.get("ieTC");

    IMatrix eQd = weaklyQ.integrate(FundamentalSolution.E, eQld, cp, fs);

    IMatrix eT = new IMatrix(2, 4);
    addMatrixColumns(eT, eTc);
    addMatrixColumns(eT, eTd);
    
    IMatrix eQ = new IMatrix(2, 4);
    addMatrixColumns(eQ, eQd);

    compareTwoMatrices(eQ, eT, 1e-8, print);

    printMatrix(eT, false);
    printMatrix(eQ, false);

  }

  /**
   * testEquivalence11.
   **/
  public void testEquivalence11() {

    // This test creates two triangular linear elements,
    // one continuous and another discontinuous,
    // and one discontinuous quadrilateral linear element.
    // Their strongly singular integrations are compared.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode cp = new BemNode(new IPoint3d(-1.0, -2.3));
    cp.setLabel("CP");
    cp.setInternal(true);
    model.add(cp);
    cp.init(am, mat, cm);

    BemElement eTld = new BemElement();
    eTld.setLabel("eTLD");
    model.add(eTld);
    eTld.setShape(model.getShape("BT3"));
    eTld.addNode(nc1);
    eTld.addNode(nc2);
    eTld.addNode(nc4);
    BemElement eTlc = new BemElement();
    eTlc.setLabel("eTLC");
    model.add(eTlc);
    eTlc.setShape(model.getShape("BT3"));
    eTlc.addNode(nc3);
    eTlc.addNode(nc4);
    eTlc.addNode(nc2);
    BemElement eQld = new BemElement();
    eQld.setLabel("eQLD");
    model.add(eQld);
    eQld.setShape(model.getShape("BQ4"));
    eQld.addNode(nc1);
    eQld.addNode(nc2);
    eQld.addNode(nc3);
    eQld.addNode(nc4);

    eTld.setElementValues(BemElement.LAMBDA, new double[] { 0.15, 0.2, 0.1 });
    eQld.setElementValues(BemElement.LAMBDA, new double[] { 0.6, 1.0, 0.8, 1.0 });

    initModel();

    BemIntegrator stronglyT = new Strongly2DTriangularElements();
    BemIntegrator regularT = new BemRegularTriangularElementsIntegrator();

    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(64);

    IMatrix eTd = stronglyT.integrate(FundamentalSolution.W, eTld, cp, fs);

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    int[] kernel = new int[] { FundamentalSolution.W, BemRegularIntegrator.KERNEL };
    regularT.integrate(coefficientsMap, "ieTC", kernel, eTlc, cp, fs);
    IMatrix eTc = coefficientsMap.get("ieTC");

    BemIntegrator stronglyQ = new Strongly2D3DGaoDavies();
    IMatrix eQd = stronglyQ.integrate(FundamentalSolution.W, eQld, cp, fs);

    IMatrix eT = new IMatrix(4, 4);
    addMatrixColumns(eT, eTc);
    addMatrixColumns(eT, eTd);
    IMatrix eQ = new IMatrix(4, 4);
    addMatrixColumns(eQ, eQd);

    compareTwoMatrices(eQ, eT, 1e-7, print);

    printMatrix(eT, false);
    printMatrix(eQ, false);

  }

  /**
   * This test creates three continuous quadrilateral internal elements, one constant, one linear and another quadratic,
   * and compare their regular integration.
   */
  public void testEquivalence12() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0));
    nc1.setLabel("Nc1");
    nc1.setInternal(true);
    model.add(nc1);
    BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0));
    nc2.setLabel("Nc2");
    nc2.setInternal(true);
    model.add(nc2);
    BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0));
    nc3.setLabel("Nc3");
    nc3.setInternal(true);
    model.add(nc3);
    BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0));
    nc4.setLabel("Nc4");
    nc4.setInternal(true);
    model.add(nc4);

    BemNode nc5 = new BemNode(new IPoint3d(+0.5, -3.0));
    nc5.setLabel("Nc5");
    nc5.setInternal(true);
    model.add(nc5);
    BemNode nc6 = new BemNode(new IPoint3d(+3.0, +0.5));
    nc6.setLabel("Nc6");
    nc6.setInternal(true);
    model.add(nc6);
    BemNode nc7 = new BemNode(new IPoint3d(+0.5, +4.0));
    nc7.setLabel("Nc7");
    nc7.setInternal(true);
    model.add(nc7);
    BemNode nc8 = new BemNode(new IPoint3d(-2.0, +0.5));
    nc8.setLabel("Nc8");
    nc8.setInternal(true);
    model.add(nc8);

    BemNode cp1 = new BemNode(new IPoint3d(-15.0, +1.0));
    cp1.setLabel("CP1");
    cp1.setInternal(true);
    model.add(cp1);
    cp1.init(am, mat, cm);
    BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0));
    cp2.setLabel("CP2");
    cp2.setInternal(true);
    model.add(cp2);
    cp2.init(am, mat, cm);

    BemElement eC = new BemConstantElement();
    eC.setLabel("eC");
    model.add(eC);
    eC.setShape(model.getShape("BQ1"));
    eC.addNode(nc1);
    eC.addNode(nc2);
    eC.addNode(nc3);
    eC.addNode(nc4);

    BemElement eL = new BemElement();
    eL.setLabel("eL");
    model.add(eL);
    eL.setShape(model.getShape("BQ4"));
    eL.addNode(nc1);
    eL.addNode(nc2);
    eL.addNode(nc3);
    eL.addNode(nc4);

    BemElement eQ = new BemElement();
    eQ.setLabel("eQ");
    model.add(eQ);
    eQ.setShape(model.getShape("BQ8"));
    eQ.addNode(nc1);
    eQ.addNode(nc2);
    eQ.addNode(nc3);
    eQ.addNode(nc4);
    eQ.addNode(nc5);
    eQ.addNode(nc6);
    eQ.addNode(nc7);
    eQ.addNode(nc8);

    initModel();

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel1 = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };
    int[] kernel2 = new int[] { FundamentalSolution.R, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieC1s", kernel1, eC, cp1, fs);
    regular.integrate(coefficientsMap, "ieC2s", kernel1, eC, cp2, fs);
    regular.integrate(coefficientsMap, "ieC1e", kernel2, eC, cp1, fs);
    regular.integrate(coefficientsMap, "ieC2e", kernel2, eC, cp2, fs);

    final IMatrix ieCSmat = coefficientsMap.get("ieC1s").add2(coefficientsMap.get("ieC2s"));
    final IMatrix ieCEmat = coefficientsMap.get("ieC1e").add2(coefficientsMap.get("ieC2e"));

    regular.integrate(coefficientsMap, "ieL1s", kernel1, eL, cp1, fs);
    regular.integrate(coefficientsMap, "ieL2s", kernel1, eL, cp2, fs);
    regular.integrate(coefficientsMap, "ieL1e", kernel2, eL, cp1, fs);
    regular.integrate(coefficientsMap, "ieL2e", kernel2, eL, cp2, fs);

    final IMatrix ieLSmat = coefficientsMap.get("ieL1s").add2(coefficientsMap.get("ieL2s"));
    final IMatrix ieLEmat = coefficientsMap.get("ieL1e").add2(coefficientsMap.get("ieL2e"));

    regular.integrate(coefficientsMap, "ieQ1s", kernel1, eQ, cp1, fs);
    regular.integrate(coefficientsMap, "ieQ2s", kernel1, eQ, cp2, fs);
    regular.integrate(coefficientsMap, "ieQ1e", kernel2, eQ, cp1, fs);
    regular.integrate(coefficientsMap, "ieQ2e", kernel2, eQ, cp2, fs);

    final IMatrix ieQSmat = coefficientsMap.get("ieQ1s").add2(coefficientsMap.get("ieQ2s"));
    final IMatrix ieQEmat = coefficientsMap.get("ieQ1e").add2(coefficientsMap.get("ieQ2e"));
    
    compareTwoMatrices(ieCSmat, ieLSmat, 1e-12, print);
    compareTwoMatrices(ieCSmat, ieQSmat, 1e-12, print);
    compareTwoMatrices(ieCEmat, ieLEmat, 1e-12, print);
    compareTwoMatrices(ieCEmat, ieQEmat, 1e-12, print);

  }

  /**
   * In this test, a quadrilateral domain is divided in: a. Four continuous BQ4 internal elements; b. Four continuous
   * BQ8 internal elements; c. Four BQ1 internal elements; d. One BQ1 internal element. Their weakly integrals, with a
   * cp located at domain's center are compared. Note: in (a), (b) and (c), cp is a corner point for all elements, while
   * in (d), it is the element incidence.
   */
  public void testEquivalence13() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemNode n1 = new BemNode(new IPoint3d(-12.0, -12.0));
    n1.setLabel("N1");
    n1.setInternal(true);
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(+12.0, -8.0));
    n2.setLabel("N2");
    n2.setInternal(true);
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(+8.0, +8.0));
    n3.setLabel("N3");
    n3.setInternal(true);
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(-8.0, +12.0));
    n4.setLabel("N4");
    n4.setInternal(true);
    model.add(n4);

    BemNode n5 = new BemNode(new IPoint3d(-10.0, 0.0));
    n5.setLabel("N5");
    n5.setInternal(true);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(0.0, -10.0));
    n6.setLabel("N6");
    n6.setInternal(true);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(+10.0, 0.0));
    n7.setLabel("N7");
    n7.setInternal(true);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(0.0, +10.0));
    n8.setLabel("N8");
    n8.setInternal(true);
    model.add(n8);

    BemNode n9 = new BemNode(new IPoint3d(-11.0, -6.0));
    n9.setLabel("N9");
    n9.setInternal(true);
    model.add(n9);
    BemNode n10 = new BemNode(new IPoint3d(-6.0, -11.0));
    n10.setLabel("N10");
    n10.setInternal(true);
    model.add(n10);
    BemNode n11 = new BemNode(new IPoint3d(0.0, -5.0));
    n11.setLabel("N11");
    n11.setInternal(true);
    model.add(n11);
    BemNode n12 = new BemNode(new IPoint3d(-5.0, 0.0));
    n12.setLabel("N12");
    n12.setInternal(true);
    model.add(n12);
    BemNode n13 = new BemNode(new IPoint3d(+6.0, -9.0));
    n13.setLabel("N13");
    n13.setInternal(true);
    model.add(n13);
    BemNode n14 = new BemNode(new IPoint3d(+11.0, -4.0));
    n14.setLabel("N14");
    n14.setInternal(true);
    model.add(n14);
    BemNode n15 = new BemNode(new IPoint3d(+5.0, 0.0));
    n15.setLabel("N15");
    n15.setInternal(true);
    model.add(n15);
    BemNode n16 = new BemNode(new IPoint3d(-9.0, +6.0));
    n16.setLabel("N16");
    n16.setInternal(true);
    model.add(n16);
    BemNode n17 = new BemNode(new IPoint3d(0.0, +5.0));
    n17.setLabel("N17");
    n17.setInternal(true);
    model.add(n17);
    BemNode n18 = new BemNode(new IPoint3d(-4.0, +11.0));
    n18.setLabel("N18");
    n18.setInternal(true);
    model.add(n18);
    BemNode n19 = new BemNode(new IPoint3d(+9.0, +4.0));
    n19.setLabel("N19");
    n19.setInternal(true);
    model.add(n19);
    BemNode n20 = new BemNode(new IPoint3d(+4.0, +9.0));
    n20.setLabel("N20");
    n20.setInternal(true);
    model.add(n20);

    BemNode cp = new BemNode(new IPoint3d(0.0, 0.0));
    cp.setLabel("CP");
    cp.setInternal(true);
    model.add(cp);
    cp.init(am, mat, cm);

    BemElement elBQ4a = new BemElement();
    elBQ4a.setInternal(true);
    elBQ4a.setLabel("elBQ4a");
    model.add(elBQ4a);
    elBQ4a.setShape(model.getShape("BQ4"));
    BemElement elBQ4b = new BemElement();
    elBQ4b.setInternal(true);
    elBQ4b.setLabel("elBQ4b");
    model.add(elBQ4b);
    elBQ4b.setShape(model.getShape("BQ4"));
    BemElement elBQ4c = new BemElement();
    elBQ4c.setInternal(true);
    elBQ4c.setLabel("elBQ4c");
    model.add(elBQ4c);
    elBQ4c.setShape(model.getShape("BQ4"));
    BemElement elBQ4d = new BemElement();
    elBQ4d.setInternal(true);
    elBQ4d.setLabel("elBQ4d");
    model.add(elBQ4d);
    elBQ4d.setShape(model.getShape("BQ4"));

    BemElement elBQ8a = new BemElement();
    elBQ8a.setInternal(true);
    elBQ8a.setLabel("elBQ8a");
    model.add(elBQ8a);
    elBQ8a.setShape(model.getShape("BQ8"));
    BemElement elBQ8b = new BemElement();
    elBQ8b.setInternal(true);
    elBQ8b.setLabel("elBQ8b");
    model.add(elBQ8b);
    elBQ8b.setShape(model.getShape("BQ8"));
    BemElement elBQ8c = new BemElement();
    elBQ8c.setInternal(true);
    elBQ8c.setLabel("elBQ8c");
    model.add(elBQ8c);
    elBQ8c.setShape(model.getShape("BQ8"));
    BemElement elBQ8d = new BemElement();
    elBQ8d.setInternal(true);
    elBQ8d.setLabel("elBQ8d");
    model.add(elBQ8d);
    elBQ8d.setShape(model.getShape("BQ8"));

    BemConstantElement elBQ1a = new BemConstantElement();
    elBQ1a.setInternal(true);
    elBQ1a.setLabel("elBQ1a");
    model.add(elBQ1a);
    elBQ1a.setShape(model.getShape("BQ1"));
    BemConstantElement elBQ1b = new BemConstantElement();
    elBQ1b.setInternal(true);
    elBQ1b.setLabel("elBQ1b");
    model.add(elBQ1b);
    elBQ1b.setShape(model.getShape("BQ1"));
    BemConstantElement elBQ1c = new BemConstantElement();
    elBQ1c.setInternal(true);
    elBQ1c.setLabel("elBQ1c");
    model.add(elBQ1c);
    elBQ1c.setShape(model.getShape("BQ1"));
    BemConstantElement elBQ1d = new BemConstantElement();
    elBQ1d.setInternal(true);
    elBQ1d.setLabel("elBQ1d");
    model.add(elBQ1d);
    elBQ1d.setShape(model.getShape("BQ1"));

    BemConstantElement elBQ1u = new BemConstantElement();
    elBQ1u.setInternal(true);
    elBQ1u.setLabel("elBQ1u");
    model.add(elBQ1u);
    elBQ1u.setShape(model.getShape("BQ1"));

    elBQ4a.addNode(cp);
    elBQ4a.addNode(n7);
    elBQ4a.addNode(n3);
    elBQ4a.addNode(n8);
    elBQ4b.addNode(n5);
    elBQ4b.addNode(cp);
    elBQ4b.addNode(n8);
    elBQ4b.addNode(n4);
    elBQ4c.addNode(n1);
    elBQ4c.addNode(n6);
    elBQ4c.addNode(cp);
    elBQ4c.addNode(n5);
    elBQ4d.addNode(n6);
    elBQ4d.addNode(n2);
    elBQ4d.addNode(n7);
    elBQ4d.addNode(cp);

    elBQ8a.addNode(cp);
    elBQ8a.addNode(n7);
    elBQ8a.addNode(n3);
    elBQ8a.addNode(n8);
    elBQ8a.addNode(n15);
    elBQ8a.addNode(n19);
    elBQ8a.addNode(n20);
    elBQ8a.addNode(n17);
    elBQ8b.addNode(n5);
    elBQ8b.addNode(cp);
    elBQ8b.addNode(n8);
    elBQ8b.addNode(n4);
    elBQ8b.addNode(n12);
    elBQ8b.addNode(n17);
    elBQ8b.addNode(n18);
    elBQ8b.addNode(n16);
    elBQ8c.addNode(n1);
    elBQ8c.addNode(n6);
    elBQ8c.addNode(cp);
    elBQ8c.addNode(n5);
    elBQ8c.addNode(n10);
    elBQ8c.addNode(n11);
    elBQ8c.addNode(n12);
    elBQ8c.addNode(n9);
    elBQ8d.addNode(n6);
    elBQ8d.addNode(n2);
    elBQ8d.addNode(n7);
    elBQ8d.addNode(cp);
    elBQ8d.addNode(n13);
    elBQ8d.addNode(n14);
    elBQ8d.addNode(n15);
    elBQ8d.addNode(n11);

    elBQ1a.addNode(cp);
    elBQ1a.addNode(n7);
    elBQ1a.addNode(n3);
    elBQ1a.addNode(n8);
    elBQ1b.addNode(n5);
    elBQ1b.addNode(cp);
    elBQ1b.addNode(n8);
    elBQ1b.addNode(n4);
    elBQ1c.addNode(n1);
    elBQ1c.addNode(n6);
    elBQ1c.addNode(cp);
    elBQ1c.addNode(n5);
    elBQ1d.addNode(n6);
    elBQ1d.addNode(n2);
    elBQ1d.addNode(n7);
    elBQ1d.addNode(cp);

    elBQ1u.addNode(n1);
    elBQ1u.addNode(n2);
    elBQ1u.addNode(n3);
    elBQ1u.addNode(n4);

    problemDriver.setInitialFieldLabel(Degeneration.IVAR);

    initModel();

    BemIntegrator weakly = new Weakly2D3DLachatWatson();
    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(24);

    final IMatrix mElBQ4fsEa = weakly.integrate(FundamentalSolution.E, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsEb = weakly.integrate(FundamentalSolution.E, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsEc = weakly.integrate(FundamentalSolution.E, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsEd = weakly.integrate(FundamentalSolution.E, elBQ4d, cp, fs);

    IMatrix mElBQ4fsE = new IMatrix(2, 4);

    addMatrixColumns(mElBQ4fsE, mElBQ4fsEa);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEb);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEc);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEd);

    final IMatrix mElBQ4fsRa = weakly.integrate(FundamentalSolution.R, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsRb = weakly.integrate(FundamentalSolution.R, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsRc = weakly.integrate(FundamentalSolution.R, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsRd = weakly.integrate(FundamentalSolution.R, elBQ4d, cp, fs);

    IMatrix mElBQ4fsR = new IMatrix(2, 4);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRa);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRb);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRc);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRd);

    final IMatrix mElBQ8fsEa = weakly.integrate(FundamentalSolution.E, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsEb = weakly.integrate(FundamentalSolution.E, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsEc = weakly.integrate(FundamentalSolution.E, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsEd = weakly.integrate(FundamentalSolution.E, elBQ8d, cp, fs);

    IMatrix mElBQ8fsE = new IMatrix(2, 4);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEa);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEb);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEc);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEd);

    final IMatrix mElBQ8fsRa = weakly.integrate(FundamentalSolution.R, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsRb = weakly.integrate(FundamentalSolution.R, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsRc = weakly.integrate(FundamentalSolution.R, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsRd = weakly.integrate(FundamentalSolution.R, elBQ8d, cp, fs);

    IMatrix mElBQ8fsR = new IMatrix(2, 4);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRa);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRb);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRc);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRd);

    final IMatrix mElBQ1fsEa = weakly.integrate(FundamentalSolution.E, elBQ1a, cp, fs);
    final IMatrix mElBQ1fsEb = weakly.integrate(FundamentalSolution.E, elBQ1b, cp, fs);
    final IMatrix mElBQ1fsEc = weakly.integrate(FundamentalSolution.E, elBQ1c, cp, fs);
    final IMatrix mElBQ1fsEd = weakly.integrate(FundamentalSolution.E, elBQ1d, cp, fs);

    IMatrix mEl4BQ1fsE = new IMatrix(2, 4);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEa);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEb);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEc);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEd);

    final IMatrix mElBQ1fsRa = weakly.integrate(FundamentalSolution.R, elBQ1a, cp, fs);
    final IMatrix mElBQ1fsRb = weakly.integrate(FundamentalSolution.R, elBQ1b, cp, fs);
    final IMatrix mElBQ1fsRc = weakly.integrate(FundamentalSolution.R, elBQ1c, cp, fs);
    final IMatrix mElBQ1fsRd = weakly.integrate(FundamentalSolution.R, elBQ1d, cp, fs);

    IMatrix mEl4BQ1fsR = new IMatrix(2, 4);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRa);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRb);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRc);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRd);

    IMatrix mElBQ1fsEu = weakly.integrate(FundamentalSolution.E, elBQ1u, cp, fs);

    IMatrix mEl1BQ1fsE = new IMatrix(2, 4);
    addMatrixColumns(mEl1BQ1fsE, mElBQ1fsEu);

    IMatrix mElBQ1fsRu = weakly.integrate(FundamentalSolution.R, elBQ1u, cp, fs);
    IMatrix mEl1BQ1fsR = new IMatrix(2, 4);
    addMatrixColumns(mEl1BQ1fsR, mElBQ1fsRu);

    printMatrix("Test 13: 4 BQ4 with Fund Sol E:", mElBQ4fsE, false);
    printMatrix("Test 13: 4 BQ8 with Fund Sol E:", mElBQ8fsE, false);
    printMatrix("Test 13: 4 BQ1 with Fund Sol E:", mEl4BQ1fsE, false);
    printMatrix("Test 13: 1 BQ1 with Fund Sol E:", mEl1BQ1fsE, false);

    printMatrix("Test 13: 4 BQ4 with Fund Sol R:", mElBQ4fsR, false);
    printMatrix("Test 13: 4 BQ8 with Fund Sol R:", mElBQ8fsR, false);
    printMatrix("Test 13: 4 BQ1 with Fund Sol R:", mEl4BQ1fsR, false);
    printMatrix("Test 13: 1 BQ1 with Fund Sol R:", mEl1BQ1fsR, false);

    compareTwoMatrices(mElBQ4fsE, mElBQ8fsE, 1e-12, print);
    compareTwoMatrices(mElBQ4fsE, mEl4BQ1fsE, 1e-12, print);
    compareTwoMatrices(mElBQ4fsE, mEl1BQ1fsE, 1e-12, print);

    compareTwoMatrices(mElBQ4fsR, mElBQ8fsR, 1e-12, print);
    compareTwoMatrices(mElBQ4fsR, mEl4BQ1fsR, 1e-12, print);
    compareTwoMatrices(mElBQ4fsR, mEl1BQ1fsR, 1e-12, print);

  }

  /**
   * In this test, a quadrilateral domain is divided in: a. Four continuous BQ4 internal elements; b. Four continuous
   * BQ8 internal elements; c. One BQ1 internal element. Their strongly integrals, with a cp located at domain's center
   * are compared. Note: in (a) and (b), cp is a corner point for all elements, while in (c), it is the element
   * incidence.
   */
  public void testEquivalence14() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName() + "\n------------------");
    }

    BemNode n1 = new BemNode(new IPoint3d(-12.0, -12.0));
    n1.setLabel("N1");
    n1.setInternal(true);
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(+12.0, -8.0));
    n2.setLabel("N2");
    n2.setInternal(true);
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(+8.0, +8.0));
    n3.setLabel("N3");
    n3.setInternal(true);
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(-8.0, +12.0));
    n4.setLabel("N4");
    n4.setInternal(true);
    model.add(n4);

    BemNode n5 = new BemNode(new IPoint3d(-10.0, 0.0));
    n5.setLabel("N5");
    n5.setInternal(true);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(0.0, -10.0));
    n6.setLabel("N6");
    n6.setInternal(true);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(+10.0, 0.0));
    n7.setLabel("N7");
    n7.setInternal(true);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(0.0, +10.0));
    n8.setLabel("N8");
    n8.setInternal(true);
    model.add(n8);

    BemNode n9 = new BemNode(new IPoint3d(-11.0, -6.0));
    n9.setLabel("N9");
    n9.setInternal(true);
    model.add(n9);
    BemNode n10 = new BemNode(new IPoint3d(-6.0, -11.0));
    n10.setLabel("N10");
    n10.setInternal(true);
    model.add(n10);
    BemNode n11 = new BemNode(new IPoint3d(0.0, -5.0));
    n11.setLabel("N11");
    n11.setInternal(true);
    model.add(n11);
    BemNode n12 = new BemNode(new IPoint3d(-5.0, 0.0));
    n12.setLabel("N12");
    n12.setInternal(true);
    model.add(n12);
    BemNode n13 = new BemNode(new IPoint3d(+6.0, -9.0));
    n13.setLabel("N13");
    n13.setInternal(true);
    model.add(n13);
    BemNode n14 = new BemNode(new IPoint3d(+11.0, -4.0));
    n14.setLabel("N14");
    n14.setInternal(true);
    model.add(n14);
    BemNode n15 = new BemNode(new IPoint3d(+5.0, 0.0));
    n15.setLabel("N15");
    n15.setInternal(true);
    model.add(n15);
    BemNode n16 = new BemNode(new IPoint3d(-9.0, +6.0));
    n16.setLabel("N16");
    n16.setInternal(true);
    model.add(n16);
    BemNode n17 = new BemNode(new IPoint3d(0.0, +5.0));
    n17.setLabel("N17");
    n17.setInternal(true);
    model.add(n17);
    BemNode n18 = new BemNode(new IPoint3d(-4.0, +11.0));
    n18.setLabel("N18");
    n18.setInternal(true);
    model.add(n18);
    BemNode n19 = new BemNode(new IPoint3d(+9.0, +4.0));
    n19.setLabel("N19");
    n19.setInternal(true);
    model.add(n19);
    BemNode n20 = new BemNode(new IPoint3d(+4.0, +9.0));
    n20.setLabel("N20");
    n20.setInternal(true);
    model.add(n20);

    BemNode cp = new BemNode(new IPoint3d(0.0, 0.0));
    cp.setLabel("CP");
    cp.setInternal(true);
    model.add(cp);
    cp.init(am, mat, cm);

    BemElement elBQ4a = new BemElement();
    elBQ4a.setInternal(true);
    elBQ4a.setLabel("elBQ4a");
    model.add(elBQ4a);
    elBQ4a.setShape(model.getShape("BQ4"));
    BemElement elBQ4b = new BemElement();
    elBQ4b.setInternal(true);
    elBQ4b.setLabel("elBQ4b");
    model.add(elBQ4b);
    elBQ4b.setShape(model.getShape("BQ4"));
    BemElement elBQ4c = new BemElement();
    elBQ4c.setInternal(true);
    elBQ4c.setLabel("elBQ4c");
    model.add(elBQ4c);
    elBQ4c.setShape(model.getShape("BQ4"));
    BemElement elBQ4d = new BemElement();
    elBQ4d.setInternal(true);
    elBQ4d.setLabel("elBQ4d");
    model.add(elBQ4d);
    elBQ4d.setShape(model.getShape("BQ4"));

    BemElement elBQ8a = new BemElement();
    elBQ8a.setInternal(true);
    elBQ8a.setLabel("elBQ8a");
    model.add(elBQ8a);
    elBQ8a.setShape(model.getShape("BQ8"));
    BemElement elBQ8b = new BemElement();
    elBQ8b.setInternal(true);
    elBQ8b.setLabel("elBQ8b");
    model.add(elBQ8b);
    elBQ8b.setShape(model.getShape("BQ8"));
    BemElement elBQ8c = new BemElement();
    elBQ8c.setInternal(true);
    elBQ8c.setLabel("elBQ8c");
    model.add(elBQ8c);
    elBQ8c.setShape(model.getShape("BQ8"));
    BemElement elBQ8d = new BemElement();
    elBQ8d.setInternal(true);
    elBQ8d.setLabel("elBQ8d");
    model.add(elBQ8d);
    elBQ8d.setShape(model.getShape("BQ8"));

    BemConstantElement elBQ1u = new BemConstantElement();
    elBQ1u.setInternal(true);
    elBQ1u.setLabel("elBQ1u");
    model.add(elBQ1u);
    elBQ1u.setShape(model.getShape("BQ1"));

    elBQ4a.addNode(cp);
    elBQ4a.addNode(n7);
    elBQ4a.addNode(n3);
    elBQ4a.addNode(n8);
    elBQ4b.addNode(n5);
    elBQ4b.addNode(cp);
    elBQ4b.addNode(n8);
    elBQ4b.addNode(n4);
    elBQ4c.addNode(n1);
    elBQ4c.addNode(n6);
    elBQ4c.addNode(cp);
    elBQ4c.addNode(n5);
    elBQ4d.addNode(n6);
    elBQ4d.addNode(n2);
    elBQ4d.addNode(n7);
    elBQ4d.addNode(cp);

    elBQ8a.addNode(cp);
    elBQ8a.addNode(n7);
    elBQ8a.addNode(n3);
    elBQ8a.addNode(n8);
    elBQ8a.addNode(n15);
    elBQ8a.addNode(n19);
    elBQ8a.addNode(n20);
    elBQ8a.addNode(n17);
    elBQ8b.addNode(n5);
    elBQ8b.addNode(cp);
    elBQ8b.addNode(n8);
    elBQ8b.addNode(n4);
    elBQ8b.addNode(n12);
    elBQ8b.addNode(n17);
    elBQ8b.addNode(n18);
    elBQ8b.addNode(n16);
    elBQ8c.addNode(n1);
    elBQ8c.addNode(n6);
    elBQ8c.addNode(cp);
    elBQ8c.addNode(n5);
    elBQ8c.addNode(n10);
    elBQ8c.addNode(n11);
    elBQ8c.addNode(n12);
    elBQ8c.addNode(n9);
    elBQ8d.addNode(n6);
    elBQ8d.addNode(n2);
    elBQ8d.addNode(n7);
    elBQ8d.addNode(cp);
    elBQ8d.addNode(n13);
    elBQ8d.addNode(n14);
    elBQ8d.addNode(n15);
    elBQ8d.addNode(n11);

    elBQ1u.addNode(n1);
    elBQ1u.addNode(n2);
    elBQ1u.addNode(n3);
    elBQ1u.addNode(n4);

    problemDriver.setInitialFieldLabel(Degeneration.IVAR);

    initModel();

    BemIntegrator strongly = new Strongly2D3DGaoDavies();
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(24);

    // (* BQ4 elements, Fundamental Solution W *)

    final IMatrix mElBQ4fsWa = strongly.integrate(FundamentalSolution.W, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsWb = strongly.integrate(FundamentalSolution.W, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsWc = strongly.integrate(FundamentalSolution.W, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsWd = strongly.integrate(FundamentalSolution.W, elBQ4d, cp, fs);

    IMatrix mElBQ4fsW = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution W
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWa);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWb);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWc);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWd);

    // (* BQ4 elements, Fundamental Solution V *)

    final IMatrix mElBQ4fsVa = strongly.integrate(FundamentalSolution.V, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsVb = strongly.integrate(FundamentalSolution.V, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsVc = strongly.integrate(FundamentalSolution.V, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsVd = strongly.integrate(FundamentalSolution.V, elBQ4d, cp, fs);

    IMatrix mElBQ4fsV = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution V
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVa);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVb);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVc);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVd);

    // (* BQ4 elements, Fundamental Solution WE *)

    final IMatrix mElBQ4fsWEa = strongly.integrate(FundamentalSolution.WE, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsWEb = strongly.integrate(FundamentalSolution.WE, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsWEc = strongly.integrate(FundamentalSolution.WE, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsWEd = strongly.integrate(FundamentalSolution.WE, elBQ4d, cp, fs);

    IMatrix mElBQ4fsWe = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution WE
    addMatrixColumns(mElBQ4fsWe, mElBQ4fsWEa);
    addMatrixColumns(mElBQ4fsWe, mElBQ4fsWEb);
    addMatrixColumns(mElBQ4fsWe, mElBQ4fsWEc);
    addMatrixColumns(mElBQ4fsWe, mElBQ4fsWEd);

    // (* BQ4 elements, Fundamental Solution VE *)

    final IMatrix mElBQ4fsVEa = strongly.integrate(FundamentalSolution.VE, elBQ4a, cp, fs);
    final IMatrix mElBQ4fsVEb = strongly.integrate(FundamentalSolution.VE, elBQ4b, cp, fs);
    final IMatrix mElBQ4fsVEc = strongly.integrate(FundamentalSolution.VE, elBQ4c, cp, fs);
    final IMatrix mElBQ4fsVEd = strongly.integrate(FundamentalSolution.VE, elBQ4d, cp, fs);

    IMatrix mElBQ4fsVe = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution VE
    addMatrixColumns(mElBQ4fsVe, mElBQ4fsVEa);
    addMatrixColumns(mElBQ4fsVe, mElBQ4fsVEb);
    addMatrixColumns(mElBQ4fsVe, mElBQ4fsVEc);
    addMatrixColumns(mElBQ4fsVe, mElBQ4fsVEd);

    // (* BQ8 elements, Fundamental Solution W *)

    final IMatrix mElBQ8fsWa = strongly.integrate(FundamentalSolution.W, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsWb = strongly.integrate(FundamentalSolution.W, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsWc = strongly.integrate(FundamentalSolution.W, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsWd = strongly.integrate(FundamentalSolution.W, elBQ8d, cp, fs);

    IMatrix mElBQ8fsW = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution W
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWa);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWb);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWc);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWd);

    // (* BQ8 elements, Fundamental Solution V *)

    final IMatrix mElBQ8fsVa = strongly.integrate(FundamentalSolution.V, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsVb = strongly.integrate(FundamentalSolution.V, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsVc = strongly.integrate(FundamentalSolution.V, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsVd = strongly.integrate(FundamentalSolution.V, elBQ8d, cp, fs);

    IMatrix mElBQ8fsV = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution V
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVa);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVb);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVc);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVd);

    // (* BQ8 elements, Fundamental Solution WE *)

    final IMatrix mElBQ8fsWEa = strongly.integrate(FundamentalSolution.WE, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsWEb = strongly.integrate(FundamentalSolution.WE, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsWEc = strongly.integrate(FundamentalSolution.WE, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsWEd = strongly.integrate(FundamentalSolution.WE, elBQ8d, cp, fs);

    IMatrix mElBQ8fsWe = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution WE
    addMatrixColumns(mElBQ8fsWe, mElBQ8fsWEa);
    addMatrixColumns(mElBQ8fsWe, mElBQ8fsWEb);
    addMatrixColumns(mElBQ8fsWe, mElBQ8fsWEc);
    addMatrixColumns(mElBQ8fsWe, mElBQ8fsWEd);

    // (* BQ8 elements, Fundamental Solution VE *)

    final IMatrix mElBQ8fsVEa = strongly.integrate(FundamentalSolution.VE, elBQ8a, cp, fs);
    final IMatrix mElBQ8fsVEb = strongly.integrate(FundamentalSolution.VE, elBQ8b, cp, fs);
    final IMatrix mElBQ8fsVEc = strongly.integrate(FundamentalSolution.VE, elBQ8c, cp, fs);
    final IMatrix mElBQ8fsVEd = strongly.integrate(FundamentalSolution.VE, elBQ8d, cp, fs);

    IMatrix mElBQ8fsVe = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution VE
    addMatrixColumns(mElBQ8fsVe, mElBQ8fsVEa);
    addMatrixColumns(mElBQ8fsVe, mElBQ8fsVEb);
    addMatrixColumns(mElBQ8fsVe, mElBQ8fsVEc);
    addMatrixColumns(mElBQ8fsVe, mElBQ8fsVEd);

    // (* BQ1 unique element, Fundamental Solutions W, V, WE and VE *)

    IMatrix mElBQ1fsWu = strongly.integrate(FundamentalSolution.W, elBQ1u, cp, fs);

    IMatrix mEl1BQ1fsW = new IMatrix(4, 4); // 1 BQ1 element, Fundamental Solution W
    addMatrixColumns(mEl1BQ1fsW, mElBQ1fsWu);

    IMatrix mElBQ1fsVu = strongly.integrate(FundamentalSolution.V, elBQ1u, cp, fs);
    IMatrix mEl1BQ1fsV = new IMatrix(4, 4); // 1 BQ1 element, Fundamental Solution V
    addMatrixColumns(mEl1BQ1fsV, mElBQ1fsVu);

    IMatrix mElBQ1fsWEu = strongly.integrate(FundamentalSolution.WE, elBQ1u, cp, fs);
    IMatrix mEl1BQ1fsWe = new IMatrix(4, 4); // 1 BQ1 element, Fundamental Solution WE
    addMatrixColumns(mEl1BQ1fsWe, mElBQ1fsWEu);

    IMatrix mElBQ1fsVEu = strongly.integrate(FundamentalSolution.VE, elBQ1u, cp, fs);
    IMatrix mEl1BQ1fsVe = new IMatrix(4, 4); // 1 BQ1 element, Fundamental Solution VE
    addMatrixColumns(mEl1BQ1fsVe, mElBQ1fsVEu);

    printMatrix("Test 14: 4 BQ4 with Fund Sol W:", mElBQ4fsW, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol W:", mElBQ8fsW, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol W:", mEl1BQ1fsW, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol V:", mElBQ4fsV, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol V:", mElBQ8fsV, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol V:", mEl1BQ1fsV, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol WE:", mElBQ4fsWe, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol WE:", mElBQ8fsWe, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol WE:", mEl1BQ1fsWe, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol VE:", mElBQ4fsVe, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol VE:", mElBQ8fsVe, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol VE:", mEl1BQ1fsVe, false);

    compareTwoMatrices(mElBQ4fsW, mElBQ8fsW, 1e-11, print);
    compareTwoMatrices(mElBQ4fsW, mEl1BQ1fsW, 1e-11, print);

    compareTwoMatrices(mElBQ4fsV, mElBQ8fsV, 1e-11, print);
    compareTwoMatrices(mElBQ4fsV, mEl1BQ1fsV, 1e-11, print);

    compareTwoMatrices(mElBQ4fsWe, mElBQ8fsWe, 1e-11, print);
    compareTwoMatrices(mElBQ4fsWe, mEl1BQ1fsWe, 1e-11, print);

    compareTwoMatrices(mElBQ4fsVe, mElBQ8fsVe, 1e-11, print);
    compareTwoMatrices(mElBQ4fsVe, mEl1BQ1fsVe, 1e-11, print);

  }

  /**
   * initModel.
   **/
  private void initModel() {

    for (int i = 0; i < model.getElementsList().size(); i++) {
      model.getElementsList().get(i).setAnalysisModel(am);
      model.getElementsList().get(i).setProblemDriver(problemDriver);
    }
    model.init();

  }

  /**
   * Verify two vectors with an error margin.
   * @param v1 reference vector.
   * @param v2 test vector.
   * @param e precision [unit].
   * @param print display on console, true or false.
   */
  private void compareTwoVectors(IVector v1, IVector v2, double e, boolean print) {
    TestCase.assertEquals("error", v1.getSize(), v2.getSize());
    for (int i = 0; i < v1.getSize(); i++) {
      double d1 = v1.getElement(i);
      double d2 = v2.getElement(i);
      if (print) {
        DecimalFormat exp = new DecimalFormat("0E00");
        if (Math.abs(d1) > 1e-10) {
          System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t");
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
    if (print) {
      System.out.print("\n");
    }
  }

  /**
   * Verify two matrices with an error margin.
   * @param m1 reference matrix.
   * @param m2 test matrix.
   * @param e precision [unit].
   * @param print display on console, true or false.
   */
  private void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {
    TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
    TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        double d1 = m1.getElement(i, j);
        double d2 = m2.getElement(i, j);
        if (print) {
          DecimalFormat exp = new DecimalFormat("0E00");
          if (Math.abs(d1) > e) {
            System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t");
          } else {
            System.out.print(exp.format(0) + "\t");
          }
        }
        if (Math.abs(d1) > e) {
          TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), e);
        } else {
          TestCase.assertEquals("error", 0.0, d2, e);
        }
      }
    }
    if (print) {
      System.out.print("\n");
    }
  }

  /**
   * Print a matrix in console.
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
   * Print a matrix in console.
   * @param a String
   * @param m Matrix
   * @param print display on console, true or false.
   */
  public void printMatrix(String a, IMatrix m, boolean print) {
    if (print) {
      System.out.print("\n" + a + "\n");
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

}