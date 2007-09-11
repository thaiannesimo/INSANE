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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeForcesDialog;

/** This command sets forces to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 27/08/2007
 */
public class NodeForcesCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	//private InsaneInterface frame;
	//private MeshPrepController controller;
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
		//this.controller = (MeshPrepController)this.intFrame.getController();
		//this.da = this.intFrame.getView().getDrawingArea();
		//boolean changed = false;
		//FemModel femModel = controller.getMeshModel().getFemModel();
		
		
        NodeForcesDialog dlg = new NodeForcesDialog(intFrame);
        int retVal = dlg.showDialog();
        if (retVal == TabbedDialog.OK_OPTION)
        {
        	
        }

		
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
