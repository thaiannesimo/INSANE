package br.ufmg.dees.insane.solution.globallocal.setuper.localsetuper;

import br.ufmg.dees.insane.solution.globallocal.simulationmanager.GlobalLocalSimulationManager;

/**
 * This class prepares (sets-up) a particularly model, known as local model, in the so-called
 * Global-Local Analysis.
 * 
 * <p>Basically, it builds the local model (when needed), configures it with any further specific
 * properties (depends upon the numerical method of the local problem) and applies the boundary
 * conditions for subsequent solution.
 * 
 * <p>*NOTE 1*: For each numerical method, a specific Setuper should be developed and ought to
 * implement this interface.
 * 
 * <p>*NOTE 2*: The class was originally conceived for a GFEM local model.
 * 
 * @author Humberto Monteiro
 *
 */
public abstract class LocalSetuper {
  
  /** The simulation manager. */ // Este parâmetro desaparecerá - HM
  protected GlobalLocalSimulationManager simulationManager;
  
  /**
   * Given a global model, this method extracts the local model to be solved later on. In a adaptive
   * Global-Local strategy, the local model building is performed inside the scope of this method.
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * 
   */
  public abstract void buildLocalProblem();

  /**
   * Each numerical method has its own particularities, so for each method a specific routine for
   * the configuration of the local problem is placed inside the scope of this method.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpLocalProblem();
  
  //Karla doutorado
  
  /**
   * Each numerical method has its own particularities, so for each method a specific routine for
   * the configuration of the local problem is placed inside the scope of this method.
   * 
   * @author Humberto Monteiro
   */
  public abstract void setUpLocalProblem2();
  
  //Karla doutorado
  
  public GlobalLocalSimulationManager getGlobalLocalSimulationManager() {
    return simulationManager;
  }

  public void setGlobalLocalSimulationManager(GlobalLocalSimulationManager glsm) {
    this.simulationManager = glsm;
  }
  
} // end class
