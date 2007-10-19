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

/**
 * This class represents an half-edge of a half-edge data structure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class HalfEdge implements Serializable, Cloneable{

    /**   */
    private static final long serialVersionUID = 1L;

    private String id;
    private Edge edge;
    private Vertex vertex;
    private Loop loop;

    /**
     * 
     */
    public HalfEdge(){
    }

    /**
     * 
     */
    public HalfEdge(Vertex aVertex, Loop aloop, Edge aEdge){
        this.vertex = aVertex;
        this.loop = aloop;
        this.edge = aEdge;
    }

    public HalfEdge(Vertex aVertex, Edge aEdge){
        this.vertex = aVertex;
        this.edge = aEdge;
    }

    /**
     * @return Returns the edge.
     */
    public Edge getEdge(){
        return edge;
    }

    /**
     * @param edge The edge to set.
     */
    public void setEdge(Edge edge){
        this.edge = edge;
    }

    /**
     * @return Returns the vertex.
     */
    public Vertex getVertex(){
        return vertex;
    }

    /**
     * @param vertex The vertex to set.
     */
    public void setVertex(Vertex vertex){
        this.vertex = vertex;
    }

    /**
     * @return Returns the loop.
     */
    public Loop getLoop(){
        return loop;
    }

    /**
     * @param loop The loop to set.
     */
    public void setLoop(Loop loop){
        this.loop = loop;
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

    /** Clone method. */
    @Override
    public Object clone(){
        try{
            HalfEdge newHe = (HalfEdge)super.clone();
            return newHe;
        }catch(CloneNotSupportedException e){
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }

    // ****************************************************************************
}
