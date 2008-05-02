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
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Bilinear;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToLagranQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToLagranT;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToSerenQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.BilinearToSerenT;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Lofting;
import br.ufmg.dees.insane.model.prep.mesh.mapping.LoftingToLagranQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.LoftingToLagranT;
import br.ufmg.dees.insane.model.prep.mesh.mapping.LoftingToSerenQ;
import br.ufmg.dees.insane.model.prep.mesh.mapping.LoftingToSerenT;
import br.ufmg.dees.insane.model.prep.mesh.mapping.MapElement;
import br.ufmg.dees.insane.model.prep.mesh.mapping.RegionBilinear;
import br.ufmg.dees.insane.model.prep.mesh.mapping.RegionLofting;
import br.ufmg.dees.insane.model.prep.mesh.mapping.RegionTrilinear;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Trilinear;
import br.ufmg.dees.insane.model.prep.mesh.mapping.TrilinearToLagran;
import br.ufmg.dees.insane.model.prep.mesh.mapping.TrilinearToSeren;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.MappingDialog;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.MappingTriLinearDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command applies a type of mapping at a region.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/11/2007
 * @version 14/12/2007
 */
public class MappingCommand implements Command, Cloneable {
    
    private InternalInterfaceMesh intFrame;
    private MeshPrepController controller;
    private Face faceMap;
    private LinkedList<Vertex> vertexFace;
    private InsaneInterface frame;
    private ResourceBundle bundle;
    private MeshPrepModel meshModel;
    private boolean mappingKey1, mappingKey2;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Boundary> originalBoundaryList;
    private ArrayList<Vertex> newVertexList;
    private ArrayList<Edge> newEdgeList;
    private ArrayList<Face> newFaceList, facesRemoved;
    private MappingDialog mapLofBilDialog;
    private MappingTriLinearDialog mapTriLinearDialog;
    private int mappingType;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. 
     * @param parent The internalInterfaceMesh.
     * @param type The mapping type (1 = Lofting, 2 = Trilinear, 3 = Bilinear). 
     */
    public MappingCommand(InternalInterfaceMesh parent, int type) {
        this.intFrame = parent;
        this.mappingType = type;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute() {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
    	this.controller = (MeshPrepController) this.intFrame.getView().getController();
    	this.meshModel = controller.getMeshModel();
    	this.dataStructure = meshModel.getDataStructure();
    	this.originalBoundaryList = new ArrayList<Boundary>(4);
    	this.newVertexList = new ArrayList<Vertex>();
    	this.newEdgeList = new ArrayList<Edge>();
    	this.newFaceList = new ArrayList<Face>();
    	this.facesRemoved = new ArrayList<Face>();
    	this.faceMap = null;
	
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

		//......................................................................
		
		
    	if (faceMap != null) {
    		vertexFace   = meshModel.getDataStructure().getVerticesFace(faceMap);
    		
    		Vertex vC = new Vertex("C", (IPoint3d) faceMap.getValue("CENTER"));
    		vertexFace.add(vC);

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
    
    		
    		// Verifying if the division of all boundaries is consistent.
    		if ((mappingKey1) && (meshModel.getBoundaryList().size() >= 2)) {
    			
	        	if (mappingType == 1) {
	        		mappingKey2 = this.verifyLoftingBoundary();
	        	} else if (mappingType == 2) {
	        		mappingKey2 = this.verifyTrilinearBoundary();
	        	} else {
	        		mappingKey2 = this.verifyBilinearBoundary();
	        	}
    		}

    		
    		// Opening a dialog to choose the type of element.
    		if (mappingKey1 && mappingKey2) {
    			
    			Boolean mappingKey3 = false;
	        	
    			if (mappingType == 1 || mappingType == 3) {
	        		mapLofBilDialog = new MappingDialog(frame, mappingType);
	        		if (mapLofBilDialog.getOptionButton() == 0) {
	        			mappingKey3 = true;
	        		}
	        	} else {
	        		mapTriLinearDialog = new MappingTriLinearDialog(frame);
	        		if (mapTriLinearDialog.getOptionButton() == 0) {
	        			mappingKey3 = true;
	        		}
	        	}
    			
    	        if (mappingKey3) {
    	        	
    	        	if (mappingType == 1) {
    	        		this.makeLoftingMapping();
    	        	} else if (mappingType == 2) {
    	        		this.makeTrilinearMapping();
    	        	} else {
    	        		this.makeBilinearMapping();
    	        	}

    	    		// Finishing the command
    	    		frame.addToUndo((Command) this.clone());
    	    		
    	    		SelectClearCommand cmd = new SelectClearCommand(intFrame);
    	    		cmd.execute();
    	        }
    		} else {
        		String msg = bundle.getString("cmdSelect_msg28");
        		frame.getStatusBar().addText(msg);
            	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    		}
    	} else {
    		String msg = bundle.getString("cmdSelect_msg32");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);

			SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
    	}
    }
	
//  ****************************************************************************
    
	/**
	 * Makes the Lofting mapping.
	 */
    private void makeLoftingMapping() {

		RegionLofting region = new RegionLofting();
		region.setFaceMap(faceMap);
		region.setBoundaryList(meshModel.getBoundaryList());
		region.setFirstPoint(meshModel.getBoundaryList().get(0).getPoints().get(0));
		region.setCenterPoint((IPoint3d) faceMap.getValue("CENTER"));
		
		Lofting mapLofting = null;
		int nppe = mapLofBilDialog.getPointsByElement();
		int net  = mapLofBilDialog.getTranversePoints();
		String shape = mapLofBilDialog.getElemShape();
		int nBpts = region.getBoundary1().getNumberOfPoints();

		if ((nppe == 4) || (nppe == 8)) {
    		mapLofting = new LoftingToSerenQ(nppe, net, region);
		} else if (nppe == 9) {
    		mapLofting = new LoftingToLagranQ(nppe, net, region);
		} else if ((nppe == 3) || (nppe == 6)) {
			mapLofting = new LoftingToSerenT(nppe, net, false, region);
		}  else if (nppe == 10) {
			mapLofting = new LoftingToLagranT(nppe, net, false, region);
		}

		// Making new vertex from the map points.
		OpEulerMV opMV = new OpEulerMV(this.dataStructure);
		for (int i = 0; i < mapLofting.getMapPoints().size(); i++) {
			IPoint3d p3d = mapLofting.getMapPoints().get(i);
			Vertex v = opMV.makeVertex(p3d);
			if (opMV.isNewVertex()) {
				newVertexList.add(v);
			}
		}
		
		// Making a face for each map element.
		for (int i = 0; i < mapLofting.getMapElements().size(); i++) {
			MapElement mapEl = mapLofting.getMapElements().get(i);
			this.makeNewFace(mapEl, shape);
		}
		
		
		// Verifying the framed elements not used by the boundaries.
		if (meshModel.getCombinedElemType().equalsIgnoreCase("COMB")) {
			ArrayList<Edge> edgesNotUsed = region.getEdgesNotUsed();
			for (int i = 0; i < edgesNotUsed.size(); i++) {
				Edge edge = edgesNotUsed.get(i);
				
				ArrayList<Face> facesWithEdge = new ArrayList<Face>();
				facesWithEdge = dataStructure.getFacesWithTheEdge(edge);
				
				for (int j = 0; j < facesWithEdge.size(); j++) {
					Face face = facesWithEdge.get(j);
					String faceType = (String) face.getValue("FACETYPE");
					if (faceType.equalsIgnoreCase("L2")) {
						facesRemoved.add(face);
					}
				}
			}
			
			for (int i = 0; i < facesRemoved.size(); i++) {
				dataStructure.removeFaceList(facesRemoved.get(i));
			}
		}
		
		
		// Update the model e the drawing area.
		this.updateView();
		
		// Verifying if the element choice is correct.
		if ((nBpts - 1) % (mapLofBilDialog.getPointsBySide() - 1)  != 0) {
	   		String msg = bundle.getString("cmdMakeBoundary_msg12") 
	   					+ mapLofBilDialog.getElemShape() + bundle.getString("cmdMakeBoundary_msg13");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}

		
		String msg = bundle.getString("cmdMakeRegion_msg1") + mapLofBilDialog.getElemShape();
		frame.getStatusBar().addText(msg);
    }
    
//  ****************************************************************************
    
	/**
	 * Makes the Trilinear mapping.
	 */
    private void makeTrilinearMapping() {
    	// Making the region and applying mapping
		RegionTrilinear region = new RegionTrilinear();
		region.setFaceMap(faceMap);
		region.setBoundaryList(meshModel.getBoundaryList());
		region.setFirstPoint(meshModel.getBoundaryList().get(0).getPoints().get(0));
		region.setCenterPoint((IPoint3d) faceMap.getValue("CENTER"));
		
		Trilinear mapTrilinear = null;
		int nppe = mapTriLinearDialog.getPointsByElement();
		String shape = mapTriLinearDialog.getElemShape();
		int nBpts = region.getBoundary1().getNumberOfPoints();
		
		if ((nppe == 3) || (nppe == 6)) {
			mapTrilinear = new TrilinearToSeren(nppe, region);
		}  else if (nppe == 10) {
			mapTrilinear = new TrilinearToLagran(nppe, region);
		}

		// Making new vertex from the map points.
		OpEulerMV opMV = new OpEulerMV(this.dataStructure);
		for (int i = 0; i < mapTrilinear.getMapPoints().size(); i++) {
			IPoint3d p3d = mapTrilinear.getMapPoints().get(i);
			Vertex v = opMV.makeVertex(p3d);
			if (opMV.isNewVertex()) {
				newVertexList.add(v);
			}
		}
		
		// Making a face for each map element.
		for (int i = 0; i < mapTrilinear.getMapElements().size(); i++) {
			MapElement mapEl = mapTrilinear.getMapElements().get(i);
			this.makeNewFace(mapEl, shape);
		}
		
		// Update the model e the drawing area.
		this.updateView();
		
		// Verifying if the element choice is correct.
		if ((nBpts - 1) % (mapTriLinearDialog.getPointsBySide() - 1)  != 0) {
	   		String msg = bundle.getString("cmdMakeBoundary_msg12") 
	   					+ mapTriLinearDialog.getElemShape() + bundle.getString("cmdMakeBoundary_msg13");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
		
		String msg = bundle.getString("cmdMakeRegion_msg2") + mapTriLinearDialog.getElemShape();
		frame.getStatusBar().addText(msg);
    }    
    	
//  ****************************************************************************
    
	/**
	 * Makes the Bilinear mapping.
	 */
    private void makeBilinearMapping() {
		
    	// Making the region and applying mapping
		RegionBilinear region = new RegionBilinear();
		region.setFaceMap(faceMap);
		region.setBoundaryList(meshModel.getBoundaryList());
		region.setFirstPoint(meshModel.getBoundaryList().get(0).getPoints().get(0));
		region.setCenterPoint((IPoint3d) faceMap.getValue("CENTER"));
		
		Bilinear mapBilinear = null;
		int nppe = mapLofBilDialog.getPointsByElement();
		String shape = mapLofBilDialog.getElemShape();
		int nB13pts = region.getBoundary1().getNumberOfPoints();
		int nB24pts = region.getBoundary2().getNumberOfPoints();
		
		if ((nppe == 4) || (nppe == 8)) {
    		mapBilinear = new BilinearToSerenQ(nppe, region);
		} else if (nppe == 9) {
    		mapBilinear = new BilinearToLagranQ(nppe, region);
		} else if ((nppe == 3) || (nppe == 6)) {
			mapBilinear = new BilinearToSerenT(nppe, false, region);
		}  else if (nppe == 10) {
			mapBilinear = new BilinearToLagranT(nppe, false, region);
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
		for (int i = 0; i < mapBilinear.getMapElements().size(); i++) {
			MapElement mapEl = mapBilinear.getMapElements().get(i);
			this.makeNewFace(mapEl, shape);
		}
		
		// Update the model e the drawing area.
		this.updateView();
		
		// Verifying if the element choice is correct.
		if (((nB13pts - 1) % (mapLofBilDialog.getPointsBySide() - 1)  != 0) 
		 || ((nB24pts - 1) % (mapLofBilDialog.getPointsBySide() - 1)  != 0)) {
	   		String msg = bundle.getString("cmdMakeBoundary_msg12") 
	   					+ mapLofBilDialog.getElemShape() + bundle.getString("cmdMakeBoundary_msg13");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
		
		String msg = bundle.getString("cmdMakeRegion_msg3") + mapLofBilDialog.getElemShape();
		frame.getStatusBar().addText(msg);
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
	 * @return key Indicates if the boundaries division are consistent.
	 */
	private Boolean verifyLoftingBoundary() {
		
		Boolean key = false;
		Boundary b0 = originalBoundaryList.get(0);
		Boundary b1 = originalBoundaryList.get(1);
		
		int nPointsB0 = b0.getNumberOfPoints();
		int nPointsB1 = b1.getNumberOfPoints();
		
		if (nPointsB0 == nPointsB1) {
			key = true;
		} else if (nPointsB0 == 1 && nPointsB1 > 1) {
			Vertex v0 = b0.getVertexBoundary().get(0);
			b0.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB1; i++) {
				b0.addAuxiliarVertex(v0);
			}
			key = true;
		} else if (nPointsB1 == 1  && nPointsB0 > 1) {
			Vertex v0 = b1.getVertexBoundary().get(0); 
			b1.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB0; i++) {
				b1.addAuxiliarVertex(v0);
			}
			key = true;
		} else {
			String msg = bundle.getString("cmdMakeBoundary_msg6")
	   		    + "\n" + bundle.getString("cmdMakeBoundary_msg10") + "\n"
	   			+ "\n" + bundle.getString("cmdMakeBoundary_msg8")   + "1 = " + nPointsB0 + bundle.getString("cmdMakeBoundary_msg9")
	   			+ "    " + bundle.getString("cmdMakeBoundary_msg8") + "2 = " + nPointsB1 + bundle.getString("cmdMakeBoundary_msg9");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
        	
        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
			
			key = false;
		}
		
		return key;
	}	
	
//  ****************************************************************************
	
	/**
	 * @return key Indicates if the boundaries division are consistent.
	 */
	private Boolean verifyBilinearBoundary() {
		
		Boolean key = false;
		
		Boundary b1 = originalBoundaryList.get(0);
		Boundary b2 = originalBoundaryList.get(1);
		Boundary b3 = originalBoundaryList.get(2);
		Boundary b4 = originalBoundaryList.get(3);
		
		int nPointsB1 = b1.getNumberOfPoints();
		int nPointsB2 = b2.getNumberOfPoints();
		int nPointsB3 = b3.getNumberOfPoints();
		int nPointsB4 = b4.getNumberOfPoints();
		
		if ((nPointsB1 == nPointsB3) && (nPointsB2 == nPointsB4)) {
			key = true;
		} else if (nPointsB1 == 1 && nPointsB3 > 1) {
			Vertex v0 = b1.getVertexBoundary().get(0);
			b1.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB3; i++) {
				b1.addAuxiliarVertex(v0);
			}
			key = true;	
		} else if (nPointsB3 == 1 && nPointsB1 > 1) {
			Vertex v0 = b3.getVertexBoundary().get(0);
			b3.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB1; i++) {
				b3.addAuxiliarVertex(v0);
			}
			key = true;	
		} else if (nPointsB2 == 1 && nPointsB4 > 1) {
			Vertex v0 = b2.getVertexBoundary().get(0);
			b2.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB4; i++) {
				b2.addAuxiliarVertex(v0);
			}
			key = true;
		} else if (nPointsB4 == 1 && nPointsB2 > 1) {
			Vertex v0 = b4.getVertexBoundary().get(0);
			b4.getAuxiliarVertex().clear();
			for (int i = 0; i < nPointsB2; i++) {
				b4.addAuxiliarVertex(v0);
			}
			key = true;				
		} else {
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
			
			key = false;
		}
		
		return key;
	}
	
	
//  ****************************************************************************
	
	/**
	 * @return key Indicates if the boundaries division are consistent.
	 */
	private Boolean verifyTrilinearBoundary() {
		
		Boolean key = false;
		
		int nPointsB1 = originalBoundaryList.get(0).getNumberOfPoints();
		int nPointsB2 = originalBoundaryList.get(1).getNumberOfPoints();
		int nPointsB3 = originalBoundaryList.get(2).getNumberOfPoints();
		if ((nPointsB1 == nPointsB2) && (nPointsB1 == nPointsB3)) {
			key = true;
		} else {
			String msg = bundle.getString("cmdMakeBoundary_msg6")
	   		    + "\n" + bundle.getString("cmdMakeBoundary_msg11") + "\n"
	   			+ "\n" + bundle.getString("cmdMakeBoundary_msg8")   + "1 = " + nPointsB1 + bundle.getString("cmdMakeBoundary_msg9")
	   			+ "    " + bundle.getString("cmdMakeBoundary_msg8") + "2 = " + nPointsB2 + bundle.getString("cmdMakeBoundary_msg9")
	   			+ "    " + bundle.getString("cmdMakeBoundary_msg8") + "3 = " + nPointsB3 + bundle.getString("cmdMakeBoundary_msg9");
    		frame.getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(frame, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
        	
        	SelectClearCommand cmd = new SelectClearCommand(intFrame);
			cmd.execute();
			
			key = false;
		}
		
		return key;
	}
	
//  ****************************************************************************
	
	/**
	 * @param mapEl The map element.
	 * @param shape The string that represents the shape of the element
	 */
	private void makeNewFace(MapElement mapEl, String shape) {
		int ini, end;
		
		OpEulerME opME = new OpEulerME(this.dataStructure);
		OpEulerMF opMF = new OpEulerMF(this.dataStructure);

		ArrayList<Vertex> vertexFace = new ArrayList<Vertex>();
		ArrayList<Edge> edgesList = new ArrayList<Edge>();

		//......................................................................
		// Making the boundary points and the edges.
		ArrayList<IPoint3d> pBoundary = mapEl.getCcwBoundaryPoints();
		for (int i = 0; i < pBoundary.size(); i++) { 
			if (i != pBoundary.size() - 1) {
				ini = i; end = i + 1;
			} else {
				ini = i; end = 0;
			}
			Vertex v1 = this.dataStructure.getVertex(pBoundary.get(ini));
			if (!vertexFace.contains(v1)) {
				vertexFace.add(v1);
			}
			Vertex v2 = this.dataStructure.getVertex(pBoundary.get(end));
			if (!vertexFace.contains(v2)) {
				vertexFace.add(v2);
			}
			Edge newEdge = opME.makeEdge(v1, v2);
			edgesList.add(newEdge);
			
			if (!newEdgeList.contains(newEdge)) {
				newEdgeList.add(newEdge);
			}
		}

		//......................................................................
		// Making the list of internal points.
		ArrayList<String> internalVertex = new ArrayList<String>();
		ArrayList<IPoint3d> pInternal = mapEl.getInternalPoints();
		if (!pInternal.isEmpty()) {
			for (int i = 0; i < pInternal.size(); i++) { 
				Vertex vIn = this.dataStructure.getVertex(pInternal.get(i));
				internalVertex.add(vIn.getId());
				if (!vertexFace.contains(vIn)) {
					vertexFace.add(vIn);
				}
			}
		}

		//......................................................................
		// Making the incidence list.
		
		ArrayList<String> incidence = new ArrayList<String>();
		int nv = vertexFace.size();
		
		// T6 or Q8
		if ((nv == 6) || (nv == 8)) {
			for (int i = 1; i < nv; i++) { 
				incidence.add(vertexFace.get(i).getId());
			}
			incidence.add(vertexFace.get(0).getId());
			
		// Q9
		// Position >>   0    1    2    3    4    5    6    7  |  8
		// Example  >>  v1   v2   v3   v4   v5   v6   v7   v8  | v9 
		} else if (nv == 9) {
			for (int i = 1; i < nv - 1; i++) { 
				incidence.add(vertexFace.get(i).getId());
			}
			incidence.add(vertexFace.get(0).getId());
			incidence.add(vertexFace.get(8).getId());			
			
		// T10
		// Position >>   0    1    2    3    4    5    6    7    8  |   9
		// Example  >>  v1   v2   v3   v4   v5   v6   v7   v8   v9  | v10 
		} else if (nv == 10) {
			for (int i = 2; i < nv - 1; i++) { 
				incidence.add(vertexFace.get(i).getId());
			}
			incidence.add(vertexFace.get(0).getId());
			incidence.add(vertexFace.get(1).getId());
			incidence.add(vertexFace.get(9).getId());
			
		// T3 or Q4
		} else {
			for (int i = 0; i < vertexFace.size(); i++) { 
				incidence.add(vertexFace.get(i).getId());
			}
		}

		//......................................................................
		// Making the face.
		
		LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
		heList = FaceTools.getHalfEdgesToFace(edgesList);
		Face newFace = opMF.makeFace(heList);
		Vertex vC = ComputationalGeometry.barycentre(dataStructure.getVerticesFace(newFace));
		newFace.setValue("CENTER", vC.getCoords());
		newFace.setValue("FACETYPE", "AREA");
		newFace.setValue("SHAPE",  shape);
		newFace.setValue("INCIDENCE", incidence);
		if (!internalVertex.isEmpty()) {
			newFace.setValue("INTVERTEX", internalVertex);
		} else {
			newFace.setValue("INTVERTEX", null);
		}
		newFace.setValue("ANALYSISMODEL", null);
		newFace.setValue("CROSSSECTION", null);
		newFace.setValue("CORNER_VERTEX", null);
		
		/* Just for remember >> the list of face's keys		
			newFace.setValue("CENTER", IPoint3d);
			newFace.setValue("FACETYPE",  "AREA");
			newFace.setValue("SHAPE",  null);
			newFace.setValue("INCIDENCE", incidence = ArrayList<String>);
			newFace.setValue("INTVERTEX", internalVertex = ArrayList<String>);
			newFace.setValue("ANALYSISMODEL", null);
			newFace.setValue("CROSSSECTION", null);
		*/

		newFaceList.add(newFace);
	}
	
// *****************************************************************************
    
    /**
     * Updates the drawing area and the model.
     */
    private void updateView() {
		meshModel.getBoundaryList().clear();
		intFrame.updateMapMenuAndBar();
		
		controller.remove(faceMap);
		controller.getMeshModel().update();
    }
    
//  ****************************************************************************
	
	 /** The undo command. */
    public void undo() {

    	controller.getSelection().add(faceMap);
    	
    	for (int i = 0; i < newFaceList.size(); i++) { 
    		dataStructure.removeFaceList(newFaceList.get(i));
    	}
    	
    	for (int j = 0; j < newEdgeList.size(); j++) { 
    		dataStructure.removeEdgeList(newEdgeList.get(j));
    	}
    	
    	for (int k = 0; k < newVertexList.size(); k++) { 
    		dataStructure.removeVertexList(newVertexList.get(k));
    	}
    	

    	if (!facesRemoved.isEmpty()) {
        	for (int m = 0; m < facesRemoved.size(); m++) { 
        		dataStructure.addFaceInPSList(facesRemoved.get(m));
        	}
    	}
    	
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		opMF.addFace(faceMap);
		
		
		for (int n = 0; n < originalBoundaryList.size(); n++) {
			Boundary b = originalBoundaryList.get(n);
			b.getAuxiliarVertex().clear();
		}
		
    	meshModel.setBoundaryList(originalBoundaryList);
    	intFrame.updateMapMenuAndBar();
    	
    	controller.renumerate(faceMap);
		controller.getMeshModel().update();
		
    }
       
//*****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo() {

    	
    }

//  ****************************************************************************    

    /** {@inheritDoc} */
	public Object clone() {
        try {
        	MappingCommand cmd = (MappingCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
