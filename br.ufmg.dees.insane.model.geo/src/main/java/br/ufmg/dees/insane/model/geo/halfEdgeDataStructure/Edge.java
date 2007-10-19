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

import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * This class represents an edge of a half-edge data structure.
 * 
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class Edge implements Serializable, Cloneable{

    private static final long serialVersionUID = 1L;

    private String id;
    private HalfEdge rightHalfEdge;
    private HalfEdge leftHalfEdge;
    private Vertex vStart;
    private Vertex vEnd;
    private Curve shapeCurve = null;

    /**
     * The constructor
     * 
     */
    public Edge(){
    }

    /**
     * The constructor
     * 
     * @param heR
     * @param heL
     */
    public Edge(HalfEdge heR, HalfEdge heL){
        this.rightHalfEdge = heR;
        this.leftHalfEdge = heL;
        this.vStart = rightHalfEdge.getVertex();
        this.vEnd = leftHalfEdge.getVertex();
    }

    /**
     * The constructor
     * 
     * @param v1
     * @param v2
     */
    public Edge(Vertex v1, Vertex v2){
        this.vStart = v1;
        this.vEnd = v2;
        this.rightHalfEdge = new HalfEdge(v1, this);
        this.leftHalfEdge = new HalfEdge(v2, this);
    }

    public boolean containsLoop(Object loop){
        if(rightHalfEdge.getLoop() == loop)
            return true;
        if(leftHalfEdge.getLoop() == loop)
            return true;
        return false;
    }

    public HalfEdge getLoopHalfEdge(Object loop){
        if(rightHalfEdge != null && rightHalfEdge.getLoop() == loop)
            return rightHalfEdge;
        else if(leftHalfEdge != null && leftHalfEdge.getLoop() == loop)
            return leftHalfEdge;
        else
            throw new IllegalArgumentException("Requested half-edge for loop not known by this edge");
    }

    public void removeHalfEdge(HalfEdge old){
        if(rightHalfEdge == old)
            rightHalfEdge = null;
        else if(leftHalfEdge == old)
            leftHalfEdge = null;
        else
            throw new IllegalArgumentException("Attempting to remove a half-edge not associated with this edge");
    }

    /**
     * @return Returns the leftHalfEdge.
     */
    public HalfEdge getLeftHalfEdge(){
        return leftHalfEdge;
    }

    /**
     * @param leftHalfEdge The leftHalfEdge to set.
     */
    public void setLeftHalfEdge(HalfEdge leftHalfEdge){
        this.leftHalfEdge = leftHalfEdge;
    }

    /**
     * @return Returns the rightHalfEdge.
     */
    public HalfEdge getRightHalfEdge(){
        return rightHalfEdge;
    }

    /**
     * @param rightHalfEdge The rightHalfEdge to set.
     */
    public void setRightHalfEdge(HalfEdge rightHalfEdge){
        this.rightHalfEdge = rightHalfEdge;
    }

    /**
     * @return Returns the vEnd.
     */
    public Vertex getVEnd(){
        return vEnd;
    }

    /**
     * @param end The vEnd to set.
     */
    public void setVEnd(Vertex end){
        vEnd = end;
    }

    /**
     * @return Returns the vStart.
     */
    public Vertex getVStart(){
        return vStart;
    }

    /**
     * @param start The vStart to set.
     */
    public void setVStart(Vertex start){
        vStart = start;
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
     * @return the shapeCurve
     */
    public Curve getShapeCurve(){
        return shapeCurve;
    }

    /**
     * @param shapeCurve the shapeCurve to set
     */
    public void setShapeCurve(Curve shapeCurve){
        this.shapeCurve = shapeCurve;
    }

    /** Clone method. */
    @Override
    public Object clone(){
        try{
            Edge newEdge = (Edge)super.clone();
            newEdge.setId(this.getId());
            newEdge.setVStart((Vertex)this.getVStart().clone());
            newEdge.setVEnd((Vertex)this.getVEnd().clone());
            newEdge.setShapeCurve(this.getShapeCurve());

            HalfEdge heL = new HalfEdge();
            heL.setId("he" + newEdge.getId() + "L");
            heL.setEdge(newEdge);
            heL.setVertex(newEdge.getVStart());

            HalfEdge heR = new HalfEdge();
            heR.setId("he" + newEdge.getId() + "R");
            heR.setEdge(newEdge);
            heR.setVertex(newEdge.getVEnd());

            newEdge.setLeftHalfEdge(heL);
            newEdge.setRightHalfEdge(heR);

            return newEdge;
        }catch(CloneNotSupportedException e){
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }

//  ****************************************************************************
}
