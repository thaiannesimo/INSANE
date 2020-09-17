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
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.fundamentalsolution.Kelvin2DPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.integration.Strongly2D3DGaoDavies;
import br.ufmg.dees.insane.model.bemmodel.integration.Weakly2D3DLachatWatson;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BU1;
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

import java.util.ArrayList;
import java.util.HashMap;

import junit.framework.TestCase;

/**
 * A test for the BemAssembler classes. Tests the results of a problem with prescribed displacement different from zero
 * and with a domain load. With the three formulations: ICPV, DCPV and SR.
 * @since October 2012
 */
public class Bem2DElasticTestLoading1 extends TestCase {

  private BemModel model = new BemModel();
  private BemExplicit eAssembler = new BemExplicit();
  private BemImplicit iAssembler = new BemImplicit();
  private FundamentalSolution fs = new Kelvin2DPlaneStress();
  private AnalysisModel am = new BemPlaneStress();

  private LoadCase loadCase = new LoadCase();

  private boolean print = false;

  @Override
  public void setUp() {

    model.setLabel((Thread.currentThread().getStackTrace())[1].getClassName());

    BooleanPointValues bpvtt = new BooleanPointValues();
    bpvtt.addPointValue(true); // x direction
    bpvtt.addPointValue(true); // y direction

    BooleanPointValues bpvft = new BooleanPointValues();
    bpvft.addPointValue(false);
    bpvft.addPointValue(true);

    BooleanPointValues bpvtf = new BooleanPointValues();
    bpvtf.addPointValue(true);
    bpvtf.addPointValue(false);

    BooleanPointValues bpvff = new BooleanPointValues();
    bpvff.addPointValue(false);
    bpvff.addPointValue(false);

    // ------------------------------------

    BemNode n1 = new BemNode(new IPoint3d(0, 500));
    n1.setLabel("N1");
    n1.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(0, 250));
    n2.setLabel("N2");
    n2.setNodeValues(Node.RESTRAINTS, bpvtt);
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(0, 0));
    n3.setLabel("N3");
    n3.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(500, 0));
    n4.setLabel("N4");
    n4.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(1000, 0));
    n5.setLabel("N5");
    n5.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(1000, 250));
    n6.setLabel("N6");
    n6.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(1000, 500));
    n7.setLabel("N7");
    n7.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(500, 500));
    n8.setLabel("N8");
    n8.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n8);

    BemNode ni1 = new BemNode(new IPoint3d(700, 275));
    ni1.setLabel("Ni1");
    ni1.setInternal(true);
    model.add(ni1);
    BemNode ni2 = new BemNode(new IPoint3d(700, 225));
    ni2.setLabel("Ni2");
    ni2.setInternal(true);
    model.add(ni2);

    ni1.setActive(false);
    ni2.setActive(false);

    // ------------------------------------

    DoublePointValues dpvU = new DoublePointValues();
    dpvU.addDoublePointValue(0, 2.0);
    n5.setNodeValues(Node.PRE_STATE_VARIABLE, dpvU);
    n6.setNodeValues(Node.PRE_STATE_VARIABLE, dpvU);
    n7.setNodeValues(Node.PRE_STATE_VARIABLE, dpvU);

    // ------------------------------------

    BemProblemDriver problemDriver = new BemProblemDriver();

    Material m = new LinearElasticIsotropic();
    m.setMaterialValues(Material.ELASTICITY, 70000.0);
    m.setMaterialValues(Material.POISSON, 0.2);

    ConstitutiveModel cm = new LinearElasticConstModel();

    Shape shapeL3 = new BL3();
    Shape shapeU1 = new BU1();

    model.add(m);
    model.add(cm);
    model.add(shapeL3);
    model.add(shapeU1);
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
    el4.addNode(n1);
    el4.addNode(n8);
    model.add(el4);

    // ------------------------------------

    BemElement cell1 = new BemElement();
    cell1.setLabel("C1");
    cell1.addNode(ni1);
    cell1.setInternal(true);
    model.add(cell1);
    BemElement cell2 = new BemElement();
    cell2.setLabel("C2");
    cell2.addNode(ni2);
    cell2.setInternal(true);
    model.add(cell2);

    cell1.setFieldLabel(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);
    cell2.setFieldLabel(BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

    // ------------------------------------

    for (int i = 0; i < model.getElementsList().size(); i++) {

      String e = model.getElementsList().get(i).getLabel();
      BemElement be = (BemElement) model.getElementsList().get(i);

      be.setProblemDriver(problemDriver);
      model.getElementsList().get(i).setAnalysisModel(am);

      if (!be.isInternal()) {
        be.setShape(shapeL3);
      }
      if (be.isInternal()) {
        be.setShape(shapeU1);
      }

      for (int j = 0; j < be.getIncidence().size(); j++) {

        if (e == "E2" || e == "E4") {

          HashMap<String, Object> hash = new HashMap<String, Object>();
          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtt);
          be.getIncidence().get(j).setElementNodeValues(hash);

        } else if (e == "E3") {

          HashMap<String, Object> hash = new HashMap<String, Object>();
          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvft);
          be.getIncidence().get(j).setElementNodeValues(hash);

        } else if (e == "E1") {

          if (j != 2) {
            HashMap<String, Object> hash = new HashMap<String, Object>();
            hash.put(ElementNode.TRACTION_PRESCRIBED, bpvft);
            be.getIncidence().get(j).setElementNodeValues(hash);
          } else {
            HashMap<String, Object> hash = new HashMap<String, Object>();
            hash.put(ElementNode.TRACTION_PRESCRIBED, bpvff);
            be.getIncidence().get(j).setElementNodeValues(hash);
          }

        }
      }
    }

    // ------------------------------------

    FemLoading load = new FemLoading();
    load.setLabel("L1");

    // ------------------------------------

    DoublePointValues dpvF = new DoublePointValues();
    dpvF.addPointValue(80000.0);
    dpvF.addPointValue(0.0);

    // ------------------------------------

    ElementLoad elmLoad = new ElementLineLoad();
    PointLoad ptLoad = new PointLoad();
    ptLoad.setLoad(dpvF);
    elmLoad.add(ptLoad);
    elmLoad.initShape();
    load.addLineLoad(model.getElement("C1"), elmLoad);
    load.addLineLoad(model.getElement("C2"), elmLoad);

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
    iAssembler.setModel(model);

    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenVeryClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenClose(12);
    BemIntegrationCriterionBeer.setNumberOfGaussPointsWhenDistant(4);

    Weakly2D3DLachatWatson.setNumberOfGaussPointsWeaklySingPart(8);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsWeaklySingPart(8);
    Strongly2D3DGaoDavies.setNumberOfGaussPointsStronglySingPart(12);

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
    problemDriver.setFirstBie(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);
    IVector eSrBoundarySolution = BemTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase);
    model.setBoundarySolutionOnNodes(eSrBoundarySolution);

    if (print) {
      System.out.print(BemTestsAuxiliaryClass.printVector(eSrBoundarySolution, print));
    }

    BemTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eSrBoundarySolution, 1e-7, print);

    // --------------------------------------------------------------------------------------------------

    ArrayList<String> solutionsToCompare = new ArrayList<String>();

    solutionsToCompare.add(BemTestsAuxiliaryClass.BOUNDARYSOLUTION);
    solutionsToCompare.add(BemTestsAuxiliaryClass.INTERNALSOLUTION);
    solutionsToCompare.add(BemTestsAuxiliaryClass.SECONDBIE_STRESS);
    solutionsToCompare.add(BemTestsAuxiliaryClass.SECONDBIE_STRAIN);

    ArrayList<Object[]> sets = new ArrayList<Object[]>();

    Object[] setA = new Object[7];
    setA[0] = eAssembler;
    setA[1] = BemProblemDriver.SELFREGULAR;
    sets.add(setA);
    Object[] setD = new Object[7];
    setD[0] = iAssembler;
    setD[1] = BemProblemDriver.SELFREGULAR;
    sets.add(setD);
    Object[] setC = new Object[7];
    setC[0] = eAssembler;
    setC[1] = BemProblemDriver.INDIRECTCPV;
    sets.add(setC);
    Object[] setF = new Object[7];
    setF[0] = iAssembler;
    setF[1] = BemProblemDriver.INDIRECTCPV;
    sets.add(setF);
    Object[] setB = new Object[7];
    setB[0] = eAssembler;
    setB[1] = BemProblemDriver.CLASSICAL;
    sets.add(setB);
    Object[] setE = new Object[7];
    setE[0] = iAssembler;
    setE[1] = BemProblemDriver.CLASSICAL;
    sets.add(setE);
    BemTestsAuxiliaryClass.setThreeBies(sets);
    BemTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-5, print);

  }

  /**
   * getBoundarySolutionReference.
   * @return A vector.
   */
  private IVector getBoundarySolutionReference() {

    IVector v = new IVector(16);

    v.setElement(0, -253.11958959446);
    v.setElement(1, -0.117132946111441);
    v.setElement(2, -231.503481786516);
    v.setElement(3, -1.18185868794037E-14);
    v.setElement(4, -253.119589594461);
    v.setElement(5, 0.117132946111441);
    v.setElement(6, 1.57318681558743);
    v.setElement(7, 0.236611631165264);
    v.setElement(8, 38.0802123459721);
    v.setElement(9, -0.227237080990526);
    v.setElement(10, -140.169305391603);
    v.setElement(11, -3.55730225819179E-15);
    v.setElement(12, 38.0802123459706);
    v.setElement(13, 0.227237080990519);
    v.setElement(14, 1.57318681558743);
    v.setElement(15, -0.236611631165266);

    return v;

  }

}