package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;

public class CKZKirchhoffPlaneShell extends KirchhoffPlaneShell implements
		Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/** 
	 * Constructs a new CKZKirchhoffPlaneShell.
	 */	
	public CKZKirchhoffPlaneShell() {
		super.setPlateAnalysisModel (new CKZKirchhoffPlate()) ;
	}
	
	@Override
	public String getLabel() {
		return "CKZKirchhoffPlaneShell";
	}

}
