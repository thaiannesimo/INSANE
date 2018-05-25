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

package br.ufmg.dees.insane.model.xfemmodel.xfemelementnode;

import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * XfemElementNode.
 * @author Kelson Wolff
 */
public class XfemElementNode extends ElementNode {

  private static final long serialVersionUID = 1L;

  public static final String STANDARD_DOF_LABELS = "STANDARD_DOF_LABELS";
  public static final String ENRICHED_DOF_LABELS = "ENRICHED_DOF_LABELS";
  public static final String POSITION = "POSITION";
  public static final String XFEM_NODE_VALUES = "XFEM_NODE_VALUES";
  public static final String ELEMENTS_THAT_I_BELONG_TO = "ELEMENTS_THAT_I_BELONG_TO";
  public static final String ENRICHMENT_ITEM_LIST_OF_NODE = "ENRICHMENT_ITEM_LIST_OF_NODE";
  public static final String IS_ENRICHABLE = "IS_ENRICHABLE";
  public static final String IS_ENRICHED = "IS_ENRICHED";
  public static final String IS_UPDATED = "IS_UPDATED";

  /**
   * Constructor.
   * @param n node
   */
  public XfemElementNode(Node n) {
    super(n);
  }

  /**
   * Constructor.
   */
  public XfemElementNode() {
    super();
  }

  /**
   * getElementsThatIbelongTo.
   * @return Returns the elementsThatIbelongTo.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public ArrayList<XfemElement> getElementsThatIbelongTo() {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<XfemElement> value = (ArrayList<XfemElement>) hm2.get(ELEMENTS_THAT_I_BELONG_TO);
    return value;
  }

  /**
   * setElementsThatIbelongTo.
   * @param element elementsThatIbelongTo The elementsThatIbelongTo to set.
   */
  @SuppressWarnings({ "rawtypes", "unchecked" })
  public void setElementsThatIbelongTo(XfemElement element) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<XfemElement> value = (ArrayList<XfemElement>) hm2.get(ELEMENTS_THAT_I_BELONG_TO);
    value.add(element);
  }

  /**
   * isUpdated.
   * @return Returns the isUpdated.
   */
  @SuppressWarnings("unchecked")
  public boolean isUpdated() {
    HashMap<String, Object> hm1 = this.getNode().getNodeValues();
    HashMap<String, Object> hm2 = (HashMap<String, Object>) hm1.get(XFEM_NODE_VALUES);
    Boolean value = (Boolean) hm2.get(IS_UPDATED);
    return value;
  }

  /**
   * setUpdated.
   * @param isUpdated The isUpdated to set.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setUpdated(boolean isUpdated) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    Boolean value = isUpdated;
    hm2.put(IS_UPDATED, value);
  }

  /**
   * Sets true to isUpdated.
   */
  public void setIsUpdated() {
    this.setUpdated(true);
    this.update();
  }

  /**
   * getIsEnriched.
   * @return Returns the isEnriched.
   */
  @SuppressWarnings("unchecked")
  public boolean getIsEnriched() {
    HashMap<String, Object> hm1 = this.getNode().getNodeValues();
    HashMap<String, Object> hm2 = (HashMap<String, Object>) hm1.get(XFEM_NODE_VALUES);
    Boolean value = (Boolean) hm2.get(IS_ENRICHED);
    return value;
  }

  /**
   * setIsEnriched.
   * @param isEnriched The isEnriched to set.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setIsEnriched(boolean isEnriched) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    Boolean value = isEnriched;
    hm2.put(IS_ENRICHED, value);
  }

  /**
   * getEnrichmentItemListOfNode.
   * @return Returns the enrichmentitemListOfNode.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public ArrayList<EnrichmentItem> getEnrichmentItemListOfNode() {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get(ENRICHMENT_ITEM_LIST_OF_NODE);
    return value;
  }

  /**
   * setEnrichmentItemListOfNode.
   * @param enrichmentitemListOfNode The enrichmentitemListOfNode to set.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setEnrichmentItemListOfNode(ArrayList<EnrichmentItem> enrichmentitemListOfNode) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) enrichmentitemListOfNode;
    hm2.put(ENRICHMENT_ITEM_LIST_OF_NODE, value);
  }

  /**
   * Adds the provided enrichment item at the List of Enrichment Items that belong to this XFEMElementNode.
   * @param enrichmentitem The provided Enrichment Item.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setEnrichmentItemListOfNode(EnrichmentItem enrichmentitem) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get(ENRICHMENT_ITEM_LIST_OF_NODE);
    value.add(enrichmentitem);
  }

  /**
   * Clears the List of Enrichment Items that belong to this XFEMElementNode.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void eraseListOfEnrichmentItems() {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    ArrayList<EnrichmentItem> value = (ArrayList<EnrichmentItem>) hm2.get(ENRICHMENT_ITEM_LIST_OF_NODE);
    value.clear();
  }

  /**
   * Verifies if the list of Enrichment Items of this Node contains both a CrackTip and a CrackInterior then remove the
   * CrackInterior from the list.
   */
  public void resolveConflictsInEnrichment() {

  }

  /**
   * Returns true if this XFEMElementNode is enriched by the step function and false if it isn't.
   * @return True if this XFEMElementNode is enriched by the step function and false if it isn't.
   */
  public boolean isStepEnriched() {
    if (this.getIsEnriched()) {
      return false;
    }
    int itEnrItem = 0;
    int itEnd = this.getEnrichmentItemListOfNode().size();
    ListIterator<EnrichmentItem> liEnrItem = this.getEnrichmentItemListOfNode().listIterator();
    while (liEnrItem.hasNext()) {
      EnrichmentItem eItem = (EnrichmentItem) liEnrItem.next();
      if (eItem instanceof CrackInterior) {
        itEnrItem = itEnrItem + 1;
      }
    }

    boolean check = false;
    if (itEnrItem != itEnd) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * If this XFEMElementNode is enriched with EnrichmentItem enrItem, then insert enrItem into the list of Enrichment
   * Items and insert this XFEMElementNode into the list of enriched nodes belonging to provided XFemModel model. Also
   * sets member isEnriched equals to 1.
   * @param enrItem The provided Enrichment Item.
   * @param model The provided XFemModel.
   */
  public void isEnrichedWith(EnrichmentItem enrItem, XFemModel model) {
    if (this.isEnrichable()) {
      if (!(this.getEnrichmentItemListOfNode().contains(enrItem))) {
        this.setEnrichmentItemListOfNode(enrItem);
      }
      this.setIsEnriched(true);
      this.setIsUpdated();
      model.setEnrichedNodesList(this);
    }
  }

  /**
   * Removes the provided EnrichmentItem enrItem from enrichmentitemListOfNode member.
   * @param enrItem The provided Enrichment Item.
   */
  public void deleteEnrichmentItem(EnrichmentItem enrItem) {
    this.getEnrichmentItemListOfNode().remove(enrItem);
  }

  /**
   * resolveLinearDependency.
   * @param enrItem The provided Enrichment Item.
   * @param model model
   */
  public void resolveLinearDependency(EnrichmentItem enrItem, XFemModel model) {
    // Using the area inclusion criterion to remove discontinuous enriched
    // nodes

    // get the support of this Node from the Domain
    List<XfemElement> mySupport = this.getElementsThatIbelongTo();
    ListIterator<XfemElement> mySupportIter = mySupport.listIterator();

    double a = 0.0; // A is the area of the support
    double a1 = 0.0; // the area above the CrackInterior
    double temp = 0.0;

    List<XfemElement> elemList = enrItem.getInteractedElements();
    ListIterator<XfemElement> iter = elemList.listIterator();
    // Loop on elements in nodal support, say e. If e intersects with
    // enrItem, then
    // compute the area of e above enrItem by e->giveAreaAboveEnrItem() ;
    while (mySupportIter.hasNext()) {
      XfemElement e = mySupportIter.next();
      a += e.getMyArea();
      while (iter.hasNext()) {
        XfemElement eInteracted = iter.next();
        if (e.equals(eInteracted)) {
          a1 += e.computeAreaAboveEnrItem(enrItem); // area of part of
          // element above
          // the enrItem
          temp += e.getMyArea(); // area of elements in nodal support
          // which are split by the crack
        }
      }
    }

    double eps = 0.0001;
    int check = this.getPosition();

    if (check == 1) { // node is above the crack
      a1 += a - temp;
    }
    double a2 = a - a1; // the area below the Crack

    // finally the area inclusion criteria is applied
    if ((a1 / a < eps) || (a2 / a < eps)) {
      this.getEnrichmentItemListOfNode().remove(enrItem); // do not enrich
      // this node
      // with H(x) any
      // more
      // after being removed enrichment, if enrichmentitemListOfNode does
      // not contain any
      // enrichment item, then this node is a classical node !!!
      if (this.getEnrichmentItemListOfNode().size() == 0) {
        this.setIsEnriched(false);
        // update the enriched-nodes-list of Model !!!
        model.removeNodeFromEnrichedNodesList(this);
      }
    }
  }

  /**
   * If this Node is enriched, then adds the new degrees of freedom at this Node.
   */
  @SuppressWarnings("rawtypes")
  public void update() {
    if (this.isUpdated()) {
      // Adds new DOF labels to Node
      Node node = this.getNode();

      ArrayList<String> stdDofLbls = new ArrayList<String>();
      stdDofLbls.addAll(node.getNodeValues(Node.DOF_LABELS).getStringPointValue());

      ArrayList<String> enrDofLbls = new ArrayList<String>();
      ListIterator myEnrItems = this.getEnrichmentItemListOfNode().listIterator();
      while (myEnrItems.hasNext()) {
        EnrichmentItem myEnrItem = (EnrichmentItem) myEnrItems.next();
        enrDofLbls.addAll(myEnrItem.getMyEnrichedDofLabels().getStringPointValue());
      }

      ArrayList<String> newDofLbls = new ArrayList<String>();
      for (int i = 0; i < stdDofLbls.size(); i++) {
        newDofLbls.add(stdDofLbls.get(i));
      }
      for (int j = 0; j < enrDofLbls.size(); j++) {
        newDofLbls.add(enrDofLbls.get(j));
      }

      PointValues stdDofLabels = new StringPointValues();
      stdDofLabels.setPointValueAsString(stdDofLbls);
      PointValues enrDofLabels = new StringPointValues();
      enrDofLabels.setPointValueAsString(enrDofLbls);
      PointValues newDofLabels = new StringPointValues();
      newDofLabels.setPointValueAsString(newDofLbls);

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        node.getNodeValues().put(XfemElementNode.STANDARD_DOF_LABELS, stdDofLabels);
        node.getNodeValues().put(XfemElementNode.ENRICHED_DOF_LABELS, enrDofLabels);
        node.setNodeValues(Node.DOF_LABELS, newDofLabels);
      }

      int numberOfNewDofs = enrDofLbls.size();

      // Adds new Restraints to Node if it has anyone
      if (node.nodeValuesContainsKey(Node.RESTRAINTS)) {
        int i = 0;
        int j = 0;
        ArrayList<Boolean> newRestraints = new ArrayList<Boolean>(numberOfNewDofs);
        while (j < numberOfNewDofs) {
          if (i == stdDofLbls.size()) {
            i = 0;
          }
          newRestraints.add(node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i));
          i = i + 1;
          j = j + 1;
        }
        (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue()).addAll(newRestraints);
      }

      // Adds new COEFFICIENTS_A (Mass) to Node
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        ArrayList<Double> newCoefficientsA = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newCoefficientsA.add(0.0);
        }
        (node.getNodeValues(Node.COEFFICIENTS_A).getDoublePointValue()).addAll(newCoefficientsA);
      }

      // Adds new COEFFICIENTS_B (Damping) to Node
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        ArrayList<Double> newCoefficientsB = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newCoefficientsB.add(0.0);
        }
        (node.getNodeValues(Node.COEFFICIENTS_B).getDoublePointValue()).addAll(newCoefficientsB);
      }

      // Adds new COEFFICIENTS_C (Stiffness) to Node
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        ArrayList<Double> newCoefficientsC = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newCoefficientsC.add(0.0);
        }
        (node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue()).addAll(newCoefficientsC);
      }

      // Adds new PRE_STATE_VARIABLE (PreDisplacements) to Node
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        ArrayList<Double> newPreStateVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newPreStateVar.add(0.0);
        }
        (node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue()).addAll(newPreStateVar);
      }

      // Adds new PRE_DERIVED_STATE_VARIABLE (PreVelocities) to Node
      if (node.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        ArrayList<Double> newPreDerivedStateVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newPreDerivedStateVar.add(0.0);
        }
        (node.getNodeValues(Node.PRE_DERIVED_STATE_VARIABLE).getDoublePointValue()).addAll(newPreDerivedStateVar);
      }

      // Adds new STATE_VARIABLE (Displacements) to Node
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        ArrayList<Double> newStateVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newStateVar.add(0.0);
        }
        (node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue()).addAll(newStateVar);
      }

      // Adds new DERIVED_STATE_VARIABLE (Velocities) to Node
      if (node.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        ArrayList<Double> newDerivedStateVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newDerivedStateVar.add(0.0);
        }
        (node.getNodeValues(Node.DERIVED_STATE_VARIABLE).getDoublePointValue()).addAll(newDerivedStateVar);
      }

      // Adds new SECOND_DERIVED_STATE_VARIABLE (Accelerations) to Node
      if (node.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        ArrayList<Double> newSecondDerivedStateVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newSecondDerivedStateVar.add(0.0);
        }
        (node.getNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE).getDoublePointValue()).addAll(newSecondDerivedStateVar);
      }

      // Adds new UNKNOWN_DUAL_VARIABLE (Reactions) to Node
      if (node.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        ArrayList<Double> newUnknownDualVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newUnknownDualVar.add(0.0);
        }
        (node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue()).addAll(newUnknownDualVar);
      }

      // Adds new DUAL_VARIABLE (Force/Momentum) to Node
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        ArrayList<Double> newDualVar = new ArrayList<Double>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newDualVar.add(0.0);
        }
        (node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue()).addAll(newDualVar);
      }

      // Adds new EQUATIONS to Node
      if (node.nodeValuesContainsKey(Node.EQUATIONS)) {
        ArrayList<Integer> newEquations = new ArrayList<Integer>(numberOfNewDofs);
        for (int i = 0; i < numberOfNewDofs; i++) {
          newEquations.add(0);
        }
        (node.getNodeValues(Node.EQUATIONS).getIntPointValue()).addAll(newEquations);
      }
    }
  }

  /**
   * setUnenriched.
   * @param model model
   */
  public void setUnenriched(XFemModel model) {
    if (this.getIsEnriched()) {
      // Removes new DOF labels from Node
      Node node = this.getNode();

      ArrayList<String> enrDofLbls = new ArrayList<String>();
      ListIterator<EnrichmentItem> myEnrItems = this.getEnrichmentItemListOfNode().listIterator();
      while (myEnrItems.hasNext()) {
        EnrichmentItem myEnrItem = (EnrichmentItem) myEnrItems.next();
        enrDofLbls.addAll(myEnrItem.getMyEnrichedDofLabels().getStringPointValue());
      }

      ArrayList<String> stdDofLbls = new ArrayList<String>();
      for (int i = 0; i < node.getNodeValues(Node.DOF_LABELS).getStringPointValue().size() - enrDofLbls.size(); i++) {
        stdDofLbls.add(node.getNodeValues(Node.DOF_LABELS).getStringPointValue(i));
      }

      PointValues stdDofLabels = new StringPointValues();
      stdDofLabels.setPointValueAsString(stdDofLbls);

      if (node.nodeValuesContainsKey(Node.DOF_LABELS)) {
        node.getNodeValues().remove(XfemElementNode.STANDARD_DOF_LABELS);
        node.getNodeValues().remove(XfemElementNode.ENRICHED_DOF_LABELS);
        node.setNodeValues(Node.DOF_LABELS, stdDofLabels);
      }
      this.getNodeValues().remove(XfemElementNode.STANDARD_DOF_LABELS);
      this.getNodeValues().remove(XfemElementNode.ENRICHED_DOF_LABELS);
      this.getNodeValues().remove(Node.DOF_LABELS);

      // Removes new State Variables, Dual Variables, Unknown Variables
      // and new Equations from Node
      int lastIndex = 0;
      int index = stdDofLbls.size();
      while (index != lastIndex) {
        (node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue()).remove(index);
        (node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue()).remove(index);
        (node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).getDoublePointValue()).remove(index);
        (node.getNodeValues(Node.EQUATIONS).getIntPointValue()).remove(index);
        lastIndex = (node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue()).size();
      }

      this.setIsEnriched(false);
      model.getEnrichedNodesList().remove(this);
      this.isEnrichable(false);
      this.getEnrichmentItemListOfNode().clear();
    }
  }

  /**
   * Gets the number of standard degrees of freedom associated with this node.
   * @return The number of standard degrees of freedom associated with this node.
   */
  public int getNumberOfStandardDofs() {
    Node node = this.getNode();
    if (this.getIsEnriched() && node.nodeValuesContainsKey(XfemElementNode.STANDARD_DOF_LABELS)) {
      PointValues pv = this.getNodeValues(XfemElementNode.STANDARD_DOF_LABELS);
      if (pv.getSize() != 2) {
        System.out.println("O ERRO EST� NA CLASSE XFEMElementNode NO M�TODO getNumberOfStandardDOFs NO NO " + this.getLabel() + " LOOP 1 - PV.SIZE = " + pv.getSize());
        return 2;
      } else {
        return pv.getSize();
      }
    } else {
      if (this.getNumberOfDegreesOfFreedom() != 2) {
        System.out.println("O ERRO EST� NA CLASSE XFEMElementNode NO M�TODO getNumberOfStandardDOFs NO NO " + this.getLabel() + " LOOP 2 - PV.SIZE = " + this.getNumberOfDegreesOfFreedom());
        return 2;
      } else {
        return (this.getNumberOfDegreesOfFreedom());
      }
    }

  }

  /**
   * Gets the number of additional degrees of freedom associated with this node when it is enriched.
   * @return The number of additional degrees of freedom associated with this node.
   */
  public int getNumberOfEnrichedDofs() {
    Node node = this.getNode();
    if (this.getIsEnriched() && node.nodeValuesContainsKey(XfemElementNode.ENRICHED_DOF_LABELS)) {
      PointValues pv = this.getNodeValues(XfemElementNode.ENRICHED_DOF_LABELS);
      return pv.getSize();
    } else {
      return 0;
    }
  }

  /**
   * getPosition.
   * @return Returns the Position in regard of crack.
   */
  @SuppressWarnings("unchecked")
  public int getPosition() {
    HashMap<String, Object> hm1 = this.getNode().getNodeValues();
    HashMap<String, Object> hm2 = (HashMap<String, Object>) hm1.get(XFEM_NODE_VALUES);
    int value = (Integer) hm2.get(POSITION);
    return value;
  }

  /**
   * setPosition.
   * @param position Sets the Position in regard of crack.
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void setPosition(int position) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    int value = position;
    hm2.put(POSITION, value);
  }

  /**
   * isEnrichable.
   * @return true or false
   */
  @SuppressWarnings("unchecked")
  public boolean isEnrichable() {
    HashMap<String, Object> hm1 = this.getNode().getNodeValues();
    HashMap<String, Object> hm2 = (HashMap<String, Object>) hm1.get(XFEM_NODE_VALUES);
    boolean value = (Boolean) hm2.get(IS_ENRICHABLE);
    return value;
  }

  /**
   * isEnrichable.
   * @param value true or false
   */
  @SuppressWarnings({ "rawtypes", "unchecked" })
  public void isEnrichable(boolean value) {
    HashMap hm1 = this.getNode().getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEM_NODE_VALUES);
    boolean setValue = value;
    hm2.put(IS_ENRICHABLE, setValue);
  }

  /**
   * getAreaInclusionCriterion.
   * @param tip tip
   * @return true or false
   */
  public boolean getAreaInclusionCriterion(CrackTip tip) {
    double tolerance = 0.0001;
    double areaAbove = 0.0;
    double areaBelow = 0.0;
    ListIterator<XfemElement> mySupport = this.getElementsThatIbelongTo().listIterator();
    while (mySupport.hasNext()) {
      XfemElement elm = mySupport.next();
      if (elm.isCohesiveCrackSplited() || elm.isCohesiveCrackOnEdge() || elm.isCohesiveCrackOnNode()) {
        double areaAboveSplitedElm = elm.computeAreaAboveEnrItem(tip);
        double areaBelowSplitedElm = elm.getMyArea() - areaAboveSplitedElm;
        areaAbove = areaAbove + areaAboveSplitedElm;
        areaBelow = areaBelow + areaBelowSplitedElm;
      } else {
        if (elm.belongsToPositiveOmega()) {
          areaAbove = areaAbove + elm.getMyArea();
        } else {
          areaBelow = areaBelow + elm.getMyArea();
        }
      }
    }
    double areaMinimal;
    if (areaAbove < areaBelow) {
      areaMinimal = areaAbove;
    } else {
      areaMinimal = areaBelow;
    }
    double area = areaAbove + areaBelow;
    boolean result = false;
    double test = areaMinimal / area;
    if (test >= tolerance) {
      result = true;
    }

    return result;
  }

  /**
   * Return the number of degress of freedom of this Node.
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    PointValues pv = this.getNodeValues(DOF_LABELS);
    return pv.getSize();
  }

}