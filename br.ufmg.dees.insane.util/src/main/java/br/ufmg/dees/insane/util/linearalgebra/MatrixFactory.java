package br.ufmg.dees.insane.util.linearalgebra;

public interface MatrixFactory {

  public IMatrix createMatrix(int nRow, int nCol);
  //public IMatrix createMatrix(double[][] matrix);
}
