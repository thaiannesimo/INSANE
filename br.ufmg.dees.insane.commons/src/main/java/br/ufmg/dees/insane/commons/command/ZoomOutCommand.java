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

package br.ufmg.dees.insane.commons.command;

import java.awt.geom.Rectangle2D;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * @author Penna, Samuel & Ferreira, Reginaldo & Fonseca, Flavio & Pitangueira, Roque
 * @version 15/05/2007
 */
public class ZoomOutCommand implements Command {
    
    private InternalInterface parent;
    
//  ****************************************************************************
	
    /** Creates new ZoomOutCommand */
    public ZoomOutCommand()
    {
        
    }
    
    /** Creates new ZoomOutCommand */
    public ZoomOutCommand(InternalInterface parent)
    {
        this.parent = parent;
    }
    
//  ****************************************************************************
	
    public void execute() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomOut"));
    	
        Rectangle2D curr = parent.getView().getDrawingArea().getCurrentZoom();
        double w = (curr.getWidth() - curr.getX())/4;
        double h = (curr.getHeight() - curr.getY())/4;
        curr = new Rectangle2D.Double(curr.getX() - w, curr.getY() - h, curr.getWidth() + w, curr.getHeight() + h);
        parent.getView().getViewState().setLimits(curr);
        parent.getView().getDrawingArea().setZoom(curr);
        ((InsaneInterface)parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomOut"));
    }
    
//  ****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}

	public InternalInterface getParent() {
		return parent;
	}

	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}
	
//  ****************************************************************************	
}
