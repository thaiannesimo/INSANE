package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.MfcFemAssemblerSparse;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MfcStandardNewtonRaphson extends StandardNewtonRaphson {
  @Override
  public IVector getDxp() {
    IVector resp;
    resp = ((MfcFemAssemblerSparse) this.assembler).getCompleteDisplacementVector(this.dxp);
    return resp;
  }

  @Override
  public IVector getDxq() {
    IVector resp;
    resp = ((MfcFemAssemblerSparse) this.assembler).getCompleteDisplacementVector(this.dxq);
    return resp;
  }
}
