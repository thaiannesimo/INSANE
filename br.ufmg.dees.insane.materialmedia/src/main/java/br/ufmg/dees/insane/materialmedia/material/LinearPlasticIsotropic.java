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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.HashMap;

/**
 * A class representing linear-perfectlyplastic stress-strain law.
 * 
 * @author Marcos Fonseca, Flavio Fonseca, Jamile Fuina, Samuel Silva Penna
 * @since 13/06/2005, last modified may 2019
 */
public class LinearPlasticIsotropic extends Steel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The zero value of this Material. */
  private static final double ZERO = 0.0001;

  /**
   * Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic" and its shear factor
   * to 1.
   */
  public LinearPlasticIsotropic() {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, 210000.0);
    this.setMaterialValues(Material.SHEAR_MODULUS, 87500.0);
    this.setMaterialValues(Material.POISSON, 0.2);
    this.setMaterialValues(Steel.YIELDING, 500.0);
    this.setMaterialValues(Steel.EPSILON_MAX, 0.01);
    this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
  }

  /**
   * Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity
   * modulus to elast, its poisson ratio to ni and its shear modulus to shearmod and its shear factor to 1.
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param fy fy
   */
  public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy) {
    String label = this.getClass().getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Steel.YIELDING, fy);
    this.setMaterialValues(Steel.EPSILON_MAX, 1.0);
    this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
  }

  /**
   * Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity
   * modulus to elast, its poisson ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF and SHEAR_FACTOR.
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param fy fy
   * @param shearfactor shearfactor
   */
  public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double shearfactor) {
    this.setLabel("LinearPlasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(5));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Steel.YIELDING, fy);
    this.setMaterialValues(Steel.EPSILON_MAX, 1.0);
    this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
  }

  /**
   * Constructs a Linear Plastic Isotropic Material and sets its type to "LinearPlasticIsotropic", its elasticity
   * modulus to elast, its poisson ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF and SHEAR_FACTOR.
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param fy fy
   * @param thermalcoeff thermalcoeff
   * @param shearfactor shearfactor
   */
  public LinearPlasticIsotropic(double elast, double shearmod, double ni, double fy, double thermalcoeff, double shearfactor) {
    this.setLabel("LinearPlasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(5));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Steel.YIELDING, fy);
    this.setMaterialValues(Steel.EPSILON_MAX, 1.0);
    this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
    this.setMaterialValues(Material.SHEAR_FACTOR, shearfactor);
  }

  @Override
  public IMatrix getPt() {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 1, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 2, this.getMaterialValues(Material.ELASTICITY).doubleValue());
    pt.setElement(3, 3, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(4, 4, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(5, 5, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    return pt;
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, getPt11(e.getElement(0, 0)));
    pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 1, getPt11(e.getElement(0, 0)));
    pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 2, getPt11(e.getElement(0, 0)));
    pt.setElement(3, 3, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(4, 4, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(5, 5, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    return pt;
  }

  /**
   * getPt11.
   * @param e11 e11
   * @return pt11
   */
  private double getPt11(double e11) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();
    if (Math.abs(e11) <= eMax) {
      if (e11 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = ZERO;
      }
      if (e11 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e11 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e11 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = ZERO;
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, getPs11(e.getElement(0, 0)));
    pt.setElement(0, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(0, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(1, 1, getPs11(e.getElement(1, 1)));
    pt.setElement(1, 2, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 0, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 1, this.getMaterialValues(Material.POISSON).doubleValue());
    pt.setElement(2, 2, getPs11(e.getElement(2, 2)));
    pt.setElement(3, 3, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(4, 4, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(5, 5, this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue());
    pt.setElement(3, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(3, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(4, 5, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 3, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    pt.setElement(5, 4, this.getMaterialValues(Material.SHEAR_FACTOR).doubleValue());
    return pt;
  }

  /**
   * getPs11.
   * @param e11 e11
   * @return ps11
   */
  private double getPs11(double e11) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();
    if (Math.abs(e11) <= eMax) {
      if (e11 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.YIELDING).doubleValue() / e11;
      }
      if (e11 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()
          & e11 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e11 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.YIELDING).doubleValue() / -e11;
      }
    } else {
      x = 0.0;
    }
    
   
    return x;
  }

  @Override
  public double getDamage(double eps) {
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double fy = this.getMaterialValues(Steel.YIELDING).doubleValue();
    double ey = fy / e0;
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();    
    
    if (Math.abs(eps) <= eMax) {
      if (eps > ey) {
        x = 1.0 - fy / (e0 * eps);
      }
      if (eps >= -ey & eps <= ey) {
        x = 0.0;
      }
      if (eps < -ey) {
        x = 1.0 - fy / (e0 * (-eps));
      }
    } else {
      x = 1.0;
    }
    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double fy = this.getMaterialValues(Steel.YIELDING).doubleValue();
    double ey = fy / e0;
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();
    
    if (Math.abs(eps) <= eMax) {
      if (eps > ey) {
        x = fy / (e0 * eps * eps);
      }
      if (eps >= -ey & eps <= ey) {
        x = 0.0;
      }
      if (eps < -ey) {
        x = fy / (e0 * eps * eps);
      }
      if (Math.abs(x) < ZERO) {
        x = ZERO;
      }

    } else {
      x = 1.0;
    }
    return x;
  }

}