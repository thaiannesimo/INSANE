package cyclecontrol;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

public abstract class CycleControl {
  
  /** Number of cycles of unloading and reloading.
   */
  private int nCycles;
  
  private StaticCyclicEquilibriumPath eqPath;
  
  private StandardNewtonRaphson step;
  
  public CycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    this.setEqPath(eqPath);
    this.setStep(step);
  }
  
  public abstract void setUpCycle();

  public StaticCyclicEquilibriumPath getEqPath() {
    return eqPath;
  }

  public void setEqPath(StaticCyclicEquilibriumPath eqPath) {
    this.eqPath = eqPath;
  }

  public StandardNewtonRaphson getStep() {
    return step;
  }

  public void setStep(StandardNewtonRaphson step) {
    this.step = step;
  }
  
  public int getnCycles() {
    return nCycles;
  }

  public void setnCycles(int nCycles) {
    this.nCycles = nCycles;
  }
  
}
