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

package br.ufmg.dees.insane.materialmedia.material.fmbmaterials;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScfdSecantEquilibrium;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScfdTangentEquilibrium;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScrdSecantEquilibrium;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScrdTangentEquilibrium;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmMultipleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressCrackCsdaFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScAxisymmetricFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScPlaneStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * A class representing a fracture mechanics Based Material.
 * 
 * @author Samuel Silva Penna
 * @since 08/07/2008
 */
public abstract class FractureMechanicsBasedMaterials extends Material implements Damageable, PhaseFieldGeneralMaterial {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */
  
  /**
   * The length scale parameter.
   */
  public static final String LENGTH_SCALE = "LENGTH_SCALE";
  
  /**
   * The energy fracture.
   */
  public static final String FRACTURE_ENERGY = "FRACTURE_ENERGY";

  /**
   * Energetic degradation function.
   */
  private EnergeticDegradationFunction g;
  
  /**
   * Geometric crack function.
   */
  private GeometricCrackFunction alpha;

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /**
   * The initial modulus of elasticity of descending branch of this Material.
   */
  public static final String E2 = "E2";

  /** The modulus of Poisson of this Material. */
  public static final String POISSON = "POISSON";

  /** The fracture energy of this Material . */
  public static final String GF = "gf";

  /** The characteristic length of this Material . */
  public static final String LC = "LC";

  /** The Retention Coeficient . */
  public static final String BTH = "Bth";

  /** The Carreira compression Coeficient . */
  public static final String KC = "KC";

  /** The Carreira tension Coeficient . */
  public static final String KT = "KT";

  /** The Concrete Fc. */
  public static final String F_C = "Fc";

  /** The tension resistance limit of this Material . */
  public static final String F_T = "Ft";

  /** The compression stretch limit of this Material. */
  public static final String E_C = "ec";

  /** The tension stretch limit of this Material. */
  public static final String E_T = "et";

  /** The tension stretch limit of this Material. */
  public static final String ALPHA = "alpha";

  /** The tension stretch limit of this Material. */
  public static final String SP1 = "sp1";

  /** The tension stretch limit of this Material. */
  public static final String SP2 = "sp2";

  /** The initial modulus of elasticity of shear material. */
  public static final String D_0_II = "D_0_II";

  /** The shear resistance limit of this Material . */
  public static final String T_U = "tu";

  /** The fracture energy in mode II of this material. */
  public static final String GF_S = "Gf_s";  
  
  /** The kappa increment between kappa unload and kappa reload. */
  public static final String KAPPA_INCREMENT = "KAPPA_INCREMENT";
  
  /**
   * Varianble from damage - FmbmCarreiraDamage.
   */
  public static final String ALPHA_DAMAGE = "ALPHA_DAMAGE";
  
  /**
   * Stress factor to the reference point on the following branch - Popovics e Saenz.
   */
  public static final String K_REF = "K_REF";
  
  /**
   * Strain factor to the reference point on the following branch - Popovics e Saenz.
   */
  public static final String BETHA_REF = "BETHA_REF";
  
  /**
   * Stress constant R - Popovics e Saenz.
   */
  public static final String R = "R";
  
  /**
   * Factor that multiplies R in unload regime - Popovics e Saenz.
   */
  public static final String R_FACTOR_UNLOAD = "R_FACTOR_UNLOAD";
  
  /**
   * Factor that multiplies R in reload regime - Popovics e Saenz.
   */
  public static final String R_FACTOR_RELOAD = "R_FACTOR_RELOAD";
  
  /**
   * Stress on the focal point - Popovics e Saenz - COMPRESSION.
   */
  public static final String S_FOCAL_C = "S_FOCAL_C";
  
  /**
   * Stain on the focal point - Popovics e Saenz - COMPRESSION.
   */
  public static final String EPS_FOCAL_C = "EPS_FOCAL_C";
  
  /**
   * Stress on the focal point - Popovics e Saenz - TENSION.
   */
  public static final String S_FOCAL_T = "S_FOCAL_T";
  
  /**
   * Stain on the focal point - Popovics e Saenz - TENSION.
   */
  public static final String EPS_FOCAL_T = "EPS_FOCAL_T";
  
  /**
   * Stress on the focal point - Popovics e Saenz - direction 1.
   */
  public static final String S_FOCAL_1 = "S_FOCAL_1";
  
  /**
   * Stain on the focal point - Popovics e Saenz - direction 1.
   */
  public static final String EPS_FOCAL_1 = "EPS_FOCAL_1";
  
  /**
   * Stress on the focal point - Popovics e Saenz - direction 2.
   */
  public static final String S_FOCAL_2 = "S_FOCAL_2";
  
  /**
   * Stain on the focal point - Popovics e Saenz - direction 2.
   */
  public static final String EPS_FOCAL_2 = "EPS_FOCAL_2";
  
  /**
   * Stress on the reload point - Popovics e Saenz.
   */
  public static final String S_RELOAD = "S_RELOAD";
  
  /**
   * Stain on the reload point - Popovics e Saenz - direction1.
   */
  public static final String EPS_RELOAD_1 = "EPS_RELOAD_1";
  
  /**
   * Stain on the reload point - Popovics e Saenz - direction2.
   */
  public static final String EPS_RELOAD_2 = "EPS_RELOAD_2";
  
  /**
   * Elastic modulus when the unload starts - Popovics e Saenz.
   */
  public static final String ED = "ED";
  
  /**
   * Last elastic strain using as reference in elastic reload/unload in direction 1. //TESTING
   */
  public static final String EPS_01 = "EPS_01";
  
  /**
   * Last elastic strain using as reference in elastic reload/unload in direction 2. //TESTING
   */
  public static final String EPS_02 = "EPS_02";
  
  /**
   * Last elastic stress using as reference in elastic reload/unload in direction 1. //TESTING
   */
  public static final String SIGMA_01 = "SIGMA_01";
  
  /**
   * Last elastic stress using as reference in elastic reload/unload in direction 2. //TESTING
   */
  public static final String SIGMA_02 = "SIGMA_02";
  
  /**
   * Strain in the B point - direction 1.
   */
  public static final String EPS_B1 = "EPS_B1";
  
  /**
   * Strain in the B point - direction 2.
   */
  public static final String EPS_B2 = "EPS_B2";
  
  /**
   * Maximum strain - direction 1.
   */
  public static final String EPS_MAX1 = "EPS_MAX1";
  
  /**
   * Maximum strain - direction 2.
   */
  public static final String EPS_MAX2 = "EPS_MAX2";
  
  /**
   * E_D_PREV1 - degraded previous modulus in the direction 1.
   */
  public static final String E_D_PREV1 = "E_D_PREV1";
  
  /**
   * E_D_PREV2 - degraded previous modulus in the direction 2.
   */
  public static final String E_D_PREV2 = "E_D_PREV2";
  
  /**
   * EPS_FOCAL_PREV1 - eps focal previous in the direction 1.
   */
  public static final String EPS_FOCAL_PREV1 = "EPS_FOCAL_PREV1";
  
  /**
   * EPS_FOCAL_PREV2 - eps focal previous in the direction 2.
   */
  public static final String EPS_FOCAL_PREV2 = "EPS_FOCAL_PREV2";
  
  /**
   * Show the direction of the material that is evaluating - 1 or 2.
   */
  public static final String DIRECTION = "DIRECTION";

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC12 = false;

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC13 = false;

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC23 = false;

  /** The tangent shear modulus in a cracked state. */
  private double g12Tcs = 0.0;

  /** The tangent shear modulus in a cracked state. */
  private double g13Tcs = 0.0;

  /** The tangent shear modulus in a cracked state. */
  private double g23Tcs = 0.0;

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  /** The parameter of shear strength of material. */
  private FmbmShearMaterial shearProperties;

  @Override
  public IMatrix getPt() {
    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    }
    return getPs();
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);

    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    }

    double e1 = getPt(e.getElement(0, 0));
    double e2 = getPt(e.getElement(1, 1));
    double e3 = getPt(e.getElement(2, 2));
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    pt.setElement(0, 0, e1);
    pt.setElement(0, 1, v);
    pt.setElement(0, 2, v);
    pt.setElement(1, 0, v);
    pt.setElement(1, 1, e2);
    pt.setElement(1, 2, v);
    pt.setElement(2, 0, v);
    pt.setElement(2, 1, v);
    pt.setElement(2, 2, e3);
    pt.setElement(3, 3, g12);
    pt.setElement(4, 4, g13);
    pt.setElement(5, 5, g23);

    return pt;
  }

  /**
   * Return an specified tangent material properties.
   * 
   * @param e strain.
   * @return an tangent material properties
   */
  protected abstract double getPt(double e);

  @Override
  public IMatrix getPs() {
    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    }

    IMatrix ps = new IMatrix(6, 6);
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double e1 = e0;
    double e2 = e0;
    double e3 = e0;
    double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix ps = new IMatrix(6, 6);

    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T) / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    }

    double e1 = getPs(e.getElement(0, 0));
    double e2 = getPs(e.getElement(1, 1));
    double e3 = getPs(e.getElement(2, 2));
    double e0 = this.getMaterialValues(FractureMechanicsBasedMaterials.E0).doubleValue();
    double v = this.getMaterialValues(FractureMechanicsBasedMaterials.POISSON).doubleValue();
    double g12 = (e0 * e1 * e2) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double g13 = (e0 * e1 * e3) / (e0 * e1 + e0 * e3 + 2.0 * v * e1 * e3);
    double g23 = (e0 * e2 * e3) / (e0 * e2 + e0 * e3 + 2.0 * v * e2 * e3);

    ps.setElement(0, 0, e1);
    ps.setElement(0, 1, v);
    ps.setElement(0, 2, v);
    ps.setElement(1, 0, v);
    ps.setElement(1, 1, e2);
    ps.setElement(1, 2, v);
    ps.setElement(2, 0, v);
    ps.setElement(2, 1, v);
    ps.setElement(2, 2, e3);
    ps.setElement(3, 3, g12);
    ps.setElement(4, 4, g13);
    ps.setElement(5, 5, g23);

    return ps;
  }

  /**
   * Return an specified secant material properties.
   * 
   * @param e strain.
   * @return an secante material properties
   */
  protected abstract double getPs(double e);

  @Override
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public double getInelasticModulus(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }
  
  //livia start
  public double getAuxDamageUnload(double eps, double kappa) {
    double auxD = 0.0;
    return auxD;
  }
  
  public double getAuxDamageReload(double eps, double kappa) {
    double auxD = 0.0;
    return auxD;
  }

  public double getAuxInelasticModulusUnload(double eps, double kappa) {
    double auxI = 0.0;
    return auxI;
  }
  
  public double getAuxInelasticModulusReload(double eps, double kappa) {
    double auxI = 0.0;
    return auxI;
  }
  //livia end

  /**
   * The method return the isC12.
   * 
   * @return the isC12
   */
  public boolean isC12() {
    return isC12;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isC12 the isC12 to set
   */
  public void setC12(boolean isC12) {
    this.isC12 = isC12;
  }

  /**
   * The method return the isC13.
   * 
   * @return the isC13
   */
  public boolean isC13() {
    return isC13;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isC13 the isC13 to set
   */
  public void setC13(boolean isC13) {
    this.isC13 = isC13;
  }

  /**
   * The method return the isC23.
   * 
   * @return the isC23
   */
  public boolean isC23() {
    return isC23;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isC23 the isC23 to set
   */
  public void setC23(boolean isC23) {
    this.isC23 = isC23;
  }

  /**
   * The method return the getG12TCS.
   * 
   * @return the g12TCS
   */
  public double getG12Tcs() {
    return g12Tcs;
  }

  /**
   * The method sets the double.
   * 
   * @param g12tcs the g12TCS to set
   */
  public void setG12Tcs(double g12tcs) {
    g12Tcs = g12tcs;
  }

  /**
   * The method return the getG13TCS.
   * 
   * @return the g13TCS
   */
  public double getG13Tcs() {
    return g13Tcs;
  }

  /**
   * The method sets the double.
   * 
   * @param g13tcs the g13TCS to set
   */
  public void setG13Tcs(double g13tcs) {
    g13Tcs = g13tcs;
  }

  /**
   * The method return the getG23TCS.
   * 
   * @return the g23TCS
   */
  public double getG23Tcs() {
    return g23Tcs;
  }

  /**
   * The method sets the double.
   * 
   * @param g23tcs the g23TCS to set
   */
  public void setG23Tcs(double g23tcs) {
    g23Tcs = g23tcs;
  }

  /**
   * The method return the getZERO.
   * 
   * @return the zero
   */
  public static double getZero() {
    return ZERO;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof SmearedCrackingConstitutiveModel) {
      return true;
    } else if (a instanceof UcmMultipleLoadingFunction) {
      if ((((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmFixedScPlaneStressFilter) 
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmFixedScPlaneStrainFilter) 
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmFixedScAxisymmetricFilter) 
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmRotationalScPlaneStressFilter) 
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmRotationalScPlaneStrainFilter)
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmRotationalScAxisymmetricFilter) 
          || (((UcmMultipleLoadingFunction) a).getFilter() instanceof MlfoCmFixedScPlaneStressCrackCsdaFilter)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> constModels = new ArrayList<ConstitutiveModel>();
    constModels.add(new ScfdSecantEquilibrium());
    constModels.add(new ScrdSecantEquilibrium());
    constModels.add(new ScfdTangentEquilibrium());
    constModels.add(new ScrdTangentEquilibrium());
    return constModels;
  }

  /**
   * Returns the shear material.
   * 
   * @return the shear material.
   */
  public FmbmShearMaterial getShearProperties() {
    return shearProperties;
  }

  /**
   * setShearProperties.
   * 
   * @param shearProperties shear material.
   */
  public void setShearProperties(FmbmShearMaterial shearProperties) {
    this.shearProperties = shearProperties;
  }

  /**
   * Get Energetic Degradation Function of this phase-field material.
   * @return The Energetic Degradation Function.
   */
  public EnergeticDegradationFunction getG() {
    return g;
  }

  /**
   * Modify Energetic Degradation Function of this phase-field material.
   * @param g The new energetic degradation function.
   */
  public void setG(EnergeticDegradationFunction g) {
    this.g = g;
  }

  /**
   * Get Geometric Crack Function of this phase-field material.
   * @return The geometric crack function.
   */
  public GeometricCrackFunction getAlpha() {
    return alpha;
  }

  /**
   * Modify geometric crack function of this phase-field material.
   * @param alpha The new geometric crack function.
   */
  public void setAlpha(GeometricCrackFunction alpha) {
    this.alpha = alpha;
  }
}