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

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.BarCell;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralCell;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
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
 * |-------|-------| |---| + |-------|-------| |---| + |-------|-------| |--| =
 * |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * 
 * or, when using the Lagrange Multipliers Constraint Imposition Method:
 * 
 * | Cuu | G | | Xu | |Rp | |Fp| <br>
 * |-------|-------| |-------| = |---| - |--| <br>
 * | G^T | 0 | |Lambda | |Qlm| |0 | <br>
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified October 2009
 */

public class MfreeAssembler extends FemAssembler {

  private static final long serialVersionUID = 1L;

  /* Constraint matrix M used in Nitsche's method. */
  private IMatrix matrixM;

  /* A list of restrained nodes used in Nitsche's method. */
  private ArrayList<MfreeNode> restrainedNodes;

  /*
   * A list of equations associated to mesh free nodes used in Nitsche's method.
   */
  private boolean[] mfFreeDof;

  /** The number of Nitsche dof. */
  private int numNitscheDof;

  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
      System.out.println("kr (Lagrange) condition number = " + kr.cond2norm());
    }
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
      System.out.println("kr (Penalty) condition number = " + kr.cond2norm());
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
      // long startTime = System.currentTimeMillis();
      // System.out.println("kr (1) maximum eigenvalue = " + kr.norm2());
      // long endTime = System.currentTimeMillis();
      // System.out.printf("\nAutovalor de CUU(%6d x %6d) took %d ms\n",
      // kr.getNumRow(), kr.getNumRow(), (endTime - startTime));
      kr.add(this.getCpn());
      kr.add(this.getCnm());
      System.out.println("kr (Nitsche) condition number = " + kr.cond2norm());
    }

    return kr;
  }

  @Override
  public void numberEquations() {
    initEquations();

    MfreeNode node;
    ArrayList<MfreeNode> listNodes = ((MfreeModel) getModel()).getMfreeNodesList();
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS)
            || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          /*
           * Check if the dof is slave. If so, it is not numbered. Its number is
           * assigned outside the first loop over the nodes, when all the other
           * dofs have already been defined.
           */
          // TODO slave dofs are assumed to be externally unconstrained
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)
              || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No
                                                                                                     // master-slave
            this.setSizeOfXu(this.getSizeOfXu() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
            this.setSizeOfX(this.getSizeOfX() + 1);
          }
          // Constrained dof
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          this.setSizeOfX(this.getSizeOfX() + 1);
        }
      }
    }
    
    /*
     * Slave dofs numbering. To each slave dof, the number of the correspondent
     * master dof is assigned
     */
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of the selected node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) == 0
            && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          String masterLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
          int masterEq = this.getModel().getNode(masterLabel).getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, masterEq);
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Node boundaryNode;
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          boundaryNode.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
          this.setSizeOfX(this.getSizeOfX() + 1);
        }
      }
    }

  }

  @Override
  public void initEquations() {
    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    MfreeNode node;

    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      IntPointValues ipv = new IntPointValues();
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        ipv.addPointValue(0);
      }
      node.setNodeValues(Node.EQUATIONS, ipv);
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Node boundaryNode;
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      while (boundaryNodes.hasNext()) {
        IntPointValues ipv = new IntPointValues();
        boundaryNode = boundaryNodes.next();
        for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
          ipv.addPointValue(0);
        }
        boundaryNode.setNodeValues(Node.EQUATIONS, ipv);
      }
    }
  }

  @Override
  public void init() {
    this.getModel().init();
    this.numberEquations();
    this.initLoading();
    // Init Nitsche setup
    // if
    // (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)
    // ) {
    this.lookupNodeWithRestraints();
    this.setMfreeEquations();
    this.resetNodeRestraints();
    // }
  }

  /**
   * Numbers the equations of an Element.
   * <p>
   * <b><i>Method numberEquations() must have been previously called.</i></b>
   * <p>
   * Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @see #numberEquations
   * @param e The element
   * @return The element's equations
   */
  // @Override
  protected int[] getElementEquations(Element e) {
    // private int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    // If Element is a cell, loop over element's support domain.
    // Otherwise, loop over element's incidence.
    if (e instanceof QuadrilateralCell || e instanceof HexahedralCell || e instanceof BarCell
        || e instanceof TriangularCell || e instanceof NodalIntegrationCell) {
      MfreeNode node;
      Iterator<MfreeNode> nodes = e.getSupportDomain().iterator();
      int i = 0;
      while (nodes.hasNext()) {
        node = nodes.next();
        // int nDOF = node.getDofLables().getSize();
        int nDOF = node.getNumberOfDegreesOfFreedom();
        for (int j = 0; j < nDOF; j++) {
          if (nDOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
            equations[j + i] = node.getNodeValues(Node.EQUATIONS)
                .getIntPointValue(node.getGlobalDOFIndexes().getIntPointValue(j));

          } else {
            equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
          }
        }
        i += nDOF;
      }
    } else {
      equations = super.getElementEquations(e);
    }
    return equations;
  }

  /**
   * Numbers the FEM equations of a Boundary Element, only needed for Lagrange
   * Multipliers.
   * <p>
   * <b><i>Method numberEquations() must have been previously called.</i></b>
   * <p>
   * Positive numbers are related to possible displacements.<br>
   * There is no negative numbers in Mesh Free Methods with Lagrange
   * Multipliers.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @param e The Boundary Element
   * @return The Boundary Element equations
   */
  protected int[] getFEMElementEquations(Element e) {
    int[] equations = new int[e.getGlobalAnalysisModel().getNumberOfDOF(e.getShape().getNumberOfNodes())];
    int i = 0;

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode boundaryMfreeNode;
      Iterator<ElementNode> boundaryNodes = e.getIncidence().iterator();
      while (boundaryNodes.hasNext()) {
        boundaryMfreeNode = boundaryNodes.next().getMfreeNode();
        int dOF = boundaryMfreeNode.getNumberOfDegreesOfFreedom();
        for (int j = 0; j < dOF; j++) {
          if (dOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
            equations[j + i] = boundaryMfreeNode.getNodeValues(Node.EQUATIONS)
                .getIntPointValue(boundaryMfreeNode.getGlobalDOFIndexes().getIntPointValue(j));
          } else {
            equations[j + i] = boundaryMfreeNode.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
          }
        }
        i += dOF;
      }
    }
    return equations;
  }

  @Override
  public void initLoading() {
    Iterator<MfreeNode> iterator = ((MfreeModel) this.getModel()).getMfreeNodesList().iterator();

    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }

    Iterator<MfreeNode> boundaryNodes = ((MfreeModel) this.getModel())
        .getMfreeBoundaryNodesList(MfreeModel.NATURAL_BOUNDARIES).iterator();
    while (boundaryNodes.hasNext()) {
      Node boundaryNode = boundaryNodes.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      boundaryNode.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }
    boundaryNodes = ((MfreeModel) this.getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES)
        .iterator();
    while (boundaryNodes.hasNext()) {
      Node boundaryNode = boundaryNodes.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      boundaryNode.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }

    // Iterator<Element> iteratorElm = ((MfreeModel)
    // this.getModel()).getMfreeElementsList().iterator();
    Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.TEMPERATURE_VARIATION);
      Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
      while (iteratorElmNode.hasNext()) {
        ElementNode elmNode = iteratorElmNode.next();
        elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE);
      }
    }
  }

  @Override
  public void assignInitialState() {

    Iterator<MfreeNode> iteratorNode = ((MfreeModel) getModel()).getMfreeNodesList().iterator();

    while (iteratorNode.hasNext()) {
      Node node = iteratorNode.next();
      node.assignInitialState();
    }

    Iterator<MfreeNode> iteratorBoundaryNode = ((MfreeModel) getModel())
        .getMfreeBoundaryNodesList(MfreeModel.NATURAL_BOUNDARIES).iterator();
    while (iteratorBoundaryNode.hasNext()) {
      Node boundaryNode = iteratorBoundaryNode.next();
      boundaryNode.assignInitialState();
    }
    iteratorBoundaryNode = ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES)
        .iterator();
    while (iteratorBoundaryNode.hasNext()) {
      Node boundaryNode = iteratorBoundaryNode.next();
      boundaryNode.assignInitialState();
    }

    Iterator<Element> iteratorCell = ((MfreeModel) getModel()).getMfreeElementsList().iterator();
    while (iteratorCell.hasNext()) {
      Element cell = iteratorCell.next();
      cell.assignInitialState();
    }

    Iterator<Element> iteratorBoundaryCell = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.NATURAL_BOUNDARIES).iterator();
    while (iteratorBoundaryCell.hasNext()) {
      Element boundaryCell = iteratorBoundaryCell.next();
      boundaryCell.assignInitialState();
    }
    iteratorBoundaryCell = ((MfreeModel) getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES)
        .iterator();
    while (iteratorBoundaryCell.hasNext()) {
      Element boundaryCell = iteratorBoundaryCell.next();
      boundaryCell.assignInitialState();
    }

    Iterator<Element> iteratorElm = getModel().getElementsList().iterator();
    // Iterator<Element> iteratorElm = ((MfreeModel)
    // getModel()).getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.assignInitialState();
    }
  }

  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      // if (!(element instanceof QuadrilateralCell)) {
      int[] redEquations = getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
      // }
    }

    if (!(this.getModel().getConstraintImpositionMethod().equals(""))) {
      ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
          .getMfreeBoundaryElementsList(MfreeModel.NATURAL_BOUNDARIES).listIterator();
      while (boundaryElements.hasNext()) {
        Element boundaryElement = boundaryElements.next();
        int nDOF = boundaryElement.getNumberOfDegreesOfFreedom();
        int[] redEquations = getElementEquations(boundaryElement);
        IVector e = boundaryElement.getE();

        for (int i = 0; i < nDOF; i++) {
          int a = redEquations[i];
          if (a > 0) {
            efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
          }
        }
      }
    }

    return (efv);
  }

  @Override
  public IMatrix getCpu() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements = ((MfreeModel)
      // getModel()).getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        // if (element instanceof QuadrilateralCell) {
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b > 0) {
              k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) + c.getElement(i, j));
            }
          }
        }
        // }
      }
      return (k);
    }
  }

  @Override
  public IMatrix getCup() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(this.getSizeOfXu(), 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements = ((MfreeModel)
      // getModel()).getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        // if (element instanceof QuadrilateralCell) {
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a > 0 && b < 0) {
              k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
            }
          }
        }
        // }
      }
      return (k);
    }
  }

  @Override
  public IMatrix getCpp() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements = ((MfreeModel)
      // getModel()).getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        // if (element instanceof QuadrilateralCell) {
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b < 0) {
              k.setElement((-a) - 1, (-b) - 1, k.getElement((-a) - 1, (-b) - 1) + c.getElement(i, j));
            }
          }
        }
        // }
      }
      return (k);
    }
  }

  @Override
  public void setXp() {
    if (this.getSizeOfXp() != 0) {
      Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
      while (nodes.hasNext()) {
        MfreeNode node = nodes.next();
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            double value = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)
                + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
            ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).setPointValueAsDouble(i, value);
          }
        }
      }
    }
  }

  @Override
  public IVector getXp() {
    IVector pdv;
    if (this.getSizeOfXp() == 0) {
      pdv = new IVector(1);
      pdv.setElement(0, 0);
    } else {
      pdv = new IVector(this.getSizeOfXp());
      MfreeNode node;
      ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();
        // Storing nodes' equivalent DualVariable vector to model's prescribed X
        // vector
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
      }
    }
    return (pdv);
  }

  /**
   * TEMPORARY. It will be discarded after October 2016. // rps
   * 
   * @param xu IVector
   */
  public void setXu1(IVector xu) {
    // IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    // double d = 0;
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          // node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
          // u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
          // xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
          // node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
          // xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
          node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
        } else {
          // node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
          // 0.0);
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
          // 0.0);
          node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode restNode;
      Iterator<MfreeNode> restNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      while (restNodes.hasNext()) {
        restNode = restNodes.next();
        for (int i = 0; i < restNode.getNumberOfDegreesOfFreedom(); i++) {
          restNode.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(restNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  /**
   * TEMPORARY. It will be discarded after October 2016. // rps
   * 
   * @param xu IVector
   */
  public void setXu2(IVector xu) {

    // IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          // node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
          // u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
          // xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
          node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else {
          // node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
          // 0.0);
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
          // 0.0);
          node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode restNode;
      Iterator<MfreeNode> restNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      while (restNodes.hasNext()) {
        restNode = restNodes.next();
        for (int i = 0; i < restNode.getNumberOfDegreesOfFreedom(); i++) {
          restNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(restNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  /**
   * Temporary. Evaluates the error in displacement for the whole domain for the
   * cantilever beam problem. It will be discarded after October 2016. -rps
   */
  public void setXuMd() {
    double p = 2.0;
    double h = 2;
    double l = 8.0;
    double e = ((MfreeModel) getModel()).getMaterialsList().get(0).getMaterialValues(Material.ELASTICITY);
    double nu = ((MfreeModel) getModel()).getMaterialsList().get(0).getMaterialValues(Material.POISSON);
    double iz = Math.pow(h, 3) / 12.0;
    double[] v = new double[2];
    IVector xu = this.getPhysicalVector(this.getXu());
    IVector du = new IVector(xu.getSize());

    MfreeNode node;
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      double x = node.getX();
      double y = node.getY();
      v[0] = (-p * y) / (6 * e * iz) * ((6 * l - 3 * x) * x + (2 + nu) * (y * y - h * h / 4));
      v[1] = -p / (6 * e * iz) * (3 * nu * y * y * (l - x) + (4 + 5 * nu) * h * h * x / 4 + (3 * l - x) * x * x);
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int eq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1;
        double d = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        du.setElement(eq, v[i]);
        node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, Math.abs(v[i] - d));
        node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, v[i]);
      }
    }
    double den = du.norm();
    du.sub(xu);
    double num = du.norm();
    System.out.println("Norma do erro no dominio = " + num);
    System.out.println("Norma do erro relativo do dominio = " + (num / den));
  }

  /**
   * Temporary. Evaluates the error in displacement of the boundary domain for
   * the cantilever beam problem. It will be discarded after October 2016. - rps
   */
  public void setXuMb() {

    MfreeNode node;
    Iterator<MfreeNode> nodes = this.getRestrainedNodes().iterator();
    int ndof = this.getRestrainedNodes().size() * 2;
    IVector du = new IVector(ndof);
    IVector xu = new IVector(ndof);
    int k = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        double dcalc = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
        double dexato = node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).getDoublePointValue(i);
        // System.out.println(node.getLabel() + " " + dcalc + " " + dexato);
        du.setElement(k, dexato - dcalc);
        xu.setElement(k, dexato);
        k++;
      }
    }
    double num = du.norm();
    System.out.println("Norma do erro no contorno = " + num);
    System.out.println("Norma do erro relativo no contorno = " + (num / xu.norm()));
  }

  @Override
  public void setXu(IVector xu) {
    IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
              u.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
          node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
              xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
          // node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
          // xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1));
        } else {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
          node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i, 0.0);
          // node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
          // 0.0);
        }
      }
    }

    Iterator<MfreeNode> nodes2 = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    while (nodes2.hasNext()) {
      node = nodes2.next();
      if (this.getModel().getIntegrationScheme().equals(Model.SCNI)) {
        IMatrix strains = ((NodalIntegrationCell) node.getNodalIntegrationCell()).getNodalPointInternalVariables();
        IMatrix stresses = null;
        try {
          stresses = node.getNodalIntegrationCell().getNodalPointDualInternalVariables();
        } catch (Exception e) {
          e.printStackTrace();
        }
        for (int i = 0; i < ((NodalIntegrationCell) node.getNodalIntegrationCell()).getAnalysisModel()
            .getNumberOfInternalVariables(); ++i) {
          node.getNodeValues(MfreeNode.MFREE_NODAL_STRAINS).setPointValueAsDouble(i, strains.getElement(i, 0));
        }
        for (int i = 0; i < node.getNodalIntegrationCell().getAnalysisModel().getNumberOfDualInternalVariables(); ++i) {
          node.getNodeValues(MfreeNode.MFREE_NODAL_STRESSES).setPointValueAsDouble(i, stresses.getElement(i, 0));
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode boundaryNode;
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
          boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
              xu.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
          boundaryNode.getNodeValues(MfreeNode.STATE_VARIABLE).setPointValueAsDouble(i,
              u.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  /**
   * Evaluates the specified State Variables according to the mesh free
   * approach.
   * <p>
   * The data in input vector must be stored in the same order of equations.<br>
   * Ex.: Xu[0] is related to equation 1.
   * 
   * @param xu A IVector containing the nodal MLS parameters.
   * @return u A IVector containing the state variables evaluated according to
   *         the mesh free approach.
   */
  public IVector getXuFromMLS(IVector xu) {
    IVector mlsDisplacement = new IVector(xu.getSize());
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    MfreeShape mfShape = ((MfreeModel) this.getModel()).getMfreeShape();

    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.getNumberOfDegreesOfFreedom() == 0) {
        System.out.println(" *** Node: " + node.getLabel() + " " + node.getDofLables().getStringPointValue(0) + ", "
            + node.getDofLables().getStringPointValue(1) + " [nDOF = " + node.getNumberOfDegreesOfFreedom() + "]");
      }
      Element couplingElement = node.getConnectedElement();
      IMatrix aux = null;
      if (node.getShapeFunctions() != null) {
        aux = node.getShapeFunctions();
      } else {
        aux = mfShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), couplingElement);
        node.setShapeFunctions(aux);
      }
      IVector phi = new IVector(aux.getNumCol());
      aux.getRow(0, phi);
      IMatrix xuDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), node.getSupportDomain().size());
      IVector dFEM = new IVector(node.getNumberOfDegreesOfFreedom());
      IVector x = new IVector(node.getNumberOfDegreesOfFreedom());
      Iterator<MfreeNode> sdNodes = node.getSupportDomain().iterator();
      int countNodes = 0;
      int numEq = 0;
      while (sdNodes.hasNext()) {
        MfreeNode suppNode = sdNodes.next();
        for (int i = 0; i < suppNode.getNumberOfDegreesOfFreedom(); i++) {
          numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (numEq > 0) {
            xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
          } else {
            xuDOF.setElement(i, countNodes, 0.0);
          }
        }
        countNodes++;
      }

      IVector d = new IVector(node.getNumberOfDegreesOfFreedom());
      d.mul(xuDOF, phi);

      if (couplingElement != null) {
        double[] naturalCoords = couplingElement.getNaturalCoords(node.getPoint()).getCoords();
        IMatrix cartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = couplingElement.getShape().getShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix femDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(), femShapeFunction.getSize());

        for (int j = 0; j < couplingElement.getIncidence().size(); j++) {
          Node incNode = couplingElement.getIncidence().get(j);
          if (!incNode.getNodeValues(MfreeNode.ACTIVE).getBooleanPointValue(0)) {
            femShapeFunction.setElement(j, 0);
          }
          for (int i = 0; i < incNode.getNumberOfDegreesOfFreedom(); i++) {
            numEq = incNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
            if (numEq > 0) {
              femDOF.setElement(i, j, xu.getElement(numEq - 1));
            } else {
              femDOF.setElement(i, j, 0.0);
            }
          }
        }
        dFEM.mul(femDOF, femShapeFunction);

      }

      x.add(d, dFEM);

      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          mlsDisplacement.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1, x.getElement(i));
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      int boundaryEquations = Math.abs(this.getSizeOfXu()
          - ((MfreeModel) getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size()
              * this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1));
      for (int i = boundaryEquations; i < getSizeOfXu(); i++) {
        mlsDisplacement.setElement(i, xu.getElement(i));
      }
    }

    return mlsDisplacement;
  }

  @Override
  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0) {
            aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      MfreeNode boundaryNode;
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        if (boundaryNode.nodeValuesContainsKey(MfreeNode.STATE_VARIABLE)) {
          for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
            k = boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
            aux.setElement(k - 1, boundaryNode.getNodeValues(MfreeNode.STATE_VARIABLE).getDoublePointValue(i));
            // j++;
          }
        }
      }
    }

    return (aux);
  }

  /**
   * Gets the mesh free nodal parameters.
   * 
   * @return the nodal mesh free parameters.
   */
  public IVector getMfreeXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    MfreeNode node;
    int j = 0;
    int k = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0) {
            aux.setElement(k - 1, node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
          }
//          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
//            aux.setElement(j, node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
//            j++;
          }
        }
      }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      MfreeNode boundaryNode;
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        if (boundaryNode.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
          for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
            aux.setElement(j, boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
            j++;
          }
        }
      }
    }
    return (aux);
  }

  /**
   * Sets the mesh free nodal parameters.
   * 
   * @param xu IVector
   */
  public void setMfreeXu(IVector xu) {
    Iterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().iterator();
    MfreeNode node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
                xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((MfreeModel) getModel())
          .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      MfreeNode boundaryNode;
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        if (boundaryNode.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
          for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
            boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
                xu.getElement(boundaryNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
          }
        }
      }
    }
  }

  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = getElementEquations(element);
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
    MfreeNode node;

    ListIterator<MfreeNode> nodes = ((MfreeModel) getModel()).getMfreeNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1)
                    + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }

    return pr;
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getIncrementalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b > 0) {
              k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
            }
          }
        }
      }

      return (k);
    }
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getIncrementalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a > 0 && b < 0) {
              k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
            }
          }
        }
      }

      return (k);
    }
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getIncrementalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b < 0) {
              k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
            }
          }
        }
      }

      return (k);
    }
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
    }
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
      kr.add(this.getCpn());
      kr.add(this.getIncrementalCnm());
    }

    return (kr);
  }

  @Override

  public IMatrix getTotalCpu() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getTotalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b > 0) {
              k.setElement(-a - 1, b - 1, k.getElement(-a - 1, b - 1) + c.getElement(i, j));
            }
          }
        }
      }

      return (k);
    }
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getTotalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a > 0 && b < 0) {
              k.setElement(a - 1, -b - 1, k.getElement(a - 1, -b - 1) + c.getElement(i, j));
            }
          }
        }
      }
      return (k);
    }
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
      ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
      // ListIterator<Element> elements =
      // femmodel.getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix c = element.getTotalC();
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int b = redEquations[j];
            if (a < 0 && b < 0) {
              k.setElement(-a - 1, -b - 1, k.getElement(-a - 1, -b - 1) + c.getElement(i, j));
            }
          }
        }
      }
      return (k);
    }
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
    }
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    } else if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {
      kr.add(this.getCpn());
      kr.add(this.getTotalCnm());
    }

    return (kr);
  }

  @Override
  public void setIterationEnd() {
    ListIterator<Element> elements = ((MfreeModel) getModel()).getElementsList().listIterator();
    ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      element.setIterationEnd();
    }

    elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      element.setIterationEnd();
    }
  }

  /**
   * Returns the matrix C from Penalty method. This matrix is not reduced
   * because the length of Xu is the same length of X for Mesh Free Models with
   * Penalty Factor. This method loop over the list of Essential Boundary
   * Elements.
   * 
   * @return The matrix C from Penalty method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getCpm() throws Exception {
    double penaltyFactor = ((MfreeModel) this.getModel()).getPenaltyParameter();

    IMatrix kpm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

    while (boundaryElements.hasNext()) {
      Element element = boundaryElements.next();
      int nDOF = element.getNumberOfDegreesOfFreedom();
      int[] redEquations = this.getElementEquations(element);
      IMatrix cpm = element.getCpm();
      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < nDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kpm.setElement(a - 1, b - 1, kpm.getElement(a - 1, b - 1) + cpm.getElement(i, j));
          }
        }
      }
    }
    kpm.scale(penaltyFactor);
    kpm.write("M Penalty");
    return kpm;
  }

  /**
   * Returns the C matrix (beta Nt.N) from Nitsche's method. This matrix is not
   * reduced because the length of Xu is the same length of X for Mesh Free
   * Models with Nitsche Penalty Factor. This method loops over the list of
   * Essential Boundary Elements.
   * 
   * @return The C matrix (beta Nt.N) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getCpn() throws Exception {
    double penaltyFactor = ((MfreeModel) this.getModel()).getPenaltyParameter();

    IMatrix kpn = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (boundaryElements.hasNext()) {
      Element element = boundaryElements.next();
      int nDOF = element.getNumberOfDegreesOfFreedom();
      int[] redEquations = this.getElementEquations(element);
      IMatrix cpn = element.getCpn();
      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < nDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0 && freeDof[a - 1] && freeDof[b - 1]) {
            kpn.setElement(a - 1, b - 1, kpn.getElement(a - 1, b - 1) + cpn.getElement(i, j));
          }
        }
      }
    }
    // Multiples the final matrix by beta
    kpn.scale(penaltyFactor);
    kpn.write("M Nitsche");
    return kpn;
  }

  /**
   * Returns the C matrix (Nt.(n.C.B)) from Nitsche's method. This matrix is not
   * reduced because the length of Xu is the same length of X for Mesh Free
   * Models with Nitsche Penalty Factor. This method loops over the list of
   * Essential Boundary Elements.
   * 
   * @return The C matrix (Nt.(n.C.B)) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getCnm() throws Exception {
    IMatrix kcm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (boundaryElements.hasNext()) {
      Element element = boundaryElements.next();
      int nDOF = element.getNumberOfDegreesOfFreedom();
      int[] redEquations = this.getElementEquations(element);
      IMatrix cnm = element.getCnm();
      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < nDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0 && freeDof[a - 1] && freeDof[b - 1]) {
            kcm.setElement(a - 1, b - 1, kcm.getElement(a - 1, b - 1) - cnm.getElement(i, j));
          }
        }
      }
    }
    // Remember that the transposed matrix is already added
    kcm.write("Cnm Nitsche");
    return kcm;
  }

  /**
   * Returns the incremental form of the C matrix (Nt.(n.C.B)) from Nitsche's
   * method. This matrix is not reduced because the length of Xu is the same
   * length of X for Mesh Free Models with Nitsche Penalty Factor. This method
   * loops over the list of Essential Boundary Elements.
   * 
   * @return The C matrix (Nt.(n.C.B)) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getIncrementalCnm() throws Exception {
    IMatrix kcm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (boundaryElements.hasNext()) {
      Element element = boundaryElements.next();
      int nDOF = element.getNumberOfDegreesOfFreedom();
      int[] redEquations = this.getElementEquations(element);
      IMatrix cnm = element.getIncrementalCnm();
      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < nDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0 && freeDof[a - 1] && freeDof[b - 1]) {
            kcm.setElement(a - 1, b - 1, kcm.getElement(a - 1, b - 1) - cnm.getElement(i, j));
          }
        }
      }
    }
    // Remember that the transposed matrix is already added
    return kcm;
  }

  /**
   * Returns the total form of the C matrix (Nt.(n.C.B)) from Nitsche's method.
   * This matrix is not reduced because the length of Xu is the same length of X
   * for Mesh Free Models with Nitsche Penalty Factor. This method loops over
   * the list of Essential Boundary Elements.
   * 
   * @return The C matrix (Nt.(n.C.B)) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getTotalCnm() throws Exception {
    IMatrix kcm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (boundaryElements.hasNext()) {
      Element element = boundaryElements.next();
      int nDOF = element.getNumberOfDegreesOfFreedom();
      int[] redEquations = this.getElementEquations(element);
      IMatrix cnm = element.getTotalCnm();
      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < nDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0 && freeDof[a - 1] && freeDof[b - 1]) {
            kcm.setElement(a - 1, b - 1, kcm.getElement(a - 1, b - 1) - cnm.getElement(i, j));
          }
        }
      }
    }
    // Remember that the transposed matrix is already added
    return kcm;
  }

  /**
   * Returns the matrix G from Lagrange Multipliers method. This matrix is not
   * reduced because the length of Xu is the same length of X for Mesh Free
   * Models with Lagrange Multipliers. This method loop over the list of
   * Essential Boundary Elements.
   * 
   * @return The matrix G from Lagrange Multipliers method.
   * @throws Exception An exception can be thrown
   */
  protected IMatrix getGlm() throws Exception {
    int femDOF = ((MfreeModel) this.getModel()).getGlobalAnalysisModel().getNumberOfDOF(
        ((MfreeModel) this.getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size());
    int mfDOF = ((MfreeModel) this.getModel()).getGlobalAnalysisModel()
        .getNumberOfDOF(((MfreeModel) this.getModel()).getMfreeNodesList().size());
    IMatrix glm = new IMatrix(mfDOF, femDOF);
    ListIterator<Element> elements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

    while (elements.hasNext()) {
      Element boundaryElement = elements.next();
      int[] redEquations = this.getElementEquations(boundaryElement);
      int[] boundaryElementEquations = this.getFEMElementEquations(boundaryElement);
      int femElementDOF = boundaryElement.getAnalysisModel()
          .getNumberOfDOF(boundaryElement.getShape().getNumberOfNodes());
      int mFreeElementdOF = boundaryElement.getNumberOfDegreesOfFreedom();
      IMatrix g = boundaryElement.getGlm();

      for (int i = 0; i < mFreeElementdOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < femElementDOF; j++) {
          int b = boundaryElementEquations[j] - mfDOF;
          if (a > 0 && b > 0) {
            glm.setElement(a - 1, b - 1, glm.getElement(a - 1, b - 1) - g.getElement(i, j));
          }
        }
      }
    }

    return glm;
  }

  /**
   * Mounts the problem equation's vector Qlm (force vector Qlm from Lagrange
   * Multipliers Method). In Mesh Free Methods this method must loop over
   * Essential Boundary Elements List. This vector must be added to vector R.
   * 
   * @return The force vector Qlm from Lagrange Multipliers Method, to be added
   *         to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getQlm() throws Exception {
    IVector qlm = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getGlobalAnalysisModel().getNumberOfDOF(restElement.getShape().getNumberOfNodes());
      int[] restElementEquations = getFEMElementEquations(restElement);
      IVector q = restElement.getQlm();

      for (int i = 0; i < nDOF; i++) {
        int a = restElementEquations[i];
        if (a > 0) {
          qlm.setElement(a - 1, qlm.getElement(a - 1) + q.getElement(i));
        }
      }
    }
    return (qlm);
  }

  /**
   * Mounts the problem equation's vector Rpm (force vector Rpm from Penalty
   * Method). In Mesh Free Methods this method must loop over Essential Boundary
   * Elements List. This vector must be added to vector R.
   * 
   * @return The force vector Rpm from Penalty Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getRpm() throws Exception {
    IVector rpm = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getNumberOfDegreesOfFreedom();
      int[] redEquations = getElementEquations(restElement);
      IVector r = restElement.getRpm();

      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        if (a > 0) {
          rpm.setElement(a - 1, rpm.getElement(a - 1) + r.getElement(i));
        }
      }
    }
    rpm.scale(((MfreeModel) this.getModel()).getPenaltyParameter());
    return (rpm);
  }

  /**
   * Mounts the problem equation's vector Rcm (force vector Rcm from Nitsche
   * Method). In Mesh Free Methods this method must loop over Essential Boundary
   * Elements List. This vector must be added to vector R.
   * 
   * @return The force vector RNm from Nitsche Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getRNm() throws Exception {
    IVector rN = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getNumberOfDegreesOfFreedom();
      int[] redEquations = getElementEquations(restElement);
      IVector r = restElement.getRNm();

      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        if (a > 0 && freeDof[a - 1]) {
          rN.setElement(a - 1, rN.getElement(a - 1) + r.getElement(i));
        }
      }
    }

    rN.scale(((MfreeModel) this.getModel()).getPenaltyParameter());
    return (rN);
  }

  /**
   * Mounts the problem equation's vector Rcm (force vector Rcm from Nitsche
   * Method). In Mesh Free Methods this method must loop over Essential Boundary
   * Elements List. This vector must be added to vector R.
   * 
   * @return The force vector RNm from Nitsche Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getRNmComplementary() throws Exception {
    IVector rN = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getNumberOfDegreesOfFreedom();
      int[] redEquations = getElementEquations(restElement);
      IVector r = restElement.getRNmComplementary();

      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        if (a > 0 && freeDof[a - 1]) {
          rN.setElement(a - 1, rN.getElement(a - 1) - r.getElement(i));
        }
      }
    }
    return (rN);
  }

  /**
   * Mounts the problem equation's incremental form of the vector Rcm (force
   * vector Rcm from Nitsche Method). In Mesh Free Methods this method must loop
   * over Essential Boundary Elements List. This vector must be added to vector
   * R.
   * 
   * @return The force vector RNm from Nitsche Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getIncrementalRNmComplementary() throws Exception {
    IVector rN = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getNumberOfDegreesOfFreedom();
      int[] redEquations = getElementEquations(restElement);
      IVector r = restElement.getIncrementalRNmComplementary();

      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        if (a > 0 && freeDof[a - 1]) {
          rN.setElement(a - 1, rN.getElement(a - 1) - r.getElement(i));
        }
      }
    }
    return (rN);
  }

  /**
   * Mounts the problem equation's total form of the vector Rcm (force vector
   * Rcm from Nitsche Method). In Mesh Free Methods this method must loop over
   * Essential Boundary Elements List. This vector must be added to vector R.
   * 
   * @return The force vector RNm from Nitsche Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getTotalRNmComplementary() throws Exception {
    IVector rN = new IVector(this.getSizeOfXu());
    ListIterator<Element> restElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();
    boolean[] freeDof = this.getMfreeDof();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getNumberOfDegreesOfFreedom();
      int[] redEquations = getElementEquations(restElement);
      IVector r = restElement.getTotalRNmComplementary();

      for (int i = 0; i < nDOF; i++) {
        int a = redEquations[i];
        if (a > 0 && freeDof[a - 1]) {
          rN.setElement(a - 1, rN.getElement(a - 1) - r.getElement(i));
        }
      }
    }
    return (rN);
  }

  /**
   * @return The size of the Lagrange Multipliers Vector (Lambda).
   */
  public int getSizeOfLambdaVector() {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
      MfreeModel m = (MfreeModel) this.getModel();
      int i = m.getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size();
      int j = m.getGlobalAnalysisModel().getNumberOfDOF(i);
      return j;
    } else {
      return 0;
    }
  }

  /**
   * @return The size of Xu minus Lambda.
   */
  public int getSizeOfXuMinusLambda() {
    return this.getSizeOfXu() - this.getSizeOfLambdaVector();
  }

  /**
   * When using the Lagrange Multiplier Constraint Imposition Method there are
   * two parts of each system's vectors: one part that refers only to physical
   * nodes and other part that refers to non-physical nodes. This method reduces
   * the incoming complete vector (physical + non-physical terms) to a vetor
   * that refers only to physical nodes. Originally writed for the error
   * estimative in physically non-linear problens.
   * 
   * @param v The incoming complete vector (physical + non-physical terms) to be
   *          reduced;
   * @return The part of the vector that refers only to physical nodes.
   */
  public IVector getPhysicalVector(IVector v) {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
      int s = this.getSizeOfXuMinusLambda();
      IVector vP = new IVector(s);
      for (int i = 0; i < s; ++i) {
        vP.setElement(i, v.getElement(i));
      }
      return vP;
      // } else if
      // (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.NITSCHE_METHOD))
      // {
      // int s = this.getSizeOfXu() - this.getNumNitscheDof();
      // System.out.println("Xu-NitscheDof = " + s);
      // IVector vP = new IVector(s);
      // boolean[] freeDof = this.getMfreeDof();
      // int count = 0;
      // for (int i = 0; i < v.getSize(); ++i) {
      // if (freeDof[i]) {
      // vP.setElement(count, v.getElement(i));
      // count++;
      // }
      // }
      // System.out.println("count = " + count);
      // return vP;
    } else {
      return v;
    }
  }

  /**
   * When using the Lagrange Multiplier Constraint Imposition Method there are
   * two parts of each system's vectors: one part that refers only to physical
   * nodes and other part that refers to non-physical nodes. This method reduces
   * the incoming complete vector (physical + non-physical terms) to a vetor
   * that refers only to nom-physical nodes. Originally writed for the error
   * estimative in physically non-linear problens.
   * 
   * @param v The incoming complete vector (physical + non-physical terms) to be
   *          reduced;
   * @return The part of the vector that refers only to nom-physical nodes.
   */
  public IVector getNonPhysicalVector(IVector v) {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
      int j = 0;
      int s = this.getSizeOfLambdaVector();
      int p = this.getSizeOfXuMinusLambda();
      IVector vNP = new IVector(s);
      for (int i = p; i < p + s; ++i) {
        vNP.setElement(j, v.getElement(i));
        ++j;
      }
      return vNP;
    } else {
      return v;
    }
  }

  /**
   * When using the Lagrange Multiplier Constraint Imposition Method there are
   * two parts of each system's vectors: one part that refers only to physical
   * nodes and other part that refers to non-physical nodes. This method sets to
   * zero the non-physical terms (lambdas) of the complete incoming vector.
   * Originally writed for the error estimative in physically non-linear
   * problens.
   * 
   * @param v The incoming complete vector (physical + non-physical terms) to be
   *          modified;
   */
  public void clearNonPhysicalFromPhysicalVector(IVector v) {
    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(MfreeModel.LAGRANGE_MULTIPLIERS)) {
      int s = this.getSizeOfLambdaVector();
      int p = this.getSizeOfXuMinusLambda();
      for (int i = p; i < p + s; ++i) {
        v.setElement(i, 0.0);
      }
    }
  }

  /**
   * 
   * @return The discrete "stiffness" penalty matrix beta Mt.M.
   */
  public IMatrix getCpenalty() {

    IMatrix matM = this.getConstraintMatrix(this.getRestrainedNodes());
    this.setMatrixM(matM);

    IMatrix mtm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    mtm.mulTransposeLeft(matM, matM);
    mtm.scale(((MfreeModel) this.getModel()).getPenaltyParameter());

    // System.out.println(mtm);
    return mtm;
  }

  /**
   * 
   * @param bn the list of restrained nodes.
   * @return M the constraint matrix.
   */
  public IMatrix getConstraintMatrix(ArrayList<MfreeNode> bn) {
    IMatrix matM = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());

    for (int i = 0; i < bn.size(); i++) {
      MfreeNode node = bn.get(i);
      for (int k = 0; k < node.getNumberOfDegreesOfFreedom(); k++) {
        if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k)) {
          // System.out.print("node " + node.getLabel());
          int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(k);
          // System.out.print("(" + row + ") x columns: ");
          ArrayList<MfreeNode> sd = node.getSupportDomain();
          IMatrix phi = (IMatrix) node.getShapeFunctions();
          for (int j = 0; j < sd.size(); j++) {
            MfreeNode dn = sd.get(j);
            int column = dn.getNodeValues(Node.EQUATIONS).getIntPointValue(k);
            // System.out.print(dn.getLabel() + "(" + column + ") / ");
            matM.setElement(row - 1, column - 1, phi.getElement(0, j));
            // matM.setElement(row - 1, column - 1, (matM.getElement(row - 1,
            // column - 1) + phi.getElement(0, j)));
          }
          // System.out.println();
        }
      }
    }
    return matM;
  }

  /**
   * Lookup within the mesh free nodes those attached to boundary line
   * restraints.
   */
  protected void lookupNodeWithRestraints() {

    ListIterator<Element> boundaryElements = ((MfreeModel) getModel())
        .getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).listIterator();

    // A list with nodes attached to boundary line elements
    TreeSet<MfreeNode> bNodes = new TreeSet<MfreeNode>();

    // Go through the list of boundary line restraints
    while (boundaryElements.hasNext()) {
      Element e = boundaryElements.next();
      // Busca incidencia do elemento (neste caso, dois nos, que ainda nao estao
      // associados aos nos do modelo)
      ArrayList<ElementNode> incid = e.getIncidence();
      MfreeNode en;
      int nNodes = incid.size();
      for (int i = 0; i < nNodes; i++) { // Etapa A
        en = incid.get(i).getMfreeNode();
        // Cria uma copia do no da lista para evitar que alteracoes
        // (temporarias) neste passo afetem os dados do modelo
        // TODO NOTA: Quando os vertices do elemento de linha nao coincidem,
        // talvez possamos usar os nos
        // do dominio de suporte deste elemento de linha e aplicar as condicoes
        // de contornos nestes.
        // A pensar como seria este o caso.
        MfreeNode bn = (MfreeNode) (((MfreeModel) getModel()).getMfreeNode(en.getX(), en.getY())).clone();
        // Assumindo que foi encontrado um no do elemento de restricao
        // coincidente com um no do modelo
        // Copiar as restricoes do no de restricao para setar o no da lista
        BooleanPointValues bpv = new BooleanPointValues();
        DoublePointValues dpv = new DoublePointValues();
        for (int j = 0; j < en.getNumberOfDegreesOfFreedom(); j++) {
          bpv.addPointValue(en.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(j));
          dpv.addPointValue(en.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue().get(j));
        }
        bn.setNodeValues(Node.RESTRAINTS, bpv);
        bn.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
        // Adiciona uma copia do no da lista para evitar
        bNodes.add(bn);
      }
    }

    // Transfere TreeSet para ArrayList
    // Debug mostra a lista formada
    ArrayList<MfreeNode> dn = new ArrayList<MfreeNode>(bNodes.size());
    Iterator<MfreeNode> nodeIterator = bNodes.iterator();
    while (nodeIterator.hasNext()) {
      MfreeNode node = nodeIterator.next();
      // System.out.println(node.getLabel() + " " +
      // node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(0) + " "
      // + node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue().get(1));
      // System.out.println(node.getLabel() + " " +
      // node.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0) + " " +
      // node.getNodeValues(Node.EQUATIONS).getIntPointValue().get(1));
      // System.out.println(node.getLabel() + " " +
      // node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue().get(0)
      // + " " +
      // node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue().get(1));
      dn.add(node);
    }
    this.setRestrainedNodes(dn);
  }

  /**
   * Sets the mesh free equations flags.
   */
  protected void setMfreeEquations() {
    ArrayList<MfreeNode> bn = this.getRestrainedNodes();
    boolean[] freeDof = new boolean[this.getSizeOfXu()];
    int count = 0;
    // Init
    for (int i = 0; i < freeDof.length; i++) {
      freeDof[i] = true;
    }

    for (int i = 0; i < bn.size(); i++) {
      MfreeNode node = bn.get(i);
      for (int k = 0; k < node.getNumberOfDegreesOfFreedom(); k++) {
        if (!node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k)) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(k);
          freeDof[a - 1] = false;
          count++;
        }
      }
    }
    this.setMfreeDof(freeDof);
    this.setNumNitscheDof(count);
  }

  /**
   * Resets the nodes restraints at the boundaries.
   */
  protected void resetNodeRestraints() {
    ArrayList<MfreeNode> bn = this.getRestrainedNodes();
    for (int i = 0; i < bn.size(); i++) {
      MfreeNode node = bn.get(i);
      // Reset node restraints
      BooleanPointValues bpv = new BooleanPointValues();
      DoublePointValues dpv = new DoublePointValues();
      for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
        bpv.addPointValue(false);
        dpv.addPointValue(0);
      }
      node.setNodeValues(Node.RESTRAINTS, bpv);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    }
  }

  /**
   * @return the matrix M
   */
  public IMatrix getMatrixM() {
    return this.matrixM;
  }

  /**
   * @param matM the matrix M to set
   */
  public void setMatrixM(IMatrix matM) {
    this.matrixM = matM;
  }

  /**
   * @return the restrainedNodes
   */
  public ArrayList<MfreeNode> getRestrainedNodes() {
    return this.restrainedNodes;
  }

  /**
   * @param restrainedNodes the restrainedNodes to set
   */
  public void setRestrainedNodes(ArrayList<MfreeNode> restrainedNodes) {
    this.restrainedNodes = restrainedNodes;
  }

  /**
   * @return the mfreeDof
   */
  public boolean[] getMfreeDof() {
    return this.mfFreeDof;
  }

  /**
   * @param mfreeDof the mfreeDof to set
   */
  public void setMfreeDof(boolean[] mfreeDof) {
    this.mfFreeDof = mfreeDof;
  }

  /**
   * @return the numNitscheDof
   */
  public int getNumNitscheDof() {
    return numNitscheDof;
  }

  /**
   * @param numNitscheDof the numNitscheDof to set
   */
  public void setNumNitscheDof(int numNitscheDof) {
    this.numNitscheDof = numNitscheDof;
  }
}
