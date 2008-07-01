package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;


public class ReissnerMindlinPlaneShell extends PlaneShell implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a new ReissnerMindlinPlaneShell.
	 */	
	public ReissnerMindlinPlaneShell() {
		super.setPlateAnalysisModel(new ReissnerMindlinPlate());
	}

	@Override
	public String getLabel() {
		return "ReissnerMindlinPlaneShell";
	}

	
	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nxx", "Nyy", "Nxy", "Mxx", "Myy", "Mxy", "Qxz", "Qyz"};
		return dLabels;
	}

}
