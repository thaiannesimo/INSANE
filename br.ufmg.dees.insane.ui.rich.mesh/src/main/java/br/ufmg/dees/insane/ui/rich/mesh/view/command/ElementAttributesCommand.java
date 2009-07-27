/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.ElementAttributesDialog;

/** This command sets attributes to elements.
 * @author Ferreira, Reginaldo, & Pitangueira, Roque
 * @since 27/11/2007
 * @version 27/11/2007
 */
public class ElementAttributesCommand implements Command, Cloneable {
	
	private InternalInterfaceMesh intFrame;
	private InsaneInterface frame;
	private ArrayList<Object> selected;
	private ResourceBundle bundle;
    private ArrayList<Face> facesSelected;
    private MeshPrepModel meshModel;
	
//*****************************************************************************
	
	/** 
	 * Creates new SetNodeForcesCommand.
	 * @param parent the current InternalInterfaceMesh
	 */
	public ElementAttributesCommand(InternalInterfaceMesh parent) {
		this.intFrame = parent;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() {
		this.frame = (InsaneInterface) intFrame.getOwner();
		this.meshModel = intFrame.getController().getMeshModel();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.selected = intFrame.getController().getSelection();
        this.facesSelected = new ArrayList<Face>();

		if (!meshModel.getSectionsList().isEmpty()) {
			
			if (!selected.isEmpty()) {
				for (int i = 0; i < selected.size(); i++) {
					Object obj = selected.get(i);
					if (obj instanceof Face) { facesSelected.add((Face) obj); }
				}
			}
			if (!facesSelected.isEmpty()) { 
				
				if (!intFrame.getModel().getSectionsList().isEmpty()) {
					
					ElementAttributesDialog dlg = new ElementAttributesDialog(intFrame, facesSelected);
		
					if (dlg.getOptionButton() == 0) {
						//selected.clear();
			        	//intFrame.getView().getController().deSelectAll();
			        	//intFrame.getView().getDrawingArea().repaint();
						frame.getStatusBar().addText(bundle.getString("cmdElemAttributes_msg3"));
					} else {
						//selected.clear();
			        	//intFrame.getView().getController().deSelectAll();
			        	//intFrame.getView().getDrawingArea().repaint();
			        	frame.getStatusBar().addText(bundle.getString("cmdCancel_msg2"));
					}
				} else {
		        	String msg = bundle.getString("dlgMaterial_msg13");
					frame.getStatusBar().addText(msg);
		        	JOptionPane.showMessageDialog(null, msg,
		            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
				}
			} else {
	        	String msg = bundle.getString("dlgSelectMsg");
	        	JOptionPane.showMessageDialog(null, msg,
	            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			}
		} else {
        	intFrame.getView().getController().deSelectAll();
        	intFrame.getView().getDrawingArea().repaint();
        	String msg = bundle.getString("cmdElemAttributes_msg9");
			frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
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
	
//  ****************************************************************************
	
	/** {@inheritDoc} */
	public Object clone() {
		try {
			ElementAttributesCommand cmd = (ElementAttributesCommand) super.clone();
			return cmd;
		} catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
	
//  ****************************************************************************
}
