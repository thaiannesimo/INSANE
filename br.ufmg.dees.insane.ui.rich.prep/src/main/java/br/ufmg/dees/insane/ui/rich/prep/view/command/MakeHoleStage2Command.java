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
import java.util.LinkedList;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKFMRH;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMFKRH;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.Circle;

/**
 * This command creates a hole in a face.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 11/09/2007
 */
public class MakeHoleStage2Command implements Command, Cloneable {
	
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected;
    private ArrayList<Edge> edgeList;
	private HalfEdgeDataStructure dataStructure;
	private Boolean closedPolygon;
	private ResourceBundle bundle;
	private Face face1, face2;
    
//  ****************************************************************************
	
    /** The defalut Constructor */
    public MakeHoleStage2Command(InternalInterfacePrep parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.selected = controller.getSelection();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        
        OpEulerKFMRH opKFMRH = new OpEulerKFMRH(this.dataStructure);
        
    	if (!selected.isEmpty() && (selected.size()>=2))
    	{	
            edgeList = new ArrayList<Edge>();
    		edgeList = this.makeListOfEdges();

    		if (closedPolygon == true)
    		{
    			OpEulerMF opMF = new OpEulerMF(dataStructure);
    			if ((edgeList.size() == 1) && (edgeList.get(0).getShapeCurve() instanceof Circle) )
    			{
    	        	LinkedList<HalfEdge> heList = new LinkedList<HalfEdge>();
    	        	heList.add(edgeList.get(0).getLeftHalfEdge());
    				face2 = opMF.makeFace(heList);
    				opKFMRH.makeHole(face1, face2);
    			}
    			if (edgeList.size() >= 3)
    			{
    				face2 = opMF.makeFace(FaceTools.getHalfEdgesToFace(edgeList));
    				opKFMRH.makeHole(face1, face2);
    			}
    			
    			controller.compose();
    			controller.renumElements();
    			controller.getModel().update();
    			controller.unSelectAll();
    			selected.clear();
    			frame.addToUndo((Command)this.clone());
    			
    			// {"cmdMakeHole_msg3", "O furo foi criado."},
    			frame.getStatusBar().addText(bundle.getString("cmdMakeHole_msg3"));

                CancelCommand cmd = new CancelCommand(intFrame);
                cmd.execute();
    		}
    		else
    		{
    			// {"cmdMakeHole_msg4", "A sele��o n�o define um poligono fechado. Selecione as arestas no sentido hor�rio ou anti-hor�rio."},
    			String msg = bundle.getString("cmdMakeHole_msg4");
    			this.printMessage(msg);
                CancelCommand cmd = new CancelCommand(intFrame);
                cmd.execute();
    		}	
    	}
    	else
    	{
    		// {"cmdMakeHole_msg5", "Selecione pelo menos 2 objetos."},
			String msg = bundle.getString("cmdMakeHole_msg5");
			this.printMessage(msg);
            CancelCommand cmd = new CancelCommand(intFrame);
            cmd.execute();
    	}
    }  
    
//  ****************************************************************************
    
    /** Makes a list with the selected edges. */
    private ArrayList<Edge> makeListOfEdges()
    {
    	Object obj;
    	ArrayList<Edge> edgeList  = new ArrayList<Edge>();
    	
		for (int i=0; i<selected.size(); i++)
		{
			obj = selected.get(i);
			if (obj instanceof Edge)
			{
				edgeList.add((Edge)obj);
			}
		}
		
		if ((edgeList.size() == 1) && (edgeList.get(0).getShapeCurve() instanceof Circle) ) 
		{
			closedPolygon = true;
		}
		else if (edgeList.size() >= 3)
		{
			// Verify if the forms a closed polygon.
			Edge edFirst = edgeList.get(0);
			Edge edLast  = edgeList.get(edgeList.size()-1);
			Edge edLast2 = edgeList.get(edgeList.size()-2);
			
			Vertex edFirstVi = edFirst.getVStart();
			Vertex edFirstVf = edFirst.getVEnd();
			
			Vertex edLastVi = edLast.getVStart();
			Vertex edLastVf = edLast.getVEnd();
			
			Vertex edLast2Vi = edLast2.getVStart();
			Vertex edLast2Vf = edLast2.getVEnd();
			
			if ( (edLastVi.equals(edFirstVi)) || (edLastVf.equals(edFirstVi)) ||
				 (edLastVi.equals(edFirstVf)) || (edLastVf.equals(edFirstVf)))
			{
				if ((edLastVi.equals(edLast2Vi)) || (edLastVf.equals(edLast2Vi)) ||
					(edLastVi.equals(edLast2Vf)) || (edLastVf.equals(edLast2Vf)))
				{ closedPolygon = true; }
				else
				{ closedPolygon = false; }	
			}
			else
			{ closedPolygon = false; }
		}
		else
		{ closedPolygon = false; }

		return edgeList;
    }
    
//  ****************************************************************************
    
    /** Sets the face1 variable. */
    public void setMainFace(Face face)
    {
    	this.face1 = face;
    }
    
//  ****************************************************************************  
    
    /** It prints a message in a desktop text area and in a message dialog. */
    private void printMessage(String msg)
    {
    	((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
    	JOptionPane.showMessageDialog(null, msg,
    			bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    }    
  
//  ****************************************************************************
	
	 /** The [redo] command - Not implemented yet. */
    public void undo()
    {
		OpEulerMFKRH opMFKRH = new OpEulerMFKRH(this.dataStructure);
		opMFKRH.removeHole(face1, face2);
		controller.compose();
		controller.renumElements();
		controller.getModel().update();
		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMakeHole_msg7"));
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
        	MakeHoleStage2Command cmd = (MakeHoleStage2Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
