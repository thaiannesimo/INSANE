package br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators;

import java.awt.geom.Point2D;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents the Euler operator MVFS (Make Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 07/02/2007
 */
public class OpEulerMVFS {
	
	@SuppressWarnings("unused")
	private HalfEdgePrepModel modelHE;
	private IPoint3d p3d;
	private Vertex vert;
	private Face face;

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
		// verifica se o par�metro pt � do tipo IPoint3d ou Point2D.
		if (pt instanceof IPoint3d)
			this.p3d = (IPoint3d)pt;
		else
			this.p3d = new IPoint3d((Point2D)pt);
		
		
        // cria um v�rtice, um loop vazio e uma face
		int numV = modelHE.getNumberOfVertex();
        vert = new Vertex( ((numV + 1) + ""),p3d);
		
        Loop loop = new Loop();
        face = new Face();

        // coloca o loop em uma lista
        LinkedList<Loop> loList = new LinkedList<Loop>();
		loList.add(loop);
		
		// informa ao loop a que face ele pertence
		loop.setFace(face);
		
		// adiciona informa��es � face
		face.setLoopList(loList);
		
		if (!this.contains(vert))
		{
			modelHE.addVertexInPSList(vert);
			return this.vert;
		}
		else
		{
			return null;
		}
	}
	
//  ****************************************************************************
    
    /** Verify if the model already contains a vertex. */
    private boolean contains(Vertex v)
    { 	
    	Vertex vert;
        PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
        ListIterator itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
            vert = (Vertex)itr.next();
            if (v.equals(vert))
            {
            	return true;
            }
        }
        return false;
    }	
	
//  ****************************************************************************
} // end of the class
