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
 * A class representing a BEM SubCell and OuterBoundary creator for elements with H20type2 shape.
 * @author Filipe Emanuel
 * @since April 2012
 */

public class BemAuxiliaryForShapeH20Type2 {

	/** Get the subelements for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the subelements. */	
	public static ArrayList<BemAuxiliarySubElement> getSubCells(BemNode cp, BemElement be) {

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


	/** Get the values of the S shape functions for given intrinsic coordinates.
	 * @param rIntrCoords The given intrinsic coordinates.
	 * @return The S shape functions values. */
	public static IVector getSInterpolation(double[] rIntrCoords) {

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


	/** Get the element/cell's outer boundaries for singular integration.
	 * @param cp The collocation point.
	 * @param be The original element/cell.
	 * @return An array with the element/cell's outer boundaries. */
	public static ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(BemNode cp, BemElement be) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();

		int iNodeLocId = be.whichNode(cp);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			break;
		case 1:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			break;
		case 2:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			break;			
		case 3:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));	
			break;
		case 4:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));
			break;
		case 5:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));
			//0, 3, 2, 1, 11, 10, 9, 8
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			break;
		case 6:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			break;
		case 7:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));	
			break;
		case 8:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			break;
		case 9:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));			
			break;
		case 10:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));			
			break;
		case 11:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));			
			break;
		case 12:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 13:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 14:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 15:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 16:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 17:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(2).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(19).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(18).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 18:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(3).getCoords(),
					be.getNode(0).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(16).getCoords(),
					be.getNode(15).getCoords(),
					be.getNode(19).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		case 19:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(1).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(18).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(17).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(4).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(6).getCoords(),
					be.getNode(7).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(13).getCoords(),
					be.getNode(14).getCoords(),
					be.getNode(15).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(5).getCoords(),
					be.getNode(4).getCoords(),
					be.getNode(8).getCoords(),
					be.getNode(17).getCoords(),
					be.getNode(12).getCoords(),
					be.getNode(16).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ8Type2(new ArrayList<double[]>(Arrays.asList(
					be.getNode(0).getCoords(),
					be.getNode(3).getCoords(),
					be.getNode(2).getCoords(),
					be.getNode(1).getCoords(),
					be.getNode(11).getCoords(),
					be.getNode(10).getCoords(),
					be.getNode(9).getCoords(),
					be.getNode(8).getCoords()))));			
			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rOuterBoundary;
	}

}
