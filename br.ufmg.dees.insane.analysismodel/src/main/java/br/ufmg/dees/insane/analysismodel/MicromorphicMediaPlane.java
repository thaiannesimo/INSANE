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
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/**
 * A class representing an analysis model for a micromorphic continuum in a plane state.
 * @author Leandro Lopes
 * @since 02/03/2019, last modified March 2019
 */
public abstract class MicromorphicMediaPlane extends MicromorphicMedia {

  private static final long serialVersionUID = 1L;

  protected static final double ZERO = 0.000000001;

  /**
   * Constructs an analysis model for a micromorphic continuum in a plane state.
   */
  public MicromorphicMediaPlane() {
    super();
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
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  /**
   * Returns the inverse of jacobian matrix.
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
    b.setScale(1.0 / a.determinantLu());
    return b;
  }

  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix r = new IMatrix(3, 3);
    r.setIdentity();
    return r;
  }

  /**
   * Returns the rotation matrix of an edge in a frame in the space.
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
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("d_u1");
    spv.addPointValue("d_u2");
    spv.addPointValue("d_phi11");
    spv.addPointValue("d_phi22");
    spv.addPointValue("d_phi12");
    spv.addPointValue("d_phi21");
    return spv;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("d_u1")) {
      return 0;
    } else if (s.trim().equals("d_u2")) {
      return 1;
    } else if (s.trim().equals("d_phi11")) {
      return 2;
    } else if (s.trim().equals("d_phi22")) {
      return 3;
    } else if (s.trim().equals("d_phi12")) {
      return 4;
    } else if (s.trim().equals("d_phi21")) {
      return 5;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("d_u1") || s.trim().equals("d_u2") || s.trim().equals("d_phi11") || s.trim().equals("d_phi22") || s.trim().equals("d_phi12") || s.trim().equals("d_phi21")) {
      b = true;
    }
    return b;
  }
 
  @Override
  public int getNumberOfMacroDof(int n) {
    return 2 * n;
  }
  
  @Override
  public int getNumberOfMicroDof(int n) {
    return 4 * n;
  }

}