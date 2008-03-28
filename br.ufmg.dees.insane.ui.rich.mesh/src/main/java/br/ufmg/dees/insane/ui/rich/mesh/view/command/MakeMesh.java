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
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is used to create a new boundary for a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/12/2007
 * @version 05/12/2007
 */
public class MakeMesh implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected;
    private Boundary newBoundary;
    private ArrayList<Boundary> boundaryList;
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
    public MakeMesh(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
	
//*****************************************************************************
	
    /** */
    @SuppressWarnings("unchecked")
	public void execute() {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
    	this.controller = (MeshPrepController) this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.meshModel = controller.getMeshModel();
    	this.dataStructure = meshModel.getDataStructure();
    	this.selected  = new ArrayList<Object>();
    	this.region = null;
    	
    	int nBondary = meshModel.getBoundaryList().size();
    	
    	if (nBondary == 0) {
        	
    		this.selected = controller.getSelection();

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
    		
    		if (region != null) {
    			
        		ArrayList<Vertex> cornerVertex = (ArrayList<Vertex>) region.getValue("CORNER_VERTEX");
        		if (cornerVertex != null) {
            		
        			ArrayList<String> incidence = (ArrayList<String>) region.getValue("INCIDENCE");
            		if (incidence.size() >= 6) {

            			boundaryList = new ArrayList<Boundary>(); 
            			for (int i = 0; i < cornerVertex.size(); i++) {
            				Vertex v1 = cornerVertex.get(i);
            				Vertex v2 = null;
            				if (i == cornerVertex.size() - 1) {
                				v2 = cornerVertex.get(0);
            				} else {
                				v2 = cornerVertex.get(i + 1);
            				}
            				if (v1 != v2) {
                				System.out.println("Criando boundary entre V" + v1.getId() + " e V" + v2.getId());
                				newBoundary = new Boundary();
                				this.makeBoundaryBetweenVertex(v1, v2);
                    			boundaryList.add(newBoundary);
                    			meshModel.addBoundary(newBoundary);
            				}
            			}

            			controller.getMeshModel().update();
            			frame.addToUndo((Command) this.clone());

            			// Making the mapping
            			this.apllyMapping();
            		
            		} else { // end of >> if (incidence.size() >= 6)
            			String msg = bundle.getString("cmdSelect_msg34");
            			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
            			controller.deSelectAll();
            			da.repaint();
            		}
            		
        		} else { // end of >> if (cornerVertex != null)
        			String msg = bundle.getString("cmdMakeRegion_msg9");
        			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
        			controller.deSelectAll();
        			da.repaint();
        		}
        		
    		} else { // end of >> if (region != null)
    			String msg = bundle.getString("cmdSelect_msg34");
    			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    			controller.deSelectAll();
    			da.repaint();
    		}

    	} else {
			this.apllyMapping();
    	}
    }
    
//  ****************************************************************************
    
    /**
     * Applies the mapping.
     */
    private void apllyMapping() {
		if (meshModel.getBoundaryList().size() == 3) {
	    	MappingCommand cmd = new MappingCommand(intFrame, 2);
	    	cmd.execute();
		} else if (meshModel.getBoundaryList().size() == 4) {
	    	MappingCommand cmd = new MappingCommand(intFrame, 3);
	    	cmd.execute();
		} else {
			String msg = bundle.getString("cmdSelect_msg28");
			JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		
			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
		}
    }
    
//  ****************************************************************************
    
    /**
     * Makes a boundary with the vertices from the start to the end vertex.
     * @param vS The first vertex
     * @param vE The last vertex
     */
    private void makeBoundaryBetweenVertex(Vertex vS, Vertex vE) {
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
		meshModel.getBoundaryList().clear();
		controller.deSelectAll();
		da.repaint();
		intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
    }
	
//*****************************************************************************
	
    /**
     * The redo adds the boundary again.
     */
    public void redo() {
    }
    
    
//  ****************************************************************************    
    
	/** {@inheritDoc} */
	public Object clone() {
        try {
        	MakeMesh cmd = (MakeMesh) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }  
 	
//  ****************************************************************************
}

