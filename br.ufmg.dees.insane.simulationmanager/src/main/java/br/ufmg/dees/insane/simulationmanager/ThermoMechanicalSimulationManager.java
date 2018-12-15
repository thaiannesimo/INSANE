package br.ufmg.dees.insane.simulationmanager;

import java.util.Iterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.ThermoMechanicalSolution;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.ThermoMechanicalDataManager;
import setuper.MultiphysicsSetuper;
import setuper.Setuper;
import simulationManagerMessages.SolutionOutputMessage;

public class ThermoMechanicalSimulationManager extends FemSimulationManager {

  private boolean activePhysics;
  private static final boolean THERMAL = true;
  private static final boolean MECHANICAL = false;

  public ThermoMechanicalSimulationManager() {
    super();
  }

  public static String getClassName() {
    return "ThermoMechanicalSimulationManager";
  }

  /**
   * Init the assembler and set it on both solutions classes.
   * The solver type must be the same for all solutions classes.
   */
  public void initAssemblerAndSetOnSolutions() {
    ThermoMechanicalSolution themoMecSolution = (ThermoMechanicalSolution)solution;
    Solution thermalSolution = themoMecSolution.getThermalSolution();
    Solution mechanicalSolution = themoMecSolution.getMechanicalSolution();
    
    if (thermalSolution.getSolverType() == mechanicalSolution.getSolverType()) {
      Model model = dataManager.getModel();    
      Assembler assembler = Setuper.initAssembler(model, thermalSolution);
      thermalSolution.setAssemblerWithoutInit(assembler);
      dataManager.setAssembler(assembler);
      mechanicalSolution.setAssemblerWithoutInit(assembler);
    }
  }


  protected void initSetupers() {
    //Instantiate the setuper
    this.setuper = new MultiphysicsSetuper(this);
    this.addSetuper(SETUPER, setuper);
  }

  protected void initDataManagers() {
    //Instantiate the data manager
    this.dataManager = new ThermoMechanicalDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  @Override
  public void solve() {
    setuper.setUp();
    this.activePhysics = THERMAL;
    this.solveCombinations();
  }


  protected void solveCombinations() {

    MultiphysicsSet activeMultiphysicsBcSet;

    Iterator<MultiphysicsSet> multiphysicsBcSetIterator = dataManager.getConditions()
        .getBoundaryConditionsSetsList(Conditions.multiphysicsBcs).iterator();        

    while (multiphysicsBcSetIterator.hasNext()) {
      //Get the current multiphysics set
      activeMultiphysicsBcSet = multiphysicsBcSetIterator.next();
      
      //Solve the thermal problem
      this.solveThermalProblem(activeMultiphysicsBcSet);
      
      //Transfer information from the thermal analysis to the mechanical analysis
      String tempVarLoadCaseLabel = this.transferData(activeMultiphysicsBcSet);
      
      //Set the environment to mechanical
      this.setEnvironmentToMechanical();
      
      //Solve the mechanical problem
      String mechanicalBcSetId = this.solveMechanicalProblem(activeMultiphysicsBcSet);
      
      //Remove the auxiliary temp var load case
      this.removeAuxiliaryTempVarLoadCase(tempVarLoadCaseLabel , mechanicalBcSetId);
      
      //Prepare the environment to thermal if there are more combinations to solve
      if (multiphysicsBcSetIterator.hasNext()) {
        
        //set the environment
        this.setEnvironmentToThermal();
        
        //reset the data in the model
        this.resetValues();
      }  
    } //end of multiphysics combinations loop
  }
  
  private void removeAuxiliaryTempVarLoadCase(String tempVarLoadCaseLabel, String mechanicalBcSetId) {    
    //Remove the automatically created temperature variation load
    ((ThermoMechanicalDataManager)dataManager).removeTempVarLoadFromLoadComb(tempVarLoadCaseLabel, mechanicalBcSetId);
  }
  
  
  private void setEnvironmentToThermal() {
    //Set physics key to thermal
    this.activePhysics = THERMAL;
    ((MultiphysicsSetuper)setuper).setActivePhysics(MultiphysicsSetuper.THERMAL);
  }
  
  private void setEnvironmentToMechanical() {
  //Set physics key to mechanical
    this.activePhysics = MECHANICAL;

    //Set the environment to mechanical
    ((MultiphysicsSetuper)setuper).setActivePhysics(MECHANICAL);
  }
  
  private void resetValues() {
    //Reset the model before applying boundary conditions
    setuper.resetToDefaultValues();
  }
  
  private void solveThermalProblem(MultiphysicsSet activeMultiphysicsBcSet) {
    //Get the thermal boundary condition set from the multiphysics set
    String thermalSetId = activeMultiphysicsBcSet.getThermalSetId();   

    //Apply the thermal boundary conditions
    this.applyBoundaryCondition(setuper, thermalSetId);
    
    //Apply the thermal initial conditions
    this.applyInitialCondition(setuper, thermalSetId);

    //Solve the thermal problem
    this.solveBcSet(thermalSetId, solution);
  }
  
  private String transferData(MultiphysicsSet activeMultiphysicsBcSet) {
    //Get the mechanical boundary condition set from the multiphysics set
    String mechanicalBcSetId = activeMultiphysicsBcSet.getMechanicalSetId();
    
    //Get the temperature variation loads
    FemLoading loading = ((ThermoMechanicalDataManager)dataManager).generateTempVarLoading();
    
    //Create a load case containing the temperature variation loads
    LoadCase lcase = ((ThermoMechanicalDataManager)dataManager).generateTempVarLoadCase(loading);
    
    //Add the load case to the current mechanical load combination
    ((ThermoMechanicalDataManager)dataManager).addTempVarLoadCaseToLoadCombination(mechanicalBcSetId, lcase);    
    
    //Fill the temperature into the element node maps
    ((ThermoMechanicalDataManager)dataManager).fillTemperatureOnElementNodes();
    
    //Return the label of this auxiliary load case for further removal
    return lcase.getLabel();       
  }
  
  private String solveMechanicalProblem(MultiphysicsSet activeMultiphysicsBcSet) {
    //Get the mechanical boundary condition set from the multiphysics set
    String mechanicalBcSetId = activeMultiphysicsBcSet.getMechanicalSetId();    
    
    //Reset the model before applying boundary conditions
    ((MultiphysicsSetuper)setuper).resetToDefaultValues();

    //Apply the mechanical boundary conditions
    this.applyBoundaryCondition(setuper, mechanicalBcSetId);

    //Solve the mechanical problem
    this.solveBcSet(mechanicalBcSetId, solution);  
    
    //Return the string of the mechanical set solved to aid in
    //the removal of the auxiliary load case created to contain
    //the temperature variation loading
    return mechanicalBcSetId;
  }
  
  private void applyInitialCondition(Setuper setuper, String thermalSetId) {
    String initialConditionSetId = dataManager.getConditions().getCombinationSet(thermalSetId).getInitialConditionSetId();
    setuper.applyInitialCondition(initialConditionSetId);
  }

  private void applyBoundaryCondition(Setuper setuper, String thermalSetId) {
    String boundaryConditionSetId = dataManager.getConditions().getCombinationSet(thermalSetId).getBoundaryConditionSetId();
    BoundaryConditionsSet activeBcSet = dataManager.getConditions().getBoundaryConditionSet(boundaryConditionSetId);
    setuper.applyBoundaryConditions(
        activeBcSet.getStateVarBcId(),
        activeBcSet.getDualVarBcId());
  }

  private void solveBcSet(String boundaryConditionLabel, Solution solution) {    
    BoundaryConditionsSet boundaryCondSet = 
        dataManager.getConditions().getBoundaryConditionSet(boundaryConditionLabel);
    LoadCombination lc = dataManager.getModel().getLoadCombination(boundaryCondSet.getDualVarBcId());
    solution.getAssembler().numberEquations();
    solution.setLoadCombination(lc);
    try {
      solution.execute();
      generateOutput(dataManager.getModel(),solution,lc);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public boolean isActivePhysicsThermal() {
    return activePhysics;
  }

  public ThermoMechanicalDataManager getDataManager() {
    return (ThermoMechanicalDataManager)dataManager;
  }

  public void setDataManager(ThermoMechanicalDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  
  public Solution getCurrentSolution() {
    if (activePhysics == THERMAL) {
      return ((ThermoMechanicalSolution)solution).getThermalSolution();
    } else {
      return ((ThermoMechanicalSolution)solution).getMechanicalSolution();
    } 
  }  

  @Override
  public Model getCurrentModel() {
    return this.dataManager.getModel();
  }

  @Override
  public Conditions getCurrentConditions() {
    return this.dataManager.getConditions();
  }

  @Override
  public void generateOutput(Model currentModel, Solution currentSolution, LoadCombination currentLc) {
    this.setChanged();
    SolutionOutputMessage solutionOutMes = new SolutionOutputMessage(currentModel, currentSolution, currentLc);
    if(activePhysics == THERMAL) {
      solutionOutMes.setOutputFileTypeString("-THERMAL-LOAD_COMBINATION-");
    } else {
      solutionOutMes.setOutputFileTypeString("-MECHANICAL-LOAD_COMBINATION-");
    }
    this.notifyObservers(solutionOutMes);   
  }


}
