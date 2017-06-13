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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A abstract class containing the Kelvin2D set of fundamental solutions which are shared for PlaneStrain and
 * PlaneStress analysis.
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Rodrigo Peixoto.
 * @since May 2011.
 */
public abstract class Orthotropic2D extends FundamentalSolution {

  private double[] dMu1 = {0.0, 0.0};
  private double[] dMu2 = {0.0, 0.0};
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
    
    
    
    // Substituir com os valores da primeira raiz
    dMu1[0] = 0.0;
    dMu1[1] = 0.0;
    dMu2[0] = 0.0;
    dMu2[1] = 0.0;
    
    
  }
  
  public void getMatrixP(HashMap<String, Double> matValues) {
  
  }
}