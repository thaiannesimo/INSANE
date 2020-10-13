package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

/** This interface represents a function that degrades the plastic work in models with phase-field.
 * @author Livia Ramos
 * @since 08/03/2020
 */
public interface PlasticEnergeticDegradationFunction {

  public EnergeticDegradationFunction getGp();

  public void setGp(EnergeticDegradationFunction gp);  
  
}
