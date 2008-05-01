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
package br.ufmg.dees.insane.commons.view;

import java.io.Serializable;

/**
 * A simple View.
 * @author Flavio Fonseca, Roque Pitangueira
 * @since April 2008
 */
public class SimpleView extends IView implements Serializable {
	
	private static final long serialVersionUID = 1L;

	private final InternalInterface parent;
	
	/**
	 * Constructor method.
	 * @param parent parent interface
	 */
	public SimpleView(InternalInterface parent) {
		this.parent = parent;
		super.setViewState(new SimpleViewState());
	}
	
	/** {@inheritDoc} */
	@Override
	public void setCoord(String x, String y) {
		// Empty
	}

	/**
	 * @return the parent
	 */
	public InternalInterface getParent() {
		return parent;
	}

}
