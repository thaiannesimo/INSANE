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
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundaryQ4;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement3D;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a shape function for the H8 hexahedral element.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since August 2004, last modified September 2007
 */
public class H8 extends NCSHexahedral implements Serializable  {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
		double c = g[2];

		IVector n = new IVector(8);

		double n0 = ((0.125) * (1 - a) * (1 - b) * (1 - c));
		double n1 = ((0.125) * (1 + a) * (1 - b) * (1 - c));
		double n2 = ((0.125) * (1 + a) * (1 + b) * (1 - c));
		double n3 = ((0.125) * (1 - a) * (1 + b) * (1 - c));
		double n4 = ((0.125) * (1 - a) * (1 - b) * (1 + c));
		double n5 = ((0.125) * (1 + a) * (1 - b) * (1 + c));
		double n6 = ((0.125) * (1 + a) * (1 + b) * (1 + c));
		double n7 = ((0.125) * (1 - a) * (1 + b) * (1 + c));

		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);
		n.setElement(3, n3);
		n.setElement(4, n4);
		n.setElement(5, n5);
		n.setElement(6, n6);
		n.setElement(7, n7);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
		double c = g[2];

		IMatrix dl = new IMatrix(3, 8);

		//derivadas em relacao a xi (a = xi e b = eta e c = zeta)
		double dl0 = ((0.125) * (-1) * (1 - b) * (1 - c));
		double dl1 = ((0.125) * (1 - b) * (1 - c));
		double dl2 = ((0.125) * (1 + b) * (1 - c));
		double dl3 = ((0.125) * (-1) * (1 + b) * (1 - c));
		double dl4 = ((0.125) * (-1) * (1 - b) * (1 + c));
		double dl5 = ((0.125) * (1 - b) * (1 + c));
		double dl6 = ((0.125) * (1 + b) * (1 + c));
		double dl7 = ((0.125) * (-1) * (1 + b) * (1 + c));
		//derivadas em relacao a eta (a = xi e b = eta e c = zeta)	
		double dl8 = ((0.125) * (-1) * (1 - a) * (1 - c));
		double dl9 = ((0.125) * (-1) * (1 + a) * (1 - c));
		double dl10 = ((0.125) * (1 + a) * (1 - c));
		double dl11 = ((0.125) * (1 - a) * (1 - c));
		double dl12 = ((0.125) * (-1) * (1 - a) * (1 + c));
		double dl13 = ((0.125) * (-1) * (1 + a) * (1 + c));
		double dl14 = ((0.125) * (1 + a) * (1 + c));
		double dl15 = ((0.125) * (1 - a) * (1 + c));
		//derivadas em relacao a zeta (a = xi e b = eta e c = zeta)		
		double dl16 = ((0.125) * (-1) * (1 - a) * (1 - b));
		double dl17 = ((0.125) * (-1) * (1 + a) * (1 - b));
		double dl18 = ((0.125) * (-1) * (1 + a) * (1 + b));
		double dl19 = ((0.125) * (-1) * (1 - a) * (1 + b));
		double dl20 = ((0.125) * (1 - a) * (1 - b));
		double dl21 = ((0.125) * (1 + a) * (1 - b));
		double dl22 = ((0.125) * (1 + a) * (1 + b));
		double dl23 = ((0.125) * (1 - a) * (1 + b));

		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		dl.setElement(0, 3, dl3);
		dl.setElement(0, 4, dl4);
		dl.setElement(0, 5, dl5);
		dl.setElement(0, 6, dl6);
		dl.setElement(0, 7, dl7);
		//derivadas em relacao a eta na linha 1 da IMatrix		
		dl.setElement(1, 0, dl8);
		dl.setElement(1, 1, dl9);
		dl.setElement(1, 2, dl10);
		dl.setElement(1, 3, dl11);
		dl.setElement(1, 4, dl12);
		dl.setElement(1, 5, dl13);
		dl.setElement(1, 6, dl14);
		dl.setElement(1, 7, dl15);
		//derivadas em relacao a zeta na linha 2 da IMatrix		
		dl.setElement(2, 0, dl16);
		dl.setElement(2, 1, dl17);
		dl.setElement(2, 2, dl18);
		dl.setElement(2, 3, dl19);
		dl.setElement(2, 4, dl20);
		dl.setElement(2, 5, dl21);
		dl.setElement(2, 6, dl22);
		dl.setElement(2, 7, dl23);

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(3, 8);

		//coordenadas naturais de xi
		natCoords.setElement(0, 0, -1);
		natCoords.setElement(0, 1, 1);
		natCoords.setElement(0, 2, 1);
		natCoords.setElement(0, 3, -1);
		natCoords.setElement(0, 4, -1);
		natCoords.setElement(0, 5, 1);
		natCoords.setElement(0, 6, 1);
		natCoords.setElement(0, 7, -1);

		//coordenadas naturais de eta
		natCoords.setElement(1, 0, -1);
		natCoords.setElement(1, 1, -1);
		natCoords.setElement(1, 2, 1);
		natCoords.setElement(1, 3, 1);
		natCoords.setElement(1, 4, -1);
		natCoords.setElement(1, 5, -1);
		natCoords.setElement(1, 6, 1);
		natCoords.setElement(1, 7, 1);

		//coordenadas naturais de zeta
		natCoords.setElement(2, 0, -1);
		natCoords.setElement(2, 1, -1);
		natCoords.setElement(2, 2, -1);
		natCoords.setElement(2, 3, -1);
		natCoords.setElement(2, 4, 1);
		natCoords.setElement(2, 5, 1);
		natCoords.setElement(2, 6, 1);
		natCoords.setElement(2, 7, 1);

		return (natCoords);
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "H8";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q4();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return this;
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {2, 2, 2};
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 8;
	}

	//The following private methods generate the twelve lines of this H8 hexahedral shape

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL1(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL2(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(2));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL3(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(3));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL4(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(3)); nodes.add(incidence.get(0));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL5(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL6(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(5)); nodes.add(incidence.get(6));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL7(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL8(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL9(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(6));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL10(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(1)); nodes.add(incidence.get(5));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL11(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(3)); nodes.add(incidence.get(7));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfL12(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(4));
		return nodes;
	}
	
	//The following private methods generate the six areas of this H8 hexahedral shape

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA1(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(4)); nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(7));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA2(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(3)); nodes.add(incidence.get(2)); nodes.add(incidence.get(1));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA3(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		//nodes.add(incidence.get(5)); nodes.add(incidence.get(6)); nodes.add(incidence.get(2)); nodes.add(incidence.get(1));
		nodes.add(incidence.get(1)); nodes.add(incidence.get(2)); nodes.add(incidence.get(6)); nodes.add(incidence.get(5));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA4(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(4)); nodes.add(incidence.get(7)); nodes.add(incidence.get(3));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA5(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(2)); nodes.add(incidence.get(3)); nodes.add(incidence.get(7)); nodes.add(incidence.get(6));
		return nodes;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<ElementNode> getNodesOfA6(ArrayList<ElementNode> incidence) {
		ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
		nodes.add(incidence.get(0)); nodes.add(incidence.get(1)); nodes.add(incidence.get(5)); nodes.add(incidence.get(4));
		return nodes;
	}
	
	/** {@inheritDoc} */	
	public ArrayList<BemAuxiliarySubElement> getSubElements(Node n, Element e) {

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


	/** {@inheritDoc} */
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(Node n, Element e) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();

		int iNodeLocId = e.whichNode(n);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 1:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 2:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords()))));
		case 3:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(4).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 4:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords()))));
			break;
		case 5:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(7).getCoords(),
					e.getNode(6).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords()))));
			break;
		case 6:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords(),
					e.getNode(4).getCoords(),
					e.getNode(7).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords()))));
			break;
		case 7:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords(),
					e.getNode(5).getCoords(),
					e.getNode(4).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(6).getCoords(),
					e.getNode(5).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryQ4(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(3).getCoords(),
					e.getNode(2).getCoords(),
					e.getNode(1).getCoords()))));
			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rOuterBoundary;
	}

	
}
