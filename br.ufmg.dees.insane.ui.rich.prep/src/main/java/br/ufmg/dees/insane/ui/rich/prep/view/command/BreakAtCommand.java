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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.EulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.BreakAtDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 */
public class BreakAtCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private TextAreaPanel DesktopTextArea;
    private HalfEdgePrepModel modelHE;
    private Edge oldEdge, newEdge1, newEdge2;
    private Vertex newVertex;
    
//  ****************************************************************************
	
    /** This command break a frame at a especified node. */
    public BreakAtCommand() {}  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	Vertex v1, v2;
    	IPoint3d p3d;
    	String msg = "";
    	
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();

    	if ((selected.size() == 1) && ((Object)selected.get(0) instanceof Edge))
    	{	
            Object obj = (Object)selected.get(0);
			Edge edge = (Edge)obj;
			v1 = edge.getVStart();
			v2 = edge.getVEnd();
		
			double deltaX = v2.getCoords().x - v1.getCoords().x;
			double deltaY = v2.getCoords().y - v1.getCoords().y;
			double deltaZ = v2.getCoords().z - v1.getCoords().z;
			double lenght = v1.getCoords().distance(v2.getCoords());
		
			double px = deltaX / lenght;
			double py = deltaY / lenght;
			double pz = deltaZ / lenght;

			this.intFrame.getView().getDrawingArea().repaint();
		
			BreakAtDialog dlg = new BreakAtDialog(intFrame);
			dlg.setTitle("Break at edge " + edge.getId());
			dlg.setEdgeLenght(""+lenght);
			dlg.setEdgeVStart(InquiryView.getCoordsStr(v1));
			dlg.setEdgeVEnd(InquiryView.getCoordsStr(v2));
			dlg.setVisible(true);
		
			if (dlg.getOptionButton() == 0)
			{
				double dst = dlg.getRelativeDistance();
				double a = px * dst;
				double b = py * dst;
				double c = pz * dst;
			
				int vRef = dlg.getReferenceVertex();
				if (vRef == 1)
				{
					p3d = new IPoint3d(v1.getCoords().x + a, 
						           v1.getCoords().y + b,
    						       v1.getCoords().z + c);
				}
				else
				{
					p3d = new IPoint3d(v2.getCoords().x + -a,
			           	               v2.getCoords().y + -b,
					                   v2.getCoords().z + -c);
				}
			
    		
				Point pView = InquiryView.getPointTransformed(intFrame, p3d);
				obj = (Object)controller.getRepresents(pView);
				if ((obj != null) && (obj instanceof Vertex))
				{
					newVertex = (Vertex)obj;
				}
				else
				{
					OpEulerMVFS op = new OpEulerMVFS(this.modelHE);
					newVertex = op.makeVertex(p3d);
					controller.add(newVertex);
				}
				
				this.breakAtIntersection(edge, newVertex);
				
				msg = "The selected edge was broken.";
				DesktopTextArea.addText(msg);
			}
			else
			{
				msg = "The  [ Break at ]  command  was canceled.";
				DesktopTextArea.addText(msg);
			}
    	}
    	else
    	{
    		msg = "It's necessary to select only one edge.";
    		desktop.getDesktopTextArea().addText(msg);
    		JOptionPane.showMessageDialog(desktop, msg,
    				"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    	controller.renumElements();
    	controller.compose();
		controller.getModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV op = new OpEulerMEV(modelHE);
		newEdge1 = op.makeEdge(eV1, vn);
		newEdge2 = op.makeEdge(vn, eV2);
		
		oldEdge = edge;
		controller.add(newEdge1);
		controller.add(newEdge2); 
		controller.remove(edge);
		controller.compose();
		desktop.addToUndo((Command)this.clone());
    }    
  
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	String msg = "";
		controller.add(oldEdge);
		controller.remove(newEdge1);
		controller.remove(newEdge2);
		controller.remove(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		
		msg = "[Undo] The original edge was remaked.";
		DesktopTextArea.addText(msg);
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	public Object clone() {
        try {
        	BreakAtCommand cmd = (BreakAtCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
    
//	****************************************************************************
	
    /** Sets the desktop and the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}
