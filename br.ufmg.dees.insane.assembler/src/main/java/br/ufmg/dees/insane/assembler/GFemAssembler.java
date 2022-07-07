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
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.InitialEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemParametric;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCase;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

/**
 * Assembler for Generalizes Finite Element Method.
 * 
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Yuri Oselieri
 * @since May 2005, last modified 05 May 2014
 */

public class GFemAssembler extends FemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFemAssembler.
   */
  public GFemAssembler() {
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

  @Override
  public IVector getXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's
      // prescribed X vector
      for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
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
    return (pdv);
  }

  /**
   * Numbers the equations of an Element. Method numberNodeEquations() must have
   * been previously called. Positive numbers are related to possible
   * displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @see #numberNodeEquations
   * @param e The element
   * @return The element's equations
   */
  protected int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getNodeValues(Node.DOF_LABELS).getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }

  /**
   * Used in the dual problem - error estimation.
   * 
   * @author Gabriela Fonseca
   */
  public int[] getElementEquations2(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getNodeValues(Node.DOF_LABELS).getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }

  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();

      IMatrix cpmCauchy = new IMatrix();

      // Global-local analysis
      if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemElement) element).isTransferExactStresses()) {
        // if (((GFemElement)
        // element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) ) {

        cpmCauchy = ((GFemElement) element).getCpmCauchy();

      }

      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {

            // Global-local analysis
            if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemElement) element).isTransferExactStresses()) {
              // if (((GFemElement)
              // element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)
              // ) {

              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j) + cpmCauchy.getElement(i, j));
            } else {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
            }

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
    return (kr);
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();

      IMatrix cpmCauchy = new IMatrix();

      // Global-local analysis
      if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)) {
        cpmCauchy = ((GFemElement) element).getCpmCauchy();
      }
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {

            // Global-local analysis
            if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j) + cpmCauchy.getElement(i, j));
            }

            else {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
            }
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
    return (kr);
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();

      IMatrix cpmCauchy = new IMatrix();

      // Global-local analysis
      if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)) {
        cpmCauchy = ((GFemElement) element).getCpmCauchy();
      }

      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {

            // Global-local analysis
            if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j) + cpmCauchy.getElement(i, j));
            } else {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
            }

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
    return (kr);
  }

  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
    }
    return (efv);
  }

  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getSizeOfXu());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
      // Adding concentrated "restraints" related with penalty method
      double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking
                                                                                  // penalty
                                                                                  // factor
                                                                                  // from
                                                                                  // model
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE_RESTRAINT)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE_RESTRAINT).getDoublePointValue(i));
          }
        }
        pr.scale(penaltyFactor);
      }
    }
    return (pr);
  }

  @Override
  public IVector getNu() {
    if (this.getSizeOfXp() == 0) {
      IVector pr0 = new IVector(0);
      pr0.zero();
      return pr0;
    }
    IVector pr = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1,
                pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }

  @Override
  public IVector getEp() {

    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();

    if (((GFemModel) this.getModel()).isDualProblem()) {

      System.out.println("\nAssembling Ep - Dual problem:");
      efv = this.getEpDualProblem();
    }

    else {

      ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);

        IVector e = element.getE();

        IVector rpmCauchy = new IVector(element.getNumberOfDegreesOfFreedom());

        // Global-local analysis with pre-defined kappa parameter:
        if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemModel) this.getModel()).isKappaCalculation()) {
          rpmCauchy = ((GFemElement) element).getRpmCauchy();
        }

        // Adding elements' equivalent DualVariable vector to model's
        // equivalent DualVariable vector
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {

            if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) && !((GFemModel) this.getModel()).isKappaCalculation()) {
              efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i) + rpmCauchy.getElement(i));
            } else {
              efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
            }

          }
        }
      }

      // KAPPA CALCULATION IN GLOBAL-LOCAL ANALYSIS:

      if (((GFemModel) this.getModel()).isKappaCalculation()) {

        IVector efv_aux = new IVector(this.getSizeOfXu());
        efv_aux.zero();

        int sizevector = 0;

        int sizelocal = this.getSizeOfXu();
        int sizeglobal = ((GFemModel) this.getModel()).getSizeOFGlobalXu();

        if (sizeglobal > sizelocal) {
          sizevector = sizeglobal;
        } else {
          sizevector = sizelocal;
        }

        // The vectors to be assembled (see Eq. (13) from "Global-local
        // enrichments in
        // PUMA", by Birner and Schweitzer, 2019):

        IVector mT = new IVector(sizevector);
        IVector mD = new IVector(sizevector);
        mT.zero();
        mT.zero();

        elements = this.getModel().getElementsList().listIterator();

        while (elements.hasNext()) {
          Element element = elements.next();

          int[] redEquations = this.getElementEquations(element);

          GFemElement masterElement = ((GFemElement) element.getElementValues("GLOBAL_ELEMENT"));
          int[] redEquationsofmaster = this.getElementEquations(masterElement);
          IMatrix kappaMatrix = ((GFemElement) element).getKappaCalculation();

          for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0) {

              // Getting the first row of kappaMatrix: N * traction
              // This part is directly added to efv:
              efv.setElement(a - 1, efv.getElement(a - 1) + kappaMatrix.getElement(0, i));

              // Getting the second row of kappaMatrix: N * u_G, to be
              // multiplied
              // by kappa:
              efv_aux.setElement(a - 1, efv_aux.getElement(a - 1) + kappaMatrix.getElement(1, i));
            }
          }
          for (int j = 0; j < masterElement.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquationsofmaster[j];
            if (b > 0) {

              mT.setElement(b - 1, mT.getElement(b - 1) + kappaMatrix.getElement(2, j));
              mD.setElement(b - 1, mD.getElement(b - 1) + kappaMatrix.getElement(3, j));
            }
          }
        }

        // Computing kappa:
        double kappa = mT.norm() / mD.norm();
        System.out.print("\nKappa parameter = " + kappa + "\n");

        // Settin kappa in the appropriate local elements. Will be necessary in
        // the stiffness matrix computation:
        for (Element element : this.getModel().getElementsList()) {
          if (((GFemElement) element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER)) {
            ((GFemElement) element).setElementValues(GFemElement.KAPPA_PARAMETER, kappa);
          }

        }

        // Scaling N*u_G by kappa and adding to efv:
        efv_aux.scale(kappa);
        efv.add(efv_aux);

      }
    }
    return (efv);
  }

  public IVector getEpDualProblem() {

    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();

    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {

      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);

      IVector e = new IVector(this.getSizeOfXu());

      if (((GFemElement) element).elementValuesContainsKey(GFemElement.DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT)) {
        
        if((Boolean)((GFemElement) element).getElementValues(GFemElement.DUAL_PROBLEM_INTERACTION_INTEGRAL_ELEMENT) == true) {
          e = ((GFemElement) element).getEDualProblem();
        }
//        System.out.println(element.getLabel());

        

      }

      else {
        e.zero();
      }

      // IVector rpmCauchy = new IVector(element.getNumberOfDegreesOfFreedom());

      // Global-local analysis with pre-defined kappa parameter:
      // if (((GFemElement)
      // element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) &&
      // !((GFemModel) this.getModel()).isKappaCalculation()) {
      // rpmCauchy = ((GFemElement) element).getRpmCauchy();
      // }

      // Adding elements' equivalent DualVariable vector to model's
      // equivalent DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {

          // if (((GFemElement)
          // element).elementValuesContainsKey(GFemElement.KAPPA_PARAMETER) &&
          // !((GFemModel) this.getModel()).isKappaCalculation()) {
          // efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i) +
          // rpmCauchy.getElement(i));
          // } else {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
          // }

        }
      }

    }

    return (efv);
  }

  // public IVector getRpmKappaCalculation() {
  //
  // IVector efv_aux = new IVector(this.getSizeOfXu());
  // efv_aux.zero();
  //
  // int sizevector = 0;
  //
  // int sizelocal = this.getSizeOfXu();
  // int sizeglobal = ((GFemModel) this.getModel()).getSizeOFGlobalXu();
  //
  // if (sizeglobal > sizelocal) {
  // sizevector = sizeglobal;
  // } else {
  // sizevector = sizelocal;
  // }
  //
  // IVector eMT = new IVector(sizevector);
  // IVector eMD = new IVector(sizevector);
  // eMT.zero();
  // eMT.zero();
  //
  // for (Element element : this.getModel().getElementsList()) {
  //
  // int[] redEquations = this.getElementEquations(element);
  //
  // GFemElement globalElement = ((GFemElement)
  // element.getElementValues(GFemElement.GLOBAL_ELEMENT));
  // int[] redEquationsofmaster = this.getElementEquations(globalElement);
  //
  // IMatrix mT_MD = ((GFemElement) element).getKappaCalculation();
  //
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // int a = redEquations[i];
  // if (a > 0) {
  //
  // efv_aux.setElement(a - 1, efv_aux.getElement(a - 1) + mT_MD.getElement(1,
  // i));
  // }
  // }
  // for (int j = 0; j < globalElement.getNumberOfDegreesOfFreedom(); j++) {
  // int b = redEquationsofmaster[j];
  // if (b > 0) {
  //
  // eMT.setElement(b - 1, eMT.getElement(b - 1) + mT_MD.getElement(2, j));
  // eMD.setElement(b - 1, eMD.getElement(b - 1) + mT_MD.getElement(3, j));
  // }
  // }
  // }
  //
  // double kappa = eMT.norm() / eMD.norm();
  //
  // System.out.print("\nKappa parameter = " + kappa);
  //
  // // Setting kappa (will be used in the stiffness matrix)
  // for (Element elem : this.getModel().getElementsList()) {
  // ((GFemElement) elem).setElementValues(GFemElement.KAPPA_PARAMETER, kappa);
  //
  // }
  //
  // efv_aux.scale(kappa);
  // return efv_aux;
  //
  // }

  public void addRestraints(ValueCombination vc) {
    this.addRestraints(vc, 0.0);
  }

  /**
   * Adds restraints.
   * 
   * @param vc value combination
   * @param time time
   */
  public void addRestraints(ValueCombination vc, double time) {
    this.initRestraints();

    Iterator<ValueCase> iterator = vc.getValueCasesList().iterator();
    while (iterator.hasNext()) {
      ValueCase vcase = iterator.next();

      // Setting nodal restraints
      HashMap<Node, PointValues> vmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getNodalValues();
      Set<Node> keys = vmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) vmap.get(node));
        dpv.scale(vcase.getValue(time));
        node.addNodeValues(Node.DUAL_VARIABLE_RESTRAINT, dpv);
      }

      // Setting initial equivalent nodal restraints
      ArrayList<InitialEquivalentNodalValue> iniEqList = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getIniEqNodalValue();
      Iterator<InitialEquivalentNodalValue> iniEqIter = iniEqList.iterator();
      while (iniEqIter.hasNext()) {
        InitialEquivalentNodalValue ienv = iniEqIter.next();
        Element elm = ienv.getElement();
        ElementNode elmNode = elm.getNode(ienv.getNodeLabel());
        DoublePointValues dpv = new DoublePointValues(ienv.getValues());
        dpv.scale(vcase.getValue(time));
        elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT, dpv);
      }

      // Setting element point restraints
      HashMap<Element, ArrayList<PointValue>> pvmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmPointValues();
      Set<Element> elmKeys = pvmap.keySet();
      Iterator<Element> elmIter = elmKeys.iterator();
      while (elmIter.hasNext()) {
        Element elm = elmIter.next();
        ArrayList<PointValue> pvList = pvmap.get(elm);
        ListIterator<PointValue> pvIter = pvList.listIterator();
        while (pvIter.hasNext()) {
          PointValue pv = new PointValue(pvIter.next());
          pv.scale(vcase.getValue(time));
        }
        elm.getElementValues().put(Element.POINT_DUAL_VARIABLE_RESTRAINT, pvList);
      }

      // Setting element line restraints
      HashMap<Element, ArrayList<ElementValue>> elmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmLineValues();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementValue> evList = elmap.get(elm);
        ListIterator<ElementValue> evIter = evList.listIterator();
        ArrayList<ElementValue> evLineList = new ArrayList<ElementValue>();
        while (evIter.hasNext()) {
          ElementLineValue el = new ElementLineValue(evIter.next());
          el.scale(vcase.getValue(time));
          evLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE_RESTRAINT, evLineList);
      }

      // Setting element area restraints
      HashMap<Element, ArrayList<ElementValue>> eamap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmAreaValues();
      Set<Element> elmAreaKeys = eamap.keySet();
      Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
      while (elmAreaIter.hasNext()) {
        Element elm = elmAreaIter.next();
        ArrayList<ElementValue> elList = eamap.get(elm);
        ListIterator<ElementValue> elIter = elList.listIterator();
        ArrayList<ElementValue> elAreaList = new ArrayList<ElementValue>();
        while (elIter.hasNext()) {
          ElementAreaValue el = new ElementAreaValue(elIter.next());
          el.scale(vcase.getValue(time));
          elAreaList.add(el);
        }
        elm.getElementValues().put(Element.AREA_DUAL_VARIABLE_RESTRAINT, elAreaList);
      }

      // Setting element volume loads
      HashMap<Element, ArrayList<ElementValue>> evmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmVolumeValues();
      Set<Element> elmVolumeKeys = evmap.keySet();
      Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
      while (elmVolumeIter.hasNext()) {
        Element elm = elmVolumeIter.next();
        ArrayList<ElementValue> elList = evmap.get(elm);
        ListIterator<ElementValue> elIter = elList.listIterator();
        ArrayList<ElementValue> elVolumeList = new ArrayList<ElementValue>();
        while (elIter.hasNext()) {
          ElementVolumeValue el = new ElementVolumeValue(elIter.next());
          el.scale(vcase.getValue(time));
          elVolumeList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE_RESTRAINT, elVolumeList);
      }
    }
  }

  /**
   * Inits restraints.
   */
  public void initRestraints() {
    Iterator<Node> iterator = this.getModel().getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE_RESTRAINT, dualVar);
    }

    Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
      while (iteratorElmNode.hasNext()) {
        ElementNode elmNode = iteratorElmNode.next();
        elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT);
      }
    }
  }

  @Override
  public IVector getEu() {
    IVector refv = new IVector(this.getSizeOfXp());
    refv.zero();

    if (!((GFemModel) this.getModel()).isDualProblem()) {

      ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IVector e = element.getE();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < e.getSize(); i++) {
          int a = redEquations[i];
          if (a < 0) {
            refv.setElement((-a) - 1, refv.getElement((-a) - 1) + e.getElement(i));
          }
        }
      }
    }
    return (refv);
  }

  @Override

  public IVector setProportionalLoad() throws Exception {
    return this.setProportionalLoad(0.0);
  }

  @Override

  public IVector setProportionalLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  @Override

  public IVector setConstantLoad() throws Exception {
    return this.setConstantLoad(0.0);
  }

  @Override

  public IVector setConstantLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (!lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  /**
   * The difference to the normal FemAssembler: Global step 3 model xu vector
   * receives more information than global step 1 (more dof information).
   * 
   * @param xu the answer from solution
   */
  public void setXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          tempStateVariable.add(xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(0.0);
        }
      }
      node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(tempStateVariable);
    }
  }

  /**
   * The difference to the normal FemAssembler: Global step 3 model ru vector
   * receives more information than global step 1 (more dof information).
   * 
   * @param ru the answer from solution
   */
  public void setNu(IVector ru) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
        } else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
          double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
          tempStateVariable.add(-force);
        } else {
          tempStateVariable.add(0.0);
        }
        node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(tempStateVariable);
      }
    }
  }

  @Override
  public void addLoading(LoadCombination lc) {
    this.addLoading(lc, 0.0);
  }

  @Override
  public void addLoading(LoadCombination lc, double time) {
    this.initLoading();

    Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
    while (iterator.hasNext()) {
      LoadCase lcase = iterator.next();

      // Setting nodal loads
      HashMap<Node, PointValues> lmap = this.getModel().getLoading(lcase.getLabel()).getNodalValues();
      Set<Node> keys = lmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        // int dof = node.getNumberOfDegreesOfFreedom();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) lmap.get(node));
        dpv.scale(lcase.getValue(time));
        // DoublePointValues dpvEnrich = new DoublePointValues();
        // for (int j = 0; j < dpv.getSize(); j++) {
        // dpvEnrich.setPointValueAsDouble(j,
        // dpv.getDoublePointValue(j));
        // }
        // for (int i = dpv.getSize(); i < dof; i++) {
        // dpvEnrich.setPointValueAsDouble(i, 0.0);
        // }
        node.addNodeValues(Node.DUAL_VARIABLE, dpv);
      }

      // Setting initial equivalent nodal loads
      ArrayList<InitialEquivalentNodalLoad> iniEqList = this.getModel().getLoading(lcase.getLabel()).getIniEqNodalLoad();
      Iterator<InitialEquivalentNodalLoad> iniEqIter = iniEqList.iterator();
      while (iniEqIter.hasNext()) {
        InitialEquivalentNodalLoad ienl = iniEqIter.next();
        Element elm = ienl.getElement();
        ElementNode elmNode = elm.getNode(ienl.getNodeLabel());
        DoublePointValues dpv = new DoublePointValues(ienl.getLoads());
        dpv.scale(lcase.getValue(time));
        elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE, dpv);
      }

      // Setting element point loads
      HashMap<Element, ArrayList<PointLoad>> plmap = this.getModel().getLoading(lcase.getLabel()).getElmPointLoads();
      Set<Element> elmKeys = plmap.keySet();
      Iterator<Element> elmIter = elmKeys.iterator();
      while (elmIter.hasNext()) {
        Element elm = elmIter.next();
        ArrayList<PointLoad> plList = plmap.get(elm);
        ListIterator<PointLoad> plIter = plList.listIterator();
        while (plIter.hasNext()) {
          PointLoad pl = new PointLoad(plIter.next());
          pl.scale(lcase.getValue(time));
        }
        elm.getElementValues().put(Element.POINT_DUAL_VARIABLE, plList);
      }

      // Setting element line loads
      HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementLoad> elList = elmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineLoad el = new ElementLineLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
      }

      // Setting element area loads
      HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
      Set<Element> elmAreaKeys = eamap.keySet();
      Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
      while (elmAreaIter.hasNext()) {
        Element elm = elmAreaIter.next();
        ArrayList<ElementLoad> elList = eamap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaLoad el = new ElementAreaLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaList.add(el);
        }
        elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
      }

      // Setting element volume loads
      HashMap<Element, ArrayList<ElementLoad>> evmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeLoads();
      Set<Element> elmVolumeKeys = evmap.keySet();
      Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
      while (elmVolumeIter.hasNext()) {
        Element elm = elmVolumeIter.next();
        ArrayList<ElementLoad> elList = evmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeLoad el = new ElementVolumeLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE, elVolumeList);
      }

      // Setting thermal loads
      HashMap<Element, DoublePointValues> tlmap = this.getModel().getLoading(lcase.getLabel()).getThermalLoads();
      Set<Element> tlKeys = tlmap.keySet();
      Iterator<Element> tlIter = tlKeys.iterator();
      while (tlIter.hasNext()) {
        Element elm = tlIter.next();
        DoublePointValues dpv = new DoublePointValues(tlmap.get(elm));
        dpv.scale(lcase.getValue(time));
        elm.getElementValues().put(Element.TEMPERATURE_VARIATION, dpv);
      }

    }
  }

}// end class
