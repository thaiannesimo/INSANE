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

import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a bidimensional quadrilateral parametric BEM Cell with 4 nodes.
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro
 * @since October 2011
 */

public class BemAuxiliaryForShape2D8Nodes {

	/** Get the subelements for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the subelements. */	
	public static ArrayList<BemSubCell> getSubCells(BemNode cp, BemElement be) {

		ArrayList<BemSubCell> rSubCells = new ArrayList<BemSubCell>(2);

		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes3 = new ArrayList<int[]>(3);

		int[] n0 = {0, -1, -1};
		int[] n1 = {1, 1, -1};
		int[] n2 = {2, 1, 1};
		int[] n3 = {3, -1, 1};
		int[] n4 = {3, 0, -1};
		int[] n5 = {3, 1, 0};
		int[] n6 = {3, 0, 1};
		int[] n7 = {3, -1, 0};
		
		int iNodeLocId = be.whichNode(cp);

		switch (iNodeLocId) {
		case 0:			

			vSubCellNodes1.add(0, n1);
			vSubCellNodes1.add(1, n2);
			vSubCellNodes1.add(2, n0);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));


			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n0);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));			

			break;
		case 1:

			vSubCellNodes1.add(0, n2);
			vSubCellNodes1.add(1, n3);
			vSubCellNodes1.add(2, n1);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n1);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));

			break;
		case 2:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n2);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n3);
			vSubCellNodes2.add(1, n0);
			vSubCellNodes2.add(2, n2);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));

			break;
		case 3:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n3);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n3);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));

			break;
		case 4:

			vSubCellNodes1.add(0, n3);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n4);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n4);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n2);
			vSubCellNodes3.add(1, n3);
			vSubCellNodes3.add(2, n4);

			rSubCells.add(new BemSubCell2D(vSubCellNodes3));

			break;
		case 5:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n5);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n5);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n3);
			vSubCellNodes3.add(1, n0);
			vSubCellNodes3.add(2, n5);

			rSubCells.add(new BemSubCell2D(vSubCellNodes3));

			break;
		case 6:

			vSubCellNodes1.add(0, n3);
			vSubCellNodes1.add(1, n0);
			vSubCellNodes1.add(2, n6);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n1);
			vSubCellNodes2.add(1, n2);
			vSubCellNodes2.add(2, n6);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n0);
			vSubCellNodes3.add(1, n1);
			vSubCellNodes3.add(2, n6);

			rSubCells.add(new BemSubCell2D(vSubCellNodes3));

			break;
		case 7:

			vSubCellNodes1.add(0, n0);
			vSubCellNodes1.add(1, n1);
			vSubCellNodes1.add(2, n7);

			rSubCells.add(new BemSubCell2D(vSubCellNodes1));

			vSubCellNodes2.add(0, n2);
			vSubCellNodes2.add(1, n3);
			vSubCellNodes2.add(2, n7);

			rSubCells.add(new BemSubCell2D(vSubCellNodes2));
			
			vSubCellNodes3.add(0, n1);
			vSubCellNodes3.add(1, n2);
			vSubCellNodes3.add(2, n7);

			rSubCells.add(new BemSubCell2D(vSubCellNodes3));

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


	/** Get the element/cell's outer boundaries for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the element/cell's outer boundaries. */
	public static ArrayList<BemCellOuterBoundary> getOuterBoundaries(BemNode cp, BemElement be) {

		ArrayList<BemCellOuterBoundary> rOuterBoundary = null;

		ArrayList<Integer> vCellNodesNumbers1 = new ArrayList<Integer>(3);
		ArrayList<Integer> vCellNodesNumbers2 = new ArrayList<Integer>(3);
		ArrayList<Integer> vCellNodesNumbers3 = new ArrayList<Integer>(3);

		ArrayList<double[]> mOuterBoundaryNodesCoords1 = new ArrayList<double[]>(3);
		ArrayList<double[]> mOuterBoundaryNodesCoords2 = new ArrayList<double[]>(3);
		ArrayList<double[]> mOuterBoundaryNodesCoords3 = new ArrayList<double[]>(3);
		
		int iNodeLocId = be.whichNode(cp);

		switch (iNodeLocId) {
		case 0:
			
			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(2);

			vCellNodesNumbers1.add(0, 1);
			vCellNodesNumbers1.add(1, 2);
			vCellNodesNumbers1.add(2, 5);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(5).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 2);
			vCellNodesNumbers2.add(1, 3);
			vCellNodesNumbers2.add(2, 6);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(6).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));

			break;
		case 1:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(2);

			vCellNodesNumbers1.add(0, 2);
			vCellNodesNumbers1.add(1, 3);
			vCellNodesNumbers1.add(2, 6);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(6).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 3);
			vCellNodesNumbers2.add(1, 0);
			vCellNodesNumbers2.add(2, 7);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(7).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));
			
			break;
		case 2:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(2);

			vCellNodesNumbers1.add(0, 3);
			vCellNodesNumbers1.add(1, 0);
			vCellNodesNumbers1.add(2, 7);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(7).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 0);
			vCellNodesNumbers2.add(1, 1);
			vCellNodesNumbers2.add(2, 4);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(4).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));

			break;
		case 3:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(2);

			vCellNodesNumbers1.add(0, 0);
			vCellNodesNumbers1.add(1, 1);
			vCellNodesNumbers1.add(2, 4);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(4).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 1);
			vCellNodesNumbers2.add(1, 2);
			vCellNodesNumbers2.add(2, 5);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(5).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));

			break;
		case 4:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(3);

			vCellNodesNumbers1.add(0, 1);
			vCellNodesNumbers1.add(1, 2);
			vCellNodesNumbers1.add(2, 5);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(5).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 2);
			vCellNodesNumbers2.add(1, 3);
			vCellNodesNumbers2.add(2, 6);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(6).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));
			
			vCellNodesNumbers3.add(0, 3);
			vCellNodesNumbers3.add(1, 0);
			vCellNodesNumbers3.add(2, 7);
			mOuterBoundaryNodesCoords3.add(0, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords3.add(1, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords3.add(2, be.getNode(7).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers3, mOuterBoundaryNodesCoords3));

			break;
		case 5:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(3);

			vCellNodesNumbers1.add(0, 2);
			vCellNodesNumbers1.add(1, 3);
			vCellNodesNumbers1.add(2, 6);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(6).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 3);
			vCellNodesNumbers2.add(1, 0);
			vCellNodesNumbers2.add(2, 7);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(7).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));
			
			vCellNodesNumbers3.add(0, 0);
			vCellNodesNumbers3.add(1, 1);
			vCellNodesNumbers3.add(2, 4);
			mOuterBoundaryNodesCoords3.add(0, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords3.add(1, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords3.add(2, be.getNode(4).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers3, mOuterBoundaryNodesCoords3));

			break;
		case 6:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(3);

			vCellNodesNumbers1.add(0, 3);
			vCellNodesNumbers1.add(1, 0);
			vCellNodesNumbers1.add(2, 7);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(7).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 0);
			vCellNodesNumbers2.add(1, 1);
			vCellNodesNumbers2.add(2, 4);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(4).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));
			
			vCellNodesNumbers3.add(0, 1);
			vCellNodesNumbers3.add(1, 2);
			vCellNodesNumbers3.add(2, 5);
			mOuterBoundaryNodesCoords3.add(0, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords3.add(1, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords3.add(2, be.getNode(5).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers3, mOuterBoundaryNodesCoords3));

			break;
		case 7:

			rOuterBoundary = new ArrayList<BemCellOuterBoundary>(3);

			vCellNodesNumbers1.add(0, 0);
			vCellNodesNumbers1.add(1, 1);
			vCellNodesNumbers1.add(2, 4);
			mOuterBoundaryNodesCoords1.add(0, be.getNode(0).getCoords());
			mOuterBoundaryNodesCoords1.add(1, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords1.add(2, be.getNode(4).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));

			vCellNodesNumbers2.add(0, 1);
			vCellNodesNumbers2.add(1, 2);
			vCellNodesNumbers2.add(2, 5);
			mOuterBoundaryNodesCoords2.add(0, be.getNode(1).getCoords());
			mOuterBoundaryNodesCoords2.add(1, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords2.add(2, be.getNode(5).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));
			
			vCellNodesNumbers3.add(0, 2);
			vCellNodesNumbers3.add(1, 3);
			vCellNodesNumbers3.add(2, 6);
			mOuterBoundaryNodesCoords3.add(0, be.getNode(2).getCoords());
			mOuterBoundaryNodesCoords3.add(1, be.getNode(3).getCoords());
			mOuterBoundaryNodesCoords3.add(2, be.getNode(6).getCoords());

			rOuterBoundary.add(new BemCellOuterBoundary2D3Nodes(vCellNodesNumbers3, mOuterBoundaryNodesCoords3));

			break;
		default:
			break;
		}

		return rOuterBoundary;
	}



}
