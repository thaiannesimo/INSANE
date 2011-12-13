package br.ufmg.dees.insane.parser.transcriptor.modelData;

public class LoadingTranscription {

	private String id;
	private String tipo;

	public LoadingTranscription(String id, String tipo) {
		super();
		this.id = id;
		this.tipo = tipo;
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

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

}
