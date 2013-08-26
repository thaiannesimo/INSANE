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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a shape function for the triangular element T3.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since June 2004, last modified September 2007
 */
public class T3 extends NCSTriangular implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN)	{
		double a = g[0];
		double b = g[1];

		IVector n = new IVector(3);

		
		double n0 = (a);
		double n1 = (b);
		double n2 = (1 - a - b);

		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		IMatrix dl = new IMatrix(2, 3);

		//derivadas em relacao a xi_1 (a = xi_1 e b = xi_2)
		double dl0 = (-1);
		double dl1 = (1);
		double dl2 = (0);
		//derivadas em relacao a xi_2 (a = xi_1 e b = xi_2)
		double dl9 = (-1);
		double dl10 = (0);
		double dl11 = (1);

		//derivadas em relacao a xi_1 na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		//derivadas em relacao a xi_2 na linha 1 da IMatrix
		dl.setElement(1, 0, dl9);
		dl.setElement(1, 1, dl10);
		dl.setElement(1, 2, dl11);

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2, 3);

		//coordenadas naturais de xi_1
		natCoords.setElement(0, 0, 1);
		natCoords.setElement(0, 1, 0);
		natCoords.setElement(0, 2, 0);

		//coordenadas naturais de xi_2
		natCoords.setElement(1, 0, 0);
		natCoords.setElement(1, 1, 1);
		natCoords.setElement(1, 2, 0);

		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "T3";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new T3();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new T3();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 1;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {1};
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 3;
	}
	
	/** {@inheritDoc} */
	public ArrayList<IMatrix> getListOfSubElementsTransformationMatrices(int n) {
		
		ArrayList<IMatrix> subElementsTransfMatrices = new ArrayList<IMatrix>();
		
		switch (n) {
		
		case 1: // No subelements

			IMatrix m11 = new IMatrix(3, 3);
			m11.setIdentity();
			subElementsTransfMatrices.add(m11);

			break;
			
		case 2: // 4 subelements

			IMatrix m21 = new IMatrix(3, 3);
			m21.setElement(0, 0, 1.0); m21.setElement(0, 1, 0.5); m21.setElement(0, 2, 0.5);
			m21.setElement(1, 0, 0.0); m21.setElement(1, 1, 0.5); m21.setElement(1, 2, 0.0);
			m21.setElement(2, 0, 0.0); m21.setElement(2, 1, 0.0); m21.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m21);
			
			IMatrix m22 = new IMatrix(3, 3);
			m22.setElement(0, 0, 0.5); m22.setElement(0, 1, 0.0); m22.setElement(0, 2, 0.0);
			m22.setElement(1, 0, 0.5); m22.setElement(1, 1, 1.0); m22.setElement(1, 2, 0.5);
			m22.setElement(2, 0, 0.0); m22.setElement(2, 1, 0.0); m22.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m22);
			
			IMatrix m23 = new IMatrix(3, 3);
			m23.setElement(0, 0, 0.5); m23.setElement(0, 1, 0.0); m23.setElement(0, 2, 0.5);
			m23.setElement(1, 0, 0.5); m23.setElement(1, 1, 0.5); m23.setElement(1, 2, 0.0);
			m23.setElement(2, 0, 0.0); m23.setElement(2, 1, 0.5); m23.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m23);
			
			IMatrix m24 = new IMatrix(3, 3);
			m24.setElement(0, 0, 0.5); m24.setElement(0, 1, 0.0); m24.setElement(0, 2, 0.0);
			m24.setElement(1, 0, 0.0); m24.setElement(1, 1, 0.5); m24.setElement(1, 2, 0.0);
			m24.setElement(2, 0, 0.5); m24.setElement(2, 1, 0.5); m24.setElement(2, 2, 1.0);
			subElementsTransfMatrices.add(m24);

			break;
			
		case 3: // 9 subelements
			
			double den = 1.0 / 3.0;
			
			IMatrix m31 = new IMatrix(3, 3);
			m31.setElement(0, 0, 3.0); m31.setElement(0, 1, 2.0); m31.setElement(0, 2, 2.0);
			m31.setElement(1, 0, 0.0); m31.setElement(1, 1, 1.0); m31.setElement(1, 2, 0.0);
			m31.setElement(2, 0, 0.0); m31.setElement(2, 1, 0.0); m31.setElement(2, 2, 1.0);
			m31.scale(den);
			subElementsTransfMatrices.add(m31);
			
			IMatrix m32 = new IMatrix(3, 3);
			m32.setElement(0, 0, 2.0); m32.setElement(0, 1, 1.0); m32.setElement(0, 2, 1.0);
			m32.setElement(1, 0, 1.0); m32.setElement(1, 1, 2.0); m32.setElement(1, 2, 1.0);
			m32.setElement(2, 0, 0.0); m32.setElement(2, 1, 0.0); m32.setElement(2, 2, 1.0);
			m32.scale(den);
			subElementsTransfMatrices.add(m32);
			
			IMatrix m33 = new IMatrix(3, 3);
			m33.setElement(0, 0, 2.0); m33.setElement(0, 1, 1.0); m33.setElement(0, 2, 2.0);
			m33.setElement(1, 0, 1.0); m33.setElement(1, 1, 1.0); m33.setElement(1, 2, 0.0);
			m33.setElement(2, 0, 0.0); m33.setElement(2, 1, 1.0); m33.setElement(2, 2, 1.0);
			m33.scale(den);
			subElementsTransfMatrices.add(m33);
			
			IMatrix m34 = new IMatrix(3, 3);
			m34.setElement(0, 0, 2.0); m34.setElement(0, 1, 1.0); m34.setElement(0, 2, 1.0);
			m34.setElement(1, 0, 0.0); m34.setElement(1, 1, 1.0); m34.setElement(1, 2, 0.0);
			m34.setElement(2, 0, 1.0); m34.setElement(2, 1, 1.0); m34.setElement(2, 2, 2.0);
			m34.scale(den);
			subElementsTransfMatrices.add(m34);
			
			IMatrix m35 = new IMatrix(3, 3);
			m35.setElement(0, 0, 1.0); m35.setElement(0, 1, 0.0); m35.setElement(0, 2, 0.0);
			m35.setElement(1, 0, 2.0); m35.setElement(1, 1, 3.0); m35.setElement(1, 2, 2.0);
			m35.setElement(2, 0, 0.0); m35.setElement(2, 1, 0.0); m35.setElement(2, 2, 1.0);
			m35.scale(den);
			subElementsTransfMatrices.add(m35);
			
			IMatrix m36 = new IMatrix(3, 3);
			m36.setElement(0, 0, 1.0); m36.setElement(0, 1, 0.0); m36.setElement(0, 2, 1.0);
			m36.setElement(1, 0, 2.0); m36.setElement(1, 1, 2.0); m36.setElement(1, 2, 1.0);
			m36.setElement(2, 0, 0.0); m36.setElement(2, 1, 1.0); m36.setElement(2, 2, 1.0);
			m36.scale(den);
			subElementsTransfMatrices.add(m36);
			
			IMatrix m37 = new IMatrix(3, 3);
			m37.setElement(0, 0, 1.0); m37.setElement(0, 1, 0.0); m37.setElement(0, 2, 0.0);
			m37.setElement(1, 0, 1.0); m37.setElement(1, 1, 2.0); m37.setElement(1, 2, 1.0);
			m37.setElement(2, 0, 1.0); m37.setElement(2, 1, 1.0); m37.setElement(2, 2, 2.0);
			m37.scale(den);
			subElementsTransfMatrices.add(m37);
			
			IMatrix m38 = new IMatrix(3, 3);
			m38.setElement(0, 0, 1.0); m38.setElement(0, 1, 0.0); m38.setElement(0, 2, 1.0);
			m38.setElement(1, 0, 1.0); m38.setElement(1, 1, 1.0); m38.setElement(1, 2, 0.0);
			m38.setElement(2, 0, 1.0); m38.setElement(2, 1, 2.0); m38.setElement(2, 2, 2.0);
			m38.scale(den);
			subElementsTransfMatrices.add(m38);
			
			IMatrix m39 = new IMatrix(3, 3);
			m39.setElement(0, 0, 1.0); m39.setElement(0, 1, 0.0); m39.setElement(0, 2, 0.0);
			m39.setElement(1, 0, 0.0); m39.setElement(1, 1, 1.0); m39.setElement(1, 2, 0.0);
			m39.setElement(2, 0, 2.0); m39.setElement(2, 1, 2.0); m39.setElement(2, 2, 3.0);
			m39.scale(den);
			subElementsTransfMatrices.add(m39);

			break;
			
		case 4: // 16 subelements

			IMatrix m41 = new IMatrix(3, 3);
			m41.setElement(0, 0, 1.0); m41.setElement(0, 1, 0.75); m41.setElement(0, 2, 0.75);
			m41.setElement(1, 0, 0.0); m41.setElement(1, 1, 0.25); m41.setElement(1, 2, 0.0);
			m41.setElement(2, 0, 0.0); m41.setElement(2, 1, 0.0); m41.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m41);
			
			IMatrix m42 = new IMatrix(3, 3);
			m42.setElement(0, 0, 0.75); m42.setElement(0, 1, 0.5); m42.setElement(0, 2, 0.5);
			m42.setElement(1, 0, 0.25); m42.setElement(1, 1, 0.5); m42.setElement(1, 2, 0.75);
			m42.setElement(2, 0, 0.0); m42.setElement(2, 1, 0.0); m42.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m42);
			
			IMatrix m43 = new IMatrix(3, 3);
			m43.setElement(0, 0, 0.75); m43.setElement(0, 1, 0.5); m43.setElement(0, 2, 0.75);
			m43.setElement(1, 0, 0.25); m43.setElement(1, 1, 0.25); m43.setElement(1, 2, 0.0);
			m43.setElement(2, 0, 0.0); m43.setElement(2, 1, 0.25); m43.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m43);
			
			IMatrix m44 = new IMatrix(3, 3);
			m44.setElement(0, 0, 0.75); m44.setElement(0, 1, 0.5); m44.setElement(0, 2, 0.5);
			m44.setElement(1, 0, 0.0); m44.setElement(1, 1, 0.25); m44.setElement(1, 2, 0.0);
			m44.setElement(2, 0, 0.25); m44.setElement(2, 1, 0.25); m44.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m44);
			
			IMatrix m45 = new IMatrix(3, 3);
			m45.setElement(0, 0, 0.5); m45.setElement(0, 1, 0.25); m45.setElement(0, 2, 0.25);
			m45.setElement(1, 0, 0.5); m45.setElement(1, 1, 0.75); m45.setElement(1, 2, 0.5);
			m45.setElement(2, 0, 0.0); m45.setElement(2, 1, 0.0); m45.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m45);
			
			IMatrix m46 = new IMatrix(3, 3);
			m46.setElement(0, 0, 0.5); m46.setElement(0, 1, 0.25); m46.setElement(0, 2, 0.5);
			m46.setElement(1, 0, 0.5); m46.setElement(1, 1, 0.5); m46.setElement(1, 2, 0.25);
			m46.setElement(2, 0, 0.0); m46.setElement(2, 1, 0.25); m46.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m46);
			
			IMatrix m47 = new IMatrix(3, 3);
			m47.setElement(0, 0, 0.5); m47.setElement(0, 1, 0.25); m47.setElement(0, 2, 0.25);
			m47.setElement(1, 0, 0.25); m47.setElement(1, 1, 0.5); m47.setElement(1, 2, 0.25);
			m47.setElement(2, 0, 0.25); m47.setElement(2, 1, 0.25); m47.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m47);
			
			IMatrix m48 = new IMatrix(3, 3);
			m48.setElement(0, 0, 0.5); m48.setElement(0, 1, 0.25); m48.setElement(0, 2, 0.5);
			m48.setElement(1, 0, 0.25); m48.setElement(1, 1, 0.25); m48.setElement(1, 2, 0.0);
			m48.setElement(2, 0, 0.25); m48.setElement(2, 1, 0.5); m48.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m48);
			
			IMatrix m49 = new IMatrix(3, 3);
			m49.setElement(0, 0, 0.5); m49.setElement(0, 1, 0.25); m49.setElement(0, 2, 0.25);
			m49.setElement(1, 0, 0.0); m49.setElement(1, 1, 0.25); m49.setElement(1, 2, 0.0);
			m49.setElement(2, 0, 0.5); m49.setElement(2, 1, 0.5); m49.setElement(2, 2, 0.75);
			subElementsTransfMatrices.add(m49);
			
			IMatrix m410 = new IMatrix(3, 3);
			m410.setElement(0, 0, 0.25); m410.setElement(0, 1, 0.0); m410.setElement(0, 2, 0.0);
			m410.setElement(1, 0, 0.75); m410.setElement(1, 1, 1.0); m410.setElement(1, 2, 0.75);
			m410.setElement(2, 0, 0.0); m410.setElement(2, 1, 0.0); m410.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m410);
			
			IMatrix m411 = new IMatrix(3, 3);
			m411.setElement(0, 0, 0.25); m411.setElement(0, 1, 0.0); m411.setElement(0, 2, 0.25);
			m411.setElement(1, 0, 0.75); m411.setElement(1, 1, 0.75); m411.setElement(1, 2, 0.5);
			m411.setElement(2, 0, 0.0); m411.setElement(2, 1, 0.25); m411.setElement(2, 2, 0.25);
			subElementsTransfMatrices.add(m411);
			
			IMatrix m412 = new IMatrix(3, 3);
			m412.setElement(0, 0, 0.25); m412.setElement(0, 1, 0.0); m412.setElement(0, 2, 0.0);
			m412.setElement(1, 0, 0.5); m412.setElement(1, 1, 0.75); m412.setElement(1, 2, 0.5);
			m412.setElement(2, 0, 0.25); m412.setElement(2, 1, 0.25); m412.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m412);
			
			IMatrix m413 = new IMatrix(3, 3);
			m413.setElement(0, 0, 0.25); m413.setElement(0, 1, 0.0); m413.setElement(0, 2, 0.25);
			m413.setElement(1, 0, 0.5); m413.setElement(1, 1, 0.5); m413.setElement(1, 2, 0.25);
			m413.setElement(2, 0, 0.25); m413.setElement(2, 1, 0.5); m413.setElement(2, 2, 0.5);
			subElementsTransfMatrices.add(m413);
			
			IMatrix m414 = new IMatrix(3, 3);
			m414.setElement(0, 0, 0.25); m414.setElement(0, 1, 0.0); m414.setElement(0, 2, 0.0);
			m414.setElement(1, 0, 0.25); m414.setElement(1, 1, 0.5); m414.setElement(1, 2, 0.25);
			m414.setElement(2, 0, 0.5); m414.setElement(2, 1, 0.5); m414.setElement(2, 2, 0.75);
			subElementsTransfMatrices.add(m414);
			
			IMatrix m415 = new IMatrix(3, 3);
			m415.setElement(0, 0, 0.25); m415.setElement(0, 1, 0.0); m415.setElement(0, 2, 0.25);
			m415.setElement(1, 0, 0.25); m415.setElement(1, 1, 0.25); m415.setElement(1, 2, 0.0);
			m415.setElement(2, 0, 0.5); m415.setElement(2, 1, 0.75); m415.setElement(2, 2, 0.75);
			subElementsTransfMatrices.add(m415);
			
			IMatrix m416 = new IMatrix(3, 3);
			m416.setElement(0, 0, 0.25); m416.setElement(0, 1, 0.0); m416.setElement(0, 2, 0.0);
			m416.setElement(1, 0, 0.0); m416.setElement(1, 1, 0.25); m416.setElement(1, 2, 0.0);
			m416.setElement(2, 0, 0.75); m416.setElement(2, 1, 0.75); m416.setElement(2, 2, 1.0);
			subElementsTransfMatrices.add(m416);

			break;
			
		case 5: // 25 subelements
			
			double den5 = 1.0 / 5.0;
			
			IMatrix m51 = new IMatrix(3, 3);
			m51.setElement(0, 0, 5.0); m51.setElement(0, 1, 4.0); m51.setElement(0, 2, 4.0);
			m51.setElement(1, 0, 0.0); m51.setElement(1, 1, 1.0); m51.setElement(1, 2, 0.0);
			m51.setElement(2, 0, 0.0); m51.setElement(2, 1, 0.0); m51.setElement(2, 2, 1.0);
			m51.scale(den5);
			subElementsTransfMatrices.add(m51);
			
			IMatrix m52 = new IMatrix(3, 3);
			m52.setElement(0, 0, 4.0); m52.setElement(0, 1, 3.0); m52.setElement(0, 2, 3.0);
			m52.setElement(1, 0, 1.0); m52.setElement(1, 1, 2.0); m52.setElement(1, 2, 1.0);
			m52.setElement(2, 0, 0.0); m52.setElement(2, 1, 0.0); m52.setElement(2, 2, 1.0);
			m52.scale(den5);
			subElementsTransfMatrices.add(m52);
			
			IMatrix m53 = new IMatrix(3, 3);
			m53.setElement(0, 0, 4.0); m53.setElement(0, 1, 3.0); m53.setElement(0, 2, 4.0);
			m53.setElement(1, 0, 1.0); m53.setElement(1, 1, 1.0); m53.setElement(1, 2, 0.0);
			m53.setElement(2, 0, 0.0); m53.setElement(2, 1, 1.0); m53.setElement(2, 2, 1.0);
			m53.scale(den5);
			subElementsTransfMatrices.add(m53);
			
			IMatrix m54 = new IMatrix(3, 3);
			m54.setElement(0, 0, 4.0); m54.setElement(0, 1, 3.0); m54.setElement(0, 2, 3.0);
			m54.setElement(1, 0, 0.0); m54.setElement(1, 1, 1.0); m54.setElement(1, 2, 0.0);
			m54.setElement(2, 0, 1.0); m54.setElement(2, 1, 1.0); m54.setElement(2, 2, 2.0);
			m54.scale(den5);
			subElementsTransfMatrices.add(m54);
			
			IMatrix m55 = new IMatrix(3, 3);
			m55.setElement(0, 0, 3.0); m55.setElement(0, 1, 2.0); m55.setElement(0, 2, 2.0);
			m55.setElement(1, 0, 2.0); m55.setElement(1, 1, 3.0); m55.setElement(1, 2, 2.0);
			m55.setElement(2, 0, 0.0); m55.setElement(2, 1, 0.0); m55.setElement(2, 2, 1.0);
			m55.scale(den5);
			subElementsTransfMatrices.add(m55);
			
			IMatrix m56 = new IMatrix(3, 3);
			m56.setElement(0, 0, 3.0); m56.setElement(0, 1, 2.0); m56.setElement(0, 2, 3.0);
			m56.setElement(1, 0, 2.0); m56.setElement(1, 1, 2.0); m56.setElement(1, 2, 1.0);
			m56.setElement(2, 0, 0.0); m56.setElement(2, 1, 1.0); m56.setElement(2, 2, 1.0);
			m56.scale(den5);
			subElementsTransfMatrices.add(m56);
			
			IMatrix m57 = new IMatrix(3, 3);
			m57.setElement(0, 0, 3.0); m57.setElement(0, 1, 2.0); m57.setElement(0, 2, 2.0);
			m57.setElement(1, 0, 1.0); m57.setElement(1, 1, 2.0); m57.setElement(1, 2, 1.0);
			m57.setElement(2, 0, 1.0); m57.setElement(2, 1, 1.0); m57.setElement(2, 2, 2.0);
			m57.scale(den5);
			subElementsTransfMatrices.add(m57);
			
			IMatrix m58 = new IMatrix(3, 3);
			m58.setElement(0, 0, 3.0); m58.setElement(0, 1, 2.0); m58.setElement(0, 2, 3.0);
			m58.setElement(1, 0, 1.0); m58.setElement(1, 1, 1.0); m58.setElement(1, 2, 0.0);
			m58.setElement(2, 0, 1.0); m58.setElement(2, 1, 2.0); m58.setElement(2, 2, 2.0);
			m58.scale(den5);
			subElementsTransfMatrices.add(m58);
			
			IMatrix m59 = new IMatrix(3, 3);
			m59.setElement(0, 0, 3.0); m59.setElement(0, 1, 2.0); m59.setElement(0, 2, 2.0);
			m59.setElement(1, 0, 0.0); m59.setElement(1, 1, 1.0); m59.setElement(1, 2, 0.0);
			m59.setElement(2, 0, 2.0); m59.setElement(2, 1, 2.0); m59.setElement(2, 2, 3.0);
			m59.scale(den5);
			subElementsTransfMatrices.add(m59);
			
			IMatrix m510 = new IMatrix(3, 3);
			m510.setElement(0, 0, 2.0); m510.setElement(0, 1, 1.0); m510.setElement(0, 2, 1.0);
			m510.setElement(1, 0, 3.0); m510.setElement(1, 1, 4.0); m510.setElement(1, 2, 3.0);
			m510.setElement(2, 0, 0.0); m510.setElement(2, 1, 0.0); m510.setElement(2, 2, 1.0);
			m510.scale(den5);
			subElementsTransfMatrices.add(m510);
			
			IMatrix m511 = new IMatrix(3, 3);
			m511.setElement(0, 0, 2.0); m511.setElement(0, 1, 1.0); m511.setElement(0, 2, 2.0);
			m511.setElement(1, 0, 3.0); m511.setElement(1, 1, 3.0); m511.setElement(1, 2, 2.0);
			m511.setElement(2, 0, 0.0); m511.setElement(2, 1, 1.0); m511.setElement(2, 2, 1.0);
			m511.scale(den5);
			subElementsTransfMatrices.add(m511);
			
			IMatrix m512 = new IMatrix(3, 3);
			m512.setElement(0, 0, 2.0); m512.setElement(0, 1, 1.0); m512.setElement(0, 2, 1.0);
			m512.setElement(1, 0, 2.0); m512.setElement(1, 1, 3.0); m512.setElement(1, 2, 2.0);
			m512.setElement(2, 0, 1.0); m512.setElement(2, 1, 1.0); m512.setElement(2, 2, 2.0);
			m512.scale(den5);
			subElementsTransfMatrices.add(m512);
			
			IMatrix m513 = new IMatrix(3, 3);
			m513.setElement(0, 0, 2.0); m513.setElement(0, 1, 1.0); m513.setElement(0, 2, 2.0);
			m513.setElement(1, 0, 2.0); m513.setElement(1, 1, 2.0); m513.setElement(1, 2, 1.0);
			m513.setElement(2, 0, 1.0); m513.setElement(2, 1, 2.0); m513.setElement(2, 2, 2.0);
			m513.scale(den5);
			subElementsTransfMatrices.add(m513);
			
			IMatrix m514 = new IMatrix(3, 3);
			m514.setElement(0, 0, 2.0); m514.setElement(0, 1, 1.0); m514.setElement(0, 2, 1.0);
			m514.setElement(1, 0, 1.0); m514.setElement(1, 1, 2.0); m514.setElement(1, 2, 1.0);
			m514.setElement(2, 0, 2.0); m514.setElement(2, 1, 2.0); m514.setElement(2, 2, 3.0);
			m514.scale(den5);
			subElementsTransfMatrices.add(m514);
			
			IMatrix m515 = new IMatrix(3, 3);
			m515.setElement(0, 0, 2.0); m515.setElement(0, 1, 1.0); m515.setElement(0, 2, 2.0);
			m515.setElement(1, 0, 1.0); m515.setElement(1, 1, 1.0); m515.setElement(1, 2, 0.0);
			m515.setElement(2, 0, 2.0); m515.setElement(2, 1, 3.0); m515.setElement(2, 2, 3.0);
			m515.scale(den5);
			subElementsTransfMatrices.add(m515);
			
			IMatrix m516 = new IMatrix(3, 3);
			m516.setElement(0, 0, 2.0); m516.setElement(0, 1, 1.0); m516.setElement(0, 2, 1.0);
			m516.setElement(1, 0, 0.0); m516.setElement(1, 1, 1.0); m516.setElement(1, 2, 0.0);
			m516.setElement(2, 0, 3.0); m516.setElement(2, 1, 3.0); m516.setElement(2, 2, 4.0);
			m516.scale(den5);
			subElementsTransfMatrices.add(m516);
			
			IMatrix m517 = new IMatrix(3, 3);
			m517.setElement(0, 0, 1.0); m517.setElement(0, 1, 0.0); m517.setElement(0, 2, 0.0);
			m517.setElement(1, 0, 4.0); m517.setElement(1, 1, 5.0); m517.setElement(1, 2, 4.0);
			m517.setElement(2, 0, 0.0); m517.setElement(2, 1, 0.0); m517.setElement(2, 2, 1.0);
			m517.scale(den5);
			subElementsTransfMatrices.add(m517);
			
			IMatrix m518 = new IMatrix(3, 3);
			m518.setElement(0, 0, 1.0); m518.setElement(0, 1, 0.0); m518.setElement(0, 2, 1.0);
			m518.setElement(1, 0, 4.0); m518.setElement(1, 1, 4.0); m518.setElement(1, 2, 3.0);
			m518.setElement(2, 0, 0.0); m518.setElement(2, 1, 1.0); m518.setElement(2, 2, 1.0);
			m518.scale(den5);
			subElementsTransfMatrices.add(m518);
			
			IMatrix m519 = new IMatrix(3, 3);
			m519.setElement(0, 0, 1.0); m519.setElement(0, 1, 0.0); m519.setElement(0, 2, 0.0);
			m519.setElement(1, 0, 3.0); m519.setElement(1, 1, 4.0); m519.setElement(1, 2, 3.0);
			m519.setElement(2, 0, 1.0); m519.setElement(2, 1, 1.0); m519.setElement(2, 2, 2.0);
			m519.scale(den5);
			subElementsTransfMatrices.add(m519);
			
			IMatrix m520 = new IMatrix(3, 3);
			m520.setElement(0, 0, 1.0); m520.setElement(0, 1, 0.0); m520.setElement(0, 2, 1.0);
			m520.setElement(1, 0, 3.0); m520.setElement(1, 1, 3.0); m520.setElement(1, 2, 2.0);
			m520.setElement(2, 0, 1.0); m520.setElement(2, 1, 2.0); m520.setElement(2, 2, 2.0);
			m520.scale(den5);
			subElementsTransfMatrices.add(m520);
			
			IMatrix m521 = new IMatrix(3, 3);
			m521.setElement(0, 0, 1.0); m521.setElement(0, 1, 0.0); m521.setElement(0, 2, 0.0);
			m521.setElement(1, 0, 2.0); m521.setElement(1, 1, 3.0); m521.setElement(1, 2, 2.0);
			m521.setElement(2, 0, 2.0); m521.setElement(2, 1, 2.0); m521.setElement(2, 2, 3.0);
			m521.scale(den5);
			subElementsTransfMatrices.add(m521);
			
			IMatrix m522 = new IMatrix(3, 3);
			m522.setElement(0, 0, 1.0); m522.setElement(0, 1, 0.0); m522.setElement(0, 2, 1.0);
			m522.setElement(1, 0, 2.0); m522.setElement(1, 1, 2.0); m522.setElement(1, 2, 1.0);
			m522.setElement(2, 0, 2.0); m522.setElement(2, 1, 3.0); m522.setElement(2, 2, 3.0);
			m522.scale(den5);
			subElementsTransfMatrices.add(m522);
			
			IMatrix m523 = new IMatrix(3, 3);
			m523.setElement(0, 0, 1.0); m523.setElement(0, 1, 0.0); m523.setElement(0, 2, 0.0);
			m523.setElement(1, 0, 1.0); m523.setElement(1, 1, 2.0); m523.setElement(1, 2, 1.0);
			m523.setElement(2, 0, 3.0); m523.setElement(2, 1, 3.0); m523.setElement(2, 2, 4.0);
			m523.scale(den5);
			subElementsTransfMatrices.add(m523);
			
			IMatrix m524 = new IMatrix(3, 3);
			m524.setElement(0, 0, 1.0); m524.setElement(0, 1, 0.0); m524.setElement(0, 2, 1.0);
			m524.setElement(1, 0, 1.0); m524.setElement(1, 1, 1.0); m524.setElement(1, 2, 0.0);
			m524.setElement(2, 0, 3.0); m524.setElement(2, 1, 4.0); m524.setElement(2, 2, 4.0);
			m524.scale(den5);
			subElementsTransfMatrices.add(m524);
			
			IMatrix m525 = new IMatrix(3, 3);
			m525.setElement(0, 0, 1.0); m525.setElement(0, 1, 0.0); m525.setElement(0, 2, 0.0);
			m525.setElement(1, 0, 0.0); m525.setElement(1, 1, 1.0); m525.setElement(1, 2, 0.0);
			m525.setElement(2, 0, 4.0); m525.setElement(2, 1, 4.0); m525.setElement(2, 2, 5.0);
			m525.scale(den5);
			subElementsTransfMatrices.add(m525);
			
			break;
			
		case 6: // 36 subelements
			
			double den6 = 1.0 / 6.0;
			
			IMatrix m61 = new IMatrix(3, 3);
			m61.setElement(0, 0, 6.0); m61.setElement(0, 1, 5.0); m61.setElement(0, 2, 5.0);
			m61.setElement(1, 0, 0.0); m61.setElement(1, 1, 1.0); m61.setElement(1, 2, 0.0);
			m61.setElement(2, 0, 0.0); m61.setElement(2, 1, 0.0); m61.setElement(2, 2, 1.0);
			m61.scale(den6);
			subElementsTransfMatrices.add(m61);
			
			IMatrix m62 = new IMatrix(3, 3);
			m62.setElement(0, 0, 5.0); m62.setElement(0, 1, 4.0); m62.setElement(0, 2, 4.0);
			m62.setElement(1, 0, 1.0); m62.setElement(1, 1, 2.0); m62.setElement(1, 2, 1.0);
			m62.setElement(2, 0, 0.0); m62.setElement(2, 1, 0.0); m62.setElement(2, 2, 1.0);
			m62.scale(den6);
			subElementsTransfMatrices.add(m62);
			
			IMatrix m63 = new IMatrix(3, 3);
			m63.setElement(0, 0, 5.0); m63.setElement(0, 1, 4.0); m63.setElement(0, 2, 5.0);
			m63.setElement(1, 0, 1.0); m63.setElement(1, 1, 1.0); m63.setElement(1, 2, 0.0);
			m63.setElement(2, 0, 0.0); m63.setElement(2, 1, 1.0); m63.setElement(2, 2, 1.0);
			m63.scale(den6);
			subElementsTransfMatrices.add(m63);
			
			IMatrix m64 = new IMatrix(3, 3);
			m64.setElement(0, 0, 5.0); m64.setElement(0, 1, 4.0); m64.setElement(0, 2, 4.0);
			m64.setElement(1, 0, 0.0); m64.setElement(1, 1, 1.0); m64.setElement(1, 2, 0.0);
			m64.setElement(2, 0, 1.0); m64.setElement(2, 1, 1.0); m64.setElement(2, 2, 2.0);
			m64.scale(den6);
			subElementsTransfMatrices.add(m64);
			
			IMatrix m65 = new IMatrix(3, 3);
			m65.setElement(0, 0, 4.0); m65.setElement(0, 1, 3.0); m65.setElement(0, 2, 3.0);
			m65.setElement(1, 0, 2.0); m65.setElement(1, 1, 3.0); m65.setElement(1, 2, 2.0);
			m65.setElement(2, 0, 0.0); m65.setElement(2, 1, 0.0); m65.setElement(2, 2, 1.0);
			m65.scale(den6);
			subElementsTransfMatrices.add(m65);
			
			IMatrix m66 = new IMatrix(3, 3);
			m66.setElement(0, 0, 4.0); m66.setElement(0, 1, 3.0); m66.setElement(0, 2, 4.0);
			m66.setElement(1, 0, 2.0); m66.setElement(1, 1, 2.0); m66.setElement(1, 2, 1.0);
			m66.setElement(2, 0, 0.0); m66.setElement(2, 1, 1.0); m66.setElement(2, 2, 1.0);
			m66.scale(den6);
			subElementsTransfMatrices.add(m66);
			
			IMatrix m67 = new IMatrix(3, 3);
			m67.setElement(0, 0, 4.0); m67.setElement(0, 1, 3.0); m67.setElement(0, 2, 3.0);
			m67.setElement(1, 0, 1.0); m67.setElement(1, 1, 2.0); m67.setElement(1, 2, 1.0);
			m67.setElement(2, 0, 1.0); m67.setElement(2, 1, 1.0); m67.setElement(2, 2, 2.0);
			m67.scale(den6);
			subElementsTransfMatrices.add(m67);
			
			IMatrix m68 = new IMatrix(3, 3);
			m68.setElement(0, 0, 4.0); m68.setElement(0, 1, 3.0); m68.setElement(0, 2, 4.0);
			m68.setElement(1, 0, 1.0); m68.setElement(1, 1, 1.0); m68.setElement(1, 2, 0.0);
			m68.setElement(2, 0, 1.0); m68.setElement(2, 1, 2.0); m68.setElement(2, 2, 2.0);
			m68.scale(den6);
			subElementsTransfMatrices.add(m68);
			
			IMatrix m69 = new IMatrix(3, 3);
			m69.setElement(0, 0, 4.0); m69.setElement(0, 1, 3.0); m69.setElement(0, 2, 3.0);
			m69.setElement(1, 0, 0.0); m69.setElement(1, 1, 1.0); m69.setElement(1, 2, 0.0);
			m69.setElement(2, 0, 2.0); m69.setElement(2, 1, 2.0); m69.setElement(2, 2, 3.0);
			m69.scale(den6);
			subElementsTransfMatrices.add(m69);
			
			IMatrix m610 = new IMatrix(3, 3);
			m610.setElement(0, 0, 3.0); m610.setElement(0, 1, 2.0); m610.setElement(0, 2, 2.0);
			m610.setElement(1, 0, 3.0); m610.setElement(1, 1, 4.0); m610.setElement(1, 2, 3.0);
			m610.setElement(2, 0, 0.0); m610.setElement(2, 1, 0.0); m610.setElement(2, 2, 1.0);
			m610.scale(den6);
			subElementsTransfMatrices.add(m610);
			
			IMatrix m611 = new IMatrix(3, 3);
			m611.setElement(0, 0, 3.0); m611.setElement(0, 1, 2.0); m611.setElement(0, 2, 3.0);
			m611.setElement(1, 0, 3.0); m611.setElement(1, 1, 3.0); m611.setElement(1, 2, 2.0);
			m611.setElement(2, 0, 0.0); m611.setElement(2, 1, 1.0); m611.setElement(2, 2, 1.0);
			m611.scale(den6);
			subElementsTransfMatrices.add(m611);
			
			IMatrix m612 = new IMatrix(3, 3);
			m612.setElement(0, 0, 3.0); m612.setElement(0, 1, 2.0); m612.setElement(0, 2, 2.0);
			m612.setElement(1, 0, 2.0); m612.setElement(1, 1, 3.0); m612.setElement(1, 2, 2.0);
			m612.setElement(2, 0, 1.0); m612.setElement(2, 1, 1.0); m612.setElement(2, 2, 2.0);
			m612.scale(den6);
			subElementsTransfMatrices.add(m612);
			
			IMatrix m613 = new IMatrix(3, 3);
			m613.setElement(0, 0, 3.0); m613.setElement(0, 1, 2.0); m613.setElement(0, 2, 3.0);
			m613.setElement(1, 0, 2.0); m613.setElement(1, 1, 2.0); m613.setElement(1, 2, 1.0);
			m613.setElement(2, 0, 1.0); m613.setElement(2, 1, 2.0); m613.setElement(2, 2, 2.0);
			m613.scale(den6);
			subElementsTransfMatrices.add(m613);
			
			IMatrix m614 = new IMatrix(3, 3);
			m614.setElement(0, 0, 3.0); m614.setElement(0, 1, 2.0); m614.setElement(0, 2, 2.0);
			m614.setElement(1, 0, 1.0); m614.setElement(1, 1, 2.0); m614.setElement(1, 2, 1.0);
			m614.setElement(2, 0, 2.0); m614.setElement(2, 1, 2.0); m614.setElement(2, 2, 3.0);
			m614.scale(den6);
			subElementsTransfMatrices.add(m614);
			
			IMatrix m615 = new IMatrix(3, 3);
			m615.setElement(0, 0, 3.0); m615.setElement(0, 1, 2.0); m615.setElement(0, 2, 3.0);
			m615.setElement(1, 0, 1.0); m615.setElement(1, 1, 1.0); m615.setElement(1, 2, 0.0);
			m615.setElement(2, 0, 2.0); m615.setElement(2, 1, 3.0); m615.setElement(2, 2, 3.0);
			m615.scale(den6);
			subElementsTransfMatrices.add(m615);
			
			IMatrix m616 = new IMatrix(3, 3);
			m616.setElement(0, 0, 3.0); m616.setElement(0, 1, 2.0); m616.setElement(0, 2, 2.0);
			m616.setElement(1, 0, 0.0); m616.setElement(1, 1, 1.0); m616.setElement(1, 2, 0.0);
			m616.setElement(2, 0, 3.0); m616.setElement(2, 1, 3.0); m616.setElement(2, 2, 4.0);
			m616.scale(den6);
			subElementsTransfMatrices.add(m616);
			
			IMatrix m617 = new IMatrix(3, 3);
			m617.setElement(0, 0, 2.0); m617.setElement(0, 1, 1.0); m617.setElement(0, 2, 1.0);
			m617.setElement(1, 0, 4.0); m617.setElement(1, 1, 5.0); m617.setElement(1, 2, 4.0);
			m617.setElement(2, 0, 0.0); m617.setElement(2, 1, 0.0); m617.setElement(2, 2, 1.0);
			m617.scale(den6);
			subElementsTransfMatrices.add(m617);
			
			IMatrix m618 = new IMatrix(3, 3);
			m618.setElement(0, 0, 2.0); m618.setElement(0, 1, 1.0); m618.setElement(0, 2, 2.0);
			m618.setElement(1, 0, 4.0); m618.setElement(1, 1, 4.0); m618.setElement(1, 2, 3.0);
			m618.setElement(2, 0, 0.0); m618.setElement(2, 1, 1.0); m618.setElement(2, 2, 1.0);
			m618.scale(den6);
			subElementsTransfMatrices.add(m618);
			
			IMatrix m619 = new IMatrix(3, 3);
			m619.setElement(0, 0, 2.0); m619.setElement(0, 1, 1.0); m619.setElement(0, 2, 1.0);
			m619.setElement(1, 0, 3.0); m619.setElement(1, 1, 4.0); m619.setElement(1, 2, 3.0);
			m619.setElement(2, 0, 1.0); m619.setElement(2, 1, 1.0); m619.setElement(2, 2, 2.0);
			m619.scale(den6);
			subElementsTransfMatrices.add(m619);
			
			IMatrix m620 = new IMatrix(3, 3);
			m620.setElement(0, 0, 2.0); m620.setElement(0, 1, 1.0); m620.setElement(0, 2, 2.0);
			m620.setElement(1, 0, 3.0); m620.setElement(1, 1, 3.0); m620.setElement(1, 2, 2.0);
			m620.setElement(2, 0, 1.0); m620.setElement(2, 1, 2.0); m620.setElement(2, 2, 2.0);
			m620.scale(den6);
			subElementsTransfMatrices.add(m620);
			
			IMatrix m621 = new IMatrix(3, 3);
			m621.setElement(0, 0, 2.0); m621.setElement(0, 1, 1.0); m621.setElement(0, 2, 1.0);
			m621.setElement(1, 0, 2.0); m621.setElement(1, 1, 3.0); m621.setElement(1, 2, 2.0);
			m621.setElement(2, 0, 2.0); m621.setElement(2, 1, 2.0); m621.setElement(2, 2, 3.0);
			m621.scale(den6);
			subElementsTransfMatrices.add(m621);
			
			IMatrix m622 = new IMatrix(3, 3);
			m622.setElement(0, 0, 2.0); m622.setElement(0, 1, 1.0); m622.setElement(0, 2, 2.0);
			m622.setElement(1, 0, 2.0); m622.setElement(1, 1, 2.0); m622.setElement(1, 2, 1.0);
			m622.setElement(2, 0, 2.0); m622.setElement(2, 1, 3.0); m622.setElement(2, 2, 3.0);
			m622.scale(den6);
			subElementsTransfMatrices.add(m622);
			
			IMatrix m623 = new IMatrix(3, 3);
			m623.setElement(0, 0, 2.0); m623.setElement(0, 1, 1.0); m623.setElement(0, 2, 1.0);
			m623.setElement(1, 0, 1.0); m623.setElement(1, 1, 2.0); m623.setElement(1, 2, 1.0);
			m623.setElement(2, 0, 3.0); m623.setElement(2, 1, 3.0); m623.setElement(2, 2, 4.0);
			m623.scale(den6);
			subElementsTransfMatrices.add(m623);
			
			IMatrix m624 = new IMatrix(3, 3);
			m624.setElement(0, 0, 2.0); m624.setElement(0, 1, 1.0); m624.setElement(0, 2, 2.0);
			m624.setElement(1, 0, 1.0); m624.setElement(1, 1, 1.0); m624.setElement(1, 2, 0.0);
			m624.setElement(2, 0, 3.0); m624.setElement(2, 1, 4.0); m624.setElement(2, 2, 4.0);
			m624.scale(den6);
			subElementsTransfMatrices.add(m624);
			
			IMatrix m625 = new IMatrix(3, 3);
			m625.setElement(0, 0, 2.0); m625.setElement(0, 1, 1.0); m625.setElement(0, 2, 1.0);
			m625.setElement(1, 0, 0.0); m625.setElement(1, 1, 1.0); m625.setElement(1, 2, 0.0);
			m625.setElement(2, 0, 4.0); m625.setElement(2, 1, 4.0); m625.setElement(2, 2, 5.0);
			m625.scale(den6);
			subElementsTransfMatrices.add(m625);
			
			IMatrix m626 = new IMatrix(3, 3);
			m626.setElement(0, 0, 1.0); m626.setElement(0, 1, 0.0); m626.setElement(0, 2, 0.0);
			m626.setElement(1, 0, 5.0); m626.setElement(1, 1, 6.0); m626.setElement(1, 2, 5.0);
			m626.setElement(2, 0, 0.0); m626.setElement(2, 1, 0.0); m626.setElement(2, 2, 1.0);
			m626.scale(den6);
			subElementsTransfMatrices.add(m626);
			
			IMatrix m627 = new IMatrix(3, 3);
			m627.setElement(0, 0, 1.0); m627.setElement(0, 1, 0.0); m627.setElement(0, 2, 1.0);
			m627.setElement(1, 0, 5.0); m627.setElement(1, 1, 5.0); m627.setElement(1, 2, 4.0);
			m627.setElement(2, 0, 0.0); m627.setElement(2, 1, 1.0); m627.setElement(2, 2, 1.0);
			m627.scale(den6);
			subElementsTransfMatrices.add(m627);
			
			IMatrix m628 = new IMatrix(3, 3);
			m628.setElement(0, 0, 1.0); m628.setElement(0, 1, 0.0); m628.setElement(0, 2, 0.0);
			m628.setElement(1, 0, 4.0); m628.setElement(1, 1, 5.0); m628.setElement(1, 2, 4.0);
			m628.setElement(2, 0, 1.0); m628.setElement(2, 1, 1.0); m628.setElement(2, 2, 2.0);
			m628.scale(den6);
			subElementsTransfMatrices.add(m628);
			
			IMatrix m629 = new IMatrix(3, 3);
			m629.setElement(0, 0, 1.0); m629.setElement(0, 1, 0.0); m629.setElement(0, 2, 1.0);
			m629.setElement(1, 0, 4.0); m629.setElement(1, 1, 4.0); m629.setElement(1, 2, 3.0);
			m629.setElement(2, 0, 1.0); m629.setElement(2, 1, 2.0); m629.setElement(2, 2, 2.0);
			m629.scale(den6);
			subElementsTransfMatrices.add(m629);
			
			IMatrix m630 = new IMatrix(3, 3);
			m630.setElement(0, 0, 1.0); m630.setElement(0, 1, 0.0); m630.setElement(0, 2, 0.0);
			m630.setElement(1, 0, 3.0); m630.setElement(1, 1, 4.0); m630.setElement(1, 2, 3.0);
			m630.setElement(2, 0, 2.0); m630.setElement(2, 1, 2.0); m630.setElement(2, 2, 3.0);
			m630.scale(den6);
			subElementsTransfMatrices.add(m630);
			
			IMatrix m631 = new IMatrix(3, 3);
			m631.setElement(0, 0, 1.0); m631.setElement(0, 1, 0.0); m631.setElement(0, 2, 1.0);
			m631.setElement(1, 0, 3.0); m631.setElement(1, 1, 3.0); m631.setElement(1, 2, 2.0);
			m631.setElement(2, 0, 2.0); m631.setElement(2, 1, 3.0); m631.setElement(2, 2, 3.0);
			m631.scale(den6);
			subElementsTransfMatrices.add(m631);
			
			IMatrix m632 = new IMatrix(3, 3);
			m632.setElement(0, 0, 1.0); m632.setElement(0, 1, 0.0); m632.setElement(0, 2, 0.0);
			m632.setElement(1, 0, 2.0); m632.setElement(1, 1, 3.0); m632.setElement(1, 2, 2.0);
			m632.setElement(2, 0, 3.0); m632.setElement(2, 1, 3.0); m632.setElement(2, 2, 4.0);
			m632.scale(den6);
			subElementsTransfMatrices.add(m632);
			
			IMatrix m633 = new IMatrix(3, 3);
			m633.setElement(0, 0, 1.0); m633.setElement(0, 1, 0.0); m633.setElement(0, 2, 1.0);
			m633.setElement(1, 0, 2.0); m633.setElement(1, 1, 2.0); m633.setElement(1, 2, 1.0);
			m633.setElement(2, 0, 3.0); m633.setElement(2, 1, 4.0); m633.setElement(2, 2, 4.0);
			m633.scale(den6);
			subElementsTransfMatrices.add(m633);
			
			IMatrix m634 = new IMatrix(3, 3);
			m634.setElement(0, 0, 1.0); m634.setElement(0, 1, 0.0); m634.setElement(0, 2, 0.0);
			m634.setElement(1, 0, 1.0); m634.setElement(1, 1, 2.0); m634.setElement(1, 2, 1.0);
			m634.setElement(2, 0, 4.0); m634.setElement(2, 1, 4.0); m634.setElement(2, 2, 5.0);
			m634.scale(den6);
			subElementsTransfMatrices.add(m634);
			
			IMatrix m635 = new IMatrix(3, 3);
			m635.setElement(0, 0, 1.0); m635.setElement(0, 1, 0.0); m635.setElement(0, 2, 1.0);
			m635.setElement(1, 0, 1.0); m635.setElement(1, 1, 1.0); m635.setElement(1, 2, 0.0);
			m635.setElement(2, 0, 4.0); m635.setElement(2, 1, 5.0); m635.setElement(2, 2, 5.0);
			m635.scale(den6);
			subElementsTransfMatrices.add(m635);
			
			IMatrix m636 = new IMatrix(3, 3);
			m636.setElement(0, 0, 1.0); m636.setElement(0, 1, 0.0); m636.setElement(0, 2, 0.0);
			m636.setElement(1, 0, 0.0); m636.setElement(1, 1, 1.0); m636.setElement(1, 2, 0.0);
			m636.setElement(2, 0, 5.0); m636.setElement(2, 1, 5.0); m636.setElement(2, 2, 6.0);
			m636.scale(den6);
			subElementsTransfMatrices.add(m636);
			
			break;
			
		case 7: // 49 subelements
			
			double den7 = 1.0 / 7.0;
			
			IMatrix m71 = new IMatrix(3, 3);
			m71.setElement(0, 0, 7.0); m71.setElement(0, 1, 6.0); m71.setElement(0, 2, 6.0);
			m71.setElement(1, 0, 0.0); m71.setElement(1, 1, 1.0); m71.setElement(1, 2, 0.0);
			m71.setElement(2, 0, 0.0); m71.setElement(2, 1, 0.0); m71.setElement(2, 2, 1.0);
			m71.scale(den7);
			subElementsTransfMatrices.add(m71);
			
			IMatrix m72 = new IMatrix(3, 3);
			m72.setElement(0, 0, 6.0); m72.setElement(0, 1, 5.0); m72.setElement(0, 2, 5.0);
			m72.setElement(1, 0, 1.0); m72.setElement(1, 1, 2.0); m72.setElement(1, 2, 1.0);
			m72.setElement(2, 0, 0.0); m72.setElement(2, 1, 0.0); m72.setElement(2, 2, 1.0);
			m72.scale(den7);
			subElementsTransfMatrices.add(m72);
			
			IMatrix m73 = new IMatrix(3, 3);
			m73.setElement(0, 0, 6.0); m73.setElement(0, 1, 5.0); m73.setElement(0, 2, 6.0);
			m73.setElement(1, 0, 1.0); m73.setElement(1, 1, 1.0); m73.setElement(1, 2, 0.0);
			m73.setElement(2, 0, 0.0); m73.setElement(2, 1, 1.0); m73.setElement(2, 2, 1.0);
			m73.scale(den7);
			subElementsTransfMatrices.add(m73);
			
			IMatrix m74 = new IMatrix(3, 3);
			m74.setElement(0, 0, 6.0); m74.setElement(0, 1, 5.0); m74.setElement(0, 2, 5.0);
			m74.setElement(1, 0, 0.0); m74.setElement(1, 1, 1.0); m74.setElement(1, 2, 0.0);
			m74.setElement(2, 0, 1.0); m74.setElement(2, 1, 1.0); m74.setElement(2, 2, 2.0);
			m74.scale(den7);
			subElementsTransfMatrices.add(m74);
			
			IMatrix m75 = new IMatrix(3, 3);
			m75.setElement(0, 0, 5.0); m75.setElement(0, 1, 4.0); m75.setElement(0, 2, 4.0);
			m75.setElement(1, 0, 2.0); m75.setElement(1, 1, 3.0); m75.setElement(1, 2, 2.0);
			m75.setElement(2, 0, 0.0); m75.setElement(2, 1, 0.0); m75.setElement(2, 2, 1.0);
			m75.scale(den7);
			subElementsTransfMatrices.add(m75);
			
			IMatrix m76 = new IMatrix(3, 3);
			m76.setElement(0, 0, 5.0); m76.setElement(0, 1, 4.0); m76.setElement(0, 2, 5.0);
			m76.setElement(1, 0, 2.0); m76.setElement(1, 1, 2.0); m76.setElement(1, 2, 1.0);
			m76.setElement(2, 0, 0.0); m76.setElement(2, 1, 1.0); m76.setElement(2, 2, 1.0);
			m76.scale(den7);
			subElementsTransfMatrices.add(m76);
			
			IMatrix m77 = new IMatrix(3, 3);
			m77.setElement(0, 0, 5.0); m77.setElement(0, 1, 4.0); m77.setElement(0, 2, 4.0);
			m77.setElement(1, 0, 1.0); m77.setElement(1, 1, 2.0); m77.setElement(1, 2, 1.0);
			m77.setElement(2, 0, 1.0); m77.setElement(2, 1, 1.0); m77.setElement(2, 2, 2.0);
			m77.scale(den7);
			subElementsTransfMatrices.add(m77);
			
			IMatrix m78 = new IMatrix(3, 3);
			m78.setElement(0, 0, 5.0); m78.setElement(0, 1, 4.0); m78.setElement(0, 2, 5.0);
			m78.setElement(1, 0, 1.0); m78.setElement(1, 1, 1.0); m78.setElement(1, 2, 0.0);
			m78.setElement(2, 0, 1.0); m78.setElement(2, 1, 2.0); m78.setElement(2, 2, 2.0);
			m78.scale(den7);
			subElementsTransfMatrices.add(m78);
			
			IMatrix m79 = new IMatrix(3, 3);
			m79.setElement(0, 0, 5.0); m79.setElement(0, 1, 4.0); m79.setElement(0, 2, 4.0);
			m79.setElement(1, 0, 0.0); m79.setElement(1, 1, 1.0); m79.setElement(1, 2, 0.0);
			m79.setElement(2, 0, 2.0); m79.setElement(2, 1, 2.0); m79.setElement(2, 2, 3.0);
			m79.scale(den7);
			subElementsTransfMatrices.add(m79);
			
			IMatrix m710 = new IMatrix(3, 3);
			m710.setElement(0, 0, 4.0); m710.setElement(0, 1, 3.0); m710.setElement(0, 2, 3.0);
			m710.setElement(1, 0, 3.0); m710.setElement(1, 1, 4.0); m710.setElement(1, 2, 3.0);
			m710.setElement(2, 0, 0.0); m710.setElement(2, 1, 0.0); m710.setElement(2, 2, 1.0);
			m710.scale(den7);
			subElementsTransfMatrices.add(m710);

			IMatrix m711 = new IMatrix(3, 3);
			m711.setElement(0, 0, 4.0); m711.setElement(0, 1, 3.0); m711.setElement(0, 2, 4.0);
			m711.setElement(1, 0, 3.0); m711.setElement(1, 1, 3.0); m711.setElement(1, 2, 2.0);
			m711.setElement(2, 0, 0.0); m711.setElement(2, 1, 1.0); m711.setElement(2, 2, 1.0);
			m711.scale(den7);
			subElementsTransfMatrices.add(m711);
			
			IMatrix m712 = new IMatrix(3, 3);
			m712.setElement(0, 0, 4.0); m712.setElement(0, 1, 3.0); m712.setElement(0, 2, 3.0);
			m712.setElement(1, 0, 2.0); m712.setElement(1, 1, 3.0); m712.setElement(1, 2, 2.0);
			m712.setElement(2, 0, 1.0); m712.setElement(2, 1, 1.0); m712.setElement(2, 2, 2.0);
			m712.scale(den7);
			subElementsTransfMatrices.add(m712);
			
			IMatrix m713 = new IMatrix(3, 3);
			m713.setElement(0, 0, 4.0); m713.setElement(0, 1, 3.0); m713.setElement(0, 2, 4.0);
			m713.setElement(1, 0, 2.0); m713.setElement(1, 1, 2.0); m713.setElement(1, 2, 1.0);
			m713.setElement(2, 0, 1.0); m713.setElement(2, 1, 2.0); m713.setElement(2, 2, 2.0);
			m713.scale(den7);
			subElementsTransfMatrices.add(m713);
			
			IMatrix m714 = new IMatrix(3, 3);
			m714.setElement(0, 0, 4.0); m714.setElement(0, 1, 3.0); m714.setElement(0, 2, 3.0);
			m714.setElement(1, 0, 1.0); m714.setElement(1, 1, 2.0); m714.setElement(1, 2, 1.0);
			m714.setElement(2, 0, 2.0); m714.setElement(2, 1, 2.0); m714.setElement(2, 2, 3.0);
			m714.scale(den7);
			subElementsTransfMatrices.add(m714);
			
			IMatrix m715 = new IMatrix(3, 3);
			m715.setElement(0, 0, 4.0); m715.setElement(0, 1, 3.0); m715.setElement(0, 2, 4.0);
			m715.setElement(1, 0, 1.0); m715.setElement(1, 1, 1.0); m715.setElement(1, 2, 0.0);
			m715.setElement(2, 0, 2.0); m715.setElement(2, 1, 3.0); m715.setElement(2, 2, 3.0);
			m715.scale(den7);
			subElementsTransfMatrices.add(m715);
			
			IMatrix m716 = new IMatrix(3, 3);
			m716.setElement(0, 0, 4.0); m716.setElement(0, 1, 3.0); m716.setElement(0, 2, 3.0);
			m716.setElement(1, 0, 0.0); m716.setElement(1, 1, 1.0); m716.setElement(1, 2, 0.0);
			m716.setElement(2, 0, 3.0); m716.setElement(2, 1, 3.0); m716.setElement(2, 2, 4.0);
			m716.scale(den7);
			subElementsTransfMatrices.add(m716);
			
			IMatrix m717 = new IMatrix(3, 3);
			m717.setElement(0, 0, 3.0); m717.setElement(0, 1, 2.0); m717.setElement(0, 2, 2.0);
			m717.setElement(1, 0, 4.0); m717.setElement(1, 1, 5.0); m717.setElement(1, 2, 4.0);
			m717.setElement(2, 0, 0.0); m717.setElement(2, 1, 0.0); m717.setElement(2, 2, 1.0);
			m717.scale(den7);
			subElementsTransfMatrices.add(m717);
			
			IMatrix m718 = new IMatrix(3, 3);
			m718.setElement(0, 0, 3.0); m718.setElement(0, 1, 2.0); m718.setElement(0, 2, 3.0);
			m718.setElement(1, 0, 4.0); m718.setElement(1, 1, 4.0); m718.setElement(1, 2, 3.0);
			m718.setElement(2, 0, 0.0); m718.setElement(2, 1, 1.0); m718.setElement(2, 2, 1.0);
			m718.scale(den7);
			subElementsTransfMatrices.add(m718);
			
			IMatrix m719 = new IMatrix(3, 3);
			m719.setElement(0, 0, 3.0); m719.setElement(0, 1, 2.0); m719.setElement(0, 2, 2.0);
			m719.setElement(1, 0, 3.0); m719.setElement(1, 1, 4.0); m719.setElement(1, 2, 3.0);
			m719.setElement(2, 0, 1.0); m719.setElement(2, 1, 1.0); m719.setElement(2, 2, 2.0);
			m719.scale(den7);
			subElementsTransfMatrices.add(m719);
			
			IMatrix m720 = new IMatrix(3, 3);
			m720.setElement(0, 0, 3.0); m720.setElement(0, 1, 2.0); m720.setElement(0, 2, 3.0);
			m720.setElement(1, 0, 3.0); m720.setElement(1, 1, 3.0); m720.setElement(1, 2, 2.0);
			m720.setElement(2, 0, 1.0); m720.setElement(2, 1, 2.0); m720.setElement(2, 2, 2.0);
			m720.scale(den7);
			subElementsTransfMatrices.add(m720);
			
			IMatrix m721 = new IMatrix(3, 3);
			m721.setElement(0, 0, 3.0); m721.setElement(0, 1, 2.0); m721.setElement(0, 2, 2.0);
			m721.setElement(1, 0, 2.0); m721.setElement(1, 1, 3.0); m721.setElement(1, 2, 2.0);
			m721.setElement(2, 0, 2.0); m721.setElement(2, 1, 2.0); m721.setElement(2, 2, 3.0);
			m721.scale(den7);
			subElementsTransfMatrices.add(m721);
			
			IMatrix m722 = new IMatrix(3, 3);
			m722.setElement(0, 0, 3.0); m722.setElement(0, 1, 2.0); m722.setElement(0, 2, 3.0);
			m722.setElement(1, 0, 2.0); m722.setElement(1, 1, 2.0); m722.setElement(1, 2, 1.0);
			m722.setElement(2, 0, 2.0); m722.setElement(2, 1, 3.0); m722.setElement(2, 2, 3.0);
			m722.scale(den7);
			subElementsTransfMatrices.add(m722);
			
			IMatrix m723 = new IMatrix(3, 3);
			m723.setElement(0, 0, 3.0); m723.setElement(0, 1, 2.0); m723.setElement(0, 2, 2.0);
			m723.setElement(1, 0, 1.0); m723.setElement(1, 1, 2.0); m723.setElement(1, 2, 1.0);
			m723.setElement(2, 0, 3.0); m723.setElement(2, 1, 3.0); m723.setElement(2, 2, 4.0);
			m723.scale(den7);
			subElementsTransfMatrices.add(m723);
			
			IMatrix m724 = new IMatrix(3, 3);
			m724.setElement(0, 0, 3.0); m724.setElement(0, 1, 2.0); m724.setElement(0, 2, 3.0);
			m724.setElement(1, 0, 1.0); m724.setElement(1, 1, 1.0); m724.setElement(1, 2, 0.0);
			m724.setElement(2, 0, 3.0); m724.setElement(2, 1, 4.0); m724.setElement(2, 2, 4.0);
			m724.scale(den7);
			subElementsTransfMatrices.add(m724);
			
			IMatrix m725 = new IMatrix(3, 3);
			m725.setElement(0, 0, 3.0); m725.setElement(0, 1, 2.0); m725.setElement(0, 2, 2.0);
			m725.setElement(1, 0, 0.0); m725.setElement(1, 1, 1.0); m725.setElement(1, 2, 0.0);
			m725.setElement(2, 0, 4.0); m725.setElement(2, 1, 4.0); m725.setElement(2, 2, 5.0);
			m725.scale(den7);
			subElementsTransfMatrices.add(m725);
			
			IMatrix m726 = new IMatrix(3, 3);
			m726.setElement(0, 0, 2.0); m726.setElement(0, 1, 1.0); m726.setElement(0, 2, 1.0);
			m726.setElement(1, 0, 5.0); m726.setElement(1, 1, 6.0); m726.setElement(1, 2, 5.0);
			m726.setElement(2, 0, 0.0); m726.setElement(2, 1, 0.0); m726.setElement(2, 2, 1.0);
			m726.scale(den7);
			subElementsTransfMatrices.add(m726);
			
			IMatrix m727 = new IMatrix(3, 3);
			m727.setElement(0, 0, 2.0); m727.setElement(0, 1, 1.0); m727.setElement(0, 2, 2.0);
			m727.setElement(1, 0, 5.0); m727.setElement(1, 1, 5.0); m727.setElement(1, 2, 4.0);
			m727.setElement(2, 0, 0.0); m727.setElement(2, 1, 1.0); m727.setElement(2, 2, 1.0);
			m727.scale(den7);
			subElementsTransfMatrices.add(m727);
			
			IMatrix m728 = new IMatrix(3, 3);
			m728.setElement(0, 0, 2.0); m728.setElement(0, 1, 1.0); m728.setElement(0, 2, 1.0);
			m728.setElement(1, 0, 4.0); m728.setElement(1, 1, 5.0); m728.setElement(1, 2, 4.0);
			m728.setElement(2, 0, 1.0); m728.setElement(2, 1, 1.0); m728.setElement(2, 2, 2.0);
			m728.scale(den7);
			subElementsTransfMatrices.add(m728);
			
			IMatrix m729 = new IMatrix(3, 3);
			m729.setElement(0, 0, 2.0); m729.setElement(0, 1, 1.0); m729.setElement(0, 2, 2.0);
			m729.setElement(1, 0, 4.0); m729.setElement(1, 1, 4.0); m729.setElement(1, 2, 3.0);
			m729.setElement(2, 0, 1.0); m729.setElement(2, 1, 2.0); m729.setElement(2, 2, 2.0);
			m729.scale(den7);
			subElementsTransfMatrices.add(m729);
			
			IMatrix m730 = new IMatrix(3, 3);
			m730.setElement(0, 0, 2.0); m730.setElement(0, 1, 1.0); m730.setElement(0, 2, 1.0);
			m730.setElement(1, 0, 3.0); m730.setElement(1, 1, 4.0); m730.setElement(1, 2, 3.0);
			m730.setElement(2, 0, 2.0); m730.setElement(2, 1, 2.0); m730.setElement(2, 2, 3.0);
			m730.scale(den7);
			subElementsTransfMatrices.add(m730);
			
			IMatrix m731 = new IMatrix(3, 3);
			m731.setElement(0, 0, 2.0); m731.setElement(0, 1, 1.0); m731.setElement(0, 2, 2.0);
			m731.setElement(1, 0, 3.0); m731.setElement(1, 1, 3.0); m731.setElement(1, 2, 2.0);
			m731.setElement(2, 0, 2.0); m731.setElement(2, 1, 3.0); m731.setElement(2, 2, 3.0);
			m731.scale(den7);
			subElementsTransfMatrices.add(m731);
			
			IMatrix m732 = new IMatrix(3, 3);
			m732.setElement(0, 0, 2.0); m732.setElement(0, 1, 1.0); m732.setElement(0, 2, 1.0);
			m732.setElement(1, 0, 2.0); m732.setElement(1, 1, 3.0); m732.setElement(1, 2, 2.0);
			m732.setElement(2, 0, 3.0); m732.setElement(2, 1, 3.0); m732.setElement(2, 2, 4.0);
			m732.scale(den7);
			subElementsTransfMatrices.add(m732);
			
			IMatrix m733 = new IMatrix(3, 3);
			m733.setElement(0, 0, 2.0); m733.setElement(0, 1, 1.0); m733.setElement(0, 2, 2.0);
			m733.setElement(1, 0, 2.0); m733.setElement(1, 1, 2.0); m733.setElement(1, 2, 1.0);
			m733.setElement(2, 0, 3.0); m733.setElement(2, 1, 4.0); m733.setElement(2, 2, 4.0);
			m733.scale(den7);
			subElementsTransfMatrices.add(m733);
			
			IMatrix m734 = new IMatrix(3, 3);
			m734.setElement(0, 0, 2.0); m734.setElement(0, 1, 1.0); m734.setElement(0, 2, 1.0);
			m734.setElement(1, 0, 1.0); m734.setElement(1, 1, 2.0); m734.setElement(1, 2, 1.0);
			m734.setElement(2, 0, 4.0); m734.setElement(2, 1, 4.0); m734.setElement(2, 2, 5.0);
			m734.scale(den7);
			subElementsTransfMatrices.add(m734);
			
			IMatrix m735 = new IMatrix(3, 3);
			m735.setElement(0, 0, 2.0); m735.setElement(0, 1, 1.0); m735.setElement(0, 2, 2.0);
			m735.setElement(1, 0, 1.0); m735.setElement(1, 1, 1.0); m735.setElement(1, 2, 0.0);
			m735.setElement(2, 0, 4.0); m735.setElement(2, 1, 5.0); m735.setElement(2, 2, 5.0);
			m735.scale(den7);
			subElementsTransfMatrices.add(m735);
			
			IMatrix m736 = new IMatrix(3, 3);
			m736.setElement(0, 0, 2.0); m736.setElement(0, 1, 1.0); m736.setElement(0, 2, 1.0);
			m736.setElement(1, 0, 0.0); m736.setElement(1, 1, 1.0); m736.setElement(1, 2, 0.0);
			m736.setElement(2, 0, 5.0); m736.setElement(2, 1, 5.0); m736.setElement(2, 2, 6.0);
			m736.scale(den7);
			subElementsTransfMatrices.add(m736);
			
			IMatrix m737 = new IMatrix(3, 3);
			m737.setElement(0, 0, 1.0); m737.setElement(0, 1, 0.0); m737.setElement(0, 2, 0.0);
			m737.setElement(1, 0, 6.0); m737.setElement(1, 1, 7.0); m737.setElement(1, 2, 6.0);
			m737.setElement(2, 0, 0.0); m737.setElement(2, 1, 0.0); m737.setElement(2, 2, 1.0);
			m737.scale(den7);
			subElementsTransfMatrices.add(m737);
			
			IMatrix m738 = new IMatrix(3, 3);
			m738.setElement(0, 0, 1.0); m738.setElement(0, 1, 0.0); m738.setElement(0, 2, 1.0);
			m738.setElement(1, 0, 6.0); m738.setElement(1, 1, 6.0); m738.setElement(1, 2, 5.0);
			m738.setElement(2, 0, 0.0); m738.setElement(2, 1, 1.0); m738.setElement(2, 2, 1.0);
			m738.scale(den7);
			subElementsTransfMatrices.add(m738);
			
			IMatrix m739 = new IMatrix(3, 3);
			m739.setElement(0, 0, 1.0); m739.setElement(0, 1, 0.0); m739.setElement(0, 2, 0.0);
			m739.setElement(1, 0, 5.0); m739.setElement(1, 1, 6.0); m739.setElement(1, 2, 5.0);
			m739.setElement(2, 0, 1.0); m739.setElement(2, 1, 1.0); m739.setElement(2, 2, 2.0);
			m739.scale(den7);
			subElementsTransfMatrices.add(m739);
			
			IMatrix m740 = new IMatrix(3, 3);
			m740.setElement(0, 0, 1.0); m740.setElement(0, 1, 0.0); m740.setElement(0, 2, 1.0);
			m740.setElement(1, 0, 5.0); m740.setElement(1, 1, 5.0); m740.setElement(1, 2, 4.0);
			m740.setElement(2, 0, 1.0); m740.setElement(2, 1, 2.0); m740.setElement(2, 2, 2.0);
			m740.scale(den7);
			subElementsTransfMatrices.add(m740);
			
			IMatrix m741 = new IMatrix(3, 3);
			m741.setElement(0, 0, 1.0); m741.setElement(0, 1, 0.0); m741.setElement(0, 2, 0.0);
			m741.setElement(1, 0, 4.0); m741.setElement(1, 1, 5.0); m741.setElement(1, 2, 4.0);
			m741.setElement(2, 0, 2.0); m741.setElement(2, 1, 2.0); m741.setElement(2, 2, 3.0);
			m741.scale(den7);
			subElementsTransfMatrices.add(m741);
			
			IMatrix m742 = new IMatrix(3, 3);
			m742.setElement(0, 0, 1.0); m742.setElement(0, 1, 0.0); m742.setElement(0, 2, 1.0);
			m742.setElement(1, 0, 4.0); m742.setElement(1, 1, 4.0); m742.setElement(1, 2, 3.0);
			m742.setElement(2, 0, 2.0); m742.setElement(2, 1, 3.0); m742.setElement(2, 2, 3.0);
			m742.scale(den7);
			subElementsTransfMatrices.add(m742);
			
			IMatrix m743 = new IMatrix(3, 3);
			m743.setElement(0, 0, 1.0); m743.setElement(0, 1, 0.0); m743.setElement(0, 2, 0.0);
			m743.setElement(1, 0, 3.0); m743.setElement(1, 1, 4.0); m743.setElement(1, 2, 3.0);
			m743.setElement(2, 0, 3.0); m743.setElement(2, 1, 3.0); m743.setElement(2, 2, 4.0);
			m743.scale(den7);
			subElementsTransfMatrices.add(m743);
			
			IMatrix m744 = new IMatrix(3, 3);
			m744.setElement(0, 0, 1.0); m744.setElement(0, 1, 0.0); m744.setElement(0, 2, 1.0);
			m744.setElement(1, 0, 3.0); m744.setElement(1, 1, 3.0); m744.setElement(1, 2, 2.0);
			m744.setElement(2, 0, 3.0); m744.setElement(2, 1, 4.0); m744.setElement(2, 2, 4.0);
			m744.scale(den7);
			subElementsTransfMatrices.add(m744);
			
			IMatrix m745 = new IMatrix(3, 3);
			m745.setElement(0, 0, 1.0); m745.setElement(0, 1, 0.0); m745.setElement(0, 2, 0.0);
			m745.setElement(1, 0, 2.0); m745.setElement(1, 1, 3.0); m745.setElement(1, 2, 2.0);
			m745.setElement(2, 0, 4.0); m745.setElement(2, 1, 4.0); m745.setElement(2, 2, 5.0);
			m745.scale(den7);
			subElementsTransfMatrices.add(m745);
			
			IMatrix m746 = new IMatrix(3, 3);
			m746.setElement(0, 0, 1.0); m746.setElement(0, 1, 0.0); m746.setElement(0, 2, 1.0);
			m746.setElement(1, 0, 2.0); m746.setElement(1, 1, 2.0); m746.setElement(1, 2, 1.0);
			m746.setElement(2, 0, 4.0); m746.setElement(2, 1, 5.0); m746.setElement(2, 2, 5.0);
			m746.scale(den7);
			subElementsTransfMatrices.add(m746);
			
			IMatrix m747 = new IMatrix(3, 3);
			m747.setElement(0, 0, 1.0); m747.setElement(0, 1, 0.0); m747.setElement(0, 2, 0.0);
			m747.setElement(1, 0, 1.0); m747.setElement(1, 1, 2.0); m747.setElement(1, 2, 1.0);
			m747.setElement(2, 0, 5.0); m747.setElement(2, 1, 5.0); m747.setElement(2, 2, 6.0);
			m747.scale(den7);
			subElementsTransfMatrices.add(m747);
			
			IMatrix m748 = new IMatrix(3, 3);
			m748.setElement(0, 0, 1.0); m748.setElement(0, 1, 0.0); m748.setElement(0, 2, 1.0);
			m748.setElement(1, 0, 1.0); m748.setElement(1, 1, 1.0); m748.setElement(1, 2, 0.0);
			m748.setElement(2, 0, 5.0); m748.setElement(2, 1, 6.0); m748.setElement(2, 2, 6.0);
			m748.scale(den7);
			subElementsTransfMatrices.add(m748);
			
			IMatrix m749 = new IMatrix(3, 3);
			m749.setElement(0, 0, 1.0); m749.setElement(0, 1, 0.0); m749.setElement(0, 2, 0.0);
			m749.setElement(1, 0, 0.0); m749.setElement(1, 1, 1.0); m749.setElement(1, 2, 0.0);
			m749.setElement(2, 0, 6.0); m749.setElement(2, 1, 6.0); m749.setElement(2, 2, 7.0);
			m749.scale(den7);
			subElementsTransfMatrices.add(m749);
			
			break;
			
		default:
			throw new UnsupportedOperationException("Operation not supported");
		}
		
		return subElementsTransfMatrices;
				
	}
	
}
