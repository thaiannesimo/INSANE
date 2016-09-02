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
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValueArray;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.scalarfunction.Increment;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing a Beam analysis model of a FrameElement.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina
 * @since September 2003, last modified June 2008
 */
public class Beam extends FrameElmAnalysis {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new Beam.
   */
  public Beam() {
  }

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(2, 4);
    b.setElement(0, 0, d.getElement(1, 0));
    b.setElement(0, 1, d.getElement(2, 0));
    b.setElement(0, 2, d.getElement(4, 0));
    b.setElement(0, 3, d.getElement(5, 0));

    b.setElement(1, 0, d2.getElement(1, 0));
    b.setElement(1, 1, d2.getElement(2, 0));
    b.setElement(1, 2, d2.getElement(4, 0));
    b.setElement(1, 3, d2.getElement(5, 0));
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(2, 2);
    d.setIdentity();
    d.setElement(1, 1, e.getElement(0, 0));
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    e.setElement(1, 1, e.getElement(1, 1) * gps.getInertiaZ());
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    s.setElement(0, 0);
    s.setElement(1, s.getElement(1) * gps.getInertiaZ());
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
    IMatrix n = new IMatrix(2, 4);
    n.setElement(0, 0, n1.getElement(1));
    n.setElement(0, 1, n1.getElement(2));
    n.setElement(0, 2, n1.getElement(4));
    n.setElement(0, 3, n1.getElement(5));
    n.setElement(1, 0, n2.getElement(1, 0));
    n.setElement(1, 1, n2.getElement(2, 0));
    n.setElement(1, 2, n2.getElement(4, 0));
    n.setElement(1, 3, n2.getElement(5, 0));
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 2;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // GAMAy, KAPAz
    String[] dLabels = { "GeneralizedStrains_Gy", "GeneralizedStrains_kz" };
    // String[] dLabels = {"\u03b3y", "\u03baz"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Vy", "GeneralizedStress_Mz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Beam";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix t = new IMatrix(4, 4);
    t.setIdentity();
    return t;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix t = new IMatrix(3, 3);
    t.setIdentity();
    return t;
  }

  /** {@inheritDoc} */
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    return angles;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dy");
    spv.addPointValue("Rz");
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
    if (s.trim().equals("Dy")) {
      return 0;
    } else if (s.trim().equals("Rz")) {
      return 1;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dy") || s.trim().equals("Rz")) {
      b = true;
    }
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDOF(int n) {
    return 2 * n;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalStiffnessMatrix(double[] properties) {
    IMatrix mat = new IMatrix(4, 4);

    double l = properties[0];
    double e = properties[1];
    double iz = properties[6];

    // Setting the value of ei = (E*Iz)
    double ei = e * iz;
    // Setting the value of l3 = l^3 and l2 = l^2
    double l3 = Math.pow(l, 3);
    double l2 = Math.pow(l, 2);

    // Setting the initial value of the upper triangular matrix
    mat.setElement(0, 0, 12.0 / l3);
    mat.setElement(0, 1, 6.0 / l2);
    mat.setElement(0, 2, -12.0 / l3);
    mat.setElement(0, 3, 6.0 / l2);
    mat.setElement(1, 1, 4.0 / l);
    mat.setElement(1, 2, -6.0 / l2);
    mat.setElement(1, 3, 2 / l);
    mat.setElement(2, 2, 12.0 / l3);
    mat.setElement(2, 3, -6.0 / l2);
    mat.setElement(3, 3, 4.0 / l);

    // Multiplying the matrix by the factor EIz
    for (int i = 0; i < 4; i++) {
      for (int j = i; j < 4; j++) {
        mat.setElement(i, j, ei * mat.getElement(i, j));
      }
    }

    // Setting the value of the lower triangular part of the matrix (symmetry)
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < i; j++) {
        mat.setElement(i, j, mat.getElement(j, i));
      }
    }
    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalMassMatrix(double[] properties) {
    IMatrix mat = new IMatrix(4, 4);

    double l = properties[0];
    double a = properties[7];
    double rho = properties[11];

    // Setting the value of factor = (rho*A*L/420)
    double factor = rho * a * l / 420;

    // Setting the initial value of the lower triangular matrix
    mat.setElement(0, 0, 156);

    mat.setElement(1, 0, 22 * l);
    mat.setElement(1, 1, 4 * l * l);

    mat.setElement(2, 0, 54);
    mat.setElement(2, 1, 13 * l);
    mat.setElement(2, 2, 156);

    mat.setElement(3, 0, -13 * l);
    mat.setElement(3, 1, -3 * l * l);
    mat.setElement(3, 2, -22 * l);
    mat.setElement(3, 3, 4 * l * l);

    // Multiplying the matrix by the factor
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j <= i; j++) {
        mat.setElement(i, j, factor * mat.getElement(i, j));
      }
    }

    // Setting the value of the upper triangular part of the matrix (symmetry)
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < i; j++) {
        mat.setElement(j, i, mat.getElement(i, j));
      }
    }

    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalDampingMatrix(double[] properties) {
    IMatrix mat = new IMatrix(4, 4);

    double l = properties[0];
    double a = properties[7];
    double damp = properties[12];

    // Setting the value of factor = (damp*A*L/420)
    double factor = damp * a * l / 420;

    // Setting the initial value of the lower triangular matrix
    mat.setElement(0, 0, 156);

    mat.setElement(1, 0, 22 * l);
    mat.setElement(1, 1, 4 * l * l);

    mat.setElement(2, 0, 54);
    mat.setElement(2, 1, 13 * l);
    mat.setElement(2, 2, 156);

    mat.setElement(3, 0, -13 * l);
    mat.setElement(3, 1, -3 * l * l);
    mat.setElement(3, 2, -22 * l);
    mat.setElement(3, 3, 4 * l * l);

    // Multiplying the matrix by the factor
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j <= i; j++) {
        mat.setElement(i, j, factor * mat.getElement(i, j));
      }
    }

    // Setting the value of the upper triangular part of the matrix (symmetry)
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < i; j++) {
        mat.setElement(j, i, mat.getElement(i, j));
      }
    }

    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix nodalRotationMatrix(double angle1, double angle2) {
    // A Beam element does not accept inclined supports
    IMatrix mat = new IMatrix(4, 4);
    mat.setIdentity();
    return mat;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fy = ifs.getElement(0);
    double mz = ifs.getElement(1) - fy * x;

    // Adding the point loads
    for (int i = 0; i < pfs.size(); i++) {
      PointValues pointForce = pfs.get(i);
      double xP = pointForce.getPoint().getX();
      if (xP < x) {
        fy += pointForce.getDoublePointValue(0);
        mz += pointForce.getDoublePointValue(1);
        mz -= pointForce.getDoublePointValue(0) * (x - xP);
      }
    }

    // Adding the line loads (only linear)
    for (int i = 0; i < lfs.size(); i++) {
      PointValueArray lineForces = lfs.get(i);
      PointValues pointForceA = lineForces.getPointValuesArray().get(0);
      double xA = pointForceA.getPoint().getX();
      if (xA < x) {
        PointValues pointForceB = lineForces.getPointValuesArray().get(1);
        double xB = pointForceB.getPoint().getX();
        double dX = xB - xA;
        if (xB > x) {
          dX = x - xA;
        }

        double dfy = (pointForceB.getDoublePointValue(0) - pointForceA.getDoublePointValue(0)) * dX
            / (xB - xA);
        double dmz = (pointForceB.getDoublePointValue(1) - pointForceA.getDoublePointValue(1)) * dX
            / (xB - xA);
        fy += pointForceA.getDoublePointValue(0) * dX + dfy * dX / 2.0;
        mz += pointForceA.getDoublePointValue(1) * dX + dmz * dX / 2.0;

        double xR = xA + dX / 2.0;
        double xT = xA + (2.0 / 3.0) * dX;
        mz -= pointForceA.getDoublePointValue(0) * dX * (x - xR);
        mz -= dfy * dX / 2.0 * (x - xT);
      }
    }

    IVector f = new IVector(2);
    f.setElement(0, fy);
    f.setElement(1, -mz);
    f.scale(-1.0);
    return f;
  }

  /** {@inheritDoc} */
  @Override
  public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb,
      IVector dn, PointValues da, double[] ps) {
    // forces at section A
    double mzA = -fa.getDoublePointValue(1);

    // forces at section B
    double mzB = -fb.getDoublePointValue(1);

    // displacements at section A
    double dyA = da.getDoublePointValue(0);
    double rzA = da.getDoublePointValue(1);

    // section and material properties
    double e = ps[1];
    double iz = ps[6];

    // incremental displacements
    double dDy = (rzA + ((2 * mzA + mzB) * dx) / (6 * e * iz)) * dx;
    double dRz = ((mzA + mzB) / (2.0 * e * iz)) * dx;

    // Total displacements at section B
    DoublePointValues dB = new DoublePointValues();
    dB.addDoublePointValue(0, dyA + dDy);
    dB.addDoublePointValue(1, rzA + dRz);
    return dB;
  }

  /** {@inheritDoc} */
  @Override
  public Increment getDeformedShape(HashMap<String, ArrayList<IPoint3d>> displacementDiagrams) {
    ArrayList<IPoint3d> dy = (ArrayList<IPoint3d>) displacementDiagrams.get("Dy");
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<IPoint3d> delta = new ArrayList<IPoint3d>();
    for (int i = 0; i < dy.size(); i++) {
      IPoint3d pd = new IPoint3d(0.0, dy.get(i).getY(), 0.0);
      IPoint3d po = new IPoint3d(dy.get(i).getX(), 0.0, 0.0);
      delta.add(pd);
      points.add(po);
    }
    Increment deform = new Increment("DeformedShape", points, delta);

    return deform;
  }
}
