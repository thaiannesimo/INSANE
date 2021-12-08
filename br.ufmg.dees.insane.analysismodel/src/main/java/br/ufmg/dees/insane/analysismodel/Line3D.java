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

import br.ufmg.dees.insane.analysismodel.nonlinear.NonLinearLine3D;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import java.util.ArrayList;

/**
 * A class representing a line analysis model in 3D.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Jamile Fuina
 * @since September 2004, last modified June 2008
 */
public class Line3D extends NonLinearLine3D {

  private static final long serialVersionUID = 1L;

  @Override
  protected int getNdf() {
    return 3;
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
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
  public ArrayList<StringPointValues> getDofLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDofLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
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

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().equals("Dz")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getNumberOfDof(int n) {
    return 3 * n;
  }

  @Override
  public int getDominion() {
    return 3;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(3 * cn.getNumRow(), 3 * cn.getNumRow());
    t.setIdentity();
    return t;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // B = (1/J)^2 * X^T * N'^T * N'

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
    IMatrix b = new IMatrix(1, 3 * d.getNumCol());
    b.mul(xt, aux);

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / (jacobian * jacobian));

    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    // B = (1/J)^2 * U^T * N'^T * N'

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
    IMatrix b = new IMatrix(1, 3 * d.getNumCol());
    b.mul(ut, aux);

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / (jacobian * jacobian));

    return b;
  }

  @Override
  public IMatrix getNonLinearInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    // TODO Auto-generated method stub
    return null;
  }

}