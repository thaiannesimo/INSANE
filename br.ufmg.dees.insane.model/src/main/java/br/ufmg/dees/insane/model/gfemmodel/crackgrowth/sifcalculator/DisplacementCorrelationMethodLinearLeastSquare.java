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

import java.util.ArrayList;
import java.util.List;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class that defines the Displacement Correlation Method (DCM) for Stress Intensity Factors (SIFs)
 * computation. Several provided points behind the vertex tip are used for computation of SIFs through 
 * a Linear Least Square Extrapolation at the vertex.
 * @author Kelson Wolff & Roque Pitangueira
 * @since November, 2017
 *
 */
public class DisplacementCorrelationMethodLinearLeastSquare extends DisplacementCorrelationMethod {
  
  /**
   * Arbitrary distance behind the crack front and in the crack front
   * coordinate system (x1, x2, x3). It is measured from crack tip vertex
   * in the negative x1 direction.
   */
  private List<Double> r;
  
  /**
   * The displacement jump component in the x1 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance r from crack tip vertex.
   */
  private List<Double> u1r;
  
  /**
   * The displacement jump component in the x2 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance r from crack tip vertex.
   */
  private List<Double> u2r;
  
  /**
   * The displacement jump component in the x3 direction, related to the crack front
   * coordinate system (x1, x2, x3) and measured at distance r from crack tip vertex.
   */
  private List<Double> u3r;
  
  
  /**
   * The Stress Intensity Factor K_I.
   */
  private double K_I;
  
  /**
   * The Stress Intensity Factor K_II.
   */
  private double K_II;
  
  /**
   * The Stress Intensity Factor K_III.
   */
  private double K_III;

  /**
   * The default constructor of this class.
   */
  public DisplacementCorrelationMethodLinearLeastSquare() {
    super();
    this.r = new ArrayList<Double>();
    this.u1r = new ArrayList<Double>();
    this.u2r = new ArrayList<Double>();
    this.u3r = new ArrayList<Double>();
  }
  
  /** Adds the provided arbitrary distance behind the crack front to the list.
   * @param r The provided arbitrary distance behind the crack front.
   */
  public void addR(double r) {
    this.r.add(r);
  }
  
  /**
   * Adds the provided displacement jump component in the x1 direction to the list.
   * @param u1r The provided displacement jump component in the x1 direction.
   */
  public void addU1r(double u1r) {
    this.u1r.add(u1r);
  }
  
  /**
   * Adds the provided displacement jump component in the x2 direction to the list.
   * @param u1r The provided displacement jump component in the x2 direction.
   */
  public void addU2r(double u2r) {
    this.u2r.add(u2r);
  }
  
  /**
   * Adds the provided displacement jump component in the x3 direction to the list.
   * @param u1r The provided displacement jump component in the 3 direction.
   */
  public void addU3r(double u3r) {
    this.u3r.add(u3r);
  }
  
  /**
   * Computes the Stress Intensity Factors (SIFs) at a vertex tip and sets
   * the values of K_I, K_II e K_III to the related fields. a Linear Least 
   * Square Extrapolation is used for computations.
   */
  public void computeSiFs() {
    IVector yI = new IVector(this.r.size());
    IVector yII = new IVector(this.r.size());
    IVector yIII = new IVector(this.r.size());
    IMatrix xI = new IMatrix(this.r.size(), 2);
    IMatrix xII = new IMatrix(this.r.size(), 2);
    IMatrix xIII = new IMatrix(this.r.size(), 2);
    IVector unit = new IVector(this.r.size());
    unit.setAllElements(1.0);
    xI.setColumn(0, unit);
    xII.setColumn(0, unit);
    xIII.setColumn(0, unit);
    for (int i = 0; i < this.r.size(); i++) {
      double kIr = Math.sqrt((2.0 * Math.PI) / this.r.get(i)) * ((this.G) / (this.kapa + 1.0)) * this.u2r.get(i);
      double kIIr = Math.sqrt((2.0 * Math.PI) / this.r.get(i)) * ((this.G) / (this.kapa + 1.0)) * this.u1r.get(i);
      double kIIIr = Math.sqrt((2.0 * Math.PI) / this.r.get(i)) * ((this.G) / (4.0)) * this.u3r.get(i);
      yI.setElement(i, kIr);
      yII.setElement(i, kIIr);
      yIII.setElement(i, kIIIr);
      xI.setElement(i, 1, this.r.get(i));
      xII.setElement(i, 1, this.r.get(i));
      xIII.setElement(i, 1, this.r.get(i));
    }
    
    IMatrix A_I = (xI.transpose3()).mul2(xI);
    IMatrix A_II = (xII.transpose3()).mul2(xII);
    IMatrix A_III = (xIII.transpose3()).mul2(xIII);
    
    IVector y_I = (xI.transpose3()).mul(yI);
    IVector y_II = (xII.transpose3()).mul(yII);
    IVector y_III = (xIII.transpose3()).mul(yIII);
    
    IVector c_I = (A_I.inverseJeigen()).mul(y_I);
    IVector c_II = (A_II.inverseJeigen()).mul(y_II);
    IVector c_III = (A_III.inverseJeigen()).mul(y_III);
    
    this.K_I = c_I.getElement(0);
    this.K_II = c_II.getElement(0);
    this.K_III = c_III.getElement(0);
  }

  /**
   * Returns the Stress Intensity Factor K_I at a vertex tip.
   * @return the Stress Intensity Factor K_I.
   */
  public double getK_I() {
    return K_I;
  }

  /**
   * Returns the Stress Intensity Factor K_II at a vertex tip.
   * @return the Stress Intensity Factor K_II.
   */
  public double getK_II() {
    return K_II;
  }

  /**
   * Returns the Stress Intensity Factor K_III at a vertex tip.
   * @return the Stress Intensity Factor K_III.
   */
  public double getK_III() {
    return K_III;
  }

}
