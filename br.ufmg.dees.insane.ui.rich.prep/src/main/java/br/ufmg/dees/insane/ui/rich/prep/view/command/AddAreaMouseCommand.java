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

import java.util.ArrayList;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepControllerHE;
import br.ufmg.dees.insane.ui.rich.prep.view.DesktopPrep;
import br.ufmg.dees.insane.ui.rich.prep.view.InterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.TextAreaPanel;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 30/03/2007
 */
public class AddAreaMouseCommand implements Command, Cloneable {
	
    private InterfacePrep intFrame;
    private DesktopPrep desktop;
    @SuppressWarnings("unused")
	private DrawingArea da;
    private PrepControllerHE controller;
    private ArrayList selected = new ArrayList();
    private ArrayList<Vertex> vertexFace = new ArrayList<Vertex>();
    private ArrayList<Edge> edgeList = new ArrayList<Edge>();
    private TextAreaPanel DesktopTextArea;
	@SuppressWarnings("unused")
	private HalfEdgePrepModel modelHE;
	@SuppressWarnings("unused")
	private Vertex vStart, vEnd;
    private String msg = "";
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public AddAreaMouseCommand() {}  
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
        this.controller = (PrepControllerHE)this.intFrame.getView().getController();
        this.selected = controller.getSelection();
        this.da = this.intFrame.getView().getDrawingArea();
        this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
        this.DesktopTextArea = this.desktop.getDesktopTextArea();
        this.vertexFace.clear();
        this.edgeList.clear();

    	if (!selected.isEmpty())
    	{	
    		makeListOfEdges();
    		
    		//makeListOfVertex();
    		
    		setOrientation();
    		
    		updateModel();
    		
    		selected.clear();
    		
    		desktop.addToUndo((Command)this.clone());
    	}
    }  
    
//  ****************************************************************************
    
    /** Makes a list with the selected edges. */
    private void makeListOfEdges()
    {
    	Object obj;
    	
		for (int i=0; i<selected.size(); i++)
		{
			obj = (Object)selected.get(i);
			if (obj instanceof Edge)
			{
				edgeList.add((Edge)obj);
			}
		}
    }
    
//  ****************************************************************************
    
    /** Makes a list with the vertex of the selected edges. */
    @SuppressWarnings("unused")
	private void makeListOfVertex()
    {
    	Object obj;
    	Edge edge;
    	Vertex v1, v2;
		for (int i=0; i<selected.size(); i++)
		{
			obj = (Object)selected.get(i);
			if (obj instanceof Edge)
			{
				edge = (Edge)obj;
				v1 = edge.getVStart();
				if (!vertexFace.contains(v1))
					vertexFace.add(v1);
	    	
				v2 = edge.getVEnd();
				if (!vertexFace.contains(v2))
					vertexFace.add(v2);
			}
		}
		
		msg = "The vertex in the area are: ";
		for (int i=0; i<vertexFace.size(); i++)
		{
			msg += "v " + vertexFace.get(i).getId() + "  |  ";
		}
		DesktopTextArea.addText(msg);
    }
    
    
//  ****************************************************************************
    
    /** Makes a list with the vertex of the selected edges. */
    private void setOrientation()
    {
    	//Object obj;
    	Edge edgeNext, edgePrev;
    	Vertex e1Vi, e1Vf, e2Vi, e2Vf;
    	
		for (int i=0; i<edgeList.size(); i++)
		{
			edgePrev = edgeList.get(i);
			
			if (i == edgeList.size()-1)
			{
				edgeNext = edgeList.get(0);
			}
			else
			{
				edgeNext = edgeList.get(i+1);
			}
			
			e1Vi = edgePrev.getVStart();
			e1Vf = edgePrev.getVEnd();
			
			e2Vi = edgeNext.getVStart();
			e2Vf = edgeNext.getVEnd();
			
			// case 1
			if ( e2Vi.equals(e1Vi) );
			{
				edgePrev.setVStart(e1Vf);
				edgePrev.setVEnd(e1Vi);
			}
			
			// case 2
			if ( e2Vf.equals(e1Vi) );
			{
				edgePrev.setVStart(e1Vf);
				edgePrev.setVEnd(e1Vi);
				
				edgeNext.setVStart(e2Vf);
				edgeNext.setVEnd(e2Vi);
			}
			
			// case 3
			if ( e2Vf.equals(e1Vf) );
			{
				edgeNext.setVStart(e2Vf);
				edgeNext.setVEnd(e2Vi);
			}
		}
		DesktopTextArea.addText("\nVerifique as arestas");
    }
    
//  ****************************************************************************    
    
    /** Updates de model and drawing area. */
    private void updateModel()
    {    
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
    }

//  ****************************************************************************
	
    /** Impossible to undo - not implemented yet */
    public void undo()
    {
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
        	AddAreaMouseCommand cmd = (AddAreaMouseCommand)super.clone();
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
