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

import java.awt.geom.Point2D;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.GeoControlPoint;
import br.ufmg.dees.insane.model.geo.GeoQuadCurve;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.util.IPoint3d;

/** The AddQuadMouse command.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/06/2007
 * @version 26/06/2007
 */
public class AddQuadMouseCommand implements Command, Cloneable {

	private InternalInterfacePrep intFrame;
	private InsaneInterface frame;
	private PrepGeoController controller;
	private DrawingArea da;
	private int clicks = 0;
	private GeoControlPoint gcp;
	private IPoint3d p3d1, p3d2, p3d;
	private Vertex vIni, vFin;
	private GeoQuadCurve quadCurve;
	private Edge edgeCurve;
	private HalfEdgePrepModel modelHE;

//*****************************************************************************
	
	/** Constructor method. */
	public AddQuadMouseCommand(InternalInterfacePrep parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		clicks ++;
		
		Point2D po = da.getWorldPoint();
		
		if (clicks % 3 == 1) 
		{
			p3d1 = new IPoint3d(po);
    		OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
    		vIni = opMVFS.makeVertex(p3d1);
			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
			pl.setInitialPoint(da.getViewPoint(p3d1.x, p3d1.y));
			da.setMovedCommand(pl);
			da.setRepainting(true);
			controller.getModel().update();
			//da.repaint();
			frame.getStatusBar().addText("Specify the control point.");			
		}
		else if (clicks % 3 == 2) 
		{
			p3d = new IPoint3d(po);
			
			if (!controller.containsControl(p3d))
			{ 
				gcp = new GeoControlPoint(p3d); 
				controller.add(gcp);
			}
			else
			{ 
				gcp =  new GeoControlPoint(controller.getLastCtrlPoint()); 
			}
			frame.getStatusBar().addText("Control point created: ");
			PreviewQuadCommand pq = new PreviewQuadCommand(intFrame);
			pq.setInitialPoint(da.getViewPoint(p3d1.x, p3d1.y));
			pq.setCtrlPoint(da.getViewPoint(gcp.getCPCoords().x, gcp.getCPCoords().y));
			da.setMovedCommand(pq);
			da.setRepainting(true);
			controller.getModel().update();
			//da.repaint();
			frame.getStatusBar().addText("Specify final point.");
		}
		else
		{
			p3d2 = new IPoint3d(po);
			if(p3d2.getX()!=p3d1.getX() || p3d2.getY()!=p3d1.getY() || p3d2.getZ()!=p3d1.getZ() )
			{
		    	OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
		    	vFin = opMVFS.makeVertex(p3d2);
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				quadCurve = new GeoQuadCurve(p3d1, gcp, p3d2);
				
				OpEulerMEV opMEV = new OpEulerMEV(modelHE);
				edgeCurve = opMEV.makeEdge(vIni, vFin);
				edgeCurve.setShapeCurve(quadCurve);
				
				controller.compose();
				da.repaint();
				controller.getModel().update();
				
				frame.getStatusBar().addText("Specify initial point.");
				frame.addToUndo((Command)this.clone());
			} 
			else 
			{
				frame.getStatusBar().addText("Final point must be different from initial point.");
				frame.getStatusBar().addText("Specify final point.");
				clicks--;
			}
		}
	}
	
//  ****************************************************************************
	
	/** Undo method.*/
	public void undo() 
	{

	}
	
//  ****************************************************************************
	
	/** Redo method.*/
	public void redo() 
	{
	}
	
//  ****************************************************************************
	
	/** Clone method.*/
	public Object clone() {
		try 
		{
			AddQuadMouseCommand cmd = (AddQuadMouseCommand)super.clone();
			return cmd;
		}
		catch (CloneNotSupportedException e) 
		{
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
//  ****************************************************************************
}




//if (clicks % 3 == 1) 
//{
//	obj = (Object)controller.getRepresents(pView);
//	if ((obj != null) && (obj instanceof Vertex))
//	{
//		vIni = (Vertex)obj;
//		p3d1 = vIni.getCoords();
//		newPoints.add(p3d1);
//		frame.getStatusBar().addText("Initial point created at: " + p3d1.getX() + ", " + p3d1.getY());
//	}
//	else
//	{
//		p3d1 = new IPoint3d(da.getWorldPoint());
//		newPoints.add(p3d1);
//		OpEulerMVFS opMVFS = new OpEulerMVFS(this.modelHE);
//		vIni = opMVFS.makeVertex(p3d1);
//	}