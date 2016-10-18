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
 * A class containing the ReissnerMindlinPlate set of fundamental solutions.
 * 
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class ReissnerMindlinPlate extends FundamentalSolution {

  public static final int KAPPA_S = 21;
  public static final int KAPPA_R = 22;
  public static final int T_D = 23;
  public static final int U3 = 24;
  public static final int D3 = 25;

  public static final int KAPPA_PS = 26;
  public static final int KAPPA_PR = 27;

  public static final int U_GLOBAL = 29;
  public static final int T_GLOBAL = 30;
  public static final int D_GLOBAL = 31;
  public static final int KAPPA_S_GLOBAL = 32;
  public static final int KAPPA_R_GLOBAL = 33;

  @Override
  public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    IVector vDrDx = new IVector(2);

    double dR = nodeP.computeRadiusAndDirectionData(nodeQ, vDrDx);
    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dTh = matValues.get("THICKNESS");

    double alamb = Math.sqrt(10) / dTh;
    double z = alamb * dR;
    double[] values = BesselEquation.getBesselValues(z);
    double aZ = values[0];
    double bZ = values[1];
    double dBC = values[2];
    double k1z = values[3];
    double k0z = values[4];

    double dM = dE * Math.pow(dTh, 3) / (12.0 * (1.0 - (Math.pow(dNu, 2))));
    double cons1 = 1.0 / (8.0 * Math.PI * dM);
    double cons2 = 1.0 - dNu;
    double cons0 = cons2 / (8.0 * Math.PI);
    double cons3 = cons1 / (Math.pow(alamb, 2) * cons2);
    double cons4 = 2.0 * cons2;
    double cons5 = cons1 / cons2;
    double cons6 = 1.0 / (4.0 * Math.PI);
    double cons7 = Math.pow(alamb, 2) / (2.0 * Math.PI);
    double cons8 = 2.0 * (1.0 + dNu) / cons2;
    double cons9 = 2.0 * cons6;
    double con10 = dNu / (cons2 * Math.pow(alamb, 2));

    double n1 = vNormal.getVector()[0];
    double n2 = vNormal.getVector()[1];

    double r1 = vDrDx.getVector()[0];
    double r2 = vDrDx.getVector()[1];

    double dRN = r1 * n1 + r2 * n2;

    switch (key) {

      case ReissnerMindlinPlate.U_GLOBAL:

        IMatrix statUijGlobal = new IMatrix(3, 3);

        double u1 = (8.0 * bZ - cons2 * (2.0 * Math.log(z) - 1.0));
        double u2 = -(8.0 * aZ + cons4);
        double u3 = cons5 * (8.0 * aZ + cons4);
        double u4 = cons1 * (2.0 * Math.log(z) - 1.0) * dR;

        statUijGlobal.getMatrix()[0][0] = cons5 * (u1 + u2 * r1 * r1);
        statUijGlobal.getMatrix()[0][1] = -u3 * r1 * r2;
        statUijGlobal.getMatrix()[0][2] = u4 * r1;
        statUijGlobal.getMatrix()[1][0] = -u3 * r1 * r2;
        statUijGlobal.getMatrix()[1][1] = cons5 * (u1 + u2 * r2 * r2);
        statUijGlobal.getMatrix()[1][2] = u4 * r2;
        statUijGlobal.getMatrix()[2][0] = -u4 * r1;
        statUijGlobal.getMatrix()[2][1] = -u4 * r2;
        statUijGlobal.getMatrix()[2][2] = cons3 * (cons2 * Math.pow(z, 2) * (Math.log(z) - 1.0) - 8.0 * Math.log(z));

        return statUijGlobal;

      case FundamentalSolution.U:

        return transformLocalSystem(getKernel(ReissnerMindlinPlate.U_GLOBAL, nodeP, nodeQ, vNormal, matValues),
            vNormal);

      case ReissnerMindlinPlate.T_GLOBAL:

        IMatrix statTijGlobal = new IMatrix(3, 3);

        double t1 = (4.0 * aZ + 2.0 * z * k1z + cons2);
        double t2 = (4.0 * aZ + 1.0 + dNu);
        double t3 = (16.0 * aZ + 4.0 * z * k1z + cons4);
        double t4 = (cons8 * Math.log(z) - 1.0);

        statTijGlobal.getMatrix()[0][0] = -cons6 / dR * (t1 * (dRN + r1 * n1) + t2 * r1 * n1 - t3 * r1 * r1 * dRN);
        statTijGlobal.getMatrix()[0][1] = -cons6 / dR * (t1 * r2 * n1 + t2 * r1 * n2 - t3 * r1 * r2 * dRN);
        statTijGlobal.getMatrix()[0][2] = cons7 * (bZ * n1 - aZ * r1 * dRN);
        statTijGlobal.getMatrix()[1][0] = -cons6 / dR * (t1 * r1 * n2 + t2 * r2 * n1 - t3 * r1 * r2 * dRN);
        statTijGlobal.getMatrix()[1][1] = -cons6 / dR * (t1 * (dRN + r2 * n2) + t2 * r2 * n2 - t3 * r2 * r2 * dRN);
        statTijGlobal.getMatrix()[1][2] = cons7 * (bZ * n2 - aZ * r2 * dRN);
        statTijGlobal.getMatrix()[2][0] = -cons0 * (t4 * n1 + 2.0 * r1 * dRN);
        statTijGlobal.getMatrix()[2][1] = -cons0 * (t4 * n2 + 2.0 * r2 * dRN);
        statTijGlobal.getMatrix()[2][2] = -cons9 / dR * dRN;

        return statTijGlobal;

      case FundamentalSolution.T:

        return transformLocalSystem(getKernel(ReissnerMindlinPlate.T_GLOBAL, nodeP, nodeQ, vNormal, matValues),
            vNormal);

      case ReissnerMindlinPlate.T_D:

        IMatrix mTij = getKernel(ReissnerMindlinPlate.T_GLOBAL, nodeP, nodeQ, vNormal, matValues);

        IMatrix d = new IMatrix(3, 3);
        d.setIdentity();
        d.getMatrix()[2][0] = nodeP.getX() - nodeQ.getX();
        d.getMatrix()[2][1] = nodeP.getY() - nodeQ.getY();

        IMatrix statTD = mTij.mul2(d);

        return statTD;

      case ReissnerMindlinPlate.KAPPA_S_GLOBAL:

        IMatrix statKappaSGlobalij = new IMatrix(3, 3);

        statKappaSGlobalij.getMatrix()[0][0] = (3.0 - dNu) / (4.0 * Math.PI * dM * (1.0 - dNu));
        statKappaSGlobalij.getMatrix()[1][1] = (3.0 - dNu) / (4.0 * Math.PI * dM * (1.0 - dNu));
        statKappaSGlobalij.getMatrix()[2][2] = 1.0 / (Math.PI * dM * (1.0 - dNu) * alamb * alamb);

        return statKappaSGlobalij;

      case ReissnerMindlinPlate.KAPPA_S:

        return transformLocalSystem(getKernel(ReissnerMindlinPlate.KAPPA_S_GLOBAL, nodeP, nodeQ, vNormal, matValues),
            vNormal);

      case ReissnerMindlinPlate.KAPPA_R_GLOBAL:

        double dC1 = 1.0 / (8.0 * Math.PI * dM * (1.0 - dNu));

        IMatrix statKappaRGlobalij = new IMatrix(3, 3);

        statKappaRGlobalij.getMatrix()[0][0] = dC1
            * (-(8.0 * aZ + 2.0 * (1 - dNu)) * r1 * r1 + (8.0 * dBC + 1.0 - dNu));
        statKappaRGlobalij.getMatrix()[0][1] = dC1 * -(8.0 * aZ + 2.0 * (1 - dNu)) * r1 * r2;
        statKappaRGlobalij.getMatrix()[1][0] = dC1 * -(8.0 * aZ + 2.0 * (1 - dNu)) * r2 * r1;
        statKappaRGlobalij.getMatrix()[1][1] = dC1
            * (-(8.0 * aZ + 2.0 * (1 - dNu)) * r2 * r2 + (8.0 * dBC + 1.0 - dNu));

        statKappaRGlobalij.getMatrix()[0][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
        statKappaRGlobalij.getMatrix()[1][2] = cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;

        statKappaRGlobalij.getMatrix()[2][0] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r1;
        statKappaRGlobalij.getMatrix()[2][1] = -cons1 * (2.0 * Math.log(z) - 1.0) * dR * r2;

        statKappaRGlobalij.getMatrix()[2][2] = (dC1 / (alamb * alamb)) * ((1 - dNu) * (Math.log(z) - 1.0) * z * z);

        return statKappaRGlobalij;

      case ReissnerMindlinPlate.KAPPA_R:

        return transformLocalSystem(getKernel(ReissnerMindlinPlate.KAPPA_R_GLOBAL, nodeP, nodeQ, vNormal, matValues),
            vNormal);

      case ReissnerMindlinPlate.U3:

        IMatrix statU3 = getKernel(ReissnerMindlinPlate.U_GLOBAL, nodeP, nodeQ, vNormal, matValues);
        IMatrix statBCC = new IMatrix(3, 3);

        double u31 = -cons6 / (dM * cons2 * dR);
        double u32 = 4.0 * aZ + 4.0 * z * k1z + cons2;
        double u33 = 16.0 * aZ + 4.0 * z * k1z + cons4;
        double u34 = 4.0 * aZ + cons2;

        statBCC.getMatrix()[0][2] = u31 * (u32 * r1 - u33 * (r1 * r1 * r1 + r1 * r2 * r2) + u34 * 3.0 * r1);
        statBCC.getMatrix()[1][2] = u31 * (u32 * r2 - u33 * (r2 * r1 * r1 + r2 * r2 * r2) + u34 * 3.0 * r2);
        statBCC.getMatrix()[2][2] = -cons1 * (2.0 * (2.0 * Math.log(z) - 1.0) + 2.0 * (r1 * r1 + r2 * r2));

        statBCC.getMatrix()[0][2] = statU3.getMatrix()[0][2] - con10 * statBCC.getMatrix()[0][2];
        statBCC.getMatrix()[1][2] = statU3.getMatrix()[1][2] - con10 * statBCC.getMatrix()[1][2];
        statBCC.getMatrix()[2][2] = statU3.getMatrix()[2][2] - con10 * statBCC.getMatrix()[2][2];

        return statBCC;

      case ReissnerMindlinPlate.P:

        IMatrix qU = getKernel(ReissnerMindlinPlate.U_GLOBAL, nodeP, nodeQ, vNormal, matValues);

        double p1 = Math.pow(dR, 2) / (128.0 * Math.PI * dM);
        double p2 = 4.0 * Math.log(z) - 5.0;
        double p3 = 8.0 * Math.log(z) - 6.0;
        double p4 = -dR / (128.0 * Math.PI * dM * cons2 * Math.pow(alamb, 2))
            * (64.0 * Math.log(z) - 32.0 - Math.pow(z, 2) * cons2 * p2);

        IMatrix statP = new IMatrix(3, 3);

        statP.getMatrix()[0][2] = p1 * ((p2 + p3 * r1 * r1) * n1 + (p3 * r1 * r2) * n2);
        statP.getMatrix()[1][2] = p1 * ((p3 * r2 * r1) * n1 + (p2 + p3 * r2 * r2) * n2);
        statP.getMatrix()[2][2] = p4 * (r1 * n1 + r2 * n2);

        statP.getMatrix()[0][2] = statP.getMatrix()[0][2]
            - con10 * (qU.getMatrix()[0][0] * n1 + qU.getMatrix()[0][1] * n2);
        statP.getMatrix()[1][2] = statP.getMatrix()[1][2]
            - con10 * (qU.getMatrix()[1][0] * n1 + qU.getMatrix()[1][1] * n2);
        statP.getMatrix()[2][2] = statP.getMatrix()[2][2]
            - con10 * (qU.getMatrix()[2][0] * n1 + qU.getMatrix()[2][1] * n2);

        return statP;

      case ReissnerMindlinPlate.KAPPA_PS:

        IMatrix statPS = new IMatrix(3, 3);

        IMatrix kappaS = getKernel(ReissnerMindlinPlate.KAPPA_S_GLOBAL, nodeP, nodeQ, vNormal, matValues);

        statPS.getMatrix()[0][0] = -con10 * kappaS.getMatrix()[0][0] * n1;
        statPS.getMatrix()[1][1] = -con10 * kappaS.getMatrix()[1][1] * n2;

        statPS = transformLocalSystem(statPS, vNormal);

        return statPS;

      case ReissnerMindlinPlate.KAPPA_PR:

        IMatrix statPR = new IMatrix(3, 3);
        IMatrix statPR1 = new IMatrix(3, 3);

        IMatrix kappaR = getKernel(ReissnerMindlinPlate.KAPPA_R_GLOBAL, nodeP, nodeQ, vNormal, matValues);
        IMatrix pR = getKernel(ReissnerMindlinPlate.P, nodeP, nodeQ, vNormal, matValues);

        double pr1 = Math.pow(dR, 2) / (128.0 * Math.PI * dM);
        double pr2 = 4.0 * Math.log(z) - 5.0;
        double pr3 = 8.0 * Math.log(z) - 6.0;

        statPR1.getMatrix()[0][0] = pr1 * (pr2 + pr3 * r1 * r1);
        statPR1.getMatrix()[1][1] = pr1 * (pr2 + pr3 * r1 * r2);

        statPR1.getMatrix()[0][0] = statPR1.getMatrix()[0][0] - con10 * kappaR.getMatrix()[0][0] * n1;
        statPR1.getMatrix()[1][1] = statPR1.getMatrix()[1][1] - con10 * kappaR.getMatrix()[1][1] * n2;

        statPR1 = transformLocalSystem(statPR1, vNormal);

        statPR.getMatrix()[0][0] = statPR1.getMatrix()[0][0];
        statPR.getMatrix()[0][1] = pR.getMatrix()[0][1];
        statPR.getMatrix()[0][2] = pR.getMatrix()[0][2];
        statPR.getMatrix()[1][0] = pR.getMatrix()[1][0];
        statPR.getMatrix()[1][1] = statPR1.getMatrix()[1][1];
        statPR.getMatrix()[1][2] = pR.getMatrix()[1][2];
        statPR.getMatrix()[2][0] = pR.getMatrix()[2][0];
        statPR.getMatrix()[2][1] = pR.getMatrix()[2][1];
        statPR.getMatrix()[2][2] = pR.getMatrix()[2][2];

        return statPR;

      case ReissnerMindlinPlate.D_GLOBAL:

        IMatrix statDijGlobal = new IMatrix(5, 3);

        double d1 = (4 * aZ + 2.0 * z * k1z + cons2);
        double d2 = 2.0 * (8.0 * aZ + 2.0 * z * k1z + cons2);
        double d3 = (4.0 * aZ + 1 + dNu);
        double d4 = (cons8 * Math.log(z) - 1.0);

        statDijGlobal.getMatrix()[0][0] = cons6 / dR * (d1 * (2.0 * r1) - d2 * Math.pow(r1, 3) + d3 * r1);
        statDijGlobal.getMatrix()[0][1] = cons6 / dR * ((-d2 * r1 * r1 * r2) + d3 * r2);
        statDijGlobal.getMatrix()[0][2] = -cons0 * (d4 + 2.0 * r1 * r1);
        statDijGlobal.getMatrix()[1][0] = (cons6 / dR) * (d1 * r2 - d2 * r1 * r2 * r1);
        statDijGlobal.getMatrix()[1][1] = (cons6 / dR) * (d1 * r1 - d2 * r1 * r2 * r2);
        statDijGlobal.getMatrix()[1][2] = -cons0 * (2.0 * r1 * r2);
        statDijGlobal.getMatrix()[2][0] = (cons6 / dR) * (-d2 * r2 * r2 * r1 + d3 * r1);
        statDijGlobal.getMatrix()[2][1] = (cons6 / dR) * (d1 * (2.0 * r2) - d2 * Math.pow(r2, 3) + d3 * r2);
        statDijGlobal.getMatrix()[2][2] = -cons0 * (d4 + 2.0 * r2 * r2);
        statDijGlobal.getMatrix()[3][0] = cons7 * (bZ - aZ * r1 * r1);
        statDijGlobal.getMatrix()[3][1] = cons7 * (-aZ * r2 * r1);
        statDijGlobal.getMatrix()[3][2] = cons9 / dR * r1;
        statDijGlobal.getMatrix()[4][0] = cons7 * (-aZ * r1 * r2);
        statDijGlobal.getMatrix()[4][1] = cons7 * (bZ - aZ * r2 * r2);
        statDijGlobal.getMatrix()[4][2] = cons9 / dR * r2;

        return statDijGlobal;

      case FundamentalSolution.D:

        return transformLocalSystemIP(getKernel(ReissnerMindlinPlate.D_GLOBAL, nodeP, nodeQ, vNormal, matValues),
            vNormal);

      case FundamentalSolution.S:

        double con13 = dM * cons2 * cons6;
        double con14 = 1.0 + 3.0 * dNu;
        double con15 = 2.0 * cons2;
        double con16 = con13 * Math.pow(alamb, 2);
        double con17 = 2.0 + 2.0 * dNu;

        double s1 = (4.0 * aZ + 2.0 * z * k1z + cons2);
        double s2 = (4.0 * aZ + con14);
        double s3 = (16.0 * aZ + 6.0 * z * k1z + z * z * k0z + con15);
        double s4 = (16.0 * aZ + 4.0 * z * k1z + con17);
        double s5 = (96.0 * aZ + 32.0 * z * k1z + 4.0 * z * z * k0z + 8.0 * cons2);
        double s6 = (8.0 * aZ + 2.0 * z * k1z);
        double s7 = (2.0 * aZ + z * k1z);

        IMatrix statS = new IMatrix(5, 3);

        statS.getMatrix()[0][0] = con13 / Math.pow(dR, 2)
            * (s1 * (n1 + n1) + s2 * n1 - s3 * ((n1 * r1 + n1 * r1) * r1 + (r1 + r1) * dRN)
                - s4 * (r1 * dRN + n1 * r1 * r1) + s5 * r1 * r1 * r1 * dRN);
        statS.getMatrix()[0][1] = con13 / Math.pow(dR, 2)
            * (s2 * n2 - s3 * ((n1 * r1 + n1 * r1) * r2) - s4 * (r2 * dRN + n2 * r1 * r1) + s5 * r1 * r1 * r2 * dRN);
        statS.getMatrix()[0][2] = con16 / dR
            * ((2.0 * aZ + z * k1z) * (r1 * n1 + r1 * n1) - s6 * r1 * r1 * dRN + 2.0 * aZ * dRN);
        statS.getMatrix()[1][0] = con13 / Math.pow(dR, 2)
            * (s1 * n2 - s3 * ((n1 * r2 + n2 * r1) * r1 + r2 * dRN) - s4 * (n1 * r1 * r2) + s5 * r1 * r2 * r1 * dRN);
        statS.getMatrix()[1][1] = con13 / Math.pow(dR, 2)
            * (s1 * n1 - s3 * ((n1 * r2 + n2 * r1) * r2 + r1 * dRN) - s4 * (n2 * r1 * r2) + s5 * r1 * r2 * r2 * dRN);
        statS.getMatrix()[1][2] = con16 / dR * ((2.0 * aZ + z * k1z) * (r2 * n1 + r1 * n2) - s6 * r1 * r2 * dRN);
        statS.getMatrix()[2][0] = con13 / Math.pow(dR, 2)
            * (s2 * n1 - s3 * ((n2 * r2 + n2 * r2) * r1) - s4 * (r1 * dRN + n1 * r2 * r2) + s5 * r2 * r2 * r1 * dRN);
        statS.getMatrix()[2][1] = con13 / Math.pow(dR, 2)
            * (s1 * (n2 + n2) + s2 * n2 - s3 * ((n2 * r2 + n2 * r2) * r2 + (r2 + r2) * dRN)
                - s4 * (r2 * dRN + n2 * r2 * r2) + s5 * r2 * r2 * r2 * dRN);
        statS.getMatrix()[2][2] = con16 / dR * (s7 * (r2 * n2 + r2 * n2) - s6 * r2 * r2 * dRN + 2.0 * aZ * dRN);
        statS.getMatrix()[3][0] = -con16 / dR * (s7 * (dRN + r1 * n1) + 2.0 * aZ * r1 * n1 - s6 * r1 * r1 * dRN);
        statS.getMatrix()[3][1] = -con16 / dR * (s7 * (r2 * n1) + 2.0 * aZ * r1 * n2 - s6 * r2 * r1 * dRN);
        statS.getMatrix()[3][2] = con16 / Math.pow(dR, 2) * ((z * z * bZ + 1.0) * n1 - (z * z * aZ + 2.0) * r1 * dRN);
        statS.getMatrix()[4][0] = -con16 / dR * (s7 * (r1 * n2) + 2.0 * aZ * r2 * n1 - s6 * r1 * r2 * dRN);
        statS.getMatrix()[4][1] = -con16 / dR * (s7 * (dRN + r2 * n2) + 2.0 * aZ * r2 * n2 - s6 * r2 * r2 * dRN);
        statS.getMatrix()[4][2] = con16 / Math.pow(dR, 2) * ((z * z * bZ + 1.0) * n2 - (z * z * aZ + 2.0) * r2 * dRN);

        return transformLocalSystemIP(statS, vNormal);

      case ReissnerMindlinPlate.D3:

        IMatrix statW = new IMatrix(5, 3);

        double con18 = 2.0 * (1.0 + dNu) / cons2 * Math.log(z) - 1;
        double con19 = 4 * dNu / (cons2 * alamb * alamb);

        statW.getMatrix()[0][2] = -cons0 * (2.0 * r1 * r1 - con19 / (dR * dR) * (2.0 * r1 * r1 - 1) + con18);
        statW.getMatrix()[1][2] = -cons0 * (2.0 * r1 * r2 - con19 / (dR * dR) * (2.0 * r1 * r2));
        statW.getMatrix()[2][2] = -cons0 * (2.0 * r2 * r2 - con19 / (dR * dR) * (2.0 * r2 * r2 - 1) + con18);
        statW.getMatrix()[3][2] = r1 / (2.0 * Math.PI * dR);
        statW.getMatrix()[4][2] = r2 / (2.0 * Math.PI * dR);
        return statW;

      case FundamentalSolution.F:

        IMatrix statF = new IMatrix(5, 3);

        double con20 = dNu / (cons2 * alamb * alamb);

        statF.getMatrix()[0][2] = con20;
        statF.getMatrix()[2][2] = con20;
        return statF;

      case FundamentalSolution.Q:

        IMatrix qD = getKernel(ReissnerMindlinPlate.D_GLOBAL, nodeP, nodeQ, vNormal, matValues);

        IMatrix statQ = new IMatrix(5, 3);

        double q1 = -dR / (64.0 * Math.PI);
        double q2 = 4.0 * Math.log(z) - 3.0;
        double q3 = 1 + 3.0 * dNu;
        double q4 = 4.0 * dRN;
        double q5 = 1.0 / (8.0 * Math.PI);
        double q6 = 2.0 * Math.log(z) - 1.0;

        statQ.getMatrix()[0][2] = q1 * (q2 * (cons2 * (r1 * n1 + r1 * n1) + q3 * dRN) + q4 * (cons2 * r1 * r1 + dNu));
        statQ.getMatrix()[1][2] = q1 * (q2 * (cons2 * (r2 * n1 + r1 * n2)) + q4 * (cons2 * r1 * r2));
        statQ.getMatrix()[2][2] = q1 * (q2 * (cons2 * (r2 * n2 + r2 * n2) + q3 * dRN) + q4 * (cons2 * r2 * r2 + dNu));
        statQ.getMatrix()[3][2] = q5 * (q6 * n1 + 2.0 * r1 * dRN);
        statQ.getMatrix()[4][2] = q5 * (q6 * n2 + 2.0 * r2 * dRN);

        statQ.getMatrix()[0][2] = statQ.getMatrix()[0][2]
            - con10 * (qD.getMatrix()[0][0] * n1 + qD.getMatrix()[0][1] * n2);
        statQ.getMatrix()[1][2] = statQ.getMatrix()[1][2]
            - con10 * (qD.getMatrix()[1][0] * n1 + qD.getMatrix()[1][1] * n2);
        statQ.getMatrix()[2][2] = statQ.getMatrix()[2][2]
            - con10 * (qD.getMatrix()[2][0] * n1 + qD.getMatrix()[2][1] * n2);
        statQ.getMatrix()[3][2] = statQ.getMatrix()[3][2]
            - con10 * (qD.getMatrix()[3][0] * n1 + qD.getMatrix()[3][1] * n2);
        statQ.getMatrix()[4][2] = statQ.getMatrix()[4][2]
            - con10 * (qD.getMatrix()[4][0] * n1 + qD.getMatrix()[4][1] * n2);

        return statQ;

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
      case ReissnerMindlinPlate.T_D:
        kernel.setSize(3, 3);
        break;
      case ReissnerMindlinPlate.U3:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.S:
        kernel.setSize(5, 3);
        break;
      case FundamentalSolution.D:
        kernel.setSize(5, 3);
        break;
      case ReissnerMindlinPlate.D3:
        kernel.setSize(5, 3);
        break;
      case FundamentalSolution.F:
        kernel.setSize(5, 3);
        break;
      case FundamentalSolution.P:
        kernel.setSize(3, 3);
        break;
      case FundamentalSolution.Q:
        kernel.setSize(5, 3);
        break;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    kernel.setZero();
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
      case ReissnerMindlinPlate.T_D:
        kernel = 2;
        break;
      case ReissnerMindlinPlate.U3:
        kernel = 1;
        break;
      case FundamentalSolution.S:
        kernel = 3;
        break; // A verificar singularidade.
      case FundamentalSolution.D:
        kernel = 2;
        break;
      case ReissnerMindlinPlate.D3:
        kernel = 0;
        break;
      case FundamentalSolution.F:
        kernel = 0;
        break;
      case FundamentalSolution.P:
        kernel = 1;
        break;
      case FundamentalSolution.Q:
        kernel = 0;
        break; // A verificar singularidade.
      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }
    return kernel;

  }

  @Override
  public IMatrix getKernelRegularPartFor1DWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues, double gXi) {

    double dTh = matValues.get("THICKNESS");
    double lambda = Math.sqrt(10) / dTh;

    switch (key) {

      case FundamentalSolution.U:

        IMatrix statUR = new IMatrix(3, 3);

        IMatrix kappaR = getKernel(ReissnerMindlinPlate.KAPPA_R, nodeP, nodeQ, vNormal, matValues);
        statUR.add(kappaR);

        IMatrix kappaS = getKernel(ReissnerMindlinPlate.KAPPA_S, nodeP, nodeQ, vNormal, matValues);
        kappaS.scale(Math.log(lambda * gXi));
        kappaS.scale(-1.0);
        statUR.add(kappaS);

        return statUR;

      case FundamentalSolution.P:

        IMatrix statPR = new IMatrix(3, 3);

        IMatrix kappaPR = getKernel(ReissnerMindlinPlate.KAPPA_PR, nodeP, nodeQ, vNormal, matValues);
        statPR.add(kappaPR);

        IMatrix kappaPS = getKernel(ReissnerMindlinPlate.KAPPA_PS, nodeP, nodeQ, vNormal, matValues);
        kappaPS.scale(Math.log(lambda * gXi));
        kappaPS.scale(-1.0);
        statPR.add(kappaPS);

        return statPR;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelSingularPartFor1DWeaklyIntegration(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal,
      HashMap<String, Double> matValues) {

    switch (key) {
      case FundamentalSolution.U:

        IMatrix statUS = new IMatrix(3, 3);

        IMatrix kappaS = getKernel(ReissnerMindlinPlate.KAPPA_S, nodeP, nodeQ, vNormal, matValues);
        statUS.add(kappaS);

        return statUS;

      case FundamentalSolution.P:

        IMatrix statPS = new IMatrix(3, 3);

        IMatrix kappaPS = getKernel(ReissnerMindlinPlate.KAPPA_PS, nodeP, nodeQ, vNormal, matValues);
        statPS.add(kappaPS);

        return statPS;

      default:
        throw new UnsupportedOperationException("Undefined fundamental solution kernel.");
    }

  }

  @Override
  public IMatrix getKernelPartFor1DStronglyIntegration(int key, HashMap<String, Double> matValues) {
    // TODO Auto-generated method stub
    throw new UnsupportedOperationException("TO DO.");
  }

  /**
   * Transforms the kernel considering the local system.
   * 
   * @param kernel The kernel.
   * @param vNormal The outward normal
   * @return
   */
  public IMatrix transformLocalSystem(IMatrix kernel, IVector vNormal) {

    double n1 = vNormal.getElement(0);
    double n2 = vNormal.getElement(1);

    if (n1 != 0.0 || n2 != 0.0) {

      IMatrix mT = new IMatrix(3, 3);
      mT.setElement(0, 0, n1);
      mT.setElement(0, 1, -n2);
      mT.setElement(1, 0, n2);
      mT.setElement(1, 1, n1);
      mT.setElement(2, 2, 1.0);

      return kernel.mul2(mT);

    }

    return kernel;

  }

  /**
   * Transforms the kernel considering the local system.
   * 
   * @param kernel The kernel.
   * @param vNormal The outward normal
   * @return
   */
  private IMatrix transformLocalSystemIP(IMatrix kernel, IVector vNormal) {

    double n1 = vNormal.getVector()[0];
    double n2 = vNormal.getVector()[1];

    double a1 = +kernel.getMatrix()[0][0] * n1 + kernel.getMatrix()[0][1] * n2;
    double a2 = -kernel.getMatrix()[0][0] * n2 + kernel.getMatrix()[0][1] * n1;

    double a3 = +kernel.getMatrix()[1][0] * n1 + kernel.getMatrix()[1][1] * n2;
    double a4 = -kernel.getMatrix()[1][0] * n2 + kernel.getMatrix()[1][1] * n1;

    double a5 = +kernel.getMatrix()[2][0] * n1 + kernel.getMatrix()[2][1] * n2;
    double a6 = -kernel.getMatrix()[2][0] * n2 + kernel.getMatrix()[2][1] * n1;

    double a7 = +kernel.getMatrix()[3][0] * n1 + kernel.getMatrix()[3][1] * n2;
    double a8 = -kernel.getMatrix()[3][0] * n2 + kernel.getMatrix()[3][1] * n1;

    double a9 = +kernel.getMatrix()[4][0] * n1 + kernel.getMatrix()[4][1] * n2;
    double a0 = -kernel.getMatrix()[4][0] * n2 + kernel.getMatrix()[4][1] * n1;

    kernel.getMatrix()[0][0] = a1;
    kernel.getMatrix()[0][1] = a2;
    kernel.getMatrix()[1][0] = a3;
    kernel.getMatrix()[1][1] = a4;
    kernel.getMatrix()[2][0] = a5;
    kernel.getMatrix()[2][1] = a6;
    kernel.getMatrix()[3][0] = a7;
    kernel.getMatrix()[3][1] = a8;
    kernel.getMatrix()[4][0] = a9;
    kernel.getMatrix()[4][1] = a0;

    return kernel;

  }
}