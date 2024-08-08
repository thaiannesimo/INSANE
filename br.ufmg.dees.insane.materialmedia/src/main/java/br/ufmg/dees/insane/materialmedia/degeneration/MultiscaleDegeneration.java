package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class MultiscaleDegeneration extends PhaseFieldPrescribedDegeneration {
  
  private static final long serialVersionUID = 1L;
  
  private String modelLabel; 
  
  public MultiscaleDegeneration() {
    super();
  }

  @Override
  public IMatrix mountCt() throws Exception {
    
    Representation repr = this.getRepresentation();
    HashMap<Object,Object> cv = repr.getConstitutiveVariables();
    return ((IMatrix)cv.get(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX));
    
  }
  
  @Override 
  public IMatrix mountPfCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    HashMap<Object,Object> cv = repr.getConstitutiveVariables();
    IMatrix c = (IMatrix)cv.get(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX);
    return am.modifyDualInternalVariablesOperator(c, this.getGeometricProperties());
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    HashMap<Object,Object> cv = repr.getConstitutiveVariables();
    cv.put(PhaseFieldMacroscaleConstitutiveModel.STRAINS, v);
    
    IVector stress = (IVector)cv.get(PhaseFieldMacroscaleConstitutiveModel.STRESS);
    cv.put(Degeneration.IVAR, v);
    cv.put(Degeneration.DIVAR, stress);
    
    return stress;

  }
  
  @Override
  public Object clone() throws CloneNotSupportedException {
    MultiscaleDegeneration pdg = new MultiscaleDegeneration();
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
    pdg.setModelLabel(this.getModelLabel());
    pdg.setMeshFreeValues((HashMap<String, Object>) this.getMeshFreeValues().clone());
    return pdg;
  }

  public String getModelLabel() {
    return modelLabel;
  }

  public void setModelLabel(String modelLabel) {
    this.modelLabel = modelLabel;
  }  
}
