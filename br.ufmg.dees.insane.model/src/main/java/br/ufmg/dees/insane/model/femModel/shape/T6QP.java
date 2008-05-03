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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Plane;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a shape function for the triangular element T6QP.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since June 2004, last modified September 2007
 */
public class T6QP extends NCSTriangular {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IVector n = new IVector(6);
		double n0 = 4.0 * b * b - 3.0 * b;
		double n1 = (5.33333333) * (1.0 - b - a) * b;
		double n2 = 1.0 - a - b - 2.0 * a * (1.0 - a - b) - (1.33333333) * (1.0 - a - b) * b;
		double n3 = 4.0 * a * (1.0 - a - b);
		double n4 = a - (1.33333333) * a * b - 2.0 * a * (1.0 - a - b);
		double n5 = (5.33333333) * a * b;
		
		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);
		n.setElement(3, n3);
		n.setElement(4, n4);
		n.setElement(5, n5);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IMatrix dl = new IMatrix(2, 6);

		//derivatives relateds to xi_1 (a = xi_1 e b = xi_2)
		double dl0 = 0.0;
		double dl1 = (-5.33333333) * b;
		double dl2 = -3.0 + 4.0 * a + (3.33333333) * b;
		double dl3 = 4.0 - 4.0 * b - 8.0 * a;
		double dl4 = -1.0 + (0.6666666) * b + 4.0 * a;
		double dl5 = (5.33333333) * b;
		//derivatives relateds to xi_2 (a = xi_1 e b = xi_2)
		double dl6 = 8.0 * b - 3.0;
		double dl7 = -(10.66666666) * b + (5.33333333) - (5.33333333) * a;
		double dl8 = -(2.33333333) + (3.33333333) * a + (2.66666666) * b;
		double dl9 = -4.0 * a;
		double dl10 = (0.666666) * a;
		double dl11 = (5.33333333) * a;

		//derivatives relateds to xi_1 in line 0 of IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		dl.setElement(0, 3, dl3);
		dl.setElement(0, 4, dl4);
		dl.setElement(0, 5, dl5);
		//derivatives relateds to xi_2 in line 1 of IMatrix
		dl.setElement(1, 0, dl6);
		dl.setElement(1, 1, dl7);
		dl.setElement(1, 2, dl8);
		dl.setElement(1, 3, dl9);
		dl.setElement(1, 4, dl10);
		dl.setElement(1, 5, dl11);

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2, 6);
	
		//natural coordinates of xi_1
		natCoords.setElement(0, 0, 1.0);
		natCoords.setElement(0, 1, 0.75);
		natCoords.setElement(0, 2, 0.0);
		natCoords.setElement(0, 3, 0.0);
		natCoords.setElement(0, 4, 0.0);
		natCoords.setElement(0, 5, 0.75);

		//natural coordinates of xi_2
		natCoords.setElement(1, 0, 0.0);
		natCoords.setElement(1, 1, 0.25);
		natCoords.setElement(1, 2, 1.0);
		natCoords.setElement(1, 3, 0.5);
		natCoords.setElement(1, 4, 0.0);
		natCoords.setElement(1, 5, 0.0);
		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "T6QP";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L3();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new T6QP();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new T6QP();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = { 6 };
		return a;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Plane) {
			return true;
		}
		return false;
	} 
	
}
