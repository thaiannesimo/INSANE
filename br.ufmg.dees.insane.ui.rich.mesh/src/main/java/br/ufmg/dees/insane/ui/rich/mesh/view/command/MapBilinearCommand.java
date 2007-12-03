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

import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.model.prep.mesh.mapping.RegionBilinear;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;

/**
 * This command is use to define a boundary for a Bilinear Mapping (Stage 1).
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/11/2007
 * @version 03/11/2007
 */
public class MapBilinearCommand implements Command, Cloneable {
    
    private InternalInterfaceMesh intFrame;
    private MeshPrepController controller;
    private DrawingArea da;
    private Face face;
    private PrepViewState state;
    private InsaneInterface frame;
    private ResourceBundle bundle;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. 
     * @param parent The internalInterfaceMesh
     */
    public MapBilinearCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute() {
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (MeshPrepController) this.intFrame.getView().getController();
    	this.state = (PrepViewState) this.intFrame.getView().getViewState();

    	if ((controller.getSelection().size() == 1) && (controller.getSelection().get(0) instanceof Face))
    	{
    		face = (Face) controller.getSelection().get(0);
    		
    		RegionBilinear regionBilinear = new RegionBilinear();
    		regionBilinear.setFaceMap(face);
    			
        	state.getVertexVisualizable().setSelectable(true);
        	state.getEdgeVisualizable().setSelectable(false);
        	state.getFaceVisualizable().setSelectable(false);

        	Boundary b1 = this.makeNewBoundary(1);
        	if (b1 != null) {
            	regionBilinear.addBoundary(b1);
//            	Boundary b2 = this.makeNewBoundary(2);
            	
//            	if (b2 != null) {
//            		regionBilinear.addBoundary(b2);
//            		Boundary b3 = this.makeNewBoundary(3);
//                	
//            		if (b3 != null) {
//                		regionBilinear.addBoundary(b3);
//                		Boundary b4 = this.makeNewBoundary(4);
//                		
//                		if (b4 != null) {
//                			regionBilinear.addBoundary(b4);
//                		}
//                	}
//            	}
        	}
    	} else {
    		// {"cmdMakeHole_msg6", "The selected object is not a face."},
    		String msg = bundle.getString("cmdMakeHole_msg6");
    		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    		
        	state.getVertexVisualizable().setSelectable(true);
        	state.getEdgeVisualizable().setSelectable(true);
        	state.getFaceVisualizable().setSelectable(true);
        	
            CancelCommand cmd = new CancelCommand(intFrame);
            cmd.execute();
    	}
    	
    	state.getVertexVisualizable().setSelectable(true);
    	state.getEdgeVisualizable().setSelectable(true);
    	state.getFaceVisualizable().setSelectable(true);

    }
	
//  ****************************************************************************

	/**
	 * This method creates a new boundary with the selected vertex.
	 * @param n The number of the current boundary.
	 * @return The new boundary.
	 */
	private Boundary makeNewBoundary(int n) {
    	
		MakeBoundaryCommand cmd = new MakeBoundaryCommand(intFrame);
    	frame.getStatusBar().addText("Select vertex for the boundary [ " + n + "]");
    	intFrame.getView().getDrawingArea().setClickedCommand(new SelectObjsCommand(intFrame));
    	intFrame.getView().getDrawingArea().setRightClickedCommand(cmd);
        controller.unSelectAll();
        da.repaint();
    	return cmd.getNewBoundary();
	}
	
//  ****************************************************************************
	
	 /** The [undo] command - Not implemented yet. */
    public void undo() {

    }
    
//*****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo() {

    }

//  ****************************************************************************    

    /** {@inheritDoc} */
	public Object clone() {
        try {
        	MapBilinearCommand cmd = (MapBilinearCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
