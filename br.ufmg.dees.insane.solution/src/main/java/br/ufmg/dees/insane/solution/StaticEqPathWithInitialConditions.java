package br.ufmg.dees.insane.solution;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.analysismodel.Line1D;
import br.ufmg.dees.insane.analysismodel.Line2D;
import br.ufmg.dees.insane.analysismodel.Line3D;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStrain;
import br.ufmg.dees.insane.analysismodel.PolarPlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.values.ValueCombination;

public class StaticEqPathWithInitialConditions extends StaticEquilibriumPath {

  private static final long serialVersionUID = 1L;
  private Step step;
  private IterativeStrategy[] iterativeStrategy;
  private LoadCombination loadCombination;

  public static final String STEP = "STEP";
  public static final String NUM_MAX_STEPS = "NUM_MAX_STEPS";
  public static final String NUM_MAX_ITERATIONS = "NUM_MAX_ITERATIONS";
  public static final String TOLERANCE = "TOLERANCE";
  public static final String CONVERGENCE_TYPE = "CONVERGENCE_TYPE";
  public static final String ITERATIVE_STRATEGY = "ITERATIVE_STRATEGY";

  /**
   * The constructor of this class.
   */
  public StaticEqPathWithInitialConditions()  {

  }

  /**
   * Initializes the solution from a map.
   * @param map map
   */
  public void setStaticEquilibriumPath(HashMap<String, Object> map) {
    this.step = (Step) map.get(StaticEquilibriumPath.STEP);
    this.setNumMaxSteps((Integer) map.get(StaticEquilibriumPath.NUM_MAX_STEPS));
    this.setNumMaxIterations((Integer) map.get(StaticEquilibriumPath.NUM_MAX_ITERATIONS));
    this.setTolerance((Double) map.get(StaticEquilibriumPath.TOLERANCE));
    this.step.setConvType((Byte) map.get(StaticEquilibriumPath.CONVERGENCE_TYPE));
    this.setIterativeStrategy((IterativeStrategy[]) map.get(StaticEquilibriumPath.ITERATIVE_STRATEGY));
  }

  /**
   * Returns keys.
   * @return keys
   */
  public String[] getKeys() {
    String[] keys = new String[4];
    keys[0] = StaticEquilibriumPath.NUM_MAX_STEPS;
    keys[1] = StaticEquilibriumPath.NUM_MAX_ITERATIONS;
    keys[2] = StaticEquilibriumPath.TOLERANCE;
    keys[3] = StaticEquilibriumPath.CONVERGENCE_TYPE;

    return keys;
  }

  @Override
  public void execute() throws Exception {
    int cont = 0;
    step.addObserver(this);
    step.setIterativeStrategy(iterativeStrategy[cont]);

    System.out.println("Solving for Load Combination " + loadCombination.getLabel());

    // Persisting initial conditions
    //step.getAssembler().setXp();
    this.setCurrentStep(0);
    step.setLabel(this.getCurrentStep());
    step.update();
    step.getAssembler().update();
    this.setCurrentStep(1);

    step.getAssembler().addLoading(loadCombination);

    
    IVector proportinalLoad = this.getAssembler().setProportionalLoad();
    //IVector cupXp = ((FemAssembler)(this.getAssembler())).getCupXpVector();
    //proportinalLoad.add(cupXp);
    
    this.step.setProportionalLoad(proportinalLoad);
    this.step.setConstantLoad(this.getAssembler().setConstantLoad());

    do {
      if (step.getAssembler() instanceof XFemAssembler) {
        this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
        this.step.setConstantLoad(this.getAssembler().setConstantLoad());
      } else if (step.getAssembler() instanceof GFemAssembler) {
        if (((GFemModel) step.getAssembler().getModel()).isWithCrackPropagation()) {
          this.step.setProportionalLoad(this.getAssembler().setProportionalLoad());
          this.step.setConstantLoad(this.getAssembler().setConstantLoad());
        }
      }

      System.out.println("\n Step: " + this.getCurrentStep() + "/" + this.getNumMaxSteps());

      iterativeStrategy[cont].setStep(step);
      step.setLabel(this.getCurrentStep());
      step.execute();
      step.getAssembler().setIterationEnd();
      if (!(step.getConvergence())) {
        break;
      } else {
        LoadCombination lcomb = step.getAssembler().getModel().getLoadCombinationsList().get(0);
        step.getAssembler().addLoading(lcomb);
        step.getAssembler().update();
        this.setCurrentStep(this.getCurrentStep() + 1);
      }
    } while (this.getCurrentStep() <= this.getNumMaxSteps());
  }

  /**
   * Returns iterative strategy array.
   * @return iterative strategy array
   */
  public IterativeStrategy[] getIterativeStrategy() {
    return iterativeStrategy;
  }

  /**
   * Sets iterative strategy array.
   * @param itestr the iterative strategy array.
   */
  public void setIterativeStrategy(IterativeStrategy[] itestr) {
    iterativeStrategy = itestr;
  }

  /**
   * Sets the maximum number of iterations.
   * @param nmi the maximum number of iterations
   */
  public void setNumMaxIterations(int nmi) {
    this.step.setNumMaxIterations(nmi);
  }

  /**
   * Sets tolerance.
   * @param tol the tolerance to set
   */
  public void setTolerance(double tol) {
    this.step.setTolerance(tol);
  }

  /**
   * Returns the step.
   * @return the step
   */
  public Step getStep() {
    return step;
  }

  /**
   * Sets the step.
   * @param sp the step to set
   */
  public void setStep(Step sp) {
    this.step = sp;
  }

  @Override
  public Assembler getAssembler() {
    return this.step.getAssembler();
  }

  @Override
  public void setAssembler(Assembler assembler) {
    this.step.setAssembler(assembler);
  }

  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
    this.loadCombination = loadCombination;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PolarPlaneStrain || am instanceof PolarPlaneStress || am instanceof Axisymmetric || am instanceof Beam || am instanceof Grid || am instanceof Line1D || am instanceof Line2D
        || am instanceof Line3D || am instanceof PlaneFrame || am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof PlaneTruss || am instanceof Solid || am instanceof SpaceFrame
        || am instanceof SpaceTruss || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame || am instanceof HeatTransfer) {
      return true;
    }
    return false;
  }

  @Override
  public ValueCombination getRestraintCombination() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setRestraintCombination(ValueCombination rc) {
    // TODO Auto-generated method stub
  }

}