package br.ufmg.dees.insane.solution.globallocal.setuper.globalsetuper;

import br.ufmg.dees.insane.solution.globallocal.setuper.Setuper;
import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;

/**
 * This class prepares (sets-up) a particularly model, known as global model, in the so-called
 * Global-Local Analysis.
 * 
 * <p>The class is needed when we're dealing with a 3 stage global-local analysis, i.e., when the
 * solution of the local problem is incorporated in the global (enrichment of GFEM, or other
 * PU-enriched method). So it is necessary to prepare the global modal to be solved in the third
 * stage.
 * 
 * <p>*NOTE*: The class was originally conceived for a GFEM global model.
 * 
 * @author Humberto Monteiro
 *
 */
public abstract class GlobalSetuper {
  
  /** The simulation manager. */ // Este parâmetro desaparecerá - HM
  protected GlobalLocalSimulationManager simulationManager;
  
  /**
   * Each numerical method has its own particularities, so for each model type a specific routine
   * for the configuration of the initial global problem is placed inside the scope of this method.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpGlobalProblem();

  /**
   * Each numerical method has its own particularities, so for each model type a specific routine
   * for the configuration of the global enriched problem is placed inside the scope of this method.
   * 
   * <p>The method is designed for 3 stage global-local analysis, and the extraction of the global
   * enrichment goes here.
   * 
   * @author Gabriela Fonseca
   */
  public abstract void setUpEnrichedGlobalProblem();
  
  public GlobalLocalSimulationManager getGlobalLocalSimulationManager() {
    return simulationManager;
  }

  public void setGlobalLocalSimulationManager(GlobalLocalSimulationManager glsm) {
    this.simulationManager = glsm;
  }

} // end class
