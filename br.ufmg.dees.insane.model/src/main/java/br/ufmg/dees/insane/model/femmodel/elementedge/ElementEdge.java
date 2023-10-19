package br.ufmg.dees.insane.model.femmodel.elementedge;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;

/** This class creates the object edge of an element
 * @author Samuel Penna and Livia Ramos
 *
 */
public class ElementEdge { //COMPARAR ESSA CLASSE COM  O DATA MANAGER --> TROCAR NOME PARA ELEMENTEDGE

  /**
   * First node of an edge
   */
  private Node n1;
  
  /**
   * Second node of an edge
   */
  private  Node n2;
  
  /**
   * Label that identifies an edge
   */
  private  String label;
  
  private  ArrayList<Element> element = new ArrayList<Element>();
  
  /** Constructor
   * @param n1 first node of an edge
   * @param n2 second node of an edge
   */
  public ElementEdge(Node n1, Node n2) {
    this.n1 = n1;
    this.n2 = n2;
    this.label = n1.getLabel().trim() + "-" + n2.getLabel().trim();
  }
  
  /** This method informs if the edge that call the method is equal to the 
   * edge informed as parameter
   * @param edge informed as parameter
   * @return isEqual true or false
   */
  public boolean compareTo(ElementEdge edge) {
    String s1 = n1.getLabel().trim();
    String s2 = n2.getLabel().trim();

    String id1 = s1 + "-" + s2;
    String id2 = s2 + "-" + s1;
    
    //informs that the edge x-y is equal to the edge y-x
    boolean isEqual = false;
    if(edge.label.equals(id1)||edge.label.equals(id2)) {
      isEqual = true;
    }
    return isEqual;
  }

  public Node getN1() {
    return n1;
  }

  public void setN1(Node n1) {
    this.n1 = n1;
  }

  public Node getN2() {
    return n2;
  }

  public void setN2(Node n2) {
    this.n2 = n2;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public ArrayList<Element> getElement() {
    return element;
  }

  public void setElement(ArrayList<Element> element) {
    this.element = element;
  }
  
  
}
