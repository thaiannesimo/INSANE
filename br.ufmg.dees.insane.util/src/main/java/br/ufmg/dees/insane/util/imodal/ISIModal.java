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

/**A class for modal analysis.
* @author Leibnitz Germanio, Roque Pitangueira
* @since February 2005
*/
public class ISIModal extends IModal implements java.io.Serializable {
	
	private static final long serialVersionUID = 1L;

	/** The Inverse Iteration problem of this Subspace problem. */
	private IIIModal myIIIModal = new IIIModal();
	
	/** The extended subspace number of modes. */
	private int extendedNumOfModes;
	
	/**
	 * Solves the eigenproblem <i>A*phi=B*phi</i><br> using the Modal Sub-Space Iteration.<br>
	 * PHI is started with randomic values.
	 */

	public void modalSolver() {		
		IMatrix LU = new IMatrix(a.getNumRow(), a.getNumCol());
		IVector p = new IVector(a.getNumRow());
		a.LUD(LU,p);
				
		if(numOfModes<3 && 2*numOfModes<=a.getNumRow())
			extendedNumOfModes = 2*numOfModes;
		else if(numOfModes+3<=a.getNumRow())
			extendedNumOfModes = 3+numOfModes;
		else
			extendedNumOfModes = numOfModes;
		
		lambda = new IVector(extendedNumOfModes);
		
		IMatrix q = new IMatrix(extendedNumOfModes, extendedNumOfModes);	//subspace eigenvector
		IMatrix aux;
		IVector phii = new IVector(a.getNumRow()); 	//current phi column being calculated
		IMatrix psl = new IMatrix(a.getNumRow(), extendedNumOfModes);		//pseudo static load
		IMatrix sa = new IMatrix(extendedNumOfModes, extendedNumOfModes);	//subspace a matrix
		IMatrix sb = new IMatrix(extendedNumOfModes, extendedNumOfModes);	//subspace b matrix
		double calculatedPrecision = 1;
		lambda.setElement(0, 1);
		this.randomFiGenerator();
	
		while (calculatedPrecision>precision) {
			psl.mul(b, phi);
			for (int i=0; i<extendedNumOfModes; i++) {		
				phii.LUDBackSolve(LU, psl.getColumn(i), p);
				phi.setColumn(i, phii); 
			}
			aux = new IMatrix(b.getNumRow(), extendedNumOfModes);
			aux.mul(a, phi);
			sa.mulTransposeLeft(phi, aux); 
			aux.mul(b, phi);
			sb.mulTransposeLeft(phi, aux);
			
			//Creates an instance of the Inverse Iteration Modal to obtain the inverse iteration solution
			this.myIIIModal.setModalProblem(sa, sb);
			this.myIIIModal.setNumOfModes(extendedNumOfModes);
			this.myIIIModal.setPrecision(precision);
									
			myIIIModal.modalSolver();
			aux = new IMatrix(myIIIModal.getEigenVectors());
			q.set(myIIIModal.getEigenVectors());
			
			calculatedPrecision = Math.abs((lambda.getElement(0)-myIIIModal.getEigenValues().getElement(0))/lambda.getElement(0));
			for(int i=1; i<extendedNumOfModes; i++)
				if(calculatedPrecision<Math.abs((lambda.getElement(i)-myIIIModal.getEigenValues().getElement(i))/lambda.getElement(i)))
					calculatedPrecision = Math.abs((lambda.getElement(i)-myIIIModal.getEigenValues().getElement(i))/lambda.getElement(i));
			
			lambda.set(myIIIModal.getEigenValues());		
			aux = new IMatrix(phi);
			phi.mul(aux, q);
		}
		
		for(int i=0; i<extendedNumOfModes; i++)
			lambda.setElement(i, myIIIModal.getEigenValues().getElement(i)+spectralShift);
		
		phi.trim(a.getNumRow(), numOfModes);
		lambda.setSize(numOfModes);
		this.numOfNullEigenValues();
	}

	/**
	 * Randomicaly generates the matrix phi.
	 */
	public void randomPHiGenerator()	{
		phi = new IMatrix(a.getNumRow(), extendedNumOfModes);
		for(int i=0; i<a.getNumRow(); i++)
			for(int j=0; j<extendedNumOfModes; j++)
				phi.setElement(i, j, Math.random());
	}

}