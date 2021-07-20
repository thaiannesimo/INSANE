package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * This class represents a phase-field prescribed degeneration
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldPrescribedDegeneration extends PrescribedDegeneration {
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  
  

  /**
   * 
   */
  public PhaseFieldPrescribedDegeneration() {
    super();
  }

  /**
   * This method mounts the phase-field constitutive matrix.
   * @return Phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix c = ((PhaseFieldConstitutiveModel) repr.getCm()).mountPfCt(am, this.getMaterial(), repr.getConstitutiveVariables());
    return am.modifyDualInternalVariablesOperator(c, this.getGeometricProperties());
  }
  
  /**
   * Updates the phase-field dual internal variables
   * @param v
   * @throws Exception
   */
  public void updatePfDualInternalVariable(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
  }
  
  @Override
  public Object clone() throws CloneNotSupportedException {
    PhaseFieldPrescribedDegeneration pdg = new PhaseFieldPrescribedDegeneration();
    pdg.setLabel(this.getLabel());
    pdg.setOriginalLabel(this.getOriginalLabel());
    pdg.setRepresentation(this.getRepresentation());
    pdg.setMaterialPoints(this.getMaterialPoints());
    pdg.setArea(this.getArea());
    pdg.setFormFactorY(this.getFormFactorY());
    pdg.setFormFactorZ(this.getFormFactorZ());
    pdg.setHeight(this.getHeight());
    pdg.setIx(this.getIx());
    pdg.setIy(this.getIy());
    pdg.setIz(this.getIz());
    pdg.setMaterial(this.getMaterial());
    pdg.setThickness(this.getThickness());
    pdg.setMeshFreeValues((HashMap<String, Object>) this.getMeshFreeValues().clone());
    return pdg;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if(am instanceof PhaseFieldStaggeredAnalysisModel) {
      return true;
    }
    return false;
  }
  
  
  

}
