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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * @author Samuel Silva Penna, Débora Cordeiro
 *
 */
public class ZoomExtentsCommandJOGL implements Command {
	
	private InternalInterface intFrame;
		
	/**
	 * The constructor.
	 * @param intFrame the intFrame the InternalInterfaceCrossSection
	 */
	public ZoomExtentsCommandJOGL(InternalInterface intFrame) {
		this.intFrame = intFrame;
	}

	/**
	 * Calls the constroler's fit method.
	 */
	public void execute() {
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationX(0.0);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationY(0.0);
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setTranslationZ(0.0);
		
		((IViewJOGL) intFrame.getView()).getControllerJOGL().computeBarycenter();
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setBasePoint(((IViewJOGL) intFrame.getView()).getControllerJOGL().getBarycenter());
		((IViewJOGL) intFrame.getView()).getControllerJOGL().fit();
		
		((IViewJOGL) intFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().display();
	}
		
	/** {@inheritDoc} */
	public void redo() {
		// TODO Auto-generated method stub
		
	}
	
	/** {@inheritDoc} */
	public void undo() {
		// TODO Auto-generated method stub
		
	}

}

