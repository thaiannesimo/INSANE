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

import br.ufmg.dees.insane.model.disc.parametricintegration.PIL4;
import br.ufmg.dees.insane.model.disc.parametricintegration.PIT10;
import br.ufmg.dees.insane.model.disc.parametricintegration.ParametricIntegration;
import br.ufmg.dees.insane.model.disc.pointforce.PointForce;
import br.ufmg.dees.insane.model.disc.shape.Shape;

/**
*A class representing a triangular parametric axisymetric element T10.
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since September 2004
*/

public class ElmAxiT10 extends Triangular
{

	private final static long serialVersionUID = 1L;
	
//********************************************************************************
	
	/** Constructs an triangular parametric axisymetric element T10" and set its shape to T10.*/
	public ElmAxiT10(Shape shp)
	{
		equations = new int[60];
		this.setShape(shp);
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the line loads for this ElmT10
	*@return PIL4 The ParametricIntegration object related to the line loads for this ElmT10.
	*/
	@Override
	public ParametricIntegration getLineEqLoad()
	{
		return (new PIL4());
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the volume loads for this ElmT10
	*@return PIT10 The ParametricIntegration object related to the area loads for this ElmT10.
	*/
	@Override
	protected ParametricIntegration getAreaEqLoad()
	{
		return (new PIT10((this.getElmCoefficient())/(this.getCrossSection().getThickness())));
	}
	
//********************************************************************************
	
	/** Return the ParametricIntegration object related to the volume loads for this Element
	*@return  The ParametricIntegration object related to the volume loads for this Element.
	*/
	@Override
	protected ParametricIntegration getVolumeEqLoad()
	{
		return null;
	}
	
//********************************************************************************	

	/** Return a ArrayList with PointForces representing the equivalent nodal load.
	*The utility of this method is receive the ParametricIntegration object and select its apropriated integration type method.
	*@return The ArrayList with PointForces representing the equivalent nodal load.
	*/
	@Override
	protected ArrayList<PointForce> getIntegralValues(ParametricIntegration a)
	{
		return (a.getIntegralFTimesX());
	}
	
//********************************************************************************

}
