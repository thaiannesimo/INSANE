package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * An abstract class that represents the Geometric Crack Function of phase-field theory.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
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
   * Creates a new Energetic Degradation Function.
   * @param description The description of the function to create.
   * @return EnergeticDegradationFunction object
   */
  public static GeometricCrackFunction createInstance(String description) {
    GeometricCrackFunction alpha = null;
    if (description.equals(AlessiQuadraticCrackFunction.DESCRIPTION)) {
      alpha = new AlessiQuadraticCrackFunction();
    }
    if (description.equals(BourdinQuadraticCrackFunction.DESCRIPTION)) {
      alpha = new BourdinQuadraticCrackFunction();
    }
    if (description.equals(KarmaQuarticCrackFunction.DESCRIPTION)) {
      alpha = new KarmaQuarticCrackFunction();
    }
    if (description.equals(PhamLinearCrackFunction.DESCRIPTION)) {
      alpha = new PhamLinearCrackFunction();
    }
    return alpha;
  }

  /**
   * Returns the description of the instance of GeometricCrackFunction.
   * @param alpha The instance of the GeometricCrackFunction whose the description is required.
   * @return The description of the GeometricCrackFunction.
   */
  public static String getDescription(GeometricCrackFunction alpha) {
    String description = null;
    if (alpha instanceof AlessiQuadraticCrackFunction) {
      description = AlessiQuadraticCrackFunction.DESCRIPTION;
    }
    if (alpha instanceof BourdinQuadraticCrackFunction) {
      description = BourdinQuadraticCrackFunction.DESCRIPTION;
    }
    if (alpha instanceof KarmaQuarticCrackFunction) {
      description = KarmaQuarticCrackFunction.DESCRIPTION;
    }
    if (alpha instanceof PhamLinearCrackFunction) {
      description = PhamLinearCrackFunction.DESCRIPTION;
    }
    return description;
  }
  
}
