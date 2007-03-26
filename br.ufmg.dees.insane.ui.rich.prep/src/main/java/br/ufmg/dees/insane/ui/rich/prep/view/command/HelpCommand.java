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

import java.net.URL;

import javax.help.HelpBroker;
import javax.help.HelpSet;
import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
* @since January 2004
 */
public class HelpCommand implements Command {
	
//  Componentes JavaHelp
    HelpSet helpset;
    HelpBroker helpbroker;
//*****************************************************************************
	
    /** Creates new GridCommand */
    public HelpCommand(JFrame parent) {
    }
	
//*****************************************************************************
	
    public void execute() {
    	
    }
    
//*****************************************************************************
	
    public void adicionaHelp(String nomeHelpSet) {
        // Encontra o arquivo HelpSet e cria o HelpBroker
        ClassLoader loader = DesktopPrep.class.getClassLoader();
        try {
          URL url = HelpSet.findHelpSet(loader, nomeHelpSet);
          helpset = new HelpSet(loader, url);
          helpbroker = helpset.createHelpBroker();
        } catch (Exception e) {
          /* Tratar */
        }
      }
      
      public void associaHelp() {
       
        
      }       
    
    public void undo() {
    }
	
//*****************************************************************************
	
    public void redo() {
    }
    
//*****************************************************************************
}
