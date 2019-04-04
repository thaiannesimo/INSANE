package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.femmodel.FemModel;

/**
 * A class representing a numerical integration modification for modeling crack tips. 
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019).
 */
public class NumericalIntegrationDataManager extends ModelDataManager{

  /**
   * The constructor of this class
   */
  public NumericalIntegrationDataManager() {
    
  }
  
  /**
   * The constructor of this class.
   * @param model fem model.
   */
  public NumericalIntegrationDataManager(FemModel model) {
    this.setModel(model);
  }

  @Override
  public void init() {
    // TODO Auto-generated method stub
    
  }
  
  
  public void compute() throws Exception{
    throw new UnsupportedOperationException("Operation not supported");
    
  }
  
  
}
