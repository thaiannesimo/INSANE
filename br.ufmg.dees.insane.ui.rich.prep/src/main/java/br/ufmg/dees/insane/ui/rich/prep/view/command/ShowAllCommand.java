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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ListIterator;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/** This command turns to true the state of visibility of all faces, edges and vertex.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 16/03/2007
 * @version 15/05/2007
 */
public class ShowAllCommand implements Command {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private HalfEdgePrepModel modelHE;
    private PrepGeoController controller;
   
// *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public ShowAllCommand(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    }
    
//*****************************************************************************
	
	/** The execute method. */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        
        // Show all Faces
        Face face;
		ListIterator itrf = modelHE.getPlanarSubdivision().getFaceList().listIterator();
		while (itrf.hasNext())
		{
			face = (Face)itrf.next();
			face.getState().setVisibility(true);
		}
        
        // Show all Edges
        Edge edge;
		ListIterator itre = modelHE.getPlanarSubdivision().getEdgeList().listIterator();
		while (itre.hasNext())
		{
			edge = (Edge)itre.next();
			edge.getState().setVisibility(true);
		}
		
		// Show all Vertex
		Vertex vert;
		ListIterator itrv = modelHE.getPlanarSubdivision().getVertexList().listIterator();
		while (itrv.hasNext())
		{
			vert = (Vertex)itrv.next();
			vert.getState().setVisibility(true);
		}
		
		controller.getModel().update();
		da.repaint();
		frame.getStatusBar().addText("\nAll elements are visible.");   		
	}
	
//*****************************************************************************
	
	/** Impossible to redo - Not implemented */
    public void redo() {
    }
    
//*****************************************************************************
	
	/** Impossible to undo - Not implemented */
    public void undo() {
    }
     
//  **************************************************************************** 	
}
