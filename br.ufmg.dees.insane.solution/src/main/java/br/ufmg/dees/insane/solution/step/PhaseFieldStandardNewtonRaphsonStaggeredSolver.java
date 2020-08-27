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
  private IVector lastX;
  private IVector lastDx;
  
  @Override
  public void execute() throws Exception {
    currentGlobalIteration = 1;
    this.lastX = new IVector(assembler.getXu().getSize());
    this.lastDx = new IVector(assembler.getXu().getSize());
    for (int j = 0; j < numMaxIterations; j++) {
      super.execute();
      this.lastDx.sub(this.x, this.lastX);
      this.lastX = x;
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
      this.residue();
      this.setBothConvergence();
      currentGlobalIteration++;
      if (bothConvergence) {
        currentIteration = 1;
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
    } else if (convType == DISPLACEMENT) {
      bothConvergence = conv.checkConvergence(lastDx, lastX);
    } else if (convType == BOTH) {
      bothConvergence = conv.checkConvergence(q, r) && conv.checkConvergence(lastDx, lastX);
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
