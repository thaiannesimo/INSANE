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

  private IComplex[] dMu = new IComplex[2];
 
  private IComplex[][] dP = new IComplex[2][2];
  
  private IComplex[][] dA = new IComplex[2][2];
  
  /**
   * Evaluates the roots of the characteristic equation.
   * @param matValues A map containing the material properties values.  
   */
  private void getCharateristicEquationRoots(HashMap<String, Double> matValues) {
    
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
        dMu[0].setRealPart(Math.sqrt(z1));
        dMu[0].setImaginaryPart(0.0);              
      } else { 
        dMu[0].setRealPart(0.0);
        dMu[0].setImaginaryPart(Math.sqrt(-1.0 * z1));
      }
      if (z2 >= 0.0) {
        dMu[1].setRealPart(Math.sqrt(z2)); 
        dMu[1].setImaginaryPart(0.0);
      } else {
        dMu[1].setRealPart(0.0);
        dMu[1].setImaginaryPart(Math.sqrt(-1.0 * z2)); 
      }
    } else {
      double alpha = ((-1.0 * b) / 2.0);
      double beta = (Math.sqrt(4.0 * c - b * b) / 2.0);
      dMu[0].setRealPart(Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu[0].setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
      dMu[1].setRealPart(-1.0 * Math.sqrt((alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0));  
      dMu[1].setImaginaryPart(Math.sqrt((-1.0 * alpha + Math.sqrt(alpha * alpha + beta * beta)) / 2.0)); 
    }
        
  }
  
  /**
   * Evaluates matrix P of complex numbers.
   * @param matValues A map containing the material properties values.
   */
  private void getMatrixP(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    IComplex beta12 = new IComplex(-1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY"), 0.0);
    IComplex beta22 = new IComplex(1.0 / matValues.get("ELASTICITY22"), 0.0);    
    
    for (int k = 0; k < 2; k++) {
      
      IComplex dMui2 = dMu[k].squareComplex();
      dMui2.multByReal2(beta11);
      dP[1][k].setIComplex(dMui2.add(beta12));
      
      IComplex dMudiv = beta22.divByComplex(dMu[k]);
      IComplex dMumult = dMu[k].multByReal(beta12.getRealPart());
      dP[2][k].setIComplex(dMumult.add(dMudiv));
 
    }
  }
    
  private void getMatrixA(HashMap<String, Double> matValues) {
    
    double beta11 = 1.0 / matValues.get("ELASTICITY");
    double beta12 = -1.0 * matValues.get("POISSON12") / matValues.get("ELASTICITY");
    double beta22 = 1.0 / matValues.get("ELASTICITY22");
    double a = dMu[0].getRealPart() * dMu[0].getRealPart() + dMu[0].getImaginaryPart() * dMu[0].getImaginaryPart();
    double b = dMu[1].getRealPart() * dMu[1].getRealPart() + dMu[1].getImaginaryPart() * dMu[1].getImaginaryPart();
    
    IMatrix matB = new IMatrix(4,4);
    
    matB.setElement(0, 0, 2.0 * beta11 * dMu[0].getRealPart() * dMu[0].getImaginaryPart());
    matB.setElement(0, 1, beta11 * (dMu[0].getRealPart() * dMu[0].getRealPart() - dMu[0].getImaginaryPart() * dMu[0].getImaginaryPart()) + beta12);
    matB.setElement(0, 2, 2.0 * beta11 * dMu[1].getRealPart() * dMu[1].getImaginaryPart());
    matB.setElement(0, 3, beta11 * (dMu[1].getRealPart() * dMu[1].getRealPart() - dMu[1].getImaginaryPart() * dMu[1].getImaginaryPart()) + beta12);
    
    matB.setElement(1, 0, beta12 * dMu[0].getImaginaryPart() - beta22 * dMu[0].getImaginaryPart() / a);
    matB.setElement(1, 1, beta12 * dMu[0].getRealPart() + beta22 * dMu[0].getRealPart() / a);
    matB.setElement(1, 2, beta12 * dMu[1].getImaginaryPart() - beta22 * dMu[1].getImaginaryPart() / b);
    matB.setElement(1, 3, beta12 * dMu[1].getRealPart() + beta22 * dMu[1].getRealPart() / b);
    
    matB.setElement(2, 0, 0.0);
    matB.setElement(2, 1, 1.0);
    matB.setElement(2, 2, 0.0);
    matB.setElement(2, 3, 1.0);
    
    matB.setElement(3, 0, dMu[0].getImaginaryPart());
    matB.setElement(3, 1, dMu[0].getRealPart());
    matB.setElement(3, 2, dMu[1].getImaginaryPart());
    matB.setElement(3, 3, dMu[1].getRealPart());
    
    IMatrix invB = matB.inverse();
    
    IMatrix matCoef1 = new IMatrix(4,1);
    
    matCoef1.setElement(0, 0, 0.0);
    matCoef1.setElement(1, 0, 0.0);
    matCoef1.setElement(2, 0, 0.0);
    matCoef1.setElement(3, 0, 1.0 / (4 * Math.PI));
    
    IMatrix matC1 = invB.mul2(matCoef1);
    
    IMatrix matCoef2 = new IMatrix(4,1);
    
    matCoef2.setElement(0, 0, 0.0);
    matCoef2.setElement(1, 0, 0.0);
    matCoef2.setElement(2, 0, -1.0 / (4 * Math.PI));
    matCoef2.setElement(3, 0, 0.0);
    
    IMatrix matC2 = invB.mul2(matCoef2);
   

   
    
  
  }
  

}