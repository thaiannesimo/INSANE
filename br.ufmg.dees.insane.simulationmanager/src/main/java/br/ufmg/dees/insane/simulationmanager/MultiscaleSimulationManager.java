package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.Setuper;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsFemSetuper;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsSetuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Observable;

public class MultiscaleSimulationManager extends SinglePhysicsSimulationManager {
  
  /**
   * Constructor.
   */
  public MultiscaleSimulationManager() {
    super();
  }
  
  public MultiscaleDataManager getDataManager() {
    return (MultiscaleDataManager) dataManager;
  }

  public void setDataManager(MultiscaleDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  
  /**
   * Instantiate a default data manager for multiscale problems.
   */
  protected void initDataManager() {
    // Instantiate the data manager
    this.dataManager = new MultiscaleDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }
  
  /**
   * Get the setuper on this simulation manager object
   * 
   * @param setuper
   */
  
  public SinglePhysicsMultiscaleSetuper getSetuper() {
    return  (SinglePhysicsMultiscaleSetuper) setuper;
  }
  
  @Override
  public void update(Observable o, Object arg) {
    if (o instanceof Model) {
      if (fileSeq % filePrintInterval == 0) {
        generateOutput(dataManager.getModel(), solution, solution.getLoadCombination());
        fileSeq++;
      } else {
        fileSeq++;
      }
    } else if(((StaticEquilibriumPath)o).getStep().getConvergence()) {
        ((SinglePhysicsMultiscaleSetuper) setuper).downscale();
        IVector resp = ((SinglePhysicsMultiscaleSetuper) setuper).HomogenizeRVEVector(this.dataManager.getModel(), PhaseFieldStaggeredConstitutiveModel.STRAINS);
        ArrayList<Node> boundary = ((SinglePhysicsMultiscaleSetuper) setuper).getBoundaryNodes(this.dataManager.getModel());
        System.out.println("Passar informações para microescala");
        System.out.println("Convergir modelo da microescala");
        System.out.println("Passando informações para a macroescala");
        System.out.println("Calculando residuo");
        System.out.println("Testando convergência global");
      }
    }

}
