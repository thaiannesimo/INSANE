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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * Command which prepares the Interface to receive data to add lines.
 * @author Silveira, Marco Túlio
 * @since december 2010
 * @version 21/12/2010
 */

public class SetMoveWheelCommandJOGL implements Command{

	private InternalInterface intFrame;
	private DrawingAreaJOGL da;

	/**
	 * This constructor receives a desktop.
	 * @param parent The parent InternalInterface
	 */
	public SetMoveWheelCommandJOGL(InternalInterface parent) {
		this.intFrame = parent;
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
	}

	/**
	 * The execute method.<br>
	 * Prepares the Interface to receive data to add lines.
	 */
	public void execute() {
		
		
		//Image img = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/PanOpenCursor.gif"));
		try {
			//da.setCursor(Toolkit.getDefaultToolkit().createCustomCursor(img, new Point(0, 0), new String()));
		} catch (IndexOutOfBoundsException obe) {
			System.out.println(obe.toString());
		}
		//da.removeAllCommands();
		//da.setWheelMousePressedCommand(new PanCursorCommand(intFrame));
		da.setMouseWheelDraggedCmd(new MoveMouseCommand(intFrame));
		da.setMouseWheelReleasedCmd(new SetMoveWheelCommandJOGL(intFrame));

		
		
		
	}

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

}