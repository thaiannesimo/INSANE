package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.modeldatamanager.SDMPDataManager;

import java.io.Serializable;

/**
 * A class representing a NonLocal FEM model for Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since September 2023, (11/09/2023)
 * @see NonLocalFemModel
 **/

public class NonLocalSDMPFemModel extends NonLocalFemModel implements Serializable {

	private static final long serialVersionUID = 1L;

	 private SDMPDataManager sdmpDataManager;
	  
	public void init() {
		// initializing the model
		super.init();    
	    sdmpDataManager = new SDMPDataManager(this);     
	    sdmpDataManager.init9();
	}

}