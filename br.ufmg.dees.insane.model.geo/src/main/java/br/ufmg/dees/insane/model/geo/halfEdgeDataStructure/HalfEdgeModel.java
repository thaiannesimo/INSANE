package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

public class HalfEdgeModel implements Serializable, Cloneable{
	
    /**   */
	private static final long serialVersionUID = 1L;
	
	private LinkedList<Edge> edgesList = new LinkedList<Edge>();
    private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();
    private LinkedList<Vertex> additionalVerticesList = new LinkedList<Vertex>();
    private LinkedList<Face> facesList = new LinkedList<Face>();
    private LinkedList<PlanarSubdivision> PlanarSubdivision = new LinkedList<PlanarSubdivision>();
    private String id = new String();
 
    public HalfEdgeModel(){}
    
//  *********************************************************************************************
    /** The method fill a face by it vertices and the face id. 
     *  Edges list of the face are filled, as well the halfEdeges list, Loops list.
     *  At last the face is added to the model. 	
     * @param vertices The List of vertices of this face.
     * @param faceId The identification of this face.
     */
    public void fillModelFromAFace(LinkedList<Vertex> vertices, String faceId){
    	    	
    	int i;
    	Edge edge; 
    	HalfEdge he;
    	// a loop is created
    	Loop loop = new Loop(faceId);
    	// thisa for creates the edges and halfeEdges and add them to the model.
    	for(i=0;i<vertices.size();i++){
    		// Check if the vertice was added. If it does, search the respective vertex and put it on the list.
    		// If it doesn't just put it on the list.
    		if(this.checkVertex((Vertex)vertices.get(i),this.verticesList)){
    			Vertex v = (Vertex)(this.searchVertex((Vertex)vertices.get(i),this.verticesList));
    			int cont = vertices.indexOf((Vertex)vertices.get(i));
    			vertices.remove((Vertex)vertices.get(i));
    			vertices.add(cont,v);
    		}else{
    			this.verticesList.add(vertices.get(i));
    		}
    		// Starts creeating the data structure
    		if((i+1) == vertices.size()){
    			//A edge is create.
    			edge = new Edge((Vertex)vertices.get(i),(Vertex)vertices.getFirst());
        		// Check if the edge exist. If it does, search the respective edge and put it on the list.
        		// If it doesn't create the edge and put it on the list.
    			if(this.checkEdge(edge, this.edgesList)){
    				edge = this.searchEdge(edge, this.edgesList);
    				he = new HalfEdge((Vertex)vertices.get(i),loop,edge);
        			//  The halfEdegs are created and add in the loop list of this face. 
        			loop.getHalfEdgeList().add(he);
    			}else{
    				he = new HalfEdge((Vertex)vertices.get(i),loop,edge);
        			loop.getHalfEdgeList().add(he);
    				this.edgesList.add(edge);
    			}		 
    		}else{
    			edge = new Edge((Vertex)vertices.get(i),(Vertex)vertices.get(i+1));
    			if(this.checkEdge(edge, this.edgesList)){
    				edge = this.searchEdge(edge, this.edgesList);
    				he = new HalfEdge((Vertex)vertices.get(i),loop,edge);
        			loop.getHalfEdgeList().add(he);
    			}else{
    				he = new HalfEdge((Vertex)vertices.get(i),loop,edge);
        			loop.getHalfEdgeList().add(he);
    				this.edgesList.add(edge);
    			}
    		}
    	
    	}
    	this.facesList.add(new Face(faceId,loop));
    	loop.setFace((Face)this.getFace(faceId));
    }
//  *********************************************************************************************   
    /*	
     * Caso duas edges possuam os mesmos vertices � porque elas s�o iguais:
     * Isto �:
     *  edge1.vStart == edge2.vEnd 
     *               e
     *  edge1.vEnd == edge2.vStart  
     */
	/**O m�todo compara duas arestas, se elas forem iguais retorna true, se n�o retorna false
	 * @param edge
	 * @param edgesList
	 * @return compare
	 */
	public boolean checkEdge(Edge edge, LinkedList<Edge> edgesList){
		boolean compare = false;
		ListIterator<Edge> itr = edgesList.listIterator();	
		while(itr.hasNext()){
			Edge ed = itr.next();
			if(ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())){
				return true;
			}else if(ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())){
				return true;
			 }else{
				 continue;
			}
		}
	return compare;
	}
	
	/** O m�todo busca, na lista do modelo, uma aresta igual a aresta passada de parametro, e a retorna
	 * @param edge
	 * @param edgesList
	 * @return
	 */
	public Edge searchEdge(Edge edge, LinkedList<Edge> edgesList){
		Edge edgeReturn = edge;
		ListIterator<Edge> itr = edgesList.listIterator();	
		while(itr.hasNext()){
			Edge ed = itr.next();
			if(ed.getVStart().getId().equals(edge.getVStart().getId()) && ed.getVEnd().getId().equals(edge.getVEnd().getId())){
				edgeReturn = ed;
			}else if(ed.getVStart().getId().equals(edge.getVEnd().getId()) && ed.getVEnd().getId().equals(edge.getVStart().getId())){
				edgeReturn = ed;
			 }
		}
	return edgeReturn;
	}
	
	 
	/**O m�todo compara dois v�rtices, se eles forem iguais retorna true, se n�o retorna false
	 * @param vertice
	 * @param verticesList
	 * @return compare
	 */
	public boolean checkVertex(Vertex vertex, LinkedList<Vertex> verticesList){
		boolean compare = false;
		ListIterator<Vertex> itr = verticesList.listIterator();	
		while(itr.hasNext()){
			Vertex v = itr.next();
			if(v.getId().equals(vertex.getId())){
				return true;
			}else{
				 continue;
			}
		}
	return compare;
	}
	
	/** O m�todo busca, na lista do modelo, um v�rtice igual ao vertice passado de parametro, e o retorna
	 * @param vertex
	 * @param verticesList
	 * @return
	 */
	public Vertex searchVertex(Vertex vertex, LinkedList<Vertex> verticesList){
		Vertex v = new Vertex();
		ListIterator<Vertex> itr = verticesList.listIterator();	
		while(itr.hasNext()){
			v = itr.next();
			if(v.getId().equals(vertex.getId())){
				return  v;
			 }else{
				 continue;
			 }
		}
	return null;
	}
	

    /** inicializa as lista da determinada subdivis�o planar, com o id passado de parametro
     * @param id
     * @return
     */
    public PlanarSubdivision initModel(String id){
    	PlanarSubdivision modelo = new PlanarSubdivision(id);
    	//Setting the edges ID
    	for(int i=0;i<this.edgesList.size();i++){
    		((Edge)this.edgesList.get(i)).setId(i+1+"");
    	}
    	modelo.setEdgeList(this.edgesList);
    	modelo.setVertexList(this.verticesList);
    	modelo.setFaceList(this.facesList);
    	this.PlanarSubdivision.add(modelo);
    	return modelo;
    }
//*********************************************************************************************
// m�todos para a manipula��o das subdivis�es planares do modelo
    
	/** Retorna a planarSubdivision com a id passada
	 * @return Returns the planarSubdivision.
	 */
	public Object getPlanarSubdivision(String idPS) {
		PlanarSubdivision plnSub = new PlanarSubdivision();
		for(int i=0;i<this.PlanarSubdivision.size();i++){
			if(((PlanarSubdivision)this.PlanarSubdivision.get(i)).getId().equals(idPS)){
				plnSub = (PlanarSubdivision)this.PlanarSubdivision.get(i);
			}
		}
		return plnSub;
	}

	/** Troca a PlanarSubdivision com a determinada id, para a PlanarSubdivision passada de parametro
	 * @param planarSubdivision The planarSubdivision to set.
	 */
	public void setPlanarSubdivision(String idPS,PlanarSubdivision plnSub) {
		for(int i=0;i<this.PlanarSubdivision.size();i++){
			if(((PlanarSubdivision)this.PlanarSubdivision.get(i)).getId().equals(idPS)){
				this.PlanarSubdivision.set(i,plnSub);
			}
		}
	}
	
	/** Retorna a face com o determinado id, da subdivis�o planar passada como parametro
	 * @param plnSub
	 * @param id
	 * @return
	 */
	public Object getPlanSubFace(String idFace,PlanarSubdivision plnSub){
	//Face f = new Face();
		for(int i=0;i<plnSub.getFaceList().size();i++){
			if(((Face)plnSub.getFaceList().get(i)).getId().equals(idFace)){
				return (Face)plnSub.getFaceList().get(i);
			}
		}
		
		String m = "The model don't contains this Face";
		
		return m;
	}
	
	/** troca a face da lista com o determinado id, pela face passada como parmetro
	 * ,da determinada subdivis�o planar tamb�m passada como parametro
	 * @param plnSub
	 * @param id
	 * @return
	 */
	public void setPlanSubFace(String idFace,PlanarSubdivision plnSub, Face face){
		for(int i=0;i<plnSub.getFaceList().size();i++){
			if(((Face)plnSub.getFaceList().get(i)).getId().equals(idFace)){
				plnSub.getFaceList().set(i,face);
			}
		}
	}
//	*********************************************************************************************		
//	Metodos para as Faces
	
	
	/** Retorna a lista de HalfEdges de uma determinada face
	 * @param f
	 * @return
	 */
	public LinkedList<HalfEdge> getHalfEdgesFace(Face f){
		Loop loop = new Loop();
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext()){
			loop = it1.next();
			Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator(); 
			while(it2.hasNext()){
				heList.add(it2.next());
			}
		}
		return	heList;
	}
	
	/** Retorna a lista de edges de uma determinada face
	 * @param f
	 * @return
	 */
	public LinkedList<Edge> getEdgesFace(Face f){
		LinkedList<Edge> edgesFace = new LinkedList<Edge>();
		Loop loop = new Loop();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext()){
			loop = it1.next();
			Iterator<HalfEdge> it2 = loop.getHalfEdgeList().iterator(); 
			while(it2.hasNext()){
				edgesFace.add(it2.next().getEdge());
			}
		}
		return	edgesFace;
	}
	
	/** Retorna a lista de vertices de uma determinada face
	 * @param f
	 * @return
	 */
	public LinkedList<Vertex> getVerticesFace(Face f){
		LinkedList<Vertex> verticesFace = new LinkedList<Vertex>();
		Loop loop = new Loop();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext()){
			loop = it1.next();
			Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext()){
				verticesFace.add(it2.next().getVertex());
			}
		}
		return	verticesFace;
	}
//	*********************************************************************************************		
// metodos de pesquisa na estrutura de dados
	
	
	/** retorna uma lista de faces que cont�m um determinado vertex
	 * @param edge
	 * @return
	 */
	public LinkedList<Face> getFaces(Vertex vertex, PlanarSubdivision ps){
		LinkedList<Face> faces = new LinkedList<Face>();
		LinkedList<Vertex> aux = new LinkedList<Vertex>();
		for(int i=0;i<ps.getFaceList().size();i++){
			aux = this.getVerticesFace((Face)this.facesList.get(i));
			for(int j=0;j<aux.size();j++){
				if(aux.get(j).getId().equals(vertex.getId())){
					faces.add(ps.getFaceList().get(i));
				}
			}
		}
		return faces;
	}
	
//	*********************************************************************************************		
//	Metodos get() e set() para as LinkedList desta classe
	
	/**
	 * @return Returns the edgesList.
	 */
	public LinkedList<Edge> getEdgesList() {
		return edgesList;
	}

	/**
	 * @param edgesList The edgesList to set.
	 */
	public void setEdgesList(LinkedList<Edge> edgesList) {
		this.edgesList = edgesList;
	}

	/**
	 * @return Returns the face.
	 */
	public Face getFace(String id) {
		Face f = new Face();
		for(int i =0;i<this.facesList.size();i++){
			if(id.equals(((Face)this.facesList.get(i)).getId())){
				f = ((Face)this.facesList.get(i));
			}
		}
		return f;
	}
	
	public void setFace(String id, Face face) {
		for(int i =0;i<this.facesList.size();i++){
			if(id.equals(((Face)this.facesList.get(i)).getId())){
				int cont =  facesList.indexOf((Face)this.facesList.get(i));
				facesList.remove((Face)this.facesList.get(i));
				facesList.set(cont,face);
			}
		}
	}
	
	/**
	 * @return Returns the facesList.
	 */
	public LinkedList<Face> getFacesList() {
		return facesList;
	}

	/**
	 * @param facesList The facesList to set.
	 */
	public void setFacesList(LinkedList<Face> facesList) {
		this.facesList = facesList;
	}

	/**
	 * @return Returns the vertex.
	 */
	public Vertex getVertex(String id) {
		Vertex v = new Vertex();
		for(int i =0;i<this.verticesList.size();i++){
			if(id.equals(((Vertex)this.verticesList.get(i)).getId())){
				v = ((Vertex)this.verticesList.get(i));
			}
		}
		return v;
	}
	
	/**
	 * sets vertex
	 */
	public void setVertex(String id, Vertex vertex) {
		for(int i =0;i<this.verticesList.size();i++){
			if(id.equals(((Vertex)this.verticesList.get(i)).getId())){
				int cont =  verticesList.indexOf((Vertex)this.verticesList.get(i));
				verticesList.remove((Vertex)this.verticesList.get(i));
				verticesList.set(cont,vertex);
			}
		}
	}
	
	
	/**
	 * @return Returns the verticesList.
	 */
	public LinkedList<Vertex> getVerticesList() {
		return verticesList;
	}

	/**
	 * @param verticesList The verticesList to set.
	 */
	public void setVerticesList(LinkedList<Vertex> verticesList) {
		this.verticesList = verticesList;
	}
	/**
	 * @return Returns the planarSubdivision.
	 */
	public LinkedList<PlanarSubdivision> getPlanarSubdivision() {
		return PlanarSubdivision;
	}

	/**
	 * @param planarSubdivision The planarSubdivision to set.
	 */
	public void setPlanarSubdivision(LinkedList<PlanarSubdivision> planarSubdivision) {
		PlanarSubdivision = planarSubdivision;
	}

	/**
	 * @return Returns the additionalVerticesList.
	 */
	public LinkedList<Vertex> getAdditionalVerticesList() {
		return additionalVerticesList;
	}

	/**
	 * @param additionalVerticesList The additionalVerticesList to set.
	 */
	public void setAdditionalVerticesList(LinkedList<Vertex> additionalVerticesList) {
		this.additionalVerticesList = additionalVerticesList;
	}

	
	/**
	 * @return
	 */
	public String getId() {
		return id;
	}

	/**
	 * @param id
	 */
	public void setId(String id) {
		this.id = id;
	}
	
//	*********************************************************************************************	
}
