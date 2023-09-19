package br.ufmg.dees.insane.model.femmodel;

import br.ufmg.dees.insane.model.modeldatamanager.SDMPDataManager;

import java.io.Serializable;
import java.util.ListIterator;

/**
 * A class representing a Statistical Distribution of Multiple Phases FEM model.
 * @author Matheus Moreno Fortes
 * @since August 2010, (30/08/2023)
 * @see FemModel
 **/

public class SDMPFemModel extends FemModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private SDMPDataManager sdmpDataManager;
  
  /**
   * (non-Javadoc).
   * @see br.ufmg.dees.insane.model.femmodel.FemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();
    
    sdmpDataManager = new SDMPDataManager(this);
      
    long tempoInicial = System.currentTimeMillis();
    sdmpDataManager.init6();
    //indirectMethod.init();
    System.out.println("o metodo executou em " + (System.currentTimeMillis() - tempoInicial));
    System.exit(0);
    
    
  }


}