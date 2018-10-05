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

  public void setAMatrix(IMatrix a) {
    this.a = a;
  }

  public IVector getBVector() {
    return b;
  }

  public void setBVector(IVector b) {
    this.b = b;
  }

  public IVector getXVector() {
    return x;
  }

  public void setXVector(IVector x) {
    this.x = x;
  }
 
  /**
   * @param index
   * @return
   */
  public static ArrayList<String> getValidSolverTypesFromInsane() {
    ArrayList<String> solverTypesId = new ArrayList<String>(SolverType.values().length);
    for (int i = 0; i < SolverType.values().length; i++) {
      solverTypesId.add(SolverType.values()[i].label);
    }  
    return solverTypesId;
  }
  
  /**
   * @param label
   * @return
   */
  public static int getSolverType(String label) {
    SolverType sT = SolverType.getSolverTypeFromId(label);
    return sT.index;
  }
  
  public static String getSolverTypeLabel(int index) {
    SolverType sT = SolverType.getSolverTypeFromNumber(index);
    return sT.label;
  }
  
  /**
   * The factory method to create a object Solver.
   * @param type integer value for Solver's type
   * @return a new instance 
   */
  public static Solver createInstance(int type) {
    SolverType sT = Solver.SolverType.getSolverTypeFromNumber(type);

    switch (sT) {  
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
      case ColtBiConjugateGradient:
        return new ColtBiConjugateGradient();
      case ColtLuDecomposition:
        return new ColtLuDecomposition();
      case ColtCholeskyDecomposition:
        return new ColtCholeskyDecomposition();
      case ColtQrDecomposition:
        return new ColtQrDecomposition();
      case Flame:
        return new Flame();
      case SuitSparse:
        return new SuitSparse();
      case BabuskaSuitSparse:
        return new BabuskaSuitSparse();
      default:
        return new Crout();
    }
  }
  
  
  private enum SolverType {
    BabuskaPccgDiag(1,"Babuska Preconditioned Conjugate Gradient"),
    BabuskaCrout(2, "Babuska with Crout"),
    BabuskaCholesky(3, "Babuska with Cholesky"),
    BabuskaPccgIncompleteCholesky(4, "Babuska Preconditioned Conjugate Gradient with Cholesky"),
    Cholesky(5, "Cholesky"),
    Crout(6, "Crout"),
    PreConditionedConjugateGradient(7, "Preconditioned Conjugate Gradient"),
    PreConditionedConjugateGradientIncompleteCholesky(8,"Preconditioned Conjugate Gradient with Incomplete Cholesky"),
    SkylineLdlt(9, "LDL^T Decomposition with Skyline"),
    ColtBiConjugateGradient(10, "Biconjugate Gradient"),
    ColtLuDecomposition(11, "Parallel LU Decomposition"),
    ColtCholeskyDecomposition(12, "Parallel Cholesky Decomposition"),
    ColtQrDecomposition(13, "Parallel QR Decomposition"),
    Flame(100, "Flame"),
    SuitSparse(200, "SuitSparse"),
    BabuskaSuitSparse(201, "Babuska SuitSparse")
    ;
    
    private final int index;
    private final String label;
    
    
    private SolverType(int num, String name) {
      this.index = num;
      this.label = name;
    }
    
    
    /**
     * @param index
     * @return
     */
    public static SolverType getSolverTypeFromNumber(int index) {
      
      for (int i = 0; i < SolverType.values().length; i++) {
        if (SolverType.values()[i].index == index) {
          return SolverType.values()[i];
        }
      }
      
      return null;
    }
      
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
