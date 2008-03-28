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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add points using the mouse to enter its coords.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since November, 2006
 * @version HalfEdgePrepModel
 */
public class AddPointDialogCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private final GeoPrepController controller;
    private final DrawingArea da;
    private final HalfEdgeDataStructure dataStructure;
    private IPoint3d p3d;
    private Vertex newVertex;
	
//  ****************************************************************************
	
    /** Constructor method. */
    public AddPointDialogCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    }
    
//  ****************************************************************************
  
	/** The execute method.<br>
	* It adds points using the mouse to enter its coords.
	*/
    public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		if (!controller.contains(p3d))
		{
            OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
            newVertex = opMVFS.makeVertex(p3d);
    		controller.compose();
    		controller.getModel().update();
			da.repaint();
			((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
	        String coords = "( " + p3d.getX() + " , " + p3d.getY() + " , " + p3d.getZ() + " )";
	        ((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdPoint_msg1") + coords);
		}
		else
		{
			String msg = bundle.getString("cmdPoint_msg2");
			((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg"),
					                      JOptionPane.INFORMATION_MESSAGE);			
		}
    }  
    
//  ****************************************************************************
	
	/** The undo method. */
    public void undo()
    {
    	controller.remove(newVertex);
    }
    
//  ****************************************************************************
	
	/** The redo method. */
    public void redo()
    {
    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    	opMVFS.addVertex(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		da.repaint();
    }
    
//*****************************************************************************
	
	/** The clone method. */
   @Override
public Object clone()
   {
       try 
       {
    	   AddPointDialogCommand cmd = (AddPointDialogCommand)super.clone();
           return cmd;
       }
       catch (CloneNotSupportedException e) {
           throw new Error("Clonning ERROR - This should never happen!");
       }
   }    
    
//  ****************************************************************************	
	/** Sets the point 3d. */	
	public void setP3d(IPoint3d p3d) {
		this.p3d = p3d;
	}

//  ****************************************************************************
}

