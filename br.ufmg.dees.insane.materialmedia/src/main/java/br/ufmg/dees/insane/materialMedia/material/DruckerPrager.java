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
import br.ufmg.dees.insane.materialMedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.VonMisesConstModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.filter.SLFEPCMDruckerPrager;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Material's Drucker Prager.
 * 
 * @author Danilo Bento Oliveira
 * @since 25/03/2015
 * @version
 */
public class DruckerPrager extends ElastoPlasticMaterial {

  private static final long serialVersionUID = 1L;

  public static final String FRICTIONAL_ANGLE = "FRICTIONAL_ANGLE";

  public static final String DILATANCY_ANGLE = "DILATANCY_ANGLE";

  public static final String MOHR_COULOMB_APROX = "MOHR_COULOMB_APROX";

  /**
   * Constructs a Drucker Prager Material and sets its type to "DruckerPrager".
   */
  public DruckerPrager() {
    this.setLabel("DruckerPrager");
    this.setMaterialValues(new HashMap<String, Double>(7));
  }

  /**
   * Constructs a Drucker-Prager Material and sets its type to "DruckerPrager",
   * its elasticity modulus to elast, its poisson ratio to ni, its yielding
   * stress to fy and its hardening modulus to hardening.
   * 
   * @param elast elast
   * @param hardening hardening
   * @param ni ni
   * @param fy fy
   * @param frictional frictional
   * @param dilatancy dilatancy
   */
  public DruckerPrager(double elast, double hardening, double ni, double fy, double frictional, double dilatancy,
      double aprox) {
    this.setLabel("DruckerPrager");
    this.setMaterialValues(new HashMap<String, Double>(6));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(DruckerPrager.FRICTIONAL_ANGLE, frictional);
    this.setMaterialValues(DruckerPrager.DILATANCY_ANGLE, dilatancy);
    this.setMaterialValues(DruckerPrager.MOHR_COULOMB_APROX, aprox);
    this.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, hardening);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(ElastoPlasticMaterial.YIELDING, fy);
  }

  /**
   * Constructs a Von Mises Material and sets its type to "DruckerPrager", its
   * elasticity modulus to elast, its poisson ratio to ni, its yielding stress
   * to fy Kinematic Hardening to mixed hardening and its hardening modulus to
   * hardening.
   * 
   * @param elast elast
   * @param hardening hardening
   * @param kinematichardening kinematichardening
   * @param ni ni
   * @param fy fy
   * @param frictional frictional
   * @param dilatancy dilatancy
   */
  public DruckerPrager(double elast, double hardening, double kinematichardening, double ni, double fy,
      double frictional, double dilatancy, double aprox) {
    this.setLabel("DruckerPrager");
    this.setMaterialValues(new HashMap<String, Double>(8));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(DruckerPrager.FRICTIONAL_ANGLE, frictional);
    this.setMaterialValues(DruckerPrager.DILATANCY_ANGLE, dilatancy);
    this.setMaterialValues(DruckerPrager.MOHR_COULOMB_APROX, aprox);
    this.setMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS, hardening);
    this.setMaterialValues(ElastoPlasticMaterial.KINEMATIC_HARDENING_MODULUS, kinematichardening);
    this.setMaterialValues(Material.POISSON, ni);
    this.setMaterialValues(ElastoPlasticMaterial.YIELDING, fy);
  }

  /** {@inheritDoc} */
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
   * 
   * @param e11 e11
   * @return pt11
   */
  private double getPt11(double e11) {
    double x = 0;
    if (e11 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    if (e11 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e11 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e11 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    return x;
  }

  /**
   * 
   * @param e12 e12
   * @return pt12
   */
  private double getPt12(double e12) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e13 e13
   * @return pt13
   */
  private double getPt13(double e13) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e21 e21
   * @return pt21
   */
  private double getPt21(double e21) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e22 e22
   * @return pt22
   */
  private double getPt22(double e22) {
    double x = 0;
    if (e22 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    if (e22 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e22 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e22 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    return x;
  }

  /**
   * 
   * @param e23 e23
   * @return pt23
   */
  private double getPt23(double e23) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e31 e31
   * @return pt31
   */
  private double getPt31(double e31) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e32 e32
   * @return pt32
   */
  private double getPt32(double e32) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e33 e33
   * @return pt33
   */
  private double getPt33(double e33) {
    double x = 0;
    if (e33 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    if (e33 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e33 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e33 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue();
    }
    return x;
  }

  /**
   * 
   * @param e44 e44
   * @return pt44
   */
  private double getPt44(double e44) {
    return this.getShearModulus();
  }

  /**
   * 
   * @param e55 e55
   * @return pt55
   */
  private double getPt55(double e55) {
    return this.getShearModulus();
  }

  /**
   * 
   * @param e66 e66
   * @return pt66
   */
  private double getPt66(double e66) {
    return this.getShearModulus();
  }

  /** {@inheritDoc} */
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
   * 
   * @param e11 e11
   * @return ps11
   */
  private double getPs11(double e11) {
    double x = 0;
    if (e11 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (e11 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / e11;
    }
    if (e11 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e11 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e11 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (-e11 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / -e11;
    }
    return x;
  }

  /**
   * 
   * @param e12 e12
   * @return ps12
   */
  private double getPs12(double e12) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e13 e13
   * @return ps13
   */
  private double getPs13(double e13) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e21 e21
   * @return ps21
   */
  private double getPs21(double e21) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e22 e22
   * @return ps22
   */
  private double getPs22(double e22) {
    double x = 0;
    if (e22 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (e22 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / e22;
    }
    if (e22 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e22 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e22 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (e22 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / e22;
    }
    return x;
  }

  /**
   * 
   * @param e23 e23
   * @return ps23
   */
  private double getPs23(double e23) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e31 e31
   * @return ps31
   */
  private double getPs31(double e31) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e32 e32
   * @return ps32
   */
  private double getPs32(double e32) {
    return this.getMaterialValues(DruckerPrager.POISSON).doubleValue();
  }

  /**
   * 
   * @param e33 e33
   * @return ps33
   */
  private double getPs33(double e33) {
    double x = 0;
    if (e33 > this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (e33 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / e33;
    }
    if (e33 >= -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()
        & e33 <= this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
            / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue();
    }
    if (e33 < -this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
        / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()) {
      x = (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
          + (this.getMaterialValues(ElastoPlasticMaterial.HARDENING_MODULUS).doubleValue()
              * (e33 - (this.getMaterialValues(ElastoPlasticMaterial.YIELDING).doubleValue()
                  / this.getMaterialValues(DruckerPrager.ELASTICITY).doubleValue()))))
          / e33;
    }
    return x;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new VonMisesConstModel());
    return al;

  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof VonMisesConstModel) {
      return true;
    } else if (a instanceof UCMSingleLoadingFunction) {
      if (((UCMSingleLoadingFunction) a).getFilter() instanceof SLFEPCMDruckerPrager) {
        return true;
      }
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public double getBulkModulus() { // Bulk Modulus - M�dulo Volum�trico
    return 0;
  }
}
