package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

/**
 * This class runs a Nonlinear Global-Local analysis.
 * 
 * <p>In this simulation the global problem is considered
 * physically nonlinear. The increments and iterations are 
 * performed in the global problem, and the local problem, altough
 * has a 'inelastic' material type, is solved in a linear (secant) 
 * manner.
 * 
 * @author Humberto Monteiro
 *
 */
public class GlobalLocalPhysicallyNonlinear extends GlobalLocalStrategy {

  @Override
  public void solveGlobalProblem() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void solveLocalProblem() {
    // TODO Auto-generated method stub
    
  }

}
