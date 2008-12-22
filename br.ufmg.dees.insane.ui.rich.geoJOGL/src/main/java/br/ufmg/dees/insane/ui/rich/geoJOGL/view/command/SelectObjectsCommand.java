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

import java.awt.Point;
import java.awt.Toolkit;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geoJOGL.controller.GeoJOGLPrepController;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLView;
import br.ufmg.dees.insane.ui.rich.geoJOGL.view.GeoJOGLViewState;

/**
 * A command to select objects.
 * @author Vilela, Carlos Henrique Belém
 * @since 19 dez 2008
 */
public class SelectObjectsCommand implements Command {

	private InternalInterfaceGeoJOGL	intFrame;
	private GeoJOGLPrepController		controller;

// *****************************************************************************

	/**
     * Default constructor.
     * @param parent The parent JFrame
     */
    public SelectObjectsCommand(InternalInterfaceGeoJOGL parent) {
        this.intFrame = parent;
    }
	
 // ***************************************************************************
    
    /**
	 * The execute method.<br>
     * Gets the DrawingArea current view point and calls
     * the "select" method on Controller.
     * Repaints drawing in order to color selection.
     */
    public void execute() {
        try {
        	this.controller = (GeoJOGLPrepController) ((IViewJOGL) intFrame.getView()).getControllerJOGL();
			//Point p = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getViewPoint();
			//IPoint3d p3d = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getWorldPoint();
			//Point p = ((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().getViewPoint(p3d);
        	//Point p = ((GeoJOGLViewState) ((GeoJOGLView) intFrame.getView()).getViewState()).get
			//controller.select(p);
			((GeoJOGLView) intFrame.getView()).getDrawingAreaJOGL().repaint();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
            System.out.print(e.toString());
            JOptionPane.showMessageDialog(intFrame, e.toString(), "ERROR Message", JOptionPane.ERROR_MESSAGE);
        }
    }

// ***************************************************************************

	/** Impossible to undo - not implemented. */
	public void undo() {
	}

// ****************************************************************************

	/** Impossible to redo - not implemented. */
	public void redo() {
	}

// ****************************************************************************

} // end of this class
