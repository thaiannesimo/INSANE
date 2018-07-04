package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import datamanager.ThermoMechanicalDataManager;
import setuper.ThermalSetuper;
import setuper.ThermoMechanicalSetuper;

public class ThermoMechanicalSimulationManager extends SimulationManager {
  
  private static final boolean THERMAL = true;
  private static final boolean MECHANICAL = false;
  
  private boolean activePhysics;
  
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
    //Instantiate the data manager
    this.dataManager = new ThermoMechanicalDataManager();
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  
  @Override
  public void solve() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void generateOutput(Model currentModel, Solution currentSolution, LoadCombination currentLc) {
    // TODO Auto-generated method stub
    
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
  
  
  

}
