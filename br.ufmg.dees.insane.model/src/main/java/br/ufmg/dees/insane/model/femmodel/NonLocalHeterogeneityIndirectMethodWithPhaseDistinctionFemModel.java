package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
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
	  private HeterogeneityIndirectMethodDataManager indirectMethod;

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
		    indirectMethod = new HeterogeneityIndirectMethodDataManager(this);       
		    indirectMethod.init();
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