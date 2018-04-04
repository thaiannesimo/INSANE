package br.ufmg.dees.insane.solution.globallocal.localsetuper;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.solution.globallocal.solutionmanager.GlobalLocalStrategy;

/**
 * This class prepares (sets-up) a GFEM Model, known as
 * local model, in the so-called Global-Local Analysis.
 * 
 * @see LocalProblemSetuper
 * 
 * @author Humberto Monteiro
 *
 */
public class LocalSetuperGfem implements LocalProblemSetuper {

  @Override
  public Model buildLocalProblem(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setUpLocalProblem(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void applyBoundaryConditions(GlobalLocalStrategy gls) {
    // TODO Auto-generated method stub
    
  }

} // end class
