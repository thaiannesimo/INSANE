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

/**
 * A class representing LinearElasticIsotropicBondSlipBySpring.
 * 
 * @author Leandro Lopes
 * @since 23/03/2018
 */
public class BondSlipBySpring extends LinearElasticIsotropicBondSlip {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Linear Elastic Isotropic Material with bond-slip by Spring and sets its label to "BondSlipBySpring".
   */
  public BondSlipBySpring() {
    this.setLabel("BondSlipBySpring");
    this.setMaterialValues(new HashMap<String, Double>(9));
  }

  /**
   * Constructs a Linear Elastic Isotropic Material with bond-slip by Spring and sets its label to
   * "BondSlipBySpring", its elasticity modulus to elast
   * 
   * @param elast elast
   */
  public BondSlipBySpring(double elast, double sp1Area, double sp1Angle, double sp2Area, double sp2Angle, double sp3Area, double sp3Angle, double sp4Area, double sp4Angle) {
    this.setLabel("BondSlipBySpring");
    this.setMaterialValues(new HashMap<String, Double>(9));
    this.setMaterialValues(Material.ELASTICITY, elast);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP1_INFLUENCE_AREA, sp1Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP1_ANGLE, sp1Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP2_INFLUENCE_AREA, sp2Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP2_ANGLE, sp2Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP3_INFLUENCE_AREA, sp3Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP3_ANGLE, sp3Angle);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP4_INFLUENCE_AREA, sp4Area);
    this.setMaterialValues(LinearElasticIsotropicBondSlip.SP4_ANGLE, sp4Angle);
  }

}
