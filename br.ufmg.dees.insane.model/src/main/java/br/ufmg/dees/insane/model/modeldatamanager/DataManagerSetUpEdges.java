package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.elementedge.ElementEdge;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.Iterator;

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
  private ArrayList<ElementEdge> elementsMap = new ArrayList<ElementEdge>(); //recebe uma aresta e um elemento 
  private ArrayList<ElementEdge> boundaryedges = new ArrayList<ElementEdge>(); //recebe aresta do contorno da malha 
  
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
      ElementEdge edge = null;
      //creating edgeselements
      for(int i = 0;i<incidence.size();i++) {
        if(i<(incidence.size()-1)) {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(i+1).getNode();
          edge = new ElementEdge(n1,n2);
          
          if(!this.containsEdge(edge)){
            elementsMap.add(edge);
            edge.getElement().add(element);
          }else{
            
            getEdge(edge).getElement().add(element);
          }
          
        }else {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(0).getNode();
          edge = new ElementEdge(n1,n2);
          
          if(!this.containsEdge(edge)){
            elementsMap.add(edge);
            edge.getElement().add(element);
          }else{
            getEdge(edge).getElement().add(element);
          }
          
        }
      }
      
  
     
    }
  }
  
  void defineBoundaryEdges() {
    
    Iterator<ElementEdge> it = elementsMap.iterator();
    while(it.hasNext()) {
      ElementEdge edge = it.next();
      
      if(edge.getElement().size()==1) {
        boundaryedges.add(edge);
      }
      
    }
    
  }

  void defineBoundaryNodes() {
  
    Iterator<ElementEdge> it = boundaryedges.iterator();
    while(it.hasNext()) {
      ElementEdge edge = it.next();
      
      //if(edge.element.size()==1) {
       edge.getN1().setBoundary(true);
       edge.getN1().setBoundary(true);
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

  private boolean containsEdge(ElementEdge edge) {
    for(int i=0;i<elementsMap.size();i++) {
      ElementEdge e = elementsMap.get(i);
      if(e.compareTo(edge)) {
        return true;
      }
    }
    return false;
  }
  
  
  private ElementEdge getEdge(ElementEdge edge) {
    for(int i=0;i<elementsMap.size();i++) {
      ElementEdge e = elementsMap.get(i);
      if(e.compareTo(edge)) {
        return e;
      }
    }
    return null;
  }

  public void update()throws Exception {
    
  }  
 
  
}

