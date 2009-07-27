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
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is used to create a new Boundary.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/12/2007
 * @version 05/12/2007
 */
public class RemoveBoundaryCommand implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected;
    private ArrayList<Boundary> boundaryList;
    private MeshPrepModel meshModel;
    private DrawingArea da;
    private ResourceBundle bundle;
    
//*****************************************************************************
	
    /**
     * The default constructor.
     * @param parent The InternalInterfaceMesh.
     */
    public RemoveBoundaryCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /** */
    public void execute() {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
    	this.controller = (MeshPrepController) this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.selected  = new ArrayList<Object>();
    	this.boundaryList  = new ArrayList<Boundary>();
    	this.meshModel = intFrame.getController().getMeshModel();
    	
    	this.selected = controller.getSelection();
    	
		if (!selected.isEmpty()) {  
			for (int i = 0; i < selected.size(); i++) {
				Object obj = selected.get(i);
				if (obj instanceof Boundary) {
					Boundary b = (Boundary) obj;
					boundaryList.add(b);
				}
			}
		}

		if (!boundaryList.isEmpty()) {

			for (int i = 0; i < boundaryList.size(); i++) {
				Boundary b = boundaryList.get(i);
				meshModel.getBoundaryList().remove(b);
			}
			
			intFrame.updateMapMenuAndBar();
			frame.getStatusBar().addText(bundle.getString("cmdMakeBoundary_msg2"));
			frame.addToUndo((Command) this.clone());
			controller.deSelectAll();
			controller.getMeshModel().update();
		} else {
			String msg = bundle.getString("cmdMakeBoundary_msg0");
			JOptionPane.showMessageDialog(null, msg,
					bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			controller.deSelectAll();
			da.repaint();
		}
    }
   
//  ****************************************************************************

	/**
     * The undo.
     */
    public void undo() {
		for (int i = 0; i < boundaryList.size(); i++) {
			Boundary b = boundaryList.get(i);
			meshModel.addBoundary(b);
		}
		intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
    }
	
//*****************************************************************************
	
    /**
     * The redo.
     */
    public void redo() {
		for (int i = 0; i < boundaryList.size(); i++) {
			Boundary b = boundaryList.get(i);
			meshModel.getBoundaryList().remove(b);
		}
		intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
    }
    
//  ****************************************************************************    
    
	/** {@inheritDoc} */
	public Object clone() {
        try {
        	RemoveBoundaryCommand cmd = (RemoveBoundaryCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
	
//  ****************************************************************************
}

