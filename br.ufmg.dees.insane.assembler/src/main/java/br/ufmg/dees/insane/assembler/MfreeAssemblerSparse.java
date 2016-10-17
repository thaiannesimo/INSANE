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

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F
 * partitioned in the form. <br>
 * 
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
public class MfreeAssemblerSparse extends MfreeAssembler {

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

  /** {@inheritDoc} */
  public IMatrix getCuu() throws Exception {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      System.out
          .println("*** Error in getCuu() at MfreeAssemblerSparse. Operation not supported with Lagrange Multipliers.");
    }

    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      // TODO Later, change the create a list of "boundary conditions element"
      // if (element instanceof QuadrilateralCell) {
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding cells' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    while (elements.hasNext()) {
      Element element = elements.next();
      // TODO Later, change the create a list of "boundary conditions element"
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Sets row and column of C to zero for non active nodes
      IVector zero = new IVector(c.getNumCol());
      for (int i = 0; i < element.getIncidence().size(); i++) {
        ElementNode node = element.getIncidence().get(i);
        if (!node.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
          int nDof = node.getNumberOfDegreesOfFreedom();
          for (int j = 0; j < nDof; j++) {
            c.setColumn(i * nDof + j, zero);
            c.setRow(i * nDof + j, zero);
          }
        }
      }
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    // Adding nodal stiffness to model's stiffness matrix
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1,
                kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
      IMatrix glm = this.getGlm();
      kr.add(glm, 0, kSize);
      kr.add(glm.transpose3(), kSize, 0);
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    }

    return (kr);
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalCuu() throws Exception {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      System.out.println(
          "*** Error in getIncrementalCuu() at MfreeAssembler. Operation not supported with Lagrange Multipliers.");
    }

    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1,
                kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
      IMatrix glm = this.getGlm();
      kr.add(glm, 0, kSize);
      kr.add(glm.transpose3(), kSize, 0);
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    }

    return (kr);
  }

  /** {@inheritDoc} */
  public IMatrix getTotalCuu() throws Exception {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      System.out.println(
          "*** Error in getIncrementalCuu() at MfreeAssembler. Operation not supported with Lagrange Multipliers.");
    }

    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());
    ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }

    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1,
                kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      int kSize = this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
      IMatrix glm = this.getGlm();
      kr.add(glm, 0, kSize);
      kr.add(glm.transpose3(), kSize, 0);
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    }

    return (kr);
  }

  /**
   * Sets the Sparse Data Structure (SDS).
   */
  private void setSparseDS() {

    long startTime = System.currentTimeMillis();

    // Auxiliary variables
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    int n = this.getSizeOfXu(); // number of equations
    Element e; // auxiliary
    int[] elmEqs; // Element's equation numbers
    int nd, // Number of equations
        a, b; // auxiliary variables holding equations numbers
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

    long endTime = System.currentTimeMillis();
    System.out.println("Set sparse data structure took " + (endTime - startTime) + "ms");
  }

  /** {@inheritDoc} */
  public void init() {
    long startTime = System.currentTimeMillis();

    this.getModel().init();
    this.numberEquations();
    this.setSparseDS();
    this.initLoading();

    long endTime = System.currentTimeMillis();
    System.out.println("Init MfreeAssemblerSparse took " + (endTime - startTime) + "ms");

  }
}
