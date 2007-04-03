/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.prep.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.SettingsDialog;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 25/03/2007
 */
public class SettingsCommand implements Command {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    
//  ****************************************************************************
	
    /** The default constructor. */
    public SettingsCommand(){}
    
    /** This command show the Settings Dialog. */
    public SettingsCommand(InterfacePrep parent)
    {
    	this.intFrame = parent;
    	this.desktop = intFrame.getDesktopFrame();
    }  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	desktop.getDesktopTextArea().addText("Setting the elements..."); 
    	new SettingsDialog(intFrame);
    }

//  ****************************************************************************
	
    /** Impossible to undo - not implemented yet */
    public void undo()
    {
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    }
    
//  ****************************************************************************    
    
    /** Set the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    

//	****************************************************************************  
}
