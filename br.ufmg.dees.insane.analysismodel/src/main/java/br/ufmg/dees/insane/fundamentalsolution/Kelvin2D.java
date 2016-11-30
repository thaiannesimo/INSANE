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
 * A abstract class containing the Kelvin2D set of fundamental solutions which
 * are shared for PlaneStrain and PlaneStress analysis.
 * 
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel, Rodrigo Peixoto.
 * @since May 2011.
 */
public abstract class Kelvin2D extends FundamentalSolution {

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    IVector ri = new IVector(2);
    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, ri);
    double co = ri.dot(vNormal);

    double n1 = vNormal.getVector()[0];
    double n2 = vNormal.getVector()[1];

    double r1 = ri.getVector()[0];
    double r2 = ri.getVector()[1];

    double c1 = 0.0;
    double c2 = 0.0;
    double c3 = 0.0;

    switch (key) {

      case FundamentalSolution.U:
        c1 = -(3.0 - 4.0 * dNu) * Math.log(dR);
        c2 = 1.0 / (8.0 * Math.PI * dG * (1.0 - dNu));

        IMatrix statUij = new IMatrix(2, 2);

        statUij.getMatrix()[0][0] = c2 * (c1 + r1 * r1);
        statUij.getMatrix()[1][0] = c2 * r1 * r2;

        statUij.getMatrix()[0][1] = c2 * r1 * r2;
        statUij.getMatrix()[1][1] = c2 * (c1 + r2 * r2);

        return statUij;

      case FundamentalSolution.T:
        c1 = -1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statTij = new IMatrix(2, 2);

        statTij.getMatrix()[0][0] = c1 * (c2 + 2.0 * r1 * r1) * co;
        statTij.getMatrix()[1][0] = c1 * (2.0 * r1 * r2 * co - c2 * (n1 * r2 - n2 * r1));

        statTij.getMatrix()[0][1] = c1 * (2.0 * r1 * r2 * co - c2 * (n2 * r1 - n1 * r2));
        statTij.getMatrix()[1][1] = c1 * (c2 + 2.0 * r2 * r2) * co;

        return statTij;

      case FundamentalSolution.E:
        c1 = -1.0 / (8.0 * Math.PI * (1.0 - dNu) * dG * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statEijk = new IMatrix(2, 3);
        if (this instanceof Kelvin2DPlaneStrain) {
          statEijk = new IMatrix(2, 4);
        }

        statEijk.getMatrix()[0][0] = c1 * (c2 * 2 * r1 - r1 + 2 * r1 * r1 * r1);
        statEijk.getMatrix()[1][0] = c1 * (-r2 + 2 * r1 * r1 * r2);

        statEijk.getMatrix()[0][1] = c1 * (-r1 + 2 * r2 * r2 * r1);
        statEijk.getMatrix()[1][1] = c1 * (c2 * 2 * r2 - r2 + 2 * r2 * r2 * r2);

        statEijk.getMatrix()[0][2] = 2 * (c1 * (c2 * r2 + 2 * r1 * r1 * r2));
        statEijk.getMatrix()[1][2] = 2 * (c1 * (c2 * r1 + 2 * r2 * r2 * r1));

        return statEijk;

      case FundamentalSolution.R:
        return getRKernel(nodeP, nodeQ, matValues);

      case FundamentalSolution.P:
        c1 = dR / (16.0 * Math.PI * dG * (1.0 - dNu));
        c2 = (3.0 - 4.0 * dNu) * (Math.log(1.0 / dR) + 0.5);

        IMatrix statPij = new IMatrix(2, 2);

        statPij.getMatrix()[0][0] = c2 + r1 * r1;
        statPij.getMatrix()[0][1] = r1 * r2;

        statPij.getMatrix()[1][0] = r2 * r1;
        statPij.getMatrix()[1][1] = c2 + r2 * r2;

        statPij.scale(c1 * co);

        return statPij;

      case FundamentalSolution.DE:
        c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dG * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statDeijk = new IMatrix(3, 2);
        if (this instanceof Kelvin2DPlaneStrain) {
          statDeijk = new IMatrix(4, 2);
        }

        statDeijk.getMatrix()[0][0] = c1 * r1 * (2 * r1 * r1 + 2 * c2 - 1);
        statDeijk.getMatrix()[1][0] = c1 * r1 * (2 * r2 * r2 - 1);
        statDeijk.getMatrix()[2][0] = c1 * r2 * (2 * r1 * r1 + c2);

        statDeijk.getMatrix()[0][1] = c1 * r2 * (2 * r1 * r1 - 1);
        statDeijk.getMatrix()[1][1] = c1 * r2 * (2 * r2 * r2 + 2 * c2 - 1);
        statDeijk.getMatrix()[2][1] = c1 * r1 * (2 * r2 * r2 + c2);

        return statDeijk;

      case FundamentalSolution.SE:
        c1 = 1 / (4.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statSekij = new IMatrix(3, 2);
        if (this instanceof Kelvin2DPlaneStrain) {
          statSekij = new IMatrix(4, 2);
        }

        statSekij.getMatrix()[0][0] = c1
            * (4 * dNu * n1 * r1 * r1 + c2 * n1 * (2 * r1 * r1 + 1) + 2 * co * r1 * (1 + 2 * dNu - 4 * r1 * r1));
        statSekij.getMatrix()[1][0] = c1
            * (4 * dNu * n2 * r1 * r2 + c2 * n1 * (2 * r2 * r2 - 1) + 2 * co * r1 * (1 - 4 * r2 * r2));
        statSekij.getMatrix()[2][0] = c1 * (2 * dNu * (n2 * r1 * r1 + n1 * r1 * r2) + c2 * (n2 + 2 * n1 * r1 * r2)
            + 2 * co * r2 * (dNu - 4 * r1 * r1));

        statSekij.getMatrix()[0][1] = c1
            * (4 * dNu * n1 * r1 * r2 + c2 * n2 * (2 * r1 * r1 - 1) + 2 * co * r2 * (1 - 4 * r1 * r1));
        statSekij.getMatrix()[1][1] = c1
            * (4 * dNu * n2 * r2 * r2 + c2 * n2 * (2 * r2 * r2 + 1) + 2 * co * r2 * (1 + 2 * dNu - 4 * r2 * r2));
        statSekij.getMatrix()[2][1] = c1 * (2 * dNu * (n2 * r1 * r2 + n1 * r2 * r2) + c2 * (n1 + 2 * n2 * r1 * r2)
            + 2 * co * r1 * (dNu - 4 * r2 * r2));

        return statSekij;

      case FundamentalSolution.WE:
        c1 = 1.0 / (8.0 * Math.PI * dG * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statWeijkl = new IMatrix(3, 3);
        if (this instanceof Kelvin2DPlaneStrain) {
          statWeijkl = new IMatrix(4, 4);
        }

        statWeijkl.getMatrix()[0][0] = c1 * (-1 + 2 * c2 + r1 * r1 * (4 + 8 * dNu - 8 * r1 * r1));
        statWeijkl.getMatrix()[1][0] = c1 * (-1 - 8 * r1 * r1 * r2 * r2 + 2 * (r1 * r1 + r2 * r2));
        statWeijkl.getMatrix()[2][0] = c1 * r1 * r2 * (2 + 4 * dNu - 8 * r1 * r1);

        statWeijkl.getMatrix()[0][1] = c1 * (-1 - 8 * r1 * r1 * r2 * r2 + 2 * (r1 * r1 + r2 * r2));
        statWeijkl.getMatrix()[1][1] = c1 * (-1 + 2 * c2 + r2 * r2 * (4 + 8 * dNu - 8 * r2 * r2));
        statWeijkl.getMatrix()[2][1] = c1 * r1 * r2 * (2 + 4 * dNu - 8 * r2 * r2);

        statWeijkl.getMatrix()[0][2] = 2 * (c1 * r1 * r2 * (2 + 4 * dNu - 8 * r1 * r1));
        statWeijkl.getMatrix()[1][2] = 2 * (c1 * r1 * r2 * (2 + 4 * dNu - 8 * r2 * r2));
        statWeijkl.getMatrix()[2][2] = 2 * (c1 * (c2 - 8 * r1 * r1 * r2 * r2 + 2 * dNu * (r1 * r1 + r2 * r2)));

        return statWeijkl;

      case FundamentalSolution.VE:
        return getVeKernel(nodeP, nodeQ, matValues);

      case FundamentalSolution.QE:

        IMatrix statQeij = getKernel(FundamentalSolution.DE, nodeP, nodeQ, vNormal, matValues);
        statQeij.scale(co);

        return statQeij;

      case FundamentalSolution.D:
        c1 = 1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statDijk = new IMatrix(3, 2);
        if (this instanceof Kelvin2DPlaneStrain) {
          statDijk = new IMatrix(4, 2);
        }

        statDijk.getMatrix()[0][0] = c1 * r1 * (2 * r1 * r1 + c2);
        statDijk.getMatrix()[1][0] = c1 * r1 * (2 * r2 * r2 - c2);
        statDijk.getMatrix()[2][0] = c1 * r2 * (2 * r1 * r1 + c2);

        statDijk.getMatrix()[0][1] = c1 * r2 * (2 * r1 * r1 - c2);
        statDijk.getMatrix()[1][1] = c1 * r2 * (2 * r2 * r2 + c2);
        statDijk.getMatrix()[2][1] = c1 * r1 * (2 * r2 * r2 + c2);

        if (this instanceof Kelvin2DPlaneStrain) {
          statDijk.getMatrix()[3][0] = dNu * (statDijk.getElement(0, 0) + statDijk.getElement(1, 0));
          statDijk.getMatrix()[3][1] = dNu * (statDijk.getElement(0, 1) + statDijk.getElement(1, 1));
        }

        return statDijk;

      case FundamentalSolution.S:
        c1 = dG / (2.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;
        c3 = 1.0 - 4.0 * dNu;

        IMatrix statSkij = new IMatrix(3, 2);
        if (this instanceof Kelvin2DPlaneStrain) {
          statSkij = new IMatrix(4, 2);
        }

        statSkij.getMatrix()[0][0] = c1 * (-c3 * n1 + 4 * dNu * n1 * r1 * r1 + c2 * n1 * (2 + 2 * r1 * r1)
            + 2 * co * r1 * (c2 + 2 * dNu - 4 * r1 * r1));
        statSkij.getMatrix()[1][0] = c1
            * (-c3 * n1 + 4 * dNu * n2 * r1 * r2 + 2 * c2 * n1 * r2 * r2 + 2 * co * r1 * (c2 - 4 * r2 * r2));
        statSkij.getMatrix()[2][0] = c1 * (2 * dNu * (n2 * r1 * r1 + n1 * r1 * r2) + c2 * (n2 + 2 * n1 * r1 * r2)
            + 2 * co * r2 * (dNu - 4 * r1 * r1));

        statSkij.getMatrix()[0][1] = c1
            * (-c3 * n2 + 4 * dNu * n1 * r1 * r2 + 2 * c2 * n2 * r1 * r1 + 2 * co * r2 * (c2 - 4 * r1 * r1));
        statSkij.getMatrix()[1][1] = c1 * (-c3 * n2 + 4 * dNu * n2 * r2 * r2 + c2 * n2 * (2 + 2 * r2 * r2)
            + 2 * co * r2 * (c2 + 2 * dNu - 4 * r2 * r2));
        statSkij.getMatrix()[2][1] = c1 * (2 * dNu * (n2 * r1 * r2 + n1 * r2 * r2) + c2 * (n1 + 2 * n2 * r1 * r2)
            + 2 * co * r1 * (dNu - 4 * r2 * r2));

        if (this instanceof Kelvin2DPlaneStrain) {
          statSkij.getMatrix()[3][0] = dNu * (statSkij.getElement(0, 0) + statSkij.getElement(1, 0));
          statSkij.getMatrix()[3][1] = dNu * (statSkij.getElement(0, 1) + statSkij.getElement(1, 1));
        }

        return statSkij;

      case FundamentalSolution.W:
        c1 = 1.0 / (4.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statWijkl = new IMatrix(3, 3);
        if (this instanceof Kelvin2DPlaneStrain) {
          statWijkl = new IMatrix(4, 4);
        }

        statWijkl.getMatrix()[0][0] = c1 * (r1 * r1 * (2 + 8 * dNu - 8 * r1 * r1) + c2 * (1 + 2 * r1 * r1));
        statWijkl.getMatrix()[1][0] = c1 * (r2 * r2 * (2 - 8 * r1 * r1) + c2 * (-1 + 2 * r1 * r1));
        statWijkl.getMatrix()[2][0] = c1 * r1 * r2 * (2 + 4 * dNu - 8 * r1 * r1);

        statWijkl.getMatrix()[0][1] = c1 * (r1 * r1 * (2 - 8 * r2 * r2) + c2 * (-1 + 2 * r2 * r2));
        statWijkl.getMatrix()[1][1] = c1 * (r2 * r2 * (2 + 8 * dNu - 8 * r2 * r2) + c2 * (1 + 2 * r2 * r2));
        statWijkl.getMatrix()[2][1] = c1 * r1 * r2 * (2 + 4 * dNu - 8 * r2 * r2);

        statWijkl.getMatrix()[0][2] = 2 * (c1 * r1 * r2 * (2 * c2 + 4 * dNu - 8 * r1 * r1));
        statWijkl.getMatrix()[1][2] = 2 * (c1 * r1 * r2 * (2 * c2 + 4 * dNu - 8 * r2 * r2));
        statWijkl.getMatrix()[2][2] = 2 * (c1 * (c2 - 8 * r1 * r1 * r2 * r2 + 2 * dNu * (r1 * r1 + r2 * r2)));

        if (this instanceof Kelvin2DPlaneStrain) {
          statWijkl.getMatrix()[3][0] = dNu * (statWijkl.getElement(0, 0) + statWijkl.getElement(1, 0));
          statWijkl.getMatrix()[3][1] = dNu * (statWijkl.getElement(0, 1) + statWijkl.getElement(1, 1));
          statWijkl.getMatrix()[3][2] = dNu * (statWijkl.getElement(0, 2) + statWijkl.getElement(1, 2));
        }

        return statWijkl;

      case FundamentalSolution.V:
        return getVKernel(nodeP, nodeQ, matValues);

      case FundamentalSolution.Q:

        IMatrix statQij = getKernel(FundamentalSolution.D, nodeP, nodeQ, vNormal, matValues);
        statQij.scale(co);

        return statQij;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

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
      case FundamentalSolution.E:
        kernel = 2;
        break;
      case FundamentalSolution.R:
        kernel = 2;
        break;
      case FundamentalSolution.P:
        kernel = 0;
        break;
      case FundamentalSolution.DE:
        kernel = 2;
        break;
      case FundamentalSolution.SE:
        kernel = 3;
        break;
      case FundamentalSolution.WE:
        kernel = 3;
        break;
      case FundamentalSolution.VE:
        kernel = 3;
        break;
      case FundamentalSolution.FE:
        kernel = 0;
        break;
      case FundamentalSolution.HE:
        kernel = 0;
        break;
      case FundamentalSolution.QE:
        kernel = 0;
        break;
      case FundamentalSolution.D:
        kernel = 2;
        break;
      case FundamentalSolution.S:
        kernel = 3;
        break;
      case FundamentalSolution.W:
        kernel = 3;
        break;
      case FundamentalSolution.V:
        kernel = 3;
        break;
      case FundamentalSolution.F:
        kernel = 0;
        break;
      case FundamentalSolution.H:
        kernel = 0;
        break;
      case FundamentalSolution.Q:
        kernel = 0;
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public double getAnalyticalIntegrationConstant(HashMap<String, Double> matValues, double le) {

    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dNu = getPoissonCoefficient(matValues.get("POISSON"));

    double dG = dE / (2.0 * (1.0 + dNu));

    double c1 = ((3.0 - 4.0 * dNu)) / (8.0 * Math.PI * dG * (1.0 - dNu));

    return le * c1;

  }

  @Override
  public IMatrix getSecondBieFreeTerm(int key, HashMap<String, Double> matValues) {

    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    double c1 = 0.0;
    double c2 = 0.0;

    switch (key) {

      case FundamentalSolution.FE:
        c1 = -1.0 / (16.0 * dG * (1 - dNu));
        c2 = 3.0 - 4.0 * dNu;

        IMatrix statFeijkl = new IMatrix(3, 3);
        if (this instanceof Kelvin2DPlaneStrain) {
          statFeijkl = new IMatrix(4, 4);
        }

        statFeijkl.getMatrix()[0][0] = c1 * (1 - 2 * c2);
        statFeijkl.getMatrix()[0][1] = c1;
        statFeijkl.getMatrix()[0][2] = 0;

        statFeijkl.getMatrix()[1][0] = statFeijkl.getElement(0, 1);
        statFeijkl.getMatrix()[1][1] = statFeijkl.getElement(0, 0);
        statFeijkl.getMatrix()[1][2] = 0;

        statFeijkl.getMatrix()[2][0] = 0;
        statFeijkl.getMatrix()[2][1] = 0;
        statFeijkl.getMatrix()[2][2] = 2 * (-c1 * c2);

        return statFeijkl;

      case FundamentalSolution.F:
        c1 = -1.0 / (8.0 * (1.0 - dNu));
        c2 = 1.0 - 4.0 * dNu;

        IMatrix statFijkl = new IMatrix(3, 3);
        if (this instanceof Kelvin2DPlaneStrain) {
          statFijkl = new IMatrix(4, 4);
        }

        statFijkl.getMatrix()[0][0] = c1 * (2 + c2);
        statFijkl.getMatrix()[0][1] = c1 * c2;
        statFijkl.getMatrix()[0][2] = 0;

        statFijkl.getMatrix()[1][0] = statFijkl.getElement(0, 1);
        statFijkl.getMatrix()[1][1] = statFijkl.getElement(0, 0);
        statFijkl.getMatrix()[1][2] = 0;

        statFijkl.getMatrix()[2][0] = 0;
        statFijkl.getMatrix()[2][1] = 0;
        statFijkl.getMatrix()[2][2] = 2 * (c1);

        if (this instanceof Kelvin2DPlaneStrain) {
          statFijkl.getMatrix()[3][0] = dNu * (statFijkl.getElement(0, 0) + statFijkl.getElement(1, 0));
          statFijkl.getMatrix()[3][1] = dNu * (statFijkl.getElement(0, 1) + statFijkl.getElement(1, 1));
          statFijkl.getMatrix()[3][2] = dNu * (statFijkl.getElement(0, 2) + statFijkl.getElement(1, 2));
        }

        // ----------------------------

        return statFijkl;

      case FundamentalSolution.HE:
        return getNonLinearFreeTermHe(matValues);

      case FundamentalSolution.H:
        return getNonLinearFreeTermH(matValues);

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelRegularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues, double gXi) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    IVector ri = new IVector(2);
    nodeP.computeRadiusAndDirectionData(nodeQ, ri);

    double r1 = ri.getElement(0);
    double r2 = ri.getElement(1);

    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPartU = new IMatrix(2, 2);
        kernelPartU.getMatrix()[0][0] = r1 * r1 - (3.0 - 4.0 * dNu) * Math.log(gXi);
        kernelPartU.getMatrix()[0][1] = r1 * r2;
        kernelPartU.getMatrix()[1][0] = r2 * r1;
        kernelPartU.getMatrix()[1][1] = r2 * r2 - (3.0 - 4.0 * dNu) * Math.log(gXi);
        kernelPartU.scale(1.0 / (8.0 * Math.PI * dG * (1.0 - dNu)));
        return kernelPartU;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelSingularPartFor1dWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));
    double dE = getYoungModulus(matValues.get("ELASTICITY"), matValues.get("POISSON"));
    double dG = dE / (2.0 * (1.0 + dNu));

    switch (key) {
      case FundamentalSolution.U:
        IMatrix kernelPartU = new IMatrix(2, 2);
        kernelPartU.getMatrix()[0][0] = 1.0;
        kernelPartU.getMatrix()[0][1] = 0.0;
        kernelPartU.getMatrix()[1][0] = 0.0;
        kernelPartU.getMatrix()[1][1] = 1.0;
        kernelPartU.scale((3.0 - 4.0 * dNu) / (8.0 * Math.PI * dG * (1.0 - dNu)));
        return kernelPartU;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelPartFor1DStronglyIntegration(int key, HashMap<String, Double> matValues) {

    double dNu = getPoissonCoefficient(matValues.get("POISSON"));

    switch (key) {
      case FundamentalSolution.T:
        IMatrix kernelPart = new IMatrix(2, 2);
        kernelPart.getMatrix()[0][0] = 0.0;
        kernelPart.getMatrix()[0][1] = -(1.0 - 2.0 * dNu) / (4.0 * Math.PI * (1.0 - dNu));
        kernelPart.getMatrix()[1][0] = -kernelPart.getElement(0, 1);
        kernelPart.getMatrix()[1][1] = 0.0;
        return kernelPart;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  /**
   * Gets the altered Poisson's coefficient due to plane stress state or plane
   * strain state analysis. * @param dNu The unaltered Poisson's coefficient.
   * 
   * @return The altered Poisson's coefficient as a double.
   */
  protected abstract double getPoissonCoefficient(double dNu);

  /**
   * Gets the altered Young's modulus due to plane stress state or plane strain
   * state analysis.
   * 
   * @param dE The unaltered Young's modulus.
   * @param dNu The unaltered Poisson's coefficient.
   * @return The altered Young's modulus as a double.
   */
  protected abstract double getYoungModulus(double dE, double dNu);

  /**
   * Returns the R term of the State Variable Boundary Integral Equation.
   * 
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the R term coefficients.
   */
  protected abstract IMatrix getRKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);

  /**
   * Returns the V term of the State Internal Variable Boundary Integral
   * Equation.
   * 
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the V term coefficients.
   */
  protected abstract IMatrix getVKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);

  /**
   * Returns the V term of the State Internal Variable Boundary Integral
   * Equation.
   * 
   * @param nodeP The collocation point.
   * @param nodeQ The field point.
   * @param matValues A map containing the material properties values.
   * @return The matrix containing the V term coefficients.
   */
  protected abstract IMatrix getVeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);

  /**
   * Returns the a non-linear Free Term H of the State Internal Variable
   * Boundary Integral Equation).
   * 
   * @param matValues A map containing the material properties values
   * @return The matrix containing the H term coefficients.
   */
  protected abstract IMatrix getNonLinearFreeTermH(HashMap<String, Double> matValues);

  /**
   * Returns the a non-linear Free Term H of the State Internal Variable
   * Boundary Integral Equation).
   * 
   * @param matValues A map containing the material properties values
   * @return The matrix containing the H term coefficients.
   */
  protected abstract IMatrix getNonLinearFreeTermHe(HashMap<String, Double> matValues);

}