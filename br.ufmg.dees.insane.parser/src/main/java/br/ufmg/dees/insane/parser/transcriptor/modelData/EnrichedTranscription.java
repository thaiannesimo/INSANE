package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the model for the enrichment of the ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class EnrichedTranscription {

	private String id;
	private String classE;
	private int[][] g;
	private int nG;

	public EnrichedTranscription(String id, String classe, int[][] g, int nG) {
		super();
		this.id = id;
		this.classE = classe;
		this.g = g;
		this.nG = nG;
	}

	public EnrichedTranscription(String id, int nG) {
		super();
		this.id = id;
		this.classE = "PolynomialEnrichment";
		this.g = new int[3][nG];
		this.nG = nG;
	}

	public EnrichedTranscription(String id) {
		super();
		this.id = id;
	}
	
	public EnrichedTranscription() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getClassE() {
		return classE;
	}

	public void setClassE(String classe) {
		this.classE = classe;
	}

	public int[][] getG() {
		return g;
	}

	public void setG(int[][] g) {
		this.g = g;
	}

	public int getnG() {
		return nG;
	}

	public void setnG(int nG) {
		this.nG = nG;
	}

	public int[][] fillingEnrichment(int[] X, int[] Y, int[] Z){
		int[][] g = new int[3][this.getnG()];

		for (int i = 0; i < 3; i++) {		
			if (i == 0) {
				g[i] = X;
			}
			else
				if (i == 1) {
					g[i] = Y;
				}
				else
					if (i == 2) {
						g[i] = Z;
					}
		}

		return g;
	}

	public String printG(int n){
		String s = "";

		for (int i = 0; i < this.getnG() - 1; i++) {
			s += this.getG()[n][i]+" ";
		}
		for (int i = this.getnG() - 1; i < this.getnG(); i++) {
			s += this.getG()[n][i]+"";
		}

		return s;
	}

}
