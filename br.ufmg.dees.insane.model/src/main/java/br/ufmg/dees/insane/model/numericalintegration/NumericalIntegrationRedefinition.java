package br.ufmg.dees.insane.model.numericalintegration;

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

  /**
   * Identification if the element has its numerical integration already
   * modified.
   */
  public boolean isRedefined = false;

  /**
   * The constructor of this class.
   */
  public NumericalIntegrationRedefinition() {

  }

  /**
   * Initialize.
   */
  public abstract void init();

  public Element getElementToRedefine() {
    return element;
  }

  public void setElementToRedefine(Element element) {
    this.element = element;
  }

  public Model getModel() {
    return model;
  }

  public void setModel(Model model) {
    this.model = model;
  }

}
