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
package br.ufmg.dees.insane.ui.rich.solution.view;

import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.ui.rich.solution.InternalInterfaceSolution;

/**
 * @author Samuel Penna, Roque Pitangueira
 */
public class SolutionView extends IView {

	private InternalInterfaceSolution parent;

	/**
	 * Constructor method.
	 * @param parent InternalInterfaceSolution
	 */
	public SolutionView(InternalInterfaceSolution parent) {
		this.parent = parent;
		super.setViewState(new SolutionViewState());
		super.setDrawingArea(new DrawingArea(this));
		super.setController(null);
	}

	/** {@inheritDoc} */
	@Override
	public void setCoord(String x, String y) {
		this.parent.setCoord(x, y);
	}

	/**
	 * Returns parent interface.
	 * @return parent interface
	 */
	public InternalInterfaceSolution getParent() {
		return parent;
	}

	/**
	 * Sets parent. 
	 * @param parent Parent interface.
	 */
	public void internalInterfaceSolution(InternalInterfaceSolution parent) {
		this.parent = parent;
	}

}
