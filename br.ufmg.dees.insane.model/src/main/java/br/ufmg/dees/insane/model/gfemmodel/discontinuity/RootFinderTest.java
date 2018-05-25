package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import org.apache.commons.math3.analysis.UnivariateFunction;
import org.apache.commons.math3.analysis.differentiation.DerivativeStructure;
import org.apache.commons.math3.analysis.differentiation.UnivariateDifferentiableFunction;
import org.apache.commons.math3.analysis.solvers.BrentSolver;
import org.apache.commons.math3.analysis.solvers.NewtonRaphsonSolver;
import org.apache.commons.math3.exception.DimensionMismatchException;

public class RootFinderTest {

  public static void main(String[] args) {
    // TODO Auto-generated method stub
    
    // Newton-Raphson solver
    NewtonRaphsonSolver solver1 = new NewtonRaphsonSolver(1e-16);
    System.out.println(solver1.solve(100, new f1(), 0.0, 1.0));
    
    // Brent solver
    BrentSolver solver2 = new BrentSolver(1E-12);       
    UnivariateFunction f2 = (double x) -> Math.cos(x);
    System.out.println(solver2.solve(1000, f2, 0, Math.PI));
    
    BrentSolver solver3 = new BrentSolver(1e-16);
    UnivariateFunction f3 = new fct(8.0);
    System.out.println(solver3.solve(1000, f3, -10, 0));
    
    UnivariateFunction f4 = new SchollmannFunction(15000.0, -120.0, -60.0);
    System.out.println(solver3.solve(1000, f4, -Math.PI / 2, Math.PI / 2));
  }
  
  private static class f1 implements UnivariateDifferentiableFunction {
    public DerivativeStructure value(DerivativeStructure t) throws
    DimensionMismatchException {
       return t.cos().subtract(t);
    }

    public double value(double x) {
       return Math.cos(x) - x;
    }
 }
  
  private static class fct implements UnivariateFunction {

    private double c;

    public fct(double c) {
        this.c = c;
    }
    
    public double value(double x) {
      return Math.pow(x, 2) + (2 * x) - c;
    }
    
  }
  
  private static class SchollmannFunction implements UnivariateFunction {
    private double kI;
    private double kII;
    private double kIII;

    public SchollmannFunction(double kI, double kII, double kIII) {
        this.kI = kI;
        this.kII = kII;
        this.kIII = kIII;
    }
    
    public double value(double phi) {
      return -6 * kI * Math.tan(phi / 2) - kII * (6 - 12 * Math.pow(Math.tan(phi / 2), 2)) +
          ((4 * kI - 12 * kII * Math.tan(phi / 2)) * (-6 * kI * Math.tan(phi / 2) - kII * (6 - 12 * Math.pow(Math.tan(phi / 2), 2))) -
          32 * Math.pow(kIII, 2) * Math.tan(phi / 2) * Math.pow(1 + Math.pow(Math.tan(phi / 2), 2), 2)) * 
          (Math.pow(Math.pow(4 * kI - 12 * kII * Math.tan(phi / 2), 2) + 64 * Math.pow(kIII, 2) * Math.pow(1 + Math.pow(Math.tan(phi / 2), 2), 2), -0.5));
    }
    
  }

}
