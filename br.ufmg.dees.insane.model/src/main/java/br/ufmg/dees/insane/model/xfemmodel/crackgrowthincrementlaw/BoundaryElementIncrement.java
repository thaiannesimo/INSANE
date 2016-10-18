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

package br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw;

import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.NonLocalPrincipalStressDirection;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.Vertice;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.xfem.Line;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class BoundaryElementIncrement extends CrackGrowthIncrementLaw {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public BoundaryElementIncrement() {
    // TODO Auto-generated constructor stub
  }

  @Override
  public double computeIncrementLength() {
    // TODO Auto-generated method stub
    return 0;
  }

  /**
   * Gets the increment lenght of the crack that cross the provided XFEMElement
   * tipElement in provided direction crackDirection.
   * 
   * @param tipElement The element that contains the crack tip.
   * @param crackDirection direction The crack direction.
   * @return The increment lenght of the crack that cross the provided
   *         XFEMElement tipElement in provided direction crackDirection.
   */
  public double getIncrement(XfemElement tipElement, IVector crackDirection) {
    double xOrigin = 0.0;
    double yOrigin = 0.0;
    ListIterator<EnrichmentItem> enrItems = tipElement.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem instanceof CrackTip) {
        CrackTip cTip = (CrackTip) enrItem;
        xOrigin = cTip.getTip().getCoordinates(0);
        yOrigin = cTip.getTip().getCoordinates(1);
      }
      if (enrItem instanceof CrackInterior) {
        CrackInterior cInterior = (CrackInterior) enrItem;
        int i = cInterior.getMyTips().size();
        xOrigin = cInterior.getMyTips().get(i - 1).getTip().getCoordinates(0);
        yOrigin = cInterior.getMyTips().get(i - 1).getTip().getCoordinates(1);
      }
    }
    IPoint3d origin = new IPoint3d(xOrigin, yOrigin);
    IPoint3d vector = new IPoint3d(crackDirection.getElement(0), crackDirection.getElement(1));
    Line crackLine = new Line(origin, vector);

    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    List<ElementNode> nodesList = tipElement.getIncidence();
    ListIterator<ElementNode> nodes = nodesList.listIterator();
    while (nodes.hasNext()) {
      XfemElementNode node = (XfemElementNode) nodes.next();
      IPoint3d p = new IPoint3d(node.getX(), node.getY());
      pts.add(p);
    }

    IPoint3d intersection = new IPoint3d();
    boolean found = false;
    Segment s = new Segment();
    int i = 0;
    while ((i < pts.size()) && (!found)) {
      if (i < (pts.size() - 1)) {
        s.setFirstPoint((IPoint3d) pts.get(i));
        s.setSecondPoint((IPoint3d) pts.get(i + 1));
      }
      if (i == (pts.size() - 1)) {
        s.setFirstPoint((IPoint3d) pts.get(i));
        s.setSecondPoint((IPoint3d) pts.get(0));
      }
      if (crackLine.intersects(s)) {
        found = true;
        intersection = crackLine.intersection(s);
      }
      i++;
    }

    return origin.distance(intersection);
  }

  /**
   * Gets the updated crack tip point computed from actual crack that exists in
   * the provided XFEMElement tipElement. The new crack tip point is computed in
   * provided direction crackDirection.
   * 
   * @param tipElement The element that contains the actual crack tip.
   * @param crackDirection direction The crack direction for new crack position.
   * @param cTip The actual crack tip.
   * @return The new position (point) of the crack tip that cross the provided
   *         XFEMElement tipElement in provided direction crackDirection.
   */
  public IPoint3d getCrackTip(XfemElement tipElement, IVector crackDirection, CrackTip cTip) {

    IPoint3d newCrackTip = null;

    IPoint3d currentCrackTipPoint = null;
    if (cTip.getInteractedElements().size() == 1) {
      currentCrackTipPoint = new IPoint3d(cTip.getTipSegment().getFirstPoint().getX(),
          cTip.getTipSegment().getFirstPoint().getY());
    } else {
      currentCrackTipPoint = new IPoint3d(cTip.getTipSegment().getSecondPoint().getX(),
          cTip.getTipSegment().getSecondPoint().getY());
    }
    double xOrigin = cTip.getTipSegment().getSecondPoint().getX();
    double yOrigin = cTip.getTipSegment().getSecondPoint().getY();
    IPoint3d actualTip = new IPoint3d(xOrigin, yOrigin);

    double xOldTip = cTip.getTipSegment().getFirstPoint().getX();
    double yOldTip = cTip.getTipSegment().getFirstPoint().getY();
    IPoint3d oldTip = new IPoint3d(xOldTip, yOldTip);

    IPoint3d origin = new IPoint3d(xOrigin, yOrigin);
    IPoint3d vector = new IPoint3d(crackDirection.getElement(0), crackDirection.getElement(1));
    Line crackLine = new Line(origin, vector);

    // Updates the crack tip geometry if tipElement has cohesive crack on
    // its edge
    if (tipElement.isCohesiveCrackOnEdge()) {
      // Tests if crack tip segment is parallel to element edge
      boolean crackTipIsParallelToElementEdge = false;
      IPoint3d auxTip = new IPoint3d(cTip.getTip().getCoordinates(0), cTip.getTip().getCoordinates(1));
      ListIterator<Segment> segs = tipElement.getSegmentedEdgesCorners().listIterator();
      while (segs.hasNext() && !crackTipIsParallelToElementEdge) {
        Segment elmEdgeSegment = segs.next();
        IPoint3d p0 = elmEdgeSegment.getFirstPoint();
        IPoint3d p1 = elmEdgeSegment.getSecondPoint();
        if (elmEdgeSegment.on(auxTip) || elmEdgeSegment.isAligned(auxTip, p0, p1)) {
          crackTipIsParallelToElementEdge = true; // The crack tip
          // segment is
          // parallel to
          // element edge
        }
      }
      if (crackTipIsParallelToElementEdge) {
        boolean found = false;
        segs = tipElement.getSegmentedEdgesCorners().listIterator();
        while (segs.hasNext() && !found) {
          Segment elmEdgeSegment = segs.next();
          IPoint3d p0 = elmEdgeSegment.getFirstPoint();
          IPoint3d p1 = elmEdgeSegment.getSecondPoint();
          if (elmEdgeSegment.on(auxTip) || elmEdgeSegment.isAligned(auxTip, p0, p1)) {
            found = true; // the crack tip segment is parallel to
            // element edge

            double tx = crackDirection.getElement(0);
            double ty = crackDirection.getElement(1);

            double v1x = p0.getX() - auxTip.getX();
            double v1y = p0.getY() - auxTip.getY();

            double v2x = p1.getX() - auxTip.getX();
            double v2y = p1.getY() - auxTip.getY();

            double dotProduct1 = tx * v1x + ty * v1y;
            double dotProduct2 = tx * v2x + ty * v2y;

            if (dotProduct1 > 0) {
              newCrackTip = p0;
            } else if (dotProduct2 > 0) {
              newCrackTip = p1;
            }
            cTip.setOnNode(true);
            cTip.setInsideElement(false);
            cTip.setOnElementEdge(false);
            cTip.setParallelToElementEdge(true);

            double x0 = crackDirection.getElement(0);
            double y0 = crackDirection.getElement(1);
            double d = 0.2 * Math.sqrt(tipElement.getMyArea());
            double x1 = x0 * d;
            double y1 = y0 * d;
            double x = newCrackTip.getX() + x1;
            double y = newCrackTip.getY() + y1;
            IPoint3d auxCrackTip = new IPoint3d(x, y);

            Vertice updatedTip = (Vertice) cTip.getMyGeometry();
            Vertice updTip = new Vertice();
            updTip.setCoordinates(auxCrackTip.getX(), auxCrackTip.getY());
            updTip.setLabel(updatedTip.getLabel());
            updTip.setMyGeoDescription(updatedTip.getMyGeoDescription());
            updTip.setMyParent(updatedTip.getMyParent());
            cTip.setMyGeometry(updTip);
            Segment segm = new Segment(currentCrackTipPoint, newCrackTip);
            cTip.setTipSegment(segm);
            cTip.getMyCrackInterior().updateMyGeometry();
          }
        }
      }
    } else {
      // Tests if crack tip intersects element edge or is on node
      Vertice auxTip1 = cTip.getTip();
      List<IPoint3d> pts = new ArrayList<IPoint3d>();
      List<ElementNode> nodesList = tipElement.getIncidence();
      ListIterator<ElementNode> nodes = nodesList.listIterator();
      while (nodes.hasNext()) {
        XfemElementNode node = (XfemElementNode) nodes.next();
        IPoint3d p = new IPoint3d(node.getX(), node.getY());
        pts.add(p);
      }
      List<IPoint3d> intersections1 = new ArrayList<IPoint3d>();
      Segment s = new Segment();
      int i = 0;
      while (i < pts.size()) {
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

        if (crackLine.intersects(s)) {
          IPoint3d intersect = new IPoint3d();
          intersect = crackLine.intersection(s);
          intersections1.add(intersect);
        }
        i++;
      }

      double tolerance = 1.0e-6;
      List<IPoint3d> intersections2 = new ArrayList<IPoint3d>();
      Segment s1 = new Segment(actualTip, oldTip);
      Segment s2 = null;
      ListIterator<IPoint3d> intersects = intersections1.listIterator();
      while (intersects.hasNext()) {
        IPoint3d intersecPoint = (IPoint3d) intersects.next();
        s2 = new Segment(actualTip, intersecPoint);
        double dotProduct = s2.getVector().getX() * s1.getVector().getX()
            + s2.getVector().getY() * s1.getVector().getY();
        if (dotProduct < (-1.0 * tolerance)) {
          intersections2.add(intersecPoint);
        }
      }
      if (intersections2.size() >= 1 || auxTip1.isInside(tipElement)) {
        // The crack tip intersects element edge or is on node
        ListIterator<IPoint3d> intersects2 = intersections2.listIterator();
        boolean found = false;
        while (intersects2.hasNext() && !found) {
          IPoint3d intersecPoint2 = (IPoint3d) intersects2.next();
          Vertice v = new Vertice();
          v.setCoordinates(intersecPoint2.getX(), intersecPoint2.getY());
          nodes = nodesList.listIterator();
          while (nodes.hasNext()) {
            XfemElementNode node = (XfemElementNode) nodes.next();
            if (v.isOn(node) && !found) {
              double x0 = crackDirection.getElement(0);
              double y0 = crackDirection.getElement(1);
              double d = 0.2 * Math.sqrt(tipElement.getMyArea());
              double x1 = x0 * d;
              double y1 = y0 * d;
              double x = intersecPoint2.getX() + x1;
              double y = intersecPoint2.getY() + y1;
              newCrackTip = new IPoint3d(x, y);
              cTip.setInsideElement(false);
              cTip.setParallelToElementEdge(false);
              cTip.setOnElementEdge(false);
              cTip.setOnNode(true);
              found = true;

              Vertice updatedTip = (Vertice) cTip.getMyGeometry();
              Vertice updTip = new Vertice();
              updTip.setCoordinates(newCrackTip.getX(), newCrackTip.getY());
              updTip.setLabel(updatedTip.getLabel());
              updTip.setMyGeoDescription(updatedTip.getMyGeoDescription());
              updTip.setMyParent(updatedTip.getMyParent());
              cTip.setMyGeometry(updTip);
              Segment sg = new Segment(currentCrackTipPoint, new IPoint3d(node.getX(), node.getY()));
              cTip.setTipSegment(sg);
              cTip.getMyCrackInterior().updateMyGeometry();
            }
          }
        }
        if (intersections2.size() == 1 && !found) {
          newCrackTip = intersections2.get(0);
          cTip.setInsideElement(false);
          cTip.setParallelToElementEdge(false);
          cTip.setOnNode(false);
          cTip.setOnElementEdge(true);

          Vertice updatedTip = (Vertice) cTip.getMyGeometry();
          Vertice updTip = new Vertice();
          updTip.setCoordinates(newCrackTip.getX(), newCrackTip.getY());
          updTip.setLabel(updatedTip.getLabel());
          updTip.setMyGeoDescription(updatedTip.getMyGeoDescription());
          updTip.setMyParent(updatedTip.getMyParent());
          cTip.setMyGeometry(updTip);
          Segment segm = new Segment(currentCrackTipPoint, newCrackTip);
          cTip.setTipSegment(segm);
          cTip.getMyCrackInterior().updateMyGeometry();
        }
      }
    }
    return newCrackTip;
  }

  /**
   * @param tipElement tipElement
   * @param crackDirection crackDirection
   * @param cTip cTip
   * @param model model
   * @return point
   * @throws Exception e
   */
  public IPoint3d getCrackTipFromNode(XfemElement tipElement, IVector crackDirection, CrackTip cTip, XFemModel model)
      throws Exception {
    IPoint3d newCrackTip = null;
    IPoint3d currentCrackTipPoint = null;
    if (cTip.getInteractedElements().size() == 1) {
      currentCrackTipPoint = new IPoint3d(cTip.getTipSegment().getFirstPoint().getX(),
          cTip.getTipSegment().getFirstPoint().getY());
    } else {
      currentCrackTipPoint = new IPoint3d(cTip.getTipSegment().getSecondPoint().getX(),
          cTip.getTipSegment().getSecondPoint().getY());
    }
    // Finds the edge that crack tip belongs to
    List<XfemElementNode> tipEdgeNodes = tipElement.getTipEdgeIncidence(cTip);
    XfemElementNode cornerNode1 = tipEdgeNodes.get(0);
    XfemElementNode cornerNode2 = tipEdgeNodes.get(tipEdgeNodes.size() - 1);
    XfemElementNode pickedNode = null;

    // Finds the corner node that best fits with crack advance
    double xVec1 = cornerNode1.getNode().getX() - currentCrackTipPoint.getX();
    double yVec1 = cornerNode1.getNode().getY() - currentCrackTipPoint.getY();

    double xVec2 = cornerNode2.getNode().getX() - currentCrackTipPoint.getX();
    double yVec2 = cornerNode2.getNode().getY() - currentCrackTipPoint.getY();

    double dotProduct1 = (crackDirection.getElement(0) * xVec1) + (crackDirection.getElement(1) * yVec1);
    double dotProduct2 = (crackDirection.getElement(0) * xVec2) + (crackDirection.getElement(1) * yVec2);

    if (dotProduct1 >= 0) {
      pickedNode = cornerNode1;
    } else if (dotProduct2 > 0) {
      pickedNode = cornerNode2;
    }
    newCrackTip = pickedNode.getNode().getPoint();

    // Updates the crack tip
    cTip.setOnNode(true);
    cTip.setInsideElement(false);
    cTip.setOnElementEdge(false);
    cTip.setParallelToElementEdge(false);

    double radius = Math.sqrt(tipElement.getMyArea());
    List<XfemElement> elements = pickedNode.getElementsThatIbelongTo();
    double tensileStrengthFactor = ((CohesiveCrackPropagation) model.getCrackPropagation()).getTensileStrength();
    IVector newNormalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getDirection(elements,
        currentCrackTipPoint, radius, tensileStrengthFactor, cTip);
    double newNorm1 = Math
        .sqrt(Math.pow(newNormalDirection.getElement(0), 2.0) + Math.pow(newNormalDirection.getElement(1), 2.0));
    double newXNorm1 = newNormalDirection.getElement(0) / newNorm1;
    double newYNorm1 = newNormalDirection.getElement(1) / newNorm1;
    IVector newNormalDirectionNorm = new IVector(3);
    newNormalDirectionNorm.setElement(0, newXNorm1);
    newNormalDirectionNorm.setElement(1, newYNorm1);
    newNormalDirectionNorm.setElement(2, 0.0);
    IVector newTangentDirectionNorm = new IVector(3);
    newTangentDirectionNorm.setElement(0, newNormalDirectionNorm.getElement(1));
    newTangentDirectionNorm.setElement(1, -newNormalDirectionNorm.getElement(0));
    newTangentDirectionNorm.setElement(2, 0.0);

    Segment newOldTipSegment = cTip.getTipSegment();
    IPoint3d newOldTgVector = newOldTipSegment.getVector();
    IVector newOldTangentVector = new IVector(3);
    newOldTangentVector.setElement(0, newOldTgVector.getX());
    newOldTangentVector.setElement(1, newOldTgVector.getY());
    newOldTangentVector.setElement(2, 0.0);
    double newDotProduct = newOldTangentVector.dot(newTangentDirectionNorm);
    if (newDotProduct < 0) {
      double auxX = newTangentDirectionNorm.getElement(0);
      double auxY = newTangentDirectionNorm.getElement(1);
      newTangentDirectionNorm.setElement(0, -auxX);
      newTangentDirectionNorm.setElement(1, -auxY);
    }

    double x0 = newTangentDirectionNorm.getElement(0);
    double y0 = newTangentDirectionNorm.getElement(1);
    double d = 0.2 * Math.sqrt(tipElement.getMyArea());
    double x1 = x0 * d;
    double y1 = y0 * d;
    double x = newCrackTip.getX() + x1;
    double y = newCrackTip.getY() + y1;
    IPoint3d auxCrackTip = new IPoint3d(x, y);

    Vertice updatedTip = (Vertice) cTip.getMyGeometry();
    Vertice updTip = new Vertice();
    updTip.setCoordinates(auxCrackTip.getX(), auxCrackTip.getY());
    updTip.setLabel(updatedTip.getLabel());
    updTip.setMyGeoDescription(updatedTip.getMyGeoDescription());
    updTip.setMyParent(updatedTip.getMyParent());
    cTip.setMyGeometry(updTip);
    Segment segm = new Segment(currentCrackTipPoint, newCrackTip);
    cTip.setTipSegment(segm);
    cTip.getMyCrackInterior().updateMyGeometry();

    return newCrackTip;
  }

}
