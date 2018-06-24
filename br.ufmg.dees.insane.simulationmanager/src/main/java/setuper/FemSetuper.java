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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSkyline;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.simulationmanager.FemSimulationManager;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * The FemSetuper is responsible for setting up the analysis parameters on FEM models.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto, Humberto Monteiro
 * @since June 2018
 */
public class FemSetuper extends Setuper {

  @Override
  public void setUp(SimulationManager s) {
    FemSimulationManager sm = (FemSimulationManager)s;
    Assembler assembler = null;
    Model model =  sm.getDataManager().getModel();    
    Solution solution = sm.getSolution();

    if (model instanceof XFemModel) {
      assembler = new XFemAssembler();
    } else if (model instanceof NonLocalFemModel) {
      if (solution.getSolverType() == 200) {
        assembler = new NonLocalFemAssemblerSparce();
      } else {
        assembler = new NonLocalFemAssembler();
      }
    } else if (model instanceof GFemModel) {
      if (solution instanceof GlobalLocal) {
        if (solution.getGlobalSolverType() == 200 || solution.getGlobalSolverType() == 201
            || solution.getLocalSolverType() == 200 || solution.getLocalSolverType() == 201
            || solution.getGlobalLocalSolverType() == 200
            || solution.getGlobalLocalSolverType() == 201) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      } else {
        if (solution.getSolverType() == 100) {
          assembler = new GFemAssemblerFlameMatrix();
        } else if (solution.getSolverType() == 9) {
          assembler = new GFemAssemblerSkyline();
        } else if (solution.getSolverType() == 200 || solution.getSolverType() == 201) {
          assembler = new GFemAssemblerSparse();
        } else {
          assembler = new GFemAssembler();
        }
      }
    } else if (model instanceof HpCloudModel) {
      assembler = new HpCloudAssembler();
    } else if (model instanceof MfreeModel) {
      if (solution.getSolverType() == 9) {
        assembler = new MfreeAssemblerSkyline();
      } else if (solution.getSolverType() == 100) {
        assembler = new MfreeAssemblerFlameMatrix();
      } else if (solution.getSolverType() == 200) {
        assembler = new MfreeAssemblerSparse();
      } else {
        assembler = new MfreeAssembler();
      }
    } else if (model instanceof BemModel) {
      if (solution instanceof BemSteadyState) {
        assembler = new BemExplicit();
      } else {
        assembler = new BemImplicit();
      }
    } else if (model instanceof FemModel) {
      if (solution.getSolverType() == 9) {
        assembler = new FemAssemblerSkyline();
      } else if (solution.getSolverType() == 100) {
        assembler = new FemAssemblerFlameMatrix();
      } else if (solution.getSolverType() == 200) {
        assembler = new FemAssemblerSparse();
      } else {
        assembler = new FemAssembler();
      }
    }

    //Set the assembler on the Simulation Manager
    sm.getDataManager().setAssembler(assembler);

    //Set the model on the assembler
    assembler.setModel(model);

    //Set the solution on the assembler:
    solution.setAssembler(assembler);

  }

  @Override
  public void applyBoundaryConditions(SimulationManager sm, String stateVarBcId, String dualVarBcId) {
    this.applyStateVarBoundaryCondition((FemSimulationManager)sm, stateVarBcId);
    this.applyDualVarBoundaryCondition((FemSimulationManager)sm, dualVarBcId);
  }

  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  private void applyDualVarBoundaryCondition(FemSimulationManager sm,
      String dualVarBcId) {
    LoadCombination lc = sm.getDataManager().getModel().getLoadCombination(dualVarBcId);
    sm.getSolution().setLoadCombination(lc);
  }

  /**
   * Auxiliary method to apply the current state variable boundary condition.
   */
  private void applyStateVarBoundaryCondition(FemSimulationManager sm,
      String stateVarBcId) {
    Conditions conditions = sm.getDataManager().getConditions();
    Model model = sm.getDataManager().getModel();
    StateVariableBoundaryConditionCombination svbcc = 
        conditions.getStateVarBcCombination(stateVarBcId);
    Iterator<StateVariableBoundaryConditionCase> cases = 
        svbcc.getStateVariableBoundaryConditionCases().iterator();
    StateVariableBoundaryConditionCase bcCase;
    while (cases.hasNext()) {
      //Apply the boundary conditions
      bcCase = cases.next();
      StateVariableBoundaryCondition stateVarBc = bcCase.getStateVariableBoundaryCondition();
      BooleanPointValues affectedDofs = stateVarBc.getAffectedDofs();
      DoublePointValues prescribedValues = stateVarBc.getPrescribedValues();
      Iterator<String> nodeListIterator = stateVarBc.getEntitiesList()
          .getStringPointValue().iterator();
      while (nodeListIterator.hasNext()) {
        Node auxNode = model.getNode(nodeListIterator.next());
        //check whether the node has been previously initialized.
        if (auxNode.getNodeValues().containsKey(Node.RESTRAINTS)
            && auxNode.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
          BooleanPointValues rest = (BooleanPointValues)auxNode
              .getNodeValues(Node.RESTRAINTS);           
          DoublePointValues preValues = (DoublePointValues)auxNode
              .getNodeValues(Node.PRE_STATE_VARIABLE);
          //check whether the actual restraint contains any dof restrained          
          boolean containsRestrainedDof = false;
          for (int i = 0; i < rest.getSize(); i++) {
            if (rest.getBooleanPointValue(i) == true) {
              containsRestrainedDof = true;
            }
          }
          if (containsRestrainedDof == false) {
            auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
            auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
          } else { //Manage the conflict           
            if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(
                StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)) {
              auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
            }
            if (svbcc.getConfictSolutionStrategy().equalsIgnoreCase(
                StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)) {
              BooleanPointValues combined = stateVarBc.combineConditions(rest);
              auxNode.setNodeValues(Node.RESTRAINTS, combined);
              //Redefines the prescribed values based on the latest bc
              for (int i = 0; i < combined.getSize(); i++) {
                if (combined.getBooleanPointValue(i) == true) {
                  preValues.setPointValueAsDouble(i, prescribedValues.getDoublePointValue(i));
                }
              }
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, preValues);
            } //End of solution of conflict by combine strategy
          } //End of conflict management
        } else {          
          auxNode.setNodeValues(Node.RESTRAINTS, affectedDofs);
          auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, prescribedValues);
        }          
      } // End of node list iterator
    } //End of cases to be combined    
  }




  public void reset(SimulationManager sm) {
      Iterator<Node> nodeIterator = ((FemSimulationManager)sm).getDataManager().getModel().getNodesList().iterator();
      while (nodeIterator.hasNext()) {
        Node node = nodeIterator.next();
        node.assignInitialState();
        //Reset the restraints to its default values
        PointValues restraints = node.getNodeValues(Node.RESTRAINTS);
        if (restraints != null) {
          for (int i=0 ; i < restraints.getSize() ; i++) {
            restraints.setPointValueAsBoolean(i, false);
          }
        }
        
        //Reset the prescribed state variable to its default values; 
        PointValues preStateVar = node.getNodeValues(Node.PRE_STATE_VARIABLE);
        if (preStateVar != null) {
          for (int i=0 ; i < preStateVar.getSize() ; i++) {
            preStateVar.setPointValueAsDouble(i, 0.0);
        }        
      }
    }

  }

  @Override
  public void applyInitialCondition(SimulationManager sm, String initialCondId) {
    // TODO Auto-generated method stub

  }

}
