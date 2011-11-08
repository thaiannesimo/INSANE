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

public class BemCell2D4Nodes extends BemCell {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public ArrayList<BemSubCell> getSubCells(BemNode cp) {

		ArrayList<BemSubCell> rSubCells = new ArrayList<BemSubCell>(2);
		
		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>(3);
				
		int[] n0 = {0, -1, -1};
		int[] n1 = {1, 1, -1};
		int[] n2 = {2, 1, 1};
		int[] n3 = {3, -1, 1};

		int iNodeLocId = this.whichNode(cp);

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
		default:
			break;
		}

		return rSubCells;
	}

	
	/** {@inheritDoc} */
	public IVector getSInterpolation(double[] rIntrCoords) {

		IVector vShapeFunctionsS = new IVector(4);
		
		double dXsi = rIntrCoords[0];
		double dEta = rIntrCoords[1];
		
		double dPet = 1. + dEta;
		double dMet = 1. - dEta;
		double dPxs = 1. + dXsi;
		double dMxs = 1. - dXsi;

		vShapeFunctionsS.setElement(0, 0.25 * dMxs * dMet);
		vShapeFunctionsS.setElement(1, 0.25 * dPxs * dMet);
		vShapeFunctionsS.setElement(2, 0.25 * dPxs * dPet);
		vShapeFunctionsS.setElement(3, 0.25 * dMxs * dPet);
		
		return vShapeFunctionsS;
	}
	
	
	/** {@inheritDoc} */
	public ArrayList<BemCellOuterBoundary> getOuterBoundaries(BemNode cp) {

		ArrayList<BemCellOuterBoundary> rOuterBoundary = new ArrayList<BemCellOuterBoundary>(2);
		
		ArrayList<Integer> vCellNodesNumbers1 = new ArrayList<Integer>(2);
		ArrayList<Integer> vCellNodesNumbers2 = new ArrayList<Integer>(2);
		
		ArrayList<double[]> mOuterBoundaryNodesCoords1 = new ArrayList<double[]>(2);
		ArrayList<double[]> mOuterBoundaryNodesCoords2 = new ArrayList<double[]>(2);		

		int iNodeLocId = this.whichNode(cp);

		switch (iNodeLocId) {
		case 0:
			
			vCellNodesNumbers1.add(0, 1);
			vCellNodesNumbers1.add(1, 2);
			mOuterBoundaryNodesCoords1.add(0, this.getNode(1).getCoords());
			mOuterBoundaryNodesCoords1.add(1, this.getNode(2).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));
			
			vCellNodesNumbers2.add(0, 2);
			vCellNodesNumbers2.add(1, 3);
			mOuterBoundaryNodesCoords2.add(0, this.getNode(2).getCoords());
			mOuterBoundaryNodesCoords2.add(1, this.getNode(3).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));		

			break;
		case 1:
			
			vCellNodesNumbers1.add(0, 2);
			vCellNodesNumbers1.add(1, 3);
			mOuterBoundaryNodesCoords1.add(0, this.getNode(2).getCoords());
			mOuterBoundaryNodesCoords1.add(1, this.getNode(3).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));
			
			vCellNodesNumbers2.add(0, 3);
			vCellNodesNumbers2.add(1, 0);
			mOuterBoundaryNodesCoords2.add(0, this.getNode(3).getCoords());
			mOuterBoundaryNodesCoords2.add(1, this.getNode(0).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));	

			break;
		case 2:
			
			vCellNodesNumbers1.add(0, 3);
			vCellNodesNumbers1.add(1, 0);
			mOuterBoundaryNodesCoords1.add(0, this.getNode(3).getCoords());
			mOuterBoundaryNodesCoords1.add(1, this.getNode(0).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));
			
			vCellNodesNumbers2.add(0, 0);
			vCellNodesNumbers2.add(1, 1);
			mOuterBoundaryNodesCoords2.add(0, this.getNode(0).getCoords());
			mOuterBoundaryNodesCoords2.add(1, this.getNode(1).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));	

			break;
		case 3:
			
			vCellNodesNumbers1.add(0, 0);
			vCellNodesNumbers1.add(1, 1);
			mOuterBoundaryNodesCoords1.add(0, this.getNode(0).getCoords());
			mOuterBoundaryNodesCoords1.add(1, this.getNode(1).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers1, mOuterBoundaryNodesCoords1));
			
			vCellNodesNumbers2.add(0, 1);
			vCellNodesNumbers2.add(1, 2);
			mOuterBoundaryNodesCoords2.add(0, this.getNode(1).getCoords());
			mOuterBoundaryNodesCoords2.add(1, this.getNode(2).getCoords());
			
			rOuterBoundary.add(new BemCellOuterBoundary2D2Nodes(vCellNodesNumbers2, mOuterBoundaryNodesCoords2));	

			break;
		default:
			break;
		}

		return rOuterBoundary;
	}



}
