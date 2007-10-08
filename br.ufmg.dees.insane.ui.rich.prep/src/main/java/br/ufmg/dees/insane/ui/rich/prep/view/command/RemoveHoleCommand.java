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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMFKRH;
import br.ufmg.dees.insane.model.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 03/10/2007
 */
public class RemoveHoleCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private DrawingArea da;
    private HalfEdgeDataStructure dataStructure;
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
     	this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();

    	controller.unSelectAll();
    	
    	state.getVertexVisualizable().setSelectable(false);
    	state.getEdgeVisualizable().setSelectable(false);
    	state.getFaceVisualizable().setSelectable(false);
    	
    	Point p = da.getViewPoint();
    	controller.select(p);
		
	    if ((controller.getSelection().size() >= 1) && (controller.getSelection().get(0) instanceof HoleGPDraw))
		{
	    	Object obj = controller.getSelection().get(0);
	    	HoleGPDraw hole = (HoleGPDraw)obj;
	    	
	    	face1 = (Face)hole.getRepresents();
	    	
	    	LinkedList<Loop> loopList = face1.getLoopList();
	    	Loop loop1 = loopList.get(hole.getLoopNumber());
    	
	    	// remove o furo
	    	OpEulerMFKRH opMFKRH = new OpEulerMFKRH(dataStructure);
	    	opMFKRH.removeHole(face1, loop1);
	    	
	    	controller.getModel().update();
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
	    
    	state.getVertexVisualizable().setSelectable(true);
    	state.getEdgeVisualizable().setSelectable(true);
    	state.getFaceVisualizable().setSelectable(true);
    }
	
//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    }

//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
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
