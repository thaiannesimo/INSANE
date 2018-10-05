package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.SparseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.CSparseDoubleLUDecomposition;
import cern.colt.matrix.tdouble.algo.decomposition.SparseDoubleLUDecomposition;
import cern.colt.matrix.tdouble.impl.DenseDoubleMatrix1D;

public class ColtLuDecomposition extends Solver {

  private SparseDoubleLUDecomposition lu;

  @Override
  public void setAMatrix(IMatrix a) {
    if (this.a != a) {
      this.a = a;
      lu = null;
    }
  }
  
  @Override
  public IVector solveX() {
    DoubleMatrix2D a = ((SparseColtMatrix) this.getAMatrix()).getMatrixColt().getRowCompressed(false);
    DoubleMatrix1D aux = new DenseDoubleMatrix1D(this.getBVector().getVector());
    SparseDoubleAlgebra sda = new SparseDoubleAlgebra();
    sda.solve(a, aux);
    //Arguments:
    //1st: Square matrix SparseDoubleMatrix2D
    //2nd: ordering option: 0 = natural ordering; 1 = A+A'; 2 = S'*S; 3 = A'*A
    //3rd: Check if matrix is single: true for check;
    //this.lu = new CSparseDoubleLUDecomposition(a, 0, true);

    //lu.solve(aux);
    
    IVector x = new IVector(aux.toArray());
    return x;
  }

}
