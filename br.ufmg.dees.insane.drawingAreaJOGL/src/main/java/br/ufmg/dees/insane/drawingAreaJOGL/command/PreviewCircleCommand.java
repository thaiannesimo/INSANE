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
package br.ufmg.dees.insane.drawingAreaJOGL.command;

import java.awt.Toolkit;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * The Preview Circle Command.
 * @author Vilela, Carlos Henrique Belem & Cordeiro, Debora Coelho
 * @since 19 December 2008
 * @version 05 May 2009
 */
public class PreviewCircleCommand implements Command {
    
    private InternalInterface       	intFrame;
    private DrawingAreaJOGL				da;
    private IPoint3d					center;
    private IPoint3d					point;
    private IPoint3d[] 					auxiliarPoints;

    /**
     * Creates new PreviewCircleCommand and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     */
    public PreviewCircleCommand(InternalInterface parent) {
        this.intFrame = parent;
        this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
    }
    
//  ****************************************************************************
	
    /**
     * Gets the DrawingArea current view point and sets its Shape.
     */
    public void execute() {
        try {
        	point = new IPoint3d(da.getWorldPoint().getX(), da.getWorldPoint().getY(), da.getWorldPoint().getZ());
        	//if Z is locked, get its value;
			if (((IViewJOGL) intFrame.getView()).getViewStateJOGL().isZLocked()) {
					point.setZ((((IViewJOGL) intFrame.getView()).getViewStateJOGL().getZ()));
			}
        	        	
//        	IPoint3d aux = new IPoint3d(center.getX() + 1.0, center.getY(), center.getZ());
//
//    		double[] vector0 = new double[2];
//    		vector0[0] = aux.getX() - center.getX();
//    		vector0[1] = aux.getY() - center.getY();
//    		IVector iv0 = new IVector(vector0);
//
//    		double[] vector2 = new double[2];
//    		vector2[0] = point.getX() - center.getX();
//    		vector2[1] = point.getY() - center.getY();
//    		IVector iv2 = new IVector(vector2);
//
//    		double angStart = getAngleBetweenVectors(iv2, iv0);
//
//    		double diferY = point.getY() - center.getY();
//    		if (diferY < 0) {
//    			angStart = 360 - angStart;
//    		}
//
//    		double angleIncr = 5.0;
//    		int np = (int) (360.0 / angleIncr);
//    		double x = 0;
//    		double y = 0;
//    		double z = 0;
//    		double angle;

    		//this.auxiliarPoints = new IPoint3d[np];
    		
//    		for (int i = 0; i < np; i++) {
//				angle = angStart + (angleIncr * (i + 1));
//				x = this.getRadius() * Math.cos(angle * Math.PI / 180.0) + center.getX();
//				y = this.getRadius() * Math.sin(angle * Math.PI / 180.0) + center.getY();
//				z = center.getZ();
//							
//				auxiliarPoints[i] = new IPoint3d(x, y, z);
//
//	        	System.out.println("auxpointX: " + x + " pointY: " + y + " pointZ: " + z);
//			}
    		
    		int count = 0;
    		this.auxiliarPoints = new IPoint3d[201];
    		for (double i = 0; i < 2 * Math.PI; i += (Math.PI / 100.0)) {
				
    			double angle = i;
				double x = this.getRadius() * Math.cos(angle) + center.getX();
			    double y = this.getRadius() * Math.sin(angle) + center.getY();
				double z = center.getZ();
							
				auxiliarPoints[count] = new IPoint3d(x, y, z);
				count++;
	        	//System.out.println("auxpointX: " + x + " pointY: " + y + " pointZ: " + z);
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
	 * Returns the angle between two vectors.
	 * @param v1 first vector
	 * @param v2 second vector
	 * @return the angle between two vectors
	 */
	private double getAngleBetweenVectors(IVector v1, IVector v2) {
		double dot = v1.dot(v2);
		double normV1 = v1.norm();
		double normV2 = v2.norm();
		double angle = Math.toDegrees(Math.acos(dot / (normV1 * normV2)));
		return angle;
	}
    
//  ****************************************************************************
	
	/**
	 * @return the radius
	 */
	public double getRadius() {
		double r = this.center.distance(this.point);
		return r;
	}
	
//  ****************************************************************************
	
    /**
     * Sets the center point.
     * @param pC the center point
     * @see java.awt.Point
     */
    public void setCenterPoint(IPoint3d pC) {
        center = pC;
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
