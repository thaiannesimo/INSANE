package br.ufmg.dees.insane.assembler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.FemValues;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.restraints.ElementRestraint;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.igamodel.load.ElementLineLoadIga;
import br.ufmg.dees.insane.model.igamodel.model.IgaModel;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis1D;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

public class XigaAssembler extends IgaAssembler {

  private static final long serialVersionUID = 1L;

  public XigaAssembler() {
  }

  /*
   * (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.FemAssembler#update()
   */
  @Override
  public void update() throws Exception {
    super.update();
    this.numberEquations();
  }

  @Override
  public void init() {
    ((XigaModel) this.getModel()).init();
    this.numberEquations();
    this.initLoading();
  }

  @Override
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());

    ListIterator<Element> elements = ((IgaModel) this.getModel()).getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix

      // System.out.println("Matriz C: "+element.getLabel());
      // System.out.println(c);

      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    /*
     * ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
     * while (nodes.hasNext()) { Node node = nodes.next(); if
     * (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) { for (int i = 0; i <
     * node.getNumberOfDegreesOfFreedom(); i++) { int pos =
     * node.getNodeValues(Node.EQUATIONS).getIntPointValue(i); if (pos > 0) {
     * kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) +
     * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i)); } } } }
     */

    /*
     * if
     * (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model
     * .PENALTY_METHOD)) { kr.add(this.getCpm());
     * System.out.println("kr (Penalty) condition number = " + kr.cond2norm());
     * }
     */

    double penaltyFactor = ((IgaModel) this.getModel()).getPenaltyParameter(); // taking
                                                                               // penalty
                                                                               // factor
                                                                               // from
                                                                               // model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = element.getCpm();
        cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix

        // System.out.println("Matriz Cpm: "+element.getLabel());
        // System.out.println(cpm);

        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpm.getElement(i, j));
            }
          }
        }
      }
    }

    // System.out.println("Matriz kr: ");
    // System.out.println(kr);

    if (this.getModel().getConstraintImpositionMethod().equalsIgnoreCase(Model.NITSCHE_METHOD)) {

      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpn = element.getCpn();
        IMatrix cnm = element.getCnm();
        // cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) - cpn.getElement(i, j) - cnm.getElement(i, j));
            }
          }
        }
      }

      // System.out.println("kr (Nitsche) condition number = " +
      // kr.cond2norm());
    }

    return (kr);

  }

  @Override
  public IVector getXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (a < 0) {
          if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
          } else {
            pdv.setElement(-a - 1, 0.0);
          }
        }
      }
    }
    return (pdv);
  }

  /**
   * Numbers the equations of an Element. Method numberNodeEquations() must have
   * been previously called. Positive numbers are related to possible
   * displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @see #numberNodeEquations
   * @param e The element
   * @return The element's equations
   */
  protected int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getNodeValues(Node.DOF_LABELS).getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }

  @Override
  public IVector getFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getF();
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + efvLocal.getElement(i));
        }
      }
    }
    return (efv);
  }

  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getSizeOfXu());
    // ListIterator<IgaControlPoint> controlPointsIter = ((IgaModel)
    // this.getModel()).getNodesList().listIterator();
    ListIterator<Node> controlPointsIter = this.getModel().getNodesList().listIterator();
    while (controlPointsIter.hasNext()) {
      // Node controlPoint = controlPointsIter.next();
      IgaControlPoint controlPoint = (IgaControlPoint) controlPointsIter.next();
      if (controlPoint.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < controlPoint.getNumberOfDegreesOfFreedom(); i++) {
          if (controlPoint.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(controlPoint.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(controlPoint.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + controlPoint.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
      // Adding concentrated "restraints" related with penalty method
      /*
       * double penaltyFactor = ((GFemModel)
       * this.getModel()).getPenaltyParameter(); // taking penalty factor from
       * model if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE_RESTRAINT)) {
       * for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) { if
       * (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
       * pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) -
       * 1, pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)
       * - 1) +
       * node.getNodeValues(Node.DUAL_VARIABLE_RESTRAINT).getDoublePointValue(i)
       * ); } } pr.scale(penaltyFactor); }
       */
    }
    return (pr);
  }

  @Override
  public IVector getNu() {
    if (this.getSizeOfXp() == 0) {
      IVector pr0 = new IVector(0);
      pr0.zero();
      return pr0;
    }
    IVector pr = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1,
                pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return (pr);
  }

  @Override
  public IVector getEp() {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' equivalent DualVariable vector to model's
      // equivalent DualVariable vector
      //System.out.println("Matriz e: " + element.getLabel());
      //System.out.println(e);

      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
    }
    // Adding forces related with penalty method

    // taking penalty factor from model

    double penaltyFactor = ((XigaModel) this.getModel()).getPenaltyParameter();
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();

        // Integer step =
        // ((XigaElement)element).getElementValues(((XigaElement)element).STEP_GL);

        if (!(element.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
          break;
        } else {
          int[] redEquations = this.getElementEquations(element);
          IVector rpm = ((XigaElement) element).getRpm();
          rpm.scale(penaltyFactor);

          // Adding elements' equivalent DualVariable vector to model's
          // equivalent DualVariable vector
          for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0) {
              efv.setElement(a - 1, efv.getElement(a - 1) + rpm.getElement(i));
            }
          }
        }
      }
    }

    // Adding forces related with cauchy

    /*
     * double kappaFactor = ((XigaModel) this.getModel()).getKappaParameter();
     * // taking // penalty // factor // from // model if (kappaFactor != 0) {
     * elements = this.getModel().getElementsList().listIterator();
     * while(elements.hasNext()) { Element element = elements.next(); int[]
     * redEquations = this.getElementEquations(element); IVector rpm =
     * ((XigaElement) element).getRpmCauchy(); //rpm.scale(kappaFactor);
     * //Adding elements' equivalent DualVariable vector to model's //
     * equivalent DualVariable vector for (int i = 0; i <
     * element.getNumberOfDegreesOfFreedom(); i++) { int a = redEquations[i]; if
     * (a > 0) { efv.setElement(a - 1, efv.getElement(a - 1) +
     * rpm.getElement(i)); } } } }
     */

    return (efv);

  }

  @Override
  public IVector getEu() {
    IVector refv = new IVector(this.getSizeOfXp());
    refv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector e = element.getE();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < e.getSize(); i++) {
        int a = redEquations[i];
        if (a < 0) {
          refv.setElement((-a) - 1, refv.getElement((-a) - 1) + e.getElement(i));
        }
      }
    }
    return (refv);
  }

  @Override
  public IMatrix getCup() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
    ListIterator<Element> elements = ((IgaModel) this.getModel()).getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b < 0) {
            k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) + c.getElement(i, j));
          }
        }
      }
    }
    return (k);
  }

  @Override
  public void setXu(IVector xu) {
    IgaControlPoint node;
    ListIterator<Node> nodes = ((IgaModel) this.getModel()).getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = ((IgaControlPoint) nodes.next());
      /*for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }*/
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          tempStateVariable.add(xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        } else if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(0.0);
        }
      }
      node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(tempStateVariable);
    }
  }

  @Override
  public void addLoading(LoadCombination lc, double time) {
    this.initLoading();
    Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
    while (iterator.hasNext()) {
      LoadCase lcase = iterator.next();
      // Setting nodal loads
      HashMap<Node, PointValues> lmap = this.getModel().getLoading(lcase.getLabel()).getNodalValues();
      Set<Node> keys = lmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) lmap.get(node));
        dpv.scale(lcase.getValue(time));
        node.addNodeValues(Node.DUAL_VARIABLE, dpv);
      }
      // Setting initial equivalent nodal loads
      ArrayList<InitialEquivalentNodalLoad> iniEqList = this.getModel().getLoading(lcase.getLabel()).getIniEqNodalLoad();
      Iterator<InitialEquivalentNodalLoad> iniEqIter = iniEqList.iterator();
      while (iniEqIter.hasNext()) {
        InitialEquivalentNodalLoad ienl = iniEqIter.next();
        Element elm = ienl.getElement();
        ElementNode elmNode = elm.getNode(ienl.getNodeLabel());
        DoublePointValues dpv = new DoublePointValues(ienl.getLoads());
        dpv.scale(lcase.getValue(time));
        elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE, dpv);
      }
      // Setting element point loads
      HashMap<Element, ArrayList<PointLoad>> plmap = this.getModel().getLoading(lcase.getLabel()).getElmPointLoads();
      Set<Element> elmKeys = plmap.keySet();
      Iterator<Element> elmIter = elmKeys.iterator();
      while (elmIter.hasNext()) {
        Element elm = elmIter.next();
        ArrayList<PointLoad> plList = plmap.get(elm);
        ListIterator<PointLoad> plIter = plList.listIterator();
        while (plIter.hasNext()) {
          PointLoad pl = new PointLoad(plIter.next());
          pl.scale(lcase.getValue(time));
        }
        elm.getElementValues().put(Element.POINT_DUAL_VARIABLE, plList);
      }
      // Setting element line loads
      HashMap<Element, ArrayList<ElementLoad>> elmap = this.getModel().getLoading(lcase.getLabel()).getElmLineLoads();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementLoad> elList = elmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          // ElementLineLoadIga el = new ElementLineLoadIga(elIter.next());
          ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();
          el.scale(lcase.getValue(time));
          elLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
      }
      // Setting element area loads
      HashMap<Element, ArrayList<ElementLoad>> eamap = this.getModel().getLoading(lcase.getLabel()).getElmAreaLoads();
      Set<Element> elmAreaKeys = eamap.keySet();
      Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
      while (elmAreaIter.hasNext()) {
        Element elm = elmAreaIter.next();
        ArrayList<ElementLoad> elList = eamap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaLoad el = new ElementAreaLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaList.add(el);
        }
        elm.getElementValues().put(Element.AREA_DUAL_VARIABLE, elAreaList);
      }
      // Setting element volume loads
      HashMap<Element, ArrayList<ElementLoad>> evmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeLoads();
      Set<Element> elmVolumeKeys = evmap.keySet();
      Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
      while (elmVolumeIter.hasNext()) {
        Element elm = elmVolumeIter.next();
        ArrayList<ElementLoad> elList = evmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeLoad el = new ElementVolumeLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE, elVolumeList);
      }

      // Setting element line initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eliivlmap = this.getModel().getLoading(lcase.getLabel()).getElmLineIniIntVarLoads();
      Set<Element> elmLineIniIntVarKeys = eliivlmap.keySet();
      Iterator<Element> elmLineIniIntVarIter = elmLineIniIntVarKeys.iterator();
      while (elmLineIniIntVarIter.hasNext()) {
        Element elm = elmLineIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eliivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineInitialStrainLoad el = new ElementLineInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.LINE_INITIAL_INTERNAL_VARIABLE, elLineIniIntVarList);
      }

      // Setting element area initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eaiivlmap = this.getModel().getLoading(lcase.getLabel()).getElmAreaIniIntVarLoads();
      Set<Element> elmAreaIniIntVarKeys = eaiivlmap.keySet();
      Iterator<Element> elmAreaIniIntVarIter = elmAreaIniIntVarKeys.iterator();
      while (elmAreaIniIntVarIter.hasNext()) {
        Element elm = elmAreaIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eaiivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaInitialStrainLoad el = new ElementAreaInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.AREA_INITIAL_INTERNAL_VARIABLE, elAreaIniIntVarList);
      }

      // Setting element line initial internal variable loads
      HashMap<Element, ArrayList<ElementLoad>> eviivlmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeIniIntVarLoads();
      Set<Element> elmVolumeIniIntVarKeys = eviivlmap.keySet();
      Iterator<Element> elmVolumeIniIntVarIter = elmVolumeIniIntVarKeys.iterator();
      while (elmVolumeIniIntVarIter.hasNext()) {
        Element elm = elmVolumeIniIntVarIter.next();
        ArrayList<ElementLoad> elList = eviivlmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeIniIntVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeInitialStrainLoad el = new ElementVolumeInitialStrainLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeIniIntVarList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_INITIAL_INTERNAL_VARIABLE, elVolumeIniIntVarList);
      }

      // Setting line element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> eltvmap = this.getModel().getLoading(lcase.getLabel()).getElmLineTempVarLoads();
      Set<Element> elmLineTempVarKeys = eltvmap.keySet();
      Iterator<Element> elmLineTempVarIter = elmLineTempVarKeys.iterator();
      while (elmLineTempVarIter.hasNext()) {
        Element elm = elmLineTempVarIter.next();
        ArrayList<ElementLoad> elList = eltvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineTemperatureVariationLoad el = new ElementLineTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineTempVarList.add(el);
        }
        elm.getElementValues().put(Element.LINE_TEMPERATURE_VARIATION, elLineTempVarList);
      }

      // Setting area element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> eatvmap = this.getModel().getLoading(lcase.getLabel()).getElmAreaTempVarLoads();
      Set<Element> elmAreaTempVarKeys = eatvmap.keySet();
      Iterator<Element> elmAreaTempVarIter = elmAreaTempVarKeys.iterator();
      while (elmAreaTempVarIter.hasNext()) {
        Element elm = elmAreaTempVarIter.next();
        ArrayList<ElementLoad> elList = eatvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elAreaTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementAreaTemperatureVariationLoad el = new ElementAreaTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elAreaTempVarList.add(el);
        }
        elm.getElementValues().put(Element.AREA_TEMPERATURE_VARIATION, elAreaTempVarList);
      }

      // Setting volume element temperature variation loads
      HashMap<Element, ArrayList<ElementLoad>> evtvmap = this.getModel().getLoading(lcase.getLabel()).getElmVolumeTempVarLoads();
      Set<Element> elmVolumeTempVarKeys = evtvmap.keySet();
      Iterator<Element> elmVolumeTempVarIter = elmVolumeTempVarKeys.iterator();
      while (elmVolumeTempVarIter.hasNext()) {
        Element elm = elmVolumeTempVarIter.next();
        ArrayList<ElementLoad> elList = evtvmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elVolumeTempVarList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementVolumeTemperatureVariationLoad el = new ElementVolumeTemperatureVariationLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elVolumeTempVarList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_TEMPERATURE_VARIATION, elVolumeTempVarList);
      }

      // Setting thermal loads
      HashMap<Element, DoublePointValues> tlmap = this.getModel().getLoading(lcase.getLabel()).getThermalLoads();
      Set<Element> tlKeys = tlmap.keySet();
      Iterator<Element> tlIter = tlKeys.iterator();
      while (tlIter.hasNext()) {
        Element elm = tlIter.next();
        DoublePointValues dpv = new DoublePointValues(tlmap.get(elm));
        dpv.scale(lcase.getValue(time));
        elm.getElementValues().put(Element.TEMPERATURE_VARIATION, dpv);
      }

    }
  }

  /**
   * Returns the matrix C from Penalty method. This matrix is not reduced
   * because the length of Xu is the same length of X for Mesh Free Models with
   * Penalty Factor. This method loop over the list of Essential Boundary
   * Elements.
   * 
   * @return The matrix C from Penalty method.
   * @throws Exception An exception can be thrown
   */
  /*
   * protected IMatrix getCpm() throws Exception { double penaltyFactor =
   * ((IgaModel) this.getModel()).getPenaltyParameter(); IMatrix kpm = new
   * IMatrix(this.getSizeOfXu(), this.getSizeOfXu()); // ListIterator<Element>
   * boundaryElements = ((MfreeModel) //
   * getModel()).getMfreeBoundaryElementsList(MfreeModel.ESSENTIAL_BOUNDARIES).
   * listIterator(); ListIterator<Element> elements = ((IgaModel)
   * this.getModel()).getElementsList().listIterator(); while
   * (elements.hasNext()) { // while (boundaryElements.hasNext()) { // Element
   * element = boundaryElements.next(); Element element = elements.next(); int
   * nDof = element.getNumberOfDegreesOfFreedom(); int[] redEquations =
   * this.getElementEquations(element); IMatrix cpm = element.getCpm(); for (int
   * i = 0; i < nDof; i++) { int a = redEquations[i]; for (int j = 0; j < nDof;
   * j++) { int b = redEquations[j]; if (a > 0 && b > 0) { kpm.setElement(a - 1,
   * b - 1, kpm.getElement(a - 1, b - 1) + cpm.getElement(i, j)); } } } }
   * kpm.scale(penaltyFactor); kpm.write("M Penalty"); return kpm; }
   */

  public IVector getRpm() throws Exception {

    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();

    double penaltyFactor = ((IgaModel) this.getModel()).getPenaltyParameter(); // taking
                                                                               // penalty
                                                                               // factor
                                                                               // from
                                                                               // model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IVector rpm = element.getRpm();
        rpm.scale(penaltyFactor);
        // Adding elements' equivalent DualVariable vector to model's
        // equivalent DualVariable vector

        //System.out.println("Matriz Rpm: " + element.getLabel());
        //System.out.println(rpm);

        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {
            efv.setElement(a - 1, efv.getElement(a - 1) + rpm.getElement(i));
          }
        }
      }
    }
    return (efv);
  }

  public void addRestraints(ArrayList<FemValues> restraints) {
    // this.initLoading();
    // double time = 0.0;
    Iterator<FemValues> iterator = restraints.iterator();
    while (iterator.hasNext()) {
      FemValues rCase = iterator.next();

      // Setting element line loads
      HashMap<Element, ArrayList<ElementValue>> elmap = ((IgaModel) this.getModel()).getRestraints(rCase.getLabel()).getElmLineValues();

      // getLoading(lcase.getLabel()).getElmLineLoads();

      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementValue> elList = elmap.get(elm);
        ListIterator<ElementValue> elIter = elList.listIterator();
        ArrayList<ElementValue> elLineList = new ArrayList<ElementValue>();
        while (elIter.hasNext()) {
          // ElementLineLoadIga el = new ElementLineLoadIga(elIter.next());
          // ElementLineLoadIga el = (ElementLineLoadIga) elIter.next();
          ElementLineValue el = (ElementLineValue) elIter.next();
          // el.scale(rCase.getValue(time));
          elLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE_RESTRAINT, elLineList);

      }
    }

  }

  public IVector getRNmComplementary() throws Exception {

    IVector rN = new IVector(this.getSizeOfXu());
    rN.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    // boolean[] freeDof = this.getMfreeDof();

    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IVector rpm = element.getRNmComplementary();
      // Adding elements' equivalent DualVariable vector to model's
      // equivalent DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          rN.setElement(a - 1, rN.getElement(a - 1) - rpm.getElement(i));
        }
      }
    }
    return (rN);
  }

}
