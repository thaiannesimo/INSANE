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
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliaryOuterBoundaryL2;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement;
import br.ufmg.dees.insane.model.bemModel.element.BemAuxiliarySubElement2D;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a shape function for the Q4 element.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since June 2004,  last modified September 2007
 */
public class Q4 extends NCSQuadrilateral implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IVector n = new IVector(4);

		double n0 = ((0.25) * (1 - a) * (1 - b));
		double n1 = ((0.25) * (1 + a) * (1 - b));
		double n2 = ((0.25) * (1 + a) * (1 + b));
		double n3 = ((0.25) * (1 - a) * (1 + b));

		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);
		n.setElement(3, n3);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IMatrix dl = new IMatrix(2, 4);

		//derivadas em relacao a xi (a = xi e b = eta)
		double dl0 = ((0.25) * (-1 + b));
		double dl1 = ((0.25) * (1 - b));
		double dl2 = ((0.25) * (1 + b));
		double dl3 = ((0.25) * (-1 - b));

		//derivadas em relacao a eta (a = xi e b = eta)
		double dl9 = ((0.25) * (-1 + a));
		double dl10 = ((0.25) * (-1 - a));
		double dl11 = ((0.25) * (1 + a));
		double dl12 = ((0.25) * (1 - a));

		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		dl.setElement(0, 3, dl3);

		//derivadas em relacao a eta na linha 1 da IMatrix
		dl.setElement(1, 0, dl9);
		dl.setElement(1, 1, dl10);
		dl.setElement(1, 2, dl11);
		dl.setElement(1, 3, dl12);

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2, 4);

		//coordenadas naturais de xi
		natCoords.setElement(0, 0, -1);
		natCoords.setElement(0, 1, 1);
		natCoords.setElement(0, 2, 1);
		natCoords.setElement(0, 3, -1);

		//coordenadas naturais de eta
		natCoords.setElement(1, 0, -1);
		natCoords.setElement(1, 1, -1);
		natCoords.setElement(1, 2, 1);
		natCoords.setElement(1, 3, 1);

		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "Q4";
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
		return new Q4();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {2, 2};
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 4;
	}
	
	/** {@inheritDoc} */
	public ArrayList<BemAuxiliarySubElement> getSubElements(Node n, Element e) {

		ArrayList<BemAuxiliarySubElement> rSubCells = new ArrayList<BemAuxiliarySubElement>();
		
		ArrayList<int[]> vSubCellNodes1 = new ArrayList<int[]>(3);
		ArrayList<int[]> vSubCellNodes2 = new ArrayList<int[]>(3);
				
		int[] n0 = {0, -1, -1};
		int[] n1 = {1, 1, -1};
		int[] n2 = {2, 1, 1};
		int[] n3 = {3, -1, 1};
		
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
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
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
	public ArrayList<BemAuxiliaryOuterBoundary> getOuterBoundaries(Node n, Element e) {

		ArrayList<BemAuxiliaryOuterBoundary> rOuterBoundary = new ArrayList<BemAuxiliaryOuterBoundary>();
		
		int iNodeLocId = e.whichNode(n);
		switch (iNodeLocId) {
		case 0:
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords()))));
			break;
		case 1:			
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(2).getCoords(),
					e.getNode(3).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords()))));
			break;
		case 2:			
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(3).getCoords(),
					e.getNode(0).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords()))));
			break;
		case 3:			
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(0).getCoords(),
					e.getNode(1).getCoords()))));
			rOuterBoundary.add(new BemAuxiliaryOuterBoundaryL2(new ArrayList<double[]>(Arrays.asList(
					e.getNode(1).getCoords(),
					e.getNode(2).getCoords()))));
			break;
		default:
			
			throw new UnsupportedOperationException("Operation not supported");
			
		}

		return rOuterBoundary;
	}


}
