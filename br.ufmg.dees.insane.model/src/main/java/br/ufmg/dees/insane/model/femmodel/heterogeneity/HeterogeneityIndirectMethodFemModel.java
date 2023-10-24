package br.ufmg.dees.insane.model.femmodel.heterogeneity;


import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;


import java.io.Serializable;
import java.util.ListIterator;

/**
 * A class representing a Heterogeneity Indirect Method FEM model.
 * @author Matheus Moreno Fortes
 * @since September 2023, (17/09/2023)
 * @see FemModel
 **/

public class HeterogeneityIndirectMethodFemModel extends HeterogeneityFemModel implements Serializable {

  private static final long serialVersionUID = 1L;
  
  private HeterogeneityIndirectMethodDataManager indirectMethod;
  
  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();
    indirectMethod = new HeterogeneityIndirectMethodDataManager(this);       
    indirectMethod.init(this.getPhases());
  
  }


}