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
import java.util.List;

/**
 * This class represents a loop of a half-edge data structure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class Loop implements Serializable, Cloneable{

    /**   */
    private static final long serialVersionUID = 1L;

    private LinkedList<HalfEdge> halfEdgeList = new LinkedList<HalfEdge>();
    private Face face;
    private String id;

    /**
     * 
     */
    public Loop(){

    }

    /**
     * 
     */
    public Loop(String indexLoop){
        this.id = indexLoop;
    }

    /**
     * @return Returns the halfEdgeList.
     */
    public List<HalfEdge> getHalfEdgeList(){
        return halfEdgeList;
    }

    /**
     * @param halfEdgeList The halfEdgeList to set.
     */
    public void setHalfEdgeList(LinkedList<HalfEdge> halfEdgeList){
        this.halfEdgeList = halfEdgeList;
    }

    /**
     * @return Returns the face.
     */
    public Face getFace(){
        return face;
    }

    /**
     * @param face The face to set.
     */
    public void setFace(Face face){
        this.face = face;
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

    // ****************************************************************************

    /** Clone method. */
    @Override
    public Object clone(){
        try{
            Loop newLoop = (Loop)super.clone();
            return newLoop;
        }catch(CloneNotSupportedException e){
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }

    // ****************************************************************************
}
