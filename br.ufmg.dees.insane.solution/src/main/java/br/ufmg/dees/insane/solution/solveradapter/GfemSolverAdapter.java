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

package br.ufmg.dees.insane.solution.solveradapter;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

/**
 * A class defining a solution form for Newton-Raphson Scheme.
 * 
 * @author Samuel Silva Penna
 * @since August 2012
 */
public class GfemSolverAdapter extends SolverAdapter {

	@Override
	public IVector getXP(IMatrix c, IVector p) {
		LinearEquationSystems sel = new LinearEquationSystems();

		// For using Sparse solver

//		sel.setBVector(p);
//		double[] w = new double[sel.getBVector().getSize()];
//		w = ((SparseMatrix) c).sparseSolver2(sel.getBVector().getVector(), w);
//		w = ((SparseMatrix) c).babuskaSparseSolver(sel.getBVector().getVector(), w);
//		sel.setXVector(new IVector(w));
//		IVector res = sel.getXVector();

    IVector res = sel.croutSolver(c, p);
		// IVector res = sel.babuskaSolverWithPCCGDiag(c, p);
		// IVector res = sel.babuskaSolverWithPCCGCholInc(c, p);
		// IVector res = sel.babuskaSolverWithCholesky(c, p);
//    IVector res = sel.babuskaSolverWithCrout(c, p);
//		IVector res = sel.babuskaSolverWithCroutWithSqrtAbsPreConditioner(c, p);
		// IVector res = sel.preconditionedConjugateGradientsSolver(c, p);
		return res;
	}

	@Override
	public IVector getXQ(IMatrix c, IVector q) {
		LinearEquationSystems sel = new LinearEquationSystems();

		// For using Sparse solver

//		sel.setBVector(q);
//		double[] w = new double[sel.getBVector().getSize()];
//		w = ((SparseMatrix) c).sparseSolver2(sel.getBVector().getVector(), w);
//		w = ((SparseMatrix) c).babuskaSparseSolver(sel.getBVector().getVector(), w);
//		sel.setXVector(new IVector(w));
//		IVector res = sel.getXVector();

     IVector res = sel.croutSolver(c, q);
		// IVector res = sel.babuskaSolverWithPCCGDiag(c, q);
		// IVector res = sel.babuskaSolverWithPCCGCholInc(c, q);
		// IVector res = sel.babuskaSolverWithCholesky(c, q);
//    IVector res = sel.babuskaSolverWithCrout(c, q);
//		IVector res = sel.babuskaSolverWithCroutWithSqrtAbsPreConditioner(c, q);
		// IVector res = sel.preconditionedConjugateGradientsSolver(c, q);
		return res;
	}
}
