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

  
  /** Numerical integration redefinition for split elements. */
  private NumericalIntegrationRedefinition splitRedefinition;
  
  /** Numerical integration redefinition for elements with a crack tip. */
  private NumericalIntegrationRedefinition crackTipRedefinition;
  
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
    ListIterator<Element> itElm = this.getModel().getElementsList().listIterator();
    while (itElm.hasNext()) {
      Element elm = itElm.next();
      if(elm.isSplit() && !elm.isRedefined()) {
        getSplitRedefinition().setElementToRedefine(elm);
        getSplitRedefinition().init();
      }
      if(elm.isCrackTipInside() && !elm.isRedefined()) {
        getCrackTipRedefinition().setElementToRedefine(elm);
        getCrackTipRedefinition().init();
      }
    } 
  }
  
  @Override 
  public void compute() throws Exception{
    ListIterator<Element> itElm = this.getModel().getElementsList().listIterator();
    while (itElm.hasNext()) {
      Element elm = itElm.next();
      if(elm.isSplit() && !elm.isRedefined()) {
        getSplitRedefinition().setElementToRedefine(elm);
        getSplitRedefinition().init();
      }
      if(elm.isCrackTipInside() && !elm.isRedefined()) {
        getCrackTipRedefinition().setElementToRedefine(elm);
        getCrackTipRedefinition().init();
      }
    } 
  }
  
  /** Returns the numerical integration redefinition for a split element
   * @return Numerical integration redefinition
   */
  public NumericalIntegrationRedefinition getSplitRedefinition() {
    return splitRedefinition;
  }

  /** Sets the numerical integration redefinition for a split element
   * @param splitRedefinition
   */
  public void setSplitRedefinition(NumericalIntegrationRedefinition splitRedefinition) {
    this.splitRedefinition = splitRedefinition;
  }

  /** Returns the numerical integration redefinition for a element with a crack tip
   * @return Numerical integration redefinition
   */
  public NumericalIntegrationRedefinition getCrackTipRedefinition() {
    return crackTipRedefinition;
  }

  /** Sets the numerical integration redefinition for a element with a crack tip
   * @param crackTipRedefinition
   */
  public void setCrackTipRedefinition(NumericalIntegrationRedefinition crackTipRedefinition) {
    this.crackTipRedefinition = crackTipRedefinition;
  }
  
}
