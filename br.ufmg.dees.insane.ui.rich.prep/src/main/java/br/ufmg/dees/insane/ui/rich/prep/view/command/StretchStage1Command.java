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

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/** This command is the first stage to the stretch command.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 26/07/200
 * @version 27/07/2007
 */
public class StretchStage1Command implements Command , Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private PrepGeoController controller;
    private int clicks = 0;
    private IPoint3d p3d1;
    private PrepViewState state;
    private ResourceBundle bundle;
	private ArrayList<IPoint3d> originalCoords;
	private Object obj;
	
//  ****************************************************************************
	
    /** This constructor receives an Internal frame */
    public StretchStage1Command(InternalInterfacePrep parent)
    {
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.state = (PrepViewState)intFrame.getView().getViewState();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    } 

//  ****************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute()
    {
		clicks++;

    	if (clicks == 1)
    	{
            this.originalCoords = new ArrayList<IPoint3d>();
			p3d1 = new IPoint3d(da.getWorldPoint());
			Point p = da.getViewPoint();
			controller.select(p);

			da.setShape(new Rectangle2D.Double(p.x - 10, p.y - 10, 20, 20));
			da.repaint();
			
			if (!controller.getSelection().isEmpty())
			{	
				obj = controller.getSelection().get(0);

				if ( (obj instanceof Vertex) || (obj instanceof Edge) )
				{
					IPoint3d base;
					if (obj instanceof Vertex)
					{
						base = p3d1;
						Vertex v = (Vertex)obj;
			    		originalCoords.add(v.getCoords());
					}
					else
					{
						Edge edge = (Edge)obj;
			    		Vertex v1 = edge.getVStart();
			    		Vertex v2 = edge.getVEnd();
			    		originalCoords.add(v1.getCoords());
			    		originalCoords.add(v2.getCoords());
			    		base = p3d1;
			    		if (edge.getShapeCurve() instanceof Arc)
			    		{
			    			Arc arcCurve = (Arc)edge.getShapeCurve();
			    			originalCoords.add(arcCurve.getCenter());
			    			base = arcCurve.getCenter();
			    		}
			    		if (edge.getShapeCurve() instanceof Circle)
			    		{
			    			Circle circle = (Circle)edge.getShapeCurve();
			    			originalCoords.add(circle.getCenter());
			    			base = circle.getCenter();
			    		}
					}
					
					frame.getStatusBar().addText(bundle.getString("cmdStretch_msg1"));
					StretchStage2Command cmd = new StretchStage2Command(intFrame);
					cmd.setBasePoint(base);

					da.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
					da.setMovedCommand(cmd);
					da.setRepainting(true);
				}
				else
					{ this.alertMessage(); }
			}
			else
				{ this.alertMessage(); }
    	}
    	else
    	{	
			frame.getStatusBar().addText(bundle.getString("cmdStretch_msg0"));
        	state.getVertexViewState().setCoordsOn(false);
    		da.setMovedCommand(null);
			da.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    		da.repaint();
			controller.unSelectAll();
    		clicks = 0;
			controller.getModel().update();
        	frame.addToUndo((Command)this.clone());
    	}
    }
    
//  ****************************************************************************
    
    /** Prints at the text area an alert message. */
    private void alertMessage()
    {
		Toolkit.getDefaultToolkit().beep();
		frame.getStatusBar().addText(bundle.getString("cmdStretch_msg0"));
		controller.unSelectAll();
		clicks = 0;
    }    
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo()
    {
    	if (obj instanceof Vertex)
    	{
    		Vertex v = (Vertex)obj;
    	    v.setCoords(originalCoords.get(0));			
    	}
    	
    	if (obj instanceof Edge)  
    	{
    		Edge edge = (Edge)obj;
    		Vertex v1 = edge.getVStart();
    		v1.setCoords(originalCoords.get(0));
    		
    		Vertex v2 = edge.getVEnd();
    		v2.setCoords(originalCoords.get(1));
    		
    		if (edge.getShapeCurve() instanceof Arc)
    		{
    			IPoint3d pc = originalCoords.get(2);
    			IPoint3d pax = new IPoint3d(pc.x + 5.0, pc.y, pc.z);
    			Curve newCurve = new Arc(pc, v1.getCoords(), v2.getCoords(), pax);
    			edge.setShapeCurve(newCurve);
    		}
    		if (edge.getShapeCurve() instanceof Circle)
        	{
    			IPoint3d pc = originalCoords.get(2);
    			Curve newCurve = new Circle(pc, v1.getCoords());
    			edge.setShapeCurve(newCurve);
        	}
    		
    	}
		controller.getModel().update();
    }
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
    
    /** Clone this command. */
	public Object clone() {
        try {
        	StretchStage1Command cmd = (StretchStage1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }    
//  **************************************************************************** 	 
}

