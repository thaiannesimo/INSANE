/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.util.LinkedList;

import javax.swing.JTextArea;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.dialogs.TextAreaDialog;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.StatusBar;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;

/** This command lists the elements of the half-edge structure.
*
* @author Ferreira Reginaldo & Pitangueira, Roque
* @since november 2006
* @version 09/11/2007
*/
public class ListElementsCommand implements Command {
	 
	private final InternalInterfaceGeo intFrame;
	private HalfEdgeDataStructure dataStructure;
	
//  ****************************************************************************
	
	/** This command prints in the desktop's message field the list of nodes. */
	public ListElementsCommand(InternalInterfaceGeo parent)
	{
        this.intFrame = parent;
	}

//  ****************************************************************************	
	
	public void execute()
	{
		this.dataStructure = (this.intFrame.getController().getModel()).getDataStructure();
		StatusBar statusBar = ((InsaneInterface)intFrame.getOwner()).getStatusBar();
		
		statusBar.addText(this.getResume());
		JTextArea results = statusBar.getTextArea().getTextArea();

    	new TextAreaDialog(intFrame.getOwner(), true, results);
	}
	
//  ****************************************************************************	
	
	/** Returns a report about model's elements. */
    public String getResume() 
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	
    	String resume = "\n------------------------------------------------------------";
    	resume+= "\nInformation:";

    	resume += "\n Vertex: "     + plnSub.getVertexList().size();
    	resume += "\n Regions:  "   + plnSub.getFaceList().size();
    	resume += "\n Edges:  "     + plnSub.getEdgeList().size();

    	resume += "\n";
    	resume += "\n The Vertex: ";

    	Vertex v;
    	for (int i = 0; i < dataStructure.getNumberOfVertex(); i++) {
    		v = (plnSub.getVertexList().get(i));
    		resume += "\n Vertex " + v.getId() + " ( " + v.getCoords().getX()
    		+ " , " + v.getCoords().getY() + " , " + v.getCoords().getZ() + " )";
    	}


    	// ----------------------------------------------------------------------
    	// Resume Faces
    	resume += "\n";
    	resume += "\n The Regions: ";

    	Face fc;
    	HalfEdge he;
    	LinkedList<HalfEdge> heList;
    	LinkedList<Loop> loopList;

    	for (int k = 0; k < dataStructure.getNumberOfFaces(); k++) 
    	{
    		fc = (plnSub.getFaceList().get(k));
    		resume += "\n Region " + fc.getId();

    		loopList = fc.getLoopList();

    		for (int i = 0; i < loopList.size(); i++) 
    		{
    			Loop loop = loopList.get(i);
    			heList = (LinkedList<HalfEdge>) loop.getHalfEdgeList();
    			if (i == 0 ) 
    				{ resume += "\t"; } 
    			else 
    				{ resume += "\t"; } 
    			resume += loop.getId() + " [   ";
    			for (int j = 0; j < heList.size(); j++) {
    				he = heList.get(j);
    				resume += he.getId() + " (v" + he.getVertex().getId()
    				+ ")   ";
    			}
    			resume += "]\n";
    		}
    	}
    	
    	
    	// ----------------------------------------------------------------------
    	// Resume Edges
    	resume += "\n The Edges: ";

    	Edge ed;
    	Vertex vI, vF;
    	for (int j = 0; j < dataStructure.getNumberOfEdge(); j++) 
    	{
    		ed = (plnSub.getEdgeList().get(j));
    		vI = ed.getVStart();
    		vF = ed.getVEnd();
    		resume += "\n Edge " + ed.getId() + "  [ v" + vI.getId() + " ( "
    		+ vI.getCoords().getX() + " , " + vI.getCoords().getY() + " , "
    		+ vI.getCoords().getZ() + " )" + "  v" + vF.getId() + " ( "
    		+ vF.getCoords().getX() + " , " + vF.getCoords().getY() + " , "
    		+ vF.getCoords().getZ() + " ) ] ";
    	}
    	resume += "\n";

    	return resume;
    }		
	
//  ****************************************************************************
	
	public void undo() {
	}

//  ****************************************************************************
	
	public void redo() {
	}

//  ****************************************************************************	
}



