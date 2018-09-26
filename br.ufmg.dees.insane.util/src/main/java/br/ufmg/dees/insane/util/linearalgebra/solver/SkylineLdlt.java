package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SkylineMatrix;

public class SkylineLdlt extends Solver {

  @Override
  public IVector solveX() {
    return ((SkylineMatrix) this.getAMatrix()).ldltSolver(this.getBVector(), 3);
  }

}
