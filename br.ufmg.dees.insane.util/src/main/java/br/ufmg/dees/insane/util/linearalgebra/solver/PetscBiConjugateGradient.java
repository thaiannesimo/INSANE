package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparsePetscMatrix;

import cern.colt.Arrays;
import insanepetsc.PestcJni;

public class PetscBiConjugateGradient extends Solver {

  @Override
  public IVector solveX() {
    SparsePetscMatrix a = (SparsePetscMatrix) this.getAMatrix();
    double[] x_petsc = new double[a.getSizeOfXuLocal()];

    double[] y = PestcJni.solver(a.getRowPointer(), a.getColPtrMapped(), a.getAx(),
        a.getDnnz(), a.getOnnz(), this.getBVector().getVector(),
        a.getSizeOfXuLocal(), a.getSizeOfXuGlobal(), x_petsc);
    
    System.out.println("Rank " + a.rank + " results: " + Arrays.toString(x_petsc));
    
    this.x = new IVector(x_petsc);
    
    return this.x;
  }

}
