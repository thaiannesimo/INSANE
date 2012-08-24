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
import java.util.ArrayList;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a shape function for the SEL3 element.
 * OBS. Nodes numbered differently from L3.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since June 2011 */

public class BL3 extends NCSUnidimensional implements Serializable  {
	
	private static final long serialVersionUID = 1L;
	
	private L3 l3 = new L3();
	
	/** {@inheritDoc} */
	public String getType() {
		return "SEL3";
	}

	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN)	{
		
		IVector temp = l3.getShapeFunction(g, cN);
		
		IVector n = new IVector(3);

		n.setElement(0, temp.getElement(0));
		n.setElement(1, temp.getElement(2));
		n.setElement(2, temp.getElement(1));

		return (n);
	}

	/** {@inheritDoc} */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		
		IMatrix temp = l3.getDerivedShapeFunction(g, cN);
		
		IMatrix dl = new IMatrix(1, 3);

		dl.setElement(0, 0, temp.getElement(0, 0));
		dl.setElement(0, 1, temp.getElement(0, 2));
		dl.setElement(0, 2, temp.getElement(0, 1));

		return (dl);
	}

	/** {@inheritDoc} */
	public IMatrix getNaturalNodalCoords() {
		
		IMatrix temp = l3.getNaturalNodalCoords();
		
		IMatrix natCoords = new IMatrix(1, 3);

		natCoords.setElement(0, 0, temp.getElement(0, 0));
		natCoords.setElement(0, 1, temp.getElement(0, 2));
		natCoords.setElement(0, 2, temp.getElement(0, 1));

		return natCoords;
	}

	/** {@inheritDoc} */
	public int getIntegrationOrder() {
		return l3.getIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int[] getDerivedIntegrationOrder() {
		return l3.getDerivedIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int getNumberOfNodes() {
		return l3.getNumberOfNodes();
	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return l3.getNumberOfNaturalCoords();
	}
	
	/** {@inheritDoc} */
	public NaturalCoordsShape getLineShape() {
		return new BL3();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getAreaShape() {
		return new BL3();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getVolumeShape() {
		return new BL3();
	}

	/** {@inheritDoc} */
	public Shape getSubElementShape() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getSubElementsNodesNumbers(int n) {
		throw new UnsupportedOperationException("Operation not supported");			
	}
	
	/** {@inheritDoc} */
	public Shape getBoundaryShape() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getBoundariesNodesNumbers() {
		throw new UnsupportedOperationException("Operation not supported");
	}
	
}
