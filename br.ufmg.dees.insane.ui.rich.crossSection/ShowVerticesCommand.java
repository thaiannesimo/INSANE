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
package br.ufmg.dees.insane.ui.rich.crossSection.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;

/**
 * Command that makes only the vertices visible.
 * @author Debora Cordeiro
 *
 */
public class ShowVerticesCommand implements Command {
	
	private InternalInterfaceCrossSection intFrame;
	
	
	/**
	 * The constructor.
	 * @param intFrame the intFrame the InternalInterfaceCrossSection
	 */
	public ShowVerticesCommand(InternalInterfaceCrossSection intFrame) {
		this.intFrame = intFrame;
	}


	/**
	 * Sets the {@link VertexVisualizable} true, and the other ones false.
	 */
	public void execute() {
		
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getPolygonVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(false);
		((CrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(true);
		
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
		
	}
	

	
	public void redo() {
		// TODO Auto-generated method stub
		
	}


	
	public void undo() {
		// TODO Auto-generated method stub
		
	}

}
