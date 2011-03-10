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

import java.awt.Font;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.StringTokenizer;

import javax.swing.JFileChooser;

/**
 * @author phelps - modificado de Teste de autoria de Alexandre
 * 
 */
public class FelicioConversor {

	/**
	 * @param args arguments.
	 */
	public static void main(String[] args) {
		// IMatrix mat = new IMatrix(2, 2);
		// mat.setElement(0, 0, 1.0);
		// mat.setElement(0, 1, 2.0);
		// mat.setElement(1, 0, 2.0);
		// mat.setElement(1, 1, 1.0);
		//
		// IVector vec = new IVector(2);
		// vec.setElement(0, 8);
		// vec.setElement(1, 7);
		//
		// LinearEquationSystems les = new LinearEquationSystems();
		// System.out.println(les.solveLinearSystemCGPC(mat,vec));
		//
		// IVector res = les.getXVector();
		//
		// System.out.println(res);

		// IVector vF = readVector();

		// AQUI COMEÇA FELICIO

		IMatrix mK = readMatrix();
		IVector seqGL = readVector();
		System.out.println("Matriz de entrada do Fel�cio");
		System.out.println(mK);
		System.out.println("Vetor de orienta��o dos graus de liberdade");
		System.out.println(seqGL);
		// System.out.println(vF);
		// LinearEquationSystems ls2 = new LinearEquationSystems();
		// ls2.setAMatrix(mK);
		// ls2.setBVector(vF);
		// n�mero da matriz
		int conta = 0;
		for (int i = 0; i < seqGL.getSize(); i++) {
			if (seqGL.getElement(i) > 0) {
				conta++;
			}
		}
		IMatrix cuuEnrich = new IMatrix(conta * 3 + 2 * ((seqGL.getSize() - conta)), conta * 3 + 2 * ((seqGL.getSize() - conta)));
		cuuEnrich.setZero();

		// INICIO - MONTANDO A MATRIX CUU
		IMatrix cuu = new IMatrix(conta, conta);
		cuu.setZero();
		int contaX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cuu.setElement(contaX - 1, contaY - 1, mK.getElement(d * 6, e * 6));
								}
								if (d * 2 == i && e * 2 != j) {
									cuu.setElement(contaX - 1, contaY - 1, mK.getElement(d * 6, e * 6 + 1));
								}
								if (d * 2 != i && e * 2 == j) {
									cuu.setElement(contaX - 1, contaY - 1, mK.getElement(d * 6 + 1, e * 6));
								}
								if (d * 2 != i && e * 2 != j) {
									cuu.setElement(contaX - 1, contaY - 1, mK.getElement(d * 6 + 1, e * 6 + 1));
								}
							}
						}
						contaY++;
					}
				}
			}
			contaX++;
		}
		/*
		 * int i=0; int contLIN = 0; int a=0; while(i<26){ int b=0; for(int j=0; j<26; j++){
		 * cuu.setElement(i, j, mK.getElement(a,b*6)); cuu.setElement(i+1, j,
		 * mK.getElement(a+1,b*6)); j++; cuu.setElement(i, j, mK.getElement(a,b*6+1));
		 * cuu.setElement(i+1, j, mK.getElement(a+1,b*6+1)); b++; } contLIN++; i=i+2; a=contLIN*6; }
		 */
		// System.out.println("Imprimindo cuu");
		// System.out.println(cuu);
		// FIM - MONTANDO A MATRIX CUU

		// INICIO - MONTANDO A MATRIX CUU-D
		IMatrix cuuD = new IMatrix(conta, conta * 2);
		cuuD.setZero();
		contaX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cuuD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6, e * 6 + 2));
									cuuD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cuuD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6, e * 6 + 4));
									cuuD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cuuD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6 + 1, e * 6 + 2));
									cuuD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 1, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cuuD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6 + 1, e * 6 + 4));
									cuuD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 1, e * 6 + 5));
								}
							}
						}
						contaY++;
						poeY = poeY + 2;
					}
				}
			}
			contaX++;
		}
		// System.out.println("Imprimindo cuuD");
		// System.out.println(cuuD);
		// FIM - MONTANDO A MATRIX CUU-D

		// INICIO - MONTANDO A MATRIX CUU-E
		IMatrix cuuE = new IMatrix(conta * 2, conta);
		cuuE.setZero();
		contaX = 1;
		int poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cuuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 2, e * 6));
									cuuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 3, e * 6));
								}
								if (d * 2 == i && e * 2 != j) {
									cuuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 2, e * 6 + 1));
									cuuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 3, e * 6 + 1));
								}
								if (d * 2 != i && e * 2 == j) {
									cuuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 4, e * 6));
									cuuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 5, e * 6));
								}
								if (d * 2 != i && e * 2 != j) {
									cuuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 4, e * 6 + 1));
									cuuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 5, e * 6 + 1));
								}
							}
						}
						contaY++;
					}
				}
			}
			contaX++;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cuuE");
		// System.out.println(cuuE);
		// FIM - MONTANDO A MATRIX CUU-E

		// INICIO - MONTANDO A MATRIX CUU-B
		IMatrix cuuB = new IMatrix(conta * 2, conta * 2);
		cuuE.setZero();
		contaX = 1;
		poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cuuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 2));
									cuuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 2));
									cuuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 3));
									cuuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cuuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 4));
									cuuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 4));
									cuuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 5));
									cuuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cuuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 2));
									cuuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 2));
									cuuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 3));
									cuuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cuuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 4));
									cuuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 4));
									cuuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 5));
									cuuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 5));
								}
							}
						}
						contaY++;
						poeY = poeY + 2;
					}
				}
			}
			contaX++;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cuuE");
		// System.out.println(cuuE);
		// FIM - MONTANDO A MATRIX CUU-B

		// INICIO - MONTANDO A MATRIX CUP
		IMatrix cup = new IMatrix(conta, seqGL.getSize() - conta);
		cup.setZero();
		contaX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = -1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cup.setElement(contaX - 1, -contaY - 1, mK.getElement(d * 6, e * 6));
								}
								if (d * 2 == i && e * 2 != j) {
									cup.setElement(contaX - 1, -contaY - 1, mK.getElement(d * 6, e * 6 + 1));
								}
								if (d * 2 != i && e * 2 == j) {
									cup.setElement(contaX - 1, -contaY - 1, mK.getElement(d * 6 + 1, e * 6));
								}
								if (d * 2 != i && e * 2 != j) {
									cup.setElement(contaX - 1, -contaY - 1, mK.getElement(d * 6 + 1, e * 6 + 1));
								}
							}
						}
						contaY--;
					}
				}
			}
			contaX++;
		}
		// System.out.println("Imprimindo cup");
		// System.out.println(cup);
		// FIM - MONTANDO A MATRIX CUP

		// INICIO - MONTANDO A MATRIX CUP-D
		IMatrix cupD = new IMatrix(conta, (seqGL.getSize() - conta) * 2);
		cupD.setZero();
		contaX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = -1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cupD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6, e * 6 + 2));
									cupD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cupD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6, e * 6 + 4));
									cupD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cupD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6 + 1, e * 6 + 2));
									cupD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 1, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cupD.setElement(contaX - 1, poeY - 1, mK.getElement(d * 6 + 1, e * 6 + 4));
									cupD.setElement(contaX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 1, e * 6 + 5));
								}
							}
						}
						contaY--;
						poeY = poeY + 2;
					}
				}
			}
			contaX++;
		}
		// System.out.println("Imprimindo cupD");
		// System.out.println(cupD);
		// FIM - MONTANDO A MATRIX CUP-D

		// INICIO - MONTANDO A MATRIX CUP-B
		IMatrix cupB = new IMatrix(conta * 2, (seqGL.getSize() - conta) * 2);
		cuuB.setZero();
		contaX = 1;
		poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = -1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cupB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 2));
									cupB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 2));
									cupB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 3));
									cupB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cupB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 4));
									cupB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 4));
									cupB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 5));
									cupB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cupB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 2));
									cupB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 2));
									cupB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 3));
									cupB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cupB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 4));
									cupB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 4));
									cupB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 5));
									cupB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 5));
								}
							}
						}
						contaY--;
						poeY = poeY + 2;
					}
				}
			}
			contaX++;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cupB");
		// System.out.println(cupB);
		// FIM - MONTANDO A MATRIX CUP - B

		// INICIO - MONTANDO A MATRIX CPU-E
		IMatrix cpuE = new IMatrix((seqGL.getSize() - conta) * 2, conta);
		cpuE.setZero();
		contaX = -1;
		poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cpuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 2, e * 6));
									cpuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 3, e * 6));
								}
								if (d * 2 == i && e * 2 != j) {
									cpuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 2, e * 6 + 1));
									cpuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 3, e * 6 + 1));
								}
								if (d * 2 != i && e * 2 == j) {
									cpuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 4, e * 6));
									cpuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 5, e * 6));
								}
								if (d * 2 != i && e * 2 != j) {
									cpuE.setElement(poeX - 1, contaY - 1, mK.getElement(d * 6 + 4, e * 6 + 1));
									cpuE.setElement(poeX - 1 + 1, contaY - 1, mK.getElement(d * 6 + 5, e * 6 + 1));
								}
							}
						}
						contaY++;
					}
				}
			}
			contaX--;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cpuE");
		// System.out.println(cpuE);
		// FIM - MONTANDO A MATRIX CPU-E

		// INICIO - MONTANDO A MATRIX CPU-B
		IMatrix cpuB = new IMatrix((seqGL.getSize() - conta) * 2, conta * 2);
		cpuB.setZero();
		contaX = -1;
		poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = 1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cpuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 2));
									cpuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 2));
									cpuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 3));
									cpuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cpuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 4));
									cpuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 4));
									cpuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 5));
									cpuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cpuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 2));
									cpuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 2));
									cpuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 3));
									cpuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cpuB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 4));
									cpuB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 4));
									cpuB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 5));
									cpuB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 5));
								}
							}
						}
						contaY++;
						poeY = poeY + 2;
					}
				}
			}
			contaX--;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cpuB");
		// System.out.println(cpuB);
		// FIM - MONTANDO A MATRIX CPU - B

		// INICIO - MONTANDO A MATRIX CUU-B
		IMatrix cppB = new IMatrix((seqGL.getSize() - conta) * 2, (seqGL.getSize() - conta) * 2);
		cppB.setZero();
		contaX = -1;
		poeX = 1;
		for (int i1 = 0; i1 < seqGL.getSize(); i1++) {
			for (int i = 0; i < seqGL.getSize(); i++) {
				if (seqGL.getElement(i) == contaX) {
					int contaY = -1;
					int poeY = 1;
					for (int j1 = 0; j1 < seqGL.getSize(); j1++) {
						for (int j = 0; j < seqGL.getSize(); j++) {
							if (seqGL.getElement(j) == contaY) {
								int d = i / 2;
								int e = j / 2;
								if (d * 2 == i && e * 2 == j) {
									cppB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 2));
									cppB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 2));
									cppB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 3));
									cppB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 3));
								}
								if (d * 2 == i && e * 2 != j) {
									cppB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 2, e * 6 + 4));
									cppB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 3, e * 6 + 4));
									cppB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 2, e * 6 + 5));
									cppB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 3, e * 6 + 5));
								}
								if (d * 2 != i && e * 2 == j) {
									cppB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 2));
									cppB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 2));
									cppB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 3));
									cppB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 3));
								}
								if (d * 2 != i && e * 2 != j) {
									cppB.setElement(poeX - 1, poeY - 1, mK.getElement(d * 6 + 4, e * 6 + 4));
									cppB.setElement(poeX - 1 + 1, poeY - 1, mK.getElement(d * 6 + 5, e * 6 + 4));
									cppB.setElement(poeX - 1, poeY - 1 + 1, mK.getElement(d * 6 + 4, e * 6 + 5));
									cppB.setElement(poeX - 1 + 1, poeY - 1 + 1, mK.getElement(d * 6 + 5, e * 6 + 5));
								}
							}
						}
						contaY--;
						poeY = poeY + 2;
					}
				}
			}
			contaX--;
			poeX = poeX + 2;
		}
		// System.out.println("Imprimindo cppB");
		// System.out.println(cppB);
		// FIM - MONTANDO A MATRIX CPP - B

		cuuEnrich.add(cuu, 0, 0);
		cuuEnrich.add(cuuD, 0, cuu.getNumCol());
		cuuEnrich.add(cuuE, cuu.getNumRow(), 0);
		cuuEnrich.add(cuuB, cuu.getNumRow(), cuu.getNumCol());
		cuuEnrich.add(cupD, 0, cuu.getNumCol() + cuuD.getNumCol());
		cuuEnrich.add(cupB, cuu.getNumRow(), cuu.getNumCol() + cuuD.getNumCol());
		cuuEnrich.add(cpuE, cuu.getNumRow() + cuuE.getNumRow(), 0);
		cuuEnrich.add(cpuB, cuu.getNumRow() + cuuE.getNumRow(), cpuE.getNumCol());
		cuuEnrich.add(cppB, cuu.getNumRow() + cuuE.getNumRow(), cuu.getNumCol() + cuuD.getNumCol());

		IVector vf = new IVector(86);
		vf.setElement(4, -50);

		// /AQUIAQUIAQUI TERMINA

		LinearEquationSystems ls2 = new LinearEquationSystems();
		ls2.setAMatrix(cuuEnrich);
		ls2.setBVector(vf);

		System.out.println(ls2.babuskaSolverWithPCCGDiag(cuuEnrich, vf));
		System.out.println(ls2.getXVector());

		// mK = readMatrix();
		// vf = readVector();
		// ls2.setAMatrix(mK);
		// ls2.setBVector(vf);
		// System.out.println(ls2.solverBabuska_COM_TEMPO(mK,vf));

	}

	/**
	 * This method reads a matrix from a *.dat file.
	 * @return the matrix read
	 */
	public static IVector readVector() {
		// Asks the user the file to be read
		String nomearq = readFile();

		// Reads a done file
		// String nomearq = "E:/Documents and Settings/alexandre/Desktop/matrizes pequenas.dat";

		FileReader fi = null;
		try {
			fi = new FileReader(nomearq);
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		}

		ArrayList<Double> doubleList = new ArrayList<Double>();

		IVector vector = null;
		int size = 0;

		findLineStartingWithString(fi, "%START_VECTOR");
		String line = "";
		@SuppressWarnings("unused")
		int nt = 0;
		while (!line.startsWith("%END_VECTOR")) {
			try {
				line = leLinha(fi);
				StringTokenizer st = new StringTokenizer(line);
				nt = st.countTokens();
				if (!line.startsWith("%END_VECTOR")) {
					size++;
					doubleList.add(Double.parseDouble(st.nextToken()));
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		vector = new IVector(size);
		for (int i = 0; i < vector.getSize(); i++) {
			vector.setElement(i, (Double) doubleList.toArray()[i]);
		}
		return vector;
	}

	/**
	 * This method reads a matrix from a *.dat file.
	 * @return the matrix read
	 */
	public static IMatrix readMatrix() {
		// Asks the user the file to be read
		String nomearq = readFile();

		// Reads a done file
		// String nomearq = "E:/Documents and Settings/alexandre/Desktop/matrizes pequenas.dat";

		FileReader fi = null;
		try {
			fi = new FileReader(nomearq);
		} catch (FileNotFoundException e1) {
			e1.printStackTrace();
		}

		ArrayList<Double> doubleList = new ArrayList<Double>();

		IMatrix matrix = null;
		int nLines = 0;
		int nCols = 0;

		findLineStartingWithString(fi, "%START_MATRIX");
		String line = "";
		int nt = 0;
		while (!line.startsWith("%END_MATRIX")) {
			try {
				line = leLinha(fi);
				StringTokenizer st = new StringTokenizer(line);
				nt = st.countTokens();
				if (!line.startsWith("%END_MATRIX")) {
					nCols = nt;
					for (int c = 0; c < nt; c++) {
						doubleList.add(Double.parseDouble(st.nextToken()));
					}
					nLines++;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		matrix = new IMatrix(nLines, nCols);
		for (int i = 0; i < matrix.getNumCol(); i++) {
			for (int j = 0; j < matrix.getNumCol(); j++) {
				matrix.getMatrix()[i][j] = (Double) doubleList.toArray()[(j + (nCols * i))];
			}
		}
		return matrix;
	}

	/**
	 * This method reads the lines of the file.
	 * @param fi file
	 * @return the line
	 * @throws Exception exception
	 */
	public static String leLinha(FileReader fi) throws Exception {
		try {
			String temp = "";
			int ret = 0;
			char tc;
			boolean achou = false;
			while ((!achou) && (ret != -1)) {
				ret = fi.read();
				if (ret != -1) {
					tc = (char) ret;
					if (tc == '\n') {
						achou = true;
					} else {
						temp += tc;
					}
				}
			}
			return temp;
		} catch (Exception e) {
			String msg = "ERRO DE LEITURA DE DADOS!!!\n" + e.getMessage();
			throw new Exception(msg);
		}
	} // fim de leLinha

	/**
	 * This method finds the line starting with the done parameter.
	 * @param fi file reader
	 * @param s parameter to be found
	 * @return the line
	 */
	public static String findLineStartingWithString(FileReader fi, String s) {
		String temp = "";
		do {
			try {
				temp = leLinha(fi);

			} catch (Exception e) {
				return null;
			}
		} while (!temp.startsWith(s));
		return temp;
	}

	/**
	 * @return string
	 */
	public static String readFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser = new JFileChooser();
		fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
		String path = "";
		int retVal = fileChooser.showDialog(null, "Choose File");
		if (retVal == JFileChooser.APPROVE_OPTION) {
			// Getting the file name
			String s = fileChooser.getSelectedFile().getName();

			// Getting the file extension
			String ext = new String();
			int i = s.lastIndexOf('.');
			if (i > 0 && i < s.length() - 1) {
				ext = s.substring(i + 1).toLowerCase();
			}
			// Comparing the extension
			if (!ext.equals("dat")) {
				s = s + ".dat";
				File file = fileChooser.getSelectedFile();
				// Changing the file in case of no good extensions
				fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
			}
		}
		if (fileChooser.getSelectedFile() != null) {
			path = fileChooser.getSelectedFile().getAbsolutePath();
		}
		fileChooser.setVisible(false);
		fileChooser.setVisible(false);
		return path;
	}

}
