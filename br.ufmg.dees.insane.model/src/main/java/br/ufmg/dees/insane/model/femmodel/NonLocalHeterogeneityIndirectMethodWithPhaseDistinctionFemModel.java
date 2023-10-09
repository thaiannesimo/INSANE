package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManagerWithPhaseDistinction;
import br.ufmg.dees.insane.model.modeldatamanager.SdmpDataManager;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ListIterator;

/**
 * A class representing a NonLocal FEM model for Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023, (11/09/2023)
 * @see NonLocalFemModel
 **/

public class NonLocalHeterogeneityIndirectMethodWithPhaseDistinctionFemModel extends NonLocalFemModel implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private NonLocalDataManagerWithPhaseDistinction domainPhaseDistinction;
	private HeterogeneityIndirectMethodDataManager indirectMethod;

    public void init() {
      // initializing the model
      this.initFemModel();
      initHeteroneity();
      setUpNonLocalDegenerations();
      setUpNonLocalDataManager();
    }

	  /**
	   * Init Heterogeneity
	   */
	  private void initHeteroneity() {
		    indirectMethod = new HeterogeneityIndirectMethodDataManager(this);       
		    indirectMethod.init();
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