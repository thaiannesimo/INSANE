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
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * This command sets the mouse�s click to make a circular hole in face.
 * @author  Ferreira, Reginaldo &  Pitangueira, Roque,
 * @since 03/07/2007
 * @version 03/08/2007
 */
public class SetHoleCirCommand implements Command {
	
	private InternalInterfacePrep intFrame;
	
//*****************************************************************************
	
	/** Creates new QuadCommand */
	public SetHoleCirCommand(InternalInterfacePrep parent) {
		this.intFrame = parent;
	}
	
//*****************************************************************************
	
	/** Execute method.*/
	public void execute() 
	{
		((PrepGeoController)this.intFrame.getView().getController()).unSelectAll();
		this.intFrame.getView().getDrawingArea().repaint();
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		
		// {"cmdMakeHole_msg1", "Selecione a face onde o furo ser� criado..."},
		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMakeHole_msg1"));
    	
		// {"cmdMakeHole_msg0", "Instru��es:"},
		JOptionPane.showMessageDialog(null, bundle.getString("cmdMakeHole_msg9"),
    			bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		
		intFrame.getView().getDrawingArea().setClickedCommand(new MakeHoleCir1Command(intFrame));
        intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
		intFrame.getView().getDrawingArea().setDraggedCommand(new DoesNothingCommand());
		intFrame.getView().getDrawingArea().setReleasedCommand(new DoesNothingCommand());
        intFrame.getView().getDrawingArea().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
		intFrame.getView().getDrawingArea().setShape(null);
		intFrame.getView().getDrawingArea().setMovedCommand(new DoesNothingCommand());
	}
	
//*****************************************************************************
	
	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}
	
//*****************************************************************************
	
	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}
	
//*****************************************************************************
}
