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
package br.ufmg.dees.insane.commons.command;

import java.awt.Toolkit;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.L3Curve;

/**
 * @author gabriel
 */
public class PreviewL3Command implements Command {
    
    private InternalInterface	intFrame;
    private DrawingAreaJOGL				da;
    private IPoint3d					start;
    private IPoint3d					end;
    private IPoint3d					control;
	private IPoint3d[] 					auxiliarPoints;
    private double 						angStart;
    private double 						angArc;
    
	
    /**
     * Creates new PreviewL3Command and gets the
     * DrawingArea from parent.
     *
     * @param   parent The parent JInternalFrame
     */
    public PreviewL3Command(InternalInterface parent) {
        this.intFrame = parent;
        this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
    }
    
	
    /**
     * Gets the DrawingArea current view point and sets
     * its Shape as a line from the initial set point to this one.
     */
    public void execute() {
        try {
            end = da.getWorldPoint();
            int np = 100;
            
            L3Curve curve = new L3Curve(start, control, end);
            curve.setNParts(np);
            auxiliarPoints = curve.getDiscrete();

    		da.setShape(auxiliarPoints);
        } catch (NullPointerException e) {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }

    
	/** @return the angArc */
	public double getAngleArc() {
		return angStart;
	}
	
    
	/** @return the angStart */
	public double getAngleStart() {
		return angArc;
	}	
	
    /** Sets the arc start point.
     * @param s the new start point
     */
    public void setStartPoint(IPoint3d s) {
        this.start = s;
    }
    
	
    /** Sets the control point.
     * @param control the new control point 
     */
    public void setControlPoint(IPoint3d control) {
        this.control = control;
    }    
    
	
    /** Sets the arc end point.
     * @param end the new end point 
     */
    public void setEndPoint(IPoint3d end) {
        this.end = end;
    }    
    
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() { }
    
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() { }
  
}
