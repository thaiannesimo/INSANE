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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetWheelMoveMouseB2Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetMoveWheelCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * This class represents the cancel command for JOGL.
 * @author Ferreira, Reginaldo & Pitangueira, Roque & Vilela, Carlos Henrique Belem
 * @since March 2007
 * @version 29/12/2008
 */
public class CancelCommandJOGL implements Command {
	
	private InternalInterface	intFrame;
	private ControllerJOGL		controller;
	private DrawingAreaJOGL		da;
    
    /**
     *  Cancel all commands and sets the cursor to the selection mode.
     *  @param parent The parent InternalInterface
     */
    public CancelCommandJOGL(InternalInterface parent) {
    	this.intFrame = parent;
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
    }
    
    /** {@inheritDoc} */
    public void execute() {
        controller.deSelectAll();
		da.removeAllCommands();
    	controller.compose();
    	da.recompose();
		da.display();
		da.setWheelCommand(new ZoomWheelCommand(intFrame));
		da.setMouseWheelDraggedCmd(new /*SetWheelMoveMouseB2Command(intFrame)*/ MoveMouseCommand(intFrame) );
    	da.setCursor();
	}
	
	/** Impossible to redo - Not implemented. */
    public void redo() {
    }
    
	/** Impossible to undo - Not implemented. */
    public void undo() {
    }
}

