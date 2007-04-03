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
import java.awt.Toolkit;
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
public class MoveNodesCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    ArrayList<Vertex> vertexMoved = new ArrayList<Vertex>();
    private TextAreaPanel DesktopTextArea;
    private double deltaX, deltaY, deltaZ;
    
//  ****************************************************************************
	
    /** The default constructor */
    public MoveNodesCommand() {}  
    
//  ****************************************************************************
	
    /** Moves the selected nodes. */
    public void execute()
    {
    	String msg1 = "";
    	Object obj;
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.selected = controller.getSelection();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.vertexMoved.clear();
                		
    	if (!selected.isEmpty())
    	{	
    		MoveNodeOrFrameDialog dlg = new MoveNodeOrFrameDialog("Move Node", intFrame);
    		if (dlg.getOptionButton() == 0 )
    		{
    			this.deltaX  = dlg.getDeltaX();
    			this.deltaY  = dlg.getDeltaY();
    			this.deltaZ  = dlg.getDeltaZ();
    			msg1 = "Moving Nodes:  increments >>  dx = " + deltaX + "  | dy = " + deltaY + "  | dz = " + deltaZ;
    			DesktopTextArea.addText(msg1);
    		
    			for (int i=0; i<selected.size(); i++)
    			{
    				obj = (Object)selected.get(i);
    				if (obj instanceof Vertex)
    					this.moveVertex((Vertex)obj);
    			}
    			controller.compose();
    			controller.fit();
    			controller.getModel().update();
    			desktop.addToUndo((Command)this.clone());
    			selected.clear();
    		}// if 2
    	}// if 1
    	else
    	{
    		msg1 = "First, is necessary to select any node.";
    		desktop.getDesktopTextArea().addText(msg1);
			JOptionPane.showMessageDialog(desktop, msg1,
					"Alert Message", JOptionPane.INFORMATION_MESSAGE);
    	}
    
    }
    
//  ****************************************************************************
    
    /** Move each vertex to the new position. */
    private void moveVertex(Vertex v)
    {
    	IPoint3d pIni, pNew;
    	Point pView;
    	Object obj;
    	String msg2 = "";
    	
    	pIni = v.getCoords();
    	pNew = this.changePointCoords(pIni);
    	
    	// verifica se já existe um nó naquela posição
    	pView = InquiryView.getPointTransformed(intFrame, pNew);
		obj = (Object)controller.getRepresents(pView);
		if ((obj == null) || (obj instanceof Edge))
		{
	    	v.setCoords(pNew);
	    	vertexMoved.add(v);
		}
		else
		{
			Vertex vExist = (Vertex)obj;
			Toolkit.getDefaultToolkit().beep();
			msg2 = "The node at " + InquiryView.getCoordsStr(v) +
			       " can't be moved because already exist another node at " +
			       InquiryView.getCoordsStr(vExist);
			DesktopTextArea.addText(msg2);
		}
    }    	

//  ****************************************************************************

    /** The vertex will be moved back to the original position. */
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
		msg = "[Undo] The nodes gone back to the original position.";
		DesktopTextArea.addText(msg);
    }

    
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo()
    {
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
        	MoveNodesCommand cmd = (MoveNodesCommand)super.clone();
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
