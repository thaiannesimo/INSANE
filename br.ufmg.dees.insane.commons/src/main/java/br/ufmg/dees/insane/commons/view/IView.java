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
package br.ufmg.dees.insane.commons.view;

import br.ufmg.dees.insane.commons.controller.Controller;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since November 2004
 */
public abstract class IView {

	private DrawingArea da;

	private ViewState vs;

	private Controller controller;

	/**
	 * Constructor.
	 */
	public IView() {

	}

	/**
	 * @return the current drawing area
	 */
	public DrawingArea getDrawingArea() {
		return this.da;
	}

	/**
	 * @param da The Drawing Area
	 */
	public void setDrawingArea(DrawingArea da) {
		this.da = da;
	}

	/**
	 * @return vs
	 */
	public ViewState getViewState() {
		return this.vs;
	}

	/**
	 * @param vs set the state of this view
	 */
	public void setViewState(ViewState vs) {
		this.vs = vs;
	}

	/**
	 * @return controller return the controller of this view
	 */
	public Controller getController() {
		return this.controller;
	}

	/**
	 * Sets controller.
	 * @param controller controller
	 */
	public void setController(Controller controller) {
		this.controller = controller;
	}

	/**
	 * Sets coords.
	 * @param x x coord
	 * @param y y coord
	 */
	public abstract void setCoord(String x, String y);

}
