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
 * A class representing BilinearPlasticIsotropic. Its possible to set a
 * hardening/softening of the material
 * 
 * @author Marcos Fonseca, Flavio Fonseca, Jamile Fuina, Samuel Silva Penna
 * @since 13/06/2005, last modified may 2019
 */
public class BilinearPlasticIsotropic extends Steel implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Bilinear Plastic Isotropic Material and sets its type to
   * "BilinearPlasticIsotropic".
   */
  public BilinearPlasticIsotropic() {
    String label = BilinearPlasticIsotropic.class.getSimpleName();
    this.setLabel(label);
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, 210000.0);
    this.setMaterialValues(Steel.HARDENING, 0.0);
    this.setMaterialValues(Material.SHEAR_MODULUS, 87500.0);
    this.setMaterialValues(Material.POISSON, 0.2);
    this.setMaterialValues(Steel.YIELDING, 500.0);
    this.setMaterialValues(Steel.EPSILON_MAX, 0.01);
    this.setMaterialValues(Material.SHEAR_FACTOR, 1.0);
  }

  /**
   * Constructs a Bilinear Plastic Isotropic Material and sets its type to
   * "BilinearPlasticIsotropic", its elasticity modulus to elast, its poisson
   * ratio to ni and its shear modulus to shearmod.
   * 
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param fy fy
   */
  public BilinearPlasticIsotropic(double elast, double hard, double shearmod, double ni, double fy) {
    this.setLabel("BilinearPlasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(4));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Steel.HARDENING, hard);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Steel.YIELDING, fy);
    this.setMaterialValues(Steel.EPSILON_MAX, 1.0);
  }

  /**
   * Constructs a Bilinear Plastic Isotropic Material and sets its type to
   * "BilinearPlasticIsotropic", its elasticity modulus to elast, its poisson
   * ratio to ni, its shear modulus to shearmod and its THERMAL_COEFF.
   * 
   * @param elast elast
   * @param shearmod shearmod
   * @param ni ni
   * @param fy fy
   * @param thermalcoeff thermalcoeff
   */
  public BilinearPlasticIsotropic(double elast, double hard, double shearmod, double ni, double fy, double thermalcoeff) {
    this.setLabel("BilinearPlasticIsotropic");
    this.setMaterialValues(new HashMap<String, Double>(5));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Steel.HARDENING, hard);
    this.setMaterialValues(Material.SHEAR_MODULUS, shearmod);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(Steel.YIELDING, fy);
    this.setMaterialValues(Steel.EPSILON_MAX, 1.0);
    this.setMaterialValues(Material.THERMAL_COEFF, thermalcoeff);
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
    return pt;
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, getPt11(e.getElement(0, 0)));
    pt.setElement(0, 1, getPt12(e.getElement(0, 1)));
    pt.setElement(0, 2, getPt13(e.getElement(0, 2)));
    pt.setElement(1, 0, getPt21(e.getElement(1, 0)));
    pt.setElement(1, 1, getPt22(e.getElement(1, 1)));
    pt.setElement(1, 2, getPt23(e.getElement(1, 2)));
    pt.setElement(2, 0, getPt31(e.getElement(2, 0)));
    pt.setElement(2, 1, getPt32(e.getElement(2, 1)));
    pt.setElement(2, 2, getPt33(e.getElement(2, 2)));
    pt.setElement(3, 3, getPt44(e.getElement(0, 1)));
    pt.setElement(4, 4, getPt55(e.getElement(0, 2)));
    pt.setElement(5, 5, getPt66(e.getElement(1, 2)));
    return pt;
  }

  /**
   * getPt11.
   * 
   * @param e11 e11
   * @return Pe11
   */
  private double getPt11(double e11) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e11) <= eMax) {
      if (e11 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
      if (e11 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e11 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e11 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  /**
   * getPt12.
   * 
   * @param e12 e12
   * @return Pt12
   */
  private double getPt12(double e12) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt13.
   * 
   * @param e13 e13
   * @return Pt13
   */
  private double getPt13(double e13) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt21.
   * 
   * @param e21 e21
   * @return 21
   */
  private double getPt21(double e21) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt22.
   * 
   * @param e22 e22
   * @return Pt22
   */
  private double getPt22(double e22) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e22) <= eMax) {
      if (e22 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
      if (e22 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e22 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e22 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
    } else {
      x = 0;
    }
    return x;
  }

  /**
   * getPt23.
   * 
   * @param e23 e23
   * @return Pt23
   */
  private double getPt23(double e23) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt31.
   * 
   * @param e31 e31
   * @return Pt31
   */
  private double getPt31(double e31) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt32.
   * 
   * @param e32 e31
   * @return Pt32
   */
  private double getPt32(double e32) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPt33.
   * 
   * @param e33 e33
   * @return Pt33
   */
  private double getPt33(double e33) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e33) <= eMax) {
      if (e33 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
      if (e33 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e33 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e33 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Steel.HARDENING).doubleValue();
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  /**
   * getPt44.
   * 
   * @param e44 e44
   * @return Pt44
   */
  private double getPt44(double e44) {
    return this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
  }

  /**
   * getPt55.
   * 
   * @param e55 e55
   * @return Pt55
   */
  private double getPt55(double e55) {
    return this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
  }

  /**
   * getPt66.
   * 
   * @param e66 e66
   * @return Pt66
   */
  private double getPt66(double e66) {
    return this.getMaterialValues(Material.SHEAR_MODULUS).doubleValue();
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, getPs11(e.getElement(0, 0)));
    pt.setElement(0, 1, getPs12(e.getElement(0, 1)));
    pt.setElement(0, 2, getPs13(e.getElement(0, 2)));
    pt.setElement(1, 0, getPs21(e.getElement(1, 0)));
    pt.setElement(1, 1, getPs22(e.getElement(1, 1)));
    pt.setElement(1, 2, getPs23(e.getElement(1, 2)));
    pt.setElement(2, 0, getPs31(e.getElement(2, 0)));
    pt.setElement(2, 1, getPs32(e.getElement(2, 1)));
    pt.setElement(2, 2, getPs33(e.getElement(2, 2)));
    pt.setElement(3, 3, getPt44(e.getElement(0, 1)));
    pt.setElement(4, 4, getPt55(e.getElement(0, 2)));
    pt.setElement(5, 5, getPt66(e.getElement(1, 2)));
    return pt;
  }

  /**
   * getPs11.
   * 
   * @param e11 e11
   * @return Ps11
   */
  private double getPs11(double e11) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e11) <= eMax) {
      if (e11 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e11 - this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e11;
      }
      if (e11 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e11 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e11 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (-this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e11 + this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e11;
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  /**
   * getPs12.
   * 
   * @param e12 e12
   * @return Ps12
   */
  private double getPs12(double e12) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs13.
   * 
   * @param e13 e13
   * @return Ps13
   */
  private double getPs13(double e13) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs21.
   * 
   * @param e21 e21
   * @return Ps21
   */
  private double getPs21(double e21) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs22.
   * 
   * @param e22 e22
   * @return Ps22
   */
  private double getPs22(double e22) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e22) <= eMax) {
      if (e22 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e22 - this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e22;
      }
      if (e22 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e22 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e22 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (-this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e22 + this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e22;
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  /**
   * getPs23.
   * 
   * @param e23 e23
   * @return Ps23
   */
  private double getPs23(double e23) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs31.
   * 
   * @param e31 e31
   * @return Ps31
   */
  private double getPs31(double e31) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs32.
   * 
   * @param e32 e31
   * @return Ps32
   */
  private double getPs32(double e32) {
    return this.getMaterialValues(Material.POISSON).doubleValue();
  }

  /**
   * getPs33.
   * 
   * @param e33 e33
   * @return Ps33
   */
  private double getPs33(double e33) {
    double x = 0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(e33) <= eMax) {
      if (e33 > this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e33 - this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e33;
      }
      if (e33 >= -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue() & e33 <= this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = this.getMaterialValues(Material.ELASTICITY).doubleValue();
      }
      if (e33 < -this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue()) {
        x = (-this.getMaterialValues(Steel.YIELDING).doubleValue() + this.getMaterialValues(Steel.HARDENING).doubleValue() * (e33 + this.getMaterialValues(Steel.YIELDING).doubleValue() / this.getMaterialValues(Material.ELASTICITY).doubleValue())) / e33;
      }
    } else {
      x = 0.0;
    }
    return x;
  }

  @Override
  public double getDamage(double eps) {
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double h = this.getMaterialValues(Steel.HARDENING).doubleValue();
    double fy = this.getMaterialValues(Steel.YIELDING).doubleValue();
    double ey = fy / e0;
    double x = 0.0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(eps) <= eMax) {
      if (eps > ey) {
        x = 1.0 - ((1.0 / (e0 * eps)) * (fy + h * (eps - ey)));
      }
      if (eps >= -ey & eps <= ey) {
        x = 0.0;
      }
      if (eps < -ey) {
        x = 1.0 - ((1.0 / (e0 * (-eps))) * (fy + h * ((-eps) - ey)));
      }
    } else {
      x = 1.0;
    }
    return x;
  }

  @Override
  public double getInelasticModulus(double eps) {
    double e0 = this.getMaterialValues(Material.ELASTICITY).doubleValue();
    double h = this.getMaterialValues(Steel.HARDENING).doubleValue();
    double fy = this.getMaterialValues(Steel.YIELDING).doubleValue();
    double ey = fy / e0;
    double x = 0.0;
    double eMax = this.getMaterialValues(Steel.EPSILON_MAX).doubleValue();

    if (Math.abs(eps) <= eMax) {
      if (eps > ey) {
        x = ((fy + h * (eps - ey)) / e0 * eps * eps) - (h / (e0 * eps));
      }
      if (eps >= -ey & eps <= ey) {
        x = 0.0;
      }
      if (eps < -ey) {
        x = ((fy + h * ((-eps) - ey)) / e0 * (-eps) * (-eps)) - h / (e0 * (-eps));
      }
    } else {
      x = 1.0;
    }
    return x;
  }

}