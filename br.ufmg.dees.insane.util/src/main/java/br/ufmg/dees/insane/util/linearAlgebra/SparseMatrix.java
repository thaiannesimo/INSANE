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

/**
 * A double precision, squared, sparse matrix. Numbering begins with zero.
 * Uses the compressed column storage format.
 * @author Marcella Andrade, Ramon P Silva
 * @since May 2015, last modified June 2015.
 */

public class SparseMatrix  {
	private double [] Ax;
	private int [] Ap;
	private int [] Ai;
	private int n;
	private int NNZ;
	native double[] SuiteSparseSolver(int[] Ap, int[] Ai, double[] Ax, double[] b, double[] x);
	static {
		System.loadLibrary("stest");
	}
	
	/** 
	 * Sets n, the number of columns and rows, for a square matrix.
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
		return NNZ;
	}
	
	/** 
	 * @param NZ is set as numberOfNonZeros 
	 */
	public void setNumOfNonZeros(int NZ){
		this.NNZ=NZ;

	}
	public void setAi(int [] ai) {
		this.Ai=ai;
	}
	/**
	 * @return the ai
	 */
	public int [] getAi() {
		return Ai;
	}

	/**
	 * @return the ax
	 */
	public double[] getAx() {
		return Ax;
	}

	/**
	 * @return the ap
	 */
	public int [] getAp() {

		return Ap;
	}

	/**
	 * @param ap the ap to set
	 */
	public void setAp(int [] ap) {
		this.Ap=ap;
	}

	/**
	 * @param ax the Ax to set
	 */
	public void setAx(double [] ax) {
		this.Ax = ax;
	}

	/**
	 * Native sparse solver (umfpack) from the SuiteSparse.
	 * @param b the right hand side vector.
	 * @param x the vector that will store the solution.
	 * @return the solution vector.
	 */
	public double [] sparseSolver(double[] b, double[] x) {
		return SuiteSparseSolver(this.Ap, this.Ai, this.Ax, b, x); 
	}

	/**
	 * Constructs a SparseMatrix from an IMatrix object.
	 * @param A an IMatrix.
	 */
	public SparseMatrix(IMatrix A) {

		this.n = A.getNumCol();
		this.Ap = new int[n + 1];
		int count = 0;
		// 
		for (int j=0; j<n; j++){
			for(int i=0;i<n;i++){
				if(A.getElement(i, j)!=0){
					count++;
				}
			}
			this.Ap[j+1]=count;
		}
		this.NNZ=count;
		this.Ai=new int[NNZ];
		this.Ax=new double [NNZ];
		double x;
		//
		count=0;
		for (int j=0; j<n; j++){
			for(int i=0;i<n;i++){
				x = A.getElement(i, j);
				if(x!=0){
					this.Ai[count]=i;
					this.Ax[count]=x;
					count++;
				}
			}
		}

	}
	
	/**
	 / Constructs a SparseMatrix 
	 * @throws IOException 
	 */
	public SparseMatrix() {//rudo nulo tipo default IMAtrix 
		n=1;
		NNZ=1;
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


