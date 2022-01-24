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

import br.ufmg.dees.insane.analysismodel.nonlinear.NonLinearPlane;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import java.io.Serializable;

/**
 * A class representing PlaneStress.
 * @author Jamile Fuina, Samuel Penna
 * @since 05/05/2005
 */
public class PlaneStress extends NonLinearPlane implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a Plane Stress Analysis Model.
   */
  public PlaneStress() {
    super();
  }

  @Override
  public String getLabel() {
    return "PlaneStress";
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
    c.setElement(2, 2, 1.0 / gxy);

    return c;
  }

  @Override
  public Tensor getComplianceTensor(IMatrix e) {
    Tensor c = new Tensor(4);

    double ex = e.getElement(0, 0);
    double vxy = e.getElement(0, 1);

    double vyx = e.getElement(1, 0);
    double ey = e.getElement(1, 1);

    double gxy = e.getElement(3, 3);

    c.setElement(0, 0, 1.0 / ex);
    c.setElement(1, 1, -vyx / ey);
    c.setElement(3, 3, -vxy / ex);
    c.setElement(4, 4, 1.0 / ey);
    c.setElement(0, 4, 1.0 / gxy);
    c.setElement(1, 3, 1.0 / gxy);
    c.setElement(3, 1, 1.0 / gxy);
    c.setElement(4, 0, 1.0 / gxy);

    return c;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);

    double ex = e.getElement(0, 0); // Material.ELASTICITY
    double vxy = e.getElement(0, 1); // Material.POISSON
    double vyx = e.getElement(1, 0); // Material.POISSON
    double ey = e.getElement(1, 1); // Material.ELASTICITY
    double gxy = e.getElement(3, 3); // this.getShearModulus

    double k = 1.0 / (1.0 - vxy * vyx);
    d.setElement(0, 0, k * ex);
    d.setElement(0, 1, k * vxy * ex);
    d.setElement(0, 2, 0.0);
    d.setElement(1, 0, k * vyx * ey);
    d.setElement(1, 1, k * ey);
    d.setElement(1, 2, 0.0);
    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, k * (1.0 - vxy * vyx) * gxy);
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
    s.setElement(2, 2, tensor.getElement(0, 4));

    return s;
  }

  @Override
  public Tensor expandToTensor(IMatrix a) {
    Tensor s = new Tensor(4);

    s.setElement(0, 0, a.getElement(0, 0));
    s.setElement(1, 1, a.getElement(0, 1));
    s.setElement(0, 1, a.getElement(0, 2));
    s.setElement(1, 0, a.getElement(0, 2));

    s.setElement(3, 3, a.getElement(1, 0));
    s.setElement(4, 4, a.getElement(1, 1));
    s.setElement(3, 4, a.getElement(1, 2));
    s.setElement(3, 4, a.getElement(2, 1));

    s.setElement(0, 3, a.getElement(2, 0));
    s.setElement(1, 4, a.getElement(2, 1));
    s.setElement(0, 4, a.getElement(2, 2));
    s.setElement(1, 3, a.getElement(2, 1));
    
    s.setElement(3, 0, a.getElement(2, 0));
    s.setElement(3, 1, a.getElement(2, 1));
    s.setElement(4, 1, a.getElement(2, 1));
    s.setElement(4, 0, a.getElement(2, 2));

    return s;
  }

  @Override
  public IMatrix getStrainTransformationMatrix(double angle) {

    // [ c*c s*s s*c ]
    // transformation = [ s*s c*c -s*c ]
    // [ -2*s*c 2*s*c c*c-s*s ]

    double c = Math.cos(angle);
    double s = Math.sin(angle);

    if (Math.abs(c) < Plane.ZERO) {
      c = 0.0;
    }
    if (Math.abs(s) < Plane.ZERO) {
      s = 0.0;
    }

    IMatrix te = new IMatrix(3, 3);
    te.setElement(0, 0, c * c);
    te.setElement(0, 1, s * s);
    te.setElement(0, 2, s * c);

    te.setElement(1, 0, s * s);
    te.setElement(1, 1, c * c);
    te.setElement(1, 2, -s * c);

    te.setElement(2, 0, -2 * c * s);
    te.setElement(2, 1, 2 * c * s);
    te.setElement(2, 2, c * c - s * s);

    return te;
  }

  @Override
  public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    tensor.setElement(2, 2, (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (a.getElement(0) + a.getElement(1)));
    return tensor;
  }

  @Override
  public IMatrix getDualInternalVariablesTensor(IVector a, IMatrix b) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2));
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    return tensor;
  }

  @Override
  public IVector expandVector(IVector a) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(3, a.getElement(2));
    return vector;
  }

  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    return tensor;
  }
  
  @Override
  public IMatrix getActiveGradDeformationTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, 1.0 + a.getElement(0));
    tensor.setElement(0, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2));
    tensor.setElement(1, 1, 1.0 + a.getElement(3));
    tensor.setElement(2, 2, 1.0);
    
  /*  double aux1 = tensor.getElement(0, 0) * tensor.getElement(1, 1) * tensor.getElement(2, 2);
    double aux2 = tensor.getElement(1, 0) * tensor.getElement(0, 1) * tensor.getElement(2, 2);
    double J = Math.pow(aux1 - aux2, -1.0 / 3.0);
    tensor.scale(J);*/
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
  public IVector getActiveInternalVariablesVector(IMatrix a) {
    IVector vec = new IVector(3);
    vec.setElement(0, a.getElement(0, 0));
    vec.setElement(1, a.getElement(1, 1));
    vec.setElement(2, a.getElement(0, 1) * 2.0);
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
  public IVector getInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(2, (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (a.getElement(0, 0) + a.getElement(1, 1)));
    vector.setElement(3, a.getElement(0, 1) * 2.0);
    return vector;
  }

  @Override
  public IVector getDualInternalVariablesVector(IMatrix a, IMatrix b) {
    IVector vector = new IVector(6);
    vector.setElement(0, a.getElement(0, 0));
    vector.setElement(1, a.getElement(1, 1));
    vector.setElement(3, a.getElement(0, 1));
    return vector;
  }

  @Override
  public IVector reducedVector(IVector a) {
    IVector vector = new IVector(3);
    vector.setElement(0, a.getElement(0));
    vector.setElement(1, a.getElement(1));
    vector.setElement(2, a.getElement(3));
    return vector;
  }

  @Override
  public IMatrix expandMatrix(IMatrix a) {
    IMatrix tensor = new IMatrix(6, 6);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(0, 3, a.getElement(0, 2));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(1, 3, a.getElement(1, 2));
    tensor.setElement(3, 0, a.getElement(2, 0));
    tensor.setElement(3, 1, a.getElement(2, 1));
    tensor.setElement(3, 3, a.getElement(2, 2));
    return tensor;
  }

  @Override
  public IMatrix reducedMatrix(IMatrix a) {
    IMatrix tensor = new IMatrix(3, 3);

    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(0, 2, a.getElement(0, 3));

    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(1, 2, a.getElement(1, 3));

    tensor.setElement(2, 0, a.getElement(3, 0));
    tensor.setElement(2, 1, a.getElement(3, 1));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  @Override
  public IMatrix expandDualInternalVariablesOperator(IMatrix a) {
    IMatrix tensor = new IMatrix(6, 6);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(3, 3, a.getElement(2, 2));
    return tensor;
  }

  @Override
  public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0, 0));
    tensor.setElement(0, 1, a.getElement(0, 1));
    tensor.setElement(1, 0, a.getElement(1, 0));
    tensor.setElement(1, 1, a.getElement(1, 1));
    tensor.setElement(2, 2, a.getElement(3, 3));
    return tensor;
  }

  @Override
  public IVector getDeviatoricDualInternalVariable(IVector s) {
    IVector deviatoric = new IVector(4);
    double p = (s.getElement(0) + s.getElement(1)) / 3.0;
    deviatoric.setElement(0, s.getElement(0) - p);
    deviatoric.setElement(1, s.getElement(1) - p);
    deviatoric.setElement(2, s.getElement(2));
    deviatoric.setElement(3, -p);
    return deviatoric;
  }

  @Override
  public IVector getDeviatoricInternalVariables(IVector e, IMatrix b) {
    IVector deviatoric = new IVector(4);
    double p = (e.getElement(0) + e.getElement(1) + (-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (e.getElement(0) + e.getElement(1))) / 3.0;
    deviatoric.setElement(0, e.getElement(0) - p);
    deviatoric.setElement(1, e.getElement(1) - p);
    deviatoric.setElement(2, e.getElement(2));
    deviatoric.setElement(3, ((-b.getElement(2, 0) / (1.0 - b.getElement(2, 0))) * (e.getElement(0) + e.getElement(1))) - p);
    return deviatoric;
  }

  /**
   * Returns the Lame's First Parameter for EPT.
   * @param e elastic modulus
   * @param v Poisson
   * @return Lame's First Parameter
   */
  public double getLamesFirstParameter(double e, double v) {
    double k = (e * v) / (1.0 - v * v);
    return k;
  }

  @Override
  public double getJ2(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double j2 = (dev.getElement(0) * dev.getElement(0) + dev.getElement(1) * dev.getElement(1) + dev.getElement(3) * dev.getElement(3)) / 2.0 + dev.getElement(2) * dev.getElement(2);
    return j2;
  }

  @Override
  public IVector getdJ2dSig(IVector s) {
    IVector derivate = new IVector(3);
    derivate.setElement(0, (2.0 * s.getElement(0) - s.getElement(1)) / 3.0);
    derivate.setElement(1, (2.0 * s.getElement(1) - s.getElement(0)) / 3.0);
    derivate.setElement(2, (2.0 * s.getElement(2)));
    return derivate;
  }

  @Override
  public double getJ3(IVector s) {
    IVector dev = this.getDeviatoricDualInternalVariable(s);
    double j3 = dev.getElement(0) * dev.getElement(1) * dev.getElement(2) - dev.getElement(3) * dev.getElement(3) * dev.getElement(2);
    return j3;
  }

  @Override
  public IVector getdJ3dSig(IVector s) {
    IVector derivate = new IVector(3);
    double dJ3dsx = ((1.0 / 9.0) * (-2.0 * s.getElement(0) * s.getElement(1) - s.getElement(1) * s.getElement(1) + 2.0 * s.getElement(0) * s.getElement(0)))
        + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
    double dJ3dsy = ((1.0 / 9.0) * (-2.0 * s.getElement(0) * s.getElement(1) - s.getElement(0) * s.getElement(0) + 2.0 * s.getElement(1) * s.getElement(1)))
        + ((1.0 / 3.0) * (s.getElement(2) * s.getElement(2)));
    double dJ3dsxy = ((2.0 / 3.0) * s.getElement(2) * (s.getElement(0) + s.getElement(1)));
    derivate.setElement(0, dJ3dsx);
    derivate.setElement(1, dJ3dsy);
    derivate.setElement(2, dJ3dsxy);
    return derivate;
  }

  @Override
  public double getI1(IVector s) {
    return (s.getElement(0) + s.getElement(1));
  }

  @Override
  public IVector getdI1dSig(IVector s) {
    IVector derivate = new IVector(2);
    derivate.setElement(0, 1.0);
    derivate.setElement(1, 1.0);
    return derivate;
  }

  @Override
  public double getI2(IVector s) {
    return (s.getElement(0) * s.getElement(1) - s.getElement(2) * s.getElement(2));
  }

  @Override
  public IVector getdI2dSig(IVector s) {
    IVector derivate = new IVector(3);
    derivate.setElement(0, s.getElement(1));
    derivate.setElement(1, s.getElement(0));
    derivate.setElement(2, -2.0 * s.getElement(2));
    return derivate;
  }

  @Override
  public double getI3(IVector s) {
    return 0.0;
  }

  @Override
  public IVector getdI3dSig(IVector s) {
    return null;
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
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      b.setElement(2, (2 * i), dG.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
    }
    return b;
  }
  
  @Override
  public IMatrix getFsInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(4, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
      b.setElement(3, (2 * i), dG.getElement(1, i));
  
    }
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (2 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);

    IMatrix l = new IMatrix(2, 2);
    l.mul(dG, u);
    l.transpose();

    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 0));
      b.setElement(1, 2 * i, dG.getElement(1, i) * l.getElement(0, 1));
      b.setElement(1, 2 * i + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(2, 2 * i, dG.getElement(0, i) * l.getElement(0, 1) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(2, 2 * i + 1, dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(1, 0));
    }
    return b;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy" };
    // String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy", "\u03b5zz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy" };
    // String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz" };
    return dLabels;
  }

  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(4, 4);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(0, 1, a.getElement(2));
    mat.setElement(1, 1, a.getElement(1));
    mat.setElement(1, 0, a.getElement(2));
    mat.setElement(2, 2, a.getElement(0));
    mat.setElement(2, 3, a.getElement(2));
    mat.setElement(3, 3, a.getElement(1));
    mat.setElement(3, 2, a.getElement(2));
    return mat;
  }

  @Override
  public BooleanPointValues getTemperatureAffectedInternalVariables() {
    BooleanPointValues temperatureAffectedInternalVariables = new BooleanPointValues();
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(true);
    temperatureAffectedInternalVariables.addPointValue(false);
    return temperatureAffectedInternalVariables;
  }

  @Override
  public IMatrix getNonLinearInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    return null;
  }

}