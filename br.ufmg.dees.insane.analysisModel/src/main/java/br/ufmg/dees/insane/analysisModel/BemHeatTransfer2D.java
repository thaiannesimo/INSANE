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

package br.ufmg.dees.insane.analysisModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing an two-dimensional Heat Transfer analysis model for line elements.
 * @author Filipe Emanuel
 * @since August 2011 */
public class BemHeatTransfer2D extends BemAnalysisModel {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	public String getLabel() {
		return "BemPlaneHeatTransfer";
	}

	/** {@inheritDoc} */
	public int getDominion() {
		return 2;
	}

	/** {@inheritDoc} */
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("T");
		return spv;
	}

	/** {@inheritDoc}*/
	public ArrayList<StringPointValues> getDOFLabels(int n) {
		ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
		StringPointValues spv = this.getDOFLabels();
		for (int i = 0; i < n; i++) {
			al.add(i, spv);
		}
		return al;
	}

	/** {@inheritDoc} */
	public int getNumberOfInternalVariables() {
		return 1;
	}

	/** {@inheritDoc} */
	public int getNumberOfDualInternalVariables() {
		return 1;
	}

	/** {@inheritDoc} */
	public int getNumberOfDOF(int n) {
		return 1 * n;
	}

	/** {@inheritDoc}*/
	public IVector getNormal(IMatrix derivedShapeFunction, IMatrix cartesianNodalCoordsMatrix) {

		if (cartesianNodalCoordsMatrix.getNumRow() == 1) {

			IVector vNormal = new IVector(2);
			return vNormal;

		} else {


			IMatrix tangentVectors = derivedShapeFunction.mul2(cartesianNodalCoordsMatrix);
			IVector vNormal = new IVector(2);
			vNormal.setElement(0, tangentVectors.getElement(0, 1));
			vNormal.setElement(1, -tangentVectors.getElement(0, 0));
			vNormal.scale(1 / vNormal.norm());
			return vNormal;

		}
	}

	/** {@inheritDoc}*/
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {

		IMatrix jacobian;

		switch (dl.getNumRow()) {

		case 1:

			if (cN.getNumRow() == 1) {

				return 1.0;

			} else {				

				jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
				jacobian.mul(dl, cN);
				double j = 0;
				for (int i = 0; i < jacobian.getNumCol(); i++) {
					j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
				}		
				return Math.sqrt(j);

			}

		case 2:

			jacobian = dl.mul2(cN);
			double detJ = jacobian.determinantLU();
			return detJ;

		default:
			throw new UnsupportedOperationException("Operation not supported");

		}

	}



}
