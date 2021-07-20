package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;

import java.util.HashMap;

/**
 * 
 * @author Rafael Bayao
 *
 */
public class PhaseFieldStaticEquilibriumPath extends StaticEquilibriumPath {
  
  public static final String GLOBAL_TOLERANCE = "GLOBAL_TOLERANCE";
  
  public PhaseFieldStaticEquilibriumPath() {
    
  }

  @Override
  public void setStaticEquilibriumPath(HashMap<String, Object> map) {
    // TODO Auto-generated method stub
    super.setStaticEquilibriumPath(map);
    this.setGlobalTolerance((Double) map.get(PhaseFieldStaticEquilibriumPath.GLOBAL_TOLERANCE));
  }

  private void setGlobalTolerance(Double globalTolerance) {
    ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) this.step).setGlobalTolerance(globalTolerance);
    
  }

  @Override
  public String[] getKeys() {
    // TODO Auto-generated method stub
    String[] oldKeys = super.getKeys();
    String[] newKeys = new String[oldKeys.length + 1];
    System.arraycopy(oldKeys, 0, newKeys, 0, oldKeys.length);
    newKeys[oldKeys.length] = PhaseFieldStaticEquilibriumPath.GLOBAL_TOLERANCE;
    return newKeys;
    
  }
  
  

}
