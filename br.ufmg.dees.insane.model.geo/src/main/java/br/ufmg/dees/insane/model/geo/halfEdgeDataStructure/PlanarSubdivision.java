/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;
import java.util.LinkedList;

/**
 * This class represents a planar subdivision of a half-edge data structure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class PlanarSubdivision implements Serializable, Cloneable{

    /**   */
    private static final long serialVersionUID = 1L;

    private LinkedList<Face> faceList = new LinkedList<Face>();
    private LinkedList<Edge> edgeList = new LinkedList<Edge>();
    private LinkedList<Vertex> vertexList = new LinkedList<Vertex>();
    private String id;

    public PlanarSubdivision(){

    }

    public PlanarSubdivision(String id){
        this.id = id;
    }

    /**
     * @return Returns the edgeList.
     */
    public LinkedList<Edge> getEdgeList(){
        return edgeList;
    }

    /**
     * @param edgeList The edgeList to set.
     */
    public void setEdgeList(LinkedList<Edge> edgeList){
        this.edgeList = edgeList;
    }

    /**
     * @return Returns the id.
     */
    public String getId(){
        return id;
    }

    /**
     * @param id The id to set.
     */
    public void setId(String id){
        this.id = id;
    }

    /**
     * @return Returns the vertexList.
     */
    public LinkedList<Vertex> getVertexList(){
        return vertexList;
    }

    /**
     * @param vertexList The vertexList to set.
     */
    public void setVertexList(LinkedList<Vertex> vertexList){
        this.vertexList = vertexList;
    }

    /**
     * @return Returns the faceList.
     */
    public LinkedList<Face> getFaceList(){
        return faceList;
    }

    /**
     * @param faceList The faceList to set.
     */
    public void setFaceList(LinkedList<Face> faceList){
        this.faceList = faceList;
    }

    /** Clone method. */
    @Override
    public Object clone(){
        try{
            PlanarSubdivision newPlnSub = (PlanarSubdivision)super.clone();
            // newPlnSub.setId(this.getId());
            // newPlnSub.setVertexList((LinkedList<Vertex>)this.getVertexList());
            // newPlnSub.setEdgeList((LinkedList<Edge>)this.getEdgeList());
            // newPlnSub.setFaceList((LinkedList<Face>)this.getFaceList());
            return newPlnSub;
        }catch(CloneNotSupportedException e){
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }

// ****************************************************************************
}
