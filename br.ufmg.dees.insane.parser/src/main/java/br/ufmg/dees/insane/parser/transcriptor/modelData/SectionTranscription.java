package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the section in the model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class SectionTranscription {

	private double a;
	private double ix;
	private double iy;
	private double iz;
	private String id;
	private double h;
	private double t;
	private String classe;
	private MaterialTranscription mat;

	public SectionTranscription(double a, double ix, double iy, double iz, String id,
			double h, double t, String classe, MaterialTranscription mat) {
		super();
		this.a = a;
		this.ix = ix;
		this.iy = iy;
		this.iz = iz;
		this.id = id;
		this.h = h;
		this.t = t;
		this.classe = classe;
		this.mat = mat;
	}

	public SectionTranscription(String id, MaterialTranscription mat) {
		super();
		this.a = 0.0;
		this.ix = 0.0;
		this.iy = 0.0;
		this.iz = 0.0;
		this.id = id;
		this.h = 0.0;
		this.t = 1.0;
		this.classe = "PrescribedDegeneration";
		this.mat = mat;
	}

	public SectionTranscription() {
		super();
	}

	public double getA() {
		return a;
	}

	public void setA(double a) {
		this.a = a;
	}

	public double getIx() {
		return ix;
	}

	public void setIx(double ix) {
		this.ix = ix;
	}

	public double getIy() {
		return iy;
	}

	public void setIy(double iy) {
		this.iy = iy;
	}

	public double getIz() {
		return iz;
	}

	public void setIz(double iz) {
		this.iz = iz;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public double getH() {
		return h;
	}

	public void setH(double h) {
		this.h = h;
	}

	public double getT() {
		return t;
	}

	public void setT(double t) {
		this.t = t;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public MaterialTranscription getMat() {
		return mat;
	}

	public void setMat(MaterialTranscription mat) {
		this.mat = mat;
	}

}
