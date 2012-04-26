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

/**
 * A class representing a shape function for the H20type2 hexahedral element.
 * @author Filipe Emanuel
 * @since April 2012
 */
public class H20type2 extends NCSHexahedral implements Serializable  {

	private static final long serialVersionUID = 1L;
	
	private H20 h20 = new H20();

	/** {@inheritDoc} */
	@Override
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
	@Override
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
		
		dl.setElement(1, 0, temp.getElement(0, 0));
		dl.setElement(1, 1, temp.getElement(0, 2));
		dl.setElement(1, 2, temp.getElement(0, 4));
		dl.setElement(1, 3, temp.getElement(0, 6));
		dl.setElement(1, 4, temp.getElement(0, 12));
		dl.setElement(1, 5, temp.getElement(0, 14));
		dl.setElement(1, 6, temp.getElement(0, 16));
		dl.setElement(1, 7, temp.getElement(0, 18));
		dl.setElement(1, 8, temp.getElement(0, 1));
		dl.setElement(1, 9, temp.getElement(0, 3));
		dl.setElement(1, 10, temp.getElement(0, 5));
		dl.setElement(1, 11, temp.getElement(0, 7));
		dl.setElement(1, 12, temp.getElement(0, 13));
		dl.setElement(1, 13, temp.getElement(0, 15));
		dl.setElement(1, 14, temp.getElement(0, 17));
		dl.setElement(1, 15, temp.getElement(0, 19));
		dl.setElement(1, 16, temp.getElement(0, 8));
		dl.setElement(1, 17, temp.getElement(0, 9));
		dl.setElement(1, 18, temp.getElement(0, 10));
		dl.setElement(1, 19, temp.getElement(0, 11));		
		
		dl.setElement(2, 0, temp.getElement(0, 0));
		dl.setElement(2, 1, temp.getElement(0, 2));
		dl.setElement(2, 2, temp.getElement(0, 4));
		dl.setElement(2, 3, temp.getElement(0, 6));
		dl.setElement(2, 4, temp.getElement(0, 12));
		dl.setElement(2, 5, temp.getElement(0, 14));
		dl.setElement(2, 6, temp.getElement(0, 16));
		dl.setElement(2, 7, temp.getElement(0, 18));
		dl.setElement(2, 8, temp.getElement(0, 1));
		dl.setElement(2, 9, temp.getElement(0, 3));
		dl.setElement(2, 10, temp.getElement(0, 5));
		dl.setElement(2, 11, temp.getElement(0, 7));
		dl.setElement(2, 12, temp.getElement(0, 13));
		dl.setElement(2, 13, temp.getElement(0, 15));
		dl.setElement(2, 14, temp.getElement(0, 17));
		dl.setElement(2, 15, temp.getElement(0, 19));
		dl.setElement(2, 16, temp.getElement(0, 8));
		dl.setElement(2, 17, temp.getElement(0, 9));
		dl.setElement(2, 18, temp.getElement(0, 10));
		dl.setElement(2, 19, temp.getElement(0, 11));		

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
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
		
		natCoords.setElement(1, 0, temp.getElement(0, 0));
		natCoords.setElement(1, 1, temp.getElement(0, 2));
		natCoords.setElement(1, 2, temp.getElement(0, 4));
		natCoords.setElement(1, 3, temp.getElement(0, 6));
		natCoords.setElement(1, 4, temp.getElement(0, 12));
		natCoords.setElement(1, 5, temp.getElement(0, 14));
		natCoords.setElement(1, 6, temp.getElement(0, 16));
		natCoords.setElement(1, 7, temp.getElement(0, 18));
		natCoords.setElement(1, 8, temp.getElement(0, 1));
		natCoords.setElement(1, 9, temp.getElement(0, 3));
		natCoords.setElement(1, 10, temp.getElement(0, 5));
		natCoords.setElement(1, 11, temp.getElement(0, 7));
		natCoords.setElement(1, 12, temp.getElement(0, 13));
		natCoords.setElement(1, 13, temp.getElement(0, 15));
		natCoords.setElement(1, 14, temp.getElement(0, 17));
		natCoords.setElement(1, 15, temp.getElement(0, 19));
		natCoords.setElement(1, 16, temp.getElement(0, 8));
		natCoords.setElement(1, 17, temp.getElement(0, 9));
		natCoords.setElement(1, 18, temp.getElement(0, 10));
		natCoords.setElement(1, 19, temp.getElement(0, 11));		
		
		natCoords.setElement(2, 0, temp.getElement(0, 0));
		natCoords.setElement(2, 1, temp.getElement(0, 2));
		natCoords.setElement(2, 2, temp.getElement(0, 4));
		natCoords.setElement(2, 3, temp.getElement(0, 6));
		natCoords.setElement(2, 4, temp.getElement(0, 12));
		natCoords.setElement(2, 5, temp.getElement(0, 14));
		natCoords.setElement(2, 6, temp.getElement(0, 16));
		natCoords.setElement(2, 7, temp.getElement(0, 18));
		natCoords.setElement(2, 8, temp.getElement(0, 1));
		natCoords.setElement(2, 9, temp.getElement(0, 3));
		natCoords.setElement(2, 10, temp.getElement(0, 5));
		natCoords.setElement(2, 11, temp.getElement(0, 7));
		natCoords.setElement(2, 12, temp.getElement(0, 13));
		natCoords.setElement(2, 13, temp.getElement(0, 15));
		natCoords.setElement(2, 14, temp.getElement(0, 17));
		natCoords.setElement(2, 15, temp.getElement(0, 19));
		natCoords.setElement(2, 16, temp.getElement(0, 8));
		natCoords.setElement(2, 17, temp.getElement(0, 9));
		natCoords.setElement(2, 18, temp.getElement(0, 10));
		natCoords.setElement(2, 19, temp.getElement(0, 11));		

		return (natCoords);
		
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "H20type2";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L3type2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q8type2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new H20type2();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 3;
	}
	
	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {3, 3, 3};
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 20;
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
