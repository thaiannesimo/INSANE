/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Cursor;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** Sets the mouse clicked to stretch an edge.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 26/07/200
 * @version 02/08/2007
 */
public class SetStretchCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ResourceBundle bundle;
	
//  ****************************************************************************
	
    /** This constructor receives an Internal frame */
    public SetStretchCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    } 

//  ****************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	controller.unSelectAll();
    	
    	// {"cmdStretch_msg0", "Esticar/Mover: Selecione um v�rtice ou uma aresta."},
    	frame.getStatusBar().addText(bundle.getString("cmdStretch_msg0"));
    	intFrame.getView().getDrawingArea().setClickedCommand(new StretchStage1Command(intFrame));
    	intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
		intFrame.getView().getDrawingArea().setDraggedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setReleasedCommand(new DoesNothingCommand());
    	intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    }
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
}

