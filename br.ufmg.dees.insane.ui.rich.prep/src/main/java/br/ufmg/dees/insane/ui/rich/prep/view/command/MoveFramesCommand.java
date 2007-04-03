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
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.MoveNodeOrFrameDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/03/2007
 */
public class MoveFramesCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private ArrayList<Vertex> vertexMoved = new ArrayList<Vertex>();
    private ArrayList<Vertex> vertexToMove = new ArrayList<Vertex>();
    private TextAreaPanel DesktopTextArea;
    private double deltaX, deltaY, deltaZ;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveFramesCommand() {}  
    
//  ****************************************************************************
	
    /** Moves the selected edges. */
    public void execute()
    {
    	String msg1 = "";
    	Object obj;
    	Edge edge;
    	Vertex v1, v2;
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.vertexMoved.clear();

    	if (!selected.isEmpty())
    	{	
    		MoveNodeOrFrameDialog dlg = new MoveNodeOrFrameDialog("Move Frame", intFrame);
    		if (dlg.getOptionButton() == 0 )
    		{
    			this.deltaX  = dlg.getDeltaX();
    			this.deltaY  = dlg.getDeltaY();
    			this.deltaZ  = dlg.getDeltaZ();
    			msg1 = "Moving Frames:  dx = " + deltaX + "  | dy = " + deltaY + "  | dz = " + deltaZ;
    			DesktopTextArea.addText(msg1);
    		
    			// guarda os vértices selecionados em uma lista.
    			for (int i=0; i<selected.size(); i++)
    			{
    				obj = (Object)selected.get(i);
    				if (obj instanceof Edge)
    				{
    					edge = (Edge)obj;
    					v1 = edge.getVStart();
    					if (!vertexToMove.contains(v1))
    						vertexToMove.add(v1);
    		    	
    					v2 = edge.getVEnd();
    					if (!vertexToMove.contains(v2))
    						vertexToMove.add(v2);
    				}
    			}
    			this.moveEdges();	
    			this.vertexToMove.clear();
    			this.selected.clear();
    		}// if 2
    	}// if 1
    	else
    	{
    		msg1 = "First, is necessary to select any edges.";
    		desktop.getDesktopTextArea().addText(msg1);
			JOptionPane.showMessageDialog(desktop, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    	
		// atualiza o modelo
		controller.compose();
		controller.fit();
		controller.getModel().update();
		desktop.addToUndo((Command)this.clone());
    }
    
//  ****************************************************************************
    
    private void moveEdges()
    {
    	Point p;
    	IPoint3d pIni, pNew;
    	Object obj = null;
    	Vertex v;
    	String msg = "";
    	
    	// move cada vertice e consequentemente as aresta concorrentes. 
    	for (int j=0; j<this.vertexToMove.size(); j++)
    	{
    		v = vertexToMove.get(j);
    		pIni = v.getCoords();
    		pNew = this.changePointCoords(pIni);
    		
    		// verifica se existe outro vértice na nova posição.
    		p = InquiryView.getPointTransformed(intFrame, pNew);
    		obj = (Object)controller.getRepresents(p);
        	if ((obj != null) && (obj instanceof Vertex))
        	{
    			msg = "The vertex " + InquiryView.getCoordsStr(v) + 
    			      " can't be moved. Exist another at " + 
    			      InquiryView.getCoordsStr((Vertex)obj);
    			DesktopTextArea.addText(msg);
        	}
        	else
        	{
        		v.setCoords(pNew);
        		vertexMoved.add(v);
        	}
    	}
    }    

//  ****************************************************************************

    /** The frames will be moved back to the original position. */
    public void undo()
    {
    	Vertex v;
    	String msg = "";
    	IPoint3d pIni, pNew;
    	
    	deltaX = deltaX * -1;
    	deltaY = deltaY * -1;
    	deltaZ = deltaZ * -1;
    	
		for (int j=0; j<vertexMoved.size(); j++)
		{
			v = (vertexMoved.get(j));
	    	pIni = v.getCoords();
	    	pNew = this.changePointCoords(pIni);
	    	v.setCoords(pNew);			
		}
		controller.compose();
		controller.fit();
		controller.getModel().update();	
		msg = "[Undo] The frames came back to the original position.";
		DesktopTextArea.addText(msg);
    }

	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() {
    }
    
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments at X, Y and Z. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.x + deltaX, p3d.y + deltaY, p3d.z + deltaZ);
    	return pChanged;
    }
    
    
//  ****************************************************************************    
    
    /** Clone this command. */
    @SuppressWarnings("unchecked")
	public Object clone() {
        try {
        	MoveFramesCommand cmd = (MoveFramesCommand)super.clone();
            cmd.vertexMoved = (ArrayList)vertexMoved.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************
	
    /** Set the current internalFrame */
	public void setParent(InterfacePrep currentIntFrame, DesktopPrep dsk)
	{
		this.intFrame = currentIntFrame;
		this.desktop = (DesktopPrep)dsk;
	}    
	
//	****************************************************************************  
}
