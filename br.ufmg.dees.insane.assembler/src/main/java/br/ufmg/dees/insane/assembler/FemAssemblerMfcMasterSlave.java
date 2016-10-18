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

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class that extends the FemAssembler class, in order to introduce the
 * possibility of Multi Freedom Constraints with the master-slave method.
 * Limitations:
 * <ul>
 * <li>The method is here limited to linear and homogenoeous constraints of the
 * kind U2x=U4x, U3y=U10y etc.;
 * <li>No external restraint is assigned to the slave dofs;
 * <li>Works only (at the moment) for quasi-static analisys, where only the
 * matrix C is assembled
 * </ul>
 * 
 * The vector X of nodal values is decomposed as U = (Uc Um Us Up), where Uc are
 * unconstrained dofs, Um master dofs, Us slave dofs, and Up constrained
 * (prescribed) dofs, with the following expression for the system equation<br>
 * <br>
 * | Kcc Kcm Kcs Kcp | |Uc| |Fc| <br>
 * | Kmc Kmm Kms Kmp | |Um| = |Fm| <br>
 * | Ksc Ksm Kss Ksp | |Us| |Fs| <br>
 * | Kpc Kpm Kps Kpp | |Up| |Fu| <br>
 * 
 * Eliminating the slave dofs, the system is expressed as <br>
 * <br>
 * |Kuu Kup | |Uu| = |Fp|<br>
 * |Kpu Kpp | |Up| |Fu|<br>
 * 
 * or
 * 
 * 
 * @author Lapo Gori
 * @since may 2016
 *
 */
public class FemAssemblerMfcMasterSlave extends FemAssembler {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public FemAssemblerMfcMasterSlave() {
    // TODO Auto-generated constructor stub
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.assembler.FemAssembler#setXu(br.ufmg.dees.insane.util.
   * linearAlgebra.IVector)
   */
  // TODO Maybe this modification is not necessary?
  @Override
  public void setXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i,
              xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) == 0
            && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          String masterDofEqLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
          // Node masterDofNode = this.getModel().getNode(masterDofEqLabel);
          int masterDofEq = this.getModel().getNode(masterDofEqLabel).getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(masterDofEq - 1));
        }
      }
    }
  }

  @Override
  public void numberEquations() {
    super.initEquations();

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    // Loop over the nodes of the model
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of each node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        // Unconstrained dof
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
        // this.setSizeOfX(this.getSizeOfX() + 1);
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
  }

}
