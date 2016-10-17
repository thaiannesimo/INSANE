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
import junit.framework.TestCase;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A test of the equivalence of integrations.
 * 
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

  /**  */
  @Override
  public void setUp() {

    problemDriver.setFundamentalSolution(fs);
    problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.CLASSICAL,
        BemProblemDriver.CLASSICAL);
    problemDriver.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.CLASSICAL,
        BemProblemDriver.CLASSICAL);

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
   * This test creates two continuous one dimensional elements, one with linear
   * (2 nodes) and the other with quadratic (3 nodes) approximation, and compare
   * their regular integration with two analogous, but arbitrarily
   * discontinuous, elements.
   */
  public void testEquivalence1() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eLC = new BemElement();
    eLC.setLabel("eLC");
    model.add(eLC);
    eLC.setShape(model.getShape("BL2"));
    BemElement eLD = new BemElement();
    eLD.setLabel("eLD");
    model.add(eLD);
    eLD.setShape(model.getShape("BL2"));
    eLC.addNode(nc1);
    eLD.addNode(nc1);
    eLC.addNode(nc2);
    eLD.addNode(nc2);

    BemElement eQC = new BemElement();
    eQC.setLabel("eQC");
    model.add(eQC);
    eQC.setShape(model.getShape("BL3"));
    BemElement eQD = new BemElement();
    eQD.setLabel("eQD");
    model.add(eQD);
    eQD.setShape(model.getShape("BL3"));
    eQC.addNode(nc1);
    eQD.addNode(nc1);
    eQC.addNode(nc2);
    eQD.addNode(nc2);
    eQC.addNode(nc3);
    eQD.addNode(nc3);

    eLD.setElementValues(BemElement.LAMBDA, new double[] { 0.62, 0.13 });
    eQD.setElementValues(BemElement.LAMBDA, new double[] { 0.98, 0.83 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.T, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLC1", kernel, eLC, cp1, fs);
    regular.integrate(coefficientsMap, "ieLC2", kernel, eLC, cp2, fs);
    regular.integrate(coefficientsMap, "ieLD1", kernel, eLD, cp1, fs);
    regular.integrate(coefficientsMap, "ieLD2", kernel, eLD, cp2, fs);

    IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
    IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

    compareTwoMatrices(ieLCmat, ieLDmat, 1e-8, print);

    regular.integrate(coefficientsMap, "ieQC1", kernel, eQC, cp1, fs);
    regular.integrate(coefficientsMap, "ieQC2", kernel, eQC, cp2, fs);
    regular.integrate(coefficientsMap, "ieQD1", kernel, eQD, cp1, fs);
    regular.integrate(coefficientsMap, "ieQD2", kernel, eQD, cp2, fs);

    IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
    IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

    compareTwoMatrices(ieQCmat, ieQDmat, 1e-8, print);

  }

  /**
   * This test creates two continuous quadrilateral internal elements, one with
   * linear (4 nodes) and the other with quadratic (8 nodes) approximation, and
   * compare their regular integration with two analogous, but arbitrarily
   * discontinuous, elements.
   */
  public void testEquivalence2() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eLC = new BemElement();
    eLC.setLabel("eLC");
    model.add(eLC);
    eLC.setShape(model.getShape("BQ4"));
    BemElement eLD = new BemElement();
    eLD.setLabel("eLD");
    model.add(eLD);
    eLD.setShape(model.getShape("BQ4"));
    eLC.addNode(nc1);
    eLD.addNode(nc1);
    eLC.addNode(nc2);
    eLD.addNode(nc2);
    eLC.addNode(nc3);
    eLD.addNode(nc3);
    eLC.addNode(nc4);
    eLD.addNode(nc4);

    BemElement eQC = new BemElement();
    eQC.setLabel("eQC");
    model.add(eQC);
    eQC.setShape(model.getShape("BQ8"));
    BemElement eQD = new BemElement();
    eQD.setLabel("eQD");
    model.add(eQD);
    eQD.setShape(model.getShape("BQ8"));
    eQC.addNode(nc1);
    eQD.addNode(nc1);
    eQC.addNode(nc2);
    eQD.addNode(nc2);
    eQC.addNode(nc3);
    eQD.addNode(nc3);
    eQC.addNode(nc4);
    eQD.addNode(nc4);
    eQC.addNode(nc5);
    eQD.addNode(nc5);
    eQC.addNode(nc6);
    eQD.addNode(nc6);
    eQC.addNode(nc7);
    eQD.addNode(nc7);
    eQC.addNode(nc8);
    eQD.addNode(nc8);

    eLD.setElementValues(BemElement.LAMBDA, new double[] { 0.41, 0.62, 0.25, 0.13 });
    eQD.setElementValues(BemElement.LAMBDA, new double[] { 0.37, 0.15, 1.0, 0.73 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLC1", kernel, eLC, cp1, fs);
    regular.integrate(coefficientsMap, "ieLC2", kernel, eLC, cp2, fs);
    regular.integrate(coefficientsMap, "ieLD1", kernel, eLD, cp1, fs);
    regular.integrate(coefficientsMap, "ieLD2", kernel, eLD, cp2, fs);

    IMatrix ieLCmat = coefficientsMap.get("ieLC1").add2(coefficientsMap.get("ieLC2"));
    IMatrix ieLDmat = coefficientsMap.get("ieLD1").add2(coefficientsMap.get("ieLD2"));

    compareTwoMatrices(ieLCmat, ieLDmat, 1e-12, print);

    regular.integrate(coefficientsMap, "ieQC1", kernel, eQC, cp1, fs);
    regular.integrate(coefficientsMap, "ieQC2", kernel, eQC, cp2, fs);
    regular.integrate(coefficientsMap, "ieQD1", kernel, eQD, cp1, fs);
    regular.integrate(coefficientsMap, "ieQD2", kernel, eQD, cp2, fs);

    IMatrix ieQCmat = coefficientsMap.get("ieQC1").add2(coefficientsMap.get("ieQC2"));
    IMatrix ieQDmat = coefficientsMap.get("ieQD1").add2(coefficientsMap.get("ieQD2"));

    compareTwoMatrices(ieQCmat, ieQDmat, 1e-12, print);

  }

  /**
   * This test creates one discontinuous quadrilateral linear internal element,
   * and compare its singular integrations (weak and strong) with two
   * equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence3() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName()
          + "\n------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieLa1", kernel, eLa, cp1, fs);
    regular.integrate(coefficientsMap, "ieLa2", kernel, eLa, cp2, fs);
    regular.integrate(coefficientsMap, "ieLb1", kernel, eLb, cp1, fs);
    regular.integrate(coefficientsMap, "ieLb2", kernel, eLb, cp2, fs);

    IMatrix ieLabmat = coefficientsMap.get("ieLa1").add2(coefficientsMap.get("ieLa2"))
        .add2(coefficientsMap.get("ieLb1")).add2(coefficientsMap.get("ieLb2"));

    regular.integrate(coefficientsMap, "ieLc1", kernel, eLc, cp1, fs);
    regular.integrate(coefficientsMap, "ieLc2", kernel, eLc, cp2, fs);

    IMatrix ieLcmat = coefficientsMap.get("ieLc1").add2(coefficientsMap.get("ieLc2"));

    compareTwoMatrices(ieLabmat, ieLcmat, 1e-10, print);

  }

  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================

  /**
   * This test creates one discontinuous quadrilateral linear internal element,
   * and compare its singular integrations (weak and strong) with two
   * equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence4() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName()
          + "\n------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eLD = new BemElement();
    eLD.setInternal(true);
    eLD.setLabel("eLD");
    model.add(eLD);
    eLD.setShape(model.getShape("BQ4"));
    BemElement eLL = new BemElement();
    eLL.setInternal(true);
    eLL.setLabel("eLL");
    model.add(eLL);
    eLL.setShape(model.getShape("BQ4"));
    BemElement eLR = new BemElement();
    eLR.setInternal(true);
    eLR.setLabel("eLR");
    model.add(eLR);
    eLR.setShape(model.getShape("BQ4"));
    eLD.addNode(nc1);
    eLD.addNode(nc2);
    eLD.addNode(nc3);
    eLD.addNode(nc4);
    eLD.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLL.addNode(nc1);
    eLL.addNode(nd6);
    eLL.addNode(nd7);
    eLL.addNode(nc4);
    eLL.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLR.addNode(nd6);
    eLR.addNode(nc2);
    eLR.addNode(nc3);
    eLR.addNode(nd7);
    eLR.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    eLD.setElementValues(BemElement.LAMBDA, new double[] { 0.452, 1.0, 1.0, 1.0 });

    BemElement[] es = new BemElement[] { eLL, eLR };

    // ---------------------------------------------------------------------------------------

    // Arbitrary PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD.

    double[][] eLDvalues = new double[][] { { 20.0, +50.0, 10.0, 10.0 }, { 10.0, -30.0, 15.0, 10.0 },
        { 40.0, -20.0, 18.0, 10.0 }, { 60.0, +10.0, 12.0, 10.0 } };
    setNodalValuesForInternalElementField(eLD, eLDvalues);

    setInternalElementFieldNodalValues(eLL, eLD,
        new double[][] { { -1.000, -1.0 }, { -0.452, -1.0 }, { -0.452, +1.0 }, { -1.000, +1.0 } });
    setInternalElementFieldNodalValues(eLR, eLD,
        new double[][] { { -0.452, -1.0 }, { +1.000, -1.0 }, { +1.000, +1.0 }, { -0.452, +1.0 } });

    // ---------------------------------------------------------------------------------------

    initModel();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);

    // ---------------------------------------------------------------------------------------

    // These verifications consider the property that if a uniform field is
    // considered, the simple summation of the nodal contributions in both cases
    // must be equal.

    auxTestEquivalenceUniformField(cp1, eLD, es, 1e+9);
    auxTestEquivalenceUniformField(cp2, eLD, es, 1e+9);
    auxTestEquivalenceUniformField(cpb1, eLD, es, 1e-9);
    auxTestEquivalenceUniformField(cpb2, eLD, es, 1e-9);
    auxTestEquivalenceUniformField(cpb3, eLD, es, 1e-9);
    auxTestEquivalenceUniformField(cpb4, eLD, es, 1e-9);

    // ---------------------------------------------------------------------------------------

    // These verifications consider the above defined arbitrary field.

    auxTestEquivalenceDeterminedField(cp1, eLD, es, 1e-9);
    auxTestEquivalenceDeterminedField(cp2, eLD, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb1, eLD, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb2, eLD, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb3, eLD, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb4, eLD, es, 1e-9);

    // ---------------------------------------------------------------------------------------

  }

  /**
   * This test creates one discontinuous quadrilateral linear internal element,
   * and compare its singular integrations (weak and strong) with four
   * equivalent, but continuous, linear quadrilaterals.
   */
  public void testEquivalence5() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName()
          + "\n------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement elmd = new BemElement();
    elmd.setInternal(true);
    elmd.setLabel("elmd");
    model.add(elmd);
    elmd.setShape(model.getShape("BQ4"));
    BemElement eLDL = new BemElement();
    eLDL.setInternal(true);
    eLDL.setLabel("eLDL");
    model.add(eLDL);
    eLDL.setShape(model.getShape("BQ4"));
    BemElement eLDR = new BemElement();
    eLDR.setInternal(true);
    eLDR.setLabel("eLDR");
    model.add(eLDR);
    eLDR.setShape(model.getShape("BQ4"));
    BemElement eLUR = new BemElement();
    eLUR.setInternal(true);
    eLUR.setLabel("eLUR");
    model.add(eLUR);
    eLUR.setShape(model.getShape("BQ4"));
    BemElement eLUL = new BemElement();
    eLUL.setInternal(true);
    eLUL.setLabel("eLUL");
    model.add(eLUL);
    eLUL.setShape(model.getShape("BQ4"));
    elmd.addNode(nc1);
    elmd.addNode(nc2);
    elmd.addNode(nc3);
    elmd.addNode(nc4);
    elmd.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLDL.addNode(nc1);
    eLDL.addNode(nc5);
    eLDL.addNode(nc9);
    eLDL.addNode(nc8);
    eLDL.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLDR.addNode(nc5);
    eLDR.addNode(nc2);
    eLDR.addNode(nc6);
    eLDR.addNode(nc9);
    eLDR.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLUR.addNode(nc9);
    eLUR.addNode(nc6);
    eLUR.addNode(nc3);
    eLUR.addNode(nc7);
    eLUR.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    eLUL.addNode(nc8);
    eLUL.addNode(nc9);
    eLUL.addNode(nc7);
    eLUL.addNode(nc4);
    eLUL.setFieldLabel(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    elmd.setElementValues(BemElement.LAMBDA, new double[] { 1.0, 0.2253, 0.5779, 1.0 });

    BemElement[] es = new BemElement[] { eLDL, eLDR, eLUR, eLUL };

    // ---------------------------------------------------------------------------------------

    // Arbitrary PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD.

    double[][] eLDvalues = new double[][] { { 20.0, +50.0, 10.0, 10.0 }, { 10.0, -30.0, 15.0, 10.0 },
        { 40.0, -20.0, 18.0, 10.0 }, { 60.0, +10.0, 12.0, 10.0 } };
    setNodalValuesForInternalElementField(elmd, eLDvalues);

    setInternalElementFieldNodalValues(eLDL, elmd,
        new double[][] { { -1.0000, -1.0000 }, { +0.2253, -1.0000 }, { +0.2253, -0.5779 }, { -1.0000, -0.5779 } });
    setInternalElementFieldNodalValues(eLDR, elmd,
        new double[][] { { +0.2253, -1.0000 }, { +1.0000, -1.0000 }, { +1.0000, -0.5779 }, { +0.2253, -0.5779 } });
    setInternalElementFieldNodalValues(eLUR, elmd,
        new double[][] { { +0.2253, -0.5779 }, { +1.0000, -0.5779 }, { +1.0000, +1.0000 }, { +0.2253, +1.0000 } });
    setInternalElementFieldNodalValues(eLUL, elmd,
        new double[][] { { -1.0000, -0.5779 }, { +0.2253, -0.5779 }, { +0.2253, +1.0000 }, { -1.0000, +1.0000 } });

    // ---------------------------------------------------------------------------------------

    initModel();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(64);

    // ---------------------------------------------------------------------------------------

    // These verifications consider the property that if a uniform field is
    // considered, the simple summation of the nodal contributions in both cases
    // must be equal.

    auxTestEquivalenceUniformField(cp1, elmd, es, 1e+9);
    auxTestEquivalenceUniformField(cpb1, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb2, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb3, elmd, es, 1e-9);
    auxTestEquivalenceUniformField(cpb4, elmd, es, 1e-9);

    // ---------------------------------------------------------------------------------------

    // These verifications consider the above defined arbitrary field.

    auxTestEquivalenceDeterminedField(cp1, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb1, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb2, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb3, elmd, es, 1e-9);
    auxTestEquivalenceDeterminedField(cpb4, elmd, es, 1e-9);

    // ---------------------------------------------------------------------------------------

  }

  // ======================================================================================================================================================
  // ======================================================================================================================================================

  /**
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param es A BemElement[].
   * @param tol A double.
   */
  private void auxTestEquivalenceUniformField(BemNode cp, BemElement e, BemElement[] es, double tol) {

    IMatrix eWLDm = new IMatrix(2, 4);
    IMatrix eSLDm = new IMatrix(4, 4);
    IMatrix eWLLDm = new IMatrix(2, 4);
    IMatrix eSLLDm = new IMatrix(4, 4);

    auxTestDomainWeaklyStronglyIntegration(cp, e, eWLDm, eSLDm);
    for (int i = 0; i < es.length; i++) {
      auxTestDomainWeaklyStronglyIntegration(cp, es[i], eWLLDm, eSLLDm);
    }

    compareTwoMatrices(eWLDm, eWLLDm, tol, print);
    compareTwoMatrices(eSLDm, eSLLDm, tol, print);

  }

  /**
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param es A BemElement[].
   * @param tol A double.
   */
  private void auxTestEquivalenceDeterminedField(BemNode cp, BemElement e, BemElement[] es, double tol) {

    IVector eWLDv = new IVector(2);
    IVector eSLDv = new IVector(4);
    IVector eWLLDv = new IVector(2);
    IVector eSLLDv = new IVector(4);

    auxTestDomainWeaklyStronglyIntegration(cp, e, eWLDv, eSLDv);
    for (int i = 0; i < es.length; i++) {
      auxTestDomainWeaklyStronglyIntegration(cp, es[i], eWLLDv, eSLLDv);
    }

    compareTwoVectors(eWLDv, eWLLDv, tol, print);
    compareTwoVectors(eSLDv, eSLLDv, tol, print);

  }

  /**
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
   * @param cp A BemNode.
   * @param e A BemElement.
   * @param v1 A IVector.
   * @param v2 A IVector.
   */
  private void auxTestDomainWeaklyStronglyIntegration(BemNode cp, BemElement e, IVector v1, IVector v2) {

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    e.getC(cp, coefficientsMap, BemElement.FIRST_BIE + BemElement.SECOND_BIE);
    multipleCoefficientAndFieldValueMatrices(v1, coefficientsMap.get(BemElement.FIRST_BIE + BemElement.THIRD_KERNEL),
        getInternalElementFieldNodalValues(e));
    multipleCoefficientAndFieldValueMatrices(v2, coefficientsMap.get(BemElement.SECOND_BIE + BemElement.THIRD_KERNEL),
        getInternalElementFieldNodalValues(e));

  }

  /**
   * Sums the sub-matrices of m in the repository matrix res.
   * 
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
   * Evaluates and sets the element internal field nodal values based on an
   * reference internal element. It is used when initializing discontinuous
   * internal elements in order to defined the internal field correct nodal
   * values for the newly created incidences.
   * 
   * @param be The element to be changed.
   * @param ref The reference element.
   * @param naturalNodalCoords The natural coordinates of 'be' element
   *          incidences using the reference element axes system of natural
   *          coordinates.
   */
  private void setInternalElementFieldNodalValues(BemElement be, BemElement ref, double[][] naturalNodalCoords) {

    double[][] eLRvalues = getInternalElementFieldNodalValues(ref, naturalNodalCoords);
    setNodalValuesForInternalElementField(be, eLRvalues);

  }

  /**
   * Sets the given values as the given element internal field nodal values.
   * 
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
   * Evaluates and returns an set of element internal field nodal values based
   * on an reference internal element. It is used when initializing
   * discontinuous internal elements in order to defined the internal field
   * correct nodal values for the newly created incidences.
   * 
   * @param ref The reference element.
   * @param naturalNodalCoords The natural coordinates in which the internal
   *          field is to be evaluated. Using the reference element axes system
   *          of natural coordinates.
   * @return An IMatrix.
   */
  private static double[][] getInternalElementFieldNodalValues(BemElement ref, double[][] naturalNodalCoords) {

    double[][] refNodalValues = getInternalElementFieldNodalValues(ref).getMatrix();

    return new double[][] {
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[0], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[1], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[2], refNodalValues, ref.getShiftLambda()),
        ref.getElementFieldApproximatedPointValue(naturalNodalCoords[3], refNodalValues, ref.getShiftLambda()) };

  }

  /**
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

  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================
  // ======================================================================================================================================================

  /**  */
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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eQLC = new BemElement();
    eQLC.setLabel("eQLC");
    model.add(eQLC);
    eQLC.setShape(model.getShape("BQ4"));
    BemElement eQLD = new BemElement();
    eQLD.setLabel("eQLD");
    model.add(eQLD);
    eQLD.setShape(model.getShape("BQ4"));
    eQLC.addNode(nc1);
    eQLD.addNode(nc1);
    eQLC.addNode(nc2);
    eQLD.addNode(nc2);
    eQLC.addNode(nc3);
    eQLD.addNode(nc3);
    eQLC.addNode(nc4);
    eQLD.addNode(nc4);

    BemElement eTLC1 = new BemElement();
    eTLC1.setLabel("eTLC1");
    model.add(eTLC1);
    eTLC1.setShape(model.getShape("BT3"));
    BemElement eTLC2 = new BemElement();
    eTLC2.setLabel("eTLC2");
    model.add(eTLC2);
    eTLC2.setShape(model.getShape("BT3"));
    eTLC1.addNode(nc1);
    eTLC1.addNode(nc2);
    eTLC1.addNode(nc3);
    eTLC2.addNode(nc3);
    eTLC2.addNode(nc4);
    eTLC2.addNode(nc1);

    eQLD.setElementValues(BemElement.LAMBDA, new double[] { 0.41, 0.62, 0.25, 0.13 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator qRegular = new BemRegularIntegrator();
    BemIntegrator tRegular = new BemRegularTriangularElementsIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    qRegular.integrate(coefficientsMap, "ieQLC1", kernel, eQLC, cp1, fs);
    qRegular.integrate(coefficientsMap, "ieQLC2", kernel, eQLC, cp2, fs);
    qRegular.integrate(coefficientsMap, "ieQLD1", kernel, eQLD, cp1, fs);
    qRegular.integrate(coefficientsMap, "ieQLD2", kernel, eQLD, cp2, fs);

    IMatrix ieQLCmat = coefficientsMap.get("ieQLC1").add2(coefficientsMap.get("ieQLC2"));
    IMatrix ieQLDmat = coefficientsMap.get("ieQLD1").add2(coefficientsMap.get("ieQLD2"));

    if (print) {
      System.out.println("Testing Linear Quadrilateral Continuous and Discontinuous elements:" + "\n");
    }

    compareTwoMatrices(ieQLCmat, ieQLDmat, 1e-12, print);

    tRegular.integrate(coefficientsMap, "ieTLC1cp1", kernel, eTLC1, cp1, fs);
    tRegular.integrate(coefficientsMap, "ieTLC2cp1", kernel, eTLC2, cp1, fs);
    tRegular.integrate(coefficientsMap, "ieTLC1cp2", kernel, eTLC1, cp2, fs);
    tRegular.integrate(coefficientsMap, "ieTLC2cp2", kernel, eTLC2, cp2, fs);

    IMatrix ie2TLCcp1 = coefficientsMap.get("ieTLC1cp1").add2(coefficientsMap.get("ieTLC2cp1"));
    IMatrix ie2TLCcp2 = coefficientsMap.get("ieTLC1cp2").add2(coefficientsMap.get("ieTLC2cp2"));

    IMatrix ie2TLCmat = ie2TLCcp1.add2(ie2TLCcp2);

    if (print) {
      System.out.println(
          "\n\n" + "Testing Linear Quadrilateral Continuous and Two Linear Triangular Continuous elements:" + "\n");
    }

    compareTwoMatrices(ieQLCmat, ie2TLCmat, 1e-8, print);

    if (print) {
      System.out.println(
          "\n\n" + "Testing Linear Quadrilateral Discontinuous and Two Linear Triangular Continuous elements:" + "\n");
    }

    compareTwoMatrices(ieQLDmat, ie2TLCmat, 1e-8, print);

  }

  /**  */
  public void testEquivalence7() {

    // This test creates two triangular linear elements,
    // one continuous and another discontinuous,
    // and compares their regular integrations.

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eTLC = new BemElement();
    eTLC.setLabel("eTLC");
    model.add(eTLC);
    eTLC.setShape(model.getShape("BT3"));
    BemElement eTLD = new BemElement();
    eTLD.setLabel("eTLD");
    model.add(eTLD);
    eTLD.setShape(model.getShape("BT3"));
    eTLC.addNode(nc1);
    eTLC.addNode(nc2);
    eTLC.addNode(nc3);
    eTLD.addNode(nc1);
    eTLD.addNode(nc2);
    eTLD.addNode(nc3);

    eTLD.setElementValues(BemElement.LAMBDA, new double[] { 0.2, 0.16, 0.34 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularTriangularElementsIntegrator();

    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieTLC1", kernel, eTLC, cp1, fs);
    regular.integrate(coefficientsMap, "ieTLC2", kernel, eTLC, cp2, fs);
    regular.integrate(coefficientsMap, "ieTLD1", kernel, eTLD, cp1, fs);
    regular.integrate(coefficientsMap, "ieTLD2", kernel, eTLD, cp2, fs);

    IMatrix ieTLCmat = coefficientsMap.get("ieTLC1").add2(coefficientsMap.get("ieTLC2"));
    IMatrix ieTLDmat = coefficientsMap.get("ieTLD1").add2(coefficientsMap.get("ieTLD2"));

    compareTwoMatrices(ieTLCmat, ieTLDmat, 1e-12, print);

  }

  /**  */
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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eTLC1 = new BemElement();
    eTLC1.setLabel("eTLC1");
    model.add(eTLC1);
    eTLC1.setShape(model.getShape("BT3"));
    eTLC1.addNode(nc1);
    eTLC1.addNode(nc2);
    eTLC1.addNode(nc3);
    BemElement eTLC2 = new BemElement();
    eTLC2.setLabel("eTLC2");
    model.add(eTLC2);
    eTLC2.setShape(model.getShape("BT3"));
    eTLC2.addNode(nc3);
    eTLC2.addNode(nc4);
    eTLC2.addNode(nc1);
    BemElement eQLC = new BemElement();
    eQLC.setLabel("eQLC");
    model.add(eQLC);
    eQLC.setShape(model.getShape("BQ4"));
    eQLC.addNode(nc1);
    eQLC.addNode(nc2);
    eQLC.addNode(nc3);
    eQLC.addNode(nc4);

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator weaklyT1 = new Weakly2DSemiAnalyticalTelles();
    BemIntegrator weaklyT2 = new Weakly2DTriangularElements();
    BemIntegrator weaklyQ = new Weakly2D3DLachatWatson();

    IMatrix eT1wT1nc1 = weaklyT1.integrate(FundamentalSolution.E, eTLC1, nc1, fs);
    IMatrix eT1wT1nc3 = weaklyT1.integrate(FundamentalSolution.E, eTLC1, nc3, fs);
    IMatrix eT1wT1 = eT1wT1nc1.add2(eT1wT1nc3);
    IMatrix eT2wT1nc1 = weaklyT1.integrate(FundamentalSolution.E, eTLC2, nc1, fs);
    IMatrix eT2wT1nc3 = weaklyT1.integrate(FundamentalSolution.E, eTLC2, nc3, fs);
    IMatrix eT2wT1 = eT2wT1nc1.add2(eT2wT1nc3);
    IMatrix eTwT1 = new IMatrix(2, 16);
    eTwT1.add(eT1wT1.getMatrix(0, 0, 2, 4), 0, 0);
    eTwT1.add(eT1wT1.getMatrix(0, 4, 2, 8), 0, 4);
    eTwT1.add(eT1wT1.getMatrix(0, 8, 2, 12), 0, 8);
    eTwT1.add(eT2wT1.getMatrix(0, 0, 2, 4), 0, 8);
    eTwT1.add(eT2wT1.getMatrix(0, 4, 2, 8), 0, 12);
    eTwT1.add(eT2wT1.getMatrix(0, 8, 2, 12), 0, 0);

    IMatrix eT1wT2nc1 = weaklyT2.integrate(FundamentalSolution.E, eTLC1, nc1, fs);
    IMatrix eT1wT2nc3 = weaklyT2.integrate(FundamentalSolution.E, eTLC1, nc3, fs);
    IMatrix eT1wT2 = eT1wT2nc1.add2(eT1wT2nc3);
    IMatrix eT2wT2nc1 = weaklyT2.integrate(FundamentalSolution.E, eTLC2, nc1, fs);
    IMatrix eT2wT2nc3 = weaklyT2.integrate(FundamentalSolution.E, eTLC2, nc3, fs);
    IMatrix eT2wT2 = eT2wT2nc1.add2(eT2wT2nc3);
    IMatrix eTwT2 = new IMatrix(2, 16);
    eTwT2.add(eT1wT2.getMatrix(0, 0, 2, 4), 0, 0);
    eTwT2.add(eT1wT2.getMatrix(0, 4, 2, 8), 0, 4);
    eTwT2.add(eT1wT2.getMatrix(0, 8, 2, 12), 0, 8);
    eTwT2.add(eT2wT2.getMatrix(0, 0, 2, 4), 0, 8);
    eTwT2.add(eT2wT2.getMatrix(0, 4, 2, 8), 0, 12);
    eTwT2.add(eT2wT2.getMatrix(0, 8, 2, 12), 0, 0);

    IMatrix eQwQnc1 = weaklyQ.integrate(FundamentalSolution.E, eQLC, nc1, fs);
    IMatrix eQwQnc3 = weaklyQ.integrate(FundamentalSolution.E, eQLC, nc3, fs);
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
      System.out.println(
          "\n\n" + "Testing Weakly2DSemiAnalyticalTelles x Weakly2DTriangularElements integration classes :" + "\n");
    }
    compareTwoMatrices(eTwT1, eTwT2, 1e-8, print);

    printMatrix(eQwQ, false);
    printMatrix(eTwT1, false);
    printMatrix(eTwT2, false);

  }

  /**  */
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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eTLC1 = new BemElement();
    eTLC1.setLabel("eTLC1");
    model.add(eTLC1);
    eTLC1.setShape(model.getShape("BT3"));
    eTLC1.addNode(nc1);
    eTLC1.addNode(nc2);
    eTLC1.addNode(nc3);
    BemElement eTLC2 = new BemElement();
    eTLC2.setLabel("eTLC2");
    model.add(eTLC2);
    eTLC2.setShape(model.getShape("BT3"));
    eTLC2.addNode(nc3);
    eTLC2.addNode(nc4);
    eTLC2.addNode(nc1);
    BemElement eTLC3 = new BemElement();
    eTLC3.setLabel("eTLC3");
    model.add(eTLC3);
    eTLC3.setShape(model.getShape("BT3"));
    eTLC3.addNode(nc1);
    eTLC3.addNode(nc4);
    eTLC3.addNode(nc5);
    BemElement eTLC4 = new BemElement();
    eTLC4.setLabel("eTLC4");
    model.add(eTLC4);
    eTLC4.setShape(model.getShape("BT3"));
    eTLC4.addNode(nc5);
    eTLC4.addNode(nc6);
    eTLC4.addNode(nc1);
    BemElement eTLC5 = new BemElement();
    eTLC5.setLabel("eTLC5");
    model.add(eTLC5);
    eTLC5.setShape(model.getShape("BT3"));
    eTLC5.addNode(nc1);
    eTLC5.addNode(nc6);
    eTLC5.addNode(nc7);
    BemElement eTLC6 = new BemElement();
    eTLC6.setLabel("eTLC6");
    model.add(eTLC6);
    eTLC6.setShape(model.getShape("BT3"));
    eTLC6.addNode(nc7);
    eTLC6.addNode(nc8);
    eTLC6.addNode(nc1);
    BemElement eTLC7 = new BemElement();
    eTLC7.setLabel("eTLC7");
    model.add(eTLC7);
    eTLC7.setShape(model.getShape("BT3"));
    eTLC7.addNode(nc1);
    eTLC7.addNode(nc8);
    eTLC7.addNode(nc9);
    BemElement eTLC8 = new BemElement();
    eTLC8.setLabel("eTLC8");
    model.add(eTLC8);
    eTLC8.setShape(model.getShape("BT3"));
    eTLC8.addNode(nc9);
    eTLC8.addNode(nc2);
    eTLC8.addNode(nc1);

    BemElement eQLC1 = new BemElement();
    eQLC1.setLabel("eQLC1");
    model.add(eQLC1);
    eQLC1.setShape(model.getShape("BQ4"));
    eQLC1.addNode(nc1);
    eQLC1.addNode(nc2);
    eQLC1.addNode(nc3);
    eQLC1.addNode(nc4);
    BemElement eQLC2 = new BemElement();
    eQLC2.setLabel("eQLC2");
    model.add(eQLC2);
    eQLC2.setShape(model.getShape("BQ4"));
    eQLC2.addNode(nc1);
    eQLC2.addNode(nc4);
    eQLC2.addNode(nc5);
    eQLC2.addNode(nc6);
    BemElement eQLC3 = new BemElement();
    eQLC3.setLabel("eQLC3");
    model.add(eQLC3);
    eQLC3.setShape(model.getShape("BQ4"));
    eQLC3.addNode(nc1);
    eQLC3.addNode(nc6);
    eQLC3.addNode(nc7);
    eQLC3.addNode(nc8);
    BemElement eQLC4 = new BemElement();
    eQLC4.setLabel("eQLC4");
    model.add(eQLC4);
    eQLC4.setShape(model.getShape("BQ4"));
    eQLC4.addNode(nc1);
    eQLC4.addNode(nc8);
    eQLC4.addNode(nc9);
    eQLC4.addNode(nc2);

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator stronglyT1 = new Strongly2DSemiAnalyticalTelles();
    BemIntegrator stronglyT2 = new Strongly2DTriangularElements();
    BemIntegrator stronglyQ = new Strongly2D3DGaoDavies();

    IMatrix eT1 = new IMatrix(4, 4);
    IMatrix eT2 = new IMatrix(4, 4);
    IMatrix eQ = new IMatrix(4, 4);

    IMatrix eT1sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC1, nc1, fs);
    IMatrix eT2sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC2, nc1, fs);
    IMatrix eT3sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC3, nc1, fs);
    IMatrix eT4sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC4, nc1, fs);
    IMatrix eT5sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC5, nc1, fs);
    IMatrix eT6sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC6, nc1, fs);
    IMatrix eT7sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC7, nc1, fs);
    IMatrix eT8sT1 = stronglyT1.integrate(FundamentalSolution.W, eTLC8, nc1, fs);

    IMatrix eT1sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC1, nc1, fs);
    IMatrix eT2sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC2, nc1, fs);
    IMatrix eT3sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC3, nc1, fs);
    IMatrix eT4sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC4, nc1, fs);
    IMatrix eT5sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC5, nc1, fs);
    IMatrix eT6sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC6, nc1, fs);
    IMatrix eT7sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC7, nc1, fs);
    IMatrix eT8sT2 = stronglyT2.integrate(FundamentalSolution.W, eTLC8, nc1, fs);

    IMatrix eQ1sQ = stronglyQ.integrate(FundamentalSolution.W, eQLC1, nc1, fs);
    IMatrix eQ2sQ = stronglyQ.integrate(FundamentalSolution.W, eQLC2, nc1, fs);
    IMatrix eQ3sQ = stronglyQ.integrate(FundamentalSolution.W, eQLC3, nc1, fs);
    IMatrix eQ4sQ = stronglyQ.integrate(FundamentalSolution.W, eQLC4, nc1, fs);

    addMatrixColumns(eT1, eT1sT1);
    addMatrixColumns(eT1, eT2sT1);
    addMatrixColumns(eT1, eT3sT1);
    addMatrixColumns(eT1, eT4sT1);
    addMatrixColumns(eT1, eT5sT1);
    addMatrixColumns(eT1, eT6sT1);
    addMatrixColumns(eT1, eT7sT1);
    addMatrixColumns(eT1, eT8sT1);

    addMatrixColumns(eT2, eT1sT2);
    addMatrixColumns(eT2, eT2sT2);
    addMatrixColumns(eT2, eT3sT2);
    addMatrixColumns(eT2, eT4sT2);
    addMatrixColumns(eT2, eT5sT2);
    addMatrixColumns(eT2, eT6sT2);
    addMatrixColumns(eT2, eT7sT2);
    addMatrixColumns(eT2, eT8sT2);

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
      System.out.println("\n\n"
          + "Testing Strongly2DSemiAnalyticalTelles x Strongly2DTriangularElements integration classes :" + "\n");
    }
    compareTwoMatrices(eT1, eT2, 1e-8, print);

    printMatrix(eT1, false);
    printMatrix(eT2, false);
    printMatrix(eQ, false);

  }

  /**  */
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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eTLD = new BemElement();
    eTLD.setLabel("eTLD");
    model.add(eTLD);
    eTLD.setShape(model.getShape("BT3"));
    eTLD.addNode(nc1);
    eTLD.addNode(nc2);
    eTLD.addNode(nc4);
    BemElement eTLC = new BemElement();
    eTLC.setLabel("eTLC");
    model.add(eTLC);
    eTLC.setShape(model.getShape("BT3"));
    eTLC.addNode(nc3);
    eTLC.addNode(nc4);
    eTLC.addNode(nc2);
    BemElement eQLD = new BemElement();
    eQLD.setLabel("eQLD");
    model.add(eQLD);
    eQLD.setShape(model.getShape("BQ4"));
    eQLD.addNode(nc1);
    eQLD.addNode(nc2);
    eQLD.addNode(nc3);
    eQLD.addNode(nc4);

    eTLD.setElementValues(BemElement.LAMBDA, new double[] { 0.15, 0.2, 0.1 });
    eQLD.setElementValues(BemElement.LAMBDA, new double[] { 0.6, 1.0, 0.8, 1.0 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator weaklyT = new Weakly2DTriangularElements();
    BemIntegrator regularT = new BemRegularTriangularElementsIntegrator();
    BemIntegrator weaklyQ = new Weakly2D3DLachatWatson();

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(64);

    IMatrix eT = new IMatrix(2, 4);
    IMatrix eQ = new IMatrix(2, 4);

    IMatrix eTD = weaklyT.integrate(FundamentalSolution.E, eTLD, cp, fs);

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    int[] kernel = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };
    regularT.integrate(coefficientsMap, "ieTC", kernel, eTLC, cp, fs);
    IMatrix eTC = coefficientsMap.get("ieTC");

    IMatrix eQD = weaklyQ.integrate(FundamentalSolution.E, eQLD, cp, fs);

    addMatrixColumns(eT, eTC);
    addMatrixColumns(eT, eTD);
    addMatrixColumns(eQ, eQD);

    compareTwoMatrices(eQ, eT, 1e-8, print);

    printMatrix(eT, false);
    printMatrix(eQ, false);

  }

  /**  */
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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    BemElement eTLD = new BemElement();
    eTLD.setLabel("eTLD");
    model.add(eTLD);
    eTLD.setShape(model.getShape("BT3"));
    eTLD.addNode(nc1);
    eTLD.addNode(nc2);
    eTLD.addNode(nc4);
    BemElement eTLC = new BemElement();
    eTLC.setLabel("eTLC");
    model.add(eTLC);
    eTLC.setShape(model.getShape("BT3"));
    eTLC.addNode(nc3);
    eTLC.addNode(nc4);
    eTLC.addNode(nc2);
    BemElement eQLD = new BemElement();
    eQLD.setLabel("eQLD");
    model.add(eQLD);
    eQLD.setShape(model.getShape("BQ4"));
    eQLD.addNode(nc1);
    eQLD.addNode(nc2);
    eQLD.addNode(nc3);
    eQLD.addNode(nc4);

    eTLD.setElementValues(BemElement.LAMBDA, new double[] { 0.15, 0.2, 0.1 });
    eQLD.setElementValues(BemElement.LAMBDA, new double[] { 0.6, 1.0, 0.8, 1.0 });

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator stronglyT = new Strongly2DTriangularElements();
    BemIntegrator regularT = new BemRegularTriangularElementsIntegrator();
    BemIntegrator stronglyQ = new Strongly2D3DGaoDavies();

    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(64);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(64);

    IMatrix eT = new IMatrix(4, 4);
    IMatrix eQ = new IMatrix(4, 4);

    IMatrix eTD = stronglyT.integrate(FundamentalSolution.W, eTLD, cp, fs);

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
    int[] kernel = new int[] { FundamentalSolution.W, BemRegularIntegrator.KERNEL };
    regularT.integrate(coefficientsMap, "ieTC", kernel, eTLC, cp, fs);
    IMatrix eTC = coefficientsMap.get("ieTC");

    IMatrix eQD = stronglyQ.integrate(FundamentalSolution.W, eQLD, cp, fs);

    addMatrixColumns(eT, eTC);
    addMatrixColumns(eT, eTD);
    addMatrixColumns(eQ, eQD);

    compareTwoMatrices(eQ, eT, 1e-7, print);

    printMatrix(eT, false);
    printMatrix(eQ, false);

  }

  /**
   * This test creates three continuous quadrilateral internal elements, one
   * constant, one linear and another quadratic, and compare their regular
   * integration.
   */
  public void testEquivalence12() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    initModel();

    // ---------------------------------------------------------------------------------------

    HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();

    BemIntegrator regular = new BemRegularIntegrator();

    int[] kernel1 = new int[] { FundamentalSolution.E, BemRegularIntegrator.KERNEL };
    int[] kernel2 = new int[] { FundamentalSolution.R, BemRegularIntegrator.KERNEL };

    regular.integrate(coefficientsMap, "ieC1s", kernel1, eC, cp1, fs);
    regular.integrate(coefficientsMap, "ieC2s", kernel1, eC, cp2, fs);
    regular.integrate(coefficientsMap, "ieC1e", kernel2, eC, cp1, fs);
    regular.integrate(coefficientsMap, "ieC2e", kernel2, eC, cp2, fs);

    IMatrix ieCSmat = coefficientsMap.get("ieC1s").add2(coefficientsMap.get("ieC2s"));
    IMatrix ieCEmat = coefficientsMap.get("ieC1e").add2(coefficientsMap.get("ieC2e"));

    regular.integrate(coefficientsMap, "ieL1s", kernel1, eL, cp1, fs);
    regular.integrate(coefficientsMap, "ieL2s", kernel1, eL, cp2, fs);
    regular.integrate(coefficientsMap, "ieL1e", kernel2, eL, cp1, fs);
    regular.integrate(coefficientsMap, "ieL2e", kernel2, eL, cp2, fs);

    IMatrix ieLSmat = coefficientsMap.get("ieL1s").add2(coefficientsMap.get("ieL2s"));
    IMatrix ieLEmat = coefficientsMap.get("ieL1e").add2(coefficientsMap.get("ieL2e"));

    regular.integrate(coefficientsMap, "ieQ1s", kernel1, eQ, cp1, fs);
    regular.integrate(coefficientsMap, "ieQ2s", kernel1, eQ, cp2, fs);
    regular.integrate(coefficientsMap, "ieQ1e", kernel2, eQ, cp1, fs);
    regular.integrate(coefficientsMap, "ieQ2e", kernel2, eQ, cp2, fs);

    IMatrix ieQSmat = coefficientsMap.get("ieQ1s").add2(coefficientsMap.get("ieQ2s"));
    IMatrix ieQEmat = coefficientsMap.get("ieQ1e").add2(coefficientsMap.get("ieQ2e"));

    compareTwoMatrices(ieCSmat, ieLSmat, 1e-12, print);
    compareTwoMatrices(ieCSmat, ieQSmat, 1e-12, print);
    compareTwoMatrices(ieCEmat, ieLEmat, 1e-12, print);
    compareTwoMatrices(ieCEmat, ieQEmat, 1e-12, print);

  }

  /**
   * In this test, a quadrilateral domain is divided in: a. Four continuous BQ4
   * internal elements; b. Four continuous BQ8 internal elements; c. Four BQ1
   * internal elements; d. One BQ1 internal element. Their weakly integrals,
   * with a cp located at domain's center are compared. Note: in (a), (b) and
   * (c), cp is a corner point for all elements, while in (d), it is the element
   * incidence.
   */
  public void testEquivalence13() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName()
          + "\n------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    problemDriver.setInitialFieldLabel(Degeneration.IVAR);

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator weakly = new Weakly2D3DLachatWatson();
    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(24);

    IMatrix mElBQ4fsE = new IMatrix(2, 4);
    IMatrix mElBQ8fsE = new IMatrix(2, 4);
    IMatrix mEl4BQ1fsE = new IMatrix(2, 4);
    IMatrix mEl1BQ1fsE = new IMatrix(2, 4);

    IMatrix mElBQ4fsR = new IMatrix(2, 4);
    IMatrix mElBQ8fsR = new IMatrix(2, 4);
    IMatrix mEl4BQ1fsR = new IMatrix(2, 4);
    IMatrix mEl1BQ1fsR = new IMatrix(2, 4);

    IMatrix mElBQ4fsEa = weakly.integrate(FundamentalSolution.E, elBQ4a, cp, fs);
    IMatrix mElBQ4fsEb = weakly.integrate(FundamentalSolution.E, elBQ4b, cp, fs);
    IMatrix mElBQ4fsEc = weakly.integrate(FundamentalSolution.E, elBQ4c, cp, fs);
    IMatrix mElBQ4fsEd = weakly.integrate(FundamentalSolution.E, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsE, mElBQ4fsEa);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEb);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEc);
    addMatrixColumns(mElBQ4fsE, mElBQ4fsEd);

    IMatrix mElBQ4fsRa = weakly.integrate(FundamentalSolution.R, elBQ4a, cp, fs);
    IMatrix mElBQ4fsRb = weakly.integrate(FundamentalSolution.R, elBQ4b, cp, fs);
    IMatrix mElBQ4fsRc = weakly.integrate(FundamentalSolution.R, elBQ4c, cp, fs);
    IMatrix mElBQ4fsRd = weakly.integrate(FundamentalSolution.R, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsR, mElBQ4fsRa);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRb);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRc);
    addMatrixColumns(mElBQ4fsR, mElBQ4fsRd);

    IMatrix mElBQ8fsEa = weakly.integrate(FundamentalSolution.E, elBQ8a, cp, fs);
    IMatrix mElBQ8fsEb = weakly.integrate(FundamentalSolution.E, elBQ8b, cp, fs);
    IMatrix mElBQ8fsEc = weakly.integrate(FundamentalSolution.E, elBQ8c, cp, fs);
    IMatrix mElBQ8fsEd = weakly.integrate(FundamentalSolution.E, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsE, mElBQ8fsEa);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEb);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEc);
    addMatrixColumns(mElBQ8fsE, mElBQ8fsEd);

    IMatrix mElBQ8fsRa = weakly.integrate(FundamentalSolution.R, elBQ8a, cp, fs);
    IMatrix mElBQ8fsRb = weakly.integrate(FundamentalSolution.R, elBQ8b, cp, fs);
    IMatrix mElBQ8fsRc = weakly.integrate(FundamentalSolution.R, elBQ8c, cp, fs);
    IMatrix mElBQ8fsRd = weakly.integrate(FundamentalSolution.R, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsR, mElBQ8fsRa);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRb);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRc);
    addMatrixColumns(mElBQ8fsR, mElBQ8fsRd);

    IMatrix mElBQ1fsEa = weakly.integrate(FundamentalSolution.E, elBQ1a, cp, fs);
    IMatrix mElBQ1fsEb = weakly.integrate(FundamentalSolution.E, elBQ1b, cp, fs);
    IMatrix mElBQ1fsEc = weakly.integrate(FundamentalSolution.E, elBQ1c, cp, fs);
    IMatrix mElBQ1fsEd = weakly.integrate(FundamentalSolution.E, elBQ1d, cp, fs);

    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEa);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEb);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEc);
    addMatrixColumns(mEl4BQ1fsE, mElBQ1fsEd);

    IMatrix mElBQ1fsRa = weakly.integrate(FundamentalSolution.R, elBQ1a, cp, fs);
    IMatrix mElBQ1fsRb = weakly.integrate(FundamentalSolution.R, elBQ1b, cp, fs);
    IMatrix mElBQ1fsRc = weakly.integrate(FundamentalSolution.R, elBQ1c, cp, fs);
    IMatrix mElBQ1fsRd = weakly.integrate(FundamentalSolution.R, elBQ1d, cp, fs);

    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRa);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRb);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRc);
    addMatrixColumns(mEl4BQ1fsR, mElBQ1fsRd);

    IMatrix mElBQ1fsEu = weakly.integrate(FundamentalSolution.E, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsE, mElBQ1fsEu);

    IMatrix mElBQ1fsRu = weakly.integrate(FundamentalSolution.R, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsR, mElBQ1fsRu);

    // ---------------------------------------------------------------------------------------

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
   * In this test, a quadrilateral domain is divided in: a. Four continuous BQ4
   * internal elements; b. Four continuous BQ8 internal elements; c. One BQ1
   * internal element. Their strongly integrals, with a cp located at domain's
   * center are compared. Note: in (a) and (b), cp is a corner point for all
   * elements, while in (c), it is the element incidence.
   */
  public void testEquivalence14() {

    if (print) {
      System.out.println("\n------------------\n" + (Thread.currentThread().getStackTrace())[1].getMethodName()
          + "\n------------------");
    }

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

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

    // ---------------------------------------------------------------------------------------

    problemDriver.setInitialFieldLabel(Degeneration.IVAR);

    initModel();

    // ---------------------------------------------------------------------------------------

    BemIntegrator strongly = new Strongly2D3DGaoDavies();
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(20);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(24);

    IMatrix mElBQ4fsW = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution
                                           // W
    IMatrix mElBQ8fsW = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution
                                           // W
    IMatrix mEl1BQ1fsW = new IMatrix(4, 4); // 1 BQ1 element, Fundamental
                                            // Solution W

    IMatrix mElBQ4fsV = new IMatrix(4, 4); // BQ4 elements, Fundamental Solution
                                           // V
    IMatrix mElBQ8fsV = new IMatrix(4, 4); // BQ8 elements, Fundamental Solution
                                           // V
    IMatrix mEl1BQ1fsV = new IMatrix(4, 4); // 1 BQ1 element, Fundamental
                                            // Solution V

    IMatrix mElBQ4fsWE = new IMatrix(4, 4); // BQ4 elements, Fundamental
                                            // Solution WE
    IMatrix mElBQ8fsWE = new IMatrix(4, 4); // BQ8 elements, Fundamental
                                            // Solution WE
    IMatrix mEl1BQ1fsWE = new IMatrix(4, 4); // 1 BQ1 element, Fundamental
                                             // Solution WE

    IMatrix mElBQ4fsVE = new IMatrix(4, 4); // BQ4 elements, Fundamental
                                            // Solution VE
    IMatrix mElBQ8fsVE = new IMatrix(4, 4); // BQ8 elements, Fundamental
                                            // Solution VE
    IMatrix mEl1BQ1fsVE = new IMatrix(4, 4); // 1 BQ1 element, Fundamental
                                             // Solution VE

    // (* BQ4 elements, Fundamental Solution W *)

    IMatrix mElBQ4fsWa = strongly.integrate(FundamentalSolution.W, elBQ4a, cp, fs);
    IMatrix mElBQ4fsWb = strongly.integrate(FundamentalSolution.W, elBQ4b, cp, fs);
    IMatrix mElBQ4fsWc = strongly.integrate(FundamentalSolution.W, elBQ4c, cp, fs);
    IMatrix mElBQ4fsWd = strongly.integrate(FundamentalSolution.W, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsW, mElBQ4fsWa);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWb);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWc);
    addMatrixColumns(mElBQ4fsW, mElBQ4fsWd);

    // (* BQ4 elements, Fundamental Solution V *)

    IMatrix mElBQ4fsVa = strongly.integrate(FundamentalSolution.V, elBQ4a, cp, fs);
    IMatrix mElBQ4fsVb = strongly.integrate(FundamentalSolution.V, elBQ4b, cp, fs);
    IMatrix mElBQ4fsVc = strongly.integrate(FundamentalSolution.V, elBQ4c, cp, fs);
    IMatrix mElBQ4fsVd = strongly.integrate(FundamentalSolution.V, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsV, mElBQ4fsVa);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVb);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVc);
    addMatrixColumns(mElBQ4fsV, mElBQ4fsVd);

    // (* BQ4 elements, Fundamental Solution WE *)

    IMatrix mElBQ4fsWEa = strongly.integrate(FundamentalSolution.WE, elBQ4a, cp, fs);
    IMatrix mElBQ4fsWEb = strongly.integrate(FundamentalSolution.WE, elBQ4b, cp, fs);
    IMatrix mElBQ4fsWEc = strongly.integrate(FundamentalSolution.WE, elBQ4c, cp, fs);
    IMatrix mElBQ4fsWEd = strongly.integrate(FundamentalSolution.WE, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsWE, mElBQ4fsWEa);
    addMatrixColumns(mElBQ4fsWE, mElBQ4fsWEb);
    addMatrixColumns(mElBQ4fsWE, mElBQ4fsWEc);
    addMatrixColumns(mElBQ4fsWE, mElBQ4fsWEd);

    // (* BQ4 elements, Fundamental Solution VE *)

    IMatrix mElBQ4fsVEa = strongly.integrate(FundamentalSolution.VE, elBQ4a, cp, fs);
    IMatrix mElBQ4fsVEb = strongly.integrate(FundamentalSolution.VE, elBQ4b, cp, fs);
    IMatrix mElBQ4fsVEc = strongly.integrate(FundamentalSolution.VE, elBQ4c, cp, fs);
    IMatrix mElBQ4fsVEd = strongly.integrate(FundamentalSolution.VE, elBQ4d, cp, fs);

    addMatrixColumns(mElBQ4fsVE, mElBQ4fsVEa);
    addMatrixColumns(mElBQ4fsVE, mElBQ4fsVEb);
    addMatrixColumns(mElBQ4fsVE, mElBQ4fsVEc);
    addMatrixColumns(mElBQ4fsVE, mElBQ4fsVEd);

    // (* BQ8 elements, Fundamental Solution W *)

    IMatrix mElBQ8fsWa = strongly.integrate(FundamentalSolution.W, elBQ8a, cp, fs);
    IMatrix mElBQ8fsWb = strongly.integrate(FundamentalSolution.W, elBQ8b, cp, fs);
    IMatrix mElBQ8fsWc = strongly.integrate(FundamentalSolution.W, elBQ8c, cp, fs);
    IMatrix mElBQ8fsWd = strongly.integrate(FundamentalSolution.W, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsW, mElBQ8fsWa);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWb);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWc);
    addMatrixColumns(mElBQ8fsW, mElBQ8fsWd);

    // (* BQ8 elements, Fundamental Solution V *)

    IMatrix mElBQ8fsVa = strongly.integrate(FundamentalSolution.V, elBQ8a, cp, fs);
    IMatrix mElBQ8fsVb = strongly.integrate(FundamentalSolution.V, elBQ8b, cp, fs);
    IMatrix mElBQ8fsVc = strongly.integrate(FundamentalSolution.V, elBQ8c, cp, fs);
    IMatrix mElBQ8fsVd = strongly.integrate(FundamentalSolution.V, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsV, mElBQ8fsVa);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVb);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVc);
    addMatrixColumns(mElBQ8fsV, mElBQ8fsVd);

    // (* BQ8 elements, Fundamental Solution WE *)

    IMatrix mElBQ8fsWEa = strongly.integrate(FundamentalSolution.WE, elBQ8a, cp, fs);
    IMatrix mElBQ8fsWEb = strongly.integrate(FundamentalSolution.WE, elBQ8b, cp, fs);
    IMatrix mElBQ8fsWEc = strongly.integrate(FundamentalSolution.WE, elBQ8c, cp, fs);
    IMatrix mElBQ8fsWEd = strongly.integrate(FundamentalSolution.WE, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsWE, mElBQ8fsWEa);
    addMatrixColumns(mElBQ8fsWE, mElBQ8fsWEb);
    addMatrixColumns(mElBQ8fsWE, mElBQ8fsWEc);
    addMatrixColumns(mElBQ8fsWE, mElBQ8fsWEd);

    // (* BQ8 elements, Fundamental Solution VE *)

    IMatrix mElBQ8fsVEa = strongly.integrate(FundamentalSolution.VE, elBQ8a, cp, fs);
    IMatrix mElBQ8fsVEb = strongly.integrate(FundamentalSolution.VE, elBQ8b, cp, fs);
    IMatrix mElBQ8fsVEc = strongly.integrate(FundamentalSolution.VE, elBQ8c, cp, fs);
    IMatrix mElBQ8fsVEd = strongly.integrate(FundamentalSolution.VE, elBQ8d, cp, fs);

    addMatrixColumns(mElBQ8fsVE, mElBQ8fsVEa);
    addMatrixColumns(mElBQ8fsVE, mElBQ8fsVEb);
    addMatrixColumns(mElBQ8fsVE, mElBQ8fsVEc);
    addMatrixColumns(mElBQ8fsVE, mElBQ8fsVEd);

    // (* BQ1 unique element, Fundamental Solutions W, V, WE and VE *)

    IMatrix mElBQ1fsWu = strongly.integrate(FundamentalSolution.W, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsW, mElBQ1fsWu);

    IMatrix mElBQ1fsVu = strongly.integrate(FundamentalSolution.V, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsV, mElBQ1fsVu);

    IMatrix mElBQ1fsWEu = strongly.integrate(FundamentalSolution.WE, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsWE, mElBQ1fsWEu);

    IMatrix mElBQ1fsVEu = strongly.integrate(FundamentalSolution.VE, elBQ1u, cp, fs);

    addMatrixColumns(mEl1BQ1fsVE, mElBQ1fsVEu);

    // ---------------------------------------------------------------------------------------

    printMatrix("Test 14: 4 BQ4 with Fund Sol W:", mElBQ4fsW, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol W:", mElBQ8fsW, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol W:", mEl1BQ1fsW, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol V:", mElBQ4fsV, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol V:", mElBQ8fsV, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol V:", mEl1BQ1fsV, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol WE:", mElBQ4fsWE, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol WE:", mElBQ8fsWE, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol WE:", mEl1BQ1fsWE, false);

    printMatrix("Test 14: 4 BQ4 with Fund Sol VE:", mElBQ4fsVE, false);
    printMatrix("Test 14: 4 BQ8 with Fund Sol VE:", mElBQ8fsVE, false);
    printMatrix("Test 14: 1 BQ1 with Fund Sol VE:", mEl1BQ1fsVE, false);

    compareTwoMatrices(mElBQ4fsW, mElBQ8fsW, 1e-11, print);
    compareTwoMatrices(mElBQ4fsW, mEl1BQ1fsW, 1e-11, print);

    compareTwoMatrices(mElBQ4fsV, mElBQ8fsV, 1e-11, print);
    compareTwoMatrices(mElBQ4fsV, mEl1BQ1fsV, 1e-11, print);

    compareTwoMatrices(mElBQ4fsWE, mElBQ8fsWE, 1e-11, print);
    compareTwoMatrices(mElBQ4fsWE, mEl1BQ1fsWE, 1e-11, print);

    compareTwoMatrices(mElBQ4fsVE, mElBQ8fsVE, 1e-11, print);
    compareTwoMatrices(mElBQ4fsVE, mEl1BQ1fsVE, 1e-11, print);

  }

  // /** */
  // public void testEquivalence15() {
  //
  // // In this test, a quadrilateral domain is discretized by:
  // // a. two triangular linear continuous elements
  // // b. two triangular constant elements
  // // and their regular integrations are compared.
  //
  // if (print) {
  // System.out.println("\n------------------");
  // System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
  // System.out.println("------------------");
  // }
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0)); nc1.setLabel("Nc1");
  // nc1.setInternal(true); model.add(nc1);
  // BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0)); nc2.setLabel("Nc2");
  // nc2.setInternal(true); model.add(nc2);
  // BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0)); nc3.setLabel("Nc3");
  // nc3.setInternal(true); model.add(nc3);
  // BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0)); nc4.setLabel("Nc4");
  // nc4.setInternal(true); model.add(nc4);
  //
  // BemNode cp1 = new BemNode(new IPoint3d(-6.0, +1.0)); cp1.setLabel("CP1");
  // cp1.setInternal(true); model.add(cp1); cp1.init(am, mat, cm);
  // BemNode cp2 = new BemNode(new IPoint3d(+4.0, +21.0)); cp2.setLabel("CP2");
  // cp2.setInternal(true); model.add(cp2); cp2.init(am, mat, cm);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemElement eTL1 = new BemElement(); eTL1.setLabel("eTL1"); model.add(eTL1);
  // eTL1.setShape(model.getShape("BT3"));
  // BemElement eTL2 = new BemElement(); eTL2.setLabel("eTL2"); model.add(eTL2);
  // eTL2.setShape(model.getShape("BT3"));
  // eTL1.addNode(nc1); eTL1.addNode(nc2); eTL1.addNode(nc3);
  // eTL2.addNode(nc3); eTL2.addNode(nc4); eTL2.addNode(nc1);
  //
  // BemConstantElement eTC1 = new BemConstantElement(); eTC1.setLabel("eTC1");
  // model.add(eTC1); eTC1.setShape(model.getShape("BT1"));
  // BemConstantElement eTC2 = new BemConstantElement(); eTC2.setLabel("eTC2");
  // model.add(eTC2); eTC2.setShape(model.getShape("BT1"));
  // eTC1.addNode(nc1); eTC1.addNode(nc2); eTC1.addNode(nc3);
  // eTC2.addNode(nc3); eTC2.addNode(nc4); eTC2.addNode(nc1);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // initModel();
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
  //
  // BemIntegrator tRegular = new BemRegularTriangularElementsIntegrator();
  //
  // int[] kernel = new int[]{FundamentalSolution.E,
  // BemRegularIntegrator.KERNEL};
  //
  // tRegular.integrate(coefficientsMap, "ieTL1cp1", kernel, eTL1, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTL2cp1", kernel, eTL2, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTL1cp2", kernel, eTL1, cp2, fs);
  // tRegular.integrate(coefficientsMap, "ieTL2cp2", kernel, eTL2, cp2, fs);
  //
  // IMatrix ieTLcp1 =
  // coefficientsMap.get("ieTL1cp1").add2(coefficientsMap.get("ieTL2cp1"));
  // IMatrix ieTLcp2 =
  // coefficientsMap.get("ieTL1cp2").add2(coefficientsMap.get("ieTL2cp2"));
  //
  // IMatrix ieTLmat = ieTLcp1.add2(ieTLcp2);
  //
  // tRegular.integrate(coefficientsMap, "ieTC1cp1", kernel, eTC1, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTC2cp1", kernel, eTC2, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTC1cp2", kernel, eTC1, cp2, fs);
  // tRegular.integrate(coefficientsMap, "ieTC2cp2", kernel, eTC2, cp2, fs);
  //
  // IMatrix ieTCcp1 =
  // coefficientsMap.get("ieTC1cp1").add2(coefficientsMap.get("ieTC2cp1"));
  // IMatrix ieTCcp2 =
  // coefficientsMap.get("ieTC1cp2").add2(coefficientsMap.get("ieTC2cp2"));
  //
  // IMatrix ieTCmat = ieTCcp1.add2(ieTCcp2);
  //
  // compareTwoMatrices(ieTLmat, ieTCmat, 1e-8, print);
  //
  // }

  // /** */
  // public void testEquivalence16() {
  //
  // // In this test, a quadrilateral domain is discretized by:
  // // a. two triangular linear discontinuous elements with the internal node
  // located at the triangle centroid;
  // // b. two triangular constant elements;
  // // and their regular and weakly integrations are tested.
  //
  // if (print) {
  // System.out.println("\n------------------");
  // System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
  // System.out.println("------------------");
  // }
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0)); nc1.setLabel("Nc1");
  // nc1.setInternal(true); model.add(nc1);
  // BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0)); nc2.setLabel("Nc2");
  // nc2.setInternal(true); model.add(nc2);
  // BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0)); nc3.setLabel("Nc3");
  // nc3.setInternal(true); model.add(nc3);
  // BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0)); nc4.setLabel("Nc4");
  // nc4.setInternal(true); model.add(nc4);
  //
  // double cp1X = (-2.0 + 3.0 + 3.0) / 3; double cp1Y = (-3.0 - 3.0 + 4.0) / 3;
  // double cp2X = (+3.0 + 3.0 - 2.0) / 3; double cp2Y = (-3.0 + 4.0 + 4.0) / 3;
  //
  // BemNode cp1 = new BemNode(new IPoint3d(cp1X, cp1Y)); cp1.setLabel("CP1");
  // cp1.setInternal(true); model.add(cp1); cp1.init(am, mat, cm);
  // BemNode cp2 = new BemNode(new IPoint3d(cp2X, cp2Y)); cp2.setLabel("CP2");
  // cp2.setInternal(true); model.add(cp2); cp2.init(am, mat, cm);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemElement eTL1 = new BemElement(); eTL1.setLabel("eTL1"); model.add(eTL1);
  // eTL1.setShape(model.getShape("BT3"));
  // BemElement eTL2 = new BemElement(); eTL2.setLabel("eTL2"); model.add(eTL2);
  // eTL2.setShape(model.getShape("BT3"));
  // eTL1.addNode(nc1); eTL1.addNode(nc2); eTL1.addNode(nc3);
  // eTL2.addNode(nc3); eTL2.addNode(nc4); eTL2.addNode(nc1);
  //
  // eTL1.setElementValues(BemElement.LAMBDA, new double[] {(1.0 / 3.0), 0.0,
  // (1.0 / 3.0)});
  // eTL2.setElementValues(BemElement.LAMBDA, new double[] {(1.0 / 3.0), 0.0,
  // (1.0 / 3.0)});
  //
  // BemConstantElement eTC1 = new BemConstantElement(); eTC1.setLabel("eTC1");
  // model.add(eTC1); eTC1.setShape(model.getShape("BT1"));
  // BemConstantElement eTC2 = new BemConstantElement(); eTC2.setLabel("eTC2");
  // model.add(eTC2); eTC2.setShape(model.getShape("BT1"));
  // eTC1.addNode(nc1); eTC1.addNode(nc2); eTC1.addNode(nc3);
  // eTC2.addNode(nc3); eTC2.addNode(nc4); eTC2.addNode(nc1);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // initModel();
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
  // int[] kernel = new int[]{FundamentalSolution.E,
  // BemRegularIntegrator.KERNEL};
  //
  // BemIntegrator tRegular = new BemRegularTriangularElementsIntegrator();
  // BemIntegrator weaklyT = new Weakly2DTriangularElements();
  //
  // IMatrix eTL = new IMatrix(2, 4);
  // IMatrix eTC = new IMatrix(2, 4);
  //
  // IMatrix eTL1cp1 = weaklyT.integrate(FundamentalSolution.E, eTL1, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTL2cp1", kernel, eTL2, cp1, fs);
  // IMatrix eTL2cp1 = coefficientsMap.get("ieTL2cp1");
  //
  // IMatrix eTL2cp2 = weaklyT.integrate(FundamentalSolution.E, eTL2, cp2, fs);
  // tRegular.integrate(coefficientsMap, "ieTL1cp2", kernel, eTL1, cp2, fs);
  // IMatrix eTL1cp2 = coefficientsMap.get("ieTL1cp2");
  //
  // addMatrixColumns(eTL, eTL1cp1);
  // addMatrixColumns(eTL, eTL1cp2);
  // addMatrixColumns(eTL, eTL2cp1);
  // addMatrixColumns(eTL, eTL2cp2);
  //
  // IMatrix eTC1cp1 = weaklyT.integrate(FundamentalSolution.E, eTC1, cp1, fs);
  // tRegular.integrate(coefficientsMap, "ieTC2cp1", kernel, eTC2, cp1, fs);
  // IMatrix eTC2cp1 = coefficientsMap.get("ieTC2cp1");
  //
  // IMatrix eTC2cp2 = weaklyT.integrate(FundamentalSolution.E, eTC2, cp2, fs);
  // tRegular.integrate(coefficientsMap, "ieTC1cp2", kernel, eTC1, cp2, fs);
  // IMatrix eTC1cp2 = coefficientsMap.get("ieTC1cp2");
  //
  // addMatrixColumns(eTC, eTC1cp1);
  // addMatrixColumns(eTC, eTC1cp2);
  // addMatrixColumns(eTC, eTC2cp1);
  // addMatrixColumns(eTC, eTC2cp2);
  //
  // printMatrix(eTL, false);
  // printMatrix(eTC, false);
  //
  // compareTwoMatrices(eTL, eTC, 1e-8, print);
  //
  // }

  // /** */
  // public void testEquivalence17() {
  //
  // // In this test, a quadrilateral domain is discretized by:
  // // a. two triangular linear discontinuous elements with the internal node
  // located at the triangle centroid;
  // // b. two triangular constant elements;
  // // and their regular and strongly integrations are tested.
  //
  // if (print) {
  // System.out.println("\n------------------");
  // System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
  // System.out.println("------------------");
  // }
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemNode nc1 = new BemNode(new IPoint3d(-2.0, -3.0)); nc1.setLabel("Nc1");
  // nc1.setInternal(true); model.add(nc1);
  // BemNode nc2 = new BemNode(new IPoint3d(+3.0, -3.0)); nc2.setLabel("Nc2");
  // nc2.setInternal(true); model.add(nc2);
  // BemNode nc3 = new BemNode(new IPoint3d(+3.0, +4.0)); nc3.setLabel("Nc3");
  // nc3.setInternal(true); model.add(nc3);
  // BemNode nc4 = new BemNode(new IPoint3d(-2.0, +4.0)); nc4.setLabel("Nc4");
  // nc4.setInternal(true); model.add(nc4);
  //
  // double cp1X = (-2.0 + 3.0 + 3.0) / 3; double cp1Y = (-3.0 - 3.0 + 4.0) / 3;
  // double cp2X = (+3.0 + 3.0 - 2.0) / 3; double cp2Y = (-3.0 + 4.0 + 4.0) / 3;
  //
  // BemNode cp1 = new BemNode(new IPoint3d(cp1X, cp1Y)); cp1.setLabel("CP1");
  // cp1.setInternal(true); model.add(cp1); cp1.init(am, mat, cm);
  // BemNode cp2 = new BemNode(new IPoint3d(cp2X, cp2Y)); cp2.setLabel("CP2");
  // cp2.setInternal(true); model.add(cp2); cp2.init(am, mat, cm);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // BemElement eTL1 = new BemElement(); eTL1.setLabel("eTL1"); model.add(eTL1);
  // eTL1.setShape(model.getShape("BT3"));
  // BemElement eTL2 = new BemElement(); eTL2.setLabel("eTL2"); model.add(eTL2);
  // eTL2.setShape(model.getShape("BT3"));
  // eTL1.addNode(nc1); eTL1.addNode(nc2); eTL1.addNode(nc3);
  // eTL2.addNode(nc3); eTL2.addNode(nc4); eTL2.addNode(nc1);
  //
  // eTL1.setElementValues(BemElement.LAMBDA, new double[] {(1.0 / 3.0), 0.0,
  // (1.0 / 3.0)});
  // eTL2.setElementValues(BemElement.LAMBDA, new double[] {(1.0 / 3.0), 0.0,
  // (1.0 / 3.0)});
  //
  // BemConstantElement eTC1 = new BemConstantElement(); eTC1.setLabel("eTC1");
  // model.add(eTC1); eTC1.setShape(model.getShape("BT1"));
  // BemConstantElement eTC2 = new BemConstantElement(); eTC2.setLabel("eTC2");
  // model.add(eTC2); eTC2.setShape(model.getShape("BT1"));
  // eTC1.addNode(nc1); eTC1.addNode(nc2); eTC1.addNode(nc3);
  // eTC2.addNode(nc3); eTC2.addNode(nc4); eTC2.addNode(nc1);
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // initModel();
  //
  // //
  // ---------------------------------------------------------------------------------------
  //
  // HashMap<String, IMatrix> coefficientsMap = new HashMap<String, IMatrix>();
  // int[] kernel = new int[]{FundamentalSolution.E,
  // BemRegularIntegrator.KERNEL};
  //
  // BemIntegrator tRegular = new BemRegularTriangularElementsIntegrator();
  // BemIntegrator stronglyT = new Strongly2DTriangularElements();
  //
  // IMatrix eTL = new IMatrix(2, 4);
  // IMatrix eTC = new IMatrix(2, 4);
  //
  // IMatrix eTL1cp1 = stronglyT.integrate(FundamentalSolution.E, eTL1, cp1,
  // fs);
  // tRegular.integrate(coefficientsMap, "ieTL2cp1", kernel, eTL2, cp1, fs);
  // IMatrix eTL2cp1 = coefficientsMap.get("ieTL2cp1");
  //
  // IMatrix eTL2cp2 = stronglyT.integrate(FundamentalSolution.E, eTL2, cp2,
  // fs);
  // tRegular.integrate(coefficientsMap, "ieTL1cp2", kernel, eTL1, cp2, fs);
  // IMatrix eTL1cp2 = coefficientsMap.get("ieTL1cp2");
  //
  // addMatrixColumns(eTL, eTL1cp1);
  // addMatrixColumns(eTL, eTL1cp2);
  // addMatrixColumns(eTL, eTL2cp1);
  // addMatrixColumns(eTL, eTL2cp2);
  //
  // IMatrix eTC1cp1 = stronglyT.integrate(FundamentalSolution.E, eTC1, cp1,
  // fs);
  // tRegular.integrate(coefficientsMap, "ieTC2cp1", kernel, eTC2, cp1, fs);
  // IMatrix eTC2cp1 = coefficientsMap.get("ieTC2cp1");
  //
  // IMatrix eTC2cp2 = stronglyT.integrate(FundamentalSolution.E, eTC2, cp2,
  // fs);
  // tRegular.integrate(coefficientsMap, "ieTC1cp2", kernel, eTC1, cp2, fs);
  // IMatrix eTC1cp2 = coefficientsMap.get("ieTC1cp2");
  //
  // addMatrixColumns(eTC, eTC1cp1);
  // addMatrixColumns(eTC, eTC1cp2);
  // addMatrixColumns(eTC, eTC2cp1);
  // addMatrixColumns(eTC, eTC2cp2);
  //
  // printMatrix(eTL, false);
  // printMatrix(eTC, false);
  //
  // compareTwoMatrices(eTL, eTC, 1e-12, print);
  //
  // }

  /**  */
  private void initModel() {

    for (int i = 0; i < model.getElementsList().size(); i++) {
      model.getElementsList().get(i).setAnalysisModel(am);
      model.getElementsList().get(i).setProblemDriver(problemDriver);
    }
    model.init();

  }

  /**
   * Verify two vectors with an error margin.
   * 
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
   * 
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
   * Print a matrix in console.
   * 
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