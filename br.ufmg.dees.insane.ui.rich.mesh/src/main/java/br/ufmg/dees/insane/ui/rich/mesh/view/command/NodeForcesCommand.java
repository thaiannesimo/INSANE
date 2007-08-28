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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeForcesDialog;

/** This command sets forces to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 27/08/2007
 */
public class NodeForcesCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	//private InsaneInterface frame;
	private MeshPrepController controller;
	//private DrawingArea da;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public NodeForcesCommand(InternalInterfaceMesh parent) 
	{
		this.intFrame = parent;
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		//this.frame = (InsaneInterface)intFrame.getOwner();
		this.controller = (MeshPrepController)this.intFrame.getController();
		//this.da = this.intFrame.getView().getDrawingArea();
		//boolean changed = false;
		FemModel femModel = controller.getMeshModel().getFemModel();
		
		
        NodeForcesDialog dlg = new NodeForcesDialog(intFrame);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION)
        {
    		ArrayList<Node> nds = femModel.getNodesList();
			ListIterator nodes = nds.listIterator();
//			while(nodes.hasNext()) 
//			{
//				Node node = (Node)nodes.next();
//				
//				if (node.getForce(0) != dlg.Fx)
//					changed = true;
//				if (node.getForce(1) != dlg.Fy)
//					changed = true;
//				if (node.getForce(2) != dlg.Fz)
//					changed = true;
//				if (node.getForce(3) != dlg.Mx)
//					changed = true;
//				if (node.getForce(4) != dlg.My)
//					changed = true;
//				if (node.getForce(5) != dlg.Mz)
//					changed = true;
//				
//				node.setForce(0, dlg.Fx);
//				node.setForce(1, dlg.Fy);
//				node.setForce(2, dlg.Fz);
//				node.setForce(3, dlg.Mx);
//				node.setForce(4, dlg.My);
//				node.setForce(5, dlg.Mz);
//			}
		}
//		
//		frame.addToUndo((Command)this.clone());
//		controller.unSelectAll();
//		controller.compose();
//		da.repaint();
//		
//		if (changed)
//			femModel.cleanResults();
		
	}
	
//*****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//*****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//*****************************************************************************
	
	/** Clone method. */
	public Object clone() {
		try {
			NodeForcesCommand cmd = (NodeForcesCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}
