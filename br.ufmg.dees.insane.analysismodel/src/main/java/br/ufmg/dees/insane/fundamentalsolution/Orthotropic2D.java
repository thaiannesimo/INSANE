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

package br.ufmg.dees.insane.fundamentalsolution;

import br.ufmg.dees.insane.util.complexvariables.IComplex;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.HashMap;

/**
 * A abstract class containing the Orthotropic2D set of fundamental solutions which are shared for PlaneStrain and
 * PlaneStress analysis.
 * @author Lucas Adolfo, Rodrigo Peixoto.
 * @since May 2011.
 */
public abstract class Orthotropic2D extends FundamentalSolution {

  private IComplex dMu1 = new IComplex();
  private IComplex dMu2 = new IComplex();
  private IMatrix realP = new IMatrix(2, 2);
  private IMatrix imagP = new IMatrix(2, 2);
  
  /**
   * Evaluates the roots of the characteristic equation.
   * @param matValues A map containing the material properties values.  
   */
  public void getCharateristicEquationRoots(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    double beta12 = -1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY");
    double beta22 = 1.0 / matValues.get("ELASTICITY22");
    double beta66 = 1.0 / matValues.get("SHEAR_MODULUS");
    double b = (2.0 * beta12 + beta66) / (beta11);
    double c = (beta22 / beta11);
    
    if (b * b - 4.0 * c >= 0) {
      double z1 = (-b + Math.sqrt(b * b - 4.0 * c)) / 2.0;
      double z2 = (-b - Math.sqrt(b * b - 4.0 * c)) / 2.0;
      if (z1 >= 0.0) {
        dMu1.setRealPart(Math.sqrt(z1));
        dMu1.setImaginaryPart(0.0);              
      } else { 
        dMu1.setRealPart(0.0);
        dMu1.setImaginaryPart(Math.sqrt(-1.0 * z1));
      }
      if (z2 >= 0.0) {
        dMu2.setRealPart(Math.sqrt(z2)); 
        dMu2.setImaginaryPart(0.0);
      } else {
        dMu2.setRealPart(0.0);
        dMu2.setImaginaryPart(Math.sqrt(-1.0 * z2)); 
      }
    } else {
      double alpha = ((-1.0 * b) / 2.0);
      double beta = (Math.sqrt(4.0 * c - b * b) / 2.0);
      dMu1.setRealPart(Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu1.setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
      dMu2.setRealPart(-1.0 * Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu2.setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
    }
        
  }
  
  public void getMatrixP(HashMap<String, Double> matValues) {  
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    double beta12 = -1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY");
    double beta22 = 1.0 / matValues.get("ELASTICITY22");
    
    realP.getMatrix()[0][0] = beta11 * dMu1.getRealPartSquareComplex() + beta12;
    realP.getMatrix()[1][0] = beta12 * dMu1.getRealPart() + beta22 * dMu1.getRealPartDivisionByComplex();
    
    realP.getMatrix()[0][1] = beta11 * dMu2.getRealPartSquareComplex() + beta12;
    realP.getMatrix()[1][1] = beta12 * dMu2.getRealPart() + beta22 * dMu2.getRealPartDivisionByComplex();
    
    imagP.getMatrix()[0][0] = beta11 * dMu1.getImaginaryPartSquareComplex();
    imagP.getMatrix()[1][0] = beta12 * dMu1.getImaginaryPart() + beta22 * dMu1.getImaginaryPartDivisionByComplex();
    
    imagP.getMatrix()[0][1] = beta11 * dMu2.getImaginaryPartSquareComplex();
    imagP.getMatrix()[1][1] = beta12 * dMu2.getImaginaryPart() + beta22 * dMu2.getImaginaryPartDivisionByComplex();
  }
}