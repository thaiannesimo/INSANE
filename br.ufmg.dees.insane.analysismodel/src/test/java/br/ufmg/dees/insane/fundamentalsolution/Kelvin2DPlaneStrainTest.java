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

import java.text.DecimalFormat;
import java.util.HashMap;

import junit.framework.TestCase;

/**
 * A test of class Kelvin2D EPD.
 * @author Luiza Barroso, Carolina Resende, Rodrigo Peixoto.
 * @since May 2011.
 */
public class Kelvin2DPlaneStrainTest extends TestCase {

  private double diff = 1e-9;

  private static int iDoF = 2;
  private static int iDIV = 3;
  private static IVector vnormal = new IVector(iDoF);
  private static HashMap<String, Double> matValues = new HashMap<String, Double>();

  private static IVector arbitraryTraction = new IVector(iDoF);
  private static IVector arbitraryDisplacement = new IVector(iDoF);

  private static IVector residualStress = new IVector(iDIV);
  private static IVector residualStrain = new IVector(iDIV);

  private static IVector dispDueInitialStress = new IVector(iDoF);
  private static IVector dispDueInitialStrain = new IVector(iDoF);

  private static boolean print = false;

  static {

    vnormal.setElement(0, 0.2747);
    vnormal.setElement(1, 0.9615);

    matValues.put("ELASTICITY", 26710.3);
    matValues.put("POISSON", 0.245);

    arbitraryDisplacement.setElement(0, 31.9);
    arbitraryDisplacement.setElement(1, 19.1);

    arbitraryTraction.setElement(0, -4531.0);
    arbitraryTraction.setElement(1, 119.9);

    residualStress.setElement(0, 587.3);
    residualStress.setElement(1, -587.3);
    residualStress.setElement(2, 1283.8);

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double c1 = (1 + dNu) / dE;

    double s11 = residualStress.getElement(0);
    double s22 = residualStress.getElement(1);
    double s12 = residualStress.getElement(2);

    residualStrain.setElement(0, c1 * (s11 - dNu * (s11 + s22)));
    residualStrain.setElement(1, c1 * (s22 - dNu * (s11 + s22)));
    residualStrain.setElement(2, c1 * s12);

    if (print) {
      System.out.print("2DPlaneStrain-residualStress-residualStrain:");
    }
    checkPlaneStrainElasticStressStrainRelation(residualStress, residualStrain);

  }

  private FundamentalSolution fundSol = new Kelvin2DPlaneStrain();
  private IPoint3d p1 = new IPoint3d(2.5, -1.68);
  private IPoint3d p2 = new IPoint3d(-9.87, -1.54);

  // -------------------------------------------------------------------------------

  // Displacement BIE Fundamental Solutions.
  private IMatrix mUij = fundSol.getKernel(FundamentalSolution.U, p1, p2, vnormal, matValues);
  private IMatrix mTij = fundSol.getKernel(FundamentalSolution.T, p1, p2, vnormal, matValues);
  private IMatrix mEijk = fundSol.getKernel(FundamentalSolution.E, p1, p2, vnormal, matValues);
  private IMatrix mRijk = fundSol.getKernel(FundamentalSolution.R, p1, p2, vnormal, matValues);

  // Stress BIE Fundamental Solutions.
  private IMatrix mDkij = fundSol.getKernel(FundamentalSolution.D, p1, p2, vnormal, matValues);
  private IMatrix mSkij = fundSol.getKernel(FundamentalSolution.S, p1, p2, vnormal, matValues);
  private IMatrix mWijkl = fundSol.getKernel(FundamentalSolution.W, p1, p2, vnormal, matValues);
  private IMatrix mVijkl = fundSol.getKernel(FundamentalSolution.V, p1, p2, vnormal, matValues);
  private IMatrix mFijkl = fundSol.getSecondBieFreeTerm(FundamentalSolution.F, matValues);
  private IMatrix mHijkl = fundSol.getSecondBieFreeTerm(FundamentalSolution.H, matValues);

  // Strain BIE Fundamental Solutions.
  private IMatrix mDekij = fundSol.getKernel(FundamentalSolution.DE, p1, p2, vnormal, matValues);
  private IMatrix mSekij = fundSol.getKernel(FundamentalSolution.SE, p1, p2, vnormal, matValues);
  private IMatrix mWeijkl = fundSol.getKernel(FundamentalSolution.WE, p1, p2, vnormal, matValues);
  private IMatrix mFeijkl = fundSol.getSecondBieFreeTerm(FundamentalSolution.FE, matValues);
  private IMatrix mVeijkl = fundSol.getKernel(FundamentalSolution.VE, p1, p2, vnormal, matValues);
  private IMatrix mHeijkl = fundSol.getSecondBieFreeTerm(FundamentalSolution.HE, matValues);

  // -------------------------------------------------------------------------------

  private IVector stress = new IVector(iDIV);
  private IVector strain = new IVector(iDIV);

  private IVector strainDueInitialStress = new IVector(iDIV);
  private IVector strainDueInitialStrain = new IVector(iDIV);

  private IVector stressDueInitialStress = new IVector(iDIV);
  private IVector stressDueInitialStrain = new IVector(iDIV);

  /**
   * testGetUKernel.
   **/
  public void testGetUKernel() {

    IMatrix m = mUij;

    double u11 = -0.200498998768613e-004;
    double u12 = -0.000555950954946e-004;

    assertEquals("error", 1.0, u11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, u12 / m.getElement(0, 1), diff);

    double u21 = -0.000555950954946e-004;
    double u22 = -0.249614944627908e-004;

    assertEquals("error", 1.0, u21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, u22 / m.getElement(1, 1), diff);

  }

  /**
   * testGetTKernel.
   **/
  public void testGetTKernel() {

    IMatrix m = mTij;

    double t11 = 0.005640943206423;
    double t12 = -0.004242078360009;

    assertEquals("error", 1.0, t11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, t12 / m.getElement(0, 1), diff);

    double t21 = 0.004140339930303;
    double t22 = 0.001146860445378;

    assertEquals("error", 1.0, t21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, t22 / m.getElement(1, 1), diff);

  }

  /**
   * testGetEKernel.
   **/
  public void testGetEKernel() {

    IMatrix m = mEijk;

    double e11 = 0.802056088029510e-006;
    double e12 = -0.397006106569008e-006;
    double e13 = 2 * (-0.011279664439489e-006);

    assertEquals("error", 1.0, e11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, e12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, e13 / m.getElement(0, 2), diff);

    double e21 = -0.004493197649124e-006;
    double e22 = -0.000091038196023e-006;
    double e23 = 2 * (0.202626709122520e-006);

    assertEquals("error", 1.0, e21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, e22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, e23 / m.getElement(1, 2), diff);

  }

  /**
   * testGetRKernel.
   **/
  public void testGetRKernel() {

    IMatrix m = mRijk;

    double r11 = 0.017207356408108;
    double r12 = -0.008517391331960;
    double r13 = 2 * (-0.000241994555083);

    assertEquals("error", 1.0, r11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, r12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, r13 / m.getElement(0, 2), diff);

    double r21 = -0.000096397314994;
    double r22 = -0.000001953138576;
    double r23 = 2 * (0.004347164810181);

    assertEquals("error", 1.0, r21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, r22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, r23 / m.getElement(1, 2), diff);

  }

  /**
   * testGetDKernel.
   **/
  public void testGetDKernel() {

    IMatrix m = mDkij;

    double d11 = -0.021381947474101;
    double d12 = 0.000143644101513;

    assertEquals("error", 1.0, d11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, d12 / m.getElement(0, 1), diff);

    double d21 = 0.004342800265967;
    double d22 = 0.000049199925095;

    assertEquals("error", 1.0, d21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, d22 / m.getElement(1, 1), diff);

    double d31 = 0.000241994555083;
    double d32 = -0.004347164810181;

    assertEquals("error", 1.0, d31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, d32 / m.getElement(2, 1), diff);

  }

  /**
   * testGetSKernel.
   **/
  public void testGetSKernel() {

    IMatrix m = mSkij;

    double s11 = -11.206217931433667;
    double s12 = 14.468139175826153;

    assertEquals("error", 1.0, s11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, s12 / m.getElement(0, 1), diff);

    double s21 = 3.733436752853363;
    double s22 = 14.122605332096835;

    assertEquals("error", 1.0, s21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, s22 / m.getElement(1, 1), diff);

    double s31 = 14.468139175826151;
    double s32 = 3.733436752853363;

    assertEquals("error", 1.0, s31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, s32 / m.getElement(2, 1), diff);

  }

  /**
   * testGetWKernel.
   **/
  public void testGetWKernel() {

    IMatrix m = mWijkl;

    double w11 = -0.001727736988267;
    double w12 = 0.001025413693312;
    double w13 = 2 * (0.000046754988222);

    assertEquals("error", 1.0, w11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, w12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, w13 / m.getElement(0, 2), diff);

    double w21 = 0.000350632488355;
    double w22 = 0.000351690806601;
    double w23 = 2 * (-0.000015579672410);

    assertEquals("error", 1.0, w21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, w22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, w23 / m.getElement(1, 2), diff);

    double w31 = 0.000039117035848;
    double w32 = -0.000023217624784;
    double w33 = 2 * (0.000688023090833);

    assertEquals("error", 1.0, w31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, w32 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, w33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetVKernel.
   **/
  public void testGetVKernel() {

    IMatrix m = mVijkl;

    double v11 = -37.066966488128742;
    double v12 = 21.999283030097324;
    double v13 = 2 * (1.003084146109332);

    assertEquals("error", 1.0, v11 / m.getElement(0, 0), 1e-13);
    assertEquals("error", 1.0, v12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, v13 / m.getElement(0, 2), diff);

    double v21 = 7.522489119439689;
    double v22 = 7.545194338591723;
    double v23 = 2 * (-0.334247167847681);

    assertEquals("error", 1.0, v21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, v22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, v23 / m.getElement(1, 2), diff);

    double v31 = 0.839219086435228;
    double v32 = -0.498112227521786;
    double v33 = 2 * (14.760886074768504);

    assertEquals("error", 1.0, v31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, v32 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, v33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetDeKernel.
   **/
  public void testGetDeKernel() {

    IMatrix m = mDekij;

    double de11 = -0.802056088029510e-006;
    double de12 = 0.004493197649124e-006;

    assertEquals("error", 1.0, de11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, de12 / m.getElement(0, 1), diff);

    double de21 = 0.397006106569008e-006;
    double de22 = 0.000091038196023e-006;

    assertEquals("error", 1.0, de21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, de22 / m.getElement(1, 1), diff);

    double de31 = 0.011279664439489e-006;
    double de32 = -0.202626709122520e-006;

    assertEquals("error", 1.0, de31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, de32 / m.getElement(2, 1), diff);

  }

  /**
   * testGetSeKernel.
   **/
  public void testGetSeKernel() {

    IMatrix m = mSekij;

    double se11 = -0.436998320709182e-003;
    double se12 = 0.347878587300568e-003;

    assertEquals("error", 1.0, se11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, se12 / m.getElement(0, 1), diff);

    double se21 = 0.259357395323111e-003;
    double se22 = 0.331772829018444e-003;

    assertEquals("error", 1.0, se21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, se22 / m.getElement(1, 1), diff);

    double se31 = 0.674377797100877e-003;
    double se32 = 0.174020088029803e-003;

    assertEquals("error", 1.0, se31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, se32 / m.getElement(2, 1), diff);

  }

  /**
   * testGetWeKernel.
   **/
  public void testGetWeKernel() {

    IMatrix m = mWeijkl;

    double we11 = -0.648057584642299e-007;
    double we12 = 0.320696041634709e-007;
    double we13 = 2 * (0.018232932475789e-007);

    assertEquals("error", 1.0, we11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, we12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, we13 / m.getElement(0, 2), diff);

    double we21 = 0.320696041634709e-007;
    double we22 = 0.006665501372880e-007;
    double we23 = 2 * (-0.010822021039045e-007);

    assertEquals("error", 1.0, we21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, we22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, we23 / m.getElement(1, 2), diff);

    double we31 = 0.018232932475789e-007;
    double we32 = -0.010822021039045e-007;
    double we33 = 2 * (0.320696041634709e-007);

    assertEquals("error", 1.0, we31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, we32 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, we33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetVeKernel.
   **/
  public void testGetVeKernel() {

    IMatrix m = mVeijkl;

    double ve11 = -0.001390346385789;
    double ve12 = 0.000688023090833;
    double ve13 = 2 * (0.000039117035848);

    assertEquals("error", 1.0, ve11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, ve12 / m.getElement(0, 1), diff);
    assertEquals("error", 1.0, ve13 / m.getElement(0, 2), diff);

    double ve21 = 0.000688023090833;
    double ve22 = 0.000014300204122;
    double ve23 = 2 * (-0.000023217624784);

    assertEquals("error", 1.0, ve21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, ve22 / m.getElement(1, 1), diff);
    assertEquals("error", 1.0, ve23 / m.getElement(1, 2), diff);

    double ve31 = 0.000039117035848;
    double ve32 = -0.000023217624784;
    double ve33 = 2 * (0.000688023090833);

    assertEquals("error", 1.0, ve31 / m.getElement(2, 0), diff);
    assertEquals("error", 1.0, ve32 / m.getElement(2, 1), diff);
    assertEquals("error", 1.0, ve33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetFreeTermMatrixF.
   **/
  public void testGetFreeTermMatrixF() {

    IMatrix m = mFijkl;

    double f11 = -0.334437086092715;
    double f12 = -0.003311258278146;
    double f13 = 0.0;

    assertEquals("error", 1.0, f11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, f12 / m.getElement(0, 1), diff);
    assertEquals("error", f13, m.getElement(0, 2), 1e-12);

    double f21 = -0.003311258278146;
    double f22 = -0.334437086092715;
    double f23 = 0.0;

    assertEquals("error", 1.0, f21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, f22 / m.getElement(1, 1), diff);
    assertEquals("error", f23, m.getElement(1, 2), 1e-12);

    double f31 = 0.0;
    double f32 = 0.0;
    double f33 = 2 * (-0.165562913907285);

    assertEquals("error", f31, m.getElement(2, 0), 1e-12);
    assertEquals("error", f32, m.getElement(2, 1), 1e-12);
    assertEquals("error", 1.0, f33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetFreeTermMatrixFe.
   **/
  public void testGetFreeTermMatrixFe() {

    IMatrix m = mFeijkl;

    double fe11 = 0.234599580145596e-004;
    double fe12 = -0.077170914521578e-004;
    double fe13 = 0.0;

    assertEquals("error", 1.0, fe11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, fe12 / m.getElement(0, 1), diff);
    assertEquals("error", fe13, m.getElement(0, 2), 1e-12);

    double fe21 = -0.077170914521578e-004;
    double fe22 = 0.234599580145596e-004;
    double fe23 = 0.0;

    assertEquals("error", 1.0, fe21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, fe22 / m.getElement(1, 1), diff);
    assertEquals("error", fe23, m.getElement(1, 2), 1e-12);

    double fe31 = 0.0;
    double fe32 = 0.0;
    double fe33 = 2 * (0.155885247333587e-004);

    assertEquals("error", fe31, m.getElement(2, 0), 1e-12);
    assertEquals("error", fe32, m.getElement(2, 1), 1e-12);
    assertEquals("error", 1.0, fe33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetFreeTermMatrixH.
   **/
  public void testGetFreeTermMatrixH() {

    IMatrix m = mHijkl;

    double h11 = -7.175032048724699e+003;
    double h12 = -0.071039921274502e+003;
    double h13 = 0.0;

    assertEquals("error", 1.0, h11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, h12 / m.getElement(0, 1), diff);
    assertEquals("error", h13, m.getElement(0, 2), 1e-12);

    double h21 = -0.071039921274502e+003;
    double h22 = -7.175032048724699e+003;
    double h23 = 0.0;

    assertEquals("error", 1.0, h21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, h22 / m.getElement(1, 1), diff);
    assertEquals("error", h23, m.getElement(1, 2), 1e-12);

    double h31 = 0.0;
    double h32 = 0.0;
    double h33 = 2 * (-3.551996063725099e+003);

    assertEquals("error", h31, m.getElement(2, 0), 1e-12);
    assertEquals("error", h32, m.getElement(2, 1), 1e-12);
    assertEquals("error", 1.0, h33 / m.getElement(2, 2), diff);

  }

  /**
   * testGetFreeTermMatrixHe.
   **/
  public void testGetFreeTermMatrixHe() {

    IMatrix m = mHeijkl;

    double he11 = 0.503311258278146;
    double he12 = -0.165562913907285;
    double he13 = 0.0;

    assertEquals("error", 1.0, he11 / m.getElement(0, 0), diff);
    assertEquals("error", 1.0, he12 / m.getElement(0, 1), diff);
    assertEquals("error", he13, m.getElement(0, 2), 1e-12);

    double he21 = -0.165562913907285;
    double he22 = 0.503311258278146;
    double he23 = 0.0;

    assertEquals("error", 1.0, he21 / m.getElement(1, 0), diff);
    assertEquals("error", 1.0, he22 / m.getElement(1, 1), diff);
    assertEquals("error", he23, m.getElement(1, 2), 1e-12);

    double he31 = 0.0;
    double he32 = 0.0;
    double he33 = 2 * (0.334437086092715);

    assertEquals("error", he31, m.getElement(2, 0), 1e-12);
    assertEquals("error", he32, m.getElement(2, 1), 1e-12);
    assertEquals("error", 1.0, he33 / m.getElement(2, 2), diff);

  }

  /**
   * testDijkDeijk.
   **/
  public void testDijkDeijk() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDoF; j++) {
        stress.addElement(i, arbitraryTraction.getElement(j) * mDkij.getElement(i, j));
        strain.addElement(i, arbitraryTraction.getElement(j) * mDekij.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Dijk-Deijk:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testSijkSeijk.
   **/
  public void testSijkSeijk() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDoF; j++) {
        stress.addElement(i, arbitraryDisplacement.getElement(j) * mSkij.getElement(i, j));
        strain.addElement(i, arbitraryDisplacement.getElement(j) * mSekij.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Sijk-Seijk:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testWijklWeijkl.
   **/
  public void testWijklWeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
        strain.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Wijkl-Weijkl:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testVijklVeijkl.
   **/
  public void testVijklVeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stress.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));
        strain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Vijkl-Veijkl:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testFijklFeijkl.
   **/
  public void testFijklFeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
        strain.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));
      }
      stress.addElement(i, residualStress.getElement(i));
      // strain.addElement(i, -residualStrain.getElement(i));
    }
    if (print) {
      System.out.print("2D Plane Stress - Fijkl-Feijkl:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testHijklHeijkl.
   **/
  public void testHijklHeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stress.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));
        strain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));
      }
      // stress.addElement(i, residualStress.getElement(i));
      strain.addElement(i, -residualStrain.getElement(i));
    }
    if (print) {
      System.out.print("2D Plane Stress - Hijkl-Heijkl:");
    }
    checkPlaneStrainElasticStressStrainRelation(stress, strain);
  }

  /**
   * testWeijklVeijkl.
   **/
  public void testWeijklVeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        strainDueInitialStress.addElement(i, residualStress.getElement(j) * mWeijkl.getElement(i, j));
        strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVeijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Weijkl-Veijkl:");
    }
    assertVectors(strainDueInitialStress, strainDueInitialStrain);
  }

  /**
   * testWijklVijkl.
   **/
  public void testWijklVijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stressDueInitialStress.addElement(i, residualStress.getElement(j) * mWijkl.getElement(i, j));
        stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mVijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Wijkl-Vijkl:");
    }
    assertVectors(stressDueInitialStress, stressDueInitialStrain);
  }

  /**
   * testFeijklHeijkl.
   **/
  public void testFeijklHeijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        strainDueInitialStress.addElement(i, residualStress.getElement(j) * mFeijkl.getElement(i, j));
        strainDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHeijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Feijkl-Heijkl:");
    }
    assertVectors(strainDueInitialStress, strainDueInitialStrain);
  }

  /**
   * testFijklHijkl.
   **/
  public void testFijklHijkl() {
    for (int i = 0; i < iDIV; i++) {
      for (int j = 0; j < iDIV; j++) {
        stressDueInitialStress.addElement(i, residualStress.getElement(j) * mFijkl.getElement(i, j));
        stressDueInitialStrain.addElement(i, residualStrain.getElement(j) * mHijkl.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Fijkl-Hijkl:");
    }
    assertVectors(stressDueInitialStress, stressDueInitialStrain);
  }

  /**
   * testEijRijk.
   **/
  public void testEijRijk() {
    for (int i = 0; i < iDoF; i++) {
      for (int j = 0; j < iDIV; j++) {
        dispDueInitialStress.addElement(i, residualStress.getElement(j) * mEijk.getElement(i, j));
        dispDueInitialStrain.addElement(i, residualStrain.getElement(j) * mRijk.getElement(i, j));
      }
    }
    if (print) {
      System.out.print("2D Plane Stress - Eijk-Rijk:");
    }
    assertVectors(dispDueInitialStress, dispDueInitialStrain);
  }

  /**
   * assertVectors.
   * @param v1 The first vector
   * @param v2 The second vector
   */
  private void assertVectors(IVector v1, IVector v2) {

    assertEquals("error", v1.getSize(), v2.getSize());

    DecimalFormat exp = new DecimalFormat("0.0000000E00");

    if (print) {

      System.out.print("\n");

      for (int i = 0; i < v1.getSize(); i++) {
        System.out.print(exp.format(v1.getElement(i) / v2.getElement(i)) + " ");
      }
      System.out.print("\n\n");

    }

    for (int i = 0; i < v1.getSize(); i++) {
      assertEquals("error", 1, v1.getElement(i) / v2.getElement(i), 1e-10);
    }

  }

  /**
   * checkPlaneStrainElasticStressStrainRelation.
   * @param stress A vector containing the (3) stress components
   * @param strain A vector containing the (3) strain components
   */
  private static void checkPlaneStrainElasticStressStrainRelation(IVector stress, IVector strain) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");

    DecimalFormat exp = new DecimalFormat("0.0000000E00");

    if (print) {
      System.out.print("\n");
    }

    double s11 = stress.getElement(0);
    double s22 = stress.getElement(1);
    double s12 = stress.getElement(2);

    double d11 = strain.getElement(0);
    double d22 = strain.getElement(1);
    double d12 = strain.getElement(2);

    // boresi plane strain relations
    double c1 = (1 + dNu) / dE;

    if (print) {
      System.out.print(exp.format(d11 / (c1 * (s11 - dNu * (s11 + s22)))) + " ");
      System.out.print(exp.format(d22 / (c1 * (s22 - dNu * (s11 + s22)))) + " ");
      System.out.print(exp.format(d12 / (c1 * s12)) + " ");
      System.out.print("\n");
    }

    assertEquals("error", 1, d11 / (c1 * (s11 - dNu * (s11 + s22))), 1e-10);
    assertEquals("error", 1, d22 / (c1 * (s22 - dNu * (s11 + s22))), 1e-10);
    assertEquals("error", 1, d12 / (c1 * s12), 1e-10);

    // aliabadi plane strain relations
    double c2 = (1 - dNu * dNu) / dE;
    double c3 = dNu / (1 - dNu);

    if (print) {
      System.out.print(exp.format(d11 / (c2 * (s11 - c3 * s22))) + " ");
      System.out.print(exp.format(d22 / (c2 * (s22 - c3 * s11))) + " ");
      System.out.print(exp.format(d12 / (c1 * s12)) + " ");
      System.out.print("\n\n");
    }

    assertEquals("error", 1, d11 / (c2 * (s11 - c3 * s22)), 1e-10);
    assertEquals("error", 1, d22 / (c2 * (s22 - c3 * s11)), 1e-10);
    assertEquals("error", 1, d12 / (c1 * s12), 1e-10);

  }
  
}