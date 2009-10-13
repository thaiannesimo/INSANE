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
 * A class representing a linear equation system.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina,  Felipe Felix, Alexandre Lopes
 * @since September 2003, last modified September 2007
 */
public class LinearEquationSystems implements Serializable {

	private static final long serialVersionUID = 1L;

	/** The IVector X of <i>A*X=B</i>. */
	private IVector x;

	/** The IMatrix A of <i>A*X=B</i>. */
	private IMatrix a;

	/** The IVector B of <i>A*X=B</i>. */
	private IVector b;

	/**
	 * Returns the A IMatrix of this Solution.
	 * 
	 * @return The A IMatrix of this Solution.
	 */
	public IMatrix getAMatrix() {
		return (a);
	}

	/**
	 * Sets the A IMatrix of this Solution.
	 * 
	 * @param aux
	 *            The A IMatrix of this Solution.
	 */
	public void setAMatrix(IMatrix aux) {
		a = aux;
	}

	/**
	 * Returns the B IVector of this Solution.
	 * 
	 * @return The B IVector of this Solution.
	 */
	public IVector getBVector() {
		return b;
	}

	/**
	 * Sets the B IVector of this Solution.
	 * 
	 * @param aux
	 *            The B IVector of this Solution.
	 */
	public void setBVector(IVector aux) {
		b = aux;
	}

	/**
	 * Adds the given IVector to the B IVector of this Solution.<br>
	 * B = B + a
	 * 
	 * @param a
	 *            The IVector to be added to the B IVector of this Solution.
	 */
	public void addToBVector(IVector a) {
		b.add(a);
	}

	/**
	 * Subtracts the given IVector from the B IVector of this Solution.<br>
	 * B = B - a
	 * 
	 * @param a
	 *            The IVector to be subtracted from the B IVector of this
	 *            Solution.
	 */
	public void subFromBVector(IVector a) {
		b.sub(a);
	}

	/**
	 * Returns the X IVector of this Solution.
	 * 
	 * @return The X IVector of this Solution.
	 */
	public IVector getXVector() {
		return x;
	}

	/**
	 * Sets the X IVector of this Solution.
	 * 
	 * @param aux
	 *            The X IVector of this Solution.
	 */
	public void setXVector(IVector aux) {
		x = aux;
	}

	/**
	 * Solves the system for the variable X.<br>
	 * Solves the linear equations system <i>A*X=B</i><br>
	 * A and B must have been previously set.
	 */
	public void solverX() {
		x = new IVector(a.getNumRow());
		IMatrix cho = new IMatrix(a.getNumRow(), a.getNumCol());
		IVector permutation = new IVector(a.getNumRow());
		a.lud(cho, permutation);
		x.ludBackSolve(cho, b, permutation);
	}

	/**
	 * Solves the system for the variable B.<br>
	 * Calculates the the product A*X=B<br>
	 * A and X must have been previously set.
	 */
	public void solverB() {
		b.setSize(a.getNumRow());
		b.mul(a, x);
	}

	/**
	 * Solves the system for the variable X.<br>
	 * Solves the linear equations system <i>M*X=V</i>
	 * 
	 * @param m
	 *            matrix
	 * @param v
	 *            vector
	 * @return unknown vector
	 */
	public IVector solverX(IMatrix m, IVector v) {
		x = new IVector(m.getNumRow());
		IMatrix cho = new IMatrix(m.getNumRow(), m.getNumCol());
		IVector permutation = new IVector(m.getNumRow());
		m.lud(cho, permutation);
		x.ludBackSolve(cho, v, permutation);
		return x;
	}

	/**
	 * * This method solves a linear system by the Pre-Conditioned Conjugate
	 * Gradients. Ax = b The A matrix must be symmetric
	 * 
	 * @param a
	 *            Matrix a
	 * @param b
	 *            Matrix b
	 * @return Vector x, the result
	 */
	public IVector solverPCCG(IMatrix a, IVector b) {
		IVector x = new IVector(b);

		int k = 0;
		IVector x1 = new IVector(b.getSize());
		IVector r = new IVector(b.getSize());
		IVector r1 = new IVector(b.getSize());
		IVector r2 = new IVector(b.getSize());
		IVector z0 = new IVector(b.getSize());
		IVector z1 = new IVector(b.getSize());
		IVector z2 = new IVector(b.getSize());

		r = (IVector) b.clone();
		double alpha = 0;
		double beta = 0;
		IVector p = new IVector(b.getSize());
		IVector p1 = new IVector(b.getSize());
		r2 = (IVector) r.clone();

		IVector vDiag = new IVector(a.getNumCol());
		for (int i = 0; i < vDiag.getSize(); i++) {
			vDiag.setElement(i, 1 / a.getMatrix()[i][i]);
		}

		while (!r.isZero(2E-20)) {
			if (k == 0) {
				z0 = vDiag.vecDotVec(r);
				z1 = (IVector) z0.clone();
			} else {
				z1 = vDiag.vecDotVec(r);
			}
			k += 1;
			// System.out.println("Iteracao "+ k);
			if (k == 1) {
				p = (IVector) z0.clone();
				r1 = (IVector) r.clone();
			} else {
				beta = (r1.dot(z1) / r2.dot(z2));
				p = new IVector(b.getSize());
				p.add(z1, p1.scaleVector(beta));
			}
			alpha = r1.dot(z1) / p.dot(a.mul(p));
			x.add(x1, p.scaleVector(alpha));
			r.sub(r1, a.mul(p).scaleVector(alpha));

			x1 = (IVector) x.clone();
			r2 = (IVector) r1.clone();
			r1 = (IVector) r.clone();
			p1 = (IVector) p.clone();
			z2 = (IVector) z1.clone();
		}
		System.out.println("Iterações no Gradientes: " + k);

		this.x = (IVector) x.clone();
		return this.x;
	}

	/**
	 * This method solves a linear system by the Babuska procedure KU = F.
	 * 
	 * @param k
	 *            Matrix K
	 * @param f
	 *            Vector F
	 * @return Vector U, the result
	 */
	public IVector solverBabuska(IMatrix k, IVector f) {
		System.out.println("-----------Começou BABUSKA-----------");
		IMatrix t = IMatrix.identity(k.getNumRow());

		IMatrix ktemp1 = new IMatrix(k);
		ktemp1.sqrt();

		// 1
		t.divideBy(ktemp1);

		// 2
		IVector f1 = new IVector(f);
		f1 = t.mul(f);
		// 3
		IMatrix k1 = new IMatrix(k);
		k1 = t.multMatrixByMatrix(k).multMatrixByMatrix(t);

		// 4
		double e = 1E-12;
		IMatrix ke = new IMatrix(k1);
		IMatrix eI = IMatrix.identity(ke.getNumRow());
		eI.scale(e);
		ke.add(eI);

		// 5
		IVector u0 = solverPCCG(ke, f1);

		// 6
		IVector r0 = new IVector(f1);
		IVector temp1 = k1.mul(u0);
		r0.sub(temp1);

		// 7
		IVector e0 = solverPCCG(ke, r0);
		// ---------------------------------------
		int i = 1;
		IVector ei = new IVector(e0);
		IVector ri = new IVector(r0);
		IVector ui = new IVector(u0);
		double tol = 2E-20;

		// System.out.println("Divisao do WHILE ANTES: "+(K1.mul(ei).dot(ei)/K1.mul(ui).dot(ui)));
		while (Math.abs((k1.mul(ei).dot(ei) / k1.mul(ui).dot(ui))) > tol) {
			// System.out.println("Entrou no WHILE");
			// System.out.println("Divis�o do WHILE ANTES: "+(K1.mul(ei).dot(ei)/K1.mul(ui).dot(ui)));
			// 8
			IVector keTemp = new IVector(r0.getSize());
			for (int c = 0; c < i; c++) {
				keTemp.add(k1.mul(e0));
			}
			ri = (IVector) r0.clone();
			ri.sub(keTemp);
			// 9
			ei = solverPCCG(ke, ri);
			// 10
			IVector ejTemp = new IVector(e0);
			for (int c = 0; c < i; c++) {
				ejTemp.add(e0);
			}
			ui = (IVector) u0.clone();
			ui.add(ejTemp);

			i += 1;
			// System.out.println("Divis�o do WHILE DEPOIS: "+(K1.mul(ei).dot(ei)/K1.mul(ui).dot(ui)));

		}
		System.out.println("Iterations: " + (i - 1));
		x = (IVector) t.mul(ui).clone();
		System.out.println("-----------Terminou BABUSKA-----------");
		return x;
	}

	/**
	 * @param a
	 *            The degree second term coefficient of the degree third
	 *            equation to be resolved.
	 * @param b
	 *            The degree first term coefficient of the degree third equation
	 *            to be resolved.
	 * @param c
	 *            The degree zero term coefficient of the degree third equation
	 *            to be resolved.
	 * @return The roots of the degree third equation.
	 */
	public IVector cardanMethod(double a, double b, double c) {
		IVector roots = new IVector(3);
		double p = (a * a - 3.0 * b) / 9.0;
		double q = (9.0 * a * b - 2.0 * Math.pow(a, 3) - 27.0 * c) / 54.0;
		double theta = Math.acos(q / Math.pow(p, 3.0 / 2.0));
		double y1 = 2.0 * Math.sqrt(p) * Math.cos(theta / 3.0);
		double y2 = 2.0 * Math.sqrt(p)
				* Math.cos((theta + 4.0 * Math.PI) / 3.0);
		double y3 = 2.0 * Math.sqrt(p)
				* Math.cos((theta + 2.0 * Math.PI) / 3.0);
		roots.setElement(0, y1 - a / 3.0);
		roots.setElement(1, y2 - a / 3.0);
		roots.setElement(2, y3 - a / 3.0);
		return roots;
	}

}
