package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the material model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class MaterialTranscription {

	private double e;
	private double n;
	private double g;
	private String id;
	private String classM;

	public MaterialTranscription(double e, double n, double g, String id, String classe) {
		super();
		this.e = e;
		this.n = n;
		this.g = g;
		this.id = id;
		this.classM = classe;
	}

	public MaterialTranscription(double e, double n, double g) {
		super();
		this.e = e;
		this.n = n;
		this.g = g;
		this.id = "mat1";
		this.classM = "LinearElasticIsotropic";
	}

	public MaterialTranscription() {
		super();
	}

	public double getE() {
		return e;
	}

	public void setE(double e) {
		this.e = e;
	}

	public double getN() {
		return n;
	}

	public void setN(double n) {
		this.n = n;
	}

	public double getG() {
		return g;
	}

	public void setG(double g) {
		this.g = g;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getClassM() {
		return classM;
	}

	public void setClassM(String classe) {
		this.classM = classe;
	}

}
