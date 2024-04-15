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

package br.ufmg.dees.insane.simulationmanager.setuper;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * The CompatibilitySetuper is responsible for configuring analysis described by
 * XML files written previously of the introduction of the SimulationManager.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public final class CompatibilitySetuper extends Setuper {
  
  private static final long serialVersionUID = 1L;


  public CompatibilitySetuper() {
  }
  
  
  @Override
  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    this.applyDualVarBoundaryCondition(model, solution, dualVarBcId);
  }
  
  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  private void applyDualVarBoundaryCondition(Model model, Solution solution, String dualVarBcId) {
    LoadCombination lc = model.getLoadCombination(dualVarBcId);
    solution.setLoadCombination(lc);
  }

  @Override
  public void resetToDefaultValues(Model model) {
  }
  
  @Override
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
  } 
  
}
