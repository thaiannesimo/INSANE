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
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.util.HashMap;

/**
 * A class representing an BemPlaneStrain analysis model.
 * 
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since August 2011.
 */
public class BemPlaneStrain extends BemPlaneElasticity {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 4;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 4;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy", "Strain_ezz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Stress_Szz" };
    return dLabels;
  }

  // ----

  @Override
  public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambdal = getLambda(dE, dNu);

    IMatrix coefficients = new IMatrix(4, 4);

    coefficients.setElement(0, 0, dLambdal + 2.0 * dMi);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, dLambdal);

    coefficients.setElement(1, 0, dLambdal);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, dLambdal + 2.0 * dMi);

    coefficients.setElement(2, 0, 0.0);
    coefficients.setElement(2, 1, dMi);
    coefficients.setElement(2, 2, dMi);
    coefficients.setElement(2, 3, 0.0);

    coefficients.setElement(3, 0, 2 * dNu * (dLambdal + dMi));
    coefficients.setElement(3, 1, 0.0);
    coefficients.setElement(3, 2, 0.0);
    coefficients.setElement(3, 3, 2 * dNu * (dLambdal + dMi));

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientTStrainMatrix() {

    IMatrix coefficients = new IMatrix(4, 4);

    coefficients.setElement(0, 0, 1.0);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, 0.0);
    coefficients.setElement(0, 3, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, 0.0);
    coefficients.setElement(1, 2, 0.0);
    coefficients.setElement(1, 3, 1.0);

    coefficients.setElement(2, 0, 0.0);
    coefficients.setElement(2, 1, 0.5);
    coefficients.setElement(2, 2, 0.5);
    coefficients.setElement(2, 3, 0.0);

    coefficients.setElement(3, 0, 0.0);
    coefficients.setElement(3, 1, 0.0);
    coefficients.setElement(3, 2, 0.0);
    coefficients.setElement(3, 3, 0.0);

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientNMatrix(IVector n) {

    double dn1 = n.getElement(0);
    double dn2 = n.getElement(1);

    IMatrix coefficients = new IMatrix(2, 4);

    coefficients.setElement(0, 0, dn1);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, dn2);
    coefficients.setElement(0, 3, 0.0);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, dn2);
    coefficients.setElement(1, 2, dn1);
    coefficients.setElement(1, 3, 0.0);

    return coefficients;

  }

  @Override
  public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    double vxy = matValues.getElement(0, 1);

    double dNu = getPoissonCoefficient(vxy);
    double dc1 = 1 / (1 - dNu);
    double n0 = vNormal.getElement(0);
    double n1 = vNormal.getElement(1);

    IMatrix coefficients = new IMatrix(4, 4);

    coefficients.setElement(0, 0, -n1 * n1 * (1 - dc1 * n0 * n0));
    coefficients.setElement(0, 1, -n1 * n1 * (1 - dc1 * n1 * n1));
    coefficients.setElement(0, 2, -2.0 * n1 * n1 * (-dc1 * n0 * n1));

    coefficients.setElement(1, 0, -n0 * n0 * (1 - dc1 * n0 * n0));
    coefficients.setElement(1, 1, -n0 * n0 * (1 - dc1 * n1 * n1));
    coefficients.setElement(1, 2, -2.0 * n0 * n0 * (-dc1 * n0 * n1));

    coefficients.setElement(2, 0, n0 * n1 * (1 - dc1 * n0 * n0));
    coefficients.setElement(2, 1, n0 * n1 * (1 - dc1 * n1 * n1));
    coefficients.setElement(2, 2, 2.0 * n0 * n1 * (-dc1 * n0 * n1));

    coefficients.setElement(3, 0, dNu * dc1 * n0 * n0);
    coefficients.setElement(3, 1, dNu * dc1 * n1 * n1);
    coefficients.setElement(3, 2, dNu * dc1 * n1 * n0);
    coefficients.setElement(3, 3, -1.0);

    // ----------------------------

    return coefficients;

  }

  @Override
  public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(4, 4);

    IMatrix miE = getDualInternalVariablesOperator(matValues).inverse();
    IMatrix cSS = getStressRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((miE.mul2(cSS)).add2(miE));

    return coefficients;

  }

  @Override
  public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(4, 4);

    IMatrix mE = getDualInternalVariablesOperator(matValues);
    IMatrix cSS = getStressRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((cSS.mul2(mE)));

    return coefficients;

  }

  @Override
  public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(4, 4);

    IMatrix mE = getDualInternalVariablesOperator(matValues);
    IMatrix cES = getStrainRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((cES.mul2(mE)));

    return coefficients;

  }

  @Override
  public double getPoissonCoefficient(double dNu) {
    return dNu;
  }

  @Override
  public double getYoungModulus(double dE, double dNu) {
    return dE;
  }

  @Override
  public double getLambda(double dE, double dNu) {
    return (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    IMatrix d = new IMatrix(4, 4);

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

    d.setElement(0, 0, ax * ex);
    d.setElement(0, 1, ay * ex);
    d.setElement(0, 2, 0.0);
    d.setElement(0, 3, az * ex);

    d.setElement(1, 0, bx * ey);
    d.setElement(1, 1, by * ey);
    d.setElement(1, 2, 0.0);
    d.setElement(1, 3, bz * ey);

    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, 2 * gxy / k);
    d.setElement(2, 3, 0.0);

    d.setElement(3, 0, cx * ez);
    d.setElement(3, 1, cy * ez);
    d.setElement(3, 2, 0.0);
    d.setElement(3, 3, cz * ez);

    d.setScale(k);

    return (d);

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

    s.setElement(0, 0, k * ax * ex);
    s.setElement(1, 1, k * ay * ex);
    s.setElement(2, 2, k * az * ex);

    s.setElement(3, 3, k * bx * ey);
    s.setElement(4, 4, k * by * ey);
    s.setElement(5, 5, k * bz * ey);

    s.setElement(6, 6, k * cx * ez);
    s.setElement(7, 7, k * cy * ez);
    s.setElement(8, 8, k * cz * ez);

    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(4, 0, gxy);
    s.setElement(3, 1, gxy);

    return s;
  }

  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(4, 4);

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

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);
    c.setElement(0, 2, 0.0);
    c.setElement(0, 3, -vzx / ez);

    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);
    c.setElement(1, 2, 0.0);
    c.setElement(1, 3, -vzy / ez);

    c.setElement(3, 0, -vxz / ex);
    c.setElement(3, 1, -vyz / ey);
    c.setElement(3, 2, 0.0);
    c.setElement(3, 3, 1.0 / ez);

    c.setElement(2, 2, 1.0 / (2 * gxy));

    return c;
  }

  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(4, 4);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(0, 1));
    s.setElement(0, 3, tensor.getElement(2, 2));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(3, 4));
    s.setElement(1, 3, tensor.getElement(5, 5));

    s.setElement(2, 0, tensor.getElement(0, 3));
    s.setElement(2, 1, tensor.getElement(1, 4));
    s.setElement(2, 2, tensor.getElement(0, 4) + tensor.getElement(4, 0));
    s.setElement(2, 3, tensor.getElement(2, 5));

    s.setElement(3, 0, tensor.getElement(6, 6));
    s.setElement(3, 1, tensor.getElement(7, 7));
    s.setElement(3, 2, tensor.getElement(6, 7));
    s.setElement(3, 3, tensor.getElement(8, 8));

    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(2, 2, a.getElement(3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(4);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) * 2.0);
    vec.setElement(3, a.getElement(2, 2));
    return vec;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(2, 2, a.getElement(3));
    return tensor;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(4);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    vec.setElement(3, a.getElement(2, 2));
    return vec;
  }

  @Override
  public IMatrix getSymmetricPartOfAGradientVectorAsMatrix(IVector v) {

    double v1 = v.getElement(0);
    double v2 = v.getElement(1);

    IMatrix mSymGrad = new IMatrix(4, 2);

    mSymGrad.setElement(0, 0, v1);
    mSymGrad.setElement(1, 1, v2);
    mSymGrad.setElement(2, 0, 0.5 * v2);
    mSymGrad.setElement(2, 1, 0.5 * v1);

    return mSymGrad;

  }

  @Override
  public IMatrix getGradientVectorAsMatrix(IVector v) {

    double v1 = v.getElement(0);
    double v2 = v.getElement(1);

    IMatrix mSymGrad = new IMatrix(4, 2);

    mSymGrad.setElement(0, 0, v1);
    mSymGrad.setElement(1, 1, v2);
    mSymGrad.setElement(2, 0, v2);
    mSymGrad.setElement(2, 1, v1);

    return mSymGrad;

  }

}
