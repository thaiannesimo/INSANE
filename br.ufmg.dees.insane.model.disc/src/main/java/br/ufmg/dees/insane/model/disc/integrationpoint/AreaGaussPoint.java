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
package br.ufmg.dees.insane.model.disc.integrationpoint;

/**
*A class representing a AreaGaussPoint for Area coordinates.
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since May 2004
*/

public class AreaGaussPoint extends IntegrationPoint
{
	/** The weight of this AreaGaussPoint. */
	protected double weight;
	
	/** The two dimensional array representing the area coordinates for this AreaGaussPoint. */
	private static final double[][] 
//Os valores entre chaves sao para xi_1, xi_2 e xi_3 respectivamente)
	areaGaussCoords = {
//para 1 ponto de Gauss 
	{0.3333333333, 0.3333333333, 0.3333333333},
//para 2 ponto de Gauss = para 1 ponto
	{0.3333333333, 0.3333333333, 0.3333333333},
//para 3 pontos de Gauss
	{0.5, 0.5, 0, 0, 0.5, 0.5, 0.5, 0, 0.5},
//para 4 pontos de Gauss
	{0.3333333333333, 0.3333333333333, 0.3333333333333, 0.6, 0.2, 0.2, 0.2, 0.6, 0.2, 0.2, 0.2, 0.6},
//para 5 pontos de Gauss = para 4 pontos
	{0.3333333333333, 0.3333333333333, 0.3333333333333, 0.6, 0.2, 0.2, 0.2, 0.6, 0.2, 0.2, 0.2, 0.6},
//para 6 pontos de Gauss
	{0.8168475730, 0.0915762135, 0.0915762135, 0.0915762135, 0.8168475730, 0.0915762135, 0.0915762135, 0.0915762135, 0.8168475730, 0.1081030182, 0.4459484909, 0.4459484909, 0.4459484909, 0.1081030182, 0.4459484909, 0.4459484909, 0.4459484909, 0.1081030182}
};

	//pesos relacionados aos pontos de gauss
	/** The two dimensional array representing the weights related to the area coordinates for this AreaGaussPoint. */
	private static final double[][]
	//Ha somente um fator de peso para utilizar na integracao de coordenadas de area
	areaGaussWeights = {
	//para 1 ponto de Gauss
	{1},
	//para 2 pontos de Gauss
	{0, 0},
	//para 3 pontos de Gauss
	{0.3333333333, 0.3333333333, 0.3333333333},
	//para 4 pontos de Gauss
	{-0.5625, 0.52083333333, 0.52083333333, 0.52083333333},
	//para 5 pontos de Gauss
	{0, 0, 0, 0, 0},
	//para 6 pontos de Gauss
	{0.1099517437, 0.1099517437, 0.1099517437, 0.2233815897, 0.2233815897, 0.2233815897}
};
	
//********************************************************************************

	@Override
	public void setWeight1(int a, int b){};
	
	@Override
	public void setWeight2(int a, int b){};
	
	@Override
	public void setWeight3(int a, int b){};
	
	@Override
	public void setWeight4(int a, int b){};

//********************************************************************************
	
	/** The constructor of this AreaGaussPoint .*/
	public AreaGaussPoint()
	{
		coord_1 = coord_2 = coord_3 = coord_4 = 0.0;
		weight = 1.0;
	}

//********************************************************************************
	
	/** Returns the gauss coord xi_1 of this AreaGaussPoint .*/
	@Override
	public double getCoord1()
	{ 
		return (coord_1);
	}
		
	/** Sets the gaussCoord xi_1 of this AreaGaussPoint.
	*@param a The integration order wich this AreaGaussPoint will be used.
	*@param b The number of AreaGaussPoint.
	*/
	@Override
	public void setCoord1(int a, int b)
	{
		coord_1 = areaGaussCoords[a][b];
		coords[0] = coord_1;
	}
	
//********************************************************************************
	
	/** Returns the gauss coord xi_2 of this AreaGaussPoint .*/
	@Override
	public double getCoord2()
	{ 
		return (coord_2);
	}
	
	/** Sets the gaussCoord xi_2 of this AreaGaussPoint.
	*@param a The integration order wich this AreaGaussPoint will be used.
	*@param b The number of AreaGaussPoint.
	*/
	@Override
	public void setCoord2(int a, int b)
	{
		coord_2 = areaGaussCoords[a][b];
		coords[1] = coord_2;
	}
	
//********************************************************************************		
	
	/** Returns the gauss coord xi_3 of this AreaGaussPoint .*/
	@Override
	public double getCoord3()
	{
		return (coord_3);
	}
	
	/** Sets the gaussCoord xi_3 of this AreaGaussPoint.
	*@param a The integration order wich this AreaGaussPoint will be used.
	*@param b The number of AreaGaussPoint.
	*/
	@Override
	public void setCoord3(int a, int b)
	{
		coord_3 = areaGaussCoords[a][b];
		coords[2] = coord_3;
	}
	
//********************************************************************************
	
	/** Returns the gauss coord xi_4 of this AreaGaussPoint .*/
	@Override
	public double getCoord4()
	{
		return (coord_4);
	}
	
	/** Sets the gaussCoord xi_4 of this AreaGaussPoint.
	*@param a The integration order wich this AreaGaussPoint will be used.
	*@param b The number of AreaGaussPoint.
	*/
	@Override
	public void setCoord4(int a, int b) 
	{
		coord_4 = areaGaussCoords[a][b];
		coords[3] = coord_4;
	}
	
//********************************************************************************
	
	/** Returns the array containing the coordinates of this AreaGaussPoint .*/
	@Override
	public double[] getCoords()
	{
		return coords;
	}
	
//********************************************************************************
	
	/** Returns the weight of this AreaGaussPoint .*/
	@Override
	public double getWeights()
	{
		return weight;
	}
	
	/** Sets the weight of this AreaGaussPoint.
	*@param a The integration order wich this AreaGaussPoint will be used.
	*@param b The number of AreaGaussPoint.
	*/
	@Override
	public void setWeight(int a, int b)
	{
		weight = areaGaussWeights[a][b];
	}
	
//********************************************************************************

}
