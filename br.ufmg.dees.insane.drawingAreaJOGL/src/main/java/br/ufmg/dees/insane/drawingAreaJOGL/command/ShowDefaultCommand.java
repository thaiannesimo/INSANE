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
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * Command that makes every thing visible.
 * @author Debora Cordeiro
 *
 */
public class ShowDefaultCommand implements Command {
	
	private InternalInterface parent;
	
	/**
	 * The constructor.
	 * @param parent1 the InternalInterfaceCrossSection
	 */
	public ShowDefaultCommand(InternalInterface parent1) {
		this.parent = parent1;
		
	}



	/**
	 * Sets the {@link EdgeVisualizable} true, and the other ones false.
	 */
	public void execute() {
			
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getEdgeVisualizable().setLabelOn(false);
					
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(true);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getFaceVisualizable().setLabelOn(false);
				
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(true);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getVertexVisualizable().setLabelOn(false);
		(((IViewJOGL) parent.getView()).getViewStateJOGL()).getVertexVisualizable().setCoordsOn(false);
			
			
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
			
		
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

