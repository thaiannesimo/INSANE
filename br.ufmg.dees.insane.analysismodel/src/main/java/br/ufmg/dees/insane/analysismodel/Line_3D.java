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

import java.util.ArrayList;

/**
 * A class representing a line analysis model in 3D.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Jamile Fuina
 * @since September 2004, last modified June 2008
 */
public class Line_3D extends Line {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  protected int getNdf() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Line_3D";
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");

    return spv;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("Dz")) {
      return 2;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Dz")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 3 * n;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(3 * cn.getNumRow(), 3 * cn.getNumRow());
    t.setIdentity();
    return t;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // B = (1/J)^2 * X^T * N'^T * N'
    IMatrix b = new IMatrix(1, 3 * d.getNumCol());

    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }

    IMatrix xt = new IMatrix(1, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      xt.setElement(0, 3 * i, c.getElement(i, 0));
      xt.setElement(0, 3 * i + 1, c.getElement(i, 1));
      xt.setElement(0, 3 * i + 2, c.getElement(i, 2));
    }

    IMatrix aux = new IMatrix(3 * d.getNumCol(), 3 * d.getNumCol());
    aux.mulTransposeLeft(derivedN, derivedN);
    b.mul(xt, aux);

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / (jacobian * jacobian));

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    // B = (1/J)^2 * U^T * N'^T * N'
    IMatrix b = new IMatrix(1, 3 * d.getNumCol());

    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    derivedN.setZero();
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }

    IMatrix ut = new IMatrix(1, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      ut.setElement(0, 3 * i, u.getElement(i, 0));
      ut.setElement(0, 3 * i + 1, u.getElement(i, 1));
      ut.setElement(0, 3 * i + 2, u.getElement(i, 2));
    }

    IMatrix aux = new IMatrix(3 * d.getNumCol(), 3 * d.getNumCol());
    aux.mulTransposeLeft(derivedN, derivedN);
    b.mul(ut, aux);

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / (jacobian * jacobian));

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(3, 3);

    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(1, 1, a.getElement(0));
    mat.setElement(2, 2, a.getElement(0));

    return mat;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n,
      IMatrix c) {
    IMatrix b = new IMatrix(3, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 3 * i, d.getElement(0, i));
      b.setElement(1, 3 * i + 1, d.getElement(0, i));
      b.setElement(2, 3 * i + 2, d.getElement(0, i));
    }

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / jacobian);

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    IMatrix ucn = new IMatrix(c.getNumRow(), c.getNumCol());
    ucn.add(c, u);
    IMatrix displ = new IMatrix(u.getNumRow() * u.getNumCol(), 1);
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, 0, u.getElement(i, j));
        k++;
      }
    }

    // Linear Fraction
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);

    IMatrix displ2 = new IMatrix(t.getNumRow(), displ.getNumCol());
    displ2.mul(t, displ);
    IMatrix linearIntVar = new IMatrix(matrixB.getNumRow(), 1);
    linearIntVar.mul(matrixB, displ2);

    // Non-Linear Fraction
    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    derivedN.setZero();
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }
    double jacobian = this.getJacobianTransformation(d, c);
    derivedN.scale(1 / jacobian);
    derivedN.mul(displ2);

    IMatrix aux1 = new IMatrix(1, 1);
    aux1.mulTransposeLeft(derivedN, derivedN);

    IVector nonLinearIntVar = new IVector(1);
    nonLinearIntVar.setElement(0, aux1.getElement(0, 0));
    nonLinearIntVar.scale(-0.5);
    nonLinearIntVar.setElement(0, nonLinearIntVar.getElement(0) + linearIntVar.getElement(0, 0));

    return nonLinearIntVar;

  }

  /** {@inheritDoc} */
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IMatrix displ = new IMatrix(u.getNumRow() * u.getNumCol(), 1);
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, 0, u.getElement(i, j));
        k++;
      }
    }

    // Linear Fraction
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);

    IMatrix displ2 = new IMatrix(t.getNumRow(), displ.getNumCol());
    displ2.mul(t, displ);
    IMatrix linearIntVar = new IMatrix(matrixB.getNumRow(), 1);
    linearIntVar.mul(matrixB, displ2);

    // Non-Linear Fraction
    IMatrix derivedN = new IMatrix(3, 3 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      derivedN.setElement(0, 3 * i, d.getElement(0, i));
      derivedN.setElement(1, 3 * i + 1, d.getElement(0, i));
      derivedN.setElement(2, 3 * i + 2, d.getElement(0, i));
    }
    double jacobian = this.getJacobianTransformation(d, c);
    derivedN.scale(1 / jacobian);
    derivedN.mul(displ2);

    IMatrix aux1 = new IMatrix(1, 1);
    aux1.mulTransposeLeft(derivedN, derivedN);

    IVector nonLinearIntVar = new IVector(1);
    nonLinearIntVar.setElement(0, aux1.getElement(0, 0));
    nonLinearIntVar.scale(0.5);
    nonLinearIntVar.setElement(0, nonLinearIntVar.getElement(0) + linearIntVar.getElement(0, 0));

    return nonLinearIntVar;

  }

}
