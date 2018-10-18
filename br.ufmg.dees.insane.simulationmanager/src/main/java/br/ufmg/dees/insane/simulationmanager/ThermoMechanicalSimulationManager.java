package br.ufmg.dees.insane.simulationmanager;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.ThermoMechanicalDataManager;
import setuper.Setuper;
import setuper.ThermalSetuper;
import setuper.ThermoMechanicalSetuper;
import simulationManagerMessages.SolutionOutputMessage;

public class ThermoMechanicalSimulationManager extends FemSimulationManager {

  private boolean activePhysics;
  private static final boolean THERMAL = true;
  private static final boolean MECHANICAL = false;

  //Local references
  private Solution thermalSolution;
  private Solution mechanicalSolution;
  private ThermalSetuper thermalSetuper;
  private ThermoMechanicalSetuper thermoMechanicalSetuper;
  private ThermoMechanicalDataManager dataManager;
  private ProblemDriver thermalProblemDriver;
  private ProblemDriver mechanicalProblemDriver;
  private AnalysisModel thermoMechanicalAnalysisModel;
  private AnalysisModel thermalGlobalAnalysisModel;
  private AnalysisModel mechanicalGlobalAnalysisModel;

  //Public keys
  public static final String THERMAL_SOLUTION = "THERMAL_SOLUTION";
  public static final String MECHANICAL_SOLUTION = "MECHANICAL_SOLUTION";
  public static final String THERMAL_SETUPER = "THERMAL_SETUPER";
  public static final String MECHANICAL_SETUPER = "MECHANICAL_SETUPER";
  public static final String DATA_MANAGER = "DATA_MANAGER";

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
    if (thermalSolution.getSolverType() == mechanicalSolution.getSolverType()) {
      Model model = dataManager.getModel();    
      Assembler assembler = Setuper.initAssembler(model, thermalSolution);
      thermalSolution.setAssembler(assembler);
      dataManager.setAssembler(assembler);
      mechanicalSolution.setAssemblerWithoutInit(assembler);
    }
  }


  protected void initSetupers() {
    //Instantiate the setupers
    this.thermalSetuper = new ThermalSetuper();
    super.addSetuper(THERMAL_SETUPER, thermalSetuper);
    this.thermoMechanicalSetuper = new ThermoMechanicalSetuper();
    super.addSetuper(MECHANICAL_SETUPER, thermoMechanicalSetuper);
  }

  protected void initDataManagers() {
    //Instantiate the data manager
    this.dataManager = new ThermoMechanicalDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  @Override
  public void solve() {
    this.solveCombinations();    
  }


  protected void solveCombinations() {

    MultiphysicsSet activeMultiphysicsBcSet;

    Iterator<MultiphysicsSet> multiphysicsBcSetIterator = dataManager.getConditions()
        .getBoundaryConditionsSetsList(Conditions.multiphysicsBcs).iterator();        

    while (multiphysicsBcSetIterator.hasNext()) {
      //Get the current multiphysics set
      activeMultiphysicsBcSet = multiphysicsBcSetIterator.next();

      //Set physics key to thermal
      this.activePhysics = THERMAL;

      //Get the thermal boundary condition set from the multiphysics set
      String thermalSetId = activeMultiphysicsBcSet.getThermalSetId();   

      //Set the environment to thermal
      this.setUp(thermalSetuper);
      
      //Reset the model before applying boundary conditions
      thermalSetuper.resetToDefaultValues(this);

      //Apply the thermal boundary conditions
      this.applyBoundaryCondition(thermalSetuper, thermalSetId);
      
      //Apply the thermal initial conditions
      this.applyInitialCondition(thermalSetuper, thermalSetId);

      //Solve the thermal problem
      this.solveBcSet(thermalSetId, thermalSolution);

      //Get the mechanical boundary condition set from the multiphysics set
      String mechanicalBcSetId = activeMultiphysicsBcSet.getMechanicalSetId();

      //Generate the temperature variation loads and get their label for further removal
      String tempVarLoadCaseLabel = dataManager.generateTempVarLoads(mechanicalBcSetId);
      
      //Fill the temperature into the element node maps
      dataManager.fillTemperatureOnElementNodes();

      //Set physics key to mechanical
      this.activePhysics = MECHANICAL;

      //Set the environment to mechanical
      this.setUp(thermoMechanicalSetuper);

      //Reset the model before applying boundary conditions
      thermoMechanicalSetuper.resetToDefaultValues(this);

      //Apply the mechanical boundary conditions
      this.applyBoundaryCondition(thermoMechanicalSetuper, mechanicalBcSetId);

      //Solve the mechanical problem
      this.solveBcSet(mechanicalBcSetId, mechanicalSolution);            

      //Remove the automatically created temperature variation load
      dataManager.removeTempVarLoadFromLoadComb(tempVarLoadCaseLabel, mechanicalBcSetId);
    }
  }
  
  private void applyInitialCondition(Setuper setuper, String thermalSetId) {
    String initialConditionSetId = dataManager.getConditions().getCombinationSet(thermalSetId).getInitialConditionSetId();
    setuper.applyInitialCondition(this, initialConditionSetId);
  }

  private void applyBoundaryCondition(Setuper setuper, String thermalSetId) {
    String boundaryConditionSetId = dataManager.getConditions().getCombinationSet(thermalSetId).getBoundaryConditionSetId();
    BoundaryConditionsSet activeBcSet = dataManager.getConditions().getBoundaryConditionSet(boundaryConditionSetId);
    setuper.applyBoundaryConditions(
        this,
        activeBcSet.getStateVarBcId(),
        activeBcSet.getDualVarBcId());
  }

  private void setUp(Setuper setuper) {
    setuper.setUp(this);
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
    return dataManager;
  }

  public void setDataManager(ThermoMechanicalDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  public Solution getThermalSolution() {
    return thermalSolution;
  }

  public void setThermalSolution(Solution thermalSolution) {
    this.thermalSolution = thermalSolution;
    super.addSolution(THERMAL_SOLUTION, thermalSolution);
  }

  public Solution getMechanicalSolution() {
    return mechanicalSolution;
  }

  public void setMechanicalSolution(Solution mechanicalSolution) {
    this.mechanicalSolution = mechanicalSolution;
    super.addSolution(MECHANICAL_SOLUTION, mechanicalSolution);
  }

  public ProblemDriver getThermalProblemDriver() {
    return thermalProblemDriver;
  }

  public void setThermalProblemDriver(ProblemDriver thermalProblemDriver) {
    this.thermalProblemDriver = thermalProblemDriver;
  }

  public ProblemDriver getMechanicalProblemDriver() {
    return mechanicalProblemDriver;
  }

  public void setMechanicalProblemDriver(ProblemDriver mechanicalProblemDriver) {
    this.mechanicalProblemDriver = mechanicalProblemDriver;
  }

  public AnalysisModel getThermalGlobalAnalysisModel() {
    return thermalGlobalAnalysisModel;
  }

  public void setThermalGlobalAnalysisModel(AnalysisModel thermalGlobalAnalysisModel) {
    this.thermalGlobalAnalysisModel = thermalGlobalAnalysisModel;
  }

  public AnalysisModel getMechanicalGlobalAnalysisModel() {
    return mechanicalGlobalAnalysisModel;
  }

  public void setMechanicalGlobalAnalysisModel(AnalysisModel mechanicalGlobalAnalysisModel) {
    this.mechanicalGlobalAnalysisModel = mechanicalGlobalAnalysisModel;
  }

  public AnalysisModel getThermoMechanicalAnalysisModel() {
    return thermoMechanicalAnalysisModel;
  }

  public void setThermoMechanicalAnalysisModel(AnalysisModel thermoMechanicalAnalysisModel) {
    this.thermoMechanicalAnalysisModel = thermoMechanicalAnalysisModel;
  }

  public Solution getCurrentSolution() {
    if (activePhysics == THERMAL) {
      return this.thermalSolution;
    } else {
      return this.mechanicalSolution;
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
