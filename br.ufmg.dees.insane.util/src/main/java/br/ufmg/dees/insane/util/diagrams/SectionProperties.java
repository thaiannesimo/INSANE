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
<<<<<<< HEAD
=======

>>>>>>> refs/heads/style
package br.ufmg.dees.insane.util.diagrams;

/**
 * A class that represents a cross section of a straight bar composed. linear
 * elastic isotropic material
 * 
 * @author Pitangueira, Roque Luiz
 * @since 15.05.2011
 * @version 1.0
 *
 */
public class SectionProperties {

  /**
   * The cross section area.
   */
  private double area;

  /**
   * The cross section 2th moment related do the local axis X of the bar.
   */
  private double inertiaIx;

  /**
   * The cross section 2th moment related do the local axis Y of the bar.
   */
  private double inertiaIy;

  /**
   * The cross section 2th moment related do the local axis Z of the bar.
   */
  private double inertiaIz;

  /**
   * The longitudinal elastic modulus of the material.
   */
  private double elasticLongitudinalModulus;

  /**
   * The transverse elastic modulus of the material.
   */
  private double elasticTransverseModulus;

  /**
   * @param area
   *          The cross section area.
   * @param inertiaIx
   *          The cross section 2th moment related do the local axis X of the
   *          bar
   * @param inertiaIy
   *          The cross section 2th moment related do the local axis Y of the
   *          bar
   * @param inertiaIz
   *          The cross section 2th moment related do the local axis Z of the
   *          bar
   * @param elasticLongitudinalModulus
   *          The longitudinal elastic modulus of the material
   * @param elasticTransverseModulus
   *          The transverse elastic modulus of the material
   */
  public SectionProperties(double area, double inertiaIx, double inertiaIy, double inertiaIz,
      double elasticLongitudinalModulus, double elasticTransverseModulus) {
    super();
    this.area = area;
    this.inertiaIx = inertiaIx;
    this.inertiaIy = inertiaIy;
    this.inertiaIz = inertiaIz;
    this.elasticLongitudinalModulus = elasticLongitudinalModulus;
    this.elasticTransverseModulus = elasticTransverseModulus;
  }

  /**
   * Returns the cross section area.
   * 
   * @return the area
   */
  public double getArea() {
    return area;
  }

  /**
   * Set the cross section area.
   * 
   * @param area
   *          the area to set
   */
  public void setArea(double area) {
    this.area = area;
  }

  /**
   * Returns the cross section 2th moment related do the local axis X of the
   * bar.
   * 
   * @return the inertiaIx
   */
  public double getInertiaIx() {
    return inertiaIx;
  }

  /**
   * Set the cross section 2th moment related do the local axis X of the bar.
   * 
   * @param inertiaIx
   *          the inertiaIx to set
   */
  public void setInertiaIx(double inertiaIx) {
    this.inertiaIx = inertiaIx;
  }

  /**
   * Returns the cross section 2th moment related do the local axis Y of the
   * bar.
   * 
   * @return the inertiaIy
   */
  public double getInertiaIy() {
    return inertiaIy;
  }

  /**
   * Set the cross section 2th moment related do the local axis Y of the bar.
   * 
   * @param inertiaIy
   *          the inertiaIy to set
   */
  public void setInertiaIy(double inertiaIy) {
    this.inertiaIy = inertiaIy;
  }

  /**
   * Returns the cross section 2th moment related do the local axis Z of the
   * bar.
   * 
   * @return the inertiaIz
   */
  public double getInertiaIz() {
    return inertiaIz;
  }

  /**
   * Set the cross section 2th moment related do the local axis Z of the bar.
   * 
   * @param inertiaIz
   *          the inertiaIz to set
   */
  public void setInertiaIz(double inertiaIz) {
    this.inertiaIz = inertiaIz;
  }

  /**
   * Returns the longitudinal elastic modulus of the material.
   * 
   * @return the elasticLongitudinalModulus
   */
  public double getElasticLongitudinalModulus() {
    return elasticLongitudinalModulus;
  }

  /**
   * Set the longitudinal elastic modulus of the material.
   * 
   * @param elasticLongitudinalModulus
   *          the elasticLongitudinalModulus to set
   */
  public void setElasticLongitudinalModulus(double elasticLongitudinalModulus) {
    this.elasticLongitudinalModulus = elasticLongitudinalModulus;
  }

  /**
   * Returns the transverse elastic modulus of the material.
   * 
   * @return the elasticTransverseModulus
   */
  public double getElasticTransverseModulus() {
    return elasticTransverseModulus;
  }

  /**
   * Set the transverse elastic modulus of the material.
   * 
   * @param elasticTransverseModulus
   *          the elasticTransverseModulus to set
   */
  public void setElasticTransverseModulus(double elasticTransverseModulus) {
    this.elasticTransverseModulus = elasticTransverseModulus;
  }

}
