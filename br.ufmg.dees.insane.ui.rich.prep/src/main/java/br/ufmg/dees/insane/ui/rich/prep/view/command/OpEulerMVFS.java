package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.geom.Point2D;
import java.util.LinkedList;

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
	public OpEulerMVFS(HalfEdgePrepModel mdlHE, Object pt)
	{
		if (pt instanceof IPoint3d)
			this.p3d = (IPoint3d)pt;
		else
			this.p3d = new IPoint3d((Point2D)pt);
		
		this.modelHE = mdlHE;
	}

//  ****************************************************************************
	
	public void execute()
	{
        // cria um vértice, um loop vazio e uma face
        vert = new Vertex("",p3d);
		
        Loop loop = new Loop();
        face = new Face();

        // coloca o loop em uma lista
        LinkedList<Loop> loList = new LinkedList<Loop>();
		loList.add(loop);
		
		// informa ao loop a que face ele pertence
		loop.setFace(face);
		
		// adiciona informações à face
		face.setLoopList(loList);
		// face.setPlanarSubdivision(modelHE.getPlanarSubdivision());
	}
	
//  ****************************************************************************
	
	public Vertex getNewVertex()
	{
		return this.vert;
	}
	
//  ****************************************************************************
	
	public Face getNewFace()
	{
		return this.face;
	}
	
//  ****************************************************************************
	
	/** Add the vertex in the Planar Subdivision. */
	public void addVertex(Vertex v)
	{
		PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
		plnSub.getVertexList().add(v);
	}	

//  ****************************************************************************
} // end of the class
