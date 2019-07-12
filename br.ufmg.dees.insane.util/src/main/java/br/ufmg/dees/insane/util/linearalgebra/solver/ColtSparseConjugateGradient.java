package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.solver.DoubleCG;
import cern.colt.matrix.tdouble.algo.solver.IterativeSolverDoubleNotConvergedException;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtSparseConjugateGradient extends Solver {

  @Override
  public IVector solveX() {
    DoubleMatrix2D a = ((SparseColtMatrix) this.getAMatrix()).getMatrixColt();
    DoubleMatrix1D b = new DenseDoubleMatrix1D(this.getBVector().getVector());
    DoubleMatrix1D aux = new DenseDoubleMatrix1D(this.getBVector().getSize());
    DoubleCG solve = new DoubleCG(b);
    try {
      aux = solve.solve(a, b, aux);
    } catch (IterativeSolverDoubleNotConvergedException e) {
      e.printStackTrace();
    }
    IVector x = new IVector(aux.toArray());
    
    return x;
  }

}
