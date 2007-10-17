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

package br.ufmg.dees.insane.ui.rich.learn.learn_view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

//********************************************************************************************************

/**
 * A class representing the state of the model.
 * @author Penna, Samuel & Pitangueira, Roque
 * @see postp.DesktopPostp
 * @see postp.DrawingArea
 * @since april 2005
 */
public class LearnViewState extends ViewState implements Serializable {

	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;

	private VertexVisualizable pointVisualizable = new VertexVisualizable();
	
	private double axisMarkSize;
    private Boolean axisVisible;
    private Boolean axisAtBaricenter;
    private double axisXPosition;
    private double axisYPosition;
    private double axisZPosition;

//	********************************************************************************************************

	public LearnViewState(){
		super.bgcolor = Color.BLACK;
		super.gridColor = Color.WHITE;
		super.setGridIncrements(1.0,1.0);
		super.setSnap(true);
		super.setGrid(true);
		super.setDistort(false);
		super.setLimits(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));
		super.setLimitsInitial(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));

		axisMarkSize = 0.5;
        axisVisible = true;
        axisAtBaricenter = true;
        axisXPosition = 0.0;
        axisYPosition = 0.0;
        axisZPosition = 0.0;
        
		initVisualizables();
	}

	/** Initializes the state of the elements. */
	public void initVisualizables(){
		this.getFaceVisualizable().setFillType("Transparent");
		this.getFaceVisualizable().setColor(Color.RED);

		this.getDegenerationVisualizable().setColor(Color.WHITE);
		this.getDegenerationVisualizable().setMarkType((byte)9);
		this.getDegenerationVisualizable().setMarkSize(5);
		this.getDegenerationVisualizable().setLabelOn(true);
		this.getDegenerationVisualizable().setLabelColor(Color.WHITE);

		this.getVertexVisualizable().setColor(Color.RED);
		this.getVertexVisualizable().setMarkType((byte)9);
		this.getVertexVisualizable().setMarkSize(5);
		this.getVertexVisualizable().setLabelOn(true);
		this.getVertexVisualizable().setLabelColor(Color.RED);

		this.getNodalLoadVisualizable().setLabelOn(true);
		this.getNodalLoadVisualizable().setLabelSize(10);

		this.pointVisualizable.setMarkType((byte)9);
		this.pointVisualizable.setLabelOn(true);
		this.pointVisualizable.setColor(Color.GREEN);
		this.pointVisualizable.setLabelColor(Color.GREEN);
	}

	public VertexVisualizable getPointVisualizable() {
		return pointVisualizable;
	}

	public void setPointVisualizable(VertexVisualizable pointVisualizable) {
		this.pointVisualizable = pointVisualizable;
	}

	public double getAxisMarkSize() {
		return axisMarkSize;
	}

	public void setAxisMarkSize(double axisMarkSize) {
		this.axisMarkSize = axisMarkSize;
	}

	public Boolean getAxisVisible() {
		return axisVisible;
	}

	public void setAxisVisible(Boolean axisVisible) {
		this.axisVisible = axisVisible;
	}

	public Boolean getAxisAtBaricenter() {
		return axisAtBaricenter;
	}

	public void setAxisAtBaricenter(Boolean axisAtBaricenter) {
		this.axisAtBaricenter = axisAtBaricenter;
	}

	public double getAxisXPosition() {
		return axisXPosition;
	}

	public void setAxisXPosition(double axisXPosition) {
		this.axisXPosition = axisXPosition;
	}

	public double getAxisYPosition() {
		return axisYPosition;
	}

	public void setAxisYPosition(double axisYPosition) {
		this.axisYPosition = axisYPosition;
	}

	public double getAxisZPosition() {
		return axisZPosition;
	}

	public void setAxisZPosition(double axisZPosition) {
		this.axisZPosition = axisZPosition;
	}

//	********************************************************************************************************
}