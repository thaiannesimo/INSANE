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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.util.documentation.Documentable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Material.
 * 
 * @author Marcos Fonseca, Jamile Fuina, Flavio Fonseca, Samuel Silva Penna
 * @since 04/05/2005, last modified 27/11/2015
 * 
 */
public abstract class Material implements Serializable, Documentable {

  private static final long serialVersionUID = 1L;

  /** The label of this Material. */
  private String label;

  /** The values of this Material. */
  private HashMap<String, Double> materialValues;

  /* The keys for the map */

  /** The modulus of elasticity11 of this Material. */
  public static final String ELASTICITY = "ELASTICITY";

  /** The modulus of elasticity11 of this Material. */
  public static final String E0 = "E0";

  /** The modulus of elasticity2 of this Material. */
  public static final String ELASTICITY22 = "ELASTICITY22";

  /** The modulus of elasticity33 of this Material. */
  public static final String ELASTICITY33 = "ELASTICITY33";

  /** The modulus of Poisson of this Material. */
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

  /** The shear modulus G_13 of this Material. */
  public static final String SHEAR_MODULUS13 = "SHEAR_MODULUS13";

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

  /**
   * Returns a matrix with the tangent material properties at zero internal
   * variable.
   * 
   * @return a matrix with the tangent material properties at zero internal
   *         variable.
   */
  public IMatrix getPt() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns a matrix with the tangent material properties at the informed
   * internal variable e.
   * 
   * @param e a matrix representing the material point internal variable.
   * @return a matrix with the tangent material properties at the informed
   *         internal variable e.
   */
  public IMatrix getPt(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns a matrix with the secant material properties at the informed
   * internal variable e.
   * 
   * @param e a matrix representing the material point internal variable.
   * @return a matrix with the secant material properties at the informed
   *         internal variable e.
   */
  public IMatrix getPs(IMatrix e) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns an instance of Constitutive Model corresponding to this material.
   * 
   * @return An instance of Constitutive Model corresponding to this material.
   */
  public abstract ArrayList<ConstitutiveModel> getConstitutiveModels();

  /**
   * Returns the material value.
   * 
   * @param key The key of the material value.
   * @return The material value.
   */
  public Double getMaterialValues(String key) {
    return materialValues.get(key);
  }

  /**
   * Returns true if the material has the material values for the key.
   * 
   * @param key The key of the material values.
   * @return True if the material has the material values for the key.
   */
  public boolean materialValuesContainsKey(String key) {
    return materialValues.containsKey(key);
  }

  /**
   * Sets a material value at a key of material Values.
   * 
   * @param key The key to set the material values.
   * @param d The values to set.
   */
  public void setMaterialValues(String key, double d) {
    Double od = new Double(d);
    materialValues.put(key, od);
  }

  /**
   * Returns the label of this Material.
   * 
   * @return a The label of this Material.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this Material.
   * 
   * @param m The label of this Material.
   */
  public void setLabel(String m) {
    this.label = m;
  }

  /**
   * Returns the material values.
   * 
   * @return The material values.
   */
  public HashMap<String, Double> getMaterialValues() {
    return materialValues;
  }

  /**
   * Returns the material values applicable to a given analysis model.
   * 
   * @param am The analysis model.
   * 
   * @return The material values.
   */
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    return materialValues;
  }

  /**
   * Returns a matrix with the secant material properties at zero internal
   * variable.
   * 
   * @return a matrix with the secant material properties at zero internal
   *         variable.
   */
  public IMatrix getPs() {
    return this.getPt();
  }

  /**
   * Returns the shear modulus of this Material.
   * 
   * @return The shear modulus.
   */
  public double getShearModulus() {
    double shearModulus;
    try {
      shearModulus = this.getMaterialValues(Material.ELASTICITY).doubleValue()
          / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue()));
    } catch (NullPointerException e) {
      shearModulus = this.getMaterialValues(Material.E0).doubleValue()
          / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue()));
    }
    return shearModulus;
  }

  /**
   * Checks if an given analysisModel is combinable with this material.
   * 
   * @param constModel The Constitutive model to be checked.
   * @param am am.
   * @return Returns true if the analysis model is combinable with this
   *         material.
   */
  public abstract boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am);

  /**
   * Generates a list of the materials that combine with a given analysis model.
   * 
   * @param constModel The given Constitutive model
   * @param am am.
   * @return An array with the materials that combine with the given analysis
   *         model
   */
  public static ArrayList<Material> getCombinables(ConstitutiveModel constModel, AnalysisModel am) {
    ArrayList<Material> materialList = new ArrayList<Material>();
    ArrayList<Material> all = Material.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Material m = all.get(i);
      if (m.isCombinable(constModel, am)) {
        materialList.add(m);
      }
    }
    return materialList;
  }

  /**
   * Returns a list with all instanciable materials.
   * 
   * @return A list with all instanciable materials.
   */
  public static ArrayList<Material> getInstanciables() {
    ArrayList<Material> imats = new ArrayList<Material>();
    imats.add(new BilinearPlasticIsotropic());
    imats.add(new ConcreteCarreira());
    imats.add(new ConcreteEC2());
    imats.add(new ConcreteIzzudin2002());
    imats.add(new ConcreteNB1());
    imats.add(new ConcreteSun1993());
    imats.add(new Leukart());
    imats.add(new LeukartRammMaterial());
    imats.add(new LinearElasticIsotropic(2.0e8, 7.7e7, 0.3, 1.0, 1.2e-5, 7850.0)); // Parametros
                                                                                   // default
                                                                                   // do
                                                                                   // aco:
                                                                                   // E
                                                                                   // =
                                                                                   // 2.0e8
                                                                                   // kN/m�;
                                                                                   // G
                                                                                   // =
                                                                                   // 7.7e7
                                                                                   // kN/m�;
                                                                                   // ni
                                                                                   // =
                                                                                   // 0.3;
                                                                                   // shearFactor
                                                                                   // =
                                                                                   // 1.0;
                                                                                   // coef.
                                                                                   // de
                                                                                   // dilatacao
                                                                                   // termica
                                                                                   // =
                                                                                   // 1.2e-5
                                                                                   // 1/C�;
                                                                                   // densidade
                                                                                   // especifica
                                                                                   // =
                                                                                   // 7850.0
                                                                                   // kg/m�
    imats.add(new LinearElasticOrthotropic(2.0e8, 2.0e8, 2.0e8, 0.3, 0.3, 0.3, 7.7e7, 7.7e7, 7.7e7)); // double
                                                                                                      // e1,
                                                                                                      // double
                                                                                                      // e2,
                                                                                                      // double
                                                                                                      // e3,
                                                                                                      // double
                                                                                                      // nu12,
                                                                                                      // double
                                                                                                      // nu13,
                                                                                                      // double
                                                                                                      // nu23,
                                                                                                      // double
                                                                                                      // g12,
                                                                                                      // double
                                                                                                      // g13,
                                                                                                      // double
                                                                                                      // g23
    imats.add(new LinearPlasticIsotropic());
    imats.add(new Ozbolt());
    imats.add(new PolarLinearElasticIsotropic());
    imats.add(new FMBMBilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.05, 0.00002, 0.05)); // double
                                                                                       // e0,
                                                                                       // double
                                                                                       // ni,
                                                                                       // double
                                                                                       // e2,
                                                                                       // double
                                                                                       // fc,
                                                                                       // double
                                                                                       // ft,
                                                                                       // double
                                                                                       // lc,
                                                                                       // double
                                                                                       // gf,
                                                                                       // double
                                                                                       // bth
    imats.add(new FMBMBilinearCarreira(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.00028, 0.05)); // double
                                                                                         // e0,
                                                                                         // double
                                                                                         // ni,
                                                                                         // double
                                                                                         // e2,
                                                                                         // double
                                                                                         // fc,
                                                                                         // double
                                                                                         // ft,
                                                                                         // double
                                                                                         // et,
                                                                                         // double
                                                                                         // bth
    imats.add(new FMBMBilinearIngraffea(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.05, 0.00002, 0.05)); // double
                                                                                                // e0,
                                                                                                // double
                                                                                                // ni,
                                                                                                // double
                                                                                                // e2,
                                                                                                // double
                                                                                                // fc,
                                                                                                // double
                                                                                                // ft,
                                                                                                // double
                                                                                                // h,
                                                                                                // double
                                                                                                // gf,
                                                                                                // double
                                                                                                // bth
    imats.add(new FMBMCarreira(20000.0, 0.2, 20.0, 0.002, 2.0, 0.00028, 0.05)); // double
                                                                                // e0,
                                                                                // double
                                                                                // ni,
                                                                                // double
                                                                                // fc,
                                                                                // double
                                                                                // ec,
                                                                                // double
                                                                                // ft,
                                                                                // double
                                                                                // et,
                                                                                // double
                                                                                // bth
    imats.add(new FMBMCarreiraBilinear(20000.0, 2000.0, 20.0, 0.002, 2.0, 0.2, 0.05, 0.00002, 0.05)); // double
                                                                                                      // e0,
                                                                                                      // double
                                                                                                      // e2,
                                                                                                      // double
                                                                                                      // fc,
                                                                                                      // double
                                                                                                      // ec,
                                                                                                      // double
                                                                                                      // ft,
                                                                                                      // double
                                                                                                      // ni,
                                                                                                      // double
                                                                                                      // lc,
                                                                                                      // double
                                                                                                      // gf,
                                                                                                      // double
                                                                                                      // bth
    imats.add(new FMBMCarreiraIngraffea(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05)); // double
                                                                                               // e0,
                                                                                               // double
                                                                                               // ni,
                                                                                               // double
                                                                                               // lc,
                                                                                               // double
                                                                                               // gf,
                                                                                               // double
                                                                                               // fc,
                                                                                               // double
                                                                                               // ft,
                                                                                               // double
                                                                                               // ec,
                                                                                               // double
                                                                                               // bth
    imats.add(new FMBMShearMaterial(20000.0, 0.2, 8333.33, 1.0, 0.00002, 0.05, 0.05, 20.0, 2.0)); // double
                                                                                                  // e0,
                                                                                                  // double
                                                                                                  // ni,
                                                                                                  // double
                                                                                                  // d0II,
                                                                                                  // double
                                                                                                  // tu,
                                                                                                  // double
                                                                                                  // gfs,
                                                                                                  // double
                                                                                                  // lc,
                                                                                                  // double
                                                                                                  // bth,
                                                                                                  // double
                                                                                                  // fc,
                                                                                                  // double
                                                                                                  // ft
    imats.add(new FMBMStandardTrilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.5, 2.0, 0.05, 0.00002, 0.05)); // double
                                                                                                          // e0,
                                                                                                          // double
                                                                                                          // ni,
                                                                                                          // double
                                                                                                          // e2,
                                                                                                          // double
                                                                                                          // fc,
                                                                                                          // double
                                                                                                          // ft,
                                                                                                          // double
                                                                                                          // alpha,
                                                                                                          // double
                                                                                                          // sp1,
                                                                                                          // double
                                                                                                          // lc,
                                                                                                          // double
                                                                                                          // gf,
                                                                                                          // double
                                                                                                          // bth
    imats.add(new FMBMTrilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 1.0, 0.001, 3.57, 0.05)); // double
                                                                                           // e0,
                                                                                           // double
                                                                                           // ni,
                                                                                           // double
                                                                                           // e2,
                                                                                           // double
                                                                                           // fc,
                                                                                           // double
                                                                                           // ft,
                                                                                           // double
                                                                                           // ftr1,
                                                                                           // double
                                                                                           // ftr3,
                                                                                           // double
                                                                                           // lcs,
                                                                                           // double
                                                                                           // bth
    imats.add(new MazarsDamage(28000.0, 0.2, 0.995, 0.655, 8000.0, 1050.0, 0.00007)); // double
                                                                                      // e0,
                                                                                      // double
                                                                                      // ni,
                                                                                      // double
                                                                                      // aT,
                                                                                      // double
                                                                                      // aC,
                                                                                      // double
                                                                                      // bT,
                                                                                      // double
                                                                                      // bC,
                                                                                      // double
                                                                                      // ko
    imats.add(new MazarsMicropolarDamage());
    imats.add(new MazarsMicropolarMaterial());
    imats.add(new DeBorstMaterial(20000.0, 0.2, 0.05)); // double e0, double ni,
                                                        // double bth
    imats.add(new OrthotropicDamageMicropolarMaterial());
    imats.add(new DeVreeMaterial(20000.0, 0.2, 10.0)); // double e0, double ni,
                                                       // double kr
    imats.add(new LemaitreChabocheMaterial(20000.0, 0.2)); // double e0, double
                                                           // ni
    imats.add(new LemaitreChabocheMicropolarMaterial());
    imats.add(new MazarsLemaitreMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new MazarsLemaitreMicropolarMaterial());
    imats.add(new GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial());
    imats.add(new SimoJuMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new SimoJuMicropolarMaterial());
    imats.add(new IFIMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new JuMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new JuMicropolarMaterial());
    imats.add(new MazarsMaterial(20000.0, 0.2, 0.00007)); // double e0, double
                                                          // ni, double ko
    imats.add(new LemaitreMaterial(20000.0, -2000.0, 0.2, 2.0, 0.00000025, 1.0)); // double
                                                                                  // elast,
                                                                                  // double
                                                                                  // hardening,
                                                                                  // double
                                                                                  // ni,
                                                                                  // double
                                                                                  // fy,
                                                                                  // double
                                                                                  // r,
                                                                                  // double
                                                                                  // s
    imats.add(new VonMises(20000.0, -2000.0, 0.2, 2.0)); // double elast, double
                                                         // hardening, double
                                                         // ni, double fy
    imats.add(new VonMises(20000.0, -2000.0, 200.0, 0.2, 2.0)); // double elast,
                                                                // double
                                                                // hardening,
                                                                // double
                                                                // kinematichardening,
                                                                // double ni,
                                                                // double fy
    imats.add(new DruckerPrager(20000.0, -2000.0, 0.2, 2.0, 0.54, 0.54, 1)); // double
                                                                             // elast,
                                                                             // double
                                                                             // hardening,
                                                                             // double
                                                                             // ni,
                                                                             // double
                                                                             // fy,
                                                                             // double
                                                                             // frictional,
                                                                             // double
                                                                             // dilatancy
    imats.add(new PolarVonMises(20000.0, -2000.0, 0.2, 2.0, 2000.0, 0.1, 1.25, 0.1)); // double
                                                                                      // elast,
                                                                                      // double
                                                                                      // hardening,
                                                                                      // double
                                                                                      // ni,
                                                                                      // double
                                                                                      // fy,
                                                                                      // double
                                                                                      // alpha,
                                                                                      // double
                                                                                      // eta,
                                                                                      // double
                                                                                      // lf,
                                                                                      // double
                                                                                      // lt
    imats.add(new ThermoForceMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new PseudoRankineDamage(20000.0, 0.2, 2.0, 0.05, 5.0, 0.00002)); // double
                                                                               // e0,
                                                                               // double
                                                                               // ni,
                                                                               // double
                                                                               // ft,
                                                                               // double
                                                                               // bth,
                                                                               // double
                                                                               // b,
                                                                               // double
                                                                               // gf
    imats.add(new BidissipativeMaterial(20000.0, 0.2, 3.6, 2.0, 0.1, 5.0, 0.75, 36.0, 20.0, 0.3, // double
                                                                                                 // e0,
                                                                                                 // double
                                                                                                 // ni,
                                                                                                 // double
                                                                                                 // ft0,
                                                                                                 // double
                                                                                                 // fte,
                                                                                                 // double
                                                                                                 // dt0,
                                                                                                 // double
                                                                                                 // ct,
                                                                                                 // double
                                                                                                 // btht,
                                                                                                 // double
                                                                                                 // fc0,
                                                                                                 // double
                                                                                                 // fce,
                                                                                                 // double
                                                                                                 // dc0,
                                                                                                 // double
                                                                                                 // cc,
                                                                                                 // double
                                                                                                 // bthc,
                                                                                                 // double
                                                                                                 // a1,
                                                                                                 // double
                                                                                                 // p1,
                                                                                                 // double
                                                                                                 // a,
                                                                                                 // double
                                                                                                 // p,
                                                                                                 // double
                                                                                                 // b,
                                                                                                 // double
                                                                                                 // q,
                                                                                                 // double
                                                                                                 // a2,
                                                                                                 // double
                                                                                                 // p2,
                                                                                                 // double
                                                                                                 // at,
                                                                                                 // double
                                                                                                 // bt,
                                                                                                 // double
                                                                                                 // ac,
                                                                                                 // double
                                                                                                 // bc,
                                                                                                 // double
                                                                                                 // kt,
                                                                                                 // double
                                                                                                 // kc,
                                                                                                 // double
                                                                                                 // alpha
        5.0, 0.75, 0.00007, 1.85, 0.0005, 0.75, 5.043, 2.0, 0.002, 2.25, 0.3333, 3.5, 0.0025, 3.0, 9.1, 370.0, 0.3));
    imats.add(new VolumetricMaterial(20000.0, 0.2)); // double e0, double ni
    imats.add(new VolumetricDeviatoricMaterial(20000.0, 0.2)); // double e0,
                                                               // double ni
    imats.add(new ConcreteCohesiveCrack(20000.0, 0.2, 0.00002, 2.0, 416.67)); // double
                                                                              // elast,
                                                                              // double
                                                                              // ni,
                                                                              // double
                                                                              // gf,
                                                                              // double
                                                                              // ft,
                                                                              // double
                                                                              // dint
    return imats;
  }

  /**
   * @param materialValues the materialValues to set
   */
  public void setMaterialValues(HashMap<String, Double> materialValues) {
    this.materialValues = materialValues;
  }

  /**
   * Returns a list with all documentable (that implements interface
   * Documentable) materials.
   * 
   * @return A list with all instanciable (that implements interface
   *         Documentable) materials.
   */
  public static ArrayList<Material> getDocumentables() {
    ArrayList<Material> dmats = new ArrayList<Material>();
    dmats.add(new FMBMCarreiraIngraffea());
    dmats.add(new LinearElasticIsotropic());
    return dmats;
  }

  @Override
  public HashMap<String, String> getDocument() {
    return null;
  }

  /**
   * Creates a instance of Material according with its label.
   * 
   * @param mat The string label of the material to be created
   * @return A instance of Material according with its label
   */
  public static Material createInstance(String mat) {
    Material material = null;
    if (ConcreteCohesiveCrack.class.getSimpleName().equals(mat)) {
      material = new ConcreteCohesiveCrack();
    }
    if (LinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new LinearElasticIsotropic();
    }
    if (PolarLinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new PolarLinearElasticIsotropic();
    }
    if (StretchPolarLinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new StretchPolarLinearElasticIsotropic();
    }
    if (LinearElasticOrthotropic.class.getSimpleName().equals(mat)) {
      material = new LinearElasticOrthotropic();
    }
    if (LinearPlasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new LinearPlasticIsotropic();
    }
    if (BilinearPlasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new BilinearPlasticIsotropic();
    }
    if (ConcreteNB1.class.getSimpleName().equals(mat)) {
      material = new ConcreteNB1();
    }
    if (ConcreteEC2.class.getSimpleName().equals(mat)) {
      material = new ConcreteEC2();
    }
    if (ConcreteCarreira.class.getSimpleName().equals(mat)) {
      material = new ConcreteCarreira();
    }
    if (ConcreteIzzudin2002.class.getSimpleName().equals(mat)) {
      material = new ConcreteIzzudin2002();
    }
    if (ConcreteSun1993.class.getSimpleName().equals(mat)) {
      material = new ConcreteSun1993();
    }
    if (VonMises.class.getSimpleName().equals(mat)) {
      material = new VonMises();
    }
    if (DruckerPrager.class.getSimpleName().equals(mat)) {
      material = new DruckerPrager();
    }
    if (Ottosen.class.getSimpleName().equals(mat)) {
      material = new Ottosen();
    }
    if (PolarVonMises.class.getSimpleName().equals(mat)) {
      material = new PolarVonMises();
    }
    if (Ozbolt.class.getSimpleName().equals(mat)) {
      material = new Ozbolt();
    }
    if (Leukart.class.getSimpleName().equals(mat)) {
      material = new Leukart();
    }
    if (LeukartRammMaterial.class.getSimpleName().equals(mat)) {
      material = new LeukartRammMaterial();
    }
    if (StretchPolarMicroplaneDamage.class.getSimpleName().equals(mat)) {
      material = new StretchPolarMicroplaneDamage();
    }
    if (PolarMicroplaneDamage.class.getSimpleName().equals(mat)) {
      material = new PolarMicroplaneDamage();
    }
    if (FMBMBilinear.class.getSimpleName().equals(mat)) {
      material = new FMBMBilinear();
    }
    if (FMBMCarreiraIngraffea.class.getSimpleName().equals(mat)) {
      material = new FMBMCarreiraIngraffea();
    }
    if (FMBMCarreira.class.getSimpleName().equals(mat)) {
      material = new FMBMCarreira();
    }
    if (FMBMCarreiraBilinear.class.getSimpleName().equals(mat)) {
      material = new FMBMCarreiraBilinear();
    }
    if (FMBMBilinearIngraffea.class.getSimpleName().equals(mat)) {
      material = new FMBMBilinearIngraffea();
    }
    if (FMBMBilinearCarreira.class.getSimpleName().equals(mat)) {
      material = new FMBMBilinearCarreira();
    }
    if (StretchPolarLinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new StretchPolarLinearElasticIsotropic();
    }
    if (FMBMTrilinear.class.getSimpleName().equals(mat)) {
      material = new FMBMTrilinear();
    }
    if (FMBMStandardTrilinear.class.getSimpleName().equals(mat)) {
      material = new FMBMStandardTrilinear();
    }
    if (FMBMShearMaterial.class.getSimpleName().equals(mat)) {
      material = new FMBMShearMaterial();
    }
    if (DamageableMaterial.class.getSimpleName().equals(mat)) {
      material = new DamageableMaterial();
    }
    if (ExponentialSoftening.class.getSimpleName().equals(mat)) {
      material = new ExponentialSoftening();
    }
    if (ThermoForceMaterial.class.getSimpleName().equals(mat)) {
      material = new ThermoForceMaterial();
    }
    if (PseudoRankineDamage.class.getSimpleName().equals(mat)) {
      material = new PseudoRankineDamage();
    }
    if (MazarsDamage.class.getSimpleName().equals(mat)) {
      material = new MazarsDamage();
    }
    if (MazarsModifiedDamage.class.getSimpleName().equals(mat)) {
      material = new MazarsModifiedDamage();
    }
    if (MazarsMicropolarDamage.class.getSimpleName().equals(mat)) {
      material = new MazarsMicropolarDamage();
    }
    if (DeBorstMaterial.class.getSimpleName().equals(mat)) {
      material = new DeBorstMaterial();
    }
    if (OrthotropicDamageMicropolarMaterial.class.getSimpleName().equals(mat)){
      material = new OrthotropicDamageMicropolarMaterial();
    }
    if (SimoJuMaterial.class.getSimpleName().equals(mat)) {
      material = new SimoJuMaterial();
    }
    if (SimoJuMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new SimoJuMicropolarMaterial();
    }
    if (LemaitreMaterial.class.getSimpleName().equals(mat)) {
      material = new LemaitreMaterial();
    }
    if (IFIMaterial.class.getSimpleName().equals(mat)) {
      material = new IFIMaterial();
    }
    if (JuMaterial.class.getSimpleName().equals(mat)) {
      material = new JuMaterial();
    }
    if (JuMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new JuMicropolarMaterial();
    }
    if (MazarsMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsMaterial();
    }
    if (MazarsMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsMicropolarMaterial();
    }
    if (MazarsLemaitreMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsLemaitreMaterial();
    }
    if (MazarsLemaitreMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsLemaitreMicropolarMaterial();
    }
    if (GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial.class.getSimpleName().equals(mat)) {
      material = new GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial();
    }
    if (DeVreeMaterial.class.getSimpleName().equals(mat)) {
      material = new DeVreeMaterial();
    }
    if (DeVreeMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new DeVreeMicropolarMaterial();
    }
    if (LemaitreChabocheMaterial.class.getSimpleName().equals(mat)) {
      material = new LemaitreChabocheMaterial();
    }
    if (LemaitreChabocheMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new LemaitreChabocheMicropolarMaterial();
    }
    if (BidissipativeMaterial.class.getSimpleName().equals(mat)) {
      material = new BidissipativeMaterial();
    }
    if (VolumetricDeviatoricMaterial.class.getSimpleName().equals(mat)) {
      material = new VolumetricDeviatoricMaterial();
    }
    if (VolumetricMaterial.class.getSimpleName().equals(mat)) {
      material = new VolumetricMaterial();
    }
    if (ThermalIsotropicMaterial.class.getSimpleName().equals(mat)) {
      material = new ThermalIsotropicMaterial();
    }
    if (BondMaterial.class.getSimpleName().equals(mat)) {
      material = new BondMaterial();
    }
    if (MomentCurvatureMaterial.class.getSimpleName().equals(mat)) {
      material = new MomentCurvatureMaterial();
    }
    return material;
  }

  /**
   * Get the name of instance of the material.
   * 
   * @param mat The material whose instance is required.
   * 
   * @return The name of instance of the material
   */
  public static String getNameOfInstance(Material mat) {
    if (mat instanceof ConcreteCohesiveCrack) {
      return ConcreteCohesiveCrack.class.getSimpleName();
    }
    if (mat instanceof LinearElasticIsotropic) {
      return LinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof PolarLinearElasticIsotropic) {
      return PolarLinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return StretchPolarLinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof LinearElasticOrthotropic) {
      return LinearElasticOrthotropic.class.getSimpleName();
    }
    if (mat instanceof LinearPlasticIsotropic) {
      return LinearPlasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof BilinearPlasticIsotropic) {
      return BilinearPlasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof ConcreteNB1) {
      return ConcreteNB1.class.getSimpleName();
    }
    if (mat instanceof ConcreteEC2) {
      return ConcreteEC2.class.getSimpleName();
    }
    if (mat instanceof ConcreteCarreira) {
      return ConcreteCarreira.class.getSimpleName();
    }
    if (mat instanceof ConcreteIzzudin2002) {
      return ConcreteIzzudin2002.class.getSimpleName();
    }
    if (mat instanceof ConcreteSun1993) {
      return ConcreteSun1993.class.getSimpleName();
    }
    if (mat instanceof VonMises) {
      return VonMises.class.getSimpleName();
    }
    if (mat instanceof DruckerPrager) {
      return DruckerPrager.class.getSimpleName();
    }
    if (mat instanceof Ottosen) {
      return Ottosen.class.getSimpleName();
    }
    if (mat instanceof PolarVonMises) {
      return PolarVonMises.class.getSimpleName();
    }
    if (mat instanceof Ozbolt) {
      return Ozbolt.class.getSimpleName();
    }
    if (mat instanceof Leukart) {
      return Leukart.class.getSimpleName();
    }
    if (mat instanceof LeukartRammMaterial) {
      return LeukartRammMaterial.class.getSimpleName();
    }
    if (mat instanceof StretchPolarMicroplaneDamage) {
      return StretchPolarMicroplaneDamage.class.getSimpleName();
    }
    if (mat instanceof PolarMicroplaneDamage) {
      return PolarMicroplaneDamage.class.getSimpleName();
    }
    if (mat instanceof FMBMBilinear) {
      return FMBMBilinear.class.getSimpleName();
    }
    if (mat instanceof FMBMCarreiraIngraffea) {
      return FMBMCarreiraIngraffea.class.getSimpleName();
    }
    if (mat instanceof FMBMCarreira) {
      return FMBMCarreira.class.getSimpleName();
    }
    if (mat instanceof FMBMCarreiraBilinear) {
      return FMBMCarreiraBilinear.class.getSimpleName();
    }
    if (mat instanceof FMBMBilinearIngraffea) {
      return FMBMBilinearIngraffea.class.getSimpleName();
    }
    if (mat instanceof FMBMBilinearCarreira) {
      return FMBMBilinearCarreira.class.getSimpleName();
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return StretchPolarLinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof FMBMTrilinear) {
      return FMBMTrilinear.class.getSimpleName();
    }
    if (mat instanceof FMBMStandardTrilinear) {
      return FMBMStandardTrilinear.class.getSimpleName();
    }
    if (mat instanceof FMBMShearMaterial) {
      return FMBMShearMaterial.class.getSimpleName();
    }
    if (mat instanceof ExponentialSoftening) {
      return ExponentialSoftening.class.getSimpleName();
    }
    if (mat instanceof ThermoForceMaterial) {
      return ThermoForceMaterial.class.getSimpleName();
    }
    if (mat instanceof PseudoRankineDamage) {
      return PseudoRankineDamage.class.getSimpleName();
    }
    if (mat instanceof MazarsDamage) {
      return MazarsDamage.class.getSimpleName();
    }
    if (mat instanceof MazarsMicropolarDamage) {
      return MazarsMicropolarDamage.class.getSimpleName();
    }
    if (mat instanceof DeBorstMaterial) {
      return DeBorstMaterial.class.getSimpleName();
    }
    if (mat instanceof OrthotropicDamageMicropolarMaterial) {
      return OrthotropicDamageMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof SimoJuMaterial) {
      return SimoJuMaterial.class.getSimpleName();
    }
    if (mat instanceof SimoJuMicropolarMaterial) {
      return SimoJuMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof LemaitreMaterial) {
      return LemaitreMaterial.class.getSimpleName();
    }
    if (mat instanceof IFIMaterial) {
      return IFIMaterial.class.getSimpleName();
    }
    if (mat instanceof JuMaterial) {
      return JuMaterial.class.getSimpleName();
    }
    if (mat instanceof JuMicropolarMaterial) {
      return JuMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof MazarsMaterial) {
      return MazarsMaterial.class.getSimpleName();
    }
    if (mat instanceof MazarsMicropolarMaterial) {
      return MazarsMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof MazarsLemaitreMaterial) {
      return MazarsLemaitreMaterial.class.getSimpleName();
    }
    if (mat instanceof MazarsLemaitreMicropolarMaterial) {
      return MazarsLemaitreMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) {
      return GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial.class.getSimpleName();
    }
    if (mat instanceof DeVreeMaterial) {
      return DeVreeMaterial.class.getSimpleName();
    }
    if (mat instanceof DeVreeMicropolarMaterial) {
      return DeVreeMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof LemaitreChabocheMaterial) {
      return LemaitreChabocheMaterial.class.getSimpleName();
    }
    if (mat instanceof LemaitreChabocheMicropolarMaterial) {
      return LemaitreChabocheMicropolarMaterial.class.getSimpleName();
    }
    if (mat instanceof BidissipativeMaterial) {
      return BidissipativeMaterial.class.getSimpleName();
    }
    if (mat instanceof VolumetricDeviatoricMaterial) {
      return VolumetricDeviatoricMaterial.class.getSimpleName();
    }
    if (mat instanceof VolumetricMaterial) {
      return VolumetricMaterial.class.getSimpleName();
    }
    if (mat instanceof ThermalIsotropicMaterial) {
      return ThermalIsotropicMaterial.class.getSimpleName();
    }
    if (mat instanceof BondMaterial) {
      return BondMaterial.class.getSimpleName();
    }
    if (mat instanceof MomentCurvatureMaterial) {
      return MomentCurvatureMaterial.class.getSimpleName();
    }
    return null;
  }

  /**
   * Return if the material requires damage law.
   * 
   * @param mat The material to which it is determined whether damage law is
   *          required.
   * 
   * @return If damage law is required
   */
  public static boolean requiresDamageLaw(Material mat) {
    if (mat instanceof ConcreteCohesiveCrack) {
      return false;
    }
    if (mat instanceof LinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof PolarLinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof LinearElasticOrthotropic) {
      return false;
    }
    if (mat instanceof LinearPlasticIsotropic) {
      return false;
    }
    if (mat instanceof BilinearPlasticIsotropic) {
      return false;
    }
    if (mat instanceof ConcreteNB1) {
      return false;
    }
    if (mat instanceof ConcreteEC2) {
      return false;
    }
    if (mat instanceof ConcreteCarreira) {
      return false;
    }
    if (mat instanceof ConcreteIzzudin2002) {
      return false;
    }
    if (mat instanceof ConcreteSun1993) {
      return false;
    }
    if (mat instanceof VonMises) {
      return true;
    }
    if (mat instanceof DruckerPrager) {
      return true;
    }
    if (mat instanceof Ottosen) {
      return true;
    }
    if (mat instanceof PolarVonMises) {
      return true;
    }
    if (mat instanceof Ozbolt) {
      return false;
    }
    if (mat instanceof Leukart) {
      return false;
    }
    if (mat instanceof LeukartRammMaterial) {
      return true;
    }
    if (mat instanceof StretchPolarMicroplaneDamage) {
      return false;
    }
    if (mat instanceof PolarMicroplaneDamage) {
      return false;
    }
    if (mat instanceof FMBMBilinear) {
      return false;
    }
    if (mat instanceof FMBMCarreiraIngraffea) {
      return false;
    }
    if (mat instanceof FMBMCarreira) {
      return false;
    }
    if (mat instanceof FMBMCarreiraBilinear) {
      return false;
    }
    if (mat instanceof FMBMBilinearIngraffea) {
      return false;
    }
    if (mat instanceof FMBMBilinearCarreira) {
      return false;
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof FMBMTrilinear) {
      return false;
    }
    if (mat instanceof FMBMStandardTrilinear) {
      return false;
    }
    if (mat instanceof FMBMShearMaterial) {
      return false;
    }
    if (mat instanceof ExponentialSoftening) {
      return false;
    }
    if (mat instanceof ThermoForceMaterial) {
      return true;
    }
    if (mat instanceof PseudoRankineDamage) {
      return false;
    }
    if (mat instanceof MazarsDamage) {
      return false;
    }
    if (mat instanceof MazarsMicropolarDamage) {
      return false;
    }
    if (mat instanceof GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial) {
      return true;
    }
    if (mat instanceof DeBorstMaterial) {
      return true;
    }
    if (mat instanceof OrthotropicDamageMicropolarMaterial) {
      return true;
    }
    if (mat instanceof SimoJuMaterial) {
      return true;
    }
    if (mat instanceof SimoJuMicropolarMaterial) {
      return true;
    }
    if (mat instanceof LemaitreMaterial) {
      return true;
    }
    if (mat instanceof IFIMaterial) {
      return true;
    }
    if (mat instanceof JuMaterial) {
      return true;
    }
    if (mat instanceof JuMicropolarMaterial) {
      return true;
    }
    if (mat instanceof MazarsMaterial) {
      return true;
    }
    if (mat instanceof MazarsMicropolarMaterial) {
      return true;
    }
    if (mat instanceof MazarsLemaitreMaterial) {
      return true;
    }
    if (mat instanceof MazarsLemaitreMicropolarMaterial) {
      return true;
    }
    if (mat instanceof DeVreeMaterial) {
      return true;
    }
    if (mat instanceof DeVreeMicropolarMaterial) {
      return true;
    }
    if (mat instanceof LemaitreChabocheMaterial) {
      return true;
    }
    if (mat instanceof LemaitreChabocheMicropolarMaterial) {
      return true;
    }
    if (mat instanceof BidissipativeMaterial) {
      return false;
    }
    if (mat instanceof VolumetricDeviatoricMaterial) {
      return false; // requer mais de uma
    }
    if (mat instanceof VolumetricMaterial) {
      return false; // requer mais de uma
    }
    if (mat instanceof ThermalIsotropicMaterial) {
      return false;
    }
    if (mat instanceof BondMaterial) {
      return false;
    }
    if (mat instanceof MomentCurvatureMaterial) {
      return false;
    }
    return false;
  }

  /**
   * Return the DamageLaw.
   * 
   * @return the damageLaw the DamageLaw.
   */
  public InelasticLaw getDamageLaw() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Set the DamageLaw to damageLaw.
   * 
   * @param damageLaw the damageLaw to set
   */
  public void setDamageLaw(InelasticLaw damageLaw) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return the bulk modulus of this material according to the analysis model.
   * 
   * @param am The analysis model
   * @return the bulk modulus
   */
  public double getBulkModulus(AnalysisModel am) {
    double elasticity = this.getMaterialValues(Material.ELASTICITY);
    double poisson = this.getMaterialValues(Material.POISSON);
    return am.getBulkModulus(elasticity, poisson);
  }
}
