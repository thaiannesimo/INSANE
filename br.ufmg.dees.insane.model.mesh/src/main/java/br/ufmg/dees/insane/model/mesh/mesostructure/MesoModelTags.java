/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.mesh.mesostructure;

/**
 * Class of constants/tags used in mesostructuremodel package.
 * 
 * @author Humberto Monteiro, adapted by Pamela Nogueira
 *
 */
public interface MesoModelTags {
   
  // RandomParticleDistributionModel
  
  // Input tags of Persistence 
  public static final String RANDOM_PARTICLE_DIST_MODEL = "RandomParticleDistributionModel";
      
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
  
  public static final String PRESCRIBED_MESO_REGION = "PrescribedMesoRegion";
  
  // Particle types
  public static final String SPHERICAL = "SphericalParticle";
  
  public static final String IRREGULAR = "IrregularParticle";
  
  // Distribution types (grading curve type)
  public static final String CONTINUOUS = "Continuous";
  
  public static final String PRESCRIBED = "Prescribed";
  
  // Mapping types 
  public static final String TRANSFINITE = "Transfinite";
  
  public static final String RANDOM = "Random";
   
  // Numerical treatment types
  public static final String CONFORM_MESH = "1";
  
  public static final String NON_CONFORM_MESH_SINGLEPHASE = "2";
  
  public static final String NON_CONFOM_MESH_MULTIPHASE = "3";
  
  public static final String LATTICE = "4";
  
  public static final String LEVEL_SET = "5";
  
  // RandomDegenerationModel
  
  // Input tags of persistence
  public static final String RANDOM_DEGENERATION_MODEL = "RandomDegenerationModel";
  
  public static final String RANDOM_DEGENERATION_PARAMETERS = "RandomDegenerationParameters";
  
  public static final String MIXTURE_PROPORTIONS = "MixtureProportions";  
  
  public static final String BASIC_CELL_SIZE = "BasicCellSize";
  
  public static final String IS_WITH_MATERIAL_COMBINATION = "IsWithMaterialCombination";
  
  // Degeneration types
  public static final String MATRIX = "Matrix";
  
  public static final String AGGREGATE = "Aggregate";
  
  public static final String INTERFACE = "Interface";
  
  public static final String IS_PARTICLE = "Particle";
  

}
