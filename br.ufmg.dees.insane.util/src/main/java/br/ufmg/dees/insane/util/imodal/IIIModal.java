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
package br.ufmg.dees.insane.util.imodal;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**A class for inverse iteration modal analysis.
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since February 2005
 */

public class IIIModal extends IModal implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * The Modal Inverse Iteration Solver solves the eigenvalue problem A*PHI = Lambda*B*PHI.<br>
	 * PHI is started with randomic values.
	 * */
	public void modalSolver(){
		lambda = new IVector(numOfModes);
		randomFiGenerator();
		IMatrix LU = new IMatrix(a.getNumRow(), a.getNumCol());
		IVector p = new IVector(a.getNumRow());
		a.LUD(LU, p);

		double dv1 = 0, dv2 = 1;	//deviations

		IVector psl = new IVector(a.getNumRow()); 	//Pseudo Static Load
		IVector phii = new IVector(phi.getNumRow());	//phi(i) vector
		IVector phisa = new IVector(a.getNumRow());	//phi(i) vector one step ahead

		for (int i=0; i<phi.getNumCol(); i++)
		{
			phii.set(phi.getColumn(i));
			while (Math.abs((dv2-dv1)/dv2)>precision)
			{
				psl.mul(dynamicMatrix, phii);
				phisa.LUDBackSolve(LU, psl, p);
				dv1 = dv2;
				dv2 = rayleighRatio(phisa, phii);
				phii.scale(1/rayleighNorm,phisa);
			}

			lambda.setElement(i, dv2+spectralShift);
			phi.setColumn(i, phii);
			if(i!=numOfModes-1)
			{
				this.dynamicMatrix.set(matrixDeflator(phii, dynamicMatrix));
				dv1 = 0;
				dv2 = 1;
			}

		}
	}

}