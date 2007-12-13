/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.awt.geom.Point2D;
import java.util.ListIterator;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents the Euler operator MVFS (Make Vertex, Face, SubdivPlanar).
 * @author Ferreira, Reginaldo
 * @since 07/02/2007
 * @version 11/09/2007
 */
public class OpEulerMV {
	
	private final HalfEdgeDataStructure dataStructure;
	private IPoint3d p3d;
	private Vertex vertexToReturn;
	private Boolean isNewVertex;


	/** 
	 * This operator creates one vertex and add it in the model.
	 * @param mdlHE the half-edge data structure of the model.
	 */
	public OpEulerMV(HalfEdgeDataStructure mdlHE) {
		this.dataStructure = mdlHE;
	}

	/** 
	 * Makes a new vertex from the coords of a point. 
	 * @return vertexToReturn: the new vertex or one that already exist.
	 */
	public Vertex makeVertex(Object pt)	{
		if (pt instanceof IPoint3d) {
			this.p3d = (IPoint3d) pt;
		} else {
			this.p3d = new IPoint3d((Point2D) pt);
		}

		int numV = dataStructure.getNumberOfVertex();
		Vertex newVertex = new Vertex(((numV + 1) + ""), p3d);

		if (this.contains(newVertex)) {
			isNewVertex = false;
		} else {
			isNewVertex = true;
			vertexToReturn = newVertex;
			dataStructure.addVertexInPSList(newVertex);
		}
    	
		return this.vertexToReturn;
	}
	
// ****************************************************************************
	
	/** Adds a vertex to the Planar Subdivision. */
	public void addVertex(Vertex v) {
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		if (!plnSub.getVertexList().contains(v)) {
			dataStructure.addVertexInPSList(v);
		}
	}
	
//  ****************************************************************************
    
    /** 
     * Verifies if the model already contains a vertex.
     * @param newVertex The vertex to be searched.
     * @return The existent vertex or the new.
     */
    private boolean contains(Vertex newVertex) {
    	Vertex vertexMdl;
    	IPoint3d p3de;
    	IPoint3d p3dn = newVertex.getCoords();
    	
        PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
        ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
        while (itr.hasNext()) {
        	vertexMdl = itr.next();
            p3de = vertexMdl.getCoords();
            if ((p3de.getX() == p3dn.getX()) && (p3de.getY() == p3dn.getY()) && (p3de.getZ() == p3dn.getZ())) {
            	vertexToReturn = vertexMdl;
            	return true;
            }
            double tol = dataStructure.getTolerance();
            if (Math.abs(p3de.getX() - p3dn.getX()) <= tol
             && Math.abs(p3de.getY() - p3dn.getY()) <= tol 
             && Math.abs(p3de.getZ() - p3dn.getZ()) <= tol) {
            	vertexToReturn = vertexMdl;
            	return true;
            }  
        }
        return false;
    }

//  ****************************************************************************    
	
    /** 
     * Returns the isNewVertex variable. 
     */
	public Boolean isNewVertex() {
		return isNewVertex;
	}
    
//  ****************************************************************************
}
