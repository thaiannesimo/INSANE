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

import javax.swing.JApplet;

import br.ufmg.dees.insane.commons.command.Command;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/07/2007
 * @version 17/07/2007
 */
public class OpenHelpCommand extends JApplet implements Command {
	
	private static final long serialVersionUID = 1L;


//*****************************************************************************
	
    /** The default constructor. */
    public OpenHelpCommand() {}
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	URL url = ClassLoader.getSystemResource("br/ufmg/dees/insane/help/html/relatorio.html");
    	
//    	System.out.println("URL= " + url);
//		try {
//			BufferedReader in = new BufferedReader(new InputStreamReader(url.openStream()));
//			String line;
//			while ((line = in.readLine()) != null)
//			{
//				System.out.println(line);
//			}
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
    	
    	
    	Desktop desk = Desktop.getDesktop();
    	
    	try {
    		URI uri = url.toURI();
			desk.browse(uri);
		} catch (IOException e) {
			e.printStackTrace();
		} catch (URISyntaxException e) {
			e.printStackTrace();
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
 
   
//  ****************************************************************************      
}

