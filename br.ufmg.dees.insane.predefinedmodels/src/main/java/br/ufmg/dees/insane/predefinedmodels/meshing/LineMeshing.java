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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemConstantElement;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BL3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.predefinedmodels.geometry.Geometry;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryCorner;
import br.ufmg.dees.insane.predefinedmodels.geometry.GeometryEdge;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.predefinedmodels.main.Solver.BoundaryContinuity;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**  */
public abstract class LineMeshing {

  /**
   * @param model A BemModel.
   * @param corners An ArrayList<GeometryCorner>.
   * @param edges An ArrayList<GeometryElement>.
   * @param location A String.
   */
  public static void createCornersNodes(BemModel model, ArrayList<GeometryCorner> corners,
      ArrayList<GeometryEdge> edges, String location) {

    int nodesCount = model.getNumberOfActiveNodes() + 1;   //@ pega o número do próximo nó da malha

    for (int i = 0; i < corners.size(); i++) {          //@ para cada ponto de vértice da geometria

      GeometryCorner c = corners.get(i);                //@  "c" recebe ponto de vértice da vez

      if ((!c.isInternal() && location == Geometry.BOUNDARY) 
           || (c.isInternal() && location == Geometry.DOMAIN)) {

        BemNode n = new BemNode(c.getPoint());    //@ coloca informações do ponto no nó "n"
        n.setLabel("" + nodesCount);              
        nodesCount++;

        model.add(n);                         //@ carrega o nó da vez no modelo, e em "c"
        c.add(n);

        referenceCornerNodeToEdges(c, edges);    //@ atribui o nó da vez às extremidades dos lados (edges) correpondentes

        if (!c.isInternal()) {
          n.setNodeValues(Node.RESTRAINTS, c.displacementPrescribed());   //@ atribui restrições ao nó
        }
        if (c.isInternal()) {
          n.setInternal(true);
        }
      }
    }
  }

  /**
   * @param c A GeometryCorner.
   * @param edges An ArrayList<GeometryElement>.
   */
  public static void referenceCornerNodeToEdges(GeometryCorner c, ArrayList<GeometryEdge> edges) {

    for (int i = 0; i < edges.size(); i++) {

      GeometryEdge g = edges.get(i);

      if (g.getPi() == c) {
        g.getNodesList().add(0, c.getNodesList().get(0));
      }

      if (g.getPf() == c) {
        g.getNodesList().add(g.getNodesList().size(), c.getNodesList().get(0));
      }

    }
  }

  /**
   * @param model A BemModel.
   * @param edges An ArrayList<GeometryElement>.
   * @param overallFactor An Integer.
   * @param location A String.
   */
  public static void createEdgesNodes(BemModel model, ArrayList<GeometryEdge> edges, 
      Integer overallFactor, String location) {

    int nodesCount = model.getNumberOfActiveNodes() + 1;

    for (int i = 0; i < edges.size(); i++) {            //@ repetir para cada linha da geometria

      GeometryEdge g = edges.get(i);

      if ((!g.isInternal() && location == Geometry.BOUNDARY) 
          || (g.isInternal() && location == Geometry.DOMAIN)) {   //@ verifica se é linha interna

        Integer numberOfNodes = (int) Math.pow(2, overallFactor) 
            * g.getFactorlessNumberOfLinearElements();

        for (Integer j = 1; j < numberOfNodes; j++) {

          double xi = j.doubleValue() / numberOfNodes.doubleValue();   //@ fração da linha onde nó ficará

          double x = g.getXCoordAt(xi);     //@ Põe coords x,y,z de novo nó, somando a fração
          double y = g.getYCoordAt(xi);     //@   anterior à coordenada do ponto inicial.
          double z = g.getZCoordAt(xi);

          BemNode n = new BemNode(new IPoint3d(x, y, z));
          n.setLabel("" + nodesCount);
          nodesCount++;
          model.add(n);                   //@ insere o novo nó no modelo
          g.getNodesList().add(j, n);     //@ adiciona o novo nó à lista de nós da linha da vez

          if (!g.isInternal()) {
            n.setNodeValues(Node.RESTRAINTS, g.displacementPrescribed());   //@ atribui restrições
          }
          if (g.isInternal()) {
            n.setInternal(true);
          }

        }

      }
    }
  }

  /**
   * @param model A BemModel.
   * @param edges An ArrayList<GeometryElement>.
   * @param overallFactor An Integer.
   * @param location A String.
   */
  public static void createEdgesElements(BemModel model, ArrayList<GeometryEdge> edges,
      Integer overallFactor, String location) {

    boolean internalStatus = false;

    int elementsCount = model.getElementsList().size();

    for (int i = 0; i < edges.size(); i++) {            //@ repetir para cada linha da geometria

      GeometryEdge g = edges.get(i);

      if ((!g.isInternal() && location == Geometry.BOUNDARY)
          || (g.isInternal() && location == Geometry.DOMAIN)) {

        Shape shape = Shapes.getShapeForMeshGeneration(Shapes.EDGE, 
            Shapes.get1DElementType(g.getElementType()), null, model);  //@ tipo elemento, fç forma

        Integer numberOfElements = (int) Math.pow(2, overallFactor) 
            * g.getFactorlessNumberOfLinearElements();

        if (shape instanceof BL3) {
          numberOfElements = numberOfElements / 2;
        }     //@ BL3 elem. 3 nós=quadrático; BL1=constante; BL2 = linear.Se quadrático, nós geram 1/2 da quant de elem.
        
        for (Integer j = 1; j <= numberOfElements; j++) {   //@ para cada elemento a acrescentar

          BemElement be = new BemElement();

          if (Shapes.CONSTANT.equals(Shapes.get1DElementType(g.getElementType()))) {
            be = new BemConstantElement();
          }

          elementsCount++;
          be.setLabel("E" + elementsCount);
          be.setInternal(internalStatus);

          if ((shape instanceof BL1) || (shape instanceof BL2)) { //@ põe nó da linha no novo elem.
            be.addNode(g.getNodesList().get(j - 1));
            be.addNode(g.getNodesList().get(j));
          }

          if (shape instanceof BL3) {
            be.addNode(g.getNodesList().get(2 * j - 2));
            be.addNode(g.getNodesList().get(2 * j));
            be.addNode(g.getNodesList().get(2 * j - 1));
          }

          be.setConstitutiveModel(model.getConstitutiveModelsList().get(0));
          be.setAnalysisModel(model.getGlobalAnalysisModel());
          be.setProblemDriver(model.getProblemDriver());
          be.setShape(shape);

          be.initDefaultLambdaValues();
          be.setActive(true);
          g.add(be);

          if (!g.isInternal()) {

            model.add(be);    //@ atribui o elemento criado à lista de elementos de contorno

            for (int k = 0; k < be.getIncidence().size(); k++) {
              HashMap<String, Object> hash = new HashMap<String, Object>();
              hash.put(ElementNode.TRACTION_PRESCRIBED,
                  Mesh.getElementNodeTractionPrescriptonStatus(g.displacementPrescribed()));
              be.getIncidence().get(k).setElementNodeValues(hash);
            }

          }

        }
      }
    }
  }

  /** @param model A BemModel. */
  public static void setImposedElementDiscontinuities(BemModel model) {

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_CONTINUITY)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        if (be.getElementValues().get(Element.LAMBDA) != null) {
          be.getElementValues().remove(Element.LAMBDA);
          be.initDefaultLambdaValues();
        }
      }
      return;
    }

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        double[] lb = new double[2];
        for (int i = 0; i < 2; i++) {
          lb[i] = Solver.getBoundaryLambda();
        }
        be.getElementValues().put(Element.LAMBDA, lb);
      }
      return;
    }

    if (Solver.getBoundaryElementsContinuity().equals(BoundaryContinuity.IMPOSE_DISCONTINUITY_ONLY_AT_CORNERS)) {
      for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
        BemElement be = (BemElement) el.next();
        double[] lb = checkForCornersAndDefineLambdas(model, be);
        be.getElementValues().put(Element.LAMBDA, lb);
      }
      return;
    }

    System.out.print("\nError defining elements discontinuities. " + "<< " + Solver.getBoundaryElementsContinuity()
        + " >> is not a valid option.\n\n");

    throw new UnsupportedOperationException();

  }

  /**
   * @param model A BemModel.
   * @param be A BemElement.
   * @return A double[].
   */
  private static double[] checkForCornersAndDefineLambdas(BemModel model, BemElement be) {

    double[] lb = new double[2];

    // ---------------------------
    // (* Checking first node. *)
    // ---------------------------

    BemNode n0 = (BemNode) be.getIncidence().get(0).getNode();
    ArrayList<BemElement> n0Elements = model.getNodeBoundaryElements(n0);
    double dTheta0 = be.getAngleBetweenElementsOutwardNormalVectors(n0, n0Elements);

    if (Math.abs(dTheta0) >= Solver.getBoundaryDeltaTheta()) {
      lb[0] = Solver.getBoundaryLambda();
    } else {
      lb[0] = 1.0;
    }

    // ---------------------------
    // (* Checking second node. *)
    // ---------------------------

    BemNode n1 = (BemNode) be.getIncidence().get(1).getNode();
    ArrayList<BemElement> n1Elements = model.getNodeBoundaryElements(n1);
    double dTheta1 = be.getAngleBetweenElementsOutwardNormalVectors(n1, n1Elements);

    if (Math.abs(dTheta1) >= Solver.getBoundaryDeltaTheta()) {
      lb[1] = Solver.getBoundaryLambda();
    } else {
      lb[1] = 1.0;
    }

    // ---------------------------

    return lb;

  }

  /**
   * @param edges An ArrayList<GeometryElement>.
   * @param accumlatedPerimeter A double.
   * @return A double.
   */
  public static double locateAllNodesOnPerimeter(ArrayList<GeometryEdge> edges, Double accumlatedPerimeter) {

    for (int i = 0; i < edges.size(); i++) {

      GeometryEdge geoElm = edges.get(i);
      ArrayList<Element> elementsList = geoElm.getElementsList();

      for (int j = 0; j < elementsList.size(); j++) {

        ArrayList<ElementNode> incidences = elementsList.get(j).getIncidence();

        for (int k = 0; k < incidences.size(); k++) {
          BemNode n = (BemNode) incidences.get(k).getNode();

          if (!n.getNodeValues().containsKey(GeometryEdge.ETA)) {

            double eta = geoElm.getPointLocation(n.getPoint());

            PointValues dpv = new DoublePointValues();
            dpv.addPointValue(accumlatedPerimeter.doubleValue() + eta);
            n.setNodeValues(GeometryEdge.ETA, dpv);

            if (eta < 0.0 || eta > geoElm.getPerimeterPart()) {
              System.out.print("\nETA << " + eta + " >> out of bounds << " + geoElm.getPerimeterPart() + " >>.\n\n");
              throw new UnsupportedOperationException();
            }
          }
        }
      }
      accumlatedPerimeter = accumlatedPerimeter.doubleValue() + geoElm.getPerimeterPart();
    }

    return accumlatedPerimeter;

  }

  /**
   * @param edges An ArrayList<GeometryEdge>.
   * @param dmlb A double.
   */
  public static void setEdgeElementsLambdas(ArrayList<GeometryEdge> edges, double dmlb) {

    double[] mlb = new double[2];
    mlb[0] = dmlb;
    mlb[1] = dmlb;

    for (int i = 0; i < edges.size(); i++) {

      GeometryEdge edge = edges.get(i);

      for (int j = 0; j < edge.getElementsList().size(); j++) {
        edge.getElementsList().get(j).setElementValues(BemElement.LAMBDA, mlb);

      }
    }

  }

  /**
   * @param edge A GeometryEdge.
   * @param dmlb A double.
   */
  public static void setEdgeElementsLambdas(GeometryEdge edge, double dmlb) {

    double[] mlb = new double[2];
    mlb[0] = dmlb;
    mlb[1] = dmlb;

    for (int j = 0; j < edge.getElementsList().size(); j++) {
      edge.getElementsList().get(j).setElementValues(BemElement.LAMBDA, mlb);

    }

  }

  /**
   * @param edge A GeometryEdge.
   * @param dilb A double.
   * @param dmlb A double.
   * @param dflb A double.
   */
  public static void setEdgeElementsLambdas(GeometryEdge edge, double dilb, double dmlb, double dflb) {

    double[] ilb = new double[2];
    ilb[0] = dilb;
    ilb[1] = dmlb;

    double[] mlb = new double[2];
    mlb[0] = dmlb;
    mlb[1] = dmlb;

    double[] flb = new double[2];
    flb[0] = dmlb;
    flb[1] = dflb;

    for (int j = 0; j < edge.getElementsList().size(); j++) {

      if (j == 0) {
        edge.getElementsList().get(j).setElementValues(BemElement.LAMBDA, ilb);
      } else if (j == edge.getElementsList().size() - 1) {
        edge.getElementsList().get(j).setElementValues(BemElement.LAMBDA, flb);
      } else {
        edge.getElementsList().get(j).setElementValues(BemElement.LAMBDA, mlb);
      }

    }

  }

}
