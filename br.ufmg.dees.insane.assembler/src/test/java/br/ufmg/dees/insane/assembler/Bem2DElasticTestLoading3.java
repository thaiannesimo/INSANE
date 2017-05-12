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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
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

import java.util.ArrayList;
import java.util.HashMap;

import junit.framework.TestCase;

/**
 * A test for the BemAssembler classes. Tests the results of a problem with prescribed displacement different from zero
 * and with a domain load. With the three formulations: ICPV, DCPV and SR.
 * @since October 2012
 */
public class Bem2DElasticTestLoading3 extends TestCase {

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
    bpvtt.addPointValue(true);
    bpvtt.addPointValue(true);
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

    BemNode n1 = new BemNode(new IPoint3d(0.0, 0.0));
    n1.setLabel("N1");
    n1.setNodeValues(Node.RESTRAINTS, bpvtt);
    model.add(n1);
    BemNode n2 = new BemNode(new IPoint3d(500.0, 0.0));
    n2.setLabel("N2");
    n2.setNodeValues(Node.RESTRAINTS, bpvft);
    model.add(n2);
    BemNode n3 = new BemNode(new IPoint3d(1000.0, 0.0));
    n3.setLabel("N3");
    n3.setNodeValues(Node.RESTRAINTS, bpvft);
    model.add(n3);
    BemNode n4 = new BemNode(new IPoint3d(1000.0, 500.0));
    n4.setLabel("N4");
    n4.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n4);
    BemNode n5 = new BemNode(new IPoint3d(1000.0, 1000.0));
    n5.setLabel("N5");
    n5.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n5);
    BemNode n6 = new BemNode(new IPoint3d(500.0, 1000.0));
    n6.setLabel("N6");
    n6.setNodeValues(Node.RESTRAINTS, bpvff);
    model.add(n6);
    BemNode n7 = new BemNode(new IPoint3d(0.0, 1000.0));
    n7.setLabel("N7");
    n7.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n7);
    BemNode n8 = new BemNode(new IPoint3d(0.0, 500.0));
    n8.setLabel("N8");
    n8.setNodeValues(Node.RESTRAINTS, bpvtf);
    model.add(n8);

    BemNode ni1 = new BemNode(new IPoint3d(500.0, 500.0));
    ni1.setLabel("Ni1");
    ni1.setInternal(true);
    model.add(ni1);

    // ------------------------------------

    BemProblemDriver problemDriver = new BemProblemDriver();

    Material m = new LinearElasticIsotropic();
    m.setMaterialValues(Material.ELASTICITY, 1000.0);
    m.setMaterialValues(Material.POISSON, 0.2);

    ConstitutiveModel cm = new LinearElasticConstModel();

    Shape shapeL2 = new BL2();
    Shape shapeQ4 = new BQ4();

    model.add(m);
    model.add(cm);
    model.add(shapeL2);
    model.add(shapeQ4);
    model.setGlobalAnalysisModel(am);

    // ------------------------------------

    BemElement el1 = new BemElement();
    el1.setLabel("E1");
    el1.addNode(n1);
    el1.addNode(n2);
    model.add(el1);
    BemElement el2 = new BemElement();
    el2.setLabel("E2");
    el2.addNode(n2);
    el2.addNode(n3);
    model.add(el2);
    BemElement el3 = new BemElement();
    el3.setLabel("E3");
    el3.addNode(n3);
    el3.addNode(n4);
    model.add(el3);
    BemElement el4 = new BemElement();
    el4.setLabel("E4");
    el4.addNode(n4);
    el4.addNode(n5);
    model.add(el4);
    BemElement el5 = new BemElement();
    el5.setLabel("E5");
    el5.addNode(n5);
    el5.addNode(n6);
    model.add(el5);
    BemElement el6 = new BemElement();
    el6.setLabel("E6");
    el6.addNode(n6);
    el6.addNode(n7);
    model.add(el6);
    BemElement el7 = new BemElement();
    el7.setLabel("E7");
    el7.addNode(n7);
    el7.addNode(n8);
    model.add(el7);
    BemElement el8 = new BemElement();
    el8.setLabel("E8");
    el8.addNode(n8);
    el8.addNode(n1);
    model.add(el8);

    // ------------------------------------

    BemElement cell1 = new BemElement();
    cell1.setLabel("C1");
    cell1.addNode(n1);
    cell1.addNode(n2);
    cell1.addNode(ni1);
    cell1.addNode(n8);
    cell1.setInternal(true);
    model.add(cell1);
    BemElement cell2 = new BemElement();
    cell2.setLabel("C2");
    cell2.addNode(n2);
    cell2.addNode(n3);
    cell2.addNode(n4);
    cell2.addNode(ni1);
    cell2.setInternal(true);
    model.add(cell2);
    BemElement cell3 = new BemElement();
    cell3.setLabel("C3");
    cell3.addNode(ni1);
    cell3.addNode(n4);
    cell3.addNode(n5);
    cell3.addNode(n6);
    cell3.setInternal(true);
    model.add(cell3);
    BemElement cell4 = new BemElement();
    cell4.setLabel("C4");
    cell4.addNode(n8);
    cell4.addNode(ni1);
    cell4.addNode(n6);
    cell4.addNode(n7);
    cell4.setInternal(true);
    model.add(cell4);

    // ------------------------------------

    for (int i = 0; i < model.getElementsList().size(); i++) {

      String e = model.getElementsList().get(i).getLabel();
      BemElement be = (BemElement) model.getElementsList().get(i);

      be.setProblemDriver(problemDriver);
      model.getElementsList().get(i).setAnalysisModel(am);

      if (be.isInternal()) {
        be.setShape(shapeQ4);
        be.setActive(false);
      }
      if (!be.isInternal()) {
        be.setShape(shapeL2);
      }

      for (int j = 0; j < be.getIncidence().size(); j++) {

        HashMap<String, Object> hash = new HashMap<String, Object>();

        if (e == "E1" || e == "E2") {

          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtf);

        } else if (e == "E7" || e == "E8") {

          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvft);

        } else {

          hash.put(ElementNode.TRACTION_PRESCRIBED, bpvtt);

        }

        be.getIncidence().get(j).setElementNodeValues(hash);

      }
    }

    // ------------------------------------

    FemLoading load = new FemLoading();
    load.setLabel("L1");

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

  }

  /**
   * testWithPrecribedBoundaryTractionField.
   **/
  public void testWithPrecribedBoundaryTractionField() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ------------------------------------

    DoublePointValues dpvF = new DoublePointValues();
    dpvF.addPointValue(1000.0);
    dpvF.addPointValue(0.0);

    ElementLoad elmLoad = new ElementLineLoad();
    PointLoad ptLoad = new PointLoad();
    ptLoad.setLoad(dpvF);

    elmLoad.add(ptLoad);
    elmLoad.add(ptLoad);

    elmLoad.initShape();
    model.getLoadingList().get(0).addLineLoad(model.getElement("E3"), elmLoad);
    model.getLoadingList().get(0).addLineLoad(model.getElement("E4"), elmLoad);

    // ------------------------------------

    checkSolutions();

  }

  /**
   * testWithPrecribedDomainStressField.
   **/
  public void testWithPrecribedDomainStressField() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ------------------------------------

    DoublePointValues stress = new DoublePointValues();
    stress.addPointValue(1000.0);
    stress.addPointValue(0.0);
    stress.addPointValue(0.0);
    BemTestsAuxiliaryClass.applyDomainField("C1", stress, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C2", stress, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C3", stress, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C4", stress, model, BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD);

    // ------------------------------------

    checkSolutions();

  }

  /**
   * testWithPrecribedDomainStrainField.
   **/
  public void testWithPrecribedDomainStrainField() {

    if (print) {
      System.out.println("\n------------------");
      System.out.println((Thread.currentThread().getStackTrace())[1].getMethodName());
      System.out.println("------------------");
    }

    // ------------------------------------

    DoublePointValues stress = new DoublePointValues();
    stress.addPointValue(1.0);
    stress.addPointValue(-0.2);
    stress.addPointValue(0.0);
    BemTestsAuxiliaryClass.applyDomainField("C1", stress, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C2", stress, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C3", stress, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);
    BemTestsAuxiliaryClass.applyDomainField("C4", stress, model, BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD);

    // ------------------------------------

    checkSolutions();

  }

  /**
   * checkSolutions.
   **/
  private void checkSolutions() {

    ArrayList<Integer> exceptions = new ArrayList<Integer>();
    exceptions.add(0);
    exceptions.add(12);
    exceptions.add(14);

    BemProblemDriver problemDriver = (BemProblemDriver) model.getProblemDriver();

    problemDriver.setFirstBIE(BemProblemDriver.STATE_VARIABLE_BIE, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);
    problemDriver.setSecondBIE(BemProblemDriver.DUAL_INTERNAL_VARIABLE, BemProblemDriver.BOUNDARY_RECOVERY, BemProblemDriver.SELFREGULAR);

    // --------------------------------------------------------------------------------------------------

    IVector eBoundarySolution = BemTestsAuxiliaryClass.evaluateSolutionVector(eAssembler, problemDriver, loadCase);
    model.setBoundarySolutionOnNodes(eBoundarySolution);
    // if (print) {
    // System.out.print(BEMTestsAuxiliaryClass.printVector(eBoundarySolution,
    // print)); }

    eAssembler.evaluateVariables(1.0, 1.0);

    IVector eInternalDisplacementSolution = model.getInternalDisplacementSolutionFromNodesAsVector();
    // if (print) {
    // System.out.print(BEMTestsAuxiliaryClass.printVector(eInternalDisplacementSolution,
    // print)); }

    IVector eStressSolution = model.getSecondVariableFromActiveInitialFieldNodes(Degeneration.DIVAR);
    // if (print) {
    // System.out.print(BEMTestsAuxiliaryClass.printVector(eStressSolution,
    // print)); }

    // --------------------------------------------------------------------------------------------------

    BemTestsAuxiliaryClass.compareTwoVectors(getBoundarySolutionReference(), eBoundarySolution, exceptions, print);
    BemTestsAuxiliaryClass.compareTwoVectors(getInternalDisplacementSolutionReference(), eInternalDisplacementSolution, print);
    BemTestsAuxiliaryClass.compareTwoVectors(getStressSolutionReference(), eStressSolution, print);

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
    BemTestsAuxiliaryClass.compareSolutions(solutionsToCompare, sets, loadCase, 1e-4, print);

  }

  /**
   * getBoundarySolutionReference.
   * @return A vector
   **/
  private IVector getBoundarySolutionReference() {

    IVector v = new IVector(16);

    // v.setElement(0, -1000.0);
    v.setElement(1, 0.0);
    v.setElement(2, 500.0);
    v.setElement(3, 0.0);
    v.setElement(4, 1000.0);
    v.setElement(5, 0.0);
    v.setElement(6, 1000.0);
    v.setElement(7, -100.0);
    v.setElement(8, 1000.0);
    v.setElement(9, -200.0);
    v.setElement(10, 500.0);
    v.setElement(11, -200.0);
    // v.setElement(12, -1000.0);
    v.setElement(13, -200.0);
    // v.setElement(14, -1000.0);
    v.setElement(15, -100.0);

    return v;

  }

  /**
   * getInternalDisplacementSolutionReference.
   * @return A vector
   **/
  private IVector getInternalDisplacementSolutionReference() {

    IVector v = new IVector(2);
    v.setElement(0, 500.0);
    v.setElement(1, -100.0);

    return v;

  }

  /**
   * getStressSolutionReference.
   * @return A vector
   **/
  private IVector getStressSolutionReference() {

    int c = 3;
    IVector v = new IVector(c * 9);
    for (int i = 0; i < 9; i++) {
      v.setElement(c * i + 0, 1000.0);
      v.setElement(c * i + 1, 0.0);
      v.setElement(c * i + 2, 0.0);
    }

    return v;

  }

}