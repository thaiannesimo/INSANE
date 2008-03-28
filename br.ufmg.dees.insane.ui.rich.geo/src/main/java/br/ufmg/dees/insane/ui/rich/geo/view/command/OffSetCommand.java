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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerKFMH;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerME;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMF;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.OpEulerMV;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.OffsetDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/** This command makes copies in 3D.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 23/02/2007
 * @version 11/09/2007
 */
public class OffSetCommand implements Command, Cloneable {
	
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private DrawingArea da;
    private GeoPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private ArrayList<Object> selected = new ArrayList<Object>();
    private Vertex newV1, newV2;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeBroken;
    private ArrayList<Edge> edgesList;
    private int copyNun, contOverlap, numObjSelected;
    private String axisDir;
    private double dist, dx, dy, dz;
    private ResourceBundle bundle;
    
//  ****************************************************************************
	
    /** The default constructor */
    public OffSetCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;  
    } 
    
//  ****************************************************************************
	
    /** Make copies of the selected edges. */
    public void execute()
    {
    	String msg1;
    	Object obj;
    	int totalCopies;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
        this.controller = (GeoPrepController)this.intFrame.getView().getController();
        this.da = this.intFrame.getView().getDrawingArea();
        this.dataStructure = (this.intFrame.getModel()).getDataStructure();
        this.selected = controller.getSelection();
        this.contOverlap = 0;
        this.vertexList = new ArrayList<Vertex>();
        this.edgeBroken = new ArrayList<Edge>();
        this.edgesList = new ArrayList<Edge>();
        
		// percorre todos os elementos selecionados para copiar...
    	if (!selected.isEmpty())
    	{	
    		numObjSelected = selected.size();
    		OffsetDialog dlg = new OffsetDialog(intFrame);
			if (dlg.getOptionButton() == 0 )
			{
				totalCopies = dlg.getNumCopies();
				this.dist    = dlg.getDistance();
				this.axisDir = dlg.getAxisDirecion();
				
				// {"dlgOffSet_msg5", "C�pia paralela:  Eixo [ " }, 
				// {"dlgOffSet_msg6", " ]  /  Dist�ncia [ " }, 
				msg1 = bundle.getString("dlgOffSet_msg5") + axisDir + 
				       bundle.getString("dlgOffSet_msg6") + dist +  " ]"; 
				frame.getStatusBar().addText(msg1);
				
				copyNun = 1;
    		
				while (copyNun <= totalCopies)
				{
					for (int i=0; i<selected.size(); i++)
					{
						obj = selected.get(i);
						if (obj instanceof Edge)
							{ this.copyEdge((Edge)obj); }
						if (obj instanceof Face)
							{ this.copyFace((Face)obj); }
					}
					copyNun++;	
				}
//				controller.compose();
//				da.repaint();
//				controller.fit();
				controller.getModel().update();
	    		SelectClearCommand cmd = new SelectClearCommand(intFrame);
	    		cmd.execute();
				
				frame.addToUndo((Command)this.clone());
				selected.clear();
				this.checkVertexOverlap();
			}// if 2
    	}// if 1
    	else
    	{
    		// {"dlgSelectMsg", "Selecione alguns elementos."},
    		msg1 = bundle.getString("dlgSelectMsg");
    		frame.getStatusBar().addText(msg1);
			JOptionPane.showMessageDialog(frame, msg1,
					bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    	}

    }
    
//  ****************************************************************************
    
    /** Makes a parallel copy of an edge.
     *  Returns a new edge or a exist edge. */
    private Edge copyEdge(Edge edge)
    {		
    	dx = 0; dy = 0; dz = 0;
    	
    	if (axisDir == "X")// eixo x
    		dx = (copyNun * dist);
    	
    	if (axisDir == "Y")// eixo Y
    		dy = (copyNun * dist);
    	
    	if (axisDir == "Z")// Eixo z
    		dz = (copyNun * dist);

    	
    	// obtem as coordenadas dos v�rtices da aresta corrente
    	IPoint3d p1e = edge.getVStart().getCoords();
    	IPoint3d p2e = edge.getVEnd().getCoords();
 
    	
    	// cria novos pontos com o afastamento indicado
    	IPoint3d p1n = new IPoint3d(changePointCoords(p1e));
    	IPoint3d p2n = new IPoint3d(changePointCoords(p2e));
    		
    	
		// cria novos v�rtices com os pontos transladados.
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
    	
		newV1 = opMVFS.makeVertex(p1n);
		if (!vertexList.contains(newV1)) { vertexList.add(newV1); }
		
		newV2 = opMVFS.makeVertex(p2n);
		if (!vertexList.contains(newV2)) { vertexList.add(newV2); }
		
		
		// cria nova aresta
		OpEulerME opMEV = new OpEulerME(dataStructure);
		Edge newEdge = opMEV.makeEdge(newV1, newV2);
		
		
		// verifica se a aresta representa uma curva.
		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(p1n, ctrl1n, p2n);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.changePointCoords(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.changePointCoords(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(p1n, ctrl1n, ctrl2n, p2n);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arcCurve = (Arc)edge.getShapeCurve();
			IPoint3d pcn = this.changePointCoords(arcCurve.getCenter());
			IPoint3d pax = this.changePointCoords(arcCurve.getAuxiliarPoint());
			Curve newCurve = new Arc(pcn, p1n, p2n, pax);
			newEdge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			IPoint3d pc = this.changePointCoords(circle.getCenter());
			Curve newCurve = new Circle(pc, p1n);
			newEdge.setShapeCurve(newCurve);
		}
		else
		{
			Curve newCurve = null;
			newEdge.setShapeCurve(newCurve);
		}

		edgesList.add(newEdge);
		
		return newEdge;
    }
    
//  ****************************************************************************
    
    /** Make a parallel copy of a Face. */
    private void copyFace(Face face)
    {
    	LinkedList<HalfEdge> newHalfEdges;
    	List<HalfEdge> heLoop;
		ArrayList<Edge> edgesLoop;
		ArrayList<Edge> newEdgesList;
    	ArrayList<Face> holeList = new ArrayList<Face>();
    	int nLoops = face.getLoopList().size();
    	
    	for (int m=0; m<nLoops; m++)
    	{
    		heLoop = new LinkedList<HalfEdge>();
    		heLoop = face.getLoopList().get(m).getHalfEdgeList();
    		
    		// monta uma lista com as arestas do loop m.
    		edgesLoop = new ArrayList<Edge>();
    		for (int i=0; i<heLoop.size(); i++) { edgesLoop.add(heLoop.get(i).getEdge()); }

    		// copia as arestas de cada loop e adiciona numa lista. 
    		Edge edge;
    		newEdgesList = new ArrayList<Edge>();
    		for (int j=0; j<edgesLoop.size(); j++)
    		{
    			edge = this.copyEdge(edgesLoop.get(j));
    			newEdgesList.add(edge);
    		}
    		
    		newHalfEdges = new LinkedList<HalfEdge>();
    		newHalfEdges = FaceTools.getHalfEdgesToFace(newEdgesList);
    		OpEulerMF opMF = new OpEulerMF(dataStructure);
    		Face newFace = opMF.makeFace(newHalfEdges);
    		holeList.add(newFace);
    		
    	}// end for
    	
    	// cria os furos
    	if (nLoops > 1)
		{
			for (int n=1; n<holeList.size(); n++)
			{
	    		OpEulerKFMH opKFMRH = new OpEulerKFMH(this.dataStructure);
	    		opKFMRH.makeHole(holeList.get(0), holeList.get(n));
	    		controller.compose();
	    		da.repaint();
			}
		}
    }
    
//  ****************************************************************************
    
//    /** Break de edge at vertex intersection. */
//    private void breakAtIntersection(Edge edge, Vertex vn)
//    {
//    	Vertex eV1, eV2;
//    	Edge newEdge1, newEdge2;
//    	
//    	eV1 = edge.getVStart();
//    	eV2 = edge.getVEnd();
//    	
//		OpEulerMEV op = new OpEulerMEV(dataStructure);
//		newEdge1 = op.makeEdge(eV1, vn);
//		newEdge2 = op.makeEdge(vn, eV2);
//				
//		controller.add(newEdge1);
//		controller.add(newEdge2);
//		
//		edgeBroken.add(edge);
//		controller.remove(edge);
//		
//		controller.compose();
//		controller.renumElements();
//    }    

//  ****************************************************************************

    /** Remove the edges that was copied. */
    public void undo()
    {
		for (int j=0; j<vertexList.size(); j++)
		{
			controller.remove(vertexList.get(j));		
		}
		
		if (edgeBroken.size() > 0)
		{
			for (int k=0; k<numObjSelected+1; k++)
			{
				controller.add(edgeBroken.get(k));
			}
		}
		controller.renumElements();
		controller.compose();
		da.repaint();
		controller.fit();
		controller.getModel().update();	    	
    }
	
//  ****************************************************************************
	
    /** Impossible to redo - not implemented. */
    public void redo() 
    {
		OpEulerMV opMVFS = new OpEulerMV(dataStructure);
    	for (int i=0; i<vertexList.size(); i++)
    	{
    		opMVFS.addVertex(vertexList.get(i));
    	}
    	
		OpEulerME opMEV = new OpEulerME(dataStructure);
    	for (int i=0; i<edgesList.size(); i++)
    	{
    		opMEV.addEdge(edgesList.get(i));
    	}
    	
		controller.renumElements();
		controller.compose();
		controller.getModel().update();
		da.repaint();
		controller.fit();
    }
    
//  ****************************************************************************
    
    /** Change the coords of the point by the increments dx, dy and dz. */
    private IPoint3d changePointCoords(IPoint3d p3d)
    {
    	IPoint3d pChanged = new IPoint3d(p3d.getX() + dx, p3d.getY() + dy, p3d.getZ() + dz);
    	return pChanged;
    }
    
//  ****************************************************************************
    
    /** Verify if exist elements overlap*/
    private void checkVertexOverlap()
    {
    	String msg = "";
		if (contOverlap != 0)
		{
			msg = "[ " + contOverlap + " ] " + bundle.getString("dlgOffSet_msg7");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(frame, msg,
					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
		}
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	OffSetCommand cmd = (OffSetCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }     
    
//	****************************************************************************  
}
