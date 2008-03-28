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
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** The AddCubicMouse command.
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/06/2007
 * @version 11/09/2007
 */
public class AddCubicMouseCommand implements Command, Cloneable {

	private final InternalInterfaceGeo intFrame;
	private final InsaneInterface frame;
	private final GeoPrepController controller;
	private final DrawingArea da;
	private int clicks = 0;
	private IPoint3d p3d1, p3d2, p3dc1, p3dc2, ctrl1, ctrl2;
	private Vertex vIni, vFin, vTemp1, vTemp2;
	private final ArrayList<Vertex> newVertex;
	private CubicCurve cubicCurve;
	private Edge edgeCurve;
	private final HalfEdgeDataStructure dataStructure;
	private Boolean removeVtemp1, removeVtemp2;
	private final ResourceBundle bundle;
	
//  ****************************************************************************
	
	/** Constructor method. */
	public AddCubicMouseCommand(InternalInterfaceGeo parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.removeVtemp1 = true;
        this.removeVtemp2 = true;
        this.newVertex = new ArrayList<Vertex>();
	}
	
//  ****************************************************************************
	
	/** Execute command. */
	public void execute() {
		
		Point2D po = da.getWorldPoint();
		
		clicks ++;
		
		if (clicks % 4 == 1)
		{
			p3d1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vIni = opMVFS.makeVertex(p3d1);
    		if (opMVFS.isNewVertex()) { newVertex.add(vIni); }
			PreviewLineCommand pl = new PreviewLineCommand(intFrame);
			pl.setInitialPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			da.setMovedCommand(pl);
			da.setRepainting(true);
			controller.getModel().update();
			
			// {"cmdCubicCurve_msg2", "Indique o primeiro ponto de controle."},
			frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg2"));
		}
		else if (clicks % 4 == 2)
		{
			p3dc1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vTemp1 = opMVFS.makeVertex(p3dc1);
    		controller.getModel().update();
			
    		if (opMVFS.isNewVertex())	
			{ 
    			ctrl1 = p3dc1;
    			removeVtemp1 = true;
			}
			else
			{ 
				ctrl1 =  vTemp1.getCoords();
				removeVtemp1 = false;
			}
			PreviewQuadCommand pq = new PreviewQuadCommand(intFrame);
			pq.setInitialPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			pq.setCtrlPoint(da.getViewPoint(ctrl1.getX(), ctrl1.getY()));
			da.setMovedCommand(pq);
			da.setRepainting(true);
			controller.getModel().update();
			frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg3"));
			
		}
		else if (clicks % 4 == 3)
		{
			p3dc2 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vTemp2 = opMVFS.makeVertex(p3dc2);
    		controller.getModel().update();
			
    		if (opMVFS.isNewVertex())	
			{ 
    			ctrl2 = p3dc2;
    			removeVtemp2 = true;
			}
			else
			{ 
				ctrl2 =  vTemp2.getCoords();
				removeVtemp2 = false;
			}
			
			PreviewCubicCommand pcb = new PreviewCubicCommand(intFrame);
			pcb.setInitialPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			pcb.setCtrlPoint1(da.getViewPoint(ctrl1.getX(), ctrl1.getY()));
			pcb.setCtrlPoint2(da.getViewPoint(ctrl2.getX(), ctrl2.getY()));
			da.setMovedCommand(pcb);
			da.setRepainting(true);
			controller.getModel().update();

			frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg4"));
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
				cubicCurve = new CubicCurve(p3d1, ctrl1, ctrl2, p3d2);

				OpEulerME opMEV = new OpEulerME(dataStructure);
				edgeCurve = opMEV.makeEdge(vIni, vFin, cubicCurve);
				
				if (opMEV.isNewEdge() == false)
				{
	            	String msg = bundle.getString("cmdLine_msg11");
	            	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
				
				if (removeVtemp1) { controller.remove(vTemp1); }
				if (removeVtemp2) { controller.remove(vTemp2); }
				
				controller.compose();
				controller.getModel().update();
				
				frame.addToUndo((Command)this.clone());
				frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg1"));
			}
			else 
			{
				frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg5"));
				frame.getStatusBar().addText(bundle.getString("cmdCubicCurve_msg4"));
				clicks--;
			}
		}
	}
	
//  ****************************************************************************
	
	/** Undo method. */
	public void undo() 
	{
		for (int i=0; i<newVertex.size(); i++)
		{ controller.remove(newVertex.get(i)); }
		
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Redo method. */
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
	
	/** Clone method. */
	@Override
	public Object clone() {
		try {
			AddCubicMouseCommand cmd = (AddCubicMouseCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
//	*****************************************************************************	
}