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

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.HashMap;

/**
 * A class representing a BemPlateReissnerMindlin analysis model.
 * 
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class BemPlateReissnerMindlin extends BemPlane {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 5;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 5;
  }

  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Rx");
    spv.addPointValue("Ry");
    spv.addPointValue("Dz");
    return spv;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStrains_kxx", "GeneralizedStrains_kxy",
        "GeneralizedStrains_kyy", "GeneralizedStrains_gxz", "GeneralizedStrains_gyz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Mxx", "GeneralizedStress_Mxy", "GeneralizedStress_Myy",
        "GeneralizedStress_Qxz", "GeneralizedStress_Qyz" };
    return dLabels;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    IMatrix d = new IMatrix(5, 5);
    d.setIdentity();

    // TODO

    return d;

  }

  @Override
  public IMatrix getDisplacementGradientAMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dTh = matValues.get("THICKNESS");

    double dM = dE * Math.pow(dTh, 3) / (12.0 * (1.0 - (Math.pow(dNu, 2))));

    IMatrix mAklr = new IMatrix(9, 3);

    mAklr.setElement(0, 0, 1.0 / dM);

    return mAklr;

  }

  @Override
  public IMatrix getDisplacementGradientBMatrix(HashMap<String, Double> matValues, IMatrix dl,
      IMatrix cN) {

    int iNodesPerElem = cN.getNumRow();
    int iDoF = getNumberOfDOF(1);

    double dNu = matValues.get("POISSON");

    IMatrix mJac = dl.mul2(cN);

    double jac21 = mJac.getElement(0, 0); // x1/xsi2
    double jac22 = mJac.getElement(0, 1); // x2/xsi2

    double m1 = Math.pow(jac21 * jac21 + jac22 * jac22, 0.5);

    double xsi2xl2 = 1 / m1;

    IMatrix mBkmia = new IMatrix(iDoF * iDoF, iDoF * iNodesPerElem);

    for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

      mBkmia.setElement(0, alpha * iDoF + 1, dl.getElement(0, alpha) * xsi2xl2 * (-dNu));
      mBkmia.setElement(4, alpha * iDoF + 1, dl.getElement(0, alpha) * xsi2xl2);

    }

    return mBkmia;
  }

  @Override
  public IMatrix getLocalSystemRotationLMatrix(IMatrix dl, IMatrix cN, IVector n) {

    IMatrix coefficients = new IMatrix(3, 3);
    coefficients.setElement(0, 0, 1.0);
    coefficients.setElement(1, 1, 1.0);
    coefficients.setElement(2, 2, 1.0);

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dTh = matValues.get("THICKNESS");

    double dM = dE * Math.pow(dTh, 3) / (12.0 * (1.0 - (Math.pow(dNu, 2))));

    IMatrix coefficients = new IMatrix(5, 9);

    coefficients.setElement(2, 0, dM * dNu);
    coefficients.setElement(2, 4, dM);

    return coefficients;

  }

  /**
   * Free term to be added in the vector recoveredBoundaryValues.
   * 
   * @param matValues HashMap
   * @return coefficients
   */
  public IMatrix getQContributionForBoundaryRecovery(HashMap<String, Double> matValues) {

    double dNu = matValues.get("POISSON");
    double dTh = matValues.get("THICKNESS");

    double alamb = Math.sqrt(10) / dTh;

    IMatrix coefficients = new IMatrix(5, 3);

    coefficients.setElement(2, 2, dNu / Math.pow(alamb, 2));

    return coefficients;
  }

  /**
   * Free term to be added in the vector recoveredBoundaryValues.
   * 
   * @param vNormal Normal vector
   * @return coefficients
   */
  public IMatrix getQRotationForBoundaryRecovery(IVector vNormal) {

    double n1 = vNormal.getElement(0);
    double n2 = vNormal.getElement(1);

    n1 = Math.abs(n1);
    n2 = Math.abs(n2);

    IMatrix mT = new IMatrix(5, 5);

    mT.setElement(0, 2, n2);
    mT.setElement(2, 2, n1);

    return mT;
  }

  /**
   * This matrix is responsible to transform the local node value into the global node value.
   * 
   * @param vNormal Normal vector
   * @return the local transformation matrix.
   */
  public IMatrix getTRotationForBoundaryRecovery(IVector vNormal) {

    double n1 = vNormal.getElement(0);
    double n2 = vNormal.getElement(1);

    IMatrix mT = new IMatrix(5, 3);

    if (n1 != 0.0 || n2 != 0.0) {
      mT.setElement(0, 0, Math.abs(n1));
      mT.setElement(1, 1, 1);
      mT.setElement(2, 0, Math.abs(n2));
      mT.setElement(3, 2, n1);
      mT.setElement(4, 2, n2);
    }

    return mT;
  }
}
