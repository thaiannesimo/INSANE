/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.postp.postp_view.command;

import java.util.ArrayList;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.geometricTransformations.GeoTransform;
import br.ufmg.dees.insane.model.geo.geometricTransformations.projections.Axonometric;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.postp_controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.postp_view.PostpViewState;

/**
 * This class is a implementation of the interface Command.
 * its unabled to undo or redo.
 * its "execute" method simple closes the current model and
 * exits the system by calling <pre>System.exit(0);</pre>
 *
 * @author Penna, Samuel & Pitangueira, Roque
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class SetPerspectiveCommand implements Command {

	private InternalInterfacePostp parent;

	/**
	 * @see gui.command.Command#execute()
	 * @param parent The JFrame parent.
	 */
	public SetPerspectiveCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp)parent;
	}

	public SetPerspectiveCommand( ) {
	}

	/**
	 * Closes the model and exits the system.
	 */
	public void execute() {
		((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().setTransformations(new ArrayList<GeoTransform>());
		((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(new Axonometric(0,0));
		parent.getView().getDrawingArea().setZoom(((PostpViewState)parent.getView().getViewState()).getLimits());
		
		PostpController controller = ((PostpController)parent.getView().getController());
		
		double t1 = controller.getBaricenter().getCoords().x;
		double t2 = controller.getBaricenter().getCoords().y;
		double t3 = controller.getBaricenter().getCoords().z;

    	Translation translation1 = new Translation(-t1,-t2,-t3);
    	RotationInX rotation1 = new RotationInX(-30);
    	RotationInY rotation2 = new RotationInY(30);
    	Translation	translation2 = new Translation(t1,t2,t3);
    	
    	((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation1);
    	((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation2);
    	((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(rotation1);
    	((PostpViewState)parent.getView().getViewState()).getGeoTransformViewState().getGeoTransform().addTransformation(translation2);
    	
    	
    	parent.getView().getController().compose();
    	parent.getView().getController().fit();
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

	public InternalInterfacePostp getParent() {
		return parent;
	}

	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

//	*****************************************************************************
}