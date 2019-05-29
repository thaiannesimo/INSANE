package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/** This class represent a cycle control based on load limits.
 * The script contains percents of the maximum load, where start the unload and the reload
 * @author Lívia Ramos
 * @since 13/05/2019
 *
 */
public class LoadLimitCycleControl extends CycleControl {
  
  /** Script of unloading-loading.
   * size = 2*number of cycles
   * fist the percent to unload
   * second the percent to reload
   */
  private double[] script;
  
  /**This variable says if load limit have already occurred.
   */
  private boolean loadLimitOccurred = false;
  
  /** Previous load. 
   */
  private double previousLoad = 0.0;
  
  /** Maximum load.
   */
  private double MaximumLoad = 0.0;
  
  /**
   * Auxiliary counter.
   */
  private int auxCount = 1;
  
  /**
   * Counter that indicates the position in the script.
   */
  private int i = 0;
  
  /**
   * Node where you control the load limit.
   */
  private String nodeCycleControl;
  
  /**
   * Direction wher you control the load limit
   */
  private int directionCycleControl;
  
  /**
   * The constructor of this class.
   * @param eqPath equilibrium path
   * @param step step
   */
  public  LoadLimitCycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    super(eqPath, step);
  }

  @Override
  public void setUpCycle() {
    double loadLimit = 0.0;
    
   /* if (this.getStep().getIterativeStrategy() instanceof DisplacementControl) {
      DisplacementControl dC = (DisplacementControl) this.getStep().getIterativeStrategy();
      String labelNode = dC.getNodeControl();
      Model model = this.getStep().getAssembler().getModel();
      Node nodeControl = model.getNode(labelNode);
      int directionControl = dC.getDirectionControl(); //1 - dx//2 - dy//3 - dz
      PointValues equations = nodeControl.getNodeValues(Node.EQUATIONS);
      int eq = equations.getIntPointValue(directionControl - 1);
      loadLimit = this.getStep().getP().getElement(eq - 1);
    }*/
    
    Model model = this.getStep().getAssembler().getModel();
    Node nodeControl = model.getNode(this.getNodeCycleControl());
    PointValues equations = nodeControl.getNodeValues(Node.EQUATIONS);
    int eq = equations.getIntPointValue(directionCycleControl - 1);
    loadLimit = this.getStep().getP().getElement(eq - 1);
    
    double currentLoad = (this.getStep().getLoadFactorTotal() * loadLimit);
    System.out.println("\n LoadCurrent: " + currentLoad);
    if (Math.abs(currentLoad) >= Math.abs(this.getMaximumLoad())) {
      this.setMaximumLoad(currentLoad);
      System.out.println("\n LoadMaximum: " + this.getMaximumLoad());
      System.out.println("\n LoadPrevious: " + this.getPreviousLoad());
    } else {
      this.setLoadLimitOccurred(true);
      System.out.println("\n LoadgetMaximum: " + this.getMaximumLoad());
      System.out.println("\n LoadPrevious: " + this.getPreviousLoad());
    }
    
    if (i < this.getScript().length) {
      double auxUnloading = this.getScript()[i];
      double auxReloading = this.getScript()[i + 1];
      
      //tolerance is 10% of the maximum load
      //double tol = Math.abs(0.025 * this.getMaximumLoad());
      double tol = this.getStep().getLoadFactorTotal() * 0.05;
      System.out.println("tolerância " + tol);
      
      //-----------------------------Unloading------------------------------//
      if ((Math.abs(Math.abs(currentLoad) - Math.abs(auxUnloading * this.getMaximumLoad())) < tol) && this.isLoadLimitOccurred() && this.getAuxCount() == 1 && (Math.abs(currentLoad) < Math.abs(this.getPreviousLoad()))) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        this.setAuxCount(2);
        System.out.println("Cycle " + (i + 1) + " started!");
      }
      //-----------------------------Reloading------------------------------//
      if (auxReloading > 0.0 && Math.abs(Math.abs(currentLoad) - Math.abs(auxReloading * this.getMaximumLoad())) < tol && this.isLoadLimitOccurred() && this.getAuxCount() == 2 && (Math.abs(currentLoad) < Math.abs(this.getPreviousLoad()))) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        this.setAuxCount(1);
        System.out.println("Cycle " + (i + 1) + " ended!");
        this.setI(this.getI() + 2);
      }
      //-----------------------------Reloading and inverting sign------------------------------//
      if (auxReloading < 0.0 && (currentLoad / this.getMaximumLoad()) < 0.0 && Math.abs(Math.abs(currentLoad) - Math.abs(auxReloading * this.getMaximumLoad())) < tol && this.isLoadLimitOccurred() && this.getAuxCount() == 2) {
        this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
        this.setAuxCount(1);
        System.out.println("Cycle reverting" + (i + 1) + " ended!");
        this.setI(this.getI() + 2);
      }
    
    }
    this.setPreviousLoad(currentLoad);
  }
 

  public double[] getScript() {
    return script;
  }

  public void setScript(double[] script) {
    this.script = script;
  }

  public boolean isLoadLimitOccurred() {
    return loadLimitOccurred;
  }

  public void setLoadLimitOccurred(boolean loadLimitOccurred) {
    this.loadLimitOccurred = loadLimitOccurred;
  }

  public double getPreviousLoad() {
    return previousLoad;
  }

  public void setPreviousLoad(double previousLoad) {
    this.previousLoad = previousLoad;
  }

  public double getMaximumLoad() {
    return MaximumLoad;
  }

  public void setMaximumLoad(double maximumLoad) {
    MaximumLoad = maximumLoad;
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

  public String getNodeCycleControl() {
    return nodeCycleControl;
  }

  public void setNodeCycleControl(String nodeCycleControl) {
    this.nodeCycleControl = nodeCycleControl;
  }

  public int getDirectionCycleControl() {
    return directionCycleControl;
  }

  public void setDirectionCycleControl(int directionCycleControl) {
    this.directionCycleControl = directionCycleControl;
  }
  
  
}

