package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.DenseColtMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleQRDecomposition;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtDenseQrDecomposition extends Solver {
  private DenseDoubleQRDecomposition qr;
  
  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      this.qr = null;
    }
  }
  
  @Override
  public IVector solveX() {
    DenseDoubleAlgebra sda = new DenseDoubleAlgebra();
    DoubleMatrix2D a = ((DenseColtMatrix) this.a).getMatrixColt();
    DoubleMatrix1D aux = new DenseDoubleMatrix1D(this.b.getVector());
    if (this.qr == null) {
      this.qr = sda.qr(a);
      this.qr.solve(aux);
    } else {
      this.qr.solve(aux);
    }
    
    IVector x = new IVector(aux.toArray());
    return x;
  }
}
