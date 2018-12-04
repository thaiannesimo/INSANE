package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

public class ThermoMechanicalSolution extends MultiphysicsSolution{
  
  private static final long serialVersionUID = 1L;
  
  //Keys to change the active behavior
  public static boolean THERMAL = true;
  public static boolean MECHANICAL = false;
  
  private boolean activePhysics;
  
  //Inner references to both Solution classes
  private Solution thermalSolution;
  private Solution mechanicalSolution;
  
  /**
   * The empty constructor.
   */
  public ThermoMechanicalSolution() {
    super();
    this.activePhysics = THERMAL;
  }

  /**
   * The complete constructor.
   */
  public ThermoMechanicalSolution(Solution thermalSolution,
      Solution mechanicalSolution) {
    super();
    this.thermalSolution = thermalSolution;
    this.mechanicalSolution = mechanicalSolution;
    this.activePhysics = THERMAL;
  }
  
  /**
   * Set the mechanical solution of this solution object.
   * @param s The mechanical solution.
   */
  public void setMechanicalMultiphysicsSolution(Solution s) {
    this.mechanicalSolution = s;
  }

  /**
   * Set the thermal solution of this solution object.
   * @param am The thermal solution.
   */
  public void setThermalMultiphysicsSolution(Solution s) {
    this.thermalSolution = s;
  }

  /**
   * Get the thermal solution of this solution object.
   */
  public Solution getThermalSolution() {
    return thermalSolution;
  }

  /**
   * Get the mechanical solution of this solution object.
   */
  public Solution getMechanicalSolution() {
    return mechanicalSolution;
  }
  
  /**
   * Inform the user whether the active physics is the thermal or not.
   */
  public boolean isActivePhysicsThermal() {
    if (activePhysics == THERMAL) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Inform the user the active physics as a String.
   * @return The active physics.
   */
  public String getActivePhysics() {
    if (activePhysics == THERMAL) {
      return "THERMAL";
    } else {
      return "MECHANICAL";
    }
  }

  /**
   * Set the active physics. Use one of the static variables of this class as the parameter.
   * @param activePhysics The physics to be activated. 
   */
  public void setActivePhysics(boolean activePhysics) {
    this.activePhysics = activePhysics;
  }
  
  @Override
  public int getSolverType() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getSolverType();
    } else {
      return mechanicalSolution.getSolverType();
    }
  }
  
  public void setSolverType(int solverType) {
    if (activePhysics == THERMAL) {
      thermalSolution.setSolverType(solverType);
    } else {
      mechanicalSolution.setSolverType(solverType);
    }
  }
  
  public int getGlobalSolverType() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getGlobalSolverType();
    } else {
      return mechanicalSolution.getGlobalSolverType();
    }
  }
  
  public void setGlobalSolverType(int globalSolverType) {
    if (activePhysics == THERMAL) {
      thermalSolution.setGlobalSolverType(globalSolverType);
    } else {
      mechanicalSolution.setGlobalSolverType(globalSolverType);
    }
  }
  
  public int getLocalSolverType() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getLocalSolverType();
    } else {
      return mechanicalSolution.getLocalSolverType();
    }
  }
  
  public void setLocalSolverType(int localSolverType) {
    if (activePhysics == THERMAL) {
      thermalSolution.setLocalSolverType(localSolverType);
    } else {
      mechanicalSolution.setLocalSolverType(localSolverType);
    }
  }
  
  public int getGlobalLocalSolverType() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getGlobalLocalSolverType();
    } else {
      return mechanicalSolution.getGlobalLocalSolverType();
    }
  }
  
  public void setGlobalLocalSolverType(int globalLocalSolverType) {
    if (activePhysics == THERMAL) {
      thermalSolution.setGlobalLocalSolverType(globalLocalSolverType);
    } else {
      mechanicalSolution.setGlobalLocalSolverType(globalLocalSolverType);
    }
  }
  
  public int getGlobalLocalIterations() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getGlobalLocalIterations();
    } else {
      return mechanicalSolution.getGlobalLocalIterations();
    }
  }
  
  public void setGlobalLocalIterations(int globalLocalIterations) {
    if (activePhysics == THERMAL) {
      thermalSolution.setGlobalLocalIterations(globalLocalIterations);
    } else {
      mechanicalSolution.setGlobalLocalIterations(globalLocalIterations);
    }
  }
  
  public String getOutputFileIdentifier() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getOutputFileIdentifier();
    } else {
      return mechanicalSolution.getOutputFileIdentifier();
    }
  }
  
  public int getOutputSeqNumber() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getOutputSeqNumber();
    } else {
      return mechanicalSolution.getOutputSeqNumber();
    }
  }

  @Override
  public void execute() throws Exception {
    if (activePhysics == THERMAL) {
      thermalSolution.execute();
    } else {
      mechanicalSolution.execute();
    }
  }

  @Override
  public Assembler getAssembler() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getAssembler();
    } else {
      return mechanicalSolution.getAssembler();
    }
  }

  @Override
  public void setAssembler(Assembler assembler) {
    if (activePhysics == THERMAL) {
      thermalSolution.setAssembler(assembler);
    } else {
      mechanicalSolution.setAssembler(assembler);
    }    
  }

  @Override
  public void setAssemblerWithoutInit(Assembler assembler) {
    if (activePhysics == THERMAL) {
      thermalSolution.setAssemblerWithoutInit(assembler);
    } else {
      mechanicalSolution.setAssemblerWithoutInit(assembler);
    }      
  }

  @Override
  public LoadCombination getLoadCombination() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getLoadCombination();
    } else {
      return mechanicalSolution.getLoadCombination();
    }
  }

  @Override
  public ValueCombination getRestraintCombination() {
    if (activePhysics == THERMAL) {
      return thermalSolution.getRestraintCombination();
    } else {
      return mechanicalSolution.getRestraintCombination();
    }
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    if (activePhysics == THERMAL) {
      thermalSolution.setLoadCombination(loadCombination);
    } else {
      mechanicalSolution.setLoadCombination(loadCombination);
    }  
  }

  @Override
  public void setRestraintCombination(ValueCombination rc) {
    if (activePhysics == THERMAL) {
      thermalSolution.setRestraintCombination(rc);
    } else {
      mechanicalSolution.setRestraintCombination(rc);
    } 
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (activePhysics == THERMAL) {
      return thermalSolution.isCombinable(am);
    } else {
      return mechanicalSolution.isCombinable(am);
    }
  }

}
