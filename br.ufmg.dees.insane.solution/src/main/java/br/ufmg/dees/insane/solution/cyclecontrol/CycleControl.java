package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** This class represent a cycle control.
 * @author Lívia Ramos 
 * @since 13/05/2019
 */
public abstract class CycleControl {
  
  /** Number of cycles of unloading and reloading.
   */
  private int nCycles;
  
  /** The static cyclic equilibrium path. 
   */
  private StaticCyclicEquilibriumPath eqPath;
  
  /** The current step.
   */
  private StandardNewtonRaphson step;
  
  public CycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    this.setEqPath(eqPath);
    this.setStep(step);
  }
  
  /** This method is responsible from the cycle process.
   */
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
