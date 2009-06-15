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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.OrthographicsXY;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Projection;

/**
 * This is a class to set the view plan to the XY plan (adapted for OpenGL).
 * @author Carlos Belem, Samuel Penna, Roque Pitangueira
 * @since 2 June 2009
 */
public class SetPlanXYCommandJOGL implements Command {
	
	private InternalInterface parent;
	private Projection projection;
	
	/**
	 * The constructor.
	 * @param parent The JFrame parent.
	 */
	public SetPlanXYCommandJOGL(InternalInterface parent) {
		this.parent = parent;
		this.projection = new Axonometric(0, 0);
		//this.projection = new OrthographicsXY(0.0);
	}
	
	/**
	 * The default constructor.
	 */
	public SetPlanXYCommandJOGL() {
		this.projection = new Axonometric(0, 0);
		//this.projection = new OrthographicsXY(0.0);
	}
	
	/**
	 * The execute method.
	 */
	public void execute() {
		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().clearTransformation();
		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().addTransformation(projection);
		((IViewJOGL) parent.getView()).getControllerJOGL().computeBarycenter();
		//((IViewJOGL) parent.getView()).getViewStateJOGL().setAuxBary(((IViewJOGL) parent.getView()).getControllerJOGL().getBarycenter());
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
	}
	
	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}
	
	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}
	
	/**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return parent;
	}
	
	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}
	
}
