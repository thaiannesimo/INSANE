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

/** A class representing a shape function for the SEQ8 element.
 * OBS. Nodes numbered differently from Q8.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2011 */
public class BQ8 extends NCSQuadrilateral implements SubElementable, Serializable {

	private static final long serialVersionUID = 1L;

	private Q8 q8 = new Q8();

	/** {@inheritDoc} */
	public String getType() {
		return "BQ8";
	}

	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN) {

		IVector temp = q8.getShapeFunction(g, cN);

		IVector s = new IVector(8);

		s.setElement(0, temp.getElement(0));
		s.setElement(1, temp.getElement(2));
		s.setElement(2, temp.getElement(4));
		s.setElement(3, temp.getElement(6));
		s.setElement(4, temp.getElement(1));
		s.setElement(5, temp.getElement(3));
		s.setElement(6, temp.getElement(5));
		s.setElement(7, temp.getElement(7));

		return (s);

	}

	/** {@inheritDoc} */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

		IMatrix temp = q8.getDerivedShapeFunction(g, cN);

		IMatrix dl = new IMatrix(2, 8);

		dl.setElement(0, 0, temp.getElement(0, 0));
		dl.setElement(0, 1, temp.getElement(0, 2));
		dl.setElement(0, 2, temp.getElement(0, 4));
		dl.setElement(0, 3, temp.getElement(0, 6));
		dl.setElement(0, 4, temp.getElement(0, 1));
		dl.setElement(0, 5, temp.getElement(0, 3));
		dl.setElement(0, 6, temp.getElement(0, 5));
		dl.setElement(0, 7, temp.getElement(0, 7));

		dl.setElement(1, 0, temp.getElement(1, 0));
		dl.setElement(1, 1, temp.getElement(1, 2));
		dl.setElement(1, 2, temp.getElement(1, 4));
		dl.setElement(1, 3, temp.getElement(1, 6));
		dl.setElement(1, 4, temp.getElement(1, 1));
		dl.setElement(1, 5, temp.getElement(1, 3));
		dl.setElement(1, 6, temp.getElement(1, 5));
		dl.setElement(1, 7, temp.getElement(1, 7));

		return (dl);
	}

	/** {@inheritDoc} */
	public IMatrix getNaturalNodalCoords() {

		IMatrix temp = q8.getNaturalNodalCoords();

		IMatrix natCoords = new IMatrix(2, 8);

		natCoords.setElement(0, 0, temp.getElement(0, 0));
		natCoords.setElement(0, 1, temp.getElement(0, 2));
		natCoords.setElement(0, 2, temp.getElement(0, 4));
		natCoords.setElement(0, 3, temp.getElement(0, 6));
		natCoords.setElement(0, 4, temp.getElement(0, 1));
		natCoords.setElement(0, 5, temp.getElement(0, 3));
		natCoords.setElement(0, 6, temp.getElement(0, 5));
		natCoords.setElement(0, 7, temp.getElement(0, 7));

		natCoords.setElement(1, 0, temp.getElement(1, 0));
		natCoords.setElement(1, 1, temp.getElement(1, 2));
		natCoords.setElement(1, 2, temp.getElement(1, 4));
		natCoords.setElement(1, 3, temp.getElement(1, 6));
		natCoords.setElement(1, 4, temp.getElement(1, 1));
		natCoords.setElement(1, 5, temp.getElement(1, 3));
		natCoords.setElement(1, 6, temp.getElement(1, 5));
		natCoords.setElement(1, 7, temp.getElement(1, 7));

		return natCoords;
	}

	/** {@inheritDoc} */
	public int getIntegrationOrder() {
		return q8.getIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int[] getDerivedIntegrationOrder() {
		return q8.getDerivedIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int getNumberOfNodes() {
		return q8.getNumberOfNodes();
	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return q8.getNumberOfNaturalCoords();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getLineShape() {
		return new BL3();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getAreaShape() {
		return new BQ8();
	}

	/** {@inheritDoc} */
	public NaturalCoordsShape getVolumeShape() {
		return new BQ8();
	}
	
	/** {@inheritDoc} */
	public Shape getSubElementShape() {
		return new BQ4();
	}

	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getSubElementsNodesNumbers(int n) {

		ArrayList<ArrayList<Integer>> subElements = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> e1 = new ArrayList<Integer>();
		ArrayList<Integer> e2 = new ArrayList<Integer>();
		ArrayList<Integer> e3 = new ArrayList<Integer>();
		
		for (int i = 0; i < 2; i++) { e1.add(n); e2.add(n); e3.add(n); }

		switch (n) {
		case 1:

			e1.add(2);
			e1.add(3);
			subElements.add(e1);

			e2.add(3);
			e2.add(4);
			subElements.add(e2);

			break;
		case 2:

			e1.add(3);
			e1.add(4);
			subElements.add(e1);

			e2.add(4);
			e2.add(1);
			subElements.add(e2);

			break;
		case 3:

			e1.add(1);
			e1.add(2);
			subElements.add(e1);

			e2.add(4);
			e2.add(1);
			subElements.add(e2);

			break;
		case 4:

			e1.add(1);
			e1.add(2);
			subElements.add(e1);

			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			break;
		case 5:

			e1.add(4);
			e1.add(1);
			subElements.add(e1);

			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			e3.add(3);
			e3.add(4);
			subElements.add(e3);

			break;
		case 6:

			e1.add(1);
			e1.add(2);
			subElements.add(e1);

			e2.add(3);
			e2.add(4);
			subElements.add(e2);

			e3.add(4);
			e3.add(1);
			subElements.add(e3);

			break;
		case 7:

			e1.add(4);
			e1.add(1);
			subElements.add(e1);

			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			e3.add(1);
			e3.add(2);
			subElements.add(e3);

			break;
		case 8:

			e1.add(1);
			e1.add(2);
			subElements.add(e1);

			e2.add(3);
			e2.add(4);
			subElements.add(e2);

			e3.add(2);
			e3.add(3);
			subElements.add(e3);

			break;
		default:
			throw new UnsupportedOperationException("Operation not supported");
		}

		return subElements;

	}
	
	/** {@inheritDoc} */
	public Shape getBoundaryShape() {
		return new BL3();
	}

	/** {@inheritDoc} */
	public  ArrayList<ArrayList<Integer>> getBoundariesNodesNumbers() {

		ArrayList<ArrayList<Integer>> eBoundary = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> boundary1 = new ArrayList<Integer>();
		boundary1.add(1);
		boundary1.add(2);
		boundary1.add(5);
		eBoundary.add(boundary1);

		ArrayList<Integer> boundary2 = new ArrayList<Integer>();
		boundary2.add(2);
		boundary2.add(3);
		boundary2.add(6);
		eBoundary.add(boundary2);

		ArrayList<Integer> boundary3 = new ArrayList<Integer>();
		boundary3.add(3);
		boundary3.add(4);
		boundary3.add(7);
		eBoundary.add(boundary3);

		ArrayList<Integer> boundary4 = new ArrayList<Integer>();
		boundary4.add(4);
		boundary4.add(1);
		boundary4.add(8);
		eBoundary.add(boundary4);

		return eBoundary;

	}
	
	/** {@inheritDoc} */
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

			IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
			IVector vNormal = new IVector(3);
			IVector tg1 = new IVector(3); tangentVectors.getRow(0, tg1);
			IVector tg2 = new IVector(3); tangentVectors.getRow(1, tg2);
			vNormal.cross(tg1, tg2);
			vNormal.scale(1 / vNormal.norm());
			return vNormal;

	}

}
