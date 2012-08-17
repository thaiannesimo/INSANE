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
import java.util.Arrays;

import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundary;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundaryQ8Type2;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement3D;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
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
	
	/** {@inheritDoc} */	
	public ArrayList<BemAuxiliarySubElement> getSubElements(Node n, Element e) {

		ArrayList<BemAuxiliarySubElement> rSubCells = new ArrayList<BemAuxiliarySubElement>();

		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>();
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>();
		ArrayList<int[]> vSubCellNodes3 = new ArrayList<int[]>();
		ArrayList<int[]> vSubCellNodes4 = new ArrayList<int[]>();

		int[] n0 = {0, -1, -1, -1};
		int[] n1 = {1,  1, -1, -1};
		int[] n2 = {2,  1,  1, -1};
		int[] n3 = {3, -1,  1, -1};
		int[] n4 = {4, -1, -1,  1};
		int[] n5 = {5,  1, -1,  1};
		int[] n6 = {6,  1,  1,  1};
		int[] n7 = {7, -1,  1,  1};
		
		int[] n8 = {0,  0, -1, -1};
		int[] n9 = {1,  1,  0, -1};
		int[] n10 = {0,  0,  1, -1};
		int[] n11 = {1, -1,  0, -1};
		
		int[] n12 = {2,  0, -1,  1};
		int[] n13 = {3,  1,  0,  1};
		int[] n14 = {4,  0,  1,  1};
		int[] n15 = {5,  -1, 0,  1};
		
		int[] n16 = {6, -1, -1, 0};
		int[] n17 = {7,  1, -1, 0};
		int[] n18 = {0,  1,  1, 0};
		int[] n19 = {1, -1,  1, 0};
		
		int iNodeLocId = e.whichNode(n);

		switch (iNodeLocId) {
		case 0:			

			vSubCellNodes1.add(0, n4);
			vSubCellNodes1.add(1, n5);
			vSubCellNodes1.add(2, n6);
			vSubCellNodes1.add(3, n7);
			vSubCellNodes1.add(4, n0);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n6);
			vSubCellNodes2.add(3, n5);
			vSubCellNodes2.add(4, n0);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n7);
			vSubCellNodes3.add(2, n6);
			vSubCellNodes3.add(3, n2);
			vSubCellNodes3.add(4, n0);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 1:

			vSubCellNodes1.add(0, n5);
			vSubCellNodes1.add(1, n6);
			vSubCellNodes1.add(2, n7);
			vSubCellNodes1.add(3, n4);
			vSubCellNodes1.add(4, n1);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n0);
			vSubCellNodes2.add(1, n4);
			vSubCellNodes2.add(2, n7);
			vSubCellNodes2.add(3, n3);
			vSubCellNodes2.add(4, n1);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n2);
			vSubCellNodes3.add(1, n3);
			vSubCellNodes3.add(2, n7);
			vSubCellNodes3.add(3, n6);
			vSubCellNodes3.add(4, n1);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 2:

			vSubCellNodes1.add(0, n6);
			vSubCellNodes1.add(1, n7);
			vSubCellNodes1.add(2, n4);
			vSubCellNodes1.add(3, n5);
			vSubCellNodes1.add(4, n2);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n4);
			vSubCellNodes2.add(3, n7);
			vSubCellNodes2.add(4, n2);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n5);
			vSubCellNodes3.add(2, n4);
			vSubCellNodes3.add(3, n0);
			vSubCellNodes3.add(4, n2);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 3:

			vSubCellNodes1.add(0, n7);
			vSubCellNodes1.add(1, n4);
			vSubCellNodes1.add(2, n5);
			vSubCellNodes1.add(3, n6);
			vSubCellNodes1.add(4, n3);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n0);
			vSubCellNodes2.add(1, n1);
			vSubCellNodes2.add(2, n5);
			vSubCellNodes2.add(3, n4);
			vSubCellNodes2.add(4, n3);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n2);
			vSubCellNodes3.add(1, n6);
			vSubCellNodes3.add(2, n5);
			vSubCellNodes3.add(3, n1);
			vSubCellNodes3.add(4, n3);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 4:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n3);
			vSubCellNodes1.add(2, n2);
			vSubCellNodes1.add(3, n1);
			vSubCellNodes1.add(4, n4);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n7);
			vSubCellNodes2.add(1, n6);
			vSubCellNodes2.add(2, n2);
			vSubCellNodes2.add(3, n3);
			vSubCellNodes2.add(4, n4);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n5);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n2);
			vSubCellNodes3.add(3, n6);
			vSubCellNodes3.add(4, n4);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));		

			break;
		case 5:

			vSubCellNodes1.add(0, n6);
			vSubCellNodes1.add(1, n2);
			vSubCellNodes1.add(2, n3);
			vSubCellNodes1.add(3, n7);
			vSubCellNodes1.add(4, n5);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n4);
			vSubCellNodes2.add(1, n7);
			vSubCellNodes2.add(2, n3);
			vSubCellNodes2.add(3, n0);
			vSubCellNodes2.add(4, n5);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n0);
			vSubCellNodes3.add(2, n3);
			vSubCellNodes3.add(3, n2);
			vSubCellNodes3.add(4, n5);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 6:

			vSubCellNodes1.add(0, n2);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n0);
			vSubCellNodes1.add(3, n3);
			vSubCellNodes1.add(4, n6);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n7);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n0);
			vSubCellNodes2.add(3, n4);
			vSubCellNodes2.add(4, n6);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n5);
			vSubCellNodes3.add(1, n4);
			vSubCellNodes3.add(2, n0);
			vSubCellNodes3.add(3, n1);
			vSubCellNodes3.add(4, n6);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 7:

			vSubCellNodes1.add(0, n4);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n1);
			vSubCellNodes1.add(3, n5);
			vSubCellNodes1.add(4, n7);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n6);
			vSubCellNodes2.add(1, n5);
			vSubCellNodes2.add(2, n1);
			vSubCellNodes2.add(3, n2);
			vSubCellNodes2.add(4, n7);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n2);
			vSubCellNodes3.add(2, n1);
			vSubCellNodes3.add(3, n0);
			vSubCellNodes3.add(4, n7);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));	

			break;
		case 8:

			vSubCellNodes1.add(0, n4);
			vSubCellNodes1.add(1, n5);
			vSubCellNodes1.add(2, n6);
			vSubCellNodes1.add(3, n7);
			vSubCellNodes1.add(4, n8);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n7);
			vSubCellNodes2.add(3, n6);
			vSubCellNodes2.add(4, n8);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n2);
			vSubCellNodes3.add(2, n6);
			vSubCellNodes3.add(3, n5);
			vSubCellNodes3.add(4, n8);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n0);
			vSubCellNodes4.add(1, n4);
			vSubCellNodes4.add(2, n7);
			vSubCellNodes4.add(3, n3);
			vSubCellNodes4.add(4, n8);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 9:

			vSubCellNodes1.add(0, n5);
			vSubCellNodes1.add(1, n6);
			vSubCellNodes1.add(2, n7);
			vSubCellNodes1.add(3, n4);
			vSubCellNodes1.add(4, n9);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n4);
			vSubCellNodes2.add(3, n7);
			vSubCellNodes2.add(4, n9);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n5);
			vSubCellNodes3.add(2, n4);
			vSubCellNodes3.add(3, n0);
			vSubCellNodes3.add(4, n9);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n2);
			vSubCellNodes4.add(1, n3);
			vSubCellNodes4.add(2, n7);
			vSubCellNodes4.add(3, n6);
			vSubCellNodes4.add(4, n9);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 10:

			vSubCellNodes1.add(0, n6);
			vSubCellNodes1.add(1, n7);
			vSubCellNodes1.add(2, n4);
			vSubCellNodes1.add(3, n5);
			vSubCellNodes1.add(4, n10);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n6);
			vSubCellNodes2.add(2, n5);
			vSubCellNodes2.add(3, n1);
			vSubCellNodes2.add(4, n10);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n0);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n5);
			vSubCellNodes3.add(3, n4);
			vSubCellNodes3.add(4, n10);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n3);
			vSubCellNodes4.add(1, n0);
			vSubCellNodes4.add(2, n4);
			vSubCellNodes4.add(3, n7);
			vSubCellNodes4.add(4, n10);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 11:

			vSubCellNodes1.add(0, n7);
			vSubCellNodes1.add(1, n4);
			vSubCellNodes1.add(2, n5);
			vSubCellNodes1.add(3, n6);
			vSubCellNodes1.add(4, n11);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n7);
			vSubCellNodes2.add(2, n6);
			vSubCellNodes2.add(3, n2);
			vSubCellNodes2.add(4, n11);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n0);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n5);
			vSubCellNodes3.add(3, n4);
			vSubCellNodes3.add(4, n11);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n1);
			vSubCellNodes4.add(1, n2);
			vSubCellNodes4.add(2, n6);
			vSubCellNodes4.add(3, n5);
			vSubCellNodes4.add(4, n11);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 12:

			vSubCellNodes1.add(0, n7);
			vSubCellNodes1.add(1, n6);
			vSubCellNodes1.add(2, n2);
			vSubCellNodes1.add(3, n3);
			vSubCellNodes1.add(4, n12);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n3);
			vSubCellNodes2.add(3, n2);
			vSubCellNodes2.add(4, n12);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n5);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n2);
			vSubCellNodes3.add(3, n6);
			vSubCellNodes3.add(4, n12);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n4);
			vSubCellNodes4.add(1, n7);
			vSubCellNodes4.add(2, n3);
			vSubCellNodes4.add(3, n0);
			vSubCellNodes4.add(4, n12);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 13:

			vSubCellNodes1.add(0, n6);
			vSubCellNodes1.add(1, n2);
			vSubCellNodes1.add(2, n3);
			vSubCellNodes1.add(3, n7);
			vSubCellNodes1.add(4, n13);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n4);
			vSubCellNodes2.add(1, n7);
			vSubCellNodes2.add(2, n3);
			vSubCellNodes2.add(3, n0);
			vSubCellNodes2.add(4, n13);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n5);
			vSubCellNodes3.add(1, n4);
			vSubCellNodes3.add(2, n0);
			vSubCellNodes3.add(3, n1);
			vSubCellNodes3.add(4, n13);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n2);
			vSubCellNodes4.add(1, n1);
			vSubCellNodes4.add(2, n0);
			vSubCellNodes4.add(3, n3);
			vSubCellNodes4.add(4, n13);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 14:

			vSubCellNodes1.add(0, n5);
			vSubCellNodes1.add(1, n4);
			vSubCellNodes1.add(2, n0);
			vSubCellNodes1.add(3, n1);
			vSubCellNodes1.add(4, n14);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n6);
			vSubCellNodes2.add(1, n5);
			vSubCellNodes2.add(2, n1);
			vSubCellNodes2.add(3, n2);
			vSubCellNodes2.add(4, n14);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n2);
			vSubCellNodes3.add(2, n1);
			vSubCellNodes3.add(3, n0);
			vSubCellNodes3.add(4, n14);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n7);
			vSubCellNodes4.add(1, n3);
			vSubCellNodes4.add(2, n0);
			vSubCellNodes4.add(3, n4);
			vSubCellNodes4.add(4, n14);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 15:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n3);
			vSubCellNodes1.add(2, n2);
			vSubCellNodes1.add(3, n1);
			vSubCellNodes1.add(4, n15);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n4);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n1);
			vSubCellNodes2.add(3, n5);
			vSubCellNodes2.add(4, n15);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n6);
			vSubCellNodes3.add(1, n5);
			vSubCellNodes3.add(2, n1);
			vSubCellNodes3.add(3, n2);
			vSubCellNodes3.add(4, n15);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n7);
			vSubCellNodes4.add(1, n6);
			vSubCellNodes4.add(2, n2);
			vSubCellNodes4.add(3, n3);
			vSubCellNodes4.add(4, n15);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 16:

			vSubCellNodes1.add(0, n5);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n2);
			vSubCellNodes1.add(3, n6);
			vSubCellNodes1.add(4, n16);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n4);
			vSubCellNodes2.add(1, n5);
			vSubCellNodes2.add(2, n6);
			vSubCellNodes2.add(3, n7);
			vSubCellNodes2.add(4, n16);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n7);
			vSubCellNodes3.add(2, n6);
			vSubCellNodes3.add(3, n2);
			vSubCellNodes3.add(4, n16);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n0);
			vSubCellNodes4.add(1, n3);
			vSubCellNodes4.add(2, n2);
			vSubCellNodes4.add(3, n1);
			vSubCellNodes4.add(4, n16);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 17:

			vSubCellNodes1.add(0, n6);
			vSubCellNodes1.add(1, n2);
			vSubCellNodes1.add(2, n3);
			vSubCellNodes1.add(3, n7);
			vSubCellNodes1.add(4, n17);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n5);
			vSubCellNodes2.add(1, n6);
			vSubCellNodes2.add(2, n7);
			vSubCellNodes2.add(3, n4);
			vSubCellNodes2.add(4, n17);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n0);
			vSubCellNodes3.add(1, n4);
			vSubCellNodes3.add(2, n7);
			vSubCellNodes3.add(3, n3);
			vSubCellNodes3.add(4, n17);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n1);
			vSubCellNodes4.add(1, n0);
			vSubCellNodes4.add(2, n3);
			vSubCellNodes4.add(3, n2);
			vSubCellNodes4.add(4, n17);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 18:

			vSubCellNodes1.add(0, n7);
			vSubCellNodes1.add(1, n3);
			vSubCellNodes1.add(2, n0);
			vSubCellNodes1.add(3, n4);
			vSubCellNodes1.add(4, n18);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n6);
			vSubCellNodes2.add(1, n7);
			vSubCellNodes2.add(2, n4);
			vSubCellNodes2.add(3, n5);
			vSubCellNodes2.add(4, n18);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n5);
			vSubCellNodes3.add(2, n4);
			vSubCellNodes3.add(3, n0);
			vSubCellNodes3.add(4, n18);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n2);
			vSubCellNodes4.add(1, n1);
			vSubCellNodes4.add(2, n0);
			vSubCellNodes4.add(3, n3);
			vSubCellNodes4.add(4, n18);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		case 19:

			vSubCellNodes1.add(0, n4);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n1);
			vSubCellNodes1.add(3, n5);
			vSubCellNodes1.add(4, n19);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes1));

			vSubCellNodes2.add(0, n7);
			vSubCellNodes2.add(1, n4);
			vSubCellNodes2.add(2, n5);
			vSubCellNodes2.add(3, n6);
			vSubCellNodes2.add(4, n19);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n2);
			vSubCellNodes3.add(1, n6);
			vSubCellNodes3.add(2, n5);
			vSubCellNodes3.add(3, n1);
			vSubCellNodes3.add(4, n19);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes3));
			
			vSubCellNodes4.add(0, n3);
			vSubCellNodes4.add(1, n2);
			vSubCellNodes4.add(2, n1);
			vSubCellNodes4.add(3, n0);
			vSubCellNodes4.add(4, n19);

			rSubCells.add(new BemAuxiliarySubElement3D(vSubCellNodes4));

			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rSubCells;
	}

	/** {@inheritDoc} */
	public IVector getSInterpolation(double[] rIntrCoords) {

		IVector vShapeFunctionsS = new IVector(20);

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];
		double dZet = rIntrCoords[2];

		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		vShapeFunctionsS.setElement(0, 0.125 * dMxs * dMet * dMze * (-dXsi - dEta - dZet - 2.0));
		vShapeFunctionsS.setElement(1, 0.125 * dPxs * dMet * dMze * (dXsi - dEta - dZet - 2.0));
		vShapeFunctionsS.setElement(2, 0.125 * dPxs * dPet * dMze * (dXsi + dEta - dZet - 2.0));
		vShapeFunctionsS.setElement(3, 0.125 * dMxs * dPet * dMze * (-dXsi + dEta - dZet - 2.0));		
		vShapeFunctionsS.setElement(4, 0.125 * dMxs * dMet * dPze * (-dXsi - dEta + dZet - 2.0));
		vShapeFunctionsS.setElement(5, 0.125 * dPxs * dMet * dPze * (dXsi - dEta + dZet - 2.0));
		vShapeFunctionsS.setElement(6, 0.125 * dPxs * dPet * dPze * (dXsi + dEta + dZet - 2.0));
		vShapeFunctionsS.setElement(7, 0.125 * dMxs * dPet * dPze * (-dXsi + dEta + dZet - 2.0));
		
		vShapeFunctionsS.setElement(8, 0.25 * dMet * dMze * dMxs * dPxs);
		vShapeFunctionsS.setElement(9, 0.25 * dPxs * dMze * dMet * dPet);
		vShapeFunctionsS.setElement(10, 0.25 * dPet * dMze * dMxs * dPxs);
		vShapeFunctionsS.setElement(11, 0.25 * dMxs * dMze * dMet * dPet);
		vShapeFunctionsS.setElement(12, 0.25 * dMet * dPze * dMxs * dPxs);
		vShapeFunctionsS.setElement(13, 0.25 * dPxs * dPze * dMet * dPet);
		vShapeFunctionsS.setElement(14, 0.25 * dPet * dPze * dMxs * dPxs);		
		vShapeFunctionsS.setElement(15, 0.25 * dMxs * dPze * dMet * dPet);
		
		vShapeFunctionsS.setElement(16, 0.25 * dMxs * dMet * dMze * dPze);
		vShapeFunctionsS.setElement(17, 0.25 * dPxs * dMet * dMze * dPze);
		vShapeFunctionsS.setElement(18, 0.25 * dPxs * dPet * dMze * dPze);
		vShapeFunctionsS.setElement(19, 0.25 * dMxs * dPet * dMze * dPze);

		return vShapeFunctionsS;
		
	}

	/** {@inheritDoc} */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(Node n, Element e) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();

		int iNodeLocId = e.whichNode(n);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			break;
		case 1:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			break;
		case 2:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			break;			
		case 3:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));	
			break;
		case 4:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));
			break;
		case 5:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));
			//0, 3, 2, 1, 11, 10, 9, 8
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			break;
		case 6:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			break;
		case 7:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));	
			break;
		case 8:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			break;
		case 9:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));			
			break;
		case 10:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));			
			break;
		case 11:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));			
			break;
		case 12:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 13:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 14:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 15:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 16:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 17:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(19).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 18:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(16).getCoords(),
					e.getNode(15).getCoords(),
					e.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		case 19:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(18).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(13).getCoords(),
					e.getNode(14).getCoords(),
					e.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(8).getCoords(),
					e.getNode(17).getCoords(),
					e.getNode(12).getCoords(),
					e.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(11).getCoords(),
					e.getNode(10).getCoords(),
					e.getNode(9).getCoords(),
					e.getNode(8).getCoords()))));			
			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rOuterBoundary;
	}

	
}
