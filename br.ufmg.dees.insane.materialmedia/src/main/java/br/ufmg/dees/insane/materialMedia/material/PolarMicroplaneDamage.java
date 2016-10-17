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
import br.ufmg.dees.insane.materialMedia.constitutivemodel.MicroplaneConstModelMicropolar;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.MicroplaneConstModelMicropolarSimo;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.MicroplaneConstModelMicropolarVree;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a microplane damage material to the micropolar
 * continuum.
 * 
 * @author Jamile Fuina
 * @since 04/08/2008
 */
public class PolarMicroplaneDamage extends Material implements MicromorphicMaterial {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */
  /**
   * Parameter that represents the maximum possible degradation related with the
   * deriving strain of the translatory motions.
   */
  public static final String ALFA_STRAIN = "ALFA_STRAIN";

  /**
   * Parameter that represents the maximum possible degradation related with the
   * micropolar rotations.
   */
  public static final String ALFA_CURVATURE = "ALFA_CURVATURE";

  /**
   * Parameter that governs the shape of the softening branch related with the
   * deriving strain of the translatory motions.
   */
  public static final String BETA_STRAIN = "BETA_STRAIN";

  /**
   * Parameter that governs the shape of the softening branch related with the
   * micropolar rotations.
   */
  public static final String BETA_CURVATURE = "BETA_CURVATURE";

  /**
   * Parameter that represents the damage threshold related with the deriving
   * strain of the translatory motions.
   */
  public static final String KO_STRAIN = "KO_STRAIN";

  /**
   * Parameter that represents the damage threshold related with the micropolar
   * rotations.
   */
  public static final String KO_CURVATURE = "KO_CURVATURE";

  /**
   * Constructs a material with the micropolar continuum used in the microplane
   * damage constitutive model.
   */
  public PolarMicroplaneDamage() {
    this.setLabel("PolarMicroplaneDamage");
    this.setMaterialValues(new HashMap<String, Double>(30));
  }

  /**
   * Constructs a material with the microstretch continuum used in the
   * microplane damage constitutive model.
   * 
   * @param elast The modulus of elasticity of this Material.
   * @param nu The modulus of Poisson of this Material.
   * @param alpha The proportionality coefficient among strain and stress
   *          skew-symmetric tensors.
   * @param eta The proportionality coefficient among strain and couple-stress
   *          skew-symmetric tensors.
   * @param lf The characteristic length of the Material to the bending.
   * @param lt The characteristic length of the Material to the torsion.
   * @param alfaStrain Parameter that represents the maximum possible
   *          degradation related with the deriving strain of the translatory
   *          motions.
   * @param alfaCurvature Parameter that represents the maximum possible
   *          degradation elated with the micropolar rotations.
   * @param betaStrain Parameter that governs the shape of the softening branch
   *          related with the deriving strain of the translatory motions.
   * @param betaCurvature Parameter that governs the shape of the softening
   *          branch related with the micropolar rotations.
   * @param koStrain Parameter that represents the damage threshold related with
   *          the deriving strain of the translatory motions.
   * @param koCurvature Parameter that represents the damage threshold related
   *          with the micropolar rotations.
   */
  public PolarMicroplaneDamage(double elast, double nu, double alpha, double alfaStrain, double alfaCurvature,
      double eta, double lf, double lt, double betaStrain, double betaCurvature, double koStrain, double koCurvature) {
    this.setLabel("PolarMicroplaneDamage");
    this.setMaterialValues(new HashMap<String, Double>(30));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(Material.POISSON, nu);
    this.setMaterialValues(MicromorphicMaterial.ALPHA, alpha);
    this.setMaterialValues(MicromorphicMaterial.ETA, eta);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_BENDING, lf);
    this.setMaterialValues(MicromorphicMaterial.LENGTH_TORSION, lt);
    this.setMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN, alfaStrain);
    this.setMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE, alfaCurvature);
    this.setMaterialValues(PolarMicroplaneDamage.BETA_STRAIN, betaStrain);
    this.setMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE, betaCurvature);
    this.setMaterialValues(PolarMicroplaneDamage.KO_STRAIN, koStrain);
    this.setMaterialValues(PolarMicroplaneDamage.KO_CURVATURE, koCurvature);
  }

  /**
   * Returns the volumetric elasticity modulus in the normal direction to the
   * microplane related with the translatory motions .
   * 
   * @return the volumetric elasticity modulus in the normal direction to the
   *         microplane related with the translatory motions .
   */
  public double getEvu() {
    double lambda = (this.getMaterialValues(Material.ELASTICITY) * this.getMaterialValues(Material.POISSON))
        / ((1.0 - 2.0 * this.getMaterialValues(Material.POISSON)) * (1.0 + this.getMaterialValues(Material.POISSON)));
    double g = this.getShearModulus();
    double evu = (3.0 * lambda) + (2.0 * g);
    return evu;
  }

  /**
   * Returns the deviatoric elasticity modulus in the normal direction to the
   * microplane related with the translatory motions .
   * 
   * @return the deviatoric elasticity modulus in the normal direction to the
   *         microplane related with the translatory motions .
   */
  public double getEdu() {
    double g = this.getShearModulus();
    double edu = 2.0 * g;
    return edu;
  }

  /**
   * Returns the skew-symmetric elasticity modulus in the tangential direction
   * to the microplane related with the translatory motions .
   * 
   * @return the skew-symmetric elasticity modulus in the tangential direction
   *         to the microplane related with the translatory motions .
   */
  public double getEtuSkw() {
    return (2.0 * this.getMaterialValues(MicromorphicMaterial.ALPHA));
  }

  /**
   * Returns the elasticity modulus in the normal direction to the microplane
   * related with the micropolar rotations.
   * 
   * @return the elasticity modulus in the normal direction to the microplane
   *         related with the micropolar rotations.
   */
  public double getEnphi() {
    double g = this.getShearModulus();
    double num = (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.ETA))
        * (this.getMaterialValues(MicromorphicMaterial.ETA)
            * (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                - 2.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                    * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))
            + g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    double denom = (g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        - 2.0 * this.getMaterialValues(MicromorphicMaterial.ETA))
        * (this.getMaterialValues(MicromorphicMaterial.ETA)
            * (3.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                - 4.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                    * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))
            + 2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    double e1 = num / denom;
    double enphi = (3.0 * e1) + (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.ETA))
        / (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA)
            - g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING));
    return enphi;
  }

  /**
   * Returns the symmetric elasticity modulus in the tangential direction to the
   * microplane related with the micropolar rotations.
   * 
   * @return the symmetric elasticity modulus in the tangential direction to the
   *         microplane related with the micropolar rotations.
   */
  public double getEtphiSym() {
    double g = this.getShearModulus();
    double num = (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.ETA))
        * (this.getMaterialValues(MicromorphicMaterial.ETA)
            * (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                - 2.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                    * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))
            + g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    double denom = (g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        - 2.0 * this.getMaterialValues(MicromorphicMaterial.ETA))
        * (this.getMaterialValues(MicromorphicMaterial.ETA)
            * (3.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                - 4.0 * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                    * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION))
            + 2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION));
    double e1 = num / denom;
    double etphiSym = (2.0 * g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
        * this.getMaterialValues(MicromorphicMaterial.ETA))
        / (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA)
            - g * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING)
                * this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING))
        - (2.0 * e1);
    return etphiSym;
  }

  /**
   * Returns the skew-symmetric elasticity modulus in the tangential direction
   * to the microplane related with the micropolar rotations.
   * 
   * @return the skew-symmetric elasticity modulus in the tangential direction
   *         to the microplane related with the micropolar rotations.
   */
  public double getEtphiSkw() {
    return (2.0 * this.getMaterialValues(MicromorphicMaterial.ETA));
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getPt() {
    IMatrix pt = new IMatrix(6, 6);
    pt.setElement(0, 0, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    pt.setElement(0, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(0, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(0, 3, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
    pt.setElement(0, 4, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(0, 5, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(1, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(1, 1, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    pt.setElement(1, 2, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(1, 3, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(1, 4, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
    pt.setElement(1, 5, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(2, 0, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(2, 1, (this.getMaterialValues(Material.POISSON).doubleValue()));
    pt.setElement(2, 2, (this.getMaterialValues(Material.ELASTICITY).doubleValue()));
    pt.setElement(2, 3, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(2, 4, (this.getMaterialValues(MicromorphicMaterial.ETA).doubleValue()));
    pt.setElement(2, 5, (this.getMaterialValues(MicromorphicMaterial.LENGTH_TORSION).doubleValue()));
    pt.setElement(3, 0, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
    pt.setElement(3, 1, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(3, 2, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(3, 3, this.getShearModulus());
    pt.setElement(3, 4, (this.getMaterialValues(PolarMicroplaneDamage.ALFA_STRAIN).doubleValue()));
    pt.setElement(3, 5, (this.getMaterialValues(PolarMicroplaneDamage.ALFA_CURVATURE).doubleValue()));
    pt.setElement(4, 0, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(4, 1, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
    pt.setElement(4, 2, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(4, 3, (this.getMaterialValues(PolarMicroplaneDamage.BETA_STRAIN).doubleValue()));
    pt.setElement(4, 4, this.getShearModulus());
    pt.setElement(4, 5, (this.getMaterialValues(PolarMicroplaneDamage.BETA_CURVATURE).doubleValue()));
    pt.setElement(5, 0, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(5, 1, (this.getMaterialValues(MicromorphicMaterial.ALPHA).doubleValue()));
    pt.setElement(5, 2, (this.getMaterialValues(MicromorphicMaterial.LENGTH_BENDING).doubleValue()));
    pt.setElement(5, 3, (this.getMaterialValues(PolarMicroplaneDamage.KO_STRAIN).doubleValue()));
    pt.setElement(5, 4, (this.getMaterialValues(PolarMicroplaneDamage.KO_CURVATURE).doubleValue()));
    pt.setElement(5, 5, this.getShearModulus());
    return pt;
  }

  /**
   * Returns one from the parameters that defines the equivalent strain
   * described for modified von Mises.
   * 
   * @return One from the parameters that defines the equivalent strain
   *         described for modified von Mises.
   */
  public double getK0K1() {
    double k0 = (this.getMaterialValues(MicroplaneMaterial.RATIO) - 1.0) / (2.0
        * this.getMaterialValues(MicroplaneMaterial.RATIO) * (1.0 - 2.0 * this.getMaterialValues(Material.POISSON)));
    return k0;
  }

  /**
   * Returns one from the parameters that defines the equivalent strain
   * described for modified von Mises.
   * 
   * @return One from the parameters that defines the equivalent strain
   *         described for modified von Mises.
   */
  public double getK2() {
    double k2 = (3.0) / (this.getMaterialValues(MicroplaneMaterial.RATIO)
        * Math.pow(1.0 + this.getMaterialValues(Material.POISSON), 2));
    return k2;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof MicroplaneConstModelMicropolar) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new MicroplaneConstModelMicropolarSimo());
    al.add(new MicroplaneConstModelMicropolarVree());
    return al;
  }

}
