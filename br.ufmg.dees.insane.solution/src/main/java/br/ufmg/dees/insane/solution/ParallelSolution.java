package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.solution.datamanager.SolutionDataManager;

public abstract class ParallelSolution extends Solution {

  protected SolutionDataManager dataManager = new SolutionDataManager();
  
  public void setDataManager(SolutionDataManager dataManager) {
    this.dataManager = dataManager;
  }
  
  public SolutionDataManager getDataManager() {
    return this.dataManager;
  }
  
  public abstract void executeParallel() throws Exception;
  
  public abstract void setAssemblerParallel(ParallelAssembler asb);
  
  /**
   * 
   */
  public abstract void startParallelApplication();
}
