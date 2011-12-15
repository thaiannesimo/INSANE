package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the incidence of model elements of the ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class ElementTranscription {

	private NodeTranscription[] inc;
	private String id;
	private String classe;
	private String modConst;
	private SectionTranscription sec;
	private TranscriptionModel md;
	private int[] orderIntegration;

	public ElementTranscription(NodeTranscription[] inc, String id, String classe, String modConst,
			SectionTranscription sec, TranscriptionModel md, int[] ordemIntegracao) {
		super();
		this.inc = inc;
		this.id = id;
		this.classe = classe;
		this.modConst = modConst;
		this.sec = sec;
		this.md = md;
		this.orderIntegration = ordemIntegracao;
	}

	public ElementTranscription(NodeTranscription[] inc, String id, String classe, SectionTranscription sec, TranscriptionModel md) {
		super();
		this.inc = inc;
		this.id = id;
		this.classe = classe;
		this.modConst = "LinearElasticConstModel";
		this.sec = sec;
		this.md = md;
	}

	public ElementTranscription() {
		super();
	}

	public NodeTranscription[] getInc() {
		return inc;
	}

	public void setInc(NodeTranscription[] inc) {
		this.inc = inc;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public String getModConst() {
		return modConst;
	}

	public void setModConst(String modConst) {
		this.modConst = modConst;
	}

	public SectionTranscription getSec() {
		return sec;
	}

	public void setSec(SectionTranscription sec) {
		this.sec = sec;
	}

	public TranscriptionModel getMd() {
		return md;
	}

	public void setMd(TranscriptionModel md) {
		this.md = md;
	}

	public int[] getOrderIntegration() {
		return orderIntegration;
	}

	public void setOrderIntegration(int[] ordemIntegracao) {
		this.orderIntegration = ordemIntegracao;
	}

	public String printInc(){
		String s = "";

		for (int i = 0; i < this.getInc().length - 1; i++) {		
			s += this.getInc()[i].getId() +" ";
		}
		for (int i = this.getInc().length - 1; i < this.getInc().length; i++) {		
			s += this.getInc()[i].getId() +"";
		}

		return s;
	}

	public String printOrdInt(){
		String s = "";

		for (int i = 0; i < this.getOrderIntegration().length - 1; i++) {		
			s += this.getOrderIntegration()[i] +" ";
		}
		for (int i = this.getOrderIntegration().length - 1; i < this.getOrderIntegration().length; i++) {		
			s += this.getOrderIntegration()[i] +"";
		}

		return s;
	}

}
