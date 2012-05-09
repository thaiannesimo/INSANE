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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.ArrayList;
import java.util.Arrays;

import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a BEM SubCell and OuterBoundary creator for elements with H8 shape.
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BemAuxiliaryForShape3D8Nodes {

	/** Get the subelements for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the subelements. */	
	public static ArrayList<BemAuxiliarySubElement> getSubCells(BemNode cp, BemElement be) {

		ArrayList<BemAuxiliarySubElement> rSubCells = new ArrayList<BemAuxiliarySubElement>();

		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>();
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>();
		ArrayList<int[]> vSubCellNodes3 = new ArrayList<int[]>();

		int[] n0 = {0, -1, -1, -1};
		int[] n1 = {1,  1, -1, -1};
		int[] n2 = {2,  1,  1, -1};
		int[] n3 = {3, -1,  1, -1};
		int[] n4 = {4, -1, -1,  1};
		int[] n5 = {5,  1, -1,  1};
		int[] n6 = {6,  1,  1,  1};
		int[] n7 = {7, -1,  1,  1};

		int iNodeLocId = be.whichNode(cp);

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
		default:
			break;
		}

		return rSubCells;
	}


	/** Get the values of the S shape functions for given intrinsic coordinates.
	 * @param rIntrCoords The given intrinsic coordinates.
	 * @return The S shape functions values. */
	public static IVector getSInterpolation(double[] rIntrCoords) {

		IVector vShapeFunctionsS = new IVector(8);

		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];
		double dZet = rIntrCoords[2];

		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPze = 1. + dZet;
		double dMze = 1. - dZet;

		vShapeFunctionsS.setElement(0, 0.125 * dMxs * dMet * dMze);
		vShapeFunctionsS.setElement(1, 0.125 * dPxs * dMet * dMze);
		vShapeFunctionsS.setElement(2, 0.125 * dPxs * dPet * dMze);
		vShapeFunctionsS.setElement(3, 0.125 * dMxs * dPet * dMze);
		vShapeFunctionsS.setElement(4, 0.125 * dMxs * dMet * dPze);
		vShapeFunctionsS.setElement(5, 0.125 * dPxs * dMet * dPze);
		vShapeFunctionsS.setElement(6, 0.125 * dPxs * dPet * dPze);
		vShapeFunctionsS.setElement(7, 0.125 * dMxs * dPet * dPze);

		return vShapeFunctionsS;
	}


	/** Get the element/cell's outer boundaries for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the element/cell's outer boundaries. */
	public static ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(BemNode cp, BemElement be) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();

		int iNodeLocId = be.whichNode(cp);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords()))));
			break;
		case 1:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords()))));
			break;
		case 2:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords()))));
		case 3:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords()))));
			break;
		case 4:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords()))));
			break;
		case 5:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords()))));
			break;
		case 6:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords()))));
			break;
		case 7:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundary3D4Nodes(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords()))));
			break;
		default:
			break;
		}

		return rOuterBoundary;
	}




}
