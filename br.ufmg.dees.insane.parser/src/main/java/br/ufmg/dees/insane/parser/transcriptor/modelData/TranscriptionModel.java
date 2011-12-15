package br.ufmg.dees.insane.parser.transcriptor.modelData;

/**
 * A class that represents the data model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class TranscriptionModel {

	private NodeTranscription[] nodes;
	private MaterialTranscription[] materials;
	private SectionTranscription[] sections;
	private ElementTranscription[] elements;
	private ElementTypeTranscription[] elementsTypes;
	private EnrichedTranscription[] enrichment;
	private String classC;
	private String problemP;
	private String analysis;
	private LoadingTranscription[] car;

	public TranscriptionModel(NodeTranscription[] nos, MaterialTranscription[] materiais, SectionTranscription[] secoes, ElementTranscription[] elementos,
			ElementTypeTranscription[] elementosTipos, String classe, String problema, String analise,
			LoadingTranscription[] car) {
		this.nodes = nos;
		this.materials = materiais;
		this.sections = secoes;
		this.elements = elementos;
		this.elementsTypes = elementosTipos;
		this.classC = classe;
		this.problemP = problema;
		this.analysis = analise;
		this.car = car;
	}

	public TranscriptionModel(int nN, int nM, int nS, int nE, int nC, String classe, String problema,
			String analise) {
		this.nodes = new NodeTranscription[nN];
		this.materials = new MaterialTranscription[nM];
		this.sections = new SectionTranscription[nS];
		this.elements = new ElementTranscription[nE];
		this.car = new LoadingTranscription[nC];
		this.classC = classe;
		this.problemP = problema;
		this.analysis = analise;
	}

	public TranscriptionModel(String classe, String problema) {
		this.classC = classe;
		this.problemP = problema;
	}

	public TranscriptionModel() {

	}

	public NodeTranscription[] getNodes() {
		return nodes;
	}

	public void setNodes(NodeTranscription[] nos) {
		this.nodes = nos;
	}

	public MaterialTranscription[] getMaterials() {
		return materials;
	}

	public void setMaterials(MaterialTranscription[] materiais) {
		this.materials = materiais;
	}

	public SectionTranscription[] getSections() {
		return sections;
	}

	public void setSections(SectionTranscription[] secoes) {
		this.sections = secoes;
	}

	public ElementTranscription[] getElements() {
		return elements;
	}

	public void setElements(ElementTranscription[] elementos) {
		this.elements = elementos;
	}

	public ElementTypeTranscription[] getElementsTypes() {
		return elementsTypes;
	}

	public void setElementsTypes(ElementTypeTranscription[] elementosTipos) {
		this.elementsTypes = elementosTipos;
	}

	public EnrichedTranscription[] getEnrichment() {
		return enrichment;
	}

	public void setEnrichment(EnrichedTranscription[] enriquecimentos) {
		this.enrichment = enriquecimentos;
	}

	public String getClassC() {
		return classC;
	}

	public void setClassC(String classe) {
		this.classC = classe;
	}

	public String getProblemP() {
		return problemP;
	}

	public void setProblemP(String problema) {
		this.problemP = problema;
	}

	public String getAnalysis() {
		return analysis;
	}

	public void setAnalysis(String analise) {
		this.analysis = analise;
	}	

	public LoadingTranscription[] getCar() {
		return car;
	}

	public void setCar(LoadingTranscription[] car) {
		this.car = car;
	}

	public NodeTranscription getNode(String id){
		for (int i = 0; i < nodes.length; i++) {
			if(nodes[i].getId().equalsIgnoreCase(id))
				return nodes[i];		
		}
		return null;
	}

	public MaterialTranscription getMaterial(String id){
		for (int i = 0; i < materials.length; i++) {
			if(materials[i].getId().equalsIgnoreCase(id))
				return materials[i];
		}
		return null;
	}

	public ElementTranscription getElement(String id){
		for (int i = 0; i < elements.length; i++) {
			if(elements[i].getId().equalsIgnoreCase(id))
				return elements[i];
		}
		return null;
	}

	public ElementTypeTranscription getElementType(String id){
		for (int i = 0; i < elementsTypes.length; i++) {
			if(elementsTypes[i].getId().equalsIgnoreCase(id))
				return elementsTypes[i];
		}
		return null;
	}

	public SectionTranscription getSection(String id){
		for (int i = 0; i < sections.length; i++) {
			if(sections[i].getId().equalsIgnoreCase(id))
				return sections[i];
		}
		return null;
	}

	public EnrichedTranscription getEnrichment(String id){
		for (int i = 0; i < enrichment.length; i++) {
			if(enrichment[i].getId().equalsIgnoreCase(id)){
				return enrichment[i];
			}
			else
				if (id.equalsIgnoreCase("Tipo 0")) {
					EnrichedTranscription enr0 = new EnrichedTranscription("Tipo 0");
					return enr0;
				}
		}
		return null;
	}

	public void setNode(int p, NodeTranscription n){
		if ((p >= 0 )&& (p < nodes.length))
			nodes[p] = n;
	}

	public void setMaterial(int p, MaterialTranscription m){
		if ((p >= 0 )&& (p < materials.length))
			materials[p] = m;
	}

	public void setSection(int p, SectionTranscription s){
		if ((p >= 0 )&& (p < sections.length))
			sections[p] = s;
	}

	public void setElement(int p, ElementTranscription el){
		if ((p >= 0 )&& (p < elements.length))
			elements[p] = el;
	}

	public void setLoading(int p, LoadingTranscription c){
		if ((p >= 0) && (p < car.length))
			car[p] = c;
	}

}
