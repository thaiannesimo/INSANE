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
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Set;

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
      IVector elemResidual = ((PhaseFieldPhysicallyNonLinear) element.getProblemDriver()).getPfF(element);
      //IVector elemResidual = ((PhaseFieldPhysicallyNonLinear) this.getModel().getProblemDriver()).getPfF(element);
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
      HashMap<String, Object> modMap = this.getPfModifiedMap(node.getNodeValues());
      
      IntPointValues additionalEquations = new IntPointValues();
      additionalEquations.addPointValue(0);
      modMap.put(Node.ADDITIONAL_EQUATIONS, additionalEquations); 
      
      DoublePointValues dpv = new DoublePointValues();
      dpv.addPointValue(0.0);
      if (modMap.containsKey(Node.ADDITIONAL_PRE_STATE_VARIABLE)) {
        dpv = (DoublePointValues) modMap.get(Node.ADDITIONAL_PRE_STATE_VARIABLE);
        modMap.put(Node.ADDITIONAL_STATE_VARIABLE, dpv);
      } else {
        modMap.put(Node.ADDITIONAL_STATE_VARIABLE, dpv);
      }
      
      node.setNodeValues(modMap);
            
    }
    
    Node.setNodeLabels(Node.ADDITIONAL_STATE_VARIABLE, ((PhaseFieldPhysicallyNonLinear) this.getModel().getProblemDriver()).getAdditionalStateVariableLabel());
    
    
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    super.init();
  }
  
  private HashMap<String, Object> getPfModifiedMap(HashMap<String, Object> map){
    StringPointValues oldDofs = (StringPointValues) map.get(Node.DOF_LABELS);
    String[] keys = map.keySet().toArray(String[]::new);
    HashMap<String, Object> modMap = new HashMap<>(keys.length);
    for(int i = 0; i < keys.length; i++) {
      String key = keys[i];
      PointValues mapPv = (PointValues) map.get(key);
      PointValues dispPv = this.getInstanceOfPointValue(mapPv);
      PointValues pfPv = this.getInstanceOfPointValue(mapPv);
      for (int j = 0; j < oldDofs.getSize(); j++) {
        if(!oldDofs.getPointValue(j).equals("PF")) {
          this.addPointValue(dispPv, mapPv.getPointValue(j));
        } else {
          this.addPointValue(pfPv, mapPv.getPointValue(j));
        }
      }
      modMap.put(key, dispPv);
      modMap.put("ADDITIONAL_" + key, pfPv);
    }
    return modMap;
  }
  
  private PointValues getInstanceOfPointValue(PointValues pv) {
    PointValues ansPv = null;
    if(pv instanceof BooleanPointValues) {
      ansPv = new BooleanPointValues();
    } else if (pv instanceof StringPointValues) {
      ansPv = new StringPointValues();
    } else if (pv instanceof DoublePointValues) {
      ansPv = new DoublePointValues();
    } else if (pv instanceof IntPointValues) {
      ansPv = new IntPointValues();
    }
    return ansPv;
  }
  
  private void addPointValue(PointValues pv, Object value) {
    if(pv instanceof BooleanPointValues) {
      pv.addPointValue((boolean) value);
    } else if (pv instanceof StringPointValues) {
      pv.addPointValue((String) value);
    } else if (pv instanceof DoublePointValues) {
      pv.addPointValue((double) value);
    } else if (pv instanceof IntPointValues) {
      pv.addPointValue((int) value);
    }
  }
  
  /**
   * This method organizes the PressureLoad that is used in phase field model with pressure load in the
   * fracture domain. The nodal pressure load values for each element are calculated in the specific 
   * problem driver for that problem
   */
  public IVector getPressureLoad() throws Exception {
    IVector pressureLoad = new IVector(this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    
    while (elements.hasNext()) {
      Element e = elements.next();
      int[] redEquations = this.getElementEquations(e);
      IVector ePressureLoad = ((PhaseFieldPhysicallyNonLinearPressureLoad) e.getProblemDriver()).getElementPressureLoad(e);
      
      e.setElementValues("PressureLoad", ePressureLoad);      
      for (int i = 0; i < e.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          pressureLoad.setElement(a - 1, pressureLoad.getElement(a - 1) + ePressureLoad.getElement(i));
        }
      }
    }
    
    return pressureLoad;
  }
  
  public void setPressureLoadValue(Double value) throws Exception{
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    
    while(elements.hasNext()) {
      Element e = elements.next();
      ((PhaseFieldPhysicallyNonLinearPressureLoad) e.getProblemDriver()).setPressureLoadValue(value);
    }
  }


	public double calculateCrackLength() throws Exception{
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
	    
	    return crackLength;
	}

	
	public double calculateVfp() throws Exception{
		Model model = this.getModel();
		ListIterator<Element> elements = model.getElementsList().listIterator();
		double volumeFp=0.0;
		
		while (elements.hasNext()){
			Element e = elements.next();
			volumeFp = volumeFp + ((PhaseFieldPhysicallyNonLinearPressureLoad)e.getProblemDriver()).calculateElementVfp(e);

		}
		return volumeFp;

	}
	
  public IVector getSelfWeight() throws Exception {
    IVector sW = new IVector(this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();

    while (elements.hasNext()) {
      Element e = elements.next();
      int[] redEquations = this.getElementEquations(e);
      IVector eSW = ((PhaseFieldPhysicallyNonLinear)e.getProblemDriver()).getElementSelfWeigth(e);
         
      for (int i = 0; i < e.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          sW.setElement(a - 1, sW.getElement(a - 1) + eSW.getElement(i));
        }
      }
    }
    
    return sW;
  }
}
