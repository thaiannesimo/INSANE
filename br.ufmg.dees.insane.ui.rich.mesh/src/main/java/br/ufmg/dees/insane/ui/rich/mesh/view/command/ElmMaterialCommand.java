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
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ElmMaterialDialog;

/**
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since April 2004
 */
public class ElmMaterialCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private MeshPrepController controller;
	private DrawingArea da;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
	private FemModel fmodel;
	
//*****************************************************************************
	
	/** Creates new SetElmMaterialCommand */
	public ElmMaterialCommand(InternalInterfaceMesh parent) 
	{
		this.frame = (InsaneInterface)intFrame.getOwner();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.da = this.intFrame.getView().getDrawingArea();
		this.controller = (MeshPrepController)this.intFrame.getController();
		this.selected = controller.getSelection();
		this.fmodel = intFrame.getController().getMeshModel().getFemModel();
	}
	
//*****************************************************************************
	
	/** Execute method. */
	public void execute()
	{
		
		ArrayList<Element> elemList = new ArrayList<Element>();
		if (!selected.isEmpty())
		{
			for (int i=0; i<selected.size(); i++)
			{
				Object obj = selected.get(i);
				if (obj instanceof Node)
				{ 
					Element elem = (Element)obj;
					elemList.add(elem); 
				}
			}
		}
		
		if (!elemList.isEmpty())
		{
			frame.getStatusBar().addText(bundle.getString("cmdNodalAttributes_msg1"));

			ElmMaterialDialog dlg = new ElmMaterialDialog(intFrame);
			int retVal = dlg.showDialog();

			if (retVal == SimpleDialog.OK_OPTION)
			{
				for (int i=0; i<elemList.size(); i++)
				{
					Element elem = elemList.get(i);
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
		
		
		
		

//        ElmMaterialDialog dlg = new ElmMaterialDialog(parent);
//        int retVal = dlg.showDialog();
//        if (retVal == TabbedDialog.OK_OPTION){
//			
//			ListIterator elements = elms.listIterator();
//			while(elements.hasNext()) {
//				Element elm = (Element)elements.next();
//				
//				if (elm.getMaterial() != null) {
//					
//					if (!dlg.matLabel.equals(elm.getMaterial().getLabel()))
//						changed = true;
//					
//				} else {
//					changed = true;
//				}
//				
//				//Setting Material
//				elm.setMaterial(fmodel.getMaterial(dlg.matLabel));
//				
//			}
//			
//		}
//		
//		//parent.addToUndo((Command)this.clone());
//		controller.unSelectAll();
//		controller.compose();
//		da.repaint();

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
			ElmMaterialCommand cmd = (ElmMaterialCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//*****************************************************************************
}
