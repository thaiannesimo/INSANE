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

/**
 * @author Samuel Penna, Debora Cordeiro
 */
public class LastZoomCommand implements Command {

	private InternalInterface parent;
	private int count = 0;
	/**
	 * Creates new LastZoomCommand.
	 * @param parent The parent JInternalFrame
	 */
	public LastZoomCommand(JInternalFrame parent) {
		this.parent = (InternalInterface) parent;
	}

	/** Creates new LastZoomCommand. */
	public LastZoomCommand() {

	}

	/** {@inheritDoc} */
	public void execute() {
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		((InsaneInterface) parent.getOwner()).getStatusBar().addText(bundle.getString("cmdZoomPrevious"));
	
		if (count < (((IViewJOGL) parent.getView()).getViewStateJOGL().getPreviousLimits().size() - 1)) {
			double[] limits = ((IViewJOGL) parent.getView()).getViewStateJOGL().getPreviousLimits().get(((IViewJOGL) parent.getView()).getViewStateJOGL().getPreviousLimits().size() - 2 - count);
		
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().setLimits(limits[3], limits[4], limits[5]);
		((IViewJOGL) parent.getView()).getViewStateJOGL().setLimits(limits);
		
		((IViewJOGL) parent.getView()).getViewStateJOGL().setLastZoom(true);
		((IViewJOGL) parent.getView()).getViewStateJOGL().setLimitsHasChanged(true);
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
		count++;
		} else {
			count = 0;
			
			((IViewJOGL) parent.getView()).getViewStateJOGL().getPreviousLimits().clear();
			((IViewJOGL) parent.getView()).getViewStateJOGL().getPreviousLimits().add(((IViewJOGL) parent.getView()).getViewStateJOGL().getLimits());
			
		}
		
		
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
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
