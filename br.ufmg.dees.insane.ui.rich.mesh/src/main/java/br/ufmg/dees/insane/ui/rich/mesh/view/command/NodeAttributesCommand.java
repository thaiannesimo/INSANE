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
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.NodeAttributesDialog;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This command sets the restraints to selected nodes.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 12/09/2007
 */
public class NodeAttributesCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	
//*****************************************************************************
	
	/** Creates new SetNodeForcesCommand */
	public NodeAttributesCommand(InternalInterfaceMesh parent) 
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
					nodeList.add(node); 
				}
			}
		}

		if (!nodeList.isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));

			NodeAttributesDialog dlg = new NodeAttributesDialog(intFrame, nodeList);
			
			if (dlg.getOptionButton() == 0)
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
					
//					DoublePointValues dpv = new DoublePointValues();
//					dpv.addPointValue(dlg.Fx);
//					dpv.addPointValue(dlg.Fy);
//					dpv.addPointValue(dlg.Fz);
//					dpv.addPointValue(dlg.Mx);
//					dpv.addPointValue(dlg.My);
//					dpv.addPointValue(dlg.Mz);
//					node.setNodeValues(Node.DUAL_VARIABLE, dpv);
					
					DoublePointValues dpv = new DoublePointValues();
					dpv.addPointValue(dlg.Dx);
					dpv.addPointValue(dlg.Dy);
					dpv.addPointValue(dlg.Dz);
					dpv.addPointValue(dlg.Rx);
					dpv.addPointValue(dlg.Ry);
					dpv.addPointValue(dlg.Rz);
					node.setNodeValues(MeshNode.PRE_STATE_VARIABLE, dpv);
					
					
					dpv = new DoublePointValues();
					dpv.addPointValue(dlg.Msx);
					dpv.addPointValue(dlg.Msy);
					dpv.addPointValue(dlg.Msz);
					dpv.addPointValue(dlg.Msrx);
					dpv.addPointValue(dlg.Msry);
					dpv.addPointValue(dlg.Msrz);
					node.setNodeValues(MeshNode.COEFFICIENTS_A, dpv);
					
					
					dpv = new DoublePointValues();
					dpv.addPointValue(dlg.Cx);
					dpv.addPointValue(dlg.Cy);
					dpv.addPointValue(dlg.Cz);
					dpv.addPointValue(dlg.Crx);
					dpv.addPointValue(dlg.Cry);
					dpv.addPointValue(dlg.Crz);
					node.setNodeValues(MeshNode.COEFFICIENTS_B, dpv);
					
					
					dpv = new DoublePointValues();
					dpv.addPointValue(dlg.Kx);
					dpv.addPointValue(dlg.Ky);
					dpv.addPointValue(dlg.Kz);
					dpv.addPointValue(dlg.Krx);
					dpv.addPointValue(dlg.Kry);
					dpv.addPointValue(dlg.Krz);
					node.setNodeValues(MeshNode.COEFFICIENTS_C, dpv);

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
			NodeAttributesCommand cmd = (NodeAttributesCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}
