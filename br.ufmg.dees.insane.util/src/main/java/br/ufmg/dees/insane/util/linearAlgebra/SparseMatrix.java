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

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero.
 * Uses the compressed column storage format.
 * @author Marcella Andrade, Ramon P Silva
 * @since May 2015, last modified June 2015.
 */

public class SparseMatrix  extends IMatrix implements Serializable, Cloneable {
	
	private static final long serialVersionUID = 1L;
	
	private double[] ax;
	private int [] ap;
	private int [] ai;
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
		this.n = a.getNumCol();
		this.setNumCol(a.getNumCol());
		this.setNumRow(a.getNumRow());
		this.ap = new int[n + 1];
		int count = 0;
		// 
		for (int j = 0; j < n; j++) {
			for (int i = 0; i < n; i++) {
				if (a.getElement(i, j) != 0) {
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
		n = 1;
		nnz = 1;
		setNumCol(n);
		setNumRow(n);
	}
	
//	/**
//	 / Constructs a copy SparseMatrix with its three information data vector from a SparseMatrix 
//	 * @param SparseMatrix SM
//	 */
//	public SparseMatrix(SparseMatrix SM){
//		int nnz=this.getNumberOfNonzeros();
//		int n=this.getSysOrder();
//		int [] Apcopy= new int[n];
//		int []Aicopy=new int[nnz];
//		double []Axcopy=new double[nnz];
//		this.setAp(Apcopy);
//		this.setAi(Aicopy);
//		this.setAx(Axcopy);
//	}

//	/**
//	 * This constructs a SparseMatrix object from three vectors containing the matrix information.
//	 * @param Ap
//	 * @param Ai
//	 * @param Ax
//	 * @throws IOException
//	 */
//	public SparseMatrix (int [] Ap, int [] Ai, double [] Ax) throws IOException{
//		int n=getSysOrder();
//		int [] Ai2= new int[n];
//		double [] AX2= new double[n*n];
//		for (int j=0; j< n; j++){
//			for(int k=Ap[j];k<Ap[j+1];k++){
//				int i=Ai[k];
//				double x= Ax[i];
//				AX2[n*(j+1)]=x;		
//			}
//		}
//		SparseMatrix SM = new SparseMatrix();
//		SM.setAi(Ai2);
//		SM.setAp(Ap);
//		SM.setAx(AX2);
//
//	}
	
//	/**
//	 * This method reset Ap, Ai and Ax with all elements, zeros and nonzeros.
//	 * Now NNZ is the size of matrix squared 
//	 * 
//	 */
//	public void setFullSM(){
//		double [] AX2= new double[n*n];
//		int [] Ap2= new int[n+1];
//		int [] Ai2= new int[n*n];
//		for (int j=0; j< n; j++){
//			for(int k=Ap[j];k<Ap[j+1];k++){
//				int i=Ai[k];
//				double x= Ax[k];
//				AX2[(n*j)+i]=x;
//			}
//		}
//		for (int i=0; i<=n; i++){
//			Ap2[i]=i*n;
//		}
//		for (int j=0; j<n; j++){
//			for (int i=0; i<n;i++){
//				Ai2[(n*j)+i]=i;
//			}
//		}
//
//		NNZ=n*n;
//		this.setAi(Ai2);
//		this.setAp(Ap2);
//		this.setAx(AX2);
//
//	}

} 


