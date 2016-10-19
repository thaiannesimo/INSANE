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
 * A class containing the Kelvin3D set of fundamental solutions.
 * 
 * @author Luiza Barroso, Carolina Resende, Filipe Emanuel.
 * @since May 2011.
 */
public class Kelvin3D extends FundamentalSolution {

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dG = dE / (2.0 * (1.0 + dNu));

    IVector vDrDx = new IVector(3);
    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);
    double co = vDrDx.dot(vNormal);

    double n1 = vNormal.getVector()[0];
    double n2 = vNormal.getVector()[1];
    double n3 = vNormal.getVector()[2];

    double r1 = vDrDx.getVector()[0];
    double r2 = vDrDx.getVector()[1];
    double r3 = vDrDx.getVector()[2];

    double c1 = 0.0;
    double c2 = 0.0;
    double c3 = 0.0;

    switch (key) {

      case FundamentalSolution.U:
        c1 = 1.0 / (16.0 * Math.PI * dG * (1.0 - dNu) * dR);
        c2 = 3.0 - 4.0 * dNu;

        IMatrix statUij = new IMatrix(3, 3);

        statUij.getMatrix()[0][0] = c1 * (c2 + r1 * r1);
        statUij.getMatrix()[1][0] = c1 * r1 * r2;
        statUij.getMatrix()[2][0] = c1 * r1 * r3;

        statUij.getMatrix()[0][1] = c1 * r1 * r2;
        statUij.getMatrix()[1][1] = c1 * (c2 + r2 * r2);
        statUij.getMatrix()[2][1] = c1 * r2 * r3;

        statUij.getMatrix()[0][2] = c1 * r1 * r3;
        statUij.getMatrix()[1][2] = c1 * r2 * r3;
        statUij.getMatrix()[2][2] = c1 * (c2 + r3 * r3);

        return statUij;

      case FundamentalSolution.T:
        c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statTij = new IMatrix(3, 3);

        statTij.getMatrix()[0][0] = -c1 * (c2 + 3.0 * r1 * r1) * co;
        statTij.getMatrix()[1][0] = -c1 * (3.0 * r1 * r2 * co - c2 * (n1 * r2 - n2 * r1));
        statTij.getMatrix()[2][0] = -c1 * (3.0 * r1 * r3 * co - c2 * (n1 * r3 - n3 * r1));

        statTij.getMatrix()[0][1] = -c1 * (3.0 * r1 * r2 * co - c2 * (n2 * r1 - n1 * r2));
        statTij.getMatrix()[1][1] = -c1 * (c2 + 3.0 * r2 * r2) * co;
        statTij.getMatrix()[2][1] = -c1 * (3.0 * r2 * r3 * co - c2 * (n2 * r3 - n3 * r2));

        statTij.getMatrix()[0][2] = -c1 * (3.0 * r1 * r3 * co - c2 * (n3 * r1 - n1 * r3));
        statTij.getMatrix()[1][2] = -c1 * (3.0 * r2 * r3 * co - c2 * (n3 * r2 - n2 * r3));
        statTij.getMatrix()[2][2] = -c1 * (c2 + 3.0 * r3 * r3) * co;

        return statTij;

      case FundamentalSolution.E:
        c1 = -1.0 / (16.0 * Math.PI * (1.0 - dNu) * dG * Math.pow(dR, 2));
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statEijk = new IMatrix(3, 6);

        statEijk.getMatrix()[0][0] = c1 * (c2 * 2 * r1 - r1 + 3 * r1 * r1 * r1);
        statEijk.getMatrix()[1][0] = c1 * (-r2 + 3 * r1 * r1 * r2);
        statEijk.getMatrix()[2][0] = c1 * (-r3 + 3 * r1 * r1 * r3);

        statEijk.getMatrix()[0][1] = c1 * (-r1 + 3 * r2 * r2 * r1);
        statEijk.getMatrix()[1][1] = c1 * (c2 * 2 * r2 - r2 + 3 * r2 * r2 * r2);
        statEijk.getMatrix()[2][1] = c1 * (-r3 + 3 * r2 * r2 * r3);

        statEijk.getMatrix()[0][2] = c1 * (-r1 + 3 * r3 * r3 * r1);
        statEijk.getMatrix()[1][2] = c1 * (-r2 + 3 * r3 * r3 * r2);
        statEijk.getMatrix()[2][2] = c1 * (c2 * 2 * r3 - r3 + 3 * r3 * r3 * r3);

        statEijk.getMatrix()[0][3] = 2 * (c1 * (c2 * r2 + 3 * r1 * r1 * r2));
        statEijk.getMatrix()[1][3] = 2 * (c1 * (c2 * r1 + 3 * r2 * r2 * r1));
        statEijk.getMatrix()[2][3] = 2 * (c1 * (3 * r1 * r2 * r3));

        statEijk.getMatrix()[0][4] = 2 * (c1 * (c2 * r3 + 3 * r1 * r1 * r3));
        statEijk.getMatrix()[1][4] = 2 * (c1 * (3 * r1 * r2 * r3));
        statEijk.getMatrix()[2][4] = 2 * (c1 * (c2 * r1 + 3 * r3 * r3 * r1));

        statEijk.getMatrix()[0][5] = 2 * (c1 * (3 * r1 * r2 * r3));
        statEijk.getMatrix()[1][5] = 2 * (c1 * (c2 * r3 + 3 * r2 * r2 * r3));
        statEijk.getMatrix()[2][5] = 2 * (c1 * (c2 * r2 + 3 * r3 * r3 * r2));

        return statEijk;

      case FundamentalSolution.R:
        c1 = -1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statRijk = new IMatrix(3, 6);

        statRijk.getMatrix()[0][0] = c1 * (c2 * r1 + 3 * r1 * r1 * r1);
        statRijk.getMatrix()[1][0] = c1 * (-c2 * r2 + 3 * r1 * r1 * r2);
        statRijk.getMatrix()[2][0] = c1 * (-c2 * r3 + 3 * r1 * r1 * r3);

        statRijk.getMatrix()[0][1] = c1 * (-c2 * r1 + 3 * r1 * r2 * r2);
        statRijk.getMatrix()[1][1] = c1 * (c2 * r2 + 3 * r2 * r2 * r2);
        statRijk.getMatrix()[2][1] = c1 * (-c2 * r3 + 3 * r2 * r2 * r3);

        statRijk.getMatrix()[0][2] = c1 * (-c2 * r1 + 3 * r1 * r3 * r3);
        statRijk.getMatrix()[1][2] = c1 * (-c2 * r2 + 3 * r2 * r3 * r3);
        statRijk.getMatrix()[2][2] = c1 * (c2 * r3 + 3 * r3 * r3 * r3);

        statRijk.getMatrix()[0][3] = 2 * (c1 * (c2 * r2 + 3 * r1 * r1 * r2));
        statRijk.getMatrix()[1][3] = 2 * (c1 * (c2 * r1 + 3 * r1 * r2 * r2));
        statRijk.getMatrix()[2][3] = 2 * (c1 * (3 * r1 * r2 * r3));

        statRijk.getMatrix()[0][4] = 2 * (c1 * (c2 * r3 + 3 * r1 * r1 * r3));
        statRijk.getMatrix()[1][4] = 2 * (c1 * (3 * r1 * r2 * r3));
        statRijk.getMatrix()[2][4] = 2 * (c1 * (c2 * r1 + 3 * r3 * r3 * r1));

        statRijk.getMatrix()[0][5] = 2 * (c1 * (3 * r1 * r2 * r3));
        statRijk.getMatrix()[1][5] = 2 * (c1 * (c2 * r3 + 3 * r2 * r2 * r3));
        statRijk.getMatrix()[2][5] = 2 * (c1 * (c2 * r2 + 3 * r3 * r3 * r2));

        return statRijk;

      case FundamentalSolution.DE:
        c1 = 1.0 / (16.0 * Math.PI * (1.0 - dNu) * dG * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statDeijk = new IMatrix(6, 3);

        statDeijk.getMatrix()[0][0] = c1 * r1 * (3 * r1 * r1 - 1 + 2 * c2);
        statDeijk.getMatrix()[1][0] = c1 * r1 * (3 * r2 * r2 - 1);
        statDeijk.getMatrix()[2][0] = c1 * r1 * (3 * r3 * r3 - 1);
        statDeijk.getMatrix()[3][0] = c1 * r2 * (3 * r1 * r1 + c2);
        statDeijk.getMatrix()[4][0] = c1 * r3 * (3 * r1 * r1 + c2);
        statDeijk.getMatrix()[5][0] = 3 * c1 * r1 * r2 * r3;

        statDeijk.getMatrix()[0][1] = c1 * r2 * (3 * r1 * r1 - 1);
        statDeijk.getMatrix()[1][1] = c1 * r2 * (3 * r2 * r2 - 1 + 2 * c2);
        statDeijk.getMatrix()[2][1] = c1 * r2 * (3 * r3 * r3 - 1);
        statDeijk.getMatrix()[3][1] = c1 * r1 * (3 * r2 * r2 + c2);
        statDeijk.getMatrix()[4][1] = 3 * c1 * r1 * r2 * r3;
        statDeijk.getMatrix()[5][1] = c1 * r3 * (3 * r2 * r2 + c2);

        statDeijk.getMatrix()[0][2] = c1 * r3 * (3 * r1 * r1 - 1);
        statDeijk.getMatrix()[1][2] = c1 * r3 * (3 * r2 * r2 - 1);
        statDeijk.getMatrix()[2][2] = c1 * r3 * (3 * r3 * r3 - 1 + 2 * c2);
        statDeijk.getMatrix()[3][2] = 3 * c1 * r1 * r2 * r3;
        statDeijk.getMatrix()[4][2] = c1 * r1 * (3 * r3 * r3 + c2);
        statDeijk.getMatrix()[5][2] = c1 * r2 * (3 * r3 * r3 + c2);

        return statDeijk;

      case FundamentalSolution.SE:
        c1 = 1 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statSekij = new IMatrix(6, 3);

        statSekij.getMatrix()[0][0] = c1
            * (6 * dNu * n1 * r1 * r1 + c2 * (n1 + 3 * n1 * r1 * r1) + 3 * co * r1 * (1 + 2 * dNu - 5 * r1 * r1));
        statSekij.getMatrix()[1][0] = c1
            * (6 * dNu * n2 * r1 * r2 + c2 * (-n1 + 3 * n1 * r2 * r2) + 3 * co * r1 * (1 - 5 * r2 * r2));
        statSekij.getMatrix()[2][0] = c1
            * (6 * dNu * n3 * r1 * r3 + c2 * (-n1 + 3 * n1 * r3 * r3) + 3 * co * r1 * (1 - 5 * r3 * r3));
        statSekij.getMatrix()[3][0] = c1 * (3 * dNu * (n2 * r1 * r1 + n1 * r1 * r2) + c2 * (n2 + 3 * n1 * r1 * r2)
            + 3 * co * r2 * (dNu - 5 * r1 * r1));
        statSekij.getMatrix()[4][0] = c1 * (3 * dNu * (n3 * r1 * r1 + n1 * r1 * r3) + c2 * (n3 + 3 * n1 * r1 * r3)
            + 3 * co * r3 * (dNu - 5 * r1 * r1));
        statSekij.getMatrix()[5][0] = c1
            * (3 * dNu * (n3 * r1 * r2 + n2 * r1 * r3) + 3 * c2 * n1 * r2 * r3 - 15 * co * r1 * r2 * r3);

        statSekij.getMatrix()[0][1] = c1
            * (6 * dNu * n1 * r1 * r2 + c2 * (-n2 + 3 * n2 * r1 * r1) + 3 * co * r2 * (1 - 5 * r1 * r1));
        statSekij.getMatrix()[1][1] = c1
            * (6 * dNu * n2 * r2 * r2 + c2 * (n2 + 3 * n2 * r2 * r2) + 3 * co * r2 * (1 + 2 * dNu - 5 * r2 * r2));
        statSekij.getMatrix()[2][1] = c1
            * (6 * dNu * n3 * r2 * r3 + c2 * (-n2 + 3 * n2 * r3 * r3) + 3 * co * r2 * (1 - 5 * r3 * r3));
        statSekij.getMatrix()[3][1] = c1 * (3 * dNu * (n2 * r1 * r2 + n1 * r2 * r2) + c2 * (n1 + 3 * n2 * r1 * r2)
            + 3 * co * r1 * (dNu - 5 * r2 * r2));
        statSekij.getMatrix()[4][1] = c1
            * (3 * dNu * (n3 * r1 * r2 + n1 * r2 * r3) + 3 * c2 * n2 * r1 * r3 - 15 * co * r1 * r2 * r3);
        statSekij.getMatrix()[5][1] = c1 * (3 * dNu * (n3 * r2 * r2 + n2 * r2 * r3) + c2 * (n3 + 3 * n2 * r2 * r3)
            + 3 * co * r3 * (dNu - 5 * r2 * r2));

        statSekij.getMatrix()[0][2] = c1
            * (6 * dNu * n1 * r1 * r3 + c2 * (-n3 + 3 * n3 * r1 * r1) + 3 * co * r3 * (1 - 5 * r1 * r1));
        statSekij.getMatrix()[1][2] = c1
            * (6 * dNu * n2 * r2 * r3 + c2 * (-n3 + 3 * n3 * r2 * r2) + 3 * co * r3 * (1 - 5 * r2 * r2));
        statSekij.getMatrix()[2][2] = c1
            * (6 * dNu * n3 * r3 * r3 + c2 * (n3 + 3 * n3 * r3 * r3) + 3 * co * r3 * (1 + 2 * dNu - 5 * r3 * r3));
        statSekij.getMatrix()[3][2] = c1
            * (3 * dNu * (n2 * r1 * r3 + n1 * r2 * r3) + 3 * c2 * n3 * r1 * r2 - 15 * co * r1 * r2 * r3);
        statSekij.getMatrix()[4][2] = c1 * (3 * dNu * (n3 * r1 * r3 + n1 * r3 * r3) + c2 * (n1 + 3 * n3 * r1 * r3)
            + 3 * co * r1 * (dNu - 5 * r3 * r3));
        statSekij.getMatrix()[5][2] = c1 * (3 * dNu * (n3 * r2 * r3 + n2 * r3 * r3) + c2 * (n2 + 3 * n3 * r2 * r3)
            + 3 * co * r2 * (dNu - 5 * r3 * r3));

        return statSekij;

      case FundamentalSolution.WE:
        c1 = 1.0 / (16.0 * Math.PI * dG * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statWeijkl = new IMatrix(6, 6);

        statWeijkl.getMatrix()[0][0] = c1 * (-1 + 2 * c2 + r1 * r1 * (6 + 12 * dNu - 15 * r1 * r1));
        statWeijkl.getMatrix()[1][0] = c1 * (-1 - 15 * r1 * r1 * r2 * r2 + 3 * (r1 * r1 + r2 * r2));
        statWeijkl.getMatrix()[2][0] = c1 * (-1 - 15 * r1 * r1 * r3 * r3 + 3 * (r1 * r1 + r3 * r3));
        statWeijkl.getMatrix()[3][0] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1 * r1);
        statWeijkl.getMatrix()[4][0] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1 * r1);
        statWeijkl.getMatrix()[5][0] = c1 * r2 * r3 * (3 - 15 * r1 * r1);

        statWeijkl.getMatrix()[0][1] = c1 * (-1 - 15 * r1 * r1 * r2 * r2 + 3 * (r1 * r1 + r2 * r2));
        statWeijkl.getMatrix()[1][1] = c1 * (-1 + 2 * c2 + r2 * r2 * (6 + 12 * dNu - 15 * r2 * r2));
        statWeijkl.getMatrix()[2][1] = c1 * (-1 - 15 * r2 * r2 * r3 * r3 + 3 * (r2 * r2 + r3 * r3));
        statWeijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2 * r2);
        statWeijkl.getMatrix()[4][1] = c1 * r1 * r3 * (3 - 15 * r2 * r2);
        statWeijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2 * r2);

        statWeijkl.getMatrix()[0][2] = c1 * (-1 - 15 * r1 * r1 * r3 * r3 + 3 * (r1 * r1 + r3 * r3));
        statWeijkl.getMatrix()[1][2] = c1 * (-1 - 15 * r2 * r2 * r3 * r3 + 3 * (r2 * r2 + r3 * r3));
        statWeijkl.getMatrix()[2][2] = c1 * (-1 + 2 * c2 + r3 * r3 * (6 + 12 * dNu - 15 * r3 * r3));
        statWeijkl.getMatrix()[3][2] = c1 * r1 * r2 * (3 - 15 * r3 * r3);
        statWeijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3 * r3);
        statWeijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3 * r3);

        statWeijkl.getMatrix()[0][3] = 2 * (c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1 * r1));
        statWeijkl.getMatrix()[1][3] = 2 * (c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2 * r2));
        statWeijkl.getMatrix()[2][3] = 2 * (c1 * r1 * r2 * (3 - 15 * r3 * r3));
        statWeijkl.getMatrix()[3][3] = 2 * (c1 * (c2 - 15 * r1 * r1 * r2 * r2 + 3 * dNu * (r1 * r1 + r2 * r2)));
        statWeijkl.getMatrix()[4][3] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statWeijkl.getMatrix()[5][3] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));

        statWeijkl.getMatrix()[0][4] = 2 * (c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1 * r1));
        statWeijkl.getMatrix()[1][4] = 2 * (c1 * r1 * r3 * (3 - 15 * r2 * r2));
        statWeijkl.getMatrix()[2][4] = 2 * (c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3 * r3));
        statWeijkl.getMatrix()[3][4] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statWeijkl.getMatrix()[4][4] = 2 * (c1 * (c2 - 15 * r1 * r1 * r3 * r3 + 3 * dNu * (r1 * r1 + r3 * r3)));
        statWeijkl.getMatrix()[5][4] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));

        statWeijkl.getMatrix()[0][5] = 2 * (c1 * r2 * r3 * (3 - 15 * r1 * r1));
        statWeijkl.getMatrix()[1][5] = 2 * (c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2 * r2));
        statWeijkl.getMatrix()[2][5] = 2 * (c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3 * r3));
        statWeijkl.getMatrix()[3][5] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));
        statWeijkl.getMatrix()[4][5] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));
        statWeijkl.getMatrix()[5][5] = 2 * (c1 * (c2 - 15 * r2 * r2 * r3 * r3 + 3 * dNu * (r2 * r2 + r3 * r3)));

        return statWeijkl;

      case FundamentalSolution.VE:
        c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statVeijkl = new IMatrix(6, 6);

        statVeijkl.getMatrix()[0][0] = c1
            * (c2 + 12 * dNu * r1 * r1 - 15 * r1 * r1 * r1 * r1 + 3 * (r1 * r1 + c2 * r1 * r1));
        statVeijkl.getMatrix()[1][0] = c1 * (-c2 - 15 * r1 * r1 * r2 * r2 + 3 * (r1 * r1 + c2 * r2 * r2));
        statVeijkl.getMatrix()[2][0] = c1 * (-c2 - 15 * r1 * r1 * r3 * r3 + 3 * (r1 * r1 + c2 * r3 * r3));
        statVeijkl.getMatrix()[3][0] = c1 * (3 * c2 * r1 * r2 + 6 * dNu * r1 * r2 - 15 * r1 * r1 * r1 * r2);
        statVeijkl.getMatrix()[4][0] = c1 * (3 * c2 * r1 * r3 + 6 * dNu * r1 * r3 - 15 * r1 * r1 * r1 * r3);
        statVeijkl.getMatrix()[5][0] = c1 * r2 * r3 * (3 * c2 - 15 * r1 * r1);

        statVeijkl.getMatrix()[0][1] = c1 * (-c2 - 15 * r1 * r1 * r2 * r2 + 3 * (c2 * r1 * r1 + r2 * r2));
        statVeijkl.getMatrix()[1][1] = c1
            * (c2 + 12 * dNu * r2 * r2 - 15 * r2 * r2 * r2 * r2 + 3 * (c2 * r2 * r2 + r2 * r2));
        statVeijkl.getMatrix()[2][1] = c1 * (-c2 - 15 * r2 * r2 * r3 * r3 + 3 * (r2 * r2 + c2 * r3 * r3));
        statVeijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r2 * r2);
        statVeijkl.getMatrix()[4][1] = c1 * r1 * r3 * (3 * c2 - 15 * r2 * r2);
        statVeijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r2 * r2);

        statVeijkl.getMatrix()[0][2] = c1 * (-c2 - 15 * r1 * r1 * r3 * r3 + 3 * (c2 * r1 * r1 + r3 * r3));
        statVeijkl.getMatrix()[1][2] = c1 * (-c2 - 15 * r2 * r2 * r3 * r3 + 3 * (c2 * r2 * r2 + r3 * r3));
        statVeijkl.getMatrix()[2][2] = c1
            * (c2 + 12 * dNu * r3 * r3 - 15 * r3 * r3 * r3 * r3 + 3 * (r3 * r3 + c2 * r3 * r3));
        statVeijkl.getMatrix()[3][2] = c1 * r1 * r2 * (3 * c2 - 15 * r3 * r3);
        statVeijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3);
        statVeijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3);

        statVeijkl.getMatrix()[0][3] = 2 * (c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1 * r1));
        statVeijkl.getMatrix()[1][3] = 2 * (c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2 * r2));
        statVeijkl.getMatrix()[2][3] = 2 * (c1 * r1 * r2 * (3 - 15 * r3 * r3));
        statVeijkl.getMatrix()[3][3] = 2 * (c1 * (c2 - 15 * r1 * r1 * r2 * r2 + 3 * dNu * (r1 * r1 + r2 * r2)));
        statVeijkl.getMatrix()[4][3] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statVeijkl.getMatrix()[5][3] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));

        statVeijkl.getMatrix()[0][4] = 2 * (c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1 * r1));
        statVeijkl.getMatrix()[1][4] = 2 * (c1 * r1 * r3 * (3 - 15 * r2 * r2));
        statVeijkl.getMatrix()[2][4] = 2 * (c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3 * r3));
        statVeijkl.getMatrix()[3][4] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statVeijkl.getMatrix()[4][4] = 2 * (c1 * (c2 - 15 * r1 * r1 * r3 * r3 + 3 * dNu * (r1 * r1 + r3 * r3)));
        statVeijkl.getMatrix()[5][4] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));

        statVeijkl.getMatrix()[0][5] = 2 * (c1 * r2 * r3 * (3 - 15 * r1 * r1));
        statVeijkl.getMatrix()[1][5] = 2 * (c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2 * r2));
        statVeijkl.getMatrix()[2][5] = 2 * (c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3 * r3));
        statVeijkl.getMatrix()[3][5] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));
        statVeijkl.getMatrix()[4][5] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));
        statVeijkl.getMatrix()[5][5] = 2 * (c1 * (c2 - 15 * r2 * r2 * r3 * r3 + 3 * dNu * (r2 * r2 + r3 * r3)));

        return statVeijkl;

      case FundamentalSolution.D:
        c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statDijk = new IMatrix(6, 3);

        statDijk.getMatrix()[0][0] = c1 * r1 * (3 * r1 * r1 + c2);
        statDijk.getMatrix()[1][0] = c1 * r1 * (3 * r2 * r2 - c2);
        statDijk.getMatrix()[2][0] = c1 * r1 * (3 * r3 * r3 - c2);
        statDijk.getMatrix()[3][0] = c1 * r2 * (3 * r1 * r1 + c2);
        statDijk.getMatrix()[4][0] = c1 * r3 * (3 * r1 * r1 + c2);
        statDijk.getMatrix()[5][0] = 3 * c1 * r1 * r2 * r3;

        statDijk.getMatrix()[0][1] = c1 * r2 * (3 * r1 * r1 - c2);
        statDijk.getMatrix()[1][1] = c1 * r2 * (3 * r2 * r2 + c2);
        statDijk.getMatrix()[2][1] = c1 * r2 * (3 * r3 * r3 - c2);
        statDijk.getMatrix()[3][1] = c1 * r1 * (3 * r2 * r2 + c2);
        statDijk.getMatrix()[4][1] = 3 * c1 * r1 * r2 * r3;
        statDijk.getMatrix()[5][1] = c1 * r3 * (3 * r2 * r2 + c2);

        statDijk.getMatrix()[0][2] = c1 * r3 * (3 * r1 * r1 - c2);
        statDijk.getMatrix()[1][2] = c1 * r3 * (3 * r2 * r2 - c2);
        statDijk.getMatrix()[2][2] = c1 * r3 * (3 * r3 * r3 + c2);
        statDijk.getMatrix()[3][2] = 3 * c1 * r1 * r2 * r3;
        statDijk.getMatrix()[4][2] = c1 * r1 * (3 * r3 * r3 + c2);
        statDijk.getMatrix()[5][2] = c1 * r2 * (3 * r3 * r3 + c2);

        return statDijk;

      case FundamentalSolution.S:
        c1 = dG / (4.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;
        c3 = 1.0 - 4.0 * dNu;

        IMatrix statSijk = new IMatrix(6, 3);

        statSijk.getMatrix()[0][0] = c1 * (-c3 * n1 + 6 * dNu * n1 * r1 * r1 + c2 * n1 * (2 + 3 * r1 * r1)
            + 3 * co * r1 * (c2 + 2 * dNu - 5 * r1 * r1));
        statSijk.getMatrix()[1][0] = c1
            * (-c3 * n1 + 6 * dNu * n2 * r1 * r2 + 3 * c2 * n1 * r2 * r2 + 3 * co * r1 * (c2 - 5 * r2 * r2));
        statSijk.getMatrix()[2][0] = c1
            * (-c3 * n1 + 6 * dNu * n3 * r1 * r3 + 3 * c2 * n1 * r3 * r3 + 3 * co * r1 * (c2 - 5 * r3 * r3));
        statSijk.getMatrix()[3][0] = c1 * (3 * dNu * (n2 * r1 * r1 + n1 * r1 * r2) + c2 * n2 + 3 * c2 * n1 * r1 * r2
            + 3 * co * r2 * (dNu - 5 * r1 * r1));
        statSijk.getMatrix()[4][0] = c1 * (3 * dNu * (n3 * r1 * r1 + n1 * r1 * r3) + c2 * n3 + 3 * c2 * n1 * r1 * r3
            + 3 * co * r3 * (dNu - 5 * r1 * r1));
        statSijk.getMatrix()[5][0] = c1
            * (3 * dNu * (n3 * r1 * r2 + n2 * r1 * r3) + 3 * c2 * n1 * r2 * r3 - 15 * co * r1 * r2 * r3);

        statSijk.getMatrix()[0][1] = c1
            * (-c3 * n2 + 6 * dNu * n1 * r1 * r2 + 3 * c2 * n2 * r1 * r1 + 3 * co * r2 * (c2 - 5 * r1 * r1));
        statSijk.getMatrix()[1][1] = c1 * (-c3 * n2 + 6 * dNu * n2 * r2 * r2 + c2 * n2 * (2 + 3 * r2 * r2)
            + 3 * co * r2 * (c2 + 2 * dNu - 5 * r2 * r2));
        statSijk.getMatrix()[2][1] = c1
            * (-c3 * n2 + 6 * dNu * n3 * r2 * r3 + 3 * c2 * n2 * r3 * r3 + 3 * co * r2 * (c2 - 5 * r3 * r3));
        statSijk.getMatrix()[3][1] = c1 * (3 * dNu * (n2 * r1 * r2 + n1 * r2 * r2) + c2 * n1 + 3 * c2 * n2 * r1 * r2
            + 3 * co * r1 * (dNu - 5 * r2 * r2));
        statSijk.getMatrix()[4][1] = c1
            * (3 * dNu * (n3 * r1 * r2 + n1 * r2 * r3) + 3 * c2 * n2 * r1 * r3 - 15 * co * r1 * r2 * r3);
        statSijk.getMatrix()[5][1] = c1 * (3 * dNu * (n3 * r2 * r2 + n2 * r2 * r3) + c2 * n3 + 3 * c2 * n2 * r2 * r3
            + 3 * co * r3 * (dNu - 5 * r2 * r2));

        statSijk.getMatrix()[0][2] = c1
            * (-c3 * n3 + 6 * dNu * n1 * r1 * r3 + 3 * c2 * n3 * r1 * r1 + 3 * co * r3 * (c2 - 5 * r1 * r1));
        statSijk.getMatrix()[1][2] = c1
            * (-c3 * n3 + 6 * dNu * n2 * r2 * r3 + 3 * c2 * n3 * r2 * r2 + 3 * co * r3 * (c2 - 5 * r2 * r2));
        statSijk.getMatrix()[2][2] = c1 * (-c3 * n3 + 6 * dNu * n3 * r3 * r3 + c2 * n3 * (2 + 3 * r3 * r3)
            + 3 * co * r3 * (c2 + 2 * dNu - 5 * r3 * r3));
        statSijk.getMatrix()[3][2] = c1
            * (3 * dNu * (n2 * r1 * r3 + n1 * r2 * r3) + 3 * c2 * n3 * r1 * r2 - 15 * co * r1 * r2 * r3);
        statSijk.getMatrix()[4][2] = c1 * (3 * dNu * (n3 * r1 * r3 + n1 * r3 * r3) + c2 * n1 + 3 * c2 * n3 * r1 * r3
            + 3 * co * r1 * (dNu - 5 * r3 * r3));
        statSijk.getMatrix()[5][2] = c1 * (3 * dNu * (n3 * r2 * r3 + n2 * r3 * r3) + c2 * n2 + 3 * c2 * n3 * r2 * r3
            + 3 * co * r2 * (dNu - 5 * r3 * r3));

        return statSijk;

      case FundamentalSolution.W:
        c1 = 1.0 / (8.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;

        IMatrix statWijkl = new IMatrix(6, 6);

        statWijkl.getMatrix()[0][0] = c1 * (c2 + 3 * r1 * r1 * (1 + c2 + 4 * dNu - 5 * r1 * r1));
        statWijkl.getMatrix()[1][0] = c1 * (c2 * (-1 + 3 * r1 * r1) + r2 * r2 * (3 - 15 * r1 * r1));
        statWijkl.getMatrix()[2][0] = c1 * (c2 * (-1 + 3 * r1 * r1) + r3 * r3 * (3 - 15 * r1 * r1));
        statWijkl.getMatrix()[3][0] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r1 * r1);
        statWijkl.getMatrix()[4][0] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r1 * r1);
        statWijkl.getMatrix()[5][0] = c1 * (3 * r2 * r3 - 15 * r1 * r1 * r2 * r3);

        statWijkl.getMatrix()[0][1] = c1 * (c2 * (-1 + 3 * r2 * r2) + r1 * r1 * (3 - 15 * r2 * r2));
        statWijkl.getMatrix()[1][1] = c1 * (c2 + 3 * r2 * r2 * (1 + c2 + 4 * dNu - 5 * r2 * r2));
        statWijkl.getMatrix()[2][1] = c1 * (c2 * (-1 + 3 * r2 * r2) + r3 * r3 * (3 - 15 * r2 * r2));
        statWijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 + 6 * dNu - 15 * r2 * r2);
        statWijkl.getMatrix()[4][1] = c1 * (3 * r1 * r3 - 15 * r1 * r2 * r2 * r3);
        statWijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r2 * r2);

        statWijkl.getMatrix()[0][2] = c1 * (c2 * (-1 + 3 * r3 * r3) + r1 * r1 * (3 - 15 * r3 * r3));
        statWijkl.getMatrix()[1][2] = c1 * (c2 * (-1 + 3 * r3 * r3) + r2 * r2 * (3 - 15 * r3 * r3));
        statWijkl.getMatrix()[2][2] = c1 * (c2 + 3 * r3 * r3 * (1 + c2 + 4 * dNu - 5 * r3 * r3));
        statWijkl.getMatrix()[3][2] = c1 * (3 * r1 * r2 - 15 * r1 * r2 * r3 * r3);
        statWijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 + 6 * dNu - 15 * r3 * r3);
        statWijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 + 6 * dNu - 15 * r3 * r3);

        statWijkl.getMatrix()[0][3] = 2 * (c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r1 * r1));
        statWijkl.getMatrix()[1][3] = 2 * (c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r2 * r2));
        statWijkl.getMatrix()[2][3] = 2 * (c1 * r1 * r2 * (3 * c2 - 15 * r3 * r3));
        statWijkl.getMatrix()[3][3] = 2 * (c1 * (c2 + 3 * dNu * (r1 * r1 + r2 * r2) - 15 * r1 * r1 * r2 * r2));
        statWijkl.getMatrix()[4][3] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statWijkl.getMatrix()[5][3] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));

        statWijkl.getMatrix()[0][4] = 2 * (c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r1 * r1));
        statWijkl.getMatrix()[1][4] = 2 * (c1 * r1 * r3 * (3 * c2 - 15 * r2 * r2));
        statWijkl.getMatrix()[2][4] = 2 * (c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3));
        statWijkl.getMatrix()[3][4] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statWijkl.getMatrix()[4][4] = 2 * (c1 * (c2 + 3 * dNu * (r1 * r1 + r3 * r3) - 15 * r1 * r1 * r3 * r3));
        statWijkl.getMatrix()[5][4] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));

        statWijkl.getMatrix()[0][5] = 2 * (c1 * r2 * r3 * (3 * c2 - 15 * r1 * r1));
        statWijkl.getMatrix()[1][5] = 2 * (c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r2 * r2));
        statWijkl.getMatrix()[2][5] = 2 * (c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3));
        statWijkl.getMatrix()[3][5] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));
        statWijkl.getMatrix()[4][5] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));
        statWijkl.getMatrix()[5][5] = 2 * (c1 * (c2 + 3 * dNu * (r2 * r2 + r3 * r3) - 15 * r2 * r2 * r3 * r3));

        return statWijkl;

      case FundamentalSolution.V:
        c1 = dG / (4.0 * Math.PI * (1.0 - dNu) * dR * dR * dR);
        c2 = 1.0 - 2.0 * dNu;
        c3 = 1.0 - 4.0 * dNu;

        IMatrix statVijkl = new IMatrix(6, 6);

        statVijkl.getMatrix()[0][0] = c1
            * (2 * c2 - c3 + 6 * c2 * r1 * r1 + 12 * dNu * r1 * r1 - 15 * r1 * r1 * r1 * r1);
        statVijkl.getMatrix()[1][0] = c1 * (-c3 - 15 * r1 * r1 * r2 * r2 + 3 * c2 * (r1 * r1 + r2 * r2));
        statVijkl.getMatrix()[2][0] = c1 * (-c3 - 15 * r1 * r1 * r3 * r3 + 3 * c2 * (r1 * r1 + r3 * r3));
        statVijkl.getMatrix()[3][0] = c1 * (3 * c2 * r1 * r2 + 6 * dNu * r1 * r2 - 15 * r1 * r1 * r1 * r2);
        statVijkl.getMatrix()[4][0] = c1 * (3 * c2 * r1 * r3 + 6 * dNu * r1 * r3 - 15 * r1 * r1 * r1 * r3);
        statVijkl.getMatrix()[5][0] = c1 * r2 * r3 * (3 * c2 - 15 * r1 * r1);

        statVijkl.getMatrix()[0][1] = c1 * (-c3 - 15 * r1 * r1 * r2 * r2 + 3 * c2 * (r1 * r1 + r2 * r2));
        statVijkl.getMatrix()[1][1] = c1
            * (2 * c2 - c3 + 6 * c2 * r2 * r2 + 12 * dNu * r2 * r2 - 15 * r2 * r2 * r2 * r2);
        statVijkl.getMatrix()[2][1] = c1 * (-c3 - 15 * r2 * r2 * r3 * r3 + 3 * c2 * (r2 * r2 + r3 * r3));
        statVijkl.getMatrix()[3][1] = c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r2 * r2);
        statVijkl.getMatrix()[4][1] = c1 * r1 * r3 * (3 * c2 - 15 * r2 * r2);
        statVijkl.getMatrix()[5][1] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r2 * r2);

        statVijkl.getMatrix()[0][2] = c1 * (-c3 - 15 * r1 * r1 * r3 * r3 + 3 * c2 * (r1 * r1 + r3 * r3));
        statVijkl.getMatrix()[1][2] = c1 * (-c3 - 15 * r2 * r2 * r3 * r3 + 3 * c2 * (r2 * r2 + r3 * r3));
        statVijkl.getMatrix()[2][2] = c1
            * (2 * c2 - c3 + 6 * c2 * r3 * r3 + 12 * dNu * r3 * r3 - 15 * r3 * r3 * r3 * r3);
        statVijkl.getMatrix()[3][2] = c1 * r1 * r2 * (3 * c2 - 15 * r3 * r3);
        statVijkl.getMatrix()[4][2] = c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3);
        statVijkl.getMatrix()[5][2] = c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3);

        statVijkl.getMatrix()[0][3] = 2 * (c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r1 * r1));
        statVijkl.getMatrix()[1][3] = 2 * (c1 * r1 * r2 * (3 * c2 + 6 * dNu - 15 * r2 * r2));
        statVijkl.getMatrix()[2][3] = 2 * (c1 * r1 * r2 * (3 * c2 - 15 * r3 * r3));
        statVijkl.getMatrix()[3][3] = 2 * (c1 * (c2 - 15 * r1 * r1 * r2 * r2 + 3 * dNu * (r1 * r1 + r2 * r2)));
        statVijkl.getMatrix()[4][3] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statVijkl.getMatrix()[5][3] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));

        statVijkl.getMatrix()[0][4] = 2 * (c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r1 * r1));
        statVijkl.getMatrix()[1][4] = 2 * (c1 * r1 * r3 * (3 * c2 - 15 * r2 * r2));
        statVijkl.getMatrix()[2][4] = 2 * (c1 * r1 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3));
        statVijkl.getMatrix()[3][4] = 2 * (c1 * r2 * r3 * (3 * dNu - 15 * r1 * r1));
        statVijkl.getMatrix()[4][4] = 2 * (c1 * (c2 - 15 * r1 * r1 * r3 * r3 + 3 * dNu * (r1 * r1 + r3 * r3)));
        statVijkl.getMatrix()[5][4] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));

        statVijkl.getMatrix()[0][5] = 2 * (c1 * r2 * r3 * (3 * c2 - 15 * r1 * r1));
        statVijkl.getMatrix()[1][5] = 2 * (c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r2 * r2));
        statVijkl.getMatrix()[2][5] = 2 * (c1 * r2 * r3 * (3 * c2 + 6 * dNu - 15 * r3 * r3));
        statVijkl.getMatrix()[3][5] = 2 * (c1 * r1 * r3 * (3 * dNu - 15 * r2 * r2));
        statVijkl.getMatrix()[4][5] = 2 * (c1 * r1 * r2 * (3 * dNu - 15 * r3 * r3));
        statVijkl.getMatrix()[5][5] = 2 * (c1 * (c2 - 15 * r2 * r2 * r3 * r3 + 3 * dNu * (r2 * r2 + r3 * r3)));

        return statVijkl;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelSize(int key) {

    IMatrix kernel = new IMatrix(0, 0);
    switch (key) {
      case FundamentalSolution.U:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.T:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.E:
        kernel.setSize(3, 6);
        break;
      case FundamentalSolution.R:
        kernel.setSize(3, 6);
        break;
      case FundamentalSolution.DE:
        kernel.setSize(6, 3);
        break;
      case FundamentalSolution.SE:
        kernel.setSize(6, 3);
        break;
      case FundamentalSolution.WE:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.VE:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.FE:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.HE:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.D:
        kernel.setSize(6, 3);
        break;
      case FundamentalSolution.S:
        kernel.setSize(6, 3);
        break;
      case FundamentalSolution.W:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.V:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.F:
        kernel.setSize(6, 6);
        break;
      case FundamentalSolution.H:
        kernel.setSize(6, 6);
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
        kernel = 2;
        break;
      case FundamentalSolution.T:
        kernel = 3;
        break;
      case FundamentalSolution.E:
        kernel = 3;
        break;
      case FundamentalSolution.R:
        kernel = 3;
        break;
      case FundamentalSolution.DE:
        kernel = 3;
        break;
      case FundamentalSolution.SE:
        kernel = 4;
        break;
      case FundamentalSolution.WE:
        kernel = 4;
        break;
      case FundamentalSolution.VE:
        kernel = 4;
        break;
      case FundamentalSolution.FE:
        kernel = 0;
        break;
      case FundamentalSolution.HE:
        kernel = 0;
        break;
      case FundamentalSolution.D:
        kernel = 3;
        break;
      case FundamentalSolution.S:
        kernel = 4;
        break;
      case FundamentalSolution.W:
        kernel = 4;
        break;
      case FundamentalSolution.V:
        kernel = 4;
        break;
      case FundamentalSolution.F:
        kernel = 0;
        break;
      case FundamentalSolution.H:
        kernel = 0;
        break;
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public IMatrix getSecondBieFreeTerm(int key, HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dG = dE / (2.0 * (1.0 + dNu));

    double c1 = 0.0;
    double c2 = 0.0;
    double c3 = 0.0;

    switch (key) {

      case FundamentalSolution.FE:
        c1 = -1.0 / (30.0 * dG * (1.0 - dNu));
        c2 = 4.0 - 5.0 * dNu;

        IMatrix statFeijkl = new IMatrix(6, 6);

        statFeijkl.getMatrix()[0][0] = c1 * (1 - 2 * c2);
        statFeijkl.getMatrix()[1][0] = c1;
        statFeijkl.getMatrix()[2][0] = c1;
        statFeijkl.getMatrix()[3][0] = 0;
        statFeijkl.getMatrix()[5][0] = 0;
        statFeijkl.getMatrix()[4][0] = 0;

        statFeijkl.getMatrix()[0][1] = c1;
        statFeijkl.getMatrix()[1][1] = c1 * (1 - 2 * c2);
        statFeijkl.getMatrix()[2][1] = c1;
        statFeijkl.getMatrix()[3][1] = 0;
        statFeijkl.getMatrix()[4][1] = 0;
        statFeijkl.getMatrix()[5][1] = 0;

        statFeijkl.getMatrix()[0][2] = c1;
        statFeijkl.getMatrix()[1][2] = c1;
        statFeijkl.getMatrix()[2][2] = c1 * (1 - 2 * c2);
        statFeijkl.getMatrix()[3][2] = 0;
        statFeijkl.getMatrix()[4][2] = 0;
        statFeijkl.getMatrix()[5][2] = 0;

        statFeijkl.getMatrix()[0][3] = 0;
        statFeijkl.getMatrix()[1][3] = 0;
        statFeijkl.getMatrix()[2][3] = 0;
        statFeijkl.getMatrix()[3][3] = 2 * (-c1 * c2);
        statFeijkl.getMatrix()[4][3] = 0;
        statFeijkl.getMatrix()[5][3] = 0;

        statFeijkl.getMatrix()[0][4] = 0;
        statFeijkl.getMatrix()[1][4] = 0;
        statFeijkl.getMatrix()[2][4] = 0;
        statFeijkl.getMatrix()[3][4] = 0;
        statFeijkl.getMatrix()[4][4] = 2 * (-c1 * c2);
        statFeijkl.getMatrix()[5][4] = 0;

        statFeijkl.getMatrix()[0][5] = 0;
        statFeijkl.getMatrix()[1][5] = 0;
        statFeijkl.getMatrix()[2][5] = 0;
        statFeijkl.getMatrix()[3][5] = 0;
        statFeijkl.getMatrix()[4][5] = 0;
        statFeijkl.getMatrix()[5][5] = 2 * (-c1 * c2);

        return statFeijkl;

      case FundamentalSolution.F:
        c1 = -1.0 / (30.0 * (1.0 - dNu));
        c2 = 7.0 - 5.0 * dNu;
        c3 = 2.0 - 10.0 * dNu;

        IMatrix statFsijkl = new IMatrix(6, 6);

        statFsijkl.getMatrix()[0][0] = c1 * (2 * c2 + c3);
        statFsijkl.getMatrix()[1][0] = c1 * c3;
        statFsijkl.getMatrix()[2][0] = c1 * c3;
        statFsijkl.getMatrix()[3][0] = 0;
        statFsijkl.getMatrix()[4][0] = 0;
        statFsijkl.getMatrix()[5][0] = 0;

        statFsijkl.getMatrix()[0][1] = c1 * c3;
        statFsijkl.getMatrix()[1][1] = c1 * (2 * c2 + c3);
        statFsijkl.getMatrix()[2][1] = c1 * c3;
        statFsijkl.getMatrix()[3][1] = 0;
        statFsijkl.getMatrix()[4][1] = 0;
        statFsijkl.getMatrix()[5][1] = 0;

        statFsijkl.getMatrix()[0][2] = c1 * c3;
        statFsijkl.getMatrix()[1][2] = c1 * c3;
        statFsijkl.getMatrix()[2][2] = c1 * (2 * c2 + c3);
        statFsijkl.getMatrix()[3][2] = 0;
        statFsijkl.getMatrix()[4][2] = 0;
        statFsijkl.getMatrix()[5][2] = 0;

        statFsijkl.getMatrix()[0][3] = 0;
        statFsijkl.getMatrix()[1][3] = 0;
        statFsijkl.getMatrix()[2][3] = 0;
        statFsijkl.getMatrix()[3][3] = 2 * (c1 * c2);
        statFsijkl.getMatrix()[4][3] = 0;
        statFsijkl.getMatrix()[5][3] = 0;

        statFsijkl.getMatrix()[0][4] = 0;
        statFsijkl.getMatrix()[1][4] = 0;
        statFsijkl.getMatrix()[2][4] = 0;
        statFsijkl.getMatrix()[3][4] = 0;
        statFsijkl.getMatrix()[4][4] = 2 * (c1 * c2);
        statFsijkl.getMatrix()[5][4] = 0;

        statFsijkl.getMatrix()[0][5] = 0;
        statFsijkl.getMatrix()[1][5] = 0;
        statFsijkl.getMatrix()[2][5] = 0;
        statFsijkl.getMatrix()[3][5] = 0;
        statFsijkl.getMatrix()[4][5] = 0;
        statFsijkl.getMatrix()[5][5] = 2 * (c1 * c2);

        return statFsijkl;

      case FundamentalSolution.HE:
        c1 = 1.0 / (15.0 * (1.0 - dNu));
        c2 = 4.0 - 5.0 * dNu;
        c3 = 1.0 - 5.0 * dNu;

        IMatrix statHeijkl = new IMatrix(6, 6);

        statHeijkl.getMatrix()[0][0] = c1 * (2 * c2 - c3);
        statHeijkl.getMatrix()[1][0] = -c1 * c3;
        statHeijkl.getMatrix()[2][0] = -c1 * c3;
        statHeijkl.getMatrix()[3][0] = 0;
        statHeijkl.getMatrix()[4][0] = 0;
        statHeijkl.getMatrix()[5][0] = 0;

        statHeijkl.getMatrix()[0][1] = -c1 * c3;
        statHeijkl.getMatrix()[1][1] = c1 * (2 * c2 - c3);
        statHeijkl.getMatrix()[2][1] = -c1 * c3;
        statHeijkl.getMatrix()[3][1] = 0;
        statHeijkl.getMatrix()[4][1] = 0;
        statHeijkl.getMatrix()[5][1] = 0;

        statHeijkl.getMatrix()[0][2] = -c1 * c3;
        statHeijkl.getMatrix()[1][2] = -c1 * c3;
        statHeijkl.getMatrix()[2][2] = c1 * (2 * c2 - c3);
        statHeijkl.getMatrix()[3][2] = 0;
        statHeijkl.getMatrix()[4][2] = 0;
        statHeijkl.getMatrix()[5][2] = 0;

        statHeijkl.getMatrix()[0][3] = 0;
        statHeijkl.getMatrix()[1][3] = 0;
        statHeijkl.getMatrix()[2][3] = 0;
        statHeijkl.getMatrix()[3][3] = 2 * (c1 * c2);
        statHeijkl.getMatrix()[4][3] = 0;
        statHeijkl.getMatrix()[5][3] = 0;

        statHeijkl.getMatrix()[0][4] = 0;
        statHeijkl.getMatrix()[1][4] = 0;
        statHeijkl.getMatrix()[2][4] = 0;
        statHeijkl.getMatrix()[3][4] = 0;
        statHeijkl.getMatrix()[4][4] = 2 * (c1 * c2);
        statHeijkl.getMatrix()[5][4] = 0;

        statHeijkl.getMatrix()[0][5] = 0;
        statHeijkl.getMatrix()[1][5] = 0;
        statHeijkl.getMatrix()[2][5] = 0;
        statHeijkl.getMatrix()[3][5] = 0;
        statHeijkl.getMatrix()[4][5] = 0;
        statHeijkl.getMatrix()[5][5] = 2 * (c1 * c2);

        return statHeijkl;

      case FundamentalSolution.H:
        c1 = -dG / (15.0 * (1.0 - dNu));
        c2 = 7.0 - 5.0 * dNu;
        c3 = 2.0 + 10.0 * dNu;

        IMatrix statHijkl = new IMatrix(6, 6);

        statHijkl.getMatrix()[0][0] = c1 * (2 * c2 + c3);
        statHijkl.getMatrix()[1][0] = c1 * c3;
        statHijkl.getMatrix()[2][0] = c1 * c3;
        statHijkl.getMatrix()[3][0] = 0;
        statHijkl.getMatrix()[4][0] = 0;
        statHijkl.getMatrix()[5][0] = 0;

        statHijkl.getMatrix()[0][1] = c1 * c3;
        statHijkl.getMatrix()[1][1] = c1 * (2 * c2 + c3);
        statHijkl.getMatrix()[2][1] = c1 * c3;
        statHijkl.getMatrix()[3][1] = 0;
        statHijkl.getMatrix()[4][1] = 0;
        statHijkl.getMatrix()[5][1] = 0;

        statHijkl.getMatrix()[0][2] = c1 * c3;
        statHijkl.getMatrix()[1][2] = c1 * c3;
        statHijkl.getMatrix()[2][2] = c1 * (2 * c2 + c3);
        statHijkl.getMatrix()[3][2] = 0;
        statHijkl.getMatrix()[4][2] = 0;
        statHijkl.getMatrix()[5][2] = 0;

        statHijkl.getMatrix()[0][3] = 0;
        statHijkl.getMatrix()[1][3] = 0;
        statHijkl.getMatrix()[2][3] = 0;
        statHijkl.getMatrix()[3][3] = 2 * (c1 * c2);
        statHijkl.getMatrix()[4][3] = 0;
        statHijkl.getMatrix()[5][3] = 0;

        statHijkl.getMatrix()[0][4] = 0;
        statHijkl.getMatrix()[1][4] = 0;
        statHijkl.getMatrix()[2][4] = 0;
        statHijkl.getMatrix()[3][4] = 0;
        statHijkl.getMatrix()[4][4] = 2 * (c1 * c2);
        statHijkl.getMatrix()[5][4] = 0;

        statHijkl.getMatrix()[0][5] = 0;
        statHijkl.getMatrix()[1][5] = 0;
        statHijkl.getMatrix()[2][5] = 0;
        statHijkl.getMatrix()[3][5] = 0;
        statHijkl.getMatrix()[4][5] = 0;
        statHijkl.getMatrix()[5][5] = 2 * (c1 * c2);

        return statHijkl;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

}