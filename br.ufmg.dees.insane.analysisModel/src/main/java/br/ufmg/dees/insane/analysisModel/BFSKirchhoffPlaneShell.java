package br.ufmg.dees.insane.analysisModel;

import java.io.Serializable;

public class BFSKirchhoffPlaneShell extends KirchhoffPlaneShell implements
		Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/** 
	 * Constructs a new BFSKirchhoffPlaneShell.
	 */	
	public BFSKirchhoffPlaneShell() {
		super.setPlateAnalysisModel( new BFSKirchhoffPlate()) ;
	}
	
	@Override
	public String getLabel() {
		return "BFSKirchhoffPlaneShell";
	}

}
