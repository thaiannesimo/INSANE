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

import java.util.ResourceBundle;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.computationalGeometry.ComputationalGeometry;

/**
 * This class is a implementation of the interface Command. This is the JOGL version of the redraw command.
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class RedrawCommandJOGL implements Command {
	
	private InternalInterface parent;
    
    /** Constructor method.
     *  @param parent The parent JInternalFrame
	 */
    public RedrawCommandJOGL(JInternalFrame parent) {
    	this.parent = (InternalInterface) parent;
    }
    
    /** Constructor method. */
    public RedrawCommandJOGL() {
    	
    }
	
	/** The execute method. */
    public void execute() {
    	
    	//((IViewJOGL) parent.getView()).getControllerJOGL().setBarycenter(ComputationalGeometry.barycentre(((IViewJOGL) parent.getView()).getControllerJOGL().getDataStructure().getVerticesList()));
    	
    	((IViewJOGL) parent.getView()).getControllerJOGL().setBarycenter(((IViewJOGL) parent.getView()).getViewStateJOGL().getAuxBary());
    	((IViewJOGL) parent.getView()).getControllerJOGL().compose();
        ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().removeAllCommands();
        ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().repaint();
        ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setCursor();
        ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().reset();
        
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdRedraw"));
	}
	
    /** {@inheritDoc} */
    public void redo() {
    }
	
    /** {@inheritDoc} */
    public void undo() {
    }

    /**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return parent;
	}

	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}
    
}
