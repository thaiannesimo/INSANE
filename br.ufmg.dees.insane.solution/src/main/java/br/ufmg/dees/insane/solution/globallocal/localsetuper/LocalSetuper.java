package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;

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

public interface LocalSetuper {

  /**
   * Given a global model, this method extracts the local model to be solved later on. In a adaptive
   * Global-Local strategy, the local model building is performed inside the scope of this method.
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * 
   */
  public void buildLocalProblem();

  /**
   * Each numerical method has its own particularities, so for each method a specific routine for
   * the configuration of the local problem is placed inside the scope of this method.
   * 
   * @author Humberto Monteiro
   */
  public void setUpLocalProblem();

  /**
   * Sets the Global-Local Simulation Manager.
   * 
   * @author Gabriela Fonseca
   * 
   * @param gls The Global-Local Simulation Manager.
   *
   */
  public void setGlobalLocalStrategy(GlobalLocalStrategy gls);

  // /**
  // * Given a local model, this method applies its boundary conditions, extracted from the solution
  // * of the global problem.
  // *
  // * @author Humberto Monteiro
  // *
  // * @param gls The global-local solution manager.
  // */
  // public void applyBoundaryConditions(GlobalLocalStrategy gls);

} // end class
