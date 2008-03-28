/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2
* of the License, or any later version.
* 
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU General Public License
* along with this program; if not, write to the Free Software
* Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*/
package br.ufmg.dees.insane.ui.rich.geo.view.command;

import java.awt.Point;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.geom.Arc2D;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** This command genarates a previous shape of an arc.
 * @author Ferreira Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 31/07/2007
 */
public class PreviewArcCommand implements Command {
    
    private InternalInterfaceGeo intFrame;
    private DrawingArea da;
    private Point center, start, endTemp, aux;
    private double angStart, angArc;
 
    
//  ****************************************************************************
	
    /**
     * Creates new PreviewArcCommand and gets the
     * DrawingArea from parent.
     */
    public PreviewArcCommand(InternalInterfaceGeo parent) {
        this.intFrame = parent;
        this.da = this.intFrame.getView().getDrawingArea();
    }
    
//  ****************************************************************************
	
    /**
     * Gets the DrawingArea current view point and sets
     * its Shape as a arc from the initial set point to this one.
     */
    public void execute() {
        try
        {
        	endTemp = da.getViewPoint();
            da.setShape(getPreviousArcShape(center, start, endTemp, aux)); 
        }
        catch (NullPointerException e)
        {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }
 
//  ****************************************************************************
    
    /** Return the shape of an arc. */
    public Shape getPreviousArcShape(Point center, Point start, Point end, Point aux)
    {    
    	double a = Math.pow((start.getX() - center.getX()),2);
    	double b = Math.pow((start.getY() - center.getY()),2);
    	double w = Math.sqrt(a+b) * 2;
    	double h = w;

    	double x = center.getX() - w/2;
    	double y = center.getY() - h/2;

    	double[] vector0 = new double[2];
    	vector0[0] = aux.getX() - center.getX();
    	vector0[1] = aux.getY() - center.getY();

    	IVector Iv0 = new IVector(vector0);

    	double[] vector1 = new double[2];
    	vector1[0] = end.getX() - center.getX();
    	vector1[1] = end.getY() - center.getY();
    	IVector Iv1 = new IVector(vector1);

    	double[] vector2 = new double[2];
    	vector2[0] = start.getX() - center.getX();
    	vector2[1] = start.getY() - center.getY();
    	IVector Iv2 = new IVector(vector2);

    	double ang1 = this.getAngleBetweenVectors(Iv2, Iv0);
    	angArc = this.getAngleBetweenVectors(Iv1, Iv2);
    	
    	if (start.getY() <= center.getY())
    	{ angStart = ang1;}
    	else
    	{ angStart = 360 - ang1;}
    	
    	Arc2D arcShape = new Arc2D.Double(x, y, w, h, angStart, angArc, 0);    
	
    	return arcShape;
    }
    
    
//  ****************************************************************************    
	
    /** Returns the angle between two vectors. */
    public double getAngleBetweenVectors(IVector v1,IVector v2)
	{
		double dot = v1.dot(v2);
		double normV1 = v1.norm();
		double normV2 = v2.norm();
		double angle = Math.toDegrees(Math.acos(dot/(normV1*normV2)));
		return angle;    
	}     
    
//  ****************************************************************************
    
	/** @return the angStart */
	public double getAngleArc() 
	{
		return angStart;
	}
	
//  ****************************************************************************
    
	/** @return the angArc */
	public double getAngleStart() 
	{
		return angArc;
	}	
	
//  ****************************************************************************
	
    /** Sets the arc center point. */
    public void setCenterPoint(Point c)
    {
    	this.center = c;
    }
    
//  ****************************************************************************
	
    /** Sets the arc start point. */
    public void setStartPoint(Point s)
    {
        this.start = s;
    }
    
//  ****************************************************************************
	
    /** Sets the arc start point. */
    public void setAuxPoint(Point aux)
    {
        this.aux = aux;
    }    
    
//  ****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
  
//  ****************************************************************************
}
