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

package br.ufmg.dees.insane.util.complexvariables;

/**
 * A class representing a complex number
 * 
 * @author Lucas Adolfo, Rodrigo Peixoto.
 *
 */
public class IComplex {
  
  /**
   * The complex number.
   */
  private double[] complex = new double[2];
  
  /**
   * A constructor.
   */
  public IComplex() {
    complex[0] = 0.0;
    complex[1] = 0.0;
  }
  
  /**
   * A constructor.
   * @param re The real part.
   * @param im The imaginary part.
   */
  public IComplex(double re, double im) {
    complex[0] = re;
    complex[1] = im;
  }
  
  /**
   * A constructor.
   * @param cn The complex number.
   */
  public IComplex(IComplex cn) {
    complex[0] = cn.getRealPart();
    complex[1] = cn.getImaginaryPart();
  }
  
  /**
   * Sets this complex number by a given complex number.
   * @param cn The given complex number.
   */
  public void setIComplex(IComplex cn) {
    complex[0] = cn.getRealPart();
    complex[1] = cn.getImaginaryPart();
  }
  
  /**
   * Returns the real part of this complex number.
   * @return the real part.
   */
  public double getRealPart() {
    return complex[0];
  }
  
  /**
   * Returns the imaginary part of this complex number.
   * @return the imaginary part.
   */
  public double getImaginaryPart() {
    return complex[1];
  }
  
  /**
   * Sets the real part of this complex number
   * @param re The real part.
   */
  public void setRealPart(double re) {
    complex[0] = re;
  }
  
  /**
   * Sets the imaginary part of this complex number.
   * @param im The imaginary part.
   */
  public void setImaginaryPart(double im) {
    complex[1] = im;
  }
  
  /**
   * Returns the absolute value of this complex number.
   * @return A double.
   */
  public double getAbsoluteValue() {
    return Math.sqrt(complex[0] * complex[0] + complex[1] * complex[1]);
  }
  
  /**
   * Returns the square of the absolute value of this complex number.
   * @return A double.
   */
  public double getSquareAbsoluteValue() {
    return complex[0] * complex[0] + complex[1] * complex[1];
  }
  
 
  /**
   * Returns a new complex with the addition of this complex number with a given complex number.
   * @param cn The given complex number.
   * @return ncn the new complex number
   */
  public IComplex add(IComplex cn) {
    
    IComplex ncn = new IComplex();
    
    ncn.setRealPart(complex[0] + cn.getRealPart());
    ncn.setImaginaryPart(complex[1] + cn.getImaginaryPart());

    return ncn;
    
  }
  
  /**
   * Adds this complex number by another given complex number.
   * @param cn The given complex number.
   */
  public void add2(IComplex cn) {
    
    complex[0] = complex[0] + cn.getRealPart();
    complex[1] = complex[1] + cn.getImaginaryPart();
    
  }
  
  /**
   * Returns a new complex number which is the square of this complex number.
   * @return cn A IComplex.
   */
  public IComplex squareComplex() {
    
    IComplex cn = new IComplex();
    
    cn.setRealPart(complex[0] * complex[0] - complex[1] * complex[1]);
    cn.setImaginaryPart(2.0 * complex[0] * complex[1]);
    
    return cn;
  }
  
  /**
   * Squares this complex number.
   */
  public void squareComplex2() {
    
    double a = complex[0];
    complex[0] = complex[0] * complex[0] - complex[1] * complex[1];
    complex[1] = 2.0 * a * complex[1];
    
  }

  /**
   * Returns a new complex with the division of this complex number by another given complex number. 
   * @param denominator The given complex number.
   * @return cn A IComplex.
   */
  public IComplex divByComplex(IComplex denominator) {
    
    double a = complex[0];
    double b = complex[1];
    double c = denominator.getRealPart();
    double d = denominator.getImaginaryPart();
    
    IComplex cn = new IComplex();
    
    cn.setRealPart((a * c + b * d) / (c * c + d * d));
    cn.setImaginaryPart((c * b - a * d) / (c * c + d * d));
    
    return cn;
    
  }
  
  /**
   * Returns the division of this complex number by another given complex number. 
   * @param denominator The given complex number.
   */
  public void divByComplex2(IComplex denominator) {
    
    double a = complex[0];
    double b = complex[1];
    double c = denominator.getRealPart();
    double d = denominator.getImaginaryPart();
           
    complex[0] = (a * c + b * d) / (c * c + d * d);
    complex[1] = (c * b - a * d) / (c * c + d * d);
    
  }
  
  /**
   * Returns a new complex number with the multiplication of this complex number by a real number.
   * @param alpha The real number.
   * @return cn The scaled complex number.
   */
  public IComplex multByReal(double alpha) {
    
    IComplex cn = new IComplex();
    
    cn.setRealPart(alpha * complex[0]);
    cn.setImaginaryPart(alpha * complex[1]);
    
    return cn;
    
  }
  
  /**
   * Scale this complex number by a real number.
   * @param alpha The real number.
   */
  public void multByReal2(double alpha) {
    
    complex[0] = complex[0] * alpha;
    complex[1] = complex[1] * alpha;
    
  }
  
  /**
   * Returns a new complex number with the natural logarithm of this complex number
   * @return ncn The natural logarithm of this complex number.
   */
  public IComplex log() {
   
    IComplex ncn = new IComplex();
    
    ncn.setRealPart(Math.log(Math.sqrt(complex[0] * complex[0] + complex[1] * complex[1])));
    ncn.setImaginaryPart(Math.atan(complex[1] / complex[0]));
    
    return ncn;
  
  }
  
  /**
   * Returns the natural logarithm of this complex number.
   */
  public void log2() {
    
    double re = complex[0];
    complex[0] = Math.log(Math.sqrt(complex[0] * complex[0] + complex[1] * complex[1]));
    complex[1] = Math.atan(complex[1] / re);
    
  }
  
  /**
   * Returns a new complex number with the subtraction of this complex number with a given complex number.
   * @param cn The given complex number.
   * @return ncn the new complex number
   */
  public IComplex sub(IComplex cn) {
    
    IComplex ncn = new IComplex();
    
    ncn.setRealPart(complex[0] - cn.getRealPart());
    ncn.setImaginaryPart(complex[1] - cn.getImaginaryPart());

    return ncn;
    
  }
  
  /**
   * Subtract this complex number by another given complex number.
   * @param cn The given complex number.
   */
  public void sub2(IComplex cn) {
    
    complex[0] = complex[0] - cn.getRealPart();
    complex[1] = complex[1] - cn.getImaginaryPart();
    
  }
  
  /**
   * Returns a new complex number with the multiplication of this complex number by another given complex number. 
   * @param mul The given complex number.
   * @return cn A IComplex.
   */
  public IComplex multByComplex(IComplex mul) {
    
    double a = complex[0];
    double b = complex[1];
    double c = mul.getRealPart();
    double d = mul.getImaginaryPart();
    
    IComplex cn = new IComplex();
    
    cn.setRealPart(a * c - b * d);
    cn.setImaginaryPart(a * d + c * b);
    
    return cn;
    
  }
  
  /**
   * Multiplies this complex number by another given complex number. 
   * @param mul The given complex number.
   */
  public void multByComplex2(IComplex mul) {
    
    double a = complex[0];
    double b = complex[1];
    double c = mul.getRealPart();
    double d = mul.getImaginaryPart();
    
    complex[0] = a * c - b * d;
    complex[1] = a * d + c * b;
      
  }
  

}
