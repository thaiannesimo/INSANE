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
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.geo.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.dialog.RotateDialog;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 11/09/2007
 */
public class RotateCommand implements Command, Cloneable {
    
    private final InternalInterfaceGeo intFrame;
    private InsaneInterface frame;
    private GeoPrepController controller;
    private DrawingArea da;
    private ArrayList<Object> selected;
    private PrepViewState state;
    private RotateDialog dlg;
    private HalfEdgeDataStructure dataStructure;
    private IMatrix matrixTransform;
    private ArrayList<Vertex> vertexList;
    private ArrayList<Edge> edgeList;
 
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public RotateCommand(InternalInterfaceGeo parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.dataStructure = (this.intFrame.getModel()).getDataStructure();
		this.vertexList = new ArrayList<Vertex>();
		this.edgeList = new ArrayList<Edge>();
		this.selected = new ArrayList<Object>();
		this.selected = controller.getSelection();

		if (!selected.isEmpty())
		{
			state.getVertexVisualizable().setCoordsOn(true);
			da.repaint();
			dlg = new RotateDialog(frame);
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0 )
			{				
				this.setRotation(dlg.getAngle());
				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = selected.get(i);
					if (obj instanceof Edge) { this.rotateEdge((Edge)obj); }
					if (obj instanceof Face) { this.rotateFace((Face)obj); }
				}
				selected.clear();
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
	private void rotateEdge(Edge edge)
	{
		if (!edgeList.contains(edge)) { edgeList.add(edge); } 
		
		IPoint3d p1, p2;
		Vertex v1 = edge.getVStart();
		Vertex v2 = edge.getVEnd();
		
		if (!vertexList.contains(v1))
		{ 
			vertexList.add(v1);
			p1 = this.getPointRotated(v1.getCoords());
	    	v1.setCoords(p1);
		}
		if (!vertexList.contains(v2)) 
		{ 
			vertexList.add(v2); 
			p2 = this.getPointRotated(v2.getCoords());
	    	v2.setCoords(p2);
		}
		
		// atualiza a aresta
		edge.setVStart(v1);
		edge.setVEnd(v2);

		if (edge.getShapeCurve() instanceof QuadraticCurve)
		{
			QuadraticCurve quadCurve = (QuadraticCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointRotated(quadCurve.getControlPoint());
			Curve newCurve = new QuadraticCurve(edge.getVStart().getCoords(), ctrl1n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof CubicCurve)
		{
			CubicCurve cubCurve = (CubicCurve)edge.getShapeCurve();
			IPoint3d ctrl1n = this.getPointRotated(cubCurve.getControlPoint1());
			IPoint3d ctrl2n = this.getPointRotated(cubCurve.getControlPoint2());
			Curve newCurve = new CubicCurve(edge.getVStart().getCoords(), ctrl1n, ctrl2n, edge.getVEnd().getCoords());
			edge.setShapeCurve(newCurve);
		}
		else if (edge.getShapeCurve() instanceof Arc)
		{
			Arc arc = (Arc)edge.getShapeCurve();
			int np = arc.getAuxiliarPoints().length;
			IPoint3d[] auxPoints = new IPoint3d[np];
			for (int i=0; i<np; i++)
				{ auxPoints[i] = getPointRotated(arc.getAuxiliarPoints()[i]); }
			arc.setCenter(getPointRotated(arc.getCenter()));
			arc.setStart(edge.getVStart().getCoords());
			arc.setEnd(edge.getVEnd().getCoords());
			arc.setAuxiliarPoint(getPointRotated(arc.getAuxiliarPoint()));
			arc.setAuxiliarPoints(auxPoints);
			edge.setShapeCurve(arc);
		}
		else if (edge.getShapeCurve() instanceof Circle)
		{
			Circle circle = (Circle)edge.getShapeCurve();
			int np = circle.getAuxiliarPoints().length;
			IPoint3d[] auxPoints = new IPoint3d[np];
			for (int i=0; i<np; i++)
				{ auxPoints[i] = getPointRotated(circle.getAuxiliarPoints()[i]); }
			circle.setCenter(getPointRotated(circle.getCenter()));
			circle.setPStart(edge.getVStart().getCoords());
			circle.setAuxiliarPoints(auxPoints);
			edge.setShapeCurve(circle);
		}
	}
	
//  ****************************************************************************
	
	/** Aplly a rotation to the face. */
	private void rotateFace(Face face)
	{	
		LinkedList<Edge> edgefaceList = new LinkedList<Edge>();
		edgefaceList = dataStructure.getEdges(face);
		for (int i=0; i<edgefaceList.size(); i++)
		{
			this.rotateEdge(edgefaceList.get(i));
		}
	}
	
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointRotated(IPoint3d p3d)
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
	
	/** Compose the transformation matrix to totate. */
	private void setRotation(double angle)
	{
    	double t1, t2;
       	Transformation rotation = null;
    	Translation translation1 = null;
    	Translation translation2 = null;
    	IMatrix matResult1 = new IMatrix(4,4);
    	matrixTransform = new IMatrix(4,4);
    	
    	t1 = dlg.getCoord1();
    	t2 = dlg.getCoord2();

    	if (dlg.getAxisRotation() == 1) // rotation about X.
    	{
    		translation1 = new Translation(0,-t1,-t2);
    		rotation = new RotationInX(angle);
    		translation2 = new Translation(0,t1,t2);
    	}
    	if (dlg.getAxisRotation() == 2) // rotation about Y.
    	{
    		translation1 = new Translation(-t1,0,-t2);
    		rotation = new RotationInY(angle);
    		translation2 = new Translation(t1,0,t2);
    	}
    	if (dlg.getAxisRotation() == 3) // rotation about Z.
    	{
    		translation1 = new Translation(-t1,-t2,0);
    		rotation = new RotationInZ(angle);
    		translation2 = new Translation(t1,t2,0);
    	}  

    	IMatrix matTranslation1 = translation1.getMatrix();
		IMatrix matRotation = rotation.getMatrix();
		IMatrix matTranslation2 = translation2.getMatrix();
		matResult1.mul(matTranslation1, matRotation);
		matrixTransform.mul(matResult1, matTranslation2);
	}	
	

//  ****************************************************************************
	
    /** The undo method.*/
    public void undo()
    {
    	this.vertexList = new ArrayList<Vertex>();
		this.setRotation(-1*dlg.getAngle());
		
		for (int i=0; i<edgeList.size(); i++)
		{
			this.rotateEdge(edgeList.get(i));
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
		this.setRotation(dlg.getAngle());
		
		for (int i=0; i<edgeList.size(); i++)
		{
			this.rotateEdge(edgeList.get(i));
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
        	RotateCommand cmd = (RotateCommand)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
