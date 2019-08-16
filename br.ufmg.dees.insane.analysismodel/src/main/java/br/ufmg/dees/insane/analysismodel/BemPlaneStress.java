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
 * A class representing an BemPlaneStress analysis model.
 * @author Filipe Emanuel, Rodrigo Peixoto.
 * @since August 2011.
 */
public class BemPlaneStress extends BemPlaneElasticity {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy" };
    return dLabels;
  }

  @Override
  public IMatrix getDisplacementGradientTStressMatrix(HashMap<String, Double> matValues) {

    double dE = matValues.get("ELASTICITY");
    double dNu = matValues.get("POISSON");
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambdal = getLambda(dE, dNu);

    IMatrix coefficients = new IMatrix(3, 4);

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

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientTStrainMatrix() {

    IMatrix coefficients = new IMatrix(3, 4);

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

    return coefficients;

  }

  @Override
  public IMatrix getDisplacementGradientNMatrix(IVector n) {

    double dn1 = n.getElement(0);
    double dn2 = n.getElement(1);

    IMatrix coefficients = new IMatrix(2, 3);

    coefficients.setElement(0, 0, dn1);
    coefficients.setElement(0, 1, 0.0);
    coefficients.setElement(0, 2, dn2);

    coefficients.setElement(1, 0, 0.0);
    coefficients.setElement(1, 1, dn2);
    coefficients.setElement(1, 2, dn1);

    return coefficients;

  }

  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);

    // Need to verify the non isotropic modification of the Poisson C.

    double ex = e.getElement(0, 0);
    double vxy = getPoissonCoefficient(e.getElement(0, 1));
    double vxz = getPoissonCoefficient(e.getElement(0, 2));

    double vyx = getPoissonCoefficient(e.getElement(1, 0));
    double ey = e.getElement(1, 1);
    double vyz = getPoissonCoefficient(e.getElement(1, 2));

    double vzx = getPoissonCoefficient(e.getElement(2, 0));
    double vzy = getPoissonCoefficient(e.getElement(2, 1));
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
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    return tensor;
  }

  @Override
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(3);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    // vec.setElement(2, a.getElement(0, 1) * 2.0);
    vec.setElement(2, a.getElement(0, 1));
    return vec;
  }

  @Override
  public IMatrix getActiveDualInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    return tensor;
  }

  @Override
  public IVector getActiveDualInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(3);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1));
    return vec;
  }

  @Override
  public IVector reduceToVector(Tensor tensor) {
    IVector vector = new IVector(3);
    vector.setElement(0, tensor.getElement(0, 0));
    vector.setElement(1, tensor.getElement(1, 1));
    vector.setElement(2, tensor.getElement(0, 1));
    return vector;
  }

  @Override
  public IMatrix getStressRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    double vxy = matValues.getElement(0, 1);

    double dNu = getPoissonCoefficient(vxy);
    double dc1 = 1 / (1 - dNu);
    double n0 = vNormal.getElement(0);
    double n1 = vNormal.getElement(1);

    IMatrix coefficients = new IMatrix(3, 3);

    coefficients.setElement(0, 0, -n1 * n1 * (1 - dc1 * n0 * n0));
    coefficients.setElement(0, 1, -n1 * n1 * (1 - dc1 * n1 * n1));
    coefficients.setElement(0, 2, -2.0 * n1 * n1 * (-dc1 * n0 * n1));

    coefficients.setElement(1, 0, -n0 * n0 * (1 - dc1 * n0 * n0));
    coefficients.setElement(1, 1, -n0 * n0 * (1 - dc1 * n1 * n1));
    coefficients.setElement(1, 2, -2.0 * n0 * n0 * (-dc1 * n0 * n1));

    coefficients.setElement(2, 0, n0 * n1 * (1 - dc1 * n0 * n0));
    coefficients.setElement(2, 1, n0 * n1 * (1 - dc1 * n1 * n1));
    coefficients.setElement(2, 2, 2.0 * n0 * n1 * (-dc1 * n0 * n1));

    return coefficients;

  }

  @Override
  public IMatrix getStrainRecoveryInitialStressTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(3, 3);

    IMatrix miE = getDualInternalVariablesOperator(matValues).inverse();
    IMatrix cSs = getStressRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((miE.mul2(cSs)).add2(miE));

    return coefficients;

  }

  @Override
  public IMatrix getStressRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(3, 3);

    IMatrix mE = getDualInternalVariablesOperator(matValues);
    IMatrix cSs = getStressRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((cSs.mul2(mE)));

    return coefficients;

  }

  @Override
  public IMatrix getStrainRecoveryInitialStrainTerms(IVector vNormal, IMatrix matValues) {

    // (* Yet to review. *)

    IMatrix coefficients = new IMatrix(3, 3);

    IMatrix mE = getDualInternalVariablesOperator(matValues);
    IMatrix cEs = getStrainRecoveryInitialStressTerms(vNormal, matValues);
    coefficients.add((cEs.mul2(mE)));

    return coefficients;

  }

  @Override
  public double getPoissonCoefficient(double dNu) {
    return dNu / (1.0 + dNu);
  }

  @Override
  public double getYoungModulus(double dE, double dNu) {
    return dE * (1.0 - (dNu / (1.0 + dNu)) * (dNu / (1.0 + dNu)));
  }

  @Override
  public double getLambda(double dE, double dNu) {
    double dMi = dE / (2.0 * (1.0 + dNu));
    double dLambda = (dNu * dE) / ((1.0 + dNu) * (1.0 - 2.0 * dNu));
    return (2 * dLambda * dMi) / (dLambda + 2.0 * dMi);
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    double k = 1.0 / (1.0 - vxy * vyx);

    d.setElement(0, 0, k * ex);
    d.setElement(0, 1, k * vxy * ex);
    d.setElement(0, 2, 0.0);
    d.setElement(1, 0, k * vyx * ey);
    d.setElement(1, 1, k * ey);
    d.setElement(1, 2, 0.0);
    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, 2 * gxy);
    return d;
  }

  @Override
  public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
    Tensor s = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    double k = 1.0 / (1.0 - vxy * vyx);

    s.setElement(0, 0, k * ex);
    s.setElement(1, 1, k * vxy * ex);
    s.setElement(3, 3, k * vyx * ey);
    s.setElement(4, 4, k * ey);
    s.setElement(0, 4, gxy);
    s.setElement(1, 3, gxy);
    s.setElement(4, 0, gxy);
    s.setElement(3, 1, gxy);
    return s;
  }

  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(2, 2, (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (a.getElement(0) + a.getElement(1)));
    return tensor;
  }

  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

    // TODO
    // YET TO CHECK!

    // [ l1 m1 n1 ] eigenvector 1
    // eigenVectors = [ l2 m2 n2 ] eigenvector 2
    // [ l3 m3 n3 ] eigenvector 3

    // [ l1*l1 m1*m1 l1*m1 ]
    // transfomation = [ l2*l2 m2*m2 l2*m2 ]
    // [ 2*l1*l2 2*m1*m2 l1*m2+l2*m1 ]

    IMatrix te = new IMatrix(3, 3);
    te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    te.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    te.setElement(0, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

    te.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    te.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    te.setElement(1, 2, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

    te.setElement(2, 0, 2.0 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    te.setElement(2, 1, 2.0 * eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
    te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1) + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    return te;
  }

  @Override
  public IMatrix getCompliance(IMatrix e) {
    IMatrix c = new IMatrix(3, 3);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(0, 1, -vyx / ey);

    c.setElement(1, 0, -vxy / ex);
    c.setElement(1, 1, 1.0 / ey);

    c.setElement(2, 2, 1.0 / (2.0 * gxy));

    return c;
  }

  @Override
  public IMatrix reduceToMatrix(Tensor tensor) {
    IMatrix s = new IMatrix(3, 3);

    s.setElement(0, 0, tensor.getElement(0, 0));
    s.setElement(0, 1, tensor.getElement(1, 1));
    s.setElement(0, 2, tensor.getElement(0, 1));

    s.setElement(1, 0, tensor.getElement(3, 3));
    s.setElement(1, 1, tensor.getElement(4, 4));
    s.setElement(1, 2, tensor.getElement(3, 4));

    s.setElement(2, 0, tensor.getElement(0, 3));
    s.setElement(2, 1, tensor.getElement(1, 4));
    s.setElement(2, 2, tensor.getElement(0, 4) + tensor.getElement(4, 0));

    return s;
  }

  @Override
  public IMatrix getSymmetricPartOfAGradientVectorAsMatrix(IVector v) {

    double v1 = v.getElement(0);
    double v2 = v.getElement(1);

    IMatrix mSymGrad = new IMatrix(3, 2);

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

    IMatrix mSymGrad = new IMatrix(3, 2);

    mSymGrad.setElement(0, 0, v1);
    mSymGrad.setElement(1, 1, v2);
    mSymGrad.setElement(2, 0, v2);
    mSymGrad.setElement(2, 1, v1);

    return mSymGrad;

  }
  
  @Override
  public Tensor getDualInternalVariablesOperatorTensorExpanded(Tensor s) {
    double a = s.getValue(1, 1, 1, 1);
    double b = s.getValue(1, 1, 2, 2);
    double c = s.getValue(1, 2, 1, 2);
    s.setValue(3, 3, 3, 3, a);
    s.setValue(1, 1, 3, 3, b);
    s.setValue(2, 2, 3, 3, b);
    s.setValue(3, 3, 1, 1, b);
    s.setValue(3, 3, 2, 2, b);
    s.setValue(1, 3, 1, 3, c);
    s.setValue(1, 3, 3, 1, c);
    s.setValue(2, 3, 2, 3, c);
    s.setValue(2, 3, 3, 2, c);
    s.setValue(3, 1, 1, 3, c);
    s.setValue(3, 1, 3, 1, c);
    s.setValue(3, 2, 2, 3, c);
    s.setValue(3, 2, 3, 2, c);
    return s;
  }

}