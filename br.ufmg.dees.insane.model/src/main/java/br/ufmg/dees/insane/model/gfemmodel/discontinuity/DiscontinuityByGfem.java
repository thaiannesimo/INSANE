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

package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ContinuumDamageToCohesiveCrackLawConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CrackingConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawLinear;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CohesiveCrackTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.LinearDiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModelDiscreteCrack;
import br.ufmg.dees.insane.model.gfemmodel.model.NonLocalGFemModelDiscreteCrack;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ListIterator;

/**
 * A class representing a discontinuity by GFEM.
 * 
 * @author Leandro Lopes, Roque Pitangueira
 * @since May 2015
 * @modified by Thaianne Oliveira
 */

public class DiscontinuityByGfem {

  /** The label of this Discontinuity. */
  private String label;

  /** The first point of this discontinuity. */
  private IPoint3d firstPoint;

  /** The last point of this discontinuity. */
  private IPoint3d lastPoint;

  /** The element that contains the first point of this discontinuity. */
  private Element firstElement;

  /** The element that contains the last point of this discontinuity. */
  private Element lastElement;

  private double theta0 = 0.0;

  /**
   * The element used as reference for removing CohesiveCrackTipEnrichment as
   * the crack propagates
   */

  private Element referenceElement;

  /**
   * The element used as reference for removing CohesiveCrackTipEnrichment as
   * the crack propagates
   */

  private Element nextFirstReferenceElement;
  private Element nextLastReferenceElement;

  /** The discontinuous enrichments. */
  private EnrichmentType enrich;

  /**
   * The cohesive crack tip enrichment
   */

  private EnrichmentType crackTipEnrich;

  /**
   * The polynomial enrich
   */

  private EnrichmentType polyEnrich;

  /** The Model. */
  private GFemModelDiscreteCrack model;

  /** Model's Elements list. */
  private ArrayList<Element> elements;

  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /** List of enriched nodes to represent this discontinuity. */
  private ArrayList<Node> enrichedNodes = new ArrayList<Node>();

  /** The discrete constitutive model. **/
  private CrackingConstModel discreteConstitutiveModel;

  /**
   * Crack size increment, prescribed by the user
   */

  private double increment = 0.0;

  private double integRadius = 15;

  /**
   * Next crack points/angles obtained by update method
   */

  private IPoint3d nextFirstPoint;
  private IPoint3d nextLastPoint;
  private double nextFirstTheta0;
  private double nextLastTheta0;

  /**
   * The original crack, considering a propagation simulation
   */

  private String referenceCrackLabel = "";

  private boolean isThisTheFirstCrackSegment;
  private boolean isThisTheLastCrackSegment;

  /* The keys */

  /** The first point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";

  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";

  /**
   * Strings that define the approach method used in the Heaviside enrichment
   * (GFEM or SGFEM) and the Heaviside Function used (standard or linear)
   */

  private String methodApproach = "GFEM";
  private String heavisideApproach = "Standard";

  /**
   * Boolean that assures the proper computation of Heaviside enrichment
   * functions when crack is on edge of the elements
   */

  private boolean isCrackOnEdgeAndElementsOnRight = false;

  /**
   * Boolean that defines if the polynomial enrichment should be used in
   * cohesive propagation
   */

  private boolean isPolyEnrActivated = false;

  /**
   * Provisory
   */

  private ArrayList<Node> allNodesEnrichedWithHeaviside = new ArrayList<Node>();

  /**
   * The default constructor of this Discontinuity.
   */
  public DiscontinuityByGfem() {

  }

  /**
   * The constructor of a "linear" Discontinuity (Suitable to represent a notch
   * in SGFEM and GFEM approaches, using standard Heaviside Function or Linear
   * Heaviside Function).
   * 
   * @param firstPoint The first point of this linear Discontinuity (notch).
   * @param lastPoint The last point of this linear Discontinuity (notch).
   * @param label Discontinuity's label.
   * @param model The Model.
   * @param methodApproach The String that distinguishes which method is used
   * (GFEM or SGFEM).
   * @param heavisideApproach The String that distinguishes which heaviside
   * function is used (Standard or Linear).
   * 
   **/

  public DiscontinuityByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, GFemModelDiscreteCrack model, String methodApproach, String heavisideApproach) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.methodApproach = methodApproach;
    this.heavisideApproach = heavisideApproach;
    this.elements = model.getElementsList();
    if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
    } else if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
      ((DiscontinuousEnrichment) enrich).setStable(true);
      enrich = new StableEnrichmentType(enrich);
      ((StableEnrichmentType) enrich).setK(0.1);
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
      enrich = new StableEnrichmentType(enrich);
    }
    this.buildNotch();
  }

  /**
   * Build a notch through the representation of a "linear" Discontinuity by the
   * nodal enrichment with discontinuous function.
   */
  public void buildNotch() {
    IPoint3d pIni;
    IPoint3d pFin;
    boolean isCrackOnEdgeOfFirstElement = false;
    boolean isCrackOnEdgeOfLastElement = false;

    // Setting theta0
    IPoint3d directionVector = new IPoint3d(this.lastPoint.getX() - this.firstPoint.getX(), this.lastPoint.getY() - this.firstPoint.getY(), this.lastPoint.getZ() - this.firstPoint.getZ());
    double norm = 1.0 / Math.sqrt(directionVector.getX() * directionVector.getX() + directionVector.getY() * directionVector.getY() + directionVector.getZ() * directionVector.getZ());
    directionVector.scale(norm);
    this.theta0 = this.getThetaOnPropagation(directionVector);

    ArrayList<Boolean> crackBooleans = this.fillElemDiscontinuityList();

    boolean onlyOneElement = crackBooleans.get(0);
    boolean isCrackOnEdgeOfOnlyOneElement = crackBooleans.get(1);
    if (!onlyOneElement) {
      isCrackOnEdgeOfFirstElement = crackBooleans.get(2);
      isCrackOnEdgeOfLastElement = crackBooleans.get(3);
    }

    // Stores in these elements the information relating to their split.

    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setSplit(true);
      ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setNotched(true);
    }

    // Stores the first and last element that interact with this discontinuity.
    if (onlyOneElement) {
      firstElement = elemDiscontinuity.get(0);
      lastElement = firstElement;
    } else {
      firstElement = elemDiscontinuity.get(0);
      lastElement = elemDiscontinuity.get(1);
    }

    this.setCrackPointsKeysOnElm(onlyOneElement);

    // Print the first and second point of intersection of this discontinuity
    // with each element.
    System.out.println("\nElements that contain the discontinuity " + label + ": \n");
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      pIni = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      System.out.println(
          elemDiscontinuity.get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.

    ArrayList<Node> nodesNotEnriched = this.selectNodesThatShouldNotBeEnriched(onlyOneElement, isCrackOnEdgeOfOnlyOneElement, isCrackOnEdgeOfFirstElement, isCrackOnEdgeOfLastElement);

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode()) && !nodesToBeEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
          nodesToBeEnriched.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          allNodesEnrichedWithHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
        }
      }
    }

    this.setThisTheFirstCrackSegment(true);
    this.setThisTheLastCrackSegment(true);
    this.setNextFirstReferenceElement(this.firstElement);
    this.setNextLastReferenceElement(this.lastElement);

    if (this.referenceCrackLabel.equals("")) {
      this.setReferenceCrackLabel(this.label);
    }

    for (Element element : this.elemDiscontinuity) {
      ((GFemElementDiscreteCrack) element).getListOfCracks().add(this);
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnriched, this.enrich);

    // Provisory

    // EnrichmentType aux = this.model.getEnrichList().get(0);
    // if (aux instanceof StableEnrichmentType){
    // aux = ((StableEnrichmentType) aux).getEnrich();
    // }
    // ((CohesiveCrackTipEnrichment) aux).setDiscontinuity(this);
    //
  }

  /**
   * This method fills the variable elemDiscontinuity, a list of elements
   * associated with a "linear" discontinuity or notch.
   * 
   * @return informativeBooleans ArrayList of booleans which define some
   * properties (onlyOneElement, isCrackOnEdgeOfOnlyOneElement,
   * isCrackOnEdgeOfFirstElement, isCrackOnEdgeOfLastElement) that will be
   * important to enrichment node selection and to set crack points as elements
   * keys in the sequence of buildNotch
   */

  public ArrayList<Boolean> fillElemDiscontinuityList() {

    ArrayList<Boolean> informativeBooleans = new ArrayList<Boolean>();
    boolean isCrackOnEdgeOfLastElement;

    informativeBooleans = this.setElementWithFirstPoint();
    boolean onlyOneElement = informativeBooleans.get(0);

    if (!onlyOneElement) {

      isCrackOnEdgeOfLastElement = this.setElementWithLastPoint();
      informativeBooleans.add(isCrackOnEdgeOfLastElement);
      this.setTheOtherElements(informativeBooleans.get(2), isCrackOnEdgeOfLastElement);
    }
    return informativeBooleans;
  }

  /**
   * This method adds to the elemDiscontinuity list the element that contains
   * the first point of a notch
   * 
   * @return informativeBooleans ArrayList of booleans which define some
   * properties (onlyOneElement, isCrackOnEdgeOfOnlyOneElement,
   * isCrackOnEdgeOfFirstElement) that will be important to enrichment node
   * selection and to set crack points as elements keys in the sequence of
   * buildNotch
   */

  public ArrayList<Boolean> setElementWithFirstPoint() {

    IPoint3d pIni;
    IPoint3d pFin;
    boolean onlyOneElement = false;
    boolean isCrackOnEdgeOfOnlyOneElement = false;
    boolean isCrackOnEdgeOfFirstElement = false;

    ArrayList<Boolean> informativeBooleans = new ArrayList<Boolean>();

    for (int i = 0; i < elements.size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          elemDiscontinuity.add(elements.get(i));
          onlyOneElement = true;
          for (int j = 0; j < elemDiscontinuity.get(0).getVertices().size(); j++) {
            pIni = elements.get(i).getVertices().get(j);
            if ((j + 1) != elemDiscontinuity.get(0).getVertices().size()) {
              pFin = elemDiscontinuity.get(0).getVertices().get(j + 1);
            } else {
              pFin = elemDiscontinuity.get(0).getVertices().get(0);
            }
            if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
              isCrackOnEdgeOfOnlyOneElement = true;
            }
          }
          if (ComputationalGeometry.isPointOnPolygon(firstPoint, elements.get(i).getVertices()) && ComputationalGeometry.isPointOnPolygon(lastPoint, elements.get(i).getVertices())
              && !isCrackOnEdgeOfOnlyOneElement) {
            ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
          }
          break;
        } else {
          if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
            elemDiscontinuity.add(elements.get(i));
            break;
          } else {
            ArrayList<Boolean> aux = this.searchForExtremityElementsWithoutPointInPolygon(firstPoint, i);
            boolean stop = aux.get(0);
            isCrackOnEdgeOfFirstElement = aux.get(1);
            if (stop) {
              break;
            }
          }
        }
      }
    }

    informativeBooleans.add(onlyOneElement);
    informativeBooleans.add(isCrackOnEdgeOfOnlyOneElement);
    informativeBooleans.add(isCrackOnEdgeOfFirstElement);

    return informativeBooleans;
  }

  /**
   * This method adds to the elemDiscontinuity list the element that contains
   * the last point of a notch (in the position 1)
   * 
   * @return isCrackOnEdgeOfLastElement boolean that identifies if a crack is on
   * edge of the last element, important to enrichment node selection and to set
   * crack points as elements keys in the sequence of buildNotch
   */

  public boolean setElementWithLastPoint() {

    boolean isCrackOnEdgeOfLastElement = false;

    for (int i = 0; i < elements.size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
        if (ComputationalGeometry.isPointInPolygon(lastPoint, elements.get(i).getVertices())) {
          elemDiscontinuity.add(elements.get(i));
          break;
        } else {
          boolean stop = false;
          ArrayList<Boolean> aux = this.searchForExtremityElementsWithoutPointInPolygon(lastPoint, i);
          stop = aux.get(0);
          isCrackOnEdgeOfLastElement = aux.get(1);
          if (stop) {
            break;
          }
        }
      }
    }

    return isCrackOnEdgeOfLastElement;
  }

  /**
   * Adds to the elemDiscontinuity list the other elements crossed by a "linear"
   * discontinuity or notch
   * 
   * @param isCrackOnEdgeOfFirstElement boolean that identifies if the notch is
   * on the edge of the firstElement
   * @param isCrackOnEdgeOfLastElement boolean that identifies if the notch is
   * on the edge of the lastElement
   */

  public void setTheOtherElements(boolean isCrackOnEdgeOfFirstElement, boolean isCrackOnEdgeOfLastElement) {
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d pIniDisc;
    IPoint3d pFinDisc;

    for (int i = 0; i < elements.size(); i++) {
      boolean commonSide = false;
      for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
        pIni = elements.get(i).getVertices().get(j);
        if ((j + 1) != elements.get(i).getVertices().size()) {
          pFin = elements.get(i).getVertices().get(j + 1);
        } else {
          pFin = elements.get(i).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          if (!elemDiscontinuity.contains(elements.get(i)) && !isCrackOnEdgeOfFirstElement && !isCrackOnEdgeOfLastElement) {
            elemDiscontinuity.add(elements.get(i));
            ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
            break;
          }
        } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          for (int k = 0; k < elemDiscontinuity.size(); k++) {
            for (int l = 0; l < elemDiscontinuity.get(k).getVertices().size(); l++) {
              pIniDisc = elemDiscontinuity.get(k).getVertices().get(l);
              if ((l + 1) != elemDiscontinuity.get(k).getVertices().size()) {
                pFinDisc = elemDiscontinuity.get(k).getVertices().get(l + 1);
              } else {
                pFinDisc = elemDiscontinuity.get(k).getVertices().get(0);
              }
              if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIniDisc, pFinDisc)
                  || ComputationalGeometry.isSegmentOnStraightLine(pIniDisc, pFinDisc, firstPoint, lastPoint)) {
                if (ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, pIniDisc, pFinDisc)) {
                  commonSide = true;
                }
              }
            }
          }
          if (!elemDiscontinuity.contains(elements.get(i)) && !commonSide) {
            elemDiscontinuity.add(elements.get(i));
            break;
          }

        }
      }
    }
  }

  /**
   * Identifies the extremity finite element (first or last) and adds it to
   * elmDiscontinuity list when the notable point (first or lastPoint) is not in
   * the polygon of the aforementioned element
   * 
   * @param point crack point to search (firstPoint if we search for the
   * firstElement, lastPoint if we search for the lastElement)
   * @param i external loop counter
   * @return neededBooleans ArrayList of Booleans that contains an information
   * to the external loop proceed or stop (boolean stop) and an information
   * about the relative position between the crack and the element (is it on its
   * edge or not, isCrackOnEdgeOfThisElement)
   */

  public ArrayList<Boolean> searchForExtremityElementsWithoutPointInPolygon(IPoint3d point, int i) {

    IPoint3d pIni;
    IPoint3d pFin;
    boolean isCrackOnEdgeOfThisElement = false;
    ArrayList<Boolean> neededBooleans = new ArrayList<Boolean>();

    boolean stop = false;
    for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
      pIni = elements.get(i).getVertices().get(j);
      if ((j + 1) != elements.get(i).getVertices().size()) {
        pFin = elements.get(i).getVertices().get(j + 1);
      } else {
        pFin = elements.get(i).getVertices().get(0);
      }
      if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
        elemDiscontinuity.add(elements.get(i));
        stop = true;
        if (ComputationalGeometry.isPointOnPolygon(point, elements.get(i).getVertices())) {
          ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
        }
        break;
      } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
        elemDiscontinuity.add(elements.get(i));
        isCrackOnEdgeOfThisElement = true;
        stop = true;
        break;
      }
    }
    neededBooleans.add(stop);
    neededBooleans.add(isCrackOnEdgeOfThisElement);
    neededBooleans.trimToSize();
    return neededBooleans;
  }

  /**
   * This method sets the first and the second crack (notch) points in an
   * element, for all elements contained in elemDiscontinuity as elements keys
   * (ELM_FIRST_POINT and ELM_SECOND_POINT)
   * 
   * @param onlyOneElement boolean that identifies if only one element is
   * associated with a discontinuity
   */

  public void setCrackPointsKeysOnElm(boolean onlyOneElement) {

    this.setCrackPointsKeysOnFirstElement(onlyOneElement);
    if (!onlyOneElement) {
      this.setCrackPointsKeysOnLastElement();
      this.setCrackPointsKeysOnOtherElements();
    }

  }

  /**
   * This method sets the first and the second crack (notch) points in the
   * firstElement as elements keys (ELM_FIRST_POINT and ELM_SECOND_POINT)
   * 
   * @param onlyOneElement boolean that identifies if only one element is
   * associated with a discontinuity
   */

  public void setCrackPointsKeysOnFirstElement(boolean onlyOneElement) {
    IPoint3d pIni;
    IPoint3d pFin;
    double xP = 0.0;
    double xC = 0.0;
    double yP = 0.0;
    double yC = 0.0;

    if (onlyOneElement) {
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstPoint);
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, lastPoint);
    } else {
      // The first element.
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstPoint);
      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          xP = pFin.getX() - pIni.getX();
          xC = lastPoint.getX() - firstPoint.getX();
          yP = pFin.getY() - pIni.getY();
          yC = lastPoint.getY() - firstPoint.getY();
          if ((xC * xP >= 0) && (yP * yC >= 0)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, pFin);
            break;
          } else {
            elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, pIni);
            break;
          }
        }
      }
    }
  }

  /**
   * This method sets the first and the second crack (notch) points in the
   * lastElement as elements keys (ELM_FIRST_POINT and ELM_SECOND_POINT)
   * 
   */

  public void setCrackPointsKeysOnLastElement() {
    IPoint3d pIni;
    IPoint3d pFin;
    double xP = 0.0;
    double xC = 0.0;
    double yP = 0.0;
    double yC = 0.0;

    for (int i = 0; i < elemDiscontinuity.get(1).getVertices().size(); i++) {
      pIni = elemDiscontinuity.get(1).getVertices().get(i);
      if ((i + 1) != elemDiscontinuity.get(1).getVertices().size()) {
        pFin = elemDiscontinuity.get(1).getVertices().get(i + 1);
      } else {
        pFin = elemDiscontinuity.get(1).getVertices().get(0);
      }
      if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
        elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
        break;
      } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
        xP = pFin.getX() - pIni.getX();
        xC = lastPoint.getX() - firstPoint.getX();
        yP = pFin.getY() - pIni.getY();
        yC = lastPoint.getY() - firstPoint.getY();
        if ((xC * xP >= 0) && (yP * yC >= 0)) {
          elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, pIni);
          break;
        } else {
          elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, pFin);
          break;
        }
      }
    }
    elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, lastPoint);

  }

  /**
   * This method sets the first and the second crack (notch) points in the other
   * elements of elemDiscontinuity, except for the firstElement and the
   * lastElement, as elements keys (ELM_FIRST_POINT and ELM_SECOND_POINT)
   */

  public void setCrackPointsKeysOnOtherElements() {

    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d pIniAux = new IPoint3d();
    IPoint3d pFinAux = new IPoint3d();

    ArrayList<IPoint3d> intersection = new ArrayList<IPoint3d>(2);
    for (int i = 2; i < elemDiscontinuity.size(); i++) {
      intersection.clear();
      for (int j = 0; j < elemDiscontinuity.get(i).getVertices().size(); j++) {
        pIni = elemDiscontinuity.get(i).getVertices().get(j);
        if ((j + 1) != elemDiscontinuity.get(i).getVertices().size()) {
          pFin = elemDiscontinuity.get(i).getVertices().get(j + 1);
        } else {
          pFin = elemDiscontinuity.get(i).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          intersection.add(ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          if (intersection.size() == 2) {
            if (firstPoint.distance(intersection.get(0)) < firstPoint.distance(intersection.get(1))) {
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, intersection.get(0));
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, intersection.get(1));
            } else {
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, intersection.get(1));
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, intersection.get(0));
            }
            break;
          }
        } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          pIniAux = new IPoint3d(pIni.getX(), pIni.getY(), pIni.getZ());
          pFinAux = new IPoint3d(pFin.getX(), pFin.getY(), pFin.getZ());
          if (firstPoint.distance(pIniAux) < firstPoint.distance(pFinAux)) {
            elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, pIniAux);
            elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, pFinAux);
          } else {
            elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, pFinAux);
            elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, pIniAux);
          }
          break;
        }
      }
    }
  }

  /**
   * This method selects the nodes that should not be enriched with Heaviside
   * functions for a notch representation
   * 
   * @param onlyOneElement boolean that identifies if only one element is
   * associated with a "linear" discontinuity (notch)
   * @param isCrackOnEdgeOfOnlyOneElement boolean that identifies if the notch
   * is on the edge of the only element
   * @param isCrackOnEdgeOfFirstElement boolean that identifies if the notch is
   * on the edge of the fisrtElement
   * @param isCrackOnEdgeOfLastElement boolean that identifies if the notch is
   * on the edge of the lastElement
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesThatShouldNotBeEnriched(boolean onlyOneElement, boolean isCrackOnEdgeOfOnlyOneElement, boolean isCrackOnEdgeOfFirstElement, boolean isCrackOnEdgeOfLastElement) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElm(isCrackOnEdgeOfOnlyOneElement);
    } else {

      ArrayList<Node> nodesNotEnrichedFirstElement = new ArrayList<Node>();
      ArrayList<Node> nodesNotEnrichedLastElement = new ArrayList<Node>();

      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      lastElementEdges = elemDiscontinuity.get(1).getShape().getLines(elemDiscontinuity.get(1).getIncidence());

      // The first element.

      nodesNotEnrichedFirstElement = this.selectNodesNotEnrichedForFirstElement(firstElementEdges, isCrackOnEdgeOfFirstElement);

      // // The last element.

      nodesNotEnrichedLastElement = this.selectNodesNotEnrichedForLastElement(lastElementEdges, isCrackOnEdgeOfLastElement);

      // The other elements, in case the crack is coincident with the element's
      // edge and the approach is GFEM

      ArrayList<Node> nodesNotEnrichedOtherElms = new ArrayList<Node>();

      if (this.methodApproach.trim().equals("GFEM")) {
        nodesNotEnrichedOtherElms = this.selectNodesNotEnrichedForOtherElements();
      }

      nodesNotEnrichedFirstElement.trimToSize();
      nodesNotEnrichedLastElement.trimToSize();
      nodesNotEnrichedOtherElms.trimToSize();

      for (int i = 0; i < nodesNotEnrichedFirstElement.size(); i++) {
        nodesNotEnriched.add(nodesNotEnrichedFirstElement.get(i));
      }
      for (int i = 0; i < nodesNotEnrichedLastElement.size(); i++) {
        nodesNotEnriched.add(nodesNotEnrichedLastElement.get(i));
      }
      for (int i = 0; i < nodesNotEnrichedOtherElms.size(); i++) {
        nodesNotEnriched.add(nodesNotEnrichedOtherElms.get(i));
      }

      nodesNotEnriched.trimToSize();

    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions when
   * there is only one cracked element. There are four cases to analyze: 1) the
   * notch is coincident with an elements edge; 2) the notch is necessarily
   * inside the polygon formed by the element; 3) the first or the last crack
   * point is is necessarily inside the polygon formed by the element; 4) other
   * cases (first and last crack points are on the polygon formed by the
   * element)
   * 
   * @param isCrackOnEdgeOfOnlyOneElement boolean that identifies if the notch
   * is coincident with an elements edge
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOneSingleElm(boolean isCrackOnEdgeOfOnlyOneElement) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;

    firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());

    if (isCrackOnEdgeOfOnlyOneElement) {

      nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElmCase1(firstElementEdges);

    } else if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())
        && ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {

      nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElmCase2();

    } else if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())
        || ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {

      nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElmCase3(firstElementEdges);

    } else {

      nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElmCase4(firstElementEdges);
    }

    return nodesNotEnriched;

  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the firstElement. There are three cases to consider: 1) the first crack
   * point is inside the element; 2) the notch is on an edge of the first
   * element; 3) other cases (first crack point is on the polygon formed by the
   * first element)
   * 
   * @param firstElementEdges ArrayList of ElementLines that represent the first
   * element edges
   * @param isCrackOnEdgeOfFirstElement boolean that identifies if the notch is
   * on an edge of the first element
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForFirstElement(ArrayList<ElementLine> firstElementEdges, boolean isCrackOnEdgeOfFirstElement) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())) {
      nodesNotEnriched = this.selectNodesNotEnrichedForExtremityElmCase1(firstElementEdges, 0);
    } else if (isCrackOnEdgeOfFirstElement) {
      nodesNotEnriched = this.selectNodesNotEnrichedForFirstElmCase2(firstElementEdges);
    } else {
      nodesNotEnriched = this.selectNodesNotEnrichedForExtremityElmCase3(firstElementEdges, 0);
    }

    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the lastElement. There are three cases to consider: 1) the last crack point
   * is inside the element; 2) the notch is on an edge of the last element; 3)
   * other cases (last crack point is on the polygon formed by the last element)
   * 
   * @param lastElementEdges ArrayList of ElementLines that represent the last
   * element edges
   * @param isCrackOnEdgeOfLastElement boolean that identifies if the notch is
   * on an edge of the last element
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForLastElement(ArrayList<ElementLine> lastElementEdges, boolean isCrackOnEdgeOfLastElement) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    if (ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(1).getVertices())) {
      nodesNotEnriched = this.selectNodesNotEnrichedForExtremityElmCase1(lastElementEdges, 1);
    } else if (isCrackOnEdgeOfLastElement) {
      nodesNotEnriched = this.selectNodesNotEnrichedForLastElementCase2(lastElementEdges);
    } else {
      nodesNotEnriched = this.selectNodesNotEnrichedForExtremityElmCase3(lastElementEdges, 1);
    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the other elements but the first and the last elements. This is only
   * necessary in cases where the notch is coincident with the elements edges,
   * for analysis employing the conventional G/XFEM.
   * 
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOtherElements() {

    IPoint3d pIni;
    IPoint3d pFin;

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> elementEdges;
    ElementLine edgeDiscontinuity = new ElementLine();
    for (int i = 2; i < elemDiscontinuity.size(); i++) {
      elementEdges = elemDiscontinuity.get(i).getShape().getLines(elemDiscontinuity.get(i).getIncidence());
      for (int j = 0; j < elementEdges.size(); j++) {
        pIni = elementEdges.get(j).getNodes().get(0);
        pFin = elementEdges.get(j).getNodes().get(elementEdges.get(j).getNodes().size() - 1);
        if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          edgeDiscontinuity = elementEdges.get(j);
          for (int k = 0; k < elemDiscontinuity.get(i).getIncidence().size(); k++) {
            if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(i).getIncidence().get(k))) {
              if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(k).getNode())) {
                nodesNotEnriched.add(elemDiscontinuity.get(i).getIncidence().get(k).getNode());
              }
            }
          }

        }
      }
    }

    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions when
   * the notch is associated with one single element, and is coincident with an
   * element edge (case 1).
   * 
   * @param firstElementEdges ArrayList of ElementLines that represent the first
   * element edges
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOneSingleElmCase1(ArrayList<ElementLine> firstElementEdges) {

    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    IPoint3d pIniAux = new IPoint3d();
    IPoint3d pFinAux = new IPoint3d();
    String pIniLabel = "";
    String pFinLabel = "";

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ElementLine edgeDiscontinuity = new ElementLine();
    boolean isFirstPointAnElementNode = true;
    String nodeSecondPointLabel = "";
    ElementLine SgfemEdge = new ElementLine();
    Node nodeFirstPoint = new Node();
    Node nodeSecondPoint = new Node();
    edgeDiscontinuity = this.identifyEdgeDiscontinuityWhenCrackIsOnEdge(firstElementEdges);
    pIni = edgeDiscontinuity.getNodes().get(0).getPoint();
    pFin = edgeDiscontinuity.getNodes().get(1).getPoint();
    pIniLabel = edgeDiscontinuity.getNodes().get(0).getLabel();
    pFinLabel = edgeDiscontinuity.getNodes().get(1).getLabel();

    // Verifying if the element is on right or left of crack

    this.locateElmRelativelyAnEdgeCrack(0, edgeDiscontinuity, lastPoint);

    // End of verification

    // Verifying if the firstPoint of crack isn't a nodal point of the
    // element
    pIniAux = new IPoint3d(pIni.getX(), pIni.getY(), pIni.getZ());
    pFinAux = new IPoint3d(pFin.getX(), pFin.getY(), pFin.getZ());

    if (firstPoint.distance(pIniAux) < lastPoint.distance(pIniAux)) {
      nodeSecondPointLabel = pFinLabel;
      if (!(firstPoint.isTheSame(pIni))) {
        isFirstPointAnElementNode = false;
      }
    } else if (firstPoint.distance(pFinAux) < lastPoint.distance(pFinAux)) {
      nodeSecondPointLabel = pIniLabel;
      if (!(firstPoint.isTheSame(pFin))) {
        isFirstPointAnElementNode = false;
      }
    }
    if ((this.methodApproach.trim().equals("GFEM")) && isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(j)) || elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(nodeSecondPointLabel)) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(j).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(j).getNode());
          }
        }
      }

    } else if ((this.methodApproach.trim().equals("SGFEM")) && isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (firstPoint.distance(pIniAux) < lastPoint.distance(pIniAux)) {
          if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeFirstPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          } else if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          }
        }
        if (firstPoint.distance(pFinAux) < lastPoint.distance(pFinAux)) {
          if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeFirstPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          } else if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          }
        }
      }
      for (int k = 0; k < firstElementEdges.size(); k++) {
        SgfemEdge = firstElementEdges.get(k);
        if (SgfemEdge.getNodes().contains(nodeSecondPoint) && !SgfemEdge.getNodes().contains(nodeFirstPoint)) {
          if (!nodesNotEnriched.contains(SgfemEdge.getNodes())) {
            nodesNotEnriched.add(SgfemEdge.getNodes().get(0).getNode());
            nodesNotEnriched.add(SgfemEdge.getNodes().get(1).getNode());
          }
        }
      }

    } else if (!isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(j).getNode())) {
          nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(j).getNode());
        }
      }
    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions when
   * the notch is inside one single element (case 2).
   * 
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOneSingleElmCase2() {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
      if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
        nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
      }
    }

    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions when
   * the notch is associated with one single element, and the first or the last
   * point is inside the polygon formed by this element (case 3).
   * 
   * @param firstElementEdges ArrayList of ElementLines that represent the first
   * element edges
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOneSingleElmCase3(ArrayList<ElementLine> firstElementEdges) {

    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    IPoint3d extendedIntersection;

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    IPoint3d pointOnEdge;
    if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())) {
      pointOnEdge = lastPoint;
    } else {
      pointOnEdge = firstPoint;
    }

    ElementLine edgeDiscontinuityTip = new ElementLine();
    boolean isOuterContourEdge = true;

    edgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(firstElementEdges, pointOnEdge);

    pIni = edgeDiscontinuityTip.getNodes().get(0);
    pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
    int cont = 0;
    for (int i = 0; i < elements.size(); i++) {
      if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
        cont++;
        if (cont == 2) {
          isOuterContourEdge = false;
          break;
        }
      }
    }

    if (!isOuterContourEdge) {
      for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
          nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
        }
      }
    } else {
      ElementLine edgeInterceptedByExtension = new ElementLine();
      for (int i = 0; i < firstElementEdges.size(); i++) {
        pIni = firstElementEdges.get(i).getNodes().get(0);
        pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
        if (!ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
          extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni, pFin);
          if (extendedIntersection != null) {
            if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
              edgeInterceptedByExtension = firstElementEdges.get(i);
              break;
            }
          }
        }
      }

      for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
        if (!edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))
            || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      }
    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions when
   * the crack is associated with one single element, and the first and the last
   * crack points are on the polygon formed by this element (other cases for the
   * notch, namely, case 4).
   * 
   * @param firstElementEdges ArrayList of ElementLines that represent the first
   * element edges
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForOneSingleElmCase4(ArrayList<ElementLine> firstElementEdges) {

    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ElementLine edgeDiscontinuityFirstTip = new ElementLine();
    boolean isFirstOuterContourEdge = true;

    edgeDiscontinuityFirstTip = this.identifiyEdgeDiscontinuityTip(firstElementEdges, firstPoint);

    pIni = edgeDiscontinuityFirstTip.getNodes().get(0);
    pFin = edgeDiscontinuityFirstTip.getNodes().get(edgeDiscontinuityFirstTip.getNodes().size() - 1);

    int cont = 0;
    for (int i = 0; i < elements.size(); i++) {
      if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
        cont++;
        if (cont == 2) {
          isFirstOuterContourEdge = false;
          break;
        }
      }
    }

    ElementLine edgeDiscontinuityLastTip = new ElementLine();
    boolean isLastOuterContourEdge = true;

    edgeDiscontinuityLastTip = this.identifiyEdgeDiscontinuityTip(firstElementEdges, lastPoint);

    pIni = edgeDiscontinuityLastTip.getNodes().get(0);
    pFin = edgeDiscontinuityLastTip.getNodes().get(edgeDiscontinuityLastTip.getNodes().size() - 1);
    cont = 0;
    for (int i = 0; i < elements.size(); i++) {
      if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
        cont++;
        if (cont == 2) {
          isLastOuterContourEdge = false;
          break;
        }
      }
    }

    if (!isFirstOuterContourEdge && !isLastOuterContourEdge) {
      for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))
            || edgeDiscontinuityLastTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isFirstOuterContourEdge) {
      for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isLastOuterContourEdge) {
      for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
        if (edgeDiscontinuityLastTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      }
    }

    return nodesNotEnriched;

  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the extremity elements (first and last elements) when the reference crack
   * point (first or last point) is inside the polygon formed by an extremity
   * element (case 1).
   * 
   * @param elementEdges ArrayList of ElementLines that represent the extremity
   * element edges
   * @param k integer that identifies if the first (=0) or the last (=1) element
   * is considered
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForExtremityElmCase1(ArrayList<ElementLine> elementEdges, int k) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d extendedIntersection;

    ElementLine interceptedEdge = new ElementLine();
    for (int i = 0; i < elementEdges.size(); i++) {
      pIni = elementEdges.get(i).getNodes().get(0);
      pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
        interceptedEdge = elementEdges.get(i);
        break;
      }
    }

    ElementLine edgeInterceptedByExtension = new ElementLine();
    for (int i = 0; i < elementEdges.size(); i++) {
      pIni = elementEdges.get(i).getNodes().get(0);
      pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
      if (!ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
        extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni, pFin);
        if (extendedIntersection != null) {
          if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
            edgeInterceptedByExtension = elementEdges.get(i);
            break;
          }
        }
      }
    }

    for (int i = 0; i < elemDiscontinuity.get(k).getIncidence().size(); i++) {
      if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(k).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(k).getIncidence().get(i))) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(k).getIncidence().get(i).getNode())) {
          nodesNotEnriched.add(elemDiscontinuity.get(k).getIncidence().get(i).getNode());
        }
      }
    }

    return nodesNotEnriched;

  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the extremity elements (first and last elements) when the reference crack
   * point (first or last point) is on the polygon formed by an extremity
   * element (other cases, namely, case 3).
   * 
   * @param elementEdges ArrayList of ElementLines that represent the extremity
   * element edges
   * @param k integer that identifies if the first (=0) or the last (=1) element
   * is considered
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForExtremityElmCase3(ArrayList<ElementLine> elementEdges, int k) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d referencePoint = new IPoint3d();

    if (k == 0) {
      referencePoint = firstPoint;
    } else if (k == 1) {
      referencePoint = lastPoint;
    }

    ElementLine edgeDiscontinuityTip = new ElementLine();
    boolean isOuterContourEdge = true;
    edgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(elementEdges, referencePoint);
    pIni = edgeDiscontinuityTip.getNodes().get(0);
    pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);

    int cont = 0;
    for (int i = 0; i < elements.size(); i++) {
      if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
        cont++;
        if (cont == 2) {
          isOuterContourEdge = false;
          break;
        }
      }
    }

    if (!isOuterContourEdge) {
      for (int i = 0; i < elemDiscontinuity.get(k).getIncidence().size(); i++) {
        if (edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(k).getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(k).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(k).getIncidence().get(i).getNode());
          }
        }
      }
    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the firstElement (when the notch exists for more than one single element
   * and is coincident with an element edge, case 2).
   * 
   * @param firstElementEdges ArrayList of ElementLines that represent the first
   * element edges
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForFirstElmCase2(ArrayList<ElementLine> firstElementEdges) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    String pIniLabel = "";
    String pFinLabel = "";

    ElementLine edgeDiscontinuity = new ElementLine();
    boolean isFirstPointAnElementNode = true;
    boolean isSecondPointPIni = false;
    boolean isSecondPointPFin = false;
    String pNotTouchedByFirstPoint = "";
    ElementLine SgfemEdge = new ElementLine();
    Node nodeNotTouchedByFirstPoint = new Node();
    Node nodeSecondPoint = new Node();
    IPoint3d firstElementSecondPoint;

    edgeDiscontinuity = this.identifyEdgeDiscontinuityWhenCrackIsOnEdge(firstElementEdges);
    pIni = edgeDiscontinuity.getNodes().get(0).getPoint();
    pFin = edgeDiscontinuity.getNodes().get(1).getPoint();
    pIniLabel = edgeDiscontinuity.getNodes().get(0).getLabel();
    pFinLabel = edgeDiscontinuity.getNodes().get(1).getLabel();

    // Verifying if the firstPoint of crack isn't a nodal point of the
    // element

    firstElementSecondPoint = (IPoint3d) elemDiscontinuity.get(0).getElementValues(this.label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
    if (firstElementSecondPoint.isTheSame(pIni)) {
      isSecondPointPIni = true;
    } else if (firstElementSecondPoint.isTheSame(pFin)) {
      isSecondPointPFin = true;
    }
    if (isSecondPointPFin) {
      if (!(firstPoint.isTheSame(pIni))) {
        isFirstPointAnElementNode = false;
        pNotTouchedByFirstPoint = pIniLabel;
      }
    } else if (isSecondPointPIni) {
      if (!(firstPoint.isTheSame(pFin))) {
        isFirstPointAnElementNode = false;
        pNotTouchedByFirstPoint = pFinLabel;
      }
    }

    // Verifying if the element is on right or left of crack

    this.locateElmRelativelyAnEdgeCrack(0, edgeDiscontinuity, firstElementSecondPoint);

    // End of verification
    if ((this.methodApproach.trim().equals("GFEM")) && isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(j))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(j).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(j).getNode());
          }
        }
      }

    } else if ((this.methodApproach.trim().equals("GFEM")) && !isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(j))
            || elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pNotTouchedByFirstPoint.trim())) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(j).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(j).getNode());
          }
        }
      }

    } else if ((this.methodApproach.trim().equals("SGFEM")) && !isFirstPointAnElementNode) {
      for (int j = 0; j < elemDiscontinuity.get(0).getIncidence().size(); j++) {
        if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pNotTouchedByFirstPoint.trim())) {
          nodeNotTouchedByFirstPoint = elemDiscontinuity.get(0).getIncidence().get(j);
        }
        if (isSecondPointPFin) {
          if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          }
        }
        if (isSecondPointPIni) {
          if (elemDiscontinuity.get(0).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(0).getIncidence().get(j);
          }
        }
      }
      for (int k = 0; k < firstElementEdges.size(); k++) {
        SgfemEdge = firstElementEdges.get(k);
        if (SgfemEdge.getNodes().contains(nodeNotTouchedByFirstPoint) && !SgfemEdge.getNodes().contains(nodeSecondPoint)) {
          if (!nodesNotEnriched.contains(SgfemEdge.getNodes())) {
            nodesNotEnriched.add(SgfemEdge.getNodes().get(0).getNode());
            nodesNotEnriched.add(SgfemEdge.getNodes().get(1).getNode());
          }
        }

      }

    }
    return nodesNotEnriched;
  }

  /**
   * Selects the nodes that should not be enriched with Heaviside functions for
   * the lastElement (when the notch is coincident with an element edge, case
   * 2).
   * 
   * @param lastElementEdges ArrayList of ElementLines that represent the last
   * element edges
   * @return nodesNotEnriched list of nodes that should not be enriched
   */

  public ArrayList<Node> selectNodesNotEnrichedForLastElementCase2(ArrayList<ElementLine> lastElementEdges) {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    String pIniLabel = "";
    String pFinLabel = "";

    ElementLine edgeDiscontinuity = new ElementLine();
    boolean isFirstPointPIni = false;
    boolean isFirstPointPFin = false;
    ElementLine SgfemEdge = new ElementLine();
    Node nodeFirstPoint = new Node();
    Node nodeSecondPoint = new Node();
    IPoint3d lastElementFirstPoint;

    edgeDiscontinuity = this.identifyEdgeDiscontinuityWhenCrackIsOnEdge(lastElementEdges);
    pIni = edgeDiscontinuity.getNodes().get(0).getPoint();
    pFin = edgeDiscontinuity.getNodes().get(1).getPoint();
    pIniLabel = edgeDiscontinuity.getNodes().get(0).getLabel();
    pFinLabel = edgeDiscontinuity.getNodes().get(1).getLabel();

    lastElementFirstPoint = (IPoint3d) elemDiscontinuity.get(1).getElementValues(this.label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
    if (lastElementFirstPoint.isTheSame(pIni)) {
      isFirstPointPIni = true;
    } else if (lastElementFirstPoint.isTheSame(pFin)) {
      isFirstPointPFin = true;
    }
    if ((this.methodApproach.trim().equals("GFEM"))) {
      for (int j = 0; j < elemDiscontinuity.get(1).getIncidence().size(); j++) {
        if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(j))) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(1).getIncidence().get(j).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(1).getIncidence().get(j).getNode());
          }
        }
        if (isFirstPointPFin) {
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(1).getIncidence().get(j).getNode();
          }
        }
        if (isFirstPointPIni) {
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(1).getIncidence().get(j).getNode();
          }
        }
      }
      if (!nodesNotEnriched.contains(nodeSecondPoint)) {
        nodesNotEnriched.add(nodeSecondPoint);
      }

    } else if ((this.methodApproach.trim().equals("SGFEM"))) {
      for (int j = 0; j < elemDiscontinuity.get(1).getIncidence().size(); j++) {

        if (isFirstPointPFin) {
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeFirstPoint = elemDiscontinuity.get(1).getIncidence().get(j);
          }
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(1).getIncidence().get(j);
          }
        }
        if (isFirstPointPIni) {
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pIniLabel.trim())) {
            nodeFirstPoint = elemDiscontinuity.get(1).getIncidence().get(j);
          }
          if (elemDiscontinuity.get(1).getIncidence().get(j).getLabel().trim().equals(pFinLabel.trim())) {
            nodeSecondPoint = elemDiscontinuity.get(1).getIncidence().get(j);
          }
        }
      }
      for (int k = 0; k < lastElementEdges.size(); k++) {
        SgfemEdge = lastElementEdges.get(k);
        if (SgfemEdge.getNodes().contains(nodeSecondPoint) && !SgfemEdge.getNodes().contains(nodeFirstPoint)) {
          if (!nodesNotEnriched.contains(SgfemEdge.getNodes())) {
            nodesNotEnriched.add(SgfemEdge.getNodes().get(0).getNode());
            nodesNotEnriched.add(SgfemEdge.getNodes().get(1).getNode());
          }
        }

      }
    }
    return nodesNotEnriched;
  }

  /**
   * The constructor of a "not necessarily linear" Discontinuity (Suitable to
   * represent a crack identified by nucleation phenomenon).
   * 
   * @param label Discontinuity's label.
   * @param model The Model.
   * @param element An any element that is crossed by this discontinuity
   * (Identified by nucleation phenomenon).
   * @param methodApproach The String that distinguishes which method is used
   * (GFEM or SGFEM).
   * @param heavisideApproach The String that distinguishes which heaviside
   * function is used (Standard or Linear).
   * @throws Exception
   */

  public DiscontinuityByGfem(String label, GFemModelDiscreteCrack model, Element element, String methodApproach, String heavisideApproach) throws Exception {
    this.label = label;
    this.model = model;
    this.increment = ((GFemModelDiscreteCrack) model).getCrackIncrement();
    this.elements = model.getElementsList();
    this.methodApproach = methodApproach;
    this.heavisideApproach = heavisideApproach;

    if (this.isPolyEnrActivated) {
      this.polyEnrich = new PolynomialEnrichment();
      ArrayList<Integer> enrichX = new ArrayList<Integer>();
      ArrayList<Integer> enrichY = new ArrayList<Integer>();
      ArrayList<Integer> enrichZ = new ArrayList<Integer>();
      // P2 incompleto
      enrichX.add(2);
      enrichX.add(0);
      enrichY.add(0);
      enrichY.add(2);
      enrichZ.add(0);
      enrichZ.add(0);
      ((PolynomialEnrichment) this.polyEnrich).setEnrichmentParameters(enrichX, enrichY, enrichZ);
      this.polyEnrich.setLabel("Poly - " + label);
      if (this.methodApproach.trim().equals("SGFEM")) {
        this.polyEnrich = new StableEnrichmentType(this.polyEnrich);
      }
    }

    if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
    } else if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
       ((DiscontinuousEnrichment) enrich).setStable(true);
       enrich = new StableEnrichmentType(enrich);
       ((StableEnrichmentType) enrich).setK(0.1);
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
      enrich = new StableEnrichmentType(enrich);
    }
    this.buildCrack(element);
  }

  /**
   * Build a crack through the representation of a "not necessarily linear"
   * Discontinuity by the nodal enrichment with discontinuous function.
   * 
   * @param element An any element that is crossed by this discontinuity
   * (Identified by nucleation phenomenon).
   * @throws Exception
   */
  public void buildCrack(Element element) throws Exception {
    ArrayList<ElementLine> currentElementEdges;
    ArrayList<IPoint3d> vertices;
    IPoint3d centroid;
    IPoint3d directionVector;
    IPoint3d directionPoint;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d intersection;

    Element[] extremityElements = this.locateNucleatedExtremityElements(element);
    this.locateElmWithNucleationPhenomenon(extremityElements);

    // Sets the first and the last point of this (initial) discontinuity.
    currentElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    centroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    directionVector = this.getInitialSegmentDirectionByNonLocalPrincipalStrain(firstElement, centroid);
    // directionVector =
    // this.getInitialSegmentDirectionByNonLocalPrincipalStress(firstElement,
    // centroid);
    directionPoint = new IPoint3d(centroid.getX() + directionVector.getX(), centroid.getY() + directionVector.getY(), centroid.getZ() + directionVector.getZ());
    // Computing theta for discontinuity direction computation in next steps
    IPoint3d directionAux = (IPoint3d) directionVector.clone();
    this.theta0 = this.getThetaOnPropagation(directionAux);
    for (int i = 0; i < currentElementEdges.size(); i++) {
      pIni = currentElementEdges.get(i).getNodes().get(0);
      pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
      intersection = ComputationalGeometry.intersectionIncludingExtension(centroid, directionPoint, pIni, pFin);
      if (intersection != null) {
        if (ComputationalGeometry.isPointOnStraightLine(intersection, pIni, pFin)) {
          if (firstPoint == null) {
            this.firstPoint = intersection;
          } else {
            this.lastPoint = intersection;
            break;
          }
        }
      }
    }

    // Stores the (initially) only one element that interacts with this
    // discontinuity.
    elemDiscontinuity.add(firstElement);

    // Stores in this element the information relating to its split.
    ((GFemElementDiscreteCrack) firstElement).setSplit(true);
    ((GFemElementDiscreteCrack) firstElement).setFullyDivided(true);

    // Sets the first and the second point of interaction of this discontinuity
    // with this intercepted element.
    firstElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstPoint);
    firstElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, lastPoint);

    // Print the first and second point of intersection of this discontinuity
    // with the (initially) only one element.
    System.out.println("\nThe element where starts the discontinuity " + label + ": \n");
    pIni = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
    pFin = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
    System.out.println(firstElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

    if (this.model instanceof NonLocalGFemModelDiscreteCrack) {
      for (int i = 0; i < elemDiscontinuity.size(); i++) {
        if (!(elemDiscontinuity.get(i).getConstitutiveModel() instanceof LinearElasticConstModel)) {
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setCurrentDamageForCohesiveLaw(((GFemModelDiscreteCrack) this.model).getCurrentDamageForCohesiveLaw());
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setCriticalEquivalentStrain(((GFemModelDiscreteCrack) this.model).getCriticalEquivalentStrain());
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).changeElmMaterialForCohesivePropagation();
        }
      }
    }

    // Sets the parameters for consideration of cohesion in the segment of the
    // crack that splits this first element.
    this.setsCohesion(firstElement);

    // Sets the nodes that will not be enriched, among those belonging to the
    // (initially) only one element containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());

    nodesNotEnriched = this.selectNodesNotEnrichedForOneSingleElmCase4(firstElementEdges);

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < firstElement.getIncidence().size(); i++) {
      if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
        nodesToBeEnriched.add(firstElement.getIncidence().get(i).getNode());
        allNodesEnrichedWithHeaviside.add(firstElement.getIncidence().get(i).getNode());
      }
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnriched, this.enrich);

    ((GFemElementDiscreteCrack) lastElement).getListOfCracks().add(this);

    this.setThisTheFirstCrackSegment(true);
    this.setThisTheLastCrackSegment(true);
    this.setNextFirstReferenceElement(this.firstElement);
    this.setNextLastReferenceElement(this.lastElement);

    if (this.referenceCrackLabel.equals("")) {
      this.setReferenceCrackLabel(this.label);
    }
    // Finalize the build of this discontinuity through the propagation
    // evaluated by the update method.

    if (this.model.isPropagationWithOnlyHeavisideFunctions()) {
      this.updateForPropagationWithHeavisideOnly();
    }
  }

  /**
   * Considering a first crack nucleation in an element, identified at the
   * GfemModel, this method locates the extremity elements of a possible line of
   * nucleated elements, assuring the coherence of the crack simulation model,
   * and helping to correctly assign the element where the crack begins.
   * 
   * @param element where the crack nucleation was first identified
   * @return extremityElements Array of elements that contain the both extremity
   * elements of the line of nucleated elements
   */

  public Element[] locateNucleatedExtremityElements(Element element) {

    ArrayList<ElementLine> elementEdges = element.getShape().getLines(element.getIncidence());
    ArrayList<ElementLine> currentElementEdges;
    ArrayList<IPoint3d> vertices;
    IPoint3d elementCentroid;
    IPoint3d centroid;
    IPoint3d directionVector;
    IPoint3d elementDirectionPoint;
    IPoint3d directionPoint;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d intersection;
    IPoint3d inputIntersection;

    Element[] extremityElements = new Element[2];
    int foundIntersections = 0;

    // Sets the possible direction of alignment of elements intercepted by this
    // discontinuity by defining the two extremity elements.

    Element currentElement = element;
    currentElementEdges = elementEdges;
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    elementCentroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    directionVector = this.getInitialSegmentDirectionByNonLocalPrincipalStrain(currentElement, elementCentroid);
    elementDirectionPoint = new IPoint3d(elementCentroid.getX() + directionVector.getX(), elementCentroid.getY() + directionVector.getY(), elementCentroid.getZ() + directionVector.getZ());
    for (int i = 0; i < elementEdges.size(); i++) {
      if (foundIntersections < 2) {
        pIni = elementEdges.get(i).getNodes().get(0);
        pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
        intersection = ComputationalGeometry.intersectionIncludingExtension(elementCentroid, elementDirectionPoint, pIni, pFin);
        if (intersection != null) {
          if (ComputationalGeometry.isPointOnStraightLine(intersection, pIni, pFin)) {
            outerloop: do {
              extremityElements[foundIntersections] = currentElement;

              if (currentElement != element) {
                inputIntersection = intersection;
                currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
                vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
                for (int j = 0; j < currentElementEdges.size(); j++) {
                  vertices.add(currentElementEdges.get(j).getNodes().get(0));
                }
                centroid = ComputationalGeometry.barycentre2(vertices).getCoords();
                directionVector = this.getInitialSegmentDirectionByNonLocalPrincipalStrain(currentElement, centroid);
                directionPoint = new IPoint3d(centroid.getX() + directionVector.getX(), centroid.getY() + directionVector.getY(), centroid.getZ() + directionVector.getZ());
                for (int j = 0; j < currentElementEdges.size(); j++) {
                  pIni = currentElementEdges.get(j).getNodes().get(0);
                  pFin = currentElementEdges.get(j).getNodes().get(currentElementEdges.get(j).getNodes().size() - 1);
                  if (!ComputationalGeometry.isPointOnStraightLine(inputIntersection, pIni, pFin)) {
                    intersection = ComputationalGeometry.intersectionIncludingExtension(centroid, directionPoint, pIni, pFin);
                    if (intersection != null) {
                      if (ComputationalGeometry.isPointOnStraightLine(intersection, pIni, pFin)) {
                        break;
                      }
                    }
                  }
                }
              }

              for (int j = 0; j < elements.size(); j++) {
                if ((elements.get(j) != currentElement) && elements.get(j).getIncidence().contains(pIni) && elements.get(j).getIncidence().contains(pFin)) {
                  currentElement = elements.get(j);
                  break;
                }
                if (j == (elements.size() - 1)) {
                  break outerloop;
                }
              }
            } while (((GFemElementDiscreteCrack) currentElement).checksStrainLocalization());

            currentElement = element;
            foundIntersections++;
          }
        }
      } else {
        break;
      }
    }
    return extremityElements;
  }

  /**
   * This method locates the very first element where a crack begins
   * (nucleates), considering the nucleation phenomenon. One of the extremity
   * elements, obtained in the method locateNucleatedExtremityElements, is
   * selected through the analysis of the larger principal strain in elements
   * integration points.
   * 
   * @param extremityElements Array of elements that contain the both extremity
   * elements of the line of nucleated elements
   */

  public void locateElmWithNucleationPhenomenon(Element[] extremityElements) {

    if (extremityElements[0] == extremityElements[1]) {
      this.firstElement = extremityElements[0];
      this.lastElement = extremityElements[0]; // Initializes this discontinuity
      // with only one element.
    } else {
      ArrayList<Double> largerPrincipalStrains;
      ListIterator<Degeneration> mps;

      // Larger principal strain in the element stored in extremityElements[0].
      largerPrincipalStrains = new ArrayList<Double>();
      mps = extremityElements[0].getDegenerations().listIterator();
      while (mps.hasNext()) {
        largerPrincipalStrains.add(extremityElements[0].getAnalysisModel().getPrincipalValues(extremityElements[0].getPointInternalVariables(mps.next())).getElement(0));
      }
      double largerStrainExtremityElement0 = Collections.max(largerPrincipalStrains);

      // Larger principal strain in the element stored in extremityElements[1].
      largerPrincipalStrains = new ArrayList<Double>();
      mps = extremityElements[1].getDegenerations().listIterator();
      while (mps.hasNext()) {
        largerPrincipalStrains.add(extremityElements[1].getAnalysisModel().getPrincipalValues(extremityElements[1].getPointInternalVariables(mps.next())).getElement(0));
      }
      double largerStrainExtremityElement1 = Collections.max(largerPrincipalStrains);

      // Evaluates the element at larger strain and sets the first element of
      // this discontinuity.
      if (largerStrainExtremityElement0 >= largerStrainExtremityElement1) {
        this.firstElement = extremityElements[0];
        this.lastElement = extremityElements[0]; // Initializes this
        // discontinuity with only one
        // element.
      } else {
        this.firstElement = extremityElements[1];
        this.lastElement = extremityElements[1]; // Initializes this
        // discontinuity with only one
        // element.
      }
    }
  }

  /**
   * Updates the representation of this discontinuity due to the propagation.
   * 
   * @throws Exception
   */

  public void update() throws Exception {

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;
    ArrayList<ElementLine> currentElementEdges;
    IPoint3d pIni;
    IPoint3d pFin;
    ElementLine edgeDiscontinuityTip;
    Element currentElement;
    boolean propagation;
    IPoint3d firstElementPoint;
    IPoint3d secondElementPoint;
    IPoint3d directionVector;

    // Initializing crack increment for notches
    if (this.increment == 0.0) {
      this.increment = ((GFemModelDiscreteCrack) model).getCrackIncrement();
    }

    // Update first point.
    if (isThisTheFirstCrackSegment) {
      propagation = true;
      while (propagation) {
        currentElement = null;
        if (ComputationalGeometry.isPointInPolygon(firstPoint, firstElement.getVertices())) {
          currentElement = firstElement;
        } else {
          firstElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());
          edgeDiscontinuityTip = null;
          for (int i = 0; i < firstElementEdges.size(); i++) {
            pIni = firstElementEdges.get(i).getNodes().get(0);
            pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
            if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
              edgeDiscontinuityTip = firstElementEdges.get(i);
              break;
            }
          }
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              if (elements.get(i) != firstElement) {
                currentElement = elements.get(i);
                break;
              }
            }
          }
        }

        if (currentElement == null) {
          propagation = false;
        } else {
          ArrayList<Degeneration> degenerations = this.getListOfDegenerationsForCrackPropagationCriteria(currentElement, this.firstPoint, this.lastPoint);
          if (((GFemElementDiscreteCrack) currentElement).checksStrainLocalization(degenerations)) {
            currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
            if (currentElement.getConstitutiveModel().getClass().getSimpleName().equals(LinearElasticConstModel.class.getSimpleName())
                && !(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
              directionVector = this.getDiscontinuityDirectionBySifs(currentElement, firstPoint);
              // } else if
              // (currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))
              // {
              // ((GFemModelDiscreteCrack)
              // this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack)
              // currentElement).getCurrentDamageForCohesiveLaw());
              // ((GFemModelDiscreteCrack)
              // this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack)
              // currentElement).getCriticalEquivalentStrain());
              // directionVector =
              // this.getDiscontinuityDirectionByNonLocalDamage(currentElement,
              // lastPoint, firstPoint);
            } else {
              ((GFemModelDiscreteCrack) this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack) currentElement).getCurrentDamageForCohesiveLaw());
              ((GFemModelDiscreteCrack) this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack) currentElement).getCriticalEquivalentStrain());
              directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, lastPoint, firstPoint);
            }
            double norm = 1.0 / Math.sqrt(directionVector.getX() * directionVector.getX() + directionVector.getY() * directionVector.getY() + directionVector.getZ() * directionVector.getZ());
            directionVector.scale(norm);
            this.nextFirstPoint = new IPoint3d(firstPoint.getX() + this.increment * directionVector.getX(), firstPoint.getY() + this.increment * directionVector.getY(),
                firstPoint.getZ() + this.increment * directionVector.getZ());
            this.nextFirstTheta0 = this.getThetaOnPropagation(directionVector);

            IPoint3d intersection;

            if (!this.isThisPointInOrOnDomain(this.nextFirstPoint, this.model)) {
              firstElementPoint = this.firstPoint;
              secondElementPoint = this.nextFirstPoint;
              edgeDiscontinuityTip = null;
              for (int i = 0; i < currentElementEdges.size(); i++) {
                pIni = currentElementEdges.get(i).getNodes().get(0);
                pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);

                intersection = ComputationalGeometry.intersection(firstElementPoint, secondElementPoint, pIni, pFin);
                if (intersection != null) {
                  if (ComputationalGeometry.isPointOnStraightLine(intersection, pIni, pFin)) {
                    this.nextFirstPoint = intersection;
                    break;
                  }
                }
              }
            }

            // Print the first and second point of intersection of this
            // discontinuity, due propagation of its first point, with the
            // current
            // first element.
            System.out.println("New FirstPoint: " + nextFirstPoint.getX() + " " + nextFirstPoint.getY() + " " + nextFirstPoint.getZ());

            this.setThisTheFirstCrackSegment(false);

            propagation = false;

          } else {
            propagation = false;
          }
        }
      }
    }

    // Update last point.
    if (isThisTheLastCrackSegment) {
      propagation = true;
      while (propagation) {
        currentElement = null;
        if (ComputationalGeometry.isPointInPolygon(lastPoint, lastElement.getVertices())) {
          currentElement = lastElement;
        } else {
          lastElementEdges = lastElement.getShape().getLines(lastElement.getIncidence());
          edgeDiscontinuityTip = null;
          for (int i = 0; i < lastElementEdges.size(); i++) {
            pIni = lastElementEdges.get(i).getNodes().get(0);
            pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
            if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
              edgeDiscontinuityTip = lastElementEdges.get(i);
              break;
            }
          }
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              if (elements.get(i) != lastElement) {
                currentElement = elements.get(i);
                break;
              }
            }
          }
        }

        if (currentElement == null) {
          propagation = false;
        } else {
          ArrayList<Degeneration> degenerations = this.getListOfDegenerationsForCrackPropagationCriteria(currentElement, this.lastPoint, this.firstPoint);
          if (((GFemElementDiscreteCrack) currentElement).checksStrainLocalization(degenerations)) {
            currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
            if (currentElement.getConstitutiveModel().getClass().getSimpleName().equals(LinearElasticConstModel.class.getSimpleName())
                && !(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
              directionVector = this.getDiscontinuityDirectionBySifs(currentElement, lastPoint);
              // } else if
              // (currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))
              // {
              // ((GFemModelDiscreteCrack)
              // this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack)
              // currentElement).getCurrentDamageForCohesiveLaw());
              // ((GFemModelDiscreteCrack)
              // this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack)
              // currentElement).getCriticalEquivalentStrain());
              // directionVector =
              // this.getDiscontinuityDirectionByNonLocalDamage(currentElement,
              // firstPoint, lastPoint);
            } else {
              ((GFemModelDiscreteCrack) this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack) currentElement).getCurrentDamageForCohesiveLaw());
              ((GFemModelDiscreteCrack) this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack) currentElement).getCriticalEquivalentStrain());
              // directionVector =
              // this.getDiscontinuityDirectionByNonLocalPrincipalStress(currentElement,
              // lastPoint);
              directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, firstPoint, lastPoint);
            }
            double norm = 1.0 / Math.sqrt(directionVector.getX() * directionVector.getX() + directionVector.getY() * directionVector.getY() + directionVector.getZ() * directionVector.getZ());
            directionVector.scale(norm);
            firstElementPoint = lastPoint;
            this.nextLastPoint = new IPoint3d(lastPoint.getX() + this.increment * directionVector.getX(), lastPoint.getY() + this.increment * directionVector.getY(),
                lastPoint.getZ() + this.increment * directionVector.getZ());
            this.nextLastTheta0 = this.getThetaOnPropagation(directionVector);

            IPoint3d intersection;

            if (!this.isThisPointInOrOnDomain(this.nextLastPoint, this.model)) {
              firstElementPoint = lastPoint;
              secondElementPoint = nextLastPoint;
              edgeDiscontinuityTip = null;
              for (int i = 0; i < currentElementEdges.size(); i++) {
                pIni = currentElementEdges.get(i).getNodes().get(0);
                pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);

                intersection = ComputationalGeometry.intersection(firstElementPoint, secondElementPoint, pIni, pFin);
                if (intersection != null) {
                  if (ComputationalGeometry.isPointOnStraightLine(intersection, pIni, pFin)) {

                    this.nextLastPoint = intersection;
                    break;
                  }
                }
              }
            }

            System.out.println(" Next Last point: " + nextLastPoint.getX() + " " + nextLastPoint.getY() + " " + nextLastPoint.getZ());

            this.setThisTheLastCrackSegment(false);

            propagation = false;

          } else {
            propagation = false;
          }
        }
      }
    }

    if (this.referenceCrackLabel.equals(""))

    {
      this.setReferenceCrackLabel(this.label);
    }
  }

  public void updateForPropagationWithHeavisideOnly() throws Exception {

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;
    ArrayList<ElementLine> currentElementEdges;
    IPoint3d pIni;
    IPoint3d pFin;
    ElementLine edgeDiscontinuityTip;
    Element currentElement;
    boolean propagation;
    IPoint3d extendedIntersection;
    IPoint3d firstElementPoint;
    IPoint3d secondElementPoint;
    IPoint3d directionVector;
    ArrayList<Node> nodesNotEnriched = null;
    ElementLine oppositeEdge;

    if (this.isPolyEnrActivated) {
      if (this.polyEnrich == null) {
        this.polyEnrich = new PolynomialEnrichment();
        ArrayList<Integer> enrichX = new ArrayList<Integer>();
        ArrayList<Integer> enrichY = new ArrayList<Integer>();
        ArrayList<Integer> enrichZ = new ArrayList<Integer>();
        // P2 incompleto
        enrichX.add(2);
        enrichX.add(0);
        enrichY.add(0);
        enrichY.add(2);
        enrichZ.add(0);
        enrichZ.add(0);
        ((PolynomialEnrichment) this.polyEnrich).setEnrichmentParameters(enrichX, enrichY, enrichZ);
        this.polyEnrich.setLabel("Poly - " + label);
        if (this.methodApproach.trim().equals("SGFEM")) {
          this.polyEnrich = new StableEnrichmentType(this.polyEnrich);
        }
      }
    }

    // Update first point.
    propagation = true;
    while (propagation) {
      currentElement = null;
      if (ComputationalGeometry.isPointInPolygon(firstPoint, firstElement.getVertices())) {
        currentElement = firstElement;
      } else {
        firstElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());
        edgeDiscontinuityTip = null;
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            edgeDiscontinuityTip = firstElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        for (int i = 0; i < elements.size(); i++) {
          if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
            if (elements.get(i) != firstElement) {
              currentElement = elements.get(i);
              break;
            }
          }
        }
      }

      if (currentElement == null) {
        propagation = false;
      } else if (((GFemElementDiscreteCrack) currentElement).checksStrainLocalization()) {
        if (currentElement == firstElement) {
          currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
          firstElementPoint = firstPoint;
          secondElementPoint = (IPoint3d) currentElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          edgeDiscontinuityTip = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(firstElementPoint) < extendedIntersection.distance(secondElementPoint)) {
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, extendedIntersection);
                  firstPoint = extendedIntersection;
                  edgeDiscontinuityTip = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its first point, with the current
          // first element.
          System.out.println("\nCurrent first element containing the discontinuity " + label + ", due propagation of its first point: \n");
          pIni = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(firstElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the nodes that will not be enriched, among those belonging to
          // the current first element containing this discontinuity.
          nodesNotEnriched = new ArrayList<Node>();

          boolean isOuterContourEdge = true;
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          int cont = 0;
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              cont++;
              if (cont == 2) {
                isOuterContourEdge = false;
                break;
              }
            }
          }

          if (!isOuterContourEdge) {
            for (int i = 0; i < edgeDiscontinuityTip.getNodes().size(); i++) {
              nodesNotEnriched.add(edgeDiscontinuityTip.getNodes().get(i).getNode());
            }
          }

          oppositeEdge = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(secondElementPoint) < extendedIntersection.distance(firstElementPoint)) {
                  oppositeEdge = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          for (int i = 0; i < oppositeEdge.getNodes().size(); i++) {
            if (!nodesNotEnriched.contains(oppositeEdge.getNodes().get(i).getNode())) {
              nodesNotEnriched.add(oppositeEdge.getNodes().get(i).getNode());
            }
          }

        } else {
          currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
          IPoint3d lastLastPoint = (IPoint3d) elemDiscontinuity.get(elemDiscontinuity.size() - 1).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          IPoint3d previousDirection = new IPoint3d(firstPoint.getX() - lastLastPoint.getX(), firstPoint.getY() - lastLastPoint.getY(), firstPoint.getZ() - lastLastPoint.getZ());
          double scale = 1.0 / (firstPoint.distance(lastLastPoint));
          previousDirection.scale(scale);
          this.theta0 = this.getThetaOnPropagation(previousDirection);
          if (currentElement.getConstitutiveModel().getClass().getSimpleName().equals(LinearElasticConstModel.class.getSimpleName())
              && !(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
            directionVector = this.getDiscontinuityDirectionBySifs(currentElement, firstPoint);
            // directionVector =
            // this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement,
            // this.getAllPoints().get(1), firstPoint);
          } else {
            ((GFemModelDiscreteCrack) this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack) currentElement).getCurrentDamageForCohesiveLaw());
            ((GFemModelDiscreteCrack) this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack) currentElement).getCriticalEquivalentStrain());
            directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, this.getAllPoints().get(1), firstPoint);
          }
          firstElementPoint = new IPoint3d(firstPoint.getX() + directionVector.getX(), firstPoint.getY() + directionVector.getY(), firstPoint.getZ() + directionVector.getZ());
          secondElementPoint = firstPoint;
          edgeDiscontinuityTip = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            if (!ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
              extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
              if (extendedIntersection != null) {
                if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                  elemDiscontinuity.add(currentElement);
                  ((GFemElementDiscreteCrack) currentElement).setSplit(true);
                  ((GFemElementDiscreteCrack) currentElement).setFullyDivided(true);
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, extendedIntersection);
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, secondElementPoint);
                  firstPoint = extendedIntersection;
                  firstElement = currentElement;
                  edgeDiscontinuityTip = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          this.nextLastTheta0 = this.getThetaOnPropagation(directionVector);

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its first point, with the current
          // first element.
          System.out.println("\nCurrent first element containing the discontinuity " + label + ", due propagation of its first point: \n");
          pIni = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(firstElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the parameters for consideration of cohesion in the segment of
          // the crack that splits this first element.
          this.setsCohesion(firstElement);

          // Sets the nodes that will not be enriched, among those belonging to
          // the current first element containing this discontinuity.
          nodesNotEnriched = new ArrayList<Node>();

          boolean isOuterContourEdge = true;
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          int cont = 0;
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              cont++;
              if (cont == 2) {
                isOuterContourEdge = false;
                break;
              }
            }
          }

          if (!isOuterContourEdge) {
            for (int i = 0; i < edgeDiscontinuityTip.getNodes().size(); i++) {
              nodesNotEnriched.add(edgeDiscontinuityTip.getNodes().get(i).getNode());
            }
          }
        }

        // Sets nodes to be enriched.
        ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
        for (int i = 0; i < firstElement.getIncidence().size(); i++) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode()) && !enrichedNodes.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesToBeEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }

        ((GFemElementDiscreteCrack) firstElement).getListOfCracks().add(this);

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched, this.enrich);

        if (this.isPolyEnrActivated) {
          this.enrichingNodes(nodesToBeEnriched, this.polyEnrich);
        }

      } else {
        propagation = false;
      }
    }
    // }

    // Update last point.
    propagation = true;
    while (propagation) {
      currentElement = null;
      if (ComputationalGeometry.isPointInPolygon(lastPoint, lastElement.getVertices())) {
        currentElement = lastElement;
      } else {
        lastElementEdges = lastElement.getShape().getLines(lastElement.getIncidence());
        edgeDiscontinuityTip = null;
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            edgeDiscontinuityTip = lastElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        for (int i = 0; i < elements.size(); i++) {
          if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
            if (elements.get(i) != lastElement) {
              currentElement = elements.get(i);
              break;
            }
          }
        }
      }

      if (currentElement == null) {
        propagation = false;
      } else if (((GFemElementDiscreteCrack) currentElement).checksStrainLocalization()) {
        if (currentElement == lastElement) {
          currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
          firstElementPoint = (IPoint3d) currentElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          secondElementPoint = lastPoint;
          edgeDiscontinuityTip = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(secondElementPoint) < extendedIntersection.distance(firstElementPoint)) {
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, extendedIntersection);
                  lastPoint = extendedIntersection;
                  edgeDiscontinuityTip = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its last point, with the current
          // last element.
          System.out.println("\nCurrent last element containing the discontinuity " + label + ", due propagation of its last point: \n");
          pIni = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(lastElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the nodes that will not be enriched, among those belonging to
          // the current last element containing this discontinuity.
          nodesNotEnriched = new ArrayList<Node>();

          boolean isOuterContourEdge = true;
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          int cont = 0;
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              cont++;
              if (cont == 2) {
                isOuterContourEdge = false;
                break;
              }
            }
          }

          if (!isOuterContourEdge) {
            for (int i = 0; i < edgeDiscontinuityTip.getNodes().size(); i++) {
              nodesNotEnriched.add(edgeDiscontinuityTip.getNodes().get(i).getNode());
            }
          }

          oppositeEdge = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(firstElementPoint) < extendedIntersection.distance(secondElementPoint)) {
                  oppositeEdge = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          for (int i = 0; i < oppositeEdge.getNodes().size(); i++) {
            if (!nodesNotEnriched.contains(oppositeEdge.getNodes().get(i).getNode())) {
              nodesNotEnriched.add(oppositeEdge.getNodes().get(i).getNode());
            }
          }

        } else {
          currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());
          IPoint3d lastFirstPoint = (IPoint3d) elemDiscontinuity.get(elemDiscontinuity.size() - 1).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          IPoint3d previousDirection = new IPoint3d(lastPoint.getX() - lastFirstPoint.getX(), lastPoint.getY() - lastFirstPoint.getY(), lastPoint.getZ() - lastFirstPoint.getZ());
          double scale = 1.0 / (lastPoint.distance(lastFirstPoint));
          previousDirection.scale(scale);
          this.theta0 = this.getThetaOnPropagation(previousDirection);
          if (currentElement.getConstitutiveModel().getClass().getSimpleName().equals(LinearElasticConstModel.class.getSimpleName())
              && !(currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))) {
            directionVector = this.getDiscontinuityDirectionBySifs(currentElement, lastPoint);
            // } else if
            // (currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE"))
            // {
            // directionVector =
            // this.getDiscontinuityDirectionByNonLocalDamage(currentElement,
            // this.getAllPoints().get(this.getAllPoints().size() - 2),
            // lastPoint);
          } else {
            ((GFemModelDiscreteCrack) this.model).setCurrentDamageForCohesiveLaw(((GFemElementDiscreteCrack) currentElement).getCurrentDamageForCohesiveLaw());
            ((GFemModelDiscreteCrack) this.model).setCriticalEquivalentStrain(((GFemElementDiscreteCrack) currentElement).getCriticalEquivalentStrain());
            directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, this.getAllPoints().get(this.getAllPoints().size() - 2), lastPoint);
          }
          firstElementPoint = lastPoint;
          secondElementPoint = new IPoint3d(lastPoint.getX() + directionVector.getX(), lastPoint.getY() + directionVector.getY(), lastPoint.getZ() + directionVector.getZ());
          edgeDiscontinuityTip = null;
          for (int i = 0; i < currentElementEdges.size(); i++) {
            pIni = currentElementEdges.get(i).getNodes().get(0);
            pFin = currentElementEdges.get(i).getNodes().get(currentElementEdges.get(i).getNodes().size() - 1);
            if (!ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
              extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, secondElementPoint, pIni, pFin);
              if (extendedIntersection != null) {
                if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                  elemDiscontinuity.add(currentElement);
                  ((GFemElementDiscreteCrack) currentElement).setSplit(true);
                  ((GFemElementDiscreteCrack) currentElement).setFullyDivided(true);
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstElementPoint);
                  currentElement.setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, extendedIntersection);
                  lastPoint = extendedIntersection;
                  lastElement = currentElement;
                  edgeDiscontinuityTip = currentElementEdges.get(i);
                  break;
                }
              }
            }
          }

          this.nextLastTheta0 = this.getThetaOnPropagation(directionVector);

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its last point, with the current
          // last element.
          System.out.println("\nCurrent last element containing the discontinuity " + label + ", due propagation of its last point: \n");
          pIni = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(lastElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the parameters for consideration of cohesion in the segment of
          // the crack that splits this last element.
          this.setsCohesion(lastElement);

          // Sets the nodes that will not be enriched, among those belonging to
          // the current last element containing this discontinuity.
          nodesNotEnriched = new ArrayList<Node>();

          boolean isOuterContourEdge = true;
          pIni = edgeDiscontinuityTip.getNodes().get(0);
          pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
          int cont = 0;
          for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
              cont++;
              if (cont == 2) {
                isOuterContourEdge = false;
                break;
              }
            }
          }

          if (!isOuterContourEdge) {
            for (int i = 0; i < edgeDiscontinuityTip.getNodes().size(); i++) {
              nodesNotEnriched.add(edgeDiscontinuityTip.getNodes().get(i).getNode());
            }
          }
        }

        // Sets nodes to be enriched.
        ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
        for (int i = 0; i < lastElement.getIncidence().size(); i++) {
          if (!nodesNotEnriched.contains(lastElement.getIncidence().get(i).getNode()) && !enrichedNodes.contains(lastElement.getIncidence().get(i).getNode())) {
            nodesToBeEnriched.add(lastElement.getIncidence().get(i).getNode());
          }
        }

        ((GFemElementDiscreteCrack) lastElement).getListOfCracks().add(this);

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched, this.enrich);

        if (this.isPolyEnrActivated) {
          this.enrichingNodes(nodesToBeEnriched, this.polyEnrich);
        }

      } else {
        propagation = false;
      }
    }
    // }
  }

  public DiscontinuityByGfem(String referenceCrackLabel, String label, IPoint3d firstPoint, IPoint3d lastPoint, GFemModelDiscreteCrack model, String methodApproach, String heavisideApproach,
      ArrayList<Node> allNodesEnrichedWithHeaviside, boolean isFirstCrack, boolean isLastCrack, double firstTheta0, double lastTheta0, Element referenceElement) {

    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.referenceCrackLabel = referenceCrackLabel;
    this.referenceElement = referenceElement;
    this.model = model;
    this.increment = ((GFemModelDiscreteCrack) model).getCrackIncrement();
    this.methodApproach = methodApproach;
    this.heavisideApproach = heavisideApproach;
    this.allNodesEnrichedWithHeaviside = allNodesEnrichedWithHeaviside;
    this.isThisTheFirstCrackSegment = isFirstCrack;
    this.isThisTheLastCrackSegment = isLastCrack;
    this.elements = model.getElementsList();

    if (this.isPolyEnrActivated) {
      this.polyEnrich = new PolynomialEnrichment();
      ArrayList<Integer> enrichX = new ArrayList<Integer>();
      ArrayList<Integer> enrichY = new ArrayList<Integer>();
      ArrayList<Integer> enrichZ = new ArrayList<Integer>();
      // P2 incompleto
      enrichX.add(2);
      enrichX.add(0);
      enrichY.add(0);
      enrichY.add(2);
      enrichZ.add(0);
      enrichZ.add(0);
      ((PolynomialEnrichment) this.polyEnrich).setEnrichmentParameters(enrichX, enrichY, enrichZ);
      this.polyEnrich.setLabel("Poly - " + label);
      if (this.methodApproach.trim().equals("SGFEM")) {
        this.polyEnrich = new StableEnrichmentType(this.polyEnrich);
      }
    }

    if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
      if (this.isThisTheFirstCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrFirstP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.firstPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(firstTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        // crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      } else if (isThisTheLastCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrLastP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.lastPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(lastTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        // crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      }
    } else if (this.methodApproach.trim().equals("GFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
      if (this.isThisTheFirstCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrFirstP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.firstPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(firstTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
      } else if (isThisTheLastCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrLastP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.lastPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(lastTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
      }
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Standard")) {
      enrich = new DiscontinuousEnrichment();
      ((DiscontinuousEnrichment) enrich).setLabel(label);
      ((DiscontinuousEnrichment) enrich).setDiscontinuity(this);
       ((DiscontinuousEnrichment) enrich).setStable(true);
       enrich = new StableEnrichmentType(enrich);
       ((StableEnrichmentType) enrich).setK(0.1);
      if (this.isThisTheFirstCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrFirstP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.firstPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(firstTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      } else if (isThisTheLastCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrLastP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.lastPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(lastTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      }
    } else if (this.methodApproach.trim().equals("SGFEM") && this.heavisideApproach.trim().equals("Linear")) {
      enrich = new LinearDiscontinuousEnrichment();
      ((LinearDiscontinuousEnrichment) enrich).setLabel(label);
      ((LinearDiscontinuousEnrichment) enrich).setDiscontinuity(this);
      enrich = new StableEnrichmentType(enrich);
      if (this.isThisTheFirstCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrFirstP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.firstPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(firstTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      } else if (isThisTheLastCrackSegment) {
        crackTipEnrich = new CohesiveCrackTipEnrichment();
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setLabel(label + "-CrackTipEnrLastP");
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setInitialPoint(this.lastPoint);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setTheta0(lastTheta0);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setDiscontinuity(this);
        ((CohesiveCrackTipEnrichment) crackTipEnrich).setNumberOfFunctions(((GFemModelDiscreteCrack) this.model).getNumberOfTrigonometricCohesiveFunctions());
        crackTipEnrich = new StableEnrichmentType(crackTipEnrich);
      }
    }

    this.buildCrackSegment();

  }

  public void buildCrackSegment() {

    boolean onlyOneElement = false;
    IPoint3d pIni;
    IPoint3d pFin;
    boolean isFirstPointInsideElem = false;
    boolean isLastPointInsideElem = false;

    // Setting theta0
    IPoint3d directionVector = new IPoint3d();
    if (this.isThisTheFirstCrackSegment) {
      directionVector = new IPoint3d(-this.lastPoint.getX() + this.firstPoint.getX(), -this.lastPoint.getY() + this.firstPoint.getY(), -this.lastPoint.getZ() + this.firstPoint.getZ());
    } else if (this.isThisTheLastCrackSegment) {
      directionVector = new IPoint3d(this.lastPoint.getX() - this.firstPoint.getX(), this.lastPoint.getY() - this.firstPoint.getY(), this.lastPoint.getZ() - this.firstPoint.getZ());
    }
    double norm = 1.0 / Math.sqrt(directionVector.getX() * directionVector.getX() + directionVector.getY() * directionVector.getY() + directionVector.getZ() * directionVector.getZ());
    directionVector.scale(norm);
    this.theta0 = this.getThetaOnPropagation(directionVector);

    // Sets the element that contains the first point of this discontinuity.
    for (int i = 0; i < elements.size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          elemDiscontinuity.add(elements.get(i));
          onlyOneElement = true;
          // BRUNA BEGIN
          if (ComputationalGeometry.isPointOnPolygon(firstPoint, elements.get(i).getVertices()) && ComputationalGeometry.isPointOnPolygon(lastPoint, elements.get(i).getVertices())) {
            ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
            System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
          } else {
            ((GFemElementDiscreteCrack) elements.get(i)).setCrackTipInside(true);
            System.out.println("Set CRACK TIP INSIDE on element " + elements.get(i).getLabel());
          }
          // } else if (ComputationalGeometry.isPointOnPolygon(firstPoint,
          // elements.get(i).getVertices()) &&
          // ComputationalGeometry.isPointInPolygon(lastPoint,
          // elements.get(i).getVertices())) {
          // ((GFemElementDiscreteCrack)
          // elements.get(i)).setCrackTipInside(true);
          // System.out.println("Set CRACK TIP INSIDE on element " +
          // elements.get(i).getLabel());
          // } else if (!ComputationalGeometry.isPointOnPolygon(firstPoint,
          // elements.get(i).getVertices()) &&
          // !ComputationalGeometry.isPointInPolygon(lastPoint,
          // elements.get(i).getVertices())) {
          // ((GFemElementDiscreteCrack)
          // elements.get(i)).setCrackTipInside(true);
          // System.out.println("Set CRACK TIP INSIDE on element " +
          // elements.get(i).getLabel());
          // }
          // BRUNA END
          break;
        } else {
          if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
            isFirstPointInsideElem = true;
            elemDiscontinuity.add(elements.get(i));
            // BRUNA BEGIN
            // Important information for numerical integration redefinition
            // strategy
            // If the firstPoint is being updated, the crack tip is inside the
            // element.
            // If the lastPoint is being updated, one can conclude that the
            // crack has already crossed this element, since onlyOneElement =
            // false.
            // ((GFemElementDiscreteCrack)
            // elements.get(i)).setCrackTipInside(true);
            // System.out.println("Set CRACK TIP INSIDE on element " +
            // elements.get(i).getLabel());
            if (this.isThisTheFirstCrackSegment) {
              ((GFemElementDiscreteCrack) elements.get(i)).setCrackTipInside(true);
              System.out.println("Set CRACK TIP INSIDE on element " + elements.get(i).getLabel());
            } else if (this.isThisTheLastCrackSegment) {
              ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
              System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
            }
            // BRUNA END
            break;
          } else {
            // First point on polygon
            boolean stop = false;
            for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
              pIni = elements.get(i).getVertices().get(j);
              if ((j + 1) != elements.get(i).getVertices().size()) {
                pFin = elements.get(i).getVertices().get(j + 1);
              } else {
                pFin = elements.get(i).getVertices().get(0);
              }
              if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
                elemDiscontinuity.add(elements.get(i));
                stop = true;
                // BRUNA BEGIN
                // We don't need if in this case. If the first point is not in
                // polygon, then it is on polygon. Since onlyOneElement = false,
                // the first element is then necessarily fully divided.
                ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
                System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
                // if (ComputationalGeometry.isPointOnPolygon(firstPoint,
                // elements.get(i).getVertices())) {
                // ((GFemElementDiscreteCrack)
                // elements.get(i)).setFullyDivided(true);
                // System.out.println("Set FULLY DIVIDED on element " +
                // elements.get(i).getLabel());
                // }
                // BRUNA END
                break;
              }
            }
            if (stop) {
              break;
            }
          }
        }
      }
    }

    // Sets other elements, if more than one element interacts with this
    // discontinuity
    if (!onlyOneElement) {
      // Sets the element that contains the last point of this discontinuity.
      for (int i = 0; i < elements.size(); i++) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          if (ComputationalGeometry.isPointInPolygon(lastPoint, elements.get(i).getVertices())) {
            isLastPointInsideElem = true;
            elemDiscontinuity.add(elements.get(i));
            // BRUNA BEGIN
            if (this.isThisTheLastCrackSegment) {
              ((GFemElementDiscreteCrack) elements.get(i)).setCrackTipInside(true);
              System.out.println("Set CRACK TIP INSIDE on element " + elements.get(i).getLabel());
            } else if (this.isThisTheFirstCrackSegment) {
              ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
              System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
            }
            // ((GFemElementDiscreteCrack)
            // elements.get(i)).setCrackTipInside(true);
            // System.out.println("Set CRACK TIP INSIDE on element " +
            // elements.get(i).getLabel());
            // BRUNA END
            break;
          } else {
            boolean stop = false;
            for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
              pIni = elements.get(i).getVertices().get(j);
              if ((j + 1) != elements.get(i).getVertices().size()) {
                pFin = elements.get(i).getVertices().get(j + 1);
              } else {
                pFin = elements.get(i).getVertices().get(0);
              }
              if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
                elemDiscontinuity.add(elements.get(i));
                stop = true;
                // BRUNA BEGIN
                // We don't need if in this case. If the last point is not in
                // polygon, then it is on polygon. Since onlyOneElement = false,
                // the last element is then necessarily fully divided.
                ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
                System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
                // if (ComputationalGeometry.isPointOnPolygon(lastPoint,
                // elements.get(i).getVertices())) {
                // ((GFemElementDiscreteCrack)
                // elements.get(i)).setFullyDivided(true);
                // System.out.println("Set FULLY DIVIDED on element " +
                // elements.get(i).getLabel());
                // }
                // BRUNA END
                break;
              }
            }
            if (stop) {
              break;
            }
          }
        }
      }

      // Sets the other elements that interact with this discontinuity.
      for (int i = 0; i < elements.size(); i++) {
        for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
          pIni = elements.get(i).getVertices().get(j);
          if ((j + 1) != elements.get(i).getVertices().size()) {
            pFin = elements.get(i).getVertices().get(j + 1);
          } else {
            pFin = elements.get(i).getVertices().get(0);
          }
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            if (!elemDiscontinuity.contains(elements.get(i))) {
              elemDiscontinuity.add(elements.get(i));
              // BRUNA BEGIN
              ((GFemElementDiscreteCrack) elements.get(i)).setFullyDivided(true);
              System.out.println("Set FULLY DIVIDED on element " + elements.get(i).getLabel());
              // BRUNA END
              break;
            }
          }
        }
      }
    }

    // Stores in these elements the information relating to their split, and
    // sets
    // its cohesion
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setSplit(true);
    }

    // Stores the first and last element that interact with this discontinuity.
    if (onlyOneElement) {
      firstElement = elemDiscontinuity.get(0);
      lastElement = firstElement;
    } else {
      firstElement = elemDiscontinuity.get(0);
      lastElement = elemDiscontinuity.get(1);
    }

    if (onlyOneElement) {
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstPoint);
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, lastPoint);

      // Numerical integration redefinition
      // Sets the crack intersection point for triangulation, if it exists
      this.computeCrackIntersectionPointForNumericalIntegrationRedefinition(elemDiscontinuity.get(0));

    } else {
      // The first element.
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, firstPoint);
      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        }
      }

      // The last element.
      for (int i = 0; i < elemDiscontinuity.get(1).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(1).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(1).getVertices().size()) {
          pFin = elemDiscontinuity.get(1).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(1).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        }
      }
      elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, lastPoint);

      // Numerical integration redefinition
      // Sets the crack intersection point for triangulation, if it exists

      if (this.isThisTheFirstCrackSegment) {
        this.computeCrackIntersectionPointForNumericalIntegrationRedefinition(elemDiscontinuity.get(0));
      } else if (this.isThisTheLastCrackSegment) {
        this.computeCrackIntersectionPointForNumericalIntegrationRedefinition(elemDiscontinuity.get(1));
      }

      // The other elements.
      ArrayList<IPoint3d> intersection = new ArrayList<IPoint3d>(2);
      for (int i = 2; i < elemDiscontinuity.size(); i++) {
        intersection.clear();
        for (int j = 0; j < elemDiscontinuity.get(i).getVertices().size(); j++) {
          pIni = elemDiscontinuity.get(i).getVertices().get(j);
          if ((j + 1) != elemDiscontinuity.get(i).getVertices().size()) {
            pFin = elemDiscontinuity.get(i).getVertices().get(j + 1);
          } else {
            pFin = elemDiscontinuity.get(i).getVertices().get(0);
          }
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            intersection.add(ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
            if (intersection.size() == 2) {
              if (firstPoint.distance(intersection.get(0)) < firstPoint.distance(intersection.get(1))) {
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, intersection.get(0));
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, intersection.get(1));
              } else {
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT, intersection.get(1));
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT, intersection.get(0));
              }
              break;
            }
          }
        }
      }
    }

    // Print the first and second point of intersection of this discontinuity
    // with each element.
    System.out.println("\nElements that contain the discontinuity " + label + ": \n");
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      pIni = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
      System.out.println(
          elemDiscontinuity.get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
    }

    // Checking the transformation material for C-D models

    if (this.model instanceof NonLocalGFemModelDiscreteCrack) {
      for (int i = 0; i < elemDiscontinuity.size(); i++) {
        if (!(elemDiscontinuity.get(i).getConstitutiveModel() instanceof LinearElasticConstModel)) {
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setCurrentDamageForCohesiveLaw(((GFemModelDiscreteCrack) this.model).getCurrentDamageForCohesiveLaw());
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).setCriticalEquivalentStrain(((GFemModelDiscreteCrack) this.model).getCriticalEquivalentStrain());
          ((GFemElementDiscreteCrack) elemDiscontinuity.get(i)).changeElmMaterialForCohesivePropagation();
        }
      }
    }

    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      this.setsCohesion(elemDiscontinuity.get(i));
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.

    ArrayList<Node> nodesNotEnrichedWithHeaviside = this.selectNodesThatShouldNotBeEnrichedWithHeaviside();

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
        if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())
            && !nodesToBeEnrichedWithHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())
            && !allNodesEnrichedWithHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
          nodesToBeEnrichedWithHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          allNodesEnrichedWithHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
        }
      }
    }

    ArrayList<Node> nodesToBeEnrichedWithCohesiveCrackTipEnr = this.selectNodesToBeEnrichedWithCohesiveCrackTipEnrichment();

    if (!nodesToBeEnrichedWithHeaviside.isEmpty()) {
      for (int i = 0; i < this.referenceElement.getIncidence().size(); i++) {
        this.changeRestraintsOfCohesiveEnrich(this.referenceElement.getIncidence().get(i).getNode());
      }
    }

    for (Element element : this.elemDiscontinuity) {
      ((GFemElementDiscreteCrack) element).getListOfCracks().add(this);
    }

    ArrayList<Node> nodesToBeEnrichedWithPolyEnr = new ArrayList<Node>();
    if (this.isPolyEnrActivated) {
      nodesToBeEnrichedWithPolyEnr = this.selectNodesToBeEnrichedWithPolynomialEnrichment(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedWithCohesiveCrackTipEnr);
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnrichedWithHeaviside, this.enrich);
    if (this.isPolyEnrActivated) {
      this.enrichingNodes(nodesToBeEnrichedWithPolyEnr, this.polyEnrich);
    }
    this.enrichingNodes(nodesToBeEnrichedWithCohesiveCrackTipEnr, this.crackTipEnrich);

  }

  public ArrayList<Node> selectNodesThatShouldNotBeEnrichedWithHeaviside() {

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();
    ArrayList<Node> nodesNotEnrichedAux1;
    ArrayList<Node> nodesNotEnrichedAux2;

    ElementLine firstEdgeDiscontinuityTip = new ElementLine();
    ElementLine lastEdgeDiscontinuityTip = new ElementLine();

    for (int i = 0; i < elemDiscontinuity.size(); i++) {

      boolean isCrackTipInside = false;
      boolean isThisTheFirstElement = false;
      boolean isThisTheLastElement = false;

      ArrayList<ElementLine> elmEdges = elemDiscontinuity.get(i).getShape().getLines(elemDiscontinuity.get(i).getIncidence());

      IPoint3d referenceFirstPoint = (IPoint3d) elemDiscontinuity.get(i).getElementValues(this.label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d referenceSecondPoint = (IPoint3d) elemDiscontinuity.get(i).getElementValues(this.label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

      if (this.isThisTheFirstCrackSegment) {
        if (ComputationalGeometry.isPointInPolygon(referenceFirstPoint, elemDiscontinuity.get(i).getVertices())) {
          isCrackTipInside = true;
        } else {
          firstEdgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(elmEdges, referenceFirstPoint);
          if (elemDiscontinuity.get(i) == this.firstElement) {
            isThisTheFirstElement = true;
          }
        }
      }
      if (this.isThisTheLastCrackSegment) {
        if (ComputationalGeometry.isPointInPolygon(referenceSecondPoint, elemDiscontinuity.get(i).getVertices())) {
          isCrackTipInside = true;
        } else {
          lastEdgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(elmEdges, referenceSecondPoint);
          if (elemDiscontinuity.get(i) == this.lastElement) {
            isThisTheLastElement = true;
          }
        }
      }

      if (isCrackTipInside) {
        for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          }
        }
      } else {
        if (this.isThisTheFirstCrackSegment && isThisTheFirstElement) {
          nodesNotEnrichedAux1 = this.analyzeHeavisideNodeEnrichmentSelectionForAnEdgeDiscontinuityTip(firstEdgeDiscontinuityTip);
          for (int j = 0; j < nodesNotEnrichedAux1.size(); j++) {
            if (!nodesNotEnriched.contains(nodesNotEnrichedAux1.get(j))) {
              nodesNotEnriched.add(nodesNotEnrichedAux1.get(j));
            }
          }
        } else if (this.isThisTheLastCrackSegment && isThisTheLastElement) {
          nodesNotEnrichedAux2 = this.analyzeHeavisideNodeEnrichmentSelectionForAnEdgeDiscontinuityTip(lastEdgeDiscontinuityTip);
          for (int j = 0; j < nodesNotEnrichedAux2.size(); j++) {
            if (!nodesNotEnriched.contains(nodesNotEnrichedAux2.get(j))) {
              nodesNotEnriched.add(nodesNotEnrichedAux2.get(j));
            }
          }
        }

      }
    }

    return nodesNotEnriched;
  }

  public ArrayList<Node> selectNodesToBeEnrichedWithCohesiveCrackTipEnrichment() {

    ArrayList<Node> nodesToBeEnrichedWithCohesiveCrackTipEnr = new ArrayList<Node>();
    ElementLine edgeDiscontinuityTip;
    IPoint3d pIni;
    IPoint3d pFin;
    Element elementToEnrich = new GFemElement();

    if (this.isThisTheFirstCrackSegment) {
      if (ComputationalGeometry.isPointInPolygon(this.firstPoint, this.firstElement.getIncidence())) {
        this.setNextFirstReferenceElement(this.firstElement);
        for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCohesiveCrackTipEnr.contains(this.firstElement.getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCohesiveCrackTipEnr.add(this.firstElement.getIncidence().get(i).getNode());
            this.changeRestraintsOfCohesiveEnrich(this.firstElement.getIncidence().get(i).getNode());
          }
        }
      } else if ((ComputationalGeometry.isPointOnPolygon(this.firstPoint, this.firstElement.getIncidence()))) {
        edgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(this.firstElement.getShape().getLines(this.firstElement.getIncidence()), this.firstPoint);
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        boolean isElementOnOuterBoundary = true;

        for (int i = 0; i < elements.size(); i++) {
          if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
            if (!(elements.get(i) == this.firstElement)) {
              elementToEnrich = elements.get(i);
              this.setNextFirstReferenceElement(elements.get(i));
              isElementOnOuterBoundary = false;
              break;
            }
          }
        }
        if (!isElementOnOuterBoundary) {
          for (int i = 0; i < elementToEnrich.getIncidence().size(); i++) {
            if (!nodesToBeEnrichedWithCohesiveCrackTipEnr.contains(elementToEnrich.getIncidence().get(i).getNode())) {
              nodesToBeEnrichedWithCohesiveCrackTipEnr.add(elementToEnrich.getIncidence().get(i).getNode());
              this.changeRestraintsOfCohesiveEnrich(elementToEnrich.getIncidence().get(i).getNode());
            }
          }
        }
      }
    }

    if (this.isThisTheLastCrackSegment) {
      if (ComputationalGeometry.isPointInPolygon(this.lastPoint, this.lastElement.getIncidence())) {
        this.setNextLastReferenceElement(this.lastElement);
        for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCohesiveCrackTipEnr.contains(this.lastElement.getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCohesiveCrackTipEnr.add(this.lastElement.getIncidence().get(i).getNode());
            this.changeRestraintsOfCohesiveEnrich(this.lastElement.getIncidence().get(i).getNode());
          }
        }
      } else if ((ComputationalGeometry.isPointOnPolygon(this.lastPoint, this.lastElement.getIncidence()))) {
        edgeDiscontinuityTip = this.identifiyEdgeDiscontinuityTip(this.lastElement.getShape().getLines(this.lastElement.getIncidence()), this.lastPoint);
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        boolean isElementOnOuterBoundary = true;

        for (int i = 0; i < elements.size(); i++) {
          if (elements.get(i).getIncidence().contains(pIni) && elements.get(i).getIncidence().contains(pFin)) {
            if (!(elements.get(i) == this.lastElement)) {
              elementToEnrich = elements.get(i);
              this.setNextLastReferenceElement(elements.get(i));
              isElementOnOuterBoundary = false;
              break;
            }
          }
        }
        if (!isElementOnOuterBoundary) {
          for (int i = 0; i < elementToEnrich.getIncidence().size(); i++) {
            if (!nodesToBeEnrichedWithCohesiveCrackTipEnr.contains(elementToEnrich.getIncidence().get(i).getNode())) {
              nodesToBeEnrichedWithCohesiveCrackTipEnr.add(elementToEnrich.getIncidence().get(i).getNode());
              this.changeRestraintsOfCohesiveEnrich(elementToEnrich.getIncidence().get(i).getNode());
            }
          }
        }
      }
    }

    return nodesToBeEnrichedWithCohesiveCrackTipEnr;
  }

  /**
   * This method selects the nodes to be enriched with polynomial enrichment,
   * following cracks propagation and avoiding repetition.
   * @param nodesToBeEnrichedWithHeaviside nodes selected to be enriched with
   * Heaviside functions
   * @param nodesToBeEnrichedWithCohesiveCrackTipEnr nodes selected to be
   * enriched with trigonometric functions
   * @return nodesToBeEnrichedWithPolynomialEnrichment
   */

  public ArrayList<Node> selectNodesToBeEnrichedWithPolynomialEnrichment(ArrayList<Node> nodesToBeEnrichedWithHeaviside, ArrayList<Node> nodesToBeEnrichedWithCohesiveCrackTipEnr) {
    ArrayList<Node> nodesToBeEnrichedWithPolynomialEnrichment = new ArrayList<Node>();
    for (int i = 0; i < nodesToBeEnrichedWithHeaviside.size(); i++) {
      Node nodeToBeEnriched = nodesToBeEnrichedWithHeaviside.get(i);
      if (nodeToBeEnriched.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ArrayList<EnrichmentType> enrichArray = (ArrayList<EnrichmentType>) nodeToBeEnriched.getNodeValues().get(Node.ENRICHMENT_TYPE);
        boolean nodeIsAlreadyEnriched = false;
        for (int j = 0; j < enrichArray.size(); j++) {
          EnrichmentType enrichAux = enrichArray.get(j);
          if (enrichAux instanceof PolynomialEnrichment || (enrichAux instanceof StableEnrichmentType && ((StableEnrichmentType) enrichAux).getEnrich() instanceof PolynomialEnrichment)) {
            nodeIsAlreadyEnriched = true;
          }
        }
        if (!nodeIsAlreadyEnriched) {
          nodesToBeEnrichedWithPolynomialEnrichment.add(nodeToBeEnriched);
        }

      }
    }
    if (!this.model.isPropagationWithOnlyHeavisideFunctions()) {
      for (int i = 0; i < nodesToBeEnrichedWithCohesiveCrackTipEnr.size(); i++) {
        Node nodeToBeEnriched = nodesToBeEnrichedWithCohesiveCrackTipEnr.get(i);
        if (nodeToBeEnriched.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
          ArrayList<EnrichmentType> enrichArray = (ArrayList<EnrichmentType>) nodeToBeEnriched.getNodeValues().get(Node.ENRICHMENT_TYPE);
          boolean nodeIsAlreadyEnriched = false;
          for (int j = 0; j < enrichArray.size(); j++) {
            EnrichmentType enrichAux = enrichArray.get(j);
            if (enrichAux instanceof PolynomialEnrichment || (enrichAux instanceof StableEnrichmentType && ((StableEnrichmentType) enrichAux).getEnrich() instanceof PolynomialEnrichment)) {
              nodeIsAlreadyEnriched = true;
            }
          }
          if (!nodeIsAlreadyEnriched) {
            nodesToBeEnrichedWithPolynomialEnrichment.add(nodeToBeEnriched);
          }

        }
      }
    }
    return nodesToBeEnrichedWithPolynomialEnrichment;
  }

  public ArrayList<Node> analyzeHeavisideNodeEnrichmentSelectionForAnEdgeDiscontinuityTip(ElementLine edgeDiscontinuityTip) {
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    boolean isOuterContourEdge = true;
    IPoint3d pIni = edgeDiscontinuityTip.getNodes().get(0);
    IPoint3d pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
    int cont = 0;
    for (int j = 0; j < elements.size(); j++) {
      if (elements.get(j).getIncidence().contains(pIni) && elements.get(j).getIncidence().contains(pFin)) {
        cont++;
        if (cont == 2) {
          isOuterContourEdge = false;
          break;
        }
      }
    }

    if (!isOuterContourEdge) {
      for (int j = 0; j < edgeDiscontinuityTip.getNodes().size(); j++) {
        nodesNotEnriched.add(edgeDiscontinuityTip.getNodes().get(j).getNode());
      }
    }
    return nodesNotEnriched;
  }

  /**
   * Sets the parameters for consideration of cohesion in the segment of the
   * crack that splits this element. Note: Number of integration points in the
   * segment of the crack that splits this element: 2 * nPoints - 1 = 2 * (N -
   * 1) --> nPoints ~= N nPoints: Number of points in one direction to exact
   * integration of the element shape function times itself. (N - 1): Degree of
   * the element shape function in one direction. N: Number of nodes of the line
   * shape of the element.
   *
   * @param element The element that will take into account the cohesion in the
   * segment of the crack that it contains.
   */
  public void setsCohesion(Element element) {

    // int nPoints = element.getShape().getLineShape().getNumberOfNodes();

    if (this.model instanceof NonLocalGFemModelDiscreteCrack || element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE")) {
      this.discreteConstitutiveModel = CrackingConstModel.createInstance(ContinuumDamageToCohesiveCrackLawConstModel.class.getSimpleName());
    } else {
      this.discreteConstitutiveModel = CrackingConstModel.createInstance(CohesiveCrackConstModel.class.getSimpleName());
    }

    int nPoints = 4;

    IPoint3d pIni = (IPoint3d) element.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
    IPoint3d pFin = (IPoint3d) element.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

    IVector crackCoords = new IVector(6);
    crackCoords.setElement(0, pIni.getX());
    crackCoords.setElement(1, pIni.getY());
    crackCoords.setElement(2, pIni.getZ());
    crackCoords.setElement(3, pFin.getX());
    crackCoords.setElement(4, pFin.getY());
    crackCoords.setElement(5, pFin.getZ());

    IntegrationPoint integrationPoints = new GaussPoint();

    ArrayList<Double> ipNaturalLineCoords = new ArrayList<Double>(nPoints);
    ArrayList<Double> ipWeights = new ArrayList<Double>(nPoints);

    for (int i = 0; i < nPoints; i++) {
      ipNaturalLineCoords.add(integrationPoints.getCoord(nPoints - 1, i));
      ipWeights.add(integrationPoints.getWeight(nPoints - 1, i));
    }

    ArrayList<IPoint3d> ipNaturalElementCoords = new ArrayList<IPoint3d>(nPoints);

    L2 lineAux = new L2();

    for (int i = 0; i < nPoints; i++) {
      double[] ip = new double[1];
      ip[0] = ipNaturalLineCoords.get(i);

      IVector n = lineAux.getShapeFunction(ip, null);

      IMatrix matrixN = element.getAnalysisModel().getGeometricOperator(n);

      IPoint3d ipCartesianCoords = new IPoint3d(matrixN.mul(crackCoords).toDoubleArray());

      ipNaturalElementCoords.add(element.getNaturalCoords(ipCartesianCoords));
    }

    double jac = 0.5 * pIni.distance(pFin);

    for (int i = 0; i < nPoints; i++) {
      ipWeights.set(i, jac * ipWeights.get(i));
    }

    IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    double scale = 1.0 / crackOrientation.norm();
    crackOrientation.scale(scale);

    // Parameters of the cohesive law.
    Degeneration pdgAux = element.getDegenerations().get(0);
    double t = ((PrescribedDegeneration) pdgAux).getThickness();
    Material material;
    if (this.model instanceof NonLocalGFemModelDiscreteCrack || element.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE")) {
      material = this.model.getMaterial("ConcreteCohesiveCrack");
    } else {
      material = pdgAux.getMaterial();
    }

    double length = pIni.distance(pFin);

    double e0 = 0.0;
    if (material.materialValuesContainsKey(Material.ELASTICITY)) {
      e0 = material.getMaterialValues(Material.ELASTICITY);
    } else if (material.materialValuesContainsKey(Material.E0)) {
      e0 = material.getMaterialValues(Material.E0);
    }

    double gf;
    if (material.materialValuesContainsKey(FractureMechanicsBasedMaterials.GF)) {
      gf = material.getMaterialValues(FractureMechanicsBasedMaterials.GF);
    } else if (material.materialValuesContainsKey(ConcreteCohesiveCrack.FRACTURE_ENERGY)) {
      gf = material.getMaterialValues(ConcreteCohesiveCrack.FRACTURE_ENERGY);
    } else {
      IVector d = new IVector(element.getStateVariables());
      IMatrix k = null;
      try {
        k = element.getTotalC();
      } catch (Exception e) {
        e.printStackTrace();
      }
      IVector f = k.mul(d);

      gf = f.dot(d) / (t * length);
    }

    double dinit;
    if (material.materialValuesContainsKey(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS)) {
      dinit = material.getMaterialValues(ConcreteCohesiveCrack.INITIAL_CRACK_SHEAR_STIFFNESS);
    } else {
      double g = material.getShearModulus();
      double bth;
      if (material.materialValuesContainsKey(Material.SHEAR_FACTOR)) {
        bth = material.getMaterialValues(Material.SHEAR_FACTOR);
      } else if (material.materialValuesContainsKey(FractureMechanicsBasedMaterials.BTH)) {
        bth = material.getMaterialValues(FractureMechanicsBasedMaterials.BTH);
      } else {
        bth = 0.05;
      }
      dinit = bth * g / (length);
      // dinit = 0.0;
    }

    double ft = 0.0;
    if (material.materialValuesContainsKey(FractureMechanicsBasedMaterials.F_T)) {
      ft = material.getMaterialValues(FractureMechanicsBasedMaterials.F_T);
    } else if (material.materialValuesContainsKey(ConcreteCohesiveCrack.TENSILE_STRENGTH)) {
      ft = material.getMaterialValues(ConcreteCohesiveCrack.TENSILE_STRENGTH);
    }

    double dimL;
    if (this.discreteConstitutiveModel instanceof ContinuumDamageToCohesiveCrackLawConstModel) {
      double damage = ((GFemElementDiscreteCrack) element).getCurrentDamageForCohesiveLaw();
      double epsCr = ((GFemElementDiscreteCrack) element).getCriticalEquivalentStrain();
      if (this.model instanceof NonLocalGFemModelDiscreteCrack) {
        dimL = ((NonLocalGFemModelDiscreteCrack) this.model).getDistributionFunction().getDimL();
      } else {
        dimL = 28.0;
      }

      double originalFt = 0.0;
      double tension = (1 - damage) * e0 * epsCr;
      double kappa0 = ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw().getKappa0();

      if (((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw() instanceof DamageLawContinuumPolynomial) {
        originalFt = e0 * kappa0;
        ft = originalFt * (1 - damage);
      } else {
        originalFt = e0 * kappa0;
        ft = tension;
      }

      double energy = 0.0;

      double fractureEnergy = 0.0;

      if (((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw() instanceof DamageLawLinear) {
        // fractureEnergy = ((DamageLawLinear) ((DamageableMaterial)
        // this.model.getMaterialsList().get(0)).getDamageLaw()).getTotalDamageLawDissipatedEnergy(originalFt,
        // dimL);
        fractureEnergy = ((DamageLawLinear) ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw()).getTotalDamageLawDissipatedEnergy(e0 * kappa0, dimL);
        ft = tension;
        energy = ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw().getDamageLawDissipatedEnergy(e0, dimL, epsCr, e0 * kappa0, damage);
      } else {
        energy = ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw().getDamageLawDissipatedEnergy(e0, dimL, epsCr, originalFt, damage);
        // fractureEnergy = 2.5 * gf;
        fractureEnergy = gf;
        if (((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw() instanceof DamageLawExponential) {
          double gC = ((DamageLawExponential) ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw()).getDamageLawDTotalDissipatedEnergy(e0, dimL, originalFt);
          // fractureEnergy = gC;
        } else if (((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw() instanceof DamageLawContinuumPolynomial) {
          double gC = ((DamageLawContinuumPolynomial) ((DamageableMaterial) this.model.getMaterialsList().get(0)).getDamageLaw()).getDamageLawDTotalDissipatedEnergy(e0, dimL, originalFt);
          // fractureEnergy = gC;
        }
      }

      ((ContinuumDamageToCohesiveCrackLawConstModel) this.discreteConstitutiveModel).setGamma(energy, ft, fractureEnergy);
      e0 = e0 * (1 - damage);
      // gf = fractureEnergy;
    }

    // The transformation matrix of the global system (XYZ) to the crack local
    // system (normal x tangential).

    double cos = crackOrientation.getElement(1);
    double sin = -crackOrientation.getElement(0);

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, cos);
    l.setElement(0, 1, sin);
    l.setElement(1, 0, -sin);
    l.setElement(1, 1, cos);
    l.setElement(2, 2, 1);

    IMatrix lt = l.transpose3();

    ArrayList<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>(nPoints);
    for (int i = 0; i < nPoints; i++) {
      Representation representation = new Representation();
      IPoint3d ip = ipNaturalElementCoords.get(i);
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getX());
      nc.setCsi2(ip.getY());
      representation.setNaturalcoords(nc);
      representation.setWeight(ipWeights.get(i)); // Computes the Jacobian
      // transformation (detJ).
      representation.setAnalysisModel(element.getAnalysisModel());
      representation.setCm(this.discreteConstitutiveModel);

      PrescribedDegeneration pdg = new PrescribedDegeneration();
      pdg.setLabel(this.label + "-IP-" + (i + 1));
      pdg.setOriginalLabel(pdgAux.getOriginalLabel());
      pdg.setMaterial(new ConcreteCohesiveCrack(e0, 0.0, 0.0, gf, ft, dinit));
      pdg.setThickness(t);
      pdg.setRepresentation(representation);
      pdg.init();

      crackIntegrationPoints.add(pdg);
    }

    ((GFemElementDiscreteCrack) element).getCracksIntegrationPoints().put(label, crackIntegrationPoints);

  }

  /**
   * Enriching the nodes to represent this discontinuity through GFEM.
   * 
   * @param nodesToBeEnriched The nodes to be enriched to represent this
   * discontinuity through GFEM.
   */
  @SuppressWarnings("unchecked")
  public void enrichingNodes(ArrayList<Node> nodesToBeEnriched, EnrichmentType enrichment) {
    // 2D
    int dOFLabels = enrichment.getAddedDofs() * 2;
    String enrichmentDofLabels = "";

    if (enrichment instanceof CohesiveCrackTipEnrichment) {
      enrichmentDofLabels = "CrackTipEnr";
    } else if (enrichment instanceof StableEnrichmentType && (enrichment.getStableEnrichment() instanceof CohesiveCrackTipEnrichment)) {
      enrichmentDofLabels = "CrackTipEnr";

    } else if (enrichment instanceof PolynomialEnrichment) {
      enrichmentDofLabels = "Poly2";
    } else if (enrichment instanceof StableEnrichmentType && (enrichment.getStableEnrichment() instanceof PolynomialEnrichment)) {
      enrichmentDofLabels = "Poly2";
    } else {
      enrichmentDofLabels = "Heaviside";
    }

    for (int i = 0; i < nodesToBeEnriched.size(); i++) {

      Node currentNode = new Node();
      currentNode = nodesToBeEnriched.get(i);

      // Assigns enrichment.
      if (currentNode.nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnriched.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichment);
      } else {
        ArrayList<EnrichmentType> enrichAux = new ArrayList<EnrichmentType>();
        enrichAux.add(enrichment);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrichAux);
      }

      // Includes DOFLabels relating to enrichment.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((StringPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DOF_LABELS)).addPointValue(enrichmentDofLabels + "-" + label + "-" + (j + 1));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dOFLabels; j++) {
          spvDOFLabels.addPointValue(j + 1);
        }
        for (int j = 0; j < dOFLabels; j++) {
          spvDOFLabels.addPointValue(enrichmentDofLabels + "-" + label + "-" + (j + 1));
        }
        nodesToBeEnriched.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dOFLabels; j++) {
          if (j % 2 == 0) {
            ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
                .addPointValue(((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(0));
            // ((BooleanPointValues)
            // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
            // .addPointValue(false);
          } else {
            ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
                .addPointValue(((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(1));
            // ((BooleanPointValues)
            // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
            // .addPointValue(false);
          }
        }
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        // if (!(nodesToBeEnriched.get(i).isCohesiveEnrichHasChanged())) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      // }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dOFLabels; j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnriched.get(i))) {
          for (int k = 0; k < dOFLabels; k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnriched.get(i)).addPointValue(0.0);
          }
        }
      }
    }

    System.out.println("\nEnriched nodes due to the discontinuity " + label + " for enrichment " + enrichmentDofLabels + ": \n");
    for (int i = 0; i < nodesToBeEnriched.size(); i++) {
      System.out.println(nodesToBeEnriched.get(i).getLabel());
    }
  }

  public void changeRestraintsOfCohesiveEnrich(Node currentNode) {

    ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

    if (!enrichmentArray.isEmpty()) {

      EnrichmentType enrich = enrichmentArray.get(enrichmentArray.size() - 1);

      EnrichmentType enrichAux;
      if (enrich instanceof StableEnrichmentType) {
        enrichAux = ((StableEnrichmentType) enrich).getEnrich();
      } else {
        enrichAux = enrich;
      }

      // 2D

      if (enrichAux instanceof CohesiveCrackTipEnrichment) {

        int enrichDofs = enrich.getAddedDofs() * 2;

        ArrayList<Boolean> restraints = currentNode.getNodeValues(Node.RESTRAINTS).getBooleanPointValue();
        ArrayList<Double> displacements = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        BooleanPointValues newRestraints = new BooleanPointValues();
        DoublePointValues newDisplacements = new DoublePointValues();
        for (int i = 0; i < restraints.size() - enrichDofs; i++) {
          newRestraints.addPointValue(restraints.get(i));
          newDisplacements.addPointValue(displacements.get(i));
        }

        for (int i = 0; i < enrichDofs; i++) {
          newRestraints.addPointValue(true);
          newDisplacements.addPointValue(0.0);
        }

        currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
        currentNode.setNodeValues(Node.STATE_VARIABLE, newDisplacements);
      }
    }
  }

  /**
   * Defines the (IPoint3d) direction vector of the initial segment of this
   * discontinuity by nonlocal principal strain.
   * 
   * @param initialElement The element that will be splitted by the initial
   * segment of this discontinuity.
   * @param centroid The centroid of the element that will be splitted by the
   * initial segment of this discontinuity.
   * 
   * @return The (IPoint3d) direction vector of the initial segment of this
   * discontinuity.
   */
  public IPoint3d getInitialSegmentDirectionByNonLocalPrincipalStrain(Element initialElement, IPoint3d centroid) {
    ArrayList<ElementLine> initialElementEdges = initialElement.getShape().getLines(initialElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(initialElementEdges.size() + 1, 2);
    for (int i = 0; i < initialElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, initialElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, initialElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(initialElementEdges.size(), 0, initialElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(initialElementEdges.size(), 1, initialElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < initialElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    double l = 1.5 * lc;

    ListIterator<Degeneration> mps = initialElement.getDegenerations().listIterator();
    ArrayList<Double> weights = new ArrayList<Double>();
    IPoint3d p;
    double r;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      p = new IPoint3d(initialElement.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
      r = centroid.distance(p);
      weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
    }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }

    mps = initialElement.getDegenerations().listIterator();
    IVector eNonLocal = new IVector(initialElement.getAnalysisModel().getNumberOfInternalVariables());
    IVector e;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      e = initialElement.getPointInternalVariables(degeneration);
      e.scale(weights.get(mps.previousIndex()) / sumW);
      eNonLocal.add(e);
    }

    IMatrix nonLocalStrainTensor = initialElement.getAnalysisModel().getActiveInternalVariablesTensor(eNonLocal);
    nonLocalStrainTensor.trim(initialElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1, initialElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1);
    // IEigenvalueDecomposition ievd = new
    // IEigenvalueDecomposition(nonLocalStrainTensor);
    // IMatrix eigenvalues = ievd.getD();
    // IMatrix eigenvectors = ievd.getV();
    // IPoint3d discontinuityDirection;
    // if (eigenvalues.getElement(0, 0) >= eigenvalues.getElement(1, 1)) {
    // discontinuityDirection = new
    // IPoint3d(eigenvectors.getRowInVectorForm(1).toDoubleArray());
    // } else {
    // discontinuityDirection = new
    // IPoint3d(eigenvectors.getRowInVectorForm(0).toDoubleArray());
    // }
    //
    // discontinuityDirection.scale(-1);

    // Mohr's Circle

    double[] strainTest = { nonLocalStrainTensor.getElement(0, 0), nonLocalStrainTensor.getElement(1, 1), nonLocalStrainTensor.getElement(0, 1) };
    IVector strainVec = new IVector(strainTest);
    double angle = initialElement.getAnalysisModel().getOrthogonalToPrincipalDirection(strainVec);

    IPoint3d discontinuityDirection = new IPoint3d();
    discontinuityDirection.setX(Math.cos(angle));
    discontinuityDirection.setY(Math.sin(angle));

    return discontinuityDirection;
  }

  /**
   * Defines the (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element by nonlocal principal strain.
   * 
   * Note: The change in direction of the previous segment to the current
   * segment is limited to 30 degrees.
   * 
   * @param currentElement The current element that will be splitted by
   * discontinuity.
   * @param previousPoint The previous point of the discontinuity's segment that
   * contains the tip that will propagate.
   * @param tip The discontinuity's tip that will propagate.
   * 
   * @return The (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element.
   */
  public IPoint3d getDiscontinuityDirectionByNonLocalPrincipalStrain(Element currentElement, IPoint3d previousPoint, IPoint3d tip) {
    ArrayList<ElementLine> currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(currentElementEdges.size() + 1, 2);
    for (int i = 0; i < currentElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, currentElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, currentElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(currentElementEdges.size(), 0, currentElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(currentElementEdges.size(), 1, currentElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < currentElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    double l = 1.5 * lc;

    double radius = 1.5 * lc;

    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    ArrayList<Double> weights = new ArrayList<Double>();
    ListIterator<Degeneration> mps;
    IPoint3d p;
    double r;

    IPoint3d previousDirection = new IPoint3d(tip.getX() - previousPoint.getX(), tip.getY() - previousPoint.getY(), tip.getZ() - previousPoint.getZ());
    double scale = 1.0 / (tip.distance(previousPoint));
    previousDirection.scale(scale);

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);
    IPoint3d pointInLocalCrackSystem;

    ListIterator<Element> elms = this.elements.listIterator();
    Element element;
    while (elms.hasNext()) {
      element = elms.next();
      mps = element.getDegenerations().listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        p = new IPoint3d(element.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
        pointInLocalCrackSystem = new IPoint3d((p.getX() - tip.getX()) * cost + (p.getY() - tip.getY()) * sent, -(p.getX() - tip.getX()) * sent + (p.getY() - tip.getY()) * cost,
            (p.getZ() - tip.getZ()));
        // r = referencePoint.distance(p);
        r = tip.distance(p);
        if (r <= radius) {
          if (!(pointInLocalCrackSystem.getX() < 0.0)) {
            degenerations.add(degeneration);
            weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
          }
        }
      }
    }
    // }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }

    mps = degenerations.listIterator();
    IVector eNonLocal = new IVector(currentElement.getAnalysisModel().getNumberOfInternalVariables());
    IVector e;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      e = (IVector) degeneration.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);
      e.scale(weights.get(mps.previousIndex()) / sumW);
      eNonLocal.add(e);
    }

    IMatrix nonLocalStrainTensor = currentElement.getAnalysisModel().getActiveInternalVariablesTensor(eNonLocal);
    nonLocalStrainTensor.trim(currentElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1, currentElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1);

    // Mohr's Circle

    double[] strainTest = { nonLocalStrainTensor.getElement(0, 0), nonLocalStrainTensor.getElement(1, 1), nonLocalStrainTensor.getElement(0, 1) };
    IVector strainVec = new IVector(strainTest);
    double angle = currentElement.getAnalysisModel().getOrthogonalToPrincipalDirection(strainVec);

    double referenceAngle = this.theta0;
    if (this.theta0 > Math.PI) {
      referenceAngle = this.theta0 - 2 * Math.PI;
    }

    if (!((angle > referenceAngle - Math.PI / 2) && (angle < referenceAngle + Math.PI / 2))) {
      angle += Math.PI;

    }

    IPoint3d discontinuityDirection = new IPoint3d();
    discontinuityDirection.setX(Math.cos(angle));
    discontinuityDirection.setY(Math.sin(angle));

    // Computing direction through eigenvalues

    // IEigenvalueDecomposition ievd = new
    // IEigenvalueDecomposition(nonLocalStrainTensor);
    // IMatrix eigenvalues = ievd.getD();
    // IMatrix eigenvectors = ievd.getV();
    // IPoint3d discontinuityDirection;
    // if (eigenvalues.getElement(0, 0) >= eigenvalues.getElement(1, 1)) {
    // discontinuityDirection = new
    // IPoint3d(eigenvectors.getRowInVectorForm(1).toDoubleArray());
    // } else {
    // discontinuityDirection = new
    // IPoint3d(eigenvectors.getRowInVectorForm(0).toDoubleArray());
    // }
    //
    // // The change in direction of the previous segment to the current segment
    // is
    // // limited to 30 degrees.
    //
    // IMatrix t = new IMatrix(3, 3);
    // double cos = previousDirection.getX();
    // double sin = previousDirection.getY();
    // t.setElement(0, 0, cos);
    // t.setElement(0, 1, sin);
    // t.setElement(1, 0, -sin);
    // t.setElement(1, 1, cos);
    // t.setElement(2, 2, 1.0);
    //
    // IMatrix tt = t.transpose3();
    //
    // IVector globalCurrentDirection = new IVector(discontinuityDirection);
    // IVector localCurrentDirection = t.mul(globalCurrentDirection);
    //
    // if (localCurrentDirection.getElement(0) < 0.0 ||
    // localCurrentDirection.getElement(1) == -1.0) {
    // localCurrentDirection.scale(-1.0);
    // }
    //
    // double limit = Math.sqrt(3.0) / 2.0;
    // if (localCurrentDirection.getElement(0) < limit) {
    // localCurrentDirection.setElement(0, limit);
    // if (localCurrentDirection.getElement(1) >= 0.0) {
    // localCurrentDirection.setElement(1, 0.5);
    // } else {
    // localCurrentDirection.setElement(1, -0.5);
    // }
    //
    // globalCurrentDirection = tt.mul(localCurrentDirection);
    // discontinuityDirection = new
    // IPoint3d(globalCurrentDirection.getVector());
    // }

    IPoint3d projection = ComputationalGeometry.getVectorProjection(discontinuityDirection, previousDirection);

    IVector directionAux = new IVector(discontinuityDirection);

    if (!(ComputationalGeometry.doTheseVectorsHaveTheSameOrientation(projection, previousDirection))) {
      directionAux.scale(-1);
      discontinuityDirection = new IPoint3d(directionAux);
    }

    return discontinuityDirection;
  }

  /**
   * Defines the direction assumed for the crack in Linear Elastic Constitutive
   * Model
   * @param elm element where the previous crack tip is
   * @param tip crack tip point
   * @return discontinuity direction vector
   * @throws Exception
   */

  public IPoint3d getDiscontinuityDirectionBySifs(Element elm, IPoint3d tip) throws Exception {

    StressIntensityFactors interactionIntegral;
    double integRadius = 2.0;

    int[] fracModes = { 1, 2 };

    interactionIntegral = new StressIntensityFactors(tip, this.theta0, integRadius, fracModes, this.model);

    double k_I = interactionIntegral.getInteractionIntegral().get(0);

    double k_II = interactionIntegral.getInteractionIntegral().get(1);

    // A revisar se funcionar; já poderia setar nextLastTheta/nextFirstTheta
    // aqui
    // talvez

    double newTheta = 0.0;
    double ratio = Math.abs(k_I) / k_II;

    double tol = 2.0e-6;
    if (Math.abs(k_II) < tol) {
      newTheta = this.theta0;
    } else {
      double signal = 0.0;
      if (k_II > 0) {
        signal = 1.0;
      } else {
        signal = -1.0;
      }
      double auxValue = 0.0;
      double parcial = 0.0;
      parcial = Math.sqrt(ratio * ratio + 8.0);
      parcial = parcial * signal;
      auxValue = ratio - parcial;
      auxValue = auxValue / 4.0;
      newTheta = 2.0 * Math.atan(auxValue);

      if (Math.abs(newTheta) > Math.PI / 2) {
        if (newTheta < 0) {
          newTheta = -Math.PI / 2;
        } else {
          newTheta = Math.PI / 2;
        }
      }

      newTheta = this.theta0 + newTheta;
    }

    IPoint3d discontinuityDirection = new IPoint3d();
    discontinuityDirection.setX(Math.cos(newTheta));
    discontinuityDirection.setY(Math.sin(newTheta));

    return discontinuityDirection;
  }

  /**
   * Defines the (IPoint3d) direction vector of the initial segment of this
   * discontinuity by nonlocal principal stress.
   * 
   * @see Wells, G. N., and Sluys, L. J. A new method for modelling cohesive
   * cracks using finite elements. Int. J. Numer. Meth. Engng, 2001.
   * 
   * @param initialElement The element that will be splitted by the initial
   * segment of this discontinuity.
   * @param centroid The centroid of the element that will be splitted by the
   * initial segment of this discontinuity.
   * 
   * @return The (IPoint3d) direction vector of the initial segment of this
   * discontinuity.
   */
  public IPoint3d getInitialSegmentDirectionByNonLocalPrincipalStress(Element initialElement, IPoint3d centroid) {
    ArrayList<ElementLine> initialElementEdges = initialElement.getShape().getLines(initialElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(initialElementEdges.size() + 1, 2);
    for (int i = 0; i < initialElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, initialElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, initialElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(initialElementEdges.size(), 0, initialElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(initialElementEdges.size(), 1, initialElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < initialElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    double l = 1.5 * lc;

    ListIterator<Degeneration> mps = initialElement.getDegenerations().listIterator();
    ArrayList<Double> weights = new ArrayList<Double>();
    IPoint3d p;
    double r;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      p = new IPoint3d(initialElement.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
      r = centroid.distance(p);
      weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
    }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }

    mps = initialElement.getDegenerations().listIterator();
    IVector sigmaNonLocal = new IVector(initialElement.getAnalysisModel().getNumberOfInternalVariables());
    IVector stress;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      stress = (IVector) degeneration.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
      stress.scale(weights.get(mps.previousIndex()) / sumW);
      sigmaNonLocal.add(stress);
    }

    IMatrix nonLocalStressTensor = initialElement.getAnalysisModel().getActiveDualInternalVariablesTensor(sigmaNonLocal);
    nonLocalStressTensor.trim(initialElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1, initialElement.getAnalysisModel().getNumberOfDualInternalVariables() - 1);
    double[] stressTest = { nonLocalStressTensor.getElement(0, 0), nonLocalStressTensor.getElement(1, 1), nonLocalStressTensor.getElement(0, 1) };
    IVector stressVec = new IVector(stressTest);
    double angle = initialElement.getAnalysisModel().getOrthogonalToPrincipalDirection(stressVec);

    IPoint3d discontinuityDirection = new IPoint3d();
    discontinuityDirection.setX(Math.cos(angle));
    discontinuityDirection.setY(Math.sin(angle));

    return discontinuityDirection;
  }

  /**
   * Defines the (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element by nonlocal principal stress.
   * 
   * Note: The change in direction of the previous segment to the current
   * segment is limited to the first and second quadrants relatively to the
   * previous crack segment.
   * 
   * @param currentElement The current element that will be splitted by
   * discontinuity.
   * @param tip The discontinuity's tip that will propagate.
   * 
   * @return The (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element.
   */

  public IPoint3d getDiscontinuityDirectionByNonLocalPrincipalStress(Element elm, IPoint3d tip) {

    ArrayList<Degeneration> degenerations = this.getListOfDegenerationsForCrackDirectionCriteria(elm, tip);

    ArrayList<Double> weights = new ArrayList<Double>();
    double l = this.integRadius;
    ListIterator<Degeneration> mps;
    IPoint3d p;
    double r;
    mps = degenerations.listIterator();
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      p = new IPoint3d(degeneration.getRepresentation().getCartesianCoords());
      r = tip.distance(p);
      weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
    }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }

    mps = degenerations.listIterator();
    IVector sigmaNonLocal = new IVector(elm.getAnalysisModel().getNumberOfInternalVariables());
    IVector stress;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      stress = (IVector) degeneration.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
      stress.scale(weights.get(mps.previousIndex()) / sumW);
      sigmaNonLocal.add(stress);
    }

    IMatrix nonLocalStressTensor = elm.getAnalysisModel().getActiveDualInternalVariablesTensor(sigmaNonLocal);
    nonLocalStressTensor.trim(elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1, elm.getAnalysisModel().getNumberOfDualInternalVariables() - 1);

    double[] stressTest = { nonLocalStressTensor.getElement(0, 0), nonLocalStressTensor.getElement(1, 1), nonLocalStressTensor.getElement(0, 1) };
    IVector stressVec = new IVector(stressTest);
    double angle = elm.getAnalysisModel().getOrthogonalToPrincipalDirection(stressVec);
    double referenceAngle = this.theta0;
    if (this.theta0 > Math.PI) {
      referenceAngle = this.theta0 - 2 * Math.PI;
    }

    if (!((angle > referenceAngle - Math.PI / 2) && (angle < referenceAngle + Math.PI / 2))) {
      angle += Math.PI;

    }

    IPoint3d discontinuityDirection = new IPoint3d();
    discontinuityDirection.setX(Math.cos(angle));
    discontinuityDirection.setY(Math.sin(angle));

    return discontinuityDirection;
  }

  /**
   * Defines the (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element by nonlocal principal strain.
   * 
   * Note: The change in direction of the previous segment to the current
   * segment is limited to 30 degrees.
   * 
   * @param currentElement The current element that will be splitted by
   * discontinuity.
   * @param previousPoint The previous point of the discontinuity's segment that
   * contains the tip that will propagate.
   * @param tip The discontinuity's tip that will propagate.
   * 
   * @return The (IPoint3d) direction vector of the segment of this
   * discontinuity in the current element.
   */
  public IPoint3d getDiscontinuityDirectionByNonLocalDamage(Element currentElement, IPoint3d previousPoint, IPoint3d tip) {
    ArrayList<ElementLine> currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(currentElementEdges.size() + 1, 2);
    for (int i = 0; i < currentElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, currentElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, currentElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(currentElementEdges.size(), 0, currentElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(currentElementEdges.size(), 1, currentElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < currentElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    if (currentElement.getDegenerations().get(0).getRepresentation().getConstitutiveVariables().containsKey("SDAMAGE")) {
      if (this.model instanceof NonLocalGFemModelDiscreteCrack) {
        lc = ((NonLocalGFemModelDiscreteCrack) this.model).getDistributionFunction().getDimL();
      }
    }

    double l = 2 * lc;

    double radius = 2 * lc;

    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    ListIterator<Degeneration> mps;
    IPoint3d p;
    double r;

    IPoint3d previousDirection = new IPoint3d(tip.getX() - previousPoint.getX(), tip.getY() - previousPoint.getY(), tip.getZ() - previousPoint.getZ());
    double scale = 1.0 / (tip.distance(previousPoint));
    previousDirection.scale(scale);

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);
    IPoint3d pointInLocalCrackSystem;

    ArrayList<Double> weights = new ArrayList<Double>();
    ArrayList<Double> volumes = new ArrayList<Double>();
    ArrayList<IVector> directionPoint = new ArrayList<IVector>();
    ArrayList<Double> damageList = new ArrayList<Double>();

    ListIterator<Element> elms = this.elements.listIterator();
    Element element;
    IVector direction = new IVector(3);
    IVector point = new IVector(3);
    IVector crackTip = new IVector(tip);
    IVector rI = new IVector(3);
    while (elms.hasNext()) {
      element = elms.next();
      mps = element.getDegenerations().listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        p = new IPoint3d(element.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
        pointInLocalCrackSystem = new IPoint3d((p.getX() - tip.getX()) * cost + (p.getY() - tip.getY()) * sent, -(p.getX() - tip.getX()) * sent + (p.getY() - tip.getY()) * cost,
            (p.getZ() - tip.getZ()));
        // r = referencePoint.distance(p);
        point = new IVector(p);
        rI = point.sub2(crackTip);
        r = tip.distance(p);
        if (r <= radius) {
          if (!(pointInLocalCrackSystem.getX() < 0.0)) {
            degenerations.add(degeneration);
            double weight = 1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0)))));
            // double weight = Math.exp(-(Math.pow((8.0) /l, 2)));
            double damage = (double) degeneration.getRepresentation().getConstitutiveVariables("SDAMAGE");
            double w = (Double) degeneration.getRepresentation().getConstitutiveVariables(Degeneration.W);
            double j = (Double) degeneration.getRepresentation().getConstitutiveVariables(Degeneration.J);
            weights.add(weight);
            volumes.add(w * j);
            rI.scale(1 / r);
            damageList.add(damage);
            directionPoint.add(rI);
            // direction.add(rI);
          }
        }
      }
    }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }
    double sumV = 0.0;
    for (int i = 0; i < volumes.size(); i++) {
      sumV += volumes.get(i);
    }

    ListIterator<IVector> maps = directionPoint.listIterator();
    while (maps.hasNext()) {
      IVector direc = maps.next();
      direc.scale(weights.get(maps.previousIndex()) * volumes.get(maps.previousIndex()));
      direc.scale(1 / (sumW));
      direction.add(direc);
    }

    // double maxDamage = Collections.max(damageList);
    // int i = damageList.indexOf(maxDamage);
    // direction = directionPoint.get(i);

    double norm = direction.norm();
    direction.scale(1 / norm);
    IPoint3d discontinuityDirection = new IPoint3d(direction);

    double referenceAngle = this.theta0;
    if (this.theta0 > Math.PI) {
      referenceAngle = this.theta0 - 2 * Math.PI;
    }

    double angle = this.getThetaOnPropagation(discontinuityDirection);

    if (!((angle > referenceAngle - Math.PI / 2) && (angle < referenceAngle + Math.PI / 2))) {
      angle += Math.PI;

    }

    // // The change in direction of the previous segment to the current segment
    // is
    // // limited to 30 degrees.

    // IMatrix t = new IMatrix(3, 3);
    // double cos = previousDirection.getX();
    // double sin = previousDirection.getY();
    // t.setElement(0, 0, cos);
    // t.setElement(0, 1, sin);
    // t.setElement(1, 0, -sin);
    // t.setElement(1, 1, cos);
    // t.setElement(2, 2, 1.0);
    //
    // IMatrix tt = t.transpose3();
    //
    // IVector globalCurrentDirection = new IVector(discontinuityDirection);
    // IVector localCurrentDirection = t.mul(globalCurrentDirection);
    //
    // if (localCurrentDirection.getElement(0) < 0.0 ||
    // localCurrentDirection.getElement(1) == -1.0) {
    // localCurrentDirection.scale(-1.0);
    // }
    //
    // double limit = Math.sqrt(2.0) / 2.0;
    // // double limit = 0.965925826;
    // if (localCurrentDirection.getElement(0) < limit) {
    // localCurrentDirection.setElement(0, limit);
    // if (localCurrentDirection.getElement(1) >= 0.0) {
    // localCurrentDirection.setElement(1, limit);
    // // localCurrentDirection.setElement(1, 0.258819045);
    // } else {
    // localCurrentDirection.setElement(1, -limit);
    // // localCurrentDirection.setElement(1, -0.258819045);
    // }
    //
    // globalCurrentDirection = tt.mul(localCurrentDirection);
    // discontinuityDirection = new
    // IPoint3d(globalCurrentDirection.getVector());
    // }

    return discontinuityDirection;
  }

  /**
   * This method selects the degenerations that must be taking in account for
   * evaluating the direction that a crack will assume after propagation.
   * @param currentElement element where the crack will propagate
   * @param tip the crack tip point
   * @return the list of degenerations that will be employed in the computation
   * of the discontinuity direction
   */

  public ArrayList<Degeneration> getListOfDegenerationsForCrackDirectionCriteria(Element currentElement, IPoint3d tip) {

    ArrayList<ElementLine> currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(currentElementEdges.size() + 1, 2);
    for (int i = 0; i < currentElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, currentElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, currentElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(currentElementEdges.size(), 0, currentElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(currentElementEdges.size(), 1, currentElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < currentElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    this.integRadius = 1.5 * lc;

    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

    ListIterator<Element> elms = this.elements.listIterator();
    Element element;
    ListIterator<Degeneration> mps;
    IPoint3d p;
    double r;
    while (elms.hasNext()) {
      element = elms.next();
      mps = element.getDegenerations().listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        p = new IPoint3d(element.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
        degeneration.getRepresentation().setCartesianCoords(p);
        r = tip.distance(p);
        if (r <= this.integRadius) {
          degenerations.add(degeneration);
        }
      }
    }

    return degenerations;

  }

  /**
   * This method selects the degenerations that must be taking in account for
   * evaluating the propagation in the region in front of the crack tip.
   * @param currentElement element where the propagation is being evaluated
   * @param tip the crack tip point
   * @param previousPoint previous crack point, before the tip
   * @return the list of degenerations where crack propagation criteria will be
   * verified
   */

  public ArrayList<Degeneration> getListOfDegenerationsForCrackPropagationCriteria(Element currentElement, IPoint3d tip, IPoint3d previousPoint) {

    ArrayList<ElementLine> currentElementEdges = currentElement.getShape().getLines(currentElement.getIncidence());

    IMatrix coordsVertices = new IMatrix(currentElementEdges.size() + 1, 2);
    for (int i = 0; i < currentElementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, currentElementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, currentElementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(currentElementEdges.size(), 0, currentElementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(currentElementEdges.size(), 1, currentElementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < currentElementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    double radius = 1.5 * lc;

    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();

    IPoint3d previousDirection = new IPoint3d(tip.getX() - previousPoint.getX(), tip.getY() - previousPoint.getY(), tip.getZ() - previousPoint.getZ());
    double scale = 1.0 / (tip.distance(previousPoint));
    previousDirection.scale(scale);

    double cost = Math.cos(this.theta0);
    double sent = Math.sin(this.theta0);
    IPoint3d pointInLocalCrackSystem;

    IPoint3d referencePoint = tip;

    // IPoint3d referencePoint = new IPoint3d(tip.getX() + radius *
    // previousDirection.getX(), tip.getY() + radius * previousDirection.getY(),
    // tip.getZ() + radius * previousDirection.getZ());

    // if (!this.isThisPointInOrOnDomain(referencePoint, this.model)) {
    // degenerations = currentElement.getDegenerations();
    // } else {

    ListIterator<Element> elms = this.elements.listIterator();
    Element element;
    ListIterator<Degeneration> mps;
    IPoint3d p;
    double r;
    while (elms.hasNext()) {
      element = elms.next();
      mps = element.getDegenerations().listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        p = new IPoint3d(element.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
        pointInLocalCrackSystem = new IPoint3d((p.getX() - tip.getX()) * cost + (p.getY() - tip.getY()) * sent, -(p.getX() - tip.getX()) * sent + (p.getY() - tip.getY()) * cost,
            (p.getZ() - tip.getZ()));
        degeneration.getRepresentation().setCartesianCoords(p);
        r = referencePoint.distance(p);
        if (r <= radius) {
          if (!(pointInLocalCrackSystem.getX() < 0.0)) {
            degenerations.add(degeneration);
          }
        }
      }
    }
    // }

    return degenerations;

  }

  /**
   * Sets nonlocal stress, referred to the global system, at the provided point.
   * 
   * @param element The element containing the provided point where wants to
   * evaluate the nonlocal stress.
   * @param coords The provided point where wants to evaluate the nonlocal
   * stress.
   * 
   * @return The (IMatrix) nonlocal stress, referred to the global system, at
   * the provided point.
   */
  protected IMatrix getNonLocalStress(Element element, IVector coords) {
    IPoint3d point = new IPoint3d(coords.toDoubleArray());

    ArrayList<ElementLine> elementEdges = element.getShape().getLines(element.getIncidence());

    IMatrix coordsVertices = new IMatrix(elementEdges.size() + 1, 2);
    for (int i = 0; i < elementEdges.size(); i++) {
      coordsVertices.addElement(i, 0, elementEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, elementEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(elementEdges.size(), 0, elementEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(elementEdges.size(), 1, elementEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;
    double secundaryDiagonal = 0.0;
    for (int i = 0; i < elementEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secundaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secundaryDiagonal) / 2;

    double lc = Math.sqrt(area);

    double l = 1.5 * lc;

    ListIterator<Degeneration> mps = element.getDegenerations().listIterator();
    ArrayList<Double> weights = new ArrayList<Double>();
    IPoint3d p;
    double r;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      p = new IPoint3d(element.getCartesianPointCoords(degeneration.getRepresentation().getNaturalcoords().toDouble()).toDoubleArray());
      r = point.distance(p);
      weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
    }

    double sumW = 0.0;
    for (int i = 0; i < weights.size(); i++) {
      sumW += weights.get(i);
    }

    mps = element.getDegenerations().listIterator();
    IVector sNonLocal = new IVector(element.getAnalysisModel().getNumberOfInternalVariables());
    IVector s = null;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      try {
        s = degeneration.mountDualInternalVariableVector(element.getPointInternalVariables(degeneration));
      } catch (Exception e) {
        e.printStackTrace();
      }
      s.scale(weights.get(mps.previousIndex()) / sumW);
      sNonLocal.add(s);
    }

    IMatrix nonLocalStressTensor = element.getAnalysisModel().getActiveDualInternalVariablesTensor(sNonLocal);

    return nonLocalStressTensor;
  }

  /**
   * @return All points, sequentially, defining this discontinuity (first point
   * up to the last point).
   */
  public ArrayList<IPoint3d> getAllPoints() {
    ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();
    IPoint3d currentPoint = firstPoint;
    boolean isLastPoint = false;

    do {
      allPoints.add(currentPoint);
      for (int i = 0; i < elemDiscontinuity.size(); i++) {
        if (((IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT)).isTheSame(currentPoint)) {
          currentPoint = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          if (currentPoint.isTheSame(lastPoint)) {
            allPoints.add(currentPoint);
            isLastPoint = true;
          }
          break;
        }
      }
    } while (!isLastPoint);

    return allPoints;
  }

  /**
   * Returns the transformation matrix to the global coordinates system to the
   * local crack system --> for cohesive integration, considering that n
   * direction is the perpendicular direction to the x crack direction
   * 
   * @param pIni initial point of the crack
   * @param pFin final point of the crack
   * @param dominion problem dimension
   * @return l transformation matrix
   */

  public static IMatrix getLocalCrackMatrixTransformation(IPoint3d pIni, IPoint3d pFin, int dominion) {
    IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    double scale = 1.0 / crackOrientation.norm();
    crackOrientation.scale(scale);

    // The transformation matrix of the global system (XYZ) to the crack local
    // system (normal x tangential).

    IMatrix l = new IMatrix(dominion, dominion);
    if (dominion == 2) {
      double cos = crackOrientation.getElement(1);
      double sin = -crackOrientation.getElement(0);
      l.setElement(0, 0, cos);
      l.setElement(0, 1, sin);
      l.setElement(1, 0, -sin);
      l.setElement(1, 1, cos);
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }
    return l;
  }

  /**
   * This method identifies if a notch on elements edge is on the right or on
   * the left (vector reference: firstPoint --> lastPoint) of the elements. This
   * is necessary to properly compute Heaviside enrichment, that depends on the
   * value of boolean isCrackOnEdgeAndElementsOnRight.
   * 
   * @param i identifies if the element considered is the first (=0) or the last
   * (=1) one
   * @param edgeDiscontinuity the element edge that is coincident with the notch
   * @param elmSecondPoint second crack point on the element
   */

  public void locateElmRelativelyAnEdgeCrack(int i, ElementLine edgeDiscontinuity, IPoint3d elmSecondPoint) {
    IPoint3d analysisPoint = new IPoint3d();

    for (int l = 0; l < elemDiscontinuity.get(i).getIncidence().size(); l++) {
      if (!edgeDiscontinuity.getNodes().contains(elemDiscontinuity.get(i).getIncidence().get(l))) {
        analysisPoint = elemDiscontinuity.get(i).getIncidence().get(l).getNode().getPoint();
        break;
      }
    }

    IPoint3d ab = new IPoint3d(elmSecondPoint.getX() - firstPoint.getX(), elmSecondPoint.getY() - firstPoint.getY(), elmSecondPoint.getZ() - firstPoint.getZ());
    IPoint3d ac = new IPoint3d(analysisPoint.getX() - firstPoint.getX(), analysisPoint.getY() - firstPoint.getY(), analysisPoint.getZ() - firstPoint.getZ());

    double abxac = ab.getX() * ac.getY() - ab.getY() * ac.getX();

    if (abxac < 0) {
      isCrackOnEdgeAndElementsOnRight = true;
    }
  }

  /**
   * Identifies which of the element edges is coincident with a crack
   * 
   * @param elementEdges ArrayList of ElementLine that represent the element
   * edges
   * @return edgeDiscontinuity the element edge that is coincident with the
   * notch
   */

  public ElementLine identifyEdgeDiscontinuityWhenCrackIsOnEdge(ArrayList<ElementLine> elementEdges) {

    ElementLine edgeDiscontinuity = new ElementLine();
    IPoint3d pIni;
    IPoint3d pFin;

    for (int i = 0; i < elementEdges.size(); i++) {

      pIni = elementEdges.get(i).getNodes().get(0);
      pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin) || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
        edgeDiscontinuity = elementEdges.get(i);
        break;
      }
    }
    return edgeDiscontinuity;
  }

  /**
   * Identifies which of the element edges is touched by the notch.
   * 
   * @param elementEdges ArrayList of ElementLine that represent the element
   * edges
   * @param pointOnEdge crack point on the element that is over an edge
   * @return edgeDiscontinuity the element edge that is touched by the notch
   */

  public ElementLine identifiyEdgeDiscontinuityTip(ArrayList<ElementLine> elementEdges, IPoint3d pointOnEdge) {

    IPoint3d pIni;
    IPoint3d pFin;

    ElementLine edgeDiscontinuityTip = new ElementLine();

    for (int i = 0; i < elementEdges.size(); i++) {
      pIni = elementEdges.get(i).getNodes().get(0);
      pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
        edgeDiscontinuityTip = elementEdges.get(i);
        break;
      }
    }
    return edgeDiscontinuityTip;
  }

  /**
   * States whether a point is in or on domain.
   * 
   * @author Thaianne Oliveira Adapted from a method created by Humberto
   * Monteiro in Humberto_GLPropagation_Bruna_Local branch
   * @param point An IPoint3d that represents the required point
   * @return <code>true</code> if it is or <code>false</code> otherwise.
   */

  public boolean isThisPointInOrOnDomain(IPoint3d point, Model model) {
    HalfEdgeDataStructure heds = model.getModelHalfEdgeDataStructure();
    ArrayList<Edge> boundaryEdges = heds.getBoundaryEdges();

    if (ComputationalGeometry.isPointInOrOnPolygonByRayCast(boundaryEdges, point)) {
      return true;
    }
    return false;
  }

  /**
   * Gets the angle theta assumed by a crack during the propagation relatively
   * to global coordinates system
   * 
   * @param directionVector direction assumed by the crack
   * @return theta angle of the direction assumed by the crack
   */

  public double getThetaOnPropagation(IPoint3d directionVector) {
    double tolerance = 2.0E-6;
    double lx = directionVector.getX();
    double ly = directionVector.getY();
    double theta = Math.acos(lx);

    // Preventing errors in adjustment due to zero representation

    if (Math.abs(lx) < tolerance) {
      lx = 0.0;
    }

    if (Math.abs(ly) < tolerance) {
      ly = 0.0;
    }

    if (lx > 0) {
      if (ly * lx < 0) {
        theta = 2 * Math.PI - theta; // quarto quadrante
      }
    } else if (lx < 0) {
      if (ly * lx > 0) {
        theta = 2 * Math.PI - theta; // terceiro quadrante
      }
    } else if (lx == 0) {
      if (ly < 0) {
        theta = 3 * Math.PI / 2; // terceiro quadrante
      }
    }
    return theta;
  }

  public boolean checkIfItIsACohesiveCrackTipEnrichment(EnrichmentType enrichment) {
    boolean doesNodeHaveACohesiveEnrich = false;
    if (enrichment instanceof CohesiveCrackTipEnrichment) {
      doesNodeHaveACohesiveEnrich = true;
    } else if (enrichment instanceof StableEnrichmentType) {
      if (enrichment.getStableEnrichment() instanceof CohesiveCrackTipEnrichment) {
        doesNodeHaveACohesiveEnrich = true;
      }
    }
    return doesNodeHaveACohesiveEnrich;

  }

  /**
   * This method sets on currentElement a crackIntersectionPoint for Numerical
   * Integration Redefinition (subdivision of elements on propagation).
   * @param elm where the intersection must be found
   */

  public void computeCrackIntersectionPointForNumericalIntegrationRedefinition(Element elm) {

    ArrayList<ElementLine> elementEdges;
    elementEdges = elm.getShape().getLines(elm.getIncidence());
    IPoint3d extendedIntersection;
    IPoint3d pIni;
    IPoint3d pFin;

    if (this.isThisTheFirstCrackSegment) {
      if (((GFemElementDiscreteCrack) elm).isCrackTipInside()) {
        for (int i = 0; i < elementEdges.size(); i++) {
          pIni = elementEdges.get(i).getNodes().get(0);
          pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
          extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni, pFin);
          if (extendedIntersection != null) {
            if (!ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(firstPoint) < extendedIntersection.distance(lastPoint)) {
                  ((GFemElementDiscreteCrack) elm).setCrackIntersection(extendedIntersection);
                  break;
                }
              }
            }

          }
        }
      }

    } else if (this.isThisTheLastCrackSegment) {
      if (((GFemElementDiscreteCrack) elm).isCrackTipInside()) {
        for (int i = 0; i < elementEdges.size(); i++) {
          pIni = elementEdges.get(i).getNodes().get(0);
          pFin = elementEdges.get(i).getNodes().get(elementEdges.get(i).getNodes().size() - 1);
          extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni, pFin);
          if (extendedIntersection != null) {
            if (!ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                if (extendedIntersection.distance(firstPoint) > extendedIntersection.distance(lastPoint)) {
                  ((GFemElementDiscreteCrack) elm).setCrackIntersection(extendedIntersection);
                  break;
                }
              }
            }

          }
        }
      }

    }
  }

  /**
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * @return the firstPoint
   */
  public IPoint3d getFirstPoint() {
    return firstPoint;
  }

  /**
   * @param firstPoint the firstPoint to set
   */
  public void setFirstPoint(IPoint3d firstPoint) {
    this.firstPoint = firstPoint;
  }

  /**
   * @return the lastPoint
   */
  public IPoint3d getLastPoint() {
    return lastPoint;
  }

  /**
   * @param lastPoint the lastPoint to set
   */
  public void setLastPoint(IPoint3d lastPoint) {
    this.lastPoint = lastPoint;
  }

  /**
   * @return the elements
   */
  public ArrayList<Element> getElements() {
    return elements;
  }

  /**
   * @param elements the elements to set
   */
  public void setElements(ArrayList<Element> elements) {
    this.elements = elements;
  }

  /**
   * @return the elemDiscontinuity
   */
  public ArrayList<Element> getElemDiscontinuity() {
    return elemDiscontinuity;
  }

  /**
   * @param elemDiscontinuity the elemDiscontinuity to set
   */
  public void setElemDiscontinuity(ArrayList<Element> elemDiscontinuity) {
    this.elemDiscontinuity = elemDiscontinuity;
  }

  /**
   * @return the enrichedNodes
   */
  public ArrayList<Node> getEnrichedNodes() {
    return enrichedNodes;
  }

  /**
   * @param enrichedNodes the enrichedNodes to set
   */
  public void setEnrichedNodes(ArrayList<Node> enrichedNodes) {
    this.enrichedNodes = enrichedNodes;
  }

  /**
   * Determines if the notch/crack is modeled by G/XFEM or SGFEM
   * 
   * @return methodApproach string that identifies the method used to simulate
   * the notch/crack
   */

  public String getMethodApproach() {
    return methodApproach;
  }

  /**
   * Modifies the string used to identify if the notch/crack is modeled by
   * G/XFEM or SGFEM
   * 
   * @param methodApproach string that identifies the method used to simulate
   * the notch/crack
   */

  public void setMethodApproach(String methodApproach) {
    this.methodApproach = methodApproach;
  }

  /**
   * Determines if the notch/crack is modeled using Standard Heaviside functions
   * or linear Heaviside functions
   * 
   * @return heavisideApproach string that identifies the kind of Heaviside
   * functions used to simulate the notch/crack
   */

  public String getHeavisideApproach() {
    return heavisideApproach;
  }

  /**
   * Modifies the string used to identify if the notch/crack is modeled using
   * Standard Heaviside functions or linear Heaviside functions
   * 
   * @param heavisideApproach string that identifies the kind of Heaviside
   * functions used to simulate the notch/crack
   */

  public void setHeavisideApproach(String heavisideApproach) {
    this.heavisideApproach = heavisideApproach;
  }

  /**
   * @return boolean used to determine the correct value of Heaviside function
   * when a notch coincides with an elements edge
   */

  public boolean isCrackOnEdgeAndElementsOnRight() {
    return isCrackOnEdgeAndElementsOnRight;
  }

  /**
   * Used to change the value of the boolean employed to determine the correct
   * value of Heaviside function when a notch coincides with an elements edge
   * 
   * @param isCrackOnEdgeAndElementsOnRight boolean to be setted
   */

  public void setCrackOnEdgeAndElementsOnRight(boolean isCrackOnEdgeAndElementsOnRight) {
    this.isCrackOnEdgeAndElementsOnRight = isCrackOnEdgeAndElementsOnRight;
  }

  /**
   * Gets the crack increment prescribed by the user
   * 
   * @return increment
   */

  public double getIncrement() {
    return increment;
  }

  /**
   * Sets the value of crack increment in a propagation simulation
   * 
   * @param increment crack increment prescribed by the user
   */

  public void setIncrement(double increment) {
    this.increment = increment;
  }

  public IPoint3d getNextFirstPoint() {
    return nextFirstPoint;
  }

  public void setNextFirstPoint(IPoint3d nextFirstPoint) {
    this.nextFirstPoint = nextFirstPoint;
  }

  public IPoint3d getNextLastPoint() {
    return nextLastPoint;
  }

  public void setNextLastPoint(IPoint3d nextLastPoint) {
    this.nextLastPoint = nextLastPoint;
  }

  public String getReferenceCrackLabel() {
    return referenceCrackLabel;
  }

  public void setReferenceCrackLabel(String referenceCrackLabel) {
    this.referenceCrackLabel = referenceCrackLabel;
  }

  public boolean isThisTheFirstCrackSegment() {
    return isThisTheFirstCrackSegment;
  }

  public void setThisTheFirstCrackSegment(boolean isThisTheFirstCrackSegment) {
    this.isThisTheFirstCrackSegment = isThisTheFirstCrackSegment;
  }

  public boolean isThisTheLastCrackSegment() {
    return isThisTheLastCrackSegment;
  }

  public void setThisTheLastCrackSegment(boolean isThisTheLastCrackSegment) {
    this.isThisTheLastCrackSegment = isThisTheLastCrackSegment;
  }

  public ArrayList<Node> getAllNodesEnrichedWithHeaviside() {
    return allNodesEnrichedWithHeaviside;
  }

  public void setAllNodesEnrichedWithHeaviside(ArrayList<Node> allNodesEnrichedWithHeaviside) {
    this.allNodesEnrichedWithHeaviside = allNodesEnrichedWithHeaviside;
  }

  public double getNextFirstTheta0() {
    return nextFirstTheta0;
  }

  public void setNextFirstTheta0(double nextFirstTheta0) {
    this.nextFirstTheta0 = nextFirstTheta0;
  }

  public double getNextLastTheta0() {
    return nextLastTheta0;
  }

  public void setNextLastTheta0(double nextLastTheta0) {
    this.nextLastTheta0 = nextLastTheta0;
  }

  public Element getFirstElement() {
    return firstElement;
  }

  public void setFirstElement(Element firstElement) {
    this.firstElement = firstElement;
  }

  public Element getLastElement() {
    return lastElement;
  }

  public void setLastElement(Element lastElement) {
    this.lastElement = lastElement;
  }

  public Element getNextFirstReferenceElement() {
    return nextFirstReferenceElement;
  }

  public void setNextFirstReferenceElement(Element nextFirstReferenceElement) {
    this.nextFirstReferenceElement = nextFirstReferenceElement;
  }

  public Element getNextLastReferenceElement() {
    return nextLastReferenceElement;
  }

  public void setNextLastReferenceElement(Element nextLastReferenceElement) {
    this.nextLastReferenceElement = nextLastReferenceElement;
  }

  public double getTheta0() {
    return theta0;
  }

  public void setTheta0(double theta0) {
    this.theta0 = theta0;
  }

}