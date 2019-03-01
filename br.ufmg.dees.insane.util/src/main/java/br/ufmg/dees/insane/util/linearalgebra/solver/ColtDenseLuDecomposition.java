package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.DenseColtMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleLUDecomposition;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtDenseLuDecomposition extends Solver {

  private DenseDoubleLUDecomposition lu;

  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      this.lu = null;
    }
  }
  
  @Override
  public IVector solveX() {
    DenseDoubleAlgebra sda = new DenseDoubleAlgebra();
    DoubleMatrix2D a = ((DenseColtMatrix) this.a).getMatrixColt();
    DoubleMatrix1D b = new DenseDoubleMatrix1D(this.b.getVector());
    DoubleMatrix1D aux;
    if (this.lu == null) {
      this.lu = sda.lu(a);
      aux = this.lu.solve(b);
    } else {
      aux = this.lu.solve(b);
    }
    
    IVector x = new IVector(aux.toArray());
    return x;
  }

}
