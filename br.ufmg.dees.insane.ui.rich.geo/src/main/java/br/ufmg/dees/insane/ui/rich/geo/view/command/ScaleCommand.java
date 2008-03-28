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

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.ScaleTransform;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.ScaleDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * This command is used to scale the objects.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 11/09/2007
 */
public class ScaleCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private HalfEdgeDataStructure dataStructure;
    private PrepViewState state;
    private DrawingArea da;
    private ArrayList<Object> selected;
    private ScaleDialog dlg;
    private ArrayList<Edge> edgeList;
    private ArrayList<Vertex> vertexList;
    private IMatrix matrixTransform;
    private double Sx, Sy, Sz, t1, t2, t3;
 
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public ScaleCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.dataStructure = (this.intFrame.getModel()).getDataStructure();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.selected = new ArrayList<Object>();
		this.selected = controller.getSelection();
		this.edgeList = new ArrayList<Edge>();
		this.vertexList = new ArrayList<Vertex>();
	
		if (!selected.isEmpty())
		{	
			state.getVertexVisualizable().setCoordsOn(true);
			da.repaint();
			dlg = new ScaleDialog(frame);
			dlg.setVisible(true);
	    	t1 = dlg.getPx();    t2 = dlg.getPy();    t3 = dlg.getPz();
			Sx = dlg.getSfx();   Sy = dlg.getSfy();   Sz = dlg.getSfz();

			if (dlg.getOptionButton() == 0 )
			{		
				// monta a matriz de transforma��o
				this.setScale(Sx, Sy, Sz);
				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = selected.get(i);
					if (obj instanceof Edge) { this.scaleEdge((Edge)obj); }
					if (obj instanceof Face) { this.scaleFace((Face)obj); }
				}					
				
				this.selected.clear();
				controller.compose();
				state.getVertexVisualizable().setCoordsOn(false);
				da.repaint();
				controller.getModel().update();
				frame.addToUndo((Command)this.clone());
				
				CancelCommand cancel = new CancelCommand(intFrame);
				cancel.execute();
			}
			else
			{
				state.getVertexVisualizable().setCoordsOn(false);
				da.repaint();
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectMsg");
        	JOptionPane.showMessageDialog(null, msg,
        	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
		}
    }
	
//  ****************************************************************************
	
	/** Aplly a rotation to the edge. */
	private void scaleEdge(Edge edge)
	{
		if (!edgeList.contains(edge)) { edgeList.add(edge); } 
		
		IPoint3d p1, p2;
		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
		
		if (!vertexList.contains(v1))
		{ 
			vertexList.add(v1);
			p1 = this.getPointScaled(v1.getCoords());
	    	v1.setCoords(p1);
		}
		if (!vertexList.contains(v2)) 
		{ 
			vertexList.add(v2); 
			p2 = this.getPointScaled(v2.getCoords());
	    	v2.setCoords(p2);
		}

		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointScaled(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(edge.getVStart().getCoords(), ctrl1n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointScaled(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.getPointScaled(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(edge.getVStart().getCoords(), ctrl1n, ctrl2n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arcCurve = (Arc)edge.getShapeCurve();
			IPoint3d pc = this.getPointScaled(arcCurve.getCenter());
			IPoint3d pax = this.getPointScaled(arcCurve.getAuxiliarPoint());
			Curve newCurve = new Arc(pc, edge.getVStart().getCoords(), edge.getVEnd().getCoords(), pax);
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			IPoint3d pc = this.getPointScaled(circle.getCenter());
			Curve newCurve = new Circle(pc, edge.getVStart().getCoords());
			edge.setShapeCurve(newCurve);
		}
	}
	
//  ****************************************************************************
	
	/** Aplly scale to the face's edges. */
	private void scaleFace(Face face)
	{	
		LinkedList<Edge> edgefaceList = new LinkedList<Edge>();
		edgefaceList = dataStructure.getEdges(face);
		for (int i=0; i<edgefaceList.size(); i++)
		{
			this.scaleEdge(edgefaceList.get(i));
		}
	}	
	
//  ****************************************************************************
	
	/** Compose the transformation matrix to scale. */
	private void setScale(double sx, double sy, double sz)
	{
    	Translation    translation1 = new Translation(-t1,-t2,-t3);
    	Transformation scaleTransf  = new ScaleTransform(sx,sy,sz);
    	Translation    translation2 = new Translation(t1,t2,t3);

    	IMatrix matTranslation1 = translation1.getMatrix();
		IMatrix matScale        = scaleTransf.getMatrix();
		IMatrix matTranslation2 = translation2.getMatrix();
		
    	IMatrix matResult1 = new IMatrix(4,4);
		matResult1.mul(matTranslation1, matScale);
		
    	matrixTransform = new IMatrix(4,4);
		matrixTransform.mul(matResult1, matTranslation2);
	}
 
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointScaled(IPoint3d p3d)
    { 
		IMatrix matPt = new IMatrix(1,4);
	
        matPt.setElement(0,0,p3d.getX());
        matPt.setElement(0,1,p3d.getY());
        matPt.setElement(0,2,p3d.getZ());
        matPt.setElement(0,3,1);
 
        matPt.mul(matrixTransform);

        double x = matPt.getElement(0,0);
        double y = matPt.getElement(0,1);
        double z = matPt.getElement(0,2);

        return new IPoint3d(x,y,z);
    }

//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
    	this.vertexList = new ArrayList<Vertex>();
    	this.setScale(1/Sx, 1/Sy, 1/Sz);
    	
		for (int i=0; i<edgeList.size(); i++)
		{
			this.scaleEdge(edgeList.get(i));
		}
		
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    	this.vertexList = new ArrayList<Vertex>();
    	this.setScale(Sx, Sy, Sz);
    	
		for (int i=0; i<edgeList.size(); i++)
		{
			this.scaleEdge(edgeList.get(i));
		}
    	
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	ScaleCommand cmd = (ScaleCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
