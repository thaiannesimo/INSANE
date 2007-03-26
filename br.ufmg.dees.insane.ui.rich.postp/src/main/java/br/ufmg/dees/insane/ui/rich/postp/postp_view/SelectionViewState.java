/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.io.Serializable;

/**
 * A class representing the state of the model.
 * @author	Penna, Samuel & Pitangueira, Roque
 * @since   october 2006
 */
public class SelectionViewState implements Serializable {

 	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	private boolean isElementsSelected = false;
	private boolean isNodesSelected = true;
	private boolean isGaussSelected = true;

	/**
     * The class constructor 
     */
    public SelectionViewState() {
    	
    }

	public boolean isElementsSelected() {
		return isElementsSelected;
	}

	public void setElementsSelected(boolean isElementsSelected) {
		this.isElementsSelected = isElementsSelected;
	}

	public boolean isGaussSelected() {
		return isGaussSelected;
	}

	public void setGaussSelected(boolean isGaussSelected) {
		this.isGaussSelected = isGaussSelected;
	}

	public boolean isNodesSelected() {
		return isNodesSelected;
	}

	public void setNodesSelected(boolean isNodesSelected) {
		this.isNodesSelected = isNodesSelected;
	}

	

//***********************************************************************    
}