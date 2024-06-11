package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

public class MultiscaleDegeneration extends PhaseFieldPrescribedDegeneration {
  
  private static final long serialVersionUID = 1L;
  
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
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    HashMap<Object,Object> cv = repr.getConstitutiveVariables();
    cv.put(PhaseFieldMacroscaleConstitutiveModel.STRAINS, v);
    return ((IVector)cv.get(PhaseFieldMacroscaleConstitutiveModel.STRESS));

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
    pdg.setMeshFreeValues((HashMap<String, Object>) this.getMeshFreeValues().clone());
    return pdg;
  }
    
}
