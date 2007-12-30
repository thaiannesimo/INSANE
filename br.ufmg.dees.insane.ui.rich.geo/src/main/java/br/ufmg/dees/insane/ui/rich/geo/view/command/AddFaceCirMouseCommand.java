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

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DrawCircleDialog;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;

/**
 * A command to add circular face using the mouse to enter data.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/07/2007
 * @version 11/09/2007
 */
public class AddFaceCirMouseCommand implements Command, Cloneable {
    
	private final InternalInterfaceGeo intFrame;
	private final InsaneInterface frame;
	private final GeoPrepController controller;
	private final DrawingArea da;
	private int clicks = 0;
	private IPoint3d p3d1, p3d2;
	private Vertex vIni, vFin, vTemp;
	private Edge edgeCurve;
	private Face newFace;
	private final HalfEdgeDataStructure dataStructure;
	private final Boolean removeVtemp;
	private final ResourceBundle bundle;
	private Vertex newVertex;
	private int workPlane;

//*****************************************************************************
	
	/** Constructor method. */
	public AddFaceCirMouseCommand(InternalInterfaceGeo parent) 
	{
		this.intFrame = parent;
		this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.removeVtemp = true;
	}
	
//  ****************************************************************************
	
	/** Execute method. */
	public void execute() 
	{
		clicks ++;
		
		Point2D po = da.getWorldPoint();
		
		if (clicks == 1)
		{
	    	Point pView = da.getViewPoint();
	    	Object obj = controller.getRepresents(pView);
	    	if ((obj != null) && (obj instanceof Vertex))
	    	{
	    		p3d1  = ((Vertex)obj).getCoords();
	    	}
	    	else
	    	{
				p3d1 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
	    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    		vTemp = opMVFS.makeVertex(p3d1); // ponto central
	    	}
    		controller.getModel().update();
    		
			PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
			pc.setCenterPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			da.setMovedCommand(pc);
			da.setRepainting(true);
			controller.getModel().update();
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg2"));
			
			workPlane = 1;
	    	if (intFrame.isKeyboardOn())
	    	{
	    		DrawCircleDialog dlg = new DrawCircleDialog(frame);
	    		if (dlg.getOptionButton() == 0)
	    		{ 
	    			workPlane = dlg.getWorkPlane();
	    			if ((workPlane == 1) || (workPlane == 2))
	    			   {p3d2 = new IPoint3d(p3d1.getX() + dlg.getRadius(), p3d1.getY(), p3d1.getZ()); }
	    			else
	    			   { p3d2 = new IPoint3d(p3d1.getX(), p3d1.getY() + dlg.getRadius(), p3d1.getZ()); }
	    			this.drawCircularFace();
	    			clicks = 0;
	    		}
	    		else
	    		{ 
	    			controller.remove(vTemp);
	    			controller.getModel().update();
	    			CancelCommand cmd = new CancelCommand(intFrame);
	    			cmd.execute();
	    		}	
	    	}
			
		}
		else
		{
			p3d2 = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
			this.drawCircularFace();

		}
	}
	
//  ****************************************************************************
	
	/** Draw a circular face with the points p3d1 and p3d2. */
	private void drawCircularFace()
	{
		if(p3d2.getX()!=p3d1.getX() || p3d2.getY()!=p3d1.getY() || p3d2.getZ()!=p3d1.getZ() )
		{
	    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    	vIni = opMVFS.makeVertex(p3d2);
	    	if (opMVFS.isNewVertex()) { newVertex = vIni; } else {newVertex = null; }
	        vFin = vIni;
			da.setMovedCommand(null);
			da.setRepainting(false);
			da.setShape(null);
			Curve circleCurve = new Circle(p3d1, p3d2, workPlane);
			if (removeVtemp) { controller.remove(vTemp); }
		
			OpEulerME opME = new OpEulerME(dataStructure);
			edgeCurve = opME.makeEdge(vIni, vFin, circleCurve);
			
        	LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
        	heList.add(edgeCurve.getLeftHalfEdge());
        	heList.add(edgeCurve.getRightHalfEdge());
        	
			OpEulerMF opMF = new OpEulerMF(dataStructure);
			newFace = opMF.makeFace(heList);

			if (opMF.isNewFace())
			{
				/* Inserting a key to indicate the shape of the face.
				   In this case the newFace represents a circular face. */
				newFace.setValue("FACETYPE", "CIRCLE");
				newFace.setValue("CENTER", p3d1);
				
				controller.renumElements();
				controller.compose();
				controller.getModel().update();
			}
			else
			{
            	String msg = bundle.getString("dlgExistFace");
            	JOptionPane.showMessageDialog(null, msg,
            		bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
			}
			
			frame.addToUndo((Command)this.clone());
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg1"));
			clicks = 0;
		} 
		else 
		{
			frame.getStatusBar().addText(bundle.getString("cmdCircle_msg4"));
        	frame.getStatusBar().addText(bundle.getString("cmdCircle_msg1"));
			clicks = 0;
		}
	}
	
//  ****************************************************************************
	
	/** Undo method.*/
	public void undo() 
	{
		controller.remove(newVertex);
		controller.compose();
		controller.getModel().update();
	}
	
//  ****************************************************************************
	
	/** Redo method.*/
	public void redo() 
	{
		PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
		
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
		if (!plnSub.getVertexList().contains(vIni)) { opMVFS.addVertex(vIni); }
		
		OpEulerME opMEV = new OpEulerME(dataStructure);
		if (!plnSub.getEdgeList().contains(edgeCurve)) { opMEV.addEdge(edgeCurve); }
		
		OpEulerMF opMF = new OpEulerMF(dataStructure);
		if (!plnSub.getFaceList().contains(newFace)) { opMF.addFace(newFace); }

		controller.compose();
		controller.getModel().update();
	}
	
// *****************************************************************************	
  
	/** Return the circular face created. */
	public Face getNewFace()
	{
		return this.newFace;
	}
    
// *****************************************************************************
	
	/** The clone method */
	@Override
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
            AddFaceCirMouseCommand cmd = (AddFaceCirMouseCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

