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
 * @author alexandre
 * 
 */
public class Teste {

//	private String nomearq;

	/**
	 * @param args arguments.
	 */
	public static void main(String[] args) {
		// IMatrix mat = new IMatrix(3, 3);
		// mat.setElement(0, 0, 1.0);
		// mat.setElement(0, 1, 2.0);
		// mat.setElement(0, 2, 3.0);
		// mat.setElement(1, 0, 2.0);
		// mat.setElement(1, 1, 5.0);
		// mat.setElement(1, 2, 8.0);
		// mat.setElement(2, 0, 3.0);
		// mat.setElement(2, 1, 8.0);
		// mat.setElement(2, 2, 9.0);
		//
		//
		// IVector vec = new IVector(3);
		// vec.setElement(0, 1);
		// vec.setElement(1, 2);
		// vec.setElement(2, 3);
		//
		// IVector ui = new IVector(3);
		// vec.setElement(0, 1);
		// vec.setElement(1, 2);
		// vec.setElement(2, 3);
		//
		// LinearEquationSystems les = new LinearEquationSystems();
		// //System.out.println(les.solverX(mat,vec));
		// les.setAMatrix(mat);
		// les.setBVector(vec);
		// les.croutSolver();
		// System.out.println(les.getXVector());

		// System.out.println("Mat" + mat);
		// }//

		// IVector res = les.getXVector();

		// System.out.println(res);
		double t1 = 0; // ------------------------------------
		double start = 0;
		double end = 0; // ------------------------------------

		IMatrix mK = readMatrix();
		// IVector vF = readVector();
		IVector vF = readVector("/home/users/insane/alexandre/Área de Trabalho/sistemas/P5 final.dat");
		// System.out.println(mK);
		// System.out.println(vF);
		LinearEquationSystems ls2 = new LinearEquationSystems();
		ls2.setAMatrix(mK);
		ls2.setBVector(vF);

		start = System.currentTimeMillis(); // -----------------------
		ls2.babuskaSolverWithCholesky(mK, vF);
		end = System.currentTimeMillis(); // -----------------------
		t1 = end - start; // -----------------------
		System.out.println("Tempo do PROCESSO = " + (t1) + " ms."); // -----------------------
		// ls2.solveLinearSystemCGPC(mK,vF);
		System.out.println("U = " + ls2.getXVector());

	}

	/**
	 * This method reads a matrix from a *.dat file.
	 * 
	 * @return the matrix read
	 */
	public static IVector readVector() {
		// Asks the user the file to be read
		String nomearq = readFile();

		// Reads a done file
		// String nomearq =
		// "E:/Documents and Settings/alexandre/Desktop/matrizes pequenas.dat";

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
	 * @param nomearq string
	 * @return the matrix read
	 */
	public static IVector readVector(String nomearq) {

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
	 * 
	 * @return the matrix read
	 */
	public static IMatrix readMatrix() {
		// Asks the user the file to be read
		String nomearq = readFile();

		// Reads a done file
		// String nomearq =
		// "E:/Documents and Settings/alexandre/Desktop/matrizes pequenas.dat";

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
	 * 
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
	 * 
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
	 * @return string.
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
//		fileChooser.disable();
		fileChooser.setVisible(false);
		return path;
	}

}
