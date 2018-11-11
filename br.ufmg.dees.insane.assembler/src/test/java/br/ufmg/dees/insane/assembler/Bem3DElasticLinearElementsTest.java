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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemSolidElasticity;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin3D;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.scalarfunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;

import java.util.HashMap;

import junit.framework.TestCase;

/**
 * A test of the class BemAssembler.
 * @since April 2012
 */
public class Bem3DElasticLinearElementsTest extends TestCase {

  private BemModel model = new BemModel();
  private BemExplicit assembler = new BemExplicit();
  private FundamentalSolution fs = new Kelvin3D();
  private AnalysisModel am = new BemSolidElasticity();

  private LoadCase loadCase = new LoadCase();

  private boolean print = false;

  @Override
  public void setUp() {

    model.setLabel((Thread.currentThread().getStackTrace())[1].getClassName());

    BooleanPointValues bpvtruetruetrue = new BooleanPointValues();
    bpvtruetruetrue.addPointValue(true);
    bpvtruetruetrue.addPointValue(true);
    bpvtruetruetrue.addPointValue(true);

    BooleanPointValues bpvfalsefalsefalse = new BooleanPointValues();
    bpvfalsefalsefalse.addPointValue(false);
    bpvfalsefalsefalse.addPointValue(false);
    bpvfalsefalsefalse.addPointValue(false);

    // ------------------------------------

    BemNode n1 = new BemNode(new IPoint3d(-5, 0, -10));
    n1.setLabel("N1");
    model.add(n1);
    n1.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    BemNode n2 = new BemNode(new IPoint3d(5, 0, -10));
    n2.setLabel("N2");
    model.add(n2);
    n2.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    BemNode n3 = new BemNode(new IPoint3d(5, 0, 10));
    n3.setLabel("N3");
    model.add(n3);
    n3.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    BemNode n4 = new BemNode(new IPoint3d(-5, 0, 10));
    n4.setLabel("N4");
    model.add(n4);
    n4.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    BemNode n5 = new BemNode(new IPoint3d(-5, 100, -10));
    n5.setLabel("N5");
    model.add(n5);
    n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    BemNode n6 = new BemNode(new IPoint3d(5, 100, -10));
    n6.setLabel("N6");
    model.add(n6);
    n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    BemNode n7 = new BemNode(new IPoint3d(5, 100, 10));
    n7.setLabel("N7");
    model.add(n7);
    n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    BemNode n8 = new BemNode(new IPoint3d(-5, 100, 10));
    n8.setLabel("N8");
    model.add(n8);
    n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);

    BemNode ni1 = new BemNode(new IPoint3d(4.0000, 99.0000, 0));
    ni1.setLabel("Ni1");
    ni1.setInternal(true);
    ni1.setDetached(true);
    model.add(ni1);
    BemNode ni2 = new BemNode(new IPoint3d(4.9500, 99.9500, 0));
    ni2.setLabel("Ni2");
    ni2.setInternal(true);
    ni2.setDetached(true);
    model.add(ni2);
    BemNode ni3 = new BemNode(new IPoint3d(4.9995, 99.9995, 0));
    ni3.setLabel("Ni3");
    ni3.setInternal(true);
    ni3.setDetached(true);
    model.add(ni3);

    // ------------------------------------

    BemElement el1 = new BemElement();
    el1.setLabel("E1");
    el1.addNode(n1);
    el1.addNode(n2);
    el1.addNode(n3);
    el1.addNode(n4);
    model.add(el1);
    BemElement el2 = new BemElement();
    el2.setLabel("E2");
    el2.addNode(n2);
    el2.addNode(n6);
    el2.addNode(n7);
    el2.addNode(n3);
    model.add(el2);
    BemElement el3 = new BemElement();
    el3.setLabel("E3");
    el3.addNode(n5);
    el3.addNode(n6);
    el3.addNode(n2);
    el3.addNode(n1);
    model.add(el3);
    BemElement el4 = new BemElement();
    el4.setLabel("E4");
    el4.addNode(n5);
    el4.addNode(n1);
    el4.addNode(n4);
    el4.addNode(n8);
    model.add(el4);
    BemElement el5 = new BemElement();
    el5.setLabel("E5");
    el5.addNode(n4);
    el5.addNode(n3);
    el5.addNode(n7);
    el5.addNode(n8);
    model.add(el5);
    BemElement el6 = new BemElement();
    el6.setLabel("E6");
    el6.addNode(n6);
    el6.addNode(n5);
    el6.addNode(n8);
    el6.addNode(n7);
    model.add(el6);

    // ------------------------------------

    BemProblemDriver problemDriver = new BemProblemDriver();

    Material m = new LinearElasticIsotropic();
    m.setMaterialValues(Material.ELASTICITY, 20000.0);
    m.setMaterialValues(Material.POISSON, 0.32);

    Shape shapeQ4 = new BQ4();

    ConstitutiveModel cm = new LinearElasticConstModel();
    
    model.add(m);
    model.add(cm);
    model.add(shapeQ4);
    model.setGlobalAnalysisModel(am);

    // ------------------------------------

    for (int i = 0; i < model.getElementsList().size(); i++) {

      String e = model.getElementsList().get(i).getLabel();
      BemElement be = (BemElement) model.getElementsList().get(i);

      be.setProblemDriver(problemDriver);
      be.setAnalysisModel(am);
      be.setShape(shapeQ4);

      for (int j = 0; j < be.getIncidence().size(); j++) {
        if (e == "E1") {
          HashMap<String, Object> hashfalsefalsefalse = new HashMap<String, Object>();
          hashfalsefalsefalse.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);
          be.getIncidence().get(j).setElementNodeValues(hashfalsefalsefalse);
        } else {
          HashMap<String, Object> hashtruetruetrue = new HashMap<String, Object>();
          hashtruetruetrue.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);
          be.getIncidence().get(j).setElementNodeValues(hashtruetruetrue);
        }
      }

    }

    // ------------------------------------

    FemLoading load = new FemLoading();
    load.setLabel("L1");

    // ------------------------------------

    DoublePointValues dpvL1 = new DoublePointValues();
    dpvL1.addPointValue(0.0);
    dpvL1.addPointValue(0.0);
    dpvL1.addPointValue(5.0);

    // ------------------------------------

    ElementLoad elmLoadL1 = new ElementLineLoad();
    PointLoad ptLoadL11 = new PointLoad();
    ptLoadL11.setLoad(dpvL1);
    elmLoadL1.add(ptLoadL11);
    PointLoad ptLoadL12 = new PointLoad();
    ptLoadL12.setLoad(dpvL1);
    elmLoadL1.add(ptLoadL12);
    PointLoad ptLoadL13 = new PointLoad();
    ptLoadL13.setLoad(dpvL1);
    elmLoadL1.add(ptLoadL13);
    PointLoad ptLoadL14 = new PointLoad();
    ptLoadL14.setLoad(dpvL1);
    elmLoadL1.add(ptLoadL14);
    elmLoadL1.initShape();

    load.addLineLoad(el6, elmLoadL1);

    // ------------------------------------

    model.add(load);

    ScalarFunction scalarFunction = new ConstantFunction();
    scalarFunction.setAmplitude(1.0);

    loadCase.setLabel("L1");
    loadCase.setIsIncremental(false);
    loadCase.setScalarFunction(scalarFunction);

    LoadCombination loadComb = new LoadCombination();
    loadComb.setLabel("LComb1");
    loadComb.add(loadCase);
    model.add(loadComb);

    // ------------------------------------

    problemDriver.setFundamentalSolution(fs);
    model.setProblemDriver(problemDriver);

    assembler.setModel(model);
    assembler.setPrint(print);

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(4);

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(8);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(8);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(12);

  }

  /**
   * testWriteResults.
   **/
  public void testWriteResults() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();
    problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);
    problemDriver.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);

    IVector eSrBoundarySolution = BemTestsAuxiliaryClass.evaluateSolutionVector(assembler, problemDriver, loadCase);
    model.setBoundarySolutionOnNodes(eSrBoundarySolution);
    BemTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eSrBoundarySolution, 1e-6, print);

    assembler.evaluateInternalDisplacements();
    IVector eSrInternalDisplacementSolution = model.getInternalDisplacementSolutionFromNodesAsVector();
    BemTestsAuxiliaryClass.compareTwoVectors(getInternalSolutionReference(), eSrInternalDisplacementSolution, 1e-6, print);

    assembler.evaluateSecondBie();
    IVector eSrStressSolution = model.getSecondVariableFromActiveInitialFieldNodes(problemDriver.getSecondBIEVariableLabel());
    BemTestsAuxiliaryClass.compareTwoVectors(getStressSolutionReference(), eSrStressSolution, 1e-6, print);

  }

  /**
   * getBoundarySolutionReference.
   * @return A vector
   **/
  private IVector getBoundarySolutionReference() {

    IVector v = new IVector(24);

    v.setElement(0, -66.7039459161529);
    v.setElement(1, -156.367895128896);
    v.setElement(2, -34.2097412739418);
    v.setElement(3, 66.7039459161538);
    v.setElement(4, -156.367895128899);
    v.setElement(5, -34.2097412739423);
    v.setElement(6, -66.7039459161535);
    v.setElement(7, 156.367895128896);
    v.setElement(8, -34.2097412739415);
    v.setElement(9, 66.7039459161534);
    v.setElement(10, 156.367895128898);
    v.setElement(11, -34.2097412739425);
    v.setElement(12, 0.00153455218302104);
    v.setElement(13, 0.0704231054163365);
    v.setElement(14, 0.66464109275045);
    v.setElement(15, -0.00153455218303765);
    v.setElement(16, 0.0704231054163382);
    v.setElement(17, 0.664641092750447);
    v.setElement(18, 0.00153455218302934);
    v.setElement(19, -0.0704231054163374);
    v.setElement(20, 0.664641092750447);
    v.setElement(21, -0.00153455218302929);
    v.setElement(22, -0.0704231054163368);
    v.setElement(23, 0.66464109275045);

    return v;

  }

  /**
   * getInternalSolutionReference.
   * @return A vector
   **/
  private IVector getInternalSolutionReference() {

    IVector v = new IVector(9);

    v.setElement(0, -0.00568971731955418);
    v.setElement(1, 0.022462522375105);
    v.setElement(2, 0.657166283412557);
    v.setElement(3, -0.00845094022692946);
    v.setElement(4, 0.0514251364152658);
    v.setElement(5, 0.664813777826925);
    v.setElement(6, -0.00859004522221541);
    v.setElement(7, 0.0530038359857324);
    v.setElement(8, 0.664904866901608);

    return v;

  }

  /**
   * getStressSolutionReference.
   * @return A vector
   **/
  private IVector getStressSolutionReference() {

    IVector v = new IVector(66);

    v.setElement(0, 44.5682013932682);
    v.setElement(1, 48.4601284633458);
    v.setElement(2, 29.642522160326);
    v.setElement(3, 18.4940525857695);
    v.setElement(4, 7.07808812616588);
    v.setElement(5, 26.2763772392329);
    v.setElement(6, 44.5682013932687);
    v.setElement(7, 48.4601284633466);
    v.setElement(8, 29.6425221603265);
    v.setElement(9, -18.4940525857702);
    v.setElement(10, -7.07808812616602);
    v.setElement(11, 26.2763772392328);
    v.setElement(12, -44.5682013932684);
    v.setElement(13, -48.4601284633459);
    v.setElement(14, -29.642522160326);
    v.setElement(15, 18.4940525857699);
    v.setElement(16, -7.07808812616596);
    v.setElement(17, 26.2763772392325);
    v.setElement(18, -44.5682013932686);
    v.setElement(19, -48.4601284633463);
    v.setElement(20, -29.6425221603265);
    v.setElement(21, -18.4940525857698);
    v.setElement(22, 7.07808812616593);
    v.setElement(23, 26.2763772392331);
    v.setElement(24, -2.41989793013686);
    v.setElement(25, 8.88730133069186);
    v.setElement(26, 0.717957630563125);
    v.setElement(27, 0.481201728337131);
    v.setElement(28, -0.644863358908859);
    v.setElement(29, 0.804645214889816);
    v.setElement(30, -2.41989793013644);
    v.setElement(31, 8.88730133069043);
    v.setElement(32, 0.717957630559459);
    v.setElement(33, -0.481201728337632);
    v.setElement(34, 0.644863358909849);
    v.setElement(35, 0.804645214885809);
    v.setElement(36, 2.41989793013725);
    v.setElement(37, -8.887301330689);
    v.setElement(38, -0.717957630559816);
    v.setElement(39, 0.481201728336782);
    v.setElement(40, 0.644863358909928);
    v.setElement(41, 0.804645214878547);
    v.setElement(42, 2.41989793013676);
    v.setElement(43, -8.88730133069202);
    v.setElement(44, -0.717957630562691);
    v.setElement(45, -0.48120172833707);
    v.setElement(46, -0.644863358909007);
    v.setElement(47, 0.804645214884359);
    v.setElement(48, 0.903637062880042);
    v.setElement(49, 3.38715181015351);
    v.setElement(50, 1.58293200211074);
    v.setElement(51, -2.97184814458797);
    v.setElement(52, 0.547412651257507);
    v.setElement(53, 1.3008596594275);
    v.setElement(54, -1.71323660358028);
    v.setElement(55, 7.39582878467746);
    v.setElement(56, 0.591619580253694);
    v.setElement(57, -2.6057409748481);
    v.setElement(58, 0.911140646677102);
    v.setElement(59, 0.785156504128522);
    v.setElement(60, -1.9636159123502);
    v.setElement(61, 7.64591034892977);
    v.setElement(62, 0.841771750559189);
    v.setElement(63, -2.57785701538244);
    v.setElement(64, 0.920769799589668);
    v.setElement(65, 0.742949136222037);

    return v;

  }

}
