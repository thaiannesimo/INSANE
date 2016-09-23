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
 * A class representing a PlaneTruss analysis model of a FrameElement.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina
 * @since September 2003, last modified June 2008
 */
public class Grid extends FrameElmAnalysis {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public int getDominion() {
    return 3;
  }

  /**
   * Constructs a new Grid.
   */
  public Grid() {
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix b = new IMatrix(3, 6);
    b.setElement(0, 0, d.getElement(1, 0));
    b.setElement(0, 2, d.getElement(2, 0));
    b.setElement(0, 3, d.getElement(4, 0));
    b.setElement(0, 5, d.getElement(5, 0));

    b.setElement(1, 1, d.getElement(0, 0));
    b.setElement(1, 4, d.getElement(3, 0));

    b.setElement(2, 0, d2.getElement(1, 0));
    b.setElement(2, 2, d2.getElement(2, 0));
    b.setElement(2, 3, d2.getElement(4, 0));
    b.setElement(2, 5, d2.getElement(5, 0));
    return b;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(3, 3);
    d.setElement(1, 1, e.getElement(3, 3));
    d.setElement(2, 2, e.getElement(0, 0));
    return d;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    e.setElement(1, 1, e.getElement(1, 1) * gps.getInertiaX());
    e.setElement(2, 2, e.getElement(2, 2) * gps.getInertiaZ());
    return e;
  }

  /** {@inheritDoc} */
  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    s.setElement(0, 0);
    s.setElement(1, s.getElement(1) * gps.getInertiaX());
    s.setElement(2, s.getElement(2) * gps.getInertiaZ());
    return s;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getStateVariablesOperator(IMatrix n2, IVector n1, IMatrix c) {
    IMatrix n = new IMatrix(3, 6);
    n.setElement(0, 0, n1.getElement(1));
    n.setElement(0, 2, n1.getElement(2));
    n.setElement(0, 3, n1.getElement(4));
    n.setElement(0, 5, n1.getElement(5));
    n.setElement(1, 1, n1.getElement(0));
    n.setElement(1, 4, n1.getElement(3));
    n.setElement(2, 0, n2.getElement(1, 0));
    n.setElement(2, 2, n2.getElement(2, 0));
    n.setElement(2, 3, n2.getElement(4, 0));
    n.setElement(2, 5, n2.getElement(5, 0));
    return (n);
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public int getNumberOfDualInternalVariables() {
    return 3;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getInternalVariablesLabels() {
    // GAMAy, PSIx, KAPAz
    String[] dLabels = { "GeneralizedStrain_gy", "GeneralizedStrain_kx", "GeneralizedStrain_kz" };
    // String[] dLabels = {"\u03b3y", "\u03c8x", "\u03baz"};
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "GeneralizedStress_Vy", "GeneralizedStress_Tx", "GeneralizedStress_Mz" };
    return dLabels;
  }

  /** {@inheritDoc} */
  @Override
  public String getLabel() {
    return "Grid";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {

    // Calculating element length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(6, 6);
    t.setElement(0, 0, 1.0);
    t.setElement(1, 1, cos);
    t.setElement(1, 2, sin);
    t.setElement(2, 1, -sin);
    t.setElement(2, 2, cos);
    t.setElement(3, 3, 1.0);
    t.setElement(4, 4, cos);
    t.setElement(4, 5, sin);
    t.setElement(5, 4, -sin);
    t.setElement(5, 5, cos);

    return t;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    // Calculating element length, cx, cy, cz and cxz
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double cx = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;
    double cy = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cz = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
    double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    // Setting the value of the matrix for a non-vertical element
    if (cy != 1 && cy != -1) {
      t.setElement(0, 0, cx);
      t.setElement(0, 1, cy);
      t.setElement(0, 2, cz);
      t.setElement(1, 0, -cx * cy / cxz);
      t.setElement(1, 1, cxz);
      t.setElement(1, 2, -cy * cz / cxz);
      t.setElement(2, 0, -cz / cxz);
      t.setElement(2, 2, cx / cxz);

      // Setting the value of the matrix for a vertical element
    } else {
      t.setElement(0, 1, cy);
      t.setElement(1, 0, -cy);
      t.setElement(2, 2, 1);
    }

    return t;
  }

  // /** {@inheritDoc} */
  // @Override
  // public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
  // //Calculating element length, cos and sin
  // IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
  // IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
  // double l = point1.distance(point2);
  // double sin = (cN.getElement(1, 2) - cN.getElement(0, 2)) / l;
  // double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;
  //
  // //"Default" transformation matrix
  // IMatrix t = new IMatrix(3, 3);
  // t.setElement(1, 1, cos);
  // t.setElement(1, 2, sin);
  // t.setElement(2, 1, -sin);
  // t.setElement(2, 2, cos);
  // t.setElement(0, 0, 1.0);
  //
  // return t;
  // }

  /** {@inheritDoc} */
  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    // Calculating element length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    // double l = point1.distance(point2);
    double vx = point2.getX() - point1.getX();
    double vy = point2.getY() - point1.getY();
    double vz = point2.getZ() - point1.getZ();

    double tol = 0.0000001;
    if (Math.abs(vx) < tol) {
      vx = 0.0;
    }
    if (Math.abs(vy) < tol) {
      vy = 0.0;
    }
    if (Math.abs(vz) < tol) {
      vz = 0.0;
    }

    angles[0] = 0;
    if (vz > 0.0 && vx < 0.0) {
      angles[1] = Math.PI + Math.atan(Math.abs(vz / vx));
    } else if (vz < 0.0 && vx < 0.0) {
      angles[1] = (Math.PI / 2.0) + Math.atan(Math.abs(vz / vx));
    } else if (vz < 0.0 && vx > 0.0) {
      angles[1] = Math.atan(Math.abs(vz / vx));
    } else if (vx > 0.0 && vz == 0.0) {
      angles[1] = 0.0;
    } else if (vx < 0.0 && vz == 0.0) {
      angles[1] = Math.PI;
    } else if (vz < 0.0 && vx == 0.0) {
      angles[1] = (Math.PI / 2.0);
    } else if (vz > 0.0 && vx == 0.0) {
      angles[1] = 3.0 * (Math.PI / 2.0);
    } else {
      angles[1] = 3.0 * (Math.PI / 2.0) + Math.atan(vx / vz);
    }
    angles[2] = 0;

    return angles;
  }

  /** {@inheritDoc} */
  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dy");
    spv.addPointValue("Rx");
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
    } else if (s.trim().equals("Rx")) {
      return 1;
    } else if (s.trim().equals("Rz")) {
      return 2;
    } else {
      return -1;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dy") || s.trim().equals("Rx") || s.trim().equals("Rz")) {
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
  public IMatrix getLocalStiffnessMatrix(double[] properties) {
    IMatrix mat = new IMatrix(6, 6);

    double l = properties[0];
    double e = properties[1];
    double g = properties[2];
    double ix = properties[4];
    double iz = properties[6];

    // Setting the value of gj = (G*Ix)
    double gj = g * ix;
    // Setting the value of ei = (E*Iz)
    double ei = e * iz;
    // Setting the value of l3 = l^3 and l2 = l^2
    double l3 = Math.pow(l, 3);
    double l2 = Math.pow(l, 2);

    // Setting the value of the upper triangular part of the matrix
    mat.setElement(0, 0, 12 * ei / l3);
    mat.setElement(0, 2, 6 * ei / l2);
    mat.setElement(0, 3, -12 * ei / l3);
    mat.setElement(0, 5, 6 * ei / l2);
    mat.setElement(1, 1, gj / l);
    mat.setElement(1, 4, -gj / l);
    mat.setElement(2, 2, 4 * ei / l);
    mat.setElement(2, 3, -6 * ei / l2);
    mat.setElement(2, 5, 2 * ei / l);
    mat.setElement(3, 3, 12 * ei / l3);
    mat.setElement(3, 5, -6 * ei / l2);
    mat.setElement(4, 4, gj / l);
    mat.setElement(5, 5, 4 * ei / l);

    // Setting the value of the lower triangular part of the matrix (symmetry)
    for (int i = 0; i < 6; i++) {
      for (int k = 0; k < i; k++) {
        mat.setElement(i, k, mat.getElement(k, i));
      }
    }

    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalMassMatrix(double[] properties) {
    IMatrix mat = new IMatrix(6, 6);

    double l = properties[0];
    double ix = properties[4];
    double a = properties[7];
    double rho = properties[11];

    double rg = ix / a;

    // Setting the value of factor = (rho*A*L/420)
    double factor = rho * a * l / 420;

    // Setting the initial value of the lower triangular matrix
    mat.setElement(0, 0, 156);

    mat.setElement(1, 1, 140 * rg);

    mat.setElement(2, 0, -22 * l);
    mat.setElement(2, 2, 4 * l * l);

    mat.setElement(3, 0, 54);
    mat.setElement(3, 2, -13 * l);
    mat.setElement(3, 3, 156);

    mat.setElement(4, 1, 70 * rg);
    mat.setElement(4, 4, 140 * rg);

    mat.setElement(5, 0, 13 * l);
    mat.setElement(5, 2, -3 * l * l);
    mat.setElement(5, 3, 22 * l);
    mat.setElement(5, 5, 4 * l * l);

    // Multiplying the matrix by the factor
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j <= i; j++) {
        mat.setElement(i, j, factor * mat.getElement(i, j));
      }
    }

    // Setting the value of the upper triangular part of the matrix (symmetry)
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < i; j++) {
        mat.setElement(j, i, mat.getElement(i, j));
      }
    }

    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalDampingMatrix(double[] properties) {
    IMatrix mat = new IMatrix(6, 6);

    double l = properties[0];
    double ix = properties[4];
    double a = properties[7];
    double damp = properties[12];

    double rg = ix / a;

    // Setting the value of factor = (damp*A*L/420)
    double factor = damp * a * l / 420;

    // Setting the initial value of the lower triangular matrix
    mat.setElement(0, 0, 156);

    mat.setElement(1, 1, 140 * rg);

    mat.setElement(2, 0, -22 * l);
    mat.setElement(2, 2, 4 * l * l);

    mat.setElement(3, 0, 54);
    mat.setElement(3, 2, -13 * l);
    mat.setElement(3, 3, 156);

    mat.setElement(4, 1, 70 * rg);
    mat.setElement(4, 4, 140 * rg);

    mat.setElement(5, 0, 13 * l);
    mat.setElement(5, 2, -3 * l * l);
    mat.setElement(5, 3, 22 * l);
    mat.setElement(5, 5, 4 * l * l);

    // Multiplying the matrix by the factor
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j <= i; j++) {
        mat.setElement(i, j, factor * mat.getElement(i, j));
      }
    }

    // Setting the value of the upper triangular part of the matrix (symmetry)
    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < i; j++) {
        mat.setElement(j, i, mat.getElement(i, j));
      }
    }

    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix nodalRotationMatrix(double angle1, double angle2) {
    IMatrix mat = new IMatrix(6, 6);
    mat.setIdentity();
    double ia = angle1 * Math.PI / 180;
    double fa = angle2 * Math.PI / 180;
    mat.setElement(1, 1, Math.cos(ia));
    mat.setElement(1, 2, Math.sin(ia));
    mat.setElement(2, 1, -Math.sin(ia));
    mat.setElement(2, 2, Math.cos(ia));
    mat.setElement(4, 4, Math.cos(fa));
    mat.setElement(4, 5, Math.sin(fa));
    mat.setElement(5, 4, -Math.sin(fa));
    mat.setElement(5, 5, Math.cos(fa));
    return (mat);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getLocalSectionForces(double x, IVector ifs, ArrayList<PointValues> pfs,
      ArrayList<PointValueArray> lfs) {
    // Adding the initial node forces
    double fy = ifs.getElement(0);
    double mx = ifs.getElement(1);
    double mz = ifs.getElement(2) - fy * x;

    // Adding the point loads
    for (int i = 0; i < pfs.size(); i++) {
      PointValues pointForce = pfs.get(i);
      double xP = pointForce.getPoint().getX();
      if (xP < x) {
        fy += pointForce.getDoublePointValue(0);
        mx += pointForce.getDoublePointValue(1);
        mz += pointForce.getDoublePointValue(2);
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
        double dmx = (pointForceB.getDoublePointValue(1) - pointForceA.getDoublePointValue(1)) * dX
            / (xB - xA);
        double dmz = (pointForceB.getDoublePointValue(2) - pointForceA.getDoublePointValue(2)) * dX
            / (xB - xA);
        fy += pointForceA.getDoublePointValue(0) * dX + dfy * dX / 2.0;
        mx += pointForceA.getDoublePointValue(1) * dX + dmx * dX / 2.0;
        mz += pointForceA.getDoublePointValue(2) * dX + dmz * dX / 2.0;

        double xR = xA + dX / 2.0;
        double xT = xA + (2.0 / 3.0) * dX;
        mz -= pointForceA.getDoublePointValue(0) * dX * (x - xR);
        mz -= dfy * dX / 2.0 * (x - xT);
      }
    }

    IVector f = new IVector(3);
    f.setElement(0, fy);
    f.setElement(1, mx);
    f.setElement(2, -mz);
    f.scale(-1.0);
    return f;
  }

  /** {@inheritDoc} */
  @Override
  public PointValues getLocalSectionDisplacements(double dx, PointValues fa, PointValues fb,
      IVector dn, PointValues da, double[] ps) {
    // forces at section A
    double mxA = fa.getDoublePointValue(1);
    double mzA = -fa.getDoublePointValue(2);

    // forces at section B
    double mxB = fb.getDoublePointValue(1);
    double mzB = -fb.getDoublePointValue(2);

    // displacements at section A
    double dyA = da.getDoublePointValue(0);
    double rxA = da.getDoublePointValue(1);
    double rzA = da.getDoublePointValue(2);

    // section and material properties
    double e = ps[1];
    double g = ps[2];
    double ix = ps[4];
    double iz = ps[6];

    // incremental displacements
    double dDy = (rzA + ((2 * mzA + mzB) * dx) / (6 * e * iz)) * dx;
    double dRx = ((mxA + mxB) / (2.0 * g * ix)) * dx;
    double dRz = ((mzA + mzB) / (2.0 * e * iz)) * dx;

    // Total displacements at section B
    DoublePointValues dB = new DoublePointValues();
    dB.addDoublePointValue(0, dyA + dDy);
    dB.addDoublePointValue(1, rxA + dRx);
    dB.addDoublePointValue(2, rzA + dRz);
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
