package br.ufmg.dees.insane.solution.globallocal.globalsetuper;

import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;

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
public interface GlobalSetuper {

  /**
   * Each numerical method has its own particularities, so for each model type a specific routine
   * for the configuration of the initial global problem is placed inside the scope of this method.
   * 
   * @author Humberto Monteiro
   */
  public void setUpGlobalProblem();

  /**
   * Each numerical method has its own particularities, so for each model type a specific routine
   * for the configuration of the global enriched problem is placed inside the scope of this method.
   * 
   * <p>The method is designed for 3 stage global-local analysis, and the extraction of the global
   * enrichment goes here.
   * 
   * @author Gabriela Fonseca
   */
  public void setUpEnrichedGlobalProblem();

  /** Sets the Global-Local Simulation Manager.
   * 
   * @author Gabriela Fonseca
   * 
   * @param gls The Global-Local Simulation Manager.
   */
  public void setGlobalLocalStrategy(GlobalLocalStrategy gls);
  
  
} // end class
