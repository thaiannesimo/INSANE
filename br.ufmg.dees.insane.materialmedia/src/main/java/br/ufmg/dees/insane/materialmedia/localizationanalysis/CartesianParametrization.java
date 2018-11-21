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

package br.ufmg.dees.insane.materialmedia.localizationanalysis;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing the cartesian parametrization technique
 * @author Lucas Fioresi
 *
 */
public class CartesianParametrization extends AcousticTensorBased {
  
  private IVector auxDirection;
  private IVector surfaceDirection;
  //private static final double zero = 1e-3;
  
  public CartesianParametrization() {
    auxDirection = new IVector(2);
    surfaceDirection = new IVector(3);
  }

  public boolean checkStrainLocalization(Tensor ct) {
    boolean incipientWeakDiscontinuity;
    incipientWeakDiscontinuity = this.checkFaceWithXConstant(ct);
    if (incipientWeakDiscontinuity) {
      double norm = surfaceDirection.norm();
      surfaceDirection = surfaceDirection.scale2(1 / norm);
      return incipientWeakDiscontinuity;
    }
    incipientWeakDiscontinuity = this.checkFaceWithYConstant(ct);
    if (incipientWeakDiscontinuity) {
      double norm = surfaceDirection.norm();
      surfaceDirection = surfaceDirection.scale2(1 / norm);
      return incipientWeakDiscontinuity;
    }
    return false;
  }
  
  private boolean checkFaceWithXConstant(Tensor ct) {
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d1112 = ct.getValue(1, 1, 1, 2);
    double d1121 = ct.getValue(1, 1, 2, 1);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d1146 = ct.getValue(1, 1, 4, 6);
    double d1156 = ct.getValue(1, 1, 5, 6);
    
    double d1211 = ct.getValue(1, 2, 1, 1);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d1221 = ct.getValue(1, 2, 2, 1);
    double d1222 = ct.getValue(1, 2, 2, 2);
    double d1246 = ct.getValue(1, 2, 4, 6);
    double d1256 = ct.getValue(1, 2, 5, 6);
    
    double d2111 = ct.getValue(2, 1, 1, 1);
    double d2112 = ct.getValue(2, 1, 1, 2);
    double d2121 = ct.getValue(2, 1, 2, 1);
    double d2122 = ct.getValue(2, 1, 2, 2);
    double d2146 = ct.getValue(2, 1, 4, 6);
    double d2156 = ct.getValue(2, 1, 5, 6);
    
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d2212 = ct.getValue(2, 2, 1, 2);
    double d2221 = ct.getValue(2, 2, 2, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    double d2246 = ct.getValue(2, 2, 4, 6);
    double d2256 = ct.getValue(2, 2, 5, 6);
    
    double d4611 = ct.getValue(4, 6, 1, 1);
    double d4612 = ct.getValue(4, 6, 1, 2);
    double d4621 = ct.getValue(4, 6, 2, 1);
    double d4622 = ct.getValue(4, 6, 2, 2);
    double d4646 = ct.getValue(4, 6, 4, 6);
    double d4656 = ct.getValue(4, 6, 5, 6);
    
    double d5611 = ct.getValue(5, 6, 1, 1);
    double d5612 = ct.getValue(5, 6, 1, 2);
    double d5621 = ct.getValue(5, 6, 2, 1);
    double d5622 = ct.getValue(5, 6, 2, 2);
    double d5646 = ct.getValue(5, 6, 4, 6);
    double d5656 = ct.getValue(5, 6, 5, 6);
    
    double a = d1111*d1212*d4646 - d1111*d1246*d4612 - d1112*d1211*d4646 + d1112*d1246*d4611 + d1146*d1211*d4612 - d1146*d1212*d4611;
    double b = d1111*d1212*d4656 + d1111*d1222*d4646 - d1111*d1246*d4622 - d1111*d1256*d4612 - d1112*d1211*d4656 - d1112*d1221*d4646 + d1112*d1246*d4621 + d1112*d1256*d4611 + d1121*d1212*d4646 - d1121*d1246*d4612 - d1122*d1211*d4646 + d1122*d1246*d4611 + d1146*d1211*d4622 - d1146*d1212*d4621 + d1146*d1221*d4612 - d1146*d1222*d4611 + d1156*d1211*d4612 - d1156*d1212*d4611 + d1111*d1212*d5646 - d1111*d1246*d5612 + d1111*d2212*d4646 - d1111*d2246*d4612 - d1112*d1211*d5646 + d1112*d1246*d5611 - d1112*d2211*d4646 + d1112*d2246*d4611 + d1146*d1211*d5612 - d1146*d1212*d5611 + d1146*d2211*d4612 - d1146*d2212*d4611 - d1211*d2112*d4646 + d1211*d2146*d4612 + d1212*d2111*d4646 - d1212*d2146*d4611 - d1246*d2111*d4612 + d1246*d2112*d4611;
    double c = d1111*d1222*d4656 - d1111*d1256*d4622 - d1112*d1221*d4656 + d1112*d1256*d4621 + d1121*d1212*d4656 + d1121*d1222*d4646 - d1121*d1246*d4622 - d1121*d1256*d4612 - d1122*d1211*d4656 - d1122*d1221*d4646 + d1122*d1246*d4621 + d1122*d1256*d4611 + d1146*d1221*d4622 - d1146*d1222*d4621 + d1156*d1211*d4622 - d1156*d1212*d4621 + d1156*d1221*d4612 - d1156*d1222*d4611 + d1111*d1212*d5656 + d1111*d1222*d5646 - d1111*d1246*d5622 - d1111*d1256*d5612 + d1111*d2212*d4656 + d1111*d2222*d4646 - d1111*d2246*d4622 - d1111*d2256*d4612 - d1112*d1211*d5656 - d1112*d1221*d5646 + d1112*d1246*d5621 + d1112*d1256*d5611 - d1112*d2211*d4656 - d1112*d2221*d4646 + d1112*d2246*d4621 + d1112*d2256*d4611 + d1121*d1212*d5646 - d1121*d1246*d5612 + d1121*d2212*d4646 - d1121*d2246*d4612 - d1122*d1211*d5646 + d1122*d1246*d5611 - d1122*d2211*d4646 + d1122*d2246*d4611 + d1146*d1211*d5622 - d1146*d1212*d5621 + d1146*d1221*d5612 - d1146*d1222*d5611 + d1146*d2211*d4622 - d1146*d2212*d4621 + d1146*d2221*d4612 - d1146*d2222*d4611 + d1156*d1211*d5612 - d1156*d1212*d5611 + d1156*d2211*d4612 - d1156*d2212*d4611 - d1211*d2112*d4656 - d1211*d2122*d4646 + d1211*d2146*d4622 + d1211*d2156*d4612 + d1212*d2111*d4656 + d1212*d2121*d4646 - d1212*d2146*d4621 - d1212*d2156*d4611 - d1221*d2112*d4646 + d1221*d2146*d4612 + d1222*d2111*d4646 - d1222*d2146*d4611 - d1246*d2111*d4622 + d1246*d2112*d4621 - d1246*d2121*d4612 + d1246*d2122*d4611 - d1256*d2111*d4612 + d1256*d2112*d4611 + d1111*d2212*d5646 - d1111*d2246*d5612 - d1112*d2211*d5646 + d1112*d2246*d5611 + d1146*d2211*d5612 - d1146*d2212*d5611 - d1211*d2112*d5646 + d1211*d2146*d5612 + d1212*d2111*d5646 - d1212*d2146*d5611 - d1246*d2111*d5612 + d1246*d2112*d5611 + d2111*d2212*d4646 - d2111*d2246*d4612 - d2112*d2211*d4646 + d2112*d2246*d4611 + d2146*d2211*d4612 - d2146*d2212*d4611;
    double d = d1121*d1222*d4656 - d1121*d1256*d4622 - d1122*d1221*d4656 + d1122*d1256*d4621 + d1156*d1221*d4622 - d1156*d1222*d4621 + d1111*d1222*d5656 - d1111*d1256*d5622 + d1111*d2222*d4656 - d1111*d2256*d4622 - d1112*d1221*d5656 + d1112*d1256*d5621 - d1112*d2221*d4656 + d1112*d2256*d4621 + d1121*d1212*d5656 + d1121*d1222*d5646 - d1121*d1246*d5622 - d1121*d1256*d5612 + d1121*d2212*d4656 + d1121*d2222*d4646 - d1121*d2246*d4622 - d1121*d2256*d4612 - d1122*d1211*d5656 - d1122*d1221*d5646 + d1122*d1246*d5621 + d1122*d1256*d5611 - d1122*d2211*d4656 - d1122*d2221*d4646 + d1122*d2246*d4621 + d1122*d2256*d4611 + d1146*d1221*d5622 - d1146*d1222*d5621 + d1146*d2221*d4622 - d1146*d2222*d4621 + d1156*d1211*d5622 - d1156*d1212*d5621 + d1156*d1221*d5612 - d1156*d1222*d5611 + d1156*d2211*d4622 - d1156*d2212*d4621 + d1156*d2221*d4612 - d1156*d2222*d4611 - d1211*d2122*d4656 + d1211*d2156*d4622 + d1212*d2121*d4656 - d1212*d2156*d4621 - d1221*d2112*d4656 - d1221*d2122*d4646 + d1221*d2146*d4622 + d1221*d2156*d4612 + d1222*d2111*d4656 + d1222*d2121*d4646 - d1222*d2146*d4621 - d1222*d2156*d4611 - d1246*d2121*d4622 + d1246*d2122*d4621 - d1256*d2111*d4622 + d1256*d2112*d4621 - d1256*d2121*d4612 + d1256*d2122*d4611 + d1111*d2212*d5656 + d1111*d2222*d5646 - d1111*d2246*d5622 - d1111*d2256*d5612 - d1112*d2211*d5656 - d1112*d2221*d5646 + d1112*d2246*d5621 + d1112*d2256*d5611 + d1121*d2212*d5646 - d1121*d2246*d5612 - d1122*d2211*d5646 + d1122*d2246*d5611 + d1146*d2211*d5622 - d1146*d2212*d5621 + d1146*d2221*d5612 - d1146*d2222*d5611 + d1156*d2211*d5612 - d1156*d2212*d5611 - d1211*d2112*d5656 - d1211*d2122*d5646 + d1211*d2146*d5622 + d1211*d2156*d5612 + d1212*d2111*d5656 + d1212*d2121*d5646 - d1212*d2146*d5621 - d1212*d2156*d5611 - d1221*d2112*d5646 + d1221*d2146*d5612 + d1222*d2111*d5646 - d1222*d2146*d5611 - d1246*d2111*d5622 + d1246*d2112*d5621 - d1246*d2121*d5612 + d1246*d2122*d5611 - d1256*d2111*d5612 + d1256*d2112*d5611 + d2111*d2212*d4656 + d2111*d2222*d4646 - d2111*d2246*d4622 - d2111*d2256*d4612 - d2112*d2211*d4656 - d2112*d2221*d4646 + d2112*d2246*d4621 + d2112*d2256*d4611 + d2121*d2212*d4646 - d2121*d2246*d4612 - d2122*d2211*d4646 + d2122*d2246*d4611 + d2146*d2211*d4622 - d2146*d2212*d4621 + d2146*d2221*d4612 - d2146*d2222*d4611 + d2156*d2211*d4612 - d2156*d2212*d4611 + d2111*d2212*d5646 - d2111*d2246*d5612 - d2112*d2211*d5646 + d2112*d2246*d5611 + d2146*d2211*d5612 - d2146*d2212*d5611;
    double e = d1121*d1222*d5656 - d1121*d1256*d5622 + d1121*d2222*d4656 - d1121*d2256*d4622 - d1122*d1221*d5656 + d1122*d1256*d5621 - d1122*d2221*d4656 + d1122*d2256*d4621 + d1156*d1221*d5622 - d1156*d1222*d5621 + d1156*d2221*d4622 - d1156*d2222*d4621 - d1221*d2122*d4656 + d1221*d2156*d4622 + d1222*d2121*d4656 - d1222*d2156*d4621 - d1256*d2121*d4622 + d1256*d2122*d4621 + d1111*d2222*d5656 - d1111*d2256*d5622 - d1112*d2221*d5656 + d1112*d2256*d5621 + d1121*d2212*d5656 + d1121*d2222*d5646 - d1121*d2246*d5622 - d1121*d2256*d5612 - d1122*d2211*d5656 - d1122*d2221*d5646 + d1122*d2246*d5621 + d1122*d2256*d5611 + d1146*d2221*d5622 - d1146*d2222*d5621 + d1156*d2211*d5622 - d1156*d2212*d5621 + d1156*d2221*d5612 - d1156*d2222*d5611 - d1211*d2122*d5656 + d1211*d2156*d5622 + d1212*d2121*d5656 - d1212*d2156*d5621 - d1221*d2112*d5656 - d1221*d2122*d5646 + d1221*d2146*d5622 + d1221*d2156*d5612 + d1222*d2111*d5656 + d1222*d2121*d5646 - d1222*d2146*d5621 - d1222*d2156*d5611 - d1246*d2121*d5622 + d1246*d2122*d5621 - d1256*d2111*d5622 + d1256*d2112*d5621 - d1256*d2121*d5612 + d1256*d2122*d5611 + d2111*d2222*d4656 - d2111*d2256*d4622 - d2112*d2221*d4656 + d2112*d2256*d4621 + d2121*d2212*d4656 + d2121*d2222*d4646 - d2121*d2246*d4622 - d2121*d2256*d4612 - d2122*d2211*d4656 - d2122*d2221*d4646 + d2122*d2246*d4621 + d2122*d2256*d4611 + d2146*d2221*d4622 - d2146*d2222*d4621 + d2156*d2211*d4622 - d2156*d2212*d4621 + d2156*d2221*d4612 - d2156*d2222*d4611 + d2111*d2212*d5656 + d2111*d2222*d5646 - d2111*d2246*d5622 - d2111*d2256*d5612 - d2112*d2211*d5656 - d2112*d2221*d5646 + d2112*d2246*d5621 + d2112*d2256*d5611 + d2121*d2212*d5646 - d2121*d2246*d5612 - d2122*d2211*d5646 + d2122*d2246*d5611 + d2146*d2211*d5622 - d2146*d2212*d5621 + d2146*d2221*d5612 - d2146*d2222*d5611 + d2156*d2211*d5612 - d2156*d2212*d5611;
    double f = d1121*d2222*d5656 - d1121*d2256*d5622 - d1122*d2221*d5656 + d1122*d2256*d5621 + d1156*d2221*d5622 - d1156*d2222*d5621 - d1221*d2122*d5656 + d1221*d2156*d5622 + d1222*d2121*d5656 - d1222*d2156*d5621 - d1256*d2121*d5622 + d1256*d2122*d5621 + d2121*d2222*d4656 - d2121*d2256*d4622 - d2122*d2221*d4656 + d2122*d2256*d4621 + d2156*d2221*d4622 - d2156*d2222*d4621 + d2111*d2222*d5656 - d2111*d2256*d5622 - d2112*d2221*d5656 + d2112*d2256*d5621 + d2121*d2212*d5656 + d2121*d2222*d5646 - d2121*d2246*d5622 - d2121*d2256*d5612 - d2122*d2211*d5656 - d2122*d2221*d5646 + d2122*d2246*d5621 + d2122*d2256*d5611 + d2146*d2221*d5622 - d2146*d2222*d5621 + d2156*d2211*d5622 - d2156*d2212*d5621 + d2156*d2221*d5612 - d2156*d2222*d5611;
    double g = d2121*d2222*d5656 - d2121*d2256*d5622 - d2122*d2221*d5656 + d2122*d2256*d5621 + d2156*d2221*d5622 - d2156*d2222*d5621;
    
    double[] array = new double[]{a,b,c,d,e,f,g};
    NonLinearNewtonSolverMicroPolarCartesianParX solver = new NonLinearNewtonSolverMicroPolarCartesianParX(array);
    double x = solver.execute();
    auxDirection.setElement(0, x);
    auxDirection.setElement(1, 1);
    
    //evaluating the function at found minimum
    double evalFunction = a * Math.pow(x, 6) + b * Math.pow(x, 5) + c * Math.pow(x, 4) + d * Math.pow(x, 3) 
        + e * Math.pow(x, 2) + f * x + g;
        
    //checking if minimum corresponds to an incipient weak discontinuity
    if (evalFunction < 1e-15) {
      surfaceDirection.setElement(0, x);
      surfaceDirection.setElement(1, 1);
      surfaceDirection.setElement(2, 0);
      return true;
    } else {
      return false;
    }
  }

  private boolean checkFaceWithYConstant(Tensor ct) {
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d1112 = ct.getValue(1, 1, 1, 2);
    double d1121 = ct.getValue(1, 1, 2, 1);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d1146 = ct.getValue(1, 1, 4, 6);
    double d1156 = ct.getValue(1, 1, 5, 6);
    
    double d1211 = ct.getValue(1, 2, 1, 1);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d1221 = ct.getValue(1, 2, 2, 1);
    double d1222 = ct.getValue(1, 2, 2, 2);
    double d1246 = ct.getValue(1, 2, 4, 6);
    double d1256 = ct.getValue(1, 2, 5, 6);
    
    double d2111 = ct.getValue(2, 1, 1, 1);
    double d2112 = ct.getValue(2, 1, 1, 2);
    double d2121 = ct.getValue(2, 1, 2, 1);
    double d2122 = ct.getValue(2, 1, 2, 2);
    double d2146 = ct.getValue(2, 1, 4, 6);
    double d2156 = ct.getValue(2, 1, 5, 6);
    
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d2212 = ct.getValue(2, 2, 1, 2);
    double d2221 = ct.getValue(2, 2, 2, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    double d2246 = ct.getValue(2, 2, 4, 6);
    double d2256 = ct.getValue(2, 2, 5, 6);
    
    double d4611 = ct.getValue(4, 6, 1, 1);
    double d4612 = ct.getValue(4, 6, 1, 2);
    double d4621 = ct.getValue(4, 6, 2, 1);
    double d4622 = ct.getValue(4, 6, 2, 2);
    double d4646 = ct.getValue(4, 6, 4, 6);
    double d4656 = ct.getValue(4, 6, 5, 6);
    
    double d5611 = ct.getValue(5, 6, 1, 1);
    double d5612 = ct.getValue(5, 6, 1, 2);
    double d5621 = ct.getValue(5, 6, 2, 1);
    double d5622 = ct.getValue(5, 6, 2, 2);
    double d5646 = ct.getValue(5, 6, 4, 6);
    double d5656 = ct.getValue(5, 6, 5, 6);
    
    double a = d1111*d1212*d4646 - d1111*d1246*d4612 - d1112*d1211*d4646 + d1112*d1246*d4611 + d1146*d1211*d4612 - d1146*d1212*d4611;
    double b = d1111*d1212*d4656 + d1111*d1222*d4646 - d1111*d1246*d4622 - d1111*d1256*d4612 - d1112*d1211*d4656 - d1112*d1221*d4646 + d1112*d1246*d4621 + d1112*d1256*d4611 + d1121*d1212*d4646 - d1121*d1246*d4612 - d1122*d1211*d4646 + d1122*d1246*d4611 + d1146*d1211*d4622 - d1146*d1212*d4621 + d1146*d1221*d4612 - d1146*d1222*d4611 + d1156*d1211*d4612 - d1156*d1212*d4611 + d1111*d1212*d5646 - d1111*d1246*d5612 + d1111*d2212*d4646 - d1111*d2246*d4612 - d1112*d1211*d5646 + d1112*d1246*d5611 - d1112*d2211*d4646 + d1112*d2246*d4611 + d1146*d1211*d5612 - d1146*d1212*d5611 + d1146*d2211*d4612 - d1146*d2212*d4611 - d1211*d2112*d4646 + d1211*d2146*d4612 + d1212*d2111*d4646 - d1212*d2146*d4611 - d1246*d2111*d4612 + d1246*d2112*d4611;
    double c = d1111*d1222*d4656 - d1111*d1256*d4622 - d1112*d1221*d4656 + d1112*d1256*d4621 + d1121*d1212*d4656 + d1121*d1222*d4646 - d1121*d1246*d4622 - d1121*d1256*d4612 - d1122*d1211*d4656 - d1122*d1221*d4646 + d1122*d1246*d4621 + d1122*d1256*d4611 + d1146*d1221*d4622 - d1146*d1222*d4621 + d1156*d1211*d4622 - d1156*d1212*d4621 + d1156*d1221*d4612 - d1156*d1222*d4611 + d1111*d1212*d5656 + d1111*d1222*d5646 - d1111*d1246*d5622 - d1111*d1256*d5612 + d1111*d2212*d4656 + d1111*d2222*d4646 - d1111*d2246*d4622 - d1111*d2256*d4612 - d1112*d1211*d5656 - d1112*d1221*d5646 + d1112*d1246*d5621 + d1112*d1256*d5611 - d1112*d2211*d4656 - d1112*d2221*d4646 + d1112*d2246*d4621 + d1112*d2256*d4611 + d1121*d1212*d5646 - d1121*d1246*d5612 + d1121*d2212*d4646 - d1121*d2246*d4612 - d1122*d1211*d5646 + d1122*d1246*d5611 - d1122*d2211*d4646 + d1122*d2246*d4611 + d1146*d1211*d5622 - d1146*d1212*d5621 + d1146*d1221*d5612 - d1146*d1222*d5611 + d1146*d2211*d4622 - d1146*d2212*d4621 + d1146*d2221*d4612 - d1146*d2222*d4611 + d1156*d1211*d5612 - d1156*d1212*d5611 + d1156*d2211*d4612 - d1156*d2212*d4611 - d1211*d2112*d4656 - d1211*d2122*d4646 + d1211*d2146*d4622 + d1211*d2156*d4612 + d1212*d2111*d4656 + d1212*d2121*d4646 - d1212*d2146*d4621 - d1212*d2156*d4611 - d1221*d2112*d4646 + d1221*d2146*d4612 + d1222*d2111*d4646 - d1222*d2146*d4611 - d1246*d2111*d4622 + d1246*d2112*d4621 - d1246*d2121*d4612 + d1246*d2122*d4611 - d1256*d2111*d4612 + d1256*d2112*d4611 + d1111*d2212*d5646 - d1111*d2246*d5612 - d1112*d2211*d5646 + d1112*d2246*d5611 + d1146*d2211*d5612 - d1146*d2212*d5611 - d1211*d2112*d5646 + d1211*d2146*d5612 + d1212*d2111*d5646 - d1212*d2146*d5611 - d1246*d2111*d5612 + d1246*d2112*d5611 + d2111*d2212*d4646 - d2111*d2246*d4612 - d2112*d2211*d4646 + d2112*d2246*d4611 + d2146*d2211*d4612 - d2146*d2212*d4611;
    double d = d1121*d1222*d4656 - d1121*d1256*d4622 - d1122*d1221*d4656 + d1122*d1256*d4621 + d1156*d1221*d4622 - d1156*d1222*d4621 + d1111*d1222*d5656 - d1111*d1256*d5622 + d1111*d2222*d4656 - d1111*d2256*d4622 - d1112*d1221*d5656 + d1112*d1256*d5621 - d1112*d2221*d4656 + d1112*d2256*d4621 + d1121*d1212*d5656 + d1121*d1222*d5646 - d1121*d1246*d5622 - d1121*d1256*d5612 + d1121*d2212*d4656 + d1121*d2222*d4646 - d1121*d2246*d4622 - d1121*d2256*d4612 - d1122*d1211*d5656 - d1122*d1221*d5646 + d1122*d1246*d5621 + d1122*d1256*d5611 - d1122*d2211*d4656 - d1122*d2221*d4646 + d1122*d2246*d4621 + d1122*d2256*d4611 + d1146*d1221*d5622 - d1146*d1222*d5621 + d1146*d2221*d4622 - d1146*d2222*d4621 + d1156*d1211*d5622 - d1156*d1212*d5621 + d1156*d1221*d5612 - d1156*d1222*d5611 + d1156*d2211*d4622 - d1156*d2212*d4621 + d1156*d2221*d4612 - d1156*d2222*d4611 - d1211*d2122*d4656 + d1211*d2156*d4622 + d1212*d2121*d4656 - d1212*d2156*d4621 - d1221*d2112*d4656 - d1221*d2122*d4646 + d1221*d2146*d4622 + d1221*d2156*d4612 + d1222*d2111*d4656 + d1222*d2121*d4646 - d1222*d2146*d4621 - d1222*d2156*d4611 - d1246*d2121*d4622 + d1246*d2122*d4621 - d1256*d2111*d4622 + d1256*d2112*d4621 - d1256*d2121*d4612 + d1256*d2122*d4611 + d1111*d2212*d5656 + d1111*d2222*d5646 - d1111*d2246*d5622 - d1111*d2256*d5612 - d1112*d2211*d5656 - d1112*d2221*d5646 + d1112*d2246*d5621 + d1112*d2256*d5611 + d1121*d2212*d5646 - d1121*d2246*d5612 - d1122*d2211*d5646 + d1122*d2246*d5611 + d1146*d2211*d5622 - d1146*d2212*d5621 + d1146*d2221*d5612 - d1146*d2222*d5611 + d1156*d2211*d5612 - d1156*d2212*d5611 - d1211*d2112*d5656 - d1211*d2122*d5646 + d1211*d2146*d5622 + d1211*d2156*d5612 + d1212*d2111*d5656 + d1212*d2121*d5646 - d1212*d2146*d5621 - d1212*d2156*d5611 - d1221*d2112*d5646 + d1221*d2146*d5612 + d1222*d2111*d5646 - d1222*d2146*d5611 - d1246*d2111*d5622 + d1246*d2112*d5621 - d1246*d2121*d5612 + d1246*d2122*d5611 - d1256*d2111*d5612 + d1256*d2112*d5611 + d2111*d2212*d4656 + d2111*d2222*d4646 - d2111*d2246*d4622 - d2111*d2256*d4612 - d2112*d2211*d4656 - d2112*d2221*d4646 + d2112*d2246*d4621 + d2112*d2256*d4611 + d2121*d2212*d4646 - d2121*d2246*d4612 - d2122*d2211*d4646 + d2122*d2246*d4611 + d2146*d2211*d4622 - d2146*d2212*d4621 + d2146*d2221*d4612 - d2146*d2222*d4611 + d2156*d2211*d4612 - d2156*d2212*d4611 + d2111*d2212*d5646 - d2111*d2246*d5612 - d2112*d2211*d5646 + d2112*d2246*d5611 + d2146*d2211*d5612 - d2146*d2212*d5611;
    double e = d1121*d1222*d5656 - d1121*d1256*d5622 + d1121*d2222*d4656 - d1121*d2256*d4622 - d1122*d1221*d5656 + d1122*d1256*d5621 - d1122*d2221*d4656 + d1122*d2256*d4621 + d1156*d1221*d5622 - d1156*d1222*d5621 + d1156*d2221*d4622 - d1156*d2222*d4621 - d1221*d2122*d4656 + d1221*d2156*d4622 + d1222*d2121*d4656 - d1222*d2156*d4621 - d1256*d2121*d4622 + d1256*d2122*d4621 + d1111*d2222*d5656 - d1111*d2256*d5622 - d1112*d2221*d5656 + d1112*d2256*d5621 + d1121*d2212*d5656 + d1121*d2222*d5646 - d1121*d2246*d5622 - d1121*d2256*d5612 - d1122*d2211*d5656 - d1122*d2221*d5646 + d1122*d2246*d5621 + d1122*d2256*d5611 + d1146*d2221*d5622 - d1146*d2222*d5621 + d1156*d2211*d5622 - d1156*d2212*d5621 + d1156*d2221*d5612 - d1156*d2222*d5611 - d1211*d2122*d5656 + d1211*d2156*d5622 + d1212*d2121*d5656 - d1212*d2156*d5621 - d1221*d2112*d5656 - d1221*d2122*d5646 + d1221*d2146*d5622 + d1221*d2156*d5612 + d1222*d2111*d5656 + d1222*d2121*d5646 - d1222*d2146*d5621 - d1222*d2156*d5611 - d1246*d2121*d5622 + d1246*d2122*d5621 - d1256*d2111*d5622 + d1256*d2112*d5621 - d1256*d2121*d5612 + d1256*d2122*d5611 + d2111*d2222*d4656 - d2111*d2256*d4622 - d2112*d2221*d4656 + d2112*d2256*d4621 + d2121*d2212*d4656 + d2121*d2222*d4646 - d2121*d2246*d4622 - d2121*d2256*d4612 - d2122*d2211*d4656 - d2122*d2221*d4646 + d2122*d2246*d4621 + d2122*d2256*d4611 + d2146*d2221*d4622 - d2146*d2222*d4621 + d2156*d2211*d4622 - d2156*d2212*d4621 + d2156*d2221*d4612 - d2156*d2222*d4611 + d2111*d2212*d5656 + d2111*d2222*d5646 - d2111*d2246*d5622 - d2111*d2256*d5612 - d2112*d2211*d5656 - d2112*d2221*d5646 + d2112*d2246*d5621 + d2112*d2256*d5611 + d2121*d2212*d5646 - d2121*d2246*d5612 - d2122*d2211*d5646 + d2122*d2246*d5611 + d2146*d2211*d5622 - d2146*d2212*d5621 + d2146*d2221*d5612 - d2146*d2222*d5611 + d2156*d2211*d5612 - d2156*d2212*d5611;
    double f = d1121*d2222*d5656 - d1121*d2256*d5622 - d1122*d2221*d5656 + d1122*d2256*d5621 + d1156*d2221*d5622 - d1156*d2222*d5621 - d1221*d2122*d5656 + d1221*d2156*d5622 + d1222*d2121*d5656 - d1222*d2156*d5621 - d1256*d2121*d5622 + d1256*d2122*d5621 + d2121*d2222*d4656 - d2121*d2256*d4622 - d2122*d2221*d4656 + d2122*d2256*d4621 + d2156*d2221*d4622 - d2156*d2222*d4621 + d2111*d2222*d5656 - d2111*d2256*d5622 - d2112*d2221*d5656 + d2112*d2256*d5621 + d2121*d2212*d5656 + d2121*d2222*d5646 - d2121*d2246*d5622 - d2121*d2256*d5612 - d2122*d2211*d5656 - d2122*d2221*d5646 + d2122*d2246*d5621 + d2122*d2256*d5611 + d2146*d2221*d5622 - d2146*d2222*d5621 + d2156*d2211*d5622 - d2156*d2212*d5621 + d2156*d2221*d5612 - d2156*d2222*d5611;
    double g = d2121*d2222*d5656 - d2121*d2256*d5622 - d2122*d2221*d5656 + d2122*d2256*d5621 + d2156*d2221*d5622 - d2156*d2222*d5621;
    
    double[] array = new double[]{a,b,c,d,e,f,g};
    NonLinearNewtonSolverMicroPolarCartesianParY solver = new NonLinearNewtonSolverMicroPolarCartesianParY(array);
    double y = solver.execute();
    auxDirection.setElement(0, 1);
    auxDirection.setElement(1, y);
    
    //evaluating the function at found minimum
    double evalFunction = a + b * y + c * Math.pow(y, 2) + d * Math.pow(y, 3) + e * Math.pow(y, 4) + f * Math.pow(y, 5) 
        + g * Math.pow(y, 6);
        
    //checking if minimum corresponds to an incipient weak discontinuity
    if (evalFunction < 1e-15) {
      surfaceDirection.setElement(0, 1);
      surfaceDirection.setElement(1, y);
      surfaceDirection.setElement(2, 0);
      return true;
    } else {
      return false;
    }
  }

  public boolean checkPlaneElementOrtiz1987(Tensor ct) {
    
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    //new componentes
    double d1112 = ct.getValue(1, 1, 1, 2);
    double d1222 = ct.getValue(1, 2, 2, 2);
    double d1211 = ct.getValue(1, 2, 1, 1);
    double d2212 = ct.getValue(2, 2, 1, 2);
    
    double a0 = d1111*d1212 - d1112*d1211;
    double a1 = d1111*d1222 + d1111*d2212 - d1112*d2211 - d1122*d1211;
    double a2 = d1111*d2222 + d1112*d1222 + d1211*d2212 - d1122*d1212 - d1122*d2211 - d1212*d2211;
    double a3 = d1112*d2222 + d1211*d2222 - d1122*d2212 - d1222*d2211;
    double a4 = d1212*d2222 - d2212*d1222;
    
    double a = 4*a4;
    double b = 3*a3;
    double c = 2*a2;
    double d = a1;
    
    double delta = 18*a*b*c*d - 4*b*b*b*d + b*b*c*c - 4*a*c*c*c - 27*a*a*d*d;
    
    IVector roots = new IVector(3);
    if(delta > 0) { //three real roots
      LinearEquationSystems l = new LinearEquationSystems();
      roots = l.cardanMethod(b/a, c/a, d/a);
    } else if(delta < 0) { //one real root
      double p = (3*a*c - b*b)/(3*a*a);
      double q = (2*b*b*b - 9*a*b*c + 27*a*a*d)/(27*a*a*a);
      
      double u = Math.cbrt(-q/2 + (Math.sqrt((q*q)/4) + (p*p*p)/27));
      double v = Math.cbrt(-q/2 - (Math.sqrt((q*q)/4) + (p*p*p)/27));
      
      double verif = (q*q)/4 + (p*p*p)/27;
      
      if(verif > 0) {
        double t = u*v;
        double real_root = t - b/(3*a);
        roots.setElement(0, real_root);
      }
    }
    
    for(int i = 0; i < roots.getSize(); i++) {
      double x = roots.getElement(i);
      double eval_function = a4*x*x*x*x + a3*x*x*x + a2*x*x + a1*x + a0;
      if(eval_function < 0) {
        double theta = Math.atan(x);
        auxDirection.setElement(0, Math.cos(theta));
        auxDirection.setElement(1, Math.sin(theta));
        return true;
      }
    }
    return false;
  }
  
  
  public boolean checkPlaneElement(Tensor ct) {
    
    //creating variables for each component of fourth-order tangent stiffness tensor
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d2112 = ct.getValue(2, 1, 1, 2);
    double d3113 = ct.getValue(3, 1, 1, 3);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d2121 = ct.getValue(2, 1, 2, 1);
    double d1133 = ct.getValue(1, 1, 3, 3);
    double d3131 = ct.getValue(3, 1, 3, 1);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d1221 = ct.getValue(1, 2, 2, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    double d3223 = ct.getValue(3, 2, 2, 3);
    double d2233 = ct.getValue(2, 2, 3, 3);
    double d3232 = ct.getValue(3, 2, 3, 2);
    double d1313 = ct.getValue(1, 3, 1, 3);
    double d3311 = ct.getValue(3, 3, 1, 1);
    double d2323 = ct.getValue(2, 3, 2, 3);
    double d3322 = ct.getValue(3, 3, 2, 2);
    double d1331 = ct.getValue(1, 3, 3, 1);
    double d2332 = ct.getValue(2, 3, 3, 2);
    double d3333 = ct.getValue(3, 3, 3, 3);
    
    //coefficients of polynomial expression
    double a = d3113*d3223*d3333;
    double b = - d1133*d1313*d3223 + d1111*d3223*d3333 - d1133*d3223*d3311 + d1221*d3113*d3333 - d1313*d3131*d3223 + d1331*d3113*d3223 - d3131*d3223*d3311;
    double c = - d2233*d2323*d3113 + d2112*d3223*d3333 + d2222*d3113*d3333 - d2233*d3113*d3322 - d2323*d3113*d3232 + d2332*d3113*d3223 - d3113*d3232*d3322;
    double d = + d1122*d1313*d2233 + d1133*d1212*d2323 - d1133*d1313*d2222 - d1111*d2233*d2323 - d1122*d1212*d3333 + d1122*d1313*d3232 + d1133*d1212*d3322 + d1133*d2211*d2323 + d1313*d2121*d2233 + d1111*d2222*d3333 - d1111*d2233*d3322 - d1111*d2323*d3232 + d1111*d2332*d3223 - d1122*d2211*d3333 + d1122*d2233*d3311 + d1133*d2211*d3322 - d1133*d2222*d3311 - d1212*d2121*d3333 + d1212*d2323*d3131 + d1221*d2112*d3333 + d1221*d2332*d3113 + d1313*d2121*d3232 - d1313*d2222*d3131 + d1331*d2112*d3223 + d1331*d2222*d3113 - d1111*d3232*d3322 + d1122*d3232*d3311 + d1212*d3131*d3322 - d2121*d2211*d3333 + d2121*d2233*d3311 + d2211*d2323*d3131 + d2121*d3232*d3311 + d2211*d3131*d3322 - d2222*d3131*d3311;
    double e = - d1122*d1212*d2332 + d1111*d2222*d2332 - d1122*d2211*d2332 - d1212*d2121*d2332 + d1221*d2112*d2332 + d1331*d2112*d2222 - d2121*d2211*d2332;
    double f = - d1133*d1221*d1313 + d1111*d1221*d3333 + d1111*d1331*d3223 - d1133*d1221*d3311 - d1221*d1313*d3131 + d1221*d1331*d3113 - d1221*d3131*d3311;
    double g = - d2112*d2233*d2323 + d2112*d2222*d3333 - d2112*d2233*d3322 - d2112*d2323*d3232 + d2112*d2332*d3223 + d2222*d2332*d3113 - d2112*d3232*d3322;
    double h = - d1122*d1212*d1331 + d1111*d1221*d2332 + d1111*d1331*d2222 - d1122*d1331*d2211 - d1212*d1331*d2121 + d1221*d1331*d2112 - d1331*d2121*d2211;
    double l = d1111*d1221*d1331;
    double m = d2112*d2222*d2332;
    
    //solving minimization problem
    double[] array = new double[]{a,b,c,d,e,f,g,h,l,m};
    NonLinearSolverPlane solver = new NonLinearSolverPlane(array);
    auxDirection = solver.execute();
    double x = auxDirection.getElement(0);
    double y = auxDirection.getElement(1);
    
    //checking if minimum is within parametric space
    if(x < -1 || x > 1 || y < -1 || y > 1) {
      return false;
    }
    
    //evaluating function at found minimum
    double evalFunction = a + b*Math.pow(x, 2) + c*Math.pow(y, 2) + d*Math.pow(x, 2)*Math.pow(y, 2) + e*Math.pow(x, 2)*Math.pow(y, 4) + f*Math.pow(x, 4) + g*Math.pow(y, 4) + h*Math.pow(x, 4)*Math.pow(y, 2) + l*Math.pow(x, 6) + m*Math.pow(y, 6);
        
    //checking if minimum corresponds to an incipient weak discontinuity
    if(evalFunction <= 0) {
      return true;
    } else {
      return false;
    }
  }
  
public boolean checkPlaneElementAdapted(Tensor ct) {
    
    //creating variables for each component of fourth-order tangent stiffness tensor
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d2112 = ct.getValue(2, 1, 1, 2);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d2121 = ct.getValue(2, 1, 2, 1);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d1221 = ct.getValue(1, 2, 2, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    
    //coefficients of polynomial expression
    double a = d1111*d1221;
    double b = d2112*d2222;
    double c =  - d1122*d1212 + d1111*d2222 - d1212*d2121 + d1221*d2112 - d1122*d2211 - d2121*d2211;
    
    //solving minimization problem
    double[] array = new double[]{a,b,c};
    NonLinearSolverPlaneAdapted solver = new NonLinearSolverPlaneAdapted(array);
    auxDirection = solver.execute();
    double x = auxDirection.getElement(0);
    double y = auxDirection.getElement(1);
    
    //checking if minimum is within parametric space
    if(x < -1 || x > 1 || y < -1 || y > 1) {
      return false;
    }
    
    //evaluating function at found minimum
    double evalFunction = a*Math.pow(x, 4) + b*Math.pow(y, 4) + c*Math.pow(x, 2)*Math.pow(y, 2);
         
    //checking if minimum corresponds to an incipient weak discontinuity
    if(evalFunction <= 0) {
      return true;
    } else {
      return false;
    }
  }

  public boolean checkPlaneElementMicroPolar(Tensor ct) {
    double d1111 = ct.getValue(1, 1, 1, 1);
    double d1112 = ct.getValue(1, 1, 1, 2);
    double d1121 = ct.getValue(1, 1, 2, 1);
    double d1122 = ct.getValue(1, 1, 2, 2);
    double d1146 = ct.getValue(1, 1, 4, 6);
    double d1156 = ct.getValue(1, 1, 5, 6);
    
    double d1211 = ct.getValue(1, 2, 1, 1);
    double d1212 = ct.getValue(1, 2, 1, 2);
    double d1221 = ct.getValue(1, 2, 2, 1);
    double d1222 = ct.getValue(1, 2, 2, 2);
    double d1246 = ct.getValue(1, 2, 4, 6);
    double d1256 = ct.getValue(1, 2, 5, 6);
    
    double d2111 = ct.getValue(2, 1, 1, 1);
    double d2112 = ct.getValue(2, 1, 1, 2);
    double d2121 = ct.getValue(2, 1, 2, 1);
    double d2122 = ct.getValue(2, 1, 2, 2);
    double d2146 = ct.getValue(2, 1, 4, 6);
    double d2156 = ct.getValue(2, 1, 5, 6);
    
    double d2211 = ct.getValue(2, 2, 1, 1);
    double d2212 = ct.getValue(2, 2, 1, 2);
    double d2221 = ct.getValue(2, 2, 2, 1);
    double d2222 = ct.getValue(2, 2, 2, 2);
    double d2246 = ct.getValue(2, 2, 4, 6);
    double d2256 = ct.getValue(2, 2, 5, 6);
    
    double d4611 = ct.getValue(4, 6, 1, 1);
    double d4612 = ct.getValue(4, 6, 1, 2);
    double d4621 = ct.getValue(4, 6, 2, 1);
    double d4622 = ct.getValue(4, 6, 2, 2);
    double d4646 = ct.getValue(4, 6, 4, 6);
    double d4656 = ct.getValue(4, 6, 5, 6);
    
    double d5611 = ct.getValue(5, 6, 1, 1);
    double d5612 = ct.getValue(5, 6, 1, 2);
    double d5621 = ct.getValue(5, 6, 2, 1);
    double d5622 = ct.getValue(5, 6, 2, 2);
    double d5646 = ct.getValue(5, 6, 4, 6);
    double d5656 = ct.getValue(5, 6, 5, 6);
    
    double a = d1111*d1212*d4646 - d1111*d1246*d4612 - d1112*d1211*d4646 + d1112*d1246*d4611 + d1146*d1211*d4612 - d1146*d1212*d4611;
    double b = d1111*d1212*d4656 + d1111*d1222*d4646 - d1111*d1246*d4622 - d1111*d1256*d4612 - d1112*d1211*d4656 - d1112*d1221*d4646 + d1112*d1246*d4621 + d1112*d1256*d4611 + d1121*d1212*d4646 - d1121*d1246*d4612 - d1122*d1211*d4646 + d1122*d1246*d4611 + d1146*d1211*d4622 - d1146*d1212*d4621 + d1146*d1221*d4612 - d1146*d1222*d4611 + d1156*d1211*d4612 - d1156*d1212*d4611 + d1111*d1212*d5646 - d1111*d1246*d5612 + d1111*d2212*d4646 - d1111*d2246*d4612 - d1112*d1211*d5646 + d1112*d1246*d5611 - d1112*d2211*d4646 + d1112*d2246*d4611 + d1146*d1211*d5612 - d1146*d1212*d5611 + d1146*d2211*d4612 - d1146*d2212*d4611 - d1211*d2112*d4646 + d1211*d2146*d4612 + d1212*d2111*d4646 - d1212*d2146*d4611 - d1246*d2111*d4612 + d1246*d2112*d4611;
    double c = d1111*d1222*d4656 - d1111*d1256*d4622 - d1112*d1221*d4656 + d1112*d1256*d4621 + d1121*d1212*d4656 + d1121*d1222*d4646 - d1121*d1246*d4622 - d1121*d1256*d4612 - d1122*d1211*d4656 - d1122*d1221*d4646 + d1122*d1246*d4621 + d1122*d1256*d4611 + d1146*d1221*d4622 - d1146*d1222*d4621 + d1156*d1211*d4622 - d1156*d1212*d4621 + d1156*d1221*d4612 - d1156*d1222*d4611 + d1111*d1212*d5656 + d1111*d1222*d5646 - d1111*d1246*d5622 - d1111*d1256*d5612 + d1111*d2212*d4656 + d1111*d2222*d4646 - d1111*d2246*d4622 - d1111*d2256*d4612 - d1112*d1211*d5656 - d1112*d1221*d5646 + d1112*d1246*d5621 + d1112*d1256*d5611 - d1112*d2211*d4656 - d1112*d2221*d4646 + d1112*d2246*d4621 + d1112*d2256*d4611 + d1121*d1212*d5646 - d1121*d1246*d5612 + d1121*d2212*d4646 - d1121*d2246*d4612 - d1122*d1211*d5646 + d1122*d1246*d5611 - d1122*d2211*d4646 + d1122*d2246*d4611 + d1146*d1211*d5622 - d1146*d1212*d5621 + d1146*d1221*d5612 - d1146*d1222*d5611 + d1146*d2211*d4622 - d1146*d2212*d4621 + d1146*d2221*d4612 - d1146*d2222*d4611 + d1156*d1211*d5612 - d1156*d1212*d5611 + d1156*d2211*d4612 - d1156*d2212*d4611 - d1211*d2112*d4656 - d1211*d2122*d4646 + d1211*d2146*d4622 + d1211*d2156*d4612 + d1212*d2111*d4656 + d1212*d2121*d4646 - d1212*d2146*d4621 - d1212*d2156*d4611 - d1221*d2112*d4646 + d1221*d2146*d4612 + d1222*d2111*d4646 - d1222*d2146*d4611 - d1246*d2111*d4622 + d1246*d2112*d4621 - d1246*d2121*d4612 + d1246*d2122*d4611 - d1256*d2111*d4612 + d1256*d2112*d4611 + d1111*d2212*d5646 - d1111*d2246*d5612 - d1112*d2211*d5646 + d1112*d2246*d5611 + d1146*d2211*d5612 - d1146*d2212*d5611 - d1211*d2112*d5646 + d1211*d2146*d5612 + d1212*d2111*d5646 - d1212*d2146*d5611 - d1246*d2111*d5612 + d1246*d2112*d5611 + d2111*d2212*d4646 - d2111*d2246*d4612 - d2112*d2211*d4646 + d2112*d2246*d4611 + d2146*d2211*d4612 - d2146*d2212*d4611;
    double d = d1121*d1222*d4656 - d1121*d1256*d4622 - d1122*d1221*d4656 + d1122*d1256*d4621 + d1156*d1221*d4622 - d1156*d1222*d4621 + d1111*d1222*d5656 - d1111*d1256*d5622 + d1111*d2222*d4656 - d1111*d2256*d4622 - d1112*d1221*d5656 + d1112*d1256*d5621 - d1112*d2221*d4656 + d1112*d2256*d4621 + d1121*d1212*d5656 + d1121*d1222*d5646 - d1121*d1246*d5622 - d1121*d1256*d5612 + d1121*d2212*d4656 + d1121*d2222*d4646 - d1121*d2246*d4622 - d1121*d2256*d4612 - d1122*d1211*d5656 - d1122*d1221*d5646 + d1122*d1246*d5621 + d1122*d1256*d5611 - d1122*d2211*d4656 - d1122*d2221*d4646 + d1122*d2246*d4621 + d1122*d2256*d4611 + d1146*d1221*d5622 - d1146*d1222*d5621 + d1146*d2221*d4622 - d1146*d2222*d4621 + d1156*d1211*d5622 - d1156*d1212*d5621 + d1156*d1221*d5612 - d1156*d1222*d5611 + d1156*d2211*d4622 - d1156*d2212*d4621 + d1156*d2221*d4612 - d1156*d2222*d4611 - d1211*d2122*d4656 + d1211*d2156*d4622 + d1212*d2121*d4656 - d1212*d2156*d4621 - d1221*d2112*d4656 - d1221*d2122*d4646 + d1221*d2146*d4622 + d1221*d2156*d4612 + d1222*d2111*d4656 + d1222*d2121*d4646 - d1222*d2146*d4621 - d1222*d2156*d4611 - d1246*d2121*d4622 + d1246*d2122*d4621 - d1256*d2111*d4622 + d1256*d2112*d4621 - d1256*d2121*d4612 + d1256*d2122*d4611 + d1111*d2212*d5656 + d1111*d2222*d5646 - d1111*d2246*d5622 - d1111*d2256*d5612 - d1112*d2211*d5656 - d1112*d2221*d5646 + d1112*d2246*d5621 + d1112*d2256*d5611 + d1121*d2212*d5646 - d1121*d2246*d5612 - d1122*d2211*d5646 + d1122*d2246*d5611 + d1146*d2211*d5622 - d1146*d2212*d5621 + d1146*d2221*d5612 - d1146*d2222*d5611 + d1156*d2211*d5612 - d1156*d2212*d5611 - d1211*d2112*d5656 - d1211*d2122*d5646 + d1211*d2146*d5622 + d1211*d2156*d5612 + d1212*d2111*d5656 + d1212*d2121*d5646 - d1212*d2146*d5621 - d1212*d2156*d5611 - d1221*d2112*d5646 + d1221*d2146*d5612 + d1222*d2111*d5646 - d1222*d2146*d5611 - d1246*d2111*d5622 + d1246*d2112*d5621 - d1246*d2121*d5612 + d1246*d2122*d5611 - d1256*d2111*d5612 + d1256*d2112*d5611 + d2111*d2212*d4656 + d2111*d2222*d4646 - d2111*d2246*d4622 - d2111*d2256*d4612 - d2112*d2211*d4656 - d2112*d2221*d4646 + d2112*d2246*d4621 + d2112*d2256*d4611 + d2121*d2212*d4646 - d2121*d2246*d4612 - d2122*d2211*d4646 + d2122*d2246*d4611 + d2146*d2211*d4622 - d2146*d2212*d4621 + d2146*d2221*d4612 - d2146*d2222*d4611 + d2156*d2211*d4612 - d2156*d2212*d4611 + d2111*d2212*d5646 - d2111*d2246*d5612 - d2112*d2211*d5646 + d2112*d2246*d5611 + d2146*d2211*d5612 - d2146*d2212*d5611;
    double e = d1121*d1222*d5656 - d1121*d1256*d5622 + d1121*d2222*d4656 - d1121*d2256*d4622 - d1122*d1221*d5656 + d1122*d1256*d5621 - d1122*d2221*d4656 + d1122*d2256*d4621 + d1156*d1221*d5622 - d1156*d1222*d5621 + d1156*d2221*d4622 - d1156*d2222*d4621 - d1221*d2122*d4656 + d1221*d2156*d4622 + d1222*d2121*d4656 - d1222*d2156*d4621 - d1256*d2121*d4622 + d1256*d2122*d4621 + d1111*d2222*d5656 - d1111*d2256*d5622 - d1112*d2221*d5656 + d1112*d2256*d5621 + d1121*d2212*d5656 + d1121*d2222*d5646 - d1121*d2246*d5622 - d1121*d2256*d5612 - d1122*d2211*d5656 - d1122*d2221*d5646 + d1122*d2246*d5621 + d1122*d2256*d5611 + d1146*d2221*d5622 - d1146*d2222*d5621 + d1156*d2211*d5622 - d1156*d2212*d5621 + d1156*d2221*d5612 - d1156*d2222*d5611 - d1211*d2122*d5656 + d1211*d2156*d5622 + d1212*d2121*d5656 - d1212*d2156*d5621 - d1221*d2112*d5656 - d1221*d2122*d5646 + d1221*d2146*d5622 + d1221*d2156*d5612 + d1222*d2111*d5656 + d1222*d2121*d5646 - d1222*d2146*d5621 - d1222*d2156*d5611 - d1246*d2121*d5622 + d1246*d2122*d5621 - d1256*d2111*d5622 + d1256*d2112*d5621 - d1256*d2121*d5612 + d1256*d2122*d5611 + d2111*d2222*d4656 - d2111*d2256*d4622 - d2112*d2221*d4656 + d2112*d2256*d4621 + d2121*d2212*d4656 + d2121*d2222*d4646 - d2121*d2246*d4622 - d2121*d2256*d4612 - d2122*d2211*d4656 - d2122*d2221*d4646 + d2122*d2246*d4621 + d2122*d2256*d4611 + d2146*d2221*d4622 - d2146*d2222*d4621 + d2156*d2211*d4622 - d2156*d2212*d4621 + d2156*d2221*d4612 - d2156*d2222*d4611 + d2111*d2212*d5656 + d2111*d2222*d5646 - d2111*d2246*d5622 - d2111*d2256*d5612 - d2112*d2211*d5656 - d2112*d2221*d5646 + d2112*d2246*d5621 + d2112*d2256*d5611 + d2121*d2212*d5646 - d2121*d2246*d5612 - d2122*d2211*d5646 + d2122*d2246*d5611 + d2146*d2211*d5622 - d2146*d2212*d5621 + d2146*d2221*d5612 - d2146*d2222*d5611 + d2156*d2211*d5612 - d2156*d2212*d5611;
    double f = d1121*d2222*d5656 - d1121*d2256*d5622 - d1122*d2221*d5656 + d1122*d2256*d5621 + d1156*d2221*d5622 - d1156*d2222*d5621 - d1221*d2122*d5656 + d1221*d2156*d5622 + d1222*d2121*d5656 - d1222*d2156*d5621 - d1256*d2121*d5622 + d1256*d2122*d5621 + d2121*d2222*d4656 - d2121*d2256*d4622 - d2122*d2221*d4656 + d2122*d2256*d4621 + d2156*d2221*d4622 - d2156*d2222*d4621 + d2111*d2222*d5656 - d2111*d2256*d5622 - d2112*d2221*d5656 + d2112*d2256*d5621 + d2121*d2212*d5656 + d2121*d2222*d5646 - d2121*d2246*d5622 - d2121*d2256*d5612 - d2122*d2211*d5656 - d2122*d2221*d5646 + d2122*d2246*d5621 + d2122*d2256*d5611 + d2146*d2221*d5622 - d2146*d2222*d5621 + d2156*d2211*d5622 - d2156*d2212*d5621 + d2156*d2221*d5612 - d2156*d2222*d5611;
    double g = d2121*d2222*d5656 - d2121*d2256*d5622 - d2122*d2221*d5656 + d2122*d2256*d5621 + d2156*d2221*d5622 - d2156*d2222*d5621;
    
    double[] array = new double[]{a,b,c,d,e,f,g};
    NonLinearNewtonSolverMicroPolarSphericalPar solver = new NonLinearNewtonSolverMicroPolarSphericalPar(array);
    double theta = solver.execute();
    double cos = Math.cos(theta);
    double sen = Math.sin(theta);
    auxDirection.setElement(0, cos);
    auxDirection.setElement(1, sen);
    
    //evaluating the function at found minimum
    double evalFunction = a*Math.pow(cos, 6) + b*Math.pow(cos, 5)*sen + c*Math.pow(cos, 4)*Math.pow(sen, 2) + d*Math.pow(cos, 3)*Math.pow(sen, 3) + e*Math.pow(cos, 2)*Math.pow(sen, 4) + f*cos*Math.pow(sen, 5) + g*Math.pow(sen, 6);
        
    //checking if minimum corresponds to an incipient weak discontinuity
    if(evalFunction < 1e-15) {
      surfaceDirection.setElement(0, cos);
      surfaceDirection.setElement(1, sen);
      return true;
    } else {
      return false;
    }
    
    
  }
    
  
  /*public boolean checkPlaneElement(IMatrix ct) {
    
    double d1111 = ct.getElement(0, 0);
    double d1212 = ct.getElement(2, 2);
    double d1122 = ct.getElement(0, 1);
    double d1221 = d1212;
    double d2112 = d1212;
    double d2211 = ct.getElement(1, 0);
    double d2121 = d1212;
    double d2222 = ct.getElement(1, 1);
    
    //incluir condição para caso axissimétrico
    
    double a = d1111*d2121;
    double b = d1212*d2222;
    double c = d1111*d2222 + d1212*d2121 - (d1122*d2112 + d1122*d2211 + d1221*d2112 + d1221*d2211);
    
    double[] array = new double[]{a,b,c};
    
    NonLinearSolverPlane solver = new NonLinearSolverPlane(array);
    
    auxDirection = solver.execute();
    
    double x = auxDirection.getElement(0);
    double y = auxDirection.getElement(1);
    
    if(x < -1  || x > 1 || y < -1 || y > 1) {
      return false;
    }
    
    double fEval = a*Math.pow(x, 4) + b*Math.pow(y, 4) + c*Math.pow(x, 2)*Math.pow(y, 2);

    if(fEval <= 0) {
      return true;
    } else {
      return false;
    }
  }*/
  
  public IVector getAuxDirection() {
    return auxDirection;
  }

  public void setAuxDirection(IVector auxDirection) {
    this.auxDirection = auxDirection;
  }

  public IVector getSurfaceDirection() {
    return surfaceDirection;
  }

  public void setSurfaceDirection(IVector surfaceDirection) {
    this.surfaceDirection = surfaceDirection;
  }
  
}
