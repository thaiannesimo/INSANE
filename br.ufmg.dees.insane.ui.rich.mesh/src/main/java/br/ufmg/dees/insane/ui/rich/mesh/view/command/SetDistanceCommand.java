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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This command sets the mouse clickled to read a distance from two points.
 * @author Ferreira Reginaldo &, Pitangueira, Roque
 * @since november 2006
 * @version 16/08/2007
 */
public class SetDistanceCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private InsaneInterface			frame;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 */
	public SetDistanceCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

		frame.getStatusBar().addText(bundle.getString("cmdDistance_msg1"));
		intFrame.getView().getDrawingArea().setClickedCommand(new DistanceMouseCommand(intFrame));
		intFrame.getView().getDrawingArea().setRightClickedCommand(new SelectObjsCommand(intFrame));
		intFrame.getView().getDrawingArea().setCursor();
		intFrame.getView().getDrawingArea().setShape(null);
		intFrame.getView().getDrawingArea().setMovedCommand(new DoesNothingCommand());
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
