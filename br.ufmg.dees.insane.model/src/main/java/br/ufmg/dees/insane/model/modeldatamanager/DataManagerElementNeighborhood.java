package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.elementedge.ElementEdge;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * This class constructs the element Neighborhood
 * 
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class DataManagerElementNeighborhood extends ModelDataManager{ 
  
 //no femmodel continuous discontinuous pode ter uma lista de edges (ou no data manager)
//duplicar também a aresta (pensar se cria um data manager especifico para isso)
//possibilidade criar uma nova classe edge como parte do modelo

  private Model model;
  
  private HashMap<ElementEdge,Element> elementsMap = new HashMap<ElementEdge,Element>(); //recebe uma aresta e um elemento 
  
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
  Iterator<ElementEdge> ite = elementsMap.keySet().iterator();
  while (ite.hasNext()) {
    ElementEdge edge = ite.next();
    Element er = elementsMap.get(edge);
    
    Iterator<ElementEdge> ite2 = elementsMap.keySet().iterator();
    while (ite2.hasNext()) {
      ElementEdge aux = ite2.next();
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
          ElementEdge edge = new ElementEdge(n1,n2);
          elementsMap.put(edge, element);
        }else {
          Node n1 = incidence.get(i).getNode();
          Node n2 = incidence.get(0).getNode();
          ElementEdge edge = new ElementEdge(n1,n2);
          elementsMap.put(edge, element);
        }
      }
    }
  }
  




  public void update()throws Exception {
    
  }  
 

 
  
}