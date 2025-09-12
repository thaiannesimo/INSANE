package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MultiscaleDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import simulationManagerMessages.SolutionOutputMessage;

public class MultiscaleSimulationManager extends SinglePhysicsSimulationManager {

  private int numberOfThreads = 1;

  /**
   * Constructor.
   */
  public MultiscaleSimulationManager() {
    super();
  }

  public MultiscaleDataManager getDataManager() {
    return (MultiscaleDataManager) dataManager;
  }

  public void setDataManager(MultiscaleDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }

  /**
   * Instantiate a default data manager for multiscale problems.
   */
  protected void initDataManager() {
    // Instantiate the data manager
    this.dataManager = new MultiscaleDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }

  /**
   * Get the setuper on this simulation manager object
   * 
   * @param setuper
   */

  public SinglePhysicsMultiscaleSetuper getSetuper() {
    return (SinglePhysicsMultiscaleSetuper) setuper;
  }

  public void setUpMicro() {
    for (Element element : dataManager.getModel().getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        
        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
        
        String key = dg.getLabel();
        Model model = dataManager.getModel(key);
        this.setuper.setUpAssembler(model, this.getSolution(key));
        ((MultiscaleDataManager) this.dataManager).setMicroscaleAssembler(key, this.getSolution(key).getAssembler());
        initHomogenizationFlag(model);
        initHomogenizedVariables(dg, model, this.getSolution(key));
        initNodeKeys(model);
      }
    }
  }

  private void initHomogenizationFlag(Model microModel) {
    for (Element e : microModel.getElementsList()) {
      e.setHomogenizationFlag(true);
      e.setLastEquilibriumHomogenizationFlag(true);
    }
  }

  private void initHomogenizedVariables(Degeneration dg, Model microModel, Solution microSolution) {
    try {
      HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
      SinglePhysicsMultiscaleSetuper setuper = this.getSetuper();
      IMatrix c = setuper.getHomogenizedConstitutiveMatrix(microModel, microSolution);
      IMatrix cPf = setuper.getHomogenizedPfConstitutiveMatrix(microModel, microSolution);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, cPf);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, new IVector(microModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables()));
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, new IVector(microModel.getGlobalAnalysisModel().getDominion()));
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, 0.0);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.PHI_HOMOG, 0.0);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  private void initNodeKeys(Model model) {
    for (Node node : model.getNodesList()) {
      DoublePointValues pv = new DoublePointValues();
      pv.addPointValue(0.0);
      DoublePointValues pv2 = new DoublePointValues();
      pv2.addPointValue(0.0);
      pv2.addPointValue(0.0);
      node.setNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE, pv);
      node.setNodeValues(Node.EQUILIBRIUM_STATE_VARIABLE, pv2);
    }
  }

  private void downscaleDisplacements() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for (Element e : macroModel.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        IVector def = e.getPointInternalVariables(dg);

        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());
        // Reset
        stp.resetDpToDefaultValues(microModel);
        stp.resetHomogenizationFlagToDefaultValues(microModel);
        for (Node node : boundary) {
          // Displacement
          IVector displacement = stp.getBoundaryDisplacement(e.getAnalysisModel(), def, node.getPoint(), center);

          DoublePointValues dpv = new DoublePointValues();
          for (int i = 0; i < displacement.getSize(); i++) {
            dpv.addPointValue(displacement.getElement(i));
          }
          node.setNodeValues(Node.STATE_VARIABLE, dpv);
        }
      } // end of macromodel degenerations (each dg has an associated
        // micromodel)
    } // end of macromodel elements
  }

  private void downscalePhaseField() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for (Element e : macroModel.getElementsList()) {
      ((PhaseFieldPhysicallyNonLinear) e.getProblemDriver()).updatePfConstitutiveVariables(e);
      for (Degeneration dg : e.getDegenerations()) {
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());

        // Reset
        // stp.resetToDefaultValues(microModel);
        stp.resetPfToDefaultValues(microModel);

//        for (Node node : boundary) {
//          // Phase-Field
//          double phi = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI);
//          double phiX = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_X);
//          double phiY = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_Y);
//          IVector nablaPhi = new IVector(2);
//          nablaPhi.setElement(0, phiX);
//          nablaPhi.setElement(1, phiY);
//          double nodePhi = stp.getBoundaryPhaseField(e.getAnalysisModel(), phi, nablaPhi, node, center);
//
//          nodePhi = checkBoundedness(nodePhi);
//          nodePhi = checkIrreversibility(nodePhi, node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE));
//
//          BooleanPointValues bpv = new BooleanPointValues();
//          bpv.addPointValue(true);
//
//          DoublePointValues dpv = new DoublePointValues();
//          dpv.addPointValue(nodePhi);
//
//          node.setNodeValues(Node.ADDITIONAL_RESTRAINTS, bpv);
//          node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, dpv);
//          node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
//
//        }

      } // end of macromodel degenerations (each dg has an associated
        // micromodel)
    } // end of macromodel elements
  }

  private double checkBoundedness(Double phi) {

    if (phi < 0) {
      return 0;
    } else if (phi > 1) {
      return 1;
    } else {
      return phi;
    }
  }

  private double checkIrreversibility(Double phi, PointValues equilibriumPhi) {

    if (phi < equilibriumPhi.getDoublePointValue(0)) {
      return equilibriumPhi.getDoublePointValue(0);
    } else {
      return phi;
    }

  }
  
  private void runMicroscaleModels(String variable) {
    int numThreads = this.getNumberOfThreads();
    ExecutorService executor = Executors.newFixedThreadPool(numThreads);
    Semaphore semaphore = new Semaphore(numThreads);

    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();

    for (Element e : model.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        semaphore.acquireUninterruptibly();
        String key = dg.getLabel();

        executor.submit(() -> {
          try {
            runMicroscaleModel(variable, key);
          } finally {
            semaphore.release();
          }
        });
      }
    }

    // Espera todas as tarefas finalizarem
    executor.shutdown();
    try {
      if (!executor.awaitTermination(12, TimeUnit.HOURS)) {
        System.err.println("Tempo excedido.");
        executor.shutdownNow();
      }
    } catch (InterruptedException e) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
      e.printStackTrace();
    }

    System.out.println("Todos os micromodelos foram resolvidos!");
  }
  
  private void runMicroscaleModel(String variable, String key) {
    System.out.println("Solving model: " + key);
    StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
    if (variable.equals("Displacements")) {
      solveDisplacements(solution);
    } else if (variable.equals("PhaseField")) {
      solvePhaseField(solution);
    }
  }

  private void solveDisplacements(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();
      step.setProportionalLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setConstantLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setIterativeStrategy(new LoadControl());
      var st = ((StaticEquilibriumPath) this.getSolution()).getStep().getSolverType();
      step.setSolverType(st);
      step.getAssembler().setXp();

      System.out.println("Solving model: " + step.getAssembler().getModel().getLabel());
      initStepBeforeSolveDisplacements((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step);

      // Converge displacement
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).convergeDisplacements();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  private void initStepBeforeSolveDisplacements(PhaseFieldStandardNewtonRaphsonStaggeredSolver step) throws Exception {
    step.init();
    step.setCuu();
    step.residue();
    step.getXpAndXq();

    step.setDx(step.getDxq());
  }

  private void solvePhaseField(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();

      System.out.println("Solving model: " + step.getAssembler().getModel().getLabel());

      // Converge phase-field

      if (step instanceof PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver) {
        ((PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver) step).setStageXFi(((PhaseFieldAssembler) step.getAssembler()).getXufi());
      }

      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).convergePhaseField();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  private boolean verifyMicroscaleConvergence() {

    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();

    BooleanPointValues bpv = new BooleanPointValues();

    for (Element e : model.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        String key = dg.getLabel();
        StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
        boolean globalConvergence = verifyGlobalConvergence(solution);
        bpv.addPointValue(globalConvergence);
      }
    }

    for (int size = 0; size < bpv.getSize() - 1; size++) {
      if (!bpv.getBooleanPointValue(size)) {
        return false;
      }
    }

    return true;

  }

  private boolean verifyGlobalConvergence(StaticEquilibriumPath solution) {

    var step = solution.getStep();
    try {

      //System.out.println("Checking global convergence of model: " + step.getAssembler().getModel().getLabel());

      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).residue();
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).getXpAndXq();
      step.assignStepState(step.getIterativeStrategy().getCorrector());
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).setBothConvergence();

    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    return ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).getBothConvergence();

  }

  private void upscaleDisplacements() {
    try {
      MultiscaleDataManager dm = this.getDataManager();
      SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
      Model macroModel = dm.getModel();
      for (Element e : macroModel.getElementsList()) {
        for (Degeneration dg : e.getDegenerations()) {
          String key = dg.getLabel();
          Model microModel = dm.getMicroscaleModel(key);

          // início do teste
          for (Element microElement : microModel.getElementsList()) {
            ListIterator<Degeneration> gns = microElement.getDegenerations().listIterator();
            AnalysisModel analysisModel = microElement.getAnalysisModel();
            while (gns.hasNext()) {
              Degeneration degeneration = gns.next();
              IVector def = ((PhaseFieldPhysicallyNonLinear) microElement.getProblemDriver()).calculatesPfGradients(microElement, degeneration, analysisModel);
              Representation repr = degeneration.getRepresentation();
              Material mat = degeneration.getMaterial();
              HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
              HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
              ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
            }
          }
          // final do teste

          Solution solution = this.getSolution(key);
          HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

          // Getting homogenized values
          IMatrix c = stp.getHomogenizedConstitutiveMatrix(microModel, solution);
          IMatrix pfC = stp.getHomogenizedPfConstitutiveMatrix(microModel, solution);
          IVector stress = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.STRESS);
          double dwdphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DPHI);

          IPoint3d center = this.getDataManager().getModelCenter(key);
          IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRveDwDnablaPhiVector(microModel, center);

          IVector gama = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI);
          IVector q = SinglePhysicsMultiscaleSetuper.getHomogenizedQVector(microModel, center);
          double phiHom = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.PHI);

          cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, stress);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.GAMA_NORM, gama.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.Q_NORM, q.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI_NORM, dwdnablaphi.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PHI_HOMOG, phiHom);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void upscalePhaseField() {
    try {
      MultiscaleDataManager dm = this.getDataManager();
      SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
      Model macroModel = dm.getModel();
      for (Element e : macroModel.getElementsList()) {
        for (Degeneration dg : e.getDegenerations()) {
          String key = dg.getLabel();
          Model microModel = dm.getMicroscaleModel(key);
          Solution solution = this.getSolution(key);
          HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
          // Getting homogenized values
          IMatrix pfC = stp.getHomogenizedPfConstitutiveMatrix(microModel, solution);
          double dwdphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DPHI);

          IPoint3d center = this.getDataManager().getModelCenter(key);
          IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRveDwDnablaPhiVector(microModel, center);

          IVector gama = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI);
          IVector q = SinglePhysicsMultiscaleSetuper.getHomogenizedQVector(microModel, center);
          double phiHom = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.PHI);

          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.GAMA_NORM, gama.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.Q_NORM, q.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI_NORM, dwdnablaphi.norm());

        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @Override
  public void update(Observable o, Object arg) {
    System.out.println("Received arg: " + arg);
    if (arg == "StepConverged" || (o instanceof StaticEquilibriumPath && ((StaticEquilibriumPath) o).getCurrentStep() == 0)) {
      setLastEquilibriumPfValues();
      setLastEquilibriumDpValues();
      setLastEquilibriumHomogenizationRegionValues();
      updateMicroscaleModels();
      //setModelsForHomogenization();
      generateMacroModelOutput();
      generateMicroModelOutput();
    } else if (o instanceof StaticEquilibriumPath && arg == "VerifyMicro") {
      boolean microGlobalConvergence = verifyMicroscaleConvergence();
      PhaseFieldStandardNewtonRaphsonStaggeredSolver step = (PhaseFieldStandardNewtonRaphsonStaggeredSolver) ((StaticEquilibriumPath) o).getStep();
      step.setBothConvergence(microGlobalConvergence);
    } else if (o instanceof StaticEquilibriumPath && arg == "DisplacementResidue") {
      downscaleDisplacements();
      runMicroscaleModels("Displacements");
      setModelsForHomogenization();
      upscaleDisplacements();
    } else if (o instanceof StaticEquilibriumPath && arg == "PhaseFieldResidue") {
      downscalePhaseField();
      runMicroscaleModels("PhaseField");
      setModelsForHomogenization();
      upscalePhaseField();
    } else if (o instanceof StaticEquilibriumPath && arg == "WriteModel") {
      generateMacroModelOutput();
      generateMicroModelOutput();
    }
  }

  public void generateMacroModelOutput() {
    this.setChanged();
    notifyObservers(new SolutionOutputMessage(this.getDataManager().getModel(), false));
  }

  protected void updateMicroscaleModels() {
    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();
    for (Element e : model.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {

        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
        
        
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        try {
          microModel.update();
        } catch (Exception e1) {
          // TODO Auto-generated catch block
          e1.printStackTrace();
        }

      }
    }

  }

  protected void setLastEquilibriumPfValues() {
    Model macro = this.getDataManager().getModel();
    for (Element e : macro.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        
        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
        
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        for (Node node : micro.getNodesList()) {
          DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE);
          node.setNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE, new DoublePointValues(dpv));
        }
      }
    }
  }

  protected void setLastEquilibriumDpValues() {
    Model macro = this.getDataManager().getModel();
    for (Element e : macro.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {

        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
        
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        for (Node node : micro.getNodesList()) {
          DoublePointValues dpv = (DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE);
          node.setNodeValues(Node.EQUILIBRIUM_STATE_VARIABLE, new DoublePointValues(dpv));
        }
      }
    }
  }
  
  protected void setLastEquilibriumHomogenizationRegionValues() {
    Model macro = this.getDataManager().getModel();
    for (Element e : macro.getElementsList()) {
      e.setLastEquilibriumHomogenizationFlag(e.isHomogenizationFlag());      
    }
  }

  protected void setModelsForHomogenization() {
    Model macro = this.getDataManager().getModel();
    for (Element e : macro.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {

        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
        
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        SinglePhysicsMultiscaleSetuper stp = (SinglePhysicsMultiscaleSetuper) this.setuper;
        stp.setModelForHomogenization(micro);
      }
    }
  }
  
  protected void generateMicroModelOutput() {
    int numThreads = this.getNumberOfThreads();
    ExecutorService executor = Executors.newFixedThreadPool(numThreads);
    Semaphore semaphore = new Semaphore(numThreads);

    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();

    for (Element e : model.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {
        semaphore.acquireUninterruptibly();
        String key = dg.getLabel();

        executor.submit(() -> {
          try {
            generateMicroModelOutput(key);
          } finally {
            semaphore.release();
          }
        });
      }
    }

    // Espera todas as tarefas finalizarem
    executor.shutdown();
    try {
      if (!executor.awaitTermination(1, TimeUnit.HOURS)) {
        System.err.println("Tempo excedido.");
        executor.shutdownNow();
      }
    } catch (InterruptedException e) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
      e.printStackTrace();
    }

    System.out.println("Todos os micromodelos foram salvos!");
  }
  
  protected void generateMicroModelOutput(String key) {
    Model micro = this.getDataManager().getMicroscaleModel(key);
    System.out.println("Salvando micromodelo " + key);
    this.setChanged();
    notifyObservers(new SolutionOutputMessage(micro, true));
  }

  public int getNumberOfThreads() {
    return numberOfThreads;
  }

  public void setNumberOfThreads(int numberOfThreads) {
    this.numberOfThreads = numberOfThreads;
  }

}