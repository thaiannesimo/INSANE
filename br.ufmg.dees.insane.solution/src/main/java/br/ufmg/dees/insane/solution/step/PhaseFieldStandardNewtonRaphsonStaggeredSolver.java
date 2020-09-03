package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

public class PhaseFieldStandardNewtonRaphsonStaggeredSolver extends StandardNewtonRaphson {

  private IVector xFi;
  private IVector initialXFi;
  private IVector dxFi;
  private IVector fFi;
  private int currentIterationFi;
  private int currentGlobalIteration;
  private IMatrix cuuFi;
  private boolean convResultFi;
  private boolean bothConvergence;

  /**
   * This method initializes the variables that will be used in execute method.
   */
  private void init() {
    x = assembler.getXu();
    initialX = x;
    dx = new IVector(x.getSize());
    dxp = new IVector(x.getSize());
    dxq = new IVector(x.getSize());

    r = new IVector(getProportionalLoad());
    r.scale(loadFactorTotal);
    r.add(getConstantLoad());

    f = new IVector(r.getSize());
    q = new IVector(r.getSize());

    solverAdapter.setAssembler(assembler);
    solverAdapter.setSolverType(this.solverType);
    solverAdapter.initIterationSolverVariables();

    stepCount++;
  }
  
  /**
   * This method set the variables to the state before applying the predictor, i.e. desbalances the system. 
   * @throws Exception
   */
  private void setPosPredictorState() throws Exception {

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
    double lf;

      if (!(is instanceof LoadControl) && is.getStep().getLabel() == 1) {
        lf = is.getStep().getLoadFactorMultiplier() * is.getPredictor();
      } else {
        lf = is.getPredictor();
      }
    
    this.assignStepState(lf);
    
    //compute Q
    this.residue();
  }
  
  /**
   * This method converges the displacements variables.
   * @throws Exception
   */
  private void convergeDisplacements() throws Exception {
    for (int j = 0; j < numMaxIterations; j++) {

      setConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (convResult) {
        this.initialLoadFactor = this.loadFactorTotal;
        this.initialX = this.x;
        currentIteration = 1;
        return;
      } else {
        currentIteration++;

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
        double lf = is.getCorrector();

        this.assignStepState(lf);

        // compute Q
        this.residue();

      }
    }

  }
  
  /**
   * This method converges the phase-field variables.
   * @throws Exception
   */
  private void convergePhaseField() throws Exception {
    for (int i = 0; i < numMaxIterations; i++) {

      // iterations phase field
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
      dxFi = new IVector(xFi.getSize());
      fFi = new IVector(xFi.getSize());
      fFi = ((PhaseFieldAssembler) assembler).getPfFp();
      cuuFi = ((PhaseFieldAssembler) assembler).getPfIncrementalCuu();

      // calculating dxFi
      this.getDxFi();

      xFi.add(dxFi);
      ((PhaseFieldAssembler) assembler).setXufi(xFi);
      this.setFiConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResultFi) {
        currentIterationFi++;
      } else {
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        break;
      }
    }
  }
  
  @Override
  public void execute() throws Exception {
    this.init();
    this.setPosPredictorState();
    currentGlobalIteration = 1;
    for (int i = 0; i < numMaxIterations; i++) {
      System.out.println("Current Global Iteration = " + currentGlobalIteration);
      this.convergeDisplacements();
      this.convergePhaseField();
      
      this.residue();
      this.getXpAndXq();
      this.assignStepState(is.getCorrector());
      this.setBothConvergence();
      currentGlobalIteration++;
      if (bothConvergence) {
        currentGlobalIteration = 1;
        return;
      }
      if (currentGlobalIteration >= numMaxIterations) {
        return;
      }
    }
  }
  
 

  /**
   * Calculates the increment of phase-field.
   */
  private void getDxFi() {
    LinearEquationSystems sel = new LinearEquationSystems(this.solverType);
    sel.setSystem(cuuFi, fFi);
    sel.solveEquations();
    dxFi = sel.getXVector();
  }

  /**
   * Sets the convergence of phase-field
   */
  public void setFiConvergence() {
    Convergence conv = new Convergence(tolerance);
    convResultFi = conv.checkConvergence(dxFi, xFi);
  }
  
  /**
   * Sets the global convergence.
   */
  public void setBothConvergence() {
    Convergence conv = new Convergence(tolerance);
    if (convType == FORCE) {
      bothConvergence = conv.checkConvergence(q, r);
    } else if (convType == DISPLACEMENT) {
        bothConvergence = conv.checkConvergence(dx, x);
    } else if (convType == BOTH) {
      bothConvergence = conv.checkConvergence(q, r) && conv.checkConvergence(dx, x);
    } else {
      bothConvergence = false;
    }
  }

  public void setInitialXFi(IVector initialXFi) {
    this.initialXFi = initialXFi;
  }

  public int getCurrentIterationFi() {
    return currentIterationFi;
  }

  public void setCurrentIterationFi(int currentIterationFi) {
    this.currentIterationFi = currentIterationFi;
  }

  public int getCurrentGlobalIteration() {
    return currentGlobalIteration;
  }

  public void setCurrentGlobalIteration(int currentGlobalIteration) {
    this.currentGlobalIteration = currentGlobalIteration;
  }
  
  public IVector getInitialXFi() {
    return initialXFi;
  }
}
