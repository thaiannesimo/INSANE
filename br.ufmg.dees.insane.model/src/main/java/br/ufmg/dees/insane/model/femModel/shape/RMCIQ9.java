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

public class RMCIQ9 extends Q9 implements Colocation, Serializable {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "RMCIQ9";
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getAPT(double[] g, IMatrix cN) {
		IMatrix apt = new IMatrix(2, 24);
		apt.setZero();

		double e = g[0];
		double n = g[1];

		double a = Math.sqrt(3);

		double a1 = 1 + a * e;
		double b1 = 1 - a * e;
		double a2 = 1 + a * n;
		double b2 = 1 - a * n;

		double e1 = e * (1 + e);
		double e2 = 1 - (e * e);
		double e3 = e * (e - 1);

		double n1 = n * (1 + n);
		double n2 = 1 - (n * n);
		double n3 = n * (n - 1);

		double n00 = 0.25 * a1 * n1;
		double n10 = 0.25 * b1 * n1;
		double n20 = 0.5 * a1 * n2;
		double n30 = 0.5 * b1 * n2;
		double n40 = 0.25 * a1 * n3;
		double n50 = 0.25 * b1 * n3;

		double n01 = 0.25 * a2 * e1;
		double n11 = 0.25 * b2 * e1;
		double n21 = 0.5 * a2 * e2;
		double n31 = 0.5 * b2 * e2;
		double n41 = 0.25 * a2 * e3;
		double n51 = 0.25 * b2 * e3;

		apt.setElement(0, 0, n00);
		apt.setElement(0, 2, n10);
		apt.setElement(0, 4, n20);
		apt.setElement(0, 6, n30);
		apt.setElement(0, 8, n40);
		apt.setElement(0, 10, n50);

		apt.setElement(1, 13, n01);
		apt.setElement(1, 15, n11);
		apt.setElement(1, 17, n21);
		apt.setElement(1, 19, n31);
		apt.setElement(1, 21, n41);
		apt.setElement(1, 23, n51);

		return apt;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix samplingPoints() {
		IMatrix sp = new IMatrix(12, 2);
		sp.setZero();

		double a = 1.0 / Math.sqrt(3);

		sp.setElement(0, 0, a);
		sp.setElement(0, 1, 1);
		sp.setElement(1, 0, -a);
		sp.setElement(1, 1, 1);
		sp.setElement(2, 0, a);
		sp.setElement(3, 0, -a);
		sp.setElement(4, 0, a);
		sp.setElement(4, 1, -1);
		sp.setElement(5, 0, -a);
		sp.setElement(5, 1, -1);
		sp.setElement(6, 0, 1);
		sp.setElement(6, 1, a);
		sp.setElement(7, 0, 1);
		sp.setElement(7, 1, -a);
		sp.setElement(8, 1, a);
		sp.setElement(9, 1, -a);
		sp.setElement(10, 0, -1);
		sp.setElement(10, 1, a);
		sp.setElement(11, 0, -1);
		sp.setElement(11, 1, -a);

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
