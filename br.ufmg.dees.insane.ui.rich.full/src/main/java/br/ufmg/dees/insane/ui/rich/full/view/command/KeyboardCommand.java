 /*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2007
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
*
* Author's email :     insane@dees.ufmg.br
* Author's Website :   http://www.dees.ufmg.br/insane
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
*
*/

package br.ufmg.dees.insane.ui.rich.full.view.command;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.full.view.InsaneInterface;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque & Fonseca, Flavio
 * @since november 2006 - Modified April 2007
 */
public class KeyboardCommand implements Command {
	
    private InternalInterface intFrame;
    private InsaneInterface parent;
    
//****************************************************************************
	
    /** Creates new KeyboardCommand */
    public KeyboardCommand(InsaneInterface parent) {
    	this.parent = parent;
    }  
    
//****************************************************************************
	
    public void execute() {

    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.InsaneLangPack-ui-rich-full", parent.getLocale());
    	intFrame = parent.getActiveInternalFrame();

		if (intFrame != null) {
			if (intFrame.isKeyboardOn()) {
				intFrame.setKeyboardState(false);
				parent.addOutputText(bundle.getString("cmKeyboard1"));
			} else {
				intFrame.setKeyboardState(true);
				parent.addOutputText(bundle.getString("cmKeyboard2"));
			}
			parent.getStatusBar().setStateButtons();
		}    	
    }
    
//****************************************************************************
	
    public void undo() {
    }
	
//****************************************************************************
	
    public void redo() {
    }
    
//****************************************************************************    
}
