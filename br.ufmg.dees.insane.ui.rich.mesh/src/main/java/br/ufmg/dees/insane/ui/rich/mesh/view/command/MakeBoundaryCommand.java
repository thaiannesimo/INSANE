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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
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
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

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
        				Face face = (Face) obj;
        				String faceType = (String) face.getValue("FACETYPE");
        				if (faceType.equalsIgnoreCase("AREA")) {
        					region = face;
        					i = selected.size();
        				}
        			}
    			}
    		}

    		// Making the boundary
    		if (region != null) { // !vertexSelected.isEmpty() && 
    			
    			Vertex vC = new Vertex("C", (IPoint3d) region.getValue("CENTER"));
    			region.setValue("INTVERTEX", vC);
    			
    			newBoundary = new Boundary();

    			if (vertexSelected.size() == 0) {
    				this.makeBoundaryWithRegionCenter();
    			} else if (vertexSelected.size() == 1) {
    				this.makeBoundaryWithOneVertex();
    			} else if (vertexSelected.size() == 2) {
    				this.makeBoundaryBetweenVertex();
    			} else {
    				this.makeBoundaryWithVertex();
    			} // { end of else }

    			
    			// Adding the new boundary to the meshModel.
    			meshModel.addBoundary(newBoundary);
    			
    			
    			// Updating the map menu and tool bar.
    			intFrame.updateMapMenuAndBar();

    			
    			// Clearing the selections and update the model
    			for (int i = 0; i < vertexSelected.size(); i++) {
    				Vertex v = vertexSelected.get(i);
        			controller.getSelection().remove(v);
    			}
    			controller.getMeshModel().update();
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
     * Makes a boundary represented by center of the region.
     */
    private void makeBoundaryWithRegionCenter() {
    	String message = "";
    	Vertex vC = (Vertex) region.getValue("INTVERTEX");
		newBoundary.addVertex(vC);
		message += vC.getId() + " | ";
		frame.getStatusBar().addText("\n" + bundle.getString("cmdMakeBoundary_msg1") + message);
    }    
    
//  ****************************************************************************
    
    /**
     * Makes a boundary represented only by one vertex.
     */
    private void makeBoundaryWithOneVertex() {
    	String message = "";
		int bStart = -1;
		int bEnd   = -1;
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
		Loop loop = region.getLoopList().get(numLoop);
		
		if (dlg.getBoundaryShape() == 1) {
			newBoundary.addVertex(vSel);
			message += vSel.getId() + " | ";
		} else {
			vertexLoop.add(vertexLoop.get(0));
			bStart = 0;
			bEnd   = vertexLoop.size() - 1;
			for (int i = bStart; i <= bEnd; i++) {
				Vertex v = vertexLoop.get(i);
				newBoundary.addVertex(v);
				message += v.getId() + " | ";
			}
		}
		newBoundary.setEdgesBoundary(this.makeEdgesList(newBoundary, loop));
		frame.getStatusBar().addText("\n" + bundle.getString("cmdMakeBoundary_msg1") + message);
    }
    
//  ****************************************************************************
    
    /**
     * Makes a boundary with the vertices from the start to the end vertex.
     */
    private void makeBoundaryBetweenVertex() {
    	String message = "";
		int bStart = -1;
		int bEnd   = -1;
		LinkedList<Vertex> vertexRegion = new LinkedList<Vertex>();
		Loop loop = region.getLoopList().get(0);
		vertexRegion = dataStructure.getVertexFromLoop(loop);
		vertexRegion.add(vertexRegion.get(0));
		
		Vertex vC = new Vertex();
		if (region.getValues().containsKey("CENTER")) {
			IPoint3d pc = (IPoint3d) region.getValue("CENTER");
			vC.setCoords(pc);
		} else {
			IPoint3d pc = new IPoint3d(0, 0, 0);
			System.out.println("Point at 0,0,0: " + InquiryView.getCoordsStr(pc));
			vC.setCoords(pc);
		}
		Vertex vS = vertexSelected.get(0);
		Vertex vE = vertexSelected.get(vertexSelected.size() - 1);

		double deter = ComputationalGeometry.crossProductAtVectorPlane(vC, vS, vE);
		
		if (deter >= 0) {
			bStart = vertexRegion.indexOf(vS);
			bEnd   = vertexRegion.indexOf(vE);
		} else {
			bStart = vertexRegion.indexOf(vE);
			bEnd   = vertexRegion.indexOf(vS);
		}
		if ((bStart != bEnd) && (bEnd == 0)) {
			System.out.println("bEnd= " + bEnd + "  mudar para o final = " + (vertexRegion.size() - 1));
			bEnd = vertexRegion.size() - 1;
			
		}
		
		// Adding vertices to the boundary.
		System.out.println("deter " + deter + "  bStart= " + bStart + "  bEnd= " + bEnd);
		
		if (bStart < bEnd) {
			System.out.println("Caso 1: bStart < bEnd");
			for (int i = bStart; i <= bEnd; i++) {
				Vertex v = vertexRegion.get(i);
				newBoundary.addVertex(v);
				message += v.getId() + " | ";
			}
			System.out.println("");
		} else {
			System.out.println("Caso 2: bStart > bEnd");
			Vertex v = vertexRegion.get(bStart);
			message += v.getId() + " | ";
			newBoundary.addVertex(v);
			int cont = bStart;
			System.out.println("Adicionei [index " + cont + "]= " + v.getId());

			while (cont != bEnd) {
				cont++;
				v = vertexRegion.get(cont);
				System.out.println("Adicionei [index " + cont + "]= " + v.getId());
				newBoundary.addVertex(v);
				message += v.getId() + " | ";
				if (cont == vertexRegion.size() - 1) {
					cont = 0;
					System.out.println("Final. Re-iniciando [index " + cont + "].");
				}	
			}
		}
		newBoundary.setEdgesBoundary(this.makeEdgesList(newBoundary, loop));
		frame.getStatusBar().addText("\n" + bundle.getString("cmdMakeBoundary_msg1") + message);
    }
    
//  ****************************************************************************
    
    /**
     * Makes a boundary with the selected vertices.
     */
    private void makeBoundaryWithVertex() {
    	String message = "";

		// Adding vertices to the boundary.
		for (int i = 0; i <= vertexSelected.size() - 1; i++) {
			Vertex v = vertexSelected.get(i);
			newBoundary.addVertex(v);
			message += v.getId() + " | ";
		}
		Loop loop = region.getLoopList().get(0);
		newBoundary.setEdgesBoundary(this.makeEdgesList(newBoundary, loop));
		frame.getStatusBar().addText("\n" + bundle.getString("cmdMakeBoundary_msg1") + message);
    }    
  
//  ****************************************************************************
    
    /**
     * Returns a list of boundary's edges.
     * @param b The boundary.
     * @param loop The specified loop.
     * @return edgesBoundary.
     */
    private ArrayList<Edge> makeEdgesList(Boundary b, Loop loop) {
    	
    	ArrayList<Vertex> vertexList = b.getVertexBoundary();
    	LinkedList<HalfEdge> heLoop = (LinkedList<HalfEdge>) loop.getHalfEdgeList();
    
    	ArrayList<Edge> edgesBoundary = new ArrayList<Edge>();

    	for (int i = 0; i < vertexList.size() - 1; i++) {
    		Vertex v = vertexList.get(i);
   
    		for (int j = 0; j < heLoop.size(); j++) {
        		HalfEdge he = heLoop.get(j);
        		if (he.getVertex().equals(v)) {
        			edgesBoundary.add(he.getEdge());
        			j = heLoop.size();
        		}
    		}	
    	}
    	return edgesBoundary;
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

