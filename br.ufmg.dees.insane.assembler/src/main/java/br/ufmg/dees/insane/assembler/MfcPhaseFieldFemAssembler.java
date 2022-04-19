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
import java.util.TreeSet;

public class MfcPhaseFieldFemAssembler extends PhaseFieldFemAssemblerSparse {
  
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
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    SparseMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
        int b = this.getAssemblerEquationsOrder().indexOf(redEquations[j]);
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = this.getAssemblerEquationsOrder().indexOf(redEquations[i]);
          if (a >= 0 && b >= 0) {
            kr.setElement(a, b, kr.getElement(a, b) + c.getElement(i, j));
          }
        }
      }
    }
    SparseMatrix aux = this.getTransposedTransformationMatrix();
    aux.mul(kr);
    aux.mul(this.getTransposedTransformationMatrix().transposeSM());
    
    return aux;
  }
  
//  @Override
//  public IMatrix getIncrementalCuu() throws Exception {
//    int matrixSize = this.uEq.size() + this.mEq.size();
//    IMatrix kr = new IMatrix(matrixSize, matrixSize);
//    
//    IMatrix t = this.masterSlaveTransformationMatrix();
//    
//    // Seting K11
//    kr.set(this.getKuu(), 0, 0);
//    
//    // Setting K12
//    IMatrix aux = this.getKum();
//    aux.add(this.getKus().mul2(t));
//    kr.set(aux, 0, this.uEq.size());
//    
//    // Seting K21
//    kr.set(aux.transpose3(), this.uEq.size(), 0);
//    
//    // Seting K22
//    aux = this.getKmm();
//    aux.add(t.transpose3().mul2(this.getKms().transpose3()));
//    aux.add(this.getKms().mul2(t));
//    aux.add(t.transpose3().mul2(this.getKss()).mul2(t));
//    kr.set(aux, this.uEq.size(), this.uEq.size());
//    
//    SparseMatrix sm = new SparseMatrix(kr);
//    return (sm);
//  }
  
  private SparseMatrix getTransposedTransformationMatrix() {
    IMatrix t = this.masterSlaveTransformationMatrix();
    SparseMatrix aux = new SparseMatrix();
    int auxInteger = this.uEq.size() + this.mEq.size();
    aux.setNumCol(this.getCompleteEquationsSize());
    aux.setNumRow(auxInteger);
    aux.setNumOfNonZeros(this.getCompleteEquationsSize());
    
    int [] ap = new int[this.getCompleteEquationsSize() + 1];
    double [] ax = new double[this.getCompleteEquationsSize()];
    int [] ai = new int[this.getCompleteEquationsSize()];
    aux.setAp(ap);
    aux.setAx(ax);
    aux.setAi(ai);
    
    int count = 0;
    for (int i = 0; i < auxInteger; i++) {
      aux.setAx(count, 1.0);
      aux.setAp(count, i);
      aux.setAi(count, i);
      count++;
    }
    
    int rowCounter = count;
    for (int i = 0; i < t.getNumRow(); i++) {
      for (int j = 0; j < t.getNumCol(); j++) {
        double value = t.getElement(i, j);
        if (value != 0) {
          aux.setAx(count, value);
          aux.setAi(count, uEq.size() + j);
          count++;
        }
      }
      aux.setAp(rowCounter, rowCounter);
      rowCounter++;
    }
    aux.setAp(rowCounter, rowCounter);
    
    
//    for (int i = 0; i < auxInteger; i++) {
//      aux.setElement(i, i, 1.0);
//    }
//    for (int i=0; i < t.getNumRow(); i++) {
//      for (int j=0; j< t.getNumCol(); j++) {
//        aux.setElement(auxInteger + i, this.uEq.size() + j, t.getElement(i, j));
//      }
//    }
    
//    for (int i = 0; i < aux.getNumRow(); i++) {
//      for (int j = 0; j < aux.getNumCol(); j++) {
//        String str = "Element(" + i + ", " + j + ") = " + aux.getElement(i, j) + "\n";
//        System.out.println(str);
//      }
//    }
    return aux;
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
    IVector x = this.getCompleteDisplacementVector(xu);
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
    
    IVector resp = this.getReducedForcesVector(efv);
    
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
    IVector resp = this.getReducedForcesVector(efv);
    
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
  
  public IVector getCompleteDisplacementVector(IVector uuum) {
    // Getting the vetor uu
    IVector uu = new IVector(this.uEq.size());
    uu.set(uuum.getVector(0, this.uEq.size()));
    
    // Getting the vector um
    IVector um = new IVector(this.mEq.size());
    um.set(uuum.getVector(this.uEq.size(), this.mEq.size()));
    
    // Calculating the vector us
    IVector us = new IVector(this.sEq.size());
    IMatrix t = this.masterSlaveTransformationMatrix();
    us.mul(t, um);
    
    // Mounting the complete displacement vector
    uu.expands(um);
    uu.expands(us);
    
    return uu;
  }
  
  public IVector getReducedForcesVector(IVector f) {
    // Getting the vector fu
    IVector fu = new IVector(this.uEq.size());
    fu.set(f.getVector(0, this.uEq.size()));
    
    // Getting the vector fm
    IVector fm = new IVector(this.mEq.size());
    fm.set(f.getVector(this.uEq.size(), this.mEq.size()));
    
    // Transformation matrix
    IMatrix t = this.masterSlaveTransformationMatrix();
    t.transpose();
    
    // Getting the vector fs
    IVector fs = new IVector(this.sEq.size());
    fs.set(f.getVector(this.uEq.size() + this.mEq.size(), this.sEq.size()));
    
    // Mounting the final vector
    IVector aux = new IVector(t.getNumRow());
    aux.mul(t, fs);
    aux.add(fm);
    
    fu.expands(aux);
    
    return fu;
  }
  
  private void setSparseDs() {

    // Auxiliary variables
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    int n = this.getCompleteEquationsSize(); // number of equations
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
        a = this.getAssemblerEquationsOrder().indexOf(elmEqs[i]);
        for (int j = 0; j < nd; j++) {
          b = this.getAssemblerEquationsOrder().indexOf(elmEqs[j]);
          if (a >= 0 && b >= 0) {
            if (graph.get(a).add(b)) { // equation a couples to unknown b (or vice-versa)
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
