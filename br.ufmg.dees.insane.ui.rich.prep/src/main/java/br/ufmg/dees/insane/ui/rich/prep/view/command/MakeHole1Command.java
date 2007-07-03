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
import java.awt.Polygon;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKFMRH;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 27/06/2007
 */
public class MakeHole1Command implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    @SuppressWarnings("unused")
	private HalfEdgePrepModel modelHE;
    private DrawingArea da;
    private int clicks = 0;
    private Face face1, face2;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public MakeHole1Command(InternalInterfacePrep parent)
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

		clicks ++;
		
        int cont = 0;
		
		if (clicks == 1)
		{
			Point p = da.getViewPoint();
			controller.select(p);
			face1 = (Face)controller.getSelection().get(0);
			controller.unSelectAll();
			frame.getStatusBar().addText("Selecione a face que define o furo...");
		}
		if (clicks == 2)
		{
			Point p = da.getViewPoint();
			controller.select(p);
			face2 = (Face)controller.getSelection().get(0);
			controller.unSelectAll();

	        Polygon poly1 = (controller.getAreaDraw(face1)).getFacePolygons().get(0);
	        Polygon poly2 = (controller.getAreaDraw(face2)).getFacePolygons().get(0);
	        
	        for (int i=0; i<poly2.npoints; i++)
	        {
	        	if (poly1.contains(poly2.xpoints[i], poly2.ypoints[i])) { cont++; }
	        }
     
	    	if (cont == poly2.npoints)
	    	{
	    		OpEulerKFMRH opKFMRH = new OpEulerKFMRH(this.modelHE);
	    		opKFMRH.makeHole(face1, face2);
	    		controller.compose();
	    		da.repaint();
	    		controller.unSelectAll();
	    		frame.getStatusBar().addText(bundle.getString("cmdMakeHole_msg1") + face1.getId());
	    		
	    		frame.getStatusBar().addText("Selecione a face principal...");
	    	}
	    	else
	    	{
	    		controller.unSelectAll();
	    		String msg = bundle.getString("cmdMakeHole_msg2") + 
	    		"[ " + face2.getId() + " ]" + bundle.getString("cmdMakeHole_msg3") +
	    		"[ " + face1.getId() + " ]";
	    		frame.getStatusBar().addText(msg);
	        	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
	    	}
	    	clicks = 0;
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
        	MakeHole1Command cmd = (MakeHole1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
