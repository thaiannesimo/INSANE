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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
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
 * A test for some BemAssembler classes. Tests the results of a problem with multiple domain loads which are specified
 * using varied shapes. With the three formulations: ICPV, DCPV and SR.
 * @since October 2012
 */
public class Bem2DElasticTestLoading2 extends TestCase {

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
    n5.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(1000, 250));
    n6.setLabel("N6");
    n6.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(1000, 500));
    n7.setLabel("N7");
    n7.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(500, 500));
    n8.setLabel("N8");
    n8.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n8);

    BemNode niL1 = new BemNode(new IPoint3d(750, 375));
    niL1.setLabel("NiL1");
    niL1.setInternal(true);
    niL1.setActive(false);
    model.add(niL1);
    BemNode niL2 = new BemNode(new IPoint3d(750, 250));
    niL2.setLabel("NiL2");
    niL2.setInternal(true);
    niL2.setActive(false);
    model.add(niL2);
    BemNode niL3 = new BemNode(new IPoint3d(750, 125));
    niL3.setLabel("NiL3");
    niL3.setInternal(true);
    niL3.setActive(false);
    model.add(niL3);
    BemNode niL4 = new BemNode(new IPoint3d(800, 450));
    niL4.setLabel("NiL4");
    niL4.setInternal(true);
    niL4.setActive(false);
    model.add(niL4);
    BemNode niL5 = new BemNode(new IPoint3d(800, 300));
    niL5.setLabel("NiL5");
    niL5.setInternal(true);
    niL5.setActive(false);
    model.add(niL5);
    BemNode niL6 = new BemNode(new IPoint3d(800, 200));
    niL6.setLabel("NiL6");
    niL6.setInternal(true);
    niL6.setActive(false);
    model.add(niL6);
    BemNode niL7 = new BemNode(new IPoint3d(800, 50));
    niL7.setLabel("NiL7");
    niL7.setInternal(true);
    niL7.setActive(false);
    model.add(niL7);
    BemNode niL8 = new BemNode(new IPoint3d(850, 450));
    niL8.setLabel("NiL8");
    niL8.setInternal(true);
    niL8.setActive(false);
    model.add(niL8);
    BemNode niL9 = new BemNode(new IPoint3d(850, 300));
    niL9.setLabel("NiL9");
    niL9.setInternal(true);
    niL9.setActive(false);
    model.add(niL9);
    BemNode niL10 = new BemNode(new IPoint3d(850, 375));
    niL10.setLabel("NiL10");
    niL10.setInternal(true);
    niL10.setActive(false);
    model.add(niL10);
    BemNode niL11 = new BemNode(new IPoint3d(850, 200));
    niL11.setLabel("NiL11");
    niL11.setInternal(true);
    niL11.setActive(false);
    model.add(niL11);
    BemNode niL12 = new BemNode(new IPoint3d(850, 50));
    niL12.setLabel("NiL12");
    niL12.setInternal(true);
    niL12.setActive(false);
    model.add(niL12);
    BemNode niL13 = new BemNode(new IPoint3d(850, 125));
    niL13.setLabel("NiL13");
    niL13.setInternal(true);
    niL13.setActive(false);
    model.add(niL13);
    BemNode niL14 = new BemNode(new IPoint3d(895, 50));
    niL14.setLabel("NiL14");
    niL14.setInternal(true);
    niL14.setActive(false);
    model.add(niL14);
    BemNode niL15 = new BemNode(new IPoint3d(905, 50));
    niL15.setLabel("NiL15");
    niL15.setInternal(true);
    niL15.setActive(false);
    model.add(niL15);
    BemNode niL16 = new BemNode(new IPoint3d(905, 450));
    niL16.setLabel("NiL16");
    niL16.setInternal(true);
    niL16.setActive(false);
    model.add(niL16);
    BemNode niL17 = new BemNode(new IPoint3d(895, 450));
    niL17.setLabel("NiL17");
    niL17.setInternal(true);
    niL17.setActive(false);
    model.add(niL17);
    BemNode niL18 = new BemNode(new IPoint3d(945, 50));
    niL18.setLabel("NiL18");
    niL18.setInternal(true);
    niL18.setActive(false);
    model.add(niL18);
    BemNode niL19 = new BemNode(new IPoint3d(955, 50));
    niL19.setLabel("NiL19");
    niL19.setInternal(true);
    niL19.setActive(false);
    model.add(niL19);
    BemNode niL20 = new BemNode(new IPoint3d(955, 450));
    niL20.setLabel("NiL20");
    niL20.setInternal(true);
    niL20.setActive(false);
    model.add(niL20);
    BemNode niL21 = new BemNode(new IPoint3d(945, 450));
    niL21.setLabel("NiL21");
    niL21.setInternal(true);
    niL21.setActive(false);
    model.add(niL21);
    BemNode niL22 = new BemNode(new IPoint3d(950, 50));
    niL22.setLabel("NiL22");
    niL22.setInternal(true);
    niL22.setActive(false);
    model.add(niL22);
    BemNode niL23 = new BemNode(new IPoint3d(955, 250));
    niL23.setLabel("NiL23");
    niL23.setInternal(true);
    niL23.setActive(false);
    model.add(niL23);
    BemNode niL24 = new BemNode(new IPoint3d(950, 450));
    niL24.setLabel("NiL24");
    niL24.setInternal(true);
    niL24.setActive(false);
    model.add(niL24);
    BemNode niL25 = new BemNode(new IPoint3d(945, 250));
    niL25.setLabel("NiL25");
    niL25.setInternal(true);
    niL25.setActive(false);
    model.add(niL25);

    // ------------------------------------

    BemProblemDriver problemDriver = new BemProblemDriver();

    Material m = new LinearElasticIsotropic();
    m.setMaterialValues(Material.ELASTICITY, 70000.0);
    m.setMaterialValues(Material.POISSON, 0.2);

    ConstitutiveModel cm = new LinearElasticConstModel();

    Shape shapeU1 = new BU1();
    Shape shapeL2 = new BL2();
    Shape shapeL3 = new BL3();
    Shape shapeQ4 = new BQ4();
    Shape shapeQ8 = new BQ8();

    model.add(m);
    model.add(cm);
    model.add(shapeU1);
    model.add(shapeL2);
    model.add(shapeL3);
    model.add(shapeQ4);
    model.add(shapeQ8);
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

    BemElement cellP1 = new BemElement();
    cellP1.setLabel("cellP1");
    cellP1.addNode(niL1);
    cellP1.setInternal(true);
    model.add(cellP1);
    BemElement cellP2 = new BemElement();
    cellP2.setLabel("cellP2");
    cellP2.addNode(niL2);
    cellP2.setInternal(true);
    model.add(cellP2);
    BemElement cellP3 = new BemElement();
    cellP3.setLabel("cellP3");
    cellP3.addNode(niL3);
    cellP3.setInternal(true);
    model.add(cellP3);
    BemElement cellLL1 = new BemElement();
    cellLL1.setLabel("cellLL1");
    cellLL1.addNode(niL4);
    cellLL1.addNode(niL5);
    cellLL1.setInternal(true);
    model.add(cellLL1);
    BemElement cellLL2 = new BemElement();
    cellLL2.setLabel("cellLL2");
    cellLL2.addNode(niL6);
    cellLL2.addNode(niL7);
    cellLL2.setInternal(true);
    model.add(cellLL2);
    BemElement cellLQ1 = new BemElement();
    cellLQ1.setLabel("cellLQ1");
    cellLQ1.addNode(niL8);
    cellLQ1.addNode(niL9);
    cellLQ1.addNode(niL10);
    cellLQ1.setInternal(true);
    model.add(cellLQ1);
    BemElement cellLQ2 = new BemElement();
    cellLQ2.setLabel("cellLQ2");
    cellLQ2.addNode(niL11);
    cellLQ2.addNode(niL12);
    cellLQ2.addNode(niL13);
    cellLQ2.setInternal(true);
    model.add(cellLQ2);
    BemElement cellQL1 = new BemElement();
    cellQL1.setLabel("cellQL1");
    cellQL1.addNode(niL14);
    cellQL1.addNode(niL15);
    cellQL1.addNode(niL16);
    cellQL1.addNode(niL17);
    cellQL1.setInternal(true);
    model.add(cellQL1);
    BemElement cellQQ1 = new BemElement();
    cellQQ1.setLabel("cellQQ1");
    cellQQ1.addNode(niL18);
    cellQQ1.addNode(niL19);
    cellQQ1.addNode(niL20);
    cellQQ1.addNode(niL21);
    cellQQ1.addNode(niL22);
    cellQQ1.addNode(niL23);
    cellQQ1.addNode(niL24);
    cellQQ1.addNode(niL25);
    cellQQ1.setInternal(true);
    model.add(cellQQ1);

    cellP1.setShape(shapeU1);
    cellP2.setShape(shapeU1);
    cellP3.setShape(shapeU1);
    cellLL1.setShape(shapeL2);
    cellLL2.setShape(shapeL2);
    cellLQ1.setShape(shapeL3);
    cellLQ2.setShape(shapeL3);
    cellQL1.setShape(shapeQ4);
    cellQQ1.setShape(shapeQ8);

    // ------------------------------------

    for (int i = 0; i < model.getElementsList().size(); i++) {

      String e = model.getElementsList().get(i).getLabel();
      BemElement be = (BemElement) model.getElementsList().get(i);

      be.setProblemDriver(problemDriver);
      model.getElementsList().get(i).setAnalysisModel(am);

      if (!be.isInternal()) {
        be.setShape(shapeL3);
      }

      for (int j = 0; j < be.getIncidence().size(); j++) {

        if (e == "E2" || e == "E3" || e == "E4") {

          HashMap<String, Object> hash = new HashMap<String, Object>();
          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtt);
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

    DoublePointValues dpv = new DoublePointValues();
    dpv.addPointValue(1000.0);
    dpv.addPointValue(0.0);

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
    load.addLineLoad(model.getElement("E3"), elmLoad);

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

    DoublePointValues vbodyForces1 = new DoublePointValues();
    vbodyForces1.addPointValue(-1e6 / 6.0);
    vbodyForces1.addPointValue(0.0);
    DoublePointValues vbodyForces2m = new DoublePointValues();
    vbodyForces2m.addPointValue(-1e4 / 6.0);
    vbodyForces2m.addPointValue(0.0);
    DoublePointValues vbodyForces2p = new DoublePointValues();
    vbodyForces2p.addPointValue(+1e4 / 6.0);
    vbodyForces2p.addPointValue(0.0);
    DoublePointValues vbodyForces3m = new DoublePointValues();
    vbodyForces3m.addPointValue(-125.0);
    vbodyForces3m.addPointValue(0.0);
    DoublePointValues vbodyForces3p = new DoublePointValues();
    vbodyForces3p.addPointValue(+125.0);
    vbodyForces3p.addPointValue(0.0);

    HashMap<String, DoublePointValues> vbodyForcesCellssMap = new HashMap<String, DoublePointValues>();
    vbodyForcesCellssMap.put("cellP1", vbodyForces1);
    vbodyForcesCellssMap.put("cellP2", vbodyForces1);
    vbodyForcesCellssMap.put("cellP3", vbodyForces1);
    vbodyForcesCellssMap.put("cellLL1", vbodyForces2p);
    vbodyForcesCellssMap.put("cellLL2", vbodyForces2p);
    vbodyForcesCellssMap.put("cellLQ1", vbodyForces2m);
    vbodyForcesCellssMap.put("cellLQ2", vbodyForces2m);
    vbodyForcesCellssMap.put("cellQL1", vbodyForces3p);
    vbodyForcesCellssMap.put("cellQQ1", vbodyForces3m);
    BemTestsAuxiliaryClass.applyConstantDomainFieldOverCell(vbodyForcesCellssMap, model, BemElement.PRESCRIBED_DUAL_VARIABLE_FIELD);

    // ------------------------------------

    problemDriver.setFundamentalSolution(fs);
    model.setProblemDriver(problemDriver);

    eAssembler.setModel(model);
    iAssembler.setModel(model);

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
    BemTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-6, print);

  }

  /**
   * getBoundarySolutionReference.
   * @return A vector.
   */
  private IVector getBoundarySolutionReference() {

    IVector v = new IVector(16);

    v.setElement(0, 57.63854090452274);
    v.setElement(1, -0.1608865716714463);
    v.setElement(2, -27.10642001602131);
    v.setElement(3, 5.761561125203076E-14);
    v.setElement(4, 57.638540904516596);
    v.setElement(5, 0.16088657167144962);
    v.setElement(6, 0.19757588974810622);
    v.setElement(7, -0.1818806720972311);
    v.setElement(8, 3.043023379625476);
    v.setElement(9, 1.2457506080913459);
    v.setElement(10, 1.8972557776036283);
    v.setElement(11, 8.489355918196732E-14);
    v.setElement(12, 3.0430233796253656);
    v.setElement(13, -1.2457506080911702);
    v.setElement(14, 0.19757588974807241);
    v.setElement(15, 0.18188067209726533);

    return v;

  }

}