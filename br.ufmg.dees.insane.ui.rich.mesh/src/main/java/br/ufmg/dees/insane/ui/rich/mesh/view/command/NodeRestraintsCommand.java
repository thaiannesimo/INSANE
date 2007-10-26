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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeRestraintsDialog;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/** This command sets the restraints to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 12/09/2007
 */
public class NodeRestraintsCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public NodeRestraintsCommand(InternalInterfaceMesh parent) 
	{
		this.intFrame = parent;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		this.frame = (InsaneInterface)intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController)this.intFrame.getController();
		this.selected = controller.getSelection();
		
		ArrayList<MeshNode> nodeList = new ArrayList<MeshNode>();
		if (!selected.isEmpty())
		{
			for (int i=0; i<selected.size(); i++)
			{
				Object obj = selected.get(i);
				if (obj instanceof MeshNode)
				{ 
					MeshNode node = (MeshNode)obj;
					if (node.getNodeValues(MeshNode.RESTRAINTS) == null)
						{ this.initNodeValues(node); }
					nodeList.add(node); 
				}
			}
		}

		if (!nodeList.isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));

			NodeRestraintsDialog dlg = new NodeRestraintsDialog(intFrame, nodeList.get(0));
			int retVal = dlg.showDialog();

			if (retVal == SimpleDialog.OK_OPTION)
			{
				for (int i=0; i<nodeList.size(); i++)
				{
					MeshNode node = nodeList.get(i);

					BooleanPointValues bpv = new BooleanPointValues();
					bpv.addPointValue(dlg.Rdx);
					bpv.addPointValue(dlg.Rdy);
					bpv.addPointValue(dlg.Rdz);
					bpv.addPointValue(dlg.Rrx);
					bpv.addPointValue(dlg.Rry);
					bpv.addPointValue(dlg.Rrz);
					node.setNodeValues(MeshNode.RESTRAINTS, bpv);

				}// for
				controller.getMeshModel().update();
				selected.clear();
				frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg2"));				
			}// if OK
			else
			{
				controller.unSelectAll();
				da.repaint();
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectNode");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			controller.unSelectAll();
			da.repaint();
		}
	}
	
//  ****************************************************************************
	
	/** Initializing the NodeValues at the Key "RESTRAINTS" */
	private void initNodeValues(MeshNode node)
	{
		BooleanPointValues restrVar = new BooleanPointValues();
		
		for(int i=0; i<6; i++) { restrVar.addPointValue(false); }
		
		node.setNodeValues(MeshNode.RESTRAINTS, restrVar);
	}
	
//  ****************************************************************************
	
	/** Impossible to undo - not implemented. */
	public void undo() {
	}
	
//  ****************************************************************************
	
	/** Impossible to redo - not implemented. */
	public void redo() {
	}
	
//*****************************************************************************
	
	/** Clone method. */
	public Object clone() {
		try {
			NodeRestraintsCommand cmd = (NodeRestraintsCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}
