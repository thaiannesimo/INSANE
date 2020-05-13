package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/**
 * An abstract class that represents the Energetic Degradation Function of phase-field theory.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public abstract class EnergeticDegradationFunction {
  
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
   * Creates a new Energetic Degradation Function.
   * @param description The description of the function to create.
   * @return EnergeticDegradationFunction object
   */
  public static EnergeticDegradationFunction createInstance(String description) {
    EnergeticDegradationFunction g = null;
    if (description.equals(BourdinQuadraticEnergeticFunction.DESCRIPTION)) {
      g = new BourdinQuadraticEnergeticFunction();
    }
    if (description.equals(KarmaCubicEnergeticFunction.DESCRIPTION)) {
      g = new KarmaCubicEnergeticFunction();
    }
    if (description.equals(KuhnQuarticEnergeticFunction.DESCRIPTION)) {
      g = new KuhnQuarticEnergeticFunction();
    }
    return g;
  }
  
  /**
   * Returns the description of the instance of EnergeticDegradationFunction.
   * @param g The instance of the EnergeticDegradationFunction whose the description is required.
   * @return The description of the EnergeticDegradationFunction.
   */
  public static String getDescription(EnergeticDegradationFunction g) {
    String description = null;
    if (g instanceof BourdinQuadraticEnergeticFunction) {
      description = BourdinQuadraticEnergeticFunction.DESCRIPTION;
    }
    if (g instanceof KarmaCubicEnergeticFunction) {
      description = KarmaCubicEnergeticFunction.DESCRIPTION;
    }
    if (g instanceof KuhnQuarticEnergeticFunction) {
      description = KuhnQuarticEnergeticFunction.DESCRIPTION;
    }
    return description;
  }

}
