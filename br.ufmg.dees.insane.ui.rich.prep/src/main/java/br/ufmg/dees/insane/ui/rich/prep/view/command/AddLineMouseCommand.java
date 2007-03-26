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

import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 */
public class AddLineMouseCommand implements Command, Cloneable {
    
    private InterfacePrep intFrame;
    private PrepControllerHE controller;
    private HalfEdgePrepModel modelHE;
    private DrawingArea da;
    private int clicks = 0;
    private IPoint3d last, p3d;
    private Point pView;
    private Edge newEdge;
    private Vertex v1, v2, vert;
    TextAreaPanel DesktopTextArea;
    @SuppressWarnings("unused")
	private boolean validPoint;
    
//*****************************************************************************
	
    /** Constructor method
	* @param parent The parent of this command.
	*/
    public AddLineMouseCommand(JInternalFrame parent) 
    {
        this.intFrame = (InterfacePrep)parent;
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.DesktopTextArea = this.intFrame.getDesktopFrame().getDesktopTextArea();   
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
        
        // captura um ponto da área de desenho
        this.getPoint();
        
        // desenha a linha se o ponto inicial for válido
        if (validPoint != false)
        	this.makeNewLine();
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
    	String mouseOptions = "  [ left button = Add Point  /  rigth button = Cancel ].";
    	Object obj = null;
    	Vertex vStart;

    	pView = da.getViewPoint();
    	obj = (Object)controller.getRepresents(pView);
    	if ((obj != null) && (obj instanceof Vertex))
    	{
    		vStart = (Vertex)obj;
    		vert = vStart;
    		p3d = vStart.getCoords();
        	msg = "Exist point:  " + InquiryView.getCoordsStr(vStart) + mouseOptions;
        	validPoint = true;
    	}
    	else
    	{
    		p3d = new IPoint3d(da.getWorldPoint());
    		po = new Point2D.Double(p3d.x, p3d.y);
    		if (!controller.contains(po))
    		{
    			msg = "New point:  (" + p3d.x + " , "+ p3d.y + " , " + p3d.z + " ) " 
    			      + mouseOptions;;
    			OpEulerMVFS op = new OpEulerMVFS(this.modelHE, p3d);
    			op.execute();
    			vert = op.getNewVertex();
    			controller.add(vert);
    			validPoint = true;
    		}
    		else
    		{
    			msg = ">>> Impossible to insert a point here! <<<" +
    			      "\nEspecify the first point again...";
    			validPoint = false;
    		}
    	}
    	
    	DesktopTextArea.addText(msg); 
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
        	DesktopTextArea.addText("Especify the second point: ");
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
					intFrame.getDesktopFrame().addToUndo((Command)this.clone());
				}
				else
				{
	            	String msg = "Impossible. Already exist a edge between this points!";
	            	JOptionPane.showMessageDialog(null, msg,
						"Alert Message", JOptionPane.INFORMATION_MESSAGE);
				}
					
				DesktopTextArea.addText("Especify the first point...");
			}
			else
			{
				DesktopTextArea.addText("The point must be diferent...");
				DesktopTextArea.addText("Especify the second point.");
				clicks--;
			}
		}// else    	

    }// end makeNewLine()
    
//  ****************************************************************************
	
	/** The undo method */
    public void undo()
    {
        controller.remove(newEdge);
    }
    
//  ****************************************************************************
	
	/** The redo method */
    public void redo()
    {
		controller.add(newEdge);
    }
    
// *****************************************************************************
	
    // >>> C O R R I G I R <<<
    
	/** The clone method */
	@SuppressWarnings("unchecked")
	public Object clone()
	{
        try {
            AddLineMouseCommand cmd = (AddLineMouseCommand)super.clone();
            // >>> cmd.newEdge = (Edge)newEdge.clone();
			return cmd;
        }
        catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }
	
//  ****************************************************************************
}

