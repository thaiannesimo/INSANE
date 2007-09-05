package br.ufmg.dees.insane.model.geo.eulerOperators;

import java.awt.geom.Point2D;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgePrepModel;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents the Euler operator MVFS (Make Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 07/02/2007
 * @version 04/09/2007
 */
public class OpEulerMVFS {
	
	@SuppressWarnings("unused")
	private HalfEdgePrepModel modelHE;
	private IPoint3d p3d;
	private Vertex vertexToReturn;
	private Boolean isNewVertex;

//  ****************************************************************************
//  Constructor(s)
//  ****************************************************************************

	/** This operator creates one vertex and add it in the model.
	 * @param mdlHE: the half-edge data structure of the model.
	 * @param pt: the 3d point that will compose the vertex.
	 */
	public OpEulerMVFS(HalfEdgePrepModel mdlHE)
	{
		this.modelHE = mdlHE;
	}

//  ****************************************************************************
	
	/** Makes a new vertex from the coords of a point. */
	public Vertex makeVertex(Object pt)
	{
		if (pt instanceof IPoint3d) 
			{this.p3d = (IPoint3d)pt; }	
		else 
			{ this.p3d = new IPoint3d((Point2D)pt); }
			
		int numV = modelHE.getNumberOfVertex();
		Vertex newVertex = new Vertex( ((numV + 1) + ""),p3d);	
		
    	if (this.contains(newVertex))
		{
    		isNewVertex = false;
		}
    	else
    	{
            isNewVertex = true;
        	vertexToReturn = newVertex;
			modelHE.addVertexInPSList(newVertex);
    	}
    	
		return this.vertexToReturn;
	}
	
//  ****************************************************************************
	
	/** Adds a vertex to the Planar Subdivision. */
	public void addVertex(Vertex v)
	{
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		if (!plnSub.getVertexList().contains(v)) { modelHE.addVertexInPSList(v); }
	}
	
//  ****************************************************************************
    
    /** Verify if the model already contains the vertex. */
    private boolean contains(Vertex newVertex)
    { 		
    	Vertex vertexMdl;
    	IPoint3d p3de;
    	IPoint3d p3dn = newVertex.getCoords();
    	
        PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
        ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
        	vertexMdl = itr.next();
            p3de = vertexMdl.getCoords();
            if ((p3de.x == p3dn.x) && (p3de.y == p3dn.y) && (p3de.z == p3dn.z))
            {
            	vertexToReturn = vertexMdl;
            	return true;
            }
        }
        return false;
    }

//  ****************************************************************************    
	
    /** Returns the isNewVertex variable. */
	public Boolean isNewVertex() 
	{
		return isNewVertex;
	}
    
//  ****************************************************************************
} // end of the class



//Loop loop = new Loop();
//face = new Face();
//
//// coloca o loop em uma lista
//LinkedList<Loop> loList = new LinkedList<Loop>();
//loList.add(loop);
//
//// informa ao loop a que face ele pertence
//loop.setFace(face);
//
//// adiciona informa��es � face
//face.setLoopList(loList);