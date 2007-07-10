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

import java.awt.Point;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMFKRH;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 09/07/2007
 */
public class RemoveHoleCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private DrawingArea da;
    private HalfEdgePrepModel modelHE;
    private PrepViewState state;
    private Face face1;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public RemoveHoleCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
     	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
     	this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();

    	controller.unSelectAll();
    	
    	state.getVertexViewState().setSelectable(false);
    	state.getEdgeViewState().setSelectable(false);
    	state.getFaceViewState().setSelectable(false);
    	
    	Point p = da.getViewPoint();
    	controller.select(p);
		
	    if ((controller.getSelection().size() >= 1) && (controller.getSelection().get(0) instanceof HoleGPDraw))
		{
	    	Object obj = controller.getSelection().get(0);
	    	face1 = (Face)((HoleGPDraw)obj).getRepresents();
	    	Loop loop1 = face1.getLoopList().get(((HoleGPDraw)obj).getLoopNumber());
	    		    	
	    	// remove o furo
	    	OpEulerMFKRH opMFKRH = new OpEulerMFKRH(modelHE);
	    	opMFKRH.removeHole(face1, loop1);
	    	
	    	controller.compose();
	    	da.repaint();
	    	frame.addToUndo((Command)this.clone());
	    	
	    	// {"cmdRemoveHole_msg1", "Furo Removido "},
	    	frame.getStatusBar().addText(bundle.getString("cmdRemoveHole_msg1"));
	    	
			// {"cmdRemoveHole_msg0", "Dê um clique dentro do furo ou [ botão direito para sair]."},
			((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdRemoveHole_msg0"));
		}
		else
		{
			// {"cmdRemoveHole_msg2", "A regi�o indicada n�o representa um furo."},
        	JOptionPane.showMessageDialog(null, bundle.getString("cmdRemoveHole_msg2"),
        		bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
	    
    	state.getVertexViewState().setSelectable(true);
    	state.getEdgeViewState().setSelectable(true);
    	state.getFaceViewState().setSelectable(true);
    }
	
//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
//    	OpEulerMF opMF = new OpEulerMF(modelHE);
//    	LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
//    	heList = (LinkedList<HalfEdge>)tempLoop.getHalfEdgeList();
//    	face2 = opMF.makeFace(heList);
//    	
//    	OpEulerKFMRH opKFMRH = new OpEulerKFMRH(modelHE);
//    	opKFMRH.makeHole(face1, face2);
//    	controller.compose();
//    	da.repaint();
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {

    }

//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	RemoveHoleCommand cmd = (RemoveHoleCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
