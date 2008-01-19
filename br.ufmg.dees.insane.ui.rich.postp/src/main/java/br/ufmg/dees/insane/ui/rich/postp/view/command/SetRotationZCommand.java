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
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.controller.PostpController;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

/**
 * Set the current transformation matrix to a rotation around the global z axis.
 * This class is a implementation of the interface Command.
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since December 2006
 */
public class SetRotationZCommand implements Command {

	private InternalInterfacePostp parent;
	private RotationInZ rotation;

	/**
	 * @see gui.command.Command#execute()
	 * @param parent The JFrame parent.
	 */
	public SetRotationZCommand(JInternalFrame parent) {
		this.parent = (InternalInterfacePostp) parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public SetRotationZCommand() {
	}

	/** {@inheritDoc} */
	@Override
	public void execute() {
		PostpController controller = ((PostpController) parent.getView().getController());

		double t1 = controller.getBarycenter().getCoords().getX();
		double t2 = controller.getBarycenter().getCoords().getY();
		double t3 = controller.getBarycenter().getCoords().getZ();

		Translation translation1 = new Translation(-t1, -t2, -t3);
		this.rotation = new RotationInZ(InternalInterfacePostp.getSetAngleStepField().getValue());
		Translation translation2 = new Translation(t1, t2, t3);

		((PostpViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation1);
		((PostpViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(rotation);
		((PostpViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation2);

		parent.getView().getController().compose();
		// parent.getView().getDrawingArea().setZoom(((PostpViewState)parent.getView().getViewState()).getLimits());
		parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	@Override
	public void undo() {
	
	}

	/** {@inheritDoc} */
	@Override
	public void redo() {
	
	}

	/**The method return the getParent.
	 * @return the parent
	 */
	public InternalInterfacePostp getParent() {
		return parent;
	}

	/**The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(InternalInterfacePostp parent) {
		this.parent = parent;
	}

	/**The method return the getRotation.
	 * @return the rotation
	 */
	public RotationInZ getRotation() {
		return rotation;
	}

	/**The method sets the RotationInZ.
	 * @param rotation the rotation to set
	 */
	public void setRotation(RotationInZ rotation) {
		this.rotation = rotation;
	}

	

}
