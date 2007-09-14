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

package br.ufmg.dees.insane.ui.rich.mesh.view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * This class defines the ViewState.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 16/08/2007
 */
public class MeshViewState extends ViewState implements Serializable {
    
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

    private VertexViewState vertexViewState = new VertexViewState(); 
    private EdgeViewState edgeViewState = new EdgeViewState();
    private FaceViewState faceViewState = new FaceViewState();
    private NodeViewState nodeViewState = new NodeViewState();
    private ElementViewState elemViewState = new ElementViewState();
    private String lastTransform = "";
    private double axisMarkSize;
    private Boolean axisVisible;
    private Boolean axisAtBaricenter;
    private double axisXPosition;
    private double axisYPosition;
    private double axisZPosition;
    private Rectangle2D.Double limitsIni = new Rectangle2D.Double();

//  ****************************************************************************	
    /**
     * The class constructor 
     */
    public MeshViewState()
    {   
        super.bgcolor = Color.BLACK;
        super.gridColor = Color.WHITE;
        super.setGridIncrements(1.0,1.0);
        super.setSnap(false);
        super.setGrid(false);
        super.setDistort(false);
        limitsIni.x = 0.0;
        limitsIni.y = 0.0;
        limitsIni.width = 15.0;
        limitsIni.height = 15.0;
        super.setLimits(limitsIni);
        super.setLimitsInitial(limitsIni);
        axisMarkSize = 0.5;
        axisVisible = false;
        axisAtBaricenter = true;
        axisXPosition = 0.0;
        axisYPosition = 0.0;
        axisZPosition = 0.0;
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
    
    /** Sets the Node View State. */
    public void setNodeViewState(NodeViewState nodeViewState)
    {
        this.nodeViewState = nodeViewState;
    }
    
//  ****************************************************************************
	
    /** Return the Node View State.  */
    public NodeViewState getNodeViewState()
    {
        return this.nodeViewState;
    } 
    
//  ****************************************************************************   
    
    /** Sets the Element View State. */
    public void setElementViewState(ElementViewState elemViewState)
    {
        this.elemViewState = elemViewState;
    }
    
//  ****************************************************************************
	
    /** Return the Element View State.  */
    public ElementViewState getElementViewState()
    {
        return this.elemViewState;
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
	/** Return the axisMarkSize. */
	public double getAxisMarkSize() {
		return axisMarkSize;
	}

//  ****************************************************************************	
	
	/** Sets the axisMarkSize. */
	public void setAxisMarkSize(double axisMarkSize) {
		this.axisMarkSize = axisMarkSize;
	}

//  ****************************************************************************	
	/** Returns the axisVisible. */
	public Boolean getAxisVisible() {
		return axisVisible;
	}

//  ****************************************************************************	
	
	/** Sets theaxisVisible. */
	public void setAxisVisible(Boolean axisVisible) {
		this.axisVisible = axisVisible;
	}
	
//  ****************************************************************************

	/**
	 * @return the axisXPosition
	 */
	public double getAxisXPosition() {
		return axisXPosition;
	}

	/**
	 * @param axisXPosition the axisXPosition to set
	 */
	public void setAxisXPosition(double axisXPosition) {
		this.axisXPosition = axisXPosition;
	}

	/**
	 * @return the axisYPosition
	 */
	public double getAxisYPosition() {
		return axisYPosition;
	}

	/**
	 * @param axisYPosition the axisYPosition to set
	 */
	public void setAxisYPosition(double axisYPosition) {
		this.axisYPosition = axisYPosition;
	}

	/**
	 * @return the axisZPosition
	 */
	public double getAxisZPosition() {
		return axisZPosition;
	}

	/**
	 * @param axisZPosition the axisZPosition to set
	 */
	public void setAxisZPosition(double axisZPosition) {
		this.axisZPosition = axisZPosition;
	}

	/**
	 * @return the axisAtBaricenter
	 */
	public Boolean getAxisAtBaricenter() {
		return axisAtBaricenter;
	}

	/**
	 * @param axisAtBaricenter the axisAtBaricenter to set
	 */
	public void setAxisAtBaricenter(Boolean axisAtBaricenter) {
		this.axisAtBaricenter = axisAtBaricenter;
	}
	
	/** Sets the variable isSelectable to Vertex, Edges and Faces. */
	public void setElementsSelectable(boolean value)
	{
		this.getVertexViewState().setSelectable(value);
		this.getEdgeViewState().setSelectable(value);
		this.getFaceViewState().setSelectable(value);
	}

//  ****************************************************************************    
}   // end of this class
