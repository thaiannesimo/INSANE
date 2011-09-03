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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing an two-dimensional Heat Transfer analysis model for line elements.
 * Temporary.
 * @author Filipe Emanuel
 * @since July 2011
 */
public class HeatTransfer_Line2D extends HeatTransferAM {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "HeatTransfer_Line2D";
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public int getDominion() {
		return 2;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = { "dT/dx", "dT/dy" };
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "qx", "qy" };
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 2;
	}

	/** {@inheritDoc}*/
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		IMatrix jacobian = new IMatrix(dl.getNumRow(), cN.getNumCol()); 
		jacobian.mul(dl, cN);

		double j = 0;

		for (int i = 0; i < jacobian.getNumCol(); i++) {
			j += jacobian.getElement(0, i) * jacobian.getElement(0, i);
		}

		return Math.sqrt(j);
	}

}
