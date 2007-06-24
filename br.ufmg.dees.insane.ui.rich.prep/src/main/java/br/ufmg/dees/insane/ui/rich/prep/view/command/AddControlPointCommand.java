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

import java.awt.geom.Point2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.GControlPoint;
import br.ufmg.dees.insane.model.geo.GPoint;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** The AddControlPoint command.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since Febraury 2004
 */
public class AddControlPointCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private DrawingArea da;
    private GPoint p;
    private InsaneInterface frame;
	
//*****************************************************************************
	
    /** Constructor method. */
    public AddControlPointCommand(InternalInterfacePrep parent) 
    {
        this.intFrame = parent;
        this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
    }
    
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
        
		Point2D po = da.getWorldPoint();
        if (!controller.containsControl(po)) 
        {
            p = new GControlPoint(po);
            controller.add(p);
            da.repaint();
        } else 
        {
        	frame.getStatusBar().addText("Existent point");
        }
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented. */
    public void undo() {}
    
//*****************************************************************************
	
	/** Impossible to redo - Not implemented. */
    public void redo() {}
    
//*****************************************************************************
}
