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
package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;

/**
 * This class defines the ViewState.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/10/2007
 * @version 20/12/2007
 */
public class PrepViewState extends ViewState implements Serializable {

	private static final long	serialVersionUID	= 1L;
	private String				lastTransform		= "";
	private double				axisMarkSize;
	private Boolean				axisVisible;
	private Boolean				axisAtBaricenter;
	private double				axisXPosition;
	private double				axisYPosition;
	private double				axisZPosition;

// ****************************************************************************
	
	/**
	 * The default constructor.
	 */
	public PrepViewState() {
		super.setBgcolor(Color.BLACK);
		super.setGridColor(Color.WHITE);
		super.setGridIncrements(1.0, 1.0);
		Rectangle2D.Double limitsIni = new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0);
		super.setLimits(limitsIni);
		super.setInitialLimits(limitsIni);
		axisMarkSize = 0.5;
		axisVisible = true;
		axisAtBaricenter = true;
		axisXPosition = 0.0;
		axisYPosition = 0.0;
		axisZPosition = 0.0;
	}

// ****************************************************************************

	/** Initializes the state of the MeshPrepModel elements. */
	public void initMeshVisualizables() {
		this.getVertexVisualizable().setColor(Color.YELLOW);
		this.getVertexVisualizable().setLabelColor(Color.YELLOW);
		this.getVertexVisualizable().setCtrlPtsColor(Color.MAGENTA);
		this.getVertexVisualizable().setCtrlPtsOn(false);
		this.getVertexVisualizable().setLabelOn(false);
		this.getVertexVisualizable().setMarkSize(6);
		this.getVertexVisualizable().setMarkType((byte) 9);

		this.getEdgeVisualizable().setColor(Color.WHITE);
		this.getEdgeVisualizable().setLabelColor(Color.WHITE);
		this.getEdgeVisualizable().setLabelOn(false);
		this.getEdgeVisualizable().setWidth(1.0f);

		this.getFaceVisualizable().setColor(new Color(0, 204, 204));
		this.getFaceVisualizable().setLabelColor(Color.WHITE);
		this.getFaceVisualizable().setLabelOn(false);
		this.getFaceVisualizable().setLabelSize(12);
		this.getFaceVisualizable().setFillType("TRANSPARENT");

		this.getBoundaryVisualizable().setColor(Color.BLUE);
		this.getBoundaryVisualizable().setWidth(8.0f);
		this.getBoundaryVisualizable().setLabelColor(Color.BLUE);
		this.getBoundaryVisualizable().setLabelOn(true);
		this.getBoundaryVisualizable().setLabelSize(12);
		
		this.getNodalLoadVisualizable().setLabelOn(true);
		this.getNodalLoadVisualizable().setCoordsOn(false);
		this.getNodalLoadVisualizable().setLabelSize(12);
		this.getNodalLoadVisualizable().setCoordsSize(10);
		
		this.getElementLoadVisualizable().setLabelOn(true);
		this.getElementLoadVisualizable().setLabelSize(10);
	}

// ****************************************************************************

	/** Initializes the state of the GeoPrepModel elements. */
	public void initGeoVisualizables() {
		this.getVertexVisualizable().setColor(Color.YELLOW);
		this.getVertexVisualizable().setLabelColor(Color.YELLOW);
		this.getVertexVisualizable().setCtrlPtsColor(Color.MAGENTA);
		this.getVertexVisualizable().setCtrlPtsOn(true);
		this.getVertexVisualizable().setLabelOn(false);
		this.getVertexVisualizable().setMarkSize(7);
		this.getVertexVisualizable().setMarkType((byte) 6);

		this.getEdgeVisualizable().setColor(Color.WHITE);
		this.getEdgeVisualizable().setLabelColor(Color.WHITE);
		this.getEdgeVisualizable().setLabelOn(false);
		this.getEdgeVisualizable().setWidth(1.0f);

		this.getFaceVisualizable().setColor(new Color(153, 255, 153));
		this.getFaceVisualizable().setLabelColor(Color.GREEN);
		this.getFaceVisualizable().setLabelOn(false);
		this.getFaceVisualizable().setFillType("TRANSPARENT");
	}

// ****************************************************************************
	
	/**
	 * Sets the last transform variable.
	 * @param txt The text to identify the transformation.
	 */
	public void setIdLastTransform(String txt) {
		this.lastTransform = txt;
	}

// ****************************************************************************

	/**
	 * Gets the last transform variable.
	 * @return lastTransform
	 */
	public String getIdLastTransform() {
		return this.lastTransform;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public double getAxisMarkSize() {
		return axisMarkSize;
	}

// ****************************************************************************
	
	/** {@inheritDoc} */
	public void setAxisMarkSize(double axisMarkSize) {
		this.axisMarkSize = axisMarkSize;
	}

// ****************************************************************************
	
	/**
	 * Gets the axisVisible.
	 * @return axisVisible variable.
	 */
	public Boolean getAxisVisible() {
		return axisVisible;
	}

// ****************************************************************************

	/**
	 * Sets the axisVisible.
	 * @param axisVisible The axisVisible variable.
	 */
	public void setAxisVisible(Boolean axisVisible) {
		this.axisVisible = axisVisible;
	}

// ****************************************************************************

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

// ****************************************************************************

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

// ****************************************************************************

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

// ****************************************************************************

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

// ****************************************************************************
} // end of this class
