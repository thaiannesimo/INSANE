package br.ufmg.dees.insane.parser;


import br.ufmg.dees.insane.model.postp.GeoPostpModel;

/**
 * 
 * @author Samuel Silva Penna
 * @since 14/06/2006
 */
public interface ParserPostpModel {

	public void fillPostpModel() throws Exception;
	
	public GeoPostpModel getGeoPostpModel();
	
	public void setGeoPostpModel(GeoPostpModel model);
	
}
