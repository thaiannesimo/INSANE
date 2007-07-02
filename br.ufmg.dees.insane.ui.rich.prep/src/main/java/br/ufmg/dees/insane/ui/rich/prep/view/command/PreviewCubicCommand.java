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
package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.CubicCurve2D;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * This class ia an implementation of Command interface.
 * Its "execute" method gets the current point of DrawingArea
 * and sets its Shape as a quad of a given initial point to
 * this new one.
 *
 * The initial point must be set wen this class is instantiated,
 * otherwise an NullPointerException will occur.
 *
 * It does exists to be set as a command of the DrawingArea to do
 * set the Shape at run time in order to create a preview when adding
 * a quad to the model.
 *
 * <br>Example:<br>
 * <pre>
 * PreviewCubicCommand pl = new PreviewCubicCommand(parent);
 * pl.setInitialPoint(pt0);
 * drawingArea.setMovedCommand(pl);
 *</pre>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque & Ferreira Reginaldo
 * @since February 2004
 * @version 30/06/2007
 * @see    DrawingArea#getViewPoint
 * @see    DrawingArea#setShape
 * @see    DrawingArea#mouseMoved
 */
public class PreviewCubicCommand implements Command {
	
	private InternalInterfacePrep intFrame;
	private DrawingArea da;
	private Point init;
	private Point ctrl1;
	private Point ctrl2;
	
//*****************************************************************************
	
	/**
	 * Creates new PreviewCubicCommand and gets the
	 * DrawingArea from parent.
	 *
	 * @param   parent The parent JFrame
	 * @see   Interface#getDrawing
	 */
	public PreviewCubicCommand(InternalInterfacePrep parent) {
		this.intFrame = parent;
		da = this.intFrame.getView().getDrawingArea();
	}
	
//*****************************************************************************
	
	/**
	 * Gets the DrawingArea current view point and sets
	 * its Shape as a quad from the initial set point to this one.
	 */
	public void execute() {
		try{
			Point fin = da.getViewPoint();
			da.setShape(new CubicCurve2D.Double(init.x, init.y, ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, fin.x, fin.y));
		}catch (NullPointerException e) {
			Toolkit.getDefaultToolkit().beep();
			System.out.print(e.toString());
			JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
		}
	}
	
//*****************************************************************************
	
	/**
	 * Sets the initial point to the preview quad.
	 *
	 * @param    po    The desired point
	 * @see    java.awt.Point
	 */
	public void setInitialPoint(Point po) {
		init = po;
	}
	
//*****************************************************************************
	
	/**
	 * Sets the first control point to the preview quad.
	 *
	 * @param    po    The desired point
	 * @see    java.awt.Point
	 */
	public void setCtrlPoint1(Point po) {
		ctrl1 = po;
	}
	
//*****************************************************************************
	
	/**
	 * Sets the second control point to the preview quad.
	 *
	 * @param    po    The desired point
	 * @see    java.awt.Point
	 */
	public void setCtrlPoint2(Point po) {
		ctrl2 = po;
	}
	
//*****************************************************************************
	
	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {}
	
//*****************************************************************************
	
	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {}
	
//*****************************************************************************
}
