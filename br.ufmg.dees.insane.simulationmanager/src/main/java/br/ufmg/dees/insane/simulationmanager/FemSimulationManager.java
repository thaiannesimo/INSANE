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

package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.Solution;
import setuper.Setuper;


/**
 * Simulation manager for FEM analysis.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since December 2018
 */
public abstract class FemSimulationManager extends SimulationManager {
  
  /**
   * Applies the boundary conditions on the model
   * @param model The model where the boundary conditions will be applied
   * @param bcSet The boundary conditions set
   * @param setuper The setuper that will perform this configuration step
   */
  private void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, BoundaryConditionsSet bcSet, Setuper setuper) {
    String stateVarBcId = bcSet.getStateVarBcId();
    String dualVarBcId = bcSet.getDualVarBcId();
    setuper.applyBoundaryConditions(model, solution, conditions, stateVarBcId, dualVarBcId);
  }
  
  /**
   * Applies the initial conditions on the model
   * @param model The model where the initial conditions will be applied
   * @param initialCondSet The initial conditions set
   * @param setuper The setuper that will perform this configuration step
   */
  private void applyInitialCondition(Model model, InitialConditionSet initialCondSet, Setuper setuper) {
    setuper.applyInitialCondition(model, initialCondSet);
  }
  
  /**
   * Solves a set of initial and boundary conditions
   * @param combSet The set of initial and boundary conditions to be solved
   * @param setuper The setuper associated with the problem to be solved
   * @param model The model to be analyzed
   * @param solution The solution class that will perform the calculations.
   * @throws Exception 
   */
  protected void solveBoundaryAndInitialConditionsSet(CombinationSet combSet, Setuper setuper, Model model, Solution solution, Conditions conditions) throws Exception {
        
    //Get the boundary conditions set from the active CombinationSet
    String bcSetId = combSet.getBoundaryConditionSetId();
    BoundaryConditionsSet bcSet = this.getBoundaryConditionsSet(bcSetId);
    
    //Apply the boundary conditions
    this.applyBoundaryConditions(model, solution, conditions, bcSet, setuper);
    
    //Get the initial condition set from the active CombinationSet      
    String initialConditionId = combSet.getInitialConditionSetId();
    InitialConditionSet initialConditionSet = this.getInitialConditionSet(initialConditionId);

    //Apply the initial condition
    this.applyInitialCondition(model, initialConditionSet, setuper);
    
    //Solve the set
    //try {
      solution.getAssembler().numberEquations();
      solution.execute();      
    //} catch (Exception e) {
    //  e.printStackTrace();
    //}
  }
  
  /**
   * Gets the Boundary Condition Set (loads + restraints) given the label of the set
   * @param bcSetId The label of the set
   * @return The boundary condition set
   */
  protected abstract BoundaryConditionsSet getBoundaryConditionsSet(String bcSetId);
  
  /**
   * Gets the Initial Condition Set given the label of the set
   * @param initialConditionId The label of the set
   * @return The initial condition set
   */
  protected abstract InitialConditionSet getInitialConditionSet(String initialConditionId);
 
}
