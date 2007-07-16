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

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** The redraw command.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since March 2007
 * @version 07/06/2007
 */
public class OpenHelpCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    
//*****************************************************************************
	
    /** Cancel all commands and sets the cursor to the selection mode. */
    public OpenHelpCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
		//URLClassLoader urlLoader = (URLClassLoader)this.getClass().getClassLoader();
		//URL fileLoc = urlLoader.findResource("../br/ufmg/dees/insane/help/html/relatorio.html");

		URL temp = ClassLoader.getSystemResource("br/ufmg/dees/insane/help/html/relatorio.html");
		try {
			try {
				Desktop desk = Desktop.getDesktop();
				desk.browse(temp.toURI());
			} catch (IOException e) {
				e.printStackTrace();
			}
		} catch (URISyntaxException e1) {
			e1.printStackTrace();
		}
		

	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
 
    
// *****************************************************************************
	
	/** The clone method */
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
        	OpenHelpCommand cmd = (OpenHelpCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }    
//  ****************************************************************************    
    
    
}

