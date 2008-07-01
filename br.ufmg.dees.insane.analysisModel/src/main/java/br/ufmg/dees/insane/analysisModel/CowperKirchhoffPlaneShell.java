package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;

public class CowperKirchhoffPlaneShell extends KirchhoffPlaneShell implements
		Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a new CowperKirchhoffPlaneShell.
	 */	
	public CowperKirchhoffPlaneShell() {
		super.setPlateAnalysisModel ( new CowperKirchhoffPlate()) ;
	}	
	
	@Override
	public String getLabel() {
		return "CowperKirchhoffPlaneShell";
	}

}
