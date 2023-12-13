package br.ufmg.dees.insane.assembler.meshfree;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearMeshfree;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * This class represents an staggered assembler for a phase-field Meshfree model.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PhaseFieldMeshfreeAssembler extends MeshfreeAssembler implements PhaseFieldAssembler {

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

  public PhaseFieldMeshfreeAssembler() {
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

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    IntegrationDomain intDom;

    // Loop over the quadrature domains
    while (integrationDomains.hasNext()) {
      intDom = integrationDomains.next();

      // The list of integration cells
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      IntegrationCell intCell;
      while (intCells.hasNext()) {
        intCell = intCells.next();

        // The list of integration points/support domains
        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
        SupportDomain sd;
        while (degenerations.hasNext()) {
          sd = (SupportDomain) degenerations.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

          // The equations of the nodes of this support domain
          int[] redEquations = this.getPfSupportDomainEquations(sd); 
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = ((PhaseFieldPhysicallyNonLinearMeshfree) sd.getProblemDriver()).getPfIncrementalC(sd, intCell);   
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < redEquations.length; i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < redEquations.length; j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop
    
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
    
    // Initialization of the vector of residual forces
    IVector efv = new IVector(this.getSizeOfXufi());

    // Auxiliary variables
    IntegrationDomain intDom;
    IntegrationCell intCell;
    SupportDomain sd;

    // Loop over the integration domains
    ListIterator<IntegrationDomain> intDoms = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    while (intDoms.hasNext()) {
      // The current integration domain
      intDom = intDoms.next();
      // Loop over the integration cells composing the current integration domain
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      while (intCells.hasNext()) {
        // The current integration cell
        intCell = intCells.next();
        // Loop over the integration points/Support domains of the current integration cell
        ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
        while (dgs.hasNext()) {
          // The current support domain
          sd = (SupportDomain) dgs.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          // The equations of the nodes of this support domain for phase field
          int[] redEquations = this.getPfSupportDomainEquations(sd);
          // The vector of residual force of this support domain for phase field
          IVector supportDomainResidual = ((PhaseFieldPhysicallyNonLinearMeshfree) sd.getProblemDriver()).getPfF(sd, intCell);         
          // Mapping the components to the global vector
          for (int i = 0; i < supportDomainResidual.getSize(); i++) {
            int a = redEquations[i];
            if (a > 0) {
              efv.setElement(a - 1, efv.getElement(a - 1) + supportDomainResidual.getElement(i));
            }
          } // End mapping
        } // End loop over the support domains
      } // End loop over the integration cells
    } // End loop over the integration domains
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
        } else {
          addRestraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
          addPreState.addPointValue(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
        }  
      }
      node.setNodeValues(Node.DOF_LABELS, dofLabels);
      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.ADDITIONAL_RESTRAINTS, addRestraints);
      
      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(0.0);
      node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
      node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, addPreState);
      
      dpv.addPointValue(0.0);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, dpv);
      
      StringPointValues aditionalDofLabels = new StringPointValues();
      aditionalDofLabels.addPointValue("PF");
      node.setNodeValues(Node.ADDITIONAL_DOF_LABELS, aditionalDofLabels);
      IntPointValues additionalEquations = new IntPointValues();
      additionalEquations.addPointValue(0);
      node.setNodeValues(Node.ADDITIONAL_EQUATIONS, additionalEquations); 
    }
    
    Node.setNodeLabels(Node.ADDITIONAL_STATE_VARIABLE, ((PhaseFieldPhysicallyNonLinearMeshfree) this.getModel().getProblemDriver()).getAdditionalStateVariableLabel());
    
    
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    super.init();
  }
    
  public IVector getPressureLoad() throws Exception{
    IVector test = new IVector(this.getSizeOfXu());
    return test;
    
  }
  
  public IVector getSelfWeight() throws Exception{
    IVector test = new IVector(this.getSizeOfXu());
    return test;
    
  }
  
}
