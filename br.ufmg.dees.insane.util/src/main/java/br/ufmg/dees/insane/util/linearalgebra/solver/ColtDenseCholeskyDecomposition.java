package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.DenseColtMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleCholeskyDecomposition;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtDenseCholeskyDecomposition extends Solver {
  private DenseDoubleCholeskyDecomposition cholesky;
  
  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      cholesky = null;
    }
  }
  
  @Override
  public IVector solveX() {
    DenseDoubleAlgebra sda = new DenseDoubleAlgebra();
    DoubleMatrix2D a = ((DenseColtMatrix) this.a).getMatrixColt();
    DoubleMatrix1D aux = new DenseDoubleMatrix1D(this.b.getVector());
    if (this.cholesky == null) {
      this.cholesky = sda.chol(a);
      this.cholesky.solve(aux);
    } else {
      this.cholesky.solve(aux);
    }
    
    IVector x = new IVector(aux.toArray());
    return x;
  }

}

