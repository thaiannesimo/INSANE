package setuper;

import java.util.Iterator;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.simulationmanager.CompatibilitySimulationManager;
import br.ufmg.dees.insane.simulationmanager.SimulationManager;
import br.ufmg.dees.insane.simulationmanager.ThermoMechanicalSimulationManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

public class ThermoMechanicalSetuper extends Setuper {

  @Override
  public void setUp(SimulationManager sm) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void applyBoundaryConditions(SimulationManager sm, String stateVarBcId, String dualVarBcId) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void reset(SimulationManager sm) {
    // TODO Auto-generated method stub
    
  }
//  
//  
//  public void applyBoundaryConditions(ThermoMechanicalSimulationManager sm, String stateVarBcId, String dualVarBcId) {
//    this.applyDualVarBoundaryCondition(sm, dualVarBcId);    
//  }
//  
//  /**
//   * Auxiliary method to apply the current dual variable boundary condition.
//   */
//  private void applyDualVarBoundaryCondition(ThermoMechanicalSimulationManager sm, String dualVarBcId) {
//    LoadCombination lc = sm.getModel().getLoadCombination(dualVarBcId);
//    sm.getSolution().setLoadCombination(lc);
//  }
//
//  /**
//   * Resets the information into the nodes to an empty state.
//   */
//  public void resetValues(ThermoMechanicalSimulationManager sm) {
//   try {
//      Iterator<Node> nodeIterator = sm.getModel().getNodesList().iterator();
//      while (nodeIterator.hasNext()) {
//        Node node = nodeIterator.next();
//        node.assignInitialState();
//        node.setNodeValues(Node.RESTRAINTS, this.getEmptyRestraints(sm));
//        node.setNodeValues(Node.PRE_STATE_VARIABLE, this.getEmptyPrescribedValues(sm));
//        node.setNodeValues(Node.DOF_LABELS, sm.getModel().getGlobalAnalysisModel().getDofLabels());
//      }
//    } catch(NullPointerException e) {      
//    }
//  }
//  
//  /**
//   * Auxiliary method for mounting a BooleanPointValues representing
//   * the restraints on a node on its initial state (free).
//   * @return A new vector whose size is given by the number of degrees
//   *     of freedom of the node.
//   */
//  private BooleanPointValues getEmptyRestraints(ThermoMechanicalSimulationManager sm) {
//    BooleanPointValues bpv = new BooleanPointValues();
//    int numberOfDof = sm.getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom();
//    for (int i = 0; i < numberOfDof; i++) {
//      bpv.addPointValue(false);
//    }          
//    return bpv;
//  }
//
//  /**
//   * Auxiliary method for mounting a DoublePointValues representing
//   * the prescribed values on a node state variable on its initial state (free).
//   * @return A new vector whose size is given by the number of degrees
//   *     of freedom of the node.
//   */
//  private DoublePointValues getEmptyPrescribedValues(ThermoMechanicalSimulationManager sm) {
//    DoublePointValues dpv = new DoublePointValues();
//    int numberOfDof = sm.getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom();
//    for (int i = 0 ;i < numberOfDof; i++) {
//      dpv.addPointValue(0.0);    
//    }      
//    return dpv;
//  }
//  

  @Override
  public void applyInitialCondition(SimulationManager sm, String initialCondId) {
    // TODO Auto-generated method stub
    
  }
}
