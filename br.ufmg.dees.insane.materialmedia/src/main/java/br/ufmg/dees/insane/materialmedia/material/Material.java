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
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.BidissipativeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DamageableMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeBorstMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.DeVreeMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.IfiMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.JuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreChabocheMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.LemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamageElastic;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsDamageLinearFocus;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsLemaitreMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterialPhaseField;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMisesDruckerPragerMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsModifiedDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.PseudoRankineDamage;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicromorphicMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.SimoJuMicropolarMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.ThermoForceMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricDeviatoricMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmBilinear;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmBilinearCarreira;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmBilinearIngraffea;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreira;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraBilinear;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffea;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaElastic;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaLinearFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaLinearMovingFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaModified;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaModifiedElastic;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaModifiedLinearFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaModifiedLinearMovingFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmCarreiraIngraffeaModifiedLinearMovingFocusEpsFixed;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaElastic;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaLinearFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModified;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedElastic;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedLinearFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedLinearMovingFocus;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedLinearMovingFocusEpsFixed;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmPopovicsIngraffeaModifiedMovingFocalPoint;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmShearMaterial;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmStandardTrilinear;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FmbmTrilinear;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.PopovicsSaenzBilinear;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.PopovicsSaenzIngraffea;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.PopovicsSaenzIngraffeaPsSecant;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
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
 */
public abstract class Material implements Serializable, Documentable {

  private static final long serialVersionUID = 1L;

  /** The label of this Material. */
  private String label;

  /** The values of this Material. */
  private HashMap<String, Double> materialValues;
  
  /** The geometry of the microcontinuum (RVE) of this Material. */
  private String microcontinuumGeometry;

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
  
  /** The bulk modulus of this Material. */
  public static final String BULK_MODULUS = "BULK_MODULUS";

  //GMF
  public static final String FRACTURE_TOUGHNESS = "FRACTURE_TOUGHNESS";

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
   * @return The material values.
   */
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    return materialValues;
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
    Double od = Double.valueOf(d);
    materialValues.put(key, od);
  }

  /**
   * Sets MaterialValues.
   * 
   * @param materialValues the materialValues to set
   */
  public void setMaterialValues(HashMap<String, Double> materialValues) {
    this.materialValues = materialValues;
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
   * Returns the shear modulus of this Material.
   * 
   * @return The shear modulus.
   */
  public double getShearModulus() {
    double shearModulus;
    try {
      shearModulus = this.getMaterialValues(Material.ELASTICITY).doubleValue() / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue()));
    } catch (NullPointerException e) {
      shearModulus = this.getMaterialValues(Material.E0).doubleValue() / (2.0 * (1.0 + this.getMaterialValues(Material.POISSON).doubleValue()));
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
    imats.add(new LinearElasticIsotropic(2.4e7, 1.0e7, 0.2, 1.0, 1.0e-5, 2500.0));
    imats.add(new MicromorphicLinearElasticIsotropic(4956667.0, 5830000.0, 8330000.0, 6670000.0, 4167000.0, 1706667.0, 10200000.0, 1850.0, 3083.0, 3083.0, 3400.0, 1667.0, 4267.0, 16750.0, 12375.0, 12375.0, 10200.0, 12375.0));
    imats.add(new LinearElasticOrthotropic(2.4e7, 2.4e7, 2.4e7, 0.2, 0.2, 0.2, 1.0e7, 1.0e7, 1.0e7));
    imats.add(new LinearPlasticIsotropic());
    imats.add(new Ozbolt());
    imats.add(new PolarLinearElasticIsotropic());
    imats.add(new FmbmBilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.05, 0.00002, 0.05));
    imats.add(new FmbmBilinearCarreira(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.00028, 0.05));
    imats.add(new FmbmBilinearIngraffea(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.05, 0.00002, 0.05));
    imats.add(new FmbmCarreira(20000.0, 0.2, 20.0, 0.002, 2.0, 0.00028, 0.05));
    imats.add(new FmbmCarreiraBilinear(20000.0, 2000.0, 20.0, 0.002, 2.0, 0.2, 0.05, 0.00002, 0.05));
    //livia start
    imats.add(new PopovicsSaenzBilinear(20000.0, 2000.0, 20.0, 0.002, 2.0, 0.2, 0.05, 0.00002, 0.05, 0.5, 2.0));
    imats.add(new PopovicsSaenzIngraffea(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0));
    imats.add(new FmbmPopovicsIngraffeaElastic(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0));
    imats.add(new FmbmPopovicsIngraffeaLinearFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0));
    imats.add(new FmbmPopovicsIngraffeaModifiedElastic(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0, 1.0));
    imats.add(new FmbmPopovicsIngraffeaModifiedLinearFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0, 1.0));
    imats.add(new PopovicsSaenzIngraffeaPsSecant(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 0.5, 2.0));
    imats.add(new FmbmCarreiraIngraffeaElastic(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05));
    imats.add(new FmbmCarreiraIngraffeaLinearFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05));
    imats.add(new FmbmCarreiraIngraffeaLinearMovingFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05));
    imats.add(new FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05));
    imats.add(new FmbmCarreiraIngraffeaModifiedLinearMovingFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.0, 0.0));
    imats.add(new FmbmCarreiraIngraffeaModifiedLinearMovingFocusEpsFixed(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.0, 0.0));
    imats.add(new FmbmPopovicsIngraffeaModifiedLinearMovingFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.85, 1.7, 0.0, 0.0));
    imats.add(new FmbmPopovicsIngraffeaModifiedLinearMovingFocusEpsFixed(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.85, 1.7, 0.0, 0.0));
    imats.add(new FmbmCarreiraIngraffeaModified(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0));
    imats.add(new FmbmCarreiraIngraffeaModifiedElastic(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0));
    imats.add(new FmbmCarreiraIngraffeaModifiedLinearFocus(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.0, 0.0, 0.0, 0.0));
    imats.add(new FmbmPopovicsIngraffeaModified(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.05, 0.5, 0.0, 0.0, 0.0, 0.0));
    imats.add(new FmbmPopovicsIngraffeaModifiedMovingFocalPoint(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.05, 1.0, 0.05, 0.5, 0.0, 0.0, 0.0, 0.0));
    //livia end
    imats.add(new FmbmCarreiraIngraffea(20000.0, 0.2, 0.05, 0.00002, 20.0, 2.0, 0.002, 0.0001, 0.05));
    imats.add(new FmbmShearMaterial(20000.0, 0.2, 8333.33, 1.0, 0.00002, 0.05, 0.05, 20.0, 2.0));
    imats.add(new FmbmStandardTrilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 0.5, 2.0, 0.05, 0.00002, 0.05));
    imats.add(new FmbmTrilinear(20000.0, 0.2, 2000.0, 20.0, 2.0, 1.0, 0.001, 3.57, 0.05));
    imats.add(new MazarsDamage(28000.0, 0.2, 0.995, 0.655, 8000.0, 1050.0, 0.00007));
    imats.add(new MazarsDamageElastic(28000.0, 0.2, 0.995, 0.655, 8000.0, 1050.0, 0.00007));
    imats.add(new MazarsDamageLinearFocus(28000.0, 0.2, 0.995, 0.655, 8000.0, 1050.0, 0.00007));
    imats.add(new MazarsMicropolarDamage());
    imats.add(new MazarsMicropolarMaterial());
    imats.add(new DeBorstMaterial(20000.0, 0.2, 0.05));
    imats.add(new OrthotropicDamageMicropolarMaterial());
    imats.add(new DeVreeMaterial(20000.0, 0.2, 10.0));
    imats.add(new LemaitreChabocheMaterial(20000.0, 0.2));
    imats.add(new LemaitreChabocheMicropolarMaterial());
    imats.add(new LemaitreChabocheMicromorphicMaterial(4956667.0, 5830000.0, 8330000.0, 6670000.0, 4167000.0, 1706667.0, 10200000.0, 1850.0, 3083.0, 3083.0, 3400.0, 1667.0, 4267.0, 16750.0, 12375.0, 12375.0, 10200.0, 12375.0));
    imats.add(new MazarsLemaitreMaterial(20000.0, 0.2));
    imats.add(new MazarsLemaitreMicropolarMaterial());
    imats.add(new MazarsLemaitreMicromorphicMaterial(4956667.0, 5830000.0, 8330000.0, 6670000.0, 4167000.0, 1706667.0, 10200000.0, 1850.0, 3083.0, 3083.0, 3400.0, 1667.0, 4267.0, 16750.0, 12375.0, 12375.0, 10200.0, 12375.0));
    imats.add(new GeneralIsotropicDeviatoricVolumetricMicroPolarMazarsMaterial());
    imats.add(new SimoJuMaterial(20000.0, 0.2));
    imats.add(new SimoJuMicropolarMaterial());
    imats.add(new SimoJuMicromorphicMaterial(4956667.0, 5830000.0, 8330000.0, 6670000.0, 4167000.0, 1706667.0, 10200000.0, 1850.0, 3083.0, 3083.0, 3400.0, 1667.0, 4267.0, 16750.0, 12375.0, 12375.0, 10200.0, 12375.0));
    imats.add(new IfiMaterial(20000.0, 0.2));
    imats.add(new JuMaterial(20000.0, 0.2));
    imats.add(new JuMicropolarMaterial());
    imats.add(new JuMicromorphicMaterial(4956667.0, 5830000.0, 8330000.0, 6670000.0, 4167000.0, 1706667.0, 10200000.0, 1850.0, 3083.0, 3083.0, 3400.0, 1667.0, 4267.0, 16750.0, 12375.0, 12375.0, 10200.0, 12375.0));
    imats.add(new MazarsMaterial(20000.0, 0.2, 0.00007));
    imats.add(new MazarsMaterialPhaseField(20000.0, 0.2, 0.00007, 0.01, 0.001));
    imats.add(new LemaitreMaterial(20000.0, -2000.0, 0.2, 2.0, 0.00000025, 1.0));
    imats.add(new VonMises(20000.0, -2000.0, 0.2, 2.0));
    imats.add(new VonMises(20000.0, -2000.0, 200.0, 0.2, 2.0));
    imats.add(new VonMisesPhaseField(20000.0, -2000.0, 0.2, 2.0, 0.01, 100));//escolher valores default
    imats.add(new VonMisesPhaseField(20000.0, -2000.0, 200.0, 0.2, 2.0, 0.01, 100));//escolher valores default
    imats.add(new DruckerPrager(20000.0, -2000.0, 0.2, 2.0, 0.54, 0.54, 1));
    imats.add(new PolarVonMises(20000.0, -2000.0, 0.2, 2.0, 2000.0, 0.1, 1.25, 0.1));
    imats.add(new ThermoForceMaterial(20000.0, 0.2));
    imats.add(new PseudoRankineDamage(20000.0, 0.2, 2.0, 0.05, 5.0, 0.00002));
    imats.add(new BidissipativeMaterial(20000.0, 0.2, 3.6, 2.0, 0.1, 5.0, 0.75, 36.0, 20.0, 0.3, 5.0, 0.75, 0.00007, 1.85, 0.0005, 0.75, 5.043, 2.0, 0.002, 2.25, 0.3333, 3.5, 0.0025, 3.0, 9.1, 370.0, 0.3));
    imats.add(new VolumetricMaterial(20000.0, 0.2));
    imats.add(new VolumetricDeviatoricMaterial(20000.0, 0.2));
    imats.add(new ConcreteCohesiveCrack(20000.0, 0.2, 0.00002, 2.0, 416.67));
    imats.add(new MazarsMisesDruckerPragerMaterial(20000.0, 0.2, 0.4));
    imats.add(new GranularMaterial());
    imats.add(new PhaseFieldMaterial(0, 0, 0, 0, 0));
    //Phase-field materials)
    return imats;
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
    dmats.add(new FmbmCarreiraIngraffea());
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
    if (PhaseFieldMaterial.class.getSimpleName().equals(mat)) {
      material = new PhaseFieldMaterial();
    }
    if (ConcreteCohesiveCrack.class.getSimpleName().equals(mat)) {
      material = new ConcreteCohesiveCrack();
    }
    if (LinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new LinearElasticIsotropic();
    }
    if (MicromorphicLinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new MicromorphicLinearElasticIsotropic();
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
    if (VonMisesPhaseField.class.getSimpleName().equals(mat)) {
      material = new VonMisesPhaseField();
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
    if (FmbmBilinear.class.getSimpleName().equals(mat)) {
      material = new FmbmBilinear();
    }
    if (FmbmCarreiraIngraffea.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffea();
    }
    if (FmbmCarreira.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreira();
    }
    if (FmbmCarreiraBilinear.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraBilinear();
    }
    //livia start
    if (FmbmCarreiraIngraffeaLinearFocus.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaLinearFocus();
    }
    if (FmbmCarreiraIngraffeaLinearMovingFocus.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaLinearMovingFocus();
    }
    if (FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed();
    }
    if (FmbmCarreiraIngraffeaModifiedLinearMovingFocus.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaModifiedLinearMovingFocus();
    }
    if (FmbmCarreiraIngraffeaModifiedLinearMovingFocusEpsFixed.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaModifiedLinearMovingFocusEpsFixed();
    }
    if (FmbmPopovicsIngraffeaModifiedLinearMovingFocus.class.getSimpleName().equals(mat)) {
      material = new FmbmPopovicsIngraffeaModifiedLinearMovingFocus();
    }
    if (FmbmPopovicsIngraffeaModifiedLinearMovingFocusEpsFixed.class.getSimpleName().equals(mat)) {
      material = new FmbmPopovicsIngraffeaModifiedLinearMovingFocusEpsFixed();
    }
    if (FmbmCarreiraIngraffeaElastic.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaElastic();
    }
    if (PopovicsSaenzBilinear.class.getSimpleName().equals(mat)) {
      material = new PopovicsSaenzBilinear();
    }
    if (PopovicsSaenzIngraffea.class.getSimpleName().equals(mat)) {
      material = new PopovicsSaenzIngraffea();
    }
    if (FmbmPopovicsIngraffeaElastic.class.getSimpleName().equals(mat)) {
        material = new FmbmPopovicsIngraffeaElastic();
      }
    if (FmbmPopovicsIngraffeaLinearFocus.class.getSimpleName().equals(mat)) {
        material = new FmbmPopovicsIngraffeaLinearFocus();
      }
    if (FmbmPopovicsIngraffeaModifiedElastic.class.getSimpleName().equals(mat)) {
        material = new FmbmPopovicsIngraffeaModifiedElastic();
      }
    if (FmbmPopovicsIngraffeaModifiedLinearFocus.class.getSimpleName().equals(mat)) {
        material = new FmbmPopovicsIngraffeaModifiedLinearFocus();
      }
    if ( PopovicsSaenzIngraffeaPsSecant.class.getSimpleName().equals(mat)) {
      material = new  PopovicsSaenzIngraffeaPsSecant();
    }
    if (FmbmCarreiraIngraffeaModified.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaModified();
    }
    if (FmbmCarreiraIngraffeaModifiedElastic.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaModifiedElastic();
    }
    if (FmbmPopovicsIngraffeaModified.class.getSimpleName().equals(mat)) {
      material = new FmbmPopovicsIngraffeaModified();
    }
    if (FmbmPopovicsIngraffeaModifiedMovingFocalPoint.class.getSimpleName().equals(mat)) {
      material = new FmbmPopovicsIngraffeaModifiedMovingFocalPoint();
    }
    if (FmbmCarreiraIngraffeaModifiedLinearFocus.class.getSimpleName().equals(mat)) {
      material = new FmbmCarreiraIngraffeaModifiedLinearFocus();
    }
    //livia end
    if (FmbmBilinearIngraffea.class.getSimpleName().equals(mat)) {
      material = new FmbmBilinearIngraffea();
    }
    if (FmbmBilinearCarreira.class.getSimpleName().equals(mat)) {
      material = new FmbmBilinearCarreira();
    }
    if (StretchPolarLinearElasticIsotropic.class.getSimpleName().equals(mat)) {
      material = new StretchPolarLinearElasticIsotropic();
    }
    if (FmbmTrilinear.class.getSimpleName().equals(mat)) {
      material = new FmbmTrilinear();
    }
    if (FmbmStandardTrilinear.class.getSimpleName().equals(mat)) {
      material = new FmbmStandardTrilinear();
    }
    if (FmbmShearMaterial.class.getSimpleName().equals(mat)) {
      material = new FmbmShearMaterial();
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
    if (MazarsDamageElastic.class.getSimpleName().equals(mat)) {
      material = new MazarsDamageElastic();
    }
    if (MazarsDamageLinearFocus.class.getSimpleName().equals(mat)) {
      material = new MazarsDamageLinearFocus();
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
    if (OrthotropicDamageMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new OrthotropicDamageMicropolarMaterial();
    }
    if (SimoJuMaterial.class.getSimpleName().equals(mat)) {
      material = new SimoJuMaterial();
    }
    if (SimoJuMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new SimoJuMicropolarMaterial();
    }
    if (SimoJuMicromorphicMaterial.class.getSimpleName().equals(mat)) {
      material = new SimoJuMicromorphicMaterial();
    }
    if (LemaitreMaterial.class.getSimpleName().equals(mat)) {
      material = new LemaitreMaterial();
    }
    if (IfiMaterial.class.getSimpleName().equals(mat)) {
      material = new IfiMaterial();
    }
    if (JuMaterial.class.getSimpleName().equals(mat)) {
      material = new JuMaterial();
    }
    if (MazarsMisesDruckerPragerMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsMisesDruckerPragerMaterial();
    }
    if (JuMicropolarMaterial.class.getSimpleName().equals(mat)) {
      material = new JuMicropolarMaterial();
    }
    if (JuMicromorphicMaterial.class.getSimpleName().equals(mat)) {
      material = new JuMicromorphicMaterial();
    }
    if (MazarsMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsMaterial();
    }
    if (MazarsMaterialPhaseField.class.getSimpleName().equals(mat)) {
      material = new MazarsMaterialPhaseField();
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
    if (MazarsLemaitreMicromorphicMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsLemaitreMicromorphicMaterial();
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
    if (LemaitreChabocheMicromorphicMaterial.class.getSimpleName().equals(mat)) {
      material = new LemaitreChabocheMicromorphicMaterial();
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
    if (MazarsMisesDruckerPragerMaterial.class.getSimpleName().equals(mat)) {
      material = new MazarsMisesDruckerPragerMaterial();
    }
    if (ExponentialDamage.class.getSimpleName().equals(mat)) {
    	material = new ExponentialDamage();
    }
    if (GranularMaterial.class.getSimpleName().equals(mat)) {
      material = new GranularMaterial();
    }
    if (HomogenizedMaterial.class.getSimpleName().equals(mat)) {
      material = new HomogenizedMaterial();
    }
    if (CompressibleIsotropicNeoHookeanMaterial.class.getSimpleName().equals(mat)) {
    	material = new CompressibleIsotropicNeoHookeanMaterial();
    }
    return material;
  }

  /**
   * Get the name of instance of the material.
   * 
   * @param mat The material whose instance is required.
   * @return The name of instance of the material
   */
  public static String getNameOfInstance(Material mat) {
    if (mat instanceof ConcreteCohesiveCrack) {
      return ConcreteCohesiveCrack.class.getSimpleName();
    }
    if (mat instanceof LinearElasticIsotropic) {
      return LinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof MicromorphicLinearElasticIsotropic) {
      return MicromorphicLinearElasticIsotropic.class.getSimpleName();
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
    if (mat instanceof VonMisesPhaseField) {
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
    if (mat instanceof FmbmBilinear) {
      return FmbmBilinear.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreiraIngraffea) {
      return FmbmCarreiraIngraffea.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreiraIngraffeaModified) {
      return FmbmCarreiraIngraffeaModified.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreiraIngraffeaModifiedElastic) {
      return FmbmCarreiraIngraffeaModifiedElastic.class.getSimpleName();
    }
    if (mat instanceof FmbmPopovicsIngraffeaModified) {
      return FmbmPopovicsIngraffeaModified.class.getSimpleName();
    }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedMovingFocalPoint) {
      return FmbmPopovicsIngraffeaModifiedMovingFocalPoint.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreiraIngraffeaModifiedLinearFocus) {
      return FmbmCarreiraIngraffeaModifiedLinearFocus.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreira) {
      return FmbmCarreira.class.getSimpleName();
    }
    if (mat instanceof FmbmCarreiraBilinear) {
      return FmbmCarreiraBilinear.class.getSimpleName();
    }
    if (mat instanceof PopovicsSaenzBilinear) {
      return PopovicsSaenzBilinear.class.getSimpleName();
    }
    if (mat instanceof PopovicsSaenzIngraffea) {
      return PopovicsSaenzIngraffea.class.getSimpleName();
    }
    if (mat instanceof FmbmPopovicsIngraffeaElastic) {
        return FmbmPopovicsIngraffeaElastic.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaLinearFocus) {
        return FmbmPopovicsIngraffeaLinearFocus.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedElastic) {
        return FmbmPopovicsIngraffeaModifiedElastic.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedLinearFocus) {
        return FmbmPopovicsIngraffeaModifiedLinearFocus.class.getSimpleName();
      }
    if (mat instanceof  PopovicsSaenzIngraffeaPsSecant) {
      return  PopovicsSaenzIngraffeaPsSecant.class.getSimpleName();
    }
    if (mat instanceof FmbmBilinearIngraffea) {
      return FmbmBilinearIngraffea.class.getSimpleName();
    }
    if (mat instanceof FmbmBilinearCarreira) {
      return FmbmBilinearCarreira.class.getSimpleName();
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return StretchPolarLinearElasticIsotropic.class.getSimpleName();
    }
    if (mat instanceof FmbmTrilinear) {
      return FmbmTrilinear.class.getSimpleName();
    }
    if (mat instanceof FmbmStandardTrilinear) {
      return FmbmStandardTrilinear.class.getSimpleName();
    }
    if (mat instanceof FmbmShearMaterial) {
      return FmbmShearMaterial.class.getSimpleName();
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
    if (mat instanceof MazarsDamageElastic) {
      return MazarsDamageElastic.class.getSimpleName();
    }
    if (mat instanceof MazarsDamageLinearFocus) {
      return MazarsDamageLinearFocus.class.getSimpleName();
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
    if (mat instanceof SimoJuMicromorphicMaterial) {
      return SimoJuMicromorphicMaterial.class.getSimpleName();
    }
    if (mat instanceof LemaitreMaterial) {
      return LemaitreMaterial.class.getSimpleName();
    }
    if (mat instanceof IfiMaterial) {
      return IfiMaterial.class.getSimpleName();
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
    if (mat instanceof MazarsMaterialPhaseField) {
      return MazarsMaterialPhaseField.class.getSimpleName();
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
    if (mat instanceof MazarsLemaitreMicromorphicMaterial) {
      return MazarsLemaitreMicromorphicMaterial.class.getSimpleName();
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
    if (mat instanceof LemaitreChabocheMicromorphicMaterial) {
      return LemaitreChabocheMicromorphicMaterial.class.getSimpleName();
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
    if (mat instanceof MazarsMisesDruckerPragerMaterial) {
      return MazarsMisesDruckerPragerMaterial.class.getSimpleName();
    }
    if (mat instanceof PopovicsSaenzBilinear) {
      return PopovicsSaenzBilinear.class.getSimpleName();
    }
    if (mat instanceof PopovicsSaenzIngraffea) {
      return PopovicsSaenzIngraffea.class.getSimpleName();
    }
    if (mat instanceof FmbmPopovicsIngraffeaElastic) {
        return FmbmPopovicsIngraffeaElastic.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaLinearFocus) {
        return FmbmPopovicsIngraffeaLinearFocus.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedElastic) {
        return FmbmPopovicsIngraffeaModifiedElastic.class.getSimpleName();
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedLinearFocus) {
        return FmbmPopovicsIngraffeaModifiedLinearFocus.class.getSimpleName();
      }
    if (mat instanceof  PopovicsSaenzIngraffeaPsSecant) {
      return  PopovicsSaenzIngraffeaPsSecant.class.getSimpleName();
    }
    return null;
  }

  /**
   * Return if the material requires damage law.
   * 
   * @param mat The material to which it is determined whether damage law is
   *          required.
   * @return If damage law is required
   */
  public static boolean requiresDamageLaw(Material mat) {
    if (mat instanceof ConcreteCohesiveCrack) {
      return false;
    }
    if (mat instanceof LinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof MicromorphicLinearElasticIsotropic) {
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
    if (mat instanceof VonMisesPhaseField) {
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
    if (mat instanceof FmbmBilinear) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffea) {
      return false;
    }
    if (mat instanceof FmbmCarreira) {
      return false;
    }
    if (mat instanceof FmbmCarreiraBilinear) {
      return false;
    }
    if (mat instanceof FmbmBilinearIngraffea) {
      return false;
    }
    if (mat instanceof FmbmBilinearCarreira) {
      return false;
    }
    if (mat instanceof StretchPolarLinearElasticIsotropic) {
      return false;
    }
    if (mat instanceof FmbmTrilinear) {
      return false;
    }
    if (mat instanceof FmbmStandardTrilinear) {
      return false;
    }
    if (mat instanceof FmbmShearMaterial) {
      return false;
    }
    //LIVIA START
    if (mat instanceof PopovicsSaenzBilinear) {
      return false;
    }
    if (mat instanceof PopovicsSaenzIngraffea) {
      return false;
    }
    if (mat instanceof FmbmPopovicsIngraffeaElastic) {
        return false;
      }
    if (mat instanceof FmbmPopovicsIngraffeaLinearFocus) {
        return false;
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedElastic) {
        return false;
      }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedLinearFocus) {
        return false;
      }
    if (mat instanceof  PopovicsSaenzIngraffeaPsSecant) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaElastic) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaLinearFocus) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaLinearMovingFocus) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaLinearMovingFocusEpsFixed) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaModifiedLinearMovingFocus) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaModifiedLinearMovingFocusEpsFixed) {
      return false;
    }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedLinearMovingFocus) {
      return false;
    }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedLinearMovingFocusEpsFixed) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaModified) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaModified) {
      return false;
    }
    if (mat instanceof FmbmPopovicsIngraffeaModified) {
      return false;
    }
    if (mat instanceof FmbmPopovicsIngraffeaModifiedMovingFocalPoint) {
      return false;
    }
    if (mat instanceof FmbmCarreiraIngraffeaModifiedLinearFocus) {
      return false;
    }
    //LIVIA END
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
    if (mat instanceof MazarsDamageElastic) {
      return false;
    }
    if (mat instanceof MazarsDamageLinearFocus) {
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
    if (mat instanceof SimoJuMicromorphicMaterial) {
      return true;
    }
    if (mat instanceof LemaitreMaterial) {
      return true;
    }
    if (mat instanceof IfiMaterial) {
      return true;
    }
    if (mat instanceof JuMaterial) {
      return true;
    }
    if (mat instanceof JuMicropolarMaterial) {
      return true;
    }
    if (mat instanceof JuMicromorphicMaterial) {
      return true;
    }
    if (mat instanceof MazarsMaterial) {
      return true;
    }
    if (mat instanceof MazarsMaterialPhaseField) {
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
    if (mat instanceof LemaitreChabocheMicromorphicMaterial) {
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
    if (mat instanceof MazarsMisesDruckerPragerMaterial) {
      return true;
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
  
  public EnergeticDegradationFunction getEnergeticDegradationFunction() {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  public void setEnergeticDegradationFunction(EnergeticDegradationFunction energDegFunc) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  public GeometricCrackFunction getGeometricCrackFunction() {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  public void setGeometricCrackFunction(GeometricCrackFunction geoCrackFunc) {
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

  /**
   * Return the MicrocontinuumGeometry.
   * 
   * @return the microcontinuumGeometry the MicrocontinuumGeometry.
   */
  public String getMicrocontinuumGeometry() {
    return microcontinuumGeometry;
  }

  /**
   * Set the MicrocontinuumGeometry to microcontinuumGeometry.
   * 
   * @param microcontinuumGeometry the microcontinuumGeometry to set
   */
  public void setMicrocontinuumGeometry(String microcontinuumGeometry) {
    this.microcontinuumGeometry = microcontinuumGeometry;
  }

  public static boolean requiresEnergeticDegradationFunction(Material mat) {
    if (mat instanceof PhaseFieldGeneralMaterial) {
      return true;
    } else {
      return false;
    }
  }
  
  public static boolean requiresGeometricCrackFunction(Material mat) {
    if (mat instanceof PhaseFieldGeneralMaterial) {
      return true;
    } else {
      return false;
    }
  }
}