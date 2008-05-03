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
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * A class representing a shape function for the RMCIQ4 element.
 * @author Samir Silva
 * @since 06/11/06
 */

public class RMCIQ4 extends Q4 implements Colocation, Serializable {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "RMCIQ4";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getAPT(double[] g, IMatrix cN) {
		IMatrix apt = new IMatrix(2, 8);
		apt.setZero();

		double e = g[0];
		double n = g[1];

		apt.setElement(0, 0, (1 - n));
		apt.setElement(0, 4, (1 + n));
		apt.setElement(1, 3, (1 + e));
		apt.setElement(1, 7, (1 - e));

		apt.scale(0.5);

		return apt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix samplingPoints() {
		IMatrix sp = new IMatrix(4, 2);
		sp.setZero();

		sp.setElement(0, 1, -1);
		sp.setElement(1, 0, 1);
		sp.setElement(2, 1, 1);
		sp.setElement(3, 0, -1);

		return sp;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof ReissnerMindlinPlate) {
			return true;
		}
		return false;
	} 
}
