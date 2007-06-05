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
import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.RotateDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 04/06/2007
 */
public class RotateCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private DrawingArea da;
    private ArrayList selected;
    private PrepViewState state;
    private RotateDialog dlg;
    private ArrayList<Vertex> vertexRotated;
    private ArrayList<Vertex> vertexToRotate;

    
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public RotateCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.selected = new ArrayList();
		this.selected = controller.getSelection();
		this.vertexRotated = new ArrayList<Vertex>();
		this.vertexToRotate = new ArrayList<Vertex>();

		Vertex v1, v2;
		
		if (!selected.isEmpty())
		{
			state.getVertexViewState().setCoordsOn(true);
			da.repaint();
			
			dlg = new RotateDialog(frame);
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0 )
			{				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = (Object)selected.get(i);
					
					if (obj instanceof Edge)
					{
						Edge edge = (Edge)obj;
						v1 = edge.getVStart();
						if (!vertexToRotate.contains(v1))
							vertexToRotate.add(v1);
				    	
						v2 = edge.getVEnd();
						if (!vertexToRotate.contains(v2))
							vertexToRotate.add(v2);

					}					
				}
				this.setRotation();
				this.selected.clear();
				
				controller.compose();
				state.getVertexViewState().setCoordsOn(false);
				da.repaint();
				controller.getModel().update();
				frame.addToUndo((Command)this.clone());
			}
		}
    }
	
//  ****************************************************************************
	
	private void setRotation()
	{
    	Point p;
    	IPoint3d pIni, pNew;
    	Object obj = null;
    	Vertex v;
    	String msg = "";
    	
    	for (int i=0; i<this.vertexToRotate.size(); i++)
    	{
    		v = vertexToRotate.get(i);
    		pIni = v.getCoords();
    		pNew = this.getPointRotated(pIni);
    		
    		p = InquiryView.getPointTransformed(intFrame, pNew);
    		obj = (Object)controller.getRepresents(p);
        	if ((obj != null) && (obj instanceof Vertex))
        	{
    			msg = "The vertex " + InquiryView.getCoordsStr(v) + 
    			      " can't be rotate. Exist another at " + 
    			      InquiryView.getCoordsStr((Vertex)obj);
    			frame.getStatusBar().addText(msg);
        	}
        	else
        	{
        		v.setCoords(pNew);
        		vertexRotated.add(v);
        	}
    	}
	}
 
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointRotated(IPoint3d p3d)
    { 
		IMatrix matPt = new IMatrix(1,4);
	
        matPt.setElement(0,0,p3d.x);
        matPt.setElement(0,1,p3d.y);
        matPt.setElement(0,2,p3d.z);
        matPt.setElement(0,3,1);
 
        matPt.mul(dlg.getMatrixTransform());

        double x = matPt.getElement(0,0);
        double y = matPt.getElement(0,1);
        double z = matPt.getElement(0,2);

        return new IPoint3d(x,y,z);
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
        	RotateCommand cmd = (RotateCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
