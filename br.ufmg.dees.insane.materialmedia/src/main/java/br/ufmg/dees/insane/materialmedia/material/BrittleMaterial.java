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
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlaneStrain;
import br.ufmg.dees.insane.analysismodel.MicromorphicMediaPlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.util.documentation.Documentable;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing LinearElasticIsotropic.
 * @author Marcos Fonseca, Flavio Fonseca, Jamile Fuina
 * @since 04/05/2005, last modified June 2008
 */
public class BrittleMaterial extends LinearMaterial implements Serializable, Documentable {

  private static final long serialVersionUID = 1L;
  
  /**
   * 
   * 
   */
  public BrittleMaterial() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
  }

  /**
   * Constructs a Linear Elastic Isotropic Material and sets its label to "LinearElasticIsotropic", its elasticity
   * modulus to elast, its poisson ratio to ni, its shear modulus to shearmod, its SHEAR_FACTOR and its THERMAL_COEFF.
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param shearfactor shearfactor
   * @param thermalcoeff thermalcoeff
   * @param density density
   */
  public BrittleMaterial(double elast, double shearmod, double ni, double shearfactor, double thermalcoeff, double density, double ft) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
    this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
    this.setMaterialValues(Material.DENSITY, density);
    this.setMaterialValues(Material.F_T, ft);
  }

  @Override
  public IMatrix getPt() {
    // Checking if the values are set
    // Some problems do not require all material attributes to be set
    // Ex.: A PlaneTruss needs only the elasticity
    double elasticity = 0;
    double poisson = 0;
    double shearModulus = 0;
    double shearFactor = 0;
    if (this.getMaterialValues().containsKey(Material.ELASTICITY)) {
      elasticity = this.getMaterialValues(Material.ELASTICITY);
    }

    if (this.getMaterialValues().containsKey(Material.POISSON)) {
      poisson = this.getMaterialValues(Material.POISSON);
    }

    if (this.getMaterialValues().containsKey(Material.SHEAR_MODULUS)) {
      shearModulus = this.getMaterialValues(Material.SHEAR_MODULUS);
    } else {
      shearModulus = elasticity / (2.0 * (1.0 + poisson));
    }

    if (this.getMaterialValues().containsKey(Material.SHEAR_FACTOR)) {
      shearFactor = this.getMaterialValues(Material.SHEAR_FACTOR);
    }
    if (this.getMaterialValues().containsKey(Material.F_T)) {
      shearFactor = this.getMaterialValues(Material.F_T);
    }
    
    
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, elasticity);
    pt.setElement(0, 1, poisson);
    pt.setElement(0, 2, poisson);
    pt.setElement(1, 0, poisson);
    pt.setElement(1, 1, elasticity);
    pt.setElement(1, 2, poisson);
    pt.setElement(2, 0, poisson);
    pt.setElement(2, 1, poisson);
    pt.setElement(2, 2, elasticity);
    pt.setElement(3, 3, shearModulus);
    pt.setElement(4, 4, shearModulus);
    pt.setElement(5, 5, shearModulus);
    pt.setElement(3, 4, shearFactor);
    pt.setElement(3, 5, shearFactor);
    pt.setElement(4, 3, shearFactor);
    pt.setElement(4, 5, shearFactor);
    pt.setElement(5, 3, shearFactor);
    pt.setElement(5, 4, shearFactor);
    return pt;
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    return this.getPt();
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    return this.getPt();
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    HashMap<String, Double> materialValues = new HashMap<String, Double>();
    if (am instanceof PlaneFrame) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof PlaneTruss) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof Beam) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof Grid) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.SHEAR_MODULUS, this.getMaterialValues(Material.SHEAR_MODULUS));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof SpaceFrame) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.SHEAR_MODULUS, this.getMaterialValues(Material.SHEAR_MODULUS));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof SpaceTruss) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof PlaneStress) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      materialValues.put(Material.F_T, this.getMaterialValues(Material.F_T));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof PlaneStrain) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      materialValues.put(Material.F_T, this.getMaterialValues(Material.F_T));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof Axisymmetric) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof MicromorphicMediaPlaneStress) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else if (am instanceof MicromorphicMediaPlaneStrain) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    }  else if (am instanceof ReissnerMindlinPlate) {
      materialValues.put(Material.ELASTICITY, this.getMaterialValues(Material.ELASTICITY));
      materialValues.put(Material.POISSON, this.getMaterialValues(Material.POISSON));
      // materialValues.put(Material.THERMAL_COEFF, this.getMaterialValues(Material.THERMAL_COEFF));
      // materialValues.put(Material.SHEAR_FACTOR,
      // this.getMaterialValues(Material.SHEAR_FACTOR));
      // materialValues.put(Material.DENSITY,
      // this.getMaterialValues(Material.DENSITY));
    } else {
      materialValues = this.getMaterialValues();
    }
    return materialValues;
  }

}