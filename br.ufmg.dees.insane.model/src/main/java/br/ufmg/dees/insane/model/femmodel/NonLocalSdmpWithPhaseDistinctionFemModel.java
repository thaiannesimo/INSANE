package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.materialdescription.PhaseData;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManagerWithPhaseDistinction;
import br.ufmg.dees.insane.model.modeldatamanager.SdmpDataManager;

import java.io.Serializable;
import java.util.ArrayList;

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
	  private NonLocalDataManagerWithPhaseDistinction domainPhaseDistinction;
	  private SdmpDataManager sdmpDataManager;
	  private ArrayList<PhaseData> phases;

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
      System.exit(0);
    }

	  /**
	   * Init Heterogeneity
	   */
    private void initHeteroneity() {
			sdmpDataManager = new SdmpDataManager(this);     
			sdmpDataManager.initPhases(phases);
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

	public ArrayList<PhaseData> getPhases() {
		return phases;
	}

	public void setPhases(ArrayList<PhaseData> phases) {
		this.phases = phases;
	}

  public SdmpDataManager getSdmpDataManager() {
    return sdmpDataManager;
  }

  public void setSdmpDataManager(SdmpDataManager sdmpDataManager) {
    this.sdmpDataManager = sdmpDataManager;
  }
	  
}