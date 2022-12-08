package br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial;

import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;

public interface PhaseFieldGeneralMaterial {
  
  /**
   * The length scale parameter.
   */
  public static final String LENGTH_SCALE = "LENGTH_SCALE";
  
  /**
   * The energy fracture.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";
    
  /**
   * Contribution weight to crack growth from elastic strain energy
   */
  public static final String BETHA_E = "BETHA_E";

  /**
   * Contribution weight to crack growth from plastic work
   */
  public static final String BETHA_P = "BETHA_P";

  /**
   * Plastic work threshold
   */
  public static final String W_0 = "W_0";
  
  public EnergeticDegradationFunction getG();

  public void setG(EnergeticDegradationFunction g);

  public GeometricCrackFunction getAlpha();

  public void setAlpha(GeometricCrackFunction alpha);
  
}



