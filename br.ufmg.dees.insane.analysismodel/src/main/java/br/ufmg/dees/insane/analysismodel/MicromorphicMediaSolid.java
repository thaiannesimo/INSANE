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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing an analysis model for a solid micromorphic continuum.
 * 
 * @author Leandro Lopes
 * @since 13/04/2019, last modified January, 2025
 */
public class MicromorphicMediaSolid extends MicromorphicMedia {

  private static final long serialVersionUID = 1L;

  protected static final double ZERO = 0.000000001;

  /**
   * Constructs an analysis model for a solid micromorphic continuum.
   */
  public MicromorphicMediaSolid() {
    super();
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return 1.0;
  }

  @Override
  public int getDominion() {
    return 3;
  }

  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a
   *          The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(3, 3);

    b.setElement(0, 0, (((a.getElement(1, 1)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 1)))));
    b.setElement(0, 1,
        (-1) * (((a.getElement(1, 0)) * (a.getElement(2, 2))) - ((a.getElement(1, 2)) * (a.getElement(2, 0)))));
    b.setElement(0, 2, (((a.getElement(1, 0)) * (a.getElement(2, 1))) - ((a.getElement(1, 1)) * (a.getElement(2, 0)))));
    b.setElement(1, 0,
        (-1) * (((a.getElement(0, 1)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 1)))));
    b.setElement(1, 1, (((a.getElement(0, 0)) * (a.getElement(2, 2))) - ((a.getElement(0, 2)) * (a.getElement(2, 0)))));
    b.setElement(1, 2,
        (-1) * (((a.getElement(0, 0)) * (a.getElement(2, 1))) - ((a.getElement(0, 1)) * (a.getElement(2, 0)))));
    b.setElement(2, 0, (((a.getElement(0, 1)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 1)))));
    b.setElement(2, 1,
        (-1) * (((a.getElement(0, 0)) * (a.getElement(1, 2))) - ((a.getElement(0, 2)) * (a.getElement(1, 0)))));
    b.setElement(2, 2, (((a.getElement(0, 0)) * (a.getElement(1, 1))) - ((a.getElement(0, 1)) * (a.getElement(1, 0)))));

    b.transpose();
    b.setScale((1.0 / (a.determinantLu())));

    return b;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    spv.addPointValue("Phixx");
    spv.addPointValue("Phiyy");
    spv.addPointValue("Phizz");
    spv.addPointValue("Phiyz");
    spv.addPointValue("Phizy");
    spv.addPointValue("Phizx");
    spv.addPointValue("Phixz");
    spv.addPointValue("Phixy");
    spv.addPointValue("Phiyx");
    return spv;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("Dz")) {
      return 2;
    } else if (s.trim().equals("Phixx")) {
      return 3;
    } else if (s.trim().equals("Phiyy")) {
      return 4;
    } else if (s.trim().equals("Phizz")) {
      return 5;
    } else if (s.trim().equals("Phiyz")) {
      return 6;
    } else if (s.trim().equals("Phizy")) {
      return 7;
    } else if (s.trim().equals("Phizx")) {
      return 8;
    } else if (s.trim().equals("Phixz")) {
      return 9;
    } else if (s.trim().equals("Phixy")) {
      return 10;
    } else if (s.trim().equals("Phiyx")) {
      return 11;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Dz") || s.trim().equals("Phixx")
        || s.trim().equals("Phiyy") || s.trim().equals("Phizz") || s.trim().equals("Phiyz") || s.trim().equals("Phizy")
        || s.trim().equals("Phizx") || s.trim().equals("Phixz") || s.trim().equals("Phixy")
        || s.trim().equals("Phiyx")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getNumberOfMacroDof(int n) {
    return 3 * n;
  }

  @Override
  public int getNumberOfMicroDof(int n) {
    return 9 * n;
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfRelativeDeformationComponents() {
    return 9;
  }

  @Override
  public int getNumberOfMicrodeformationComponents() {
    return 9;
  }

  @Override
  public int getNumberOfMicrodeformationGradientComponents() {
    return 27;
  }

  @Override
  public Tensor getRelativeDeformationTensor(IVector v) {
    Tensor epsilon = new Tensor(2, 3);
    epsilon.setValue(1, 1, v.getElement(0));
    epsilon.setValue(2, 2, v.getElement(1));
    epsilon.setValue(3, 3, v.getElement(2));
    epsilon.setValue(2, 3, v.getElement(3));
    epsilon.setValue(3, 2, v.getElement(4));
    epsilon.setValue(3, 1, v.getElement(5));
    epsilon.setValue(1, 3, v.getElement(6));
    epsilon.setValue(1, 2, v.getElement(7));
    epsilon.setValue(2, 1, v.getElement(8));
    return epsilon;
  }

  @Override
  public Tensor getMicrodeformationTensor(IVector v) {
    Tensor e = new Tensor(2, 3);
    e.setValue(1, 1, v.getElement(9));
    e.setValue(2, 2, v.getElement(10));
    e.setValue(3, 3, v.getElement(11));
    e.setValue(2, 3, v.getElement(12));
    e.setValue(3, 2, v.getElement(13));
    e.setValue(3, 1, v.getElement(14));
    e.setValue(1, 3, v.getElement(15));
    e.setValue(1, 2, v.getElement(16));
    e.setValue(2, 1, v.getElement(17));
    return e;
  }

  @Override
  public Tensor getMicrodeformationGradientTensor(IVector v) {
    Tensor gamma = new Tensor(3, 3);
    gamma.setValue(1, 1, 1, v.getElement(18));
    gamma.setValue(2, 2, 1, v.getElement(19));
    gamma.setValue(1, 2, 2, v.getElement(20));
    gamma.setValue(2, 1, 2, v.getElement(21));
    gamma.setValue(3, 3, 1, v.getElement(22));
    gamma.setValue(1, 3, 3, v.getElement(23));
    gamma.setValue(3, 1, 3, v.getElement(24));
    gamma.setValue(2, 2, 2, v.getElement(25));
    gamma.setValue(1, 1, 2, v.getElement(26));
    gamma.setValue(2, 1, 1, v.getElement(27));
    gamma.setValue(1, 2, 1, v.getElement(28));
    gamma.setValue(3, 3, 2, v.getElement(29));
    gamma.setValue(2, 3, 3, v.getElement(30));
    gamma.setValue(3, 2, 3, v.getElement(31));
    gamma.setValue(3, 3, 3, v.getElement(32));
    gamma.setValue(1, 1, 3, v.getElement(33));
    gamma.setValue(3, 1, 1, v.getElement(34));
    gamma.setValue(1, 3, 1, v.getElement(35));
    gamma.setValue(2, 2, 3, v.getElement(36));
    gamma.setValue(3, 2, 2, v.getElement(37));
    gamma.setValue(2, 3, 2, v.getElement(38));
    gamma.setValue(2, 3, 1, v.getElement(39));
    gamma.setValue(3, 2, 1, v.getElement(40));
    gamma.setValue(3, 1, 2, v.getElement(41));
    gamma.setValue(1, 3, 2, v.getElement(42));
    gamma.setValue(1, 2, 3, v.getElement(43));
    gamma.setValue(2, 1, 3, v.getElement(44));
    return gamma;
  }

  @Override
  public int getNumberOfStressComponents() {
    return 9;
  }

  @Override
  public int getNumberOfMicrostressAverageComponents() {
    return 9;
  }

  @Override
  public int getNumberOfStressMomentComponents() {
    return 27;
  }

  @Override
  public IVector getDualInternalVariablesVector(Tensor t, Tensor s, Tensor m) {
    IVector dualInternalVariables = new IVector(45);
    dualInternalVariables.setElement(0, t.getValue(1, 1));
    dualInternalVariables.setElement(1, t.getValue(2, 2));
    dualInternalVariables.setElement(2, t.getValue(3, 3));
    dualInternalVariables.setElement(3, t.getValue(2, 3));
    dualInternalVariables.setElement(4, t.getValue(3, 2));
    dualInternalVariables.setElement(5, t.getValue(3, 1));
    dualInternalVariables.setElement(6, t.getValue(1, 3));
    dualInternalVariables.setElement(7, t.getValue(1, 2));
    dualInternalVariables.setElement(8, t.getValue(2, 1));
    dualInternalVariables.setElement(9, s.getValue(1, 1));
    dualInternalVariables.setElement(10, s.getValue(2, 2));
    dualInternalVariables.setElement(11, s.getValue(3, 3));
    dualInternalVariables.setElement(12, s.getValue(2, 3));
    dualInternalVariables.setElement(13, s.getValue(3, 2));
    dualInternalVariables.setElement(14, s.getValue(3, 1));
    dualInternalVariables.setElement(15, s.getValue(1, 3));
    dualInternalVariables.setElement(16, s.getValue(1, 2));
    dualInternalVariables.setElement(17, s.getValue(2, 1));
    dualInternalVariables.setElement(18, m.getValue(1, 1, 1));
    dualInternalVariables.setElement(19, m.getValue(1, 2, 2));
    dualInternalVariables.setElement(20, m.getValue(2, 1, 2));
    dualInternalVariables.setElement(21, m.getValue(2, 2, 1));
    dualInternalVariables.setElement(22, m.getValue(1, 3, 3));
    dualInternalVariables.setElement(23, m.getValue(3, 1, 3));
    dualInternalVariables.setElement(24, m.getValue(3, 3, 1));
    dualInternalVariables.setElement(25, m.getValue(2, 2, 2));
    dualInternalVariables.setElement(26, m.getValue(2, 1, 1));
    dualInternalVariables.setElement(27, m.getValue(1, 2, 1));
    dualInternalVariables.setElement(28, m.getValue(1, 1, 2));
    dualInternalVariables.setElement(29, m.getValue(2, 3, 3));
    dualInternalVariables.setElement(30, m.getValue(3, 2, 3));
    dualInternalVariables.setElement(31, m.getValue(3, 3, 2));
    dualInternalVariables.setElement(32, m.getValue(3, 3, 3));
    dualInternalVariables.setElement(33, m.getValue(3, 1, 1));
    dualInternalVariables.setElement(34, m.getValue(1, 3, 1));
    dualInternalVariables.setElement(35, m.getValue(1, 1, 3));
    dualInternalVariables.setElement(36, m.getValue(3, 2, 2));
    dualInternalVariables.setElement(37, m.getValue(2, 3, 2));
    dualInternalVariables.setElement(38, m.getValue(2, 2, 3));
    dualInternalVariables.setElement(39, m.getValue(1, 2, 3));
    dualInternalVariables.setElement(40, m.getValue(1, 3, 2));
    dualInternalVariables.setElement(41, m.getValue(2, 3, 1));
    dualInternalVariables.setElement(42, m.getValue(2, 1, 3));
    dualInternalVariables.setElement(43, m.getValue(3, 1, 2));
    dualInternalVariables.setElement(44, m.getValue(3, 2, 1));
    return dualInternalVariables;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Epsilon_xx", "Epsilon_yy", "Epsilon_zz", "Epsilon_yz", "Epsilon_zy", "Epsilon_zx",
        "Epsilon_xz", "Epsilon_xy", "Epsilon_yx", "e_xx", "e_yy", "e_zz", "e_yz", "e_zy", "e_zx", "e_xz", "e_xy",
        "e_yx", "Gamma_xxx", "Gamma_yyx", "Gamma_xyy", "Gamma_yxy", "Gamma_zzx", "Gamma_xzz", "Gamma_zxz", "Gamma_yyy",
        "Gamma_xxy", "Gamma_yxx", "Gamma_xyx", "Gamma_zzy", "Gamma_yzz", "Gamma_zyz", "Gamma_zzz", "Gamma_xxz",
        "Gamma_zxx", "Gamma_xzx", "Gamma_yyz", "Gamma_zyy", "Gamma_yzy", "Gamma_yzx", "Gamma_zyx", "Gamma_zxy",
        "Gamma_xzy", "Gamma_xyz", "Gamma_yxz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "t_xx", "t_yy", "t_zz", "t_yz", "t_zy", "t_zx", "t_xz", "t_xy", "t_yx", "s_xx", "s_yy", "s_zz",
        "s_yz", "s_zy", "s_zx", "s_xz", "s_xy", "s_yx", "m_xxx", "m_xyy", "m_yxy", "m_yyx", "m_xzz", "m_zxz", "m_zzx",
        "m_yyy", "m_yxx", "m_xyx", "m_xxy", "m_yzz", "m_zyz", "m_zzy", "m_zzz", "m_zxx", "m_xzx", "m_xxz", "m_zyy",
        "m_yzy", "m_yyz", "m_xyz", "m_xzy", "m_yzx", "m_yxz", "m_zxy", "m_zyx" };
    return dLabels;
  }

  @Override // Considering the same discretization for macro and micromotion
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix stateVariablesOperator = new IMatrix(12, 12 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 12; j++) {
        stateVariablesOperator.setElement(j, (12 * i) + j, n.getElement(i));
      }
    }
    return stateVariablesOperator;
  }

  @Override
  public IMatrix getMacromotionStateVariablesOperator(IVector n) {
    IMatrix matrixN = new IMatrix(3, 3 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  @Override
  public IMatrix getMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = new IMatrix(9, 9 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 9; j++) {
        matrixNbar.setElement(j, (9 * i) + j, n.getElement(i));
      }
    }
    return matrixNbar;
  }

  /**
   * Gets the rearrangement matrix.
   * 
   * @return The rearrangement matrix.
   */
  public IMatrix getRearrangementMatrix() {
    IMatrix matrixM = new IMatrix(9, 9);
    matrixM.setElement(0, 0, 1.0);
    matrixM.setElement(1, 1, 1.0);
    matrixM.setElement(2, 2, 1.0);
    matrixM.setElement(3, 4, 1.0);
    matrixM.setElement(4, 3, 1.0);
    matrixM.setElement(5, 6, 1.0);
    matrixM.setElement(6, 5, 1.0);
    matrixM.setElement(7, 8, 1.0);
    matrixM.setElement(8, 7, 1.0);
    return matrixM;
  }

  @Override
  public IMatrix getTransposedMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  /**
   * Mounts the "transposed" micromotion's state variable operator matrix.
   * 
   * @param matrixNbar
   *          The micromotion's state variable operator matrix.
   * 
   * @return The "transposed" micromotion's state variable operator matrix.
   */
  public IMatrix getTransposedMicromotionStateVariablesOperator(IMatrix matrixNbar) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  @Override
  public IMatrix getSymmetricMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(matrixNbar);
    IMatrix matrixNsbar = matrixNbar.add2(matrixNtbar).scale2(0.5);
    return matrixNsbar;
  }

  @Override
  public IMatrix getMacromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(3, dL.getNumCol());
    IMatrix matrixLuN = new IMatrix(9, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      matrixLuN.setElement(0, ((3 * i) + 0), dG.getElement(0, i));
      matrixLuN.setElement(1, ((3 * i) + 1), dG.getElement(1, i));
      matrixLuN.setElement(2, ((3 * i) + 2), dG.getElement(2, i));
      matrixLuN.setElement(3, ((3 * i) + 1), dG.getElement(2, i));
      matrixLuN.setElement(4, ((3 * i) + 2), dG.getElement(1, i));
      matrixLuN.setElement(5, ((3 * i) + 2), dG.getElement(0, i));
      matrixLuN.setElement(6, ((3 * i) + 0), dG.getElement(2, i));
      matrixLuN.setElement(7, ((3 * i) + 0), dG.getElement(1, i));
      matrixLuN.setElement(8, ((3 * i) + 1), dG.getElement(0, i));
    }
    IMatrix matrixBu = this.getRearrangementMatrix().mul2(matrixLuN);
    return matrixBu;
  }

  @Override
  public IMatrix getMicromotionInternalVariablesOperator(IMatrix dL, IMatrix cN) {
    int nNos = dL.getNumCol();
    IMatrix dG = new IMatrix(3, dL.getNumCol());
    IMatrix matrixBphi = new IMatrix(27, (9 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      matrixBphi.setElement(0, ((9 * i) + 0), dG.getElement(0, i));
      matrixBphi.setElement(1, ((9 * i) + 1), dG.getElement(0, i));
      matrixBphi.setElement(2, ((9 * i) + 7), dG.getElement(1, i));
      matrixBphi.setElement(3, ((9 * i) + 8), dG.getElement(1, i));
      matrixBphi.setElement(4, ((9 * i) + 2), dG.getElement(0, i));
      matrixBphi.setElement(5, ((9 * i) + 6), dG.getElement(2, i));
      matrixBphi.setElement(6, ((9 * i) + 5), dG.getElement(2, i));
      matrixBphi.setElement(7, ((9 * i) + 1), dG.getElement(1, i));
      matrixBphi.setElement(8, ((9 * i) + 0), dG.getElement(1, i));
      matrixBphi.setElement(9, ((9 * i) + 8), dG.getElement(0, i));
      matrixBphi.setElement(10, ((9 * i) + 7), dG.getElement(0, i));
      matrixBphi.setElement(11, ((9 * i) + 2), dG.getElement(1, i));
      matrixBphi.setElement(12, ((9 * i) + 3), dG.getElement(2, i));
      matrixBphi.setElement(13, ((9 * i) + 4), dG.getElement(2, i));
      matrixBphi.setElement(14, ((9 * i) + 2), dG.getElement(2, i));
      matrixBphi.setElement(15, ((9 * i) + 0), dG.getElement(2, i));
      matrixBphi.setElement(16, ((9 * i) + 5), dG.getElement(0, i));
      matrixBphi.setElement(17, ((9 * i) + 6), dG.getElement(0, i));
      matrixBphi.setElement(18, ((9 * i) + 1), dG.getElement(2, i));
      matrixBphi.setElement(19, ((9 * i) + 4), dG.getElement(1, i));
      matrixBphi.setElement(20, ((9 * i) + 3), dG.getElement(1, i));
      matrixBphi.setElement(21, ((9 * i) + 3), dG.getElement(0, i));
      matrixBphi.setElement(22, ((9 * i) + 4), dG.getElement(0, i));
      matrixBphi.setElement(23, ((9 * i) + 5), dG.getElement(1, i));
      matrixBphi.setElement(24, ((9 * i) + 6), dG.getElement(1, i));
      matrixBphi.setElement(25, ((9 * i) + 7), dG.getElement(2, i));
      matrixBphi.setElement(26, ((9 * i) + 8), dG.getElement(2, i));
    }
    return matrixBphi;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    double lambda = e.getElement(0, 0);
    double mu = e.getElement(0, 1);
    double kappa = e.getElement(0, 2);
    double nu = e.getElement(0, 3);
    double sigma = e.getElement(0, 4);
    double tau = e.getElement(0, 5);
    double eta = e.getElement(0, 6);
    double tau1 = e.getElement(0, 7);
    double tau2 = e.getElement(0, 8);
    double tau3 = e.getElement(0, 9);
    double tau4 = e.getElement(0, 10);
    double tau5 = e.getElement(0, 11);
    double tau6 = e.getElement(0, 12);
    double tau7 = e.getElement(0, 13);
    double tau8 = e.getElement(0, 14);
    double tau9 = e.getElement(0, 15);
    double tau10 = e.getElement(0, 16);
    double tau11 = e.getElement(0, 17);

    IMatrix constitutiveModule = new IMatrix(45, 45);
    constitutiveModule.set(super.getAklmnMatrixFormat(lambda, mu, kappa), 0, 0);
    constitutiveModule.set(super.getEklmnMatrixFormat(lambda, mu, nu, sigma), 0, 9);
    constitutiveModule.set(super.getEklmnMatrixFormat(lambda, mu, nu, sigma).transpose3(), 9, 0);
    constitutiveModule.set(super.getBklmnMatrixFormat(lambda, mu, nu, sigma, tau, eta), 9, 9);
    constitutiveModule
        .set(super.getCklmnpqMatrixFormat(tau1, tau2, tau3, tau4, tau5, tau6, tau7, tau8, tau9, tau10, tau11), 18, 18);

    return constitutiveModule;
  }

  //////////////////////////////////////////////////////////////////////////////////////
  /*
   * Methods that guarantee the communication with the constitutive models
   * framework
   */
  //////////////////////////////////////////////////////////////////////////////////////

  // Constitutive Operators

  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {

    /*
     * Returns the fourth-order generalized constitutive tensor with dimension 9
     * for the micromorphic continuum with the constitutive grouped matrix with
     * size 45x45 containing the constitutive matrixes A, E, B e C as input.
     */

    Tensor s = new Tensor(4, 9);

    IMatrix matrixA = e.getMatrix(0, 0, 9, 9);
    IMatrix matrixE = e.getMatrix(0, 9, 9, 18);
    IMatrix matrixB = e.getMatrix(9, 9, 18, 18);
    IMatrix matrixC = e.getMatrix(18, 18, 45, 45);

    // Definition of the first subtensor
    int row = 0;
    int column = 0;

    for (int b = 1; b <= 3; b++) {

      for (int v = 1; v <= 3; v++) {

        for (int i = 1; i <= 6; i++) {

          for (int j = 1; j <= 6; j++) {

            // set row for the constitutive matrixes A and E
            if (b == 1 && v == 1) {

              row = 0;

            } else if (b == 2 && v == 2) {

              row = 1;

            } else if (b == 3 && v == 3) {

              row = 2;

            } else if (b == 2 && v == 3) {

              row = 3;

            } else if (b == 3 && v == 2) {

              row = 4;

            } else if (b == 3 && v == 1) {

              row = 5;

            } else if (b == 1 && v == 3) {

              row = 6;

            } else if (b == 1 && v == 2) {

              row = 7;

            } else if (b == 2 && v == 1) {

              row = 8;

            }

            // set column for the constitutive matrixes A and E
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 3 && j == 3 || i == 6 && j == 6) {

              column = 2;

            } else if (i == 2 && j == 3 || i == 5 && j == 6) {

              column = 3;

            } else if (i == 3 && j == 2 || i == 6 && j == 5) {

              column = 4;

            } else if (i == 3 && j == 1 || i == 6 && j == 4) {

              column = 5;

            } else if (i == 1 && j == 3 || i == 4 && j == 6) {

              column = 6;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 7;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 8;

            }

            // set value
            if (i <= 3 && j <= 3) {
              s.setValue(b, v, i, j, matrixA.getElement(row, column));
            } else if (i >= 4 && i <= 6 && j >= 4 && j <= 6) {
              s.setValue(b, v, i, j, matrixE.getElement(row, column));
            }
            
          }
        }
      }
    }

    // Definition of the second subtensor
    int rowE = 0;
    int columnE = 0;
    int rowB = 0;
    int columnB = 0;

    for (int b = 4; b <= 6; b++) {

      for (int v = 4; v <= 6; v++) {

        for (int i = 1; i <= 6; i++) {

          for (int j = 1; j <= 6; j++) {
            
            // set row for the constitutive matrix B and column for E
            if (b == 4 && v == 4) {

              columnE = 0;
              rowB = 0;

            } else if (b == 5 && v == 5) {
              
              columnE = 1;
              rowB = 1;
              
            } else if (b == 6 && v == 6) {
              
              columnE = 2;
              rowB = 2;
              
            } else if (b == 5 && v == 6) {
              
              columnE = 3;
              rowB = 3;
              
            } else if (b == 6 && v == 5) {
              
              columnE = 4;
              rowB = 4;
              
            } else if (b == 6 && v == 4) {
              
              columnE = 5;
              rowB = 5;
              
            } else if (b == 4 && v == 6) {
              
              columnE = 6;
              rowB = 6;
              
            } else if (b == 4 && v == 5) {
              
              columnE = 7;
              rowB = 7;
              
            } else if (b == 5 && v == 4) {
              
              columnE = 8;
              rowB = 8;
              
            }
            
            // set row for the constitutive matrix E and column for B
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              rowE = 0;
              columnB = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {
              
              rowE = 1;
              columnB = 1;
              
            } else if (i == 3 && j == 3 || i == 6 && j == 6) {
              
              rowE = 2;
              columnB = 2;
              
            } else if (i == 2 && j == 3 || i == 5 && j == 6) {
              
              rowE = 3;
              columnB = 3;
              
            } else if (i == 3 && j == 2 || i == 6 && j == 5) {
              
              rowE = 4;
              columnB = 4;
              
            } else if (i == 3 && j == 1 || i == 6 && j == 4) {
              
              rowE = 5;
              columnB = 5;
              
            } else if (i == 1 && j == 3 || i == 4 && j == 6) {
              
              rowE = 6;
              columnB = 6;
              
            } else if (i == 1 && j == 2 || i == 4 && j == 5) {
              
              rowE = 7;
              columnB = 7;
              
            } else if (i == 2 && j == 1 || i == 5 && j == 4) {
              
              rowE = 8;
              columnB = 8;
              
            }
            
            // set value
            if (i <= 3 && j <= 3) {
              s.setValue(b, v, i, j, matrixE.getElement(rowE, columnE));
            } else if (i >= 4 && i <= 6 && j >= 4 && j <= 6) {
              s.setValue(b, v, i, j, matrixB.getElement(rowB, columnB));
            }
            
          }
        }
      }
    }
  
    // Definition of the third subtensor

    row = 0;
    column = 0;
    
    for (int b = 7; b <= 9; b++) {

      for (int v = 1; v <= 9; v++) {

        for (int i = 7; i <= 9; i++) {

          for (int j = 1; j <= 9; j++) {

            // set row for the constitutive matrix C
            if (b == 7 && v == 1) {
              
              row = 0; //C111
              
            } else if (b == 8 && v == 2) {
              
              row = 1; //C221
              
            } else if (b == 7 && v == 5) {
              
              row = 2; //C122
              
            } else if (b == 8 && v == 4) {
              
              row = 3; //C212
              
            } else if (b == 9 && v == 3) {
              
              row = 4; //C331
              
            } else if (b == 7 && v == 9) {
              
              row = 5; //C133
              
            } else if (b == 9 && v == 7) {
              
              row = 6; //C313
              
            } else if (b == 8 && v == 5) {
              
              row = 7; //C222
              
            } else if (b == 7 && v == 4) {
              
              row = 8; //C112
              
            } else if (b == 8 && v == 1) {
              
              row = 9; //C211
              
            } else if (b == 7 && v == 2) {
              
              row = 10; //C121
              
            } else if (b == 9 && v == 6) {
              
              row = 11; //C332
              
            } else if (b == 8 && v == 9) {
              
              row = 12; //C233
              
            } else if (b == 9 && v == 8) {
              
              row = 13; //C323
              
            } else if (b == 9 && v == 9) {
              
              row = 14; //C333
              
            } else if (b == 7 && v == 7) {
              
              row = 15; //C113
              
            } else if (b == 9 && v == 1) {
              
              row = 16; //C311
              
            } else if (b == 7 && v == 3) {
              
              row = 17; //C131
              
            } else if (b == 8 && v == 8) {
              
              row = 18; //C223
              
            } else if (b == 9 && v == 5) {
              
              row = 19; //C322
              
            } else if (b == 8 && v == 6) {
              
              row = 20; //C232
              
            } else if (b == 8 && v == 3) {
              
              row = 21; //C231
              
            } else if (b == 9 && v == 2) {
              
              row = 22; //C321
              
            } else if (b == 9 && v == 4) {
              
              row = 23; //C312
              
            } else if (b == 7 && v == 6) {
              
              row = 24; //C132
              
            } else if (b == 7 && v == 8) {
              
              row = 25; //C123
              
            } else if (b == 8 && v == 7) {
              
              row = 26; //C213
              
            }
            
            // set column for the constitutive matrix C
            if (i == 7 && j == 1) {

              column = 0;

            } else if (i == 8 && j == 4) {

              column = 1;

            } else if (i == 8 && j == 2) {

              column = 2;

            } else if (i == 7 && j == 5) {

              column = 3;

            } else if (i == 9 && j == 7) {

              column = 4;

            } else if (i == 9 && j == 3) {

              column = 5;

            } else if (i == 7 && j == 9) {

              column = 6;

            } else if (i == 8 && j == 5) {

              column = 7;

            } else if (i == 7 && j == 2) {

              column = 8;

            } else if (i == 7 && j == 4) {

              column = 9;

            } else if (i == 8 && j == 1) {

              column = 10;

            } else if (i == 9 && j == 8) {

              column = 11;

            } else if (i == 9 && j == 6) {

              column = 12;

            } else if (i == 8 && j == 9) {

              column = 13;

            } else if (i == 9 && j == 9) {

              column = 14;

            } else if (i == 7 && j == 3) {

              column = 15;

            } else if (i == 7 && j == 7) {

              column = 16;

            } else if (i == 9 && j == 1) {

              column = 17;

            } else if (i == 8 && j == 6) {

              column = 18;

            } else if (i == 8 && j == 8) {

              column = 19;

            } else if (i == 9 && j == 5) {

              column = 20;

            } else if (i == 9 && j == 4) {

              column = 21;

            } else if (i == 8 && j == 7) {

              column = 22;

            } else if (i == 7 && j == 8) {

              column = 23;

            } else if (i == 9 && j == 2) {

              column = 24;

            } else if (i == 8 && j == 3) {

              column = 25;

            } else if (i == 7 && j == 6) {

              column = 26;

            }
            
            // set value
            s.setValue(b, v, i, j, matrixC.getElement(row, column));

          }
        }
      }
    }

    return s;

  }
  
  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    
    IMatrix s = new IMatrix(45, 45);

    /*
     * Reduces a fourth-order generalized tensor with dimension equal to 9 to a 45 x 45 matrix
     * containing the constitutive matrixes A, E, B e C.
     */

    // definition of the matrixes A and E
    IMatrix matrixA = new IMatrix(9,9);
    IMatrix matrixE = new IMatrix(9,9);
    
    int row = 0;
    int column = 0;

    for (int b = 1; b <= 3; b++) {

      for (int v = 1; v <= 3; v++) {

        for (int i = 1; i <= 6; i++) {

          for (int j = 1; j <= 6; j++) {

            // set row for the constitutive matrixes A and E
            if (b == 1 && v == 1) {

              row = 0;

            } else if (b == 2 && v == 2) {

              row = 1;

            } else if (b == 3 && v == 3) {

              row = 2;

            } else if (b == 2 && v == 3) {

              row = 3;

            } else if (b == 3 && v == 2) {

              row = 4;

            } else if (b == 3 && v == 1) {

              row = 5;

            } else if (b == 1 && v == 3) {

              row = 6;

            } else if (b == 1 && v == 2) {

              row = 7;

            } else if (b == 2 && v == 1) {

              row = 8;

            }

            // set column for the constitutive matrixes A and E
            if (i == 1 && j == 1 || i == 4 && j == 4) {

              column = 0;

            } else if (i == 2 && j == 2 || i == 5 && j == 5) {

              column = 1;

            } else if (i == 3 && j == 3 || i == 6 && j == 6) {

              column = 2;

            } else if (i == 2 && j == 3 || i == 5 && j == 6) {

              column = 3;

            } else if (i == 3 && j == 2 || i == 6 && j == 5) {

              column = 4;

            } else if (i == 3 && j == 1 || i == 6 && j == 4) {

              column = 5;

            } else if (i == 1 && j == 3 || i == 4 && j == 6) {

              column = 6;

            } else if (i == 1 && j == 2 || i == 4 && j == 5) {

              column = 7;

            } else if (i == 2 && j == 1 || i == 5 && j == 4) {

              column = 8;

            }

            // set value
            if (i <= 3 && j <= 3) {
              matrixA.setElement(row, column, tensor.getValue(b, v, i, j));
            } else if (i >= 4 && i <= 6 && j >= 4 && j <= 6) {
              matrixE.setElement(row, column, tensor.getValue(b, v, i, j));
            }
            
          }
        }
      }
    }

    // definition of the matrix B
    IMatrix matrixB = new IMatrix(9,9);

    row = 0;
    column = 0;

    for (int b = 4; b <= 6; b++) {

      for (int v = 4; v <= 6; v++) {

        for (int i = 4; i <= 6; i++) {

          for (int j = 4; j <= 6; j++) {
            
            // set row for the constitutive matrix B
            if (b == 4 && v == 4) {

              row = 0;

            } else if (b == 5 && v == 5) {
              
              row = 1;
              
            } else if (b == 6 && v == 6) {
              
              row = 2;
              
            } else if (b == 5 && v == 6) {
              
              row = 3;
              
            } else if (b == 6 && v == 5) {
              
              row = 4;
              
            } else if (b == 6 && v == 4) {
              
              row = 5;
              
            } else if (b == 4 && v == 6) {
              
              row = 6;
              
            } else if (b == 4 && v == 5) {
              
              row = 7;
              
            } else if (b == 5 && v == 4) {
              
              row = 8;
              
            }
            
            // set column for the constitutive matrix B
            if (i == 4 && j == 4) {

              column = 0;

            } else if (i == 5 && j == 5) {
              
              column = 1;
              
            } else if (i == 6 && j == 6) {

              column = 2;
              
            } else if (i == 5 && j == 6) {
              
              column = 3;
              
            } else if (i == 6 && j == 5) {
              
              column = 4;
              
            } else if (i == 6 && j == 4) {
              
              column = 5;
              
            } else if (i == 4 && j == 6) {
              
              column = 6;
              
            } else if (i == 4 && j == 5) {
              
              column = 7;
              
            } else if (i == 5 && j == 4) {
              
              column = 8;
              
            }
            
            // set value
            matrixB.setElement(row, column, tensor.getValue(b, v, i, j));
            
          }
        }
      }
    }
  
    // Definition of the matrix C
    
    IMatrix matrixC = new IMatrix(27,27);

    row = 0;
    column = 0;
    
    for (int b = 7; b <= 9; b++) {

      for (int v = 1; v <= 9; v++) {

        for (int i = 7; i <= 9; i++) {

          for (int j = 1; j <= 9; j++) {

            // set row for the constitutive matrix C
            if (b == 7 && v == 1) {
              
              row = 0; //C111
              
            } else if (b == 8 && v == 2) {
              
              row = 1; //C221
              
            } else if (b == 7 && v == 5) {
              
              row = 2; //C122
              
            } else if (b == 8 && v == 4) {
              
              row = 3; //C212
              
            } else if (b == 9 && v == 3) {
              
              row = 4; //C331
              
            } else if (b == 7 && v == 9) {
              
              row = 5; //C133
              
            } else if (b == 9 && v == 7) {
              
              row = 6; //C313
              
            } else if (b == 8 && v == 5) {
              
              row = 7; //C222
              
            } else if (b == 7 && v == 4) {
              
              row = 8; //C112
              
            } else if (b == 8 && v == 1) {
              
              row = 9; //C211
              
            } else if (b == 7 && v == 2) {
              
              row = 10; //C121
              
            } else if (b == 9 && v == 6) {
              
              row = 11; //C332
              
            } else if (b == 8 && v == 9) {
              
              row = 12; //C233
              
            } else if (b == 9 && v == 8) {
              
              row = 13; //C323
              
            } else if (b == 9 && v == 9) {
              
              row = 14; //C333
              
            } else if (b == 7 && v == 7) {
              
              row = 15; //C113
              
            } else if (b == 9 && v == 1) {
              
              row = 16; //C311
              
            } else if (b == 7 && v == 3) {
              
              row = 17; //C131
              
            } else if (b == 8 && v == 8) {
              
              row = 18; //C223
              
            } else if (b == 9 && v == 5) {
              
              row = 19; //C322
              
            } else if (b == 8 && v == 6) {
              
              row = 20; //C232
              
            } else if (b == 8 && v == 3) {
              
              row = 21; //C231
              
            } else if (b == 9 && v == 2) {
              
              row = 22; //C321
              
            } else if (b == 9 && v == 4) {
              
              row = 23; //C312
              
            } else if (b == 7 && v == 6) {
              
              row = 24; //C132
              
            } else if (b == 7 && v == 8) {
              
              row = 25; //C123
              
            } else if (b == 8 && v == 7) {
              
              row = 26; //C213
              
            }
            
            // set column for the constitutive matrix C
            if (i == 7 && j == 1) {

              column = 0;

            } else if (i == 8 && j == 4) {

              column = 1;

            } else if (i == 8 && j == 2) {

              column = 2;

            } else if (i == 7 && j == 5) {

              column = 3;

            } else if (i == 9 && j == 7) {

              column = 4;

            } else if (i == 9 && j == 3) {

              column = 5;

            } else if (i == 7 && j == 9) {

              column = 6;

            } else if (i == 8 && j == 5) {

              column = 7;

            } else if (i == 7 && j == 2) {

              column = 8;

            } else if (i == 7 && j == 4) {

              column = 9;

            } else if (i == 8 && j == 1) {

              column = 10;

            } else if (i == 9 && j == 8) {

              column = 11;

            } else if (i == 9 && j == 6) {

              column = 12;

            } else if (i == 8 && j == 9) {

              column = 13;

            } else if (i == 9 && j == 9) {

              column = 14;

            } else if (i == 7 && j == 3) {

              column = 15;

            } else if (i == 7 && j == 7) {

              column = 16;

            } else if (i == 9 && j == 1) {

              column = 17;

            } else if (i == 8 && j == 6) {

              column = 18;

            } else if (i == 8 && j == 8) {

              column = 19;

            } else if (i == 9 && j == 5) {

              column = 20;

            } else if (i == 9 && j == 4) {

              column = 21;

            } else if (i == 8 && j == 7) {

              column = 22;

            } else if (i == 7 && j == 8) {

              column = 23;

            } else if (i == 9 && j == 2) {

              column = 24;

            } else if (i == 8 && j == 3) {

              column = 25;

            } else if (i == 7 && j == 6) {

              column = 26;

            }
            
            // set value
            matrixC.setElement(row, column, tensor.getValue(b, v, i, j));

          }
        }
      }
    }
    
    // set the constitutive matrixes on the 45x45 matrix
    
    s.set(matrixA, 0, 0);
   
    s.set(matrixE, 0, 9);
    
    IMatrix matrixEt = matrixE.transpose3();
    s.set(matrixEt, 9, 0);
    
    s.set(matrixB, 9, 9);
    
    s.set(matrixC, 18, 18);
        
    return s;
  }
  
  // Tensors and Vectors of Internal Variables

  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {

    /*
     * Returns the 9 x 9 matrix taking the values from the strain vector 
     */

    IMatrix tensor = new IMatrix(9, 9);
    
    tensor.setElement(0, 0, a.getElement(0)); //Epsilon_xx
    tensor.setElement(1, 1, a.getElement(1)); //Epsilon_yy
    tensor.setElement(2, 2, a.getElement(2)); //Epsilon_zz
    tensor.setElement(1, 2, a.getElement(3)); //Epsilon_yz
    tensor.setElement(2, 1, a.getElement(4)); //Epsilon_zy
    tensor.setElement(2, 0, a.getElement(5)); //Epsilon_zx
    tensor.setElement(0, 2, a.getElement(6)); //Epsilon_xz
    tensor.setElement(0, 1, a.getElement(7)); //Epsilon_xy
    tensor.setElement(1, 0, a.getElement(8)); //Epsilon_yx
    tensor.setElement(3, 3, a.getElement(9)); //e_xx
    tensor.setElement(4, 4, a.getElement(10)); //e_yy
    tensor.setElement(5, 5, a.getElement(11)); //e_zz
    tensor.setElement(4, 5, a.getElement(12)); //e_yz
    tensor.setElement(5, 4, a.getElement(13)); //e_zy
    tensor.setElement(5, 3, a.getElement(14)); //e_zx
    tensor.setElement(1, 3, a.getElement(15)); //e_xz
    tensor.setElement(3, 4, a.getElement(16)); //e_xy
    tensor.setElement(4, 3, a.getElement(17)); //e_yx
    tensor.setElement(6, 0, a.getElement(18)); //Gamma_xxx
    tensor.setElement(7, 3, a.getElement(19)); //Gamma_yyx
    tensor.setElement(7, 1, a.getElement(20)); //Gamma_xyy
    tensor.setElement(6, 4, a.getElement(21)); //Gamma_yxy
    tensor.setElement(8, 6, a.getElement(22)); //Gamma_zzx
    tensor.setElement(8, 2, a.getElement(23)); //Gamma_xzz
    tensor.setElement(6, 8, a.getElement(24)); //Gamma_zxz
    tensor.setElement(7, 4, a.getElement(25)); //Gamma_yyy
    tensor.setElement(6, 1, a.getElement(26)); //Gamma_xxy
    tensor.setElement(6, 3, a.getElement(27)); //Gamma_yxx
    tensor.setElement(7, 0, a.getElement(28)); //Gamma_xyx
    tensor.setElement(8, 7, a.getElement(29)); //Gamma_zzy
    tensor.setElement(8, 5, a.getElement(30)); //Gamma_yzz
    tensor.setElement(7, 8, a.getElement(31)); //Gamma_zyz
    tensor.setElement(8, 8, a.getElement(32)); //Gamma_zzz
    tensor.setElement(6, 2, a.getElement(33)); //Gamma_xxz
    tensor.setElement(6, 6, a.getElement(34)); //Gamma_zxx
    tensor.setElement(8, 0, a.getElement(35)); //Gamma_xzx
    tensor.setElement(7, 5, a.getElement(36)); //Gamma_yyz
    tensor.setElement(7, 7, a.getElement(37)); //Gamma_zyy
    tensor.setElement(8, 4, a.getElement(38)); //Gamma_yzy
    tensor.setElement(8, 3, a.getElement(39)); //Gamma_yzx
    tensor.setElement(7, 6, a.getElement(40)); //Gamma_zyx
    tensor.setElement(6, 7, a.getElement(41)); //Gamma_zxy
    tensor.setElement(8, 1, a.getElement(42)); //Gamma_xzy
    tensor.setElement(7, 2, a.getElement(43)); //Gamma_xyz
    tensor.setElement(6, 5, a.getElement(44)); //Gamma_yxz

    return tensor;

 }

  @Override
  public IMatrix getRelativeDeformationMatrix(IVector v) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getNumberOfMacroDof(int n, int dof) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfMicroDof(int n, int dof) {
    // TODO Auto-generated method stub
    return 0;
  }

}