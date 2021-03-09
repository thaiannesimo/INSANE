package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.NeuralNetworkConstitutiveModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * This class represents a neural network prescribed degeneration
 * 
 * @author Álefe Freitas Figueiredo
 * @since February, 2021
 */

public class NeuralNetworkPrescribedDegeneration extends PrescribedDegeneration {

  public static final String stepCount = "stepCount";

  public static final String iterationCount = "iterationCount";
  
  private static final long serialVersionUID = 1L;

  /**
   * This method mounts the neural network constitutive matrix.
   * 
   * @return Neural network constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IMatrix c = ((NeuralNetworkConstitutiveModel) repr.getCm()).mountCt(am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    return am.modifyDualInternalVariablesOperator(c, this.getGeometricProperties());

  }

  /**
   * Updates the neural networks dual internal variables
   * 
   * @param v
   * @throws Exception
   */
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {

    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    this.getRepresentation().getConstitutiveVariables().put(NeuralNetworkPrescribedDegeneration.iterationCount,  ((int) this.getRepresentation().getConstitutiveVariables().get(NeuralNetworkPrescribedDegeneration.iterationCount)) + 1);

    return stress;
  }

  @Override
  public Object clone() throws CloneNotSupportedException {
    NeuralNetworkPrescribedDegeneration pdg = new NeuralNetworkPrescribedDegeneration();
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
