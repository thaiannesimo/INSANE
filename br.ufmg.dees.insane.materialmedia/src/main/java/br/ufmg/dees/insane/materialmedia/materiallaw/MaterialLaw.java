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

package br.ufmg.dees.insane.materialmedia.materiallaw;

/**
 * This interface represents general requirements of materials for use in constitutive models.
 * @author Samuel Silva Penna
 */
public interface MaterialLaw {

  /**
   * Returns compute stress.
   * @param e a given strain
   * @return compute stress
   */
  public double getStressStrainLaw(double e);

  /**
   * Returns the derivative of stress-strain law.
   * @param e a given strain
   * @return the derivative of stress-strain law
   */
  public double getDerivedStressStrainLaw(double e);

  /**
   * return the damage.
   * @param e a given equivalent strain or stress or any scalar value
   * @return the damage
   */
  public double getDamageLaw(double e);

  /**
   * Returns the derivative of the damage law.
   * @param e a given equivalent strain or stress or any scalar value
   * @return the derivative of the damage law
   */
  public double getDerivedDamageLaw(double e);

  /**
   * Returns the inelastic modulus.
   * @param e strain (or scalar value) associated to the inelastic domain
   * @return the inelastic modulus
   */
  public double getInelasticLaw(double e);

  /**
   * Returns the derivative of the inelastic law.
   * @param e strain (or scalar value) associated to the inelastic domain
   * @return the derivative of the inelastic law
   */
  public double getDerivedInelasticLaw(double e);

}