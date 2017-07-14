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
  
  private double[] complex = new double[2];
  private double[] square = new double [2];
  private double[] division = new double [2];
  
  public IComplex() {
    complex[0] = 0.0;
    complex[1] = 0.0;
  }
  
  public IComplex(double re, double im) {
    complex[0] = re;
    complex[1] = im;
  }
  
  public double getRealPart() {
    return complex[0];
  }
  
  public double getImaginaryPart() {
    return complex[1];
  }
  
  public void setRealPart(double re) {
    complex[0] = re;
  }
  
  public void setImaginaryPart(double im) {
    complex[1] = im;
  }
  
  public void squareComplex() {
    square[0] = (complex[0] * complex[0]) - (complex[1] * complex[1]);
    square[1] = 2.0 * complex[0] * complex[1];
  }
  
  public double getRealPartSquareComplex() {
    return square[0];
  }
  
  public double getImaginaryPartSquareComplex() {
    return square[1];
  }
  
  public void divisionByComplex() {
    division[0] = complex[0] / (complex[0] * complex[0] + complex[1] * complex[1]);
    division[1] = -complex[1] / (complex[0] * complex[0] + complex[1] * complex[1]);  
  }
  
  public double getRealPartDivisionByComplex() {
    return division[0];
  }
  
  public double getImaginaryPartDivisionByComplex() {
    return division[1];
  }
}
