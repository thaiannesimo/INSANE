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
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class XFemAssembler extends FemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * The constructor of this class..
   */
  public XFemAssembler() {
  }

  /** {@inheritDoc} */
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }

  /** {@inheritDoc} */
  public void numberEquations() {
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    int nbOfStandardDOFs = 0;
    int nbOfEnrichedDOFs = 0;
    int beginningOfIncrement = 0;
    int endOfIncrement = 0;
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (Node) nodes.next();

      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        nbOfStandardDOFs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        endOfIncrement = nbOfStandardDOFs;
      } else {
        endOfIncrement = node.getNumberOfDegreesOfFreedom();
      }
      for (int i = 0; i < endOfIncrement; i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS)
            || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
        }
      }
    }

    nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (Node) nodes.next();

      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        nbOfStandardDOFs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        nbOfEnrichedDOFs = node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
        beginningOfIncrement = nbOfStandardDOFs;
        endOfIncrement = nbOfStandardDOFs + nbOfEnrichedDOFs;

        for (int i = beginningOfIncrement; i < endOfIncrement; i++) {
          if (!node.nodeValuesContainsKey(Node.RESTRAINTS)
              || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
            this.setSizeOfXu(this.getSizeOfXu() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
          } else {
            this.setSizeOfXp(this.getSizeOfXp() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          }
        }
      }
    }
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      XFEMElement element = (XFEMElement) elements.next();
      int[] redStdEquations = this.getStandardElementEquations(element);
      int[] redEnrEquations = this.getEnrichedElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfStandardDOFs(); j++) {
          int a = redStdEquations[i];
          int b = redStdEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }

      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfEnrichedDOFs(); j++) {
          int a = redStdEquations[i];
          int b = redEnrEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1,
                kr.getElement(a - 1, b - 1) + c.getElement(i, j + element.getNumberOfStandardDOFs()));
          }
        }
      }

      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfStandardDOFs(); j++) {
          int a = redEnrEquations[i];
          int b = redStdEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1,
                kr.getElement(a - 1, b - 1) + c.getElement(i + element.getNumberOfStandardDOFs(), j));
          }
        }
      }

      // Adding element's stiffness matrix relative to enriched nodes to model's
      // stiffness
      // matrix
      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfEnrichedDOFs(); j++) {
          int a = redEnrEquations[i];
          int b = redEnrEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1)
                + c.getElement(i + element.getNumberOfStandardDOFs(), j + element.getNumberOfStandardDOFs()));
          }
        }
      }
    }

    return (kr);
  };

  /**
   * Numbers the equations of an Element.
   * <p>
   * <b><i>Method numberNodeEquations() must have been previously
   * called.</i></b>
   * <p>
   * Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @see #numberNodeEquations
   * @param e xfemelement
   * @return int[]
   */
  private int[] getStandardElementEquations(XFEMElement e) {
    int[] equations = new int[e.getNumberOfStandardDOFs()];
    XFEMElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = (XFEMElementNode) nodes.next();
      for (int j = 0; j < node.getNumberOfStandardDOFs(); j++) {
        equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
      }
      i += node.getNumberOfStandardDOFs();
    }
    return equations;
  };

  /**
   * Numbers the equations of an Element.
   * <p>
   * <b><i>Method numberNodeEquations() must have been previously
   * called.</i></b>
   * <p>
   * Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @see #numberNod eEquations
   * @param e xfemelement
   * @return int[]
   */
  private int[] getEnrichedElementEquations(XFEMElement e) {
    int[] equations = new int[e.getNumberOfEnrichedDOFs()];
    XFEMElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = (XFEMElementNode) nodes.next();
      for (int j = 0; j < node.getNumberOfEnrichedDOFs(); j++) {
        equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j + node.getNumberOfStandardDOFs());
      }
      i += node.getNumberOfEnrichedDOFs();
    }
    return equations;
  };

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.assembler.FemAssembler#getFp()
   * @return vector
   * @throws Exception exception
   */
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      XFEMElement element = (XFEMElement) elements.next();
      int[] redStdEquations = this.getStandardElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable
      // vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        int a = redStdEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
      int[] redEnrEquations = this.getEnrichedElementEquations(element);
      // Adding elements' equivalent DualVariable vector relative to enriched
      // nodes to model's
      // equivalent DualVariable vector
      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        int a = redEnrEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i + element.getNumberOfStandardDOFs()));
        }
      }
    }
    return (efv);
  };

  /** {@inheritDoc} */
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        if (!node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && !node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
              j++;
            }
          }
        } else {
          int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
          for (int i = 0; i < nbOfStdDofs; i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
              j++;
            }
          }
        }
      }
    }

    nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
          int nbOfEnrDofs = node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
          for (int i = nbOfStdDofs; i < (nbOfStdDofs + nbOfEnrDofs); i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
              j++;
            }
          }
        }
      }
    }

    return (aux);
  }

  /** {@inheritDoc} */
  public IVector getXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      if (!node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && !node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (a < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
            } else {
              pdv.setElement(-a - 1, 0.0);
            }
          }

        }
      } else {
        int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        for (int i = 0; i < nbOfStdDofs; i++) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (a < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
            } else {
              pdv.setElement(-a - 1, 0.0);
            }
          }
        }
      }
    }
    nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        int nbOfEnrDofs = node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
        for (int i = nbOfStdDofs; i < (nbOfStdDofs + nbOfEnrDofs); i++) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (a < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
            } else {
              pdv.setElement(-a - 1, 0.0);
            }
          }
        }
      }
    }
    return (pdv);
  }

  /** {@inheritDoc} */
  public IMatrix getCup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      XFEMElement element = (XFEMElement) elements.next();
      int[] redStdEquations = this.getStandardElementEquations(element);
      int[] redEnrEquations = this.getEnrichedElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfStandardDOFs(); j++) {
          int a = redStdEquations[i];
          int b = redStdEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }

      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfEnrichedDOFs(); j++) {
          int a = redStdEquations[i];
          int b = redEnrEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1,
                k.getElement(a - 1, (-b) - 1) + c.getElement(i, j + element.getNumberOfStandardDOFs()));
          }
        }
      }

      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfStandardDOFs(); j++) {
          int a = redEnrEquations[i];
          int b = redStdEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1,
                k.getElement(a - 1, (-b) - 1) + c.getElement(i + element.getNumberOfStandardDOFs(), j));
          }
        }
      }

      // Adding element's stiffness matrix relative to enriched nodes to model's
      // stiffness
      // matrix
      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        for (int j = 0; j < element.getNumberOfEnrichedDOFs(); j++) {
          int a = redEnrEquations[i];
          int b = redEnrEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1)
                + c.getElement(i + element.getNumberOfStandardDOFs(), j + element.getNumberOfStandardDOFs()));
          }
        }
      }
    }

    return (k);
  };

  /** {@inheritDoc} */
  public IVector getNp() {
    IVector pr = new IVector(this.getSizeOfXu());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        if (!node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && !node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                  pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1)
                      + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
            }
          }
        } else {
          int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
          for (int i = 0; i < nbOfStdDofs; i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                  pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1)
                      + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
            }
          }
        }
      }
    }
    nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = (Node) nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          int nbOfStdDofs = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
          int nbOfEnrDofs = node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
          for (int i = nbOfStdDofs; i < (nbOfStdDofs + nbOfEnrDofs); i++) {
            if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
              pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                  pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1)
                      + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
            }
          }
        }
      }
    }
    return (pr);
  }

  /** {@inheritDoc} */
  public IVector getEp() {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      XFEMElement element = (XFEMElement) elements.next();
      int[] redStdEquations = this.getStandardElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable
      // vector
      for (int i = 0; i < element.getNumberOfStandardDOFs(); i++) {
        int a = redStdEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
      int[] redEnrEquations = this.getEnrichedElementEquations(element);
      for (int i = 0; i < element.getNumberOfEnrichedDOFs(); i++) {
        int a = redEnrEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i + element.getNumberOfStandardDOFs()));
        }
      }
    }
    return (efv);
  }

  /** {@inheritDoc} */
  public void setXu(IVector xu) {
    super.setXu(xu);
  }

  /** {@inheritDoc} */
  public IVector reduceVector(IVector v) {
    int nbOfStdDofs = 0;
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (Node) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        for (int i = 0; i < node.getNodeValues("STANDARD_DOF_LABELS").getSize(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            nbOfStdDofs = nbOfStdDofs + 1;
          }
        }
      } else {
        for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            nbOfStdDofs = nbOfStdDofs + 1;
          }
        }
      }
    }
    IVector vector = new IVector(nbOfStdDofs);
    for (int i = 0; i < nbOfStdDofs; i++) {
      vector.setElement(i, v.getElement(i));
    }
    return vector;
  }

  /** {@inheritDoc} */
  public IVector setProportionalLoad(double time) throws Exception {
    this.numberEquations();
    return super.setProportionalLoad(time);
  }

}
