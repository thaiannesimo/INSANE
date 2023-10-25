package br.ufmg.dees.insane.model.xigamodel.discontinuity;

import java.util.ArrayList;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator.NewStressIntensityFactors;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.StableEnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.model.XigaModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class NewLefmCrackGrowthByXiga extends NewLefmCrackGrowthByGfem {

  public NewLefmCrackGrowthByXiga() {
    super();
  }

  public NewLefmCrackGrowthByXiga(IPoint3d firstPoint, IPoint3d lastPoint, String label, Model model,
      double firstTheta0, double lastTheta0, int fracModes, double integRadiusMult, int singleOrDoubleCrackTip,
      double crackInc) {
    super(firstPoint, lastPoint, label, model, firstTheta0, lastTheta0, fracModes, integRadiusMult,
        singleOrDoubleCrackTip, crackInc);

    this.getEnrichmentDiscontinuous().setLabel(label + "-discEnr");
    this.getEnrichmentDiscontinuous().setDiscontinuity(this);
    this.getEnrichmentDiscontinuous().setModel(this.getModel());

  }

  @Override
  public void buildNotch() {

    boolean onlyOneElement = false;
    IPoint3d pIni;
    IPoint3d pFin;
    IPoint3d extendedIntersection;
    boolean isFirstPointInsideElem = false;
    boolean isLastPointInsideElem = false;

    // Sets the element that contains the first point of this discontinuity.
    for (int i = 0; i < getElements().size(); i++) {
      if (ComputationalGeometry.isPointInOrOnPolygon(getFirstPoint(), getElements().get(i).getVerticesIga())) {
        if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getElements().get(i).getVerticesIga())) {
          getElemDiscontinuity().add(getElements().get(i));
          onlyOneElement = true;
          break;
        } else {
          if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getElements().get(i).getVerticesIga())) {
            isFirstPointInsideElem = true;
            getElemDiscontinuity().add(getElements().get(i));
            break;
          } else {
            boolean stop = false;
            for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
              pIni = getElements().get(i).getVerticesIga().get(j);
              if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                pFin = getElements().get(i).getVerticesIga().get(j + 1);
              } else {
                pFin = getElements().get(i).getVerticesIga().get(0);
              }
              if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
                getElemDiscontinuity().add(getElements().get(i));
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
      for (int i = 0; i < getElements().size(); i++) {
        if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getElements().get(i).getVerticesIga())) {
          if (ComputationalGeometry.isPointInPolygon(getLastPoint(), getElements().get(i).getVerticesIga())) {
            isLastPointInsideElem = true;
            getElemDiscontinuity().add(getElements().get(i));
            break;
          } else {
            boolean stop = false;
            for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
              pIni = getElements().get(i).getVerticesIga().get(j);
              if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                pFin = getElements().get(i).getVerticesIga().get(j + 1);
              } else {
                pFin = getElements().get(i).getVerticesIga().get(0);
              }
              if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
                getElemDiscontinuity().add(getElements().get(i));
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
      for (int i = 0; i < getElements().size(); i++) {
        for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
          pIni = getElements().get(i).getVerticesIga().get(j);
          if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
            pFin = getElements().get(i).getVerticesIga().get(j + 1);
          } else {
            pFin = getElements().get(i).getVerticesIga().get(0);
          }
          if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            if (!getElemDiscontinuity().contains(getElements().get(i))) {
              getElemDiscontinuity().add(getElements().get(i));
              break;
            }
          }
        }
      }
    }

    // Stores in these elements the information relating to their split.
    for (int i = 0; i < getElemDiscontinuity().size(); i++) {
      getElemDiscontinuity().get(i).setSplit(true);
    }

    // Karla doutorado print

    for (int i = 0; i < getElemDiscontinuity().size(); i++) {
      System.out.println("Element " + getElemDiscontinuity().get(i).getLabel());
      for (int j = 0; j < getElemDiscontinuity().get(i).getParametricElm().getIncidence().size(); j++) {
        System.out.println("Incidência: " + j);
        System.out.println("x: " + getElemDiscontinuity().get(i).getParametricElm().getIncidence().get(j).getX());
        System.out.println("y: " + getElemDiscontinuity().get(i).getParametricElm().getIncidence().get(j).getY());
      }
    }

    // Stores the first and last element that interact with this discontinuity.
    if (onlyOneElement) {
      setFirstElement(getElemDiscontinuity().get(0));
      setLastElement(getFirstElement());
    } else {
      setFirstElement(getElemDiscontinuity().get(0));
      setLastElement(getElemDiscontinuity().get(1));
    }

    // Sets the first and the second point of interaction of this discontinuity
    // with each intercepted elements.
    if (onlyOneElement) {
      getElemDiscontinuity().get(0).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT,
          getFirstPoint());
      getElemDiscontinuity().get(0).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
          getLastPoint());
    } else {
      // The first element.
      getElemDiscontinuity().get(0).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT,
          getFirstPoint());
      for (int i = 0; i < getElemDiscontinuity().get(0).getVerticesIga().size(); i++) {
        pIni = getElemDiscontinuity().get(0).getVerticesIga().get(i);
        if ((i + 1) != getElemDiscontinuity().get(0).getVerticesIga().size()) {
          pFin = getElemDiscontinuity().get(0).getVerticesIga().get(i + 1);
        } else {
          pFin = getElemDiscontinuity().get(0).getVerticesIga().get(0);
        }
        if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
          getElemDiscontinuity().get(0).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
              ComputationalGeometry.intersection(getFirstPoint(), getLastPoint(), pIni, pFin));
          break;
        }
      }

      // The last element.
      for (int i = 0; i < getElemDiscontinuity().get(1).getVerticesIga().size(); i++) {
        pIni = getElemDiscontinuity().get(1).getVerticesIga().get(i);
        if ((i + 1) != getElemDiscontinuity().get(1).getVerticesIga().size()) {
          pFin = getElemDiscontinuity().get(1).getVerticesIga().get(i + 1);
        } else {
          pFin = getElemDiscontinuity().get(1).getVerticesIga().get(0);
        }
        if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
          getElemDiscontinuity().get(1).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
              ComputationalGeometry.intersection(getFirstPoint(), getLastPoint(), pIni, pFin));
          break;
        }
      }
      getElemDiscontinuity().get(1).setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT,
          getLastPoint());

      // The other elements.
      ArrayList<IPoint3d> intersection = new ArrayList<IPoint3d>(2);
      for (int i = 2; i < getElemDiscontinuity().size(); i++) {
        intersection.clear();
        for (int j = 0; j < getElemDiscontinuity().get(i).getVertices().size(); j++) {
          pIni = getElemDiscontinuity().get(i).getVertices().get(j);
          if ((j + 1) != getElemDiscontinuity().get(i).getVertices().size()) {
            pFin = getElemDiscontinuity().get(i).getVertices().get(j + 1);
          } else {
            pFin = getElemDiscontinuity().get(i).getVertices().get(0);
          }
          if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            intersection.add(ComputationalGeometry.intersection(getFirstPoint(), getLastPoint(), pIni, pFin));
            if (intersection.size() == 2) {
              if (getFirstPoint().distance(intersection.get(0)) < getFirstPoint().distance(intersection.get(1))) {
                getElemDiscontinuity().get(i)
                    .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection.get(0));
                getElemDiscontinuity().get(i).setElementValues(
                    getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection.get(1));
              } else {
                getElemDiscontinuity().get(i)
                    .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection.get(1));
                getElemDiscontinuity().get(i).setElementValues(
                    getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection.get(0));
              }
              break;
            }
          }
        }
      }
    }

    // Print the first and second point of intersection of this discontinuity
    // with each element.
    System.out.println("\nElements that contain the discontinuity " + getLabel() + ": \n");
    for (int i = 0; i < getElemDiscontinuity().size(); i++) {
      pIni = (IPoint3d) getElemDiscontinuity().get(i)
          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) getElemDiscontinuity().get(i)
          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);
      System.out.println(getElemDiscontinuity().get(i).getLabel() + ": FirstPoint: " + pIni.getX() + " " + pIni.getY()
          + " " + pIni.getZ() + " SecondPoint: " + pFin.getX() + " " + pFin.getY() + " " + pFin.getZ());
    }

    // Sets the nodes that will not be enriched, among those belonging to the
    // elements containing this discontinuity.
    ArrayList<Node> nodesNotEnrichedWithHeaviside = new ArrayList<Node>();

    ArrayList<ElementLine> firstElementEdges;
    ArrayList<ElementLine> lastElementEdges;

    if (onlyOneElement) {
      // The single element.
      firstElementEdges = getElemDiscontinuity().get(0).getShape()
          .getLines(getElemDiscontinuity().get(0).getIncidence());

      if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getElemDiscontinuity().get(0).getVertices())
          && ComputationalGeometry.isPointInPolygon(getLastPoint(), getElemDiscontinuity().get(0).getVertices())) {
        for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
          if (!nodesNotEnrichedWithHeaviside.contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
            nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
          }
        }
      } else if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getElemDiscontinuity().get(0).getVertices())
          || ComputationalGeometry.isPointInPolygon(getLastPoint(), getElemDiscontinuity().get(0).getVertices())) {
        IPoint3d pointOnEdge;
        if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getElemDiscontinuity().get(0).getVertices())) {
          pointOnEdge = getLastPoint();
        } else {
          pointOnEdge = getFirstPoint();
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
        for (int i = 0; i < getElements().size(); i++) {
          if (getElements().get(i).getIncidence().contains(pIni)
              && getElements().get(i).getIncidence().contains(pFin)) {
            cont++;
            if (cont == 2) {
              isOuterContourEdge = false;
              break;
            }
          }
        }

        if (!isOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (!nodesNotEnrichedWithHeaviside
                .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
              nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
            }
          }
        } else {
          ElementLine edgeInterceptedByExtension = new ElementLine();
          for (int i = 0; i < firstElementEdges.size(); i++) {
            pIni = firstElementEdges.get(i).getNodes().get(0);
            pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
            if (!ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
              extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(getFirstPoint(),
                  getLastPoint(), pIni, pFin);
              if (extendedIntersection != null) {
                if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                  edgeInterceptedByExtension = firstElementEdges.get(i);
                  break;
                }
              }
            }
          }

          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (!edgeDiscontinuityTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))
                || edgeInterceptedByExtension.getNodes()
                    .contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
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
          if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
            edgeDiscontinuityFirstTip = firstElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityFirstTip.getNodes().get(0);
        pFin = edgeDiscontinuityFirstTip.getNodes().get(edgeDiscontinuityFirstTip.getNodes().size() - 1);
        int cont = 0;
        for (int i = 0; i < getElements().size(); i++) {
          if (getElements().get(i).getIncidence().contains(pIni)
              && getElements().get(i).getIncidence().contains(pFin)) {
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
          if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
            edgeDiscontinuityLastTip = firstElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityLastTip.getNodes().get(0);
        pFin = edgeDiscontinuityLastTip.getNodes().get(edgeDiscontinuityLastTip.getNodes().size() - 1);
        cont = 0;
        for (int i = 0; i < getElements().size(); i++) {
          if (getElements().get(i).getIncidence().contains(pIni)
              && getElements().get(i).getIncidence().contains(pFin)) {
            cont++;
            if (cont == 2) {
              isLastOuterContourEdge = false;
              break;
            }
          }
        }

        if (!isFirstOuterContourEdge && !isLastOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (edgeDiscontinuityFirstTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))
                || edgeDiscontinuityLastTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
              }
            }
          }
        } else if (!isFirstOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (edgeDiscontinuityFirstTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
              }
            }
          }
        } else if (!isLastOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (edgeDiscontinuityLastTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
              }
            }
          }
        }
      }
    } else {
      firstElementEdges = getElemDiscontinuity().get(0).getShape()
          .getLines(((XigaElement) getElemDiscontinuity().get(0)).getVerticesIga());
      lastElementEdges = getElemDiscontinuity().get(1).getShape()
          .getLines(((XigaElement) getElemDiscontinuity().get(1)).getVerticesIga());

      // The first element.
      if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getElemDiscontinuity().get(0).getVerticesIga())) {
        ElementLine interceptedEdge = new ElementLine();
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            interceptedEdge = firstElementEdges.get(i);
            break;
          }
        }

        ElementLine edgeInterceptedByExtension = new ElementLine();
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (!ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(getFirstPoint(), getLastPoint(),
                pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                edgeInterceptedByExtension = firstElementEdges.get(i);
                break;
              }
            }
          }
        }

        //Mudar aqui
        
        for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
          if (!interceptedEdge.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))
              || edgeInterceptedByExtension.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
            if (!nodesNotEnrichedWithHeaviside
                .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
              nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
            }
          }
        }

      } else {
        ElementLine edgeDiscontinuityTip = new ElementLine();
        boolean isOuterContourEdge = true;
        for (int i = 0; i < firstElementEdges.size(); i++) {
          pIni = firstElementEdges.get(i).getNodes().get(0);
          pFin = firstElementEdges.get(i).getNodes().get(firstElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
            edgeDiscontinuityTip = firstElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        int cont = 0;
        for (int i = 0; i < getElements().size(); i++) {
          if (getElements().get(i).getIncidence().contains(pIni)
              && getElements().get(i).getIncidence().contains(pFin)) {
            cont++;
            if (cont == 2) {
              isOuterContourEdge = false;
              break;
            }
          }
        }

        if (!isOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(0).getIncidence().size(); i++) {
            if (edgeDiscontinuityTip.getNodes().contains(getElemDiscontinuity().get(0).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(0).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(0).getIncidence().get(i).getNode());
              }
            }
          }
        }
      }

      // The last element.
      if (ComputationalGeometry.isPointInPolygon(getLastPoint(), getElemDiscontinuity().get(1).getVerticesIga())) {
        ElementLine interceptedEdge = new ElementLine();
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            interceptedEdge = lastElementEdges.get(i);
            break;
          }
        }

        ElementLine edgeInterceptedByExtension = new ElementLine();
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (!ComputationalGeometry.intersects(getFirstPoint(), getLastPoint(), pIni, pFin)) {
            extendedIntersection = ComputationalGeometry.intersectionIncludingExtension(getFirstPoint(), getLastPoint(),
                pIni, pFin);
            if (extendedIntersection != null) {
              if (ComputationalGeometry.isPointOnStraightLine(extendedIntersection, pIni, pFin)) {
                edgeInterceptedByExtension = lastElementEdges.get(i);
                break;
              }
            }
          }
        }

        for (int i = 0; i < getElemDiscontinuity().get(1).getIncidence().size(); i++) {
          if (!interceptedEdge.getNodes().contains(getElemDiscontinuity().get(1).getIncidence().get(i))
              || edgeInterceptedByExtension.getNodes().contains(getElemDiscontinuity().get(1).getIncidence().get(i))) {
            if (!nodesNotEnrichedWithHeaviside
                .contains(getElemDiscontinuity().get(1).getIncidence().get(i).getNode())) {
              nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(1).getIncidence().get(i).getNode());
            }
          }
        }

      } else {
        ElementLine edgeDiscontinuityTip = new ElementLine();
        boolean isOuterContourEdge = true;
        for (int i = 0; i < lastElementEdges.size(); i++) {
          pIni = lastElementEdges.get(i).getNodes().get(0);
          pFin = lastElementEdges.get(i).getNodes().get(lastElementEdges.get(i).getNodes().size() - 1);
          if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
            edgeDiscontinuityTip = lastElementEdges.get(i);
            break;
          }
        }
        pIni = edgeDiscontinuityTip.getNodes().get(0);
        pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
        int cont = 0;
        for (int i = 0; i < getElements().size(); i++) {
          if (getElements().get(i).getIncidence().contains(pIni)
              && getElements().get(i).getIncidence().contains(pFin)) {
            cont++;
            if (cont == 2) {
              isOuterContourEdge = false;
              break;
            }
          }
        }

        if (!isOuterContourEdge) {
          for (int i = 0; i < getElemDiscontinuity().get(1).getIncidence().size(); i++) {
            if (edgeDiscontinuityTip.getNodes().contains(getElemDiscontinuity().get(1).getIncidence().get(i))) {
              if (!nodesNotEnrichedWithHeaviside
                  .contains(getElemDiscontinuity().get(1).getIncidence().get(i).getNode())) {
                nodesNotEnrichedWithHeaviside.add(getElemDiscontinuity().get(1).getIncidence().get(i).getNode());
              }
            }
          }
        }
      }
    }

    // Sets nodes to be enriched with Heaviside function:
    ArrayList<Node> nodesToBeEnrichedWithHeaviside = new ArrayList<Node>();
    for (int i = 0; i < getElemDiscontinuity().size(); i++) {
      for (int j = 0; j < getElemDiscontinuity().get(i).getIncidence().size(); j++) {
        if (!nodesNotEnrichedWithHeaviside.contains(getElemDiscontinuity().get(i).getIncidence().get(j).getNode())
            && !nodesToBeEnrichedWithHeaviside
                .contains(getElemDiscontinuity().get(i).getIncidence().get(j).getNode())) {
          nodesToBeEnrichedWithHeaviside.add(getElemDiscontinuity().get(i).getIncidence().get(j).getNode());
        }
      }
    }

    // Sets the nodes to be enriched with Crack Enrichment functions (if the
    // crack tip is inside one
    // element):

    ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentLastPoint = new ArrayList<Node>();
    ArrayList<Node> nodesToBeEnrichedWithCrackEnrichmentFirstPoint = new ArrayList<Node>();

    // Last crack tip point
    if (this.isAdaptiveLocalModel()) {
      if (isLastPointInsideElem && isLastCrack()) {
        for (int i = 0; i < getLastElement().getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint
              .contains(getLastElement().getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(getLastElement().getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : getLastElement().getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }

        }
      }
    } else {
      if (isLastPointInsideElem) {
        for (int i = 0; i < getLastElement().getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint
              .contains(getLastElement().getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(getLastElement().getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : getLastElement().getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }

        }
      }

    }

    // First crack tip point
    if (this.isAdaptiveLocalModel()) {
      if (isFirstPointInsideElem && this.getSingleOrDoubleCrackTip() == 2 && isInitialNotch()) {
        for (int i = 0; i < getFirstElement().getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint
              .contains(getFirstElement().getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentFirstPoint.add(getFirstElement().getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : getFirstElement().getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }
        }

      }
    } else {
      if (isFirstPointInsideElem && this.getSingleOrDoubleCrackTip() == 2) {
        for (int i = 0; i < getFirstElement().getIncidence().size(); i++) {
          if (!nodesToBeEnrichedWithCrackEnrichmentFirstPoint
              .contains(getFirstElement().getIncidence().get(i).getNode())) {
            nodesToBeEnrichedWithCrackEnrichmentFirstPoint.add(getFirstElement().getIncidence().get(i).getNode());
          }
        }

        for (ElementNode elementNode : getFirstElement().getIncidence()) {
          Node node = elementNode.getNode();
          if (nodesToBeEnrichedWithHeaviside.contains(node)) {
            nodesToBeEnrichedWithHeaviside.remove(node);
          }
        }

      }
    }

    for (Element element : this.getElemDiscontinuity()) {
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

    	double radius = 0.2437;

        for (Node n : this.getModel().getNodesList()) {
          double xp = n.getX();
          double yp = n.getY();

          double rad = Math
              .sqrt(Math.pow((this.getLastPoint().getX() - xp), 2) + Math.pow((this.getLastPoint().getY() - yp), 2));

          if (rad <= radius) {
            if (!nodesToBeEnrichedWithCrackEnrichmentLastPoint.contains(n)
                && !nodesToBeEnrichedWithHeaviside.contains(n)) {
              nodesToBeEnrichedWithCrackEnrichmentLastPoint.add(n);
            }
          }

        }

        if (this.getSingleOrDoubleCrackTip() == 2) {

          for (Node n : this.getModel().getNodesList()) {
            double xp = n.getX();
            double yp = n.getY();

            double rad = Math
                .sqrt(Math.pow((this.getFirstPoint().getX() - xp), 2) + Math.pow((this.getFirstPoint().getY() - yp), 2));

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

    for (Element element : this.getElemDiscontinuity()) {
      ((XigaElement) element).getListOfCracks().add(this);

    }

    this.setEnrichedNodesByHeaviside(nodesToBeEnrichedWithHeaviside);
    this.setEnrichedNodesByCrackEnrFirstPoint(nodesToBeEnrichedWithCrackEnrichmentFirstPoint);
    this.setEnrichedNodesByCrackEnrLastPoint(nodesToBeEnrichedWithCrackEnrichmentLastPoint);

  }

  /**
   * This method updates the representation of the discontinuity due to the
   * propagation.
   * 
   * @author Mohammad Malekan and Gabriela Fonseca - Modified by Karla Santos
   */
  @Override
  public void update() {

    if (this.isAdaptiveLocalModel()) {

      // UPDATE FIRST POINT

      if (this.getSingleOrDoubleCrackTip() == 2) {

        // Check if the first point can propagate:
        ArrayList<Double> firstPointCrackData = new ArrayList<Double>();
        try {
          firstPointCrackData = this.getCrackPropagationStatus(getFirstPoint(), this.getFirstTheta0(), 1);
        } catch (Exception e) {
          e.printStackTrace();
        }

        // If the propagation occurs, propagate the first point by the
        // crackIncrement value:
        if (firstPointCrackData.get(0) == 1) {

          IPoint3d point = new IPoint3d(
              getFirstPoint().getX() + this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
              getFirstPoint().getY() + this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)), 0);

          this.setNextFirstPoint(point);

          System.out.println(
              "New firstPoint: (" + this.getNextFirstPoint().getX() + ", " + this.getNextFirstPoint().getY() + ")");

        }
      }

      // UPDATE LAST POINT

      // Check if the last point can propagate:
      ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(getLastPoint(), this.getLastTheta0(), 2);

      // If the propagation occurs, propagate the first point by the
      // crackIncrement value:
      if (lastPointCrackData.get(0) == 1) {

        IPoint3d point = new IPoint3d(
            getLastPoint().getX() + this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
            getLastPoint().getY() + this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);

        this.setNextLastPoint(point);

        System.out.println(
            "New secondPoint: (" + this.getNextLastPoint().getX() + ", " + this.getNextLastPoint().getY() + ")");

      }
    } else if (!this.isAdaptiveLocalModel()) {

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
      if (this.getSingleOrDoubleCrackTip() > 1) {
        if (this.isLastPointPropagateStatus() && this.isFirstPointPropagateStatus()) {
          crackTipsOnOuterBoundEdge = true;
        }
      } else {
        if (this.isLastPointPropagateStatus()) {
          crackTipsOnOuterBoundEdge = true;
        }
      }

      propagation = true;
      while (propagation && !crackTipsOnOuterBoundEdge) {
        // Looking for currentFirstPointElem
        currentFirstPointElem = null;
        if (this.getSingleOrDoubleCrackTip() > 1) {
          if (ComputationalGeometry.isPointInOrOnPolygon(getFirstPoint(), getFirstElement().getVerticesIga())) {
            currentFirstPointElem = getFirstElement();
            if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getFirstElement().getVerticesIga())) {
              firstPointInsideElem = true;
            }
          } else {
            for (int i = 0; i < getElements().size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(getFirstPoint(), getElements().get(i).getVerticesIga())) {
                currentFirstPointElem = getElements().get(i);
                if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), currentFirstPointElem.getVerticesIga())) {
                  firstPointInsideElem = true;
                }
                break;
              }
            }
          }
        }

        // Looking for currentLastPointElem
        currentLastPointElem = null;
        if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getLastElement().getVerticesIga())) {
          currentLastPointElem = getLastElement();
          if (ComputationalGeometry.isPointInPolygon(getLastPoint(), getFirstElement().getVerticesIga())) {
            lastPointInsideElem = true;
          }
        } else {
          for (int i = 0; i < getElements().size(); i++) {
            if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getElements().get(i).getVerticesIga())) {
              currentLastPointElem = getElements().get(i);
              if (ComputationalGeometry.isPointInPolygon(getLastPoint(), currentLastPointElem.getVerticesIga())) {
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

          ArrayList<Double> firstPointCrackData = this.getCrackPropagationStatus(getFirstPoint(), this.getFirstTheta0(),
              1);
          if (!this.isFirstPointPropagateStatus()) {
            if (firstPointCrackData.get(0) == 1) {
              Element lastCurrentFirstPointElem = null;
              propagationFirstPoint = true;
              currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
              // calculating new first point by having theta and delta
              firstElementPoint = new IPoint3d(
                  getFirstPoint().getX() + this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
                  getFirstPoint().getY() + this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)), 0);
              secondElementPoint = (IPoint3d) currentFirstPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);

              System.out
                  .println("New firstPoint: (" + firstElementPoint.getX() + ", " + firstElementPoint.getY() + ")");

              // If current element is FirstElemOnOuterBoundary, so we have to
              // stop the crack first
              // point near to outer boundary of the problem
              if (this.isFirstElemOnOuterBoundary()) {
                double distance = ComputationalGeometry
                    .PointToLineDistance(
                        this.getFirstElemOnOuterBoundEdges().getNodes().get(0), this.getFirstElemOnOuterBoundEdges()
                            .getNodes().get(this.getFirstElemOnOuterBoundEdges().getNodes().size() - 1),
                        firstElementPoint);
                if (distance <= this.getCrackIncrement()) {
                  propagationFirstPoint = false;
                  this.setFirstPointPropagateStatus(true);
                  if (distance <= (this.getCrackIncrement() / 5)) {
                    firstElementPoint = new IPoint3d(
                        getFirstPoint().getX() + 0.8 * this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
                        getFirstPoint().getY() + 0.8 * this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)),
                        0);
                  }
                }
              }
              // end of "if current element is FirstElemOnOuterBoundary..."
              firstPointInsideElem = false;
              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint,
                  currentFirstPointElem.getVerticesIga())) {
                if (ComputationalGeometry.isPointInPolygon(firstElementPoint, currentFirstPointElem.getVerticesIga())) {
                  lastPointInsideElem = true;
                } else {
                  currentLastPointElem.setSplit(true);
                  ((XigaElement) currentLastPointElem).setDiscontTypeLabel(getLabel());
                }

                currentFirstPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    firstElementPoint);
                currentFirstPointElem.setElementValues(
                    getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL, getFirstPoint());

                lastCurrentFirstPointElem = getFirstElement();
                this.getAllFirstPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                this.getAllPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                this.getAllPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
                if (!firstPointInsideElem) {
                }
              } else {
                for (int i = 0; i < getElements().size(); i++) {
                  if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint,
                      getElements().get(i).getVerticesIga())) {
                    // if first point is inside of the element
                    if (ComputationalGeometry.isPointInPolygon(firstElementPoint,
                        getElements().get(i).getVerticesIga())) {
                      firstPointInsideElem = true;
                      //
                      lastCurrentFirstPointElem = currentFirstPointElem;
                      lastCurrentFirstPointElem.setSplit(true);
                      ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                      getElemDiscontinuity().add(getElements().get(i));
                      currentFirstPointElem = getElements().get(i);
                      currentFirstPointElem.setElementValues(
                          getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);

                      // finding currentFirstPointElem last point, i.e. the
                      // point
                      // on its boundary
                      currentElementEdges = currentFirstPointElem.getShape()
                          .getLines(currentFirstPointElem.getIncidence());
                      for (int j = 0; j < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(j).getNodes().get(0);
                        pFin = currentElementEdges.get(j).getNodes()
                            .get(currentElementEdges.get(j).getNodes().size() - 1);
                        if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getFirstPoint());
                          lastCurrentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getFirstPoint());
                          break;
                        } else {
                          intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                              pFin);
                          if (intersection != null) {
                            currentFirstPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            lastCurrentFirstPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            break;
                          }
                        }
                      } // end of "finding currentFirstPointElem last point..."
                      this.setFirstElement(currentFirstPointElem);
                      // adding first & last point to the arrays of points
                      this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                      this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                      this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                      this.getAllPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                      this.getAllPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                      // end of "adding first & last point..."

                      break;
                      // end of "if first point is inside of the element"
                    } else {
                      // if first point is on the boundary of the element
                      boolean stop = false;
                      for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
                        pIni = getElements().get(i).getVerticesIga().get(j);
                        if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                          pFin = getElements().get(i).getVerticesIga().get(j + 1);
                        } else {
                          pFin = getElements().get(i).getVerticesIga().get(0);
                        }
                        if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                          getElemDiscontinuity().add(getElements().get(i));
                          currentFirstPointElem = getElements().get(i);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getFirstPoint());
                          lastCurrentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getFirstPoint());

                          this.setFirstElement(currentFirstPointElem);
                          // adding first & last point to the arrays of points
                          this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                          this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;

                        } else if (ComputationalGeometry.intersects(firstElementPoint, getFirstPoint(), pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                          getElemDiscontinuity().add(getElements().get(i));
                          currentFirstPointElem = getElements().get(i);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);

                          // finding currentLastPointElem last point, i.e. the
                          // point on its boundary
                          currentElementEdges = currentFirstPointElem.getShape()
                              .getLines(currentFirstPointElem.getIncidence());
                          for (int l = 0; l < currentElementEdges.size(); j++) {
                            pIni = currentElementEdges.get(l).getNodes().get(0);
                            pFin = currentElementEdges.get(l).getNodes()
                                .get(currentElementEdges.get(l).getNodes().size() - 1);
                            intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                                pFin);
                            if (intersection != null) {
                              currentFirstPointElem.setElementValues(
                                  getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                              lastCurrentFirstPointElem.setElementValues(
                                  getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                              break;
                            }
                          } // end of "finding currentFirstPointElem first
                            // point..."

                          this.setFirstElement(currentFirstPointElem);

                          // adding first & last point to the arrays of points
                          this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                          this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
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
                    ArrayList<ElementLine> currentElemEdges = getElements().get(i).getShape()
                        .getLines(getElements().get(i).getIncidence());
                    if (getElemDiscontinuity().contains(getElements().get(i))) {
                      for (int j = 0; j < currentElemEdges.size(); j++) {
                        pIni = currentElemEdges.get(j).getNodes().get(0);
                        pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                            pFin);
                        if (intersection != null) {
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          getElements().get(i).setSplit(true);
                          ((GFemElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                        intersection = ComputationalGeometry.intersection(firstElementPoint, this.getFirstPoint(), pIni,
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
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, firstPoint);
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, secondPoint);
                        } else if (firstPoint.distance(firstElementPoint) < secondPoint.distance(firstElementPoint)) {
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, firstPoint);
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondPoint);
                        }
                      }
                      if (mustAdd) {
                        getElemDiscontinuity().add(getElements().get(i));
                        getElements().get(i).setSplit(true);
                        ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                currentElementEdges = this.getFirstElement().getShape().getLines(this.getFirstElement().getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  pointOnEdge = ComputationalGeometry
                      .intersectionIncludingExtension(firstElementPoint,
                          (IPoint3d) this.getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT),
                          pIni, pFin);
                  if (pointOnEdge != null
                      && !pointOnEdge.isTheSame((IPoint3d) this.getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))
                      && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge,
                          this.getFirstElement().getVerticesIga())) {
                    if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
                      edgeDiscontinuityTip = currentElementEdges.get(l);
                      break;
                    }
                  }
                }
                pIni = edgeDiscontinuityTip.getNodes().get(0);
                pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
                int cont = 0;
                for (int l = 0; l < getElements().size(); l++) {
                  if (getElements().get(l).getIncidence().contains(pIni)
                      && getElements().get(l).getIncidence().contains(pFin)) {
                    cont++;
                    if (cont == 2) {
                      isOuterContourEdge = false;
                      break;
                    }
                  }
                }

                if (isOuterContourEdge) {
                  this.setFirstElemOnOuterBoundary(true);
                  this.setFirstElemOnOuterBoundEdges(edgeDiscontinuityTip);
                  propagationFirstPoint = false;
                } // end of "identifying if this first element..."
              }
              this.setFirstPoint(firstElementPoint);

              // Selects new nodes to be enriched:

              if (!this.isAdaptiveLocalModel()) {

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

                if (this.getEnrichedNodesByCrackEnrFirstPoint().size() > 0) {
                  for (int i = 0; i < this.getEnrichedNodesByCrackEnrFirstPoint().size(); i++) {
                    Node currentNode = this.getEnrichedNodesByCrackEnrFirstPoint().get(i);
                    this.removeNodeFromList(currentNode, getEnrichmentCrack1FirstPoint().getLabel());
                    this.removeNodeFromList(currentNode, getEnrichmentCrack2FirstPoint().getLabel());

                  }
                  this.getEnrichedNodesByCrackEnrFirstPoint().clear();
                }

                if (!this.getFirstElement().isSplit()) {
                  for (int i = 0; i < this.getFirstElement().getIncidence().size(); i++) {

                    double xFirstPoint = getFirstPoint().getX();
                    double yFirstPoint = getFirstPoint().getY();
                    double zFirstPoint = getFirstPoint().getZ();

                    ArrayList<Double> firstPointCoords = new ArrayList<Double>();
                    firstPointCoords.add(xFirstPoint);
                    firstPointCoords.add(yFirstPoint);
                    firstPointCoords.add(zFirstPoint);

                    this.getEnrichmentCrack1FirstPoint().setInitialPoint(firstPointCoords);
                    this.getEnrichmentCrack2FirstPoint().setInitialPoint(firstPointCoords);

                    this.getEnrichmentCrack1FirstPoint().setTheta0(this.getFirstTheta0());
                    this.getEnrichmentCrack1FirstPoint().setTheta0(this.getFirstTheta0());

                    if (!getEnrichedNodesByCrackEnrFirstPoint()
                        .contains(this.getFirstElement().getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByCrackEnrFirstPoint.add(this.getFirstElement().getIncidence().get(i).getNode());
                    }
                  }
                } else {
                  ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
                  currentElementEdges = this.getFirstElement().getShape()
                      .getLines(this.getFirstElement().getIncidence());
                  for (int l = 0; l < currentElementEdges.size(); l++) {
                    pIni = currentElementEdges.get(l).getNodes().get(0);
                    pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                    if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                          .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                      break;
                    }
                  }
                  for (int i = 0; i < this.getFirstElement().getIncidence().size(); i++) {
                    if (!nodesNotToBeEnriched.contains(this.getFirstElement().getIncidence().get(i).getNode())
                        && !getEnrichedNodesByHeaviside()
                            .contains(this.getFirstElement().getIncidence().get(i).getNode())
                        && !getEnrichedNodesByCrackEnrFirstPoint()
                            .contains(this.getFirstElement().getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByHeaviside.add(this.getFirstElement().getIncidence().get(i).getNode());
                    }
                  }
                }

                if (lastCurrentFirstPointElem != null) {
                  for (int i = 0; i < lastCurrentFirstPointElem.getIncidence().size(); i++) {
                    if (lastCurrentFirstPointElem.isSplit()
                        && !getEnrichedNodesByHeaviside()
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())
                        && !nodesToBeEnrichedByCrackEnrFirstPoint
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentFirstPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside().add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                for (int j = 0; j < getElemDiscontinuity().size(); j++) {
                  for (int i = 0; i < getElemDiscontinuity().get(j).getIncidence().size(); i++) {
                    if (getElemDiscontinuity().get(j).isSplit() && !getEnrichedNodesByHeaviside()
                        .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(getElemDiscontinuity().get(j).getIncidence().get(i).getNode(),
                          (IPoint3d) getElemDiscontinuity().get(j)
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) getElemDiscontinuity().get(j)
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside()
                            .add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                if (!this.getFirstElement().isSplit()) {
                  for (ElementNode elemNode : this.getFirstElement().getIncidence()) {
                    Node node = elemNode.getNode();
                    if (nodesToBeEnrichedByHeaviside.contains(node)) {
                      nodesToBeEnrichedByHeaviside.remove(node);
                      getEnrichedNodesByHeaviside().remove(node);
                    }
                  }
                }

                for (Element element : this.getElemDiscontinuity()) {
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

        ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(getLastPoint(), this.getLastTheta0(), 2);
        if (!this.isLastPointPropagateStatus()) {
          if (lastPointCrackData.get(0) == 1) {
            Element lastCurrentLastPointElem = null;
            propagationLastPoint = true;
            currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
            firstElementPoint = (IPoint3d) currentLastPointElem
                .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            secondElementPoint = new IPoint3d(
                getLastPoint().getX() + this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
                getLastPoint().getY() + this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);

            System.out
                .println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");

            // If current element is LastElemOnOuterBoundary, so we have to stop
            // the crack last
            // point
            // near to outer boundary of the problem
            if (this.isLastElemOnOuterBoundary()) {
              double distance = ComputationalGeometry
                  .PointToLineDistance(
                      this.getLastElemOnOuterBoundEdges().getNodes().get(0), this.getLastElemOnOuterBoundEdges()
                          .getNodes().get(this.getLastElemOnOuterBoundEdges().getNodes().size() - 1),
                      secondElementPoint);
              if (distance <= this.getCrackIncrement()) {
                propagationLastPoint = false;
                this.setLastPointPropagateStatus(true);
                if (distance <= (this.getCrackIncrement() / 5)) {
                  secondElementPoint = new IPoint3d(
                      getLastPoint().getX() + 0.8 * this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
                      getLastPoint().getY() + 0.8 * this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);
                }
              }
            }
            // end of "if current element is LastElemOnOuterBoundary..."
            lastPointInsideElem = false;
            if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVerticesIga())) {
              if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVerticesIga())) {
                lastPointInsideElem = true;
              } else {
                currentLastPointElem.setSplit(true);
                ((GFemElement) currentLastPointElem).setDiscontTypeLabel(getLabel());
              }
              currentLastPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
                  secondElementPoint);
              currentLastPointElem.setElementValues(
                  getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT_INTERNAL, getLastPoint());
              this.getAllLastPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

              this.getAllPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT_INTERNAL));
              this.getAllPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
              if (!lastPointInsideElem) {
              }
            } else {
              for (int i = 0; i < getElements().size(); i++) {
                if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint,
                    getElements().get(i).getVerticesIga())) {
                  // if last point is inside of the element
                  if (ComputationalGeometry.isPointInPolygon(secondElementPoint,
                      getElements().get(i).getVerticesIga())) {
                    lastPointInsideElem = true;
                    lastCurrentLastPointElem = currentLastPointElem;
                    lastCurrentLastPointElem.setSplit(true);
                    ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                    getElemDiscontinuity().add(getElements().get(i));
                    currentLastPointElem = getElements().get(i);
                    currentLastPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
                        secondElementPoint);

                    // Finding currentLastPointElem first point, i.e. the point
                    // on its boundary
                    currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                    for (int j = 0; j < currentElementEdges.size(); j++) {
                      pIni = currentElementEdges.get(j).getNodes().get(0);
                      pFin = currentElementEdges.get(j).getNodes()
                          .get(currentElementEdges.get(j).getNodes().size() - 1);
                      if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getLastPoint());
                        lastCurrentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getLastPoint());
                        break;
                      } else {
                        intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni,
                            pFin);
                        if (intersection != null) {
                          currentLastPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          lastCurrentLastPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;
                        }
                      }
                    } // end of "finding currentLastPointElem first point..."
                    this.setLastElement(currentLastPointElem);
                    // adding first & last point to the arrays of points
                    this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                    this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                    this.getAllLastPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                    this.getAllPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                    this.getAllPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                    // end of "adding first & last point..."
                    break;
                    // end of "if last point is inside of the element"
                  } else {
                    // if last point is on the boundary of the element
                    boolean stop = false;
                    for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
                      pIni = getElements().get(i).getVerticesIga().get(j);
                      if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                        pFin = getElements().get(i).getVerticesIga().get(j + 1);
                      } else {
                        pFin = getElements().get(i).getVerticesIga().get(0);
                      }
                      if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                        getElemDiscontinuity().add(getElements().get(i));
                        currentLastPointElem = getElements().get(i);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondElementPoint);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, getLastPoint());
                        lastCurrentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, getLastPoint());

                        this.setLastElement(currentLastPointElem);
                        // adding first & last point to the arrays of points
                        this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllLastPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;

                      } else if (ComputationalGeometry.intersects(secondElementPoint, getLastPoint(), pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                        getElemDiscontinuity().add(getElements().get(i));
                        currentLastPointElem = getElements().get(i);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondElementPoint);

                        // Finding currentLastPointElem first point, i.e. the
                        // point on its boundary
                        currentElementEdges = currentLastPointElem.getShape()
                            .getLines(currentLastPointElem.getIncidence());
                        for (int l = 0; l < currentElementEdges.size(); j++) {
                          pIni = currentElementEdges.get(l).getNodes().get(0);
                          pFin = currentElementEdges.get(l).getNodes()
                              .get(currentElementEdges.get(l).getNodes().size() - 1);
                          intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni,
                              pFin);
                          if (intersection != null) {
                            currentLastPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, intersection);
                            lastCurrentLastPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, intersection);
                            break;
                          }
                        } // end of "finding currentLastPointElem first
                          // point..."
                        this.setLastElement(currentLastPointElem);
                        // adding first & last point to the arrays of points
                        this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllLastPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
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
                  ArrayList<ElementLine> currentElemEdges = getElements().get(i).getShape()
                      .getLines(getElements().get(i).getIncidence());
                  if (getElemDiscontinuity().contains(getElements().get(i))) {
                    for (int j = 0; j < currentElemEdges.size(); j++) {
                      pIni = currentElemEdges.get(j).getNodes().get(0);
                      pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                      intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni, pFin);
                      if (intersection != null) {
                        getElements().get(i).setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, intersection);
                        getElements().get(i).setSplit(true);
                        ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                      intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni, pFin);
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
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, firstPoint);
                        getElements().get(i).setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondPoint);
                      } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, firstPoint);
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, secondPoint);
                      }
                    }
                    if (mustAdd) {
                      getElemDiscontinuity().add(getElements().get(i));
                      getElements().get(i).setSplit(true);
                      ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
              currentElementEdges = this.getLastElement().getShape().getLines(this.getLastElement().getIncidence());
              for (int l = 0; l < currentElementEdges.size(); l++) {
                pIni = currentElementEdges.get(l).getNodes().get(0);
                pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint, (IPoint3d) this
                    .getLastElement().getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                    pIni, pFin);
                if (pointOnEdge != null
                    && !pointOnEdge.isTheSame((IPoint3d) this.getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT))
                    && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge,
                        this.getLastElement().getVerticesIga())) {
                  if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
                    edgeDiscontinuityTip = currentElementEdges.get(l);
                    break;
                  }
                }
              }
              pIni = edgeDiscontinuityTip.getNodes().get(0);
              pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
              int cont = 0;
              for (int l = 0; l < getElements().size(); l++) {
                if (getElements().get(l).getIncidence().contains(pIni)
                    && getElements().get(l).getIncidence().contains(pFin)) {
                  cont++;
                  if (cont == 2) {
                    isOuterContourEdge = false;
                    break;
                  }
                }
              }

              if (isOuterContourEdge) {
                this.setLastElemOnOuterBoundary(true);
                this.setLastElemOnOuterBoundEdges(edgeDiscontinuityTip);
              }
              // end of "identifying if this last element..."
            }
            this.setLastPoint(secondElementPoint);

            // Selects new nodes to be enriched

            if (!isAdaptiveLocalModel()) {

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

              if (this.getEnrichedNodesByCrackEnrLastPoint().size() > 0) {
                for (int i = 0; i < this.getEnrichedNodesByCrackEnrLastPoint().size(); i++) {
                  Node currentNode = this.getEnrichedNodesByCrackEnrLastPoint().get(i);
                  this.removeNodeFromList(currentNode, getEnrichmentCrack1LastPoint().getLabel());
                  this.removeNodeFromList(currentNode, getEnrichmentCrack2LastPoint().getLabel());
                }
                this.getEnrichedNodesByCrackEnrLastPoint().clear();
              }

              if (!this.getLastElement().isSplit()) {
                for (int i = 0; i < this.getLastElement().getIncidence().size(); i++) {

                  double xLastPoint = getLastPoint().getX();
                  double yLastPoint = getLastPoint().getY();
                  double zLastPoint = getLastPoint().getZ();

                  ArrayList<Double> lastPointCoords = new ArrayList<Double>();
                  lastPointCoords.add(xLastPoint);
                  lastPointCoords.add(yLastPoint);
                  lastPointCoords.add(zLastPoint);

                  this.getEnrichmentCrack1LastPoint().setInitialPoint(lastPointCoords);
                  this.getEnrichmentCrack2LastPoint().setInitialPoint(lastPointCoords);

                  this.getEnrichmentCrack1LastPoint().setTheta0(this.getLastTheta0());
                  this.getEnrichmentCrack2LastPoint().setTheta0(this.getLastTheta0());

                  if (!getEnrichedNodesByCrackEnrLastPoint()
                      .contains(this.getLastElement().getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByCrackEnrLastPoint.add(this.getLastElement().getIncidence().get(i).getNode());
                  }
                }
              } else {

                currentElementEdges = this.getLastElement().getShape().getLines(this.getLastElement().getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                        .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                    break;
                  }
                }
                for (int i = 0; i < this.getLastElement().getIncidence().size(); i++) {
                  if (!nodesNotToBeEnriched.contains(this.getLastElement().getIncidence().get(i).getNode())
                      && !getEnrichedNodesByCrackEnrLastPoint()
                          .contains(this.getLastElement().getIncidence().get(i).getNode())
                      && !getEnrichedNodesByHeaviside()
                          .contains(this.getLastElement().getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByHeaviside.add(this.getLastElement().getIncidence().get(i).getNode());
                    getEnrichedNodesByHeaviside().add(this.getLastElement().getIncidence().get(i).getNode());
                  }
                }
              }

              if (lastCurrentLastPointElem != null) {
                if (lastCurrentLastPointElem.isSplit()) {
                  for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
                    if (!getEnrichedNodesByHeaviside()
                        .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())
                        && !getEnrichedNodesByCrackEnrLastPoint()
                            .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside().add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }
              }

              for (int j = 0; j < getElemDiscontinuity().size(); j++) {
                for (int i = 0; i < getElemDiscontinuity().get(j).getIncidence().size(); i++) {
                  if (getElemDiscontinuity().get(j).isSplit()
                      && !getEnrichedNodesByHeaviside()
                          .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())
                      && !nodesNotToBeEnriched
                          .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())) {
                    if (this.isEnrichableNode(getElemDiscontinuity().get(j).getIncidence().get(i).getNode(),
                        (IPoint3d) getElemDiscontinuity().get(j)
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                        (IPoint3d) getElemDiscontinuity().get(j)
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT))) {

                      nodesToBeEnrichedByHeaviside.add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                      getEnrichedNodesByHeaviside().add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                    }
                  }
                }
              }

              if (!this.getLastElement().isSplit()) {
                for (ElementNode elemNode : this.getLastElement().getIncidence()) {
                  Node node = elemNode.getNode();
                  if (nodesToBeEnrichedByHeaviside.contains(node)) {
                    nodesToBeEnrichedByHeaviside.remove(node);
                    getEnrichedNodesByHeaviside().remove(node);
                  }
                }
              }

              for (Element element : this.getElemDiscontinuity()) {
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

  @Override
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

    if (this.getEvaluationModel().equals("Global")) {
      evaluationModel = this.getGlobalModel();

    } else if (this.getEvaluationModel().equals("Local")) {
      evaluationModel = this.getModel();
    }

    // The change in direction angle is limited 15 degrees
    double deltaThetaLimit = Math.toRadians(15);

    String pointName = "";
    if (firstOrLastPoint == 1) {

      pointName = "First CrackTip Point";

    } else if (firstOrLastPoint == 2) {

      pointName = "Last CrackTip Point";
    }

    if (this.getFractureMode() == 1 || this.getFractureMode() == 2 || this.getFractureMode() == 3) {

      int[] fracModes = { this.getFractureMode() };

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
          fracModes, evaluationModel);

      k_I = interactionIntegral.getInteractionIntegral().get(this.getFractureMode() - 1);

      System.out.println("\n \n ----- SIFs evaluated in the " + this.getEvaluationModel() + " Model -----");

      System.out
          .println("Mode " + Integer.toString(this.getFractureMode()) + " SIF of the \"" + pointName + ":  " + k_I);

      // if (Math.abs(k_I) >= kC) {
      // canPropagate = 1;
      // }

      if (this.getFractureMode() == 1) {
        // Having the same theta for the mode I
        theta = theta0;
      } else {

        // Falta completar aqui! -GMF
      }

      crackPropagationData.add(canPropagate);
      crackPropagationData.add(theta);

    } else if (this.getFractureMode() == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };

      // interactionIntegral = new NewStressIntensityFactors(crackTip, theta0,
      // this.getIntegralRadiusMultiplier(),
      // fracModes, evaluationModel, crackPropagationCalculationOn);

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
          fracModes, evaluationModel);

      // ArrayList<Double> num = interactionIntegral.getInteractionIntegral();

      k_I = interactionIntegral.getInteractionIntegral().get(0);

      k_II = interactionIntegral.getInteractionIntegral().get(1);

      System.out.println("\n \n ----- SIFs evaluated in the " + this.getEvaluationModel() + " Model -----");

      System.out.println("\nMode I SIF of the " + pointName + ":  " + k_I);

      System.out.println("Mode II SIF of the " + pointName + ":  " + k_II);

      // if ((Math.pow(k_I, 2) + Math.pow(k_II, 2)) >= Math.pow(kC, 2)) {

      canPropagate = 1;

      double ratio = k_II / k_I;
      double a = -2.0 * (ratio);
      double b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

      theta = 2.0 * Math.atan2(a, b);

      if (firstOrLastPoint == 1) {
        theta = theta + this.getFirstTheta0();

      } else if (firstOrLastPoint == 2) {
        theta = theta + this.getLastTheta0();

      }

      if (theta > (2 * Math.PI)) {
        double value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
        value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
      }

      if (firstOrLastPoint == 1) {
        if (Math.abs(this.getFirstTheta0() - theta) > deltaThetaLimit) {
          if (this.getFirstTheta0() >= 0) {
            if (theta > this.getFirstTheta0()) {
              theta = this.getFirstTheta0() + deltaThetaLimit;
            } else if (theta < this.getFirstTheta0()) {
              theta = this.getFirstTheta0() - deltaThetaLimit;
            }
          } else {
            if (theta > this.getFirstTheta0()) {
              theta = this.getFirstTheta0() + deltaThetaLimit;
            } else if (theta < this.getFirstTheta0()) {
              theta = this.getFirstTheta0() - deltaThetaLimit;
            }
          }
        }
      } else if (firstOrLastPoint == 2) {
        if (Math.abs(this.getLastTheta0() - theta) > deltaThetaLimit) {
          if (this.getLastTheta0() >= 0) {
            if (theta > this.getLastTheta0()) {
              theta = this.getLastTheta0() + deltaThetaLimit;
            } else if (theta < this.getLastTheta0()) {
              theta = this.getLastTheta0() - deltaThetaLimit;
            }
          } else {
            if (theta > this.getLastTheta0()) {
              theta = this.getLastTheta0() + deltaThetaLimit;
            } else if (theta < this.getLastTheta0()) {
              theta = this.getLastTheta0() - deltaThetaLimit;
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
      this.setFirstTheta0(theta);
    } else if (firstOrLastPoint == 2) {
      this.setLastTheta0(theta);
    }

    crackPropagationCalculationOn = false;

    return crackPropagationData;
  }

  @Override
  public void calculateStressIntensityFactors() {

    ArrayList<Double> sifsFirstTip = new ArrayList<Double>();
    ArrayList<Double> sifsSecondTip = new ArrayList<Double>();

    IPoint3d crackTip = new IPoint3d();
    double theta0 = 0.0;

    NewStressIntensityFactors interactionIntegral;

    double kI = 0.0;
    double kII = 0.0;

    Model evaluationModel = new XigaModel();
    /*
     * if (this.getEvaluationModel().equals("Global")) { evaluationModel =
     * this.getGlobalModel();
     * 
     * } else if (this.getEvaluationModel().equals("Local")) { evaluationModel =
     * this.getModel(); }
     */
    
    if (((XigaElement) this.getModel().getElementsList().get(0)).isStep3()) {
      evaluationModel = this.getGlobalModel();
    } else {
      evaluationModel = this.getModel();
    }

    // Single Crack Tip:

    crackTip = this.getLastPoint();
    theta0 = this.getLastTheta0();

    if (this.getFractureMode() == 1) {

      int[] fracModes = { this.getFractureMode() };

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
          fracModes, evaluationModel);

      kI = interactionIntegral.getInteractionIntegral().get(this.getFractureMode() - 1);
      kII = 0.0;

      sifsSecondTip.add(kI);
      sifsSecondTip.add(kII);

    } else if (this.getFractureMode() == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };
      
      System.out.println("New SIFs: - crack tip = " + crackTip.getX() + ", " + crackTip.getY());

      interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
          fracModes, evaluationModel);

      kI = interactionIntegral.getInteractionIntegral().get(0);
      
      System.out.println("kI: "+ kI);

      kII = interactionIntegral.getInteractionIntegral().get(1);
      
      System.out.println("kII: "+ kII);

      sifsSecondTip.add(kI);
      sifsSecondTip.add(kII);
    }

    this.setSifsSecondCrackTip(sifsSecondTip);

    // Double Crack tip:

    if (this.getSingleOrDoubleCrackTip() == 2) {

      crackTip = this.getFirstPoint();
      theta0 = this.getFirstTheta0();

      if (this.getFractureMode() == 1) {

        int[] fracModes = { this.getFractureMode() };

        interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
            fracModes, evaluationModel);

        kI = interactionIntegral.getInteractionIntegral().get(this.getFractureMode() - 1);
        kII = 0.0;

        sifsFirstTip.add(kI);
        sifsFirstTip.add(kII);

      } else if (this.getFractureMode() == 4) {
        // Modes I and II

        int[] fracModes = { 1, 2 };

        System.out.println("New SIFs: - crack tip = " + crackTip.getX() + ", " + crackTip.getY());
        
        interactionIntegral = new NewStressIntensityFactors(crackTip, theta0, this.getIntegralRadiusMultiplier(),
            fracModes, evaluationModel);

        kI = interactionIntegral.getInteractionIntegral().get(0);
        
        System.out.println("KI: " + kI);

        kII = interactionIntegral.getInteractionIntegral().get(1);
        
        System.out.println("KII: " + kII);

        sifsFirstTip.add(kI);
        sifsFirstTip.add(kII);
      }
      this.setSifsFirstCrackTip(sifsFirstTip);

    }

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

    if (this.getEvaluationModel().equals("Global")) {
      evaluationModel = this.getGlobalModel();

    } else if (this.getEvaluationModel().equals("Local")) {
      evaluationModel = this.getModel();
    }

    // The change in direction angle is limited 15 degrees
    double deltaThetaLimit = Math.toRadians(15);

    String pointName = "";
    if (firstOrLastPoint == 1) {

      pointName = "First CrackTip Point";

    } else if (firstOrLastPoint == 2) {

      pointName = "Last CrackTip Point";
    }

    if (this.getFractureMode() == 4) {
      // Modes I and II

      int[] fracModes = { 1, 2 };

      k_I = KI;

      k_II = KII;
      
      System.out.println("\n \n ----- SIFs evaluated in the " + this.getEvaluationModel() + " Model -----");

      System.out.println("\nMode I SIF of the " + pointName + ":  " + k_I);

      System.out.println("Mode II SIF of the " + pointName + ":  " + k_II);

      canPropagate = 1;

      double ratio = k_II / k_I;
      double a = -2.0 * (ratio);
      double b = 1.0 + Math.sqrt(1.0 + 8.0 * ratio * ratio);

      theta = 2.0 * Math.atan2(a, b);

      if (firstOrLastPoint == 1) {
        theta = theta + this.getFirstTheta0();

      } else if (firstOrLastPoint == 2) {
        theta = theta + this.getLastTheta0();

      }

      if (theta > (2 * Math.PI)) {
        double value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
        value = theta % (2 * Math.PI);
        theta = value * (2 * Math.PI);
      }

      if (firstOrLastPoint == 1) {
        if (Math.abs(this.getFirstTheta0() - theta) > deltaThetaLimit) {
          if (this.getFirstTheta0() >= 0) {
            if (theta > this.getFirstTheta0()) {
              theta = this.getFirstTheta0() + deltaThetaLimit;
            } else if (theta < this.getFirstTheta0()) {
              theta = this.getFirstTheta0() - deltaThetaLimit;
            }
          } else {
            if (theta > this.getFirstTheta0()) {
              theta = this.getFirstTheta0() + deltaThetaLimit;
            } else if (theta < this.getFirstTheta0()) {
              theta = this.getFirstTheta0() - deltaThetaLimit;
            }
          }
        }
      } else if (firstOrLastPoint == 2) {
        if (Math.abs(this.getLastTheta0() - theta) > deltaThetaLimit) {
          if (this.getLastTheta0() >= 0) {
            if (theta > this.getLastTheta0()) {
              theta = this.getLastTheta0() + deltaThetaLimit;
            } else if (theta < this.getLastTheta0()) {
              theta = this.getLastTheta0() - deltaThetaLimit;
            }
          } else {
            if (theta > this.getLastTheta0()) {
              theta = this.getLastTheta0() + deltaThetaLimit;
            } else if (theta < this.getLastTheta0()) {
              theta = this.getLastTheta0() - deltaThetaLimit;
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
      this.setFirstTheta0(theta);
      this.setNextFirstTheta(theta);
    } else if (firstOrLastPoint == 2) {
      this.setNextLastTheta(theta);
      this.setLastTheta0(theta);
    }

    crackPropagationCalculationOn = false;

    return crackPropagationData;
  }
  
public void update2(ArrayList<Double> allKI, ArrayList<Double> allKII) {
    
    if (this.isAdaptiveLocalModel()) {

      // UPDATE FIRST POINT

      if (this.getSingleOrDoubleCrackTip() == 2) {

        // Check if the first point can propagate:
        ArrayList<Double> firstPointCrackData = new ArrayList<Double>();
        try {
          firstPointCrackData = this.getCrackPropagationStatus2(allKI.get(allKI.size()-1), allKII.get(allKII.size()-1), this.getFirstTheta0(), 1);
        } catch (Exception e) {
          e.printStackTrace();
        }

        // If the propagation occurs, propagate the first point by the
        // crackIncrement value:
        if (firstPointCrackData.get(0) == 1) {

          IPoint3d point = new IPoint3d(
              getFirstPoint().getX() + this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
              getFirstPoint().getY() + this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)), 0);

          this.setNextFirstPoint(point);
          
          System.out
              .println("New firstPoint: (" + this.getNextFirstPoint().getX() + ", " + this.getNextFirstPoint().getY() + ")");

        }
      }

      // UPDATE LAST POINT

      // Check if the last point can propagate:
      ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus2(allKI.get(allKI.size()-1), allKII.get(allKII.size()-1), this.getLastTheta0(), 2);

      // If the propagation occurs, propagate the first point by the
      // crackIncrement value:
      if (lastPointCrackData.get(0) == 1) {

        IPoint3d point = new IPoint3d(
            getLastPoint().getX() + this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
            getLastPoint().getY() + this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);

        this.setNextLastPoint(point);

        System.out.println(
            "New secondPoint: (" + this.getNextLastPoint().getX() + ", " + this.getNextLastPoint().getY() + ")");

      }
    } else if (!this.isAdaptiveLocalModel()) {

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
      if (this.getSingleOrDoubleCrackTip() > 1) {
        if (this.isLastPointPropagateStatus() && this.isFirstPointPropagateStatus()) {
          crackTipsOnOuterBoundEdge = true;
        }
      } else {
        if (this.isLastPointPropagateStatus()) {
          crackTipsOnOuterBoundEdge = true;
        }
      }

      propagation = true;
      while (propagation && !crackTipsOnOuterBoundEdge) {
        // Looking for currentFirstPointElem
        currentFirstPointElem = null;
        if (this.getSingleOrDoubleCrackTip() > 1) {
          if (ComputationalGeometry.isPointInOrOnPolygon(getFirstPoint(), getFirstElement().getVerticesIga())) {
            currentFirstPointElem = getFirstElement();
            if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), getFirstElement().getVerticesIga())) {
              firstPointInsideElem = true;
            }
          } else {
            for (int i = 0; i < getElements().size(); i++) {
              if (ComputationalGeometry.isPointInOrOnPolygon(getFirstPoint(), getElements().get(i).getVerticesIga())) {
                currentFirstPointElem = getElements().get(i);
                if (ComputationalGeometry.isPointInPolygon(getFirstPoint(), currentFirstPointElem.getVerticesIga())) {
                  firstPointInsideElem = true;
                }
                break;
              }
            }
          }
        }

        // Looking for currentLastPointElem
        currentLastPointElem = null;
        if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getLastElement().getVerticesIga())) {
          currentLastPointElem = getLastElement();
          if (ComputationalGeometry.isPointInPolygon(getLastPoint(), getFirstElement().getVerticesIga())) {
            lastPointInsideElem = true;
          }
        } else {
          for (int i = 0; i < getElements().size(); i++) {
            if (ComputationalGeometry.isPointInOrOnPolygon(getLastPoint(), getElements().get(i).getVerticesIga())) {
              currentLastPointElem = getElements().get(i);
              if (ComputationalGeometry.isPointInPolygon(getLastPoint(), currentLastPointElem.getVerticesIga())) {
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

          ArrayList<Double> firstPointCrackData = this.getCrackPropagationStatus(getFirstPoint(), this.getFirstTheta0(),
              1);
          if (!this.isFirstPointPropagateStatus()) {
            if (firstPointCrackData.get(0) == 1) {
              Element lastCurrentFirstPointElem = null;
              propagationFirstPoint = true;
              currentElementEdges = currentFirstPointElem.getShape().getLines(currentFirstPointElem.getIncidence());
              // calculating new first point by having theta and delta
              firstElementPoint = new IPoint3d(
                  getFirstPoint().getX() + this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
                  getFirstPoint().getY() + this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)), 0);
              secondElementPoint = (IPoint3d) currentFirstPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT);

              System.out
                  .println("New firstPoint: (" + firstElementPoint.getX() + ", " + firstElementPoint.getY() + ")");

              // If current element is FirstElemOnOuterBoundary, so we have to
              // stop the crack first
              // point near to outer boundary of the problem
              if (this.isFirstElemOnOuterBoundary()) {
                double distance = ComputationalGeometry
                    .PointToLineDistance(
                        this.getFirstElemOnOuterBoundEdges().getNodes().get(0), this.getFirstElemOnOuterBoundEdges()
                            .getNodes().get(this.getFirstElemOnOuterBoundEdges().getNodes().size() - 1),
                        firstElementPoint);
                if (distance <= this.getCrackIncrement()) {
                  propagationFirstPoint = false;
                  this.setFirstPointPropagateStatus(true);
                  if (distance <= (this.getCrackIncrement() / 5)) {
                    firstElementPoint = new IPoint3d(
                        getFirstPoint().getX() + 0.8 * this.getCrackIncrement() * Math.cos(firstPointCrackData.get(1)),
                        getFirstPoint().getY() + 0.8 * this.getCrackIncrement() * Math.sin(firstPointCrackData.get(1)),
                        0);
                  }
                }
              }
              // end of "if current element is FirstElemOnOuterBoundary..."
              firstPointInsideElem = false;
              if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint,
                  currentFirstPointElem.getVerticesIga())) {
                if (ComputationalGeometry.isPointInPolygon(firstElementPoint, currentFirstPointElem.getVerticesIga())) {
                  lastPointInsideElem = true;
                } else {
                  currentLastPointElem.setSplit(true);
                  ((XigaElement) currentLastPointElem).setDiscontTypeLabel(getLabel());
                }

                currentFirstPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT,
                    firstElementPoint);
                currentFirstPointElem.setElementValues(
                    getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL, getFirstPoint());

                lastCurrentFirstPointElem = getFirstElement();
                this.getAllFirstPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));

                this.getAllPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT));
                this.getAllPoints().add((IPoint3d) currentFirstPointElem
                    .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT_INTERNAL));
                if (!firstPointInsideElem) {
                }
              } else {
                for (int i = 0; i < getElements().size(); i++) {
                  if (ComputationalGeometry.isPointInOrOnPolygon(firstElementPoint,
                      getElements().get(i).getVerticesIga())) {
                    // if first point is inside of the element
                    if (ComputationalGeometry.isPointInPolygon(firstElementPoint,
                        getElements().get(i).getVerticesIga())) {
                      firstPointInsideElem = true;
                      //
                      lastCurrentFirstPointElem = currentFirstPointElem;
                      lastCurrentFirstPointElem.setSplit(true);
                      ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                      getElemDiscontinuity().add(getElements().get(i));
                      currentFirstPointElem = getElements().get(i);
                      currentFirstPointElem.setElementValues(
                          getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);

                      // finding currentFirstPointElem last point, i.e. the
                      // point
                      // on its boundary
                      currentElementEdges = currentFirstPointElem.getShape()
                          .getLines(currentFirstPointElem.getIncidence());
                      for (int j = 0; j < currentElementEdges.size(); j++) {
                        pIni = currentElementEdges.get(j).getNodes().get(0);
                        pFin = currentElementEdges.get(j).getNodes()
                            .get(currentElementEdges.get(j).getNodes().size() - 1);
                        if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getFirstPoint());
                          lastCurrentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getFirstPoint());
                          break;
                        } else {
                          intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                              pFin);
                          if (intersection != null) {
                            currentFirstPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                            lastCurrentFirstPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                            break;
                          }
                        }
                      } // end of "finding currentFirstPointElem last point..."
                      this.setFirstElement(currentFirstPointElem);
                      // adding first & last point to the arrays of points
                      this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                      this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                      this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                      this.getAllPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                      this.getAllPoints().add((IPoint3d) getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                      // end of "adding first & last point..."

                      break;
                      // end of "if first point is inside of the element"
                    } else {
                      // if first point is on the boundary of the element
                      boolean stop = false;
                      for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
                        pIni = getElements().get(i).getVerticesIga().get(j);
                        if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                          pFin = getElements().get(i).getVerticesIga().get(j + 1);
                        } else {
                          pFin = getElements().get(i).getVerticesIga().get(0);
                        }
                        if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                          getElemDiscontinuity().add(getElements().get(i));
                          currentFirstPointElem = getElements().get(i);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getFirstPoint());
                          lastCurrentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getFirstPoint());

                          this.setFirstElement(currentFirstPointElem);
                          // adding first & last point to the arrays of points
                          this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                          this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                          // end of "adding first & last point..."

                          stop = true;
                          break;

                        } else if (ComputationalGeometry.intersects(firstElementPoint, getFirstPoint(), pIni, pFin)) {
                          lastCurrentFirstPointElem = currentFirstPointElem;
                          lastCurrentFirstPointElem.setSplit(true);
                          ((GFemElement) lastCurrentFirstPointElem).setDiscontTypeLabel(getLabel());
                          getElemDiscontinuity().add(getElements().get(i));
                          currentFirstPointElem = getElements().get(i);
                          currentFirstPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, firstElementPoint);

                          // finding currentLastPointElem last point, i.e. the
                          // point on its boundary
                          currentElementEdges = currentFirstPointElem.getShape()
                              .getLines(currentFirstPointElem.getIncidence());
                          for (int l = 0; l < currentElementEdges.size(); j++) {
                            pIni = currentElementEdges.get(l).getNodes().get(0);
                            pFin = currentElementEdges.get(l).getNodes()
                                .get(currentElementEdges.get(l).getNodes().size() - 1);
                            intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                                pFin);
                            if (intersection != null) {
                              currentFirstPointElem.setElementValues(
                                  getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                              lastCurrentFirstPointElem.setElementValues(
                                  getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                              break;
                            }
                          } // end of "finding currentFirstPointElem first
                            // point..."

                          this.setFirstElement(currentFirstPointElem);

                          // adding first & last point to the arrays of points
                          this.getAllFirstPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                          this.getAllPoints().add((IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllFirstPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));

                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                          this.getAllPoints().add((IPoint3d) getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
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
                    ArrayList<ElementLine> currentElemEdges = getElements().get(i).getShape()
                        .getLines(getElements().get(i).getIncidence());
                    if (getElemDiscontinuity().contains(getElements().get(i))) {
                      for (int j = 0; j < currentElemEdges.size(); j++) {
                        pIni = currentElemEdges.get(j).getNodes().get(0);
                        pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                        intersection = ComputationalGeometry.intersection(firstElementPoint, getFirstPoint(), pIni,
                            pFin);
                        if (intersection != null) {
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          getElements().get(i).setSplit(true);
                          ((GFemElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                        intersection = ComputationalGeometry.intersection(firstElementPoint, this.getFirstPoint(), pIni,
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
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, firstPoint);
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, secondPoint);
                        } else if (firstPoint.distance(firstElementPoint) < secondPoint.distance(firstElementPoint)) {
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, firstPoint);
                          getElements().get(i).setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondPoint);
                        }
                      }
                      if (mustAdd) {
                        getElemDiscontinuity().add(getElements().get(i));
                        getElements().get(i).setSplit(true);
                        ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                currentElementEdges = this.getFirstElement().getShape().getLines(this.getFirstElement().getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  pointOnEdge = ComputationalGeometry
                      .intersectionIncludingExtension(firstElementPoint,
                          (IPoint3d) this.getFirstElement()
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT),
                          pIni, pFin);
                  if (pointOnEdge != null
                      && !pointOnEdge.isTheSame((IPoint3d) this.getFirstElement()
                          .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))
                      && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge,
                          this.getFirstElement().getVerticesIga())) {
                    if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
                      edgeDiscontinuityTip = currentElementEdges.get(l);
                      break;
                    }
                  }
                }
                pIni = edgeDiscontinuityTip.getNodes().get(0);
                pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
                int cont = 0;
                for (int l = 0; l < getElements().size(); l++) {
                  if (getElements().get(l).getIncidence().contains(pIni)
                      && getElements().get(l).getIncidence().contains(pFin)) {
                    cont++;
                    if (cont == 2) {
                      isOuterContourEdge = false;
                      break;
                    }
                  }
                }

                if (isOuterContourEdge) {
                  this.setFirstElemOnOuterBoundary(true);
                  this.setFirstElemOnOuterBoundEdges(edgeDiscontinuityTip);
                  propagationFirstPoint = false;
                } // end of "identifying if this first element..."
              }
              this.setFirstPoint(firstElementPoint);

              // Selects new nodes to be enriched:

              if (!this.isAdaptiveLocalModel()) {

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

                if (this.getEnrichedNodesByCrackEnrFirstPoint().size() > 0) {
                  for (int i = 0; i < this.getEnrichedNodesByCrackEnrFirstPoint().size(); i++) {
                    Node currentNode = this.getEnrichedNodesByCrackEnrFirstPoint().get(i);
                    this.removeNodeFromList(currentNode, getEnrichmentCrack1FirstPoint().getLabel());
                    this.removeNodeFromList(currentNode, getEnrichmentCrack2FirstPoint().getLabel());

                  }
                  this.getEnrichedNodesByCrackEnrFirstPoint().clear();
                }

                if (!this.getFirstElement().isSplit()) {
                  for (int i = 0; i < this.getFirstElement().getIncidence().size(); i++) {

                    double xFirstPoint = getFirstPoint().getX();
                    double yFirstPoint = getFirstPoint().getY();
                    double zFirstPoint = getFirstPoint().getZ();

                    ArrayList<Double> firstPointCoords = new ArrayList<Double>();
                    firstPointCoords.add(xFirstPoint);
                    firstPointCoords.add(yFirstPoint);
                    firstPointCoords.add(zFirstPoint);

                    this.getEnrichmentCrack1FirstPoint().setInitialPoint(firstPointCoords);
                    this.getEnrichmentCrack2FirstPoint().setInitialPoint(firstPointCoords);

                    this.getEnrichmentCrack1FirstPoint().setTheta0(this.getFirstTheta0());
                    this.getEnrichmentCrack1FirstPoint().setTheta0(this.getFirstTheta0());

                    if (!getEnrichedNodesByCrackEnrFirstPoint()
                        .contains(this.getFirstElement().getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByCrackEnrFirstPoint.add(this.getFirstElement().getIncidence().get(i).getNode());
                    }
                  }
                } else {
                  ArrayList<Node> nodesNotToBeEnriched = new ArrayList<Node>();
                  currentElementEdges = this.getFirstElement().getShape()
                      .getLines(this.getFirstElement().getIncidence());
                  for (int l = 0; l < currentElementEdges.size(); l++) {
                    pIni = currentElementEdges.get(l).getNodes().get(0);
                    pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                    if (ComputationalGeometry.isPointOnStraightLine(getFirstPoint(), pIni, pFin)) {
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                      nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                          .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                      break;
                    }
                  }
                  for (int i = 0; i < this.getFirstElement().getIncidence().size(); i++) {
                    if (!nodesNotToBeEnriched.contains(this.getFirstElement().getIncidence().get(i).getNode())
                        && !getEnrichedNodesByHeaviside()
                            .contains(this.getFirstElement().getIncidence().get(i).getNode())
                        && !getEnrichedNodesByCrackEnrFirstPoint()
                            .contains(this.getFirstElement().getIncidence().get(i).getNode())) {
                      nodesToBeEnrichedByHeaviside.add(this.getFirstElement().getIncidence().get(i).getNode());
                    }
                  }
                }

                if (lastCurrentFirstPointElem != null) {
                  for (int i = 0; i < lastCurrentFirstPointElem.getIncidence().size(); i++) {
                    if (lastCurrentFirstPointElem.isSplit()
                        && !getEnrichedNodesByHeaviside()
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())
                        && !nodesToBeEnrichedByCrackEnrFirstPoint
                            .contains(lastCurrentFirstPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentFirstPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentFirstPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside().add(lastCurrentFirstPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                for (int j = 0; j < getElemDiscontinuity().size(); j++) {
                  for (int i = 0; i < getElemDiscontinuity().get(j).getIncidence().size(); i++) {
                    if (getElemDiscontinuity().get(j).isSplit() && !getEnrichedNodesByHeaviside()
                        .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(getElemDiscontinuity().get(j).getIncidence().get(i).getNode(),
                          (IPoint3d) getElemDiscontinuity().get(j)
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT),
                          (IPoint3d) getElemDiscontinuity().get(j)
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside()
                            .add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                      }
                    }
                  }
                }

                if (!this.getFirstElement().isSplit()) {
                  for (ElementNode elemNode : this.getFirstElement().getIncidence()) {
                    Node node = elemNode.getNode();
                    if (nodesToBeEnrichedByHeaviside.contains(node)) {
                      nodesToBeEnrichedByHeaviside.remove(node);
                      getEnrichedNodesByHeaviside().remove(node);
                    }
                  }
                }

                for (Element element : this.getElemDiscontinuity()) {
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

        ArrayList<Double> lastPointCrackData = this.getCrackPropagationStatus(getLastPoint(), this.getLastTheta0(), 2);
        if (!this.isLastPointPropagateStatus()) {
          if (lastPointCrackData.get(0) == 1) {
            Element lastCurrentLastPointElem = null;
            propagationLastPoint = true;
            currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
            firstElementPoint = (IPoint3d) currentLastPointElem
                .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT);
            secondElementPoint = new IPoint3d(
                getLastPoint().getX() + this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
                getLastPoint().getY() + this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);

            System.out
                .println("New secondPoint: (" + secondElementPoint.getX() + ", " + secondElementPoint.getY() + ")");

            // If current element is LastElemOnOuterBoundary, so we have to stop
            // the crack last
            // point
            // near to outer boundary of the problem
            if (this.isLastElemOnOuterBoundary()) {
              double distance = ComputationalGeometry
                  .PointToLineDistance(
                      this.getLastElemOnOuterBoundEdges().getNodes().get(0), this.getLastElemOnOuterBoundEdges()
                          .getNodes().get(this.getLastElemOnOuterBoundEdges().getNodes().size() - 1),
                      secondElementPoint);
              if (distance <= this.getCrackIncrement()) {
                propagationLastPoint = false;
                this.setLastPointPropagateStatus(true);
                if (distance <= (this.getCrackIncrement() / 5)) {
                  secondElementPoint = new IPoint3d(
                      getLastPoint().getX() + 0.8 * this.getCrackIncrement() * Math.cos(lastPointCrackData.get(1)),
                      getLastPoint().getY() + 0.8 * this.getCrackIncrement() * Math.sin(lastPointCrackData.get(1)), 0);
                }
              }
            }
            // end of "if current element is LastElemOnOuterBoundary..."
            lastPointInsideElem = false;
            if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint, currentLastPointElem.getVerticesIga())) {
              if (ComputationalGeometry.isPointInPolygon(secondElementPoint, currentLastPointElem.getVerticesIga())) {
                lastPointInsideElem = true;
              } else {
                currentLastPointElem.setSplit(true);
                ((GFemElement) currentLastPointElem).setDiscontTypeLabel(getLabel());
              }
              currentLastPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
                  secondElementPoint);
              currentLastPointElem.setElementValues(
                  getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT_INTERNAL, getLastPoint());
              this.getAllLastPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

              this.getAllPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT_INTERNAL));
              this.getAllPoints().add((IPoint3d) currentLastPointElem
                  .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
              if (!lastPointInsideElem) {
              }
            } else {
              for (int i = 0; i < getElements().size(); i++) {
                if (ComputationalGeometry.isPointInOrOnPolygon(secondElementPoint,
                    getElements().get(i).getVerticesIga())) {
                  // if last point is inside of the element
                  if (ComputationalGeometry.isPointInPolygon(secondElementPoint,
                      getElements().get(i).getVerticesIga())) {
                    lastPointInsideElem = true;
                    lastCurrentLastPointElem = currentLastPointElem;
                    lastCurrentLastPointElem.setSplit(true);
                    ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                    getElemDiscontinuity().add(getElements().get(i));
                    currentLastPointElem = getElements().get(i);
                    currentLastPointElem.setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT,
                        secondElementPoint);

                    // Finding currentLastPointElem first point, i.e. the point
                    // on its boundary
                    currentElementEdges = currentLastPointElem.getShape().getLines(currentLastPointElem.getIncidence());
                    for (int j = 0; j < currentElementEdges.size(); j++) {
                      pIni = currentElementEdges.get(j).getNodes().get(0);
                      pFin = currentElementEdges.get(j).getNodes()
                          .get(currentElementEdges.get(j).getNodes().size() - 1);
                      if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, getLastPoint());
                        lastCurrentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, getLastPoint());
                        break;
                      } else {
                        intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni,
                            pFin);
                        if (intersection != null) {
                          currentLastPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT, intersection);
                          lastCurrentLastPointElem.setElementValues(
                              getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_SECOND_POINT, intersection);
                          break;
                        }
                      }
                    } // end of "finding currentLastPointElem first point..."
                    this.setLastElement(currentLastPointElem);
                    // adding first & last point to the arrays of points
                    this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                    this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                    this.getAllLastPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                    this.getAllPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                    this.getAllPoints().add((IPoint3d) getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                    // end of "adding first & last point..."
                    break;
                    // end of "if last point is inside of the element"
                  } else {
                    // if last point is on the boundary of the element
                    boolean stop = false;
                    for (int j = 0; j < getElements().get(i).getVerticesIga().size(); j++) {
                      pIni = getElements().get(i).getVerticesIga().get(j);
                      if ((j + 1) != getElements().get(i).getVerticesIga().size()) {
                        pFin = getElements().get(i).getVerticesIga().get(j + 1);
                      } else {
                        pFin = getElements().get(i).getVerticesIga().get(0);
                      }
                      if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                        getElemDiscontinuity().add(getElements().get(i));
                        currentLastPointElem = getElements().get(i);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondElementPoint);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, getLastPoint());
                        lastCurrentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, getLastPoint());

                        this.setLastElement(currentLastPointElem);
                        // adding first & last point to the arrays of points
                        this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllLastPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        // end of "adding first & last point..."

                        stop = true;
                        break;

                      } else if (ComputationalGeometry.intersects(secondElementPoint, getLastPoint(), pIni, pFin)) {
                        lastCurrentLastPointElem = currentLastPointElem;
                        lastCurrentLastPointElem.setSplit(true);
                        ((XigaElement) lastCurrentLastPointElem).setDiscontTypeLabel(getLabel());
                        getElemDiscontinuity().add(getElements().get(i));
                        currentLastPointElem = getElements().get(i);
                        currentLastPointElem.setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondElementPoint);

                        // Finding currentLastPointElem first point, i.e. the
                        // point on its boundary
                        currentElementEdges = currentLastPointElem.getShape()
                            .getLines(currentLastPointElem.getIncidence());
                        for (int l = 0; l < currentElementEdges.size(); j++) {
                          pIni = currentElementEdges.get(l).getNodes().get(0);
                          pFin = currentElementEdges.get(l).getNodes()
                              .get(currentElementEdges.get(l).getNodes().size() - 1);
                          intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni,
                              pFin);
                          if (intersection != null) {
                            currentLastPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, intersection);
                            lastCurrentLastPointElem.setElementValues(
                                getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, intersection);
                            break;
                          }
                        } // end of "finding currentLastPointElem first
                          // point..."
                        this.setLastElement(currentLastPointElem);
                        // adding first & last point to the arrays of points
                        this.getAllLastPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
                        this.getAllPoints().add((IPoint3d) lastCurrentLastPointElem
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllLastPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));

                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT));
                        this.getAllPoints().add((IPoint3d) getLastElement()
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT));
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
                  ArrayList<ElementLine> currentElemEdges = getElements().get(i).getShape()
                      .getLines(getElements().get(i).getIncidence());
                  if (getElemDiscontinuity().contains(getElements().get(i))) {
                    for (int j = 0; j < currentElemEdges.size(); j++) {
                      pIni = currentElemEdges.get(j).getNodes().get(0);
                      pFin = currentElemEdges.get(j).getNodes().get(currentElemEdges.get(j).getNodes().size() - 1);
                      intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni, pFin);
                      if (intersection != null) {
                        getElements().get(i).setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, intersection);
                        getElements().get(i).setSplit(true);
                        ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
                      intersection = ComputationalGeometry.intersection(secondElementPoint, getLastPoint(), pIni, pFin);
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
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, firstPoint);
                        getElements().get(i).setElementValues(
                            getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, secondPoint);
                      } else if (firstPoint.distance(secondElementPoint) < secondPoint.distance(secondElementPoint)) {
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT, firstPoint);
                        getElements().get(i)
                            .setElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT, secondPoint);
                      }
                    }
                    if (mustAdd) {
                      getElemDiscontinuity().add(getElements().get(i));
                      getElements().get(i).setSplit(true);
                      ((XigaElement) getElements().get(i)).setDiscontTypeLabel(getLabel());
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
              currentElementEdges = this.getLastElement().getShape().getLines(this.getLastElement().getIncidence());
              for (int l = 0; l < currentElementEdges.size(); l++) {
                pIni = currentElementEdges.get(l).getNodes().get(0);
                pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                pointOnEdge = ComputationalGeometry.intersectionIncludingExtension(secondElementPoint, (IPoint3d) this
                    .getLastElement().getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                    pIni, pFin);
                if (pointOnEdge != null
                    && !pointOnEdge.isTheSame((IPoint3d) this.getLastElement()
                        .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByGfem.ELM_FIRST_POINT))
                    && ComputationalGeometry.isPointInOrOnPolygon(pointOnEdge,
                        this.getLastElement().getVerticesIga())) {
                  if (ComputationalGeometry.isPointOnStraightLine(pointOnEdge, pIni, pFin)) {
                    edgeDiscontinuityTip = currentElementEdges.get(l);
                    break;
                  }
                }
              }
              pIni = edgeDiscontinuityTip.getNodes().get(0);
              pFin = edgeDiscontinuityTip.getNodes().get(edgeDiscontinuityTip.getNodes().size() - 1);
              int cont = 0;
              for (int l = 0; l < getElements().size(); l++) {
                if (getElements().get(l).getIncidence().contains(pIni)
                    && getElements().get(l).getIncidence().contains(pFin)) {
                  cont++;
                  if (cont == 2) {
                    isOuterContourEdge = false;
                    break;
                  }
                }
              }

              if (isOuterContourEdge) {
                this.setLastElemOnOuterBoundary(true);
                this.setLastElemOnOuterBoundEdges(edgeDiscontinuityTip);
              }
              // end of "identifying if this last element..."
            }
            this.setLastPoint(secondElementPoint);

            // Selects new nodes to be enriched

            if (!isAdaptiveLocalModel()) {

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

              if (this.getEnrichedNodesByCrackEnrLastPoint().size() > 0) {
                for (int i = 0; i < this.getEnrichedNodesByCrackEnrLastPoint().size(); i++) {
                  Node currentNode = this.getEnrichedNodesByCrackEnrLastPoint().get(i);
                  this.removeNodeFromList(currentNode, getEnrichmentCrack1LastPoint().getLabel());
                  this.removeNodeFromList(currentNode, getEnrichmentCrack2LastPoint().getLabel());
                }
                this.getEnrichedNodesByCrackEnrLastPoint().clear();
              }

              if (!this.getLastElement().isSplit()) {
                for (int i = 0; i < this.getLastElement().getIncidence().size(); i++) {

                  double xLastPoint = getLastPoint().getX();
                  double yLastPoint = getLastPoint().getY();
                  double zLastPoint = getLastPoint().getZ();

                  ArrayList<Double> lastPointCoords = new ArrayList<Double>();
                  lastPointCoords.add(xLastPoint);
                  lastPointCoords.add(yLastPoint);
                  lastPointCoords.add(zLastPoint);

                  this.getEnrichmentCrack1LastPoint().setInitialPoint(lastPointCoords);
                  this.getEnrichmentCrack2LastPoint().setInitialPoint(lastPointCoords);

                  this.getEnrichmentCrack1LastPoint().setTheta0(this.getLastTheta0());
                  this.getEnrichmentCrack2LastPoint().setTheta0(this.getLastTheta0());

                  if (!getEnrichedNodesByCrackEnrLastPoint()
                      .contains(this.getLastElement().getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByCrackEnrLastPoint.add(this.getLastElement().getIncidence().get(i).getNode());
                  }
                }
              } else {

                currentElementEdges = this.getLastElement().getShape().getLines(this.getLastElement().getIncidence());
                for (int l = 0; l < currentElementEdges.size(); l++) {
                  pIni = currentElementEdges.get(l).getNodes().get(0);
                  pFin = currentElementEdges.get(l).getNodes().get(currentElementEdges.get(l).getNodes().size() - 1);
                  if (ComputationalGeometry.isPointOnStraightLine(getLastPoint(), pIni, pFin)) {
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes().get(0).getNode());
                    nodesNotToBeEnriched.add(currentElementEdges.get(l).getNodes()
                        .get(currentElementEdges.get(l).getNodes().size() - 1).getNode());
                    break;
                  }
                }
                for (int i = 0; i < this.getLastElement().getIncidence().size(); i++) {
                  if (!nodesNotToBeEnriched.contains(this.getLastElement().getIncidence().get(i).getNode())
                      && !getEnrichedNodesByCrackEnrLastPoint()
                          .contains(this.getLastElement().getIncidence().get(i).getNode())
                      && !getEnrichedNodesByHeaviside()
                          .contains(this.getLastElement().getIncidence().get(i).getNode())) {
                    nodesToBeEnrichedByHeaviside.add(this.getLastElement().getIncidence().get(i).getNode());
                    getEnrichedNodesByHeaviside().add(this.getLastElement().getIncidence().get(i).getNode());
                  }
                }
              }

              if (lastCurrentLastPointElem != null) {
                if (lastCurrentLastPointElem.isSplit()) {
                  for (int i = 0; i < lastCurrentLastPointElem.getIncidence().size(); i++) {
                    if (!getEnrichedNodesByHeaviside()
                        .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())
                        && !getEnrichedNodesByCrackEnrLastPoint()
                            .contains(lastCurrentLastPointElem.getIncidence().get(i).getNode())) {
                      if (this.isEnrichableNode(lastCurrentLastPointElem.getIncidence().get(i).getNode(),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                          (IPoint3d) lastCurrentLastPointElem
                              .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT))) {

                        nodesToBeEnrichedByHeaviside.add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                        getEnrichedNodesByHeaviside().add(lastCurrentLastPointElem.getIncidence().get(i).getNode());
                      }
                    }
                  }
                }
              }

              for (int j = 0; j < getElemDiscontinuity().size(); j++) {
                for (int i = 0; i < getElemDiscontinuity().get(j).getIncidence().size(); i++) {
                  if (getElemDiscontinuity().get(j).isSplit()
                      && !getEnrichedNodesByHeaviside()
                          .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())
                      && !nodesNotToBeEnriched
                          .contains(getElemDiscontinuity().get(j).getIncidence().get(i).getNode())) {
                    if (this.isEnrichableNode(getElemDiscontinuity().get(j).getIncidence().get(i).getNode(),
                        (IPoint3d) getElemDiscontinuity().get(j)
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_FIRST_POINT),
                        (IPoint3d) getElemDiscontinuity().get(j)
                            .getElementValues(getLabel() + "-" + NewLefmCrackGrowthByXiga.ELM_SECOND_POINT))) {

                      nodesToBeEnrichedByHeaviside.add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                      getEnrichedNodesByHeaviside().add(getElemDiscontinuity().get(j).getIncidence().get(i).getNode());
                    }
                  }
                }
              }

              if (!this.getLastElement().isSplit()) {
                for (ElementNode elemNode : this.getLastElement().getIncidence()) {
                  Node node = elemNode.getNode();
                  if (nodesToBeEnrichedByHeaviside.contains(node)) {
                    nodesToBeEnrichedByHeaviside.remove(node);
                    getEnrichedNodesByHeaviside().remove(node);
                  }
                }
              }

              for (Element element : this.getElemDiscontinuity()) {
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

}
