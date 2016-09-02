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
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SymmRCM;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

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
 * @since July 2005, last modified September 2007, Skyline storage Ramon P Silva
 *        2015
 */
public class GFemAssemblerSkyline extends GFemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * The profile of the system equation Cuu of this model.
   */
  private int[] profile;

  /**
   * Init the profile of this system of equations in order to store Cuu.
   * 
   * @param p The profile being set.
   */
  public void setProfile(int[] p) {
    this.profile = p;
  }

  /**
   * Get the profile of this system of equations in order to store Cuu.
   * 
   * @return The profile (skyline).
   */
  public int[] getProfile() {
    return this.profile;
  }

  /** {@inheritDoc} */
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new SkylineMatrix(this.getSizeOfXu(), this.getProfile());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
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
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom()
            - node.getNumberOfEnrichedDOF(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1)
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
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
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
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
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpmCauchy.getElement(i, j));
            }
          }
        }
      }
    }
    return (kr);
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new SkylineMatrix(this.getSizeOfXu(), this.getProfile());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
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
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom()
            - node.getNumberOfEnrichedDOF()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1)
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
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
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpm.getElement(i, j));
            }
          }
        }
      }
    }
    return (kr);
  }

  /** {@inheritDoc} */
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new SkylineMatrix(this.getSizeOfXu(), this.getProfile());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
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
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom()
            - node.getNumberOfEnrichedDOF()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1)
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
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
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = i; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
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
   * Returns the nodal incidence to be used by a reordering algorithm.
   * 
   * @param elementsList The list of elements.
   * @return adjacency A list containing the nodal adjacency.
   */
  private int[][] findAdjacency(ArrayList<Element> elementsList) {

    long startTime = System.currentTimeMillis();

    Iterator<Element> elements = elementsList.iterator();
    int n = this.getModel().getNumberOfNodes();

    // For each row in the array, stores the columns of the reduced stiffness
    // matrix as a TreeSet.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' incidence
    while (elements.hasNext()) {
      Element e = elements.next();
      ArrayList<ElementNode> incidence = e.getIncidence();
      for (int i = 0; i < incidence.size(); i++) {
        int a = Integer.parseInt(incidence.get(i).getLabel());
        for (int j = 0; j < incidence.size(); j++) {
          int b = Integer.parseInt(incidence.get(j).getLabel());
          if (a > 0 && b > 0) {
            if (a != b) {
              graph.get(a - 1).add(b - 1);
            } // end if
          } // end if
        } // end for j
      } // end for i
    }

    // Loop over each row to create the data structure suitable to the
    // renumbering algorithm
    int[][] adjacency = new int[n][];
    for (int i = 0; i < n; i++) {
      Object[] col = graph.get(i).toArray();
      adjacency[i] = new int[col.length];
      for (int j = 0; j < col.length; j++) {
        adjacency[i][j] = (Integer) col[j];
      } // end for j
    } // end for i

    long endTime = System.currentTimeMillis();
    System.out.println("Find adjancency list took " + (endTime - startTime) + "ms");

    return adjacency;
  }

  /** {@inheritDoc} */
  public void numberEquations() {
    initEquations();

    // Addtional steps to renumber the nodes prior to numbering the nodal
    // equations
    int[][] adjacency = findAdjacency(this.getModel().getElementsList());

    long startTime = System.currentTimeMillis();

    SymmRCM rcm = new SymmRCM();
    int[] ordering = rcm.reverseCuthillMcKee(adjacency, true);

    long endTime = System.currentTimeMillis();
    System.out.println("Reverse Cuthill-Mckee took " + (endTime - startTime) + "ms");

    // Instead of using a list, an array is implied since a sequential access is
    // the key to numbering the equations

    startTime = System.currentTimeMillis();

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(ordering[k]);
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS)
            || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
        }
        this.setSizeOfX(this.getSizeOfX() + 1);
      }
    }

    endTime = System.currentTimeMillis();
    System.out.println("Numbering equations took " + (endTime - startTime) + "ms");

  }

  /**
   * Sets the column heights of the system equation associated to the element
   * being processed.
   * 
   * @param lm The element's nodal equation numbering.
   * @param mht The updated column height.
   */
  protected void colht(int[] lm, int[] mht) {
    int ls = Integer.MAX_VALUE;
    int nd = lm.length;

    for (int i = 0; i < nd; i++) {
      if (lm[i] > 0) {
        if ((lm[i] - ls) < 0) {
          ls = lm[i];
        }
      }
    }

    int me = 0;
    for (int i = 0; i < nd; i++) {
      int ii = lm[i];
      if (ii > 0) {
        me = ii - ls;
        if (me > mht[ii - 1]) {
          mht[ii - 1] = me;
        }
      }
    }
  }

  /**
   * Init the profile of this system of equations in order to store Cuu.
   * 
   * @return The int[] vector containing the matrix profile (skyline).
   */
  public int[] initProfile() {

    long startTime = System.currentTimeMillis();

    int neq = this.getSizeOfXu();
    int[] mht = new int[neq];

    ArrayList<Element> elementsList = this.getModel().getElementsList();
    ListIterator<Element> elements = elementsList.listIterator();
    Element e;
    while (elements.hasNext()) {
      e = elements.next();
      colht(this.getElementEquations(e), mht);
    }

    int[] maxa = new int[neq + 1];
    maxa[0] = 0;
    maxa[1] = 1;
    int mk = 0;
    if (neq > 1) {
      for (int i = 2; i <= neq; i++) {
        if (mht[i - 1] > mk) {
          mk = mht[i - 1];
        }
        maxa[i] = maxa[i - 1] + mht[i - 1] + 1;
      } /* for */
    } /* if */
    mk++;

    int nwk = maxa[neq] - maxa[0];
    double ratio = 100.0 * nwk / (neq * neq);
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", neq);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (neq * neq));
    System.out.printf("     NUMBER OF MATRIX ELEMENTS . . . . . . . . . . (NWK) = ");
    System.out.printf("%6d\n\n", nwk);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);
    System.out.printf("     MAXIMUM HALF BANDWIDTH. . . . . . . . . . . . (NW ) = ");
    System.out.printf("%6d\n\n", mk);
    System.out.printf("     MEAN HALF BANDWIDTH . . . . . . . . . . . . . (MM ) = ");
    System.out.printf("%6d\n\n\n", (nwk / neq));

    long endTime = System.currentTimeMillis();
    System.out.println("Init Profile took " + (endTime - startTime) + "ms");

    return maxa;
  }

  /** {@inheritDoc} */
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

  /** {@inheritDoc} */
  public void init() {
    long startTime = System.currentTimeMillis();

    this.getModel().init();
    this.numberEquations();
    this.setProfile(this.initProfile());
    this.initLoading();

    long endTime = System.currentTimeMillis();
    System.out.println("Init FemAssembler took " + (endTime - startTime) + "ms");

  }
}
