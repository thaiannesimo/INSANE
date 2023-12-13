package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PhaseFieldStaggeredAnalysisModelMeshfree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PhaseFieldPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a ProblemDriver used in phase-field for staggered solver and Smoothed Pim.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PhaseFieldPhysicallyNonLinearSmoothedPim extends PhysicallyNonlinearSmoothedPim {
  
  /**
   * A method to obtain a descritive text for the additional state variable.
   * @return a String with the Additional State Variable
   */
  public String getAdditionalStateVariableLabel() {
    return "Phase-Field";
  }
  
  
  /**
   * This method mounts the element incremental phase-field stiffness matrix for a staggered solver. 
   * @param smoothDom SmoothingDomain
   * @return Stiffness matrix c
   */
  public IMatrix getPfIncrementalC(SmoothingDomain smoothDom) throws Exception {
    
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    
    //The number of nodes of the support domain, defining the size of the stiffness matrix
    int matrixsize = generalSd.getNodesList().size();
    
    //The shape functions
    IMatrix shapefunction = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS); 
    
    //The smoothed internal variables operator
    //IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    
    //The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
    IMatrix smoothedShapeFunctions = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
    
    /*
     * The cartesian coordinates of the nodes of this support domain 
     */
    IMatrix cartesianNodalCoordsMatrix = generalSd.getLocalCartesianNodalCoordsMatrix();

    //The internal variables operator
    AnalysisModel analysisModel = generalSd.getAnalysisModel();
    IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeAdditionalInternalVariablesOperator(shapefunction, smoothedShapeFunctions, 
        cartesianNodalCoordsMatrix);

    //The constitutive matrix
    IMatrix matrixC = ((PhaseFieldPrescribedDegeneration) generalSd.getDegeneration()).mountPfCt();

    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(shapefunction, 
        cartesianNodalCoordsMatrix, generalSd.getDegeneration().getGeometricProperties());
    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
    //        .getGeometricProperties());
    
    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
   
    IMatrix stiffnessMatrix = new IMatrix(matrixsize, matrixsize);
    
    IMatrix k1 = new IMatrix(matrixsize, matrixC.getNumCol());
    k1.mulTransposeLeft(matrixB, matrixC);
    stiffnessMatrix.mul(k1, matrixB);
    stiffnessMatrix.scale(smoothingArea * intFactor);
    
    return stiffnessMatrix;
    
  }   
  
  
  /**
   * Get the residual values of phase-field.
   * @param smoothDom SmoothingDomain.
   * @return A Vector with the residual phase-field.
   */
  public IVector getPfF(SmoothingDomain smoothDom) throws Exception {
    
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    
    int sizeOfResidualVector = generalSd.getNodesList().size();
    //Initialization of the vector 
    IVector res = new IVector (sizeOfResidualVector);
    
    //Update Values
    IVector def = this.calculatesPfDeformations(smoothDom);
    Degeneration degeneration = smoothDom.getDg();
    Representation repr = degeneration.getRepresentation();
    Material mat = degeneration.getMaterial();
    HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
    HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
    ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, generalSd.getAnalysisModel(), mat, cv, previous);    
        
    //The shape functions
    IMatrix shape = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS); 
    
    //The smoothed internal variables operator
    //IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    
    //The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
    IMatrix smoothedShapeFunctions = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
    
    //The matrix of nodal coordinates
    IMatrix coords = generalSd.getLocalCartesianNodalCoordsMatrix();
    
    // Mounting the shape Functions
    AnalysisModel analysisModel = generalSd.getAnalysisModel();
    IVector shapeFunction = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeShapeFunctions(shape,coords);
    
    //The transformation matrix
    //IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shape, intCell.getGlobalCartesianVerticesCoordsMatrix());
    
    //Mounting the internal variables operator    
    IMatrix matrixBred = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeReduccedAdditionalInternalVariablesOperator(smoothedShapeFunctions, coords);
    
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double y = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.Y);
    double l0 = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = (Double) mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double phi = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI);
    double phix = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_X);
    double phiy = (Double) cv.get(PhaseFieldStaggeredConstitutiveModel.PHI_Y);
    IVector nablaPhi = new IVector(2);
    nablaPhi.setElement(0, phix);
    nablaPhi.setElement(1, phiy);
    IVector aux = new IVector(res.getSize());
    aux.set(shapeFunction);
    aux.scale(g.getFirstDerivative(phi) * y + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    IVector aux2 = new IVector(matrixBred.getNumCol());
    aux2.mul(matrixBred.transpose3(), nablaPhi);
    aux2.scale(2 * l0 * gc / alpha.getC0());
    aux.add(aux2);
    aux.scale(-1.0);
    
    //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
    
    //The integration factor
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
        null, generalSd.getDegeneration().getGeometricProperties());
    
    aux.scale(smoothingArea * intFactor);
    res.add(aux);
    
    return res;
  }
    
  
  /**
   * Calculates the Phase Field deformation vector.
   * @param sd SupportDomain.
   * @return
   * @throws Exception
   */
  protected IVector calculatesPfDeformations(SmoothingDomain smoothDom) throws Exception {
    
    //The general support domain of the smoothing domain
    SupportDomain sd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    
    //The shape functions matrix
    IMatrix shape = (IMatrix) sd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    
    //The smoothed internal variables operator
    //IMatrix smoothedB = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SMOOTHED_INTVAR_OPERATOR);
    
    //The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
    IMatrix smoothedShapeFunctions = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
    
    //The matrix of nodal coordinates
    IMatrix coords = sd.getLocalCartesianNodalCoordsMatrix();
    
    //Mounting the internal variables operator
    AnalysisModel analysisModel = sd.getAnalysisModel();
    IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeAdditionalInternalVariablesOperator(shape, smoothedShapeFunctions, coords);
    //matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
  
    //The nodal displacements vector 
    IVector disp = new IVector(this.getAdditionalStateVariables(sd));
    IVector def = matrixB.mul(disp);
    
    return def;
  } 
  
  
  /**
   * Return the nodal additional state variable of this Support Domain.
   * 
   * @return state variables array
   */
  protected double[] getAdditionalStateVariables(SupportDomain sd) {
    
    ArrayList<MeshfreeNode> supportNodes = sd.getNodesList();
    double[] elmNodeStateVariables = new double[supportNodes.size()];
    
    //A counter
    int counter = 0;
    
    //Loop over the nodes of this support domain
    ListIterator<MeshfreeNode> nodes = supportNodes.listIterator();
    while (nodes.hasNext()) {
      
      //The current node
      MeshfreeNode node = nodes.next();
      
      //The state variables of this node
      elmNodeStateVariables[counter] = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);     
      counter++;
    }
    
    return (elmNodeStateVariables);
  }
  
  /**
   * Returns the reduced phase-field gradient (nabla phi) to be used in 
   * the method getPfF.
   * @param am The analysis model.
   * @param e The vector obtained with calculatesPfGradients method. This vector
   * is composed by [phi phi_x phi_y] for a 2D analysis.
   * @return The reduced phase field gradient [phi_x phi_y] 
   */
  public IVector getReducedPhaseFieldDeformations(AnalysisModel am, IVector e) {
    int dim = am.getDominion();
    IVector nablaPhi = new IVector(dim);
    for (int i=0; i<dim; i++) {
      nablaPhi.setElement(i, e.getElement(i+1));
    }
    return nablaPhi;
  }
  
  public IVector getSdSelfWeight(SmoothingDomain smoothDom) throws Exception {
    
    //The general support domain of the smoothing domain
    SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
    
    int sizeOfResidualVector = generalSd.getNodesList().size();
    IVector eSW = new IVector(2*sizeOfResidualVector);


    //The shape functions
    IMatrix shape = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS); 
    
    //The matrix of nodal coordinates
    IMatrix coords = generalSd.getLocalCartesianNodalCoordsMatrix();
    
    // Mounting the shape Functions
    AnalysisModel analysisModel = generalSd.getAnalysisModel();
    IVector shapeFunction = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeShapeFunctions(shape,coords);
    
    IVector dirX = shapeFunction.scale2(0);
    IVector dirY = shapeFunction.scale2(-1);
    IVector dirXY = new IVector(dirX.getSize() + dirY.getSize());
    
    for (int i = 0; i < shapeFunction.getSize(); i++) {
       dirXY.setElement(2*i, dirX.getElement(i));
       dirXY.setElement(2*i+1, dirY.getElement(i));
    }
        
    //The integration factor
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
            null, generalSd.getDegeneration().getGeometricProperties());

   //The smoothing area
    double smoothingArea = (double) smoothDom.getValues().get(SmoothingDomain.SMOOTHING_AREA);
        
    dirXY.scale(smoothingArea * intFactor);
    eSW.add(dirXY);
    
    eSW.scale(23520);
    return eSW;
    }
  
}
