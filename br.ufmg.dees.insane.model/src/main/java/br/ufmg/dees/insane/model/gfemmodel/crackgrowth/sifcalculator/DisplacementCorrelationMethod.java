/**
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

package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

/**
 * A class that defines the Displacement Correlation Method (DCM) for Stress Intensity Factors (SIFs)
 * computation. Two provided points behind the vertex tip are used for computation of SIFs at the vertex.
 * @author Kelson Wolff & Roque Pitangueira
 * @since November, 2017
 *
 */
public class DisplacementCorrelationMethod {

  /**
   * Arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3). It is measured from crack tip vertex
   * in the negative x1 direction. ra < rb.
   */
  private double ra;
  
  /**
   * Arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3). It is measured from crack tip vertex
   * in the negative x1 direction. ra < rb
   */
  private double rb;
  
  /**
   * The displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  private double u1ra;
  
  /**
   * The displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  private double u1rb;
  
  /**
   * The displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  private double u2ra;
  
  /**
   * The displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  private double u2rb;
  
  /**
   * The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  private double u3ra;
  
  /**
   * The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  private double u3rb;
  
  
  /**
   * The shear modulus of the material;
   */
  protected double G;
  
  /**
   * The Kolosov constant.
   */
  protected double kapa;
  
  public DisplacementCorrelationMethod() {
    super();
    // TODO Auto-generated constructor stub
  }


  /**
   * Sets the arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3)
   * @param ra The arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3)
   */
  public void setRa(double ra) {
    this.ra = ra;
  }

  /**
   * Sets the arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3)
   * @param rb The arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3)
   */
  public void setRb(double rb) {
    this.rb = rb;
  }

  /**
   * Sets the displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   * @param u1ra The displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  public void setU1ra(double u1ra) {
    this.u1ra = u1ra;
  }
  
  /**
   * Sets the displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   * @param u1rb The displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  public void setU1rb(double u1rb) {
    this.u1rb = u1rb;
  }

  /**
   * Sets the displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   * @param u2ra The displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  public void setU2ra(double u2ra) {
    this.u2ra = u2ra;
  }
  
  /**
   * Sets the displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   * @param u2rb The displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  public void setU2rb(double u2rb) {
    this.u2rb = u2rb;
  }

  /**
   * The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   * @param u3ra The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance ra from crack tip vertex.
   */
  public void setU3ra(double u3ra) {
    this.u3ra = u3ra;
  }
  
  /**
   * The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   * @param u3rb The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance rb from crack tip vertex.
   */
  public void setU3rb(double u3rb) {
    this.u3rb = u3rb;
  }

  /**
   * Sets the shear modulus.
   * @param g the shear modulus to set
   */
  public void setG(double g) {
    G = g;
  }

  /**
   * Sets the Kolosov constant.
   * @param kapa the Kolosov constant to set
   */
  public void setKapa(double kapa) {
    this.kapa = kapa;
  }
   
  private double getK_I_ra() {
    double kIra = Math.sqrt((2.0 * Math.PI) / this.ra) * ((this.G) / (this.kapa + 1.0)) * this.u2ra;
    return kIra;
  }
  
  private double getK_I_rb() {
    double kIrb = Math.sqrt((2.0 * Math.PI) / this.rb) * ((this.G) / (this.kapa + 1.0)) * this.u2rb;
    return kIrb;
  }
  
  private double getK_II_ra() {
    double kIIra = Math.sqrt((2.0 * Math.PI) / this.ra) * ((this.G) / (this.kapa + 1.0)) * this.u1ra;
    return kIIra;
  }
  
  private double getK_II_rb() {
    double kIIrb = Math.sqrt((2.0 * Math.PI) / this.rb) * ((this.G) / (this.kapa + 1.0)) * this.u1rb;
    return kIIrb;
  }
  
  private double getK_III_ra() {
    double kIIIra = Math.sqrt((2.0 * Math.PI) / this.ra) * ((this.G) / (4.0)) * this.u3ra;
    return kIIIra;
  }
  
  private double getK_III_rb() {
    double kIIIrb = Math.sqrt((2.0 * Math.PI) / this.rb) * ((this.G) / (4.0)) * this.u3rb;
    return kIIIrb;
  }
  
  /**
   * Returns the Stress Intensity Factor K_I.
   * @return the Stress Intensity Factor K_I.
   */
  public double getK_I() {
    double kI = ((this.rb) / (this.rb - this.ra)) * ((this.getK_I_ra()) - ((this.ra / this.rb) * (this.getK_I_rb())));
    return kI;
  }
  
  /**
   * Returns the Stress Intensity Factor K_II.
   * @return the Stress Intensity Factor K_II.
   */
  public double getK_II() {
    double kII = ((this.rb) / (this.rb - this.ra)) * ((this.getK_II_ra()) - ((this.ra / this.rb) * (this.getK_II_rb())));
    return kII;
  }
  
  /**
   * Returns the Stress Intensity Factor K_III.
   * @return the Stress Intensity Factor K_III.
   */
  public double getK_III() {
    double kIII = ((this.rb) / (this.rb - this.ra)) * ((this.getK_III_ra()) - ((this.ra / this.rb) * (this.getK_III_rb())));
    return kIII;
  }
}
