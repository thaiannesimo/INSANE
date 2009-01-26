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
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.view.CrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;

/**
 * Command that makes only the faces visible.
 * @author Debora Cordeiro
 *
 */
public class ShowEdgesCommand implements Command {
	
	private InternalInterfaceCrossSection parent1;
	private InternalInterfaceDiscreteCrossSection parent2;
	private int controll;
	
	/**
	 * The constructor.
	 * @param parent1 the InternalInterfaceCrossSection
	 */
	public ShowEdgesCommand(InternalInterfaceCrossSection parent1) {
		this.parent1 = parent1;
		controll = 1;

	}
	
	
	/**
	 * The constructor.
	 * @param parent2 the InternalInterfaceDiscreteCrossSection
	 */
	public ShowEdgesCommand(InternalInterfaceDiscreteCrossSection parent2) {
		this.parent2 = parent2;
		controll = 2;
		
	}


	/**
	 * Sets the {@link EdgeVisualizable} true, and the other ones false.
	 */
	public void execute() {
		if (controll == 1) {
			((CrossSectionViewState) ((IViewJOGL) parent1.getView()).getViewStateJOGL()).getPolygonVisualizable().setIsOn(false);
			((CrossSectionViewState) ((IViewJOGL) parent1.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
			((CrossSectionViewState) ((IViewJOGL) parent1.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(false);
			((CrossSectionViewState) ((IViewJOGL) parent1.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(false);
			
			((IViewJOGL) parent1.getView()).getDrawingAreaJOGL().recompose();
			
		} else {
			((DiscreteCrossSectionViewState) ((IViewJOGL) parent2.getView()).getViewStateJOGL()).getEdgeVisualizable().setIsOn(true);
			((DiscreteCrossSectionViewState) ((IViewJOGL) parent2.getView()).getViewStateJOGL()).getFaceVisualizable().setIsOn(false);
			((DiscreteCrossSectionViewState) ((IViewJOGL) parent2.getView()).getViewStateJOGL()).getVertexVisualizable().setIsOn(false);
		
			((IViewJOGL) parent2.getView()).getDrawingAreaJOGL().recompose();	
		}
		
		
	}

	
	public void redo() {
		// TODO Auto-generated method stub
		
	}


	
	public void undo() {
		// TODO Auto-generated method stub
		
	}

}
