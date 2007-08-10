/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.disc.parametricintegration;

import br.ufmg.dees.insane.model.disc.shape.L3;

/**
*A class representing the parametric integration for three nodes line elements.<p>
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since Jully 2004
*/

public class PIL3 extends Line
{
	/** Constructs parametric integration for three nodes, set its shape to L3, set its type to PIL3.*/
	public PIL3()
	{
		this.setShape(new L3());
		this.setType("PIL3");
		pointForces.clear();
	}
	
//********************************************************************************
	
	/** Return the integration order of this PIL3.
	*@return the integration order of this PIL3.
	*/
	@Override
	public int getIntegrationOrder()
	{
		return 3;
	}
	
//********************************************************************************

}
