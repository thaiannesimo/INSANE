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
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

/**
 * A class representing Plane.
 * 
 * @author Jamile Fuina
 * @since 05/05/2005
 */
public abstract class Plane extends AnalysisModel {

  private static final long serialVersionUID = 1L;

  protected static final double ZERO = 0.000000001;

  /**
   * Constructs a Plane Analysis Model.
   */
  public Plane() {
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 2; j++) {
        matrixN.setElement(j, (2 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cN, GeometricProperties gps) {
    return (gps.getThickness());
  }

  @Override
  public int getDominion() {
    return 2;
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    return e;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    return s;
  }

  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /**
   * completar.
   * 
   * @param e completar
   * @param b completar
   * @return completar
   */
  public IVector getDeviatoricInternalVariables(IVector e, IMatrix b) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    double detJ = jacobian.determinantLU();
    return detJ;
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * 
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, -1.0 * a.getElement(1, 0));
    b.setElement(1, 0, -1.0 * a.getElement(0, 1));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLU());
    return b;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(cN.getNumRow() * 2, cN.getNumRow() * 2);
    transf.setIdentity();
    return transf;
  }

  @Override
  public IVector getPrincipalValues(IVector s) {
    double ex = s.getElement(0);
    double ey = s.getElement(1);
    double exy = s.getElement(2) * 0.5;

    double em = (ex + ey) * 0.5;

    double p1 = Math.pow((ex - ey) * 0.5, 2);
    double p2 = exy * exy;
    double rr = Math.sqrt(p1 + p2);

    double e1 = em + rr;
    double e2 = em - rr;

    double[] r = new double[3];
    r[0] = e1;
    r[1] = e2;
    r[2] = 0.0;
    IVector res = new IVector(r);

    return res;
  }

  @Override
  public double getPrincipalDirection(IVector s) {
	  	double ex = s.getElement(0);
	    double ey = s.getElement(1);
	    double exy = s.getElement(2);
	    double angle = 0.0;
	    double delta = (ex - ey)/2;
	    double tg = exy/delta;
	    angle = 0.5 * Math.atan(tg);
	    
	    //4th quadrant
	    if (angle < 0) {
	    	angle = angle + 2 * Math.PI;
	    }
	    
	    double sigmaMed = (ex + ey)/2;
	    double sigma1 = sigmaMed + Math.sqrt(delta * delta + exy * exy);
	    double tol = 1e-6;
	    double sigmaX = sigmaMed + delta * Math.cos(2 * angle) + exy * Math.sin(2 * angle);
	    // Principal values are on first or third quadrants
	    
	    if (!(Math.abs(sigmaX - sigma1) < tol) && angle < Math.PI) {
	    	angle += Math.PI/2;
	    } else if (!(Math.abs(sigmaX - sigma1) < tol) && angle > Math.PI) {
	    	angle -= Math.PI/2;
	    }
	    
	    return angle;
}
  @Override
  public double getOrthogonalToPrincipalDirection(IVector s) {
	  	double ex = s.getElement(0);
	    double ey = s.getElement(1);
	    double exy = s.getElement(2);
	    double angle = 0.0;
	    double delta = (ex - ey)/2;
	    double tg = exy/delta;
	    angle = 0.5 * Math.atan(tg);
	    
	    double sigmaMed = (ex + ey)/2;
	    double sigma1 = sigmaMed + Math.sqrt(delta * delta + exy * exy);
	    double tol = 1e-6;
	    double sigmaX = sigmaMed + delta * Math.cos(2 * angle) + exy * Math.sin(2 * angle);
	    // Principal values are on first or third quadrants
	    
	    if (Math.abs(sigmaX - sigma1) < tol) {
//	    	if (!isForthQuadrant) {
	    		angle += Math.PI/2;
//	    	} else {
//	    		angle -= Math.PI/2;
//	    	}
	    } 
	    
	    return angle;
}

  @Override
  public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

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
    te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1)
        + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    return te;
  }

  @Override
  public IMatrix getStressTransformationMatrix(IMatrix eigenVectors) {

    // [ l1*l1 m1*m1 l1*m1 ]
    // eigenvectors = [ l2*l2 m2*m2 l2*m2 ]
    // [ 2*l1*l2 2*m1*m2 l1*m2+l2*m1 ]

    IMatrix ts = new IMatrix(3, 3);
    ts.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
    ts.setElement(0, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
    ts.setElement(0, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));

    ts.setElement(1, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
    ts.setElement(1, 1, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
    ts.setElement(1, 2, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));

    ts.setElement(2, 0, 2 * eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
    ts.setElement(2, 1, 2 * eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));
    ts.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1)
        + eigenVectors.getElement(1, 0) * eigenVectors.getElement(0, 1));

    ts.transpose();
    return ts;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  /**
   * Returns the rotation matrix of an edge in a frame in the space.
   * 
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The rotation matrix of an edge for the type of AnalysisModel.
   */
  public IMatrix getEdgeRotationMatrix(IMatrix cN) {
    // Calculating element length, cos and sin
    IPoint3d point1 = new IPoint3d(cN.getElement(0, 0), cN.getElement(0, 1), cN.getElement(0, 2));
    IPoint3d point2 = new IPoint3d(cN.getElement(1, 0), cN.getElement(1, 1), cN.getElement(1, 2));
    double l = point1.distance(point2);
    double sin = (cN.getElement(1, 1) - cN.getElement(0, 1)) / l;
    double cos = (cN.getElement(1, 0) - cN.getElement(0, 0)) / l;

    // "Default" transformation matrix
    IMatrix t = new IMatrix(3, 3);
    t.setElement(0, 0, cos);
    t.setElement(0, 1, sin);
    t.setElement(1, 0, -sin);
    t.setElement(1, 1, cos);
    t.setElement(2, 2, 1.0);
    return t;
  }

  @Override
  public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    return r;
  }

  @Override
  public double[] getSpaceAngles(IMatrix dl, IMatrix cN) {
    double[] angles = { 0, 0, 0 };
    return angles;
  }

  @Override
  public StringPointValues getDOFLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    return spv;
  }

  @Override
  public ArrayList<StringPointValues> getDOFLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDOFLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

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

  @Override
  public boolean containsDOFlabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy")) {
      b = true;
    }
    return b;
  }

  @Override
  public int getNumberOfDOF(int n) {
    return 2 * n;
  }

  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(4, 2 * nNos);
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, 2 * i, dG.getElement(0, i));
      b.setElement(1, 2 * i, dG.getElement(1, i));
      b.setElement(2, 2 * i + 1, dG.getElement(0, i));
      b.setElement(3, 2 * i + 1, dG.getElement(1, i));
    }
    return b;
  }

  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  @Override
  public IVector getAlmansiInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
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

  @Override
  public IVector getPrincipalDualInternalVariables(IVector s) {
    IVector principalStress = new IVector(3);
    double a = -this.getI1(s);
    double b = this.getI2(s);
    double c = -this.getI3(s);
    if (a == 0.0 & b == 0.0 & c == 0.0) {
      return principalStress;
    }
    LinearEquationSystems sel = new LinearEquationSystems();
    principalStress = sel.cardanMethod(a, b, c);
    return principalStress;
  }

  @Override
  public boolean checksStrainLocalization(IMatrix ct) {
    double tolerance = 1.0e-6;

    double c1111 = ct.getElement(0, 0);
    double c1212;
    if (!(this instanceof Axisymmetric)) {
      c1212 = ct.getElement(2, 2);
    } else {
      c1212 = ct.getElement(3, 3);
    }
    double c1122 = ct.getElement(0, 1);
    double c1221 = c1212;
    double c2112 = c1212;
    double c2211 = ct.getElement(1, 0);
    double c2121 = c1212;
    double c2222 = ct.getElement(1, 1);

    double a1 = c1111;
    double b1 = c1212;
    double c1 = c2121;
    double d1 = c2222;
    double e1 = c1122 + c1221;
    double f1 = c2112 + c2211;

    // a * y^4 + b * y^2 + c = 0.0 --> where: y^2 = cos(psi)^2 = x --> a * x^2 +
    // b * x + c = 0.0

    double a = (a1 - b1) * (c1 - d1) + e1 * f1;
    double b = a1 * d1 + b1 * c1 - 2 * b1 * d1 - e1 * f1;
    double c = b1 * d1;

    double delta = Math.pow(b, 2) - 4 * a * c;
    double x1 = (-b - Math.sqrt(delta)) / (2 * a);
    double x2 = (-b + Math.sqrt(delta)) / (2 * a);
    double y1 = Math.sqrt(x1); // y1 = + or - Math.sqrt(x1)
    double y2 = Math.sqrt(x2); // y2 = + or - Math.sqrt(x2)

    if (y1 <= (1.0 + tolerance) || y2 <= (1.0 + tolerance)) { // 0.0 <=
                                                              // |cos(psi)| <=
                                                              // 1.0
      return true;
    }
    return false;
  }

}
