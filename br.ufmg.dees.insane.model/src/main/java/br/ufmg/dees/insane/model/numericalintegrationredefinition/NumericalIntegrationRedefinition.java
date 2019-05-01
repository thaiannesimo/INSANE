package br.ufmg.dees.insane.model.numericalintegrationredefinition;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;

/**
 * A class generalizing a numerical integration strategy for degenerations
 * redefinition.
 * 
 * @author Bruna Caroline
 * @since April (04/04/2019)
 */
public abstract class NumericalIntegrationRedefinition {

  private Model model;

  /** Element to have its numerical integration modified. */
  private Element element;
  
  /** Number of integration points used in subdivided elements. */
  private int[] ipnumber;
  
  /**
   * The constructor of this class.
   */
  public NumericalIntegrationRedefinition() {
    
  }

  /**
   * Initialize.
   */
  public abstract void setup();

  /** Returns element to redefine.
   * @return element to redefine
   */
  public Element getElementToRedefine() {
    return element;
  }

  /** Sets an element to redefine.
   * @param element
   */
  public void setElementToRedefine(Element element) {
    this.element = element;
  }

  /** Returns the model.
   * @return model
   */
  public Model getModel() {
    return model;
  }

  /** Sets the model.
   * @param model
   */
  public void setModel(Model model) {
    this.model = model;
  }

  /** Returns the number of integration points used in a subdivision of elements strategy.
   * @return number of integration points
   */
  public int[] getIPNumber() {
    return ipnumber;
  }

  /** Sets the number of integration points used in a subdivision of elements strategy.
   * @param ipnumber
   */
  public void setIPNumber(int[] ipnumber) {
    this.ipnumber = ipnumber;
  }
  

}
