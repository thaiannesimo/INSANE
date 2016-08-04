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
import br.ufmg.dees.insane.model.femmodel.element.HexahedralCell;
import br.ufmg.dees.insane.model.femmodel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femmodel.element.TriangularCell;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudMfreeCell;
import br.ufmg.dees.insane.model.hpcloudmodel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpBarCell;
import br.ufmg.dees.insane.model.hpcloudmodel.hpquadrilateralcell.HpQuadrilateralCell;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreemodel.shape.MfreeShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map;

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
 * | Rp | | Np + Ep | Np = vetor de for�as prescricas aplicadas diretamente
 * nos n�s; Ep = vetor de for�as prescritas nodais equivalentes a carga de
 * corpo |--- | = | ------ | |Qlm | | Nu + Eu | Nu e Eu = vetor de for�as
 * inc�gntas an�logas �s anteriores <br>
 *
 * @author Hudson C. Reis Pereira, Fel�cio B. Barros
 * @since 2014
 */
public class HpCloudAssembler extends MfreeAssembler {

  // /** The FemModel of this Assembler. */
  // private FemModel femmodel;

  private IMatrix cuuEnergyStrain = null;

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public void numberEquations() {
    initEquations();
    Node node;
    // ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    Iterator<Node> nodes = ((HpCloudModel) getModel()).getNodesList().iterator();
    int contador1 = 0;
    int contador2 = 0;
    int contador3 = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      // int enrichDOF = node.getNumberOfEnrichedDOF();

      int numberDOF = node.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < numberDOF; i++) {
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS)
            || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
          contador1++;
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          contador2++;
        }
        this.setSizeOfX(this.getSizeOfX() + 1);
        contador3++;
      }
    }
    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Node boundaryNode;
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
          this.setSizeOfXu(this.getSizeOfXu() + 1);
          contador1++;
          boundaryNode.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
          this.setSizeOfX(this.getSizeOfX() + 1);
          contador3++;
        }
      }
    }
  }

  /** {@inheritDoc} */
  public void initEquations() {
    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    Node node;
    // ListIterator<Node> nodes = femmodel.getNodesList().listIterator();
    Iterator<Node> nodes = ((HpCloudModel) getModel()).getNodesList().iterator();
    while (nodes.hasNext()) {
      IntPointValues ipv = new IntPointValues();
      node = nodes.next();
      // int enrichNumberDOF = node.getNumberOfEnrichedDOF();
      int numberDOF = node.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < numberDOF; i++) {
        ipv.addPointValue(0);
      }
      node.setNodeValues(Node.EQUATIONS, ipv);
    }

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Node boundaryNode;
      // Iterator<MfreeNode> boundaryNodes = ((HpCloudModel)
      // getModel()).getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
      while (boundaryNodes.hasNext()) {
        IntPointValues ipv = new IntPointValues();
        boundaryNode = boundaryNodes.next();
        int boundNodeDOF = boundaryNode.getNumberOfDegreesOfFreedom();
        // int boundNodeDOF = boundaryNode.getNumberOfEnrichedDOF();
        for (int i = 0; i < boundNodeDOF; i++) {
          ipv.addPointValue(0);
        }
        boundaryNode.setNodeValues(Node.EQUATIONS, ipv);
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  public void initLoading() {
    Iterator<MfreeNode> iterator = ((HpCloudModel) this.getModel()).getMfreeNodesList().iterator();
    // Iterator<Node> iterator = this.getModel().getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      int nDOF = node.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < nDOF; i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }

    Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) this.getModel())
        .getMfreeBoundaryNodesList(MfreeModel.NATURAL_BOUNDARIES).iterator();
    while (boundaryNodes.hasNext()) {
      Node boundaryNode = boundaryNodes.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      boundaryNode.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }
    boundaryNodes = ((HpCloudModel) this.getModel())
        .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).iterator();
    while (boundaryNodes.hasNext()) {
      Node boundaryNode = boundaryNodes.next();
      DoublePointValues dualVar = new DoublePointValues();
      int boudaryNumberDOF = boundaryNode.getNumberOfDegreesOfFreedom();
      for (int i = 0; i < boudaryNumberDOF; i++) {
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
        elmNode.getElementNodeValues()
            .remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE);
      }
    }
  }

  /** {@inheritDoc} */
  protected int[] getElementEquations(Element e) {
    // private int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    // If Element is a cell, loop over element's support domain.
    // Otherwise, loop over element's incidence.
    if (e instanceof HpCloudMfreeCell || e instanceof HpQuadrilateralCell
        || e instanceof HexahedralCell || e instanceof HpBarCell || e instanceof TriangularCell
        || e instanceof NodalIntegrationCell || e instanceof HpCloudNodalIntegrationCell) {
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

  /** {@inheritDoc} */
  public void assignInitialState() {

    Iterator<MfreeNode> iteratorNode = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
    // Iterator<Node> iteratorNode = this.getModel().getNodesList().iterator();
    while (iteratorNode.hasNext()) {
      Node node = iteratorNode.next();
      node.assignInitialState();
    }

    Iterator<MfreeNode> iteratorBoundaryNode = ((HpCloudModel) getModel())
        .getMfreeBoundaryNodesList(HpCloudModel.NATURAL_BOUNDARIES).iterator();
    while (iteratorBoundaryNode.hasNext()) {
      Node boundaryNode = iteratorBoundaryNode.next();
      boundaryNode.assignInitialState();
    }
    iteratorBoundaryNode = ((HpCloudModel) getModel())
        .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
    while (iteratorBoundaryNode.hasNext()) {
      Node boundaryNode = iteratorBoundaryNode.next();
      boundaryNode.assignInitialState();
    }

    Iterator<Element> iteratorCell = ((HpCloudModel) getModel()).getMfreeElementsList().iterator();
    while (iteratorCell.hasNext()) {
      Element cell = iteratorCell.next();
      cell.assignInitialState();
    }

    Iterator<Element> iteratorBoundaryCell = ((HpCloudModel) getModel())
        .getMfreeBoundaryElementsList(HpCloudModel.NATURAL_BOUNDARIES).iterator();
    while (iteratorBoundaryCell.hasNext()) {
      Element boundaryCell = iteratorBoundaryCell.next();
      boundaryCell.assignInitialState();
    }
    iteratorBoundaryCell = ((HpCloudModel) getModel())
        .getMfreeBoundaryElementsList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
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

  /** {@inheritDoc} */
  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    // alteração debora 31/08/2015
    // ListIterator<Element> elements = ((HpCloudModel)
    // getModel()).getMfreeElementsList().listIterator();
    ListIterator<Element> elements = getModel().getElementsList().listIterator();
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
      ListIterator<Element> boundaryElements = ((HpCloudModel) getModel())
          .getMfreeBoundaryElementsList(HpCloudModel.NATURAL_BOUNDARIES).listIterator();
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getCpu() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, this.getSizeOfXu());
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
      ListIterator<Element> elements = ((HpCloudModel) getModel()).getMfreeElementsList()
          .listIterator();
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getCup() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(this.getSizeOfXu(), 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
      ListIterator<Element> elements = ((HpCloudModel) getModel()).getMfreeElementsList()
          .listIterator();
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getCpp() throws Exception {
    if (this.getSizeOfXp() == 0) {
      IMatrix k0 = new IMatrix(1, 1);
      k0.setZero();
      return k0;
    } else {
      IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
      ListIterator<Element> elements = ((HpCloudModel) getModel()).getMfreeElementsList()
          .listIterator();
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
              k.setElement((-a) - 1, (-b) - 1,
                  k.getElement((-a) - 1, (-b) - 1) + c.getElement(i, j));
            }
          }
        }
        // }
      }
      return (k);
    }
  }

  /** {@inheritDoc} */
  @Override
  public void setXp() {
    if (this.getSizeOfXp() != 0) {
      Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
      while (nodes.hasNext()) {
        MfreeNode node = nodes.next();
        if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)
            && node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            double value = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i)
                + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
            ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).setPointValueAsDouble(i,
                value);
          }
        }
      }
    }
  }

  /** {@inheritDoc} */
  @Override
  public IVector getXp() {
    IVector pdv;
    if (this.getSizeOfXp() == 0) {
      pdv = new IVector(1);
      pdv.setElement(0, 0);
    } else {
      pdv = new IVector(this.getSizeOfXp());
      MfreeNode node;
      ListIterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList()
          .listIterator();
      while (nodes.hasNext()) {
        node = nodes.next();
        // Storing nodes' equivalent DualVariable vector to model's prescribed X
        // vector
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (a < 0) {
            if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
              pdv.setElement(-a - 1,
                  node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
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
   * Mounts the problem equation's vector Rpm (force vector Rpm from Penalty
   * Method). In Mesh Free Methods this method must loop over Essential Boundary
   * Elements List. This vector must be added to vector R.
   * 
   * @return The force vector Rpm from Penalty Method, to be added to R.
   * @throws Exception An exception can be trown.
   */
  public IVector getRpm() throws Exception {
    IVector rpm = new IVector(this.getSizeOfXu());
    rpm.zero();
    ListIterator<Element> restElements = ((HpCloudModel) getModel())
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
    return (rpm);
  }

  /**
   * @param xu IVector
   */
  public void setXu1(IVector xu) {
    // IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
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
          node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else {
          // node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
          // 0.0);
          // node.getNodeValues(MfreeNode.MLS_PARAMETERS).setPointValueAsDouble(i,
          // 0.0);
          node.getNodeValues(Node.DERIVED_STATE_VARIABLE).setPointValueAsDouble(i, 0.0);
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode restNode;
      Iterator<MfreeNode> restNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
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
   * @param xu IVector
   */
  public void setXu2(IVector xu) {

    // IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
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

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode restNode;
      Iterator<MfreeNode> restNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
      while (restNodes.hasNext()) {
        restNode = restNodes.next();
        for (int i = 0; i < restNode.getNumberOfDegreesOfFreedom(); i++) {
          restNode.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(restNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  /** {@inheritDoc} */
  public void setXu(IVector xu) {
    IVector u = this.getXuFromMLS(xu);
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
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

      if (this.getModel().getIntegrationScheme().equals(Model.SCNI)) {
        // IMatrix strains =
        // node.getNodalIntegrationCell().getNodalPointInternalVariables();
        IMatrix strains = ((NodalIntegrationCell) node.getNodalIntegrationCell())
            .getNodalPointInternalVariables();
        IMatrix stresses = null;
        try {
          stresses = node.getNodalIntegrationCell().getNodalPointDualInternalVariables();
        } catch (Exception e) {
          e.printStackTrace();
        }
        for (int i = 0; i < node.getNodalIntegrationCell().getAnalysisModel()
            .getNumberOfInternalVariables(); ++i) {
          node.getNodeValues(MfreeNode.MFREE_NODAL_STRAINS).setPointValueAsDouble(i,
              strains.getElement(i, 0));
        }
        for (int i = 0; i < node.getNodalIntegrationCell().getAnalysisModel()
            .getNumberOfDualInternalVariables(); ++i) {
          node.getNodeValues(MfreeNode.MFREE_NODAL_STRESSES).setPointValueAsDouble(i,
              stresses.getElement(i, 0));
        }
      }

    }
    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      MfreeNode boundaryNode;
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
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

  /** {@inheritDoc} */
  public IVector getXuFromMLS(IVector xu) {
    // int equacoesContorno = xu.getSize() - Math.abs(this.getSizeOfXu() -
    // ((HpCloudModel)
    // getModel()).getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).size()
    // * this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1));
    // int dominion = this.getModel().getGlobalAnalysisModel().getDominion();
    // int numberNodes = this.getModel().getNumberOfNodes();
    // int problemDimension =
    // (this.getModel().getGlobalAnalysisModel().getNumberOfDOF(numberNodes) /
    // numberNodes);
    IVector mlsDisplacement = new IVector(xu.getSize());
    mlsDisplacement.zero();
    MfreeNode node;
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
    MfreeShape mfShape = ((HpCloudModel) this.getModel()).getMfreeShape();
    // IVector mlsDisplace = new IVector(problemDimension * numberNodes +
    // equacoesContorno);
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.getNumberOfDegreesOfFreedom() == 0) {
        System.out.println(
            " *** Node: " + node.getLabel() + " " + node.getDofLables().getStringPointValue(0)
                + ", " + node.getDofLables().getStringPointValue(1) + " [nDOF = "
                + node.getNumberOfDegreesOfFreedom() + "]");
      }
      Element couplingElement = node.getConnectedElement();
      IMatrix aux = null;
      if (node.getShapeFunctions() != null) {
        aux = node.getShapeFunctions();
      } else {
        aux = mfShape.getShapeFunction(node.getPoint(), node.getSupportDomain(), couplingElement);
        node.setShapeFunctions(aux);
      }

      // N�o � poss�vel enrquecer as dire��es do n�, apenas o n�
      // como um todo
      int originalDOFs = node.getDofLables().getSize();
      // int multiplicador = node.getNumberOfDegreesOfFreedom() / originalDOFs;

      // IVector phi = new IVector(aux.getNumCol());
      IMatrix phi = new IMatrix(originalDOFs, aux.getNumCol()); // 12/01/2015
      IMatrix identity = new IMatrix(originalDOFs, originalDOFs);
      IVector unitary = new IVector(originalDOFs);
      identity.setIdentity();

      for (int i = 0; i < originalDOFs; i++) {
        unitary.setElement(i, 1.00000000000E00);
      }

      // aux.getRow(0, phi);
      aux.copySubMatrix(0, 0, originalDOFs, aux.getNumCol(), 0, 0, phi); // 11/01/2015
      // Matriz de par�metros de deslocamentos
      // IMatrix xuDOF = new IMatrix(originalDOFs, multiplicador *
      // node.getSupportDomain().size()); // 14/01/2015
      IMatrix xuDOF = new IMatrix(originalDOFs, aux.getNumCol()); // 14/01/2015
      // IVector xuDOF = new IVector(2 * phi.getSize());
      IVector dFEM = new IVector(originalDOFs);
      IVector x = new IVector(originalDOFs);
      /////////////////////////////////////
      // IMatrix matrixPhi = new IMatrix(problemDimension, 2 * phi.getSize());
      // IVector desloc1 = new IVector(2 * phi.getSize());
      // matrixPhi.setZero();
      // for (int i = 0; i < phi.getSize(); i++) {
      // //for (int j = 0; j < dominion; j++) {
      // if (problemDimension == 1) {
      // matrixPhi.setElement(0, (2 * i), phi.getElement(i));
      // //matrixPhi.setElement(1, ((2 * i) + 1), phi.getElement(i));
      // } else if (problemDimension == 2) {
      // matrixPhi.setElement(0, (2 * i), phi.getElement(i));
      // matrixPhi.setElement(1, ((2 * i) + 1), phi.getElement(i));
      // } else if (problemDimension == 3) {
      // matrixPhi.setElement(0, (2 * i), phi.getElement(i));
      // matrixPhi.setElement(1, ((2 * i) + 1), phi.getElement(i));
      // matrixPhi.setElement(2, ((2 * i) + 2), phi.getElement(i));
      // }
      // }
      // for (int i = 0; i < desloc1.getSize(); i++) {
      // numEq = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
      // //numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
      // if (numEq > 0) {
      // xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
      // } else {
      // xuDOF.setElement(i, countNodes, 0.0);
      // }
      // }
      // ArrayList<StringPointValues> nodalDOFlabels =
      ///////////////////////////////////// this.getModel().getGlobalAnalysisModel().getDOFLabels(node.getSupportDomain().size());
      // StringPointValues newDOFs = new StringPointValues();
      Iterator<MfreeNode> sdNodes = node.getSupportDomain().iterator();

      // ArrayList<Double> xuTestDOF = new ArrayList<Double>();

      MfreeNode suppNode;

      int countNodes = 0;
      int numEq = 0;
      while (sdNodes.hasNext()) {
        // newDOFs = nodalDOFlabels.get(countNodes);
        // int originalDOFs = newDOFs.getSize();
        suppNode = sdNodes.next();
        // int nodalDOF = suppNode.getNumberOfDegreesOfFreedom();
        // int iiiii = suppNode.getDofLables().getSize();
        int countIndex = 0;
        int realNodeDOF = suppNode.getNumberOfDegreesOfFreedom();
        // int nodeDOF = node.getNumberOfDegreesOfFreedom();
        for (int j = 0; j < realNodeDOF / originalDOFs; j++) {
          for (int i = 0; i < originalDOFs; i++) {
            numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(countIndex);
            if (numEq > 0) {
              xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
              countIndex++;
            } else {
              xuDOF.setElement(i, countNodes, 0.0);
              countIndex++;
            }
          }
          countNodes++;
        }
      }
      // while (sdNodes.hasNext()) {
      // MfreeNode suppNode = sdNodes.next();
      // for (int i = 0; i < suppNode.getNumberOfDegreesOfFreedom(); i++) {
      // numEq = suppNode.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
      // if (numEq > 0) {
      // xuDOF.setElement(i, countNodes, xu.getElement(numEq - 1));
      // } else {
      // xuDOF.setElement(i, countNodes, 0.0);
      // }
      // }
      // countNodes++;
      // }

      // xuDOF.mul(phi);
      IMatrix xuDofPhi = new IMatrix(originalDOFs, originalDOFs);
      IMatrix displMatrix = new IMatrix(originalDOFs, originalDOFs);
      IVector d = new IVector(originalDOFs);

      phi.transpose();
      xuDofPhi.mul(xuDOF, phi);
      displMatrix.mul(xuDofPhi, identity);
      displMatrix.setPrincipalDiagonal();
      d.mul(displMatrix, unitary);
      // d.mul(xuDOF, phi);

      if (couplingElement != null) {
        double[] naturalCoords = couplingElement.getNaturalCoords(node.getPoint()).getCoords();
        IMatrix cartesianNodalCoordsMatrix = couplingElement.getLocalCartesianNodalCoordsMatrix();
        IVector femShapeFunction = couplingElement.getShape().getShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix femDOF = new IMatrix(node.getNumberOfDegreesOfFreedom(),
            femShapeFunction.getSize());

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

      for (int i = 0; i < originalDOFs; i++) {
        int numEquation = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (numEquation > 0) {
          mlsDisplacement.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
              x.getElement(i));
          // mlsDisplace.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
          // - 1, x.getElement(i));
          // count++;
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      int boundaryEquations = Math.abs(this.getSizeOfXu()
          - ((HpCloudModel) getModel()).getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES)
              .size() * this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1));
      for (int i = boundaryEquations; i < getSizeOfXu(); i++) {
        // for (int i = boundaryEquations; i < getSizeOfXu(); i++) {
        // mlsDisplace.setElement(mlsDisplace.getSize() - equacoesContorno + i -
        // boundaryEquations + 1, xu.getElement(i));
        mlsDisplacement.setElement(i, xu.getElement(i));
        // count++;
      }
    }
    return mlsDisplacement;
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
    qlm.zero();
    ListIterator<Element> restElements = ((HpCloudModel) getModel())
        .getMfreeBoundaryElementsList(HpCloudModel.ESSENTIAL_BOUNDARIES).listIterator();

    while (restElements.hasNext()) {
      Element restElement = restElements.next();
      int nDOF = restElement.getGlobalAnalysisModel()
          .getNumberOfDOF(restElement.getShape().getNumberOfNodes());
      int[] restElementEquations = getFEMElementEquations(restElement);
      IVector q = restElement.getQlm();

      // teste
      // Iterator<MfreeNode> dgNodes = degsd.iterator();
      // ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
      // int index1 = 0;
      // int index2 = 0;
      // while (dgNodes.hasNext()) {
      // MfreeNode mfreeNode = dgNodes.next();
      // index1 = lookup(mfreeNode.getLabel(), sd);
      // int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
      // for (int i = 0; i < numberDOFPerNode; i++) {
      // //degenEqDof.add(0);
      // degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i));
      // //degenEqDof.add(cellEq.get(index1).getIntPointValue(i)); //=
      // cellEq.get(index1).getIntPointValue(i);
      // index2++;
      // }
      // }
      // //teste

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
    int[] equations = new int[e.getGlobalAnalysisModel()
        .getNumberOfDOF(e.getShape().getNumberOfNodes())];
    int i = 0;

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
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

  /** {@inheritDoc} */
  // @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    // ListIterator<Element> elements =
    // getModel().getElementsList().listIterator();
    ListIterator<Element> elements = ((HpCloudModel) getModel()).getMfreeElementsList()
        .listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      // TODO Later, change the create a list of "boundary conditions element"
      // if (element instanceof QuadrilateralCell) {
      int[] redEquations = null;
      if (element instanceof HpCloudNodalIntegrationCell) { // 04/03/2015
        redEquations = this.getElementEquations(element);
      } else {
        redEquations = this.getElementEquations(element.getParametricElm());
      }
      IMatrix c = element.getC();
      // Adding cells' stiffness matrix to model's stiffness matrix
      int elementDOF = 0;
      if (element instanceof HpCloudNodalIntegrationCell) { // 04/02/2015
        elementDOF = element.getNumberOfDegreesOfFreedom();
      } else {
        elementDOF = element.getParametricElm().getNumberOfDegreesOfFreedom();
      }
      for (int i = 0; i < elementDOF; i++) {
        int a = redEquations[i];
        for (int j = 0; j < elementDOF; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
      // }
    }

    // IMatrix krFem = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    // krFem.setZero();

    // elements = getModel().getElementsList().listIterator();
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

    // get the system environment variables
    Map<String, String> envMap = System.getenv();
    boolean debug = false;
    if (envMap.get("INSANE_DEBUG") != null
        && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
      debug = true;
    }
    if (debug) {
      System.out.println("Assembler *** FINAL stiffness matrix ***");
      for (int i = 0; i < this.getSizeOfXu(); i++) {
        System.out.format("%2d:", (i + 1));
        for (int j = 0; j < this.getSizeOfXu(); j++) {
          System.out.format("%10.0f  ", kr.getElement(i, j));
        }
        System.out.println();
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    // ListIterator<MfreeNode> nodes =
    // getModel().getMfreeNodesList().listIterator();
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
    while (nodes.hasNext()) {
      MfreeNode node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        int mFreeNodeDof = node.getNumberOfDegreesOfFreedom();
        for (int i = 0; i < mFreeNodeDof; i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1)
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    this.setCuuEnergyStrain(kr);
    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      ///////////////////////////////////////
      // inicioteste
      Iterator<MfreeNode> mFreeNodeArrayList = ((HpCloudModel) getModel()).getMfreeNodesList()
          .iterator();

      int sizeK = 0;
      while (mFreeNodeArrayList.hasNext()) {
        MfreeNode mfreeNodeIterDegeneration = mFreeNodeArrayList.next();
        sizeK += mfreeNodeIterDegeneration.getNumberOfDegreesOfFreedom();

      }
      // fim teste
      ////////////////////
      // int kSize =
      // this.getModel().getGlobalAnalysisModel().getNumberOfDOF(this.getModel().getNumberOfNodes());
      IMatrix glm = this.getGlm();
      kr.add(glm, 0, sizeK);
      kr.add(glm.transpose3(), sizeK, 0);

      // modif - d�bora 13/08/2015 - para ver a matriz k completa ap�s
      // acr�scimo das linhas e colunas da matriz G
      debug = true;
      if (envMap.get("INSANE_DEBUG") != null
          && envMap.get("INSANE_DEBUG").toLowerCase().equals("true")) {
        debug = true;
      }
      if (debug) {
        System.out.println("Assembler *** FINAL stiffness matrix ***");
        for (int i = 0; i < this.getSizeOfXu(); i++) {
          System.out.format("%2d:", (i + 1));
          for (int j = 0; j < this.getSizeOfXu(); j++) {
            System.out.format("%10.0f  ", kr.getElement(i, j));
          }
          System.out.println();
        }
      }

    } else if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.PENALTY_METHOD)) {
      kr.add(this.getCpm());
    }
    return kr;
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
    int femDOF = ((HpCloudModel) this.getModel()).getGlobalAnalysisModel()
        .getNumberOfDOF(((HpCloudModel) this.getModel())
            .getMfreeBoundaryNodesList(MfreeModel.ESSENTIAL_BOUNDARIES).size());
    //////////////////////////
    // inicio teste
    Iterator<MfreeNode> mFreeNodeArrayList = ((HpCloudModel) getModel()).getMfreeNodesList()
        .iterator();
    int mFreeDofTotalElement = 0;
    while (mFreeNodeArrayList.hasNext()) {
      MfreeNode mfreeNodeIterDegeneration = mFreeNodeArrayList.next();
      mFreeDofTotalElement += mfreeNodeIterDegeneration.getNumberOfDegreesOfFreedom();
    }
    // fim teste
    //////////////////////////
    // int mfDOF = ((HpCloudModel)
    // this.getModel()).getGlobalAnalysisModel().getNumberOfDOF(((HpCloudModel)
    // this.getModel()).getMfreeNodesList().size());
    IMatrix glm = new IMatrix(mFreeDofTotalElement, femDOF);
    ListIterator<Element> elements = ((HpCloudModel) getModel())
        .getMfreeBoundaryElementsList(HpCloudModel.ESSENTIAL_BOUNDARIES).listIterator();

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
          int b = boundaryElementEquations[j] - mFreeDofTotalElement;
          if (a > 0 && b > 0) {
            glm.setElement(a - 1, b - 1, glm.getElement(a - 1, b - 1) - g.getElement(i, j));
          }
        }
      }
    }

    return glm;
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
    double penaltyFactor = ((HpCloudModel) this.getModel()).getPenaltyParameter();
    IMatrix kpm = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> boundaryElements = ((HpCloudModel) getModel())
        .getMfreeBoundaryElementsList(HpCloudModel.ESSENTIAL_BOUNDARIES).listIterator();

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
    return kpm;
  }

  /** {@inheritDoc} */

  public IVector getXu() {
    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            aux.setElement(j, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
            j++;
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
      MfreeNode boundaryNode;
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        if (boundaryNode.nodeValuesContainsKey(MfreeNode.STATE_VARIABLE)) {
          for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
            aux.setElement(j,
                boundaryNode.getNodeValues(MfreeNode.STATE_VARIABLE).getDoublePointValue(i));
            j++;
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
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
    MfreeNode node;
    int j = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            aux.setElement(j, node.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
            j++;
          }
        }
      }
    }

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
          .getMfreeBoundaryNodesList(HpCloudModel.ESSENTIAL_BOUNDARIES).iterator();
      MfreeNode boundaryNode;
      while (boundaryNodes.hasNext()) {
        boundaryNode = boundaryNodes.next();
        if (boundaryNode.nodeValuesContainsKey(MfreeNode.MLS_PARAMETERS)) {
          for (int i = 0; i < boundaryNode.getNumberOfDegreesOfFreedom(); i++) {
            aux.setElement(j,
                boundaryNode.getNodeValues(MfreeNode.MLS_PARAMETERS).getDoublePointValue(i));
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
    Iterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().iterator();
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

    if (this.getModel().getConstraintImpositionMethod()
        .equalsIgnoreCase(Model.LAGRANGE_MULTIPLIERS)) {
      Iterator<MfreeNode> boundaryNodes = ((HpCloudModel) getModel())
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

  /** {@inheritDoc} */
  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getSizeOfXu());
    MfreeNode node;

    ListIterator<MfreeNode> nodes = ((HpCloudModel) getModel()).getMfreeNodesList().listIterator();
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

  /**
   * Get the Cuu without the influence of Lagrange multiplier ou penalty factor.
   * 
   * @return Cuu for energy strain calculus
   */
  public IMatrix getCuuEnergyStrain() {
    return cuuEnergyStrain;
  }

  /**
   * Sets the Cuu without the influence of Lagrange multiplier ou penalty
   * factor.
   * 
   * @param cuuEnergyStrain cuu without the influence of Lagrange multiplier ou
   *          penalty factor
   */
  public void setCuuEnergyStrain(IMatrix cuuEnergyStrain) {
    this.cuuEnergyStrain = cuuEnergyStrain;
  }

  /** {@inheritDoc} */
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = ((((HpCloudModel) this.getModel()).getMfreeElementsList()))
        .listIterator();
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

}
