package br.ufmg.dees.insane.util.linearalgebra.solver;

import static org.junit.Assert.assertArrayEquals;

import br.ufmg.dees.insane.util.linearalgebra.DenseColtMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;

import org.junit.Test;

public class SolverTest {

  private final double[][] matrix  = {{2, -1, 0},{-1, 2, -1},{0, -1, 2}};
  private final double[]   vector  = {1, 0, 1};
  private final double[]   vector2 = {2, 0, 2};
  private final double[]   answer  = {1, 1, 1};
  private final double[]   answer2 = {2, 2, 2};
  
  private final IMatrix a = new IMatrix(matrix);
  private final IVector b = new IVector(vector);
  private final IVector b2 = new IVector(vector2);
  private final IMatrix coltSparseMatrix = new SparseColtMatrix(matrix);
  private final IMatrix coltDenseMatrix = new DenseColtMatrix(matrix);
  
  IVector x;
  
  @Test
  public void babuskaPccgDiagTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.BabuskaPccgDiag);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaCroutTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.BabuskaCrout);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.BabuskaCholesky);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaPccgIncompleteCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.BabuskaPccgIncompleteCholesky);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void choleskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.Cholesky);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void croutTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.Crout);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
    
    //Testando
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new IMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void preConditionedConjugateGradientTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.PreConditionedConjugateGradient);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();

    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void preConditionedConjugateGradientIncompleteCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.PreConditionedConjugateGradientIncompleteCholesky);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void coltSparseLuDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtSparseLuDecomposition);
    sel.setAMatrix(coltSparseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    

    
    //Testando aproveitamento da matriz LU já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new SparseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltSparseCholeskyDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtSparseCholeskyDecomposition);
    sel.setAMatrix(coltSparseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz Cholesky já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new SparseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltSparseQrDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtSparseQrDecomposition);
    sel.setAMatrix(coltSparseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new SparseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltSparseConjugateGradient() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtSparseConjugateGradient);
    sel.setAMatrix(coltSparseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new SparseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltSparseBiConjugateGradient() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtSparseBiConjugateGradient);
    sel.setAMatrix(coltSparseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new SparseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  
  @Test
  public void coltDenseLuDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtDenseLuDecomposition);
    sel.setAMatrix(coltDenseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new DenseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltDenseCholeskyDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtDenseCholeskyDecomposition);
    sel.setAMatrix(coltDenseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new DenseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltDenseQrDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtDenseQrDecomposition);
    sel.setAMatrix(coltDenseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new DenseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltDenseConjugateGradient() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtDenseConjugateGradient);
    sel.setAMatrix(coltDenseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new DenseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }
  
  @Test
  public void coltDenseBiConjugateGradient() {
    LinearEquationSystems sel = new LinearEquationSystems(SolverType.ColtDenseBiConjugateGradient);
    sel.setAMatrix(coltDenseMatrix);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);    
    
    //Testando aproveitamento da matriz QR já gerada
    sel.setBVector(b2);
    sel.solveEquations();
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);
    
    IMatrix newA = new DenseColtMatrix(matrix);
    sel.setAMatrix(newA);
    sel.solveEquations();
    
    assertArrayEquals(answer2, sel.getXVector().getVector(), 1e-5);    
  }

}
