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

import java.awt.Color;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;

/**
 * Show the global axis of the current model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 * @since December 2006.
 */
public class BackgroundCommand implements Command {

	private GeneralInternalInterfacePostpJOGL intFrame;

	/**
	 * @see gui.command.Command#execute()
	 * @param parent The JFrame parent.
	 */
	public BackgroundCommand(GeneralInternalInterfacePostpJOGL parent) {
		this.intFrame = parent;
	}

	/** {@inheritDoc} */

	public void execute() {
		PostpViewStateJOGL state = ((PostpViewStateJOGL) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL());
		if (!state.isBackgroundDefault()) {
			state.setBackgroundDefault(true);
			GeneralInternalInterfacePostpJOGL.getItemBackgroundDefault().setSelected(true);
			GeneralInternalInterfacePostpJOGL.getItemBackground().setSelected(false);

			for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
				if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostpJOGL) {
					PostpViewStateJOGL currentState = ((PostpViewStateJOGL) ((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getViewStateJOGL());

					currentState.getEdgeVisualizable().setColor(Color.WHITE);
					currentState.getEdgeVisualizable().setLabelColor(Color.WHITE);

					currentState.getVertexVisualizable().setColor(Color.WHITE);
					currentState.getVertexVisualizable().setLabelColor(Color.WHITE);

					currentState.setBgcolor(Color.BLACK);
				}
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getViewStateJOGL().setLimitsHasChanged(true);
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getDrawingAreaJOGL().display();
			}

		} else {
			state.setBackgroundDefault(false);
			GeneralInternalInterfacePostpJOGL.getItemBackgroundDefault().setSelected(false);
			GeneralInternalInterfacePostpJOGL.getItemBackground().setSelected(true);

			for (int i = 0; i < this.intFrame.getOwner().getDesktop().getAllFrames().length; i++) {
				if (this.intFrame.getOwner().getDesktop().getAllFrames()[i] instanceof GeneralInternalInterfacePostpJOGL) {
					PostpViewStateJOGL currentState = ((PostpViewStateJOGL) ((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getViewStateJOGL());

					currentState.getEdgeVisualizable().setColor(Color.BLACK);
					currentState.getEdgeVisualizable().setLabelColor(Color.BLACK);

					currentState.getVertexVisualizable().setColor(Color.BLACK);
					currentState.getVertexVisualizable().setLabelColor(Color.BLACK);

					currentState.setBgcolor(Color.WHITE);
				}
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getViewStateJOGL().setLimitsHasChanged(true);
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getDrawingAreaJOGL().recompose();
				((IViewJOGL) ((GeneralInternalInterfacePostpJOGL) this.intFrame.getOwner().getDesktop().getAllFrames()[i]).getView()).getDrawingAreaJOGL().display();
			}
		}
	}

	/** {@inheritDoc} */

	public void undo() {

	}

	/** {@inheritDoc} */

	public void redo() {

	}

	/**
	 * The method return the getIntFrame.
	 * 
	 * @return the intFrame
	 */
	public GeneralInternalInterfacePostpJOGL getIntFrame() {
		return intFrame;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * 
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(GeneralInternalInterfacePostpJOGL intFrame) {
		this.intFrame = intFrame;
	}

}
