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

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.GFemReissnerMindlinPlate;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CrackingConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.computeInteractionIntegral;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.stressMethod;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentModeI;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.CrackEnrichmentModeII;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.NearTipEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.PolynomialEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing a crack growth procedure by GFEM.
 * It is written according to DiscontinuityByGFEM class.
 * 
 * @author Mohammad Malekan, Leandro Lopes, Felicio Barros
 * @since June 2016, last modified March 2017
 */
public class LEFMcrackGrowthByGfem {
  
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
  
  /** The near tip enrichment. */
  private NearTipEnrichment enrichmentNearTip = new NearTipEnrichment();
  
  /** Polynomial enrichment */
  private PolynomialEnrichment enrichmentPoly = new PolynomialEnrichment();
  
  /** The crack enrichment for mode I. */
  private CrackEnrichmentModeI enrichmentCrackI = new CrackEnrichmentModeI();
  private CrackEnrichmentModeII enrichmentCrackII = new CrackEnrichmentModeII();
  
  /** If first point is also a crack tip */
  private NearTipEnrichment enrichmentNearTipFirstP = new NearTipEnrichment();
  private CrackEnrichmentModeI enrichmentCrackIFirstP = new CrackEnrichmentModeI();
  private CrackEnrichmentModeII enrichmentCrackIFirstP_II = new CrackEnrichmentModeII();
  
  /** The Model. */
  private Model model;
  
  /** Model's Elements list. */
  private ArrayList<Element> elements;
  
  /** List of elements that interact with this discontinuity. */
  private ArrayList<Element> elemDiscontinuity = new ArrayList<Element>();    
  
  /** List of enriched nodes to represent this discontinuity by 
   * enriching them via Heaviside enrichment function(Discontinuous enrichment). */
  private ArrayList<Node> enrichedNodesByHeaviside = new ArrayList<Node>();
  
  /** List of enriched nodes to be enriched by via near tip enrichment function 
   * in order to capture the crackTip stress gradiants. */
  private ArrayList<Node> enrichedNodesByNearTipFuncFirstPoint = new ArrayList<Node>();
  
  /** List of enriched nodes to be enriched by via near tip enrichment function 
   * in order to capture the crackTip stress gradiants. */
  private ArrayList<Node> enrichedNodesByNearTipFuncLastPoint = new ArrayList<Node>();
  
  /** List of enriched nodes to be enriched by via crack enrichment function 
   * in order to capture the crackTip stress gradiants. */
  private ArrayList<Node> enrichedNodesByCrackEnrFirstPoint = new ArrayList<Node>();
  
  /** List of enriched nodes to be enriched by via crack enrichment function 
   * in order to capture the crackTip stress gradiants. */
  private ArrayList<Node> enrichedNodesByCrackEnrLastPoint = new ArrayList<Node>();
  
  /** List of enriched nodes to be enriched by via polynomial enrichment function. */
  private ArrayList<Node> enrichedNodesByPolyFunction = new ArrayList<Node>();
  
  /** The discrete constitutive model. **/
  private CrackingConstModel discreteConstitutiveModel = new CohesiveCrackConstModel();
  
  /* The keys */
  /** The first point of discontinuity in the element. */
  public static final String ELM_FIRST_POINT = "ELM_FIRST_POINT";
  
  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT = "ELM_SECOND_POINT";
  
  public static final String ELM_FIRST_POINT_INTERNAL = "ELM_FIRST_POINT_INTERNAL_";
  
  /** The second point of discontinuity in the element. */
  public static final String ELM_SECOND_POINT_INTERNAL = "ELM_SECOND_POINT_INTERNAL_";
  
  private int intFirstPointCount = 0;
  private int intLastPointCount = 0;
  
  private boolean isFirstElemOnOuterBoundary = false;
  ElementLine FirstElemOnOuterBoundEdges;
  private boolean firstPointPropagateStatus = false;
  
  private boolean isLastElemOnOuterBoundary = false;
  ElementLine LastElemOnOuterBoundEdges;
  private boolean lastPointPropagateStatus = false;
  
  /**Required parameters for crackEnrichment class  */
  private double firstQ;
  private double firstTheta0;
  private double firstLambda;
  
  private double lastQ;
  private double lastTheta0;
  private double lastLambda;
  
  /** an array containing all first points/ last points. */
  private ArrayList<IPoint3d> allFirstPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> allLastPoints = new ArrayList<IPoint3d>();
  private ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();
  
  // For SIF calculation
  private stressMethod stressMethod;
  private computeInteractionIntegral interacIntegral;
  
  //Total Crack propagation length
  private double totalCrackLenghLast = 0;
  private double totalCrackLenghFirst = 0;
  
  /**
   * Defines the fracture mode.
   * 1: mode I
   * 2: mode II
   * 3: mode III
   * 4: mode I & II
   * 5: mode I & III
   * 6: mode II & III
   */
  private int fractureMode;
  
  private double integralRadiusMultiplier;
  
  /**
   * 1 for single crackTip
   * 2 for double crackTips
   */
  private int SingleOrDoubleCrackTip;
  
  private double crackIncrement;
  
  private int stepCounter = 0;
  
  /**
   * The default constructor of this Discontinuity.
   */ 
  public LEFMcrackGrowthByGfem() {
    
  }
  
  public void LEFMcrackGrowthData(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
  }
  
  /**
   * The constructor of a "linear" Discontinuity (Suitable to represent a notch).
   * @param firstPoint The first point of this linear Discontinuity (notch).
   * @param lastPoint The last point of this linear Discontinuity (notch).
   * @param label Discontinuity's label.
   * @param model The Model.
   */
  public LEFMcrackGrowthByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
    
    this.enrichmentDiscontinuous.setLabel(label + "-discEnr");
    this.enrichmentDiscontinuous.setDiscontinuity(this);
    
    if (this.SingleOrDoubleCrackTip == 1) {
      this.enrichmentCrackI.setLabel(label + "-crackModeIEnrP2");
      this.enrichmentCrackI.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      this.enrichmentCrackII.setLabel(label + "-crackModeIIEnrP2");
      this.enrichmentCrackII.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      
      this.enrichmentNearTip.setLabel(label + "-nearTipEnrP2");
      this.enrichmentNearTip.setDiscontinuity(this, this.lastPoint, this.lastTheta0);
      
    } else if (this.SingleOrDoubleCrackTip == 2) {
      this.enrichmentCrackIFirstP.setLabel(label + "-crackModeIEnrP1");
      this.enrichmentCrackIFirstP.setDiscontinuity(this, this.firstPoint, this.firstQ, this.firstLambda, this.firstTheta0);
      this.enrichmentCrackIFirstP_II.setLabel(label + "-crackModeIIEnrP1");
      this.enrichmentCrackIFirstP_II.setDiscontinuity(this, this.firstPoint, this.firstQ, this.firstLambda, this.firstTheta0);
      
      this.enrichmentNearTipFirstP.setLabel(label + "-nearTipEnrP1");
      this.enrichmentNearTipFirstP.setDiscontinuity(this, this.firstPoint, this.firstTheta0);
      
      this.enrichmentCrackI.setLabel(label + "-crackModeIEnrP2");
      this.enrichmentCrackI.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      this.enrichmentCrackII.setLabel(label + "-crackModeIIEnrP2");
      this.enrichmentCrackII.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      
      this.enrichmentNearTip.setLabel(label + "-nearTipEnrP2");
      this.enrichmentNearTip.setDiscontinuity(this, this.lastPoint, this.lastTheta0);
    }
  
    //this.buildNotch();
  }
  
  public LEFMcrackGrowthByGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model, double firstTheta0, double firstQ, double firstLambda,
      double lastTheta0, double lastQ, double lastLambda, int fracModes, double integRadiusMult, int singleOrDoubleCrackTip, double crackInc) {
    
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
    this.firstTheta0 = firstTheta0;
    this.firstQ =  firstQ;
    this.firstLambda = firstLambda;
    this.lastTheta0 = lastTheta0;
    this.lastQ = lastQ;
    this.lastLambda = lastLambda;
    this.fractureMode = fracModes;
    this.integralRadiusMultiplier = integRadiusMult;
    this.SingleOrDoubleCrackTip = singleOrDoubleCrackTip;
    this.crackIncrement = crackInc;
    
    this.enrichmentDiscontinuous.setLabel(label + "-discEnr");
    this.enrichmentDiscontinuous.setDiscontinuity(this);
    
    if (this.SingleOrDoubleCrackTip == 1) {
      this.enrichmentCrackI.setLabel(label + "-crackModeIEnrP2");
      this.enrichmentCrackI.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      this.enrichmentCrackII.setLabel(label + "-crackModeIIEnrP2");
      this.enrichmentCrackII.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      
      this.enrichmentNearTip.setLabel(label + "-nearTipEnrP2");
      this.enrichmentNearTip.setDiscontinuity(this, this.lastPoint, this.lastTheta0);
      
    } else if (this.SingleOrDoubleCrackTip == 2) {
      this.enrichmentCrackIFirstP.setLabel(label + "-crackModeIEnrP1");
      this.enrichmentCrackIFirstP.setDiscontinuity(this, this.firstPoint, this.firstQ, this.firstLambda, this.firstTheta0);
      this.enrichmentCrackIFirstP_II.setLabel(label + "-crackModeIIEnrP1");
      this.enrichmentCrackIFirstP_II.setDiscontinuity(this, this.firstPoint, this.firstQ, this.firstLambda, this.firstTheta0);
      
      this.enrichmentNearTipFirstP.setLabel(label + "-nearTipEnrP1");
      this.enrichmentNearTipFirstP.setDiscontinuity(this, this.firstPoint, this.firstTheta0);
      
      this.enrichmentCrackI.setLabel(label + "-crackModeIEnrP2");
      this.enrichmentCrackI.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      this.enrichmentCrackII.setLabel(label + "-crackModeIIEnrP2");
      this.enrichmentCrackII.setDiscontinuity(this, this.lastPoint, this.lastQ, this.lastLambda, this.lastTheta0);
      
      this.enrichmentNearTip.setLabel(label + "-nearTipEnrP2");
      this.enrichmentNearTip.setDiscontinuity(this, this.lastPoint, this.lastTheta0);
    }
    
    this.enrichmentPoly.setLabel(label + "-Poly");
    ArrayList<Integer> array = new ArrayList<Integer>();
    array.add(1);
    array.add(0);
    array.add(2);
    array.add(0);
    this.enrichmentPoly.setEnrichmentParameterX(array);
    array = new ArrayList<Integer>();
    array.add(0);
    array.add(1);
    array.add(0);
    array.add(2);
    this.enrichmentPoly.setEnrichmentParameterY(array);
    array = new ArrayList<Integer>();
    array.add(0);
    array.add(0);
    array.add(0);
    array.add(0);
    this.enrichmentPoly.setEnrichmentParameterZ(array);
    
    
    this.buildNotch();
  }
  
  /**
   * Build a notch through the representation of a "linear" Discontinuity by the nodal enrichment with discontinuous function
   * or by near tip enrichment function.
   * for enrichment node selection strategy see (Figs. 4 & 5): 
   * A finite element method for crack growth without remeshing. Moes et al., Int. J. Numer. Meth. Engng. 46, 131{150 (1999) 
   */
  public void buildNotch() {
    boolean onlyOneElement = false;
    //Initial point
    IPoint3d pIni = null;
    //Last point, probably the crack tip point
    IPoint3d pFin = null;
    //Is a point that lies on the element edge and is on the intersection line of the 
    //crack line extension by the element edge.
    IPoint3d extendedIntersection;
    //true if the first point is on the first element edge, i.e. the discontinuity isn't inside of the first element
    boolean firstPointInsideElem = false;
    boolean isFirstPointOnOuterContourEdge = false;
    ArrayList<ElementLine> ElementEdges;
    
    //true if the last point is on the last element edge, i.e. the discontinuity isn't inside of the last element
    boolean lastPointInsideElem = false;
    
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
            ElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
            ElementLine edgeDiscontinuityTip = new ElementLine();
            isFirstPointOnOuterContourEdge = true;              
            for (int l = 0; l < ElementEdges.size(); l++) {
              pIni = ElementEdges.get(l).getNodes().get(0);
              pFin = ElementEdges.get(l).getNodes().get(ElementEdges.get(l).getNodes().size() - 1);     
              if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                edgeDiscontinuityTip = ElementEdges.get(l);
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
            ElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
            ElementLine edgeDiscontinuityTip = new ElementLine();
            isFirstPointOnOuterContourEdge = true;              
            for (int l = 0; l < ElementEdges.size(); l++) {
              pIni = ElementEdges.get(l).getNodes().get(0);
              pFin = ElementEdges.get(l).getNodes().get(ElementEdges.get(l).getNodes().size() - 1);     
              if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                edgeDiscontinuityTip = ElementEdges.get(l);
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
  
    // Sets other elements, if more than one element interacts with this discontinuity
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
      //The last element is always placed in the second index of the elemDiscontinuity Array. 
      lastElement = elemDiscontinuity.get(1);
      if (firstPointInsideElem && !isFirstPointOnOuterContourEdge) {
        firstElement.setSplit(false);
      }
      lastElement.setSplit(false);
    }
    
    // Sets the first and the second point of interaction of this discontinuity with each intercepted elements.
    if (onlyOneElement) {
      if (firstPointInsideElem) {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL, firstPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      }
      if (lastPointInsideElem) {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL, lastPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
      }
      
      //for first element of discontinuity
      this.allFirstPoints.add(firstPoint);
      this.allLastPoints.add(lastPoint);
      
      this.allPoints.add(firstPoint);
      this.allPoints.add(lastPoint);
    } else {
      // The first element.
      if (firstPointInsideElem) {
        this.intFirstPointCount += 1;
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL, firstPoint);
      } else {
        elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
      }
    
      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (!firstPointInsideElem && !ComputationalGeometry.isTwoLineParallel(firstPoint, lastPoint, pIni, pFin) && 
            (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin) || ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin))) {
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
            break;
          }
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
            break;
          }
        } else {
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, 
                ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
            this.allLastPoints.add(ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
            break;
          } else if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
            this.allLastPoints.add(lastPoint);
            break;
          }
        }
      }
      if (firstPointInsideElem) {
        this.allFirstPoints.add((IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
        this.allPoints.add((IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
      } else {
        this.allFirstPoints.add((IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
        this.allPoints.add((IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
      }
      
      // The last element.
      for (int i = 0; i < elemDiscontinuity.get(1).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(1).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(1).getVertices().size()) {
          pFin = elemDiscontinuity.get(1).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(1).getVertices().get(0);
        }
        elemDiscontinuity.get(1).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(1).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, 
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
              elemDiscontinuity.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection.get(0));
              elemDiscontinuity.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection.get(1));
              
              this.allLastPoints.add(intersection.get(1));
              this.allPoints.add(intersection.get(0));
              this.allPoints.add(intersection.get(1));
            } else {
              elemDiscontinuity.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection.get(1));
              elemDiscontinuity.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection.get(0));
              
              this.allLastPoints.add(intersection.get(0));
              this.allPoints.add(intersection.get(1));
              this.allPoints.add(intersection.get(0));
            }
            break;              
          }
          }
        }
      }
      //for last element of disconinuity
      this.allLastPoints.add((IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
      
      this.allPoints.add((IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
      this.allPoints.add((IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
    }
  
    // Print the first and second point of intersection of this discontinuity with each element.
    System.out.println("\nElements that contain the discontinuity " + label + ":");
    if (onlyOneElement) {
      //first & last element
      if (firstPointInsideElem) {
        pIni = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
      } else {
        pIni = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
      }
      if (lastPointInsideElem) {
        pFin = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL);
      } else {
        pFin = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
      }
      System.out.println(elemDiscontinuity.get(0).getLabel() + ": 1stPoint: " + pIni.getX() + " " + pIni.getY() +
            ",  2ndPoint: "  + pFin.getX() + " " + pFin.getY());
      
      System.out.println("\nThe points of discontinuity, in order:");
      System.out.println(firstPoint.getX() + " " + firstPoint.getY());
      System.out.println(lastPoint.getX() + " " + lastPoint.getY());
  
    } else {
      //first element
      if (firstPointInsideElem) {
        pIni = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL);
      } else {
        pIni = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
      }
      pFin = (IPoint3d) elemDiscontinuity.get(0).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(0).getLabel() + " (1st elem. of discont.): 1stPoint: " + pIni.getX() + " " + pIni.getY() +
            ",  2ndPoint: "  + pFin.getX() + " " + pFin.getY());  
    
    for (int i = 2; i < elemDiscontinuity.size(); i++) {
      pIni = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(i).getLabel() + ": 1stPoint: " + pIni.getX() + " " + pIni.getY() +
          ",  2ndPoint: "  + pFin.getX() + " " + pFin.getY());
    }
      pIni = (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(1).getLabel() + " (Last elem. of discont.): 1stPoint: " + pIni.getX() + " " + pIni.getY() +
            ",  2ndPoint: "  + pFin.getX() + " " + pFin.getY());
      
      System.out.println("\nThe points of discontinuity, in order:");
      IPoint3d currentPoint = firstPoint;
      boolean isLastPoint = false;
      int counter = 0;//this.allFirstPoints.size() - 1;
      System.out.println(currentPoint.getX() + " " + currentPoint.getY());
      do {
        if (!this.allLastPoints.get(counter).isTheSame(currentPoint)) {
          currentPoint = this.allLastPoints.get(counter);
          System.out.println(currentPoint.getX() + " " + currentPoint.getY());
          if (currentPoint.isTheSame((IPoint3d) elemDiscontinuity.get(1).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT))) {
            System.out.println(this.lastPoint.getX() + " " + this.lastPoint.getY());
            isLastPoint = true;
          }
        }
        counter++;      
      } while(!isLastPoint);
      // end of "Print the first and..."
    }
  
    // Sets the nodes that will be enriched by Heaviside, Near tip, or polynomial enrichment functions 
    // among those belonging to the elements containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();
    // Sets nodes to be enriched by Heaviside function
    ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();
    // nodes to be enriched by nearTip function for first point
    ArrayList<Node> nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
    // nodes to be enriched by nearTip function for last point
    ArrayList<Node> nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;  
  
    if (onlyOneElement) {
      // The single element.
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      if (isFirstPointOnOuterContourEdge) {
        //check that the element edge that contains one of the discontinuity point is align on the problem boundary.
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          //last point on the element edge
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);     
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
            }
            break;
          }
        }     
      } else {
        for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
          if (!nodesToBeEnrichedByNearTipFuncFirstPoint.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesToBeEnrichedByNearTipFuncFirstPoint.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
          if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
            nodesToBeEnrichedByNearTipFuncLastPoint.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
          }
        }
      }
    //end of "only one element"
      
    } else {
      // start of "more than one element dealing with discontinuity"
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());
      lastElementEdges = elemDiscontinuity.get(1).getShape().getLines(elemDiscontinuity.get(1).getIncidence());     
    
      // The first element.
      if (isFirstPointOnOuterContourEdge) {
        //check that the element edge that contains one of the discontinuity point is align on the problem boundary.
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          //last point on the element edge
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);     
          if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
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
              if (!nodesToBeEnrichedByHeaviside.contains(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode())) {
                nodesToBeEnrichedByHeaviside.add(firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1).getNode());
              }
            }
          }
        } else {
          for (int i = 0; i < elemDiscontinuity.get(0).getIncidence().size(); i++) {
            if (!nodesToBeEnrichedByNearTipFuncFirstPoint.contains(elemDiscontinuity.get(0).getIncidence().get(i).getNode())) {
              nodesToBeEnrichedByNearTipFuncFirstPoint.add(elemDiscontinuity.get(0).getIncidence().get(i).getNode());
            }
          }
        }
      } //end of "The first element."
      
      // The last element.
      if (!lastPointInsideElem) {
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);     
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
          //adding nodes to nodesToBeEnrichedByNearTipFuncLastPoint
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(lastElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByNearTipFuncLastPoint.add(lastElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByNearTipFuncLastPoint.add(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
        }
      } else {
    //        for (int i = 0; i < elemDiscontinuity.get(1).getIncidence().size(); i++) {
    //          if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(elemDiscontinuity.get(1).getIncidence().get(i).getNode())) {
    //            nodesToBeEnrichedByNearTipFuncLastPoint.add(elemDiscontinuity.get(1).getIncidence().get(i).getNode());
    //          }
    //        }
        
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);     
          if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(0).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(0).getNode());
            }
            if (!nodesToBeEnrichedByHeaviside.contains(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode())) {
              nodesToBeEnrichedByHeaviside.add(lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1).getNode());
            }
          }
        }
      } //end of "The last element."
      
      
      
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
          if (!interceptedEdge.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i)) || 
              edgeInterceptedByExtension.getNodes().contains(elemDiscontinuity.get(1).getIncidence().get(i))) {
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
        } else {
        }
      }
    //end of "more than one element dealing with discontinuity"
    }
  
    if (!onlyOneElement) {
      //first element nodes
      ArrayList<Node> firstElemNodes = new ArrayList<Node>();
      for (int k = 0; k < firstElement.getIncidence().size(); k++) {
        firstElemNodes.add(firstElement.getIncidence().get(k).getNode());
      }
      //Last element nodes
      ArrayList<Node> lastElemNodes = new ArrayList<Node>();
      for (int k = 0; k < lastElement.getIncidence().size(); k++) {
        lastElemNodes.add(lastElement.getIncidence().get(k).getNode());
      }
      
      //Filling nodesToBeEnrichedByNearTipFuncFirstPoint Array
      if (!isFirstPointOnOuterContourEdge || firstPointInsideElem) {
        for (int i = 0; i < firstElemNodes.size(); i++) {
          if (!nodesToBeEnrichedByNearTipFuncFirstPoint.contains(firstElemNodes.get(i))) {
            nodesToBeEnrichedByNearTipFuncFirstPoint.add(firstElemNodes.get(i));
          }
        }
      }
      
      //Filling nodesToBeEnrichedByNearTipFuncLastPoint Array
    //      for (int i = 0; i < lastElemNodes.size(); i++) {
    //        if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(lastElemNodes.get(i))) {
    //          nodesToBeEnrichedByNearTipFuncLastPoint.add(lastElemNodes.get(i));
    //        }
    //      }
      
//      nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
//      nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
      
      for (int i = 2; i < elemDiscontinuity.size(); i++) {
        for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
          if (!nodesToBeEnrichedByNearTipFuncFirstPoint.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode()) &&
              !nodesToBeEnrichedByNearTipFuncLastPoint.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode()) &&
              !nodesToBeEnrichedByHeaviside.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
            
              nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
          }
        }
      }
    }
    this.enrichedNodesByHeaviside.addAll(nodesToBeEnrichedByHeaviside);
  
  
    //    for (int i = 0; i < this.model.getNumberOfNodes(); i++) {
    //      if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(this.model.getNodesList().get(i))) {
    //        double xp = this.model.getNodesList().get(i).getX();
    //        double yp = this.model.getNodesList().get(i).getY();
    //        double rad = Math.sqrt(Math.pow((lastPoint.getX() - xp), 2) + Math.pow((lastPoint.getY() - yp), 2));
    //        if (rad <= 2.5) {
    //          nodesToBeEnrichedByNearTipFuncLastPoint.add(this.model.getNodesList().get(i));
    //        }
    //      }
    //    }
    
    //Filling nodesToBeEnrichedByNearTipFuncLastPoint Array
    if (lastPointInsideElem) {
      for (int i = 0; i < lastElement.getIncidence().size(); i++) {
        if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(lastElement.getIncidence().get(i).getNode())) {
          nodesToBeEnrichedByNearTipFuncLastPoint.add(lastElement.getIncidence().get(i).getNode());
        }
      }
    } else {
      Element elem = null;
      boolean stop = false;
      for (int i = 0; i < elements.size(); i++) {
        lastElementEdges = elements.get(i).getShape().getLines(elements.get(i).getIncidence());
        for (int j = 0; j < lastElementEdges.size(); j++) {
          pIni = lastElementEdges.get(j).getNodes().get(0);
          pFin = lastElementEdges.get(j).getNodes().get(lastElementEdges.get(j).getNodes().size() - 1);     
          if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
            if (!elemDiscontinuity.contains(elements.get(i))) {
              elem = elements.get(i);
              stop = true;
              break;
            }
          }
        }
        if (stop) {
          for (int k = 0; k < elem.getIncidence().size(); k++) {
            if (!nodesToBeEnrichedByNearTipFuncLastPoint.contains(elem.getIncidence().get(k).getNode())) {
              nodesToBeEnrichedByNearTipFuncLastPoint.add(elem.getIncidence().get(k).getNode());
            }
          }
          break;
        }
      }
    }
    
    
    ArrayList<Node> nodesToBeEnrichedByPoly = new ArrayList<Node>(); 
//    nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
//    nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
    // Enriching the nodes via Heaviside, near tip functions and Polynomial enrichment
      this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByNearTipFuncFirstPoint, 
          nodesToBeEnrichedByNearTipFuncLastPoint, nodesToBeEnrichedByPoly);
  }
  
  /**
   * Updates the representation of this discontinuity due to the propagation.
   * @throws Exception 
   */
  public void update() throws Exception {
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
    //true if the first/last point is inside of first/last element edge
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
      //looking for currentFirstPointElem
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
    
    //looking for currentLastPointElem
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
    
    stepCounter++;
    //Remove those nodes from enrichedNodesByHeaviside ArrayList that are far from discontinuity line
//    if (stepCounter == 1) {
//      this.removeNodeFromList("Heaviside");
////      for (int j = 0; j < this.enrichedNodesByHeaviside.size(); j++) {
////        System.out.println(this.enrichedNodesByHeaviside.get(j).getLabel());
////      }
//    }
    //
    
    
    if (currentFirstPointElem != null) {
      // Update first point.
      //check if the first point can propagate, if so propagate by crackIncrement value
      ArrayList<Double> firstPointCrackData = this.getCrackPropagationStatus(firstPoint, this.firstTheta0, 1);
      if (!this.firstPointPropagateStatus) {
        if (firstPointCrackData.get(0) == 1) {
          Element lastCurrentFirstPointElem = null;
          propagationFirstPoint = true;
          currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
          //calculating new first point by having theta and delta
          firstElementPoint = new IPoint3d(firstPoint.getX() + this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
              firstPoint.getY() + this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
          secondElementPoint = (IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
  
          this.totalCrackLenghFirst += this.crackIncrement;
          System.out.println("New firstPoint: (" + firstElementPoint.getX() + ", " + firstElementPoint.getY() + ")");
          
          //if current element is FirstElemOnOuterBoundary, so we have to stop the crack first point near to outer boundary of the problem
          if (this.isFirstElemOnOuterBoundary) {
            double distance = ComputationalGeometry.PointToLineDistance(this.FirstElemOnOuterBoundEdges.getNodes().get(0), 
                this.FirstElemOnOuterBoundEdges.getNodes().get(this.FirstElemOnOuterBoundEdges.getNodes().size() - 1), firstElementPoint);
            if (distance <= this.crackIncrement) {
              propagationFirstPoint = false;
              this.firstPointPropagateStatus = true;
              if (distance <= (this.crackIncrement / 5)) {
                firstElementPoint = new IPoint3d(firstPoint.getX() + 0.8 * this.crackIncrement * Math.cos(firstPointCrackData.get(1)),
                    firstPoint.getY() + 0.8 * this.crackIncrement * Math.sin(firstPointCrackData.get(1)), 0);
              }
            }
          }
          //end of "if current element is FirstElemOnOuterBoundary..."
          firstPointInsideElem = false;
          if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
            if (ComputationalGeometry.isPointInPolygon(firstElementPoint, currentFirstPointElem.getVertices())) {
              lastPointInsideElem = true;
            } else {
              currentLastPointElem.setSplit(true);
              ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
            }
              
            currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
            currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL, firstPoint);
            
            lastCurrentFirstPointElem = firstElement;
            this.allFirstPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
            
            this.allPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
            this.allPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
            if (!firstPointInsideElem) {
              // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element. 
//              this.setsCohesion(currentFirstPointElem);
            }
          } else {
            for (int i = 0; i < elements.size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, elements.get(i).getVertices())) {
                //if first point is inside of the element
                if (ComputationalGeometry.isPointInPolygon(firstElementPoint, elements.get(i).getVertices())) {
                  firstPointInsideElem = true;
                  //
                  lastCurrentFirstPointElem = currentFirstPointElem;
                  lastCurrentFirstPointElem.setSplit(true);
                  ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                  elemDiscontinuity.add(elements.get(i));
                  currentFirstPointElem = elements.get(i);
                  currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
                  
                  //finding currentFirstPointElem last point, i.e. the point on its boundary
                  currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
                  for (int j = 0; j < currentElementEdges.size(); j++) {
                    pIni = currentElementEdges.get(j).getNodes().get(0);
                    pFin = currentElementEdges.get(j).getNodes().get(currentElementEdges.get(j).getNodes().size() - 1);
                    if (ComputationalGeometry.isPointOnStraightLine(firstPoint, pIni, pFin)) {
                      currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                      lastCurrentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                      break;
                    } else {
                      intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                      if (intersection != null) {
                        currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                        lastCurrentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          break;
                      }
                    }
                  }//end of "finding currentFirstPointElem last point..."
                  this.firstElement = currentFirstPointElem;
                  //adding first & last point to the arrays of points
                  this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                  this.allPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                  
                  this.allFirstPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                  
                  this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                  this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                  //end of "adding first & last point..."
                  
                  // Sets the parameters for consideration of cohesion in the segment of the crack that splits this first element.
//                  this.setsCohesion(lastCurrentFirstPointElem);
                  break;
                //end of "if first point is inside of the element"
                } else {
                  //if first point is on the boundary of the element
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
                      currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
                      currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                      lastCurrentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                      
                      this.firstElement = currentFirstPointElem;
                      //adding first & last point to the arrays of points
                      this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                      
                      this.allFirstPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      
                      this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      //end of "adding first & last point..."
                      
                      // Sets the parameters for consideration of cohesion in the segment of the crack that splits this first element.
//                      this.setsCohesion(currentFirstPointElem);
//                      this.setsCohesion(lastCurrentFirstPointElem);
                      stop = true;
                      break;
                      
                    } else if (ComputationalGeometry.intersects(firstElementPoint, firstPoint, pIni, pFin)) {
                      lastCurrentFirstPointElem = currentFirstPointElem;
                      lastCurrentFirstPointElem.setSplit(true);
                      ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(label);
                      elemDiscontinuity.add(elements.get(i));
                      currentFirstPointElem = elements.get(i);
                      currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
                      
                      //finding currentLastPointElem last point, i.e. the point on its boundary
                      currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
                      for (int l = 0; l < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(l).getNodes().get(0);
                        pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                        if (intersection != null) {
                          currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          lastCurrentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          break;
                        }
                      }//end of "finding currentFirstPointElem first point..."
                      this.firstElement = currentFirstPointElem;
                      //adding first & last point to the arrays of points
                      this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      this.allPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      
                      this.allFirstPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      
                      this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                      this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                      //end of "adding first & last point..."
                      
                      // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element.
//                      this.setsCohesion(currentFirstPointElem);
//                      this.setsCohesion(lastCurrentFirstPointElem);
                      stop = true;
                      break;
                    }
                  }
                  if (stop) {
                    break;
                  }
                } //end of "if last point is on the boundary of the element"
              } else {
                ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape().getLines(elements.get(i).getIncidence());
                if (elemDiscontinuity.contains(elements.get(i))) {
                  for (int j = 0; j < currentElemEdges.size(); j++) {
                    pIni = currentElemEdges.get(j).getNodes().get(0);
                    pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                    intersection = ComputationalGeometry.intersection(firstElementPoint, firstPoint, pIni, pFin);
                    if (intersection != null) {
                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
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
                    intersection = ComputationalGeometry.intersection(firstElementPoint, this.firstPoint, pIni, pFin);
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
                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, secondPoint);
                    } else if (firstPoint.distance(firstElementPoint) < secondPoint.distance(firstElementPoint)) {
                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondPoint);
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
      
  //            //there is another element that share this first point
  //            currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
  //            currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL, firstPoint);
  //            lastCurrentFirstPointElem = firstElement;
  //            
  //            //here, we look to find another element that shares that first point
  //            for (int i = 0; i < elements.size(); i++) {
  //              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint, elements.get(i).getVertices())) {
  //                elemDiscontinuity.add(elements.get(i));
  //                elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
  //                elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstElementPoint);
  //                this.firstElement = elements.get(i);
  //                break;
  //              }
  //            }
  //            
  //            this.allFirstPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //            
  //            this.allPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //            this.allPoints.add((IPoint3d) currentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
  //            
  //            this.allFirstPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //            
  //            this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //            this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
  //          }
  //            
  //          } else {
  //            //new point is inside of another element, we have to find out which one
  //            for (int i = 0; i < elements.size(); i++) {
  //              if (ComputationalGeometry.isPointInPolygon(firstElementPoint, elements.get(i).getVertices())) {
  //                lastCurrentFirstPointElem = currentFirstPointElem;
  //                lastCurrentFirstPointElem.setSplit(true);
  //                elemDiscontinuity.add(elements.get(i));
  //                currentFirstPointElem = elements.get(i);
  //                currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
  //                
  //                //finding currentFirstPointElem second point, i.e. the point on its boundary
  //                for (int j = 0; j < currentElementEdges.size(); j++) {
  //                  pIni = currentElementEdges.get(j).getNodes().get(0);
  //                  pFin = currentElementEdges.get(j).getNodes().get(currentElementEdges.get(j).getNodes().size() - 1); 
  //                  intersection = ComputationalGeometry.intersection(firstElementPoint, secondElementPoint, pIni, pFin);
  //                  if (intersection != null) {
  //                    if (intersection.distance(firstElementPoint) < intersection.distance(secondElementPoint)) {
  //                      currentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
  //                      lastCurrentFirstPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
  //                      break;
  //                    }
  //                  }                   
  //                } //end of "finding currentFirstPointElem first point..."
  //                this.firstElement = currentFirstPointElem;
  //                //adding first & last point to the arrays of points
  //                this.allFirstPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //                this.allPoints.add((IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //                
  //                this.allFirstPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //                
  //                this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
  //                this.allPoints.add((IPoint3d) firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
  //                //end of "adding first & last point..."
  //                
  //
            //identifying if this first element is on the outer boundary of the problem or not.
            //if so, we have to define outer edge of this element, to not cross by the first point.
            IPoint3d pointOnEdge = null;
            edgeDiscontinuityTip = new ElementLine();
            boolean isOuterContourEdge = true;
            currentElementEdges = this.firstElement.getShape().getLines(this.firstElement.getIncidence());
            for (int l = 0; l < currentElementEdges.size(); l++) {
              pIni = currentElementEdges.get(l).getNodes().get(0);
              pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
              pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(firstElementPoint, 
                  (IPoint3d) this.firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT), pIni, pFin);
              if (pointOnEdge != null && !pointOnEdge.isTheSame((IPoint3d) this.firstElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT)) &&
                  ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge, this.firstElement.getVertices())) {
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
            } //end of "identifying if this first element..."
          }
          this.firstPoint = firstElementPoint;
          
          // nodes to be enriched by Heaviside function.
          ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();
          // nodes to be enriched by nearTip function for first point
          ArrayList<Node> nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
          // nodes to be enriched by nearTip function for last point
          ArrayList<Node> nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
          
          if (this.enrichedNodesByNearTipFuncFirstPoint.size() > 0) {
            for (int i = 0; i < this.enrichedNodesByNearTipFuncFirstPoint.size(); i++) {
              Node currentNode = this.enrichedNodesByNearTipFuncFirstPoint.get(i);
              this.removeNodeFromList(currentNode, "FirstPoint");
            }
          }
          
          if (!this.firstElement.isSplit()) {
            for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
              if(!enrichedNodesByNearTipFuncFirstPoint.contains(this.firstElement.getIncidence().get(i).getNode())) {
                nodesToBeEnrichedByNearTipFuncFirstPoint.add(this.firstElement.getIncidence().get(i).getNode());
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
                nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                break;
              }
            }
            for (int i = 0; i < this.firstElement.getIncidence().size(); i++) {
              if (!nodesNotToBeEnriched.contains(this.firstElement.getIncidence().get(i).getNode()) &&
                  !enrichedNodesByHeaviside.contains(this.firstElement.getIncidence().get(i).getNode()) &&
                  !enrichedNodesByNearTipFuncFirstPoint.contains(this.firstElement.getIncidence().get(i).getNode())) {
                nodesToBeEnrichedByHeaviside.add(this.firstElement.getIncidence().get(i).getNode());
              }
            }
          }
          
//          nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
          
          if (lastCurrentFirstPointElem != null) {
            for (int i = 0; i < lastCurrentFirstPointElem.getIncidence().size(); i++) {
              if (lastCurrentFirstPointElem.isSplit() && !enrichedNodesByHeaviside.contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode()) &&
                  !nodesToBeEnrichedByNearTipFuncFirstPoint.contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())) {
                if (this.isEnrichableNode(lastCurrentFirstPointElem.getIncidence().get(i).getNode(), 
                    (IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT), 
                    (IPoint3d) lastCurrentFirstPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT))) {
                  
                  nodesToBeEnrichedByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                }
              }
            }
          }
          
          for (int j = 0; j < elemDiscontinuity.size(); j++) {
            for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
              if (elemDiscontinuity.get(j).isSplit() && !enrichedNodesByHeaviside.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(), 
                    (IPoint3d) elemDiscontinuity.get(j).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT), 
                    (IPoint3d) elemDiscontinuity.get(j).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT))) {
                  
                  nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                }
              }
            }
          }
          
          ArrayList<Node> nodesToBeEnrichedByPoly = new ArrayList<Node>();
//          nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
          // Enriching the nodes via Heaviside, near tip functions and Polynomial enrichment
          this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByNearTipFuncFirstPoint, 
              nodesToBeEnrichedByNearTipFuncLastPoint, nodesToBeEnrichedByPoly);
          
          propagationFirstPoint = false;
        } else {
          propagationFirstPoint = false;
        }
      }
    }
    
    // Update last point.
    //check if the last point can propagate, if so propagate by crackIncrement value
    ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(lastPoint, this.getLastTheta0(), 2);
    if (!this.lastPointPropagateStatus) {
      if (lastPointCrackData.get(0) == 1) {
        Element lastCurrentLastPointElem = null;
        propagationLastPoint = true;
        currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
        firstElementPoint = (IPoint3d) currentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
        secondElementPoint = new IPoint3d(lastPoint.getX() + this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
            lastPoint.getY() + this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);
        
        this.totalCrackLenghLast += this.crackIncrement;
        System.out.println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");
        
        //if current element is LastElemOnOuterBoundary, so we have to stop the crack last point near to outer boundary of the problem
        if (this.isLastElemOnOuterBoundary) {
          double distance = ComputationalGeometry.PointToLineDistance(this.LastElemOnOuterBoundEdges.getNodes().get(0), 
              this.LastElemOnOuterBoundEdges.getNodes().get(this.LastElemOnOuterBoundEdges.getNodes().size() - 1), secondElementPoint);
          if (distance <= this.crackIncrement) {
            propagationLastPoint = false;
            this.lastPointPropagateStatus = true;
            if (distance <= (this.crackIncrement / 5)) {
              secondElementPoint = new IPoint3d(lastPoint.getX() + 0.8 * this.crackIncrement * Math.cos(lastPointCrackData.get(1)),
                  lastPoint.getY() + 0.8 * this.crackIncrement * Math.sin(lastPointCrackData.get(1)), 0);
            }
          }
        }
        //end of "if current element is LastElemOnOuterBoundary..."
        lastPointInsideElem = false;
        if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
          if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVertices())) {
            lastPointInsideElem = true;
          } else {
            currentLastPointElem.setSplit(true);
            ((GFemElement) currentLastPointElem).setDiscontTypeLabel(label);
          }
          currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondElementPoint);
          currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL, lastPoint);
  //          lastCurrentLastPointElem = lastElement;
          this.allLastPoints.add((IPoint3d) currentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
          
          this.allPoints.add((IPoint3d) currentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT_INTERNAL));
          this.allPoints.add((IPoint3d) currentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
          if (!lastPointInsideElem) {
            // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element. 
//            this.setsCohesion(currentLastPointElem);
          }
        } else {
          for (int i = 0; i < elements.size(); i++) {
            if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, elements.get(i).getVertices())) {
              //if last point is inside of the element
              if (ComputationalGeometry.isPointInPolygon(secondElementPoint, elements.get(i).getVertices())) {
                lastPointInsideElem = true;
  //              } else {
  //                elements.get(i).setSplit(true);
  //              }
                lastCurrentLastPointElem = currentLastPointElem;
                lastCurrentLastPointElem.setSplit(true);
                ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                elemDiscontinuity.add(elements.get(i));
                currentLastPointElem = elements.get(i);
                currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondElementPoint);
                
                //finding currentLastPointElem first point, i.e. the point on its boundary
                currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                for (int j = 0; j < currentElementEdges.size(); j++) {
                  pIni = currentElementEdges.get(j).getNodes().get(0);
                  pFin = currentElementEdges.get(j).getNodes().get(currentElementEdges.get(j).getNodes().size() - 1);
                  if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
                    currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, lastPoint);
                    lastCurrentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
                    break;
                  } else {
                    intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                    if (intersection != null) {
  //                      if (intersection.distance(secondElementPoint) < intersection.distance(firstElementPoint)) {
                        currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                        lastCurrentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                        break;
  //                      }
                    }
                  }
                }//end of "finding currentLastPointElem first point..."
                this.lastElement = currentLastPointElem;
                //adding first & last point to the arrays of points
                this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                this.allPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                
                this.allLastPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                
                this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                //end of "adding first & last point..."
                
                // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element.
//                this.setsCohesion(lastCurrentLastPointElem);
                break;
              //end of "if last point is inside of the element"
              } else {
                //if last point is on the boundary of the element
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
                    currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondElementPoint);
                    currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, lastPoint);
                    lastCurrentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, lastPoint);
                    
                    this.lastElement = currentLastPointElem;
                    //adding first & last point to the arrays of points
                    this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    this.allPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    
                    this.allLastPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    
                    this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                    this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    //end of "adding first & last point..."
                    
                    // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element.
//                    this.setsCohesion(currentLastPointElem);
//                    this.setsCohesion(lastCurrentLastPointElem);
                    stop = true;
                    break;
                    
                  } else if (ComputationalGeometry.intersects(secondElementPoint, lastPoint, pIni, pFin)) {
                    lastCurrentLastPointElem = currentLastPointElem;
                    lastCurrentLastPointElem.setSplit(true);
                    ((GFemElement) lastCurrentLastPointElem).setDiscontTypeLabel(label);
                    elemDiscontinuity.add(elements.get(i));
                    currentLastPointElem = elements.get(i);
                    currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondElementPoint);
                    
                    //finding currentLastPointElem first point, i.e. the point on its boundary
                    currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                    for (int l = 0; l < currentElementEdges.size(); j++) {
                      pIni = currentElementEdges.get(l).getNodes().get(0);
                      pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                      intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                      if (intersection != null) {
  //                        if (intersection.distance(secondElementPoint) < intersection.distance(firstElementPoint)) {
                          currentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          lastCurrentLastPointElem.setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;
  //                        }
                      }
                    }//end of "finding currentLastPointElem first point..."
                    this.lastElement = currentLastPointElem;
                    //adding first & last point to the arrays of points
                    this.allLastPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    this.allPoints.add((IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    
                    this.allLastPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    
                    this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT));
                    this.allPoints.add((IPoint3d) lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT));
                    //end of "adding first & last point..."
                    
                    // Sets the parameters for consideration of cohesion in the segment of the crack that splits this last element.
//                    this.setsCohesion(currentLastPointElem);
//                    this.setsCohesion(lastCurrentLastPointElem);
                    stop = true;
                    break;
                  }
                }
                if (stop) {
                  break;
                }
              } //end of "if last point is on the boundary of the element"
            } else {
              ArrayList<ElementLine> currentElemEdges = elements.get(i).getShape().getLines(elements.get(i).getIncidence());
              if (elemDiscontinuity.contains(elements.get(i))) {
                for (int j = 0; j < currentElemEdges.size(); j++) {
                  pIni = currentElemEdges.get(j).getNodes().get(0);
                  pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                  intersection = ComputationalGeometry.intersection(secondElementPoint, lastPoint, pIni, pFin);
                  if (intersection != null) {
                    elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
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
                    
  //                    if (intersection.distance(secondElementPoint) >= intersection.distance(firstElementPoint)) {
  //                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, intersection);
  //                    } else if (intersection.distance(secondElementPoint) < intersection.distance(firstElementPoint)) {
  //                      elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, intersection);
  //                    }
                  }
                }
                if (firstPoint != null && secondPoint != null) { 
                  if (firstPoint.distance(secondElementPoint) >= secondPoint.distance(secondElementPoint)) {
                    elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, firstPoint);
                    elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, secondPoint);
                  } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                    elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT, firstPoint);
                    elements.get(i).setElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT, secondPoint);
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
          //identifying if this last element is on the outer boundary of the problem or not.
          //if so, we have to define outer edge of this element, to not cross by the last point.
          IPoint3d pointOnEdge = null;
          edgeDiscontinuityTip = new ElementLine();
          boolean isOuterContourEdge = true;
          currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
          for (int l = 0; l < currentElementEdges.size(); l++) {
            pIni = currentElementEdges.get(l).getNodes().get(0);
            pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
            pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint, 
                (IPoint3d) this.lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT), pIni, pFin);
            if (pointOnEdge != null && !pointOnEdge.isTheSame((IPoint3d) this.lastElement.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT)) &&
                ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge, this.lastElement.getVertices())) {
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
          //end of "identifying if this last element..."
        }
        this.lastPoint = secondElementPoint;  
      
        // nodes to be enriched by Heaviside function.
        ArrayList<Node> nodesToBeEnrichedByHeaviside = new ArrayList<Node>();
        // nodes to be enriched by nearTip function for first point
        ArrayList<Node> nodesToBeEnrichedByNearTipFuncFirstPoint = new ArrayList<Node>();
        // nodes to be enriched by nearTip function for last point
        ArrayList<Node> nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
        
        if (this.enrichedNodesByNearTipFuncLastPoint.size() > 0) {
          for (int i = 0; i < this.enrichedNodesByNearTipFuncLastPoint.size(); i++) {
            Node currentNode = this.enrichedNodesByNearTipFuncLastPoint.get(i);
            this.removeNodeFromList(currentNode, "LastPoint");
          }
        }
        
        if (!this.lastElement.isSplit()) {
          for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
            if(!enrichedNodesByNearTipFuncLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())) {
                nodesToBeEnrichedByNearTipFuncLastPoint.add(this.lastElement.getIncidence().get(i).getNode());
              }
          }
        } else {
          ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
          currentElementEdges = this.lastElement.getShape().getLines(this.lastElement.getIncidence());
          for (int l = 0; l < currentElementEdges.size(); l++) {
            pIni = currentElementEdges.get(l).getNodes().get(0);
            pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
            if (ComputationalGeometry.isPointOnStraightLine(lastPoint, pIni, pFin)) {
              nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
              nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
              break;
            }
          }
          for (int i = 0; i < this.lastElement.getIncidence().size(); i++) {
            if (!nodesNotToBeEnriched.contains(this.lastElement.getIncidence().get(i).getNode()) &&
                !enrichedNodesByHeaviside.contains(this.lastElement.getIncidence().get(i).getNode()) &&
                !enrichedNodesByNearTipFuncLastPoint.contains(this.lastElement.getIncidence().get(i).getNode())) {
              nodesToBeEnrichedByHeaviside.add(this.lastElement.getIncidence().get(i).getNode());
            }
          }
        }
        
//        nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
        
        if (lastCurrentLastPointElem != null) {
          for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
            if (lastCurrentLastPointElem.isSplit() && !enrichedNodesByHeaviside.contains(lastCurrentLastPointElem.getIncidence().get(i).getNode()) &&
                !nodesToBeEnrichedByNearTipFuncLastPoint.contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {
                if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(), 
                    (IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT), 
                    (IPoint3d) lastCurrentLastPointElem.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT))) {
                
                  nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                }
            }
          }
        }
        
        for (int j = 0; j < elemDiscontinuity.size(); j++) {
          for (int i = 0; i < elemDiscontinuity.get(j).getIncidence().size(); i++) {
            if (elemDiscontinuity.get(j).isSplit() && !enrichedNodesByHeaviside.contains(elemDiscontinuity.get(j).getIncidence().get(i).getNode())) {
                if (this.isEnrichableNode(elemDiscontinuity.get(j).getIncidence().get(i).getNode(), 
                    (IPoint3d) elemDiscontinuity.get(j).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT), 
                    (IPoint3d) elemDiscontinuity.get(j).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT))) {
                
                  nodesToBeEnrichedByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                  enrichedNodesByHeaviside.add(elemDiscontinuity.get(j).getIncidence().get(i).getNode());
                }
            }
          }
        }
        
        ArrayList<Node> nodesToBeEnrichedByPoly = new ArrayList<Node>(); 
//        nodesToBeEnrichedByNearTipFuncLastPoint = new ArrayList<Node>();
        // Enriching the nodes via Heaviside, near tip functions and Polynomial enrichment
        this.enrichingNodes(nodesToBeEnrichedByHeaviside, nodesToBeEnrichedByNearTipFuncFirstPoint, 
            nodesToBeEnrichedByNearTipFuncLastPoint, nodesToBeEnrichedByPoly);
        
        propagationLastPoint = false;
      } else {
        propagationLastPoint = false;
      }
        //end of "Update last point."
      }
      
      if (!propagationFirstPoint && !propagationLastPoint) {
        propagation = false;
      }
    }
  }
  
  /**
   * Sets the parameters for consideration of cohesion in the segment of the crack that splits this element.
   * Note: Number of integration points in the segment of the crack that splits this element:
   *     2 * nPoints - 1 = 2 * (N - 1) --> nPoints ~= N
   *     nPoints: Number of points in one direction to exact integration of the element shape function times itself.
   *     (N - 1): Degree of the element shape function in one direction.
   *     N: Number of nodes of the line shape of the element.
   *
   * @param element The element that will take into account the cohesion in the segment of the crack that it contains.
   */ 
  public void setsCohesion(Element element) {
    int nPoints = element.getShape().getLineShape().getNumberOfNodes();
    //I decided to have 4 Gauss point over the crack line, feel free to change this.
  nPoints = 4;
  
  IPoint3d pIni = (IPoint3d) element.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
  IPoint3d pFin = (IPoint3d) element.getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
  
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
  
  // The transformation matrix of the global system (XYZ) to the crack local system (normal x tangential).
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
      pdg.setMaterial(new ConcreteCohesiveCrack(e0, 0.0, 0.0, gf, ft, dinit));
      pdg.setThickness(t);
      pdg.setRepresentation(representation);    
      pdg.init();
      
      crackIntegrationPoints.add(pdg);
    }
    
    ((GFemElement) element).getCracksIntegrationPoints().put(label, crackIntegrationPoints);
    
  }
  
  /**
   * Enriching the nodes to represent this discontinuity through GFEM.
   * 
   * @param nodesToBeEnriched The nodes to be enriched to represent this discontinuity through GFEM.
   */ 
  @SuppressWarnings("unchecked")
  public void enrichingNodes(ArrayList<Node> nodesToBeEnrichedByHeavisied, ArrayList<Node> nodesToBeEnrichedByNearTipP1, 
      ArrayList<Node> nodesToBeEnrichedByNearTipP2, ArrayList<Node> nodesToBeEnrichedByPoly) {
    
    boolean polyEnr = true;
    boolean crackEnrLast = true;
    boolean crackEnrFirst = true;
    boolean nearTipEnrLast = true;
    boolean nearTipEnrFirst = true;
    
    polyEnr = false;
    crackEnrLast = false;
    crackEnrFirst = false;
//    nearTipEnrLast = false;
    nearTipEnrFirst = false;
    
    if (polyEnr) {
      nodesToBeEnrichedByPoly.addAll(nodesToBeEnrichedByNearTipP1);
      nodesToBeEnrichedByPoly.addAll(nodesToBeEnrichedByNearTipP2);
      this.enrichedNodesByPolyFunction.addAll(nodesToBeEnrichedByPoly);
    }
    
    enrichedNodesByNearTipFuncFirstPoint.addAll(nodesToBeEnrichedByNearTipP1);
    enrichedNodesByNearTipFuncLastPoint.addAll(nodesToBeEnrichedByNearTipP2);
    
    ArrayList<Node> nodesToBeEnrichedByNearTipFirstPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedByNearTipLastPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedByCrackEnrModeIFirstPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedByCrackEnrModeILastPoint = new ArrayList<Node>();
    
    if (nearTipEnrFirst) {
      nodesToBeEnrichedByNearTipFirstPoint.addAll(nodesToBeEnrichedByNearTipP1);
    }
    if (nearTipEnrLast) {
      nodesToBeEnrichedByNearTipLastPoint.addAll(nodesToBeEnrichedByNearTipP2);
    }
    if (crackEnrFirst) {
      nodesToBeEnrichedByCrackEnrModeIFirstPoint.addAll(nodesToBeEnrichedByNearTipP1);
    }
    if (crackEnrLast) {
      nodesToBeEnrichedByCrackEnrModeILastPoint.addAll(nodesToBeEnrichedByNearTipP2);
    }
  
    ArrayList<String> dOFLabels = elements.get(0).getAnalysisModel().getDOFLabels().getPointValue();    
    
    for (int i = 0; i < nodesToBeEnrichedByHeavisied.size(); i++) { 
      // Assigns Heaviside enrichment.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
      ((ArrayList<EnrichmentType>) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentDiscontinuous);
    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      enrich.add(enrichmentDiscontinuous);
      nodesToBeEnrichedByHeavisied.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }
    
    // Includes DOFLabels relating to Heaviside enrichment.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((StringPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.DOF_LABELS))
        .addPointValue(label + "-discEnr-" + dOFLabels.get(j));
      }
    } else {
      StringPointValues spvDOFLabels = new StringPointValues();
      for (int j = 0; j < dOFLabels.size(); j++) {
        spvDOFLabels.addPointValue(dOFLabels.get(j));
      }
      for (int j = 0; j < dOFLabels.size(); j++) {
        spvDOFLabels.addPointValue(label + "-discEnr-" + dOFLabels.get(j));
      }
      nodesToBeEnrichedByHeavisied.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels); 
    }
    
    // Includes restraint relating to Heaviside enrichment.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        // ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
        ((BooleanPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.RESTRAINTS))
        .addPointValue(((BooleanPointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
      }
    }
    
    // Includes mass relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
      }
    }     
    
    // Includes damping relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
      }
    }
    
    // Includes spring relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
      }
    }
    
    // Includes pre state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }
  
    // Includes element pre state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes pre derived state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes derived state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes second derived state variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes unknown dual variable relating to Heaviside enrichment, if the node requires this information.
    if (nodesToBeEnrichedByHeavisied.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        ((DoublePointValues) nodesToBeEnrichedByHeavisied.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
      }
    }
    
    // Includes nodal loads relating to Heaviside enrichment, if the node requires this information.
    for (int j = 0; j < model.getLoadingList().size(); j++) {
      if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByHeavisied.get(i))) {
        for (int k = 0; k < dOFLabels.size(); k++) {
          model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByHeavisied.get(i)).addPointValue(0.0);           
        }
      }
    }
  //end of loop over nodes of Heaviside enrichment
  }
  
  for (int i = 0; i < nodesToBeEnrichedByNearTipFirstPoint.size(); i++) { 
    // Assigns near tip enrichment.
    //first point
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
      ((ArrayList<EnrichmentType>) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentNearTipFirstP);
    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      enrich.add(enrichmentNearTipFirstP);
      nodesToBeEnrichedByNearTipFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }

    //number of additional dofs due to near tip enrichment function
    int dOFLabelsNearTipEnr = 4;
    // Includes DOFLabels relating to near tip enrichment.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((StringPointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-nearTipEnrP1-" + dOFLabels.get(j));
        }
      }
    } else {
      StringPointValues spvDOFLabels = new StringPointValues();
      for (int j = 0; j < dOFLabels.size(); j++) {
        spvDOFLabels.addPointValue(dOFLabels.get(j));
      }
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          spvDOFLabels.addPointValue(label + "-nearTipEnrP1-" + dOFLabels.get(j));
        }
      }
      nodesToBeEnrichedByNearTipFirstPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels); 
    }
    
    // Includes restraint relating to near tip enrichment.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((BooleanPointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.RESTRAINTS))
          .addPointValue(((BooleanPointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }
    }
    
    // Includes mass relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }
    }     
    
    // Includes damping relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }
    }
    
    // Includes spring relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }
    }
    
    // Includes pre state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
  
    // Includes element pre state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes pre derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes second derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes unknown dual variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipFirstPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipFirstPoint.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes nodal loads relating to near tip enrichment, if the node requires this information.
    for (int j = 0; j < model.getLoadingList().size(); j++) {
      if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByNearTipFirstPoint.get(i))) {
        for (int k = 0; k < dOFLabels.size(); k++) {
          model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByNearTipFirstPoint.get(i)).addPointValue(0.0);           
        }
      }
    }
  //end of loop over nodes of near tip enrichment for first point
  }
  
  
  for (int i = 0; i < nodesToBeEnrichedByNearTipLastPoint.size(); i++) {  
    // Assigns near tip enrichment.
    //last point
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
      ((ArrayList<EnrichmentType>) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentNearTip);
    } else {
      ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
      enrich.add(enrichmentNearTip);
      nodesToBeEnrichedByNearTipLastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
    }
    ArrayList<Double> crackTip = new ArrayList<Double>();
    crackTip.add(this.lastPoint.getX());
    crackTip.add(this.lastPoint.getY());
    crackTip.add(this.lastPoint.getZ());
    enrichmentNearTip.setInitialPoint(crackTip);

    //number of additional dofs due to near tip enrichment function
    int dOFLabelsNearTipEnr = 4;
    // Includes DOFLabels relating to near tip enrichment.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((StringPointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-nearTipEnrP2-" + dOFLabels.get(j));
        }
      }
    } else {
      StringPointValues spvDOFLabels = new StringPointValues();
      for (int j = 0; j < dOFLabels.size(); j++) {
        spvDOFLabels.addPointValue(dOFLabels.get(j));
      }
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          spvDOFLabels.addPointValue(label + "-nearTipEnrP2-" + dOFLabels.get(j));
        }
      }
      nodesToBeEnrichedByNearTipLastPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);    
    }
    
    // Includes restraint relating to near tip enrichment.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((BooleanPointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.RESTRAINTS))
          .addPointValue(((BooleanPointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }
    }
    
    // Includes mass relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }
    }     
    
    // Includes damping relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }
    }
    
    // Includes spring relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }
    }
    
    // Includes pre state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
  
    // Includes element pre state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes pre derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes second derived state variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes unknown dual variable relating to near tip enrichment, if the node requires this information.
    if (nodesToBeEnrichedByNearTipLastPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
      for (int j = 0; j < dOFLabels.size(); j++) {
        for (int k = 0; k < dOFLabelsNearTipEnr; k++) {
          ((DoublePointValues) nodesToBeEnrichedByNearTipLastPoint.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }
    }
    
    // Includes nodal loads relating to near tip enrichment, if the node requires this information.
    for (int j = 0; j < model.getLoadingList().size(); j++) {
      if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByNearTipLastPoint.get(i))) {
        for (int k = 0; k < dOFLabels.size(); k++) {
          model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByNearTipLastPoint.get(i)).addPointValue(0.0);            
        }
      }
    }
  //end of loop over nodes of near tip enrichment for last point
  }
  
    for (int i = 0; i < nodesToBeEnrichedByPoly.size(); i++) {  
      // Assigns polynomial enrichment.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentPoly);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentPoly);
        nodesToBeEnrichedByPoly.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }
      
      //size of polynomial enrichment parameters
      int polyParamSize = enrichmentPoly.getNumberOfParameters();
      
      // Includes DOFLabels relating to polynomial enrichment.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((StringPointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.DOF_LABELS))
            .addPointValue(label + "-polyEnr-" + dOFLabels.get(j) + Integer.toString(k));
          }
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            spvDOFLabels.addPointValue(dOFLabels.get(j));
          }
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            spvDOFLabels.addPointValue(label + "-polyEnr-" + dOFLabels.get(j) + Integer.toString(k));
          }
        }
        nodesToBeEnrichedByPoly.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);  
      }
      
      // Includes restraint relating to polynomial enrichment.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((BooleanPointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.RESTRAINTS))
            .addPointValue(((BooleanPointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
          }
        }
      }
      
      // Includes mass relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
          }
        }
      }     
      
      // Includes damping relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
          }
        }
      }
      
      // Includes spring relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
          }
        }
      }
      
      // Includes pre state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
    
      // Includes element pre state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes pre derived state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes derived state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes second derived state variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes unknown dual variable relating to polynomial enrichment, if the node requires this information.
      if (nodesToBeEnrichedByPoly.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          for (int k = 0; k < polyParamSize; k++) {
            ((DoublePointValues) nodesToBeEnrichedByPoly.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
          }
        }
      }
      
      // Includes nodal loads relating to polynomial enrichment, if the node requires this information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByPoly.get(i))) {
          for (int k = 0; k < dOFLabels.size(); k++) {
            for (int l = 0; l < polyParamSize; l++) {
              model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByPoly.get(i)).addPointValue(0.0);
            }
          }
        }
      }
    //end of loop over nodes of polynomial enrichment
    }
    
    for (int i = 0; i < nodesToBeEnrichedByCrackEnrModeIFirstPoint.size(); i++) {
      ArrayList<Double> crackTip = new ArrayList<Double>();
      crackTip.add(this.firstPoint.getX());
      crackTip.add(this.firstPoint.getY());
      crackTip.add(this.firstPoint.getZ());
      for (int j = 0; j < enrichedNodesByCrackEnrFirstPoint.size(); j++) {
        Node currentNode = enrichedNodesByCrackEnrFirstPoint.get(j);
        ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
        for (int k = 0; k < enrichmentArray.size(); k++) {
          if (enrichmentArray.get(k).getLabel().equals(enrichmentCrackI.getLabel())) {
            ((CrackEnrichmentModeI) enrichmentArray.get(k)).setInitialPoint(crackTip);
          }
          if (enrichmentArray.get(k).getLabel().equals(enrichmentCrackII.getLabel())) {
            ((CrackEnrichmentModeII) enrichmentArray.get(k)).setInitialPoint(crackTip);
          }
        }
      }
      // Assigns crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentCrackIFirstP);
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentCrackIFirstP_II);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrackIFirstP);
        enrich.add(enrichmentCrackIFirstP_II);
        nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }
      
      enrichmentCrackIFirstP.setInitialPoint(crackTip);
      enrichmentCrackIFirstP_II.setInitialPoint(crackTip);
      
      // Includes DOFLabels relating to crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-crackModeIEnrP1-" + dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-crackModeIIEnrP1-" + dOFLabels.get(j));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-crackModeIEnrP1-" + dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-crackModeIIEnrP1-" + dOFLabels.get(j));
        }
        nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);  
      }
      
    int enrDOFsizeNode = 2 * dOFLabels.size();
//      int enrDOFsizeNode = dOFLabels.size();
    
      // Includes restraint relating to crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          // ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.RESTRAINTS))
          .addPointValue(((BooleanPointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }
      
      // Includes mass relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }     
      
      // Includes damping relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }
      
      // Includes spring relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }
      
      // Includes pre state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    
      // Includes element pre state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes pre derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes second derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes unknown dual variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes nodal loads relating to crack enrichment mode I for last point, if the node requires this information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i))) {
          for (int k = 0; k < enrDOFsizeNode; k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByCrackEnrModeIFirstPoint.get(i)).addPointValue(0.0);            
          }
        }
      }
    //end of loop over nodes of crack enrichment mode I for first point
    }
    
    for (int i = 0; i < nodesToBeEnrichedByCrackEnrModeILastPoint.size(); i++) {
      ArrayList<Double> crackTip = new ArrayList<Double>();
      crackTip.add(this.lastPoint.getX());
      crackTip.add(this.lastPoint.getY());
      crackTip.add(this.lastPoint.getZ());
      for (int j = 0; j < enrichedNodesByCrackEnrLastPoint.size(); j++) {
        Node currentNode = enrichedNodesByCrackEnrLastPoint.get(j);
        ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE");
        for (int k = 0; k < enrichmentArray.size(); k++) {
          if (enrichmentArray.get(k).getLabel().equals(enrichmentCrackI.getLabel())) {
            ((CrackEnrichmentModeI) enrichmentArray.get(k)).setInitialPoint(crackTip);
          }
          if (enrichmentArray.get(k).getLabel().equals(enrichmentCrackII.getLabel())) {
            ((CrackEnrichmentModeII) enrichmentArray.get(k)).setInitialPoint(crackTip);
          }
        }
      }
      // Assigns crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.ENRICHMENT_TYPE)) {
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentCrackI);
        ((ArrayList<EnrichmentType>) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.ENRICHMENT_TYPE)).add(enrichmentCrackII);
      } else {
        ArrayList<EnrichmentType> enrich = new ArrayList<EnrichmentType>();
        enrich.add(enrichmentCrackI);
        enrich.add(enrichmentCrackII);
        nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).setNodeValues(Node.ENRICHMENT_TYPE, enrich);
      }
      
      enrichmentCrackI.setInitialPoint(crackTip);
      enrichmentCrackII.setInitialPoint(crackTip);
      
      // Includes DOFLabels relating to crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.DOF_LABELS)) {
        for (int j = 0; j < dOFLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-crackModeIEnrP2-" + dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          ((StringPointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.DOF_LABELS))
          .addPointValue(label + "-crackModeIIEnrP2-" + dOFLabels.get(j));
        }
      } else {
        StringPointValues spvDOFLabels = new StringPointValues();
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-crackModeIEnrP2-" + dOFLabels.get(j));
        }
        for (int j = 0; j < dOFLabels.size(); j++) {
          spvDOFLabels.addPointValue(label + "-crackModeIIEnrP2-" + dOFLabels.get(j));
        }
        nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).setNodeValues(Node.DOF_LABELS, spvDOFLabels);  
      }
      
      int enrDOFsizeNode = 2 * dOFLabels.size();
//      enrDOFsizeNode = dOFLabels.size();
      
      // Includes restraint relating to crack enrichment mode I for last point
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.RESTRAINTS)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          // ((BooleanPointValues) nodesToBeEnriched.get(i).getNodeValues().get(Node.RESTRAINTS)).addPointValue(false);
          ((BooleanPointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.RESTRAINTS))
          .addPointValue(((BooleanPointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.RESTRAINTS)).getBooleanPointValue(j));
        }
      }
      
      // Includes mass relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_A)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_A)).addPointValue(0.0);
        }
      }     
      
      // Includes damping relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_B)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_B)).addPointValue(0.0);
        }
      }
      
      // Includes spring relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.COEFFICIENTS_C)).addPointValue(0.0);
        }
      }
      
      // Includes pre state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
    
      // Includes element pre state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(ElementNode.ELEMENT_PRE_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes pre derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.PRE_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes second derived state variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.SECOND_DERIVED_STATE_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes unknown dual variable relating to crack enrichment mode I for last point, if the node requires this information.
      if (nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        for (int j = 0; j < enrDOFsizeNode; j++) {
          ((DoublePointValues) nodesToBeEnrichedByCrackEnrModeILastPoint.get(i).getNodeValues().get(Node.UNKNOWN_DUAL_VARIABLE)).addPointValue(0.0);
        }
      }
      
      // Includes nodal loads relating to crack enrichment mode I for last point, if the node requires this information.
      for (int j = 0; j < model.getLoadingList().size(); j++) {
        if (model.getLoadingList().get(j).getNodalValues().containsKey(nodesToBeEnrichedByCrackEnrModeILastPoint.get(i))) {
          for (int k = 0; k < enrDOFsizeNode; k++) {
            model.getLoadingList().get(j).getNodalValues().get(nodesToBeEnrichedByCrackEnrModeILastPoint.get(i)).addPointValue(0.0);            
          }
        }
      }
    //end of loop over nodes of crack enrichment mode I for last point
    }
    
    // Print the enriched nodes due to this discontinuity.
    if (enrichedNodesByHeaviside.size() > 0) {
      System.out.println("\nHeavisied enriched nodes due to the discontinuity " + label + ":");
      for (int i = 0; i < enrichedNodesByHeaviside.size(); i++) {
        System.out.println(enrichedNodesByHeaviside.get(i).getLabel());
      }
    }
    
    if (nearTipEnrFirst) {
      System.out.println("\nNearTip enriched nodes due to the discontinuity " + label + " for First crack tip:");
      for (int i = 0; i < enrichedNodesByNearTipFuncFirstPoint.size(); i++) {
        System.out.println(enrichedNodesByNearTipFuncFirstPoint.get(i).getLabel());
      }
    }
    
    if (nearTipEnrLast) {
      System.out.println("\nNearTip enriched nodes due to the discontinuity " + label + " for Last crack tip:");
      for (int i = 0; i < enrichedNodesByNearTipFuncLastPoint.size(); i++) {
        System.out.println(enrichedNodesByNearTipFuncLastPoint.get(i).getLabel());
      }
    }
    
    if (polyEnr) {
      System.out.println("\nPolynomial enriched nodes due to the discontinuity " + label + ":");
      for (int i = 0; i < enrichedNodesByPolyFunction.size(); i++) {
        System.out.println(enrichedNodesByPolyFunction.get(i).getLabel());
      }
    }
    
    if (crackEnrFirst) {
      System.out.println("\nCrackModeI enriched nodes due to the discontinuity " + label + " for First crack tip:");
      for (int i = 0; i < enrichedNodesByNearTipFuncFirstPoint.size(); i++) {
        System.out.println(enrichedNodesByNearTipFuncFirstPoint.get(i).getLabel());
      }
    }
    
    if (crackEnrLast) {
    //      enrichedNodesByCrackEnrLastPoint = new ArrayList<Node>();
      System.out.println("\nCrackModeI enriched nodes due to the discontinuity " + label + " for Last crack tip:");
      for (int i = 0; i < enrichedNodesByNearTipFuncLastPoint.size(); i++) {
        System.out.println(enrichedNodesByNearTipFuncLastPoint.get(i).getLabel());
      }
    }
  }
  
  /**
   * 
   */
  public void removeNodeFromList(String enrichType) {
    for (int i = 0; i < this.elemDiscontinuity.size(); i++) {
      if (this.elemDiscontinuity.get(i).isSplit()) {
        for (int l = 0; l < this.elemDiscontinuity.get(i).getIncidence().size(); l++) {
          Node currentNode = this.elemDiscontinuity.get(i).getIncidence().get(l);
          IPoint3d pIni = (IPoint3d) this.elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
          IPoint3d pFin = (IPoint3d) this.elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
          if (!this.isEnrichableNode(currentNode, pIni, pFin)) {
            for (int j = 0; j < this.enrichedNodesByHeaviside.size(); j++) {
              if (this.enrichedNodesByHeaviside.get(j).getLabel().equals(currentNode.getLabel())) {
                this.enrichedNodesByHeaviside.remove(j);
                break;
              }
            }
            ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing the
                                                                                                          // enrichment matrix
            int numberOfEnrichTypes = enrichmentArray.size();
            int problemDimension = this.elemDiscontinuity.get(i).getLocalCartesianNodalCoordsMatrix().getNumCol();
            int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
            DoublePointValues stateVariable = new DoublePointValues();
            
            if (numberOfEnrichTypes == 1) {
              // this node has only Heaviside enrichment function
              if (problemDimension == 2) {
                if (this.elemDiscontinuity.get(i).getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                  StringPointValues newDofLabel = new StringPointValues();
                  newDofLabel.addPointValue("W");
                  newDofLabel.addPointValue("Rx");
                  newDofLabel.addPointValue("Ry");
                  currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                  BooleanPointValues newRestraints = new BooleanPointValues();
                  newRestraints.addPointValue(false);
                  newRestraints.addPointValue(false);
                  newRestraints.addPointValue(false);
                  currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                  ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                  currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
                  //1st dof
                  double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                  stateVariable.addDoublePointValue(0, stateVar);

                  // 2nd dof
                  stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                  stateVariable.addDoublePointValue(1, stateVar);
                  
                  // 3rd dof
                  stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                  stateVariable.addDoublePointValue(2, stateVar);

                  currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

//                  for (int k = 3; k < numberOfNodalDofLabels - 3; k++) {
//                    currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
//                  }
                  
                } else {
                  StringPointValues newDofLabel = new StringPointValues();
                  newDofLabel.addPointValue("dx");
                  newDofLabel.addPointValue("dy");
                  currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                  BooleanPointValues newRestraints = new BooleanPointValues();
                  newRestraints.addPointValue(false);
                  newRestraints.addPointValue(false);
                  currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                  ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                  currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);

                  double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                  stateVariable.addDoublePointValue(0, stateVar);

                  // 2nd dof
                  stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                  stateVariable.addDoublePointValue(1, stateVar);

                  currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);

//                  for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
//                    currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
//                  }
                }
              }
              if (problemDimension == 3) {
                StringPointValues newDofLabel = new StringPointValues();
                newDofLabel.addPointValue("dx");
                newDofLabel.addPointValue("dy");
                newDofLabel.addPointValue("dz");
                currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                BooleanPointValues newRestraints = new BooleanPointValues();
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                newRestraints.addPointValue(false);
                currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
                ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
                currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
                //1st dof
                double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
                stateVariable.addDoublePointValue(0, stateVar);

                // 2nd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
                stateVariable.addDoublePointValue(1, stateVar);
                
                // 3rd dof
                stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
                stateVariable.addDoublePointValue(2, stateVar);

                currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
              }
            } else {
              StringPointValues newDofLabel = new StringPointValues();
              // there are other enrichment types along with Heaviside
              // enrichment for this node
              if (problemDimension == 2) {
                if (this.elemDiscontinuity.get(i).getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
                  newDofLabel.addPointValue("W");
                  newDofLabel.addPointValue("Rx");
                  newDofLabel.addPointValue("Ry");
                  for (int k = 3; k < numberOfNodalDofLabels; k++) {
                    if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals(label + "-discEnr-" + k)) {
                      newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                    }
                  }
                  
                } else {
                  newDofLabel.addPointValue("dx");
                  newDofLabel.addPointValue("dy");
                  for (int k = 2; k < numberOfNodalDofLabels; k++) {
                    if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals(label + "-discEnr-" + k)) {
                      newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                    }
                  }
                  currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
                }
              }
              if (problemDimension == 3) {
                newDofLabel.addPointValue("dx");
                newDofLabel.addPointValue("dy");
                newDofLabel.addPointValue("dz");
                for (int k = 3; k < numberOfNodalDofLabels; k++) {
                  if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals(label + "-discEnr-" + k)) {
                    newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
                  }
                }
              }
              BooleanPointValues newRestraints = new BooleanPointValues();
              for (int k = 0; k < newDofLabel.getSize(); k++) {
                newRestraints.addPointValue(false);
              }
              currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
              ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
              for (int k = 0; k < numberOfEnrichTypes; k++) {
                if (!enrichmentArray.get(k).getLabel().equals("enrichmentDiscontinuous")) {
                  newEnrichmentArray.add(enrichmentArray.get(k));
                }
              }
              currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
              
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
            
              // Includes element pre state variable if the node requires this information.
              if (currentNode.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
                currentNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, newDoublePointValues);
              }
              
              // Includes pre derived state variable if the node requires this information.
              if (currentNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
                currentNode.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, newDoublePointValues);
              }
              
              // Includes derived state variable if the node requires this information.
              if (currentNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
                currentNode.setNodeValues(Node.DERIVED_STATE_VARIABLE, newDoublePointValues);
              }
              
              // Includes second derived state variable if the node requires this information.
              if (currentNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
                currentNode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, newDoublePointValues);
              }
              
              // Includes unknown dual variable if the node requires this information.
              if (currentNode.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
                currentNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, newDoublePointValues);
              }
              
              // Includes nodal loads if the node requires this information.
//              for (int j = 0; j < model.getLoadingList().size(); j++) {
//                if (model.getLoadingList().get(j).getNodalValues().containsKey(currentNode)) {
//                  for (int k = 0; k < 2 * dOFLabels.size(); k++) {
//                    model.getLoadingList().get(j).getNodalValues().get(currentNode).addPointValue(0.0);            
//                  }
//                }
//              }
            }
          }
        }
      }
    }
  }
  
  /**
   * 
   */
  public void removeNodeFromList(Node currentNode, String firstOrLastPoint) {
    ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing the
    // enrichment matrix
    int numberOfEnrichTypes = enrichmentArray.size();
    int problemDimension = this.elemDiscontinuity.get(0).getLocalCartesianNodalCoordsMatrix().getNumCol();
    int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
    DoublePointValues stateVariable = new DoublePointValues();
    
    if (numberOfEnrichTypes == 1) {
      // this node has only Crack enrichment function
      if (problemDimension == 2) {
        if (this.elemDiscontinuity.get(0).getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
          StringPointValues newDofLabel = new StringPointValues();
          String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
          String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
          String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);
          newDofLabel.addPointValue(dof3);
          currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
          BooleanPointValues newRestraints = new BooleanPointValues();
          newRestraints.addPointValue(false);
          newRestraints.addPointValue(false);
          newRestraints.addPointValue(false);
          currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          //1st dof
          double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
          stateVariable.addDoublePointValue(0, stateVar);
          
          // 2nd dof
          stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
          stateVariable.addDoublePointValue(1, stateVar);
          
          // 3rd dof
          stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
          stateVariable.addDoublePointValue(2, stateVar);
          
          currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
        
        } else {
          StringPointValues newDofLabel = new StringPointValues();
          String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
          String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);
          currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
          BooleanPointValues newRestraints = new BooleanPointValues();
          newRestraints.addPointValue(false);
          newRestraints.addPointValue(false);
          currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
          ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
          currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
          //1st dof
          double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
          stateVariable.addDoublePointValue(0, stateVar);
          
          // 2nd dof
          stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
          stateVariable.addDoublePointValue(1, stateVar);
          
          currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
        }
      }
      if (problemDimension == 3) {
        StringPointValues newDofLabel = new StringPointValues();
        String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
        String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
        String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(3);
        newDofLabel.addPointValue(dof1);
        newDofLabel.addPointValue(dof2);
        newDofLabel.addPointValue(dof3);
        currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
        BooleanPointValues newRestraints = new BooleanPointValues();
        newRestraints.addPointValue(false);
        newRestraints.addPointValue(false);
        newRestraints.addPointValue(false);
        currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
        ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
        currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
        //1st dof
        double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
        stateVariable.addDoublePointValue(0, stateVar);
        
        // 2nd dof
        stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
        stateVariable.addDoublePointValue(1, stateVar);
        
        // 3rd dof
        stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(2);
        stateVariable.addDoublePointValue(2, stateVar);
        
        currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
      }
    } else {
      //labels of the different enrichment types
      ArrayList<String> enrichLabels = new ArrayList<String>();
      enrichLabels.add("-crackModeIEnrP1-");
      enrichLabels.add("-crackModeIIEnrP1-");
      enrichLabels.add("-crackModeIEnrP2-");
      enrichLabels.add("-crackModeIIEnrP2-");
      enrichLabels.add("-nearTipEnrP1-");
      enrichLabels.add("-nearTipEnrP2-");
//      enrichLabels.add("-Poly-");
      
//      int PolyEnrParamSize = 0;
//      boolean PolyEnrichment = false;
      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      for (int k = 0; k < numberOfEnrichTypes; k++) {
        if (!enrichmentArray.get(k).getLabel().equals(label + "-crackModeIEnrP1") && 
            !enrichmentArray.get(k).getLabel().equals(label + "-crackModeIIEnrP1") &&
            !enrichmentArray.get(k).getLabel().equals(label + "-crackModeIEnrP2") && 
            !enrichmentArray.get(k).getLabel().equals(label + "-crackModeIIEnrP2") && 
//            !enrichmentArray.get(k).getLabel().equals(label + "-Poly") &&
            !enrichmentArray.get(k).getLabel().equals(label + "-nearTipEnrP1") && 
            !enrichmentArray.get(k).getLabel().equals(label + "-nearTipEnrP2")) {
          newEnrichmentArray.add(enrichmentArray.get(k));
        }
//        if(enrichmentArray.get(k).getLabel().equals(label + "-Poly")) {
//          PolyEnrParamSize = ((PolynomialEnrichment) enrichmentArray.get(k)).getNumberOfParameters();
//          PolyEnrichment = true;
//        }
      }
      currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
      
      StringPointValues newDofLabel = new StringPointValues();
      // there are other enrichment types along with Heaviside
      // enrichment for this node
      if (problemDimension == 2) {
        if (this.elemDiscontinuity.get(0).getAnalysisModel() instanceof GFemReissnerMindlinPlate) {
          String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
          String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
          String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);
          newDofLabel.addPointValue(dof3);
          for (int k = 3; k < numberOfNodalDofLabels; k++) {
            //I tried to use the following for loop to remove nodal dofs, but I had 'Java heap space' problem.
            //If your machine has enough amount of RAM, feel free to use this for loop instead of if condition.
//            for (int j = 0; j < enrichLabels.size(); j++) {
//              for (int i = 0; i < newDofLabel.getSize(); i++) {
//                if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + enrichLabels.get(j) + newDofLabel.getDoublePointValue(i))) {
//                  newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
//                }
//              }
//            }
            if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP2-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP2-" + dof3) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP2-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP2-" + dof3) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP1-" + dof1) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP1-" + dof2) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP1-" + dof3) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP1-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP1-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP1-" + dof3) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP1-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP1-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP1-" + dof3) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP2-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP2-" + dof3)) {
              
              newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
            }
//            if (PolyEnrichment) {
//              for (int i = 0; i < PolyEnrParamSize; i++) {
//                if(!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-polyEnr-" + dof1 + Integer.toString(k)) && 
//                    !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-polyEnr-" + dof2 + Integer.toString(k)) &&
//                    !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-polyEnr-" + dof3 + Integer.toString(k))) {
//                  
//                  newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
//                }
//              }
//            }
          } 
        } else {
          String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
          String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
          newDofLabel.addPointValue(dof1);
          newDofLabel.addPointValue(dof2);
          for (int k = 2; k < numberOfNodalDofLabels; k++) {
//            boolean PolyEnrDOF = false;
//            if (PolyEnrichment) {
//              for (int i = 0; i < PolyEnrParamSize; i++) {
//                if(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-polyEnr-" + dof1 + Integer.toString(k)) || 
//                    currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-polyEnr-" + dof2 + Integer.toString(k))) {
//                  
//                  PolyEnrDOF = true;
//                  break;
//                }
//              }
//              if(!PolyEnrDOF) {
//                newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
//              }
            if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP2-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP2-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP1-" + dof1) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIEnrP1-" + dof2) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP1-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-crackModeIIEnrP1-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP1-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP1-" + dof2) &&
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP2-" + dof1) && 
                !currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + "-nearTipEnrP2-" + dof2)) {
                
                newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
            }
          }
        }
      }
      if (problemDimension == 3) {
        String dof1 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(0);
        String dof2 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(1);
        String dof3 = currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(2);
        newDofLabel.addPointValue(dof1);
        newDofLabel.addPointValue(dof2);
        newDofLabel.addPointValue(dof3);
        for (int k = 3; k < numberOfNodalDofLabels; k++) {
          for (int j = 0; j < enrichLabels.size(); j++) {
            for (int i = 0; i < newDofLabel.getSize(); i++) {
              if (!currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k).equals(label + enrichLabels.get(j) + newDofLabel.getDoublePointValue(i))) {
                newDofLabel.addPointValue(currentNode.getNodeValues("DOF_LABELS").getStringPointValue().get(k));
              }
            }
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
      
      // Includes element pre state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(ElementNode.ELEMENT_PRE_STATE_VARIABLE)) {
        currentNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, newDoublePointValues);
      }
      
      // Includes pre derived state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.PRE_DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.PRE_DERIVED_STATE_VARIABLE, newDoublePointValues);
      }
      
      // Includes derived state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.DERIVED_STATE_VARIABLE, newDoublePointValues);
      }
      
      // Includes second derived state variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.SECOND_DERIVED_STATE_VARIABLE)) {
        currentNode.setNodeValues(Node.SECOND_DERIVED_STATE_VARIABLE, newDoublePointValues);
      }
      
      // Includes unknown dual variable if the node requires this information.
      if (currentNode.nodeValuesContainsKey(Node.UNKNOWN_DUAL_VARIABLE)) {
        currentNode.setNodeValues(Node.UNKNOWN_DUAL_VARIABLE, newDoublePointValues);
      }
    }
    
    if (firstOrLastPoint.equals("FirstPoint")) {
      for (int i = 0; i < this.enrichedNodesByNearTipFuncFirstPoint.size(); i++) {
        if (this.enrichedNodesByNearTipFuncFirstPoint.get(i).getCoords()[0] == currentNode.getCoords()[0] &&
            this.enrichedNodesByNearTipFuncFirstPoint.get(i).getCoords()[1] == currentNode.getCoords()[1] &&
            this.enrichedNodesByNearTipFuncFirstPoint.get(i).getCoords()[2] == currentNode.getCoords()[2]) {
          this.enrichedNodesByNearTipFuncFirstPoint.remove(0);
        }
      } 
    }
    
    if (firstOrLastPoint.equals("LastPoint")) {
      for (int i = 0; i < this.enrichedNodesByNearTipFuncLastPoint.size(); i++) {
        if (this.enrichedNodesByNearTipFuncLastPoint.get(i).getCoords()[0] == currentNode.getCoords()[0] &&
            this.enrichedNodesByNearTipFuncLastPoint.get(i).getCoords()[1] == currentNode.getCoords()[1] &&
            this.enrichedNodesByNearTipFuncLastPoint.get(i).getCoords()[2] == currentNode.getCoords()[2]) {
          this.enrichedNodesByNearTipFuncLastPoint.remove(0);
        }
      } 
    }
  }
  
  /**
   * A method to calculate the SIFs and return the status of crack propagation and its required parameters.
   * @param point
   * @param theta0
   * @return crack propagations status and propagation Theta
   * @throws Exception
   */
  public ArrayList<Double> getCrackPropagationStatus(IPoint3d point, double theta0, int firstOrLastPoint) throws Exception {
    ArrayList<Double> CrackPropagationData = new ArrayList<Double>(); 
    double canPropagate = 0;
    double theta = 0;
    computeInteractionIntegral interacIntegral;
    stressMethod stressMeth;
    double KI = 0;
    double KII = 0;
    double KIII = 0;
    double Kc = this.model.getMaterialsList().get(0).getMaterialValues("FRACTURE_TOUGHNESS");
  
    String pointName = "";
    if (firstOrLastPoint == 1) {
      pointName = "First CrackTip Point";
    } else if (firstOrLastPoint == 2) {
      pointName = "Last CrackTip Point";
    }
    
    if (this.fractureMode == 1 || this.fractureMode == 2 || this.fractureMode == 3) {
      int[] fracModes = {this.fractureMode};
      interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model);
      if (this.model.getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
//        if (firstOrLastPoint == 1) {
//          //First crack tip
//          if (this.totalCrackLenghFirst > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegPlateTractionCrack().get(this.fractureMode - 1);
//            
//          } else if (this.totalCrackLenghFirst == 0) {
//            KI = interacIntegral.getInteractionIntegralPlate().get(this.fractureMode - 1);
//          }
//        } else if (firstOrLastPoint == 2) {
//          //Last crack tip
//          if (this.totalCrackLenghLast > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegPlateTractionCrack().get(this.fractureMode - 1);
//            
//          } else if (this.totalCrackLenghLast == 0) {
            KI = interacIntegral.getInteractionIntegralPlate().get(this.fractureMode - 1);
//          }
//        }
      } else {
//        if (firstOrLastPoint == 1) {
//          //First crack tip
//          if (this.totalCrackLenghFirst > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(this.fractureMode - 1);
//            
//          } else if (this.totalCrackLenghFirst == 0) {
//            KI = interacIntegral.getInteractionIntegral().get(this.fractureMode - 1);
//          }
//        } else if (firstOrLastPoint == 2) {
//          //Last crack tip
//          if (this.totalCrackLenghLast > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(this.fractureMode - 1);
//            
//            
//          } else if (this.totalCrackLenghLast == 0) {
            KI = interacIntegral.getInteractionIntegral().get(this.fractureMode - 1);
//          }
//        }
      }
      System.out.println("mode_" + Integer.toString(this.fractureMode) + " SIF of the " + pointName + " is " + KI);
      
      if (Math.abs(KI) >= Kc) {
        canPropagate = 1;
      }
      
      if (this.fractureMode == 1) {
        //having the same theta for the mode_I
        theta = theta0;
      } else {
        
      }
      CrackPropagationData.add(canPropagate);
      CrackPropagationData.add(theta);
    }
    
    if (this.model.getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
      if (this.fractureMode == 4) {
        int[] fracModes = {1, 2};
        interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model);
//        if (firstOrLastPoint == 1) {
//          //First crack tip
//          if (this.totalCrackLenghFirst > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(0);
//            KII = interacIntegral.getInteractIntegTractionCrack().get(1);
//            
//          } else if (this.totalCrackLenghFirst == 0) {
//            KI = interacIntegral.getInteractionIntegral().get(0);
//            KII = interacIntegral.getInteractionIntegral().get(1);
//          }
//        } else if (firstOrLastPoint == 2) {
//          //Last crack tip
//          if (this.totalCrackLenghLast > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(0);
//            KII = interacIntegral.getInteractIntegTractionCrack().get(1);
//            
//          } else if (this.totalCrackLenghLast == 0) {
//            KI = interacIntegral.getInteractionIntegral().get(0);
//            KII = interacIntegral.getInteractionIntegral().get(1);
//          }
//        }
//        System.out.println("modeI SIF of the " + pointName + " is " + KI);
//        System.out.println("modeII SIF of the " + pointName + " is " + KII);
        
        KI = interacIntegral.getInteractionIntegralPlate().get(0);
        KII = interacIntegral.getInteractionIntegralPlate().get(1);
        
        if ((Math.pow(KI, 2) + Math.pow(KII, 2)) >= Math.pow(Kc, 2)) {
          canPropagate = 1;
          
          double ratio = KII / KI;
          double A = -2.0 * (ratio);
          double B = 0;
//          if (KII > 0) {
//            B = 1.0 - Math.sqrt(1.0 + 8.0 * ratio * ratio);
//          } else if (KII < 0) {
            B = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);
//          }
          theta = 2.0 * Math.atan2(A, B);
          
          if (theta > (2 * Math.PI)) {
            double value = theta % (2 * Math.PI);
            theta = value * (2 * Math.PI);
            value = theta % (2 * Math.PI);
            theta = value * (2 * Math.PI);
          }
          
          
          double ratio_1 = KI / KII;
          double B_1 = 0;
          if (KII > 0) {
            B_1 = 0.25 * (ratio_1 - Math.sqrt(ratio_1 * ratio_1 + 8));
          } else if (KII < 0) {
            B_1 = 0.25 * (ratio_1 + Math.sqrt(ratio_1 * ratio_1 + 8));
          }
          double theta_1 = 2.0 * Math.atan(B_1);
          
          if (theta_1 > (2 * Math.PI)) {
            double value = theta_1 % (2 * Math.PI);
            theta_1 = value * (2 * Math.PI);
            value = theta_1 % (2 * Math.PI);
            theta_1 = value * (2 * Math.PI);
          }
          
          if (firstOrLastPoint == 1) {
            theta += this.firstTheta0;
            theta_1 += this.firstTheta0;
//            if(Math.abs(theta - this.firstTheta0) > Math.PI/9) {
//              if (theta < this.firstTheta0) {
//                theta = this.firstTheta0 - Math.PI/15;
//              } else if (theta > this.firstTheta0) {
//                theta = this.firstTheta0 + Math.PI/15;
//              } else {
//                theta = this.firstTheta0;
//              }
//            }
          } else if (firstOrLastPoint == 2) {
            theta += this.lastTheta0;
            theta_1 += this.lastTheta0;
//            if(Math.abs(theta - this.lastTheta0) > Math.PI/9) {
//              if (theta < this.lastTheta0) {
//                theta = this.lastTheta0 - Math.PI/15;
//              } else if (theta > this.lastTheta0) {
//                theta = this.lastTheta0 + Math.PI/15;
//              } else {
//                theta = this.lastTheta0;
//              }
//            }
          }
          
          System.out.println("Theta of the " + pointName + " is " + Math.toDegrees(theta));
          System.out.println("Theta of the " + pointName + " is (new) " + Math.toDegrees(theta_1));
          
//          CrackPropagationData.add(canPropagate);
//          CrackPropagationData.add(theta);

          //Stress method approach
          ArrayList<Element> elem = new ArrayList<Element>();
          if (firstOrLastPoint == 1) {
            elem.add(this.firstElement);
          } else if (firstOrLastPoint == 2) {
            elem.add(this.lastElement);
          }
          stressMeth = new stressMethod(point, theta0, elem, model, 0.075, 0.55);
          double KI_SM = stressMeth.getKiPlate();
          double KII_SM = stressMeth.getKiiPlate();
          System.out.println("modeI SIF of the " + pointName + " is, stress method: " + KI_SM);
          System.out.println("modeII SIF of the " + pointName + " is, stress method: " + KII_SM);
//          if ((Math.pow(KI_SM, 2) + Math.pow(KII_SM, 2)) >= Math.pow(Kc, 2)) {
//            canPropagate = 1;
            ratio = KII_SM / KI_SM;
            A = -2.0 * (ratio); 
            B = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);
        
            double theta_s = 2.0 * Math.atan2(A, B);
            if (firstOrLastPoint == 1) {
              theta_s = theta_s + this.firstTheta0;
            } else if (firstOrLastPoint == 2) {
              theta_s = theta_s + this.lastTheta0;
            }
            if (theta_s > (2 * Math.PI)) {
              double value = theta_s % (2 * Math.PI);
              theta_s = value * (2 * Math.PI);
              value = theta_s % (2 * Math.PI);
              theta_s = value * (2 * Math.PI);
            }
            
//            CrackPropagationData.add(canPropagate);
//            CrackPropagationData.add(theta);
            
            System.out.println("Theta of the " + pointName + " is, stress method: " + Math.toDegrees(theta_s));
            
            CrackPropagationData.add(canPropagate);
//            theta = theta_s;
            CrackPropagationData.add(theta);
//          }
          
        } else {
          CrackPropagationData.add(canPropagate);
          theta = theta0;
        }
      } else if (this.fractureMode == 5) {
        
      } else if (this.fractureMode == 6) {
        
      }
    } else {
      if (this.fractureMode == 4) {
        int[] fracModes = {1, 2};
        interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model);
//        if (firstOrLastPoint == 1) {
          //First crack tip
//          if (this.totalCrackLenghFirst > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(0);
//            KII = interacIntegral.getInteractIntegTractionCrack().get(1);
//            
//          } else if (this.totalCrackLenghFirst == 0) {
            KI = interacIntegral.getInteractionIntegral().get(0);
            KII = interacIntegral.getInteractionIntegral().get(1);
//          }
//        } else if (firstOrLastPoint == 2) {
          //Last crack tip
//          if (this.totalCrackLenghLast > 0) {
//            //we have to use corresponding method that deals with crack surface tractions
//            interacIntegral = new computeInteractionIntegral(point, theta0, this.integralRadiusMultiplier, fracModes, model, firstOrLastPoint);
//            KI = interacIntegral.getInteractIntegTractionCrack().get(0);
//            KII = interacIntegral.getInteractIntegTractionCrack().get(1);
//            
//          } else if (this.totalCrackLenghLast == 0) {
//            KI = interacIntegral.getInteractionIntegral().get(0);
//            KII = interacIntegral.getInteractionIntegral().get(1);
//          }
//        }
        System.out.println("modeI SIF of the " + pointName + " is " + KI);
        System.out.println("modeII SIF of the " + pointName + " is " + KII);
        
        if ((Math.pow(KI, 2) + Math.pow(KII, 2)) >= Math.pow(Kc, 2)) {
          canPropagate = 1;
          
          double ratio = KII / KI;
          double A = -2.0 * (ratio);
          double B = 0;
    //      if (KII > 0) {
    //        B = 1.0 - Math.sqrt(1.0 + 8.0 * ratio * ratio);
    //      } else if (KII < 0) {
            B = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);
    //      }
          double theta_2 = 2.0 * Math.atan2(A, B);
          
          double ratio_1 = KI / KII;
          double B_1 = 0;
          if (KII > 0) {
            B_1 = 0.25 * (ratio_1 - Math.sqrt(ratio_1 * ratio_1 + 8));
          } else if (KII < 0) {
            B_1 = 0.25 * (ratio_1 + Math.sqrt(ratio_1 * ratio_1 + 8));
          }
          double theta_1 = 2.0 * Math.atan(B_1);
          
          if (firstOrLastPoint == 1) {
            theta_1 = theta_1 + this.firstTheta0;
            theta_2 = theta_2 + this.firstTheta0;
          } else if (firstOrLastPoint == 2) {
            theta_1 = theta_1 + this.lastTheta0;
            theta_2 = theta_2 + this.lastTheta0;
          }
          
          if (theta_1 > (2 * Math.PI)) {
            double value = theta_1 % (2 * Math.PI);
            theta_1 = value * (2 * Math.PI);
            value = theta_1 % (2 * Math.PI);
            theta_1 = value * (2 * Math.PI);
          }
          if (theta_2 > (2 * Math.PI)) {
            double value = theta_2 % (2 * Math.PI);
            theta_2 = value * (2 * Math.PI);
            value = theta_2 % (2 * Math.PI);
            theta_2 = value * (2 * Math.PI);
          }
          
//          if (firstOrLastPoint == 1) {
//            if (this.crackPropCounterSteps == 1) {
//              theta_1 = theta + this.firstTheta0;
//            } else if (this.crackPropCounterSteps == 2) {
//              
//            } else if (this.crackPropCounterSteps >= 3) {
//              
//            }
//            theta_1 = theta + this.firstTheta0;
//            theta_2 = theta + this.firstTheta0;
//          } else if (firstOrLastPoint == 2) {
//            theta_1 = theta + this.lastTheta0;
//            theta_2 = theta + this.lastTheta0;
//          }
          
          CrackPropagationData.add(canPropagate);
          theta = theta_2;
          CrackPropagationData.add(theta);
          
          System.out.println("Theta of the " + pointName + " is, interctInteg: " + Math.toDegrees(theta_2));
//          System.out.println("Theta of the " + pointName + " is, interctInteg_new: " + Math.toDegrees(theta_1));
          
        } 
        else {
          CrackPropagationData.add(canPropagate);
          theta = theta0;
        }
        
        
        //Stress method approach
        ArrayList<Element> elem = new ArrayList<Element>();
        if (firstOrLastPoint == 1) {
          elem.add(this.firstElement);
        } else if (firstOrLastPoint == 2) {
          elem.add(this.lastElement);
        }
        stressMeth = new stressMethod(point, theta0, elem, model, 0, 0.5);
        double KI_SM = stressMeth.getKI();
        double KII_SM = stressMeth.getKII();
//        System.out.println("modeI SIF of the " + pointName + " is, stress method: " + KI_SM);
//        System.out.println("modeII SIF of the " + pointName + " is, stress method: " + KII_SM);
        if ((Math.pow(KI_SM, 2) + Math.pow(KII_SM, 2)) >= Math.pow(Kc, 2)) {
//          canPropagate = 1;
          double ratio = KII_SM / KI_SM;
          double A = -2.0 * (ratio); 
          double B = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);
      
          double theta_s = 2.0 * Math.atan2(A, B);
          if (firstOrLastPoint == 1) {
            theta_s = theta + this.firstTheta0;
          } else if (firstOrLastPoint == 2) {
            theta_s = theta + this.lastTheta0;
          }
          if (theta_s > (2 * Math.PI)) {
            double value = theta_s % (2 * Math.PI);
            theta_s = value * (2 * Math.PI);
            value = theta_s % (2 * Math.PI);
            theta_s = value * (2 * Math.PI);
          }
          
//          CrackPropagationData.add(canPropagate);
//          CrackPropagationData.add(theta);
          
//          System.out.println("Theta of the " + pointName + " is, stress method: " + Math.toDegrees(theta_s));
          
        }
//        else {
//          CrackPropagationData.add(canPropagate);
//          theta = theta0;
//        }
      }
    }
    
    if (firstOrLastPoint == 1) {
      this.firstTheta0 = theta;
      System.out.println("Total crack incrementation of the " + pointName + " is: " + this.totalCrackLenghFirst);
      
    } else if (firstOrLastPoint == 2) {
      this.lastTheta0 = theta;
      System.out.println("Total crack incrementation of the " + pointName + " is: " + this.totalCrackLenghLast);
    }
    
    return CrackPropagationData;
  }
  
  /**
   * Sets nonlocal stress, referred to the global system, at the provided point.
   * 
   * @param element The element containing the provided point where wants to evaluate the nonlocal stress.
   * @param coords The provided point where wants to evaluate the nonlocal stress.
   * 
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
   * check if a node can be enriched by Heaviside or must neglected during enrichment process.
   * @param node
   * @param pointA
   * @param pointB
   * @return
   */
  public boolean isEnrichableNode(Node node, IPoint3d pointA, IPoint3d pointB) {
    boolean isEnrichable = true;
    double tolerance = 1e-4;
    //find cloud of elements for current node
    ArrayList<Element> listOfElement = new ArrayList<Element>();
    ListIterator<Element> elements = this.model.getElementsList().listIterator();
    while (elements.hasNext()) {
      Element element = elements.next();
      if (ComputationalGeometry.isPointInOrOnPolygon(new IPoint3d(node.getX(), node.getY()), element.getVertices())) {
        listOfElement.add(element);
      }
    } //end of "find cloud of elements for current node"
    
    double oneSidePercentage = 0;
    double theOtherSidePercentage = 0;
  
  //    double leftOrBelowLinePercentage = 0;
  //    double rightOrAboveLinePercentage = 0;
  //
  //    //follow this if crack line is vertical
  //    if(pointB.getX() == pointA.getX()) {
  //      for (int i = 0; i < listOfElement.size(); i++) {
  //        int leftOrBelowLineCount = 0;
  //        int rightOrAboveLineCount = 0;
  //        double area = this.getMyArea(listOfElement.get(i));
  //        //Loop over Element Gauss points
  //        ListIterator<Degeneration> gns = listOfElement.get(i).getDegenerations().listIterator();
  //        while (gns.hasNext()) {
  //          Degeneration degeneration = gns.next();
  //          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  //          double[] natCoordsInCartesian = listOfElement.get(i).getCartesianPointCoords(naturalCoords).getVector();
  //          int natCoordsStatus = ComputationalGeometry.isLeftRightOrOverLine(pointA, pointB, new IPoint3d(natCoordsInCartesian));
  //          if (natCoordsStatus == 1) {
  //            leftOrBelowLineCount += 1;
  //          } else if (natCoordsStatus == 2) {
  //            rightOrAboveLineCount += 1;
  //          }
  //        }
  //        double eachGaussEffectiveArea = area / (listOfElement.get(i).getDegenerations().size());
  //        leftOrBelowLinePercentage += leftOrBelowLineCount * eachGaussEffectiveArea;
  //        rightOrAboveLinePercentage += rightOrAboveLineCount * eachGaussEffectiveArea;
  //      }
  //      
  //      if (ComputationalGeometry.isLeftRightOrOverLine(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 1) {
  //        leftOrBelowLinePercentage = leftOrBelowLinePercentage / (leftOrBelowLinePercentage + rightOrAboveLinePercentage);
  //        if (leftOrBelowLinePercentage < tolerance) {
  //          isEnrichable = false;
  //        }
  //      } else if (ComputationalGeometry.isLeftRightOrOverLine(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 2) {
  //        rightOrAboveLinePercentage = rightOrAboveLinePercentage / (leftOrBelowLinePercentage + rightOrAboveLinePercentage);
  //        if (rightOrAboveLinePercentage < tolerance) {
  //          isEnrichable = false;
  //        }
  //      }
  //    }
  //    
  //    //follow this if crack line is horizontal
  //    if(pointB.getY() == pointA.getY()) {
  //      for (int i = 0; i < listOfElement.size(); i++) {
  //        int leftOrBelowLineCount = 0;
  //        int rightOrAboveLineCount = 0;
  //        double area = this.getMyArea(listOfElement.get(i));
  //        //Loop over Element Gauss points
  //        ListIterator<Degeneration> gns = listOfElement.get(i).getDegenerations().listIterator();
  //        while (gns.hasNext()) {
  //          Degeneration degeneration = gns.next();
  //          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  //          double[] natCoordsInCartesian = listOfElement.get(i).getCartesianPointCoords(naturalCoords).getVector();
  //          int natCoordsStatus = ComputationalGeometry.isBelowOrAboveLine(pointA, pointB, new IPoint3d(natCoordsInCartesian));
  //          if (natCoordsStatus == 1) {
  //            leftOrBelowLineCount += 1;
  //          } else if (natCoordsStatus == 2) {
  //            rightOrAboveLineCount += 1;
  //          }
  //        }
  //        double eachGaussEffectiveArea = area / (listOfElement.get(i).getDegenerations().size());
  //        leftOrBelowLinePercentage += leftOrBelowLineCount * eachGaussEffectiveArea;
  //        rightOrAboveLinePercentage += rightOrAboveLineCount * eachGaussEffectiveArea;
  //      }
  //      
  //      if (ComputationalGeometry.isBelowOrAboveLine(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 1) {
  //        leftOrBelowLinePercentage = leftOrBelowLinePercentage / (leftOrBelowLinePercentage + rightOrAboveLinePercentage);
  //        if (leftOrBelowLinePercentage < tolerance) {
  //          isEnrichable = false;
  //        }
  //      } else if (ComputationalGeometry.isBelowOrAboveLine(pointA, pointB, new IPoint3d(node.getX(), node.getY())) == 2) {
  //        rightOrAboveLinePercentage = rightOrAboveLinePercentage / (leftOrBelowLinePercentage + rightOrAboveLinePercentage);
  //        if (rightOrAboveLinePercentage < tolerance) {
  //          isEnrichable = false;
  //        }
  //      }
  //    }
  
  //follow this if crack line in inclined
  //    if((pointB.getY() != pointA.getY()) && (pointB.getX() != pointA.getX())) {
    for (int i = 0; i < listOfElement.size(); i++) {
      int oneside = 0;
      int theOtherSide = 0;
      double area = this.getMyArea(listOfElement.get(i));
      //Loop over Element Gauss points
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
  //    }
    
    return isEnrichable;
  }
  
  /**
   * Gets the area of the Element.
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
   * @return All points, sequentially, defining this discontinuity (first point up to the last point).
   */
  public ArrayList<IPoint3d> getAllPoints() {
    ArrayList<IPoint3d> allPoints = new ArrayList<IPoint3d>();
    IPoint3d currentPoint = firstPoint;
    boolean isLastPoint = false;
    boolean isInitFirstPoint = false;
    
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
      
    } else if (this.SingleOrDoubleCrackTip == 2) {
      IPoint3d initFirstPoint = this.allFirstPoints.get(0);
      int counter = this.allFirstPoints.size() - 1;
      currentPoint = this.allFirstPoints.get(counter);
      //allPoints.add(currentPoint);
      //adding all first points, starting from last firstPoint to the initial fristPoint
      if (this.allFirstPoints.size() > 1) {
        do {
          if (!this.allFirstPoints.get(counter).isTheSame(currentPoint)) {
            currentPoint = this.allFirstPoints.get(counter);
            if (currentPoint.isTheSame(initFirstPoint)) {
              allPoints.add(currentPoint);
              isInitFirstPoint = true;
            }
            if (!isInitFirstPoint) {
              allPoints.add(currentPoint);
            }
          }
          counter--;
          
        } while (!isInitFirstPoint);
      } else {
        allPoints.add(currentPoint);
      }
    
      //adding all last point, starting from initial first point to the last lastPoint 
      counter = 0;
      currentPoint = initFirstPoint;
      if (this.allLastPoints.size() > 1) {
        do {
          if (!this.allLastPoints.get(counter).isTheSame(currentPoint)) {
            currentPoint = this.allLastPoints.get(counter);
            if (currentPoint.isTheSame(this.lastPoint)) {
              allPoints.add(this.lastPoint);
              isLastPoint = true;
            }
            if (!isLastPoint) {
              allPoints.add(currentPoint);
            }
          }
          counter++;
          
        } while (!isLastPoint);
      } else {
      allPoints.add(this.lastPoint);
    }
    
  //      counter = 0;
  //      currentPoint = initFirstPoint;
  //      do {
  //        if (!this.allLastPoints.get(counter).isTheSame(currentPoint)) {
  //          currentPoint = this.allLastPoints.get(counter);
  //          if (currentPoint.isTheSame(lastPoint)) {
  //            allPoints.add(currentPoint);
  //            isLastPoint = true;
  //          }
  //          if (!isLastPoint) {
  //            allPoints.add(currentPoint);
  //          }
  //        }
  //        counter++;
  //        
  //      } while (!isLastPoint);
  }
  
  //    do {
  //      allPoints.add(currentPoint);
  //      for (int i = 0; i < elemDiscontinuity.size(); i++) {
  //        if (((IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT)).isTheSame(currentPoint)) {
  //          currentPoint = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
  //          if (currentPoint.isTheSame(lastPoint)) {
  //            allPoints.add(currentPoint);
  //            isLastPoint = true;
  //          }
  //          break;
  //        }     
  //      } 
  //    } while (!isLastPoint);
    
    return allPoints;
  }
  
  /**
   * A method to erase extra enrichment functions from the node
   * @param currentNode
   * @param label
   * @param enichmentLabel
   */
  public void eraseExtraDofs(Node currentNode, String label, String enichmentLabel){
    
    GFemElement e = (GFemElement) model.getElementsList().get(0);
    IMatrix cN = e.getLocalCartesianNodalCoordsMatrix();
    int problemDimension = cN.getNumCol();
  
    ArrayList<EnrichmentType> enrichmentArray = currentNode.getArrayNodeValues("ENRICHMENT_TYPE"); // storing the enrichment matrix
  int numberOfEnrichTypes = enrichmentArray.size();
  DoublePointValues stateVariable = new DoublePointValues();
        
  if(numberOfEnrichTypes == 1) {
    if (problemDimension == 2) {
      if (model.getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        StringPointValues newDofLabel = new StringPointValues();
        PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
        newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(2));
        currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
        BooleanPointValues newRestraints = new BooleanPointValues();
        newRestraints.addPointValue(false);
        newRestraints.addPointValue(false);
        newRestraints.addPointValue(false);
        currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
        ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
        currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
      } else {
        StringPointValues newDofLabel = new StringPointValues();
        PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
        newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
        currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
        BooleanPointValues newRestraints = new BooleanPointValues();
        newRestraints.addPointValue(false);
        newRestraints.addPointValue(false);
        currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
        ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
        currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
        
  //          double stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
  //          // nodal enriched displacement
  //          double glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 2);
  //          double finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(0);
  //          stateVariable.addDoublePointValue(0, finalNodalDisp);           
  //          
  //          //2nd dof
  //          stateVar = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1);
  //          glStateVariable = currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(numberOfNodalDofLabels - 1);
  //          finalNodalDisp = stateVar + glStateVariable * nodalDispFromLocalElement.getElement(1);
  //          stateVariable.addDoublePointValue(1, finalNodalDisp);
  //          
  //          currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
  //          
  //          for (int k = 2; k < numberOfNodalDofLabels - 2; k++) {
  //            currentNode.setNodeValues(Node.STATE_VARIABLE, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
  //          }
        for (int k = 0; k < 2; k++) {
          stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
        }
        currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
      }
    }
    if (problemDimension == 3) {
      StringPointValues newDofLabel = new StringPointValues();
      PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
      newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
      newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
      newDofLabel.addPointValue(dofLabels.getStringPointValue(2));
      currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
      BooleanPointValues newRestraints = new BooleanPointValues();
      newRestraints.addPointValue(false);
      newRestraints.addPointValue(false);
      newRestraints.addPointValue(false);
      currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
    }
  } else {
    int numberOfNodalDofLabels = currentNode.getNumberOfDegreesOfFreedom();
    StringPointValues newDofLabel = new StringPointValues();
    //there are other enrichment types along with current enrichment for this node
    if (problemDimension == 2) {
      if (model.getGlobalAnalysisModel() instanceof GFemReissnerMindlinPlate) {
        PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
        newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(2));
        for (int k = 3; k < numberOfNodalDofLabels; k++) {
          if (!dofLabels.getStringPointValue(k).contains(label)) {
            newDofLabel.addPointValue(dofLabels.getStringPointValue(k));
          }
        }
        
      } else {
        PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
        newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
        newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
        
        for (int k = 0; k < 2; k++) {
          stateVariable.addDoublePointValue(k, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
        }
        
        int count = 2;
        for (int k = 2; k < numberOfNodalDofLabels; k++) {
          if (!dofLabels.getStringPointValue(k).contains(label)) {
            newDofLabel.addPointValue(dofLabels.getStringPointValue(k));
            stateVariable.addDoublePointValue(count, currentNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k));
            count++;
          }
        }
        currentNode.setNodeValues(Node.DOF_LABELS, newDofLabel);
        currentNode.setNodeValues(Node.STATE_VARIABLE, stateVariable);
        
      }
    }
    if (problemDimension == 3) {
      PointValues dofLabels = currentNode.getNodeValues(Node.DOF_LABELS);
      newDofLabel.addPointValue(dofLabels.getStringPointValue(0));
      newDofLabel.addPointValue(dofLabels.getStringPointValue(1));
      newDofLabel.addPointValue(dofLabels.getStringPointValue(2));
      for (int k = 3; k < numberOfNodalDofLabels; k++) {
        if (!currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl1") && 
            !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl2") &&
            !currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel().equals("gl3")) {
          newDofLabel.addPointValue(currentNode.getArrayNodeValues("DOF_LABELS").get(k).getLabel());
          }
        }
      }
      BooleanPointValues newRestraints = new BooleanPointValues();
      for (int k = 0; k < newDofLabel.getSize(); k++) { 
        newRestraints.addPointValue(false);
      }
      currentNode.setNodeValues(Node.RESTRAINTS, newRestraints);
      ArrayList<EnrichmentType> newEnrichmentArray = new ArrayList<EnrichmentType>();
      for (int k = 0; k < numberOfEnrichTypes; k++) {
        if (!enrichmentArray.get(k).getLabel().equals(enichmentLabel)) {
          newEnrichmentArray.add(enrichmentArray.get(k));
        }
      }
      currentNode.setNodeValues(Node.ENRICHMENT_TYPE, newEnrichmentArray);
    }
  }
  
  //b is global coordinate and e1 is the element where global coordinate lies on that
  @SuppressWarnings("static-access")
  public IVector giveMeDisplacement (double[] b, GFemElement e1){
    GFemElement e2 = e1;
    if (((GFemElement) e1).isStep3()) {
      e2 = ((GFemElement) e1.getElementValues("GLOBAL_ELEMENT"));
    e2.setElementValues(e2.STEP_GL , 2);
  }
  double[] g = e1.getNaturalCoords(new IPoint3d(b[0], b[1])).getCoords();
  double[] nodalDisplacementOnDouble = e1.getStateVariables();
  IVector displacement = null;
  IMatrix shapeFunction = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
  IMatrix cN = e1.getLocalCartesianNodalCoordsMatrix();
  IMatrix localDerivates = new IMatrix(IMatrix.identity(3));
  IMatrix shapeFunc = e1.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cN);
  int problemDimension = cN.getNumCol();
  //
  if (problemDimension == 2) {
    if (e1.getAnalysisModel() instanceof GFemReissnerMindlinPlate){
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec); 
    //
      } else {
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }
        IMatrix shapeF = ((EnrichedShape) e1.getShape()).getShapeFunction(g, e1);
        displacement = shapeF.mulDiagonal(nodalDisplacement);
      }
    } else if (problemDimension == 3) {
      IVector nodalDisplacementOnDoubleVec = new IVector(nodalDisplacementOnDouble);
      displacement = shapeFunc.mul(nodalDisplacementOnDoubleVec);
    }
    if (((GFemElement) e1).isStep3()) {
      e2.setElementValues(e2.STEP_GL , 3);
    }
    return displacement;
  }
  
  /**
   * @return the enrichment
   */
  public DiscontinuousEnrichment getEnrichment() {
    return enrichmentDiscontinuous;
  }
  
  /**
   * @param enrichment the enrichment to set
   */
  public void setEnrichment(DiscontinuousEnrichment enrichment) {
    this.enrichmentDiscontinuous = enrichment;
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
  public ArrayList<Node> getEnrichedNodesByHeaviside() {
    return enrichedNodesByHeaviside;
  }
  
  /**
   * @param enrichedNodes the enrichedNodes to set
   */
  public void setEnrichedNodesByHeaviside(ArrayList<Node> enrichedNodesHeaviside) {
    this.enrichedNodesByHeaviside = enrichedNodesHeaviside;
  }
  
  public ArrayList<Node> getEnrichedNodesByNearTipFuncLastPoint() {
    return enrichedNodesByNearTipFuncLastPoint;
  }
  
  public void setEnrichedNodesByNearTipFuncLastPoint(ArrayList<Node> enrichedNodesByNearTipFunc) {
    this.enrichedNodesByNearTipFuncLastPoint = enrichedNodesByNearTipFunc;
  }
  
  public ArrayList<Node> getEnrichedNodesByNearTipFuncFirstPoint() {
    return enrichedNodesByNearTipFuncFirstPoint;
  }
  
  public void setEnrichedNodesByNearTipFuncFirstPoint(ArrayList<Node> enrichedNodesByNearTipFunc) {
    this.enrichedNodesByNearTipFuncFirstPoint = enrichedNodesByNearTipFunc;
  }
  
  public stressMethod getStressMethod() {
    return stressMethod;
  }
  
  public void setStressMethod(stressMethod stressMethod) {
    this.stressMethod = stressMethod;
  }
  
  public computeInteractionIntegral getInteracIntegral() {
    return interacIntegral;
  }
  
  public void setInteracIntegral(computeInteractionIntegral interacIntegral) {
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

}