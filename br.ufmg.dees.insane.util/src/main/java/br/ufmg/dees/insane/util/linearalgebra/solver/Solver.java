package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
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

  /**Return linear system's solution vector.
   * @return solution vector of the linear system
   */
  public IVector getXVector() {
    return x;
  }

  
  /**Returns an arraylist containing all SolverTypes names.
   * @return
   */
  public static ArrayList<String> getValidSolverTypesFromInsane() {
    ArrayList<String> solverTypesId = new ArrayList<String>(SolverType.values().length);
    for (int i = 0; i < SolverType.values().length; i++) {
      solverTypesId.add(SolverType.values()[i].label);
    }  
    return solverTypesId;
  }
    
  /**Returns a SolverType according to the string argument.
   * @param label name of the SolverType
   * @return SolverType
   */
  public static SolverType getSolverType(String label) {
    SolverType solverType = SolverType.getSolverTypeFromId(label);
    return solverType;
  }
  
  /**Returns a SolverType according to the index argument.
   * @param index integer number that represents a SolverType enumeration
   * @return SolverType
   */
  public static SolverType getSolverType(int index) {
    return Solver.SolverType.getSolverTypeFromNumber(index);
  }
  
  /**Returns the string representation of a SolverType according to the index argument.
   * @param index integer number of the SolverType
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
      case BabuskaCroutSqrtAbs:
    	return new BabuskaCroutSqrtAbs();  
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
      case ColtSparseConjugateGradient:
        return new ColtSparseConjugateGradient();
      case ColtSparseBiConjugateGradient:
        return new ColtSparseBiConjugateGradient();
      case ColtSparseLuDecomposition:
        return new ColtSparseLuDecomposition();
      case ColtSparseCholeskyDecomposition:
        return new ColtSparseCholeskyDecomposition();
      case ColtSparseQrDecomposition:
        return new ColtSparseQrDecomposition();
      case ColtDenseConjugateGradient:
        return new ColtDenseConjugateGradient();
      case ColtDenseBiConjugateGradient:
        return new ColtDenseBiConjugateGradient();
      case ColtDenseLuDecomposition:
        return new ColtDenseLuDecomposition();
      case ColtDenseCholeskyDecomposition:
        return new ColtDenseCholeskyDecomposition();
      case ColtDenseQrDecomposition:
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
    Crout(1, "Crout"),
    Cholesky(2, "Cholesky"),
    SkylineLdlt(3, "LDL^T Decomposition with Skyline"),
    SuiteSparse(200, "SuiteSparse"),
    Flame(100, "Flame"),
    ColtSparseConjugateGradient(10, "Sparse Conjugate Gradient"),
    ColtSparseBiConjugateGradient(11, "Sparse Biconjugate Gradient"),
    ColtSparseLuDecomposition(12, "Sparse LU Decomposition"),
    ColtSparseCholeskyDecomposition(13, "Sparse Cholesky Decomposition"),
    ColtSparseQrDecomposition(14, "Sparse QR Decomposition"),
    ColtDenseConjugateGradient(15, "Dense Conjugate Grandient"),
    ColtDenseBiConjugateGradient(16, "Dense Biconjugate Gradient"),
    ColtDenseLuDecomposition(17, "Dense LU Decomposition"),
    ColtDenseCholeskyDecomposition(18, "Dense Cholesky Decomposition"),
    ColtDenseQrDecomposition(19, "Dense QR Decomposition"),
    BabuskaPccgDiag(4,"Babuska Preconditioned Conjugate Gradient"),
    BabuskaCrout(5, "Babuska with Crout"),
    BabuskaCroutSqrtAbs(501, "Babuska with Crout - SqrtAbs"),
    BabuskaCholesky(6, "Babuska with Cholesky"),
    BabuskaPccgIncompleteCholesky(7, "Babuska Preconditioned Conjugate Gradient with Cholesky"),
    PreConditionedConjugateGradient(8, "Preconditioned Conjugate Gradient"),
    PreConditionedConjugateGradientIncompleteCholesky(9,"Preconditioned Conjugate Gradient with Incomplete Cholesky"),
    BabuskaSuiteSparse(201, "Babuska SuiteSparse"),
    BabuskaSuiteSparseGlobalLocal(211, "Babuska SuiteSparse for Global-Local"),
    SuiteSparseGlobalLocal(210, "SuiteSparse for Global-Local");
    
    private int index;
    private String label;
   
    
    private SolverType(int num, String name) {
      this.index = num;
      this.label = name;
    } 
    
    /**Method that returns a SolverType object represented by a integer value.
     * @param index integer value that represents a unique SolverType
     * @return SolverType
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
     * @return SolverType
     */
    public static SolverType getSolverTypeFromId(String label) {
      for (int i = 0; i < SolverType.values().length; i++) {
        if (SolverType.values()[i].label.equals(label)) {
          return SolverType.values()[i];
        }
      }
      return null;
    }
    
    public int getIndex() {
      return this.index;
      
    }
  }
}  
