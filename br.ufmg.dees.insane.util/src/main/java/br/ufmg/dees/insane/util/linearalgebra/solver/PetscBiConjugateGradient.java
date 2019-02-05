package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparsePetscMatrix;

import insanepetsc.PestcJni;

public class PetscBiConjugateGradient extends Solver {

  @Override
  public IVector solveX() {
    SparsePetscMatrix a = (SparsePetscMatrix) this.getAMatrix();
    double[] x = PestcJni.solver(a.getRowPointer(), a.getColumnPointer(), a.getAx(),
        a.getDnnz(), a.getOnnz(), this.getBVector().getVector(),
        a.getSizeOfXuLocal(), a.getSizeOfXuGlobal(), a.getCommunicator());
    this.x.set(x);
    
    return this.x;
  }

}
