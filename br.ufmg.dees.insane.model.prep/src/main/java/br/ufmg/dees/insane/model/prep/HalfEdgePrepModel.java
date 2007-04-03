package br.ufmg.dees.insane.model.prep;

import java.io.Serializable;
import java.util.Iterator;
import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;

/**
 * This class represents the HalfEdge data structure for the PrepModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @param id: the identifier of the data structure
 * @param facesList: the list of faces
 * @param edgesList: the list of edges
 * @param verticesList: the list of vertices
 * @param planarSub: the PlanarSubdivision of the model
 */
public class HalfEdgePrepModel implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
    private PlanarSubdivision planarSub = new PlanarSubdivision();
    private String id = new String();

//  ****************************************************************************
//  Construtor(s)    
//  ****************************************************************************    
    
    /** The default constructor */
    public HalfEdgePrepModel() {}
    
//	****************************************************************************		
//  Metodos para manipular a Subdivisão Planar
//	****************************************************************************	

	/** Return the planarSubdivision of the model.*/
	public PlanarSubdivision getPlanarSubdivision()
	{
		return this.planarSub;
	}

//  ****************************************************************************	
	
	/** Retorna uma face da subdivisão planar através do id. */
	public Object getFacePlanSub(String idF)
	{
		for(int i=0;i<this.planarSub.getFaceList().size();i++)
		{
			if(((Face)this.planarSub.getFaceList().get(i)).getId().equals(idF))
			{
				return (Face)this.planarSub.getFaceList().get(i);
			}
		}
		String m = "The model don't contains this Face";
		return m;
	}	
	
//	****************************************************************************		
//  Metodos para as Faces
//	****************************************************************************

	/** This method adds one face to the face's list*/
	public void addFaceInPSList(Face f)
	{
		this.planarSub.getFaceList().add(f);
	}	
	
//	****************************************************************************

	/** This method removes one face from the face's list*/
	public void removeFaceList(Face f)
	{
		this.planarSub.getFaceList().remove(f);
	}		
	
//	****************************************************************************	

	/** Returns one face by an ID. */
	public Face getFace(String idf) {
		Face f = new Face();
		for(int i =0;i<this.getNumberOfFaces();i++){
			if(idf.equals(((Face)this.planarSub.getFaceList().get(i)).getId()))
			{
				f = ((Face)this.planarSub.getFaceList().get(i));
			}
		}
		return f;
	}
	
//  ****************************************************************************
	
	/** Retorna a lista de HalfEdges de uma determinada face. */
	public LinkedList<HalfEdge> getFaceHalfEdges(Face f)
	{
		Loop loop = new Loop();
		LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>();
		Iterator it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop =(Loop)it1.next();
			Iterator it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				halfEdgesFace.add((HalfEdge)it2.next());
			}
		}
		return	halfEdgesFace;
	}

//****************************************************************************

	/** Retorna a lista de edges de uma determinada face. */
	public LinkedList getFaceEdges(Face f)
	{
		Loop loop = new Loop();
		LinkedList<Edge> edgesFace = new LinkedList<Edge>();
		Iterator it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop =(Loop)it1.next();
			Iterator it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				edgesFace.add(((HalfEdge)it2.next()).getEdge());
			}
		}
		return	edgesFace;
	}

//	****************************************************************************

	/** Retorna a lista de vertices de uma determinada face. */
	public LinkedList<Vertex> getFaceVertices(Face f)
	{
		Loop loop = new Loop();
		LinkedList<Vertex> verticesFace = new LinkedList<Vertex>();
		Iterator it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop =(Loop)it1.next();
			Iterator it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				verticesFace.add(((HalfEdge)it2.next()).getVertex());
			}
		}
		return	verticesFace;
	}	
	
//	****************************************************************************

	/** Returns the size the face's list*/
	public int getNumberOfFaces()
	{
		return this.planarSub.getFaceList().size();
	}	

//	****************************************************************************		
//  Metodos para as Arestas
//	****************************************************************************

	/** This method adds one edge to the edge's list*/
	public void addEdgeInPSList(Edge e)
	{
		this.planarSub.getEdgeList().add(e);
	}
	
//	****************************************************************************

	/** This method removes one edge from the edge's list*/
	public void removeEdgeList(Edge e)
	{
		this.planarSub.getEdgeList().remove(e);
	}	
	
//  ****************************************************************************
	
	/** Returns one edge by an ID. */
	public Edge getEdge(String ide) {
		Edge e = new Edge();
		for(int i =0;i<this.getNumberOfEdge();i++){
			if(ide.equals(((Edge)this.planarSub.getEdgeList().get(i)).getId()))
			{
				e = ((Edge)this.planarSub.getEdgeList().get(i));
			}
		}
		return e;
	}
	

//  ****************************************************************************
	
	/** Returns the size the edge's list*/
	public int getNumberOfEdge()
	{
		return this.planarSub.getEdgeList().size();
	}	
	
//	****************************************************************************		
//  Metodos para os Vértices
//	****************************************************************************

	/** This method adds one vertex to the vertex's list. */
	public void addVertexInPSList(Vertex v)
	{
		this.planarSub.getVertexList().add(v);
	}
	
//	****************************************************************************

	/** This method removes one edge from the edge's list*/
	public void removeVertexList(Vertex v)
	{
		this.planarSub.getVertexList().remove(v);
	}	
	
//  ****************************************************************************
	
	/** Returns one vertice by an ID. */
	public Vertex getVertex(String idv) 
	{
		Vertex v = new Vertex();
		for(int i =0;i<this.getNumberOfVertex();i++){
			if(idv.equals(((Vertex)this.planarSub.getVertexList().get(i)).getId()))
			{
				v = ((Vertex)this.planarSub.getVertexList().get(i));
			}
		}
		return v;
	}
	
//  ****************************************************************************
	
	/** Returns one vertice by an ID. */
	public String getResume() 
	{
		String resume = "\n Planar Subdivision:";
		
		resume += "\n Vertex: " + this.planarSub.getVertexList().size();
		resume += "\n Edges:  "  + this.planarSub.getEdgeList().size();
		resume += "\n Faces:  "  + this.planarSub.getFaceList().size();
		
		resume += "\n";
		resume += "\n The Vertex: ";
		
		Vertex v;
		for(int i=0; i<this.getNumberOfVertex(); i++)
		{
			v = ((Vertex)this.planarSub.getVertexList().get(i));
			resume += "\n Vertex " + v.getId() + " ( " + v.getCoords().x + " , "
     		                 + v.getCoords().y + " , " + v.getCoords().z + " )";
		}
		
		resume += "\n";
		resume += "\n The Edges: ";
		
		Edge ed;
		for(int j =0; j<this.getNumberOfEdge(); j++)
		{
			ed = ((Edge)this.planarSub.getEdgeList().get(j));
			resume += "\n Edge " + ed.getId() + 
	                  "  [ v" + ed.getVStart().getId() + 
	                  "  v" + ed.getVEnd().getId() + " ] ";
		}
		
		resume += "\n";
		resume += "\n The Faces: ";
		return resume;
	}	

//  ****************************************************************************
	
	/** Returns the size the vertex's list*/
	public int getNumberOfVertex()
	{
		return this.planarSub.getVertexList().size();
	}
	
//	****************************************************************************		
//                          Outros Metodos		
//  ****************************************************************************

	/** Return the Id of the HalfEdge data structure.*/
	public String getId() {
		return id;
	}

//  ****************************************************************************
	
	/** @param id */
	public void setId(String id) {
		this.id = id;
	}	
	
//  ****************************************************************************	
	
	/** Prints the number of elementos in the half-edge data structure. */
	public String toString()
	{
		int F = this.getNumberOfFaces();
		int E = this.getNumberOfEdge();
		int V = this.getNumberOfVertex();
		
		String msg = "";
		msg += "Current Half-Edge data structure: ";
		msg += "Faces <" + F + "> | Edges <" + E + "> | Vertices <" + V + ">";

		return msg;
	}	

//	****************************************************************************	
}// end of the class
