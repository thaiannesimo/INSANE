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
package br.ufmg.dees.insane.commons.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;

/**
 * This class is a implementation of the interface Command. its unabled to undo
 * or redo. its "execute" method simple closes the current model and exits the
 * system by calling
 * 
 * <pre>
 * System.exit(0);
 * </pre>
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetPerspectiveCommand implements Command {
	
	private InternalInterface parent;
	
	/**
	 * @see gui.command.Command#execute()
	 * @param parent The JFrame parent.
	 */
	public SetPerspectiveCommand(JInternalFrame parent) {
		this.parent = (InternalInterface) parent;
	}
	
	/**
	 * @see gui.command.Command#execute()
	 */
	public SetPerspectiveCommand() {
	}
	
	/**
	 * Closes the model and exits the system.
	 */
	public void execute() {
		((ViewState) parent.getView().getViewState()).getGeoTransform().clearTransformation();
		((ViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(new Axonometric(0, 0));
		
		Controller controller = ((Controller) parent.getView().getController());
		
		double t1 = controller.getBarycenter().getCoords().x;
		double t2 = controller.getBarycenter().getCoords().y;
		double t3 = controller.getBarycenter().getCoords().z;
		
		Translation translation1 = new Translation(-t1, -t2, -t3);
		RotationInX rotation1 = new RotationInX(-30);
		RotationInY rotation2 = new RotationInY(30);
		Translation translation2 = new Translation(t1, t2, t3);
		
		((ViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation1);
		((ViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(rotation2);
		((ViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(rotation1);
		((ViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation2);
		
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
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
