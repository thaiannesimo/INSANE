/* INSANE - Interactive Structural Analysis Environment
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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a shape function for quadrilateral element Q12.
 * @author
 * @since
 */
public class Q12 extends NCSQuadrilateral implements Serializable {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];
				
		IVector n = new IVector(12);
		
		System.out.println(a);
		System.out.println(b);
		
		double n0 = (1/32) * (1 - a) * (1 - b) * (9 * (a * a + b * b) - 10);
		double n1 = ((9/32) * (1 - b) * (1 - a * a) * (1 - 3 * a));
		double n2 = ((9/32) * (1 - b) * (1 - a * a) * (1 + 3 * a));
		double n3 = ((1/32) * (1 + a) * (1 - b) * (9 * (a * a + b * b) - 10));
		double n4 = ((9/32) * (1 + a) * (1 - b * b) * (1 - 3 * b));
		double n5 = ((9/32) * (1 + a) * (1 - b * b) * (1 + 3 * b));
		double n6 = ((1/32) * (1 + a) * (1 + b) * (9 * (a * a + b * b) - 10));
		double n7 = ((9/32) * (1 + b) * (1 - a * a) * (1 + 3 * a));
		double n8 = ((9/32) * (1 + b) * (1 - a * a) * (1 - 3 * a));
		double n9 = ((1/32) * (1 - a) * (1 + b) * (9 * (a * a + b * b) - 10));
		double n10 = ((9/32) * (1 - a) * (1 - b * b) * (1 + 3 * b));
		double n11 = ((9/32) * (1 - a) * (1 - b * b) * (1 - 3 * b));
		
		
		System.out.println("Funções de forma:");
		System.out.println(n0);
		System.out.println(n1);
		System.out.println(n2);
		System.out.println(n3);
		System.out.println(n4);
		System.out.println(n5);
		System.out.println(n6);
		System.out.println(n7);
		System.out.println(n8);
		System.out.println(n9);
		System.out.println(n10);
		System.out.println(n11);
		System.out.println("----------------------------------");

		
		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);
		n.setElement(3, n3);
		n.setElement(4, n4);
		n.setElement(5, n5);
		n.setElement(6, n6);
		n.setElement(7, n7);
		n.setElement(8, n8);
		n.setElement(9, n9);
		n.setElement(10, n10);
		n.setElement(11, n11);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IMatrix dl = new IMatrix(2, 12);

		//derivadas em relacao a xi (a = xi e b = eta)
		double dl0 = (0.25) * (1 - b) * ((2 * a) + b);
		double dl1 = (-1) * (1 - b) * (a);
		double dl2 = (0.25) * (1 - b) * ((2 * a) - b);
		double dl3 = (0.5) * (1 - (b * b));
		double dl4 = (0.25) * (1 + b) * ((2 * a) + b);
		double dl5 = (-1) * (1 + b) * (a);
		double dl6 = (0.25) * (1 + b) * ((2 * a) - b);
		double dl7 = (-0.5) * (1 - (b * b));
		double dl8 = (0.25) * (1 - a) * (a + (2 * b));
		double dl9 = (-0.5) * (1 - (a * a));
		double dl10 = (-0.25) * (1 + a) * (a - (2 * b));
		double dl11 = (-1) * (1 + a) * (b);
		//derivadas em relacao a eta (a = xi e b = eta)
		double dl12 = (0.25) * (1 + a) * (a + (2 * b));
		double dl13 = (0.5) * (1 - (a * a));
		double dl14 = (-0.25) * (1 - a) * (a - (2 * b));
		double dl15 = (-1) * (1 - a) * (b);
		double dl16 = (-1) * (1 - a) * (b);
		double dl17 = (-1) * (1 - a) * (b);
		double dl18 = (-1) * (1 - a) * (b);
		double dl19 = (-1) * (1 - a) * (b);
		double dl20 = (-1) * (1 - a) * (b);
		double dl21 = (-1) * (1 - a) * (b);
		double dl22 = (-1) * (1 - a) * (b);
		double dl23 = (-1) * (1 - a) * (b);


		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		dl.setElement(0, 3, dl3);
		dl.setElement(0, 4, dl4);
		dl.setElement(0, 5, dl5);
		dl.setElement(0, 6, dl6);
		dl.setElement(0, 7, dl7);
		dl.setElement(0, 8, dl8);
		dl.setElement(0, 9, dl9);
		dl.setElement(0, 10, dl10);
		dl.setElement(0, 11, dl11);

		//derivadas em relacao a eta na linha 1 da IMatrix
		dl.setElement(1, 0, dl12);
		dl.setElement(1, 1, dl13);
		dl.setElement(1, 2, dl14);
		dl.setElement(1, 3, dl15);
		dl.setElement(1, 4, dl16);
		dl.setElement(1, 5, dl17);
		dl.setElement(1, 6, dl18);
		dl.setElement(1, 7, dl19);
		dl.setElement(1, 8, dl20);
		dl.setElement(1, 9, dl21);
		dl.setElement(1, 10, dl22);
		dl.setElement(1, 11, dl23);


		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2, 12);

		//coordenadas naturais de xi
		natCoords.setElement(0, 0, -1);
		natCoords.setElement(0, 1, -1/2);
		natCoords.setElement(0, 2, 1/2);
		natCoords.setElement(0, 3, 1);
		natCoords.setElement(0, 4, 1);
		natCoords.setElement(0, 5, 1);
		natCoords.setElement(0, 6, 1);
		natCoords.setElement(0, 7, 1/2);
		natCoords.setElement(0, 8, -1/2);
		natCoords.setElement(0, 9, -1);
		natCoords.setElement(0, 10, -1);
		natCoords.setElement(0, 11, -1);


		//coodenadas naturais de eta
		natCoords.setElement(1, 0, -1);
		natCoords.setElement(1, 1, -1);
		natCoords.setElement(1, 2, -1);
		natCoords.setElement(1, 3, -1);
		natCoords.setElement(1, 4, -1/2);
		natCoords.setElement(1, 5, 1/2);
		natCoords.setElement(1, 6, 1);
		natCoords.setElement(1, 7, 1);
		natCoords.setElement(1, 8, 1);
		natCoords.setElement(1, 9, 1);
		natCoords.setElement(1, 10, 1/2);
		natCoords.setElement(1, 11, -1/2);


		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "Q12";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {           // DUVIDA
		return new L4();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q12();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new Q12();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {           // DUVIDA
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {           // DUVIDA
		int[] a = {4, 4};
		return a;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 12;
	}
	
	/** {@inheritDoc} */
	public int getNumberOfNaturalCoords() {
		return 2;
	}
	
}
