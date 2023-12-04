package br.ufmg.dees.insane.model.femmodel.heterogeneity;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.modeldatamanager.SdmpDataManager;

import java.io.Serializable;
import java.util.ListIterator;

/**
 * A class representing a Statistical Distribution of Multiple Phases FEM model.
 * @author Matheus Moreno Fortes
 * @since August 2010, (30/08/2023)
 * @see FemModel
 **/

public class SdmpFemModel extends HeterogeneityFemModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private SdmpDataManager sdmpDataManager;
  
  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();   
    sdmpDataManager = new SdmpDataManager(this);
    sdmpDataManager.initPhases3D(this.getPhases());
    System.exit(0);
  }


}