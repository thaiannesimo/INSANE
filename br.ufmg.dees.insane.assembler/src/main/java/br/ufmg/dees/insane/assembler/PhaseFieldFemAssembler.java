package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinearPressureLoad;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * This class represents an staggered assembler for a phase-field fem model.
 * @author Hugo Mouro Leão
 * @since July, 2020
 *
 */
public class PhaseFieldFemAssembler extends FemAssembler implements PhaseFieldAssembler {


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

  public PhaseFieldFemAssembler() {
    super();
  }
  
  @Override
  public IMatrix getPfIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXufi(), this.getSizeOfXufi());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getPfElementEquations(element);
      IMatrix c = ((PhaseFieldPhysicallyNonLinear) element.getProblemDriver()).getPfIncrementalC(element);
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < redEquations.length; i++) {
        int a = redEquations[i];
        for (int j = 0; j < redEquations.length; j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (kr);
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
  protected int[] getPfElementEquations(Element e) {
    int numberOfNodes = e.getIncidence().size();
    int[] equations = new int[numberOfNodes];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      equations[i] = node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(0);
      i += 1;
    }
    return equations;
  }
  
  
  @Override
  public IVector getXufi() {
    IVector aux = new IVector(this.getSizeOfXufi());
    aux.zero();
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      Node node = nodes.next();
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
      Node node = nodes.next();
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
  
  @Override
  public IVector getPfFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXufi());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getPfElementEquations(element);
      IVector elemResidual = ((PhaseFieldPhysicallyNonLinear) this.getModel().getProblemDriver()).getPfF(element);
      for (int i = 0; i < elemResidual.getSize(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + elemResidual.getElement(i));
        }
      }
    }
    return (efv);
  }
  
  @Override
  public void setXufi(IVector xufi) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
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
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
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
          restraints.addPointValue(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
          preState.addPointValue(node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
        }  
      }
      node.setNodeValues(Node.DOF_LABELS, dofLabels);
      node.setNodeValues(Node.RESTRAINTS, restraints);
      node.setNodeValues(Node.ADDITIONAL_RESTRAINTS, addRestraints);
      node.setNodeValues(Node.PRE_STATE_VARIABLE, preState);
      node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, addPreState);
      
      //DoublePointValues dpv = new DoublePointValues();
      //dpv.addPointValue(0.0);
      //node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
      node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, addPreState);
      
      StringPointValues aditionalDofLabels = new StringPointValues();
      aditionalDofLabels.addPointValue("PF");
      node.setNodeValues(Node.ADDITIONAL_DOF_LABELS, aditionalDofLabels);
      IntPointValues additionalEquations = new IntPointValues();
      additionalEquations.addPointValue(0);
      node.setNodeValues(Node.ADDITIONAL_EQUATIONS, additionalEquations); 
    }
    
    Node.setNodeLabels(Node.ADDITIONAL_STATE_VARIABLE, ((PhaseFieldPhysicallyNonLinear) this.getModel().getProblemDriver()).getAdditionalStateVariableLabel());
    
    
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    super.init();
  }
  
  /**
   * This method organizes the PressureLoad that is used in phase field model with pressure load in the
   * fracture domain. The nodal pressure load values for each element are calculated in the specific 
   * problem driver for that problem: PhaseFieldPhysicallyNonLinearPressureLoad.
   */
  public IVector getPressureLoad() throws Exception {
		
		IVector PressureLoad = new IVector(this.getSizeOfXu());
		ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
		
		while (elements.hasNext()){
			Element e = elements.next();
			
			IVector ePressureLoad = ((PhaseFieldPhysicallyNonLinearPressureLoad)e.getProblemDriver()).getElementPressureLoad(e);
			
			e.setElementValues("PressureLoad", ePressureLoad);
			
			int[] redEquations=this.getElementEquations(e);
		    for (int i = 0; i < e.getNumberOfDegreesOfFreedom(); i++) {
		    	int a = redEquations[i];
		    	if (a > 0) {
		        	PressureLoad.setElement(a - 1, PressureLoad.getElement(a - 1) + ePressureLoad.getElement(i));
		      	}
		    }
		}
		
		return PressureLoad;
		
	}

	public void calculateCrackLength() throws Exception{
		Model model = this.getModel();
		ListIterator<Element> elements = model.getElementsList().listIterator();
		double crackLength=0.0;
		
		while (elements.hasNext()){
			Element e = elements.next();
			crackLength = crackLength + ((PhaseFieldPhysicallyNonLinearPressureLoad)e.getProblemDriver()).calculateElementCrackLength(e);

		}
	    DecimalFormat fmt = new DecimalFormat();
	    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
	    fsym.setDecimalSeparator('.');
	    fmt.setDecimalFormatSymbols(fsym);
	    fmt.applyPattern("0.0000E00");
	    System.out.println("CrackLength = " + fmt.format(crackLength));
	}

}
