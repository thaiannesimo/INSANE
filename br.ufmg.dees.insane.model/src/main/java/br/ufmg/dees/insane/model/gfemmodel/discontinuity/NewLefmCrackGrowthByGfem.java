package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.NewStressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode1;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentMode2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableGlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a crack propagation procedure by GFEM. It is written
 * according to NewLefmCrackGrowthByGfem class and works only for
 * two-dimensional models (Plane Stress and Plane Strain).
 * <p>
 * The propagation status is defined according to Linear Elastic Fracture
 * Mechanics concepts (Stress Intensity Factors x Fracture Toughness).
 * 
 * @author Gabriela Fonseca, Mohammad Malekan, Leandro Lopes, Felicio Barros
 */
public class NewLefmCrackGrowthByGfem {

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

  /** The discontinuous enrichment. */
  private DiscontinuousEnrichment enrichmentDiscontinuous = new DiscontinuousEnrichment();

  /** The crack enrichments for last crack tip point. */
  private CrackEnrichmentMode1 enrichmentCrack1LastPoint = new CrackEnrichmentMode1();
  private CrackEnrichmentMode2 enrichmentCrack2LastPoint = new CrackEnrichmentMode2();

  /** The crack enrichments for first crack tip point. */
  private CrackEnrichmentMode1 enrichmentCrack1FirstPoint = new CrackEnrichmentMode1();
  private CrackEnrichmentMode2 enrichmentCrack2FirstPoint = new CrackEnrichmentMode2();

  // Karla doutorado

  public static final String ELM_KINK_POINT = "ELM_KINK_POINT";

  // Karla doutorado

  /**
   * List of nodes to be enriched with Heaviside enrichment function.
   */
  private ArrayList<Node> enrichedNodesByHeaviside = new ArrayList<Node>();

  /**
   * List of nodes to be enriched with crack enrichment functions - first crack
   * tip.
   */
  private ArrayList<Node> enrichedNodesByCrackEnrFirstPoint = new ArrayList<Node>();

  /**
   * List of nodes to be enriched with crack enrichment functions - last crack
   * tip.
   */
  private ArrayList<Node> enrichedNodesByCrackEnrLastPoint = new ArrayList<Node>();

  /** The Model. */
  private Model model;

  private Model globalModel;

  /** Model's Elements list. */
  private ArrayList<Element> elements;

  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();

  /* The keys */
  /** The first point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";
  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";
  /** The first internal point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT_INTERNAL = "ELM_FIRST_POINT_INTERNAL_";
  /** The second internal point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT_INTERNAL = "ELM_SECOND_POINT_INTERNAL_";

  /** Some useful booleans. */
  private boolean isFirstElemOnOuterBoundary = false;
  ElementLine FirstElemOnOuterBoundEdges;
  private boolean firstPointPropagateStatus = false;
  private boolean isLastElemOnOuterBoundary = false;
  ElementLine LastElemOnOuterBoundEdges;
  private boolean lastPointPropagateStatus = false;

  /** Arrays containing all first points/ last points. */
  private ArrayList<IPoint3d> allFirstPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> allLastPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();

  /** Required parameters for CrackEnrichment classes. */
  private double firstTheta0;
  private double lastTheta0;

  /**
   * Defines the fracture mode(s): 1 = mode I; 2 = mode II; 3 = mode III; 4 =
   * modes I & II; 5 = modes I & III; 6 = mode II & III.
   */
  private int fractureMode;

  /** For SIF calculation. */
  private NewStressIntensityFactors interacIntegral;

  /** Interaction Integral radius multiplier. */
  private double integralRadiusMultiplier;

  /** 1 for single crackTip 2 for double crackTips. */
  private int SingleOrDoubleCrackTip;

  /** Crack Increment for propagation. */
  private double crackIncrement;

  /**
   * "Global" if the propagation status is evaluated in the global model; "Local"
   * for the local model. "Local" works also for for GFEM simulation.
   */
  private String evaluationModel = "Global";

  /** True if the simulation is performed with an adaptive local model. */
  private boolean isAdaptiveLocalModel = false;

  /** true is this is the last crack segment added to the local model. */
  private boolean isLastCrack = false;

  /** The next point after propagation of the last point of this crack. */
  private IPoint3d nextLastPoint;

  /** The next angle after propagation of the last point of this crack. */
  private double nextLastTheta;

  /** The next point after propagation of the first point of this crack. */
  private IPoint3d nextFirstPoint;

  /** The next angle after propagation of the first point of this crack. */
  private double nextFirstTheta;

  /** True if this crack corresponds to the initial notch of the analysis. */
  private boolean isInitialNotch;

  /** True if the propagation starts with a double crack tip. */
  private boolean doubleCrackTipAnalysis = false;

  /** The discontinuous enrichment. */
  private StableEnrichmentType stableEnrichmentDiscontinuous;

  /** The crack enrichments for last crack tip point. */
  private StableEnrichmentType stableEnrichmentCrack1LastPoint;
  private StableEnrichmentType stableEnrichmentCrack2LastPoint;

  /** The crack enrichments for first crack tip point. */
  private StableEnrichmentType stableEnrichmentCrack1FirstPoint;
  private StableEnrichmentType stableEnrichmentCrack2FirstPoint;

  /**
   * True if the enrichment functions are the stable versions of Heaviside and
   * Crack Enrichment functions.
   */
  private boolean stableEnrichmentStrategy = false;

  /** Lists containing the SIFs - to be calculated later. */
  ArrayList<Double> sifsFirstCrackTip = new ArrayList<Double>();
  ArrayList<Double> sifsSecondCrackTip = new ArrayList<Double>();

  // Karla doutorado
  /** True to use the geometrical enrichment strategy around the crack tip. */
  private boolean geometricalEnrichment;
  // karla doutorado

  // ## END ATTRIBUTES #

  /**
   * The default constructor.
   */
  public NewLefmCrackGrowthByGfem() {

  }

  /**
   * The class constructor.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param firstPoint             The first point of the initial notch
   * @param lastPoint              The last point of the initial notch
   * @param label                  The label of this discontinuity
   * @param model                  The model of this discontinuity
   * @param firstTheta0            The angle of the first point of the initial
   *                               notch (for CrackEnrichment classes)
   * @param lastTheta0             The angle of the last point of the initial
   *                               notch (for CrackEnrichment classes)
   * @param fracModes              Integer representing the fracture mode(s) of
   *                               the analysis
   * @param integRadiusMult        Interaction Integral radius multiplier (see
   *                               StressIntensityFactors class)
   * @param singleOrDoubleCrackTip Integer to define one or two crack tips
   * @param crackInc               The crack increment for propagation
   */
  public NewLefmCrackGrowthByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model,
      double firstTheta0, double lastTheta0, int fracModes, double integRadiusMult, int singleOrDoubleCrackTip,
      double crackInc) {

    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = this.model.getElementsList();

    this.firstTheta0 = firstTheta0;
    this.lastTheta0 = lastTheta0;
    this.fractureMode = fracModes;
    this.integralRadiusMultiplier = integRadiusMult;
    this.SingleOrDoubleCrackTip = singleOrDoubleCrackTip;
    this.crackIncrement = crackInc;

    this.enrichmentDiscontinuous.setLabel(label + "-discEnr");
    this.enrichmentDiscontinuous.setDiscontinuity(this);
    this.enrichmentDiscontinuous.setModel(this.model);

    this.stableEnrichmentDiscontinuous = new StableEnrichmentType(this.enrichmentDiscontinuous);

    if (this.SingleOrDoubleCrackTip == 1) {

      // For the last point:
      this.enrichmentCrack1LastPoint.setLabel(label + "-crackEnrModeILastP");
      this.enrichmentCrack1LastPoint.setDiscontinuity(this, this.lastPoint, 0.3333333, 0.5, this.lastTheta0);

      this.enrichmentCrack2LastPoint.setLabel(label + "-crackEnrModeIILastP");
      this.enrichmentCrack2LastPoint.setDiscontinuity(this, this.lastPoint, -1.0, 0.5, this.lastTheta0);

      this.stableEnrichmentCrack1LastPoint = new StableEnrichmentType(this.enrichmentCrack1LastPoint);
      this.stableEnrichmentCrack2LastPoint = new StableEnrichmentType(this.enrichmentCrack2LastPoint);

    } else if (this.SingleOrDoubleCrackTip == 2) {

      // For the first point:
      this.enrichmentCrack1FirstPoint.setLabel(label + "-crackEnrModeIFirstP");
      this.enrichmentCrack1FirstPoint.setDiscontinuity(this, this.firstPoint, 0.3333333, 0.5, this.firstTheta0);

      this.enrichmentCrack2FirstPoint.setLabel(label + "-crackEnrModeIIFirstP");
      this.enrichmentCrack2FirstPoint.setDiscontinuity(this, this.firstPoint, -1.0, 0.5, this.firstTheta0);

      this.stableEnrichmentCrack1FirstPoint = new StableEnrichmentType(this.enrichmentCrack1FirstPoint);
      this.stableEnrichmentCrack2FirstPoint = new StableEnrichmentType(this.enrichmentCrack2FirstPoint);

      // For the last point:
      this.enrichmentCrack1LastPoint.setLabel(label + "-crackEnrModeILastP");
      this.enrichmentCrack1LastPoint.setDiscontinuity(this, this.lastPoint, 0.3333333, 0.5, this.lastTheta0);

      this.enrichmentCrack2LastPoint.setLabel(label + "-crackEnrModeIILastP");
      this.enrichmentCrack2LastPoint.setDiscontinuity(this, this.lastPoint, -1.0, 0.5, this.lastTheta0);

      this.stableEnrichmentCrack1LastPoint = new StableEnrichmentType(this.enrichmentCrack1LastPoint);
      this.stableEnrichmentCrack2LastPoint = new StableEnrichmentType(this.enrichmentCrack2LastPoint);

    }

    // Karla doutorado

    this.geometricalEnrichment = true;

    // Karla doutorado

  }

  // ## BEGIN CLASS METHODS #

  /**
   * This method builds a notch through the representation of a "linear"
   * Discontinuity by the nodal enrichment with discontinuous and crack
   * enrichments.
   * <p>
   * If the crack tip falls inside an element, all the nodes of this element are
   * enriched with Crack Enrichment functions only. This is the only difference
   * between this method and the one form "NewLefmCrackGrowthByGfem" class.
   * 
   * @author Leandro Lopes - modified by Gabriela Fonseca
   */

  public void buildNotch() {

    boolean onlyOneElement = false;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d extendedIntersection;
    boolean isFirstPointInsideElem = false;
    boolean isLastPointInsideElem = false;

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

    // Karla doutorado print

    /*
     * for (int i = 0; i < elemDiscontinuity.size(); i++) {
     * System.out.println("Element " + elemDiscontinuity.get(i).getLabel()); for
     * (int j = 0; j <
     * elemDiscontinuity.get(i).getParametricElm().getIncidence().size(); j++) {
     * System.out.println("Incidência: " + j); System.out.println("x: " +
     * elemDiscontinuity.get(i).getParametricElm().getIncidence().get(j).getX());
     * System.out.println("y: " +
     * elemDiscontinuity.get(i).getParametricElm().getIncidence().get(j).getY()); }
     * }
     */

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
      elemDiscontinuity.get(0).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      elemDiscontinuity.get(0).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
    } else {
      // The first element.
      elemDiscontinuity.get(0).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(0).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
              ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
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
          elemDiscontinuity.get(1).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
              ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        }
      }
      elemDiscontinuity.get(1).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);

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
                elemDiscontinuity.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    intersection.get(0));
                elemDiscontinuity.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                    intersection.get(1));
              } else {
                elemDiscontinuity.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    intersection.get(1));
                elemDiscontinuity.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                    intersection.get(0));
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
      pIni = (IPoint3d) elemDiscontinuity.get(i)
          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(i)
          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " "
          + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.
    ArrayList<Node> nodesNotEnrichedWithHeaviside = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      // The single element.
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());

      if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())
          && ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {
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
              extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni,
                  pFin);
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
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(firstPoint, lastPoint, pIni,
                pFin);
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
    if (this.isAdaptiveLocalModel) {
      if (isLastPointInsideElem && isLastCrack) {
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
    } else {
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

    }

    // First crack tip point
    if (this.isAdaptiveLocalModel) {
      if (isFirstPointInsideElem && this.SingleOrDoubleCrackTip == 2 && isInitialNotch) {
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
    } else {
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
    }

    for (Element element : this.elemDiscontinuity) {
      if (element.getIncidence().size() == 4) {
        int[] integrationOrder = { 8, 8, 0 };
        ((ParametricElement) element).setIntegrationOrder(integrationOrder);
      } else if (element.getIncidence().size() == 3) {
        int[] integrationOrder = { 7, 0, 0 };
        ((ParametricElement) element).setIntegrationOrder(integrationOrder);
      }

    }

    // Karla doutorado - Gabriela codigo

    // Geometrical enrichment strategy: Lins 2015

    if (this.isGeometricalEnrichment()) {

      // double radius = 0.2437;
      double radius = 0.2437;

      for (Node n : this.model.getNodesList()) {
        double xp = n.getX();
        double yp = n.getY();

        double rad = Math.sqrt(Math.pow((this.lastPoint.getX() - xp), 2) + Math.pow((this.lastPoint.getY() - yp), 2));

        if (rad <= radius) {
          if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(n)
              && !nodesToBeEnrichedWithHeaviside.contains(n)) {
            nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(n);
          }
        }

      }

      if (this.SingleOrDoubleCrackTip == 2) {

        for (Node n : this.model.getNodesList()) {
          double xp = n.getX();
          double yp = n.getY();

          double rad = Math
              .sqrt(Math.pow((this.firstPoint.getX() - xp), 2) + Math.pow((this.firstPoint.getY() - yp), 2));

          if (rad <= radius) {
            if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint.contains(n)
                && !nodesToBeEnrichedWithHeaviside.contains(n)) {
              nodesToBeEnrichedWithCrackEnrichmentFirstPoint.add(n);
            }
          }

        }
      }
    }

    // Karla doutorado

    // Enriching the nodes.
    this.enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedWithCrackEnrichmentFirstPoint,
        nodesToBeEnrichedWithCrackEnrichmentLastPoint);

    for (Element element : this.elemDiscontinuity) {
      ((GFemElement) element).getListOfCracks().add(this);

    }

    this.enrichedNodesByHeaviside = nodesToBeEnrichedWithHeaviside;
    this.enrichedNodesByCrackEnrFirstPoint = nodesToBeEnrichedWithCrackEnrichmentFirstPoint;
    this.enrichedNodesByCrackEnrLastPoint = nodesToBeEnrichedWithCrackEnrichmentLastPoint;

  }

  // Karla doutorado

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

  public void buildNotch2() {

    /*
     * for(int i =0; i<this.getGlobalModel().getElementsList().size();i++) {
     * if(this.getGlobalModel().getElementsList().get(i).getLabel().equals("E99" ))
     * { this.getGlobalModel().getElementsList().get(i).getElementValues(
     * GFemElement.LOCAL_ELEMENTS); } }
     */

    ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentFirstPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentLastPoint = new ArrayList<Node>();

    ArrayList<String> nodesToBeEnrichedHeaviside = new ArrayList<String>();
    ArrayList<String> nodesToBeEnrichedCrack = new ArrayList<String>();

    double scale = Math.pow(10, 5);

    double xLimitInf = Math.round((1.0 * 3 + 1.0 / 3) * scale) / scale;
    double xLimitSup = Math.round((1.0 * 3 + 1.0 / 3 * 2) * scale) / scale;
    double yLimitInf = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0) * scale) / scale;
    double yLimitSup = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2) * scale) / scale;

    for (int i = 0; i < ((GFemModel) model).getNodesList().size(); i++) {

      Node nodeAux = model.getNodesList().get(i);

      double xNodeAux = nodeAux.getPoint().getX();
      double yNodeAux = nodeAux.getPoint().getY();

      // if (ComputationalGeometry.isPointInOrOnPolygon(pointAux,
      // polygonVertices)) {
      if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup) {
        nodesToBeEnrichedCrack.add(nodeAux.getLabel());
      }

    }

    xLimitInf = 0;
    xLimitSup = Math.round((1.0 * 3 + 1.0 / 3 * 2) * scale) / scale;
    yLimitInf = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0) * scale) / scale;
    yLimitSup = Math.round((16.0 / 15.0 * 7.0 + 16.0 / 15.0 / 3.0 * 2) * scale) / scale;

    for (int i = 0; i < ((GFemModel) model).getNodesList().size(); i++) {

      Node nodeAux = model.getNodesList().get(i);

      double xNodeAux = nodeAux.getPoint().getX();
      double yNodeAux = nodeAux.getPoint().getY();

      if (xNodeAux >= xLimitInf && xNodeAux <= xLimitSup && yNodeAux >= yLimitInf && yNodeAux <= yLimitSup
          && !nodesToBeEnrichedCrack.contains(nodeAux.getLabel())) {
        nodesToBeEnrichedHeaviside.add(nodeAux.getLabel());
      }

    }

    System.out.println("Number of local Nodes Enriched with Heaviside: " + nodesToBeEnrichedHeaviside.size());
    System.out.println("Number of local Nodes Enriched with Crack: " + nodesToBeEnrichedCrack.size());

    for (int i = 0; i < model.getNumberOfNodes(); i++) {

      Node aux = model.getNodesList().get(i);

      int numberOfNodesenrichHeaviside = nodesToBeEnrichedHeaviside.size();
      for (int l = 0; l < numberOfNodesenrichHeaviside; l++) {

        if (nodesToBeEnrichedHeaviside.get(l).equals(aux.getLabel())) {
          nodesToBeEnrichedWithHeaviside.add(aux);

        }

      }

      int numberOfNodesenrichCrack = nodesToBeEnrichedCrack.size();
      for (int l = 0; l < numberOfNodesenrichCrack; l++) {

        if (nodesToBeEnrichedCrack.get(l).equals(aux.getLabel())) {

          nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(aux);

        }

      }
    }

    // Enriching the nodes.

    // elemDiscontinuity.get(0).setElementValues(label + "-" +
    // NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
    // elemDiscontinuity.get(0).setElementValues(label + "-" +
    // NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);

    this.enrichingNodes(nodesToBeEnrichedWithHeaviside, nodesToBeEnrichedWithCrackEnrichmentFirstPoint,
        nodesToBeEnrichedWithCrackEnrichmentLastPoint);

    for (Element element : this.elements) {
      element.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      element.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
      ((GFemElement) element).getListOfCracks().add(this);

    }

    this.enrichedNodesByHeaviside = nodesToBeEnrichedWithHeaviside;
    this.enrichedNodesByCrackEnrFirstPoint = nodesToBeEnrichedWithCrackEnrichmentFirstPoint;
    this.enrichedNodesByCrackEnrLastPoint = nodesToBeEnrichedWithCrackEnrichmentLastPoint;

  }

  // karla doutorado

  /**
   * This method updates the representation of the discontinuity due to the
   * propagation.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   */
  public void update() {

    if (this.isAdaptiveLocalModel) {

      // UPDATE FIRST POINT

      if (this.SingleOrDoubleCrackTip == 2) {

        // Check if the first point can propagate:
        ArrayList<Double> firstPointCrackData = new ArrayList<Double>();
        try {
          firstPointCrackData = this.getCrackPropagationStatus(firstPoint, this.firstTheta0, 1);
        } catch (Exception e) {
          e.printStackTrace();
        }

        // If the propagation occurs, propagate the first point by the
        // crackIncrement value:
        if (firstPointCrackData.get(0) == 1) {

          this.nextFirstPoint = new IPoint3d(
              firstPoint.getX() + this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
              firstPoint.getY() + this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);

          System.out
              .println("New firstPoint: (" + this.nextFirstPoint.getX() + ", " + this.nextFirstPoint.getY() + ")");

        }
      }

      // UPDATE LAST POINT

      // Check if the last point can propagate:
      ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(lastPoint, this.getLastTheta0(), 2);

      // If the propagation occurs, propagate the first point by the
      // crackIncrement value:
      if (lastPointCrackData.get(0) == 1) {

        this.nextLastPoint = new IPoint3d(lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
            lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);

        System.out.println("New secondPoint: (" + this.nextLastPoint.getX() + ", " + this.nextLastPoint.getY() + ")");

      }
    } else if (!this.isAdaptiveLocalModel) {

      ArrayList<ElementLine> currentElementEdges;
      IPoint3d pIni;
      IPoint3d pFin;
      ElementLine edgeDiscontinuityTip;
      Element currentFirstPointElem;
      Element currentLastPointElem;
      boolean propagation;
      boolean propagationFirstPoint = false;
      boolean propagationLastPoint = false;
      IPoint3d intersection;
      IPoint3d firstElementPoint;
      IPoint3d secondElementPoint;
      boolean firstPointInsideElem = false;
      boolean lastPointInsideElem = false;

      boolean crackTipsOnOuterBoundEdge = false;
      if (this.SingleOrDoubleCrackTip > 1) {
        if (this.lastPointPropagateStatus && this.firstPointPropagateStatus) {
          crackTipsOnOuterBoundEdge = true;
        }
      } else {
        if (this.lastPointPropagateStatus) {
          crackTipsOnOuterBoundEdge = true;
        }
      }

      propagation = true;
      while (propagation && !crackTipsOnOuterBoundEdge) {
        // Looking for currentFirstPointElem
        currentFirstPointElem = null;
        if (this.SingleOrDoubleCrackTip > 1) {
          if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, firstElement.getVertices())) {
            currentFirstPointElem = firstElement;
            if (ComputationalGeometry.isPointInPolygon(firstPoint, firstElement.getVertices())) {
              firstPointInsideElem = true;
            }
          } else {
            for (int i = 0; i < elements.size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
                currentFirstPointElem = elements.get(i);
                if (ComputationalGeometry.isPointInPolygon(firstPoint, currentFirstPointElem.getVertices())) {
                  firstPointInsideElem = true;
                }
                break;
              }
            }
          }
        }

        // Looking for currentLastPointElem
        currentLastPointElem = null;
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, lastElement.getVertices())) {
          currentLastPointElem = lastElement;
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

        if (currentFirstPointElem == null && currentLastPointElem == null) {
          propagation = false;
        }

        if (currentFirstPointElem != null) {

          // Update first point.

          // Check if the first point can propagate, if so propagate by
          // crackIncrement value

          ArrayList<Double> firstPointCrackData = this.getCrackPropagationStatus(firstPoint, this.firstTheta0, 1);
          if (!this.firstPointPropagateStatus) {
            if (firstPointCrackData.get(0) == 1) {
              Element lastCurrentFirstPointElem = null;
              propagationFirstPoint = true;
              currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
              // calculating new first point by having theta and delta
              firstElementPoint = new IPoint3d(
                  firstPoint.getX() + this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
                  firstPoint.getY() + this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
              secondElementPoint = (IPoint3d) currentFirstPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);

              System.out
                  .println("New firstPoint: (" + firstElementPoint.getX() + ", " + firstElementPoint.getY() + ")");

              // If current element is FirstElemOnOuterBoundary, so we have to
              // stop the crack first
              // point near to outer boundary of the problem
              if (this.isFirstElemOnOuterBoundary) {
                double distance = ComputationalGeometry.PointToLineDistance(
                    this.FirstElemOnOuterBoundEdges.getNodes().get(0), this.FirstElemOnOuterBoundEdges.getNodes()
                        .get(this.FirstElemOnOuterBoundEdges.getNodes().size() - 1),
                    firstElementPoint);
                if (distance <= this.crackIncrement) {
                  propagationFirstPoint = false;
                  this.firstPointPropagateStatus = true;
                  if (distance <= (this.crackIncrement / 5)) {
                    firstElementPoint = new IPoint3d(
                        firstPoint.getX() + 0.8 * this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
                        firstPoint.getY() + 0.8 * this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
                  }
                }
              }
              // end of "if current element is FirstElemOnOuterBoundary..."
              firstPointInsideElem = false;
              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
                if (ComputationalGeometry.isPointInPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
                  lastPointInsideElem = true;
                } else {
                  currentLastPointElem.setSplit(true);
                  ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
                }

                currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    firstElementPoint);
                currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL,
                    firstPoint);

                lastCurrentFirstPointElem = firstElement;
                this.allFirstPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                this.allPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                this.allPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
                if (!firstPointInsideElem) {
                }
              } else {
                for (int i = 0; i < elements.size(); i++) {
                  if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, elements.get(i).getVertices())) {
                    // if first point is inside of the element
                    if (ComputationalGeometry.isPointInPolygon(firstElementPoint, elements.get(i).getVertices())) {
                      firstPointInsideElem = true;
                      //
                      lastCurrentFirstPointElem = currentFirstPointElem;
                      lastCurrentFirstPointElem.setSplit(true);
                      ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                      elemDiscontinuity.add(elements.get(i));
                      currentFirstPointElem = elements.get(i);
                      currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                          firstElementPoint);

                      // finding currentFirstPointElem last point, i.e. the
                      // point
                      // on its boundary
                      currentElementEdges = currentFirstPointElem.getShape()
                          .getLines(currentFirstPointElem.getIncidence());
                      for (int j = 0; j < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(j).getNodes().get(0);
                        pFin = currentElementEdges.get(j).getNodes()
                            .get(currentElementEdges.get(j).getNodes().size() - 1);
                        if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                          currentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                          lastCurrentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                          break;
                        } else {
                          intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                          if (intersection != null) {
                            currentFirstPointElem.setElementValues(
                                label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            lastCurrentFirstPointElem
                                .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            break;
                          }
                        }
                      } // end of "finding currentFirstPointElem last point..."
                      this.firstElement = currentFirstPointElem;
                      // adding first & last point to the arrays of points
                      this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                      this.allFirstPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                      this.allPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      // end of "adding first & last point..."

                      break;
                      // end of "if first point is inside of the element"
                    } else {
                      // if first point is on the boundary of the element
                      boolean stop = false;
                      for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
                        pIni = elements.get(i).getVertices().get(j);
                        if ((j + 1) != elements.get(i).getVertices().size()) {
                          pFin = elements.get(i).getVertices().get(j + 1);
                        } else {
                          pFin = elements.get(i).getVertices().get(0);
                        }
                        if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                          elemDiscontinuity.add(elements.get(i));
                          currentFirstPointElem = elements.get(i);
                          currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstElementPoint);
                          currentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                          lastCurrentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);

                          this.firstElement = currentFirstPointElem;
                          // adding first & last point to the arrays of points
                          this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                          this.allFirstPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;

                        } else if (ComputationalGeometry.intersects(firstElementPoint, firstPoint, pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                          elemDiscontinuity.add(elements.get(i));
                          currentFirstPointElem = elements.get(i);
                          currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstElementPoint);

                          // finding currentLastPointElem last point, i.e. the
                          // point on its boundary
                          currentElementEdges = currentFirstPointElem.getShape()
                              .getLines(currentFirstPointElem.getIncidence());
                          for (int l = 0; l < currentElementEdges.size(); j++) {
                            pIni = currentElementEdges.get(l).getNodes().get(0);
                            pFin = currentElementEdges.get(l).getNodes()
                                .get(currentElementEdges.get(l).getNodes().size() - 1);
                            intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni,
                                pFin);
                            if (intersection != null) {
                              currentFirstPointElem.setElementValues(
                                  label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                              lastCurrentFirstPointElem.setElementValues(
                                  label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                              break;
                            }
                          } // end of "finding currentFirstPointElem first
                            // point..."

                          this.firstElement = currentFirstPointElem;

                          // adding first & last point to the arrays of points
                          this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allFirstPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;
                        }
                      }
                      if (stop) {
                        break;
                      }
                    } // end of "if last point is on the boundary of the
                      // element"
                  } else {
                    ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape()
                        .getLines(elements.get(i).getIncidence());
                    if (elemDiscontinuity.contains(elements.get(i))) {
                      for (int j = 0; j < currentElemEdges.size(); j++) {
                        pIni = currentElemEdges.get(j).getNodes().get(0);
                        pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                        if (intersection != null) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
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
                        intersection = ComputationalGeometry.intersection(firstElementPoint, this.firstPoint, pIni,
                            pFin);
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
                        if (firstPoint.distance(firstElementPoint) >= secondPoint.distance(firstElementPoint)) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                              firstPoint);
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              secondPoint);
                        } else if (firstPoint.distance(firstElementPoint) < secondPoint.distance(firstElementPoint)) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstPoint);
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                              secondPoint);
                        }
                      }
                      if (mustAdd) {
                        elemDiscontinuity.add(elements.get(i));
                        elements.get(i).setSplit(true);
                        ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                      }
                    }
                  }
                }

                // Identifying if this first element is on the outer boundary of
                // the problem or not.
                // If so, we have to define outer edge of this element, to not
                // cross by the first
                // point.
                IPoint3d pointOnEdge = null;
                edgeDiscontinuityTip = new ElementLine();
                boolean isOuterContourEdge = true;
                currentElementEdges = this.firstElement.getShape().getLines(this.firstElement.getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint,
                      (IPoint3d) this.firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT),
                      pIni, pFin);
                  if (pointOnEdge != null
                      && !pointOnEdge.isTheSame((IPoint3d) this.firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))
                      && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge, this.firstElement.getVertices())) {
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
                  this.isFirstElemOnOuterBoundary = true;
                  this.FirstElemOnOuterBoundEdges = edgeDiscontinuityTip;
                  propagationFirstPoint = false;
                } // end of "identifying if this first element..."
              }
              this.firstPoint = firstElementPoint;

              // Selects new nodes to be enriched:

              if (!this.isAdaptiveLocalModel) {

                // Nodes to be enriched with Heaviside function.
                ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

                // Nodes to be enriched with Crack Enrichment functions - first
                // crack tip
                ArrayList<Node> nodesToBeEnrichedByCrackEnrFirstPoint = new ArrayList<Node>();

                // Nodes to be enriched with Crack Enrichment functions - last
                // crack tip (will
                // remain
                // empty)
                ArrayList<Node> nodesToBeEnrichedByCrackEnrLastPoint = new ArrayList<Node>();

                if (this.enrichedNodesByCrackEnrFirstPoint.size() > 0) {
                  for (int i = 0; i < this.enrichedNodesByCrackEnrFirstPoint.size(); i++) {
                    Node currentNode = this.enrichedNodesByCrackEnrFirstPoint.get(i);
                    this.removeNodeFromList(currentNode, enrichmentCrack1FirstPoint.getLabel());
                    this.removeNodeFromList(currentNode, enrichmentCrack2FirstPoint.getLabel());

                  }
                  this.enrichedNodesByCrackEnrFirstPoint.clear();
                }

                if (!this.firstElement.isSplit()) {
                  for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {

                    double xFirstPoint = firstPoint.getX();
                    double yFirstPoint = firstPoint.getY();
                    double zFirstPoint = firstPoint.getZ();

                    ArrayList<Double> firstPointCoords = new ArrayList<Double>();
                    firstPointCoords.add(xFirstPoint);
                    firstPointCoords.add(yFirstPoint);
                    firstPointCoords.add(zFirstPoint);

                    this.enrichmentCrack1FirstPoint.setInitialPoint(firstPointCoords);
                    this.enrichmentCrack2FirstPoint.setInitialPoint(firstPointCoords);

                    this.enrichmentCrack1FirstPoint.setTheta0(this.firstTheta0);
                    this.enrichmentCrack1FirstPoint.setTheta0(this.firstTheta0);

                    if (!enrichedNodesByCrackEnrFirstPoint
                        .contains(this.firstElement.getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByCrackEnrFirstPoint.add(this.firstElement.getIncidence().get(i).getNode());
                    }
                  }
                } else {
                  ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
                  currentElementEdges = this.firstElement.getShape().getLines(this.firstElement.getIncidence());
                  for (int l = 0; l < currentElementEdges.size(); l++) {
                    pIni = currentElementEdges.get(l).getNodes().get(0);
                    pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                    if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                          .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                      break;
                    }
                  }
                  for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {
                    if (!nodesNotToBeEnriched.contains(this.firstElement.getIncidence().get(i).getNode())
                        && !enrichedNodesByHeaviside.contains(this.firstElement.getIncidence().get(i).getNode())
                        && !enrichedNodesByCrackEnrFirstPoint
                            .contains(this.firstElement.getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByHeaviside.add(this.firstElement.getIncidence().get(i).getNode());
                    }
                  }
                }

                if (lastCurrentFirstPointElem != null) {
                  for (int i = 0; i < lastCurrentFirstPointElem.getIncidence().size(); i++) {
                    if (lastCurrentFirstPointElem.isSplit()
                        && !enrichedNodesByHeaviside.contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())
                        && !nodesToBeEnrichedByCrackEnrFirstPoint
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentFirstPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                for (int j = 0; j < elemDiscontinuity.size(); j++) {
                  for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
                    if (elemDiscontinuity.get(j).isSplit() && !enrichedNodesByHeaviside
                        .contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(),
                          (IPoint3d) elemDiscontinuity.get(j)
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) elemDiscontinuity.get(j)
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                if (!this.firstElement.isSplit()) {
                  for (ElementNode elemNode : this.firstElement.getIncidence()) {
                    Node node = elemNode.getNode();
                    if (nodesToBeEnrichedByHeaviside.contains(node)) {
                      nodesToBeEnrichedByHeaviside.remove(node);
                      enrichedNodesByHeaviside.remove(node);
                    }
                  }
                }

                for (Element element : this.elemDiscontinuity) {
                  if (element.getIncidence().size() == 4) {
                    int[] integrationOrder = { 10, 10, 0 };
                    ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                  } else if (element.getIncidence().size() == 3) {
                    int[] integrationOrder = { 9, 0, 0 };
                    ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                  }

                }

                // Enriching the nodes

                this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByCrackEnrFirstPoint,
                    nodesToBeEnrichedByCrackEnrLastPoint);

              } // end (!isAdaptiveLocalModel)

              propagationFirstPoint = false;
            } else {
              propagationFirstPoint = false;
            }
          }
        }

        // Update last point.

        // Check if the last point can propagate, if so propagate by
        // crackIncrement value

        ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(lastPoint, this.getLastTheta0(), 2);
        if (!this.lastPointPropagateStatus) {
          if (lastPointCrackData.get(0) == 1) {
            Element lastCurrentLastPointElem = null;
            propagationLastPoint = true;
            currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
            firstElementPoint = (IPoint3d) currentLastPointElem
                .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            secondElementPoint = new IPoint3d(
                lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
                lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);

            System.out
                .println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");

            // If current element is LastElemOnOuterBoundary, so we have to stop
            // the crack last
            // point
            // near to outer boundary of the problem
            if (this.isLastElemOnOuterBoundary) {
              double distance = ComputationalGeometry.PointToLineDistance(
                  this.LastElemOnOuterBoundEdges.getNodes().get(0),
                  this.LastElemOnOuterBoundEdges.getNodes().get(this.LastElemOnOuterBoundEdges.getNodes().size() - 1),
                  secondElementPoint);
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
            if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
              if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
                lastPointInsideElem = true;
              } else {
                currentLastPointElem.setSplit(true);
                ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
              }
              currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                  secondElementPoint);
              currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL,
                  lastPoint);
              this.allLastPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

              this.allPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
              this.allPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
              if (!lastPointInsideElem) {
              }
            } else {
              for (int i = 0; i < elements.size(); i++) {
                if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, elements.get(i).getVertices())) {
                  // if last point is inside of the element
                  if (ComputationalGeometry.isPointInPolygon(secondElementPoint, elements.get(i).getVertices())) {
                    lastPointInsideElem = true;
                    lastCurrentLastPointElem = currentLastPointElem;
                    lastCurrentLastPointElem.setSplit(true);
                    ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                    elemDiscontinuity.add(elements.get(i));
                    currentLastPointElem = elements.get(i);
                    currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                        secondElementPoint);

                    // Finding currentLastPointElem first point, i.e. the point
                    // on its boundary
                    currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                    for (int j = 0; j < currentElementEdges.size(); j++) {
                      pIni = currentElementEdges.get(j).getNodes().get(0);
                      pFin = currentElementEdges.get(j).getNodes()
                          .get(currentElementEdges.get(j).getNodes().size() - 1);
                      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            lastPoint);
                        lastCurrentLastPointElem
                            .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
                        break;
                      } else {
                        intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                        if (intersection != null) {
                          currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              intersection);
                          lastCurrentLastPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;
                        }
                      }
                    } // end of "finding currentLastPointElem first point..."
                    this.lastElement = currentLastPointElem;
                    // adding first & last point to the arrays of points
                    this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                    this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                    this.allLastPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                    this.allPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                    this.allPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                    // end of "adding first & last point..."
                    break;
                    // end of "if last point is inside of the element"
                  } else {
                    // if last point is on the boundary of the element
                    boolean stop = false;
                    for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
                      pIni = elements.get(i).getVertices().get(j);
                      if ((j + 1) != elements.get(i).getVertices().size()) {
                        pFin = elements.get(i).getVertices().get(j + 1);
                      } else {
                        pFin = elements.get(i).getVertices().get(0);
                      }
                      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                        elemDiscontinuity.add(elements.get(i));
                        currentLastPointElem = elements.get(i);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondElementPoint);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            lastPoint);
                        lastCurrentLastPointElem
                            .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);

                        this.lastElement = currentLastPointElem;
                        // adding first & last point to the arrays of points
                        this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allLastPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;

                      } else if (ComputationalGeometry.intersects(secondElementPoint, lastPoint, pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                        elemDiscontinuity.add(elements.get(i));
                        currentLastPointElem = elements.get(i);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondElementPoint);

                        // Finding currentLastPointElem first point, i.e. the
                        // point on its boundary
                        currentElementEdges = currentLastPointElem.getShape()
                            .getLines(currentLastPointElem.getIncidence());
                        for (int l = 0; l < currentElementEdges.size(); j++) {
                          pIni = currentElementEdges.get(l).getNodes().get(0);
                          pFin = currentElementEdges.get(l).getNodes()
                              .get(currentElementEdges.get(l).getNodes().size() - 1);
                          intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                          if (intersection != null) {
                            currentLastPointElem
                                .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            lastCurrentLastPointElem.setElementValues(
                                label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            break;
                          }
                        } // end of "finding currentLastPointElem first
                          // point..."
                        this.lastElement = currentLastPointElem;
                        // adding first & last point to the arrays of points
                        this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allLastPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;
                      }
                    }
                    if (stop) {
                      break;
                    }
                  } // end of "if last point is on the boundary of the element"
                } else {
                  ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape()
                      .getLines(elements.get(i).getIncidence());
                  if (elemDiscontinuity.contains(elements.get(i))) {
                    for (int j = 0; j < currentElemEdges.size(); j++) {
                      pIni = currentElemEdges.get(j).getNodes().get(0);
                      pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                      intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                      if (intersection != null) {
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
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
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            firstPoint);
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondPoint);
                      } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            firstPoint);
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            secondPoint);
                      }
                    }
                    if (mustAdd) {
                      elemDiscontinuity.add(elements.get(i));
                      elements.get(i).setSplit(true);
                      ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                    }
                  }
                }
              }
              // Identifying if this last element is on the outer boundary of
              // the problem or not.
              // If so, we have to define outer edge of this element, to not
              // cross by the last
              // point.

              IPoint3d pointOnEdge = null;
              edgeDiscontinuityTip = new ElementLine();
              boolean isOuterContourEdge = true;
              currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
              for (int l = 0; l < currentElementEdges.size(); l++) {
                pIni = currentElementEdges.get(l).getNodes().get(0);
                pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint,
                    (IPoint3d) this.lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                    pIni, pFin);
                if (pointOnEdge != null
                    && !pointOnEdge.isTheSame((IPoint3d) this.lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT))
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

            // Selects new nodes to be enriched

            if (!isAdaptiveLocalModel) {

              // Nodes to be enriched by Heaviside function.
              ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

              // Nodes to be enriched with Crack Enrichment functions - first
              // crack tip (will remain
              // empty).
              ArrayList<Node> nodesToBeEnrichedByCrackEnrFirstPoint = new ArrayList<Node>();

              // Nodes to be enriched with Crack Enrichment functions - last
              // crack tip
              ArrayList<Node> nodesToBeEnrichedByCrackEnrLastPoint = new ArrayList<Node>();

              ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();

              if (this.enrichedNodesByCrackEnrLastPoint.size() > 0) {
                for (int i = 0; i < this.enrichedNodesByCrackEnrLastPoint.size(); i++) {
                  Node currentNode = this.enrichedNodesByCrackEnrLastPoint.get(i);
                  this.removeNodeFromList(currentNode, enrichmentCrack1LastPoint.getLabel());
                  this.removeNodeFromList(currentNode, enrichmentCrack2LastPoint.getLabel());
                }
                this.enrichedNodesByCrackEnrLastPoint.clear();
              }

              if (!this.lastElement.isSplit()) {
                for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {

                  double xLastPoint = lastPoint.getX();
                  double yLastPoint = lastPoint.getY();
                  double zLastPoint = lastPoint.getZ();

                  ArrayList<Double> lastPointCoords = new ArrayList<Double>();
                  lastPointCoords.add(xLastPoint);
                  lastPointCoords.add(yLastPoint);
                  lastPointCoords.add(zLastPoint);

                  this.enrichmentCrack1LastPoint.setInitialPoint(lastPointCoords);
                  this.enrichmentCrack2LastPoint.setInitialPoint(lastPointCoords);

                  this.enrichmentCrack1LastPoint.setTheta0(this.lastTheta0);
                  this.enrichmentCrack2LastPoint.setTheta0(this.lastTheta0);

                  if (!enrichedNodesByCrackEnrLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByCrackEnrLastPoint.add(this.lastElement.getIncidence().get(i).getNode());
                  }
                }
              } else {

                currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                        .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                    break;
                  }
                }
                for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
                  if (!nodesNotToBeEnriched.contains(this.lastElement.getIncidence().get(i).getNode())
                      && !enrichedNodesByCrackEnrLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())
                      && !enrichedNodesByHeaviside.contains(this.lastElement.getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
                    enrichedNodesByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
                  }
                }
              }

              if (lastCurrentLastPointElem != null) {
                if (lastCurrentLastPointElem.isSplit()) {
                  for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
                    if (!enrichedNodesByHeaviside.contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())
                        && !enrichedNodesByCrackEnrLastPoint
                            .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }
              }

              for (int j = 0; j < elemDiscontinuity.size(); j++) {
                for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
                  if (elemDiscontinuity.get(j).isSplit()
                      && !enrichedNodesByHeaviside.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())
                      && !nodesNotToBeEnriched.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                    if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(),
                        (IPoint3d) elemDiscontinuity.get(j)
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                        (IPoint3d) elemDiscontinuity.get(j)
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                      nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                      enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                    }
                  }
                }
              }

              if (!this.lastElement.isSplit()) {
                for (ElementNode elemNode : this.lastElement.getIncidence()) {
                  Node node = elemNode.getNode();
                  if (nodesToBeEnrichedByHeaviside.contains(node)) {
                    nodesToBeEnrichedByHeaviside.remove(node);
                    enrichedNodesByHeaviside.remove(node);
                  }
                }
              }

              for (Element element : this.elemDiscontinuity) {
                if (element.getIncidence().size() == 4) {
                  int[] integrationOrder = { 10, 10, 0 };
                  ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                } else if (element.getIncidence().size() == 3) {
                  int[] integrationOrder = { 9, 0, 0 };
                  ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                }

              }
              // Enriching the nodes

              this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByCrackEnrFirstPoint,
                  nodesToBeEnrichedByCrackEnrLastPoint);

            }

            propagationLastPoint = false;
          } else {
            propagationLastPoint = false;
          }
          // end of "Update last point."
        }

        if (!propagationFirstPoint && !propagationLastPoint) {
          propagation = false;
        }
      } // while propagation

    }
  }

  public void update2(ArrayList<Double> allKI, ArrayList<Double> allKII) {

    if (this.isAdaptiveLocalModel) {

      // UPDATE FIRST POINT

      if (this.SingleOrDoubleCrackTip == 2) {

        // Check if the first point can propagate:
        ArrayList<Double> firstPointCrackData = new ArrayList<Double>();
        try {
          firstPointCrackData = this.getCrackPropagationStatus2(allKI.get(allKI.size() - 1),
              allKII.get(allKII.size() - 1), this.firstTheta0, 1);
        } catch (Exception e) {
          e.printStackTrace();
        }

        // If the propagation occurs, propagate the first point by the
        // crackIncrement value:
        if (firstPointCrackData.get(0) == 1) {

          this.nextFirstPoint = new IPoint3d(
              firstPoint.getX() + this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
              firstPoint.getY() + this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);

          System.out
              .println("New firstPoint: (" + this.nextFirstPoint.getX() + ", " + this.nextFirstPoint.getY() + ")");

        }
      }

      // UPDATE LAST POINT

      // Check if the last point can propagate:
      ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus2(allKI.get(allKI.size() - 1),
          allKII.get(allKII.size() - 1), this.getLastTheta0(), 2);

      // If the propagation occurs, propagate the first point by the
      // crackIncrement value:
      if (lastPointCrackData.get(0) == 1) {

        this.nextLastPoint = new IPoint3d(lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
            lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);

        System.out.println("New secondPoint: (" + this.nextLastPoint.getX() + ", " + this.nextLastPoint.getY() + ")");

      }
    } else if (!this.isAdaptiveLocalModel) {

      ArrayList<ElementLine> currentElementEdges;
      IPoint3d pIni;
      IPoint3d pFin;
      ElementLine edgeDiscontinuityTip;
      Element currentFirstPointElem;
      Element currentLastPointElem;
      boolean propagation;
      boolean propagationFirstPoint = false;
      boolean propagationLastPoint = false;
      IPoint3d intersection;
      IPoint3d firstElementPoint;
      IPoint3d secondElementPoint;
      boolean firstPointInsideElem = false;
      boolean lastPointInsideElem = false;

      boolean crackTipsOnOuterBoundEdge = false;
      if (this.SingleOrDoubleCrackTip > 1) {
        if (this.lastPointPropagateStatus && this.firstPointPropagateStatus) {
          crackTipsOnOuterBoundEdge = true;
        }
      } else {
        if (this.lastPointPropagateStatus) {
          crackTipsOnOuterBoundEdge = true;
        }
      }

      propagation = true;
      while (propagation && !crackTipsOnOuterBoundEdge) {
        // Looking for currentFirstPointElem
        currentFirstPointElem = null;
        if (this.SingleOrDoubleCrackTip > 1) {
          if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, firstElement.getVertices())) {
            currentFirstPointElem = firstElement;
            if (ComputationalGeometry.isPointInPolygon(firstPoint, firstElement.getVertices())) {
              firstPointInsideElem = true;
            }
          } else {
            for (int i = 0; i < elements.size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(firstPoint, elements.get(i).getVertices())) {
                currentFirstPointElem = elements.get(i);
                if (ComputationalGeometry.isPointInPolygon(firstPoint, currentFirstPointElem.getVertices())) {
                  firstPointInsideElem = true;
                }
                break;
              }
            }
          }
        }

        // Looking for currentLastPointElem
        currentLastPointElem = null;
        if (ComputationalGeometry.isPointInOrOnPolygon(lastPoint, lastElement.getVertices())) {
          currentLastPointElem = lastElement;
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

        if (currentFirstPointElem == null && currentLastPointElem == null) {
          propagation = false;
        }

        if (currentFirstPointElem != null) {

          // Update first point.

          // Check if the first point can propagate, if so propagate by
          // crackIncrement value

          ArrayList<Double> firstPointCrackData = this.getCrackPropagationStatus(firstPoint, this.firstTheta0, 1);
          if (!this.firstPointPropagateStatus) {
            if (firstPointCrackData.get(0) == 1) {
              Element lastCurrentFirstPointElem = null;
              propagationFirstPoint = true;
              currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
              // calculating new first point by having theta and delta
              firstElementPoint = new IPoint3d(
                  firstPoint.getX() + this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
                  firstPoint.getY() + this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
              secondElementPoint = (IPoint3d) currentFirstPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);

              System.out
                  .println("New firstPoint: (" + firstElementPoint.getX() + ", " + firstElementPoint.getY() + ")");

              // If current element is FirstElemOnOuterBoundary, so we have to
              // stop the crack first
              // point near to outer boundary of the problem
              if (this.isFirstElemOnOuterBoundary) {
                double distance = ComputationalGeometry.PointToLineDistance(
                    this.FirstElemOnOuterBoundEdges.getNodes().get(0), this.FirstElemOnOuterBoundEdges.getNodes()
                        .get(this.FirstElemOnOuterBoundEdges.getNodes().size() - 1),
                    firstElementPoint);
                if (distance <= this.crackIncrement) {
                  propagationFirstPoint = false;
                  this.firstPointPropagateStatus = true;
                  if (distance <= (this.crackIncrement / 5)) {
                    firstElementPoint = new IPoint3d(
                        firstPoint.getX() + 0.8 * this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
                        firstPoint.getY() + 0.8 * this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
                  }
                }
              }
              // end of "if current element is FirstElemOnOuterBoundary..."
              firstPointInsideElem = false;
              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
                if (ComputationalGeometry.isPointInPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
                  lastPointInsideElem = true;
                } else {
                  currentLastPointElem.setSplit(true);
                  ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
                }

                currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    firstElementPoint);
                currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL,
                    firstPoint);

                lastCurrentFirstPointElem = firstElement;
                this.allFirstPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                this.allPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                this.allPoints.add((IPoint3d) currentFirstPointElem
                    .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
                if (!firstPointInsideElem) {
                }
              } else {
                for (int i = 0; i < elements.size(); i++) {
                  if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, elements.get(i).getVertices())) {
                    // if first point is inside of the element
                    if (ComputationalGeometry.isPointInPolygon(firstElementPoint, elements.get(i).getVertices())) {
                      firstPointInsideElem = true;
                      //
                      lastCurrentFirstPointElem = currentFirstPointElem;
                      lastCurrentFirstPointElem.setSplit(true);
                      ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                      elemDiscontinuity.add(elements.get(i));
                      currentFirstPointElem = elements.get(i);
                      currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                          firstElementPoint);

                      // finding currentFirstPointElem last point, i.e. the
                      // point
                      // on its boundary
                      currentElementEdges = currentFirstPointElem.getShape()
                          .getLines(currentFirstPointElem.getIncidence());
                      for (int j = 0; j < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(j).getNodes().get(0);
                        pFin = currentElementEdges.get(j).getNodes()
                            .get(currentElementEdges.get(j).getNodes().size() - 1);
                        if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                          currentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                          lastCurrentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                          break;
                        } else {
                          intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                          if (intersection != null) {
                            currentFirstPointElem.setElementValues(
                                label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            lastCurrentFirstPointElem
                                .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            break;
                          }
                        }
                      } // end of "finding currentFirstPointElem last point..."
                      this.firstElement = currentFirstPointElem;
                      // adding first & last point to the arrays of points
                      this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                      this.allFirstPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                      this.allPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                      // end of "adding first & last point..."

                      break;
                      // end of "if first point is inside of the element"
                    } else {
                      // if first point is on the boundary of the element
                      boolean stop = false;
                      for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
                        pIni = elements.get(i).getVertices().get(j);
                        if ((j + 1) != elements.get(i).getVertices().size()) {
                          pFin = elements.get(i).getVertices().get(j + 1);
                        } else {
                          pFin = elements.get(i).getVertices().get(0);
                        }
                        if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                          elemDiscontinuity.add(elements.get(i));
                          currentFirstPointElem = elements.get(i);
                          currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstElementPoint);
                          currentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                          lastCurrentFirstPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);

                          this.firstElement = currentFirstPointElem;
                          // adding first & last point to the arrays of points
                          this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                          this.allFirstPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;

                        } else if (ComputationalGeometry.intersects(firstElementPoint, firstPoint, pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                          elemDiscontinuity.add(elements.get(i));
                          currentFirstPointElem = elements.get(i);
                          currentFirstPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstElementPoint);

                          // finding currentLastPointElem last point, i.e. the
                          // point on its boundary
                          currentElementEdges = currentFirstPointElem.getShape()
                              .getLines(currentFirstPointElem.getIncidence());
                          for (int l = 0; l < currentElementEdges.size(); j++) {
                            pIni = currentElementEdges.get(l).getNodes().get(0);
                            pFin = currentElementEdges.get(l).getNodes()
                                .get(currentElementEdges.get(l).getNodes().size() - 1);
                            intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni,
                                pFin);
                            if (intersection != null) {
                              currentFirstPointElem.setElementValues(
                                  label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                              lastCurrentFirstPointElem.setElementValues(
                                  label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                              break;
                            }
                          } // end of "finding currentFirstPointElem first
                            // point..."

                          this.firstElement = currentFirstPointElem;

                          // adding first & last point to the arrays of points
                          this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          this.allPoints.add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allFirstPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                          this.allPoints.add((IPoint3d) firstElement
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;
                        }
                      }
                      if (stop) {
                        break;
                      }
                    } // end of "if last point is on the boundary of the
                      // element"
                  } else {
                    ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape()
                        .getLines(elements.get(i).getIncidence());
                    if (elemDiscontinuity.contains(elements.get(i))) {
                      for (int j = 0; j < currentElemEdges.size(); j++) {
                        pIni = currentElemEdges.get(j).getNodes().get(0);
                        pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                        if (intersection != null) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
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
                        intersection = ComputationalGeometry.intersection(firstElementPoint, this.firstPoint, pIni,
                            pFin);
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
                        if (firstPoint.distance(firstElementPoint) >= secondPoint.distance(firstElementPoint)) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                              firstPoint);
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              secondPoint);
                        } else if (firstPoint.distance(firstElementPoint) < secondPoint.distance(firstElementPoint)) {
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              firstPoint);
                          elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                              secondPoint);
                        }
                      }
                      if (mustAdd) {
                        elemDiscontinuity.add(elements.get(i));
                        elements.get(i).setSplit(true);
                        ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                      }
                    }
                  }
                }

                // Identifying if this first element is on the outer boundary of
                // the problem or not.
                // If so, we have to define outer edge of this element, to not
                // cross by the first
                // point.
                IPoint3d pointOnEdge = null;
                edgeDiscontinuityTip = new ElementLine();
                boolean isOuterContourEdge = true;
                currentElementEdges = this.firstElement.getShape().getLines(this.firstElement.getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint,
                      (IPoint3d) this.firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT),
                      pIni, pFin);
                  if (pointOnEdge != null
                      && !pointOnEdge.isTheSame((IPoint3d) this.firstElement
                          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))
                      && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge, this.firstElement.getVertices())) {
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
                  this.isFirstElemOnOuterBoundary = true;
                  this.FirstElemOnOuterBoundEdges = edgeDiscontinuityTip;
                  propagationFirstPoint = false;
                } // end of "identifying if this first element..."
              }
              this.firstPoint = firstElementPoint;

              // Selects new nodes to be enriched:

              if (!this.isAdaptiveLocalModel) {

                // Nodes to be enriched with Heaviside function.
                ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

                // Nodes to be enriched with Crack Enrichment functions - first
                // crack tip
                ArrayList<Node> nodesToBeEnrichedByCrackEnrFirstPoint = new ArrayList<Node>();

                // Nodes to be enriched with Crack Enrichment functions - last
                // crack tip (will
                // remain
                // empty)
                ArrayList<Node> nodesToBeEnrichedByCrackEnrLastPoint = new ArrayList<Node>();

                if (this.enrichedNodesByCrackEnrFirstPoint.size() > 0) {
                  for (int i = 0; i < this.enrichedNodesByCrackEnrFirstPoint.size(); i++) {
                    Node currentNode = this.enrichedNodesByCrackEnrFirstPoint.get(i);
                    this.removeNodeFromList(currentNode, enrichmentCrack1FirstPoint.getLabel());
                    this.removeNodeFromList(currentNode, enrichmentCrack2FirstPoint.getLabel());

                  }
                  this.enrichedNodesByCrackEnrFirstPoint.clear();
                }

                if (!this.firstElement.isSplit()) {
                  for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {

                    double xFirstPoint = firstPoint.getX();
                    double yFirstPoint = firstPoint.getY();
                    double zFirstPoint = firstPoint.getZ();

                    ArrayList<Double> firstPointCoords = new ArrayList<Double>();
                    firstPointCoords.add(xFirstPoint);
                    firstPointCoords.add(yFirstPoint);
                    firstPointCoords.add(zFirstPoint);

                    this.enrichmentCrack1FirstPoint.setInitialPoint(firstPointCoords);
                    this.enrichmentCrack2FirstPoint.setInitialPoint(firstPointCoords);

                    this.enrichmentCrack1FirstPoint.setTheta0(this.firstTheta0);
                    this.enrichmentCrack1FirstPoint.setTheta0(this.firstTheta0);

                    if (!enrichedNodesByCrackEnrFirstPoint
                        .contains(this.firstElement.getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByCrackEnrFirstPoint.add(this.firstElement.getIncidence().get(i).getNode());
                    }
                  }
                } else {
                  ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
                  currentElementEdges = this.firstElement.getShape().getLines(this.firstElement.getIncidence());
                  for (int l = 0; l < currentElementEdges.size(); l++) {
                    pIni = currentElementEdges.get(l).getNodes().get(0);
                    pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                    if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                          .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                      break;
                    }
                  }
                  for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {
                    if (!nodesNotToBeEnriched.contains(this.firstElement.getIncidence().get(i).getNode())
                        && !enrichedNodesByHeaviside.contains(this.firstElement.getIncidence().get(i).getNode())
                        && !enrichedNodesByCrackEnrFirstPoint
                            .contains(this.firstElement.getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByHeaviside.add(this.firstElement.getIncidence().get(i).getNode());
                    }
                  }
                }

                if (lastCurrentFirstPointElem != null) {
                  for (int i = 0; i < lastCurrentFirstPointElem.getIncidence().size(); i++) {
                    if (lastCurrentFirstPointElem.isSplit()
                        && !enrichedNodesByHeaviside.contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())
                        && !nodesToBeEnrichedByCrackEnrFirstPoint
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentFirstPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                for (int j = 0; j < elemDiscontinuity.size(); j++) {
                  for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
                    if (elemDiscontinuity.get(j).isSplit() && !enrichedNodesByHeaviside
                        .contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(),
                          (IPoint3d) elemDiscontinuity.get(j)
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) elemDiscontinuity.get(j)
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                if (!this.firstElement.isSplit()) {
                  for (ElementNode elemNode : this.firstElement.getIncidence()) {
                    Node node = elemNode.getNode();
                    if (nodesToBeEnrichedByHeaviside.contains(node)) {
                      nodesToBeEnrichedByHeaviside.remove(node);
                      enrichedNodesByHeaviside.remove(node);
                    }
                  }
                }

                for (Element element : this.elemDiscontinuity) {
                  if (element.getIncidence().size() == 4) {
                    int[] integrationOrder = { 10, 10, 0 };
                    ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                  } else if (element.getIncidence().size() == 3) {
                    int[] integrationOrder = { 9, 0, 0 };
                    ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                  }

                }

                // Enriching the nodes

                this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByCrackEnrFirstPoint,
                    nodesToBeEnrichedByCrackEnrLastPoint);

              } // end (!isAdaptiveLocalModel)

              propagationFirstPoint = false;
            } else {
              propagationFirstPoint = false;
            }
          }
        }

        // Update last point.

        // Check if the last point can propagate, if so propagate by
        // crackIncrement value

        ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(lastPoint, this.getLastTheta0(), 2);
        if (!this.lastPointPropagateStatus) {
          if (lastPointCrackData.get(0) == 1) {
            Element lastCurrentLastPointElem = null;
            propagationLastPoint = true;
            currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
            firstElementPoint = (IPoint3d) currentLastPointElem
                .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            secondElementPoint = new IPoint3d(
                lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
                lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);

            System.out
                .println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");

            // If current element is LastElemOnOuterBoundary, so we have to stop
            // the crack last
            // point
            // near to outer boundary of the problem
            if (this.isLastElemOnOuterBoundary) {
              double distance = ComputationalGeometry.PointToLineDistance(
                  this.LastElemOnOuterBoundEdges.getNodes().get(0),
                  this.LastElemOnOuterBoundEdges.getNodes().get(this.LastElemOnOuterBoundEdges.getNodes().size() - 1),
                  secondElementPoint);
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
            if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
              if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
                lastPointInsideElem = true;
              } else {
                currentLastPointElem.setSplit(true);
                ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
              }
              currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                  secondElementPoint);
              currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL,
                  lastPoint);
              this.allLastPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

              this.allPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
              this.allPoints.add((IPoint3d) currentLastPointElem
                  .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
              if (!lastPointInsideElem) {
              }
            } else {
              for (int i = 0; i < elements.size(); i++) {
                if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, elements.get(i).getVertices())) {
                  // if last point is inside of the element
                  if (ComputationalGeometry.isPointInPolygon(secondElementPoint, elements.get(i).getVertices())) {
                    lastPointInsideElem = true;
                    lastCurrentLastPointElem = currentLastPointElem;
                    lastCurrentLastPointElem.setSplit(true);
                    ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                    elemDiscontinuity.add(elements.get(i));
                    currentLastPointElem = elements.get(i);
                    currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                        secondElementPoint);

                    // Finding currentLastPointElem first point, i.e. the point
                    // on its boundary
                    currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                    for (int j = 0; j < currentElementEdges.size(); j++) {
                      pIni = currentElementEdges.get(j).getNodes().get(0);
                      pFin = currentElementEdges.get(j).getNodes()
                          .get(currentElementEdges.get(j).getNodes().size() - 1);
                      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            lastPoint);
                        lastCurrentLastPointElem
                            .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
                        break;
                      } else {
                        intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                        if (intersection != null) {
                          currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                              intersection);
                          lastCurrentLastPointElem
                              .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;
                        }
                      }
                    } // end of "finding currentLastPointElem first point..."
                    this.lastElement = currentLastPointElem;
                    // adding first & last point to the arrays of points
                    this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                    this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                    this.allLastPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                    this.allPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                    this.allPoints.add((IPoint3d) lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                    // end of "adding first & last point..."
                    break;
                    // end of "if last point is inside of the element"
                  } else {
                    // if last point is on the boundary of the element
                    boolean stop = false;
                    for (int j = 0; j < elements.get(i).getVertices().size(); j++) {
                      pIni = elements.get(i).getVertices().get(j);
                      if ((j + 1) != elements.get(i).getVertices().size()) {
                        pFin = elements.get(i).getVertices().get(j + 1);
                      } else {
                        pFin = elements.get(i).getVertices().get(0);
                      }
                      if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                        elemDiscontinuity.add(elements.get(i));
                        currentLastPointElem = elements.get(i);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondElementPoint);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            lastPoint);
                        lastCurrentLastPointElem
                            .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);

                        this.lastElement = currentLastPointElem;
                        // adding first & last point to the arrays of points
                        this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allLastPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;

                      } else if (ComputationalGeometry.intersects(secondElementPoint, lastPoint, pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                        elemDiscontinuity.add(elements.get(i));
                        currentLastPointElem = elements.get(i);
                        currentLastPointElem.setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondElementPoint);

                        // Finding currentLastPointElem first point, i.e. the
                        // point on its boundary
                        currentElementEdges = currentLastPointElem.getShape()
                            .getLines(currentLastPointElem.getIncidence());
                        for (int l = 0; l < currentElementEdges.size(); j++) {
                          pIni = currentElementEdges.get(l).getNodes().get(0);
                          pFin = currentElementEdges.get(l).getNodes()
                              .get(currentElementEdges.get(l).getNodes().size() - 1);
                          intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                          if (intersection != null) {
                            currentLastPointElem
                                .setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            lastCurrentLastPointElem.setElementValues(
                                label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            break;
                          }
                        } // end of "finding currentLastPointElem first
                          // point..."
                        this.lastElement = currentLastPointElem;
                        // adding first & last point to the arrays of points
                        this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        this.allPoints.add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allLastPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));

                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                        this.allPoints.add((IPoint3d) lastElement
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;
                      }
                    }
                    if (stop) {
                      break;
                    }
                  } // end of "if last point is on the boundary of the element"
                } else {
                  ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape()
                      .getLines(elements.get(i).getIncidence());
                  if (elemDiscontinuity.contains(elements.get(i))) {
                    for (int j = 0; j < currentElemEdges.size(); j++) {
                      pIni = currentElemEdges.get(j).getNodes().get(0);
                      pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                      intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                      if (intersection != null) {
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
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
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            firstPoint);
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            secondPoint);
                      } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
                            firstPoint);
                        elements.get(i).setElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                            secondPoint);
                      }
                    }
                    if (mustAdd) {
                      elemDiscontinuity.add(elements.get(i));
                      elements.get(i).setSplit(true);
                      ((GFemElement) elements.get(i)).setDiscontTypeLabel(label);
                    }
                  }
                }
              }
              // Identifying if this last element is on the outer boundary of
              // the problem or not.
              // If so, we have to define outer edge of this element, to not
              // cross by the last
              // point.

              IPoint3d pointOnEdge = null;
              edgeDiscontinuityTip = new ElementLine();
              boolean isOuterContourEdge = true;
              currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
              for (int l = 0; l < currentElementEdges.size(); l++) {
                pIni = currentElementEdges.get(l).getNodes().get(0);
                pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint,
                    (IPoint3d) this.lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                    pIni, pFin);
                if (pointOnEdge != null
                    && !pointOnEdge.isTheSame((IPoint3d) this.lastElement
                        .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT))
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

            // Selects new nodes to be enriched

            if (!isAdaptiveLocalModel) {

              // Nodes to be enriched by Heaviside function.
              ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();

              // Nodes to be enriched with Crack Enrichment functions - first
              // crack tip (will remain
              // empty).
              ArrayList<Node> nodesToBeEnrichedByCrackEnrFirstPoint = new ArrayList<Node>();

              // Nodes to be enriched with Crack Enrichment functions - last
              // crack tip
              ArrayList<Node> nodesToBeEnrichedByCrackEnrLastPoint = new ArrayList<Node>();

              ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();

              if (this.enrichedNodesByCrackEnrLastPoint.size() > 0) {
                for (int i = 0; i < this.enrichedNodesByCrackEnrLastPoint.size(); i++) {
                  Node currentNode = this.enrichedNodesByCrackEnrLastPoint.get(i);
                  this.removeNodeFromList(currentNode, enrichmentCrack1LastPoint.getLabel());
                  this.removeNodeFromList(currentNode, enrichmentCrack2LastPoint.getLabel());
                }
                this.enrichedNodesByCrackEnrLastPoint.clear();
              }

              if (!this.lastElement.isSplit()) {
                for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {

                  double xLastPoint = lastPoint.getX();
                  double yLastPoint = lastPoint.getY();
                  double zLastPoint = lastPoint.getZ();

                  ArrayList<Double> lastPointCoords = new ArrayList<Double>();
                  lastPointCoords.add(xLastPoint);
                  lastPointCoords.add(yLastPoint);
                  lastPointCoords.add(zLastPoint);

                  this.enrichmentCrack1LastPoint.setInitialPoint(lastPointCoords);
                  this.enrichmentCrack2LastPoint.setInitialPoint(lastPointCoords);

                  this.enrichmentCrack1LastPoint.setTheta0(this.lastTheta0);
                  this.enrichmentCrack2LastPoint.setTheta0(this.lastTheta0);

                  if (!enrichedNodesByCrackEnrLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByCrackEnrLastPoint.add(this.lastElement.getIncidence().get(i).getNode());
                  }
                }
              } else {

                currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                        .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                    break;
                  }
                }
                for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
                  if (!nodesNotToBeEnriched.contains(this.lastElement.getIncidence().get(i).getNode())
                      && !enrichedNodesByCrackEnrLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())
                      && !enrichedNodesByHeaviside.contains(this.lastElement.getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
                    enrichedNodesByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
                  }
                }
              }

              if (lastCurrentLastPointElem != null) {
                if (lastCurrentLastPointElem.isSplit()) {
                  for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
                    if (!enrichedNodesByHeaviside.contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())
                        && !enrichedNodesByCrackEnrLastPoint
                            .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                        enrichedNodesByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }
              }

              for (int j = 0; j < elemDiscontinuity.size(); j++) {
                for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
                  if (elemDiscontinuity.get(j).isSplit()
                      && !enrichedNodesByHeaviside.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())
                      && !nodesNotToBeEnriched.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                    if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(),
                        (IPoint3d) elemDiscontinuity.get(j)
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                        (IPoint3d) elemDiscontinuity.get(j)
                            .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                      nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                      enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                    }
                  }
                }
              }

              if (!this.lastElement.isSplit()) {
                for (ElementNode elemNode : this.lastElement.getIncidence()) {
                  Node node = elemNode.getNode();
                  if (nodesToBeEnrichedByHeaviside.contains(node)) {
                    nodesToBeEnrichedByHeaviside.remove(node);
                    enrichedNodesByHeaviside.remove(node);
                  }
                }
              }

              for (Element element : this.elemDiscontinuity) {
                if (element.getIncidence().size() == 4) {
                  int[] integrationOrder = { 10, 10, 0 };
                  ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                } else if (element.getIncidence().size() == 3) {
                  int[] integrationOrder = { 9, 0, 0 };
                  ((ParametricElement) element).setIntegrationOrder(integrationOrder);
                }

              }
              // Enriching the nodes

              this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByCrackEnrFirstPoint,
                  nodesToBeEnrichedByCrackEnrLastPoint);

            }

            propagationLastPoint = false;
          } else {
            propagationLastPoint = false;
          }
          // end of "Update last point."
        }

        if (!propagationFirstPoint && !propagationLastPoint) {
          propagation = false;
        }
      } // while propagation

    }

  }

  /**
   * This method removes an enrichment, identified by its label, from a specific
   * node.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param currentNode         The node that will have the enrichment removed
   * @param enrichmentTypeLabel The enrichment label
   */
  public void removeNodeFromList(Node currentNode, String enrichmentTypeLabel) {

    ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues(Node.ENRICHMENT_TYPE);

    int numberOfEnrichTypes = enrichmentArray.size();

    int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();

    DoublePointValues stateVariable = new DoublePointValues();

    if (numberOfEnrichTypes == 1) {
      // This node has only one enrichment function, witch will be removed

      StringPointValues newDofLabel = new StringPointValues();
      String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
      String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
      newDofLabel.addPointValue(dof1);
      newDofLabel.addPointValue(dof2);
      currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
      BooleanPointValues newRestraints = new BooleanPointValues();
      newRestraints.addPointValue(false);
      newRestraints.addPointValue(false);
      currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
      // 1st dof
      double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      stateVariable.addDoublePointValue(0, stateVar);

      // 2nd dof
      stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
      stateVariable.addDoublePointValue(1, stateVar);

      currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

    } else {
      // This node has more than one enrichment function

      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      for (int k = 0; k < numberOfEnrichTypes; k++) {
        if (!enrichmentArray.get(k).getLabel().equals(enrichmentTypeLabel)) {

          newEnrichmentArray.add(enrichmentArray.get(k));
        }
      }
      currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

      StringPointValues newDofLabel = new StringPointValues();

      String dof1 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(0);
      String dof2 = currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(1);
      newDofLabel.addPointValue(dof1);
      newDofLabel.addPointValue(dof2);

      for (int k = 2; k < numberOfNodalDofLabels; k++) {

        if (enrichmentTypeLabel.equals(enrichmentDiscontinuous.getLabel())) {
          if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
              .equals(label + "-discEnr-" + dof1)
              && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
                  .equals(label + "-discEnr-" + dof2)) {
            newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
          }
        }

        if (enrichmentTypeLabel.equals(enrichmentCrack1FirstPoint.getLabel())) {
          if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
              .equals(label + "-crackEnrModeIFirstP-" + dof1)
              && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
                  .equals(label + "-crackEnrModeIFirstP-" + dof2)) {
            newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
          }
        }

        if (enrichmentTypeLabel.equals(enrichmentCrack2FirstPoint.getLabel())) {
          if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
              .equals(label + "-crackEnrModeIIFirstP-" + dof1)
              && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
                  .equals(label + "-crackEnrModeIIFirstP-" + dof2)) {
            newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
          }
        }

        if (enrichmentTypeLabel.equals(enrichmentCrack1LastPoint.getLabel())) {
          if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
              .equals(label + "-crackEnrModeILastP-" + dof1)
              && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
                  .equals(label + "-crackEnrModeILastP-" + dof2)) {
            newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
          }
        }

        if (enrichmentTypeLabel.equals(enrichmentCrack2LastPoint.getLabel())) {
          if (!currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
              .equals(label + "-crackEnrModeIILastP-" + dof1)
              && !currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k)
                  .equals(label + "-crackEnrModeIILastP-" + dof2)) {
            newDofLabel.addPointValue(currentNode.getNodeValues(Node.DOF_LABELS).getStringPointValue().get(k));
          }
        }

      }

      currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);

      for (int k = 0; k < newDofLabel.getSize(); k++) {
        stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
      }
      currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

      BooleanPointValues newRestraints = new BooleanPointValues();
      for (int k = 0; k < newDofLabel.getSize(); k++) {
        newRestraints.addPointValue(false);
      }
      currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);

      DoublePointValues newDoublePointValues = new DoublePointValues();
      for (int j = 0; j < newDofLabel.getSize(); j++) {
        newDoublePointValues.addPointValue(0.0);
      }

      // Includes mass if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        currentNode.setNodeValues(Node.COEFFICIENTS_A, newDoublePointValues);
      }

      // Includes damping if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        currentNode.setNodeValues(Node.COEFFICIENTS_B, newDoublePointValues);
      }

      // Includes spring if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        currentNode.setNodeValues(Node.COEFFICIENTS_C, newDoublePointValues);
      }

      // Includes pre state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.PRE_STATE_VARIABLE, newDoublePointValues);
      }

      // Includes element pre state variable if the node requires this
      // information.
      if (currentNode.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        currentNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, newDoublePointValues);
      }

      // Includes pre derived state variable if the node requires this
      // information.
      if (currentNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, newDoublePointValues);
      }

      // Includes derived state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.DERIVED_STATE_VARIABLE, newDoublePointValues);
      }

      // Includes second derived state variable if the node requires this
      // information.
      if (currentNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, newDoublePointValues);
      }

      // Includes unknown dual variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        currentNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, newDoublePointValues);
      }
    }

  }

  // Karla doutorado

  /**
   * A method to calculate the SIFs and return the status of crack propagation and
   * its required parameters.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param crackTip         The crack tip for witch the SIFs will be evaluated
   * @param theta0           The crack tip angle before the propagation is
   *                         evaluated
   * @param firstOrLastPoint 1 for single crack tip and 2 for double crack tip
   * @return ArrayList<Double> The first term represents the propagation status
   *         (1.0 for propagation occurrence and 0.0 otherwise) and the second
   *         term is the new direction angle.
   *//*
      * public ArrayList<Double> getCrackPropagationStatus(IPoint3d crackTip, double
      * theta0, int firstOrLastPoint) { ArrayList<Double> crackPropagationData = new
      * ArrayList<Double>(); double canPropagate = 0; double theta = 0; double kI =
      * 0.0; double kII = 0.0; if (!this.isAdaptiveLocalModel) {
      * this.calculateStressIntensityFactors(); } if (firstOrLastPoint == 1) { kI =
      * this.sifsFirstCrackTip.get(0); kII = this.sifsFirstCrackTip.get(1); } else {
      * if (firstOrLastPoint == 2) { kI = this.sifsSecondCrackTip.get(0); kII =
      * this.sifsSecondCrackTip.get(1); } } double kC =
      * this.model.getMaterialsList().get(0).getMaterialValues(Material.
      * FRACTURE_TOUGHNESS); // The change in direction angle is limited 15 degrees
      * double deltaThetaLimit = Math.toRadians(15); String pointName = ""; if
      * (firstOrLastPoint == 1) { pointName = "First CrackTip Point"; } else if
      * (firstOrLastPoint == 2) { pointName = "Last CrackTip Point"; } if
      * (this.fractureMode == 1 || this.fractureMode == 2 || this.fractureMode == 3)
      * { System.out.println("\n \n ----- SIFs evaluated  for discontinuity " +
      * this.getLabel() + " -----"); System.out.println("Mode " +
      * Integer.toString(this.fractureMode) + " SIF of the \"" + pointName + ":  " +
      * kI); if (Math.abs(kI) >= kC) { canPropagate = 1; } if (this.fractureMode ==
      * 1) { // Having the same theta for the mode I theta = theta0; } else { //
      * Falta completar aqui! -GMF } crackPropagationData.add(canPropagate);
      * crackPropagationData.add(theta); } else if (this.fractureMode == 4) { //
      * Modes I and II
      * System.out.println("\n \n ----- SIFs evaluated for discontinuity " +
      * this.getLabel() + " -----"); System.out.println("\nMode I SIF of " +
      * pointName + ":  " + kI); System.out.println("Mode II SIF of " + pointName +
      * ":  " + kII); if ((Math.pow(kI, 2) + Math.pow(kII, 2)) >= Math.pow(kC, 2)) {
      * canPropagate = 1; double ratio = kII / kI; double a = -2.0 * (ratio); double
      * b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio); theta = 2.0 * Math.atan2(a,
      * b); if (firstOrLastPoint == 1) { theta = theta + this.firstTheta0; } else if
      * (firstOrLastPoint == 2) { theta = theta + this.lastTheta0; } if (theta > (2 *
      * Math.PI)) { double value = theta % (2 * Math.PI); theta = value * (2 *
      * Math.PI); value = theta % (2 * Math.PI); theta = value * (2 * Math.PI); } if
      * (firstOrLastPoint == 1) { if (Math.abs(this.firstTheta0 - theta) >
      * deltaThetaLimit) { if (this.firstTheta0 >= 0) { if (theta > this.firstTheta0)
      * { theta = this.firstTheta0 + deltaThetaLimit; } else if (theta <
      * this.firstTheta0) { theta = this.firstTheta0 - deltaThetaLimit; } } else { if
      * (theta > this.firstTheta0) { theta = this.firstTheta0 + deltaThetaLimit; }
      * else if (theta < this.firstTheta0) { theta = this.firstTheta0 -
      * deltaThetaLimit; } } } } else if (firstOrLastPoint == 2) { if
      * (Math.abs(this.lastTheta0 - theta) > deltaThetaLimit) { if (this.lastTheta0
      * >= 0) { if (theta > this.lastTheta0) { theta = this.lastTheta0 +
      * deltaThetaLimit; } else if (theta < this.lastTheta0) { theta =
      * this.lastTheta0 - deltaThetaLimit; } } else { if (theta > this.lastTheta0) {
      * theta = this.lastTheta0 + deltaThetaLimit; } else if (theta <
      * this.lastTheta0) { theta = this.lastTheta0 - deltaThetaLimit; } } } }
      * System.out.println("\nTheta (degrees) of " + pointName + ":  " +
      * Math.toDegrees(theta)); crackPropagationData.add(canPropagate);
      * crackPropagationData.add(theta); } else { // No propagation
      * crackPropagationData.add(canPropagate); theta = theta0; } } // Updates the
      * first and last crack tips of this class if (firstOrLastPoint == 1) {
      * this.nextFirstTheta = theta; } else if (firstOrLastPoint == 2) {
      * this.nextLastTheta = theta; } return crackPropagationData; }
      */

  public ArrayList<Double> getCrackPropagationStatus(IPoint3d crackTip, double theta0, int firstOrLastPoint) {

    boolean crackPropagationCalculationOn = true;

    ArrayList<Double> crackPropagationData = new ArrayList<Double>();
    NewStressIntensityFactors interactionIntegral;
    double canPropagate = 0;
    double theta = 0;
    double k_I = 0;
    double k_II = 0;
    // double kC =
    // this.model.getMaterialsList().get(0).getMaterialValues(Material.FRACTURE_TOUGHNESS);

    Model evaluationModel = this.getModel();

    if (this.evaluationModel.equals("Global")) {
      evaluationModel = this.globalModel;

    } else if (this.evaluationModel.equals("Local")) {
      evaluationModel = this.model;
    }

    // The change in direction angle is limited 15 degrees
    double deltaThetaLimit = Math.toRadians(15);

    String pointName = "";
    if (firstOrLastPoint == 1) {

      pointName = "First CrackTip Point";

    } else if (firstOrLastPoint == 2) {

      pointName = "Last CrackTip Point";
    }

    if (this.fractureMode == 1 || this.fractureMode == 2 || this.fractureMode == 3) {

      int[] fracModes = { this.fractureMode };

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
          evaluationModel);

      k_I = interactionIntegral.getInteractionIntegral().get(this.fractureMode - 1);

      System.out.println("\n \n ----- SIFs evaluated in the " + this.evaluationModel + " Model -----");

      System.out.println("Mode " + Integer.toString(this.fractureMode) + " SIF of the \"" + pointName + ":  " + k_I);

      // if (Math.abs(k_I) >= kC) {
      // canPropagate = 1;
      // }

      if (this.fractureMode == 1) {
        // Having the same theta for the mode I
        theta = theta0;
      } else {

        // Falta completar aqui! -GMF
      }

      crackPropagationData.add(canPropagate);
      crackPropagationData.add(theta);

    } else if (this.fractureMode == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };

      // interactionIntegral = new NewStressIntensityFactors(crackTip, theta0,
      // this.integralRadiusMultiplier, fracModes,
      // evaluationModel, crackPropagationCalculationOn);

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
          evaluationModel);

      // ArrayList<Double> num = interactionIntegral.getInteractionIntegral();

      k_I = interactionIntegral.getInteractionIntegral().get(0);

      k_II = interactionIntegral.getInteractionIntegral().get(1);

      System.out.println("\n \n ----- SIFs evaluated in the " + this.evaluationModel + " Model -----");

      System.out.println("\nMode I SIF of the " + pointName + ":  " + k_I);

      System.out.println("Mode II SIF of the " + pointName + ":  " + k_II);

      // if ((Math.pow(k_I, 2) + Math.pow(k_II, 2)) >= Math.pow(kC, 2)) {

      canPropagate = 1;

      double ratio = k_II / k_I;
      double a = -2.0 * (ratio);
      double b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

      theta = 2.0 * Math.atan2(a, b);

      if (firstOrLastPoint == 1) {
        theta = theta + this.firstTheta0;

      } else if (firstOrLastPoint == 2) {
        theta = theta + this.lastTheta0;

      }

      if (theta > (2 * Math.PI)) {
        double value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
        value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
      }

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

      System.out.println("\nTheta (degrees) of the \"" + pointName + ": " + Math.toDegrees(theta));

      crackPropagationData.add(canPropagate);
      crackPropagationData.add(theta);

    } else {

      // No propagation
      crackPropagationData.add(canPropagate);
      theta = theta0;
    }

    // }

    // Updates the first and last crack tips of this class

    if (firstOrLastPoint == 1) {
      this.firstTheta0 = theta;
    } else if (firstOrLastPoint == 2) {
      this.lastTheta0 = theta;
    }

    crackPropagationCalculationOn = false;

    return crackPropagationData;
  }

  public ArrayList<Double> getCrackPropagationStatus2(double KI, double KII, double theta0, int firstOrLastPoint) {

    boolean crackPropagationCalculationOn = true;

    ArrayList<Double> crackPropagationData = new ArrayList<Double>();
    NewStressIntensityFactors interactionIntegral;
    double canPropagate = 0;
    double theta = 0;
    double k_I = 0;
    double k_II = 0;
    // double kC =
    // this.model.getMaterialsList().get(0).getMaterialValues(Material.FRACTURE_TOUGHNESS);

    Model evaluationModel = this.getModel();

    if (this.evaluationModel.equals("Global")) {
      evaluationModel = this.globalModel;

    } else if (this.evaluationModel.equals("Local")) {
      evaluationModel = this.model;
    }

    // The change in direction angle is limited 15 degrees
    double deltaThetaLimit = Math.toRadians(15);

    String pointName = "";
    if (firstOrLastPoint == 1) {

      pointName = "First CrackTip Point";

    } else if (firstOrLastPoint == 2) {

      pointName = "Last CrackTip Point";
    }

    if (this.fractureMode == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };

      k_I = KI;

      k_II = KII;

      System.out.println("\n \n ----- SIFs evaluated in the " + this.evaluationModel + " Model -----");

      System.out.println("\nMode I SIF of the " + pointName + ":  " + k_I);

      System.out.println("Mode II SIF of the " + pointName + ":  " + k_II);

      canPropagate = 1;

      double ratio = k_II / k_I;
      double a = -2.0 * (ratio);
      double b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

      theta = 2.0 * Math.atan2(a, b);

      if (firstOrLastPoint == 1) {
        theta = theta + this.firstTheta0;

      } else if (firstOrLastPoint == 2) {
        theta = theta + this.lastTheta0;

      }

      if (theta > (2 * Math.PI)) {
        double value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
        value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
      }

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

      System.out.println("\nTheta (degrees) of the \"" + pointName + ": " + Math.toDegrees(theta));

      crackPropagationData.add(canPropagate);
      crackPropagationData.add(theta);

    } else {

      // No propagation
      crackPropagationData.add(canPropagate);
      theta = theta0;
    }

    // }

    // Updates the first and last crack tips of this class

    if (firstOrLastPoint == 1) {
      this.firstTheta0 = theta;

      // karla doutorado
      this.nextFirstTheta = theta;
      // karla doutorado
    } else if (firstOrLastPoint == 2) {
      // karla doutorado
      this.nextLastTheta = theta;
      // karla doutorado
      this.lastTheta0 = theta;
    }

    crackPropagationCalculationOn = false;

    return crackPropagationData;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

  // karla doutorado

  /**
   * Checks if a node can be enriched by Heaviside or must neglected during
   * enrichment process, accoriding to Dolbow (1999) criterion.
   * 
   * @see Section 5.2.1.3 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Elment Method"
   *      - Malekan 2017.
   * @author Mohammad Malekan
   * @param node   The node to be checked
   * @param pointA The first point of the discontinuity in the element
   * @param pointB The second point of the discontinuity in the element
   * @return true if the node is enrichabe with Heaviside funcion
   */
  public boolean isEnrichableNode(Node node, IPoint3d pointA, IPoint3d pointB) {

    boolean isEnrichable = true;

    double tolerance = 1e-4;

    // Find cloud of elements for current node
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();

    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(node.getX(), node.getY()), element.getVertices())) {
        listOfElement.add(element);
      }
    } // end of "find cloud of elements for current node"

    double oneSidePercentage = 0;
    double theOtherSidePercentage = 0;

    // follow this if crack line in inclined
    // if((pointB.getY() != pointA.getY()) && (pointB.getX() != pointA.getX()))
    // {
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
   * Returns the area of the element.
   * 
   * @author Mohammad Malekan
   * @param e The element
   * @return The area of this Element.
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

  /**
   * This method adds new enrichments to the nodes selected to represent the
   * discontinuity.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @param nodesToBeEnrichedWithHeaviside                 Nodes that will receive
   *                                                       the discontinuous
   *                                                       enrichment
   * @param nodesToBeEnrichedWithCrackEnrichmentFirstPoint Nodes that will receive
   *                                                       the Crack Enrichments
   *                                                       related to the first
   *                                                       crack tip point
   * @param nodesToBeEnrichedWithCrackEnrichmentLastPoint  Nodes that will receive
   *                                                       the Crack Enrichments
   *                                                       related to the last
   *                                                       crack tip point
   */
  public void enrichingNodes(ArrayList<Node> nodesToBeEnrichedWithHeaviside,
      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentFirstPoint,
      ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentLastPoint) {

    // Prints the enriched nodes:

    System.out.println("\nNodes enriched with Heaviside function:" + nodesToBeEnrichedWithHeaviside.size());
    for (Node node : nodesToBeEnrichedWithHeaviside) {
      System.out.println(node.getLabel());
    }
    if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.size() != 0) {
      System.out.println("\nNodes enriched with Crack Enrichment functions - first crack tip point:" + nodesToBeEnrichedWithCrackEnrichmentFirstPoint.size());
      for (Node node : nodesToBeEnrichedWithCrackEnrichmentFirstPoint) {
        System.out.println(node.getLabel());
      }
    }

    if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.size() != 0) {
      System.out.println("\nNodes enriched with Crack Enrichment functions - last crack tip point:" + nodesToBeEnrichedWithCrackEnrichmentLastPoint.size());
      for (Node node : nodesToBeEnrichedWithCrackEnrichmentLastPoint) {
        System.out.println(node.getLabel());
      }
    }

    EnrichmentType enrichmentDiscontinuous = null;
    EnrichmentType enrichmentCrack1FirstPoint = null;
    EnrichmentType enrichmentCrack2FirstPoint = null;
    EnrichmentType enrichmentCrack1LastPoint = null;
    EnrichmentType enrichmentCrack2LastPoint = null;

    if (this.stableEnrichmentStrategy) {
      enrichmentDiscontinuous = this.stableEnrichmentDiscontinuous;
      enrichmentCrack1FirstPoint = this.stableEnrichmentCrack1FirstPoint;
      enrichmentCrack2FirstPoint = this.stableEnrichmentCrack2FirstPoint;
      enrichmentCrack1LastPoint = this.stableEnrichmentCrack1LastPoint;
      enrichmentCrack2LastPoint = this.stableEnrichmentCrack2LastPoint;

    } else {
      enrichmentDiscontinuous = this.enrichmentDiscontinuous;
      enrichmentCrack1FirstPoint = this.enrichmentCrack1FirstPoint;
      enrichmentCrack2FirstPoint = this.enrichmentCrack2FirstPoint;
      enrichmentCrack1LastPoint = this.enrichmentCrack1LastPoint;
      enrichmentCrack2LastPoint = this.enrichmentCrack2LastPoint;

    }

    ArrayList<String> dofLabels = elements.get(0).getAnalysisModel().getDofLabels().getPointValue();

    // 1) For Heaviside Enrichment:

    for (int i = 0; i < nodesToBeEnrichedWithHeaviside.size(); i++) {
      // Assigns Heaviside enrichment.

      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedWithHeaviside.get(i)
            .getNodeValues().get(Node.ENRICHMENT_TYPE);

        // Se o nó já tiver Heaviside, tiro para colocar um novo
        for (EnrichmentType enrichmentType : previousEnrichment) {
          // if
          // (!EnrichmentType.getNameOfInstance(enrichmentType).equals(DiscontinuousEnrichment.class.getSimpleName()))
          // {
          newEnrichment.add(enrichmentType);
          // }

        }
        newEnrichment.add(enrichmentDiscontinuous);

        nodesToBeEnrichedWithHeaviside.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentDiscontinuous);
        nodesToBeEnrichedWithHeaviside.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Heaviside enrichment.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.DOF_LABELS))
              .addPointValue(label + "-discEnr-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-discEnr-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithHeaviside.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);
      }

      // Includes restraint relating to Heaviside enrichment.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.RESTRAINTS))
              .addPointValue(
                  ((BooleanPointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.RESTRAINTS))
                      .getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Heaviside enrichment, if the node requires
      // this
      // information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.COEFFICIENTS_C))
              .addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Heaviside enrichment, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes state variable relating to Heaviside enrichment, if the node
      // requires this
      // information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Heaviside enrichment, if
      // the node requires this
      // information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Heaviside
      // enrichment, if the node
      // requires this information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues()
              .get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Heaviside enrichment, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithHeaviside.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithHeaviside.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE))
              .addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Heaviside enrichment, if the node
      // requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedWithHeaviside.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithHeaviside.get(i))
                .addPointValue(0.0);
          }
        }
      }
      // End of loop over Heaviside enrichment
    }

    // 2) For Crack Enrichment Mode I, first Point:

    for (int i = 0; i < nodesToBeEnrichedWithCrackEnrichmentFirstPoint.size(); i++) {

      // Assigns Crack Enrichment Mode I

      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedWithCrackEnrichmentFirstPoint
            .get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack1FirstPoint);

        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack1FirstPoint);
        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.DOF_LABELS)).addPointValue(label + "-crackEnrModeIFirstP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(label + "-crackEnrModeIFirstP-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
                  .get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode I, if the node
      // requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode I, if the node
      // requires this information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i)
          .nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Crack Enrichment Mode I, if the node
      // requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues()
            .containsKey(nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i))
                .addPointValue(0.0);
          }
        }
      }
      // End of loop over Crack Enrichment Mode I
    }

    // 3) For Crack Enrichment Mode II, first Point

    for (int i = 0; i < nodesToBeEnrichedWithCrackEnrichmentFirstPoint.size(); i++) {

      // Assigns Crack Enrichment Mode II

      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedWithCrackEnrichmentFirstPoint
            .get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack2FirstPoint);

        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack2FirstPoint);
        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.DOF_LABELS)).addPointValue(label + "-crackEnrModeIIFirstP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDoFLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDoFLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDoFLabels.addPointValue(label + "-crackEnrModeIIFirstP-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDoFLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode II
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
                  .get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode II, if the node
      // requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode II, if
      // the node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode II, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode II,
      // if the node requires
      // this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode II, if the node
      // requires this information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i)
          .nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode II, if
      // the node requires
      // this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i).getNodeValues()
              .get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Crack Enrichment Mode II, if the node
      // requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues()
            .containsKey(nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithCrackEnrichmentFirstPoint.get(i))
                .addPointValue(0.0);
          }
        }
      }
      // End of loop over Crack Enrichment Mode II
    }

    // 4) For Crack Enrichment Mode I, last Point:

    for (int i = 0; i < nodesToBeEnrichedWithCrackEnrichmentLastPoint.size(); i++) {

      // Assigns Crack Enrichment Mode I

      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedWithCrackEnrichmentLastPoint
            .get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack1LastPoint);
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);

      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack1LastPoint);
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.DOF_LABELS)).addPointValue(label + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-crackEnrModeILastP-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
                  .get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode I, if the node
      // requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode I, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode I, if the node
      // requires this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i)
          .nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode I, if
      // the node requires
      // this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Crack Enrichment Mode I, if the node
      // requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues()
            .containsKey(nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i))
                .addPointValue(0.0);
          }
        }
      }
      // End of loop over Crack Enrichment Mode I
    }

    // 5) For Crack Enrichment Mode II, last Point

    for (int i = 0; i < nodesToBeEnrichedWithCrackEnrichmentLastPoint.size(); i++) {

      // Assigns Crack Enrichment Mode II

      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {

        ArrayList<EnrichmentType> newEnrichment = new ArrayList<EnrichmentType>();

        ArrayList<EnrichmentType> previousEnrichment = (ArrayList<EnrichmentType>) nodesToBeEnrichedWithCrackEnrichmentLastPoint
            .get(i).getNodeValues().get(Node.ENRICHMENT_TYPE);

        for (EnrichmentType enrichmentType : previousEnrichment) {
          newEnrichment.add(enrichmentType);

        }
        newEnrichment.add(enrichmentCrack2LastPoint);
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, newEnrichment);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrack2LastPoint);
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }

      // Includes DOFLabels relating to Crack Enrichment Mode I
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.DOF_LABELS)).addPointValue(label + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
      } else {
        StringPointValues spvDofLabels = new StringPointValues();
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(dofLabels.get(j));
        }
        for (int j = 0; j < dofLabels.size(); j++) {
          spvDofLabels.addPointValue(label + "-crackEnrModeIILastP-" + dofLabels.get(j));
        }
        nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDofLabels);
      }

      // Includes restraint relating to Crack Enrichment Mode II
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          // ((BooleanPointValues)
          // nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.RESTRAINTS))
              .addPointValue(((BooleanPointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
                  .get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }

      // Includes spring relating to Crack Enrichment Mode II, if the node
      // requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }

      // Includes pre state variable relating to Crack Enrichment Mode II, if
      // the node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes state variable relating to Crack Enrichment Mode II, if the
      // node requires this
      // information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes derived state variable relating to Crack Enrichment Mode II,
      // if the node requires
      // this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes second derived state variable relating to Crack Enrichment
      // Mode II, if the node
      // requires this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i)
          .nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes unknown dual variable relating to Crack Enrichment Mode II, if
      // the node requires
      // this information.
      if (nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dofLabels.size(); j++) {
          ((DoublePointValues) nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i).getNodeValues()
              .get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }

      // Includes nodal loads relating to Crack Enrichment Mode II, if the node
      // requires this
      // information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues()
            .containsKey(nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i))) {
          for (int k = 0; k < dofLabels.size(); k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedWithCrackEnrichmentLastPoint.get(i))
                .addPointValue(0.0);
          }
        }
      }
      // End of loop over Crack Enrichment Mode II
    }

  }

  /**
   * Returns all points of this discontinuity.
   * 
   * @author Leandro Lopes - modified by Gabriela Fonseca
   * @return All points, sequentially, defining this discontinuity (first point up
   *         to the last point).
   */
  public ArrayList<IPoint3d> getAllPoints() {
    ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();
    // IPoint3d currentPoint = firstPoint;
    // boolean isLastPoint = false;

    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      IPoint3d point1 = (IPoint3d) elemDiscontinuity.get(i)
          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
      IPoint3d point2 = (IPoint3d) elemDiscontinuity.get(i)
          .getElementValues(label + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);

      if (!allPoints.contains(point1)) {
        allPoints.add(point1);
      }

      if (!allPoints.contains(point2)) {
        allPoints.add(point2);
      }
    }

    // do {
    // allPoints.add(currentPoint);
    // for (int i = 0; i < elemDiscontinuity.size(); i++) {
    // if (((IPoint3d) elemDiscontinuity.get(i)
    // .getElementValues(label + "-" +
    // NewLefmCrackGrowthByGfem.ELM_FIRST_POINT)).isTheSame(currentPoint)) {
    // currentPoint = (IPoint3d) elemDiscontinuity.get(i)
    // .getElementValues(label + "-" +
    // NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
    // if (currentPoint.isTheSame(lastPoint)) {
    // allPoints.add(currentPoint);
    // isLastPoint = true;
    // }
    // break;
    // }
    // }
    // } while (!isLastPoint);

    return allPoints;
  }

  public void calculateStressIntensityFactors() {

    ArrayList<Double> sifsFirstTip = new ArrayList<Double>();
    ArrayList<Double> sifsSecondTip = new ArrayList<Double>();

    IPoint3d crackTip = new IPoint3d();
    double theta0 = 0.0;

    NewStressIntensityFactors interactionIntegral;

    double kI = 0.0;
    double kII = 0.0;

    Model evaluationModel = new GFemModel();

    /*
     * if (this.evaluationModel.equals("Global")) { evaluationModel =
     * this.globalModel;
     * 
     * } else if (this.evaluationModel.equals("Local")) { evaluationModel =
     * this.model; }
     */

    if (((GFemElement) this.getModel().getElementsList().get(0)).isStep3()) {
      evaluationModel = this.globalModel;
    } else {
      evaluationModel = this.model;
    }

    // Single Crack Tip:

    crackTip = this.lastPoint;
    theta0 = this.lastTheta0;

    if (this.fractureMode == 1) {

      int[] fracModes = { this.fractureMode };

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
          evaluationModel);

      kI = interactionIntegral.getInteractionIntegral().get(this.fractureMode - 1);
      kII = 0.0;

      sifsSecondTip.add(kI);
      sifsSecondTip.add(kII);

    } else if (this.fractureMode == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };

      System.out.println("New SIFs: - crack tip = " + crackTip.getX() + ", " + crackTip.getY());

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
          evaluationModel);

      kI = interactionIntegral.getInteractionIntegral().get(0);

      System.out.println("KI: " + kI);

      kII = interactionIntegral.getInteractionIntegral().get(1);

      System.out.println("KII: " + kII);

      sifsSecondTip.add(kI);
      sifsSecondTip.add(kII);
    }

    this.sifsSecondCrackTip = sifsSecondTip;

    // Double Crack tip:

    if (this.SingleOrDoubleCrackTip == 2) {

      crackTip = this.firstPoint;
      theta0 = this.firstTheta0;

      if (this.fractureMode == 1) {

        int[] fracModes = { this.fractureMode };

        interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
            evaluationModel);

        kI = interactionIntegral.getInteractionIntegral().get(this.fractureMode - 1);
        kII = 0.0;

        sifsFirstTip.add(kI);
        sifsFirstTip.add(kII);

      } else if (this.fractureMode == 4) {
        // Modes I and II

        int[] fracModes = { 1, 2 };

        System.out.println("New SIFs: - crack tip = " + crackTip.getX() + ", " + crackTip.getY());

        interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.integralRadiusMultiplier, fracModes,
            evaluationModel);

        kI = interactionIntegral.getInteractionIntegral().get(0);

        System.out.println("KI: " + kI);

        kII = interactionIntegral.getInteractionIntegral().get(1);

        System.out.println("KII: " + kII);

        sifsFirstTip.add(kI);
        sifsFirstTip.add(kII);
      }
      this.sifsFirstCrackTip = sifsFirstTip;

    }

  }

  // Karla doutorado
  public boolean isGeometricalEnrichment() {
    return geometricalEnrichment;
  }
  // Karla doutorado

  // Karla doutorado

  // ## BEGIN GETTERS AND SETTERS #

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

  public NewStressIntensityFactors getInteracIntegral() {
    return interacIntegral;
  }

  public void setInteracIntegral(NewStressIntensityFactors interacIntegral) {
    this.interacIntegral = interacIntegral;
  }

  public double getFirstTheta0() {
    return this.firstTheta0;
  }

  public void setFirstTheta0(double theta0) {
    this.firstTheta0 = theta0;
  }

  public double getLastTheta0() {
    return this.lastTheta0;
  }

  public void setLastTheta0(double theta0) {
    this.lastTheta0 = theta0;
  }

  public int getFractureMode() {
    return this.fractureMode;
  }

  public void setFractureMode(int fracMode) {
    this.fractureMode = fracMode;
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

  public Model getGlobalModel() {
    return globalModel;
  }

  public void setGlobalModel(Model globalModel) {
    this.globalModel = globalModel;
  }

  public String getEvaluationModel() {
    return evaluationModel;
  }

  public void setEvaluationModel(String evaluationModel) {
    this.evaluationModel = evaluationModel;
  }

  public boolean isAdaptiveLocalModel() {
    return isAdaptiveLocalModel;
  }

  public void setAdaptiveLocalModel(boolean isAdaptiveLocalModel) {
    this.isAdaptiveLocalModel = isAdaptiveLocalModel;
  }

  public boolean isLastCrack() {
    return isLastCrack;
  }

  public void setLastCrack(boolean isLastCrack) {
    this.isLastCrack = isLastCrack;
  }

  public IPoint3d getNextLastPoint() {
    return nextLastPoint;
  }

  public void setNextLastPoint(IPoint3d nextLastPoint) {
    this.nextLastPoint = nextLastPoint;
  }

  public double getNextLastTheta() {
    return nextLastTheta;
  }

  public void setNextLastTheta(double nextLastTheta) {
    this.nextLastTheta = nextLastTheta;
  }

  public IPoint3d getNextFirstPoint() {
    return nextFirstPoint;
  }

  public void setNextFirstPoint(IPoint3d nextFirstPoint) {
    this.nextFirstPoint = nextFirstPoint;
  }

  public double getNextFirstTheta() {
    return nextFirstTheta;
  }

  public void setNextFirstTheta(double nextFirstTheta) {
    this.nextFirstTheta = nextFirstTheta;
  }

  public boolean isInitialNotch() {
    return isInitialNotch;
  }

  public void setInitialNotch(boolean isInitialNotch) {
    this.isInitialNotch = isInitialNotch;
  }

  public boolean isDoubleCrackTipAnalysis() {
    return doubleCrackTipAnalysis;
  }

  public void setDoubleCrackTipAnalysis(boolean isDoubleCrackTipAnalysis) {
    this.doubleCrackTipAnalysis = isDoubleCrackTipAnalysis;
  }

  public ArrayList<Node> getEnrichedNodesByHeaviside() {
    return enrichedNodesByHeaviside;
  }

  public void setEnrichedNodesByHeaviside(ArrayList<Node> enrichedNodesByHeaviside) {
    this.enrichedNodesByHeaviside = enrichedNodesByHeaviside;
  }

  public boolean isStableEnrichmentStrategy() {
    return stableEnrichmentStrategy;
  }

  public void setStableEnrichmentStrategy(boolean stableEnrichmentStrategy) {
    this.stableEnrichmentStrategy = stableEnrichmentStrategy;
  }

  public ArrayList<Double> getSifsFirstCrackTip() {
    return sifsFirstCrackTip;
  }

  public void setSifsFirstCrackTip(ArrayList<Double> sifsFirstCrackTip) {
    this.sifsFirstCrackTip = sifsFirstCrackTip;
  }

  public ArrayList<Double> getSifsSecondCrackTip() {
    return sifsSecondCrackTip;
  }

  public void setSifsSecondCrackTip(ArrayList<Double> sifsSecondCrackTip) {
    this.sifsSecondCrackTip = sifsSecondCrackTip;
  }

  public ArrayList<Node> getEnrichedNodesByCrackEnrFirstPoint() {
    return enrichedNodesByCrackEnrFirstPoint;
  }

  public void setEnrichedNodesByCrackEnrFirstPoint(ArrayList<Node> enrichedNodesByCrackEnrFirstPoint) {
    this.enrichedNodesByCrackEnrFirstPoint = enrichedNodesByCrackEnrFirstPoint;
  }

  public ArrayList<Node> getEnrichedNodesByCrackEnrLastPoint() {
    return enrichedNodesByCrackEnrLastPoint;
  }

  public void setEnrichedNodesByCrackEnrLastPoint(ArrayList<Node> enrichedNodesByCrackEnrLastPoint) {
    this.enrichedNodesByCrackEnrLastPoint = enrichedNodesByCrackEnrLastPoint;
  }

  public StableEnrichmentType getStableEnrichmentDiscontinuous() {
    return stableEnrichmentDiscontinuous;
  }

  public void setStableEnrichmentDiscontinuous(StableEnrichmentType stableEnrichmentDiscontinuous) {
    this.stableEnrichmentDiscontinuous = stableEnrichmentDiscontinuous;
  }

  public StableEnrichmentType getStableEnrichmentCrack1LastPoint() {
    return stableEnrichmentCrack1LastPoint;
  }

  public void setStableEnrichmentCrack1LastPoint(StableEnrichmentType stableEnrichmentCrack1LastPoint) {
    this.stableEnrichmentCrack1LastPoint = stableEnrichmentCrack1LastPoint;
  }

  public StableEnrichmentType getStableEnrichmentCrack2LastPoint() {
    return stableEnrichmentCrack2LastPoint;
  }

  public void setStableEnrichmentCrack2LastPoint(StableEnrichmentType stableEnrichmentCrack2LastPoint) {
    this.stableEnrichmentCrack2LastPoint = stableEnrichmentCrack2LastPoint;
  }

  public StableEnrichmentType getStableEnrichmentCrack1FirstPoint() {
    return stableEnrichmentCrack1FirstPoint;
  }

  public void setStableEnrichmentCrack1FirstPoint(StableEnrichmentType stableEnrichmentCrack1FirstPoint) {
    this.stableEnrichmentCrack1FirstPoint = stableEnrichmentCrack1FirstPoint;
  }

  public StableEnrichmentType getStableEnrichmentCrack2FirstPoint() {
    return stableEnrichmentCrack2FirstPoint;
  }

  public void setStableEnrichmentCrack2FirstPoint(StableEnrichmentType stableEnrichmentCrack2FirstPoint) {
    this.stableEnrichmentCrack2FirstPoint = stableEnrichmentCrack2FirstPoint;
  }

  public DiscontinuousEnrichment getEnrichmentDiscontinuous() {
    return enrichmentDiscontinuous;
  }

  public void setEnrichmentDiscontinuous(DiscontinuousEnrichment enrichmentDiscontinuous) {
    this.enrichmentDiscontinuous = enrichmentDiscontinuous;
  }

  public CrackEnrichmentMode1 getEnrichmentCrack1LastPoint() {
    return enrichmentCrack1LastPoint;
  }

  public void setEnrichmentCrack1LastPoint(CrackEnrichmentMode1 enrichmentCrack1LastPoint) {
    this.enrichmentCrack1LastPoint = enrichmentCrack1LastPoint;
  }

  public CrackEnrichmentMode2 getEnrichmentCrack2LastPoint() {
    return enrichmentCrack2LastPoint;
  }

  public void setEnrichmentCrack2LastPoint(CrackEnrichmentMode2 enrichmentCrack2LastPoint) {
    this.enrichmentCrack2LastPoint = enrichmentCrack2LastPoint;
  }

  public CrackEnrichmentMode1 getEnrichmentCrack1FirstPoint() {
    return enrichmentCrack1FirstPoint;
  }

  public void setEnrichmentCrack1FirstPoint(CrackEnrichmentMode1 enrichmentCrack1FirstPoint) {
    this.enrichmentCrack1FirstPoint = enrichmentCrack1FirstPoint;
  }

  public CrackEnrichmentMode2 getEnrichmentCrack2FirstPoint() {
    return enrichmentCrack2FirstPoint;
  }

  public void setEnrichmentCrack2FirstPoint(CrackEnrichmentMode2 enrichmentCrack2FirstPoint) {
    this.enrichmentCrack2FirstPoint = enrichmentCrack2FirstPoint;
  }

  public boolean isFirstPointPropagateStatus() {
    return firstPointPropagateStatus;
  }

  public void setFirstPointPropagateStatus(boolean firstPointPropagateStatus) {
    this.firstPointPropagateStatus = firstPointPropagateStatus;
  }

  public boolean isLastPointPropagateStatus() {
    return lastPointPropagateStatus;
  }

  public void setLastPointPropagateStatus(boolean lastPointPropagateStatus) {
    this.lastPointPropagateStatus = lastPointPropagateStatus;
  }

  public boolean isFirstElemOnOuterBoundary() {
    return isFirstElemOnOuterBoundary;
  }

  public void setFirstElemOnOuterBoundary(boolean isFirstElemOnOuterBoundary) {
    this.isFirstElemOnOuterBoundary = isFirstElemOnOuterBoundary;
  }

  public boolean isLastElemOnOuterBoundary() {
    return isLastElemOnOuterBoundary;
  }

  public void setLastElemOnOuterBoundary(boolean isLastElemOnOuterBoundary) {
    this.isLastElemOnOuterBoundary = isLastElemOnOuterBoundary;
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

  public ArrayList<IPoint3d> getAllFirstPoints() {
    return allFirstPoints;
  }

  public void setAllFirstPoints(ArrayList<IPoint3d> allFirstPoints) {
    this.allFirstPoints = allFirstPoints;
  }

  public ArrayList<IPoint3d> getAllLastPoints() {
    return allLastPoints;
  }

  public void setAllLastPoints(ArrayList<IPoint3d> allLastPoints) {
    this.allLastPoints = allLastPoints;
  }

  // ## END GETTERS AND SETTERS #
}