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
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class is used to create a new boundary for a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/12/2007
 * @version 05/12/2007
 */
public class MakeBoundary2Command implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected;
    private ArrayList<Vertex> vertexSelected, vertexSorted;
    private ArrayList<Integer> vertexIndex;
    private LinkedList<Vertex> vertexRegion;
    private Boundary newBoundary;
    private MeshPrepModel meshModel;
    private DrawingArea da;
    private ResourceBundle bundle;
    private Face region;
    private HalfEdgeDataStructure dataStructure;
    
//*****************************************************************************
	
    /**
     * The default constructor.
     * @param parent The InternalInterfaceMesh.
     */
    public MakeBoundary2Command(InternalInterfaceMesh parent) {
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
    	this.vertexSorted   = new ArrayList<Vertex>();
    	this.vertexRegion   = new LinkedList<Vertex>();
		this.vertexIndex    = new ArrayList<Integer>();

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
    		
    		// Getting the region.
    		if (!selected.isEmpty()) {  
    			for (int i = 0; i < selected.size(); i++) {
        			Object obj = selected.get(i);
        			if (obj instanceof Face) {
        				region = (Face) obj;
        				i = selected.size();
        			}
    			}
    		}

    		// Making the boundary
    		if (!vertexSelected.isEmpty() && region != null) {
    			
    			newBoundary = new Boundary();
    			
				vertexRegion = dataStructure.getVerticesFace(region);
				
				
    			System.out.println("Vertex selected.");
    			for (int j=0; j<vertexSelected.size(); j++) {
    				Vertex v = vertexSelected.get(j);
    				System.out.println("v[" + j + "]: " + v.getId());
    			}
    			
    			for (int k=0; k<vertexSelected.size(); k++) {
    				Vertex v = vertexSelected.get(k);
    				if (vertexRegion.contains(v)) {
    					vertexIndex.add(vertexRegion.indexOf(v));
    					System.out.println("Index: " + vertexRegion.indexOf(v));
    				}
    			}
    			
    			this.sortIndexOfVertex(vertexIndex);
				

//				Vertex vCenter = new Vertex("", new IPoint3d(0,0,0));
//    			vertexSorted = ComputationalGeometry.polarSort(vCenter, vertexSelected);
//    			vertexSorted.add(vertexSelected.get(vertexSelected.size()-1));
//    			
//
//    			
//    			String msg = "";
//    			for (int i = 0; i < vertexSorted.size(); i++) {
//    				Vertex v = vertexSorted.get(i);
//    				newBoundary.getVertexBoundary().add(v);
//    				msg += v.getId() + " | ";
//    			}
//    			
//    			meshModel.addBoundary(newBoundary);
//    			intFrame.updateMapMenuAndBar();
//    			
//    			frame.getStatusBar().addText(bundle.getString("cmdMakeBoundary_msg1") + msg);
//    			frame.addToUndo((Command) this.clone());
//    			controller.unSelectAll();
//    			controller.getMeshModel().update();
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
        	MakeBoundary2Command cmd = (MakeBoundary2Command) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }  
	
	
//  ****************************************************************************
	
	public void sortIndexOfVertex(ArrayList<Integer> indexList) {

		int a,b;
		int temp;
		int nIndex = indexList.size();
		int sortTheNumbers = nIndex - 1;
		
		int[] array = new int[nIndex];
		for (int i = 0; i < indexList.size(); i++) {
			array[i] = indexList.get(i);
		}
		
		for (a = 0; a < sortTheNumbers; a++)
		{
			for (b = 0; b < sortTheNumbers; b++) {
				if(array[b] < array[b + 1]) {
					temp = array[b];
					array[b] = array[b + 1];
					array[b + 1] = temp;
				}
			}
		}
		
		
		for (int j = 0; j < nIndex; j++) {
			System.out.println("Index ordenate: " + array[j]);
		}
	} 	
	
    
//  ****************************************************************************
}


