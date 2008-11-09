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
package br.ufmg.dees.insane.drawingAreaJOGL.view;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;

/**
 * @author Samuel Penna, Roque Pitangueira.
 * @since October 2008.
 */
public abstract class IViewJOGL extends IView {

	private DrawingAreaJOGL drawingAreaJOGL;

	private ViewStateJOGL viewStateJOGL;

	private ControllerJOGL controllerJOGL;

	/**
	 * The constructor of this class..
	 */
	public IViewJOGL() {

	}

	/**
	 * @return the current da.
	 */
	public DrawingAreaJOGL getDrawingAreaJOGL() {
		return drawingAreaJOGL;
	}

	/**
	 * @param drawingAreaJOGL set the da.
	 */
	public void setDrawingAreaJOGL(DrawingAreaJOGL drawingAreaJOGL) {
		this.drawingAreaJOGL = drawingAreaJOGL;
	}

	/**
	 * @return the state.
	 */
	public ViewStateJOGL getViewStateJOGL() {
		return viewStateJOGL;
	}

	/**
	 * @param viewStateJOGL set the state.
	 */
	public void setViewStateJOGL(ViewStateJOGL viewStateJOGL) {
		this.viewStateJOGL = viewStateJOGL;
	}

	/**
	 * @return the controller.
	 */
	public ControllerJOGL getControllerJOGL() {
		return controllerJOGL;
	}

	/**
	 * @param controllerJOGL set the controller.
	 */
	public void setControllerJOGL(ControllerJOGL controllerJOGL) {
		this.controllerJOGL = controllerJOGL;
	}

	/**
	 * @return vs
	 */
	@Override
	public ViewState getViewState() {
		return new ViewState();
	}

}
