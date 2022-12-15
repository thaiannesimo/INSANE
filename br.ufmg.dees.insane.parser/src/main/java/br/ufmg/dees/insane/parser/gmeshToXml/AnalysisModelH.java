package br.ufmg.dees.insane.parser.gmeshToXml;

import java.util.HashMap;

public enum AnalysisModelH {
	//ANALYSIS_MODEL_NAME("Name in Insane", "DOFs labels")
	PLANE_STRESS_PHASE_FIELD_STAGGERED_SOLVER("PlaneStressPhaseFieldStaggeredSolver", "Dx Dy PF"),
	PLANE_STRAIN_PHASE_FIELD_STAGGERED_SOLVER("PlaneStrainPhaseFieldStaggeredSolver", "Dx Dy PF");
	
	private final String insaneName;
	private final String dofLabels;
	public static final HashMap<String, AnalysisModelH> BY_INSANE_NAME = new HashMap<>();
	
	static {
        for (AnalysisModelH e : values()) {
            BY_INSANE_NAME.put(e.insaneName, e);
        }
    }
	
	private AnalysisModelH(String insaneName, String dofLabels) {
	    this.insaneName = insaneName;
	    this.dofLabels = dofLabels;
	  }

	public String getInsaneName() {
		return insaneName;
	}

	public String getDofLabels() {
		return dofLabels;
	}
	
	
}
