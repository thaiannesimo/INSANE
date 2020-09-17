package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** This class represents a cycle control based on counting steps.
 * @author Lívia Ramos
 * @since 13/05/2019
 */
public class CountingStepsCycleControl extends CycleControl {
  
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the number of the step that starts the unloading
   * second the number of the step that starts the reloading
   */
  private int[] script;
  
  /** The constructor of this class.
   * @param eqPath static cycle equilibrium path
   * @param step current step.
   */
  public  CountingStepsCycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    super(eqPath, step);
  }

  @Override
  public void setUpCycle() {
    /*this.setnCycles(4); 
    int[] aux = {15, 25, 45, 55, 75, 85, 105, 115};
    this.setScript(aux);*/
    
    for (int i = 0; i < this.script.length; i = i + 2) {
      int initCycle = this.script[i];
      int endCycle = this.script[i + 1];
      //-----------------------------Unloading------------------------------//
      if (this.getEqPath().getCurrentStep() == initCycle) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        System.out.println("Unload starts in the step " + initCycle);
      }
      //-----------------------------Reloading------------------------------//
      if (this.getEqPath().getCurrentStep() == endCycle) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        System.out.println("Reload starts in the step " + endCycle);
      }
    }
    
  }

 

  public int[] getScript() {
    return script;
  }

  public void setScript(int[] script) {
    this.script = script;
  }

  
}
