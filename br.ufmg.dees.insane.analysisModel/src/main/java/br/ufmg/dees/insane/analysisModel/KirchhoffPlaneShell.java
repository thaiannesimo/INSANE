package br.ufmg.dees.insane.analysisModel;


public class KirchhoffPlaneShell extends PlaneShell {

	public AnalysisModel setPlateAnalysisModel;


	@Override
	public String getLabel() {
		return "KirchhoffPlaneShell";
	}

	
	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"Nxx", "Nyy", "Nxy", "Mxx", "Myy", "Mxy"};
		return dLabels;
	}

}
