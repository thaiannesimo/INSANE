package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;

/**
 * This class represents the HalfEdge data structure for the PrepModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 18/08/2007
 */
public class HalfEdgePrepModel implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
    private PlanarSubdivision planarSub;
    private String id;

//  ****************************************************************************
//  Construtor(s)    
//  ****************************************************************************    
    
    /** The default constructor */
    public HalfEdgePrepModel()
    {
        this.planarSub = new PlanarSubdivision();
        this.id = new String();
    }
    
//	****************************************************************************		
//  Metodos para manipular a Subdivis�o Planar
//	****************************************************************************	

	/** Returns the planarSubdivision of the model.*/
	public PlanarSubdivision getPlanarSubdivision()
	{
		return this.planarSub;
	}
	
	/** Sets the planarSubdivision to the model.*/
	public void setPlanarSubdivision(PlanarSubdivision plnSub)
	{
		this.planarSub = plnSub;
	}	

//  ****************************************************************************	
	

	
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

	/** Returns a face from a planar subdivision through a id.*/
	public Face getFace(String idf) 
	{
		Face f = new Face();
		
		for(int i =0;i<this.getNumberOfFaces();i++)
		{
			if(idf.equals(((Face)this.planarSub.getFaceList().get(i)).getId()))
			{
				f = ((Face)this.planarSub.getFaceList().get(i));
			}
		}
		return f;
	}
	
//	****************************************************************************
	
	/** Returns a list of faces that have the same edge. */
	public ArrayList<Face> getFacesWithTheEdge(Edge edge)
	{
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		
		ArrayList<Face> faceList = new ArrayList<Face>();
		LinkedList<HalfEdge> halfEdgesFace;
		
		for (int i=0; i<planarSub.getFaceList().size(); i++)
		{
			Face face = planarSub.getFaceList().get(i);
			
			halfEdgesFace = new LinkedList<HalfEdge>();
			halfEdgesFace = this.getFaceHalfEdges(face);
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {  
	        	faceList.add(face);
	        }
		}
		
		return faceList;
	}
	
//  ****************************************************************************
	
	/** Returns the list of HalfEdges (all loops) of the specific face. */
	public LinkedList<HalfEdge> getFaceHalfEdges(Face f)
	{
		Loop loop = new Loop();
		LinkedList<HalfEdge> halfEdgesFace = new LinkedList<HalfEdge>();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop = it1.next();
			Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				halfEdgesFace.add(it2.next());
			}
		}
		return	halfEdgesFace;
	}	
	
//****************************************************************************

	/** Returns the list of edges (all loops) of the specific face. */
	public LinkedList<Edge> getFaceEdges(Face f)
	{
		Loop loop = new Loop();
		LinkedList<Edge> edgesFace = new LinkedList<Edge>();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop = it1.next();
			Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				edgesFace.add(it2.next().getEdge());
			}
		}
		return	edgesFace;
	}

//	****************************************************************************

	/** Returns the list of vertex (all loops) of the specific face. */
	public LinkedList<Vertex> getFaceVertices(Face f)
	{
		Loop loop = new Loop();
		LinkedList<Vertex> verticesFace = new LinkedList<Vertex>();
		Iterator<Loop> it1 = f.getLoopList().iterator();
		while(it1.hasNext())
		{
			loop = it1.next();
			Iterator<HalfEdge> it2 = (loop.getHalfEdgeList()).iterator(); 
			while(it2.hasNext())
			{
				verticesFace.add(it2.next().getVertex());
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
	
	/** Returns a list of curve edge that share the same vertex. */
	public ArrayList<Edge> getCurveListAtVertex(Vertex v)
	{
		ArrayList<Edge> curveList = new ArrayList<Edge>();
		ListIterator<Edge> itr = this.planarSub.getEdgeList().listIterator();
		while (itr.hasNext())
		{
			Edge edge = itr.next();
			if ((edge.getVStart().equals(v)) || (edge.getVEnd().equals(v)))
			{
				if ((edge.getShapeCurve() instanceof Arc) || 
					(edge.getShapeCurve() instanceof Circle))
				{
				    if (!curveList.contains(edge)) { curveList.add(edge); }
				}
			}
		}
		return curveList;
	}
	
//	****************************************************************************

	/** Return a list of edges from the specific loop. */
	public LinkedList<Edge> getEdgesFromLoop(Loop loop)
	{
		LinkedList<Edge> edgesLoop = new LinkedList<Edge>();
		
		Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator(); 
		while(itr.hasNext())
		{
			edgesLoop.add(itr.next().getEdge());
		}

		return	edgesLoop;
	}	
	
	
//	****************************************************************************		
//  Metodos para os V�rtices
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
	
//	  ****************************************************************************
	
	/** Return a list of vertex from the specific loop. */
	public LinkedList<Vertex> getVertexFromLoop(Loop loop)
	{
		LinkedList<Vertex> verticesLoop = new LinkedList<Vertex>();

		Iterator<HalfEdge> itr = loop.getHalfEdgeList().iterator(); 
		while(itr.hasNext())
		{
			verticesLoop.add(itr.next().getVertex());
		}
		return	verticesLoop;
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
		
		//----------------------------------------------------------------------
		// Resume Edges
		resume += "\n";
		resume += "\n The Edges: ";
		
		Edge ed;
		Vertex vI, vF;
		for(int j=0; j<this.getNumberOfEdge(); j++)
		{
			ed = ((Edge)this.planarSub.getEdgeList().get(j));
			vI = ed.getVStart();
			vF = ed.getVEnd();
			resume += "\n Edge " + ed.getId() + 
	                  "  [ v" + vI.getId() + " ( " + vI.getCoords().x + " , " + vI.getCoords().y + " , " + vI.getCoords().z + " )" +
	                    "  v" + vF.getId() + " ( " + vF.getCoords().x + " , " + vF.getCoords().y + " , " + vF.getCoords().z + " ) ] ";
		}
		
		//----------------------------------------------------------------------
		// Resume Faces
		resume += "\n";
		resume += "\n The Faces: ";

		Face fc;
		HalfEdge he;
		LinkedList<HalfEdge> heList;
		LinkedList<Loop> loopList;
		
		for(int k=0; k<this.getNumberOfFaces(); k++)
		{
			fc = ((Face)this.planarSub.getFaceList().get(k));
			resume += "\n Face " + fc.getId(); 

			loopList = fc.getLoopList();
			
	    	for (int i=0; i<loopList.size(); i++)
	    	{
	    		Loop loop = loopList.get(i);
	    		heList = (LinkedList<HalfEdge>)loop.getHalfEdgeList();
	    		resume += "\t" + loop.getId() + " [   ";
	        	for (int j=0; j<heList.size(); j++)
	        	{
	        		he = heList.get(j);
	        		resume += he.getId() + " (v" + he.getVertex().getId() + ")   ";
	        	}
	        	resume += "]\n";
	    	}
		}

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
	
//	****************************************************************************	
}// end of the class
