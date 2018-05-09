package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a Global-Local degeneration, i.e., a
 * degeneration (material point) which can be represented in two
 * different models (e.g., a global model and a local one). As this
 * integration point can be mapped into two different natural coordinates
 * systems, it has two different representations: the {@link Degeneration}
 * 'representation' attribute (the mother class representation), which
 * relates to a specific Model (global or local) and to a specific natural
 * coordinates system; and an 'additionalRepresentation', which relates
 * to the other model (local or global) and to another natural coordinates
 * system. It is particularly useful in two-scale nonlinear analysis, in which
 * two models are solved concurrently and the material point history needs to
 * be computed in two different domains. 
 * 
 * <p>Besides that, this degeneration needs to know the models and elements
 * that it belongs to. Therefore it has keys which are used to store some 
 * information inside its map (that comes from {@link PrescribedDegeneration}).
 * 
 * <p>So, this degeneration type talks to two different models, and therefore,
 * needs to be represented in two different natural coordinates system.
 * 
 * @author Humberto Monteiro.
 *
 */
public class GlobalLocalDegeneration extends Degeneration {

  private static final long serialVersionUID = 1L;
  
  /** An additional representation. (see above) */
  private Representation  additionalRepresentation; 
  
  /** The global element related to this degeneration. */
  public static final String GLOBAL_ELEMENT = "GLOBAL_ELEMENT";

  /** The local element related to this degeneration. */
  public static final String LOCAL_ELEMENT = "LOCAL_ELEMENT";

  /**
   * Returns the additional representation (related to other
   * natural coordinate system).
   * 
   * @return The additional representation.
   */
  public Representation getAdditionalRepresentation() {
    return additionalRepresentation;
  }

  /**
   * Sets the the additional representation (related to other
   * natural coordinate system).
   * 
   * @param additionalRepresentation Another representation.
   */
  public void setAdditionalRepresentation(Representation additionalRepresentation) {
    this.additionalRepresentation = additionalRepresentation;
  }

  @Override
  public IMatrix mountC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix mountCt() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }
  
  /**
   * Modifies matrix of the Internal Variable Operator according to the material properties.
   * 
   * @author Larissa Novelli
   * 
   * @param b The matrix representing the transformation between internal variable and state variable (B).
   * @return The matrix B modified.
   */
  public IMatrix internalVariableOperatorModifierAdditonalRepresentation(IMatrix b) {
    return this.getAdditionalRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, this.getMaterial().getPt());
  }

  /**
   * Mounts the DualInternalVariable Vector for the additional Representation of the degeneration.
   * 
   * @author Larissa Novelli.
   * 
   * @param v The InternalVariable of this Degeneration.
   * @return The DualInternalVariable Vector of this Degeneration.
   * @throws Exception An Exception can be thrown
   */
  public IVector mountDualInternalVariableVectorAdditionalRepresentation(IVector v) throws Exception {
    Representation repr = this.getAdditionalRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getAdditionalRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getAdditionalRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }
  
  /**
   * Mounts the DualInternalVariable Vector for the additional Representation of the degeneration.
   * 
   * @author Larissa Novelli.
   * 
   * @param v The InternalVariable of this Degeneration.
   * @return The DualInternalVariable Vector of this Degeneration.
   * @throws Exception An Exception can be thrown
   */
  public IVector mountDualInternalVariableVector2(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }

} // end class
