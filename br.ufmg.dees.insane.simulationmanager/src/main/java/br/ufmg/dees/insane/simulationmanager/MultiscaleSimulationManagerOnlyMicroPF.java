package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.MultiscaleDegeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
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
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Observable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class MultiscaleSimulationManagerOnlyMicroPF extends MultiscaleSimulationManager {

  public MultiscaleSimulationManagerOnlyMicroPF() {
    super();
  }

  private void downscaleDisplacements() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for (Element e : macroModel.getElementsList()) {
      for (Degeneration dg : e.getDegenerations()) {

        if(!(dg instanceof MultiscaleDegeneration)) {
          continue;
        }
               
        IVector def = e.getPointInternalVariables(dg);

        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());
        // Reset
        stp.resetDpToDefaultValues(microModel);
        stp.resetPfToDefaultValues(microModel);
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

  private void runMicroscaleModels() {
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
            runMicroscaleModel(key);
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

  private void runMicroscaleModel(String key) {
    StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
    int maxIterations = solution.getStep().getNumMaxIterations();

    System.out.println("Solving model: " + key);

    for (int i = 0; i < maxIterations; i++) {
      solveDisplacements(solution);
      solvePhaseField(solution);
      boolean globalConvergence = verifyGlobalConvergence(solution);
      if (globalConvergence) {
        break;
      } else if (i == maxIterations) {
        System.out.println("Atingido o número máximo de " + maxIterations + " iterações para o micromodelo " + key);
        System.exit(0);
      }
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

  private boolean verifyGlobalConvergence(StaticEquilibriumPath solution) {

    var step = solution.getStep();
    try {

      // System.out.println("Checking global convergence of model: " +
      // step.getAssembler().getModel().getLabel());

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
          
          if(!(dg instanceof MultiscaleDegeneration)) {
            continue;
          }
          
          String key = dg.getLabel();
          Model microModel = dm.getMicroscaleModel(key);

          Solution solution = this.getSolution(key);
          HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();

          // Getting homogenized values
          IMatrix c = stp.getHomogenizedConstitutiveMatrix(microModel, solution);
          IVector stress = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.STRESS);

          double phiHom = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.PHI);
          double currentPhi = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI);
          phiHom = Math.max(phiHom, currentPhi);

          cv.put(PhaseFieldMacroscaleConstitutiveModel.PHI_HOMOG, phiHom);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, stress);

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
      // setModelsForHomogenization();

      generateMacroModelOutput();
      generateMicroModelOutput();
    } else if (o instanceof StaticEquilibriumPath && arg == "DisplacementResidue") {
      downscaleDisplacements();
      runMicroscaleModels();
      setModelsForHomogenization();
      upscaleDisplacements();
    }
  }

}
