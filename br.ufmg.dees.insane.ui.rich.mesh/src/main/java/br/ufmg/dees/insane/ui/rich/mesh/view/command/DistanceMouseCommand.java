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
package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.awt.Point;
import java.text.NumberFormat;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.PreviewLineCommand;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * A command to add lines, or just the initial or final point of a line,
 * using the mouse to enter data (the coords of the points).
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 15/02/2007
 * @version 09/06/2007
 * 
 */
public class DistanceMouseCommand implements Command, Cloneable {
    
    private final InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private DrawingArea da;
    private int clicks = 0;
    private IPoint3d last, p3d;
    private Point pView;
    private ResourceBundle bundle;
    
//*****************************************************************************
	
    /** Constructor method */
    public DistanceMouseCommand(InternalInterfaceMesh parent)
    { 
        this.intFrame = parent;
    }
    
//*****************************************************************************
    
	/** Calc the distance between tuo points */
    
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (MeshPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea(); 
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	
        // remove as marcas de selecao
    	controller.unSelectAll();
    	
    	// contador de cliques do mouse
        clicks++;
        
        // captura um ponto da area de desenho
        this.getPoint();

        
        // define o ponto inicial
        if (clicks % 2 != 0)
        {
    		last = p3d;
            PreviewLineCommand pl = new PreviewLineCommand(intFrame);
            pl.setInitialPoint(pView);
			da.setMovedCommand(pl);
            da.setRepainting(true);
        	frame.getStatusBar().addText(bundle.getString("cmdDistance_msg2"));
        }
        // define o ponto final
        else
        {
			if(p3d.getX()!=last.getX() || p3d.getY()!=last.getY() || p3d.getZ()!=last.getZ() )
			{
				da.setMovedCommand(null);
				da.setRepainting(false);
				da.setShape(null);
				frame.getStatusBar().addText(this.getGeoInfo(last, p3d));
				frame.getStatusBar().addText(bundle.getString("cmdDistance_msg1"));
			}
			else
			{
				frame.getStatusBar().addText(bundle.getString("cmdDistance_msg3"));
				frame.getStatusBar().addText(bundle.getString("cmdDistance_msg2"));
				clicks--;
			}
		}// else
    }// execute

//  ****************************************************************************  
    
    /** Gets a point of the view and verify if it's a vertex.
     *  If it's not, makes a new vertex with the points coordinates.
     */ 
    private void getPoint()
    {
    	String msg = "";

    	pView = da.getViewPoint();
    	Vertex vStart = (Vertex)controller.getRepresents(pView);
    	if (vStart != null)
    	{
    		p3d = vStart.getCoords();
        	msg = InquiryView.getVertexInfo(vStart, bundle);
    	}
    	else
    	{
    		p3d = new IPoint3d(da.getWorldPoint(pView));
    		msg = bundle.getString("cmdDistance_msg5") + "(" + p3d.getX() + " , "+ p3d.getY() + " , " + p3d.getZ() + " ) ";
    	}
    	frame.getStatusBar().addText(msg);
    }
    
//  ****************************************************************************
    
    private String getGeoInfo(IPoint3d p1, IPoint3d p2)
    {
    	String info = "";
    	double deltaX, deltaY, deltaZ;
		NumberFormat nf = NumberFormat.getNumberInstance();
		nf.setMinimumFractionDigits(3);
    	
    	deltaX = p2.getX() - p1.getX();
    	deltaY = p2.getY() - p1.getY();
    	deltaZ = p2.getZ() - p1.getZ();
    	
    	info += bundle.getString("cmdDistance_msg4") + nf.format(p1.distance(p2));
    	info += "   |   Delta X = " + nf.format(deltaX) + 
    	        "    Delta Y = " + nf.format(deltaY) + 
    	        "    Delta Z = " + nf.format(deltaZ);

    	return info;
    }
    
//  ****************************************************************************    
	
    /**
     * Impossible to undo - Not implemented.
     */
    public void undo() {
    }
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - Not implemented.
     */
    public void redo() {
    }
    
//  ****************************************************************************
}

