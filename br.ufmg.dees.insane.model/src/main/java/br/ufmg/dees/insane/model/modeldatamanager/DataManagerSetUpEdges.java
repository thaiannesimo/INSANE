package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

/**
 * This class constructs the element Neighborhood
 * 
 * @author Samuel Silva Penna
 * @since August 2023
 */
public class DataManagerSetUpEdges extends ModelDataManager{ 
  //no femmodel continuous discontinuous pode ter uma lista de edges (ou no data manager)
//duplicar também a aresta (pensar se cria um data manager especifico para isso)
//possibilidade criar uma nova classe edge como parte do modelo

  private Model model;
  
  private ArrayList<EdgeElement> elementsMap = new ArrayList<EdgeElement>(); //recebe uma aresta e um elemento 
  
  private ArrayList<EdgeElement> boundaryedges = new ArrayList<EdgeElement>(); //recebe uma aresta e um elemento 
  
  public DataManagerSetUpEdges(Model model) {
    super.setModel(model);
    this.model = model;
  }

  /**
   * Initialize the model data manager.
   */
  public void init() {
    fillsElemenstMap();
    defineBoundaryEdges();
    defineBoundaryNodes();
    defineBoundaryElements();
    elementsMap = null;
  }
  
  
  public void compute() throws Exception {
   
  }
  
  private void fillsElemenstMap() { //percorro a lista de elementos criando e setando arestas
    ArrayList<Element> elementsList = this.model.getElementsList();
    for(int j=0;j<elementsList.size();j++) {
      Element element = elementsList.get(j);
      ArrayList<ElementNode> incidence = element.getIncidence();
      EdgeElement edge = null;
      //creating edgeselements
      for(int i = 0;i<incidence.size();i++) {
        if(i<(incidence.size()-1)) {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(i+1).getNode();
          edge = new EdgeElement(n1,n2);
          
          if(!this.containsEdge(edge)){
            elementsMap.add(edge);
            edge.element.add(element);
          }else{
            
            getEdge(edge).element.add(element);
          }
          
        }else {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(0).getNode();
          edge = new EdgeElement(n1,n2);
          
          if(!this.containsEdge(edge)){
            elementsMap.add(edge);
            edge.element.add(element);
          }else{
            getEdge(edge).element.add(element);
          }
          
        }
      }
      
  
     
    }
  }
  
  void defineBoundaryEdges() {
    
    Iterator<EdgeElement> it = elementsMap.iterator();
    while(it.hasNext()) {
      EdgeElement edge = it.next();
      
      if(edge.element.size()==1) {
        boundaryedges.add(edge);
      }
      
    }
    
  }

  void defineBoundaryNodes() {
  
    Iterator<EdgeElement> it = boundaryedges.iterator();
    while(it.hasNext()) {
      EdgeElement edge = it.next();
      
      //if(edge.element.size()==1) {
       edge.n1.setBoundary(true);
       edge.n2.setBoundary(true);
     // }
      
    }
    
  }
  
  void defineBoundaryElements() {
	  
	    Iterator<Element> it = this.getModel().getElementsList().iterator();
	    while(it.hasNext()) {
	      Element element = it.next();
	      Iterator<ElementNode> incidence = element.getIncidence().iterator();
	      int aux = 0;
	      while(incidence.hasNext()) {
	    	 Node node = incidence.next().getNode();
	    	 if (node.isBoundary())
	    		 aux = aux +1;
	      }
	      if(aux >=2) {
	    	  element.setBoundaryElement(true);
	      }
	    }
	    
	  }

  private boolean containsEdge(EdgeElement edge) {
    for(int i=0;i<elementsMap.size();i++) {
      EdgeElement e = elementsMap.get(i);
      if(e.compareTo(edge)) {
        return true;
      }
    }
    return false;
  }
  
  
  private EdgeElement getEdge(EdgeElement edge) {
    for(int i=0;i<elementsMap.size();i++) {
      EdgeElement e = elementsMap.get(i);
      if(e.compareTo(edge)) {
        return e;
      }
    }
    return null;
  }

  public void update()throws Exception {
    
  }  
  

  class EdgeElement {
	    Node n1;
	    Node n2;
	    String label;

	    ArrayList<Element> element = new ArrayList<Element>();
	    
	    public EdgeElement(Node n1, Node n2) {
	      this.n1 = n1;
	      this.n2 = n2;
	      this.label = n1.getLabel().trim() + "-" + n2.getLabel().trim();
	    }
	    
	    public boolean compareTo(EdgeElement edge) {//informa que a aresta 1-3 é igual à 3-1
	      String s1 = n1.getLabel().trim();
	      String s2 = n2.getLabel().trim();

	      String id1 = s1 + "-" + s2;
	      String id2 = s2 + "-" + s1;
	      
	      boolean isEqual = false;
	      if(edge.label.equals(id1)||edge.label.equals(id2)) {
	        isEqual = true;
	      }
	      return isEqual;
	    }

	    
	    
	    
	  }
 
  
}

