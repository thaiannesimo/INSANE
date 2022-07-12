package br.ufmg.dees.insane.solution.step;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

public class PhaseFieldBoundConstrainedSolverPetsc extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {

/**
 * This class uses the Petsc library to calculate the convergence of the
 * phase-field.
 * 
 * 
 * Warning: To use this class and this branch you need to download the PETSc library on your computer together with openBLAS. 
 * In addition, it needs to be on linux, and correctly set the JAVA_HOME and PETSC_DIR. 
 * Put LD_PRELOAD in Environment in Run COnfiguration the library: /lib/jvm/java-17-oracle/lib/libjsig.so. 
 * It is worth mentioning that if you use MKL for BLAS and LAPACK, you need to put other loads in PRELOAD, such as: /lib/jvm/jdk-17/lib/libjsig.so:/opt/intel/oneapi/mkl/2022.0. 2/lib/intel64/libmkl_def.so.2:/opt/intel/oneapi/mkl/2022.0.2/lib/intel64/libmkl_avx2.so.2:/opt/intel/oneapi/mkl/2022.0.2/lib/ intel64/libmkl_core.so.2:/opt/intel/oneapi/mkl/2022.0.2/lib/intel64/libmkl_intel_lp64.so.2:/opt/intel/oneapi/mkl/2022.0.2/lib/intel64/libmkl_intel_thread. so.2:/opt/intel/oneapi/compiler/2022.0.2/linux/compiler/lib/intel64_lin/libiomp5.so. 
 * For more information, see the dissertation by Matheus Moreno Fortes 2022 in chapter 3 and appendix A.
 * 
 * @author Matheus Moreno Fortes
 * @since May, 2021
 */
  
  private static final long serialVersionUID = 1L;
  
  private double[] inferiorxFi;
  private IVector restrictedFFi;

  private static final double ZERO = 1E-15;

  public PhaseFieldBoundConstrainedSolverPetsc() {
    super();
    PhaseFieldStaggeredConstitutiveModel.historicSolver = false;
  }

  /**
   * This method converges the phase-field variables through Petsc.
   * 
   * @throws Exception
   */

  @Override
  protected void convergePhaseField() throws Exception {

    for (int i = 0; i < numMaxIterations; i++) {

      double[] auxiliaryxFi;
      double[] auxiliaryfFi;

      System.out.printf("BOUND PETSC\n");
      // iterations phase field
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
      dxFi = new IVector(xFi.getSize());
      fFi = new IVector(xFi.getSize());
      fFi = ((PhaseFieldAssembler) assembler).getPfFp();
      cuuFi = ((PhaseFieldAssembler) assembler).getPfIncrementalCuu();

      // Auxiliary vector of xFi and fFi to be assembled to pass to Petsc
      auxiliaryxFi = new double[xFi.getVector().length];
      auxiliaryfFi = new double[fFi.getVector().length];

      // Auxiliary vector of xFi and fFi to be assembled to pass to Petsc
      for (int j = 0; j < auxiliaryxFi.length; j++) {
        auxiliaryxFi[j] = xFi.getVector()[j];
        auxiliaryfFi[j] = -fFi.getVector()[j];
      }

      // Solving for Petsc
      auxiliaryxFi = new PetscJNI().rslsmethod(((SparseMatrix) cuuFi).getAi(), ((SparseMatrix) cuuFi).getAp(), ((SparseMatrix) cuuFi).getAx(), auxiliaryfFi, auxiliaryxFi, inferiorxFi);

      // checking if the entire matrix of inactive phase-field is empty
      boolean ckeckinactive = true;
      for (int j = 0; j < auxiliaryxFi.length; j++) {
        if (auxiliaryxFi[j] != inferiorxFi[j]) {
          ckeckinactive = false;
        }
      }

      if (ckeckinactive) {
        convResultFi = true;
        this.hasChanged();
        this.setChanged();
        this.notifyObservers();
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        System.out.println("Matriz Inativa Vazia");
        return;
      }

      // Calculating dxFi
      xFi.setVector(auxiliaryxFi);
      dxFi.scaleAdd(-1, initialXFi, xFi);
      restrictedFFi = restrictionOperator(fFi);
      IVector dSearch = dxFi;

      // Initiate the live search solver with the value to lower
      BacktrackingArmijoLineSearch lineSearch = new BacktrackingArmijoLineSearch(restrictionOperator(fFi).norm());
      do {
        // Get the next lambda for the line search
        double lambda = lineSearch.getLambda();

        // Perform the line search
        this.lineSearchStep(lambda, dSearch);

        // Set the line search step value
        lineSearch.setFdx(restrictedFFi.norm());

        // System.out.println("Entrou aqui 1");
        // Checks convergence
        if (lineSearch.checkConvergence()) {
          dxFi = dSearch.scale2(lambda);
          break;
        }
        // System.out.println("Entrou aqui 2");
        // Updates lambda
      } while (lineSearch.updateLambda());

      // Get values from steepest descent (in case it don't converge)
      if (!lineSearch.isConvergence()) {
        double lambda = lineSearch.getSteepestLambda();

        this.lineSearchStep(lambda, dSearch);

        dxFi = dSearch.scale2(lambda);
        // System.out.println("Entrou aqui 3");
      }

      //((PhaseFieldAssembler) assembler).setXufi(xFi);
      this.setFiConvergence();
      this.hasChanged();
      this.setChanged();
      this.notifyObservers();
      if (!convResultFi) {
        currentIterationFi++;
      } else {
        this.initialXFi = this.xFi;
        currentIterationFi = 1;
        break;
      }
    }
  }

//  @Override
//  public void setFiConvergence() {
//    convResultFi = restrictedFFi.norm() < tolerance;
//    DecimalFormat fmt = new DecimalFormat();
//    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
//    fsym.setDecimalSeparator('.');
//    fmt.setDecimalFormatSymbols(fsym);
//    fmt.applyPattern("0.0000E00");
//    System.out.println("LF = " + fmt.format(loadFactorTotal) + ", G. Ite. = " + currentGlobalIteration + 
//            ", PF Ite.    = " + currentIterationFi + ", PF. Error = " + fmt.format(restrictedFFi.norm()));
//  }

  @Override
  public void execute() throws Exception {

    // Auxiliary vector of inferior limit to pass to Petsc
    xFi = ((PhaseFieldAssembler) assembler).getXufi();
    this.inferiorxFi = new double[xFi.getVector().length];
    for (int j = 0; j < inferiorxFi.length; j++) {
      this.inferiorxFi[j] = xFi.getVector()[j];
    }
    super.execute();
  }

  /**
   * Perform a line search iteration and updates xFi, fFi and restrictedFFi.
   * 
   * @param lambda the scalar of search
   * @param dSearch the direction of search
   * @throws Exception getPfFp
   */
  private void lineSearchStep(double lambda, IVector dSearch) throws Exception {

    // Defining stageXFi = inferiorxFi
    IVector stageXFi = new IVector(inferiorxFi.length);
    stageXFi.set(inferiorxFi);

    // Scales the search direction with the scalar
    IVector dSearchj = dSearch.scale2(lambda);

    // Sum with the initial X from local iteration
    xFi = initialXFi.add2(dSearchj);

    // Project XFi to between bounds
    this.projectorOperator(stageXFi);

    ((PhaseFieldAssembler) assembler).setXufi(xFi);
    fFi = ((PhaseFieldAssembler) assembler).getPfFp();

    // Eliminates residue values that don't contribute to convergence
    restrictedFFi = restrictionOperator(fFi);
  }

  /**
   * Eliminates index that don't contribute to residue convergence.
   * 
   * @param residue the fFi
   * @return fteta the retricted fFi
   */
  private IVector restrictionOperator(IVector residue) {

    // Defining stageXFi = inferiorxFi
    IVector stageXFi = new IVector(inferiorxFi.length);
    stageXFi.set(inferiorxFi);

    IVector fteta = (IVector) residue.clone();

    for (int i = 0; i < xFi.getSize(); i++) {
      // Elements that are in upper bound and the residue is > 0
      if (isZero(xFi.getElement(i) - 1)) {
        fteta.setElement(i, Math.min(fFi.getElement(i), 0));
        // Elements that are in lower bound and the residue is < 0
      } else if (isZero(xFi.getElement(i) - stageXFi.getElement(i))) {
        fteta.setElement(i, Math.max(fFi.getElement(i), 0));
        // The rest of the elements won't change
      } else {
        continue;
      }
    }

    return fteta;
  }

  /**
   * Project xFi to the bounds.
   * 
   * @param stageXFi the lower bound
   */
  private void projectorOperator(IVector stageXFi) {
    for (int i = 0; i < stageXFi.getSize(); i++) {
      if (xFi.getElement(i) > 1) {
        xFi.setElement(i, 1);
      } else if (xFi.getElement(i) < stageXFi.getElement(i)) {
        xFi.setElement(i, stageXFi.getElement(i));
      }
    }

  }

  /**
   * Check if a double corresponds to 0.
   * 
   * @param value to compare
   * @return boolean is 0
   */
  private boolean isZero(double value) {
    double aux = Math.abs(value);
    return aux <= PhaseFieldBoundConstrainedSolverPetsc.ZERO;
  }

}