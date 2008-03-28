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
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command draws a quadratic curve by the mouse.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 26/06/2007
 * @version 11/09/2007
 */
public class AddQuadMouseCommand implements Command, Cloneable {

	private final InternalInterfaceGeo intFrame;
	private final InsaneInterface frame;
	private final GeoPrepController controller;
	private final DrawingArea da;
	private int clicks = 0;
	private IPoint3d p3d1, p3d2, p3d, ctrl;
	private Vertex vIni, vFin, vTemp;
	private final ArrayList<Vertex> newVertex;
	private Curve quadCurve;
	private Edge edgeCurve;
	private final HalfEdgeDataStructure dataStructure;
	private Boolean removeVtemp;
	private final ResourceBundle bundle;

//*****************************************************************************
	
	/** Constructor method. */
	public AddQuadMouseCommand(InternalInterfaceGeo parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.removeVtemp = true;
        this.newVertex = new ArrayList<Vertex>();
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		Point2D po = da.getWorldPoint();
		
		clicks ++;
		
		if (clicks % 3 == 1) 
		{
			p3d1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vIni = opMVFS.makeVertex(p3d1);
    		if (opMVFS.isNewVertex()) { newVertex.add(vIni); }
			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
			pl.setInitialPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			da.setMovedCommand(pl);
			da.setRepainting(true);
			da.repaint();
			controller.getModel().update();
			
			// {"cmdQuadCurve_msg2", "Indique um ponto de controle."},
			frame.getStatusBar().addText(bundle.getString("cmdQuadCurve_msg2"));	
		}
		else if (clicks % 3 == 2) 
		{
			p3d = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vTemp = opMVFS.makeVertex(p3d);
    		controller.getModel().update();
			
    		if (opMVFS.isNewVertex())	
			{ 
    			ctrl = p3d;
    			removeVtemp = true;
			}
			else
			{ 
				ctrl =  vTemp.getCoords();
				removeVtemp = false;
			}
			PreviewQuadCommand pq = new PreviewQuadCommand(intFrame);
			pq.setInitialPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			pq.setCtrlPoint(da.getViewPoint(ctrl.getX(), ctrl.getY()));
			da.setMovedCommand(pq);
			da.setRepainting(true);
			controller.getModel().update();
			
			//{"cmdQuadCurve_msg3", "Indique o ponto final."},
			frame.getStatusBar().addText(bundle.getString("cmdQuadCurve_msg3"));
		}
		else
		{
			p3d2 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
			if(p3d2.getX()!=p3d1.getX() || p3d2.getY()!=p3d1.getY() || p3d2.getZ()!=p3d1.getZ() )
			{
		    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
		    	vFin = opMVFS.makeVertex(p3d2);
		    	if (opMVFS.isNewVertex()) { newVertex.add(vFin); }
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				quadCurve = new QuadraticCurve(p3d1, ctrl, p3d2);
				
				OpEulerME opMEV = new OpEulerME(dataStructure);
				edgeCurve = opMEV.makeEdge(vIni, vFin, quadCurve);
				
				if (opMEV.isNewEdge() == false)
				{
					// {"cmdLine_msg11", "J� existe uma curva com esses v�rtices e pontos de controle!"},
	            	String msg = bundle.getString("cmdLine_msg11");
	            	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
				
				if (removeVtemp) { controller.remove(vTemp); }
				
				controller.compose();
				controller.getModel().update();
				
				frame.addToUndo((Command)this.clone());
				frame.getStatusBar().addText(bundle.getString("cmdQuadCurve_msg1"));
			} 
			else 
			{
				// {"cmdQuadCurve_msg4", "Os pontos inicial e final devem ser diferentes."},
				frame.getStatusBar().addText(bundle.getString("cmdQuadCurve_msg4"));
				frame.getStatusBar().addText(bundle.getString("cmdQuadCurve_msg3"));
				clicks--;
			}
		}
	}
	
//  ****************************************************************************
	
	/** Undo method.*/
	public void undo() 
	{
		for (int i=0; i<newVertex.size(); i++)
		{ controller.remove(newVertex.get(i)); }
		
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Redo method.*/
	public void redo() 
	{
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		for (int i=0; i<newVertex.size(); i++)
			{ opMVFS.addVertex(newVertex.get(i)); }
		
		OpEulerME opMEV = new OpEulerME(dataStructure);
		opMEV.addEdge(edgeCurve);
		
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Clone method.*/
	@Override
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