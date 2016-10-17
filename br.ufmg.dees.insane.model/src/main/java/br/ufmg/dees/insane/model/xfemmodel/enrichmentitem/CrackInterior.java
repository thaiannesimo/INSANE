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

import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.CrackGrowthDirectionLaw;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw.NonLocalPrincipalStressDirection;
import br.ufmg.dees.insane.model.xfemmodel.crackgrowthincrementlaw.CrackGrowthIncrementLaw;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentdetector.SplitElementDetect;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.PiecewiseLinear;
import br.ufmg.dees.insane.model.xfemmodel.geometryentity.Vertice;
import br.ufmg.dees.insane.model.xfemmodel.phenomenadetector.CohesiveCrackPropagation;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XFEMElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XFEMElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.xfem.Segment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class CrackInterior extends EnrichmentItem {

  /**
   * Comment for <code>serialVersionUID</code>.
   */
  private static final long serialVersionUID = 1L;

  private List<CrackTip> myTips;
  private boolean isBranchedCrack;
  private ConstitutiveModel myConstitutiveModel;

  /**
   * 
   */
  public CrackInterior() {
    super();
    // TODO Auto-generated constructor stub
    this.setMyEnrDetector(new SplitElementDetect());
    this.setMyGeometry(new PiecewiseLinear());
    this.myTips = new ArrayList<CrackTip>();
  }

  /**
   * @return Returns the myTips.
   */
  public List<CrackTip> getMyTips() {
    return myTips;
  }

  /**
   * @param myTips The myTips to set.
   */
  public void setMyTips(List<CrackTip> myTips) {
    this.myTips = myTips;
    ListIterator<CrackTip> tips = myTips.listIterator();
    while (tips.hasNext()) {
      CrackTip tip = (CrackTip) tips.next();
      tip.setMyCrackInterior(this);
    }
  }

  /**
   * 
   * @param tip tip
   */
  public void setMyTips(CrackTip tip) {
    this.myTips.add(tip);
    tip.setMyCrackInterior(this);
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
    List<XFEMElement> elemList = this.getInteractedElements();

    List<XFEMElementNode> checkedNds = new ArrayList<XFEMElementNode>();

    ListIterator<XFEMElement> elemListIt = elemList.listIterator();
    while (elemListIt.hasNext()) {
      XFEMElement e = elemListIt.next();
      ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
      while (nodes.hasNext()) {
        XFEMElementNode node = (XFEMElementNode) nodes.next();
        checkedNds.add(node);
      }

    }
    // eliminates the repeated objects inside checkedNodes List
    Collection<XFEMElementNode> ckdNds = new HashSet<XFEMElementNode>(checkedNds);
    List<XFEMElementNode> checkedNodes = new ArrayList<XFEMElementNode>(ckdNds);

    ListIterator<XFEMElementNode> ckdNodes = checkedNodes.listIterator();
    while (ckdNodes.hasNext()) {
      XFEMElementNode nd = ckdNodes.next();
      if (nd.isStepEnriched()) {
        // if node lies on the crack, always enriched by H(x),i.e., no
        // need to check :)
        int check = nd.getPosition();
        if (check == 1 || check == -1) {
          nd.resolveLinearDependency(this, model);
        }
      }
    }
  }

  /**
   *
   */
  public void resolveConflictsInNodalEnrichment() {

  }

  @Override
  public void updateMyGeometry(CrackGrowthDirectionLaw dirLaw, CrackGrowthIncrementLaw incLaw) {
    // TODO Auto-generated method stub

  }

  /**
   * Inserts new tips into list of vertices correctly when crack grow. Code's
   * convention: - Crack with two tips : [left tip right tip] - Crack with one
   * tip : [right tip]
   */
  public void updateMyGeometry() {
    Vertice t, tip;
    Segment s, seg;
    PiecewiseLinear geo = (PiecewiseLinear) this.getMyGeometry();

    // CrackInterior with ONE tip
    if (this.getMyTips().size() == 1) {
      s = this.getMyTips().get(0).getTipSegment();
      seg = new Segment(s.getFirstPoint(), s.getSecondPoint());

      t = this.getMyTips().get(0).getTip();
      tip = new Vertice();
      tip.setCoordinates(s.getSecondPoint().getX(), s.getSecondPoint().getY());
      tip.setLabel(t.getLabel());
      tip.setMyGeoDescription(t.getMyGeoDescription());
      tip.setMyParent(t.getMyParent());

      geo.insertNewSegmentAtBack(seg);
      geo.insertNewVertexAtBack(tip);

    } else if (this.getMyTips().size() == 2) { // CrackInterior with TWO
      // tips
      for (int i = 0; i < this.getMyTips().size(); i++) {
        t = this.getMyTips().get(i).getTip();
        s = this.getMyTips().get(i).getTipSegment();
        // first tip, i.e., left tip !!!
        if (i == 0) {
          tip = new Vertice();
          tip.setCoordinates(s.getSecondPoint().getX(), s.getSecondPoint().getY());
          tip.setLabel(t.getLabel());
          tip.setMyGeoDescription(t.getMyGeoDescription());
          tip.setMyParent(t.getMyParent());
          geo.insertNewVertexInFront(tip);
          seg = new Segment(s.getFirstPoint(), s.getSecondPoint());
          geo.insertNewSegmentInFront(seg);
        } else if (i == 1) { // second tip, i.e., right tip !!!
          tip = new Vertice();
          tip.setCoordinates(s.getSecondPoint().getX(), s.getSecondPoint().getY());
          tip.setLabel(t.getLabel());
          tip.setMyGeoDescription(t.getMyGeoDescription());
          tip.setMyParent(t.getMyParent());
          geo.insertNewVertexAtBack(tip);
          seg = new Segment(s.getFirstPoint(), s.getSecondPoint());
          geo.insertNewSegmentAtBack(seg);
        }
      }
    }
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem#
   * updateEnrichment()
   */
  @Override
  public void updateEnrichment(XFemModel model) {
    // TODO Auto-generated method stub

  }

  /**
   * Finds the exact position of myTips (the tips that belong to this
   * CrackInterior) inside the mesh. Tests if each tip is inside an element or
   * on his edges. Then, sets the interaction that exists between each tip and
   * interacted element inside both objects the tip and the interacted element.
   */
  public void treatMeshGeoInteractionForMyTips() {
    List<XFEMElement> interactedElems = this.getInteractedElements();
    ListIterator<CrackTip> tips = this.getMyTips().listIterator();
    CrackTip tip;

    while (tips.hasNext()) {
      XFEMElement tipElem = null;
      // Verifies the crack tip is inside the interacted element.
      tip = (CrackTip) tips.next();
      for (int i = 0; i < interactedElems.size(); i++) {
        if (tip.interactsWith((XFEMElement) interactedElems.get(i))) {
          tipElem = (XFEMElement) interactedElems.get(i);
          i = interactedElems.size();
        }
      }
      // Verifies the crack tip is inside one interacted element neighbor.
      if (tipElem == null) {
        List<XFEMElement> allNeighbors = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> interacElms = interactedElems.listIterator();
        while (interacElms.hasNext()) {
          XFEMElement interacElm = (XFEMElement) interacElms.next();
          allNeighbors.addAll(interacElm.getMyNeighbors());
        }
        Collection<XFEMElement> neighbors = new HashSet<XFEMElement>(allNeighbors);
        List<XFEMElement> interactedNeighbors = new ArrayList<XFEMElement>(neighbors);
        for (int j = 0; j < interactedNeighbors.size(); j++) {
          XFEMElement e = (XFEMElement) interactedNeighbors.get(j);
          if (tip.interactsWith(e)) {
            tipElem = e;
            j = interactedNeighbors.size();
          }
        }
      }
      // Verifies the crack tip touch interacted element edges.
      if (tipElem == null) {

        tip.setOnElementEdge(true);

        double x = tip.getTip().getCoordinates(0);
        double y = tip.getTip().getCoordinates(1);
        IPoint3d p = new IPoint3d(x, y);
        for (int k = 0; k < interactedElems.size(); k++) {
          if (interactedElems.get(k).isOnEdge(p)) {
            tipElem = (XFEMElement) interactedElems.get(k);
            k = interactedElems.size();
          }
        }
      }
      // Verifies the crack tip touch interacted element edges neighbor.
      if (tipElem == null) {

        double x = tip.getTip().getCoordinates(0);
        double y = tip.getTip().getCoordinates(1);
        IPoint3d p = new IPoint3d(x, y);

        boolean found = false;

        List<XFEMElement> allNeighbors = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> interacElms = interactedElems.listIterator();
        while (interacElms.hasNext()) {
          XFEMElement interacElm = (XFEMElement) interacElms.next();
          allNeighbors.addAll(interacElm.getMyNeighbors());
        }
        Collection<XFEMElement> neighbors = new HashSet<XFEMElement>(allNeighbors);
        List<XFEMElement> interactedNeighbors = new ArrayList<XFEMElement>(neighbors);
        ListIterator<XFEMElement> interacNeigh = interactedNeighbors.listIterator();
        while ((!found) && (interacNeigh.hasNext())) {
          XFEMElement e = (XFEMElement) interacNeigh.next();
          if (e.isOnEdge(p)) {
            tipElem = e;
            found = true;
          }
        }
      }

      tipElem.isEnrichedWith(tip);
      tip.setInteractedElements(tipElem);
    }
  }

  /**
   * 
   * @return crack length
   */
  public double getCrackLength() {
    return 0;
  }

  /**
   * set crack length.
   */
  public void setCrackLength() {

  }

  /**
   * 
   * @return true or false
   */
  public boolean isABranchedCrack() {
    return this.isBranchedCrack;
  }

  /**
   *
   */
  public void treatJunctionEnrichment() {

  }

  /**
   * Check if provided element interacts with this enrichment item or not. If
   * so, insert this element into the list of each enrichment item.
   * 
   * @param e The provided XFEMElement e.
   * @param model model.
   * @throws Exception e
   */
  public void treatMeshGeoInteraction(XFEMElement e, XFemModel model) throws Exception {
    ListIterator<CrackTip> cTips = this.getMyTips().listIterator();
    while (cTips.hasNext()) {
      CrackTip cTip = (CrackTip) cTips.next();
      Vertice tip = cTip.getTip();
      if (this.interactsWith(e) && tip.isInside(e)) {
        e.isEnrichedWith(this);
        this.setInteractedElements(e);
        cTip.setInteractedElements(e);
      } else if (tip.isOnEdge(e)) {

        double radius = 1.5 * Math.sqrt(e.getMyArea());
        IPoint3d currentCrackTipPoint = new IPoint3d(cTip.getTipSegment().getFirstPoint().getX(),
            cTip.getTipSegment().getFirstPoint().getY());

        List<XFEMElement> setOfElms = null;
        List<XFEMElement> inCircleElms = null;
        inCircleElms = cTip.getInCircleElms(e, currentCrackTipPoint, radius);
        List<XFEMElement> inCircleElmsNotEnriched = new ArrayList<XFEMElement>();
        ListIterator<XFEMElement> inCircleElmsIterator = inCircleElms.listIterator();
        while (inCircleElmsIterator.hasNext()) {
          XFEMElement elm = inCircleElmsIterator.next();
          if (!elm.isEnriched()) {
            inCircleElmsNotEnriched.add(elm);
          }
        }
        setOfElms = inCircleElmsNotEnriched;
        if (setOfElms.isEmpty()) {
          setOfElms.add(e);
        }
        double tensileStrengthFactor = 0.0
            * ((CohesiveCrackPropagation) model.getCrackPropagation()).getTensileStrength();
        IVector normalDirection;
        if (cTip.getNormalCrackVector() == null) {
          normalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getInitialDirection(setOfElms,
              currentCrackTipPoint, radius, tensileStrengthFactor, cTip);
        } else {
          normalDirection = ((NonLocalPrincipalStressDirection) model.getDirectionLaw()).getDirection(setOfElms,
              currentCrackTipPoint, radius, tensileStrengthFactor, cTip);
        }
        double norm1 = Math
            .sqrt(Math.pow(normalDirection.getElement(0), 2.0) + Math.pow(normalDirection.getElement(1), 2.0));
        double xNorm1 = normalDirection.getElement(0) / norm1;
        double yNorm1 = normalDirection.getElement(1) / norm1;
        IVector normalCrackVectorNorm = new IVector(3);
        normalCrackVectorNorm.setElement(0, xNorm1);
        normalCrackVectorNorm.setElement(1, yNorm1);
        normalCrackVectorNorm.setElement(2, 0.0);

        cTip.setNormalCrackVector(normalCrackVectorNorm);

        IVector tgDirection1 = new IVector(3);
        tgDirection1.setElement(0, normalDirection.getElement(1));
        tgDirection1.setElement(1, -normalDirection.getElement(0));
        tgDirection1.setElement(2, 0.0);

        double norm2 = Math.sqrt(Math.pow(tgDirection1.getElement(0), 2.0) + Math.pow(tgDirection1.getElement(1), 2.0));
        double xNorm2 = tgDirection1.getElement(0) / norm2;
        double yNorm2 = tgDirection1.getElement(1) / norm2;

        IVector tgDirection1Norm = new IVector(3);
        tgDirection1Norm.setElement(0, xNorm2);
        tgDirection1Norm.setElement(1, yNorm2);
        tgDirection1Norm.setElement(2, 0.0);

        Segment oldTipSegment = cTip.getTipSegment();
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
          cTip.setCrackOrientationVector(tgDirection1Norm);
        } else {
          cTip.setCrackOrientationVector(tgDirection1Norm);
        }
        e.setMyCrackFirstPoint(currentCrackTipPoint);
        e.setMyCrackNormalVector(cTip.getNormalCrackVector());

        double x0 = cTip.getNormalCrackVector().getElement(0);
        double y0 = cTip.getNormalCrackVector().getElement(1);
        double d = 0.2 * Math.sqrt(e.getMyArea());
        double x1 = x0 * d;
        double y1 = y0 * d;

        double auxCrackTipNormalX = cTip.getTipSegment().getSecondPoint().getX() + x1;
        double auxCrackTipNormalY = cTip.getTipSegment().getSecondPoint().getY() + y1;
        Vertice auxCrackTipPositiveOmega = new Vertice();
        auxCrackTipPositiveOmega.setCoordinates(auxCrackTipNormalX, auxCrackTipNormalY);
        IPoint3d auxCrackTipPositOmega = new IPoint3d(auxCrackTipNormalX, auxCrackTipNormalY);

        boolean foundOnPositiveOmega = false;
        ListIterator<Segment> segs = e.getSegmentedEdges().listIterator();
        while (segs.hasNext() && !foundOnPositiveOmega) {
          Segment elmEdgeSegment = segs.next();
          if (elmEdgeSegment.on(auxCrackTipPositOmega) || auxCrackTipPositiveOmega.isInside(e)) {
            foundOnPositiveOmega = true; // the crack tip segment is
            // parallel to element
            // edge
            e.setCohesiveCrackOnEdge(true);
            e.isEnrichedWith(this);
            this.setInteractedElements(e);
            cTip.setInteractedElements(e);
            cTip.setParallelToElementEdge(true);
          }
        }
      }
    }
  }

  /**
   * @return the myConstitutiveModel
   */
  public ConstitutiveModel getMyConstitutiveModel() {
    return myConstitutiveModel;
  }

  /**
   * @param myConstitutiveModel the myConstitutiveModel to set
   */
  public void setMyConstitutiveModel(ConstitutiveModel myConstitutiveModel) {
    this.myConstitutiveModel = myConstitutiveModel;
  }

}
