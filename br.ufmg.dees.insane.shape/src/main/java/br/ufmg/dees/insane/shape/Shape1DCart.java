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
package br.ufmg.dees.insane.shape;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;

/**
*A class representing a shape in one dimension and cartesian coordinates.
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.0
*@since September 2003
*/

public abstract class Shape1DCart implements ShapeCart, Serializable {

	//No natural coords for ShapeCart
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(1,2);
		
		natCoords.setElement(0,0,-1);
		natCoords.setElement(0,1,1);
		
		return natCoords;
	}

}
