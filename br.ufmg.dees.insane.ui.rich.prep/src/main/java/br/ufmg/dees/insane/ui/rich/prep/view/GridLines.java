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

package br.ufmg.dees.insane.ui.rich.prep.view;

import java.awt.geom.Line2D;

import br.ufmg.dees.insane.util.IPoint3d;

/**
 *
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 28/04/2007
 */
public class GridLines extends Line2D.Double {
	
	private static final long serialVersionUID = 1L;
	private IPoint3d pStart;
    private IPoint3d pEnd;

    
//  ****************************************************************************
    
    /** The default constructor. */
    public GridLines(IPoint3d p1, IPoint3d p2)
    {
    	this.pStart = p1;
    	this.pEnd = p2;
    }

//  ****************************************************************************
	
    public IPoint3d getPEnd()
    {
		return pEnd;
	}

//  ****************************************************************************
	
    public IPoint3d getPStart()
    {
		return pStart;
	}

//	****************************************************************************  
}