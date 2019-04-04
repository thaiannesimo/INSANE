package br.ufmg.dees.insane.model.numericalintegration;

import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.computationalgeometry.triangulation.Triangulation;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

/**
 * A class representing a numerical integration strategy by subdivision of elements.
 * Can be used for elements which are splitted by a crack.
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019)
 */
public class SubdivisionOfElements extends NumericalIntegrationRedefinition {

  LinkedList<Vertex> nodesAboveCrack;
  LinkedList<Vertex> nodesBelowCrack;
  IPoint3d intersection;
  
  /**
   * The constructor of this class. 
   */
  public SubdivisionOfElements() {
    
  }
  
  public void init() {

    // Pontos de interseção
    
    IPoint3d pIni = new IPoint3d();
    IPoint3d pFin = new IPoint3d();
    
    //COMO ACESSAR???? não é new, é o ponto da DISCONTINUITYBYGFEM
    IPoint3d firstCrackPoint = new IPoint3d();
    IPoint3d lastCrackPoint = new IPoint3d();
    
    for (int j = 0; j < this.getElementToRedefine().getIncidence().size(); j++) {
      int k=1;
      pIni = this.getElementToRedefine().getIncidence().get(j);
      if ((j + 1) != this.getElementToRedefine().getIncidence().size()) {
        pFin = this.getElementToRedefine().getIncidence().get(j + 1);
      } else {
        pFin = this.getElementToRedefine().getIncidence().get(0);
      }
       
      if(ComputationalGeometry.intersects(pIni, pFin, firstCrackPoint, lastCrackPoint)) {
        
        intersection = ComputationalGeometry.intersection(pIni, pFin, firstCrackPoint, lastCrackPoint);
        Vertex intersectionVertex = new Vertex();
       
        intersectionVertex.setId("I" + k);
        intersectionVertex.setCoords(intersection);
       
        nodesAboveCrack.add(intersectionVertex);
        nodesBelowCrack.add(intersectionVertex);
        k++;
      }
    }
    
    // Incidência
    
    for(int i=0; i<this.getElementToRedefine().getIncidence().size(); i++) {
      Node node = this.getElementToRedefine().getIncidence().get(i);
      Vertex elmNode = new Vertex();
      
      double [] coords = new double [3];
      coords[0] = node.getX();
      coords[1] = node.getY();
      coords[2] = node.getZ();
      
      elmNode.setCoords(coords);
      elmNode.setId(node.getLabel());
      
      if(ComputationalGeometry.isPointInOrOnPolygon(intersection, this.getElementToRedefine().getIncidence())) {
        nodesAboveCrack.add(elmNode);
      }else {
        nodesBelowCrack.add(elmNode);
      }
    }
    
    // Baricentros
    
    Vertex barycentreAboveCrack = ComputationalGeometry.barycentre(nodesAboveCrack);
    nodesAboveCrack.add(barycentreAboveCrack);

    Vertex barycentreBelowCrack = ComputationalGeometry.barycentre(nodesBelowCrack);
    nodesBelowCrack.add(barycentreBelowCrack);
    
    // Triangulação
    
    fillTriangulation(nodesAboveCrack);
    fillTriangulation(nodesBelowCrack);
    
  }
  
  public void fillTriangulation(LinkedList<Vertex> nodesToTriangulation){
    
    Triangulation triangulation = new Triangulation(nodesToTriangulation);
    triangulation.compute();
    triangulation.fillHalfEdge();
    
    this.getElementToRedefine().getParametricElm().setRedefined(true);

  }
 
  
  
  
  
  
  
}
