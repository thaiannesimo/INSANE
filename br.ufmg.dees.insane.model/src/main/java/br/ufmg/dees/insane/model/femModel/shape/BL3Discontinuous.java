/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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

package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a shape function for the L3 discontinuous element.
 * @author Rodrigo Peixoto, Filipe Emanuel
 * @since November 2011
 */
public class BL3Discontinuous extends NCSUnidimensional implements Serializable  {
	
	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN)	{
		
		double[] lb = new double[2];
		lb[0] = 1.0;
		lb[1] = 1.0;

		return getShapeFunction(g, cN, lb);
	}
	
	/** {@inheritDoc} */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN)	{
		
		double[] lb = new double[2];
		lb[0] = 1.0;
		lb[1] = 1.0;

		return getDerivedShapeFunction(g, cN, lb);
	}

	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb)	{
		double a = g[0];
		
		double lamb1 = lb[0];
		double lamb2 = lb[1];
		
		IVector n = new IVector(3);

		double n0 = ((1 / (lamb1 * (lamb1 + lamb2))) * (a) * (a - lamb2));
		double n1 = ((1 / (lamb2 * (lamb1 + lamb2))) * (a) * (a + lamb1));
		double n2 = ((1 / (lamb1 * lamb2)) * (a + lamb1) * (lamb2 - a));

		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);

		return (n);
	}

	/** {@inheritDoc} */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {
		double a = g[0];
		double lamb1 = lb[0];
		double lamb2 = lb[1];
		
		IMatrix dl = new IMatrix(1, 3);

		//derivadas em relacao a xi (a = xi e b = eta)
		double dl0 = ((1 / (lamb1 * (lamb1 + lamb2))) * (2 * a - lamb2));
		double dl1 = ((1 / (lamb2 * (lamb1 + lamb2))) * (2 * a + lamb1));
		double dl2 = ((1 / (lamb1 * lamb2)) * (lamb2 - lamb1 - 2 * a));

		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);

		return (dl);
	}

	/** {@inheritDoc} */
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(1, 3);
		
		//coordenadas naturais de xi
		natCoords.setElement(0, 0, -1);
		natCoords.setElement(0, 1, 1);
		natCoords.setElement(0, 2, 0);

		return natCoords;
	}
	
	/** {@inheritDoc} */
	public String getType() {
		return "L3Discontinuous";
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getLineShape() {
		return new BL3Discontinuous();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getAreaShape() {
		return new BL3Discontinuous();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getVolumeShape() {
		return new BL3Discontinuous();
	}

	/** {@inheritDoc} */
	public int getIntegrationOrder() {
		return 3;
	}

	/** {@inheritDoc} */
	public int[] getDerivedIntegrationOrder() {
		int[] a = {3};
		return a;
	}

	/** {@inheritDoc} */
	public int getNumberOfNodes() {
		return 3;
	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return 1;
	}
	
}