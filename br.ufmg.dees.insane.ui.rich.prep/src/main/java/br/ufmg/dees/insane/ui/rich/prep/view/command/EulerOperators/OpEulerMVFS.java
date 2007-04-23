package br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators;

import java.awt.geom.Point2D;
import java.util.LinkedList;

import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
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
		// verifica se o parâmetro pt é do tipo IPoint3d ou Point2D.
		if (pt instanceof IPoint3d)
			this.p3d = (IPoint3d)pt;
		else
			this.p3d = new IPoint3d((Point2D)pt);
		
		
        // cria um vértice, um loop vazio e uma face
		int numV = modelHE.getNumberOfVertex();
        vert = new Vertex( ((numV + 1) + ""),p3d);
		
        Loop loop = new Loop();
        face = new Face();

        // coloca o loop em uma lista
        LinkedList<Loop> loList = new LinkedList<Loop>();
		loList.add(loop);
		
		// informa ao loop a que face ele pertence
		loop.setFace(face);
		
		// adiciona informações à face
		face.setLoopList(loList);

		
		return vert;
	}
	
//  ****************************************************************************
} // end of the class
