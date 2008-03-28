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

package br.ufmg.dees.insane.ui.rich.mesh.view.command;

import java.util.ArrayList;
import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/** This command is used sort the selected vertex.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 10/12/2007
 * @version 10/12/2007
 */
public class SortVertexCommand implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Vertex> vertexList;
    private HalfEdgeDataStructure dataStructure;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This command divide a frame at n parts. 
     * @param parent The InternalInterfaceMesh
     */
    public SortVertexCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;   
    }
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute() {
    	String msg = "";
    	Object obj;
    	this.frame = (InsaneInterface) intFrame.getOwner();
        this.controller = (MeshPrepController) this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
        this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.selected = controller.getSelection();
        this.vertexList = new ArrayList<Vertex>();
     
		if (!selected.isEmpty()) {   
			for (int i = 0; i < selected.size(); i++) {
				obj = selected.get(i);
				if (obj instanceof Vertex) {
					vertexList.add((Vertex) obj);
				}
			}
		}
		
		frame.getStatusBar().addText("Vertex selected before sort.");
		if (!vertexList.isEmpty()) {   
			for (int i = 0; i < vertexList.size(); i++) {
				Vertex v = vertexList.get(i);
				frame.getStatusBar().addText("Vertex [" + i + "]= v" + v.getId());
			}
		}
		
		Vertex v0 = new Vertex();
		v0.setCoords(new IPoint3d(0, 0, 0));
		frame.getStatusBar().addText("----------");
		frame.getStatusBar().addText("Vertex after sort.");
		if (!vertexList.isEmpty()) {   
			//ArrayList<Vertex> vertexSorted = ComputationalGeometry.sortBySelectionX(vertexList);
			ArrayList<Vertex> vertexSorted = ComputationalGeometry.polarSort(v0, vertexList);
			for (int i = 0; i < vertexSorted.size(); i++) {
				Vertex v = vertexSorted.get(i);
				frame.getStatusBar().addText("Vertex [" + i + "]= v" + v.getId());
			}
		}
    }   
    

//  ****************************************************************************
	
    /** */
    public void undo() {
    }
	
//  ****************************************************************************
	
    /** The redo method. */
    public void redo() {
    }
    
//  ****************************************************************************    
    
    /** {@inheritDoc} */
	public Object clone() {
        try {
        	SortVertexCommand cmd = (SortVertexCommand) super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//	****************************************************************************  
}
