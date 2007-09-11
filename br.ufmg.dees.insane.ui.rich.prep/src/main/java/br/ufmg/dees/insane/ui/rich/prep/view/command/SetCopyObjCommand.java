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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** Sets the mouse clicked to copy object.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 09/09/200
 * @version 09/09/2007
 */
public class SetCopyObjCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private ResourceBundle bundle;
    private GeoPrepController controller;
	
//  ****************************************************************************
	
    /** This constructor receives an Internal frame */
    public SetCopyObjCommand(InternalInterfacePrep parent)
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
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	
		if (!controller.getSelection().isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdCopyObj_msg0"));
			intFrame.getView().getDrawingArea().setClickedCommand(new CopyObjStage1Command(intFrame));
			intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
			intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
		}
		else
		{
        	String msg = bundle.getString("dlgSelectMsg");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			CancelCommand cmdCancel = new CancelCommand(intFrame);
			cmdCancel.execute();
		}
    }
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo() {}
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
}

