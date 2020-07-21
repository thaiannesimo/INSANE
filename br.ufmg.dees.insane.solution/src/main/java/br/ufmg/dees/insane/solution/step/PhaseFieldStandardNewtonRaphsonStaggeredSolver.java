package br.ufmg.dees.insane.solution.step;

public class PhaseFieldStandardNewtonRaphsonStaggeredSolver extends StandardNewtonRaphson{

  
  public void execute() throws Exception {
    
//    for() {
      super.execute();
//      for() {
        //iteracoes pF
        this.currentIteration = 2;
//      }
      this.residue();
//    }
  }
  
  
}
