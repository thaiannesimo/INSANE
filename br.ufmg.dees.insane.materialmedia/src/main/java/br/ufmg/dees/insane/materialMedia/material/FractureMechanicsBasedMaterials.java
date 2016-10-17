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

package br.ufmg.dees.insane.materialMedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.SCFDSecantEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.SCFDTangentEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.SCRDSecantEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.SCRDTangentEquilibrium;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.SmearedCrackingConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMMultipleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMFixedSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCAxisymmetricFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStrainFilter;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.MLFOCMRotationalSCPlaneStressFilter;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * A class representing MicroplaneMaterial.
 *
 * @author Flavio Fonseca, Roque Pitangueira
 * @since September 2007
 */
public abstract class FractureMechanicsBasedMaterials extends Material implements Damageable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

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
  public static final String H = "h";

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

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC12 = false;

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC13 = false;

  /** The variable controls the material shear modulus in a cracked state. */
  private boolean isC23 = false;

  /** The tangent shear modulus in a cracked state. */
  private double g12TCS = 0.0;

  /** The tangent shear modulus in a cracked state. */
  private double g13TCS = 0.0;

  /** The tangent shear modulus in a cracked state. */
  private double g23TCS = 0.0;

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  /** The parameter of shear strength of material. */
  private FMBMShearMaterial shearProperties;

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_T, et);
    }
    return getPs();
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);

    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs() {
    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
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

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix ps = new IMatrix(6, 6);

    double et;
    double ec;
    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_C) != null) {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.E_C);
    } else {
      ec = this.getMaterialValues(FractureMechanicsBasedMaterials.F_C)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
      this.setMaterialValues(FractureMechanicsBasedMaterials.E_C, ec);
    }

    if (this.getMaterialValues(FractureMechanicsBasedMaterials.E_T) != null) {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.E_T);
    } else {
      et = this.getMaterialValues(FractureMechanicsBasedMaterials.F_T)
          / this.getMaterialValues(FractureMechanicsBasedMaterials.E0);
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

  /**
   * Return an specified tangent material properties.
   * 
   * @param e strain.
   * @return an tangent material properties
   */
  protected abstract double getPt(double e);

  /** {@inheritDoc} */
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  /** {@inheritDoc} */
  public double getInelasticModulus(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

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
  public double getG12TCS() {
    return g12TCS;
  }

  /**
   * The method sets the double.
   * 
   * @param g12tcs the g12TCS to set
   */
  public void setG12TCS(double g12tcs) {
    g12TCS = g12tcs;
  }

  /**
   * The method return the getG13TCS.
   * 
   * @return the g13TCS
   */
  public double getG13TCS() {
    return g13TCS;
  }

  /**
   * The method sets the double.
   * 
   * @param g13tcs the g13TCS to set
   */
  public void setG13TCS(double g13tcs) {
    g13TCS = g13tcs;
  }

  /**
   * The method return the getG23TCS.
   * 
   * @return the g23TCS
   */
  public double getG23TCS() {
    return g23TCS;
  }

  /**
   * The method sets the double.
   * 
   * @param g23tcs the g23TCS to set
   */
  public void setG23TCS(double g23tcs) {
    g23TCS = g23tcs;
  }

  /**
   * The method return the getZERO.
   * 
   * @return the zERO
   */
  public static double getZERO() {
    return ZERO;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof SmearedCrackingConstitutiveModel) {
      return true;
    } else if (a instanceof UCMMultipleLoadingFunction) {
      if ((((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCPlaneStressFilter)
          || (((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCPlaneStrainFilter)
          || (((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMFixedSCAxisymmetricFilter)
          || (((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCPlaneStressFilter)
          || (((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCPlaneStrainFilter)
          || (((UCMMultipleLoadingFunction) a).getFilter() instanceof MLFOCMRotationalSCAxisymmetricFilter)) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> constModels = new ArrayList<ConstitutiveModel>();
    constModels.add(new SCFDSecantEquilibrium());
    constModels.add(new SCRDSecantEquilibrium());
    constModels.add(new SCFDTangentEquilibrium());
    constModels.add(new SCRDTangentEquilibrium());
    return constModels;
  }

  /**
   * @return the shear material.
   */
  public FMBMShearMaterial getShearProperties() {
    return shearProperties;
  }

  /**
   * @param shearProperties shear material.
   */
  public void setShearProperties(FMBMShearMaterial shearProperties) {
    this.shearProperties = shearProperties;
  }

}
