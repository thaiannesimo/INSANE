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
import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.integration.BemRegularIntegrator;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly1DHuang;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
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
 * A test for some BemAssembler classes.
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class BemReissnerMindlinTest24N extends TestCase {

  private BemModel model = new BemModel();

  private BemExplicit eAssembler = new BemExplicit();
  private BemProblemDriver problemDriver = new BemProblemDriver();

  private AnalysisModel am = new BemPlateReissnerMindlin();
  private FundamentalSolution fs = new ReissnerMindlinPlate();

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

    BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0));
    n1.setLabel("N1");
    n1.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(0.5, 0.0));
    n2.setLabel("N2");
    n2.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(1.0, 0.0));
    n3.setLabel("N3");
    n3.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(1.5, 0.0));
    n4.setLabel("N4");
    n4.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(2.0, 0.0));
    n5.setLabel("N5");
    n5.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(2.5, 0.0));
    n6.setLabel("N6");
    n6.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(3.0, 0.0));
    n7.setLabel("N7");
    n7.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(3.5, 0.0));
    n8.setLabel("N8");
    n8.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n8);
    BemNode n9 = new BemNode(new IPoint3d(4.0, 0.0));
    n9.setLabel("N9");
    n9.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n9);
    BemNode n10 = new BemNode(new IPoint3d(4.0, 0.5));
    n10.setLabel("N10");
    n10.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n10);
    BemNode n11 = new BemNode(new IPoint3d(4.0, 1.0));
    n11.setLabel("N11");
    n11.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n11);
    BemNode n12 = new BemNode(new IPoint3d(4.0, 1.5));
    n12.setLabel("N12");
    n12.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n12);
    BemNode n13 = new BemNode(new IPoint3d(4.0, 2.0));
    n13.setLabel("N13");
    n13.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n13);
    BemNode n14 = new BemNode(new IPoint3d(3.5, 2.0));
    n14.setLabel("N14");
    n14.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n14);
    BemNode n15 = new BemNode(new IPoint3d(3.0, 2.0));
    n15.setLabel("N15");
    n15.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n15);
    BemNode n16 = new BemNode(new IPoint3d(2.5, 2.0));
    n16.setLabel("N16");
    n16.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n16);
    BemNode n17 = new BemNode(new IPoint3d(2.0, 2.0));
    n17.setLabel("N17");
    n17.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n17);
    BemNode n18 = new BemNode(new IPoint3d(1.5, 2.0));
    n18.setLabel("N18");
    n18.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n18);
    BemNode n19 = new BemNode(new IPoint3d(1.0, 2.0));
    n19.setLabel("N19");
    n19.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n19);
    BemNode n20 = new BemNode(new IPoint3d(0.5, 2.0));
    n20.setLabel("N20");
    n20.setNodeValues(Node.RESTRAINTS, bpvfalsefalsefalse);
    model.add(n20);
    BemNode n21 = new BemNode(new IPoint3d(0.0, 2.0));
    n21.setLabel("N21");
    n21.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    model.add(n21);
    BemNode n22 = new BemNode(new IPoint3d(0.0, 1.5));
    n22.setLabel("N22");
    n22.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    model.add(n22);
    BemNode n23 = new BemNode(new IPoint3d(0.0, 1.0));
    n23.setLabel("N23");
    n23.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    model.add(n23);
    BemNode n24 = new BemNode(new IPoint3d(0.0, 0.5));
    n24.setLabel("N24");
    n24.setNodeValues(Node.RESTRAINTS, bpvtruetruetrue);
    model.add(n24);

    // ------------------------------------

    Material m = new LinearElasticIsotropic();
    m.setMaterialValues(Material.ELASTICITY, 25000000.0);
    m.setMaterialValues(Material.POISSON, 0.25);
    m.setMaterialValues("THICKNESS", 0.10);

    ConstitutiveModel cm = new LinearElasticConstModel();

    Shape shapeL3 = new BL3();

    model.add(m);
    model.add(cm);
    model.add(shapeL3);
    model.setGlobalAnalysisModel(am);

    // ------------------------------------

    BemElement el1 = new BemElement();
    el1.setLabel("E1");
    el1.addNode(n1);
    el1.addNode(n3);
    el1.addNode(n2);
    model.add(el1);
    BemElement el2 = new BemElement();
    el2.setLabel("E2");
    el2.addNode(n3);
    el2.addNode(n5);
    el2.addNode(n4);
    model.add(el2);
    BemElement el3 = new BemElement();
    el3.setLabel("E3");
    el3.addNode(n5);
    el3.addNode(n7);
    el3.addNode(n6);
    model.add(el3);
    BemElement el4 = new BemElement();
    el4.setLabel("E4");
    el4.addNode(n7);
    el4.addNode(n9);
    el4.addNode(n8);
    model.add(el4);
    BemElement el5 = new BemElement();
    el5.setLabel("E5");
    el5.addNode(n9);
    el5.addNode(n11);
    el5.addNode(n10);
    model.add(el5);
    BemElement el6 = new BemElement();
    el6.setLabel("E6");
    el6.addNode(n11);
    el6.addNode(n13);
    el6.addNode(n12);
    model.add(el6);
    BemElement el7 = new BemElement();
    el7.setLabel("E7");
    el7.addNode(n13);
    el7.addNode(n15);
    el7.addNode(n14);
    model.add(el7);
    BemElement el8 = new BemElement();
    el8.setLabel("E8");
    el8.addNode(n15);
    el8.addNode(n17);
    el8.addNode(n16);
    model.add(el8);
    BemElement el9 = new BemElement();
    el9.setLabel("E9");
    el9.addNode(n17);
    el9.addNode(n19);
    el9.addNode(n18);
    model.add(el9);
    BemElement el10 = new BemElement();
    el10.setLabel("E10");
    el10.addNode(n19);
    el10.addNode(n21);
    el10.addNode(n20);
    model.add(el10);
    BemElement el11 = new BemElement();
    el11.setLabel("E11");
    el11.addNode(n21);
    el11.addNode(n23);
    el11.addNode(n22);
    model.add(el11);
    BemElement el12 = new BemElement();
    el12.setLabel("E12");
    el12.addNode(n23);
    el12.addNode(n1);
    el12.addNode(n24);
    model.add(el12);

    // ------------------------------------

    for (int i = 0; i < model.getElementsList().size(); i++) {

      String e = model.getElementsList().get(i).getLabel();
      BemElement be = (BemElement) model.getElementsList().get(i);

      be.setProblemDriver(problemDriver);
      be.setAnalysisModel(am);
      be.setShape(shapeL3);

      for (int j = 0; j < model.getElementsList().get(i).getIncidence().size(); j++) {
        if (e == "E11" || e == "E12") {
          HashMap<String, Object> hash = new HashMap<String, Object>();
          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvfalsefalsefalse);
          model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hash);
        } else {
          HashMap<String, Object> hash = new HashMap<String, Object>();
          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtruetruetrue);
          model.getElementsList().get(i).getIncidence().get(j).setElementNodeValues(hash);
        }
      }
    }

    // ------------------------------------

    FemLoading load = new FemLoading();
    load.setLabel("L1");

    // ------------------------------------

    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(0.0);
    dpv.addPointValue(0.0);
    dpv.addPointValue(-10.0);

    ElementLoad elmLoad = new ElementLineLoad();
    PointLoad ptLoad1 = new PointLoad();
    ptLoad1.setLoad(dpv);
    elmLoad.add(ptLoad1);
    PointLoad ptLoad2 = new PointLoad();
    ptLoad2.setLoad(dpv);
    elmLoad.add(ptLoad2);
    PointLoad ptLoad3 = new PointLoad();
    ptLoad3.setLoad(dpv);
    elmLoad.add(ptLoad3);
    elmLoad.initShape();
    load.addLineLoad(model.getElement("E5"), elmLoad);
    load.addLineLoad(model.getElement("E6"), elmLoad);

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

    eAssembler.setModel(model);
    eAssembler.setPrint(print);

    BemRegularIntegrator.setSubdivisionFactor(0);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(4);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(12);

    Weakly1DHuang.setNumberOfGaussPointsRegularPart(25);
    Weakly1DHuang.setNumberOfGaussPointsLogarithmicPart(12);

  }

  /**
   * testAssemble1.
   **/
  public void testAssemble1() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();
    problemDriver.setFirstBie(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.INDIRECTCPV, BemProblemDriver.SELFREGULAR);
    IVector eSrBoundarySolution = BemTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase);
    model.setBoundarySolutionOnNodes(eSrBoundarySolution);

    if (print) {
      System.out.print(BemTestsAuxiliaryClass.printVector(eSrBoundarySolution, print));
    }

    BemTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eSrBoundarySolution, 1e-6, print);

  }

  /**
   * getBoundarySolutionReference.
   * @return A vector.
   */
  private IVector getBoundarySolutionReference() {

    IVector v = new IVector(72);

    v.setElement(0, 37.9440576379612);
    v.setElement(1, 30.0871574910404);
    v.setElement(2, -92.53251240635);
    v.setElement(3, -0.00208902173416275);
    v.setElement(4, 0.00752641545812689);
    v.setElement(5, -0.00167045398562556);
    v.setElement(6, -0.00238406632349712);
    v.setElement(7, 0.0146909562190163);
    v.setElement(8, -0.0072815936161761);
    v.setElement(9, -0.00248025903545399);
    v.setElement(10, 0.0201603048554797);
    v.setElement(11, -0.0160563519112816);
    v.setElement(12, -0.00244472643730552);
    v.setElement(13, 0.0243050618486157);
    v.setElement(14, -0.0272344669818742);
    v.setElement(15, -0.00214929719157769);
    v.setElement(16, 0.0270972908266777);
    v.setElement(17, -0.0401657810696663);
    v.setElement(18, -0.0021579733017062);
    v.setElement(19, 0.0283592325650828);
    v.setElement(20, -0.0539231039572335);
    v.setElement(21, -0.00917642803140706);
    v.setElement(22, 0.0445568195794069);
    v.setElement(23, -0.0711100463397805);
    v.setElement(24, 0.0817915200474286);
    v.setElement(25, 0.00931242754920185);
    v.setElement(26, -0.101038218916503);
    v.setElement(27, 0.0178276646758417);
    v.setElement(28, -0.0132610216451604);
    v.setElement(29, -0.084651182380593);
    v.setElement(30, 0.0288871276295962);
    v.setElement(31, 7.41598623879008E-16);
    v.setElement(32, -0.0826231489005481);
    v.setElement(33, 0.0178276646758416);
    v.setElement(34, 0.0132610216451633);
    v.setElement(35, -0.0846511823805939);
    v.setElement(36, 0.0817915200474366);
    v.setElement(37, -0.00931242754920128);
    v.setElement(38, -0.101038218916506);
    v.setElement(39, -0.00917642803140706);
    v.setElement(40, -0.0445568195794086);
    v.setElement(41, -0.0711100463397818);
    v.setElement(42, -0.00215797330170607);
    v.setElement(43, -0.0283592325650831);
    v.setElement(44, -0.0539231039572341);
    v.setElement(45, -0.00214929719157686);
    v.setElement(46, -0.0270972908266778);
    v.setElement(47, -0.040165781069667);
    v.setElement(48, -0.00244472643730539);
    v.setElement(49, -0.024305061848616);
    v.setElement(50, -0.0272344669818747);
    v.setElement(51, -0.00248025903545377);
    v.setElement(52, -0.0201603048554797);
    v.setElement(53, -0.016056351911282);
    v.setElement(54, -0.00238406632349654);
    v.setElement(55, -0.0146909562190165);
    v.setElement(56, -0.00728159361617643);
    v.setElement(57, -0.00208902173416274);
    v.setElement(58, -0.00752641545812694);
    v.setElement(59, -0.00167045398562566);
    v.setElement(60, 37.9440576379637);
    v.setElement(61, -30.0871574910426);
    v.setElement(62, -92.5325124063911);
    v.setElement(63, 44.4280373346585);
    v.setElement(64, 2.62496636581381);
    v.setElement(65, 33.0113526751155);
    v.setElement(66, 45.54298455961);
    v.setElement(67, -1.43973356985125E-12);
    v.setElement(68, 40.5439987118128);
    v.setElement(69, 44.4280373346579);
    v.setElement(70, -2.62496636581032);
    v.setElement(71, 33.0113526751001);

    return v;

  }

}