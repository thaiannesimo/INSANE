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

package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKFMH;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.DrawCircleDialog;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This command creates a circular hole in a face.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 11/09/2007
 */
public class MakeHoleCir2Command implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private final InsaneInterface frame;
	private final DrawingArea da;
	private int clicks = 0;
    private final GeoPrepController controller;
	private final HalfEdgeDataStructure dataStructure;
	private final ResourceBundle bundle;
	private Face face1, face2;
	private IPoint3d p3d1, p3d2;
	private Vertex vIni, vFin, vTemp;
	private Edge edgeCurve;
	private final Boolean removeVtemp;
	private int workPlane;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public MakeHoleCir2Command(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;  
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.removeVtemp = true;
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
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
	    		p3d1 = new IPoint3d(po);
	    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    		vTemp = opMVFS.makeVertex(p3d1); // ponto central
	    	}
    		controller.getModel().update();
    		
			PreviewCircleCommand pc = new PreviewCircleCommand(intFrame);
			pc.setCenterPoint(da.getViewPoint(p3d1.getX(), p3d1.getY()));
			da.setMovedCommand(pc);
			da.setRepainting(true);
			controller.getModel().update();
			
			// {"cmdMakeHole_msg15", "Furo Circular: indique o raio."},
			frame.getStatusBar().addText(bundle.getString("cmdMakeHole_msg15"));
			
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
	    			
	    			this.drawCircularHole();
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
			p3d2 = new IPoint3d(po);
			this.drawCircularHole();
		}
    }
    
//  ****************************************************************************
	
	/** make a circular face with the points p3d1 and p3d2. */
	private void drawCircularHole()
	{
		if(p3d2.getX()!=p3d1.getX() || p3d2.getY()!=p3d1.getY() || p3d2.getZ()!=p3d1.getZ() )
		{
	    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
	    	vIni = opMVFS.makeVertex(p3d2);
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
			face2 = opMF.makeFace(heList);
			

			OpEulerKFMH opKFMH = new OpEulerKFMH(this.dataStructure);
			opKFMH.makeHole(face1, face2);
			
			controller.compose();
			controller.renumElements();
			controller.getModel().update();
			
			// {"cmdMakeHole_msg3", "O furo foi criado."},
			frame.getStatusBar().addText(bundle.getString("cmdMakeHole_msg3"));
			
    		// {"cmdMakeHole_msg14", "Furo Circular: indique o centro ou [ bot�o direito para finalizar ]."},
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMakeHole_msg14"));
			
    		clicks = 0;
		}
	}
 
    
//  ****************************************************************************
    
    /** Sets the face1 variable. */
    public void setMainFace(Face face)
    {
    	this.face1 = face;
    }
    
//  ****************************************************************************
	
	 /** The [redo] command - Not implemented yet. */
    public void undo()
    {
    }
	
//  ****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo()
    {
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	MakeHoleCir2Command cmd = (MakeHoleCir2Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
