package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

public abstract class GeometricCrackFunction {

  /**
   * A label that identifies witch Geometric Crack Function is used.
   */
  protected String label;
  
  /**
   * Calculate function value.
   * @param fi A double that represents the phase-field value.
   * @return The energetic degradation function value.
   */
  public abstract double getFunctionValue(double fi);
  
  /**
   * Calculate first derivative function value.
   * @param fi A double that represents the phase-field value.
   * @return The first derivative of the energetic degradation function.
   */
  public abstract double getFirstDerivative(double fi);
  
  /**
   * Calculate second derivative function value.
   * @param fi A double that represents the phase-field value.
   * @return The second derivative of the energetic degradation function.
   */
  public abstract double getSecondDerivative(double fi);
  
  /**
   * This method is used to have the C0 value relative to used function.
   * @return C0 value.
   */
  public abstract double getC0();
  
  /**
   * This method is used to identify witch Geometric Crack Function is used.
   * @return A label that identifies the function.
   */
  public String getLabel() {
    return this.label;
  }
}
