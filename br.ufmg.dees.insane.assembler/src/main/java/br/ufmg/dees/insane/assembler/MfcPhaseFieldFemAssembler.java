package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

public class MfcPhaseFieldFemAssembler extends PhaseFieldFemAssembler {
  
  /**
   * Stores the equations related to non-master unknow degrees of freedom.
   */
  private ArrayList<Integer> uEq = new ArrayList<Integer>();
  
  /**
   * Stores the masters equations.
   */
  private ArrayList<Integer> mEq = new ArrayList<Integer>();
  
  /**
   * Stores the slaves equations.
   */
  private ArrayList<Integer> sEq = new ArrayList<Integer>();
  
  /**
   * Stores the relation between the nodes label and its position in nodesList of INSANE model.
   */
  private HashMap<String, Integer> nodesListIndex = new HashMap<String, Integer>();
  
  /**
   * Stores the relation between slaves and masters equations. 
   */
  private HashMap<Integer, Integer> slavesRelation = new HashMap<Integer, Integer>();
  
  /**
   * Stores the order of the system of equations
   */
  private ArrayList<Integer> assemblerEquationsOrder = new ArrayList<Integer>();

  private int restrictedEquations;
  private int nonRestrictedEquations;
  
  @Override
  public void numberEquations() {
     initEquations();
     
     restrictedEquations = 0;
     nonRestrictedEquations = 0;
    
     Node node;
     ArrayList<Node> listNodes = this.getModel().getNodesList();
     for (int k = 0; k < listNodes.size(); k++) {
       node = listNodes.get(k);
       nodesListIndex.put(node.getLabel(), k);
       
       // Numbering displacement equations
       for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
         if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
           nonRestrictedEquations++;
           node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nonRestrictedEquations);
         } else {
           restrictedEquations++;
           node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -restrictedEquations);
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
        
     this.mountMfcArrays();
     this.mountAssemblerEquationOrder();
     this.setSizeOfXu();
   }
  
  /**
   * This method separates the equations related to unknow, master and slaves degrees of freedom.
   */
   private void mountMfcArrays() {
     ArrayList<Node> listNodes = this.getModel().getNodesList();
     for (int k = 0; k < listNodes.size(); k++) {
       Node node = listNodes.get(k);
       for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
         int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
         if (eq > 0) {
           if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
             this.uEq.add(eq);
           } else {
             StringPointValues masterSlaves = (StringPointValues) node.getNodeValues(Node.MASTER_SLAVE_DOF);
             String aux = masterSlaves.getStringPointValue(i);
             if (aux.equals("false")) {
               this.uEq.add(eq);
             } else {
               int slaveEq = eq;
               int masterEq = this.searchMasterEquation(aux);
               this.slavesRelation.put(slaveEq, masterEq);
               
               // Setting slave equation
               this.sEq.add(slaveEq);
               // Setting master equation
               if (!this.mEq.contains(masterEq)) {
                 this.mEq.add(masterEq);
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

   }
  
  /**
   * This method is responsible to search for a master equation.
   * @param masterSlaveLabel A string in the form "a-b" where "a" 
   * is the label of the master node, and "b" the master direction.
   * @return The master equation.
   */
  private int searchMasterEquation(String masterSlaveLabel) {
    String masterNodeLabel = masterSlaveLabel.substring(0, masterSlaveLabel.indexOf("-"));
    String dof = masterSlaveLabel.substring(masterSlaveLabel.indexOf("-") + 1, masterSlaveLabel.length());
    int position = Integer.parseInt(dof) - 1;
    Node node = this.getModel().getNodesList().get(nodesListIndex.get(masterNodeLabel));
    int masterEq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(position);
    return masterEq;
  }
  
  private void mountAssemblerEquationOrder() {
    for (int i = 0; i < uEq.size(); i++) {
      assemblerEquationsOrder.add(uEq.get(i));
    }
    for (int i = 0; i < mEq.size(); i++) {
      assemblerEquationsOrder.add(mEq.get(i));
    }
    for (int i = 0; i < sEq.size(); i++) {
      assemblerEquationsOrder.add(sEq.get(i));
    }
  }
  
  private IMatrix masterSlaveTransformationMatrix() {
    IMatrix t = new IMatrix(sEq.size(), mEq.size());
    for (int i = 0; i < t.getNumRow(); i++) {
      int slaveEq = this.sEq.get(i);
      int masterEq = this.slavesRelation.get(slaveEq);
      int position = this.mEq.indexOf(masterEq);
      t.setElement(i, position, 1.0);
    }
    return t;
  }
  
  public IMatrix getTransformationMatrix() {
    int lines = this.uEq.size() + this.mEq.size() + this.sEq.size();
    int columns = this.uEq.size() + this.mEq.size();
    IMatrix t = new IMatrix(lines, columns);
    
    // Setting the identity referring to unknow degrees of freedom
    IMatrix identity = IMatrix.identity(uEq.size());
    t.set(identity, 0, 0);
    
    // Setting the identity referring to master degrees of freedom
    identity = IMatrix.identity(mEq.size());
    t.set(identity, uEq.size(), uEq.size());
    
    // Setting the master slave transformation matrix
    IMatrix masterSlaveTrans = this.masterSlaveTransformationMatrix();
    t.set(masterSlaveTrans, uEq.size() + mEq.size(), uEq.size());
    return t;
  }
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    int matrixSize = this.uEq.size() + this.mEq.size();
    IMatrix kr = new IMatrix(matrixSize, matrixSize);
    
    IMatrix t = this.masterSlaveTransformationMatrix();
    
    // Seting K11
    kr.set(this.getKuu(), 0, 0);
    
    // Setting K12
    IMatrix aux = this.getKum();
    aux.add(this.getKus().mul2(t));
    kr.set(aux, 0, this.uEq.size());
    
    // Seting K21
    kr.set(aux.transpose3(), this.uEq.size(), 0);
    
    // Seting K22
    aux = this.getKmm();
    aux.add(t.transpose3().mul2(this.getKms().transpose3()));
    aux.add(this.getKms().mul2(t));
    aux.add(t.transpose3().mul2(this.getKss()).mul2(t));
    kr.set(aux, this.uEq.size(), this.uEq.size());
    
    SparseMatrix sm = new SparseMatrix(kr);
    return (sm);
  }
  
  
  private IMatrix getKuu() throws Exception {
    IMatrix kuu = new IMatrix(this.uEq.size(), this.uEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.uEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.uEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kuu.setElement(a, b, kuu.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kuu;
  }
  
  private IMatrix getKum() throws Exception {
    IMatrix kum = new IMatrix(this.uEq.size(), this.mEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.uEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.mEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kum.setElement(a, b, kum.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kum;
  }
  
  private IMatrix getKus() throws Exception {
    IMatrix kus = new IMatrix(this.uEq.size(), this.sEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.uEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.sEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kus.setElement(a, b, kus.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kus;
  }
  
  private IMatrix getKmm() throws Exception {
    IMatrix kmm = new IMatrix(this.mEq.size(), this.mEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.mEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.mEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kmm.setElement(a, b, kmm.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kmm;
  }
  
  private IMatrix getKms() throws Exception {
    IMatrix kms = new IMatrix(this.mEq.size(), this.sEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.mEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.sEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kms.setElement(a, b, kms.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kms;
  }
  
  private IMatrix getKss() throws Exception {
    IMatrix kss = new IMatrix(this.sEq.size(), this.sEq.size());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.sEq.indexOf(redEquations[i]);
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = this.sEq.indexOf(redEquations[j]);
          if (a >= 0 && b >= 0) {
            kss.setElement(a, b, kss.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    return kss;
  }
  
  public int getCompleteEquationsSize() {
    return this.uEq.size() + this.mEq.size() + this.sEq.size();
  }
  
  
  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (uEq.contains(eq)) {
            int index = uEq.indexOf(eq);
            aux.setElement(index, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
          } else if (mEq.contains(eq)) {
            int index = uEq.size() + mEq.indexOf(eq);
            aux.setElement(index, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (aux);
  }
  
  public IMatrix getPfIncrementalCuu() throws Exception {
    IMatrix m = super.getPfIncrementalCuu();
    SparseMatrix k = new SparseMatrix(m);
    return k;
  }
  
  @Override
  public void setXu(IVector xu) {
    Node node;
    IMatrix t = this.getTransformationMatrix();
    IVector x = new IVector(this.getCompleteEquationsSize());
    x.mul(t, xu);
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (assemblerEquationsOrder.contains(eq)) {
          int index = assemblerEquationsOrder.indexOf(eq);
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, x.getElement(index));
        }
      }
    }
  }
  
  private ArrayList<Integer> getEquationsOfXu() {
    ArrayList<Integer> equations = new ArrayList<>();
    for (int i = 0; i < this.uEq.size(); i++) {
      equations.add(uEq.get(i));
    }
    for (int i = 0; i < this.mEq.size(); i++) {
      equations.add(uEq.get(i));
    }
    return equations;
  }
  
  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getCompleteEquationsSize());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (assemblerEquationsOrder.contains(eq)) {
            int index = assemblerEquationsOrder.indexOf(eq);
            pr.setElement(index,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }
  
  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getCompleteEquationsSize());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = assemblerEquationsOrder.indexOf(redEquations[i]);
        if (a >= 0) {
          efv.setElement(a, efv.getElement(a) + e.getElement(i));
        }
      }
    }
    return (efv);
  }
  
  @Override
  public IVector setProportionalLoad() throws Exception {
    int vectorSize = this.getCompleteEquationsSize();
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
        //aux.sub(this.getNp(), new IVector(this. getCupXp()));//need to be fixed to perform non linear analysis with prescribed displacements
        aux.sub(this.getNp(), new IVector(vectorSize)); 
        efv.add(aux);
      }
    }
    
    IMatrix t = this.getTransformationMatrix();
    t.transpose();
    IVector resp = new IVector(this.uEq.size() + this.mEq.size());
    resp.mul(t, efv);
    
    
    return resp;
  }
  
  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getCompleteEquationsSize());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = this.assemblerEquationsOrder.indexOf(redEquations[i]);
        if (a > 0) {
          efv.setElement(a, efv.getElement(a) + efvLocal.getElement(i));
        }
      }
    }
    IMatrix t = this.getTransformationMatrix();
    t.transpose();
    IVector resp = new IVector(this.uEq.size() + this.mEq.size());
    resp.mul(t, efv);
    
    
    return resp;
  }
  
  private void setSizeOfXu() {
    super.setSizeOfXu(this.uEq.size() + this.mEq.size());
  }
  
  public int getNumberOfNonRestrictedEquations() {
    return restrictedEquations;
  }

  public int getNumberOfRestrictedEquations() {
    return nonRestrictedEquations;
  }
  
  public ArrayList<Integer> getAssemblerEquationsOrder() {
    return assemblerEquationsOrder;
  }
  
//  public IVector transposedTransformationMulVector(IVector vector) {
//    IVector uu = new IVector(this.uEq.size());
//    uu.set(vector.getVector(0, uu.getSize()));
//    
//    IVector um = new IVector(this.mEq.size());
//    um.set(vector.getVector(this.uEq.size() - 1, this.mEq.size()));
//    
//    IVector us = new IVector(this.sEq.size());
//    us.set(vector.getVector(this.uEq.size() + this.mEq.size() - 1, this.sEq.size()));
//    IMatrix t = this.masterSlaveTransformationMatrix();
//    
//    um.add(t.transpose3().mul(us));
//    uu.expands(um);
//
//    return uu;
//  }
//  
//  public IVector transformationMulVector(IVector vector) {
//    IVector uu = new IVector(this.uEq.size());
//    uu.set(vector.getVector(0, uu.getSize()));
//    
//    IVector um = new IVector(this.mEq.size());
//    um.set(vector.getVector(this.uEq.size(), this.mEq.size()));
//    
//    IVector us = new IVector(this.sEq.size());
//    IMatrix t = this.masterSlaveTransformationMatrix();
//    us.set(t.mul(um));
//    
//    uu.expands(um);
//    uu.expands(us);
//    
//    return uu;
//  }
  
  

    

}
