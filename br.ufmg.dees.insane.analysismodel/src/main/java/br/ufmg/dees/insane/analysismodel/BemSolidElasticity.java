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

import java.util.HashMap;

/**
 * A abstract class for BemSolid analysis models.
 * @author Filipe Emanuel.
 * @since September 2011.
 */
public class BemSolidElasticity extends BemSolid {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfDof(int n) {
    return 3 * n;
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 6;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 6;
  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    return spv;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Szz", "Stress_Sxy", "Stress_Sxz", "Stress_Syz" };
    return dLabels;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_ezz", "Strain_2exy", "Strain_2exz", "Strain_2eyz" };
    return dLabels;
  }

  @Override
  public IMatrix getDisplacementGradientAMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambda = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

    IMatrix mAklr = new IMatrix(9, 3);

    mAklr.setElement(0, 0, 0);
    mAklr.setElement(1, 0, 0);
    mAklr.setElement(2, 0, 1 / dMi);
    mAklr.setElement(3, 0, 0);
    mAklr.setElement(4, 0, 0);
    mAklr.setElement(5, 0, 0);
    mAklr.setElement(6, 0, 0);
    mAklr.setElement(7, 0, 0);
    mAklr.setElement(8, 0, 0);

    mAklr.setElement(0, 1, 0);
    mAklr.setElement(1, 1, 0);
    mAklr.setElement(2, 1, 0);
    mAklr.setElement(3, 1, 0);
    mAklr.setElement(4, 1, 0);
    mAklr.setElement(5, 1, 1 / dMi);
    mAklr.setElement(6, 1, 0);
    mAklr.setElement(7, 1, 0);
    mAklr.setElement(8, 1, 0);

    mAklr.setElement(0, 2, 0);
    mAklr.setElement(1, 2, 0);
    mAklr.setElement(2, 2, 0);
    mAklr.setElement(3, 2, 0);
    mAklr.setElement(4, 2, 0);
    mAklr.setElement(5, 2, 0);
    mAklr.setElement(6, 2, 0);
    mAklr.setElement(7, 2, 0);
    mAklr.setElement(8, 2, 1 / (dLambda + 2 * dMi));

    return mAklr;

  }

  @Override
  public IMatrix getDisplacementGradientBMatrix(HashMap<String, Double> matValues, IMatrix dl, IMatrix cN) {

    int iNodesPerElem = cN.getNumRow();
    int iDoF = cN.getNumCol();
    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambda = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

    IMatrix mJac = dl.mul2(cN);

    double jac11 = mJac.getElement(0, 0); // x1/xsi1
    double jac21 = mJac.getElement(0, 1); // x2/xsi1
    double jac31 = mJac.getElement(0, 2); // x3/xsi1

    double m1 = Math.pow(jac11 * jac11 + jac21 * jac21 + jac31 * jac31, 0.5);

    double jac12 = mJac.getElement(1, 0); // x1/xsi2
    double jac22 = mJac.getElement(1, 1); // x2/xsi2
    double jac32 = mJac.getElement(1, 2); // x3/xsi2

    double m2 = Math.pow(jac12 * jac12 + jac22 * jac22 + jac32 * jac32, 0.5);

//    double cos = (1 / (m1 * m2)) * (jac11 * jac12 + jac21 * jac22 + jac31 * jac31);
    double cos = (1 / (m1 * m2)) * (jac11 * jac12 + jac21 * jac22 + jac31 * jac32);
    
    double sin = Math.sin(Math.acos(cos));

    double xsi1xl1 = 1 / m1;
    double xsi1xl2 = -cos / (m1 * sin);
    double xsi2xl1 = 0;
    double xsi2xl2 = 1 / (m2 * sin);

    IMatrix mBkmia = new IMatrix(iDoF * iDoF, iDoF * iNodesPerElem);

    for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

      mBkmia.setElement(0, alpha * iDoF, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
      mBkmia.setElement(1, alpha * iDoF, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
      mBkmia.setElement(2, alpha * iDoF, 0);
      mBkmia.setElement(3, alpha * iDoF, 0);
      mBkmia.setElement(4, alpha * iDoF, 0);
      mBkmia.setElement(5, alpha * iDoF, 0);
      mBkmia.setElement(6, alpha * iDoF, 0);
      mBkmia.setElement(7, alpha * iDoF, 0);
      mBkmia.setElement(8, alpha * iDoF, -(dLambda / (dLambda + 2 * dMi)) * (xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha)));

      mBkmia.setElement(0, alpha * iDoF + 1, 0);
      mBkmia.setElement(1, alpha * iDoF + 1, 0);
      mBkmia.setElement(2, alpha * iDoF + 1, 0);
      mBkmia.setElement(3, alpha * iDoF + 1, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
      mBkmia.setElement(4, alpha * iDoF + 1, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
      mBkmia.setElement(5, alpha * iDoF + 1, 0);
      mBkmia.setElement(6, alpha * iDoF + 1, 0);
      mBkmia.setElement(7, alpha * iDoF + 1, 0);
      mBkmia.setElement(8, alpha * iDoF + 1, -(dLambda / (dLambda + 2 * dMi)) * (xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha)));

      mBkmia.setElement(0, alpha * iDoF + 2, 0);
      mBkmia.setElement(1, alpha * iDoF + 2, 0);
      mBkmia.setElement(2, alpha * iDoF + 2, -(xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha)));
      mBkmia.setElement(3, alpha * iDoF + 2, 0);
      mBkmia.setElement(4, alpha * iDoF + 2, 0);
      mBkmia.setElement(5, alpha * iDoF + 2, -(xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha)));
      mBkmia.setElement(6, alpha * iDoF + 2, xsi1xl1 * dl.getElement(0, alpha) + xsi2xl1 * dl.getElement(1, alpha));
      mBkmia.setElement(7, alpha * iDoF + 2, xsi1xl2 * dl.getElement(0, alpha) + xsi2xl2 * dl.getElement(1, alpha));
      mBkmia.setElement(8, alpha * iDoF + 2, 0);

    }

    return mBkmia;
  }

  @Override
  public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambda = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));

    IMatrix coefficients = new IMatrix(6, 9);

    coefficients.setElement(0, 0, dLambda + 2.0 * dMi);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, 0.0);
    coefficients.setElement(0, 4, dLambda);
    coefficients.setElement(0, 5, 0.0);
    coefficients.setElement(0, 6, 0.0);
    coefficients.setElement(0, 7, 0.0);
    coefficients.setElement(0, 8, dLambda);

    coefficients.setElement(1, 0, dLambda);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, 0.0);
    coefficients.setElement(1, 4, dLambda + 2.0 * dMi);
    coefficients.setElement(1, 5, 0.0);
    coefficients.setElement(1, 6, 0.0);
    coefficients.setElement(1, 7, 0.0);
    coefficients.setElement(1, 8, dLambda);

    coefficients.setElement(2, 0, dLambda);
    coefficients.setElement(2, 1, 0.0);
    coefficients.setElement(2, 2, 0.0);
    coefficients.setElement(2, 3, 0.0);
    coefficients.setElement(2, 4, dLambda);
    coefficients.setElement(2, 5, 0.0);
    coefficients.setElement(2, 6, 0.0);
    coefficients.setElement(2, 7, 0.0);
    coefficients.setElement(2, 8, dLambda + 2.0 * dMi);

    coefficients.setElement(3, 0, 0.0);
    coefficients.setElement(3, 1, dMi);
    coefficients.setElement(3, 2, 0.0);
    coefficients.setElement(3, 3, dMi);
    coefficients.setElement(3, 4, 0.0);
    coefficients.setElement(3, 5, 0.0);
    coefficients.setElement(3, 6, 0.0);
    coefficients.setElement(3, 7, 0.0);
    coefficients.setElement(3, 8, 0.0);

    coefficients.setElement(4, 0, 0.0);
    coefficients.setElement(4, 1, 0.0);
    coefficients.setElement(4, 2, dMi);
    coefficients.setElement(4, 3, 0.0);
    coefficients.setElement(4, 4, 0.0);
    coefficients.setElement(4, 5, 0.0);
    coefficients.setElement(4, 6, dMi);
    coefficients.setElement(4, 7, 0.0);
    coefficients.setElement(4, 8, 0.0);

    coefficients.setElement(5, 0, 0.0);
    coefficients.setElement(5, 1, 0.0);
    coefficients.setElement(5, 2, 0.0);
    coefficients.setElement(5, 3, 0.0);
    coefficients.setElement(5, 4, 0.0);
    coefficients.setElement(5, 5, dMi);
    coefficients.setElement(5, 6, 0.0);
    coefficients.setElement(5, 7, dMi);
    coefficients.setElement(5, 8, 0.0);

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientTStrainMatrix() {

    IMatrix coefficients = new IMatrix(6, 9);

    coefficients.setElement(0, 0, 1.0);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, 0.0);
    coefficients.setElement(0, 4, 0.0);
    coefficients.setElement(0, 5, 0.0);
    coefficients.setElement(0, 6, 0.0);
    coefficients.setElement(0, 7, 0.0);
    coefficients.setElement(0, 8, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, 0.0);
    coefficients.setElement(1, 4, 1.0);
    coefficients.setElement(1, 5, 0.0);
    coefficients.setElement(1, 6, 0.0);
    coefficients.setElement(1, 7, 0.0);
    coefficients.setElement(1, 8, 0.0);

    coefficients.setElement(2, 0, 0.0);
    coefficients.setElement(2, 1, 0.0);
    coefficients.setElement(2, 2, 0.0);
    coefficients.setElement(2, 3, 0.0);
    coefficients.setElement(2, 4, 0.0);
    coefficients.setElement(2, 5, 0.0);
    coefficients.setElement(2, 6, 0.0);
    coefficients.setElement(2, 7, 0.0);
    coefficients.setElement(2, 8, 1.0);

    coefficients.setElement(3, 0, 0.0);
    coefficients.setElement(3, 1, 0.5);
    coefficients.setElement(3, 2, 0.0);
    coefficients.setElement(3, 3, 0.5);
    coefficients.setElement(3, 4, 0.0);
    coefficients.setElement(3, 5, 0.0);
    coefficients.setElement(3, 6, 0.0);
    coefficients.setElement(3, 7, 0.0);
    coefficients.setElement(3, 8, 0.0);

    coefficients.setElement(4, 0, 0.0);
    coefficients.setElement(4, 1, 0.0);
    coefficients.setElement(4, 2, 0.5);
    coefficients.setElement(4, 3, 0.0);
    coefficients.setElement(4, 4, 0.0);
    coefficients.setElement(4, 5, 0.0);
    coefficients.setElement(4, 6, 0.5);
    coefficients.setElement(4, 7, 0.0);
    coefficients.setElement(4, 8, 0.0);

    coefficients.setElement(5, 0, 0.0);
    coefficients.setElement(5, 1, 0.0);
    coefficients.setElement(5, 2, 0.0);
    coefficients.setElement(5, 3, 0.0);
    coefficients.setElement(5, 4, 0.0);
    coefficients.setElement(5, 5, 0.5);
    coefficients.setElement(5, 6, 0.0);
    coefficients.setElement(5, 7, 0.5);
    coefficients.setElement(5, 8, 0.0);

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientXMatrix(double[] x) {

    double dx1 = x[0];
    double dx2 = x[1];
    double dx3 = x[2];

    IMatrix coefficients = new IMatrix(3, 9);

    coefficients.setElement(0, 0, dx1);
    coefficients.setElement(0, 1, dx2);
    coefficients.setElement(0, 2, dx3);
    coefficients.setElement(0, 3, 0.0);
    coefficients.setElement(0, 4, 0.0);
    coefficients.setElement(0, 5, 0.0);
    coefficients.setElement(0, 6, 0.0);
    coefficients.setElement(0, 7, 0.0);
    coefficients.setElement(0, 8, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, dx1);
    coefficients.setElement(1, 4, dx2);
    coefficients.setElement(1, 5, dx3);
    coefficients.setElement(1, 6, 0.0);
    coefficients.setElement(1, 7, 0.0);
    coefficients.setElement(1, 8, 0.0);

    coefficients.setElement(2, 0, 0.0);
    coefficients.setElement(2, 1, 0.0);
    coefficients.setElement(2, 2, 0.0);
    coefficients.setElement(2, 3, 0.0);
    coefficients.setElement(2, 4, 0.0);
    coefficients.setElement(2, 5, 0.0);
    coefficients.setElement(2, 6, dx1);
    coefficients.setElement(2, 7, dx2);
    coefficients.setElement(2, 8, dx3);

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientNMatrix(IVector n) {

    double dn1 = n.getElement(0);
    double dn2 = n.getElement(1);
    double dn3 = n.getElement(2);

    IMatrix coefficients = new IMatrix(3, 6);

    coefficients.setElement(0, 0, dn1);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, dn2);
    coefficients.setElement(0, 4, dn3);
    coefficients.setElement(0, 5, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, dn2);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, dn1);
    coefficients.setElement(1, 4, 0.0);
    coefficients.setElement(1, 5, dn3);

    coefficients.setElement(2, 0, 0.0);
    coefficients.setElement(2, 1, 0.0);
    coefficients.setElement(2, 2, dn3);
    coefficients.setElement(2, 3, 0.0);
    coefficients.setElement(2, 4, dn1);
    coefficients.setElement(2, 5, dn2);

    return coefficients;

  }

  @Override
  public IMatrix getLocalSystemRotationLMatrix(IMatrix dl, IMatrix cN, IVector n) {

    double n1 = n.getElement(0);
    double n2 = n.getElement(1);
    double n3 = n.getElement(2);

    IMatrix mJac = dl.mul2(cN);

    double jac11 = mJac.getElement(0, 0); // x1/xsi1
    double jac21 = mJac.getElement(0, 1); // x2/xsi1
    double jac31 = mJac.getElement(0, 2); // x3/xsi1

    double m1 = Math.pow(jac11 * jac11 + jac21 * jac21 + jac31 * jac31, 0.5);

    IMatrix coefficients = new IMatrix(3, 3);
    coefficients.setElement(0, 0, (1 / m1) * jac11);
    coefficients.setElement(0, 1, (1 / m1) * jac21);
    coefficients.setElement(0, 2, (1 / m1) * jac31);
    coefficients.setElement(1, 0, n2 * coefficients.getElement(0, 2) - n3 * coefficients.getElement(0, 1));
    coefficients.setElement(1, 1, n3 * coefficients.getElement(0, 0) - n1 * coefficients.getElement(0, 2));
    coefficients.setElement(1, 2, n1 * coefficients.getElement(0, 1) - n2 * coefficients.getElement(0, 0));
    coefficients.setElement(2, 0, n1);
    coefficients.setElement(2, 1, n2);
    coefficients.setElement(2, 2, n3);

    return coefficients;

  }

  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(6, 6);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    // all non-zero elastic constants are set
    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(0, 2, -vzx / ez);

    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(1, 2, -vzy / ez);

    c.setElement(2, 0, -vxz / ex);
    c.setElement(2, 1, -vyz / ey);
//    c.setElement(2, 2, 1.0 / ey);
    c.setElement(2, 2, 1.0 / ez);  //dez21

//    c.setElement(3, 3, 1.0 / gxy);
//    c.setElement(4, 4, 1.0 / gxz);
//    c.setElement(5, 5, 1.0 / gyz);
    c.setElement(3, 3, 1.0 / (2.0 * gxy));   //dez21
    c.setElement(4, 4, 1.0 / (2.0 * gxz));
    c.setElement(5, 5, 1.0 / (2.0 * gyz));

    return c;
  }

  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {

    IMatrix s = new IMatrix(6, 6);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(2, 2));
    s.setElement(0, 3, tensor.getElement(0, 1));
    s.setElement(0, 4, tensor.getElement(0, 2));
    s.setElement(0, 5, tensor.getElement(1, 2));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(5, 5));
    s.setElement(1, 3, tensor.getElement(3, 4));
    s.setElement(1, 4, tensor.getElement(3, 5));
    s.setElement(1, 5, tensor.getElement(4, 5));

    s.setElement(2, 0, tensor.getElement(6, 6));
    s.setElement(2, 1, tensor.getElement(7, 7));
    s.setElement(2, 2, tensor.getElement(8, 8));
    s.setElement(2, 3, tensor.getElement(6, 7));
    s.setElement(2, 4, tensor.getElement(6, 8));
    s.setElement(2, 5, tensor.getElement(7, 8));

    s.setElement(3, 0, tensor.getElement(0, 3));
    s.setElement(3, 1, tensor.getElement(1, 4));
    s.setElement(3, 2, tensor.getElement(2, 5));
    s.setElement(3, 3, tensor.getElement(0, 4) + tensor.getElement(4, 0));  //  s.setElement(3, 3, tensor.getElement(0, 4));
    s.setElement(3, 4, tensor.getElement(0, 5));
    s.setElement(3, 5, tensor.getElement(1, 5));

    s.setElement(4, 0, tensor.getElement(0, 6));
    s.setElement(4, 1, tensor.getElement(1, 7));
    s.setElement(4, 2, tensor.getElement(2, 8));
    s.setElement(4, 3, tensor.getElement(0, 7));
    s.setElement(4, 4, tensor.getElement(0, 8) + tensor.getElement(8, 0));  //  s.setElement(4, 4, tensor.getElement(0, 8)); 
    s.setElement(4, 5, tensor.getElement(1, 8));

    s.setElement(5, 0, tensor.getElement(3, 6));
    s.setElement(5, 1, tensor.getElement(4, 7));
    s.setElement(5, 2, tensor.getElement(5, 8));
    s.setElement(5, 3, tensor.getElement(3, 7));
    s.setElement(5, 4, tensor.getElement(3, 8));
    s.setElement(5, 5, tensor.getElement(4, 8) + tensor.getElement(8, 4));  //  s.setElement(5, 5, tensor.getElement(4, 8)); 

    return s;

  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(6, 6);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    double ax = 1.0 - vyz * vzy;
    double ay = vxy + vxz * vzy;
    double az = vxz + vyz * vxy;

    double bx = vyx + vyz * vzx;
    double by = 1.0 - vxz * vzx;
    double bz = vyz + vxz * vyx;

    double cx = vzx + vyx * vzy;
    double cy = vzy + vxy * vzx;
    double cz = 1.0 - vxy * vyx;

    double k = 1.0 / (ax * by - ay * bx);

    // all non-zero elastic constants are set
    d.setElement(0, 0, ax * ex);
    d.setElement(0, 1, ay * ex);
    d.setElement(0, 2, az * ex);

    d.setElement(1, 0, bx * ey);
    d.setElement(1, 1, by * ey);
    d.setElement(1, 2, bz * ey);

    d.setElement(2, 0, cx * ez);
    d.setElement(2, 1, cy * ez);
    d.setElement(2, 2, cz * ez);

    d.setElement(3, 3, 2 * gxy / k);
    d.setElement(4, 4, 2 * gxz / k);
    d.setElement(5, 5, 2 * gyz / k);

    d.setScale(k);

    return (d);
  }

  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    // all non-zero elastic constants are set
    c.setElement(0, 0, 1.0 / ex);
    c.setElement(1, 1, -vyx / ey);
    c.setElement(2, 2, -vzx / ez);

    c.setElement(3, 3, -vxy / ex);
    c.setElement(4, 4, 1.0 / ey);
    c.setElement(5, 5, -vzy / ez);

    c.setElement(6, 6, -vxz / ex);
    c.setElement(7, 7, -vyz / ey);
    c.setElement(8, 8, 1.0 / ey);

    c.setElement(0, 4, 1.0 / gxy);
    c.setElement(1, 3, 1.0 / gxy);
    c.setElement(4, 0, 1.0 / gxy);
    c.setElement(3, 1, 1.0 / gxy);

    c.setElement(0, 8, 1.0 / gxz);
    c.setElement(2, 6, 1.0 / gxz);
    c.setElement(8, 0, 1.0 / gxz);
    c.setElement(6, 2, 1.0 / gxz);

    c.setElement(4, 8, 1.0 / gyz);
    c.setElement(5, 7, 1.0 / gyz);
    c.setElement(8, 4, 1.0 / gyz);
    c.setElement(7, 5, 1.0 / gyz);

    return c;
  }

  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);
    double vxz = e.getElement(0, 2);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);
    double vyz = e.getElement(1, 2);

    double vzx = e.getElement(2, 0);
    double vzy = e.getElement(2, 1);
    double ez = e.getElement(2, 2);

    double gxy = e.getElement(3, 3);
    double gxz = e.getElement(4, 4);
    double gyz = e.getElement(5, 5);

    double delta = (1.0 - vxy * vyx - vyz * vzy - vzx * vxz - 2 * vxy * vyz * vzx) / (ex * ey * ez);

    s.setElement(0, 0, (1 - vyz * vzy) / (ey * ez * delta));
    s.setElement(1, 1, (vyx + vzx * vyz) / (ey * ez * delta)); // s.setElement(1, 1, (vyx + -vzx * vyz) / (ey * ez * delta));
    s.setElement(2, 2, (vzx + vyx * vzy) / (ey * ez * delta)); // s.setElement(2, 2, (vzx + -vyx * vzy) / (ey * ez * delta));

    s.setElement(3, 3, (vxy + vxz * vzy) / (ez * ex * delta));
    s.setElement(4, 4, (1 - vzx * vxz) / (ez * ex * delta));
    s.setElement(5, 5, (vzy + vzx * vxy) / (ez * ex * delta));

    s.setElement(6, 6, (vxz + vxy * vyz) / (ex * ey * delta));
    s.setElement(7, 7, (vyz + vxz * vyx) / (ex * ey * delta));
    s.setElement(8, 8, (1 - vxy * vyx) / (ex * ey * delta));

    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(4, 0, gxy);
    s.setElement(3, 1, gxy);

    s.setElement(0, 8, gxz);
    s.setElement(2, 6, gxz);
    s.setElement(8, 0, gxz);
    s.setElement(6, 2, gxz);

    s.setElement(4, 8, gyz);
    s.setElement(5, 7, gyz);
    s.setElement(8, 4, gyz);
    s.setElement(7, 5, gyz);

    return s;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    // TODO Auto-generated method stub
    return s;
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    // TODO Auto-generated method stub
    return e;
  }

  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
//    tensor.setElement(0, 1, a.getElement(3) / 2.0);
//    tensor.setElement(0, 2, a.getElement(4) / 2.0);
    tensor.setElement(0, 1, a.getElement(3));  //dez21
    tensor.setElement(0, 2, a.getElement(4)); 

//    tensor.setElement(1, 0, a.getElement(3) / 2.0);
    tensor.setElement(1, 0, a.getElement(3));  //dez21
    tensor.setElement(1, 1, a.getElement(1));
//    tensor.setElement(1, 2, a.getElement(5) / 2.0);
    tensor.setElement(1, 2, a.getElement(5));  //dez21
    
//    tensor.setElement(2, 0, a.getElement(4) / 2.0);
//    tensor.setElement(2, 1, a.getElement(5) / 2.0);
    tensor.setElement(2, 0, a.getElement(4));  //dez21
    tensor.setElement(2, 1, a.getElement(5)); 
    tensor.setElement(2, 2, a.getElement(2));

    return tensor;
  }
  
  
  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // transfomation = [ l1*l1 m1*m1 n1*n1 l1*m1 l1*n1 m1*n1 ]
    // [ l2*l2 m2*m2 n2*n2 l2*m2 l2*n2 m2*n2 ]
    // [ l3*l3 m3*m3 n3*n3 l3*m3 l3*n3 m3*n3 ]
    // [ 2*l1*l2 2*m1*m2 2*n1*n2 l1*m2+l2*m1 n1*l2+n2*l1 m1*n2+m2*n1 ]
    // [ 2*l3*l1 2*m3*m1 2*n3*n1 l3*m1+l1*m3 n3*l1+n1*l3 m3*n1+m1*n3 ]
    // [ 2*l2*l3 2*m2*m3 2*n2*n3 l2*m3+l3*m2 n2*l3+n3*l2 m2*n3+m3*n2 ]

    IMatrix te = new IMatrix(6, 6);
    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 2) * eigenVectors.getElement(0, 2));
    te.setElement(0, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));
    te.setElement(0, 4, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 2));
    te.setElement(0, 5, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 2));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 2) * eigenVectors.getElement(1, 2));
    te.setElement(1, 3, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));
    te.setElement(1, 4, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 2));
    te.setElement(1, 5, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 2));

    te.setElement(2, 0, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 0));
    te.setElement(2, 1, eigenVectors.getElement(2, 1) * eigenVectors.getElement(2, 1));
    te.setElement(2, 2, eigenVectors.getElement(2, 2) * eigenVectors.getElement(2, 2));
    te.setElement(2, 3, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 1));
    te.setElement(2, 4, eigenVectors.getElement(2, 0) * eigenVectors.getElement(2, 2));
    te.setElement(2, 5, eigenVectors.getElement(2, 1) * eigenVectors.getElement(2, 2));

    te.setElement(3, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(3, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(3, 2, 2.0 * eigenVectors.getElement(0, 2) * eigenVectors.getElement(1, 2));
    te.setElement(3, 3, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1) + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));
    te.setElement(3, 4, eigenVectors.getElement(0, 2) * eigenVectors.getElement(1, 0) + eigenVectors.getElement(1, 2) * eigenVectors.getElement(0, 0));
    te.setElement(3, 5, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 2) + eigenVectors.getElement(1, 1) * eigenVectors.getElement(0, 2));

    te.setElement(4, 0, 2.0 * eigenVectors.getElement(2, 0) * eigenVectors.getElement(0, 0));
    te.setElement(4, 1, 2.0 * eigenVectors.getElement(2, 1) * eigenVectors.getElement(0, 1));
    te.setElement(4, 2, 2.0 * eigenVectors.getElement(2, 2) * eigenVectors.getElement(0, 2));
    te.setElement(4, 3, eigenVectors.getElement(2, 0) * eigenVectors.getElement(0, 1) + eigenVectors.getElement(0, 0) * eigenVectors.getElement(2, 1));
    te.setElement(4, 4, eigenVectors.getElement(2, 2) * eigenVectors.getElement(0, 0) + eigenVectors.getElement(0, 2) * eigenVectors.getElement(2, 0));
    te.setElement(4, 5, eigenVectors.getElement(2, 1) * eigenVectors.getElement(0, 2) + eigenVectors.getElement(0, 1) * eigenVectors.getElement(2, 2));

    te.setElement(5, 0, 2.0 * eigenVectors.getElement(1, 0) * eigenVectors.getElement(2, 0));
    te.setElement(5, 1, 2.0 * eigenVectors.getElement(1, 1) * eigenVectors.getElement(2, 1));
    te.setElement(5, 2, 2.0 * eigenVectors.getElement(1, 2) * eigenVectors.getElement(2, 2));
    te.setElement(5, 3, eigenVectors.getElement(1, 0) * eigenVectors.getElement(2, 1) + eigenVectors.getElement(2, 0) * eigenVectors.getElement(1, 1));
    te.setElement(5, 4, eigenVectors.getElement(1, 2) * eigenVectors.getElement(2, 0) + eigenVectors.getElement(2, 2) * eigenVectors.getElement(1, 0));
    te.setElement(5, 5, eigenVectors.getElement(1, 1) * eigenVectors.getElement(2, 2) + eigenVectors.getElement(2, 1) * eigenVectors.getElement(1, 2));

    return te;
  }
 
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(6);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1) * 2.0);
    vec.setElement(4, a.getElement(0, 2) * 2.0);
    vec.setElement(5, a.getElement(1, 2) * 2.0);
    return vec;
  }
  
  
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(6);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(2, 2));
    vec.setElement(3, a.getElement(0, 1));
    vec.setElement(4, a.getElement(0, 2));
    vec.setElement(5, a.getElement(1, 2));
    return vec;
  }
  
}