package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * This class represents a phase-field prescribed degeneration
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldPrescribedDegeneration extends PrescribedDegeneration {
  
  /**
   * This method mounts the phase-field constitutive matrix.
   * @return Phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix c = ((PhaseFieldStaggeredConstitutiveModel) repr.getCm()).mountPfCt(am, this.getMaterial(), repr.getConstitutiveVariables());
    return am.modifyDualInternalVariablesOperator(c, this.getGeometricProperties());
  }
  

}
