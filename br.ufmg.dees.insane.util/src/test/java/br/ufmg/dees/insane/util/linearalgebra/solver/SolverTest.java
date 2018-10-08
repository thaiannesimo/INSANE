package br.ufmg.dees.insane.util.linearalgebra.solver;

import static org.junit.Assert.assertArrayEquals;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.SparseColtMatrix;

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
  private final IMatrix coltA = new SparseColtMatrix(matrix);
  
  IVector x;
  
  @Test
  public void babuskaPccgDiagTest() {
    LinearEquationSystems sel = new LinearEquationSystems(1);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaCroutTest() {
    LinearEquationSystems sel = new LinearEquationSystems(2);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(3);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void babuskaPccgIncompleteCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(4);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void choleskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(5);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void croutTest() {
    LinearEquationSystems sel = new LinearEquationSystems(6);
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
    LinearEquationSystems sel = new LinearEquationSystems(7);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();

    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void preConditionedConjugateGradientIncompleteCholeskyTest() {
    LinearEquationSystems sel = new LinearEquationSystems(8);
    sel.setAMatrix(a);
    sel.setBVector(b);
    sel.solveEquations();
    assertArrayEquals(answer, sel.getXVector().getVector(), 1e-5);
  }
  
  @Test
  public void coltLuDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(11);
    sel.setAMatrix(coltA);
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
  public void coltCholeskyDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(12);
    sel.setAMatrix(coltA);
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
  public void coltQrDecomposition() {
    LinearEquationSystems sel = new LinearEquationSystems(13);
    sel.setAMatrix(coltA);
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

}
