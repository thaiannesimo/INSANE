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
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundaryL3Type2;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement2D;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a shape function for quadrilateral element Q8type2.
 * @author Filipe Emanuel, Roque Pitangueira
 * @since August 2011
 */
public class Q8type2 extends NCSQuadrilateral implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private Q8 q8 = new Q8();

	/** {@inheritDoc} */
	@Override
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
	@Override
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
	@Override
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
	@Override
	public String getType() {
		return "Q8type2";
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
		return new Q8type2();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {3, 3};
		return a;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 8;
	}
	
	/** {@inheritDoc} */
	public ArrayList<BemAuxiliarySubElement> getSubElements(Node n, Element e) {

		ArrayList<BemAuxiliarySubElement> rSubCells = new ArrayList<BemAuxiliarySubElement>();

		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes3 = new ArrayList<int[]>(3);

		int[] n0 = {0, -1, -1};
		int[] n1 = {1, 1, -1};
		int[] n2 = {2, 1, 1};
		int[] n3 = {3, -1, 1};
		int[] n4 = {4, 0, -1};
		int[] n5 = {5, 1, 0};
		int[] n6 = {6, 0, 1};
		int[] n7 = {7, -1, 0};
		
		int iNodeLocId = e.whichNode(n);

		switch (iNodeLocId) {
		case 0:			

			vSubCellNodes1.add(0, n1);
			vSubCellNodes1.add(1, n2);
			vSubCellNodes1.add(2, n0);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));


			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n0);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));			

			break;
		case 1:

			vSubCellNodes1.add(0, n2);
			vSubCellNodes1.add(1, n3);
			vSubCellNodes1.add(2, n1);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n1);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));

			break;
		case 2:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n2);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n2);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));

			break;
		case 3:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n3);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n3);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));

			break;
		case 4:

			vSubCellNodes1.add(0, n3);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n4);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n4);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n2);
			vSubCellNodes3.add(1, n3);
			vSubCellNodes3.add(2, n4);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes3));

			break;
		case 5:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n5);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n5);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n0);
			vSubCellNodes3.add(2, n5);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes3));

			break;
		case 6:

			vSubCellNodes1.add(0, n3);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n6);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n6);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n0);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n6);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes3));

			break;
		case 7:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n7);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n7);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n2);
			vSubCellNodes3.add(2, n7);

			rSubCells.add(new BemAuxiliarySubElement2D(vSubCellNodes3));

			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rSubCells;
	}

	/** {@inheritDoc} */
	public IVector getSInterpolation(double[] rIntrCoords) {

		IVector vShapeFunctionsS = new IVector(8);

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];

		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vShapeFunctionsS.setElement(4, 0.50 * dPxs * dMxs * dMet);
		vShapeFunctionsS.setElement(5, 0.50 * dPet * dMet * dPxs);
		vShapeFunctionsS.setElement(6, 0.50 * dPxs * dMxs * dPet);
		vShapeFunctionsS.setElement(7, 0.50 * dPet * dMet * dMxs);

		vShapeFunctionsS.setElement(0, (0.25 * dMxs * dMet) - 0.5 * (vShapeFunctionsS.getElement(4) + vShapeFunctionsS.getElement(7)));
		vShapeFunctionsS.setElement(1, (0.25 * dPxs * dMet) - 0.5 * (vShapeFunctionsS.getElement(4) + vShapeFunctionsS.getElement(5)));
		vShapeFunctionsS.setElement(2, (0.25 * dPxs * dPet) - 0.5 * (vShapeFunctionsS.getElement(5) + vShapeFunctionsS.getElement(6)));
		vShapeFunctionsS.setElement(3, (0.25 * dMxs * dPet) - 0.5 * (vShapeFunctionsS.getElement(6) + vShapeFunctionsS.getElement(7)));

		return vShapeFunctionsS;
	}

	/** {@inheritDoc} */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(Node n, Element e) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();
		
		int iNodeLocId = e.whichNode(n);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(6).getCoords()))));
			break;
		case 1:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 2:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(4).getCoords()))));
			break;
		case 3:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(5).getCoords()))));
			break;
		case 4:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 5:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(4).getCoords()))));
			break;
		case 6:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(5).getCoords()))));
			break;
		case 7:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL3Type2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(6).getCoords()))));
			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rOuterBoundary;
	}

	
}
