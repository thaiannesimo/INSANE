package br.ufmg.dees.insane.model.femmodel.heterogeneity;

import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.HeterogeneityIndirectMethodDataManager;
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

public class NonLocalSdmpFemModel extends NonLocalHeterogeneityFemModel implements Serializable {

	private static final long serialVersionUID = 1L;

	private SdmpDataManager sdmpDataManager;

	public void init() {
		// initializing the model
		this.initFemModel();
	    long tempoInicial = System.currentTimeMillis();
		initHeteroneity();
	    System.out.println("o metodo executou em " + (System.currentTimeMillis() - tempoInicial));
		System.exit(0);
		setUpNonLocalDegenerations();
		setUpNonLocalDataManager();
	}

	/**
	 * Init Heterogeneity
	 */
	private void initHeteroneity() {
	    sdmpDataManager = new SdmpDataManager(this);     
	    sdmpDataManager.initPhases2(this.getPhases());
	}


}