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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.FramedElmAttributesDialog;

/**
 * This class is a command to set attributes to the framed elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 20/02/2008
 * @version 20/02/2008
 */
public class FramedElemAttrCommand implements Command {

	private InternalInterfaceMesh	intFrame;
	private ResourceBundle			bundle;
	private int 					attrType;
	private MeshPrepController 		controller;
	private ArrayList<Face> 		facesSelected, elementList;

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent the InternalInterfaceMesh
	 * @param type The number to indicate the type of the attribute
	 */
	public FramedElemAttrCommand(InternalInterfaceMesh parent, int type) {
		this.intFrame = parent;
		this.attrType = type;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void execute() {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.controller = (MeshPrepController) this.intFrame.getController();
		this.facesSelected = new ArrayList<Face>();
		this.elementList   = new ArrayList<Face>();
		
		ArrayList<Object> selected = controller.getSelection();
		
		// Getting the selection
		if (!selected.isEmpty()) {
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Face) { facesSelected.add((Face) obj); }
			}
		}
		
		
		// Filtering the framed elements
		for (int i = 0; i < facesSelected.size(); i++) {
			Face face = facesSelected.get(i);						
			String faceType = (String) face.getValue("FACETYPE");
			
			if ((faceType.equalsIgnoreCase("L2")) 
			 || (faceType.equalsIgnoreCase("L3"))  
			 || (faceType.equalsIgnoreCase("L4"))) {
				elementList.add(face);
			}
		}
		
		
		// Opening the dialog to set attributes
		if (!elementList.isEmpty()) { 
			FramedElmAttributesDialog dlg = new FramedElmAttributesDialog(intFrame, elementList);
			dlg.getTabbedPane().setSelectedIndex(attrType);
			dlg.setVisible(true);
			//this.applyValues(dlg);
		} else {
        	String msg = bundle.getString("dlgSelectFramedEl");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			
        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
		}
	}
	
// ****************************************************************************
	
//	/**
//	 * Applies the values defined at dialog.
//	 * @param dlg The FramedElmAttributesDialog
//	 */
//	private void applyValues(FramedElmAttributesDialog dlg) {
//		for (int i = 0; i < elementList.size(); i++) {
//			Face face = elementList.get(i);
//			
//			DoublePointValues dpvTemp = new DoublePointValues();
//			dpvTemp.addPointValue(dlg.getTs());
//			dpvTemp.addPointValue(dlg.getTn());
//			dpvTemp.addPointValue(dlg.getTi());
//			face.setValue("ThermalLoad", dpvTemp);
//		}
//	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void undo() {
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void redo() {
	}

// ****************************************************************************
}
