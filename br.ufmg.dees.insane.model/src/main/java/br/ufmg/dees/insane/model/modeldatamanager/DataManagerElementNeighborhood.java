package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;

/**
 * This class constructs the element Neighborhood
 * 
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class DataManagerElementNeighborhood extends ModelDataManager{

  private Model model;
  
  
  public DataManagerElementNeighborhood(Model model) {
    super.setModel(model);
    this.model = model;
   
  }
  

  /**
   * Initialize the model data manager.
   */
  public void init() {
  
  }
  
 
  public void compute() throws Exception {
    
    
  }

  public void update()throws Exception {
    
  }  
  
  
}
