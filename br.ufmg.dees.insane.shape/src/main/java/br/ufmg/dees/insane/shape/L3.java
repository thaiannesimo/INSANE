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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;


/**
*A class representing a shape function for the L3 element.
*
*@author Lucas, Marcelo & Pitangueira, Roque
*@version 1.0
*@since Jully 2004
*/

public class L3 extends ShapeC0
{
	private static final long serialVersionUID = 1L;

	/** Returns the IVector containing the values of shape function evalueted in provided points.
	*@param g The vector containing the coordinates which the shape function will be evalueted.
	*@param cN The matrix containing nodal coordinates in cartesian system.
	*@return The IVector containing the values of shape function evalueted in provided points.
	*/
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) 
	{
		double a = g[0];
		
		IVector n = new IVector(3);
		
		double n0 = ((0.5)*(a)*(a-1));
		double n1 = ((1+a)*(1-a));
		double n2 = ((0.5)*(a)*(1+a));
		
		n.setElement(0,n0);
		n.setElement(1,n1);
		n.setElement(2,n2);
		
		return (n);
	}
	
	/** Returns the IMatrix containing the values of shape function derived in xi and eta evalueted in provided points.
	*@param g The vector containing the coordinates which the shape function will be evalueted.
	*@param cN The matrix containing nodal coordinates in cartesian system.
	*@return The IMatrix containing the values of shape function derived with respect to xi and evalueted in provided points.
	*/
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) 
	{
		double a = g[0];
		
		IMatrix dl = new IMatrix(1,3);
		
	//derivadas em relacao a xi (a = xi e b = eta)
		double dl0 = ((0.5)*(-1+2*a));
		double dl1 = ((0.5)*(-4*a));
		double dl2 = ((0.5)*(1+2*a));
		
	//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0,0,dl0);
		dl.setElement(0,1,dl1);
		dl.setElement(0,2,dl2);
		
		return (dl);
	}
	
	/** Return the IMatrix containing nodal coordinates of this shape in natural system.
	*@return natCoords The IMatrix with nodal coordinates of this shape in natural system.
	*/
	@Override
	public IMatrix getNaturalNodalCoords()
	{
		IMatrix natCoords = new IMatrix(1,3);
		
	//coordenadas naturais de xi
		natCoords.setElement(0,0,-1);
		natCoords.setElement(0,1,0);
		natCoords.setElement(0,2,1);
		
		return natCoords;
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape1D#getType()
     */
    @Override
	public String getType() {
        return "L3";
    }

    @Override
	public IMatrix getIntegrationPointsNaturalCoords() {
		IntegrationPoint ip = new GaussPoint();
		IMatrix ipMatrix = new IMatrix(1,3);
		ipMatrix.setElement(0, 0,ip.getCoord(2,0));
		ipMatrix.setElement(0, 1,ip.getCoord(2,1));
		ipMatrix.setElement(0, 2,ip.getCoord(2,2));
		return ipMatrix;
	}

	@Override
	public IVector getIntegrationPointsWeights() {
		IntegrationPoint ip = new GaussPoint();
		IVector weight = new IVector(3);
		weight.setElement(0,ip.getWeight(2,0));
		weight.setElement(1,ip.getWeight(2,1));
		weight.setElement(2,ip.getWeight(2,2));
		return weight;
	}

	@Override
	public Shape getLineShape() {
		return new L3();
	}
	
	@Override
	public Shape getAreaShape() {
		return new L3();
	}

	@Override
	public Shape getVolumeShape() {
		return new L3();
	}
	
}

