package br.ufmg.dees.insane.ui.rich.postp;

import java.util.Locale;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.ModelList;

public class InsaneInterfacePostp extends InsaneInterface{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private ModelList modelList = new ModelList();
	
	public InsaneInterfacePostp(Locale locale) {
		super(locale);
	}

	public ModelList getModelList() {
		return modelList;
	}

	public void setModelList(ModelList modelList) {
		this.modelList = modelList;
	}

//*******************************************************************
}//end of this class
