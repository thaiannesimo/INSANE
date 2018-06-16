package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.StressMethod;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a crack growth procedure by GFEM. It is written according to
 * DiscontinuityByGFEM class.
 * 
 * <p>NOTE/: works only for Single Crack Tip and considers only Heaviside enrichment function.
 * 
 * @author Mohammad Malekan, Leandro Lopes, Felicio Barros. Modified by Gabriela Fonseca.
 * 
 * @since June 2016, last modified May 2018.
 */
public class LefmCrackGrowthByGfem {

  // # BEGIN ATTRIBUTES #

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
  private DiscontinuousEnrichment enrichmentDiscontinuous = new DiscontinuousEnrichment();

  /** The Model. */
  private Model localModel;
  
  /** The Model. */
  private Model globalModel;

  /** Model's Elements list. */
  private ArrayList<Element> elements;

  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /**
   * List of enriched nodes to represent this discontinuity by enriching them via Heaviside
   * enrichment function(Discontinuous enrichment).
   */
  private ArrayList<Node> enrichedNodesByHeaviside = new ArrayList<Node>();

  /** The first point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";

  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";

  public static final String ELM_FIRST_POINT_INTERNAL = "ELM_FIRST_POINT_INTERNAL_";

  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT_INTERNAL = "ELM_SECOND_POINT_INTERNAL_";

  ElementLine FirstElemOnOuterBoundEdges;

  private boolean firstPointPropagateStatus = false;

  private boolean isLastElemOnOuterBoundary = false;

  ElementLine LastElemOnOuterBoundEdges;

  private boolean lastPointPropagateStatus = false;

  /** Required parameters for crackEnrichment class. */
  private double firstQ;

  private double firstTheta0;

  private double firstLambda;

  private double lastQ;

  private double lastTheta0;

  private double lastLambda;

  /** An array containing all first points/ last points. */
  private ArrayList<IPoint3d> allFirstPoints = new ArrayList<IPoint3d>();

  private ArrayList<IPoint3d> allLastPoints = new ArrayList<IPoint3d>();

  private ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();

  /** For SIF calculation. */
  private StressMethod stressMethod;

  private StressIntensityFactors interacIntegral;

  /** Total Crack propagation length. */
  private double totalCrackLengthLast = 0;

  /**
   * Defines the fracture mode. 1: mode I 2: mode II 3: mode III 4: mode I & II 5: mode I & III 6:
   * mode II & III.
   */
  private int fractureModes;

  private double integralRadiusMultiplier;

  /** 1 for single crackTip 2 for double crackTips. */
  private int SingleOrDoubleCrackTip;

  private double crackIncrement;

  private int stepCounter = 0;

  // # END ATTRIBUTES #

  /**
   * The default constructor of this Discontinuity.
   */
  public LefmCrackGrowthByGfem() {

  }

  /**
   * The class constructor.
   * 
   * @param firstPoint firstPoint of the discontinuity
   * @param lastPoint secondPoint of the discontinuity
   * @param label label of the discontinuity
   * @param model the gfem model
   * @param firstTheta0 the initial first theta of the discontinuity
   * @param firstQ Q parameter of the discontinuity
   * @param firstLambda Lambda parameter of the discontinuity
   * @param lastTheta0 the initial last theta of the discontinuity
   * @param lastQ Q parameter of the discontinuity
   * @param lastLambda Lambda parameter of the discontinuity
   * @param fracModes The fracture modes of the discontinuity
   * @param integRadiusMult Interaction Integral Radius Multiplier
   * @param singleOrDoubleCrackTip 1 for single crack Tip
   * @param crackInc Crack Increment for propagation
   */
  public LefmCrackGrowthByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model localModel, Model globalModel, double firstTheta0,
      double firstQ, double firstLambda, double lastTheta0, double lastQ, double lastLambda, int fracModes,
      double integRadiusMult, int singleOrDoubleCrackTip, double crackInc) {

    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.localModel = localModel;
    this.globalModel = globalModel;
    this.elements = localModel.getElementsList();
    this.firstTheta0 = firstTheta0;
    this.firstQ = firstQ;
    this.firstLambda = firstLambda;
    this.lastTheta0 = lastTheta0;
    this.lastQ = lastQ;
    this.lastLambda = lastLambda;
    this.fractureModes = fracModes;
    this.integralRadiusMultiplier = integRadiusMult;
    this.SingleOrDoubleCrackTip = singleOrDoubleCrackTip;
    this.crackIncrement = crackInc;

    this.enrichmentDiscontinuous.setLabel(label + "-discEnr");
    this.enrichmentDiscontinuous.setDiscontinuity(this);

    this.buildNotch();
  }

  /**
   * Build a notch through the representation of a "linear" Discontinuity by the nodal enrichment
   * with discontinuous function or by near tip enrichment function. For enrichment node selection
   * strategy see: (Figs. 4 & 5) A finite element method for crack growth without remeshing. Moes et
   * al., Int. J. Numer. Meth. Engng. 46, 131{150 (1999).
   * 
   * @author Mohammad Malekan and Leandro Lopes - modified by Gabriela Fonseca.
   */
  public void buildNotch() {

    // # BEGIN LOCAL VARIABLES #

    boolean onlyOneElement = false;

    // Initial point
    IPoint3d pIni = null;

    // Last point, probably the crack tip point
    IPoint3d pFin = null;

    // Is a point that lies on the element edge and is on the intersection line of the
    // crack line extension by the element edge.
    IPoint3d extendedIntersection;

    // true if the first point is on the first element edge, i.e. the discontinuity isn't inside of
    // the first element
    boolean firstPointInsideElem = false;

    boolean isFirstPointOnOuterContourEdge = false;

    ArrayList<ElementLine> elementEdges;

    boolean lastPointInsideElem = false;

    // # END LOCAL VARIABLES #

    // Sets the element that contains the first point of this discontinuity.

    for (int i = 0; i < elements.size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          if (ComputationalGeometry.isPointInPolygon(lastPoint, elements.get(i).getVertices())) {
            lastPointInsideElem = true;
          } else {
            lastPointInsideElem = false;
          }
          elemDiscontinuity.add(elements.get(i));
          onlyOneElement = true;
          if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
            firstPointInsideElem = true;
          } else {
            firstPointInsideElem = false;
            elementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
            ElementLine edgeDiscontinuityTip = new ElementLine();
            isFirstPointOnOuterContourEdge = true;
            for (int l = 0; l < elementEdges.size(); l++) {
              pIni = elementEdges.get(l).getNodes().get(0);
              pFin = elementEdges.get(l).getNodes().get(elementEdges.get(l).getNodes().size() - 1);
              if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                edgeDiscontinuityTip = elementEdges.get(l);
                break;
              }
            }
            pIni = edgeDiscontinuityTip.getNodes().get(0);
            pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
            int cont = 0;
            for (int l = 0; l < elements.size(); l++) {
              if (elements.get(l).getIncidence().contains(pIni) && elements.get(l).getIncidence().contains(pFin)) {
                cont++;
                if (cont == 2) {
                  isFirstPointOnOuterContourEdge = false;
                  break;
                }
              }
            }
          }
          break;
        } else {
          if (ComputationalGeometry.isPointInPolygon(firstPoint, elements.get(i).getVertices())) {
            elemDiscontinuity.add(elements.get(i));
            firstPointInsideElem = true;
            break;
          } else {
            firstPointInsideElem = false;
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
              } else if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                elemDiscontinuity.add(elements.get(i));
                stop = true;
                break;
              }
            }
            elementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
            ElementLine edgeDiscontinuityTip = new ElementLine();
            isFirstPointOnOuterContourEdge = true;
            for (int l = 0; l < elementEdges.size(); l++) {
              pIni = elementEdges.get(l).getNodes().get(0);
              pFin = elementEdges.get(l).getNodes().get(elementEdges.get(l).getNodes().size() - 1);
              if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                edgeDiscontinuityTip = elementEdges.get(l);
                break;
              }
            }
            pIni = edgeDiscontinuityTip.getNodes().get(0);
            pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
            int cont = 0;
            for (int l = 0; l < elements.size(); l++) {
              if (elements.get(l).getIncidence().contains(pIni) && elements.get(l).getIncidence().contains(pFin)) {
                cont++;
                if (cont == 2) {
                  isFirstPointOnOuterContourEdge = false;
                  break;
                }
              }
            }
            if (stop) {
              break;
            }
          }
        }
      }
    }

    // Sets the other elements, if more than one element interacts with this discontinuity

    if (!onlyOneElement) {

      // Sets the element that contains the last point of this discontinuity.
      for (int i = 0; i < elements.size(); i++) {
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
          if (ComputationalGeometry.isPointInPolygon(lastPoint, elements.get(i).getVertices())) {
            lastPointInsideElem = true;
            elemDiscontinuity.add(elements.get(i));
            break;
          } else {
            lastPointInsideElem = false;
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
      ((GFemElement) elemDiscontinuity.get(i)).setDiscontTypeLabel(label);
    }

    // Stores the first and last element that interact with this discontinuity.

    if (onlyOneElement) {
      firstElement = elemDiscontinuity.get(0);
      if (lastPointInsideElem && firstPointInsideElem) {
        firstElement.setSplit(false);
      }
      lastElement = firstElement;
    } else {
      firstElement = elemDiscontinuity.get(0);

      // The last element is always placed in the second index of the elemDiscontinuity Array.
      lastElement = elemDiscontinuity.get(1);

      if (firstPointInsideElem && !isFirstPointOnOuterContourEdge) {
        firstElement.setSplit(false);
      }
      lastElement.setSplit(false);
    }

    // Sets the first and the second point of interaction of this discontinuity with each
    // intercepted elements.

    if (onlyOneElement) {

      if (firstPointInsideElem) {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL,
            firstPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      }
      if (lastPointInsideElem) {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL,
            lastPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
      }

      // for first element of discontinuity
      this.allFirstPoints.add(firstPoint);
      this.allLastPoints.add(lastPoint);

      this.allPoints.add(firstPoint);
      this.allPoints.add(lastPoint);
    } else {

      // The first element.
      if (firstPointInsideElem) {

        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL,
            firstPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      }

      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (!firstPointInsideElem && !ComputationalGeometry.isTwoLineParallel(firstPoint, lastPoint, pIni, pFin)
            && (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)
                || ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin))) {
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
            break;
          }
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
            break;
          }
        } else {
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
            this.allLastPoints.add(ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
            break;
          } else if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
            this.allLastPoints.add(lastPoint);
            break;
          }
        }
      }
      if (firstPointInsideElem) {
        this.allFirstPoints.add((IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
        this.allPoints.add((IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
      } else {
        this.allFirstPoints.add(
            (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
        this.allPoints.add(
            (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
      }

      // The last element.

      for (int i = 0; i < elemDiscontinuity.get(1).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(1).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(1).getVertices().size()) {
          pFin = elemDiscontinuity.get(1).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(1).getVertices().get(0);
        }
        elemDiscontinuity.get(1).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(1).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
              ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        }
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
                elemDiscontinuity.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    intersection.get(0));
                elemDiscontinuity.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                    intersection.get(1));

                this.allLastPoints.add(intersection.get(1));
                this.allPoints.add(intersection.get(0));
                this.allPoints.add(intersection.get(1));
              } else {
                elemDiscontinuity.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    intersection.get(1));
                elemDiscontinuity.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                    intersection.get(0));

                this.allLastPoints.add(intersection.get(0));
                this.allPoints.add(intersection.get(1));
                this.allPoints.add(intersection.get(0));
              }
              break;
            }
          }
        }
      }
      // for last element of discontinuity.

      this.allLastPoints.add(
          (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

      this.allPoints.add(
          (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
      this.allPoints.add(
          (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
    }

    // Print the first and second point of intersection of this discontinuity with each element.

    System.out.println("\nElements that contain the discontinuity " + label + ":");
    if (onlyOneElement) {

      if (firstPointInsideElem) {
        pIni = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
      } else {
        pIni = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
      }
      if (lastPointInsideElem) {
        pFin = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
      } else {
        pFin = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
      }
      System.out.println(elemDiscontinuity.get(0).getLabel() + ": 1stPoint: " + pIni.getX() + " " + pIni.getY()
          + ",  2ndPoint: " + pFin.getX() + " " + pFin.getY());

      System.out.println("\nThe points of discontinuity, in order:");
      System.out.println(firstPoint.getX() + " " + firstPoint.getY());
      System.out.println(lastPoint.getX() + " " + lastPoint.getY());

    } else {

      // first element
      if (firstPointInsideElem) {

        pIni = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
      } else {
        pIni = (IPoint3d) elemDiscontinuity.get(0)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
      }
      pFin = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(0).getLabel() + " (1st elem. of discont.): 1stPoint: " + pIni.getX()
          + " " + pIni.getY() + ",  2ndPoint: " + pFin.getX() + " " + pFin.getY());

      for (int i = 2; i < elemDiscontinuity.size(); i++) {
        pIni = (IPoint3d) elemDiscontinuity.get(i)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
        pFin = (IPoint3d) elemDiscontinuity.get(i)
            .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
        System.out.println(elemDiscontinuity.get(i).getLabel() + ": 1stPoint: " + pIni.getX() + " " + pIni.getY()
            + ",  2ndPoint: " + pFin.getX() + " " + pFin.getY());
      }
      pIni = (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(1).getLabel() + " (Last elem. of discont.): 1stPoint: " + pIni.getX()
          + " " + pIni.getY() + ",  2ndPoint: " + pFin.getX() + " " + pFin.getY());

      System.out.println("\nThe points of discontinuity, in order:");
      IPoint3d currentPoint = firstPoint;
      boolean isLastPoint = false;
      int counter = 0;// this.allFirstPoints.size() - 1;
      System.out.println(currentPoint.getX() + " " + currentPoint.getY());
      do {
        if (!this.allLastPoints.get(counter).isTheSame(currentPoint)) {
          currentPoint = this.allLastPoints.get(counter);
          System.out.println(currentPoint.getX() + " " + currentPoint.getY());
          if (currentPoint.isTheSame((IPoint3d) elemDiscontinuity.get(1)
              .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT))) {
            System.out.println(this.lastPoint.getX() + " " + this.lastPoint.getY());
            isLastPoint = true;
          }
        }
        counter++;
      } while (!isLastPoint);
      // end of "Print the first and..."
    }

    // Sets the nodes that will be enriched by Heaviside function.

    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;

    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      // The single element.
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      if (isFirstPointOnOuterContourEdge) {
        // check that the element edge that contains one of the discontinuity point is align on the
        // problem boundary.
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          // last point on the element edge
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(
                firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(
                  firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
            }
            break;
          }
        }
      }

    } else {

      // Start of "more than one element dealing with discontinuity"

      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      lastElementEdges = elemDiscontinuity.get(1).getShape().getLines(elemDiscontinuity.get(1).getIncidence());

      // The first element.
      if (isFirstPointOnOuterContourEdge) {

        // Check that the element edge that contains one of the discontinuity point is align on the
        // problem boundary.
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);

          // last point on the element edge
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(
                firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(
                  firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
        }
      } else {
        if (!firstPointInsideElem) {
          for (int i = 0; i < firstElementEdges.size(); i++) {
            pIni = firstElementEdges.get(i).getNodes().get(0);
            pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
            if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
              if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(0).getNode())) {
                nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(0).getNode());
              }
              if (!nodesToBeEnrichedByHeaviside.contains(
                  firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
                nodesToBeEnrichedByHeaviside.add(
                    firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
              }
            }
          }
        }
      } // end of "The first element."

      // The last element.

      if (!lastPointInsideElem) {
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(
                lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside
                  .add(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
        }
      } else {

        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(
                lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside
                  .add(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
        }
      } // End of "The last element."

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
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni,
                pFin);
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
      // End of "more than one element dealing with discontinuity"
    }

    if (!onlyOneElement) {

      // First element nodes

      ArrayList<Node> firstElemNodes = new ArrayList<Node>();
      for (int k = 0; k < firstElement.getIncidence().size(); k++) {
        firstElemNodes.add(firstElement.getIncidence().get(k).getNode());
      }

      // Last element nodes

      ArrayList<Node> lastElemNodes = new ArrayList<Node>();
      for (int k = 0; k < lastElement.getIncidence().size(); k++) {
        lastElemNodes.add(lastElement.getIncidence().get(k).getNode());
      }

      for (int i = 2; i < elemDiscontinuity.size(); i++) {
        for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
          if (!nodesToBeEnrichedByHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
            nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          }
        }
      }
    }
    this.enrichedNodesByHeaviside.addAll(nodesToBeEnrichedByHeaviside);

    // Enriching the nodes with Heaviside enrichment.

    this.enrichingNodes(nodesToBeEnrichedByHeaviside);
  }

  /**
   * Updates the representation of this discontinuity due to the propagation. NOTE: Considers only
   * the propagation of the last point (single crack tip).
   * 
   * @author Mohammad Malekan and Leandro Lopes - modified by Gabriela Fonseca.
   * 
   * @throws Exception exception
   */
  public void update() throws Exception {

    // # BEGIN LOCAL VARIABLES #

    ArrayList<ElementLine> currentElementEdges;

    IPoint3d pIni;

    IPoint3d pFin;

    ElementLine edgeDiscontinuityTip;

    Element currentLastPointElem;

    boolean propagation;

    boolean propagationLastPoint = false;

    IPoint3d intersection;

    IPoint3d secondElementPoint;

    boolean lastPointInsideElem = false;

    boolean crackTipsOnOuterBoundEdge = false;

    // # END LOCAL VARIABLES #

    if (this.lastPointPropagateStatus) {
      crackTipsOnOuterBoundEdge = true;
    }

    propagation = true;

    while (propagation && !crackTipsOnOuterBoundEdge) {

      // Looking for currentLastPointElem
      currentLastPointElem = null;

      // definir o currentLastPointElem (a partir da posição da ponta, sem propagar ainda).
      if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, lastElement.getVertices())) {
        currentLastPointElem = lastElement; // E101
        if (ComputationalGeometry.isPointInPolygon(lastPoint, firstElement.getVertices())) {
          lastPointInsideElem = true;
        }
      } else {
        for (int i = 0; i < elements.size(); i++) {
          if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, elements.get(i).getVertices())) {
            currentLastPointElem = elements.get(i);
            if (ComputationalGeometry.isPointInPolygon(lastPoint, currentLastPointElem.getVertices())) {
              lastPointInsideElem = true;
            }
            break;
          }
        }
      }

      if (currentLastPointElem == null) {
        propagation = false;
      }
      stepCounter++;

      // Update last point.
      // check if the last point can propagate, if so propagate by crackIncrement value
      ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(lastPoint, this.getLastTheta0(), 2);
      if (!this.lastPointPropagateStatus) {
        if (lastPointCrackData.get(0) == 1) { // quer dizer que last point pode propagar
          // irá definir um novo last element p/ o novo last point
          Element lastCurrentLastPointElem = null;
          propagationLastPoint = true;
          // do elemento e101:
          currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());

          // Novo last point, dado o deltaA e o teta calculado
          secondElementPoint = new IPoint3d(
              lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
              lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);

          this.totalCrackLengthLast += this.crackIncrement;
          System.out.println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");

          // if current element is LastElemOnOuterBoundary, so we have to stop the crack last point
          // near to outer boundary of the problem
          if (this.isLastElemOnOuterBoundary) {
            double distance = ComputationalGeometry.PointToLineDistance(
                this.LastElemOnOuterBoundEdges.getNodes().get(0),
                this.LastElemOnOuterBoundEdges.getNodes().get(this.LastElemOnOuterBoundEdges.getNodes().size() - 1),
                secondElementPoint); // distância do lastPoint até a aresta do elemento

            // Se a distancia disponível for menor que deltaA, não poderá ocorrer mais um passo.
            if (distance <= this.crackIncrement) {
              propagationLastPoint = false;
              this.lastPointPropagateStatus = true;
              if (distance <= (this.crackIncrement / 5)) {
                secondElementPoint = new IPoint3d(
                    lastPoint.getX() + 0.8 * this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
                    lastPoint.getY() + 0.8 * this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);
              }
            }
          }
          // end of "if current element is LastElemOnOuterBoundary..."
          lastPointInsideElem = false;

          // ----POSSIBILIDADE 1----------------------------------------

          // Se o lastPoint caiu dentro de do mesmo e101. Caso contrário, pula p/ 971.
          if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
            if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
              // ----POSSIBILIDADE 1a ----------------------------------------
              lastPointInsideElem = true; // last point dentro do Elemento e101
            } else {

              // ----POSSIBILIDADE 1b ou 1d ----------------------------------------
              // O elemento é completamente cortado pela descontinuidade (split)
              currentLastPointElem.setSplit(true);
              ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
            }
            currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                secondElementPoint); // secondPoint = 8,9.75
            // firstPoint (do novo segmento de trinca) agora está no interior de e101 = 7.75, 9.75
            // (o lastPoint antes da propagação).
            currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL,
                lastPoint);

            // Coloco 8, 9.75 em allPoints
            this.allLastPoints.add(
                (IPoint3d) currentLastPointElem.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
            // Coloco 7.75, 9.75 em allPoints
            this.allPoints.add((IPoint3d) currentLastPointElem
                .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));

            // Coloco 8, 9.75 em allPoints (de novo?)
            this.allPoints.add(
                (IPoint3d) currentLastPointElem.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

          } else { // lastPoint não está mais dentro de E101.

            // ----POSSIBILIDADE 2----------------------------------------
            // Percorro a lista de elementos p/ saber onde o lastPoint caiu.
            // Se der falso, aqui p/ o elemento i da lista, vou para
            for (int i = 0; i < elements.size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, elements.get(i).getVertices())) {
                // aqui o last point está dentro do elemento i - E98

                // ----POSSIBILIDADE 2a----------------------------------------
                if (ComputationalGeometry.isPointInPolygon(secondElementPoint, elements.get(i).getVertices())) {
                  lastPointInsideElem = true; // last point dentro do elemento e98.
                  // e101: o currentLastPointElem anterior
                  lastCurrentLastPointElem = currentLastPointElem;
                  lastCurrentLastPointElem.setSplit(true);
                  ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                  elemDiscontinuity.add(elements.get(i));
                  currentLastPointElem = elements.get(i); // novo currentLastPointElem: e98
                  currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                      secondElementPoint); // second point = 7,37;9,77.

                  // finding currentLastPointElem first point, i.e. the point on its boundary
                  // edges de e98:
                  currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                  for (int j = 0; j < currentElementEdges.size(); j++) {
                    pIni = currentElementEdges.get(j).getNodes().get(0);
                    pFin = currentElementEdges.get(j).getNodes().get(currentElementEdges.get(j).getNodes().size() - 1);
                    // se lastpoint está na mesma linha de alguma aresta de e98.
                    if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                      currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                          lastPoint);// aí o primeiro ponto seria o 7,75.
                      lastCurrentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          lastPoint); // e o segundo ponto o 7,37.
                      break;
                    } else {
                      intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                      // interseção da linha de 73,7 com a aresta de e98 - vai dar um ponto sobre a
                      // aresta direita de e98
                      if (intersection != null) {
                        currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            intersection); // a interseção será o firstPoint de e98.
                        lastCurrentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            intersection); // a interseção será o second point de e101.
                        break; // paro de percorrer as arestas de e98.
                        // }
                      }
                    }
                  } // end of "finding currentLastPointElem first point..."

                  this.lastElement = currentLastPointElem; // lastElement = e98
                  // adding first & last point to the arrays of points
                  // coloco a interseção (laste de e101) na lista de last points
                  this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                      .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                  this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                      .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                  this.allLastPoints.add(
                      (IPoint3d) lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                  this.allPoints.add(
                      (IPoint3d) lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
                  this.allPoints.add(
                      (IPoint3d) lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                  // end of "adding first & last point..."

                  break; // paro de percorrer a lista de elementos.

                  // end of "if last point is inside of the element"

                  // ----POSSIBILIDADES 2b, c ou d----------------------------------------

                } else { // se o 7,37 não estivesse dentro de e98 - estaria sobre uma aresta.
                  // if last point is on the boundary of the element
                  boolean stop = false;
                  for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
                    pIni = elements.get(i).getVertices().get(j);
                    if ((j + 1) != elements.get(i).getVertices().size()) {
                      pFin = elements.get(i).getVertices().get(j + 1);
                    } else {
                      pFin = elements.get(i).getVertices().get(0);
                    }

                    // secondElementPoint sobre aresta paralela à trinca
                    // ----POSSIBILIDADE 2c ou 2d----------------------------------------
                    if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                      // lastCurrentLastPointElem = e101 (o current anterior)
                      lastCurrentLastPointElem = currentLastPointElem;
                      lastCurrentLastPointElem.setSplit(true);
                      ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                      // adiciono e98 na lista de elementos que interagem com a trinca
                      elemDiscontinuity.add(elements.get(i));
                      currentLastPointElem = elements.get(i); // currentLastPointElem = e98
                      currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          secondElementPoint); // secondPoint = 7,37
                      currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                          lastPoint); // firstPoint seria o lastPoint (segundo segmento de trinca)
                      lastCurrentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          lastPoint);

                      this.lastElement = currentLastPointElem;
                      // adding first & last point to the arrays of points
                      this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                      this.allLastPoints.add((IPoint3d) lastElement
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                      this.allPoints.add(
                          (IPoint3d) lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      this.allPoints.add((IPoint3d) lastElement
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      // end of "adding first & last point..."

                      stop = true;
                      break;

                      // ----POSSIBILIDADE 2b----------------------------------------
                      // secondElementPoint sobre aresta perpendicular à ponta da trinca
                    } else if (ComputationalGeometry.intersects(secondElementPoint, lastPoint, pIni, pFin)) {
                      lastCurrentLastPointElem = currentLastPointElem;
                      lastCurrentLastPointElem.setSplit(true);
                      ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                      elemDiscontinuity.add(elements.get(i));
                      currentLastPointElem = elements.get(i);
                      currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          secondElementPoint);

                      // finding currentLastPointElem first point, i.e. the point on its boundary
                      currentElementEdges = currentLastPointElem.getShape()
                          .getLines(currentLastPointElem.getIncidence());
                      for (int l = 0; l < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(l).getNodes().get(0);
                        pFin = currentElementEdges.get(l).getNodes()
                            .get(currentElementEdges.get(l).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                        if (intersection != null) {

                          currentLastPointElem.setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              intersection);
                          lastCurrentLastPointElem
                              .setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;

                        }
                      } // end of "finding currentLastPointElem first point..."
                      this.lastElement = currentLastPointElem;
                      // adding first & last point to the arrays of points
                      this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                      this.allLastPoints.add((IPoint3d) lastElement
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));

                      this.allPoints.add(
                          (IPoint3d) lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      this.allPoints.add((IPoint3d) lastElement
                          .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      // end of "adding first & last point..."

                      stop = true;
                      break;
                    }
                  }
                  if (stop) {
                    break;
                  }
                } // end of "if last point is on the boundary of the element"

                // PONTA NÃO ESTÁ NO ELEMENTO i DA LISTA - ANALISAR SE A TRINCA ATRAVESSOU ESSE
                // ELEMENTO

              } else {
                ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape()
                    .getLines(elements.get(i).getIncidence()); // edges do elemento i
                if (elemDiscontinuity.contains(elements.get(i))) {
                  for (int j = 0; j < currentElemEdges.size(); j++) {
                    pIni = currentElemEdges.get(j).getNodes().get(0);
                    pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                    intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                    if (intersection != null) {
                      elements.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          intersection);
                      elements.get(i).setSplit(true);
                      ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                      break;
                    }
                  }
                } else {
                  boolean mustAdd = false;
                  IPoint3d firstPoint = null;
                  IPoint3d secondPoint = null;
                  for (int j = 0; j < currentElemEdges.size(); j++) {
                    pIni = currentElemEdges.get(j).getNodes().get(0);
                    pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                    intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                    if (intersection != null) {
                      mustAdd = true;
                      if (firstPoint == null) {
                        firstPoint = intersection;
                      } else {
                        secondPoint = intersection;
                      }
                    }
                  }
                  if (firstPoint != null && secondPoint != null) {

                    if (firstPoint.distance(secondElementPoint) >= secondPoint.distance(secondElementPoint)) {
                      elements.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                      elements.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          secondPoint);
                    } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                      elements.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT,
                          firstPoint);
                      elements.get(i).setElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT,
                          secondPoint);
                    }
                  }
                  if (mustAdd) {
                    // adiciono o elemento cortado em elemDiscontinuity
                    elemDiscontinuity.add(elements.get(i));
                    elements.get(i).setSplit(true); // elemento completamente cortado pela trinca.
                    ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                  }
                }
              }
            }

            // Aqui já defini o lastElement e todos os pontos.

            // DEFINIDO lastElement, VERIFICAR SE É UM ELEMENTO DE BORDA. SE FOR, NO PRÓXIMO PASSO
            // SERÁ AVALIADA A DISTÂNCIA ATÉ A BORDA versus O INCREMENTO DE TRINCA.

            IPoint3d pointOnEdge = null;
            edgeDiscontinuityTip = new ElementLine();
            boolean isOuterContourEdge = true;
            // edges de e98
            currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
            for (int l = 0; l < currentElementEdges.size(); l++) {
              pIni = currentElementEdges.get(l).getNodes().get(0);
              pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
              pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint,
                  (IPoint3d) this.lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT),
                  pIni, pFin);
              if (pointOnEdge != null
                  && !pointOnEdge.isTheSame(
                      (IPoint3d) this.lastElement.getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT))
                  && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge, this.lastElement.getVertices())) {
                if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
                  edgeDiscontinuityTip = currentElementEdges.get(l);
                  break;
                }
              }
            }
            pIni = edgeDiscontinuityTip.getNodes().get(0);
            pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
            int cont = 0;
            for (int l = 0; l < elements.size(); l++) {
              if (elements.get(l).getIncidence().contains(pIni) && elements.get(l).getIncidence().contains(pFin)) {
                cont++;
                if (cont == 2) {
                  isOuterContourEdge = false;
                  break;
                }
              }
            }

            if (isOuterContourEdge) {
              this.isLastElemOnOuterBoundary = true;
              this.LastElemOnOuterBoundEdges = edgeDiscontinuityTip;
            }
            // end of "identifying if this last element..."
          }
          this.lastPoint = secondElementPoint;

          // nodes to be enriched by Heaviside function.
          ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

          // ----------------- DEFINIR OS NÓS ENRIQUECIDOS -------------------------

          // se o lastElement não for completamente cortado pela trinca - ponta dentro dele.

          // -------------------------------POSSIBILIDADE 1a----------------
          if (!this.lastElement.isSplit()) {
            // Não faço nada - trinca parou dentro do elemento.

            // -------------------------------POSSIBILIDADE 1b, c ou d----------------

          } else { // a última ponta da trinca parou sobre alguma aresta do lastElement

            ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
            currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
            for (int l = 0; l < currentElementEdges.size(); l++) {
              pIni = currentElementEdges.get(l).getNodes().get(0);
              pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);

              // -------------------------------POSSIBILIDADE 1c ou d----------------
              if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                // se last point está sobre uma dada aresta, os nós dessa aresta não terão
                // enriquecimento
                nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                    .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                break;
              }
            }
            for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
              if (!nodesNotToBeEnriched.contains(this.lastElement.getIncidence().get(i).getNode())) {

                // se o nó de lastElement não está em heaviside, enriqueço com heaviside.
                nodesToBeEnrichedByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
                enrichedNodesByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
              }
            }
          }

          if (lastCurrentLastPointElem != null) { // aqui é o e101
            for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
              // se e101 é cortado completamente e o nó da incidencia não está enriquecido ainda
              if (lastCurrentLastPointElem.isSplit()
                  && !enrichedNodesByHeaviside.contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {

                // avalia distânicia da trinca até os elementos. Critério de Dow..?
                if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(),
                    (IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT),
                    (IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                  nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                }
              }
            }
          }
          // DEMAIS ELEMENTOS QUE INTERAGEM COM A TRINCA----------------
          for (int j = 0; j < elemDiscontinuity.size(); j++) {
            for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
              if (elemDiscontinuity.get(j).isSplit()
                  && !enrichedNodesByHeaviside.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(),
                    (IPoint3d) elemDiscontinuity.get(j)
                        .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_FIRST_POINT),
                    (IPoint3d) elemDiscontinuity.get(j)
                        .getElementValues(label + "-" + LefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                  nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                }
              }
            }
          }
          // Enriching the nodes with Heaviside enrichment.

          this.enrichingNodes(nodesToBeEnrichedByHeaviside);

          propagationLastPoint = false;

        } else {
          // else de (lastPointCrackData.get(0) == 1)
          propagationLastPoint = false;
        }
        // end of "Update last point."
      }

      if (!propagationLastPoint) {
        propagation = false;
      }
    }
  }

  /**
   * Enriching the nodes to represent this discontinuity through GFEM.
   * 
   * @author Mohammad Malekan and Leandro Lopes - modified by Gabriela Fonseca
   * 
   * @param nodesToBeEnrichedByHeavisied The nodes to be enriched with Heaviside function.
   */
  @SuppressWarnings("unchecked")
  public void enrichingNodes(ArrayList<Node> nodesToBeEnrichedByHeavisied) {

    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();

    for (int i = 0; i < nodesToBeEnrichedByHeavisied.size(); i++) {

      // Assigns Heaviside enrichment.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedByHeavisied.get(i)
            .getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (int j = 0; j < previousEnrichment.size(); j++) {
          if (!EnrichmentType.getNameOfInstance(previousEnrichment.get(j)).equals("DiscontinuousEnrichment")) {
            newEnrichment.add(previousEnrichment.get(j));
          }
        }
        newEnrichment.add(enrichmentDiscontinuous);
        nodesToBeEnrichedByHeavisied.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentDiscontinuous);
        nodesToBeEnrichedByHeavisied.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Heaviside enrichment.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue(label + "-discEnr-" + dofLabels.get(j));
        }
      } else {

        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(label + "-discEnr-" + dofLabels.get(j));
        }
        nodesToBeEnrichedByHeavisied.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to Heaviside enrichment.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((BooleanPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(
              ((BooleanPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.RESTRAINTS))
                  .getBooleanPointValue(j));
        }
      }

      // Includes pre state variable relating to Heaviside enrichment, if the node requires this
      // information.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes state variable relating to Heaviside enrichment, if the node requires this
      // information.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Heaviside enrichment, if the node requires this
      // information.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Heaviside enrichment, if the node requires this
      // information.

      if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Heaviside enrichment, if the node requires this
      // information.

      for (int j = 0; j < localModel.getLoadingList().size(); j++) {
        if (localModel.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByHeavisied.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            localModel.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByHeavisied.get(i)).addPointValue(0.0);
          }
        }
      }
      // end of loop over nodes of Heaviside enrichment
    }

    // Print the enriched nodes due to this discontinuity.

    if (enrichedNodesByHeaviside.size() > 0) {
      System.out.println("\nHeavisied enriched nodes due to the discontinuity " + label + ":");
      for (int i = 0; i < enrichedNodesByHeaviside.size(); i++) {
        System.out.println(enrichedNodesByHeaviside.get(i).getLabel());
      }
    }

  }

  /**
   * A method to calculate the SIFs and return the status of crack propagation and its required
   * parameters.
   * 
   * @param point point to be evaluated.
   * @param theta0 initial theta.
   * @return Crack propagations status and propagation Theta.
   * @throws Exception exception
   */
  public ArrayList<Double> getCrackPropagationStatus(IPoint3d point, double theta0, int firstOrLastPoint)
      throws Exception {

    // # BEGIN LOCAL VARIABLES #

    ArrayList<Double> crackPropagationData = new ArrayList<Double>();

    double canPropagate = 0;

    double theta = 0;

    StressIntensityFactors interacIntegral;

    StressMethod stressMeth;

    double kI = 0;

    double kII = 0;

    double kIII = 0;

    double kC = this.globalModel.getMaterialsList().get(0).getMaterialValues("FRACTURE_TOUGHNESS");

    // The change in direction angle is limited to the following variable.
    double deltaThetaLimit = Math.toRadians(15);

    String pointName = "";

    // # END LOCAL VARIABLES #

    if (firstOrLastPoint == 2) {
      pointName = "First Last CrackTip Point Point";
    }

    // If only mode I or II or III:

    if (this.fractureModes == 1 || this.fractureModes == 2 || this.fractureModes == 3) {

      int[] fracModes = { this.fractureModes };
      interacIntegral = new StressIntensityFactors(point, theta0, this.integralRadiusMultiplier, fracModes, globalModel);

      kI = interacIntegral.getInteractionIntegral_new().get(this.fractureModes - 1);

      System.out.println("mode_" + Integer.toString(this.fractureModes) + " SIF of the \"" + pointName + "\" is " + kI);

      if (Math.abs(kI) >= kC) {
        canPropagate = 1;
      }

      if (this.fractureModes == 1) {

        // having the same theta for the mode_I
        // Se for apenas modo II ou apenas modo III - vai sair com theta = 0. Certo?
        theta = theta0;
      }
      crackPropagationData.add(canPropagate);
      crackPropagationData.add(theta);

    } else if (this.fractureModes == 4) {
      int[] fracModes = { 1, 2 };

      interacIntegral = new StressIntensityFactors(point, theta0, this.integralRadiusMultiplier, fracModes, globalModel);
      kI = interacIntegral.getInteractionIntegral_new().get(0);
      kII = interacIntegral.getInteractionIntegral_new().get(1);
      System.out.println("modeI SIF of the " + pointName + " is " + kI);
      System.out.println("modeII SIF of the " + pointName + " is " + kII);

      if ((Math.pow(kI, 2) + Math.pow(kII, 2)) >= Math.pow(kC, 2)) {
        canPropagate = 1;
        double ratio = kII / kI;
        double A = -2.0 * (ratio);
        double B = 0;

        B = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

        theta = 2.0 * Math.atan2(A, B);

        double ratio_1 = kI / kII;
        double B_1 = 0;
        if (kII > 0) {
          B_1 = 0.25 * (ratio_1 - Math.sqrt(ratio_1 * ratio_1 + 8));
        } else if (kII < 0) {
          B_1 = 0.25 * (ratio_1 + Math.sqrt(ratio_1 * ratio_1 + 8));
        }
        double theta_2 = 2.0 * Math.atan(B_1);

        if (firstOrLastPoint == 1) {
          theta = theta + this.firstTheta0;
          theta_2 = theta_2 + this.firstTheta0;
        } else if (firstOrLastPoint == 2) {
          theta = theta + this.lastTheta0;
          theta_2 = theta_2 + this.lastTheta0;
        }

        if (theta > (2 * Math.PI)) {
          double value = theta % (2 * Math.PI);
          theta = value * (2 * Math.PI);
          value = theta % (2 * Math.PI);
          theta = value * (2 * Math.PI);
        }
        if (theta_2 > (2 * Math.PI)) {
          double value = theta_2 % (2 * Math.PI);
          theta_2 = value * (2 * Math.PI);
          value = theta_2 % (2 * Math.PI);
          theta_2 = value * (2 * Math.PI);
        }

        // theta = theta_2;
        if (firstOrLastPoint == 1) {
          if (Math.abs(this.firstTheta0 - theta) > deltaThetaLimit) {
            if (this.firstTheta0 >= 0) {
              if (theta > this.firstTheta0) {
                theta = this.firstTheta0 + deltaThetaLimit;
              } else if (theta < this.firstTheta0) {
                theta = this.firstTheta0 - deltaThetaLimit;
              }
            } else {
              if (theta > this.firstTheta0) {
                theta = this.firstTheta0 + deltaThetaLimit;
              } else if (theta < this.firstTheta0) {
                theta = this.firstTheta0 - deltaThetaLimit;
              }
            }
          }
        } else if (firstOrLastPoint == 2) {
          if (Math.abs(this.lastTheta0 - theta) > deltaThetaLimit) {
            if (this.lastTheta0 >= 0) {
              if (theta > this.lastTheta0) {
                theta = this.lastTheta0 + deltaThetaLimit;
              } else if (theta < this.lastTheta0) {
                theta = this.lastTheta0 - deltaThetaLimit;
              }
            } else {
              if (theta > this.lastTheta0) {
                theta = this.lastTheta0 + deltaThetaLimit;
              } else if (theta < this.lastTheta0) {
                theta = this.lastTheta0 - deltaThetaLimit;
              }
            }
          }
        }

        System.out.println("Theta of the \"" + pointName + "\" is, interctInteg: " + Math.toDegrees(theta));
        System.out.println("Theta of the \"" + pointName + "\" is, interctInteg_new: " + Math.toDegrees(theta_2));

        crackPropagationData.add(canPropagate);
        crackPropagationData.add(theta);

      } else {
        crackPropagationData.add(canPropagate);
        theta = theta0;
      }

    }

    if (firstOrLastPoint == 2) {
      this.lastTheta0 = theta;

    }

    return crackPropagationData;
  }

  /**
   * Check if a node can be enriched by Heaviside or must neglected during enrichment process.
   * 
   * @author Mohammad Malekan
   * 
   * @param node The node to be checked.
   * @param pointA Point from the element.
   * @param pointB Point from the element.
   * @return boolean.
   */
  public boolean isEnrichableNode(Node node, IPoint3d pointA, IPoint3d pointB) {

    boolean isEnrichable = true;

    double tolerance = 1e-4;

    // find cloud of elements for current node
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.localModel.getElementsList().listIterator();

    while (elements.hasNext()) {

      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(node.getX(), node.getY()), element.getVertices())) {
        listOfElement.add(element);
      }
    }

    double oneSidePercentage = 0;
    double theOtherSidePercentage = 0;

    // follow this if crack line in inclined
    // if((pointB.getY() != pointA.getY()) && (pointB.getX() != pointA.getX())) {
    for (int i = 0; i < listOfElement.size(); i++) {
      int oneside = 0;
      int theOtherSide = 0;
      double area = this.getMyArea(listOfElement.get(i));
      // Loop over Element Gauss points
      ListIterator<Degeneration> gns = listOfElement.get(i).getDegenerations().listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        double[] natCoordsInCartesian = listOfElement.get(i).getCartesianPointCoords(naturalCoords).getVector();
        int natCoordsStatus = ComputationalGeometry.orientation(pointA, pointB, new IPoint3d(natCoordsInCartesian));
        if (natCoordsStatus == 1) {
          oneside += 1;
        } else if (natCoordsStatus == 2) {
          theOtherSide += 1;
        }
      }
      double eachGaussEffectiveArea = area / (listOfElement.get(i).getDegenerations().size());
      oneSidePercentage += oneside * eachGaussEffectiveArea;
      theOtherSidePercentage += theOtherSide * eachGaussEffectiveArea;
    }

    if (ComputationalGeometry.orientation(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 1) {
      theOtherSidePercentage = theOtherSidePercentage / (oneSidePercentage + theOtherSidePercentage);
      if (theOtherSidePercentage < tolerance) {
        isEnrichable = false;
      }
    } else if (ComputationalGeometry.orientation(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 2) {
      oneSidePercentage = oneSidePercentage / (oneSidePercentage + theOtherSidePercentage);
      if (oneSidePercentage < tolerance) {
        isEnrichable = false;
      }
    }
    // }

    return isEnrichable;
  }

  /**
   * Gets the area of the Element.
   * 
   * @author Mohammad Malekan
   * 
   * @return Returns the area of this Element.
   */
  public double getMyArea(Element e) {

    ArrayList<ElementLine> elemEdges = e.getShape().getLines(e.getIncidence());

    IMatrix coordsVertices = new IMatrix(elemEdges.size() + 1, 2);

    for (int i = 0; i < elemEdges.size(); i++) {
      coordsVertices.addElement(i, 0, elemEdges.get(i).getNodes().get(0).getX());
      coordsVertices.addElement(i, 1, elemEdges.get(i).getNodes().get(0).getY());
    }
    coordsVertices.addElement(elemEdges.size(), 0, elemEdges.get(0).getNodes().get(0).getX());
    coordsVertices.addElement(elemEdges.size(), 1, elemEdges.get(0).getNodes().get(0).getY());

    double principalDiagonal = 0.0;

    double secondaryDiagonal = 0.0;

    for (int i = 0; i < elemEdges.size(); i++) {
      principalDiagonal += coordsVertices.getElement(i, 0) * coordsVertices.getElement(i + 1, 1);
      secondaryDiagonal += coordsVertices.getElement(i, 1) * coordsVertices.getElement(i + 1, 0);
    }

    double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2;

    return area;
  }

  // # BEGIN GETTERS AND SETTERS #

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

  /**
   * Return allPoints, defining this discontinuity (first point up to the last point).
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * 
   * @return allPoints
   * 
   */
  public ArrayList<IPoint3d> getAllPoints() {

    ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();

    IPoint3d currentPoint = firstPoint;

    boolean isLastPoint = false;

    if (this.SingleOrDoubleCrackTip == 1) {
      int counter = 0;
      allPoints.add(currentPoint);
      do {
        if (!this.allLastPoints.get(counter).isTheSame(currentPoint)) {
          currentPoint = this.allLastPoints.get(counter);
          if (currentPoint.isTheSame(lastPoint)) {
            allPoints.add(currentPoint);
            isLastPoint = true;
          }
          if (!isLastPoint) {
            allPoints.add(currentPoint);
          }
        }
        counter++;
      } while (!isLastPoint);

    }
    return allPoints;
  }

  public DiscontinuousEnrichment getEnrichment() {
    return enrichmentDiscontinuous;
  }

  public void setEnrichment(DiscontinuousEnrichment enrichment) {
    this.enrichmentDiscontinuous = enrichment;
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

  public ArrayList<Node> getEnrichedNodesByHeaviside() {
    return enrichedNodesByHeaviside;
  }

  public void setEnrichedNodesByHeaviside(ArrayList<Node> enrichedNodesHeaviside) {
    this.enrichedNodesByHeaviside = enrichedNodesHeaviside;
  }

  public StressMethod getStressMethod() {
    return stressMethod;
  }

  public void setStressMethod(StressMethod stressMethod) {
    this.stressMethod = stressMethod;
  }

  public StressIntensityFactors getInteracIntegral() {
    return interacIntegral;
  }

  public void setInteracIntegral(StressIntensityFactors interacIntegral) {
    this.interacIntegral = interacIntegral;
  }

  public double getFirstQ() {
    return this.firstQ;
  }

  public void setFirstQ(double q) {
    this.firstQ = q;
  }

  public double getFirstTheta0() {
    return this.firstTheta0;
  }

  public void setFirstTheta0(double theta0) {
    this.firstTheta0 = theta0;
  }

  public double getFirstLambda() {
    return this.firstLambda;
  }

  public void setFirstLambda(double lambda) {
    this.firstLambda = lambda;
  }

  public double getLastQ() {
    return this.lastQ;
  }

  public void setLastQ(double q) {
    this.lastQ = q;
  }

  public double getLastTheta0() {
    return this.lastTheta0;
  }

  public void setLastTheta0(double theta0) {
    this.lastTheta0 = theta0;
  }

  public double getLastLambda() {
    return this.lastLambda;
  }

  public void setLastLambda(double lambda) {
    this.lastLambda = lambda;
  }

  public int getFractureMode() {
    return this.fractureModes;
  }

  public void setFractureMode(int fracMode) {
    this.fractureModes = fracMode;
  }

  public double getIntegralRadiusMultiplier() {
    return integralRadiusMultiplier;
  }

  public void setIntegralRadiusMultiplier(double integralRadiusMultiplier) {
    this.integralRadiusMultiplier = integralRadiusMultiplier;
  }

  public int getSingleOrDoubleCrackTip() {
    return this.SingleOrDoubleCrackTip;
  }

  public void setSingleOrDoubleCrackTip(int singleOrDoubleCrackTip) {
    this.SingleOrDoubleCrackTip = singleOrDoubleCrackTip;
  }

  public double getCrackIncrement() {
    return crackIncrement;
  }

  public void setCrackIncrement(double crackIncrement) {
    this.crackIncrement = crackIncrement;
  }

  // # END GETTERS AND SETTERS #

} // end class