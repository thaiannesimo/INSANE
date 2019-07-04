package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparsePetscMatrix;

import insanepetsc.PetscJni;


public class PetscBiConjugateGradient extends Solver {

  @Override
  public IVector solveX() {
    SparsePetscMatrix a = (SparsePetscMatrix) this.getAMatrix();
    double[] y = PetscJni.solverKSPGROPPCG(a.getRowPointer(), a.getColPtrMapped(), a.getAx(),
        a.getDnnz(), a.getOnnz(), this.getBVector().getVector(),
        a.getSizeOfXuLocal()); 
    this.x = new IVector(y);
    
    return this.x;
  }


}
