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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;
import java.awt.Graphics;
import java.awt.PrintJob;

import javax.swing.JFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 */
public class PrintCommand implements Command {
    
    private LearnInterface parent;
	
//*****************************************************************************
	
    /** Creates new PrintCommand */
    public PrintCommand(JFrame parent) {
        this.parent = (LearnInterface)parent;
    }
	
//*****************************************************************************
	
    public void execute() {
        PrintJob pj = parent.getToolkit().getPrintJob(parent, parent.getView().getViewState().getName(), null);
        if (pj != null) { 
            Graphics g = pj.getGraphics();
            parent.getView().getDrawingArea().paint(g); 
            g.dispose(); 
            pj.end(); 
        }
    }
	
//*****************************************************************************
	
    public void undo() {
    }
    
//*****************************************************************************
	
    public void redo() {
    }
	
//*****************************************************************************
}

