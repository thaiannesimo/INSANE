/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.Color;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * This class defines the ViewState.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */
public class PrepViewState extends ViewState implements Serializable {
    
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	private GeoTransformViewState GeoTransformViewState = new GeoTransformViewState();
    private VertexViewState vertexViewState = new VertexViewState(); 
    private EdgeViewState edgeViewState = new EdgeViewState();
    private FaceViewState faceViewState = new FaceViewState();
    private String lastTransform = "";
    private Grid3d grid3d;

//  ****************************************************************************	
    /**
     * The class constructor 
     */
    public PrepViewState()
    {   
        super.bgcolor = Color.BLACK;
        super.gridColor = Color.WHITE;
        super.setGridIncrements(1.0,1.0);
        super.setSnap(true);
        super.setGrid(true);
        super.setDistort(false);
        super.setLimits(10.0,10.0);
        grid3d = new Grid3d();
    }
    
//  ****************************************************************************
    
    public Grid3d getGrid3d()
    {
    	return this.grid3d;
    }

//  ****************************************************************************
	
    /** Return the Geometric Tranform View State. */
	public GeoTransformViewState getGeoTransformViewState()
	{
		return GeoTransformViewState;
	}
//  ****************************************************************************
	
	/** RSets the Geometric Tranform View State. */
	public void setGeoTransformViewState(GeoTransformViewState geoTransformViewState)
	{
		GeoTransformViewState = geoTransformViewState;
	} 
	
//  ****************************************************************************
	
	public void setIdLastTransform(String msg)
	{
		this.lastTransform = msg;
	}
	
//  ****************************************************************************
	
	public String getIdLastTransform()
	{
		return this.lastTransform;
	}	
    
//  ****************************************************************************
	
	/** Return the Vertex View State.  */
    public VertexViewState getVertexViewState()
    {
        return vertexViewState;
    }
    
//  ****************************************************************************   
    
    /** Sets the Vertex View State. */
    public void setVertexViewState(VertexViewState vertexViewState)
    {
        this.vertexViewState = vertexViewState;
    }
    
//  ****************************************************************************
	
    /** Return the Edge View State.  */
    public EdgeViewState getEdgeViewState()
    {
        return this.edgeViewState;
    } 
    
//  ****************************************************************************   
    
    /** Sets the Edge View State. */
    public void setEdgeViewState(EdgeViewState edgeViewState)
    {
        this.edgeViewState = edgeViewState;
    } 
    
//  ****************************************************************************
	
    /** Return the Face View State.  */
    public FaceViewState getFaceViewState()
    {
        return this.faceViewState;
    } 
    
//  ****************************************************************************   
    
    /** Sets the Face View State. */
    public void setFaceViewState(FaceViewState faceViewState)
    {
        this.faceViewState = faceViewState;
    }     
    
//  ****************************************************************************
    
    /** Return the background color. */
    public Color getBackGroundColor()
    {
    	return this.bgcolor;
    }
    
//  ****************************************************************************
    
    /** Sets the background color. */
    public void setBackGroundColor(Color c)
    {
    	this.bgcolor = c;
    }
    
//  ****************************************************************************
    
    /** Return the grid's color. */
    public Color getGridColor()
    {
    	return this.gridColor;
    }    
    
//  ****************************************************************************
    
    /** Sets the grid's color. */
    public void setGridColor(Color c)
    {
    	this.gridColor = c;
    }    
    
//  ****************************************************************************    
}   // end of this class
