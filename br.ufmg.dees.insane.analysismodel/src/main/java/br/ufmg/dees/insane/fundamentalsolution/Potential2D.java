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
 * @since July 2011
 */
public class Potential2D extends FundamentalSolution {

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    IVector vDrDx = new IVector(2);
    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

    switch (key) {

      case FundamentalSolution.U:

        IMatrix statU = new IMatrix(1, 1);
        statU.setElement(0, 0, -Math.log(dR) / (2.0 * Math.PI * matValues.get("CONDUCTIVITY")));
        return statU;

      case FundamentalSolution.T:

        IMatrix statT = new IMatrix(1, 1);
        statT.setElement(0, 0, -vNormal.dot(vDrDx) / (2.0 * Math.PI * dR));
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
  public IMatrix getKernelRegularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues, double gXi) {
    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPart = new IMatrix(1, 1);
        kernelPart.getMatrix()[0][0] = -(1.0 / (2 * Math.PI * matValues.get("CONDUCTIVITY"))) * Math.log(gXi);
        return kernelPart;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
  }

  @Override
  public IMatrix getKernelSingularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {
    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPart = new IMatrix(1, 1);
        kernelPart.getMatrix()[0][0] = 1.0 / (2.0 * Math.PI * matValues.get("CONDUCTIVITY"));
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

}