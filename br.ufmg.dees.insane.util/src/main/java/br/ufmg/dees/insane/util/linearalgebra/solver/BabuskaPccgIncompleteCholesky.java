package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

public class BabuskaPccgIncompleteCholesky extends Solver {

  private final double babuskaTol = 1e-10;
  private final double babuskaPert = 1e-10;
  private LinearEquationSystems sel = new LinearEquationSystems(SolverType.PreConditionedConjugateGradientIncompleteCholesky);
  
  @Override
  public IVector solveX() {
    IMatrix k = this.a;
    IVector f = this.b;
    // Matrix Preconditioned
    IMatrix m = new IMatrix(k.getNumCol(), k.getNumCol());
    m = k.incompleteCholeskyPreconditioner();
    m.inverse();

    IVector tij = new IVector(k.getNumRow());
    tij.setAllElements(1);

    IMatrix kn = (IMatrix) k.clone();
    kn.sqrt();

    tij.divideBy(kn);

    IVector fn = new IVector(tij.getSize());
    fn = tij.vecDotVec(f);

    IMatrix ke = new IMatrix(k.getNumRow(), k.getNumCol());
    ke.normPrincDiag(tij, k);
    kn.set(ke);
    ke.addPerturbDiag(babuskaPert);
    sel.setAMatrix(ke);
    sel.setBVector(fn);
    sel.solveEquations();
    IVector u0 = sel.getXVector();

    //IVector u0 = preconditionedConjugateGradientsSolverIcp(ke, fn, m);

    IVector r0 = (IVector) fn.clone();
    IVector temp1 = kn.mul(u0);
    r0.sub(temp1);
    sel.setBVector(r0);
    sel.solveEquations();
    IVector e0 = sel.getXVector();
    //IVector e0 = preconditionedConjugateGradientsSolverIcp(ke, r0, m);

    IVector ri = (IVector) r0.clone();
    IVector ui = (IVector) u0.clone();
    IVector ei = (IVector) e0.clone();
    
    double var = kn.mul(e0).dot(e0) / kn.mul(u0).dot(u0);

    while (Math.abs(var) > babuskaTol) {
      ri.sub(kn.mul(ei));
      sel.setBVector(ri);
      sel.solveEquations();
      ei = sel.getXVector();
      ui.add(ei);
      var = (kn.mul(ei).dot(ei) / kn.mul(ui).dot(ui));
    }
    IVector x = tij.vecDotVec(ui);
    return x;
  }

}
