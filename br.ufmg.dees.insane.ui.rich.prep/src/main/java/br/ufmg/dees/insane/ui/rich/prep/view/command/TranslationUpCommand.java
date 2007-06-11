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

import java.awt.geom.Rectangle2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira, Reginaldo
 */
public class TranslationUpCommand implements Command {
    
    private InternalInterfacePrep intFrame;
    
//  ****************************************************************************
	
    /** Sets the Translation to Up with 1 unit of increment. */
    public TranslationUpCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }

//  ****************************************************************************
	
    /**
     * Closes the model and exits the system.
     */
    public void execute() 
    {
		double Tv = 1.0;
		Rectangle2D.Double ret = intFrame.getView().getViewState().getLimits();
		intFrame.getView().getViewState().setLimits(new Rectangle2D.Double(ret.getX(),ret.getY()-Tv,ret.getWidth(),ret.getHeight()-Tv));
		intFrame.getView().getDrawingArea().setZoom(new Rectangle2D.Double(ret.getX(),ret.getY()-Tv,ret.getWidth(),ret.getHeight()-Tv));
        intFrame.getView().getDrawingArea().repaint();
     }
	
//  ****************************************************************************
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
	
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
 
//  ****************************************************************************
}

