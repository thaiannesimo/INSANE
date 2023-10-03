package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.SdmpDataManager;

import java.io.Serializable;

/**
 * A class representing a NonLocal FEM model for Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023, (11/09/2023)
 * @see NonLocalFemModel
 **/

public class NonLocalSdmpWithPhaseDistinctionFemModel extends NonLocalFemModel implements Serializable {

	  private static final long serialVersionUID = 1L;
	  private SdmpDataManager sdmpDataManager;

    /**
     * (non-Javadoc).
     * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
     */
    public void init() {
      // initializing the model
      this.initFemModel();
      initHeteroneity();
      setUpNonLocalDegenerations();
      setUpNonLocalDataManager();
    }

	  /**
	   * Init Possible Heterogeneity
	   */
    private void initHeteroneity() {
			sdmpDataManager = new SdmpDataManager(this);     
			sdmpDataManager.init9();
	  }
	  
    /**
     *
     */
    protected void setUpNonLocalDataManager() {
      // initializing the nonlocal domain
      NonLocalDataManager dataManager = new NonLocalDataManager(this);
      this.setDomain(dataManager);
      dataManager.setDimL(this.getDistributionFunction().getDimL());
      dataManager.initWithPhaseDistinction();
    }
	  
}