package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

public class XigaAssemblerSparse extends XigaAssembler {

  /*
   * Row pointers of the sparse data structure.
   */
  private int[] ai;

  /**
   * Columns pointers of the sparse data structure.
   */
  private int[] ap;

  /**
   * The row pointers of the sparse data structure.
   * 
   * @return ai An int[nnz] vector.
   */
  public int[] getAi() {
    return ai;
  }

  /**
   * The row pointers of the sparse data structure.
   * 
   * @param ai An int[nnz] vector to set.
   */
  public void setAi(int[] ai) {
    this.ai = ai;
  }

  /**
   * The column pointers of the sparse data structure.
   * 
   * @return ap An int[n+1] vector.
   */
  public int[] getAp() {
    return ap;
  }

  /**
   * Sets the column pointers of the sparse data structure.
   * 
   * @param ap An int[n+1] vector to set.
   */
  public void setAp(int[] ap) {
    this.ap = ap;
  }
  
  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      
      if(element.getLabel().equals("E10949")){
          System.out.println("Elemento: " + element.getLabel());
          System.out.println("C: " + c);
      }
      
      for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
        int b = redEquations[j];
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    /*
     * // Adding nodal stiffness to model's stiffness matrix ListIterator<Node>
     * nodes = this.getModel().getNodesList().listIterator(); while
     * (nodes.hasNext()) { Node node = nodes.next(); if
     * (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) { for (int i = 0; i <
     * node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof(); i++)
     * { int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i); if
     * (pos > 0) { kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos -
     * 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)); } }
     * } }
     */
    // Adding stiffness related with penalty method
    double penaltyFactor = ((IgaModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((XigaElement) element).getCpm();
        cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpm.getElement(i, j));
            }
          }
        }
      }
    }
    /*
     * double kappa = ((GFemModel) this.getModel()).getKappaParameter(); //
     * taking kappa - cauchy boundary condition if (kappa != 0) { elements =
     * this.getModel().getElementsList().listIterator(); while
     * (elements.hasNext()) { Element element = elements.next(); int[]
     * redEquations = this.getElementEquations(element); IMatrix cpmCauchy =
     * ((GFemElement) element).getCpmCauchy(); cpmCauchy.scale(kappa); // Adding
     * elements' stiffness matrix to model's stiffness matrix for (int j = 0; j
     * < element.getNumberOfDegreesOfFreedom(); j++) { int b = redEquations[j];
     * for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) { int a =
     * redEquations[i]; if (a > 0 && b > 0) { kr.setElement(a - 1, b - 1,
     * kr.getElement(a - 1, b - 1) + cpmCauchy.getElement(i, j)); } } } } }
     */
    
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {

      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpn = element.getCpn();
        IMatrix cnm = element.getCnm();
        // cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) - cpn.getElement(i, j) - cnm.getElement(i, j));
            }
          }
        }
      }

      // System.out.println("kr (Nitsche) condition number = " +
      // kr.cond2norm());
    }
    return (kr);
  }

  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  public void setSparseDs() {

    // Auxiliary variables
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    int n = this.getSizeOfXu(); // number of equations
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
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    ai = new int[nnz]; // Row pointers of the sparse data structure
    ap = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        ai[count] = graph.get(i).pollFirst();
        count++;
      }
      ap[i + 1] = count;
    }

    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (n * n));
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);

  }
  
  @Override
  public void initEquations() {
    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      IntPointValues ipv = new IntPointValues();
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        ipv.addPointValue(0);
      }
      node.setNodeValues(Node.EQUATIONS, ipv);
    }
  }
  
  @Override
  public void init() {
    this.getModel().init();
    this.numberEquations();
    this.setSparseDs();
    this.initLoading();
  }
  
  /*
   * (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.FemAssembler#update()
   */
  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }
}
