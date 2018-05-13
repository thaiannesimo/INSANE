//package br.ufmg.dees.insane.solution.globallocal.solutionmanager;
//
//import br.ufmg.dees.insane.assembler.Assembler;
//import br.ufmg.dees.insane.assembler.GFemAssembler;
//import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
//import br.ufmg.dees.insane.materialmedia.material.Material;
//import br.ufmg.dees.insane.model.Model;
//import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
//import br.ufmg.dees.insane.model.mesostructuremodel.setuper.Setuper;
//import br.ufmg.dees.insane.model.modeldatamanager.GlobalLocalDataManager;
//import br.ufmg.dees.insane.model.modeldatamanager.ParticleDataManager;
//import br.ufmg.dees.insane.solution.SteadyState;
//import br.ufmg.dees.insane.solution.globallocal.globalsetuper.GlobalProblemSetuperGFem;
//import br.ufmg.dees.insane.solution.globallocal.localsetuper.LocalSetuperGfem;
//import br.ufmg.dees.insane.util.linearalgebra.IVector;
//
//import java.util.ArrayList;
//import java.util.Observable;
//import java.util.Observer;
//
//public class GlobalLocalLinearWithHeterogeneity extends Observable implements Observer {
//  
//  // # BEGIN ATTRIBUTES #
//
//  /** The data manager (the link between different models). */
//  private GlobalLocalDataManager globalLocalDataManager;
//
//  /** GlobalProblemSetuperGFem (prepares the global model). */
//  private GlobalProblemSetuperGFem globalSetuper;
//
//  /** LocalSetuperGfem (builds and prepares the local adaptive model). */
//  private LocalSetuperGfem localSetuper;
//  
//  private Setuper heterogeneitySetuper;
//  
//  private ParticleDataManager particleDataManager;
//  
//  ArrayList<Object> telegram = new ArrayList<Object>();
//
//  // # END ATTRIBUTES #
//
//  // # BEGIN METHODS #
//
//  /**
//   * This method runs the 3 stages of a Linear Global-Local analysis.
//   * 
//   * @author Gabriela Fonseca
//   */
//  public void execute() {
//
//    this.solveGlobalProblem();
//    
//    this.setChanged();
//    this.hasChanged();
//    this.notifyObservers(telegram);
//    telegram.clear();
//    
//    this.solveLocalProblem();
//    
//    this.setChanged();
//    this.hasChanged();
//    this.notifyObservers(telegram);
//    telegram.clear();
//    
//    this.solveEnrichedGlobalProblem();
//    
//    this.setChanged();
//    this.hasChanged();
//    this.notifyObservers(telegram);
//
//  }
//
//  /**
//   * Runs the first stage of a Linear Global-Local analysis.
//   * 
//   * @author Gabriela Fonseca
//   */
//  public void solveGlobalProblem() {
//
//    System.out.println("\n \nSolving Global Problem");
//
//    globalSetuper.setUpGlobalProblem();
//    Model globalModel = globalLocalDataManager.getGlobalModel();
//    //---
//    globalModel.addObserver(this);
//    //---
//    Assembler globalAssembler = null;
//    globalAssembler = new GFemAssembler();
//    globalAssembler.setModel(globalModel);
//
//    SteadyState steadyState = new SteadyState();
//    steadyState.setAssembler(globalAssembler);
//    steadyState.setLoadCombination(globalModel.getLoadCombination("lcomb"));
//    steadyState.setSolverType(globalSetuper.getGlobalSolverType());
//    //---
//    steadyState.addObserver(this);
//    //---
//
//    try {
//
//      steadyState.execute();
//      //---
//      steadyState.update(steadyState, "");
//      //---
//
//      IVector displacements = globalAssembler.getXu();
//      System.out.println("Displacements: \n" + displacements);
//
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
//  }
//
//  /**
//   * Runs the second stage of a Linear Global-Local analysis.
//   * 
//   * @author Gabriela Fonseca
//   */
//  public void solveLocalProblem() {
//
//    System.out.println("\n \nSolving Local Problem");
//
//    // Considering only one local Model
//    localSetuper.buildLocalModel();
//    GFemModel localModel = (GFemModel) globalLocalDataManager.getLocalModelsList().get(0);
//    
//    //--- 
//    localModel.addObserver(this);
//    
//    Material mat2 = Material.createInstance("LinearElasticIsotropic");
//    mat2.setLabel("aggr");
//    mat2.setMaterialValues(Material.ELASTICITY, 500000);
//    mat2.setMaterialValues(Material.POISSON, 0.2);
//    PrescribedDegeneration deg2 = new PrescribedDegeneration();
//    deg2.setThickness(1.0);
//    deg2.setMaterial(mat2);
//    deg2.setOriginalLabel("dAggr");
//    localModel.add(deg2);
//    
//    particleDataManager.setModel(localModel);
//    particleDataManager.setHalfEdgeDataStructure(globalLocalDataManager.getModelHalfEdgeDataStructure(localModel));
//    particleDataManager.init();
//    heterogeneitySetuper.setUp(localModel, particleDataManager);
//    //---
//    
//    localSetuper.setUpLocalModel();
//
//    Assembler localAssembler = null;
//    localAssembler = new GFemAssembler();
//    localAssembler.setModel(localModel);
//
//    SteadyState steadyState = new SteadyState();
//    steadyState.setAssembler(localAssembler);
//    steadyState.setLoadCombination(localModel.getLoadCombination("lcomb"));
//    steadyState.setSolverType(localSetuper.getLocalSolverType());
//    //---
//    steadyState.addObserver(this);
//    //---
//    
//    try {
//
//      steadyState.execute();
//      //---
//      steadyState.update(steadyState, "");
//      //---
//
//      IVector displacements = localAssembler.getXu();
//      System.out.println("Displacements: \n" + displacements);
//
//      IVector forc = localAssembler.getFp();
//      double strainEnergy = (displacements.dot(forc)) / 2;
//      System.out.println("StrainEnergyXuFp = " + strainEnergy);
//
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
//
//  }
//
//  /**
//   * Runs the third stage of a Linear Global-Local analysis.
//   * 
//   * @author Gabriela Fonseca
//   */
//  public void solveEnrichedGlobalProblem() {
//
//    System.out.println("\n \nSolving Enriched Global Problem");
//
//    globalSetuper.setUpEnrichedGlobalProblem();
//    Model globalModel = globalLocalDataManager.getGlobalModel();
//
//    Assembler globalAssembler = null;
//    globalAssembler = new GFemAssembler();
//    globalAssembler.setModel(globalModel);
//
//    SteadyState steadyState = new SteadyState();
//    steadyState.setAssembler(globalAssembler);
//    steadyState.setLoadCombination(globalModel.getLoadCombination("lcomb"));
//    steadyState.setSolverType(globalSetuper.getGlobalSolverType());
//    //---
//    steadyState.addObserver(this);
//    //---
//
//    try {
//
//      steadyState.execute();
//      //---
//      steadyState.update(steadyState, "");
//      //---
//
//      IVector displacements = globalAssembler.getXu();
//      System.out.println("Displacements: \n" + displacements);
//
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
//
//  }
//
//  // # END METHODS #
//
//  // # BEGIN GETTERS AND SETTERS #
//  public GlobalLocalDataManager getGlobalLocalDataManager() {
//    return globalLocalDataManager;
//  }
//
//  public void setGlobalLocalDataManager(GlobalLocalDataManager globalLocalDataManager) {
//    this.globalLocalDataManager = globalLocalDataManager;
//  }
//
//  public GlobalProblemSetuperGFem getGlobalSetuper() {
//    return globalSetuper;
//  }
//
//  public void setGlobalSetuper(GlobalProblemSetuperGFem globalSetuper) {
//    this.globalSetuper = globalSetuper;
//  }
//
//  public LocalSetuperGfem getLocalSetuper() {
//    return localSetuper;
//  }
//
//  public void setLocalSetuper(LocalSetuperGfem localSetuper) {
//    this.localSetuper = localSetuper;
//  }
//  
//  public Setuper getHeterogeneitySetuper() {
//    return heterogeneitySetuper;
//  }
//
//  public void setHeterogeneitySetuper(Setuper heterogeneitySetuper) {
//    this.heterogeneitySetuper = heterogeneitySetuper;
//  }
//
//  public ParticleDataManager getParticleDataManager() {
//    return particleDataManager;
//  }
//
//  public void setParticleDataManager(ParticleDataManager particleDataManager) {
//    this.particleDataManager = particleDataManager;
//  }
//
//  @Override
//  public void update(Observable model, Object arg) {
//    telegram.add(model);
//  }
//  
//  
//
//
//  // # END GETTERS AND SETTERS #
//
//}
