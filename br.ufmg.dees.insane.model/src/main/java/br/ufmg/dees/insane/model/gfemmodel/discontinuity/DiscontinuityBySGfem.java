package br.ufmg.dees.insane.model.gfemmodel.discontinuity;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableDiscontinuousEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableLinearDiscontinuousEnrichment;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing a discontinuity by SGFEM.
 * 
 * @author Thaianne Oliveira, Felício Barros
 * @since May 2017
 */
public class DiscontinuityBySGfem extends DiscontinuityByGfem {

  public DiscontinuityBySGfem() {

  }

  public DiscontinuityBySGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model,
      StableDiscontinuousEnrichment enrich) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
    this.enrichment2 = (StableDiscontinuousEnrichment) enrich;
    this.enrichment2.setDiscontinuity(this);

    this.buildNotchSGfem();
  }

  public DiscontinuityBySGfem(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model,
      StableLinearDiscontinuousEnrichment enrichment) {
    this.firstPoint = firstPoint;
    this.lastPoint = lastPoint;
    this.label = label;
    this.model = model;
    this.elements = model.getElementsList();
    this.enrichment3 = (StableLinearDiscontinuousEnrichment) enrichment;
    this.enrichment3.setDiscontinuity(this);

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
              } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
                  || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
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
              } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
                  || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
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

      IPoint3d pIniDisc;
      IPoint3d pFinDisc;
      boolean commonSide;
      // Sets the other elements that interact with this discontinuity.
      for (int i = 0; i < elements.size(); i++) {
        commonSide = false;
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
          } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
              || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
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
    IPoint3d pIniAux = new IPoint3d();
    IPoint3d pFinAux = new IPoint3d();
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
        } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
            || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          pIniAux = new IPoint3d(pIni.getX(), pIni.getY(), pIni.getZ());
          pFinAux = new IPoint3d(pFin.getX(), pFin.getY(), pFin.getZ());
          if (firstPoint.distance(pIniAux) < firstPoint.distance(pFinAux)) {
            elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT, pFinAux);
            break;
          } else {
            elemDiscontinuity.get(0).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT, pIniAux);
            break;
          }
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
        } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
            || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
          pIniAux = new IPoint3d(pIni.getX(), pIni.getY(), pIni.getZ());
          pFinAux = new IPoint3d(pFin.getX(), pFin.getY(), pFin.getZ());
          if (lastPoint.distance(pIniAux) < lastPoint.distance(pFinAux)) {
            elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT, pFinAux);
            break;
          } else {
            elemDiscontinuity.get(1).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT, pIniAux);
            break;
          }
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
          } else if (ComputationalGeometry.isSegmentOnStraightLine(firstPoint, lastPoint, pIni, pFin)
              || ComputationalGeometry.isSegmentOnStraightLine(pIni, pFin, firstPoint, lastPoint)) {
            pIniAux = new IPoint3d(pIni.getX(), pIni.getY(), pIni.getZ());
            pFinAux = new IPoint3d(pFin.getX(), pFin.getY(), pFin.getZ());
            if (firstPoint.distance(pIniAux) < firstPoint.distance(pFinAux)) { 
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT,
                 pIniAux);
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT,
                  pFinAux);
            } else {
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_FIRST_POINT,
                  pFinAux);
              elemDiscontinuity.get(i).setElementValues(label + "-" + DiscontinuityBySGfem.ELM_SECOND_POINT,
                  pIniAux);
            }
            break;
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
    

  }

}