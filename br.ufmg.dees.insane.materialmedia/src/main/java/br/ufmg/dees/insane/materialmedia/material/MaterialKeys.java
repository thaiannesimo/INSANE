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

package br.ufmg.dees.insane.materialmedia.material;

/**
 * An Interface containing all keys used in Materials Map and persistence tags.
 * @author Samuel Silva Penna
 * @since 06/09/2012
 */
public interface MaterialKeys {

  /* The keys for the map */
  // ********************************************************
  /*
   * General Properties
   */
  // ********************************************************

  /** The modulus of elasticity of this Material. */
  public static final String ELASTICITY = "ELASTICITY";

  /** The modulus of elasticity11 of this Material. */
  public static final String ELASTICITY11 = "ELASTICITY11";

  /** The modulus of elasticity2 of this Material. */
  public static final String ELASTICITY22 = "ELASTICITY22";

  /** The modulus of elasticity33 of this Material. */
  public static final String ELASTICITY33 = "ELASTICITY33";

  /** The coefficient of Poisson of this Material. */
  public static final String POISSON = "POISSON";

  /** The modulus of Poisson12 of this Material. */
  public static final String POISSON12 = "POISSON12";

  /** The modulus of Poisson13 of this Material. */
  public static final String POISSON13 = "POISSON13";

  /** The modulus of Poisson21 of this Material. */
  public static final String POISSON21 = "POISSON21";

  /** The modulus of Poisson23 of this Material. */
  public static final String POISSON23 = "POISSON23";

  /** The modulus of Poisson31 of this Material. */
  public static final String POISSON31 = "POISSON31";

  /** The modulus of Poisson32 of this Material. */
  public static final String POISSON32 = "POISSON32";

  /** The coefficient of thermal expansion of this Material. */
  public static final String THERMAL_COEFF = "THERMAL_COEFF";

  /** The shear correction coefficient of this Material. */
  public static final String SHEAR_FACTOR = "SHEAR_FACTOR";

  /** The shear modulus of this Material. */
  public static final String SHEAR_MODULUS = "SHEAR_MODULUS";

  /** The shear modulus G_12 of this Material. */
  public static final String SHEAR_MODULUS12 = "SHEAR_MODULUS12";

  /** The shear modulus G_21 of this Material. */
  public static final String SHEAR_MODULUS21 = "SHEAR_MODULUS21";

  /** The shear modulus G_13 of this Material. */
  public static final String SHEAR_MODULUS13 = "SHEAR_MODULUS13";

  /** The shear modulus G_31 of this Material. */
  public static final String SHEAR_MODULUS31 = "SHEAR_MODULUS31";

  /** The shear modulus G_32 of this Material. */
  public static final String SHEAR_MODULUS32 = "SHEAR_MODULUS32";

  /** The shear modulus G_23 of this Material. */
  public static final String SHEAR_MODULUS23 = "SHEAR_MODULUS23";

  /** The density of this Material. */
  public static final String DENSITY = "DENSITY";

  /** The damping factor of this Material. */
  public static final String DAMPING_FACTOR = "DAMPING_FACTOR";

  /** The thermal conductivity of this Material. */
  public static final String CONDUCTIVITY = "CONDUCTIVITY";

  /** The specific heat of this Material. */
  public static final String SPECIFC_HEAT = "SPECIFC_HEAT";

  /** The emissivity of this Material. */
  public static final String EMISSIVITY = "EMISSIVITY";

  /** The yielding stress of this Material. */
  public static final String YIELDING = "YIELDING";

  // ********************************************************
  // Bidissipative Material
  /* The keys for the Map. */

  public static final String A_C = "A_C";
  public static final String A_T = "A_T";
  public static final String ALPHA = "alpha";

  public static final String B_C = "B_C";
  public static final String B_T = "B_T";
  public static final String BTH_T = "Bth_T";
  public static final String BTH_C = "Bth_C";

  public static final String C_T = "C_T";
  public static final String C_C = "C_C";

  public static final String D_T_0 = "Dt_0";
  public static final String D_C_0 = "Dc_0";

  public static final String F_T_0 = "F0t";
  public static final String F_C_0 = "F0c";
  public static final String F_T_E = "Ft_E";
  public static final String F_C_E = "Fc_E";

  public static final String KA_C = "Ka_C";
  public static final String KA_T = "Ka_T";

  // ********************************************************

  // Concrete
  /* The keys for the Map. */

  /** The Concrete Fck (MPa). */
  public static final String F_CK = "Fck";

  /** The Concrete Fc. */
  public static final String F_C = "Fc";

  /** The Concrete crushing limit. */
  public static final String E_C0 = "Ec0";

  /** The Concrete Fcm. */
  public static final String F_CM = "Fcm";

  /** The Concrete Ecm. */
  public static final String E_CM = "Ecm";

  /** The Concrete Dc1. */
  public static final String D_C1 = "Dc1";

  /** The Concrete Dcu. */
  public static final String D_CU = "Dcu";

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /**
   * The deformation relative to maximum compression stress of this Material.
   */
  public static final String EPSILON_C = "EpsilonC";

  /** The factor of retention of this Material . */
  public static final String BETA = "BETA";

  /** The tension resistance limit of this Material . */
  public static final String F_T = "Ft";

  /** The tension resistance limit of this Material . */
  public static final String F_T_R1 = "Ftr1";

  /** The tension resistance limit of this Material . */
  public static final String F_T_R3 = "Ftr3";

  /** The tension resistance limit of this Material . */
  public static final String L_C_S = "lcs";

  /** The fracture energy of this Material . */
  public static final String GF = "gf";

  /**
   * The modulus of elasticity of compression descending branch of this Material.
   */
  public static final String E_S = "Es";

  /** The Ec of this Material. */
  public static final String E_C = "ec";

  /** The Et of this Material. */
  public static final String E_T = "et";

  // ********************************************************
  // ConcreteCohesive Crack

  /**
   * The fracture energy parameter for this material.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";

  /**
   * The tensile strength for this material.
   */
  public static final String TENSILE_STRENGTH = "TENSILE_STRENGTH";

  /**
   * The initial crack shear stiffness for this material.
   */
  public static final String INITIAL_CRACK_SHEAR_STIFFNESS = "INITIAL_CRACK_SHEAR_STIFFNESS";

  // **************************************************************
  // DeVreeMaterial

  public static final String K_R = "Kr";

  // ****************************************************************
  // ElastoplasticMaterial

  /* The keys for the Map. */
  /** The isotropic hardening modulus of this Material. */
  public static final String HARDENING_MODULUS = "HARDENING_MODULUS";

  // *****************************************************************
  // ExponentialDamage

  /** The secante damage value. */
  public static final String W1 = "W1";

  /** The tangent damage value. */
  public static final String DW1 = "DW1";

  /** The damage value. */
  public static final String W2 = "W2";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0 = "KAPPA_0";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_T = "KAPPA_0_T";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_C = "KAPPA_0_C";

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_0_D = "KAPPA_0_D";

  public static final String ALPHA_T = "Aph_T";
  public static final String ALPHA_C = "Aph_C";
  public static final String ALPHA_D = "Aph_D";

  /** The tension stretch limit of this Material. */
  public static final String BETHA = "BETHA";

  /** The tension stretch limit of this Material. */
  public static final String BETHA_T = "BETHA_T";

  public static final String BETHA_C = "BETHA_C";

  public static final String BETHA_D = "BETHA_D";

  // *****************************************************************
  // ExponentialSoftening

  /** The tension resistance limit of this Material . */
  public static final String KAPPA_F = "KAPPA_F";

  // *****************************************************************
  // FractureMechanicsBasedMaterials

  /**
   * The initial modulus of elasticity of descending branch of this Material.
   */
  public static final String E2 = "E2";

  /** The characteristic length of this Material . */
  public static final String H = "h";

  /** The Carreira compression Coeficient . */
  public static final String KC = "KC";

  /** The Carreira tension Coeficient . */
  public static final String KT = "KT";

  /** The tension stretch limit of this Material. */
  public static final String SP1 = "sp1";

  /** The tension stretch limit of this Material. */
  public static final String SP2 = "sp2";

  // ********************************************************************
  // LemaitreMaterial

  public static final String CONSTANT_R = "r"; // This parameter belongs to the specific material.
  
  public static final String CONSTANT_S = "s"; // This parameter belongs to the specific material.

  // ********************************************************************
  // MicromorphicLinearElasticIsotropicMaterial
  
  /** The Lambda of this Material. */
  public static final String LAMBDA = "Lambda";
  
  /** The Mu of this Material. */
  public static final String MU = "Mu";
  
  /** The Kappa of this Material. */
  public static final String KAPPA = "Kappa";
  
  /** The Nu of this Material. */
  public static final String NU = "Nu";
  
  /** The Sigma of this Material. */
  public static final String SIGMA = "Sigma";
  
  /** The Tau of this Material. */
  public static final String TAU = "Tau";
  
  /** The Eta of this Material. */
  public static final String ETA = "Eta";
  
  /** The Tau_1 of this Material. */
  public static final String TAU_1 = "Tau_1";
  
  /** The Tau_2 of this Material. */
  public static final String TAU_2 = "Tau_2";
  
  /** The Tau_3 of this Material. */
  public static final String TAU_3 = "Tau_3";
  
  /** The Tau_4 of this Material. */
  public static final String TAU_4 = "Tau_4";
  
  /** The Tau_5 of this Material. */
  public static final String TAU_5 = "Tau_5";
  
  /** The Tau_6 of this Material. */
  public static final String TAU_6 = "Tau_6";
  
  /** The Tau_7 of this Material. */
  public static final String TAU_7 = "Tau_7";
  
  /** The Tau_8 of this Material. */
  public static final String TAU_8 = "Tau_8";
  
  /** The Tau_9 of this Material. */
  public static final String TAU_9 = "Tau_9";
  
  /** The Tau_10 of this Material. */
  public static final String TAU_10 = "Tau_10";
  
  /** The Tau_11 of this Material. */
  public static final String TAU_11 = "Tau_11";
  
  /** The characteristic length of this Material. */
  public static final String L_CH = "l_ch";
  
  // ********************************************************************
  // HomogenizedMicropolarMaterial
  
  public static final String C11 = "C11";
  public static final String C12 = "C12";
  public static final String C13 = "C13";
  public static final String C14 = "C14";
  public static final String C15 = "C15";
  public static final String C16 = "C16";
  
  public static final String C21 = "C21";
  public static final String C22 = "C22";
  public static final String C23 = "C23";
  public static final String C24 = "C24";
  public static final String C25 = "C25";
  public static final String C26 = "C26";  
  
  public static final String C31 = "C31";
  public static final String C32 = "C32";
  public static final String C33 = "C33";
  public static final String C34 = "C34";
  public static final String C35 = "C35";
  public static final String C36 = "C36";
  
  public static final String C41 = "C41";
  public static final String C42 = "C42";
  public static final String C43 = "C43";
  public static final String C44 = "C44";
  public static final String C45 = "C45";
  public static final String C46 = "C46";
  
  public static final String C51 = "C51";
  public static final String C52 = "C52";
  public static final String C53 = "C53";
  public static final String C54 = "C54";
  public static final String C55 = "C55";
  public static final String C56 = "C56";
  
  public static final String C61 = "C61";
  public static final String C62 = "C62";
  public static final String C63 = "C63";
  public static final String C64 = "C64";
  public static final String C65 = "C65";
  public static final String C66 = "C66";  
  
  
  
   
}