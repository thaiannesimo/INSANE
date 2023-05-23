package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.meshfree.PhaseFieldStaggeredAnalysisModelMeshfree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;
import java.util.ListIterator;

public class PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad extends PhaseFieldPhysicallyNonLinearSmoothedPim {

  public double pLoad;
  
  public void setPressureLoadValue(double pLoad){
    this.pLoad=pLoad;
  }
  
  public double getPressureLoadValue() {
    return pLoad;
  }
  
  @Override 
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
    
    IVector test = new IVector (sizeOfResidualVector);
    //test = (IVector) smoothDom.getElementValues("PressureLoad");    
    
    //if(!(test.norm()==0)) {
      IVector aux3 = new IVector(res.getSize());
      IMatrix displacement = new IMatrix(2,sizeOfResidualVector);
      displacement.setZero();
      ListIterator<MeshfreeNode> nodes = generalSd.getNodesList().listIterator();
      int cont=0;
      int k;
      while (nodes.hasNext()) {
        Node node = nodes.next();
          for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
            k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
              if (k > 0) {
                displacement.setElement(i, cont, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
              } else {
                if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
                  displacement.setElement(i,cont, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
                }
              }
          }
          cont++;
      }
      IMatrix aux4 = new IMatrix(shapeFunction.getSize(),shapeFunction.getSize());
      aux4.mul(matrixBred.transpose3(), displacement);
      aux3.mul(aux4, shapeFunction);
      
      aux3.scale(-1.0);  //positive or negative PF residual sign   
      aux3.scale(this.pLoad); 
            
      aux.add(aux3); //only Elements where we previously added PressureLoad
    //}
    
    //The integration factor
    double intFactor = generalSd.getAnalysisModel().getMeshfreeIntegrationFactor(null, 
        null, generalSd.getDegeneration().getGeometricProperties());
    
    aux.scale(smoothingArea * intFactor);
    res.add(aux);
    
    return res;
  }
  
public IVector getSdPressureLoad(SmoothingDomain smoothDom) throws Exception {
  
  //The general support domain of the smoothing domain
  SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
  
  int sizeOfResidualVector = generalSd.getNodesList().size();
  IVector ePressureLoad = new IVector(2*sizeOfResidualVector);
  
  // Phase-Field maior que 0.1
  //double[] PfTest = new double[2*sizeOfResidualVector];
  //PfTest = this.getAdditionalStateVariables(generalSd);
  //IVector Copia = new IVector(PfTest);
  //if (Copia.getMax()>0.1) { 
  
  //The shape functions
  IMatrix shape = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS); 
  
  //The matrix of nodal coordinates
  IMatrix coords = generalSd.getLocalCartesianNodalCoordsMatrix();
  
  // Mounting the shape Functions
  AnalysisModel analysisModel = generalSd.getAnalysisModel();
  IVector shapeFunction = ((PhaseFieldStaggeredAnalysisModelMeshfree) analysisModel).getSmoothedMeshfreeShapeFunctions(shape,coords);
  
  IVector def = this.calculatesPfDeformations(smoothDom);
  IVector nablaPhi = this.getReducedPhaseFieldDeformations(analysisModel, def);
  
      double norm = nablaPhi.norm();
  
      if (!(norm==0)) {
        nablaPhi.scale(1/norm);
      }
      
      IVector dirX = shapeFunction.scale2(nablaPhi.getElement(0));
      IVector dirY = shapeFunction.scale2(nablaPhi.getElement(1));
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
      ePressureLoad.add(dirXY);
      
  //} 
    
    ePressureLoad.scale(this.getPressureLoadValue());//Pressure
    ePressureLoad.scale(-1.0);
    return ePressureLoad;
  }
  
  
}
