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
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class representing an assembler FemModel equation Ax" + Bx' + Cx = R - F partitioned in the form. <br>
 * 
 * <p>| Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |-----|-----| |---| + |-----|-----| |---| + |-----|-----| |--| = |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * @author Roque Pitangueira, Marcos Fonseca, Samir Silva, Flavio Fonseca, Jamile Fuina
 * @since July 2005, last modified September 2007, Sparse storage Ramon P Silva 2015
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
   * The row pointers of the sparse data structure.
   * @return ai An int[nnz] vector.
   */
  public int[] getAi() {
    return ai;
  }

  /**
   * The row pointers of the sparse data structure.
   * @param ai An int[nnz] vector to set.
   */
  public void setAi(int[] ai) {
    this.ai = ai;
  }

  /**
   * The column pointers of the sparse data structure.
   * @return ap An int[n+1] vector.
   */
  public int[] getAp() {
    return ap;
  }

  /**
   * Sets the column pointers of the sparse data structure.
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
      
      if(element.getLabel().equals("12758")){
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
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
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
    double kappa = ((GFemModel) this.getModel()).getKappaParameter(); // taking kappa - cauchy boundary condition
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
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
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
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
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
    int ns = (int) Math.sqrt(Math.log10(ratio));
    double rs = Math.pow(1024, ns);
    String fs="";
    switch (ns) {
    	case 0: fs = "B"; break;
    	case 1: fs = "kB"; break;
    	case 2: fs = "MB"; break;
    	case 3: fs = "GB"; break;
    }
    
    double N = (double) n * (double) n;
    int nn = (int) Math.sqrt(Math.log10(N));
    double rn = Math.pow(1024, nn);
    String fn="";
    switch (nn) {
    	case 0: fn = "B"; break;
    	case 1: fn = "kB"; break;
    	case 2: fn = "MB"; break;
    	case 3: fn = "GB"; break;
    }
    double sr = ratio / N * 12.5;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ*NEQ*8) = "); 
    System.out.printf("%6.3f %s\n\n", N/rn, fn);
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     SPARSE STORAGE . . . . . . . . . ((NEQ+1)*4+NNZ*12) = "); 
    System.out.printf("%6.3f %s\n\n", ratio/rs, fs);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.3f\n\n", sr);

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
  
}