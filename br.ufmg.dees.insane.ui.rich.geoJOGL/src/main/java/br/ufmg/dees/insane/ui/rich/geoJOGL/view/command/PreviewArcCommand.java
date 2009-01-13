/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
package br.ufmg.dees.insane.ui.rich.geoJOGL.view.command;

import java.awt.Toolkit;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * @author Vilela, Carlos Henrique Belém
 * @since 19 dez 2008
 */
public class PreviewArcCommand implements Command {
    
    private InternalInterfaceGeoJOGL	intFrame;
    private DrawingAreaJOGL				da;
    private IPoint3d					center;
    private IPoint3d					aux;
    private IPoint3d					start;
    private IPoint3d					end;
	private IPoint3d[] 					auxiliarPoints;
    private double 						angStart;
    private double 						angArc;
    
//  ****************************************************************************
	
    /**
     * Creates new PreviewArcCommand and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     * @see   InsaneInternalInterface#getDrawing
     */
    public PreviewArcCommand(InternalInterfaceGeoJOGL parent) {
        this.intFrame = parent;
        this.da = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL();
    }
    
//  ****************************************************************************
	
    /**
     * Gets the DrawingArea current view point and sets
     * its Shape as a line from the initial set point to this one.
     */
    public void execute() {
        try {
            end = da.getWorldPoint();

            double[] vector0 = new double[2];
    		vector0[0] = aux.getX() - center.getX();
    		vector0[1] = aux.getY() - center.getY();
    		IVector iv0 = new IVector(vector0);

    		double[] vector1 = new double[2];
    		vector1[0] = end.getX() - center.getX();
    		vector1[1] = end.getY() - center.getY();
    		IVector iv1 = new IVector(vector1);

    		double[] vector2 = new double[2];
    		vector2[0] = start.getX() - center.getX();
    		vector2[1] = start.getY() - center.getY();
    		IVector iv2 = new IVector(vector2);

    		angStart = getAngleBetweenVectors(iv2, iv0);
    		angArc = getAngleBetweenVectors(iv1, iv2);

    		if (start.getY() <= center.getY()) {
    			angStart = 360 - angStart;
    		}

    		if (angStart == 360.0) {
    			angStart = 0.0;
    		}

    		double angleIncr = 5.0;
    		if (angArc < 5.0) {
    			angArc = 5.0;
    		}
    		int np = (int) Math.round(angArc / angleIncr);
    		double x, y, angle;
    		double z = this.start.getZ();
    		double r = this.getRadius();

    		this.auxiliarPoints = new IPoint3d[np];

    		for (int i = 0; i < np; i++) {
    			angle = angStart + (angleIncr * (i + 1));
    			x = (r * Math.cos(angle * Math.PI / 180)) + this.getCenterPoint().getX();
    			y = (r * Math.sin(angle * Math.PI / 180)) + this.getCenterPoint().getY();
    			auxiliarPoints[i] = new IPoint3d(x, y, z);
    		}

            da.setShape(auxiliarPoints);
        } catch (NullPointerException e) {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }

//  ****************************************************************************
    
	/** 
	 * Returns the radius of the arc.
	 * @return the radius of the arc
	 */
	public double getRadius() {
		double r = this.center.distance(this.start);
		return r;
	}
    
//  ****************************************************************************    
	
    /** Returns the angle between two vectors.
     * @param v1 the first vector
     * @param v2 the second vector
     * @return the angle
     * */
    public double getAngleBetweenVectors(IVector v1, IVector v2) {
		double dot = v1.dot(v2);
		double normV1 = v1.norm();
		double normV2 = v2.norm();
		double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
		return angle;    
	}     
    
//  ****************************************************************************
    
	/** @return the angArc */
	public double getAngleArc() {
		return angStart;
	}
	
//  ****************************************************************************
    
	/** @return the angStart */
	public double getAngleStart() {
		return angArc;
	}	
	
//  ****************************************************************************
	
    /** Sets the arc center point.
     * @param c the new center point
     */
    public void setCenterPoint(IPoint3d c) {
    	this.center = c;
    }
    
//  ****************************************************************************

    /** Gets the arc center point.
     * @return the center point
     */
    public IPoint3d getCenterPoint() {
    	return center;
    }
    
//  ****************************************************************************
    /** Sets the arc start point.
     * @param s the new start point
     */
    public void setStartPoint(IPoint3d s) {
        this.start = s;
    }
    
//  ****************************************************************************
	
    /** Sets the arc start point.
     * @param aux the new aux point 
     */
    public void setAuxPoint(IPoint3d aux) {
        this.aux = aux;
    }    
    
//  ****************************************************************************
	
    /** Sets the arc end point.
     * @param end the new end point 
     */
    public void setEndPoint(IPoint3d end) {
        this.end = end;
    }    
    
//  ****************************************************************************
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() { }
    
//  ****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() { }
  
//  ****************************************************************************
}
