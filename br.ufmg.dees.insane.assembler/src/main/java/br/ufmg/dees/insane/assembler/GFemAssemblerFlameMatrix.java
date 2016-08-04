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
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ListIterator;

/**
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Yuri Oselieri
 * @since May 2005, last modified 05 May 2014. Ramon P Silva, July 2015,
 *        libFlame
 */

public class GFemAssemblerFlameMatrix extends GFemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFemAssembler.
   */
  public GFemAssemblerFlameMatrix() {
  }

  /** {@inheritDoc} */
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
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
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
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
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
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
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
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
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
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
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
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
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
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
}
