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
import java.util.Observable;

import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.MultiphysicsSet;
import br.ufmg.dees.insane.initialconditions.InitialConditionSet;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.solution.QuasiStaticEquilibriumPath;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.ThermalDirectIntegration;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.scalarfunction.ScalarFunction;
import br.ufmg.dees.insane.util.scalarfunction.ScaledAndShiftedFunction;
import datamanager.ClonedModelsThermoMecDataManager;
import setuper.Setuper;
import simulationManagerMessages.SolutionOutputMessage;

/**
 * Simulation manager for singly physics/scale time-dependent thermomechanical FEM analysis.
 * This class triggers a mechanical solution between the time-steps of the time-dependent
 * thermal analysis.
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since December 2018
 */
public class TimeDepThermoMecSimManager extends ThermoMechanicalSimulationManager{
  
  private Setuper thermalSetuper;
  private Setuper mechanicalSetuper;
  //protected ThermalDirectIntegration thermalSolution;
  //protected QuasiStaticEquilibriumPath mechanicalSolution;
  //protected ClonedModelsThermoMecDataManager dataManager;
  private double currentTime, previousTime;
  private String originalLabel;
  private LoadCombination auxLc;
  private int contMec;
  
  public static final String THERMAL_SOLUTION = "THERMAL_SOLUTION";
  public static final String MECHANICAL_SOLUTION = "MECHANICAL_SOLUTION";
  public static final String THERMAL_SETUPER = "THERMAL_SETUPER";
  public static final String MECHANICAL_SETUPER = "MECHANICAL_SETUPER";
  public static final String DATA_MANAGER = "DATA_MANAGER";
  
  public static String getClassName() {
    return "TimeDepThermoMecSimManager";
    
  }
  
//  public void SetThermalSolution(Solution thermalSolution) {
//    this.thermalSolution = thermalSolution;
//    this.addSolution(THERMAL_SOLUTION, thermalSolution);
//  }
//  
//  public void SetMechanicalSolution(Solution mechanicalSolution) {
//    this.mechanicalSolution = mechanicalSolution;
//    this.addSolution(MECHANICAL_SOLUTION, mechanicalSolution);
//  }
  
  public Solution getThermalSolution() {
    return this.thermalSolution;
  }
  
  public Solution getMechanicalSolution() {
    return this.mechanicalSolution;
  }
  
  public void setThermalSetuper(Setuper setuper) {
    this.thermalSetuper = setuper;
    super.addSetuper(THERMAL_SETUPER, setuper);
  }
  
  public void setMechanicalSetuper(Setuper setuper) {
    this.mechanicalSetuper = setuper;
    super.addSetuper(MECHANICAL_SETUPER, setuper);
  }
  
  public ClonedModelsThermoMecDataManager getDataManager() {
    return ((ClonedModelsThermoMecDataManager)dataManager);
  }

  /**
   * Constructor.
   */
  public TimeDepThermoMecSimManager() {    
    super();
    this.initDataManager();
    currentTime = 0;
    previousTime = 0;
    contMec = 0;
  }
  
  protected void initDataManager() {
    //Instantiate the data manager
    this.dataManager = new ClonedModelsThermoMecDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }  

  @Override
  public void update(Observable o, Object arg) {
    //this method might be useful
  }
  
  private String getMechanicalCombinationLabel(MultiphysicsSet activeMultiphysicsBcSe) {
    //Get the mechanical combinations set label from the active multiphysics set
    String mechanicalCombSetId = activeMultiphysicsBcSet.getMechanicalSetId();
    
    //Get the mechanical combinations set (boundary + initial conditions)
    CombinationSet mechanicalCombinationSet = dataManager.getConditions().getCombinationSet(mechanicalCombSetId);
    
    //Get the mechanical boundary conditions Id
    String mecBcId = mechanicalCombinationSet.getBoundaryConditionSetId();
    
    //Get the boundary condition set
    BoundaryConditionsSet mecBcSet = dataManager.getConditions().getBoundaryConditionSet(mecBcId);
    
    //Get the dual var boundary condition id:
    return mecBcSet.getDualVarBcId();    
  }

  @Override //subir metodo ?
  protected void performThermoMechanicalSolution(MultiphysicsSet activeMultiphysicsBcSet) {
    //implementacao igual a da classe steady state. verificar se o metodo pode subir
    
    //This label will be used further to name the mechanical output files
    this.originalLabel = getMechanicalCombinationLabel(activeMultiphysicsBcSet);
    
    //Substitute the mechanical load combination by an equivalent where
    //the loadings can be automatically separated into constant and proportional loadingss.
    String mechanicalSetId = activeMultiphysicsBcSet.getMechanicalSetId();    
    CombinationSet mechanicalCombinationSet = dataManager.getConditions().getCombinationSet(mechanicalSetId);    
    this.mountAuxiliaryLoadCombination(mechanicalCombinationSet);    
    
    //Set the current time on the mechanical solution
    ((QuasiStaticEquilibriumPath)mechanicalSolution).setTime(currentTime);

    // Start the thermomechanical by the thermal analysis.
    // The mechanical solution will be called automatically after the thermal analysis
    // by the thermal solution observer.
    this.solveThermalProblem(activeMultiphysicsBcSet);   
  }

  @Override
  protected void resetEnvironment() {
     thermalSetuper.resetToDefaultValues(dataManager.getThermalModel());
     mechanicalSetuper.resetToDefaultValues(dataManager.getMechanicalModel());
     
     //remove the auxiliary mechanical load combination
     dataManager.getMechanicalModel().remove(auxLc);
  }

  
  //subir metodo!!! modificar o metodo da classe thermo-mechanical SM para atender a ambas as classes
  //ajustar parametros para unificar os métodos.
  @Override
  protected void solveThermalProblem(MultiphysicsSet activeMultiphysicsBcSet) {
  //Get the thermal boundary condition set label from the multiphysics set
    String thermalSetId = activeMultiphysicsBcSet.getThermalSetId();   
    
    //Get the thermal conditions set (boundary conditions + initial conditions)
    CombinationSet thermalCombSet = dataManager.getConditions().getCombinationSet(thermalSetId);
    
    //Start the thermo-mechanical soltion by the thermal analysis
    try {
      this.solveBoundaryAndInitialConditionsSet(thermalCombSet, thermalSetuper, dataManager.getThermalModel(), thermalSolution, dataManager.getConditions());
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  
  private void mountAuxiliaryLoadCombination(CombinationSet mechanicalCombinationSet) {
    //Get the mechanical boundary conditions Id
    String mecBcId = mechanicalCombinationSet.getBoundaryConditionSetId();
    
    //Get the boundary condition set
    BoundaryConditionsSet mecBcSet = dataManager.getConditions().getBoundaryConditionSet(mecBcId);
    
    LoadCombination lc = dataManager.getMechanicalModel().getLoadCombination(mecBcSet.getDualVarBcId());
    
    auxLc = new LoadCombination();
    LoadCase auxLoadcase;
    
    Iterator<LoadCase> loadCasesList = lc.getLoadCasesList().iterator();
    while (loadCasesList.hasNext()) {
      //Get the next load case
      auxLoadcase = loadCasesList.next();
      
      //Get the load case loading and the label
      
      String refLoadinglabel = auxLoadcase.getLabel();
      //FemLoading refLoading = dataManager.getMechanicalModel().getLoading(refLoadinglabel);
      
      //Total loading (t) = const (t) + prop(t)
      //where: const(t) = total (t - shift)
      //       prop (t) = total(t) - total(t- sift)
      //thus it is necessary to create three load cases:
      // total (t)
      // -1*total(t-shift)
      // total(t-shift)
        
      //Instantiate the equivalent load cases
      LoadCase endPropLoading = new LoadCase();
      LoadCase beginPropLoading = new LoadCase();
      LoadCase constantLoading = new LoadCase();
      
      //Set the loading on the auxiliary load cases
      //endPropLoading.setLoading(refLoading);
      //beginPropLoading.setLoading(refLoading);
      //constantLoading.setLoading(refLoading);
      
      //Set the label on the auxiliary load cases
      endPropLoading.setLabel(refLoadinglabel);
      beginPropLoading.setLabel(refLoadinglabel);
      constantLoading.setLabel(refLoadinglabel);
      
      //Separate the proportional from the constant load
      endPropLoading.setIsIncremental(true);
      beginPropLoading.setIsIncremental(true);
      constantLoading.setIsIncremental(false);
      
      //The auxiliary scalar functions
      ScaledAndShiftedFunction shifted = new ScaledAndShiftedFunction();
      ScaledAndShiftedFunction opositeOfShifted = new ScaledAndShiftedFunction();
      
      //Get the current load case scalar function
      ScalarFunction sf = auxLoadcase.getScalarFunction();
      
      //Calculate the time difference
      double timeShift = ((ThermalDirectIntegration)thermalSolution).getTimeStepLength();  
      
      //Set the reference to the original scalar function on the shifted scalar functions
      shifted.setScalarFunction(sf);
      opositeOfShifted.setScalarFunction(sf);

      //Set the time shift to separate the proportional load from the constant load
      shifted.setTimeShift(timeShift);
      opositeOfShifted.setTimeShift(timeShift);
      
      //Set the scaling factors
      shifted.setScalingFactor(1.0);
      opositeOfShifted.setScalingFactor(-1.0);
      
      //Set the scalar functions on the load cases
      endPropLoading.setScalarFunction(sf);
      beginPropLoading.setScalarFunction(opositeOfShifted);
      constantLoading.setScalarFunction(shifted);
      
      //Add the load cases to the auxiliary load combination
      auxLc.add(endPropLoading);
      auxLc.add(beginPropLoading);
      auxLc.add(constantLoading);
    }
    auxLc.setLabel(originalLabel + "_auxiliary");
    dataManager.getMechanicalModel().add(auxLc);    
    mecBcSet.setDualVarBcId(auxLc.getLabel());
  }

  @Override
  protected String solveMechanicalProblem(MultiphysicsSet activeMultiphysicsBcSet) {

    //Set the current time on the mechanical solution
    ((QuasiStaticEquilibriumPath)mechanicalSolution).setTime(currentTime);
    
    //Get the mechanical combinations set label from the active multiphysics set
    String mechanicalCombSetId = activeMultiphysicsBcSet.getMechanicalSetId();
    
    //Get the mechanical combinations set (boundary + initial conditions)
    CombinationSet mechanicalCombinationSet = dataManager.getConditions().getCombinationSet(mechanicalCombSetId);
 
    if(contMec > 0) {        
        System.out.println();
        System.out.println(contMec + "chamada direta:");
        System.out.println();
        try {
          ((QuasiStaticEquilibriumPath)mechanicalSolution).execute(currentTime);
          contMec++;
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
    } else {
    //solve the mechanical set
      try {
        System.out.println();
        System.out.println(contMec + "chamada via setuper:");
        System.out.println();
        this.solveBoundaryAndInitialConditionsSet(mechanicalCombinationSet, mechanicalSetuper, dataManager.getMechanicalModel(), mechanicalSolution, dataManager.getConditions());
        contMec++;
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
    }
    
    
    //Return the string of the mechanical set solved to aid in
    //the removal of the auxiliary load case created to contain
    //the temperature variation loading
    return mechanicalCombSetId;
  }

  @Override //SUBIR !!!
  protected void generateThermalOutputFile(Model thermalModel, Solution thermalSolution, LoadCombination thermaLc) {
    
    //Update the time auxiliary variables
    double[] timeVector = ((ThermalDirectIntegration)thermalSolution).getTimeVector();
    this.previousTime = timeVector[0];
    this.currentTime = timeVector[1];
    
    this.setChanged();
    SolutionOutputMessage solutionOutMes = new SolutionOutputMessage(thermalModel, thermalSolution, thermaLc);
    String timeString = String.valueOf(this.currentTime);
    timeString = timeString.replace('.','_');
    solutionOutMes.setOutputFileTypeString("-THERMAL-LOAD_COMBINATION_TIME_" + timeString + "-STEP-");
    this.notifyObservers(solutionOutMes);  
  }

  @Override //SUBIR !!!
  protected void generateMechanicalOutputFile(Model mechanicalModel, Solution mechanicalSolution,
      LoadCombination mechanicalLc) {
    this.setChanged();
    SolutionOutputMessage solutionOutMes = new SolutionOutputMessage(mechanicalModel, mechanicalSolution, mechanicalLc);
    String timeString = String.valueOf(this.currentTime);
    timeString = timeString.replace('.','_');
    solutionOutMes.setOutputFileTypeString("-MECHANICAL-LOAD_COMBINATION_TIME_" + timeString + "-STEP-");
    this.notifyObservers(solutionOutMes); 
  }

  @Override //SUBIR
  protected void removeAuxiliaryTempVarLoadCase(String tempVarLoadCaseLabel, String mechanicalBcSetId) {
    dataManager.removeTempVarLoadFromLoadComb(dataManager.getMechanicalModel(), tempVarLoadCaseLabel, mechanicalBcSetId);
    
  }

  @Override //SUBIR METODO !!!
  protected BoundaryConditionsSet getBoundaryConditionsSet(String bcSetId) {
    return dataManager.getConditions().getBoundaryConditionSet(bcSetId);
  }

  @Override //subir metodo
  protected InitialConditionSet getInitialConditionSet(String initialConditionId) {
    return dataManager.getConditions().getInitialConditionSet(initialConditionId);
  }

  @Override
  protected void setUp() {
    
    Model thermalModel = dataManager.getThermalModel();
    Model mechanicalModel = dataManager.getMechanicalModel();
    
    //Substitute each dual physics entity on each model by its
    //correspondent
    ((ClonedModelsThermoMecDataManager)dataManager).removeDuality();
    
    //Setup the thermal problem
    this.thermalSetuper.setUpAssembler(thermalModel, thermalSolution);
    dataManager.setThermalAssembler(thermalSolution.getAssembler());

    //Setup the mechanical model
    this.mechanicalSetuper.setUpAssembler(mechanicalModel, mechanicalSolution);
    dataManager.setMechanicalAssembler(mechanicalSolution.getAssembler());
  }  

  

}
