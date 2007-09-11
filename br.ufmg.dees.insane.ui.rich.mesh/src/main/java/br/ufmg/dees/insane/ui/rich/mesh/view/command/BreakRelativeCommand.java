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

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.view.dialog.BreakAtDialog;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This command break a frame with a relative distance.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 11/09/2007
 */
public class BreakRelativeCommand implements Command, Cloneable {
	
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private MeshPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private HalfEdgeDataStructure dataStructure;
    private Edge oldEdge, newEdge1, newEdge2;
    private Vertex newVertex;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The constructor. */
    public BreakRelativeCommand(InternalInterfaceMesh parent)
    {
        this.intFrame = parent;   
    } 
    
//  ****************************************************************************
	
    /** The execute method. */
    public void execute()
    {
    	Vertex v1, v2;
    	IPoint3d p3d;
    	String msg = "";
    	this.frame = (InsaneInterface)intFrame.getOwner();
        this.controller = (MeshPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getController().getMeshModel()).getDataStructure();
        this.selected = controller.getSelection();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	if ((selected.size() == 1) && (selected.get(0) instanceof Edge))
    	{	
            Object obj = selected.get(0);
			Edge edge = (Edge)obj;
			if (edge.getShapeCurve() == null)
			{
				v1 = edge.getVStart();
				v2 = edge.getVEnd();

				double deltaX = v2.getCoords().x - v1.getCoords().x;
				double deltaY = v2.getCoords().y - v1.getCoords().y;
				double deltaZ = v2.getCoords().z - v1.getCoords().z;
				double lenght = v1.getCoords().distance(v2.getCoords());

				double px = deltaX / lenght;
				double py = deltaY / lenght;
				double pz = deltaZ / lenght;

				this.intFrame.getView().getDrawingArea().repaint();

				BreakAtDialog dlg = new BreakAtDialog(intFrame);

				// {"dlgBreakAt_msg0", "Quebrar a aresta "},
				dlg.setTitle(bundle.getString("dlgBreakAt_msg0") + edge.getId());
				dlg.setEdgeLenght(""+lenght);
				dlg.setEdgeVStart(InquiryView.getVertexInfo(v1, bundle));
				dlg.setEdgeVEnd(InquiryView.getVertexInfo(v2, bundle));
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

					OpEulerMVFS opMVFS = new OpEulerMVFS(this.dataStructure);
					newVertex = opMVFS.makeVertex(p3d);

					this.breakAtIntersection(edge, newVertex);

					// {"dlgBreakAt_msg14", "A aresta foi quebrada."},
					frame.getStatusBar().addText(bundle.getString("dlgBreakAt_msg14"));

					CancelCommand cmd = new CancelCommand(intFrame);
					cmd.execute();
				}
				else
				{
					CancelCommand cmd = new CancelCommand(intFrame);
					cmd.execute();
				}
			}
			else
			{
	    		msg = bundle.getString("cmdBreak_msg4");
	    		frame.getStatusBar().addText(msg);
	    		JOptionPane.showMessageDialog(frame, msg,
	    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
			}
    	}
    	else
    	{
    		// {"dlgBreakAt_msg15", "Selecione a aresta a ser quebrada."},
    		msg = bundle.getString("dlgBreakAt_msg15");
    		frame.getStatusBar().addText(msg);
    		JOptionPane.showMessageDialog(frame, msg,
    				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    	}
    	controller.renumElements();
		controller.getMeshModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
		newEdge1 = opMEV.makeEdge(eV1, vn);
		newEdge2 = opMEV.makeEdge(vn, eV2);
		
		oldEdge = edge;
		controller.remove(edge);
		controller.compose();
		frame.addToUndo((Command)this.clone());
    }    
  
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();
    	
    	OpEulerMEV opMEV = new OpEulerMEV(dataStructure);
		if (!plnSub.getEdgeList().contains(oldEdge)) { opMEV.addEdge(oldEdge); }

		controller.remove(newEdge1);
		controller.remove(newEdge2);
		controller.remove(newVertex);
		controller.renumElements();
		controller.compose();
		controller.getMeshModel().update();
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented yet */
    public void redo()
    {
    	frame.nothingToUndo();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	BreakRelativeCommand cmd = (BreakRelativeCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
   
//	****************************************************************************  
}
