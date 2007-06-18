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

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerMVFS;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.InsertNodeDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 10/05/2007
 */
public class AddLineMouseCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private DrawingArea da;
    private int clicks = 0;
    private IPoint3d last, p3d;
    private Point pView;
    private Edge newEdge;
    private Vertex v1, v2, vert;
	private boolean validPoint;
    private PrepViewState state;
    private ResourceBundle bundle;
    private ArrayList<Vertex> newVertex;
    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddLineMouseCommand(InternalInterfacePrep parent) 
    {
    	this.intFrame = parent;
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (PrepGeoController)this.intFrame.getView().getController();
        this.state = (PrepViewState)this.intFrame.getView().getViewState();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        newVertex = new ArrayList<Vertex>();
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
       
        // captura um ponto da �rea de desenho
        controller.unSelectAll();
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
    	Point2D po = null;
    	String msg = "";
    	String mouseOptions = bundle.getString("cmdAddPtCancel_msg2");
    	Object obj = null;
    	Vertex vStart, v1, v2;

    	pView = da.getViewPoint();
    	obj = (Object)controller.getRepresents(pView);
    	if ((obj != null) && (obj instanceof Vertex))
    	{
    		vStart = (Vertex)obj;
    		vert = vStart;
    		p3d = vStart.getCoords();
        	msg = bundle.getString("cmdLine_msg4") + InquiryView.getCoordsStr(vStart, bundle) + mouseOptions;
        	validPoint = true;
    	}
    	else
    	{
    		p3d = new IPoint3d(da.getWorldPoint());
    		po = new Point2D.Double(p3d.x, p3d.y);
    		if (!controller.contains(po))
    		{
    			msg = bundle.getString("cmdLine_msg5") + ":  (" + p3d.x + " , "+ p3d.y + " , " + p3d.z + " ) " 
    			      + mouseOptions;
    			OpEulerMVFS op = new OpEulerMVFS(this.modelHE);
    			vert = op.makeVertex(p3d);
    			controller.add(vert);
    			newVertex.add(vert);
    			validPoint = true;
    		}
    		else
    		{
    			Edge edge = (Edge)obj;
    			v1 = edge.getVStart();
    			v2 = edge.getVEnd();
    			
    			double deltaX = v2.getCoords().x - v1.getCoords().x;
    			double deltaY = v2.getCoords().y - v1.getCoords().y;
    			double deltaZ = v2.getCoords().z - v1.getCoords().z;
    			double length = v1.getCoords().distance(v2.getCoords());
    			
    			double px = deltaX / length;
    			double py = deltaY / length;
    			double pz = deltaZ / length;

    			if (!state.getVertexViewState().isLabelOn())
    			{
    				state.getVertexViewState().setLabelOn(true);
    				da.repaint();
    			}
    			
    			InsertNodeDialog dlg = new InsertNodeDialog(intFrame);
    			dlg.setTitle(bundle.getString("cmdLine_msg6") + edge.getId());
    			dlg.setEdgeLength(""+length);
    			dlg.setEdgeVStart(InquiryView.getCoordsStr(v1, bundle));
    			dlg.setEdgeVEnd(InquiryView.getCoordsStr(v2, bundle));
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
        			
    	    		msg = bundle.getString("cmdLine_msg5") + ":  (" + p3d.x + " , "+ p3d.y + " , " + p3d.z + " ) " 
  			               + mouseOptions;
    	    		
    	    		pView = InquiryView.getPointTransformed(intFrame.getView(), p3d);
        	    	obj = (Object)controller.getRepresents(pView);
        	    	if ((obj != null) && (obj instanceof Vertex))
        	    	{
        	    		vert = (Vertex)obj;
        	    	}
        	    	else
        	    	{
        	    		OpEulerMVFS op = new OpEulerMVFS(this.modelHE);
        	    		vert = op.makeVertex(p3d);
        	    		controller.add(vert);
        	    		newVertex.add(vert);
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
				
				OpEulerMEV EulerOperator = new OpEulerMEV(modelHE);
				newEdge = EulerOperator.makeEdge(v1, v2);
				if (!controller.contains(newEdge))
				{
					controller.add(newEdge);
					controller.getModel().update();
					((InsaneInterface)intFrame.getOwner()).addToUndo((Command)this.clone());
				}
				else
				{
	            	String msg = bundle.getString("cmdLine_msg9");
	            	JOptionPane.showMessageDialog(null, msg,
	            		bundle.getString("dlgAlertMsg"), JOptionPane.INFORMATION_MESSAGE);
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
    	Edge newEdge1, newEdge2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV op = new OpEulerMEV(modelHE);
		newEdge1 = op.makeEdge(eV1, vn);
		newEdge2 = op.makeEdge(vn, eV2);
	
		controller.remove(edge);
		controller.add(newEdge1);
		controller.add(newEdge2); 
		controller.renumElements();
		controller.compose();
    }		
		
//	****************************************************************************		
	
	/** The undo method */
    public void undo()
    {
        controller.remove(newEdge);
//		ListIterator newp = newVertex.listIterator();
//		while (newp.hasNext())
//		{
//			controller.remove((Vertex)newp.next());
//		}
        //controller.renumElements();
    }
    
//  ****************************************************************************
	
	/** The redo method */
    public void redo()
    {
//		ListIterator newp = newVertex.listIterator();
//		while (newp.hasNext()) 
//		{
//			controller.add((Vertex)newp.next());
//		}
		controller.add(newEdge);
		controller.renumElements();
    }
    
// *****************************************************************************
	
	/** The clone method */
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
            AddLineMouseCommand cmd = (AddLineMouseCommand)super.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

