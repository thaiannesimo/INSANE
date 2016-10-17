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
import br.ufmg.dees.insane.util.linearalgebra.FlameMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Iterator;
import java.util.ListIterator;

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

public class MfreeAssemblerFlameMatrix extends MfreeAssembler {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = ((MfreeModel) getModel()).getMfreeElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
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
      // System.out.printf("\nAutovalor de CUU(%6d x %6d) took %d ms na
      // libFlame\n", kr.getNumRow(), kr.getNumRow(), (endTime - startTime));
      kr.add(this.getCpn());
      kr.add(this.getCnm());
      System.out.println("kr (Nitsche) condition number = " + kr.cond2norm());
    }

    return kr;
  }

  /** {@inheritDoc} */
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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

  /**
   * Returns the incremental form of the C matrix (Nt.(n.C.B)) from Nitsche's
   * method. This matrix is not reduced because the length of Xu is the same
   * length of X for Mesh Free Models with Nitsche Penalty Factor. This method
   * loops over the list of Essential Boundary Elements.
   * 
   * @return The C matrix (Nt.(n.C.B)) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  @Override
  protected IMatrix getIncrementalCnm() throws Exception {
    IMatrix kcm = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
  @Override
  protected IMatrix getTotalCnm() throws Exception {
    IMatrix kcm = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
   * Returns the C matrix (beta Nt.N) from Nitsche's method. This matrix is not
   * reduced because the length of Xu is the same length of X for Mesh Free
   * Models with Nitsche Penalty Factor. This method loops over the list of
   * Essential Boundary Elements.
   * 
   * @return The C matrix (beta Nt.N) from Nitsche's method.
   * @throws Exception An exception can be thrown
   */
  @Override
  protected IMatrix getCpn() throws Exception {
    double penaltyFactor = ((MfreeModel) this.getModel()).getPenaltyParameter();

    IMatrix kpn = new FlameMatrix(this.getSizeOfXu(), this.getSizeOfXu());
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
    return kpn;
  }
}