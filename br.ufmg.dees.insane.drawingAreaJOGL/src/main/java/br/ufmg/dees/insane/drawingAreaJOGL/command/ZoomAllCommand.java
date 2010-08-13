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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class is a implementation of the interface Command. This command set the first limits initialized as the current one.
 * @author Samuel Penna, Roque Pitangueira, Debora Cordeiro
 * @see br.ufmg.dees.insane.commons.command.Commad
 */
public class ZoomAllCommand implements Command {

	private InternalInterface intFrame;

	/** Creates new ZoomAllCommand.
	 * @param parent The parent JInternalFrame
	 */
	public ZoomAllCommand(JInternalFrame parent) {
		this.intFrame = (InternalInterface) parent;
	}

	/** Creates new ZoomAllCommand. */ 
	public ZoomAllCommand() {
	}

	/** {@inheritDoc} */
	public void execute() {
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationX(0.0);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationY(0.0);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationZ(0.0);
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", intFrame.getOwner().getLocale());
		((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomAll"));
		
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setLimits(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[3], ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[4], ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[5]);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setBasePoint(new Vertex("", new IPoint3d(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[0], ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[1], ((IViewJOGL) intFrame.getView()).getViewStateJOGL().getFirstLimits()[2])));
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
	}

	/** {@inheritDoc} */
	public void redo() { }

	/** {@inheritDoc} */
	public void undo() { }

	/**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return intFrame;
	}

	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.intFrame = parent;
	}

}
