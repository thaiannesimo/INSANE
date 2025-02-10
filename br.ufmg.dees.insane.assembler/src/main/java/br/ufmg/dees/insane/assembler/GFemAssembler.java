/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.assembler;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementAreaValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementLineValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementVolumeValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.InitialEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeLoad;
import br.ufmg.dees.insane.model.femmodel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.SurfaceDiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.gfemmodel.problemdriver.GFemMicromorphicMediaParametric;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;
import br.ufmg.dees.insane.util.values.ValueCase;
import br.ufmg.dees.insane.util.values.ValueCombination;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

/**
 * Assembler for Generalizes Finite Element Method.
 * @author Felicio Bruzzi, Phillipe Alves, Roque Pitangueira, Yuri Oselieri
 * @since May 2005, last modified December 2020
 */

public class GFemAssembler extends FemAssembler {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a GFemAssembler.
   */
  public GFemAssembler() {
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
  public IVector getXp() {
    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's
      // prescribed X vector
      for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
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
   * Numbers the equations of an Element. Method numberNodeEquations() must have been previously called. Positive
   * numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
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
  public IMatrix getCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
        cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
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
    double kappa = ((GFemModel) this.getModel()).getKappaParameter(); // taking kappa - cauchy boundary condition
    if (kappa != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpmCauchy = ((GFemElement) element).getCpmCauchy();
        cpmCauchy.scale(kappa);
        // Adding elements' stiffness matrix to model's stiffness matrix
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
            int a = redEquations[i];
            int b = redEquations[j];
            if (a > 0 && b > 0) {
              kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + cpmCauchy.getElement(i, j));
            }
          }
        }
      }
    }
    return (kr);
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
        cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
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
    return (kr);
  }
  
  public IMatrix getCohesiveIncrementalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getCohesiveIncrementalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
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
  public IMatrix getTotalCuu() throws Exception {
    IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix c = element.getTotalC();
      // Adding elements' stiffness matrix to model's stiffness matrix
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
          int a = redEquations[i];
          int b = redEquations[j];
          if (a > 0 && b > 0) {
            kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i, j));
          }
        }
      }
    }
    // Adding nodal stiffness to model's stiffness matrix
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < (node.getNumberOfDegreesOfFreedom() - node.getNumberOfEnrichedDof()); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }
    // Adding stiffness related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IMatrix cpm = ((GFemElement) element).getCpm();
        cpm.scale(penaltyFactor);
        // Adding elements' stiffness matrix to model's stiffness matrix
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
    return (kr);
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
  
  public IVector getPressureLoad() throws Exception {
    IVector pressureLoad = new IVector(this.getSizeOfXu());
    pressureLoad.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
     
      IVector ePressureLoad = ((GFemMicromorphicMediaParametric) element.getProblemDriver()).getElementPressureLoad(element);
      
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          pressureLoad.setElement(a - 1, pressureLoad.getElement(a - 1) + ePressureLoad.getElement(i));
        }
      }
    }
    return (pressureLoad);
  }
  
  public IVector getCohesiveFp() throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      IVector efvLocal = element.getCohesiveF();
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
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      Node node = nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
      // Adding concentrated "restraints" related with penalty method
      double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE_RESTRAINT)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE_RESTRAINT).getDoublePointValue(i));
          }
        }
        pr.scale(penaltyFactor);
      }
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
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          efv.setElement(a - 1, efv.getElement(a - 1) + e.getElement(i));
        }
      }
    }
    // Adding forces related with penalty method
    double penaltyFactor = ((GFemModel) this.getModel()).getPenaltyParameter(); // taking penalty factor from model
    if (penaltyFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IVector rpm = ((GFemElement) element).getRpm();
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
    // Adding forces related with cauchy
    double kappaFactor = ((GFemModel) this.getModel()).getKappaParameter(); // taking
    // penalty
    // factor
    // from
    // model
    if (kappaFactor != 0) {
      elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        int[] redEquations = this.getElementEquations(element);
        IVector rpm = ((GFemElement) element).getRpmCauchy();
        // rpm.scale(kappaFactor);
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
    return (efv);
  }

  public void addRestraints(ValueCombination vc) {
    this.addRestraints(vc, 0.0);
  }

  /**
   * Adds restraints.
   * @param vc value combination
   * @param time time
   */
  public void addRestraints(ValueCombination vc, double time) {
    this.initRestraints();

    Iterator<ValueCase> iterator = vc.getValueCasesList().iterator();
    while (iterator.hasNext()) {
      ValueCase vcase = iterator.next();

      // Setting nodal restraints
      HashMap<Node, PointValues> vmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getNodalValues();
      Set<Node> keys = vmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) vmap.get(node));
        dpv.scale(vcase.getValue(time));
        node.addNodeValues(Node.DUAL_VARIABLE_RESTRAINT, dpv);
      }

      // Setting initial equivalent nodal restraints
      ArrayList<InitialEquivalentNodalValue> iniEqList = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getIniEqNodalValue();
      Iterator<InitialEquivalentNodalValue> iniEqIter = iniEqList.iterator();
      while (iniEqIter.hasNext()) {
        InitialEquivalentNodalValue ienv = iniEqIter.next();
        Element elm = ienv.getElement();
        ElementNode elmNode = elm.getNode(ienv.getNodeLabel());
        DoublePointValues dpv = new DoublePointValues(ienv.getValues());
        dpv.scale(vcase.getValue(time));
        elmNode.getElementNodeValues().put(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT, dpv);
      }

      // Setting element point restraints
      HashMap<Element, ArrayList<PointValue>> pvmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmPointValues();
      Set<Element> elmKeys = pvmap.keySet();
      Iterator<Element> elmIter = elmKeys.iterator();
      while (elmIter.hasNext()) {
        Element elm = elmIter.next();
        ArrayList<PointValue> pvList = pvmap.get(elm);
        ListIterator<PointValue> pvIter = pvList.listIterator();
        while (pvIter.hasNext()) {
          PointValue pv = new PointValue(pvIter.next());
          pv.scale(vcase.getValue(time));
        }
        elm.getElementValues().put(Element.POINT_DUAL_VARIABLE_RESTRAINT, pvList);
      }

      // Setting element line restraints
      HashMap<Element, ArrayList<ElementValue>> elmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmLineValues();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementValue> evList = elmap.get(elm);
        ListIterator<ElementValue> evIter = evList.listIterator();
        ArrayList<ElementValue> evLineList = new ArrayList<ElementValue>();
        while (evIter.hasNext()) {
          ElementLineValue el = new ElementLineValue(evIter.next());
          el.scale(vcase.getValue(time));
          evLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE_RESTRAINT, evLineList);
      }

      // Setting element area restraints
      HashMap<Element, ArrayList<ElementValue>> eamap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmAreaValues();
      Set<Element> elmAreaKeys = eamap.keySet();
      Iterator<Element> elmAreaIter = elmAreaKeys.iterator();
      while (elmAreaIter.hasNext()) {
        Element elm = elmAreaIter.next();
        ArrayList<ElementValue> elList = eamap.get(elm);
        ListIterator<ElementValue> elIter = elList.listIterator();
        ArrayList<ElementValue> elAreaList = new ArrayList<ElementValue>();
        while (elIter.hasNext()) {
          ElementAreaValue el = new ElementAreaValue(elIter.next());
          el.scale(vcase.getValue(time));
          elAreaList.add(el);
        }
        elm.getElementValues().put(Element.AREA_DUAL_VARIABLE_RESTRAINT, elAreaList);
      }

      // Setting element volume loads
      HashMap<Element, ArrayList<ElementValue>> evmap = ((GFemModel) this.getModel()).getRestraints(vcase.getLabel()).getElmVolumeValues();
      Set<Element> elmVolumeKeys = evmap.keySet();
      Iterator<Element> elmVolumeIter = elmVolumeKeys.iterator();
      while (elmVolumeIter.hasNext()) {
        Element elm = elmVolumeIter.next();
        ArrayList<ElementValue> elList = evmap.get(elm);
        ListIterator<ElementValue> elIter = elList.listIterator();
        ArrayList<ElementValue> elVolumeList = new ArrayList<ElementValue>();
        while (elIter.hasNext()) {
          ElementVolumeValue el = new ElementVolumeValue(elIter.next());
          el.scale(vcase.getValue(time));
          elVolumeList.add(el);
        }
        elm.getElementValues().put(Element.VOLUME_DUAL_VARIABLE_RESTRAINT, elVolumeList);
      }
    }
  }

  /**
   * Inits restraints.
   */
  public void initRestraints() {
    Iterator<Node> iterator = this.getModel().getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE_RESTRAINT, dualVar);
    }

    Iterator<Element> iteratorElm = this.getModel().getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.AREA_DUAL_VARIABLE_RESTRAINT);
      elm.getElementValues().remove(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementNode> iteratorElmNode = elm.getIncidence().iterator();
      while (iteratorElmNode.hasNext()) {
        ElementNode elmNode = iteratorElmNode.next();
        elmNode.getElementNodeValues().remove(ElementNode.INITIAL_EQUIVALENT_NODAL_DUAL_STATE_VARIABLE_RESTRAINT);
      }
    }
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

  public IVector setProportionalLoad() throws Exception {
    return this.setProportionalLoad(0.0);
  }

  @Override

  public IVector setProportionalLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  @Override

  public IVector setConstantLoad() throws Exception {
    return this.setConstantLoad(0.0);
  }

  @Override

  public IVector setConstantLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (!lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }

  /**
   * The difference to the normal FemAssembler: Global step 3 model xu vector receives more information than global step
   * 1 (more dof information).
   * @param xu the answer from solution
   */
  public void setXu(IVector xu) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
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

  /**
   * The difference to the normal FemAssembler: Global step 3 model ru vector receives more information than global step
   * 1 (more dof information).
   * @param ru the answer from solution
   */
  public void setNu(IVector ru) {
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = nodes.next();
      ArrayList<Double> tempStateVariable = new ArrayList<Double>();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          tempStateVariable.add(ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
        } else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
          double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
          tempStateVariable.add(-force);
        } else {
          tempStateVariable.add(0.0);
        }
        node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(tempStateVariable);
      }
    }
  }

  @Override
  public void addLoading(LoadCombination lc) {
    this.addLoading(lc, 0.0);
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
        // int dof = node.getNumberOfDegreesOfFreedom();
        DoublePointValues dpv = new DoublePointValues((DoublePointValues) lmap.get(node));
        dpv.scale(lcase.getValue(time));
        // DoublePointValues dpvEnrich = new DoublePointValues();
        // for (int j = 0; j < dpv.getSize(); j++) {
        // dpvEnrich.setPointValueAsDouble(j,
        // dpv.getDoublePointValue(j));
        // }
        // for (int i = dpv.getSize(); i < dof; i++) {
        // dpvEnrich.setPointValueAsDouble(i, 0.0);
        // }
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
          ElementLineLoad el = new ElementLineLoad(elIter.next());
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
  * Returns the row matrix S of this assembler. 
  * If the model's elements contains a cohesive crack tip, computes the nodal stress 
  * projection vector in the normal direction of the fictitious crack at its tip. 
  * For the cohesive crack problems, the stress projection at the crack tip is required 
  * to be equal to the tensile strength of the material.
  */
  // teste 1
  /*public List<IVector> getS() {
    List<IVector> sList = new ArrayList<IVector>();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        IVector sFinal = new IVector(this.getSizeOfXu());
        sFinal.zero();
        int[] redEquations = this.getElementEquations(element);
        IMatrix s = null;
        try {
          s = ((GFemElement) element).getS();
          //System.out.println("s-" + element.getLabel() + " = " + s.toString());
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
        // Adding elements' equivalent DualVariable vector to model's equivalent
        // DualVariable vector
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {
            sFinal.setElement(a - 1, s.getElement(0, i));
          }
        }
        //System.out.println("sFinal-" + element.getLabel() + " = " + sFinal.toString());
        sList.add(sFinal);
      }
    }
    if (sList.isEmpty()) {
      IVector sFinal = new IVector(this.getSizeOfXu());
      sFinal.zero();
      sList.add(sFinal);
    }
    return sList;
  }*/
  // teste 1
  
  /**
   * Returns the row matrix S of this assembler. 
   * If the model's elements contains a cohesive crack tip, computes the nodal stress 
   * projection vector in the normal direction of the fictitious crack at its tip. 
   * For the cohesive crack problems, the stress projection at the crack tip is required 
   * to be equal to the tensile strength of the material.
   */
  public List<IVector> getS() {
    List<IVector> sList = new ArrayList<IVector>();
    IVector sFinal = new IVector(this.getSizeOfXu());
    sFinal.zero();
    SurfaceDiscontinuityByGfem surfaceDiscontinuity = ((GFemModel) this.getModel()).getDiscontinuities2().get(0);
    boolean isMultiplePointsComputation = surfaceDiscontinuity.isComputeCohesiveCrackTipNodalStressesInMultiplePoints();
    if (isMultiplePointsComputation == true) {
      ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
          IMatrix s = null;
          try {
            s = ((GFemElement) element).getS();
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
          // Adding elements' equivalent DualVariable vector to model's equivalent
          // DualVariable vector
          int[] redEquations = this.getElementEquations(element);
          for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0) {
              sFinal.setElement(a - 1, sFinal.getElement(a - 1) + s.getElement(0, i));
            }
          }
        }
      }
    } else {
      Element selectedElement = null;
      IMatrix selectedS = null;
      double shortDistance = Double.MAX_VALUE;
      ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
      while (elements.hasNext()) {
        Element element = elements.next();
        if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
          IMatrix s = null;
          try {
            s = ((GFemElement) element).getS();
          } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
          double distanceFromCentroid = (double) element.getElementValues("CRACK_TIP_POINT_DISTANCE_FROM_CRACK_TIP_CENTROID");
          if (distanceFromCentroid < shortDistance) {
            shortDistance = distanceFromCentroid;
            selectedElement = element;
            selectedS = s;
          }
        }
      }
      if (selectedS != null) {
        // Adding elements' equivalent DualVariable vector to model's equivalent
        // DualVariable vector
        int[] redEquations = this.getElementEquations(selectedElement);
        for (int i = 0; i < selectedElement.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {
            sFinal.setElement(a - 1, sFinal.getElement(a - 1) + selectedS.getElement(0, i));
          }
        }
      }
    }
    
    sList.add(sFinal);
    return sList;
  }
  
  //teste 2
  /*public List<IVector> getS() {
    List<IVector> sList = new ArrayList<IVector>();
    IVector sFinal = new IVector(this.getSizeOfXu());
    sFinal.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        int[] redEquations = this.getElementEquations(element);
        IMatrix s = null;
        try {
          s = ((GFemElement) element).getS();
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
        // Adding elements' equivalent DualVariable vector to model's equivalent
        // DualVariable vector
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {
            sFinal.setElement(a - 1, sFinal.getElement(a - 1) + s.getElement(0, i));
          }
        }
      }
    }
    sList.add(sFinal);
    return sList;
  }*/
  //teste 2

  /*public List<IVector> getS() {
    List<IVector> sList = new ArrayList<IVector>();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (element.getElementValues().containsKey("CRACK_TIP_POINTS")) {
        IVector sFinal = new IVector(this.getSizeOfXu());
        sFinal.zero();
        int[] redEquations = this.getElementEquations(element);
        IMatrix s = null;
        try {
          s = ((GFemElement) element).getS();
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }
        // Adding elements' equivalent DualVariable vector to model's equivalent
        // DualVariable vector
        for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
          int a = redEquations[i];
          if (a > 0) {
            sFinal.setElement(a - 1, s.getElement(0, i));
          }
        }
        sList.add(sFinal);
      }
    }
    return sList;
  }*/
  
  /*public IVector getS() {
    IVector sFinal = new IVector(this.getSizeOfXu());
    sFinal.zero();
    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      int[] redEquations = this.getElementEquations(element);
      IMatrix s = null;
      try {
        s = ((GFemElement) element).getS();
      } catch (Exception e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
      // Adding elements' equivalent DualVariable vector to model's equivalent
      // DualVariable vector
      for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
        int a = redEquations[i];
        if (a > 0) {
          sFinal.setElement(a - 1, sFinal.getElement(a - 1) + s.getElement(0, i));
        }
      }
    }
    return (sFinal);
  }*/

  // /* (non-Javadoc)
  // * @see br.ufmg.dees.insane.assembler.FemAssembler#numberEquations()
  // */
  // @Override
  // public void numberEquations() {
  // // TODO Auto-generated method stub
  // this.setSizeOfXu(0);
  // this.setSizeOfXp(0);
  // // int nbOfStandardDOFs = 0;
  // // int nbOfEnrichedDOFs = 0;
  // Node node;
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // while (nodes.hasNext()) {
  // node = (Node)nodes.next();
  //
  // // if(node.nodeValuesContainsKey("ENRICHMENT_TYPE")){
  // // nbOfEnrichedDOFs = node.getNumberOfEnrichedDOF();
  // // }
  // // else{
  // // nbOfEnrichedDOFs = 0;
  // // }
  // // nbOfStandardDOFs = node.getNumberOfDegreesOfFreedom();
  // // int totalDOFs = nbOfStandardDOFs+nbOfEnrichedDOFs;
  // int totalDOFs = node.getNumberOfDegreesOfFreedom();
  // ArrayList<Integer> totEquations = new ArrayList<Integer>(totalDOFs);
  // for(int i=0; i<totalDOFs; i++){
  // totEquations.add(i, 0);
  // }
  // IntPointValues totalEquations = new IntPointValues();
  // totalEquations.setPointValueAsInt(totEquations);
  // node.setNodeValues(Node.EQUATIONS, totalEquations);
  //
  // for (int i=0; i<totalDOFs; i++){
  // if (!node.nodeValuesContainsKey(Node.RESTRAINTS) ||
  // !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)){
  // this.setSizeOfXu(this.getSizeOfXu()+1);
  // node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i,this.getSizeOfXu());
  // }
  // else {
  // this.setSizeOfXp(this.getSizeOfXp()+1);
  // node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i,-this.getSizeOfXp());
  // }
  // this.setSizeOfX(this.getSizeOfX() + 1);
  // }
  // }
  // }

  // public IMatrix getCuu() throws Exception {
  // IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
  // kr.setZero();
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getC();
  // //Adding elements' stiffness matrix to model's stiffness matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a > 0 && b > 0) {
  // kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i,
  // j));
  // }
  // }
  // }
  // }

  // //Adding nodal stiffness to model's stiffness matrix
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // while (nodes.hasNext()) {
  // Node node = nodes.next();
  // if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
  // for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
  // int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
  // if (pos > 0) {
  // kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) +
  // node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
  // }
  // }
  // }
  // }
  // return (kr);
  // }
  //
  // /**
  // * Numbers the equations of an Element.<p>
  // * <b><i>Method numberNodeEquations() must have been previously
  // called.</i></b><p>
  // * Positive numbers are related to possible displacements.<br>
  // * Negative numbers are related to restraints to that displacement.<br>
  // * Zero is related to invalid displacement to that type of AnalysisModel.
  // * @see #numberNodeEquations
  // * @param e The element
  // * @return The element's equations
  // */
  // public int[] getElementEquations(Element e) {
  // int[] equations = new
  // int[e.getNumberOfDegreesOfFreedom()+e.getNumberOfEnrichedDOF()];
  // ElementNode node;
  // ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
  // int i = 0;
  // while (nodes.hasNext()) {
  // node = nodes.next();
  // int nDOF =
  // node.getNode().getNumberOfDegreesOfFreedom()+node.getNode().getNumberOfEnrichedDOF();
  // for (int j = 0; j < nDOF; j++) {
  // if (nDOF == this.getModel().getGlobalAnalysisModel().getNumberOfDOF(1)) {
  // equations[j + i] =
  // node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDOFIndexes().getIntPointValue(j));
  // } else {
  // equations[j + i] =
  // node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
  // }
  //
  // }
  // i += nDOF;
  // }
  // return equations;
  // }
  //
  // /*
  // /* (non-Javadoc)
  // * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCuu()
  // */
  // public IMatrix getIncrementalCuu() throws Exception{
  // IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
  // kr.setZero();
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // XFEMElement element = (XFEMElement) elements.next();
  // int[] redStdEquations = this.getStandardElementEquations(element);
  // int[] redEnrEquations = this.getEnrichedElementEquations(element);
  // IMatrix c = element.getIncrementalC();
  // //Adding elements' stiffness matrix to model's stiffness matrix
  // for (int i=0; i<element.getNumberOfStandardDOFs(); i++){
  // for (int j=0; j<element.getNumberOfStandardDOFs(); j++){
  // int a = redStdEquations[i];
  // int b = redStdEquations[j];
  // if (a>0 && b>0){
  // kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i, j));
  // };
  // };
  // };
  //
  // for (int i=0; i<element.getNumberOfStandardDOFs(); i++){
  // for (int j=0; j<element.getNumberOfEnrichedDOFs(); j++){
  // int a = redStdEquations[i];
  // int b = redEnrEquations[j];
  // if (a>0 && b>0){
  // kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) + c.getElement(i,
  // j+element.getNumberOfStandardDOFs()));
  // };
  // };
  // };
  //
  // for (int i=0; i<element.getNumberOfEnrichedDOFs(); i++){
  // for (int j=0; j<element.getNumberOfStandardDOFs(); j++){
  // int a = redEnrEquations[i];
  // int b = redStdEquations[j];
  // if (a>0 && b>0){
  // kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) +
  // c.getElement(i+element.getNumberOfStandardDOFs(), j));
  // };
  // };
  // };
  //
  // //Adding element's stiffness matrix relative to enriched nodes to model's
  // stiffness matrix
  // for (int i=0; i<element.getNumberOfEnrichedDOFs(); i++){
  // for (int j=0; j<element.getNumberOfEnrichedDOFs(); j++){
  // int a = redEnrEquations[i];
  // int b = redEnrEquations[j];
  // if (a>0 && b>0){
  // kr.setElement(a-1, b-1, kr.getElement(a-1, b-1) +
  // c.getElement(i+element.getNumberOfStandardDOFs(),
  // j+element.getNumberOfStandardDOFs()));
  // };
  // };
  // };
  // };
  //
  // return(kr);
  // };

  //
  // public IMatrix getAuu() throws Exception {
  // IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getA();
  // // Adding elements' mass matrix to model's mass matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a > 0 && b > 0) {
  // kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i,
  // j));
  // }
  // }
  // }
  // }
  //
  // // Adding nodal mass to model's mass matrix
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // while (nodes.hasNext()) {
  // Node node = nodes.next();
  // if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
  // /// for (int i = 0; i < node.getNumberOfDegreesOfFreedom() -
  // node.getNumberOfEnrichedDOF(); i++) {
  // for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
  // int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
  // if (pos > 0) {
  // kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) +
  // node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
  // }
  // }
  // }
  // }
  // return (kr);
  // }
  //
  //
  //
  // public IMatrix getAup() throws Exception {
  // IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getA();
  // // Adding elements' mass matrix to model's mass matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a > 0 && b < 0) {
  // k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) +
  // c.getElement(i, j));
  // }
  // }
  // }
  // }
  // return (k);
  // }
  //
  //
  //
  // public IMatrix getApu() throws Exception {
  // IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getA();
  // // Adding elements' mass matrix to model's mass matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a < 0 && b > 0) {
  // k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) +
  // c.getElement(i, j));
  // }
  // }
  // }
  // }
  // return (k);
  // }
  //
  //
  //
  // public IMatrix getApp() throws Exception {
  // IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix elmA = element.getA();
  // // Adding elements' mass matrix to model's mass matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a < 0 && b < 0) {
  // mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) +
  // elmA.getElement(i, j));
  // }
  // }
  // }
  // }
  //
  // // Adding nodal mass to model's damping matrix
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // int pos = 0;
  // while (nodes.hasNext()) {
  // Node node = nodes.next();
  // if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
  // /// for (int i = 0; i < node.getNumberOfDegreesOfFreedom() -
  // node.getNumberOfEnrichedDOF(); i++) {
  // for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
  // if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
  // mat.setElement(pos, pos, mat.getElement(pos, pos) +
  // node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue(i));
  // pos++;
  // }
  // }
  // }
  // }
  //
  // return (mat);
  // }
  //
  //
  //
  // public IMatrix getBuu() throws Exception {
  // IMatrix kr = new IMatrix(this.getSizeOfXu(), this.getSizeOfXu());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getB();
  // // Adding elements' damping matrix to model's damping matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a > 0 && b > 0) {
  // kr.setElement(a - 1, b - 1, kr.getElement(a - 1, b - 1) + c.getElement(i,
  // j));
  // }
  // }
  // }
  // }
  //
  // // Adding nodal damping to model's damping matrix
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // while (nodes.hasNext()) {
  // Node node = nodes.next();
  // if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
  // /// for (int i = 0; i < node.getNumberOfDegreesOfFreedom() -
  // node.getNumberOfEnrichedDOF(); i++) {
  // for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
  // int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
  // if (pos > 0) {
  // kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) +
  // node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
  // }
  // }
  // }
  // }
  // return (kr);
  // }
  //
  //
  //
  // public IMatrix getBup() throws Exception {
  // IMatrix k = new IMatrix(this.getSizeOfXu(), this.getSizeOfXp());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getB();
  // // Adding elements' damping matrix to model's damping matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a > 0 && b < 0) {
  // k.setElement(a - 1, (-b) - 1, k.getElement(a - 1, (-b) - 1) +
  // c.getElement(i, j));
  // }
  // }
  // }
  // }
  // return (k);
  // }
  //
  //
  //
  // public IMatrix getBpu() throws Exception {
  // IMatrix k = new IMatrix(this.getSizeOfXp(), this.getSizeOfXu());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix c = element.getB();
  // // Adding elements' damping matrix to model's damping matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a < 0 && b > 0) {
  // k.setElement((-a) - 1, b - 1, k.getElement((-a) - 1, b - 1) +
  // c.getElement(i, j));
  // }
  // }
  // }
  // }
  // return (k);
  // }
  //
  //
  //
  // public IMatrix getBpp() throws Exception {
  // IMatrix mat = new IMatrix(this.getSizeOfXp(), this.getSizeOfXp());
  // ListIterator<Element> elements =
  // this.getModel().getElementsList().listIterator();
  // while (elements.hasNext()) {
  // Element element = elements.next();
  // int[] redEquations = this.getElementEquations(element);
  // IMatrix elmB = element.getB();
  // // Adding elements' damping matrix to model's damping matrix
  // for (int i = 0; i < element.getNumberOfDegreesOfFreedom(); i++) {
  // for (int j = 0; j < element.getNumberOfDegreesOfFreedom(); j++) {
  // int a = redEquations[i];
  // int b = redEquations[j];
  // if (a < 0 && b < 0) {
  // mat.setElement((-a) - 1, (-b) - 1, mat.getElement((-a) - 1, (-b) - 1) +
  // elmB.getElement(i, j));
  // }
  // }
  // }
  // }
  //
  // // Adding nodal damping to model's damping matrix
  // ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
  // int pos = 0;
  // while (nodes.hasNext()) {
  // Node node = nodes.next();
  // if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
  // /// for (int i = 0; i < node.getNumberOfDegreesOfFreedom() -
  // node.getNumberOfEnrichedDOF(); i++) {
  // for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
  // if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
  // mat.setElement(pos, pos, mat.getElement(pos, pos) +
  // node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue(i));
  // pos++;
  // }
  // }
  // }
  // }
  //
  // return (mat);
  // }

}
