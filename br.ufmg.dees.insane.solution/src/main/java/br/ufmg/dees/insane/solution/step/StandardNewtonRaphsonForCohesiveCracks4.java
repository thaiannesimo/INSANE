package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerAdditional;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategyAdapter;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.text.DecimalFormat;

public class StandardNewtonRaphsonForCohesiveCracks4 extends StandardNewtonRaphson {

  protected IVector f_coh;
  protected IMatrix K_coh;
  protected SurfaceDiscontinuityByGfem sD;
  protected boolean cohesivePropagationWasStarted;
  protected double totalArea;
  protected StandardNewtonRaphson elasticStep;
  protected GFemAssembler gFemAssemblerAdditional;
  protected IterativeStrategyAdapter isAdditional;

  private static final long serialVersionUID = 1L;
  
  public StandardNewtonRaphsonForCohesiveCracks4() {
    super(); 
    totalArea = 0;
    elasticStep = new StandardNewtonRaphson();
    //gFemAssemblerAdditional = new GFemAssemblerAdditional();
    gFemAssemblerAdditional = new GFemAssembler();
    isAdditional = new DisplacementControl();
    
  }

  @Override
  public void execute() throws Exception {
    // execution of elastic step
    if (this.currentIteration == 1) {
      updateElasticStep();
    }
    elasticStep.execute();
    if (elasticStep.getConvergence()) {
      LoadCombination lcomb = elasticStep.getAssembler().getModel().getLoadCombinationsList().get(0);
      elasticStep.getAssembler().addLoading(lcomb);
      //elasticStep.getAssembler().update();
      ((GFemAssembler) assembler).setAdditionalXu(elasticStep.getX());
    }
    
    // execution of cohesive step
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());
    
    sD = (SurfaceDiscontinuityByGfem)((GFemModel) assembler.getModel()).getDiscontinuities2().get(0);
    cohesivePropagationWasStarted = this.sD.getCohesivePropagationWasStarted();
    
    f_coh = new IVector(x.getSize());
    K_coh = new IMatrix(x.getSize(), x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;

    for (int j = 0; j < numMaxIterations; j++) {
      
      if (toleranceControl.isControled()) {
        tolerance = toleranceControl.getTolerance(tolerance, j);
      }
      
      if (equilibriumType == (byte) 1) {
        this.cuu = assembler.getIncrementalCuu();
      } else if (equilibriumType == (byte) 2) {
        this.cuu = assembler.getTotalCuu();
      } else if (equilibriumType == (byte) 3) {
        this.cuu = assembler.getCuu();
      } else {
        this.cuu = assembler.getIncrementalCuu();
      }

      this.getXpAndXq();
      
      is.setIterationCounter(currentIteration);
      double lf = 0;
      if (currentIteration == 1) {
        if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
          lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
        } else {
          lf = is.getPredictor();
        }
      } else {
        lf = is.getCorrector();
      }
      
      this.assignStepState(lf);
      //this.assignStepState2(lf, lf_ext);
      
      //compute Q
      this.residue();
      
      this.setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResult) {
        currentIteration++;
      } else {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        //this.testIntegrationOverSurface();
        //this.computeMatrixConditionNumber();
        currentIteration = 1;
        this.printElasticResults();
        this.printCohesiveResults();
        return;
      }
    }
    
  }
  
  @Override
  protected void getXpAndXq() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    if (this.cohesivePropagationWasStarted) {
      try {
        K_coh = assembler.getCohesiveIncrementalCuu();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      cuu.add(K_coh);
    }
    
    sel.setSystem(cuu, p);
    sel.solveEquations();
    dxp = sel.getXVector();

    sel.setBVector(q);
    sel.solveEquations();
    dxq = sel.getXVector();
  }
  
  @Override
  public void assignStepState(double lambda) {
    solverAdapter.assignAndUpdateSolverVariables(lambda);
    dx.add(dxp.scale2(lambda), dxq);
    x.add(dx);
    assembler.setXu(x);
    r.add(p.scale2(lambda));
    loadFactorTotal += lambda;
  }
  
  @Override
  public void residue() throws Exception {
    this.f = assembler.getFp();
    if (this.cohesivePropagationWasStarted) {
      f_coh = assembler.getCohesiveFp();
      this.f.add(f_coh);
    }
    q.sub(r, this.f);
  }
  
  @Override
  public void setConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      convResult = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
      convResult = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      convResult = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    }
    this.currentError = conv.getError();
  }
  
  private void testIntegrationOverSurface() {
    double area = ((GFemAssembler) assembler).getIntegralOverSurface();
    System.out.println("=====================================================");
    System.out.println("CRACK SURFACE AREA FOR STEP " + stepCount + ": " + area);
    System.out.println("=====================================================");
  }
  
  private void computeMatrixConditionNumber() {
    double conditionNumber = cuu.getMatrixScaledConditionNumberJeigen();
    DecimalFormat fmt = new DecimalFormat();
    fmt.applyPattern("0.0000E00");
    System.out.println("==========================================================");
    System.out.println("Step " + this.getLabel() + ", iter. " + this.currentIteration + ": c_uu condition number = " + fmt.format(conditionNumber));
    System.out.println("==========================================================");
  }
  
  protected void printCohesiveResults() {
    double displ = 0;
    if (this.is instanceof DisplacementControl) {
      int eqCtrl = ((DisplacementControl) this.is).getDisplacementControlEquation();
      displ = this.x.getElement(eqCtrl - 1);
    }
    System.out.println("==========================================================");
    System.out.println("COHESIVE LOAD-DISPLACEMENT RESPONSE FOR STEP " + stepCount + ": ");
    System.out.println("LOAD FACTOR = " + loadFactorTotal);
    System.out.println("DISPLACEMENT = " + displ);
    System.out.println("==========================================================");
  }
  
  protected void printElasticResults() {
    double displ = 0;
    if (this.is instanceof DisplacementControl) {
      int eqCtrl = ((DisplacementControl) this.is).getDisplacementControlEquation();
      displ = this.elasticStep.getX().getElement(eqCtrl - 1);
    }
    System.out.println("==========================================================");
    System.out.println("ELASTIC LOAD-DISPLACEMENT RESPONSE FOR STEP " + stepCount + ": ");
    System.out.println("LOAD FACTOR = " + this.elasticStep.getLoadFactorTotal());
    System.out.println("DISPLACEMENT = " + displ);
    System.out.println("==========================================================");
  }
  
  protected void updateElasticStep() throws Exception {
    elasticStep.setNumMaxIterations(this.getNumMaxIterations());
    elasticStep.setTolerance(this.getTolerance());
    elasticStep.setConvType(this.getConvType());
    elasticStep.setIterativeStrategy(this.getIterativeStrategy());
    elasticStep.getIterativeStrategy().setStep(elasticStep);
    elasticStep.setSolverType(this.getSolverType());
    // Persisting initial conditions
    gFemAssemblerAdditional.setModel(this.getAssembler().getModel());
    gFemAssemblerAdditional.addLoading(gFemAssemblerAdditional.getModel().getLoadCombinationsList().get(0));
    elasticStep.setAssembler(gFemAssemblerAdditional);
    elasticStep.getAssembler().setXp();
    elasticStep.setLabel(this.getLabel());
    //elasticStep.update();
    //elasticStep.getAssembler().update();
    elasticStep.setProportionalLoad(this.getAssembler().setProportionalLoad());
    elasticStep.setConstantLoad(this.getAssembler().setConstantLoad());
    ((DisplacementControl) isAdditional).setNodeControl(((DisplacementControl) is).getNodeControl());
    ((DisplacementControl) isAdditional).setDirectionControl(((DisplacementControl) is).getDirectionControl());
    isAdditional.setLoadFactor(is.getLoadFactor());
    isAdditional.setStep(elasticStep);
    elasticStep.setIs(isAdditional);
  }
  
}
