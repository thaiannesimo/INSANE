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

import java.awt.Point;
import java.awt.Toolkit;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is an implementation of Command interface.
 * Its "execute" method gets the current point of DrawingArea
 * and sets its Shape as a line of a given initial point to
 * this new one.
 *
 * The initial point must be set wen this class is instantiated,
 * otherwise an NullPointerException will occur.
 *
 * It does exists to be set as a command of the DrawingArea to do
 * set the Shape at run time in order to create a preview when adding
 * a line to the model.
 *
 * <br>Example:<br>
 * <pre>
 * PreviewLineCommand pl = new PreviewLineCommand(parent);
 * pl.setInitialPoint(pt0);
 * drawingArea.setMovedCommand(pl);
 *</pre>
 *
 * @author Vilela, Carlos Henrique Belem
 * @since 19 dez 2008
 */
public class PreviewRectangleCommand implements Command {
    
    private InternalInterface	intFrame;
    private DrawingAreaJOGL		da;
    private IPoint3d			ini;
    private IPoint3d			fin;
    private Point				point;
    private IPoint3d[] 			array;
	
	/**
     * Creates new PreviewRectangleCommand and gets the DrawingArea from parent.
     * @param   parent The parent JInternalFrame
     */
    public PreviewRectangleCommand(InternalInterface parent) {
        this.intFrame = parent;
        this.da = ((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL();
    }
    
//  ****************************************************************************
	
    /**
     * Gets the DrawingArea current view point and sets
     * its Shape as a rectangle from the initial set point to this one.
     */
    public void execute() {
        try {
            fin = da.getWorldPoint();
            double w = Math.abs(fin.getX() - ini.getX());
            double h = Math.abs(fin.getY() - ini.getY());

            array = new IPoint3d[4];
            array[0] = new IPoint3d(ini.getX(), ini.getY());
            if (fin.getX() > ini.getX()) {
            	array[1] = new IPoint3d(ini.getX() + w, ini.getY(), ini.getZ());
            } else {
            	array[1] = new IPoint3d(ini.getX() - w, ini.getY(), ini.getZ());
            }
            array[2] = new IPoint3d(fin.getX(), fin.getY());
            if (fin.getY() > ini.getY()) {
            	array[3] = new IPoint3d(ini.getX(), ini.getY() + h, ini.getZ());
            } else {
            	array[3] = new IPoint3d(ini.getX(), ini.getY() - h, ini.getZ());
            }
            da.setBox(array);
        } catch (NullPointerException e) {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }

//  ****************************************************************************
    
    /**
     * Gets the final point of the preview line.
     * @return the final point
     */
    public Point getFinalPoint() {
    	point = da.getViewPoint(fin);
        return this.point;
    }    
    
//  ****************************************************************************
	
    /** Sets the initial point to the preview line.
     * @param po the initial point to set
     */
    public void setInitialPoint(IPoint3d po) {
        ini = po;
    }
    
    
    /** Returns the initial point.
     * @return the initial point 
     */
    public IPoint3d getInitialPoint() {
        return ini;
    }
    
//  ****************************************************************************

	/**
	 * Return the array.
	 * @return the array
	 */
	public IPoint3d[] getArray() {
		return array;
	}

	/**
	 * @param array the array to set
	 */
	public void setArray(IPoint3d[] array) {
		this.array = array;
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
