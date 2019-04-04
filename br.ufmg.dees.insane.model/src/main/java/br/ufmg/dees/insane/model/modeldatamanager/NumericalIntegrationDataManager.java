package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.numericalintegration.NumericalIntegrationRedefinition;

import java.util.ListIterator;

/**
 * A class representing a numerical integration modification for modeling crack tips. 
 * 
 * @author Bruna Caroline
 * @since April 2019 (04/04/2019).
 */
public class NumericalIntegrationDataManager extends ModelDataManager{

  /** Identification of numerical integration redefinition. */
  private boolean isRedefinition = false;
  
  private NumericalIntegrationRedefinition numIntRedefinition;
  /**
   * The constructor of this class.
   */
  public NumericalIntegrationDataManager() {
    
  }
  
  /**
   * The constructor of this class.
   * @param model model.
   */
  public NumericalIntegrationDataManager(Model model) {
    this.setModel(model);
  }

  @Override
  public void init() {
    
  }
  
  @Override 
  public void compute() throws Exception{
    ListIterator<Element> itElm = this.getModel().getElementsList().listIterator();
    while (itElm.hasNext()) {
      Element elm = itElm.next();
      if(elm.isSplit() && !elm.isRedefined() || elm.isCrackTipInside() && !elm.isRedefined()) {
        getNumIntRedefinition().setElementToRedefine(elm);
        getNumIntRedefinition().init();
      }
    } 
  }
  
  /** Return true if the numerical integration redefinition is going to be utilized
   * or false otherwise.
   * @return true or false
   */
  public boolean isRedefinition() {
    return isRedefinition;
  }

  /** Sets true if the numerical integration redefinition is going to be utilized
   * or false otherwise.
   * @param isRedefinition
   */
  public void setRedefinition(boolean isRedefinition) {
    this.isRedefinition = isRedefinition;
  }

  /** Returns the numerical integration redefinition
   * @return Numerical integration redefinition
   */
  public NumericalIntegrationRedefinition getNumIntRedefinition() {
    return numIntRedefinition;
  }

  /** Sets the numerical integration redefinition
   * @param numIntRedefinition
   */
  public void setNumIntRedefinition(NumericalIntegrationRedefinition numIntRedefinition) {
    this.numIntRedefinition = numIntRedefinition;
  }

  
  
}
