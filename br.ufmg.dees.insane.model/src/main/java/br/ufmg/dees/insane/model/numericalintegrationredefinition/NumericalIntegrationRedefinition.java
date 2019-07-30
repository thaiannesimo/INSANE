package br.ufmg.dees.insane.model.numericalintegrationredefinition;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;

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
  
  /** Enrichment associated with this element. */
  private EnrichmentType enrich;
  
  /**
   * The constructor of this class.
   */
  public NumericalIntegrationRedefinition() {
    
  }

  /** Creates an instance of Numerical Integration Redefinition according to its label
   * @param redefinitionType the string label of the numerical integration redefinition to be created
   * @return An instance of Numerical Integration Redefinition
   */
  public static NumericalIntegrationRedefinition createInstance(String redefinitionType) {
    NumericalIntegrationRedefinition numIntRedefinition = null;
    
    //Split strategies
    if(redefinitionType.equals(SubdivisionOfElements.class.getSimpleName())) {
      numIntRedefinition = new SubdivisionOfElements();
    }
    
    //Crack tip strategies
    if(redefinitionType.equals(MappingAndSubdivisionOfElements.class.getSimpleName())) {
      numIntRedefinition = new MappingAndSubdivisionOfElements();
    }
    
    return numIntRedefinition;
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
  
  /** Sets the enrichment associated with the element to be redefined.
   * @param enrich
   */
  public void setEnrichmentAssociated(EnrichmentType enrich) {
    this.enrich = enrich;
  }
  
  /** Returns the enrichment associated with the element to be redefined.
   * @return enrichment
   */
  public EnrichmentType getEnrichmentAssociated() {
    return enrich;
  }

}
