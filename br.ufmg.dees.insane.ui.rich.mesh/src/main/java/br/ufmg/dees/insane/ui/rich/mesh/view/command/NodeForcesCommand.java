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
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeForcesDialog;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This command sets forces to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 12/09/2007
 * @version 19/09/2009
 */
public class NodeForcesCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public NodeForcesCommand(InternalInterfaceMesh parent) 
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
		
		ArrayList<Node> nodeList = new ArrayList<Node>();
		if (!selected.isEmpty())
		{
			for (int i=0; i<selected.size(); i++)
			{
				Object obj = selected.get(i);
				if (obj instanceof Node)
				{ 
					Node node = (Node)obj;
					if (node.getNodeValues(Node.DUAL_VARIABLE) == null)
						{ this.initNodeValues(node); }
					nodeList.add(node); 
				}
			}
		}

		if (!nodeList.isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));
			
			NodeForcesDialog dlg = new NodeForcesDialog(intFrame, nodeList.get(0));
			int retVal = dlg.showDialog();

			if (retVal == SimpleDialog.OK_OPTION)
			{
				for (int i=0; i<nodeList.size(); i++)
				{
					Node node = nodeList.get(i);

					DoublePointValues dpv = new DoublePointValues();
					dpv.addPointValue(dlg.Fx);
					dpv.addPointValue(dlg.Fy);
					dpv.addPointValue(dlg.Fz);
					dpv.addPointValue(dlg.Mx);
					dpv.addPointValue(dlg.My);
					dpv.addPointValue(dlg.Mz);
					node.setNodeValues(Node.DUAL_VARIABLE, dpv);

				}// for
				controller.getMeshModel().update();
				selected.clear();
				frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg4"));	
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
	
	/** Initializing the NodeValues at the Key "DUAL_VARIABLE" */
	private void initNodeValues(Node node)
	{
		DoublePointValues dualVar = new DoublePointValues();
		
		for(int i=0; i<6; i++) { dualVar.addPointValue(0.0); }
		
		node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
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
