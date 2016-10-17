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
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing PolarLinearElasticIsotropic.
 * 
 * @author Jamile Fuina, Flavio Fonseca
 * @since 15/11/2005, last modified april 2015
 */
public class PolarLinearElasticIsotropic extends Material implements MicromorphicMaterial {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Polar Linear Elastic Isotropic Material and sets its label to
   * "PolarLinearElasticIsotropic".
   */
  public PolarLinearElasticIsotropic() {
    super();
    this.setLabel("PolarLinearElasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(11));
  }

  /**
   * Constructs a Polar Linear Elastic Isotropic Material and sets its label to
   * "PolarLinearElasticIsotropic".
   * 
   * @param elast The modulus of elasticity.
   * @param ni The Poisson's ratio.
   * @param alpha The proportionality coefficient among strain and stress
   *          antisymmetric tensors.
   * @param eta The proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors.
   * @param lf The characteristic length of the Material to the bending.
   * @param lt The characteristic length of the Material to the torsion.
   */
  public PolarLinearElasticIsotropic(double elast, double ni, double alpha, double eta, double lf, double lt) {
    super();
    this.setLabel("PolarLinearElasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(11));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
    this.setMaterialValues(Material.SHEAR_MODULUS, this.getShearModulus());
  }

  /**
   * Constructs a Polar Linear Elastic Isotropic Material and sets its label to
   * "PolarLinearElasticIsotropic".
   * 
   * @param elast The modulus of elasticity.
   * @param shearmod The shear modulus.
   * @param ni The Poisson's ratio.
   * @param alpha The proportionality coefficient among strain and stress
   *          antisymmetric tensors.
   * @param eta The proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors.
   * @param lf The characteristic length of the Material to the bending.
   * @param lt The characteristic length of the Material to the torsion.
   */
  public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double alpha, double eta, double lf,
      double lt) {
    this.setLabel("PolarLinearElasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(11));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
  }

  /**
   * Constructs a Polar Linear Elastic Isotropic Material and sets its label to
   * "PolarLinearElasticIsotropic".
   * 
   * @param elast The modulus of elasticity.
   * @param shearmod The shear modulus.
   * @param ni The Poisson's ratio.
   * @param thermalcoeff The coefficient of thermal expansion.
   * @param alpha The proportionality coefficient among strain and stress
   *          antisymmetric tensors.
   * @param eta The proportionality coefficient among strain and couple-stress
   *          antisymmetric tensors.
   * @param lf The characteristic length of the Material to the bending.
   * @param lt The characteristic length of the Material to the torsion.
   */
  public PolarLinearElasticIsotropic(double elast, double shearmod, double ni, double thermalcoeff, double alpha,
      double eta, double lf, double lt) {
    this.setLabel("PolarLinearElasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(11));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {

    /*
     * Returns the 6 x 6 matrix of material values
     * 
     * | E v v Lt eta eta | | v E v eta Lt eta | | v v E eta eta Lf | | Lf alpha
     * alpha G 0 0 | | alpha Lf alpha 0 G 0 | | alpha alpha Lf 0 0 G |
     */

    double elasticity = 0.0;
    double poisson = 0.0;
    double shearModulus = 0.0;
    double bendingLength = 0.0;
    double alpha = 0.0;
    double torsionLength = 0.0;
    double eta = 0.0;

    if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
      elasticity = this.getMaterialValues(Material.ELASTICITY);
    }

    if (this.getMaterialValues().containsKey(Material.POISSON)) {
      poisson = this.getMaterialValues(Material.POISSON);
    }

    if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
    } else {
      shearModulus = this.getShearModulus();
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_BENDING)) {
      bendingLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ALPHA)) {
      alpha = this.getMaterialValues(MicromorphicMaterial.ALPHA);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.LENGTH_TORSION)) {
      torsionLength = this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION);
    }

    if (this.getMaterialValues().containsKey(MicromorphicMaterial.ETA)) {
      eta = this.getMaterialValues(MicromorphicMaterial.ETA);
    }

    IMatrix pt = new IMatrix(6, 6);

    pt.setElement(0, 0, elasticity);
    pt.setElement(0, 1, poisson);
    pt.setElement(0, 2, poisson);
    pt.setElement(0, 3, bendingLength);
    pt.setElement(0, 4, eta);
    pt.setElement(0, 5, eta);

    pt.setElement(1, 0, poisson);
    pt.setElement(1, 1, elasticity);
    pt.setElement(1, 2, poisson);
    pt.setElement(1, 3, eta);
    pt.setElement(1, 4, torsionLength);
    pt.setElement(1, 5, eta);

    pt.setElement(2, 0, poisson);
    pt.setElement(2, 1, poisson);
    pt.setElement(2, 2, elasticity);
    pt.setElement(2, 3, eta);
    pt.setElement(2, 4, eta);
    pt.setElement(2, 5, torsionLength);

    pt.setElement(3, 0, bendingLength);
    pt.setElement(3, 1, alpha);
    pt.setElement(3, 2, alpha);
    pt.setElement(3, 3, shearModulus);

    pt.setElement(4, 0, alpha);
    pt.setElement(4, 1, bendingLength);
    pt.setElement(4, 2, alpha);
    pt.setElement(4, 4, shearModulus);

    pt.setElement(5, 0, alpha);
    pt.setElement(5, 1, alpha);
    pt.setElement(5, 2, bendingLength);
    pt.setElement(5, 5, shearModulus);

    return pt;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = this.getPt();
    return pt;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix pt = this.getPt();
    return pt;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new LinearElasticConstModel());
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel cm, AnalysisModel am) {
    if (cm instanceof LinearElasticConstModel && am instanceof PolarPlane) {
      return true;
    }
    return false;
  }

}
