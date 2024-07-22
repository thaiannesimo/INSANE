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

import java.util.Iterator;

import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.initialconditions.NodalStateVariableInitialCondition;
import br.ufmg.dees.insane.initialconditions.StateVariableInitialCondition;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * The FemSetuper is responsible for setting up the analysis parameters on FEM
 * models.
 * 
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto
 *         Monteiro
 * @since June 2018
 */
public class SinglePhysicsFemSetuper extends SinglePhysicsSetuper {

  private static final long serialVersionUID = 1L;

  /**
   * The empty constructor
   */
  public SinglePhysicsFemSetuper() {
  }

  /**
   * Auxiliary method to apply the current state variable boundary condition.
   */
  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc) {
    this.applyStateVarBoundaryCondition(model, svbcc, 0.0);
  }

  /**
   * Return the model to the default condition.
   */
  public void resetToDefaultValues(Model model) {
    Iterator<Node> nodeIterator = model.getNodesList().iterator();
    while (nodeIterator.hasNext()) {
      Node node = nodeIterator.next();
      node.assignInitialState();

      if (node.getNodeValues().containsKey(Node.RESTRAINTS)) {
        node.getNodeValues().remove(Node.RESTRAINTS);
      }

      if (node.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
        node.getNodeValues().remove(Node.PRE_STATE_VARIABLE);
      }

      // //Reset the restraints to their default values
      // PointValues restraints = node.getNodeValues(Node.RESTRAINTS);
      // if (restraints != null) {
      // for (int i = 0; i < restraints.getSize(); i++) {
      // restraints.setPointValueAsBoolean(i, false);
      // }
      // }
      //
      // //Reset the prescribed state variable to their default values;
      // PointValues preStateVar = node.getNodeValues(Node.PRE_STATE_VARIABLE);
      // if (preStateVar != null) {
      // for (int i = 0; i < preStateVar.getSize(); i++) {
      // preStateVar.setPointValueAsDouble(i, 0.0);
      // }
      // }

    }
  }

  @Override
  protected void applyStateVarBoundaryCondition(Model model, StateVariableBoundaryConditionCombination svbcc, double time) {
    Iterator<StateVariableBoundaryConditionCase> cases = svbcc.getStateVariableBoundaryConditionCases().iterator();
    StateVariableBoundaryConditionCase bcCase;
    while (cases.hasNext()) {
      // Apply the boundary conditions
      bcCase = cases.next();
      StateVariableBoundaryCondition stateVarBc = bcCase.getStateVariableBoundaryCondition();
      BooleanPointValues affectedDofs = stateVarBc.getAffectedDofs();
      DoublePointValues prescribedValues = new DoublePointValues(stateVarBc.getPrescribedValues());
      prescribedValues.scale(bcCase.getValue(time));
      Iterator<String> nodeListIterator = stateVarBc.getEntitiesList().getStringPointValue().iterator();
      while (nodeListIterator.hasNext()) {
        Node auxNode = model.getNode(nodeListIterator.next());
        // Phase-field models (with phase-field boundary conditions)
        // (this check was inserted to treat PFM additional variables)
        if (model.getProblemDriver() instanceof PhaseFieldPhysicallyNonLinear && affectedDofs.getSize() > model.getGlobalAnalysisModel().getDominion()) {
          BooleanPointValues affec_displ = new BooleanPointValues();
          DoublePointValues presc_displ = new DoublePointValues();
          for (int size = 0; size < affectedDofs.getSize() - 1; size++) {
            affec_displ.addPointValue(affectedDofs.getBooleanPointValue(size));
            presc_displ.addPointValue(prescribedValues.getDoublePointValue(size));
          }
          BooleanPointValues affec_pf = new BooleanPointValues();
          DoublePointValues presc_pf = new DoublePointValues();
          affec_pf.addPointValue(affectedDofs.getBooleanPointValue(affectedDofs.getSize() - 1));
          presc_pf.addPointValue(prescribedValues.getDoublePointValue(prescribedValues.getSize() - 1));

          // SET DISPLACEMENTS RESTRAINTS
          // check whether the node has been previously initialized (only
          // displacements).
          if (auxNode.getNodeValues().containsKey(Node.RESTRAINTS) && auxNode.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
            BooleanPointValues rest = (BooleanPointValues) auxNode.getNodeValues(Node.RESTRAINTS);
            DoublePointValues preValues = (DoublePointValues) auxNode.getNodeValues(Node.PRE_STATE_VARIABLE);
            // check whether the actual restraint contains any dof restrained
            boolean containsRestrainedDof = false;
            for (int i = 0; i < rest.getSize(); i++) {
              if (rest.getBooleanPointValue(i) == true) {
                containsRestrainedDof = true;
              }
            }
            if (containsRestrainedDof == false) {
              auxNode.setNodeValues(Node.RESTRAINTS, affec_displ);
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, presc_displ);

            } else { // Manage the conflict
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)) {
                auxNode.setNodeValues(Node.RESTRAINTS, affec_displ);
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, presc_displ);
              }
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)) {
                BooleanPointValues combined = stateVarBc.combineConditions(rest);
                auxNode.setNodeValues(Node.RESTRAINTS, combined);
                // Redefines the prescribed values based on the latest bc
                for (int i = 0; i < combined.getSize(); i++) {
                  if (combined.getBooleanPointValue(i) == true) {
                    preValues.setPointValueAsDouble(i, prescribedValues.getDoublePointValue(i));
                  }
                }
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, preValues);
              } // End of solution of conflict by combine strategy
            } // End of conflict management

          } else {
            auxNode.setNodeValues(Node.RESTRAINTS, affec_displ);
            auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, presc_displ);
          }

          // SET PHASE-FIELD RESTRAINTS
          // check if the additional variables has been previously initialized
          if (auxNode.getNodeValues().containsKey(Node.ADDITIONAL_RESTRAINTS) && auxNode.getNodeValues().containsKey(Node.ADDITIONAL_PRE_STATE_VARIABLE)) {
            BooleanPointValues rest = (BooleanPointValues) auxNode.getNodeValues(Node.ADDITIONAL_RESTRAINTS);
            DoublePointValues preValues = (DoublePointValues) auxNode.getNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE);
            // check whether the actual restraint contains any dof restrained
            boolean containsRestrainedDof = false;
            if (rest.getBooleanPointValue(0) == true) {
              containsRestrainedDof = true;
            }
            if (containsRestrainedDof == false) {
              auxNode.setNodeValues(Node.ADDITIONAL_RESTRAINTS, affec_pf);
              auxNode.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, presc_pf);
              auxNode.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, presc_pf);

            } else { // Manage the conflict
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)) {
                auxNode.setNodeValues(Node.ADDITIONAL_RESTRAINTS, affec_pf);
                auxNode.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, presc_pf);
                auxNode.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, presc_pf);
              }
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)) {
                BooleanPointValues combined = stateVarBc.combineConditions(rest);
                auxNode.setNodeValues(Node.ADDITIONAL_RESTRAINTS, combined);
                // Redefines the prescribed values based on the latest bc
                if (combined.getBooleanPointValue(0) == true) {
                  preValues.setPointValueAsDouble(0, prescribedValues.getDoublePointValue(prescribedValues.getSize() - 1));
                }
                auxNode.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, presc_pf);
                auxNode.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, presc_pf);
              } // End of solution of conflict by combine strategy
            } // End of conflict management

          } else {
            auxNode.setNodeValues(Node.ADDITIONAL_RESTRAINTS, affec_pf);
            auxNode.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, presc_pf);
            auxNode.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, presc_pf);
          }

          // Models other than phase-field or PFM without phase-field boundary conditions
        } else {
          // check whether the node has been previously initialized.
          if (auxNode.getNodeValues().containsKey(Node.RESTRAINTS) && auxNode.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
            BooleanPointValues rest = (BooleanPointValues) auxNode.getNodeValues(Node.RESTRAINTS);
            DoublePointValues preValues = (DoublePointValues) auxNode.getNodeValues(Node.PRE_STATE_VARIABLE);
            // check whether the actual restraint contains any dof restrained
            boolean containsRestrainedDof = false;
            for (int i = 0; i < rest.getSize(); i++) {
              if (rest.getBooleanPointValue(i) == true) {
                containsRestrainedDof = true;
              }
            }
            if (containsRestrainedDof == false) {
              auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
            } else { // Manage the conflict
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)) {
                auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
              }
              if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)) {
                BooleanPointValues combined = stateVarBc.combineConditions(rest);
                auxNode.setNodeValues(Node.RESTRAINTS, combined);
                // Redefines the prescribed values based on the latest bc
                for (int i = 0; i < combined.getSize(); i++) {
                  if (combined.getBooleanPointValue(i) == true) {
                    preValues.setPointValueAsDouble(i, prescribedValues.getDoublePointValue(i));
                  }
                }
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, preValues);
              } // End of solution of conflict by combine strategy
            } // End of conflict management
          } else {
            auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
            auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
          }
        } // End of the if/else in the model
      } // End of node list iterator
    } // End of cases to be combined
  }

  @Override
  public void applyBoundaryConditions(Model model, Solution solution, Conditions conditions, String stateVarBcId, String dualVarBcId) {
    // apply the state var boundary condition
    this.applyStateVarBoundaryCondition(model, conditions.getStateVarBcCombination(stateVarBcId));
    // apply the dual var boundary condition
    this.applyDualVarBoundaryCondition(model, solution, dualVarBcId);
  }

  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  protected void applyDualVarBoundaryCondition(Model model, Solution solution, String dualVarBcId) {
    LoadCombination lc = model.getLoadCombination(dualVarBcId);
    solution.setLoadCombination(lc);
  }

  @Override
  public void applyInitialCondition(Model model, InitialConditionSet ics) {
    if (ics != null) {
      // Iterate the list
      Iterator<StateVariableInitialCondition> stateVarIcsIteraor = ics.getInitialConditions().iterator();
      // Apply the initial condition on each entity into the list
      while (stateVarIcsIteraor.hasNext()) {
        // Get the curent initial condition object
        NodalStateVariableInitialCondition initialCond = (NodalStateVariableInitialCondition) (stateVarIcsIteraor.next());
        // Get the entities list: nodes that have the same initial values
        StringPointValues entities = initialCond.getEntitiesList();
        // Get the initial values for the state variable
        DoublePointValues dpv = initialCond.getValues();
        for (int i = 0; i < entities.getSize(); i++) {
          // Get one of the entities into the list, in this case one node
          Node node = model.getNode(entities.getStringPointValue(i));
          // Set the initial values
          node.setNodeValues(Node.STATE_VARIABLE, new DoublePointValues(dpv));
        }
      }
    }
  }

}
