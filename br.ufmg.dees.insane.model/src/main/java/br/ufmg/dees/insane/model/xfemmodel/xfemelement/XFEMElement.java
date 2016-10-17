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

import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.degeneration.XFEMPrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackInterior;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.Vertice;
import br.ufmg.dees.insane.model.xfemmodel.integrationrule.IntegrationRule;
import br.ufmg.dees.insane.model.xfemmodel.integrationrule.SplitGaussLegendreQuadrature;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.model.xfemmodel.xfemproblemdriver.CohesiveCrackProblemDriver;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.xfem.Line;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/**
 * @author Kelson Wolff
 * 
 */
public abstract class XFEMElement extends ParametricElement {

  private static final long serialVersionUID = 1L;

  /**
   * A marker to know this XFEMElement is needed to recompute its stiffness
   * matrix when the EnrichmentItem involves as time goes by.
   */
  private boolean isUpdated;

  /**
   * A marker to know this XFEMElement had recomputed its stiffness matrix when
   * the EnrichmentItem involves as time goes by.
   */
  private boolean wasUpdated;

  /**
   * The List that stores every EnrichmentItem object interacting with this
   * XFEMElement.
   */
  private List<EnrichmentItem> enrichmentitemList;

  /**
   * Auxiliar temporary field representing the stress vector associated at each
   * gauss point of this element (for NonLocalPrincipalStressDirectionTest).
   */
  private Map<Degeneration, IVector> stressMap;

  /**
   * A marker to know this XFEMElement is splited by a cohesive crack.
   */
  private boolean isCohesiveCrackSplited;

  /**
   * A marker to know this XFEMElement has a cohesive crack on edge.
   */
  private boolean cohesiveCrackOnEdge;

  /**
   * A marker to know this XFEMElement has a cohesive crack on a single node.
   */
  private boolean cohesiveCrackOnNode;

  // /**
  // * A marker to know this XFEMElement is on boundary.
  // */
  // private boolean isBoundaryElement;

  /**
   * A marker to know this XFEMElement belongs to Positive Omega domain.
   */
  private boolean omegaPositive;

  /**
   * A marker to know this XFEMElement was computed for Positive Omega domain.
   * definition.
   */
  private boolean omegaComputed;

  /**
   * A marker to know this XFEMElement had its cohesive crack direction
   * modified.
   */
  private boolean isCohesiveCrackDirectionModified;

  /**
   * The first point of the crack line segment that splits this element.
   */
  private IPoint3d myCrackFirstPoint;

  /**
   * The second point of the crack line segment that splits this element.
   */
  private IPoint3d myCrackSecondPoint;

  /**
   * The normal vector of the crack line segment that splits this element.
   */
  private IVector myCrackNormalVector;

  /**
   * A marker to know this XFEMElement area is divided into sub-triangles or
   * not.
   */
  private boolean isPartitioned;

  private List<Degeneration> oldDegenerations;

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * addDegeneration
   * (br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
   */
  @Override
  public abstract void addDegeneration(Degeneration dg);

  /**
   * Adds the provided Degeneration list to Degeneration list that belongs to
   * this XFEMElement.
   * 
   * @param dgs degeneration
   */
  public void addDegenerations(List<Degeneration> dgs) {

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * getElmCoefficient()
   */
  @Override
  public abstract double getElmCoefficient();

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * initDegenerations()
   */
  @Override
  public abstract void initDegenerations();

  /**
   * @return Returns the number of nodes that belongs to this element.
   */
  public int getNbNodes() {
    return (this.getIncidence()).size();
  }

  /**
   * Gets all neighbors elements around this Element, excluding himself.
   * 
   * @return Returns a List that contains all the elements around this Element,
   *         excluding himself.
   */
  public List<XFEMElement> getMyNeighbors() {
    List<XFEMElement> myNeighbors = new ArrayList<XFEMElement>();
    ListIterator<ElementNode> myIncidence = this.getIncidence().listIterator();
    while (myIncidence.hasNext()) {
      ElementNode actualNode = (ElementNode) myIncidence.next();
      myNeighbors.addAll(((XFEMElementNode) actualNode).getElementsThatIbelongTo());
    }
    // eliminates the repeated objects inside myNeighbors List
    Collection<XFEMElement> neighbors = new HashSet<XFEMElement>(myNeighbors);
    // eliminates the receiver element
    neighbors.remove(this);
    return (new ArrayList<XFEMElement>(neighbors));
  }

  /**
   * Gets the area of this Element.
   * 
   * @return Returns the area of this Element.
   */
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
   * Sets the Incidence List (Nodes List) of this Element in a
   * counter-clock-wise order.
   */
  public abstract void setCCWIncidence();

  /**
   * Gets the List of the nodal coordinates of this Element. This List includes
   * all nodes coordinates of this Element.
   * 
   * @return Returns the List of the nodal coordinates of this Element.
   */
  public ArrayList<double[]> getNodalCoords() {
    ArrayList<double[]> coordsArray = new ArrayList<double[]>();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(this.getIncidence());
    ListIterator<ElementNode> nodes = incid.listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      double[] coords = new double[3];
      coords[0] = node.getX();
      coords[1] = node.getY();
      coords[2] = node.getZ();
      coordsArray.add(coords);
    }
    return coordsArray;
  }

  /**
   * Gets the Array of the nodal coordinates of this Element. This List includes
   * all nodes coordinates of this Element.
   * 
   * @return Returns the Array of the nodal coordinates of this Element.
   */
  public double[][] getNodalCoordsDouble() {
    double[][] coordsArray = new double[this.getNbNodes()][3];
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(this.getIncidence());
    ListIterator<ElementNode> nodes = incid.listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      coordsArray[i][0] = node.getX();
      coordsArray[i][1] = node.getY();
      coordsArray[i][2] = node.getZ();
      i++;
    }
    return coordsArray;
  }

  /**
   * Gets the List of incidence labels pertaining to each face (edge) of this
   * Element.
   * 
   * @return Returns the List of incidence labels pertaining to each face (edge)
   *         of this Element.
   */
  public ArrayList<String[]> getFacesIncidenceList() {
    ArrayList<String[]> facesIncidence = new ArrayList<String[]>();
    ArrayList<String> labels = new ArrayList<String>();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(this.getIncidence());
    incid.add((this.getIncidence()).get(0));
    incid.trimToSize();
    ListIterator<ElementNode> nodes = incid.listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      labels.add(node.getNode().getLabel());
    }
    String[] faceLabels = new String[this.getNbNodesFace()];
    ListIterator<String> lbls = labels.listIterator();
    for (int i = 0; i < this.getNbFaces(); i++) {
      for (int j = 0; j < this.getNbNodesFace(); j++) {
        faceLabels[j] = (String) lbls.next();
      }
      facesIncidence.add(faceLabels);
      lbls.previous();
    }
    return facesIncidence;
  }

  /**
   * Gets the Array of incidence labels pertaining to each face (edge) of this
   * Element.
   * 
   * @return Returns the Array of incidence labels pertaining to each face
   *         (edge) of this Element.
   */
  public String[][] getFacesIncidenceArray() {

    String[][] facesIncidence = new String[this.getNbFaces()][this.getNbNodesFace()];
    ArrayList<String> labels = new ArrayList<String>();
    ArrayList<ElementNode> incid = new ArrayList<ElementNode>();
    incid.addAll(this.getIncidence());
    incid.add((this.getIncidence()).get(0));
    ListIterator<ElementNode> nodes = incid.listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      labels.add(node.getNode().getLabel());
    }
    ListIterator<String> lbls = labels.listIterator();
    for (int i = 0; i < this.getNbFaces(); i++) {
      for (int j = 0; j < this.getNbNodesFace(); j++) {
        facesIncidence[i][j] = (String) lbls.next();
      }
      lbls.previous();
    }
    return facesIncidence;
  }

  /**
   * Auxiliar temporary method for NonLocalPrincipalStressDirectionTest.
   * 
   * @param sigmas The list of stress vectors of this Element associated at each
   *          degeneration.
   */
  public void setStress(ArrayList<IVector> sigmas) {
    ArrayList<Degeneration> dgs = this.getDegenerations();
    stressMap = new HashMap<Degeneration, IVector>(dgs.size());
    int index = 0;
    ListIterator<Degeneration> degens = dgs.listIterator();
    while (degens.hasNext()) {
      Degeneration degen = (Degeneration) degens.next();
      stressMap.put(degen, sigmas.get(index));
      index++;
    }
  }

  /**
   * Auxiliar temporary method for NonLocalPrincipalStressDirectionTest.
   * 
   * @param dg The degeneration (gauss point) pertaining to this element.
   * @return The stress vector associated at degeneration dg.
   */
  public IVector getStress(Degeneration dg) {
    return (IVector) stressMap.get(dg);
  }

  /**
   * @return Returns the enrichmentitemList.
   */
  public List<EnrichmentItem> getEnrichmentItemList() {
    return enrichmentitemList;
  }

  /**
   * @param i The position of the enrichment item.
   * @return Returns the enrichment item at position i.
   */
  public EnrichmentItem getEnrichmentItem(int i) {
    return enrichmentitemList.get(i);
  }

  /**
   * @param enrichmentitemList The enrichmentitemList to set.
   */
  public void setEnrichmentItemList(List<EnrichmentItem> enrichmentitemList) {
    this.enrichmentitemList = enrichmentitemList;
  }

  /**
   * @param enrichItem The enrichment item to set.
   */
  public void setEnrichmentItem(EnrichmentItem enrichItem) {
    this.enrichmentitemList.add(enrichItem);
  }

  /**
   * @return Returns the isUpdated.
   */
  public boolean isUpdated() {
    return isUpdated;
  }

  /**
   * @param isUpdated The isUpdated to set.
   */
  public void setUpdated(boolean isUpdated) {
    this.isUpdated = isUpdated;
  }

  /**
   * Check if this element interacts with each provided enrichment item or not.
   * If so, insert this element into the list of each enrichment item.
   * 
   * @param enrItemList The List holding each enrichment item of the XFEM Model.
   * @param model model
   * @throws Exception e
   */
  public void treatGeoMeshInteraction(List<EnrichmentItem> enrItemList, XFemModel model) throws Exception {
    ListIterator<EnrichmentItem> eItemIt = enrItemList.listIterator();
    while (eItemIt.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) eItemIt.next();
      if (enrItem instanceof CrackInterior) {
        CrackInterior crackInt = (CrackInterior) enrItem;
        crackInt.treatMeshGeoInteraction(this, model);
      }
    }
  }

  /**
   * Returns true if this element is enriched (at least one node is enriched)
   * and false otherwise.
   * 
   * @return True if this element is enriched and false otherwise.
   */
  public boolean isEnriched() {
    int count = 0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.getIsEnriched()) {
        count = count + 1;
      }
    }
    boolean check = false;
    if (count > 0) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * Returns true if this element is enrichable (at least one node is
   * enrichable) and false otherwise.
   * 
   * @return True if this element is enrichable and false otherwise.
   */
  public boolean isEnrichable() {
    int count = 0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.isEnrichable()) {
        count = count + 1;
      }
    }

    boolean check = false;
    if (count > 0) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * If this element is enriched with provided enrichment item enrItem, then
   * insert enrItem into the list of enrichment items.
   * 
   * @param enrItem The enrichment item to set.
   */
  public void isEnrichedWith(EnrichmentItem enrItem) {
    if (this.enrichmentitemList == null) {
      this.enrichmentitemList = new ArrayList<EnrichmentItem>();
    }
    if (!this.getEnrichmentItemList().contains(enrItem)) {
      this.setEnrichmentItem(enrItem);
    }
  }

  /**
   * Gets the incidence member and enriches each node that belongs to this
   * XFEMElement. If a node is located on an edge that holds the crack tip, so
   * this node isn't enriched. Sets the enriched nodes to enrichedNodesList
   * member of provided XFemModel model.
   * 
   * @param enrItem The provided EnrichmentItem.
   * @param model The provided XFemModel.
   */
  public abstract void setEnrichmentForMyNodes(EnrichmentItem enrItem, XFemModel model);

  /**
   * @param enrItem enrItem
   * @param model model
   * @param currentTipElement currentTipElement
   */
  public abstract void setEnrichmentDelayedForMyNodes(EnrichmentItem enrItem, XFemModel model,
      XFEMElement currentTipElement);

  /**
   * Returns true if provided point testPoint is on any edge of this XFEMElement
   * or false if it isn't.
   * 
   * @param testPoint The provided point for testing.
   * @return True if provided point testPoint is on any edge of this XFEMElement
   *         or false if it isn't.
   */
  public boolean isOnEdge(IPoint3d testPoint) {
    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    for (int i = 0; i < this.getNbNodes(); i++) {
      XFEMElementNode node = (XFEMElementNode) this.getNode(i);
      IPoint3d p = new IPoint3d(node.getX(), node.getY());
      pts.add(p);
    }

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
      double x = s.getSecondPoint().getX() - s.getFirstPoint().getX();
      double y = s.getSecondPoint().getY() - s.getFirstPoint().getY();
      s.setVector(new IPoint3d(x, y));

      if (s.on(testPoint)) {
        found = true;
      }
      i++;
    }
    return found;
  }

  /**
   * Builds a new instance of this XFEMElement making a copy of each field to
   * the new instance fields.
   * 
   * @return A clone of this XFEMElement.
   */
  public abstract XFEMElement cloneMyself();

  /**
   * 
   *
   */
  public void reinitializeStateOfElement() {
    this.isUpdated = false;
  }

  /**
   * 
   *
   */
  public void setStateOfElement() {
    this.isUpdated = true;
  }

  /**
   * Clears the List of Enrichment Items that belong to this XFEMElement.
   */
  public void eraseListOfEnrichmentItems() {
    this.enrichmentitemList.clear();
  }

  /**
   * Returns true if there is intersection between this XFEMElement and provided
   * Segment seg and false if there isn't.
   * 
   * @param seg The provided Segment.
   * @return True if there is intersection between this XFEMElement and provided
   *         Segment seg and false if there isn't.
   */
  public boolean intersects(Segment seg) {

    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    ListIterator<ElementNode> incid = this.getIncidence().listIterator();
    while (incid.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) incid.next();
      IPoint3d point = new IPoint3d(node.getX(), node.getY());
      pts.add(point);
    }

    boolean ret = false;
    Segment s = new Segment();
    for (int i = 0; i < pts.size(); i++) {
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

      ret = ret || seg.intersects(s);
    }

    return ret;
  }

  /**
   * Returns true if there is intersection between this XFEMElement and provided
   * Line line and false if there isn't.
   * 
   * @param line The provided Segment.
   * @return True if there is intersection between this XFEMElement and provided
   *         Line line and false if there isn't.
   */
  public boolean intersects(Line line) {

    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    ListIterator<ElementNode> incid = this.getIncidence().listIterator();
    while (incid.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) incid.next();
      IPoint3d point = new IPoint3d(node.getX(), node.getY());
      pts.add(point);
    }

    boolean ret = false;
    Segment s = new Segment();
    for (int i = 0; i < pts.size(); i++) {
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

      ret = ret || line.intersects(s);
    }

    return ret;
  }

  /**
   * Returns true if this XFEMElement is located at mesh's boundary (if one edge
   * belonging to this element is located at mesh's boundary at least) and false
   * if it isn't.
   * 
   * @return True if this XFEMElement is located at mesh's boundary and false if
   *         it isn't.
   */
  public boolean isBoundaryElement() {
    int nbNeighSegs = 0;
    int nbMySegs = this.getNbNodes();

    List<IPoint3d> myPts = new ArrayList<IPoint3d>();
    ListIterator<ElementNode> myIncid = this.getIncidence().listIterator();
    while (myIncid.hasNext()) {
      XFEMElementNode myNode = (XFEMElementNode) myIncid.next();
      IPoint3d myPoint = new IPoint3d(myNode.getX(), myNode.getY());
      myPts.add(myPoint);
    }
    Segment mySeg = new Segment();
    for (int i = 0; i < myPts.size(); i++) {
      if (i < (myPts.size() - 1)) {
        mySeg.setFirstPoint((IPoint3d) myPts.get(i));
        mySeg.setSecondPoint((IPoint3d) myPts.get(i + 1));
      }
      if (i == (myPts.size() - 1)) {
        mySeg.setFirstPoint((IPoint3d) myPts.get(i));
        mySeg.setSecondPoint((IPoint3d) myPts.get(0));
      }
      double x = mySeg.getSecondPoint().getX() - mySeg.getFirstPoint().getX();
      double y = mySeg.getSecondPoint().getY() - mySeg.getFirstPoint().getY();
      mySeg.setVector(new IPoint3d(x, y));

      ListIterator<XFEMElement> neighbors = this.getMyNeighbors().listIterator();
      while (neighbors.hasNext()) {
        XFEMElement neighElm = (XFEMElement) neighbors.next();
        List<IPoint3d> neighPts = new ArrayList<IPoint3d>();
        ListIterator<ElementNode> neighIncid = neighElm.getIncidence().listIterator();
        while (neighIncid.hasNext()) {
          XFEMElementNode neighNode = (XFEMElementNode) neighIncid.next();
          IPoint3d neighPoint = new IPoint3d(neighNode.getX(), neighNode.getY());
          neighPts.add(neighPoint);
        }
        Segment neighSeg = new Segment();
        for (int j = 0; j < neighPts.size(); j++) {
          if (j < (neighPts.size() - 1)) {
            neighSeg.setFirstPoint((IPoint3d) neighPts.get(j));
            neighSeg.setSecondPoint((IPoint3d) neighPts.get(j + 1));
          }
          if (j == (neighPts.size() - 1)) {
            neighSeg.setFirstPoint((IPoint3d) neighPts.get(j));
            neighSeg.setSecondPoint((IPoint3d) neighPts.get(0));
          }
          double nx = neighSeg.getSecondPoint().getX() - neighSeg.getFirstPoint().getX();
          double ny = neighSeg.getSecondPoint().getY() - neighSeg.getFirstPoint().getY();
          neighSeg.setVector(new IPoint3d(nx, ny));

          if (mySeg.isCoincidental(neighSeg)) {
            nbNeighSegs = nbNeighSegs + 1;
          }
        }
      }
    }
    boolean check = false;
    if (nbNeighSegs != nbMySegs) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * @param isBoundaryElement the isBoundaryElement to set
   */
  public void setBoundaryElement(boolean isBoundaryElement) {
    // this.isBoundaryElement = isBoundaryElement;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#update()
   */
  @Override
  public void update() {
    // If this XFEMElement is initially splited, computes new integration
    // points and new degenerations
    // using new Integration Rule with class SplitGaussLegendreQuadrature
    // if (this.isUpdated && (this.isCohesiveCrackSplited() ||
    // this.isPartitioned()) && this.wasUpdated) {
    if (this.isUpdated && (this.isCohesiveCrackSplited() || this.isPartitioned()) && !this.wasUpdated) {
      Degeneration oldDg = super.getDegenerations().get(0);
      Material oldDgMaterial = oldDg.getMaterial();
      double oldDgThickness = ((PrescribedDegeneration) oldDg).getThickness();
      String originalLabel = oldDg.getOriginalLabel();

      IntegrationRule integrationRule = new SplitGaussLegendreQuadrature();
      integrationRule.setUpIntegrationPoints(this, this.getIntegrationOrder()[0]);

      Degeneration oldDegeneration = null;
      List<Double> previousKapaList = null;
      List<Double> kapaList = null;
      int indexOfDg = 0;
      if (this.isCohesiveCrackDirectionModified()) {
        previousKapaList = new ArrayList<Double>();
        kapaList = new ArrayList<Double>();
        ListIterator<Degeneration> oldDgs = this.getDegenerations().listIterator();
        while (oldDgs.hasNext()) {
          oldDegeneration = oldDgs.next();
          if (oldDegeneration.getRepresentation().getCm() instanceof CohesiveCrackConstModel) {
            HashMap<Object, Object> constitutiveVariable = oldDegeneration.getRepresentation()
                .getConstitutiveVariables();
            double previousKapa = ((CohesiveCrackConstModel) oldDegeneration.getRepresentation().getCm())
                .getPreviousKapa(constitutiveVariable);
            previousKapaList.add(previousKapa);
            double kapa = ((CohesiveCrackConstModel) oldDegeneration.getRepresentation().getCm())
                .getKapa(constitutiveVariable);
            kapaList.add(kapa);
          }
        }
      }

      if (((SplitGaussLegendreQuadrature) integrationRule).isComputedNewGaussPointOn2dDomain()) {
        this.getDegenerations().clear();
        // Computes new integration points for subtriangles on 2D domain
        List<IPoint3d> integrationPointsListOn2dDomainAbove = ((SplitGaussLegendreQuadrature) integrationRule)
            .getIntegrationPointsListOn2dDomain().get("IPsAboveCrack");
        List<Double> weightListOn2dDomainAbove = ((SplitGaussLegendreQuadrature) integrationRule)
            .getWeightListOn2dDomain().get("IPsWeightAbove");
        ListIterator<IPoint3d> integrationPointsOn2dDomainAbove = integrationPointsListOn2dDomainAbove.listIterator();
        ListIterator<Double> weightsOn2dDomainAbove = weightListOn2dDomainAbove.listIterator();
        int k = 1;
        while (integrationPointsOn2dDomainAbove.hasNext()) {
          Degeneration newDg = new XFEMPrescribedDegeneration();
          IPoint3d ip = (IPoint3d) integrationPointsOn2dDomainAbove.next();
          double w = (Double) weightsOn2dDomainAbove.next();
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getX());
          nc.setCsi2(ip.getY());
          representation.setNaturalcoords(nc);
          representation.setWeight(w);
          representation.setAnalysisModel(this.getAnalysisModel());
          // Sets standard constitutive model to degeneration
          representation.setCm(this.getConstitutiveModel());
          representation.init();
          newDg.setRepresentation(representation);
          newDg.setLabel("IP-" + k + "-ABOVE_CRACK");
          newDg.setOriginalLabel(originalLabel);
          ((PrescribedDegeneration) newDg).setMaterial(oldDgMaterial);
          ((PrescribedDegeneration) newDg).setThickness(oldDgThickness);
          ((XFEMPrescribedDegeneration) newDg).setPosition(1);
          this.getDegenerations().add(newDg);
          k++;
        }

        List<IPoint3d> integrationPointsListOn2dDomainBelow = ((SplitGaussLegendreQuadrature) integrationRule)
            .getIntegrationPointsListOn2dDomain().get("IPsBelowCrack");
        List<Double> weightListOn2dDomainBelow = ((SplitGaussLegendreQuadrature) integrationRule)
            .getWeightListOn2dDomain().get("IPsWeightBelow");
        ListIterator<IPoint3d> integrationPointsOn2dDomainBelow = integrationPointsListOn2dDomainBelow.listIterator();
        ListIterator<Double> weightsOn2dDomainBelow = weightListOn2dDomainBelow.listIterator();
        while (integrationPointsOn2dDomainBelow.hasNext()) {
          Degeneration newDg = new XFEMPrescribedDegeneration();
          IPoint3d ip = (IPoint3d) integrationPointsOn2dDomainBelow.next();
          double w = (Double) weightsOn2dDomainBelow.next();
          Representation representation = new Representation();
          INaturalCoords nc = new INaturalCoords();
          nc.setCsi1(ip.getX());
          nc.setCsi2(ip.getY());
          representation.setNaturalcoords(nc);
          representation.setWeight(w);
          representation.setAnalysisModel(this.getAnalysisModel());
          // Sets standard constitutive model to degeneration
          representation.setCm(this.getConstitutiveModel());
          representation.init();
          newDg.setRepresentation(representation);
          newDg.setLabel("IP-" + k + "-BELOW_CRACK");
          newDg.setOriginalLabel(originalLabel);
          ((PrescribedDegeneration) newDg).setMaterial(oldDgMaterial);
          ((PrescribedDegeneration) newDg).setThickness(oldDgThickness);
          ((XFEMPrescribedDegeneration) newDg).setPosition(-1);
          this.getDegenerations().add(newDg);
          k++;
        }
      }

      int j = this.getDegenerations().size() + 1;

      // Computes new integration points for crack segment on 1D domain
      ConstitutiveModel cohesiveCrackConstModel = null;
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackInterior) {
          cohesiveCrackConstModel = ((CrackInterior) enrItem).getMyConstitutiveModel();
        }
      }
      List<IPoint3d> integrationPointsListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getIntegrationPointsListOn1dDomainFor2dComputations();
      List<Double> weightListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getWeightListOn1dDomainFor2dComputations();
      ListIterator<IPoint3d> integrationPointsOn1dDomain = integrationPointsListOn1dDomain.listIterator();
      ListIterator<Double> weightsOn1dDomain = weightListOn1dDomain.listIterator();
      while (integrationPointsOn1dDomain.hasNext()) {
        Degeneration newDg = new XFEMPrescribedDegeneration();
        IPoint3d ip = (IPoint3d) integrationPointsOn1dDomain.next();
        double w = (Double) weightsOn1dDomain.next();
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getX());
        nc.setCsi2(ip.getY());
        representation.setNaturalcoords(nc);
        representation.setWeight(w);
        representation.setAnalysisModel(this.getAnalysisModel());
        // Sets the Cohesive Crack Constitutive Model to degeneration
        representation.setCm(cohesiveCrackConstModel);
        representation.init();
        representation.getCm().init(representation.getPreviousVariables(), representation.getConstitutiveVariables(),
            representation.getAnalysisModel(), oldDgMaterial);
        if (this.isCohesiveCrackDirectionModified() && !previousKapaList.isEmpty()) {
          ((CohesiveCrackConstModel) representation.getCm()).setPreviousKapa(previousKapaList.get(indexOfDg),
              representation.getConstitutiveVariables());
          ((CohesiveCrackConstModel) representation.getCm()).setKapa(kapaList.get(indexOfDg),
              representation.getConstitutiveVariables());
          indexOfDg = indexOfDg + 1;
        }
        newDg.setRepresentation(representation);
        newDg.setLabel("IP-" + j + "-ON_CRACK");
        newDg.setOriginalLabel(originalLabel);
        ((PrescribedDegeneration) newDg).setMaterial(oldDgMaterial);
        ((PrescribedDegeneration) newDg).setThickness(oldDgThickness);
        ((XFEMPrescribedDegeneration) newDg).setPosition(0);
        this.getDegenerations().add(newDg);
        j++;
      }
      this.setUpdated(false);
      this.setWasUpdated(true);
      this.setCohesiveCrackDirectionModified(false);

      // } else if (this.isUpdated && this.isCohesiveCrackOnEdge() &&
      // this.wasUpdated && !this.isPartitioned()) {
    } else if (this.isUpdated && this.isCohesiveCrackOnEdge() && !this.wasUpdated && !this.isPartitioned()) {

      Degeneration oldDg = super.getDegenerations().get(0);
      Material oldDgMaterial = oldDg.getMaterial();
      double oldDgThickness = ((PrescribedDegeneration) oldDg).getThickness();
      String originalLabel = oldDg.getOriginalLabel();

      IntegrationRule integrationRule = new SplitGaussLegendreQuadrature();
      integrationRule.setUpIntegrationPoints(this, this.getIntegrationOrder()[0]);

      List<Degeneration> newDegenerations2D = new ArrayList<Degeneration>(this.getDegenerations().size());
      ListIterator<Degeneration> oldDegenerations2D = this.getDegenerations().listIterator();

      // Computes new integration points on 2D domain
      int k = 1;
      int position = 1;
      String onAboveBelow = "-ABOVE_CRACK";
      if (!this.belongsToPositiveOmega()) {
        position = -1;
        onAboveBelow = "-BELOW_CRACK";
      }
      while (oldDegenerations2D.hasNext()) {
        Degeneration oldDg2D = oldDegenerations2D.next();
        Degeneration newDg2D = new XFEMPrescribedDegeneration();
        Representation representation = oldDg2D.getRepresentation();
        representation.setAnalysisModel(this.getAnalysisModel());
        // Sets standard constitutive model to degeneration
        representation.setCm(this.getConstitutiveModel());
        representation.init();
        newDg2D.setRepresentation(representation);
        newDg2D.setLabel("IP-" + k + onAboveBelow);
        newDg2D.setOriginalLabel(originalLabel);
        ((PrescribedDegeneration) newDg2D).setMaterial(oldDgMaterial);
        ((PrescribedDegeneration) newDg2D).setThickness(oldDgThickness);
        ((XFEMPrescribedDegeneration) newDg2D).setPosition(position);
        newDegenerations2D.add(newDg2D);
        k++;
      }

      this.getDegenerations().clear();
      this.getDegenerations().addAll(newDegenerations2D);

      // Computes new integration points for crack segment on 1D domain
      ConstitutiveModel cohesiveCrackConstModel = null;
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackInterior) {
          cohesiveCrackConstModel = ((CrackInterior) enrItem).getMyConstitutiveModel();
        }
      }
      List<IPoint3d> integrationPointsListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getIntegrationPointsListOn1dDomainFor2dComputations();
      List<Double> weightListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getWeightListOn1dDomainFor2dComputations();
      ListIterator<IPoint3d> integrationPointsOn1dDomain = integrationPointsListOn1dDomain.listIterator();
      ListIterator<Double> weightsOn1dDomain = weightListOn1dDomain.listIterator();
      while (integrationPointsOn1dDomain.hasNext()) {
        Degeneration newDg = new XFEMPrescribedDegeneration();
        IPoint3d ip = (IPoint3d) integrationPointsOn1dDomain.next();
        double w = (Double) weightsOn1dDomain.next();
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getX());
        nc.setCsi2(ip.getY());
        representation.setNaturalcoords(nc);
        representation.setWeight(w);
        representation.setAnalysisModel(this.getAnalysisModel());
        // Sets the Cohesive Crack Constitutive Model to degeneration
        representation.setCm(cohesiveCrackConstModel);
        representation.init();
        representation.getCm().init(representation.getPreviousVariables(), representation.getConstitutiveVariables(),
            representation.getAnalysisModel(), oldDgMaterial);
        newDg.setRepresentation(representation);
        newDg.setLabel("IP-" + k + "-ON_CRACK");
        newDg.setOriginalLabel(originalLabel);
        ((PrescribedDegeneration) newDg).setMaterial(oldDgMaterial);
        ((PrescribedDegeneration) newDg).setThickness(oldDgThickness);
        ((XFEMPrescribedDegeneration) newDg).setPosition(0);
        this.getDegenerations().add(newDg);
        k++;
      }
      this.setUpdated(false);
      this.setWasUpdated(true);
      // } else if (this.isUpdated && this.isCohesiveCrackOnNode() &&
      // this.wasUpdated && !this.isPartitioned()) {
    } else if (this.isUpdated && this.isCohesiveCrackOnNode() && !this.wasUpdated && !this.isPartitioned()) {
      Degeneration oldDg = super.getDegenerations().get(0);
      Material oldDgMaterial = oldDg.getMaterial();
      double oldDgThickness = ((PrescribedDegeneration) oldDg).getThickness();
      String originalLabel = oldDg.getOriginalLabel();

      IntegrationRule integrationRule = new SplitGaussLegendreQuadrature();
      integrationRule.setUpIntegrationPoints(this, this.getIntegrationOrder()[0]);

      List<Degeneration> newDegenerations2D = new ArrayList<Degeneration>(this.getDegenerations().size());
      ListIterator<Degeneration> oldDegenerations2D = this.getDegenerations().listIterator();

      // Computes new integration points on 2D domain
      int k = 1;
      int position = 1;
      String onAboveBelow = "-ABOVE_CRACK";
      if (!this.belongsToPositiveOmega()) {
        position = -1;
        onAboveBelow = "-BELOW_CRACK";
      }
      while (oldDegenerations2D.hasNext()) {
        Degeneration oldDg2D = oldDegenerations2D.next();
        Degeneration newDg2D = new XFEMPrescribedDegeneration();
        Representation representation = oldDg2D.getRepresentation();
        representation.setAnalysisModel(this.getAnalysisModel());
        // Sets standard constitutive model to degeneration
        representation.setCm(this.getConstitutiveModel());
        representation.init();
        newDg2D.setRepresentation(representation);
        newDg2D.setLabel("IP-" + k + onAboveBelow);
        newDg2D.setOriginalLabel(originalLabel);
        ((PrescribedDegeneration) newDg2D).setMaterial(oldDgMaterial);
        ((PrescribedDegeneration) newDg2D).setThickness(oldDgThickness);
        ((XFEMPrescribedDegeneration) newDg2D).setPosition(position);
        newDegenerations2D.add(newDg2D);
        k++;
      }

      this.getDegenerations().clear();
      this.getDegenerations().addAll(newDegenerations2D);

      // Computes new integration points for crack segment on 1D domain
      ConstitutiveModel cohesiveCrackConstModel = null;
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackInterior) {
          cohesiveCrackConstModel = ((CrackInterior) enrItem).getMyConstitutiveModel();
        }
      }
      List<IPoint3d> integrationPointsListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getIntegrationPointsListOn1dDomainFor2dComputations();
      List<Double> weightListOn1dDomain = ((SplitGaussLegendreQuadrature) integrationRule)
          .getWeightListOn1dDomainFor2dComputations();
      ListIterator<IPoint3d> integrationPointsOn1dDomain = integrationPointsListOn1dDomain.listIterator();
      ListIterator<Double> weightsOn1dDomain = weightListOn1dDomain.listIterator();
      while (integrationPointsOn1dDomain.hasNext()) {
        Degeneration newDg = new XFEMPrescribedDegeneration();
        IPoint3d ip = (IPoint3d) integrationPointsOn1dDomain.next();
        double w = (Double) weightsOn1dDomain.next();
        Representation representation = new Representation();
        INaturalCoords nc = new INaturalCoords();
        nc.setCsi1(ip.getX());
        nc.setCsi2(ip.getY());
        representation.setNaturalcoords(nc);
        representation.setWeight(w);
        representation.setAnalysisModel(this.getAnalysisModel());
        // Sets the Cohesive Crack Constitutive Model to degeneration
        representation.setCm(cohesiveCrackConstModel);
        representation.init();
        representation.getCm().init(representation.getPreviousVariables(), representation.getConstitutiveVariables(),
            representation.getAnalysisModel(), oldDgMaterial);
        newDg.setRepresentation(representation);
        newDg.setLabel("IP-" + k + "-ON_CRACK");
        newDg.setOriginalLabel(originalLabel);
        ((PrescribedDegeneration) newDg).setMaterial(oldDgMaterial);
        ((PrescribedDegeneration) newDg).setThickness(oldDgThickness);
        ((XFEMPrescribedDegeneration) newDg).setPosition(0);
        this.getDegenerations().add(newDg);
        k++;
      }

      this.setUpdated(false);
      this.setWasUpdated(true);
    } else {
      super.update();
    }

  }

  /**
   * Makes segments from the edges of this XFEMElement and returns a List
   * holding these segments. The segments are defined by each node from
   * incidence and its next neighbor computed in ccw direction.
   * 
   * @return A List holding segments created from the edges of this XFEMElement.
   */
  public List<Segment> getSegmentedEdges() {
    List<Segment> segments = new ArrayList<Segment>();

    List<IPoint3d> pts = new ArrayList<IPoint3d>();
    ListIterator<ElementNode> incid = this.getIncidence().listIterator();
    while (incid.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) incid.next();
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

  /**
   * Makes segments from the edges of this XFEMElement and returns a List
   * holding these segments. The segments are defined by each corner node from
   * incidence and next corner node computed in ccw direction.
   * 
   * @return A List holding segments created from the edges of this XFEMElement.
   */
  public abstract List<Segment> getSegmentedEdgesCorners();

  /**
   * Gets the edge's incidence in which is located the provided crack tip.
   * 
   * @param cTip The provided crack tip.
   * @return A list holding the nodes that composes the element edge on which is
   *         located the provided crack tip.
   */
  public List<XFEMElementNode> getTipEdgeIncidence(CrackTip cTip) {
    List<XFEMElementNode> nodesList = new ArrayList<XFEMElementNode>();
    IPoint3d cTipPoint = null;
    boolean isCloseToNode = false;
    if (cTip.isOnElementEdge()) {
      cTipPoint = new IPoint3d(cTip.getTip().getCoordinates(0), cTip.getTip().getCoordinates(1));
      int i = 0;
      int index = 0;
      boolean found = false;
      ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();
      while (segs.hasNext() && !found) {
        i = i + 1;
        Segment seg = (Segment) segs.next();
        if (seg.on(cTipPoint)) {
          index = i;
          found = true;
        }
      }
      if (found) {
        String[][] nodeLabels = this.getFacesIncidenceArray();
        for (int j = 0; j < nodeLabels.length; j++) {
          String labelNode = nodeLabels[index - 1][j];
          ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if (labelNode.equals(node.getNode().getLabel())) {
              nodesList.add(node);
            }
          }
        }
      } else if (!found) {
        // The crack tip is close to node
        isCloseToNode = true;
      }
    }
    if (cTip.isOnNode() || isCloseToNode) {
      cTipPoint = new IPoint3d(cTip.getTipSegment().getSecondPoint().getX(),
          cTip.getTipSegment().getSecondPoint().getY());
      Vertice crTip = new Vertice();
      crTip.setCoordinates(cTipPoint.getX(), cTipPoint.getY());

      XFEMElementNode pickedNode = null;
      ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
      while (nodes.hasNext()) {
        XFEMElementNode node = (XFEMElementNode) nodes.next();
        if (crTip.isOn(node)) {
          pickedNode = node;
        }
      }
      if (pickedNode == null) {
        double smallestDist = Double.POSITIVE_INFINITY;
        nodes = this.getIncidence().listIterator();
        while (nodes.hasNext()) {
          XFEMElementNode node = (XFEMElementNode) nodes.next();
          double currentDist = cTipPoint.distance(node.getNode().getPoint());
          if (currentDist < smallestDist) {
            smallestDist = currentDist;
            pickedNode = node;
          }
        }
      }
      int count = pickedNode.getElementsThatIbelongTo().size();

      if (count == 2) {
        int i = 0;
        int index = 0;
        boolean found = false;
        ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();
        while (segs.hasNext() && !found) {
          i = i + 1;
          Segment seg = (Segment) segs.next();
          if (seg.on(cTipPoint)) {
            index = i;
            found = true;
          }
        }
        String[][] nodeLabels = this.getFacesIncidenceArray();
        for (int j = 0; j < nodeLabels.length; j++) {
          String labelNode = nodeLabels[index - 1][j];
          nodes = this.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if (labelNode.equals(node.getNode().getLabel())) {
              nodesList.add(node);
            }
          }
        }
      } else if (count > 2) {
        nodesList.add(pickedNode);
        int i = 0;
        int index = 0;
        boolean found = false;
        ListIterator<Segment> segs = this.getSegmentedEdgesCorners().listIterator();
        while (segs.hasNext() && !found) {
          i = i + 1;
          Segment seg = (Segment) segs.next();
          if (seg.on(cTipPoint)) {
            index = i;
            found = true;
          }
        }
        if (found) {
          String[][] nodeLabels = this.getFacesIncidenceArray();
          for (int j = 0; j < nodeLabels.length; j++) {
            String labelNode = nodeLabels[index - 1][j];
            nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (labelNode.equals(node.getNode().getLabel()) && !nodesList.contains(node)) {
                nodesList.add(node);
              }
            }
          }
        }
      }

    }
    return nodesList;
  }

  /*
   * (non-Javadoc)
   * 
   * @see
   * br.ufmg.dees.insane.model.femModel.element.Element#addNode(br.ufmg.dees
   * .insane.model.femModel.node.Node)
   */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  @Override
  public void addNode(Node a) {
    // TODO Auto-generated method stub
    HashMap hm1 = a.getNodeValues();
    HashMap hm2 = (HashMap) hm1.get(XFEMElementNode.XFEM_NODE_VALUES);
    ArrayList<XFEMElement> value = (ArrayList<XFEMElement>) hm2.get(XFEMElementNode.ELEMENTS_THAT_I_BELONG_TO);
    value.add(this);
    XFEMElementNode nd = new XFEMElementNode(a);
    this.getIncidence().add(nd);
  }

  /**
   * Partitions split elements and tip elements into sub-triangles for numerical
   * integration of the weak form. For computational cost, these sub-triangles
   * are already defined in local coord. system of the parent 3 noded triangle
   * element.
   * 
   * @return A List holding the coordinates of sub-triangles in local coord.
   *         system.
   */
  public abstract List<List<IPoint3d>> partitionMySelfInLocalCoords();

  /**
   * Partitions split elements and tip elements into sub-triangles for numerical
   * integration of the weak form. In this method, these sub-triangles are
   * defined in global coord. system.
   * 
   * @return A List holding the coordinates of sub-triangles in global coord.
   *         system.
   */
  public abstract Map<String, List<List<IPoint3d>>> partitionMySelfInGlobalCoords();

  /**
   * Transforms the coordinates of a provided cartesian point to natural
   * coordinates.
   * 
   * @param cartesianPoint The provided point in cartesian coordinates.
   * @return The local coordinates for provided point that belongs to this
   *         element.
   */
  public abstract IPoint3d cartesianCoordsToNaturalCoords(IPoint3d cartesianPoint);

  /**
   * Transforms the coordinates of a provided natural point to cartesian
   * coordinates.
   * 
   * @param naturalPoint The provided point in natural coordinates.
   * @return The cartesian coordinates for a provided point that belongs to this
   *         element.
   */
  public abstract IPoint3d naturalCoordsToCartesianCoords(IPoint3d naturalPoint);

  /**
   * Gets the number of standard degrees of freedom associated with this
   * element.
   * 
   * @return The number of standard degrees of freedom associated with this
   *         element.
   */
  public int getNumberOfStandardDOFs() {
    return (this.getAnalysisModel().getDominion() * this.getNbNodes());
  }

  /**
   * Gets the number of additional degrees of freedom associated with this
   * element when it is enriched.
   * 
   * @return The number of additional degrees of freedom associated with this
   *         element.
   */
  public int getNumberOfEnrichedDOFs() {
    int count = 0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.getIsEnriched() && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        count += 1;
      }
    }
    return (this.getAnalysisModel().getDominion() * count);
  }

  /**
   * If this element is splited by a cohesive crack, gets the normal and
   * tangential displacements associated with cohesive crack surfaces separation
   * at provided point ([[u]]). The normal and tangential displacements are
   * computed in a local system coordinates relative to normal and tangencial
   * direction, respectively, of crack surface. This method is valid only for
   * cohesive crack constitutive model computations.
   * 
   * @param gaussPoint gaussPoint
   * @return The normal and tangential displacements associated with cohesive
   *         crack surfaces separation at provided point.
   */
  public IVector getCohesiveCrackDisplacementsAt(Degeneration gaussPoint) {

    IVector localCrackDisplacements = new IVector(2);

    if (this.isCohesiveCrackSplited || this.isCohesiveCrackOnEdge()) {
      IMatrix uAboveCrack = this.getCohesiveCrackDisplacementsAboveCrackAt(gaussPoint);
      IMatrix uBelowCrack = this.getCohesiveCrackDisplacementsBelowCrackAt(gaussPoint);

      double ux = uAboveCrack.getElement(0, 0) - uBelowCrack.getElement(0, 0);
      double uy = uAboveCrack.getElement(1, 1) - uBelowCrack.getElement(1, 1);

      IVector dx = new IVector(2);
      IVector dy = new IVector(2);
      dx.zero();
      dy.zero();
      dx.setElement(0, ux);
      dy.setElement(1, uy);

      // Computes [[Dn]] and [Dt]] in crack reference coordinates (n =
      // normal direction; t = tangential direction)
      CrackTip crackTip = null;
      ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackTip) {
          crackTip = (CrackTip) enrItem;
        }
      }
      IVector normal = this.getMyCrackNormalVector();
      if (normal == null) {
        normal = crackTip.getNormalCrackVector();
      }
      IVector tangent = new IVector(2);
      tangent.setElement(0, normal.getElement(1));
      tangent.setElement(1, -normal.getElement(0));

      double localCrackEnrichedDn = dx.dot(normal) + dy.dot(normal);
      double localCrackEnrichedDt = dx.dot(tangent) + dy.dot(tangent);
      localCrackDisplacements.setElement(0, localCrackEnrichedDn);
      localCrackDisplacements.setElement(1, localCrackEnrichedDt);
    }
    return localCrackDisplacements;
  }

  /**
   * @param gaussPoint gaussPoint
   * @return matrix
   */
  public IMatrix getCohesiveCrackDisplacementsAboveCrackAt(Degeneration gaussPoint) {
    XFEMPrescribedDegeneration dg = (XFEMPrescribedDegeneration) gaussPoint;
    IMatrix cartesianNodalCoordsMatrix = this.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector standShapeFunctions = this.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    IMatrix shapeFunctions = new IMatrix(2, 2 * standShapeFunctions.getSize());
    for (int j = 0; j < standShapeFunctions.getSize(); j++) {
      shapeFunctions.setElement(0, (2 * j), standShapeFunctions.getElement(j));
      shapeFunctions.setElement(1, (2 * j) + 1, standShapeFunctions.getElement(j));
    }
    IMatrix enrichedShapeFunctions = ((CohesiveCrackProblemDriver) this.getMyProblemDriver())
        .getEnrichedNmatrixAboveCrack(gaussPoint, this);

    shapeFunctions.followedByAtRight(enrichedShapeFunctions);

    IMatrix displacements = new IMatrix(this.getNumberOfStandardDOFs() + this.getNumberOfEnrichedDOFs(), 2);

    // Computes [[Dx]] and [[Dy]] at provided point in local system
    // coordinates relative to element.
    int k = 0;
    int n = 0;
    int m = 0;

    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        n = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
      } else {
        n = node.getNumberOfDegreesOfFreedom();
      }

      DoublePointValues displacs = (DoublePointValues) node.getNode().getNodeValues(Node.STATE_VARIABLE);
      ArrayList<Double> displacems = displacs.getDoublePointValue();
      for (int i = 0; i < n; i++) {
        displacements.setElement(k, 0, displacems.get(i));
        i++;
        k++;
        displacements.setElement(k, 1, displacems.get(i));
      }
      k++;
    }

    nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        n = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        m = node.getNodeValues("STANDARD_DOF_LABELS").getSize() + node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
        DoublePointValues displacs = (DoublePointValues) node.getNode().getNodeValues(Node.STATE_VARIABLE);
        ArrayList<Double> displacems = displacs.getDoublePointValue();
        for (int j = n; j < m; j++) {
          displacements.setElement(k, 0, displacems.get(j));
          j++;
          k++;
          displacements.setElement(k, 1, displacems.get(j));
        }
        k++;
      }
    }

    shapeFunctions.mul(displacements);
    return shapeFunctions;
  }

  /**
   * @param gaussPoint gaussPoint
   * @return matrix
   */
  public IMatrix getCohesiveCrackDisplacementsBelowCrackAt(Degeneration gaussPoint) {
    XFEMPrescribedDegeneration dg = (XFEMPrescribedDegeneration) gaussPoint;
    IMatrix cartesianNodalCoordsMatrix = this.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector standShapeFunctions = this.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    IMatrix shapeFunctions = new IMatrix(2, 2 * standShapeFunctions.getSize());
    for (int j = 0; j < standShapeFunctions.getSize(); j++) {
      shapeFunctions.setElement(0, (2 * j), standShapeFunctions.getElement(j));
      shapeFunctions.setElement(1, (2 * j) + 1, standShapeFunctions.getElement(j));
    }
    IMatrix enrichedShapeFunctions = ((CohesiveCrackProblemDriver) this.getMyProblemDriver())
        .getEnrichedNmatrixBelowCrack(gaussPoint, this);

    shapeFunctions.followedByAtRight(enrichedShapeFunctions);

    IMatrix displacements = new IMatrix(this.getNumberOfStandardDOFs() + this.getNumberOfEnrichedDOFs(), 2);

    // Computes [[Dx]] and [[Dy]] at provided point in local system
    // coordinates relative to element.
    int k = 0;
    int n = 0;
    int m = 0;

    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        n = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
      } else {
        n = node.getNumberOfDegreesOfFreedom();
      }

      DoublePointValues displacs = (DoublePointValues) node.getNode().getNodeValues(Node.STATE_VARIABLE);
      ArrayList<Double> displacems = displacs.getDoublePointValue();
      for (int i = 0; i < n; i++) {
        displacements.setElement(k, 0, displacems.get(i));
        i++;
        k++;
        displacements.setElement(k, 1, displacems.get(i));
      }
      k++;
    }

    nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
        n = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
        m = node.getNodeValues("STANDARD_DOF_LABELS").getSize() + node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
        DoublePointValues displacs = (DoublePointValues) node.getNode().getNodeValues(Node.STATE_VARIABLE);
        ArrayList<Double> displacems = displacs.getDoublePointValue();
        for (int j = n; j < m; j++) {
          displacements.setElement(k, 0, displacems.get(j));
          j++;
          k++;
          displacements.setElement(k, 1, displacems.get(j));
        }
        k++;
      }
    }

    shapeFunctions.mul(displacements);
    return shapeFunctions;
  }

  /**
   * If this element is splited by a cohesive crack, gets the normal and
   * tangential displacements associated with cohesive crack surfaces separation
   * at provided point ([[u]]). The normal and tangential displacements are
   * computed in a local system coordinates relative to normal and tangencial
   * direction, respectively, of crack surface. This method is valid only for
   * cohesive crack constitutive model computations.
   * 
   * @param aPoint The provided point located at crack line domain (provided in
   *          local coordinates of this element).
   * @return The normal and tangential displacements associated with cohesive
   *         crack surfaces separation at provided point.
   */
  @SuppressWarnings("static-access")
  public IVector getCohesiveCrackDisplacementsAt(IPoint3d aPoint) {
    double[] point = new double[2];
    point[0] = aPoint.getX();
    point[1] = aPoint.getY();
    IVector shapeFunctions = this.getShape().getShapeFunction(point, null);
    int j = 0;

    // Computes [[Dx]] and [[Dy]] at provided point in local system
    // coordinates relative to element.
    double localElementEnrichedDx = 0.0;
    double localElementEnrichedDy = 0.0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      if (node.getIsEnriched()) {
        DoublePointValues displacements = (DoublePointValues) node.getNodeValues(node.STATE_VARIABLE);
        ArrayList<Double> displacems = displacements.getDoublePointValue();
        int initCount = node.getNumberOfStandardDOFs();
        localElementEnrichedDx += shapeFunctions.getElement(j) * displacems.get(initCount);
        localElementEnrichedDy += shapeFunctions.getElement(j) * displacems.get(initCount + 1);
      }
      j++;
    }

    // Computes [[Dn]] and [Dt]] in crack reference coordinates (n = normal
    // direction; t = tangential direction)
    CrackInterior crackInt = null;
    ListIterator<EnrichmentItem> enrItems = this.getEnrichmentItemList().listIterator();
    while (enrItems.hasNext()) {
      EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
      if (enrItem instanceof CrackInterior) {
        crackInt = (CrackInterior) enrItem;
      }
    }
    int lastIndex = crackInt.getMyTips().size() - 1;
    CrackTip cTip = crackInt.getMyTips().get(lastIndex);
    // IMatrix t = new IMatrix(2, 2);

    IVector n = this.getMyCrackNormalVector();
    if (n == null) {
      n = cTip.getNormalCrackVector();
    }
    double nx = n.getElement(0);
    double ny = n.getElement(1);
    double tx = n.getElement(1);
    double ty = -1.0 * n.getElement(0);

    double localCrackEnrichedDt = tx * localElementEnrichedDx + ty * localElementEnrichedDy;
    double localCrackEnrichedDn = nx * localElementEnrichedDx + ny * localElementEnrichedDy;

    IVector localCrackDisplacements = new IVector(2);
    localCrackDisplacements.setElement(0, localCrackEnrichedDn);
    localCrackDisplacements.setElement(1, localCrackEnrichedDt);

    return localCrackDisplacements;
  }

  /**
   * Returns true if this XFEMElement is splited by a cohesive crack and false
   * if it isn't.
   * 
   * @return the isCohesiveCrackSplited
   */
  public boolean isCohesiveCrackSplited() {
    return isCohesiveCrackSplited;
  }

  /**
   * Sets true to isCohesiveCrack member if this XFEMElement is splited by a
   * cohesive crack and false if it isn't.
   * 
   * @param isCohesiveCrackSplited the isCohesiveCrackSplited to set
   */
  public void setCohesiveCrackSplited(boolean isCohesiveCrackSplited) {
    this.isCohesiveCrackSplited = isCohesiveCrackSplited;
  }

  /**
   * @return the cohesiveCrackOnEdge
   */
  public boolean isCohesiveCrackOnEdge() {
    return cohesiveCrackOnEdge;
  }

  /**
   * @param cohesiveCrackOnEdge the cohesiveCrackOnEdge to set
   */
  public void setCohesiveCrackOnEdge(boolean cohesiveCrackOnEdge) {
    this.cohesiveCrackOnEdge = cohesiveCrackOnEdge;
  }

  /**
   * @return the cohesiveCrackOnNode
   */
  public boolean isCohesiveCrackOnNode() {
    return cohesiveCrackOnNode;
  }

  /**
   * @param cohesiveCrackOnNode the cohesiveCrackOnNode to set
   */
  public void setCohesiveCrackOnNode(boolean cohesiveCrackOnNode) {
    this.cohesiveCrackOnNode = cohesiveCrackOnNode;
  }

  /**
   * @return the omegaPositive
   */
  public boolean isOmegaPositive() {
    return omegaPositive;
  }

  /**
   * @param omegaPositive the omegaPositive to set
   */
  public void setOmegaPositive(boolean omegaPositive) {
    this.omegaPositive = omegaPositive;
  }

  /**
   * @return the omegaComputed
   */
  public boolean isOmegaComputed() {
    return omegaComputed;
  }

  /**
   * @param omegaComputed the omegaComputable to set
   */
  public void setOmegaComputed(boolean omegaComputed) {
    this.omegaComputed = omegaComputed;
  }

  /**
   * @return the isCohesiveCrackDirectionModified
   */
  public boolean isCohesiveCrackDirectionModified() {
    return isCohesiveCrackDirectionModified;
  }

  /**
   * @param isCohesiveCrackDirectionModified the
   *          isCohesiveCrackDirectionModified to set
   */
  public void setCohesiveCrackDirectionModified(boolean isCohesiveCrackDirectionModified) {
    this.isCohesiveCrackDirectionModified = isCohesiveCrackDirectionModified;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.ParametricElement#
   * getStateVariables()
   */
  @Override
  public double[] getStateVariables() {
    // TODO Auto-generated method stub
    double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];

    if (this.isEnriched()) {
      ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
      int j = 0;
      while (nodes.hasNext()) {
        int k = 0;
        ElementNode elmNode = (ElementNode) nodes.next();
        Node node = elmNode.getNode();
        PointValues pv = null;
        if (!node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && !node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          pv = node.getNodeValues(Node.DOF_LABELS);
        } else {
          pv = node.getNodeValues("STANDARD_DOF_LABELS");
        }
        for (int i = 0; i < pv.getSize(); i++) {
          elmNodeStateVariables[k + j] = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
          k++;
        }
        j = (j + pv.getSize());
      }

      nodes = this.getIncidence().listIterator();
      while (nodes.hasNext()) {
        int k = 0;
        ElementNode elmNode = (ElementNode) nodes.next();
        Node node = elmNode.getNode();
        int initialCount = 0;
        int finalCount = 0;
        if (node.nodeValuesContainsKey("STANDARD_DOF_LABELS") && node.nodeValuesContainsKey("ENRICHED_DOF_LABELS")) {
          initialCount = node.getNodeValues("STANDARD_DOF_LABELS").getSize();
          finalCount = initialCount + node.getNodeValues("ENRICHED_DOF_LABELS").getSize();
        }
        for (int i = initialCount; i < finalCount; i++) {
          elmNodeStateVariables[k + j] = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
          k++;
        }
        j = (j + initialCount);
      }
    } else {
      elmNodeStateVariables = super.getStateVariables();
    }

    return (elmNodeStateVariables);
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.element.Element#
   * getPointInternalVariables
   * (br.ufmg.dees.insane.materialMedia.degeneration.Degeneration)
   */
  @Override
  public IVector getPointInternalVariables(Degeneration dg) {
    // TODO Auto-generated method stub
    IVector displ = new IVector(this.getStateVariables());
    IMatrix matrixB = null;
    if (this.isEnriched()) {
      IMatrix matrixBu = ((CohesiveCrackProblemDriver) this.getProblemDriver()).getStandardBmatrixAt(dg, this);
      IMatrix matrixBa = ((CohesiveCrackProblemDriver) this.getProblemDriver()).getEnrichedBmatrixAt(dg, this);
      matrixBu.followedByAtRight(matrixBa);
      matrixB = matrixBu;
    } else {
      matrixB = ((CohesiveCrackProblemDriver) this.getProblemDriver()).getStandardBmatrixAt(dg, this);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    return (matrixB.mul(displ));
  }

  /** {@inheritDoc} */
  public IVector getPointInternalVariables(double[] a) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    // IMatrix t =
    // this.getAnalysisModel().getTransformationMatrix(this.getShape().getDerivedShapeFunction(a,
    // c), c);
    IMatrix matrixB;
    if (this.getAnalysisModel() instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) this.getAnalysisModel())
          .getLocalCoords(this.getAnalysisModel().getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) this.getAnalysisModel()).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl),
          ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl), bs.getDerivedShapeFunction(a, cl),
          bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      if (this.isEnriched()) {
        IMatrix matrixBu = this.getAnalysisModel().getInternalVariablesOperator(
            this.getShape().getDerivedShapeFunction(a, c), this.getShape().getSecondDerivedShapeFunction(a, c),
            this.getShape().getShapeFunction(a, c), c);
        IMatrix matrixBa = ((CohesiveCrackProblemDriver) this.getProblemDriver()).getEnrichedBmatrixAt(a, this);
        matrixBu.followedByAtRight(matrixBa);
        matrixB = matrixBu;
      } else {
        matrixB = this.getAnalysisModel().getInternalVariablesOperator(this.getShape().getDerivedShapeFunction(a, c),
            this.getShape().getSecondDerivedShapeFunction(a, c), this.getShape().getShapeFunction(a, c), c);
      }
    }
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    // return (matrixB.mul(t.mul(displ)));
    return (matrixB.mul(displ));
  }

  /**
   * @param enrItem enrItem
   * @return area above
   */
  public abstract double computeAreaAboveEnrItem(EnrichmentItem enrItem);

  /**
   * @param tip tip
   * @return list
   */
  public List<XFEMElement> getCrackTipElementNeighborsCrossedBy(CrackTip tip) {
    List<XFEMElement> listOfElms = new ArrayList<XFEMElement>();

    IPoint3d p1 = new IPoint3d(((Vertice) tip.getMyGeometry()).getCoordinates(0),
        ((Vertice) tip.getMyGeometry()).getCoordinates(1));

    IVector normalDirection = tip.getNormalCrackVector();
    if (normalDirection == null) {
      listOfElms = this.getMyNeighbors();
    } else {
      IPoint3d tgDirection = new IPoint3d(normalDirection.getElement(1), -normalDirection.getElement(0));

      double a = tgDirection.getX();
      double b = tgDirection.getY();

      double x1 = p1.getX();
      double y1 = p1.getY();

      double l = 3.0 * Math.sqrt(this.getMyArea());

      double x2 = x1 + a * l;
      double y2 = y1 + b * l;

      IPoint3d p2 = new IPoint3d(x2, y2);

      Segment segment = new Segment();
      segment.setFirstPoint(p1);
      segment.setSecondPoint(p2);
      segment.setVector(tgDirection);

      boolean foundNeighbor1 = false;
      int numberOfIntersectionPoints1 = 0;
      XFEMElement neighbor1 = null;

      List<XFEMElement> myNeighbors1 = this.getMyNeighbors();
      ListIterator<XFEMElement> neighbors1 = myNeighbors1.listIterator();
      while (neighbors1.hasNext() && !foundNeighbor1) {
        neighbor1 = neighbors1.next();
        List<Segment> mySegs1 = neighbor1.getSegmentedEdges();
        ListIterator<Segment> segs1 = mySegs1.listIterator();
        while (segs1.hasNext()) {
          Segment seg1 = segs1.next();
          if (seg1.intersects(segment)) {
            numberOfIntersectionPoints1 = numberOfIntersectionPoints1 + 1;
          }
        }
        if (numberOfIntersectionPoints1 > 1) {
          foundNeighbor1 = true;
          listOfElms.add(neighbor1);
        }
      }

      /* boolean foundNeighbor2 = false; */
      boolean foundSegment2 = false;
      XFEMElement neighbor2 = null;

      List<XFEMElement> myNeighbors2 = neighbor1.getMyNeighbors();
      ListIterator<XFEMElement> neighbors2 = myNeighbors2.listIterator();
      while (neighbors2.hasNext() /* && !foundNeighbor2 */) {
        neighbor2 = neighbors2.next();
        if (!neighbor2.equals(this)) {
          List<Segment> mySegs2 = neighbor2.getSegmentedEdges();
          ListIterator<Segment> segs2 = mySegs2.listIterator();
          while (segs2.hasNext() && !foundSegment2) {
            Segment seg2 = segs2.next();
            if (seg2.intersects(segment)) {
              foundSegment2 = true;
              /* foundNeighbor2 = true; */
              listOfElms.add(neighbor2);
            }
          }
        }
        foundSegment2 = false;
      }

    }
    return listOfElms;
  }

  /**
   * @return the wasUpdated
   */
  public boolean wasUpdated() {
    return wasUpdated;
  }

  /**
   * @param wasUpdated the wasUpdated to set
   */
  public void setWasUpdated(boolean wasUpdated) {
    this.wasUpdated = wasUpdated;
  }

  /**
   * @param enrItem enrItem
   * @param model model
   */
  public void setEnrichmentForAllMyNodes(EnrichmentItem enrItem, XFemModel model) {
    if (model.getCrackPropagation() instanceof CohesiveCrackPropagation) {
      if (enrItem instanceof CrackInterior) {
        ListIterator<CrackTip> tips = ((CrackInterior) enrItem).getMyTips().listIterator();
        while (tips.hasNext()) {
          CrackTip tip = (CrackTip) tips.next();
          if (!tip.isStillInTipElement()) {
            // Enriches all non-enriched nodes that belongs to this
            // XFEMElement
            ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
            while (nodes.hasNext()) {
              XFEMElementNode node = (XFEMElementNode) nodes.next();
              if (node.getIsEnriched()) {
                node.isEnrichedWith(enrItem, model);
              }
            }
          }
        }
      }
    }
  }

  /**
   * Returns true if this Element belongs to region of the body where Heaviside
   * Function is non-zero.
   * 
   * @return True if this Element belongs to region of the body where Heaviside
   *         Function is non-zero
   */
  public boolean belongsToPositiveOmega() {
    boolean answer = false;
    if ((this.isEnrichable() || this.isEnriched()) && (!this
        .isCohesiveCrackSplited() /*
                                   * && ! this . isCohesiveCrackOnEdge ( )
                                   */)) {
      if (this.isOmegaComputed()) {
        if (this.isOmegaPositive()) {
          answer = true;
        }
      } else {
        XFEMElementNode enrichedNode = null;
        int count1 = 0;
        ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
        while (nodes.hasNext()) {
          XFEMElementNode node = (XFEMElementNode) nodes.next();
          if (node.getIsEnriched() || node.isEnrichable()) {
            enrichedNode = node;
            int phiNode = node.getPosition();
            if (phiNode == 1) {
              count1 = count1 + 1;
            }
          }
        }
        if (count1 > 0) {
          answer = true;
        } else {
          // Crack point and cracked surface normal vector
          double[] point = new double[3];
          double[] normal = new double[3];
          CrackInterior cInt = (CrackInterior) enrichedNode.getEnrichmentItemListOfNode().get(0);
          CrackTip cTip = cInt.getMyTips().get(0);
          IPoint3d oldTip = cTip.getTipSegment().getFirstPoint();
          point[0] = oldTip.getX();
          point[1] = oldTip.getY();
          point[2] = oldTip.getZ();
          IVector cartNormal = this.getMyCrackNormalVector();
          if (cartNormal == null) {
            cartNormal = cTip.getNormalCrackVector();
          }
          normal[0] = cartNormal.getElement(0);
          normal[1] = cartNormal.getElement(1);
          normal[2] = 0.0;

          int count2 = 0;
          int count3On = 0;
          int count3Above = 0;
          int count3Below = 0;
          PiecewiseLinear pwl = (PiecewiseLinear) cInt.getMyGeometry();
          nodes = this.getIncidence().listIterator();
          while (nodes.hasNext()) {
            XFEMElementNode node = (XFEMElementNode) nodes.next();
            if ((node.getIsEnriched() || node.isEnrichable()) && (node.getPosition() == 2)) {
              int position = pwl.getPositionComparedTo(node.getPoint(), point, normal);
              node.setPosition(position);
              if (node.getPosition() == 1) {
                count2 = count2 + 1;
              }
            } else if ((node.getIsEnriched() || node.isEnrichable()) && (node.getPosition() == 0)) {
              count3On = count3On + 1;
            } else if (!node.getIsEnriched() && !node.isEnrichable()) {
              int position = pwl.getPositionComparedTo(node.getPoint(), point, normal);
              if (position == 1) {
                count3Above = count3Above + 1;
              } else if (position == -1) {
                count3Below = count3Below + 1;
              }
            }
          }
          if (count3On == 0 && (count2 > 0 || count3Above > count3Below)) {
            answer = true;
          } else if (count3On > 0 && count3Above > count3Below) {
            answer = true;
          }
        }
        this.setOmegaComputed(true);
        this.setOmegaPositive(answer);
      }
    }
    return answer;
  }

  /**
   * Gets the ElementNode that belongs to this Element closest to provided
   * point.
   * 
   * @param point The provided point
   * @return The ElementNode that belongs to this Element closest to provided
   *         point.
   */
  public XFEMElementNode getNodeClosestTo(IPoint3d point) {
    XFEMElementNode closestNode = null;
    double distanceOfReference = 1.0e50;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      IPoint3d nodePoint = node.getNode().getPoint();
      double distance = point.distance(nodePoint);
      if (distance < distanceOfReference) {
        distanceOfReference = distance;
        closestNode = node;
      }
    }
    return closestNode;
  }

  /**
   * Gets the corner nodes of this element.
   * 
   * @return A list of corner nodes of this element.
   */
  public abstract List<XFEMElementNode> getMyCorners();

  /**
   * Return the number of degress of freedom of this Element.
   * 
   * @return The number of degrees of freedom.
   */
  public int getNumberOfDegreesOfFreedom() {
    ListIterator<ElementNode> nds = this.getIncidence().listIterator();
    int ndf = 0;
    while (nds.hasNext()) {
      Node node = (Node) nds.next();
      ndf += node.getNumberOfDegreesOfFreedom();
    }
    return ndf;
  }

  /**
   * Gets the first point of the crack line segment that splits this element.
   * 
   * @return The first point of the crack line segment that splits this element
   */
  public IPoint3d getMyCrackFirstPoint() {
    return myCrackFirstPoint;
  }

  /**
   * Sets the first point of the crack line segment that splits this element.
   * 
   * @param myCrackFirstPoint The provided point
   */
  public void setMyCrackFirstPoint(IPoint3d myCrackFirstPoint) {
    this.myCrackFirstPoint = myCrackFirstPoint;
  }

  /**
   * Gets the second point of the crack line segment that splits this element.
   * 
   * @return The second point of the crack line segment that splits this element
   */
  public IPoint3d getMyCrackSecondPoint() {
    return myCrackSecondPoint;
  }

  /**
   * Sets the second point of the crack line segment that splits this element.
   * 
   * @param myCrackSecondPoint The provided point
   */
  public void setMyCrackSecondPoint(IPoint3d myCrackSecondPoint) {
    this.myCrackSecondPoint = myCrackSecondPoint;
  }

  /**
   * Gets the normal vector of the crack line segment that splits this element.
   * 
   * @return The normal vector of the crack line segment that splits this
   *         element
   */
  public IVector getMyCrackNormalVector() {
    return myCrackNormalVector;
  }

  /**
   * Sets the normal vector of the crack line segment that splits this element.
   * 
   * @param myCrackNormalVector the provided normal vector
   */
  public void setMyCrackNormalVector(IVector myCrackNormalVector) {
    this.myCrackNormalVector = myCrackNormalVector;
  }

  /**
   * @return true or false
   */
  public boolean isPartitioned() {
    return isPartitioned;
  }

  /**
   * @param isPartitioned true or false
   */
  public void setPartitioned(boolean isPartitioned) {
    this.isPartitioned = isPartitioned;
  }

  /**
   * Returns true if this XFEMElement has one of its nodes inside provided
   * circle at least. The circle is defined by provided center and radius.
   * 
   * @param center The provided center of the circle.
   * @param radius The provided radius of the circle.
   * @return True if this XFEMElement has one of its nodes inside provided
   *         circle at least. The circle is defined by provided center and
   *         radius.
   */
  public boolean hasNodeInsideCircle(IPoint3d center, double radius) {
    int count = 0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      double dist = center.distance(node.getNode().getPoint());
      if (dist <= radius) {
        count = count + 1;
      }
    }
    boolean check = false;
    if (count > 0) {
      check = true;
    } else {
      check = false;
    }
    return check;
  }

  /**
   * Gets the geometric center or centroid of this XFEMElement.
   * 
   * @return The geometric center or centroid of this XFEMElement.
   */
  public IPoint3d getMyCentroid() {
    double x = 0.0;
    double y = 0.0;
    double z = 0.0;
    double n = 0.0;
    ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XFEMElementNode node = (XFEMElementNode) nodes.next();
      x = x + node.getNode().getX();
      y = y + node.getNode().getY();
      z = z + node.getNode().getZ();
      n = n + 1.0;
    }
    IPoint3d centroid = new IPoint3d(x / n, y / n, z / n);
    return centroid;
  }

  /**
   * @return list
   */
  public List<Degeneration> getOldDegenerations() {
    if (this.oldDegenerations == null) {
      this.oldDegenerations = new ArrayList<Degeneration>();
    }
    return oldDegenerations;
  }

  /**
   * @param oldDegenerations oldDegenerations
   */
  public void setOldDegenerations(List<Degeneration> oldDegenerations) {
    this.oldDegenerations = oldDegenerations;
  }

  /**
   * @param oldDegeneration oldDegeneration
   */
  public void addOldDegenerations(Degeneration oldDegeneration) {
    if (this.oldDegenerations == null) {
      this.oldDegenerations = new ArrayList<Degeneration>();
    }
    if (!(this.oldDegenerations).contains(oldDegeneration)) {
      this.oldDegenerations.add(oldDegeneration);
    }
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue,
      double infValue) {
    if (!this.wasUpdated()) {
      IMatrix values = super.getExtrapolatedValues(key, nRow, nCols, isNormalized, supValue, infValue);
      return values;
    } else {
      nCols = super.getIncidence().size();
      ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>(nCols);
      Node node;
      for (int i = 0; i < super.getIncidence().size(); i++) {
        node = super.getIncidence().get(i);
        double dist = node.getPoint().distance(new IPoint3d(super.getCartesianPointCoords(
            super.getDegenerations().get(0).getRepresentation().getNaturalcoords().toDouble()).toDoubleArray()));
        Degeneration dg = null;
        IPoint3d point;
        for (int j = 0; j < (super.getDegenerations().size() - 2); j++) {
          point = new IPoint3d(super.getCartesianPointCoords(
              super.getDegenerations().get(j).getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
          if (j == 0 || node.getPoint().distance(point) < dist) {
            dist = node.getPoint().distance(point);
            dg = this.getDegenerations().get(j);
          }
        }
        degenerations.add(dg);
      }

      ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
      IMatrix allValues = new IMatrix(nRow, nCols);
      for (int i = 0; i < nCols; i++) {
        Degeneration dg = (degenerations.get(i));
        coords.add(dg.getRepresentation().getNaturalcoords());
        IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
        for (int j = 0; j < iv.getSize(); j++) {
          allValues.setElement(j, i, iv.getElement(j));
        }
      }

      IMatrix values = new IMatrix(nRow, super.getIncidence().size());
      for (int i = 0; i < allValues.getNumRow(); i++) {
        ArrayList<Double> a = allValues.getRow(i);
        IVector extrapolated = extrapolatesToNodes(coords, a);
        if (isNormalized) {
          double[] normalizing = new double[extrapolated.getSize()];
          for (int cont = 0; cont < extrapolated.getSize(); cont++) {
            double value = extrapolated.getElement(cont);
            if (value > supValue) {
              value = supValue;
            }
            if (value < infValue) {
              value = infValue;
            }
            normalizing[cont] = value;
          }
          extrapolated = new IVector(normalizing);
        }
        values.setRow(i, extrapolated);
      }

      return values;
    }
  }
}
