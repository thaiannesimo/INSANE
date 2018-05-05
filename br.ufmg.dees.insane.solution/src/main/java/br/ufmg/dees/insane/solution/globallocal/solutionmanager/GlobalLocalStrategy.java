package br.ufmg.dees.insane.solution.globallocal.solutionmanager;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalProblemSetuper;
import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalProblemSetuper;

/**
 * This class is the manager of a Global-Local solution process.
 * 
 * <p>It is responsible for triggering the solution of each model (the
 * global and the local(s) one(s)) and for performing the communication
 * between each set of Solution's (i.e., the classes which prepare and 
 * solve the global and the local problem).
 * 
 * <p>All the solution-type informations are exchanged within the scope
 * of this class.
 * 
 * @author Humberto Monteiro
 *
 */
public abstract class GlobalLocalStrategy {
  /* "There are the possibility of more than one local model, so the local 
   * attributes should be replaced by a list of each attribute object." - HM
   */ 
  /** The global Model. */
  private Model globalModel; // "maybe it will disappear" - HM
  
  /** The local Model. */
  private Model localModel; // maybe it will disappear" - HM
  
  /** The Global Local Data Manager (manages model-type data). */
  private GlobalLocalDataManager dataManager; 
  // "Maybe it's enough just a GLDM instead of Models" - HM
  
  /** The Assembler of the global model. */
  private Assembler globalAssembler;
  
  /** The Assembler of the local model. */
  private Assembler localAssembler;
  
  /** The Solution of the global model. */
  private Solution globalSolution;
  
  /** The Solution of the local model. */
  private Solution localSolution; 
  
  /** The Setuper of the global model (prepares the global problem for the solution). */
  private GlobalProblemSetuper globalSetuper;
  
  /** The Setuper of the local model (prepares the local problem for the solution). */
  private LocalProblemSetuper localSetuper;
    
  // # BEGIN CLASS METHODS #
  /**
   * Triggers the solution of the global model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void solveGlobalProblem();

  /**
   * Triggers the solution of the local model.
   * 
   * @author Humberto Monteiro
   */
  public abstract void solveLocalProblem();
  
  /**
   * Prepares the global model for the solution.
   * 
   * @author Humberto Monteiro
   */
  public void setUpGlobalProblem() {
    this.globalSetuper.setUpGlobalProblem(this);
  }
  
  /**
   * Prepares the local model for the solution.
   * 
   * @author Humberto Monteiro
   */
  public void setUpLocalProblem() {
    this.localSetuper.setUpLocalProblem(this);
  }
  // # END CLASS METHODS #

  // # BEGIN GETTERS AND SETTERS #
  public Model getGlobalModel() {
    return globalModel;
  }
  
  public void setGlobalModel(Model globalModel) {
    this.globalModel = globalModel;
  }

  public Model getLocalModel() {
    return localModel;
  }

  public void setLocalModel(Model localModel) {
    this.localModel = localModel;
  }

  public GlobalLocalDataManager getDataManager() {
    return dataManager;
  }

  public void setDataManager(GlobalLocalDataManager dataManager) {
    this.dataManager = dataManager;
  }

  public Assembler getGlobalAssembler() {
    return globalAssembler;
  }

  public void setGlobalAssembler(Assembler globalAssembler) {
    this.globalAssembler = globalAssembler;
  }

  public Assembler getLocalAssembler() {
    return localAssembler;
  }

  public void setLocalAssembler(Assembler localAssembler) {
    this.localAssembler = localAssembler;
  }

  public Solution getGlobalSolution() {
    return globalSolution;
  }

  public void setGlobalSolution(Solution globalSolution) {
    this.globalSolution = globalSolution;
  }

  public Solution getLocalSolution() {
    return localSolution;
  }

  public void setLocalSolution(Solution localSolution) {
    this.localSolution = localSolution;
  }
  
//  public GlobalProblemSetuper getGlobalSetuper() {
//    return globalSetuper;
//  }

  public void setGlobalSetuper(GlobalProblemSetuper globalSetuper) {
    this.globalSetuper = globalSetuper;
  }

  public LocalProblemSetuper getLocalSetuper() {
    return localSetuper;
  }

  public void setLocalSetuper(LocalProblemSetuper localSetuper) {
    this.localSetuper = localSetuper;
  }
  // # END GETTERS AND SETTERS #

} // end class
