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

package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * The FemSetuper is responsible for setting up the analysis parameters on FEM models.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public class SinglePhysicsFemSetuper extends FemSetuper {
  
  private static final long serialVersionUID = 1L;
  
  /**
   * The empty constructor
   */
  public SinglePhysicsFemSetuper() {
  }

  /**
   * Auxiliary method to apply the current state variable boundary condition.
   */
  protected void applyStateVarBoundaryCondition(
      Model model,
      StateVariableBoundaryConditionCombination svbcc) {
      this.applyStateVarBoundaryCondition(model, svbcc, 0.0);
  }


  /**
   * Return the model to the default condition.
   */
  public void resetToDefaultValues(Model model) {
    Iterator<Node> nodeIterator = 
        model.getNodesList().iterator();
    while (nodeIterator.hasNext()) {
      Node node = nodeIterator.next();
      node.assignInitialState();
      //Reset the restraints to their default values
      PointValues restraints = node.getNodeValues(Node.RESTRAINTS);
      if (restraints != null) {
        for (int i = 0; i < restraints.getSize(); i++) {
          restraints.setPointValueAsBoolean(i, false);
        }
      }

      //Reset the prescribed state variable to their default values; 
      PointValues preStateVar = node.getNodeValues(Node.PRE_STATE_VARIABLE);
      if (preStateVar != null) {
        for (int i = 0; i < preStateVar.getSize(); i++) {
          preStateVar.setPointValueAsDouble(i, 0.0);
        }        
      }
    }
  }
}
