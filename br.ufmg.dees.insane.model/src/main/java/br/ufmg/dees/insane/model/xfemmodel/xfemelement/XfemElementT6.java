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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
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
public class XfemElementT6 extends XfemTriangular {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public XfemElementT6() {
    super();
    // TODO Auto-generated constructor stub
  }

  @Override
  public int getNbFaces() {
    return 3;
  }

  @Override
  public int getNbNodesFace() {
    return 3;
  }

  @Override
  public ArrayList<ElementNode> getCCWIncidence() {
    // setting aside initial node from XFEMElement incidence. Initial node
    // is picked up
    // like follows: the initial node is sorted if it has minor "x"
    // coordinate between
    // all nodes from incidence. If more than one node has equal minor "x"
    // coordinate
    // the selected initial node with minor "y" coordinate is taken.

    int nbNodes = this.getNbNodes();
    ArrayList<ElementNode> ccwIncidence = new ArrayList<ElementNode>();
    ArrayList<ElementNode> auxIncidence = new ArrayList<ElementNode>();
    for (int i = 0; i < nbNodes; i++) {
      auxIncidence.add((this.getIncidence()).get(i));
    }
    ListIterator<ElementNode> auxNodes = auxIncidence.listIterator();
    double xMinor = 1.0e15;
    double yMinor = 1.0e15;
    double lastXMinor = 0.0;
    double lastYMinor = 0.0;
    XfemElementNode initialNode = new XfemElementNode();
    XfemElementNode minorInitialNode = new XfemElementNode();

    while (auxNodes.hasNext()) {
      XfemElementNode auxNo = (XfemElementNode) auxNodes.next();
      if (auxNo.getX() <= xMinor) {
        lastXMinor = xMinor;
        lastYMinor = yMinor;
        xMinor = auxNo.getX();
        yMinor = auxNo.getY();
        initialNode.setNode(auxNo.getNode()); // = auxNo;
        if (xMinor == lastXMinor) {
          if (yMinor < lastYMinor) {
            initialNode.setNode(auxNo.getNode()); // = auxNo;
            minorInitialNode.setNode(initialNode.getNode()); // =
            // initialNode;
            yMinor = initialNode.getY();
          } else {
            initialNode.setNode(minorInitialNode.getNode()); // =
            // minorInitialNode;
            yMinor = initialNode.getY();
          }
        }
      }
      minorInitialNode.setNode(initialNode.getNode()); // = initialNode;
    }

    ccwIncidence.add(initialNode);
    IVector iNodeVector = new IVector(initialNode.getCoords());

    double xCentroid = 0.0;
    double yCentroid = 0.0;
    double zCentroid = 0.0;

    // create the centroid (elementCentroid) of the points/nodes of the
    // element

    auxNodes = auxIncidence.listIterator();
    while (auxNodes.hasNext()) {
      XfemElementNode auxNo = (XfemElementNode) auxNodes.next();
      xCentroid += auxNo.getX();
      yCentroid += auxNo.getY();
      zCentroid += auxNo.getZ();
    }
    IPoint3d elementCentroid = new IPoint3d(xCentroid / (double) nbNodes, yCentroid / (double) nbNodes,
        zCentroid / (double) nbNodes);
    IVector centroidVector = new IVector(elementCentroid.getCoords());
    IVector auxCentroidVector = new IVector(3);
    auxCentroidVector.zero();
    auxCentroidVector.sub(iNodeVector, centroidVector);
    IVector refVector = new IVector(auxCentroidVector);

    // create the ccw (counter-clock-wise) order of the nodes of the element

    IVector nodeVector = new IVector(3);
    nodeVector.zero();
    IVector dotVector = new IVector(3);
    dotVector.zero();
    IVector crossVector = new IVector(3);
    crossVector.zero();
    // int count = 1;

    for (int i = 0; i < nbNodes; i++) {
      auxNodes = auxIncidence.listIterator();
      while (auxNodes.hasNext()) {
        XfemElementNode actualNode = (XfemElementNode) auxNodes.next();
        nodeVector.set(actualNode.getPoint().getCoords());
        dotVector.sub(nodeVector, centroidVector);
        crossVector.setElement(0, -(dotVector.getElement(1)));
        crossVector.setElement(1, +(dotVector.getElement(0)));
        crossVector.setElement(2, (dotVector.getElement(2)));
        if ((refVector.dot(dotVector) > 0) && (refVector.dot(crossVector) < 0)) {
          ccwIncidence.add(actualNode);
          refVector.set(dotVector);
          // count++;
          auxNodes.remove();
        }
        nodeVector.zero();
        dotVector.zero();
        crossVector.zero();
      }
    }
    ccwIncidence.remove(this.getNbNodes());
    return ccwIncidence;
  }

  @Override
  public String[] getCCWIncidenceString() {

    int i = 0;
    String[] ccwIncid = new String[this.getNbNodes()];
    ArrayList<ElementNode> inciden = this.getCCWIncidence();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(inciden);
    ListIterator<ElementNode> nodes = incid.listIterator();
    while (nodes.hasNext()) {
      XfemElementNode node = (XfemElementNode) nodes.next();
      ccwIncid[i] = node.getLabel();
      i++;
    }
    return ccwIncid;
  }

  @Override
  public String[] getIncidenceString() {

    int i = 0;
    String[] ccwIncid = new String[this.getNbNodes()];
    ArrayList<ElementNode> inciden = this.getIncidence();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(inciden);
    ListIterator<ElementNode> nodes = incid.listIterator();
    while (nodes.hasNext()) {
      XfemElementNode node = (XfemElementNode) nodes.next();
      ccwIncid[i] = node.getLabel();
      i++;
    }
    return ccwIncid;
  }

  @Override
  public void setCCWIncidence() {
    ArrayList<ElementNode> inciden = this.getCCWIncidence();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(inciden);
    this.setIncidence(incid);
  }

  /**
   * Gets the area of this Element.
   * 
   * @return Returns the area of this Element.
   */
  public double getMyArea() {
    // TODO Auto-generated method stub
    // this.setCCWIncidence();
    IMatrix area = new IMatrix(3, 3);
    ListIterator<double[]> coordsList = this.getNodalCoords().listIterator();
    int counter1 = 0;
    int counter2 = 0;
    int index = 0;
    while (coordsList.hasNext()) {
      double[] coords = new double[3];
      coords = (double[]) coordsList.next();
      if (counter1 == counter2) {
        area.setRow(index, coords);
        index++;
        counter2 = counter2 + 2;
      }
      counter1 = counter1 + 1;
    }
    area.setElement(0, 2, 1.0);
    area.setElement(1, 2, 1.0);
    area.setElement(2, 2, 1.0);
    return (0.5 * area.determinantLU());
  }

  @Override
  public XfemElement cloneMyself() {
    // TODO Auto-generated method stub
    XfemElement clone = new XfemElementT6();

    clone.setUpdated(this.isUpdated());
    clone.setEnrichmentItemList(this.getEnrichmentItemList());
    clone.setIntegrationOrder(this.getIntegrationOrder());
    clone.setLabel(this.getLabel());
    clone.setIncidence(this.getIncidence());
    clone.setAnalysisModel(this.getAnalysisModel());
    clone.setConstitutiveModel(this.getConstitutiveModel());
    clone.setShape(this.getShape());
    clone.setMyProblemDriver(this.getMyProblemDriver());
    clone.addDegenerations(this.getDegenerations());
    clone.setElementValues(this.getElementValues());

    return clone;
  }

  @Override
  public List<Segment> getSegmentedEdgesCorners() {
    List<Segment> segments = new ArrayList<Segment>();

    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    for (int i = 0; i < 3; i++) {
      XfemElementNode node = (XfemElementNode) this.getIncidence().get(2 * i);
      IPoint3d point = new IPoint3d(node.getX(), node.getY());
      pts.add(point);
    }

    for (int i = 0; i < pts.size(); i++) {
      Segment s = new Segment();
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
      segments.add(s);
    }
    return segments;
  }

  @Override
  public List<XfemElementNode> getMyCorners() {
    // TODO Auto-generated method stub
    List<XfemElementNode> corners = new ArrayList<XfemElementNode>();
    List<ElementNode> nodes = this.getIncidence();
    corners.add(0, (XfemElementNode) nodes.get(0));
    corners.add(1, (XfemElementNode) nodes.get(2));
    corners.add(2, (XfemElementNode) nodes.get(4));
    return corners;
  }

  @Override
  public double computeAreaAboveEnrItem(EnrichmentItem enrItem) {
    // TODO Auto-generated method stub
    // The enrItem splits Tri_U into two portions : compute the area of the
    // portion above the enrItem.
    double a = 0.0;

    Map<String, List<List<IPoint3d>>> triMap = this.partitionMySelfInGlobalCoords();

    if (!triMap.isEmpty()) {
      List<List<IPoint3d>> triAboveCrack = ((HashMap<String, List<List<IPoint3d>>>) triMap)
          .get("SubTrianglesCoordsAbove");

      IMatrix areaTri = new IMatrix(3, 3);

      ListIterator<List<IPoint3d>> triangles = triAboveCrack.listIterator();
      while (triangles.hasNext()) {
        List<IPoint3d> triangle = triangles.next();
        int i = 0;
        ListIterator<IPoint3d> points = triangle.listIterator();
        while (points.hasNext()) {
          IPoint3d point = points.next();
          double[] coords = point.getCoords();
          areaTri.setRow(i, coords);
          i++;
        }
        areaTri.setElement(0, 2, 1.0);
        areaTri.setElement(1, 2, 1.0);
        areaTri.setElement(2, 2, 1.0);

        a += 0.5 * areaTri.determinantLU();
      }
    } else {
      CrackTip cTip = (CrackTip) enrItem;
      // Crack point and cracked surface normal vector
      double[] point = new double[3];
      double[] normal = new double[3];
      CrackInterior cInt = (CrackInterior) cTip.getMyCrackInterior();
      IPoint3d oldTip = this.getMyCrackFirstPoint();
      point[0] = oldTip.getX();
      point[1] = oldTip.getY();
      point[2] = oldTip.getZ();
      IVector cartNormal = this.getMyCrackNormalVector();
      normal[0] = cartNormal.getElement(0);
      normal[1] = cartNormal.getElement(1);
      normal[2] = 0.0;

      int countAbove = 0;
      int countBelow = 0;

      ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
      while (nodes.hasNext()) {
        XfemElementNode node = (XfemElementNode) nodes.next();
        PiecewiseLinear pwl = (PiecewiseLinear) cInt.getMyGeometry();
        int position = pwl.getPositionComparedTo(node.getPoint(), point, normal);
        node.setPosition(position);
        if (position == 1) {
          countAbove = countAbove + 1;
        }
        if (position == -1) {
          countBelow = countBelow + 1;
        }
      }

      if (countAbove > countBelow) {
        a = this.getMyArea();
      } else {
        a = 0.0;
      }
    }

    return a;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    if (a instanceof Plane || a instanceof PolarPlane || a instanceof KirchhoffPlate
        || a instanceof ReissnerMindlinPlate) {
      return true;
    }
    return false;
  }

  @Override
  public void setListOfSegments(List<Segment> listOfSegments) {
    // TODO Auto-generated method stub

  }

  @Override
  public ArrayList<ElementNode> getCcwIncidence() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public String[] getCcwIncidenceString() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setCcwIncidence() {
    // TODO Auto-generated method stub
    
  }
}
