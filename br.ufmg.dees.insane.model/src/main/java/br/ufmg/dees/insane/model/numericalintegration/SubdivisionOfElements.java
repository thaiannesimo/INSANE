package br.ufmg.dees.insane.model.numericalintegration;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Delaunay;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Triangulation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class representing a numerical integration strategy by subdivision of elements.
 * Can be used for elements which are splitted by a crack.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019)
 */
public class SubdivisionOfElements extends NumericalIntegrationRedefinition {

  /**
   * List of vertices for triangulation above the crack.
   */
  private LinkedList<Vertex> nodesAboveCrack;
  
  /**
   * List of vertices for triangulation below the crack.
   */
  private LinkedList<Vertex> nodesBelowCrack;
  
  /**
   * Intersections points between crack and element edges.
   */
  private LinkedList<Vertex> intersectionPoints;
  
  /**
   * The constructor of this class. 
   */
  public SubdivisionOfElements() {
  }
  
  public void init() { 
    nodesAboveCrack = new LinkedList<Vertex>();
    nodesBelowCrack = new LinkedList<Vertex>();
    
    fillIntersectionVertices();
    fillIncidenceVertices();
    fillBarycentreVertices();
    fillTriangulation(nodesAboveCrack);
    fillTriangulation(nodesBelowCrack);
    this.getElementToRedefine().setRedefined(true);
    
    

  }
  
  /** Sets the intersection vertices between edges and the crack on the vertices list.
   * 
   */
  public void fillIntersectionVertices() {
    intersectionPoints = new LinkedList<Vertex>(); 
    IPoint3d firstCrackPoint = new IPoint3d();
    IPoint3d lastCrackPoint = new IPoint3d();
    
    // getting first and last point of the discontinuity corresponding to this element
    ListIterator<DiscontinuityByGfem> disc = this.getModel().getDiscontinuities().listIterator(); 
    while (disc.hasNext()){
      DiscontinuityByGfem discItem = disc.next();
      ListIterator<Element> elmList = discItem.getElemDiscontinuity().listIterator();
      while(elmList.hasNext()) {
        Element elmWithDisc = elmList.next();
        Element pElm = elmWithDisc.getParametricElm();
        if(pElm.getLabel().equals(this.getElementToRedefine().getLabel())) {
          firstCrackPoint = discItem.getFirstPoint();
          lastCrackPoint = discItem.getLastPoint();
        }
      }
    }

    // getting element edges
    int k = 1;
    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    
    for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      
      pIni = this.getElementToRedefine().getParametricElm().getIncidence().get(j).getNode().getPoint();
      if ((j + 1) != this.getElementToRedefine().getParametricElm().getIncidence().size()) {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(j + 1).getNode().getPoint();
      } else {
        pFin = this.getElementToRedefine().getParametricElm().getIncidence().get(0).getNode().getPoint();
      }

      // verifying if the crack intersects the edge
      if(ComputationalGeometry.intersects(pIni, pFin, firstCrackPoint, lastCrackPoint)
          || ComputationalGeometry.isPointOnStraightLine(firstCrackPoint, pIni, pFin)
          || ComputationalGeometry.isPointOnStraightLine(lastCrackPoint, pIni, pFin)) {  
        IPoint3d intersection = ComputationalGeometry.intersectionIncludingExtension(pIni, pFin, firstCrackPoint, lastCrackPoint);
        Vertex intersectionVertex = new Vertex();
        intersectionVertex.setId("I-" + k);
        intersectionVertex.setCoords(intersection);
        intersectionPoints.add(intersectionVertex);
        k++;
      }
    }
    
    // adding both intersections points to nodes to triangulation above and below the crack
    nodesAboveCrack.add(intersectionPoints.get(0));
    nodesAboveCrack.add(intersectionPoints.get(1));
    
    nodesBelowCrack.add(intersectionPoints.get(0));
    nodesBelowCrack.add(intersectionPoints.get(1));

  }
  
  /** Sets the incidence vertices for each triangulation (above and below the crack) 
   * on the vertices list.
   * 
   */
  public void fillIncidenceVertices() {
    for(int i=0; i<this.getElementToRedefine().getParametricElm().getIncidence().size(); i++) {
      Node node = this.getElementToRedefine().getParametricElm().getIncidence().get(i).getNode();
      Vertex elmNode = new Vertex();
      
      double [] coords = new double [3];
      coords[0] = node.getPoint().getX();
      coords[1] = node.getPoint().getY();
      coords[2] = node.getPoint().getZ();
      
      elmNode.setCoords(coords);
      elmNode.setId(node.getLabel());
      
      // verifying if the element node is above or below the discontinuity
      if(ComputationalGeometry.isPointAboveLine(elmNode.getCoords(), intersectionPoints.getFirst().getCoords(), intersectionPoints.getLast().getCoords())) {
        nodesAboveCrack.add(elmNode);
      }else {
        nodesBelowCrack.add(elmNode);
      }
    }
  }
  
  /** Sets the barycentre of each polygon (above and below the crack) on the
   * vertices list.
   * 
   */
  public void fillBarycentreVertices() {
    Vertex barycentreAboveCrack = ComputationalGeometry.barycentre(nodesAboveCrack);
    nodesAboveCrack.add(barycentreAboveCrack);

    Vertex barycentreBelowCrack = ComputationalGeometry.barycentre(nodesBelowCrack);
    nodesBelowCrack.add(barycentreBelowCrack);
  }
  
  /** Computes the triangulation from a vertices list and stores data on a 
   * half edge data structure.
   * 
   * @param nodesToTriangulation List of vertices to triangulation
   */
  public void fillTriangulation(LinkedList<Vertex> nodesToTriangulation){   
    Triangulation triangulation = new Triangulation(nodesToTriangulation);
    Delaunay delaunay = new Delaunay(nodesToTriangulation);
    triangulation.setDelaunay(delaunay);
    triangulation.compute();
    triangulation.fillHalfEdge();    
    triangulation.getHalfEdge().getSummary();
  }
  
  
  
}
