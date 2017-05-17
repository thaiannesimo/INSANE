package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ListIterator;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CrackingConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.ConcreteCohesiveCrack;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.DiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableDiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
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

/**
 * A class representing a discontinuity by SGFEM.
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since May 2017
 */
public class DiscontinuityBySGfem extends DiscontinuityByGfem {
  
  public DiscontinuityBySGfem (){
    
  }
  
  public DiscontinuityBySGfem (IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model, EnrichmentType enrichment){
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
    this.enrichment2 = (StableDiscontinuousEnrichment) enrichment;
    this.enrichment2.setDiscontinuity(this);
    
    this.buildNotchSGfem();
  }
  
  private void buildNotchSGfem() {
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
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT, firstPoint);
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT, lastPoint);
    } else {
      // The first element.
      elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT, firstPoint);
      for (int i = 0; i < elemDiscontinuity.get(0).getVertices().size(); i++) {
        pIni = elemDiscontinuity.get(0).getVertices().get(i);
        if ((i + 1) != elemDiscontinuity.get(0).getVertices().size()) {
          pFin = elemDiscontinuity.get(0).getVertices().get(i + 1);
        } else {
          pFin = elemDiscontinuity.get(0).getVertices().get(0);
        }
        if (ComputationalGeometry.intersects(firstPoint, lastPoint, pIni, pFin)) {
          elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT,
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
          elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT,
              ComputationalGeometry.intersection(firstPoint, lastPoint, pIni, pFin));
          break;
        }
      }
      elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT, lastPoint);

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
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT,
                    intersection.get(0));
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT,
                    intersection.get(1));
              } else {
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT,
                    intersection.get(1));
                elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT,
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
      pIni = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) elemDiscontinuity.get(i).getElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT);
      System.out.println(elemDiscontinuity.get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY() + " "
          + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.
    ArrayList<Node> nodesNotEnriched = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      // The single element.
      firstElementEdges = elemDiscontinuity.get(0).getShape().getLines(elemDiscontinuity.get(0).getIncidence());

      if (ComputationalGeometry.isPointInPolygon(firstPoint, elemDiscontinuity.get(0).getVertices())
          && ComputationalGeometry.isPointInPolygon(lastPoint, elemDiscontinuity.get(0).getVertices())) {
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
    }

    // Sets nodes to be enriched.
    ArrayList<Node> nodesToBeEnriched = new ArrayList<Node>();
    for (int i = 0; i < elemDiscontinuity.size(); i++) {
      for (int j = 0; j < elemDiscontinuity.get(i).getIncidence().size(); j++) {
        if (!nodesNotEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())
            && !nodesToBeEnriched.contains(elemDiscontinuity.get(i).getIncidence().get(j).getNode())) {
          nodesToBeEnriched.add(elemDiscontinuity.get(i).getIncidence().get(j).getNode());
        }
      }
    }

    // Enriching the nodes.

  }


}