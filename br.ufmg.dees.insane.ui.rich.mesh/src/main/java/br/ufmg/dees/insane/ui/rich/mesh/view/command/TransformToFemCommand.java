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

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshViewState;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.GlobalAnalysisModelDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command transform a Planar Subdivision from a Mesh Model to a FemModel.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 22/08/2007
 * @version 22/08/2007
 * 
 */
public class TransformToFemCommand implements Command, Cloneable {
    
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private FemModel femModel;
    private ResourceBundle bundle;
    
//*****************************************************************************
	
    /** Constructor method */
    public TransformToFemCommand(InternalInterfaceMesh parent)
    { 
        this.intFrame = parent;
    }
    
//*****************************************************************************
    
	/** Calc the distance between tuo points */
    
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.da = this.intFrame.getView().getDrawingArea(); 
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        
        // Show a dialog to choose the analysis model.
        GlobalAnalysisModelDialog dlg = new GlobalAnalysisModelDialog(frame);
        int retVal = dlg.showDialog();
        
        if (retVal == 0)
        {
        	// Geting the PlanarSubdivision from the MeshModel.
        	MeshPrepModel meshModel = intFrame.getController().getMeshModel();
        	PlanarSubdivision meshPlnSub = meshModel.getDataStructure().getPlanarSubdivision();

        	// Making a FemModel
        	femModel = new FemModel();
        	femModel.setGlobalAnalysisModel(dlg.getAnalysisModel());
        	femModel.add(dlg.getAnalysisModel());
        	
        	// Transforming each Vertex in a Node.
        	for (int i=0; i<meshPlnSub.getVertexList().size(); i++)
        	{
        		Vertex v = meshPlnSub.getVertexList().get(i);
        		Node no = new Node();
        		no.setPoint(v.getCoords());
        		no.setLabel(v.getId());
        		femModel.add(no);
        	}

        	// Transforming each Edge in an Element.
        	for (int i=0; i<meshPlnSub.getEdgeList().size(); i++)
        	{
        		Edge edge = meshPlnSub.getEdgeList().get(i);
        		Element elem = new FrameElement();
        		IPoint3d p1 = edge.getVStart().getCoords();
        		IPoint3d p2 = edge.getVEnd().getCoords();
        		elem.addNode(femModel.getNode(p1.x, p1.y, p1.z));
        		elem.addNode(femModel.getNode(p2.x, p2.y, p2.z));
        		elem.setAnalysisModel(femModel.getGlobalAnalysisModel());
        		femModel.add(elem);
        	}

        	// Setting the FemModel to the view/controller.
        	//intFrame.setFemModel(femModel);
        	intFrame.getController().getMeshModel().setFemModel(femModel);
        	
        	// Adding observer and updating the model
        	femModel.addObserver(intFrame);
        	try {
				femModel.update();
			} catch (Exception e) {
				e.printStackTrace();
			}

        	// Finalizing this command.
        	MeshViewState state = (MeshViewState)intFrame.getView().getViewState();
        	state.getVertexViewState().setLabelOn(true);
        	da.repaint();
        	
        	InternalInterfaceMesh.itemSelAllVertex.setText(bundle.getString("uiSelectAllNodes"));
        	InternalInterfaceMesh.itemSelAllEdges.setText(bundle.getString("uiSelectAllBarElem"));
        	InternalInterfaceMesh.itemSelAllFaces.setText(bundle.getString("uiSelectAllParElem"));
        	intFrame.updateOwner();

        	String msg = bundle.getString("cmdTransfTo_msg1") + "\n" +
        	             bundle.getString("cmdTransfTo_msg2");
        	frame.getStatusBar().setText(msg);
        	JOptionPane.showMessageDialog(null, msg,
            		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
        	
        	frame.addToUndo((Command)this.clone());
        }
    }

   
//  ****************************************************************************    
	
    /** The undo command. */
    public void undo() 
    {
    	femModel.clearAll();
    	femModel.deleteObservers();
    	
    	intFrame.getController().getMeshModel().setFemModel(null);
    	intFrame.updateOwner();
    	intFrame.getController().compose();
    	InternalInterfaceMesh.itemSelAllVertex.setText(bundle.getString("uiSelectAllVertex"));
    	InternalInterfaceMesh.itemSelAllEdges.setText(bundle.getString("uiSelectAllEdges"));
    	InternalInterfaceMesh.itemSelAllFaces.setText(bundle.getString("uiSelectAllFaces"));

    	MeshViewState state = (MeshViewState)intFrame.getView().getViewState();
    	state.getVertexViewState().setLabelOn(false);
    	da.repaint();
    	
    	String msg = bundle.getString("cmdTransfTo_msg3") + "\n" +
        bundle.getString("cmdTransfTo_msg4");
    	frame.getStatusBar().setText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    }
    
//  ****************************************************************************
	
    /** The redo command. */
    public void redo() 
    {
    	String msg = bundle.getString("cmdTransfTo_msg5");
    	frame.getStatusBar().setText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	TransformToFemCommand cmd = (TransformToFemCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//  ****************************************************************************
}

