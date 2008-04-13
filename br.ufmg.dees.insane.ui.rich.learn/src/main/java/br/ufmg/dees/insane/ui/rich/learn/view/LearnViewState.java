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

package br.ufmg.dees.insane.ui.rich.learn.view;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

/**
 * This class defines the Learn View State.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class LearnViewState extends ViewState implements Serializable {

	private static final long serialVersionUID = 1L;
	private final VertexVisualizable pointVisualizable = new VertexVisualizable();
	private final NodalLoadVisualizable equationsVisualizable = new NodalLoadVisualizable();

	/**
	 * The Constructor method for this class.
	 */
	public LearnViewState() {
		super.setBgcolor(Color.BLACK);
		super.setGridColor(Color.WHITE);
		super.setGridIncrements(1.0, 1.0);
		super.setSnap(true);
		super.setGrid(true);
		super.setDistort(false);
		super.setLimits(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));
		super.setInitialLimits(new Rectangle2D.Double(0.0, 0.0, 15.0, 15.0));

		super.setAxisMarkSize(0.5);
		super.setAxisAtBaricenter(true);
		super.setAxisXPosition(0.0);
		super.setAxisYPosition(0.0);
		super.setAxisZPosition(0.0);

		initVisualizables();
	}

	/** 
	 * Initializes the state of the elements. 
	 */
	public void initVisualizables() {
		this.getFaceVisualizable().setFillType("Transparent");
		this.getFaceVisualizable().setColor(Color.RED);

		this.getDegenerationVisualizable().setColor(Color.WHITE);
		this.getDegenerationVisualizable().setMarkType((byte) 9);
		this.getDegenerationVisualizable().setMarkSize(5);
		this.getDegenerationVisualizable().setLabelOn(true);
		this.getDegenerationVisualizable().setLabelColor(Color.WHITE);

		this.getVertexVisualizable().setColor(Color.RED);
		this.getVertexVisualizable().setMarkType((byte) 9);
		this.getVertexVisualizable().setMarkSize(5);
		this.getVertexVisualizable().setLabelOn(true);
		this.getVertexVisualizable().setLabelColor(Color.RED);

		this.getNodalLoadVisualizable().setIsOn(true);
		this.getNodalLoadVisualizable().setLabelOn(true);
		this.getNodalLoadVisualizable().setCoordsOn(false);
		this.getNodalLoadVisualizable().setLabelSize(12);
		this.getNodalLoadVisualizable().setCoordsSize(10);
		this.getNodalLoadVisualizable().setColorMX(Color.GREEN);
		this.getNodalLoadVisualizable().setColorMY(Color.GREEN);
		this.getNodalLoadVisualizable().setColorMZ(Color.GREEN);
		this.getNodalLoadVisualizable().setColorRX(Color.GREEN);
		this.getNodalLoadVisualizable().setColorRY(Color.GREEN);
		this.getNodalLoadVisualizable().setColorRZ(Color.GREEN);
		
		this.getElementLoadVisualizable().setIsOn(true);

		this.equationsVisualizable.setLabelOn(true);
		this.equationsVisualizable.setCoordsOn(false);
		this.equationsVisualizable.setLabelSize(12);
		this.equationsVisualizable.setCoordsSize(10);

		this.pointVisualizable.setMarkType((byte) 9);
		this.pointVisualizable.setLabelOn(true);
		this.pointVisualizable.setColor(Color.GREEN);
		this.pointVisualizable.setLabelColor(Color.GREEN);
	}

	/**
	 * Return the Point Visualizable.
	 * @return pointVisualizable The pointVisualizable
	 */
	public VertexVisualizable getPointVisualizable() {
		return pointVisualizable;
	}

	/**
	 * Return the Equations Visualizable.
	 * @return equationsVisualizable The equationsVisualizable
	 */
	public NodalLoadVisualizable getEquationsVisualizable() {
		return equationsVisualizable;
	}
}
