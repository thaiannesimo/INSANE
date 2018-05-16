package br.ufmg.dees.insane.solution.globallocal.simulationmanager;

import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setuper;
import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class GlobalLocalLinearWithHeterogeneitySimulationManager extends GlobalLocalLinearSimulationManager implements Observer {

  //# BEGIN ATTRIBUTES #

  private Setuper heterogeneitySetuper;

  private ParticleDataManager particleDataManager;

  ArrayList<Object> telegram = new ArrayList<Object>();

  // # END ATTRIBUTES #

  // # BEGIN METHODS #

  /**
   * This method runs the 3 stages of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void execute() {
    this.solveGlobalProblem();
    sendMessageAndEraseIt();
    this.solveLocalProblem();
    sendMessageAndEraseIt();
    this.solveEnrichedGlobalProblem();
    sendMessage();
  }

  /**
   * Sends a message to the observers.
   */
  private void sendMessage() {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(telegram);
  }
  
  /**
   * Sends a message to the observers and then erase it. 
   */
  private void sendMessageAndEraseIt() {
    this.setChanged();
    this.hasChanged();
    this.notifyObservers(telegram);
    telegram.clear();
  }

  /**
   * Runs the first stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */ 
  public void solveGlobalProblem() {

    System.out.println("\nSolving Global Problem");

    this.setUpGlobalProblem();
    
    Model globalModel = globalLocalDataManager.getGlobalModel();
    //---
    globalModel.addObserver(this);
    //---
    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    //---
    globalSolution.addObserver(this);
    //---

    try {

      globalSolution.execute();
      //---
      globalSolution.update(globalSolution, "");
      //---

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Runs the second stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveLocalProblem() {

    System.out.println("\nSolving Local Problem");

    this.setUpLocalProblem();
    
    
    //Considering only one local Model
    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
    //--- 
    localModel.addObserver(this);
    //---
    
    localAssembler.setModel(localModel);

    localSolution.setAssembler(localAssembler);
    localSolution.setLoadCombination(localModel.getLoadCombination("lcomb"));
    //---
    localSolution.addObserver(this);
    //---
    
    try {

      localSolution.execute();
      //---
      localSolution.update(localSolution, "");
      //---

      IVector displacements = localAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

      IVector forc = localAssembler.getFp();
      double strainEnergy = (displacements.dot(forc)) / 2;
      System.out.println("StrainEnergyXuFp = " + strainEnergy);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  /**
   * Runs the third stage of a Linear Global-Local analysis.
   * 
   * @author Gabriela Fonseca and Humberto Monteiro
   */
  public void solveEnrichedGlobalProblem() {

    System.out.println("\nSolving Enriched Global Problem");

    this.setUpEnrichedGlobalProblem();
    
    Model globalModel = globalLocalDataManager.getGlobalModel();

    globalAssembler.setModel(globalModel);

    globalSolution.setAssembler(globalAssembler);
    globalSolution.setLoadCombination(globalModel.getLoadCombination("lcomb"));
    //---
    globalSolution.addObserver(this);
    //---

    try {

      globalSolution.execute();
      //---
      globalSolution.update(globalSolution, "");
      //---

      IVector displacements = globalAssembler.getXu();
      System.out.println("Displacements: \n" + displacements);

    } catch (Exception e) {
      e.printStackTrace();
    }

  }

  // # END METHODS #

  // # BEGIN GETTERS AND SETTERS #

  public Setuper getHeterogeneitySetuper() {
    return heterogeneitySetuper;
  }

  public void setHeterogeneitySetuper(Setuper heterogeneitySetuper) {
    this.heterogeneitySetuper = heterogeneitySetuper;
  }

  public ParticleDataManager getParticleDataManager() {
    return particleDataManager;
  }

  public void setParticleDataManager(ParticleDataManager particleDataManager) {
    this.particleDataManager = particleDataManager;
  }

  @Override
  public void update(Observable model, Object arg) {
    telegram.add(model);
  }
  
  @Override
  public void setUpGlobalProblem() {
    globalSetuper.setUpGlobalProblem();
  }

  @Override
  public void setUpLocalProblem() {
    localSetuper.buildLocalProblem();
    localSetuper.setUpLocalProblem();
    //---
    Material mat2 = Material.createInstance("LinearElasticIsotropic");
    mat2.setLabel("aggr");
    mat2.setMaterialValues(Material.ELASTICITY, 500000);
    mat2.setMaterialValues(Material.POISSON, 0.2);
    PrescribedDegeneration deg2 = new PrescribedDegeneration();
    deg2.setThickness(1.0);
    deg2.setMaterial(mat2);
    deg2.setOriginalLabel("dAggr");
    
    Model localModel = globalLocalDataManager.getLocalModelsList().get(0);
    
    localModel.add(deg2);
    particleDataManager.setModel(localModel);
    particleDataManager.setHalfEdgeDataStructure(globalLocalDataManager.getModelHalfEdgeDataStructure(localModel));
    particleDataManager.init();
    heterogeneitySetuper.setUp(localModel, particleDataManager);
  }

  @Override
  public void setUpEnrichedGlobalProblem() {
    globalSetuper.setUpEnrichedGlobalProblem();
  }

  // # END GETTERS AND SETTERS #

}
