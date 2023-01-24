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

package br.ufmg.dees.insane.model.bemmodel;

import br.ufmg.dees.insane.analysismodel.BemPlanePotential;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.element.Bem3dCellWithEmbeddedDiscont;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.element.CellGenerationCriteria;
import br.ufmg.dees.insane.model.bemmodel.integration.BemIntegrationCriterionBeer;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ8;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.SubElementable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class representing a BEM model.
 * @since May 2011
 */
public class BemModel extends Model implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  private boolean infiniteDomain = false;

  private IMatrix initialElastic;
  
  private ArrayList<BemElement> cellsList = new ArrayList<BemElement>();
  private ArrayList<BemElement> activableCellsDiscont = new ArrayList<BemElement>();
  private ArrayList<BemElement> alwaysInactiveCellsList = new ArrayList<BemElement>();
  
  private ArrayList<BemElement> newActivatedDiscontCellsList = new ArrayList<BemElement>();

  private boolean newCellDiscontActivated = false;
  
  private boolean  ImposeDiscontSurfaceDirections = false;

  private ArrayList<String> printNodalResultList = new ArrayList<String>();

  public IMatrix getInitialElastic() {
    return initialElastic;
  }

  public void setInitialElastic(IMatrix initialElastic) {
    this.initialElastic = initialElastic;
  }

  private boolean constantDomainLoad = false;
  private IVector constantDomainLoadValue;

  /** This Model's Geometric Nodes list. */
  private final ArrayList<Node> geometricNodes = new ArrayList<Node>();

  private CellGenerationCriteria cellGenCrit;

  /**
   * A method to return the cell generation criteria.
   * @return the cell generation criterion.
   */
  public CellGenerationCriteria getCellGenCrit() {
    return cellGenCrit;
  }

  /**
   * A method to set the cell generation criteria.
   * @param cgc the cell generation criterion.
   */
  public void setCellGenCrit(CellGenerationCriteria cgc) {
    this.cellGenCrit = cgc;
  }

  /**
   * Returns true for infinite domain.
   * @return A boolean.
   */
  public boolean hasInfiniteDomain() {
    return infiniteDomain;
  }

  /**
   * Returns true for constant domain load.
   * @return A boolean.
   */
  public boolean hasConstantDomainLoad() {
    return constantDomainLoad;
  }

  /**
   * Returns a vector with constant domain load.
   * @return A IVector.
   */
  public IVector getConstantDomainLoadValue() {
    return constantDomainLoadValue;
  }

  /**
   * Sets infinite domain key.
   * @param infiniteDomain A boolean.
   */
  public void setInfiniteDomain(boolean infiniteDomain) {
    this.infiniteDomain = infiniteDomain;
  }

  /**
   * Sets constant domain load domain key.
   * @param constantDomainLoad A boolean.
   */
  public void setConstantDomainLoad(boolean constantDomainLoad) {
    this.constantDomainLoad = constantDomainLoad;
  }

  /**
   * Sets the constant domain load.
   * @param constantDomainLoadValue A IVector.
   */
  public void setConstantDomainLoadValue(IVector constantDomainLoadValue) {
    this.constantDomainLoadValue = constantDomainLoadValue;
  }

  public ArrayList<BemElement> getCellsList() {
    return cellsList;
  }
  public void setCellsList(ArrayList<BemElement> cellsList) {
    this.cellsList = cellsList;
  }

  public ArrayList<BemElement> getActivableCellsDiscont() {
    return activableCellsDiscont;
  }
  public void setActivableCellsDiscont(ArrayList<BemElement> activableCellsDiscont) {
    this.activableCellsDiscont = activableCellsDiscont;
  }  
  
  public ArrayList<BemElement> getAlwaysInactiveCellsList() {
    return alwaysInactiveCellsList;
  }
  public void setAlwaysInactiveCellsList(ArrayList<BemElement> alwaysInactiveCellsList) {
    this.alwaysInactiveCellsList = alwaysInactiveCellsList;
  }
    
  public ArrayList<BemElement> getNewActivatedDiscontCellsList() {
    return newActivatedDiscontCellsList;
  }
  public void setNewActivatedDiscontCellsList(ArrayList<BemElement> newActivatedDiscontCellsList) {
    this.newActivatedDiscontCellsList = newActivatedDiscontCellsList;
  }
  
   
  
  @Override
  public void init() {

    setLabel(this.getClass().getSimpleName());

    initKeys();

    initElements();

    initNodes();

    for (Element e : this.getElementsList()) {

      // Associating BemNodes degeneration with the BemElements.

      BemElement be = (BemElement) e;
      for (int n = 0; n < be.getIncidence().size(); n++) {
        be.addDegeneration(((BemNode) be.getIncidence().get(n).getNode()).getDgn());
      }

    }

    // TEMPORARY. Yet to see a better way to initialize it.
    ((BemProblemDriver) getProblemDriver()).setIntegrationCriteria(new BemIntegrationCriterionBeer());

  }

  /** Initializes BemNodes. */
  private void initNodes() {

    for (Node n : this.getNodesList()) {

      BemNode bn = (BemNode) n;
      bn.init(getGlobalAnalysisModel(), getMaterialsList().get(0), getConstitutiveModelsList().get(0));

      // TEMPORARY. Yet to see a better way to initialize it.
      if (getDegenerationsList().size() == 0) {
        this.add(bn.getDgn());
      }

    }

    if (geometricNodes.size() != 0) {

      for (Node n : geometricNodes) {

        BemNode bn = (BemNode) n;
        bn.init(getGlobalAnalysisModel(), getMaterialsList().get(0), getConstitutiveModelsList().get(0));

      }

    }

  }

  /** Initializes BemElements. */
  private void initElements() {

    for (Element e : this.getElementsList()) {

      BemElement be = (BemElement) e;

      be.getDegenerations().clear();

      be.initDefaultLambdaValues();

      if (be.getShape() instanceof BT3) {

        double d1 = be.getShiftLambda()[0];
        double d2 = be.getShiftLambda()[1];
        double d3 = be.getShiftLambda()[2];

        if (d1 != 0.0 || d2 != 0.0 || d3 != 0.0) {

          BemNode newIncidence0 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[] { (1.0 - d2 - d3), d2 }).toDoubleArray()));
          newIncidence0.setInternal(true);
          BemNode newIncidence1 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[] { d1, (1.0 - d1 - d3) }).toDoubleArray()));
          newIncidence1.setInternal(true);
          BemNode newIncidence2 = new BemNode(new IPoint3d(be.getCartesianPointCoords(new double[] { d1, d2 }).toDoubleArray()));
          newIncidence2.setInternal(true);

          if (d2 != 0.0 || d3 != 0.0) {
            newIncidence0.setLabel(be.getIncidence().get(0).getNode().getLabel() + be.getLabel());
            be.getIncidence().get(0).setNode(newIncidence0);
            this.add(newIncidence0);
          }
          if (d1 != 1.0 || d3 != 1.0) {
            newIncidence1.setLabel(be.getIncidence().get(1).getNode().getLabel() + be.getLabel());
            be.getIncidence().get(1).setNode(newIncidence1);
            this.add(newIncidence1);
          }
          if (d1 != 1.0 || d2 != 1.0) {
            newIncidence2.setLabel(be.getIncidence().get(2).getNode().getLabel() + be.getLabel());
            be.getIncidence().get(2).setNode(newIncidence2);
            this.add(newIncidence2);
          }
        }

      } else {

        double[] lb = be.getShiftLambda();

        if (lb != null) {

          boolean simpleTractionDiscontinuity = false;
          for (int i = 0; i < lb.length; i++) {
            if (lb[i] != 1.0) {
              simpleTractionDiscontinuity = true;
            }
          }

          if (be.isTractionDiscontinBE() && !simpleTractionDiscontinuity) {

            // It is necessary to create all possible new incidences before updating the element.

            double[][] oldIncidenceNaturalCoords = be.getShape().getNaturalNodalCoords().transpose3().toDoubleArray();
            double[][] newIncidenceNaturalCoords = ((SubElementable) be.getShape()).getNaturalNodalCoords(be.getShiftLambda()).transpose3().toDoubleArray();

            BemNode[] newIncidences = new BemNode[be.getShape().getNumberOfNodes()];

            // Creating possible new incidences / nodes:

            for (int i = 0; i < oldIncidenceNaturalCoords.length; i++) {

              IPoint3d newPoint = new IPoint3d(be.getCartesianPointCoords(newIncidenceNaturalCoords[i]).toDoubleArray());

              newIncidences[i] = getBemNode(newPoint, 1E-8);

              if (newIncidences[i] == null) {
                newIncidences[i] = new BemNode(newPoint);
                newIncidences[i].setLabel(be.getIncidence().get(i).getNode().getLabel() + be.getLabel());
                newIncidences[i].setInternal(be.isInternal());
              }

            }

            // Associating different material to new incidences / nodes:

            boolean differentMaterial = true;

            for (int i = 0; i < oldIncidenceNaturalCoords.length; i++) {

              if (((BemNode) be.getIncidence().get(i).getNode()).getDgn() == null) {
                differentMaterial = false;
              }

            }

            if (differentMaterial) {

              for (int i = 0; i < oldIncidenceNaturalCoords.length; i++) {
                newIncidences[i].setDgn(((BemNode) be.getIncidence().get(i).getNode()).getDgn());
              }

            }

            // Updating element possible new incidences and adding possible new nodes to model:

            for (int i = 0; i < oldIncidenceNaturalCoords.length; i++) {

              boolean different = false;
              for (int j = 0; j < oldIncidenceNaturalCoords[i].length; j++) {
                if (oldIncidenceNaturalCoords[i][j] != newIncidenceNaturalCoords[i][j]) {
                  different = true;
                }
              }

              if (different) {
                be.getIncidence().get(i).setNode(newIncidences[i]);
                if (!getNodesList().contains(e.getIncidence().get(i).getNode())) {
                  this.add(newIncidences[i]);
                }
              }
            }
          }
        }
      }

      be.init(getGlobalAnalysisModel(), getMaterialsList().get(0), getConstitutiveModelsList().get(0));

    }

    addBoundaryElementsIncidencesAsModelNodes();

    removeNodesWithoutElementsAndUpdateAllBoundaryConditions();
    
    setInternalElementsAsCells();

    changesForProgressiveCellActivationOption();
    
//    this.getActivableCellsDiscont().add(this.getCellsList().get(0));

//    if (this.getActivableCellsDiscont().isEmpty()) {
//      for (int i = 0; i < this.getCellsList().size(); i++) {
//        this.getActivableCellsDiscont().add(this.getCellsList().get(i));
//      }
//    }
    
    for (int i = 0; i < this.getCellsList().size(); i++) {
      Bem3dCellWithEmbeddedDiscont cell = (Bem3dCellWithEmbeddedDiscont) this.getCellsList().get(i);
      ArrayList<ElementNode> elemNode = cell.getGeomIncOfDiscontInitialFace();
//      ArrayList<ElementNode> elemNode = ((BemConstantElement) cell).getGeometricIncidences();
      if (!elemNode.isEmpty()) {
        this.getActivableCellsDiscont().add(this.getCellsList().get(i));
      }
    }
    
  }

  /**
   * Returns the BemNode with the specified coords.
   * @param point The point of the desired BemNode.
   * @param tol The coordinates tolerance.
   * @return The BemNode with the specified coords.
   */
  public BemNode getBemNode(IPoint3d point, double tol) {

    for (Node n : getNodesList()) {
      BemNode bn = (BemNode) n;
      double distance = bn.getPoint().distance(point);
      if (distance < tol) {
        return bn;
      }
    }
    return null;
  }

  /** Checks and removes nodes which don't belong to any element. */
  public void removeNodesWithoutElementsAndUpdateAllBoundaryConditions() {

    ListIterator<Node> nodesList = getNodesList().listIterator();
    while (nodesList.hasNext()) {
      BemNode node = (BemNode) nodesList.next();
      if (!node.isDetached()) {
        ArrayList<BemElement> nodeElements = getNodeElements(node);
        if (nodeElements.size() == 0) {
          // if the currente node was defined as displacement control node, shift the control to a new discontinuous node (to be done). 
          geometricNodes.add(node);
          nodesList.remove();
        }
        if (nodeElements.size() == 1) {
          BemElement be = nodeElements.get(0);
          int loc = be.coincidesWithWhichIncidence(node);
          if (be.getShape() instanceof BL1 || be.getShape() instanceof BL2 || be.getShape() instanceof BL3) {
            if (loc != 2) {
              setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(be.coincidesWithWhichIncidence(node)));
            }
          }
          //------------------------------------------------------------------------------apc
          if (be.getShape() instanceof BQ4 || be.getShape() instanceof BQ8) {
            setBoundaryConditionForNewDiscontinuousNode(be.getIncidence().get(be.coincidesWithWhichIncidence(node)));
          }
          //---------------------------------------------------------------------------------
        }
      }

    }
  }
  
  
  /** Checks and adds element incidences in model as nodes. */
  public void addBoundaryElementsIncidencesAsModelNodes() {

    ListIterator<Element> elementsList = getElementsList().listIterator();
    while (elementsList.hasNext()) {
      BemElement be = (BemElement) elementsList.next();
      for (int i = 0; i < be.getIncidence().size(); i++) {
        ArrayList<Node> nodesList = getNodesList();

//------------------------------------------------------        
        boolean contain = false;
        for (int k = 0; k < nodesList.size(); k++) {
          if (be.getIncidence().get(i).getNode().getLabel().equals(nodesList.get(k).getLabel())) {
            contain = true;
          }
       }
//------------------------------------------------------        
//        if (!nodesList.contains(be.getIncidence().get(i).getNode())) {
        if (!contain) {  
          nodesList.add(be.getIncidence().get(i).getNode());
        }
      }
    }
  }

  /**
   * Sets the appropriate essential boundary condition based on the discontinuous element natural condition. That is, if
   * natural is prescribed, essential is unknown; and vice-versa.
   * @param elmNode A ElementNode.
   */
  public void setBoundaryConditionForNewDiscontinuousNode(ElementNode elmNode) {

    if (elmNode.getElementNodeValues().containsKey(ElementNode.TRACTION_PRESCRIBED)) {

      int size = elmNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getSize();
      BooleanPointValues bpv = new BooleanPointValues();
      for (int j = 0; j < size; j++) {
        if (elmNode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
          bpv.addPointValue(false);
        } else {
          bpv.addPointValue(true);
        }
      }
      elmNode.getNode().setNodeValues(Node.RESTRAINTS, bpv);
    }
  }

  /** Initiates the static variables of the node, according the Model Problem Driver. */
  public void initKeys() {

    Node.setNodeLabels(Node.STATE_VARIABLE, getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.DERIVED_STATE_VARIABLE, getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.SECOND_DERIVED_STATE_VARIABLE, getProblemDriver().getSecondDerivedStateVariableLabel());
    Node.setNodeLabels(Node.DUAL_VARIABLE, getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.PRE_STATE_VARIABLE, "Prescribed " + getProblemDriver().getStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DERIVED_STATE_VARIABLE, "Prescribed " + getProblemDriver().getDerivedStateVariableLabel());
    Node.setNodeLabels(Node.PRE_DUAL_VARIABLE, "Prescribed " + getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.UNKNOWN_DUAL_VARIABLE, "Unknown " + getProblemDriver().getDualVariableLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_A, getProblemDriver().getCoefficientALabel());
    Node.setNodeLabels(Node.COEFFICIENTS_B, getProblemDriver().getCoefficientBLabel());
    Node.setNodeLabels(Node.COEFFICIENTS_C, getProblemDriver().getCoefficientCLabel());

  }

  /** Deactivate all internal elements (cells). */
  public void deactivateAllInternalElements() {
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal()) {
        be.setActive(false);
      }
    }
  }

  /** Deactivate all internal elements (cells) and its incidences. */
  public void deactivateAllInternalElementsAndItsIncidences() {
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal()) {
        be.setActive(false);
        for (int i = 0; i < be.getIncidence().size(); i++) {
          if (((BemNode) be.getIncidence().get(i).getNode()).isInternal()) {
            ((BemNode) be.getIncidence().get(i).getNode()).setActive(false);
          }
        }
      }
    }
  }

  /**
   * Activate all internal elements (cells) and sets the given field as the integration field for each one.
   * @param fieldLabel A string.
   */
  public void activateAllInternalElements(String fieldLabel) {
    ListIterator<Element> elements = getElementsList().listIterator();
    while (elements.hasNext()) {
      BemElement be = (BemElement) elements.next();
      if (be.isInternal()) {
        be.setActive(true);
        be.setFieldLabel(fieldLabel);
      }
    }
  }

  /**
   * Activate a list of internal elements and its incidences if this model contains the element and its status is
   * inactive.
   * @param newbes A list of internal elements.
   */
  public void activateGivenInternalElements(ArrayList<BemElement> newbes) {
    for (BemElement be : newbes) {
      if (be.isInternal() && !be.isActive() && getElementsList().contains(be)) {
        be.setActive(true);
      }
      for (int i = 0; i < be.getIncidence().size(); i++) {
        if (!((BemNode) be.getIncidence().get(i).getNode()).isActive()) {
          ((BemNode) be.getIncidence().get(i).getNode()).setActive(true);
        }
      }
    }
  }

  @Override
  public void clean() {
    // TODO Auto-generated method stub
  }

  @Override
  public void cleanResults() {
    // TODO Auto-generated method stub
  }

  @Override
  public void update() throws Exception {
    setChanged();
    hasChanged();
    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();
      node.update();
    }
    this.notifyObservers(this);
  }

  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * A method to get the nearest boundary node from the given node.
   * @param node A Node.
   * @return The nearest active boundary node (self-regular BIEs).
   */
  public BemNode getNearestBoundaryNode(BemNode node) {
    if (!node.isInternal() && node.isActive()) {
      return node;
    } else {
      BemNode nearestBoundaryNode = null;
      boolean firstcheck = false;
      double distance = 0.0;
      ListIterator<Node> nodeslist = getNodesList().listIterator();
      while (nodeslist.hasNext()) {
        BemNode tempNode = (BemNode) nodeslist.next();
        if (!tempNode.isInternal() && tempNode.isActive()) {
          double tempDistance = node.getPoint().distance(tempNode.getPoint());
          if (distance > tempDistance || !firstcheck) {
            nearestBoundaryNode = tempNode;
            distance = tempDistance;
            firstcheck = true;
          }
        }
      }
      return nearestBoundaryNode;
    }
  }

  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * getNodeElements.
   * @param node A BemNode
   * @return The elements which share the given node.
   **/
  public ArrayList<BemElement> getNodeElements(BemNode node) {

    ArrayList<BemElement> ne = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();

      if (be.containNodeAsIncidence(node)) {
        ne.add(be);
      }

    }

    return ne;

  }
  
  
  /**
   * getNodeBoundaryElements.
   * @param node A BemNode
   * @return The boundary elements which share the given node.
   */
  public ArrayList<BemElement> getNodeBoundaryElements(BemNode node) {

    ArrayList<BemElement> nbe = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (!be.isInternal() && be.containNodeAsIncidence(node)) {
        nbe.add(be);
      }
    }

    return nbe;

  }

  /**
   * getNodeInternalElements.
   * @param node A BemNode
   * @return The internal elements which share the given node.
   */
  public ArrayList<BemElement> getNodeInternalElements(BemNode node) {

    ArrayList<BemElement> nie = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();

      if (be.isInternal() && be.containNodeAsIncidence(node)) {
        nie.add(be);
      }

    }

    return nie;

  }

  /**
   * getNodeActiveInternalElements.
   * @param node A BemNode
   * @return The active internal elements which share the given node.
   */
  public ArrayList<BemElement> getNodeActiveInternalElements(BemNode node) {

    ArrayList<BemElement> niae = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal() && be.isActive() && be.containNodeAsIncidence(node)) {
        niae.add(be);
      }
    }

    return niae;

  }

  /**
   * getNodeInactiveInternalElements.
   * @param node A BemNode
   * @return The inactive internal elements which share the given node.
   */
  public ArrayList<BemElement> getNodeInactiveInternalElements(BemNode node) {

    ArrayList<BemElement> niie = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal() && !be.isActive() && be.containNodeAsIncidence(node)) {
        niie.add(be);
      }
    }

    return niie;

  }

  /**
   * Gives a list with internal inactive elements.
   * @return The inactive internal elements list.
   */
  public ArrayList<BemElement> getInactiveInternalElementsList() {

    ArrayList<BemElement> niie = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal() && !be.isActive()) {
        niie.add(be);
      }
    }

    return niie;

  }

  /**
   * Gives a list with active elements.
   * @return The active elements list.
   */
  public ArrayList<BemElement> getActiveElementsList() {

    ArrayList<BemElement> ae = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isActive()) {
        ae.add(be);
      }
    }

    return ae;

  }

  /**
   * Returns the element with the given label.
   * @param elemLabel A String.
   * @return e A BemElement.
   */
  public BemElement getElementByLabel(String elemLabel) {

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.getLabel().equals(elemLabel)) {
        return be;
      }
    }

    return null;

  }

  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * Evaluates the third BIE using the linear elastic relationship.
   * @param variable The known second variable.
   */
  public void evaluateThirdBieUsingElasticRelationship(String variable) {
    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();
      if (node.isActive()) {
        this.evaluateThirdBieUsingElasticRelationship(node, variable);
      }
    }
  }

  /**
   * Evaluates the third BIE using the linear elastic relationship.
   * @param node A BemNode.
   * @param variable The known second variable.
   */
  public void evaluateThirdBieUsingElasticRelationship(BemNode node, String variable) {

    Material mat = node.getDgn().getMaterial();

    IMatrix matE = getGlobalAnalysisModel().getDualInternalVariablesOperator(mat.getPs());

    String thirdBie = "";
    IVector thirdVariableVector = null;

    if (variable.equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {

      thirdBie = Degeneration.IVAR;
      IVector stress = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.DIVAR);
      IMatrix matEi = matE.inverse();
      thirdVariableVector = matEi.mul(stress);

    }

    if (variable.equals(BemProblemDriver.INTERNAL_VARIABLE)) {

      thirdBie = Degeneration.DIVAR;
      IVector strain = (IVector) node.getDgn().getRepresentation().getConstitutiveVariables(Degeneration.IVAR);
      thirdVariableVector = matE.mul(strain);

    }

    node.getDgn().getRepresentation().setConstitutiveVariables(thirdBie, thirdVariableVector);

  }

  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * This method extrapolates to boundary nodes the second and third BIE results evaluated at domain cells. The
   * extrapolated value is evaluated and saved ONLY if a boundary node is found at the boundary of a domain cell AND the
   * found boundary node is not one of the domain cell's current incidences.
   */
  public void extrapolateToBoundaryNodesSecondAndThirdBie() {

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();

      if (!node.isInternal() && node.isActive() && getNodeInternalElements(node).size() == 0) {

        IVector exIvar = new IVector(getGlobalAnalysisModel().getNumberOfInternalVariables());
        IVector exDIvar = new IVector(getGlobalAnalysisModel().getNumberOfDualInternalVariables());

        // (* Extrapolating discontinuous cells fields. *)
        ListIterator<BemElement> discElems = getListOfDiscontinuousInternalElementsSharingANode(node).listIterator();

        while (discElems.hasNext()) {

          BemElement element = (BemElement) discElems.next();

          double[] pointNaturalCoords = element.getShape().getNaturalNodalCoords().getColumn(element.coincidesWithWhichBoundaryPoint(node)).toDoubleArray();

          exIvar.add(element.getExtrapolatedInternalVariable(pointNaturalCoords));
          exDIvar.add(element.getExtrapolatedDualInternalVariable(pointNaturalCoords));

        }

        if (getListOfDiscontinuousInternalElementsSharingANode(node).size() != 0) {
          exIvar.scale(1.0 / getListOfDiscontinuousInternalElementsSharingANode(node).size());
          exDIvar.scale(1.0 / getListOfDiscontinuousInternalElementsSharingANode(node).size());
        }

        // (* Extrapolating constant cells fields. *)
        IVector eivce = new IVector(getGlobalAnalysisModel().getNumberOfInternalVariables());
        IVector edivce = new IVector(getGlobalAnalysisModel().getNumberOfDualInternalVariables());

        double avrgR = 0.0;

        ListIterator<BemElement> constElems = getListOfConstantInternalElementsSharingANode(node).listIterator();

        while (constElems.hasNext()) {

          BemElement element = (BemElement) constElems.next();

          double[] pointNaturalCoords = new double[element.getShape().getNumberOfNaturalCoords()];

          double dist = node.getPoint().distance(element.getIncidence().get(0).getNode().getPoint());

          avrgR = avrgR + dist;

          eivce.add(element.getExtrapolatedInternalVariable(pointNaturalCoords).scale2(dist));
          edivce.add(element.getExtrapolatedDualInternalVariable(pointNaturalCoords).scale2(dist));

        }

        if (getListOfConstantInternalElementsSharingANode(node).size() != 0) {
          eivce.scale(1.0 / avrgR);
          edivce.scale(1.0 / avrgR);
        }

        exIvar.add(eivce);
        exDIvar.add(edivce);

        // (* Averaging for constant and discontinuous cells fields, if necessary. *)
        if ((getListOfConstantInternalElementsSharingANode(node).size() != 0) && (getListOfDiscontinuousInternalElementsSharingANode(node).size() != 0)) {
          exIvar.scale(0.5);
          exDIvar.scale(0.5);
        }

        // (* Setting fields to boundary nodes. *)
        setSolutionOnNodeDegenerationConstitutiveVariables(node, exIvar, Degeneration.IVAR);
        setSolutionOnNodeDegenerationConstitutiveVariables(node, exDIvar, Degeneration.DIVAR);

      }

    }

  }

  /**
   * This method gets a list discontinuous (not including constant) internal elements which contains the given node in
   * its geometry.
   * @param node A BemNode.
   * @return A list of internal elements.
   */
  public ArrayList<BemElement> getListOfDiscontinuousInternalElementsSharingANode(BemNode node) {

    ArrayList<BemElement> nie = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();

      if (be.isInternal() && !be.containNodeAsIncidence(node) && be.coincidesWithAnElementBoundaryPoint(node) && !(be instanceof BemConstantElement)) {
        nie.add(be);
      }

    }

    return nie;

  }

  /**
   * This method gets a list constant internal elements which contains the given node in its geometry.
   * @param node A BemNode.
   * @return A list of internal elements.
   */
  public ArrayList<BemElement> getListOfConstantInternalElementsSharingANode(BemNode node) {

    ArrayList<BemElement> nie = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();

      if (be.isInternal() && !be.containNodeAsIncidence(node) && be.coincidesWithAnElementBoundaryPoint(node) && (be instanceof BemConstantElement)) {
        nie.add(be);
      }

    }

    return nie;

  }

  /**
   * This method gets a list constant elements (internal or boundary) which contains the given node in its geometry.
   * @param node A BemNode.
   * @return A list of elements.
   */
  public ArrayList<BemElement> getListOfConstantElementsSharingANode(BemNode node) {

    ArrayList<BemElement> ne = new ArrayList<BemElement>();

    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();

      if (!be.containNodeAsIncidence(node) && be.coincidesWithAnElementBoundaryPoint(node) && (be instanceof BemConstantElement)) {
        ne.add(be);
      }

    }

    return ne;

  }

  /**
   * This method returns the list of boundary nodes originated from a geometric node for traction discontinuity at boundary 
   * @param geomNode A geometric BemNode
   * @return A list of BemNodes
   */
  public ArrayList<BemNode> getListOfDiscontinuousNodesOriginated(BemNode geomNode) {

    ArrayList<BemNode> discontNodes = new ArrayList<BemNode>();
    String geomNodeLabel = geomNode.getLabel();
    
    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();
      if (!node.isInternal()) {
        String nodeLabel = node.getLabel();
        int pos = nodeLabel.indexOf('E');
        if (pos >= 0) {
          String n = nodeLabel.substring(0, pos);
          if (n.equals(geomNodeLabel)) {
//            System.out.print(nodeLabel + " * ");
            discontNodes.add(node);
          }
        }
      }
    }    
    return discontNodes;
  }
  
  
  /**
   * This method extrapolates to geometric nodes (nodes which defines the geometry of constant elements, but is not an
   * incidence) the second and third BIE results evaluated at domain cells.
   */
  public void extrapolateToGeometricNodesSecondAndThirdBie() {

    ListIterator<Node> nodes = geometricNodes.listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();

      IVector exIvar = new IVector(getGlobalAnalysisModel().getNumberOfInternalVariables());
      IVector exDIvar = new IVector(getGlobalAnalysisModel().getNumberOfDualInternalVariables());

      double avrgR = 0.0;

      ListIterator<BemElement> constElems = getListOfConstantInternalElementsSharingANode(node).listIterator();
      while (constElems.hasNext()) {

        BemElement element = (BemElement) constElems.next();

        if (element.isActive()) {

          double[] pointNaturalCoords = new double[element.getShape().getNumberOfNaturalCoords()];

          double dist = node.getPoint().distance(element.getIncidence().get(0).getNode().getPoint());

          avrgR = avrgR + dist;

          exIvar.add(element.getExtrapolatedInternalVariable(pointNaturalCoords).scale2(dist));
          exDIvar.add(element.getExtrapolatedDualInternalVariable(pointNaturalCoords).scale2(dist));

        }

      }

      if (avrgR != 0.0) {
        exIvar.scale(1.0 / avrgR);
        exDIvar.scale(1.0 / avrgR);
      }

      setSolutionOnNodeDegenerationConstitutiveVariables(node, exIvar, Degeneration.IVAR);
      setSolutionOnNodeDegenerationConstitutiveVariables(node, exDIvar, Degeneration.DIVAR);

    }

  }

  /**
   * This method extrapolates to geometric nodes (nodes which defines the geometry of constant elements, but is not an
   * incidence) the displacements results evaluated at domain cells.
   */
  public void extrapolateToGeometricNodesStateVariables() {
    
    ListIterator<Node> nodes = geometricNodes.listIterator();

    while (nodes.hasNext()) {

      BemNode node = (BemNode) nodes.next();

      IVector exDispl = new IVector(getGlobalAnalysisModel().getDominion());

      if (this.getGlobalAnalysisModel() instanceof BemPlanePotential) {
        exDispl.setSize(1);
      }

      double avrgR = 0.0;

      if (node.isInternal()) {

        ListIterator<BemElement> constElems = getListOfConstantElementsSharingANode(node).listIterator();
        while (constElems.hasNext()) {
          BemElement element = (BemElement) constElems.next();
          if (element.isActive()) {
            double dist = node.getPoint().distance(element.getIncidence().get(0).getNode().getPoint());
            avrgR = avrgR + dist;
            for (int i = 0; i < exDispl.getSize(); i++) {
              double du = element.getIncidence().get(0).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
              exDispl.addElement(i, du * dist);
            }
          }
        }
        if (avrgR != 0.0) {
          exDispl.scale(1.0 / avrgR);
        }
        for (int k = 0; k < exDispl.getSize(); k++) {
          if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k)) {
            exDispl.setElement(k, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(k));
          }
        }
        setSolutionOnNode(node, exDispl, Node.STATE_VARIABLE);
      } else {
        
        ListIterator<BemNode> discontNodes = getListOfDiscontinuousNodesOriginated(node).listIterator();
        while (discontNodes.hasNext()) {
          BemNode discontNode = (BemNode) discontNodes.next();
          for (int i = 0; i < exDispl.getSize(); i++) {
            double du = discontNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
            exDispl.addElement(i, du);
          }
        }
        exDispl.scale(1.0 / (exDispl.getSize()));
        setSolutionOnNode(node, exDispl, Node.STATE_VARIABLE);
      }
    }   //. end while (nodes.hasNext())
  }

  
  
  /**
   * Set internal elements in a list of cells in BemModel
   * @param model a BemModel
   */
  private void setInternalElementsAsCells() {
    if (!this.getCellsList().isEmpty()) {
      return;
    }
    ArrayList<BemElement> cells = new ArrayList<BemElement>();
    for (int i = 0; i < this.getElementsList().size(); i++) {
      BemElement e = (BemElement) this.getElementsList().get(i);
      if (e.isInternal()) {
        cells.add(e);
      }
    }    
    this.setCellsList(cells);
  }
    
  
  /**
   * For progressive cells activation option, deactivate the cells that are not part of the surface
   * where the discontinuity arises. The progressive cell activation option is considered true if 
   * there are any cells with geomIncOfDiscontInitialFace initially set.
   */
  public void changesForProgressiveCellActivationOption() {
    boolean progressiveCellActivation = false;
    
    for (int i = 0; i < this.getCellsList().size(); i++) {
      Bem3dCellWithEmbeddedDiscont cell = (Bem3dCellWithEmbeddedDiscont) this.getCellsList().get(i);
      if (!cell.getGeomIncOfDiscontInitialFace().isEmpty()) {
        progressiveCellActivation = true;
        i = this.getCellsList().size();
      }
    }

    if (progressiveCellActivation) {
      for (int i = 0; i < this.getCellsList().size(); i++) {
        Bem3dCellWithEmbeddedDiscont cell = (Bem3dCellWithEmbeddedDiscont) this.getCellsList().get(i);
        if (cell.getGeomIncOfDiscontInitialFace().isEmpty()) {
          cell.setActive(false);
          ((BemNode) cell.getIncidence().get(0).getNode()).setActive(false);
        }
      }
    }
    
  }
  
  
  
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * Sets the boundary solution results on the respective nodes. It's stored on: - the calculated displacements values,
   * in the correspondent NODE'S map with the key "STATE VARIABLE". - the calculated tractions values, in the
   * correspondent ELEMENTNODE'S map with the key "DUAL VARIABLE".
   * @param vecXu The vector containing the solution.
   */
  public void setBoundarySolutionOnNodes(IVector vecXu) {

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode node = (BemNode) nodes.next();

      if (!node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
          if (!node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
            int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
            double du = vecXu.getElement(tempRow);
            node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);
          }
        }
      }
    }

    ListIterator<Element> elements = getElementsList().listIterator();
    while (elements.hasNext()) {
      BemElement element = (BemElement) elements.next();

      if (!element.isInternal() && element.isActive()) {

        for (int i = 0; i < element.getIncidence().size(); i++) {
          ElementNode elmnode = element.getIncidence().get(i);
          Node node = elmnode.getNode();
          for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
            if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
              if (!elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
                int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
                double dt = vecXu.getElement(tempRow);
                elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).setPointValueAsDouble(j, dt);
              }
            }
          }
        }
      }
    }
  }

  /**
   * setInternalDisplacementSolutionOnNodes.
   * @param vecDisp The vector containing the solution for internal displacements.
   */
  public void setInternalDisplacementSolutionOnNodes(IVector vecDisp) {

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {

      BemNode node = (BemNode) nodes.next();

      if (node.isActive() && node.isInternal()) {

        int size = node.getNodeValues(Node.EQUATIONS).getSize();
        int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(0) - 1;
        IVector vecNodalDisp = vecDisp.getVector(row, size);

        setSolutionOnNode(node, vecNodalDisp, Node.STATE_VARIABLE);

      }

    }

  }

  /**
   * setInternalDisplacementSolutionOnNewNodes.
   * @param vecDisp The vector containing the solution for internal displacements.
   * @param nodes The list of nodes.
   */
  public void setInternalDisplacementSolutionOnNewNodes(IVector vecDisp, ArrayList<BemNode> nodes) {

    for (BemNode bn : nodes) {

      if (bn.isActive() && bn.isInternal()) {

        int size = bn.getNodeValues(Node.EQUATIONS).getSize();
        int row = bn.getNodeValues(Node.EQUATIONS).getIntPointValue(0) - 1;
        IVector vecNodalDisp = vecDisp.getVector(row, size);

        setSolutionOnNode(bn, vecNodalDisp, Node.STATE_VARIABLE);

      }
    }
  }

  /**
   * setSolutionOnNode.
   * @param node A BemNode.
   * @param nodalSolution The vector containing the nodal solution.
   * @param key A string defining where to store the nodal solution.
   */
  public void setSolutionOnNode(BemNode node, IVector nodalSolution, String key) {

    for (int j = 0; j < nodalSolution.getSize(); j++) {
      double du = nodalSolution.getElement(j);
      node.getNodeValues(key).setPointValueAsDouble(j, du);
    }

  }

  /**
   * setSecondVariableSolutionOnNodes.
   * @param secondVariableVector The vector containing the solution for the second BIE.
   * @param key The key defining where to store the solution. (Degeneration.IVAR or Degeneration.DIVAR.)
   */
  public void setSecondVariableSolutionOnNodes(IVector secondVariableVector, String key) {

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (nodeActiveInitialField(bn)) {

        int size = bn.getNodeValues(Node.DIVEQUATIONS).getSize();
        int row = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
        IVector vecNodalSecondVariables = secondVariableVector.getVector(row, size);

        setSolutionOnNodeDegenerationConstitutiveVariables(bn, vecNodalSecondVariables, key);

      }
    }
  }

  /**
   * setSecondVariableSolutionOnNewNodes.
   * @param secondVariableVector The vector containing the solution for the second BIE.
   * @param key The key defining where to store the solution. (Degeneration.IVAR or Degeneration.DIVAR.)
   * @param nodes The list of nodes.
   */
  public void setSecondVariableSolutionOnNewNodes(IVector secondVariableVector, String key, ArrayList<BemNode> nodes) {

    for (BemNode bn : nodes) {
      if (nodeActiveInitialField(bn)) {

        int size = bn.getNodeValues(Node.DIVEQUATIONS).getSize();
        int row = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(0) - 1;
        IVector vecNodalSecondVariables = secondVariableVector.getVector(row, size);

        setSolutionOnNodeDegenerationConstitutiveVariables(bn, vecNodalSecondVariables, key);

      }
    }
  }

  /**
   * setSolutionOnNodeDegenerationConstitutiveVariables.
   * @param node A BemNode.
   * @param nodalSolution The vector containing the nodal solution.
   * @param key A string defining where to store the nodal solution.
   */
  public void setSolutionOnNodeDegenerationConstitutiveVariables(BemNode node, IVector nodalSolution, String key) {

    node.getDgn().getRepresentation().setConstitutiveVariables(key, nodalSolution);

  }

  /**
   * Returns a vector with the boundary unknowns solution.
   * @return vecXu A IVector.
   */
  public IVector getBoundarySolutionFromNodesAsVector() {
    int numBoundaryNodes = getNumberOfActiveBoundaryNodes();
    int numDoF = getGlobalAnalysisModel().getDofLabels().getSize();
    IVector vecXu = new IVector(numBoundaryNodes * numDoF);
    ListIterator<Element> elements = getElementsList().listIterator();
    while (elements.hasNext()) {
      BemElement element = (BemElement) elements.next();

      if (!element.isInternal() && element.isActive()) {

        for (int i = 0; i < element.getIncidence().size(); i++) {
          ElementNode elmnode = element.getIncidence().get(i);
          Node node = elmnode.getNode();
          for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
            if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
              if (!elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
                int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
                double dt = (Double) elmnode.getElementNodeValues(ElementNode.DUAL_VARIABLE).getPointValue(j);
                vecXu.setElement(tempRow, dt);
              }
            } else {
              int tempRow = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
              double du = (Double) node.getNodeValues(Node.STATE_VARIABLE).getPointValue(j);
              vecXu.setElement(tempRow, du);
            }
          }
        }
      }
    }
    return vecXu;
  }

  /**
   * Collects the boundary displacements and arranges them in an vector. For nodes with unknown STATE_VARIABLE, this
   * method collects from the given IVector parameter. For nodes with prescribed STATE_VARIABLE, this method collects
   * from the node NODEVALUES MAP.
   * @param boundarySolution A IVector containing the boundary solution.
   * @return A vector with the boundary unknowns solution.
   */
  public IVector collectBoundaryDisplacementFromVectorAndFromNodes(IVector boundarySolution) {

    IVector vecDisp = new IVector(getNumberOfActiveBoundaryNodes() * getGlobalAnalysisModel().getDofLabels().getSize());

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (!bn.isInternal() && bn.isActive()) {

        for (int j = 0; j < bn.getNodeValues(Node.RESTRAINTS).getSize(); j++) {

          double du = 0.0;
          int row = bn.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;

          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
            du = bn.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          } else {
            du = boundarySolution.getElement(row);
          }

          vecDisp.setElement(row, du);

        }
      }
    }

    return vecDisp;

  }

  /**
   * A method that collects displacement solution from nodes and returns a vector. Attention: The order of the internal
   * values follows the NodesList order and they are allocated after all boundary displacements! Not any numbered
   * equation.
   * @param boundarySolution A IVector.
   * @param internalSolution A IVector.
   * @return A vector with the boundary and internal unknowns solution.
   */
  public IVector collectDisplacementSolutionFromNodesAsVector(IVector boundarySolution, IVector internalSolution) {

    IVector vecDisp = new IVector(getNumberOfActiveNodes() * getGlobalAnalysisModel().getDofLabels().getSize());

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {

      BemNode node = (BemNode) nodes.next();

      if (!node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNodeValues(Node.RESTRAINTS).getSize(); j++) {

          double du = 0.0;
          int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;

          if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
            du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          } else {
            du = boundarySolution.getElement(row);
          }

          vecDisp.setElement(row, du);

        }
      } else if (node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

          int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
          double du = internalSolution.getElement(row);
          vecDisp.setElement(row + boundarySolution.getSize(), du);

        }

      }
    }

    vecDisp.reduceOrder(getRestrictedDoFs());

    return vecDisp;

  }

  /**
   * Gets the STATE_VARIABLE from every active boundary node NODEVALUES MAP and arranges them in an vector.
   * @return A vector with the boundary displacements.
   */
  public IVector getBoundaryDisplacementFromNodes() {

    IVector vecDisp = new IVector(getNumberOfActiveBoundaryNodes() * getGlobalAnalysisModel().getDofLabels().getSize());

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (!bn.isInternal() && bn.isActive()) {

        for (int j = 0; j < bn.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

          double du = bn.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          int row = bn.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
          vecDisp.setElement(row, du);

        }
      }
    }

    return vecDisp;

  }

  /**
   * Returns a vector constructed with nodes displacement solutions.
   * @return A vector with the boundary unknowns solution.
   */
  public IVector getDisplacementSolutionFromNodesAsVector() {

    IVector vecDisp = new IVector(getNumberOfActiveNodes() * getGlobalAnalysisModel().getDofLabels().getSize());

    int firstInternalRow = getNumberOfActiveBoundaryNodes() * getGlobalAnalysisModel().getDofLabels().getSize();

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {

      BemNode node = (BemNode) nodes.next();

      if (!node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

          double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
          vecDisp.setElement(row, du);

        }
      } else if (node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

          double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          int row = firstInternalRow + node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
          vecDisp.setElement(row, du);

        }

      }
    }

    vecDisp.reduceOrder(getRestrictedDoFs());

    return vecDisp;

  }

  /**
   * Gets the DUAL_STATE_VARIABLE from every active boundary element node ELEMENTNODEVALUES MAP and arranges them in an
   * vector.
   * @return A vector with the boundary tractions.
   */
  public IVector getBoundaryTractionFromElmentNodes() {

    int vecSize = 0;

    for (Element e : this.getElementsList()) {
      BemElement be = (BemElement) e;
      if (!be.isInternal() && be.isActive()) {
        for (int i = 0; i < be.getIncidence().size(); i++) {
          for (int j = 0; j < be.getIncidence().get(i).getNumberOfDegreesOfFreedom(); j++) {
            vecSize++;
          }
        }
      }
    }

    IVector vecTractions = new IVector(vecSize);

    for (Element e : this.getElementsList()) {
      BemElement be = (BemElement) e;
      if (!be.isInternal() && be.isActive()) {

        for (int i = 0; i < be.getIncidence().size(); i++) {
          ElementNode en = be.getIncidence().get(i);

          for (int j = 0; j < en.getNumberOfDegreesOfFreedom(); j++) {

            double dt = (Double) en.getElementNodeValues(ElementNode.DUAL_VARIABLE).getPointValue(j);
            int row = en.getElementNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
            vecTractions.setElement(row, dt);

          }
        }
      }
    }

    return vecTractions;

  }

  /**
   * Returns a vector with the displacements of all internal nodes. Attention: The order of the values follows the
   * NodesList order! Not any numbered equation.
   * @return A vector with the displacements of all internal nodes.
   */
  public IVector getInternalDisplacementSolutionFromNodesAsVector() {

    IVector vecDisp = new IVector(getNumberOfActiveInternalNodes() * getGlobalAnalysisModel().getDofLabels().getSize());

    ListIterator<Node> nodes = getNodesList().listIterator();
    while (nodes.hasNext()) {

      BemNode node = (BemNode) nodes.next();

      if (node.isInternal() && node.isActive()) {

        for (int j = 0; j < node.getNodeValues(Node.STATE_VARIABLE).getSize(); j++) {

          double du = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j);
          int row = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
          vecDisp.setElement(row, du);

        }
      }
    }

    return vecDisp;

  }

  /**
   * Gets the second variable from all nodes.
   * @param key A string defining which solution (Degeneration.IVAR or Degeneration.DIVAR).
   * @return A vector with the solution of all nodes.
   */
  public IVector getSecondVariableFromNodes(String key) {

    int size = 0;

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      size += ((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key)).getSize();
    }

    IVector vecSecondVariables = new IVector(size);

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;

      IVector vecNodalSecondVariable = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key);

      for (int j = 0; j < vecNodalSecondVariable.getSize(); j++) {

        double ds = vecNodalSecondVariable.getElement(j);
        int row = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
        vecSecondVariables.setElement(row, ds);

      }

    }

    return vecSecondVariables;

  }

  /**
   * Gets the second variable only from the Active Initial Field nodes.
   * @param key A string defining which solution (Degeneration.IVAR or Degeneration.DIVAR).
   * @return A vector with the second variable only from the Active Initial Field nodes.
   */
  public IVector getSecondVariableFromActiveInitialFieldNodes(String key) {

    int size = 0;

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (nodeActiveInitialField(bn)) {

        size += ((IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key)).getSize();

      }
    }

    IVector vecSecondVariables = new IVector(size);

    for (Node n : this.getNodesList()) {
      BemNode bn = (BemNode) n;
      if (nodeActiveInitialField(bn)) {

        IVector vecNodalSecondVariable = (IVector) bn.getDgn().getRepresentation().getConstitutiveVariables(key);

        for (int j = 0; j < vecNodalSecondVariable.getSize(); j++) {

          double ds = vecNodalSecondVariable.getElement(j);
          int row = bn.getNodeValues(Node.DIVEQUATIONS).getIntPointValue(j) - 1;
          vecSecondVariables.setElement(row, ds);

        }
      }
    }

    return vecSecondVariables;

  }

  /**
   * Verifies if the second variable field is to be controlled in the given node.
   * @param bn A BemNode.
   * @return A boolean.
   */
  public boolean nodeActiveInitialField(BemNode bn) {

    BemProblemDriver pd = ((BemProblemDriver) this.getProblemDriver());
    
    boolean check1 = bn.isActive();
    boolean check2 = bn.isInternal();
    boolean check3 = !pd.getSecondBieDomainFormulationKey().equals(BemProblemDriver.NONE);
    boolean check4 = !pd.getSecondBieBoundaryFormulationKey().equals(BemProblemDriver.NONE);
   
    return (check1 && (check2 && check3 || !check2 && check4));
    
    
//    return (bn.isActive()
//        && (bn.isInternal() && pd.getSecondBieDomainFormulationKey() != BemProblemDriver.NONE || !bn.isInternal() && pd.getSecondBieBoundaryFormulationKey() != BemProblemDriver.NONE));

  }

  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------
  // ------------------------------------------------------------------------------------

  /**
   * Return the number of active elements.
   * @return the number of active elements.
   */
  public int getNumberOfActiveElements() {
    int count = 0;
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isActive()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active boundary elements.
   * @return the number of active boundary elements.
   */
  public int getNumberOfActiveBoundaryElements() {
    int count = 0;
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isActive() && !be.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active internal elements.
   * @return the number of active internal elements.
   */
  public int getNumberOfActiveInternalElements() {
    int count = 0;
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isActive() && be.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active and inactive boundary element.
   * @return the number of active and inactive boundary elements.
   */
  public int getNumberOfActiveAndInactiveBoundaryElements() {
    int count = 0;
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (!be.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active and inactive internal elements.
   * @return The number of active and inactive internal elements.
   */
  public int getNumberOfActiveAndInactiveInternalElements() {
    int count = 0;
    for (Iterator<Element> el = getElementsList().iterator(); el.hasNext();) {
      BemElement be = (BemElement) el.next();
      if (be.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active nodes.
   * @return the number of active nodes.
   */
  public int getNumberOfActiveNodes() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isActive()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active boundary nodes.
   * @return the number of active boundary nodes.
   */
  public int getNumberOfActiveBoundaryNodes() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isActive() && !bn.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active internal nodes.
   * @return the number of active internal nodes.
   */
  public int getNumberOfActiveInternalNodes() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isActive() && bn.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active and inactive boundary nodes.
   * @return the number of active and inactive boundary nodes.
   */
  public int getNumberOfActiveAndInactiveBoundaryNodes() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (!bn.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of active and inactive internal nodes.
   * @return the number of active and inactive internal nodes.
   */
  public int getNumberOfActiveAndInactiveInternalNodes() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isInternal()) {
        count++;
      }
    }
    return count;
  }

  /**
   * Return the number of restricted DoFs of active nodes.
   * @return the number of restricted DoFs of active nodes.
   */
  public int getNumberOfRestrictedDoFs() {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isActive() && !bn.isInternal()) {
        for (int j = 0; j < bn.getNodeValues(Node.RESTRAINTS).getSize(); j++) {
          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
            count++;
          }
        }
      }
    }
    return count;
  }

  /**
   * getNumberOfRestrictedDoFsUntilADefinedEqNumber.
   * @param eqNum the number of a specified DoF.
   * @return the number of restricted DoFs of active nodes until a defined DoF (Equation number).
   */
  public int getNumberOfRestrictedDoFsUntilADefinedEqNumber(int eqNum) {
    int count = 0;
    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();
      if (bn.isActive() && !bn.isInternal()) {
        for (int j = 0; j < bn.getNodeValues(Node.RESTRAINTS).getSize(); j++) {
          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j) && bn.getNodeValues(Node.EQUATIONS).getIntPointValue(j) < eqNum) {
            count++;
          }
        }
      }
    }
    return count;
  }

  /**
   * Attention: the array is mounted with (Equation - 1) integer numbers.
   * @return the array of integers with restricted equations.
   */
  public int[] getRestrictedDoFs() {

    int[] restrictedDoFs = new int[getNumberOfRestrictedDoFs()];

    int count = 0;

    for (Iterator<Node> nl = getNodesList().iterator(); nl.hasNext();) {
      BemNode bn = (BemNode) nl.next();

      if (bn.isActive() && !bn.isInternal()) {
        for (int j = 0; j < bn.getNodeValues(Node.RESTRAINTS).getSize(); j++) {
          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
            restrictedDoFs[count] = bn.getNodeValues(Node.EQUATIONS).getIntPointValue(j) - 1;
            count++;
          }
        }
      }

    }
    return restrictedDoFs;
  }

  @Override
  public String toString() {
    String st = "";
    BemProblemDriver pd = (BemProblemDriver) getProblemDriver();
    st += getLabel() + "\n\n";
    st += "1st: " + pd.getFirstBieChoice() + "\t2nd: " + pd.getSecondBieKey();
    if (pd.getInitialFieldLabel() != null) {
      st += "\tInitialField: " + pd.getInitialFieldLabel();
    }
    st += "\n" + getGlobalAnalysisModel().getClass().getSimpleName();
    st += "\n\n";
    st += "Nodes: " + getNodesList().size() + "\n";
    st += " - Boundary: " + getNumberOfActiveAndInactiveBoundaryNodes() + " (" + getNumberOfActiveBoundaryNodes() + " active)\n";
    st += " - Internal: " + getNumberOfActiveAndInactiveInternalNodes() + " (" + getNumberOfActiveInternalNodes() + " active)\n\n";
    st += "Elements: " + getElementsList().size() + "\n";
    st += " - Boundary: " + getNumberOfActiveAndInactiveBoundaryElements() + " (" + getNumberOfActiveBoundaryElements() + " active" + printNumberOfBoundaryElementsPerShape(this) + ")\n";
    st += " - Internal: " + getNumberOfActiveAndInactiveInternalElements() + " (" + getNumberOfActiveInternalElements() + " active" + printNumberOfInternalElementsPerShape(this) + "))";
    return st;
  }

  /**
   * Print how many boundary elements per shape.
   * @param model A BemModel.
   * @return A string to be printed.
   */
  public static String printNumberOfBoundaryElementsPerShape(BemModel model) {
    String st = "";
    for (Iterator<Shape> sl = model.getShapesList().iterator(); sl.hasNext();) {
      Shape sh = sl.next();
      int count = 0;
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (!be.isInternal() && be.getShape().equals(sh)) {
          count++;
        }
      }
      if (count != 0) {
        st += ", " + count + " " + sh.getClass().getSimpleName();
      }
    }
    return st;
  }

  /**
   * Print how many internal elements per shape.
   * @param model A BemModel.
   * @return A string to be printed.
   */
  public static String printNumberOfInternalElementsPerShape(BemModel model) {
    String st = "";
    for (Iterator<Shape> sl = model.getShapesList().iterator(); sl.hasNext();) {
      Shape sh = sl.next();
      int count = 0;
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.isInternal() && be.getShape().equals(sh)) {
          count++;
        }
      }
      if (count != 0) {
        st += ", " + count + " " + sh.getClass().getSimpleName();
      }
    }
    return st;
  }

  /**
   * Returns this Model's Geometric Nodes list.
   * @return This Model's Geometric Nodes list.
   */
  public ArrayList<Node> getGeometricNodesList() {
    return (geometricNodes);
  }

  public boolean isNewCellDiscontActivated() {
    return newCellDiscontActivated;
  }

  public void setNewCellDiscontActivated(boolean newCellDiscontActivated) {
    this.newCellDiscontActivated = newCellDiscontActivated;
  }

  public ArrayList<String> getPrintNodalResultList() {
    return printNodalResultList;
  }
  public void setPrintNodalResultList(ArrayList<String> printNodalResultList) {
    this.printNodalResultList = printNodalResultList;
  }

  public boolean isImposeDiscontSurfaceDirections() {
    return ImposeDiscontSurfaceDirections;
  }

  public void setImposeDiscontSurfaceDirections(boolean imposeDiscontSurfaceDirections) {
    ImposeDiscontSurfaceDirections = imposeDiscontSurfaceDirections;
  }

  
// orginal method, modified in 23ago21 to include geometric nodes from boundary, when using b.e. with discontinuity
//----------------------------------------------------------------------------------------------------------------------
//  /**
//   * This method extrapolates to geometric nodes (nodes which defines the geometry of constant elements, but is not an
//   * incidence) the displacements results evaluated at domain cells.
//   */
//  public void extrapolateToGeometricNodesStateVariables() {
//
//    ListIterator<Node> nodes = geometricNodes.listIterator();
//
//    while (nodes.hasNext()) {
//
//      BemNode node = (BemNode) nodes.next();
//
//      IVector exDispl = new IVector(getGlobalAnalysisModel().getDominion());
//
//      if (this.getGlobalAnalysisModel() instanceof BemPlanePotential) {
//        exDispl.setSize(1);
//      }
//
//      double avrgR = 0.0;
//
//      ListIterator<BemElement> constElems = getListOfConstantElementsSharingANode(node).listIterator();
//
//      while (constElems.hasNext()) {
//
//        BemElement element = (BemElement) constElems.next();
//
//        if (element.isActive()) {
//
//          double dist = node.getPoint().distance(element.getIncidence().get(0).getNode().getPoint());
//
//          avrgR = avrgR + dist;
//
//          for (int i = 0; i < exDispl.getSize(); i++) {
//            double du = element.getIncidence().get(0).getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
//            exDispl.addElement(i, du * dist);
//          }
//
//        }
//
//      }
//
//      if (avrgR != 0.0) {
//        exDispl.scale(1.0 / avrgR);
//      }
//
//      for (int k = 0; k < exDispl.getSize(); k++) {
//        if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(k)) {
//          exDispl.setElement(k, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(k));
//        }
//      }
//
//      setSolutionOnNode(node, exDispl, Node.STATE_VARIABLE);
//
//    }
//
//  }
  
  
  
  
  
  
}