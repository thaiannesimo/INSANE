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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInX;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.RotationInZ;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.controller.PrepGeoController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.RotateDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 14/06/2007
 */
public class RotateCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private DrawingArea da;
    private ArrayList selected;
    private PrepViewState state;
    private RotateDialog dlg;
    private HalfEdgePrepModel modelHE;
    private ArrayList<Vertex> vertexRotated;
    private ArrayList<Vertex> vertexToRotate;
    private IMatrix matrixTransform;
 
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public RotateCommand(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute()
    {
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.modelHE = ((GeoPrepModel)this.intFrame.getModel()).getDataStructure();
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (PrepGeoController)this.intFrame.getView().getController();
		this.state = (PrepViewState)this.intFrame.getView().getViewState();
		this.selected = new ArrayList();
		this.selected = controller.getSelection();
		this.vertexRotated = new ArrayList<Vertex>();
		this.vertexToRotate = new ArrayList<Vertex>();

		if (!selected.isEmpty())
		{
			state.getVertexViewState().setCoordsOn(true);
			da.repaint();
			dlg = new RotateDialog(frame);
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0 )
			{				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = (Object)selected.get(i);
					this.makeVertexList(obj);
				}
				this.setRotation(dlg.getAngle());
				this.selected.clear();
				controller.compose();
				state.getVertexViewState().setCoordsOn(false);
				da.repaint();
				controller.getModel().update();
				frame.addToUndo((Command)this.clone());
			}
			else
			{
				state.getVertexViewState().setCoordsOn(false);
				da.repaint();
			}
		}
		else
		{
        	String msg = bundle.getString("dlgSelectMsg");
        	JOptionPane.showMessageDialog(null, msg,
        		bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}
    }
	
//  ****************************************************************************
	
	/** Compose the transformation matrix to totate. */
	private void setRotation(double angle)
	{

    	IPoint3d pNew;
    	Vertex v;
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

    	for (int i=0; i<this.vertexToRotate.size(); i++)
    	{
    		v = vertexToRotate.get(i);
    		pNew = this.getPointRotated(v.getCoords());
        	v.setCoords(pNew);
        	vertexRotated.add(v);
    	}
	}
 
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointRotated(IPoint3d p3d)
    { 
		IMatrix matPt = new IMatrix(1,4);
	
        matPt.setElement(0,0,p3d.x);
        matPt.setElement(0,1,p3d.y);
        matPt.setElement(0,2,p3d.z);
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
		this.setRotation(-1*dlg.getAngle());
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
		this.setRotation(dlg.getAngle());
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//  **************************************************************************** 
    
    /** Make a list of vertex. */
    private void makeVertexList(Object obj)
    {
		if (obj instanceof Edge)
		{
	    	Edge edge = (Edge)obj;
			Vertex v1 = edge.getVStart();
			Vertex v2 = edge.getVEnd();
			if (!vertexToRotate.contains(v1)) { vertexToRotate.add(v1); }
			if (!vertexToRotate.contains(v2)) { vertexToRotate.add(v2); }
		}
		if (obj instanceof Face)
		{ 
	    	Vertex v;
	    	Face face = (Face)obj;
	    	LinkedList<Vertex> vertexFace = modelHE.getFaceVertices(face);
	    	for (int i=0; i<vertexFace.size(); i++)
	    	{
	    		v = vertexFace.get(i);
	    		if (!vertexToRotate.contains(v)) { vertexToRotate.add(v); }
	    	}
		}
    }

//  ****************************************************************************    
    
    /** Clone this command. */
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
