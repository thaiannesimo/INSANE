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

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;

/**
 * The Setuper is responsible for setting up the analysis parameters.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public abstract class Setuper {
  
  /**
   * Configures the analysis.
   * @param sm A reference to the Simulation Manager
   */
  public abstract void setUp(SimulationManager sm);
  
  
  /**
   * Applies the boundary conditions.
   * @param sm A reference to the Simulation Manager;
   * @param stateVarBcId The label of the state variable boundary condition combination;
   * @param dualVarBcId The label of the dual variable boundary condition combination.
   */
  public abstract void applyBoundaryConditions(SimulationManager sm,
      String stateVarBcId, String dualVarBcId);
  
  /**
   * Applies the initial condition.
   * @param sm A reference to the Simulation Manager;
   * @param initialCondId The label of the initial condition.
   */
  public abstract void applyInitialCondition(SimulationManager sm, String initialCondId);  
  
  
  
  /**
   * Reset the model to a predefined state. Applicable to multiphysics problems. 
   */
  public abstract void reset(SimulationManager sm);
 
}
