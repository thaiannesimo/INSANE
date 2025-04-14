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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CrackingConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.modeldatamanager.LocalizationAnalysisDataManager;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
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
 * @author Leandro Lopes, Roque Pitangueira, Pamela Reges
 * @since May 2015, last modified January 2025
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

  /** The discontinuous enrichment. */
  private DiscontinuousEnrichment enrichment = new DiscontinuousEnrichment();

  /** The Model. */
  private Model model;

  /** Model's Elements list. */
  private ArrayList<Element> elements;

  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /** List of enriched nodes to represent this discontinuity. */
  private ArrayList<Node> enrichedNodes = new ArrayList<Node>();

  /** The discrete constitutive model. **/
  private CrackingConstModel discreteConstitutiveModel = new CohesiveCrackConstModel();

  /* The keys */

  /** The first point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";

  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";

  /**
   * The default constructor of this Discontinuity.
   */
  public DiscontinuityByGfem() {

  }

  /**
   * The constructor of a "linear" Discontinuity (Suitable to represent a notch).
   * @param firstPoint The first point of this linear Discontinuity (notch).
   * @param lastPoint The last point of this linear Discontinuity (notch).
   * @param label Discontinuity's label.
   * @param model The Model.
   */
  public DiscontinuityByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();

    this.enrichment.setLabel(label);
    this.enrichment.setDiscontinuity(this);

    this.buildNotch();
  }

  /**
   * Build a notch through the representation of a "linear" Discontinuity by the nodal enrichment with discontinuous
   * function.
   */
  private void buildNotch() {
    boolean onlyOneElement = false;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d extendedIntersection;

    // Sets the element that contains the first point of this discontinuity.
    for (int i = 0; i < elements.size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          elemDiscontinuity.add(elements.get(i));
          onlyOneElement = true;
          break;
        } else {
          if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
            elemDiscontinuity.add(elements.get(i));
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
            elemDiscontinuity.add(elements.get(i));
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
              break;
            }
          }
        }
      }
    }

    // Stores in these elements the information relating to their split.
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      elemDiscontinuity.get(i).setSplit(true);
    }

    // Stores the first and last element that interact with this discontinuity.
    if (onlyOneElement) {
      firstElement = elemDiscontinuity.get(0);
      lastElement = firstElement;
    } else {
      firstElement = elemDiscontinuity.get(0);
      lastElement = elemDiscontinuity.get(1);
    }

    // Sets the first and the second point of interaction of this discontinuity
    // with each intercepted elements.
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
    
    //Create integration points for the crack
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      this.setsCrackIntegrationPoints(elemDiscontinuity.get(i));
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      // The single element.
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());

      if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices()) && ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {
        for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
          if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      } else if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())
          || ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {
        IPoint3d pointOnEdge;
        if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())) {
          pointOnEdge = lastPoint;
        } else {
          pointOnEdge = firstPoint;
        }

        ElementLine edgeDiscontinuityTip = new ElementLine();
        boolean isOuterContourEdge = true;
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
            edgeDiscontinuityTip = firstElementEdges.get(i);
            break;
          }
        }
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
      } else {
        ElementLine edgeDiscontinuityFirstTip = new ElementLine();
        boolean isFirstOuterContourEdge = true;
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            edgeDiscontinuityFirstTip = firstElementEdges.get(i);
            break;
          }
        }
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
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            edgeDiscontinuityLastTip = firstElementEdges.get(i);
            break;
          }
        }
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
      }
    } else {
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      lastElementEdges = elemDiscontinuity.get(1).getShape().getLines(elemDiscontinuity.get(1).getIncidence());

      // The first element.
      if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())) {
        ElementLine interceptedEdge = new ElementLine();
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            interceptedEdge = firstElementEdges.get(i);
            break;
          }
        }

        ElementLine edgeInterceptedByExtension = new ElementLine();
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (!ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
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
          if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
            if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
              nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
            }
          }
        }

      } else {
        ElementLine edgeDiscontinuityTip = new ElementLine();
        boolean isOuterContourEdge = true;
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
            if (edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
              if (!nodesNotEnriched.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                nodesNotEnriched.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
              }
            }
          }
        }
      }

      // The last element.
      if (ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(1).getVertices())) {
        ElementLine interceptedEdge = new ElementLine();
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            interceptedEdge = lastElementEdges.get(i);
            break;
          }
        }

        ElementLine edgeInterceptedByExtension = new ElementLine();
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (!ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                edgeInterceptedByExtension = lastElementEdges.get(i);
                break;
              }
            }
          }
        }

        for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
          if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i)) || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
            if (!nodesNotEnriched.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
              nodesNotEnriched.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
            }
          }
        }

      } else {
        ElementLine edgeDiscontinuityTip = new ElementLine();
        boolean isOuterContourEdge = true;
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
          for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
            if (edgeDiscontinuityTip.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
              if (!nodesNotEnriched.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
                nodesNotEnriched.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
              }
            }
          }
        }
      }
    }

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode()) && !nodesToBeEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
          nodesToBeEnriched.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
        }
      }
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnriched);

  }

  /**
   * The constructor of a "not necessarily linear" Discontinuity (Suitable to represent a crack identified by nucleation
   * phenomenon).
   * @param label Discontinuity's label.
   * @param model The Model.
   * @param element An any element that is crossed by this discontinuity (Identified by nucleation phenomenon).
   */
  public DiscontinuityByGfem(String label, Model model, Element element) {
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();

    this.enrichment.setLabel(label);
    this.enrichment.setDiscontinuity(this);

    this.buildCrack(element);
  }

  
  /** The constructor of a "not necessarily linear" Discontinuity (Suitable to represent a crack identified by nucleation
   * phenomenon) using the LocalizationAnalysisDataManager
   * @param string
   * @param gFemModel
   * @param elm
   * @param localizationDataManager
   */
  public DiscontinuityByGfem(String label, Model model, Element element, LocalizationAnalysisDataManager localizationDataManager) {
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();

    this.enrichment.setLabel(label);
    this.enrichment.setDiscontinuity(this);

    this.buildCrack(element,localizationDataManager);
  }

  /**
   * Build a crack through the representation of a "not necessarily linear" Discontinuity by the nodal enrichment with
   * discontinuous function.
   * @param element An any element that is crossed by this discontinuity (Identified by nucleation phenomenon).
   * @param localizationDataManager
   */
  private void buildCrack(Element element, LocalizationAnalysisDataManager localizationDataManager) {
    ArrayList<ElementLine> elementEdges = element.getShape().getLines(element.getIncidence());
    Element currentElement;
    ArrayList<ElementLine> currentElementEdges;
    ArrayList<IPoint3d> vertices;
    IPoint3d centroid;
    IPoint3d directionPoint;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d intersection;
    IPoint3d inputIntersection;
    Element[] extremityElements = new Element[2];
    int foundIntersections = 0;

    // Sets the possible direction of alignment of elements intercepted by this
    // discontinuity by defining the two extremity elements.
    currentElement = element;
    currentElementEdges = elementEdges;
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    IPoint3d elementCentroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    IPoint3d directionVector = this.getInitialSegmentDirectionByAcousticTensor(currentElement,localizationDataManager);
    IPoint3d elementDirectionPoint = new IPoint3d(elementCentroid.getX() + directionVector.getX(), elementCentroid.getY() + directionVector.getY(), elementCentroid.getZ() + directionVector.getZ());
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
                directionVector = this.getInitialSegmentDirectionByAcousticTensor(currentElement, localizationDataManager);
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
            } while (currentElement.checksStrainLocalization(localizationDataManager));

            currentElement = element;
            foundIntersections++;
          }
        }
      } else {
        break;
      }
    }
   
    // Sets the first element of this discontinuity
    if (extremityElements[0] == extremityElements[1]) {
      this.firstElement = extremityElements[0];
      this.lastElement = extremityElements[0]; // Initializes this discontinuity with only one element.
    } else { //selects the element with the larger value for damage
      
      ArrayList<Double> damageValues;
      ListIterator<Degeneration> mps;

      // Damage values in the element stored in extremityElements[0].
      damageValues = new ArrayList<Double>();
      mps = extremityElements[0].getDegenerations().listIterator();
      while (mps.hasNext()) {
        damageValues.add((Double) mps.next().getRepresentation().getConstitutiveVariables("SDAMAGE"));
      }
      final double damageExtremityElement0 = Collections.max(damageValues);

      //Damage values in the element stored in extremityElements[1].
      damageValues = new ArrayList<Double>();
      mps = extremityElements[1].getDegenerations().listIterator();
      while (mps.hasNext()) {
        damageValues.add((Double) mps.next().getRepresentation().getConstitutiveVariables("SDAMAGE"));
      }
      double damageExtremityElement1 = Collections.max(damageValues);

      // Evaluates the element at larger damage and sets the first element of
      // this discontinuity.
      if (damageExtremityElement0 >= damageExtremityElement1) {
        this.firstElement = extremityElements[0];
        this.lastElement = extremityElements[0]; // Initializes this discontinuity with only one element.
      } else {
        this.firstElement = extremityElements[1];
        this.lastElement = extremityElements[1]; // Initializes this discontinuity with only one element.
      }
    
    }

    // Sets the first and the last point of this (initial) discontinuity.
    currentElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    centroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    directionVector = this.getInitialSegmentDirectionByAcousticTensor(firstElement, localizationDataManager);
    directionPoint = new IPoint3d(centroid.getX() + directionVector.getX(), centroid.getY() + directionVector.getY(), centroid.getZ() + directionVector.getZ());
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
    firstElement.setSplit(true);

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

    // Creates the integration points along the discontinuity
    this.setsCrackIntegrationPoints(firstElement);

    // TO-DO: set cohesion

    // Sets the nodes that will not be enriched, among those belonging to the
    // (initially) only one element containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());

    ElementLine edgeDiscontinuityFirstTip = new ElementLine();
    boolean isFirstOuterContourEdge = true;
    for (int i = 0; i < firstElementEdges.size(); i++) {
      pIni = firstElementEdges.get(i).getNodes().get(0);
      pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
        edgeDiscontinuityFirstTip = firstElementEdges.get(i);
        break;
      }
    }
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
    for (int i = 0; i < firstElementEdges.size(); i++) {
      pIni = firstElementEdges.get(i).getNodes().get(0);
      pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
        edgeDiscontinuityLastTip = firstElementEdges.get(i);
        break;
      }
    }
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
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(firstElement.getIncidence().get(i)) || edgeDiscontinuityLastTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isFirstOuterContourEdge) {
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isLastOuterContourEdge) {
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityLastTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    }

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < firstElement.getIncidence().size(); i++) {
      if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
        nodesToBeEnriched.add(firstElement.getIncidence().get(i).getNode());
      }
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnriched);

    // Finalize the build of this discontinuity through the propagation
    // evaluated by the update method.
    this.update(localizationDataManager);
  }
  
  /**
   * Build a crack through the representation of a "not necessarily linear" Discontinuity by the nodal enrichment with
   * discontinuous function.
   * @param element An any element that is crossed by this discontinuity (Identified by nucleation phenomenon).
   */
  private void buildCrack(Element element) {
    ArrayList<ElementLine> elementEdges = element.getShape().getLines(element.getIncidence());
    Element currentElement;
    ArrayList<ElementLine> currentElementEdges;
    ArrayList<IPoint3d> vertices;
    IPoint3d centroid;
    IPoint3d directionPoint;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d intersection;
    IPoint3d inputIntersection;
    Element[] extremityElements = new Element[2];
    int foundIntersections = 0;

    // Sets the possible direction of alignment of elements intercepted by this
    // discontinuity by defining the two extremity elements.
    currentElement = element;
    currentElementEdges = elementEdges;
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    IPoint3d elementCentroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    IPoint3d directionVector = this.getInitialSegmentDirectionByNonLocalPrincipalStrain(currentElement, elementCentroid);
    IPoint3d elementDirectionPoint = new IPoint3d(elementCentroid.getX() + directionVector.getX(), elementCentroid.getY() + directionVector.getY(), elementCentroid.getZ() + directionVector.getZ());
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
            } while (currentElement.checksStrainLocalization());

            currentElement = element;
            foundIntersections++;
          }
        }
      } else {
        break;
      }
    }

    // Sets the first element of this discontinuity, defined by the larger
    // principal strain.
    if (extremityElements[0] == extremityElements[1]) {
      this.firstElement = extremityElements[0];
      this.lastElement = extremityElements[0]; // Initializes this discontinuity with only one element.
    } else {
      ArrayList<Double> largerPrincipalStrains;
      ListIterator<Degeneration> mps;

      // Larger principal strain in the element stored in extremityElements[0].
      largerPrincipalStrains = new ArrayList<Double>();
      mps = extremityElements[0].getDegenerations().listIterator();
      while (mps.hasNext()) {
        largerPrincipalStrains.add(extremityElements[0].getAnalysisModel().getPrincipalValues(extremityElements[0].getPointInternalVariables(mps.next())).getElement(0));
      }
      final double largerStrainExtremityElement0 = Collections.max(largerPrincipalStrains);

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
        this.lastElement = extremityElements[0]; // Initializes this discontinuity with only one element.
      } else {
        this.firstElement = extremityElements[1];
        this.lastElement = extremityElements[1]; // Initializes this discontinuity with only one element.
      }
    }

    // Sets the first and the last point of this (initial) discontinuity.
    currentElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());
    vertices = new ArrayList<IPoint3d>(currentElementEdges.size());
    for (int i = 0; i < currentElementEdges.size(); i++) {
      vertices.add(currentElementEdges.get(i).getNodes().get(0));
    }
    centroid = ComputationalGeometry.barycentre2(vertices).getCoords();
    directionVector = this.getInitialSegmentDirectionByNonLocalPrincipalStrain(firstElement, centroid);
    directionPoint = new IPoint3d(centroid.getX() + directionVector.getX(), centroid.getY() + directionVector.getY(), centroid.getZ() + directionVector.getZ());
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
    firstElement.setSplit(true);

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

    // Sets the parameters for consideration of cohesion in the segment of the
    // crack that splits this first element.
    this.setsCohesion(firstElement);

    // Sets the nodes that will not be enriched, among those belonging to the
    // (initially) only one element containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges = firstElement.getShape().getLines(firstElement.getIncidence());

    ElementLine edgeDiscontinuityFirstTip = new ElementLine();
    boolean isFirstOuterContourEdge = true;
    for (int i = 0; i < firstElementEdges.size(); i++) {
      pIni = firstElementEdges.get(i).getNodes().get(0);
      pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
        edgeDiscontinuityFirstTip = firstElementEdges.get(i);
        break;
      }
    }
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
    for (int i = 0; i < firstElementEdges.size(); i++) {
      pIni = firstElementEdges.get(i).getNodes().get(0);
      pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
        edgeDiscontinuityLastTip = firstElementEdges.get(i);
        break;
      }
    }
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
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(firstElement.getIncidence().get(i)) || edgeDiscontinuityLastTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isFirstOuterContourEdge) {
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityFirstTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    } else if (!isLastOuterContourEdge) {
      for (int i = 0; i < firstElement.getIncidence().size(); i++) {
        if (edgeDiscontinuityLastTip.getNodes().contains(firstElement.getIncidence().get(i))) {
          if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesNotEnriched.add(firstElement.getIncidence().get(i).getNode());
          }
        }
      }
    }

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < firstElement.getIncidence().size(); i++) {
      if (!nodesNotEnriched.contains(firstElement.getIncidence().get(i).getNode())) {
        nodesToBeEnriched.add(firstElement.getIncidence().get(i).getNode());
      }
    }

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnriched);

    // Finalize the build of this discontinuity through the propagation
    // evaluated by the update method.
    this.update();
  }

  /**
   * Updates the representation of this discontinuity due to the propagation.
   */
  public void update() {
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
      } else if (currentElement.checksStrainLocalization()) {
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
          directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, this.getAllPoints().get(1), firstPoint);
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
                  currentElement.setSplit(true);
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

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched);

      } else {
        propagation = false;
      }
    }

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
      } else if (currentElement.checksStrainLocalization()) {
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
          directionVector = this.getDiscontinuityDirectionByNonLocalPrincipalStrain(currentElement, this.getAllPoints().get(this.getAllPoints().size() - 2), lastPoint);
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
                  currentElement.setSplit(true);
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

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched);

      } else {
        propagation = false;
      }
    }
  }
  
  /**
   * Updates the representation of this discontinuity due to the propagation.
   * @param LocalizationAnalysisDataManager
   */
  public void update(LocalizationAnalysisDataManager localizationDataManager) {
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
    
    boolean propagationAux = false; //adicionado para restringir a propagação para um elemento por vez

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
      } else if (currentElement.checksStrainLocalization(localizationDataManager)) {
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
          directionVector = this.getDiscontinuityDirectionByAcousticTensor(currentElement, this.getAllPoints().get(1), firstPoint);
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
                  currentElement.setSplit(true);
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

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its first point, with the current
          // first element.
          System.out.println("\nCurrent first element containing the discontinuity " + label + ", due propagation of its first point: \n");
          pIni = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) firstElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(firstElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the integration points along the discontinuity
          this.setsCrackIntegrationPoints(firstElement);
          
          //TO-DO: set cohesion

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

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched);

      } else {
        propagation = false;
      }
    }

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
      } else if (currentElement.checksStrainLocalization(localizationDataManager) && !propagationAux) {
        //propagationAux = true;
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
          directionVector = this.getDiscontinuityDirectionByAcousticTensor(currentElement, this.getAllPoints().get(this.getAllPoints().size() - 2), lastPoint);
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
                  currentElement.setSplit(true);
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

          // Print the first and second point of intersection of this
          // discontinuity, due propagation of its last point, with the current
          // last element.
          System.out.println("\nCurrent last element containing the discontinuity " + label + ", due propagation of its last point: \n");
          pIni = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
          pFin = (IPoint3d) lastElement.getElementValues(label + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
          System.out.println(lastElement.getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());

          // Sets the integration points along the discontinuity
          this.setsCrackIntegrationPoints(lastElement);
          
          //TO-DO: set cohesion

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

        // Enriching the nodes.
        this.enrichingNodes(nodesToBeEnriched);
        
        

      } else {
        propagation = false;
      }
    }
  }

  /**
   * Sets the parameters for consideration of cohesion in the segment of the crack that splits this element. Note:
   * Number of integration points in the segment of the crack that splits this element: 2 * nPoints - 1 = 2 * (N - 1)
   * --> nPoints ~= N nPoints: Number of points in one direction to exact integration of the element shape function
   * times itself. (N - 1): Degree of the element shape function in one direction. N: Number of nodes of the line shape
   * of the element.
   * @param element The element that will take into account the cohesion in the segment of the crack that it contains.
   */
  private void setsCohesion(Element element) {
    int nPoints = element.getShape().getLineShape().getNumberOfNodes();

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
    Material material = pdgAux.getMaterial();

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
      dinit = bth * g / length;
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
      representation.setWeight(ipWeights.get(i)); // Computes the Jacobian transformation (detJ).
      representation.setAnalysisModel(element.getAnalysisModel());
      representation.setCm(this.discreteConstitutiveModel);

      double ft = l.mul2(this.getNonLocalStress(element, element.getCartesianPointCoords(nc.toDouble()))).mul2(lt).getElement(0, 0);

      if (ft < 0.0) {
        ft = 0.1 * Math.abs(ft);
      }

      PrescribedDegeneration pdg = new PrescribedDegeneration();
      pdg.setLabel(this.label + "-IP-" + (i + 1));
      pdg.setOriginalLabel(pdgAux.getOriginalLabel());
      //pdg.setMaterial(new ConcreteCohesiveCrack(e0, 0.0, 0.0, gf, ft, dinit)); 
      pdg.setMaterial(new ConcreteCohesiveCrack(0, 0.0, 0.0, 1, 0, 0));
      pdg.setThickness(t);
      pdg.setRepresentation(representation);
      pdg.init();

      crackIntegrationPoints.add(pdg);
    }

    ((GFemElement) element).getCracksIntegrationPoints().put(label, crackIntegrationPoints);

  }
  
  /**
   * Creates and sets the integration points in the segment of the crack that splits this element. Note:
   * Number of integration points in the segment of the crack that splits this element: 2 * nPoints - 1 = 2 * (N - 1)
   * --> nPoints ~= N nPoints: Number of points in one direction to exact integration of the element shape function
   * times itself. (N - 1): Degree of the element shape function in one direction. N: Number of nodes of the line shape
   * of the element.
   * @param element The element with the discontinuity.
   */
  private void setsCrackIntegrationPoints(Element element) {
    int nPoints = element.getShape().getLineShape().getNumberOfNodes();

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

    Degeneration pdgAux = element.getDegenerations().get(0);
    double t = ((PrescribedDegeneration) pdgAux).getThickness();

    ArrayList<Degeneration> crackIntegrationPoints = new ArrayList<Degeneration>(nPoints);
    for (int i = 0; i < nPoints; i++) {
      Representation representation = new Representation();
      IPoint3d ip = ipNaturalElementCoords.get(i);
      INaturalCoords nc = new INaturalCoords();
      nc.setCsi1(ip.getX());
      nc.setCsi2(ip.getY());
      representation.setNaturalcoords(nc);
      representation.setWeight(ipWeights.get(i)); // Computes the Jacobian transformation (detJ).
      representation.setAnalysisModel(element.getAnalysisModel());
      representation.setCm(this.discreteConstitutiveModel);

      PrescribedDegeneration pdg = new PrescribedDegeneration();
      pdg.setLabel(this.label + "-IP-" + (i + 1));
      pdg.setOriginalLabel(pdgAux.getOriginalLabel());
      pdg.setMaterial(new ConcreteCohesiveCrack(0, 0.0, 0.0, 1, 0, 0)); //zerar valores de coesão para que o código que faz um loop pelos IPs da trinca não compute coesão      
      pdg.setThickness(t);
      pdg.setRepresentation(representation);
      pdg.init();

      crackIntegrationPoints.add(pdg);
    }

    ((GFemElement) element).getCracksIntegrationPoints().put(label, crackIntegrationPoints);

  }

  /**
   * Enriching the nodes to represent this discontinuity through GFEM.
   * @param nodesToBeEnriched The nodes to be enriched to represent this discontinuity through GFEM.
   */
  @SuppressWarnings("unchecked")
  private void enrichingNodes(ArrayList<Node> nodesToBeEnriched) {
    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (int i = 0; i < nodesToBeEnriched.size(); i++) {
      // Assigns enrichment.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnriched.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichment);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichment);
        nodesToBeEnriched.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to enrichment.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DOF_LABELS)).addPointValue("DiscontinuityByGFEM" + "-" + label + "-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue("DiscontinuityByGFEM" + "-" + label + "-" + dofLabels.get(j));
        }
        nodesToBeEnriched.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to enrichment.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes mass relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }

      // Includes damping relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }

      // Includes spring relating to enrichment, if the node requires this
      // information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes element pre state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes pre derivede state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to enrichment, if the node requires
      // this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to enrichment, if the
      // node requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to enrichment, if the node
      // requires this information.
      if (nodesToBeEnriched.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to enrichment, if the node requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnriched.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnriched.get(i)).addPointValue(0.0);
          }
        }
      }
    }

    // Stores the nodes that were enriched.
    enrichedNodes.addAll(nodesToBeEnriched);

    // Print the enriched nodes due to this discontinuity.
    System.out.println("\nEnriched nodes due to the discontinuity " + label + ": \n");
    for (int i = 0; i < enrichedNodes.size(); i++) {
      System.out.println(enrichedNodes.get(i).getLabel());
    }
  }

  /**
   * Defines the (IPoint3d) direction vector of the initial segment of this discontinuity by nonlocal principal strain.
   * @param initialElement The element that will be split by the initial segment of this discontinuity.
   * @param centroid The centroid of the element that will be split by the initial segment of this discontinuity.
   * @return The (IPoint3d) direction vector of the initial segment of this discontinuity.
   */
  private IPoint3d getInitialSegmentDirectionByNonLocalPrincipalStrain(Element initialElement, IPoint3d centroid) {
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
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(nonLocalStrainTensor);
    IMatrix eigenvalues = ievd.getD();
    IMatrix eigenvectors = ievd.getV();
    IPoint3d discontinuityDirection;
    if (eigenvalues.getElement(0, 0) >= eigenvalues.getElement(1, 1)) {
      discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(1).toDoubleArray());
    } else {
      discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(0).toDoubleArray());
    }

    return discontinuityDirection;
  }
  
  /**
   * Defines the (IPoint3d) direction vector of the initial segment of this discontinuity by an acoustic tensor analysis
   * @param initialElement The element that will be split by the initial segment of this discontinuity
   * @param localizationDataManager
   * @return The (IPoint3d) direction vector of the initial segment of this discontinuity
   * @author Pamela Reges (January, 2025)
   */
  private IPoint3d getInitialSegmentDirectionByAcousticTensor(Element initialElement, LocalizationAnalysisDataManager localizationDataManager) {

    ListIterator<Degeneration> mps = initialElement.getDegenerations().listIterator();
    IPoint3d discontinuityDirection = null;

//    while (mps.hasNext()) {
//      Degeneration degeneration = mps.next();
//      try {
//        if(localizationDataManager.computeForDegeneration(degeneration)) {
//          break;
//        }
//      } catch (Exception e) {
//        // TODO Auto-generated catch block
//        e.printStackTrace();
//      }
//    }
    
    // Gets the normal direction obtained by the localization data manager
//    IPoint3d aux;
//    IVector normalDirection = localizationDataManager.getCp().getSurfaceDirection();
//    aux = new IPoint3d(normalDirection.toDoubleArray());
    
    IPoint3d aux = null;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      IVector normalDirection = degeneration.getDiscontinuitySurface(Degeneration.DISCONTINUITY_SURFACE);
      aux = new IPoint3d(normalDirection.toDoubleArray());
      
      if (degeneration.getDiscontinuity()) {

        // Eliminates coordinates with error (tolerance)
        double error = 0.0001;
        if (Math.abs(aux.getX())<= error) {
          aux.setX(0);
        }
        if (Math.abs(aux.getY())<= error) {
          aux.setY(0);
        }
 
        // Gets the perpendicular direction to the normal vector (PLANE)
        discontinuityDirection = new IPoint3d(aux.getY()*-1, aux.getX(), 0);
        break;
      }

    }

    return discontinuityDirection;
  }

  /**
   * Defines the (IPoint3d) direction vector of the segment of this discontinuity in the current element by nonlocal
   * principal strain. Note: The change in direction of the previous segment to the current segment is limited to 30
   * degrees.
   * @param currentElement The current element that will be splitted by discontinuity.
   * @param previousPoint The previous point of the discontinuity's segment that contains the tip that will propagate.
   * @param tip The discontinuity's tip that will propagate.
   * @return The (IPoint3d) direction vector of the segment of this discontinuity in the current element.
   */
  private IPoint3d getDiscontinuityDirectionByNonLocalPrincipalStrain(Element currentElement, IPoint3d previousPoint, IPoint3d tip) {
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

    double radius = 2 * lc;

    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    ArrayList<Double> weights = new ArrayList<Double>();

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
        r = tip.distance(p);
        if (r <= radius) {
          degenerations.add(degeneration);
          weights.add(1.0 / (Math.pow(2.0 * Math.PI, 1.5) * Math.pow(l, 3.0)) * (Math.exp(-Math.pow(r, 2.0) / (2.0 * (Math.pow(l, 2.0))))));
        }
      }
    }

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
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(nonLocalStrainTensor);
    IMatrix eigenvalues = ievd.getD();
    IMatrix eigenvectors = ievd.getV();
    IPoint3d discontinuityDirection;
    if (eigenvalues.getElement(0, 0) >= eigenvalues.getElement(1, 1)) {
      discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(1).toDoubleArray());
    } else {
      discontinuityDirection = new IPoint3d(eigenvectors.getRowInVectorForm(0).toDoubleArray());
    }

    // The change in direction of the previous segment to the current segment is
    // limited to 30 degrees.
    IPoint3d previousDirection = new IPoint3d(tip.getX() - previousPoint.getX(), tip.getY() - previousPoint.getY(), tip.getZ() - previousPoint.getZ());
    double scale = 1.0 / (tip.distance(previousPoint));
    previousDirection.scale(scale);

    IMatrix t = new IMatrix(3, 3);
    double cos = previousDirection.getX();
    double sin = previousDirection.getY();
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);

    IMatrix tt = t.transpose3();

    IVector globalCurrentDirection = new IVector(discontinuityDirection);
    IVector localCurrentDirection = t.mul(globalCurrentDirection);

    if (localCurrentDirection.getElement(0) < 0.0 || localCurrentDirection.getElement(1) == -1.0) {
      localCurrentDirection.scale(-1.0);
    }

    double limit = Math.sqrt(3.0) / 2.0;
    if (localCurrentDirection.getElement(0) < limit) {
      localCurrentDirection.setElement(0, limit);
      if (localCurrentDirection.getElement(1) >= 0.0) {
        localCurrentDirection.setElement(1, 0.5);
      } else {
        localCurrentDirection.setElement(1, -0.5);
      }

      globalCurrentDirection = tt.mul(localCurrentDirection);
      discontinuityDirection = new IPoint3d(globalCurrentDirection.getVector());
    }

    return discontinuityDirection;
  }
  
  /**
   * Defines the (IPoint3d) direction vector of the segment of this discontinuity in the current element by an analysis of the acoustic tensor
   * @param currentElement The current element that will be split by discontinuity.
   * @param previousPoint The previous point of the discontinuity's segment that contains the tip that will propagate.
   * @param tip The discontinuity's tip that will propagate.
   * @return The (IPoint3d) direction vector of the segment of this discontinuity in the current element.
   * @author Pamela Reges (January, 2025)
   */
  private IPoint3d getDiscontinuityDirectionByAcousticTensor(Element currentElement, IPoint3d previousPoint, IPoint3d tip) {
    
    ListIterator<Degeneration> mps = currentElement.getDegenerations().listIterator();
    IPoint3d discontinuityDirection = null;
    
    IPoint3d aux = null;
    while (mps.hasNext()) {
      Degeneration degeneration = mps.next();
      IVector normalDirection = degeneration.getDiscontinuitySurface(Degeneration.DISCONTINUITY_SURFACE);
      aux = new IPoint3d(normalDirection.toDoubleArray());
      
      if (degeneration.getDiscontinuity()) {

        // Eliminates coordinates with error (tolerance)
        double error = 0.0001;
        if (Math.abs(aux.getX())<= error) {
          aux.setX(0);
        }
        if (Math.abs(aux.getY())<= error) {
          aux.setY(0);
        }
        
        // Gets the perpendicular direction to the normal vector (PLANE)
        discontinuityDirection = new IPoint3d(aux.getY()*-1, aux.getX(), 0);
        
        break;
      }

    }
    
    // The change in direction of the previous segment to the current segment is
    // limited to 30 degrees.
    IPoint3d previousDirection = new IPoint3d(tip.getX() - previousPoint.getX(), tip.getY() - previousPoint.getY(), tip.getZ() - previousPoint.getZ());
    double scale = 1.0 / (tip.distance(previousPoint));
    previousDirection.scale(scale);

    IMatrix t = new IMatrix(3, 3);
    double cos = previousDirection.getX();
    double sin = previousDirection.getY();
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);

    IMatrix tt = t.transpose3();

    IVector globalCurrentDirection = new IVector(discontinuityDirection);
    IVector localCurrentDirection = t.mul(globalCurrentDirection);

    if (localCurrentDirection.getElement(0) < 0.0 || localCurrentDirection.getElement(1) == -1.0) {
      localCurrentDirection.scale(-1.0);
    }

//    double limit = Math.sqrt(3.0) / 2.0; //cos 30
//    double limit = 0.984808; //cos 10 
//    double limit = 0.996195; //cos 5 
//    if (localCurrentDirection.getElement(0) < limit) {
//      localCurrentDirection.setElement(0, limit);
//      if (localCurrentDirection.getElement(1) >= 0.0) {
//        localCurrentDirection.setElement(1, 0.5); //sin 30
//        localCurrentDirection.setElement(1, 0.173648); //sin 10
//        localCurrentDirection.setElement(1, 0.087156); //sin 5
//      } else {
//        localCurrentDirection.setElement(1, -0.5); //sin 30
//        localCurrentDirection.setElement(1, -0.173648); //sin 10
//        localCurrentDirection.setElement(1, -0.087156); //sin 5
//      }
//
//      globalCurrentDirection = tt.mul(localCurrentDirection);
//      discontinuityDirection = new IPoint3d(globalCurrentDirection.getVector());
//    }


    return discontinuityDirection;
  }

  /**
   * Sets nonlocal stress, referred to the global system, at the provided point.
   * @param element The element containing the provided point where wants to evaluate the nonlocal stress.
   * @param coords The provided point where wants to evaluate the nonlocal stress.
   * @return The (IMatrix) nonlocal stress, referred to the global system, at the provided point.
   */
  private IMatrix getNonLocalStress(Element element, IVector coords) {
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
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the firstPoint.
   * @return the firstPoint
   */
  public IPoint3d getFirstPoint() {
    return firstPoint;
  }

  /**
   * Sets the firstPoint.
   * @param firstPoint the firstPoint to set
   */
  public void setFirstPoint(IPoint3d firstPoint) {
    this.firstPoint = firstPoint;
  }

  /**
   * Returns the lastPoint.
   * @return the lastPoint
   */
  public IPoint3d getLastPoint() {
    return lastPoint;
  }

  /**
   * getAllPoints.
   * @return All points, sequentially, defining this discontinuity (first point up to the last point).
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
   * Setsthe lastPoint.
   * @param lastPoint the lastPoint to set
   */
  public void setLastPoint(IPoint3d lastPoint) {
    this.lastPoint = lastPoint;
  }

  /**
   * Returns the enrichment.
   * @return the enrichment
   */
  public DiscontinuousEnrichment getEnrichment() {
    return enrichment;
  }

  /**
   * Sets the enrichment.
   * @param enrichment the enrichment to set
   */
  public void setEnrichment(DiscontinuousEnrichment enrichment) {
    this.enrichment = enrichment;
  }

  /**
   * Returns the elements.
   * @return the elements
   */
  public ArrayList<Element> getElements() {
    return elements;
  }

  /**
   * Sets the elements.
   * @param elements the elements to set
   */
  public void setElements(ArrayList<Element> elements) {
    this.elements = elements;
  }

  /**
   * Returns the elemDiscontinuity.
   * @return the elemDiscontinuity
   */
  public ArrayList<Element> getElemDiscontinuity() {
    return elemDiscontinuity;
  }

  /**
   * Sets the elemDiscontinuity.
   * @param elemDiscontinuity the elemDiscontinuity to set
   */
  public void setElemDiscontinuity(ArrayList<Element> elemDiscontinuity) {
    this.elemDiscontinuity = elemDiscontinuity;
  }

  /**
   * Returns the enrichedNodes.
   * @return the enrichedNodes
   */
  public ArrayList<Node> getEnrichedNodes() {
    return enrichedNodes;
  }

  /**
   * Sets the enrichedNodes.
   * @param enrichedNodes the enrichedNodes to set
   */
  public void setEnrichedNodes(ArrayList<Node> enrichedNodes) {
    this.enrichedNodes = enrichedNodes;
  }

}