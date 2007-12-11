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
import java.util.List;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.BreakAtDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;

/** This command breaks an edge with a relative distance.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 05/03/2007
 * @version 11/09/2007
 */
public class BreakRelativeCommand implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private ArrayList<Face> originalFaces;
    private HalfEdgeDataStructure dataStructure;
    private Edge oldEdge, newEdge1, newEdge2;
    private Vertex newVertex;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The constructor. */
    public BreakRelativeCommand(InternalInterfaceGeo parent)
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
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.originalFaces = new ArrayList<Face>();
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());

    	if ((selected.size() == 1) && (selected.get(0) instanceof Edge))
    	{	
            Object obj = selected.get(0);
			Edge edge = (Edge)obj;
			if (edge.getShapeCurve() == null)
			{
				v1 = edge.getVStart();
				v2 = edge.getVEnd();

				double deltaX = v2.getCoords().getX() - v1.getCoords().getX();
				double deltaY = v2.getCoords().getY() - v1.getCoords().getY();
				double deltaZ = v2.getCoords().getZ() - v1.getCoords().getZ();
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
						p3d = new IPoint3d(v1.getCoords().getX() + a, 
								v1.getCoords().getY() + b,
								v1.getCoords().getZ() + c);
					}
					else
					{
						p3d = new IPoint3d(v2.getCoords().getX() + -a,
								v2.getCoords().getY() + -b,
								v2.getCoords().getZ() + -c);
					}

					OpEulerMV opMVFS = new OpEulerMV(this.dataStructure);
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
		controller.getModel().update();
		selected.clear();
    }
    
//  ****************************************************************************
    
    /** Break de edge at vertex intersection. */
    private void breakAtIntersection(Edge edge, Vertex vn)
    {
    	Vertex eV1, eV2;
    	
    	eV1 = edge.getVStart();
    	eV2 = edge.getVEnd();
    	
		OpEulerME opMEV = new OpEulerME(dataStructure);
		newEdge1 = opMEV.makeEdge(eV1, vn);
		newEdge2 = opMEV.makeEdge(vn, eV2);
		
		oldEdge = edge;
		
		// Verify if this edge is a boundary of some face.
		ArrayList<ArrayList<Edge>> newEdgesSet = this.getEdgesToStore(edge);
		if (!newEdgesSet.isEmpty())
		{
			ArrayList<Edge> newEdgesList;
			LinkedList<HalfEdge> newHalfEdges;

			controller.remove(edge);

			OpEulerMF opMF = new OpEulerMF(dataStructure);

			for (int i=0; i<newEdgesSet.size(); i++)
			{
				newEdgesList = new ArrayList<Edge>();
				newEdgesList = newEdgesSet.get(i);
				newEdgesList.add(newEdge1);
				newEdgesList.add(newEdge2);

				newHalfEdges = new LinkedList<HalfEdge>();
				newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
				opMF.makeFace(newHalfEdges);
			}
		}
		else
		{
			controller.remove(edge);
		}

		controller.compose();
		frame.addToUndo((Command)this.clone());
    }   
    
//  ****************************************************************************
    
    /** It returns a list of the edges of each face that will be used
     * to compose the new faces. */
	private ArrayList<ArrayList<Edge>> getEdgesToStore(Edge edge)
	{
		Face face;
		HalfEdge heL = edge.getLeftHalfEdge();
		HalfEdge heR = edge.getRightHalfEdge();
		List<HalfEdge> halfEdgesFace;
		ArrayList<Edge> edgeToStore;
		ArrayList<ArrayList<Edge>> newEdgesSet = new ArrayList<ArrayList<Edge>>();
		
		List<Face> listFace = dataStructure.getPlanarSubdivision().getFaceList();
		for (int i=0; i<listFace.size(); i++)
		{
			face = listFace.get(i);
			halfEdgesFace = new LinkedList<HalfEdge>();
			edgeToStore = new ArrayList<Edge>();
			
			halfEdgesFace = dataStructure.getHalfEdgesFace(face);
			
			// verify the half-edges list of each face
	        if ( (halfEdgesFace.contains(heL)) || (halfEdgesFace.contains(heR)) )
	        {
	        	if (halfEdgesFace.contains(heL)) { halfEdgesFace.remove(heL); }
	        	if (halfEdgesFace.contains(heR)) { halfEdgesFace.remove(heR); }
	        	
	        	for (int j=0; j<halfEdgesFace.size(); j++)
	        	{
	        		edgeToStore.add(halfEdgesFace.get(j).getEdge());
	        	}
	 	       originalFaces.add(face);
		       newEdgesSet.add(edgeToStore);
	        }
		}
		
		return newEdgesSet;
	}    
  
//  ****************************************************************************
	
    /** Remake the old edge. */
    public void undo()
    {
    	PlanarSubdivision plnSub = dataStructure.getPlanarSubdivision();

		controller.remove(newEdge1);
		controller.remove(newEdge2);
		controller.remove(newVertex);
		
    	OpEulerME opMEV = new OpEulerME(dataStructure);
		if (!plnSub.getEdgeList().contains(oldEdge)) { opMEV.addEdge(oldEdge); }
    	
		if (!originalFaces.isEmpty())
    	{
    		OpEulerMF opMF = new OpEulerMF(dataStructure);
    		for (int i=0; i<originalFaces.size(); i++)
    		{
    			opMF.addFace(originalFaces.get(i));
    		}
    	}
		
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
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
