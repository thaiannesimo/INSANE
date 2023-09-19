package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;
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

public class NonLocalHeterogeneityIndirectMethodFemModel extends NonLocalFemModel implements Serializable {

	private static final long serialVersionUID = 1L;

	private HeterogeneityIndirectMethodDataManager indirectMethod;
	  
	public void init() {
		// initializing the model
		super.init();    
	    indirectMethod = new HeterogeneityIndirectMethodDataManager(this);       
	    indirectMethod.init();
	}

}