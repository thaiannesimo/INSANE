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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class for modal analysis.
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since February 2005
 */
public abstract class IModal implements Serializable, Cloneable 
{
	/** A vector to store the eigenvalues. */
	protected IVector lambda;

	/** A matrix to store the eigenvectors. */
	protected IMatrix phi;

	/** The first matrix of the modal system A*FI = LAMBDA*B*PHI. */
	protected IMatrix a;

	/** The second matrix of the modal system A*FI = LAMBDA*B*PHI. */
	protected IMatrix b;

	/** The number of eigenvalues to be find. */
	protected int numOfModes;

	/** The precision in solving the eigenproblem. */
	protected double precision;

	/** The number of null eigen values. */
	protected int numOfNullEigenValues;

	/** The deflated matrix. */
	protected IMatrix dynamicMatrix;

	/** The truncation value below which the matrix A will be assumed singular. */
	private double truncationValue = 1e-06;

	/** The standart spectral shift for symetric matrixes. */
	protected byte spectralShift = 0;

	/** The Rayleigh norm to eigenvectors normalization. */
	protected double rayleighNorm;

	/**
	 * Obtains the solution of this modal problem.
	 */
	public abstract void modalSolver();

	/**
	 * Obtains the number of null eigenvalues for this modal problem.
	 */
	protected void numOfNullEigenValues() {
		int i=0;
		while(lambda.getElement(i)==0) {
			i++;
			numOfNullEigenValues++;
		}
	}

	/**
	 * Gets the number of null eigenvalues of this modal problem.
	 */
	public int getNumOfNullEigenValues() {
		return numOfNullEigenValues;
	}

	/** 
	 * Deflates this matrix from the vector aux.<br>
	 * @param aux1 is the eigenvector to be extracted from this.
	 * @param aux2 the matrix to be deflated.
	 * @return the matrix deflated from the given vector.
	 */
	public static IMatrix matrixDeflator(IVector v, IMatrix m) {
		IMatrix dm = new IMatrix(m);
		IMatrix s = new IMatrix(m.getNumRow(), m.getNumCol());
		IVector aux = new IVector(v.getSize());
		aux.mul(v, m);
		m.mul(v, aux);
		m.scale(1/v.dot(aux));
		s.sub(m);
		dm.mul(s);
		return dm;		
	}

	/** 
	 * Calculates the rayleigh ratio.<br>
	 * A and M must have been previously set.
	 * @param v1 the non normalized updated eigenvector.
	 * @param v2 the last step normalized eigenvector.
	 * @return the updated normalized eigenvector.
	 */
	public double rayleighRatio(IVector v1, IVector v2)	{
		IVector aux = new IVector(v1.getSize());
		aux.mul(v1, b);
		rayleighNorm = Math.sqrt(aux.dot(v1));

		return v2.dot(aux)/aux.dot(v1);
	}

	/**
	 * Gets the eigenvectors matrix.<br>
	 * @return fi the eigenvectos for the eigenproplem
	 * */
	public IMatrix getEigenVectors() {
		return phi;
	}

	/**
	 * Gets the eigenvalues vector.
	 * @return lambda the eigenvalues of the eigenproplem
	 */
	public IVector getEigenValues() {
		return lambda;
	}

	/**
	 * Sets the modal problem.
	 * @param aux1 the matrix to be assigned to a.
	 * @param aux2 the matrix to be assigned to b.
	 */
	public void setModalProblem(IMatrix aux1, IMatrix aux2) {
		a = new IMatrix(aux1);
		b = new IMatrix(aux2);
		if(Math.abs(aux1.determinantLU())<truncationValue) {
			a.add(b);
			spectralShift = -1;
			System.out.println("SingularOrNearSingularMatrix");
		}
		dynamicMatrix = new IMatrix(b);		
	}

	/**
	 * Sets the numer of eigenvalues.
	 * @param aux the number of eigenvalues.
	 */
	public void setNumOfModes(int aux) {
		this.numOfModes = aux;
	}

	/**
	 * Gets the number of modes.
	 * @return the number of modes.
	 */
	public int getNumOfModes() {
		return this.numOfModes;
	}

	/**
	 * Sets the precision of this modal solution.
	 * @param aux the precision of this modal solution..
	 */
	public void setPrecision(double aux) {
		this.precision = aux;
	}

	/**
	 * Gets the precision of this modal solution.
	 * @return the precision of this modal solution.
	 */
	public double getPrecision() {
		return this.precision;
	}

	/**
	 * Randomicaly generates the matrix phi.
	 */
	public void randomPhiGenerator()	{
		phi = new IMatrix(a.getNumRow(), numOfModes);
		for(int i=0; i<a.getNumRow(); i++)
			for(int j=0; j<numOfModes; j++)
				phi.setElement(i, j, Math.random());
	}

}