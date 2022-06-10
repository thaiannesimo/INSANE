package br.ufmg.dees.insane.model.modeldatamanager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

/**
 * This class constructs the element Neighborhood
 * 
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class DataManagerElementNeighborhood extends ModelDataManager{ //no femmodel continuous discontinuous pode ter uma lista de edges (ou no data manager)
//duplicar também a aresta (pensar se cria um data manager especifico para isso)
//possibilidade criar uma nova classe edge como parte do modelo

  private Model model;
  
  private HashMap<EdgeElement,Element> elementsMap = new HashMap<EdgeElement,Element>(); //recebe uma aresta e um elemento 
  
  public DataManagerElementNeighborhood(Model model) {
    super.setModel(model);
    this.model = model;
  }

  /**
   * Initialize the model data manager.
   */
  public void init() {
    fillsElemenstMap();
    createdCloud();
    elementsMap = null;
  }
  
  
  public void compute() throws Exception {
   
  }


private void createdCloud() {//cria a vizinhança dos elementos
  Iterator<EdgeElement> ite = elementsMap.keySet().iterator();
  while (ite.hasNext()) {
    EdgeElement edge = ite.next();
    Element er = elementsMap.get(edge);
    
    Iterator<EdgeElement> ite2 = elementsMap.keySet().iterator();
    while (ite2.hasNext()) {
      EdgeElement aux = ite2.next();
      if(edge.compareTo(aux)) {
        Element el = elementsMap.get(aux);
        
        String erLabel = er.getLabel();
        String elLabel = el.getLabel();
        if (! (erLabel.equals(elLabel))) {
          
//          if (erLabel.equals(elLabel)) {
//            System.out.print("er: "+erLabel+" - el: "+elLabel);
//          }
//          
          if(er.getCloud().size()>4) {
            System.out.print("er: "+erLabel+" - el: "+elLabel);
            System.out.print("false");
          }
          
         // if ( (erLabel.equals(elLabel))) {
          
          //System.out.println("Cloud elemento "+er.getLabel()+":"+"add "+el.getLabel());
          er.getCloud().add(el);
          //el.getCloud().add(er);
         // }
         
          
          
          break;
        }
      }
    }
  }
}
  
  private void fillsElemenstMap() { //percorro a lista de elementos criando e setando arestas
    ArrayList<Element> elementsList = this.model.getElementsList();
    for(int j=0;j<elementsList.size();j++) {
      Element element = elementsList.get(j);
      ArrayList<ElementNode> incidence = element.getIncidence();
      //creating edgeselements
      for(int i = 0;i<incidence.size();i++) {
        if(i<(incidence.size()-1)) {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(i+1).getNode();
          EdgeElement edge = new EdgeElement(n1,n2);
          elementsMap.put(edge, element);
        }else {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(0).getNode();
          EdgeElement edge = new EdgeElement(n1,n2);
          elementsMap.put(edge, element);
        }
      }
    }
  }
  




  public void update()throws Exception {
    
  }  
  

 
  
}

  class EdgeElement {
    Node n1;
    Node n2;
    String label;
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