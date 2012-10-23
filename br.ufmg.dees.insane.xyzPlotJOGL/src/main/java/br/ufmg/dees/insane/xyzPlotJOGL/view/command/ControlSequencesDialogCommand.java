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
package br.ufmg.dees.insane.xyzPlotJOGL.view.command;

import java.text.DateFormat;
import java.text.SimpleDateFormat;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;
import br.ufmg.dees.insane.xyzPlotJOGL.view.dialog.ControlSequencesDialog;

/** This class is an implementation of the interface Command. 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012. */
public class ControlSequencesDialogCommand implements Command {

	private InternalInterfaceXYZPlotJOGL intFrame;

	/** The constructor of this class.
	 * @param parent parent interface. */
	public ControlSequencesDialogCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterfaceXYZPlotJOGL) parent;
	}

	/** {@inheritDoc} */
	public void execute() {

		if (((InternalInterfaceXYZPlotJOGL) intFrame.getOwner().getActiveInternalFrame()).getModel() != null) {
			
			ControlSequencesDialog dlg = new ControlSequencesDialog(((InternalInterfaceXYZPlotJOGL) intFrame.getOwner().getActiveInternalFrame()));
			dlg.setAlwaysOnTop(true);
			dlg.setVisible(true);
			
		} else {

			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");		
			System.out.println(dateFormat.format(System.currentTimeMillis()) + " >> Select a PlotModel first.");

		}

	}

	/** {@inheritDoc} */
	public void undo() {
	}

	/** {@inheritDoc} */
	public void redo() {
	}

}
