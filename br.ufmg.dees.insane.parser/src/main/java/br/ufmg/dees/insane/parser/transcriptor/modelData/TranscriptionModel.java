package br.ufmg.dees.insane.parser.transcriptor.modelData;


public class TranscriptionModel {

	private NodeTranscription[] nodes;
	private MaterialTranscription[] materiais;
	private SectionTranscription[] secoes;
	private ElementTranscription[] elementos;
	private ElementTypeTranscription[] elementosTipos;
	private EnrichedTranscription[] enriquecimentos;
	private String classe;
	private String problema;
	private String analise;
	private LoadingTranscription[] car;

	public TranscriptionModel(NodeTranscription[] nos, MaterialTranscription[] materiais, SectionTranscription[] secoes, ElementTranscription[] elementos,
			ElementTypeTranscription[] elementosTipos, String classe, String problema, String analise,
			LoadingTranscription[] car) {
		super();
		this.nodes = nos;
		this.materiais = materiais;
		this.secoes = secoes;
		this.elementos = elementos;
		this.elementosTipos = elementosTipos;
		this.classe = classe;
		this.problema = problema;
		this.analise = analise;
		this.car = car;
	}

	public TranscriptionModel(int nN, int nM, int nS, int nE, int nC, String classe, String problema,
			String analise) {
		super();
		this.nodes = new NodeTranscription[nN];
		this.materiais = new MaterialTranscription[nM];
		this.secoes = new SectionTranscription[nS];
		this.elementos = new ElementTranscription[nE];
		this.car = new LoadingTranscription[nC];
		this.classe = classe;
		this.problema = problema;
		this.analise = analise;
	}

	public TranscriptionModel(String classe, String problema) {
		super();
		this.classe = classe;
		this.problema = problema;
	}
	
	public TranscriptionModel() {
		
	}

	public NodeTranscription[] getNodes() {
		return nodes;
	}

	public void setNodes(NodeTranscription[] nos) {
		this.nodes = nos;
	}

	public MaterialTranscription[] getMateriais() {
		return materiais;
	}

	public void setMateriais(MaterialTranscription[] materiais) {
		this.materiais = materiais;
	}

	public SectionTranscription[] getSecoes() {
		return secoes;
	}

	public void setSecoes(SectionTranscription[] secoes) {
		this.secoes = secoes;
	}

	public ElementTranscription[] getElementos() {
		return elementos;
	}

	public void setElementos(ElementTranscription[] elementos) {
		this.elementos = elementos;
	}

	public ElementTypeTranscription[] getElementosTipos() {
		return elementosTipos;
	}

	public void setElementosTipos(ElementTypeTranscription[] elementosTipos) {
		this.elementosTipos = elementosTipos;
	}

	public EnrichedTranscription[] getEnriquecimentos() {
		return enriquecimentos;
	}

	public void setEnriquecimentos(EnrichedTranscription[] enriquecimentos) {
		this.enriquecimentos = enriquecimentos;
	}

	public String getClasse() {
		return classe;
	}

	public void setClasse(String classe) {
		this.classe = classe;
	}

	public String getProblema() {
		return problema;
	}

	public void setProblema(String problema) {
		this.problema = problema;
	}

	public String getAnalise() {
		return analise;
	}

	public void setAnalise(String analise) {
		this.analise = analise;
	}	

	public LoadingTranscription[] getCar() {
		return car;
	}

	public void setCar(LoadingTranscription[] car) {
		this.car = car;
	}

	public NodeTranscription getNo(String id){
		for (int i = 0; i < nodes.length; i++) {
			if(nodes[i].getId().equalsIgnoreCase(id))
				return nodes[i];		
		}
		return null;
	}
	
	public MaterialTranscription getMaterial(String id){
		for (int i = 0; i < materiais.length; i++) {
			if(materiais[i].getId().equalsIgnoreCase(id))
				return materiais[i];
		}
		return null;
	}
	
	public ElementTranscription getElemento(String id){
		for (int i = 0; i < elementos.length; i++) {
			if(elementos[i].getId().equalsIgnoreCase(id))
				return elementos[i];
		}
		return null;
	}
	
	public ElementTypeTranscription getElementoTipo(String id){
		for (int i = 0; i < elementosTipos.length; i++) {
			if(elementosTipos[i].getId().equalsIgnoreCase(id))
				return elementosTipos[i];
		}
		return null;
	}
	
	public SectionTranscription getSecoes(String id){
		for (int i = 0; i < secoes.length; i++) {
			if(secoes[i].getId().equalsIgnoreCase(id))
				return secoes[i];
		}
		return null;
	}
	
	public EnrichedTranscription getEnriquecimento(String id){
		for (int i = 0; i < enriquecimentos.length; i++) {
			if(enriquecimentos[i].getId().equalsIgnoreCase(id)){
				return enriquecimentos[i];
			}
			else
				if (id.equalsIgnoreCase("Tipo 0")) {
					EnrichedTranscription enr0 = new EnrichedTranscription("Tipo 0");
					return enr0;
				}
		}
		return null;
	}
	
	public void setNo(int p, NodeTranscription n){
		if ((p >= 0 )&& (p < nodes.length))
			nodes[p] = n;
	}

	public void setMaterial(int p, MaterialTranscription m){
		if ((p >= 0 )&& (p < materiais.length))
			materiais[p] = m;
	}

	public void setSecao(int p, SectionTranscription s){
		if ((p >= 0 )&& (p < secoes.length))
			secoes[p] = s;
	}
	
	public void setElemento(int p, ElementTranscription el){
		if ((p >= 0 )&& (p < elementos.length))
			elementos[p] = el;
	}
	
	public void setCarregamento(int p, LoadingTranscription c){
		if ((p >= 0) && (p < car.length))
			car[p] = c;
	}

}
