package br.ufmg.dees.insane.simulationmanager.setuper.boundarygetter;

import br.ufmg.dees.insane.model.femmodel.node.Node;

public class BoundaryGetterEdge {
  private Node startNode;
  private Node endNode;
  private int numberOfElements;
  
  public Node getStartNode() {
    return startNode;
  }
  public void setStartNode(Node startNode) {
    this.startNode = startNode;
  }
  public Node getEndNode() {
    return endNode;
  }
  public void setEndNode(Node endNode) {
    this.endNode = endNode;
  }
  public int getNumberOfElements() {
    return numberOfElements;
  }
  public void setNumberOfElements(int numberOfElements) {
    this.numberOfElements = numberOfElements;
  }
  
  
}
