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
 * A class containing the Kelvin2DPlaneStrain set of fundamental solutions.
 * 
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since May 2012.
 */
public class Kelvin2DPlaneStrain extends Kelvin2D {

  @Override
  protected double getPoissonCoefficient(double dNu) {
    return dNu;
  }

  @Override
  protected double getYoungModulus(double dE, double dNu) {
    return dE;
  }

  @Override
  protected IMatrix getRKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));

    IVector vDrDx = new IVector(2); // rDirectionCos vDrDx

    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

    // prepare necessary constants
    double c3 = 1.0 - 2.0 * dNu; // auxiliary constant
    double c6 = -1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR); // another auxiliary
                                                           // constant

    double r1 = vDrDx.getVector()[0];
    double r2 = vDrDx.getVector()[1];

    IMatrix statRijk = new IMatrix(2, 4);

    statRijk.getMatrix()[0][0] = c6 * (-r1 + 2 * c3 * r1 + 2 * r1 * r1 * r1);
    statRijk.getMatrix()[1][0] = c6 * (-r2 + 2 * r1 * r1 * r2);

    statRijk.getMatrix()[0][1] = c6 * (-r1 + 2 * r1 * r2 * r2);
    statRijk.getMatrix()[1][1] = c6 * (-r2 + 2 * c3 * r2 + 2 * r2 * r2 * r2);

    statRijk.getMatrix()[0][2] = 2 * (c6 * (c3 * r2 + 2 * r1 * r1 * r2));
    statRijk.getMatrix()[1][2] = 2 * (c6 * (c3 * r1 + 2 * r1 * r2 * r2));

    return statRijk;
  }

  @Override
  protected IMatrix getVeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));

    IVector vDrDx = new IVector(2); // rDirectionCos vDrDx
    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

    // auxiliary constants
    double c13 = 1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR * dR);
    double c3 = 1.0 - 2.0 * dNu;

    double r1 = vDrDx.getVector()[0];
    double r2 = vDrDx.getVector()[1];
    double r1r1 = r1 * r1;
    double r2r2 = r2 * r2;

    IMatrix statVeijkl = new IMatrix(4, 4);

    statVeijkl.getMatrix()[0][0] = c13 * (-1.0 + 2.0 * c3 + 4.0 * r1r1 * (1.0 + 2.0 * dNu - 2.0 * r1r1));
    statVeijkl.getMatrix()[1][0] = c13 * (-1.0 - 8.0 * r1r1 * r2r2 + 2.0 * (r1r1 + r2r2));
    statVeijkl.getMatrix()[2][0] = c13 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1 * r1 * r2);

    statVeijkl.getMatrix()[0][1] = c13 * (-1.0 - 8.0 * r1r1 * r2r2 + 2.0 * (r1r1 + r2r2));
    statVeijkl.getMatrix()[1][1] = c13 * (-1.0 + 2.0 * c3 + 4.0 * r2r2 * (1.0 + 2.0 * dNu - 2.0 * r2r2));
    statVeijkl.getMatrix()[2][1] = c13 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r2r2 * r1 * r2);

    statVeijkl.getMatrix()[0][2] = 2 * (c13 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1 * r1 * r2));
    statVeijkl.getMatrix()[1][2] = 2 * (c13 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r2r2 * r1 * r2));
    statVeijkl.getMatrix()[2][2] = 2 * (c13 * (c3 - 8 * r1r1 * r2r2 + 2 * dNu * (r1r1 + r2r2)));

    return statVeijkl;
  }

  @Override
  protected IMatrix getVKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    IVector vDrDx = new IVector(2); // rDirectionCos vDrDx
    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);

    // auxiliary constants
    double c1 = dG / (2.0 * Math.PI * (1.0 - dNu) * dR * dR);
    double c2 = 1.0 - 2.0 * dNu;

    double r1 = vDrDx.getVector()[0];
    double r2 = vDrDx.getVector()[1];
    double r1r1 = r1 * r1;
    double r2r2 = r2 * r2;

    IMatrix statVijkl = new IMatrix(4, 4);

    statVijkl.getMatrix()[0][0] = c1 * (c2 + 8 * dNu * r1r1 - 8 * r1r1 * r1r1 + 2 * (r1r1 + c2 * r1r1));
    statVijkl.getMatrix()[1][0] = c1 * (-8 * r1r1 * r2r2 + 2 * (c2 * r1r1 + r2r2) - c2);
    statVijkl.getMatrix()[2][0] = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1 * r1 * r2);

    statVijkl.getMatrix()[0][1] = c1 * (-8 * r1r1 * r2r2 + 2 * (r1r1 + c2 * r2r2) - c2);
    statVijkl.getMatrix()[1][1] = c1 * (c2 + 8 * dNu * r2r2 - 8 * r2r2 * r2r2 + 2 * (r2r2 + c2 * r2r2));
    statVijkl.getMatrix()[2][1] = c1 * (2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r2r2 * r1 * r2);

    statVijkl.getMatrix()[0][2] = 2 * (c1 * (2 * c2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r1r1 * r1 * r2));
    statVijkl.getMatrix()[1][2] = 2 * (c1 * (2 * c2 * r1 * r2 + 4 * dNu * r1 * r2 - 8 * r2r2 * r1 * r2));
    statVijkl.getMatrix()[2][2] = 2 * (c1 * (c2 - 8 * r1r1 * r2r2 + 2 * dNu * (r1r1 + r2r2)));

    statVijkl.getMatrix()[3][0] = dNu * (statVijkl.getElement(0, 0) + statVijkl.getElement(1, 0));
    statVijkl.getMatrix()[3][1] = dNu * (statVijkl.getElement(0, 1) + statVijkl.getElement(1, 1));
    statVijkl.getMatrix()[3][2] = dNu * (statVijkl.getElement(0, 2) + statVijkl.getElement(1, 2));

    return statVijkl;
  }

  @Override
  protected IMatrix getNonLinearFreeTermHe(HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));

    // auxiliary constants
    double c17 = 1.0 / (8.0 * (1.0 - dNu));
    double c18 = 3.0 - 4.0 * dNu;

    IMatrix statHeijkl = new IMatrix(4, 4);

    statHeijkl.getMatrix()[0][0] = c17 * (-1.0 + 2.0 * c18);
    statHeijkl.getMatrix()[1][0] = -c17;
    statHeijkl.getMatrix()[2][0] = 0;

    statHeijkl.getMatrix()[0][1] = -c17;
    statHeijkl.getMatrix()[1][1] = c17 * (-1.0 + 2.0 * c18);
    statHeijkl.getMatrix()[2][1] = 0;

    statHeijkl.getMatrix()[0][2] = 0;
    statHeijkl.getMatrix()[1][2] = 0;
    statHeijkl.getMatrix()[2][2] = 2 * (c17 * c18);

    return statHeijkl;
  }

  @Override
  protected IMatrix getNonLinearFreeTermH(HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    // auxiliary constants
    double c1 = -dG / (4.0 * (1.0 - dNu));
    double c2 = 1.0 - 4.0 * dNu;

    IMatrix statHijkl = new IMatrix(4, 4);

    statHijkl.getMatrix()[0][0] = c1 * (2 + c2);
    statHijkl.getMatrix()[1][0] = c1 * c2;
    statHijkl.getMatrix()[2][0] = 0;

    statHijkl.getMatrix()[0][1] = c1 * c2;
    statHijkl.getMatrix()[1][1] = c1 * (2 + c2);
    statHijkl.getMatrix()[2][1] = 0;

    statHijkl.getMatrix()[0][2] = 0;
    statHijkl.getMatrix()[1][2] = 0;
    statHijkl.getMatrix()[2][2] = 2 * (c1);

    statHijkl.getMatrix()[3][0] = dNu * (statHijkl.getElement(0, 0) + statHijkl.getElement(1, 0));
    statHijkl.getMatrix()[3][1] = dNu * (statHijkl.getElement(0, 1) + statHijkl.getElement(1, 1));
    statHijkl.getMatrix()[3][2] = dNu * (statHijkl.getElement(0, 2) + statHijkl.getElement(1, 2));

    return statHijkl;

  }

  @Override
  public IMatrix getKernelSize(int key) {

    IMatrix kernel = new IMatrix(0, 0);
    switch (key) {
      case FundamentalSolution.U:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.T:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.E:
        kernel.setSize(2, 4);
        break;
      case FundamentalSolution.R:
        kernel.setSize(2, 4);
        break;
      case FundamentalSolution.P:
        kernel.setSize(2, 2);
        break;
      case FundamentalSolution.DE:
        kernel.setSize(4, 2);
        break;
      case FundamentalSolution.SE:
        kernel.setSize(4, 2);
        break;
      case FundamentalSolution.WE:
        kernel.setSize(4, 4);
        break;
      case FundamentalSolution.VE:
        kernel.setSize(4, 4);
        break;

      case FundamentalSolution.FE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.HE:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.QE:
        kernel.setSize(3, 2);
        break;

      case FundamentalSolution.D:
        kernel.setSize(4, 2);
        break;
      case FundamentalSolution.S:
        kernel.setSize(4, 2);
        break;
      case FundamentalSolution.W:
        kernel.setSize(4, 4);
        break;
      case FundamentalSolution.V:
        kernel.setSize(4, 4);
        break;

      case FundamentalSolution.F:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.H:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.Q:
        kernel.setSize(3, 2);
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

}
