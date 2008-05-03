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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Plane;
import br.ufmg.dees.insane.analysisModel.PolarPlane;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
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

		double n0 = (1 - a - b);
		double n1 = (a);
		double n2 = (b);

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
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Plane
				|| am instanceof PolarPlane
				|| am instanceof ReissnerMindlinPlate) {
			return true;
		}
		return false;
	} 
	
}
