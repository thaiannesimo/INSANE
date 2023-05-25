package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

/**
 * This class is identical to BabuskaCrout, except for procedure of
 * preconditioning. Square root of matrix elements is considered in order to
 * allow the use of this solver with tangent formulations.
 * 
 * @author Thaianne Oliveira
 *
 */

public class BabuskaCroutSqrtAbs extends Solver {

	private final double babuskaPerturb = 1e-10;
	private final double babuskaTol = 1e-10;
	private LinearEquationSystems sel = new LinearEquationSystems(SolverType.Crout);

	@Override
	public IVector solveX() {
		IMatrix k = this.a;
		IVector tij = new IVector(k.getNumRow());
		tij.setAllElements(1);

		IMatrix kn = (IMatrix) k.clone();
		kn.sqrtAbs();

		tij.divideBy(kn);

		IVector f = this.b;
		IVector fn = new IVector(tij.getSize());
		fn = tij.vecDotVec(f);

		IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
		ke.normPrincDiag(tij, k);
		kn.set(ke);
		ke.addPerturbDiag(babuskaPerturb);
		sel.setAMatrix(ke);
		sel.setBVector(fn);
		sel.solveEquations();
		IVector u0 = new IVector(f.getSize());
		u0 = sel.getXVector();

		IVector r0 = (IVector) fn.clone();
		IVector temp1 = kn.mul(u0);
		r0.sub(temp1);

		IVector e0 = new IVector(f.getSize());
		sel.setBVector(r0);
		sel.solveEquations();
		e0 = sel.getXVector();

		IVector ri = (IVector) r0.clone();
		IVector ui = (IVector) u0.clone();
		IVector ei = (IVector) e0.clone();

		double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);
		
		double iteration = 1;

		while (Math.abs(var) > babuskaTol) {
			ri.sub(kn.mul(ei));
			sel.setBVector(ri);
			sel.solveEquations();
			ei = sel.getXVector();
			ui.add(ei);
			var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
			System.out.println(" Babuska= " + Math.abs(var));
			iteration += 1;
			
		}
//		IConsole.println("Solved system in " + iteration + " Babuska iterations.");
		IVector x = tij.vecDotVec(ui);
		return x;
	}

}
