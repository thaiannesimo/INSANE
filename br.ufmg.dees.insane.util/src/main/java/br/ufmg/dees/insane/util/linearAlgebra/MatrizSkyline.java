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
 * Implementa armazenamento skyline simétrico. Versão alternativa daquela implementada em Bathe.
 * Usa a altura das colunas, ao invés do vetor maxa (max A), de armazenamento contínuo.
 * Nesta versão cada coluna da equação armazena suas linhas em vetor de tamanho variável de acordo com
 * sua altura.
 * @author Daniel de Matos Tavares, Julho 2015.
 */
public class MatrizSkyline extends IMatrix implements Serializable, Cloneable {
	private static final long serialVersionUID = 1L;
	private double[][] matriz;
	private int n;
	private int[] ch;
	
	/**
	 * Cria matriz quadrada armazenada no formato skyline.
	 * @param n número de linhas e colunas.
	 * @param ch vetor de inteiros contendo a altura de cada coluna.
	 */
	public MatrizSkyline(int n, int[] ch) {
		this.n = n;
		this.ch = ch;
		this.setNumCol(n);
		this.setNumRow(n);
		
		matriz = new double[n][];
		for (int i = 0; i < n; i++) {
			matriz[i] = new double[ch[i]];
		}
	}
	
	/**
	 * Construtor de cópia.
	 * @param c matriz a ser copiada.
	 */
	public MatrizSkyline(MatrizSkyline c) {
		this.n = c.getN();
		this.setNumCol(n);
		this.setNumRow(n);
		this.ch = new int[n]; 
		matriz = new double[n][];
		for (int i = 0; i < n; i++) {
			ch[i] = c.getCh()[i];
			matriz[i] = new double[ch[i]];
			for (int j = 0; j < ch[i]; j++) {
				matriz[i][j] = c.getElement(i, j);
			}
		}
	}

	/**
	 * Retorna a dimensão da matriz.
	 * @return n número de linhas e colunas.
	 */
	public int getN() {
		return n;
	}

	/**
	 * Seta a dimensão da matriz.
	 * @param n número de linhas e colunas.
	 */
	public void setN(int n) {
		this.n = n;
	}
	
	/**
	 * Retorna o vetor contendo as alturas das colunas.
	 * @return ch o vetor contendo as alturas das colunas.
	 */
	public int[] getCh() {
		return ch;
	}

	/**
	 * Seta o vetor contendo as alturas das colunas.
	 * @param ch o vetor contendo as alturas das colunas.
	 */
	public void setCh(int[] ch) {
		this.ch = ch;
	}
	
	@Override
	public final double getElement(int row, int column) {
		if ((column - this.ch[column]) >= row || (row - this.ch[row]) >= column) {
//			System.out.println("*** getElement(" + row + "," + column + ") out of the profile ***");
			return 0;
		} else {
			if (row > column) {
				return matriz[row][row - column];
			} else {
				return matriz[column][column - row];			
			}
		}
	}
		
	@Override
	public final void setElement(int row, int column, double value) {
		if ((column - this.ch[column]) >= row || (row - this.ch[row]) >= column) {
				System.out.println("*** Erro em setElement (" + row + "," + column + ") = " + value + " : fora do perfil ***");
				System.exit(-1);
		} else {
			if (row > column) {
				matriz[row][row - column] = value;
			} else {
				matriz[column][column - row] = value;
			}
		}
	}

	/**
	 * Returns the number of columns in this matrix.
	 * @return number of columns in this matrix
	 */
	@Override
	public final int getNumCol() {
		return this.getN();
	}

	/**
	 * Returns the number of rows in this matrix.
	 * @return number of rows in this matrix
	 */
	@Override
	public final int getNumRow() {
		return this.getN();
	}
	
	/**
	 * Sets all the values in this matrix to zero.
	 */
	@Override
	public void setZero() {
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < ch[i]; j++) {
				matriz[i][j] = 0.0;
			}
		}
	}
	
	/**
	 * Cholesky Decomposition: The L SkylineMatrix parameter must have the same size and shape
	 * as this matrix. The skyline matrix L will be overwritten as the triangular matrix is
	 * obtained from the decomposition of this matrix;
	 * @param l The matrix into which the decomposition will be placed.
	 */
	public final void choleskyD(MatrizSkyline l) {
		
		if (this.getN() != l.getN()) {// || this.getCh() != l.getCh()) {
			throw (new MismatchedSizeException("MatrizSkyline.choleskyD() exige matriz quadrada."));
		}

//		l.setZero();

		double det = 1;

		for (int i = 0; i < l.getN(); i++) {
			double sum = 0;
			for (int k = 1; k < l.ch[i]; k++) {
				sum += l.getElement(i, i - k) * l.getElement(i, i - k);
			}
			double t = this.getElement(i, i) - sum;
			det = det * t;
			double r;
			if (t <= 0) {
				throw new SingularMatrixException("MatrizSkyline.choleskyD(): raiz negativa");
			} else {
				l.setElement(i, i, Math.sqrt(t));
				r = 1 / l.getElement(i, i);
			}
					
			for (int j = i + 1; j < l.getN(); j++) {
				if (i > j - ch[j]) {
					sum = 0;
					for (int k = 1; k < Math.min(l.ch[i], l.ch[j]); k++) {
						sum += l.getElement(i, i - k) * l.getElement(j, i - k);
					}
					l.setElement(i, j, (this.getElement(i, j) - sum) * r);
				}
			}
			
		}

		// Avoiding residual numbers problem
		double higher = l.getElement(0, 0);
		double lower = l.getElement(0, 0);
		double division = 0;
		for (int i = 1; i < l.getN(); i++) {
			if (l.getElement(i, i) > higher) {
				higher = l.getElement(i, i);
			}
			if (l.getElement(i, i) < lower) {
				lower = l.getElement(i, i);
			}
		}
		division = lower / higher;
		if (division < 1e-5) {
			throw new SingularMatrixException("MatrizSkyline.choleskyD(): singularidade");
		}

	}
	
	/** {@inheritDoc} */
	@Override
	public Object clone() {
		MatrizSkyline aux = new MatrizSkyline(this);
		return aux;
	}
	
}
