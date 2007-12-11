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
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * This class defines the ViewState.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/10/2007
 * @version 08/10/2007
 */
public class PrepViewState extends ViewState implements Serializable {
    
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

    private String lastTransform = "";
    private double axisMarkSize;
    private Boolean axisVisible;
    private Boolean axisAtBaricenter;
    private double axisXPosition;
    private double axisYPosition;
    private double axisZPosition;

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
        Rectangle2D.Double limitsIni = new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0);
        super.setLimits(limitsIni);
        super.setLimitsInitial(limitsIni);
        axisMarkSize = 0.5;
        axisVisible = true;
        axisAtBaricenter = true;
        axisXPosition = 0.0;
        axisYPosition = 0.0;
        axisZPosition = 0.0;
    }
    
//  ****************************************************************************
    
    /** Initializes the state of the MeshPrepModel elements. */
    public void initMeshVisualizables() {
    	this.getVertexVisualizable().setColor(Color.YELLOW);
    	this.getVertexVisualizable().setLabelColor(Color.YELLOW);
    	this.getVertexVisualizable().setCtrlPtsColor(Color.MAGENTA);
    	this.getVertexVisualizable().setCtrlPtsOn(false);
    	this.getVertexVisualizable().setLabelOn(true);
    	this.getVertexVisualizable().setMarkSize(6);
    	this.getVertexVisualizable().setMarkType((byte) 9);
    	
    	this.getEdgeVisualizable().setColor(Color.WHITE);
    	this.getEdgeVisualizable().setLabelColor(Color.WHITE);
    	this.getEdgeVisualizable().setLabelOn(false);
    	this.getEdgeVisualizable().setWidth(1.0f);
    	
    	this.getFaceVisualizable().setColor(new Color(0, 204, 204));
    	this.getFaceVisualizable().setLabelColor(Color.WHITE);
    	this.getFaceVisualizable().setLabelOn(false);
    	this.getFaceVisualizable().setFillType("TRANSPARENT");
    	
    	this.getBoundaryVisualizable().setColor(Color.BLUE);
    	this.getBoundaryVisualizable().setWidth(8.0f);
    	this.getBoundaryVisualizable().setLabelColor(Color.BLUE);
    	this.getBoundaryVisualizable().setLabelOn(true);
    	this.getBoundaryVisualizable().setLabelSize(12);
    }
    
//  ****************************************************************************
    
    /** Initializes the state of the GeoPrepModel elements. */
    public void initGeoVisualizables() {
    	this.getVertexVisualizable().setColor(Color.YELLOW);
    	this.getVertexVisualizable().setLabelColor(Color.YELLOW);
    	this.getVertexVisualizable().setCtrlPtsColor(Color.MAGENTA);
    	this.getVertexVisualizable().setCtrlPtsOn(true);
    	this.getVertexVisualizable().setLabelOn(true);
    	this.getVertexVisualizable().setMarkSize(7);
    	this.getVertexVisualizable().setMarkType((byte) 6);
    	
    	this.getEdgeVisualizable().setColor(Color.WHITE);
    	this.getEdgeVisualizable().setLabelColor(Color.WHITE);
    	this.getEdgeVisualizable().setLabelOn(true);
    	this.getEdgeVisualizable().setWidth(1.0f);
    	
    	this.getFaceVisualizable().setColor(new Color(153, 255, 153));
    	this.getFaceVisualizable().setLabelColor(Color.GREEN);
    	this.getFaceVisualizable().setLabelOn(true);
    	this.getFaceVisualizable().setFillType("TRANSPARENT");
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
	
//  ****************************************************************************	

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
	
//  ****************************************************************************	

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
	
//  ****************************************************************************	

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
	
//  ****************************************************************************    
}   // end of this class
