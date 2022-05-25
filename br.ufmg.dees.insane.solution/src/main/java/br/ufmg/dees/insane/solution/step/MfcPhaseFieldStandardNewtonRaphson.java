package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.MfcPhaseFieldFemAssembler;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MfcPhaseFieldStandardNewtonRaphson extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {

  @Override
  public IVector getDxp() {
    IVector resp;
    resp = ((MfcPhaseFieldFemAssembler) this.assembler).getCompleteDisplacementVector(this.dxp);
    return resp;
  }

  @Override
  public IVector getDxq() {
    IVector resp;
    resp = ((MfcPhaseFieldFemAssembler) this.assembler).getCompleteDisplacementVector(this.dxq);
    return resp;
  }
}
