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
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMFKRH;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 17/06/2007
 */
public class RemoveHole1Command implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private DrawingArea da;
    private ArrayList<Object> selected;
    private HalfEdgePrepModel modelHE;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public RemoveHole1Command(InternalInterfacePrep parent)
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
		this.selected = new ArrayList<Object>();
		this.selected = controller.getSelection();

		Face faceMain;
		int loopNumber;
		
	    if ((selected.size() == 1) && ((Object)selected.get(0) instanceof HoleGPDraw))
		{
	    	faceMain = (Face)((HoleGPDraw)selected.get(0)).getRepresents();
	    	loopNumber = ((HoleGPDraw)selected.get(0)).getLoopNumber();
	    	Loop loop = faceMain.getLoopList().get(loopNumber);
	    	
	    	OpEulerMFKRH opMFKRH = new OpEulerMFKRH(modelHE);
	    	opMFKRH.removeHole(faceMain, loop);
	    	controller.unSelectAll();
	    	controller.compose();
	    	da.repaint();
	    	frame.getStatusBar().addText(bundle.getString("cmdRemoveHole_msg1") +
	    			"[ " + faceMain.getId() + " ]" + bundle.getString("cmdRemoveHole_msg2"));
		}
		else
		{
        	String msg = bundle.getString("dlgSelectHole");
        	JOptionPane.showMessageDialog(null, msg,
        		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}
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
	public Object clone() {
        try {
        	RemoveHole1Command cmd = (RemoveHole1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
