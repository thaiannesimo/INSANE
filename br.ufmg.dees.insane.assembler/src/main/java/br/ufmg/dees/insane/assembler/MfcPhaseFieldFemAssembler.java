package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This assembler representes a Multifreedom Constraint sparse assembler for a
 * FEM analysis. See Felippa, Carlos A. Introduction to Finite Elements Methods.
 * University of Colorado, 2004, USA.
 * 
 * @author Hugo Mouro Leão
 * @date 22/04/2022
 */
public class MfcPhaseFieldFemAssembler extends PhaseFieldFemAssemblerSparse {

  /**
   * Stores the number of degrees of freedom non-associated to master or slaves.
   */
  private int numberOfUDofs;

  /**
   * Stores the number of masters degrees of freedom.
   */
  private int numberOfMDofs;

  /**
   * Stores the number of slaves degrees of freedom.
   */
  private int numberOfSDofs;

  /**
   * Stores the relation between the nodes label and its position in nodesList
   * of INSANE model.
   */
  private HashMap<String, Integer> nodesListIndex = new HashMap<String, Integer>();

  /**
   * Stores the relation between slaves and masters equations.
   */
  private HashMap<Integer, ArrayList<Integer>> slavesRelation = new HashMap<Integer, ArrayList<Integer>>();

  /**
   * Stores the multiplier of each slave.
   */
  private HashMap<Integer, ArrayList<Double>> slavesMultipliers = new HashMap<Integer, ArrayList<Double>>();

  /**
   * Stores the constant to be added to the slave displacement.. Relation of
   * vector g.
   */
  private HashMap<Integer, Double> slavesConstants = new HashMap<Integer, Double>();

  @Override
  public void numberEquations() {
    initEquations();

    int negativeEq = 0;
    int positiveEq = 0;

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      nodesListIndex.put(node.getLabel(), k);

      // Numbering displacement equations
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          positiveEq++;
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, positiveEq);
        } else {
          negativeEq++;
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -negativeEq);
        }
        this.setSizeOfX(this.getSizeOfX() + 1);
      }

      // Numbering phase-field equations
      int i = 0;
      if (!node.nodeValuesContainsKey(Node.ADDITIONAL_RESTRAINTS) || !node.getNodeValues(Node.ADDITIONAL_RESTRAINTS).getBooleanPointValue(i)) {
        this.setSizeOfXufi(this.getSizeOfXufi() + 1);
        node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(0, this.getSizeOfXufi());
        this.setSizeOfX(this.getSizeOfX() + 1);
      } else {
        this.setSizeOfXpfi(this.getSizeOfXpfi() + 1);
        node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(0, -this.getSizeOfXpfi());
        this.setSizeOfX(this.getSizeOfX() + 1);
      }
    }

    this.renumberEquations();
    this.mountSlaveMasterRelation();
    this.setSizeOfXu();
  }

  /**
   * This method renumber the equations in order to number the U dofs, then the
   * M dofs and the S dofs.
   */
  private void renumberEquations() {
    ArrayList<Integer> uEq = new ArrayList<Integer>();
    ArrayList<Integer> mEq = new ArrayList<Integer>();
    ArrayList<Integer> sEq = new ArrayList<Integer>();

    // Storing the U, M and S dofs
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    for (int k = 0; k < listNodes.size(); k++) {
      Node node = listNodes.get(k);
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (eq > 0) {
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
            uEq.add(eq);
          } else {
            StringPointValues masterSlaves = (StringPointValues) node.getNodeValues(Node.MASTER_SLAVE_DOF);
            String aux = masterSlaves.getStringPointValue(i);
            if (aux.equals("false")) {
              // This squation is unknow
              uEq.add(eq);
            } else {
              // This equation is slave
              sEq.add(eq);

              // Setting the master equations of this slave equation
              ArrayList<String> masterSlaveEquationTerms = getMasterSlaveEquationTerms(aux);
              ArrayList<Integer> master = getMasterEquations(masterSlaveEquationTerms);

              for (int j = 0; j < master.size(); j++) {
                int masterEq = master.get(j);
                if (!mEq.contains(masterEq)) {
                  mEq.add(masterEq);
                }
              }

            }
          }
        }
      }
    }

    // Removing master equations from unknown equations
    for (int i = 0; i < mEq.size(); i++) {
      int masterEq = mEq.get(i);
      if (uEq.contains(masterEq)) {
        int index = uEq.indexOf(masterEq);
        uEq.remove(index);
      }
    }

    // Renumbering the dofs
    this.numberOfUDofs = uEq.size();
    this.numberOfMDofs = mEq.size();
    this.numberOfSDofs = sEq.size();

    for (int k = 0; k < listNodes.size(); k++) {
      Node node = listNodes.get(k);
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int newEqNumber;
        int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (eq > 0) {
          if (mEq.contains(eq)) {
            newEqNumber = this.numberOfUDofs + mEq.indexOf(eq) + 1;
          } else if (sEq.contains(eq)) {
            newEqNumber = this.numberOfUDofs + this.numberOfMDofs + sEq.indexOf(eq) + 1;
          } else { // U dofs
            newEqNumber = uEq.indexOf(eq) + 1;
          }
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, newEqNumber);
        }
      }
    }

  }

  /**
   * Returns the terms of master slave equation.
   * 
   * @param masterSlaveEquation Master slave equation.
   * @return Arraylist with the master slave equations terms.
   */
  private ArrayList<String> getMasterSlaveEquationTerms(String masterSlaveEquation) {
    Pattern p = Pattern.compile("((?<=\\A|[+-])[^+-]+)|([+,-])");
    Matcher m = p.matcher(masterSlaveEquation);
    ArrayList<String> aux = new ArrayList<String>();
    while (m.find()) {
      aux.add(m.group());
    }
    for (int i = 0; i < aux.size(); i++) {
      String item = aux.get(i);
      if (item.equals("+") || item.equals("-")) {
        aux.set(i + 1, item + aux.get(i + 1));
      }
    }
    aux.removeIf(i -> i.equals("+") || i.equals("-"));
    return aux;
  }

  /**
   * Returns the constant of master slave equation
   * 
   * @param masterSlaveEquationTerms The master slave equation terms.
   * @return The master slave equation constant.
   */
  private double getConstant(ArrayList<String> masterSlaveEquationTerms) {
    for (int i = 0; i < masterSlaveEquationTerms.size(); i++) {
      String term = masterSlaveEquationTerms.get(i);
      Pattern p = Pattern.compile("[\\w]+_[\\w]");
      Matcher m = p.matcher(term);
      if (!m.find()) {
        return Double.parseDouble(term);
      }
    }
    return 0;
  }

  /**
   * Returns the multipliers of master slave equation.
   * 
   * @param masterSlaveEquationTerms The master slave equation terms.
   * @return Array list of master slave equation multipliers.
   */
  private ArrayList<Double> getMultipliers(ArrayList<String> masterSlaveEquationTerms) {
    ArrayList<Double> multipliers = new ArrayList<Double>();
    for (int i = 0; i < masterSlaveEquationTerms.size(); i++) {
      String term = masterSlaveEquationTerms.get(i);
      Pattern p = Pattern.compile("[\\w]+_[\\w]");
      Matcher m = p.matcher(term);
      if (m.find()) {
        double multiplier = 1.0;
        String dof = m.group();
        String multiplierString = term.replace(dof, "").replace("*", "");
        if (!multiplierString.isEmpty()) {
          multiplier = Double.parseDouble(multiplierString);
        }
        multipliers.add(multiplier);
      }
    }
    return multipliers;
  }

  /**
   * Returns the master equations.
   * 
   * @param masterSlaveEquationTerms The master slave equation terms.
   * @return The master equations.
   */
  private ArrayList<Integer> getMasterEquations(ArrayList<String> masterSlaveEquationTerms) {
    ArrayList<Integer> equations = new ArrayList<Integer>();
    for (int i = 0; i < masterSlaveEquationTerms.size(); i++) {
      String term = masterSlaveEquationTerms.get(i);
      Pattern p = Pattern.compile("[\\w]+_[\\w]");
      Matcher m = p.matcher(term);
      if (m.find()) {
        String nodeDirection = m.group();

        // Getting node
        Pattern p2 = Pattern.compile(".*(?=_)");
        Matcher m2 = p2.matcher(nodeDirection);
        m2.find();
        String nodeLabel = m2.group();
        Node node = this.getModel().getNodesList().get(nodesListIndex.get(nodeLabel));

        // Getting node dof
        Pattern p3 = Pattern.compile("(?=_).*");
        Matcher m3 = p3.matcher(nodeDirection);
        m3.find();
        int nodeDof = Integer.parseInt(m3.group().substring(1));

        // Getting the master equation
        int masterEq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(nodeDof - 1);

        equations.add(masterEq);
      }
    }
    return equations;
  }

  /**
   * This method mounts the relation between slaves and masters degrees of
   * freedom.
   */
  private void mountSlaveMasterRelation() {
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    for (int k = 0; k < listNodes.size(); k++) {
      Node node = listNodes.get(k);
      if (node.getNodeValues().containsKey(Node.MASTER_SLAVE_DOF)) {
        StringPointValues masterSlaves = (StringPointValues) node.getNodeValues(Node.MASTER_SLAVE_DOF);
        IntPointValues eq = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          String aux = masterSlaves.getStringPointValue(i);
          if (!(aux.equals("false"))) {
            // This node is slave
            int slaveEq = eq.getIntPointValue(i);

            // Setting the master equations of this slave equation
            ArrayList<String> masterSlaveEquationTerms = getMasterSlaveEquationTerms(aux);
            ArrayList<Integer> master = getMasterEquations(masterSlaveEquationTerms);
            ArrayList<Double> multipliers = getMultipliers(masterSlaveEquationTerms);
            double constant = getConstant(masterSlaveEquationTerms);

            this.slavesRelation.put(slaveEq, master);
            this.slavesMultipliers.put(slaveEq, multipliers);
            this.slavesConstants.put(slaveEq, constant);
          }
        }
      }
    }
  }

  /**
   * This method returns a transformation matrix that relates the slave and
   * masters degrees of freedom: us = T * um us: The slaves dofs um: The master
   * dofs T: The transformation matrix
   * 
   * @return The transformation matrix
   */
  private IMatrix masterSlaveTransformationMatrix() {
    IMatrix t = new IMatrix(this.numberOfSDofs, this.numberOfMDofs);
    for (int i = 0; i < t.getNumRow(); i++) {
      int slaveEq = this.numberOfUDofs + this.numberOfMDofs + 1 + i;
      ArrayList<Integer> masters = this.slavesRelation.get(slaveEq);
      ArrayList<Double> multipliers = this.slavesMultipliers.get(slaveEq);
      for (int j = 0; j < masters.size(); j++) {
        int masterEq = masters.get(j);
        double multiplier = multipliers.get(j);
        int columnOfTMatrix = masterEq - this.numberOfUDofs - 1;
        t.setElement(i, columnOfTMatrix, multiplier);
      }
    }
    return t;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    SparseMatrix kuu = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
        int b = redEquations[j];
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0 && b > 0 && a <= this.numberOfUDofs && b <= this.numberOfUDofs) {
            kuu.setElement(a - 1, b - 1, kuu.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    // Initializing the Arrays to represent the vectors of the sparse matrix
    int arraySize = kuu.getAx().length + 2 * this.numberOfUDofs * this.numberOfMDofs;
    arraySize += this.numberOfMDofs * this.numberOfMDofs;
    ArrayList<Double> ax = new ArrayList<Double>(arraySize);
    int[] ap = new int[this.numberOfUDofs + this.numberOfMDofs + 1];
    ArrayList<Integer> ai = new ArrayList<Integer>(arraySize);

    // Getting the master slave transformation matrix
    IMatrix t = this.masterSlaveTransformationMatrix();

    // Getting the matrix K12
    IMatrix k12 = this.getKum();
    k12.add(this.getKus().mul2(t));

    // Getting the matrix k22
    IMatrix k22 = this.getKmm();
    k22.add(t.transpose3().mul2(this.getKms().transpose3()));
    k22.add(this.getKms().mul2(t));
    k22.add(t.transpose3().mul2(this.getKss()).mul2(t));

    int counter = 0;

    // Filling the columns from 0 to numberOfUDofs
    for (int i = 0; i < this.numberOfUDofs; i++) {
      // Filling the part of Kuu
      int firstElmIndex = kuu.getAp()[i];
      int lastElmIndex = kuu.getAp()[i + 1];
      int nElm = lastElmIndex - firstElmIndex;
      ap[i] = counter;
      for (int j = 0; j < nElm; j++) {
        int elmIndex = firstElmIndex + j;
        ai.add(kuu.getAi()[elmIndex]);
        ax.add(kuu.getAx()[elmIndex]);
        counter++;
      }

      // Filling the part of K21
      for (int j = 0; j < k12.getNumCol(); j++) {
        double nextElm = k12.getElement(i, j);
        if (nextElm != 0) {
          ai.add(this.numberOfUDofs + j);
          ax.add(nextElm);
          counter++;
        }
      }
    }

    // Filling the columns from numberOfUDofs until last column
    for (int i = 0; i < this.numberOfMDofs; i++) {
      ap[i + this.numberOfUDofs] = counter;
      // Filling the part of K12
      for (int j = 0; j < k12.getNumRow(); j++) {
        double nextElm = k12.getElement(j, i);
        if (nextElm != 0) {
          ai.add(j);
          ax.add(nextElm);
          counter++;
        }
      }

      // Filling the part of K22
      for (int j = 0; j < k22.getNumRow(); j++) {
        double nextElm = k22.getElement(j, i);
        if (nextElm != 0) {
          ai.add(this.numberOfUDofs + j);
          ax.add(nextElm);
          counter++;
        }
      }
    }
    ap[this.numberOfUDofs + this.numberOfMDofs] = counter;

    double[] axAux = new double[ax.size()];
    int[] aiAux = new int[ax.size()];
    for (int i = 0; i < ax.size(); i++) {
      axAux[i] = ax.get(i);
      aiAux[i] = ai.get(i);
    }

    kuu.setSysOrder(this.numberOfUDofs + this.numberOfMDofs);
    kuu.setNumCol(kuu.getSysOrder());
    kuu.setNumRow(kuu.getSysOrder());
    kuu.setAx(axAux);
    kuu.setAi(aiAux);
    kuu.setAp(ap);

    return kuu;
  }

  /**
   * This method returns the incremental stiffness matrix in a IMatrix
   * 
   * @return The incremental stiffness IMatrix
   * @throws Exception
   */
  public IMatrix getIncrementalCuu2() throws Exception {
    int matrixSize = this.numberOfUDofs + this.numberOfMDofs;
    IMatrix kr = new IMatrix(matrixSize, matrixSize);

    IMatrix t = this.masterSlaveTransformationMatrix();

    // Seting K11
    kr.set(this.getKuu(), 0, 0);

    // Setting K12
    IMatrix aux = this.getKum();
    aux.add(this.getKus().mul2(t));
    kr.set(aux, 0, this.numberOfUDofs);

    // Seting K21
    kr.set(aux.transpose3(), this.numberOfUDofs, 0);

    // Seting K22
    aux = this.getKmm();
    aux.add(t.transpose3().mul2(this.getKms().transpose3()));
    aux.add(this.getKms().mul2(t));
    aux.add(t.transpose3().mul2(this.getKss()).mul2(t));
    kr.set(aux, this.numberOfUDofs, this.numberOfUDofs);

    SparseMatrix sm = new SparseMatrix(kr);
    return (sm);
  }

  /**
   * This method returns the stiffness matrix related to unknowns (u-u) dofs.
   * 
   * @return The IMatrix kuu.
   * @throws Exception
   */
  private IMatrix getKuu() throws Exception {
    IMatrix kuu = new IMatrix(this.numberOfUDofs, this.numberOfUDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = 1; // First line
          int ll = this.numberOfUDofs; // Last line
          int fc = 1; // First column
          int lc = this.numberOfUDofs; // First column
          int lp = a - 1; // Line position
          int cp = b - 1; // Column position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kuu.setElement(lp, cp, kuu.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kuu;
  }

  /**
   * This method returns the stiffness matrix related to unknowns and masters
   * (u-m) dofs.
   * 
   * @return The IMatrix kum
   * @throws Exception
   */
  private IMatrix getKum() throws Exception {
    IMatrix kum = new IMatrix(this.numberOfUDofs, this.numberOfMDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = 1; // First line
          int ll = this.numberOfUDofs; // Last line
          int fc = this.numberOfUDofs + 1; // First column
          int lc = this.numberOfUDofs + this.numberOfMDofs; // First column
          int lp = a - 1; // Line position
          int cp = b - this.numberOfUDofs - 1; // Column position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kum.setElement(lp, cp, kum.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kum;
  }

  /**
   * This method returns the stiffness matrix related to unknowns and slaves
   * (u-s) dofs.
   * 
   * @return The IMatrix kus
   * @throws Exception
   */
  private IMatrix getKus() throws Exception {
    IMatrix kus = new IMatrix(this.numberOfUDofs, this.numberOfSDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = 1; // First line
          int ll = this.numberOfUDofs; // Last line
          int fc = this.numberOfUDofs + this.numberOfMDofs + 1; // First column
          int lc = this.getNumberOfDofs(); // First column
          int lp = a - 1; // Line position
          int cp = b - this.numberOfUDofs - this.numberOfMDofs - 1; // Column
                                                                    // position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kus.setElement(lp, cp, kus.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kus;
  }

  /**
   * This method returns the stiffness matrix related to masters (m-m) dofs.
   * 
   * @return The IMatrix kum
   * @throws Exception
   */
  private IMatrix getKmm() throws Exception {
    IMatrix kmm = new IMatrix(this.numberOfMDofs, this.numberOfMDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = this.numberOfUDofs + 1; // First line
          int ll = this.numberOfUDofs + this.numberOfMDofs; // Last line
          int fc = this.numberOfUDofs + 1; // First column
          int lc = this.numberOfUDofs + this.numberOfMDofs; // First column
          int lp = a - this.numberOfUDofs - 1; // Line position
          int cp = b - this.numberOfUDofs - 1; // Column position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kmm.setElement(lp, cp, kmm.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kmm;
  }

  /**
   * This method returns the stiffness matrix related to masters and slaves
   * (m-s) dofs.
   * 
   * @return The IMatrix kms
   * @throws Exception
   */
  private IMatrix getKms() throws Exception {
    IMatrix kms = new IMatrix(this.numberOfMDofs, this.numberOfSDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = this.numberOfUDofs + 1; // First line
          int ll = this.numberOfUDofs + this.numberOfMDofs; // Last line
          int fc = this.numberOfUDofs + this.numberOfMDofs + 1; // First column
          int lc = this.getNumberOfDofs(); // First column
          int lp = a - this.numberOfUDofs - 1; // Line position
          int cp = b - this.numberOfUDofs - this.numberOfMDofs - 1; // Column
                                                                    // position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kms.setElement(lp, cp, kms.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kms;
  }

  /**
   * This method returns the stiffness matrix related to slaves (s-s) dofs.
   * 
   * @return The IMatrix kss
   * @throws Exception
   */
  private IMatrix getKss() throws Exception {
    IMatrix kss = new IMatrix(this.numberOfSDofs, this.numberOfSDofs);
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          int fl = this.numberOfUDofs + this.numberOfMDofs + 1; // First line
          int ll = this.getNumberOfDofs(); // Last line
          int fc = this.numberOfUDofs + this.numberOfMDofs + 1; // First column
          int lc = this.getNumberOfDofs(); // First column
          int lp = a - this.numberOfUDofs - this.numberOfMDofs - 1; // Line
                                                                    // position
          int cp = b - this.numberOfUDofs - this.numberOfMDofs - 1; // Column
                                                                    // position
          if (a >= fl && b >= fc && a <= ll && b <= lc) {
            kss.setElement(lp, cp, kss.getElement(lp, cp) + c.getElement(i, j));
          }
        }
      }
    }
    return kss;
  }

  /**
   * @return Returns the number of total dofs: unknowns, masters and slaves.
   */
  public int getNumberOfDofs() {
    return this.numberOfUDofs + this.numberOfMDofs + this.numberOfSDofs;
  }

  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    // int j = 0;
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0 && k <= (this.numberOfUDofs + this.numberOfMDofs)) {
            aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (aux);
  }

  @Override
  public void setXu(IVector xu) {
    Node node;
    IVector x = this.getCompleteDisplacementVector(xu);
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, x.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getNumberOfDofs());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }

  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getNumberOfDofs());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
    }
    return (efv);
  }

  /**
   * Vetor gs
   * 
   * @return Retorna o vetor gs
   */
  private IVector getGs() {
    ArrayList<Integer> keys = new ArrayList<>(this.slavesConstants.keySet());
    IVector gs = new IVector(keys.size());
    for (int i = 0; i < keys.size(); i++) {
      int key = keys.get(i);
      double constant = this.slavesConstants.get(key);
      gs.setElement(key - this.numberOfUDofs - this.numberOfMDofs - 1, constant);
    }
    return gs;
  }

  @Override
  public IVector setProportionalLoad() throws Exception {
    int vectorSize = this.getNumberOfDofs();
    IVector efv = new IVector(vectorSize);
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (lcase.isIncremental()) {
        this.setLoading(lcase, 0.0);
        efv = this.getEp();
        IVector aux = new IVector(vectorSize);
        // aux.sub(this.getNp(), new IVector(this. getCupXp()));//need to be
        // fixed to perform non linear analysis with prescribed displacements
        aux.sub(this.getNp(), new IVector(vectorSize));
        efv.add(aux);
      }
    }

    IVector resp = this.getReducedForcesVector(efv);

    return resp;
  }

  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getNumberOfDofs());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
    }
    IVector resp = this.getReducedForcesVector(efv);

    return resp;
  }

  /**
   * Sets the size of Xu, specific for this assembler (unknown + masters dofs).
   */
  private void setSizeOfXu() {
    super.setSizeOfXu(this.numberOfUDofs + this.numberOfMDofs);
  }

  /**
   * Returns the complete displacement vector through the reduced vector.
   * Complete displacement vector: u = [uu um us] Reduced vector: uuum = [uu um]
   * This method performs: u = [(uu) (um) (T * um + gs) ]
   * 
   * @param uuum The reduced vector
   * @return
   */
  public IVector getCompleteDisplacementVector(IVector uuum) {
    // Getting the vetor uu
    IVector uu = new IVector(this.numberOfUDofs);
    uu.set(uuum.getVector(0, this.numberOfUDofs));

    // Getting the vector um
    IVector um = new IVector(this.numberOfMDofs);
    um.set(uuum.getVector(this.numberOfUDofs, this.numberOfMDofs));

    // Calculating the vector us
    IVector us = new IVector(this.numberOfSDofs);
    IMatrix t = this.masterSlaveTransformationMatrix();
    us.mul(t, um);
    us.add(this.getGs());

    // Mounting the complete displacement vector
    uu.expands(um);
    uu.expands(us);

    return uu;
  }

  /**
   * This method returns the reduced forces vector through the complete vector.
   * Complete displacement vector: f = [fu fm fs] Reduced vector: fum = [(fu -
   * Kus*gs) (fm - Kms*gs + T^T * fs - T^T*Kss*gs)]
   * 
   * @param f
   * @return
   */
  public IVector getReducedForcesVector(IVector f) throws Exception {
    // Getting the vector fu
    IVector fu = new IVector(this.numberOfUDofs);
    fu.set(f.getVector(0, this.numberOfUDofs));

    // Getting the vector fm
    IVector fm = new IVector(this.numberOfMDofs);
    fm.set(f.getVector(this.numberOfUDofs, this.numberOfMDofs));

    // Transformation matrix
    IMatrix t = this.masterSlaveTransformationMatrix();
    t.transpose();

    // Getting the vector fs
    IVector fs = new IVector(this.numberOfSDofs);
    fs.set(f.getVector(this.numberOfUDofs + this.numberOfMDofs, this.numberOfSDofs));

    // Mounting the final vector

    IVector parcel1 = new IVector(this.numberOfUDofs);
    parcel1.mul(this.getKus(), this.getGs());
    fu.sub(parcel1);

    IVector parcel2 = new IVector(this.numberOfMDofs);
    parcel2.mul(this.getKms(), this.getGs());

    IVector parcel3 = new IVector(t.getNumRow());
    parcel3.mul(t, fs);
    parcel3.add(fm);

    IVector parcel4 = new IVector(t.getNumRow());
    IVector aux = new IVector(this.numberOfSDofs);
    aux.mul(this.getKss(), getGs());
    parcel4.mul(t, aux);

    fm.sub(parcel2);
    fm.add(parcel3);
    fm.sub(parcel4);

    fu.expands(fm);

    return fu;
  }

  @Override
  public void setSparseDs() {

    // Auxiliary variables
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    int n = this.numberOfUDofs; // number of equations
    Element e; // auxiliary
    int[] elmEqs; // Element's equation numbers
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    while (elements.hasNext()) {
      e = elements.next();
      elmEqs = this.getElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0 && a <= this.numberOfUDofs && b <= this.numberOfUDofs) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown
                                               // b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    this.setAi(new int[nnz]); // Row pointers of the sparse data structure
    this.setAp(new int[n + 1]); // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        this.setAi(count, graph.get(i).pollFirst());
        count++;
      }
      this.setAp(i + 1, count);
      ;
    }

  }

  @Override
  public void init() {
    this.initAditionalKeys();
    this.getModel().init();
    this.numberEquations();
    this.setSparseDs();
    this.setSparseDsPf();
    this.initLoading();
  }

}
