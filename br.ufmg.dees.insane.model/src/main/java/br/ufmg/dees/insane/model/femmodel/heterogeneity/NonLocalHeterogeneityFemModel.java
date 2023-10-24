package br.ufmg.dees.insane.model.femmodel.heterogeneity;

import br.ufmg.dees.insane.materialmedia.materialdescription.PhaseData;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a NonLocal FEM model for Statistical Distribution of
 * Multiple Phases.
 * 
 * @author Matheus Moreno Fortes
 * @since October 2023, (22/10/2023)
 * @see NonLocalFemModel
 **/

public class NonLocalHeterogeneityFemModel extends NonLocalFemModel implements Serializable {

	private static final long serialVersionUID = 1L;
	private ArrayList<PhaseData> phases;


	public ArrayList<PhaseData> getPhases() {
		return phases;
	}

	public void setPhases(ArrayList<PhaseData> phases) {
		this.phases = phases;
	}

}