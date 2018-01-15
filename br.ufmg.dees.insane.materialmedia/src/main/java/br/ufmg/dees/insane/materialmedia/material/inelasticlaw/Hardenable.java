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

package br.ufmg.dees.insane.materialmedia.material.inelasticlaw;

/**
 * A interface representing a material capable to harden or soften.
 * @author Samuel Silva Penna
 * @since March 2013
 */
public interface Hardenable {

  /**
   * Return an specified inelastic modulus of the material. The inelastic modulus is a parameter to
   * @param eps internal variable.
   * @return The inelastic modulus of the material.
   */
  public double getInelasticModulus(double eps);

  /**
   * Returns the hardening/softening law.
   * @return the hardening/softening law
   */
  public InelasticLaw getInelasticLaw();

  /**
   * setInelasticLaw.
   * @param inelasticLaw the hardening/softening law to set.
   */
  public void setInelasticLaw(InelasticLaw inelasticLaw);

}