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

import java.util.ArrayList;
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
 * Manage the solution of the referred model.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since October 2017
 */
public abstract class SimulationManager {

  private String analysisType;
  private String discreteModelType;
  private String solutionType;
  private String stateVarBcId;
  private String dualVarBcId;
  private String initialConditionId;
  private Model model;
  private Solution solution;
  private Assembler assembler;
  private Conditions conditions;
  
  public void solve(){    
    initAssembler();
    setAssemblerOnSolution(); 
    applyBoundaryConditions();
    try {
      solution.getAssembler().numberEquations();
      solution.execute();
    } catch (Exception e) {
      e.printStackTrace();
    }
    
  }
  
  protected void applyBoundaryConditions(){
    applyStateVarBoundaryCondition();
    applyDualVarBoundaryCondition();    
  }
  
  protected void applyStateVarBoundaryCondition(){
    //Check for compatibility with older versions of Insane
    //where the restraints were directly applied to the nodes.
    if(! conditions.getStateVarBcs().isEmpty()){
      StateVariableBoundaryConditionCombination svbcc = conditions.getStateVarBcCombination(stateVarBcId);
      Iterator<StateVariableBoundaryConditionCase> cases = svbcc.getStateVariableBoundaryConditionCases().iterator();
      StateVariableBoundaryConditionCase bcCase;
      while(cases.hasNext()){
        //Apply the boundary conditions into the model
        bcCase = cases.next();
        StateVariableBoundaryCondition stateVarBc = bcCase.getStateVariableBoundaryCondition();
        Iterator<String> nodeListIterator = stateVarBc.getEntitiesList().iterator();
        while(nodeListIterator.hasNext()){
          Node auxNode = model.getNode(nodeListIterator.next());
          //check whether the node has been previously initialized.
          if(auxNode.getNodeValues().containsKey(Node.RESTRAINTS) &&
              auxNode.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)){
            ArrayList<Boolean> rest = auxNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();           
            ArrayList<Double> preValues = auxNode.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue();
            //check whether the actual restraint contains any dof restrained          
            boolean containsRestrainedDof = false;
            for(int i=0; i<rest.size();i++)
              if(rest.get(i).booleanValue() == true)
                containsRestrainedDof = true;
            if(containsRestrainedDof == false){
              PointValues bpv = new BooleanPointValues();
              bpv.setPointValueAsBoolean(stateVarBc.getAffectedDofs());
              auxNode.setNodeValues(Node.RESTRAINTS, bpv);
              PointValues dpv = new DoublePointValues();
              dpv.setPointValueAsDouble(stateVarBc.getPrescribedValues());
              auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
            }
          //Manage the conflict
            else{
              if(svbcc.getConfictSolutionStrategy().equals(StateVariableBoundaryConditionCombination.REPLACE_STRATEGY)){
                PointValues bpv = new BooleanPointValues();
                bpv.setPointValueAsBoolean(stateVarBc.getAffectedDofs());
                auxNode.setNodeValues(Node.RESTRAINTS, bpv);
                PointValues dpv = new DoublePointValues();
                dpv.setPointValueAsDouble(stateVarBc.getPrescribedValues());
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
              }
              if(svbcc.getConfictSolutionStrategy().equals(StateVariableBoundaryConditionCombination.COMBINE_STRATEGY)){
                ArrayList<Boolean> combined = stateVarBc.combineConditions(rest);
                PointValues bpv = new BooleanPointValues();
                bpv.setPointValueAsBoolean(combined);
                auxNode.setNodeValues(Node.RESTRAINTS, bpv);
                //Redefines the prescribed values based on the latest bc
                for(int i = 0 ; i < combined.size() ; i++)
                  if(combined.get(i).booleanValue() == true)
                    preValues.set(i, stateVarBc.getPrescribedValues().get(i).doubleValue());
                PointValues dpv = new DoublePointValues();
                dpv.setPointValueAsDouble(preValues);
                auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
              }//End of solution of conflict by combine strategy
            } //End of conflict management
          }
          else{
            BooleanPointValues bpv = new BooleanPointValues();
            for (int i = 0; i < stateVarBc.getAffectedDofs().size(); i++)
              bpv.addPointValue(stateVarBc.getAffectedDofs().get(i));
            auxNode.setNodeValues(Node.RESTRAINTS, bpv);
            DoublePointValues dpv = new DoublePointValues();
            for (int i = 0; i < stateVarBc.getPrescribedValues().size(); i++)
              dpv.addPointValue(stateVarBc.getPrescribedValues().get(i));           
            auxNode.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
          }          
        }// End of node list iterator
      }//End of cases to be combined
    }//End of the checking of list emptiness
  }
  
  protected void applyDualVarBoundaryCondition(){
    LoadCombination lc = model.getLoadCombination(dualVarBcId);
    solution.setLoadCombination(lc);
  }  
  
  
  
  protected void setAssemblerOnSolution(){
    solution.setAssembler(assembler);
    
  }
  
  protected void setModelOnAssembler(){
    assembler.setModel(this.model);
  }

  protected void initAssembler() {
    this.assembler = null;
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
    assembler.setModel(this.model);
  }


  protected abstract void mountIndependentVector();

  protected abstract void applyStateVariableBoundaryCondition();

  protected abstract void applyDualVariableBoundaryConditions();

  protected abstract void startSolution();

  public String getAnalysisType() {
    return analysisType;
  }

  public void setAnalysisType(String analysisType) {
    this.analysisType = analysisType;
  }

  public String getDiscreteModelType() {
    return discreteModelType;
  }

  public void setDiscreteModelType(String discreteModelType) {
    this.discreteModelType = discreteModelType;
  }

  public String getSolutionType() {
    return solutionType;
  }

  public void setSolutionType(String solutionType) {
    this.solutionType = solutionType;
  }

  public String getStateVarBcId() {
    return stateVarBcId;
  }

  public void setStateVarBcId(String stateVarBcId) {
    this.stateVarBcId = stateVarBcId;
  }

  public String getDualVarBcId() {
    return dualVarBcId;
  }

  public void setDualVarBcId(String dualVarBcId) {
    this.dualVarBcId = dualVarBcId;
  }

  public String getInitialConditionId() {
    return initialConditionId;
  }

  public void setInitialConditionId(String initialConditionId) {
    this.initialConditionId = initialConditionId;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public Solution getSolution() {
    return solution;
  }

  public void setSolution(Solution solution) {
    this.solution = solution;
  }

  public Assembler getAssembler() {
    return assembler;
  }

  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
  }

  public Conditions getConditions() {
    return conditions;
  }

  public void setConditions(Conditions conditions) {
    this.conditions = conditions;
  }
  
  
}
