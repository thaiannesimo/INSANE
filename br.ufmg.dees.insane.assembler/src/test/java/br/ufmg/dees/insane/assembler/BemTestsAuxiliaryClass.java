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

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import junit.framework.TestCase;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A auxiliary test class for BemAssembler test classes.
 * 
 * @since January 2012
 */
public class BemTestsAuxiliaryClass {

  public static final String BOUNDARYSOLUTION = "BOUNDARYSOLUTION";
  public static final String INTERNALSOLUTION = "INTERNALSOLUTION";
  public static final String SECONDBIE_STRESS = "SECONDBIE_STRESS";
  public static final String SECONDBIE_STRAIN = "SECONDBIE_STRAIN";

  /**
   * Compares multiple solutions for multiple sets.
   * 
   * @param solutionKeys temp.
   * @param sets temp.
   * @param loadCase temp.
   * @param e precision [unit].
   * @param print display on console, true or false.
   */
  public static void compareSolutions(ArrayList<String> solutionKeys, ArrayList<Object[]> sets, LoadCase loadCase,
      double e, boolean print) {

    IVector[][] solutions = new IVector[solutionKeys.size()][sets.size()];
    for (int i = 0; i < sets.size(); i++) {

      try {
        solveSet(solutions, solutionKeys, sets.get(i), i, loadCase, e, print);
      } catch (Exception e1) {
        e1.printStackTrace();
      }

    }

    if (print) {
      System.out.println();
    }

    for (int i = 0; i < solutionKeys.size(); i++) {
      if (print) {
        System.out.println(solutionKeys.get(i));
      }
      for (int j = 1; j < solutions[i].length; j++) {
        if (print) {
          System.out.print("C0-C" + j + "\t");
        }
        compareTwoVectors(solutions[i][0], solutions[i][j], e, print);
        if (print) {
          System.out.println();
        }
      }
    }

  }

  /**
   * @param sets temp.
   */
  public static void setThreeBIEs(ArrayList<Object[]> sets) {
    for (int i = 0; i < sets.size(); i++) {
      sets.get(i)[2] = BemProblemDriver.STATE_VARIABLE_BIE;
      sets.get(i)[3] = BemProblemDriver.DUAL_INTERNAL_VARIABLE;
      sets.get(i)[4] = BemProblemDriver.INTERNAL_VARIABLE;
    }
  }

  /**
   * Compares multiple solutions.
   * 
   * @param solutions temp.
   * @param solutionKeys temp.
   * @param set temp.
   * @param setKey temp.
   * @param loadCase temp.
   * @param e precision [unit].
   * @param print display on console, true or false.
   * @throws Exception e
   */
  public static void solveSet(IVector[][] solutions, ArrayList<String> solutionKeys, Object[] set, int setKey,
      LoadCase loadCase, double e, boolean print) throws Exception {

    BemModel model = (BemModel) ((Assembler) set[0]).getModel();
    BemProblemDriver problemDriver = (BemProblemDriver) ((Assembler) set[0]).getModel().getProblemDriver();

    if (set.length > 5 && set[5] != null) {
      applySetInitialField(set);
    }

    if (set[0] instanceof BemExplicit) {
      BemExplicit eAssembler = (BemExplicit) set[0];
      String firstBieKey = (String) set[2];
      problemDriver.setFirstBIE(firstBieKey, (String) set[1], BemProblemDriver.SELFREGULAR);

      solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(
          eAssembler, problemDriver, loadCase);
      ((BemModel) eAssembler.getModel())
          .setBoundarySolutionOnNodes(solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey]);

      if (solutionKeys.contains(BemTestsAuxiliaryClass.INTERNALSOLUTION)) {
        eAssembler.evaluateInternalDisplacements();
        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = model
            .getInternalDisplacementSolutionFromNodesAsVector();
      }

      if (solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRESS)) {
        String secondBieKey = (String) set[3];
        problemDriver.setSecondBIE(secondBieKey, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);
        String variable = problemDriver.getSecondBIEVariableLabel();
        eAssembler.evaluateSecondBIE();
        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = model
            .getSecondVariableFromActiveInitialFieldNodes(variable);
      }

      if (solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
        String secondBieKey = (String) set[4];
        problemDriver.setSecondBIE(secondBieKey, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);
        String variable = problemDriver.getSecondBIEVariableLabel();
        eAssembler.evaluateSecondBIE();
        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = model
            .getSecondVariableFromActiveInitialFieldNodes(variable);
      }

    }

    if (set[0] instanceof BemImplicit) {

      BemImplicit iAssembler = (BemImplicit) set[0];
      String firstBieKey = (String) set[2];
      String secondBieKey = (String) set[3];
      problemDriver.setFirstBIE(firstBieKey, (String) set[1], BemProblemDriver.SELFREGULAR);
      problemDriver.setSecondBIE(secondBieKey, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);

      iAssembler.getModel().setProblemDriver(problemDriver);
      iAssembler.init();
      iAssembler.setLoading(loadCase);

      solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.BOUNDARYSOLUTION)][setKey] = evaluateSolutionVector(
          iAssembler.getmNx(), iAssembler.getXp());

      if (solutionKeys.contains(BemTestsAuxiliaryClass.INTERNALSOLUTION)) {
        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.INTERNALSOLUTION)][setKey] = evaluateSolutionVector(
            iAssembler.getmNui(), iAssembler.getXp());
      }

      if (solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRESS)) {
        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey] = evaluateSolutionVector(
            iAssembler.getmNs(), iAssembler.getXp());
      }

      if (solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)) {
        secondBieKey = (String) set[4];
        problemDriver.setSecondBIE(secondBieKey, BemProblemDriver.SELFREGULAR, BemProblemDriver.SELFREGULAR);

        iAssembler.init();
        iAssembler.setLoading(loadCase);

        solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey] = evaluateSolutionVector(
            iAssembler.getmNs(), iAssembler.getXp());
      }

    }

    if (solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRESS)
        && solutionKeys.contains(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)) {

      if (print) {
        System.out.print("\nC" + setKey + "- ");
      }

      if (set[0] instanceof BemImplicit) {

        model.setSecondVariableSolutionOnNodes(
            solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRESS)][setKey], Degeneration.DIVAR);
        model.setSecondVariableSolutionOnNodes(
            solutions[solutionKeys.indexOf(BemTestsAuxiliaryClass.SECONDBIE_STRAIN)][setKey], Degeneration.IVAR);

      }

      BemTestsAuxiliaryClass.checkElasticStressStrainRelation(((BemModel) ((Assembler) set[0]).getModel()), e, print);

    }

  }

  /**
   * @param set temp.
   */
  private static void applySetInitialField(Object[] set) {
    @SuppressWarnings("unchecked")
    HashMap<String, DoublePointValues> initialFieldNodesMap = (HashMap<String, DoublePointValues>) set[5];
    String field = (String) set[6];
    String[] elmLabel = (String[]) set[7];
    BemModel model = (BemModel) ((Assembler) set[0]).getModel();
    for (int i = 0; i < elmLabel.length; i++) {
      applyDomainField(elmLabel[i], initialFieldNodesMap, model, field);
    }
  }

  /**
   * Evaluate the result vector for the given set.
   * 
   * @param eAssembler temp.
   * @param problemDriver temp.
   * @param loadCase temp.
   * @return A vector with the solution.
   */
  public static IVector evaluateSolutionVector(BemExplicit eAssembler, BemProblemDriver problemDriver,
      LoadCase loadCase) {
    eAssembler.init();
    eAssembler.setLoading(loadCase);
    return evaluateSolutionVector(eAssembler);
  }

  /**
   * Evaluate the result vector for the given matrix system (Used for Explicit
   * Assemblers).
   * 
   * @param eAssembler temp.
   * @return A vector with the solution.
   */
  public static IVector evaluateSolutionVector(BemExplicit eAssembler) {
    IVector fed = new IVector(eAssembler.getCup().getNumRow());
    fed.mul(eAssembler.getCup(), eAssembler.getXp());
    LinearEquationSystems sel = new LinearEquationSystems();
    sel.croutSolver(eAssembler.getCuu(), fed);
    return sel.getXVector();
  }

  /**
   * Evaluate the result vector for the given matrix system (Used for Implicit
   * Assemblers).
   * 
   * @param mN Matrix N.
   * @param vY Prescribed values.
   * @return A vector with the solution.
   */
  public static IVector evaluateSolutionVector(IMatrix mN, IVector vY) {
    IVector vSol = new IVector(mN.getNumRow());
    IVector p1 = new IVector(mN.getNumRow());
    p1.mul(mN, vY);
    vSol.add(p1);
    return vSol;
  }

  /**
   * Sets the initial field.
   * 
   * @param elemLabel temp.
   * @param values temp.
   * @param model temp.
   * @param field temp.
   */
  public static void applyDomainField(String elemLabel, DoublePointValues values, BemModel model, String field) {

    BemElement element = (BemElement) model.getElement(elemLabel);
    element.setFieldLabel(field);
    element.setActive(true);

    if (model.getLoadingList().get(0).elmLineLoadContainsKey(element)) {
      model.getLoadingList().get(0).getElmLineLoad(element).clear();
    }

    ElementLoad eLoad = new ElementLineLoad();

    for (int i = 0; i < element.getIncidence().size(); i++) {

      eLoad.add(new PointLoad());
      eLoad.getPointLoadsList().get(i).setLoad(values);

    }

    eLoad.initShape();
    model.getLoadingList().get(0).addLineLoad(element, eLoad);

  }

  /**
   * Sets the initial field.
   * 
   * @param elemLabel temp.
   * @param initialFieldNodesMap temp.
   * @param model temp.
   * @param field temp.
   */
  public static void applyDomainField(String elemLabel, HashMap<String, DoublePointValues> initialFieldNodesMap,
      BemModel model, String field) {

    BemElement element = (BemElement) model.getElement(elemLabel);
    element.setFieldLabel(field);
    element.setActive(true);

    if (model.getLoadingList().get(0).elmLineLoadContainsKey(element)) {
      model.getLoadingList().get(0).getElmLineLoad(element).clear();
    }

    ElementLoad eLoad = new ElementLineLoad();
    int size = element.getNumberOfEquationsForInternalElementNodes();

    for (int i = 0; i < element.getIncidence().size(); i++) {

      eLoad.add(new PointLoad());

      String nLabel = element.getIncidence().get(i).getNode().getLabel();

      if (initialFieldNodesMap.containsKey(nLabel)) {

        DoublePointValues dpv = initialFieldNodesMap.get(nLabel);
        eLoad.getPointLoadsList().get(i).setLoad(dpv);

      } else {

        DoublePointValues dpv = new DoublePointValues();
        for (int j = 0; j < size; j++) {
          dpv.addPointValue(0.0);
        }
        eLoad.getPointLoadsList().get(i).setLoad(dpv);

      }

    }

    eLoad.initShape();
    model.getLoadingList().get(0).addLineLoad(element, eLoad);

  }

  /**
   * Sets the initial field.
   * 
   * @param initialFieldNodesMap temp.
   * @param model temp.
   * @param field temp.
   */
  public static void applyConstantDomainFieldOverCell(HashMap<String, DoublePointValues> initialFieldNodesMap,
      BemModel model, String field) {

    for (int i = 0; i < initialFieldNodesMap.size(); i++) {

      BemElement element = (BemElement) model.getElement((String) initialFieldNodesMap.keySet().toArray()[i]);
      element.setFieldLabel(field);
      element.setActive(true);

      if (model.getLoadingList().get(0).elmLineLoadContainsKey(element)) {
        model.getLoadingList().get(0).getElmLineLoad(element).clear();
      }

      ElementLoad eLoad = new ElementLineLoad();

      for (int j = 0; j < element.getIncidence().size(); j++) {

        eLoad.add(new PointLoad());
        DoublePointValues dpv = initialFieldNodesMap.get(element.getLabel());
        eLoad.getPointLoadsList().get(j).setLoad(dpv);

      }

      eLoad.initShape();
      model.getLoadingList().get(0).addLineLoad(element, eLoad);
    }

  }

  /**
   * Check Stress-Strain elastic relation on all nodes a given model.
   * 
   * @param model A BemModel.
   * @param tol Tolerance.
   * @param print display on console, true or false.
   */
  public static void checkElasticStressStrainRelation(BemModel model, double tol, boolean print) {
    if (print) {
      System.out.print("STRESS-STRAIN ELASTIC RELATION\t");
    }
    ListIterator<Node> nodeslist = model.getNodesList().listIterator();
    while (nodeslist.hasNext()) {
      BemNode node = (BemNode) nodeslist.next();
      if (node.isActive()) {
        if (print) {
          System.out.print(node.getLabel() + ":\t");
        }
        checkElasticStressStrainRelation(node.getLabel(), model, tol, print);
        if (print) {
          System.out.print("\t");
        }
      }
    }
  }

  /**
   * Check Stress-Strain elastic relation on a given node.
   * 
   * @param node Node label.
   * @param model A BemModel.
   * @param tol Tolerance.
   * @param print display on console, true or false.
   */
  public static void checkElasticStressStrainRelation(String node, BemModel model, double tol, boolean print) {

    BemNode n = (BemNode) model.getNode(node);
    Material m = n.getDgn().getMaterial();

    IVector realStress = (IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
    IVector realStrain = (IVector) n.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);

    IMatrix mE = model.getGlobalAnalysisModel().getDualInternalVariablesOperator(m.getPs());

    IVector elasticStress = mE.mul(realStrain);

    // ArrayList<BemElement> cppInternalElements =
    // model.getNodeInternalElements(n);
    //
    // // (* If there is an initial field prescribed in the node, S = C:(E -
    // Eo). *)
    // for (int j = 0; j < cppInternalElements.size(); j++) {
    // BemElement e = cppInternalElements.get(j);
    // ElementNode elmNode =
    // e.getIncidence().get(cppInternalElements.get(j).whichNode(n));
    // ArrayList<Double> dpv = e.getElementNodeInternalElementField(elmNode);
    //
    // if (dpv != null) {
    //
    // double aux = 0.0;
    // if (n.isInternal()) {
    // aux = 1.0 / cppInternalElements.size();
    // } else {
    // aux = 0.5 / cppInternalElements.size();
    // }
    //
    // IVector initialField = new IVector(dpv.size());
    // for (int i = 0; i < dpv.size(); i++) { initialField.setElement(i,
    // dpv.get(i)); }
    //
    // IVector inelasticStress = new IVector(initialField.getSize());
    //
    // // (* If the initial field is a strain field. *)
    // if
    // (e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD))
    // {
    // inelasticStress = mE.mul(initialField);
    // inelasticStress.scale(aux);
    // elasticStress.sub(inelasticStress);
    // }
    //
    // // (* If the initial field is a stress field. *)
    // if
    // (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD))
    // {
    // inelasticStress = initialField.scale2(aux);
    // elasticStress.sub(inelasticStress);
    // }
    // }
    // }

    compareTwoVectors(realStress, elasticStress, print);

  }

  /**
   * Verify two vector with an error margin.
   * 
   * @param v1 reference vector.
   * @param v2 test vector.
   * @param tol precision [unit].
   * @param print display on console, true or false.
   */
  public static void compareTwoVectors(IVector v1, IVector v2, double tol, boolean print) {
    for (int i = 0; i < v1.getSize(); i++) {
      double d1 = v1.getElement(i);
      double d2 = v2.getElement(i);
      compareTwoValues(d1, d2, tol, print);
    }

  }

  /**
   * Verify two vector with an error margin.
   * 
   * @param v1 reference vector.
   * @param v2 test vector.
   * @param print display on console, true or false.
   */
  public static void compareTwoVectors(IVector v1, IVector v2, boolean print) {
    compareTwoVectors(v1, v2, new ArrayList<Integer>(), print);
  }

  /**
   * Verify two vector with an error margin.
   * 
   * @param v1 reference vector.
   * @param v2 test vector.
   * @param exceptions An ArrayList<Integer>.
   * @param print display on console, true or false.
   */
  public static void compareTwoVectors(IVector v1, IVector v2, ArrayList<Integer> exceptions, boolean print) {

    TestCase.assertEquals("error", v1.getSize(), v2.getSize());

    double tol = 0.0;
    for (int i = 0; i < v1.getSize(); i++) {
      tol += (v1.getElement(i) * v1.getElement(i) + v2.getElement(i) * v2.getElement(i)) / 2.0;
    }
    tol /= v1.getSize();
    tol = Math.pow(tol, 0.5) / 1E7;

    for (int i = 0; i < v1.getSize(); i++) {
      double d1 = v1.getElement(i);
      double d2 = v2.getElement(i);
      if (!exceptions.contains(i)) {

        compareTwoValues(d1, d2, tol, print);

      }
    }
  }

  /**
   * Verify two vector with an error margin.
   * 
   * @param d1 reference double.
   * @param d2 test double.
   * @param tol precision [unit].
   * @param print display on console, true or false.
   */
  public static void compareTwoValues(double d1, double d2, double tol, boolean print) {

    if (print) {
      DecimalFormat exp = new DecimalFormat("0E00");
      if (Math.abs(d1) > tol) {
        System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t");
      } else {
        System.out.print(exp.format(0) + "\t");
      }
    }

    if (Math.abs(d1) > tol) {
      TestCase.assertEquals("error", 0.0, Math.abs((d2 - d1) / d1), tol);
    } else {
      TestCase.assertEquals("error", 0.0, d2, tol);
    }

  }

  /**
   * @param m1 reference matrix.
   * @param m2 test matrix.
   * @param e tolerance.
   * @param print display on console, true or false.
   */
  public static void compareTwoMatrices(IMatrix m1, IMatrix m2, double e, boolean print) {
    TestCase.assertEquals("error", m1.getNumRow(), m2.getNumRow());
    TestCase.assertEquals("error", m1.getNumCol(), m2.getNumCol());
    for (int i = 0; i < m1.getNumRow(); i++) {
      for (int j = 0; j < m1.getNumCol(); j++) {
        double d1 = m1.getElement(i, j);
        double d2 = m2.getElement(i, j);
        if (print) {
          DecimalFormat exp = new DecimalFormat("0E00");
          if (Math.abs(d1) > 1e-10) {
            System.out.print(exp.format(Math.abs((d2 - d1) / d1)) + "\t");
          } else {
            System.out.print(exp.format(0) + "\t");
          }
        }
        if (Math.abs(d1) > 1e-10) {
          TestCase.assertEquals("error", 0.0, (d2 - d1) / d1, e);
        } else {
          TestCase.assertEquals("error", 0.0, d2, 1e-10);
        }
      }
    }
  }

  /**
   * Prints a vector.
   * 
   * @param v A IVector.
   * @param print display on console, true or false.
   * @return A string to be printed.
   */
  public static String printVector(IVector v, boolean print) {
    String s = "\n\n";
    if (print) {
      for (int i = 0; i < v.getSize(); i++) {
        s += v.getElement(i) + "\n";
      }
    }
    return s;
  }

}
