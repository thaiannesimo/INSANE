/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GlobalAnalysisModelDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** This command transform a Planar Subdivision from a Mesh Model to a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/08/2007
 * @version 27/11/2007
 */
public class SetAttributesToMeshCommand implements Command, Cloneable {
    
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private MeshPrepController controller;
    private MeshPrepModel meshModel;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** Constructor method */
    public SetAttributesToMeshCommand(InternalInterfaceMesh parent)
    { 
        this.intFrame = parent;
    }
    
// *****************************************************************************
    
	/** The execute method */
    public void execute() {
    	this.frame = (InsaneInterface) intFrame.getOwner();
        this.da = this.intFrame.getView().getDrawingArea(); 
        this.controller = (MeshPrepController) this.intFrame.getView().getController();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        
		// Verifying if exist edges in the MeshDataStructure that represents a circle.
		ArrayList<Curve> curveList = new ArrayList<Curve>();
		LinkedList<Edge> edgeList = intFrame.getModel().getDataStructure().getEdgesList();
		for (int i = 0; i < edgeList.size(); i++) {
			Edge edge = edgeList.get(i);
			Curve curve = edge.getShapeCurve();
			if (curve != null) { curveList.add(curve); } 
		}
		
		if (!curveList.isEmpty()) {
			String msg = bundle.getString("cmdSetAttributesTo_msg5");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
	        	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		} else {
	        // Show a dialog to choose the analysis model.
	        GlobalAnalysisModelDialog dlg = new GlobalAnalysisModelDialog(frame);
	        int retVal = dlg.showDialog();
	        
	        if (retVal == 0) {
	        	// Geting the PlanarSubdivision from the MeshModel.
	        	meshModel = intFrame.getController().getMeshModel();
	        	PlanarSubdivision meshPlnSub = meshModel.getDataStructure().getPlanarSubdivision();

	        	meshModel.setGlobalAnalysisModel(dlg.getAnalysisModel());
	        	meshModel.getAnalysisModelsList().add(dlg.getAnalysisModel());
	        	meshModel.setProblemDriver("Frame");
	        	
	        	//..................................................................
	        	// Initing DOFLabels
	        	StringPointValues dofLabels = new StringPointValues();
	        	String gAnlType = dlg.getAnalysisModel();
	        	
	        	if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg1"))) // Viga
	        	{
	            	dofLabels.addPointValue("Dy");
	            	dofLabels.addPointValue("Rz");
	        	}
	        	else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg2"))) // Pórtico Plano
	        	{
	            	dofLabels.addPointValue("Dx");
	            	dofLabels.addPointValue("Dy");
	            	dofLabels.addPointValue("Rz");
	        	}
	        	else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg3"))) // Treliça Plana
	        	{
	            	dofLabels.addPointValue("Dx");
	            	dofLabels.addPointValue("Dy");
	        	}
	        	else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg4"))) // Grelha
	        	{
	            	dofLabels.addPointValue("Dy");
	            	dofLabels.addPointValue("Rx");
	            	dofLabels.addPointValue("Rz");
	        	}
	        	else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg5"))) // Pórtico Espacial
	        	{
	            	dofLabels.addPointValue("Dx");
	            	dofLabels.addPointValue("Dy");
	            	dofLabels.addPointValue("Dz");
	            	dofLabels.addPointValue("Rx");
	            	dofLabels.addPointValue("Ry");
	            	dofLabels.addPointValue("Rz");
	        	}
	        	else if (gAnlType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg6"))) // Treliça Espacial
	        	{
	            	dofLabels.addPointValue("Dx");
	            	dofLabels.addPointValue("Dy");
	            	dofLabels.addPointValue("Dz");
	        	}

	        	// Transforming each vertex in a Node.
	    		BooleanPointValues restrVar = new BooleanPointValues();
	    		for (int i = 0; i < 6; i++) { restrVar.addPointValue(false); }
	        	
	        	for (int i = 0; i < meshPlnSub.getVertexList().size(); i++) {
	        		Vertex vertex = meshPlnSub.getVertexList().get(i);
	        		vertex.setValue("DOF_LABELS", dofLabels);
	        	}

	        	
	        	//..................................................................
	        	// Setting the analysis model to each face
	        	for (int i = 0; i < meshPlnSub.getFaceList().size(); i++) {
	        		Face face = meshPlnSub.getFaceList().get(i);
	        		face.setValue("ANALYSISMODEL", meshModel.getGlobalAnalysisModel());
	        		face.setValue("CROSSSECTION", bundle.getString("dlgCrossSec_msg26")); // Nenhuma
	        	}
	        	
	        	meshModel.setHasAttributes(true);

	        	//..................................................................			
	        	// Finalizing this command.
	        	PrepViewState state = (PrepViewState) intFrame.getView().getViewState();
	        	state.getVertexVisualizable().setLabelOn(true);
	        	controller.init();
	        	controller.getMeshModel().update();
	        	
	        	InternalInterfaceMesh.getItemSelAllVertex().setText(bundle.getString("uiSelectAllNodes"));
	        	InternalInterfaceMesh.getItemSelAllEdges().setText(bundle.getString("uiSelectAllBarElem"));
	        	InternalInterfaceMesh.getItemSelAllFaces().setText(bundle.getString("uiSelectAllParElem"));
	        	intFrame.updateOwner();
	        	
	        	
	        	String msg = bundle.getString("cmdSetAttributesTo_msg1");
	        	frame.getStatusBar().setText(msg);
	        	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
	        	
	        	frame.addToUndo((Command) this.clone());
	        }
		}
    }

   
//  ****************************************************************************    
	
    /** The undo command. */
    public void undo() 
    {
    	meshModel.clearAll();
    	meshModel.setHasAttributes(false);
    	intFrame.updateOwner();
    	controller.init();
    	controller.getMeshModel().update();
    	
    	InternalInterfaceMesh.getItemSelAllVertex().setText(bundle.getString("uiSelectAllVertex"));
    	InternalInterfaceMesh.getItemSelAllEdges().setText(bundle.getString("uiSelectAllEdges"));
    	InternalInterfaceMesh.getItemSelAllFaces().setText(bundle.getString("uiSelectAllFaces"));

    	PrepViewState state = (PrepViewState)intFrame.getView().getViewState();
    	state.getVertexVisualizable().setLabelOn(false);
    	da.repaint();
    	
    	String msg = bundle.getString("cmdSetAttributesTo_msg2") + "\n" +
        bundle.getString("cmdSetAttributesTo_msg3");
    	frame.getStatusBar().setText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    }
    
//  ****************************************************************************
	
    /** The redo command. */
    public void redo() 
    {
    	meshModel.setHasAttributes(true);
    	String msg = bundle.getString("cmdSetAttributesTo_msg4");
    	frame.getStatusBar().setText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	SetAttributesToMeshCommand cmd = (SetAttributesToMeshCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//  ****************************************************************************
}

