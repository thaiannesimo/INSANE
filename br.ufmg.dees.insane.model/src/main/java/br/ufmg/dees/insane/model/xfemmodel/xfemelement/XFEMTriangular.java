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

package br.ufmg.dees.insane.model.xfemmodel.xfemelement;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.XFEMPrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.util.extrapolation.TriangularLagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.xfem.Partitioning2D;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * @author Kelson Wolff
 * 
 */
public abstract class XFEMTriangular extends XFEMElement {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public XFEMTriangular() {
    super();
    // TODO Auto-generated constructor stub
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * initDegenerations()
   */
  @Override
  public void initDegenerations() {
    int k = 1;
    IntegrationPoint ip = new AreaGaussPoint();
    for (int i = 0; i < (this.getIntegrationOrder()[0]); i++) {
      Representation representation = new Representation();
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getCoord(this.getIntegrationOrder()[0] - 1, (3 * i)));
      nc.setCsi2(ip.getCoord(this.getIntegrationOrder()[0] - 1, (3 * i + 1)));
      representation.setNaturalcoords(nc);
      representation.setWeight(ip.getWeight(this.getIntegrationOrder()[0] - 1, i));
      representation.setAnalysisModel(this.getAnalysisModel());
      representation.setCm(this.getConstitutiveModel());
      ((Degeneration) this.getDegenerations().get(k - 1)).setRepresentation(representation);
      ((Degeneration) this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
      k++;
    }
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * getElmCoefficient()
   */
  @Override
  /**
   * Return the element integrationCoefficient
   * 
   * @return The thickness * 1/2 of this triangular parametric element.
   */
  public double getElmCoefficient() {
    return 0.5;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * addDegeneration
   * (br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
   */
  @Override
  public void addDegeneration(Degeneration dg) {
    if (dg instanceof XFEMPrescribedDegeneration) {
      try {
        this.getDegenerations().add((XFEMPrescribedDegeneration) (((XFEMPrescribedDegeneration) dg).clone()));
      } catch (CloneNotSupportedException e) {
        e.printStackTrace();
      }
    } else {
      Degeneration dgn = new Thickness();
      dgn.setOriginalLabel(dg.getOriginalLabel());

      for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
        try {
          ((Degeneration) dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
        } catch (CloneNotSupportedException e) {
          e.printStackTrace();
        }
      }
      this.getDegenerations().add(dgn);
    }
  }

  /** {@inheritDoc} */
  public void addDegenerations(List<Degeneration> dgs) {
    this.getDegenerations().addAll(dgs);
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.xfemmodel.element.XFEMElement#getMyArea()
   */
  @Override
  public abstract double getMyArea();

  /**
   * Gets the number of faces of this Element.
   * 
   * @return Returns the number of faces of this Element.
   */
  public abstract int getNbFaces();

  /**
   * Gets the number of nodes pertaining at each face of this Element.
   * 
   * @return Returns the number of nodes pertaining at each face of this
   *         Element.
   */
  public abstract int getNbNodesFace();

  /**
   * Gets the Incidence List (Nodes List) of this Element setted in a
   * counter-clock-wise order.
   * 
   * @return Returns the incidence List of this Element setted in a
   *         counter-clock-wise order.
   */
  public abstract ArrayList<ElementNode> getCCWIncidence();

  /**
   * Gets the Incidence Array (Nodes Array)of this Element that hold the label
   * of each node getted in a counter-clock-wise order.
   * 
   * @return Returns the Incidence Array of this Element that hold the label of
   *         each node getted in a counter-clock-wise order.
   */
  public abstract String[] getCCWIncidenceString();

  /**
   * Gets the Incidence Array (Nodes Array)of this Element that hold the label
   * of each node getted in a counter-clock-wise order.
   * 
   * @return Returns the Incidence Array of this Element that hold the label of
   *         each node getted in a counter-clock-wise order.
   */
  public abstract String[] getIncidenceString();

  /**
   * Sets the Incidence List (Nodes List) of this Element in a
   * counter-clock-wise order.
   */
  public abstract void setCCWIncidence();

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.Element#extrapolatesToNodes
   * (java.util.ArrayList, java.util.ArrayList)
   */
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    TriangularLagrangeanExtrapolation2D extra = new TriangularLagrangeanExtrapolation2D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }

  /** {@inheritDoc} */
  public void setEnrichmentForMyNodes(EnrichmentItem enrItem, XFemModel model) {
    // TODO Auto-generated method stub
    if (model.getCrackPropagation() instanceof CohesiveCrackPropagation) {
      if (enrItem instanceof CrackInterior) {
        ListIterator<CrackTip> tips = ((CrackInterior) enrItem).getMyTips().listIterator();
        while (tips.hasNext()) {
          CrackTip tip = (CrackTip) tips.next();
          if (!tip.isStillInTipElement()
              && (tip.isOnElementEdge() || (tip.isOnNode() && !tip.isParallelToElementEdge()))
              && this.isCohesiveCrackSplited()) {
            // Enriches all non-conflicting nodes that belongs to
            // this XFEMElement
            List<XFEMElementNode> nonEnrichedNodes = new ArrayList<XFEMElementNode>();
            List<XFEMElementNode> enrichedNodes = new ArrayList<XFEMElementNode>();
            boolean areaInclusionCriterion = tip.getInclusionCriterion(this);
            if (areaInclusionCriterion) {
              ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
              while (nodes.hasNext()) {
                XFEMElementNode node = (XFEMElementNode) nodes.next();
                if (!enrichedNodes.contains(node)) {
                  nonEnrichedNodes.add(node);
                }
              }
            }
            if (tip.isOnNode()) {
              double xRef = tip.getTipSegment().getSecondPoint().getX();
              double yRef = tip.getTipSegment().getSecondPoint().getY();
              boolean isOnCornerNode = false;
              ListIterator<XFEMElementNode> cornerNodes = this.getMyCorners().listIterator();
              while (cornerNodes.hasNext() && !isOnCornerNode) {
                XFEMElementNode cornerNode = cornerNodes.next();
                double x = cornerNode.getX();
                double y = cornerNode.getY();
                if (x == xRef && y == yRef) {
                  isOnCornerNode = true;
                  nonEnrichedNodes.add(cornerNode);
                }
              }
              if (!isOnCornerNode) {
                nonEnrichedNodes = this.getTipEdgeIncidence(tip);
              }
            } else {
              nonEnrichedNodes = this.getTipEdgeIncidence(tip);
            }
            List<XFEMElementNode> allNonEnrichedNodes = new ArrayList<XFEMElementNode>();
            if (!nonEnrichedNodes.isEmpty()) {
              allNonEnrichedNodes.addAll(nonEnrichedNodes);
            }
            ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (!allNonEnrichedNodes.contains(node)) {
                node.isEnrichable(true);
                if (!(node.getEnrichmentItemListOfNode().contains(enrItem))) {
                  node.setEnrichmentItemListOfNode(enrItem);
                }
              }
            }
          } else if (tip.isOnNode() && tip.isParallelToElementEdge()) {

            List<XFEMElementNode> enrichedNodesList = new ArrayList<XFEMElementNode>();
            Segment cTipSeg = tip.getTipSegment();
            IPoint3d p0 = cTipSeg.getFirstPoint();
            IPoint3d p1 = cTipSeg.getSecondPoint();
            int i = 0;
            int index = 0;
            boolean found = false;
            ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();
            while (segs.hasNext() && !found) {
              i = i + 1;
              Segment seg = (Segment) segs.next();
              double midX = (seg.getFirstPoint().getX() + seg.getSecondPoint().getX()) / 2.0;
              double midY = (seg.getFirstPoint().getY() + seg.getSecondPoint().getY()) / 2.0;
              IPoint3d test = new IPoint3d(midX, midY);
              if (cTipSeg.isAligned(test, p0, p1)) {
                index = i;
                found = true;
              }
            }
            String[][] nodeLabels = this.getFacesIncidenceArray();
            for (int j = 0; j < nodeLabels.length; j++) {
              String labelNode = nodeLabels[index - 1][j];
              ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
              while (nodes.hasNext()) {
                XFEMElementNode node = (XFEMElementNode) nodes.next();
                if (labelNode.equals(node.getNode().getLabel())
                    && !(node.getNode().getX() == p1.getX() && node.getNode().getY() == p1.getY())) {
                  enrichedNodesList.add(node);
                }
              }
            }

            ListIterator<XFEMElementNode> enrichedNodes = enrichedNodesList.listIterator();
            while (enrichedNodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) enrichedNodes.next();
              node.isEnrichable(true);
              if (!(node.getEnrichmentItemListOfNode().contains(enrItem))) {
                node.setEnrichmentItemListOfNode(enrItem);
              }
            }
          } else if (tip.isOnElementEdge() && tip.isParallelToElementEdge() && !this.isCohesiveCrackSplited()) {

            Segment crackSeg = tip.getTipSegment();
            double xCrackMidPoint = (crackSeg.getFirstPoint().getX() + crackSeg.getSecondPoint().getX()) / 2.0;
            double yCrackMidPoint = (crackSeg.getFirstPoint().getY() + crackSeg.getSecondPoint().getY()) / 2.0;
            IPoint3d crackMidPoint = new IPoint3d(xCrackMidPoint, yCrackMidPoint);
            IVector crackV = crackSeg.getUnitaryVector();

            ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();

            int index = -1;
            double smallestTheta = Double.POSITIVE_INFINITY;

            double theta = 0.0;
            double smallestDist = Double.POSITIVE_INFINITY;

            double dist = 0.0;

            while (segs.hasNext()) {
              Segment seg = segs.next();
              double xSegMidPoint = (seg.getFirstPoint().getX() + seg.getSecondPoint().getX()) / 2.0;
              double ySegMidPoint = (seg.getFirstPoint().getY() + seg.getSecondPoint().getY()) / 2.0;
              IPoint3d segMidPoint = new IPoint3d(xSegMidPoint, ySegMidPoint);
              IVector segVp = seg.getUnitaryVector();
              IVector segVn = new IVector(segVp);
              segVn.negate();
              double cos1 = crackV.dot(segVp);
              double cos2 = crackV.dot(segVn);
              double cosTheta = 0.0;
              if (cos1 > 0 && cos2 < 0) {
                cosTheta = cos1;
              } else if (cos2 > 0 && cos1 < 0) {
                cosTheta = cos2;
              }
              theta = Math.toDegrees(Math.acos(cosTheta));
              dist = crackMidPoint.distance(segMidPoint);
              if (theta < smallestTheta && dist < smallestDist) {
                smallestTheta = theta;
                smallestDist = dist;
                index++;
              }
            }
            List<Node> initialEnrichedNodes = new ArrayList<Node>();
            List<Node> enrichedNodes = new ArrayList<Node>();
            Segment pickedSeg = this.getSegmentedEdgesCorners().get(index);
            double x1 = pickedSeg.getFirstPoint().getX();
            double y1 = pickedSeg.getFirstPoint().getY();
            double z1 = pickedSeg.getFirstPoint().getZ();
            double x2 = pickedSeg.getSecondPoint().getX();
            double y2 = pickedSeg.getSecondPoint().getY();
            double z2 = pickedSeg.getSecondPoint().getZ();
            Node n1 = model.getNode(x1, y1, z1);
            Node n2 = model.getNode(x2, y2, z2);
            String[][] pickedFaceLabelNodes = this.getFacesIncidenceArray();
            for (int i = 0; i < this.getNbFaces(); i++) {
              for (int j = 0; j < this.getNbNodesFace(); j++) {
                String pickedFaceLabelNode = pickedFaceLabelNodes[i][j];
                initialEnrichedNodes.add(model.getNode(pickedFaceLabelNode));
              }
              if (initialEnrichedNodes.contains(n1) && initialEnrichedNodes.contains(n2)) {
                enrichedNodes.addAll(initialEnrichedNodes);
              }
              initialEnrichedNodes.clear();
            }

            List<XFEMElementNode> enrichedXFEMElementNodes = new ArrayList<XFEMElementNode>();
            ListIterator<Node> nodes = enrichedNodes.listIterator();
            while (nodes.hasNext()) {
              Node node = nodes.next();
              ListIterator<ElementNode> xfemelementnodes = this.getIncidence().listIterator();
              while (xfemelementnodes.hasNext()) {
                XFEMElementNode xfemelementnode = (XFEMElementNode) xfemelementnodes.next();
                if (xfemelementnode.getNode().equals(node)) {
                  enrichedXFEMElementNodes.add(xfemelementnode);
                }
              }
            }

            IPoint3d point1 = enrichedXFEMElementNodes.get(0).getNode().getPoint();
            IPoint3d point2 = enrichedXFEMElementNodes.get(enrichedXFEMElementNodes.size() - 1).getNode().getPoint();
            Segment segDirection1 = new Segment(point1, point2);
            XFEMElementNode[] enrichedNodesArray = new XFEMElementNode[enrichedXFEMElementNodes.size()];
            if (crackV.dot(segDirection1.getUnitaryVector()) < 0) {
              int k = 0;
              ListIterator<XFEMElementNode> nds = enrichedXFEMElementNodes.listIterator();
              while (nds.hasNext()) {
                XFEMElementNode nd = nds.next();
                enrichedNodesArray[k] = nd;
                k++;
              }
              enrichedXFEMElementNodes.clear();
              for (int m = enrichedNodesArray.length - 1; m >= 0; m--) {
                enrichedXFEMElementNodes.add(enrichedNodesArray[m]);
              }
            }

            IPoint3d tipPoint = tip.getTip().getPoint();
            IPoint3d mP1 = enrichedXFEMElementNodes.get(0).getNode().getPoint();
            IPoint3d mP2 = enrichedXFEMElementNodes.get(enrichedXFEMElementNodes.size() - 1).getNode().getPoint();
            Segment mSeg = new Segment(mP1, mP2);
            IVector m = mSeg.getUnitaryVector();

            // Tests if crack tip segment is parallel to element
            // edge
            boolean crackTipIsParallelToElementEdge = false;
            IPoint3d auxTip = new IPoint3d(tip.getTip().getCoordinates(0), tip.getTip().getCoordinates(1));
            IPoint3d p0 = pickedSeg.getFirstPoint();
            IPoint3d p1 = pickedSeg.getSecondPoint();
            if (pickedSeg.on(auxTip) || pickedSeg.isAligned(auxTip, p0, p1)) {
              crackTipIsParallelToElementEdge = true; // The crack
              // tip
              // segment
              // is
              // parallel
              // to
              // element
              // edge
            }
            if (crackTipIsParallelToElementEdge) {
              double tx = tip.getCrackOrientationVector().getElement(0);
              double ty = tip.getCrackOrientationVector().getElement(1);

              double v1x = p0.getX() - auxTip.getX();
              double v1y = p0.getY() - auxTip.getY();

              double v2x = p1.getX() - auxTip.getX();
              double v2y = p1.getY() - auxTip.getY();

              double dotProduct1 = tx * v1x + ty * v1y;
              double dotProduct2 = tx * v2x + ty * v2y;

              if (dotProduct1 > 0) {
                tipPoint = p0;
              } else if (dotProduct2 > 0) {
                tipPoint = p1;
              }
            }

            ListIterator<XFEMElementNode> nds = enrichedXFEMElementNodes.listIterator();
            while (nds.hasNext()) {
              XFEMElementNode nd = (XFEMElementNode) nds.next();
              IPoint3d nodePoint = nd.getNode().getPoint();
              IVector p = new IVector(3);
              p.setElement(0, nodePoint.getX() - tipPoint.getX());
              p.setElement(1, nodePoint.getY() - tipPoint.getY());
              p.setElement(2, nodePoint.getZ() - tipPoint.getZ());
              double onAboveBelowTest = m.dot(p);
              if (onAboveBelowTest < 0) {
                ListIterator<ElementNode> myNodes = this.getIncidence().listIterator();
                while (myNodes.hasNext()) {
                  XFEMElementNode myNode = (XFEMElementNode) myNodes.next();
                  if (nd.getNode().getLabel().toString().equals(myNode.getNode().getLabel().toString())
                      && !myNode.isEnrichable()) {
                    myNode.isEnrichable(true);
                    if (!(myNode.getEnrichmentItemListOfNode().contains(enrItem))) {
                      myNode.setEnrichmentItemListOfNode(enrItem);
                    }
                  }
                }
              }
            }
          } else if (tip.isOnElementEdge() && tip.isOnNode() && !this.isCohesiveCrackSplited()) {
            // Enriches all non-conflicting nodes that belongs to
            // this XFEMElement
            List<XFEMElementNode> nonEnrichedNodes = new ArrayList<XFEMElementNode>();
            double xRef = tip.getTipSegment().getSecondPoint().getX();
            double yRef = tip.getTipSegment().getSecondPoint().getY();
            boolean isOnCornerNode = false;
            ListIterator<XFEMElementNode> cornerNodes = this.getMyCorners().listIterator();
            while (cornerNodes.hasNext() && !isOnCornerNode) {
              XFEMElementNode cornerNode = cornerNodes.next();
              double x = cornerNode.getX();
              double y = cornerNode.getY();
              if (x == xRef && y == yRef) {
                isOnCornerNode = true;
                nonEnrichedNodes.add(cornerNode);
              }
            }
            if (!isOnCornerNode) {
              nonEnrichedNodes = this.getTipEdgeIncidence(tip);
            }
            List<XFEMElementNode> allNonEnrichedNodes = new ArrayList<XFEMElementNode>();
            if (!nonEnrichedNodes.isEmpty()) {
              allNonEnrichedNodes.addAll(nonEnrichedNodes);
            }
            ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (!allNonEnrichedNodes.contains(node)) {
                node.isEnrichable(true);
                if (!(node.getEnrichmentItemListOfNode().contains(enrItem))) {
                  node.setEnrichmentItemListOfNode(enrItem);
                }
              }
            }
          }
        }
      }
    }
  }

  /** {@inheritDoc} */
  public void setEnrichmentDelayedForMyNodes(EnrichmentItem enrItem, XFemModel model, XFEMElement currentTipElement) {
    // TODO Auto-generated method stub
    if (model.getCrackPropagation() instanceof CohesiveCrackPropagation) {
      if (enrItem instanceof CrackInterior) {
        ListIterator<CrackTip> tips = ((CrackInterior) enrItem).getMyTips().listIterator();
        while (tips.hasNext()) {
          CrackTip tip = (CrackTip) tips.next();
          if (this.isCohesiveCrackSplited()) {
            List<XFEMElementNode> nonEnrichedNodesCurrentList = new ArrayList<XFEMElementNode>();
            List<XFEMElementNode> nonEnrichedNodesList = new ArrayList<XFEMElementNode>();
            if (tip.isOnNode()) {
              double xRef = tip.getTipSegment().getSecondPoint().getX();
              double yRef = tip.getTipSegment().getSecondPoint().getY();
              boolean isOnCornerNode = false;
              ListIterator<XFEMElementNode> cornerNodes = currentTipElement.getMyCorners().listIterator();
              while (cornerNodes.hasNext() && !isOnCornerNode) {
                XFEMElementNode cornerNode = cornerNodes.next();
                double x = cornerNode.getX();
                double y = cornerNode.getY();
                if (x == xRef && y == yRef) {
                  isOnCornerNode = true;
                  nonEnrichedNodesList.add(cornerNode);
                }
              }
              if (!isOnCornerNode) {
                nonEnrichedNodesList = currentTipElement.getTipEdgeIncidence(tip);
              }
            } else {
              nonEnrichedNodesList = currentTipElement.getTipEdgeIncidence(tip);
            }
            ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              ListIterator<XFEMElementNode> nonEnrichedNodes = nonEnrichedNodesList.listIterator();
              while (nonEnrichedNodes.hasNext()) {
                XFEMElementNode nonEnrichednode = (XFEMElementNode) nonEnrichedNodes.next();
                if (node.getNode().getLabel().toString().equals(nonEnrichednode.getNode().getLabel().toString())
                    && !nonEnrichedNodesCurrentList.contains(node)) {
                  nonEnrichedNodesCurrentList.add(node);
                }
              }
            }
            nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (!nonEnrichedNodesCurrentList.contains(node) && !node.getIsEnriched()) {
                node.isEnrichable(true);
                if (!(node.getEnrichmentItemListOfNode().contains(enrItem))) {
                  node.setEnrichmentItemListOfNode(enrItem);
                }
              }
            }
          } else if (this.isCohesiveCrackOnEdge()) {
            int indexOfLastSeg = ((PiecewiseLinear) tip.getMyCrackInterior().getMyGeometry()).getSegmentList().size()
                - 2;
            Segment crackSeg = ((PiecewiseLinear) tip.getMyCrackInterior().getMyGeometry()).getSegmentList()
                .get(indexOfLastSeg);
            double xCrackMidPoint = (crackSeg.getFirstPoint().getX() + crackSeg.getSecondPoint().getX()) / 2.0;
            double yCrackMidPoint = (crackSeg.getFirstPoint().getY() + crackSeg.getSecondPoint().getY()) / 2.0;
            IPoint3d crackMidPoint = new IPoint3d(xCrackMidPoint, yCrackMidPoint);
            IVector crackV = crackSeg.getUnitaryVector();

            ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();

            int index = -1;
            double smallestTheta = Double.POSITIVE_INFINITY;

            double theta = 0.0;
            double smallestDist = Double.POSITIVE_INFINITY;

            double dist = 0.0;

            while (segs.hasNext()) {
              Segment seg = segs.next();
              double xSegMidPoint = (seg.getFirstPoint().getX() + seg.getSecondPoint().getX()) / 2.0;
              double ySegMidPoint = (seg.getFirstPoint().getY() + seg.getSecondPoint().getY()) / 2.0;
              IPoint3d segMidPoint = new IPoint3d(xSegMidPoint, ySegMidPoint);
              IVector segVp = seg.getUnitaryVector();
              IVector segVn = new IVector(segVp);
              segVn.negate();
              double cos1 = crackV.dot(segVp);
              double cos2 = crackV.dot(segVn);
              double cosTheta = 0.0;
              if (cos1 > 0 && cos2 < 0) {
                cosTheta = cos1;
              } else if (cos2 > 0 && cos1 < 0) {
                cosTheta = cos2;
              }
              theta = Math.toDegrees(Math.acos(cosTheta));
              dist = crackMidPoint.distance(segMidPoint);
              if (theta < smallestTheta && dist < smallestDist) {
                smallestTheta = theta;
                smallestDist = dist;
                index++;
              }
            }
            List<Node> initialEnrichedNodes = new ArrayList<Node>();
            List<Node> enrichedNodes = new ArrayList<Node>();
            Segment pickedSeg = this.getSegmentedEdgesCorners().get(index);
            double x1 = pickedSeg.getFirstPoint().getX();
            double y1 = pickedSeg.getFirstPoint().getY();
            double z1 = pickedSeg.getFirstPoint().getZ();
            double x2 = pickedSeg.getSecondPoint().getX();
            double y2 = pickedSeg.getSecondPoint().getY();
            double z2 = pickedSeg.getSecondPoint().getZ();
            Node n1 = model.getNode(x1, y1, z1);
            Node n2 = model.getNode(x2, y2, z2);
            String[][] pickedFaceLabelNodes = this.getFacesIncidenceArray();
            for (int i = 0; i < this.getNbFaces(); i++) {
              for (int j = 0; j < this.getNbNodesFace(); j++) {
                String pickedFaceLabelNode = pickedFaceLabelNodes[i][j];
                initialEnrichedNodes.add(model.getNode(pickedFaceLabelNode));
              }
              if (initialEnrichedNodes.contains(n1) && initialEnrichedNodes.contains(n2)) {
                enrichedNodes.addAll(initialEnrichedNodes);
              }
              initialEnrichedNodes.clear();
            }

            List<XFEMElementNode> enrichedXFEMElementNodes = new ArrayList<XFEMElementNode>();
            ListIterator<Node> nodes = enrichedNodes.listIterator();
            while (nodes.hasNext()) {
              Node node = nodes.next();
              ListIterator<ElementNode> xfemelementnodes = this.getIncidence().listIterator();
              while (xfemelementnodes.hasNext()) {
                XFEMElementNode xfemelementnode = (XFEMElementNode) xfemelementnodes.next();
                if (xfemelementnode.getNode().equals(node)) {
                  enrichedXFEMElementNodes.add(xfemelementnode);
                }
              }
            }

            IPoint3d point1 = enrichedXFEMElementNodes.get(0).getNode().getPoint();
            IPoint3d point2 = enrichedXFEMElementNodes.get(enrichedXFEMElementNodes.size() - 1).getNode().getPoint();
            Segment segDirection1 = new Segment(point1, point2);
            XFEMElementNode[] enrichedNodesArray = new XFEMElementNode[enrichedXFEMElementNodes.size()];
            if (crackV.dot(segDirection1.getUnitaryVector()) < 0) {
              int k = 0;
              ListIterator<XFEMElementNode> nds = enrichedXFEMElementNodes.listIterator();
              while (nds.hasNext()) {
                XFEMElementNode nd = nds.next();
                enrichedNodesArray[k] = nd;
                k++;
              }
              enrichedXFEMElementNodes.clear();
              for (int m = enrichedNodesArray.length - 1; m >= 0; m--) {
                enrichedXFEMElementNodes.add(enrichedNodesArray[m]);
              }
            }

            IPoint3d tipPoint = tip.getTip().getPoint();
            IPoint3d mP1 = enrichedXFEMElementNodes.get(0).getNode().getPoint();
            IPoint3d mP2 = enrichedXFEMElementNodes.get(enrichedXFEMElementNodes.size() - 1).getNode().getPoint();
            Segment mSeg = new Segment(mP1, mP2);
            IVector m = mSeg.getUnitaryVector();

            List<XFEMElementNode> nonEnrichedNodesList = currentTipElement.getTipEdgeIncidence(tip);
            List<XFEMElementNode> nonEnrichedNodesCurrentList = new ArrayList<XFEMElementNode>();
            ListIterator<ElementNode> nodesList = this.getIncidence().listIterator();
            while (nodesList.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodesList.next();
              ListIterator<XFEMElementNode> nonEnrichedNodes = nonEnrichedNodesList.listIterator();
              while (nonEnrichedNodes.hasNext()) {
                XFEMElementNode nonEnrichednode = (XFEMElementNode) nonEnrichedNodes.next();
                if (node.getNode().getLabel().toString().equals(nonEnrichednode.getNode().getLabel().toString())
                    && !nonEnrichedNodesCurrentList.contains(node)) {
                  nonEnrichedNodesCurrentList.add(node);
                }
              }
            }

            ListIterator<XFEMElementNode> nds = enrichedXFEMElementNodes.listIterator();
            while (nds.hasNext()) {
              XFEMElementNode nd = (XFEMElementNode) nds.next();
              IPoint3d nodePoint = nd.getNode().getPoint();
              IVector p = new IVector(3);
              p.setElement(0, nodePoint.getX() - tipPoint.getX());
              p.setElement(1, nodePoint.getY() - tipPoint.getY());
              p.setElement(2, nodePoint.getZ() - tipPoint.getZ());
              double onAboveBelowTest = m.dot(p);
              if (onAboveBelowTest < 0 && !nd.isEnrichable()) {
                if (nonEnrichedNodesCurrentList.isEmpty()
                    || (!nonEnrichedNodesCurrentList.isEmpty() && !nonEnrichedNodesCurrentList.contains(nd))) {
                  nd.isEnrichable(true);
                  if (!(nd.getEnrichmentItemListOfNode().contains(enrItem))) {
                    nd.setEnrichmentItemListOfNode(enrItem);
                  }
                }
              }
            }
          } else if (this.isCohesiveCrackOnNode()) {
            List<XFEMElementNode> nonEnrichedNodesCurrentList = new ArrayList<XFEMElementNode>();
            List<XFEMElementNode> nonEnrichedNodesList = new ArrayList<XFEMElementNode>();
            if (tip.isOnNode()) {
              double xRef = tip.getTipSegment().getSecondPoint().getX();
              double yRef = tip.getTipSegment().getSecondPoint().getY();
              boolean isOnCornerNode = false;
              ListIterator<XFEMElementNode> cornerNodes = currentTipElement.getMyCorners().listIterator();
              while (cornerNodes.hasNext() && !isOnCornerNode) {
                XFEMElementNode cornerNode = cornerNodes.next();
                double x = cornerNode.getX();
                double y = cornerNode.getY();
                if (x == xRef && y == yRef) {
                  isOnCornerNode = true;
                  nonEnrichedNodesList.add(cornerNode);
                }
              }
              if (!isOnCornerNode) {
                nonEnrichedNodesList = currentTipElement.getTipEdgeIncidence(tip);
              }
            } else {
              nonEnrichedNodesList = currentTipElement.getTipEdgeIncidence(tip);
            }

            ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              ListIterator<XFEMElementNode> nonEnrichedNodes = nonEnrichedNodesList.listIterator();
              while (nonEnrichedNodes.hasNext()) {
                XFEMElementNode nonEnrichednode = (XFEMElementNode) nonEnrichedNodes.next();
                if (node.getNode().getLabel().toString().equals(nonEnrichednode.getNode().getLabel().toString())
                    && !nonEnrichedNodesCurrentList.contains(node)) {
                  nonEnrichedNodesCurrentList.add(node);
                }
              }
            }
            nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (!nonEnrichedNodesCurrentList.contains(node) && !node.getIsEnriched()) {
                node.isEnrichable(true);
                if (!(node.getEnrichmentItemListOfNode().contains(enrItem))) {
                  node.setEnrichmentItemListOfNode(enrItem);
                }
              }
            }
          }
        }
      }
    }
  }

  @Override
  public abstract List<Segment> getSegmentedEdgesCorners();

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement#partitionMySelf
   * ()
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  @Override
  public List<List<IPoint3d>> partitionMySelfInLocalCoords() {
    // TODO Auto-generated method stub
    // Nodal incidence labels
    String[] nodIncid = this.getCCWIncidenceString();
    // Nodal local coordinates
    double[][] nodCoords = new double[this.getNbNodes()][3];
    IMatrix natNodCoords = this.getShape().getNaturalNodalCoords();
    for (int i = 0; i < this.getNbNodes(); i++) {
      for (int j = 0; j < 2; j++) {
        nodCoords[i][j] = natNodCoords.getElement(j, i);
      }
    }
    for (int i = 0; i < this.getNbNodes(); i++) {
      nodCoords[i][2] = 0.0;
    }
    // Faces incidence labels
    String[][] facIncid = this.getFacesIncidenceArray();
    // Number of nodes of this element
    int nNodes = this.getNbNodes();
    // Number of faces of this element
    int nFaces = this.getNbFaces();
    // Number of nodes by face
    int nNodesFace = this.getNbNodesFace();
    // Crack point and cracked surface normal vector
    double[] point = new double[3];
    double[] normal = new double[3];
    ListIterator<EnrichmentItem> enrichItems = this.getEnrichmentItemList().listIterator();
    while (enrichItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
      if (enrItem instanceof CrackInterior) {
        IPoint3d cartPoint = this.getMyCrackFirstPoint();
        IPoint3d natPoint = this.cartesianCoordsToNaturalCoords(cartPoint);
        point[0] = natPoint.getX();
        point[1] = natPoint.getY();
        point[2] = natPoint.getZ();
        double x = this.getMyCrackNormalVector().getElement(0);
        double y = this.getMyCrackNormalVector().getElement(1);
        IPoint3d cartNormal = new IPoint3d(x, y);
        IPoint3d natNormal = this.cartesianCoordsToNaturalCoords(cartNormal);
        normal[0] = natNormal.getX();
        normal[1] = natNormal.getY();
        normal[2] = natNormal.getZ();
      }
    }
    // Partitioning of this element in sub-triangles
    Partitioning2D part = new Partitioning2D(nodIncid, nodCoords, facIncid, nNodes, nFaces, nNodesFace, point, normal);

    List<List<IPoint3d>> fResult = new ArrayList<List<IPoint3d>>();

    // Sets subtriangles coordinates located above the crack
    ListIterator subTrianglesAbove = part.getSubElementsCoordsAboveCrack().listIterator();
    while (subTrianglesAbove.hasNext()) {
      List<IPoint3d> pResultAbove = new ArrayList<IPoint3d>();
      List<double[]> subTriangleAbove = (List<double[]>) subTrianglesAbove.next();
      ListIterator subTriCoordsAbove = subTriangleAbove.listIterator();
      while (subTriCoordsAbove.hasNext()) {
        double[] nodalcoordsAbove = (double[]) subTriCoordsAbove.next();
        IPoint3d ndCoordAbove = new IPoint3d(nodalcoordsAbove[0], nodalcoordsAbove[1], nodalcoordsAbove[2]);
        pResultAbove.add(ndCoordAbove);
      }
      fResult.add(pResultAbove);
    }

    // Sets subtriangles coordinates located below the crack
    ListIterator subTrianglesBelow = part.getSubElementsCoordsBelowCrack().listIterator();
    while (subTrianglesBelow.hasNext()) {
      List<IPoint3d> pResultBelow = new ArrayList<IPoint3d>();
      List<double[]> subTriangleBelow = (List<double[]>) subTrianglesBelow.next();
      ListIterator subTriCoordsBelow = subTriangleBelow.listIterator();
      while (subTriCoordsBelow.hasNext()) {
        double[] nodalcoordsBelow = (double[]) subTriCoordsBelow.next();
        IPoint3d ndCoordBelow = new IPoint3d(nodalcoordsBelow[0], nodalcoordsBelow[1], nodalcoordsBelow[2]);
        pResultBelow.add(ndCoordBelow);
      }
      fResult.add(pResultBelow);
    }
    return fResult;
  }

  /**
   * Transforms the coordinates of a provided cartesian point to natural
   * coordinates. This method is valid only for cartesian points that belong to
   * triangular elements.
   * 
   * @param cartesianPoint The provided point in cartesian coordinates.
   * @return The local coordinates for provided point that belongs to a
   *         triangular element.
   */
  public IPoint3d cartesianCoordsToNaturalCoords(IPoint3d cartesianPoint) {
    double area = this.getMyArea();
    XFEMElementNode node1 = this.getMyCorners().get(0);
    XFEMElementNode node2 = this.getMyCorners().get(1);
    XFEMElementNode node3 = this.getMyCorners().get(2);
    double x1 = node1.getX();
    double x2 = node2.getX();
    double x3 = node3.getX();
    double y1 = node1.getY();
    double y2 = node2.getY();
    double y3 = node3.getY();
    double a11 = x2 * y3 - x3 * y2;
    double a12 = -(y3 - y2);
    double a13 = x3 - x2;
    double a21 = x3 * y1 - x1 * y3;
    double a22 = -(y1 - y3);
    double a23 = x1 - x3;
    double a31 = x1 * y2 - x2 * y1;
    double a32 = -(y2 - y1);
    double a33 = x2 - x1;
    IMatrix a = new IMatrix(3, 3);
    a.setElement(0, 0, a11);
    a.setElement(0, 1, a12);
    a.setElement(0, 2, a13);
    a.setElement(1, 0, a21);
    a.setElement(1, 1, a22);
    a.setElement(1, 2, a23);
    a.setElement(2, 0, a31);
    a.setElement(2, 1, a32);
    a.setElement(2, 2, a33);
    IMatrix b = new IMatrix(3, 1);
    b.setElement(0, 0, 1.0);
    b.setElement(1, 0, cartesianPoint.getX());
    b.setElement(2, 0, cartesianPoint.getY());
    a.mul(b);
    a.scale(1.0 / (2.0 * area));
    double qsi1 = a.getElement(0, 0);
    double qsi2 = a.getElement(1, 0);
    double qsi3 = a.getElement(2, 0);
    return new IPoint3d(qsi2, qsi3, qsi1);
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement#
   * naturalCoordsToCartesianCoords(br.ufmg.dees.insane.util.IPoint3d)
   */
  @Override
  public IPoint3d naturalCoordsToCartesianCoords(IPoint3d naturalPoint) {
    // TODO Auto-generated method stub
    double qsi1 = naturalPoint.getX();
    double qsi2 = naturalPoint.getY();
    double qsi3 = 1.0 - qsi1 - qsi2;

    XFEMElementNode node1 = this.getMyCorners().get(0);
    XFEMElementNode node2 = this.getMyCorners().get(1);
    XFEMElementNode node3 = this.getMyCorners().get(2);
    double x1 = node1.getX();
    double x2 = node2.getX();
    double x3 = node3.getX();
    double y1 = node1.getY();
    double y2 = node2.getY();
    double y3 = node3.getY();

    double x = qsi1 * x1 + qsi2 * x2 + qsi3 * x3;
    double y = qsi1 * y1 + qsi2 * y2 + qsi3 * y3;
    double z = 0.0;
    return new IPoint3d(x, y, z);
  }

  /**
   * Gets the corner nodes of this element.
   * 
   * @return A list of corner nodes of this element.
   */
  public abstract List<XFEMElementNode> getMyCorners();

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement#
   * partitionMySelfInGlobalCoords()
   */
  @SuppressWarnings({ "rawtypes" })
  @Override
  public Map<String, List<List<IPoint3d>>> partitionMySelfInGlobalCoords() {
    // TODO Auto-generated method stub
    // Nodal incidence labels
    String[] nodIncid = this.getIncidenceString();
    // Nodal local coordinates
    double[][] nodCoords = new double[this.getNbNodes()][3];
    ListIterator nodes = this.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      nodCoords[i][0] = node.getX();
      nodCoords[i][1] = node.getY();
      nodCoords[i][2] = node.getZ();
      i++;
    }
    // Faces incidence labels
    String[][] facIncid = this.getFacesIncidenceArray();
    // Number of nodes of this element
    int nNodes = this.getNbNodes();
    // Number of faces of this element
    int nFaces = this.getNbFaces();
    // Number of nodes by face
    int nNodesFace = this.getNbNodesFace();
    // Crack point and cracked surface normal vector
    double[] point = new double[3];
    double[] normal = new double[3];
    ListIterator enrichItems = this.getEnrichmentItemList().listIterator();
    while (enrichItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrichItems.next();
      if (enrItem instanceof CrackTip) {
        IPoint3d oldTip = this.getMyCrackFirstPoint();
        point[0] = oldTip.getX();
        point[1] = oldTip.getY();
        point[2] = oldTip.getZ();
        IVector cartNormal = this.getMyCrackNormalVector();
        normal[0] = cartNormal.getElement(0);
        normal[1] = cartNormal.getElement(1);
        normal[2] = 0.0;
      }
    }
    // Partitioning of this element in sub-triangles
    Partitioning2D part = new Partitioning2D(nodIncid, nodCoords, facIncid, nNodes, nFaces, nNodesFace, point, normal);

    Map<String, List<List<IPoint3d>>> fResult = new HashMap<String, List<List<IPoint3d>>>();

    if (part.isPartitioned()) {
      // Sets subtriangles coordinates located above the crack
      List<List<IPoint3d>> pResultAboveList = new ArrayList<List<IPoint3d>>();
      ListIterator<List<double[]>> subTrianglesAbove = part.getSubElementsCoordsAboveCrack().listIterator();
      while (subTrianglesAbove.hasNext()) {
        List<IPoint3d> pResultAbove = new ArrayList<IPoint3d>();
        List<double[]> subTriangleAbove = (List<double[]>) subTrianglesAbove.next();
        ListIterator<double[]> subTriCoordsAbove = subTriangleAbove.listIterator();
        while (subTriCoordsAbove.hasNext()) {
          double[] nodalcoordsAbove = (double[]) subTriCoordsAbove.next();
          IPoint3d ndCoordAbove = new IPoint3d(nodalcoordsAbove[0], nodalcoordsAbove[1], nodalcoordsAbove[2]);
          pResultAbove.add(ndCoordAbove);
        }
        pResultAboveList.add(pResultAbove);
      }
      fResult.put("SubTrianglesCoordsAbove", pResultAboveList);

      // Sets subtriangles coordinates located below the crack
      List<List<IPoint3d>> pResultBelowList = new ArrayList<List<IPoint3d>>();
      ListIterator<List<double[]>> subTrianglesBelow = part.getSubElementsCoordsBelowCrack().listIterator();
      while (subTrianglesBelow.hasNext()) {
        List<IPoint3d> pResultBelow = new ArrayList<IPoint3d>();
        List<double[]> subTriangleBelow = (List<double[]>) subTrianglesBelow.next();
        ListIterator subTriCoordsBelow = subTriangleBelow.listIterator();
        while (subTriCoordsBelow.hasNext()) {
          double[] nodalcoordsBelow = (double[]) subTriCoordsBelow.next();
          IPoint3d ndCoordBelow = new IPoint3d(nodalcoordsBelow[0], nodalcoordsBelow[1], nodalcoordsBelow[2]);
          pResultBelow.add(ndCoordBelow);
        }
        pResultBelowList.add(pResultBelow);
      }
      fResult.put("SubTrianglesCoordsBelow", pResultBelowList);
    } else {
      System.out.println("ELEMENT " + this.getLabel() + " WASN'T PARTITIONED");
    }

    return fResult;
  }

}
