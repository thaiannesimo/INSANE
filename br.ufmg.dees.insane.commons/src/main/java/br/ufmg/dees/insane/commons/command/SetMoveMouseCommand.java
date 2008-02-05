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

import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * Command which prepares the Interface to receive data to add lines.
 * @author Penna, Samuel & Pitangueira, Roque
 * @since november 2006
 * @version 15/05/2007
 */
public class SetMoveMouseCommand implements Command {

	private InternalInterface parent;


	/** 
	 * This constructor receives a desktop.
	 * @param parent The parent InternalInterface
	 */
	public SetMoveMouseCommand(InternalInterface parent) {
		this.parent = parent;
	}

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add lines.
	 */
	public void execute() {
		this.parent = (InternalInterface) parent.getOwner().getDesktop().getSelectedFrame();
		Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenCursor.gif"));
		try {
			parent.getView().getDrawingArea().setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
		} catch (IndexOutOfBoundsException obe) {
			System.out.println(obe.toString());
		}
		parent.getView().getDrawingArea().setPressedCommand(new PanCursorCommand(parent));
		parent.getView().getDrawingArea().setDraggedCommand(new MoveMouseCommand(parent));
		parent.getView().getDrawingArea().setMouseReleasedCmd(new SetMoveMouseCommand(parent));
		SetRelasedMouseCommand rlsCmd = new SetRelasedMouseCommand(parent, new SetMoveMouseCommand(parent));
		rlsCmd.execute();
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

}
