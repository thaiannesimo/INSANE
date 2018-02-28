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
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.initialconditions.StateVariableInitialCondition;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * Manage the solution of the referred model.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since October 2017
 */
public abstract class SimulationManager {

  protected String discreteModelType;
  protected String solutionType;
  protected String stateVarBcId;
  protected String dualVarBcId;
  protected String initialConditionId;
  protected Model model;
  protected Solution solution;
  protected Assembler assembler;
  protected Conditions conditions;

  /**
   * Solve the modeled problem for its various combinations.
   */
  public void solve() {    
    init();
    this.loopThroughCombinationsAndSolve();
  }

  /**
   * Auxiliary method for looping through the combinations solving each one.
   */
  protected void loopThroughCombinationsAndSolve() {
    Iterator<CombinationSet> combSetsListIterator = conditions
        .getCombinationsSetsList().iterator();
    while (combSetsListIterator.hasNext()) {
      CombinationSet activeCombSet = combSetsListIterator.next();
      solveforBcsCombinationsSet(activeCombSet);
      if (combSetsListIterator.hasNext()) {
        resetNodes();
      }
    }    
    
    
    
    
//    Iterator<BoundaryConditionsSet> bcSetsListIterator = conditions
//        .getBoundaryConditionsSetsList(Conditions.singlePhysicsBcs).iterator();
//    while (bcSetsListIterator.hasNext()) {
//      BoundaryConditionsSet activeBcSet = bcSetsListIterator.next();
//      solveforBcsCombinationsSet(activeBcSet);
//      if (bcSetsListIterator.hasNext()) {
//        resetNodes();
//      }
//    }
  }

  /**
   * Set the assembler before solving.
   */
  protected void init() {
    initAssembler();
    setAssemblerOnSolution();
  }

  /**
   * Solves the model for a specific set of boundary conditions 
   * @param bcSet The Boundary conditions set.
   */
  protected void solveforBcsCombinationsSet(CombinationSet combSet) {
    
    String bcSetId = combSet.getBoundaryConditionSetId();
    initialConditionId = combSet.getInitialConditionSetId();
    
    BoundaryConditionsSet bcSet = conditions.getBoundaryconditionSet(bcSetId);    
    stateVarBcId = bcSet.getStateVarBcId();
    dualVarBcId = bcSet.getDualVarBcId();
    
    applyBoundaryConditions();    
    try {
      solution.getAssembler().numberEquations();
      applyInitialCondition();
      solution.execute();        
    } catch (Exception e) {
      e.printStackTrace();
    }
    
//    stateVarBcId = bcSet.getStateVarBcId();
//    dualVarBcId = bcSet.getDualVarBcId();
//    applyBoundaryConditions();
//    try {
//      solution.getAssembler().numberEquations();
//      solution.execute();        
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
  }
  
  private void clearPrevousIc() {
    Node aux;
    Iterator<Node> nodes = model.getNodesList().iterator();
    while (nodes.hasNext()) {
      aux = nodes.next();
      aux.setNodeValues(Node.STATE_VARIABLE, this.emptyStateVarValues());
    } 
  }
  
  public DoublePointValues emptyStateVarValues() {
    DoublePointValues dpv = new DoublePointValues();
    int numberOfDof = model.getNodesList().get(0).getNumberOfDegreesOfFreedom();
    for (int i = 0 ;i < numberOfDof; i++) {
      dpv.addPointValue(0.0);    
    }      
    return dpv;
  }
  

  
  
  private void applyInitialCondition() {
    this.clearPrevousIc();
    try {
      //Get the initial condition set
      InitialConditionSet icSet = conditions.getInitialConditionSet(initialConditionId);
      //Apply the condition to the nodes:
      Iterator<StateVariableInitialCondition> icIterator = icSet.getInitialConditions().iterator();
      while (icIterator.hasNext()) {
        StateVariableInitialCondition iniCond = icIterator.next();
        StringPointValues entities = iniCond.getEntitiesList();
        DoublePointValues values = iniCond.getValues();
        for (int i = 0; i < entities.getSize() ; i++) {
          String nodeAux = entities.getStringPointValue(i);
          model.getNode(nodeAux).setNodeValues(Node.STATE_VARIABLE, new DoublePointValues(values));
        }
      }      
    } catch (NullPointerException e) {
      
    }
    
  }

  /**
   * Resets the model to begin a new analysis.
   */
  protected void resetModel() {
    Iterator<Element> elemListIter = model.getElementsList().iterator();
    while (elemListIter.hasNext()) {
      Element element = elemListIter.next();
      element.resetDegenerationsList();
    }
    model.init();
  }

  /**
   * Resets the information into the nodes to an empty state.
   */
  protected void resetNodes() {
    if (! (conditions.getStateVarBcCombinations().isEmpty())) {
      Iterator<Node> nodeIterator = model.getNodesList().iterator();
      while (nodeIterator.hasNext()) {
        Node node = nodeIterator.next();
        node.assignInitialState();
        node.setNodeValues(Node.RESTRAINTS, this.getEmptyRestraints());
        node.setNodeValues(Node.PRE_STATE_VARIABLE, this.emptyPrescribedValues());
        node.setNodeValues(Node.DOF_LABELS, model.getGlobalAnalysisModel().getDofLabels());
      }
    }
  }

  /**
   * Auxiliary method for mounting a BooleanPointValues representing
   * the restraints on a node on its initial state (free).
   * @return A new vector whose size is given by the number of degrees
   *     of freedom of the node.
   */
  private BooleanPointValues getEmptyRestraints() {
    BooleanPointValues bpv = new BooleanPointValues();
    int numberOfDof = model.getNodesList().get(0).getNumberOfDegreesOfFreedom();
    for (int i = 0; i < numberOfDof; i++) {
      bpv.addPointValue(false);
    }          
    return bpv;
  }

  /**
   * Auxiliary method for mounting a DoublePointValues representing
   * the prescribed values on a node state variable on its initial state (free).
   * @return A new vector whose size is given by the number of degrees
   *     of freedom of the node.
   */
  private DoublePointValues emptyPrescribedValues() {
    DoublePointValues dpv = new DoublePointValues();
    int numberOfDof = model.getNodesList().get(0).getNumberOfDegreesOfFreedom();
    for (int i = 0 ;i < numberOfDof; i++) {
      dpv.addPointValue(0.0);    
    }      
    return dpv;
  }  

  /**
   * Auxiliary method to apply the current boundary conditions.
   */
  protected void applyBoundaryConditions() {
    applyStateVarBoundaryCondition();
    applyDualVarBoundaryCondition();    
  }

  /**
   * Auxiliary method to apply the current state variable boundary condition.
   */
  protected void applyStateVarBoundaryCondition() {
    //Check for compatibility with older versions of Insane
    //where the restraints were directly applied to the nodes.
    if (! conditions.getStateVarBcs().isEmpty()) {
      StateVariableBoundaryConditionCombination svbcc = 
          conditions.getStateVarBcCombination(stateVarBcId);
      Iterator<StateVariableBoundaryConditionCase> cases = 
          svbcc.getStateVariableBoundaryConditionCases().iterator();
      StateVariableBoundaryConditionCase bcCase;
      while (cases.hasNext()) {
        //Apply the boundary conditions into the model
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
                for (int i = 0 ; i < combined.getSize() ; i++) {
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
    } //End of the checking of list emptiness
  }

  /**
   * Auxiliary method to apply the current dual variable boundary condition.
   */
  protected void applyDualVarBoundaryCondition() {
    LoadCombination lc = model.getLoadCombination(dualVarBcId);
    solution.setLoadCombination(lc);
  }  



  /**
   * Auxiliary method for setting the Assembler on the Solution.
   */
  protected void setAssemblerOnSolution() {
    solution.setAssembler(assembler);

  }

  /**
   * Auxiliary method for setting the Model on the Assembler.
   */
  protected void setModelOnAssembler() {
    assembler.setModel(this.model);
  }

  /**
   * Auxiliary method for initializing the Assembler.
   */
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

  /**
   * The method is a factory of the INSANE Simulation Manager
   * @param s an string Identifying an Simulation Manager.
   * @return a instance of an specified Simulation Manager.
   */
  public static SimulationManager createInstance(String s) {

    if (s.equals(ThermoStructuralSimulationManager.class.getSimpleName())) {
      return new ThermoStructuralSimulationManager();
    }
    if (s.equals(SteadyStateSimulationManager.class.getSimpleName())) {
      return new SteadyStateSimulationManager();
    }
    if (s.equals(PhysicallyNonLinearSimulationManager.class.getSimpleName())) {
      return new PhysicallyNonLinearSimulationManager();
    }
    return null;
  }



}
