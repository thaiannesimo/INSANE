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
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.MakeBoundaryDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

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
    private ArrayList<Vertex> vertexSelected;
    private Boundary newBoundary;
    private MeshPrepModel meshModel;
    private DrawingArea da;
    private ResourceBundle bundle;
    private Face region;
    private HalfEdgeDataStructure dataStructure;
    private PrepViewState view;
    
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
    	this.meshModel = controller.getMeshModel();
    	this.dataStructure = meshModel.getDataStructure();
    	this.selected  = new ArrayList<Object>();
    	this.vertexSelected = new ArrayList<Vertex>();
    	this.view = (PrepViewState) this.intFrame.getView().getViewState();

    	String message = "";
    	
    	int nBondary = meshModel.getBoundaryList().size();
    	
    	if (nBondary < 4) {
        	
    		this.selected = controller.getSelection();
    		        	
    		// Making a list of vertex.
    		if (!selected.isEmpty()) {  
    			for (int i = 0; i < selected.size(); i++) {
    				Object obj = selected.get(i);
    				if (obj instanceof Vertex) {
    					Vertex v = (Vertex) obj;
    					vertexSelected.add(v);
    				}
    			}
    		}
    		ArrayList<Face> selectedList = this.view.getFaceVisualizable().getSelectedList();
    		
    		// Getting the region.
    		if (!selected.isEmpty()) {  
    			for (int i = 0; i < selected.size(); i++) {
        			Object obj = selected.get(i);
        			if (obj instanceof Face) {
        				Face face = (Face) obj;
        				String faceType = (String) face.getValue("FACETYPE");
        				if (faceType.equalsIgnoreCase("AREA")) {
        					region = face;
        	    			if (!selectedList.contains(region)) {
        	        			this.view.getFaceVisualizable().getSelectedList().add(region);
        	    			}
        					i = selected.size();
        				}
        			}
    			}
    		}

    		// Making the boundary
    		if (!vertexSelected.isEmpty() && region != null) {
    			
    			newBoundary = new Boundary();
				int bStart = -1;
				int bEnd   = -1;

    			if (vertexSelected.size() == 1) {
    				
    				Vertex vSel = vertexSelected.get(0);
    				
    				MakeBoundaryDialog dlg = new MakeBoundaryDialog(frame);
    					
    				LinkedList<Vertex> vertexLoop = null;
    				int numLoop = 0;
        			for (int i = 0; i < region.getLoopList().size(); i++) {
        				Loop loop = region.getLoopList().get(i);
        				vertexLoop = new LinkedList<Vertex>();
        				vertexLoop = dataStructure.getVertexFromLoop(loop);
        				if (vertexLoop.contains(vSel)) {
        					numLoop = i;
        					i = region.getLoopList().size();
        				}
        			}
        			
					vertexLoop.add(vertexLoop.get(0));
					
    				if (dlg.getBoundaryShape() == 1) {
    	    			bStart = vertexLoop.indexOf(vSel);
    	    			bEnd   = vertexLoop.indexOf(vSel);
            			for (int i = bStart; i <= bEnd; i++) {
            				Vertex v = vertexLoop.get(i);
            				newBoundary.getVertexBoundary().add(v);
            				message += v.getId() + " | ";
            			}
    				} else {
    					if (numLoop == 0) {
            				bStart = 0;
                			bEnd   = vertexLoop.size() - 1;
                			for (int i = bStart; i <= bEnd; i++) {
                				Vertex v = vertexLoop.get(i);
                				newBoundary.getVertexBoundary().add(v);
                				message += v.getId() + " | ";
                			}
    					} else {
            				bStart = vertexLoop.size() - 1;
                			bEnd   = 0;
                			for (int i = bStart; i >= bEnd; i--) {
                				Vertex v = vertexLoop.get(i);
                				newBoundary.getVertexBoundary().add(v);
                				message += v.getId() + " | ";
                			}
    					}
    				}
    	
    			} else {
    				LinkedList<Vertex> vertexRegion = new LinkedList<Vertex>();
    				vertexRegion = dataStructure.getVertexFromLoop(region.getLoopList().get(0));
    				vertexRegion.add(vertexRegion.get(0));
    				
    				System.out.println("Vertex of region:");
    				
    				Vertex vC = ComputationalGeometry.barycentre(vertexRegion);
    				Vertex vS = vertexSelected.get(0);
    				Vertex vE = vertexSelected.get(vertexSelected.size() - 1);

    				double deter = ComputationalGeometry.crossProduct(vC, vS, vE);
    				
    				System.out.println("vS: " + vS.getId() + " vE: " + vE.getId() + " Det: " + deter);
    				

    				if (deter >= 0) {
    	    			bStart = vertexRegion.indexOf(vS);
    	    			bEnd   = vertexRegion.indexOf(vE);
    				} else {
    	    			bStart = vertexRegion.indexOf(vE);
    	    			bEnd   = vertexRegion.indexOf(vS);
    				}
        			if ((bStart != bEnd) && (bEnd == 0)) {
        				bEnd = vertexRegion.size() - 1;
        			}
        			
        			for (int i = bStart; i <= bEnd; i++) {
        				Vertex v = vertexRegion.get(i);
        				newBoundary.getVertexBoundary().add(v);
        				message += v.getId() + " | ";
        			}	
    			}

    			meshModel.addBoundary(newBoundary);
    			intFrame.updateMapMenuAndBar();

    			// Clearing the selections and update the model
        		controller.unSelectAll();
    			controller.getMeshModel().update();
    			frame.getStatusBar().addText("\n" + bundle.getString("cmdMakeBoundary_msg1") + message);
    			
    			
    			// Filling the current region.
    			ListIterator<Draw> itr = controller.getClosedFacesDraw().listIterator();
    	        while (itr.hasNext()) {
    	        	Draw draw = itr.next();
    	        	Face face = (Face) draw.getRepresents();
        			if (selectedList.contains(face)) {
        				draw.setSelected(true);	
        				controller.getSelection().add(face);
        			}
    	        }
    	        da.repaint();

    	        // Finishing the command.
    			frame.addToUndo((Command) this.clone());
    		} else {
    			String msg = bundle.getString("cmdSelect_msg28");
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


