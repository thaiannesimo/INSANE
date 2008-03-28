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

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** This command is the first stage to the stretch command.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 26/07/200
 * @version 09/08/2007
 */
public class StretchStage1Command implements Command , Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private final InsaneInterface frame;
    private final DrawingArea da;
    private final GeoPrepController controller;
    private int clicks = 0;
    private IPoint3d p3d1;
    private final ResourceBundle bundle;
    private Vertex v1, v2;
    private Edge edgeSelected;
	private ArrayList<IPoint3d> originalCoords;
	private Object obj;
	private StretchStage2Command cmdStretch2;
	
//  ****************************************************************************
	
    /** This constructor receives an Internal frame */
    public StretchStage1Command(InternalInterfaceGeo parent)
    {
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    } 

//  ****************************************************************************
	
	/** The execute method.<br>
	* Prepares the Interface to receive data to add lines.
	*/
    public void execute()
    {
		clicks++;

		// Sele��o da aresta
    	if (clicks == 1)
    	{
            this.originalCoords = new ArrayList<IPoint3d>();
			Point p = da.getViewPoint();
			controller.select(p);
			da.repaint();
			
			if (!controller.getSelection().isEmpty())
			{	
				Object selectObj1 = controller.getSelection().get(0);

				if ( selectObj1 instanceof Edge)
				{
					edgeSelected = (Edge)selectObj1;
					v1 = edgeSelected.getVStart();
					v2 = edgeSelected.getVEnd();
					originalCoords.add(v1.getCoords());
					originalCoords.add(v2.getCoords());
					if (edgeSelected.getShapeCurve() instanceof Arc)
					{
						Arc arcCurve = (Arc)edgeSelected.getShapeCurve();
						originalCoords.add(arcCurve.getCenter());
					}
					if (edgeSelected.getShapeCurve() instanceof Circle)
					{
						Circle circle = (Circle)edgeSelected.getShapeCurve();
						originalCoords.add(circle.getCenter());
					}
					// {"cmdStretch_msg1", "Esticar / Mover:  Indique um ponto base (na aresta ou um v�rtice ou outro ponto)...
		    		frame.getStatusBar().addText(bundle.getString("cmdStretch_msg1"));
				}
				else
					{ this.alertMessage(); }
			}
			else
				{ this.alertMessage(); }
    	}
    	
    	// Indica��o do ponto base
    	else if (clicks == 2)
    	{
    		controller.deSelectAll();
    		p3d1 = new IPoint3d(da.getWorldPoint());
    		Point p = da.getViewPoint();
    		controller.select(p);
			
    		IPoint3d p3dBase = null;
    		Point pb = null;
			if (!controller.getSelection().isEmpty())
			{	
				Object selectObj2 = controller.getSelection().get(0);
				if (selectObj2 instanceof Vertex)
				{ 
					p3dBase = ((Vertex)selectObj2).getCoords();
					pb = new Point(da.getViewPoint(p3dBase.getX(), p3dBase.getY()));
					obj = selectObj2;
					
					if ((edgeSelected.getShapeCurve() instanceof Arc) &&
						(edgeSelected.getVStart().equals(selectObj2)))
						{ obj = edgeSelected.getVEnd(); }
				}
				else
				{
					p3dBase = p3d1;
					pb = p;
					obj = edgeSelected;
				}
			}
			else
			{ 
				p3dBase = p3d1;
				pb = p;
				obj = edgeSelected;
			}
			
			da.setShape(new Rectangle2D.Double(pb.x - 10, pb.y - 10, 20, 20));
			da.repaint();
			
			// {"cmdStretch_msg2", "Esticar / Mover:  Mova e indique o ponto de destino."},
			frame.getStatusBar().addText(bundle.getString("cmdStretch_msg2"));
			cmdStretch2 = new StretchStage2Command(intFrame, obj, edgeSelected);
			cmdStretch2.setBasePoint(p3dBase);
    		
    		da.setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
    		da.setMovedCommand(cmdStretch2);
    		da.setRepainting(true);
    	}
    	
    	// Finaliza��o do comando
    	else
    	{	
			frame.getStatusBar().addText(bundle.getString("cmdStretch_msg0"));
    		da.setMovedCommand(null);
			da.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    		da.repaint();
			controller.deSelectAll();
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
		controller.deSelectAll();
		clicks = 0;
    }    
    
//  ****************************************************************************
	
    /** Impossible to undo - not implemented. */
    public void undo()
    {
    	// Etapa 1: restaura as curvas selecionadas.
    	Vertex v1 = edgeSelected.getVStart();
    	v1.setCoords(originalCoords.get(0));

    	Vertex v2 = edgeSelected.getVEnd();
    	v2.setCoords(originalCoords.get(1));

    	if (edgeSelected.getShapeCurve() instanceof Arc)
    	{
    		IPoint3d pc = originalCoords.get(2);
    		IPoint3d pax = new IPoint3d(pc.getX() + 5.0, pc.getY(), pc.getZ());
    		Curve newCurve = new Arc(pc, v1.getCoords(), v2.getCoords(), pax);
    		edgeSelected.setShapeCurve(newCurve);
    	}
    	if (edgeSelected.getShapeCurve() instanceof Circle)
    	{
    		IPoint3d pc = originalCoords.get(2);
    		Curve newCurve = new Circle(pc, v1.getCoords());
    		edgeSelected.setShapeCurve(newCurve);
    	}
    	
    	
    	// Etapa 2: verifica se existem e restaura as curvas originais 
    	// que n�o foram selecionadas.
    	if (!cmdStretch2.getOldEdgeList().isEmpty());
    	{
    		ArrayList<Edge> oldEdgeList = cmdStretch2.getOldEdgeList();
    		ArrayList<Edge> edgesList   = cmdStretch2.getEdgesList();
    		Edge oldEdge, newEdge;
    		
    		for (int i=0; i<oldEdgeList.size(); i++)
    		{
    			oldEdge = oldEdgeList.get(i);
    			newEdge = edgesList.get(i);
    			
    			if (oldEdge.getShapeCurve() instanceof Arc)
    			{
    				Arc arc = (Arc)oldEdge.getShapeCurve();
    				Arc newArc = new Arc(arc.getCenter(), arc.getStart(), arc.getEnd(), arc.getAuxiliarPoint());
    				newEdge.getVStart().setCoords(oldEdge.getVStart().getCoords());
    				newEdge.getVEnd().setCoords(oldEdge.getVEnd().getCoords());
    				newEdge.setShapeCurve(newArc);
    				newEdge.setLeftHalfEdge(oldEdge.getLeftHalfEdge());
    				newEdge.setRightHalfEdge(oldEdge.getRightHalfEdge());
    			}
    			else if (oldEdge.getShapeCurve() instanceof Circle)
    			{
    				Circle cir = (Circle)oldEdge.getShapeCurve();
    				Circle newCircle = new Circle(cir.getCenter(), cir.getPStart());
    				newEdge.setVStart(oldEdge.getVStart());
    				newEdge.setVEnd(oldEdge.getVEnd());
    				newEdge.setShapeCurve(newCircle);
    				newEdge.setLeftHalfEdge(oldEdge.getLeftHalfEdge());
    				newEdge.setRightHalfEdge(oldEdge.getRightHalfEdge());
    			}
    		}
    	}
		controller.getModel().update();
    }
    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {}
 
//  **************************************************************************** 
    
    /** Clone this command. */
	@Override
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

