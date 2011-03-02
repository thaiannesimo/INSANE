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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.controller.PostpJOGLController;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Command to control the animation interaction.
 * @author Samuel Silva Penna, Roque Pitangueira
 * @since December 2006
 */
public class AnimationStopStepCommand implements Command {

	private GeneralInternalInterfacePostpJOGL parent;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public AnimationStopStepCommand(JInternalFrame parent) {
		this.parent = (GeneralInternalInterfacePostpJOGL) parent;
	}

	/**
	 * The Constructor method for this class.
	 */
	public AnimationStopStepCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		((PostpJOGLController) ((IViewJOGL) this.parent.getView()).getControllerJOGL()).getModalAnalysisComposer().reset();
		((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).setAnimationActiveted(false);
		((PostpViewStateJOGL) ((IViewJOGL) this.parent.getView()).getViewStateJOGL()).getMeshVisualizable().setMeshStateOnOff(true);
		((IViewJOGL) this.parent.getView()).getControllerJOGL().compose();
		((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().display();
	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

	/**
	 * The method return the getParent.
	 * @return the parent
	 */
	public GeneralInternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

}
