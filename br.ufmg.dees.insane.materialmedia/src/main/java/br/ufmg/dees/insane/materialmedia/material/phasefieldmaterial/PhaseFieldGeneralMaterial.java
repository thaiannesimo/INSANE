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

  public EnergeticDegradationFunction getG();

  public void setG(EnergeticDegradationFunction g);

  public GeometricCrackFunction getAlpha();

  public void setAlpha(GeometricCrackFunction alpha);
  
}



