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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.geometry.geometricTransformations.projections.Projection;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;

/**
 * This class is used to apply a geometric transformation over the elements.
 * This class sets the SE type of perspective to the view (adapted to OpenGL).
 * @author Vilela, Carlos Henrique Belem & Ferreira, Reginaldo & Pitangueira, Roque & Penna, Samuel.
 * @since 2 June 2009
 */
public class SetPerspectiveSECommandJOGL implements Command {
	
	private InternalInterface parent;
	private InsaneInterface frame;
	
	/**
	 * Sets an Axonometric Projection (angle 1: -45, angle 2: 35.26).
	 * @param parent The parent InternalInterface
	 */
	public SetPerspectiveSECommandJOGL(InternalInterface parent) {
		this.parent = parent;
	}
	
	
	/**
	 * The Constructor method for this class.
	 */
	public SetPerspectiveSECommandJOGL() {

	}
	
	/**
	 * The execute method.
	 */
	public void execute() {
		this.frame = (InsaneInterface) parent.getOwner();
		
		ControllerJOGL controller = ((IViewJOGL) parent.getView()).getControllerJOGL();
		ViewStateJOGL viewState = ((IViewJOGL) parent.getView()).getViewStateJOGL();
		
		Vertex baricenter = controller.computeBarycenter();
		
		double t1 = baricenter.getCoords().getX();
		double t2 = baricenter.getCoords().getY();
		double t3 = baricenter.getCoords().getZ();
		
		Translation translation1 = new Translation(-t1, -t2, -t3);
		Projection projection = new Axonometric(-45, 35.26);
		Translation translation2 = new Translation(t1, t2, t3);
		
		viewState.getGeoTransform().clearTransformation();
		viewState.getGeoTransform().addTransformation(new Axonometric(0, 0));
		viewState.getGeoTransform().addTransformation(translation1);
		viewState.getGeoTransform().addTransformation(projection);
		viewState.getGeoTransform().addTransformation(translation2);
		
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
		
		viewState.setSnap(false);
		//((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setSnap(false);
		frame.getStatusBar().setStateButtons();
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

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterface getParent() {
		return parent;
	}

	/**The method sets the InternalInterface.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}
	
}
