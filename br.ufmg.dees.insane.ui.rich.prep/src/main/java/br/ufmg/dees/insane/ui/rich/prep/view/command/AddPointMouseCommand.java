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
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;

/**
 * A command to add points using the mouse to enter its coords.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since January 2004
 * @version 20/05/2007
 */
public class AddPointMouseCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private DrawingArea da;
    private HalfEdgePrepModel modelHE;
    private Vertex newVertex;
	
//*****************************************************************************
	
    /** Constructor method. */
    public AddPointMouseCommand(InternalInterfacePrep parent) {
        this.intFrame = parent;
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
    }
    
//*****************************************************************************
  
	/** The execute method.<br>
	* It adds points using the mouse to enter its coords.
	*/
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	Point2D p2d = da.getWorldPoint();
    	String coords = "( " + p2d.getX() + " , " + p2d.getY() + " , 0.0 )";
    	
        if (!controller.contains(p2d))
        {
            OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
            newVertex = opMVFS.makeVertex(p2d);
    		controller.compose();
    		controller.getModel().update();
            da.repaint();
            ((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
            ((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdPoint_msg1") + coords +
            		bundle.getString("cmdAddPtCancel_msg2"));
        }
        else
        	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdPoint_msg3"));  	
    }
    
//*****************************************************************************
	
	/** The undo method. */
    public void undo()
    {
    	controller.remove(newVertex);
    }
    
//*****************************************************************************
	
	/** The redo method. */
    public void redo()
    {
    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
    	opMVFS.addVertex(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		da.repaint();
    }
    
//*****************************************************************************
	
	/** The clone method. */
   public Object clone()
   {
       try 
       {
           AddPointMouseCommand cmd = (AddPointMouseCommand)super.clone();
           return cmd;
       }
       catch (CloneNotSupportedException e) {
           throw new Error("Clonning ERROR - This should never happen!");
       }
   }

//*****************************************************************************

}

