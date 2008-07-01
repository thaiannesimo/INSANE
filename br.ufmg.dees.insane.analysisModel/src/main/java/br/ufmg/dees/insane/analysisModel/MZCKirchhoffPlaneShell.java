package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;

public class MZCKirchhoffPlaneShell extends KirchhoffPlaneShell implements
		Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a new MZCKirchhoffPlaneShell.
	 */	
	public MZCKirchhoffPlaneShell() {
		super.setPlateAnalysisModel ( new MZCKirchhoffPlate()) ;
	}
	
	
	@Override
	public String getLabel() {
		return "MZCKirchhoffPlaneShell";
	}

}
