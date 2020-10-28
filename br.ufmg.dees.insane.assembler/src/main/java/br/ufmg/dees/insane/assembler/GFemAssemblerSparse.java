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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F
 * partitioned in the form. <br>
 * <p>
 * | Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |-----|-----| |---| + |-----|-----| |---| + |-----|-----| |--| = |--| - |--|
 * <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * 
 * @author Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca,
 *         Jamile Fuina
 * @since July 2005, last modified September 2007, Sparse storage Ramon P Silva
 *        2015
 */
public class GFemAssemblerSparse extends GFemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * Row pointers of the sparse data structure.
   */
  private int[] ai;

  /**
   * Columns pointers of the sparse data structure.
   */
  private int[] ap;

  /**
   * Row pointers of the sparse data structure for error calculation /GMF.
   */
  private int[] aiError;

  /**
   * Columns pointers of the sparse data structure for error calculation /GMF.
   */
  private int[] apError;

  /**
   * The size of the vector X for error estimation. //GMF
   */
  private int sizeOfXerror;

  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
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
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking
                                                                                // penalty
                                                                                // factor
                                                                                // from
                                                                                // model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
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
    double kappa = ((GFemModel) this.getModel()).getKappaParameter(); // taking
                                                                      // kappa -
                                                                      // cauchy
                                                                      // boundary
                                                                      // condition
    if (kappa != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpmCauchy = ((GFemElement) element).getCpmCauchy();
        cpmCauchy.scale(kappa);
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpmCauchy.getElement(i, j));
            }
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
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
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking
                                                                                // penalty
                                                                                // factor
                                                                                // from
                                                                                // model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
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
    return (kr);
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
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
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking
                                                                                // penalty
                                                                                // factor
                                                                                // from
                                                                                // model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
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
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown
                                               // b (or vice-versa)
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
    // System.out.printf("\n\n T O T A L S Y S T E M D A T A\n\n");
    // System.out.printf(" NUMBER OF NODES . . . . . . . . . . . . . . . . (N) =
    // ");
    // System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    // System.out.printf(" NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) =
    // ");
    // System.out.printf("%6d\n\n", n);
    // System.out.printf(" FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) =
    // ");
    // System.out.printf("%6d\n\n", (n * n));
    // System.out.printf(" NUMBER OF NON ZERO MATRIX ELEMENTS . . . . . (NNZ) =
    // ");
    // System.out.printf("%6d\n\n", nnz);
    // System.out.printf(" STORAGE RATIO . . . . . . . . . . . . . . . . . (%%)
    // = ");
    // System.out.printf("%6.1f\n\n", ratio);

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

  /**
   * Initializes the error calculation by the ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void initError() {
    ((GFemModel) this.getModel()).initErrorZZBD();
    this.numberEquationsErrorZZBD();
    this.setSparseDsError();
  }

  /**
   * Returns the global Ad matrices of the ZZ-BD error estimator. The .See
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method", by
   * Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   * 
   * @return ArrayList<IMatrix> that contains the Ad matrices for d=1, d=2 and
   *         d=3, respectively.
   */
  public ArrayList<IMatrix> getAd() throws Exception {
    
    // An ArrayList of 3 matrices:
    ArrayList<IMatrix> aDList = new ArrayList<IMatrix>(3);

    // One Ad matrix for each stress component:
    IMatrix aD_xx = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_yy = new SparseMatrix(this.getApError(), this.getAiError());
    IMatrix aD_xy = new SparseMatrix(this.getApError(), this.getAiError());

    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();

    while (nodes.hasNext()) { // Loop over the nodes

      Node node = nodes.next();

      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      // The blocks of Ad, computed for the current node, for the 3 stress components:
      ArrayList<IMatrix> nodeAdList = node.getAd(this.getModel());

      // Getting Ad for each stress component:
      IMatrix nodeAd_xx = nodeAdList.get(0);
      IMatrix nodeAd_yy = nodeAdList.get(1);
      IMatrix nodeAd_xy = nodeAdList.get(2);

      PointValues equations = node.getNodeValues(Node.EQUATIONS_ERROR);

      // Adding node's Ad matrix to model's Ad matrix
      for (int i = 0; i < dofsError; i++) {
        for (int j = 0; j < dofsError; j++) {

          int a = equations.getIntPointValue(i);
          int b = equations.getIntPointValue(j);

          aD_xx.setElement(a - 1, b - 1, aD_xx.getElement(a - 1, b - 1) + nodeAd_xx.getElement(i, j));
          aD_yy.setElement(a - 1, b - 1, aD_yy.getElement(a - 1, b - 1) + nodeAd_yy.getElement(i, j));
          aD_xy.setElement(a - 1, b - 1, aD_xy.getElement(a - 1, b - 1) + nodeAd_xy.getElement(i, j));

        }
      }
    }
    aDList.add(aD_xx);
    aDList.add(aD_yy);
    aDList.add(aD_xy);

    return (aDList);
  }

  /**
   * Numbers the nodes's equations of the model, considering only one degree of
   * freedom for 2D models (no separation in x and y directions). Used in the
   * ZZ-BD error estimator.
   * 
   * @author Gabriela Fonseca
   */
  public void numberEquationsErrorZZBD() {

    ListIterator<Node> nodesModel = this.getModel().getNodesList().listIterator();
    this.setSizeOfXerror(0);
    while (nodesModel.hasNext()) {
      Node node = nodesModel.next();
      int dofsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

      if (node.getNodeValues(Node.EQUATIONS_ERROR).getIntPointValue(0) == 0) {

        for (int i = 0; i < dofsError; i++) {

          this.setSizeOfXerror(1 + this.getSizeOfXerror());

          node.getNodeValues(Node.EQUATIONS_ERROR).setPointValueAsInt(i, this.getSizeOfXerror());

        }
      }
    }
  }

  /**
   * Sets the Sparse Data Structure (SDS) for eror calculation.
   * 
   * @author Gabriela Fonseca
   */
  public void setSparseDsError() {

    // Auxiliary variables
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    int n = this.getSizeOfXerror(); // number of equations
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
      elmEqs = this.getElementEquationsError(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0) { // Acho que não precisa desse if /GMF
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown
                                               // b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    aiError = new int[nnz]; // Row pointers of the sparse data structure
    apError = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        aiError[count] = graph.get(i).pollFirst();
        count++;
      }
      apError[i + 1] = count;
    }

    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;

  }

  /**
   * Numbers the equations of an element, without the separation in x and y
   * directions (only one degree of freedom per node). Used in the ZZ-BD error
   * estimator. Method numberEquationsError() must have been previously called.
   * 
   * @author Gabriela Fonseca
   */
  protected int[] getElementEquationsError(Element e) {

    int elementDofs = ((GFemElement) e).getNumberOfDegreesOfFreedomError();
    int[] equations = new int[elementDofs];

    ElementNode node;

    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();

    int i = 0;

    while (nodes.hasNext()) {

      node = nodes.next();

      int nDof = node.getNodeValues(Node.DOF_LABELS_ERROR).getSize();

      for (int j = 0; j < nDof; j++) {

        equations[j + i] = node.getNodeValues(Node.EQUATIONS_ERROR).getIntPointValue(j);

      }
      i += nDof;
    }
    return equations;
  }

  // BEGIN GETTERS AND SETTERS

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

  public int getSizeOfXerror() {
    return sizeOfXerror;
  }

  public void setSizeOfXerror(int sizeOfXerror) {
    this.sizeOfXerror = sizeOfXerror;
  }

  public int[] getAiError() {
    return aiError;
  }

  public void setAiError(int[] aiError) {
    this.aiError = aiError;
  }

  public int[] getApError() {
    return apError;
  }

  public void setApError(int[] apError) {
    this.apError = apError;
  }

} // end class