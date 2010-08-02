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
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JFileChooser;

import no.uib.cipr.matrix.DenseVector;
import no.uib.cipr.matrix.Matrix;
import no.uib.cipr.matrix.Vector;
import no.uib.cipr.matrix.sparse.CG;
import no.uib.cipr.matrix.sparse.CompDiagMatrix;
import no.uib.cipr.matrix.sparse.CompRowMatrix;
import no.uib.cipr.matrix.sparse.DiagonalPreconditioner;
import no.uib.cipr.matrix.sparse.ICC;
import no.uib.cipr.matrix.sparse.IterativeSolverNotConvergedException;
import no.uib.cipr.matrix.sparse.Preconditioner;
import no.uib.cipr.matrix.sparse.SparseVector;


/**
 * A class to test the solver methods used to solve linear equation systems.
 * @author Alexandre Lopes dos Santos
 * @since June 2010
 */
public class TestedeDesempenho {

	private LinearEquationSystems linearEquationSystem;
	private long ti, tf, tempo;
	private PrintStream text;
	private double[] tSol1, tSol2;
	private IVector sol1;
	private IVector sol2;
	private Vector solMTJ1;
	private Vector solMTJ2;
	private int cont;
	private int nTests;


	/**
	 * Constructs an object Teste de Desempenho and initializes it with the given 
	 * Linear Equation System. The solver will be tested on this system.
	 * @param system Linear Equation System to be tested
	 * @throws FileNotFoundException .
	 */
	public TestedeDesempenho(LinearEquationSystems system) throws FileNotFoundException {
		this.linearEquationSystem = system;
		solMTJ1 = new DenseVector(linearEquationSystem.getBVector().getSize());
		solMTJ2 = new DenseVector(linearEquationSystem.getBVector().getSize());
		cont = 1;
		initText();
		nTests = 5;
		tSol1 = new double[nTests];
		tSol2 = new double[nTests];
		System.out.println("Criou o objeto!");
	}

	/**
	 * This method compares the Cholesky method with the Crout method.
	 */
	public void testeCholeskyXCrout() {

		for (int i = 0; i < nTests; i++) {
			start();
			sol1 = linearEquationSystem.choleskySolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol1[i] = tempo;
		}

		for (int i = 0; i < nTests; i++) {
			start();
			sol2 = linearEquationSystem.croutSolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol2[i] = tempo;
		}

		try {
			writeData(tSol1, tSol2, "Cholesky", "Crout");
			writeMeanTime(tSol1, tSol2);
			writeEnergy(sol1, sol2);
			writeComparation(sol1, sol2);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}


	/**
	 * This method compares the Cholesky method with the preconditioned Conjugate Gradients method.
	 */
	public void testeCholeskyXGradientesPC() {

		for (int i = 0; i < nTests; i++) {
			start();
			sol1 = linearEquationSystem.choleskySolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol1[i] = tempo;
		}

		for (int i = 0; i < nTests; i++) {
			start();
			sol2 = linearEquationSystem.preconditionedConjugateGradientsSolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol2[i] = tempo;
		}

		try {
			writeData(tSol1, tSol2, "Cholesky", "Gradientes ISN");
			writeMeanTime(tSol1, tSol2);
			writeEnergy(sol1, sol2);
			writeComparation(sol1, sol2);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This method compares the preconditioned Conjugate gradients method with the Conjugate 
	 * Gradients method (non conjugate) of the MTJ pakage.
	 * @throws IterativeSolverNotConvergedException . 
	 */
	public void testeGradientesPCXGradientesMTJ() throws IterativeSolverNotConvergedException {
		
		Matrix k = new CompDiagMatrix(linearEquationSystem.getAMatrix().getNumCol(), linearEquationSystem.getAMatrix().getNumCol());
		SparseVector b = new SparseVector(linearEquationSystem.getBVector().getSize());
		iMatrixToMatrix(linearEquationSystem.getAMatrix(), k);
		iVectorToVector(linearEquationSystem.getBVector(), b);

		DenseVector x = new DenseVector(linearEquationSystem.getBVector().getSize());
		CG sist = new CG(x);
		//---------------------

		for (int i = 0; i < nTests; i++) {
			start();
			sol1 = linearEquationSystem.preconditionedConjugateGradientsSolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol1[i] = tempo;
		}

		for (int i = 0; i < nTests; i++) {
			start();
			solMTJ1 = sist.solve(k, b, x);
			end();
			tSol2[i] = tempo;
		}

		try {
			writeData(tSol1, tSol2, "Gradientes ISN", "CG, MTJ");
			writeMeanTime(tSol1, tSol2);
			writeIterations(linearEquationSystem, sist);
			writeEnergy(sol1, solMTJ1);
			writeComparation(sol1, solMTJ1);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This method compares the preconditioned Conjugate Gradients method 
	 * with the same one used in the MTJ package.
	 * @throws IterativeSolverNotConvergedException . 
	 */
	public void testeGradientesPCXGradientesMTJ_PC_Jacobi() throws IterativeSolverNotConvergedException {

		Matrix k = new CompDiagMatrix(linearEquationSystem.getAMatrix().getNumCol(), linearEquationSystem.getAMatrix().getNumCol());
		SparseVector b = new SparseVector(linearEquationSystem.getBVector().getSize());
		iMatrixToMatrix(linearEquationSystem.getAMatrix(), k);
		iVectorToVector(linearEquationSystem.getBVector(), b);

		DenseVector x = new DenseVector(linearEquationSystem.getBVector().getSize());
		CG sist = new CG(x);
		//Matrix precondition:
		DiagonalPreconditioner m = new DiagonalPreconditioner(linearEquationSystem.getAMatrix().getNumCol());
		m.setMatrix(k);
		sist.setPreconditioner(m);
		//---------------------

		for (int i = 0; i < nTests; i++) {
			start();
			sol1 = linearEquationSystem.preconditionedConjugateGradientsSolver(linearEquationSystem.getAMatrix(), linearEquationSystem.getBVector());
			end();
			tSol1[i] = tempo;
		}

		for (int i = 0; i < nTests; i++) {
			start();
			solMTJ1 = sist.solve(k, b, x);
			end();
			tSol2[i] = tempo;

		}


		try {
			writeData(tSol1, tSol2, "Gradientes ISN", "CG, MTJ - Jacobi");
			writeMeanTime(tSol1, tSol2);
			writeIterations(linearEquationSystem, sist);
			writeEnergy(sol1, solMTJ1);
			writeComparation(sol1, solMTJ1);

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This method compares the preconditioned Conjugate Gradients method 
	 * with the same one used in the MTJ package.
	 * @throws IterativeSolverNotConvergedException . 
	 */
	public void testeGradientesMTJ_PC_JacobiXGradientesMTJ_PC_ICP() throws IterativeSolverNotConvergedException {

		Matrix k = new CompDiagMatrix(linearEquationSystem.getAMatrix().getNumCol(), linearEquationSystem.getAMatrix().getNumCol());
		SparseVector b = new SparseVector(linearEquationSystem.getBVector().getSize());
		iMatrixToMatrix(linearEquationSystem.getAMatrix(), k);
		iVectorToVector(linearEquationSystem.getBVector(), b);
		
		DenseVector x = new DenseVector(linearEquationSystem.getBVector().getSize());
		CG sist = new CG(x);
		//Matrix precondition: Jacobi (diagonal) method
		DiagonalPreconditioner m = new DiagonalPreconditioner(linearEquationSystem.getAMatrix().getNumCol());
		m.setMatrix(k);
		sist.setPreconditioner(m);
		//---------------------

		//Matrix precondition: Incomplete Cholesky preconditioner
		CG sist2 = new CG(x);
		CompRowMatrix k2 = new CompRowMatrix(k.copy(), true);
		Preconditioner mc = new  ICC(k2);
		mc.setMatrix(k2);
		sist2.setPreconditioner(mc);
		//---------------------

		for (int i = 0; i < nTests; i++) {
			start();
			solMTJ1 = sist.solve(k, b, x);
			end();
			tSol1[i] = tempo;
		}

		for (int i = 0; i < nTests; i++) {
			start();
			solMTJ2 = sist2.solve(k, b, x);
			end();
			tSol2[i] = tempo;
		}


		try {
			writeData(tSol1, tSol2, "CG, MTJ - Jacobi", "CG, MTJ - ICP");
			writeMeanTime(tSol1, tSol2);
			writeIterations(sist, sist2);
			writeEnergy(solMTJ1, solMTJ2);//Escrever método writeEnergy() para os demais testes.
			writeComparation(solMTJ1, solMTJ2);
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Starts the time measurement.
	 */
	public void start() {
		this.ti =  System.currentTimeMillis();
	}

	/**
	 * Ends the time measurement and sets the class field 'tempo' as the diference
	 * between the start and the end time.
	 * @return	The time elapsed since the start() method was called
	 */
	public long end() {
		this.tf =  System.currentTimeMillis();
		this.tempo = tf - ti;
		return tempo;
	}

	/**
	 * Initializes the text file.
	 * @throws FileNotFoundException . 
	 */
	public void initText() throws FileNotFoundException {
		File arquivodesaida = readFile();
		DataOutputStream fo = new DataOutputStream(new FileOutputStream(arquivodesaida));
		text = new PrintStream(fo);

		Date data = new Date();
		SimpleDateFormat formatarDate = new SimpleDateFormat("dd-MM-yyyy");   
		//	text.println("Data do processamento: " + formatarDate.format(data));  
		text.println("************ Data do processamento: " + formatarDate.format(data) + " *************");
		text.println("************************************************************");
	}

	/**
	 * Writes the text according to the given parameters.
	 * @param t1 Time of the first method execution
	 * @param t2 Time of the second method execution
	 * @param metodo1 Name of the first method
	 * @param metodo2 Name of the second method
	 * @throws IOException . 
	 */
	public void writeData(long t1, long t2, String metodo1, String metodo2) throws IOException {
		DecimalFormat format = new DecimalFormat("0000.#E00");  

		text.println("|" + cont + "| \t Comparação do método " + metodo1 + " com " + metodo2 + " :");
		text.println("----------------Ordem da matriz de rigidez: " + this.linearEquationSystem.getAMatrix().getNumCol() + ".");
		text.println("---------------*Tempos de processamento (ms)*---------------");
		text.println("\t\t" + metodo1 + "\t" + metodo2);
		text.println();
		text.println("\t\t" + format.format(t1) + "\t\t" + format.format(t2));
		//	text.println("____________________________________________________________");

		cont++;
	}

	/**
	 * Writes the text according to the given parameters.
	 * @param tSol1 Array containing the times of solution for method 1
	 * @param tSol2 TArray containing the times of solution for method 2
	 * @param metodo1 Name of the first method
	 * @param metodo2 Name of the second method
	 * @throws IOException . 
	 */
	public void writeData(double[] tSol1, double[] tSol2, String metodo1, String metodo2) throws IOException {
		DecimalFormat format = new DecimalFormat("0000.#E00");  

		text.println("|" + cont + "| \t Comparação do método " + metodo1 + " com " + metodo2 + " :");
		text.println("----------------Ordem da matriz de rigidez: " + this.linearEquationSystem.getAMatrix().getNumCol() + ".");
		text.println("---------------*Tempos de processamento (ms)*---------------");
		text.println("\t\t" + metodo1 + "\t" + metodo2);
		text.println();
		writeTimes(tSol1, tSol2);
		cont++;
	}


	/**
	 * Writes the time of each precessment.
	 * @param tSol1 Array containing the times of solution for method 1
	 * @param tSol2 Array containing the times of solution for method 2
	 * @throws IOException . 
	 */
	public void writeTimes(double[] tSol1, double[] tSol2) throws IOException {
		DecimalFormat format = new DecimalFormat("0000.#E00");  

		for (int i = 0; i < nTests; i++) {
			text.println("\t\t" + format.format(tSol1[i]) + "\t\t" + format.format(tSol2[i]));
		}
	}

	/**
	 * Writes the time of each precessment.
	 * @param tSol1 Array containing the times of solution for method 1
	 * @param tSol2 Array containing the times of solution for method 2
	 * @throws IOException . 
	 */
	public void writeMeanTime(double[] tSol1, double[] tSol2) throws IOException {
		DecimalFormat format = new DecimalFormat("0000.#E00");  
		double m1 = 0, m2 = 0;

		for (int i = 0; i < nTests; i++) {
			m1 += tSol1[i];
			m2 += tSol2[i];
		}
		m1 = m1 / nTests;
		m2 = m2 / nTests;

		text.println("Tempo médio:\t-------\t\t-------");
		text.println("\t\t" + format.format(m1) + "\t\t" + format.format(m2));
	}

	/**
	 * Writes the number of iterations on the solution. 
	 * @param system1 Solver1
	 * @param system2 Solver2
	 * @throws IOException . 
	 */
	public void writeIterations(Object system1, Object system2) throws IOException {
		int it1 = 0;
		int it2 = 0;

		if	(system1 instanceof CG) {
			it1 = ((CG) system1).getIterationMonitor().iterations();
		} else
			if (system1 instanceof LinearEquationSystems) {
				it1 = ((LinearEquationSystems) system1).getIterations();
			}		
		if	(system2 instanceof CG) {
			it2 = ((CG) system2).getIterationMonitor().iterations();
		} else
			if (system2 instanceof LinearEquationSystems) {
				it2 = ((LinearEquationSystems) system2).getIterations();
			}
		
		text.println("Iterações:\t-------\t\t-------");
		text.println("\t\t" + it1 + "\t\t" + it2);

		

	}


	/**
	 * Compares the given vectors. The result is the medium percentual difference between 
	 * each value of those vectors.
	 * @param v1 Vector 1
	 * @param v2 Vector 2
	 * @return the difference
	 */
	public double comparar(Vector v1, Vector v2) {
		double res = 0;
		for (int i = 0; i < v1.size(); i++) {
			res += Math.abs((v1.get(i) - v2.get(i)) / v1.get(i));
		}
		res = res / v1.size();
		return res;
	}

	/**
	 * Compares the given vectors. The result is the medium percentual difference between 
	 * each value of those vectors.
	 * @param v1 Vector 1
	 * @param v2 Vector 2
	 * @return the difference
	 */
	public double comparar(Object v1, Object v2) {
		Vector vv;
		Vector vvv;

		if (v1 instanceof IVector) {
			vv = new DenseVector(((IVector) v1).getSize());
			iVectorToVector((IVector) v1, vv);
		} else {
			vv = new DenseVector((Vector) v1);

		}
		if (v2 instanceof IVector) {
			vvv = new DenseVector(((IVector) v2).getSize());
			iVectorToVector((IVector) v2, vvv);
		} else {
			vvv = new DenseVector((Vector) v2);
		}
		return comparar(vv, vvv);
	}

	/**
	 * Writes a sentence comparing the two vectors
	 * Compares the given vectors. The result is the medium percentual difference between 
	 * each value of those vectors.
	 * @param v1 Vector 1
	 * @param v2 Vector 2
	 */
	public void writeComparation(Object v1, Object v2) {
		double dif = 100 * comparar(v1, v2);

		DecimalFormat format = new DecimalFormat("0.###E00");  

		text.println("A diferença média entre os vetores é de : " + format.format(dif) + " %.");
		text.println("____________________________________________________________");
	}

	/**
	 * Writes the energy of the problem. Energy = FU/2
	 * @param vSol1 Vector containing the solution 1
	 * @param vSol2 Vector containing the solution 2
	 */
	public void writeEnergy(Object vSol1, Object vSol2) {
		Vector sol1;
		Vector sol2;
		DecimalFormat format = new DecimalFormat("0.###E00");  
		format.setMinimumFractionDigits(3);


		if (vSol1 instanceof IVector) {
			sol1 = new DenseVector(((IVector) vSol1).getSize());
			iVectorToVector((IVector) vSol1, sol1);
		} else {
			sol1 = new DenseVector((Vector) vSol1);

		}
		if (vSol2 instanceof IVector) {
			sol2 = new DenseVector(((IVector) vSol2).getSize());
			iVectorToVector((IVector) vSol2, sol2);
		} else {
			sol2 = new DenseVector((Vector) vSol2);
		}
		
		double energy1 = energy(sol1, linearEquationSystem.getBVector());
		double energy2 = energy(sol2, linearEquationSystem.getBVector());
		
		text.println("Energia:\t-------\t\t-------");
		text.println("\t\t" + format.format(energy1) + "\t" + format.format(energy2));
		text.println("Diferença percentual entre energias: " + format.format(100 * (energy1 - energy2) / energy1) + " %.");
	}
	
	/**
	 * Calculates the energy. E = FU/2.
	 * @param sol	Vector solution (U). 
	 * @param b	Vector of forces (F).
	 * @return The energy
	 */
	public double energy(Vector sol, IVector b) {
		double energy = 0;
		Vector f = new DenseVector(sol.size());
		iVectorToVector(b, f);
		
		energy = f.dot(sol) / 2;
		
		return energy;
	}

	/**
	 * Reads the file where the text file will be saved.
	 * @return	The file
	 */
	public static File readFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser = new JFileChooser();
		fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
		fileChooser.showDialog(null, "Choose File");
		File file = fileChooser.getSelectedFile();

		if (fileChooser.getSelectedFile() != null) {
		}
		fileChooser.disable();
		fileChooser.setVisible(false);
		return file;
	}



	/**
	 * Converts an iMatrix (INSANE) to a Matrix (MTJ package).
	 * @param iM iMatrix to be converted
	 * @param m Matrix to receive the values
	 */
	public void iMatrixToMatrix(IMatrix iM, Matrix m) {
		for (int i = 0; i < m.numRows(); i++) {
			for (int j = 0; j < m.numColumns(); j++) {
				if (iM.getElement(i, j) != 0) {
					m.set(i, j, iM.getElement(i, j));
				}
			}
		}		
	}



	/**
	 * Converts an iVector (INSANE) to a Vector (MTJ package).
	 * @param iV iVector to be converted
	 * @param v Vector to receive the values
	 */
	public void iVectorToVector(IVector iV, Vector v) {
		for (int i = 0; i < v.size(); i++) {
				v.set(i, iV.getElement(i));
		}		
	}
	
	/**
	 * @return the linearEquationSystem
	 */
	public LinearEquationSystems getLinearEquationSystem() {
		return linearEquationSystem;
	}



	/**
	 * @param linearEquationSystem the linearEquationSystem to set
	 */
	public void setLinearEquationSystem(LinearEquationSystems linearEquationSystem) {
		this.linearEquationSystem = linearEquationSystem;
	}

}
