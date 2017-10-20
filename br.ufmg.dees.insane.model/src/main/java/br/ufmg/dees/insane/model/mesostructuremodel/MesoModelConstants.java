package br.ufmg.dees.insane.model.mesostructuremodel;

/**
 * Class of constants used in MesostructureModel.
 * 
 * @author Humberto Monteiro
 *
 */
public final class MesoModelConstants {
    
  // Input tags of Persistence
  public static final String PARTICLE_PARAMETERS = "ParticleParameters";
  
  public static final String NUMERICAL_MODEL = "NumericalModel";
  
  public static final String NUMERICAL_TREAT_TYPE = "NumericalTreatType";
  
  public static final String DISTRIBUTION_TYPE = "DistributionType";
  
  public static final String PARTICLE_FRACTION = "ParticleFraction";
  
  public static final String DISTRIBUTION_FACTOR = "DistributionFactor";
  
  public static final String PARTICLE_TYPE = "ParticleType";
  
  public static final String MATERIAL_LABELS = "MaterialLabelsList";
  
  public static final String DEGENERATION_LABELS = "DegenerationLabelsList";
  
  public static final String IRREGULAR_PARAMETERS = "IrregularityParameters";
  
  public static final String MAX_SIEVE_SIZE = "MaxSieveSize";
  
  public static final String MIN_SIEVE_SIZE = "MinSieveSize";
  
  public static final String FULLER_CURVE_EXP = "FullerCurveExp";
  
  public static final String PRESCRIBED_SIEZES = "Sizes";
  
  public static final String PRESCRIBED_PERCENTAGES = "Percentage";
  
  // Particle types
  public static final String SPHERICAL = "SphericalParticle";
  
  public static final String IRREGULAR = "IrregularParticle";
  
  // Distribution types (grading curve type)
  public static final String CONTINUOUS = "Continuous";
  
  public static final String PRESCRIBED = "Prescribed";
   
  // Numerical treatment types
  public static final String CONFORM_MESH = "1";
  
  public static final String NON_CONFORM_MESH_PIXEL = "2";
  
  public static final String NON_CONFOM_MESH_MULTIPHASE = "3";
  
  public static final String LATTICE = "4";

}
