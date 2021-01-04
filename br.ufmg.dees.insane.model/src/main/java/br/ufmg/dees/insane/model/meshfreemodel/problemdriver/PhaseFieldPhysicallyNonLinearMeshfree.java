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
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a ProblemDriver used in phase-field for staggered solver and Meshfree.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PhaseFieldPhysicallyNonLinearMeshfree extends PhysicallyNonlinearMeshfreeSolidMech {
  
   
  
  /**
   * A method to obtain a descritive text for the additional state variable.
   * @return a String with the Additional State Variable
   */
  public String getAdditionalStateVariableLabel() {
    return "Phase-Field";
  }
  
  
  /**
   * This method mounts the element incremental phase-field stiffness matrix for a staggered solver. 
   * @param sd SupportDomain
   * @param intcell IntegrationCell
   * @return Stiffness matrix c
   * @throws Exception
   */
  public IMatrix getPfIncrementalC(SupportDomain sd, IntegrationCell intCell) throws Exception {
    
    
    //The number of nodes of the support domain, defining the size of the stiffness matrix
    int matrixsize = sd.getNodesList().size();
    
    IMatrix stiffnessMatrix = new IMatrix(matrixsize, matrixsize);

    //The shape functions and their derivatives
    IMatrix shapeFunctions = (IMatrix) sd.getDegeneration()
        .getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

    /*
     * The cartesian coordinates of the nodes of this support domain 
     */
    IMatrix cartesianNodalCoordsMatrix = sd.getLocalCartesianNodalCoordsMatrix();

    /*
     * The transformation matrix of the integration cell between local and global axes. It 
     * should be obtained calling the proper method in the analysis model of the integration 
     * cell. 
     */
    //    IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shapeFunctions, 
    //        intCell.getGlobalCartesianVerticesCoordsMatrix());

    //The internal variables operator
    AnalysisModel analysisModel = sd.getAnalysisModel();
    IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getMeshfreeAdditionalInternalVariablesOperator(shapeFunctions, 
        cartesianNodalCoordsMatrix);

    //Modify the matrix B with proper material parameters, if necessary
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
    //matrixB.mul(matrixT);

    //The constitutive matrix
    IMatrix matrixC = ((PhaseFieldPrescribedDegeneration) sd.getDegeneration()).mountPfCt();

    IMatrix k1 = new IMatrix(matrixsize, matrixC.getNumCol());
    k1.mulTransposeLeft(matrixB, matrixC);
    stiffnessMatrix.mul(k1, matrixB);

    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shapeFunctions, 
        cartesianNodalCoordsMatrix, sd.getDegeneration().getGeometricProperties());
    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
    //        .getGeometricProperties());

    //The integration weight of the degeneration associated to the support domain
    double weight = sd.getDegeneration().getRepresentation().getWeight();

    //The Jacobian of transformation of the integration cell
    double jac = intCell.getJacobianTransformation(sd.getDegeneration());
    /*
     * The integration factor associated to the kind of integration cell. 
     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
     * cells (i.e., the ones that use area or volume coordinates)?
     */
    double coeff = intCell.getCoordIntegrationFactor();

    stiffnessMatrix.scale(weight * jac * intFactor * coeff);
    
    return stiffnessMatrix;
    
  }  
   
  
  
  /**
   * Get the residual values of phase-field.
   * @param sd SupportDomain.
   * @param intcell IntegrationCell
   * @return A Vector with the residual phase-field.
   * @throws Exception 
   */
  public IVector getPfF(SupportDomain sd, IntegrationCell intCell) throws Exception {
    
    ArrayList<MeshfreeNode> supportNodes = sd.getNodesList();
    
    int sizeOfResidualVector = supportNodes.size();
    //Initialization of the vector 
    IVector res = new IVector (sizeOfResidualVector);
    
    //Update Values
    IVector def = this.calculatesPfDeformations(sd);
    Degeneration degeneration = sd.getDegeneration();
    Representation repr = degeneration.getRepresentation();
    Material mat = degeneration.getMaterial();
    HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
    HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
    ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, sd.getAnalysisModel(), mat, cv, previous);    
        
    //The shape functions matrix
    IMatrix shape = (IMatrix) sd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    
    //The matrix of nodal coordinates
    IMatrix coords = sd.getLocalCartesianNodalCoordsMatrix();
    
    // Mounting the shape Functions
    AnalysisModel analysisModel = sd.getAnalysisModel();
    IVector shapeFunction = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getMeshfreeShapeFunctions(shape,coords);
    
    //The transformation matrix
    //IMatrix matrixT = sd.getAnalysisModel().getTransformationMatrix(shape, intCell.getGlobalCartesianVerticesCoordsMatrix());
    
    //Mounting the internal variables operator    
    IMatrix matrixBred = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getMeshfreeReduccedAdditionalInternalVariablesOperator(shape, coords);
    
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
        
    /*
     * The integration factor, depending on the geometrical properties of the degeneration 
     * and on the analysis model (e.g., the thickness of a plane model).
     */
    //TODO Only the axisymmetric models use the nodes/vertices coordinates
    double intFactor = sd.getAnalysisModel().getMeshfreeIntegrationFactor(shape, 
        coords, sd.getDegeneration().getGeometricProperties());
    //    double intFactor = sd.getAnalysisModel().getIntegrationFactor(sd.getDegeneration()
    //        .getGeometricProperties());
    
    //The integration weight of the degeneration associated to the support domain
    double weight = degeneration.getRepresentation().getWeight();
    
    //The Jacobian of transformation of the integration cell
    double jac = intCell.getJacobianTransformation(degeneration);
    
    /*
     * The integration factor associated to the kind of integration cell. 
     * Is different from one only for triangular (1/2) and tetrahedral (1/6)
     * cells (i.e., the ones that use area or volume coordinates)?
     */
    double coeff = intCell.getCoordIntegrationFactor();
    
    aux.scale(intFactor * weight * jac * coeff);
    res.add(aux);
    
    return res;
  }
    
  
  /**
   * Calculates the Phase Field deformation vector.
   * @param sd SupportDomain.
   * @return
   * @throws Exception
   */
  private IVector calculatesPfDeformations(SupportDomain sd) throws Exception {
    
    //The shape functions matrix
    IMatrix shape = (IMatrix) sd.getDegeneration().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
    
    //The matrix of nodal coordinates
    IMatrix coords = sd.getLocalCartesianNodalCoordsMatrix();
    
    //The integration cell
    IntegrationCell intCell = (IntegrationCell) sd.getDegeneration().getMeshFreeValues().get(Degeneration.INTEGRATION_CELL);
    
    //The transformation matrix
    //  IMatrix matrixT = this.getAnalysisModel().getTransformationMatrix(shape, intCell.getGlobalCartesianVerticesCoordsMatrix());
  
    //Mounting the internal variables operator
    AnalysisModel analysisModel = sd.getAnalysisModel();
    IMatrix matrixB = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getMeshfreeAdditionalInternalVariablesOperator(shape, coords);
    matrixB = sd.getDegeneration().internalVariableOperatorModifier(matrixB);
  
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
  private double[] getAdditionalStateVariables(SupportDomain sd) {
    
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
  
  

}
