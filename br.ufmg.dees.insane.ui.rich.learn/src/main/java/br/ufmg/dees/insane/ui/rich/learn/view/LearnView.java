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

package br.ufmg.dees.insane.ui.rich.learn.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;

/**
 * This class makes the view for the interactive processor.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class LearnView extends IView {
	
	private InternalInterfaceLearn parent; 

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public LearnView(InternalInterfaceLearn parent) { 
		this.parent = parent;
		super.setViewState(new LearnViewState());
		super.setDrawingArea(new DrawingArea(this));
		super.setController(new LearnController(this));
	}


	/** {@inheritDoc} */
	@Override
	public void setCoord(String x, String y) {
    	this.parent.setCoord(x, y);
    }

	/**
	 * Return the parent.
	 * @return parent The parent
	 */
	public InternalInterfaceLearn getParent() {
		return parent;
	}

	/**
	 * Set the parent.
	 * @param parent The Internal Interface Learn
	 */
	public void setParent(InternalInterfaceLearn parent) {
		this.parent = parent;
	}
}
