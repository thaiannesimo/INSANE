package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.DenseColtVector;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.solver.DoubleBiCG;
import cern.colt.matrix.tdouble.algo.solver.IterativeSolverDoubleNotConvergedException;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtPcBicg extends Solver {

  @Override
  public IVector solveX() {
    DoubleMatrix2D a = ((SparseColtMatrix) this.getAMatrix()).getMatrixColt();
    DoubleMatrix1D b = ((DenseColtVector) this.getBVector()).getVectorColt();
    DoubleMatrix1D x = new DenseDoubleMatrix1D((int) b.size());
    DoubleBiCG solve = new DoubleBiCG(b);
    
    try {
      x = solve.solve(a, b, x);
    } catch (IterativeSolverDoubleNotConvergedException e) {
      e.printStackTrace();
    }
    
    IVector aux = new DenseColtVector((DenseDoubleMatrix1D)x);
    return aux;
  }

}
