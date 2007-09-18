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


/**
*A class representing a shape function for the quadrilateral element Q9.
*
*@author Lucas, Marcelo & Penna, samuel, Pitangueira, Roque
*@version 1.0
*@since December 2003, last modified September 2007
*/

public class Q9 extends QuadrilateralC0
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
		double b = g[1];
		
		IVector n = new IVector(9);
		
		double n0 = ((0.25)*(1-a)*(1-b)*(a*b));
		double n1 = ((-0.5)*(1-(a*a))*(1-b)*(b));
		double n2 = ((-0.25)*(1+a)*(1-b)*(a*b));
		double n3 = ((0.5)*(1+a)*(1-(b*b))*(a));
		double n4 = ((0.25)*(1+a)*(1+b)*(a*b));
		double n5 = ((0.5)*(1-(a*a))*(1+b)*(b));
		double n6 = ((-0.25)*(1-a)*(1+b)*(a*b));
		double n7 = ((-0.5)*(1-a)*(1-(b*b))*(a));
		double n8 = ((1-(a*a))*(1-(b*b)));
		
		n.setElement(0,n0);
		n.setElement(1,n1);
		n.setElement(2,n2);
		n.setElement(3,n3);
		n.setElement(4,n4);
		n.setElement(5,n5);
		n.setElement(6,n6);
		n.setElement(7,n7);
		n.setElement(8,n8);
		
		return (n);
	}
	
	/** Returns the IMatrix containing the values of shape function derived in xi and eta evalueted in provided points.
	*@param g The vector containing the coordinates which the shape function will be evalueted.
	*@param cN The matrix containing nodal coordinates in cartesian system.
	*@return The IMatrix containing the values of shape function derived in xi and eta evalueted in provided points.
	*/
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) 
	{
		double a = g[0]; //g[0] refere-se a coordenada xi
		double b = g[1]; //g[1] refere-se a coordenada eta
		
		IMatrix dl = new IMatrix(2,9);
		
	//derivadas em relacao a xi (a = xi e b = eta)
		double dl0 = (0.25)*(1-2*a)*(1-b)*b;
		double dl1 = (1-b)*a*b;
		double dl2 = (-1)*(0.25)*(1+2*a)*(1-b)*b;
		double dl3 = (0.5)*(1+2*a)*(1-(b*b));
		double dl4 = (0.25)*(1+2*a)*(1+b)*b;
		double dl5 = (-1)*(1+b)*a*b;
		double dl6 = (-1)*(0.25)*(1-2*a)*(1+b)*b;
		double dl7 = (-1)*(0.5)*(1-2*a)*(1-(b*b));
		double dl8 = (-1)*2*(1-(b*b))*a;
	//derivadas em relacao a eta (a = xi e b = eta)
		double dl9 = (0.25)*(1-a)*(1-2*b)*a;
		double dl10 = (-1)*(0.5)*(1-(a*a))*(1-2*b);
		double dl11 = (-1)*(0.25)*(1+a)*(1-2*b)*a;
		double dl12 = (-1)*(1+a)*a*b;
		double dl13 = (0.25)*(1+a)*(1+2*b)*a;
		double dl14 = (0.5)*(1-(a*a))*(1+2*b);
		double dl15 = (-1)*(0.25)*(1-a)*(1+2*b)*a;
		double dl16 = (1-a)*a*b;
		double dl17 = (-1)*2*(1-(a*a))*b;

	//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0,0,dl0);
		dl.setElement(0,1,dl1);
		dl.setElement(0,2,dl2);
		dl.setElement(0,3,dl3);
		dl.setElement(0,4,dl4);
		dl.setElement(0,5,dl5);
		dl.setElement(0,6,dl6);
		dl.setElement(0,7,dl7);
		dl.setElement(0,8,dl8);
	//derivadas em relacao a eta na linha 1 da IMatrix
		dl.setElement(1,0,dl9);
		dl.setElement(1,1,dl10);
		dl.setElement(1,2,dl11);
		dl.setElement(1,3,dl12);
		dl.setElement(1,4,dl13);
		dl.setElement(1,5,dl14);
		dl.setElement(1,6,dl15);
		dl.setElement(1,7,dl16);
		dl.setElement(1,8,dl17);
		
		return (dl);
	}
	
	/** Return the IMatrix containing nodal coordinates of this shape in natural system.
	*@return natCoords The IMatrix with nodal coordinates of this shape in natural system.
	*/
	@Override
	public IMatrix getNaturalNodalCoords()
	{
		IMatrix natCoords = new IMatrix(2,9);
		
	//coordenadas naturais de xi
		natCoords.setElement(0,0,-1);
		natCoords.setElement(0,1,0);
		natCoords.setElement(0,2,1);
		natCoords.setElement(0,3,1);
		natCoords.setElement(0,4,1);
		natCoords.setElement(0,5,0);
		natCoords.setElement(0,6,-1);
		natCoords.setElement(0,7,-1);
		natCoords.setElement(0,8,0);
		
	//coodenadas naturais de eta
		natCoords.setElement(1,0,-1);
		natCoords.setElement(1,1,-1);
		natCoords.setElement(1,2,-1);
		natCoords.setElement(1,3,0);
		natCoords.setElement(1,4,1);
		natCoords.setElement(1,5,1);
		natCoords.setElement(1,6,1);
		natCoords.setElement(1,7,0);
		natCoords.setElement(1,8,0);
		
			return natCoords;
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.shape.Shape2D#getType()
     */
    @Override
	public String getType() {
        return "Q9";
    }
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.Shape#getLineShape()
	 */
	@Override
	public Shape getLineShape() {
		return new L3();
	}
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.Shape#getAreaShape()
	 */
	@Override
	public Shape getAreaShape() {
		return new Q9();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.Shape#getVolumeShape()
	 */
	@Override
	public Shape getVolumeShape() {
		return new Q9();
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.shape.ShapeC0#getIntegrationOrder()
	 */
	@Override
	public int getIntegrationOrder() {
		return 3;
	}
	
}


