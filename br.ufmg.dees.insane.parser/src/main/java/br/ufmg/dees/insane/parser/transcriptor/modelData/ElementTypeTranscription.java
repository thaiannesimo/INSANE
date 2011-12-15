package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the type of model element ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class ElementTypeTranscription {

	private String id;
	private String typeET;
	
	public ElementTypeTranscription(String id, String tipo) {
		super();
		this.id = id;
		this.typeET = tipo;
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getTypeET() {
		return typeET;
	}
	
	public void setTypeET(String tipo) {
		this.typeET = tipo;
	}
	
}
