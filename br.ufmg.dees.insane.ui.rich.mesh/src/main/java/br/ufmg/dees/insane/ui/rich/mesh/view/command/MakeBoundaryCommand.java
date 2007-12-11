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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/**
 * This class is used to create a new boundary for a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/12/2007
 * @version 05/12/2007
 */
public class MakeBoundaryCommand implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected;
    private ArrayList<Vertex> vertexList;
    private Boundary newBoundary;
    private MeshPrepModel meshModel;
    private DrawingArea da;
    private ResourceBundle bundle;
    
//*****************************************************************************
	
    /**
     * The default constructor.
     * @param parent The InternalInterfaceMesh.
     */
    public MakeBoundaryCommand(InternalInterfaceMesh parent) {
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
    	this.vertexList = new ArrayList<Vertex>();
    	this.meshModel = intFrame.getController().getMeshModel();
    	
    	int nBondary = meshModel.getBoundaryList().size();
    	
    	if (nBondary < 4) {
        	
    		this.selected = controller.getSelection();
        	
    		if (!selected.isEmpty()) {  
    			for (int i = 0; i < selected.size(); i++) {
    				Object obj = selected.get(i);
    				if (obj instanceof Vertex) {
    					Vertex v = (Vertex) obj;
    					vertexList.add(v);
    				}
    			}
    		}

    		if (!vertexList.isEmpty()) {
    			
    			newBoundary = new Boundary();
    			
    			String msg = "";
    			for (int i = 0; i < vertexList.size(); i++) {
    				Vertex v = vertexList.get(i);
    				newBoundary.getVertexBoundary().add(v);
    				msg += v.getId() + " | ";
    			}
    			
    			meshModel.addBoundary(newBoundary);
    			intFrame.updateMapMenuAndBar();
    			
    			frame.getStatusBar().addText(bundle.getString("cmdMakeBoundary_msg1") + msg);
    			frame.addToUndo((Command) this.clone());
    			controller.unSelectAll();
    			controller.getMeshModel().update();
    		} else {
    			String msg = bundle.getString("cmdSelect_msg18");
    			JOptionPane.showMessageDialog(null, msg,
    					bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    			controller.unSelectAll();
    			da.repaint();
    		}
    	} else {
			String msg = bundle.getString("cmdMakeBoundary_msg3");
			JOptionPane.showMessageDialog(null, msg,
					bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			
			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
    	}
    	

    }

//  ****************************************************************************	
    
    /**
	 * @return the newBoundary
	 */
	public Boundary getNewBoundary() {
		return newBoundary;
	}
	
//  ****************************************************************************

	/**
     * The undo removes the boundary that was added to the MeshModel.
     */
    public void undo() {
		meshModel.getBoundaryList().remove(newBoundary);
		intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
    }
	
//*****************************************************************************
	
    /**
     * The redo adds the boundary again.
     */
    public void redo() {
		meshModel.addBoundary(newBoundary);
		intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
    }
    
    
//  ****************************************************************************    
    
	/** {@inheritDoc} */
	public Object clone() {
        try {
        	MakeBoundaryCommand cmd = (MakeBoundaryCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}

