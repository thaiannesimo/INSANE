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

package br.ufmg.dees.insane.util.linearAlgebra;

import java.io.Serializable;
import java.util.Map;

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero.
 * Uses the compressed column storage format.
 * @author Marcella Andrade, Ramon P Silva
 * @since May 2015, last modified June 2015.
 */

public class SparseMatrix  extends IMatrix implements Serializable, Cloneable {
	
	private static final long serialVersionUID = 1L;
	
	private double[] ax;
	private int[] ap;
	private int[] ai;
	private int n;
	private int nnz;
	native double[] SuiteSparseSolver(int[] ap, int[] ai, double[] ax, double[] b, double[] x);
	static {
		System.loadLibrary("stest");
	}
	
	/** 
	 * Sets the number of columns and rows, for a square matrix.
	 * @param n the number of columns and rows.
	 */
	public void setSysOrder(int n) {
		this.n = n;
	}	

	/** 
	 * @return n the number of columns and rows, for a square matrix.
	 */
	public int getSysOrder() {
		return this.n;
	}
	
	/** 
	 * @return NNZ the number of nonzeros entries.
	 */
	public int getNumberOfNonzeros() {
		return nnz;
	}
	
	/** 
	 * @param nz is set as numberOfNonZeros 
	 */
	public void setNumOfNonZeros(int nz) {
		this.nnz = nz;

	}
	
	/**
	 * Sets Ai.
	 * @param ai .
	 */
	public void setAi(int[] ai) {
		this.ai = ai;
	}
	/**
	 * @return the ai
	 */
	public int[] getAi() {
		return ai;
	}

	/**
	 * @return the ax
	 */
	public double[] getAx() {
		return ax;
	}

	/**
	 * @return the ap
	 */
	public int[] getAp() {
		return ap;
	}

	/**
	 * @param ap the ap to set
	 */
	public void setAp(int[] ap) {
		this.ap = ap;
	}

	/**
	 * @param ax the Ax to set
	 */
	public void setAx(double[] ax) {
		this.ax = ax;
	}

	/**
	 * Native sparse solver (umfpack) from the SuiteSparse.
	 * @param b the right hand side vector.
	 * @param x the vector that will store the solution.
	 * @return the solution vector.
	 */
	public double [] sparseSolver(double[] b, double[] x) {
		return SuiteSparseSolver(this.ap, this.ai, this.ax, b, x); 
	}

	/**
	 * Constructs a SparseMatrix from an IMatrix object.
	 * @param a an IMatrix.
	 */
	public SparseMatrix(IMatrix a) {
//		final double ZERO = 1.0e-16;
		this.n = a.getNumCol();
		this.setNumCol(a.getNumCol());
		this.setNumRow(a.getNumRow());
		this.ap = new int[n + 1];
		int count = 0;
		// 
		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) {
//				if (Math.abs(a.getElement(i, j)) > ZERO) {
				if (a.getElement(i, j) != 0.0) {
					count++;
				}

			}
			this.ap[j + 1] = count;
		}
		this.nnz = count;
		this.ai = new int[nnz];
		this.ax = new double [nnz];
		double x;
		//
		count = 0;
		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) {
				x = a.getElement(i, j);
//				if (Math.abs(x) > ZERO) {
				if (x != 0) {
					this.ai[count] = i;
					this.ax[count] = x;
					count++;
				}
			}
		}
	}
	
	/**
	 * Constructs a SparseMatrix.
	 */
	public SparseMatrix() { 
		this.n = 1;
		this.nnz = 1;
		this.setNumCol(n);
		this.setNumRow(n);
	}

	/**
	 * Constructs a SparseMatrix from a data structure previously set.
	 * @param ap The column pointer.
	 * @param ai The row pointer.
	 */
	public SparseMatrix(int[] ap, int[] ai) { 
		this.n = ap.length - 1;
		this.nnz = ai.length;
		this.setNumCol(n);
		this.setNumRow(n);
		this.setAp(ap);
		this.setAi(ai);
		this.setAx(new double[this.nnz]);
	}

	@Override
	public void dump(String msg) {
		Map<String, String> envMap = System.getenv();
		boolean dump = false;
		if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
			dump = true;
		}
		if (dump) {
			System.out.printf("*** Dump of the sparse matrix %s ***\n", msg);
			int i;
			double aij;

			for (int j = 0; j < n; j++) {
//				System.out.printf("col(%d) = %d\n", j, (ap[j + 1] - ap[j]));
				System.out.printf("*** column %d\n", j);
				for (int k = ap[j]; k < ap[j + 1]; k++) {
					i = ai[k];
					aij = ax[k];
					System.out.printf("%2d %2d %31.24E\n", i, j, aij);
					i--;
				}
			}
		}
	}
	
	public void dumps(String msg) {
		Map<String, String> envMap = System.getenv();
		boolean dump = false;
		if (envMap.get("INSANE_DUMP") != null && envMap.get("INSANE_DUMP").toLowerCase().equals("true")) {
			dump = true;
		}
		if (dump) {
			System.out.printf("*** Dump of the sparse matrix %s ***\n", msg);

			for (int j = 0; j < n; j++) {
				System.out.printf("col(%d) = %d: ", j, (ap[j + 1] - ap[j]));
				for (int k = ap[j]; k < ap[j + 1]; k++) {
					System.out.printf(" %d", ai[k]);
				}
				System.out.println();
			}
		}
	}
	
	/**
	 * Performs a binary search in order to locate an index in the sparse data structure.
	 * @param i the row index.
	 * @param low the left index of the search range.
	 * @param high the right index of the search range.
	 * @return the index location in the row pointer ai int[] vector. 
	 * If the row i is outside the range, returns -1.
	 */
	private int binarySearch(int i, int low, int high) {
		int middle = low + (high - low) / 2;
		int imiddle = ai[middle];
		int ilow = ai[low];
		int ihigh = ai[high];
		
		if (i == imiddle && i == ilow && i == ihigh) {
			return middle;
		} else if (i <= imiddle && i >= ilow) {
			return binarySearch(i, low, middle);
		} else if (i >= imiddle && i <= ihigh){
			return binarySearch(i, middle + 1, high);
		} else {
			return -1;
		}
	}

	@Override
	public void setElement(int i, int j, double value) {
		int k = binarySearch(i, ap[j], ap[j + 1] - 1);
		if (k < 0) {
			System.out.printf("*** Error in SparseMatrix:SetElement(%d, %d) ***\n", i, j);
		} else {
			ax[k] = value;
		}
	}

	@Override
	public double getElement(int i, int j) {
		int k = binarySearch(i, ap[j], ap[j + 1] - 1);
		if (k < 0) {
			System.out.printf("*** Error in SparseMatrix:GetElement(%d, %d) ***\n", i, j);
			return 0;
		} else {
			return ax[k];
		}
	}
}


