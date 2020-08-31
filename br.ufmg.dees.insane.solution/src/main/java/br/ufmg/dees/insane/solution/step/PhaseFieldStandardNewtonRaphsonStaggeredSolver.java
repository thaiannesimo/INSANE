package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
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
  private IVector lastDxq;
  
  @Override
  public void execute() throws Exception {
    currentGlobalIteration = 1;
    this.lastDxq = new IVector(assembler.getXu().getSize());
    for (int j = 0; j < numMaxIterations; j++) {
      System.out.println("Current Iteration = " + currentGlobalIteration);
      super.execute();
      if (currentIteration >= numMaxIterations) {
        break;
      }
      currentIterationFi = 1;
      for (int i = 0; i < numMaxIterations; i++) {

        // iterations phase field
        this.currentIteration = 2;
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
      this.residue2();
      this.setBothConvergence();
      currentGlobalIteration++;
      if (bothConvergence) {
        currentIteration = 1;
        return;
      }
      if (currentGlobalIteration >= numMaxIterations) {
        break;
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
   * Sets the convergente of phase-field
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
    } else if (convType == DISPLACEMENT && currentGlobalIteration > 1) {
        bothConvergence = conv.checkConvergence(lastDxq, x);
    } else if (convType == BOTH && currentGlobalIteration > 1) {
      bothConvergence = conv.checkConvergence(q, r) && conv.checkConvergence(lastDxq, x);
    } else {
      bothConvergence = false;
    }
  }
  
  public void residue() throws Exception {
    this.f = assembler.getFp();
    q.sub(r, this.f);
    
    if (currentIteration == 2) {
      lastDxq.set(dx);
    }
    
  }
  
  public void residue2() throws Exception {
    this.f = assembler.getFp();
    q.sub(r, this.f);    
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
