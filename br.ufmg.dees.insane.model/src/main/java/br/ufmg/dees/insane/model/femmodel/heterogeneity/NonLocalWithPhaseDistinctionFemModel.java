package br.ufmg.dees.insane.model.femmodel.heterogeneity;

import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManagerWithPhaseDistinction;

import java.io.Serializable;

/**
 * A class representing a NonLocal FEM model for Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023, (11/09/2023)
 * @see NonLocalFemModel
 **/

public class NonLocalWithPhaseDistinctionFemModel extends NonLocalHeterogeneityFemModel implements Serializable {

	  private static final long serialVersionUID = 1L;
	  private NonLocalDataManagerWithPhaseDistinction domainPhaseDistinction;

    /**
     * (non-Javadoc).
     * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
     */
    public void init() {
      // initializing the model
      this.initFemModel();
      setUpNonLocalDegenerations();
      setUpNonLocalDataManager();
    }
    
    /**
    *
    */
   protected void setUpNonLocalDataManager() {
     // initializing the nonlocal domain
	 domainPhaseDistinction = new NonLocalDataManagerWithPhaseDistinction(this);
     domainPhaseDistinction.setDimL(this.getDistributionFunction().getDimL());
     domainPhaseDistinction.init();
   }
	
   
	public NonLocalDataManagerWithPhaseDistinction getDomainWithPhaseDistinction() {
		return domainPhaseDistinction;
	}

	public void setDomainWithPhaseDistinction(NonLocalDataManagerWithPhaseDistinction domainPhaseDistinction) {
		this.domainPhaseDistinction = domainPhaseDistinction;
	}
    
}