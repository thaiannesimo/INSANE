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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.mapping.Boundary;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;

/** This command is used to inquiry the selected elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/12/2007
 * @version 03/12/2007
 */
public class InquiryCommand implements Command {
	
    private InternalInterfaceMesh intFrame;
    private MeshPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** This constructor receives a desktop and the current internal frame*/
    public InquiryCommand(InternalInterfaceMesh parent) {
        this.intFrame = parent;     
    } 
    
//  ****************************************************************************
	
    public void execute() {
    	String msg = "";
    	Vertex v;
    	Object obj;
        this.controller = (MeshPrepController) this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        ArrayList<Object> selections = new ArrayList<Object>();
        selections = controller.getSelection();
    	
    	if (!selections.isEmpty())
    	{
    		msg = "\n" + bundle.getString("cmdInquiry_msg5") + selections.size() + bundle.getString("cmdInquiry_msg6");
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
    		
    		for (int i=0; i<selections.size(); i++)
    		{
    			obj = selections.get(i);
    		
    			if (obj instanceof Vertex)
    			{
    				v = (Vertex) obj;
    				msg = InquiryView.getVertexInfo(v, bundle);	
    			}
    		
    			if (obj instanceof Edge)
    			{
    				Edge edge = (Edge) obj;
    				msg = InquiryView.getEdgeInfo(edge, bundle);
    			}
    			
    			if (obj instanceof Face)
    			{
    				Face face = (Face) obj;
    				msg = InquiryView.getFaceInfo(face, dataStructure, bundle);
    			}
    			
    			if (obj instanceof Boundary)
    			{
    				Boundary boundary = (Boundary) obj;
    				msg = InquiryView.getBondaryInfo(boundary, bundle);
    			}
    			
    			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(msg);

    		}// for
    	}// if
    	else
    	{
    		msg = bundle.getString("dlgSelectMsg");
    		InsaneInterface frame = (InsaneInterface)intFrame.getOwner();
    		frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    	}
    }// execute
    
//  ****************************************************************************
	
    /** Impossible to undo. */
    public void undo() {
    }
	
//  ****************************************************************************
	
    /** Impossible to redo. */
    public void redo() {
    }
  
//	****************************************************************************   
}
