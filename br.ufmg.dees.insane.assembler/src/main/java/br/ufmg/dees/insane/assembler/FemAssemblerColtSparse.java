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
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

import java.util.ArrayList;
import java.util.TreeSet;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F partitioned in the form. <br>
 * 
 * <p>| Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |-----|-----| |---| + |-----|-----| |---| + |-----|-----| |--| = |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * @author Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca, Jamile Fuina, Guilherme Botelho
 * @since July 2005, last modified February 2019
 */
public class FemAssemblerColtSparse extends FemAssembler {

  private static final long serialVersionUID = 1L;
  
  /**  Number of NonZeros of the sparse matrix Cuu. */
  private int nnz;

  public int getNnz() {
    return nnz;
  }

  public void setNnz(int nnz) {
    this.nnz = nnz;
  }
  
  @Override
  public IMatrix getCuu() throws Exception {  
    IMatrix kr = new SparseColtMatrix(this.getSizeOfXu(), this.getSizeOfXu(), this.nnz);
    for (Element element : this.getModel().getElementsList()) {
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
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
    for (Node node : this.getModel().getNodesList()) {
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }  

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new SparseColtMatrix(this.getSizeOfXu(), this.getSizeOfXu(), this.nnz);
    ((SparseColtMatrix)kr).setNnz(this.nnz);
    for (Element element : this.getModel().getElementsList()) {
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
    for (Node node : this.getModel().getNodesList()) {
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new SparseColtMatrix(this.getSizeOfXu(), this.getSizeOfXu(), this.nnz);
    ((SparseColtMatrix)kr).setNnz(this.nnz);
    for (Element element : this.getModel().getElementsList()) {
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
    for (Node node : this.getModel().getNodesList()) {
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public void init() {
    this.getModel().init();
    this.numberEquations();
    this.calculateNnz();
    this.initLoading();
  }
  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  private void calculateNnz() {
    // Auxiliary variables
    int n = this.getSizeOfXu(); // number of equations
    int[] elmEqs; // Element's equation numbers
    this.setNnz(0); // Number of non zeros

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    for (Element e : this.getModel().getElementsList()) {
      elmEqs = this.getElementEquations(e);
      // Loop over element's equations
      for (int a : elmEqs) {
        for (int b : elmEqs) {
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              this.setNnz(this.getNnz() + 1); // counts only if it's a new coupling
            }
          }
        }
      }
    }
  }

}
