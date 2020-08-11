package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** This class represents a cycle control based on the load factor when the equilibrium path has a hardening.
 * @author Lívia Ramos
 * @since 23/06/2020
 *
 */
public class LoadFactorCycleControlHardening extends CycleControl {
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the load factor value that starts the unloading
   * second the load factor value that starts the reloading
   */
  private double[] script;
   
  /**
   * Auxiliary counter.
   */
  private int auxCount = 1;
  
  /**
   * Counter that indicates the position in the script.
   */
  private int i = 0;
  
  /**
   * Counter that indicates the cycle number.
   */
  private int j = 1;
  
  /**
 * Tolerance to compare the current displacement with the displacement limits.
 */
  private double tol;

/**
   * The constructor of this class.
   * @param eqPath equilibrium path
   * @param step step
   */
  public  LoadFactorCycleControlHardening(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    super(eqPath, step);
  }

  @Override
  public void setUpCycle() {
        
   double currentLoadFactor = (this.getStep().getLoadFactorTotal());   
   double tol = this.getTol() * currentLoadFactor;
    
    if (i < this.getScript().length) {
      double auxLoadFactorUnloading = this.getScript()[i];
      double auxLoadFactorReloading = this.getScript()[i + 1];
      
      //-----------------------------Unloading------------------------------//
      if (Math.abs(Math.abs(currentLoadFactor) - Math.abs(auxLoadFactorUnloading)) < tol && this.getAuxCount() == 1) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        
        this.setAuxCount(2);
        System.out.println("Cycle " + (j) + " started!");
      }
      //-----------------------------Reloading------------------------------//
      if (auxLoadFactorReloading > 0.0 && Math.abs(Math.abs(currentLoadFactor) - Math.abs(auxLoadFactorReloading)) < tol && this.getAuxCount() == 2) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        
        this.setAuxCount(1);
        System.out.println("Cycle " + (j) + " ended!");
        this.setI(this.getI() + 2);
        this.setJ(this.getJ() + 1);
      }    
    }

  }
 

  public double[] getScript() {
    return script;
  }

  public void setScript(double[] script) {
    this.script = script;
  }

  public int getAuxCount() {
    return auxCount;
  }

  public void setAuxCount(int auxCount) {
    this.auxCount = auxCount;
  }

  public int getI() {
    return i;
  }

  public void setI(int i) {
    this.i = i;
  }

  public double getTol() {
    return tol;
  }

  public void setTol(double tol) {
    this.tol = tol;
  }

public int getJ() {
	return j;
}

public void setJ(int j) {
	this.j = j;
}
  
  
  
  
}

