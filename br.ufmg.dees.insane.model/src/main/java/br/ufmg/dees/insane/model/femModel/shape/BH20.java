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

import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a shape function for the SEH20 element.
 * OBS. Nodes numbered differently from H20.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since April 2012 */

public class BH20 extends NCSHexahedral implements SubElementable, Serializable  {

	private static final long serialVersionUID = 1L;

	private H20 h20 = new H20();
	
	/** {@inheritDoc} */
	public String getType() {
		return "SEH20";
	}
	
	/** {@inheritDoc} */
	public IVector getShapeFunction(double[] g, IMatrix cN) {

		IVector temp = h20.getShapeFunction(g, cN);

		IVector s = new IVector(20);

		s.setElement(0, temp.getElement(0));
		s.setElement(1, temp.getElement(2));
		s.setElement(2, temp.getElement(4));
		s.setElement(3, temp.getElement(6));
		s.setElement(4, temp.getElement(12));
		s.setElement(5, temp.getElement(14));
		s.setElement(6, temp.getElement(16));
		s.setElement(7, temp.getElement(18));
		s.setElement(8, temp.getElement(1));
		s.setElement(9, temp.getElement(3));
		s.setElement(10, temp.getElement(5));
		s.setElement(11, temp.getElement(7));
		s.setElement(12, temp.getElement(13));
		s.setElement(13, temp.getElement(15));
		s.setElement(14, temp.getElement(17));
		s.setElement(15, temp.getElement(19));
		s.setElement(16, temp.getElement(8));
		s.setElement(17, temp.getElement(9));
		s.setElement(18, temp.getElement(10));
		s.setElement(19, temp.getElement(11));

		return (s);

	}

	/** {@inheritDoc} */
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {

		IMatrix temp = h20.getDerivedShapeFunction(g, cN);

		IMatrix dl = new IMatrix(3, 20);	

		dl.setElement(0, 0, temp.getElement(0, 0));
		dl.setElement(0, 1, temp.getElement(0, 2));
		dl.setElement(0, 2, temp.getElement(0, 4));
		dl.setElement(0, 3, temp.getElement(0, 6));
		dl.setElement(0, 4, temp.getElement(0, 12));
		dl.setElement(0, 5, temp.getElement(0, 14));
		dl.setElement(0, 6, temp.getElement(0, 16));
		dl.setElement(0, 7, temp.getElement(0, 18));
		dl.setElement(0, 8, temp.getElement(0, 1));
		dl.setElement(0, 9, temp.getElement(0, 3));
		dl.setElement(0, 10, temp.getElement(0, 5));
		dl.setElement(0, 11, temp.getElement(0, 7));
		dl.setElement(0, 12, temp.getElement(0, 13));
		dl.setElement(0, 13, temp.getElement(0, 15));
		dl.setElement(0, 14, temp.getElement(0, 17));
		dl.setElement(0, 15, temp.getElement(0, 19));
		dl.setElement(0, 16, temp.getElement(0, 8));
		dl.setElement(0, 17, temp.getElement(0, 9));
		dl.setElement(0, 18, temp.getElement(0, 10));
		dl.setElement(0, 19, temp.getElement(0, 11));

		dl.setElement(1, 0, temp.getElement(1, 0));
		dl.setElement(1, 1, temp.getElement(1, 2));
		dl.setElement(1, 2, temp.getElement(1, 4));
		dl.setElement(1, 3, temp.getElement(1, 6));
		dl.setElement(1, 4, temp.getElement(1, 12));
		dl.setElement(1, 5, temp.getElement(1, 14));
		dl.setElement(1, 6, temp.getElement(1, 16));
		dl.setElement(1, 7, temp.getElement(1, 18));
		dl.setElement(1, 8, temp.getElement(1, 1));
		dl.setElement(1, 9, temp.getElement(1, 3));
		dl.setElement(1, 10, temp.getElement(1, 5));
		dl.setElement(1, 11, temp.getElement(1, 7));
		dl.setElement(1, 12, temp.getElement(1, 13));
		dl.setElement(1, 13, temp.getElement(1, 15));
		dl.setElement(1, 14, temp.getElement(1, 17));
		dl.setElement(1, 15, temp.getElement(1, 19));
		dl.setElement(1, 16, temp.getElement(1, 8));
		dl.setElement(1, 17, temp.getElement(1, 9));
		dl.setElement(1, 18, temp.getElement(1, 10));
		dl.setElement(1, 19, temp.getElement(1, 11));		

		dl.setElement(2, 0, temp.getElement(2, 0));
		dl.setElement(2, 1, temp.getElement(2, 2));
		dl.setElement(2, 2, temp.getElement(2, 4));
		dl.setElement(2, 3, temp.getElement(2, 6));
		dl.setElement(2, 4, temp.getElement(2, 12));
		dl.setElement(2, 5, temp.getElement(2, 14));
		dl.setElement(2, 6, temp.getElement(2, 16));
		dl.setElement(2, 7, temp.getElement(2, 18));
		dl.setElement(2, 8, temp.getElement(2, 1));
		dl.setElement(2, 9, temp.getElement(2, 3));
		dl.setElement(2, 10, temp.getElement(2, 5));
		dl.setElement(2, 11, temp.getElement(2, 7));
		dl.setElement(2, 12, temp.getElement(2, 13));
		dl.setElement(2, 13, temp.getElement(2, 15));
		dl.setElement(2, 14, temp.getElement(2, 17));
		dl.setElement(2, 15, temp.getElement(2, 19));
		dl.setElement(2, 16, temp.getElement(2, 8));
		dl.setElement(2, 17, temp.getElement(2, 9));
		dl.setElement(2, 18, temp.getElement(2, 10));
		dl.setElement(2, 19, temp.getElement(2, 11));		

		return (dl);
	}

	/** {@inheritDoc} */
	public IMatrix getNaturalNodalCoords() {

		IMatrix temp = h20.getNaturalNodalCoords();

		IMatrix natCoords = new IMatrix(3, 20);

		natCoords.setElement(0, 0, temp.getElement(0, 0));
		natCoords.setElement(0, 1, temp.getElement(0, 2));
		natCoords.setElement(0, 2, temp.getElement(0, 4));
		natCoords.setElement(0, 3, temp.getElement(0, 6));
		natCoords.setElement(0, 4, temp.getElement(0, 12));
		natCoords.setElement(0, 5, temp.getElement(0, 14));
		natCoords.setElement(0, 6, temp.getElement(0, 16));
		natCoords.setElement(0, 7, temp.getElement(0, 18));
		natCoords.setElement(0, 8, temp.getElement(0, 1));
		natCoords.setElement(0, 9, temp.getElement(0, 3));
		natCoords.setElement(0, 10, temp.getElement(0, 5));
		natCoords.setElement(0, 11, temp.getElement(0, 7));
		natCoords.setElement(0, 12, temp.getElement(0, 13));
		natCoords.setElement(0, 13, temp.getElement(0, 15));
		natCoords.setElement(0, 14, temp.getElement(0, 17));
		natCoords.setElement(0, 15, temp.getElement(0, 19));
		natCoords.setElement(0, 16, temp.getElement(0, 8));
		natCoords.setElement(0, 17, temp.getElement(0, 9));
		natCoords.setElement(0, 18, temp.getElement(0, 10));
		natCoords.setElement(0, 19, temp.getElement(0, 11));

		natCoords.setElement(1, 0, temp.getElement(1, 0));
		natCoords.setElement(1, 1, temp.getElement(1, 2));
		natCoords.setElement(1, 2, temp.getElement(1, 4));
		natCoords.setElement(1, 3, temp.getElement(1, 6));
		natCoords.setElement(1, 4, temp.getElement(1, 12));
		natCoords.setElement(1, 5, temp.getElement(1, 14));
		natCoords.setElement(1, 6, temp.getElement(1, 16));
		natCoords.setElement(1, 7, temp.getElement(1, 18));
		natCoords.setElement(1, 8, temp.getElement(1, 1));
		natCoords.setElement(1, 9, temp.getElement(1, 3));
		natCoords.setElement(1, 10, temp.getElement(1, 5));
		natCoords.setElement(1, 11, temp.getElement(1, 7));
		natCoords.setElement(1, 12, temp.getElement(1, 13));
		natCoords.setElement(1, 13, temp.getElement(1, 15));
		natCoords.setElement(1, 14, temp.getElement(1, 17));
		natCoords.setElement(1, 15, temp.getElement(1, 19));
		natCoords.setElement(1, 16, temp.getElement(1, 8));
		natCoords.setElement(1, 17, temp.getElement(1, 9));
		natCoords.setElement(1, 18, temp.getElement(1, 10));
		natCoords.setElement(1, 19, temp.getElement(1, 11));		

		natCoords.setElement(2, 0, temp.getElement(2, 0));
		natCoords.setElement(2, 1, temp.getElement(2, 2));
		natCoords.setElement(2, 2, temp.getElement(2, 4));
		natCoords.setElement(2, 3, temp.getElement(2, 6));
		natCoords.setElement(2, 4, temp.getElement(2, 12));
		natCoords.setElement(2, 5, temp.getElement(2, 14));
		natCoords.setElement(2, 6, temp.getElement(2, 16));
		natCoords.setElement(2, 7, temp.getElement(2, 18));
		natCoords.setElement(2, 8, temp.getElement(2, 1));
		natCoords.setElement(2, 9, temp.getElement(2, 3));
		natCoords.setElement(2, 10, temp.getElement(2, 5));
		natCoords.setElement(2, 11, temp.getElement(2, 7));
		natCoords.setElement(2, 12, temp.getElement(2, 13));
		natCoords.setElement(2, 13, temp.getElement(2, 15));
		natCoords.setElement(2, 14, temp.getElement(2, 17));
		natCoords.setElement(2, 15, temp.getElement(2, 19));
		natCoords.setElement(2, 16, temp.getElement(2, 8));
		natCoords.setElement(2, 17, temp.getElement(2, 9));
		natCoords.setElement(2, 18, temp.getElement(2, 10));
		natCoords.setElement(2, 19, temp.getElement(2, 11));		

		return (natCoords);

	}
	
	/** {@inheritDoc} */
	public int getIntegrationOrder() {
		return h20.getIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int[] getDerivedIntegrationOrder() {
		return h20.getDerivedIntegrationOrder();
	}

	/** {@inheritDoc} */
	public int getNumberOfNodes() {
		return h20.getNumberOfNodes();
	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return h20.getNumberOfNaturalCoords();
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
		return new BH20();
	}

	/** {@inheritDoc} */
	public Shape getSubElementShape() {
		return new BH8();
	}
	
	/** {@inheritDoc} */
	public ArrayList<ArrayList<Integer>> getSubElementsNodesNumbers(int n) {
		
		ArrayList<ArrayList<Integer>> subElements = new ArrayList<ArrayList<Integer>>();

		ArrayList<Integer> e1 = new ArrayList<Integer>();
		ArrayList<Integer> e2 = new ArrayList<Integer>();
		ArrayList<Integer> e3 = new ArrayList<Integer>();
		ArrayList<Integer> e4 = new ArrayList<Integer>();
		
		for (int i = 0; i < 4; i++) { e1.add(n); e2.add(n); e3.add(n); e4.add(n); }
		
		switch (n) {
		case 1:			

			e1.add(5);
			e1.add(6);
			e1.add(7);
			e1.add(8);			
			subElements.add(e1);
			
			e2.add(2);
			e2.add(3);
			e2.add(7);
			e2.add(6);			
			subElements.add(e2);

			e3.add(4);
			e3.add(8);
			e3.add(7);
			e3.add(3);			
			subElements.add(e3);	

			break;
		case 2:

			e1.add(6);
			e1.add(7);
			e1.add(8);
			e1.add(5);			
			subElements.add(e1);

			e2.add(1);
			e2.add(5);
			e2.add(8);
			e2.add(4);			
			subElements.add(e2);

			e3.add(3);
			e3.add(4);
			e3.add(8);
			e3.add(7);			
			subElements.add(e3);	

			break;
		case 3:

			e1.add(7);
			e1.add(8);
			e1.add(5);
			e1.add(6);			
			subElements.add(e1);

			e2.add(4);
			e2.add(1);
			e2.add(5);
			e2.add(8);			
			subElements.add(e2);

			e3.add(2);
			e3.add(6);
			e3.add(5);
			e3.add(1);			
			subElements.add(e3);	

			break;
		case 4:

			e1.add(8);
			e1.add(5);
			e1.add(6);
			e1.add(7);			
			subElements.add(e1);

			e2.add(1);
			e2.add(2);
			e2.add(6);
			e2.add(5);			
			subElements.add(e2);

			e3.add(3);
			e3.add(7);
			e3.add(6);
			e3.add(2);			
			subElements.add(e3);	

			break;
		case 5:

			e1.add(1);
			e1.add(4);
			e1.add(3);
			e1.add(2);			
			subElements.add(e1);

			e2.add(8);
			e2.add(7);
			e2.add(3);
			e2.add(4);
			subElements.add(e2);

			e3.add(6);
			e3.add(2);
			e3.add(3);
			e3.add(7);
			subElements.add(e3);		

			break;
		case 6:

			e1.add(7);
			e1.add(3);
			e1.add(4);
			e1.add(8);
			subElements.add(e1);

			e2.add(5);
			e2.add(8);
			e2.add(4);
			e2.add(1);
			subElements.add(e2);

			e3.add(2);
			e3.add(1);
			e3.add(4);
			e3.add(3);
			subElements.add(e3);	

			break;
		case 7:

			e1.add(3);
			e1.add(2);
			e1.add(1);
			e1.add(4);
			subElements.add(e1);

			e2.add(8);
			e2.add(4);
			e2.add(1);
			e2.add(5);
			subElements.add(e2);

			e3.add(6);
			e3.add(5);
			e3.add(1);
			e3.add(2);
			subElements.add(e3);	

			break;
		case 8:

			e1.add(5);
			e1.add(1);
			e1.add(2);
			e1.add(6);
			subElements.add(e1);

			e2.add(7);
			e2.add(6);
			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			e3.add(4);
			e3.add(3);
			e3.add(2);
			e3.add(1);
			subElements.add(e3);	

			break;
		case 9:

			e1.add(5);
			e1.add(6);
			e1.add(7);
			e1.add(8);
			subElements.add(e1);

			e2.add(3);
			e2.add(4);
			e2.add(8);
			e2.add(7);
			subElements.add(e2);

			e3.add(2);
			e3.add(3);
			e3.add(7);
			e3.add(6);
			subElements.add(e3);

			e4.add(1);
			e4.add(5);
			e4.add(8);
			e4.add(4);
			subElements.add(e4);

			break;
		case 10:

			e1.add(6);
			e1.add(7);
			e1.add(8);
			e1.add(5);
			subElements.add(e1);

			e2.add(4);
			e2.add(1);
			e2.add(5);
			e2.add(8);
			subElements.add(e2);

			e3.add(2);
			e3.add(6);
			e3.add(5);
			e3.add(1);
			subElements.add(e3);

			e4.add(3);
			e4.add(4);
			e4.add(8);
			e4.add(7);
			subElements.add(e4);

			break;
		case 11:

			e1.add(7);
			e1.add(8);
			e1.add(5);
			e1.add(6);
			subElements.add(e1);

			e2.add(3);
			e2.add(7);
			e2.add(6);
			e2.add(2);
			subElements.add(e2);

			e3.add(1);
			e3.add(2);
			e3.add(6);
			e3.add(5);
			subElements.add(e3);

			e4.add(4);
			e4.add(1);
			e4.add(5);
			e4.add(8);
			subElements.add(e4);

			break;
		case 12:

			e1.add(8);
			e1.add(5);
			e1.add(6);
			e1.add(7);
			subElements.add(e1);

			e2.add(4);
			e2.add(8);
			e2.add(7);
			e2.add(3);
			subElements.add(e2);

			e3.add(1);
			e3.add(2);
			e3.add(6);
			e3.add(5);
			subElements.add(e3);

			e4.add(2);
			e4.add(3);
			e4.add(7);
			e4.add(6);
			subElements.add(e4);

			break;
		case 13:

			e1.add(8);
			e1.add(7);
			e1.add(3);
			e1.add(4);
			subElements.add(e1);

			e2.add(2);
			e2.add(1);
			e2.add(4);
			e2.add(3);
			subElements.add(e2);

			e3.add(6);
			e3.add(2);
			e3.add(3);
			e3.add(7);
			subElements.add(e3);

			e4.add(5);
			e4.add(8);
			e4.add(4);
			e4.add(1);
			subElements.add(e4);

			break;
		case 14:

			e1.add(7);
			e1.add(3);
			e1.add(4);
			e1.add(8);
			subElements.add(e1);

			e2.add(5);
			e2.add(8);
			e2.add(4);
			e2.add(1);
			subElements.add(e2);

			e3.add(6);
			e3.add(5);
			e3.add(1);
			e3.add(2);
			subElements.add(e3);

			e4.add(3);
			e4.add(2);
			e4.add(1);
			e4.add(4);
			subElements.add(e4);

			break;
		case 15:

			e1.add(6);
			e1.add(5);
			e1.add(1);
			e1.add(2);
			subElements.add(e1);

			e2.add(7);
			e2.add(6);
			e2.add(2);
			e2.add(3);
			subElements.add(e2);

			e3.add(4);
			e3.add(3);
			e3.add(2);
			e3.add(1);
			subElements.add(e3);			

			e4.add(8);
			e4.add(4);
			e4.add(1);
			e4.add(5);
			subElements.add(e4);

			break;
		case 16:

			e1.add(1);
			e1.add(4);
			e1.add(3);
			e1.add(2);
			subElements.add(e1);

			e2.add(5);
			e2.add(1);
			e2.add(2);
			e2.add(6);
			subElements.add(e2);

			e3.add(7);
			e3.add(6);
			e3.add(2);
			e3.add(3);
			subElements.add(e3);

			e4.add(8);
			e4.add(7);
			e4.add(3);
			e4.add(4);
			subElements.add(e4);

			break;
		case 17:

			e1.add(6);
			e1.add(2);
			e1.add(3);
			e1.add(7);
			subElements.add(e1);

			e2.add(5);
			e2.add(6);
			e2.add(7);
			e2.add(8);
			subElements.add(e2);

			e3.add(4);
			e3.add(8);
			e3.add(7);
			e3.add(3);
			subElements.add(e3);

			e4.add(1);
			e4.add(4);
			e4.add(3);
			e4.add(2);
			subElements.add(e4);

			break;
		case 18:

			e1.add(7);
			e1.add(3);
			e1.add(4);
			e1.add(8);
			subElements.add(e1);

			e2.add(6);
			e2.add(7);
			e2.add(8);
			e2.add(5);
			subElements.add(e2);

			e3.add(1);
			e3.add(5);
			e3.add(8);
			e3.add(4);
			subElements.add(e3);

			e4.add(2);
			e4.add(1);
			e4.add(4);
			e4.add(3);
			subElements.add(e4);

			break;
		case 19:

			e1.add(8);
			e1.add(4);
			e1.add(1);
			e1.add(5);
			subElements.add(e1);

			e2.add(7);
			e2.add(8);
			e2.add(5);
			e2.add(6);
			subElements.add(e2);

			e3.add(2);
			e3.add(6);
			e3.add(5);
			e3.add(1);
			subElements.add(e3);

			e4.add(3);
			e4.add(2);
			e4.add(1);
			e4.add(4);
			subElements.add(e4);

			break;
		case 20:

			e1.add(5);
			e1.add(1);
			e1.add(2);
			e1.add(6);
			subElements.add(e1);

			e2.add(8);
			e2.add(5);
			e2.add(6);
			e2.add(7);
			subElements.add(e2);

			e3.add(3);
			e3.add(7);
			e3.add(6);
			e3.add(2);
			subElements.add(e3);

			e4.add(4);
			e4.add(3);
			e4.add(2);
			e4.add(1);
			subElements.add(e4);

			break;
		default:
			throw new UnsupportedOperationException("Operation not supported");
		}

		return subElements;
		
	}
	
	/** {@inheritDoc} */
	public Shape getBoundaryShape() {
		return new BQ8();
	}
	
	/** {@inheritDoc} */
	public  ArrayList<ArrayList<Integer>> getBoundariesNodesNumbers() {
		
		ArrayList<ArrayList<Integer>> eBoundary = new ArrayList<ArrayList<Integer>>();
		
		ArrayList<Integer> boundary1 = new ArrayList<Integer>();
		boundary1.add(1);
		boundary1.add(2);
		boundary1.add(6);
		boundary1.add(5);
		boundary1.add(9);
		boundary1.add(18);
		boundary1.add(13);
		boundary1.add(17);
		eBoundary.add(boundary1);
		
		ArrayList<Integer> boundary2 = new ArrayList<Integer>();
		boundary2.add(2);
		boundary2.add(3);
		boundary2.add(7);
		boundary2.add(6);
		boundary2.add(10);
		boundary2.add(19);
		boundary2.add(14);
		boundary2.add(18);
		eBoundary.add(boundary2);
		
		ArrayList<Integer> boundary3 = new ArrayList<Integer>();
		boundary3.add(3);
		boundary3.add(4);
		boundary3.add(8);
		boundary3.add(7);
		boundary3.add(11);
		boundary3.add(20);
		boundary3.add(15);
		boundary3.add(19);
		eBoundary.add(boundary3);
		
		ArrayList<Integer> boundary4 = new ArrayList<Integer>();
		boundary4.add(4);
		boundary4.add(1);
		boundary4.add(5);
		boundary4.add(8);
		boundary4.add(12);
		boundary4.add(17);
		boundary4.add(16);
		boundary4.add(20);
		eBoundary.add(boundary4);
		
		ArrayList<Integer> boundary5 = new ArrayList<Integer>();
		boundary5.add(1);
		boundary5.add(4);
		boundary5.add(3);
		boundary5.add(2);
		boundary5.add(12);
		boundary5.add(11);
		boundary5.add(10);
		boundary5.add(9);
		eBoundary.add(boundary5);
		
		ArrayList<Integer> boundary6 = new ArrayList<Integer>();
		boundary6.add(5);
		boundary6.add(6);
		boundary6.add(7);
		boundary6.add(8);
		boundary6.add(13);
		boundary6.add(14);
		boundary6.add(15);
		boundary6.add(16);
		eBoundary.add(boundary6);
		
		return eBoundary;
		
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA1(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA2(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA3(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA4(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA5(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfA6(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL1(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL2(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL3(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL4(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL5(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL6(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL7(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL8(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL9(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL10(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL11(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected ArrayList<ElementNode> getNodesOfL12(
			ArrayList<ElementNode> incidence) {
		// TODO Auto-generated method stub
		return null;
	}

}
