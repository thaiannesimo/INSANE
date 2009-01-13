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

/**
 * @author Vilela, Carlos Henrique Belém
 * @since 19 dez 2008
 */
public class PreviewCubicCommand implements Command {
    
    private InternalInterfaceGeoJOGL	intFrame;
    private DrawingAreaJOGL				da;
    private IPoint3d					start;
    private IPoint3d					end;
    private IPoint3d					control1;
    private IPoint3d					control2;
	private IPoint3d[] 					auxiliarPoints;
    private double 						angStart;
    private double 						angArc;
    
//  ****************************************************************************
	
    /**
     * Creates new PreviewCubicCommand and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     * @see   InsaneInternalInterface#getDrawing
     */
    public PreviewCubicCommand(InternalInterfaceGeoJOGL parent) {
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
            int np = 100;
            
            double nx, ny, t;
    		double p1x, p1y, p2x, p2y, ctrl1x, ctrl1y, ctrl2x, ctrl2y;
    		p1x = start.getX();
    		p1y = start.getY();
    		p2x = end.getX();
    		p2y = end.getY();
    		ctrl1x = control1.getX();
    		ctrl1y = control1.getY();
    		ctrl2x = control2.getX();
    		ctrl2y = control2.getY();
    		auxiliarPoints = new IPoint3d[np + 1];
    		for (int count = 0; count <= np; count++) {
    			t = (double) count / np;
    			nx = -p1x * Math.pow(t, 3) + 3 * p1x * Math.pow(t, 2) + p1x + p2x * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1x - 6 * Math.pow(t, 2) * ctrl1x - 3 * t * p1x + 3 * t * ctrl1x - 3 * Math.pow(t, 3) * ctrl2x + 3 * Math.pow(t, 2) * ctrl2x;
    			ny = -p1y * Math.pow(t, 3) + 3 * p1y * Math.pow(t, 2) + p1y + p2y * Math.pow(t, 3) + 3 * Math.pow(t, 3) * ctrl1y - 6 * Math.pow(t, 2) * ctrl1y - 3 * t * p1y + 3 * t * ctrl1y - 3 * Math.pow(t, 3) * ctrl2y + 3 * Math.pow(t, 2) * ctrl2y;
    			auxiliarPoints[count] = new IPoint3d(nx, ny, start.getZ());
    		}

    		da.setShape(auxiliarPoints);
        } catch (NullPointerException e) {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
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
    /** Sets the arc start point.
     * @param s the new start point
     */
    public void setStartPoint(IPoint3d s) {
        this.start = s;
    }
    
//  ****************************************************************************
	
    /** Sets the control1 point.
     * @param control1 the new control1 point 
     */
    public void setControl1Point(IPoint3d control1) {
        this.control1 = control1;
    }    
    
//  ****************************************************************************
	
    /** Sets the control2 point.
     * @param control2 the new control2 point 
     */
    public void setControl2Point(IPoint3d control2) {
        this.control2 = control2;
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
