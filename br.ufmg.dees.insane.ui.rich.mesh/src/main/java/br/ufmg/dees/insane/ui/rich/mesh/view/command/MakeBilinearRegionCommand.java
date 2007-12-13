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
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Bilinear;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToLagranQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToSerenQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.model.prep.mesh.mapping.MapElement;
import br.ufmg.dees.insane.model.prep.mesh.mapping.RegionBilinear;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.MappingDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This command is use to define a boundary for a Bilinear Mapping (Stage 1).
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/11/2007
 * @version 03/11/2007
 */
public class MakeBilinearRegionCommand implements Command, Cloneable {
    
    private InternalInterfaceMesh intFrame;
    private MeshPrepController controller;
    private DrawingArea da;
    private Face faceMap;
    private LinkedList<Vertex> vertexFace;
    private InsaneInterface frame;
    private ResourceBundle bundle;
    private MeshPrepModel meshModel;
    private boolean mappingKey1, mappingKey2;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Boundary> originalBoundaryList;
    private ArrayList<Vertex> newVertexList;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. 
     * @param parent The internalInterfaceMesh
     */
    public MakeBilinearRegionCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute() {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (MeshPrepController) this.intFrame.getView().getController();
    	this.meshModel = controller.getMeshModel();
    	this.dataStructure = meshModel.getDataStructure();
    	this.originalBoundaryList = new ArrayList<Boundary>(4);
    	this.newVertexList = new ArrayList<Vertex>();
    	
    	//......................................................................
    	
    	// Verifying if a closed region was selected. 
		if (!controller.getSelection().isEmpty()) {  
			for (int i = 0; i < controller.getSelection().size(); i++) {
    			Object obj = controller.getSelection().get(i);
    			if (obj instanceof Face) {
    				Face face = (Face) obj;
    				String faceType = (String) face.getValue("FACETYPE");
    				if (faceType.equalsIgnoreCase("AREA")) {
    					faceMap = face;
    					i = controller.getSelection().size();
    				}
    			}
			}
		}

    	if (faceMap != null) {
    		vertexFace   = meshModel.getDataStructure().getVerticesFace(faceMap);

    		int nVertexInFace  = 0;

    		// Verifying if the selected face contains the boundaries. 
        	this.mappingKey1 = true;
    		for (int i = 0; i < meshModel.getBoundaryList().size(); i++) {
    			int nVertexOutFace = 0;
    			
    			ArrayList<Vertex> vertexBoundary = new ArrayList<Vertex>();
    			Boundary boundary = meshModel.getBoundaryList().get(i);
    			originalBoundaryList.add(boundary);
    			vertexBoundary = boundary.getVertexBoundary();
    			
    			for (int j = 0; j < vertexBoundary.size(); j++) {
    				String vBoundaryId = vertexBoundary.get(j).getId();

    				if (searchVertexInFace(vBoundaryId)) {
    					nVertexInFace++;
    				} else {
    					nVertexOutFace++;
    					mappingKey1 = false;
    				}
    			}
    			if (nVertexOutFace > 0) {
            		String msg = bundle.getString("cmdMakeBoundary_msg4") 
            		             + (i + 1) + bundle.getString("cmdMakeBoundary_msg5");
            		frame.getStatusBar().addText(msg);
            		JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
            		
        			SelectClearCommand cmd = new SelectClearCommand(intFrame);
        			cmd.execute();
    			}
    		}
    
    		//..................................................................
    		
    		// Verifying each boundary's division.
    		if (mappingKey1) {
        		int nPointsB1 = originalBoundaryList.get(0).getNumberofPoints();
        		int nPointsB2 = originalBoundaryList.get(1).getNumberofPoints();
        		int nPointsB3 = originalBoundaryList.get(2).getNumberofPoints();
        		int nPointsB4 = originalBoundaryList.get(3).getNumberofPoints();
        		if ((nPointsB1 == nPointsB3) && (nPointsB2 == nPointsB4)) {
        			this.mappingKey2 = true;
        		} else {
        			this.mappingKey2 = false;
        			String msg = bundle.getString("cmdMakeBoundary_msg6")
        	   		    + "\n" + bundle.getString("cmdMakeBoundary_msg7") + "\n"
        	   			+ "\n" + bundle.getString("cmdMakeBoundary_msg8")   + "1 = " + nPointsB1 + bundle.getString("cmdMakeBoundary_msg9")
        	   			+ "    " + bundle.getString("cmdMakeBoundary_msg8") + "3 = " + nPointsB3 + bundle.getString("cmdMakeBoundary_msg9")
        	   			
        	   			+ "\n" + bundle.getString("cmdMakeBoundary_msg8")   + "2 = " + nPointsB2 + bundle.getString("cmdMakeBoundary_msg9")
        	   			+ "    " + bundle.getString("cmdMakeBoundary_msg8") + "4 = " + nPointsB4 + bundle.getString("cmdMakeBoundary_msg9");
            		frame.getStatusBar().addText(msg);
                	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
                	
                	SelectClearCommand cmd = new SelectClearCommand(intFrame);
        			cmd.execute();
        		}
    		}


    		//..................................................................
	        
    		// Show a dialog to choose the analysis model.
    		MappingDialog dlg = new MappingDialog(frame);
	        int retVal = dlg.showDialog();

    		if (mappingKey1 && mappingKey2 && retVal == SimpleDialog.OK_OPTION) {
    			
    			// Making the region with the model's boundary list.
    			RegionBilinear region = new RegionBilinear();
        		region.setFaceMap(faceMap);
        		region.setBilinearBoundary(meshModel.getBoundaryList());
        		region.setFirstPoint(meshModel.getBoundaryList().get(0).getPoints().get(0));
        		region.setCenterPoint(ComputationalGeometry.barycentre(vertexFace).getCoords());
        		
        		// Making the mapping.
        		Bilinear mapBilinear = null;
        		int nppe = dlg.getPointsByElement();
        		
        		if ((nppe == 4) || (nppe == 8)) {
            		mapBilinear = new BilinearToSerenQ(nppe, region);
        		} else if (nppe == 9) {
            		mapBilinear = new BilinearToLagranQ(nppe, region);
        		}

        		// Making new vertex from the map points.
        		OpEulerMV opMV = new OpEulerMV(this.dataStructure);
        		for (int i = 0; i < mapBilinear.getMapPoints().size(); i++) {
        			IPoint3d p3d = mapBilinear.getMapPoints().get(i);
        			Vertex v = opMV.makeVertex(p3d);
        			if (opMV.isNewVertex()) {
        				newVertexList.add(v);
        			}
        		}
        		
        		// Making a face for each map element.
        		for (int i = 0; i < mapBilinear.getElements().size(); i++) {
        			MapElement mapEl = mapBilinear.getElements().get(i);
        			this.makeNewFace(mapEl);
        		}
        		

        		// Clearing the model's boundary list.
        		meshModel.getBoundaryList().clear();
        		intFrame.updateMapMenuAndBar();
        		

        		// Finishing the command
        		dataStructure.removeFaceList(faceMap);
        		controller.getMeshModel().update();
        		controller.renumElements();
        		
        		String msg = bundle.getString("cmdMakeRegion_msg3");
        		frame.getStatusBar().addText(msg);
    			frame.addToUndo((Command) this.clone());
    			
    			SelectClearCommand cmd = new SelectClearCommand(intFrame);
    			cmd.execute();
    		}
    	} else {
    		// {"cmdMakeHole_msg6", "The selected object is not a face."},
    		String msg = bundle.getString("cmdMakeHole_msg6");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);

			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
    	}
    }

//  ****************************************************************************
    
	
	/**
	 * This method verifies if a vertex is in the face.
	 * @param id The id of the vertex search.
	 * @return True/False.
	 */
	private Boolean searchVertexInFace(String id) {
		for (int i = 0; i < vertexFace.size(); i++) {
			if (id.equals((vertexFace.get(i)).getId())) {
				return true;
			}
		}
		return false;
    }	
	
//  ****************************************************************************
	
	/**
	 * @param mapEl The map element.
	 */
	private void makeNewFace(MapElement mapEl) {
		int ini, end;
		
		OpEulerME opME = new OpEulerME(this.dataStructure);
		OpEulerMF opMF = new OpEulerMF(this.dataStructure);

		ArrayList<Edge> edgesList   =  new ArrayList<Edge>();
		
		ArrayList<IPoint3d> pBoundary = mapEl.getCcwBoundaryPoints();
		for (int i = 0; i < pBoundary.size(); i++) { 
			
			if (i != pBoundary.size() - 1) {
				ini = i; end = i + 1;
			} else {
				ini = i; end = 0;
			}
			Vertex v1 = this.dataStructure.getVertex(pBoundary.get(ini));
			Vertex v2 = this.dataStructure.getVertex(pBoundary.get(end));
			
			edgesList.add(opME.makeEdge(v1, v2));
		}

		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = FaceTools.getHalfEdgesToFace(edgesList);
		
		Face newFace = opMF.makeFace(heList);
		newFace.setValue("FACETYPE", "AREA");
	}
	

//  ****************************************************************************
	
	 /** The undo command. */
    public void undo() {

    	ArrayList<Face> selectedList = intFrame.getView().getViewState().getFaceVisualizable().getSelectedList();
    	selectedList.add(faceMap);
    
    	for (int i = 0; i < newVertexList.size(); i++) { 
    		controller.remove(newVertexList.get(i)); 
    	}
    	
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		opMF.addFace(faceMap);
    	meshModel.setBoundaryList(originalBoundaryList);
    	intFrame.updateMapMenuAndBar();
		controller.getMeshModel().update();
		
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

    }
    
//*****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo() {

    	
    }

//  ****************************************************************************    

    /** {@inheritDoc} */
	public Object clone() {
        try {
        	MakeBilinearRegionCommand cmd = (MakeBilinearRegionCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
