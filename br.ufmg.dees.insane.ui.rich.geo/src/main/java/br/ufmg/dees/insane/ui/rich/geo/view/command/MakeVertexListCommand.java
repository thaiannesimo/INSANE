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

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command makes a open face with the selected edges.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 09/12/2007
 * @version 09/12/2007
 */

public class MakeVertexListCommand implements Command, Cloneable {
	
    private InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeSortedList;
    private DrawingArea da;
	private HalfEdgeDataStructure dataStructure;
	private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public MakeVertexListCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	
    	bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.frame = (InsaneInterface) intFrame.getOwner();
        this.controller = (GeoPrepController) this.intFrame.getView().getController();
        this.selected = new ArrayList<Object>();
        this.selected = controller.getSelection(); 
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.vertexList = new ArrayList<Vertex>();
        this.edgeSortedList = new ArrayList<Edge>();
        
    	if (!selected.isEmpty() && (selected.size() >= 2)) {	
    		this.putEdgesInOrder();

    		if (edgeSortedList.size() >= 2) {
    			
    		}
    	}
    } 
    
//  ****************************************************************************
    
    /** It puts in order the selected edges (clockwise or counter-clockwise).*/
	private void putEdgesInOrder()
    {
		//----------------------------------------------------------------------
    	// Makes a list of edges.
    	ArrayList<Edge> edgeList  = new ArrayList<Edge>();
    	Object obj;
    	for (int i=0; i<selected.size(); i++)
		{
			obj = selected.get(i);
			if (obj instanceof Edge)
			{
				edgeList.add((Edge)obj);
			}
		}
				
		//----------------------------------------------------------------------
		// Puts in order the edgeList.

    	Vertex vLast = edgeList.get(0).getVStart();
		vertexList.add(vLast);
		
		int cont = 0;
		int maxLoop = edgeList.size();

		for (int i=0; i<maxLoop; i++)
		{ 
			cont = i + 1;
			for (int j=0; j<edgeList.size(); j++) 
			{
				Edge ed = edgeList.get(j);

				if ((ed.getVStart().equals(vLast)) || (ed.getVEnd().equals(vLast)))
				{
					if (ed.getVStart().equals(vLast))
					{ vLast = ed.getVEnd(); }
					else  
					{ vLast = ed.getVStart(); }
					if (!edgeSortedList.contains(ed)) { edgeSortedList.add(ed); }
					if (!vertexList.contains(vLast)) { vertexList.add(vLast); }
				}
			}
			if (edgeSortedList.size() == edgeList.size()) { maxLoop = i+1; }
		}
		
		System.out.println("Vertex list.");
		for (int k=0; k<vertexList.size(); k++) {
			System.out.println("v[" + k + "]: " + vertexList.get(k).getId());
		}
		
		
    	Vertex vRef = new Vertex("", new IPoint3d(0, 0, 0));
		ArrayList<Vertex> vertexSorted = new ArrayList<Vertex>();
		vertexSorted = ComputationalGeometry.polarSort(vRef, vertexList);
		
		vertexSorted.add(vertexList.get(vertexList.size()-1));
		
		System.out.println("\nVertex list sorted.");
		for (int k=0; k<vertexSorted.size(); k++) {
			System.out.println("v[" + k + "]: " + vertexSorted.get(k).getId());
		}
    }

    
//  ****************************************************************************
	
    /** Removes the last face. */
    public void undo()
    {

    }
	
//  ****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo()
    {

    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	MakeVertexListCommand cmd = (MakeVertexListCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
