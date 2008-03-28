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
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.InsertNodeDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version HalfEdgePrepModel
 */
public class AddLineMouseCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private final GeoPrepController controller;
    private final HalfEdgeDataStructure dataStructure;
    private final DrawingArea da;
    private int clicks = 0;
    private IPoint3d last, p3d;
    private Point pView;
    private Edge newEdge;
    private Vertex v1, v2, vert;
	private boolean validPoint;
    private final PrepViewState state;
    private final ResourceBundle bundle;
    private ArrayList<Vertex> newVertex;
    private ArrayList<Vertex> removedVertex;
    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddLineMouseCommand(InternalInterfaceGeo parent) 
    {
    	this.intFrame = parent;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.state = (PrepViewState)this.intFrame.getView().getViewState();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    }
    
//*****************************************************************************
    
	/** The execute method.<br>
	* It adds lines, or just the initial or final point of a line,
	* using the mouse to enter data (the coords of the points).
	*/
    public void execute()
    {
    	// contador de cliques do mouse
        clicks++;
        
        this.newVertex = new ArrayList<Vertex>();
        this.removedVertex = new ArrayList<Vertex>();
       
        // captura um ponto da �rea de desenho
        controller.deSelectAll();
        da.repaint();
        this.getPoint();
        
        // desenha a linha se o ponto inicial for v�lido
        if (validPoint != false)
        {
        	this.makeNewLine();
        }
        else
        {
        	da.removeAllCommands();
        	da.setClickedCommand(new AddLineMouseCommand(intFrame));
        	da.setRightClickedCommand(new CancelCommand(intFrame));
        }
    }// execute

//  ****************************************************************************  
    
    /** Gets a point of the view and verify if it's a vertex.
     *  If it's not, makes a new vertex with the points coordinates.
     */ 
    private void getPoint()
    {
    	validPoint = false;
    	String msg = "";
    	String mouseOptions = bundle.getString("cmdAddPtCancel_msg2");
    	Object obj = null;
    	Vertex vStart, v1, v2;

    	pView = da.getViewPoint();
    	obj = controller.getRepresents(pView);
    	if ((obj != null) && (obj instanceof Vertex))
    	{
    		vStart = (Vertex)obj;
    		vert = vStart;
    		p3d = vStart.getCoords();
        	msg = bundle.getString("cmdLine_msg4") + InquiryView.getVertexInfo(vStart, bundle) + mouseOptions;
        	validPoint = true;
    	}
    	else if (obj == null)
    	{
    		Point2D po = da.getWorldPoint();
    		p3d = new IPoint3d(po.getX(), po.getY(), intFrame.getZCoord());
    		msg = bundle.getString("cmdLine_msg5") + ":  (" + p3d.getX() + " , "+ p3d.getY() + " , " + p3d.getZ() + " ) " + mouseOptions;
    		OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    		vert = opMVFS.makeVertex(p3d);
    		controller.getModel().update();
    		if (!newVertex.contains(vert)) { newVertex.add(vert); }
    		validPoint = true;
    	}
    	else
    	{
    		Edge edge = (Edge)obj;
    		v1 = edge.getVStart();
    		v2 = edge.getVEnd();

    		double deltaX = v2.getCoords().getX() - v1.getCoords().getX();
    		double deltaY = v2.getCoords().getY() - v1.getCoords().getY();
    		double deltaZ = v2.getCoords().getZ() - v1.getCoords().getZ();
    		double length = v1.getCoords().distance(v2.getCoords());

    		double px = deltaX / length;
    		double py = deltaY / length;
    		double pz = deltaZ / length;

    		if (!state.getVertexVisualizable().isLabelOn())
    		{
    			state.getVertexVisualizable().setLabelOn(true);
    			da.repaint();
    		}

    		InsertNodeDialog dlg = new InsertNodeDialog(intFrame);
    		dlg.setTitle(bundle.getString("cmdLine_msg6") + edge.getId());
    		dlg.setEdgeLength(""+length);
    		dlg.setEdgeVStart(InquiryView.getVertexInfo(v1, bundle));
    		dlg.setEdgeVEnd(InquiryView.getVertexInfo(v2, bundle));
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
    				p3d = new IPoint3d(v1.getCoords().getX() + a, 
    						v1.getCoords().getY() + b,
    						v1.getCoords().getZ() + c);
    			}
    			else
    			{
    				p3d = new IPoint3d(v2.getCoords().getX() + -a,
    						v2.getCoords().getY() + -b,
    						v2.getCoords().getZ() + -c);
    			}

    			msg = bundle.getString("cmdLine_msg5") + ":  (" + p3d.getX() + " , "+ p3d.getY() + " , " + p3d.getZ() + " ) " 
    			+ mouseOptions;

    			pView = InquiryView.getPointTransformed(intFrame.getView(), p3d);
    			obj = controller.getRepresents(pView);
    			if ((obj != null) && (obj instanceof Vertex))
    			{
    				vert = (Vertex)obj;
    			}
    			else
    			{
    				OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    				vert = opMVFS.makeVertex(p3d);
    				controller.getModel().update();
    				if (!newVertex.contains(vert)) { newVertex.add(vert); }
    			}

    			if (dlg.getBreakOption().isSelected())
    			{
    				this.breakAtIntersection(edge, vert);
    			}
    			validPoint = true;
    		}
    		else
    		{
    			msg = mouseOptions;
    			validPoint = false;	
    		}
    	}// else
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg); 
    }
    
//  ****************************************************************************
    
    private void makeNewLine()
    {
        // define o ponto inicial
        if (clicks % 2 != 0)
        {
    		v1 = vert;
    		last = v1.getCoords();
            PreviewLineCommand pl = new PreviewLineCommand(intFrame);
            pl.setInitialPoint(pView);
			da.setMovedCommand(pl);
            da.setRepainting(true);
            ((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdLine_msg7"));

        }
        // define o ponto final
        else
        {
			if(p3d.getX()!=last.getX() || p3d.getY()!=last.getY() || p3d.getZ()!=last.getZ() )
			{
				v2 = vert;
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				
				OpEulerME opMEV = new OpEulerME(dataStructure);
				newEdge = opMEV.makeEdge(v1, v2);
				controller.getModel().update();
				((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
				
				if (opMEV.isNewEdge() == false)
				{
	            	String msg = bundle.getString("cmdLine_msg9");
	            	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
					
				((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdLine_msg2"));
			}
			else
			{
				((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdLine_msg8"));
				((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdLine_msg7"));
				clicks--;
			}
		}// else    	

    }// end makeNewLine()
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    public void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;

    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerME opMEV = new OpEulerME(dataStructure);
		opMEV.makeEdge(eV1, vn);
		opMEV.makeEdge(vn, eV2);
		
		controller.remove(edge);
		controller.getModel().update();
		controller.renumElements();
		controller.compose();
    }		
		
//	****************************************************************************		
	
	/** The undo method */
    public void undo()
    {
		ListIterator<Vertex> itr = newVertex.listIterator();
		while (itr.hasNext()) 
		{
			Vertex v = itr.next();
        	removedVertex.add(v);
			controller.remove(v);
		}
		newVertex.clear();
    	controller.remove(newEdge);
		controller.renumElements();
		controller.getModel().update();
    }
    
//  ****************************************************************************
	
	/** The redo method */
    public void redo()
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
    	OpEulerME opMEV = new OpEulerME(dataStructure);
    	
    	if (!removedVertex.isEmpty())
    	{	
    		Vertex v = removedVertex.get(removedVertex.size()-1);
    		newVertex.add(v);
    		removedVertex.remove(v);
        	if (!plnSub.getVertexList().contains(v)) { opMVFS.addVertex(v); }
    	}
    	
		if (!plnSub.getEdgeList().contains(newEdge)) { opMEV.addEdge(newEdge); }

		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }
    
// *****************************************************************************
	
	/** The clone method */
	@Override
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
            AddLineMouseCommand cmd = (AddLineMouseCommand)super.clone();
            cmd.newVertex  = (ArrayList<Vertex>)newVertex.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

