package br.ufmg.dees.insane.simulationmanager.setuper.boundarygetter;

import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class is responsible for getting the boundary of a model.
 * 
 * @author Hugo Mouro Leão
 * @since 28/04/2024
 * 
 */
public class BoundaryGetter {
  private HashMap<String,BoundaryGetterEdge> edges;
  private HashMap<String,Node> boundaryNodes;
  
  public BoundaryGetter() {
    edges = new HashMap<String,BoundaryGetterEdge>();
  }
  
  /**
   * Gets the boundary.
   * @return Return an array list with the boundary nodes.
   */
  public ArrayList<Node> getBoundaryNodes() {
    boundaryNodes = new HashMap<String,Node>();
    for(BoundaryGetterEdge edge : edges.values()) {
      if(edge.getNumberOfElements() == 1) {
        if(!boundaryNodes.containsKey(edge.getStartNode().getLabel())) {
          boundaryNodes.put(edge.getStartNode().getLabel(), edge.getStartNode());
        }
        if(!boundaryNodes.containsKey(edge.getEndNode().getLabel())) {
          boundaryNodes.put(edge.getEndNode().getLabel(), edge.getEndNode());
        }
      }
    }
    return new ArrayList<Node>(boundaryNodes.values());
  }
  
  
  /**
   * Insert and edge to the getter.
   * @param startNode Start node of the edge.
   * @param endNode End node of the edge.
   */
  public void insertEdge(Node startNode, Node endNode) {
    BoundaryGetterEdge edge = new BoundaryGetterEdge();
    edge.setStartNode(startNode);
    edge.setEndNode(endNode);
    insertEdge(edge);
  }
  
  /**
   * Inserts and edge to getter
   * @param edge
   */
  private void insertEdge(BoundaryGetterEdge edge) {
    BoundaryGetterEdge auxEdge = getEdge(edge);
    if(auxEdge == null) {
      edge.setNumberOfElements(1);
      String key = getHashmapKey(edge);
      edges.put(key, edge);
    } else {
      auxEdge.setNumberOfElements(auxEdge.getNumberOfElements() + 1);
    }
  }
  
  private BoundaryGetterEdge getEdge(BoundaryGetterEdge edge) {
    String key1 = getHashmapKey(edge.getStartNode(), edge.getEndNode());
    String key2 = getHashmapKey(edge.getEndNode(), edge.getStartNode());
    
    if(edges.containsKey(key1)) {
      return edges.get(key1);
    } else if (edges.containsKey(key2)) {
      return edges.get(key2);
    } else {
      return null;
    }
  }
  
  private String getHashmapKey(BoundaryGetterEdge edge) {
    return getHashmapKey(edge.getStartNode(), edge.getEndNode());
  }
  
  private String getHashmapKey(Node startNode, Node endNode) {
    return "startNode:" + startNode.getLabel() + ",endNode:" + endNode.getLabel();
  }
}
