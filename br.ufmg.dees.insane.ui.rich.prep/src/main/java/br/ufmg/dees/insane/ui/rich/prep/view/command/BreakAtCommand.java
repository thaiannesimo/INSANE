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

package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;

/**
 * This command break a frame at a especified node.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 15/05/2007
 */
public class BreakAtCommand implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private HalfEdgePrepModel modelHE;
    private Edge oldEdge, newEdge1, newEdge2;
    private Vertex newVertex;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The constructor. */
    public BreakAtCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	String msg = "";
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	if ((selected.size() == 2) && 
    			((Object)selected.get(0) instanceof Edge) &&
    			((Object)selected.get(1) instanceof Vertex))
    	{
			Edge edge = (Edge)selected.get(0);
			Vertex v = (Vertex)selected.get(1);
			this.breakAtIntersection(edge, v);
    	}
    	else
    	{
    		// {"dlgBreakAt_msg17", "Selecione a aresta a ser quebrada e um v�rtice sobre a mesma."},
    		msg = bundle.getString("dlgBreakAt_msg17");
    		frame.getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(frame, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    	}
    	controller.renumElements();
    	controller.compose();
		controller.getModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		newEdge1 = opMEV.makeEdge(eV1, vn);
		newEdge2 = opMEV.makeEdge(vn, eV2);
		
		oldEdge = edge;
		controller.remove(edge);
		controller.compose();
		frame.addToUndo((Command)this.clone());
    }    
  
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	PlanarSubdivision plnSub = modelHE.getPlanarSubdivision();
    	
    	OpEulerMEV opMEV = new OpEulerMEV(modelHE);
		if (!plnSub.getEdgeList().contains(oldEdge)) { opMEV.addEdge(oldEdge); }

		controller.remove(newEdge1);
		controller.remove(newEdge2);
		controller.remove(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	frame.nothingToUndo();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	BreakAtCommand cmd = (BreakAtCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//	****************************************************************************  
}
