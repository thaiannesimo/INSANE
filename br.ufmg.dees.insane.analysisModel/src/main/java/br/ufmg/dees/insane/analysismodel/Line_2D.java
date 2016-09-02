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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

/**
 * A class representing a line analysis model in 2D.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca, Jamile Fuina
 * @since September 2004, last modified June 2008
 */
public class Line_2D extends Line {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  protected int getNdf() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Line_2D";
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");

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
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getDOFindex(String s, int nDOF) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 2 * n;
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cn) {
    IMatrix t = new IMatrix(2 * cn.getNumRow(), 2 * cn.getNumRow());

    IVector cosines = new IVector(this.getDominion());
    IVector layerCoor = cn.toVectorByColumn();
    IMatrix aux = dl;

    IMatrix derivedShape = new IMatrix(this.getDominion(), layerCoor.getSize());
    derivedShape.add(aux, 0, 0);
    derivedShape.add(aux, 1, cn.getNumRow());
    if (this.getDominion() > 2) {
      derivedShape.add(aux, 2, cn.getNumRow() * 2);
    }
    cosines = derivedShape.mul(layerCoor);

    double scale = Math.sqrt(cosines.getElement(0) * cosines.getElement(0)
        + cosines.getElement(1) * cosines.getElement(1));

    cosines.scale(1 / scale);

    double sin = cosines.getElement(1);
    double cos = cosines.getElement(0);

    // One node transformation matrix
    IMatrix r = new IMatrix(2, 2);
    r.setElement(0, 0, cos);
    r.setElement(0, 1, sin);
    r.setElement(1, 0, -sin);
    r.setElement(1, 1, cos);

    for (int i = 0; i < cn.getNumRow(); i++) {
      r.copySubMatrix(0, 0, 2, 2, 2 * i, 2 * i, t);
    }

    return t;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(1, 2 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 2 * i, d.getElement(0, i));
    }

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / jacobian);

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c,
      IMatrix u) {
    IMatrix b = new IMatrix(1, 2 * d.getNumCol());

    IPoint3d point1 = new IPoint3d(c.getElement(0, 0), c.getElement(0, 1));
    IPoint3d point2 = new IPoint3d(c.getElement(1, 0), c.getElement(1, 1));
    double l = point1.distance(point2);
    double sin0 = (point2.getY() - point1.getY()) / l;
    double cos0 = (point2.getX() - point1.getX()) / l;

    IPoint3d point1b = new IPoint3d(c.getElement(0, 0) + u.getElement(0, 0),
        c.getElement(0, 1) + u.getElement(0, 1));
    IPoint3d point2b = new IPoint3d(c.getElement(1, 0) + u.getElement(1, 0),
        c.getElement(1, 1) + u.getElement(1, 1));
    double l1 = point1b.distance(point2b);
    double sin1 = (point2b.getY() - point1b.getY()) / l1;
    double cos1 = (point2b.getX() - point1b.getX()) / l1;

    double sin2 = sin1 * cos0 - cos1 * sin0;
    double cos2 = cos1 * cos0 + sin1 * sin0;

    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 2 * i, d.getElement(0, i) * (cos2 - 1));
      b.setElement(0, 2 * i + 1, d.getElement(0, i) * sin2);
    }

    double jacobian = this.getJacobianTransformation(d, c);
    b.scale(1 / jacobian);

    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearDualInternalVariablesMatrix(IVector a) {
    IMatrix mat = new IMatrix(2, 2);
    mat.setElement(0, 0, a.getElement(0));
    mat.setElement(1, 1, a.getElement(0));
    return mat;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n,
      IMatrix c) {
    IMatrix b = new IMatrix(2, 2 * d.getNumCol());
    for (int i = 0; i < d.getNumCol(); i++) {
      b.setElement(0, 2 * i, d.getElement(0, i));
      b.setElement(1, 2 * i + 1, d.getElement(0, i));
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
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, ucn);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, ucn);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, ucn, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(-0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

  /** {@inheritDoc} */
  @Override
  public IVector getGreenInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IVector displ = new IVector(u.getNumRow() * u.getNumCol());
    int k = 0;
    for (int i = 0; i < u.getNumRow(); i++) {
      for (int j = 0; j < u.getNumCol(); j++) {
        displ.setElement(k, u.getElement(i, j));
        k++;
      }
    }
    IMatrix t = this.getTransformationMatrix(d, c);
    IMatrix matrixB = this.getInternalVariablesOperator(d, d2, n, c);
    this.modifyInternalVariablesOperator(matrixB, null);
    IMatrix matrixB1 = this.getInternalVariablesOperator(d, d2, n, c, u);
    this.modifyInternalVariablesOperator(matrixB1, null);

    IVector displ2 = t.mul(displ);
    IVector linearIntVar = new IVector(matrixB.getNumRow());
    linearIntVar = matrixB.mul(displ2);
    IVector nonLinearIntVar = new IVector(matrixB.getNumRow());
    nonLinearIntVar = matrixB1.mul(displ2);
    nonLinearIntVar.scale(0.5);
    linearIntVar.add(nonLinearIntVar);

    return linearIntVar;

  }

}
