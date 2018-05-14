package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalSetuper;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuper;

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

  @Override
  public void execute() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public GlobalLocalDataManager getGlobalLocalDataManager() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public LocalSetuper getLocalProblemSetuper() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public GlobalSetuper getGlobalProblemSetuper() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setGlobalLocalDataManager(GlobalLocalDataManager gldm) {
    // TODO Auto-generated method stub
    
  }

}
