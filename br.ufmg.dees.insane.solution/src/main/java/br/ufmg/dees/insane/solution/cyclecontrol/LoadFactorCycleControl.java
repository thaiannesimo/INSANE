package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** This class represents a cycle control based on the load factor.
 * @author Lívia Ramos
 * @since 15/05/2019
 *
 */
public class LoadFactorCycleControl extends CycleControl {
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the load factor value that starts the unloading
   * second the load factor value that starts the reloading
   */
  private double[] script;
  
  /**This variable says if load factor maximum have already occurred.
   */
  private boolean loadFactorMaxOccurred = false;
  
  /** Previous load factor. 
   */
  private double previousLoadFactor = 0.0;
  
  /** Maximum load factor.
   */
  private double MaximumLoadFactor = 0.0;
  
  /**
   * Auxiliary counter.
   */
  private int auxCount = 1;
  
  /**
   * Counter that indicates the position in the script.
   */
  private int i = 0;
  
  private double tol;
  
  /**
   * The constructor of this class.
   * @param eqPath equilibrium path
   * @param step step
   */
  public  LoadFactorCycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    super(eqPath, step);
  }

  @Override
  public void setUpCycle() {
        
    double currentLoadFactor = (this.getStep().getLoadFactorTotal());
    //System.out.println("\n LoadFactorCurrent: " + currentLoadFactor);
    if (Math.abs(currentLoadFactor) >= Math.abs(this.getMaximumLoadFactor())) {
      this.setMaximumLoadFactor(currentLoadFactor);
      //System.out.println("\n LoadFactorMaximum: " + this.getMaximumLoadFactor());
      //System.out.println("\n LoadFactorPrevious: " + this.getPreviousLoadFactor());
    } else {
      this.setLoadFactorMaxOccurred(true);
      //System.out.println("\n LoadFactorMaximum: " + this.getMaximumLoadFactor());
      //System.out.println("\n LoadFactorPrevious: " + this.getPreviousLoadFactor());
    }
    
    // tolerance is 10% of the loadFactor
    //double tol = Math.abs(0.05 * this.getMaximumLoadFactor());
    double tol = this.getTol() * this.getMaximumLoadFactor();
    //System.out.println("tolerância " + tol);
    
    if (i < this.getScript().length) {
      double auxLoadFactorUnloading = this.getScript()[i];
      double auxLoadFactorReloading = this.getScript()[i + 1];
      
      //-----------------------------Unloading------------------------------//
      if (Math.abs(Math.abs(currentLoadFactor) - Math.abs(auxLoadFactorUnloading)) < tol && this.isLoadFactorMaxOccurred() && this.getAuxCount() == 1 && Math.abs(currentLoadFactor) < Math.abs(this.getPreviousLoadFactor())) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
       
//        double totalLF = this.getStep().getLoadFactorTotal();
//        if(Math.abs(totalLF)<tol) {
//          this.getStep().setProportionalLoad(this.getStep().getProportionalLoad().scale2(-1.0));
//        }
        
        this.setAuxCount(2);
        //System.out.println("Cycle " + (i + 1) + " started!");
      }
      //-----------------------------Reloading------------------------------//
      if (auxLoadFactorReloading > 0.0 && Math.abs(Math.abs(currentLoadFactor) - Math.abs(auxLoadFactorReloading)) < tol && this.isLoadFactorMaxOccurred() && this.getAuxCount() == 2 && Math.abs(currentLoadFactor) < Math.abs(this.getPreviousLoadFactor())) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
       
//        double totalLF = this.getStep().getLoadFactorTotal();
//        if(Math.abs(totalLF)>tol) {
//          this.getStep().setProportionalLoad(this.getStep().getProportionalLoad().scale2(-1.0));
//        }
        
        this.setAuxCount(1);
        //System.out.println("Cycle " + (i + 1) + " ended!");
        this.setI(this.getI() + 2);
      }
      //-----------------------------Reloading and inverting------------------------------//
      if (auxLoadFactorReloading < 0.0 && currentLoadFactor / this.MaximumLoadFactor < 0.0 && Math.abs(Math.abs(currentLoadFactor) - Math.abs(auxLoadFactorReloading)) < tol && this.isLoadFactorMaxOccurred() && this.getAuxCount() == 2) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
       
//        double totalLF = this.getStep().getLoadFactorTotal();
//        if(Math.abs(totalLF)>tol) {
//          this.getStep().setProportionalLoad(this.getStep().getProportionalLoad().scale2(-1.0));
//        }
        
        this.setAuxCount(1);
        //System.out.println("Cycle inverting " + (i + 1) + " ended!");
        this.setI(this.getI() + 2);
      }
    
    }

    this.setPreviousLoadFactor(currentLoadFactor);
  }
 

  public double[] getScript() {
    return script;
  }

  public void setScript(double[] script) {
    this.script = script;
  }

  public boolean isLoadFactorMaxOccurred() {
    return loadFactorMaxOccurred;
  }

  public void setLoadFactorMaxOccurred(boolean loadFactorMaxOccurred) {
    this.loadFactorMaxOccurred = loadFactorMaxOccurred;
  }

  public double getPreviousLoadFactor() {
    return previousLoadFactor;
  }

  public void setPreviousLoadFactor(double previousLoadFactor) {
    this.previousLoadFactor = previousLoadFactor;
  }

  public double getMaximumLoadFactor() {
    return MaximumLoadFactor;
  }

  public void setMaximumLoadFactor(double maximumLoadFactor) {
    MaximumLoadFactor = maximumLoadFactor;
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
  
  
}

