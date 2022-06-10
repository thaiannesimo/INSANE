package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing a crack used in the ZZ-BD error estimator. This class is
 * employed in the enriched global problem of GFEM Global-Local analysis.
 * 
 * @author Gabriela Fonseca
 */
public class CrackErrorEstimation {

  // ## BEGIN ATTRIBUTES #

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

  /**
   * List of nodes to be enriched with Heaviside enrichment function.
   */
  private ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();

  /** The Model. */
  private Model model;

  /** Model's Elements list. */
  private ArrayList<Element> elements;

  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /** Some useful booleans. */
  ElementLine FirstElemOnOuterBoundEdges;
  ElementLine LastElemOnOuterBoundEdges;

  /** Arrays containing all first points/ last points. */

  /** Required parameters for CrackEnrichment classes. */
  private double firstTheta0;
  private double lastTheta0;

  /** 1 for single crackTip 2 for double crackTips. */
  private int SingleOrDoubleCrackTip;

  private boolean lins2019 = false;
  
  private boolean geometricalEnrichment = false;
  
  /** The value of the enrichment radius (for geometrical enrichment). */
  private double enrichmentRadius;
  
  private int fractureMode = 0;

  // ## END ATTRIBUTES #

  /**
   * The default constructor.
   */
  public CrackErrorEstimation() {

  }

  /**
   * The class constructor.
   */
  public CrackErrorEstimation(NewLefmCrackGrowthByGfem crack, Model model) {

    this.firstPoint = crack.getFirstPoint();
    this.lastPoint = crack.getLastPoint();
    this.label = crack.getLabel();
    this.model = model;
    this.elements = this.model.getElementsList();

    this.firstTheta0 = crack.getFirstTheta0();
    this.lastTheta0 = crack.getLastTheta0();
    this.SingleOrDoubleCrackTip = crack.getSingleOrDoubleCrackTip();

    this.lins2019 = crack.isLins2019();
    
    this.geometricalEnrichment = crack.isGeometricalEnrichment();
    this.enrichmentRadius = crack.getEnrichmentRadius();

    this.fractureMode = crack.getFractureMode();
  }

  /**
   * This method builds a notch through the representation of a "linear"
   * Discontinuity by the nodal enrichment with discontinuous and crack
   * enrichments.
   * <p>
   * If the crack tip falls inside an element, all the nodes of this element are
   * enriched with Crack Enrichment functions only. This is the only difference
   * between this method and the one form "NewLefmCrackGrowthByGfem" class.
   * 
   * @author Gabriela Fonseca
   */

  public ArrayList<Node> selectNodes() {

    boolean onlyOneElement = false;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d extendedIntersection;
    boolean isFirstPointInsideElem = false;
    boolean isLastPointInsideElem = false;

    if (!this.lins2019) {

      // Sets the element that contains the first point of this discontinuity.
      for (int i = 0; i < elements.size(); i++) {
        if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
          if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
            elemDiscontinuity.add(elements.get(i));
            onlyOneElement = true;

            break;
          } else {
            if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
              isFirstPointInsideElem = true;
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
              isLastPointInsideElem = true;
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
                  // BRUNA BEGIN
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

      // Stores the first and last element that interact with this
      // discontinuity.
      if (onlyOneElement) {
        firstElement = elemDiscontinuity.get(0);
        lastElement = firstElement;
      } else {
        firstElement = elemDiscontinuity.get(0);
        lastElement = elemDiscontinuity.get(1);
      }

      // Sets the nodes that will not be enriched, among those belonging to the
      // elements containing this discontinuity.
      ArrayList<Node> nodesNotEnrichedWithHeaviside = new ArrayList<Node>();

      ArrayList<ElementLine> firstElementEdges;
      ArrayList<ElementLine> lastElementEdges;

      if (onlyOneElement) {
        // The single element.
        firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());

        if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices()) && ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {
          for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
            if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
              nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
              if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
                }
              }
            }
          } else if (!isFirstOuterContourEdge) {
            for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
              if (edgeDiscontinuityFirstTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
                }
              }
            }
          } else if (!isLastOuterContourEdge) {
            for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
              if (edgeDiscontinuityLastTip.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
            if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))
                || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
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
            if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))
                || edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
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
                if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
                  nodesNotEnrichedWithHeaviside.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
                }
              }
            }
          }
        }
      }

      // Sets nodes to be enriched with Heaviside function:
      ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();
      for (int i = 0; i < elemDiscontinuity.size(); i++) {
        for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
          if (!nodesNotEnrichedWithHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())
              && !nodesToBeEnrichedWithHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
            nodesToBeEnrichedWithHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          }
        }
      }

      // Sets the nodes to be enriched with Crack Enrichment functions (if the
      // crack tip is inside one
      // element):

      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentLastPoint = new ArrayList<Node>();
      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentFirstPoint = new ArrayList<Node>();

      // Last crack tip point
      if (isLastPointInsideElem) {
        for (int i = 0; i < lastElement.getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(lastElement.getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(lastElement.getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : lastElement.getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }

        }
      }

      // First crack tip point
      if (isFirstPointInsideElem && this.SingleOrDoubleCrackTip == 2) {
        for (int i = 0; i < firstElement.getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint.contains(firstElement.getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentFirstPoint.add(firstElement.getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : firstElement.getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }
        }

      }

      // Only OD enrichments:

      for (Node auxN : nodesToBeEnrichedWithHeaviside) {
        if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(auxN)) {
          nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(auxN);
        }
      }
      nodesToBeEnrichedWithHeaviside.clear();

      if (this.isGeometricalEnrichment()) {

        double radius = this.getEnrichmentRadius();

        for (Node n : this.model.getNodesList()) {
          double xp = n.getX();
          double yp = n.getY();

          double rad = Math.sqrt(Math.pow((this.lastPoint.getX() - xp), 2) + Math.pow((this.lastPoint.getY() - yp), 2));

          if (rad <= radius) {
            if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(n) && !nodesToBeEnrichedWithHeaviside.contains(n)) {
              nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(n);

            }
          }

          if (this.SingleOrDoubleCrackTip == 2) {
            if (rad <= radius) {
              if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint.contains(n) && !nodesToBeEnrichedWithHeaviside.contains(n)) {
                nodesToBeEnrichedWithCrackEnrichmentFirstPoint.add(n);

              }
            }

          }
        }
      }
      
      
      if (!nodesToBeEnrichedWithHeaviside.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithHeaviside) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
//             System.out.println(node.getLabel());
          }
        }
      }

      if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithCrackEnrichmentLastPoint) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
//             System.out.println(node.getLabel());
          }
        }
      }

      if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithCrackEnrichmentFirstPoint) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
//             System.out.println(node.getLabel());
          }
        }
      }

    } else {
      // Lins 2019

      //////////////////////////////////////////////////////////////

      // Asymptotic solution:

      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentLastPoint = new ArrayList<Node>();
      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentFirstPoint = new ArrayList<Node>();
      ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();

      Element elm = this.model.getElementsList().get(0);

      double h = elm.getIncidence().get(0).getNode().getY() - elm.getIncidence().get(2).getNode().getY();
      h = Math.abs(h);

      double xDir = 0.625;
      double xEsq = 0.375;

      double ySup = 0.625;
      double yInf = 0.375;

      for (Node node : this.model.getNodesList()) {
        double x = node.getX();
        double y = node.getY();

        double limInfY = 0.5 - h;
        double limSupY = 0.5 + h;

        double checkXSup = 0.5 - x;

        double checkYInf = y - limInfY;
        double checkYSup = limSupY - y;


        // Atravessados pela trinca

        if (checkXSup > 0.0 || Math.abs(checkXSup) < 1e-6) {  // x<=0.5
          if (checkYInf > 0.0 || Math.abs(checkYInf) < 1e-6) { // y>=0.5-h
            if (checkYSup > 0.0 || Math.abs(checkYSup) < 1e-6) { // y<=0.5+h
              if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(node)) {
                nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(node);

              }

            }
          }

        }

        // Raio de enriquecimento

        if (x >= xEsq && x <= xDir) {
          if (y >= yInf && y <= ySup) {

            if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(node)) {
              nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(node);

            }

          }
        }

      }
       
      if (!nodesToBeEnrichedWithHeaviside.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithHeaviside) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
            // System.out.println(node.getLabel());
          }
        }
      }

      if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithCrackEnrichmentLastPoint) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
            // System.out.println(node.getLabel());
          }
        }
      }

      if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint.isEmpty()) {
        for (Node node : nodesToBeEnrichedWithCrackEnrichmentFirstPoint) {
          if (!this.nodesToBeEnriched.contains(node)) {
            this.nodesToBeEnriched.add(node);
            // System.out.println(node.getLabel());
          }
        }
      }

    }

//    System.out.println("Nodes enriched with branch functions:");
//    for(Node n: this.nodesToBeEnriched) {
//      System.out.println(n.getLabel());
//    }
    return nodesToBeEnriched;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public IPoint3d getFirstPoint() {
    return firstPoint;
  }

  public void setFirstPoint(IPoint3d firstPoint) {
    this.firstPoint = firstPoint;
  }

  public IPoint3d getLastPoint() {
    return lastPoint;
  }

  public void setLastPoint(IPoint3d lastPoint) {
    this.lastPoint = lastPoint;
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

  public ArrayList<Node> getNodesToBeEnriched() {
    return nodesToBeEnriched;
  }

  public void setNodesToBeEnriched(ArrayList<Node> nodesToBeEnriched) {
    this.nodesToBeEnriched = nodesToBeEnriched;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  public ArrayList<Element> getElements() {
    return elements;
  }

  public void setElements(ArrayList<Element> elements) {
    this.elements = elements;
  }

  public ArrayList<Element> getElemDiscontinuity() {
    return elemDiscontinuity;
  }

  public void setElemDiscontinuity(ArrayList<Element> elemDiscontinuity) {
    this.elemDiscontinuity = elemDiscontinuity;
  }

  public ElementLine getFirstElemOnOuterBoundEdges() {
    return FirstElemOnOuterBoundEdges;
  }

  public void setFirstElemOnOuterBoundEdges(ElementLine firstElemOnOuterBoundEdges) {
    FirstElemOnOuterBoundEdges = firstElemOnOuterBoundEdges;
  }

  public ElementLine getLastElemOnOuterBoundEdges() {
    return LastElemOnOuterBoundEdges;
  }

  public void setLastElemOnOuterBoundEdges(ElementLine lastElemOnOuterBoundEdges) {
    LastElemOnOuterBoundEdges = lastElemOnOuterBoundEdges;
  }

  public double getFirstTheta0() {
    return firstTheta0;
  }

  public void setFirstTheta0(double firstTheta0) {
    this.firstTheta0 = firstTheta0;
  }

  public double getLastTheta0() {
    return lastTheta0;
  }

  public void setLastTheta0(double lastTheta0) {
    this.lastTheta0 = lastTheta0;
  }

  public int getSingleOrDoubleCrackTip() {
    return SingleOrDoubleCrackTip;
  }

  public void setSingleOrDoubleCrackTip(int singleOrDoubleCrackTip) {
    SingleOrDoubleCrackTip = singleOrDoubleCrackTip;
  }

  public boolean isLins2019() {
    return lins2019;
  }

  public void setLins2019(boolean lins2019) {
    this.lins2019 = lins2019;
  }

  public boolean isGeometricalEnrichment() {
    return geometricalEnrichment;
  }

  public void setGeometricalEnrichment(boolean geometricalEnrichment) {
    this.geometricalEnrichment = geometricalEnrichment;
  }

  public double getEnrichmentRadius() {
    return enrichmentRadius;
  }

  public void setEnrichmentRadius(double enrichmentRadius) {
    this.enrichmentRadius = enrichmentRadius;
  }

  public int getFractureMode() {
    return fractureMode;
  }

  public void setFractudeMode(int mode) {
    this.fractureMode = mode;
  }

}
