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

import br.ufmg.dees.insane.util.IVector;

/**
*A class representing a IntegrationPoint.
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since May 2004
*/

public abstract class IntegrationPoint
{
	/** The label of this IntegrationPoint. */
	protected String label;
	
	/** The first coordinate of this IntegrationPoint. */
	protected double coord_1;
	
	/** The second coordinate of this IntegrationPoint. */
	protected double coord_2;
	
	/** The third coordinate of this IntegrationPoint. */
	protected double coord_3;
	
	/** The forth coordinate of this IntegrationPoint. */
	protected double coord_4;
	
	/** The vector of coordinates of this IntegrationPoint. */
	protected double[] coords = {0.0, 0.0, 0.0, 0.0};
	
	/** The first weight of this IntegrationPoint. */
	protected double weight1;
	
	/** The second weight of this IntegrationPoint. */
	protected double weight2;
	
	/** The third weight of this IntegrationPoint. */
	protected double weight3;
	
	/** The forth weight of this IntegrationPoint. */
	protected double weight4;
	
//	/** The six possible stresses of this integration point.<br>
//	*They are stored in this order: <i>Sx, Sy, Sz, Sxy, Sxz, Syz</i>*/
//	protected double[] stresses = new double[6];
	
//********************************************************************************
	
	/** Returns the gauss coord_1 of this IntegrationPoint .*/
	public abstract double getCoord1();
	
	/** Returns the gauss coord_2 of this IntegrationPoint .*/
	public abstract double getCoord2();
	
	/** Returns the gauss coord_3 of this IntegrationPoint .*/
	public abstract double getCoord3();
	
	/** Returns the gauss coord_4 of this IntegrationPoint .*/
	public abstract double getCoord4();
	
	/** Returns the product of gauss weights related to this IntegrationPoint .*/
	public abstract double getWeights();
	
	/** Sets the coord_1 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setCoord1(int a, int b);
	
	/** Sets the coord_2 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setCoord2(int a, int b);
	
	/** Sets the coord_3 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setCoord3(int a, int b);
	
	/** Sets the coord_4 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setCoord4(int a, int b);
	
	/** Sets the weight of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint.
	*/
	public abstract void setWeight(int a, int b);
	
	/** Sets the weight1 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setWeight1(int a, int b);
	
	/** Sets the weight2 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setWeight2(int a, int b);
	
	/** Sets the weight3 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setWeight3(int a, int b);
	
	/** Sets the weight4 of this IntegrationPoint.
	*@param a The integration order wich this IntegrationPoint will be used.
	*@param b The number of IntegrationPoint
	*/
	public abstract void setWeight4(int a, int b);
	
//********************************************************************************
	
	/** Returns the label of this IntegrationPoint.
	*@return The label of this IntegrationPoint.
	*/
	public String getLabel()
	{
		return (label);
	}
	
	/** Sets the label of this IntegrationPoint.
	*@param a The label of this IntegrationPoint.
	*/
	public void setLabel(String a)
	{
		label = a;
	}
	
//********************************************************************************
	
	/** Returns the array containing the coordinates of this GaussPoint .*/
	public double[] getCoords()
	{
		return coords;
	}
	
//********************************************************************************
	public void updateState(){
//   		this.cmod.updateState();	// cmod é um objeto do modelo constitutivo e o metodo updateState() deve ser implementado
}
//********************************************************************************
   public double[][] getEMatrix(IVector v){
//		this.cmod.updateState();	// cmod é um objeto do modelo constitutivo e o metodo updateState() deve ser implementado
   		return null;
   }
//********************************************************************************
}
