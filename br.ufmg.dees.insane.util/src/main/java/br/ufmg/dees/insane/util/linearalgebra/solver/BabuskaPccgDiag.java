package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

public class BabuskaPccgDiag extends Solver {
	private final double babuskaPerturb = 1e-10;
	private final double babuskaTol = 1e-10;
	private LinearEquationSystems sel = new LinearEquationSystems(SolverType.PreConditionedConjugateGradient);

	@Override
	public IVector solveX() {
		IMatrix k = this.a;
		IVector tij = new IVector(k.getNumRow());
		tij.setAllElements(1);

		IMatrix kn = (IMatrix) k.clone();
		kn.sqrt();
		tij.divideBy(kn);

		IVector f = this.b;
		IVector fn = new IVector(tij.getSize());
		fn = tij.vecDotVec(f);

		IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
		ke.normPrincDiag(tij, k);
		kn.set(ke);

		// Computation of Condition Number by Eigenvalues

//		System.out.println("Condition number by eigenvalues is: " + kn.getConditionNumberMatrixByEigenValues());

		ke.addPerturbDiag(babuskaPerturb);

		sel.setAMatrix(ke);
		sel.setBVector(fn);
		sel.solveEquations();
		IVector u0 = sel.getXVector();

		IVector r0 = (IVector) fn.clone();
		IVector temp1 = kn.mul(u0);
		r0.sub(temp1);
		sel.setBVector(r0);
		sel.solveEquations();

		IVector e0 = sel.getXVector();

		IVector ri = (IVector) r0.clone();
		IVector ui = (IVector) u0.clone();
		IVector ei = (IVector) e0.clone();

		double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);
		System.out.println("Tolerance outside the While loop: " + var);

		int i = 1;
		while (Math.abs(var) > babuskaTol) {
			ri.sub(kn.mul(ei));
			sel.setBVector(ri);
			sel.solveEquations();
			ei = sel.getXVector();
			ui.add(ei);
			var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
			System.out.println("Tolerance inside the While loop: " + var);
			i += 1;
		}
		System.out.println("Iterations for Babuska with GRADIENTES: " + (i - 1));
		System.out.println("Perturbations for Babuska: " + (babuskaPerturb) + " with Tolerance of " + babuskaTol);
		this.x = tij.vecDotVec(ui);
		return x;
	}
}
