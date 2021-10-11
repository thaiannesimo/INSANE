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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.material.cohesivelaw.CohesiveLaw;
import br.ufmg.dees.insane.util.documentation.Documentable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing LinearElasticIsotropic.
 * 
 * @author Natalia
 * @since 23/03/2021, last version 30/03/2021
 */
public class CohesiveMaterial extends Material implements Serializable, Documentable {

  private static final long serialVersionUID = 1L;

  /** The cohesive area of this Material. */
  public static final String AF = "AF";
  
  private CohesiveLaw cohesiveLawI;
  private CohesiveLaw cohesiveLawII;

  /**
   * 
   * 
   */
  public CohesiveMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));

  }

  /**
   * Constructs a Linear Elastic Isotropic Material and sets its label to
   * "LinearElasticIsotropic", its elasticity modulus to elast, its poisson
   * ratio to ni, its shear modulus to shearmod, its SHEAR_FACTOR and its
   * THERMAL_COEFF.
   * 
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param shearfactor shearfactor
   * @param thermalcoeff thermalcoeff
   * @param density density
   */
  public CohesiveMaterial(double elast, double shearmod, double ni, double ft) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(Material.E0, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(CohesiveMaterial.F_T, ft);
    // this.setMaterialValues(BrittleMaterial.K_R, kr);
  }

  // @Override
  // public IMatrix getPt() {
  // // Checking if the values are set
  // // Some problems do not require all material attributes to be set
  // // Ex.: A PlaneTruss needs only the elasticity
  // double elasticity = 0;
  // double poisson = 0;
  // double shearModulus = 0;
  //
  // if (this.getMaterialValues().containsKey(Material.E0)) {
  // elasticity = this.getMaterialValues(Material.E0);
  // }
  //
  // if (this.getMaterialValues().containsKey(Material.POISSON)) {
  // poisson = this.getMaterialValues(Material.POISSON);
  // }
  //
  // if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
  // shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
  // } else {
  // shearModulus = elasticity / (2.0 * (1.0 + poisson));
  // }
  //
  // IMatrix pt = new IMatrix(6, 6);
  // pt.setElement(0, 0, elasticity);
  // pt.setElement(0, 1, poisson);
  // pt.setElement(0, 2, poisson);
  // pt.setElement(1, 0, poisson);
  // pt.setElement(1, 1, elasticity);
  // pt.setElement(1, 2, poisson);
  // pt.setElement(2, 0, poisson);
  // pt.setElement(2, 1, poisson);
  // pt.setElement(2, 2, elasticity);
  // pt.setElement(3, 3, shearModulus);
  // pt.setElement(4, 4, shearModulus);
  // pt.setElement(5, 5, shearModulus);
  //
  // return pt;
  // }

  public IMatrix getPt() {
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, this.getCohesiveLawI().getTangentModulus(0.0));
    return null;

  }

  // @Override
  // public IMatrix getPt(IMatrix e) {
  // return this.getPt();
  // }

  public IMatrix getPt(double w) {
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, this.getCohesiveLawI().getTangentModulus(w));
    // pt.setElement(1, 1, this.getLawY().getTangentModulus(e.getElement(1,
    // 1)));
    // pt.setElement(2, 2, this.getLawZ().getTangentModulus(e.getElement(2,
    // 2)));
    return pt;
  }

  public IMatrix getPs(double w) {
    IMatrix ps = new IMatrix(3, 3);
    ps.setElement(0, 0, this.getCohesiveLawI().getSecantModulus(w));
    // ps.setElement(0, 0, this.getLawX().getSecantModulus(e.getElement(0, 0)));
    // ps.setElement(1, 1, this.getLawY().getSecantModulus(e.getElement(1, 1)));
    // ps.setElement(2, 2, this.getLawZ().getSecantModulus(e.getElement(2, 2)));
    return ps;
  }
  // @Override
  // public IMatrix getPs(IMatrix e) {
  // return this.getPt();
  // }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  public CohesiveLaw getCohesiveLawI() {
    return cohesiveLawI;
  }

  public void setCohesiveLawI(CohesiveLaw cohesiveLaw) {
    this.cohesiveLawI = cohesiveLaw;
  }

  public CohesiveLaw getCohesiveLawII() {
    return cohesiveLawII;
  }

  public void setCohesiveLawII(CohesiveLaw cohesiveLawII) {
    this.cohesiveLawII = cohesiveLawII;
  }

}