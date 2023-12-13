package br.ufmg.dees.insane.assembler.meshfree;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPim;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This class represents an staggered assembler for a phase-field Meshfree model smoothed.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PhaseFieldSmoothedMeshfreeAssembler extends SmoothedMeshfreeAssembler implements PhaseFieldAssembler {
  
  private static final long serialVersionUID = 1L;

  private int sizeOfXufi;
  private int sizeOfXpfi;
  
  /**
   * Method used to get the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @return int that represents the size of the vector.
   */
  public int getSizeOfXufi() {
    return sizeOfXufi;
  }

  /**
   * Modify the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @param sizeOfXufi New vector size.
   */
  public void setSizeOfXufi(int sizeOfXufi) {
    this.sizeOfXufi = sizeOfXufi;
  }

  /**
   * Method used to get the size of nodal phase-field prescribed vector referring to phase-field values for the staggered solver.
   * @return int that represents the size of the vector.
   */
  public int getSizeOfXpfi() {
    return sizeOfXpfi;
  }

  /**
   * Modify the size of nodal phase-field unknown vector referring to phase-field values for the staggered solver.
   * @param sizeOfXpfi New vector size.
   */
  public void setSizeOfXpfi(int sizeOfXpfi) {
    this.sizeOfXpfi = sizeOfXpfi;
  }

  public PhaseFieldSmoothedMeshfreeAssembler() {
    super();
  }
  
  /**
   * Mounts the incremental phase field stiffness matrix for a staggered solver.
   * @return Phase-field incremental Cuu.
   * @throws Exception
   */
  public IMatrix getPfIncrementalCuu() throws Exception {
    
    
    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(this.getSizeOfXufi(), this.getSizeOfXufi());
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    SmoothingDomain smoothingDomain;
    while (smoothingDomains.hasNext()) {
      //The current smoothing domain
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //Getting the stiffness matrix of the smoothing domain
      IMatrix smoothingDomStiffness = ((PhaseFieldPhysicallyNonLinearSmoothedPim) sd.getProblemDriver()).getPfIncrementalC(smoothingDomain);
      
      //The equations of the nodes of this smoothing domain
      int[] redEquations =  this.getPfSupportDomainEquations(sd); 
    
      //Adding the support domain stiffness matrix to the model stiffness matrix
      for (int i = 0; i < redEquations.length; i++) {
        int coeffA = redEquations[i];
        for (int j = 0; j < redEquations.length; j++) {
          int coeffB = redEquations[j];
          if (coeffA > 0 && coeffB > 0) {
            kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + smoothingDomStiffness.getElement(i, j));
          }
        }
      }
      
    } //End loop over the smoothing domains
    
    return kr;
    
  }

  @Override
  public void numberEquations() {
    super.numberEquations();

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    // Loop over the nodes of the model
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of each node
      int i = 0;
        // Unconstrained dof
        if (!node.nodeValuesContainsKey(Node.ADDITIONAL_RESTRAINTS) || !node.getNodeValues(Node.ADDITIONAL_RESTRAINTS).getBooleanPointValue(i)) {
          /*
           * Check if the dof is slave. If so, it is not numbered. Its number is
           * assigned outside the first loop over the nodes, when all the other
           * dofs have already been defined.
           */
          // TODO slave dofs are assumed to be externally unconstrained
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF) || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No master-slave
              this.setSizeOfXufi(this.getSizeOfXufi() + 1);
              node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(0, this.getSizeOfXufi());
              this.setSizeOfX(this.getSizeOfX() + 1);
          }
          // Constrained dof
        } else {
            this.setSizeOfXpfi(this.getSizeOfXpfi() + 1);
            node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(0, -this.getSizeOfXpfi());
            this.setSizeOfX(this.getSizeOfX() + 1);
        }
    }

    /*
     * Slave dofs numbering. To each slave dof, the number of the correspondent
     * master dof is assigned
     */
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of the selected node
      int i = 0;
        if (node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(i) == 0 && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          String masterLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
          int masterEq = this.getModel().getNode(masterLabel).getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(i);
          node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(i, masterEq);
        }
    }
  }
  
  /**
   * Used to get the element equations referring to phase-field dof labels.
   * @param e Element
   * @return int array with phase-field element equations.
   */
  protected int[] getPfSupportDomainEquations(SupportDomain sd) {
    int numberOfNodes = sd.getNodesList().size();    
    int[] equations = new int[numberOfNodes];
    MeshfreeNode node;   
    ListIterator<MeshfreeNode> nodes = sd.getNodesList().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      equations[i] = node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(0);
      i += 1;
    }
    return equations;
  }
  
  
  /**
   * Method to get the unknown nodal phase-field vector.
   * @return Vector Xufi
   */
  public IVector getXufi() {
    IVector aux = new IVector(this.getSizeOfXufi());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      if (node.nodeValuesContainsKey(Node.ADDITIONAL_STATE_VARIABLE)) {
        k = node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(0);
        if (k > 0) {
           aux.setElement(k - 1, node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0));
        }
      }
    }
    return (aux);
  }
  
  
  /**
   * Method to get the prescribed nodal phase-field vector.
   * @return Vector Xpfi
   */
  public IVector getXpfi() {
    IVector aux = new IVector(this.getSizeOfXpfi());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      int k = node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(0);
      if (k < 0) {
        if (node.nodeValuesContainsKey(Node.ADDITIONAL_PRE_STATE_VARIABLE)) {
          aux.setElement(-k - 1, node.getNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE).getDoublePointValue(0));
        } else {
          aux.setElement(-k - 1, 0.0);
        }
      }
    }
    return (aux);
  }
  
  /**
   * This method mounts the phase-field residual referring to non restricted degrees of freedom (Positive equations).
   * @return Vector with phase-field residual.
   * @throws Exception
   */
  public IVector getPfFp() throws Exception {
    
    //Initialization of the vector of residual forces
    IVector efv = new IVector(this.getSizeOfXufi());
    
    SmoothingDomain smoothingDomain;
    
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    while (smoothingDomains.hasNext()) {
      
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //The vector of residual force of this support domain
      IVector efvSmoothingDomain = ((PhaseFieldPhysicallyNonLinearSmoothedPim) sd.getProblemDriver()).getPfF(smoothingDomain); 
      //The equations of the nodes of this support domain
      int[] redEquations = this.getPfSupportDomainEquations(sd);
      //Mapping the components to the global vector
      for (int i = 0; i < efvSmoothingDomain.getSize(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvSmoothingDomain.getElement(i));
        }
      } // End mapping
      
    } //End loop over the smoothing domains
    
    return efv;
    
  }
  
  /**
   * Sets the specified Phase-Field State Variables to their Nodes.
   * 
   * <p>The data in input vector must be stored in the same order of equations.<br>
   * Ex.: Xu[0] is related to equation 1.
   * @param xufi A IVector containing the state variables.
   */
  public void setXufi(IVector xufi) {
    MeshfreeNode node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (MeshfreeNode) nodes.next();
      int i = 0;
        if (node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).setPointValueAsDouble(i, xufi.getElement(node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(i) - 1));
        }
    }
    
  }

  
  @Override
  public void initEquations() {
    this.setSizeOfXufi(0);
    this.setSizeOfXpfi(0);
    super.initEquations();
  }
  
  /**
   * This method creates and organizes additional keys that is used in staggered phase field assembler. 
   */
  public void initAditionalKeys() {
    MeshfreeNode node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (MeshfreeNode) nodes.next();
      BooleanPointValues restraints = new BooleanPointValues();
      BooleanPointValues addRestraints = new BooleanPointValues();
      DoublePointValues preState = new DoublePointValues();
      DoublePointValues addPreState = new DoublePointValues();
      StringPointValues dofLabels = new StringPointValues();
      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getSize(); i++) {
        if (!(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i).equals("PF"))) {
          dofLabels.addPointValue(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i));
          restraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
          preState.addPointValue(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
        } else {
          addRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
          addPreState.addPointValue(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
        }  
      }
      node.setNodeValues(Node.DOF_LABELS, dofLabels);
      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.ADDITIONAL_RESTRAINTS, addRestraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preState);
      node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, addPreState);
      
      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(0.0);
      node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, addPreState);      
      StringPointValues aditionalDofLabels = new StringPointValues();
      aditionalDofLabels.addPointValue("PF");
      node.setNodeValues(Node.ADDITIONAL_DOF_LABELS, aditionalDofLabels);
      IntPointValues additionalEquations = new IntPointValues();
      additionalEquations.addPointValue(0);
      node.setNodeValues(Node.ADDITIONAL_EQUATIONS, additionalEquations); 
      
      //node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, dpv);
      
      dpv.addPointValue(0.0);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
    }
    
    Node.setNodeLabels(Node.ADDITIONAL_STATE_VARIABLE, ((PhaseFieldPhysicallyNonLinearSmoothedPim) this.getModel().getProblemDriver()).getAdditionalStateVariableLabel());
    
    
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    super.init();
  }
  
  public IVector getPressureLoad() throws Exception {
    
    IVector pressureLoad = new IVector(this.getSizeOfXu());
    SmoothingDomain smoothingDomain;
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    
    while (smoothingDomains.hasNext()) {
      
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //The vector of pressure load of this support domain
      IVector ePressureLoad = ((PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad) sd.getProblemDriver()).getSdPressureLoad(smoothingDomain);
      
      //smoothingDomain.setElementValues("PressureLoad", ePressureLoad);
      
      //The equations of the nodes of this support domain
      int[] redEquations = this.getSupportDomainEquations(sd);
      //Mapping the components to the global vector
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          pressureLoad.setElement(a - 1, pressureLoad.getElement(a - 1) + ePressureLoad.getElement(i));
        }
      } //End mapping
    }    
    return pressureLoad;    
  }
  
 public IVector getSelfWeight() throws Exception {
    
    IVector sW = new IVector(this.getSizeOfXu());
    SmoothingDomain smoothingDomain;
    //Loop over the smoothing domains
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    
    while (smoothingDomains.hasNext()) {
      
      smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      
      //The support domain of this smoothing domain
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      
      //The vector of pressure load of this support domain
      IVector eSW = ((PhaseFieldPhysicallyNonLinearSmoothedPim) sd.getProblemDriver()).getSdSelfWeight(smoothingDomain);
      
      //The equations of the nodes of this support domain
      int[] redEquations = this.getSupportDomainEquations(sd);
      //Mapping the components to the global vector
      for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          sW.setElement(a - 1, sW.getElement(a - 1) + eSW.getElement(i));
        }
      } //End mapping
    }    
    return sW;    
  }
  

}
