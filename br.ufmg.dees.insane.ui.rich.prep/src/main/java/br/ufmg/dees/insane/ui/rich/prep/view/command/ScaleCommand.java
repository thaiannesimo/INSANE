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
import br.ufmg.dees.insane.model.geo.geometricTransformations.transformations.ScaleTransform;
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
import br.ufmg.dees.insane.ui.rich.prep.view.dialog.ScaleDialog;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 29/05/2007
 * @version 14/06/2007
 */
public class ScaleCommand implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private InsaneInterface frame;
    private PrepGeoController controller;
    private HalfEdgePrepModel modelHE;
    private PrepViewState state;
    private DrawingArea da;
    private ArrayList selected;
    private ScaleDialog dlg;
    private ArrayList<Vertex> vertexScaled;
    private ArrayList<Vertex> vertexToScale;
    private IMatrix matrixTransform;
    private double Sx, Sy, Sz, t1, t2, t3;
 
//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public ScaleCommand(InternalInterfacePrep parent)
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
		this.vertexScaled = new ArrayList<Vertex>();
		this.vertexToScale = new ArrayList<Vertex>();
	
		if (!selected.isEmpty())
		{	
			state.getVertexViewState().setCoordsOn(true);
			da.repaint();
			dlg = new ScaleDialog(frame);
			dlg.setVisible(true);
	    	t1 = dlg.getPx();    t2 = dlg.getPy();    t3 = dlg.getPz();
			Sx = dlg.getSfx();   Sy = dlg.getSfy();   Sz = dlg.getSfz();

			if (dlg.getOptionButton() == 0 )
			{				
				Object obj;
				for (int i=0; i<selected.size(); i++)
				{
					obj = (Object)selected.get(i);
					this.makeVertexList(obj);
				}					
				this.setScale(Sx, Sy, Sz);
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
	
	/** Compose the transformation matrix to scale. */
	private void setScale(double sx, double sy, double sz)
	{
    	IPoint3d pNew;
    	Vertex v;
    	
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

    	for (int i=0; i<this.vertexToScale.size(); i++)
    	{
    		v = vertexToScale.get(i);
    		pNew = this.getPointScaled(v.getCoords());
        	v.setCoords(pNew);
        	vertexScaled.add(v);
    	}
	}
 
//  ****************************************************************************
    
    /** Return a point of the view in the current transformed. */
    private IPoint3d getPointScaled(IPoint3d p3d)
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
    	this.setScale(1/Sx, 1/Sy, 1/Sz);
		controller.compose();
		da.repaint();
		controller.getModel().update();
    }
    
//*****************************************************************************
	
    /** The redo method. */
    public void redo()
    {
    	this.setScale(Sx, Sy, Sz);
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
			if (!vertexToScale.contains(v1)) { vertexToScale.add(v1); }
			if (!vertexToScale.contains(v2)) { vertexToScale.add(v2); }
		}
		if (obj instanceof Face)
		{ 
	    	Vertex v;
	    	Face face = (Face)obj;
	    	LinkedList<Vertex> vertexFace = modelHE.getFaceVertices(face);
	    	for (int i=0; i<vertexFace.size(); i++)
	    	{
	    		v = vertexFace.get(i);
	    		if (!vertexToScale.contains(v)) { vertexToScale.add(v); }
	    	}
		}
    }    

//  ****************************************************************************    
    
    /** Clone this command. */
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
