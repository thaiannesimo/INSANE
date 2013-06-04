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

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;

	/**
	 * Command to show or hide the edges label.
	 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
	 * @since January 2009
	 */
	public class ShowEdgesAxisCommand implements Command {

		private InternalInterface parent;

		/**
		 * The Constructor method for this class.
		 * @param parent The parent interface.
		 */
		public ShowEdgesAxisCommand(InternalInterface parent) {
			this.parent = parent;
		}

		/**
		 * The Constructor method for this class.
		 */
		public ShowEdgesAxisCommand() {

		}

		/** {@inheritDoc} */
		public void execute() {
			if ((((IViewJOGL) parent.getView()).getViewStateJOGL()).getElementLoadVisualizable().isAxisOn()) {
				(((IViewJOGL) parent.getView()).getViewStateJOGL()).getElementLoadVisualizable().setAxisOn(false);
			} else {
				(((IViewJOGL) parent.getView()).getViewStateJOGL()).getElementLoadVisualizable().setAxisOn(true);
			}
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();	
		}

		/** {@inheritDoc} */
		public void undo() {

		}

		/** {@inheritDoc} */
		public void redo() {

		}
		
	}
