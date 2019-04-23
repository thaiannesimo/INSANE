package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.solution.datamanager.DataManager;

public abstract class ParallelSolution extends Solution {

  protected DataManager dataManager = new DataManager();
  
  public void setDataManager(DataManager dataManager) {
    this.dataManager = dataManager;
  }
  
  public DataManager getDataManager() {
    return this.dataManager;
  }
  
  public abstract void executeParallel() throws Exception;
  
  public abstract void setAssemblerParallel(ParallelAssembler asb);
}
