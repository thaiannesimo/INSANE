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

package br.ufmg.dees.insane.util.linearalgebra;

import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.Map;
import java.time.LocalDateTime; // Import the LocalDateTime class
import java.time.format.DateTimeFormatter; // Import the DateTimeFormatter class

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero. Uses
 * the compressed column storage (CCS) format.
 * 
 * @author Marcella Andrade, Ramon P Silva
 * @since May 2015, last modified July 2015.
 */

public class SparseMatrix extends IMatrix implements Serializable, Cloneable {

	private static final long serialVersionUID = 1L;

	private double[] ax;
	private int[] ap;
	private int[] ai;
	private int n;
	private int nnz;
	private int iCache;
	private int jCache;
	private int kCache;

	private double[] info = new double[90];
	private double[] control = new double[20];

	private static int MAXIT = 1000;
	private static double TOL = 1e-10;

	/**
	 * A native solver based on the SuiteSparse library by Tim Davis. It uses its
	 * umfpack package.
	 * 
	 * @param ap The column pointer, size n+1.
	 * @param ai A vector of integers, size nnz, containing the row pointer within
	 *           each column.
	 * @param ax A vector of doubles, size nnz, containing the value of the sparse
	 *           matrix at the position specified by ap(j), ai(k).
	 * @param b  The right hand side, a vector of doubles with size n.
	 * @param x  The solution vector, size n. The java code should allocate it.
	 * @return x The solution vector.
	 */
	native double[] suiteSparseSolver(int[] ap, int[] ai, double[] ax, double[] b, double[] x);

	/**
	 * A native solver based on the SuiteSparse library by Tim Davis. It uses its
	 * umfpack package.
	 * 
	 * @param ap      The column pointer, size n+1.
	 * @param ai      A vector of integers, size nnz, containing the row pointer
	 *                within each column.
	 * @param ax      A vector of doubles, size nnz, containing the value of the
	 *                sparse matrix at the position specified by ap(j), ai(k).
	 * @param b       The right hand side, a vector of doubles with size n.
	 * @param x       The solution vector, size n. The java code should allocate it.
	 * @param info    The info vector, size 90.
	 * @param control The control vector, size 20.
	 * @return x The solution vector.
	 */
	native double[] suiteSparseSolver2(int[] ap, int[] ai, double[] ax, double[] b, double[] x, double[] info,
			double[] control);

	static {
		System.out.println(System.getProperty("os.name") + "-" + System.getProperty("os.arch"));
		if (System.getProperty("os.name").trim().toLowerCase().contains("windows")) { // Windows
																						// x64
																						// or
																						// x32
			if (System.getProperty("os.arch").trim().toLowerCase().contains("64")) { // x32
																						// libraries
				System.out.println("*** Loading Windows x64 sparse solver classes ***");
				System.loadLibrary("libwinpthread-1");
				System.loadLibrary("libgcc_s_seh-1");
				System.loadLibrary("libgcc_s_sjlj-1");
				System.loadLibrary("libquadmath-0");
				System.loadLibrary("libgfortran-3");
				System.loadLibrary("libopenblas");
				System.loadLibrary("libstest_win64");
				// System.loadLibrary("stest");
			} else { // x32 libraries
				System.out.println("*** Loading Windows x32 sparse solver classes ***");
				System.loadLibrary("libwinpthread-1");
				System.loadLibrary("libgcc_s_sjlj-1");
				System.loadLibrary("libquadmath-0");
				System.loadLibrary("libgfortran-3");
				System.loadLibrary("libopenblas");
				System.loadLibrary("libstest_win32");
			}
		} else { // Linux e MacOs x64
			System.out.println("*** Loading default x64 sparse solver class ***");
			System.loadLibrary("stest");
		}
	}

	/**
	 * Sets the number of columns and rows, for a square matrix.
	 * 
	 * @param n the number of columns and rows.
	 */
	public void setSysOrder(int n) {
		this.n = n;
	}

	/**
	 * getSysOrder.
	 * 
	 * @return n the number of columns and rows, for a square matrix.
	 */
	public int getSysOrder() {
		return this.n;
	}

	/**
	 * getNumberOfNonzeros.
	 * 
	 * @return NNZ the number of nonzeros entries.
	 */
	public int getNumberOfNonzeros() {
		return nnz;
	}

	/**
	 * Sets numberOfNonZeros.
	 * 
	 * @param nz is set as numberOfNonZeros
	 */
	public void setNumOfNonZeros(int nz) {
		this.nnz = nz;

	}

	/**
	 * Sets Ai A vector of integers, size nnz, containing the row pointer within
	 * each column.
	 * 
	 * @param ai .
	 */
	public void setAi(int[] ai) {
		this.ai = ai;
	}

	/**
	 * getAi.
	 * 
	 * @return ai A vector of integers, size nnz, containing the row pointer within
	 *         each column.
	 */
	public int[] getAi() {
		return ai;
	}

	/**
	 * Gets Ax.
	 * 
	 * @return the ax A vector of doubles, size nnz, containing the value of the
	 *         sparse matrix at the position specified by ap(j), ai(k).
	 */
	public double[] getAx() {
		return ax;
	}

	/**
	 * getAp.
	 * 
	 * @return ap The column pointer, size n+1.
	 */
	public int[] getAp() {
		return ap;
	}

	/**
	 * setAp.
	 * 
	 * @param ap The column pointer, size n+1.
	 */
	public void setAp(int[] ap) {
		this.ap = ap;
	}

	/**
	 * setAx.
	 * 
	 * @param ax A vector of doubles, size nnz, containing the value of the sparse
	 *           matrix at the position specified by ap(j), ai(k).
	 */
	public void setAx(double[] ax) {
		this.ax = ax;
	}

	/**
	 * Native sparse solver (umfpack) from the SuiteSparse.
	 * 
	 * @param b the right hand side vector.
	 * @param x the vector that will store the solution.
	 * @return the solution vector.
	 */
	public double[] sparseSolver(double[] b, double[] x) {
		return suiteSparseSolver(this.ap, this.ai, this.ax, b, x);
	}

	/**
	 * Native sparse solver (umfpack) from the SuiteSparse.
	 * 
	 * @param b the right hand side vector.
	 * @param x the vector that will store the solution.
	 * @return the solution vector.
	 */
	public double[] sparseSolver2(double[] b, double[] x) {
		return suiteSparseSolver2(this.ap, this.ai, this.ax, b, x, info, control);
	}

	/**
	 * Returns an estimate of the condition number of this matrix, after solving the
	 * system of equation.
	 * 
	 * @return the condition number of this matrix.
	 */
	// public double getConditionNumber() {
	// return info[67];
	// }

	/**
	 * This method solves a linear system by the Babuska procedure TKT U = TF. The
	 * internal linear systems are solved by the native sparse solver (umfpack).
	 * 
	 * @param f the right hand side vector.
	 * @param x the vector that will store the solution.
	 * @return the solution vector.
	 */
	public double[] babuskaSparseSolver(double[] f, double[] x) {

		SparseMatrix ke = new SparseMatrix(this);
		int n = this.getNumRow();
		double[] tij = new double[n];
		double[] fn = new double[n];
		int i = 0;
		double aii = 0;

		// Compute normalized terms
		try {
			for (i = 0; i < n; i++) {
				aii = ke.getElement(i, i);
				if (aii < 0) {
					throw new Exception();
				} else if (aii > 0) {
					tij[i] = 1.0 / Math.sqrt(aii);
				} else {
					tij[i] = 0;
				}
			}
		} catch (Exception e) {
			System.out.println("babuskaSparseSolver(): element(" + i + "," + i + ")= " + aii);
			System.exit(-1);
		}

		// Normalizes the right hand side vector
		for (i = 0; i < n; i++) {
			fn[i] = f[i] * tij[i];
		}

		// Normalizes this matrix, storing the result into the matrix ke
		for (int j = 0; j < n; j++) {
			for (int k = ap[j]; k < ap[j + 1]; k++) {
				i = ai[k];
				ke.getAx()[k] *= tij[i] * tij[j];
			}
		}

		// Normalized matrix
		SparseMatrix kn = new SparseMatrix(ke);

		// Perturbed matrix
		double babuskaPerturb = 1e-10;
		ke.addPerturbDiag(babuskaPerturb);

		// Setup
		x = ke.sparseSolver(fn, x); // x = ke^-1 fn
		IVector ui = new IVector(x); // u0 = ke^-1 fn
		x = kn.vecMul(x); // x = kn u0
		IVector t = new IVector(x); // t = kn u0
		IVector ri = new IVector(fn); // r0 = fn
		ri.sub(t); // r0 = fn - kn u0
		double eps;
		eps = 1.0 / t.dot(ui); // eps = 1 / (kn u0).u0;

		x = ke.sparseSolver(ri.toDoubleArray(), x); // x = ke^-1 r0
		IVector ei = new IVector(x); // e0 = ke^-1 r0
		x = kn.vecMul(x); // x = kn e0
		t = new IVector(x); // t = kn e0
		eps *= t.dot(ei); // eps = (kn e0).e0 / (kn u0).u0;

		// Iterative refinement
		double babuskaTol = 1e-10;
		while (Math.abs(eps) > babuskaTol) {
			x = kn.vecMul(ei.toDoubleArray()); // x = kn ei
			t = new IVector(x); // t = x
			ri.sub(t); // ri = ri - kn ei
			x = ke.sparseSolver(ri.toDoubleArray(), x); // x = ke^-1 ri
			ei = new IVector(x); // ei = x
			ui.add(ei); // ui = ui + ei
			t = new IVector(kn.vecMul(x)); // t = kn ei
			eps = t.dot(ei); // eps = (kn ei).ei
			x = ui.toDoubleArray(); // x = ui
			t = new IVector(kn.vecMul(x)); // t = kn ui
			eps /= t.dot(ui); // eps = (kn ei).ei / (kn ui).ui;
			System.out.println(" Babuska= " + Math.abs(eps));
		}

		// Solution vector
		for (i = 0; i < n; i++) {
			x[i] = ui.getElement(i) * tij[i];
		}

		// double a = this.getConditionNumber();
		// System.out.println("CN = " + a);

		return x;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @return the condition number of this matrix.
	 * @author ramon 29/07/2019
	 */
	public double getConditionNumberSparse() {
		// return info[67];
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberSparse(this.ap, this.ai, this.ax, n, MAXIT, TOL);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumberSparse() took %d ms\n", (endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @param ncv Parameter that controls the convergence speed of the algorithm.
	 *            Typically a larger ncv means faster convergence, but it may also
	 *            result in greater memory use and more matrix operations in each
	 *            iteration. This parameter must satisfy nev< ncv ≤n, and is advised
	 *            to take ncv ≥ 2⋅nev. nev in this specific implementation is 2 (the
	 *            largest and the smallest eigenvalues).
	 * @return the condition number of this matrix.
	 * @author ramon 03/10/2022
	 */
	public double getConditionNumberSparse(int ncv) {
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberSparse(this.ap, this.ai, this.ax, ncv, MAXIT, TOL);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumberSparse(%d) took %d ms\n", ncv, (endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @param ncv Parameter that controls the convergence speed of the algorithm.
	 *            Typically a larger ncv means faster convergence, but it may also
	 *            result in greater memory use and more matrix operations in each
	 *            iteration. This parameter must satisfy nev< ncv ≤n, and is advised
	 *            to take ncv ≥ 2⋅nev. nev in this specific implementation is 2 (the
	 *            largest and the smallest eigenvalues).
	 * @return the condition number of this matrix.
	 * @author ramon 03/10/2022
	 */
	public double getConditionNumberSparse(int ncv, int nit, double tol) {
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberSparse(this.ap, this.ai, this.ax, ncv, nit, tol);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumberSparse(%d, %d, %g) took %d ms\n", ncv, nit, tol,
				(endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @param ncv   Parameter that controls the convergence speed of the algorithm.
	 *              Typically a larger ncv means faster convergence, but it may also
	 *              result in greater memory use and more matrix operations in each
	 *              iteration. This parameter must satisfy nev< ncv ≤n, and is
	 *              advised to take ncv ≥ 2⋅nev. nev in this specific implementation
	 *              is 2 (the largest and the smallest eigenvalues).
	 * @param nit   The maximum number of iterations.
	 * @param tol   The tolerance.
	 * @param sigma The shift value.
	 * @return the condition number of this matrix.
	 * @author ramon 03/10/2022
	 */
	public double getConditionNumberSparseShift(int ncv, int nit, double tol, double sigma) {
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberSparseShift(this.ap, this.ai, this.ax, ncv, nit, tol, sigma);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumberShift(%d, %d, %g, %g) took %d ms\n", ncv, nit, tol, sigma,
				(endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @param ncv Parameter that controls the convergence speed of the algorithm.
	 *            Typically a larger ncv means faster convergence, but it may also
	 *            result in greater memory use and more matrix operations in each
	 *            iteration. This parameter must satisfy nev< ncv ≤n, and is advised
	 *            to take ncv ≥ 2⋅nev. nev in this specific implementation is 2 (the
	 *            largest and the smallest eigenvalues).
	 * @param nit The maximum number of iterations.
	 * @param tol The tolerance.
	 * @return the condition number of this matrix.
	 * @author ramon 03/10/2022
	 */
	public double getConditionNumberDense(int ncv, int nit, double tol) {
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberDense(this.ap, this.ai, this.ax, ncv, nit, tol);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumberDense(%d, %d, %g) took %d ms\n", ncv, nit, tol,
				(endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * Returns the condition number of this matrix, by calling a native library,
	 * namely, Spectra Lib. A copy of this matrix is used inside the native method.
	 * 
	 * @param ncv   Parameter that controls the convergence speed of the algorithm.
	 *              Typically a larger ncv means faster convergence, but it may also
	 *              result in greater memory use and more matrix operations in each
	 *              iteration. This parameter must satisfy nev< ncv ≤n, and is
	 *              advised to take ncv ≥ 2⋅nev. nev in this specific implementation
	 *              is 2 (the largest and the smallest eigenvalues).
	 * @param nit   The maximum number of iterations.
	 * @param tol   The tolerance.
	 * @param sigma The shift value.
	 * @return the condition number of this matrix.
	 * @author ramon 03/10/2022
	 */
	public double getConditionNumberDenseShift(int ncv, int nit, double tol, double sigma) {
		long startTime = System.currentTimeMillis();
		double condNum = getSpectraConditionNumberDenseShift(this.ap, this.ai, this.ax, ncv, nit, tol, sigma);
		long endTime = System.currentTimeMillis();
		System.out.printf("\ngetSpectraConditionNumbeDenseShift(%d, %d, %g, %g) took %d ms\n", ncv, nit, tol, sigma,
				(endTime - startTime));
		System.out.flush();
		return condNum;
	}

	/**
	 * A native solver based on the Spectra library by. It uses the Eigen package.
	 * 
	 * @param ap  The column pointer, size n+1.
	 * @param ai  A vector of integers, size nnz, containing the row pointer within
	 *            each column.
	 * @param ax  A vector of doubles, size nnz, containing the value of the sparse
	 *            matrix at the position specified by ap(j), ai(k).
	 * @param ncv Parameter that controls the convergence speed of the algorithm.
	 *            Typically a larger ncv means faster convergence, but it may also
	 *            result in greater memory use and more matrix operations in each
	 *            iteration. This parameter must satisfy nev< ncv ≤n, and is advised
	 *            to take ncv ≥ 2⋅nev. nev in this specific implementation is 2 (the
	 *            largest and the smallest eigenvalues).
	 * @param nit The maximum number of iterations.
	 * @param tol The tolerance.
	 * @return The condition number of the input matrix cond =
	 *         abs(largest)/abs(smallest).
	 */
	native double getSpectraConditionNumberSparse(int[] ap, int[] ai, double[] ax, int ncv, int nit, double tol);

	/**
	 * A native eigenvalue solver based on Spectra library. It uses the Eigen
	 * package also. The shift and inverse mode is employed to evaluate the smallest
	 * eigenvalue. For close to zero eigenvalue, sigma = 0 is used.
	 * 
	 * @param n     The system size.
	 * @param Ap    The column pointer, size n+1.
	 * @param Ai    A vector of integers, size nnz, containing the row pointer
	 *              within each column.
	 * @param Ax    A vector of doubles, size nnz, containing the value of the
	 *              sparse matrix at the position specified by Ap(j), Ai(k).
	 * @param ncv   Parameter that controls the convergence speed of the algorithm.
	 *              Typically a larger ncv means faster convergence, but it may also
	 *              result in greater memory use and more matrix operations in each
	 *              iteration. This parameter must satisfy nev< ncv ≤n, and is
	 *              advised to take ncv ≥ 2⋅nev. nev, number of eigenvalues to
	 *              calculate, is 2 in this specific implementation, (the largest
	 *              and the smallest eigenvalues).
	 * @param nit   The maximum number of iterations.
	 * @param tol   The tolerance.
	 * @param sigma The shift value.
	 * @return The condition number of the input matrix cond =
	 *         abs(largest)/abs(smallest).
	 */
	native double getSpectraConditionNumberSparseShift(int[] ap, int[] ai, double[] ax, int ncv, int nit, double tol,
			double sigma);

	/**
	 * A native eigenvalue solver based on Spectra library. It uses the Eigen
	 * package also. The shift and inverse mode is employed to evaluate the smallest
	 * eigenvalue. For close to zero eigenvalue, sigma = 0 is used.
	 * 
	 * @param n   The system size.
	 * @param Ap  The column pointer, size n+1.
	 * @param Ai  A vector of integers, size nnz, containing the row pointer within
	 *            each column.
	 * @param Ax  A vector of doubles, size nnz, containing the value of the sparse
	 *            matrix at the position specified by Ap(j), Ai(k).
	 * @param ncv Parameter that controls the convergence speed of the algorithm.
	 *            Typically a larger ncv means faster convergence, but it may also
	 *            result in greater memory use and more matrix operations in each
	 *            iteration. This parameter must satisfy nev< ncv ≤n, and is advised
	 *            to take ncv ≥ 2⋅nev. nev, number of eigenvalues to calculate, is 2
	 *            in this specific implementation, (the largest and the smallest
	 *            eigenvalues).
	 * @param nit The maximum number of iterations.
	 * @param tol The tolerance.
	 * @return The condition number of the input matrix cond =
	 *         abs(largest)/abs(smallest).
	 */
	native double getSpectraConditionNumberDense(int[] ap, int[] ai, double[] ax, int ncv, int nit, double tol);

	/**
	 * A native eigenvalue solver based on Spectra library. It uses the Eigen
	 * package also. The shift and inverse mode is employed to evaluate the smallest
	 * eigenvalue. For close to zero eigenvalue, sigma = 0 is used.
	 * 
	 * @param n     The system size.
	 * @param Ap    The column pointer, size n+1.
	 * @param Ai    A vector of integers, size nnz, containing the row pointer
	 *              within each column.
	 * @param Ax    A vector of doubles, size nnz, containing the value of the
	 *              sparse matrix at the position specified by Ap(j), Ai(k).
	 * @param ncv   Parameter that controls the convergence speed of the algorithm.
	 *              Typically a larger ncv means faster convergence, but it may also
	 *              result in greater memory use and more matrix operations in each
	 *              iteration. This parameter must satisfy nev< ncv ≤n, and is
	 *              advised to take ncv ≥ 2⋅nev. nev, number of eigenvalues to
	 *              calculate, is 2 in this specific implementation, (the largest
	 *              and the smallest eigenvalues).
	 * @param nit   The maximum number of iterations.
	 * @param tol   The tolerance.
	 * @param sigma The shift value.
	 * @return The condition number of the input matrix cond =
	 *         abs(largest)/abs(smallest).
	 */
	native double getSpectraConditionNumberDenseShift(int[] ap, int[] ai, double[] ax, int ncv, int nit, double tol,
			double sigma);

	static {
		System.out.println(System.getProperty("os.name") + "-" + System.getProperty("os.arch"));
		if (System.getProperty("os.name").trim().toLowerCase().contains("windows")) { // Windows
																						// x64
																						// or
																						// x32
			if (System.getProperty("os.arch").trim().toLowerCase().contains("64")) { // x32
																						// libraries
				System.out.println("*** Loading Windows x64 sparse solver + spectra classes ***");
				System.loadLibrary("libwinpthread-1");
				System.loadLibrary("libgcc_s_seh-1");
				System.loadLibrary("libgcc_s_sjlj-1");
				System.loadLibrary("libquadmath-0");
				System.loadLibrary("libgfortran-3");
				System.loadLibrary("libopenblas");
				System.loadLibrary("libstest_win64");
				System.loadLibrary("libinsanespectrajni");
				// System.loadLibrary("stest");
			} else { // x32 libraries
				System.out.println("*** Loading Windows x32 sparse solver classes ***");
				System.loadLibrary("libwinpthread-1");
				System.loadLibrary("libgcc_s_sjlj-1");
				System.loadLibrary("libquadmath-0");
				System.loadLibrary("libgfortran-3");
				System.loadLibrary("libopenblas");
				System.loadLibrary("libstest_win32");
			}
		} else { // Linux e MacOs x64
			System.out.println("*** Loading default x64 sparse solver + spectra classes ***");
			System.loadLibrary("insanespectrajni");
			System.loadLibrary("stest");
		}
	}

	/**
	 * Multiply this sparse matrix by vector v.
	 * 
	 * @param v given double[] vector.
	 * @return z double[] vector.
	 */
	public double[] vecMul(double[] v) {
		int n = v.length;
		double[] z = new double[n];
		// Multiply this matrix times v
		for (int j = 0; j < n; j++) {
			for (int k = ap[j]; k < ap[j + 1]; k++) {
				int i = ai[k];
				z[i] += this.getAx()[k] * v[j];
			}
		}
		return z;
	}

	/**
	 * Constructs a SparseMatrix from an IMatrix object.
	 * 
	 * @param a an IMatrix.
	 */
	public SparseMatrix(IMatrix a) {
		this.n = a.getNumCol();
		this.setNumCol(a.getNumCol());
		this.setNumRow(a.getNumRow());
		this.ap = new int[n + 1];
		int count = 0;

		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) {
				if (a.getElement(i, j) != 0.0) {
					count++;
				}
			}
			this.ap[j + 1] = count;
		}
		this.nnz = count;
		this.ai = new int[nnz];
		this.ax = new double[nnz];
		double x;

		count = 0;
		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) {
				x = a.getElement(i, j);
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
		this.iCache = -1;
		this.jCache = -1;
		this.kCache = -1;
	}

	/**
	 * Constructs a SparseMatrix from a data structure previously set.
	 * 
	 * @param ap The column pointer, size n+1.
	 * @param ai A vector of integers, size nnz, containing the row pointer within
	 *           each column.
	 */
	public SparseMatrix(int[] ap, int[] ai) {
		this.n = ap.length - 1;
		this.nnz = ai.length;
		this.setNumCol(n);
		this.setNumRow(n);
		this.setAp(ap);
		this.setAi(ai);
		this.setAx(new double[this.nnz]);
		this.iCache = -1;
		this.jCache = -1;
		this.kCache = -1;
	}

	/**
	 * Constructs a SparseMatrix from a data structure previously set.
	 * 
	 * @param ap The column pointer, size n+1.
	 * @param ai A vector of integers, size nnz, containing the row pointer within
	 *           each column.
	 * @param ax A vector of doubles, size nnz, containing the value of the sparse
	 *           matrix at the position specified by ap(j), ai(k).
	 */
	public SparseMatrix(int[] ap, int[] ai, double[] ax) {
		this.n = ap.length - 1;
		this.nnz = ai.length;
		this.setNumCol(n);
		this.setNumRow(n);
		this.setAp(ap);
		this.setAi(ai);
		this.setAx(ax);
		this.iCache = -1;
		this.jCache = -1;
		this.kCache = -1;
	}

	/**
	 * Constructs a copy of SparseMatrix.
	 * 
	 * @param sm A sparse matrix to be copied.
	 */
	public SparseMatrix(SparseMatrix sm) {
		this.n = sm.getSysOrder();
		this.nnz = sm.getNumberOfNonzeros();
		this.setNumCol(n);
		this.setNumRow(n);
		this.ai = new int[nnz];
		this.ap = new int[n + 1];
		this.ax = new double[nnz];
		for (int i = 0; i < nnz; i++) {
			this.ai[i] = sm.getAi()[i];
			this.ax[i] = sm.getAx()[i];
		}
		for (int i = 0; i < (n + 1); i++) {
			this.ap[i] = sm.getAp()[i];
		}
		this.iCache = -1;
		this.jCache = -1;
		this.kCache = -1;
	}

	@Override
	public Object clone() {
		SparseMatrix aux = new SparseMatrix(this);
		return aux;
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
				// System.out.printf("col(%d) = %d (%d,%d)\n", j, (ap[j + 1] - ap[j]),
				// ai[ap[j]], ai[ap[j + 1] - 1]);
				System.out.printf("col(%d): %d\n", j, (ap[j + 1] - ap[j]));
				// System.out.printf("*** column %d\n", j);
				for (int k = ap[j]; k < ap[j + 1]; k++) {
					i = ai[k];
					aij = ax[k];
					System.out.printf("%2d %2d %31.24E\n", i, j, aij);
					i--;
				}
			}
		}
	}

	@Override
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
	 * Performs a binary search in order to locate an index in the sparse data
	 * structure.
	 * 
	 * @param i    the row index.
	 * @param low  the left index of the search range.
	 * @param high the right index of the search range.
	 * @return the index location in the row pointer ai int[] vector. If the row i
	 *         is outside the range, returns -1.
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
		} else if (i >= imiddle && i <= ihigh) {
			return binarySearch(i, middle + 1, high);
		} else {
			return -1;
		}
	}

	/**
	 * Performs a binary search in order to locate an index in the sparse data
	 * structure.
	 * 
	 * @param i    the row index.
	 * @param j    the column index.
	 * @param low  the left index of the search range (inclusive).
	 * @param high the right index of the search range (inclusive).
	 * @return the index location in the row pointer ai int[] vector. Returns -1 if
	 *         entry (i, j) is outside the sparse range.
	 */
	private int binarySearch(int i, int j, int low, int high) {
		// Check cache to avoid performing the same search
		if (iCache == i && jCache == j) {
			return kCache;
		}

		int middle = low + (high - low) / 2;
		int imiddle = ai[middle];
		int ilow = ai[low];
		int ihigh = ai[high];

		if (i == imiddle && i == ilow && i == ihigh) {
			// Sets cache.
			iCache = i;
			jCache = j;
			kCache = middle;
			return middle;
		} else if (i <= imiddle && i >= ilow) {
			return binarySearch(i, j, low, middle);
		} else if (i >= imiddle && i <= ihigh) {
			return binarySearch(i, j, middle + 1, high);
		} else {
			return -1;
		}
	}

	@Override
	public void setElement(int i, int j, double value) {
		int k = binarySearch(i, j, ap[j], ap[j + 1] - 1);
		if (k >= 0) {
			ax[k] = value;
		} else {
			System.out.printf(
					"*** Error in SparseMatrix:SetElement(). Entry (%d, %d) is outside the sparse pattern ***\n", i, j);
			System.out.println("*** Exiting ***");
			System.exit(-1);
		}
	}

	@Override
	public double getElement(int i, int j) {
		int k = binarySearch(i, j, ap[j], ap[j + 1] - 1);
		if (k >= 0) {
			return ax[k];
		} else {
			// System.out.printf("*** Error in SparseMatrix:GetElement(%d, %d) ***\n",
			// i, j);
			return 0;
		}
	}

	/**
	 * Transforms the sparse format to dense format, column major order.
	 */
	private double[] getDense(SparseMatrix sm) {
		double[] dm = new double[n * n];
		int k = 0;
		for (int j = 0; j < n; j++) {
			for (int i = sm.ap[j]; i < sm.ap[j + 1]; i++) {
				dm[sm.ai[k] + j * n] = sm.ax[k];
				k++;
			}
		}
		return dm;
	}

	// Karla doutorado

	public double getNormalizedMatrixAndConditionNumber() {

		SparseMatrix ke = new SparseMatrix(this);
		int n = this.getNumRow();
		double[] tij = new double[n];
		double[] fn = new double[n];
		int i = 0;
		double aii = 0;

		// Compute normalized terms
		try {
			for (i = 0; i < n; i++) {
				aii = ke.getElement(i, i);
				if (aii < 0) {
					throw new Exception();
				} else if (aii > 0) {
					tij[i] = 1.0 / Math.sqrt(aii);
				} else {
					tij[i] = 0;
				}
			}
		} catch (Exception e) {
			System.out.println("babuskaSparseSolver(): element(" + i + "," + i + ")= " + aii);
			System.exit(-1);
		}

		// Normalizes this matrix, storing the result into the matrix ke
		for (int j = 0; j < n; j++) {
			for (int k = ap[j]; k < ap[j + 1]; k++) {
				i = ai[k];
				ke.getAx()[k] *= tij[i] * tij[j];
			}
		}

		// Normalized matrix
		ke.exportSparseMatrix();
		// SparseMatrix kn = new SparseMatrix(ke);
		// double a = kn.getConditionNumberSparse();//(n, n/2, n/5, n/10...)
		// double a = kn.getConditionNumberSparseShift(n, MAXIT, TOL, 0);
		// double a = kn.getConditionNumberSparse(n, MAXIT, TOL);
		// double a = kn.getConditionNumberSparseShift(n, MAXIT, TOL, 0);
		// double a = kn.getConditionNumberDense(n, MAXIT, TOL);
		// double a = kn.getConditionNumberDenseShift(n, MAXIT, TOL, 0);
		// System.out.println("CN = " + a);

		return -1;

	}

	private void exportSparseMatrix() {

		LocalDateTime myDateObj = LocalDateTime.now();
		DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");
		String formattedDate = myDateObj.format(myFormatObj);
		// String fn = "/home/ramon/Documents/insane/karla/matriz" + formattedDate +
		// ".mat";
		String fn = "./matriz" + formattedDate + ".dat";
		String str = "";

		try {
			File file = new File(fn);
			FileWriter fw = new FileWriter(file);
			BufferedWriter out = new BufferedWriter(fw);
			Integer is;
			Double ds;
			for (int j = 0; j < n; j++) {
				for (int k = ap[j]; k < ap[j + 1]; k++) {
					is = ai[k] + 1;
					str = is.toString() + " ";
					is = j + 1;
					str = str + is.toString() + " ";
					ds = ax[k];
					str = str + ds.toString() + "\n";
					out.write(str);
				}
			}
			out.close();
		} catch (IOException e) {
			throw new UnsupportedOperationException(
					"Exception trying to create file in SparseMatrix::exportSparseMatrix.");
		}

	}

	// Karla doutorado
}
