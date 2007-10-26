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

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.BeamGeneratorDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command is used to draw a continuous beam. 
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @version 25/10/2007
 */
public class DrawBeamCommand implements Command, Cloneable {
	
    private InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Vertex> vertexList;
    private HalfEdgeDataStructure dataStructure;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This constructor receives an internal frame. */
    public DrawBeamCommand(InternalInterfaceGeo parent) {
        this.intFrame = parent;
    }
    
//  ****************************************************************************
	
    public void execute() 
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    	
        BeamGeneratorDialog dlg = new BeamGeneratorDialog(intFrame);
        
        if (dlg.getOptionButton() == 0)
        {
        	ArrayList<Double> bayList = dlg.getComprVaos();
        	
			IPoint3d p0 = new IPoint3d(dlg.Xini, dlg.Yini, dlg.Zini);
    		OpEulerMVFS opMVFS = new OpEulerMVFS(dataStructure);
    		
    		vertexList = new ArrayList<Vertex>();
    		vertexList.add(opMVFS.makeVertex(p0));
    		
        	for(int i=0; i<bayList.size(); i++)
        	{
    			IPoint3d p = new IPoint3d(p0.getX()+bayList.get(i), + p0.getY() + p0.getZ());
        		vertexList.add(opMVFS.makeVertex(p));
    			p0 = p;
        	}
        	
        	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
        	for(int i=0; i<bayList.size(); i++)
        	{
				opMEV.makeEdge(vertexList.get(i), vertexList.get(i+1));
        	}
        	
        	
        	frame.getStatusBar().addText(bundle.getString("dlgBeanGenerator_msg6"));
    		
        	controller.renumElements();
    		controller.getModel().update();
    		frame.addToUndo((Command)this.clone());
        }
        else
        {
			CancelCommand cmd = new CancelCommand(intFrame);
			cmd.execute();
        }
    }
	
//  ****************************************************************************
	
    /** Impossible to undo - not implemented yet */
    public void undo()
    {
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		controller.remove(vertexList.get(i));
    	}
    	controller.renumElements();
		controller.getModel().update();
    }
    
//  ****************************************************************************
	
   /** Impossible to redo - not implemented yet */
    public void redo() {
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	DrawBeamCommand cmd = (DrawBeamCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//  ****************************************************************************
}  // end of this class

