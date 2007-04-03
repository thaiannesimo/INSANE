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

package br.ufmg.dees.insane.model.geo.halfEdgeDataStructure;

import java.io.Serializable;

/**
 * This class represents the visibility of the faces, edges and vertex.
 * @author	Ferreira, Reginaldo & Pitangueira, Roque
 * @since   18/03/2007
 */
public class HalfEdgeState implements Serializable {

	private static final long serialVersionUID = 1L;
	private boolean visible;
	
//  ****************************************************************************	
	
	/**
     * The class constructor 
     */
    public HalfEdgeState()
    {
    	this.visible = true;
    }
    
//  ****************************************************************************
	
    /** Sets the visibility of the geometric element. */
	public void setVisibility(Boolean st)
	{
		this.visible = st;
	}
	
//  ****************************************************************************
	
	/** Return the state of the visibility (true or false)*/
	public Boolean isVisible()
	{
		return this.visible;
	}    
//  ****************************************************************************  
}