/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * @author Débora Cordeiro
 *  
 */
public class ZoomInJOGLCommand implements Command {

	private InternalInterface parent;

	/**
	 * The constructor.
	 * @param parent the InternalInterfaceCrossSection
	 */
	public ZoomInJOGLCommand(InternalInterface parent) {
		this.parent = parent;
	}
	
	/**
	 * 
	 */	
	public void execute() {
		    	
		double[] limits = ((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits();
		double w = limits[3];
		double h = limits[4];
		double d = limits[5];
				
		double[] newLimits = limits;
		newLimits[3] = (double) w * 0.6;
		newLimits[4] = (double) h * 0.6;
		newLimits[5] = (double) d * 0.6;
        
        ((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(newLimits);
        ((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
        ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(newLimits);
    	((IViewJOGL) parent.getView()).getDrawingAreaJOGL().repaint();
       
        
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

}
