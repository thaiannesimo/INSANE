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

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.material.bondlaw.BondLaw;

/**
 * A class representing LinearElasticIsotropicBondSlip.
 * 
 * @author Leandro Lopes
 * @since 04/07/2017
 */
public class LinearElasticIsotropicBondSlip extends LinearElasticIsotropic {

  private static final long serialVersionUID = 1L;
  
  private BondLaw bondLawX;
  private BondLaw bondLawY;
  private BondLaw bondLawZ;
  
  /** The area of a contact element. */
  public static final String AREA = "AREA";
  
  /** The influence area of spring 1. */
  public static final String SP1_INFLUENCE_AREA = "SP1_INFLUENCE_AREA";
  
  /** The angle of spring 1. */
  public static final String SP1_ANGLE = "SP1_ANGLE"; 
  
  /** The influence area of spring 2. */
  public static final String SP2_INFLUENCE_AREA = "SP2_INFLUENCE_AREA";
  
  /** The angle of spring 2. */
  public static final String SP2_ANGLE = "SP2_ANGLE"; 
  
  /** The influence area of spring 3. */
  public static final String SP3_INFLUENCE_AREA = "SP3_INFLUENCE_AREA";
  
  /** The angle of spring 3. */
  public static final String SP3_ANGLE = "SP3_ANGLE"; 
  
  /** The influence area of spring 4. */
  public static final String SP4_INFLUENCE_AREA = "SP4_INFLUENCE_AREA";
  
  /** The angle of spring 4. */
  public static final String SP4_ANGLE = "SP4_ANGLE"; 

  /**
   * Constructs a Linear Elastic Isotropic Material with bond-slip and sets its label to "LinearElasticIsotropicBondSlip".
   */
  public LinearElasticIsotropicBondSlip() {
    this.setLabel("LinearElasticIsotropicBondSlip");
    this.setMaterialValues(new HashMap<String, Double>(10));
  }

  /**
   * Constructs a Linear Elastic Isotropic Material with bond-slip and sets its label to
   * "LinearElasticIsotropicBondSlip", its elasticity modulus to elast
   * 
   * @param elast elast
   */
  public LinearElasticIsotropicBondSlip(double elast, double sp1Area, double sp1Angle, double sp2Area, double sp2Angle, double sp3Area, double sp3Angle, double sp4Area, double sp4Angle, double area) {
    this.setLabel("LinearElasticIsotropicBondSlip");
    this.setMaterialValues(new HashMap<String, Double>(10));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.AREA, area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP1_INFLUENCE_AREA, sp1Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP1_ANGLE, sp1Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP2_INFLUENCE_AREA, sp2Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP2_ANGLE, sp2Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP3_INFLUENCE_AREA, sp3Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP3_ANGLE, sp3Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP4_INFLUENCE_AREA, sp4Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP4_ANGLE, sp4Angle);
  }

  @Override
  public HashMap<String, Double> getMaterialValues(AnalysisModel am) {
    return this.getMaterialValues();
  }

  /**
   * @return the bondLawX
   */
  public BondLaw getBondLawX() {
    return bondLawX;
  }

  /**
   * @param bondLawX the bondLawX to set
   */
  public void setBondLawX(BondLaw bondLawX) {
    this.bondLawX = bondLawX;
  }

  /**
   * @return the bondLawY
   */
  public BondLaw getBondLawY() {
    return bondLawY;
  }

  /**
   * @param bondLawY the bondLawY to set
   */
  public void setBondLawY(BondLaw bondLawY) {
    this.bondLawY = bondLawY;
  }

  /**
   * @return the bondLawZ
   */
  public BondLaw getBondLawZ() {
    return bondLawZ;
  }

  /**
   * @param bondLawZ the bondLawZ to set
   */
  public void setBondLawZ(BondLaw bondLawZ) {
    this.bondLawZ = bondLawZ;
  }
  
  @Override
  public boolean isCombinable(ConstitutiveModel cm, AnalysisModel am) {
    if (am instanceof Plane) {
      return true;
    }
    return false;
  }

}
