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
package br.ufmg.dees.insane.model.disc.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.disc.parametricintegration.PIH20;
import br.ufmg.dees.insane.model.disc.parametricintegration.PIL3;
import br.ufmg.dees.insane.model.disc.parametricintegration.PIQ8;
import br.ufmg.dees.insane.model.disc.parametricintegration.ParametricIntegration;
import br.ufmg.dees.insane.model.disc.pointforce.PointForce;
import br.ufmg.dees.insane.model.disc.shape.Shape;

/**
*A class representing a hexahedral parametric element H20.
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since September 2004
*/

public class ElmH20 extends Hexahedral
{
	private final static long serialVersionUID = 1L;
	
//********************************************************************************
	
	/** Constructs an hexahedral parametric element H20 and set its shape to H20.*/
	public ElmH20(Shape shp)
	{
		equations = new int[120];
		this.setShape(shp);
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the line loads for this ElmH20
	*@return PIL3 The ParametricIntegration object related to the line loads for this ElmH20.
	*/
	@Override
	public ParametricIntegration getLineEqLoad()
	{
		return (new PIL3());
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the area loads for this ElmH20
	*@return PIQ8 The ParametricIntegration object related to the area loads for this ElmH20.
	*/
	@Override
	protected ParametricIntegration getAreaEqLoad()
	{
		return (new PIQ8());
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the volume loads for this ElmH8
	*@return  The ParametricIntegration object related to the volume loads for this ElmH8.
	*/
	@Override
	protected ParametricIntegration getVolumeEqLoad()
	{
		return (new PIH20());
	}
	
//********************************************************************************
	
	/** Return a ArrayList with PointForces representing the equivalent nodal load.
	*The utility of this method is receive the ParametricIntegration object and select its apropriated integration type method.
	*@return The ArrayList with PointForces representing the equivalent nodal load.
	*/
	@Override
	protected ArrayList<PointForce> getIntegralValues(ParametricIntegration a)
	{
		return (a.getIntegralF());
	}
	
//********************************************************************************

}
