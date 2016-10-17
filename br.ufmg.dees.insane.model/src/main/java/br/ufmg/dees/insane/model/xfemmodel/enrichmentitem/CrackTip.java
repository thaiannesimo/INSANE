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

package br.ufmg.dees.insane.model.xfemmodel.enrichmentitem;

import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.NonLocalPrincipalStressDirection;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.BoundaryElementIncrement;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentdetector.ElementAroundPointDetect;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.Vertice;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * @author Kelson Wolff
 * 
 */
public class CrackTip extends EnrichmentItem {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  private Segment tipSegment;

  /**
   * 
   */
  private boolean isActive;

  /**
   * 
   */
  private CrackInterior myCrackInterior;

  /**
   * The boolean information if this crack tip is on an element edge or not. If
   * isOnElementEdge holds true, this crack tip is on element edge. If
   * isOnElementEdge holds false, this crack tip is inside an element or on a
   * node.
   */
  private boolean isOnElementEdge;

  /**
   * 
   */
  private boolean stillInTipElement;

  /**
   * The boolean information if this crack tip is on an node or not. If isOnNode
   * holds true, this crack tip is on node. If isOnNode holds false, this crack
   * tip is inside an element or on element edge.
   */
  private boolean isOnNode;

  private boolean isOnBoundaryMesh;

  private boolean isInsideElement;

  private boolean isParallelToElementEdge;

  /**
   * The crack surface normal vector computed at this crack tip.
   */
  private IVector normalCrackVector;

  /**
   * The unit vector oriented from last to next crack tip.
   */
  private IVector crackOrientationVector;

  /**
   * 
   */
  public CrackTip() {
    super();
    // TODO Auto-generated constructor stub
    this.setMyGeometry(new Vertice());
    this.tipSegment = null;
    this.isActive = true;
    this.stillInTipElement = true;
    this.isOnElementEdge = false;
    this.isOnNode = false;
    this.isInsideElement = false;
    this.setMyEnrDetector(new ElementAroundPointDetect());
    this.isOnBoundaryMesh = false;
    this.isParallelToElementEdge = false;
  }

  /**
   * @return Returns the stillInTipElement.
   */
  public boolean isStillInTipElement() {
    return stillInTipElement;
  }

  /**
   * @param stillInTipElement The stillInTipElement to set.
   */
  public void setStillInTipElement(boolean stillInTipElement) {
    this.stillInTipElement = stillInTipElement;
  }

  /**
   * Gets the boolean information if this crack tip is on an node or not. If
   * isOnNode holds true, this crack tip is on node. If isOnNode holds false,
   * this crack tip is inside an element or on an element edge.
   * 
   * @return Returns the isOnNode.
   */
  public boolean isOnNode() {
    return isOnNode;
  }

  /**
   * @return the isParallelToElementEdge
   */
  public boolean isParallelToElementEdge() {
    return isParallelToElementEdge;
  }

  /**
   * @param isParallelToElementEdge the isParallelToElementEdge to set
   */
  public void setParallelToElementEdge(boolean isParallelToElementEdge) {
    this.isParallelToElementEdge = isParallelToElementEdge;
  }

  /**
   * @return the isInsideElement
   */
  public boolean isInsideElement() {
    return isInsideElement;
  }

  /**
   * @param isInsideElement the isInsideElement to set
   */
  public void setInsideElement(boolean isInsideElement) {
    this.isInsideElement = isInsideElement;
  }

  /**
   * Sets the boolean information if this crack tip is on an node or not. If
   * isOnNode holds true, this crack tip is on node. If isOnNode holds false,
   * this crack tip is inside an element or on an element edge.
   * 
   * @param isOnNode The isOnNode to set.
   */
  public void setOnNode(boolean isOnNode) {
    this.isOnNode = isOnNode;
  }

  /**
   * @return the normalCrackVector
   */
  public IVector getNormalCrackVector() {
    return normalCrackVector;
  }

  /**
   * @param normalCrackVector the normalCrackVector to set
   */
  public void setNormalCrackVector(IVector normalCrackVector) {
    this.normalCrackVector = normalCrackVector;
  }

  /**
   * @return Returns the isActive.
   */
  public boolean isActive() {
    return isActive;
  }

  /**
   * @return Returns the myCrackInterior.
   */
  public CrackInterior getMyCrackInterior() {
    return myCrackInterior;
  }

  /**
   * Integral.
   */
  public void computeInteractionIntegral() {

  }

  /**
   * @return Returns the tipSegment.
   */
  public Segment getTipSegment() {
    if (this.tipSegment == null) {
      Vertice tip = this.getTip();
      PiecewiseLinear myDead = tip.getMyParent();
      this.tipSegment = myDead.getSegmentContain(tip);
    }
    return tipSegment;
  }

  /**
   * @param tipSegment The tipSegment to set.
   */
  public void setTipSegment(Segment tipSegment) {
    this.tipSegment = tipSegment;
  }

  /**
   * @param isActive The isActive to set.
   */
  public void setActive(boolean isActive) {
    this.isActive = isActive;
  }

  /**
   * @param myCrackInterior The myCrackInterior to set.
   */
  public void setMyCrackInterior(CrackInterior myCrackInterior) {
    this.myCrackInterior = myCrackInterior;
  }

  /**
   * @return true or false
   */
  public boolean giveState() {
    return this.isActive;
  }

  /**
   * 
   */
  public void kill() {
    this.isActive = false;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem#
   * resolveLinearDependency()
   */
  @Override
  public void resolveLinearDependency(XFemModel model) {
    // TODO Auto-generated method stub

  }

  @Override
  public void updateMyGeometry(CrackGrowthDirectionLaw dirLaw, CrackGrowthIncrementLaw incLaw) {
    // TODO Auto-generated method stub

  }

  /**
   * @param model model
   * @throws Exception e
   */
  public void updateMyGeometry(XFemModel model) throws Exception {
    // TODO Auto-generated method stub
    int lastIndex = this.getInteractedElements().size() - 1;
    XFEMElement currentTipElement = this.getInteractedElements().get(lastIndex);
    IPoint3d currentCrackTipPoint = null;
    if (this.getInteractedElements().size() == 1) {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getFirstPoint().getX(),
          this.getTipSegment().getFirstPoint().getY());
    } else {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getSecondPoint().getX(),
          this.getTipSegment().getSecondPoint().getY());
    }
    IPoint3d center = currentCrackTipPoint;

    double inCircleRadius = 1.5 * Math.sqrt(currentTipElement.getMyArea());
    double gaussPointsRadius = 2.0 * Math.sqrt(currentTipElement.getMyArea());
    // double declineLRadius = 3.0 *
    // Math.sqrt(currentTipElement.getMyArea());
    // ((NonLocalPrincipalStressDirection)model.getDirectionLaw()).setDeclineL(declineLRadius);

    String a = "ENRICHED ELEMENTS ARE EXCLUDED";

    List<XFEMElement> setOfElms = this.getSetOfElementsForCrackDirectionComputation(currentTipElement, center,
        inCircleRadius, a);

    double tensileStrengthFactor = 1.0 * ((CohesiveCrackPropagation) model.getCrackPropagation()).getTensileStrength();

    if (a.equals("AHEAD TIP ELEMENTS") && this.crackOrientationVector != null) {
      IPoint3d tgDirection = new IPoint3d(this.crackOrientationVector.getElement(0),
          this.crackOrientationVector.getElement(1));
      double radius2 = 0.5 * Math.sqrt(currentTipElement.getMyArea());
      double x2 = currentCrackTipPoint.getX() + (tgDirection.getX() * radius2);
      double y2 = currentCrackTipPoint.getY() + (tgDirection.getY() * radius2);
      IPoint3d center2 = new IPoint3d(x2, y2);
      center = center2;
      gaussPointsRadius = 1.0 * Math.sqrt(currentTipElement.getMyArea());
    } else if (a.equals("AHEAD TIP ELEMENT") && this.crackOrientationVector != null) {
      gaussPointsRadius = 2.0 * Math.sqrt(currentTipElement.getMyArea());
    }

    IVector normalDirection;
    if (this.normalCrackVector == null) {
      normalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getInitialDirection(setOfElms,
          center, gaussPointsRadius, tensileStrengthFactor, this);
    } else {
      normalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getDirection(setOfElms, center,
          gaussPointsRadius, tensileStrengthFactor, this);
    }
    // normalDirection = new IVector(2);
    // normalDirection.setElement(0, 1.0);
    // normalDirection.setElement(1, 0.0);

    this.setCrackSystemVectors(normalDirection);

    System.out.println("CRACK NORMAL VECTOR = " + this.getNormalCrackVector());
    System.out.println("CRACK ORIENTATION VECTOR = " + this.getCrackOrientationVector());

    currentTipElement.setMyCrackFirstPoint(currentCrackTipPoint);
    currentTipElement.setMyCrackNormalVector(this.getNormalCrackVector());

    CohesiveCrackPropagation crackPropagation = (CohesiveCrackPropagation) model.getCrackPropagation();
    if (crackPropagation.verifyPhenomenonOccurrence(currentTipElement) && (!this.isOnBoundaryMesh())) {

      IPoint3d updatedCrackTipPoint = ((BoundaryElementIncrement) model.getIncrementLaw())
          .getCrackTip(currentTipElement, this.getCrackOrientationVector(), this);
      if (updatedCrackTipPoint == null) {
        // Try moving crack tip point to nearest corner node and find
        // other tip element
        if (this.isCloseToCornerNode(currentTipElement)) {
          XFEMElementNode cornerNode = this.getClosestCornerNode(currentTipElement);
          this.drawTipToNode(cornerNode, model);
          currentTipElement = this.getInteractedElements().get(lastIndex);
          updatedCrackTipPoint = ((BoundaryElementIncrement) model.getIncrementLaw()).getCrackTip(currentTipElement,
              this.getCrackOrientationVector(), this);
        }
        if (updatedCrackTipPoint == null) {
          inCircleRadius = 3.0 * Math.sqrt(currentTipElement.getMyArea());
          gaussPointsRadius = 3.0 * Math.sqrt(currentTipElement.getMyArea());
          a = "SPLITTED ELEMENTS ARE EXCLUDED";
          setOfElms = this.getSetOfElementsForCrackDirectionComputation(currentTipElement, currentCrackTipPoint,
              inCircleRadius, a);
          tensileStrengthFactor = 1.0 * ((CohesiveCrackPropagation) model.getCrackPropagation()).getTensileStrength();
          normalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getDirection(setOfElms,
              currentCrackTipPoint, gaussPointsRadius, tensileStrengthFactor, this);
          this.setCrackSystemVectors(normalDirection);
          System.out.println("NEW CRACK NORMAL VECTOR = " + this.getNormalCrackVector());
          System.out.println("NEW CRACK ORIENTATION VECTOR = " + this.getCrackOrientationVector());
          updatedCrackTipPoint = ((BoundaryElementIncrement) model.getIncrementLaw()).getCrackTip(currentTipElement,
              this.getCrackOrientationVector(), this);
        }
        if (updatedCrackTipPoint == null) {
          System.out.println(" ========= I CAN'T UPDATE MY CRACK TIP POINT - NEW TIP ELEMENT WASN'T FOUND =========");
        }
      }
      currentTipElement.setMyCrackSecondPoint(updatedCrackTipPoint);

      if (this.isOnElementEdge()) {
        if (this.getEnrichmentAreaCriterion(currentTipElement)) {
          // The area above or below crack of splitted element is
          // smallest than area inclusion criterion
          if (this.getEnrichmentLengthCriterion(currentTipElement)) {
            // the length of the cohesive crack is larger than
            // length inclusion criterion
            this.setParallelToElementEdge(true);
          } else {
            this.setOnNode(true);
          }
        }
      }

      double crackSegmentLength = updatedCrackTipPoint.distance(currentCrackTipPoint);
      if (crackSegmentLength > 0) {
        if (!((Vertice) this.getMyGeometry()).interactsWith(currentTipElement)) {
          this.setStillInTipElement(false);
        }
        this.updateEnrichment(model);
      }
    }
  }

  // @SuppressWarnings("unchecked")
  /** {@inheritDoc} */
  public void updateEnrichment(XFemModel model) {
    // TODO Auto-generated method stub

    // get the old tip element
    int k = this.getInteractedElements().size() - 1;
    XFEMElement currentTipElement = this.getInteractedElements().get(k);

    // ***********************************************************************
    // ***** Update the geo-mesh interaction ****
    // ***********************************************************************

    if (this.isStillInTipElement()) {
      currentTipElement.setStateOfElement();
      this.myCrackInterior.updateMyGeometry();
    } else {
      // The tip left old tip element !!!

      // 1. FIND ELEMENTS INTERSECT WITH THE CRACK ADVANCE

      List<XFEMElement> newSplitElems = this.defineNewTipElements();

      // 2. FIND NEW TIP-ELEMENT
      XFEMElement newTipElem = null;

      // Tip touches element edge or goes through node !!!
      if ((this.isOnElementEdge) || (this.isOnNode) || this.isParallelToElementEdge) {

        if (this.isOnElementEdge) {
          double x = this.getTipSegment().getSecondPoint().getX();
          double y = this.getTipSegment().getSecondPoint().getY();
          IPoint3d p = new IPoint3d(x, y);
          ListIterator<XFEMElement> i = newSplitElems.listIterator();
          boolean found = false;
          while ((!found) && (i.hasNext())) {
            XFEMElement e = (XFEMElement) i.next();
            if (e.isOnEdge(p)) {
              newTipElem = e;
              found = true;
            }
          }
        } else if ((this.isOnNode || this.isParallelToElementEdge) && (!this.isOnElementEdge)) {
          // Tests if new crack tip will be parallel to new element's
          // edge
          boolean foundParallelToEdge = false;
          List<XFEMElement> newTipElements = new ArrayList<XFEMElement>();
          Vertice auxCTip = this.getTip();

          IPoint3d auxCrackTip = new IPoint3d(auxCTip.getCoordinates(0), auxCTip.getCoordinates(1));

          ListIterator<XFEMElement> neighbors = newSplitElems.listIterator();
          while (neighbors.hasNext()) {
            boolean foundParallel = false;
            XFEMElement neighbor = neighbors.next();
            ListIterator<Segment> segs = neighbor.getSegmentedEdges().listIterator();
            while (segs.hasNext() && !foundParallel) {
              Segment elmEdgeSegment = segs.next();
              if (elmEdgeSegment.on(auxCrackTip)) {
                foundParallel = true; // the crack tip segment
                // is parallel to
                // element edge
                newTipElements.add(neighbor);
              }
            }
          }

          boolean foundOnPositiveOmega = false;
          ListIterator<XFEMElement> tipNeighbors = newTipElements.listIterator();
          while (tipNeighbors.hasNext() && !foundOnPositiveOmega) {
            XFEMElement tipNeighbor = tipNeighbors.next();
            double xMiddle = 0.0;
            double yMiddle = 0.0;
            ListIterator<ElementNode> nds = tipNeighbor.getIncidence().listIterator();
            while (nds.hasNext()) {
              XFEMElementNode nd = (XFEMElementNode) nds.next();
              xMiddle = xMiddle + nd.getNode().getPoint().getX();
              yMiddle = yMiddle + nd.getNode().getPoint().getY();
            }
            IPoint3d middlePoint = new IPoint3d(xMiddle / tipNeighbor.getIncidence().size(),
                yMiddle / tipNeighbor.getIncidence().size());
            double[] basePoint = new double[3];
            basePoint[0] = this.getTipSegment().getSecondPoint().getX();
            basePoint[1] = this.getTipSegment().getSecondPoint().getY();
            basePoint[2] = 0.0;
            double[] normal = new double[3];
            normal[0] = this.getNormalCrackVector().getElement(0);
            normal[1] = this.getNormalCrackVector().getElement(1);
            normal[2] = 0.0;
            int position = ((PiecewiseLinear) (this.getMyCrackInterior().getMyGeometry()))
                .getPositionComparedTo(middlePoint, basePoint, normal);
            if (position == 1) {
              foundOnPositiveOmega = true;
              newTipElem = tipNeighbor;
              foundParallelToEdge = true;
              newTipElem.setCohesiveCrackOnEdge(true);
            }
          }

          if (!foundParallelToEdge) {
            // Tests if new crack tip will be inside new element
            auxCTip = this.getTip();
            auxCrackTip = new IPoint3d(auxCTip.getCoordinates(0), auxCTip.getCoordinates(1));

            boolean foundInside = false;
            neighbors = newSplitElems.listIterator();
            while (neighbors.hasNext() && !foundInside) {
              XFEMElement neighbor = neighbors.next();
              if (auxCTip.isInside(neighbor)) {
                newTipElem = neighbor;
                foundInside = true;
              }
            }
          }
        }

        if (!currentTipElement.isCohesiveCrackOnEdge()) {
          currentTipElement.setCohesiveCrackSplited(true);
        }

        if (this.isOnElementEdge() && this.isOnNode()) {
          currentTipElement.setCohesiveCrackSplited(false);
          currentTipElement.setCohesiveCrackOnNode(true);
        }

        if (this.isOnElementEdge() && this.isParallelToElementEdge()) {
          currentTipElement.setCohesiveCrackSplited(false);
          currentTipElement.setCohesiveCrackOnEdge(true);
        }

        if (this.isOnBoundaryMesh || newTipElem == null) {
          newTipElem = currentTipElement;
          this.setOnBoundaryMesh(true);
        }
        if (newTipElem.isBoundaryElement()) {
          this.setOnBoundaryMesh(true);
        }

        // ***********************************************************************
        // ***** Update the enrichment ****
        // ***********************************************************************

        // 1. Enrich this new tip-element with the updated CrackTip
        newTipElem.isEnrichedWith(this);
        // the tip did not interact with old tip-element anymore.
        this.setInteractedElements(newTipElem);
        // ATTENTION, FIXED ENRICHMENT AREA !!!
        newTipElem.setEnrichmentForMyNodes(this, model);

        // 2. Enrich new split-element with the tip's associated
        // CrackInterior
        newTipElem.isEnrichedWith(this.getMyCrackInterior());
        this.myCrackInterior.setInteractedElements(newTipElem);

        // 3. Enrich the old tip element nodes
        XFEMElement oldTipElement = null;
        int indexOfOldTipElement = this.getInteractedElements().size() - 3;
        if (indexOfOldTipElement >= 0) {
          oldTipElement = this.getInteractedElements().get(indexOfOldTipElement);
          oldTipElement.setEnrichmentDelayedForMyNodes(this.getMyCrackInterior(), model, currentTipElement);
        }

        currentTipElement.setEnrichmentForMyNodes(this.getMyCrackInterior(), model);

        // Tests if current tip element is partitioned or not
        Map<String, List<List<IPoint3d>>> triMap = currentTipElement.partitionMySelfInGlobalCoords();
        if (triMap.isEmpty()) {
          currentTipElement.setPartitioned(false);
        } else {
          currentTipElement.setPartitioned(true);
        }

        // Set node position to current tip element nodes
        if (currentTipElement.isCohesiveCrackSplited() || currentTipElement.isPartitioned()) {
          double[] point = new double[3];
          double[] normal = new double[3];
          IPoint3d oldTip = this.getTipSegment().getFirstPoint();
          point[0] = oldTip.getX();
          point[1] = oldTip.getY();
          point[2] = oldTip.getZ();
          IVector cartNormal = currentTipElement.getMyCrackNormalVector();
          if (cartNormal == null) {
            cartNormal = this.getNormalCrackVector();
          }
          normal[0] = cartNormal.getElement(0);
          normal[1] = cartNormal.getElement(1);
          normal[2] = 0.0;
          ListIterator<ElementNode> nodes = currentTipElement.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if (node.isEnrichable()) {
              PiecewiseLinear pwl = (PiecewiseLinear) (this.getMyCrackInterior()).getMyGeometry();
              int position = pwl.getPositionComparedTo(node.getPoint(), point, normal);
              node.setPosition(position);
            }
          }
        } else if (currentTipElement.isCohesiveCrackOnEdge() && !currentTipElement.isPartitioned()) {
          ListIterator<ElementNode> nodes = currentTipElement.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if (node.isEnrichable()) {
              node.setPosition(0);
            }
          }
        }

        currentTipElement.setStateOfElement();

        // Set enriched the current tip element nodes
        if (indexOfOldTipElement >= 0) {
          oldTipElement = this.getInteractedElements().get(indexOfOldTipElement);
          ListIterator<ElementNode> nodes = oldTipElement.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if (node.isEnrichable() && !node.getIsEnriched()) {
              if (node.getAreaInclusionCriterion(this)) {
                node.isEnrichedWith(this.getMyCrackInterior(), model);
              } else {
                node.isEnrichable(false);
              }
            }
          }
        }
        ListIterator<ElementNode> nodes = currentTipElement.getIncidence().listIterator();
        while (nodes.hasNext()) {
          XFEMElementNode node = (XFEMElementNode) nodes.next();
          if (node.isEnrichable() && !node.getIsEnriched()) {
            if (node.getAreaInclusionCriterion(this)) {
              node.isEnrichedWith(this.getMyCrackInterior(), model);
            } else {
              node.isEnrichable(false);
            }
          }
        }

        currentTipElement.update();
      } else {
        // Enrich the old tip element nodes
        // currentTipElement.setEnrichmentForMyNodes(this.getMyCrackInterior(),model);
        System.out.println("ERROR: THE CRACK TIP WAS NOT FOUND");
      }
      // ***********************************************************************
      // ***** Resolve conflicts in enrichment ****
      // ***********************************************************************
    }
  }

  /**
   * Finds the new XFEMElement(s) that holds the updated crack tip. Used for
   * crack advance computation with NonLocalPrincipalStressDirection and
   * BoundaryElementIncrement class.
   * 
   * @return A List with element(s) that hold the updated crack tip.
   */
  public List<XFEMElement> defineNewTipElements() {
    // TODO Auto-generated method stub
    List<XFEMElement> newTipElements = new ArrayList<XFEMElement>();
    IPoint3d updCrackTip = new IPoint3d(this.getTip().getCoordinates(0), this.getTip().getCoordinates(1));

    XFEMElement oldTipElement = this.getInteractedElements().get(this.getInteractedElements().size() - 1);
    ListIterator<XFEMElement> oldNeighbors = oldTipElement.getMyNeighbors().listIterator();
    boolean foundInside = false;
    while (oldNeighbors.hasNext() && !foundInside) {
      XFEMElement actualNeighbor = (XFEMElement) oldNeighbors.next();
      Vertice tip = this.getTip();
      if (tip.isInside(actualNeighbor)) {
        foundInside = true;
        newTipElements.add(actualNeighbor);
      }
    }
    if (!foundInside) {
      oldNeighbors = oldTipElement.getMyNeighbors().listIterator();
      while (oldNeighbors.hasNext()) {
        XFEMElement actualNeighbor = (XFEMElement) oldNeighbors.next();
        List<IPoint3d> pts = new ArrayList<IPoint3d>();
        List<ElementNode> nodesList = actualNeighbor.getIncidence();
        ListIterator<ElementNode> nodes = nodesList.listIterator();
        while (nodes.hasNext()) {
          XFEMElementNode node = (XFEMElementNode) nodes.next();
          IPoint3d p = new IPoint3d(node.getX(), node.getY());
          pts.add(p);
        }
        boolean found = false;
        Segment s = new Segment();
        int i = 0;
        while (i < pts.size() && !found) {
          if (i < (pts.size() - 1)) {
            s.setFirstPoint((IPoint3d) pts.get(i));
            s.setSecondPoint((IPoint3d) pts.get(i + 1));
          }
          if (i == (pts.size() - 1)) {
            s.setFirstPoint((IPoint3d) pts.get(i));
            s.setSecondPoint((IPoint3d) pts.get(0));
          }
          double x = s.getSecondPoint().getX() - s.getFirstPoint().getX();
          double y = s.getSecondPoint().getY() - s.getFirstPoint().getY();
          s.setVector(new IPoint3d(x, y));

          if (s.on(updCrackTip)) {
            newTipElements.add(actualNeighbor);
            found = true;
          }
          i++;
        }
      }
    }

    return newTipElements;
  }

  /**
   * 
   * @return list
   */
  public List<XFEMElement> defineUpdatedElements() {
    return null;
  }

  /**
   * Gets the tip of this CrackTip.
   * 
   * @return The vertex associated with the tip of this CrackTip.
   */
  public Vertice getTip() {
    return (Vertice) this.getMyGeometry();
  }

  /**
   * Gets the boolean information if this crack tip is on an element edge or
   * not. If isOnElementEdge hold true, this crack tip is on element edge. If
   * isOnElementEdge hold false, this crack tip is inside an element or on a
   * node.
   * 
   * @return Returns the isOnElementEdge.
   */
  public boolean isOnElementEdge() {
    return isOnElementEdge;
  }

  /**
   * Sets the boolean information if this crack tip is on an element edge or
   * not. If isOnElementEdge hold true, this crack tip is on element edge. If
   * isOnElementEdge hold false, this crack tip is inside an element or on a
   * node.
   * 
   * @param isOnElementEdge The isOnElementEdge to set.
   */
  public void setOnElementEdge(boolean isOnElementEdge) {
    this.isOnElementEdge = isOnElementEdge;
  }

  /**
   * @return the isOnBoundaryMesh
   */
  public boolean isOnBoundaryMesh() {
    return isOnBoundaryMesh;
  }

  /**
   * @param isOnBoundaryMesh the isOnBoundaryMesh to set
   */
  public void setOnBoundaryMesh(boolean isOnBoundaryMesh) {
    this.isOnBoundaryMesh = isOnBoundaryMesh;
  }

  /**
   * @param e element
   * @return true or false
   */
  public boolean getInclusionCriterion(XFEMElement e) {
    double eps = 0.001;
    boolean inclusion = true;
    double areaSupport = 0.0; // A is the area of the support
    double areaAbove = 0.0; // the area above the CrackInterior
    double areaBelow = 0.0; // the area below the CrackInterior
    XFEMElement currentTipElm = e;
    areaSupport = e.getMyArea();
    areaAbove = currentTipElm.computeAreaAboveEnrItem(this); // area of part
    // of
    // element
    // above the
    // enrItem
    areaBelow = areaSupport - areaAbove;
    if ((areaAbove / areaSupport < eps) || (areaBelow / areaSupport < eps)) {
      double caractLength = Math.sqrt(areaSupport);
      double crackLength = this.getTipSegment().getFirstPoint().distance(this.getTipSegment().getSecondPoint());
      if (crackLength < (0.1 * caractLength)) {
        inclusion = false;
      }
    }
    return inclusion;
  }

  /**
   * @param e element
   * @return true or false
   */
  public boolean getEnrichmentAreaCriterion(XFEMElement e) {
    double eps = 0.02;
    boolean inclusion = false;
    double areaSupport = 0.0; // A is the area of the support
    double areaAbove = 0.0; // the area above the CrackInterior
    double areaBelow = 0.0; // the area below the CrackInterior
    XFEMElement currentTipElm = e;
    areaSupport = e.getMyArea();
    areaAbove = currentTipElm.computeAreaAboveEnrItem(this); // area of part
    // of
    // element
    // above the
    // enrItem
    areaBelow = areaSupport - areaAbove;
    if ((areaAbove / areaSupport < eps) || (areaBelow / areaSupport < eps)) {
      inclusion = true;
    }
    return inclusion;
  }

  /**
   * @param e element
   * @return true pr false
   */
  public boolean getEnrichmentLengthCriterion(XFEMElement e) {
    double eps = 0.3;
    boolean inclusion = false;
    double area = e.getMyArea();
    double caractLength = Math.sqrt(area);
    double crackLength = this.getTipSegment().getFirstPoint().distance(this.getTipSegment().getSecondPoint());
    if ((crackLength / caractLength) > eps) {
      inclusion = true;
    }
    return inclusion;
  }

  /**
   * Gets the unit vector oriented from last to next crack tip.
   * 
   * @return The unit vector oriented from last to next crack tip.
   */
  public IVector getCrackOrientationVector() {
    return crackOrientationVector;
  }

  /**
   * Sets the unit vector oriented from last to next crack tip.
   * 
   * @param crackOrientationVector The unit vector oriented from last to next
   *          crack tip to set.
   */
  public void setCrackOrientationVector(IVector crackOrientationVector) {
    this.crackOrientationVector = crackOrientationVector;
  }

  /**
   * Gets a list of XFEMElements that has one node at least inside the provided
   * circle.
   * 
   * @param currentTipElement The provided XFEMElement that holds the provided
   *          center of the circle
   * @param center The center of the circle
   * @param radius The radius of the circle
   * @return A list of XFEMElements that has one node at least inside the
   *         provided circle.
   */
  public List<XFEMElement> getInCircleElms(XFEMElement currentTipElement, IPoint3d center, double radius) {
    List<XFEMElement> inCircleElms = new ArrayList<XFEMElement>();
    inCircleElms.add(currentTipElement);
    List<XFEMElement> borderElms = new ArrayList<XFEMElement>();
    borderElms.add(currentTipElement);
    List<XFEMElement> borderInCircleElms = new ArrayList<XFEMElement>();
    borderInCircleElms.add(currentTipElement);
    while (!borderInCircleElms.isEmpty()) {
      borderInCircleElms.clear();
      List<XFEMElement> newBorderElms = new ArrayList<XFEMElement>();
      ListIterator<XFEMElement> borderElmsIt = borderElms.listIterator();
      while (borderElmsIt.hasNext()) {
        XFEMElement borderElm = borderElmsIt.next();
        ListIterator<XFEMElement> neighbors = borderElm.getMyNeighbors().listIterator();
        while (neighbors.hasNext()) {
          XFEMElement neighbor = neighbors.next();
          if (!newBorderElms.contains(neighbor) && !borderElms.contains(neighbor) && !inCircleElms.contains(neighbor)) {
            newBorderElms.add(neighbor);
          }
        }
      }
      ListIterator<XFEMElement> newBorderElmsIt = newBorderElms.listIterator();
      while (newBorderElmsIt.hasNext()) {
        XFEMElement newBorderElm = newBorderElmsIt.next();
        if (!borderInCircleElms.contains(newBorderElm) && newBorderElm.hasNodeInsideCircle(center, radius)) {
          borderInCircleElms.add(newBorderElm);
        }
      }
      if (!borderInCircleElms.isEmpty()) {
        inCircleElms.addAll(borderInCircleElms);
      }
      borderElms.clear();
      borderElms.addAll(newBorderElms);
    }
    return inCircleElms;
  }

  /**
   * Gets the corner XFEMElementNode that belongs to provided XFEMElement e and
   * is closest to this crack tip.
   * 
   * @param e The provided XFEMElement.
   * @return The corner XFEMElementNode that belongs to provided XFEMElement e
   *         and is closest to this crack tip.
   */
  public XFEMElementNode getClosestCornerNode(XFEMElement e) {
    IPoint3d currentCrackTipPoint = null;
    if (this.getInteractedElements().size() == 1) {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getFirstPoint().getX(),
          this.getTipSegment().getFirstPoint().getY());
    } else {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getSecondPoint().getX(),
          this.getTipSegment().getSecondPoint().getY());
    }
    IPoint3d tipPoint = currentCrackTipPoint;

    XFEMElementNode pickedCornerNode = null;
    XFEMElementNode cornerNode = null;

    List<XFEMElementNode> cornerEdgeNodes = new ArrayList<XFEMElementNode>();

    ListIterator<XFEMElementNode> cornerNodes = e.getMyCorners().listIterator();
    while (cornerNodes.hasNext()) {
      cornerNode = cornerNodes.next();
      boolean found = false;
      ListIterator<XFEMElementNode> tipEdgeNodes = e.getTipEdgeIncidence(this).listIterator();
      while (tipEdgeNodes.hasNext() && !found) {
        XFEMElementNode tipEdgeNode = tipEdgeNodes.next();
        if (cornerNode.getNode().getLabel().equals(tipEdgeNode.getLabel())) {
          cornerEdgeNodes.add(tipEdgeNode);
          found = true;
        }
      }
    }
    double edgeLength = 0.0;
    if (cornerEdgeNodes.size() > 1) {
      IPoint3d cornerPoint1 = cornerEdgeNodes.get(0).getNode().getPoint();
      IPoint3d cornerPoint2 = cornerEdgeNodes.get(1).getNode().getPoint();
      edgeLength = cornerPoint1.distance(cornerPoint2);
      double segLength1 = tipPoint.distance(cornerPoint1);
      double segLength2 = tipPoint.distance(cornerPoint2);
      double tolerance = 0.5;
      if (segLength1 / edgeLength <= tolerance) {
        pickedCornerNode = cornerEdgeNodes.get(0);
      } else if (segLength2 / edgeLength < tolerance) {
        pickedCornerNode = cornerEdgeNodes.get(1);
      }
    } else if (cornerEdgeNodes.size() == 1) {
      pickedCornerNode = cornerEdgeNodes.get(0);
      edgeLength = Math.sqrt(e.getMyArea());
    }

    return pickedCornerNode;
  }

  /**
   * Returns true when this crack tip is close to any corner Node that belongs
   * to provided XFEMElement e.
   * 
   * @param e The provided XFEMElement.
   * @return True when this crack tip is close to any corner Node that belongs
   *         to provided XFEMElement e.
   */
  public boolean isCloseToCornerNode(XFEMElement e) {
    IPoint3d currentCrackTipPoint = null;
    if (this.getInteractedElements().size() == 1) {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getFirstPoint().getX(),
          this.getTipSegment().getFirstPoint().getY());
    } else {
      currentCrackTipPoint = new IPoint3d(this.getTipSegment().getSecondPoint().getX(),
          this.getTipSegment().getSecondPoint().getY());
    }
    IPoint3d tipPoint = currentCrackTipPoint;

    XFEMElementNode pickedCornerNode = null;
    XFEMElementNode cornerNode = null;

    List<XFEMElementNode> cornerEdgeNodes = new ArrayList<XFEMElementNode>();

    ListIterator<XFEMElementNode> cornerNodes = e.getMyCorners().listIterator();
    while (cornerNodes.hasNext()) {
      cornerNode = cornerNodes.next();
      boolean found = false;
      ListIterator<XFEMElementNode> tipEdgeNodes = e.getTipEdgeIncidence(this).listIterator();
      while (tipEdgeNodes.hasNext() && !found) {
        XFEMElementNode tipEdgeNode = tipEdgeNodes.next();
        if (cornerNode.getNode().getLabel().equals(tipEdgeNode.getLabel())) {
          cornerEdgeNodes.add(tipEdgeNode);
          found = true;
        }
      }
    }
    double edgeLength = 0.0;
    if (cornerEdgeNodes.size() > 1) {
      IPoint3d cornerPoint1 = cornerEdgeNodes.get(0).getNode().getPoint();
      IPoint3d cornerPoint2 = cornerEdgeNodes.get(1).getNode().getPoint();
      edgeLength = cornerPoint1.distance(cornerPoint2);
      double segLength1 = tipPoint.distance(cornerPoint1);
      double segLength2 = tipPoint.distance(cornerPoint2);
      double tolerance = 0.1;
      if (segLength1 / edgeLength <= tolerance) {
        pickedCornerNode = cornerEdgeNodes.get(0);
      } else if (segLength2 / edgeLength < tolerance) {
        pickedCornerNode = cornerEdgeNodes.get(1);
      }
    } else if (cornerEdgeNodes.size() == 1) {
      pickedCornerNode = cornerEdgeNodes.get(0);
      edgeLength = Math.sqrt(e.getMyArea());
    }
    if (pickedCornerNode == null) {
      System.out.println("ERRO NO METODO isCloseToCornerNode(XFEMElement e) na classe CrackTip");
    }

    boolean check = false;
    if (pickedCornerNode.getNode().getPoint().distance(tipPoint) / edgeLength <= 0.10) {
      check = true;
    } else {
      check = false;
    }

    return check;
  }

  /**
   * @param cornerNode cornerNode
   * @param model model
   */
  private void drawTipToNode(XFEMElementNode cornerNode, XFemModel model) {
    int lastIndex = this.getInteractedElements().size() - 1;
    XFEMElement currentTipElement = this.getInteractedElements().get(lastIndex);
    XFEMElement newTipElement = null;
    double x0 = this.getCrackOrientationVector().getElement(0);
    double y0 = this.getCrackOrientationVector().getElement(1);
    double d = 0.1 * Math.sqrt(currentTipElement.getMyArea());
    double x1 = x0 * d;
    double y1 = y0 * d;
    double x = cornerNode.getNode().getPoint().getX() + x1;
    double y = cornerNode.getNode().getPoint().getY() + y1;
    IPoint3d newCrackTip = new IPoint3d(x, y);
    this.setInsideElement(false);
    this.setOnElementEdge(false);
    this.setParallelToElementEdge(false);
    this.setOnNode(true);

    Vertice updatedTip = (Vertice) this.getMyGeometry();
    Vertice updTip = new Vertice();
    updTip.setCoordinates(newCrackTip.getX(), newCrackTip.getY());
    updTip.setLabel(updatedTip.getLabel());
    updTip.setMyGeoDescription(updatedTip.getMyGeoDescription());
    updTip.setMyParent(updatedTip.getMyParent());
    this.setMyGeometry(updTip);

    boolean foundNewTipElement = false;
    ListIterator<XFEMElement> neighbors = cornerNode.getElementsThatIbelongTo().listIterator();
    while (neighbors.hasNext() && !foundNewTipElement) {
      XFEMElement neighbor = neighbors.next();
      if (updTip.isInside(neighbor) || updTip.isOnEdge(neighbor)) {
        newTipElement = neighbor;
        foundNewTipElement = true;
      }
    }

    Segment sg = new Segment(this.getTipSegment().getFirstPoint(), cornerNode.getNode().getPoint());
    this.setTipSegment(sg);
    int lastIndexOfSegList = this.getTip().getMyParent().getSegmentList().size() - 1;
    this.getTip().getMyParent().getSegmentList().remove(lastIndexOfSegList);
    this.getMyCrackInterior().updateMyGeometry();

    if (newTipElement != null) {
      // the tip did not interact with old tip-element anymore.
      currentTipElement.getEnrichmentItemList().remove(this);
      currentTipElement.getEnrichmentItemList().remove(this.getMyCrackInterior());
      this.getInteractedElements().remove(currentTipElement);
      this.setInteractedElements(newTipElement);
      this.myCrackInterior.getInteractedElements().remove(currentTipElement);
      this.myCrackInterior.setInteractedElements(newTipElement);
      System.out.println();
      System.out.println(" ========= CRACK TIP WAS DRAWN TO NODE " + cornerNode.getNode().getLabel());
      System.out.println(" ========= THE DISCARDED ELEMENT WAS " + currentTipElement.getLabel());
      currentTipElement = newTipElement;
      currentTipElement.setMyCrackFirstPoint(cornerNode.getNode().getPoint());
      currentTipElement.setMyCrackNormalVector(this.getNormalCrackVector());
      currentTipElement.isEnrichedWith(this);
      currentTipElement.isEnrichedWith(this.getMyCrackInterior());
      currentTipElement.setEnrichmentForMyNodes(this, model);
      System.out.println(" ========= THE NEW TIP ELEMENT IS " + newTipElement.getLabel());
      System.out.println();
    }
  }

  /**
   * @param normalDirection direction
   */
  private void setCrackSystemVectors(IVector normalDirection) {
    double norm1 = Math
        .sqrt(Math.pow(normalDirection.getElement(0), 2.0) + Math.pow(normalDirection.getElement(1), 2.0));
    double xNorm1 = normalDirection.getElement(0) / norm1;
    double yNorm1 = normalDirection.getElement(1) / norm1;
    IVector normalDirectionNorm = new IVector(3);
    normalDirectionNorm.setElement(0, xNorm1);
    normalDirectionNorm.setElement(1, yNorm1);
    normalDirectionNorm.setElement(2, 0.0);

    this.setNormalCrackVector(normalDirectionNorm);

    IVector tgDirection1Norm = new IVector(3);
    tgDirection1Norm.setElement(0, this.getNormalCrackVector().getElement(1));
    tgDirection1Norm.setElement(1, -1.0 * this.getNormalCrackVector().getElement(0));
    tgDirection1Norm.setElement(2, 0.0);

    Segment oldTipSegment = this.getTipSegment();
    IPoint3d oldTgVector = oldTipSegment.getVector();
    IVector oldTangentVector = new IVector(3);
    oldTangentVector.setElement(0, oldTgVector.getX());
    oldTangentVector.setElement(1, oldTgVector.getY());
    oldTangentVector.setElement(2, 0.0);
    double dotProduct = oldTangentVector.dot(tgDirection1Norm);
    if (dotProduct < 0) {
      double auxX = tgDirection1Norm.getElement(0);
      double auxY = tgDirection1Norm.getElement(1);
      tgDirection1Norm.setElement(0, -auxX);
      tgDirection1Norm.setElement(1, -auxY);
      this.setCrackOrientationVector(tgDirection1Norm);
    } else {
      this.setCrackOrientationVector(tgDirection1Norm);
    }
  }

  /**
   * @param currentTipElement currentTipElement
   * @param center center
   * @param radius radius
   * @param a a
   * @return list
   */
  private List<XFEMElement> getSetOfElementsForCrackDirectionComputation(XFEMElement currentTipElement, IPoint3d center,
      double radius, String a) {
    List<XFEMElement> setOfElms = null;
    List<XFEMElement> inCircleElms = null;
    if (a.equals("TIP ELEMENT")) {
      if (this.getInteractedElements().size() > 1 && this.isCloseToCornerNode(currentTipElement)) {
        XFEMElementNode pickedCornerNode = this.getClosestCornerNode(currentTipElement);
        inCircleElms = pickedCornerNode.getElementsThatIbelongTo();
        List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
        while (inCircleElmsIterator.hasNext()) {
          XFEMElement elm = inCircleElmsIterator.next();
          if (!elm.isEnriched()) {
            inCircleElmsNotEnriched.add(elm);
          }
        }
        inCircleElms = inCircleElmsNotEnriched;
      } else {
        inCircleElms = new ArrayList<XFEMElement>();
        inCircleElms.add(currentTipElement);
      }
      setOfElms = inCircleElms;
    } else if (a.equals("ENRICHED ELEMENTS ARE EXCLUDED")) {
      inCircleElms = this.getInCircleElms(currentTipElement, center, radius);
      List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
      ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
      while (inCircleElmsIterator.hasNext()) {
        XFEMElement elm = inCircleElmsIterator.next();
        if (!elm.isEnriched()) {
          inCircleElmsNotEnriched.add(elm);
        }
      }
      setOfElms = inCircleElmsNotEnriched;
    } else if (a.equals("SPLITTED ELEMENTS ARE EXCLUDED")) {
      inCircleElms = this.getInCircleElms(currentTipElement, center, radius);
      List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
      ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
      while (inCircleElmsIterator.hasNext()) {
        XFEMElement elm = inCircleElmsIterator.next();
        if (!elm.isCohesiveCrackSplited()) {
          inCircleElmsNotEnriched.add(elm);
        }
      }
      setOfElms = inCircleElmsNotEnriched;
    } else if (a.equals("AHEAD TIP ELEMENTS")) {
      IVector crackOrientationVector = this.getCrackOrientationVector();
      if (crackOrientationVector != null) {
        IPoint3d tgDirection = new IPoint3d(crackOrientationVector.getElement(0), crackOrientationVector.getElement(1));
        double a0 = tgDirection.getX();
        double b0 = tgDirection.getY();
        double x0 = center.getX();
        double y0 = center.getY();
        double radius1 = 1.5 * Math.sqrt(currentTipElement.getMyArea());
        double x1 = x0 + a0 * radius1;
        double y1 = y0 + b0 * radius1;
        IPoint3d center1 = new IPoint3d(x1, y1);
        inCircleElms = this.getInCircleElms(currentTipElement, center1, radius1);
        List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
        while (inCircleElmsIterator.hasNext()) {
          XFEMElement elm = inCircleElmsIterator.next();
          if (!elm.isCohesiveCrackSplited() && !elm.isEnriched()) {
            inCircleElmsNotEnriched.add(elm);
          }
        }
        setOfElms = inCircleElmsNotEnriched;
      } else {
        setOfElms = currentTipElement.getMyNeighbors();
        setOfElms.add(currentTipElement);
      }
    } else if (a.equals("AHEAD TIP ELEMENT")) {
      IVector crackOrientationVector = this.getCrackOrientationVector();
      if (crackOrientationVector != null) {
        IPoint3d tgDirection = new IPoint3d(crackOrientationVector.getElement(0), crackOrientationVector.getElement(1));
        double a0 = tgDirection.getX();
        double b0 = tgDirection.getY();
        double x0 = center.getX();
        double y0 = center.getY();
        double radius1 = 1.5 * Math.sqrt(currentTipElement.getMyArea());
        double x1 = x0 + a0 * radius1;
        double y1 = y0 + b0 * radius1;
        IPoint3d center1 = new IPoint3d(x1, y1);
        inCircleElms = this.getInCircleElms(currentTipElement, center1, radius1);
        List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
        while (inCircleElmsIterator.hasNext()) {
          XFEMElement elm = inCircleElmsIterator.next();
          if (!elm.isCohesiveCrackSplited() && !elm.isEnriched()) {
            inCircleElmsNotEnriched.add(elm);
          }
        }
        setOfElms = new ArrayList<XFEMElement>();
        Vertice vertex = new Vertice();
        vertex.setCoordinates(center1.getX(), center1.getY());
        ListIterator<XFEMElement> inCircleElmsNotEnrichedIterator = inCircleElmsNotEnriched.listIterator();
        while (inCircleElmsNotEnrichedIterator.hasNext()) {
          XFEMElement elm = inCircleElmsNotEnrichedIterator.next();
          if (vertex.isInside(elm) || vertex.isOnEdge(elm)) {
            setOfElms.add(elm);
          }
        }
        if (setOfElms.isEmpty()) {
          setOfElms.add(currentTipElement);
        }
      } else {
        setOfElms = currentTipElement.getMyNeighbors();
        setOfElms.add(currentTipElement);
      }
    } else if (a.equals("IN CIRCLE ELEMENTS")) {
      inCircleElms = this.getInCircleElms(currentTipElement, center, radius);
      setOfElms = inCircleElms;
    }

    return setOfElms;
  }

}
