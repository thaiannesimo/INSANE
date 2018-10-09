package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.SparseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.SparseDoubleQRDecomposition;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtSparseQrDecomposition extends Solver {
  private SparseDoubleQRDecomposition qr;
  
  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      this.qr = null;
    }
  }
  
  @Override
  public IVector solveX() {
    SparseDoubleAlgebra sda = new SparseDoubleAlgebra();
    DoubleMatrix2D a = ((SparseColtMatrix) this.a).getMatrixColt().getRowCompressed(false);
    DoubleMatrix1D aux = new DenseDoubleMatrix1D(this.b.getVector());
    if (this.qr == null) {
      this.qr = sda.qr(a, 0);
      this.qr.solve(aux);
    } else {
      this.qr.solve(aux);
    }
    
    IVector x = new IVector(aux.toArray());
    return x;
  }
}
