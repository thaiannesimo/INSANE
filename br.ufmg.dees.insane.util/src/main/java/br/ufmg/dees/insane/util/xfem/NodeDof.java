package br.ufmg.dees.insane.util.xfem;

import java.io.Serializable;

/**
 * This class represents a FEM node DOF (Degree Of Freedom).
 * @author Roque Pitangueira & Kelson Wolff
 * @since August 2017
 *
 */
public class NodeDof implements Serializable {
  
  private static final long serialVersionUID = 1L;
  
  private String label;
  
  private double value;
  
  private String enrichmentType;
  
  private String enrichmentTypePurpose;
  
  private boolean isEnriched;

  /**
   * The default constructor of this class.
   */
  public NodeDof() {
    
  }
  
  /**
   * The constructor with parameters.
   * @param label The label of this NodeDof
   * @param value The value of this NodeDof
   * @param enrichmentType If this NodeDof is enriched, the enrichment type of this NodeDof
   * @param isEnriched The boolean that indicates if this NodeDof is enriched
   */
  public NodeDof(String label, double value, String enrichmentType, boolean isEnriched) {
    this.label = label;
    this.value = value;
    this.enrichmentType = enrichmentType;
    this.isEnriched = isEnriched;
  }

  /**
   * Returns the label of this NodeDof.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this NodeDof.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the value of this NodeDof.
   * @return the value
   */
  public double getValue() {
    return value;
  }

  /**
   * Sets the value of this NodeDof.
   * @param value the value to set
   */
  public void setValue(double value) {
    this.value = value;
  }

  /**.Returns the EnrichmentType of this NodeDof.
   * @return the enrichmentType
   */
  public String getEnrichmentType() {
    return enrichmentType;
  }
  
  /**
   * Sets the EnrichmentType of this NodeDof.
   * @param enrichmentType the enrichmentType to set
   */
  public void setEnrichmentType(String enrichmentType) {
    this.enrichmentType = enrichmentType;
  }
  
  /**.Returns the EnrichmentType purpose of this NodeDof.
   * @return the enrichmentType purpose
   */
  public String getEnrichmentTypePurpose() {
    return enrichmentTypePurpose;
  }

  /**
   * Sets the EnrichmentType purpose of this NodeDof.
   * @param enrichmentType the enrichmentType purpose to set
   */
  public void setEnrichmentTypePurpose(String enrichmentType) {
    this.enrichmentTypePurpose = enrichmentType;
  }
  
  /**
   * Returns true if this NodeDof is enriched and false if it isn't.
   * @return the isEnriched
   */
  public boolean isEnriched() {
    return isEnriched;
  }

  /**
   * Sets the boolean that indicates if this NodeDof is enriched.
   * @param isEnriched the isEnriched to set
   */
  public void setEnriched(boolean isEnriched) {
    this.isEnriched = isEnriched;
  }

}
