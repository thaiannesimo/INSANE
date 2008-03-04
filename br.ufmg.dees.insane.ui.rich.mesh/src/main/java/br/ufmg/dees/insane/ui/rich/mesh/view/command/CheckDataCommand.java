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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is a command to verify if the model's data are valid.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/01/2008
 * @version 20/02/2008
 */
public class CheckDataCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;
	private ResourceBundle			bundle;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent the InternalInterfaceMesh
	 */
	public CheckDataCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	
	/** {@inheritDoc} */
	public void execute() {
		this.frame = (InsaneInterface) this.intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		ModelDataCheck check = new ModelDataCheck(intFrame);

		if (check.getTotalError() != 0) {
			frame.getStatusBar().addText(bundle.getString("cmdCheckModel_msg1"));
			frame.getStatusBar().addText(check.getErrorReport());

			String msg = bundle.getString("cmdCheckModel_msg2") 
			             + check.getTotalError() + bundle.getString("cmdCheckModel_msg3");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		} else {
			String msg = bundle.getString("cmdCheckModel_msg4");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}

	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
	}

// ****************************************************************************
}
