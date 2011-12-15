package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the loading for the model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class LoadingTranscription {

	private String id;
	private String type;

	public LoadingTranscription(String id, String tipo) {
		super();
		this.id = id;
		this.type = tipo;
	}
	
	public LoadingTranscription(String id) {
		super();
		this.id = id;
	}
	
	public LoadingTranscription() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getType() {
		return type;
	}

	public void setType(String tipo) {
		this.type = tipo;
	}

}
