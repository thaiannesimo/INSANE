package br.ufmg.dees.insane.solution.cyclecontrol;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.solution.StaticCyclicEquilibriumPath;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;

/** This class represents a cycle control based on displacements limits.
 * @author Livia Ramos
 * @since 24/06/2020
 *
 */
public class DisplacementCycleControl extends CycleControl {
  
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
 * Node where the displacement is controlled
 */
private String nodeCycleControl;
  
  /**
 * Direction where the displacement is controlled.
 */
private int directionCycleControl;
  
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

/**
   * The constructor of this class.
   * @param eqPath equilibrium path
   * @param step step
   */
  public  DisplacementCycleControl(StaticCyclicEquilibriumPath eqPath, StandardNewtonRaphson step) {
    super(eqPath, step);
  }

  @Override
  public void setUpCycle() {
    
  if (this.getEqPath().getCurrentStep() != 1) {

    Node node = this.getStep().getAssembler().getModel().getNode(this.getNodeCycleControl());

    double displacement = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(this.getDirectionCycleControl() - 1);
    
    if (i < this.getScript().length) {
        double auxDisplacementUnloading = this.getScript()[i];
        double auxDisplacementReloading = this.getScript()[i + 1];
        double tol = this.getTol() * Math.abs(auxDisplacementUnloading);
        
        //-----------------------------Unloading------------------------------//
        if (Math.abs(Math.abs(displacement) - Math.abs(auxDisplacementUnloading)) < tol && this.getAuxCount() == 1) {
          this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
          
          this.setAuxCount(2);
          System.out.println("Cycle " + (j) + " started!");
        }
        //-----------------------------Reloading------------------------------//
        if (Math.abs(Math.abs(displacement) - Math.abs(auxDisplacementReloading)) < tol && this.getAuxCount() == 2) {
          this.getStep().getIterativeStrategy().setLoadFactor(this.getStep().getIterativeStrategy().getLoadFactor() * -1.0);
          
          this.setAuxCount(1);
          System.out.println("Cycle " + (j) + " ended!");
          this.setI(this.getI() + 2);
          this.setJ(this.getJ() + 1);
        }  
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

