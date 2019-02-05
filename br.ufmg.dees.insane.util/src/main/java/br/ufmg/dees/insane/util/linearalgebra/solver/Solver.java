package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix.MatrixType;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

public abstract class Solver {

  protected IMatrix a;
  
  protected IVector b;
  
  protected IVector x;
  
  public Solver() {
    
  }

  /**Method for solving the linear equation system.
   * @return systems' X vector containing 
   */
  public abstract IVector solveX();

  public IMatrix getAMatrix() {
    return a;
  }

  /**Set linear system's matrix.
   * @param a matrix of the linear system
   */
  public void setAMatrix(IMatrix a) {
    this.a = a;
  }

  /**Set linear system's right side vector.
   * @param b the right side vector of the linear system
   */
  public void setBVector(IVector b) {
    this.b = b;
  }
  
  /**Set linear system's solution vector.
   * @param x solution vector of the linear system
   */
  public void setXVector(IVector x) {
    this.x = x;
  }
  
  /**Return linear system's right side vector.
   * @return right side vector of the linear system
   */
  public IVector getBVector() {
    return b;
  }

  /**Return linear system's solution vector
   * @return solution vector of the linear system
   */
  public IVector getXVector() {
    return x;
  }

  
 
  /**Method 
   * @return
   */
  public static ArrayList<String> getValidSolverTypesFromInsane() {
    ArrayList<String> solverTypesId = new ArrayList<String>(SolverType.values().length);
    for (int i = 0; i < SolverType.values().length; i++) {
      solverTypesId.add(SolverType.values()[i].label);
    }  
    return solverTypesId;
  }
    
  /**Returns a SolverType according to its name
   * @param label name of the SolverType
   * @return
   */
  public static SolverType getSolverType(String label) {
    SolverType solverType = SolverType.getSolverTypeFromId(label);
    return solverType;
  }
  
  /**
   * @param index
   * @return
   */
  public static SolverType getSolverType(int index) {
    return Solver.SolverType.getSolverTypeFromNumber(index);
  }
  
  /**
   * @param index
   * @return
   */
  public static String getSolverTypeLabel(int index) {
    SolverType sT = SolverType.getSolverTypeFromNumber(index);
    return sT.label;
  }
  
  /**
   * The factory method to create a object Solver.
   * solverType type of solver to be created
   * @return new Solver corresponding to the input parameters
   */
  public static Solver createInstance(SolverType solverType) {
    switch (solverType) {  
      case BabuskaPccgDiag:
        return new BabuskaPccgDiag();
      case BabuskaCrout:
        return new BabuskaCrout();
      case BabuskaCholesky:
        return new BabuskaCholesky();
      case BabuskaPccgIncompleteCholesky:
        return new BabuskaPccgIncompleteCholesky();
      case Cholesky:
        return new Cholesky();
      case Crout:
        return new Crout();
      case PreConditionedConjugateGradient:
        return new PreConditionedConjugateGradient();
      case PreConditionedConjugateGradientIncompleteCholesky:
        return new PreConditionedConjugateGradientIncompleteCholesky();
      case SkylineLdlt:
        return new SkylineLdlt();
      case SparseColtBiConjugateGradient:
        return new ColtSparseBiConjugateGradient();
      case SparseColtLuDecomposition:
        return new ColtSparseLuDecomposition();
      case SparseColtCholeskyDecomposition:
        return new ColtSparseCholeskyDecomposition();
      case SparseColtQrDecomposition:
        return new ColtSparseQrDecomposition();
      case DenseColtBiConjugateGradient:
        return new ColtDenseBiConjugateGradient();
      case DenseColtLuDecomposition:
        return new ColtDenseLuDecomposition();
      case DenseColtCholeskyDecomposition:
        return new ColtDenseCholeskyDecomposition();
      case DenseColtQrDecomposition:
        return new ColtDenseQrDecomposition();
      case Flame:
        return new Flame();
      case SuiteSparse:
        return new SuiteSparse();
      case BabuskaSuiteSparse:
        return new BabuskaSuiteSparse();
      case SuiteSparseGlobalLocal:
        return new SuiteSparse();
      case BabuskaSuiteSparseGlobalLocal:
        return new SuiteSparse();
      default:
        return new Crout();
    }
  }
  
  
  /**
   * Enumeration for the different types of Solvers, containing its number and label.
   */
  public enum SolverType {
    BabuskaPccgDiag(1,"Babuska Preconditioned Conjugate Gradient", MatrixType.IMatrix),
    BabuskaCrout(2, "Babuska with Crout", MatrixType.IMatrix),
    BabuskaCholesky(3, "Babuska with Cholesky", MatrixType.IMatrix),
    BabuskaPccgIncompleteCholesky(4, "Babuska Preconditioned Conjugate Gradient with Cholesky", MatrixType.IMatrix),
    Cholesky(5, "Cholesky", MatrixType.IMatrix),
    Crout(6, "Crout", MatrixType.IMatrix),
    PreConditionedConjugateGradient(7, "Preconditioned Conjugate Gradient", MatrixType.IMatrix),
    PreConditionedConjugateGradientIncompleteCholesky(8,"Preconditioned Conjugate Gradient with Incomplete Cholesky", MatrixType.IMatrix),
    SkylineLdlt(9, "LDL^T Decomposition with Skyline", MatrixType.Skyline),
    SparseColtBiConjugateGradient(10, "Sparse Biconjugate Gradient", MatrixType.SparseColtMatrix),
    SparseColtLuDecomposition(11, "Sparse LU Decomposition", MatrixType.SparseColtMatrix),
    SparseColtCholeskyDecomposition(12, "Sparse Cholesky Decomposition", MatrixType.SparseColtMatrix),
    SparseColtQrDecomposition(13, "Sparse QR Decomposition", MatrixType.SparseColtMatrix),
    DenseColtBiConjugateGradient(14, "Dense Biconjugate Gradient", MatrixType.DenseColtMatrix),
    DenseColtLuDecomposition(15, "Dense LU Decomposition", MatrixType.DenseColtMatrix),
    DenseColtCholeskyDecomposition(16, "Dense Cholesky Decomposition", MatrixType.DenseColtMatrix),
    DenseColtQrDecomposition(17, "Dense QR Decomposition", MatrixType.DenseColtMatrix),
    Flame(100, "Flame", MatrixType.Flame),
    SuiteSparse(200, "SuiteSparse", MatrixType.Sparse),
    BabuskaSuiteSparse(201, "Babuska SuiteSparse", MatrixType.Sparse),
    SuiteSparseGlobalLocal(210, "SuiteSparse for Global-Local", MatrixType.Sparse),
    BabuskaSuiteSparseGlobalLocal(211, "Babuska SuiteSparse for Global-Local", MatrixType.Sparse)
    ;
    
    private final int index;
    private final String label;
    private final MatrixType matrixType;
    
    
    private SolverType(int num, String name, MatrixType matrixType) {
      this.index = num;
      this.label = name;
      this.matrixType = matrixType;
    }
    
    public MatrixType getMatrixType() {
      return this.matrixType;
    }
    
    
    /**Method that returns a SolverType object represented by a integer value.
     * @param index integer value that represents a unique SolverType
     * @return
     */
    public static SolverType getSolverTypeFromNumber(int index) {
      for (int i = 0; i < SolverType.values().length; i++) {
        if (SolverType.values()[i].index == index) {
          return SolverType.values()[i];
        }
      }
      return SolverType.Crout;
    }
      
    /**Method that returns a SolverType object represented by a String.
     * @param label string that represents a SolverType name
     * @return
     */
    public static SolverType getSolverTypeFromId(String label) {
      for (int i = 0; i < SolverType.values().length; i++) {
        if (SolverType.values()[i].label.equals(label)) {
          return SolverType.values()[i];
        }
      }
      return null;
    }
  }
}  
