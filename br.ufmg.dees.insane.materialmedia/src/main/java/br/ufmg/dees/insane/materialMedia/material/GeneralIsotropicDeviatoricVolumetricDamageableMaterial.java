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

/**
 * A class representing a general isotropic damageable material, to be used in
 * combination with the filters that inherits from
 * "SLFGeneralIsotropicConstitutiveModelFilter". The reductive factors Bk, Bg,
 * and Ba (with values from 1 to 0), are used to obtain three different damage
 * variable from a scalar function F(D), depending on a single scalar damage
 * variable one as
 * 
 * Dk = Bk * F(D); Dg = Bg * F(D); Da = Ba * F(D)
 * 
 * These damage variables are applied, respectively, to the volumetric, shear,
 * and Cosserat shear moduli.
 * 
 * @author Lapo Gori
 * @since May 2016
 *
 */
public abstract class GeneralIsotropicDeviatoricVolumetricDamageableMaterial extends Material {

  private static final long serialVersionUID = 1L;

  /** The volumetric reductive factor. */
  public static final String BETA_VOLUMETRIC_DAMAGE_FACTOR = "BETA_VOLUMETRIC_DAMAGE_FACTOR";

  /** The shear reductive factor. */
  public static final String BETA_DEVIATORIC_DAMAGE_FACTOR = "BETA_DEVIATORIC_DAMAGE_FACTOR";

  /** The Cosserat shear reductive factor. */
  public static final String BETA_SHEAR_COSSERAT_DAMAGE_FACTOR = "BETA_SHEAR_COSSERAT_DAMAGE_FACTOR";

  /** The zero value of this Material. */
  private static final double ZERO = 0.000000001;

  /**
   * 
   */
  public GeneralIsotropicDeviatoricVolumetricDamageableMaterial() {
    // TODO Auto-generated constructor stub
  }

}
