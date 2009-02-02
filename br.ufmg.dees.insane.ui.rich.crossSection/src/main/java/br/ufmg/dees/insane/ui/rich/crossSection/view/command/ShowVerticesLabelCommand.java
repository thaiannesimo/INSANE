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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;

	/**
	 * Command to show or hide the vertices label.
	 * @author Samuel Penna, Roque Pitangueira, Débora Cordeiro
	 * @since January 2009
	 */
	public class ShowVerticesLabelCommand implements Command {

		private InternalInterfaceCrossSection parent;
		private CrossSectionViewState state;

		/**
		 * The Constructor method for this class.
		 * @param parent The parent interface.
		 */
		public ShowVerticesLabelCommand(InternalInterfaceCrossSection parent) {
			this.parent = parent;
		}

		/**
		 * The Constructor method for this class.
		 */
		public ShowVerticesLabelCommand() {

		}

		/** {@inheritDoc} */
		public void execute() {
			
			this.state = (CrossSectionViewState) (((IViewJOGL) this.parent.getView()).getViewStateJOGL());
			state.getVertexVisualizable().setIsOn(true);
			
			if (this.state.getVertexVisualizable().isLabelOn()) {
				this.state.getVertexVisualizable().setLabelOn(false);
			} else {
				this.state.getVertexVisualizable().setLabelOn(true);
			}
			((IViewJOGL) this.parent.getView()).getDrawingAreaJOGL().recompose();
		}

		/** {@inheritDoc} */
		public void undo() {

		}

		/** {@inheritDoc} */
		public void redo() {

		}
		
	}


