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

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command break a frame at a especified node.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 11/09/2007
 */
public class BreakAtLinesIntersectionCommand implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private HalfEdgeDataStructure dataStructure;
    private Edge oldEdge, newEdge1, newEdge2;
    private Vertex newVertex;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The constructor. */
    public BreakAtLinesIntersectionCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	String msg = "";
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	if ((selected.size() == 2) && 
    			(selected.get(0) instanceof Edge) &&
    			(selected.get(1) instanceof Edge))
    	{
			Edge edge1 = (Edge)selected.get(0);
			Edge edge2 = (Edge)selected.get(1);
			
			if ((edge1.getShapeCurve() == null) && (edge2.getShapeCurve() == null))
			{
				Point2D po = getIntersectionPoint(edge1, edge2);

				if (po != null)
				{
					OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
					IPoint3d p3d = new IPoint3d(po.getX(), po.getY(), edge1.getVStart().getCoords().getZ());
					newVertex = opMVFS.makeVertex(p3d);
					this.breakAtIntersection(edge1, newVertex);
					this.breakAtIntersection(edge2, newVertex);
					msg = bundle.getString("cmdBreak_msg3") + InquiryView.getCoordsStr(p3d);
					frame.getStatusBar().addText(msg);
				}
			}
			else
			{
	    		msg = bundle.getString("cmdBreak_msg5");
	    		frame.getStatusBar().addText(msg);
	    		JOptionPane.showMessageDialog(frame, msg,
	    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
    	}
    	else
    	{
    		// {"cmdBreak_msg0", "Selecione duas arestas que se interceptam."},
    		msg = bundle.getString("cmdBreak_msg0");
    		frame.getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(frame, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    	}
    	controller.renumElements();
    	controller.compose();
		controller.getModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Returns the intersection point of two edes. */
    private Point2D getIntersectionPoint(Edge edge1, Edge edge2)
    {
    	double denom, numerA, numerB;
    	double ua = 0.0;
    	double ub = 0.0;
    	Point2D p2dA = null;
    	//Point2D p2dB = null;
    	
    	IPoint3d p1 = edge1.getVStart().getCoords();
    	IPoint3d p2 = edge1.getVEnd().getCoords();
    	IPoint3d p3 = edge2.getVStart().getCoords();
    	IPoint3d p4 = edge2.getVEnd().getCoords();
    	
        denom = ((p4.getY() - p3.getY()) * (p2.getX() - p1.getX())) - ((p4.getX() - p3.getX()) * (p2.getY() - p1.getY()));
		numerA = ((p4.getX() - p3.getX()) * (p1.getY() - p3.getY())) - ((p4.getY() - p3.getY()) * (p1.getX() - p3.getX()));
		numerB = ((p2.getX() - p1.getX()) * (p1.getY() - p3.getY())) - ((p2.getY() - p1.getY()) * (p1.getX() - p3.getX()));
        
        if (denom == 0.0)
        {
        	// {"cmdBreak_msg1", "As arestas selecionadas s�o parallelas."},
    		String msg = bundle.getString("cmdBreak_msg1");
    		frame.getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(frame, msg,
    				bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    		return null;
        }
        else
        {
        	ua = numerA / denom;
        	ub = numerB / denom;
        }
        
        if ((ua == 0.0) || (ub == 0.0))
        {
        	// {"cmdBreak_msg2", "As arestas selecionadas s�o coincidentes."},
    		String msg = bundle.getString("cmdBreak_msg2");
    		frame.getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(frame, msg,
    				bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
    		return null;
        }
        else
        {
        	double xa = p1.getX() + ua*(p2.getX() - p1.getX());
        	double ya = p1.getY()+ ua*(p2.getY() - p1.getY());
        	p2dA = new Point2D.Double(xa,ya);
        	
        	//double xb = p3.x + ub*(p4.x - p3.x);
        	//double yb = p3.y + ub*(p4.y - p3.y);
        	//p2dB = new Point2D.Double(xb,yb);
        }
    	
        return p2dA;
    }
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerME opMEV = new OpEulerME(dataStructure);
		newEdge1 = opMEV.makeEdge(eV1, vn);
		newEdge2 = opMEV.makeEdge(vn, eV2);
		
		oldEdge = edge;
		controller.remove(edge);
		controller.compose();
		frame.addToUndo((Command)this.clone());
    }    
  
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	
    	OpEulerME opMEV = new OpEulerME(dataStructure);
		if (!plnSub.getEdgeList().contains(oldEdge)) { opMEV.addEdge(oldEdge); }

		controller.remove(newEdge1);
		controller.remove(newEdge2);
		//controller.remove(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	frame.nothingToUndo();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	BreakAtLinesIntersectionCommand cmd = (BreakAtLinesIntersectionCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//	****************************************************************************  
}
