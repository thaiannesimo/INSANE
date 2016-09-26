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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.HashMap;

/**
 * A abstract class for BemPlaneElasticity analysis models.
 * 
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since August 2011.
 */
public abstract class BemPlaneElasticity extends BemPlane {

  private static final long serialVersionUID = 1L;

  @Override
  public int getNumberOfDOF(int n) {
    return 2 * n;
  }

  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");

    return spv;
  }

  @Override
  public IMatrix getDisplacementGradientAMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambdal = getLambda(dE, dNu);

    IMatrix mAklr = new IMatrix(4, 2);

    mAklr.setElement(0, 0, 0);
    mAklr.setElement(1, 0, 1 / dMi);
    mAklr.setElement(2, 0, 0);
    mAklr.setElement(3, 0, 0);

    mAklr.setElement(0, 1, 0);
    mAklr.setElement(1, 1, 0);
    mAklr.setElement(2, 1, 0);
    mAklr.setElement(3, 1, 1 / (dLambdal + 2 * dMi));

    return mAklr;

  }

  @Override
  public IMatrix getDisplacementGradientBMatrix(HashMap<String, Double> matValues, IMatrix dl,
      IMatrix cN) {

    int iNodesPerElem = cN.getNumRow();
    int iDoF = cN.getNumCol();

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambdal = getLambda(dE, dNu);

    IMatrix mJac = dl.mul2(cN);

    double jac11 = mJac.getElement(0, 0); // x1/xsi1
    double jac21 = mJac.getElement(0, 1); // x2/xsi1

    double m1 = Math.pow(jac11 * jac11 + jac21 * jac21, 0.5);

    double xsi1xl1 = 1 / m1;

    IMatrix mBkmia = new IMatrix(iDoF * iDoF, iDoF * iNodesPerElem);

    for (int alpha = 0; alpha < iNodesPerElem; alpha++) {

      mBkmia.setElement(0, alpha * iDoF, dl.getElement(0, alpha) * xsi1xl1);
      mBkmia.setElement(1, alpha * iDoF, 0);
      mBkmia.setElement(2, alpha * iDoF, 0);
      mBkmia.setElement(3, alpha * iDoF,
          -(dLambdal / (dLambdal + 2 * dMi)) * xsi1xl1 * dl.getElement(0, alpha));

      mBkmia.setElement(0, alpha * iDoF + 1, 0);
      mBkmia.setElement(1, alpha * iDoF + 1, -dl.getElement(0, alpha) * xsi1xl1);
      mBkmia.setElement(2, alpha * iDoF + 1, dl.getElement(0, alpha) * xsi1xl1);
      mBkmia.setElement(3, alpha * iDoF + 1, 0);

    }

    return mBkmia;

  }

  @Override
  public IMatrix getDisplacementGradientXMatrix(double[] x) {

    double dx1 = x[0];
    double dx2 = x[1];

    IMatrix coefficients = new IMatrix(2, 4);

    coefficients.setElement(0, 0, dx1);
    coefficients.setElement(0, 1, dx2);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, dx1);
    coefficients.setElement(1, 3, dx2);

    return coefficients;

  }

  @Override
  public IMatrix getLocalSystemRotationLMatrix(IMatrix dl, IMatrix cN, IVector n) {

    double n1 = n.getElement(0);
    double n2 = n.getElement(1);

    IMatrix coefficients = new IMatrix(2, 2);
    coefficients.setElement(0, 0, -n2);
    coefficients.setElement(0, 1, n1);
    coefficients.setElement(1, 0, n1);
    coefficients.setElement(1, 1, n2);

    return coefficients;

  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    return e;
  }

  /**
   * Gets the altered Poisson's coefficient due to plane stress state or plane strain state
   * analysis. * @param dNu The unaltered Poisson's coefficient.
   * 
   * @return The altered Poisson's coefficient as a double.
   */
  public abstract double getPoissonCoefficient(double dNu);

  /**
   * Gets the altered Young's modulus due to plane stress state or plane strain state analysis.
   * 
   * @param dE The unaltered Young's modulus.
   * @param dNu The unaltered Poisson's coefficient.
   * @return The altered Young's modulus as a double.
   */
  public abstract double getYoungModulus(double dE, double dNu);

  /**
   * Gets the altered Lamé Parameter \lambda due to plane stress state or plane strain state
   * analysis.
   * 
   * @param dE The unaltered Young's modulus.
   * @param dNu The unaltered Poisson's coefficient.
   * @return The altered Lamé Parameter \lambda as a double.
   */
  public abstract double getLambda(double dE, double dNu);

}
