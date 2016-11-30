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
 * A class containing the Potential2D set of fundamental solutions.
 * 
 * @author Filipe Emanuel.
 * @since July 2011. Last modified: November 2016.
 */
public class Potential2D extends FundamentalSolution {

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector normal,
      HashMap<String, Double> matValues) {

    IVector drdx = new IVector(2);
    double dr = nodeP.computeRadiusAndDirectionData(nodeQ, drdx);

    switch (key) {

      case FundamentalSolution.U:

        IMatrix statU = new IMatrix(1, 1);
        statU.setElement(0, 0, -Math.log(dr) / (2.0 * Math.PI));
        return statU;

      case FundamentalSolution.T:

        IMatrix statT = new IMatrix(1, 1);
        statT.setElement(0, 0, -normal.dot(drdx) / (2.0 * Math.PI * dr));
        return statT;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelSize(int key) {

    IMatrix kernel = new IMatrix(0, 0);
    switch (key) {
      case FundamentalSolution.U:
        kernel.setSize(1, 1);
        break;
      case FundamentalSolution.T:
        kernel.setSize(1, 1);
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public int getKernelSingularityOrder(int key) {

    int kernel = 0;
    switch (key) {
      case FundamentalSolution.U:
        kernel = 1;
        break;
      case FundamentalSolution.T:
        kernel = 2;
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public IMatrix getKernelRegularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, 
      IPoint3d nodeQ, IVector normal, HashMap<String, Double> matValues, double gxi) {
    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPart = new IMatrix(1, 1);
        kernelPart.getMatrix()[0][0] = -(1.0 / (2 * Math.PI)) * Math.log(gxi);
        return kernelPart;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
  }

  @Override
  public IMatrix getKernelSingularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, 
      IPoint3d nodeQ, IVector normal, HashMap<String, Double> matValues) {
    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPart = new IMatrix(1, 1);
        kernelPart.getMatrix()[0][0] = 1.0 / (2.0 * Math.PI);
        return kernelPart;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
  }

  @Override
  public IMatrix getKernelPartFor1DStronglyIntegration(int key, HashMap<String, Double> matValues) {
    switch (key) {
      case FundamentalSolution.T:
        IMatrix kernelPart = new IMatrix(1, 1);
        kernelPart.getMatrix()[0][0] = 0.0;
        return kernelPart;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }
  
  @Override
  public double getAnalyticalIntegrationConstant(HashMap<String, Double> matValues, double le) {
    
    double c1 = (le / (2.0 * Math.PI)) * (Math.log(2.0 / le) + 1.0);

    return c1;

  }

}